package dev.abotmaker.ramblerenhancements;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import android.content.Context;
import android.content.SharedPreferences;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

/**
 * The suggestion-strip gate follows the SwiftKey Mode switch, not the shortcuts switch.
 *
 * <p>{@code RamblerSwiftKeyShortcutsStore.isActive} answers "may a text-expansion shortcut fire?",
 * which needs both switches. The strip pipeline used to reuse it, so turning text expansions off
 * silently stopped the Shift re-casing that the SwiftKey Mode screen still reported as on.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34)
public final class RamblerSwiftKeyStripGateTest {
    private static final String SWIFTKEY_ON = "pref_rambler_swiftkey_mode_enabled";
    private static final String SHORTCUTS_ON = "pref_rambler_swiftkey_shortcuts_enabled";

    @Before
    public void reset() {
        Context context = RuntimeEnvironment.getApplication();
        prefs(context).edit().clear().commit();
        // @-mentions are the gate's other source; keep them off so only SwiftKey Mode can answer.
        RamblerAtMentionStore.setEnabled(context, false);
    }

    @After
    public void tearDown() {
        RamblerSwiftKeyStripCase.resetForTesting();
    }

    @Test
    public void recasingStaysActiveWithShortcutsOff() {
        Context context = RuntimeEnvironment.getApplication();
        prefs(context).edit()
                .putBoolean(SWIFTKEY_ON, true)
                .putBoolean(SHORTCUTS_ON, false)
                .commit();

        assertFalse("shortcuts off must still stop expansions themselves",
                RamblerSwiftKeyShortcutsStore.isActive(context));
        assertNull("a shortcut trigger must not expand while the switch is off",
                RamblerSwiftKeyShortcutsStore.matchBeforeCursor(context, "ph", 3));

        assertTrue("but the mode switch itself is on",
                RamblerSwiftKeyShortcutsStore.isModeEnabled(context));
        assertTrue("so the strip pipeline keeps running the Shift re-casing",
                RamblerAtMentionStripRuntime.isStripFeatureActive(context));
    }

    @Test
    public void modeOffKeepsThePipelineQuietWithoutMentionsOrShift() {
        Context context = RuntimeEnvironment.getApplication();
        prefs(context).edit()
                .putBoolean(SWIFTKEY_ON, false)
                .putBoolean(SHORTCUTS_ON, true)
                .commit();

        assertFalse(RamblerSwiftKeyShortcutsStore.isModeEnabled(context));
        assertFalse(RamblerSwiftKeyShortcutsStore.isActive(context));
        assertFalse("shortcuts alone are not a reason to run the strip pipeline",
                RamblerAtMentionStripRuntime.isStripFeatureActive(context));
    }

    private static SharedPreferences prefs(Context context) {
        return context.getSharedPreferences("rambler_enhancements_prefs", Context.MODE_PRIVATE);
    }
}
