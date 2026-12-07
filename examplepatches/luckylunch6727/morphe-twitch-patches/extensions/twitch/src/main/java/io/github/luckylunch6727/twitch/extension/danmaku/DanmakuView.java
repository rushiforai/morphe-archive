package io.github.luckylunch6727.twitch.extension.danmaku;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.view.Choreographer;
import android.view.MotionEvent;
import android.view.View;

import java.util.ArrayDeque;
import java.util.ArrayList;

import io.github.luckylunch6727.twitch.extension.shared.Settings;
import io.github.luckylunch6727.twitch.extension.shared.Utils;

/**
 * Transparent overlay that scrolls chat messages from right to left.
 * <p>
 * All messages move at the same speed in pixels per second, so a message never catches up with
 * the one before it in the same lane. A lane is free when the tail of its last message has
 * moved far enough from the right edge. Messages that find no free lane wait in a short queue.
 * The view never takes touches, so the player controls below it keep working.
 */
@SuppressLint("ViewConstructor")
final class DanmakuView extends View implements Choreographer.FrameCallback {
    interface WindowStateListener {
        void onWindowStateChanged();
    }

    /**
     * Speed at 100%, in dp per second. A fixed distance per second, so messages move at the same
     * speed in portrait and landscape (a 360dp wide portrait player takes about 3.6 seconds to cross,
     * a 750dp wide landscape player about 7.5 seconds).
     */
    private static final float BASE_SPEED_DP_PER_SECOND = 100f;
    private static final int MAX_PENDING = 30;
    private static final int MAX_TEXT_LENGTH = 100;

    private static final class Item {
        String text;
        float x;
        float baseline;
        float width;
        int lane;
    }

    private final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint stroke = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final ArrayList<Item> items = new ArrayList<>();
    private final ArrayDeque<String> pending = new ArrayDeque<>();
    private final WindowStateListener windowStateListener;

    /** Last item of each lane, to check if the lane is free. */
    private Item[] laneTails = new Item[0];
    private float lineHeight;
    private float ascent;
    private float speedFactor;
    private int maxCount;
    private int area;

    private boolean frameScheduled;
    private long lastFrameNanos;

    DanmakuView(Context context, WindowStateListener windowStateListener) {
        super(context);
        this.windowStateListener = windowStateListener;
        setWillNotDraw(false);
        setClickable(false);
        setFocusable(false);
        setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);

