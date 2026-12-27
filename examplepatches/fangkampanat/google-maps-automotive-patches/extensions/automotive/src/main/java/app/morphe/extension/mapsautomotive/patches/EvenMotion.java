package app.morphe.extension.mapsautomotive.patches;

import android.content.Context;
import android.hardware.display.DisplayManager;
import android.opengl.EGL14;
import android.opengl.EGLExt;
import android.view.Display;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.Collections;
import java.util.Map;
import java.util.WeakHashMap;

import app.morphe.extension.shared.Utils;

/**
 * Even map motion (patch "Even map motion", switch "even_motion", which the problem report screen turns off).
 * <p>
 * Maps asks for a map frame at every second screen refresh (30 a second at 60 Hz), and the screen shows each one as soon as
 * it is drawn. A frame that takes a little longer than the one before misses a refresh, so frames that are drawn evenly
 * stay on the screen for one, two or three refreshes: on a Dolphin (Maps 26.10) 15-33 % of the
 * map's frames came up unevenly, and 45-49 % of the floating window's.
 * <p>
 * Here every frame gets the time it is due on the screen: as many refreshes after its own start as there are between two
 * frames (two at 30 a second, three at 20). The system holds a frame that is ready early until then (Surface timestamps,
 * EGL_ANDROID_presentation_time), so only a frame that takes longer than that comes up late. Nothing more is drawn; a frame
 * that was ready early is seen one or two refreshes later than before.
 * <p>
 * The hooks: Maps' frame timer ({@link #frame}, main thread), the request it sends to a map's drawing thread
 * ({@link #requested}), and that thread's start of a frame ({@link #drawing}) and its buffer swap ({@link #swap}). A frame
 * that Maps draws for another reason has no time, and is shown as before (or gets the time of a timer call that asked for
 * none: at most a refresh or two on the screen). Two kinds of map get no times: one in a TextureView, which ignores them
 * ({@link #textureView}, counted in the report), and Maps' newer map engine, which draws elsewhere and never comes here
 * (all of the report's counts stay 0).
 */
@SuppressWarnings("unused")
public final class EvenMotion {
    static final String TAG = "MorpheEvenMotion";
    /** NATIVE_WINDOW_TIMESTAMP_AUTO: the system's own time, which takes a time set before off the surface again. */
    static final long NO_TIME = Long.MIN_VALUE;
    private static final long MS = 1_000_000;
    /** A frame older than this was not drawn for the timer's request that it carries. */
    static final long OLD_NS = 100 * MS;
    /** No frame waits for more refreshes than fit in this. */
    static final long LONGEST_WAIT_NS = 50 * MS;
    /** The screen's refresh rate is read again after this many frames. */
    private static final int READ_AGAIN = 300;
    private static final int MAX_ERRORS = 3;

    // The frame timer's thread (main): the frame it is asking for now, 0 once asked.
    private static long frameTime, frameInterval;
    private static Thread frameThread;
    private static final Map<Object, Drawer> drawers = Collections.synchronizedMap(new WeakHashMap<>());

    private static volatile Boolean on;
    /** The screen: ns between two refreshes (0: not read yet) and from a refresh to the frame timer's call. */
    private static volatile long period, offset;
    private static volatile int untilRead;
    // For the report.
    private static final Counts fast = new Counts(), slow = new Counts();
    private static volatile int errors, errorsInARow, textureFrames;
    private static volatile boolean broken;
    private static volatile String lastError;

    private EvenMotion() {
    }

    /** A frame the timer asked for: the refresh it started from (ns) and the time between two frames (ms). */
    private static final class Frame {
        final long time, interval;

        Frame(long time, long interval) {
            this.time = time;
            this.interval = interval;
        }
    }

    /** One map's drawing thread. */
    private static final class Drawer {
        /** Set by the timer, taken by the drawing thread. */
        volatile Frame asked;
        // Drawing thread only.
        Frame drawn;
        boolean timed;
    }

    /**
     * Frames since Maps started; written by a map's drawing thread. [late] counts what the processor finished too late; a
     * frame that the graphics chip finished too late is not seen here.
     */
    private static final class Counts {
        volatile int timed, late, without;
        volatile long drawnNs;

        JSONObject json() throws JSONException {
            int all = timed + late;
            return new JSONObject().put("on_time", timed).put("late", late).put("without_time", without)
                    .put("drawn_after_ms", all > 0 ? (Object) Math.round((double) drawnNs / all / MS) : JSONObject.NULL);
        }
    }

    private static boolean on() {
        Boolean known = on;
        if (known == null) on = known = SafeMode.on(SafeMode.EVEN_MOTION);
        return known && !broken;
    }

    /** Injection point: start of the frame timer's doFrame. [interval]: ms between two frames of its map. */
    public static void frame(long time, long interval) {
        frameThread = Thread.currentThread();
        frameTime = on() ? time : 0;
        frameInterval = interval;
    }

    /** Injection point: the frame timer asks a map in a TextureView for a frame. No time: the system would ignore it. */
    public static void textureView() {
        if (Thread.currentThread() != frameThread) return;
        frameTime = 0;
        textureFrames++;
    }

