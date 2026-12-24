package fr.josselinonduty.snapchat.tools;

import fr.josselinonduty.snapchat.Loc;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.util.Calendar;

import fr.josselinonduty.snapchat.Prefs;
import fr.josselinonduty.snapchat.ui.BC;

/**
 * BC61 Quiet hours: local start/end minutes, midnight-crossing schedules and an exception for
 * important reminders. Does not change public presence, chat state or network behavior.
 */
public final class QuietHours {
    public static final int DEFAULT_START = 22 * 60;
    public static final int DEFAULT_END = 7 * 60;
    private QuietHours() {}

    public static int parseMinutes(String hhmm, int fallback) {
        if (hhmm == null) return fallback;
        String s = hhmm.trim();
        int colon = s.indexOf(':');
        if (colon <= 0) return fallback;
        try {
            int h = Integer.parseInt(s.substring(0, colon).trim());
            int m = Integer.parseInt(s.substring(colon + 1).trim());
            if (h < 0 || h > 23 || m < 0 || m > 59) return fallback;
            return h * 60 + m;
        } catch (Throwable ignored) {
            return fallback;
        }
    }

    public static String formatMinutes(int minutes) {
        int m = ((minutes % 1440) + 1440) % 1440;
        return String.format(java.util.Locale.US, "%02d:%02d", m / 60, m % 60);
    }

    /** True when minute-of-day is inside [start,end), including schedules that cross midnight. */
    public static boolean inRange(int minuteOfDay, int start, int end) {
        int now = ((minuteOfDay % 1440) + 1440) % 1440;
        int s = ((start % 1440) + 1440) % 1440;
        int e = ((end % 1440) + 1440) % 1440;
        if (s == e) return false; // zero-length window = disabled
        if (s < e) return now >= s && now < e;
        return now >= s || now < e;
    }

    public static int minuteOfDay(long epochMillis) {
        Calendar c = Calendar.getInstance();
        c.setTimeInMillis(epochMillis);
        return c.get(Calendar.HOUR_OF_DAY) * 60 + c.get(Calendar.MINUTE);
    }

    public static boolean isQuietAt(long epochMillis, int start, int end) {
        return inRange(minuteOfDay(epochMillis), start, end);
    }

    /** Suppress non-important reminders while quiet; important reminder exception keeps them. */
    public static boolean shouldSuppress(boolean isImportant, boolean enabled, int start, int end, long nowMillis) {
        if (!enabled) return false;
        if (isImportant && Prefs.getBool(Prefs.BC_QUIET_IMPORTANT, true)) return false;
        return isQuietAt(nowMillis, start, end);
    }

    public static boolean isActiveNow() {
        try {
            if (!Prefs.getBool(Prefs.BC_QUIET_ENABLED, false)) return false;
            int start = parseMinutes(Prefs.getString(Prefs.BC_QUIET_START, "22:00"), DEFAULT_START);
            int end = parseMinutes(Prefs.getString(Prefs.BC_QUIET_END, "07:00"), DEFAULT_END);
            return isQuietAt(System.currentTimeMillis(), start, end);
        } catch (Throwable ignored) {
            return false;
        }
    }

