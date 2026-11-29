# Java × MySQL Todo App

**English** | [日本語](README.ja.md)

A Todo app (CRUD) built with Java Servlets, JSP and MySQL, following the MVC pattern.
Each task has a name and a URL.

| | Stack |
|---|---|
| Server | Java 21 / Jakarta Servlet 6 / JSP / Tomcat |
| Database | MySQL (JDBC, connection pool via JNDI `jdbc/javatododb`) |
| UI | Bootstrap 5 / Bootstrap Icons |

## Structure

| Layer | Files |
|---|---|
| Controller | `src/main/java/controller/` — `TodoIndex`, `TodoInsert`, `TodoUpdate`, `TodoDelete` and their `*Complete` servlets |
| Model | `src/main/java/model/TodoLogic.java` (SQL with `PreparedStatement`), `ConnectionBase.java` (JNDI lookup) |
| Bean | `src/main/java/beans/TodoBean.java` |
| View | `src/main/webapp/WEB-INF/view/*.jsp` |

## Getting started

1. Create the database and table.

   ```sql
   CREATE DATABASE javatodo;
   USE javatodo;
   CREATE TABLE todo (
     id INT PRIMARY KEY,
     taskname VARCHAR(255) NOT NULL,
     taskurl VARCHAR(255)
   );
   ```

2. Register the data source in Tomcat, for example in `src/main/webapp/META-INF/context.xml` (keep it out of git):

   ```xml
   <Context>
     <Resource name="jdbc/javatododb" auth="Container" type="javax.sql.DataSource"
               driverClassName="com.mysql.cj.jdbc.Driver"
               url="jdbc:mysql://localhost:3306/javatodo?characterEncoding=UTF-8&amp;serverTimezone=Asia/Tokyo"
               username="root" password="your-password" />
   </Context>
   ```

3. Import the project into Eclipse (Dynamic Web Project), run it on Tomcat 10.1 or later, and open `/TodoIndex`.
