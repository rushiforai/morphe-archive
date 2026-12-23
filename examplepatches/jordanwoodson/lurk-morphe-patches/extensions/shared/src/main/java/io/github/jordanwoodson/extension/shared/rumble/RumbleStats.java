package io.github.jordanwoodson.extension.shared.rumble;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.os.Handler;
import android.os.Looper;
import android.util.DisplayMetrics;
import android.util.TypedValue;
import android.view.View;
import android.view.ViewTreeObserver;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import io.github.jordanwoodson.extension.shared.Logger;
import io.github.jordanwoodson.extension.shared.Strings;
import io.github.jordanwoodson.extension.shared.settings.Settings;

/**
 * Show video stats: a panel over Rumble's player with what its Media3 player reports. Media3's analytics collector
 * (one per player) hands over the video and audio formats, the video decoder's counters and the bandwidth estimate
 * as the player reports them; once a second, each video frame on screen shows the numbers of the player its player
 * view holds, with that player's buffer and live offset. The panel is a drawable in the frame's overlay, so it never
 * takes a touch. With the switch off the hooks only keep the references Media3 passes and read nothing from them.
 */
@SuppressWarnings("unused")
public final class RumbleStats {
    static final String KEY = "video_stats";
    private static final long REFRESH_MS = 1000;
    /** Media3's C.TIME_UNSET: no live offset (a recorded video, or a stream without wall-clock times). */
    private static final long TIME_UNSET = Long.MIN_VALUE + 1;
    /** The side of the square each button of Rumble's controls takes. */
    private static final int BUTTON_DP = 48;

    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    /** What each player last reported, by player. */
    private static final Map<Object, Stats> STATS = Collections.synchronizedMap(new WeakHashMap<>());
    /** The video frames that were measured, and the panel on those that show one. Main thread only. */
    private static final Map<View, Panel> FRAMES = new WeakHashMap<>();
    /** The frames of windows that aren't shown, each waiting for its window's next draw. Main thread only. */
    private static final Map<View, Boolean> HIDDEN = new WeakHashMap<>();
    private static volatile boolean ticking;

    /**
     * A key of Media3's Format.toLogString ("id=", ", res=", ", decRes=", ", drm=[" ...), each after the start or
     * ", ". Codec lists are joined with a bare comma, so a value never contains ", " followed by a key and "=".
     */
    private static final Pattern FORMAT_KEY = Pattern.compile("(?:^|, )([A-Za-z_]+)=");
    private static final Pattern COUNTER = Pattern.compile("(\\w+)=(-?\\d+)");

    private RumbleStats() {
    }

    private static final class Stats {
        volatile Object video;
        volatile Object audio;
        volatile Object counters;
        volatile long estimate;
    }

    private static Stats stats(Object collector) {
        Object player = collector == null ? null : collectorPlayer(collector);
        if (player == null) return null;
        synchronized (STATS) {
            Stats stats = STATS.get(player);
            if (stats == null) {
                stats = new Stats();
                STATS.put(player, stats);
            }
            return stats;
        }
    }

    // ---------------------------------------------------------------------------------------------
    // Injection points: the start of four methods of Media3's analytics collector.

    /** The video decoder's input format changed (the rendition being decoded). */
    public static void onVideoFormat(Object collector, Object format) {
        Stats stats = stats(collector);
        if (stats != null) stats.video = format;
        wake();
    }

    /** The audio decoder's input format changed. */
    public static void onAudioFormat(Object collector, Object format) {
        Stats stats = stats(collector);
        if (stats != null) stats.audio = format;
        wake();
    }

    /** The video renderer was enabled, with the counters it updates from then on. */
    public static void onVideoEnabled(Object collector, Object counters) {
        Stats stats = stats(collector);
        if (stats != null) stats.counters = counters;
        wake();
    }

