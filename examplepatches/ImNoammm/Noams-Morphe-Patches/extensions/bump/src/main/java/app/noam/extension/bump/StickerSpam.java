package app.noam.extension.bump;

import android.app.Activity;
import android.app.Dialog;
import android.graphics.PixelFormat;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadLocalRandom;

import kotlin.jvm.functions.Function1;

/**
 * Sticker bursts. Holding a sticker on a friend through a 3, 2, 1 countdown and letting go keeps its send
 * session open and asks how many to send. The rest of that number then goes out a fixed number at a time: the next
 * one starts when the core answers for an earlier one. Bump gives every finger on a sticker a session of its own,
 * each a stream to the server, so a burst opens more of them the same way, up to {@link #MAX_SESSIONS}.
 * They all end when the last answer is in. The stickers sent while it was held count toward the number.
 */
public final class StickerSpam {
    static final String KEY = "endless_stickers";
    private static final long LOCK_AFTER_MS = 3000;
    /** How many stickers may wait for the core's answer at once, in all sessions together. */
    private static final int AT_ONCE = 64;
    /** A friend's Bump shows about 85 stickers a second, however many sessions they come from; more wouldn't be seen. */
    private static final int MAX_SESSIONS = 10;
    /** A session more for each so many stickers. */
    private static final int PER_SESSION = 50;
    /** A session that didn't open within this time gets no share of the stickers. */
    private static final long OPEN_WITHIN_MS = 1000;
    /** So many failures in a row mean that Bump doesn't take any more. */
    private static final int GIVE_UP_AFTER = 20;
    /** A burst that's over sooner than this shows no progress. */
    private static final long SHOW_AFTER_MS = 300;
    private static final Executor WORK = Executors.newSingleThreadExecutor(work -> new Thread(work, "NoamStickers"));
    private static final Function1<Object, Object> NOTHING = value -> null;

    /** One of Bump's send sessions. */
    private static final class Session {
        final Press press;
        final Object queue;
        /** Bump's own object; null once it ended. */
        Object bump;
        /** The id the core gave it, known from its first tick on. */
        long id;
        boolean open;
        /** Bump refused one of its stickers: it sends no more, and ends when the ones on their way are answered. */
        boolean refused;
        int waiting;

        Session(Press press, Object queue, Object bump) {
            this.press = press;
            this.queue = queue;
            this.bump = bump;
        }
    }

    /** One sticker held with one or more fingers, from the first start Bump was told about. */
    private static final class Press {
        final long startedAt = SystemClock.uptimeMillis();
        /** Bump's own press start, and the value it was called with. */
        final Object start;
        final Object pressed;
        final List<Session> sessions = new ArrayList<>();
        int fingers;
        /** While it's held, a session ticks many times a second. */
        long tickedAt = startedAt;
        /** What Bump sends the stickers with. */
        Object repository;
        int atOnce = AT_ONCE;
        View mark;
        WindowManager windows;
        final Handler handler = new Handler(Looper.getMainLooper());
        Dialog dialog;
        boolean ended;
        boolean asking;
        boolean fast;
        boolean stopped;
        boolean done;
        /** Bump's own while it was held, and after that the ones the core answered for. */
        int sent;
        int wanted;
        int waiting;
        int failed;
        int failedInRow;
        long burstAt;
        TextView progress;

        Press(Object start, Object pressed) {
            this.start = start;
            this.pressed = pressed;
        }
    }

    // Keyed by identity, not equals/hashCode: down() runs before Bump finishes constructing the pointer
    // state object, so calling its own (data-class generated) hashCode() there would crash on a field
    // it hasn't assigned yet. System.identityHashCode() never touches the object's own methods.
    private static final Map<Integer, Long> STREAM_OF = new HashMap<>();
    private static final Map<Long, Press> PRESSES = new HashMap<>();
    private static final Map<Object, Session> BY_SESSION = new WeakHashMap<>();
    private static Press starting;

    private StickerSpam() {
    }

    static boolean enabled() {
        return Utils.getBoolean(KEY, false);
    }

    /** A finger went down in the sticker area: its pointer state and the stream id its press will carry. */
    public static synchronized void down(Object pointer, Object target, long stream) {
        STREAM_OF.put(System.identityHashCode(pointer), stream);
    }

