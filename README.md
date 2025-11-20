# 🛒 Supermarket POS System

A robust, console-based **Point of Sale (POS)** system built with **Java** and **SQLite**. This application manages sales transactions, inventory updates, and generates sales reports, designed with a focus on data integrity and clean architecture.

---

## 🚀 Key Features

* **Transaction Management:** Handles sales operations with automatic total calculation.
* **Inventory Control:** Real-time stock deduction upon successful sales.
* **Data Integrity:** Implements **ACID Transactions** (Commit/Rollback) to prevent data inconsistency or "Database Locked" errors.
* **Sales History:** A reporting module for admins to view past transactions (ID, Date, Total, User).
* **User Roles:** Supports different operations based on user login (Cashier/Admin).

---

## 🛠️ Technical Stack

* **Language:** Java (JDK 8+)
* **Database:** SQLite
* **Architecture:** MVC & DAO Design Pattern
* **Data Access:** JDBC (Java Database Connectivity)
* **Tools:** IntelliJ IDEA

---

## 📂 Project Structure

The project follows the **DAO (Data Access Object)** design pattern to separate business logic from database operations:

```text
src
├── com.pos.dao          # Interfaces for data access (SaleDAO, ProductDAO)
├── com.pos.sqlite       # Concrete implementations using JDBC & SQLite
├── com.pos.models       # POJO classes (Sale, SaleItem, Product, User)
└── Main.java            # Application entry point & CLI Logic