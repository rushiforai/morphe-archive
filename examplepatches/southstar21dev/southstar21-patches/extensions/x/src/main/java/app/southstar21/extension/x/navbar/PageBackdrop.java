package app.southstar21.extension.x.navbar;

import android.graphics.Canvas;
import android.graphics.RenderNode;
import android.os.Build;
import android.view.View;
import android.view.ViewParent;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import app.southstar21.extension.shared.bar.BarBackdrop;

/**
 * The page behind the bar, as X records it for its own glass. Drawing that recording again costs next to
 * nothing, and our view is never part of it, so the bar can't end up drawing itself.
 */
final class PageBackdrop extends BarBackdrop {
    /** Stands for us among the watchers: X only records the page while it has some. */
    private final Object watcher = new Object();
    private final PageWatch watch = new PageWatch();
    private Object haze;
    private List<?> areas;
    /** The areas that have {@link #watcher}, in X's order. */
    private final List<Object> watched = new ArrayList<>();
    /** What the bar draws in, and the view X draws its page in. */
    private View host, page;
    private final int[] at = new int[2], origin = new int[2];
    /** Where each area begins from the host, as of when the page last was where it rests: x and y in turn. */
    private float[] from = new float[2];
    private int known;
    private boolean moved;

    /** The bar stands in {@code place} now, which is in the window, and draws in {@code host} in it. */
    void standIn(View place, View host) {
        this.host = host;
        page = pageOf(place);
    }

    /** The view X's page is drawn in: Compose keeps views in a holder each, those in one container, and that in its own view. */
    private static View pageOf(View place) {
        ViewParent up = place.getParent();
        for (int i = 0; i < 2 && up != null; i++) up = up.getParent();
        return up instanceof View ? (View) up : place.getRootView();
    }

    /** @param haze X's recordings, or null where it makes none (Grok's page) or nothing shows them */
    void follow(Object haze) {
        if (this.haze == haze) return;
        leave();
        this.haze = haze;
        areas = haze == null ? null : Bridge.areas(haze);
        if (haze != null) {
            Set<Object> demand = Bridge.demand(haze);
            if (demand != null) demand.add(watcher);
        }
        enter();
        changed();
    }

    void leave() {
        for (Object area : watched) {
            Set<Object> watchers = Bridge.watchers(area);
            if (watchers != null) watchers.remove(watcher);
        }
        watched.clear();
        Set<Object> demand = haze == null ? null : Bridge.demand(haze);
        if (demand != null) demand.remove(watcher);
        haze = null;
        areas = null;
        known = 0;
    }

    private void enter() {
        if (areas == null) return;
        for (int i = 0; i < areas.size(); i++) {
            Object area = areas.get(i);
            Set<Object> watchers = Bridge.watchers(area);
            if (watchers != null) watchers.add(watcher);
            watched.add(area);
        }
    }

    /** Whether X still has the areas we watch: another page brings its own. */
    private boolean known() {
        if (areas.size() != watched.size()) return false;
        for (int i = 0; i < watched.size(); i++) if (areas.get(i) != watched.get(i)) return false;
        return true;
    }

    /**
     * Before each frame.
     *
     * @param own   the bar asked for a frame since the last one
     * @param moved the page isn't where it rests, and may be smaller than it is: places in the window say
     *              nothing about places on the page then
     */
    void beforeFrame(boolean own, boolean moved) {
        this.moved = moved;
        if (areas == null || host == null) return;
        if (!known()) {
            Object same = haze;
            follow(null);
            follow(same);
        }
        host.getLocationInWindow(at);
        long recordings = 0, where = at[0] * 31L + at[1];
        for (int i = 0; i < watched.size(); i++) {
            Object area = watched.get(i);
            recordings = recordings * 31 + Bridge.recordings(area);
            where = where * 31 + Bridge.placeInPage(area);
        }
        if (watch.changed(recordings, where, page.isDirty(), own)) changed();
    }

    /** Called while Android draws the bar's own views, where nothing around them could catch what goes wrong. */
    @Override
    public boolean draw(Canvas canvas) {
        int save = canvas.getSaveCount();
        try {
            return drawPage(canvas);
        } catch (Throwable t) {
            canvas.restoreToCount(save);
            NavBar.stopped("Drawing the page behind the bar", t);
            return false;
        }
    }

    private void note(int area, float x, float y) {
        if (from.length < 2 * area + 2) from = java.util.Arrays.copyOf(from, 2 * area + 2);
        from[2 * area] = x;
        from[2 * area + 1] = y;
        if (area == known) known++;
    }

    private boolean drawPage(Canvas canvas) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) return false;
        if (areas == null || host == null || !canvas.isHardwareAccelerated()) return false;
        host.getLocationInWindow(at);
        page.getLocationInWindow(origin);
        float left = at[0] - origin[0], top = at[1] - origin[1];
        boolean drawn = false;
        for (int i = 0; i < areas.size(); i++) {
            Object area = areas.get(i);
            Object recorded = Bridge.renderNode(area);
            long where = Bridge.placeInPage(area);
            if (!(recorded instanceof RenderNode) || !Packed.known(where)) continue;
            RenderNode node = (RenderNode) recorded;
            if (!node.hasDisplayList()) continue;
            int save = canvas.save();
            // The node keeps X's own position.
            if (!moved || i >= known) note(i, Packed.x(where) - left, Packed.y(where) - top);
            canvas.translate(from[2 * i] - node.getLeft(), from[2 * i + 1] - node.getTop());
            canvas.drawRenderNode(node);
            canvas.restoreToCount(save);
            drawn = true;
        }
        return drawn;
    }
}
