/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.locket;

import org.json.JSONObject;
import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;

public class LocketNativeConfigTest {
    @Before public void reset() { LocketSettings.resetAllForTests(); }

    @Test public void nativeOptionsAreIndependentAndReversible() {
        verify(LocketPatchFeature.FAST_SHUTTER, "android_camera_settle_wait", "false");
        verify(LocketPatchFeature.LANDSCAPE_POCKET, "android_orientation_rotation_enabled", "true");
        verify(LocketPatchFeature.ZOOM_BAR, "android_standalone_ultrawide_enabled", "true");
        verify(LocketPatchFeature.CATCHUP_REWIND, "android_catch_up_enabled", "true");
        verify(LocketPatchFeature.CAPTIONS_OVERLAYS, "android_music_caption_send_enabled", "true");
        verify(LocketPatchFeature.CLEAN_SAVE, "android_user_data_export_enabled", "true");
    }

    private void verify(LocketPatchFeature feature, String key, String expected) {
        LocketSettings.setEnabled(feature, true);
        assertNull(LocketHooks.resolveUiFlag(key, null));
        LocketSettings.markApplied(feature.id);
        assertEquals(expected, LocketHooks.resolveUiFlag(key, null));
        assertEquals("old", LocketHooks.resolveUiFlag(key + "_old", "old"));
        LocketSettings.setMasterPaused(true);
        assertEquals("old", LocketHooks.resolveUiFlag(key, "old"));
        LocketSettings.setMasterPaused(false);
        LocketSettings.setEnabled(feature, false);
        assertNull(LocketHooks.resolveUiFlag(key, null));
    }

    @Test public void editOnlyEmojiAndKeepRankingFields() throws Exception {
        String key = "quick_reaction_params";
        String raw = "{'default_reactions':['😄'],'time_weight':42,'suggestions_enabled':true}";
        LocketSettings.markApplied(LocketPatchFeature.QUICK_REACTIONS.id);
        assertEquals(raw, LocketHooks.resolveUiFlag(key, raw));
        LocketSettings.setEnabled(LocketPatchFeature.QUICK_REACTIONS, true);
        LocketSettings.setQuickReactions("🌈, 🥳");
        LocketSettings.setQuickReactions("🌈,🌈");
        assertFalse(LocketSettings.validReactions("not emoji"));
        assertFalse(LocketSettings.validReactions("🌈,"));
        JSONObject config = new JSONObject(LocketHooks.resolveUiFlag(key, raw));
        assertEquals("🥳", config.getJSONArray("default_reactions").getString(1));
        assertEquals(42, config.getInt("time_weight"));
        assertTrue(config.getBoolean("suggestions_enabled"));
        assertNull(LocketHooks.resolveUiFlag(key, null));
        assertEquals("broken", LocketHooks.resolveUiFlag(key, "broken"));
        assertEquals("{}", LocketHooks.resolveUiFlag(key, "{}"));
        LocketSettings.setMasterPaused(true);
        assertEquals(raw, LocketHooks.resolveUiFlag(key, raw));
    }
}
