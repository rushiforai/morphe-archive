package app.southstar21.extension.instagram.look;

import android.app.Activity;
import android.content.Context;
import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffColorFilter;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.os.SystemClock;
import android.util.TypedValue;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.widget.ImageView;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;
import java.util.WeakHashMap;
import app.southstar21.extension.instagram.Health;

/**
 * Look's color on the icons in the bars at the top of Home, Explore, Messages and profiles, and
 * on Home's Instagram logo. Pages with a back arrow keep theirs in the text's color, Activity
 * opened from the heart too. Instagram draws them in its primary text color, which
 * the texts of nearly every screen share, so the resource table can't change it. The icons get a
 * color filter on their image views instead: only plain ones in that text color, told by what they
 * draw, so profile pictures, colored icons and other patches' own icons stay as they are. A badge
 * on an icon keeps its color, as Instagram's badge drawable filters the icon alone. The title and
 * its chevron stay in the text's color.
 */
public final class TopBarIcons {
    /** Where it records that it stopped working. */
    private static final Health.Feature FEATURE = Health.feature("Look", "Top bar icons");
    private static final String PKG = "com.instagram.android";
    private static final String[] BARS = {"main_feed_action_bar", "explore_action_bar", "profile_action_bar",
            "newsfeed_action_bar_container", "direct_inbox_action_bar"};
    /** The least time between two looks through the window for bars. */
    private static final long SEARCH_MS = 250;
    private static final int MAX_VIEWS = 2500, MAX_DEPTH = 40;
    /** An icon is drawn this small to see its colors. */
    private static final int SAMPLE = 24;
    /** What a drawing is: nothing yet, an icon in the text's color, or anything else. */
    static final int EMPTY = 0, PLAIN = 1, OTHER = 2;

    private static final WeakHashMap<Activity, Boolean> watched = new WeakHashMap<>();

    private TopBarIcons() {
    }

    /** The color of the top bars' icons, for a button of ours among them; 0 while they keep Instagram's. */
    public static int color(Activity activity) {
        if (!watched.containsKey(activity) || Health.isBroken(FEATURE)) return 0;
        int color = id(activity, "igds_primary_icon", "color");
        return color == 0 ? 0 : activity.getColor(color);
    }

    /** Starts coloring the top bars' icons, when Look colors icons. Safe to call repeatedly. */
    public static void watch(Activity activity) {
        try {
            if (Health.isBroken(FEATURE) || watched.containsKey(activity)) return;
            if (!LookEngine.supported() || !LookPatch.SETTINGS.isActive() || !LookSettings.icons()) return;
            Set<Integer> bars = new HashSet<>();
            for (String name : BARS) {
                int id = id(activity, name, "id");
                if (id != 0) bars.add(id);
            }
            int color = id(activity, "igds_primary_icon", "color");
            int text = id(activity, "igds_color_text_and_icon_primary", "attr");
            if (bars.isEmpty() || color == 0 || text == 0) return;
            watched.put(activity, Boolean.TRUE);
            Watcher watcher = new Watcher(activity.getWindow().getDecorView(), bars, color, text);
            ViewTreeObserver observer = watcher.decor.getViewTreeObserver();
            observer.addOnGlobalLayoutListener(watcher);
            observer.addOnPreDrawListener(watcher);
        } catch (Throwable t) {
            Health.report(FEATURE, t);
        }
    }

    /** The id of Instagram's resource [name], also when the app runs under another package name. */
    private static int id(Activity activity, String name, String type) {
        Resources res = activity.getResources();
        int id = res.getIdentifier(name, type, PKG);
        return id != 0 ? id : res.getIdentifier(name, type, activity.getPackageName());
    }

    /** What an icon was when last looked at. */
    private static final class Icon {
        Drawable drawable;
        ColorFilter filter;
        /** Our filter while the icon wears it. */
        PorterDuffColorFilter ours;
        /** The filter Instagram had on it. */
        ColorFilter own;
        /** When to look again at an icon that didn't draw anything yet. */
        long retryAt;
    }

