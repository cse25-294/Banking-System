package bank.model;

import java.time.LocalDate;

/** Pays higher interest (5 % monthly), allows withdrawals, needs BWP 500 to open. */
public class InvestmentAccount extends Account implements InterestBearing, Withdrawable {
    public static final double RATE = 0.05;
    public static final double MIN_DEPOSIT = 500.00;
    private final double rate = RATE;
    private final double minDeposit = MIN_DEPOSIT;

    public InvestmentAccount(String accountNumber, Customer owner, String branch, double initialDeposit) {
        super(accountNumber, owner, branch, LocalDate.now(), 0);
        if (Account.round(initialDeposit) < MIN_DEPOSIT)
            throw new BankException(String.format("An investment account needs an initial deposit of at least BWP %.2f.", MIN_DEPOSIT));
        deposit(initialDeposit, "Opening deposit");
    }

    public InvestmentAccount(String accountNumber, Customer owner, String branch, LocalDate opened, double balance) {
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

    @Override public boolean withdraw(double amt) { return debit(amt, "Withdrawal"); }

    public double getRate() { return rate; }
    public double getMinDeposit() { return minDeposit; }

    @Override public String getAccountType() { return AccountType.INVESTMENT.toString(); }

    @Override public String toString() { return super.toString() + String.format(" rate=%.0f%%/month", rate * 100); }
}
