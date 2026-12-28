package app.schweizerle.extension.beeper;

/** JVM checks for the clock behind the date capsule. */
public final class SkyTest {
    public static void main(String[] args) {
        assert Sky.parse("14:32") == 872;
        assert Sky.parse("0:05") == 5;
        assert Sky.parse("2:32 PM") == 872;
        assert Sky.parse("12:10 AM") == 10;
        assert Sky.parse("12:10 p.m.") == 730;
        assert Sky.parse("09.15 Uhr") == 555;
        assert Sky.parse("Heute") == Sky.UNKNOWN;
        assert Sky.parse(null) == Sky.UNKNOWN;
        assert Sky.parse("25:10") == Sky.UNKNOWN;
        assert Sky.distance(1430, 10) == 20 && Sky.distance(10, 1430) == -20;
        assert Sky.isSun(12 * 60) && !Sky.isSun(23 * 60) && !Sky.isSun(3 * 60);
        assert Math.abs(Sky.path(12 * 60) - .5f) < .001f && Math.abs(Sky.path(0) - .5f) < .001f;
        for (int m = -2000; m < 4000; m++) {
            float path = Sky.path(m);
            assert path >= 0 && path < 1 : m;
            assert Sky.color(m, true) >>> 24 == 255 && Sky.color(m, false) >>> 24 == 255;
        }
        // No jump at midnight or anywhere else.
        for (int m = 0; m < Sky.DAY_MINUTES; m++) {
            int a = Sky.color(m, true), b = Sky.color(m + 1, true);
            for (int shift = 0; shift <= 16; shift += 8) {
                assert Math.abs(((a >> shift) & 255) - ((b >> shift) & 255)) < 4 : m;
            }
        }
        System.out.println("Sky: clock formats, day and night, no colour jumps OK");
    }
}
