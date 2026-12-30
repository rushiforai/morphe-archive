package app.southstar21.extension.youtubemusic.player;

import android.graphics.Rect;
import android.os.SystemClock;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;

import app.southstar21.extension.youtubemusic.YouTubeMusicHooks;
import app.southstar21.extension.youtubemusic.settings.Settings;

/** Player tweaks: the player kept open when a mix is started from it. */
final class KeepOnMix {
    /** How long after a tap on a button under the song YouTube Music may not close the player. */
    private static final long MIX_GUARD_MS = 2000;
    private static boolean actionTapDown;
    private static long lastActionTap;
    private static final Rect hit = new Rect();

    private KeepOnMix() {
    }

    /**
     * Called by the patch with every touch on the main layout (the player and the pages under
     * it), before YouTube Music handles it: notes a tap on the buttons under the song, and
     * seeks for a drag along the mini player's progress line. Returns true for a touch this
     * keeps (YouTube Music doesn't see it then).
     */
    static boolean onPlayerTouch(MotionEvent event) {
        try {
            if (!PlayerTweaksPatch.isIncluded() || event == null) return false;
            AlbumFromTitle.onTouch(event);
            int action = event.getActionMasked();
            if (action == MotionEvent.ACTION_DOWN) {
                actionTapDown = inActionBar(event);
                // Any other touch ends the guard: a swipe down or the collapse button closes the
                // player as usual.
                if (!actionTapDown) lastActionTap = 0;
            } else if (action == MotionEvent.ACTION_UP && actionTapDown) {
                actionTapDown = false;
                if (inActionBar(event)) lastActionTap = SystemClock.uptimeMillis();
            } else if (action == MotionEvent.ACTION_CANCEL) {
                actionTapDown = false;
            }
            return SongVideoTap.onTouch(event) || MiniPlayerSeek.onMiniPlayerDrag(event);
        } catch (Throwable t) {
            Log.e(YouTubeMusicHooks.TAG, "Player tweaks touch", t);
            MiniPlayerSeek.drag = MiniPlayerSeek.DRAG_IDLE;
            return false;
        }
    }

    private static boolean inActionBar(MotionEvent event) {
        View bar = PlayerTweaksPatch.actionBar.get();
        if (bar == null || !bar.isShown() || bar.getWidth() == 0) return false;
        bar.getLocationOnScreen(PlayerTweaksPatch.location);
        hit.set(PlayerTweaksPatch.location[0], PlayerTweaksPatch.location[1], PlayerTweaksPatch.location[0] + bar.getWidth(), PlayerTweaksPatch.location[1] + bar.getHeight());
        return hit.contains((int) event.getRawX(), (int) event.getRawY());
    }

    /**
     * Called by the patch when YouTube Music moves the player to a new state (open, mini player,
     * closed...). Returns false to keep it where it is: YouTube Music minimizes the player right
     * after a mix is started from its button, which isn't what the button is for.
     */
    static boolean allowPlayerState(Object state) {
        try {
            if (!PlayerTweaksPatch.isIncluded() || !(state instanceof Enum)) return true;
            String name = ((Enum<?>) state).name();
            if ("MINIMIZED".equals(name) && Settings.keepPlayerOnMix() && lastActionTap != 0
                    && SystemClock.uptimeMillis() - lastActionTap <= MIX_GUARD_MS) {
                Log.i(YouTubeMusicHooks.TAG, "Kept the player open after a button under the song");
                return false;
            }
            PlayerTweaksPatch.playerState = name;
            return true;
        } catch (Throwable t) {
            Log.e(YouTubeMusicHooks.TAG, "Player state", t);
            return true;
        }
    }
}
