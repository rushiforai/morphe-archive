package fr.josselinonduty.snapchat.tools;

import fr.josselinonduty.snapchat.Loc;
import android.app.Activity;
import android.app.AlertDialog;
import android.widget.Toast;

/** BC41 friend action guard: destructive friend action confirmation with target name; cancel unchanged. */
public final class FriendActionGuard {
    private FriendActionGuard() {}

    public static String actionLabel(String action, String target) {
        String a = action == null ? "destructive action" : action.trim();
        String t = (target == null || target.trim().isEmpty()) ? "this friend" : target.trim();
        return a + " " + t + "?";
    }

    public static String targetName(String raw) {
        return (raw == null || raw.trim().isEmpty()) ? "this friend" : raw.trim();
    }

    public static boolean canProceed(boolean confirmed) {
        return confirmed;
    }

    public static void showDemo(final Activity a) {
        if (a == null) return;
        new AlertDialog.Builder(a, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                .setTitle(Loc.t("Friend action guard (BC41)"))
                .setMessage(Loc.t("Destructive actions show the target name. Cancel leaves friendship and chat data unchanged. Block and Report stay directly reachable in the friend menu.\n\nExample target: Example Friend"))
                .setPositiveButton(Loc.t("Remove Example Friend"), (d, w) -> Toast.makeText(a, Loc.t("Preview only: friendship data unchanged"), Toast.LENGTH_SHORT).show())
                .setNegativeButton(Loc.t("Cancel"), (d, w) -> Toast.makeText(a, Loc.t("Cancelled: friendship and chat data unchanged"), Toast.LENGTH_SHORT).show())
                .show();
    }

    public static String runSelfTest() {
        int pass = 0, fail = 0;
        StringBuilder sb = new StringBuilder();
        try {
            boolean label = "Remove friend Alice?".equals(actionLabel("Remove friend", "Alice"))
                    && "Block this friend?".equals(actionLabel("Block", "  "));
            sb.append((label ? "PASS " : "FAIL ") + "friend_guard_target_in_confirmation\n");
            if (label) pass++; else fail++;

            boolean gate = !canProceed(false) && canProceed(true);
            sb.append((gate ? "PASS " : "FAIL ") + "friend_guard_cancel_never_proceeds\n");
            if (gate) pass++; else fail++;

            boolean target = "Bob".equals(targetName("  Bob  ")) && "this friend".equals(targetName(""));
            sb.append((target ? "PASS " : "FAIL ") + "friend_guard_target_fallback\n");
            if (target) pass++; else fail++;
        } catch (Throwable e) {
            sb.append("FAIL friend_guard_exception_" + e.getClass().getSimpleName() + "\n");
            fail++;
        }
        return "SUMMARY passed=" + pass + " failed=" + fail + " total=" + (pass + fail) + "\n" + sb;
    }
}
