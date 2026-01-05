# Project Setup Instructions

## 1. Dependencies
This project requires the **MySQL JDBC Driver** (Connector/J).
1. Download the JAR file from: https://dev.mysql.com/downloads/connector/j/
2. Place the `.jar` file inside the `lib` folder.

## 2. Database Configuration
Open `src/com/library/util/DatabaseConnection.java` and update the following constants if your MySQL settings are different:
- `USER`: Your MySQL username (default is usually 'root').
- `PASSWORD`: Your MySQL password.

## 3. How to Run (Command Line)
Compile:
```bash
javac -cp "lib/*;src" src/com/library/Main.java
```

Run:
```bash
java -cp "lib/*;src" com.library.Main
```
*(Note: On Linux/Mac, use `:` instead of `;` in the classpath)*
