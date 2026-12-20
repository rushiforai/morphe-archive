package dev.jason.gboardpatches.extension.writingtools;
import dev.jason.gboardpatches.extension.GboardExtensionTestHarness.InMemoryPrefs;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.SharedPreferences;
import org.junit.*;
import java.lang.reflect.Field;
import static org.junit.Assert.*;
public final class GboardAiWritingToolsSignalRuntimeTest {
    @After public void tearDown() throws Exception { applicationContextField().set(null, null); }
    @Test public void masterOnChangesOnlyFalseResultsForThreeExactStaticIdentities() throws Exception {
        InMemoryPrefs preferences = new InMemoryPrefs(); GboardAiWritingToolsSettings.ensureDefaults(preferences);
        applicationContextField().set(null, new SharedPreferencesContext(preferences)); Object shownInBar = Class.forName("gvu").getField("a").get(null);
        Object unsupervised = Class.forName("lvi").getField("b").get(null); Object minorsPassed = Class.forName("gqd").getField("a").get(null);
        assertTrue(GboardAiWritingToolsRuntime.applySignalResult(shownInBar, false));
        assertTrue(GboardAiWritingToolsRuntime.applySignalResult(unsupervised, false));
        assertTrue(GboardAiWritingToolsRuntime.applySignalResult(minorsPassed, false));
        assertTrue(GboardAiWritingToolsRuntime.applySignalResult(shownInBar, true));
        Object sameClassDifferentIdentity = Class.forName("pei").getConstructor().newInstance();
        assertFalse(GboardAiWritingToolsRuntime.applySignalResult(sameClassDifferentIdentity, false));
    }
    @Test public void masterOffPreservesFalseTargetSignal() throws Exception {
        InMemoryPrefs preferences = new InMemoryPrefs(); GboardAiWritingToolsSettings.ensureDefaults(preferences);
        GboardAiWritingToolsSettings.writeEnabled(preferences, false); applicationContextField().set(null, new SharedPreferencesContext(preferences));
        Object shownInBar = Class.forName("gvu").getField("a").get(null); assertFalse(GboardAiWritingToolsRuntime.applySignalResult(shownInBar, false));
    }
    @Test public void signalSpecificationsUseExact1803Fields() {
        assertArrayEquals(new String[]{
            "gvu#a", "lvi#b", "gqd#a"
        }, GboardAiWritingToolsRuntime.forcedSignalTargetSpecsForTesting());
    }
    private static Field applicationContextField() throws Exception {
        Field field = GboardAiWritingToolsRuntime.class.getDeclaredField("applicationContext"); field.setAccessible(true); return field;
    }
    private static final class SharedPreferencesContext extends ContextWrapper {
        private final SharedPreferences preferences;
        private SharedPreferencesContext(SharedPreferences preferences) { super(null); this.preferences = preferences; }
        @Override public Context getApplicationContext() { return this; }
        @Override public SharedPreferences getSharedPreferences(String name, int mode) { return preferences; }
    }
}
