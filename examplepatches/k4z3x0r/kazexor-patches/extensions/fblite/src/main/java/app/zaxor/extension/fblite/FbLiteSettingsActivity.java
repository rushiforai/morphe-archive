/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
// extensions/fblite/src/main/java/app/zaxor/extension/fblite/FbLiteSettingsActivity.java
// Java / Android API 26+ / Standalone host activity for Facebook Lite X0R Aurora Hub

package app.zaxor.extension.fblite;

import android.app.Activity;
import android.os.Bundle;

public class FbLiteSettingsActivity extends Activity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        FbLiteSettings.init(this);
        FbLiteSettingsDialog.show(this, this::finish);
    }
}
