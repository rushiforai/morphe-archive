package app.morphe.extension.syncforreddit.ui.feedback;

import android.content.Context;
import android.content.pm.PackageInfo;
import android.content.res.Configuration;
import android.os.Build;
import android.util.DisplayMetrics;

import java.util.Locale;

import app.morphe.extension.BuildConfig;
import app.morphe.extension.shared.Logger;

/**
 * What a report says about the build it came from.
 *
 * <p><b>Everything here is named one field at a time, and that is deliberate.</b> A report goes
 * into a public issue, so nothing may be gathered in bulk: no reading of the settings files, no
 * iterating of whatever happens to be stored. In particular this must never carry
 *
 * <ul>
 *   <li>the reader's account name, or any name at all;
 *   <li>anything out of {@code sync_up_client}, which holds the client id;
 *   <li>anything out of {@code sync_up_locks}, which holds a PIN's hash and its salt.
 * </ul>
 *
 * <p>If a field is ever added here, it goes in as a named value from a named source. Anything
 * that cannot be written down that way does not belong in a report.
 */
public final class Diagnostics {
    /** The package the patches are written against; anything else is a clone of it. */
    private static final String THE_FREE_BUILD = "com.laurencedawson.reddit_sync";

    private Diagnostics() {}

    /**
     * @return A handful of lines naming the build, for the report's own Build field. Short on
     *         purpose: it travels in a url, and a reader should be able to read it at a glance
     *         and see for themselves that it says nothing about them.
     */
    public static String of(Context context) {
        StringBuilder said = new StringBuilder();
        said.append("Sync Up ").append(BuildConfig.BUNDLE_VERSION).append('\n');

        String app = context.getPackageName();
        said.append("Sync ").append(versionOf(context)).append(" · ").append(app);
        if (!THE_FREE_BUILD.equals(app)) {
            said.append(" (clone)");
        }
        said.append('\n');

        said.append("Android ").append(Build.VERSION.RELEASE)
                .append(" (API ").append(Build.VERSION.SDK_INT).append(") · ")
                .append(Build.MANUFACTURER).append(' ').append(Build.MODEL).append('\n');

        try {
            DisplayMetrics screen = context.getResources().getDisplayMetrics();
            Configuration how = context.getResources().getConfiguration();
            said.append("Screen ").append(screen.widthPixels).append('x')
                    .append(screen.heightPixels)
                    .append(" · ").append(screen.densityDpi).append("dpi")
                    .append(" · sw").append(how.smallestScreenWidthDp).append("dp\n");
        } catch (Throwable ex) {
            Logger.printDebug(() -> "report: no screen to describe (" + ex + ")");
        }

        said.append("Locale ").append(Locale.getDefault().toString());
        return said.toString();
    }

    /** @return Sync's own version, as the app itself reports it. */
    private static String versionOf(Context context) {
        try {
            PackageInfo about = context.getPackageManager()
                    .getPackageInfo(context.getPackageName(), 0);
            return about.versionName == null ? "unknown" : about.versionName;
        } catch (Throwable ex) {
            return "unknown";
        }
    }
}
