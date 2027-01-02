package tw.maps;

import android.content.ContentValues;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.util.Log;
import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;

/**
 * Whether a camera just passed is still there, asked with the card Maps asks its own such questions with, on the phone and
 * in the car, if reports are switched on in Pamogug. No more than two a trip, silent, and gone by itself: no answer says
 * nothing. An answer goes to Pamogug and never to Google.
 */
public final class RoadQuestions {
    private static final String TAG = "PamogugReports", FILE = "pamogug_questions";
    static final int A_TRIP = 2;
    /** The numbers of ckeb. */
    private static final int GONE = 3, STILL = 5;
    private static final int CARD_SECONDS = 10, AFTER_MS = 2000, WAIT_MS = 8000, OVER_MS = 30_000;
    /** By then the card has gone, with the thanks for an answer. */
    private static final int DONE_MS = WAIT_MS + CARD_SECONDS * 1000 + 12_000;
    /** With another camera this close the card would hide what is said of that one. */
    static final int CLEAR_M = 400;
    static final long AGAIN_MS = 30L * 24 * 60 * 60_000;

    private static final Handler main = new Handler(Looper.getMainLooper());
    private static final Random random = new Random();
    /** The points asked about on this trip. */
    private static final Set<String> trip = new HashSet<>();
    /** What puts cards up (bmkx), whether it did so by b rather than a, the last card (bmgd) for one of ours and its bmad. */
    private static Object queue, warned, route;
    private static long offSince;
    private static boolean byB;
    /** The number of the camera asked about, or 0. */
    private static volatile long asking;
    /** The same: a route that is renewed no longer has it. */
    private static volatile CameraPlace asked;

    private RoadQuestions() {}

    // ---- called by Maps ------------------------------------------------------------------

    /** A card is made with this (bmad). */
    public static void made(Object with) { route = with; }

    /** A card goes to the [queue] (bmkx) by its method a. */
    public static void byA(Object queue, Object prompt) { queued(queue, prompt, false); }

    /** The same by its method b. */
    public static void byB(Object queue, Object prompt) { queued(queue, prompt, true); }

    private static void queued(Object queue, Object prompt, boolean byB) {
        try {
            if (!prompt.getClass().getSimpleName().equals("bmgd") || NativeCameraEvents.place(prompt) == null) return;
            synchronized (RoadQuestions.class) {
                RoadQuestions.queue = queue;
                RoadQuestions.byB = byB;
                warned = prompt;
            }
        } catch (Throwable t) {
            Log.w(TAG, "card not read", t);
        }
    }

    /** Whether the card for an announcement (bmra) gets its two buttons, for which Maps wants an account. */
    public static boolean open(Object announcement) {
        try {
            return asking != 0 && (long) NativeCameraEvents.get(announcement, "a") == asking;
        } catch (Throwable t) {
            return false;
        }
    }

    /** Whether the [answer] (ckeb) about an event is on one of ours: then Maps must not send it. */
    public static boolean answered(long id, Object kind, Object answer) {
        if (!CameraEvents.ours(id)) return false;
        try {
            String point = point(NativeCameraEvents.placeOf(id));
            if (id != asking || point == null) return true;
            int number = (int) NativeCameraEvents.get(answer, "g");
            if (number != STILL && number != GONE) return true;
            ContentValues tap = new ContentValues();
            tap.put("answer", number == STILL ? "still" : "gone");
            tap.put("point", point);
            RoadReports.hand(tap);
            answers().edit().putLong(point, System.currentTimeMillis()).apply();
        } catch (Throwable t) {
            Log.w(TAG, "an answer is lost", t);
        }
        return true;
    }

    // ---- from NativeCameraUi and NativeCameraEvents --------------------------------------

    static CameraPlace asked(long id) { return about(id) ? asked : null; }

    static boolean about(long id) { return id != 0 && id == asking; }

    static String title(CameraPlace place, boolean chinese) {
        boolean speed = place.kind == CameraPlace.Kind.SPEED;
        return chinese ? (speed ? "測速照相" : "科技執法") + "還在嗎？" : (speed ? "Speed camera" : "Camera") + " still there?";
    }

    /** Whether there is navigation, said about once a second. Without it for a while, as also between two routes, a trip is over. */
    static synchronized void navigating(boolean on) {
        long now = SystemClock.elapsedRealtime();
        if (on) { offSince = 0; return; }
        if (offSince == 0) offSince = now;
        if (now - offSince < OVER_MS || trip.isEmpty() && warned == null) return;
        Log.i(TAG, "trip over, asked " + trip.size());
        trip.clear();
        queue = warned = null;
    }

    /** What the car's buttons say, which would be whether something has been "cleared": while ours is up, the words the phone has. */
    public static CharSequence still(CharSequence maps) { return asking == 0 ? maps : NativeCameraEvents.chinese() ? "還在" : "Still there"; }

