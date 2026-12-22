package app.hushtumblr.extension.shared;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import android.content.ContextWrapper;
import android.content.res.Resources;
import android.graphics.Color;

import org.junit.After;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

import java.lang.reflect.Field;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

import app.hushtumblr.extension.shared.settings.preference.LogBufferManager;

/** What a hook finds once settings are ready, the shared worker pool, and resource lookups. */
@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 30)
public class UtilsStartupTest {
    @After public void restore() throws Exception {
        Utils.setContext(RuntimeEnvironment.getApplication());
        Utils.awaitBackgroundTasksForTests();
    }

    /**
     * A hook on another thread waits for settingsReady() and then draws. The theme's colors were
     * set after the flag, so a hook quick off the mark drew with whatever they held before.
     */
    @Test public void aHookThatSeesSettingsReadyAlsoSeesTheThemeColors() throws Exception {
        Utils.settingsReady = false;
        Utils.setThemeLightColor(0x12345678);
        Utils.setThemeDarkColor(0x12345678);
        AtomicInteger light = new AtomicInteger();
        AtomicInteger dark = new AtomicInteger();
        CountDownLatch watching = new CountDownLatch(1);
        Thread hook = new Thread(() -> {
            watching.countDown();
            while (!Utils.settingsReady()) Thread.onSpinWait();
            light.set(Utils.getThemeLightColor());
            dark.set(Utils.getThemeDarkColor());
        });
        hook.start();
        assertTrue(watching.await(5, TimeUnit.SECONDS));
        Utils.setContext(RuntimeEnvironment.getApplication());
        hook.join(TimeUnit.SECONDS.toMillis(5));
        assertFalse("the hook never saw settings ready", hook.isAlive());
        assertEquals(Color.WHITE, light.get());
        assertEquals(Color.BLACK, dark.get());
    }

    /** A thread dump, or a diagnostic line's thread column, names the pool's threads as ours. */
    @Test public void backgroundWorkRunsOnANamedThreadThatEndsWhenIdle() throws Exception {
        AtomicReference<String> name = new AtomicReference<>();
        assertTrue(Utils.runOnBackgroundThread(() -> name.set(Thread.currentThread().getName())));
        Utils.awaitBackgroundTasksForTests();
        assertTrue(name.get(), name.get().matches("HushTumblr-Worker-\\d+"));

        Field field = Utils.class.getDeclaredField("backgroundThreadPool");
        field.setAccessible(true);
        ThreadPoolExecutor pool = (ThreadPoolExecutor) field.get(null);
        assertTrue("idle core threads are kept for the life of the process", pool.allowsCoreThreadTimeOut());
    }

    /** A search across every type that misses used to log that its message couldn't be built. */
    @Test public void aMissAcrossEveryTypeSaysWhichName() throws Exception {
        LogBufferManager.clearLogBuffer();
        Field context = Utils.class.getDeclaredField("context");
        context.setAccessible(true);
        Object saved = context.get(null);
        context.set(null, null);
        try {
            assertEquals(0, ResourceUtils.getIdentifier(null, "hush_missing_anywhere"));
        } finally {
            context.set(null, saved);
        }
        String logged = LogBufferManager.snapshotForCrash(Integer.MAX_VALUE);
        assertTrue(logged, logged.contains("R.(any type).hush_missing_anywhere is null"));
        LogBufferManager.clearLogBuffer();
    }

    /** A name found once is looked up once; a miss is asked again, in case it turns up later. */
    @Test public void aFoundIdentifierIsLookedUpOnce() {
        Resources real = RuntimeEnvironment.getApplication().getResources();
        AtomicInteger lookups = new AtomicInteger();
        @SuppressWarnings("deprecation")
        Resources counting = new Resources(real.getAssets(), real.getDisplayMetrics(), real.getConfiguration()) {
            @Override public int getIdentifier(String name, String defType, String defPackage) {
                lookups.incrementAndGet();
                return name.equals("hush_found_name") ? 0x7f0a0001 : 0;
            }
        };
        Utils.setContext(new ContextWrapper(RuntimeEnvironment.getApplication()) {
            @Override public Resources getResources() {
                return counting;
            }
        });
        Utils.setActivity(null);

        for (int i = 0; i < 3; i++) {
            assertEquals(0x7f0a0001, ResourceUtils.getIdentifier(ResourceType.STRING, "hush_found_name"));
        }
        assertEquals(1, lookups.get());
        assertEquals(0, ResourceUtils.getIdentifier(ResourceType.STRING, "hush_missing_name"));
        assertEquals(0, ResourceUtils.getIdentifier(ResourceType.STRING, "hush_missing_name"));
        assertEquals(3, lookups.get());
    }
}
