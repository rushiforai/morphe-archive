/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
// extensions/soundcloud/src/main/java/app/zaxor/extension/soundcloud/SoundCloudSettingsActivity.java

package app.zaxor.extension.soundcloud;

import android.app.Activity;
import android.os.Bundle;

public class SoundCloudSettingsActivity extends Activity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        SoundCloudSettings.init(this);
        SoundCloudSettingsDialog.show(this, this::finish);
    }
}
