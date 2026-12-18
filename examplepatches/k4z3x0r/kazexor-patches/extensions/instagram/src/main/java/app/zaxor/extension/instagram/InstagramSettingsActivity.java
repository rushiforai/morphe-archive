/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/instagram/src/main/java/app/zaxor/extension/instagram/InstagramSettingsActivity.java
// Java / Android API 26+ / Standalone host activity for Instagram X0R Aurora Hub

package app.zaxor.extension.instagram;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;

public class InstagramSettingsActivity extends Activity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        InstagramSettings.init(this);
        InstagramSettingsDialog.show(this, this::finish);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        if (InstagramFontManager.handleActivityResult(this, requestCode, resultCode, data)) {
            return;
        }
        super.onActivityResult(requestCode, resultCode, data);
    }
}
