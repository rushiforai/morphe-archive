package io.github.sabopura.violatv.core;

import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.util.DisplayMetrics;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * The text of a problem report the viewer sends from the settings: the versions, what was patched and what
 * Twitch's version left out, the settings changed from their defaults, what stopped in this start, and
 * ViolaTV's own log (Journal), and how long the detailed log (Trace) is, which the viewer saves as a file. It
 * holds no account, no channel, no chat and nothing typed into a list: a list shows only how many entries it has. On GitHub it opens the bug form filled in: a title that names the
 * feature that stopped and its error, or the one this Twitch version left out (so the same problem gets the same title
 * and the triage finds it), the feature, and the report, which the viewer reads before sending.
 */
public final class Report {
    static final String NEW_ISSUE = "https://github.com/sabopura/violatv-morphe-patches/issues/new?template=bug_report.yml";
    /** GitHub takes addresses up to about 8 KB; the report's oldest log lines give way first. */
    static final int MOST = 7000;
    /** The report in a bug form whose address can't hold it: the whole report is copied as the form opens. */
    static final String TOO_LONG = "The report is too long for this form: it was copied as the form opened, paste it here.\n";

    private Report() {
    }

    /** The phone, its Android and its screen, as the report's device line says them. */
    public static String device(Context context) {
        DisplayMetrics screen = context.getResources().getDisplayMetrics();
        return Build.MANUFACTURER + " " + Build.MODEL + ", Android " + Build.VERSION.RELEASE + " (SDK " + Build.VERSION.SDK_INT + "), screen "
                + Math.round(screen.widthPixels / screen.density) + "x" + Math.round(screen.heightPixels / screen.density) + " dp at "
                + new BigDecimal(Float.toString(screen.density)).stripTrailingZeros().toPlainString() + "x";
    }

    /** The report for this app: [app] its package and version, [device] the phone and Android. */
    public static String text(String app, String device, Patched patched, List<String> log) {
        return text(app, device, patched, log, Trace.lines().size());
    }

    /** The text of a saved log file: the report, then the detailed log's lines. */
    public static String saved(String app, String device, Patched patched, List<String> log) {
        List<String> traced = Trace.lines();
        StringBuilder text = new StringBuilder(text(app, device, patched, log, traced.size())).append("Detailed log:\n");
        for (String line : traced) text.append(line).append('\n');
        return text.toString();
    }

    /** The report, [traced] the detailed log's lines. */
    private static String text(String app, String device, Patched patched, List<String> log, int traced) {
        return text(app, device, patched, log, traced, Integer.MAX_VALUE);
    }

    /**
     * The report, [traced] the detailed log's lines; with [named] up to the number of features left out, they are one
     * line without their reasons, the first [named] by name and the rest as a number.
     */
    private static String text(String app, String device, Patched patched, List<String> log, int traced, int named) {
        StringBuilder text = new StringBuilder("ViolaTV report\n");
        text.append("App: ").append(app).append(", Twitch ").append(patched.twitchVersion()).append(", ViolaTV ").append(Features.VERSION).append('\n');
        text.append("Device: ").append(device).append('\n');
        text.append("Paused: ").append(Settings.paused() ? "yes" : "no").append('\n');
        text.append("Patched: ").append(patched.appliedCount()).append(" features\n");
        List<String> left = new ArrayList<>();
        for (int feature = 0; feature < Features.COUNT; feature++) {
            if (patched.skipped(feature)) left.add("Left out: " + Features.KEYS[feature] + " (" + patched.reason(feature) + ")");
            for (java.util.Map.Entry<String, String> part : patched.partsLeftOut(feature).entrySet()) {
                left.add("Left out: " + Features.KEYS[feature] + '.' + part.getKey() + " (" + part.getValue() + ")");
            }
        }
        if (named > left.size()) {
            for (String line : left) text.append(line).append('\n');
        } else if (!left.isEmpty()) {
            text.append("Left out (the reasons are in a saved log):");
            for (int feature = 0, shown = 0; feature < Features.COUNT && shown < named; feature++) {
                if (!patched.skipped(feature)) continue;
                text.append(' ').append(Features.KEYS[feature]);
                shown++;
            }
            if (named == left.size()) text.append('\n');
            else text.append(named == 0 ? " " : " and ").append(left.size() - named).append(named == 0 ? " features\n" : " more\n");
        }
        StringBuilder changed = new StringBuilder();
        for (int feature = 0; feature < Features.COUNT; feature++) {
            if (Features.SWITCH[feature] && patched.applied(feature) && Settings.switched(feature) != Features.DEFAULT_ON[feature]) {
                changed.append(' ').append(Features.KEYS[feature]).append(Settings.switched(feature) ? "=on" : "=off");
            }
        }
        for (int choice = 0; choice < Features.CHOICE_COUNT; choice++) {
            if (!Settings.choice(choice).equals(Features.CHOICE_DEFAULT[choice])) changed.append(' ').append(Features.CHOICE_KEYS[choice]).append('=').append(Settings.choice(choice));
        }
        for (int check = 0; check < Features.CHECK_COUNT; check++) {
            if (Settings.checked(check) != Features.CHECK_DEFAULT[check]) changed.append(' ').append(Features.CHECK_KEYS[check]).append(Settings.checked(check) ? "=on" : "=off");
        }
        for (int list = 0; list < Features.LIST_COUNT; list++) {
            if (Settings.words(list).length > 0) changed.append(' ').append(Features.LIST_KEYS[list]).append('=').append(Settings.words(list).length).append(" entries");
        }
        text.append("Changed:").append(changed.length() == 0 ? " nothing" : changed.toString()).append('\n');
        StringBuilder stopped = new StringBuilder();
        for (int feature = 0; feature < Features.COUNT; feature++) if (Guard.failed(feature)) stopped.append(' ').append(Features.KEYS[feature]);
        text.append("Stopped in this start:").append(stopped.length() == 0 ? " nothing" : stopped.toString()).append('\n');
        text.append("Detailed log: ").append(Trace.on() ? "recording, " + traced + " lines" : traced == 0 ? "off" : traced + " lines").append('\n');
        text.append("Log:\n");
        for (String line : log) text.append(line).append('\n');
        return text.toString();
    }

