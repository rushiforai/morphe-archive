/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.aurora;

import org.junit.After;
import org.junit.Test;

import java.util.Collections;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

public class AuroraFlagLabStoreTest {

    private static final String TEST_APP = "unit_test_app";

    @After
    public void tearDown() {
        AuroraFlagLabStore.clearObservedForTest(TEST_APP);
    }

    @Test
    public void sensitiveKeysAreStrictlyBlocked() {
        assertTrue(AuroraFlagLabStore.isSensitiveKey("oauth_access_token"));
        assertTrue(AuroraFlagLabStore.isSensitiveKey("session_cookie"));
        assertTrue(AuroraFlagLabStore.isSensitiveKey("user_password_hash"));
        assertTrue(AuroraFlagLabStore.isSensitiveKey("fb_dtsg"));
        assertTrue(AuroraFlagLabStore.isSensitiveKey("fcm_registration"));
        assertTrue(AuroraFlagLabStore.isSensitiveKey("user_uid"));
        assertTrue(AuroraFlagLabStore.isSensitiveKey("uid"));
        assertTrue(AuroraFlagLabStore.isSensitiveKey("client_sid"));
        assertTrue(AuroraFlagLabStore.isSensitiveKey("auth_header"));
        assertTrue(AuroraFlagLabStore.isSensitiveKey(""));
        assertTrue(AuroraFlagLabStore.isSensitiveKey(null));

        assertFalse(AuroraFlagLabStore.isSensitiveKey("ig_reels_ultra_hd_enabled"));
        assertFalse(AuroraFlagLabStore.isSensitiveKey("phenotype_3d_buildings_v2"));
        assertFalse(AuroraFlagLabStore.isSensitiveKey("spotify_enhanced_lyrics_car"));
        assertFalse(AuroraFlagLabStore.isSensitiveKey("maps_phenotype_enhanced_lane_guidance"));
        assertFalse(AuroraFlagLabStore.isSensitiveKey("sidebar_compact_mode"));
    }

    @Test
    public void internalX0rPrefsAreExcludedFromScanning() {
        assertTrue(AuroraFlagLabStore.isInternalX0rPrefs("x0r_flag_lab_instagram"));
        assertTrue(AuroraFlagLabStore.isInternalX0rPrefs("zaxor_settings"));
        assertTrue(AuroraFlagLabStore.isInternalX0rPrefs("aurora_tokens"));
        assertTrue(AuroraFlagLabStore.isInternalX0rPrefs("locket_patches_prefs"));
        assertFalse(AuroraFlagLabStore.isInternalX0rPrefs("com.instagram.android_preferences"));
        assertFalse(AuroraFlagLabStore.isInternalX0rPrefs("PhenotypePrefs"));
    }

    @Test
    public void recordObservedSkipsSensitiveAndCapsCorrectly() {
        AuroraFlagLabStore.recordObserved(TEST_APP, "access_token_v2", "secret123", "runtime", AuroraFlagLabStore.ValueKind.STRING);
        assertEquals(0, AuroraFlagLabStore.observedCount(TEST_APP));

        AuroraFlagLabStore.recordObserved(TEST_APP, "mc_reels_hd_upload", "false", "mobileconfig", AuroraFlagLabStore.ValueKind.BOOL);
        assertEquals(1, AuroraFlagLabStore.observedCount(TEST_APP));
        assertTrue(AuroraFlagLabStore.observedKeys(TEST_APP).contains("mc_reels_hd_upload"));
    }

    @Test
    public void listFlagsIncludesCuratedAndObservedEntries() {
        AuroraFlagLabStore.FlagPreset preset = new AuroraFlagLabStore.FlagPreset(
                "mc_dev_menu_enabled",
                "Menu Developer ẩn",
                "Hidden Developer Menu",
                "Mở cờ nội bộ",
                "Enable internal flag",
                AuroraFlagLabStore.ValueKind.BOOL,
                "true",
                "dev"
        );
        AuroraFlagLabStore.recordObserved(TEST_APP, "mc_extra_flag", "42", "mobileconfig", AuroraFlagLabStore.ValueKind.LONG);

        List<AuroraFlagLabStore.FlagEntry> list = AuroraFlagLabStore.listFlags(null, TEST_APP, Collections.singletonList(preset));
        assertEquals(2, list.size());
        assertEquals("mc_dev_menu_enabled", list.get(0).key);
        assertTrue(list.get(0).curated);
        assertFalse(list.get(0).modified);
        assertEquals("mc_extra_flag", list.get(1).key);
        assertEquals(AuroraFlagLabStore.ValueKind.LONG, list.get(1).kind);
    }

    @Test
    public void inferValueKindClassifiesSafely() {
        assertEquals(AuroraFlagLabStore.ValueKind.BOOL, AuroraFlagLabStore.inferValueKind(Boolean.TRUE));
        assertEquals(AuroraFlagLabStore.ValueKind.BOOL, AuroraFlagLabStore.inferValueKind("true"));
        assertEquals(AuroraFlagLabStore.ValueKind.LONG, AuroraFlagLabStore.inferValueKind(123L));
        assertEquals(AuroraFlagLabStore.ValueKind.DOUBLE, AuroraFlagLabStore.inferValueKind(1.5f));
        assertEquals(AuroraFlagLabStore.ValueKind.STRING, AuroraFlagLabStore.inferValueKind("variant_b"));
        StringBuilder longBlob = new StringBuilder();
        for (int i = 0; i < 200; i++) longBlob.append('a');
        assertNull(AuroraFlagLabStore.inferValueKind(longBlob.toString()));
    }

    @Test
    public void enableAllPresetsSkipsSensitiveAndCountsEligibleFlags() {
        AuroraFlagLabStore.FlagPreset safe1 = new AuroraFlagLabStore.FlagPreset(
                "ig_reels_ultra_hd_upload", "HD", "HD", "", "", AuroraFlagLabStore.ValueKind.BOOL, "true", "media");
        AuroraFlagLabStore.FlagPreset safe2 = new AuroraFlagLabStore.FlagPreset(
                "ig_hide_meta_verified_upsells", "Hide", "Hide", "", "", AuroraFlagLabStore.ValueKind.BOOL, "true", "clean");
        AuroraFlagLabStore.FlagPreset sensitive = new AuroraFlagLabStore.FlagPreset(
                "oauth_access_token", "Bad", "Bad", "", "", AuroraFlagLabStore.ValueKind.STRING, "x", "auth");

        int enabled = AuroraFlagLabStore.enableAllPresets(
                null, TEST_APP, java.util.Arrays.asList(safe1, safe2, sensitive, null));
        assertEquals(2, enabled);
        assertEquals(0, AuroraFlagLabStore.enableAllPresets(null, TEST_APP, Collections.emptyList()));
    }
}
