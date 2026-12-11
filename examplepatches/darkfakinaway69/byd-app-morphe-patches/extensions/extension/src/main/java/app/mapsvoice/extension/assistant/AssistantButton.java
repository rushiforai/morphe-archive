package app.mapsvoice.extension.assistant;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.util.Log;

import java.util.List;

/**
 * "Assistant button" patch. Maps' own assistant (Gemini) button opens the BYD Destroyer Assistant: see
 * {@link #assistantScreen}, {@link #geminiButton} and {@link #prepareOpen}.
 * <p>
 * Logcat tag: {@code MapsAssistantButton}.
 */
public final class AssistantButton {
    static final String TAG = "MapsAssistantButton";
    /** The BYD Destroyer Assistant. */
    static final String APP = "com.overlay.byd.destroyer.assistant";

    private AssistantButton() {
    }

    static boolean isInstalled(Context context) {
        try {
            ApplicationInfo info = context.getPackageManager().getApplicationInfo(APP, 0);
            return info.enabled;
        } catch (PackageManager.NameNotFoundException e) {
            return false;
        } catch (Throwable t) {
            return false;
        }
    }

    // Maps' own assistant (mic) button. Maps shows it only when it finds Google's car assistant
    // (com.google.android.carassistant), and opens that app's voice screen with it. The patch asks here first.

    /**
     * Injection point: the screen Maps' assistant button opens (Maps' own lookup, 26.10: gsv.o()). The BYD Destroyer
     * Assistant's assistant screen while that app is installed, so Maps shows its button and opens it; null otherwise,
     * and Maps looks for Google's assistant as before.
     */
    public static ComponentName assistantScreen(Context context) {
        try {
            if (context == null || !isInstalled(context)) return null;
            PackageManager pm = context.getPackageManager();
            List<ResolveInfo> found = pm.queryIntentActivities(new Intent(Intent.ACTION_ASSIST).setPackage(APP), 0);
            if (found != null && !found.isEmpty() && found.get(0).activityInfo != null) {
                return new ComponentName(APP, found.get(0).activityInfo.name);
            }
            Intent launch = pm.getLaunchIntentForPackage(APP);
            return launch == null ? null : launch.getComponent();
        } catch (Throwable error) {
            Log.w(TAG, "assistant screen lookup failed", error);
            return null;
        }
    }

    private static volatile Boolean geminiLogged;

    /**
     * Injection point: Maps' check for Gemini's car screen (26.10: gzi.e()), which gives its assistant button Gemini's
     * look (Maps' own Gemini logo and listening animation). True while the assistant app is installed; false and Maps
     * checks for Google's Gemini as before.
     */
    public static boolean geminiButton() {
        try {
            Context context = (Context) Class.forName("android.app.ActivityThread")
                    .getMethod("currentApplication").invoke(null);
            boolean yes = context != null && isInstalled(context);
            if (geminiLogged == null || geminiLogged != yes) {
                geminiLogged = yes;
                Log.i(TAG, yes ? "Maps' assistant button: Gemini look (" + APP + " installed)"
                        : "Maps' assistant button: Maps' own check (" + APP + " not installed)");
            }
            return yes;
        } catch (Throwable error) {
            return false;
        }
    }

    /**
     * Injection point: Maps is about to open the screen above from its assistant button (an intent with only that
     * screen set). It opens as the assistant: the action the car's assistant key sends.
     */
    public static void prepareOpen(Intent intent) {
        try {
            if (intent == null || intent.getComponent() == null) return;
            if (!APP.equals(intent.getComponent().getPackageName())) return;
            if (intent.getAction() == null) intent.setAction(Intent.ACTION_ASSIST);
            Log.i(TAG, "Maps' assistant button opens " + intent.getComponent().flattenToShortString());
        } catch (Throwable error) {
            Log.w(TAG, "could not prepare the assistant screen", error);
        }
    }
}
