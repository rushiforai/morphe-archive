package io.github.sabopura.violatv.danmaku;

import android.app.Activity;
import android.content.Context;
import android.content.ContextWrapper;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.RectF;
import android.graphics.drawable.Drawable;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;

import io.github.sabopura.violatv.appearance.CustomFonts;
import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Settings;
import io.github.sabopura.violatv.core.Trace;

/**
 * The danmaku over one player (live or video): a drawable in the overlay of the view that holds the video, sized
 * to it each frame, on which messages fly from right to left in lanes; a lane takes a new message once the last
 * one has left room behind it, and when the new one, longer and so faster, won't catch it up before it has left (a long
 * message right behind a short one ran into it, Q8-15). A message's emotes fly as their images, as tall as the text, where the image is
 * already here (else as their names). The lanes start at the top and go as far down as the chosen area, leaving out
 * the strips of the picture chosen to be kept clear (scores and titles at the top, subtitles at the bottom). Drawn
 * on the video's own view, it stays under the player's buttons, menus and sheets, which Twitch draws after the video. While the player's controls show, the messages fade to [DIMMED]
 * so the buttons stay easy to see, and come back once the controls go. It draws only while messages fly, and
 * leaves when the player does. In picture in picture, and in a player narrower than [MIN_WIDTH_TEXTS] of the text's
 * size (Home's small player), nothing flies: the text keeps its size, so three lines covered most of the picture
 * (S23-14), and text made small enough to fit would be too small to read; the messages fly again once the player is
 * large. Measured in the text's size, not in a fixed width: a third of a Fold's screen still takes them (Q12-R7).
 * A long message no lane can take yet waits for the lane that frees soonest for it, up to [MOST_WAIT] of a flight,
 * and shorter ones keep off that lane meanwhile: in a busy chat they took every lane first (Q12-R7).
 */
public final class Layer extends Drawable implements Runnable {
    public static final int WHITE = 0xFFFFFFFF;
    public static final int BLACK = 0xFF000000;
    public static final int PURPLE = 0xFFBF94FF;
    /** Text darker than this (BT.601 perceived luminance, 0-255) gets a white outline instead of black. */
    static final int DARK_MAX_LUMINANCE = 64;
    /** An image's height, and how far above the text's baseline it reaches, in text sizes. */
    static final float IMAGE_HEIGHT = 1.2f, IMAGE_RISE = 1f;
    /** How much of their opacity the messages keep while the player's controls show, and how long they take to fade there or back. */
    static final float DIMMED = 0.35f;
    static final long DIM_MILLIS = 150;
    /** How much of the picture's height the strips kept clear take: the top's (scores, titles) and the bottom's (subtitles). */
    static final float TOP_CLEAR = 0.15f, BOTTOM_CLEAR = 0.25f;
    /**
     * The narrowest player messages fly in, in text sizes: a phone's upright player is 16 to 26 of them, a third of a
     * Fold's inner screen 12 or more at the usual size, Home's small player 6 to 10.
     */
    static final float MIN_WIDTH_TEXTS = 11;
    /** How long a player off the screen may take to come back (moving to the mini player) before it counts as closed. */
    static final long GONE_MILLIS = 2_000;
    /** How long a message no lane takes may wait for its lane, in flights. */
    static final float MOST_WAIT = 0.5f;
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
    /** The last message sent across each lane (null: none yet). */
    private Flight[] lanes = new Flight[0];
    /** The message waiting for a lane (null: none), the lane it waits for, and until when it may. */
    private Flight waiting;
    private int waitingLane = -1;
    private long waitUntil;
    private boolean running;
    private boolean attached;
    /** Whether the detailed log was told where this layer is (Trace). */
    private boolean told;
    /** Which of [HOSTS] the layer draws on now. */
    private String hostName;
    /** The size of the video's view. */
    private int width, height;
    /** Where the lanes go now, {top, bottom} in pixels (see [band]), read again for each message and each frame. */
    private final float[] band = new float[2];
    /** The fade for the player's controls: from [fadeFrom] to [fadeTo] of the messages' opacity, starting at [fadeStart]. */
    private float fadeFrom = 1f, fadeTo = 1f;
    private long fadeStart;
    /** The danmaku buttons in this player whose controls show now. */
    private final List<View> showing = new ArrayList<>(2);
    /** Twitch's views that hold the video, by resource name, first the closest; their ids are looked up once. */
    static final String[] HOSTS = {"playback_view_container", "player_pane"};
    private static int[] hostIds;

