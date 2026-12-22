package org.ungoogled.car;

import android.graphics.Rect;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.view.InputDevice;
import android.view.MotionEvent;

/**
 * Android Auto hands a Car App Library app gestures (click, scroll, scale), not touches. This turns them
 * back into touchscreen events for Maps' car UI: a click is a tap, a scroll a one-finger drag, a scale a
 * two-finger pinch. Coordinates are those of Maps' car display.
 */
final class MapsTouch {
    /** A gesture with no news for this long has ended: the finger lifts. */
    private static final long IDLE_MS = 120;
    private static final float MIN_HALF_SPAN = 30f;

    /** Where the touches go. The event is only valid during the call. */
    interface Target {
        void send(MotionEvent event);
    }

    /**
     * Where a drag happens. A scroll does not say where the finger is, so the drag is made in the part of the UI
     * the scroll most likely means (a list, or the map): [dx], [dy] are its first step.
     */
    interface DragArea {
        Rect find(float dx, float dy);
    }

    private final Handler main = new Handler(Looper.getMainLooper());
    private final Target target;
    private final DragArea dragArea;
    private int width, height;

    private boolean dragging, pinching;
    private long downTime;
    private final Rect bounds = new Rect();   // of the drag
    private float x, y;          // one finger
    private float focusX, focusY, span;    // two fingers
    private final Runnable idle = this::end;

    MapsTouch(Target target, DragArea dragArea) {
        this.target = target;
        this.dragArea = dragArea;
    }

    void size(int width, int height) {
        if (this.width == width && this.height == height) return;
        end();
        this.width = width;
        this.height = height;
    }

    void click(float cx, float cy) {
        end();
        // The host has already recognized the tap. Queue both events before another gesture arrives.
        long now = SystemClock.uptimeMillis();
        send(now, now, MotionEvent.ACTION_DOWN, cx, cy);
        send(now, now, MotionEvent.ACTION_UP, cx, cy);
    }

    /** [dx], [dy]: how far the content moved since the last call, as GestureDetector.onScroll gives it. */
    void scroll(float dx, float dy) {
        // The host can report a scroll as the last finger lifts from a pinch.
        if (pinching) return;
        main.removeCallbacks(idle);
        long now = SystemClock.uptimeMillis();
        if (!dragging) {
            dragging = true;
            Rect area = dragArea.find(dx, dy);
            if (area == null || area.isEmpty()) bounds.set(0, 0, width, height);
            else bounds.set(area);
            downTime = now;
            x = bounds.exactCenterX();
            y = bounds.exactCenterY();
            send(downTime, now, MotionEvent.ACTION_DOWN, x, y);
        }
        x -= dx;
        y -= dy;
        // Near an edge: lift and start again from the middle, so a long drag does not leave the area.
        float marginX = bounds.width() * 0.1f, marginY = bounds.height() * 0.1f;
        if (x < bounds.left + marginX || x > bounds.right - marginX
                || y < bounds.top + marginY || y > bounds.bottom - marginY) {
            send(downTime, now, MotionEvent.ACTION_UP, x, y);
            downTime = now;
            x = bounds.exactCenterX();
            y = bounds.exactCenterY();
            send(downTime, now, MotionEvent.ACTION_DOWN, x, y);
        } else {
            send(downTime, now, MotionEvent.ACTION_MOVE, x, y);
        }
        main.postDelayed(idle, IDLE_MS);
    }

    /** [factor] above 1 zooms in. */
    void scale(float fx, float fy, float factor) {
        if (width < 2 || height < 2 || !Float.isFinite(factor) || factor <= 0) return;
        if (dragging) end();
        main.removeCallbacks(idle);
        long now = SystemClock.uptimeMillis();
        float maxSpan = (Math.min(width, height) - 1) * 0.45f;
        float minSpan = Math.min(MIN_HALF_SPAN, maxSpan / 4f);
        factor = clamp(factor, minSpan / maxSpan, maxSpan / minSpan);
        if (pinching && (span * factor < minSpan || span * factor > maxSpan)) endPinch(now);
        if (!pinching) {
            pinching = true;
            downTime = now;
            // Start with room to zoom either way. After a restart, leave room for this callback's step.
            float middle = (float) Math.sqrt(minSpan * maxSpan);
            span = clamp(middle, Math.max(minSpan, minSpan / factor), Math.min(maxSpan, maxSpan / factor));
            focusX = fx;
            focusY = fy;
            sendPinch(MotionEvent.ACTION_DOWN, now);
            sendPinch(MotionEvent.ACTION_POINTER_DOWN | (1 << MotionEvent.ACTION_POINTER_INDEX_SHIFT), now);
        }
        span = clamp(span * factor, minSpan, maxSpan);
        focusX = fx;
        focusY = fy;
        sendPinch(MotionEvent.ACTION_MOVE, now);
        main.postDelayed(idle, IDLE_MS);
    }

    /** A rotary step ends without fling, even if the input queue drains in a single frame. */
    void nudge(Rect pane, float dx, float dy) {
        end();
        long now = SystemClock.uptimeMillis();
        long start = now - 64;
        float cx = pane.exactCenterX(), cy = pane.exactCenterY();
        send(start, start, MotionEvent.ACTION_DOWN, cx, cy);
        for (int i = 1; i <= 3; i++) {
            send(start, start + i * 16, MotionEvent.ACTION_MOVE, cx - dx * i / 3, cy - dy * i / 3);
        }
        send(start, now, MotionEvent.ACTION_CANCEL, cx - dx, cy - dy);
    }

    /** Lifts every finger. */
    void end() {
        main.removeCallbacks(idle);
        long now = SystemClock.uptimeMillis();
        if (dragging) {
            dragging = false;
            send(downTime, now, MotionEvent.ACTION_UP, x, y);
        }
        if (pinching) endPinch(now);
    }

    private void endPinch(long now) {
        pinching = false;
        // End both synthetic pointers together so the remaining pointer cannot start a fling.
        sendPinch(MotionEvent.ACTION_CANCEL, now);
    }

    private static float clamp(float value, float min, float max) {
        return Math.max(min, Math.min(max, value));
    }

    private void send(long down, long now, int action, float px, float py) {
        MotionEvent event = MotionEvent.obtain(down, now, action, px, py, 0);
        event.setSource(InputDevice.SOURCE_TOUCHSCREEN);
        try {
            target.send(event);
        } finally {
            event.recycle();
        }
    }

    private void sendPinch(int action, long now) {
        // Pointer 1 is not down yet at the first DOWN.
        int count = action == MotionEvent.ACTION_DOWN ? 1 : 2;
        MotionEvent.PointerProperties[] properties = new MotionEvent.PointerProperties[count];
        MotionEvent.PointerCoords[] coords = new MotionEvent.PointerCoords[count];
        float centerX = clamp(focusX, span, width - 1 - span);
        float centerY = clamp(focusY, 0, height - 1);
        for (int i = 0; i < count; i++) {
            properties[i] = new MotionEvent.PointerProperties();
            properties[i].id = i;
            properties[i].toolType = MotionEvent.TOOL_TYPE_FINGER;
            coords[i] = new MotionEvent.PointerCoords();
            coords[i].x = centerX + (i == 0 ? -span : span);
            coords[i].y = centerY;
            coords[i].pressure = 1f;
            coords[i].size = 1f;
        }
        MotionEvent event = MotionEvent.obtain(downTime, now, action, count, properties, coords,
                0, 0, 1f, 1f, 0, 0, InputDevice.SOURCE_TOUCHSCREEN, 0);
        try {
            target.send(event);
        } finally {
            event.recycle();
        }
    }
}
