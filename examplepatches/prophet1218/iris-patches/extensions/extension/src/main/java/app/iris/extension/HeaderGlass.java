package app.iris.extension;

import android.app.Activity;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;

import java.util.Collections;
import java.util.Set;
import java.util.WeakHashMap;

/**
 * Glass top bar: Instagram's header ("action_bar_container": logo / title, +, heart) becomes a
 * band of liquid glass that runs up through the status bar. The feed underneath is blurred by the
 * lens; the header's own icons and text are drawn again, crisp, on top of the glass (the original
 * header is made invisible, but keeps working: taps still go to it).
 */
final class HeaderGlass {
    private final Activity act;
    private final FrameLayout decor;
    private final View content;
    private final float d;
    /** Instagram's top bars, Home's first ("main_feed_action_bar", found thanks to HushGram). */
    private final int[] headerIds;
    private final FeedReach reach = new FeedReach();
    private View header;
    private final Ghost ghost;
    private final Set<Drawable> cleared = Collections.newSetFromMap(new WeakHashMap<>());
    private GlassSkin frost;
    private boolean night;
    private boolean lensOn;
    private final int[] loc = new int[2];
    private final int[] loc2 = new int[2];
    /** The band in content coordinates (empty = no band). */
    private float bandBottom = 0f;
    /** The floating glass capsule behind the header, in content coordinates. */
    private final android.graphics.RectF cap = new android.graphics.RectF();
    private boolean visible = false;

