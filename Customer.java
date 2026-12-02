import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Customer {
    private String customerId;
    private String password;
    private final List<Account> accounts = new ArrayList<>();

    public void addAccount(Account a) {
        if (a == null || a.getOwner() == null || !customerId.equals(a.getOwner().getCustomerId()))
            throw new BankException("That account is not held by this customer.");
        accounts.removeIf(x -> x.getAccountNumber().equals(a.getAccountNumber()));
        accounts.add(a);
    }

    public List<Account> getAccounts() { return Collections.unmodifiableList(accounts); }

    public double getTotalBalance() {
        return Account.round(accounts.stream().mapToDouble(Account::getBalance).sum());
    }

    public boolean verifyPassword(String plain) { return PasswordUtil.verify(plain, password); }
}