    /** One message on its way across: its pieces (words, or an emote's image) and where each starts from its left. */
    static final class Flight {
        final String[] texts;
        final Bitmap[] images;
        final CustomFonts.EmojiLine[] styled;
        final android.graphics.Typeface face;
        final float[] lefts;
        final float[] widths;
        final float width;
        final int color;
        int lane;
        /** When it started across (made, while it waits for a lane). */
        long start;

        /** Lays [line] out with [paint] for text of [size]. */
        Flight(Line line, Paint paint, float size, int color, long start) {
            int pieces = line.texts.size();
            face = CustomFonts.displayFace(null);
            paint.setTypeface(face);
            texts = line.texts.toArray(new String[pieces]);
            images = new Bitmap[pieces];
            CustomFonts.EmojiLine[] lines = null;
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
                    CustomFonts.EmojiLine mixed = CustomFonts.emojiLine(texts[i], paint);
                    if (mixed != null) {
                        if (lines == null) lines = new CustomFonts.EmojiLine[pieces];
                        lines[i] = mixed;
                    }
                    widths[i] = mixed == null ? paint.measureText(texts[i]) : mixed.width;
                }
                lefts[i] = at;
                at += widths[i];
            }
            styled = lines;
            width = at;
            this.color = color;
            this.start = start;
        }
    }

    Layer(View player, ViewGroup container) {
        this.player = player;
        this.container = container;
        outline.setStyle(Paint.Style.STROKE);
        outline.setColor(0xFF000000);
        player.addOnAttachStateChangeListener(watch);
    }

    /** Follows the player off the screen and back; taken off its player when the layer leaves. */
    private final View.OnAttachStateChangeListener watch = new View.OnAttachStateChangeListener() {
        @Override
        public void onViewAttachedToWindow(View view) {
            // Back on screen (the mini player opened again): it was never let go.
        }

        @Override
        public void onViewDetachedFromWindow(View view) {
            try {
                if (closing()) leave();
                else later(Layer.this::gone, GONE_MILLIS);
            } catch (Throwable error) {
                Guard.failed(Features.DANMAKU_CHAT, error);
            }
        }
    };

    /**
     * Whether the player's screen is closing (back pressed, or built anew for a turn): the layer lets the player go
     * then, not at the next message, which may never come (QA 1.1.0, Q6-R2-54). A player that only moves (to the mini
     * player and back) keeps it.
     */
    boolean closing() {
        Activity screen = screenOf(player.getContext());
        return screen == null || screen.isFinishing() || screen.isChangingConfigurations();
    }

    /**
     * [GONE_MILLIS] after the player left the screen of a screen that stays (Twitch's one main screen, back to Home): a
     * player not back by then (moved to the mini player) was closed, and the layer lets it go (QA 1.1.0, Q13b).
     */
    void gone() {
        try {
            if (!player.isAttachedToWindow()) leave();
        } catch (Throwable error) {
            Guard.failed(Features.DANMAKU_CHAT, error);
        }
    }

    /** Runs [work] on the main thread [millis] from now (a view off the screen runs nothing posted to it). */
    static void later(Runnable work, long millis) {
        new Handler(Looper.getMainLooper()).postDelayed(work, millis);
    }

    /** Whether its player is on screen. */
    boolean shown() {
        return player.isAttachedToWindow();
    }

    /** The application context of this layer's player, or null. */
    Context appContext() {
        Context context = player.getContext();
        return context == null ? null : context.getApplicationContext();
    }

    /** Sends [line] across, in purple when [highlight] or the chosen text color; dropped when every lane is busy. */
    void add(Line line, boolean highlight) {
        if (!player.isAttachedToWindow()) {
            leave();
            return;
        }
        if (!follow() || small()) return;
        float size = textSize();
        fill.setTextSize(size);
        outline.setTextSize(size);
        outline.setStrokeWidth(Math.max(1f, size / 8f));
        int count = lanes(size);
        if (lanes.length != count) {
            lanes = new Flight[count];
            letWait();
        }
        long now = SystemClock.uptimeMillis();
        Flight flight = new Flight(line, fill, size, highlight ? PURPLE : textColor(), now);
        long duration = duration(Settings.choice(Features.CHOICE_DANMAKU_CHAT_SPEED));
        int lane = freeLane(lanes, now, flight.width, this.width, duration, size, waitingLane);
        if (lane >= 0) fly(flight, lane);
        else hold(flight, now, duration, size);
        if (!attached) {
            host.getOverlay().add(this);
            attached = true;
        }
        if (!running && (!flights.isEmpty() || waiting != null)) {
            running = true;
            player.postOnAnimation(this);
        }
    }

    private void fly(Flight flight, int lane) {
        flight.lane = lane;
        lanes[lane] = flight;
        flights.add(flight);
    }

    /**
     * Keeps [flight], which no lane takes now, for the lane that frees soonest for it, when that is within [MOST_WAIT] of
     * a flight. One message waits at a time; another that finds no lane meanwhile is dropped, as before.
     */
    private void hold(Flight flight, long now, long duration, float gap) {
        if (waiting != null) return;
        int soonest = -1;
        long when = Long.MAX_VALUE;
        for (int i = 0; i < lanes.length; i++) {
            Flight last = lanes[i];
            long free = last == null ? now : freeAt(last.start, last.width, flight.width, width, duration, gap);
            if (free < when) {
                when = free;
                soonest = i;
            }
        }
        long until = now + (long) (MOST_WAIT * duration);
        if (soonest < 0 || when > until) return;
        waiting = flight;
        waitingLane = soonest;
        waitUntil = until;
    }

    /** The waiting message starts across once its lane takes it, or is dropped once it waited too long. */
    private void sendWaiting(long now, long duration, float gap) {
        if (waiting == null) return;
        Flight last = waitingLane < lanes.length ? lanes[waitingLane] : null;
        if (waitingLane >= lanes.length || now > waitUntil) {
            letWait();
        } else if (last == null || clear(now, last.start, last.width, waiting.width, width, duration, gap)) {
            waiting.start = now;
            fly(waiting, waitingLane);
            letWait();
        }
    }

    private void letWait() {
        waiting = null;
        waitingLane = -1;
    }

    /** Empties every lane and drops the waiting message: what flew is gone, and the lanes are free at once. */
    private void emptyLanes() {
        flights.clear();
        Arrays.fill(lanes, null);
        letWait();
    }

    /** Each frame: follows the player, moves the messages on, and asks for the next frame while any fly. */
    @Override
    public void run() {
        if (!player.isAttachedToWindow()) {
            leave();
            return;
        }
        if (!follow() || small()) {
            // Made small (Q12-R7: the lanes kept what flew, and stayed busy once it was large again).
            emptyLanes();
            running = false;
            invalidateSelf();
            return;
        }
        long now = SystemClock.uptimeMillis();
        long duration = duration(Settings.choice(Features.CHOICE_DANMAKU_CHAT_SPEED));
        for (Iterator<Flight> it = flights.iterator(); it.hasNext(); ) {
            if (now - it.next().start >= duration) it.remove();
        }
        sendWaiting(now, duration, fill.getTextSize());
        invalidateSelf();
        running = !flights.isEmpty() || waiting != null;
        if (running) player.postOnAnimation(this);
    }

    @Override
    public void draw(Canvas canvas) {
        if (flights.isEmpty()) return;
        long now = SystemClock.uptimeMillis();
        long duration = duration(Settings.choice(Features.CHOICE_DANMAKU_CHAT_SPEED));
        int alpha = Math.round(opacity(Settings.choice(Features.CHOICE_DANMAKU_CHAT_OPACITY)) * fade(fadeFrom, fadeTo, now - fadeStart));
        float size = fill.getTextSize();
        // The band as the view is now (turned, resized): a message whose lane no longer fits in it is left undrawn.
        int count = lanes(textSize());
        picture.setAlpha(alpha);
        for (Flight flight : flights) {
            if (flight.lane >= count) continue;
            float x = x(width, flight.width, now - flight.start, duration);
            float y = band[0] + (flight.lane + 1) * size * 1.25f;
            // Match the metrics the message had when it entered its lane.
            outline.setTypeface(flight.face);
            fill.setTypeface(flight.face);
            outline.setColor(outlineColor(flight.color));
            outline.setAlpha(alpha);
            fill.setColor(flight.color);
            fill.setAlpha(alpha);
            for (int i = 0; i < flight.texts.length; i++) {
                float left = x + flight.lefts[i];
                Bitmap image = flight.images[i];
                if (image != null) {
                    place.set(left, y - size * IMAGE_RISE, left + flight.widths[i], y - size * IMAGE_RISE + size * IMAGE_HEIGHT);
                    canvas.drawBitmap(image, null, place, picture);
                } else if (flight.styled != null && flight.styled[i] != null) {
                    flight.styled[i].draw(canvas, left, y, outline, fill);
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

    /**
     * A danmaku button says whether the controls it sits among show. Only buttons in this layer's player count (not
     * another player's controls), and the messages are faint while any of them says so: a player can hold a second,
     * hidden set of controls, whose button keeps saying they don't show. A button that says they went is let go
     * even when it already left the player (taken out with its controls, it has no parent any more).
     */
    void controls(View button, boolean shown) {
        if (!shown) {
            if (!showing.remove(button)) return;
        } else {
            if (showing.contains(button) || !holds(button)) return;
            showing.add(button);
        }
        dim(!showing.isEmpty());
    }

    /** Whether [control] is in this layer's player. */
    private boolean holds(View control) {
        for (ViewParent parent = control.getParent(); parent instanceof View; parent = parent.getParent()) {
            if (parent == container) return true;
        }
        return false;
    }

    /** The player's controls showed ([shown]) or went: the messages fade to [DIMMED] of their opacity, or back, from where they are now. */
    private void dim(boolean shown) {
        float wanted = shown ? DIMMED : 1f;
        if (wanted == fadeTo) return;
        long now = SystemClock.uptimeMillis();
        fadeFrom = fade(fadeFrom, fadeTo, now - fadeStart);
        fadeTo = wanted;
        fadeStart = now;
        invalidateSelf();
    }

    /** Takes every message in flight off the player (danmaku was turned off); the layer stays for the next ones. */
    void clear() {
        DanmakuTranslate.reset();
        emptyLanes();
        invalidateSelf();
    }

    /** Stops flying and takes the layer off the video's view (the player left, or a newer layer took its place). */
    void leave() {
        DanmakuTranslate.reset();
        Danmaku.left(this);
        player.removeOnAttachStateChangeListener(watch);
        emptyLanes();
        running = false;
        if (attached) host.getOverlay().remove(this);
        attached = false;
    }

    /** Whether the player is too small for messages to fly in (picture in picture, Home's small player). */
    private boolean small() {
        return inPictureInPicture() || width < MIN_WIDTH_TEXTS * textSize();
    }

    /** Whether the player's screen shows in picture in picture. */
    private boolean inPictureInPicture() {
        Activity screen = screenOf(player.getContext());
        return screen != null && screen.isInPictureInPictureMode();
    }

    /** The screen [context] belongs to, or null. */
    static Activity screenOf(Context context) {
        for (int i = 0; i < 8 && context != null; i++) {
            if (context instanceof Activity) return (Activity) context;
            context = context instanceof ContextWrapper ? ((ContextWrapper) context).getBaseContext() : null;
        }
        return null;
    }

    private float textSize() {
        float density = player.getResources().getDisplayMetrics().scaledDensity;
        return size(Settings.choice(Features.CHOICE_DANMAKU_CHAT_SIZE)) * density;
    }

    /** Where a message [textWidth] wide is, [elapsed] ms into a [duration] ms flight across [width]. */
    public static float x(int width, float textWidth, long elapsed, long duration) {
        return width - (width + textWidth) * Math.min(1f, elapsed / (float) duration);
    }

    /** How far a fade from [from] to [to] has come, [elapsed] ms after it started. */
    static float fade(float from, float to, long elapsed) {
        return from + (to - from) * Math.max(0f, Math.min(1f, elapsed / (float) DIM_MILLIS));
    }

    /**
     * The first lane where a message [width] wide may start at [now], flying across [viewWidth] in [duration], or -1.
     * A lane's last message must have left a [gap] behind its tail, and must have left the view before the new one,
     * when longer and so faster, could reach it: when it leaves, the new one's head is still [gap] from the left edge.
     */
    static int freeLane(Flight[] lanes, long now, float width, int viewWidth, long duration, float gap, int kept) {
        for (int i = 0; i < lanes.length; i++) {
            Flight last = lanes[i];
            if (i != kept && (last == null || clear(now, last.start, last.width, width, viewWidth, duration, gap))) return i;
        }
        return -1;
    }

    /**
     * When a message [width] wide may first start behind one [lastWidth] wide that started at [lastStart] (see clear):
     * once the last one's tail left a [gap], and once the last one leaves before the new one could reach it.
     */
    static long freeAt(long lastStart, float lastWidth, float width, int viewWidth, long duration, float gap) {
        float lastSpeed = Math.max((viewWidth + lastWidth) / duration, 0.001f);
        double gapLeft = lastStart + (lastWidth + gap) / lastSpeed;
        double caughtUp = lastStart + duration - duration * Math.max(0f, viewWidth - gap) / (viewWidth + width);
        return (long) Math.ceil(Math.max(gapLeft, caughtUp));
    }

    /** Whether a message [width] wide may start at [now] behind one [lastWidth] wide that started at [lastStart] (see freeLane). */
    static boolean clear(long now, long lastStart, float lastWidth, float width, int viewWidth, long duration, float gap) {
        float lastSpeed = Math.max((viewWidth + lastWidth) / duration, 0.001f);
        if (now < lastStart + (lastWidth + gap) / lastSpeed) return false;
        return x(viewWidth, width, lastStart + duration - now, duration) >= gap;
    }

    /** Reads the band for the view as it is now into [band]; how many lanes for text of [size] fit in it. */
    private int lanes(float size) {
        String clear = Settings.choice(Features.CHOICE_DANMAKU_CHAT_KEEP_CLEAR);
        band(width, height, Settings.choice(Features.CHOICE_DANMAKU_CHAT_AREA), clear, band);
        return laneCount(band[1] - band[0], size, !clears(clear));
    }

    /**
     * How many lanes fit in [span] pixels for text of [size]: one at least when [oneAtLeast] (the first lane may then
     * reach a little past the area, still in the view), else none when not even one fits, so a strip kept clear stays so.
     */
    public static int laneCount(float span, float size, boolean oneAtLeast) {
        return size <= 0 ? 0 : Math.max(oneAtLeast ? 1 : 0, (int) (span / (size * 1.25f)));
    }

    /** Whether [clear] keeps any strip of the picture clear. */
    public static boolean clears(String clear) {
        return "top".equals(clear) || "bottom".equals(clear) || "both".equals(clear);
    }

    /**
     * Where the lanes go in a view [width] x [height] that holds the video, put in [out] as {top, bottom} in pixels.
     * With no strip kept clear ([clear] none), from the view's top down to the chosen [area] of the view, as before.
     * Keeping strips clear ("top", "bottom", "both"), all is measured on the picture, taken as 16:9, as large as fits
     * and centred, as Twitch shows a stream (black bars above and below it are left out): from the picture's top, less
     * its top strip, down to the area of the picture, less its bottom strip.
     */
    public static void band(int width, int height, String area, String clear, float[] out) {
        float top = 0;
        float bottom = height * area(area);
        if (clears(clear)) {
            float picture = Math.min(height, width * 9f / 16f);
            float pictureTop = (height - picture) / 2f;
            top = pictureTop + ("bottom".equals(clear) ? 0 : picture * TOP_CLEAR);
            bottom = pictureTop + picture * ("top".equals(clear) ? area(area) : Math.min(area(area), 1 - BOTTOM_CLEAR));
        }
        out[0] = top;
        out[1] = Math.max(top, bottom);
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

    /** The chosen text color for regular danmaku messages (opaque; opacity has its own setting). */
    public static int textColor() {
        String picked = Settings.choice(Features.CHOICE_DANMAKU_CHAT_COLOR);
        if (picked == null) return WHITE;
        switch (picked) {
            case "yellow": return 0xFFFFE066;
            case "cyan": return 0xFF66E8FF;
            case "green": return 0xFF7CFF8A;
            case "pink": return 0xFFFF8AD8;
            case "orange": return 0xFFFFA84C;
            case "black": return BLACK;
            case "custom":
                String[] hex = Settings.words(Features.LIST_DANMAKU_CHAT_COLOR_HEX);
                return hex.length == 0 ? WHITE : parseHex(hex[0]);
            default: return WHITE;
        }
    }

    /** Parses a hex color (#RGB, #RRGGBB, or #AARRGGBB, with or without #) into an opaque ARGB int, or [WHITE]. */
    public static int parseHex(String raw) {
        if (raw == null) return WHITE;
        String s = raw.trim();
        if (s.startsWith("#")) s = s.substring(1);
        if (s.length() == 3) {
            s = "" + s.charAt(0) + s.charAt(0) + s.charAt(1) + s.charAt(1) + s.charAt(2) + s.charAt(2);
        } else if (s.length() == 8) {
            s = s.substring(2);
        }
        if (s.length() != 6) return WHITE;
        try {
            return 0xFF000000 | Integer.parseInt(s, 16);
        } catch (NumberFormatException invalid) {
            return WHITE;
        }
    }

    /** Uses a white outline for very dark text colors so they stay readable over dark video scenes, and black otherwise. */
    public static int outlineColor(int color) {
        int r = (color >> 16) & 0xFF;
        int g = (color >> 8) & 0xFF;
        int b = color & 0xFF;
        int luminance = (299 * r + 587 * g + 114 * b) / 1000;
        return luminance < DARK_MAX_LUMINANCE ? WHITE : BLACK;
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
