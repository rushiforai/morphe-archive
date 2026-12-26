package app.noam.extension.bump;

/**
 * What Bump tells friends about you being around: that the app is open (see {@link Presence}), that a chat is on
 * screen, and what you're doing in a chat (typing with the text, recording, picking media). With Ghost mode on (the
 * button under the map's notifications bell), none of it goes out.
 */
public final class Ghost {
    static final String KEY = "hide_online";
    private static final String CANT_HIDE = "Ghost mode can't hide that you're online in this Bump version.";

    private Ghost() {
    }

    /** True when the core must not be told the app is in use. */
    public static boolean hidden() {
        return Utils.getBoolean(KEY, false);
    }

    /** Right before the core hears that the app was opened, which is when it starts telling friends. */
    public static void opening() {
        if (!hidden() || Presence.hide(true)) return;
        Utils.toast(CANT_HIDE);
    }

    /** The button: saves the choice and says what it does right away. */
    static void set(boolean on) {
        Utils.setBoolean(KEY, on);
        // Finding the upload takes a moment the first time.
        new Thread(() -> {
            boolean worked = Presence.hide(on);
            if (on) Utils.toast(worked ? "Ghost mode on" : CANT_HIDE);
            else Utils.toast("Ghost mode off. You show as online the next time you open Bump.");
        }, "NoamGhost").start();
    }

    /** The app is in use: skipped when hidden. */
    public static boolean skipActive() {
        return hidden();
    }

    /** The patch puts the class name of Bump's "set my chat activity" command here. */
    static String activityCommand() {
        return "";
    }

    /** The patch puts Bump's "no activity" command here as "class field". */
    static String noActivityField() {
        return "";
    }

    private static Object noActivity;

    /** A command for a chat; a "set my chat activity" one becomes Bump's own "no activity" when hidden. */
    public static Object chatCommand(Object command) {
        if (command == null || !hidden() || !command.getClass().getName().equals(activityCommand())) return command;
        try {
            if (noActivity == null) {
                String[] field = noActivityField().split(" ");
                java.lang.reflect.Field found = Class.forName(field[0], true, command.getClass().getClassLoader())
                    .getDeclaredField(field[1]);
                found.setAccessible(true);
                noActivity = found.get(null);
            }
        } catch (ReflectiveOperationException | RuntimeException e) {
            return command;
        }
        return noActivity;
    }

    /** What the core is told about a chat being on screen. */
    public static boolean chatVisible(boolean visible) {
        return visible && !hidden();
    }
}
