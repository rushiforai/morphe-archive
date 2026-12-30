package app.morphe.extension.syncforreddit.ui.expressive;

import app.morphe.extension.syncforreddit.ui.Ids;
import android.app.Activity;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.view.View;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * The settings screens' toolbar once the page has scrolled under it, in Material's color for a
 * scrolled top app bar, the surface container. Sync paints that in a flat gray of its own in
 * three places, which stood out against the style's tinted surfaces: Sync's toolbar paints its
 * own background with a paint, the collapsing toolbar lays a scrim over it as the large title
 * collapses, and the coordinator draws a band under the status bar. Each is found by its type,
 * since the names are R8's, and given its color back with the style. A paint left in the page's
 * own color is the toolbar at rest and is left alone.
 */
final class AppBars {
    private AppBars() {}

    private static final String COLLAPSING = "collapsing_toolbar";
    private static final String TOOLBAR = "toolbar";

    /** The colors Sync gave each toolbar paint, to be given back. */
    private static final Map<android.graphics.Paint, Integer> paints = new WeakHashMap<>();

    /** The colors Sync gave each scrim, to be given back. */
    private static final Map<ColorDrawable, Integer> had = new WeakHashMap<>();
    private static final Map<Class<?>, List<Field>> fields = new HashMap<>();

    /** The navigation bar color Sync gave each settings window, to be given back. */
    private static final Map<android.view.Window, Integer> footers =
            new app.morphe.extension.syncforreddit.ui.ScreenMap<>();

    /** The second pane's own outline, given back where the style is off. */
    private static final Map<View, android.view.ViewOutlineProvider> panes =
            new app.morphe.extension.syncforreddit.ui.ScreenMap<>();

    static boolean nothingWorn() {
        return had.isEmpty() && paints.isEmpty() && footers.isEmpty() && panes.isEmpty();
    }

    /**
     * The post opened beside the feed as Material's side sheet: rounded 24dp at the two corners
     * facing the feed, where it was a square block ending flat above the navigation bar.
     */
    private static void secondPane(View root, boolean wanted, float density) {
        for (View pane : ExpressiveLook.all(root, "second_pane")) {
            if (!(pane instanceof android.view.ViewGroup)) continue;
            android.view.ViewGroup group = (android.view.ViewGroup) pane;
            if (group.getChildCount() == 0) continue;
            View inside = group.getChildAt(0);
            if (!wanted) {
                if (panes.containsKey(inside)) {
                    inside.setOutlineProvider(panes.remove(inside));
                    inside.setClipToOutline(false);
                }
                continue;
            }
            if (panes.containsKey(inside)) continue;
            panes.put(inside, inside.getOutlineProvider());
            float radius = 24 * density;
            inside.setOutlineProvider(new android.view.ViewOutlineProvider() {
                @Override
                public void getOutline(View of, android.graphics.Outline outline) {
                    // Wider than the pane by a corner, so only the two facing the feed round.
                    outline.setRoundRect(0, 0, of.getWidth() + Math.round(radius),
                            of.getHeight(), radius);
                }
            });
            inside.setClipToOutline(true);
        }
    }

    /**
     * The navigation bar in the page's own color wherever no bottom bar sits above it. Sync
     * paints it the bar's color on every screen, and a flat gray in the settings, so wherever the
     * bar is not drawn (the settings, the inbox, a thread) it read as a band cut off the foot of
     * the page. Where the bar is up, or the window draws under a clear navigation bar (the
     * floating bar), Sync's own color stands. The viewer keeps its backdrop.
     */
    /** Each message's last bottom margin that kept it in the bottom half of its screen. */
    private static final java.util.Map<View, Integer> saneMargins =
            new app.morphe.extension.syncforreddit.ui.ScreenMap<>();

    /**
     * Keeps Sync's messages at the foot of the screen. Before a message shows, Material works
     * its bottom margin out from the window's insets, and in Expressive it was handed a bottom
     * inset of about 1,440px on some starts: the margin went from 72 to 1514 and the message sat
     * at the top, over the header, with the floating button pushed up above it. Stock never
     * did. A margin that would lift the message past the middle of its screen is given back the
     * last one that did not.
     */
    private static void messagesAtTheFoot(View root) {
        for (View message : ExpressiveLook.all(root, "snackbar")) {
            if (!(message.getLayoutParams() instanceof android.view.ViewGroup.MarginLayoutParams)
                    || !(message.getParent() instanceof View)) {
                continue;
            }
            android.view.ViewGroup.MarginLayoutParams at =
                    (android.view.ViewGroup.MarginLayoutParams) message.getLayoutParams();
            int tall = ((View) message.getParent()).getHeight();
            if (tall <= 0) continue;
            if (at.bottomMargin <= tall / 2) {
                saneMargins.put(message, at.bottomMargin);
                continue;
            }
            Integer sane = saneMargins.get(message);
            if (sane == null) continue;
            at.bottomMargin = sane;
            message.setLayoutParams(at);
        }
    }

