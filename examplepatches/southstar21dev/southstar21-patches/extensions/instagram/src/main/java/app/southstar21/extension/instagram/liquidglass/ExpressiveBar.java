package app.southstar21.extension.instagram.liquidglass;

import android.content.res.Resources;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffColorFilter;
import android.graphics.RectF;
import android.graphics.drawable.Drawable;
import android.text.TextUtils;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import java.util.WeakHashMap;
import java.util.function.IntSupplier;

import app.southstar21.extension.shared.liquidglass.Spring;
import app.southstar21.extension.shared.settings.Tr;

/**
 * The Material 3 Expressive bars on a tab bar: places Instagram's own tabs where
 * {@link ExpressiveLayout} says, colors their icons, and draws the bar under them. The
 * selection's movement and the touches stay with {@link LiquidGlassLens}, which updates this
 * before every frame.
 */
final class ExpressiveBar {
    /** A preview's tab icon, which has no Instagram id or tint to go by. */
    interface Icon {
        /** Which tab it is: {@link ExpressivePainter#HOME} and so on. */
        int tab();

        /** The color to draw in, or 0 for its own. */
        void ink(int color);
    }

    private static final String[] TAB_IDS = {"feed_tab", "clips_tab", "direct_tab", "search_tab", "profile_tab",
            "creation_tab"};
    private static final String[] TAB_NAMES = {"Home", "Reels", "Messages", "Search", "Profile", "Create"};

    private final ViewGroup bar;
    /** The screen's, and that times the size the bar is set to. */
    private final float screen;
    private float density;
    private ExpressiveLook look = ExpressiveLook.PLAIN;
    private final IntSupplier belowScreen;
    private final ExpressivePainter painter;
    private final ExpressiveLayout at = new ExpressiveLayout();
    private final RectF bounds = new RectF();

    private final int[] tabIds = new int[TAB_IDS.length];
    private final int iconId, avatarId;

    /** The shown tabs from left to right, and which each is. */
    private View[] tabs = new View[0];
    private int[] which = new int[0];
    private int count;

    private CharSequence[] names = new CharSequence[0];
    private float[] nameWidths = new float[0];
    private float longestName;
    /** What the names were last measured for. */
    private int namesFor;

    private ExpressiveColors colors;
    private long colorsFor = -1;
    private boolean shown;
    private boolean rtl;
    private boolean docksNames;
    private float top, bottom;
    /** What was last drawn, to only draw again when something changed. */
    private int drawnFor;
    private float usedX, usedFold, usedPress;
    private int frames;
    private final int[] place = new int[2];

    /** How far each tab has opened, on every bar but the toolbar, whose shape travels instead. */
    private final WeakHashMap<View, Spring> springs = new WeakHashMap<>();
    private float[] opened = new float[0];
    /** A spring moved since the last {@link #update}. */
    private boolean moved;

    /** The filters put on the pictures of Instagram's icons here, to tell them from anyone else's. */
    private final WeakHashMap<Drawable, PorterDuffColorFilter> filters = new WeakHashMap<>();
    private final WeakHashMap<Drawable, Integer> filterColors = new WeakHashMap<>();

    /** @param belowScreen how far the screen goes on below the bar's parent, in px */
    ExpressiveBar(ViewGroup bar, float density, IntSupplier belowScreen) {
        this.bar = bar;
        this.density = this.screen = density;
        this.belowScreen = belowScreen;
        this.painter = new ExpressivePainter(density);
        for (int i = 0; i < TAB_IDS.length; i++) tabIds[i] = id(TAB_IDS[i]);
        iconId = id("tab_icon");
        avatarId = id("tab_avatar");
    }

    private int id(String name) {
        Resources res = bar.getResources();
        int id = res.getIdentifier(name, "id", "com.instagram.android");
        return id != 0 ? id : res.getIdentifier(name, "id", bar.getContext().getPackageName());
    }

