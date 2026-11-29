package io.github.sabopura.violatv.danmaku;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.RectF;
import android.graphics.drawable.Drawable;
import android.os.SystemClock;
import android.view.View;
import android.view.ViewGroup;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Settings;
import io.github.sabopura.violatv.core.Trace;

/**
 * The danmaku over one player (live or video): a drawable in the overlay of the view that holds the video, sized
 * to it each frame, on which messages fly from right to left in lanes; a lane takes a new message once the last
 * one has left room behind it. A message's emotes fly as their images, as tall as the text, where the image is
 * already here (else as their names). Drawn on the video's own view, it stays under the player's buttons, menus
 * and sheets, which Twitch draws after the video. It draws only while messages fly, and leaves when the player does.
 */
public final class Layer extends Drawable implements Runnable {
    public static final int WHITE = 0xFFFFFFFF;
    public static final int PURPLE = 0xFFBF94FF;
    /** An image's height, and how far above the text's baseline it reaches, in text sizes. */
    static final float IMAGE_HEIGHT = 1.2f, IMAGE_RISE = 1f;
    private final View player;
    private final ViewGroup container;
    /** The view the layer draws on now (null before the video's view is there). */
    private View host;
    private final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint outline = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint picture = new Paint(Paint.FILTER_BITMAP_FLAG);
    /** Where an image is drawn, reused each frame. */
    private final RectF place = new RectF();
    private final List<Flight> flights = new ArrayList<>();
    /** When each lane can take its next message, in uptime milliseconds. */
    private long[] lanes = new long[0];
    private boolean running;
    private boolean attached;
    /** Whether the detailed log was told where this layer is (Trace). */
    private boolean told;
    /** Which of [HOSTS] the layer draws on now. */
    private String hostName;
    /** The size of the video's view. */
    private int width, height;
    /** Twitch's views that hold the video, by resource name, first the closest; their ids are looked up once. */
    static final String[] HOSTS = {"playback_view_container", "player_pane"};
    private static int[] hostIds;

    /** One message on its way across: its pieces (words, or an emote's image) and where each starts from its left. */
    static final class Flight {
        final String[] texts;
        final Bitmap[] images;
        final float[] lefts;
        final float[] widths;
        final float width;
        final int color;
        final int lane;
        final long start;

        /** Lays [line] out with [paint] for text of [size]. */
        Flight(Line line, Paint paint, float size, int color, int lane, long start) {
            int pieces = line.texts.size();
            texts = line.texts.toArray(new String[pieces]);
            images = new Bitmap[pieces];
            lefts = new float[pieces];
            widths = new float[pieces];
            float at = 0;
            for (int i = 0; i < pieces; i++) {
                String url = line.urls.get(i);
                Bitmap image = url == null ? null : Images.get(url);
                if (image != null && image.getWidth() > 0 && image.getHeight() > 0) {
                    images[i] = image;
                    widths[i] = size * IMAGE_HEIGHT * image.getWidth() / image.getHeight();
                } else {
                    widths[i] = paint.measureText(texts[i]);
                }
                lefts[i] = at;
                at += widths[i];
            }
            width = at;
            this.color = color;
            this.lane = lane;
            this.start = start;
        }
    }

    Layer(View player, ViewGroup container) {
        this.player = player;
        this.container = container;
        outline.setStyle(Paint.Style.STROKE);
        outline.setColor(0xFF000000);
    }

    /** Sends [line] across, in purple when [highlight]; dropped when every lane is busy. */
    void add(Line line, boolean highlight) {
        if (!player.isAttachedToWindow()) {
            leave();
            return;
        }
        if (!follow()) return;
        float size = textSize();
        fill.setTextSize(size);
        outline.setTextSize(size);
        outline.setStrokeWidth(Math.max(1f, size / 8f));
        int count = laneCount(height, size, area(Settings.choice(Features.CHOICE_DANMAKU_CHAT_AREA)));
        if (lanes.length != count) lanes = new long[count];
        long now = SystemClock.uptimeMillis();
        int lane = freeLane(lanes, now);
        if (lane < 0) return;
        Flight flight = new Flight(line, fill, size, highlight ? PURPLE : WHITE, lane, now);
        long duration = duration(Settings.choice(Features.CHOICE_DANMAKU_CHAT_SPEED));
        // The next message in this lane may start once this one's tail has left a gap behind it.
        float speed = (this.width + flight.width) / duration;
        lanes[lane] = now + (long) ((flight.width + size) / Math.max(speed, 0.001f));
        flights.add(flight);
        if (!attached) {
            host.getOverlay().add(this);
            attached = true;
        }
        if (!running) {
            running = true;
            player.postOnAnimation(this);
        }
    }

    /** Each frame: follows the player, moves the messages on, and asks for the next frame while any fly. */
    @Override
    public void run() {
        if (!player.isAttachedToWindow()) {
            leave();
            return;
        }
        if (!follow()) {
            flights.clear();
            running = false;
            return;
        }
        long now = SystemClock.uptimeMillis();
        long duration = duration(Settings.choice(Features.CHOICE_DANMAKU_CHAT_SPEED));
        for (Iterator<Flight> it = flights.iterator(); it.hasNext(); ) {
            if (now - it.next().start >= duration) it.remove();
        }
        invalidateSelf();
        running = !flights.isEmpty();
        if (running) player.postOnAnimation(this);
    }

