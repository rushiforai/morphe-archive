package app.southstar21.extension.reddit;

import android.app.Activity;
import android.util.Log;

import app.southstar21.extension.reddit.bar.BarHooks;
import app.southstar21.extension.reddit.bar.RedditApp;
import app.southstar21.extension.reddit.bar.RedditPage;
import app.southstar21.extension.shared.bar.BarKit;
import app.southstar21.extension.shared.community.ThemeLinks;
import app.southstar21.extension.shared.menu.PatchesMenu;

/** What the patches call from Reddit's own code. None of it may take the app down. */
@SuppressWarnings("unused")
public final class RedditHooks {
    public static final String TAG = "southstar21";

    private RedditHooks() {
    }

    /** The main activity is being created; it has no views yet. */
    public static void onMainActivityCreate(Activity activity) {
        try {
            BarKit.init(activity, RedditApp.INSTANCE);
            SidebarRow.start(activity);
            BarHooks.decide(activity);
            RedditPage.follow(activity);
            ThemeLinks.follow(activity, (page, id) -> PatchesMenu.openTheme(page, RedditApp.MENU, id));
        } catch (Throwable t) {
            Log.e(TAG, "The start hook failed", t);
        }
    }
}
