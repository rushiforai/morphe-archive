package app.morphe.extension.syncforreddit.ui.haptics;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.view.HapticFeedbackConstants;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.lang.ref.WeakReference;
import java.util.Map;
import java.util.WeakHashMap;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.shared.Utils;
import app.morphe.extension.syncforreddit.settings.SyncUpSettings;

/**
 * Small, crisp taps for the things a finger does in Sync, following Google's guidance.
 *
 * <p><b>The rules this follows</b>, from Android's haptics principles: prefer
 * {@link View#performHapticFeedback} with the constant made for the action, since it follows
 * the reader's Touch feedback setting, needs no permission, and is tuned by each phone's maker;
 * keep frequent ones subtle; and given a choice between a buzzy vibration and none, choose none.
 * So every tap here is one of the system's own, and the newer ones fall back to an older constant
 * that says the same thing rather than to a raw vibration.
 *
 * <p>Sync's own one source of vibration is a 10 ms one-shot buzz on its swipe actions and its
 * image peek, which is exactly what that guidance warns against, and it is answered here as well.
 *
 * @noinspection unused
 */
public final class Haptics {
    /**
     * Whether ours are on, off until the reader turns it on. Android's own Touch feedback setting
     * is followed regardless.
     */
    static final String KEY = "sync_up_haptics";

    // Each thing that can be felt, with a switch of its own on the advanced page, all on until
    // turned off. The names match the rows the patch writes.

    public static final String VOTES = "sync_up_haptics_votes";
    public static final String SAVES = "sync_up_haptics_saves";
    public static final String JOINS = "sync_up_haptics_joins";
    public static final String SENDING = "sync_up_haptics_sending";
    public static final String SWITCHES = "sync_up_haptics_switches";
    public static final String ERRORS = "sync_up_haptics_errors";
    public static final String COPYING = "sync_up_haptics_copying";
    public static final String EYEDROPPER = "sync_up_haptics_eyedropper";
    public static final String REFRESH = "sync_up_haptics_refresh";
    public static final String SWIPE_ACTIONS = "sync_up_haptics_swipe_actions";
    public static final String FOLDING = "sync_up_haptics_folding";
    public static final String PEEK = "sync_up_haptics_peek";
    public static final String DRAG_OUT = "sync_up_haptics_drag_out";
    public static final String POSTS_OPENING = "sync_up_haptics_posts_opening";
    public static final String MEDIA_OPENING = "sync_up_haptics_media_opening";
    public static final String SHEETS = "sync_up_haptics_sheets";
    public static final String SWIPE_BACK = "sync_up_haptics_swipe_back";
    public static final String SWIPE_AWAY = "sync_up_haptics_swipe_away";
    public static final String BACK_GESTURE = "sync_up_haptics_back_gesture";
    public static final String SCROLL = "sync_up_haptics_scroll";
    public static final String ALBUM = "sync_up_haptics_album";
    public static final String BAR = "sync_up_haptics_bar";
    public static final String PILL = "sync_up_haptics_pill";
    public static final String VIDEO_BUTTONS = "sync_up_haptics_video_buttons";
    public static final String SCRUBBING = "sync_up_haptics_scrubbing";
    public static final String SEEKING = "sync_up_haptics_seeking";
    public static final String VOLUME = "sync_up_haptics_volume";

    /** Moving from one thing to the next: a page, a post, a tab. The lightest there is. */
    public static final int TICK = 0;
    public static final int TOGGLE_ON = 1;
    public static final int TOGGLE_OFF = 2;
    /** Something that was asked for has worked: sent, saved, copied. */
    public static final int CONFIRM = 3;
    /** Something that was asked for has not worked, or there is nowhere further to go. */
    public static final int REJECT = 4;
    /** A pull or a swipe has gone far enough to do something if let go now. */
    public static final int THRESHOLD_ON = 5;
    /** The same pull brought back, so letting go now does nothing. */
    public static final int THRESHOLD_OFF = 6;
    public static final int LONG_PRESS = 7;
    /** Something has been picked up to be moved. */
    public static final int DRAG_START = 8;
    /** Something let go has come to rest. */
    public static final int SETTLED = 9;

    // Shaped ones, each felt as the motion it goes with rather than as a tap, where the phone
    // can play Android's shaped primitives; anywhere else they are the tap beside them.

