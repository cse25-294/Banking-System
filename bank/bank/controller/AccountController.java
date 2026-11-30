package bank.controller;

import bank.dao.AccountDAO;
import bank.dao.Database;
import bank.model.*;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Handles every account request from the views: open account, deposit, withdraw, balances, history.
 * Follows the Deposit sequence diagram: validate -> findByNumber -> account.deposit -> update + saveTransaction.
 */
public class AccountController {
    public static final String DEFAULT_BRANCH = "Gaborone Main";
    private final AccountDAO accountDAO;

    public AccountController(AccountDAO accountDAO) { this.accountDAO = accountDAO; }

    // ---------- open account ----------
    public Account openAccount(Customer customer, AccountType type, String initialDepositText,
                               String employerName, String employerAddress) {
        if (customer == null) throw new BankException("You must be logged in to open an account.");
        if (type == null) throw new BankException("Please choose an account type.");
        double initial = (initialDepositText == null || initialDepositText.isBlank()) ? 0 : parseAmount(initialDepositText);

        String number = accountDAO.nextAccountNumber();
        Account account = switch (type) {
            case SAVINGS -> new SavingsAccount(number, customer, DEFAULT_BRANCH, initial);
            case INVESTMENT -> new InvestmentAccount(number, customer, DEFAULT_BRANCH, initial);
            case CHEQUE -> new ChequeAccount(number, customer, DEFAULT_BRANCH, initial, employerName, employerAddress);
        };
        Database.transaction(() -> {
            accountDAO.insert(account);
            for (Transaction t : account.getTransactions()) accountDAO.saveTransaction(t);
        });
        customer.addAccount(account);
        return account;
    }

    // ---------- deposit (OVERLOADED: text from the GUI, or a number from other code) ----------
    public double deposit(String accountNumber, String amountText) {
        return deposit(accountNumber, parseAmount(amountText));
    }

    public double deposit(String accountNumber, double amt) {
        return deposit(accountNumber, amt, "Deposit");
    }

    public double deposit(String accountNumber, double amt, String note) {
        validateAmount(amt);                                           // 2.1 validate amount
        Account account = find(accountNumber);                         // 2.2 findByNumber
        Database.transaction(() -> {
            Transaction txn = account.deposit(amt, note);              // 2.2.1.1 deposit(amt)
            accountDAO.update(account);                                // 2.2.1.1.2.1 update(account)
            accountDAO.saveTransaction(txn);                           // 2.2.1.1.2.2 saveTransaction(txn)
        });
        return account.getBalance();                                   // showSuccess(bal)
    }

    // ---------- withdraw ----------
    public double withdraw(String accountNumber, String amountText) {
        return withdraw(accountNumber, parseAmount(amountText));
    }

    public double withdraw(String accountNumber, double amt) {
        validateAmount(amt);
        Account account = find(accountNumber);
        if (!(account instanceof Withdrawable w))
            throw new BankException(account.getAccountType() + "s do not allow withdrawals.");
        Database.transaction(() -> {
            if (!w.withdraw(amt))                                      // "Check Sufficient Funds" use case
                throw new BankException(String.format("Insufficient funds. Available balance: BWP %,.2f", account.getBalance()));
            accountDAO.update(account);
            accountDAO.saveTransaction(account.getLastTransaction());
        });
        return account.getBalance();
    }

    /** Lets the view enable/disable the Withdraw button without knowing the account rules. */
    public boolean canWithdraw(Account account) { return account instanceof Withdrawable; }

    // ---------- queries ----------
    public List<Account> getAccounts(Customer customer) { return accountDAO.findByCustomer(customer); }

    public Account getAccount(String accountNumber) { return find(accountNumber); }

    public double getTotalBalance(Customer customer) {
        accountDAO.findByCustomer(customer);
        return customer.getTotalBalance();
    }

    /** Newest first. */
    public List<Transaction> getTransactions(String accountNumber) {
        List<Transaction> list = new ArrayList<>(accountDAO.findTransactions(accountNumber));
        Collections.reverse(list);
        return list;
    }

    // ---------- validation ----------
    public static double parseAmount(String text) {
        if (text == null || text.isBlank()) throw new BankException("Please enter an amount.");
        BigDecimal value;
        try {
            value = new BigDecimal(text.trim().replace(",", ""));
        } catch (NumberFormatException e) {
            throw new BankException("'" + text.trim() + "' is not a valid amount.");
        }
        if (value.scale() > 2) throw new BankException("Amounts can have at most 2 decimal places.");
        double amt = value.doubleValue();
        validateAmount(amt);
        return amt;
    }

    private static void validateAmount(double amt) {
        if (Double.isNaN(amt) || Double.isInfinite(amt) || amt <= 0)
            throw new BankException("Amount must be greater than zero.");
        if (amt > 1_000_000_000) throw new BankException("Amount is too large.");
    }

    private Account find(String accountNumber) {
        return accountDAO.findByNumber(accountNumber)
                .orElseThrow(() -> new BankException("Account " + accountNumber + " was not found."));
    }
}
