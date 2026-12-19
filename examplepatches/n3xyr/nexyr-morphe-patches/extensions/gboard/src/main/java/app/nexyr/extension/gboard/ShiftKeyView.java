package app.nexyr.extension.gboard;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;

/**
 * The Shift key drawn over Gboard's trackpad, where Shift sits on the letters keyboard. It covers
 * the whole trackpad but only draws the key, and never takes touches: TrackpadShiftSelect reads
 * them from the trackpad's own handler.
 *
 * The letters keyboard's own Shift key (view id key_pos_shift) gives the place when it can be
 * found in the window; otherwise the usual place: left end of the third of four rows, one and a
 * half keys wide.
 */
final class ShiftKeyView extends View {
    private static final String TAG = TrackpadShiftSelect.TAG;
    private static final float ROWS = 4f;
    private static final float KEYS_PER_ROW = 10f;
    private static final float WIDTH_IN_KEYS = 1.5f;
    /** A finger already on Shift when the trackpad opens may be this much of a key off. */
    private static final float LENIENT_MARGIN = 0.35f;

    /** Where the letters keyboard's Shift was last seen, on the screen. */
    private static volatile RectF lastShiftOnScreen;

    private final float density;
    private final Paint keyPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint arrowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF key = new RectF();
    private final RectF hit = new RectF();
    private final RectF drawn = new RectF();
    private final Path arrow = new Path();
    private final int[] location = new int[2];
    private final int[] otherLocation = new int[2];
    private int color = Color.WHITE;
    private boolean shiftPressed;

    ShiftKeyView(Context context) {
        super(context);
        density = context.getResources().getDisplayMetrics().density;
        setClickable(false);
        setFocusable(false);
        setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
        arrowPaint.setStrokeJoin(Paint.Join.ROUND);
        arrowPaint.setStrokeWidth(1.8f * density);
        updatePaints();
    }

    void setColor(int color) {
        this.color = color;
        updatePaints();
        invalidate();
    }

    void setShiftPressed(boolean pressed) {
        if (shiftPressed == pressed) return;
        shiftPressed = pressed;
        updatePaints();
        invalidate();
    }

    /** Whether the screen point is on the key (lenient: or close to it). */
    boolean contains(float rawX, float rawY, boolean lenient) {
        getLocationOnScreen(location);
        float sx = getScaleX() == 0f ? 1f : getScaleX();
        float sy = getScaleY() == 0f ? 1f : getScaleY();
        float x = (rawX - location[0]) / sx;
        float y = (rawY - location[1]) / sy;
        hit.set(key);
        if (lenient) hit.inset(-key.width() * LENIENT_MARGIN, -key.height() * LENIENT_MARGIN);
        return hit.contains(x, y);
    }

    static RectF lastShiftOnScreen() {
        return lastShiftOnScreen;
    }

    @Override
    protected void onLayout(boolean changed, int left, int top, int right, int bottom) {
        super.onLayout(changed, left, top, right, bottom);
        computeKey();
        // Shift may have gone down before this key was laid out.
        setShiftPressed(TrackpadShiftSelect.isShiftHeld());
    }

    private void updatePaints() {
        int rgb = color & 0x00FFFFFF;
        keyPaint.setColor((shiftPressed ? 0x55000000 : 0x22000000) | rgb);
        arrowPaint.setColor(0xFF000000 | rgb);
        arrowPaint.setStyle(shiftPressed ? Paint.Style.FILL_AND_STROKE : Paint.Style.STROKE);
    }

    private void computeKey() {
        if (placeOnRealShift()) return;
        float w = getWidth();
        float h = getHeight();
        float rowHeight = h / ROWS;
        float gap = 3f * density;
        key.set(gap, 2 * rowHeight + gap, w * WIDTH_IN_KEYS / KEYS_PER_ROW - gap, 3 * rowHeight - gap);
    }

    /** Puts the key where the letters keyboard's Shift is, if that view is in the window. */
    private boolean placeOnRealShift() {
        try {
            Context c = getContext();
            int id = c.getResources().getIdentifier("key_pos_shift", "id", c.getPackageName());
            if (id == 0) id = c.getResources().getIdentifier("key_pos_shift", "id", "com.google.android.inputmethod.latin");
            if (id == 0 || getWidth() == 0) return false;
            View shift = findLaidOut(getRootView(), id);
            if (shift == null) {
                Log.d(TAG, "letters Shift not found, using the default place");
                return false;
            }
            getLocationOnScreen(location);
            shift.getLocationOnScreen(otherLocation);
            float left = otherLocation[0] - location[0];
            float top = otherLocation[1] - location[1];
            RectF real = new RectF(left, top, left + shift.getWidth() * shift.getScaleX(),
                    top + shift.getHeight() * shift.getScaleY());
            if (!RectF.intersects(real, new RectF(0, 0, getWidth(), getHeight()))) {
                Log.d(TAG, "letters Shift outside the trackpad: " + real);
                return false;
            }
            key.set(real);
            lastShiftOnScreen = new RectF(otherLocation[0], otherLocation[1],
                    otherLocation[0] + real.width(), otherLocation[1] + real.height());
            Log.d(TAG, "Shift placed on the letters Shift: " + real);
            return true;
        } catch (Throwable t) {
            return false;
        }
    }

    private static View findLaidOut(View view, int id) {
        if (view.getId() == id && view.getWidth() > 0 && view.getHeight() > 0) return view;
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                View found = findLaidOut(group.getChildAt(i), id);
                if (found != null) return found;
            }
        }
        return null;
    }

    @Override
    protected void onDraw(Canvas canvas) {
        // The letters keyboard's Shift can reach past the trackpad's margin: draw the part inside.
        float gap = 3f * density;
        drawn.set(Math.max(key.left, gap), Math.max(key.top, gap),
                Math.min(key.right, getWidth() - gap), Math.min(key.bottom, getHeight() - gap));
        if (drawn.width() <= 0 || drawn.height() <= 0) return;
        float radius = 8f * density;
        canvas.drawRoundRect(drawn, radius, radius, keyPaint);

        // Shift arrow: a triangle head on a square stem.
        float size = Math.min(drawn.width(), drawn.height()) * 0.42f;
        float cx = drawn.centerX();
        float top = drawn.centerY() - size / 2f;
        float headBottom = top + size * 0.55f;
        float stem = size * 0.22f;
        float bottom = top + size;
        arrow.reset();
        arrow.moveTo(cx, top);
        arrow.lineTo(cx + size / 2f, headBottom);
        arrow.lineTo(cx + stem, headBottom);
        arrow.lineTo(cx + stem, bottom);
        arrow.lineTo(cx - stem, bottom);
        arrow.lineTo(cx - stem, headBottom);
        arrow.lineTo(cx - size / 2f, headBottom);
        arrow.close();
        canvas.drawPath(arrow, arrowPaint);
    }
}
