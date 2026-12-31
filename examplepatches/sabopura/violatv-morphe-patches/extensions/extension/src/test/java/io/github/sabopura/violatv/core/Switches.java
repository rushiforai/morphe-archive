package io.github.sabopura.violatv.core;

import static io.github.sabopura.violatv.Fields.read;
import static io.github.sabopura.violatv.Fields.write;

import java.util.Arrays;

import org.junit.After;
import org.junit.Before;

/** For tests: every feature back to its default and unfailed, and one feature's switch set. */
public final class Switches {
    private Switches() {
    }

    /** For tests that only need the switches and failure flags reset between cases. */
    public abstract static class TestCase {
        @Before
        @After
        public void reset() {
            resetFlags();
        }
    }

    /** Defaults for every switch, no failures, default choices and checks, and empty lists. */
    public static void reset() {
        resetFlags();
        Arrays.fill((String[]) read(Guard.class, "ERROR"), null);
        write(Settings.class, "chosen", Features.CHOICE_DEFAULT.clone());
        write(Settings.class, "lists", new String[Features.LIST_COUNT][0]);
        write(Settings.class, "checked", Features.CHECK_DEFAULT.clone());
        write(Settings.class, "paused", false);
    }

    /** Restore only the feature switches and failure flags, leaving choices and other settings alone. */
    public static void resetFlags() {
        Arrays.fill((boolean[]) read(Guard.class, "FAILED"), false);
        replace(Features.DEFAULT_ON.clone());
    }

    /** Install the exact array, including a short one to exercise a failing feature. */
    public static void replace(boolean[] values) {
        write(Settings.class, "enabled", values);
    }

    /** All defaults except for the feature under test. */
    public static void defaultsWithOff(int feature) {
        boolean[] values = Features.DEFAULT_ON.clone();
        values[feature] = false;
        replace(values);
    }

    /** Make reading this feature fail without changing the switches before it. */
    public static void truncateAt(int feature) {
        replace(Arrays.copyOf(Features.DEFAULT_ON, feature));
    }

    /** Sets [feature]'s switch to [on], the others as they are. */
    public static void set(int feature, boolean on) {
        boolean[] values = ((boolean[]) read(Settings.class, "enabled")).clone();
        values[feature] = on;
        replace(values);
    }

    /** Pauses ViolaTV or carries on, the switches as they are. */
    public static void pause(boolean on) {
        write(Settings.class, "paused", on);
    }

    /** [feature] as if self-repair never stopped it. */
    public static void unfail(int feature) {
        ((boolean[]) read(Guard.class, "FAILED"))[feature] = false;
        ((String[]) read(Guard.class, "ERROR"))[feature] = null;
    }

    /** Ticks [check] or not, the others as they are. */
    public static void tick(int check, boolean on) {
        boolean[] values = ((boolean[]) read(Settings.class, "checked")).clone();
        values[check] = on;
        write(Settings.class, "checked", values);
    }

    /** Sets [choice] to [value], the others as they are. */
    public static void choose(int choice, String value) {
        String[] values = ((String[]) read(Settings.class, "chosen")).clone();
        values[choice] = value;
        write(Settings.class, "chosen", values);
    }

    /** Keeps [words] in [list], the others as they are; a new array, as saving a list from the settings makes. */
    public static void list(int list, String... words) {
        String[][] values = ((String[][]) read(Settings.class, "lists")).clone();
        values[list] = words.clone();
        write(Settings.class, "lists", values);
    }
}
