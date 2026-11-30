package bank.dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Owns the JDBC connection and the schema. The app is single-user/desktop, so one shared connection
 * is used; {@link #transaction(SqlWork)} makes a group of statements commit or roll back together.
 */
public final class Database {
    public static final String DEFAULT_URL = "jdbc:h2:./data/bankdb";

    private static Connection connection;

    private Database() {}

    @FunctionalInterface
    public interface SqlWork { void run() throws Exception; }

    public static synchronized void init(String jdbcUrl) {
        close();
        try {
            connection = DriverManager.getConnection(jdbcUrl, "sa", "");
            createSchema();
        } catch (SQLException e) {
            throw new DataAccessException("Cannot open database " + jdbcUrl, e);
        }
    }

    public static synchronized Connection getConnection() {
        if (connection == null) throw new IllegalStateException("Database.init() has not been called.");
        return connection;
    }

    public static synchronized void close() {
        if (connection != null) {
            try { connection.close(); } catch (SQLException ignored) { }
            connection = null;
        }
    }

    /** Runs the work as ONE database transaction: all statements succeed or none do. */
    public static synchronized void transaction(SqlWork work) {
        Connection c = getConnection();
        try {
            boolean previous = c.getAutoCommit();
            c.setAutoCommit(false);
            try {
                work.run();
                c.commit();
            } catch (Exception e) {
                c.rollback();
                if (e instanceof RuntimeException re) throw re;
                throw new DataAccessException("Transaction failed", e);
            } finally {
                c.setAutoCommit(previous);
            }
        } catch (SQLException e) {
            throw new DataAccessException("Transaction failed", e);
        }
    }

    private static void createSchema() throws SQLException {
        try (Statement s = connection.createStatement()) {
            s.execute("""
                CREATE TABLE IF NOT EXISTS customers (
                    customer_id   VARCHAR(20)  PRIMARY KEY,
                    first_name    VARCHAR(50)  NOT NULL,
                    surname       VARCHAR(50)  NOT NULL,
                    address       VARCHAR(200) NOT NULL,
                    phone_number  VARCHAR(20)  NOT NULL,
                    password_hash VARCHAR(200) NOT NULL
                )""");
            s.execute("""
                CREATE TABLE IF NOT EXISTS accounts (
                    account_number   VARCHAR(20)   PRIMARY KEY,
                    customer_id      VARCHAR(20)   NOT NULL,
                    account_type     VARCHAR(12)   NOT NULL
                                     CHECK (account_type IN ('SAVINGS','INVESTMENT','CHEQUE')),
                    balance          DECIMAL(15,2) NOT NULL CHECK (balance >= 0),
                    branch           VARCHAR(50)   NOT NULL,
                    date_opened      DATE          NOT NULL,
                    interest_rate    DECIMAL(6,4),
                    min_deposit      DECIMAL(15,2),
                    employer_name    VARCHAR(100),
                    employer_address VARCHAR(200),
                    FOREIGN KEY (customer_id) REFERENCES customers(customer_id) ON DELETE CASCADE,
                    CHECK (account_type <> 'CHEQUE' OR (employer_name IS NOT NULL AND employer_address IS NOT NULL))
                )""");
            s.execute("""
                CREATE TABLE IF NOT EXISTS transactions (
                    transaction_id VARCHAR(36)   PRIMARY KEY,
                    account_number VARCHAR(20)   NOT NULL,
                    txn_type       VARCHAR(15)   NOT NULL,
                    amount         DECIMAL(15,2) NOT NULL CHECK (amount > 0),
                    txn_timestamp  TIMESTAMP     NOT NULL,
                    new_balance    DECIMAL(15,2) NOT NULL,
                    note           VARCHAR(200),
                    FOREIGN KEY (account_number) REFERENCES accounts(account_number) ON DELETE CASCADE
                )""");
        }
    }
}
