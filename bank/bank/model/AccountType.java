package bank.model;

/** The three kinds of account the bank offers. */
public enum AccountType {
    SAVINGS("Savings Account"),
    INVESTMENT("Investment Account"),
    CHEQUE("Cheque Account");

    private final String label;
    AccountType(String label) { this.label = label; }

    @Override public String toString() { return label; }
}