    // region Tabs

    private void findTabs() {
        int n = bar.getChildCount();
        if (tabs.length < n) {
            tabs = new View[n];
            which = new int[n];
            names = new CharSequence[n];
            nameWidths = new float[n];
            namesFor = 0;
        }
        count = 0;
        for (int i = 0; i < n; i++) {
            View child = bar.getChildAt(i);
            if (child.getVisibility() != View.VISIBLE || child.getWidth() <= 0) continue;
            int k = count++;
            // Right to left languages lay the first tab out on the right.
            while (k > 0 && tabs[k - 1].getLeft() > child.getLeft()) {
                tabs[k] = tabs[k - 1];
                which[k] = which[k - 1];
                k--;
            }
            tabs[k] = child;
            which[k] = whichTab(child);
        }
    }

    private int whichTab(View tab) {
        Icon own = ownIcon(tab);
        if (own != null) return own.tab();
        int id = tab.getId();
        if (id != View.NO_ID) {
            for (int i = 0; i < tabIds.length; i++) if (tabIds[i] == id) return i;
        }
        return ExpressivePainter.OTHER;
    }

    private static Icon ownIcon(View tab) {
        if (!(tab instanceof ViewGroup) || ((ViewGroup) tab).getChildCount() == 0) return null;
        View first = ((ViewGroup) tab).getChildAt(0);
        return first instanceof Icon ? (Icon) first : null;
    }

    private String nameOf(int i) {
        if (which[i] < TAB_NAMES.length) return Tr.t(TAB_NAMES[which[i]]);
        CharSequence described = tabs[i].getContentDescription();
        return described != null ? described.toString() : "";
    }

    /** How many tabs the bar shows. */
    private int shownTabs() {
        int n = 0;
        for (int i = 0; i < bar.getChildCount(); i++) if (bar.getChildAt(i).getVisibility() == View.VISIBLE) n++;
        return n;
    }

    private float fontScale() {
        return bar.getResources().getConfiguration().fontScale;
    }

    /** Measures the names, for {@code available} px of bar. Cheap unless something changed. */
    private void measureNames(int kind, float available) {
        int key = 31 * (31 * (31 * count + kind) + Float.floatToIntBits(available)) + Float.floatToIntBits(fontScale());
        key = 31 * key + Tr.locale().hashCode();
        for (int i = 0; i < count; i++) key = 31 * key + which[i] * 7 + System.identityHashCode(tabs[i]);
        if (key == 0) key = 1;
        if (key == namesFor) return;
        namesFor = key;
        float room = kind == ExpressiveLayout.DOCKED
                ? (available - 2 * ExpressiveLayout.tabInsetDp(kind) * density) / Math.max(1, count) - 2 * density
                : ExpressiveLayout.nameRoom(count, available, density);
        android.text.TextPaint paint = painter.namePaint(kind, fontScale(), true);
        longestName = 0f;
        for (int i = 0; i < count; i++) {
            names[i] = TextUtils.ellipsize(nameOf(i), paint, room, TextUtils.TruncateAt.END);
            nameWidths[i] = paint.measureText(names[i], 0, names[i].length());
            longestName = Math.max(longestName, nameWidths[i]);
        }
    }

    // endregion

    // region Size

    /** The width a floating bar may take of {@code usable} px. */
    private float available(int kind, float usable) {
        return kind == ExpressiveLayout.DOCKED ? usable : Math.max(1f, usable - 2 * MARGIN_DP * screen);
    }

    private static final float MARGIN_DP = 12;

    /** The width the bar may take, from the last {@link #width}. */
    private float room;