    /** The bandwidth meter's new estimate, in bits per second. */
    public static void onBandwidth(Object collector, long bitsPerSecond) {
        Stats stats = stats(collector);
        if (stats != null) stats.estimate = bitsPerSecond;
        wake();
    }

    /** Injection point: the start of the video frame's onMeasure (Media3's AspectRatioFrameLayout). */
    public static void onFrame(View frame) {
        if (frame == null || Looper.myLooper() != Looper.getMainLooper()) return;
        if (!FRAMES.containsKey(frame)) FRAMES.put(frame, null);
        wake();
    }

    // ---------------------------------------------------------------------------------------------
    // The panel

    static {
        // Turned on while a video is paused: nothing is measured and no format arrives, so the switch itself wakes
        // the refresh. A frame behind the settings screen is drawn when its window comes back.
        Settings.onChange(RumbleStats::wake);
        RumbleControls.onChange(RumbleStats::controlsChanged);
    }

    /** Rumble's controls came or went: the panels make room for them at once, not at the next refresh. */
    private static void controlsChanged() {
        if (enabled()) MAIN.post(RumbleStats::makeRoom);
    }

    private static void makeRoom() {
        for (Map.Entry<View, Panel> entry : FRAMES.entrySet()) {
            View frame = entry.getKey();
            if (frame != null && entry.getValue() != null) entry.getValue().room(room(frame));
        }
    }

    private static boolean enabled() {
        return Settings.isRegistered(KEY) && Settings.isEnabled(KEY);
    }

    /** Starts the once-a-second refresh while the switch is on; it stops by itself. */
    private static void wake() {
        if (ticking || !enabled()) return;
        ticking = true;
        MAIN.post(RumbleStats::tick);
    }

    private static void tick() {
        boolean on = enabled();
        boolean any = false;
        for (Map.Entry<View, Panel> entry : new ArrayList<>(FRAMES.entrySet())) {
            View frame = entry.getKey();
            if (frame == null) continue;
            String[] lines = null;
            if (on && frame.isAttachedToWindow()) {
                if (frame.getWindowVisibility() != View.VISIBLE) {
                    // Behind another app (a stopped activity keeps its views): nothing to draw, so no refresh
                    // either. The panel stays as it is and is refreshed when the window is drawn again.
                    whenDrawnAgain(frame);
                    continue;
                }
                any = true;
                if (frame.isShown()) lines = lines(frame);
            }
            if (lines == null || lines.length == 0) {
                remove(frame);
                if (!frame.isAttachedToWindow()) FRAMES.remove(frame);
            } else {
                show(frame, lines);
            }
        }
        if (on && any) {
            MAIN.postDelayed(RumbleStats::tick, REFRESH_MS);
        } else {
            // The next format, estimate or measured frame starts it again.
            ticking = false;
        }
    }

    /** Starts the refresh again at the next draw of the window this frame is in. */
    private static void whenDrawnAgain(View frame) {
        if (HIDDEN.containsKey(frame)) return;
        ViewTreeObserver observer = frame.getViewTreeObserver();
        if (!observer.isAlive()) return;
        HIDDEN.put(frame, Boolean.TRUE);
        observer.addOnPreDrawListener(new ViewTreeObserver.OnPreDrawListener() {
            @Override
            public boolean onPreDraw() {
                // The window's observer it was added to, not the frame's current one: a frame that left the window
                // meanwhile has an observer of its own, and the listener would stay on the window for good. That
                // observer is only gone when the frame was attached to another window, which took it over.
                ViewTreeObserver now = observer.isAlive() ? observer : frame.getViewTreeObserver();
                now.removeOnPreDrawListener(this);
                HIDDEN.remove(frame);
                wake();
                return true;
            }
        });
    }

