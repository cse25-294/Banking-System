package bank.model;

public class InterestPayment {
    public enum State {
        IDLE, CALCULATING, CREDITING, PAID, FAILED
    }

    private final InterestBearing account;
    private final Runnable creditAction;
    private final int maxAttempts;
    private State state = State.IDLE;
    private double interest;
    private int attempts = 0;

    public InterestPayment(InterestBearing account, Runnable creditAction) {
        this(account, creditAction, 3);
    }

    public InterestPayment(InterestBearing account, Runnable creditAction, int maxAttempts) {
        this.account = account;
        this.creditAction = creditAction;
        this.maxAttempts = Math.max(1, maxAttempts);
    }

    public State run() {
        monthEnd();
        while (true) {
            calculate();
            if (state == State.CREDITING) {
                credit();
            }
            if (state == State.FAILED) {
                if (!retry()) break;
            } else {
                break;
            }
        }
        return state;
    }

    private void monthEnd() {
        state = State.CALCULATING;
    }

    private void calculate() {
        interest = account.calculateInterest();
        state = State.CREDITING;
    }

    private void credit() {
        attempts++;
        try {
            creditAction.run();
            state = State.PAID;
        } catch (RuntimeException ex) {
            state = State.FAILED;
        }
    }

    private boolean retry() {
        return attempts < maxAttempts;
    }

    public double getInterest() {
        return interest;
    }

    public int getAttempts() {
        return attempts;
    }
}