    public static CharSequence gone(CharSequence maps) { return asking == 0 ? maps : NativeCameraEvents.chinese() ? "不在了" : "Not there"; }

    /** The camera [id] has been passed, being [at] metres on a route with [items]. */
    static void passed(long id, List<CameraAhead.Item> items, double at) {
        try {
            CameraPlace place = NativeCameraEvents.placeOf(id);
            String point = point(place);
            if (point == null || !RoadReports.on()) return;
            // To try it: adb shell setprop log.tag.PamogugQuestions DEBUG
            boolean trying = Log.isLoggable("PamogugQuestions", Log.DEBUG);
            Set<String> lately = trying ? new HashSet<>() : lately(answers(), System.currentTimeMillis());
            synchronized (RoadQuestions.class) {
                if (warned == null || trip.contains(point) || lately.contains(point) || !clear(items, at)) return;
                boolean reported = place.cameras.get(0).reported;
                double drawn = trying ? 0 : random.nextDouble();
                if (!chosen(A_TRIP - trip.size(), left(items, at, lately), reported, drawn)) return;
            }
            main.postDelayed(() -> ask(id, place, point), AFTER_MS);
        } catch (Throwable t) {
            Log.w(TAG, "not asked", t);
        }
    }

    // --------------------------------------------------------------------------------------

    private static void ask(long id, CameraPlace place, String point) {
        try {
            Object queue, warned;
            boolean byB;
            synchronized (RoadQuestions.class) {
                queue = RoadQuestions.queue; warned = RoadQuestions.warned; byB = RoadQuestions.byB;
                if (queue == null || warned == null) return;
                Object announcement = NativeCameraEvents.get(warned, "f");
                // Maps did not announce it, having had no time.
                if ((long) NativeCameraEvents.get(announcement, "a") != id) return;
                trip.add(point);
            }
            Object card = null;
            // Not much later: by then nobody knows which one is meant.
            Object until = Class.forName("j$.time.Instant").getMethod("ofEpochMilli", long.class).invoke(null, System.currentTimeMillis() + WAIT_MS);
            for (Constructor<?> c : warned.getClass().getConstructors()) {
                if (c.getParameterCount() == 7) card = c.newInstance(NativeCameraEvents.declared(warned, "v").get(warned), route, NativeCameraEvents.get(warned, "f"), true, false, until, false);
            }
            Object like = warned.getClass().getField("a").get(null);
            warned.getClass().getField("n").set(card, NativeCameraEvents.lasting(like, CARD_SECONDS));
            asked = place;
            asking = id;
            main.postDelayed(() -> { if (asking == id) asking = 0; }, DONE_MS);
            for (Method m : queue.getClass().getMethods()) {
                if (m.getName().equals(byB ? "b" : "a") && m.getParameterCount() == 1) { m.invoke(queue, card); break; }
            }
            Log.i(TAG, "asked whether a camera is still there");
        } catch (Throwable t) {
            asking = 0;
            Log.w(TAG, "not asked", t);
        }
    }

    /** The point a place is, or null for several, a zone and what else is not asked about. */
    static String point(CameraPlace place) {
        if (place == null || place.end || place.kind == CameraPlace.Kind.ZONE) return null;
        Set<String> points = new LinkedHashSet<>();
        for (String id : place.ids()) points.add(id.split("/", 2)[0]);
        return points.size() == 1 ? points.iterator().next() : null;
    }

    private static boolean clear(List<CameraAhead.Item> items, double at) {
        for (CameraAhead.Item i : items) if (!i.place.end && i.metres > at && i.metres - at < CLEAR_M) return false;
        return true;
    }

    /** How many more of the route could be asked about. */
    private static int left(List<CameraAhead.Item> items, double at, Set<String> lately) {
        int n = 0;
        for (CameraAhead.Item i : items) {
            String point = i.metres > at ? point(i.place) : null;
            if (point != null && !lately.contains(point) && !trip.contains(point)) n++;
        }
        return n;
    }

    /**
     * Whether to ask now, with [open] questions and [left] more cameras to come. One that a user reported always; else each
     * of the route is as likely as the others, or it would be the first two near home every day.
     */
    static boolean chosen(int open, int left, boolean reported, double random) {
        return open > 0 && (reported || random < (double) open / (left + 1));
    }

    private static SharedPreferences answers() throws ReflectiveOperationException { return NativeCameraEvents.application().getSharedPreferences(FILE, Context.MODE_PRIVATE); }

    /** The points answered about in the last 30 days; older ones are forgotten. */
    static Set<String> lately(SharedPreferences answers, long now) {
        Set<String> lately = new HashSet<>();
        for (Map.Entry<String, ?> e : answers.getAll().entrySet()) {
            long ago = e.getValue() instanceof Long ? now - (long) e.getValue() : -1;
            if (ago >= 0 && ago < AGAIN_MS) lately.add(e.getKey()); else answers.edit().remove(e.getKey()).apply();
        }
        return lately;
    }
}
