package app.template.extension.zalo.vault;

import android.annotation.SuppressLint;
import android.content.Context;
import android.view.GestureDetector;
import android.view.MotionEvent;
import android.view.ScaleGestureDetector;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;

import java.util.function.IntPredicate;

/**
 * Where a preview shows its file. A photo gets pinch and double-tap zoom, as in the PDF viewer; at normal size a
 * sideways swipe asks for the next one. Anything else keeps its own touches.
 */
@SuppressLint("ViewConstructor")
final class VaultPhotoStage extends FrameLayout {
    private static final float MAX_ZOOM = 4f;
    private static final float DOUBLE_TAP_ZOOM = 2.5f;
    private static final int SLIDE_MS = 200;

    /** Shows the file 1 after or -1 before this one; false when it stays. Null when there is nothing to swipe to. */
    private final IntPredicate onSwipe;
    private final GestureDetector gestures;
    private final ScaleGestureDetector scaleGestures;
    private ImageView photo;
    private float zoom = 1f;
    private float panX;
    private float panY;
    /** How far the finger pulled the content sideways. */
    private float drag;
    private boolean flung;
    /** A finger left over from a pinch does not swipe. */
    private boolean pinched;

    VaultPhotoStage(Context context, IntPredicate onSwipe) {
        super(context);
        this.onSwipe = onSwipe;
        gestures = new GestureDetector(context, new GestureDetector.SimpleOnGestureListener() {
            @Override
            public boolean onDown(MotionEvent event) {
                return true;
            }

            @Override
            public boolean onScroll(MotionEvent first, MotionEvent event, float dx, float dy) {
                if (zoom > 1f) {
                    move(panX - dx, panY - dy);
                } else if (onSwipe != null && !pinched && getChildCount() > 0) {
                    drag -= dx;
                    getChildAt(0).setTranslationX(drag);
                }
                return true;
            }

            @Override
            public boolean onFling(MotionEvent first, MotionEvent event, float vx, float vy) {
                flung = Math.abs(vx) > Math.abs(vy) && vx * drag > 0;
                return true;
            }

            @Override
            public boolean onDoubleTap(MotionEvent event) {
                zoomAround(zoom > 1.01f ? 1f : DOUBLE_TAP_ZOOM, event.getX(), event.getY());
                return true;
            }
        });
        scaleGestures = new ScaleGestureDetector(context, new ScaleGestureDetector.SimpleOnScaleGestureListener() {
            @Override
            public boolean onScaleBegin(ScaleGestureDetector detector) {
                pinched = true;
                return photo != null;
            }

            @Override
            public boolean onScale(ScaleGestureDetector detector) {
                zoomAround(zoom * detector.getScaleFactor(), detector.getFocusX(), detector.getFocusY());
                return true;
            }
        });
    }

    void showPhoto(ImageView image) {
        removeAllViews();
        addView(image, VaultViews.fill());
        photo = image;
    }

    @Override
    public void onViewRemoved(View child) {
        super.onViewRemoved(child);
        if (child != photo) return;
        photo = null;
        zoom = 1f;
        panX = panY = 0;
    }

    @Override
    protected void onSizeChanged(int width, int height, int oldWidth, int oldHeight) {
        super.onSizeChanged(width, height, oldWidth, oldHeight);
        if (photo != null) zoomAround(1f, 0, 0);
    }

    // ==================== touches ====================

    @Override
    public boolean onInterceptTouchEvent(MotionEvent event) {
        return photo != null || onSwipe != null;
    }

    @SuppressLint("ClickableViewAccessibility")
    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (photo == null && onSwipe == null) return false;
        int action = event.getActionMasked();
        if (action == MotionEvent.ACTION_DOWN) {
            pinched = flung = false;
            drag = 0;
            if (getChildCount() > 0) {
                getChildAt(0).animate().cancel();
                getChildAt(0).setTranslationX(panX);
            }
        }
        scaleGestures.onTouchEvent(event);
        if (!scaleGestures.isInProgress()) gestures.onTouchEvent(event);
        if (action == MotionEvent.ACTION_UP) settle(flung || Math.abs(drag) > getWidth() / 4f);
        else if (action == MotionEvent.ACTION_CANCEL) settle(false);
        return true;
    }

    private void settle(boolean far) {
        if (drag == 0) return;
        int step = drag < 0 ? 1 : -1;
        drag = 0;
        boolean moved = far && !pinched && onSwipe.test(step);
        if (getChildCount() == 0) return;
        View content = getChildAt(0);
        if (moved) content.setTranslationX(step * getWidth());
        content.animate().translationX(panX).setDuration(SLIDE_MS).start();
    }

    // ==================== zoom ====================

    private void zoomAround(float target, float focusX, float focusY) {
        if (photo == null) return;
        float next = Math.max(1f, Math.min(target, MAX_ZOOM));
        float x = keepUnder(panX, focusX - getWidth() / 2f, next / zoom);
        float y = keepUnder(panY, focusY - getHeight() / 2f, next / zoom);
        zoom = next;
        photo.setScaleX(zoom);
        photo.setScaleY(zoom);
        move(x, y);
    }

    private void move(float x, float y) {
        if (photo == null || photo.getDrawable() == null) return;
        float width = photo.getDrawable().getIntrinsicWidth();
        float height = photo.getDrawable().getIntrinsicHeight();
        float fit = Math.min(getWidth() / width, getHeight() / height);
        panX = limit(x, width * fit * zoom, getWidth());
        panY = limit(y, height * fit * zoom, getHeight());
        photo.setTranslationX(panX);
        photo.setTranslationY(panY);
    }

    /** The pan after scaling by {@code factor} that leaves the point under {@code focus} there; both from the centre. */
    static float keepUnder(float pan, float focus, float factor) {
        return focus - (focus - pan) * factor;
    }

    /** No further than the picture's edge; centred while it is smaller than the view. */
    static float limit(float pan, float picture, float view) {
        float most = Math.max(0, (picture - view) / 2);
        return Math.max(-most, Math.min(pan, most));
    }
}
