package io.github.jordanwoodson.extension.shared.rumble;

import android.app.Activity;
import android.content.ComponentCallbacks;
import android.content.Context;
import android.content.res.Configuration;
import android.graphics.Rect;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.view.InputDevice;
import android.view.KeyCharacterMap;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowInsets;

import java.lang.ref.WeakReference;
import java.util.Collections;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

import io.github.jordanwoodson.extension.shared.Logger;
import io.github.jordanwoodson.extension.shared.Strings;
import io.github.jordanwoodson.extension.shared.settings.Settings;

/**
 * Remote control for Rumble's video page. The phone player only takes touches (Rumble's TV player handles keys,
 * but the phone app never shows it), so a TV remote, gamepad or keyboard can't pause or skip the video. While
 * the video page's player is on screen:
 *
 * <ul>
 *   <li>OK, Enter, Space and A play and pause; the media play, pause and play/pause keys do what they say.</li>
 *   <li>Left and right, rewind and fast forward skip 10 s (or the Skip interval), where the video can seek.</li>
 *   <li>Back, and a keyboard's Escape, leave the player as Rumble's Back does (out of full screen, or the page into the mini player),
 *       taken before the views, where Compose could spend it on moving a D-pad focus. On a display that stays in
 *       landscape it closes the page to the mini player (see {@link #onFullScreenBack}).</li>
 *   <li>Up, down and every other key go to Rumble as before. The page keeps no D-pad focus of its own: Compose
 *       moves it through the screen behind the page (a search's results, say), so OK, left and right are the
 *       player's there too.</li>
 *   <li>While a text field has focus, a keyboard's keys go to it, and a remote's too while the on-screen keyboard
 *       is up. A field that the video covers doesn't count.</li>
 *   <li>While one of Rumble's sheets is up (the player's menu, a video's More), OK, left and right are the
 *       sheet's: its focused switch or slider takes them, as in the unpatched app. The media keys still work.</li>
 * </ul>
 *
 * Rumble's player methods are found in its TV key handler and reached through bridged stubs.
 */
@SuppressWarnings("unused")
public final class RumbleRemote {
    static final String KEY = "remote_keys";

    /** Rumble's TV player skips 10 s per key. */
    private static final int SEEK_MILLIS = 10_000;

    private static final int NONE = 0;
    private static final int OK = 1;
    private static final int PLAY = 2;
    private static final int PAUSE = 3;
    private static final int TOGGLE = 4;
    private static final int BACKWARD = 5;
    private static final int FORWARD = 6;
    private static final int BACK = 7;

    /** Each player's screen type as Rumble last set it; the video page's are these. */
    private static final Map<Object, String> TYPES = Collections.synchronizedMap(new WeakHashMap<>());
    private static final String EMBEDDED = "EMBEDDED";
    private static final String FULL_SCREEN = "FULL_SCREEN_";
    private static final String MINIMIZED = "MINIMIZED";
    /** Media3's video frame, inflated from XML, so the name survives R8. */
    private static final String FRAME = "androidx.media3.ui.AspectRatioFrameLayout";

    /** Compose's sheet states (ModalBottomSheetState), as they were made. Any thread. */
    private static final Map<Object, Boolean> SHEETS = Collections.synchronizedMap(new WeakHashMap<>());

    /** Keys whose down event was taken here; the matching up event is taken too. Main thread. */
    private static final Set<Integer> CLAIMED = new HashSet<>();

    private RumbleRemote() {
    }

    /** Injection point: the start of the player's screen type setter (feed, video page, full screen, mini player). */
    public static void onPlayerType(Object player, Object type) {
        if (player != null) TYPES.put(player, String.valueOf(type));
    }

    /** Injection point: the constructor of Compose Material's ModalBottomSheetState. */
    public static void onSheet(Object state) {
        if (state != null) SHEETS.put(state, Boolean.TRUE);
    }

    /** Whether one of Rumble's sheets is up, over the player or anything else. Main thread. */
    static boolean sheetOpen() {
        Object[] states;
        synchronized (SHEETS) {
            states = SHEETS.keySet().toArray();
        }
        for (Object state : states) {
            try {
                if (sheetVisible(state)) return true;
            } catch (Throwable t) {
                Logger.d("remote: sheet " + t);
            }
        }
        return false;
    }

