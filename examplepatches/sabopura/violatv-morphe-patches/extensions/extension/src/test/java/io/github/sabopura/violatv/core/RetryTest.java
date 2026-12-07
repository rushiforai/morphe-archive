package io.github.sabopura.violatv.core;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.when;

import android.app.ActivityManager;
import android.content.Context;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;

import java.io.IOException;
import java.lang.reflect.Field;
import java.net.SocketTimeoutException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.function.BooleanSupplier;
import java.util.function.LongSupplier;

import org.json.JSONException;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.mockito.MockedStatic;

/**
 * A read that failed in a way that may pass is asked again after a wait that doubles, a few times, each key apart; a
 * refusal is not; a read is let go before it asks while the network or the app is away or no one wants it (QA 1.1.0,
 * Q6-R2-33, Q13).
 */
public class RetryTest {
    private static final int FEATURE = Features.EMOTES_THIRD_PARTY;
    private final long[] now = {1_000};
    private final LongSupplier clock = Retry.clock;
    private final BooleanSupplier ready = Retry.ready;
    /** The reads put in line, run by the test. */
    private final List<Runnable> work = new ArrayList<>();

    @Before
    public void setUp() {
        Retry.clock = () -> now[0];
        Retry.ready = () -> true;
        Switches.reset();
        Switches.set(FEATURE, true);
    }

    @After
    public void tearDown() {
        Retry.clock = clock;
        Retry.ready = ready;
        Switches.reset();
    }

    /** Forgets every failure and read of [retry], and runs its reads at once (the tables are static; each test starts with none). */
    public static void forget(Retry retry) {
        try {
            for (String name : new String[] {"failed", "running"}) {
                Field field = Retry.class.getDeclaredField(name);
                field.setAccessible(true);
                Object value = field.get(retry);
                if (value instanceof Map) ((Map<?, ?>) value).clear();
                else ((Collection<?>) value).clear();
            }
        } catch (ReflectiveOperationException missing) {
            throw new AssertionError(missing);
        }
        retry.io = Runnable::run;
    }

    private Retry table() {
        Retry retry = new Retry(1);
        retry.io = work::add;
        return retry;
    }

    @Test
    public void aFailureWaitsTwiceAsLongEachTimeAndGivesUpAfterItsTries() {
        Retry retry = new Retry();
        assertTrue(retry.due("a"));
        long wait = Retry.FIRST_MILLIS;
        for (int i = 0; i < Retry.TRIES; i++) {
            retry.failed("a");
            assertFalse(retry.due("a"));
            now[0] += wait - 1;
            assertFalse(retry.due("a"));
            now[0] += 1;
            assertTrue(retry.due("a"));
            wait *= 2;
        }
        // Past its tries it isn't asked again while the app runs; another key is.
        retry.failed("a");
        now[0] += 100 * Retry.FIRST_MILLIS;
        assertFalse(retry.due("a"));
        assertTrue(retry.due("b"));
        // Once it worked, its failures are forgotten.
        retry.worked("a");
        assertTrue(retry.due("a"));
    }

    @Test
    public void oneKeysFailuresHoldBackNoOther() {
        // A key failing for ever (a server down for one list) pushed every other key's first retry 16 minutes off (QA 1.1.0, Q13c).
        Retry retry = new Retry();
        for (int i = 0; i <= Retry.TRIES; i++) retry.failed("dead");
        retry.failed("b");
        now[0] += Retry.FIRST_MILLIS;
        assertTrue(retry.due("b"));
        assertFalse(retry.due("dead"));
    }

    @Test
    public void onlyTheLatestKeysAreKept() {
        Retry retry = new Retry();
        for (int i = 0; i <= Retry.KEPT; i++) retry.failed("k" + i);
        assertTrue(retry.due("k0"));
        assertFalse(retry.due("k" + Retry.KEPT));
    }

    @Test
    public void theTableOfWhatIsAskedAgain() throws IOException {
        // The network's, a busy server's, and an answer that isn't what was asked (a Wi-Fi's login page) pass.
        assertTrue(Retry.again(new SocketTimeoutException("slow")));
        assertTrue(Retry.again(new IOException("cut off")));
        assertTrue(Retry.again(new Retry.Unexpected("HTML, not JSON")));
        assertTrue(Retry.again(new JSONException("not json")));
        for (int status : new int[] {408, 429, 500, 502, 503, 504, 302}) {
            IOException failed = assertThrows(IOException.class, () -> Retry.answered("u", status));
            assertTrue(status + " may pass", Retry.again(failed));
        }
        // A 404, a 410, another 4xx or an answer too big would come the same.
        for (int status : new int[] {404, 410, 403, 400}) {
            assertFalse(status + " is answered for good", Retry.again(assertThrows(Retry.Refused.class, () -> Retry.answered("u", status))));
        }
        Retry.answered("u", 200);
        // A failure of the code itself is no reason to ask again.
        assertFalse(Retry.again(new IllegalStateException("a bug")));
    }

