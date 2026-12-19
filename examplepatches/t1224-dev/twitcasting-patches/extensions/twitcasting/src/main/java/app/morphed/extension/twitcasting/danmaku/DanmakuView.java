package app.morphed.extension.twitcasting.danmaku;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;
import android.os.SystemClock;
import android.view.View;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;

/**
 * Comments flowing right to left over the video, niconico style. The view sits in the
 * video container but draws only inside the video's rectangle, so the header, the comment
 * list and the sheets over the player stay clear. It never takes touches.
 *
 * <p>Every comment crosses in the same time, so a long one moves faster than a short one and can
 * catch it: a lane is reused only once the previous comment's tail has fully entered, and a
 * comment that finds no lane waits briefly in a short queue, then is dropped. In a fast chat
 * dropping is the point: flowing everything would bury the video.
 */
public final class DanmakuView extends View {
    static final long CROSS_MS = 7_000;
    private static final long QUEUE_WAIT_MS = 2_500;
    private static final int QUEUE_MAX = 40;
    private static final int TEXT_MAX_CHARS = 120;

    private static final class Flowing {
        final String text;
        final int lane;
        final float textWidth;
        final long startedAt;

        Flowing(String text, int lane, float textWidth, long startedAt) {
            this.text = text;
            this.lane = lane;
            this.textWidth = textWidth;
            this.startedAt = startedAt;
        }
    }

    private static final class Queued {
        final String text;
        final long queuedAt;

        Queued(String text, long queuedAt) {
            this.text = text;
            this.queuedAt = queuedAt;
        }
    }

    private final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint outline = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Rect video = new Rect();
    private final List<Flowing> flowing = new ArrayList<>();
    private final ArrayDeque<Queued> queue = new ArrayDeque<>();
    private boolean videoKnown;

    public DanmakuView(Context context) {
        super(context);
        setClickable(false);
        setFocusable(false);
        setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
        fill.setColor(0xFFFFFFFF);
        outline.setColor(0xCC000000);
        outline.setStyle(Paint.Style.STROKE);
        outline.setStrokeJoin(Paint.Join.ROUND);
    }

    /** Where the video is, in this view's coordinates; comments stay inside it. */
    public void setVideoRect(Rect rect) {
        if (rect == null || rect.width() < 200 || rect.height() < 120) {
            if (videoKnown) {
                videoKnown = false;
                invalidate();
            }
            return;
        }
        if (!videoKnown || !video.equals(rect)) {
            video.set(rect);
            videoKnown = true;
            invalidate();
        }
    }

    /** A comment arrived. May be called off the main thread. */
    public void onMessage(String text) {
        // The queue and the drawing live on the main thread.
        post(() -> {
            if (queue.size() >= QUEUE_MAX) queue.pollFirst();
            queue.addLast(new Queued(text, SystemClock.uptimeMillis()));
            invalidate();
        });
    }

    /** Drops everything on screen (a new stream was opened). */
    public void clearAll() {
        flowing.clear();
        queue.clear();
        invalidate();
    }

    private float textSize() {
        float density = getResources().getDisplayMetrics().density;
        // About a twelfth of the video's height, kept readable on a small portrait player and
        // from becoming huge in full screen.
        return Math.max(14 * density, Math.min(28 * density, video.height() / 12f));
    }

    private int laneCount(float textSize) {
        // The top three quarters of the video: the bottom keeps the player's own captions and
        // controls readable.
        int lanes = (int) (video.height() * 0.75f / (textSize * 1.4f));
        return Math.max(3, Math.min(12, lanes));
    }

    /**
     * A lane whose last comment has fully entered (its tail is on screen), so this one cannot
     * run into it from behind; -1 when every lane is still busy at the right edge.
     */
    static int freeLane(List<Flowing> flowing, int lanes, long now, int videoWidth) {
        boolean[] busy = new boolean[lanes];
        for (Flowing comment : flowing) {
            if (comment.lane >= lanes) continue;
            float travelled = (now - comment.startedAt) / (float) CROSS_MS
                    * (videoWidth + comment.textWidth);
            if (travelled < comment.textWidth + 24) busy[comment.lane] = true;
        }
        for (int lane = 0; lane < lanes; lane++) {
            if (!busy[lane]) return lane;
        }
        return -1;
    }

    private void startQueued(long now, float textSize) {
        int lanes = laneCount(textSize);
        while (!queue.isEmpty()) {
            Queued head = queue.peekFirst();
            if (now - head.queuedAt > QUEUE_WAIT_MS) {
                queue.pollFirst();
                continue;
            }
            int lane = freeLane(flowing, lanes, now, video.width());
            if (lane < 0) return;
            queue.pollFirst();
            String text = head.text;
            if (text.length() > TEXT_MAX_CHARS) text = text.substring(0, TEXT_MAX_CHARS) + "…";
            flowing.add(new Flowing(text, lane, fill.measureText(text), now));
        }
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (!videoKnown) return;
        long now = SystemClock.uptimeMillis();
        float textSize = textSize();
        fill.setTextSize(textSize);
        outline.setTextSize(textSize);
        outline.setStrokeWidth(Math.max(2f, textSize / 7f));

        flowing.removeIf(comment -> now - comment.startedAt >= CROSS_MS);
        startQueued(now, textSize);
        if (flowing.isEmpty()) {
            if (!queue.isEmpty()) postInvalidateDelayed(120);
            return;
        }

        canvas.save();
        canvas.clipRect(video);
        float laneHeight = textSize * 1.4f;
        for (Flowing comment : flowing) {
            float progress = (now - comment.startedAt) / (float) CROSS_MS;
            float x = video.right - progress * (video.width() + comment.textWidth);
            float y = video.top + textSize + comment.lane * laneHeight;
            canvas.drawText(comment.text, x, y, outline);
            canvas.drawText(comment.text, x, y, fill);
        }
        canvas.restore();
        postInvalidateOnAnimation();
    }

    @Override
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        flowing.clear();
        queue.clear();
    }
}
