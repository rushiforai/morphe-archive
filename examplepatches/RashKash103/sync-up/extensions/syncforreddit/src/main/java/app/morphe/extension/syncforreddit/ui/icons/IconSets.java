package app.morphe.extension.syncforreddit.ui.icons;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Application;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.res.ColorStateList;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.view.animation.OvershootInterpolator;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.preference.Preference;

import java.util.Map;
import java.util.WeakHashMap;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.syncforreddit.settings.SyncUpSettings;
import app.morphe.extension.syncforreddit.ui.Ids;
import app.morphe.extension.syncforreddit.ui.feedback.record.OnScreen;

/**
 * The icon set the app is drawn with.
 *
 * <p>Each icon of Sync's that a set replaces is a drawable naming a theme attribute, and each
 * set is a style giving those attributes its own drawings. Choosing a set applies its style to
 * every screen as it is made, straight after Sync has given the screen its theme, so a set is
 * changed while the app runs. Stock Sync is a set like the others, naming the drawings Sync
 * shipped, and it is what Sync's own themes carry, so a screen is never drawn without icons.
 */
public final class IconSets {
    /** The setting, and the row choosing it, which share the key. */
    private static final String KEY = "sync_up_icon_set";

    private static final String STOCK = "stock";

    /** The sets, by the name their style and drawables carry, and what each is called. */
    private static final String[][] SETS = {
            {STOCK, "Stock Sync"},
            {"tabler", "Tabler"},
            {"lucide", "Lucide"},
            {"phosphor", "Phosphor"},
            {"material", "Material Symbols"},
            {"mdi", "Material Design Icons"},
            {"heroicons", "Heroicons"},
            {"fluent", "Fluent"},
            {"bootstrap", "Bootstrap"},
            {"iconoir", "Iconoir"},
    };

    /** The icons a preview shows, the ones seen most: the bar, the toolbar, and a post. */
    private static final String[] PREVIEW = {
            "bottom_nav_outline_home_24", "ic_search_white_24dp",
            "bottom_nav_outline_mail_outline_24", "outline_arrow_upward_24",
            "outline_arrow_downward_24", "outline_bookmark_border_24", "comment_outline",
            "ic_share_white_24dp", "outline_more_vert_24", "outline_settings_24",
    };

    private IconSets() {}

    /** Every screen open, so a change of set reaches all of them. */
    private static final java.util.Set<Activity> open =
            java.util.Collections.newSetFromMap(new WeakHashMap<>());

    /** @return The set chosen, by name. */
    static String chosen() {
        String set = SyncUpSettings.word(KEY, STOCK);
        for (String[] known : SETS) {
            if (known[0].equals(set)) return set;
        }
        return STOCK;
    }

    private static String called(String set) {
        for (String[] known : SETS) {
            if (known[0].equals(set)) return known[1];
        }
        return "Stock Sync";
    }

    /** The screen opened last, whose theme carries the chosen set. */
    private static java.lang.ref.WeakReference<Activity> latest =
            new java.lang.ref.WeakReference<>(null);

    /**
     * Stands in for Sync's {@code Resources.getDrawable(id)}, which takes no theme: every icon
     * a set replaces names a theme attribute, and with no theme there is nothing to draw. The
     * theme of the screen opened last carries the set and Sync's colors, so it is borrowed.
     */
    public static android.graphics.drawable.Drawable unthemed(
            android.content.res.Resources resources, int id) {
        Activity screen = latest.get();
        if (screen != null) {
            try {
                return resources.getDrawable(id, screen.getTheme());
            } catch (Throwable ex) {
                Logger.printInfo(() -> "icons: could not draw " + id + " with a theme: " + ex);
            }
        }
        return resources.getDrawable(id);
    }

