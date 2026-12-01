package dev.jason.gboardpatches.extension.swiftkey;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import android.content.Context;
import android.content.SharedPreferences;

import org.junit.After;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

import java.lang.reflect.Method;

import dev.abotmaker.ramblerenhancements.RamblerAtMentionStore;
import dev.abotmaker.ramblerenhancements.RamblerSwiftKeyShortcutsStore;

/**
 * One SwiftKey toggle, one store.
 *
 * <p>{@code RamblerSwiftKeyShortcutsStore} reads {@code pref_rambler_swiftkey_mode_enabled} from the
 * Rambler Enhancements preferences, and the suggestion strip gates on that store. The jason-side
 * screen used to write the same key into the patches preferences, so the switch and the strip could
 * disagree forever; these tests pin the shared store and that the strip pipeline sees the value.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34)
public final class GboardSwiftKeySettingsTest {
    private static final String MODE_KEY = "pref_rambler_swiftkey_mode_enabled";
    private static final String RAMBLER_PREFS = "rambler_enhancements_prefs";
    private static final String PATCHES_PREFS = "gboard_patches_settings";

    @After
    public void reset() {
        Context context = RuntimeEnvironment.getApplication();
        GboardSwiftKeySettings.writeEnabled(context, false);
        GboardSwiftKeySettings.writeShiftCaseEnabled(context, false);
        RamblerAtMentionStore.setEnabled(context, true);
    }

    @Test
    public void writesTheStoreTheStripPipelineReads() throws Exception {
        Context context = RuntimeEnvironment.getApplication();
        context.getSharedPreferences(PATCHES_PREFS, Context.MODE_PRIVATE).edit().clear().commit();
        context.getSharedPreferences(RAMBLER_PREFS, Context.MODE_PRIVATE).edit().clear().commit();
        // @-mentions have their own source in the same pipeline; turn them off so the gate can only
        // be answering about the SwiftKey switch under test.
        RamblerAtMentionStore.setEnabled(context, false);

        assertTrue(GboardSwiftKeySettings.writeEnabled(context, true));
        assertTrue(GboardSwiftKeySettings.readEnabled(context));

        SharedPreferences rambler =
                context.getSharedPreferences(RAMBLER_PREFS, Context.MODE_PRIVATE);
        SharedPreferences patches =
                context.getSharedPreferences(PATCHES_PREFS, Context.MODE_PRIVATE);
        assertTrue("the switch must land in the Rambler store",
                rambler.getBoolean(MODE_KEY, false));
        assertFalse("and must not create a second copy in the patches store",
                patches.contains(MODE_KEY));

        assertTrue("the shortcuts store reads the same switch",
                RamblerSwiftKeyShortcutsStore.isActive(context));
        assertTrue("so the suggestion-strip pipeline is active",
                stripPipelineActive(context));

        assertTrue(GboardSwiftKeySettings.writeEnabled(context, false));
        assertFalse(RamblerSwiftKeyShortcutsStore.isActive(context));
        assertFalse(stripPipelineActive(context));
    }

    @Test
    public void readsAValueTheRamblerSideStored() {
        Context context = RuntimeEnvironment.getApplication();
        context.getSharedPreferences(RAMBLER_PREFS, Context.MODE_PRIVATE)
                .edit().putBoolean(MODE_KEY, true).commit();

        assertTrue("a switch set by the Rambler side must show up here",
                GboardSwiftKeySettings.readEnabled(context));
    }

    /** The package-private gate on the strip runtime, called the way the runtime itself sees it. */
    private static boolean stripPipelineActive(Context context) throws Exception {
        Class<?> runtime =
                Class.forName("dev.abotmaker.ramblerenhancements.RamblerAtMentionStripRuntime");
        Method gate = runtime.getDeclaredMethod("isStripFeatureActive", Context.class);
        gate.setAccessible(true);
        return Boolean.TRUE.equals(gate.invoke(null, context));
    }

    @Test
    public void shortCaseToggleUsesTheSameFile() {
        Context context = RuntimeEnvironment.getApplication();
        assertTrue(GboardSwiftKeySettings.writeShiftCaseEnabled(context, true));
        SharedPreferences rambler =
                context.getSharedPreferences(RAMBLER_PREFS, Context.MODE_PRIVATE);
        assertTrue(rambler.getBoolean("pref_rambler_swiftkey_strip_case_enabled", false));
        assertEquals(true, GboardSwiftKeySettings.readShiftCaseEnabled(context));
    }
}
