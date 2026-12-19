/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
// extensions/waze/src/main/java/app/zaxor/extension/waze/WazeSettingsActivity.java

package app.zaxor.extension.waze;

import android.app.Activity;
import android.os.Bundle;

public class WazeSettingsActivity extends Activity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WazeSettings.init(this);
        WazeSettingsDialog.show(this, this::finish);
    }
}
