# Library Management System - OOP Project Implementation Plan

## 1. Project Overview
**Title:** Library Management System  
**Type:** Desktop Application  
**Language:** Java  
**Database:** MySQL  
**GUI Framework:** Java Swing or JavaFX (Recommended: Swing for simplicity in OOP courses)

## 2. OOP Concepts Implementation
This project will demonstrate the four pillars of Object-Oriented Programming:

### A. Encapsulation
- All data fields in model classes (`Book`, `User`, `Transaction`) will be `private`.
- Access will be controlled via public `getter` and `setter` methods.
- Validation logic will be placed inside setters (e.g., preventing negative book quantities).

### B. Inheritance
- A base class `User` will contain common attributes (id, name, email, password).
- Subclasses `Member` and `Librarian` will extend `User` to inherit these properties while adding role-specific behaviors.

### C. Polymorphism
- **Method Overriding:** The `User` class might have an abstract method `showDashboard()`, which `Member` and `Librarian` will implement differently.
- **Method Overloading:** Search functionality can be overloaded (e.g., `searchBook(String title)` vs `searchBook(String author)`).

### D. Abstraction
- **Abstract Classes:** `User` class can be abstract since we never instantiate a generic "User", only specific roles.
- **Interfaces:** Create an interface `ILibraryOperations` defining methods like `borrowBook()`, `returnBook()` which might be implemented by a controller class.

## 3. Database Schema (MySQL)

### Table: `users`
- `user_id` (INT, PK, Auto Increment)
- `name` (VARCHAR)
- `email` (VARCHAR, Unique)
- `password` (VARCHAR)
- `role` (ENUM: 'MEMBER', 'LIBRARIAN')

### Table: `books`
- `book_id` (INT, PK, Auto Increment)
- `isbn` (VARCHAR, Unique)
- `title` (VARCHAR)
- `author` (VARCHAR)
- `category` (VARCHAR)
- `quantity` (INT)

### Table: `transactions`
- `transaction_id` (INT, PK, Auto Increment)
- `user_id` (INT, FK -> users.user_id)
- `book_id` (INT, FK -> books.book_id)
- `issue_date` (DATE)
- `due_date` (DATE)
- `return_date` (DATE, Nullable)
- `fine` (DOUBLE)
- `status` (ENUM: 'ISSUED', 'RETURNED')

## 4. Class Structure

### Model Package (`com.library.model`)
1.  **`User` (Abstract Class)**
    *   Fields: `id`, `name`, `email`, `password`
    *   Methods: `login()`, `logout()`, `abstract showDashboard()`
2.  **`Member` (Extends `User`)**
    *   Methods: `borrowBook()`, `returnBook()`, `viewHistory()`
3.  **`Librarian` (Extends `User`)**
    *   Methods: `addBook()`, `removeBook()`, `issueBook()`, `calculateFine()`
4.  **`Book`**
    *   Fields: `isbn`, `title`, `author`, `category`, `availability`
5.  **`Transaction`**
    *   Fields: `issueDate`, `dueDate`, `returnDate`, `fine`

### DAO Package (`com.library.dao`)
*   **`DatabaseConnection`**: Singleton class to manage MySQL connection.
*   **`BookDAO`**: Handles SQL queries for books (CRUD).
*   **`UserDAO`**: Handles user authentication and management.
*   **`TransactionDAO`**: Handles borrowing and returning logic.

### UI Package (`com.library.ui`)
*   **`LoginFrame`**: Entry point.
*   **`MemberDashboard`**: GUI for members.
*   **`LibrarianDashboard`**: GUI for librarians.

## 5. Implementation Steps

### Phase 1: Setup & Database
1.  Install MySQL and create the database `library_db`.
2.  Create the tables defined in the schema.
3.  Set up the Java project structure.

### Phase 2: Backend Core (Models & DAO)
1.  Create the `User`, `Member`, `Librarian`, and `Book` classes.
2.  Implement `DatabaseConnection` to connect Java to MySQL.
3.  Implement `UserDAO` for login verification.

### Phase 3: Librarian Features
1.  Implement `BookDAO` methods: `addBook`, `deleteBook`, `updateBook`.
2.  Create the `LibrarianDashboard` GUI to interact with these methods.

### Phase 4: Member Features
1.  Implement Book Search in `BookDAO`.
2.  Implement `TransactionDAO` for `issueBook` and `returnBook`.
3.  Create `MemberDashboard` GUI.

### Phase 5: Refinement
1.  Add fine calculation logic.
2.  Implement input validation.
3.  Test all OOP concepts are correctly applied.
