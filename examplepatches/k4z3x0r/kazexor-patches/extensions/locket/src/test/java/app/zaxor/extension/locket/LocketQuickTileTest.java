/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.locket;

import android.app.PendingIntent;
import android.content.Intent;
import android.os.Build;
import android.service.quicksettings.TileService;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.Implementation;
import org.robolectric.annotation.Implements;

import static org.junit.Assert.*;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = {33, 34, 35}, shadows = LocketQuickTileTest.TileCalls.class)
public class LocketQuickTileTest {
    @Implements(TileService.class)
    public static class TileCalls extends org.robolectric.shadows.ShadowService {
        static Intent legacy;
        static PendingIntent pending;

        @Implementation protected void startActivityAndCollapse(Intent intent) {
            legacy = intent;
        }

        @Implementation(minSdk = 34) protected void startActivityAndCollapse(PendingIntent intent) {
            pending = intent;
        }
    }

    @Test public void tileOpensExplicitLocketSettingsUsingSupportedOverload() {
        TileCalls.legacy = null;
        TileCalls.pending = null;
        var service = Robolectric.buildService(LocketQuickTileService.class).create();
        try {
            service.get().onClick();
            Intent target;
            if (Build.VERSION.SDK_INT >= 34) {
                assertNull(TileCalls.legacy);
                assertNotNull(TileCalls.pending);
                assertTrue(TileCalls.pending.isImmutable());
                target = Shadows.shadowOf(TileCalls.pending).getSavedIntent();
            } else {
                assertNull(TileCalls.pending);
                target = TileCalls.legacy;
            }
            assertNotNull(target);
            assertEquals(LocketSettingsActivity.class.getName(), target.getComponent().getClassName());
            assertEquals(service.get().getPackageName(), target.getComponent().getPackageName());
            assertTrue((target.getFlags() & Intent.FLAG_ACTIVITY_NEW_TASK) != 0);
        } finally {
            service.destroy();
        }
    }
}
