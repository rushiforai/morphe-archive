package dev.jason.gboardpatches.extension.symbolfooter;

import android.graphics.*;
import android.util.Log;
import android.view.*;
import android.view.animation.PathInterpolator;
import android.widget.ImageView;

public final class GboardSymbolFooterOrderDragOverlay {
    private static final String TAG = "GboardPatches";
    private static final PathInterpolator EASE_OUT = new PathInterpolator(0.22f, 1f, 0.36f, 1f);
    private final ViewGroup host; private final ImageView overlayView; private final Bitmap bitmap;
    private final float touchOffsetY; private final int height;

    private GboardSymbolFooterOrderDragOverlay(ViewGroup h, ImageView iv, Bitmap b, float o, int ht) {
        host = h; overlayView = iv; bitmap = b; touchOffsetY = o; height = ht;
    }

    public static GboardSymbolFooterOrderDragOverlay attach(ViewGroup host, View source, float rawY) {
        try {
            if (host == null || source == null || source.getWidth() <= 0 || source.getHeight() <= 0) return null;
            Bitmap bitmap = Bitmap.createBitmap(source.getWidth(), source.getHeight(), Bitmap.Config.ARGB_8888);
            source.draw(new Canvas(bitmap));
            ImageView iv = new ImageView(source.getContext()); iv.setImageBitmap(bitmap); iv.setScaleType(ImageView.ScaleType.FIT_XY);
            iv.measure(View.MeasureSpec.makeMeasureSpec(source.getWidth(), View.MeasureSpec.EXACTLY),
                    View.MeasureSpec.makeMeasureSpec(source.getHeight(), View.MeasureSpec.EXACTLY));
            iv.layout(0, 0, source.getWidth(), source.getHeight());
            int[] hostLoc = screenLoc(host), srcLoc = screenLoc(source);
            iv.setX(srcLoc[0] - hostLoc[0]); iv.setY(srcLoc[1] - hostLoc[1]);
            iv.setScaleX(1.02f); iv.setScaleY(1.02f); iv.setAlpha(0.98f);
            host.getOverlay().add(iv);
            return new GboardSymbolFooterOrderDragOverlay(host, iv, bitmap, rawY - srcLoc[1], source.getHeight());
        } catch (Throwable t) { Log.w(TAG, "Failed to attach expression footer drag overlay", t); return null; }
    }

    public void updateRawY(float rawY) {
        try { if (overlayView != null) overlayView.setY(rawY - screenLoc(host)[1] - touchOffsetY); }
        catch (Throwable t) { Log.w(TAG, "Failed to update expression footer drag overlay", t); }
    }
    public float topInHost() { return overlayView != null ? overlayView.getY() : 0f; }
    public float bottomInHost() { return topInHost() + height; }

    public void animateTo(View targetView, Runnable endAction) {
        try {
            if (overlayView == null || targetView == null) { remove(); if (endAction != null) endAction.run(); return; }
            float targetY = (screenLoc(targetView)[1] - screenLoc(host)[1]) + targetView.getTranslationY();
            long duration = Math.max(180L, Math.min(360L, 190L + Math.round(Math.abs(targetY - overlayView.getY()) * 0.35f)));
            overlayView.animate().y(targetY).scaleX(1f).scaleY(1f).alpha(1f).setDuration(duration).setInterpolator(EASE_OUT)
                    .withEndAction(() -> { remove(); if (endAction != null) endAction.run(); }).start();
        } catch (Throwable t) { Log.w(TAG, "Failed to animate expression footer drag overlay", t); remove(); if (endAction != null) endAction.run(); }
    }

    public void remove() {
        try {
            if (host != null && overlayView != null) { host.getOverlay().remove(overlayView); overlayView.setImageBitmap(null); }
            if (bitmap != null && !bitmap.isRecycled()) bitmap.recycle();
        } catch (Throwable t) { Log.w(TAG, "Failed to remove expression footer drag overlay", t); }
    }

    private static int[] screenLoc(View view) { int[] loc = new int[2]; view.getLocationOnScreen(loc); return loc; }
}
