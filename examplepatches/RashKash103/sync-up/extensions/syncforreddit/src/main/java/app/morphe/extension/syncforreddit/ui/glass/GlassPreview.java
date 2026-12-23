package app.morphe.extension.syncforreddit.ui.glass;

import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.InsetDrawable;
import android.view.View;
import android.widget.RelativeLayout;
import android.widget.TextView;

import java.lang.reflect.Field;
import java.util.Map;
import java.util.WeakHashMap;

import app.morphe.extension.syncforreddit.settings.SyncUpSettings;

import app.morphe.extension.shared.Logger;

/**
 * Draws one of Sync's preview mock screens as the Glass style would: the wash behind it, each
 * post as a pane of glass with the light edge, and the bottom bar floating as a pill. Sync has
 * colored it in Glass's colors by then, so the text, links, and icons are already right.
 */
final class GlassPreview {
    private GlassPreview() {}

    private static final String[] CARDS = {"contentOne", "contentTwo", "contentThree"};

    static void glaze(View screen, boolean dark) {
        float density = screen.getResources().getDisplayMetrics().density;
        int background;
        int accent;
        try {
            background = gb.i.Q(dark);
            // Asked afresh, since a color just picked may not have reached GlassConfig yet.
            int wash = app.morphe.extension.syncforreddit.ui.theme.ThemeColours.wash();
            accent = wash != 0 ? wash : gb.i.r(dark);
        } catch (Throwable ex) {
            Logger.printInfo(() -> "glass: could not read the preview's colors: " + ex);
            return;
        }
        screen.setBackground(new Aurora(background, accent, dark));
        int fill = GlassLook.fillColor(dark);
        int edge = GlassLook.edgeColor(dark);
        // The preview is about half the size of the real screen, and so are its corners.
        float corner = GlassConfig.cornerDp * density * 0.5f;
        for (String name : CARDS) {
            View card = field(screen, name);
            if (card == null) continue;
            card.setBackground(pane(fill, edge, corner, density));
        }
        View bar = field(screen, "bottomNav");
        if (bar != null) {
            int side = Math.round(6 * density);
            int below = Math.round(3 * density);
            bar.setBackground(new InsetDrawable(pane(fill, edge, 999 * density, density),
                    side, below, side, below));
        }
        View fab = field(screen, "fab");
        if (fab != null) {
            View toolbar = field(screen, "toolbar");
            int ink = toolbar instanceof TextView
                    ? ((TextView) toolbar).getCurrentTextColor() : (dark ? Color.WHITE : Color.BLACK);
            button(fab, bar, fill, edge, ink, density);
        }
    }

    /** What the button's and the bar's layouts were before they were moved, to start from. */
    private static final Map<View, RelativeLayout.LayoutParams> fabWas = new app.morphe.extension.syncforreddit.ui.ScreenMap<>();
    private static final Map<View, RelativeLayout.LayoutParams> barWas = new app.morphe.extension.syncforreddit.ui.ScreenMap<>();
    private static final Map<View, Integer> barPaddingWas = new app.morphe.extension.syncforreddit.ui.ScreenMap<>();

