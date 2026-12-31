package io.github.sabopura.violatv.playback;

import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;

import java.lang.ref.WeakReference;

import io.github.sabopura.violatv.appearance.HoldMenu;
import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;

/** Wait for a steady single finger on clear video. Never consume a tap or an ordinary swipe. */
final class PlayerHold implements Runnable {
    private static WeakReference<PlayerHold> pending = new WeakReference<>(null);
    private final ViewGroup screen;
    private final View player;
    private final Object presenter;
    private final float downX, downY, x, y;
    private final int slop;
    private HoldMenu menu;

    PlayerHold(ViewGroup screen, View player, MotionEvent event, float x, float y) {
        this.screen = screen;
        this.player = player;
        presenter = Tools.presenter();
        downX = event.getX();
        downY = event.getY();
        this.x = x;
        this.y = y;
        slop = ViewConfiguration.get(screen.getContext()).getScaledTouchSlop();
    }

    static void begin(ViewGroup screen, MotionEvent event) {
        PlayerHold last = pending.get();
        if (last != null) last.end(false);
        View player = OnScreen.view();
        if (!(player instanceof ViewGroup) || !Gestures.inside(screen, player) || !player.isShown()
                || TouchLock.locked() || player.getWidth() < screen.getWidth() / 2) return;
        int[] p = new int[2], s = new int[2];
        player.getLocationInWindow(p);
        screen.getLocationInWindow(s);
        float x = event.getX() + s[0] - p[0], y = event.getY() + s[1] - p[1];
        float d = player.getResources().getDisplayMetrics().density;
        if (Math.min(x, player.getWidth() - x) < 101 * d || y < 134 * d || y > player.getHeight() - 32 * d) return;
        PlayerHold hold = new PlayerHold(screen, player, event, x, y);
        pending = new WeakReference<>(hold);
        screen.postDelayed(hold, ViewConfiguration.getLongPressTimeout());
    }

    static boolean owns(View player) {
        PlayerHold hold = pending.get();
        return hold != null && hold.player == player && Gestures.on()
                && (hold.menu != null || HoldMenu.hasTools());
    }

    @Override public void run() {
        try {
            if (pending.get() != this || !Gestures.on() || !Tools.samePlayer(player, presenter) || !player.isShown()) return;
            menu = HoldMenu.open(player, presenter, x, y);
            if (menu != null) menu.setTag(this);
        } catch (Throwable error) {
            Guard.failed(Features.PLAYBACK_GESTURES, error);
        }
    }

    static boolean follow(ViewGroup screen, MotionEvent event) {
        PlayerHold hold = pending.get();
        if (hold == null || hold.screen != screen) return false;
        int action = event.getActionMasked();
        float dx = event.getX() - hold.downX, dy = event.getY() - hold.downY;
        boolean active = hold.menu != null;
        if (action == MotionEvent.ACTION_MOVE && Gestures.on()) {
            if (active) hold.menu.move(dx, dy);
            else if (Math.hypot(dx, dy) > hold.slop) hold.end(false);
        } else if (action != MotionEvent.ACTION_DOWN) {
            hold.end(action == MotionEvent.ACTION_UP && Gestures.on());
        }
        return active;
    }

    private void end(boolean commit) {
        pending.clear();
        screen.removeCallbacks(this);
        if (menu != null) menu.finish(commit);
    }
}
