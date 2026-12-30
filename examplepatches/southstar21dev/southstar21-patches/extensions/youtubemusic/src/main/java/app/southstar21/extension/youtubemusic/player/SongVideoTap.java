package app.southstar21.extension.youtubemusic.player;

import android.view.HapticFeedbackConstants;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;

import app.southstar21.extension.youtubemusic.settings.Settings;

/**
 * Player tweaks: a double tap on the middle of the album art (or of the video) switches between the
 * song and its video, by pressing YouTube Music's own switch above it. Where that switch isn't there,
 * or can't be used, nothing happens, and the song isn't liked either.
 */
final class SongVideoTap {
    private static DoubleTap taps;
    /** The second tap's touches are this one's, until the finger is up. */
    private static boolean keeping;

    private SongVideoTap() {
    }

    /**
     * Called with each touch on the main layout, before YouTube Music sees it. True for the ones this
     * keeps: every second tap on the middle, with or without a video to switch to, as YouTube Music
     * would like the song on it.
     */
    static boolean onTouch(MotionEvent event) {
        int action = event.getActionMasked();
        if (keeping) {
            if (action == MotionEvent.ACTION_UP) switchOver();
            if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) keeping = false;
            return true;
        }
        if (!Settings.coverDoubleTap()) {
            taps = null;
            return false;
        }
        if (action == MotionEvent.ACTION_DOWN) {
            View player = player();
            if (taps == null) {
                if (player == null) return false;
                taps = new DoubleTap(ViewConfiguration.getDoubleTapTimeout(),
                        ViewConfiguration.get(player.getContext()).getScaledDoubleTapSlop());
            }
            keeping = taps.down(event.getEventTime(), event.getRawX(), event.getRawY(), onMiddle(player, event));
            if (keeping && player != null) forgetFirst(player, event);
            return keeping;
        }
        if (taps == null) return false;
        if (action == MotionEvent.ACTION_UP) taps.up(event.getEventTime());
        else if (action == MotionEvent.ACTION_CANCEL) taps.cancel();
        return false;
    }

    /**
     * YouTube Music only saw the first tap, and waits to see whether it stays the only one: that one
     * turns the full-screen art square and back. A touch too far away for a double tap, taken back at
     * once, ends the wait.
     */
    private static void forgetFirst(View player, MotionEvent event) {
        View page = AlbumArt.find(player.getRootView(), PlayerTweaksPatch.playerPageId);
        if (page == null || page.getWidth() == 0) return;
        page.getLocationOnScreen(PlayerTweaksPatch.location);
        float x = event.getRawX() - PlayerTweaksPatch.location[0], y = event.getRawY() - PlayerTweaksPatch.location[1];
        float away = ViewConfiguration.get(page.getContext()).getScaledDoubleTapSlop() * 1.1f;
        x += x > page.getWidth() / 2f ? -away : away;
        if (x < 0f || x > page.getWidth()) return;
        for (int action : new int[]{MotionEvent.ACTION_DOWN, MotionEvent.ACTION_CANCEL}) {
            MotionEvent touch = MotionEvent.obtain(event.getEventTime(), event.getEventTime(), action, x, y, 0);
            try {
                touch.setSource(event.getSource());
                page.dispatchTouchEvent(touch);
            } finally {
                touch.recycle();
            }
        }
    }

    /** What the art or the video is in, at its full size also when the art is smaller or hidden; null with the player closed. */
    private static View player() {
        if (!PlayerTweaksPatch.playerOpen()) return null;
        View cover = AlbumArt.cover();
        View player = cover == null ? null : AlbumArt.find(cover.getRootView(), PlayerTweaksPatch.watchPlayerId);
        return player == null ? cover : player;
    }

    /** On its middle third: a double tap at the sides seeks, as YouTube Music has it. */
    private static boolean onMiddle(View player, MotionEvent event) {
        if (player == null || player.getWidth() == 0) return false;
        player.getLocationOnScreen(PlayerTweaksPatch.location);
        float top = PlayerTweaksPatch.location[1];
        return event.getRawY() >= top && event.getRawY() <= top + player.getHeight()
                && DoubleTap.middle(event.getRawX(), PlayerTweaksPatch.location[0], player.getWidth());
    }

    /** YouTube Music's switch between the song and its video, or null if this song doesn't have it now. */
    private static View toggle() {
        View cover = AlbumArt.cover();
        return cover == null || PlayerTweaksPatch.toggleId == 0 ? null : shownToggle(cover.getRootView());
    }

    /** YouTube Music 9.51.51 has two, one of them never shown. */
    private static View shownToggle(View view) {
        if (view.getVisibility() != View.VISIBLE) return null;
        if (view.getId() == PlayerTweaksPatch.toggleId) return view.isShown() && view.isEnabled() ? view : null;
        if (!(view instanceof ViewGroup)) return null;
        ViewGroup group = (ViewGroup) view;
        for (int i = 0; i < group.getChildCount(); i++) {
            View toggle = shownToggle(group.getChildAt(i));
            if (toggle != null) return toggle;
        }
        return null;
    }

    private static void switchOver() {
        View toggle = toggle();
        if (toggle == null) return;
        toggle.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
        toggle.performClick();
    }
}
