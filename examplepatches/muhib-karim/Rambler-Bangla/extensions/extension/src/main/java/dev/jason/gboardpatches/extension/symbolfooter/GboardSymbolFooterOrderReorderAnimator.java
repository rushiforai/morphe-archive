package dev.jason.gboardpatches.extension.symbolfooter;

import android.content.Context;
import android.util.Log;
import android.view.*;
import android.view.animation.OvershootInterpolator;
import java.util.*;

public final class GboardSymbolFooterOrderReorderAnimator {
    private static final String TAG = "GboardPatches";
    private static final long SIBLING_DURATION_MS = 420L;
    private static final float SIBLING_OVERSHOOT = 0.9f;
    public GboardSymbolFooterOrderReorderAnimator() {}
    GboardSymbolFooterOrderReorderAnimator(Context context) {}

    public List<RowPosition> capture(ViewGroup host, View excludedView) {
        ArrayList<RowPosition> positions = new ArrayList<>();
        if (host == null) return positions;
        for (int i = 0; i < host.getChildCount(); i++) {
            View c = host.getChildAt(i); if (c != null && c != excludedView) positions.add(new RowPosition(c, c.getTop() + c.getTranslationY()));
        }
        return positions;
    }

    public void animateToNewLayout(ViewGroup host, List<RowPosition> prev, View excluded) {
        try {
            if (host == null || prev == null || prev.isEmpty()) return;
            host.getViewTreeObserver().addOnPreDrawListener(new ViewTreeObserver.OnPreDrawListener() {
                @Override public boolean onPreDraw() {
                    if (host.getViewTreeObserver().isAlive()) host.getViewTreeObserver().removeOnPreDrawListener(this);
                    runAnimation(host, prev, excluded); return true;
                }
            });
        } catch (Throwable t) { Log.w(TAG, "Failed to animate expression footer row reorder", t); }
    }

    public void cancel(ViewGroup host) {
        try {
            if (host == null) return;
            for (int i = 0; i < host.getChildCount(); i++) {
                View c = host.getChildAt(i); if (c != null) { c.animate().cancel(); c.setTranslationY(0f); }
            }
        } catch (Throwable t) { Log.w(TAG, "Failed to cancel expression footer reorder animation", t); }
    }

    private void runAnimation(ViewGroup host, List<RowPosition> prev, View excluded) {
        try {
            for (RowPosition pos : prev) {
                View child = pos != null ? pos.view : null;
                if (child == null || child == excluded || child.getParent() != host) continue;
                float delta = pos.visualTop - child.getTop(); child.animate().cancel();
                if (Math.abs(delta) < 0.5f) { child.setTranslationY(0f); continue; }
                child.setTranslationY(delta);
                child.animate().translationY(0f).setDuration(SIBLING_DURATION_MS).setInterpolator(new OvershootInterpolator(SIBLING_OVERSHOOT)).start();
            }
        } catch (Throwable t) { Log.w(TAG, "Failed to run expression footer reorder animation", t); }
    }

    public static final class RowPosition {
        final View view; final float visualTop;
        RowPosition(View view, float visualTop) { this.view = view; this.visualTop = visualTop; }
    }
}