    /** A press is about to start; Bump's own start runs right after and makes the session. */
    public static synchronized Object start(Object start, Object pressed) {
        starting = null;
        if (!enabled()) return start;
        // One more finger on a sticker that's already held belongs to the same press.
        Press press = null;
        for (Press held : PRESSES.values()) {
            // Not one whose end never came.
            if (held.start.equals(start) && SystemClock.uptimeMillis() - held.tickedAt < LOCK_AFTER_MS) press = held;
        }
        if (press == null) {
            press = new Press(start, pressed);
            Activity activity = Utils.resumedActivity();
            if (activity != null) tickCountdown(activity, press, 3);
        }
        press.fingers++;
        PRESSES.put(stream(pressed), press);
        starting = press;
        return start;
    }

    /** Bump queued the new session of the press that just started. */
    public static synchronized void session(Object queue, Object session) {
        if (starting != null) {
            Session made = new Session(starting, queue, session);
            starting.sessions.add(made);
            BY_SESSION.put(session, made);
        }
        starting = null;
    }

    /** A press is about to end; returns what to call in place of Bump's end. */
    public static synchronized Object end(Object end, Object argument, Object pointer) {
        Long stream = STREAM_OF.remove(System.identityHashCode(pointer));
        Press press = stream == null ? null : PRESSES.remove(stream);
        // Of several fingers the last one to leave decides; for the others Bump ends one session each.
        if (press == null || --press.fingers > 0) return end;
        press.ended = true;
        clearMark(press);
        Activity activity = Utils.resumedActivity();
        long held = SystemClock.uptimeMillis() - press.startedAt;
        boolean lock = enabled() && held >= LOCK_AFTER_MS && activity != null;
        for (Session session : new ArrayList<>(press.sessions)) {
            // Out of Bump's queue, so later presses end their own sessions, not this one. The ones Bump already
            // ended aren't in it anymore.
            if (lock && remove(session.queue, session.bump)) {
                lock = false;
                press.asking = true;
            } else {
                BY_SESSION.remove(session.bump);
                press.sessions.remove(session);
            }
        }
        if (!press.asking) return end;
        press.dialog = Ui.askNumber(activity, "Send how many?",
                press.sent + (press.sent == 1 ? " was" : " were") + " sent while you held it.",
                String.valueOf(Math.max(100, press.sent + 1)),
                count -> {
                    synchronized (StickerSpam.class) {
                        burst(press, count);
                    }
                },
                () -> {
                    synchronized (StickerSpam.class) {
                        finish(press);
                    }
                });
        return NOTHING;
    }

    /**
     * Bump's ticker is about to send one sticker of a session; not while the box is open, nor after it. The step
     * carries the session's id.
     */
    public static synchronized boolean skip(Object bump, Object step) {
        Session session = BY_SESSION.get(bump);
        if (session == null) return false;
        Press press = session.press;
        press.tickedAt = SystemClock.uptimeMillis();
        if (!session.open && !session.refused) {
            session.open = true;
            session.id = stream(step);
            if (press.fast) WORK.execute(() -> send(press));
        }
        if (press.done || press.asking || press.fast) return true;
        press.sent++;
        return false;
    }

    /** Bump sends a sticker of a session with this repository. */
    public static synchronized void sending(Object bump, Object repository) {
        Session session = BY_SESSION.get(bump);
        if (session != null) session.press.repository = repository;
    }

    /** Bump went to the background. */
    public static synchronized void appHidden() {
        for (Session session : new ArrayList<>(BY_SESSION.values())) {
            if (session.press.asking) finish(session.press);
            else if (session.press.fast) stop(session.press);
        }
    }

    private static void burst(Press press, int count) {
        if (press.done) return;
        press.asking = false;
        press.dialog = null;
        press.wanted = count;
        if (press.sent >= count || press.repository == null || !press.sessions.get(0).open) {
            finish(press);
            return;
        }
        press.fast = true;
        press.burstAt = SystemClock.uptimeMillis();
        openMore(press, sessionsFor(count - press.sent));
        press.handler.postDelayed(() -> showProgress(press), SHOW_AFTER_MS);
        WORK.execute(() -> send(press));
    }

