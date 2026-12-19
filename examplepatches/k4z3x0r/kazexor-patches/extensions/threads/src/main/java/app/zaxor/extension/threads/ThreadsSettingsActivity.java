/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
// extensions/threads/src/main/java/app/zaxor/extension/threads/ThreadsSettingsActivity.java

package app.zaxor.extension.threads;

import android.app.Activity;
import android.os.Bundle;

public class ThreadsSettingsActivity extends Activity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        ThreadsSettings.init(this);
        ThreadsSettingsDialog.show(this, this::finish);
    }
}
