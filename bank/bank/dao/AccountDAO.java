package bank.dao;

import bank.model.*;
import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** CRUD for accounts and their transactions. Rebuilds the right Account subclass from the account_type column. */
public class AccountDAO {
    private final CustomerDAO customerDAO;

    public AccountDAO(CustomerDAO customerDAO) { this.customerDAO = customerDAO; }

    // ---- Create ----
    public void insert(Account a) {
        String sql = "INSERT INTO accounts (account_number, customer_id, account_type, balance, branch, date_opened, "
                   + "interest_rate, min_deposit, employer_name, employer_address) VALUES (?,?,?,?,?,?,?,?,?,?)";
        try (PreparedStatement ps = Database.getConnection().prepareStatement(sql)) {
            ps.setString(1, a.getAccountNumber());
            ps.setString(2, a.getOwner().getCustomerId());
            ps.setString(3, typeOf(a).name());
            ps.setBigDecimal(4, java.math.BigDecimal.valueOf(a.getBalance()));
            ps.setString(5, a.getBranch());
            ps.setDate(6, Date.valueOf(a.getDateOpened()));
            ps.setNull(7, Types.DECIMAL);
            ps.setNull(8, Types.DECIMAL);
            ps.setNull(9, Types.VARCHAR);
            ps.setNull(10, Types.VARCHAR);
            if (a instanceof SavingsAccount s) ps.setBigDecimal(7, java.math.BigDecimal.valueOf(s.getRate()));
            if (a instanceof InvestmentAccount i) {
                ps.setBigDecimal(7, java.math.BigDecimal.valueOf(i.getRate()));
                ps.setBigDecimal(8, java.math.BigDecimal.valueOf(i.getMinDeposit()));
            }
            if (a instanceof ChequeAccount c) {
                ps.setString(9, c.getEmployerName());
                ps.setString(10, c.getEmployerAddress());
            }
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("Could not save account " + a.getAccountNumber(), e);
        }
    }

    public void saveTransaction(Transaction t) {
        String sql = "INSERT INTO transactions (transaction_id, account_number, txn_type, amount, txn_timestamp, new_balance, note) VALUES (?,?,?,?,?,?,?)";
        try (PreparedStatement ps = Database.getConnection().prepareStatement(sql)) {
            ps.setString(1, t.getId());
            ps.setString(2, t.getAccountNumber());
            ps.setString(3, t.getType());
            ps.setBigDecimal(4, java.math.BigDecimal.valueOf(t.getAmount()));
            ps.setTimestamp(5, Timestamp.valueOf(t.getTimestamp()));
            ps.setBigDecimal(6, java.math.BigDecimal.valueOf(t.getNewBalance()));
            ps.setString(7, t.getNote());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("Could not save transaction " + t.getId(), e);
        }
    }

