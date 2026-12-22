/*
 * Forked from https://github.com/SysAdminDoc/HushTelegram at 8c54a1d (GPL-3.0),
 * modified for HushPinterest (Pinterest), 2026.
 *
 * Forked from https://github.com/SysAdminDoc/HushThreads at b141524 (GPL-3.0),
 * modified for HushTelegram (Telegram), 2026.
 *
 * Forked from https://github.com/SysAdminDoc/Hushfacebook at c15d4f79 (GPL-3.0),
 * modified for HushThreads (Threads), 2026.
 *
 * Modified for Hushfacebook (Facebook), 2026.
 * Copyright 2026 Hushfeed contributors
 * https://github.com/SysAdminDoc/hushfeed
 *
 * Built on icysymmetra/tiktok-patches-for-morphe (GPL-3.0).
 */
package app.hushpinterest.extension.shared;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.robolectric.Shadows.shadowOf;

import android.content.Context;
import android.content.ContextWrapper;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.net.NetworkInfo;
import android.os.Handler;
import android.os.Looper;

import app.hushpinterest.extension.shared.diagnostics.DiagnosticCategory;
import app.hushpinterest.extension.shared.settings.preference.LogBufferManager;
import app.hushpinterest.extension.shared.SettingsContextRule;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowConnectivityManager;
import org.robolectric.shadows.ShadowNetworkCapabilities;
import org.robolectric.shadows.ShadowNetworkInfo;

import java.text.Collator;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30)
public class UtilsSchedulingTest {
    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();

    @Before
    public void setUp() {
        LogBufferManager.clearLogBuffer();
    }

    @After
    public void tearDown() throws Exception {
        Utils.awaitBackgroundTasksForTests();
        LogBufferManager.clearLogBuffer();
    }

    @Test
    public void aBackgroundErrorIsLoggedAndThePoolKeepsRunning() throws Exception {
        AtomicBoolean laterTaskRan = new AtomicBoolean();
        Utils.runOnBackgroundThread(() -> { throw new AssertionError("background sentinel"); });
        Utils.runOnBackgroundThread(() -> laterTaskRan.set(true));
        Utils.awaitBackgroundTasksForTests();

        assertTrue(laterTaskRan.get());
        assertTrue(LogBufferManager.buildExportText().contains("background sentinel"));
    }

    @Test
    public void anImmediateMainThreadErrorIsLoggedInsteadOfEscaping() {
        assertTrue(Utils.isCurrentlyOnMainThread());
        Utils.runOnMainThreadNowOrLater(() -> { throw new AssertionError("main sentinel"); });
        assertTrue(LogBufferManager.buildExportText().contains("main sentinel"));
    }

    @Test
    public void aBrokenFailureDescriptionCannotEscapeMessageFallback() {
        RuntimeException[] failures = {
                new RuntimeException() {
                    @Override public String getMessage() {
                        throw new AssertionError("getMessage must stay contained");
                    }
                },
                new RuntimeException() {
                    @Override public String toString() {
                        throw new AssertionError("toString must stay contained");
                    }
                }
        };

        for (RuntimeException failure : failures) {
            Logger.diagnosticError(
                    DiagnosticCategory.PATCH_ERRORS,
                    "LoggerFailureContainmentTest",
                    () -> { throw failure; },
                    null
            );
        }

        String report = LogBufferManager.buildExportText();
        assertEquals(2, occurrences(report, "Could not build the log message."));
    }

    @Test
    public void awaitingWorkWaitsOutAFullPoolInsteadOfAddingToIt() throws Exception {
        CountDownLatch release = new CountDownLatch(1);
        AtomicInteger finished = new AtomicInteger();
        int accepted = 0;
        boolean refused = false;
        // Six workers and thirty-two waiting are all the pool takes; the next one is refused.
        for (int i = 0; i < 100 && !refused; i++) {
            if (Utils.runOnBackgroundThread(() -> {
                awaitQuietly(release);
                finished.incrementAndGet();
            })) {
                accepted++;
            } else {
                refused = true;
            }
        }
        assertTrue("the pool filled up", refused);
        assertTrue(accepted > 0);
        Thread opener = new Thread(() -> {
            try {
                Thread.sleep(200);
            } catch (InterruptedException ignored) {
                // Opened at once instead.
            }
            release.countDown();
        });
        opener.start();
        try {
            Utils.awaitBackgroundTasksForTests();
        } finally {
            release.countDown();
            opener.join(5000);
        }
        assertEquals(accepted, finished.get());
    }