    /**
     * Injection point: the start of the main activity's dispatchKeyEvent. True takes the event; false lets the
     * activity dispatch it as usual.
     */
    public static boolean dispatch(Activity activity, KeyEvent event) {
        if (activity == null || event == null) return false;
        RumblePausedInfo.seen(activity);
        try {
            int code = event.getKeyCode();
            if (event.getAction() == KeyEvent.ACTION_UP) {
                if (!CLAIMED.remove(code)) return false;
                if (kind(code) == BACK && !event.isCanceled()) {
                    Logger.d("remote: back");
                    activity.onBackPressed();
                }
                return true;
            }
            if (event.getAction() != KeyEvent.ACTION_DOWN) return false;
            int kind = kind(code);
            if (kind == NONE || !on()) return false;
            View[] frame = {null};
            Object player = pagePlayer(activity, frame);
            if (player == null) return false;
            // Media keys never type; the rest belong to a text field someone types into.
            boolean media = code != KeyEvent.KEYCODE_DPAD_LEFT && code != KeyEvent.KEYCODE_DPAD_RIGHT
                    && kind != OK && kind != BACK;
            if (!media && typing(activity, event, kind, frame[0])) return false;
            // A sheet over the player has the focus that OK, left and right act on. Back closes it as Rumble does.
            if (!media && kind != BACK && sheetOpen()) return false;
            CLAIMED.add(code);
            if (kind == BACK) return true;
            if (event.getRepeatCount() > 0 && kind != BACKWARD && kind != FORWARD) return true;
            act(activity, frame[0], player, kind);
            return true;
        } catch (Throwable t) {
            Logger.d("remote: " + t);
            return false;
        }
    }

    private static boolean on() {
        return Settings.isRegistered(KEY) && Settings.isEnabled(KEY);
    }

    private static int kind(int code) {
        switch (code) {
            case KeyEvent.KEYCODE_DPAD_CENTER:
            case KeyEvent.KEYCODE_ENTER:
            case KeyEvent.KEYCODE_NUMPAD_ENTER:
            case KeyEvent.KEYCODE_SPACE:
            case KeyEvent.KEYCODE_BUTTON_A:
                return OK;
            case KeyEvent.KEYCODE_MEDIA_PLAY:
                return PLAY;
            case KeyEvent.KEYCODE_MEDIA_PAUSE:
                return PAUSE;
            case KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE:
                return TOGGLE;
            case KeyEvent.KEYCODE_DPAD_LEFT:
            case KeyEvent.KEYCODE_MEDIA_REWIND:
                return BACKWARD;
            case KeyEvent.KEYCODE_DPAD_RIGHT:
            case KeyEvent.KEYCODE_MEDIA_FAST_FORWARD:
                return FORWARD;
            case KeyEvent.KEYCODE_BACK:
            case KeyEvent.KEYCODE_ESCAPE:
                return BACK;
            default:
                return NONE;
        }
    }

    /** Plays, pauses or skips, and says so over the player: with its controls hidden nothing else would. */
    private static void act(Activity activity, View frame, Object player, int kind) {
        String text;
        boolean paused = false;
        switch (kind) {
            case OK:
            case TOGGLE:
                paused = isPlaying(player);
                if (paused) pause(player);
                else play(player);
                text = paused ? Strings.t("Paused") : Strings.t("Playing");
                break;
            case PLAY:
                play(player);
                text = Strings.t("Playing");
                break;
            case PAUSE:
                pause(player);
                paused = true;
                text = Strings.t("Paused");
                break;
            case BACKWARD:
            case FORWARD:
                // Live streams without rewind can't seek; Rumble's TV player ignores the keys there too.
                if (!canSeek(player)) {
                    Logger.d("remote: can't seek");
                    return;
                }
                int millis = RumblePlayer.seekMillis(SEEK_MILLIS);
                if (kind == FORWARD) seekForward(player, millis);
                else seekBack(player, millis);
                text = (kind == FORWARD ? "+" : "-") + millis / 1000 + " s";
                break;
            default:
                return;
        }
        Logger.d("remote: " + (kind == BACKWARD || kind == FORWARD ? text : paused ? "Paused" : "Playing"));
        RumbleGestures.flash(activity, text, frame);
        // A skip leaves the player as it was; play and pause said what they did.
        boolean skipped = kind == BACKWARD || kind == FORWARD;
        RumblePausedInfo.onRemote(activity, frame, player, skipped ? !isPlaying(player) : paused);
    }

