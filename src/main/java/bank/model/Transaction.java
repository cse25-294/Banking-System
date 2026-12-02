package bank.model;

import java.time.LocalDateTime;

public class Transaction {
    private final String accountNumber;
    private final String type;
    private final double amount;
    private final double balanceAfter;
    private final String description;
    private final LocalDateTime timestamp;

    public Transaction(String accountNumber, String type, double amount, double balanceAfter, String description) {
        this(accountNumber, type, amount, balanceAfter, description, LocalDateTime.now());
    }

    public Transaction(String accountNumber, String type, double amount, double balanceAfter,
                       String description, LocalDateTime timestamp) {
        this.accountNumber = accountNumber;
        this.type = type;
        this.amount = amount;
        this.balanceAfter = balanceAfter;
        this.description = description;
        this.timestamp = timestamp;
    }

    public String getAccountNumber() { return accountNumber; }
    public String getType() { return type; }
    public double getAmount() { return amount; }
    public double getBalanceAfter() { return balanceAfter; }
    public String getDescription() { return description; }
    public LocalDateTime getTimestamp() { return timestamp; }
}
