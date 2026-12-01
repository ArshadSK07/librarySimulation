# Library Management System (Java + JDBC + MySQL)

A beginner-friendly console application demonstrating JDBC fundamentals with a layered architecture (`model`, `dao`, `service`, `util`, `exception`).

## Project Structure

```text
library simulation/
├── pom.xml
├── sql/
│   └── schema.sql
└── src/main/
    ├── java/com/librarysys/
    │   ├── Main.java
    │   ├── model/       # Book, Member, Loan, Fine
    │   ├── util/        # DBConnection
    │   ├── exception/   # BookNotAvailableException, MemberNotFoundException
    │   ├── dao/         # BookDAO(+Impl), MemberDAO(+Impl), LoanDAO(+Impl), FineDAO(+Impl)
    │   └── service/     # LibraryService (transactions)
    └── resources/
        ├── db.properties.example
        └── db.properties          # Your local credentials (git-ignored)
```

## Setup Steps

1. **Create the MySQL Database**
   - Open MySQL Workbench (or `mysql` CLI) and run [`sql/schema.sql`](sql/schema.sql).

2. **Configure Database Credentials**
   - Copy `src/main/resources/db.properties.example` to `src/main/resources/db.properties` and set your MySQL `username` and `password`.

3. **Load Maven Dependencies (IntelliJ)**
   - Right-click `pom.xml` -> **Maven** -> **Reload Project** to download `mysql-connector-j`.
   - Ensure `src/main/resources` is marked as **Resources Root**.

4. **Run the Application**
   - Run `com.librarysys.Main` from IntelliJ.

## JDBC Concepts Demonstrated

- **DriverManager & External Config:** `DBConnection.getConnection()` reads `db.properties` and returns a fresh `Connection` on every call.
- **DAO Pattern & `PreparedStatement`:** All SQL queries live in `com.librarysys.dao.*Impl`, parameterized to prevent SQL injection.
- **Transactions (`commit` / `rollback`):** `LibraryService.issueBook()` and `LibraryService.returnBook()` share one `Connection` across multiple DAO calls with `setAutoCommit(false)`.
- **Batch Processing:** `BookDAOImpl.addBatch()` inserts multiple books in one batch.
- **`try-with-resources`:** Automatically closes `Connection`, `PreparedStatement`, and `ResultSet` objects.