    /** How wide the bar's pill should be in {@code usable} px, for the room Instagram's tabs get. */
    int width(NavbarStyle style, float usable) {
        int kind = style.expressive;
        setLook(style.expressiveLook);
        findTabs();
        float available = room = available(kind, usable);
        // Before the first layout no tab has a width yet: their number is what counts.
        int n = Math.max(1, count > 0 ? count : shownTabs());
        if (kind == ExpressiveLayout.NAMED && count > 0) measureNames(kind, available);
        return Math.round(ExpressiveLayout.restWidth(kind, n, available, longestName, look.spread, density));
    }

    private void setLook(ExpressiveLook now) {
        if (now == look) return;
        look = now;
        density = screen * now.size;
        at.spread = now.spread;
        painter.setLook(now);
        namesFor = 0;
    }

    /** What the bar covers now, in the bar view's coordinates. Empty before the first update. */
    RectF bounds() {
        return bounds;
    }

    // endregion

    /** How far along the tabs {@code x} is, in the bar's coordinates: 0 on the first, 1 on the second. */
    private float position(float x) {
        if (count <= 1) return 0f;
        for (int i = 0; i < count - 1; i++) {
            float a = middle(tabs[i]), b = middle(tabs[i + 1]);
            if (x < b || i == count - 2) return b > a ? i + (x - a) / (b - a) : i;
        }
        return 0f;
    }

    private static float middle(View tab) {
        return tab.getLeft() + tab.getWidth() / 2f;
    }

    /** The tab drawn at {@code x} in the bar's coordinates, or null. */
    View tabAt(float x) {
        int i = at.tabAt(x);
        return i >= 0 && i < count ? tabs[i] : null;
    }

    /**
     * @param target the tab the selection is on or heading for, or null
     * @param dragged whether a finger is dragging along the bar
     * @param jump   without animating
     */
    void step(float dt, View target, boolean dragged, boolean jump) {
        if (at.kind == ExpressiveLayout.GLOW && shown && painter.glow.step(dt, target, dragged, jump)) moved = true;
        for (int i = 0; i < count; i++) {
            Spring s = springs.get(tabs[i]);
            if (s == null) continue;
            s.target = tabs[i] == target ? 1f : 0f;
            if (s.isAtRest()) continue;
            moved = true;
            if (jump) s.snap(s.target);
            else s.step(dt);
        }
    }

    /** Whether no tab is opening or closing. */
    boolean atRest() {
        if (at.kind == ExpressiveLayout.GLOW && shown && !painter.glow.atRest()) return false;
        for (int i = 0; i < count; i++) {
            Spring s = springs.get(tabs[i]);
            if (s != null && !s.isAtRest()) return false;
        }
        return true;
    }

    /** The tabs' springs, those of tabs not seen before already where they're going. */
    private float[] opened(int kind, View target) {
        if (kind == ExpressiveLayout.TOOLBAR) return null;
        if (opened.length < count) opened = new float[count];
        // Material's springs: the default one for the pill with a name, the fast one for the rest.
        boolean fast = kind != ExpressiveLayout.NAMED;
        for (int i = 0; i < count; i++) {
            Spring s = springs.get(tabs[i]);
            if (s == null) {
                s = new Spring(1f, 1f, 0.002f);
                s.snap(tabs[i] == target ? 1f : 0f);
                springs.put(tabs[i], s);
            }
            s.tune(look.stiffness(fast ? 800f : 380f), look.damping(fast ? 0.6f : 0.8f));
            opened[i] = s.value;
        }
        return opened;
    }