    private static final class Watcher
            implements ViewTreeObserver.OnPreDrawListener, ViewTreeObserver.OnGlobalLayoutListener {
        private final View decor;
        private final Set<Integer> bars;
        private final int colorId, textAttr;
        private final WeakHashMap<ImageView, Icon> known = new WeakHashMap<>();
        private final ArrayList<ImageView> shown = new ArrayList<>();
        private boolean changed = true;
        private long searchedAt;
        private int left;

        Watcher(View decor, Set<Integer> bars, int colorId, int textAttr) {
            this.decor = decor;
            this.bars = bars;
            this.colorId = colorId;
            this.textAttr = textAttr;
        }

        @Override
        public void onGlobalLayout() {
            changed = true;
        }

        @Override
        public boolean onPreDraw() {
            try {
                frame();
            } catch (Throwable t) {
                ViewTreeObserver observer = decor.getViewTreeObserver();
                observer.removeOnPreDrawListener(this);
                observer.removeOnGlobalLayoutListener(this);
                Health.report(FEATURE, t);
            }
            return true;
        }

        private void frame() {
            long now = SystemClock.uptimeMillis();
            if (changed && now - searchedAt >= SEARCH_MS) {
                changed = false;
                searchedAt = now;
                shown.clear();
                left = MAX_VIEWS;
                search(decor, false, 0);
            }
            for (int i = 0; i < shown.size(); i++) {
                ImageView view = shown.get(i);
                Icon icon = known.get(view);
                if (icon == null) known.put(view, icon = new Icon());
                check(view, icon, now);
            }
        }

        private void search(View view, boolean inBar, int depth) {
            if (view.getVisibility() != View.VISIBLE || --left < 0 || depth > MAX_DEPTH) return;
            int id = view.getId();
            if (!inBar && id != View.NO_ID) inBar = bars.contains(id);
            else if (inBar && id != View.NO_ID && isTitle(view, id)) return;
            if (view instanceof ImageView) {
                if (inBar) shown.add((ImageView) view);
            } else if (view instanceof ViewGroup) {
                ViewGroup group = (ViewGroup) view;
                for (int i = 0; i < group.getChildCount(); i++) search(group.getChildAt(i), inBar, depth + 1);
            }
        }

        private void check(ImageView view, Icon icon, long now) {
            Drawable drawable = view.getDrawable();
            ColorFilter filter = view.getColorFilter();
            if (drawable == icon.drawable && filter == icon.filter) return;
            // Not laid out yet: looked at on a later frame.
            if (drawable != null && (drawable.getBounds().isEmpty() || now < icon.retryAt)) return;
            if (filter != null && filter == icon.ours) {
                // A new picture in a view wearing our color: judged in its own colors.
                view.setColorFilter(icon.own);
            } else {
                icon.own = filter;
            }
            icon.ours = null;
            int kind = drawable == null ? OTHER : kind(drawable, textColor(view.getContext()));
            if (kind == EMPTY) {
                icon.retryAt = now + SEARCH_MS;
                return;
            }
            if (kind == PLAIN) {
                icon.ours = new PorterDuffColorFilter(view.getContext().getColor(colorId), PorterDuff.Mode.SRC_IN);
                view.setColorFilter(icon.ours);
            }
            // Setting a filter can swap the drawable for its own copy.
            icon.drawable = view.getDrawable();
            icon.filter = view.getColorFilter();
        }

        /** Instagram's primary text color in this theme; 0 if unknown. */
        private int textColor(Context context) {
            TypedValue value = new TypedValue();
            if (!context.getTheme().resolveAttribute(textAttr, value, true)) return 0;
            if (value.type >= TypedValue.TYPE_FIRST_COLOR_INT && value.type <= TypedValue.TYPE_LAST_COLOR_INT) {
                return value.data;
            }
            return value.resourceId != 0 ? context.getColor(value.resourceId) : 0;
        }
    }

    /** Whether this part of a bar belongs to its title, in which case it keeps the text's color. */
    private static boolean isTitle(View view, int id) {
        try {
            return isTitle(view.getResources().getResourceEntryName(id));
        } catch (Resources.NotFoundException e) {
            // An id made in code.
            return false;
        }
    }

    static boolean isTitle(String name) {
        // The switcher holds the logo next to the title's texts and chevrons.
        return name.contains("chevron") && !name.equals("title_logo_chevron_container")
                || name.contains("username") || name.contains("title_verified") || name.contains("title_not_verified");
    }

    private static int kind(Drawable drawable, int color) {
        if (color == 0) return OTHER;
        Rect bounds = drawable.getBounds();
        Bitmap bitmap = Bitmap.createBitmap(SAMPLE, SAMPLE, Bitmap.Config.ARGB_8888);
        try {
            Canvas canvas = new Canvas(bitmap);
            canvas.scale(SAMPLE / (float) bounds.width(), SAMPLE / (float) bounds.height());
            canvas.translate(-bounds.left, -bounds.top);
            drawable.draw(canvas);
            int[] pixels = new int[SAMPLE * SAMPLE];
            bitmap.getPixels(pixels, 0, SAMPLE, 0, 0, SAMPLE, SAMPLE);
            return kind(pixels, color);
        } catch (RuntimeException e) {
            // A picture that can't be drawn into a bitmap (one kept on the graphics chip) is no icon.
            return OTHER;
        } finally {
            bitmap.recycle();
        }
    }

    /**
     * {@link #PLAIN} for a drawing that is an icon in {@code color}: mostly see-through, and most of
     * what it does draw is that color. A badge on the icon may have its own.
     */
    static int kind(int[] pixels, int color) {
        int drawn = 0, same = 0;
        for (int p : pixels) {
            if (p >>> 24 < 96) continue;
            drawn++;
            if (near(p >> 16, color >> 16) && near(p >> 8, color >> 8) && near(p, color)) same++;
        }
        if (drawn == 0) return EMPTY;
        return drawn <= pixels.length * 0.6f && same >= drawn * 0.6f ? PLAIN : OTHER;
    }

    private static boolean near(int a, int b) {
        return Math.abs((a & 0xFF) - (b & 0xFF)) <= 16;
    }
}
