# Setup Guide (Beginner Friendly)

Follow these steps in order. No prior Java/MySQL experience is required.

## 1) Install prerequisites
1. Install Java 17 or newer (JDK). During install, allow it to set JAVA_HOME and add to PATH.
2. Install MySQL Server 8+. Note the root password you choose.
3. Download the MySQL JDBC driver (Connector/J) from https://dev.mysql.com/downloads/connector/j/ and copy the JAR into the `lib` folder (already referenced as `lib/mysql-connector-j-9.5.0.jar`).

## 2) Get the code
- This guide assumes the project folder is `library` with `src`, `lib`, and `schema.sql` inside.

## 3) Create the database
1. Start MySQL.
2. Open a MySQL client (Workbench or terminal) and run:
   ```sql
   CREATE DATABASE IF NOT EXISTS library_db;
   USE library_db;
   SOURCE /path/to/schema.sql;  -- adjust the path to your schema.sql file
   ```

## 4) Configure database connection
Open `src/com/library/util/DatabaseConnection.java` and confirm or change:
- `URL`: defaults to `jdbc:mysql://127.0.0.1:2017/library_db` (change port/host if needed).
- `USER`: your MySQL username (default `root`).
- `PASSWORD`: your MySQL password.

## 5) Apply schema updates (adds roles, tracking, and pricing)
Compile and run the helper classes (Windows examples; use `:` instead of `;` on macOS/Linux):
```bash
javac -cp "lib/mysql-connector-j-9.5.0.jar;src" src/com/library/util/SchemaUpdate.java
java  -cp "lib/mysql-connector-j-9.5.0.jar;src" com.library.util.SchemaUpdate

javac -cp "lib/mysql-connector-j-9.5.0.jar;src" src/SchemaUpdateAdmin.java
java  -cp "lib/mysql-connector-j-9.5.0.jar;src" SchemaUpdateAdmin

javac -cp "lib/mysql-connector-j-9.5.0.jar;src" src/SchemaUpdateRealistic.java
java  -cp "lib/mysql-connector-j-9.5.0.jar;src" SchemaUpdateRealistic
```
- `SchemaUpdateAdmin` seeds a default admin: `admin@library.com` / `admin123`.

## 6) Build and run the app
```bash
javac -cp "lib/mysql-connector-j-9.5.0.jar;src" src/com/library/Main.java
java  -cp "lib/mysql-connector-j-9.5.0.jar;src" com.library.Main
```
- If you see connection errors, re-check the DB settings in `DatabaseConnection.java` and that MySQL is running.

## 7) Log in
- Admin: `admin@library.com` / `admin123` (can create librarians and members).
- Librarian: create via Admin in the UI (Manage Users).
- Member: register via the app or created by Admin/Librarian (depending on permissions).

## 8) Workflow cheatsheet
- Member requests a book ➜ Librarian approves/rejects.
- Member requests return/drop-off ➜ Librarian confirms return (calculates fine) or marks LOST.
- Prices are stored on books; LOST implies the book price is owed.

## 9) UI tips
- The app uses a custom theme defined in `src/com/library/ui/UiTheme.java`. You can tweak colors there if desired.

That’s it—run `Main` to start the UI and explore the flows.
