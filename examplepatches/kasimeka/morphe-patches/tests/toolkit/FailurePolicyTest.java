import app.morphe.extension.shared.patches.toolkit.FailureAction;
import app.morphe.extension.shared.patches.toolkit.FailurePolicy;

public final class FailurePolicyTest {
    private static int checks;

    private static void expect(FailureAction want, boolean transientError, int retries, boolean stop) {
        checks++;
        FailureAction got = FailurePolicy.decide(transientError, retries, 3, stop);
        if (got != want) {
            throw new AssertionError("transient=" + transientError + " retries=" + retries + " stop=" + stop
                    + " expected " + want + " but got " + got);
        }
    }

    public static void main(String[] args) {
        expect(FailureAction.WAIT_FOR_CONNECTION, true, 0, false);
        expect(FailureAction.WAIT_FOR_CONNECTION, true, 3, false);
        expect(FailureAction.WAIT_FOR_CONNECTION, true, 50, false);
        expect(FailureAction.RETRY, false, 0, false);
        expect(FailureAction.RETRY, false, 2, false);
        expect(FailureAction.FAIL, false, 3, false);
        expect(FailureAction.FAIL, false, 4, false);
        expect(FailureAction.FAIL, true, 0, true);
        expect(FailureAction.FAIL, false, 0, true);
        System.out.println("Passed " + checks + " failure policy checks.");
    }
}