        fill.setColor(Color.WHITE);
        fill.setTypeface(Typeface.DEFAULT_BOLD);
        stroke.setColor(Color.BLACK);
        stroke.setTypeface(Typeface.DEFAULT_BOLD);
        stroke.setStyle(Paint.Style.STROKE);
        stroke.setStrokeJoin(Paint.Join.ROUND);
        reloadSettings();
    }

    /** Applies the current settings. Messages already on screen keep their lane. */
    void reloadSettings() {
        float textSize = Utils.sp(getContext(), Settings.DANMAKU_TEXT_SIZE_SP.get());
        int alpha = Math.round(255 * Settings.DANMAKU_OPACITY_PERCENT.get() / 100f);
        fill.setTextSize(textSize);
        fill.setAlpha(alpha);
        stroke.setTextSize(textSize);
        stroke.setStrokeWidth(Math.max(2f, textSize * 0.12f));
        stroke.setAlpha(alpha);

        Paint.FontMetrics metrics = fill.getFontMetrics();
        ascent = metrics.ascent;
        lineHeight = (metrics.descent - metrics.ascent) * 1.15f;
        speedFactor = Settings.DANMAKU_SPEED_PERCENT.get() / 100f;
        maxCount = Settings.DANMAKU_MAX_COUNT.get();
        area = Settings.DANMAKU_AREA.get();
        laneTails = new Item[0];
        invalidate();
    }

    /** Adds a message. Must be called on the main thread. */
    void addMessage(String text) {
        if (text == null) return;
        text = text.replaceAll("\\s+", " ").trim();
        if (text.isEmpty()) return;
        if (text.length() > MAX_TEXT_LENGTH) text = text.substring(0, MAX_TEXT_LENGTH) + "…";

        if (!tryPlace(text)) {
            if (pending.size() >= MAX_PENDING) pending.pollFirst();
            pending.addLast(text);
        }
        scheduleFrame();
    }

    /** Removes every message. */
    void clear() {
        items.clear();
        pending.clear();
        laneTails = new Item[0];
        invalidate();
    }

    private int laneCount() {
        int height = getHeight();
        if (height <= 0 || lineHeight <= 0) return 0;
        float usable = area == 1 ? height / 2f : area == 2 ? height / 3f : height;
        return Math.max(1, (int) (usable / lineHeight));
    }

    private boolean tryPlace(String text) {
        int width = getWidth();
        int lanes = laneCount();
        if (width <= 0 || lanes == 0 || items.size() >= maxCount) return false;
        if (laneTails.length != lanes) laneTails = new Item[lanes];

        float gap = fill.getTextSize();
        for (int lane = 0; lane < lanes; lane++) {
            Item tail = laneTails[lane];
            boolean free = tail == null || !items.contains(tail) || tail.x + tail.width + gap <= width;
            if (!free) continue;

            Item item = new Item();
            item.text = text;
            item.width = fill.measureText(text);
            item.x = width;
            item.lane = lane;
            item.baseline = lane * lineHeight - ascent;
            items.add(item);
            laneTails[lane] = item;
            return true;
        }
        return false;
    }

    private void scheduleFrame() {
        if (frameScheduled) return;
        frameScheduled = true;
        lastFrameNanos = 0;
        Choreographer.getInstance().postFrameCallback(this);
    }

    @Override
    public void doFrame(long frameTimeNanos) {
        frameScheduled = false;
        if (!isAttachedToWindow()) return;

        float seconds = lastFrameNanos == 0 ? 0f : (frameTimeNanos - lastFrameNanos) / 1_000_000_000f;
        lastFrameNanos = frameTimeNanos;
        seconds = Math.min(seconds, 0.1f);

        float speed = Utils.dp(getContext(), BASE_SPEED_DP_PER_SECOND) * speedFactor;
        for (int i = items.size() - 1; i >= 0; i--) {
            Item item = items.get(i);
            item.x -= speed * seconds;
            if (item.x + item.width < 0) items.remove(i);
        }
        while (!pending.isEmpty() && tryPlace(pending.peekFirst())) {
            pending.pollFirst();
        }
        invalidate();

        if (!items.isEmpty() || !pending.isEmpty()) {
            frameScheduled = true;
            Choreographer.getInstance().postFrameCallback(this);
        }
    }

    @Override
    protected void onDraw(Canvas canvas) {
        for (int i = 0, size = items.size(); i < size; i++) {
            Item item = items.get(i);
            canvas.drawText(item.text, item.x, item.baseline, stroke);
            canvas.drawText(item.text, item.x, item.baseline, fill);
        }
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        // Lanes depend on the height. Messages on screen are dropped instead of being squeezed.
        clear();
        windowStateListener.onWindowStateChanged();
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        windowStateListener.onWindowStateChanged();
    }

    @Override
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        Choreographer.getInstance().removeFrameCallback(this);
        frameScheduled = false;
        windowStateListener.onWindowStateChanged();
    }

    @Override
    protected void onWindowVisibilityChanged(int visibility) {
        super.onWindowVisibilityChanged(visibility);
        windowStateListener.onWindowStateChanged();
    }

    @SuppressLint("ClickableViewAccessibility")
    @Override
    public boolean onTouchEvent(MotionEvent event) {
        return false;
    }

    @Override
    public boolean dispatchTouchEvent(MotionEvent event) {
        return false;
    }
}
