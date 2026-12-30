package app.southstar21.extension.shared.bar;

import android.app.Activity;
import android.os.SystemClock;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.Map;

import app.southstar21.extension.shared.settings.Dims;
import app.southstar21.extension.shared.settings.Fluid;
import app.southstar21.extension.shared.settings.Tr;

/** What an app's settings menu shows of the bar: a live preview, the choice of style and the garages. */
public final class BarMenu {
    /** The styles, in the order they are offered. */
    public static final int SOLID = 0, GLASS = 1, EXPRESSIVE = 2;
    /** Their names, through {@link Tr#t}. */
    public static final String[] STYLES = {"Solid", "Liquid Glass", "Material 3 Expressive"};
    /** A good height for {@link #stage}, in dp. */
    public static final int STAGE_DP = 184;
    private static final int TILE_DP = 74;

    private BarMenu() {
    }

    // region The style

    /** The style that is picked. */
    public static int style() {
        return !BarSettings.SOLID.get() ? GLASS : BarSettings.EXPRESSIVE.get() ? EXPRESSIVE : SOLID;
    }

    /** Picks one; the live bar follows at once. */
    public static void pick(int style) {
        BarSettings.pickStyle(style != GLASS, style == EXPRESSIVE);
    }

    /**
     * The three styles as small real bars with their names, each as it is set up now. A tap picks one.
     *
     * @param picked runs after a tap picked another
     */
    public static View choice(Activity activity, Runnable picked) {
        Fluid.Palette pal = BarKit.palette(activity);
        float density = activity.getResources().getDisplayMetrics().density;
        LinearLayout row = new LinearLayout(activity);
        GarageTile[] tiles = new GarageTile[STYLES.length];
        TextView[] names = new TextView[STYLES.length];
        Runnable show = () -> {
            int now = style();
            for (int i = 0; i < tiles.length; i++) {
                tiles[i].ring(i == now);
                ((View) tiles[i].getParent()).setSelected(i == now);
                names[i].setTextColor(i == now ? pal.accentInk : pal.text);
                names[i].setTypeface(i == now ? Fluid.BOLD : Fluid.MEDIUM);
            }
        };
        for (int i = 0; i < STYLES.length; i++) {
            int style = i;
            LinearLayout one = new LinearLayout(activity);
            one.setOrientation(LinearLayout.VERTICAL);
            GarageKind kind = GarageKind.of(i);
            tiles[i] = new GarageTile(activity, pal, kind, kind.stored());
            StylePicture.detailed(tiles[i]::setPicture);
            one.addView(tiles[i], new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, Dims.dp(density, TILE_DP)));
            names[i] = Fluid.text(activity, STYLES[i], 13, pal.text, Fluid.MEDIUM);
            names[i].setGravity(Gravity.CENTER);
            LinearLayout.LayoutParams nameLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);
            nameLp.topMargin = Dims.dp(density, 4);
            one.addView(names[i], nameLp);
            one.setContentDescription(Tr.t(STYLES[i]));
            one.setOnClickListener(v -> {
                if (style() == style) return;
                Garage.tick(v);
                pick(style);
                show.run();
                if (picked != null) picked.run();
            });
            Fluid.press(one);
            row.addView(one, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        }
        show.run();
        return row;
    }

    // endregion

    // region Previews

    /**
     * The bar as it is set now over a picture: the real one, which answers taps and drags and follows
     * the settings by itself. {@link #STAGE_DP} high, as wide as the page.
     */
    public static View stage(Activity activity, boolean dark) {
        return new BarStage(activity, dark);
    }

    /** A page with previews starts to slide in and takes this long: their first frames wait for it. */
    public static void pageSlides(long millis) {
        BarStage.slideEndsAt = SystemClock.uptimeMillis() + millis;
    }

    /**
     * The menu covers the app ({@code menuRoot} is a view of its window) or no longer does: the live
     * bar stops following a page nobody sees. A window that goes away without a word counts as gone.
     */
    public static void covers(View menuRoot, boolean covers) {
        COVERING.remove(menuRoot);
        if (!covers || menuRoot.isAttachedToWindow()) {
            BarController.pauseReal(menuRoot, covers);
            return;
        }
        // Said as its window was made: it counts once it is on it.
        COVERING.add(menuRoot);
        menuRoot.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
            @Override
            public void onViewAttachedToWindow(View v) {
                v.removeOnAttachStateChangeListener(this);
                if (COVERING.remove(v)) BarController.pauseReal(v, true);
            }

            @Override
            public void onViewDetachedFromWindow(View v) {
            }
        });
    }

    /** Menus that cover the app as soon as their window is there. */
    private static final java.util.Set<View> COVERING =
            java.util.Collections.newSetFromMap(new java.util.WeakHashMap<>());

    // endregion

    // region The garages

    /** Opens the garage of the bar's style; for the solid bar the same thing with its own few settings, no looks. */
    public static void openGarage(Activity activity, View from, Runnable onClose) {
        openGarage(activity, from, garage(style()), onClose);
    }

    /**
     * Opens a garage: one of the kit's ({@link #garage}) or an app's own.
     *
     * @param from    the card it grows out of ({@link #garageCard}, {@link #stage}), or null
     * @param onClose runs once it has closed, or null
     */
    public static void openGarage(Activity activity, View from, GarageSource source, Runnable onClose) {
        if (from instanceof BarStage && ((BarStage) from).preview() != null) ((BarStage) from).preview().carryOut();
        Garage.open(activity, from, source, null, onClose);
    }

    /** The kit's garage for {@link #SOLID}, {@link #GLASS} or {@link #EXPRESSIVE}. */
    public static GarageSource garage(int style) {
        return GarageKind.of(style);
    }

    /** Opens the garage a setting is in, on that setting, e.g. from a search. */
    public static void openGarageAt(Activity activity, Setting setting, Runnable onClose) {
        GarageKind kind = GarageKind.expressiveSettings().contains(setting) ? GarageKind.EXPRESSIVE
                : style() == SOLID && BarSettings.solidLook().contains(setting) ? GarageKind.SOLID : GarageKind.GLASS;
        Garage.open(activity, null, kind, setting, onClose);
    }

    /** What a garage's look is called now (a ready-made one's name, a saved one's, or that it's a mix), translated. */
    public static String lookName(GarageSource source) {
        return source.nameOf(source.stored());
    }

    /**
     * The card that opens a garage and that it grows out of: the bar as it is on a small stage, the
     * garage's name and its look's. As wide as the page.
     *
     * @param refresh runs once the garage has closed: make a new card, the look may be another one
     */
    public static View garageCard(Activity activity, GarageSource source, Runnable refresh) {
        return new GarageCard(activity, source, refresh);
    }

    // endregion
}
