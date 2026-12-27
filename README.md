Enterprise Expense & Reimbursement Tracker (Java + MySQL)

A role-based console backend application built using Core Java, JDBC, and MySQL to automate corporate employee expense submissions, budget limit validation, manager approvals, and department-wise spend analytics.

Key Features

• Employee Expense Submission: Employees can submit travel, meals, software, and office expenses with real-time database persistence.
• Custom Budget Validation: Enforces monthly employee budget limits using a custom Java exception (BudgetExceededException).
• Manager Approval Workflow: Managers can review pending expense claims and update their status to APPROVED or REJECTED.
• Department Spend Analytics: Generates department-level expenditure summaries using SQL INNER JOIN, GROUP BY, COUNT(), and SUM() aggregate functions.
• SQL Injection Prevention: Uses JDBC PreparedStatement across all parameterized queries.

Tech Stack

• Language: Core Java (OOP, Custom Exceptions, JDBC)
• Database: MySQL 8.0, SQL
• Tools: VS Code, MySQL Command Line, Git & GitHub

Database Setup (MySQL)

sql
CREATE DATABASE expense_tracker_db;
USE expense_tracker_db;

CREATE TABLE users (
    user_id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL,
    department VARCHAR(50) NOT NULL,
    role ENUM('EMPLOYEE', 'MANAGER') DEFAULT 'EMPLOYEE',
    monthly_budget DECIMAL(10, 2) DEFAULT 15000.00
);

CREATE TABLE expenses (
    expense_id INT PRIMARY KEY AUTO_INCREMENT,
    user_id INT,
    category VARCHAR(50) NOT NULL,
    amount DECIMAL(10, 2) NOT NULL,
    description VARCHAR(255),
    status ENUM('PENDING', 'APPROVED', 'REJECTED') DEFAULT 'PENDING',
    expense_date DATE NOT NULL,
    FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE
);
Use code with caution.

How to Run

1. Execute the SQL script above in MySQL to set up expense_tracker_db.
2. Add mysql-connector-j (.jar) to your Java project classpath.
3. Update database credentials in DBConnection.java if required.
4. Compile and run ExpenseApp.java.
