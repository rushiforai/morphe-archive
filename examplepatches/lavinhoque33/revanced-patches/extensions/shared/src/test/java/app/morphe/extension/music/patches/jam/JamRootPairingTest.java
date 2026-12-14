/*
 * Copyright (C) 2026 lavin33
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavin33, 2026-12-04
 * Written by lavin33, 2026-12-13.
 */
package app.morphe.extension.music.patches.jam;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.robolectric.Shadows.shadowOf;

import android.app.Activity;
import android.content.SharedPreferences;
import android.content.pm.PackageInfo;
import android.os.Bundle;
import android.os.Parcel;
import android.os.ResultReceiver;
import java.lang.reflect.Field;

import app.morphe.extension.shared.runtime.RuntimeProtocol;
import app.morphe.extension.shared.utils.Utils;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import org.robolectric.shadow.api.Shadow;
import org.robolectric.util.ReflectionHelpers.ClassParameter;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 28)
public class JamRootPairingTest {
    public static class OriginalMusicActivity extends Activity {
        @Override
        public String getPackageName() {
            return RuntimeProtocol.MUSIC;
        }
    }

    @Before
    public void initializeSettings() throws ReflectiveOperationException {
        var app = RuntimeEnvironment.getApplication();
        PackageInfo info = new PackageInfo();
        info.packageName = app.getPackageName();
        info.applicationInfo = app.getApplicationInfo();
        info.versionName = "9.40.51";
        shadowOf(app.getPackageManager()).installPackage(info);
        Field context = Utils.class.getDeclaredField("context");
        context.setAccessible(true);
        context.set(null, app);
    }

    @Test
    public void pairingResultCrossesTheAppClassLoaderBoundary() {
        int[] result = {Activity.RESULT_CANCELED};
        ResultReceiver local = new ResultReceiver(null) {
            @Override protected void onReceiveResult(int code, Bundle data) {
                result[0] = code;
            }
        };

        Parcel parcel = Parcel.obtain();
        try {
            parcel.writeBundle(JamUI.pairingIntent("a".repeat(64), local).getExtras());
            parcel.setDataPosition(0);
            Bundle extras = parcel.readBundle(ResultReceiver.class.getClassLoader());
            ResultReceiver remote = extras.getParcelable("result");
            assertEquals(ResultReceiver.class, remote.getClass());
            // Robolectric's send shadow calls the proxy's empty onReceiveResult instead of using Binder.
            Shadow.directlyOn(remote, ResultReceiver.class, "send",
                    ClassParameter.from(int.class, Activity.RESULT_OK), ClassParameter.from(Bundle.class, null));
            assertEquals(Activity.RESULT_OK, result[0]);
        } finally {
            parcel.recycle();
        }
    }

    @Test
    public void renamedMusicStillPairsWithSelectedCompanion() {
        Activity music = Robolectric.buildActivity(Activity.class).setup().get();
        music.getSharedPreferences("jam", 0).edit().putString("companionPackage", "test.custom.jam")
                .putString("runtimeCap", "previous-root-approval").apply();

        JamUI.pair(music);

        var intent = shadowOf(music).getNextStartedActivityForResult().intent;
        assertEquals("test.custom.jam", intent.getComponent().getPackageName());
        assertEquals("app.morphe.jam.PAIR", intent.getAction());
        assertEquals(64, intent.getStringExtra("cap").length());
        assertEquals(intent.getStringExtra("cap"), JamUI.capability(music));
    }

    @Test
    public void missingRuntimeCannotPairDirectlyOrReuseLegacyApproval() {
        OriginalMusicActivity music = Robolectric.buildActivity(OriginalMusicActivity.class).setup().get();
        SharedPreferences prefs = music.getSharedPreferences("jam", 0);
        prefs.edit().putString("cap", "previous-nonroot-approval").putString("companionPackage", "test.custom.jam")
                .apply();

        JamUI.pair(music);

        assertNull(shadowOf(music).getNextStartedActivityForResult());
        assertEquals("", JamUI.capability(music));
        assertEquals("previous-nonroot-approval", prefs.getString("cap", null));
    }
}
