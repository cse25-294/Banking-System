package bank.model;

import java.time.LocalDate;

/** Salary account. Only for working people, so employer details are mandatory. No interest. */
public class ChequeAccount extends Account implements Withdrawable {
    private final String employerName;
    private final String employerAddress;

    public ChequeAccount(String accountNumber, Customer owner, String branch, double initialDeposit,
                         String employerName, String employerAddress) {
        super(accountNumber, owner, branch, LocalDate.now(), 0);
        requireEmployer(employerName, employerAddress);
        this.employerName = employerName.trim();
        this.employerAddress = employerAddress.trim();
        if (initialDeposit > 0) deposit(initialDeposit, "Opening deposit");
    }

    public ChequeAccount(String accountNumber, Customer owner, String branch, LocalDate opened, double balance,
                         String employerName, String employerAddress) {
        super(accountNumber, owner, branch, opened, balance);
        requireEmployer(employerName, employerAddress);
        this.employerName = employerName;
        this.employerAddress = employerAddress;
    }

    private static void requireEmployer(String name, String address) {
        if (name == null || name.isBlank() || address == null || address.isBlank())
            throw new BankException("A cheque account needs the employer's name and address (only working people may open one).");
    }

    @Override public boolean withdraw(double amt) { return debit(amt, "Withdrawal"); }

    public String getEmployerName() { return employerName; }
    public String getEmployerAddress() { return employerAddress; }

    @Override public String getAccountType() { return AccountType.CHEQUE.toString(); }

    @Override public String toString() { return super.toString() + " employer=" + employerName; }
}
