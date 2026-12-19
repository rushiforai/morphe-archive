/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
// extensions/duolingo/src/main/java/app/zaxor/extension/duolingo/DuolingoSettingsActivity.java

package app.zaxor.extension.duolingo;

import android.app.Activity;
import android.os.Bundle;

public class DuolingoSettingsActivity extends Activity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        DuolingoSettings.init(this);
        DuolingoSettingsDialog.show(this, this::finish);
    }
}
