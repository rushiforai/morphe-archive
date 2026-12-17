/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.aurora;

import android.app.Activity;
import android.view.Window;
import android.view.WindowManager;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import static org.junit.Assert.assertEquals;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 28)
public class AuroraWindowPrivacyTest {
    @Test public void retainsHostProtectionAndReleasesOnlyLastOwner() {
        int flag = WindowManager.LayoutParams.FLAG_SECURE;
        try (org.robolectric.android.controller.ActivityController<Activity> ctrl =
                     Robolectric.buildActivity(Activity.class).setup()) {
            Window w = ctrl.get().getWindow();
            w.addFlags(flag);
            AuroraWindowPrivacy.privacy(w, false);
            AuroraWindowPrivacy.lock(w, true);
            AuroraWindowPrivacy.lock(w, false);
            assertEquals(flag, w.getAttributes().flags & flag);
            w.clearFlags(flag);
            AuroraWindowPrivacy.privacy(w, true);
            AuroraWindowPrivacy.lock(w, true);
            AuroraWindowPrivacy.privacy(w, false);
            assertEquals(flag, w.getAttributes().flags & flag);
            AuroraWindowPrivacy.lock(w, false);
            assertEquals(0, w.getAttributes().flags & flag);
        }
    }
}
