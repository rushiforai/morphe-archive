package app.schweizerle.extension.beeper;

public final class ChatMotionTest {
    public static void main(String[] args) {
        ChatMotion.Envelope e = new ChatMotion.Envelope();
        e.sample(5000, 100000, 0, 0, 99000);
        assert e.arrival(5200) == 0;
        e.sample(5300, 100300, 3, 70, 100200);
        assert e.arrival(5500) == 0 && e.sweep(5300) == 1;
        assert e.sweep(5400) < 1 && e.sweep(5900) == 0;
        e.sample(6000, 101000, 0, -40, 100200);
        assert e.arrival(6200) == 0 && e.sweep(6100) < 0;
        assert e.sample(6600, 102000, 0, 0, 101800) : "A new message is reported";
        assert !e.sample(6610, 102010, 0, 0, 101800) : "Only once";
        assert e.arrival(6860) > .95f && e.arrival(7500) == 0;
        e.sample(8000, 130000, 0, 0, 110000);
        assert e.arrival(8150) == 0;
        e.reset();
        assert e.newest == 0 && e.sweep(8500) == 0;
        rings();
        System.out.println("Viewport, stale history, arrival and decay OK");
    }

    /** A wave rises, runs out and leaves its place to the next one. */
    private static void rings() {
        ChatMotion.Ring ring = new ChatMotion.Ring();
        assert ring.strength(1000) == 0;
        ring.start(10, 20, 1f, 1000);
        assert ring.strength(1200) > 0;
        assert ring.strength(20_000) == 0;
        ring.start(30, 40, 1f, 21_000);
        assert ring.strength(21_200) > 0 && ring.x == 30 && ring.y == 40;
    }
}
