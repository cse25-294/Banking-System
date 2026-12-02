package bank.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class Database {
    private static final String URL = "jdbc:h2:./data/bankingdb;AUTO_SERVER=TRUE";
    private static final String USER = "sa";
    private static final String PASSWORD = "";

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    public static void init() {
        try (Connection conn = getConnection(); Statement s = conn.createStatement()) {
            s.execute("""
                CREATE TABLE IF NOT EXISTS customers (
                    customer_id   VARCHAR(20)  PRIMARY KEY,
                    password_hash VARCHAR(128) NOT NULL,
                    full_name     VARCHAR(100) NOT NULL DEFAULT ''
                )
                """);
            createAccountsTable(s);
            s.execute("""
                CREATE TABLE IF NOT EXISTS transactions (
                    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
                    account_number  VARCHAR(20)  NOT NULL,
                    tx_type         VARCHAR(30)  NOT NULL,
                    amount          DECIMAL(15,2) NOT NULL,
                    balance_after   DECIMAL(15,2) NOT NULL,
                    description     VARCHAR(255),
                    created_at      TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
                    FOREIGN KEY (account_number) REFERENCES accounts(account_number) ON DELETE CASCADE
                )
                """);
            s.execute("""
                MERGE INTO customers (customer_id, password_hash, full_name)
                KEY(customer_id)
                VALUES ('CUST001', '240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9', 'Demo Customer')
                """);
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to initialize database", e);
        }
    }

    public static void createAccountsTable(Statement s) throws SQLException {
        s.execute("""
            CREATE TABLE IF NOT EXISTS accounts (
                account_number  VARCHAR(20)   PRIMARY KEY,
                customer_id     VARCHAR(20)   NOT NULL,
                account_type    VARCHAR(12)   NOT NULL
                    CHECK (account_type IN ('SAVINGS','INVESTMENT','CHEQUE')),
                balance         DECIMAL(15,2) NOT NULL CHECK (balance >= 0),
                branch          VARCHAR(50)   NOT NULL,
                date_opened     DATE          NOT NULL,
                interest_rate   DECIMAL(6,4),
                min_deposit     DECIMAL(15,2),
                employer_name   VARCHAR(100),
                employer_address VARCHAR(200),
                FOREIGN KEY (customer_id) REFERENCES customers(customer_id) ON DELETE CASCADE,
                CHECK (account_type <> 'CHEQUE' OR (employer_name IS NOT NULL AND employer_address IS NOT NULL))
            )
            """);
    }

    public static void transaction(Runnable action) {
        try (Connection conn = getConnection()) {
            boolean prevAutoCommit = conn.getAutoCommit();
            conn.setAutoCommit(false);
            try {
                action.run();
                conn.commit();
            } catch (RuntimeException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(prevAutoCommit);
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Database transaction failed", e);
        }
    }
}
