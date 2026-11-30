package bank.model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * ABSTRACTION: the general idea of a bank account. Cannot be instantiated.
 * ENCAPSULATION: state is protected/private; it changes only through deposit/withdraw/interest.
 * An account cannot exist without an owning Customer (enforced in the constructor).
 */
public abstract class Account {
    protected String accountNumber;
    protected double balance;
    protected String branch;
    protected LocalDate dateOpened;
    private final Customer owner;
    private final List<Transaction> transactions = new ArrayList<>();

    protected Account(String accountNumber, Customer owner, String branch, LocalDate dateOpened, double balance) {
        if (owner == null) throw new BankException("An account cannot exist without a customer.");
        if (accountNumber == null || accountNumber.isBlank()) throw new BankException("Account number is required.");
        if (balance < 0) throw new BankException("Balance cannot be negative.");
        this.accountNumber = accountNumber;
        this.owner = owner;
        this.branch = (branch == null || branch.isBlank()) ? "Gaborone Main" : branch;
        this.dateOpened = dateOpened == null ? LocalDate.now() : dateOpened;
        this.balance = round(balance);
    }

    // ---- OVERLOADING: two deposit methods with different parameter lists ----
    public Transaction deposit(double amt) {
        return deposit(amt, "Deposit");
    }

    public Transaction deposit(double amt, String note) {
        requirePositive(amt);
        balance = round(balance + amt);
        return record("DEPOSIT", amt, note);
    }

    /** Subclasses call this to take money out. Returns false when funds are insufficient. */
    protected boolean debit(double amt, String note) {
        requirePositive(amt);
        if (round(amt) > balance) return false;
        balance = round(balance - amt);
        record("WITHDRAWAL", amt, note);
        return true;
    }

    protected Transaction record(String type, double amt, String note) {
        Transaction t = new Transaction(accountNumber, type, round(amt), balance, note);
        transactions.add(t);
        return t;
    }

    /** POLYMORPHISM: each subclass reports its own type. */
    public abstract String getAccountType();

    public double getBalance() { return balance; }
    public String getAccountNumber() { return accountNumber; }
    public String getBranch() { return branch; }
    public LocalDate getDateOpened() { return dateOpened; }
    public Customer getOwner() { return owner; }

    public List<Transaction> getTransactions() { return Collections.unmodifiableList(transactions); }

    public Transaction getLastTransaction() {
        return transactions.isEmpty() ? null : transactions.get(transactions.size() - 1);
    }

    /** Used by the DAO to attach stored history when an account is loaded. */
    public void loadTransactions(List<Transaction> stored) {
        transactions.clear();
        transactions.addAll(stored);
    }

    @Override public String toString() {
        return String.format("%s [%s] balance=BWP %.2f", getAccountType(), accountNumber, balance);
    }

    // ---- helpers ----
    public static double round(double v) {
        return BigDecimal.valueOf(v).setScale(2, RoundingMode.HALF_UP).doubleValue();
    }

    protected static void requirePositive(double amt) {
        if (Double.isNaN(amt) || Double.isInfinite(amt) || round(amt) <= 0)
            throw new IllegalArgumentException("Amount must be a positive number.");
    }
}
