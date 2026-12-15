package app.pcx.ext;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.RippleDrawable;
import android.app.Application.ActivityLifecycleCallbacks;
import android.content.res.ColorStateList;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.widget.TextView;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Toast;

/**
 * In-app theme choice for the patched PC Express: Auto (follow the phone), Light, Dark. The choice lives in the app's own
 * SharedPreferences and is read in Application.onCreate; AppCompat reads it (through {@link #appCompatMode}) for every activity,
 * so the activity's Configuration uiMode, resource qualifiers (values-night) and force dark all follow it before the first frame.
 */
public final class PcxDarkTheme {
    private PcxDarkTheme() {}

    public static final int AUTO = 0, LIGHT = 1, DARK = 2;
    private static final String TOOLBAR_TAG = "pcx_theme";

    private static volatile int mode = AUTO;

    /** LDApp.onCreate: load the saved choice. */
    public static void init(Application app) {
        try {
            int m = PcxPrefs.theme(app);
            mode = m == LIGHT || m == DARK ? m : AUTO;
        } catch (Throwable ignored) {
        }
        systemNight(app);
        try {
            app.registerActivityLifecycleCallbacks(new Polish());
        } catch (Throwable ignored) {
        }
    }

    /**
     * Tell the system the app's night mode (UiModeManager.setApplicationNightMode, hidden API; 0 = follow the phone). The system then
     * uses it for the whole app process: resources, force dark on the view screens, and the starting window of the next cold launch.
     */
    static void systemNight(Context ctx) {
        try {
            Object um = ctx.getSystemService("uimode");
            java.lang.reflect.Method m = um.getClass().getMethod("setApplicationNightMode", int.class);
            m.invoke(um, mode == DARK ? 2 : mode == LIGHT ? 1 : 0);
        } catch (Throwable ignored) {
            // hidden on this build: AppCompat's own night mode (appCompatMode) still switches the app's resources and Compose colours
        }
    }

    /** Value AppCompat uses as its default night mode: MODE_NIGHT_YES (2), MODE_NIGHT_NO (1) or unspecified (-100 = follow the phone). */
    public static int appCompatMode() {
        return mode == DARK ? 2 : mode == LIGHT ? 1 : -100;
    }

    /** Effective night mode of the app. */
    public static boolean night() {
        int m = mode;
        if (m == DARK) return true;
        if (m == LIGHT) return false;
        try {
            return (Resources.getSystem().getConfiguration().uiMode & 0x30) == 0x20;
        } catch (Throwable t) {
            return false;
        }
    }

    private static String label(int m) {
        return m == DARK ? "Dark" : m == LIGHT ? "Light" : "Auto";
    }

    private static int icon(Resources r, String pkg, int m) {
        return r.getIdentifier(m == DARK ? "pcx_theme_dark" : m == LIGHT ? "pcx_theme_light" : "pcx_theme_auto", "drawable", pkg);
    }

    private static int dp(Resources r, int v) {
        return Math.round(v * r.getDisplayMetrics().density);
    }

    private static Activity activity(Context c) {
        while (c instanceof ContextWrapper) {
            if (c instanceof Activity) return (Activity) c;
            c = ((ContextWrapper) c).getBaseContext();
        }
        return null;
    }

