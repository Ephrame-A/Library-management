# Library Management System (Swing + MySQL)

A modernized Swing desktop application demonstrating Object-Oriented Programming principles (encapsulation, inheritance, polymorphism, abstraction) with role-based workflows and a librarian approval process.

## Features

- **Role-Based Access**: `ADMIN`, `LIBRARIAN`, `MEMBER` with separate dashboards.
- **Borrowing Workflow**: Members request books → Librarians approve/reject → Returns require librarian confirmation.
- **Tracking**: Records who issued and confirmed returns; supports LOST flagging and fines.
- **Book Management**: Books have price and quantity; fines are daily, LOST implies price liability.
- **Themed UI**: Clean, modern look using `UiTheme` helper.

## Tech Stack

- Java 17+
- Swing UI
- MySQL 8+
- JDBC Driver: `lib/mysql-connector-j-9.5.0.jar`

## Installation

1. Install Java 17+ and MySQL 8+.
2. Download MySQL Connector/J and place in `lib/` folder.
3. Create database: Run `schema.sql` in MySQL.
4. Update DB credentials in `src/com/library/util/DatabaseConnection.java`.
5. Run schema updates:
   ```bash
   javac -cp "lib/mysql-connector-j-9.5.0.jar;src" src/com/library/util/SchemaUpdate.java
   java -cp "lib/mysql-connector-j-9.5.0.jar;src" com.library.util.SchemaUpdate
   # Similarly for SchemaUpdateAdmin and SchemaUpdateRealistic
   ```

## Build & Run

```bash
javac -cp "lib/mysql-connector-j-9.5.0.jar;src" src/com/library/Main.java
java -cp "lib/mysql-connector-j-9.5.0.jar;src" com.library.Main
```

*Note: On macOS/Linux, replace `;` with `:` in classpath.*

## Database & Defaults

- Connection: `127.0.0.1:3306`, db `library_db`, user `root`, password `oopproject`
- Base schema: `schema.sql`
- Schema patches:
  - `SchemaUpdate.java`: Adds extended transaction statuses
  - `SchemaUpdateAdmin.java`: Adds ADMIN role + seed admin
  - `SchemaUpdateRealistic.java`: Adds price, tracking, LOST status
- Seed admin: `admin@library.com` / `admin123`

## Usage

- Login launches appropriate dashboard based on role.
- Admin uses librarian dashboard with user management rights.

## Configuration

- DB settings: `src/com/library/util/DatabaseConnection.java`
- UI Theme: `src/com/library/ui/UiTheme.java`
- Workflows: `TransactionDAO`, `MemberDashboard`, `TransactionManagementFrame`
