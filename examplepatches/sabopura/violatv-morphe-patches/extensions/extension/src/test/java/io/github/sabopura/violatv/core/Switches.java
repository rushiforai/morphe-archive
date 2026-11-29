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
