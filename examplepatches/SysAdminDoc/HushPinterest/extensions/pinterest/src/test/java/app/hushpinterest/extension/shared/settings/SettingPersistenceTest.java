package app.hushpinterest.extension.shared.settings;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import android.content.SharedPreferences;

import app.hushpinterest.extension.shared.Utils;
import app.hushpinterest.extension.shared.settings.preference.SharedPrefCategory;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.Collections;

/** A failed disk write must not leave the process claiming a setting was saved. */
@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 30)
public class SettingPersistenceTest {
    private static final class FailingSetting extends Setting<String> {
        FailingSetting(String key) {
            super(key, "before", false, false, null, null);
        }

        @Override protected void load() {
            value = defaultValue;
        }

        @Override protected void setValueFromString(String newValue) {
            value = newValue;
        }

        @Override protected void saveToPreferences() {
            throw new IllegalStateException("injected commit failure");
        }
    }

    @Before public void setUp() {
        Utils.setContext(RuntimeEnvironment.getApplication());
    }

    @Test public void failedWriteRestoresTheValueThatIsStillOnDisk() {
        FailingSetting setting = new FailingSetting("persistence_failure_" + System.nanoTime());

        assertFalse("the caller was told a failed write succeeded", setting.save("after"));

        assertEquals("a failed write escaped into the live setting", "before", setting.get());
    }

    @Test public void savingATransientStringMustPersistIt() {
        StringSetting setting = new StringSetting("transient_string_" + System.nanoTime(), "before");
        Setting.privateSetValueFromString(setting, "after");
        long revision = setting.savedWriteRevision();
        assertTrue(setting.save("after"));
        assertEquals("after", Setting.preferences.preferences.getString(setting.key, null));
        assertEquals(revision + 1, setting.savedWriteRevision());
    }

    @Test public void failedWritesRestoreLegacyNumericStorageAndThePreviousLiveValue() throws Exception {
        for (boolean batch : new boolean[]{false, true}) {
            IntegerSetting setting = new IntegerSetting("legacy_numeric_" + System.nanoTime(), 1);
            Setting.preferences.preferences.edit().putInt(setting.key, 3).commit();
            Setting.privateSetValueFromString(setting, "4");
            long revision = setting.savedWriteRevision();
            try (FailingStore ignored = FailingStore.install(FailingStore.Fault.COMMIT_THROWS_AFTER_LANDING,
                    FailingStore.Fault.NONE)) {
                if (batch) {
                    try {
                        Setting.saveAll(Collections.singletonMap(setting, 5));
                        throw new AssertionError("a failed batch was reported as saved");
                    } catch (Setting.BatchFailed failed) {
                        assertTrue(failed.restored);
                    }
                } else {
                    assertFalse(setting.save(5));
                }
                assertEquals(3, Setting.preferences.preferences.getInt(setting.key, -1));
                assertEquals(Integer.valueOf(4), setting.savedValue());
                assertEquals(revision, setting.savedWriteRevision());
            }
        }
    }

    @Test public void aNumericRepresentationChangeDoesNotCountAsASavedEdit() throws Exception {
        for (boolean batch : new boolean[]{false, true}) {
            IntegerSetting setting = new IntegerSetting("numeric_noop_" + System.nanoTime(), 1);
            Setting.preferences.preferences.edit().putInt(setting.key, 3).commit();
            Setting.privateSetValueFromString(setting, "4");
            long revision = setting.savedWriteRevision();
            if (batch) Setting.saveAll(Collections.singletonMap(setting, 3));
            else assertTrue(setting.save(3));
            assertEquals("3", Setting.preferences.preferences.getString(setting.key, null));
            assertEquals(Integer.valueOf(3), setting.savedValue());
            assertEquals(revision, setting.savedWriteRevision());
        }
    }

