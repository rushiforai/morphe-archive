package app.morphe.extension.syncforreddit.ui.nav;

import android.content.res.ColorStateList;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.graphics.drawable.ShapeDrawable;
import android.graphics.drawable.shapes.OvalShape;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;

import androidx.annotation.Nullable;

import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.syncforreddit.settings.SyncUpSettings;
import app.morphe.extension.syncforreddit.ui.fab.ExtraFabActions;

/**
 * The feed's floating button joined to the floating side bar, at its top below the avatar, the
 * way Material puts a rail's button, wherever there is a side bar (tablet mode) and <i>Floating
 * button in the side bar</i> is on. <i>How the button sits</i> is about the bottom bar alone.
 *
 * <p>Sync's button is not moved: it lives in the feed's own layout, which is clipped well short
 * of the side bar, and Sync's behaviors place and hide it there. It is left where it is, drawn
 * clear and taking no taps, and the side bar draws a part for it that hands each tap back to it,
 * with a part for each extra action chosen for it below. The side bar's buttons are moved down
 * to make room, and the side bar, fitted to what it holds, grows by as much.
 */
public final class RailButton {
    /** Whether the button is put in the side bar where there is one. Matches the patch. */
    static final String IN_THE_RAIL = "sync_up_bar_button_rail";

    /** What the part the side bar draws for the button is tagged with. */
    private static final String TAG = "sync-up-rail-button";

    /** Material's size for a rail's button. */
    private static final int SIZE_DP = 56;
    /** Kept in from the side bar's edges where it is narrower than Material's. */
    private static final int INSET_DP = 12;

    /** The side bar each button is drawn in, while it is. */
    private static final Map<View, View> railOf = new app.morphe.extension.syncforreddit.ui.ScreenMap<>();
    /** What each side bar's parts were drawn from, to draw them again when that changes. */
    private static final Map<View, String> builtFor = new app.morphe.extension.syncforreddit.ui.ScreenMap<>();
    /** The top margin each side bar's buttons had before they were moved down. */
    private static final Map<View, Integer> menuHad = new app.morphe.extension.syncforreddit.ui.ScreenMap<>();

    private RailButton() {}

    /** The inbox's own view, found by name. */
    private static int messages;

    /** Whether the button is drawn in the side bar, rather than where it stands. */
    public static boolean holds(View fab) {
        return fab != null && railOf.get(fab) != null;
    }

    /** Whether the reader has chosen the button in the side bar, read from the settings alone. */
    public static boolean chosen() {
        return FloatingBar.floating() && SyncUpSettings.flag(FloatingBar.BESIDE, true)
                && SyncUpSettings.flag(IN_THE_RAIL, true);
    }

    /** What the reader has chosen: the button in the side bar where there is one. */
    private static boolean wanted(View fab) {
        if (!FloatingBar.floating() || !SyncUpSettings.flag(FloatingBar.BESIDE, true)
                || !SyncUpSettings.flag(IN_THE_RAIL, true)) {
            return false;
        }
        if (!"PostsFab".equals(fab.getClass().getSimpleName())) return false;
        // The inbox stands in the feed's place under the same button, which Sync hides there,
        // so the side bar leaves it out while the inbox is showing, as a phone does.
        if (messages == 0) {
            messages = fab.getResources().getIdentifier(
                    "fragment_messages_str", "id", fab.getContext().getPackageName());
        }
        View inbox = messages == 0 ? null : fab.getRootView().findViewById(messages);
        if (inbox != null && inbox.isShown()) return false;
        try {
            com.laurencedawson.reddit_sync.singleton.SettingsSingleton.Settings settings =
                    com.laurencedawson.reddit_sync.singleton.SettingsSingleton.x();
            return settings == null || settings.mainFab;
        } catch (Throwable ex) {
            return true;
        }
    }

    /**
     * Called before every frame for each of Sync's floating buttons.
     *
     * @return Whether the frame may be drawn, which it may not while the side bar is laid out
     *         again.
     */
    static boolean settle(View fab) {
        try {
            View rail = fab.isAttachedToWindow() && wanted(fab)
                    ? FloatingBar.floatingRailIn(fab.getRootView()) : null;
            View had = railOf.get(fab);
            if (had != null && had != rail) {
                leave(fab, had);
            }
            if (!(rail instanceof FrameLayout)) {
                return had == null;
            }
            railOf.put(fab, rail);
            hide(fab);
            return dock((FrameLayout) rail, fab);
        } catch (Throwable ex) {
            Logger.printInfo(() -> "rail button: could not join the button to the side bar: " + ex);
            return true;
        }
    }

    /** Sync's button left where it is, drawn clear and taking no taps. */
    private static void hide(View fab) {
        if (fab.getAlpha() != 0f) fab.setAlpha(0f);
        if (fab.isClickable()) fab.setClickable(false);
        if (fab.isLongClickable()) fab.setLongClickable(false);
    }

