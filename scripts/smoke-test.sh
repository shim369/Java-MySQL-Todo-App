#!/usr/bin/env bash
# Checks a running app end to end. It adds one task and deletes it again.
# Usage: scripts/smoke-test.sh [base URL]
set -euo pipefail

base=${1:-http://127.0.0.1:8080}
jar=$(mktemp)
trap 'rm -f "$jar"' EXIT
request() { curl -sS --max-time 10 -b "$jar" -c "$jar" "$@"; }
fail() { echo "FAIL: $1" >&2; exit 1; }

# expect <status> <what> <curl arguments...>
expect() {
  local want=$1 what=$2 got
  shift 2
  got=$(request -o /dev/null -w '%{http_code}' "$@")
  [ "$got" = "$want" ] || fail "$what: expected $want, got $got"
  echo "ok: $what"
}
# contains <what> <text>  (looks at $page)
contains() { [[ $page == *"$2"* ]] || fail "$1"; echo "ok: $1"; }

for _ in $(seq 60); do
  curl -fs --max-time 5 -o /dev/null "$base/TodoIndex" && break
  sleep 1
done

page=$(request -i "$base/")
contains "the list opens at /" 'id="todoForm"'
contains "CSP header" "Content-Security-Policy: default-src 'none'"
contains "session cookie flags" "HttpOnly; SameSite=Lax"
token=$(sed -n 's/.*name="csrfToken" value="\([0-9a-f]*\)".*/\1/p' <<<"$page" | head -1)
[ ${#token} = 64 ] || fail "CSRF token"

expect 403 "POST without a token is rejected" -d taskname=x "$base/TodoInsertComplete"
expect 405 "GET cannot delete" "$base/TodoDeleteComplete?id=1"
expect 422 "an empty name is rejected" -d "csrfToken=$token" "$base/TodoInsertComplete"
expect 422 "a javascript: URL is rejected" -d "csrfToken=$token" -d taskname=x -d 'taskurl=javascript:alert(1)' "$base/TodoInsertComplete"
expect 404 "an unknown task is 404" "$base/TodoUpdate?id=999999999"
expect 404 "an id that is not a number is 404" "$base/TodoUpdate?id=abc"

expect 302 "add" -d "csrfToken=$token" --data-urlencode 'taskname=煙テスト☕ <script>"x"</script>' \
  --data-urlencode 'taskurl=https://example.com/?a=1&b=2' "$base/TodoInsertComplete"
page=$(request "$base/TodoIndex")
contains "the added task is shown and escaped" '煙テスト☕ &lt;script&gt;&#034;x&#034;&lt;/script&gt;'
[[ $page != *'<script>"x"'* ]] || fail "XSS"
id=$(sed -n 's/.*class="row flash" data-id="\([0-9]*\)".*/\1/p' <<<"$page")
[ -n "$id" ] || fail "id of the added task"

expect 302 "done" -d "csrfToken=$token" -d "id=$id" -d completed=true "$base/TodoToggle"
page=$(request "$base/TodoIndex")
contains "the task is shown as done" "class=\"row done flash\" data-id=\"$id\""
expect 302 "update" -d "csrfToken=$token" -d "id=$id" -d taskname=updated "$base/TodoUpdateComplete"
expect 302 "update without changes" -d "csrfToken=$token" -d "id=$id" -d taskname=updated "$base/TodoUpdateComplete"
page=$(request "$base/TodoUpdate?id=$id")
contains "the edit dialog has the new name" 'value="updated"'
expect 302 "delete" -d "csrfToken=$token" -d "id=$id" "$base/TodoDeleteComplete"
expect 404 "the task is gone" "$base/TodoDelete?id=$id"
echo "All checks passed."
