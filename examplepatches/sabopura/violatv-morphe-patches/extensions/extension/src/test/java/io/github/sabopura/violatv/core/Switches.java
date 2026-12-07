package io.github.sabopura.violatv.core;

import java.lang.reflect.Field;
import java.util.Arrays;

/** For tests: every feature back to its default and unfailed, and one feature's switch set. */
public final class Switches {
    private Switches() {
    }

    /** Defaults for every switch, no failures, default choices and checks, and empty lists. */
    public static void reset() {
        Arrays.fill((boolean[]) read(Guard.class, "FAILED"), false);
        Arrays.fill((String[]) read(Guard.class, "ERROR"), null);
        write(Settings.class, "enabled", Features.DEFAULT_ON.clone());
        write(Settings.class, "chosen", Features.CHOICE_DEFAULT.clone());
        write(Settings.class, "lists", new String[Features.LIST_COUNT][0]);
        write(Settings.class, "checked", Features.CHECK_DEFAULT.clone());
        write(Settings.class, "paused", false);
    }

    /** Sets [feature]'s switch to [on], the others as they are. */
    public static void set(int feature, boolean on) {
        boolean[] values = ((boolean[]) read(Settings.class, "enabled")).clone();
        values[feature] = on;
        write(Settings.class, "enabled", values);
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

    private static Object read(Class<?> owner, String name) {
        try {
            Field field = owner.getDeclaredField(name);
            field.setAccessible(true);
            return field.get(null);
        } catch (ReflectiveOperationException missing) {
            throw new AssertionError(missing);
        }
    }

    private static void write(Class<?> owner, String name, Object value) {
        try {
            Field field = owner.getDeclaredField(name);
            field.setAccessible(true);
            field.set(null, value);
        } catch (ReflectiveOperationException missing) {
            throw new AssertionError(missing);
        }
    }
}