    public static void showConfig(final Activity a) {
        if (a == null) return;
        LinearLayout box = BC.vertical(a);
        box.setPadding(28, 16, 28, 8);
        final CheckBox enabled = new CheckBox(a);
        enabled.setText(Loc.t("Enable local quiet hours"));
        enabled.setChecked(Prefs.getBool(Prefs.BC_QUIET_ENABLED, false));
        box.addView(enabled);
        final EditText start = new EditText(a);
        start.setHint(Loc.t("Start HH:mm (e.g. 22:00)"));
        start.setText(Prefs.getString(Prefs.BC_QUIET_START, "22:00"));
        start.setTextColor(BC.text()); start.setHintTextColor(BC.dim());
        box.addView(start);
        final EditText end = new EditText(a);
        end.setHint(Loc.t("End HH:mm (e.g. 07:00)"));
        end.setText(Prefs.getString(Prefs.BC_QUIET_END, "07:00"));
        end.setTextColor(BC.text()); end.setHintTextColor(BC.dim());
        box.addView(end);
        final CheckBox important = new CheckBox(a);
        important.setText(Loc.t("Allow important reminders during quiet hours"));
        important.setChecked(Prefs.getBool(Prefs.BC_QUIET_IMPORTANT, true));
        box.addView(important);
        TextView help = BC.text(a, "Schedule may cross midnight. Only local ChapChap reminders consult this window; public presence and Snapchat notifications are unchanged.", 11.5f, BC.dim());
        box.addView(help);
        new AlertDialog.Builder(a, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                .setTitle(Loc.t("Quiet hours"))
                .setView(box)
                .setPositiveButton(Loc.t("Save"), (d, w) -> {
                    int s = parseMinutes(start.getText().toString(), -1);
                    int e = parseMinutes(end.getText().toString(), -1);
                    if (s < 0 || e < 0) {
                        Toast.makeText(a, Loc.t("Use HH:mm, e.g. 22:00 and 07:00"), Toast.LENGTH_SHORT).show();
                        return;
                    }
                    Prefs.setBool(Prefs.BC_QUIET_ENABLED, enabled.isChecked());
                    Prefs.setString(Prefs.BC_QUIET_START, formatMinutes(s));
                    Prefs.setString(Prefs.BC_QUIET_END, formatMinutes(e));
                    Prefs.setBool(Prefs.BC_QUIET_IMPORTANT, important.isChecked());
                    Toast.makeText(a, Loc.t("Quiet hours saved"), Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton(Loc.t("Cancel"), null).show();
    }

    public static String runSelfTest(Context c) {
        int pass = 0, fail = 0;
        StringBuilder sb = new StringBuilder();
        boolean parse = parseMinutes("22:30", -1) == 1350 && parseMinutes("07:05", -1) == 425
                && parseMinutes("99:00", -1) == -1 && "22:30".equals(formatMinutes(1350));
        sb.append((parse ? "PASS " : "FAIL ") + "quiet_parse_format\n"); if (parse) pass++; else fail++;
        int start = 22 * 60, end = 7 * 60; // crosses midnight
        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.HOUR_OF_DAY, 23); cal.set(Calendar.MINUTE, 30);
        long late = cal.getTimeInMillis();
        cal.set(Calendar.HOUR_OF_DAY, 6); cal.set(Calendar.MINUTE, 30);
        long early = cal.getTimeInMillis();
        cal.set(Calendar.HOUR_OF_DAY, 12); cal.set(Calendar.MINUTE, 0);
        long noon = cal.getTimeInMillis();
        boolean cross = isQuietAt(late, start, end) && isQuietAt(early, start, end) && !isQuietAt(noon, start, end)
                && inRange(start, start, end) && !inRange(end, start, end);
        sb.append((cross ? "PASS " : "FAIL ") + "quiet_crosses_midnight_boundaries\n"); if (cross) pass++; else fail++;
        boolean oldImp = Prefs.getBool(Prefs.BC_QUIET_IMPORTANT, true);
        Prefs.setBool(Prefs.BC_QUIET_IMPORTANT, true);
        boolean impAllowed = !shouldSuppress(true, true, start, end, late) && shouldSuppress(false, true, start, end, late);
        Prefs.setBool(Prefs.BC_QUIET_IMPORTANT, false);
        boolean impSuppressed = shouldSuppress(true, true, start, end, late);
        Prefs.setBool(Prefs.BC_QUIET_IMPORTANT, oldImp);
        boolean exc = impAllowed && impSuppressed && !shouldSuppress(false, false, start, end, late);
        sb.append((exc ? "PASS " : "FAIL ") + "quiet_important_exception_toggle\n"); if (exc) pass++; else fail++;
        return "SUMMARY passed=" + pass + " failed=" + fail + " total=" + (pass + fail) + "\n" + sb;
    }
}
