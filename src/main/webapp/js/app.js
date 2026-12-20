(() => {
"use strict";

const $ = s => document.querySelector(s);
const listEl = $("#list");
const reducedMotion = matchMedia("(prefers-reduced-motion: reduce)").matches;

/* ---------- animations ---------- */
function mountLottie(el, data, autoplay) {
  if (!window.lottie) {
    const span = document.createElement("div");
    span.className = "fallback";
    span.textContent = "☕";
    el.replaceChildren(span);
    return null;
  }
  const anim = lottie.loadAnimation({container: el, renderer: "svg", loop: true,
    autoplay: autoplay && !reducedMotion, animationData: data});
  if (reducedMotion) anim.goToAndStop(45, true);
  return anim;
}

function countUp(el) {
  const to = +el.textContent;
  if (reducedMotion || !to) return;
  const t0 = performance.now(), dur = 500;
  (function step(t) {
    const p = Math.min(1, Math.max(0, (t - t0) / dur)), e = 1 - Math.pow(1 - p, 3);
    el.textContent = Math.round(to * e);
    if (p < 1) requestAnimationFrame(step);
  })(t0);
}

/* ---------- header and rows ---------- */
function ago(t) {
  const m = Math.round((Date.now() - t) / 60000);
  if (m < 1) return "Added just now";
  if (m < 60) return `Added ${m} min ago`;
  const h = Math.round(m / 60);
  if (h < 24) return `Added ${h} h ago`;
  const d = Math.round(h / 24);
  return d === 1 ? "Added yesterday" : `Added ${d} days ago`;
}

const rows = [...listEl.querySelectorAll(".row")];
rows.forEach((row, i) => {
  row.style.animationDelay = Math.min(i, 10) * 60 + "ms";
  row.querySelector("time").textContent = ago(+row.dataset.created);
});

const hour = new Date().getHours();
$("#greet").textContent = hour < 5 ? "Late night brew." : hour < 11 ? "Good morning."
  : hour < 17 ? "Good afternoon." : "Good evening.";
$("#sDate").textContent = new Date().toLocaleDateString("en-US", {month: "short", day: "numeric"});

/* ---------- search and filters ---------- */
const FILTERS = {
  all: () => true,
  active: row => !row.classList.contains("done"),
  done: row => row.classList.contains("done"),
  url: row => row.dataset.url !== "",
  recent: () => true
};
const emptyEl = $("#empty");
const chips = [...document.querySelectorAll(".chip")];
let filter = "all";
let emptyMounted = false;

function applyFilter() {
  const query = $("#q").value.trim().toLowerCase();
  const ordered = filter === "recent"
    ? [...rows].sort((a, b) => b.dataset.created - a.dataset.created || b.dataset.id - a.dataset.id)
    : rows;
  let shown = 0;
  ordered.forEach(row => {
    const hit = (row.dataset.name + "\n" + row.dataset.url).toLowerCase().includes(query);
    row.hidden = !(hit && FILTERS[filter](row));
    if (!row.hidden) shown++;
    listEl.appendChild(row);
  });
  emptyEl.hidden = shown > 0;
  if (rows.length) $("#emptyText").textContent = "No tasks match your search.";
  if (!shown && !emptyMounted) {
    emptyMounted = true;
    mountLottie($("#emptyCup"), brewAnimations.cup(), true);
  }
}

function selectFilter(name) {
  filter = Object.hasOwn(FILTERS, name) ? name : "all";
  chips.forEach(c => {
    const on = c.dataset.filter === filter;
    c.classList.toggle("on", on);
    c.setAttribute("aria-pressed", on);
  });
  applyFilter();
}

// The page reloads after every change, so remember the selected filter for this tab.
const FILTER_KEY = "brewtodo:filter";
function storedFilter() {
  try { return sessionStorage.getItem(FILTER_KEY); } catch { return null; }
}
chips.forEach(c => c.addEventListener("click", () => {
  selectFilter(c.dataset.filter);
  try { sessionStorage.setItem(FILTER_KEY, filter); } catch { /* storage is optional */ }
}));
$("#q").addEventListener("input", applyFilter);

/* ---------- dialogs ---------- */
const formOv = $("#formOv"), delOv = $("#delOv"), form = $("#todoForm");
const background = [$("header"), $("main")];
let trash = null, opener = null;

function openDialog(ov, focusEl) {
  opener = document.activeElement;
  ov.classList.add("open");
  background.forEach(el => { el.inert = true; });
  if (ov === delOv && trash && !reducedMotion) trash.goToAndPlay(0, true);
  setTimeout(() => focusEl.focus(), 50);
}

function closeDialog(ov) {
  ov.classList.remove("open");
  background.forEach(el => { el.inert = false; });
  if (ov === delOv && trash && !reducedMotion) trash.stop();
  if (opener) opener.focus();
  // A dialog can also be opened by its own URL; go back to the URL of the list.
  history.replaceState(null, "", document.body.dataset.index);
}

document.querySelectorAll(".overlay").forEach(ov => ov.addEventListener("click", e => {
  if (e.target !== ov && !e.target.closest("[data-close]")) return;
  e.preventDefault();
  closeDialog(ov);
}));
document.addEventListener("keydown", e => {
  if (e.key === "Escape") document.querySelectorAll(".overlay.open").forEach(closeDialog);
});

function setError(input, message) {
  const out = document.getElementById(input.id + "Err");
  out.textContent = message;
  out.hidden = !message;
  input.setAttribute("aria-invalid", !!message);
  input.classList.remove("err");
  if (message) {
    void input.offsetWidth; // restart the shake animation
    input.classList.add("err");
  }
}

function openForm(todo) {
  form.action = todo ? form.dataset.update : form.dataset.insert;
  form.elements.id.value = todo ? todo.id : "";
  $("#formTitle").textContent = todo ? "Edit Todo" : "Add Todo";
  $("#formSub").textContent = todo ? "Refill this task — update the details." : "A fresh cup — what's next on your list?";
  $("#formBtn").textContent = todo ? "Update task" : "Save task";
  $("#fName").value = todo ? todo.name : "";
  $("#fUrl").value = todo ? todo.url : "";
  setError($("#fName"), "");
  setError($("#fUrl"), "");
  openDialog(formOv, $("#fName"));
}

function openDelete(todo) {
  $("#delForm").elements.id.value = todo.id;
  $("#delText").textContent = `“${todo.name}” will be removed.`;
  openDialog(delOv, $("#delCancel"));
}

document.addEventListener("click", e => {
  const el = e.target.closest("[data-action]");
  if (!el || e.ctrlKey || e.metaKey || e.shiftKey) return;
  e.preventDefault();
  const row = el.closest(".row");
  if (el.dataset.action === "add") openForm(null);
  if (el.dataset.action === "edit") openForm(row.dataset);
  if (el.dataset.action === "delete") openDelete(row.dataset);
});

/* ---------- submit (the server validates again) ---------- */
form.noValidate = true;
form.addEventListener("submit", e => {
  const name = $("#fName"), url = $("#fUrl"), link = url.value.trim();
  setError(name, name.value.trim() ? "" : "Enter a task name.");
  setError(url, !link || /^https?:\/\/[^\s/?#]+\S*$/i.test(link) ? "" : "Enter a URL that starts with http:// or https://.");
  const invalid = form.querySelector(".err");
  if (invalid) {
    e.preventDefault();
    invalid.focus();
  }
});

$("#delForm").addEventListener("submit", e => {
  const row = rows.find(r => r.dataset.id === e.target.elements.id.value);
  if (!row || reducedMotion) return;
  e.preventDefault();
  closeDialog(delOv);
  row.classList.add("leaving");
  setTimeout(() => e.target.submit(), 330);
});

/* ---------- init ---------- */
mountLottie($("#cupAnim"), brewAnimations.cup(), true);
trash = mountLottie($("#trashAnim"), brewAnimations.trash(), false);
countUp($("#sTotal"));
countUp($("#sLinks"));
selectFilter(storedFilter());

const opened = $(".overlay.open");
if (opened) openDialog(opened, opened === delOv ? $("#delCancel") : opened.querySelector(".err") || $("#fName"));

const toast = $("#toast");
if (toast) setTimeout(() => toast.classList.remove("show"), 2500);
})();
