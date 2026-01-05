# Library Management System (Swing + MySQL)

Modernized Swing desktop app demonstrating OOP (encapsulation, inheritance, polymorphism, abstraction) with role-based workflows and a librarian approval process.

## Highlights
- Roles: `ADMIN`, `LIBRARIAN`, `MEMBER` with separate dashboards.
- Borrowing is request/approve: member requests ➜ librarian approves/rejects ➜ return requires librarian confirmation.
- Tracks who issued and who confirmed returns; supports LOST flagging and fines.
- Books carry price + quantity; fines are daily, LOST implies price liability.
- Themed UI helper (`UiTheme`) for a clean, modern look.

## Tech Stack
- Java 17+, Swing UI
- MySQL 8+
- JDBC driver: `lib/mysql-connector-j-9.5.0.jar`

## Database & Defaults
- Connection defaults: host `127.0.0.1:2017`, db `library_db`, user `root`, password `oopproject` (see `src/com/library/util/DatabaseConnection.java`).
- Base schema: `schema.sql`.
- Schema patch helpers (run with your driver on the classpath):
	- `SchemaUpdate.java` (adds extended transaction statuses).
	- `SchemaUpdateAdmin.java` (adds ADMIN role + seed admin).
	- `SchemaUpdateRealistic.java` (adds price, issued/return tracking, LOST status).
- Seed admin (created by `SchemaUpdateAdmin`): `admin@library.com` / `admin123`.

## Build & Run (Windows examples)
```bash
javac -cp "lib/mysql-connector-j-9.5.0.jar;src" src/com/library/Main.java
java  -cp "lib/mysql-connector-j-9.5.0.jar;src" com.library.Main
```
*(On macOS/Linux replace `;` with `:` in the classpath.)*

## Current UI Entrypoints
- Login launches Member or Librarian dashboard based on role; Admin uses the librarian dashboard with elevated user-management rights.

## Where to Configure
- DB creds/host: `src/com/library/util/DatabaseConnection.java`
- Theme: `src/com/library/ui/UiTheme.java`
- Workflows: `TransactionDAO`, `MemberDashboard`, `TransactionManagementFrame`
