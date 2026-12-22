/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.aurora;

import android.app.Activity;
import android.app.AlertDialog;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowAlertDialog;
import static org.junit.Assert.*;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 28)
public class AuroraLicenseNoticesTest {
    @Test public void showsOfflineNoticesInBothLanguages() {
        try (var controller = Robolectric.buildActivity(Activity.class).setup()) {
            Activity activity = controller.get();
            for (boolean vi : new boolean[]{false, true}) {
                LinearLayout parent = new LinearLayout(activity);
                AuroraLicenseNotices.addTo(activity, parent, vi);
                Button button = (Button) parent.getChildAt(0);
                assertEquals(vi ? "Giấy phép và ghi công" : "Licenses and credits", button.getText().toString());
                assertTrue(button.performClick());
                AlertDialog dialog = ShadowAlertDialog.getLatestAlertDialog();
                assertTrue(dialog.isShowing());
                TextView message = dialog.findViewById(android.R.id.message);
                String body = message.getText().toString();
                assertTrue(body.contains(vi ? "Không bảo hành" : "No warranty"));
                assertTrue(body.contains("Morphe NOTICE"));
                assertTrue(body.contains("Permission is hereby granted"));
                assertTrue(body.contains("https://www.gnu.org/licenses/gpl-3.0.html"));
                dialog.dismiss();
                assertFalse(dialog.isShowing());
            }
        }
    }
}
