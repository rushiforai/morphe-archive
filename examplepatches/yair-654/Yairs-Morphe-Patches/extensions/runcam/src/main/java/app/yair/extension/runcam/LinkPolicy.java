package app.yair.extension.runcam;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.res.Configuration;
import android.net.Uri;
import android.widget.Toast;

import java.lang.ref.WeakReference;
import java.util.Locale;

/**
 * Decides what happens when the app asks to open a link (Facebook, Instagram, YouTube, Play Store, e-mail).
 *
 * These links open in another app, after the user confirms. Any other link is blocked.
 * The "Like us on Facebook" item in Profile, renamed to "Privacy patches", opens the screen that lists the changes.
 */
@SuppressWarnings("unused")
public final class LinkPolicy {
    /**
     * The two addresses the Profile item tries, in this order. The patch writes them into the app's
     * Dart code in place of its Facebook links (see BlockOnlineContentPatch.kt).
     */
    private static final String PATCHES_ITEM_APP_LINK = "patches://info/0";
    private static final String PATCHES_ITEM_WEB_LINK = "http://127.0.0.1:1/patches-info";

    /** Website -> its name in the confirmation. */
    private static final String[][] SITES = {
            {"facebook.com", "Facebook"},
            {"instagram.com", "Instagram"},
            {"youtube.com", "YouTube"},
            {"play.google.com", "the Play Store"},
    };

    /** The app's screen, which the confirmation is shown on. */
    private static WeakReference<Activity> screen = new WeakReference<>(null);

    private LinkPolicy() {
    }

    /** Called at the start of MainActivity.onCreate(). */
    public static void attach(Activity activity) {
        screen = new WeakReference<>(activity);
    }

    /** The app's screen, or null when it isn't open. */
    static Activity screen() {
        return screen.get();
    }

    private static boolean isPatchesItem(String url) {
        return PATCHES_ITEM_APP_LINK.equals(url) || PATCHES_ITEM_WEB_LINK.equals(url);
    }

    /** Name of the app a link opens, or null for a link that is blocked. */
    static String destination(String url) {
        if (url == null) return null;
        String link = url.toLowerCase(Locale.ROOT);
        if (link.startsWith("mailto:")) return "your email app";
        if (!link.startsWith("https://")) return null;
        String host = link.substring("https://".length()).split("[/?#]", 2)[0];
        for (String[] site : SITES) {
            if (host.equals(site[0]) || host.equals("www." + site[0])) return site[1];
        }
        return null;
    }

    public static Boolean canLaunch(Context context, String url) {
        return isPatchesItem(url) || destination(url) != null;
    }

    public static Boolean launch(Context context, String url) {
        try {
            if (isPatchesItem(url)) {
                Intent intent = new Intent(context, PatchInfoActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                context.startActivity(intent);
                return Boolean.TRUE;
            }
            final String destination = destination(url);
            final Activity activity = screen.get();
            if (destination == null || activity == null || activity.isFinishing()) return Boolean.FALSE;
            final String link = url;
            activity.runOnUiThread(new Runnable() {
                @Override
                public void run() {
                    confirm(activity, destination, link);
                }
            });
            return Boolean.TRUE;
        } catch (Throwable ignored) {
            return Boolean.FALSE;
        }
    }

    private static void confirm(final Activity activity, final String destination, final String link) {
        if (activity.isFinishing() || activity.isDestroyed()) return;
        boolean dark = (activity.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK)
                == Configuration.UI_MODE_NIGHT_YES;
        new AlertDialog.Builder(activity, dark
                ? android.R.style.Theme_DeviceDefault_Dialog_Alert
                : android.R.style.Theme_DeviceDefault_Light_Dialog_Alert)
                .setTitle("Open " + destination + "?")
                .setMessage("This leaves RunCam and opens in another app.")
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Open", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        try {
                            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(link));
                            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                            activity.startActivity(intent);
                        } catch (Throwable ignored) {
                            Toast.makeText(activity, "No app on this phone can open this link", Toast.LENGTH_LONG).show();
                        }
                    }
                })
                .show();
    }
}
