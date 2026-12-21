package app.southstar21.extension.instagram;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Before;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicReference;

/** The registry keeps one failure per feature, the first, whichever thread reports it. */
public class HealthTest {
    private static final Health.Feature GLOW = Health.feature("Look", "Glow on posts");
    private static final Health.Feature SPACING = Health.feature("Look", "Spacing");

    @Before
    public void reset() {
        Health.resetForTest();
    }

    @Test
    public void keepsTheFirstFailure() {
        Health.report(GLOW, new NullPointerException("first"));
        Health.report(GLOW, new IllegalStateException("second"));
        List<Health.Failure> all = Health.snapshot();
        assertEquals(1, all.size());
        assertEquals("NullPointerException", all.get(0).type);
        assertEquals("first", all.get(0).message);
        assertTrue(Health.isBroken(GLOW));
        assertFalse(Health.isBroken(SPACING));
        assertEquals(1, Health.now("Look").size());
        assertTrue(Health.now("Mascot").isEmpty());
    }

    @Test
    public void neverThrows() {
        Health.report(null, new RuntimeException());
        Health.report(SPACING, null);
        assertTrue(Health.isBroken(SPACING));
        assertFalse(Health.isBroken(null));
        assertTrue(Health.now(null).isEmpty());
    }

    @Test
    public void causeAndOurFrames() {
        Exception inner = new NoSuchFieldException("mField");
        inner.setStackTrace(new StackTraceElement[]{
                new StackTraceElement("java.lang.Class", "getField", "Class.java", 1),
                new StackTraceElement("app.southstar21.extension.instagram.look.PostGlow", "read", "PostGlow.java", 12),
        });
        RuntimeException outer = new RuntimeException(inner);
        outer.setStackTrace(new StackTraceElement[]{
                new StackTraceElement("X.Y", "z", "Y.java", 3),
        });
        Health.report(GLOW, outer);
        Health.Failure f = Health.snapshot().get(0);
        assertEquals("RuntimeException caused by NoSuchFieldException", f.typeLine());
        assertEquals("mField", f.message);
        // Where it went through our code, not the outer wrapper's.
        assertEquals(2, f.frames.size());
        assertTrue(f.frames.get(1).startsWith("app.southstar21.extension.instagram.look.PostGlow.read"));
    }

    @Test
    public void framesKeepTheTopThenOurs() {
        List<StackTraceElement> stack = new ArrayList<>();
        for (int i = 0; i < 5; i++) stack.add(new StackTraceElement("android.X" + i, "m", "X.java", i));
        stack.add(new StackTraceElement("app.southstar21.A", "a", "A.java", 1));
        for (int i = 0; i < 30; i++) stack.add(new StackTraceElement("com.instagram.Z" + i, "m", "Z.java", i));
        stack.add(new StackTraceElement("app.southstar21.B", "b", "B.java", 2));
        List<String> frames = Health.frames(stack.toArray(new StackTraceElement[0]));
        assertEquals(7, frames.size());
        assertTrue(frames.get(0).startsWith("android.X0"));
        assertTrue(frames.get(2).startsWith("android.X2"));
        assertEquals("...", frames.get(3));
        assertTrue(frames.get(4).startsWith("app.southstar21.A"));
        assertEquals("...", frames.get(5));
        assertTrue(frames.get(6).startsWith("app.southstar21.B"));
    }

    @Test
    public void storedCopyReadsBackAsLastSession() {
        Health.Failure f = Health.failure(GLOW, new IllegalArgumentException("bad\tvalue\nsecond line"), 386314341L, 42L);
        List<Health.Failure> back = Health.decode(Health.encode(Collections.singletonList(f)));
        assertEquals(1, back.size());
        Health.Failure b = back.get(0);
        assertEquals("Look", b.patch);
        assertEquals("Glow on posts", b.feature);
        assertEquals("IllegalArgumentException", b.type);
        assertNull(b.cause);
        assertEquals("bad value", b.message);
        assertEquals(f.frames, b.frames);
        assertEquals(386314341L, b.build);
        assertEquals(42L, b.time);
        assertTrue(b.lastSession);
        assertTrue(Health.decode("garbage\nmore\tgarbage").isEmpty());
    }

    @Test
    public void threadsRacingKeepOneFailurePerFeature() throws Exception {
        int threads = 16;
        CountDownLatch start = new CountDownLatch(1);
        CountDownLatch done = new CountDownLatch(threads);
        AtomicReference<Throwable> problem = new AtomicReference<>();
        Health.Feature[] features = new Health.Feature[6];
        for (int i = 0; i < features.length; i++) features[i] = Health.feature("Look", "Part " + i);
        for (int t = 0; t < threads; t++) {
            final int n = t;
            new Thread(() -> {
                try {
                    start.await();
                    for (int round = 0; round < 200; round++) {
                        for (Health.Feature f : features) Health.report(f, new IllegalStateException("thread " + n));
                    }
                } catch (Throwable e) {
                    problem.set(e);
                } finally {
                    done.countDown();
                }
            }).start();
        }
        start.countDown();
        done.await();
        assertNull(problem.get());
        List<Health.Failure> all = Health.snapshot();
        assertEquals(features.length, all.size());
        for (Health.Feature f : features) {
            assertTrue(Health.isBroken(f));
            assertEquals(1, countOf(all, f.name));
        }
    }

    @Test
    public void keepsAtMostSoMany() {
        for (int i = 0; i < Health.MAX_FEATURES + 5; i++) Health.report(Health.feature("Look", "Part " + i), new Error());
        assertEquals(Health.MAX_FEATURES, Health.snapshot().size());
    }

    private static int countOf(List<Health.Failure> all, String feature) {
        int n = 0;
        for (Health.Failure f : all) if (f.feature.equals(feature)) n++;
        return n;
    }
}