    /** The button given back to the feed, and the side bar's buttons moved back up. */
    private static void leave(View fab, View rail) {
        railOf.remove(fab);
        fab.setAlpha(1f);
        fab.setClickable(true);
        fab.setLongClickable(true);
        if (!(rail instanceof ViewGroup)) return;
        ViewGroup group = (ViewGroup) rail;
        View dock = group.findViewWithTag(TAG);
        if (dock != null) group.removeView(dock);
        builtFor.remove(rail);
        ViewGroup menu = menuOf(group);
        Integer margin = menu == null ? null : menuHad.remove(menu);
        if (margin != null && menu.getLayoutParams() instanceof ViewGroup.MarginLayoutParams) {
            ViewGroup.MarginLayoutParams around =
                    (ViewGroup.MarginLayoutParams) menu.getLayoutParams();
            around.topMargin = margin;
            menu.setLayoutParams(around);
        }
        Logger.printDebug(() -> "rail button: the button is back in the feed");
    }

    /** @return The color Material fills a chosen button's pill with in this side bar, or 0. */
    private static int pillColor(ViewGroup menu) {
        long now = android.os.SystemClock.uptimeMillis();
        if (pillFrom.get() == menu && now - pillAt < 500) return pill;
        pill = readPillColor(menu);
        pillFrom = new java.lang.ref.WeakReference<>(menu);
        pillAt = now;
        return pill;
    }

    /** The last pill color read, which side bar it was read from, and when: read twice a second. */
    private static int pill;
    private static java.lang.ref.WeakReference<View> pillFrom = new java.lang.ref.WeakReference<>(null);
    private static long pillAt;

    /** A button's pill drawing that is not hidden for marking its button wrongly. */
    @Nullable
    private static View visiblePill(View view, int id, int depth) {
        if (view.getId() == id && view.getBackground() != null
                && !BottomNavigationItems.pillHidden(view.getBackground())) {
            return view;
        }
        if (!(view instanceof ViewGroup) || depth < 0) return null;
        ViewGroup group = (ViewGroup) view;
        for (int at = 0; at < group.getChildCount(); at++) {
            View found = visiblePill(group.getChildAt(at), id, depth - 1);
            if (found != null) return found;
        }
        return null;
    }

    private static int readPillColor(ViewGroup menu) {
        int id = menu.getResources().getIdentifier("navigation_bar_item_active_indicator_view",
                "id", menu.getContext().getPackageName());
        View indicator = id == 0 ? null : visiblePill(menu, id, 3);
        if (indicator == null || indicator.getBackground() == null) return 0;
        android.graphics.drawable.Drawable drawn = indicator.getBackground();
        int wide = Math.max(1, indicator.getWidth()), tall = Math.max(1, indicator.getHeight());
        try {
            android.graphics.Bitmap bitmap = android.graphics.Bitmap.createBitmap(wide, tall,
                    android.graphics.Bitmap.Config.ARGB_8888);
            android.graphics.Rect was = new android.graphics.Rect(drawn.getBounds());
            drawn.setBounds(0, 0, wide, tall);
            drawn.draw(new android.graphics.Canvas(bitmap));
            drawn.setBounds(was);
            int color = bitmap.getPixel(wide / 2, tall / 2);
            bitmap.recycle();
            return android.graphics.Color.alpha(color) == 0 ? 0 : color;
        } catch (Throwable ex) {
            return 0;
        }
    }

    @Nullable
    private static ViewGroup menuOf(ViewGroup rail) {
        for (int at = 0; at < rail.getChildCount(); at++) {
            View child = rail.getChildAt(at);
            if (child instanceof ViewGroup
                    && child.getClass().getName().contains("NavigationRailMenuView")) {
                return (ViewGroup) child;
            }
        }
        return null;
    }

    /** The avatar Sync puts at the top of the side bar, if it is showing. */
    @Nullable
    private static View headerOf(ViewGroup rail, View menu) {
        for (int at = 0; at < rail.getChildCount(); at++) {
            View child = rail.getChildAt(at);
            if (child != menu && !TAG.equals(child.getTag())
                    && child.getVisibility() == View.VISIBLE) {
                return child;
            }
        }
        return null;
    }