    private static void footer(Activity activity, View root, boolean on, boolean dark) {
        if (on) messagesAtTheFoot(root);
        android.view.Window window = activity.getWindow();
        if (window == null) return;
        boolean wanted = on && ExpressiveConfig.appBars
                && !Ids.className(activity).contains("Image");
        Integer was = footers.get(window);
        int has = window.getNavigationBarColor();
        int want = Colors.surface(dark) | 0xFF000000;
        // A clear navigation bar is the floating bar's, which keeps it clear on every frame.
        if ((has >>> 24) != 0xFF) {
            footers.remove(window);
            return;
        }
        View bar = wanted ? barUp(root) : null;
        if (bar != null) {
            // The bar's own color, not Sync's: Sync paints its bar the moment the system turns
            // dark or light, and colors the navigation bar from its own reading of the mode,
            // which lags a live switch, so a light strip stood under a dark bar until a restart.
            int color = bar.getBackground() instanceof android.graphics.drawable.ColorDrawable
                    ? ((android.graphics.drawable.ColorDrawable) bar.getBackground()).getColor() : 0;
            if ((color >>> 24) != 0xFF) {
                wanted = false;
            } else {
                want = color;
            }
        }
        if (!wanted) {
            if (was != null) {
                footers.remove(window);
                window.setNavigationBarColor(was);
            }
            return;
        }
        if (has == want) return;
        if (was == null) footers.put(window, has);
        window.setNavigationBarColor(want);
    }

    /** A bottom bar on the screen and not slid away, whose the navigation bar is, or null. */
    @androidx.annotation.Nullable
    private static View barUp(View view) {
        if (view.getVisibility() != View.VISIBLE) return null;
        if (Ids.className(view).equals("SyncBottomNavigationView")) {
            return view.isShown() && view.getTranslationY() < view.getHeight() / 2f ? view : null;
        }
        if (view instanceof android.view.ViewGroup) {
            android.view.ViewGroup group = (android.view.ViewGroup) view;
            for (int at = 0; at < group.getChildCount(); at++) {
                View found = barUp(group.getChildAt(at));
                if (found != null) return found;
            }
        }
        return null;
    }

    private static void toolbars(View root, boolean wanted, boolean dark) {
        int surface = Colors.surface(dark) & 0x00FFFFFF;
        int want = Colors.container(dark) & 0x00FFFFFF;
        for (View toolbar : ExpressiveLook.all(root, TOOLBAR)) {
            for (Field field : ExpressiveLook.paintsOf(toolbar.getClass())) {
                android.graphics.Paint paint;
                try {
                    paint = (android.graphics.Paint) field.get(toolbar);
                } catch (Throwable ex) {
                    continue;
                }
                if (paint == null) continue;
                if (!wanted) {
                    Integer was = paints.remove(paint);
                    if (was != null) {
                        paint.setColor(was);
                        toolbar.invalidate();
                    }
                    continue;
                }
                int has = paint.getColor() & 0x00FFFFFF;
                if (has == want || ExpressiveLook.near(has, surface)) continue;
                if (!paints.containsKey(paint)) paints.put(paint, paint.getColor());
                int alpha = paint.getAlpha();
                paint.setColor(want | 0xFF000000);
                paint.setAlpha(alpha);
                toolbar.invalidate();
            }
        }
    }

    static void dress(Activity activity, View root, boolean on, boolean dark) {
        boolean settings = Ids.className(activity).startsWith("Preferences")
                && ExpressiveConfig.settings;
        toolbars(root, on && settings, dark);
        footer(activity, root, on, dark);
        secondPane(root, on && ExpressiveConfig.panes,
                root.getResources().getDisplayMetrics().density);
        for (View collapsing : ExpressiveLook.all(root, COLLAPSING)) {
            for (Field field : drawablesOf(collapsing.getClass())) {
                Object value;
                try {
                    value = field.get(collapsing);
                } catch (Throwable ex) {
                    continue;
                }
                if (!(value instanceof ColorDrawable)) continue;
                ColorDrawable scrim = (ColorDrawable) value;
                if (!on || !settings) {
                    Integer was = had.remove(scrim);
                    if (was != null) scrim.setColor(was);
                    continue;
                }
                int want = Colors.container(dark);
                int has = scrim.getColor();
                if ((has & 0x00FFFFFF) == (want & 0x00FFFFFF)) continue;
                if (!had.containsKey(scrim)) had.put(scrim, has);
                // The scrim's own alpha is its fade, which setColor keeps.
                scrim.setColor(want);
                collapsing.invalidate();
            }
        }
    }

    private static List<Field> drawablesOf(Class<?> of) {
        List<Field> known = fields.get(of);
        if (known != null) return known;
        List<Field> found = new ArrayList<>();
        for (Class<?> type = of; type != null && type != View.class; type = type.getSuperclass()) {
            for (Field field : type.getDeclaredFields()) {
                if (field.getType() != Drawable.class) continue;
                field.setAccessible(true);
                found.add(field);
            }
        }
        fields.put(of, found);
        return found;
    }
}