    /** The first feature self-repair stopped in this start, or -1. */
    public static int stopped() {
        for (int feature = 0; feature < Features.COUNT; feature++) if (Guard.failed(feature)) return feature;
        return -1;
    }

    /**
     * The GitHub address of a new bug report about [about] (-1 for none), filled in: its title names the feature and
     * what went wrong as the health list tells it (Health.headline). The log is cut from its oldest lines to fit.
     */
    public static String issue(String app, String device, Patched patched, List<String> log, int about) {
        String what = about < 0 ? null : Health.headline(patched, about);
        String title = "[Bug] " + (about < 0 ? "" : Features.TITLE_EN[about] + (what == null ? "" : " " + what));
        String feature = about < 0 ? "" : Features.TITLE_EN[about];
        List<String> kept = new ArrayList<>(log);
        int traced = Trace.lines().size();
        String address = address(title, feature, text(app, device, patched, kept, traced));
        String cut = "";
        while (address.length() > MOST && !kept.isEmpty()) {
            kept.remove(0);
            cut = "(older log lines left out)\n";
            address = address(title, feature, text(app, device, patched, kept, traced) + cut);
        }
        // Still too long without any log: an older Twitch left out many features, each with its reason (QA 1.1.0,
        // Q6-R3-15, about 16 kB with all left out). They go on one line without their reasons, all by name first, then
        // fewer, the rest as a number (Q13b).
        for (int named = patched.skippedCount(); address.length() > MOST && named >= 0; named--) {
            address = address(title, feature, text(app, device, patched, kept, traced, named) + cut);
        }
        // Still too long (the changed settings, a long name of the phone): the form asks for the report it copied.
        if (address.length() > MOST) address = address(title, feature, TOO_LONG);
        return address;
    }

    private static String address(String title, String feature, String report) {
        return NEW_ISSUE + "&title=" + encode(title) + "&feature=" + encode(feature) + "&report=" + encode(report);
    }

    /** [value] as a part of an address: its UTF-8 bytes, all but letters, digits and -_.~ as %XX. */
    static String encode(String value) {
        StringBuilder out = new StringBuilder();
        for (byte b : value.getBytes(StandardCharsets.UTF_8)) {
            int c = b & 0xFF;
            boolean plain = c < 128 && (Character.isLetterOrDigit(c) || "-_.~".indexOf(c) >= 0);
            out.append(plain ? String.valueOf((char) c) : String.format("%%%02X", c));
        }
        return out.toString();
    }

    /** Opens [address] in the browser; false when there is none. */
    public static boolean open(Context context, String address) {
        try {
            context.startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(address)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
            return true;
        } catch (ActivityNotFoundException none) {
            return false;
        }
    }
}
