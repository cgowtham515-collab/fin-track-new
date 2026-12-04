# FinTrack – Modular Banking Operations Simulator

A complete, modular **Java Swing + MySQL (JDBC) + Maven** banking operations simulator designed for clean architecture, transaction safety, and ease of demonstration.

---

## 1. Project Structure

```text
fin track/
├── pom.xml
├── README.md
├── sql/
│   └── fintrack_schema.sql
└── src/
    ├── main/
    │   ├── java/com/fintrack/
    │   │   ├── Main.java
    │   │   ├── config/
    │   │   │   └── DatabaseConnection.java
    │   │   ├── model/
    │   │   │   ├── User.java
    │   │   │   ├── Account.java
    │   │   │   └── Transaction.java
    │   │   ├── dao/
    │   │   │   ├── UserDAO.java
    │   │   │   ├── AccountDAO.java
    │   │   │   └── TransactionDAO.java
    │   │   ├── service/
    │   │   │   ├── AuthenticationService.java
    │   │   │   ├── BankingService.java
    │   │   │   └── TransactionService.java
    │   │   ├── ui/
    │   │   │   ├── UITheme.java
    │   │   │   ├── LoginFrame.java
    │   │   │   ├── RegisterFrame.java
    │   │   │   ├── DashboardFrame.java
    │   │   │   ├── CreateAccountFrame.java
    │   │   │   ├── DepositFrame.java
    │   │   │   ├── WithdrawFrame.java
    │   │   │   ├── TransferFrame.java
    │   │   │   ├── BalanceFrame.java
    │   │   │   └── TransactionHistoryFrame.java
    │   │   └── util/
    │   │       ├── ValidationUtil.java
    │   │       └── AccountNumberGenerator.java
    │   └── resources/
    │       └── db.properties
    └── test/
        └── java/com/fintrack/
            └── ValidationAndModelTest.java
```

---

## 2. Implemented Modules

1. **User Registration (`RegisterFrame`, `AuthenticationService`, `UserDAO`)**: Validates full name, email, phone, username, and password; blocks duplicate usernames/emails; stores salted SHA-256 password hashes.
2. **Login & Authentication (`LoginFrame`, `AuthenticationService`)**: Verifies credentials via MySQL `PreparedStatement`, handles invalid login retries, and provides Logout from the dashboard.
3. **Dashboard (`DashboardFrame`)**: Navy/white/light-blue modern Swing dashboard showing welcome message, active account selector, Account Number, Current Balance, Account Type, Quick Actions, Recent Transactions, and Account Details.
4. **Account Creation (`CreateAccountFrame`, `BankingService`, `AccountNumberGenerator`)**: Generates unique `FTxxxxxxxxxx` account numbers for `SAVINGS` and `CURRENT` accounts with optional initial deposit.
5. **Deposit Money (`DepositFrame`, `BankingService`)**: Validates positive amounts, updates account balance transactionally, and records a `DEPOSIT` entry.
6. **Withdraw Money (`WithdrawFrame`, `BankingService`)**: Enforces ownership and sufficient balance checks (balance can never go negative), updates MySQL, and records a `WITHDRAWAL` entry.
7. **Fund Transfer (`TransferFrame`, `BankingService`)**: Validates recipient account and sender balance, locks accounts in deterministic order to avoid deadlocks, executes debit + credit + both `TRANSFER_OUT` and `TRANSFER_IN` records in a single JDBC database transaction.
8. **Balance Enquiry (`BalanceFrame`)**: Queries the latest balance and account holder metadata directly from MySQL.
9. **Transaction History (`TransactionHistoryFrame`, `TransactionService`)**: Displays Transaction ID, Type, Amount, Date & Time, Sender Account, Recipient Account, Description, and Status with account filtering and refresh.

---

## 3. Database Setup (MySQL)

1. Start your MySQL Server (port `3306`).
2. Run the database creation and sample data script:

```sql
SOURCE sql/fintrack_schema.sql;
```
Or execute `sql/fintrack_schema.sql` in **MySQL Workbench**.

3. Configure credentials in `src/main/resources/db.properties`:

```properties
db.url=jdbc:mysql://localhost:3306/fintrack_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC
db.username=root
db.password=your_mysql_password
```
*(You can also override these using environment variables `FINTRACK_DB_URL`, `FINTRACK_DB_USER`, and `FINTRACK_DB_PASSWORD`.)*

---

## 4. Sample Customer Accounts (Pre-Seeded)

| Full Name | Username | Password | Account Number(s) |
|---|---|---|---|
| Aarav Sharma | `aarav` | `Password@123` | `FT1000000001` (SAVINGS, $15,000.00), `FT1000000002` (CURRENT, $42,500.00) |
| Priya Verma | `priya` | `Password@123` | `FT1000000003` (SAVINGS, $25,000.00) |
| Rohan Mehta | `rohan` | `Password@123` | `FT1000000004` (CURRENT, $10,000.00) |

---

## 5. How to Build and Run

### Option A: Maven CLI
```bash
mvn clean compile
mvn exec:java
```
Run tests:
```bash
mvn test
```

### Option B: IntelliJ IDEA / Eclipse / VS Code
1. Open the project folder as a **Maven Project** (`pom.xml`).
2. Wait for Maven to download `mysql-connector-j` (version `8.4.0`).
3. Ensure MySQL is running and `sql/fintrack_schema.sql` has been imported.
4. Run `com.fintrack.Main`.
