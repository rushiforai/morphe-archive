package io.github.sabopura.violatv.core;

import java.util.ArrayList;
import java.util.List;

/**
 * Feature health (core.health): whether each feature works on this phone now, from what ViolaTV already knows:
 * what patching recorded (Patched), what self-repair stopped since the app started (Guard), and the switches
 * (Settings). It tests nothing and sends nothing. When a Twitch update breaks a feature, the feature shows
 * yellow (patching left it out) or red (it stopped after an error) instead of quietly doing nothing.
 */
public final class Health {
    /** Stopped after an error in this process, or by the search for what made Twitch close at its start; or erring with self-repair off. */
    public static final int STOPPED = 0;
    /** Left out when patching: this Twitch version's code did not match. */
    public static final int LEFT_OUT = 1;
    public static final int WORKING = 2;
    public static final int OFF = 3;
    /** How many states there are; the list shows them in this order, the worst first. */
    public static final int STATES = 4;
    /** Not listed: not in this app, or plumbing that is fine (the viewer can't notice it, so it shows only when it isn't). */
    public static final int UNLISTED = -1;
    /** How much of an error the list shows. */
    static final int MOST = 160;

    private Health() {
    }

    public static int of(Patched patched, int feature) {
        if (!patched.shown(feature)) return UNLISTED;
        if (patched.skipped(feature)) return LEFT_OUT;
        if (Guard.failed(feature) || Guard.error(feature) != null) return STOPPED;
        if (Features.INTERNAL[feature]) return UNLISTED;
        return Features.SWITCH[feature] && !Settings.working(feature) ? OFF : WORKING;
    }

    /** How many listed features are in each state. */
    public static int[] counts(Patched patched) {
        int[] counts = new int[STATES];
        for (int feature = 0; feature < Features.COUNT; feature++) {
            int state = of(patched, feature);
            if (state != UNLISTED) counts[state]++;
        }
        return counts;
    }

    /**
     * The parts left out on this Twitch that [feature] goes without (Features.PART_*, by index): its own, and those of
     * other features it works through (Features.PART_ALSO_FOR), in the registry's order.
     */
    static List<Integer> partsGone(Patched patched, int feature) {
        List<Integer> gone = new ArrayList<>();
        for (int part = 0; part < Features.PART_COUNT; part++) {
            if (reason(patched, part) == null) continue;
            boolean through = Features.PART_FEATURE[part] == feature;
            for (int other : Features.PART_ALSO_FOR[part]) through |= other == feature;
            if (through) gone.add(part);
        }
        return gone;
    }

    /** Why the patches left [part] out on this Twitch, or null while it is in. */
    private static String reason(Patched patched, int part) {
        int feature = Features.PART_FEATURE[part];
        // A feature left out whole has no part at work to miss, whatever the ledger notes under it.
        if (patched.skipped(feature)) return null;
        return patched.partsLeftOut(feature).get(Features.PART_KEYS[part].substring(Features.KEYS[feature].length() + 1));
    }

    /** What the top of the settings says while no feature is left out or stopped: all of them work, or some only in part. */
    public static String allIn(Patched patched, boolean japanese) {
        String version = patched.twitchVersion();
        if (anyPartly(patched)) return japanese ? "Twitch " + version + " では、一部だけ使えない機能があります。" : "On Twitch " + version + ", some of them work only in part.";
        return japanese ? "Twitch " + version + " で、当てた機能はすべて使えます。" : "Everything you patched works on Twitch " + version + ".";
    }

    /** Whether any feature works now without a part this Twitch lacks. */
    static boolean anyPartly(Patched patched) {
        for (int feature = 0; feature < Features.COUNT; feature++) if (partly(patched, feature)) return true;
        return false;
    }

    /** Whether [feature] works now without a part this Twitch lacks, which the health card tells too (Q11c-3). */
    public static boolean partly(Patched patched, int feature) {
        return of(patched, feature) == WORKING && !partsGone(patched, feature).isEmpty();
    }

