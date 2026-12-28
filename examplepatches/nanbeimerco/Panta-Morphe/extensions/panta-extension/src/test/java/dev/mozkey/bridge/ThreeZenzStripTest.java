package dev.mozkey.bridge;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import android.inputmethodservice.InputMethodService;
import android.os.Handler;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.List;
import java.util.Set;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

/** Stage 2/3 SegmentStrip tests: three-layer Zenz chosen-skip and -2 timer cancellation. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34)
public class ThreeZenzStripTest {
    public static class DummyIme extends InputMethodService {}

    private DummyIme ime;

    @Before public void setUp() throws Exception {
        ime = Robolectric.buildService(DummyIme.class).get();
        field("service").set(null, ime);
        ((List<?>) field("segments").get(null)).clear();
        ((Set<?>) field("chosen").get(null)).clear();
        MozkeyBridge.testSegments = "";
        MozkeyBridge.testThreeZenzApplied = false;
        MozkeyBridge.testThreeZenzDelay = -1;
    }

    @After public void tearDown() throws Exception {
        Handler main = (Handler) field("main").get(null);
        main.removeCallbacksAndMessages(null);
        field("service").set(null, null);
        ((List<?>) field("segments").get(null)).clear();
        ((Set<?>) field("chosen").get(null)).clear();
        Field words = WordStore.class.getDeclaredField("words");
        words.setAccessible(true);
        words.set(null, null);
        MozkeyBridge.testSegments = "";
        MozkeyBridge.testThreeZenzApplied = false;
        MozkeyBridge.testThreeZenzDelay = -1;
    }

    private static Field field(String name) throws Exception {
        Field f = SegmentStrip.class.getDeclaredField(name);
        f.setAccessible(true);
        return f;
    }

    private static void callStatic(String name) throws Exception {
        Method m = SegmentStrip.class.getDeclaredMethod(name);
        m.setAccessible(true);
        m.invoke(null);
    }

    @SuppressWarnings("unchecked")
    private static Set<Integer> chosen() throws Exception {
        return (Set<Integer>) field("chosen").get(null);
    }

    @Test public void refreshSkipsChosenWhenAppliedByThreeZenz() throws Exception {
        // Initial sentence: 記者の / 運行
        MozkeyBridge.testSegments = "記者の\tきしゃの\t0\n運行\tうんこう\t0\n";
        callStatic("refresh");
        assertTrue(chosen().isEmpty());

        // Three-layer Zenz rewrites segment 0 (記者の -> 汽車の) with same readings:
        // must NOT mark segment 0 as user-chosen.
        MozkeyBridge.testSegments = "汽車の\tきしゃの\t0\n運行\tうんこう\t0\n";
        MozkeyBridge.testThreeZenzApplied = true;
        callStatic("refresh");
        assertFalse("Zenz-applied segment must not be added to chosen", chosen().contains(0));
        assertTrue(chosen().isEmpty());

        // A real user candidate pick (汽車の -> 貴社の, without three-layer Zenz flag)
        // MUST still be recorded in chosen.
        MozkeyBridge.testSegments = "貴社の\tきしゃの\t0\n運行\tうんこう\t0\n";
        callStatic("refresh");
        assertTrue("user-picked segment must be added to chosen", chosen().contains(0));
    }

    @Test public void scheduleThreeZenzCancelsOnMinusTwoAndKeepsOnMinusOne() throws Exception {
        Handler main = (Handler) field("main").get(null);
        Object token = field("THREE_ZENZ_TOKEN").get(null);

        // Schedule a 700ms timer.
        MozkeyBridge.testThreeZenzDelay = 700;
        callStatic("scheduleThreeZenz");
        assertTrue("700ms delay must arm THREE_ZENZ_TOKEN", main.hasMessages(0, token));

        // -1 (no change) must keep the pending timer armed.
        MozkeyBridge.testThreeZenzDelay = -1;
        callStatic("scheduleThreeZenz");
        assertTrue("-1 must not cancel a pending timer", main.hasMessages(0, token));

        // -2 (explicit cancel) must remove the pending timer.
        MozkeyBridge.testThreeZenzDelay = -2;
        callStatic("scheduleThreeZenz");
        assertFalse("-2 must cancel the pending THREE_ZENZ_TOKEN timer", main.hasMessages(0, token));
    }
}
