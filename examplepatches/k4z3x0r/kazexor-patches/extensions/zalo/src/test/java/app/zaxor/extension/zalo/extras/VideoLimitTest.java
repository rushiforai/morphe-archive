/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.zalo.extras;

import android.net.ConnectivityManager;
import android.net.NetworkCapabilities;
import android.os.PowerManager;
import org.robolectric.Shadows;
import org.robolectric.shadows.ShadowNetworkCapabilities;
import android.content.Context;
import android.content.SharedPreferences;
import app.zaxor.extension.zalo.settings.ZaxorPrefs;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import static org.junit.Assert.assertEquals;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = {32, 35}, manifest = Config.NONE)
public class VideoLimitTest {
    @Test public void thermalLimitReleasesAfterCooling() {
        Context context = RuntimeEnvironment.getApplication();
        PowerManager power = context.getSystemService(PowerManager.class);
        Shadows.shadowOf(power).setCurrentThermalStatus(PowerManager.THERMAL_STATUS_MODERATE);
        SharedPreferences prefs = ZaxorPrefs.of(context);
        prefs.edit().clear().commit();
        assertEquals(3_000_000, ZaxorExtras.outgoingBitrate(context, 3_000_000));
        prefs.edit().putBoolean(ZaxorPrefs.VIDEO_LIMIT_HOT, true).apply();
        assertEquals(2_000_000, ZaxorExtras.outgoingBitrate(context, 3_000_000));
        Shadows.shadowOf(power).setCurrentThermalStatus(PowerManager.THERMAL_STATUS_LIGHT);
        assertEquals(3_000_000, ZaxorExtras.outgoingBitrate(context, 3_000_000));
    }

    @Test public void onlyValidatedMeteredNetworksTriggerLimit() {
        Context context = RuntimeEnvironment.getApplication();
        ConnectivityManager cm = context.getSystemService(ConnectivityManager.class);
        NetworkCapabilities caps = ShadowNetworkCapabilities.newInstance();
        Shadows.shadowOf(cm).setNetworkCapabilities(cm.getActiveNetwork(), caps);
        ZaxorPrefs.of(context).edit().clear().putBoolean(ZaxorPrefs.VIDEO_LIMIT_METERED, true).commit();
        assertEquals(3_000_000, ZaxorExtras.outgoingBitrate(context, 3_000_000));
        Shadows.shadowOf(caps).addCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED);
        assertEquals(2_000_000, ZaxorExtras.outgoingBitrate(context, 3_000_000));
        Shadows.shadowOf(caps).addCapability(NetworkCapabilities.NET_CAPABILITY_NOT_METERED);
        assertEquals(3_000_000, ZaxorExtras.outgoingBitrate(context, 3_000_000));
    }

    @Test public void liveLimitPreservesLowerRatesAndRespectsPause() {
        Context context = RuntimeEnvironment.getApplication();
        SharedPreferences prefs = ZaxorPrefs.of(context);
        prefs.edit().clear().commit();
        assertEquals(3_000_000, ZaxorExtras.outgoingBitrate(context, 3_000_000));
        prefs.edit().putInt(ZaxorPrefs.VIDEO_LIMIT_MBPS, 2).apply();
        assertEquals(2_000_000, ZaxorExtras.outgoingBitrate(context, 3_000_000));
        assertEquals(600_000, ZaxorExtras.outgoingBitrate(context, 600_000));
        prefs.edit().putBoolean(ZaxorPrefs.FORCE_HIGH_VIDEO_QUALITY, true).apply();
        assertEquals(2_000_000, ZaxorExtras.outgoingBitrate(context, 3_000_000));
        prefs.edit().putInt(ZaxorPrefs.VIDEO_LIMIT_MBPS, 12).apply();
        assertEquals(8_000_000, ZaxorExtras.outgoingBitrate(context, 3_000_000));
        prefs.edit().putBoolean(ZaxorPrefs.VIDEO_SKIP_REENCODE, true).apply();
        assertEquals(12_000_000, ZaxorExtras.outgoingBitrate(context, 3_000_000));
        assertEquals(-1, ZaxorExtras.outgoingBitrate(context, -1));
        prefs.edit().putBoolean(ZaxorPrefs.MASTER_PAUSE, true).apply();
        assertEquals(3_000_000, ZaxorExtras.outgoingBitrate(context, 3_000_000));
        prefs.edit().putBoolean(ZaxorPrefs.MASTER_PAUSE, false).putInt(ZaxorPrefs.VIDEO_LIMIT_MBPS, 0).apply();
        assertEquals(25_000_000, ZaxorExtras.outgoingBitrate(context, 3_000_000));
        prefs.edit().putString(ZaxorPrefs.VIDEO_LIMIT_MBPS, "broken").apply();
        assertEquals(25_000_000, ZaxorExtras.outgoingBitrate(context, 3_000_000));
        prefs.edit().clear().commit();
    }
}
