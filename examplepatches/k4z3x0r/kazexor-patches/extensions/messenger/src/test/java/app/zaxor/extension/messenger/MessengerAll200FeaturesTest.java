/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.messenger;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Before;
import org.junit.Test;

import java.util.HashSet;
import java.util.Set;

/**
 * End-to-end A-to-Z automated verification across ALL Messenger X0R Settings features,
 * toggles, master-pause gating, slash commands (/calc, /time, /date, /now, custom macros),
 * 13-icon KazeXor + Meta One pack, quick profiles, and JSON export/import.
 */
public final class MessengerAll200FeaturesTest {

    @Before
    public void setUp() {
        MessengerSettings.clearTestState();
    }

    @Test
    public void everySingleMessengerSettingTogglesCleanlyAndRespectsMasterPause() {
        MessengerPatchFeature[] all = MessengerPatchFeature.values();
        assertTrue("Expected >= 200 MessengerPatchFeature entries, got " + all.length, all.length >= 200);

        Set<String> seenIds = new HashSet<>();
        Set<String> seenKeys = new HashSet<>();

        for (MessengerPatchFeature f : all) {
            assertNotNull("Null id", f.id);
            assertNotNull("Null section for " + f.id, f.section);
            assertTrue("Duplicate feature id: " + f.id, seenIds.add(f.id));
            if (f.prefKey != null) {
                assertTrue("Duplicate prefKey: " + f.prefKey, seenKeys.add(f.prefKey));
            }

            // Before markApplied -> must NOT be applied or active
            assertFalse("Feature should start unapplied: " + f.id, MessengerSettings.isApplied(f));
            assertFalse("Unapplied feature must not be active: " + f.id, MessengerSettings.isActive(f));

            // Mark applied -> verify applied & toggleable lifecycle
            MessengerSettings.markApplied(f.id);
            assertTrue("Feature should be applied: " + f.id, MessengerSettings.isApplied(f));

            if (f.prefKey != null) {
                MessengerSettings.setFeatureEnabled(f, true);
                assertTrue("Feature should be active when enabled: " + f.id, MessengerSettings.isActive(f));

                // Master Pause must silence every toggleable feature
                MessengerSettings.setPaused(true);
                assertFalse("Master Pause must silence " + f.id, MessengerSettings.isActive(f));
                MessengerSettings.setPaused(false);
                assertTrue("Unpausing must restore " + f.id, MessengerSettings.isActive(f));

                MessengerSettings.setFeatureEnabled(f, false);
                assertFalse("Feature should be inactive when disabled: " + f.id, MessengerSettings.isActive(f));
            } else {
                // Static build-time patch (non-toggleable) must remain safely active once applied
                assertTrue("Static applied patch should be active: " + f.id, MessengerSettings.isActive(f));
            }
        }
    }

    @Test
    public void everyFeatureIsSearchableInVietnameseAndEnglish() {
        for (MessengerPatchFeature f : MessengerPatchFeature.values()) {
            assertTrue("VI search miss for " + f.id,
                    new MessengerFeatureSearch(f.titleVi).matches(f));
            assertTrue("EN search miss for " + f.id,
                    new MessengerFeatureSearch(f.titleEn).matches(f));
        }
    }

    @Test
    public void slashCommandsAndQuickMacrosWorkEndToEnd() {
        assertEquals("250000*4 = 1,000,000", MessengerWave10Helpers.expandSlashCommand("/calc 250000*4"));
        assertEquals("100+25*4-50/2 = 175", MessengerWave10Helpers.expandSlashCommand("/calc 100+25*4-50/2"));
        assertNull("Division by zero must return null safely", MessengerWave10Helpers.expandSlashCommand("/calc 42/0"));
        assertNull("Non-slash text must return null", MessengerWave10Helpers.expandSlashCommand("hello world"));

        String t = MessengerWave10Helpers.expandSlashCommand("/time");
        String d = MessengerWave10Helpers.expandSlashCommand("/date");
        String n = MessengerWave10Helpers.expandSlashCommand("/now");
        assertNotNull("/time should expand", t);
        assertTrue("/time should contain colon: " + t, t.contains(":"));
        assertNotNull("/date should expand", d);
        assertTrue("/date should contain slash: " + d, d.contains("/"));
        assertNotNull("/now should expand", n);
        assertTrue("/now should contain separator: " + n, n.contains("·"));

        // Custom macro CRUD
        MessengerWave10Helpers.putMacro("/kazetest", "KazeXor Messenger Aurora OK");
        assertEquals("KazeXor Messenger Aurora OK", MessengerWave10Helpers.expandSlashCommand("/kazetest"));
        MessengerWave10Helpers.removeMacro("/kazetest");
        assertNull(MessengerWave10Helpers.expandSlashCommand("/kazetest"));
    }

    @Test
    public void thirteenIconPackMetadataIsCompleteAndUnique() {
        String[][] icons = MessengerWave13Helpers.META_ONE_ICON_OPTIONS;
        assertEquals(13, icons.length);
        Set<String> ids = new HashSet<>();
        Set<String> aliases = new HashSet<>();
        int kazexorCount = 0;
        for (String[] opt : icons) {
            assertEquals(5, opt.length);
            assertTrue("Duplicate icon id: " + opt[0], ids.add(opt[0]));
            assertTrue("Duplicate alias: " + opt[1], aliases.add(opt[1]));
            assertTrue("Alias must be fully qualified: " + opt[1], opt[1].startsWith("com.facebook.orca."));
            assertFalse("Blank VI label for " + opt[0], opt[2].trim().isEmpty());
            assertFalse("Blank EN label for " + opt[0], opt[3].trim().isEmpty());
            assertTrue("Invalid hex color for " + opt[0], opt[4].matches("^#[0-9A-Fa-f]{6}$"));
            if (opt[0].startsWith("kazexor_")) kazexorCount++;
        }
        assertEquals("Expected 5 KazeXor Original Adaptive Vector icons", 5, kazexorCount);
    }

    @Test
    public void quickProfilesAndJsonExportImportRoundTripCleanly() {
        for (MessengerPatchFeature f : MessengerPatchFeature.values()) {
            MessengerSettings.markApplied(f.id);
        }
        MessengerSettings.applyQuickPreset("ghost");
        assertTrue(MessengerSettings.isActive(MessengerPatchFeature.HIDE_READ_RECEIPTS));
        MessengerSettings.applyQuickPreset("smooth");
        assertEquals(120, MessengerSettings.getRefreshRateHz());
        MessengerSettings.applyQuickPreset("clean");
        assertTrue(MessengerSettings.isActive(MessengerPatchFeature.REMOVE_META_AI));

        String json = MessengerSettings.exportJson();
        assertNotNull(json);
        assertTrue(json.contains("\"version\""));

        MessengerSettings.clearTestState();
        for (MessengerPatchFeature f : MessengerPatchFeature.values()) {
            MessengerSettings.markApplied(f.id);
        }
        assertTrue("JSON import should succeed", MessengerSettings.importJson(json) > 0);
        assertTrue(MessengerSettings.isActive(MessengerPatchFeature.REMOVE_META_AI));
    }

    @Test public void calculatorRejectsNonFiniteValuesAndMacroText() {
        for (String text : new String[]{"NaN", "Infinity", "1e309", "1e308*9", "1/0", "/stk"}) {
            assertNull(text, MessengerWave10Helpers.expandSlashCommand("/calc " + text));
        }
    }
}
