package app.ayham.extension.music.features;

import android.view.View;

/**
 * Patched in for every View.setSystemUiVisibility call in YT (public: YT's classes call it). YT hides
 * the navigation bar (back, home, recents) on its landscape player through these old flags; it is
 * never hidden here, so the flags that hide it are always left out. Everything else (the status bar,
 * immersive) goes as YT asked. A bar that never comes and goes also never makes the page lay itself
 * out again (its logo and avatar jumped when it did).
 */
@SuppressWarnings("deprecation")
public final class SystemBars {
    static final int HIDING = View.SYSTEM_UI_FLAG_HIDE_NAVIGATION | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION;

    private SystemBars() {}

    public static void systemUi(View v, int flags) {
        v.setSystemUiVisibility(flags & ~HIDING);
    }

    private static int wrapperId;

    /**
     * Patched in for every setPadding call in YT. YT pads its main_layout_wrapper by the navigation
     * bar's width and drops that padding while its player is up (stock hides the bar then). The bar
     * stays here, so that padding never goes below the bar: the home page keeps its width (it widened
     * under the bar and laid itself out again at each open and minimize: its covers flickered).
     */
    public static void padding(View v, int l, int t, int r, int b) {
        if (wrapperId == 0) wrapperId = v.getResources().getIdentifier("main_layout_wrapper", "id", v.getContext().getPackageName());
        if (wrapperId != 0 && v.getId() == wrapperId) {
            android.view.WindowInsets wi = v.getRootWindowInsets();
            if (wi != null) {
                // (WindowInsets.Type is API 30; before it the system window insets are the bars')
                int nl, nr, nb;
                if (android.os.Build.VERSION.SDK_INT >= 30) {
                    android.graphics.Insets n = wi.getInsets(android.view.WindowInsets.Type.navigationBars());
                    nl = n.left;
                    nr = n.right;
                    nb = n.bottom;
                } else {
                    nl = wi.getSystemWindowInsetLeft();
                    nr = wi.getSystemWindowInsetRight();
                    nb = wi.getSystemWindowInsetBottom();
                }
                if (nb == 0) {
                    l = Math.max(l, nl);
                    r = Math.max(r, nr);
                }
            }
        }
        v.setPadding(l, t, r, b);
    }
}
