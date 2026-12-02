   public class InterestPayment {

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
}