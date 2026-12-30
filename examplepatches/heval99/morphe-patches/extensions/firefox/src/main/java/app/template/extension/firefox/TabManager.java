package app.template.extension.firefox;

import org.mozilla.fenix.tabstray.controller.DefaultTabManagerController;

import java.lang.ref.WeakReference;

/** The open tab manager's controller, for the taps we add. Only kept weakly. All calls come from the main thread. */
public final class TabManager {
    private static WeakReference<DefaultTabManagerController> controller = new WeakReference<>(null);

    private TabManager() {
    }

    /** The tab manager is being opened. */
    public static void opened(DefaultTabManagerController opened) {
        controller = new WeakReference<>(opened);
    }

    /** Null when the tab manager is gone. */
    static DefaultTabManagerController controller() {
        return controller.get();
    }
}