    @Test
    public void aKeyIsReadOnceAtATimeAndAReadLetGoCostsNoTry() {
        Retry retry = table();
        boolean[] wanted = {true};
        int[] reads = {0};
        assertTrue(retry.read("a", FEATURE, () -> wanted[0], () -> reads[0]++));
        assertFalse("being read already", retry.read("a", FEATURE, () -> true, () -> reads[0]++));
        // No one wants it any more when its turn comes (the channel left): it is let go before it asks.
        wanted[0] = false;
        work.remove(0).run();
        assertEquals(0, reads[0]);
        assertTrue("let go before it was asked: no try counted", retry.due("a"));
        // Nor while the network or the app is away, nor while the feature is off.
        Retry.ready = () -> false;
        assertTrue(retry.read("a", FEATURE, () -> true, () -> reads[0]++));
        work.remove(0).run();
        Retry.ready = () -> true;
        Switches.set(FEATURE, false);
        assertTrue(retry.read("a", FEATURE, () -> true, () -> reads[0]++));
        work.remove(0).run();
        assertEquals(0, reads[0]);
        Switches.set(FEATURE, true);
        assertTrue(retry.read("a", FEATURE, () -> true, () -> reads[0]++));
        work.remove(0).run();
        assertEquals(1, reads[0]);
        assertTrue("it worked: read again when asked", retry.read("a", FEATURE, () -> true, () -> reads[0]++));
    }

    @Test
    public void whatAReadFailedOfDecidesItsNextTry() {
        Retry retry = table();
        retry.read("net", FEATURE, () -> true, () -> {
            throw new SocketTimeoutException("no network");
        });
        retry.read("json", FEATURE, () -> true, () -> {
            throw new JSONException("a login page");
        });
        retry.read("gone", FEATURE, () -> true, () -> {
            throw new Retry.Refused("answered 404");
        });
        while (!work.isEmpty()) work.remove(0).run();
        assertFalse(retry.read("net", FEATURE, () -> true, () -> { }));
        assertFalse(retry.read("json", FEATURE, () -> true, () -> { }));
        now[0] += Retry.FIRST_MILLIS;
        assertTrue(retry.due("net"));
        assertTrue(retry.due("json"));
        // Answered for good: never again, however long it waits, and no more failures count.
        retry.failed("gone");
        now[0] += 100 * Retry.FIRST_MILLIS;
        assertFalse(retry.due("gone"));
        assertFalse(Guard.failed(FEATURE));
    }

    @Test
    public void anErrorOfTheCodeStopsTheFeatureAndLeavesTheKeyFree() {
        // An Error left the key marked as being read for good (QA 1.1.0, Q13c).
        Retry retry = table();
        retry.read("a", FEATURE, () -> true, () -> {
            throw new StackOverflowError("a bug");
        });
        work.remove(0).run();
        assertTrue(Guard.failed(FEATURE));
        Switches.unfail(FEATURE);
        assertTrue(retry.read("a", FEATURE, () -> true, () -> {
            throw new IllegalStateException("a bug");
        }));
        work.remove(0).run();
        assertTrue(Guard.failed(FEATURE));
        assertTrue("a bug is no failure of the key", retry.due("a"));
    }

    @Test
    public void theNetworkIsAskedOffTheLock() {
        // The network's and the app's state (calls to Android's services) was read under the lock the main thread
        // takes for each emote drawn (QA 1.1.0, Q13d).
        Retry retry = table();
        boolean[] held = {true};
        Retry.ready = () -> {
            held[0] = Thread.holdsLock(retry);
            return true;
        };
        retry.read("a", FEATURE, () -> true, () -> { });
        work.remove(0).run();
        assertFalse(held[0]);
    }

    @Test
    public void aReadNotPutInLineLeavesTheKeyFree() throws Exception {
        // A read that could not be put in line left its key marked as being read, for good (QA 1.1.0, Q13d).
        Retry retry = table();
        retry.io = job -> {
            throw new java.util.concurrent.RejectedExecutionException("no thread");
        };
        try {
            retry.read("a", FEATURE, () -> true, () -> { });
            org.junit.Assert.fail();
        } catch (java.util.concurrent.RejectedExecutionException expected) {
            // As before: the caller's own catch takes it.
        }
        retry.io = work::add;
        assertTrue(retry.read("a", FEATURE, () -> true, () -> { }));
        // Threads shut down turn every read away: it was put in line again, and turned away again, for good.
        Retry shut = new Retry(1);
        CountDownLatch done = new CountDownLatch(1);
        shut.read("b", FEATURE, () -> true, done::countDown);
        assertTrue(done.await(5, TimeUnit.SECONDS));
        ((java.util.concurrent.ThreadPoolExecutor) shut.io).shutdownNow();
        assertTrue(shut.read("c", FEATURE, () -> true, () -> { }));
        assertTrue("let go, and free", shut.read("c", FEATURE, () -> true, () -> { }));
    }

