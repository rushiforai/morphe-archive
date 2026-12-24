package io.github.wertos97.extension.hudview;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.util.Log;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;

/**
 * HUD texture maintenance:
 * - hides Waze's approaching-alert ripple textures while HUD is active,
 * - restores the original icon files from the installed APK (one-time migration,
 *   so any transformed icons written by older builds are cleaned up).
 */
final class HudIcons {
    private static final String TAG = "HudView";
    private static final String ASSET_DIR = "res/skins/default/";
    private static final String PREFS = "hudview_runtime";
    private static final String KEY_ICONS_CLEAN = "icons_original_migration_v1";
    private static final String[] ALERT_ANIMATION_FILES = {
            "alert_animation_circle.png",
            "alert_animation_circle@2x.png",
            "alert_animation_circle@3x.png",
            "alert_animation_stroke.png",
            "alert_animation_stroke@2x.png",
            "alert_animation_stroke@3x.png"
    };

    private HudIcons() {
    }

    /** Replaces Waze's approaching-alert ripple textures with a transparent 1x1 PNG. */
    static void hideAlertAnimations(Context context) {
        try {
            if (context == null) return;
            Context app = context.getApplicationContext();
            File dir = skinsDir(app);
            if (dir == null || !dir.isDirectory()) return;
            int blanked = blankAlertAnimations(dir);
            if (blanked > 0) Log.i(TAG, "HUD alert animations hidden: " + blanked);
        } catch (Throwable t) {
            Log.e(TAG, "HudIcons.hideAlertAnimations failed", t);
        }
    }

    /** Restores the original ripple textures from Waze's own APK assets. */
    static void restoreAlertAnimations(Context context) {
        try {
            if (context == null) return;
            Context app = context.getApplicationContext();
            File dir = skinsDir(app);
            if (dir == null || !dir.isDirectory()) return;
            int restored = restoreAlertAnimations(app, dir);
            if (restored > 0) Log.i(TAG, "HUD alert animations restored: " + restored);
        } catch (Throwable t) {
            Log.e(TAG, "HudIcons.restoreAlertAnimations failed", t);
        }
    }

    /**
     * One-time cleanup for users updating from builds that wrote transformed icon PNGs
     * into Waze's local skin directory. Runs off the UI thread.
     */
    static void ensureOriginals(Context context) {
        try {
            if (context == null) return;
            final Context app = context.getApplicationContext();
            final SharedPreferences prefs = app.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
            if (prefs.getBoolean(KEY_ICONS_CLEAN, false)) return;
            Thread thread = new Thread(new Runnable() {
                @Override
                public void run() {
                    try {
                        File dir = skinsDir(app);
                        if (dir == null || !dir.isDirectory()) return;
                        int restored = restoreIconOriginals(app, dir);
                        restoreAlertAnimations(app, dir);
                        prefs.edit().putBoolean(KEY_ICONS_CLEAN, true).apply();
                        if (restored > 0) Log.i(TAG, "HUD icon originals restored: " + restored);
                    } catch (Throwable t) {
                        Log.w(TAG, "HUD icon originals restore failed", t);
                    }
                }
            }, "HudIconsMigration");
            thread.setDaemon(true);
            thread.start();
        } catch (Throwable t) {
            Log.w(TAG, "HudIcons.ensureOriginals failed", t);
        }
    }

    private static int restoreIconOriginals(Context app, File dir) {
        int restored = 0;
        try {
            String[] assets = app.getAssets().list("res/skins/default");
            if (assets == null) return 0;
            for (String name : assets) {
                if (name == null || !name.endsWith(".png") || !matchesIconPrefix(name)) continue;
                File target = new File(dir, name);
                try (InputStream in = app.getAssets().open(ASSET_DIR + name);
                     FileOutputStream out = new FileOutputStream(target)) {
                    byte[] buf = new byte[8192];
                    int n;
                    while ((n = in.read(buf)) > 0) out.write(buf, 0, n);
                    restored++;
                } catch (Throwable t) {
                    Log.w(TAG, "HUD icon restore failed: " + name, t);
                }
            }
        } catch (Throwable t) {
            Log.w(TAG, "HUD icon restore failed", t);
        }
        return restored;
    }

    private static boolean matchesIconPrefix(String name) {
        if (name.startsWith("permanent_hazard_") || name.startsWith("rm_") || name.startsWith("tinypin_")) {
            return true;
        }
        if (name.startsWith("bigpin_")) {
            return !(name.startsWith("bigpin_speed_limit_")
                    || name.startsWith("bigpin_comment_token")
                    || name.startsWith("bigpin_photo_token")
                    || name.startsWith("bigpin_parking"));
        }
        if (name.startsWith("smallpin_")) {
            return !(name.startsWith("smallpin_destination")
                    || name.startsWith("smallpin_stoppoint")
                    || name.startsWith("smallpin_shadow")
                    || name.startsWith("smallpin_parking"));
        }
        return false;
    }

    private static int blankAlertAnimations(File dir) {
        int written = 0;
        Bitmap blank = null;
        try {
            blank = Bitmap.createBitmap(1, 1, Bitmap.Config.ARGB_8888);
            ByteArrayOutputStream png = new ByteArrayOutputStream();
            if (!blank.compress(Bitmap.CompressFormat.PNG, 100, png)) return 0;
            byte[] bytes = png.toByteArray();
            for (String name : ALERT_ANIMATION_FILES) {
                File target = new File(dir, name);
                try (FileOutputStream fos = new FileOutputStream(target)) {
                    fos.write(bytes);
                    written++;
                } catch (Throwable t) {
                    Log.w(TAG, "HUD alert animation blank failed: " + name, t);
                }
            }
        } catch (Throwable t) {
            Log.w(TAG, "HUD alert animation blank failed", t);
        } finally {
            if (blank != null) blank.recycle();
        }
        return written;
    }

    private static int restoreAlertAnimations(Context app, File dir) {
        int restored = 0;
        for (String name : ALERT_ANIMATION_FILES) {
            File target = new File(dir, name);
            try (InputStream in = app.getAssets().open(ASSET_DIR + name);
                 FileOutputStream out = new FileOutputStream(target)) {
                byte[] buf = new byte[4096];
                int n;
                while ((n = in.read(buf)) > 0) out.write(buf, 0, n);
                restored++;
            } catch (Throwable t) {
                try {
                    //noinspection ResultOfMethodCallIgnored
                    target.delete();
                } catch (Throwable ignored) {
                }
            }
        }
        return restored;
    }

    private static File skinsDir(Context context) {
        try {
            File files = context.getFilesDir();
            if (files == null) return null;
            File dataDir = files.getParentFile();
            if (dataDir == null) return null;
            return new File(new File(dataDir, "waze"), "skins/default");
        } catch (Throwable t) {
            return null;
        }
    }
}