    /**
     * Why [feature] is yellow or red, in the viewer's language; for green or grey, the parts it goes without on this
     * Twitch (Q11b-3), each by its name, and for another feature's part whose (Q11c-3); null when there is nothing to tell.
     * A grey one is not said to work: what turning it on would leave out.
     */
    public static String why(Patched patched, int feature, boolean japanese) {
        int state = of(patched, feature);
        List<Integer> gone = state == WORKING || state == OFF ? partsGone(patched, feature) : new ArrayList<>();
        if (!gone.isEmpty()) {
            StringBuilder parts = new StringBuilder();
            for (int part : gone) {
                int owner = Features.PART_FEATURE[part];
                String reason = reason(patched, part);
                if (parts.length() > 0) parts.append(japanese ? "、" : "; ");
                parts.append(japanese ? Features.PART_TITLE_JA[part] : Features.PART_TITLE_EN[part]);
                if (owner == feature) parts.append(japanese ? "（" + reason + "）" : " (" + reason + ")");
                else parts.append(japanese ? "（「" + Features.TITLE_JA[owner] + "」の一部：" + reason + "）"
                        : " (part of \"" + Features.TITLE_EN[owner] + "\": " + reason + ")");
            }
            String version = patched.twitchVersion();
            if (state == OFF) return (japanese ? "この版の Twitch（" + version + "）では、オンにしても一部が使えません："
                    : "On Twitch " + version + ", part of it won't work if you turn it on: ") + parts;
            return (japanese ? "効いていますが、この版の Twitch（" + version + "）では一部が使えません："
                    : "Works, but not all of it on Twitch " + version + ": ") + parts;
        }
        if (state == LEFT_OUT) {
            return (japanese ? "この版の Twitch（" + patched.twitchVersion() + "）では使えません：" : "Not available on Twitch " + patched.twitchVersion() + ": ")
                    + patched.reason(feature);
        }
        if (state != STOPPED) return null;
        String error = Guard.error(feature);
        // Stopped with no error: the crash-loop search stopped it (CrashLoop), which the log tells in full.
        if (error == null) return japanese ? "起動の直後に Twitch が閉じ続けたため、ViolaTV が止めました。くわしくは ViolaTV の記録にあります。"
                : "Stopped because Twitch kept closing right after it started. ViolaTV's log has the details.";
        String shown = shorten(error);
        if (!Guard.failed(feature)) return japanese ? "エラーが出ました（" + shown + "）。自己修復がオフなので、動き続けています。"
                : "It hit an error (" + shown + "). Self-repair is off, so it keeps running.";
        return japanese ? "エラーで止まりました（" + shown + "）。アプリを起動し直すと戻ります。"
                : "Stopped after an error (" + shown + "). Restarting the app brings it back.";
    }

    /**
     * What went wrong with [feature], in a few English words for the title of a report, told the same three ways as
     * [why] tells it (the error's type only, so the same problem gets the same title); null while nothing did.
     */
    public static String headline(Patched patched, int feature) {
        int state = of(patched, feature);
        List<Integer> gone = state == WORKING || state == OFF ? partsGone(patched, feature) : new ArrayList<>();
        if (!gone.isEmpty()) {
            StringBuilder parts = new StringBuilder();
            for (int part : gone) parts.append(parts.length() == 0 ? "" : ", ").append(Features.PART_TITLE_EN[part]);
            return "is partly left out on Twitch " + patched.twitchVersion() + " (" + parts + ")";
        }
        if (state == LEFT_OUT) return "is left out on Twitch " + patched.twitchVersion();
        if (state != STOPPED) return null;
        String error = Guard.error(feature);
        if (error == null) return "was stopped because Twitch kept closing right after it started";
        return (Guard.failed(feature) ? "stopped after an error (" : "hit an error, self-repair off (") + type(error) + ")";
    }

    /** An error as Guard keeps it (Journal.brief), with its type's short name, at most [MOST] characters. */
    static String shorten(String error) {
        int colon = error.indexOf(": ");
        String text = type(error) + (colon < 0 ? "" : error.substring(colon));
        return text.length() <= MOST ? text : text.substring(0, MOST - 1) + "…";
    }

    /** The short name of an error's type, as Guard keeps the error. */
    static String type(String error) {
        int colon = error.indexOf(": ");
        String type = colon < 0 ? error : error.substring(0, colon);
        return type.substring(type.lastIndexOf('.') + 1);
    }
}