    /**
     * The video page's player shown in this activity: the one Rumble last put on the video page (embedded or full
     * screen) whose Media3 player (the content's or an ad's) the largest video frame on screen shows. Feed
     * previews, Shorts, the mini player and picture-in-picture have other types. The frame goes into {@code shown}.
     */
    static Object pagePlayer(Activity activity, View[] shown) {
        Object[] best = {null};
        long[] bestArea = {0};
        frames(activity.getWindow().getDecorView(), frame -> {
            long area = (long) frame.getWidth() * frame.getHeight();
            if (area <= bestArea[0] || !(frame.getParent() instanceof View)) return;
            Object media = viewPlayer((View) frame.getParent());
            if (media == null) return;
            synchronized (TYPES) {
                for (Map.Entry<Object, String> entry : TYPES.entrySet()) {
                    String type = entry.getValue();
                    if ((EMBEDDED.equals(type) || type.startsWith(FULL_SCREEN)) && plays(entry.getKey(), media)) {
                        best[0] = entry.getKey();
                        bestArea[0] = area;
                        shown[0] = frame;
                        return;
                    }
                }
            }
        });
        return best[0];
    }

    /** Whether the mini player shows this Media3 player. */
    static boolean minimized(Object media) {
        synchronized (TYPES) {
            for (Map.Entry<Object, String> entry : TYPES.entrySet()) {
                if (MINIMIZED.equals(entry.getValue()) && plays(entry.getKey(), media)) return true;
            }
        }
        return false;
    }

    /** Whether this player is the video page's, not in full screen, and plays with this Media3 player. */
    static boolean embedded(Object player, Object media) {
        return EMBEDDED.equals(TYPES.get(player)) && plays(player, media);
    }

    private interface FrameVisitor {
        void visit(View frame);
    }