    /** Called as the app starts, before any screen exists. */
    public static void watch(Application app) {
        try {
            app.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
                @Override
                public void onActivityCreated(Activity activity, @Nullable Bundle saved) {
                    open.add(activity);
                    latest = new java.lang.ref.WeakReference<>(activity);
                    apply(activity);
                    popTheBar(activity);
                }

                @Override public void onActivityStarted(Activity activity) {}
                @Override public void onActivityResumed(Activity activity) {
                    latest = new java.lang.ref.WeakReference<>(activity);
                }
                @Override public void onActivityPaused(Activity activity) {}
                @Override public void onActivityStopped(Activity activity) {}
                @Override public void onActivitySaveInstanceState(Activity activity, Bundle out) {}
                @Override public void onActivityDestroyed(Activity activity) {
                    open.remove(activity);
                }
            });
        } catch (Throwable ex) {
            Logger.printInfo(() -> "icons: could not watch the screens: " + ex);
        }
    }

    /**
     * Gives a screen the chosen set. Stock Sync is applied too, though Sync's themes already
     * carry it, so a set chosen and then put back is put back on every screen.
     */
    static void apply(Context context) {
        try {
            int style = context.getResources().getIdentifier(
                    "SyncUpIcons." + chosen(), "style", context.getPackageName());
            if (style != 0) {
                context.getTheme().applyStyle(style, true);
            }
        } catch (Throwable ex) {
            Logger.printInfo(() -> "icons: could not apply the set: " + ex);
        }
    }

    /**
     * Called as Sync colors a vote arrow for a vote, or for none. Being activated is what draws
     * the arrow filled in, so a vote reads as one in every set.
     */
    public static void voted(View button, boolean voted) {
        if (button != null && button.isActivated() != voted) {
            button.setActivated(voted);
        }
    }

    private static final String POST_MENU =
            "com.laurencedawson.reddit_sync.ui.fragment_dialogs.bottom.PostMoreBottomSheetFragment";

    /**
     * Called as any of Sync's sheets starts. Sync's post menu says a saved post's row is
     * "Unsave" and draws the same outline it draws for Save, and draws the vote rows alike
     * whether voted or not, so each of the three is drawn filled where it is set, as the
     * buttons on the post are. The dropdown drawn in the sheet's place copies the rows' icons,
     * so it follows.
     */
    public static void sheetStarting(Object sheet) {
        if (sheet == null || !POST_MENU.equals(sheet.getClass().getName())) return;
        try {
            xa.d post = null;
            for (Class<?> type = sheet.getClass(); type != null && post == null;
                 type = type.getSuperclass()) {
                for (java.lang.reflect.Field field : type.getDeclaredFields()) {
                    if (xa.d.class.isAssignableFrom(field.getType())) {
                        field.setAccessible(true);
                        post = (xa.d) field.get(sheet);
                        if (post != null) break;
                    }
                }
            }
            if (post == null) return;
            fill(sheet, "mSave", post.K0(), "outline_bookmark_24");
            fill(sheet, "mUpvote", post.Z(), "sync_up_icon_on_ic_arrow_upward_white_24dp");
            fill(sheet, "mDownvote", post.W(), "sync_up_icon_on_ic_arrow_downward_white_24dp");
        } catch (Throwable ex) {
            Logger.printInfo(() -> "icons: could not fill the post menu: " + ex);
        }
    }

    private static void fill(Object sheet, String field, boolean set, String drawable)
            throws ReflectiveOperationException {
        if (!set) return;
        java.lang.reflect.Field held = sheet.getClass().getDeclaredField(field);
        held.setAccessible(true);
        Object row = held.get(sheet);
        if (!(row instanceof com.laurencedawson.reddit_sync.ui.views.core.MaterialRow)) return;
        com.laurencedawson.reddit_sync.ui.views.core.MaterialRow material =
                (com.laurencedawson.reddit_sync.ui.views.core.MaterialRow) row;
        int id = Ids.drawable(drawable);
        if (id != 0) material.d(id);
    }

    /** Called as each settings screen finishes loading its rows. */
    public static void settle(pa.d screen) {
        try {
            Preference row = screen.y(KEY);
            if (row == null) return;
            row.D0(called(chosen()));
            row.A0(tapped -> {
                // A style holding the set draws the row faded and turned off, and this answer is
                // asked all the same, so it asks the lock itself, as the font's row does.
                if (app.morphe.extension.syncforreddit.settings.StyleLocks.locked(KEY) != null) {
                    return true;
                }
                Activity activity = activityOf(tapped.k());
                if (activity != null) {
                    choose(activity, tapped);
                }
                return true;
            });
        } catch (Throwable ex) {
            Logger.printInfo(() -> "icons: could not settle the row: " + ex);
        }
    }

    /** Offers every set, each with a row of its icons, and applies the one picked. */
    private static void choose(Activity activity, Preference row) {
        float density = activity.getResources().getDisplayMetrics().density;
        int text = textColor(activity);
        String now = chosen();

        LinearLayout list = new LinearLayout(activity);
        list.setOrientation(LinearLayout.VERTICAL);
        int side = Math.round(20 * density);
        list.setPadding(side, Math.round(8 * density), side, 0);
        AlertDialog[] dialog = new AlertDialog[1];

        for (String[] set : SETS) {
            LinearLayout option = new LinearLayout(activity);
            option.setOrientation(LinearLayout.VERTICAL);
            int pad = Math.round(12 * density);
            option.setPadding(pad, pad, pad, pad);
            GradientDrawable shape = new GradientDrawable();
            shape.setCornerRadius(14 * density);
            boolean picked = set[0].equals(now);
            shape.setColor(picked ? (text & 0x00FFFFFF) | 0x1F000000 : 0);
            if (picked) {
                shape.setStroke(Math.max(1, Math.round(density * 1.5f)),
                        (text & 0x00FFFFFF) | 0x66000000);
            }
            option.setBackground(new android.graphics.drawable.RippleDrawable(
                    ColorStateList.valueOf((text & 0x00FFFFFF) | 0x22000000), shape, null));

            TextView name = new TextView(activity);
            name.setText(set[1]);
            name.setTextColor(text);
            name.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
            option.addView(name);

            LinearLayout icons = new LinearLayout(activity);
            icons.setOrientation(LinearLayout.HORIZONTAL);
            icons.setGravity(Gravity.CENTER_VERTICAL);
            icons.setPadding(0, Math.round(10 * density), 0, 0);
            int size = Math.round(22 * density);
            for (String icon : PREVIEW) {
                Drawable drawing = drawingOf(activity, set[0], icon);
                if (drawing == null) continue;
                ImageView view = new ImageView(activity);
                view.setImageDrawable(drawing);
                view.setImageTintList(ColorStateList.valueOf(text));
                icons.addView(view, new LinearLayout.LayoutParams(0, size, 1f));
            }
            option.addView(icons);

            option.setOnClickListener(tapped -> {
                SyncUpSettings.store().edit().putString(KEY, set[0]).apply();
                row.D0(set[1]);
                if (dialog[0] != null) dialog[0].dismiss();
                // Every open screen is made again with the set: the one in front at once, and
                // those behind it as each is next shown, so no restart is needed.
                for (Activity screen : new java.util.ArrayList<>(open)) {
                    if (screen != activity && !screen.isFinishing()) screen.recreate();
                }
                activity.recreate();
            });
            LinearLayout.LayoutParams gap = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            gap.bottomMargin = Math.round(6 * density);
            list.addView(option, gap);
        }

        ScrollView scrolling = new ScrollView(activity);
        scrolling.addView(list);
        dialog[0] = OnScreen.show(new AlertDialog.Builder(activity)
                .setTitle("Icon set")
                .setView(scrolling)
                .setNegativeButton("Cancel", null));
    }

    /** @return A set's own drawing of one of Sync's icons, whatever set is in use. */
    @Nullable
    private static Drawable drawingOf(Context context, String set, String icon) {
        String name = "sync_up_icon_" + set + "_" + icon;
        int id = Ids.drawable(name);
        if (id == 0) return null;
        try {
            Drawable drawing = context.getDrawable(id);
            return drawing == null ? null : drawing.mutate();
        } catch (Throwable ex) {
            return null;
        }
    }

    private static int textColor(Context context) {
        TypedValue value = new TypedValue();
        if (context.getTheme().resolveAttribute(android.R.attr.textColorPrimary, value, true)) {
            try {
                return value.resourceId != 0
                        ? context.getColorStateList(value.resourceId).getDefaultColor()
                        : value.data;
            } catch (Throwable ignored) {
                // Fall through.
            }
        }
        return 0xFF808080;
    }

    @Nullable
    private static Activity activityOf(Context context) {
        while (context instanceof ContextWrapper) {
            if (context instanceof Activity) return (Activity) context;
            context = ((ContextWrapper) context).getBaseContext();
        }
        return null;
    }

    // ------------------------------------------------------------------------------------------

    /** What each bar button last was: chosen or not. */
    private static final Map<View, Boolean> wasChosen = new app.morphe.extension.syncforreddit.ui.ScreenMap<>();

    /**
     * Has a bar button's icon pop as it is chosen: it shrinks and springs back, which is what
     * a chosen icon does on Android's own bars. It is the view that moves, so it works for every
     * set alike.
     */
    private static void popTheBar(Activity activity) {
        View decor = activity.getWindow() == null ? null : activity.getWindow().getDecorView();
        if (decor == null) return;
        decor.getViewTreeObserver().addOnPreDrawListener(new ViewTreeObserver.OnPreDrawListener() {
            private final String[] names = {"navigation", "navigation_rail"};
            private final View[] bars = new View[names.length];
            private long lookedAt;

            @Override
            public boolean onPreDraw() {
                try {
                    // Most screens have no bar, and looking for one goes through the whole
                    // window, so one not there is looked for twice a second rather than on
                    // every frame.
                    long now = android.os.SystemClock.uptimeMillis();
                    boolean look = now - lookedAt >= 500;
                    if (look) lookedAt = now;
                    for (int at = 0; at < names.length; at++) {
                        View bar = bars[at];
                        if (bar != null && !bar.isAttachedToWindow()) bar = bars[at] = null;
                        if (bar == null && look) {
                            int id = Ids.id(names[at]);
                            bar = bars[at] = id == 0 ? null : decor.findViewById(id);
                        }
                        if (bar instanceof ViewGroup) pops((ViewGroup) bar, 4);
                    }
                } catch (Throwable ex) {
                    decor.getViewTreeObserver().removeOnPreDrawListener(this);
                }
                return true;
            }
        });
    }

    private static void pops(ViewGroup group, int depth) {
        for (int at = 0; at < group.getChildCount(); at++) {
            View child = group.getChildAt(at);
            String type = child.getClass().getName();
            if (type.endsWith("NavigationItemView") || type.endsWith("NavigationBarItemView")
                    || type.endsWith("RailItemView")) {
                boolean chosen = child.isSelected();
                Boolean before = wasChosen.put(child, chosen);
                if (before != null && !before && chosen) {
                    View icon = iconOf(child);
                    if (icon != null) {
                        icon.setScaleX(0.6f);
                        icon.setScaleY(0.6f);
                        icon.animate().scaleX(1f).scaleY(1f).setDuration(340)
                                .setInterpolator(new OvershootInterpolator(2f)).start();
                    }
                }
            } else if (child instanceof ViewGroup && depth > 0) {
                pops((ViewGroup) child, depth - 1);
            }
        }
    }

    @Nullable
    private static View iconOf(View item) {
        int id = Ids.id("navigation_bar_item_icon_view");
        return id == 0 ? null : item.findViewById(id);
    }
}
