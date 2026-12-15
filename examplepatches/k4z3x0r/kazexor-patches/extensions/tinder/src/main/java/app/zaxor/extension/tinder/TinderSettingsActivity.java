/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/tinder/src/main/java/app/zaxor/extension/tinder/TinderSettingsActivity.java

package app.zaxor.extension.tinder;

import android.app.Activity;
import android.os.Bundle;

public class TinderSettingsActivity extends Activity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        TinderSettings.init(this);
        TinderSettingsDialog.show(this, this::finish);
    }
}
