package app.template.extension.brave;

/**
 * The one mapping of a tab's browser controls constraints, shared by "Keep toolbar visible" and
 * "Fullscreen mode". The patched TabBrowserControlsConstraintsHelper.getConstraints() hands every value it
 * returns to {@link #mapConstraints(int)}. Values are Chromium's BrowserControlsState.
 */
public final class BrowserControls {
    static final int SHOWN = 1;
    static final int HIDDEN = 2;
    static final int BOTH = 3;

    private static volatile boolean keepVisible;
    private static volatile boolean hidden;
    private static volatile boolean fullscreen;

    private BrowserControls() { }

    /** Called from the patched Application.onCreate by "Keep toolbar visible". */
    public static void enableKeepToolbarVisible() {
        keepVisible = true;
    }

    /** Fullscreen mode is on, also while the toolbars are peeking. */
    static void setFullscreen(boolean value) {
        fullscreen = value;
    }

    /**
     * Whether a focused text box on the page pins the toolbars, as it does in stock. Not in fullscreen mode (#316);
     * the other reasons to pin them (a dangerous page, an error page, loading) stay.
     */
    public static boolean pinsForTextBox(boolean focused) {
        return focused && !fullscreen;
    }

    /** Fullscreen mode is on and the toolbars are not peeking. */
    static void setHidden(boolean value) {
        hidden = value;
    }

    /**
     * BOTH (the toolbars hide and show while scrolling) becomes HIDDEN while fullscreen mode hides them, else
     * SHOWN when "Keep toolbar visible" is applied. SHOWN and HIDDEN (new tab page, loading, address bar focus,
     * video fullscreen and the like) are never changed.
     */
    public static int mapConstraints(int constraints) {
        if (constraints != BOTH) return constraints;
        if (hidden) return HIDDEN;
        if (keepVisible) return SHOWN;
        return constraints;
    }
}
