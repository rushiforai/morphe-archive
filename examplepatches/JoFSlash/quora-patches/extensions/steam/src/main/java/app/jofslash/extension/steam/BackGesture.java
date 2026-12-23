package app.jofslash.extension.steam;

import android.app.Activity;
import android.graphics.Rect;
import android.view.View;
import android.view.ViewGroup;
import android.webkit.WebView;

/**
 * Android's back gesture. The app's own screens (settings, chat and so on) still handle it themselves;
 * this is called only when none of them did, where the app would close and start over from its first
 * page the next time.
 */
@SuppressWarnings("unused")
public final class BackGesture {
    private BackGesture() {
    }

    /** In place of the app's own handling, which closes it. */
    public static void onBack(Activity activity) {
        try {
            WebView page = topPage(activity.getWindow().getDecorView());
            if (page != null && page.canGoBack()) {
                // What the back arrow at the top left does on a store or community page.
                page.goBack();
                return;
            }
            // Nothing to go back to: leave the app the way Home does, so it opens where it was.
            if (activity.moveTaskToBack(true)) return;
        } catch (Throwable t) {
            Pages.error("Back gesture", t);
        }
        // As the app does without the patch.
        activity.finish();
    }

    /** The page on screen: the topmost WebView that is shown, or null. Later children are drawn on top. */
    private static WebView topPage(View view) {
        if (!view.isShown()) return null;
        if (view instanceof WebView) {
            Rect visible = new Rect();
            return view.getGlobalVisibleRect(visible) && !visible.isEmpty() ? (WebView) view : null;
        }
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = group.getChildCount() - 1; i >= 0; i--) {
                WebView page = topPage(group.getChildAt(i));
                if (page != null) return page;
            }
        }
        return null;
    }
}
