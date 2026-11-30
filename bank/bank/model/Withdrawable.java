package bank.model;

/** Interface: accounts that allow withdrawals (Investment, Cheque). Savings does NOT implement this. */
public interface Withdrawable {
    /**
     * @return true if the withdrawal succeeded, false if there are insufficient funds
     * @throws IllegalArgumentException if the amount is not a positive number
     */
    boolean withdraw(double amt);
}