    @Test public void aFailedWriteCannotRollBackANewerSuccessfulWrite() throws Exception {
        CountDownLatch firstCommitStarted = new CountDownLatch(1);
        CountDownLatch releaseFirstCommit = new CountDownLatch(1);
        AtomicInteger commits = new AtomicInteger();
        Setting<String> setting = new Setting<String>(
                "concurrent_persistence_" + System.nanoTime(), "before", false, false, null, null) {
            @Override protected void load() { value = defaultValue; }
            @Override protected void setValueFromString(String newValue) { value = newValue; }
            @Override protected void saveToPreferences() {
                int attempt = commits.incrementAndGet();
                if (attempt == 1) {
                    firstCommitStarted.countDown();
                    try {
                        assertTrue("the test never released the failed commit",
                                releaseFirstCommit.await(5, TimeUnit.SECONDS));
                    } catch (InterruptedException interrupted) {
                        Thread.currentThread().interrupt();
                        throw new AssertionError(interrupted);
                    }
                    throw new IllegalStateException("injected first commit failure");
                }
            }
        };

        java.util.concurrent.ExecutorService pool =
                java.util.concurrent.Executors.newFixedThreadPool(2);
        try {
            java.util.concurrent.Future<Boolean> first = pool.submit(() -> setting.save("first"));
            assertTrue("the first write never reached persistence",
                    firstCommitStarted.await(5, TimeUnit.SECONDS));
            java.util.concurrent.Future<Boolean> second = pool.submit(() -> setting.save("second"));
            assertFalse("the newer write ran inside the older write's rollback window",
                    second.isDone());

            releaseFirstCommit.countDown();
            assertFalse("the injected failure reported success", first.get(5, TimeUnit.SECONDS));
            assertTrue("the later write did not succeed", second.get(5, TimeUnit.SECONDS));
            assertEquals("the failed write erased a later successful value", "second", setting.get());
        } finally {
            releaseFirstCommit.countDown();
            pool.shutdownNow();
        }
    }

    /** Setting's store with every whole-file copy counted, until closed. */
    private static final class CountingStore implements AutoCloseable {
        final AtomicInteger copies = new AtomicInteger();
        private final Field field;
        private final Object replaced;

        CountingStore() throws ReflectiveOperationException {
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

        @Override public void close() throws IllegalAccessException {
            field.set(Setting.preferences, replaced);
        }
    }

    private static Object lastSavedStoredValue(Setting<?> setting) throws ReflectiveOperationException {
        Field field = Setting.class.getDeclaredField("lastSavedStoredValue");
        field.setAccessible(true);
        return field.get(setting);
    }

    /**
     * Pinterest's start makes every setting, well over a hundred, and each one used to copy the
     * whole preferences file to read its own key back. Each now reads only its key, and still keeps
     * exactly what's stored: the value in its own type, a legacy number as a number, and nothing for
     * a value of the wrong type, which loading clears.
     */
    @Test public void aNewSettingReadsOnlyItsOwnKey() throws Exception {
        String stamp = String.valueOf(System.nanoTime());
        SharedPreferences store = Setting.preferences.preferences;
        assertTrue(store.edit()
                .putBoolean("own_switch_" + stamp, true)
                .putString("own_text_" + stamp, "kept")
                .putInt("own_legacy_number_" + stamp, 7)
                .putString("own_wrong_switch_" + stamp, "yes")
                .putInt("own_wrong_text_" + stamp, 5)
                .commit());
        List<Setting<?>> made = new ArrayList<>();
        try (CountingStore counting = new CountingStore()) {
            made.add(new BooleanSetting("own_switch_" + stamp, false));
            made.add(new StringSetting("own_text_" + stamp, "default"));
            made.add(new IntegerSetting("own_legacy_number_" + stamp, 1));
            made.add(new BooleanSetting("own_wrong_switch_" + stamp, false));
            made.add(new StringSetting("own_wrong_text_" + stamp, "default"));
            made.add(new StringSetting("own_missing_" + stamp, "default"));
            assertEquals("a new setting copied the whole preferences file", 0, counting.copies.get());
        }
        assertEquals(true, made.get(0).savedValue());
        assertEquals("kept", made.get(1).savedValue());
        assertEquals(7, made.get(2).savedValue());
        assertEquals(false, made.get(3).savedValue());
        assertEquals("default", made.get(4).savedValue());
        assertFalse(store.contains("own_wrong_switch_" + stamp));
        assertFalse(store.contains("own_wrong_text_" + stamp));
        Map<String, ?> all = store.getAll();
        for (Setting<?> setting : made) {
            Object stored = lastSavedStoredValue(setting);
            assertEquals(setting.key, all.get(setting.key), stored);
            if (stored != null) assertSame(setting.key, all.get(setting.key).getClass(), stored.getClass());
            assertTrue(setting.key, setting.isSavedPreferenceUnchanged());
        }
        assertEquals(Integer.class, lastSavedStoredValue(made.get(2)).getClass());
        assertNull(lastSavedStoredValue(made.get(5)));
    }