    /** Something opening out, such as a folded thread: a rise that catches at the top. */
    public static final int OPENING = 10;
    /** Something folding away: a fall that lands. */
    public static final int CLOSING = 11;
    /** A vote up: a small rise. */
    public static final int RISE = 12;
    /** A vote down: a small fall. */
    public static final int FALL = 13;
    /** Something the reader wrote has gone: a lift, then a firm click as it lands. */
    public static final int SENT = 14;
    /** A refresh let go of past its threshold, felt as the spinner takes off. */
    public static final int SPIN = 15;
    /** A step up or back: a tick a little higher than {@link #TICK_DOWN}. */
    public static final int TICK_UP = 16;
    /** A step down or on. */
    public static final int TICK_DOWN = 17;
    /** A post opened, alone or beside the feed. */
    public static final int POST_OPENED = 18;
    /** A picture, an album, or a video opened in the viewer. */
    public static final int MEDIA_OPENED = 19;
    /** One of Sync's sheets coming up from the bottom: a menu, the search panel, a list. */
    public static final int SHEET_UP = 20;
    /** A back gesture let go into closing the screen. */
    public static final int SNAPPED = 22;
    /** A back gesture let go without closing it. */
    public static final int SLACK = 23;
    /** A video paused by its button: it stops. */
    public static final int PAUSED = 24;
    /** A video played again by its button: it starts. */
    public static final int RESUMED = 25;

    /** When one of the viewer's video buttons was last pressed. */
    private static long videoPressedAt;

    /** How long after a press a change of the player's is the press's, rather than its own. */
    private static final long PRESS_MS = 400;

    /** The page an album was last on, so that turning it is felt in its direction. */
    private static int lastPage = -1;

    /**
     * Two taps closer together than this are one. A pull wavering across its threshold, or a
     * request sent twice, would otherwise be felt as a rattle.
     */
    private static final long SAME_TAP_MS = 60;

    private static WeakReference<Activity> front = new WeakReference<>(null);
    private static final int[] LAST_KIND = {-1};
    private static long lastAt;

    /** Each pull-to-refresh's state: whether it is past the point where letting go refreshes. */
    private static final Map<View, Boolean> PULLED_FAR_ENOUGH = new app.morphe.extension.syncforreddit.ui.ScreenMap<>();

    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    private Haptics() {}

    /** Overridden by the patch. */
    public static boolean isPatchIncluded() {
        return false;
    }

    static boolean on() {
        return isPatchIncluded() && SyncUpSettings.flag(KEY, false);
    }

    /** Whether ours are on and this one of them has not been turned off. */
    public static boolean allows(String trigger) {
        return on() && SyncUpSettings.flag(trigger, true);
    }

