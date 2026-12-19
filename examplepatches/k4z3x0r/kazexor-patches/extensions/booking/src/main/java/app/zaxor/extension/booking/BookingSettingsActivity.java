/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
// extensions/booking/src/main/java/app/zaxor/extension/booking/BookingSettingsActivity.java

package app.zaxor.extension.booking;

import android.app.Activity;
import android.os.Bundle;

public class BookingSettingsActivity extends Activity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        BookingSettings.init(this);
        BookingSettingsDialog.show(this, this::finish);
    }
}