    private static void frames(View view, FrameVisitor visitor) {
        if (view.getVisibility() != View.VISIBLE) return;
        if (view.getClass().getName().equals(FRAME) && view.isShown() && view.getWidth() > 0) visitor.visit(view);
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) frames(group.getChildAt(i), visitor);
        }
    }

    /**
     * Whether the key belongs to a focused text field. A Compose text field can keep the focus behind the video
     * page (search, after opening a result), where a remote's OK would only bring its keyboard up, so a remote's
     * keys count only while the on-screen keyboard shows. A keyboard's do in a field that can be seen, except Back
     * and OK, which type nothing. Some remotes call themselves a full keyboard, so the field behind the video
     * mustn't have their Space, left and right either.
     */
    private static boolean typing(Activity activity, KeyEvent event, int kind, View frame) {
        View focus = activity.getCurrentFocus();
        if (focus == null || !focus.onCheckIsTextEditor()) return false;
        if (keyboardShown(activity)) return true;
        if (!fromKeyboard(event) || kind == BACK || event.getKeyCode() == KeyEvent.KEYCODE_DPAD_CENTER) return false;
        return !covers(frame, focus);
    }

    /** Whether the player view around the video frame lies over the place that has the focus in this view. */
    private static boolean covers(View frame, View focus) {
        Rect field = new Rect();
        // Compose answers with the focused field's place in its view.
        focus.getFocusedRect(field);
        View player = (View) frame.getParent();
        int[] at = new int[2];
        player.getLocationInWindow(at);
        int[] origin = new int[2];
        focus.getLocationInWindow(origin);
        return field.left + origin[0] < at[0] + player.getWidth() && field.right + origin[0] > at[0]
                && field.top + origin[1] < at[1] + player.getHeight() && field.bottom + origin[1] > at[1];
    }

    private static boolean fromKeyboard(KeyEvent event) {
        if (event.isFromSource(InputDevice.SOURCE_DPAD) || event.isFromSource(InputDevice.SOURCE_GAMEPAD)) return false;
        KeyCharacterMap map = event.getKeyCharacterMap();
        int type = map == null ? KeyCharacterMap.NUMERIC : map.getKeyboardType();
        return type == KeyCharacterMap.FULL || type == KeyCharacterMap.ALPHA;
    }

    private static boolean keyboardShown(Activity activity) {
        View decor = activity.getWindow().getDecorView();
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            WindowInsets insets = decor.getRootWindowInsets();
            return insets != null && insets.isVisible(WindowInsets.Type.ime());
        }
        Rect frame = new Rect();
        decor.getWindowVisibleDisplayFrame(frame);
        int height = decor.getRootView().getHeight();
        return height > 0 && height - frame.bottom > height / 5;
    }

    // ---------------------------------------------------------------------------------------------
    // Back on a display that can't turn

    /** How long the display has to turn after Rumble asked for portrait. A phone takes a few tenths of a second. */
    private static final long TURN_MILLIS = 1500;
    /** The main thread's handler, made when Back first leaves full screen. */
    private static Handler main;
    /** A Back is waiting to see whether the display turns. Main thread. */
    private static boolean turning;
    /** The window's size (in dp) in which a request for portrait changed nothing, or null. Main thread. */
    private static String fixedLandscape;

    /** Forgets that the display stays in landscape once it is in portrait after all. */
    private static final ComponentCallbacks TURNED = new ComponentCallbacks() {
        @Override
        public void onConfigurationChanged(Configuration configuration) {
            if (configuration.orientation == Configuration.ORIENTATION_PORTRAIT) fixedLandscape = null;
        }

        @Override
        public void onLowMemory() {
        }
    };

    /**
     * Injection point: Back on the video page in full screen, before Rumble leaves full screen. On a phone-class
     * device Rumble only asks for portrait there and leaves full screen when the display has turned. A TV box's
     * display never turns, so every Back did nothing (issue #145). When the display is still in landscape a moment
     * after the request, Lurk closes the page to the mini player, and from then on Back does so at once in a window
     * of this size. True when the page was closed here; false lets Rumble go on.
     */
    public static boolean onFullScreenBack(Object page) {
        try {
            if (page == null || !on()) return false;
            String size = landscapeSize();
            if (size == null) return false;
            if (size.equals(fixedLandscape)) {
                Logger.d("remote: back, the display stays in landscape");
                collapse(page);
                return true;
            }
            if (!turning) {
                turning = true;
                WeakReference<Object> waiting = new WeakReference<>(page);
                if (main == null) main = new Handler(Looper.getMainLooper());
                main.postDelayed(() -> askedForPortrait(waiting.get(), size), TURN_MILLIS);
            }
        } catch (Throwable t) {
            Logger.d("remote: back " + t);
        }
        return false;
    }

    /** A moment after Rumble asked for portrait: closes the page if nothing changed. */
    private static void askedForPortrait(Object page, String size) {
        turning = false;
        try {
            // A tablet, or a phone that turned, has left full screen by now.
            if (page == null || !on() || !size.equals(landscapeSize()) || !fullScreen(page) || collapsed(page)) return;
            Logger.d("remote: back, the display didn't turn to portrait");
            if (fixedLandscape == null) {
                Context context = Settings.appContext();
                context.unregisterComponentCallbacks(TURNED);
                context.registerComponentCallbacks(TURNED);
            }
            fixedLandscape = size;
            collapse(page);
        } catch (Throwable t) {
            Logger.d("remote: back " + t);
        }
    }

    /**
     * Injection point: whether the display is in landscape, where the page picks the player's screen type. The page
     * that Lurk closed on a display that stays in landscape shows the mini player, not a full screen.
     */
    public static boolean landscape(Object page, boolean landscape) {
        try {
            return landscape && !(fixedLandscape != null && page != null && on() && collapsed(page)
                    && fixedLandscape.equals(landscapeSize()));
        } catch (Throwable t) {
            Logger.d("remote: landscape " + t);
            return landscape;
        }
    }

    /** The app's size in dp while it is in landscape, as Rumble reads it, or null. */
    private static String landscapeSize() {
        Context context = Settings.appContext();
        if (context == null) return null;
        Configuration configuration = context.getResources().getConfiguration();
        if (configuration.orientation != Configuration.ORIENTATION_LANDSCAPE) return null;
        return configuration.screenWidthDp + "x" + configuration.screenHeightDp;
    }

    // ---------------------------------------------------------------------------------------------
    // Replaced at patch time with calls to the player's and Media3's renamed methods.

    /** Whether the video page is in full screen. */
    private static boolean fullScreen(Object page) {
        return false;
    }

    /** Whether the video page is closed to the mini player. */
    private static boolean collapsed(Object page) {
        return false;
    }

    /** Closes the video page to the mini player, as Rumble's Back does outside full screen. */
    private static void collapse(Object page) {
    }

    /** The Media3 player a PlayerView shows, or null for any other view. */
    static Object viewPlayer(View view) {
        return null;
    }

    /** Whether the Media3 player is one of the player's (its content's or its ads'). */
    private static boolean plays(Object player, Object media) {
        return false;
    }

    static boolean isPlaying(Object player) {
        return false;
    }

    /** ModalBottomSheetState.isVisible. */
    private static boolean sheetVisible(Object state) {
        return false;
    }

    private static void play(Object player) {
    }

    private static void pause(Object player) {
    }

    /** False for live streams without rewind. */
    private static boolean canSeek(Object player) {
        return false;
    }

    private static void seekBack(Object player, int millis) {
    }

    private static void seekForward(Object player, int millis) {
    }
}
