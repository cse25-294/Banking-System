package bank.model;

import java.time.LocalDate;

/**
 * INHERITANCE: extends Account. INTERFACE: implements InterestBearing only,
 * so a savings account has no withdraw() at all - the rule is enforced by the type system.
 */
public class SavingsAccount extends Account implements InterestBearing {
    public static final double RATE = 0.0005;   // 0.05 % per month
    private final double rate = RATE;

    /** Opens a new savings account (initial deposit is optional). */
    public SavingsAccount(String accountNumber, Customer owner, String branch, double initialDeposit) {
        super(accountNumber, owner, branch, LocalDate.now(), 0);
        if (initialDeposit > 0) deposit(initialDeposit, "Opening deposit");
    }

    /** Re-creates a stored account (OVERLOADED constructor, used by the DAO). */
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

    @Override public String getAccountType() { return AccountType.SAVINGS.toString(); }

    @Override public String toString() { return super.toString() + String.format(" rate=%.2f%%/month", rate * 100); }
}
