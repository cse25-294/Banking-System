package bank.model;

import java.time.LocalDate;

public class ChequeAccount extends Account {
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

    @Override
    public String getAccountType() {
        return "Cheque Account";
    }
}
