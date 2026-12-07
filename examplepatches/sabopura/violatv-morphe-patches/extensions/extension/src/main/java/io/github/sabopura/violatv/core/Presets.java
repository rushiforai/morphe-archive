package io.github.sabopura.violatv.core;

import android.content.Context;

import java.util.ArrayList;
import java.util.List;

/**
 * A preset turns several features' switches on at once from one row of their group's page (registry Preset). It is
 * a shortcut, not a switch: afterwards each switch and check is the viewer's again. A feature that was off gets
 * exactly the preset's checks among its own, so it hides nothing the viewer didn't have hidden besides what the preset
 * names; one already on keeps its checks and gains the preset's. A choice the preset names is set where the viewer
 * hasn't picked one: on a feature it turns on, and on one already on whose choice still has its default. Only the
 * features this app was patched with count: one left out (by Morphe, or by this Twitch version) has no switch to give
 * back, so the preset leaves it as it is. The settings offer a few presets as ways to start (Features.START_PRESETS),
 * together at their top and the first time they open, until one is picked or put off.
 */
public final class Presets {
    /** Set once a way to start is picked or put off: the settings then offer them in one quiet row. */
    static final String STARTS_OFFERED = "core.starts_offered";

    private Presets() {
    }

    /** Whether the settings still offer the ways to start as a card of their own. */
    public static boolean offerStarts(Context context) {
        return !Settings.stored(context).getBoolean(STARTS_OFFERED, false);
    }

    /** The ways to start were picked from or put off: from now on they sit in one row (Reset everything offers them again). */
    public static void startsOffered(Context context) {
        Settings.stored(context).edit().putBoolean(STARTS_OFFERED, true).apply();
    }

    /** How many of [preset]'s features this app was patched with: 0 when its row has nothing to turn on. */
    public static int features(Patched patched, int preset) {
        int count = 0;
        for (int feature : Features.PRESET_FEATURES[preset]) {
            if (patched.applied(feature)) count++;
        }
        return count;
    }

    /** Applies [preset] to the features this app was patched with; returns what it changed, or null when nothing. */
    public static Change apply(Context context, Patched patched, int preset) {
        Change change = new Change();
        for (int feature : Features.PRESET_FEATURES[preset]) {
            if (!patched.applied(feature)) continue;
            boolean wasOn = Settings.switched(feature);
            for (int check = 0; check < Features.CHECK_COUNT; check++) {
                if (Features.CHECK_FEATURE[check] != feature) continue;
                boolean ticked = named(preset, check) || (wasOn && Settings.checked(check));
                if (Settings.checked(check) != ticked) {
                    change.checks.add(check);
                    change.before.add(Settings.checked(check));
                    Settings.tick(context, check, ticked);
                }
            }
            for (int i = 0; i < Features.PRESET_CHOICES[preset].length; i++) {
                int choice = Features.PRESET_CHOICES[preset][i];
                String value = Features.PRESET_CHOICE_VALUES[preset][i];
                String now = Settings.choice(choice);
                if (Features.CHOICE_FEATURE[choice] != feature || now.equals(value) || wasOn && !now.equals(Features.CHOICE_DEFAULT[choice])) continue;
                change.choices.add(choice);
                change.chosen.add(now);
                Settings.choose(context, choice, value);
            }
            if (!wasOn) {
                Settings.set(context, feature, true);
                change.switches.add(feature);
            }
        }
        return change.checks.isEmpty() && change.switches.isEmpty() && change.choices.isEmpty() ? null : change;
    }

    /** Whether every patched feature of [preset] is on with its checks ticked: tapping it would change nothing. */
    public static boolean applied(Patched patched, int preset) {
        for (int feature : Features.PRESET_FEATURES[preset]) {
            if (patched.applied(feature) && !Settings.switched(feature)) return false;
        }
        for (int check : Features.PRESET_CHECKS[preset]) {
            if (patched.applied(Features.CHECK_FEATURE[check]) && !Settings.checked(check)) return false;
        }
        // A choice still at its default is one the tap would set; any other is the viewer's own pick or the preset's.
        for (int choice : Features.PRESET_CHOICES[preset]) {
            if (patched.applied(Features.CHOICE_FEATURE[choice]) && Settings.choice(choice).equals(Features.CHOICE_DEFAULT[choice])) return false;
        }
        return true;
    }

    private static boolean named(int preset, int check) {
        for (int named : Features.PRESET_CHECKS[preset]) {
            if (named == check) return true;
        }
        return false;
    }

    /** The switches a preset turned on and the checks it flipped, so Undo puts back only those. */
    public static final class Change {
        private final List<Integer> switches = new ArrayList<>();
        private final List<Integer> checks = new ArrayList<>();
        /** Whether each of [checks] was ticked before. */
        private final List<Boolean> before = new ArrayList<>();
        private final List<Integer> choices = new ArrayList<>();
        /** The value each of [choices] had before. */
        private final List<String> chosen = new ArrayList<>();

        private Change() {
        }

        /** Whether a switch it turned on applies only after a restart. */
        public boolean needsRestart() {
            for (int feature : switches) {
                if (Features.NEEDS_RESTART[feature]) return true;
            }
            return false;
        }

        /** Turns its switches back off and its checks and choices back as they were; every other setting stays as it is now. */
        public void undo(Context context) {
            for (int i = 0; i < checks.size(); i++) Settings.tick(context, checks.get(i), before.get(i));
            for (int i = 0; i < choices.size(); i++) Settings.choose(context, choices.get(i), chosen.get(i));
            for (int feature : switches) Settings.set(context, feature, false);
        }
    }
}