    /** Injection point: start of the drawing thread's "draw a frame" request, also used outside the frame timer. */
    public static void requested(Object thread) {
        long time = frameTime;
        if (time == 0 || Thread.currentThread() != frameThread) return;
        frameTime = 0;
        try {
            Drawer drawer = drawers.get(thread);
            if (drawer == null) drawers.put(thread, drawer = new Drawer());
            drawer.asked = new Frame(time, frameInterval);
        } catch (Throwable error) {
            failed(error.getClass().getSimpleName(), error);
        }
    }

    /** Injection point: the drawing thread is about to draw a frame. */
    public static void drawing(Object thread) {
        Drawer drawer = drawers.get(thread);
        if (drawer == null) return;
        drawer.drawn = drawer.asked;
        drawer.asked = null;
    }

    /** Injection point: the frame is drawn and goes to the screen next, on the drawing thread with its surface current. */
    public static void swap(Object thread) {
        Drawer drawer = drawers.get(thread);
        if (drawer == null) return;
        try {
            Frame frame = drawer.drawn;
            drawer.drawn = null;
            long due = NO_TIME;
            if (on() && readScreen()) {
                long now = System.nanoTime();
                Counts counts = frame != null && frame.interval > 40 ? slow : fast;
                if (frame == null || now - frame.time > OLD_NS) {
                    counts.without++;
                } else {
                    counts.drawnNs += now - frame.time;
                    due = due(frame.time - offset, frame.interval, period);
                    if (now >= due - period / 2) counts.late++;
                    else counts.timed++;
                    if (now >= due) due = NO_TIME;
                }
            }
            // The surface keeps the last time it got.
            if (due == NO_TIME && !drawer.timed) return;
            drawer.timed = due != NO_TIME;
            if (EGLExt.eglPresentationTimeANDROID(EGL14.eglGetCurrentDisplay(), EGL14.eglGetCurrentSurface(EGL14.EGL_DRAW), due)) {
                errorsInARow = 0;
            } else {
                // Read here, so that Maps doesn't take it for its own.
                failed("EGL error 0x" + Integer.toHexString(EGL14.eglGetError()), null);
            }
        } catch (Throwable error) {
            failed(error.getClass().getSimpleName(), error);
        }
    }

    private static void failed(String text, Throwable error) {
        lastError = text;
        errors++;
        if (++errorsInARow >= MAX_ERRORS) broken = true;
        if (errors <= MAX_ERRORS) ReportLog.w(TAG, "frame without a time: " + text + (broken ? "; off until Maps restarts" : ""), error);
    }

    /**
     * When a frame started from the refresh at [refresh] is due on the screen: [steps] refreshes later, less half a refresh,
     * since the system shows at a refresh what is due before it. (It takes the frame up at one refresh and the screen shows
     * it at the next: that is the "+ 1" here.) Plain Java.
     */
    static long due(long refresh, long interval, long period) {
        return refresh + (steps(interval, period) + 1) * period - period / 2;
    }

    /** Refreshes from a frame to the next one at one frame every [interval] ms, up to LONGEST_WAIT_NS. Plain Java. */
    static long steps(long interval, long period) {
        long most = Math.max(1, Math.round((double) LONGEST_WAIT_NS / period));
        return Math.max(1, Math.min(most, Math.round((double) interval * MS / period)));
    }

    // The main screen, whose refreshes Maps' frame timer follows.
    private static boolean readScreen() {
        if (period != 0 && untilRead-- > 0) return true;
        untilRead = READ_AGAIN;
        Context context = Utils.getContext();
        DisplayManager displays = context != null ? (DisplayManager) context.getSystemService(Context.DISPLAY_SERVICE) : null;
        Display screen = displays != null ? displays.getDisplay(Display.DEFAULT_DISPLAY) : null;
        float rate = screen != null ? screen.getRefreshRate() : 0;
        if (!(rate >= 20 && rate <= 250)) {
            period = 0;
            return false;
        }
        long read = Math.round(1e9 / rate), phase = screen.getAppVsyncOffsetNanos();
        if (read != period || phase != offset) {
            ReportLog.i(TAG, "Even map motion on: " + rate + " Hz, frame timer " + phase / 1000 + " us after a refresh");
        }
        offset = phase;
        period = read;
        return true;
    }

    /** For the problem report. */
    static JSONObject report() throws JSONException {
        return new JSONObject()
                .put("on", SafeMode.on(SafeMode.EVEN_MOTION) && !broken)
                .put("refresh_hz", period != 0 ? (Object) (Math.round(1e10 / period) / 10.0) : JSONObject.NULL)
                .put("timer_offset_us", period != 0 ? (Object) (offset / 1000) : JSONObject.NULL)
                .put("texture_view_frames", textureFrames)
                .put("up_to_40_ms", fast.json())
                .put("over_40_ms", slow.json())
                .put("errors", errors)
                .put("last_error", lastError != null ? lastError : JSONObject.NULL);
    }
}
