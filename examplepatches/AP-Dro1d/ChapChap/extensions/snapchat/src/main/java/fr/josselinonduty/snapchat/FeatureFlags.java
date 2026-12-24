package fr.josselinonduty.snapchat;

import android.content.Context;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.util.Log;

/** Manifest flags written by the patches, so the menu can tell which hooks exist in this build. */
public final class FeatureFlags {
    private static final String TAG = "SnapTweaksFlags";
    private static final String PREFIX = "fr.josselinonduty.snapchat.";

    public static volatile boolean loaded;
    public static volatile boolean menu;
    public static volatile boolean ads;
    public static volatile boolean privacy;
    public static volatile boolean traveler;
    public static volatile boolean vault;
    public static volatile boolean gms;
    public static volatile boolean ssl;
    public static volatile boolean messages;
    public static volatile boolean fakeScore;

    private FeatureFlags() {}

    public static synchronized void load(Context context) {
        if (loaded) return;
        loaded = true;
        try {
            ApplicationInfo info = context.getPackageManager()
                    .getApplicationInfo(context.getPackageName(), PackageManager.GET_META_DATA);
            Bundle meta = info.metaData;
            if (meta != null) {
                menu = meta.getBoolean(PREFIX + "menu", false);
                ads = meta.getBoolean(PREFIX + "ads", false);
                privacy = meta.getBoolean(PREFIX + "privacy", false);
                traveler = meta.getBoolean(PREFIX + "traveler", false);
                vault = meta.getBoolean(PREFIX + "vault", false);
                gms = meta.getBoolean(PREFIX + "gms", false);
                ssl = meta.getBoolean(PREFIX + "ssl", false);
                messages = meta.getBoolean(PREFIX + "messages", false);
                fakeScore = meta.getBoolean(PREFIX + "fake_score", false);
            }
        } catch (Throwable error) {
            Log.e(TAG, "Unable to read feature flags", error);
        }
        // The extension is only merged when the menu patch is present, so this is a safe fallback.
        if (!menu && !ads && !privacy && !traveler && !vault) {
            menu = true;
        }
    }
}
