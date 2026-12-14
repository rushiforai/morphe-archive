/*
 * Copyright (C) 2026 lavin33
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavin33, 2026-12-04.
 * Written by lavin33, 2026-12-13.
 */

package app.morphe.extension.shared.settings.preference;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.robolectric.Shadows.shadowOf;

import android.content.Context;
import android.content.ContextWrapper;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageInfo;
import android.content.pm.Signature;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

import app.morphe.extension.shared.runtime.RuntimeProtocol;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 26)
public class RuntimeStatusDialogTest {
    @Test
    public void distinguishesInstallUpdateAndReconnectGuidance() {
        assertEquals("rvx_runtime_install_guidance", RuntimeStatusDialog.guidanceKey("missing", false));
        assertEquals("rvx_runtime_update_guidance", RuntimeStatusDialog.guidanceKey("incompatible", false));
        assertEquals("rvx_runtime_reconnect_guidance", RuntimeStatusDialog.guidanceKey("disconnected", false));
        assertNull(RuntimeStatusDialog.guidanceKey("connecting", false));
    }

    @Test
    public void connectedWithoutCapabilityStillShowsActionableGuidance() {
        assertEquals("rvx_runtime_capability_guidance", RuntimeStatusDialog.guidanceKey("connected", false));
        assertNull(RuntimeStatusDialog.guidanceKey("connected", true));
    }

    @Test
    @SuppressWarnings("deprecation")
    public void automationRejectsAnImpostorEvenWithAStaleConnectedSnapshot() {
        Context application = RuntimeEnvironment.getApplication();
        PackageInfo impostor = new PackageInfo();
        impostor.packageName = RuntimeProtocol.PACKAGE;
        impostor.applicationInfo = new ApplicationInfo();
        impostor.applicationInfo.packageName = impostor.packageName;
        impostor.signatures = new Signature[] { new Signature(new byte[] { 1, 2, 3 }) };
        shadowOf(application.getPackageManager()).installPackage(impostor);

        Context youtube = new ContextWrapper(application) {
            @Override
            public String getPackageName() {
                return RuntimeProtocol.YOUTUBE;
            }
        };
        assertFalse(RuntimeStatusDialog.isAutomationAllowed(youtube, "connected"));
    }
}
