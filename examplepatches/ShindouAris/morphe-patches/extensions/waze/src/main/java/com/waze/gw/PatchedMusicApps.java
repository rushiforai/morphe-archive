package com.waze.gw;

import android.content.Context;
import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.util.Log;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Adds installed YouTube Music variants that implement Waze's audio SDK. */
public final class PatchedMusicApps {
    private static final String TAG = "WazeGW-MusicApps";
    private static final String YOUTUBE_MUSIC = "com.google.android.apps.youtube.music";
    private static final String MORPHE = "app.morphe.android.apps.youtube.music";
    private static final String REVANCED = "app.revanced.android.apps.youtube.music";
    private static final String RECEIVER = YOUTUBE_MUSIC + ".mediabrowser.waze.MusicWazeBroadcastReceiver";
    // Public SDK action shared with music apps, independent of Waze's obfuscated partner class.
    private static final String ACTION_INIT = "com.waze.sdk.audio.ACTION_INIT";
    private static final int FEATURE_AUDIO = 0x200000;

    private PatchedMusicApps() { }

    /**
     * Waze builds its player list and SDK package scopes from these partners.
     * Each added entry gets only the audio capability.
     */
    public static List<?> addPartners(Context context, List<?> partners) {
        if (context == null || partners == null) return partners;
        try {
            PackageManager pm = context.getPackageManager();
            List<ResolveInfo> receivers = pm.queryBroadcastReceivers(new Intent(ACTION_INIT), 0);
            if (receivers.isEmpty()) return partners;

            Class<?> partner = Class.forName("com.waze.sdk.at");
            Constructor<?> create = partner.getConstructor(String.class, String.class, int.class, String.class);
            Field packageField = partner.getField("a");
            Set<String> existing = new HashSet<>();
            for (Object entry : partners) existing.add((String) packageField.get(entry));

            ArrayList<Object> result = new ArrayList<>(partners);
            for (ResolveInfo receiver : receivers) {
                ActivityInfo info = receiver.activityInfo;
                if (info == null || !info.exported || !RECEIVER.equals(info.name)
                        || !isPatchedMusic(info.packageName) || !existing.add(info.packageName)) continue;

                CharSequence label = info.applicationInfo == null ? null : pm.getApplicationLabel(info.applicationInfo);
                String title = label == null || label.length() == 0 ? "YouTube Music" : label.toString();
                result.add(create.newInstance(info.packageName, title, FEATURE_AUDIO, ""));
                Log.i(TAG, "Added audio partner " + info.packageName);
            }
            return result.size() == partners.size() ? partners : result;
        } catch (ReflectiveOperationException | RuntimeException error) {
            Log.w(TAG, "Could not add patched music apps", error);
            return partners;
        }
    }

    public static String iconPackage(Context context, String packageName) {
        return isPatchedMusic(packageName) ? YOUTUBE_MUSIC : packageName;
    }

    private static boolean isPatchedMusic(String packageName) {
        return MORPHE.equals(packageName) || REVANCED.equals(packageName);
    }
}
