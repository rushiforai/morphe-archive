package app.tvpatches.extension.youtubetv;

import android.app.Activity;
import android.app.PictureInPictureParams;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.provider.Settings;
import android.util.Log;
import android.util.Rational;
import android.view.KeyEvent;
import android.widget.Toast;

import java.lang.ref.WeakReference;

/**
 * Picture-in-Picture (PiP) helper for BirdyTV.
 * Triggered from CobaltActivity.onUserLeaveHint() when video playback is active,
 * or explicitly via "@enterpip" from JS.
 */
@SuppressWarnings("unused")
public final class PipHelper {
    private static volatile boolean pipEnabled = true;
    private static volatile boolean videoPlaying = false;
    private static WeakReference<Activity> activityRef = new WeakReference<>(null);

    private PipHelper() {
    }

    public static void setActivity(Activity activity) {
        activityRef = new WeakReference<>(activity);
    }

    public static void setPipEnabled(boolean enabled) {
        pipEnabled = enabled;
    }

    public static void setVideoPlaying(boolean playing) {
        videoPlaying = playing;
    }

    public static void onUserLeaveHint(Activity activity) {
        // PiP is triggered explicitly via the player PiP button (@enterpip).
    }

    public static void enterPipNow() {
        Activity activity = activityRef.get();
        if (activity != null) enterPip(activity);
    }

    public static void sendSearchKey() {
        final Activity activity = activityRef.get();
        if (activity == null) return;
        activity.runOnUiThread(() -> {
            try {
                activity.dispatchKeyEvent(new KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_SEARCH));
                activity.dispatchKeyEvent(new KeyEvent(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_SEARCH));
                Log.i(TvScripts.TAG, "qnav: dispatched KEYCODE_SEARCH");
            } catch (Throwable t) {
                Log.w(TvScripts.TAG, "qnav: KEYCODE_SEARCH failed", t);
            }
        });
    }

    public static void openHome() {
        final Activity activity = activityRef.get();
        if (activity == null) return;
        activity.runOnUiThread(() -> {
            try {
                Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse("https://www.youtube.com/tv#/"));
                intent.setPackage(activity.getPackageName());
                intent.addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP | Intent.FLAG_ACTIVITY_CLEAR_TOP);
                activity.startActivity(intent);
                Log.i(TvScripts.TAG, "qnav: launched Home deep link");
            } catch (Throwable t) {
                Log.w(TvScripts.TAG, "qnav: openHome failed", t);
            }
        });
    }

    public static void sendDpadDown() {
        final Activity activity = activityRef.get();
        if (activity == null) return;
        activity.runOnUiThread(() -> {
            try {
                activity.dispatchKeyEvent(new KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_DPAD_DOWN));
                activity.dispatchKeyEvent(new KeyEvent(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_DPAD_DOWN));
                Log.i(TvScripts.TAG, "shorts: dispatched KEYCODE_DPAD_DOWN");
            } catch (Throwable t) {
                Log.w(TvScripts.TAG, "shorts: KEYCODE_DPAD_DOWN failed", t);
            }
        });
    }

    public static void openAppLinksSettings(final boolean stockYouTube) {
        final Activity activity = activityRef.get();
        if (activity == null) return;
        activity.runOnUiThread(() -> {
            PackageManager pm = activity.getPackageManager();
            String targetPkg = stockYouTube ? "com.google.android.youtube.tv" : activity.getPackageName();
            if (stockYouTube) {
                try {
                    pm.getPackageInfo(targetPkg, 0);
                } catch (Throwable notInstalled) {
                    try {
                        Toast.makeText(activity, "Stock YouTube TV is not installed", Toast.LENGTH_SHORT).show();
                    } catch (Throwable ignored) {}
                    return;
                }
            }
            Uri pkgUri = Uri.parse("package:" + targetPkg);
            boolean opened = false;

            // Android 12+ devices that include the Open-by-default UI
            if (Build.VERSION.SDK_INT >= 31) {
                try {
                    Intent intent = new Intent("android.settings.APP_OPEN_BY_DEFAULT_SETTINGS", pkgUri);
                    if (intent.resolveActivity(pm) != null) {
                        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                        activity.startActivity(intent);
                        opened = true;
                        Log.i(TvScripts.TAG, "links: opened APP_OPEN_BY_DEFAULT_SETTINGS for " + targetPkg);
                        String hint = stockYouTube
                                ? "Turn OFF 'Open supported links' for YouTube"
                                : "Enable 'Open supported links' and select all YouTube links";
                        Toast.makeText(activity, hint, Toast.LENGTH_LONG).show();
                    }
                } catch (Throwable t) {
                    Log.w(TvScripts.TAG, "links: APP_OPEN_BY_DEFAULT_SETTINGS unavailable, falling back", t);
                }
            }

            if (!opened && stockYouTube) {
                // Android TV: open Stock YouTube App Info so user can Disable it (or Clear defaults)
                try {
                    Intent details = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, pkgUri);
                    details.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                    activity.startActivity(details);
                    opened = true;
                    Log.i(TvScripts.TAG, "links: opened stock YouTube App Info");
                    Toast.makeText(activity, "Tap 'Disable' on YouTube, then run Step 2 in BirdyTV", Toast.LENGTH_LONG).show();
                } catch (Throwable t) {
                    Log.w(TvScripts.TAG, "links: stock YouTube App Info failed", t);
                }
            }

            if (!opened && !stockYouTube) {
                // Android TV: fire an unpackaged YouTube VIEW intent so Android pops up "Open with -> BirdyTV -> Always"
                try {
                    Intent testLink = new Intent(Intent.ACTION_VIEW, Uri.parse("https://www.youtube.com/tv"));
                    testLink.addCategory(Intent.CATEGORY_BROWSABLE);
                    testLink.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                    activity.startActivity(testLink);
                    opened = true;
                    Log.i(TvScripts.TAG, "links: launched unpackaged YouTube VIEW intent for default picker");
                    Toast.makeText(activity, "Choose BirdyTV -> Always to open all YouTube links here", Toast.LENGTH_LONG).show();
                } catch (Throwable t) {
                    Log.w(TvScripts.TAG, "links: unpackaged VIEW intent failed, opening App Info", t);
                    try {
                        Intent details = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, pkgUri);
                        details.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                        activity.startActivity(details);
                    } catch (Throwable ignored) {}
                }
            }
        });
    }

    private static void enterPip(Activity activity) {
        if (activity == null || Build.VERSION.SDK_INT < 26) return;
        try {
            if (activity.isFinishing() || activity.isDestroyed()) return;
            if (activity.isInPictureInPictureMode()) return;
            PackageManager pm = activity.getPackageManager();
            if (pm != null && !pm.hasSystemFeature(PackageManager.FEATURE_PICTURE_IN_PICTURE)) return;
            PictureInPictureParams params = new PictureInPictureParams.Builder()
                    .setAspectRatio(new Rational(16, 9))
                    .build();
            activity.enterPictureInPictureMode(params);
            Log.i(TvScripts.TAG, "pip: entered picture-in-picture mode");
        } catch (Throwable t) {
            Log.w(TvScripts.TAG, "pip: failed to enter PiP: " + t);
        }
    }
}
