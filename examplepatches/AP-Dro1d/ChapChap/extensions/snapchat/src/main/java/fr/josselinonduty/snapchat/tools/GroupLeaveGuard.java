package fr.josselinonduty.snapchat.tools;

import fr.josselinonduty.snapchat.Loc;
import android.app.Activity;
import android.app.AlertDialog;
import android.widget.Toast;

/** BC42 leave-group confirmation with group name and consequences; Back/cancel preserves membership. */
public final class GroupLeaveGuard {
    private GroupLeaveGuard() {}

    public static String confirmationText(String groupName) {
        String g = (groupName == null || groupName.trim().isEmpty()) ? "this group" : groupName.trim();
        return "Leave " + g + "?\n\nYou will stop receiving new messages and can only rejoin through a new invite. Existing membership stays unchanged until you confirm Leave.";
    }

    public static boolean canLeave(boolean confirmed) {
        return confirmed;
    }

    public static void showDemo(final Activity a) {
        if (a == null) return;
        new AlertDialog.Builder(a, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                .setTitle(Loc.t("Leave group confirmation (BC42)"))
                .setMessage(confirmationText("Example Group"))
                .setPositiveButton(Loc.t("Leave"), (d, w) -> Toast.makeText(a, Loc.t("Preview only: membership unchanged"), Toast.LENGTH_SHORT).show())
                .setNegativeButton(Loc.t("Cancel"), (d, w) -> Toast.makeText(a, Loc.t("Cancelled: membership preserved"), Toast.LENGTH_SHORT).show())
                .setOnCancelListener(d -> Toast.makeText(a, Loc.t("Back cancelled: membership preserved"), Toast.LENGTH_SHORT).show())
                .show();
    }

    public static String runSelfTest() {
        int pass = 0, fail = 0;
        StringBuilder sb = new StringBuilder();
        try {
            String text = confirmationText("Weekend Crew");
            boolean nameOk = text.contains("Leave Weekend Crew?") && text.contains("rejoin through a new invite");
            sb.append((nameOk ? "PASS " : "FAIL ") + "group_leave_name_and_consequences\n");
            if (nameOk) pass++; else fail++;

            boolean fallback = confirmationText("").contains("Leave this group?");
            boolean gate = !canLeave(false) && canLeave(true);
            sb.append((fallback && gate ? "PASS " : "FAIL ") + "group_leave_cancel_preserves_membership\n");
            if (fallback && gate) pass++; else fail++;
        } catch (Throwable e) {
            sb.append("FAIL group_leave_exception_" + e.getClass().getSimpleName() + "\n");
            fail++;
        }
        return "SUMMARY passed=" + pass + " failed=" + fail + " total=" + (pass + fail) + "\n" + sb;
    }
}
