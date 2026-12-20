package dev.jason.gboardpatches.extension.keyboard;
import dev.jason.gboardpatches.extension.GboardExtensionTestHarness.InMemoryPrefs;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.SharedPreferences;
import org.junit.*;
import java.lang.ref.Reference;
import java.lang.reflect.*;
import java.util.Map;
import static org.junit.Assert.*;
public final class GboardEnglishUppercaseToggleRuntimeBehaviorTest {
    @After public void tearDown() throws Exception { setApplicationContext(null); }
    @Test public void isEnabledReadsInjectedApplicationPreferences() throws Exception {
        InMemoryPrefs preferences = new InMemoryPrefs().strict(); GboardEnglishUppercaseToggleSettings.ensureDefaults(preferences);
        assertTrue(GboardEnglishUppercaseToggleSettings.writeEnabled(preferences, false));
        setApplicationContext(new SharedPreferencesContext(preferences)); assertFalse(GboardEnglishUppercaseToggleRuntime.isEnabled());
    }
    @Test public void isEnabledFallsBackToDefaultWhenStoredTypeIsInvalid() throws Exception {
        InMemoryPrefs preferences = new InMemoryPrefs().strict(); preferences.values.put(GboardEnglishUppercaseToggleSettings.PREF_KEY_ENABLED, "true");
        setApplicationContext(new SharedPreferencesContext(preferences)); assertFalse(GboardEnglishUppercaseToggleRuntime.isEnabled());
    }
    @Test public void patchedMetadataMarkersAreIdentityScoped() throws Exception {
        Method isPatched = GboardEnglishUppercaseToggleRuntime.class.getMethod("isPatchedMetadata", Object.class);
        Method markPatched = GboardEnglishUppercaseToggleRuntime.class.getMethod("markPatchedMetadata", Object.class);
        Object patched = new EqualValue("same"); Object equalButDistinctStock = new EqualValue("same");
        assertFalse((Boolean) isPatched.invoke(null, patched)); markPatched.invoke(null, patched); assertTrue((Boolean) isPatched.invoke(null, patched));
        assertFalse((Boolean) isPatched.invoke(null, equalButDistinctStock));
        assertFalse((Boolean) isPatched.invoke(null, new Object[] {
            null
        }));
    }
    @Test public void patchedMetadataCacheUsesOriginalIdentityAndReturnsCanonicalInstance() throws Exception {
        Method getCached = GboardEnglishUppercaseToggleRuntime.class.getMethod("getCachedPatchedMetadata", Object.class);
        Method cachePatched = GboardEnglishUppercaseToggleRuntime.class.getMethod("cachePatchedMetadata", Object.class, Object.class);
        Method isPatched = GboardEnglishUppercaseToggleRuntime.class.getMethod("isPatchedMetadata", Object.class);
        Object original = new EqualValue("original"); Object equalButDistinctOriginal = new EqualValue("original");
        Object patched = new EqualValue("patched"); Object losingRacePatched = new EqualValue("patched"); assertNull(getCached.invoke(null, original));
        assertSame(patched, cachePatched.invoke(null, original, patched)); assertSame(patched, getCached.invoke(null, original));
        assertSame(patched, cachePatched.invoke(null, original, losingRacePatched)); assertTrue((Boolean) isPatched.invoke(null, patched));
        assertFalse((Boolean) isPatched.invoke(null, losingRacePatched)); assertNull(getCached.invoke(null, equalButDistinctOriginal));
        Object distinctPatched = new EqualValue("patched");
        assertSame(distinctPatched, cachePatched.invoke(null, equalButDistinctOriginal, distinctPatched));
        assertSame(distinctPatched, getCached.invoke(null, equalButDistinctOriginal));
    }
    @Test public void cacheNullInputsDoNotCreateEntriesOrMarkers() throws Exception {
        Method getCached = GboardEnglishUppercaseToggleRuntime.class.getMethod("getCachedPatchedMetadata", Object.class);
        Method cachePatched = GboardEnglishUppercaseToggleRuntime.class.getMethod("cachePatchedMetadata", Object.class, Object.class);
        Method isPatched = GboardEnglishUppercaseToggleRuntime.class.getMethod("isPatchedMetadata", Object.class);
        Object patchedWithoutOriginal = new Object(); Object originalWithoutPatched = new Object();
        assertNull(getCached.invoke(null, new Object[] {
            null
        }));
        assertSame(patchedWithoutOriginal, cachePatched.invoke(null, new Object[] {
            null, patchedWithoutOriginal
        }));
        assertFalse((Boolean) isPatched.invoke(null, patchedWithoutOriginal));
        assertNull(cachePatched.invoke(null, new Object[] {
            originalWithoutPatched, null
        }));
        assertNull(getCached.invoke(null, originalWithoutPatched));
    }
    @Test public void queuedOriginalIdentityRemovesItsCacheEntryAfterReferentClears() throws Exception {
        Method getCached = GboardEnglishUppercaseToggleRuntime.class.getMethod("getCachedPatchedMetadata", Object.class);
        Method cachePatched = GboardEnglishUppercaseToggleRuntime.class.getMethod("cachePatchedMetadata", Object.class, Object.class);
        Object original = new Object(); Object patched = new Object(); cachePatched.invoke(null, original, patched);
        Field stateField = GboardEnglishUppercaseToggleRuntime.class.getDeclaredField("METADATA_IDENTITY_STATE"); stateField.setAccessible(true);
        Object state = stateField.get(null); Field cacheField = state.getClass().getDeclaredField("patchedMetadataByOriginal");
        cacheField.setAccessible(true); Object weakIdentityMap = cacheField.get(state);
        Field entriesField = weakIdentityMap.getClass().getDeclaredField("entries"); entriesField.setAccessible(true);
        Map<?, ?> entries = (Map<?, ?>) entriesField.get(weakIdentityMap); Reference<?> storedKey = null;
        for (Object candidate : entries.keySet()) {
            Reference<?> reference = (Reference<?>) candidate;
            if (reference.get() == original) { storedKey = reference; break; }
        }
        assertNotNull(storedKey); assertSame(patched, entries.get(storedKey)); storedKey.clear(); assertTrue(storedKey.equals(storedKey));
        assertTrue(storedKey.enqueue()); getCached.invoke(null, new Object()); assertFalse(entries.containsKey(storedKey));
    }
    private static void setApplicationContext(Context context) throws Exception {
        Field field = GboardEnglishUppercaseToggleRuntime.class.getDeclaredField("applicationContext"); field.setAccessible(true);
        field.set(null, context);
    }
    private static final class EqualValue {
        private final String value;
        private EqualValue(String value) { this.value = value; }
        @Override public boolean equals(Object other) { return other instanceof EqualValue equalValue && value.equals(equalValue.value); }
        @Override public int hashCode() { return value.hashCode(); }
    }
    private static final class SharedPreferencesContext extends ContextWrapper {
        private final SharedPreferences preferences;
        private SharedPreferencesContext(SharedPreferences preferences) { super(null); this.preferences = preferences; }
        @Override public Context getApplicationContext() { return this; }
        @Override public SharedPreferences getSharedPreferences(String name, int mode) { return preferences; }
    }
}
