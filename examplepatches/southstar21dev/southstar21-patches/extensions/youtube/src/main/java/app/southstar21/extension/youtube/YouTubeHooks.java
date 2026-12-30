package app.southstar21.extension.youtube;

import android.app.Activity;
import android.content.Intent;
import android.util.Log;

import app.southstar21.extension.shared.bar.BarKit;
import app.southstar21.extension.shared.community.ThemeLinks;
import app.southstar21.extension.shared.menu.PatchesMenu;
import app.southstar21.extension.youtube.bar.NavigationBarPatch;

/** Shared entry points, called from YouTube's activities by the shared extension patch. */
@SuppressWarnings("unused")
public final class YouTubeHooks {
    public static final String TAG = "southstar21";

    /** The action of the intent our row in YouTube's settings carries (see the shared extension patch). */
    private static final String OPEN_MENU = "app.southstar21.youtube.OPEN_MENU";

    private static boolean welcomed;

    private YouTubeHooks() {
    }

    /**
     * Called first thing in MainActivity.onCreate, before YouTube reads the flags its layout goes
     * by. Morphe Patches' own classes aren't ready yet at this point: nothing here may load them.
     */
    public static void onMainActivityCreate(Activity activity) {
        start("Settings", () -> BarKit.init(activity, YouTubeApp.INSTANCE));
        start("Navigation bar", () -> NavigationBarPatch.decide(activity));
    }

    /** Called when the main screen gets or loses focus: its views are there by then. */
    public static void onMainActivityWindowFocusChanged(Activity activity) {
        start("Navigation bar", () -> NavigationBarPatch.onMainActivityReady(activity));
        ThemeLinks.follow(activity, (page, id) -> PatchesMenu.openTheme(page, YouTubeApp.MENU, id));
        if (welcomed) return;
        welcomed = true;
        start("Settings menu", () -> PatchesMenu.afterRestart(activity, YouTubeApp.MENU));
    }

    /**
     * Called with every intent YouTube's settings screen starts. The row the patches added there
     * is one of them: it opens the menu, and null comes back so YouTube starts nothing.
     */
    public static Intent onSettingsStartActivity(Activity activity, Intent intent) {
        if (intent == null || !OPEN_MENU.equals(intent.getAction())) return intent;
        start("Settings menu", () -> PatchesMenu.open(activity, YouTubeApp.MENU, null));
        return null;
    }

    private static void start(String name, Runnable start) {
        try {
            start.run();
        } catch (Throwable t) {
            // Never take the app down over a patch.
            Log.e(TAG, name + " failed to start", t);
        }
    }
}
