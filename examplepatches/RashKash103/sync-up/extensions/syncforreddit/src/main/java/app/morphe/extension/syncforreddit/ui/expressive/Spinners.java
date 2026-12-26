package app.morphe.extension.syncforreddit.ui.expressive;

import android.graphics.drawable.Drawable;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.ProgressBar;

import java.util.Map;
import java.util.WeakHashMap;

import app.morphe.extension.shared.Logger;

/**
 * Sync's spinners as Material 3 Expressive's loading indicator: pull to refresh's circle, and
 * the viewer's and the album's spinners. Where chosen, a download's ring in the viewer is wavy.
 */
final class Spinners {
    private Spinners() {}

    /** The pull-to-refresh layouts, whose one image is androidx's spinner circle. */
    private static final String[] REFRESHING = {
            "swipeRefresh", "fragment_comments_swipe_refresh_layout", "fragment_messages_str"};
    /** Material's spinners in the viewer and the album. */
    private static final String[] SPINNERS = {"ipb_indeterminate", "fragment_multi_image_progress",
            "dialog_fragment_image_preview_progress", "fragment_saved_progress",
            "abstract_radio_selection_dialog_bottom_sheet_progress_bar"};
    /** A web page's loading bar, a thin line across the top. */
    private static final String PAGE_LOADING = "webview_progressbar";
    /** The viewer's ring for a download's progress. */
    private static final String DOWNLOADING = "ipb_downloading";

    /** Each circle's own drawing, given back where the style is off. */
    private static final Map<ImageView, Drawable> circles = new app.morphe.extension.syncforreddit.ui.ScreenMap<>();
    /** What was laid over each of Material's spinners. */
    private static final Map<View, Drawable> over = new app.morphe.extension.syncforreddit.ui.ScreenMap<>();

    static boolean nothingWorn() {
        return circles.isEmpty() && over.isEmpty();
    }

    static void dress(View root, boolean on, boolean dark, float density) {
        for (String name : REFRESHING) {
            for (View layout : ExpressiveLook.all(root, name)) {
                if (!(layout instanceof ViewGroup)) continue;
                ViewGroup parts = (ViewGroup) layout;
                for (int at = 0; at < parts.getChildCount(); at++) {
                    View child = parts.getChildAt(at);
                    if (child instanceof ImageView) circle((ImageView) child, on, dark);
                }
            }
        }
        for (String name : SPINNERS) {
            for (View spinner : ExpressiveLook.all(root, name)) {
                lay(spinner, on, () -> new Loading(Colors.primaryContainer(dark),
                        Colors.onPrimaryContainer(dark)));
            }
        }
        for (View bar : ExpressiveLook.all(root, PAGE_LOADING)) {
            if (!(bar instanceof ProgressBar)) continue;
            tall(bar, on && ExpressiveConfig.wavy, density);
            lay(bar, on && ExpressiveConfig.wavy, () -> new WavyLine((ProgressBar) bar, density,
                    Colors.primary(dark), Colors.withAlpha(Colors.primary(dark), 0x40)));
        }
        boolean wavy = on && ExpressiveConfig.wavy;
        for (View ring : ExpressiveLook.all(root, DOWNLOADING)) {
            if (!(ring instanceof ProgressBar)) continue;
            lay(ring, wavy, () -> new WavyRing((ProgressBar) ring, density,
                    Colors.primary(true), Colors.withAlpha(0xFFFFFFFF, 0x40)));
        }
    }

    private static void circle(ImageView circle, boolean on, boolean dark) {
        Drawable now = circle.getDrawable();
        if (on) {
            if (now instanceof Loading) return;
            if (!circles.containsKey(circle)) circles.put(circle, now);
            circle.setImageDrawable(new Loading(Colors.primaryContainer(dark),
                    Colors.onPrimaryContainer(dark)));
        } else if (circles.containsKey(circle)) {
            circle.setImageDrawable(circles.remove(circle));
        }
    }

    /** A page's loading bar's own height, kept while it is tall enough for a wave. */
    private static final Map<View, Integer> heights =
            new app.morphe.extension.syncforreddit.ui.ScreenMap<>();

    private static void tall(View bar, boolean on, float density) {
        ViewGroup.LayoutParams at = bar.getLayoutParams();
        if (at == null) return;
        if (on) {
            int wanted = Math.round(8 * density);
            if (at.height == wanted) return;
            if (!heights.containsKey(bar)) heights.put(bar, at.height);
            at.height = wanted;
            bar.setLayoutParams(at);
        } else if (heights.containsKey(bar)) {
            at.height = heights.remove(bar);
            bar.setLayoutParams(at);
        }
    }

    /** A plain spinner's own tints, kept while ours is laid over it. */
    private static final Map<View, android.content.res.ColorStateList[]> tints =
            new app.morphe.extension.syncforreddit.ui.ScreenMap<>();

    /**
     * Hides or gives back a plain spinner's own drawing under the one laid over it. Material's
     * are cleared through their colors below; a framework one is made clear through its tints.
     */
    private static void showOwn(View spinner, boolean show) {
        if (!(spinner instanceof ProgressBar) || spinner instanceof
                com.google.android.material.progressindicator.BaseProgressIndicator) return;
        ProgressBar bar = (ProgressBar) spinner;
        if (show) {
            android.content.res.ColorStateList[] had = tints.remove(bar);
            if (had == null) return;
            bar.setIndeterminateTintList(had[0]);
            bar.setProgressTintList(had[1]);
            bar.setProgressBackgroundTintList(had[2]);
            return;
        }
        if (!tints.containsKey(bar)) {
            tints.put(bar, new android.content.res.ColorStateList[] {bar.getIndeterminateTintList(),
                    bar.getProgressTintList(), bar.getProgressBackgroundTintList()});
        }
        android.content.res.ColorStateList clear = android.content.res.ColorStateList.valueOf(0);
        bar.setIndeterminateTintList(clear);
        bar.setProgressTintList(clear);
        bar.setProgressBackgroundTintList(clear);
    }

    private interface Making {
        Drawable make();
    }

    /** Lays a drawing over one of Material's spinners, its own colors made clear, or takes it off. */
    private static void lay(View spinner, boolean on, Making making) {
        Drawable laid = over.get(spinner);
        if (!on) {
            if (laid != null) {
                spinner.getOverlay().remove(laid);
                over.remove(spinner);
                showOwn(spinner, true);
            }
            return;
        }
        if (laid == null) {
            laid = making.make();
            over.put(spinner, laid);
            spinner.getOverlay().add(laid);
            showOwn(spinner, false);
            try {
                if (spinner instanceof com.google.android.material.progressindicator
                        .BaseProgressIndicator) {
                    com.google.android.material.progressindicator.BaseProgressIndicator material =
                            (com.google.android.material.progressindicator.BaseProgressIndicator)
                                    spinner;
                    material.s(0);
                    material.u(0);
                }
            } catch (Throwable ex) {
                Logger.printInfo(() -> "expressive: could not clear a spinner's colors: " + ex);
            }
        }
        if (laid.getBounds().width() != spinner.getWidth()
                || laid.getBounds().height() != spinner.getHeight()) {
            laid.setBounds(0, 0, spinner.getWidth(), spinner.getHeight());
        }
    }
}