    private static boolean dock(FrameLayout rail, View fab) {
        ViewGroup menu = menuOf(rail);
        if (menu == null || !(menu.getLayoutParams() instanceof ViewGroup.MarginLayoutParams)) {
            return true;
        }
        float density = rail.getResources().getDisplayMetrics().density;
        int ink;
        try {
            ink = gb.i.D();
        } catch (Throwable ex) {
            ink = 0xFF000000;
        }
        int size = Math.round(SIZE_DP * density);
        if (rail.getWidth() > 0) {
            size = Math.min(size, rail.getWidth() - 2 * Math.round(INSET_DP * density));
        }
        int icon = FloatingBar.iconIn(menu, 6);
        if (icon <= 0) icon = Math.round(24 * density);
        // Filled as the chosen button's pill is, as a rail's button is in Material, rather than
        // in a gray a shade off the side bar: in Expressive the button's own colors, elsewhere
        // the color Material fills the chosen pill with.
        int ground = app.morphe.extension.syncforreddit.ui.expressive.Bars.fabFill();
        if (ground != 0) {
            ink = app.morphe.extension.syncforreddit.ui.expressive.Bars.fabInk();
        } else {
            ground = pillColor(menu);
        }
        if (ground == 0) ground = (ink & 0x00FFFFFF) | 0x1F000000;
        // Each part takes as much height as one of Material's buttons, so every icon down the
        // side bar, in the column and below it, is the same distance from the next.
        int pitch = size;
        for (int at = 0; at < menu.getChildCount(); at++) {
            View item = menu.getChildAt(at);
            if (item.getVisibility() == View.VISIBLE && item.getHeight() > pitch) {
                pitch = item.getHeight();
            }
        }
        String key = ExtraFabActions.railKey(fab) + "/" + ink + "/" + ground + "/" + size + "/"
                + icon + "/" + pitch;

        View dock = rail.findViewWithTag(TAG);
        boolean changed = false;
        if (dock == null || !key.equals(builtFor.get(rail))) {
            if (dock != null) rail.removeView(dock);
            dock = build(rail, fab, size, pitch, icon, ink, ground);
            if (dock == null) return true;
            rail.addView(dock);
            builtFor.put(rail, key);
            changed = true;
            Logger.printDebug(() -> "rail button: drew the button in the side bar for " + key);
        }

        int gap = Math.round(FloatingBar.RAIL_GAP_DP * density);
        View header = headerOf(rail, menu);
        // Measured from the avatar's own picture, which its header holds with room below it.
        View avatar = header == null ? null : FloatingBar.avatarIn(header);
        // The avatar's center is one button's height above the first part's, as every icon down
        // the side bar is from the next.
        int top = header != null ? header.getTop() + (avatar == header ? header.getHeight() / 2
                : avatar.getTop() + avatar.getHeight() / 2) + pitch / 2
                : rail.getPaddingTop() + gap;
        FrameLayout.LayoutParams place = (FrameLayout.LayoutParams) dock.getLayoutParams();
        if (place.topMargin != top - rail.getPaddingTop()) {
            place.topMargin = top - rail.getPaddingTop();
            dock.setLayoutParams(place);
            changed = true;
        }

        int parts = ((ViewGroup) dock).getChildCount();
        ViewGroup.MarginLayoutParams around = (ViewGroup.MarginLayoutParams) menu.getLayoutParams();
        if (!menuHad.containsKey(menu)) menuHad.put(menu, around.topMargin);
        // The buttons begin where the column ends: the last part's icon is then one button's
        // height from the first button's, as each of the column's is from the next.
        int below = top + parts * pitch - rail.getPaddingTop();
        if (around.topMargin != below) {
            around.topMargin = below;
            menu.setLayoutParams(around);
            changed = true;
        }
        return !changed;
    }

    /**
     * One rounded column in the chosen pill's color, holding the button's own part and a part for
     * each of its extra actions.
     */
    @Nullable
    private static View build(FrameLayout rail, View fab, int size, int pitch, int icon, int ink,
            int fill) {
        ColorStateList tint = ColorStateList.valueOf(ink);
        List<View> parts = ExtraFabActions.partsForTheRail(fab, size, icon, tint);
        if (parts.isEmpty()) return null;
        LinearLayout column = new LinearLayout(rail.getContext());
        column.setTag(TAG);
        column.setOrientation(LinearLayout.VERTICAL);
        column.setGravity(Gravity.CENTER_HORIZONTAL);
        GradientDrawable ground = new GradientDrawable();
        ground.setColor(fill);
        ground.setCornerRadius(size / 2f);
        column.setBackground(ground);
        column.setLayoutParams(new FrameLayout.LayoutParams(size,
                ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.TOP | Gravity.CENTER_HORIZONTAL));
        ColorStateList pressed = ColorStateList.valueOf((ink & 0x00FFFFFF) | 0x33000000);
        int inset = Math.max(0, (pitch - size) / 2);
        for (View part : parts) {
            // The inset mask reports its insets as padding, which a background replaces the
            // view's own with; the icon's padding is what keeps it the size of the bar's icons.
            int left = part.getPaddingLeft(), up = part.getPaddingTop();
            int right = part.getPaddingRight(), down = part.getPaddingBottom();
            part.setBackground(new RippleDrawable(pressed, null, new android.graphics.drawable
                    .InsetDrawable(new ShapeDrawable(new OvalShape()), 0, inset, 0, inset)));
            part.setPadding(left, up, right, down);
            column.addView(part, new LinearLayout.LayoutParams(size, pitch));
        }
        return column;
    }
}
