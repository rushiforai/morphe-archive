package fr.josselinonduty.snapchat.tools;

import fr.josselinonduty.snapchat.Loc;
import android.app.Activity;
import android.app.AlertDialog;
import android.widget.Toast;

import fr.josselinonduty.snapchat.Prefs;

/** BC14 independent swipe-to-reply preference (separate from double_tap_chat_action). */
public final class SwipeReplyChoice {
    private SwipeReplyChoice() {}

    public static boolean isEnabled() {
        return Prefs.getBool(Prefs.BC_SWIPE_REPLY, true);
    }

    public static void showToggle(final Activity a) {
        if (a == null) return;
        final boolean on = isEnabled();
        new AlertDialog.Builder(a, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                .setTitle(Loc.t("Swipe-to-reply choice (BC14)"))
                .setMessage(Loc.t("Turn the swipe-to-reply gesture off independently of double-tap chat actions, Back, scrolling and hold gestures."))
                .setPositiveButton(on ? Loc.t("Turn off") : Loc.t("Turn on"), (d, w) -> {
                    Prefs.setBool(Prefs.BC_SWIPE_REPLY, !on);
                    Toast.makeText(a, !on ? Loc.t("Swipe-to-reply enabled") : Loc.t("Swipe-to-reply disabled (independent of double tap)"), Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton(Loc.t("Cancel"), null)
                .show();
    }

    public static String runSelfTest() {
        int pass = 0, fail = 0;
        StringBuilder sb = new StringBuilder();
        String oldSwipe = Prefs.getString(Prefs.BC_SWIPE_REPLY, null);
        String oldDouble = Prefs.getString(Prefs.DOUBLE_TAP_ACTION, null);
        try {
            Prefs.setString(Prefs.DOUBLE_TAP_ACTION, "double_tap_sentinel");
            Prefs.setBool(Prefs.BC_SWIPE_REPLY, false);
            boolean off = !isEnabled();
            Prefs.setBool(Prefs.BC_SWIPE_REPLY, true);
            boolean on = isEnabled();
            boolean independent = "double_tap_sentinel".equals(Prefs.getString(Prefs.DOUBLE_TAP_ACTION, ""));
            boolean ok = off && on && independent && Prefs.BC_SWIPE_REPLY.equals("bc_swipe_reply");
            sb.append((ok ? "PASS " : "FAIL ") + "swipe_reply_independent_toggle_gate\n");
            if (ok) pass++; else fail++;
        } catch (Throwable e) {
            sb.append("FAIL swipe_reply_exception_" + e.getClass().getSimpleName() + "\n");
            fail++;
        } finally {
            try {
                if (oldSwipe == null) Prefs.remove(Prefs.BC_SWIPE_REPLY); else Prefs.setString(Prefs.BC_SWIPE_REPLY, oldSwipe);
                if (oldDouble == null) Prefs.remove(Prefs.DOUBLE_TAP_ACTION); else Prefs.setString(Prefs.DOUBLE_TAP_ACTION, oldDouble);
            } catch (Throwable ignored) {}
        }
        return "SUMMARY passed=" + pass + " failed=" + fail + " total=" + (pass + fail) + "\n" + sb;
    }
}
