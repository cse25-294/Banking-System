package bank.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Implements the State Diagram from Part A (Pending -> Calculating -> Crediting -> Completed,
 * with Failed + retry[attempts < 3] and a final failure when attempts >= 3).
 */
public class InterestPayment {
    public enum State { PENDING, CALCULATING, CREDITING, COMPLETED, FAILED }

    public static final int MAX_ATTEMPTS = 3;

    private final InterestBearing account;
    private final Runnable creditAction;
    private State state = State.PENDING;
    private int attempts;
    private double interest;
    private final List<State> history = new ArrayList<>(List.of(State.PENDING));

    public InterestPayment(InterestBearing account) {
        this(account, account::payInterest);
    }

    /** @param creditAction what "deposit interest" means (lets the controller make it persistent). */
    public InterestPayment(InterestBearing account, Runnable creditAction) {
        this.account = account;
        this.creditAction = creditAction;
    }

    /** Event monthEnd: Pending -> Calculating. */
    public void monthEnd() {
        expect(State.PENDING);
        moveTo(State.CALCULATING);
    }

    /** Calculating: interest = rate x balance. Interest > 0 -> Crediting, interest = 0 -> Completed. */
    public void calculate() {
        expect(State.CALCULATING);
        interest = account.calculateInterest();
        moveTo(interest > 0 ? State.CREDITING : State.COMPLETED);
    }

    /** Crediting: deposit the interest. Success (InterestPaid) -> Completed, error -> Failed. */
    public void credit() {
        expect(State.CREDITING);
        try {
            creditAction.run();
            moveTo(State.COMPLETED);
        } catch (RuntimeException e) {
            attempts++;
            moveTo(State.FAILED);
        }
    }

    /** Failed: retry[attempts < 3] -> Calculating. Returns false when attempts >= 3 (final state). */
    public boolean retry() {
        expect(State.FAILED);
        if (attempts >= MAX_ATTEMPTS) return false;
        moveTo(State.CALCULATING);
        return true;
    }

    /** Completed: nextCycle -> Pending (ready for next month). */
    public void nextCycle() {
        expect(State.COMPLETED);
        attempts = 0;
        interest = 0;
        moveTo(State.PENDING);
    }

    /** Drives one whole cycle and returns the state it stopped in (COMPLETED or FAILED). */
    public State run() {
        monthEnd();
        while (true) {
            calculate();
            if (state == State.CREDITING) credit();
            if (state == State.FAILED) {
                if (!retry()) break;
            } else break;
        }
        return state;
    }

    public State getState() { return state; }
    public int getAttempts() { return attempts; }
    public double getInterest() { return interest; }
    public boolean isFinalFailure() { return state == State.FAILED && attempts >= MAX_ATTEMPTS; }
    public List<State> getHistory() { return Collections.unmodifiableList(history); }

    private void expect(State required) {
        if (state != required)
            throw new IllegalStateException("Event not allowed in state " + state + " (needs " + required + ")");
    }

    private void moveTo(State next) {
        state = next;
        history.add(next);
    }
}
