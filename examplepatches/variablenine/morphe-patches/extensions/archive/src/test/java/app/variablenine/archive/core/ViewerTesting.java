package app.variablenine.archive.core;

/** Lets tests in other packages say whether the app shows mature content. */
public final class ViewerTesting {

    private ViewerTesting() {
    }

    /** The app says so, every time it is asked. */
    public static void mature(final boolean shown) {
        Viewer.reset();
        Viewer.setting = new Viewer.Setting() {
            @Override
            public boolean mature() {
                return shown;
            }
        };
    }

    /** As in an app that never said where its settings are kept: there is nobody to ask. */
    public static void restore() {
        Viewer.reset();
    }
}
