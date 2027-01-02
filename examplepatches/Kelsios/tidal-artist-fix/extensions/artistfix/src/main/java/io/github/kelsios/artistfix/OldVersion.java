package io.github.kelsios.artistfix;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

import java.io.File;
import java.io.IOException;

/**
 * Before this had a repository of its own, it was part of a fork of MaterialTidal. What that version found
 * out and what the user chose there is copied once. The old files stay, so going back works as well.
 */
final class OldVersion {

    private static final String TAG = "TidalArtistFix";
    private static final String DIR = "materialtidal-artistfix";
    private static final String PREFS = "materialtidal_patch_settings";
    private static final String[][] SWITCHES = {
            {"artist_fix_enabled", Prefs.ENABLED},
            {"artist_fix_hints", Prefs.HINTS},
            {"artist_fix_dot", Prefs.DOT},
            {"artist_fix_ahead", Prefs.AHEAD},
            {"artist_fix_mobile", Prefs.MOBILE},
            {"artist_fix_search", Prefs.ONE_PROFILE},
    };

    private OldVersion() {
    }

    /** True when the old version is in this app as well. Both together would correct every page twice. */
    static boolean isInstalled() {
        try {
            Class<?> config = Class.forName("dev.materialtidal.extension.tidal.artistfix.ArtistFixConfig");
            return Boolean.TRUE.equals(config.getMethod("isPatchInstalled").invoke(null));
        } catch (ReflectiveOperationException | LinkageError none) {
            return false;
        }
    }

    /** @param dir where this version keeps its files; nothing happens when it exists already */
    static void takeOver(Context context, File dir) {
        File old = new File(context.getFilesDir(), DIR);
        if (dir.exists() || !old.isDirectory()) {
            return;
        }
        try {
            FileCopy.copyAll(old, dir);
            SharedPreferences switches = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
            for (String[] names : SWITCHES) {
                if (switches.contains(names[0])) {
                    Prefs.set(names[1], switches.getBoolean(names[0], true));
                }
            }
            Log.i(TAG, "Took over the results and choices of the version in the MaterialTidal fork");
        } catch (IOException | RuntimeException e) {
            Log.w(TAG, "Could not take over what the old version stored", e);
        }
    }
}
