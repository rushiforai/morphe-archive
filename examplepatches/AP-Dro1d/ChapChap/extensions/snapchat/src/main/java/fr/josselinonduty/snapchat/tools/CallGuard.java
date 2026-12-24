package fr.josselinonduty.snapchat.tools;

import fr.josselinonduty.snapchat.Loc;
import android.app.Activity;
import android.app.AlertDialog;

import fr.josselinonduty.snapchat.Prefs;

/** BC53 confirm-before-calling formatting and explicit enable toggle. */
public final class CallGuard {
    private CallGuard() {}

    public static String message(String title, boolean video) {
        String name = (title == null || title.trim().isEmpty()) ? "this contact" : title.trim();
        return "Start " + (video ? "a video" : "an audio") + " call with " + name + "?";
    }

    public static void showToggle(final Activity a) {
        if (a == null) return;
        final boolean on = Prefs.getBool(Prefs.BC_CONFIRM_CALL, false);
        new AlertDialog.Builder(a, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                .setTitle(Loc.t("Confirm before calling (BC53)"))
                .setMessage(Loc.t("When enabled, choosing an audio or video call asks for confirmation with the contact/group name and call type. Cancel returns without starting a call."))
                .setPositiveButton(on ? Loc.t("Disable") : Loc.t("Enable"), (d, w) -> {
                    Prefs.setBool(Prefs.BC_CONFIRM_CALL, !on);
                    android.widget.Toast.makeText(a, !on ? Loc.t("Call confirmation enabled") : Loc.t("Call confirmation disabled"), android.widget.Toast.LENGTH_SHORT).show();
                })
                .setNeutralButton(Loc.t("Preview"), (d, w) -> new AlertDialog.Builder(a, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                        .setTitle(Loc.t("Confirm before calling"))
                        .setMessage(message("Example Contact", true))
                        .setPositiveButton(Loc.t("Start call"), (dd, ww) -> android.widget.Toast.makeText(a, Loc.t("Preview only; no call started"), android.widget.Toast.LENGTH_SHORT).show())
                        .setNegativeButton(Loc.t("Cancel"), null)
                        .show())
                .setNegativeButton(Loc.t("Cancel"), null)
                .show();
    }

    public static String runSelfTest() {
        int pass = 0, fail = 0;
        StringBuilder sb = new StringBuilder();
        try {
            boolean f1 = "Start a video call with Alice?".equals(message("Alice", true));
            boolean f2 = "Start an audio call with Team?".equals(message("  Team  ", false));
            boolean f3 = "Start an audio call with this contact?".equals(message("", false));
            boolean fmt = f1 && f2 && f3;
            sb.append((fmt ? "PASS " : "FAIL ") + "call_confirm_message_name_and_type\n");
            if (fmt) pass++; else fail++;

            boolean key = Prefs.BC_CONFIRM_CALL.equals("bc_confirm_call");
            sb.append((key ? "PASS " : "FAIL ") + "call_confirm_pref_key_stable\n");
            if (key) pass++; else fail++;

            boolean cancelled = CallGuard.decision(false, true);
            boolean confirmed = CallGuard.decision(true, true);
            boolean disabled = CallGuard.decision(true, false);
            boolean gate = !cancelled && confirmed && !disabled;
            sb.append((gate ? "PASS " : "FAIL ") + "call_confirm_cancel_never_starts_call\n");
            if (gate) pass++; else fail++;
        } catch (Throwable e) {
            sb.append("FAIL call_guard_exception_" + e.getClass().getSimpleName() + "\n");
            fail++;
        }
        return "SUMMARY passed=" + pass + " failed=" + fail + " total=" + (pass + fail) + "\n" + sb;
    }

    /** Pure decision: enabled + user confirmed is the only case a call may proceed. */
    public static boolean decision(boolean userConfirmed, boolean enabled) {
        return enabled && userConfirmed;
    }
}
