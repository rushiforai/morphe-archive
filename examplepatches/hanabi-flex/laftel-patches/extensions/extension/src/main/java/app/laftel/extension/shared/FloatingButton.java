package app.laftel.extension.shared;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.widget.FrameLayout;

import java.util.Collections;

import app.laftel.extension.settings.PatchSettings;

/**
 * The round button that stays when a patch window (the comment tools, the full screen chat) was
 * closed: a tap opens the window again, and it can be dragged out of the way like the bookmark
 * button. Its place is kept as fractions of the room its owner leaves it.
 */
@SuppressLint("ViewConstructor")
public final class FloatingButton extends View {

    private static final float SIZE_DP = 44;
    /** Over a video (burn-in): how faint it gets, and after how long without a touch. Still seen and tappable. */
    private static final float FAINT_ALPHA = 0.3f;
    private static final long FAINT_AFTER_MS = 5000;
    private static final long FADE_MS = 400;

    public interface Owner {
        /** Coordinates in the parent the top left corner may take, {minX, minY, maxX, maxY}; null: not laid out. */
        int[] room(int size);

        /** Top left corner while the button was never moved. */
        float[] defaultPlace(int[] room, int size);

        /** Prefix of the saved place. */
        String placeKey();

        void onTap();
    }

    private final Owner owner;
    private final String log;
    private final int size;
    private final int slop;
    private final Runnable faint = () -> animate().alpha(FAINT_ALPHA).setDuration(FADE_MS).start();
    private boolean fades;
    /** The finger that is on the button, or -1. */
    private int pointerId = -1;
    private boolean dragging;
    private float downX;
    private float downY;
    private float startX;
    private float startY;

    /** @param log start of the log messages, the owner's name */
    public FloatingButton(Context context, Drawable icon, String description, String log, Owner owner) {
        super(context);
        this.owner = owner;
        this.log = log;
        size = Math.round(SIZE_DP * context.getResources().getDisplayMetrics().density);
        slop = ViewConfiguration.get(context).getScaledTouchSlop();
        setBackground(icon);
        setContentDescription(description);
        setClickable(true);
        setFocusable(false);
        setVisibility(GONE);
        // Also the accessibility action; touches come through onTouchEvent below.
        setOnClickListener(v -> {
            try {
                owner.onTap();
            } catch (Throwable ex) {
                Utils.logException(log + ": floating button failure", ex);
            }
        });
        if (Build.VERSION.SDK_INT >= 29) {
            // At the screen's edge a drag must not be taken as the system's back gesture.
            addOnLayoutChangeListener((v, left, top, right, bottom, oldLeft, oldTop, oldRight, oldBottom) ->
                    v.setSystemGestureExclusionRects(Collections.singletonList(
                            new Rect(0, 0, right - left, bottom - top))));
        }
    }

    public void addTo(FrameLayout layer) {
        layer.addView(this, new FrameLayout.LayoutParams(size, size, Gravity.TOP | Gravity.LEFT));
    }

    /** For a button that may stay over a video for long: faint while it is not touched. */
    public FloatingButton fadeWhenIdle() {
        fades = true;
        return this;
    }

    @Override
    protected void onVisibilityChanged(View changed, int visibility) {
        super.onVisibilityChanged(changed, visibility);
        if (fades) wake();
    }

    @Override
    protected void onDetachedFromWindow() {
        removeCallbacks(faint);
        super.onDetachedFromWindow();
    }

    private void wake() {
        removeCallbacks(faint);
        animate().cancel();
        setAlpha(1f);
        if (pointerId < 0 && isShown()) postDelayed(faint, FAINT_AFTER_MS);
    }

    public static void resetPlace(SharedPreferences.Editor editor, String key) {
        editor.remove(key + "_x").remove(key + "_y");
    }

    public boolean isDragging() {
        return dragging;
    }

    /** Puts the button at its saved or default place. */
    public void place() {
        if (dragging) return;
        int[] room = owner.room(size);
        if (room == null) return;
        SharedPreferences prefs = PatchSettings.prefs();
        String key = owner.placeKey();
        float fx = prefs == null ? -1f : prefs.getFloat(key + "_x", -1f);
        float fy = prefs == null ? -1f : prefs.getFloat(key + "_y", -1f);
        if (fx >= 0 && fy >= 0) {
            moveTo(room[0] + fx * (room[2] - room[0]), room[1] + fy * (room[3] - room[1]), room);
        } else {
            float[] at = owner.defaultPlace(room, size);
            moveTo(at[0], at[1], room);
        }
    }

    private void moveTo(float x, float y, int[] room) {
        setTranslationX(Math.max(room[0], Math.min(room[2], x)));
        setTranslationY(Math.max(room[1], Math.min(room[3], y)));
    }

    @SuppressLint("ClickableViewAccessibility")
    @Override
    public boolean onTouchEvent(MotionEvent event) {
        try {
            switch (event.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    pointerId = event.getPointerId(0);
                    downX = event.getRawX();
                    downY = event.getRawY();
                    startX = getTranslationX();
                    startY = getTranslationY();
                    dragging = false;
                    setPressed(true);
                    break;
                case MotionEvent.ACTION_MOVE: {
                    // getRawX() is the first finger's: only while that is the one that started.
                    if (pointerId < 0 || event.getPointerId(0) != pointerId) break;
                    float dx = event.getRawX() - downX;
                    float dy = event.getRawY() - downY;
                    if (!dragging && Math.hypot(dx, dy) <= slop) break;
                    if (!dragging) {
                        dragging = true;
                        setPressed(false);
                        if (getParent() != null) getParent().requestDisallowInterceptTouchEvent(true);
                    }
                    int[] room = owner.room(size);
                    if (room != null) moveTo(startX + dx, startY + dy, room);
                    break;
                }
                case MotionEvent.ACTION_POINTER_UP:
                    if (event.getPointerId(event.getActionIndex()) == pointerId) finish(false);
                    break;
                case MotionEvent.ACTION_UP:
                    finish(true);
                    break;
                case MotionEvent.ACTION_CANCEL:
                    finish(false);
                    break;
                default:
                    break;
            }
        } catch (Throwable ex) {
            pointerId = -1;
            dragging = false;
            setPressed(false);
            Utils.logException(log + ": floating button touch failure", ex);
        }
        if (fades) wake();
        return true;
    }

    private void finish(boolean tap) {
        if (pointerId < 0) return;
        pointerId = -1;
        setPressed(false);
        if (dragging) {
            dragging = false;
            save();
        } else if (tap && isShown()) {
            performClick();
        }
    }

    private void save() {
        int[] room = owner.room(size);
        SharedPreferences prefs = PatchSettings.prefs();
        if (room == null || prefs == null) return;
        float fx = room[2] > room[0] ? (getTranslationX() - room[0]) / (room[2] - room[0]) : 0f;
        float fy = room[3] > room[1] ? (getTranslationY() - room[1]) / (room[3] - room[1]) : 0f;
        String key = owner.placeKey();
        prefs.edit().putFloat(key + "_x", Math.max(0f, Math.min(1f, fx)))
                .putFloat(key + "_y", Math.max(0f, Math.min(1f, fy))).apply();
        Utils.logDebug(log + ": floating button moved to " + Math.round(getTranslationX()) + ","
                + Math.round(getTranslationY()));
    }
}
