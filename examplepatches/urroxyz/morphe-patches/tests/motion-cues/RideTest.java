package xyz.urro.motioncues;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;

/** Replays trips through the production ride logic and decodes results in Play services' format. */
public final class RideTest {
    private static int checks;
    private static void check(boolean ok, String what) { checks++; if (!ok) throw new AssertionError(what); }

    /** The overlay and the app's own marker, following the same steps as AutoStart. */
    private final Ride ride = new Ride();
    private long now = 1_800_000_000_000L;
    private boolean running, automatic;
    private boolean report(double minutes, int vehicle, int moving) {
        now += (long) (minutes * 60_000);
        return act(ride.accept(new Sample(vehicle, moving, 1), now), vehicle >= Ride.LIKELY);
    }
    private boolean silence(double minutes) {
        now += (long) (minutes * 60_000);
        return act(ride.expire(now), false);
    }
    private boolean act(Ride.Change change, boolean inVehicle) {
        boolean open = ride.shouldOpen(change, inVehicle, running, automatic);
        if (change == Ride.Change.ENDED) {
            if (automatic) running = false;
            automatic = false;
        } else if (open) running = automatic = true;
        return running;
    }

    private static void rides() {
        RideTest t = new RideTest();
        check(!t.report(1, 0, 0) && !t.report(1, 10, 80), "still and walking don't start");
        check(t.report(1, 90, 0), "a certain reading opens the overlay");
        for (int i = 0; i < 9; i++) check(t.report(1, 0, 0), "waits out a long stop");
        check(t.report(0.5, 60, 0) && t.report(9, 0, 0), "driving on restarts the wait");
        check(!t.report(1, 0, 0), "ten minutes without a vehicle end it");
        check(t.report(1, 80, 0) && t.report(1, 5, 90) && t.report(1, 80, 0) && t.report(1, 0, 90), "one walking reading isn't the end");
        check(!t.report(1, 0, 90), "two are");
        check(t.report(1, 90, 0) && t.silence(9.9) && !t.silence(0.1), "so are ten silent minutes");

        t = new RideTest();
        check(!t.report(1, 55, 0) && t.report(1, 55, 0), "two likely readings start");
        t = new RideTest();
        check(!t.report(1, 55, 0) && !t.report(4, 55, 0), "but not far apart");
        t = new RideTest();
        check(!t.report(1, 55, 0) && !t.report(1, 0, 90) && !t.report(1, 55, 0), "nor with walking in between");

        t = new RideTest();
        t.report(1, 90, 0);
        t.running = false;
        check(!t.report(1, 90, 0) && !t.report(1, 90, 0), "closing it lasts for the ride");
        check(!t.report(1, 0, 90) && !t.report(1, 0, 90) && t.report(1, 90, 0), "but not the next one");

        t = new RideTest();
        t.report(1, 90, 0);
        t.running = t.automatic = false;
        check(t.report(1, 90, 0), "reopens when the app closed it at a stop");

        t = new RideTest();
        t.running = true;
        check(t.report(1, 90, 0) && t.report(1, 0, 90) && t.report(1, 0, 90), "an overlay opened by hand stays open");
        t.report(1, 90, 0);
        t.running = false;
        check(!t.report(1, 90, 0), "and stays closed once closed by hand");
        check(!t.report(1, 0, 90) && !t.report(1, 0, 90) && t.report(1, 90, 0), "until the next ride");

        t = new RideTest();
        t.report(1, 90, 0);
        check(t.ride.expire(t.now - 60_000) == Ride.Change.ENDED, "a clock set back can't keep it open");
    }

    private static ByteBuffer out() { return ByteBuffer.allocate(4096).order(ByteOrder.LITTLE_ENDIAN); }
    private static byte[] bytes(ByteBuffer b) { byte[] r = new byte[b.position()]; b.flip(); b.get(r); return r; }
    private static byte[] object(byte[] fields) { return bytes(out().putInt(0xffff4f45).putInt(fields.length).put(fields)); }
    /** Laid out the way Google's ActivityRecognitionResult writes itself. */
    private static byte[] result(long elapsed, int... pairs) {
        ByteBuffer list = out().putInt(pairs.length / 2);
        for (int i = 0; i < pairs.length; i += 2) {
            byte[] item = object(bytes(out().putInt(1 | 4 << 16).putInt(pairs[i]).putInt(2 | 4 << 16).putInt(pairs[i + 1])));
            list.putInt(item.length).put(item);
        }
        byte[] activities = bytes(list);
        return object(bytes(out().putInt(1 | 0xffff0000).putInt(activities.length).put(activities)
            .putInt(2 | 8 << 16).putLong(1_800_000_000_000L).putInt(3 | 8 << 16).putLong(elapsed)
            .putInt(4 | 4 << 16).putInt(0).putInt(99 | 4 << 16).putInt(7)));
    }

    private static void results() {
        Sample s = Sample.decode(result(5000, 0, 85, 3, 10, 4, 5));
        check(s != null && s.vehicle == 85 && s.moving == 0 && s.elapsedMillis == 5000, "vehicle reading");
        s = Sample.decode(result(5000, 2, 92, 7, 92, 0, 3));
        check(s != null && s.vehicle == 3 && s.moving == 92, "walking reading");
        s = Sample.decode(result(5000, 16, 70, 18, 60));
        check(s != null && s.vehicle == 70, "finer vehicle types");
        s = Sample.decode(result(5000, 3, 100));
        check(s != null && s.vehicle == 0 && s.moving == 0, "still reading");
        check(Sample.decode(null) == null && Sample.decode(new byte[0]) == null && Sample.decode(new byte[64]) == null, "not a reading");
        byte[] whole = result(5000, 0, 85, 3, 10);
        for (int length = 0; length < whole.length; length++)
            check(Sample.decode(java.util.Arrays.copyOf(whole, length)) == null, "cut short at " + length);
    }

    public static void main(String[] args) {
        rides();
        results();
        System.out.println("PASS " + checks + " ride and result checks");
    }
}
