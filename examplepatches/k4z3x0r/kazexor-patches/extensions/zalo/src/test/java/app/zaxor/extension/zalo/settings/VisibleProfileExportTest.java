/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.zalo.settings;

import android.app.Activity;
import android.view.WindowManager;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import static org.junit.Assert.*;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 35, manifest = Config.NONE)
public class VisibleProfileExportTest {
    @Test public void confirmationRejectsRemovedAndReplacedCover() {
        Activity activity = Robolectric.buildActivity(Activity.class).setup().get();
        RelativeLayout host = new RelativeLayout(activity);
        ImageView original = new ImageView(activity);
        assertFalse(DeviceTools.sameTarget(host, false, original));
        host.addView(original);
        assertTrue(DeviceTools.sameTarget(host, false, original));
        host.removeView(original);
        ImageView replacement = new ImageView(activity);
        host.addView(replacement);
        assertFalse(DeviceTools.sameTarget(host, false, original));
        assertTrue(DeviceTools.sameTarget(host, false, replacement));
    }

    @Test public void rejectsSecureAndDetachedViews() {
        Activity activity = Robolectric.buildActivity(Activity.class).setup().get();
        ImageView image = new ImageView(activity);
        assertFalse(DeviceTools.inAllowedWindow(image, activity));
        activity.setContentView(image);
        assertFalse(DeviceTools.allowedWindow(WindowManager.LayoutParams.FLAG_SECURE));
        activity.getWindow().addFlags(WindowManager.LayoutParams.FLAG_SECURE);
        assertFalse(DeviceTools.inAllowedWindow(image, activity));
    }
}
