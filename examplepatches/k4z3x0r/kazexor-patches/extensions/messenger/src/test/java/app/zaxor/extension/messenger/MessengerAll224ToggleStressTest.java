/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.messenger;

import org.junit.Before;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Exhaustive per-feature ON/OFF toggle matrix and ALL-ON / ALL-OFF runtime safety test
 * covering every single one of the 224 MessengerPatchFeature entries.
 */
public class MessengerAll224ToggleStressTest {

    @Before
    public void setUp() {
        MessengerSettings.setPaused(false);
        for (MessengerPatchFeature f : MessengerPatchFeature.values()) {
            MessengerSettings.markApplied(f.id);
        }
    }

    @Test
    public void everySingleFeatureHasUniqueIdAndUniquePrefKeyAndTogglesCleanly() {
        MessengerPatchFeature[] all = MessengerPatchFeature.values();
        assertEquals(238, all.length);

        Set<String> ids = new HashSet<>();
        Set<String> prefKeys = new HashSet<>();

        for (MessengerPatchFeature f : all) {
            assertTrue("Duplicate feature id: " + f.id, ids.add(f.id));
            if (f.isToggleable()) {
                assertTrue("Duplicate prefKey '" + f.prefKey + "' on " + f.id, prefKeys.add(f.prefKey));

                // Toggle ON -> verify active
                MessengerSettings.setFeatureEnabled(f, true);
                assertTrue("Failed to enable feature: " + f.id, MessengerSettings.getFeatureEnabled(f));
                assertTrue("Feature not active when ON: " + f.id, MessengerSettings.isActive(f));

                // Toggle OFF -> verify inactive
                MessengerSettings.setFeatureEnabled(f, false);
                assertFalse("Failed to disable feature: " + f.id, MessengerSettings.getFeatureEnabled(f));
                assertFalse("Feature still active when OFF: " + f.id, MessengerSettings.isActive(f));

                // Restore default
                MessengerSettings.setFeatureEnabled(f, f.defaultEnabled);
            }
        }
    }

    @Test
    public void allOnAndAllOffRuntimeHelpersExecuteWithZeroExceptions() {
        // 1) ALL-ON stress pass
        for (MessengerPatchFeature f : MessengerPatchFeature.values()) {
            if (f.isToggleable()) {
                MessengerSettings.setFeatureEnabled(f, true);
            }
        }
        exerciseRuntimeHelpers(true);

        // 2) ALL-OFF stress pass
        for (MessengerPatchFeature f : MessengerPatchFeature.values()) {
            if (f.isToggleable()) {
                MessengerSettings.setFeatureEnabled(f, false);
            }
        }
        exerciseRuntimeHelpers(false);

        // 3) Master Pause override pass
        for (MessengerPatchFeature f : MessengerPatchFeature.values()) {
            if (f.isToggleable()) {
                MessengerSettings.setFeatureEnabled(f, true);
            }
        }
        MessengerSettings.setPaused(true);
        assertFalse(MessengerSettings.isActive(MessengerPatchFeature.HIDE_READ_RECEIPTS));
        assertFalse(MessengerSettings.isActive(MessengerPatchFeature.X0R_ANTI_SCAM_DETECTOR));
        MessengerSettings.setPaused(false);

        // 4) JSON backup/restore & security exclusion check
        MessengerSettings.putString("msg_x0r_decoy_pin", "7788");
        MessengerSettings.setHideIncomingTypingEnabled(true);
        String json = MessengerSettings.exportJson();
        assertFalse("Decoy PIN must never leak in JSON export", json.contains("7788"));
        assertFalse("Decoy PIN prefKey must be excluded from backup", json.contains("msg_x0r_decoy_pin_panic_mode"));
        assertTrue("Incoming typing toggle should be backed up", json.contains("msg_x0r_hide_incoming_typing"));

        // 5) Quick presets & undo check
        MessengerSettings.applyQuickPreset("ghost");
        assertTrue(MessengerSettings.hasProfileUndoSnapshot());
        assertTrue(MessengerSettings.undoQuickPreset());
    }

