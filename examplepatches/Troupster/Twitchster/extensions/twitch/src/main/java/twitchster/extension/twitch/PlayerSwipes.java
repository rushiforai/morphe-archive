package twitchster.extension.twitch;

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
import android.view.Window;
import android.view.WindowManager;
import android.widget.FrameLayout;
import android.widget.TextView;

import java.lang.ref.WeakReference;

/**
 * Volume and brightness swipes on the landscape player, after ViolaTV's (GPLv3): a vertical drag
 * on the left third of the player sets the screen's brightness for this app, on the right third
 * the media volume, with a note of the level in the middle of the screen. A drag counts only when
 * it starts on a side third and goes up or down clearly more than sideways, so the player's own
 * drags keep working. The brightness lasts while the player fills the landscape screen.
 *
 * It works from the window's touch callback (see TopSwipeGuard): once a drag is taken, the app is
 * sent a cancel and the rest of the drag is kept from it.
 */
final class PlayerSwipes {
    private static final int NONE = 0, BRIGHTNESS = 1, VOLUME = 2;
    private static final long NOTE_MILLIS = 900;

    private final Activity activity;
    private int side = NONE;
    private boolean claimed;
    private float startX, startY, startLevel;
    private WeakReference<TextView> note = new WeakReference<>(null);
    private boolean brightened;
    /** The brightness last chosen with a swipe; it comes back each time the player fills the screen again. */
    private static float chosen = -1;

    PlayerSwipes(Activity activity) {
        this.activity = activity;
    }

    static boolean on() {
        return Tweaks.playerSwipes && Settings.on(Settings.PLAYER_SWIPES);
    }

    /**
     * A touch on its way to the app. Returns true when the swipe takes it; [cancel] is then sent
     * to the app once, when the drag is first taken.
     */
    boolean handle(MotionEvent event, Runnable cancel) {
        if (!on()) return false;
        int action = event.getActionMasked();
        if (action == MotionEvent.ACTION_DOWN) {
            begin(event);
            return false;
        }
        if (side == NONE) return false;
        if (action == MotionEvent.ACTION_POINTER_DOWN) {
            side = NONE;
            boolean was = claimed;
            claimed = false;
            return was;
        }
        if (!claimed) {
            if (action != MotionEvent.ACTION_MOVE) {
                side = NONE;
                return false;
            }
            float dy = Math.abs(event.getY() - startY);
            float dx = Math.abs(event.getX() - startX);
            if (dy > ViewConfiguration.get(activity).getScaledTouchSlop() && dy > 2 * dx) {
                claimed = true;
                startY = event.getY();
                cancel.run();
            }
            return claimed;
        }
        if (action == MotionEvent.ACTION_MOVE) {
            View decor = activity.getWindow().getDecorView();
            float share = (startY - event.getY()) / Math.max(1, decor.getHeight());
            set(Math.max(0f, Math.min(1f, startLevel + share)));
        } else if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
            claimed = false;
            side = NONE;
            hideNote();
        }
        return true;
    }

    /** A finger went down: a drag may start on a side third of a player that fills the landscape screen. */
    private void begin(MotionEvent event) {
        side = NONE;
        claimed = false;
        View player = player();
        if (player == null) return;
        int[] at = new int[2];
        player.getLocationInWindow(at);
        float x = event.getX() - at[0];
        float y = event.getY() - at[1];
        int width = player.getWidth();
        if (x < 0 || x >= width || y < 0 || y >= player.getHeight()) return;
        float third = width / 3f;
        if (x < third) side = BRIGHTNESS;
        else if (x > 2 * third) side = VOLUME;
        else return;
        startX = event.getX();
        startY = event.getY();
        startLevel = level();
    }

    /** The player, when it fills most of the width of the landscape screen (not the mini player). */
    private View player() {
        if (activity.getResources().getConfiguration().orientation != Configuration.ORIENTATION_LANDSCAPE) return null;
        if (activity.isInPictureInPictureMode()) return null;
        Window window = activity.getWindow();
        if (window == null) return null;
        View decor = window.getDecorView();
        View player = Tweaks.player(activity, decor);
        if (player == null || !player.isShown() || player.getWindowVisibility() != View.VISIBLE) return null;
        return 2 * player.getWidth() >= decor.getWidth() ? player : null;
    }

    private float level() {
        if (side == BRIGHTNESS) {
            float own = activity.getWindow().getAttributes().screenBrightness;
            if (own >= 0) return own;
            return android.provider.Settings.System.getInt(activity.getContentResolver(),
                    android.provider.Settings.System.SCREEN_BRIGHTNESS, 128) / 255f;
        }
        AudioManager audio = (AudioManager) activity.getSystemService(Context.AUDIO_SERVICE);
        return audio.getStreamVolume(AudioManager.STREAM_MUSIC)
                / (float) Math.max(1, audio.getStreamMaxVolume(AudioManager.STREAM_MUSIC));
    }

    private void set(float level) {
        if (side == BRIGHTNESS) {
            WindowManager.LayoutParams attributes = activity.getWindow().getAttributes();
            attributes.screenBrightness = Math.max(0.01f, level);
            activity.getWindow().setAttributes(attributes);
            brightened = true;
            chosen = attributes.screenBrightness;
            showNote("Brightness " + Math.round(attributes.screenBrightness * 100) + "%");
        } else if (side == VOLUME) {
            AudioManager audio = (AudioManager) activity.getSystemService(Context.AUDIO_SERVICE);
            int max = audio.getStreamMaxVolume(AudioManager.STREAM_MUSIC);
            int volume = Math.round(level * max);
            audio.setStreamVolume(AudioManager.STREAM_MUSIC, volume, 0);
            showNote("Volume " + volume + " / " + max);
        }
    }

    /** After each layout: the phone's brightness comes back once the player no longer fills the screen. */
    void tick() {
        boolean filling = on() && player() != null;
        if (filling && !brightened && chosen >= 0) {
            WindowManager.LayoutParams attributes = activity.getWindow().getAttributes();
            attributes.screenBrightness = chosen;
            activity.getWindow().setAttributes(attributes);
            brightened = true;
            return;
        }
        if (!brightened) return;
        if (filling) return;
        brightened = false;
        WindowManager.LayoutParams attributes = activity.getWindow().getAttributes();
        attributes.screenBrightness = WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE;
        activity.getWindow().setAttributes(attributes);
    }

    private void showNote(String text) {
        ViewGroup root = (ViewGroup) activity.getWindow().getDecorView();
        TextView shown = note.get();
        if (shown == null || shown.getParent() != root) {
            removeNote();
            float density = activity.getResources().getDisplayMetrics().density;
            shown = new TextView(activity);
            shown.setTextColor(Color.WHITE);
            shown.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
            int pad = Math.round(14 * density);
            shown.setPadding(pad, Math.round(8 * density), pad, Math.round(8 * density));
            GradientDrawable back = new GradientDrawable();
            back.setColor(0xB3000000);
            back.setCornerRadius(16 * density);
            shown.setBackground(back);
            root.addView(shown, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.CENTER));
            note = new WeakReference<>(shown);
        }
        shown.setText(text);
        shown.removeCallbacks(hide);
    }

    private final Runnable hide = this::removeNote;

    private void removeNote() {
        TextView shown = note.get();
        if (shown != null && shown.getParent() instanceof ViewGroup) ((ViewGroup) shown.getParent()).removeView(shown);
        note = new WeakReference<>(null);
    }

    private void hideNote() {
        TextView shown = note.get();
        if (shown != null) shown.postDelayed(hide, NOTE_MILLIS);
    }
}
