package app.southstar21.extension.x;

import android.app.Activity;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import java.lang.ref.WeakReference;

import app.southstar21.extension.shared.bar.BarKit;
import app.southstar21.extension.shared.community.ThemeLinks;
import app.southstar21.extension.shared.menu.PatchesMenu;
import app.southstar21.extension.x.navbar.NavBar;
import app.southstar21.extension.x.navbar.XApp;
import app.southstar21.extension.x.settings.CardGuard;

/** Shared entry point, called from the main activity's onCreate by the shared extension patch. */
@SuppressWarnings("unused")
public final class XHooks {
    public static final String TAG = "southstar21";

    private static WeakReference<Activity> activity = new WeakReference<>(null);

    private XHooks() {
    }

    public static void onMainActivityCreate(Activity created) {
        try {
            activity = new WeakReference<>(created);
            if (!NavBar.isIncluded()) return;
            BarKit.init(created, XApp.INSTANCE);
            ThemeLinks.follow(created, (page, id) -> PatchesMenu.openTheme(page, XApp.MENU, id));
            NavBar.start(created, CardGuard.start(created));
            // The menu again, where it was before it restarted X, once X's page is up. Nothing here may ask for the
            // window's views: X only leaves its splash theme after this, and the window would keep that one's title.
            new Handler(Looper.getMainLooper()).post(() -> Safe.hook("Opening the settings again",
                    () -> PatchesMenu.afterRestart(created, XApp.MENU)));
        } catch (Throwable t) {
            // Never take the app down over a patch.
            Log.e(TAG, "Main activity hook failed", t);
        }
    }

    /** The main activity, or null while there's none. */
    public static Activity activity() {
        Activity now = activity.get();
        return now == null || now.isFinishing() || now.isDestroyed() ? null : now;
    }
}
