# Java × MySQL Todo App

[English](README.md) | **日本語**

Java のサーブレット・JSP・MySQL で、MVC の形で作った Todo アプリ(CRUD)です。
タスクごとに名前と URL(省略可)を持ち、完了の印を付けられます。

![タスクの一覧](docs/list.png)

| タスクの追加 | スマートフォン |
|---|---|
| <img src="docs/dialog.png" alt="タスクを追加するダイアログ" width="560"> | <img src="docs/mobile.png" alt="狭い画面でのタスクの一覧" width="240"> |

| | 技術 |
|---|---|
| サーバー | Java 25(LTS) / Jakarta Servlet 6.1 / JSP + JSTL 3 / Tomcat 11 |
| データベース | MySQL 9.7(LTS)(JDBC。接続プールは JNDI の `jdbc/javatododb`) |
| 画面 | CSS と JavaScript(フレームワークなし) / Lottie |
| ビルド | Maven(ラッパー同梱) / Docker Compose / GitHub Actions |

## 機能

- タスクの追加・編集・削除と、完了の切り替え
- 検索と、All / Active / Done / With URL / Recent での絞り込み
- 検索と絞り込み以外は、JavaScript なしでも動作

## 起動方法

### Docker を使う場合

```sh
cp .env.example .env    # DB_PASSWORD を設定する(例: openssl rand -hex 24 の出力)
docker compose up --build
```

<http://localhost:8080/> を開きます。テーブルは初回の起動時に作られます。

### 手元の Tomcat と MySQL を使う場合

JDK 25 以降、Tomcat 11、MySQL 8.4 以降が必要です。

1. データベース、アプリ用のユーザー、テーブルを作ります。

   ```sql
   CREATE DATABASE javatodo;
   CREATE USER 'javatodo'@'localhost' IDENTIFIED BY 'your-password';
   GRANT SELECT, INSERT, UPDATE, DELETE ON javatodo.* TO 'javatodo'@'localhost';
   ```

   ```sh
   mysql -u root -p javatodo < db/schema.sql
   ```

2. `src/main/webapp/META-INF/context.xml` にデータソースを登録します(git には入りません)。

   ```xml
   <Context>
     <Resource name="jdbc/javatododb" auth="Container" type="javax.sql.DataSource"
               driverClassName="com.mysql.cj.jdbc.Driver"
               url="jdbc:mysql://localhost:3306/javatodo"
               username="javatodo" password="your-password" />
   </Context>
   ```

3. `./mvnw package` を実行し、`target/javatodoapp.war` を Tomcat の `webapps` に置いて、<http://localhost:8080/javatodoapp/> を開きます。
   Eclipse では「既存の Maven プロジェクト」として取り込みます。

### v1 からの移行

データベースをバックアップしてから、`mysql -u root -p javatodo < db/migrate-v2.sql` を 1 回だけ実行します。

## 構成

| 層 | ファイル |
|---|---|
| コントローラー | `src/main/java/controller/` — 画面を表示する `TodoIndex`・`TodoInsert`・`TodoUpdate`・`TodoDelete` と、データを変更する `*Complete`・`TodoToggle` |
| モデル | `src/main/java/model/` — `TodoLogic`(`PreparedStatement` で SQL を実行)、`TodoValidator`、`ConnectionBase`(JNDI で接続を取得) |
| Bean | `src/main/java/beans/TodoBean.java` |
| フィルター | `src/main/java/filter/` — CSRF の確認とセキュリティヘッダー |
| ビュー | `src/main/webapp/WEB-INF/view/` |
| データベース | `db/` |

## セキュリティ

- データの変更は、セッションの CSRF トークンを付けた POST だけを受け付ける
- 値は画面でエスケープし、`http(s)` の URL だけをリンクにする
- CSP でインラインのスクリプトとスタイルを禁止し、CDN も使わない
- セッション Cookie は `HttpOnly` と `SameSite=Lax`
- Docker では Tomcat を root 以外で動かし、MySQL を外部に公開しない

**ログイン機能はありません。** アプリを開ける人は、すべてのタスクを見て変更できます。
そのため Docker Compose では `127.0.0.1` だけに公開しています。外部に公開する場合は、手前に認証と HTTPS を用意してください。

## テスト

```sh
./mvnw test               # 単体テスト
scripts/smoke-test.sh     # 起動中のアプリの通しの確認
```
