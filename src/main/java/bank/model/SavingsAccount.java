package bank.model;

import java.time.LocalDate;

public class SavingsAccount extends Account implements InterestBearing {
    public static final double RATE = 0.0005;
    private final double rate = RATE;

    public SavingsAccount(String accountNumber, Customer owner, String branch, double initialDeposit) {
        super(accountNumber, owner, branch, LocalDate.now(), 0);
        if (initialDeposit > 0) deposit(initialDeposit, "Opening deposit");
    }

    public SavingsAccount(String accountNumber, Customer owner, String branch, LocalDate opened, double balance) {
        super(accountNumber, owner, branch, opened, balance);
    }

    @Override public double calculateInterest() { return round(balance * rate); }

    @Override public void payInterest() {
        double interest = calculateInterest();
        if (interest > 0) {
            balance = round(balance + interest);
            record("INTEREST", interest, "Monthly interest");
        }
    }

    public double getRate() { return rate; }

    @Override
    public String getAccountType() {
        return "Savings Account";
    }
}
