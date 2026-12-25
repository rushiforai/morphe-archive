/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.zalo.settings;

import android.content.ClipData;
import android.content.ClipboardManager;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import static org.junit.Assert.*;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = {32, 35}, manifest = Config.NONE)
public class CheckedCopyTest {
    @Test public void onlyMatchingLatestMetadataMayBeCleared() {
        ClipboardManager manager = RuntimeEnvironment.getApplication().getSystemService(ClipboardManager.class);
        manager.setPrimaryClip(LocalPolicy.checkedClip("sample", "first"));
        assertTrue(manager.getPrimaryClipDescription().getExtras().getBoolean("android.content.extra.IS_SENSITIVE"));
        assertFalse(LocalPolicy.clearMatching(manager, "first", "second"));
        manager.setPrimaryClip(LocalPolicy.checkedClip("sample", "second"));
        assertFalse(LocalPolicy.clearMatching(manager, "first", "first"));
        assertTrue(manager.hasPrimaryClip());
        assertTrue(LocalPolicy.clearMatching(manager, "second", "second"));
        assertFalse(manager.hasPrimaryClip());
        manager.setPrimaryClip(ClipData.newPlainText("Text", "sample"));
        assertFalse(LocalPolicy.clearMatching(manager, "second", "second"));
        assertTrue(manager.hasPrimaryClip());
    }
}