    /**
     * Places everything for the frame about to be drawn.
     *
     * @param x        the selection, in the bar's coordinates as Instagram laid the tabs out
     * @param target   the tab the selection is on or heading for
     * @param selected whether a tab is selected
     * @param full     the bar's room, from {@link LiquidGlassDrawable#getFullPill}
     * @return whether the bar has to be drawn again
     */
    boolean update(NavbarStyle style, boolean dark, float x, View target, boolean selected, float fold, float press,
                   View pressed, RectF full) {
        usedX = x;
        usedFold = fold;
        usedPress = press;
        moved = false;
        findTabs();
        if (count == 0 || full.isEmpty()) return false;
        shown = true;
        int kind = style.expressive;
        setLook(style.expressiveLook);
        rtl = bar.getLayoutDirection() == View.LAYOUT_DIRECTION_RTL;
        docksNames = style.expressiveNames;
        // The named bar changes its width within the room it has; the rest fill what they were given.
        float available = kind == ExpressiveLayout.NAMED ? Math.max(room, full.width()) : full.width();
        if (kind == ExpressiveLayout.NAMED || kind == ExpressiveLayout.DOCKED) measureNames(kind, available);
        long colorKey = (long) style.expressiveSeed << 32 | style.expressiveColors * 2L + (dark ? 1 : 0);
        if (colors == null || colorKey != colorsFor) {
            colorsFor = colorKey;
            colors = ExpressiveColors.of(bar.getContext(), style.expressiveColors, style.expressiveSeed, dark);
        }
        int held = -1;
        for (int i = 0; i < count; i++) if (tabs[i] == pressed) held = i;
        boolean glows = kind == ExpressiveLayout.GLOW;
        if (glows) {
            fold = painter.glow.fold(fold, android.animation.ValueAnimator.areAnimatorsEnabled());
            at.split = painter.glow.split();
        }
        at.set(kind, count, position(x), opened(kind, target), selected ? 1f : 0f, fold, press, held, full.centerX(),
                available, nameWidths, longestName, rtl, density);
        top = full.top;
        bottom = kind == ExpressiveLayout.DOCKED || glows ? bar.getHeight() + Math.max(0, belowScreen.getAsInt()) : full.bottom;
        bounds.set(at.left, top, at.right, kind == ExpressiveLayout.DOCKED ? bar.getHeight() : full.bottom);
        placeTabs(kind);

        int key = 31 * style.version + Long.hashCode(colorKey);
        key = 31 * key + namesFor;
        key = 31 * key + Float.floatToIntBits(at.position);
        if (kind != ExpressiveLayout.TOOLBAR) for (int i = 0; i < count; i++) key = 31 * key + Float.floatToIntBits(opened[i]);
        key = 31 * key + Float.floatToIntBits(fold);
        key = 31 * key + Float.floatToIntBits(press);
        key = 31 * key + held;
        key = 31 * key + Float.floatToIntBits(at.left);
        key = 31 * key + Float.floatToIntBits(at.right);
        key = 31 * key + Float.floatToIntBits(bottom);
        key = 31 * key + (selected ? 1 : 0);
        // Every frame of it is a new one, up to the one that ends it.
        boolean alive = glows && !painter.glow.atRest();
        if (alive) key = 31 * key + ++frames;
        else if (glows) key = 31 * key + Float.floatToIntBits(at.split);
        if (key == drawnFor) return false;
        drawnFor = key;
        return true;
    }

    /** Whether the springs have moved on since the last {@link #update}: one more frame is due. */
    boolean behind(float x, float fold, float press) {
        return moved || x != usedX || fold != usedFold || press != usedPress;
    }

    private void placeTabs(int kind) {
        float cy = top + ExpressivePainter.iconCenterDp(kind, docksNames) * density;
        float scale = look.size * look.icons;
        ExpressiveColors.Bar ink = colors.bar(kind, look.fill);
        for (int i = 0; i < count; i++) {
            View tab = tabs[i];
            View icon = iconOf(tab);
            float ix = tab.getWidth() / 2f, iy = tab.getHeight() / 2f;
            if (icon != null) {
                // Where the icon sits in its tab, whatever Instagram put around it.
                ix = icon.getWidth() / 2f;
                iy = icon.getHeight() / 2f;
                for (View v = icon; v != tab && v != null; v = v.getParent() instanceof View ? (View) v.getParent() : null) {
                    ix += v.getLeft();
                    iy += v.getTop();
                }
            }
            float alpha = at.alpha[i];
            // Gone with the bar folded: moved out of the way too, or it would still take touches.
            float dx = alpha <= 0.01f ? -3f * bar.getRootView().getWidth() : at.icon[i] - tab.getLeft() - ix;
            // Scaled around its icon, which stays where it's put.
            tab.setPivotX(ix);
            tab.setPivotY(iy);
            tab.setScaleX(scale);
            tab.setScaleY(scale);
            tab.setTranslationX(dx);
            tab.setTranslationY(cy - tab.getTop() - iy);
            tab.setAlpha(alpha);
            color(icon, kind == ExpressiveLayout.GLOW ? colors.glowIcon(at.on[i], ExpressiveGlow.shape(at))
                    : ink.icon(at.on[i]));
        }
    }

