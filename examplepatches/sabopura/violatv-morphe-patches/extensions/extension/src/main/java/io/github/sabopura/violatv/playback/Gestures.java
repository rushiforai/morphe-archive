package io.github.sabopura.violatv.playback;

import android.app.Activity;
import android.content.Context;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.media.AudioManager;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.view.Window;
import android.view.WindowManager;
import android.widget.FrameLayout;
import android.widget.TextView;

import java.lang.ref.WeakReference;

import io.github.sabopura.violatv.appearance.PlayerStyle;
import io.github.sabopura.violatv.appearance.Nocturne;
import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Settings;

/**
 * Feature D10. While the switch is on:
 *  - a video's rewind and fast forward (the buttons, the double taps and the media notification) jump by the
 *    chosen seconds instead of Twitch's 10 and 30;
 *  - on the stream screen in landscape, a vertical drag on the left third of the player sets the screen's
 *    brightness (for this app only), on the right third the media volume, with a note of the level. Twitch's
 *    own drags (down to the mini player) keep working: a drag counts as ViolaTV's only when it starts at a side
 *    and goes up or down clearly more than sideways.
 */
public final class Gestures {
    private static final int FEATURE = Features.PLAYBACK_GESTURES;
    static final String THEATRE = "tv.twitch.android.shared.ui.elements.draggable.ConstraintTheatreContainerView";
    static final long NOTE_MILLIS = 900;
    static final int NONE = 0, BRIGHTNESS = 1, VOLUME = 2;
    /** The drag in progress: what it sets, where it started, the level then, and whether it is ViolaTV's. */
    private static int side = NONE;
    private static float startY, startX;
    private static float startLevel;
    private static boolean claimed;
    /** The note of the level on screen; not held, so a screen that closed goes with it (QA 1.1.0, Q6-D1). */
    private static WeakReference<TextView> note = new WeakReference<>(null);
    /** The window whose brightness a drag set, and the player view the drag was on (see tick). */
    private static WeakReference<Window> brightened = new WeakReference<>(null);
    private static WeakReference<View> brightenedOn = new WeakReference<>(null);

    private Gestures() {
    }

    /** Hook (ReplaceCalls of Integer.valueOf in the video overlay's touch): the seconds a rewind or fast forward jumps. */
    public static Integer step(int seconds) {
        try {
            if (on()) return seconds < 0 ? -seconds(Features.CHOICE_PLAYBACK_GESTURES_BACK, 10) : seconds(Features.CHOICE_PLAYBACK_GESTURES_FORWARD, 30);
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
        }
        return seconds;
    }

    /** Hook (ReplaceCalls of the media session's seek by an amount): the notification's rewind and fast forward jump the same. */
    public static void media(Object player, int millis, Object origin) {
        int jump = millis;
        try {
            if (on()) jump = step(millis < 0 ? -1 : 1) * 1000;
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
        }
        seekBy(player, jump, origin);
    }

    static int seconds(int choice, int otherwise) {
        try {
            return Integer.parseInt(Settings.choice(choice));
        } catch (NumberFormatException unknown) {
            return otherwise;
        }
    }

    /** Hook (SkipIf at the entry of the stream screen's touch interception): true takes the drag from Twitch's views. */
    public static boolean intercept(Object container, MotionEvent event) {
        try {
            ViewGroup screen = (ViewGroup) container;
            if (!THEATRE.equals(screen.getClass().getName())) return false;
            if (event.getActionMasked() == MotionEvent.ACTION_DOWN) {
                if (on()) PlayerHold.begin(screen, event);
            } else if (PlayerHold.follow(screen, event)) {
                side = NONE;
                return true;
            }
            if (!swipes()) return false;
            switch (event.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    begin(screen, event);
                    return false;
                case MotionEvent.ACTION_MOVE:
                    if (side == NONE || claimed) return claimed;
                    float dy = Math.abs(event.getY() - startY);
                    float dx = Math.abs(event.getX() - startX);
                    if (dy > ViewConfiguration.get(screen.getContext()).getScaledTouchSlop() && dy > 2 * dx) {
                        claimed = true;
                        startY = event.getY();
                    }
                    return claimed;
                default:
                    side = NONE;
                    return false;
            }
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
            return false;
        }
    }

