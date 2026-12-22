package app.hushtumblr.extension.shared.settings;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import android.content.SharedPreferences;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

import app.hushtumblr.extension.shared.Utils;
import app.hushtumblr.extension.shared.settings.preference.SharedPrefCategory;

/** The setting registry across threads, one-key store reads, enums with bodies, and a switch's cleanup. */
@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 30)
public class SettingCoreTest {
    @Before public void setUp() {
        Utils.setContext(RuntimeEnvironment.getApplication());
    }

    /** Two settings classes loading on two threads used to share a plain list and map. */
    @Test public void settingsMadeOnSeveralThreadsAreAllRegistered() throws Exception {
        String prefix = "registry_" + System.nanoTime() + "_";
        int threads = 6;
        int each = 150;
        CountDownLatch start = new CountDownLatch(1);
        AtomicReference<Throwable> failure = new AtomicReference<>();
        AtomicBoolean making = new AtomicBoolean(true);
        Thread reader = new Thread(() -> {
            try {
                while (making.get()) {
                    for (Setting<?> setting : Setting.allLoadedSettings()) setting.key.length();
                }
            } catch (Throwable error) {
                failure.compareAndSet(null, error);
            }
        });
        List<Thread> makers = new ArrayList<>();
        for (int t = 0; t < threads; t++) {
            int thread = t;
            makers.add(new Thread(() -> {
                try {
                    start.await();
                    for (int i = 0; i < each; i++) new StringSetting(prefix + thread + "_" + i, "");
                } catch (Throwable error) {
                    failure.compareAndSet(null, error);
                }
            }));
        }
        reader.start();
        for (Thread maker : makers) maker.start();
        start.countDown();
        for (Thread maker : makers) maker.join(TimeUnit.SECONDS.toMillis(30));
        making.set(false);
        reader.join(TimeUnit.SECONDS.toMillis(5));
        if (failure.get() != null) throw new AssertionError(failure.get());

        HashSet<String> listed = new HashSet<>();
        for (Setting<?> setting : Setting.allLoadedSettings()) {
            if (setting.key.startsWith(prefix)) listed.add(setting.key);
        }
        assertEquals(threads * each, listed.size());
        for (int t = 0; t < threads; t++) {
            for (int i = 0; i < each; i++) {
                String key = prefix + t + "_" + i;
                Setting<?> found = Setting.getSettingFromPath(key);
                assertTrue("lost " + key, found != null && found.key.equals(key));
            }
        }
    }

    @Test public void aRowWithNoKeyFindsNoSetting() {
        assertNull(Setting.getSettingFromPath(null));
    }

    /** Every save, and every setting made, copied the whole preference file to read one key. */
    @Test public void aSettingReadsOnlyItsOwnKey() throws Exception {
        try (CountingStore store = CountingStore.install()) {
            StringSetting setting = new StringSetting("own_key_" + System.nanoTime(), "before");
            assertTrue(setting.save("after"));
            setting.noteSavedPreferenceChange();
            assertTrue(setting.isSavedPreferenceUnchanged());
            assertTrue(setting.save("before"));
            assertEquals("whole-file copies", 0, store.copies.get());
        }
    }

    /** One key's read answers exactly what the whole file's copy holds for it. */
    @Test public void theStoredObjectComesBackAsItWasWritten() {
        SharedPrefCategory category = Setting.preferences;
        String prefix = "stored_" + System.nanoTime() + "_";
        category.preferences.edit()
                .putString(prefix + "string", "text")
                .putBoolean(prefix + "boolean", true)
                .putInt(prefix + "int", 3)
                .putLong(prefix + "long", 4L)
                .putFloat(prefix + "float", 5.5f)
                .putStringSet(prefix + "set", Collections.singleton("one"))
                .commit();
        Map<String, ?> all = category.preferences.getAll();
        for (String type : new String[]{"string", "boolean", "int", "long", "float", "set"}) {
            Object stored = category.getStored(prefix + type);
            assertEquals(type, all.get(prefix + type), stored);
            assertSame(type, all.get(prefix + type).getClass(), stored.getClass());
        }
        assertNull(category.getStored(prefix + "absent"));
    }

    private enum Shade {
        PLAIN,
        FANCY {
            @Override boolean fancy() {
                return true;
            }
        };

        boolean fancy() {
            return false;
        }
    }

    /** A default whose constant has a body is an anonymous subclass, which has no constants. */
    @Test public void anEnumWhoseDefaultHasABodyParsesAndLoads() {
        EnumSetting<Shade> parsed = new EnumSetting<>("shade_parsed_" + System.nanoTime(), Shade.FANCY);
        Setting.privateSetValueFromString(parsed, "plain");
        assertEquals(Shade.PLAIN, parsed.savedValue());

        String key = "shade_loaded_" + System.nanoTime();
        Setting.preferences.preferences.edit().putString(key, "PLAIN").commit();
        EnumSetting<Shade> loaded = new EnumSetting<>(key, Shade.FANCY);
        assertEquals(Shade.PLAIN, loaded.savedValue());
        assertEquals("the stored choice was thrown away", "PLAIN",
                Setting.preferences.preferences.getString(key, null));
    }

    /** A switch turned back to its default removes the stored value, and that commit can fail. */
    @Test public void aSwitchWhoseCleanupFailsStillTakesTheValue() {
        BooleanSetting setting = new BooleanSetting("switch_cleanup_" + System.nanoTime(), false);
        assertTrue(setting.save(true));
        try (FailingStore ignored = FailingStore.install(FailingStore.Fault.LOST)) {
            BooleanSetting.privateSetValue(setting, false);
        }
        assertFalse(setting.savedValue());
    }

    /** Counts getAll() on Setting's store until closed. */
    private static final class CountingStore implements AutoCloseable {
        final AtomicInteger copies = new AtomicInteger();
        private final Field field;
        private final Object replaced;

        private CountingStore() throws ReflectiveOperationException {
            field = SharedPrefCategory.class.getDeclaredField("preferences");
            field.setAccessible(true);
            replaced = field.get(Setting.preferences);
            SharedPreferences target = (SharedPreferences) replaced;
            field.set(Setting.preferences, Proxy.newProxyInstance(target.getClass().getClassLoader(),
                    new Class<?>[]{SharedPreferences.class}, (proxy, method, args) -> {
                        if (method.getName().equals("getAll")) copies.incrementAndGet();
                        try {
                            return method.invoke(target, args);
                        } catch (InvocationTargetException failure) {
                            throw failure.getCause();
                        }
                    }));
        }

        static CountingStore install() throws ReflectiveOperationException {
            return new CountingStore();
        }

        @Override public void close() throws IllegalAccessException {
            field.set(Setting.preferences, replaced);
        }
    }
}