    private static String[] lines(View frame) {
        try {
            Object player = viewPlayer(frame.getParent());
            Stats stats = player == null ? null : STATS.get(player);
            // The mini player's picture is smaller than the panel.
            if (stats == null || RumbleRemote.minimized(player)) return null;
            Object video = stats.video;
            Object audio = stats.audio;
            Object counters = stats.counters;
            return lines(video == null ? null : formatLog(video), audio == null ? null : formatLog(audio),
                    counters == null ? null : counters.toString(), stats.estimate, bufferedMs(player),
                    // A recorded stream has an offset too (it keeps the times it was sent at): hours, and no latency.
                    live(player) ? liveOffsetMs(player) : null);
        } catch (RuntimeException e) {
            Logger.d("video stats: " + e);
            return null;
        }
    }

    /**
     * The panel's text: one line per number the player has. [video] and [audio] are Media3 format log strings
     * ("id=1, mimeType=video/avc, bitrate=4500000, codecs=avc1.640028, res=1920x1080, fps=30.0"), [counters] is
     * DecoderCounters.toString(), [buffered] and [liveOffset] are milliseconds or null.
     */
    static String[] lines(String video, String audio, String counters, long estimate, Object buffered, Object liveOffset) {
        Map<String, String> v = format(video);
        Map<String, String> a = format(audio);
        List<String> lines = new ArrayList<>();
        if (liveOffset instanceof Long && (Long) liveOffset != TIME_UNSET && (Long) liveOffset >= 0) {
            add(lines, Strings.t("Latency"), seconds((Long) liveOffset));
        }
        long bitrate = number(v.get("bitrate"));
        if (bitrate > 0 || estimate > 0) {
            add(lines, Strings.t("Bitrate"), (bitrate > 0 ? rate(bitrate) : "-")
                    + (estimate > 0 ? ", " + Strings.t("network") + " " + rate(estimate) : ""));
        }
        if (buffered instanceof Long) add(lines, Strings.t("Buffer"), seconds(Math.max(0, (Long) buffered)));
        Map<String, String> c = counters(counters);
        if (c.containsKey("droppedBuffers") && c.containsKey("renderedOutputBuffers")) {
            long dropped = number(c.get("droppedBuffers"));
            lines.add(Strings.format("Dropped %d of %d frames", dropped, dropped + number(c.get("renderedOutputBuffers"))));
        }
        String resolution = v.get("res");
        if (resolution != null) {
            double fps = decimal(v.get("fps"));
            add(lines, Strings.t("Video"), resolution + (fps > 0 ? ", " + trim(fps) + " fps" : ""));
        }
        String videoCodec = codec(v);
        String audioCodec = codec(a);
        // A stream with audio and video in one track names both codecs in the video format.
        if (videoCodec != null && audioCodec != null && videoCodec.contains(audioCodec)) audioCodec = null;
        if (videoCodec != null || audioCodec != null) {
            add(lines, Strings.t("Codecs"), (videoCodec == null ? "" : videoCodec)
                    + (videoCodec != null && audioCodec != null ? ", " : "") + (audioCodec == null ? "" : audioCodec));
        }
        long rate = number(a.get("sample_rate"));
        long channels = number(a.get("channels"));
        if (rate > 0 || channels > 0) {
            add(lines, Strings.t("Audio"), (rate > 0 ? trim(rate / 1000.0) + " kHz" : "")
                    + (rate > 0 && channels > 0 ? ", " : "") + (channels > 0 ? channels + " ch" : ""));
        }
        return lines.toArray(new String[0]);
    }

    /** A label and its value, with the values of short labels under each other in the panel's monospace. */
    private static void add(List<String> lines, String label, String value) {
        StringBuilder line = new StringBuilder(label);
        do line.append(' '); while (line.length() < 9);
        lines.add(line + value);
    }

    /** The key=value pairs of a Media3 format log string. Values may contain commas (codecs). */
    static Map<String, String> format(String log) {
        Map<String, String> values = new HashMap<>();
        if (log == null) return values;
        Matcher matcher = FORMAT_KEY.matcher(log);
        String key = null;
        int start = 0;
        while (matcher.find()) {
            if (key != null) values.put(key, log.substring(start, matcher.start()));
            key = matcher.group(1);
            start = matcher.end();
        }
        if (key != null) values.put(key, log.substring(start));
        return values;
    }

