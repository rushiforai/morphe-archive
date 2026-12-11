/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.zalo.call;

import org.junit.Test;

import java.util.LinkedHashMap;
import java.util.Map;

import app.zaxor.extension.zalo.settings.SettingsBackup;
import app.zaxor.extension.zalo.settings.SettingsReset;
import app.zaxor.extension.zalo.settings.ZaxorPrefs;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Pure-JVM tests for silent post-recording toast suppression when the progress popup is disabled.
 */
public class RecordingToastPolicyTest {

    @Test
    public void fallbackToastIsSuppressedByDefaultWhenProgressOff() {
        // Default state with progress OFF: postToastEnabled=false -> completely silent!
        assertFalse(RecordingProgressUi.shouldShowFallbackToast(false, false));
        // Progress popup active in foreground -> popup handles it, no duplicate toast.
        assertFalse(RecordingProgressUi.shouldShowFallbackToast(true, false));
        assertFalse(RecordingProgressUi.shouldShowFallbackToast(true, true));
        // Only when progress popup is NOT handling it AND user explicitly opted in to short toasts.
        assertTrue(RecordingProgressUi.shouldShowFallbackToast(false, true));
    }

    @Test
    public void statusToastRespectsSilentModeWhenBothPopupAndToastOff() {
        assertFalse(RecordingProgressUi.shouldShowStatusToast(false, false));
        assertTrue(RecordingProgressUi.shouldShowStatusToast(true, false));
        assertTrue(RecordingProgressUi.shouldShowStatusToast(false, true));
        assertTrue(RecordingProgressUi.shouldShowStatusToast(true, true));
    }

    @Test
    public void postToastPrefIsPortableInBackupAndReset() {
        Map<String, Object> input = new LinkedHashMap<>();
        input.put(ZaxorPrefs.CALL_RECORDING_PROGRESS, Boolean.FALSE);
        input.put(ZaxorPrefs.CALL_RECORDING_POST_TOAST, Boolean.TRUE);
        String json = SettingsBackup.exportToJson(input, "test");
        SettingsBackup.ParseResult parsed = SettingsBackup.parseBackupJson(json);
        assertTrue(parsed.isOk());
        assertEquals(Boolean.FALSE, parsed.entries.get(ZaxorPrefs.CALL_RECORDING_PROGRESS));
        assertEquals(Boolean.TRUE, parsed.entries.get(ZaxorPrefs.CALL_RECORDING_POST_TOAST));
        assertTrue(SettingsReset.keysToReset(input).contains(ZaxorPrefs.CALL_RECORDING_POST_TOAST));
    }
}
