# Java × MySQL Todo App

**English** | [日本語](README.ja.md)

A Todo app (CRUD) built with Java Servlets, JSP and MySQL, following the MVC pattern.
Each task has a name and an optional URL, and can be marked as done.

![The task list](docs/list.png)

| Add a task | On a phone |
|---|---|
| <img src="docs/dialog.png" alt="The dialog for adding a task" width="560"> | <img src="docs/mobile.png" alt="The task list on a narrow screen" width="240"> |

| | Stack |
|---|---|
| Server | Java 25 (LTS) / Jakarta Servlet 6.1 / JSP + JSTL 3 / Tomcat 11 |
| Database | MySQL 9.7 (LTS) (JDBC, connection pool via JNDI `jdbc/javatododb`) |
| UI | Plain CSS and JavaScript / Lottie |
| Build | Maven (wrapper included) / Docker Compose / GitHub Actions |

## Features

- Add, edit and delete tasks, and mark them as done
- Search, and filter by All / Active / Done / With URL / Recent
- Works without JavaScript, except for search and filters

## Getting started

### With Docker

```sh
cp .env.example .env    # then set DB_PASSWORD, for example to the output of: openssl rand -hex 24
docker compose up --build
```

Open <http://localhost:8080/>. The table is created on the first start.

### With your own Tomcat and MySQL

You need JDK 25 or later, Tomcat 11 and MySQL 8.4 or later.

1. Create the database, a user for the app, and the table.

   ```sql
   CREATE DATABASE javatodo;
   CREATE USER 'javatodo'@'localhost' IDENTIFIED BY 'your-password';
   GRANT SELECT, INSERT, UPDATE, DELETE ON javatodo.* TO 'javatodo'@'localhost';
   ```

   ```sh
   mysql -u root -p javatodo < db/schema.sql
   ```

2. Register the data source in `src/main/webapp/META-INF/context.xml` (ignored by git):

   ```xml
   <Context>
     <Resource name="jdbc/javatododb" auth="Container" type="javax.sql.DataSource"
               driverClassName="com.mysql.cj.jdbc.Driver"
               url="jdbc:mysql://localhost:3306/javatodo"
               username="javatodo" password="your-password" />
   </Context>
   ```

3. Run `./mvnw package`, copy `target/javatodoapp.war` to Tomcat's `webapps` directory, and open <http://localhost:8080/javatodoapp/>.
   In Eclipse, import the project as an existing Maven project.

### Upgrading from v1

Back up the database, then run `mysql -u root -p javatodo < db/migrate-v2.sql` once.

## Structure

| Layer | Files |
|---|---|
| Controller | `src/main/java/controller/` — `TodoIndex`, `TodoInsert`, `TodoUpdate`, `TodoDelete` show the page; the `*Complete` servlets and `TodoToggle` change data |
| Model | `src/main/java/model/` — `TodoLogic` (SQL with `PreparedStatement`), `TodoValidator`, `ConnectionBase` (JNDI lookup) |
| Bean | `src/main/java/beans/TodoBean.java` |
| Filter | `src/main/java/filter/` — CSRF check and security headers |
| View | `src/main/webapp/WEB-INF/view/` |
| Database | `db/` |

## Security

- Every change needs a POST request with the CSRF token of the session
- Values are escaped in the page, and only `http(s)` URLs become links
- Content Security Policy without inline scripts or styles, and no files from a CDN
- `HttpOnly` and `SameSite=Lax` session cookie
- In Docker, Tomcat does not run as root and MySQL is not reachable from outside

**There is no login:** anyone who can open the app can read and change every task.
Docker Compose therefore publishes it only on `127.0.0.1`. Put authentication and HTTPS in front of it before making it public.

## Tests

```sh
./mvnw test               # unit tests
scripts/smoke-test.sh     # end-to-end check of the running app
```
