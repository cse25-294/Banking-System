package bank.model;

import java.time.LocalDateTime;
import java.util.UUID;

/** A single money movement on an account. Immutable. Composed by {@link Account}. */
public class Transaction {
    private final String id;
    private final String accountNumber;
    private final String type;          // DEPOSIT, WITHDRAWAL, INTEREST
    private final double amount;
    private final LocalDateTime timestamp;
    private final double newBalance;
    private final String note;

    /** Creates a brand-new transaction stamped with the current time. */
    public Transaction(String accountNumber, String type, double amount, double newBalance, String note) {
        this(UUID.randomUUID().toString(), accountNumber, type, amount, LocalDateTime.now(), newBalance, note);
    }

    /** Re-creates a stored transaction (used by the DAO). */
    public Transaction(String id, String accountNumber, String type, double amount,
                       LocalDateTime timestamp, double newBalance, String note) {
        this.id = id;
        this.accountNumber = accountNumber;
        this.type = type;
        this.amount = amount;
        this.timestamp = timestamp;
        this.newBalance = newBalance;
        this.note = note;
    }

    public String getId() { return id; }
    /** The account this transaction belongs to. */
    public String getAccount() { return accountNumber; }
    public String getAccountNumber() { return accountNumber; }
    public String getType() { return type; }
    public double getAmount() { return amount; }
    public LocalDateTime getTimestamp() { return timestamp; }
    public double getNewBalance() { return newBalance; }
    public String getNote() { return note; }

    @Override public String toString() {
        return String.format("%s %s %.2f (balance %.2f)", timestamp, type, amount, newBalance);
    }
}
