package app.variablenine.archive.core;

/** Lets tests in other packages switch things off, as somebody does in the settings. */
public final class SwitchesTesting {

    private SwitchesTesting() {
    }

    public static void off(Switches.Switch... which) {
        for (Switches.Switch one : which) Switches.set(one, false);
    }

    /** As in an app in which nothing was ever switched: everything is on. */
    public static void restore() {
        Switches.forget();
    }
}