    HeaderGlass(Activity a, FrameLayout decor, View content, boolean night, boolean lensOn, int insertAt) {
        this.act = a;
        this.decor = decor;
        this.content = content;
        this.d = a.getResources().getDisplayMetrics().density;
        this.night = night;
        this.lensOn = lensOn;
        // Home, profile, search and messages each have their own top bar (from the view dumps);
        // the generic action_bar_container last, it can sit hidden behind them
        // only Home's top bar gets glass; the other pages stay as Instagram made them
        String[] names = {"main_feed_action_bar"};
        headerIds = new int[names.length];
        for (int i = 0; i < names.length; i++) headerIds[i] = a.getResources().getIdentifier(names[i], "id", a.getPackageName());
        ghost = new Ghost(a);
        decor.addView(ghost, insertAt, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        // the same glass skin as the bottom bar, as a full-width band
        frost = GlassSkin.forSurface(d, night, lensOn);
        frost.cornerRadius = 0f;
    }

    private boolean headerOn = false;

    /**
     * Called every frame; puts the band into lens slot [slot]. [statusTop]: height of the status
     * bar; [statusBand]: the page under the status bar is scrolled, so the status bar gets glass
     * even when Instagram has hidden its header.
     */
    void frame(LensEffect lens, int slot, int statusTop, boolean statusBand) {
        View found = null;
        for (int id : headerIds) {
            if (id == 0) continue;
            View v = decor.findViewById(id);
            if (v != null && v.isShown() && v.getWidth() > 0 && v.getHeight() > 0 && onScreen(v)) { found = v; break; }
        }
        if (header != null && header != found) unhide();
        current = null;
        currentBar = null;
        header = found;
        View h = header;
        // Home: let the feed run on behind the status bar, so the glass there has posts under it
        if (h != null && statusTop > 0) reach.reach(h, statusTop);
        float bottom = 0f;
        headerOn = h != null && h.isShown() && h.getWidth() > 0 && h.getHeight() > 0;
        if (headerOn && android.os.Build.VERSION.SDK_INT >= 33 && !isHome(h)) {
            // a bar Instagram keeps redrawing: glass background, the bar itself stays visible
            unhide();
            pin(h);
            glaze(h);
            h.invalidate();
            headerOn = false;
            bottom = 0f;
            if (lens != null) lens.clearSlot(slot);
        } else if (headerOn) {
            pin(h);
            clearBackgrounds(h, 0);
            hide(h);
            h.getLocationInWindow(loc);
            content.getLocationInWindow(loc2);
            bottom = loc[1] - loc2[1] + h.getHeight() * h.getScaleY();
            headerOn = bottom > statusTop + 1f;
        }
        bandBottom = Math.max(0f, bottom);
        if (headerOn) {
            // a full-width band from the top of the screen to the header's bottom, with the bottom
            // bar's glass: its rounded corners are pushed off screen, so only the bottom edge bends
            // the picture and carries the edge light
            float r = 24f * d;
            cap.set(-r - 4f * d, -r - 4f * d, content.getWidth() + r + 4f * d, bandBottom);
        }
        boolean wasVisible = visible;
        visible = headerOn;
        if (lens != null) {
            if (headerOn) lens.setSlot(slot, cap.left, cap.top, cap.right, cap.bottom, 24f * d, 2f * d, 1f, 0f);
            else lens.clearSlot(slot);
            // under the status bar: Lucent's soft blur that the page flows into
            int tint = night ? Color.argb(90, 0, 0, 0) : Color.argb(70, 255, 255, 255);
            if (statusBand && statusTop > 0) lens.setTop(statusTop, 18f * d, 12f * d, tint);
            else lens.setTop(0f, 0f, 0f, 0);
        }
        // the overlay is drawn again only when something it shows changed: invalidating it on
        // every frame kept the whole window redrawing all the time (battery, heat)
        int state = 1;
        if (visible) {
            h.getLocationInWindow(loc);
            state = 31 * state + loc[0];
            state = 31 * state + loc[1];
            state = 31 * state + h.getWidth();
            state = 31 * state + h.getHeight();
            state = 31 * state + Float.floatToIntBits(h.getScaleX());
            state = 31 * state + Float.floatToIntBits(cap.bottom);
            state = 31 * state + System.identityHashCode(h);
            content.getLocationInWindow(loc2);
            state = 31 * state + loc2[0];
            state = 31 * state + loc2[1];
            // what Instagram does with the parts (an alpha change doesn't mark a view dirty)
            state = 31 * state + Float.floatToIntBits(igAlpha(h));
            if (h instanceof ViewGroup) {
                ViewGroup g = (ViewGroup) h;
                for (int i = 0; i < g.getChildCount(); i++) {
                    View c = g.getChildAt(i);
                    state = 31 * state + c.getVisibility();
                    state = 31 * state + Float.floatToIntBits(igAlpha(c));
                    state = 31 * state + c.getLeft();
                    state = 31 * state + c.getTop();
                    state = 31 * state + c.getWidth();
                    state = 31 * state + Float.floatToIntBits(c.getTranslationX());
                    state = 31 * state + Float.floatToIntBits(c.getTranslationY());
                }
            }
        }
        if (wasVisible != visible || state != lastState || (visible && dirty(h, 0))) ghost.invalidate();
        lastState = state;
    }

    private int lastState = 0;

    /** Whether Instagram changed anything in the header since it was last drawn. */
    private static boolean dirty(View v, int depth) {
        if (v.isDirty()) return true;
        if (depth < 4 && v instanceof ViewGroup) {
            ViewGroup g = (ViewGroup) v;
            for (int i = 0; i < g.getChildCount(); i++) if (dirty(g.getChildAt(i), depth + 1)) return true;
        }
        return false;
    }

    /** The views made invisible here, with the alpha Instagram gave them (restored later). */
    private final WeakHashMap<View, Float> hidden = new WeakHashMap<>();
    private final WeakHashMap<View, BackdropGlass> glazed = new WeakHashMap<>();
    /** The glazed bar showing now, whose status bar part the overlay draws. */
    private BackdropGlass current;
    private View currentBar;

    /**
     * Whether [v] is across the screen: Instagram keeps the other tabs' pages laid out beside the
     * one showing (isShown() is true for them too), so Home's header was found on every tab.
     */
    private boolean onScreen(View v) {
        v.getLocationInWindow(loc);
        return Math.abs(loc[0]) < Math.max(1, v.getWidth() / 2);
    }

    private boolean isHome(View h) {
        try {
            return "main_feed_action_bar".equals(act.getResources().getResourceEntryName(h.getId()));
        } catch (Throwable t) {
            return false;
        }
    }

    private void glaze(View h) {
        BackdropGlass g = glazed.get(h);
        if (g == null) {
            g = new BackdropGlass(h, d, night);
            glazed.put(h, g);
        }
        if (h.getBackground() != g) h.setBackground(g);
        // reach up behind the status bar: the bar's distance to the top of the window, with the
        // parents up there no longer clipping it
        h.getLocationInWindow(loc);
        int up = Math.max(0, loc[1]);
        if (g.extraTop != up) {
            g.extraTop = up;
            h.invalidate();
        }
        current = g;
        currentBar = h;
        // backgrounds inside the bar as wide as it would cover the glass
        if (h instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) h;
            for (int i = 0; i < vg.getChildCount(); i++) {
                View c = vg.getChildAt(i);
                if (c.getWidth() >= h.getWidth() - 2) clearBackgrounds(c, 1);
            }
        }
    }