    /** The integer name=value pairs of DecoderCounters.toString(). */
    static Map<String, String> counters(String text) {
        Map<String, String> values = new HashMap<>();
        if (text == null) return values;
        Matcher matcher = COUNTER.matcher(text);
        while (matcher.find()) values.put(matcher.group(1), matcher.group(2));
        return values;
    }

    /** The codecs string, or without one the sample type after its "video/" or "audio/". */
    private static String codec(Map<String, String> format) {
        String codecs = format.get("codecs");
        if (codecs != null && !codecs.isEmpty() && !codecs.equals("null")) return codecs.replace(",", ", ");
        String type = format.get("mimeType");
        if (type == null || type.isEmpty() || type.equals("null")) return null;
        return type.substring(type.indexOf('/') + 1);
    }

    private static long number(String value) {
        if (value == null) return 0;
        try {
            return Long.parseLong(value.trim());
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private static double decimal(String value) {
        if (value == null) return 0;
        try {
            return Double.parseDouble(value.trim());
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    /** 30 for 30.0, 29.97 for 29.97003, 44.1 for 44.1. */
    private static String trim(double value) {
        String text = String.format(Locale.ROOT, "%.2f", value);
        return text.contains(".") ? text.replaceAll("0+$", "").replaceAll("\\.$", "") : text;
    }

    private static String seconds(long milliseconds) {
        return String.format(Locale.ROOT, "%.1f s", milliseconds / 1000.0);
    }

    private static String rate(long bitsPerSecond) {
        return bitsPerSecond >= 1_000_000
                ? String.format(Locale.ROOT, "%.2f Mbps", bitsPerSecond / 1_000_000.0)
                : String.format(Locale.ROOT, "%d kbps", Math.round(bitsPerSecond / 1000.0));
    }

    private static void show(View frame, String[] lines) {
        Panel panel = FRAMES.get(frame);
        if (panel == null) {
            panel = new Panel(frame);
            FRAMES.put(frame, panel);
            frame.getOverlay().add(panel);
            Logger.d("video stats: shown on a player");
        }
        int[] corner = shownCorner(frame);
        panel.room(room(frame));
        panel.show(lines, corner[0], corner[1], frame.getWidth(), frame.getHeight());
    }

    /**
     * The top left corner of the part of [frame] its parent shows, in the frame's coordinates. A zoomed frame
     * (Fill screen in landscape) is larger than the player view, which centers it and clips its edges, so the
     * panel starts there instead of at the frame's own corner.
     */
    static int[] shownCorner(View frame) {
        if (!(frame.getParent() instanceof View)) return new int[]{0, 0};
        View parent = (View) frame.getParent();
        return new int[]{
                Math.max(0, Math.min(-frame.getLeft(), frame.getWidth() - parent.getWidth())),
                Math.max(0, Math.min(-frame.getTop(), frame.getHeight() - parent.getHeight())),
        };
    }

    /**
     * The room the panel has beside the buttons that Rumble's controls put along the top of the video page's player,
     * while they are up: where it may start and where it has to end, in pixels from the left of the part of
     * [frame] that is shown. Null when no button lies over the panel's place. It would otherwise lie under Collapse.
     */
    private static int[] room(View frame) {
        try {
            Object player = viewPlayer(frame.getParent());
            if (player == null || !RumbleControls.embeddedOver(player)) return null;
            return room(frame, Math.round(BUTTON_DP * frame.getResources().getDisplayMetrics().density));
        } catch (RuntimeException e) {
            Logger.d("video stats: " + e);
            return null;
        }
    }

    /** {@link #room(View)} for buttons of this many pixels: Collapse on one side, Cast and More on the other. */
    static int[] room(View frame, int button) {
        View parent = (View) frame.getParent();
        // A wide video's frame can start below the buttons.
        if (frame.getTop() >= button) return null;
        boolean mirrored = frame.getLayoutDirection() == View.LAYOUT_DIRECTION_RTL;
        // The icons sit in the middle of their squares, and Cast's comes closer to More's, so one and a half are taken.
        int two = button * 3 / 2;
        int left = Math.max(0, frame.getLeft());
        int start = (mirrored ? two : button) - left;
        int end = parent.getWidth() - (mirrored ? button : two) - left;
        return new int[]{Math.max(0, start), end};
    }

    private static void remove(View frame) {
        Panel panel = FRAMES.get(frame);
        if (panel == null) return;
        FRAMES.put(frame, null);
        frame.getOverlay().remove(panel);
        Logger.d("video stats: removed from a player");
    }

    /** The lines on [frame]'s panel, or null without one. For the probes. */
    static String[] shown(View frame) {
        Panel panel = FRAMES.get(frame);
        return panel == null ? null : panel.lines.clone();
    }

    // ---------------------------------------------------------------------------------------------
    // Bridges, filled in by the patch with Media3's renamed classes and methods.

    /** The player of an analytics collector. */
    private static Object collectorPlayer(Object collector) {
        return null;
    }

    /** The player of a player view, or null for another view or a view without a player. */
    private static Object viewPlayer(Object playerView) {
        return null;
    }

    /** Format.toLogString(format). */
    private static String formatLog(Object format) {
        return null;
    }

    /** Player.getTotalBufferedDuration() in milliseconds, as a Long. */
    private static Object bufferedMs(Object player) {
        return null;
    }

    /** Player.getCurrentLiveOffset() in milliseconds, as a Long; C.TIME_UNSET without one. */
    private static Object liveOffsetMs(Object player) {
        return null;
    }

    /** Player.isCurrentMediaItemLive(): a stream that is still being sent. */
    private static boolean live(Object player) {
        return false;
    }

    /** White monospace lines on a translucent black box in the frame's top left corner. */
    private static final class Panel extends Drawable {
        private final Paint text = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint box = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final float margin;
        private final float padding;
        private final float radius;
        String[] lines = new String[0];
        /** Where the panel may start and has to end beside Rumble's buttons, or null while none are in its way. */
        private int[] room;

        Panel(View view) {
            DisplayMetrics metrics = view.getResources().getDisplayMetrics();
            text.setColor(Color.WHITE);
            text.setTypeface(Typeface.MONOSPACE);
            text.setTextSize(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP, 10, metrics));
            box.setColor(0xB3000000);
            margin = TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 8, metrics);
            padding = TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 6, metrics);
            radius = TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 4, metrics);
        }

        void show(String[] lines, int left, int top, int width, int height) {
            this.lines = lines;
            setBounds(left, top, width, height);
            invalidateSelf();
        }

        void room(int[] room) {
            if (Arrays.equals(this.room, room)) return;
            this.room = room;
            invalidateSelf();
        }

        @Override
        public void draw(Canvas canvas) {
            String[] current = lines;
            if (current.length == 0) return;
            Paint.FontMetrics font = text.getFontMetrics();
            float line = font.descent - font.ascent;
            float widest = 0;
            for (String value : current) widest = Math.max(widest, text.measureText(value));
            Rect bounds = getBounds();
            float left = bounds.left + (room == null ? margin : Math.max(margin, room[0]));
            // With no space between the buttons (large text), the panel waits until they go.
            if (room != null && left + widest + 2 * padding > bounds.left + room[1]) return;
            float top = bounds.top + margin;
            canvas.drawRoundRect(left, top, left + widest + 2 * padding, top + line * current.length + 2 * padding,
                    radius, radius, box);
            float baseline = top + padding - font.ascent;
            for (String value : current) {
                canvas.drawText(value, left + padding, baseline, text);
                baseline += line;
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
}
