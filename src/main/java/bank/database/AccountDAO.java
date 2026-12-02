package bank.database;

import bank.model.Account;
import bank.model.ChequeAccount;
import bank.model.Customer;
import bank.model.InvestmentAccount;
import bank.model.SavingsAccount;
import bank.model.Transaction;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class AccountDAO {
    private final CustomerDAO customerDAO = new CustomerDAO();

    public List<Account> findAll() {
        String sql = "SELECT * FROM accounts ORDER BY account_number";
        List<Account> results = new ArrayList<>();
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                mapAccount(rs).ifPresent(results::add);
            }
            return results;
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to load accounts", e);
        }
    }

    public Optional<Account> findByNumber(String accountNumber) {
        if (accountNumber == null || accountNumber.isBlank()) {
            return Optional.empty();
        }
        String sql = "SELECT * FROM accounts WHERE account_number = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, accountNumber.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapAccount(rs);
                }
            }
            return Optional.empty();
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to find account " + accountNumber, e);
        }
    }

    private Optional<Account> mapAccount(ResultSet rs) throws SQLException {
        String accountNumber = rs.getString("account_number");
        String customerId = rs.getString("customer_id");
        String accountType = rs.getString("account_type");
        double balance = rs.getDouble("balance");
        String branch = rs.getString("branch");
        Date sqlDate = rs.getDate("date_opened");
        LocalDate dateOpened = sqlDate != null ? sqlDate.toLocalDate() : LocalDate.now();

        Customer owner = customerDAO.findByUsername(customerId).orElse(null);
        if (owner == null || accountType == null) {
            return Optional.empty();
        }

        Account account = switch (accountType.trim().toUpperCase()) {
            case "SAVINGS" -> new SavingsAccount(accountNumber, owner, branch, dateOpened, balance);
            case "INVESTMENT" -> new InvestmentAccount(accountNumber, owner, branch, dateOpened, balance);
            case "CHEQUE" -> new ChequeAccount(
                accountNumber,
                owner,
                branch,
                dateOpened,
                balance,
                rs.getString("employer_name"),
                rs.getString("employer_address")
            );
            default -> null;
        };

        if (account != null) {
            account.loadTransactions(findTransactionsByAccount(accountNumber));
        }
        return Optional.ofNullable(account);
    }

    private List<Transaction> findTransactionsByAccount(String accountNumber) {
        String sql = """
            SELECT account_number, tx_type, amount, balance_after, description
            FROM transactions
            WHERE account_number = ?
            ORDER BY id ASC
            """;
        List<Transaction> list = new ArrayList<>();
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, accountNumber);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new Transaction(
                        rs.getString("account_number"),
                        rs.getString("tx_type"),
                        rs.getDouble("amount"),
                        rs.getDouble("balance_after"),
                        rs.getString("description")
                    ));
                }
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to load transactions for " + accountNumber, e);
        }
        return list;
    }

    public boolean hasInterestFor(String accountNumber, YearMonth month) {
        String sql = """
            SELECT COUNT(*) FROM transactions
            WHERE account_number = ?
              AND tx_type = 'INTEREST'
              AND FORMATDATETIME(created_at, 'yyyy-MM') = ?
            """;
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, accountNumber);
            ps.setString(2, month.toString());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            return false;
        }
    }

    public void update(Account account) {
        if (account == null) return;
        String sql = "UPDATE accounts SET balance = ? WHERE account_number = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDouble(1, account.getBalance());
            ps.setString(2, account.getAccountNumber());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to update account " + account.getAccountNumber(), e);
        }
    }

    public void saveTransaction(Transaction tx) {
        if (tx == null) return;
        String sql = """
            INSERT INTO transactions (account_number, tx_type, amount, balance_after, description)
            VALUES (?, ?, ?, ?, ?)
            """;
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, tx.getAccountNumber());
            ps.setString(2, tx.getType());
            ps.setDouble(3, tx.getAmount());
            ps.setDouble(4, tx.getBalanceAfter());
            ps.setString(5, tx.getDescription());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to save transaction", e);
        }
    }
}