    private static int sessionsFor(int stickers) {
        return Math.min(MAX_SESSIONS, 1 + stickers / PER_SESSION);
    }

    /** Presses the sticker with more fingers, so to say: each start makes a session with a stream id of its own. */
    @SuppressWarnings("unchecked")
    private static void openMore(Press press, int wanted) {
        int open = 0;
        for (Session session : BY_SESSION.values()) if (session.bump != null) open++;
        try {
            for (int more = Math.min(wanted - 1, MAX_SESSIONS - open); more > 0; more--) {
                starting = press;
                // A random id, the way Bump picks one for a finger.
                Object pressed = press.pressed.getClass().getConstructor(long.class)
                        .newInstance(ThreadLocalRandom.current().nextLong(1, Long.MAX_VALUE));
                ((Function1<Object, Object>) press.start).invoke(pressed);
                if (starting != null) break; // Bump didn't make one.
                Session made = press.sessions.get(press.sessions.size() - 1);
                remove(made.queue, made.bump);
            }
        } catch (Throwable ignored) {
        }
        starting = null;
    }

    /** Sends until enough are waiting for an answer, each in the open session with the fewest waiting. */
    private static void send(Press press) {
        while (true) {
            Session session = null;
            synchronized (StickerSpam.class) {
                if (press.stopped || press.waiting >= press.atOnce
                        || press.sent + press.failed + press.waiting >= press.wanted) return;
                // The first session is open before the others and would take them all.
                boolean opening = SystemClock.uptimeMillis() - press.burstAt < OPEN_WITHIN_MS;
                int sharing = 0;
                for (Session each : press.sessions) {
                    if (each.open || opening && !each.refused) sharing++;
                    if (each.open && (session == null || each.waiting < session.waiting)) session = each;
                }
                if (session == null || session.waiting * sharing >= press.atOnce) return;
                press.waiting++;
                session.waiting++;
            }
            Session chosen = session;
            Bridge.sendSticker(press.repository, chosen.id, taken -> WORK.execute(() -> answered(press, chosen, taken)));
        }
    }

    private static void answered(Press press, Session session, boolean taken) {
        synchronized (StickerSpam.class) {
            press.waiting--;
            session.waiting--;
            if (taken) {
                press.sent++;
                press.failedInRow = 0;
            } else {
                press.failed++;
                if (++press.failedInRow == GIVE_UP_AFTER && !press.stopped) stop(press);
                drop(press, session);
            }
            if (session.refused && session.waiting == 0) end(session);
            if (press.waiting == 0 && (press.stopped || press.sent + press.failed >= press.wanted)) {
                if (press.failed > 0) Utils.toast(press.sent + " of " + press.wanted + " sent. Bump didn't take the rest.");
                finish(press);
                return;
            }
        }
        send(press);
    }

    /** Bump refused a sticker of this session: go on with fewer sessions and fewer at once, down to one. */
    private static void drop(Press press, Session session) {
        int open = 0;
        for (Session each : press.sessions) if (each.open) open++;
        if (!session.open || open < 2 || press.done) return;
        press.atOnce -= press.atOnce / open;
        session.open = false;
        session.refused = true;
    }

    /** What Bump's own end does to a session: clear its keep-going flag, so its ticker stops. */
    private static void end(Session session) {
        if (session.bump == null) return;
        Field flag = keepGoing(session.bump);
        if (flag != null) {
            try {
                flag.setBoolean(session.bump, false);
            } catch (Throwable ignored) {
            }
        }
        // The map forgets a session once nothing else keeps it.
        session.bump = null;
    }

    /** No more sends. The sessions end once the ones on their way are answered. */
    private static void stop(Press press) {
        if (press.stopped || press.done) return;
        press.stopped = true;
        press.handler.post(() -> clearMark(press));
        if (press.waiting == 0) finish(press);
    }

