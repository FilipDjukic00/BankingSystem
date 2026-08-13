# BankingSystem

A **Java console banking application** developed as a **Junior Backend Portfolio Project** using **Maven, JDBC and Microsoft SQL Server**.

The project demonstrates **object-oriented design, layered architecture, database persistence, transaction handling, JSON serialization and automated testing** through a realistic banking domain.

---

## Quick Start

```bash
git clone <repository-url>
cd BankingSystem
mvn clean test
```

To run the application:

1. Create `BankingSystemDB` in **SQL Server Express (SQLEXPRESS)**.
2. Copy `config/database.properties.example` to `config/database.properties`.
3. Enter your local SQL Server credentials.
4. Run `Main.java`.

---

## Main Features

```text
=== MAIN MENU ===

1. Deposit
2. Withdraw
3. Apply interest
4. Show account report
5. Transfer money
6. Show last transactions
7. Show my transactions
8. Save and exit
```

### Supported operations

* PIN-based account authentication
* Create and load accounts
* Deposits and withdrawals
* Money transfers between accounts
* Overdraft support for checking accounts
* Interest calculation for savings accounts
* 15% interest tax for foreign-currency savings accounts
* Transaction history stored in SQL Server
* Account reports using JSON persistence

---

## Tech Stack

| Technology             | Purpose                         |
| ---------------------- | ------------------------------- |
| **Java**               | Application logic and OOP       |
| **Maven**              | Build and dependency management |
| **JDBC**               | Database communication          |
| **SQL Server Express** | Relational database             |
| **Gson 2.11.0**        | JSON serialization              |
| **JUnit 5**            | Automated testing               |
| **Git**                | Version control                 |
| **Apache NetBeans**    | Development environment         |

---

## Architecture

The application follows a layered architecture:

```text
Client (Console UI)
        ↓
Service Layer
        ↓
Repository Layer
        ↓
JDBC
        ↓
SQL Server
```

### Core Layers

**Model**

* `BankAccount`
* `CheckingAccount`
* `SavingsAccount`
* `ForeignCurrencyAccount`
* `ForeignCurrencySavingsAccount`
* `TransactionRecord`

**Service**

* `BankingService`
* `TransferService`
* `TransactionHistoryService`
* `Bankomat`
* `DataManager`

**Repository**

* `AccountRepository`
* `TransactionRepository`

---

## Persistence Strategy

The project intentionally uses a **hybrid persistence model**.

### SQL Server

Used for operational banking data:

* account balances
* account updates
* transfers
* transaction history

### JSON (Gson)

Used for selected local/reporting functionality and to preserve the original JSON-based implementation.

This demonstrates experience with **both relational and file-based persistence**.

---

## Transaction Handling

Transfers are executed through a database transaction:

```text
Update sender
      ↓
Update receiver
      ↓
Save transaction
      ↓
COMMIT
```

If an operation fails, the transaction is **rolled back** to prevent inconsistent account balances.

This is one of the most important backend concepts demonstrated by the project.

---

## Testing

The project contains **JUnit unit tests and SQL integration-style tests** covering:

* account business logic
* interest calculation
* deposits
* transfers
* repository save/update operations
* transaction persistence
* SQL-based transfer execution

Run all tests:

```bash
mvn test
```

Expected result:

```text
BUILD SUCCESS
```

---

## Project Structure

```text
src/
├── main/java/com/filip/bankingsystem
│   ├── database
│   ├── exception
│   ├── model
│   ├── repository
│   ├── service
│   ├── ui
│   └── Main.java
│
└── test/java/com/filip/bankingsystem
    ├── model
    ├── repository
    └── service
```

---

## Configuration

Database credentials are **not committed to Git**.

Tracked file:

```text
config/database.properties.example
```

Ignored local file:

```text
config/database.properties
```

Example configuration:

```properties
db.url=jdbc:sqlserver://localhost:1433;databaseName=BankingSystemDB;encrypt=true;trustServerCertificate=true;
db.username=banking_app
db.password=YOUR_PASSWORD_HERE
```

---

## Future Improvements

A future version could introduce **Spring Boot and REST APIs**.

### Current architecture

```text
Console Client
      ↓
Service
      ↓
Repository
      ↓
JDBC
      ↓
SQL Server
```

### Possible future architecture

```text
REST Controller
        ↓
Service
        ↓
Repository
        ↓
SQL Server
```

### What Spring Boot would replace

* the console-based `Client`
* manual application startup logic
* direct JDBC configuration in `DatabaseConnection`
* part of the repository boilerplate

### Why REST would be useful

A REST API would allow the banking system to be used by:

* web applications
* mobile applications
* frontend frameworks (React, Angular, Vue)

This project intentionally keeps **plain Java + JDBC** to demonstrate understanding of the underlying backend concepts before introducing larger frameworks.

---

## What This Project Demonstrates

* **Object-Oriented Programming**
* **Inheritance & Polymorphism**
* **Interfaces and Abstraction**
* **BigDecimal financial calculations**
* **Repository Pattern**
* **Service Layer**
* **JDBC with PreparedStatement**
* **SQL Server integration**
* **Transaction handling**
* **JSON serialization with Gson**
* **JUnit testing**
* **Git project organization**

---

## Author

**Filip Djukic**

Junior Java / Backend Developer Portfolio Project
