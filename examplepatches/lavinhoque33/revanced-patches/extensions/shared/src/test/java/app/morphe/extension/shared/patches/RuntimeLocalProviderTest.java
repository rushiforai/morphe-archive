/*
 * Copyright (C) 2026 lavin33
 * Licensed under the GNU General Public License v3.0.
 * Written by lavin33, 2026-12-13.
 * Modified by lavin33, 2026-12-04.
 */
package app.morphe.extension.shared.patches;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.robolectric.Shadows.shadowOf;

import android.content.ContextWrapper;
import android.content.pm.PackageInfo;
import android.net.Uri;
import android.os.Bundle;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

import java.lang.reflect.Field;

import app.morphe.extension.shared.runtime.RuntimeClient;
import app.morphe.extension.shared.runtime.RuntimeProtocol;
import app.morphe.extension.shared.settings.SharedYouTubeSettings;
import app.morphe.extension.shared.utils.Utils;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 28)
public class RuntimeLocalProviderTest {
    @Test
    public void optionalServiceRoutesOnlyWhileApprovedAndConnected() throws Exception {
        var app = RuntimeEnvironment.getApplication();
        var music = new ContextWrapper(app) {
            @Override public String getPackageName() { return RuntimeProtocol.MUSIC; }
        };
        PackageInfo info = new PackageInfo();
        info.packageName = music.getPackageName();
        info.applicationInfo = app.getApplicationInfo();
        info.versionName = "9.40.51";
        shadowOf(app.getPackageManager()).installPackage(info);
        Field context = Utils.class.getDeclaredField("context");
        context.setAccessible(true);
        Object previous = context.get(null);
        Field snapshot = RuntimeClient.class.getDeclaredField("snapshot");
        snapshot.setAccessible(true);
        var original = RuntimeClient.status();
        context.set(null, music);
        String action = "com.google.android.gms.potokens.service.START";
        Uri stock = Uri.parse("content://com.google.android.gms.chimera");
        var ctor = RuntimeClient.Status.class.getDeclaredConstructor(String.class, String.class, int.class);
        ctor.setAccessible(true);
        var setting = SharedYouTubeSettings.POTOKEN_PROVIDER;
        boolean old = setting.get();
        try {
            setting.save(true);
            snapshot.set(null, ctor.newInstance("1.0.0", "connected", RuntimeProtocol.JAM));
            assertSame(stock, PoTokenProviderPatch.overrideAuthorities(action, stock));
            assertEquals(action, PoTokenProviderPatch.overrideServiceAction(action));
            assertNull(PoTokenProviderPatch.runtimeBroker());

            snapshot.set(null, ctor.newInstance("1.1.0", "connected", RuntimeProtocol.LOCAL_PROVIDER));
            Bundle extras = new Bundle();
            extras.putString("serviceActionBundleKey", PoTokenProviderPatch.overrideServiceAction(action));
            assertEquals(RuntimeProtocol.PROVIDER_AUTHORITY,
                    PoTokenProviderPatch.overrideAuthorities(stock, extras).getAuthority());
            assertSame(PoTokenService.BROKER, PoTokenProviderPatch.runtimeBroker());
            assertSame(stock, PoTokenProviderPatch.overrideAuthorities("unrelated.action", stock));
            setting.save(false);
            assertSame(stock, PoTokenProviderPatch.overrideAuthorities(action, stock));
            assertNull(PoTokenProviderPatch.runtimeBroker());
        } finally {
            snapshot.set(null, original);
            setting.save(old);
            context.set(null, previous);
        }
    }
}
