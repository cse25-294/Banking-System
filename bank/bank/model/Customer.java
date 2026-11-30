package bank.model;

import bank.util.PasswordUtil;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** A bank customer (individual or organisation) who may hold several accounts. */
public class Customer {
    private final String customerId;
    private String firstName;
    private String surname;
    private String address;
    private String phoneNumber;
    private final String password;               // stored as a salted hash, never plain text
    private final List<Account> accounts = new ArrayList<>();

    /** Registers a new customer; the plain password is hashed immediately. */
    public Customer(String customerId, String firstName, String surname, String address,
                    String phoneNumber, String plainPassword) {
        this(customerId, firstName, surname, address, phoneNumber, PasswordUtil.hash(plainPassword), true);
    }

    private Customer(String customerId, String firstName, String surname, String address,
                     String phoneNumber, String passwordHash, boolean alreadyHashed) {
        this.customerId = customerId;
        this.firstName = firstName;
        this.surname = surname;
        this.address = address;
        this.phoneNumber = phoneNumber;
        this.password = passwordHash;
    }

    /** Re-creates a stored customer (hash is taken as-is). */
    public static Customer restore(String id, String first, String sur, String address, String phone, String passwordHash) {
        return new Customer(id, first, sur, address, phone, passwordHash, true);
    }

    /** Adds (or replaces, by account number) an account held by this customer. */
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

    public String getCustomerId() { return customerId; }
    public String getFirstName() { return firstName; }
    public String getSurname() { return surname; }
    public String getFullName() { return firstName + " " + surname; }
    public String getAddress() { return address; }
    public String getPhoneNumber() { return phoneNumber; }
    public String getPasswordHash() { return password; }

    public void setFirstName(String v) { firstName = v; }
    public void setSurname(String v) { surname = v; }
    public void setAddress(String v) { address = v; }
    public void setPhoneNumber(String v) { phoneNumber = v; }

    @Override public String toString() { return customerId + " " + getFullName(); }
}