    /** One key read back answers what the whole file would, for every type a preference can hold, either type first. */
    @Test public void oneKeyReadsBackAsTheWholeFileAnswersIt() {
        String stamp = String.valueOf(System.nanoTime());
        SharedPreferences store = Setting.preferences.preferences;
        Set<String> set = new HashSet<>(Arrays.asList("a", "b"));
        assertTrue(store.edit()
                .putString("read_text_" + stamp, "text")
                .putBoolean("read_switch_" + stamp, true)
                .putInt("read_int_" + stamp, 3)
                .putLong("read_long_" + stamp, 4L)
                .putFloat("read_float_" + stamp, 1.5f)
                .putStringSet("read_set_" + stamp, set)
                .commit());
        Map<String, ?> all = store.getAll();
        for (String name : new String[]{"text", "switch", "int", "long", "float", "set", "missing"}) {
            String key = "read_" + name + "_" + stamp;
            for (boolean storedAsBoolean : new boolean[]{true, false}) {
                Object read = Setting.storedObject(store, key, storedAsBoolean);
                assertEquals(key, all.get(key), read);
                if (read != null) assertSame(key, all.get(key).getClass(), read.getClass());
            }
        }
        assertNull(Setting.storedObject(store, "read_missing_" + stamp, true));
    }

    /**
     * Settings are made on whichever thread first loads their class, while the settings screen and a
     * backup read the list: every one made is listed and found once, and a loop over the list never
     * breaks.
     */
    @Test public void settingsMadeOnSeveralThreadsAreAllListedAndFound() throws Exception {
        String stamp = String.valueOf(System.nanoTime());
        ExecutorService pool = Executors.newFixedThreadPool(5);
        CountDownLatch go = new CountDownLatch(1);
        AtomicBoolean done = new AtomicBoolean();
        List<Setting<?>> made = new ArrayList<>();
        try {
            List<Future<List<Setting<?>>>> makers = new ArrayList<>();
            for (int thread = 0; thread < 4; thread++) {
                String prefix = "registry_" + stamp + "_" + thread + "_";
                makers.add(pool.submit(() -> {
                    go.await();
                    List<Setting<?>> mine = new ArrayList<>();
                    for (int at = 0; at < 100; at++) mine.add(new StringSetting(prefix + at, "x"));
                    return mine;
                }));
            }
            Future<?> reading = pool.submit(() -> {
                go.await();
                while (!done.get()) {
                    for (Setting<?> setting : Setting.allLoadedSettings()) {
                        if (setting.key == null) throw new AssertionError("a setting without a key");
                    }
                }
                return null;
            });
            go.countDown();
            for (Future<List<Setting<?>>> maker : makers) made.addAll(maker.get(1, TimeUnit.MINUTES));
            done.set(true);
            reading.get(1, TimeUnit.MINUTES);
        } finally {
            done.set(true);
            pool.shutdownNow();
        }
        assertEquals(400, made.size());
        List<Setting<?>> all = Setting.allLoadedSettings();
        assertEquals("a setting is listed twice", all.size(), new HashSet<>(all).size());
        assertTrue("a setting made on another thread isn't listed", all.containsAll(made));
        for (Setting<?> setting : made) assertSame(setting.key, setting, Setting.getSettingFromPath(setting.key));
    }

    /** The sorted list is a sorted copy: the list itself keeps the order the settings were made in. */
    @Test public void sortingTheListLeavesItsOrderAlone() throws Exception {
        String stamp = String.valueOf(System.nanoTime());
        // Made out of key order, so a list sorted in place can't come out the same.
        new StringSetting("zz_sort_" + stamp, "x");
        new StringSetting("aa_sort_" + stamp, "x");
        List<Setting<?>> before = new ArrayList<>(Setting.allLoadedSettings());
        Method sortedMethod = Setting.class.getDeclaredMethod("allLoadedSettingsSorted");
        sortedMethod.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<Setting<?>> sorted = (List<Setting<?>>) sortedMethod.invoke(null);
        assertEquals(before, Setting.allLoadedSettings());
        assertEquals(before.size(), sorted.size());
        for (int at = 1; at < sorted.size(); at++) {
            assertTrue(sorted.get(at - 1).key + " before " + sorted.get(at).key,
                    sorted.get(at - 1).key.compareTo(sorted.get(at).key) <= 0);
        }
    }
}
