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

    private BrowserControls() { }

    /** Called from the patched Application.onCreate by "Keep toolbar visible". */
    public static void enableKeepToolbarVisible() {
        keepVisible = true;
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
