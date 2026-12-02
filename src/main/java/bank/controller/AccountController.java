package bank.controller;

import bank.database.AccountDAO;
import bank.database.Database;
import bank.model.Account;
import bank.model.BankException;
import bank.model.Withdrawable;

public class AccountController {
    private final AccountDAO accountDAO;

    public AccountController(AccountDAO accountDAO) {
        this.accountDAO = accountDAO;
    }

    public double deposit(String accountNumber, double amt) {
        validateAmount(amt);
        Account account = find(accountNumber);
        Database.transaction(() -> {
            account.deposit(amt);
            accountDAO.update(account);
            accountDAO.saveTransaction(account.getLastTransaction());
        });
        return account.getBalance();
    }

    public double withdraw(String accountNumber, double amt) {
        validateAmount(amt);
        Account account = find(accountNumber);
        if (!(account instanceof Withdrawable w))
            throw new BankException(account.getAccountType() + "s do not allow withdrawals.");
        Database.transaction(() -> {
            if (!w.withdraw(amt))
                throw new BankException(String.format("Insufficient funds. Available balance: BWP %,.2f",
                        account.getBalance()));
            accountDAO.update(account);
            accountDAO.saveTransaction(account.getLastTransaction());
        });
        return account.getBalance();
    }

    private void validateAmount(double amt) {
        if (Double.isNaN(amt) || Double.isInfinite(amt) || amt <= 0) {
            throw new BankException("Amount must be a positive number.");
        }
    }

    private Account find(String accountNumber) {
        return accountDAO.findByNumber(accountNumber)
                .orElseThrow(() -> new BankException("Account not found: " + accountNumber));
    }
}
