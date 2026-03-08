# Java Menu Driven Banking System

## Project Overview

The Java Menu Driven Banking System is a desktop application developed to simulate basic banking operations using Java and MySQL. The system provides a graphical user interface that allows users to perform essential banking tasks such as customer registration, fund transfers, loan management, and updating customer details.

The application uses JDBC to establish a connection between the Java program and the MySQL database. All banking data is stored and managed in the database named **banking_lumo**, which contains tables for customers, accounts, loans, and transactions. The project demonstrates the integration of Java GUI programming with database management systems to build a simple banking management solution.

---

## Features

The system provides the following banking functionalities:

- Customer registration with account creation
- Fund transfer between two account IDs
- Loan insertion and management
- Loan part payment with two options: EMI reduction and tenure reduction
- Updating customer mobile number
- Updating customer date of birth
- Updating customer address
- Displaying database tables using a graphical interface
- Menu driven navigation with back option for each function

---

## Technologies Used

**Programming Language**
- Java

**Database**
- MySQL

**Database Connectivity**
- JDBC (Java Database Connectivity)

**User Interface**
- Java Swing

**Development Environment**
- Visual Studio Code

**Version Control**
- Git and GitHub

---

## Database Information

**Database Name:** banking_lumo

The project uses the following tables:

### Customer Table
Stores customer personal details.

Columns:
- customer_id
- name
- mobile
- dob
- address

### Accounts Table
Stores bank account information.

Columns:
- account_id
- customer_id
- balance
- account_type

### Loans Table
Stores loan details for customers.

Columns:
- loan_id
- customer_id
- principal_amount
- interest_rate
- tenure_months

### Transactions Table
Stores records of fund transfers.

Columns:
- transaction_id
- from_account
- to_account
- amount

---

## Loan Part Payment Logic

The system allows users to perform loan part payments. The interest is calculated using the **Simple Interest formula**:

Simple Interest = (Principal × Rate × Time) / 100

Based on the option selected by the user, the system performs the following calculations:

1. **EMI Reduction**  
   The monthly EMI amount is reduced while keeping the loan tenure constant.

2. **Tenure Reduction**  
   The loan tenure is reduced while keeping the EMI amount constant.

The updated loan amount and the monthly payment values are calculated and displayed to the user.

---

## Project Structure

```
Java-Banking-System
│
├── src
│   ├── JavaBankingGui.java
│   └── JavaBankingMenuApp.java
│
├── lib
│   └── mysql-connector-j.jar
│
└── README.md
```

---

## How to Run the Project

1. Install Java Development Kit (JDK).
2. Install MySQL Server and create the database **banking_lumo**.
3. Create the required tables in the database.
4. Download and include the MySQL JDBC connector jar file.
5. Open the project in Visual Studio Code or any Java IDE.
6. Ensure the database connection details are correct in the program.
7. Run the main Java GUI file.

---

## Learning Outcomes

This project demonstrates:

- Implementation of menu driven applications in Java
- Database connectivity using JDBC
- Integration of Java Swing for GUI development
- Performing CRUD operations with MySQL
- Designing a basic banking management system

---

## Future Enhancements

Possible improvements to the system include:

- User authentication and login system
- Advanced loan calculation using compound interest
- Transaction history filtering
- Graphical dashboards for account summaries
- Web based banking interface
