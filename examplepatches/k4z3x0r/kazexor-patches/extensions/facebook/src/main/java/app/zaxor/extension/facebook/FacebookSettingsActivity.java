/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
// extensions/facebook/src/main/java/app/zaxor/extension/facebook/FacebookSettingsActivity.java
// Java / Android API 26+ / Standalone host activity for Facebook X0R Aurora Hub

package app.zaxor.extension.facebook;

import android.app.Activity;
import android.os.Bundle;

public class FacebookSettingsActivity extends Activity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        FacebookSettings.init(this);
        FacebookSettingsDialog.show(this, this::finish);
    }
}