    /**
     * The floating button as Glass draws it: a circle of the same glass as the bar, where Sync's
     * preview fills it with the accent. With the floating bar on, it stands beside the bar at the
     * bar's height, or sits inside the pill's end where it is joined to it.
     */
    private static void button(View fab, View bar, int fill, int edge, int ink, float density) {
        // Two panes hide the bar and move the button themselves; only its look is ours there.
        // Beside the bar it casts the bar's shadow, as the real one does. Joined, it is raised
        // just above the bar so it is drawn over it, and casts nothing.
        float lift = -1;
        boolean shaded = true;
        boolean laidOut = bar != null && bar.getVisibility() == View.VISIBLE
                && fab.getLayoutParams() instanceof RelativeLayout.LayoutParams
                && bar.getLayoutParams() instanceof RelativeLayout.LayoutParams;
        if (laidOut) {
            if (!fabWas.containsKey(fab)) {
                fabWas.put(fab, new RelativeLayout.LayoutParams(
                        (RelativeLayout.LayoutParams) fab.getLayoutParams()));
                barWas.put(bar, new RelativeLayout.LayoutParams(
                        (RelativeLayout.LayoutParams) bar.getLayoutParams()));
                barPaddingWas.put(bar, bar.getPaddingRight());
            }
            RelativeLayout.LayoutParams fabParams =
                    new RelativeLayout.LayoutParams(fabWas.get(fab));
            RelativeLayout.LayoutParams barParams =
                    new RelativeLayout.LayoutParams(barWas.get(bar));
            int barPadding = barPaddingWas.get(bar);
            boolean floating = SyncUpSettings.flag("sync_up_bar_floating", false);
            boolean beside = floating && SyncUpSettings.flag("sync_up_bar_beside", true);
            boolean joined = beside
                    && "joined".equals(SyncUpSettings.word("sync_up_bar_button", "beside"));
            int side = Math.round(6 * density);
            int below = Math.round(3 * density);
            int pill = barParams.height > 0 ? barParams.height - 2 * below
                    : bar.getHeight() - 2 * below;
            if (beside && pill > 0) {
                int pad = joined ? Math.round(3 * density) : 0;
                int size = pill - 2 * pad;
                fabParams.width = size;
                fabParams.height = size;
                fabParams.removeRule(RelativeLayout.ABOVE);
                fabParams.addRule(RelativeLayout.ALIGN_PARENT_BOTTOM);
                fabParams.addRule(RelativeLayout.ALIGN_PARENT_RIGHT);
                fabParams.bottomMargin = barParams.bottomMargin + below + pad;
                if (joined) {
                    fabParams.rightMargin = barParams.rightMargin + side + pad;
                    barPadding += size + pad;
                    lift = bar.getZ() + density;
                    shaded = false;
                } else {
                    fabParams.rightMargin = barParams.rightMargin + side;
                    barParams.rightMargin += size + Math.round(4 * density);
                    lift = bar.getZ();
                }
            }
            fab.setLayoutParams(fabParams);
            bar.setLayoutParams(barParams);
            bar.setPadding(bar.getPaddingLeft(), bar.getPaddingTop(), barPadding,
                    bar.getPaddingBottom());
            if (joined) {
                // A disc a little toward the icons' color, so it stands out of the bar it sits in.
                fill = toward(fill, ink, 0.12f);
                edge = 0;
            }
        }
        fab.setBackgroundTintList(null);
        fab.setBackground(pane(fill, edge, 999 * density, density));
        if (lift >= 0) {
            fab.setTranslationZ(0);
            fab.setElevation(lift);
            if (android.os.Build.VERSION.SDK_INT >= 28) {
                int shadow = shaded ? Color.BLACK : Color.TRANSPARENT;
                fab.setOutlineAmbientShadowColor(shadow);
                fab.setOutlineSpotShadowColor(shadow);
            }
        }
    }

    private static int toward(int color, int other, float share) {
        int r = Math.round(Color.red(color) + (Color.red(other) - Color.red(color)) * share);
        int g = Math.round(Color.green(color) + (Color.green(other) - Color.green(color)) * share);
        int b = Math.round(Color.blue(color) + (Color.blue(other) - Color.blue(color)) * share);
        return Color.argb(Color.alpha(color), r, g, b);
    }

    /** The rail, the post, and the comment a two-pane preview adds, drawn as glass. */
    static void glazeThread(View rail, View post, View comment, boolean dark) {
        float density = rail.getResources().getDisplayMetrics().density;
        int fill = GlassLook.fillColor(dark);
        int edge = GlassLook.edgeColor(dark);
        float corner = GlassConfig.cornerDp * density * 0.5f;
        post.setBackground(pane(fill, edge, corner, density));
        comment.setBackground(pane(fill, edge, corner, density));
        int side = Math.round(3 * density);
        rail.setBackground(new InsetDrawable(pane(fill, edge, 999 * density, density),
                side, side, side, side));
    }

    private static GradientDrawable pane(int fill, int edge, float corner, float density) {
        GradientDrawable pane = new GradientDrawable();
        pane.setColor(fill);
        pane.setCornerRadius(corner);
        if ((edge >>> 24) != 0) pane.setStroke(Math.max(1, Math.round(density * 0.75f)), edge);
        return pane;
    }

    private static View field(View screen, String name) {
        try {
            Field field = screen.getClass().getDeclaredField(name);
            field.setAccessible(true);
            Object value = field.get(screen);
            return value instanceof View ? (View) value : null;
        } catch (Throwable ex) {
            return null;
        }
    }
}
