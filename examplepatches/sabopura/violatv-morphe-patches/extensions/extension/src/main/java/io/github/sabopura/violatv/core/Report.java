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
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * The text of a problem report the viewer sends from the settings: the versions, what was patched and what
 * Twitch's version left out, the settings changed from their defaults, what stopped in this start, and
 * ViolaTV's own log (Journal), and how long the detailed log (Trace) is, which the viewer saves as a file. It
 * holds no account, no channel, no chat and nothing typed into a list: a list shows only how many entries it has. On GitHub it opens the bug form filled in: a title that names the
 * feature that stopped and its error (so the same problem gets the same title and the triage finds it), the
 * feature, and the report, which the viewer reads before sending.
 */
public final class Report {
    static final String NEW_ISSUE = "https://github.com/sabopura/violatv-morphe-patches/issues/new?template=bug_report.yml";
    /** GitHub takes addresses up to about 8 KB; the report's oldest log lines give way first. */
    static final int MOST = 7000;
    private static final Pattern ERROR = Pattern.compile(" failed[^:]*: ([\\w.$]+)");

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
        StringBuilder text = new StringBuilder("ViolaTV report\n");
        text.append("App: ").append(app).append(", Twitch ").append(patched.twitchVersion()).append('\n');
        text.append("Device: ").append(device).append('\n');
        text.append("Paused: ").append(Settings.paused() ? "yes" : "no").append('\n');
        text.append("Patched: ").append(patched.appliedCount()).append(" features\n");
        for (int feature = 0; feature < Features.COUNT; feature++) {
            if (patched.skipped(feature)) text.append("Left out: ").append(Features.KEYS[feature]).append(" (").append(patched.reason(feature)).append(")\n");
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

    /** The error that stopped [feature], as the log has it (its type's short name), or null. */
    static String errorOf(int feature, List<String> log) {
        String error = null;
        for (String line : log) {
            int at = line.indexOf(" " + Features.KEYS[feature] + " failed");
            Matcher matcher = at < 0 ? null : ERROR.matcher(line.substring(at));
            if (matcher != null && matcher.find()) error = matcher.group(1).substring(matcher.group(1).lastIndexOf('.') + 1);
        }
        return error;
    }

    /** The GitHub address of a new bug report, filled in; the log is cut from its oldest lines to fit. */
    public static String issue(String app, String device, Patched patched, List<String> log) {
        int stopped = stopped();
        String error = stopped < 0 ? null : errorOf(stopped, log);
        String title = stopped < 0 ? "[Bug] " : "[Bug] " + Features.TITLE_EN[stopped] + " stopped after an error" + (error == null ? "" : " (" + error + ")");
        String feature = stopped < 0 ? "" : Features.TITLE_EN[stopped];
        List<String> kept = new ArrayList<>(log);
        int traced = Trace.lines().size();
        String address = address(title, feature, text(app, device, patched, kept, traced));
        while (address.length() > MOST && !kept.isEmpty()) {
            kept.remove(0);
            address = address(title, feature, text(app, device, patched, kept, traced) + "(older log lines left out)\n");
        }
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
