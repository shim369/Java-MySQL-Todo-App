# Java × MySQL Todo App

[English](README.md) | **日本語**

Java のサーブレット・JSP・MySQL で、MVC の形で作った Todo アプリ(CRUD)です。
タスクごとに、名前と URL を持ちます。

| | 技術 |
|---|---|
| サーバー | Java 21 / Jakarta Servlet 6 / JSP / Tomcat |
| データベース | MySQL(JDBC。接続プールは JNDI の `jdbc/javatododb`) |
| 画面 | Bootstrap 5 / Bootstrap Icons |

## 構成

| 層 | ファイル |
|---|---|
| コントローラー | `src/main/java/controller/` — `TodoIndex`・`TodoInsert`・`TodoUpdate`・`TodoDelete` と、それぞれの `*Complete` サーブレット |
| モデル | `src/main/java/model/TodoLogic.java`(`PreparedStatement` で SQL を実行)、`ConnectionBase.java`(JNDI で接続を取得) |
| Bean | `src/main/java/beans/TodoBean.java` |
| ビュー | `src/main/webapp/WEB-INF/view/*.jsp` |

## 起動方法

1. データベースとテーブルを作ります。

   ```sql
   CREATE DATABASE javatodo;
   USE javatodo;
   CREATE TABLE todo (
     id INT PRIMARY KEY,
     taskname VARCHAR(255) NOT NULL,
     taskurl VARCHAR(255)
   );
   ```

2. Tomcat にデータソースを登録します。たとえば `src/main/webapp/META-INF/context.xml` に書きます(git には入れません)。

   ```xml
   <Context>
     <Resource name="jdbc/javatododb" auth="Container" type="javax.sql.DataSource"
               driverClassName="com.mysql.cj.jdbc.Driver"
               url="jdbc:mysql://localhost:3306/javatodo?characterEncoding=UTF-8&amp;serverTimezone=Asia/Tokyo"
               username="root" password="your-password" />
   </Context>
   ```

3. Eclipse に動的 Web プロジェクトとして取り込み、Tomcat 10.1 以降で起動して `/TodoIndex` を開きます。
