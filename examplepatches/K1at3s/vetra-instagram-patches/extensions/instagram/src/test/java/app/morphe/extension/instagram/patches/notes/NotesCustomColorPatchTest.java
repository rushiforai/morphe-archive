/*
 * Copyright (C) 2026 Melo
 *
 * See the included NOTICE file for GPLv3 §7(b) terms that apply to this code.
 */

package app.morphe.extension.instagram.patches.notes;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import android.app.Application;
import android.graphics.Color;
import android.view.View;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

import app.morphe.extension.crimera.sharedPreference.SharedPref;
import app.morphe.extension.instagram.settings.Settings;
import app.morphe.extension.instagram.settings.SettingsStatus;
import app.morphe.extension.instagram.utils.Pref;
import app.morphe.extension.shared.Utils;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30, manifest = Config.NONE)
public class NotesCustomColorPatchTest {

    @Before
    public void setUp() {
        Application application = RuntimeEnvironment.getApplication();
        Utils.setContext(application);
        SettingsStatus.notesCustomTextColor = true;
        SharedPref.clearAll();
        SharedPref.setBooleanPref(Settings.ENABLE_NOTES_CUSTOM_TEXT_COLOR.key, true);
    }

    @Test
    public void normalizeHexColorValidatesAndUppercases() {
        assertEquals("#FF4081", NotesCustomColorPatch.normalizeHexColor("ff4081"));
        assertEquals("#00E676", NotesCustomColorPatch.normalizeHexColor(" #00e676 "));
        assertNull(NotesCustomColorPatch.normalizeHexColor("#123"));
        assertNull(NotesCustomColorPatch.normalizeHexColor("#GGGGGG"));
        assertNull(NotesCustomColorPatch.normalizeHexColor(""));
        assertNull(NotesCustomColorPatch.normalizeHexColor(null));
    }

    @Test
    public void hintColorRetainsRgbAndAppliesSemiTransparentAlpha() {
        int whiteHint = NotesCustomColorPatch.hintColorFor(Color.WHITE);
        assertEquals(0x99FFFFFF, whiteHint);

        int pinkHint = NotesCustomColorPatch.hintColorFor(0xFFFF4081);
        assertEquals(0x99FF4081, pinkHint);
    }

    @Test
    public void hexAndArgbOverridesFollowPersistedToggleState() {
        assertFalse(NotesCustomColorPatch.hasActiveCustomColor());
        assertEquals("#111111", NotesCustomColorPatch.overrideTextColorHex("#111111"));
        assertEquals("#222222", NotesCustomColorPatch.overrideBubbleColorHex("#222222"));

        Pref.setNotesCustomTextColorEnabled(true);
        Pref.setNotesCustomTextColorHex("#12AB34");
        assertTrue(NotesCustomColorPatch.hasActiveCustomColor());
        assertEquals("#12AB34", NotesCustomColorPatch.overrideTextColorHex("#111111"));
        assertEquals(Integer.valueOf(0xFF12AB34), NotesCustomColorPatch.overrideTextColorArgb(null));
        assertEquals("#222222", NotesCustomColorPatch.overrideBubbleColorHex("#222222"));

        Pref.setNotesCustomBubbleColorEnabled(true);
        Pref.setNotesCustomBubbleColorHex("aa55ff");
        assertEquals("#AA55FF", NotesCustomColorPatch.overrideBubbleColorHex(null));
        assertEquals(Integer.valueOf(0xFFAA55FF), NotesCustomColorPatch.overrideBubbleColorArgb(0xFF000000));
    }