    // ---- Read ----
    public Optional<Account> findByNumber(String accountNumber) {
        try (PreparedStatement ps = Database.getConnection().prepareStatement("SELECT * FROM accounts WHERE account_number = ?")) {
            ps.setString(1, accountNumber);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return Optional.empty();
                Customer owner = customerDAO.findById(rs.getString("customer_id"))
                        .orElseThrow(() -> new DataAccessException("Account has no owner", null));
                return Optional.of(withHistory(map(rs, owner)));
            }
        } catch (SQLException e) {
            throw new DataAccessException("Could not read account " + accountNumber, e);
        }
    }

    /** Loads every account of the customer and attaches them to the Customer object. */
    public List<Account> findByCustomer(Customer customer) {
        List<Account> list = new ArrayList<>();
        try (PreparedStatement ps = Database.getConnection().prepareStatement(
                "SELECT * FROM accounts WHERE customer_id = ? ORDER BY account_number")) {
            ps.setString(1, customer.getCustomerId());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs, customer));
            }
        } catch (SQLException e) {
            throw new DataAccessException("Could not list accounts of " + customer.getCustomerId(), e);
        }
        for (Account a : list) {
            withHistory(a);
            customer.addAccount(a);
        }
        return list;
    }

    public List<Account> findAll() {
        List<Account> list = new ArrayList<>();
        for (Customer c : customerDAO.findAll()) list.addAll(findByCustomer(c));
        return list;
    }

    public List<Transaction> findTransactions(String accountNumber) {
        List<Transaction> list = new ArrayList<>();
        try (PreparedStatement ps = Database.getConnection().prepareStatement(
                "SELECT * FROM transactions WHERE account_number = ? ORDER BY txn_timestamp")) {
            ps.setString(1, accountNumber);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new Transaction(rs.getString("transaction_id"), rs.getString("account_number"),
                            rs.getString("txn_type"), rs.getBigDecimal("amount").doubleValue(),
                            rs.getTimestamp("txn_timestamp").toLocalDateTime(),
                            rs.getBigDecimal("new_balance").doubleValue(), rs.getString("note")));
                }
            }
        } catch (SQLException e) {
            throw new DataAccessException("Could not read transactions of " + accountNumber, e);
        }
        return list;
    }

    /** True if an INTEREST transaction was already recorded for the account in the given month. */
    public boolean hasInterestFor(String accountNumber, YearMonth month) {
        String sql = "SELECT COUNT(*) FROM transactions WHERE account_number = ? AND txn_type = 'INTEREST' "
                   + "AND txn_timestamp >= ? AND txn_timestamp < ?";
        try (PreparedStatement ps = Database.getConnection().prepareStatement(sql)) {
            ps.setString(1, accountNumber);
            ps.setTimestamp(2, Timestamp.valueOf(month.atDay(1).atStartOfDay()));
            ps.setTimestamp(3, Timestamp.valueOf(month.plusMonths(1).atDay(1).atStartOfDay()));
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            throw new DataAccessException("Could not check interest for " + accountNumber, e);
        }
    }

    /** Next free account number: 1000000001, 1000000002 ... */
    public String nextAccountNumber() {
        try (Statement st = Database.getConnection().createStatement();
             ResultSet rs = st.executeQuery("SELECT MAX(CAST(account_number AS BIGINT)) FROM accounts")) {
            rs.next();
            long max = rs.getLong(1);
            return String.valueOf(rs.wasNull() ? 1000000001L : max + 1);
        } catch (SQLException e) {
            throw new DataAccessException("Could not generate account number", e);
        }
    }

    // ---- Update ----
    public void update(Account a) {
        try (PreparedStatement ps = Database.getConnection().prepareStatement(
                "UPDATE accounts SET balance = ?, branch = ? WHERE account_number = ?")) {
            ps.setBigDecimal(1, java.math.BigDecimal.valueOf(a.getBalance()));
            ps.setString(2, a.getBranch());
            ps.setString(3, a.getAccountNumber());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("Could not update account " + a.getAccountNumber(), e);
        }
    }

    // ---- Delete (transactions go with the account: ON DELETE CASCADE) ----
    public void delete(String accountNumber) {
        try (PreparedStatement ps = Database.getConnection().prepareStatement("DELETE FROM accounts WHERE account_number = ?")) {
            ps.setString(1, accountNumber);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("Could not delete account " + accountNumber, e);
        }
    }

    // ---- mapping helpers ----
    private Account withHistory(Account a) {
        a.loadTransactions(findTransactions(a.getAccountNumber()));
        return a;
    }

    private Account map(ResultSet rs, Customer owner) throws SQLException {
        String no = rs.getString("account_number");
        String branch = rs.getString("branch");
        LocalDate opened = rs.getDate("date_opened").toLocalDate();
        double balance = rs.getBigDecimal("balance").doubleValue();
        return switch (AccountType.valueOf(rs.getString("account_type"))) {
            case SAVINGS -> new SavingsAccount(no, owner, branch, opened, balance);
            case INVESTMENT -> new InvestmentAccount(no, owner, branch, opened, balance);
            case CHEQUE -> new ChequeAccount(no, owner, branch, opened, balance,
                    rs.getString("employer_name"), rs.getString("employer_address"));
        };
    }

    private static AccountType typeOf(Account a) {
        if (a instanceof SavingsAccount) return AccountType.SAVINGS;
        if (a instanceof InvestmentAccount) return AccountType.INVESTMENT;
        if (a instanceof ChequeAccount) return AccountType.CHEQUE;
        throw new IllegalArgumentException("Unknown account type: " + a.getClass());
    }
}
