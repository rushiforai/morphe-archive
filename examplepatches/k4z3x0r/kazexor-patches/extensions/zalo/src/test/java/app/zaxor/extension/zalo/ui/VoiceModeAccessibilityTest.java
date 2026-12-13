/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/zalo/src/test/java/app/zaxor/extension/zalo/ui/VoiceModeAccessibilityTest.java

package app.zaxor.extension.zalo.ui;

import android.graphics.Rect;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 32, manifest = Config.NONE)
public class VoiceModeAccessibilityTest {

    @Test
    public void classifiesVoiceToTextAndVoiceMessageModeToggles() {
        assertEquals(VoiceModeAccessibility.VoiceControlRole.OPEN_VOICE_PANEL,
                VoiceModeAccessibility.classifyControl("new_chat_input_btn_show_voice", "ImageView", false));
        assertEquals(VoiceModeAccessibility.VoiceControlRole.VOICE_TO_TEXT_MODE,
                VoiceModeAccessibility.classifyControl("tab_stt_dictation", "ImageButton", true));
        assertEquals(VoiceModeAccessibility.VoiceControlRole.VOICE_MESSAGE_MODE,
                VoiceModeAccessibility.classifyControl("btn_switch_to_voice", "ImageButton", true));
        assertEquals(VoiceModeAccessibility.VoiceControlRole.SWITCH_VOICE_OR_STT_MODE,
                VoiceModeAccessibility.classifyControl("mode_switch_icon", "ImageView", true));
        assertEquals(VoiceModeAccessibility.VoiceControlRole.NONE,
                VoiceModeAccessibility.classifyControl("unrelated_avatar", "ImageView", false));
    }

    @Test
    public void producesClearBilingualTalkBackLabels() {
        String vi = VoiceModeAccessibility.labelForRole(VoiceModeAccessibility.VoiceControlRole.VOICE_MESSAGE_MODE, true);
        String en = VoiceModeAccessibility.labelForRole(VoiceModeAccessibility.VoiceControlRole.VOICE_MESSAGE_MODE, false);
        assertTrue(vi.contains("tin nhắn thoại"));
        assertTrue(en.toLowerCase().contains("voice message"));
        assertFalse(VoiceModeAccessibility.labelForRole(VoiceModeAccessibility.VoiceControlRole.SWITCH_VOICE_OR_STT_MODE, true).isEmpty());
    }

    @Test
    public void expandsTinyHitRectToAtLeast48dpTarget() {
        Rect tiny = new Rect(100, 100, 148, 148); // 48px on xxhdpi = 16dp (too small for TalkBack/touch!)
        Rect expanded = VoiceModeAccessibility.computeExpandedHitRect(tiny, 144, 1080, 2400);
        assertTrue("Width must be >= 144px (48dp)", expanded.width() >= 144);
        assertTrue("Height must be >= 144px (48dp)", expanded.height() >= 144);
        assertTrue(expanded.contains(tiny));
    }
}