    @Test
    public void selectingInstagramPresetYieldsCustomOverridesWithoutBlockingReCustomizing() {
        android.view.View bubbleView = new android.view.View(RuntimeEnvironment.getApplication());
        Object presetA = new Object();
        Object presetB = new Object();

        // 1. Composer opens with saved custom color on default state -> custom color stays active.
        Pref.setNotesCustomTextColorEnabled(true);
        Pref.setNotesCustomBubbleColorEnabled(true);
        NotesCustomColorPatch.onAfterDefaultCreationBubbleBind(bubbleView);
        assertTrue(NotesCustomColorPatch.hasActiveCustomColor());

        // 2. User selects Instagram built-in presetA -> custom overrides must clear immediately.
        NotesCustomColorPatch.onBeforeCreationBubbleApplyColors(bubbleView, presetA, 0xFF112233, 0xFFFFFFFF, null);
        assertFalse(Pref.notesCustomTextColorEnabled());
        assertFalse(Pref.notesCustomBubbleColorEnabled());
        assertEquals(Integer.valueOf(0xFF112233), NotesCustomColorPatch.overrideBubbleColorArgb(0xFF112233));

        // 3. User customizes text color over presetA and keeps typing (same presetA re-binds) -> custom sticks!
        Pref.setNotesCustomTextColorEnabled(true);
        NotesCustomColorPatch.onBeforeCreationBubbleApplyColors(bubbleView, presetA, 0xFF112233, 0xFFFFFFFF, null);
        assertTrue(Pref.notesCustomTextColorEnabled());

        // 4. User switches to a different Instagram presetB -> custom override clears for presetB.
        NotesCustomColorPatch.onBeforeCreationBubbleApplyColors(bubbleView, presetB, 0xFF445566, 0xFF000000, null);
        assertFalse(Pref.notesCustomTextColorEnabled());

        // 5. User switches back to "None / Default" (A05 after presetB) -> stays default cleanly.
        Pref.setNotesCustomBubbleColorEnabled(true);
        NotesCustomColorPatch.onAfterDefaultCreationBubbleBind(bubbleView);
        assertFalse(Pref.notesCustomBubbleColorEnabled());
    }

    @Test
    public void bubbleEditorSentinelsShiftColorsAndOverflowIntoNewSection() {
        java.util.List<Integer> igColors = java.util.Arrays.asList(
                0xFF111111, 0xFF222222, 0xFF333333, 0xFF444444, 0xFF555555, 0xFF666666,
                0xFF777777, 0xFF888888, 0xFF999999, 0xFFAAAAAA, 0xFFBBBBBB, 0xFFCCCCCC,
                0xFFDDDDDD, 0xFFEEEEEE, 0xFF123456, 0xFF234567, 0xFF345678, 0xFF456789,
                0xFF56789A, 0xFF6789AB, 0xFF789ABC, 0xFF89ABCD, 0xFF9ABCDE, 0xFFABCDEF,
                0xFF102030, 0xFF203040, 0xFF304050, 0xFF405060, 0xFF506070, 0xFF607080
        );
        java.util.List<Integer> merged = NotesCustomColorPatch.prependBubbleEditorSentinels(igColors);
        assertEquals(32, merged.size());
        assertEquals(Integer.valueOf(NotesCustomColorPatch.SENTINEL_TEXT_COLOR), merged.get(0));
        assertEquals(Integer.valueOf(NotesCustomColorPatch.SENTINEL_BUBBLE_COLOR), merged.get(1));
        assertEquals(Integer.valueOf(0xFF111111), merged.get(2));
        // 32 items / 6 per section = 6 sections (last 2 IG colors create a new 6th section).
        assertEquals(6, (int) Math.ceil(merged.size() / 6.0));
        assertEquals(Integer.valueOf(0xFF506070), merged.get(30));
        assertEquals(Integer.valueOf(0xFF607080), merged.get(31));

        // Sentinel drawable helper matches only our two sentinel packed colors.
        long textPacked = ((long) NotesCustomColorPatch.SENTINEL_TEXT_COLOR) << 32;
        long bubblePacked = ((long) NotesCustomColorPatch.SENTINEL_BUBBLE_COLOR) << 32;
        long normalPacked = ((long) 0xFF111111) << 32;
        assertTrue(NotesCustomColorPatch.getSentinelTileDrawableOrNull(textPacked) != null);
        assertTrue(NotesCustomColorPatch.getSentinelTileDrawableOrNull(bubblePacked) != null);
        assertNull(NotesCustomColorPatch.getSentinelTileDrawableOrNull(normalPacked));

        // Clicking a real IG swatch clears custom overrides and delegates back to Instagram.
        Pref.setNotesCustomTextColorEnabled(true);
        assertFalse(NotesCustomColorPatch.onBubbleEditorSwatchClick(null, 0xFF111111));
        assertFalse(Pref.notesCustomTextColorEnabled());
    }

