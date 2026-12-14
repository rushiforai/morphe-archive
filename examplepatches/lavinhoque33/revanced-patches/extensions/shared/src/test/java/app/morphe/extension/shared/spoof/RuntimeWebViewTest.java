/*
 * Copyright (C) 2026 lavin33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavin33, 2026-12-13.
 * Modified by lavin33, 2026-12-04.
 */
package app.morphe.extension.shared.spoof;

import static org.junit.Assert.assertEquals;

import android.content.ActivityNotFoundException;
import android.content.ContextWrapper;
import android.content.Intent;
import android.provider.Settings;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

import app.morphe.extension.shared.runtime.RuntimeProtocol;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 33)
public class RuntimeWebViewTest {
    @Test
    public void invisibleStoreCanStillLaunchAndMissingStoreUsesAppDetails() {
        var app = new ContextWrapper(RuntimeEnvironment.getApplication()) {
            Intent opened;
            boolean store = true;

            @Override public String getPackageName() { return RuntimeProtocol.YOUTUBE; }

            @Override public void startActivity(Intent intent) {
                if (!store && intent.getPackage() != null) throw new ActivityNotFoundException();
                opened = intent;
            }
        };
        WebViewCheck.openWebViewPage(app, "com.google.android.webview");
        assertEquals("com.android.vending", app.opened.getPackage());
        assertEquals("market://details?id=com.google.android.webview", app.opened.getDataString());

        app.store = false;
        WebViewCheck.openWebViewPage(app, "com.google.android.webview");
        assertEquals(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, app.opened.getAction());
        assertEquals("package:com.google.android.webview", app.opened.getDataString());
    }
}