    private void exerciseRuntimeHelpers(boolean allOn) {
        // Appearance & Nav helpers
        assertEquals(allOn ? "" : "Chats", MessengerAppearanceNavHelpers.filterTabLabel("Chats"));
        assertEquals(allOn, MessengerAppearanceNavHelpers.shouldHideTabBadge("INBOX"));
        assertEquals(!allOn, MessengerAppearanceNavHelpers.filterFacebookTabBadge(true));
        MessengerAppearanceNavHelpers.filterAndInjectTabs(new ArrayList<>());

        // Privacy & Call Buttons seam
        List<String> sampleList = new ArrayList<>();
        sampleList.add("normal_item");
        MessengerPrivacySafetyHelpers.filterCallButtonsFromList(sampleList);
        MessengerPrivacyAndContactsHelpers.filterTitleBarButtons(sampleList);
        MessengerMediaAndMenusHelpers.filterChatLongPressRows(new ArrayList<>(sampleList));

        // Telemetry & MQTT
        assertEquals(allOn, MessengerRuntime.shouldDropMqttTopic("/mqtt_health_stats"));
        assertEquals(allOn, MessengerRuntime.shouldDropMqttTopic("/t_net_stats"));
        assertEquals(allOn, MessengerWave14Helpers.shouldDropAnalyticsEvent("vpv_dwell_time"));
        assertEquals(allOn, MessengerWave14Helpers.shouldDropAnalyticsEvent("inbox_ad_click"));
        assertEquals(allOn, MessengerWave14Helpers.shouldDropAnalyticsEvent("mqtt_conn_drop"));
        assertFalse(MessengerWave14Helpers.shouldDropAnalyticsEvent("user_message_send"));

        // Wave 13, 14, 15, 16 helpers
        assertEquals("https://example.com/p", MessengerWave13Helpers.stripAdAttributionParams("https://example.com/p?fbclid=abc&utm_source=fb"));
        assertEquals("hello", MessengerWave13Helpers.sanitizeCopiedText("\u200Bhello\uFEFF"));
        assertEquals(allOn, MessengerWave15Helpers.isLikelyScamMessage("Tuyen CTV viec nhe luong cao 500k"));
        assertEquals("19034567890123", MessengerWave15Helpers.extractBankOrParcelCode("VCB: 19034567890123"));
        assertEquals("SPXVN99887766", MessengerWave15Helpers.extractBankOrParcelCode("Ma SPXVN99887766"));
        assertEquals(allOn, MessengerWave16Helpers.isStoryAutoLoopEnabled());
        String masked = MessengerWave16Helpers.maskContactNameIfEnabled("Nguyen Van A");
        if (allOn) {
            assertFalse("Nguyen Van A".equals(masked));
        } else {
            assertEquals("Nguyen Van A", masked);
        }
        assertTrue(MessengerWave16Helpers.isVietQrPayload("00020101021238570010A00000072701270006970436"));
        assertEquals(2, MessengerWave15Helpers.splitLongMessage("x".repeat(450), 250).size());
        assertEquals("1. One\n2. Two", MessengerWave15Helpers.formatAsQuotedBullets("One\nTwo"));

        // Wave O FULL APEX pure helpers
        assertEquals("01:24", MessengerWave17ApexHelpers.formatDurationMmSs(84));
        assertEquals("1.00 MB", MessengerWave17ApexHelpers.formatMb(1024L * 1024L));
        assertTrue(MessengerWave17ApexHelpers.shouldSilenceNoisyGroupMessage(true, "An", "hello", "tiền,họp"));
        assertFalse(MessengerWave17ApexHelpers.shouldSilenceNoisyGroupMessage(true, "An", "chuyển tiền ngay", "tiền,họp"));
        assertTrue(MessengerWave17ApexHelpers.shouldShieldStrangerCall("Người dùng Facebook", "Tú"));
        assertFalse(MessengerWave17ApexHelpers.shouldShieldStrangerCall("Đại Ca Tú", "Tú"));
        assertEquals(allOn, MessengerWave17ApexHelpers.isTapticEnabled());
    }
}