    @Test
    public void customColorWithoutIgPresetEnablesApplyAndClearAndRestoresOnReset() {
        Application app = RuntimeEnvironment.getApplication();
        View applyBtn = new View(app);
        View clearBtn = new View(app);

        // 1. IG's StateFlow emit disables Apply (alpha=0.6f) and Clear when gtq.A01 == null.
        applyBtn.setEnabled(false);
        applyBtn.setAlpha(0.6f);
        clearBtn.setEnabled(false);
        NotesCustomColorPatch.syncBubbleEditorButtons(applyBtn, clearBtn, true);
        assertFalse(applyBtn.isEnabled());
        assertFalse(clearBtn.isEnabled());

        // 2. User sets custom Note text color via dialog OK -> Apply & Clear become enabled/opaque.
        Pref.setNotesCustomTextColorEnabled(true);
        NotesCustomColorPatch.syncBubbleEditorButtons(applyBtn, clearBtn, false);
        assertTrue(applyBtn.isEnabled());
        assertEquals(1f, applyBtn.getAlpha(), 0.001f);
        assertTrue(clearBtn.isEnabled());

        // 3. Subsequent IG emit with gtq.A01 == null tries to disable again -> hook re-enables them.
        applyBtn.setEnabled(false);
        applyBtn.setAlpha(0.6f);
        clearBtn.setEnabled(false);
        NotesCustomColorPatch.syncBubbleEditorButtons(applyBtn, clearBtn, true);
        assertTrue(applyBtn.isEnabled());
        assertEquals(1f, applyBtn.getAlpha(), 0.001f);
        assertTrue(clearBtn.isEnabled());

        // 4. User clears custom color without IG preset -> Apply returns to disabled/dimmed & Clear disabled.
        Pref.setNotesCustomTextColorEnabled(false);
        NotesCustomColorPatch.syncBubbleEditorButtons(applyBtn, clearBtn, false);
        assertFalse(applyBtn.isEnabled());
        assertEquals(0.6f, applyBtn.getAlpha(), 0.001f);
        assertFalse(clearBtn.isEnabled());
    }

    public static final class FakeCreationFragment {
        int lastSyncedCount;

        public static void $meloSyncPlaybackColor(Object fragment) {
            ((FakeCreationFragment) fragment).lastSyncedCount++;
        }
    }

    @Test
    public void primaryColorAndCreationDrawablesSyncWithoutInstagramPreset() {
        Pref.setNotesCustomTextColorEnabled(false);
        assertEquals(0xFFFFFFFF, NotesCustomColorPatch.overridePrimaryTextColor(0xFFFFFFFF));

        Pref.setNotesCustomTextColorEnabled(true);
        Pref.setNotesCustomTextColorHex("#111213");
        assertEquals(0xFF111213, NotesCustomColorPatch.overridePrimaryTextColor(0xFFFFFFFF));

        FakeCreationFragment fragment = new FakeCreationFragment();
        NotesCustomColorPatch.recordActiveCreationFragment(fragment);

        Application app = RuntimeEnvironment.getApplication();
        android.widget.LinearLayout bubble = new android.widget.LinearLayout(app);
        android.widget.TextView songTitle = new android.widget.TextView(app);
        android.graphics.drawable.ColorDrawable eqDrawable =
                new android.graphics.drawable.ColorDrawable(0xFFFFFFFF);
        songTitle.setCompoundDrawablesRelative(eqDrawable, null, null, null);
        bubble.addView(songTitle);

        NotesCustomColorPatch.onAfterDefaultCreationBubbleBind(bubble);
        assertEquals(0xFF111213, songTitle.getCurrentTextColor());
        assertTrue(eqDrawable.getColorFilter() != null);
        assertEquals(1, fragment.lastSyncedCount);

        Pref.setNotesCustomTextColorEnabled(false);
        NotesCustomColorPatch.onAfterDefaultCreationBubbleBind(bubble);
        assertEquals(2, fragment.lastSyncedCount);
    }
}