    /** Keeps the screen in front, for the taps that are not handed a view of their own. */
    public static void watch(Application application) {
        if (!isPatchIncluded()) return;
        sayWhatThisPhoneCanPlay(application);
        application.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
            @Override
            public void onActivityResumed(@NonNull Activity activity) {
                front = new WeakReference<>(activity);
                if (activity.getWindow() != null) {
                    Motion.watchWindow(activity.getWindow().getDecorView());
                }
            }

            @Override
            public void onActivityCreated(@NonNull Activity activity, @Nullable Bundle saved) {
                // Only a viewer opened now, not one rebuilt after a rotation or a fold.
                if (saved == null && isViewer(activity)) felt(MEDIA_OPENED, MEDIA_OPENING);
            }

            @Override
            public void onActivityStarted(@NonNull Activity a) {}

            @Override
            public void onActivityPaused(@NonNull Activity a) {}

            @Override
            public void onActivityStopped(@NonNull Activity a) {}

            @Override
            public void onActivitySaveInstanceState(@NonNull Activity a, @NonNull Bundle b) {}

            @Override
            public void onActivityDestroyed(@NonNull Activity a) {}
        });
    }

    /** Says once, for anyone reading a log from a phone, what this phone can play. */
    private static void sayWhatThisPhoneCanPlay(Application application) {
        try {
            String can = Shaped.supported(application) + "; " + Glide.describe(application);
            Logger.printInfo(() -> "haptics: this phone plays " + can);
        } catch (Throwable ignored) {
            // Only a log line.
        }
    }

    private static boolean isViewer(Activity activity) {
        return activity.getClass().getSimpleName().endsWith("ImageActivity");
    }

    /** A tap felt through the screen in front, where its switch is on. */
    public static void felt(int kind, String trigger) {
        if (allows(trigger)) felt(kind);
    }

    /** When a vote was last felt on the tap, ahead of its request. */
    private static long aheadAt;

    /**
     * A vote felt on the tap itself, where the glass look shows the vote at once. Its request,
     * going out a moment later, is then not felt a second time.
     */
    public static void ahead(@Nullable View view, int kind) {
        if (!allows(VOTES)) return;
        aheadAt = android.os.SystemClock.uptimeMillis();
        perform(view, kind);
    }

    /** @return Whether a vote was just felt on its tap. */
    static boolean feltAhead() {
        return android.os.SystemClock.uptimeMillis() - aheadAt < 3000;
    }

    /** A tap felt through a view, where its switch is on. */
    public static void perform(@Nullable View view, int kind, String trigger) {
        if (allows(trigger)) perform(view, kind);
    }

    /** A tap felt through the screen in front, from anywhere, on any thread. */
    static void felt(int kind) {
        if (!on()) return;
        if (Looper.myLooper() != Looper.getMainLooper()) {
            MAIN.post(() -> felt(kind));
            return;
        }
        perform(null, kind);
    }

    /**
     * A tap felt through a view of the screen it happened on.
     *
     * <p>A shaped tap is played on the vibrator and needs no view, so it is tried first: a
     * screen closing is felt as it goes, when it is finishing and no longer fit to tap through.
     * Only the plain tap, which Android plays through a view, needs one that is still showing.
     */
    static void perform(@Nullable View view, int kind) {
        if (!on()) return;
        try {
            long now = SystemClock.uptimeMillis();
            if (kind == LAST_KIND[0] && now - lastAt < SAME_TAP_MS) {
                return;
            }
            LAST_KIND[0] = kind;
            lastAt = now;

            Context context = view != null ? view.getContext() : Utils.getContext();
            if (Shaped.play(context, kind)) {
                Logger.printDebug(() -> "haptics: " + kind + " shaped");
                return;
            }

            View through = view;
            if (through == null || !through.isAttachedToWindow()) {
                Activity activity = front.get();
                if (activity == null || activity.getWindow() == null) {
                    return;
                }
                through = activity.getWindow().getDecorView();
            }
            int constant = constantFor(kind, Build.VERSION.SDK_INT);
            boolean done = through.performHapticFeedback(constant);
            Logger.printDebug(() -> "haptics: " + kind + " as " + constant + " -> " + done);
        } catch (Throwable ex) {
            Logger.printInfo(() -> "haptics: could not tap: " + ex);
        }
    }

    /**
     * The system's constant for a kind of tap on a given Android. The ones added in Android 14
     * fall back to the older constant closest in meaning, which Google says a phone makes the
     * same light click for that it always has.
     */
    static int constantFor(int kind, int sdk) {
        boolean android14 = sdk >= 34;
        boolean android11 = sdk >= 30;
        switch (kind) {
            case TOGGLE_ON:
                return android14 ? HapticFeedbackConstants.TOGGLE_ON
                        : HapticFeedbackConstants.CONTEXT_CLICK;
            case TOGGLE_OFF:
                return android14 ? HapticFeedbackConstants.TOGGLE_OFF
                        : HapticFeedbackConstants.CLOCK_TICK;
            case CONFIRM:
                return android11 ? HapticFeedbackConstants.CONFIRM
                        : HapticFeedbackConstants.VIRTUAL_KEY;
            case REJECT:
                return android11 ? HapticFeedbackConstants.REJECT
                        : HapticFeedbackConstants.LONG_PRESS;
            case THRESHOLD_ON:
                return android14 ? HapticFeedbackConstants.GESTURE_THRESHOLD_ACTIVATE
                        : HapticFeedbackConstants.CONTEXT_CLICK;
            case THRESHOLD_OFF:
                return android14 ? HapticFeedbackConstants.GESTURE_THRESHOLD_DEACTIVATE
                        : HapticFeedbackConstants.CLOCK_TICK;
            case LONG_PRESS:
                return HapticFeedbackConstants.LONG_PRESS;
            case DRAG_START:
                return android14 ? HapticFeedbackConstants.DRAG_START
                        : HapticFeedbackConstants.LONG_PRESS;
            case SETTLED:
                return android11 ? HapticFeedbackConstants.GESTURE_END
                        : HapticFeedbackConstants.CLOCK_TICK;
            case OPENING:
            case RISE:
                return android14 ? HapticFeedbackConstants.TOGGLE_ON
                        : HapticFeedbackConstants.CONTEXT_CLICK;
            case CLOSING:
            case FALL:
                return android14 ? HapticFeedbackConstants.TOGGLE_OFF
                        : HapticFeedbackConstants.CLOCK_TICK;
            case SENT:
                return android11 ? HapticFeedbackConstants.CONFIRM
                        : HapticFeedbackConstants.VIRTUAL_KEY;
            case SPIN:
                return HapticFeedbackConstants.NO_HAPTICS;
            case POST_OPENED:
            case MEDIA_OPENED:
            case SHEET_UP:
            case SNAPPED:
            case SLACK:
            case PAUSED:
            case RESUMED:
            case TICK_UP:
            case TICK_DOWN:
                return android14 ? HapticFeedbackConstants.SEGMENT_TICK
                        : HapticFeedbackConstants.CLOCK_TICK;
            case TICK:
            default:
                return android14 ? HapticFeedbackConstants.SEGMENT_TICK
                        : HapticFeedbackConstants.CLOCK_TICK;
        }
    }

    /**
     * For something of ours that already tapped before this patch existed: the tap chosen here
     * where ours are on, nothing where its own switch is off, and the old constant where ours
     * are off or the patch was left out, so that neither changes what it did before.
     */
    public static void performOr(View view, int kind, int without, String trigger) {
        if (on()) {
            perform(view, kind, trigger);
        } else if (view != null) {
            view.performHapticFeedback(without);
        }
    }

    // ---- What the patch calls from inside Sync ----

    /**
     * In place of Sync's 10 ms buzz, when a swipe action on a post or a comment crosses the
     * point where letting go will do it.
     *
     * @return Whether it was answered, so that Sync's own buzz is left out.
     */
    public static boolean insteadOfSwipeBuzz(boolean forced) {
        // Ours off is Sync's own buzz, as it always was; this one off is nothing at all.
        if (!on()) return false;
        felt(THRESHOLD_ON, SWIPE_ACTIONS);
        return true;
    }

    /** In place of Sync's buzz as the image peek moves from one of its buttons to the next. */
    public static boolean insteadOfPeekBuzz() {
        if (!on()) return false;
        felt(TICK, PEEK);
        return true;
    }

    /**
     * A pull-to-refresh being dragged, with how far it has come and how far it has to go: a tap
     * as it passes the point where letting go refreshes, and a softer one if it is brought back.
     */
    public static void pulled(View refresh, float distance, float needed) {
        if (!allows(REFRESH) || refresh == null || needed <= 0) return;
        boolean far = distance > needed;
        Boolean was = PULLED_FAR_ENOUGH.get(refresh);
        PULLED_FAR_ENOUGH.put(refresh, far);
        if (was == null) {
            if (far) perform(refresh, THRESHOLD_ON);
            return;
        }
        if (far != was) {
            perform(refresh, far ? THRESHOLD_ON : THRESHOLD_OFF);
        }
    }

    /** The pull let go of, so the next one starts afresh; past the threshold, it refreshes. */
    public static void released(View refresh) {
        if (refresh == null) return;
        Boolean far = PULLED_FAR_ENOUGH.remove(refresh);
        if (Boolean.TRUE.equals(far)) perform(refresh, SPIN, REFRESH);
    }

    /** A switch in the settings, turned to the value it now has. */
    public static void switched(Object preference, boolean now) {
        felt(now ? TOGGLE_ON : TOGGLE_OFF, SWITCHES);
    }

    /** A thread folded away. */
    public static void commentCollapsed() {
        felt(CLOSING, FOLDING);
    }

    /** A folded thread opened again. */
    public static void commentExpanded() {
        felt(OPENING, FOLDING);
    }

    /** An album turned to another picture, felt in the direction it was turned. */
    public static void pageTurned(int page) {
        int was = lastPage;
        lastPage = page;
        felt(was >= 0 && page < was ? TICK_UP : TICK_DOWN, ALBUM);
    }

    /** A post's comments given their view: the post has opened, alone or beside the feed. */
    public static void postOpened(Object fragment, View view) {
        perform(view, POST_OPENED, POSTS_OPENING);
    }

    /**
     * One of Sync's sheets given its view, which is the sheet coming up. Not where a button has
     * just been felt opening it: the button's own tap is what the reader pressed, and a swell on
     * top of it made the buttons that open a sheet feel unlike the ones that do not (issue #87).
     */
    public static void sheetShown(View view) {
        if (SystemClock.uptimeMillis() - buttonAt < AFTER_A_BUTTON_MS) return;
        felt(SHEET_UP, SHEETS);
    }

    /** When a button was last felt, and how long a sheet it opens is taken to be its doing. */
    private static long buttonAt = Long.MIN_VALUE / 2;
    private static final long AFTER_A_BUTTON_MS = 700;

    /** One of the viewer's play, pause, or volume buttons pressed. */
    public static void videoButton() {
        videoPressedAt = SystemClock.uptimeMillis();
    }

    private static boolean pressed() {
        return SystemClock.uptimeMillis() - videoPressedAt < PRESS_MS;
    }

    /** The player paused: felt only where a button asked, not when the viewer pauses it. */
    public static void videoPaused() {
        if (pressed()) felt(PAUSED, VIDEO_BUTTONS);
    }

    public static void videoResumed() {
        if (pressed()) felt(RESUMED, VIDEO_BUTTONS);
    }

    public static void videoMuted() {
        if (pressed()) felt(TOGGLE_OFF, VIDEO_BUTTONS);
    }

    public static void videoUnmuted() {
        if (pressed()) felt(TOGGLE_ON, VIDEO_BUTTONS);
    }

    /** The viewer's speed buttons, and its button back to the start. */
    public static void videoFaster() {
        felt(TICK_UP, VIDEO_BUTTONS);
    }

    public static void videoSlower() {
        felt(TICK_DOWN, VIDEO_BUTTONS);
    }

    public static void videoBack() {
        felt(TICK_UP, VIDEO_BUTTONS);
    }

    /** Words that say something went wrong, as Sync and these patches word it. */
    private static final java.util.regex.Pattern WENT_WRONG = java.util.regex.Pattern.compile(
            "\\b(error|errors|failed|failure|could ?n[o']t|can ?n?[o']t|unable|invalid|denied|"
                    + "refused|not available|not allowed|must be online|no connection|"
                    + "not supported)\\b",
            java.util.regex.Pattern.CASE_INSENSITIVE);

    /**
     * Sync about to pop a message up: felt as a refusal where it says something went wrong, and
     * as nothing otherwise, since most messages are only news.
     */
    public static void said(@Nullable String words) {
        if (words == null || !allows(ERRORS)) return;
        if (looksLikeAnError(words)) felt(REJECT);
    }

    static boolean looksLikeAnError(String words) {
        return WENT_WRONG.matcher(words).find();
    }

    /** A button on the bottom bar or the rail. */
    public static void navigated() {
        button(null);
    }

    /**
     * A button pressed on any of the bars: the bottom bar, the side bar, the floating button
     * and what stands beside it, and the comment navigation bar. Each is felt alike, whatever
     * it goes on to do.
     */
    public static void button(@Nullable View view) {
        buttonAt = SystemClock.uptimeMillis();
        if (view != null) perform(view, TICK, BAR);
        else felt(TICK, BAR);
    }

    /**
     * Has a button felt as {@link #button} as it is tapped, leaving its tap to whatever handles
     * it. Through a touch listener rather than its click listener, which belongs to Sync.
     */
    @android.annotation.SuppressLint("ClickableViewAccessibility")
    public static void feltAsAButton(@Nullable View view) {
        if (view == null || BUTTONS.containsKey(view)) return;
        BUTTONS.put(view, Boolean.TRUE);
        view.setOnTouchListener((touched, event) -> {
            if (event.getActionMasked() == android.view.MotionEvent.ACTION_UP
                    && event.getX() >= 0 && event.getY() >= 0
                    && event.getX() <= touched.getWidth() && event.getY() <= touched.getHeight()
                    && event.getEventTime() - event.getDownTime()
                            < android.view.ViewConfiguration.getLongPressTimeout()
                    && touched.isEnabled()) {
                button(touched);
            }
            return false;
        });
    }

    private static final java.util.Map<View, Boolean> BUTTONS =
            new app.morphe.extension.syncforreddit.ui.ScreenMap<>();
}
