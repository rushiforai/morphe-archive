package fr.josselinonduty.snapchat.tools;

import fr.josselinonduty.snapchat.Loc;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.pm.ActivityInfo;
import android.widget.Toast;

import java.util.Map;
import java.util.WeakHashMap;

import fr.josselinonduty.snapchat.Prefs;

/**
 * BC64 landscape/wide chat layout: opt-in sensor rotation for Snapchat activities with the
 * previous requested orientation remembered per activity and restored when the option is turned
 * off. Draft text survives recreation through BC16 persistent drafts; no manifest or send changes.
 */
public final class WideChat {
    private WideChat() {}

    private static final Map<Activity, Integer> savedOrientation = new WeakHashMap<>();

    public static boolean shouldAllowWide(boolean prefEnabled) {
        return prefEnabled;
    }

    public static int orientationFor(boolean prefEnabled) {
        return prefEnabled ? ActivityInfo.SCREEN_ORIENTATION_FULL_SENSOR : ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED;
    }

    public static String modeLabel(boolean prefEnabled) {
        return prefEnabled ? "Wide / sensor rotation enabled" : "Portrait default";
    }

    public static void attach(Activity activity) {
        if (activity == null) return;
        if (activity.getClass().getName().startsWith("fr.josselinonduty.snapchat.")) return;
        try {
            boolean on = Prefs.getBool(Prefs.BC_WIDE_CHAT, false);
            if (on) {
                if (!savedOrientation.containsKey(activity)) savedOrientation.put(activity, activity.getRequestedOrientation());
                activity.setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_FULL_SENSOR);
            } else if (savedOrientation.containsKey(activity)) {
                Integer prev = savedOrientation.remove(activity);
                activity.setRequestedOrientation(prev == null ? ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED : prev);
            }
        } catch (Throwable ignored) {
        }
    }

    public static void detach(Activity activity) {
        // Intentionally keep the sensor orientation while the activity is alive; the next attach
        // with the preference off restores the saved orientation.
    }

    public static void showToggle(final Activity a) {
        if (a == null) return;
        final boolean on = Prefs.getBool(Prefs.BC_WIDE_CHAT, false);
        new AlertDialog.Builder(a, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                .setTitle(Loc.t("Landscape / wide chat layout (BC64)"))
                .setMessage(Loc.t("When enabled, Snapchat activities follow sensor rotation so conversations can use wide landscape/foldable width. Draft text is kept by BC16 persistent drafts when Snapchat recreates the screen. Other Snapchat screens may also rotate; turning this off restores the previous orientation on next resume."))
                .setPositiveButton(on ? Loc.t("Disable") : Loc.t("Enable"), (d, w) -> {
                    Prefs.setBool(Prefs.BC_WIDE_CHAT, !on);
                    Toast.makeText(a, !on ? Loc.t("Wide chat layout enabled") : Loc.t("Wide chat layout disabled"), Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton(Loc.t("Cancel"), null)
                .show();
    }

    public static String runSelfTest() {
        int pass = 0, fail = 0;
        StringBuilder sb = new StringBuilder();
        try {
            boolean gate = shouldAllowWide(true) && !shouldAllowWide(false)
                    && orientationFor(true) == ActivityInfo.SCREEN_ORIENTATION_FULL_SENSOR
                    && orientationFor(false) == ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED;
            sb.append((gate ? "PASS " : "FAIL ") + "wide_chat_gate_and_orientation\n");
            if (gate) pass++; else fail++;

            boolean labels = modeLabel(true).contains("sensor rotation") && modeLabel(false).contains("Portrait");
            sb.append((labels ? "PASS " : "FAIL ") + "wide_chat_mode_labels\n");
            if (labels) pass++; else fail++;

            boolean key = Prefs.BC_WIDE_CHAT.equals("bc_wide_chat");
            sb.append((key ? "PASS " : "FAIL ") + "wide_chat_pref_key_stable\n");
            if (key) pass++; else fail++;
        } catch (Throwable e) {
            sb.append("FAIL wide_chat_exception_" + e.getClass().getSimpleName() + "\n");
            fail++;
        }
        return "SUMMARY passed=" + pass + " failed=" + fail + " total=" + (pass + fail) + "\n" + sb;
    }
}
