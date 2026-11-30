package bank.model;

/** Interface: accounts that earn monthly interest (Savings, Investment). */
public interface InterestBearing {
    /** Interest that would be paid on the current balance for one month. */
    double calculateInterest();

    /** Credits the monthly interest to the account and records an INTEREST transaction. */
    void payInterest();
}
