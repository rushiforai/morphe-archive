import app.morphe.extension.shared.patches.toolkit.SpeedMeter;
import app.morphe.extension.shared.patches.toolkit.StagePolicy;
import app.morphe.extension.shared.patches.toolkit.ThrottlePause;

public final class EnginePoliciesTest {
    private static int checks;

    private static void check(boolean ok, String message) {
        checks++;
        if (!ok) throw new AssertionError(message);
    }

    private static boolean near(double a, double b) {
        return Math.abs(a - b) < 1e-9;
    }

    public static void main(String[] args) {
        check(ThrottlePause.millis(null) == ThrottlePause.DEFAULT_PAUSE_MILLIS
                        && ThrottlePause.millis("Wed, 21 Oct 2026 07:28:00 GMT") == ThrottlePause.DEFAULT_PAUSE_MILLIS
                        && ThrottlePause.millis("0") == ThrottlePause.DEFAULT_PAUSE_MILLIS,
                "No usable Retry-After waits the default pause");
        check(ThrottlePause.millis(" 30 ") == 30_000L, "A delta-seconds Retry-After is honoured");
        check(ThrottlePause.millis("86400") == ThrottlePause.MAX_PAUSE_SECONDS * 1000L,
                "A huge Retry-After is capped");

        SpeedMeter meter = new SpeedMeter();
        check(near(meter.add(0L, 0L), 0.0), "One sample has no speed");
        check(near(meter.add(1000L, 1_048_576L), 1.0), "1 MB in a second is 1 MB/s");
        check(near(meter.add(2000L, 3_145_728L), 1.5), "3 MB in two seconds is 1.5 MB/s");
        check(near(meter.add(2000L, 3_145_728L), 1.5), "A sample at the same instant keeps the speed");
        meter.add(20_000L, 3_145_728L);
        check(near(meter.add(21_000L, 3_145_728L), 0.0), "Old samples leave the window, so a stall reads zero");
        check(near(meter.add(22_000L, 5_242_880L), 2.0 / 2.0), "Speed recovers with new bytes: "
                + meter.add(22_000L, 5_242_880L));
        meter.reset();
        check(near(meter.add(0L, 0L), 0.0), "A reset forgets the samples");

        long mb = 1024L * 1024L;
        check(StagePolicy.hasRoom(1000 * mb, 1000 * mb, 100 * mb, 0L), "Plenty of room is room");
        check(!StagePolicy.hasRoom(200 * mb, null, 100 * mb, 0L), "The stage needs the rest of the file plus 150 MB");
        check(StagePolicy.hasRoom(250 * mb, null, 100 * mb, 0L), "Exactly the rest plus 150 MB fits");
        check(StagePolicy.hasRoom(160 * mb, null, 100 * mb, 90 * mb), "Already-downloaded bytes are not needed again");
        check(!StagePolicy.hasRoom(1000 * mb, 150 * mb, 100 * mb, 0L), "The pictures folder needs the file plus 100 MB");
        check(StagePolicy.hasRoom(1000 * mb, 200 * mb, 100 * mb, 0L), "The file plus 100 MB fits in the pictures folder");
        check(StagePolicy.hasRoom(1000 * mb, null, 100 * mb, 0L), "No pictures folder to measure is not a refusal");
        check(StagePolicy.hasRoom(150 * mb, 0L * mb + 100 * mb, 0L, 0L), "An empty download only needs the buffers");

        System.out.println("Passed " + checks + " engine policy checks.");
    }
}
