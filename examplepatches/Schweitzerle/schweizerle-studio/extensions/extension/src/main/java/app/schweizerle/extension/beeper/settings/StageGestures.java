package app.schweizerle.extension.beeper.settings;

import android.animation.ValueAnimator;
import android.os.SystemClock;
import android.view.HapticFeedbackConstants;
import android.view.MotionEvent;
import android.view.VelocityTracker;
import android.view.animation.OvershootInterpolator;
import android.widget.OverScroller;

import app.schweizerle.extension.beeper.DayPill;
import app.schweizerle.extension.beeper.Landscape;

import static app.schweizerle.extension.beeper.settings.Options.*;

/** Fingers on the stage: scrolling the list, moving through a day, pulling a message, tap and hold. */
final class StageGestures {
    interface Owner {
        void tapped(float x, float y);

        void held(boolean holding);

        StageView view();
    }

    private enum Drag { NONE, WAITING, SCROLL, DAY, PULL, IDLE, HOLD }

    private static final long HOLD_MS = 380L;
    private static final float MINUTES_PER_DP = 5.2f;

    private final Owner owner;
    private final StageArt art;
    private final float dp;
    private final OverScroller scroller;
    private final Runnable hold = this::hold;
    private Drag drag = Drag.NONE;
    private VelocityTracker velocity;
    private float downX, downY, start;
    private ValueAnimator release;

    StageGestures(StageView view, StageArt art, float dp) {
        owner = view;
        this.art = art;
        this.dp = dp;
        scroller = new OverScroller(view.getContext());
    }

    /** Continues a fling. True while something still follows the finger or its momentum. */
    boolean isMoving() {
        if (scroller.computeScrollOffset()) {
            art.scroll = scroller.getCurrY() / dp;
            return true;
        }
        return release != null && release.isRunning();
    }

    void touch(MotionEvent event, Draft draft, Tool.Screen screen) {
        switch (event.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                downX = event.getX();
                downY = event.getY();
                drag = Drag.WAITING;
                scroller.forceFinished(true);
                velocity = VelocityTracker.obtain();
                velocity.addMovement(event);
                owner.view().postDelayed(hold, HOLD_MS);
                break;
            case MotionEvent.ACTION_MOVE:
                velocity.addMovement(event);
                if (drag == Drag.WAITING) begin(event, draft, screen);
                move(event, draft);
                break;
            case MotionEvent.ACTION_UP:
                finish(event, true);
                break;
            case MotionEvent.ACTION_CANCEL:
                finish(event, false);
                break;
            default:
                break;
        }
    }

    private void hold() {
        if (drag != Drag.WAITING) return;
        drag = Drag.HOLD;
        owner.held(true);
    }

    private void begin(MotionEvent event, Draft draft, Tool.Screen screen) {
        float dx = event.getX() - downX, dy = event.getY() - downY;
        if (Math.hypot(dx, dy) < owner.view().slop()) return;
        owner.view().removeCallbacks(hold);
        boolean sideways = Math.abs(dx) > Math.abs(dy);
        if (screen == Tool.Screen.INBOX && !sideways) {
            drag = Drag.SCROLL;
            start = art.scroll;
        } else if (screen != Tool.Screen.CHAT || !sideways) {
            drag = Drag.IDLE;
        } else if (!art.chat.detailed && downY / dp < StageArt.HEADER + 44 && !DayPill.ORIGINAL.equals(DAY_STYLE.get(draft))) {
            drag = Drag.DAY;
            start = art.chat.clock;
        } else {
            drag = REPLY.get(draft) && dx > 0 ? Drag.PULL : Drag.IDLE;
            if (release != null) release.cancel();
        }
    }

    private void move(MotionEvent event, Draft draft) {
        float dx = (event.getX() - downX) / dp, dy = (event.getY() - downY) / dp;
        if (drag == Drag.SCROLL) art.scroll = Math.max(0, Math.min(limit(), start - dy));
        else if (drag == Drag.DAY) scrub(start + dx * MINUTES_PER_DP, draft);
        else if (drag == Drag.PULL) pull(Math.max(0, dx / ChatArt.PULL_DP));
    }

    private float limit() {
        return art.maxScroll(owner.view().getHeight() / dp);
    }

    private void finish(MotionEvent event, boolean up) {
        owner.view().removeCallbacks(hold);
        if (velocity == null) return;
        if (drag == Drag.HOLD) owner.held(false);
        else if (drag == Drag.WAITING && up) owner.tapped(event.getX(), event.getY());
        else if (drag == Drag.PULL) letGo();
        else if (drag == Drag.SCROLL && up) {
            velocity.computeCurrentVelocity(1000);
            scroller.fling(0, Math.round(art.scroll * dp), 0, Math.round(-velocity.getYVelocity()),
                    0, 0, 0, Math.round(limit() * dp));
        }
        velocity.recycle();
        velocity = null;
        drag = Drag.NONE;
    }

    private void scrub(float minutes, Draft draft) {
        ChatArt chat = art.chat;
        int day = Math.floorDiv((int) Math.floor(chat.clock), ChatArt.DAY);
        chat.clock = Math.max(-(ChatArt.DAYS.length - 1) * ChatArt.DAY, Math.min(ChatArt.DAY - 1, minutes));
        if (Math.floorDiv((int) Math.floor(chat.clock), ChatArt.DAY) != day) {
            chat.sweptAt = SystemClock.uptimeMillis();
            if (DAY_TICK.get(draft)) owner.view().performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
        }
    }

    private void pull(float value) {
        ChatArt chat = art.chat;
        // Past the point of no return the message resists.
        chat.pull = value < 1 ? value : 1 + .22f * (1 - (float) Math.exp(1 - value));
        boolean now = value >= 1;
        if (now && !chat.armed) {
            chat.armedAt = SystemClock.uptimeMillis();
            owner.view().performHapticFeedback(HapticFeedbackConstants.CONTEXT_CLICK);
        }
        chat.armed = now;
    }

    private void letGo() {
        art.chat.armed = false;
        if (!Landscape.motion(true)) {
            art.chat.pull = 0;
            return;
        }
        release = ValueAnimator.ofFloat(art.chat.pull, 0);
        release.setDuration(340);
        release.setInterpolator(new OvershootInterpolator(1.1f));
        release.addUpdateListener(a -> {
            art.chat.pull = Math.max(0, (float) a.getAnimatedValue());
            owner.view().invalidate();
        });
        release.start();
    }
}
