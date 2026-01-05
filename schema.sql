-- Create the database
CREATE DATABASE IF NOT EXISTS library_db;
USE library_db;

-- 1. Users Table
-- Stores both Members and Librarians
CREATE TABLE IF NOT EXISTS users (
    user_id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(100) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL, -- In a real app, store hashed passwords
    role ENUM('MEMBER', 'LIBRARIAN') NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 2. Books Table
-- Stores book inventory details
CREATE TABLE IF NOT EXISTS books (
    book_id INT AUTO_INCREMENT PRIMARY KEY,
    isbn VARCHAR(20) NOT NULL UNIQUE,
    title VARCHAR(255) NOT NULL,
    author VARCHAR(100) NOT NULL,
    category VARCHAR(50),
    quantity INT DEFAULT 1 CHECK (quantity >= 0), -- Ensure quantity is never negative
    added_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 3. Transactions Table
-- Tracks borrowing history
CREATE TABLE IF NOT EXISTS transactions (
    transaction_id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    book_id INT NOT NULL,
    issue_date DATE NOT NULL,
    due_date DATE NOT NULL,
    return_date DATE,
    fine DOUBLE DEFAULT 0.0,
    status ENUM('ISSUED', 'RETURNED') DEFAULT 'ISSUED',
    
    -- Foreign Key Constraints
    FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE,
    FOREIGN KEY (book_id) REFERENCES books(book_id) ON DELETE CASCADE
);

-- Optional: Insert a default Librarian for testing
INSERT INTO users (name, email, password, role) 
VALUES ('Admin Librarian', 'admin@library.com', 'admin123', 'LIBRARIAN');