    /** Hook (SkipIf at the entry of the stream screen's touch): a drag ViolaTV took sets its level; true keeps it from Twitch. */
    public static boolean touch(Object container, MotionEvent event) {
        try {
            ViewGroup screen = (ViewGroup) container;
            if (!claimed) return PlayerHold.follow(screen, event);
            int action = event.getActionMasked();
            if (action == MotionEvent.ACTION_MOVE) {
                float share = (startY - event.getY()) / Math.max(1, screen.getHeight());
                set(screen, Math.max(0f, Math.min(1f, startLevel + share)));
            } else if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
                claimed = false;
                side = NONE;
                hideNote();
            }
            return true;
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
            claimed = false;
            return false;
        }
    }

    /**
     * A finger went down: a drag may start if it is on a side third of the player on screen, filling the landscape stream
     * screen (not the mini player in a corner of it, whose screen the viewer browses: Q6-W4, and not the chat column
     * beside it in landscape: Q20-1).
     */
    static void begin(ViewGroup screen, MotionEvent event) {
        side = NONE;
        claimed = false;
        View player = OnScreen.view();
        if (player == null || !inside(screen, player) || !fills(player)) return;
        int[] playerAt = new int[2], screenAt = new int[2];
        player.getLocationInWindow(playerAt);
        screen.getLocationInWindow(screenAt);
        float x = event.getX() - (playerAt[0] - screenAt[0]);
        int width = player.getWidth();
        if (x < 0 || x >= width) return;
        float third = width / 3f;
        if (x < third) side = BRIGHTNESS;
        else if (x > 2 * third) side = VOLUME;
        else return;
        startX = event.getX();
        startY = event.getY();
        startLevel = level(screen.getContext());
    }

    /** The level the drag starts from (0 to 1): the app's brightness (the system's while the app has none), or the volume. */
    static float level(Context context) {
        if (side == BRIGHTNESS) {
            Activity activity = Landscape.activityOf(context);
            float own = activity == null ? -1 : activity.getWindow().getAttributes().screenBrightness;
            if (own >= 0) return own;
            return android.provider.Settings.System.getInt(context.getContentResolver(), android.provider.Settings.System.SCREEN_BRIGHTNESS, 128) / 255f;
        }
        AudioManager audio = (AudioManager) context.getSystemService(Context.AUDIO_SERVICE);
        return audio.getStreamVolume(AudioManager.STREAM_MUSIC) / (float) Math.max(1, audio.getStreamMaxVolume(AudioManager.STREAM_MUSIC));
    }

    static void set(ViewGroup screen, float level) {
        Context context = screen.getContext();
        if (side == BRIGHTNESS) {
            Activity activity = Landscape.activityOf(context);
            if (activity == null) return;
            WindowManager.LayoutParams attributes = activity.getWindow().getAttributes();
            attributes.screenBrightness = Math.max(0.01f, level);
            activity.getWindow().setAttributes(attributes);
            brightened = new WeakReference<>(activity.getWindow());
            brightenedOn = new WeakReference<>(OnScreen.view());
            showNote(screen, Notice.text("Brightness ", "明るさ ") + Math.round(attributes.screenBrightness * 100) + "%");
        } else if (side == VOLUME) {
            AudioManager audio = (AudioManager) context.getSystemService(Context.AUDIO_SERVICE);
            int max = audio.getStreamMaxVolume(AudioManager.STREAM_MUSIC);
            int volume = Math.round(level * max);
            audio.setStreamVolume(AudioManager.STREAM_MUSIC, volume, 0);
            showNote(screen, Notice.text("Volume ", "音量 ") + volume + " / " + max);
        }
    }

    /**
     * Each tick of the player on screen, [shown] (null once it left the window), on the main thread: the one place a
     * swipe's brightness goes. It lasts while the player it was set on stays large on the landscape stream screen with the
     * swipe working; anything else gives the app the phone's brightness back, once: the player gone, hidden or shrunk to
     * the mini player, the screen off or the app out of sight (another app, or another screen over Twitch's), picture in
     * picture, portrait again, the switch or the swipe off or ViolaTV paused, another player on screen (straight to another
     * stream), or a failure that stopped the feature (QA 1.1.0, R1-19, Q6-V3 and Q6-W4). The controls, a dialog or the
     * notification shade over the stream keep it.
     */
    static void tick(View shown) {
        Window window = brightened.get();
        if (window == null) return;
        try {
            if (holds(shown, window)) return;
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
        }
        try {
            brightened = new WeakReference<>(null);
            brightenedOn = new WeakReference<>(null);
            WindowManager.LayoutParams attributes = window.getAttributes();
            attributes.screenBrightness = WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE;
            window.setAttributes(attributes);
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
        }
    }

    /** Whether the brightness set on [window] still belongs to the player [shown]: see tick. */
    static boolean holds(View shown, Window window) {
        if (shown == null || shown != brightenedOn.get() || !shown.isAttachedToWindow() || !swipes()) return false;
        Activity activity = Landscape.activityOf(shown.getContext());
        return activity != null && activity.getWindow() == window && fills(shown);
    }

    /**
     * Whether [player] fills the landscape stream screen the viewer looks at: shown, in a window that can be seen (not with
     * the screen off, the app out of sight or another screen over it), not in picture in picture, and most of the
     * window's width (Twitch's mini player is a corner of the screen).
     */
    static boolean fills(View player) {
        if (!player.isShown() || player.getWindowVisibility() != View.VISIBLE) return false;
        Activity activity = Landscape.activityOf(player.getContext());
        if (activity == null || activity.isInPictureInPictureMode()) return false;
        if (player.getResources().getConfiguration().orientation != Configuration.ORIENTATION_LANDSCAPE) return false;
        return 2 * player.getWidth() >= activity.getWindow().getDecorView().getWidth();
    }

    /** Whether [view] sits inside [group]. */
    static boolean inside(ViewGroup group, View view) {
        for (ViewParent parent = view.getParent(); parent != null; parent = parent.getParent()) {
            if (parent == group) return true;
        }
        return false;
    }

    /** The level as a note in the middle of the screen (on the window's root, which centres it). */
    static void showNote(ViewGroup screen, String text) {
        ViewGroup root = (ViewGroup) screen.getRootView();
        TextView shown = note.get();
        if (shown == null || shown.getParent() != root) {
            HIDE.run();
            float density = screen.getResources().getDisplayMetrics().density;
            shown = new TextView(screen.getContext());
            shown.setTextColor(Color.WHITE);
            shown.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
            int pad = Math.round(14 * density);
            shown.setPadding(pad, Math.round(8 * density), pad, Math.round(8 * density));
            GradientDrawable back = new GradientDrawable();
            back.setColor(0xB3000000);
            back.setCornerRadius(16 * density);
            shown.setBackground(Nocturne.on() ? PlayerStyle.overlay(density) : back);
            root.addView(shown, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.CENTER));
            note = new WeakReference<>(shown);
        }
        shown.setText(text);
        shown.removeCallbacks(HIDE);
    }

    /** Takes the note away. */
    private static final Runnable HIDE = () -> {
        TextView shown = note.get();
        if (shown != null && shown.getParent() instanceof ViewGroup) ((ViewGroup) shown.getParent()).removeView(shown);
        note = new WeakReference<>(null);
    };

    static void hideNote() {
        TextView shown = note.get();
        if (shown != null) shown.postDelayed(HIDE, NOTE_MILLIS);
    }

    static boolean on() {
        return Settings.enabled(FEATURE) && !Guard.failed(FEATURE);
    }

    static boolean swipes() {
        return on() && Settings.checked(Features.CHECK_PLAYBACK_GESTURES_SWIPE);
    }

    /** A bridge: the patch fills this with the media session's seek by an amount (milliseconds, where it came from). */
    static void seekBy(Object player, int millis, Object origin) {
    }
}
