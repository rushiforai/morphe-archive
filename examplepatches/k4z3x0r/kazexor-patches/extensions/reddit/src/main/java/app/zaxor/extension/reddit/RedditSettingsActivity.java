/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
// extensions/reddit/src/main/java/app/zaxor/extension/reddit/RedditSettingsActivity.java

package app.zaxor.extension.reddit;

import android.app.Activity;
import android.os.Bundle;

public class RedditSettingsActivity extends Activity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        RedditSettings.init(this);
        RedditSettingsDialog.show(this, this::finish);
    }
}