    @Test
    public void theOldestReadWaitingIsLetGoPastTheMostThatWait() throws Exception {
        Retry retry = new Retry(1);
        CountDownLatch hold = new CountDownLatch(1), started = new CountDownLatch(1);
        CountDownLatch done = new CountDownLatch(Retry.WAITING);
        retry.read("first", FEATURE, () -> true, () -> {
            started.countDown();
            hold.await(5, TimeUnit.SECONDS);
        });
        assertTrue(started.await(5, TimeUnit.SECONDS));
        for (int i = 0; i <= Retry.WAITING; i++) assertTrue(retry.read("k" + i, FEATURE, () -> true, done::countDown));
        // The line was full: the oldest waiting was let go, and may be put in line again.
        assertTrue(retry.read("k0", FEATURE, () -> true, done::countDown));
        hold.countDown();
        assertTrue(done.await(5, TimeUnit.SECONDS));
    }

    @Test
    public void aReadGoesOutOnlyWhileTheNetworkReachesTheInternetAndTheAppIsInFront() {
        Context context = mock(Context.class);
        when(context.getApplicationContext()).thenReturn(context);
        ConnectivityManager connectivity = mock(ConnectivityManager.class);
        Network network = mock(Network.class);
        NetworkCapabilities can = mock(NetworkCapabilities.class);
        when(context.getSystemService(Context.CONNECTIVITY_SERVICE)).thenReturn(connectivity);
        Context was = App.context();
        forgetApp();
        assertTrue("before the app started", Retry.readyNow());
        App.set(context);
        int[] importance = {ActivityManager.RunningAppProcessInfo.IMPORTANCE_FOREGROUND};
        try (MockedStatic<ActivityManager> manager = mockStatic(ActivityManager.class)) {
            manager.when(() -> ActivityManager.getMyMemoryState(any())).thenAnswer(call -> {
                ((ActivityManager.RunningAppProcessInfo) call.getArgument(0)).importance = importance[0];
                return null;
            });
            assertFalse("no network", Retry.readyNow());
            when(connectivity.getActiveNetwork()).thenReturn(network);
            when(connectivity.getNetworkCapabilities(network)).thenReturn(can);
            assertFalse("a Wi-Fi still asking to sign in", Retry.readyNow());
            when(can.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)).thenReturn(true);
            assertTrue(Retry.readyNow());
            importance[0] = ActivityManager.RunningAppProcessInfo.IMPORTANCE_VISIBLE;
            assertTrue("in picture in picture", Retry.readyNow());
            importance[0] = ActivityManager.RunningAppProcessInfo.IMPORTANCE_FOREGROUND_SERVICE;
            assertFalse("the app in the background", Retry.readyNow());
            when(context.getSystemService(Context.CONNECTIVITY_SERVICE)).thenReturn(null);
            assertTrue("no way to tell", Retry.online(context));
        } finally {
            forgetApp();
            if (was != null) App.set(was);
        }
    }

    private static void forgetApp() {
        try {
            Field field = App.class.getDeclaredField("context");
            field.setAccessible(true);
            field.set(null, null);
        } catch (ReflectiveOperationException missing) {
            throw new AssertionError(missing);
        }
    }

    @Test
    public void aFetchIsReadWholeWithinItsSizeAndTime() throws Exception {
        String big = new String(new char[65]).replace('\0', 'x');
        try (Served server = new Served(new String[] {"200 OK", "404 Not Found", "200 OK", "503 Service Unavailable", "200 OK"},
                new String[] {"[]", "", big, "", "{\"ok\":1}"})) {
            assertEquals("[]", new String(Retry.fetch(server.at("/list"), 64, 2_000, 5_000, null)));
            assertTrue(assertThrows(Retry.Refused.class, () -> Retry.fetch(server.at("/gone"), 64, 2_000, 5_000, null)).getMessage().endsWith("answered 404"));
            assertTrue(assertThrows(Retry.Refused.class, () -> Retry.fetch(server.at("/huge"), 64, 2_000, 5_000, null)).getMessage().endsWith("answered more than 64 bytes"));
            IOException busy = assertThrows(IOException.class, () -> Retry.fetch(server.at("/busy"), 64, 2_000, 5_000, null));
            assertTrue(busy.getMessage().endsWith("answered 503"));
            assertTrue(Retry.again(busy));
            Retry.fetch(server.at("/post"), 64, 2_000, 5_000, connection -> {
                connection.setRequestMethod("POST");
                connection.setDoOutput(true);
                connection.getOutputStream().write("{}".getBytes());
            });
            assertEquals("POST /post HTTP/1.1 {}", server.asked.get(4));
        }
    }

    @Test
    public void anAnswerTricklingInPastItsTimeIsAFailure() throws Exception {
        // Each piece came within the read timeout, holding a feature's thread for ever (QA 1.1.0, Q6-V6, Q13c).
        try (Served trickle = Served.trickling(40, 50)) {
            IOException slow = assertThrows(IOException.class, () -> Retry.fetch(trickle.at("/slow"), 64, 2_000, 300, null));
            assertTrue(slow.getMessage(), slow.getMessage().endsWith("answered slower than 300 ms"));
        }
    }
}