    /**
     * PcExpressToolbar.setupCart tail: on the toolbars the patch tagged (Home, My Shop) put the theme button left of the cart button.
     * The cart view moves from the toolbar's right_layout into a small row that holds [theme button][cart].
     */
    public static void attach(View toolbar) {
        try {
            if (!TOOLBAR_TAG.equals(toolbar.getTag())) return;
            final Context ctx = toolbar.getContext();
            final Resources r = ctx.getResources();
            final String pkg = ctx.getPackageName();
            View cartButton = toolbar.findViewById(r.getIdentifier("cart_button", "id", pkg));
            View right = toolbar.findViewById(r.getIdentifier("right_layout", "id", pkg));
            if (cartButton == null || !(right instanceof FrameLayout) || !(cartButton.getParent() instanceof View)) return;
            View cart = (View) cartButton.getParent();
            if (cart.getParent() != right) return;
            FrameLayout frame = (FrameLayout) right;

            final ImageButton button = new ImageButton(ctx);
            button.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
            button.setPadding(dp(r, 8), dp(r, 8), dp(r, 8), dp(r, 8));
            button.setBackground(new RippleDrawable(ColorStateList.valueOf(0x33808080), new ColorDrawable(Color.TRANSPARENT), null));
            show(button, r, pkg);
            button.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    cycle(v);
                }
            });

            LinearLayout row = new LinearLayout(ctx);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            frame.removeView(cart);
            row.addView(button, new LinearLayout.LayoutParams(dp(r, 40), dp(r, 44)));
            row.addView(cart, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.MATCH_PARENT));
            frame.addView(row, new FrameLayout.LayoutParams(FrameLayout.LayoutParams.WRAP_CONTENT, FrameLayout.LayoutParams.MATCH_PARENT));
        } catch (Throwable ignored) {
        }
    }

    private static void show(ImageButton button, Resources r, String pkg) {
        button.setImageResource(icon(r, pkg, mode));
        button.setContentDescription("Theme: " + label(mode) + ". Tap to change");
    }

    /** Auto -> Light -> Dark -> Auto: save, switch the dark colours, toast, and recreate the activity under the new night mode. */
    private static void cycle(View v) {
        try {
            Context ctx = v.getContext();
            int next = (mode + 1) % 3;
            setMode(ctx, next);
            Toast.makeText(ctx.getApplicationContext(), "Theme: " + label(next), Toast.LENGTH_SHORT).show();
            Activity a = activity(ctx);
            if (a != null) a.recreate();
        } catch (Throwable ignored) {
        }
    }

    /** The saved theme choice: AUTO, LIGHT or DARK (the Mod settings screen shows the same value as the toolbar button). */
    public static int mode() {
        return mode;
    }

    /** Save a theme choice and switch the app's night mode now (the caller recreates its activity). */
    public static void setMode(Context ctx, int m) {
        mode = m == LIGHT || m == DARK ? m : AUTO;
        PcxPrefs.setTheme(ctx.getApplicationContext(), mode);
        systemNight(ctx);
        PcxDark.refresh();
    }

    // ---- night readability pass over the view screens ----------------------------------------------------------------------
    // Force dark inverts dark text (black -> white, #666b73 -> #999ea6) but leaves mid greys (#8a8a8a) as they are, so grey captions,
    // inactive tabs and nav labels stay dim, and it never touches colours set from code on a light surface. After every layout at night,
    // lift neutral grey text to at least #B8B8B8 (as shown) and darken light solid backgrounds.

    private static final int TAG_POLISH = 0x7f0b0000 | 0x7ca1; // any int works as a view tag key when it is not a resource id (high byte is not 0x7f app/0x01)
    /**
     * A stateful text colour list is rebuilt with one entry per combination of these six states (each entry names every flag, positive or
     * negative, so exactly one entry matches any view state) and the colour the original list gives that combination. An earlier version
     * used a short list of single states plus a catch-all of the list's default colour, which made every unselected bottom-nav label
     * the selected (teal) colour: the default colour of a selector is its first item, not the colour it gives with no state set.
     */
    private static final int[] FLAGS = {
        android.R.attr.state_pressed, android.R.attr.state_selected, android.R.attr.state_checked,
        android.R.attr.state_activated, android.R.attr.state_focused, android.R.attr.state_enabled,
    };
    private static final int[][] COMBO_SPEC = new int[1 << FLAGS.length][];
    private static final int[][] COMBO_QUERY = new int[1 << FLAGS.length][];
    static {
        for (int m = 0; m < COMBO_SPEC.length; m++) {
            int on = Integer.bitCount(m);
            int[] spec = new int[FLAGS.length], query = new int[on];
            for (int i = 0, q = 0; i < FLAGS.length; i++) {
                boolean set = (m >> i & 1) != 0;
                spec[i] = set ? FLAGS[i] : -FLAGS[i];
                if (set) query[q++] = FLAGS[i];
            }
            COMBO_SPEC[m] = spec;
            COMBO_QUERY[m] = query;
        }
    }

    /**
     * Source colour -> source colour that shows as >= #B8B8B8 after force dark (neutral greys), or the light night tone of a brand red / green / teal
     * (coral, mint, teal: light colours that force dark leaves as they are). Teal is left alone in state lists (selected tabs keep their colour).
     */
    static int lift(int c, boolean stateful) {
        int r = (c >> 16) & 255, g = (c >> 8) & 255, b = c & 255;
        int tone = PcxDark.tone(r, g, b);
        if (tone != 0 && !(stateful && tone == PcxDark.TEAL)) return (c & 0xFF000000) | (tone & 0xFFFFFF);
        if (Math.max(r, Math.max(g, b)) - Math.min(r, Math.min(g, b)) >= 0x30) return c;
        int y = (2126 * r + 7152 * g + 722 * b) / 10000;
        if (y >= 0xB8 || y < 0x45) return c;
        return (c & 0xFF000000) | (y >= 0x80 ? 0xB8B8B8 : 0x3C3C3C);
    }

    private static final int TAG_TEXT = 0x7f0b0000 | 0x7ca3;

    private static void fixText(TextView tv) {
        ColorStateList cs = tv.getTextColors(), hint0 = tv.getHintTextColors();
        Object[] seen = (Object[]) tv.getTag(TAG_TEXT);
        if (seen != null && seen[0] == cs && seen[1] == hint0) return;   // the same colour lists were checked (and fixed) before
        fixColors(tv, cs);
        tv.setTag(TAG_TEXT, new Object[] {tv.getTextColors(), tv.getHintTextColors()});
    }

    private static void fixColors(TextView tv, ColorStateList cs) {
        if (cs != null) {
            int def = cs.getDefaultColor();
            boolean changed = lift(def, cs.isStateful()) != def;
            if (!cs.isStateful()) {
                if (changed) tv.setTextColor(ColorStateList.valueOf(lift(def, false)));
            } else {
                int[] colors = new int[COMBO_SPEC.length];
                for (int i = 0; i < COMBO_SPEC.length; i++) {
                    int c = cs.getColorForState(COMBO_QUERY[i], def);
                    int m = lift(c, true);
                    if (m != c) changed = true;
                    colors[i] = m;
                }
                if (changed) tv.setTextColor(new ColorStateList(COMBO_SPEC, colors));
            }
        }
        // placeholders (hints): neutral greys below #B8B8B8 become #C4C4C4
        ColorStateList hint = tv.getHintTextColors();
        if (hint != null) {
            int h = hint.getDefaultColor();
            int hr = (h >> 16) & 255, hg = (h >> 8) & 255, hb = h & 255;
            // translucent black hints show as light grey with alpha after force dark (#A4A3A3): make them an opaque #C4C4C4
            if (night() && Math.max(hr, Math.max(hg, hb)) - Math.min(hr, Math.min(hg, hb)) < 0x18 && (2126 * hr + 7152 * hg + 722 * hb) / 10000 < 0xB8) tv.setHintTextColor(0xFFC4C4C4);
        }
    }

    // ---- delivery-time picker: the day header's price chip -----------------------------------------------------------------
    // The chip ("14") is an LDTextView whose background the app sets in code to discount_secondary (#23a3ee, white text 2.8:1). Force dark lifts a dark
    // blue to a pale one (a dark foreground colour becomes light, a light one stays), so no source colour gives white text a good contrast through it.
    // Two draws exist: the header view in the list (attached; the layout turns force dark off for it, so a plain colour works) and the sticky copy of the
    // header that the list's ItemDecoration draws into the list's own canvas (stickyDraw below).

    private static final int CHIP_NIGHT = 0xFF2A64CE, HEADER_TEXT_NIGHT = 0xFFE6E6E6;
    private static int chipId = -2, headerTimeId;

    private static void initHeaderIds(View v) {
        if (chipId != -2) return;
        Resources r = v.getResources();
        String pkg = v.getContext().getPackageName();
        headerTimeId = r.getIdentifier("pickup_time_item_time", "id", pkg);
        chipId = r.getIdentifier("pickup_time_item_price", "id", pkg);
    }

    private static boolean isChip(View v) {
        if (!(v instanceof TextView)) return false;
        initHeaderIds(v);
        return v.getId() == chipId && v.getBackground() instanceof ColorDrawable;
    }

    /** The day header (root of adapter_pickup_time_header) at night: chip colour, and the day text in light grey (its colour is #000, which force dark turned white). */
    private static void fixHeader(View chip) {
        if (((ColorDrawable) chip.getBackground()).getColor() != CHIP_NIGHT) chip.setBackgroundColor(CHIP_NIGHT);
        if (chip.getParent() instanceof View) {
            View time = ((View) chip.getParent()).findViewById(headerTimeId);
            if (time instanceof TextView && ((TextView) time).getCurrentTextColor() != HEADER_TEXT_NIGHT) ((TextView) time).setTextColor(HEADER_TEXT_NIGHT);
        }
    }

    /** Last bitmap the sticky header was drawn through (one header at a time). */
    private static Bitmap stickyBitmap;

    /**
     * Replaces itemView.draw(canvas) in the delivery-time list's sticky header decoration (bg.e.onDrawOver). Day: unchanged. Night: the chip gets its
     * night colour and the header is drawn through a software bitmap, which force dark leaves alone, instead of straight into the list's canvas.
     */
    public static void stickyDraw(View itemView, Canvas canvas) {
        try {
            if (night() && itemView.getWidth() > 0 && itemView.getHeight() > 0) {
                initHeaderIds(itemView);
                View chip = itemView.findViewById(chipId);
                if (chip != null && chip.getBackground() instanceof ColorDrawable) fixHeader(chip);
                Bitmap bm = stickyBitmap;
                if (bm == null || bm.getWidth() != itemView.getWidth() || bm.getHeight() != itemView.getHeight()) {
                    bm = Bitmap.createBitmap(itemView.getWidth(), itemView.getHeight(), Bitmap.Config.ARGB_8888);
                    stickyBitmap = bm;
                }
                bm.eraseColor(Color.TRANSPARENT);
                itemView.draw(new Canvas(bm));
                canvas.drawBitmap(bm, 0, 0, null);
                return;
            }
        } catch (Throwable ignored) {
        }
        itemView.draw(canvas);
    }

    // ---- bottom navigation labels -----------------------------------------------------------------------------------------------
    private static final int NAV_SELECTED = 0xFF3DA4A1, NAV_IDLE = 0xFFB8B8B8;
    private static int labelId = -2;

    /** BottomNavItemView's label: selected tab teal, the others light grey (#B8B8B8), drawn without force dark so the colours are the ones set here. */
    private static boolean fixNavLabel(View v) {
        if (!(v instanceof TextView)) return false;
        if (labelId == -2) labelId = v.getResources().getIdentifier("label", "id", v.getContext().getPackageName());
        if (v.getId() != labelId || !(v.getParent() instanceof View) || !v.getParent().getClass().getName().endsWith("BottomNavItemView")) return false;
        if (v.isForceDarkAllowed()) {
            v.setForceDarkAllowed(false);
            ((TextView) v).setTextColor(new ColorStateList(new int[][] {{android.R.attr.state_selected}, {}}, new int[] {NAV_SELECTED, NAV_IDLE}));
        }
        return true;
    }

    private static int dealsId = -2;

    /** The product page's round deal-tag button: its night drawables (res/drawable-night) are drawn as they are, without force dark. */
    private static void fixDeals(View v) {
        if (dealsId == -2) dealsId = v.getResources().getIdentifier("pcx_deals_button", "id", v.getContext().getPackageName());
        if (dealsId != 0 && v.getId() == dealsId && v.isForceDarkAllowed()) v.setForceDarkAllowed(false);
    }

    // ---- surface ladder over the view screens ------------------------------------------------------------------------------
    // Every light surface the layouts paint gets one of three night colours by how deeply it is nested: the first surface of a screen is the page
    // (#121212), a card, tile, bar or sheet on it one step lighter (#1C1C1C), anything above that raised (#242424), so no surface is darker than the
    // one behind it. The same light colour on the same level stays on that level (a white toolbar on a white page is page, not a card); a lighter or
    // darker one (a grey band, a white row on a grey page) is one level up; CardView and rounded shapes are always one level up. Hairlines are #2E2E2E.

    private static final int TAG_SURFACE = 0x7f0b0000 | 0x7ca2;

    /** Level of a surface of lightness y inside a parent surface (-1: none yet, so this one is the page). */
    private static int levelFor(int parentLevel, int parentLum, int y) {
        if (parentLevel < 0) return 0;
        return y > parentLum + 3 || y < parentLum - 3 ? Math.min(parentLevel + 1, 2) : parentLevel;
    }

    private static final int TAG_KIDS = 0x7f0b0000 | 0x7ca4;
    private static final java.util.HashMap<Class<?>, Boolean> RECYCLING = new java.util.HashMap<>();

    /** Lists and pagers rebind their rows in place (same children, new colours from the adapter): their rows are always looked at again. */
    private static boolean recycling(ViewGroup g) {
        Class<?> k = g.getClass();
        Boolean b = RECYCLING.get(k);
        if (b == null) {
            b = g instanceof android.widget.AdapterView;
            for (Class<?> c = k; !b && c != null && c != Object.class; c = c.getSuperclass()) {
                String n = c.getName();
                b = n.equals("androidx.recyclerview.widget.RecyclerView") || n.equals("androidx.viewpager.widget.ViewPager");
            }
            RECYCLING.put(k, b);
        }
        return b;
    }

    /** Children of g as they are now: count, identity and visibility of each (cheap; no colours read). */
    private static int kids(ViewGroup g) {
        int n = g.getChildCount(), h = n;
        for (int i = 0; i < n; i++) {
            View c = g.getChildAt(i);
            h = h * 31 + System.identityHashCode(c) * 3 + c.getVisibility();
        }
        return h;
    }

    /**
     * full: fix v itself (it is new, or its parent's children changed since the last pass, or this is a full pass). Otherwise only the surface
     * level is read from the tag and the walk goes on to find groups whose children changed; a group whose children are the same as at the
     * last pass is not fixed again below it unless it is a list (rows are rebound in place) or a deeper group changed.
     */
    private static void polish(View v, int depth, int level, int lum, boolean full) {
        if (depth > 60 || v.getVisibility() == View.GONE) return;   // invisible (not gone) views are laid out: a drawer panel is polished before it slides in
        int[] mine = null;
        if (full) {
            if (v instanceof ImageButton) fixDeals(v);
            if (isChip(v)) fixHeader(v);
            if (v instanceof TextView && !fixNavLabel(v)) fixText((TextView) v);
            try {
                mine = surface(v, level, lum);
            } catch (Throwable ignored) {
            }
        } else {
            mine = (int[]) v.getTag(TAG_SURFACE);
        }
        if (mine != null) {
            level = mine[0];
            lum = mine[1];
        }
        if (v instanceof ViewGroup) {
            ViewGroup g = (ViewGroup) v;
            int sig = kids(g);
            Object was = g.getTag(TAG_KIDS);
            boolean kidsFull = full || recycling(g) || !(was instanceof Integer) || (Integer) was != sig;
            g.setTag(TAG_KIDS, sig);
            // a drawer panel slides over the page: its surface is one step above the page behind it, whatever surface the content view sets
            boolean drawers = g.getClass().getName().equals("androidx.drawerlayout.widget.DrawerLayout");
            for (int i = 0, n = g.getChildCount(); i < n; i++) {
                if (drawers && i > 0) polish(g.getChildAt(i), depth + 1, 0, 0, kidsFull);
                else polish(g.getChildAt(i), depth + 1, level, lum, kidsFull);
            }
        }
    }

    /** Gives the view's own surface its ladder colour; returns {level, lightness} when the view is a surface (new or already done), else null. */
    private static int[] surface(View v, int level, int lum) throws Throwable {
        int[] done = (int[]) v.getTag(TAG_SURFACE);
        Drawable bg = v.getBackground();
        if (v.getClass().getName().equals("androidx.cardview.widget.CardView")) {
            java.lang.reflect.Method get = v.getClass().getMethod("getCardBackgroundColor");
            ColorStateList cs = (ColorStateList) get.invoke(v);
            int c = cs == null ? 0 : cs.getDefaultColor();
            if (done != null && c == PcxDark.surface(done[0])) return done;
            if (!PcxDark.lightNeutral(c)) return null;
            int lv = Math.min(level + 1, 2);
            v.getClass().getMethod("setCardBackgroundColor", int.class).invoke(v, PcxDark.surface(lv));
            done = new int[] {lv, PcxDark.lumOf(c)};
            v.setTag(TAG_SURFACE, done);
            return done;
        }
        if (bg != null && !(bg instanceof ColorDrawable) && v.getClass().getName().equals("com.google.android.material.appbar.AppBarLayout")) {
            // the app bar paints a Material shape (light fill plus an elevation overlay) that force dark turns into a grey lighter than the card in it:
            // flat with the surface it sits on (the page on a full screen), without becoming a level of its own for the toolbar inside
            v.setBackgroundColor(PcxDark.surface(Math.max(level, 0)));
            return null;
        }
        if (bg instanceof ColorDrawable && !(v instanceof ImageView)) {
            int c = ((ColorDrawable) bg).getColor();
            if (done != null && (c == PcxDark.surface(done[0]) || c == PcxDark.LINE)) return c == PcxDark.LINE ? null : done;
            if (PcxDark.lightNeutral(c)) {
                int w = v.getWidth(), h = v.getHeight(), thin = Math.round(3 * v.getResources().getDisplayMetrics().density);
                if (w > 0 && h > 0 && Math.min(w, h) <= thin) {
                    v.setBackgroundColor(PcxDark.LINE);
                    return null;
                }
                int y = PcxDark.lumOf(c), lv = levelFor(level, lum, y);
                v.setBackgroundColor(PcxDark.surface(lv));
                done = new int[] {lv, y};
                v.setTag(TAG_SURFACE, done);
                return done;
            }
            int d = (int) (PcxDark.bg(((long) c & 0xFFFFFFFFL) << 32) >>> 32);
            if (d != c) v.setBackgroundColor(d);
            return null;
        }
        if (bg instanceof android.graphics.drawable.GradientDrawable && !(v instanceof ImageView)) {
            android.graphics.drawable.GradientDrawable gd = (android.graphics.drawable.GradientDrawable) bg;
            ColorStateList cs = gd.getColor();
            int c = cs == null ? 0 : cs.getDefaultColor();
            if (done != null && c == PcxDark.surface(done[0])) return done;
            if (!PcxDark.lightNeutral(c)) return null;
            int lv = Math.min(level + 1, 2);
            gd.mutate();
            ((android.graphics.drawable.GradientDrawable) v.getBackground()).setColor(PcxDark.surface(lv));
            done = new int[] {lv, PcxDark.lumOf(c)};
            v.setTag(TAG_SURFACE, done);
            return done;
        }
        return null;
    }

    private static final class Polish implements ActivityLifecycleCallbacks {
        @Override
        public void onActivityResumed(final Activity a) {
            try {
                final View decor = a.getWindow().getDecorView();
                if (decor.getTag(TAG_POLISH) != null) return;
                final long[] lastFull = {0};
                final Runnable run = new Runnable() {
                    @Override
                    public void run() {
                        decor.setTag(TAG_POLISH, Boolean.TRUE);
                        lastFull[0] = android.os.SystemClock.uptimeMillis();
                        if (night()) polish(decor, 0, -1, 0, true);
                    }
                };
                decor.setTag(TAG_POLISH, Boolean.TRUE);
                // one pass per root at a time: layouts that come while a pass is pending fold into it. Passes only fix the views whose parent's
                // children changed (new rows, pages, dialogs); a full pass (every view, also colours the app set again on views it kept) runs at most once a second
                decor.getViewTreeObserver().addOnGlobalLayoutListener(new ViewTreeObserver.OnGlobalLayoutListener() {
                    private boolean pending;
                    @Override
                    public void onGlobalLayout() {
                        if (pending) return;
                        pending = true;
                        decor.postDelayed(new Runnable() {
                            @Override
                            public void run() {
                                pending = false;
                                try {
                                    long now = android.os.SystemClock.uptimeMillis();
                                    boolean full = now - lastFull[0] >= 1000;
                                    if (full) lastFull[0] = now;
                                    if (night()) polish(decor, 0, -1, 0, full);
                                } catch (Throwable ignored) {
                                }
                            }
                        }, 150);
                    }
                });
                decor.post(run);
            } catch (Throwable ignored) {
            }
        }
        @Override public void onActivityCreated(Activity a, Bundle b) {}
        @Override public void onActivityStarted(Activity a) {}
        @Override public void onActivityPaused(Activity a) {}
        @Override public void onActivityStopped(Activity a) {}
        @Override public void onActivitySaveInstanceState(Activity a, Bundle b) {}
        @Override public void onActivityDestroyed(Activity a) {}
    }
}
