package app.iris.extension;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Path;
import android.graphics.Rect;
import android.graphics.RectF;
import android.view.View;

import java.util.List;

/**
 * The tab icons as seen through the pressed capsule (Lucent's GhostLayer): drawn over the bar,
 * clipped to the capsule and magnified around its centre, while the real icons are cut away
 * exactly under it. So the drop sits in front of the icons and magnifies them.
 */
final class GhostIcons extends View {
    List<? extends View> icons;
    /** The red dots over the icons (drawn after them, with their own fading). */
    List<? extends View> badges;
    final RectF capWin = new RectF();
    float magnify = 1f;
    boolean on = false;
    private final int[] own = new int[2];
    private final int[] loc = new int[2];
    private final Path path = new Path();
    private final float inset;

    GhostIcons(Context c) {
        super(c);
        setClickable(false);
        setFocusable(false);
        setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
        inset = c.getResources().getDisplayMetrics().density * 1.5f;
    }

    @Override
    public boolean onTouchEvent(android.view.MotionEvent e) { return false; }

    private static float scaleX(View v) {
        float s = 1f;
        Object p = v;
        while (p instanceof View) { s *= ((View) p).getScaleX(); p = ((View) p).getParent(); }
        return s;
    }

    private static float scaleY(View v) {
        float s = 1f;
        Object p = v;
        while (p instanceof View) { s *= ((View) p).getScaleY(); p = ((View) p).getParent(); }
        return s;
    }

    @Override
    protected void onDraw(Canvas canvas) {
        if (!on || icons == null || capWin.isEmpty()) return;
        getLocationInWindow(own);
        float cl = capWin.left - own[0] + inset, ct = capWin.top - own[1] + inset;
        float cr = capWin.right - own[0] - inset, cb = capWin.bottom - own[1] - inset;
        if (cr <= cl || cb <= ct) return;
        int save = canvas.save();
        path.reset();
        float r = (cb - ct) / 2f;
        path.addRoundRect(cl, ct, cr, cb, r, r, Path.Direction.CW);
        canvas.clipPath(path);
        canvas.scale(magnify, magnify, (cl + cr) / 2f, (ct + cb) / 2f);
        drawAll(canvas, icons);
        drawAll(canvas, badges);
        canvas.restoreToCount(save);
    }

    private void drawAll(Canvas canvas, List<? extends View> views) {
        if (views == null) return;
        for (View v : views) {
            if (!v.isAttachedToWindow() || v.getWidth() == 0 || v.getVisibility() != View.VISIBLE || v.getAlpha() <= 0f) continue;
            v.getLocationInWindow(loc);
            int s2 = canvas.save();
            canvas.translate(loc[0] - own[0], loc[1] - own[1]);
            canvas.scale(scaleX(v), scaleY(v));
            if (v.getAlpha() < 1f) canvas.saveLayerAlpha(0f, 0f, v.getWidth(), v.getHeight(), Math.round(255 * v.getAlpha()));
            v.draw(canvas);
            canvas.restoreToCount(s2);
        }
    }

    /** Cuts the part of [v] under the capsule away (or shows all of it when [cut] is false). */
    static void cutUnder(View v, RectF capWin, boolean cut, int[] tmp) {
        if (!cut || capWin.isEmpty() || v.getWidth() == 0) {
            if (v.getClipBounds() != null) v.setClipBounds(null);
            return;
        }
        v.getLocationInWindow(tmp);
        float s = scaleX(v);
        float l = (capWin.left - tmp[0]) / s, r = (capWin.right - tmp[0]) / s;
        int w = v.getWidth(), h = v.getHeight();
        Rect rect;
        if (r <= 0f || l >= w) rect = null;
        else if (l <= 0f && r >= w) rect = new Rect(0, 0, 0, 0);
        else if (l <= 0f) rect = new Rect(Math.max(0, Math.min(w, (int) Math.ceil(r))), 0, w, h);
        else rect = new Rect(0, 0, Math.max(0, Math.min(w, (int) l)), h);
        v.setClipBounds(rect);
    }
}
