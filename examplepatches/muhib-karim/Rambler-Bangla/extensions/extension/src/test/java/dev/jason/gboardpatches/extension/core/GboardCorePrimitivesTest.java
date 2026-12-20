package dev.jason.gboardpatches.extension.core;
import static org.junit.Assert.*;
import android.app.Application;
import org.junit.*;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import java.lang.reflect.*;
import dev.jason.gboardpatches.extension.GboardExtensionTestHarness;
import dev.jason.gboardpatches.extension.GboardExtensionTestHarness.InMemoryPrefs;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettings;
import dev.jason.gboardpatches.extension.settings.GboardPrefCache;
@RunWith(RobolectricTestRunner.class) @Config(sdk = 35) public final class GboardCorePrimitivesTest {
    private Application app;
    private InMemoryPrefs prefs;
    private int prefReads;
    @Before public void setUp() {
        GboardReflect.clearCache(); GboardPrefCache.clearForTesting(); app = GboardExtensionTestHarness.unlockedApp(); prefReads = 0;
        prefs = new InMemoryPrefs() {
            @Override public boolean getBoolean(String k, boolean d) { prefReads++; return super.getBoolean(k, d); }
            @Override public int getInt(String k, int d) { prefReads++; return super.getInt(k, d); }
            @Override public String getString(String k, String d) { prefReads++; return super.getString(k, d); }
        };
        GboardPatchesSettings.setStorage(ctx -> prefs);
    }
    @After public void tearDown() {
        GboardPrefCache.clearForTesting(); GboardPatchesSettings.setStorage(null); GboardExtensionTestHarness.setUserUnlocked(app, true);
        GboardReflect.clearCache();
    }
    @Test public void reflectClassOrNullAndLookupHandleHierarchyAndMisses() {
        assertSame(SampleSub.class, GboardReflect.classOrNull(SampleSub.class.getName()));
        assertSame(SampleSub.class, GboardReflect.classOrNull(SampleSub.class.getName(), getClass().getClassLoader()));
        assertNull(GboardReflect.classOrNull("dev.jason.does.NotExist")); assertNull(GboardReflect.classOrNull(""));
        assertNull(GboardReflect.classOrNull(null)); Field inherited = GboardReflect.findField(SampleSub.class, "baseSecret");
        Field own = GboardReflect.findField(SampleSub.class, "subCount"); assertNotNull(inherited); assertNotNull(own);
        assertSame(inherited, GboardReflect.findField(SampleSub.class, "baseSecret"));
        assertNull(GboardReflect.findField(SampleSub.class, "missingField")); assertNull(GboardReflect.findField(SampleSub.class, "missingField"));
        assertNull(GboardReflect.findField(null, "subCount")); assertNull(GboardReflect.findField(SampleSub.class, ""));
        Method zeroArg = GboardReflect.findMethod(SampleSub.class, "ping");
        Method withArgs = GboardReflect.findMethod(SampleSub.class, "combine", String.class, int.class); assertNotNull(zeroArg); assertNotNull(withArgs);
        assertSame(withArgs, GboardReflect.findMethod(SampleSub.class, "combine", String.class, int.class));
        assertNull(GboardReflect.findMethod(SampleSub.class, "missingMethod")); assertNull(GboardReflect.findMethod(SampleSub.class, "missingMethod"));
        assertNull(GboardReflect.findMethod(null, "ping")); assertNull(GboardReflect.findMethod(SampleSub.class, null));
    }
    @Test public void reflectFieldAccessAndInvokeHandleNullThrowingAndClearCache() {
        SampleSub sub = new SampleSub(); assertEquals("init", GboardReflect.getField(sub, "baseSecret"));
        assertTrue(GboardReflect.setField(sub, "baseSecret", "updated")); assertEquals("updated", GboardReflect.getField(sub, "baseSecret"));
        assertFalse(GboardReflect.setField(sub, "subCount", "wrongType")); assertFalse(GboardReflect.setField(null, "subCount", 1));
        assertNull(GboardReflect.getField(null, "subCount")); assertNull(GboardReflect.getField(sub, "missing"));
        assertEquals("pong", GboardReflect.invoke(sub, "ping")); assertEquals("base", GboardReflect.invoke(SampleBase.class, sub, "baseOnly"));
        assertEquals("hi:7", GboardReflect.invokeWith(sub, "combine", new Class<?>[]{
            String.class, int.class
        }, "hi", 7));
        assertEquals("static:9", GboardReflect.invokeWith(SampleSub.class, null, "staticEcho", new Class<?>[]{
            int.class
        }, 9));
        assertNull(GboardReflect.invoke(sub, "boom")); assertNull(GboardReflect.invoke(null, "ping"));
        assertNull(GboardReflect.invokeWith((Object) null, "combine", new Class<?>[]{
            String.class
        }, "x"));
        assertNull(GboardReflect.invokeWith((Class<?>) null, sub, "ping", new Class<?>[0])); GboardReflect.clearCache();
        assertEquals("pong", GboardReflect.invoke(sub, "ping"));
    }
    @Test public void prefCacheCachesValuesAndInvalidatesOnExternalEdits() {
        prefs.edit().putBoolean("flag_a", true).putInt("num_b", 42).putString("str_c", "hello").commit();
        assertTrue(GboardPrefCache.getBoolean(app, "flag_a", false)); assertEquals(42, GboardPrefCache.getInt(app, "num_b", 0));
        assertEquals("hello", GboardPrefCache.getString(app, "str_c", "fallback"));
        assertEquals("fallback", GboardPrefCache.getString(app, "missing_d", "fallback")); assertEquals(3, prefReads);
        // Subsequent reads must be served from cache without touching SharedPreferences.
        assertTrue(GboardPrefCache.getBoolean(app, "flag_a", false)); assertEquals(42, GboardPrefCache.getInt(app, "num_b", 0));
        assertEquals("hello", GboardPrefCache.getString(app, "str_c", "fallback"));
        assertEquals("fallback", GboardPrefCache.getString(app, "missing_d", "fallback")); assertEquals(3, prefReads);
        // External edit fires listener and invalidates only affected keys.
        prefs.edit().putBoolean("flag_a", false).putInt("num_b", 99).putString("missing_d", "added").commit();
        assertFalse(GboardPrefCache.getBoolean(app, "flag_a", true)); assertEquals(99, GboardPrefCache.getInt(app, "num_b", 0));
        assertEquals("added", GboardPrefCache.getString(app, "missing_d", "fallback"));
        assertEquals("hello", GboardPrefCache.getString(app, "str_c", "fallback")); assertEquals(6, prefReads);
        // Manual invalidation & clear() reset cached state cleanly.
        GboardPrefCache.invalidateKey("str_c"); assertEquals("hello", GboardPrefCache.getString(app, "str_c", "fallback")); assertEquals(7, prefReads);
        GboardPrefCache.invalidateKey(null); assertEquals(99, GboardPrefCache.getInt(app, "num_b", 0)); assertEquals(8, prefReads);
        prefs.edit().clear().commit(); assertTrue(GboardPrefCache.getBoolean(app, "flag_a", true)); assertEquals(9, prefReads);
    }
    @Test public void prefCacheRespectsDirectBootLockAndClearForTesting() {
        prefs.edit().putBoolean("db_flag", true).putInt("db_int", 7).putString("db_str", "ok").commit();
        assertTrue(GboardPrefCache.getBoolean(app, "db_flag", false)); assertEquals(7, GboardPrefCache.getInt(app, "db_int", 1));
        assertEquals("ok", GboardPrefCache.getString(app, "db_str", "def")); GboardExtensionTestHarness.setUserUnlocked(app, false);
        assertFalse(GboardPrefCache.getBoolean(app, "db_flag", false)); assertEquals(1, GboardPrefCache.getInt(app, "db_int", 1));
        assertEquals("def", GboardPrefCache.getString(app, "db_str", "def")); GboardExtensionTestHarness.setUserUnlocked(app, true);
        assertTrue(GboardPrefCache.getBoolean(app, "db_flag", false)); assertEquals(7, GboardPrefCache.getInt(app, "db_int", 1));
        assertEquals("ok", GboardPrefCache.getString(app, "db_str", "def")); int readsBeforeClear = prefReads; GboardPrefCache.clearForTesting();
        assertTrue(GboardPrefCache.getBoolean(app, "db_flag", false)); assertEquals(readsBeforeClear + 1, prefReads);
    }
    private static class SampleBase {
        private String baseSecret = "init";
        private String baseOnly() { return "base"; }
    }
    private static final class SampleSub extends SampleBase {
        private int subCount = 1;
        private String ping() { return "pong"; }
        private String combine(String s, int n) { return s + ":" + n; }
        private static String staticEcho(int n) { return "static:" + n; }
        private String boom() { throw new IllegalStateException("fail"); }
    }
}