    private View iconOf(View tab) {
        Icon own = ownIcon(tab);
        if (own != null) return (View) own;
        View icon = iconId == 0 ? null : tab.findViewById(iconId);
        return icon != null || avatarId == 0 ? icon : tab.findViewById(avatarId);
    }

    private void color(View view, int color) {
        if (view instanceof Icon) {
            ((Icon) view).ink(color);
            return;
        }
        if (!(view instanceof ImageView)) return;
        ImageView icon = (ImageView) view;
        // Only an icon Instagram tints: one in its own colors (the profile picture) is left alone.
        if (icon.getImageTintList() == null) return;
        // On the picture that shows, not on the icon: an icon is a selected and an unselected one in
        // a DrawableContainer, and once that has had a filter it never again hands its tint to the
        // one it changes to. Back in another style, icons then kept old colors (white, or black).
        Drawable own = icon.getDrawable();
        Drawable picture = own != null ? own.getCurrent() : null;
        if (picture == null) return;
        Integer now = filterColors.get(picture);
        ColorFilter on = picture.getColorFilter();
        // Some pictures don't tell their filter.
        if (now != null && now == color && (on == null || on == filters.get(picture))) return;
        // Over Instagram's tint, not in its place: taken off again, the icon is as it was.
        PorterDuffColorFilter filter = new PorterDuffColorFilter(color, PorterDuff.Mode.SRC_IN);
        filters.put(picture, filter);
        filterColors.put(picture, color);
        picture.setColorFilter(filter);
    }

    /** Another style was picked: Instagram's tabs go back to how it has them. */
    void release() {
        if (!shown) return;
        shown = false;
        drawnFor = 0;
        bounds.setEmpty();
        for (int i = 0; i < bar.getChildCount(); i++) {
            View tab = bar.getChildAt(i);
            tab.setTranslationX(0f);
            tab.setTranslationY(0f);
            tab.setAlpha(1f);
            tab.setScaleX(1f);
            tab.setScaleY(1f);
            View icon = iconOf(tab);
            if (icon instanceof Icon) ((Icon) icon).ink(0);
        }
        for (java.util.Map.Entry<Drawable, PorterDuffColorFilter> e : filters.entrySet()) {
            Drawable picture = e.getKey();
            if (picture == null) continue;
            ColorFilter on = picture.getColorFilter();
            if (on == null || on == e.getValue()) picture.setColorFilter(null);
        }
        filters.clear();
        filterColors.clear();
        springs.clear();
        painter.glow.reset();
        at.split = 0f;
    }

    void draw(Canvas canvas) {
        if (!shown || count == 0 || at.count != count) return;
        CharSequence[] shownNames = at.kind == ExpressiveLayout.NAMED
                || at.kind == ExpressiveLayout.DOCKED && docksNames ? names : null;
        if (at.kind == ExpressiveLayout.GLOW) {
            bar.getLocationInWindow(place);
            painter.glow.drawEdges(canvas, colors.dark, -place[0], -place[1], bar.getRootView().getWidth() - place[0], bottom);
        }
        painter.draw(canvas, at, colors, which, shownNames, fontScale(), rtl, top, bottom);
    }
}
