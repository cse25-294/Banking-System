package bank.model;

public class InterestResult {
    private final String accountNumber;
    private final String accountType;
    private final double interestPaid;
    private final String status;
    private final int attempts;

    public InterestResult(String accountNumber, String accountType, double interestPaid, String status, int attempts) {
        this.accountNumber = accountNumber;
        this.accountType = accountType;
        this.interestPaid = interestPaid;
        this.status = status;
        this.attempts = attempts;
    }

    public String getAccountNumber() { return accountNumber; }
    public String getAccountType() { return accountType; }
    public double getInterestPaid() { return interestPaid; }
    public String getStatus() { return status; }
    public int getAttempts() { return attempts; }
}