    @Override
    public void draw(Canvas canvas) {
        long now = SystemClock.uptimeMillis();
        long duration = duration(Settings.choice(Features.CHOICE_DANMAKU_CHAT_SPEED));
        int alpha = opacity(Settings.choice(Features.CHOICE_DANMAKU_CHAT_OPACITY));
        float size = fill.getTextSize();
        outline.setAlpha(alpha);
        picture.setAlpha(alpha);
        for (Flight flight : flights) {
            float x = x(width, flight.width, now - flight.start, duration);
            float y = (flight.lane + 1) * size * 1.25f;
            fill.setColor(flight.color);
            fill.setAlpha(alpha);
            for (int i = 0; i < flight.texts.length; i++) {
                float left = x + flight.lefts[i];
                Bitmap image = flight.images[i];
                if (image != null) {
                    place.set(left, y - size * IMAGE_RISE, left + flight.widths[i], y - size * IMAGE_RISE + size * IMAGE_HEIGHT);
                    canvas.drawBitmap(image, null, place, picture);
                } else {
                    canvas.drawText(flight.texts[i], left, y, outline);
                    canvas.drawText(flight.texts[i], left, y, fill);
                }
            }
        }
    }

    /** Puts the layer on the video's view as it is now (Twitch makes that view again for a new stream); false while there is none. */
    private boolean follow() {
        View found = host();
        boolean moved = found != host || !told;
        told = true;
        if (found != host) {
            if (attached) host.getOverlay().remove(this);
            attached = false;
            host = found;
        }
        if (host == null) {
            if (moved) Trace.note(Features.DANMAKU_CHAT, "no view of the video (" + String.join(", ", HOSTS) + ") in " + container.getClass().getName());
            return false;
        }
        width = host.getWidth();
        height = host.getHeight();
        setBounds(0, 0, width, height);
        if (moved) Trace.note(Features.DANMAKU_CHAT, "laid on " + hostName + ", " + width + "x" + height + " px");
        return true;
    }

    /** The closest of [HOSTS] in the player's screen, or null. */
    private View host() {
        int[] ids = hostIds;
        if (ids == null) {
            ids = new int[HOSTS.length];
            for (int i = 0; i < HOSTS.length; i++) {
                ids[i] = player.getResources().getIdentifier(HOSTS[i], "id", player.getContext().getPackageName());
            }
            hostIds = ids;
        }
        for (int i = 0; i < ids.length; i++) {
            View found = ids[i] == 0 ? null : container.findViewById(ids[i]);
            if (found != null) {
                hostName = HOSTS[i];
                return found;
            }
        }
        return null;
    }

    /** Takes every message in flight off the player (danmaku was turned off); the layer stays for the next ones. */
    void clear() {
        flights.clear();
        invalidateSelf();
    }

    /** Stops flying and takes the layer off the video's view (the player left, or a newer layer took its place). */
    void leave() {
        Danmaku.left(this);
        flights.clear();
        running = false;
        if (attached) host.getOverlay().remove(this);
        attached = false;
    }

    private float textSize() {
        float density = player.getResources().getDisplayMetrics().scaledDensity;
        return size(Settings.choice(Features.CHOICE_DANMAKU_CHAT_SIZE)) * density;
    }

    /** Where a message [textWidth] wide is, [elapsed] ms into a [duration] ms flight across [width]. */
    public static float x(int width, float textWidth, long elapsed, long duration) {
        return width - (width + textWidth) * Math.min(1f, elapsed / (float) duration);
    }

    /** The first lane free at [now], or -1. */
    public static int freeLane(long[] lanes, long now) {
        for (int i = 0; i < lanes.length; i++) if (lanes[i] <= now) return i;
        return -1;
    }

    /** How many lanes fit in [fraction] of [height] for text of [size]. */
    public static int laneCount(int height, float size, float fraction) {
        return size <= 0 ? 0 : Math.max(1, (int) (height * fraction / (size * 1.25f)));
    }

    public static long duration(String speed) {
        switch (speed) {
            case "slow": return 8000;
            case "fast": return 4000;
            default: return 6000;
        }
    }

    public static float size(String size) {
        switch (size) {
            case "small": return 14;
            case "large": return 22;
            default: return 18;
        }
    }

    public static int opacity(String opacity) {
        switch (opacity) {
            case "50": return 128;
            case "75": return 191;
            default: return 255;
        }
    }

    public static float area(String area) {
        switch (area) {
            case "top": return 1 / 3f;
            case "half": return 0.5f;
            default: return 1f;
        }
    }

    @Override
    public void setAlpha(int alpha) {
    }

    @Override
    public void setColorFilter(ColorFilter filter) {
    }

    @Override
    public int getOpacity() {
        return PixelFormat.TRANSLUCENT;
    }
}