    private final WeakHashMap<ViewGroup, boolean[]> unclipped = new WeakHashMap<>();

    private void unclipUp(View h) {
        Object p = h.getParent();
        for (int i = 0; i < 24 && p instanceof ViewGroup; i++) {
            ViewGroup g = (ViewGroup) p;
            if (!unclipped.containsKey(g)) unclipped.put(g, new boolean[]{g.getClipChildren(), g.getClipToPadding()});
            if (g.getClipChildren()) g.setClipChildren(false);
            if (g.getClipToPadding()) g.setClipToPadding(false);
            g.getLocationInWindow(loc2);
            if (loc2[1] <= 0) break;
            p = g.getParent();
        }
    }

    /** Where a pinned bar sits in its parent when it is fully showing. */
    private final WeakHashMap<View, Integer> pinnedTop = new WeakHashMap<>();

    /**
     * Profile and search slide their top bar away while the page scrolls down; it stays put here,
     * with the page scrolling under the glass.
     */
    private void pin(View h) {
        String name;
        try { name = act.getResources().getResourceEntryName(h.getId()); } catch (Throwable t) { return; }
        if (!"profile_action_bar".equals(name) && !"explore_action_bar".equals(name) && !"main_feed_action_bar".equals(name)) return;
        if (h.getTranslationY() != 0f) h.setTranslationY(0f);
        Integer top = pinnedTop.get(h);
        if (top == null || h.getTop() < top) {
            // the first place it was seen whole (or a higher one Instagram laid it out at)
            if (top == null) pinnedTop.put(h, h.getTop());
            top = pinnedTop.get(h);
        }
        if (h.getTop() != top) h.offsetTopAndBottom(top - h.getTop());
        if (h.getAlpha() < 1f) h.setAlpha(1f);
    }

    private void unglaze() {
        for (java.util.Map.Entry<ViewGroup, boolean[]> e : unclipped.entrySet()) {
            try {
                e.getKey().setClipChildren(e.getValue()[0]);
                e.getKey().setClipToPadding(e.getValue()[1]);
            } catch (Throwable ignored) { }
        }
        unclipped.clear();
        for (java.util.Map.Entry<View, BackdropGlass> e : glazed.entrySet()) {
            try {
                if (e.getKey().getBackground() == e.getValue()) e.getKey().setBackground(e.getValue().original);
            } catch (Throwable ignored) { }
        }
        glazed.clear();
    }

    /**
     * Makes the header and each view directly in it invisible: on some pages Instagram sets the
     * header's own alpha back every frame, but not its children's.
     */
    private void hide(View h) {
        hideOne(h);
        if (h instanceof ViewGroup) {
            ViewGroup g = (ViewGroup) h;
            for (int i = 0; i < g.getChildCount(); i++) hideOne(g.getChildAt(i));
        }
    }

    private void hideOne(View v) {
        float a = v.getAlpha();
        // a non-zero alpha is Instagram's (ours is 0); a view first seen at 0 was hidden by Instagram
        if (a != 0f || !hidden.containsKey(v)) hidden.put(v, a);
        if (a != 0f) v.setAlpha(0f);
    }

    /** The alpha Instagram wants for [v] (1 if it isn't one of ours). */
    private float igAlpha(View v) {
        Float a = hidden.get(v);
        return a == null ? 1f : a;
    }

    private void unhide() {
        for (java.util.Map.Entry<View, Float> e : hidden.entrySet()) {
            try { e.getKey().setAlpha(e.getValue()); } catch (Throwable ignored) { }
        }
        hidden.clear();
    }

    /** No top glass (e.g. on Reels): Instagram's header shows as it is. */
    void off(LensEffect lens, int slot) {
        unhide();
        boolean was = visible || header != null;
        header = null;
        headerOn = false;
        visible = false;
        if (lens != null) {
            lens.clearSlot(slot);
            lens.setTop(0f, 0f, 0f, 0);
        }
        if (was) ghost.invalidate();
        lastState = 0;
    }

    /** No top glass, only Lucent's blur under the status bar while the page is scrolled. */
    void statusOnly(LensEffect lens, int slot, int statusTop, boolean statusBand) {
        off(lens, slot);
        if (lens != null && statusBand && statusTop > 0) {
            int tint = night ? Color.argb(90, 0, 0, 0) : Color.argb(70, 255, 255, 255);
            lens.setTop(statusTop, 18f * d, 12f * d, tint);
        }
    }

