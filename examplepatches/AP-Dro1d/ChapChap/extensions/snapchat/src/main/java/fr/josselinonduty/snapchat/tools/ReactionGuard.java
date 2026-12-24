package fr.josselinonduty.snapchat.tools;

import fr.josselinonduty.snapchat.Loc;
import android.app.Activity;
import android.app.AlertDialog;
import android.text.InputType;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Toast;

import fr.josselinonduty.snapchat.Prefs;

/** BC26 reaction confirmation on older messages with configurable age threshold; cancel keeps count. */
public final class ReactionGuard {
    private ReactionGuard() {}

    public static boolean shouldConfirm(long messageAgeMs, int thresholdMinutes, boolean enabled) {
        if (!enabled) return false;
        long thresholdMs = Math.max(1, thresholdMinutes) * 60000L;
        return messageAgeMs >= thresholdMs;
    }

    public static final class Count {
        private int count;
        public Count(int initial) { count = initial; }
        /** Confirmed adds one; cancelled leaves the original count untouched. */
        public int apply(boolean confirmed) {
            if (confirmed) count++;
            return count;
        }
        public int count() { return count; }
    }

    public static void showConfig(final Activity a) {
        if (a == null) return;
        LinearLayout box = new LinearLayout(a);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(28, 16, 28, 8);
        final CheckBox on = new CheckBox(a);
        on.setText(Loc.t("Confirm reactions on older messages"));
        on.setChecked(Prefs.getBool(Prefs.BC_REACTION_CONFIRM, false));
        box.addView(on);
        final EditText age = new EditText(a);
        age.setHint(Loc.t("Age threshold in minutes"));
        age.setInputType(InputType.TYPE_CLASS_NUMBER);
        age.setText(String.valueOf(Prefs.getInt(Prefs.BC_REACTION_AGE_MIN, 30)));
        box.addView(age);
        new AlertDialog.Builder(a, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                .setTitle(Loc.t("Reaction confirmation (BC26)"))
                .setView(box)
                .setPositiveButton(Loc.t("Save"), (d, w) -> {
                    int mins = 30;
                    try { mins = Integer.parseInt(age.getText().toString().trim()); } catch (Throwable ignored) {}
                    mins = Math.max(1, Math.min(10080, mins));
                    Prefs.setBool(Prefs.BC_REACTION_CONFIRM, on.isChecked());
                    Prefs.setInt(Prefs.BC_REACTION_AGE_MIN, mins);
                    Toast.makeText(a, Loc.t("Reaction confirmation ") + (on.isChecked() ? ("on, older than " + mins + " min") : "off"), Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton(Loc.t("Cancel"), null)
                .show();
    }

    public static String runSelfTest() {
        int pass = 0, fail = 0;
        StringBuilder sb = new StringBuilder();
        try {
            boolean gate = shouldConfirm(31 * 60000L, 30, true) && shouldConfirm(30 * 60000L, 30, true)
                    && !shouldConfirm(29 * 60000L, 30, true) && !shouldConfirm(999 * 60000L, 30, false);
            sb.append((gate ? "PASS " : "FAIL ") + "reaction_confirm_age_threshold_gate\n");
            if (gate) pass++; else fail++;

            Count c = new Count(4);
            int cancelled = c.apply(false);
            int confirmed = c.apply(true);
            boolean counts = cancelled == 4 && confirmed == 5 && c.count() == 5;
            sb.append((counts ? "PASS " : "FAIL ") + "reaction_cancel_keeps_original_count\n");
            if (counts) pass++; else fail++;

            boolean keys = Prefs.BC_REACTION_CONFIRM.equals("bc_reaction_confirm")
                    && Prefs.BC_REACTION_AGE_MIN.equals("bc_reaction_age_min");
            sb.append((keys ? "PASS " : "FAIL ") + "reaction_guard_pref_keys_stable\n");
            if (keys) pass++; else fail++;
        } catch (Throwable e) {
            sb.append("FAIL reaction_guard_exception_" + e.getClass().getSimpleName() + "\n");
            fail++;
        }
        return "SUMMARY passed=" + pass + " failed=" + fail + " total=" + (pass + fail) + "\n" + sb;
    }
}