    @Test
    public void mainThreadPostsShareOneHandlerAndRunInOrder() {
        Handler handler = Utils.mainHandler();
        assertSame(handler, Utils.mainHandler());
        assertSame(Looper.getMainLooper(), handler.getLooper());
        List<String> ran = new ArrayList<>();
        Utils.runOnMainThreadDelayed(() -> ran.add("later"), 5000);
        Utils.runOnMainThread(() -> ran.add("first"));
        Utils.runOnMainThread(() -> ran.add("second"));
        assertTrue(ran.isEmpty());
        shadowOf(Looper.getMainLooper()).idle();
        assertEquals(Arrays.asList("first", "second"), ran);
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofSeconds(5));
        assertEquals(Arrays.asList("first", "second", "later"), ran);
        assertSame(handler, Utils.mainHandler());
    }

    @Test
    public void eachThreadSortsWithItsOwnCollatorForTheCurrentLanguage() throws Exception {
        Locale before = Locale.getDefault();
        try {
            Locale.setDefault(Locale.US);
            Collator first = Utils.getCollator();
            assertSame(first, Utils.getCollator());
            AtomicReference<Collator> other = new AtomicReference<>();
            Thread elsewhere = new Thread(() -> other.set(Utils.getCollator()));
            elsewhere.start();
            elsewhere.join(5000);
            assertNotNull(other.get());
            assertNotSame("a Collator isn't safe to share between threads", first, other.get());

            Locale.setDefault(Locale.GERMANY);
            Collator german = Utils.getCollator();
            assertNotSame("a new language gets a new Collator", first, german);
            assertSame(german, Utils.getCollator());
            assertEquals(Collator.SECONDARY, german.getStrength());
        } finally {
            Locale.setDefault(before);
        }
    }

    @Test
    public void noConnectivityServiceReadsAsNoNetwork() {
        Context before = Utils.context;
        Utils.context = new ContextWrapper(RuntimeEnvironment.getApplication()) {
            @Override public Object getSystemService(String name) {
                return Context.CONNECTIVITY_SERVICE.equals(name) ? null : super.getSystemService(name);
            }
        };
        try {
            assertEquals(Utils.NetworkType.NONE, Utils.getNetworkType());
            assertFalse(Utils.isNetworkConnected());
        } finally {
            Utils.context = before;
        }
    }

    @Test
    public void theNetworkTypeComesFromTheDefaultNetworksTransport() {
        ConnectivityManager manager = (ConnectivityManager) RuntimeEnvironment.getApplication()
                .getSystemService(Context.CONNECTIVITY_SERVICE);
        ShadowConnectivityManager shadow = shadowOf(manager);
        assertEquals(Utils.NetworkType.MOBILE, typeOn(manager, ConnectivityManager.TYPE_MOBILE,
                NetworkCapabilities.TRANSPORT_CELLULAR));
        assertEquals(Utils.NetworkType.OTHER, typeOn(manager, ConnectivityManager.TYPE_WIFI,
                NetworkCapabilities.TRANSPORT_WIFI));
        assertEquals(Utils.NetworkType.MOBILE, typeOn(manager, ConnectivityManager.TYPE_BLUETOOTH,
                NetworkCapabilities.TRANSPORT_BLUETOOTH));
        assertEquals(Utils.NetworkType.OTHER, typeOn(manager, ConnectivityManager.TYPE_ETHERNET,
                NetworkCapabilities.TRANSPORT_ETHERNET));
        assertTrue(Utils.isNetworkConnected());
        shadow.setActiveNetworkInfo(null);
        assertEquals(Utils.NetworkType.NONE, Utils.getNetworkType());
        assertFalse(Utils.isNetworkConnected());
    }

    /** Makes a connected network of [type] the default, its capabilities naming [transport], and reads the type. */
    private static Utils.NetworkType typeOn(ConnectivityManager manager, int type, int transport) {
        ShadowConnectivityManager shadow = shadowOf(manager);
        NetworkInfo info = ShadowNetworkInfo.newInstance(NetworkInfo.DetailedState.CONNECTED, type, 0, true,
                NetworkInfo.State.CONNECTED);
        shadow.setActiveNetworkInfo(info);
        shadow.setDefaultNetworkActive(true);
        Network network = manager.getActiveNetwork();
        assertNotNull(network);
        NetworkCapabilities capabilities = ShadowNetworkCapabilities.newInstance();
        shadowOf(capabilities).addTransportType(transport);
        shadow.setNetworkCapabilities(network, capabilities);
        return Utils.getNetworkType();
    }

    private static void awaitQuietly(CountDownLatch latch) {
        try {
            latch.await(20, TimeUnit.SECONDS);
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
        }
    }

    private static int occurrences(String text, String needle) {
        return (text.length() - text.replace(needle, "").length()) / needle.length();
    }
}