    /** Makes the header's backgrounds transparent, so the glass shows through. */
    private void clearBackgrounds(View v, int depth) {
        Drawable bg = v.getBackground();
        if (bg != null && !cleared.contains(bg)) {
            Drawable m = bg.mutate();
            m.setAlpha(0);
            cleared.add(m);
            cleared.add(bg);
        }
        if (depth < 3 && v instanceof ViewGroup) {
            ViewGroup g = (ViewGroup) v;
            for (int i = 0; i < g.getChildCount(); i++) {
                View c = g.getChildAt(i);
                // only the frames that span the whole header, not the buttons
                if (c.getWidth() >= v.getWidth() - 2) clearBackgrounds(c, depth + 1);
            }
        }
    }

    void restore() {
        try {
            unhide();
            unglaze();
            reach.retreat();
            for (Drawable dr : cleared) dr.setAlpha(255);
            decor.removeView(ghost);
        } catch (Throwable ignored) { }
    }

    /** Draws the frost of the band and the header's content on top of it. */
    private final class Ghost extends View {
        private final int[] own = new int[2];
        private final int[] hl = new int[2];

        Ghost(Context c) {
            super(c);
            setClickable(false);
            setFocusable(false);
            setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
        }

        @Override
        public boolean onTouchEvent(android.view.MotionEvent e) { return false; }

        @Override
        protected void onDraw(Canvas canvas) {
            View h = header;
            BackdropGlass bg = current;
            View gb = currentBar;
            if (bg != null && gb != null && bg.recorded && bg.extraTop > 0 && gb.isAttachedToWindow()) {
                getLocationInWindow(own);
                gb.getLocationInWindow(hl);
                float top = hl[1] - own[1];
                int s = canvas.save();
                canvas.clipRect(0f, top - bg.extraTop, getWidth(), top);
                canvas.translate(hl[0] - own[0], top - bg.extraTop);
                canvas.drawRenderNode(bg.node);
                canvas.restoreToCount(s);
                bg.skin.setBounds(hl[0] - own[0], Math.round(top - bg.extraTop), hl[0] - own[0] + gb.getWidth(), Math.round(top));
                bg.skin.draw(canvas);
                bg.skin.setBounds(0, 0, gb.getWidth(), gb.getHeight());
            }
            if (!visible) return;
            getLocationInWindow(own);
            content.getLocationInWindow(loc2);
            float top = loc2[1] - own[1];
            float left = loc2[0] - own[0];
            frost.setBounds(Math.round(left), Math.round(top) - 4, Math.round(left) + getWidth(), Math.round(top + cap.bottom));
            frost.draw(canvas);
            if (!headerOn || h == null) return;
            float ha = igAlpha(h);
            if (ha <= 0.004f) return;
            h.getLocationInWindow(hl);
            int s = canvas.save();
            canvas.translate(hl[0] - own[0], hl[1] - own[1]);
            canvas.scale(h.getScaleX(), h.getScaleY());
            if (ha < 1f) canvas.saveLayerAlpha(0f, 0f, h.getWidth(), h.getHeight(), Math.round(255 * ha));
            if (h instanceof ViewGroup) {
                ViewGroup g = (ViewGroup) h;
                for (int i = 0; i < g.getChildCount(); i++) {
                    View c = g.getChildAt(i);
                    if (c.getVisibility() != View.VISIBLE || c.getWidth() == 0) continue;
                    // a part Instagram keeps hidden stays hidden here too
                    float ca = igAlpha(c);
                    if (ca <= 0.004f) continue;
                    // e.g. search's status bar backing, pushed up above the bar: not on the glass
                    if (c.getTop() + c.getTranslationY() + c.getHeight() <= 1f) continue;
                    int cs = canvas.save();
                    canvas.translate(c.getLeft() + c.getTranslationX() - g.getScrollX(), c.getTop() + c.getTranslationY() - g.getScrollY());
                    canvas.scale(c.getScaleX(), c.getScaleY());
                    if (ca < 1f) canvas.saveLayerAlpha(0f, 0f, c.getWidth(), c.getHeight(), Math.round(255 * ca));
                    c.draw(canvas);
                    canvas.restoreToCount(cs);
                }
            } else {
                h.draw(canvas);
            }
            canvas.restoreToCount(s);
        }
    }
}