    /** "1240 of 9999" and a cross that stops, where the countdown was. */
    private static void showProgress(Press press) {
        synchronized (StickerSpam.class) {
            Activity activity = Utils.resumedActivity();
            if (press.done || press.stopped || activity == null) return;
            LinearLayout pill = Ui.progressPill(activity, press.wanted + " of " + press.wanted, view -> {
                synchronized (StickerSpam.class) {
                    stop(press);
                }
            });
            press.progress = (TextView) pill.getChildAt(0);
            addMark(activity, press, pill, ViewGroup.LayoutParams.WRAP_CONTENT, true);
        }
        updateProgress(press);
    }

    private static void updateProgress(Press press) {
        synchronized (StickerSpam.class) {
            if (press.mark == null) return;
            press.progress.setText(press.sent + " of " + press.wanted);
        }
        press.handler.postDelayed(() -> updateProgress(press), 100);
    }

    private static void finish(Press press) {
        if (press.done) return;
        press.done = true;
        press.asking = false;
        press.handler.post(() -> clearMark(press));
        if (press.dialog != null) {
            Dialog dialog = press.dialog;
            press.dialog = null;
            new Handler(Looper.getMainLooper()).post(() -> {
                try {
                    dialog.dismiss();
                } catch (Throwable ignored) {
                }
            });
        }
        for (Session session : press.sessions) end(session);
    }

    /** 3, 2, 1 in the middle of the screen while a sticker is held, so letting go now is a visible choice, not
     * a guess at 3 seconds. Checked before touching the mark at all: a tick can fire just as the press ends. */
    private static void tickCountdown(Activity activity, Press press, int n) {
        if (press.ended) return;
        clearMark(press);
        if (n <= 0) return;
        addMark(activity, press, Ui.countBadge(activity, 36, n), Ui.dp(activity, 36), false);
        press.handler.postDelayed(() -> {
            synchronized (StickerSpam.class) {
                tickCountdown(activity, press, n - 1);
            }
        }, 1000);
    }

    private static void addMark(Activity activity, Press press, View mark, int size, boolean touchable) {
        int margin = Ui.dp(activity, 12);
        FrameLayout frame = new FrameLayout(activity);
        // Room for the shadow.
        frame.setPadding(margin, margin, margin, margin);
        frame.setClipToPadding(false);
        frame.addView(mark, new FrameLayout.LayoutParams(size, size, Gravity.CENTER));

        WindowManager.LayoutParams params = new WindowManager.LayoutParams(
                WindowManager.LayoutParams.WRAP_CONTENT, WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.TYPE_APPLICATION,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                        | (touchable ? WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL : WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE)
                        | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
                PixelFormat.TRANSLUCENT);
        params.gravity = Gravity.CENTER;
        params.windowAnimations = android.R.style.Animation_Toast;
        press.windows = activity.getWindowManager();
        press.mark = frame;
        try {
            press.windows.addView(frame, params);
        } catch (Throwable error) {
            press.mark = null;
        }
    }

    private static void clearMark(Press press) {
        if (press.mark == null) return;
        try {
            press.windows.removeViewImmediate(press.mark);
        } catch (Throwable ignored) {
        }
        press.mark = null;
    }

    @SuppressWarnings("unchecked")
    private static boolean remove(Object queue, Object session) {
        if (queue instanceof Collection) return ((Collection<Object>) queue).remove(session);
        try {
            return (Boolean) queue.getClass().getMethod("remove", Object.class).invoke(queue, session);
        } catch (Throwable error) {
            return false;
        }
    }

    /** The session's volatile keep-going flag. */
    private static Field keepGoing(Object session) {
        for (Field field : session.getClass().getDeclaredFields()) {
            if (field.getType() == boolean.class && Modifier.isVolatile(field.getModifiers())) {
                field.setAccessible(true);
                return field;
            }
        }
        return null;
    }

    /** The stream id inside Bump's press value, the same one its pointer state carries. */
    private static long stream(Object pressed) {
        if (pressed != null) {
            for (Field field : pressed.getClass().getDeclaredFields()) {
                if (field.getType() != long.class || Modifier.isStatic(field.getModifiers())) continue;
                try {
                    field.setAccessible(true);
                    return field.getLong(pressed);
                } catch (Throwable ignored) {
                    break;
                }
            }
        }
        return Long.MIN_VALUE;
    }
}
