package e.e.a;

public final class FloatingInertiaTest {
    public static void main(String[] args) {
        check(FloatingInertia.distanceFactor(300, 0, 1) == 0, "slow drag");
        check(FloatingInertia.distanceFactor(650, 0, 2) == 0, "density-adjusted threshold");
        float factor = FloatingInertia.distanceFactor(900, 400, 1);
        check(factor > 0, "quick diagonal flick");
        check(6000 * FloatingInertia.distanceFactor(6000, 0, 1) <= 112.001f, "travel is capped");
        float halfway = FloatingInertia.progress(0.5f);
        check(FloatingInertia.progress(0) == 0 && FloatingInertia.progress(1) == 1, "exact endpoints");
        check(halfway > 0.5f && halfway < 1, "decelerates");
        float x = FloatingInertia.clamp(290 + 900 * factor * halfway, 300);
        float y = FloatingInertia.clamp(100 + 400 * factor * halfway, 300);
        check(x == 300 && y > 100 && y < 300, "an edge only stops the outward axis");
        float interior = FloatingInertia.clamp(100 + 900 * factor, 300);
        check(interior > 100 && interior < 300, "does not snap an interior result to the edge");
        check(FloatingInertia.clamp(10, -20) == 0, "oversized window cannot move outside its container");
        System.out.println("PASS floating inertia threshold, deceleration, travel cap and independent bounds");
    }

    private static void check(boolean condition, String description) {
        if (!condition) throw new AssertionError(description);
    }
}
