/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
// extensions/locket/src/main/java/app/zaxor/extension/locket/LocketSettingsActivity.java
// Java / Android API 26+ / Host activity for Locket Aurora Control Hub deep-link and launcher shortcut

package app.zaxor.extension.locket;

import android.app.Activity;
import android.os.Bundle;

public final class LocketSettingsActivity extends Activity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        LocketSettings.init(this);
    }

    private boolean hubOpen;

    @Override
    protected void onResume() {
        super.onResume();
        LocketAppLock.requireUnlock(this, () -> {
            if (hubOpen || isFinishing() || isDestroyed()) return;
            hubOpen = true;
            LocketSettingsDialog.show(this, this::finish);
        });
    }
}
