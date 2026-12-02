package bank.model;

public interface Withdrawable {
    /**
     * @return true if the withdrawal succeeded, false if there are insufficient funds
     * @throws IllegalArgumentException if the withdrawal amount is invalid
     */
    boolean withdraw(double amt);
}