package app.southstar21.extension.instagram.mascot;

import static app.southstar21.extension.instagram.mascot.MascotOverlay.THEN_WALK_ON;
import static app.southstar21.extension.instagram.mascot.MascotOverlay.TAG;
import static app.southstar21.extension.instagram.mascot.MascotOverlay.THEN_SETTLE;
import static app.southstar21.extension.instagram.mascot.MascotOverlay.THEN_HOME;

import android.util.Log;

/** The mascot on the screen's edges: short walks, dropping to the bar and climbing back. */
final class OverlayEdges {
    private final MascotOverlay overlay;

    OverlayEdges(MascotOverlay overlay) {
        this.overlay = overlay;
    }

    void scheduleBout(long delay) {
        overlay.handler.removeCallbacks(bout);
        if (overlay.home == Mascot.Home.EDGES) overlay.handler.postDelayed(bout, delay);
    }

    /** One stretch of walking along the wall, then a rest. */
    final Runnable bout = this::walkABit;

    private void walkABit() {
        try {
            if (overlay.destroyed || overlay.home != Mascot.Home.EDGES || overlay.edgeOnBar) return;
            if (!overlay.windowShown || !overlay.shown() || overlay.body.isAsleep()) return;
            if (overlay.dragging || overlay.grabbing || overlay.motion.mode != MascotMotion.REST || overlay.alpha < 0.5f) {
                scheduleBout(3000);
                return;
            }
            float lo = overlay.places.edgeTop(), hi = overlay.places.edgeBottom(), y = overlay.motion.y;
            if (overlay.edgeUp && y <= lo + 2 * overlay.density) overlay.edgeUp = false;
            else if (!overlay.edgeUp && y >= hi - 2 * overlay.density) overlay.edgeUp = true;
            float distance = (60 + overlay.random.nextFloat() * 160) * overlay.density;
            float target = MascotMotion.clamp(y + (overlay.edgeUp ? -distance : distance), lo, hi);
            if (Math.abs(target - y) < 4 * overlay.density) {
                overlay.edgeUp = !overlay.edgeUp;
                scheduleBout(1200);
                return;
            }
            // Turned onto the wall, its right is up on the right edge and down on the left.
            int direction = (overlay.edgeUp ? 1 : -1) * overlay.edgeSide;
            overlay.then = THEN_WALK_ON;
            overlay.headingHome = false;
            overlay.motion.walkTo(overlay.places.wallX(), target, Math.abs(target - y) / (28 * overlay.density));
            overlay.startWalking(direction, 0.22f);
            overlay.loop();
        } catch (Throwable t) {
            Log.e(TAG, "Mascot failed to walk", t);
        }
    }

    /** A touch landed near it on the wall: it lets go and drops onto the bar. */
    void dropToBar() {
        overlay.handler.removeCallbacks(bout);
        if (overlay.walking) overlay.stopWalking();
        overlay.edgeOnBar = true;
        overlay.edgeBarX = overlay.places.clampToBar(overlay.edgeSide > 0 ? overlay.width - overlay.size * 1.2f : overlay.size * 1.2f);
        overlay.rotationTarget = 0f;
        overlay.body.startle();
        overlay.view.wakeFrames();
        if (overlay.reducedMotion) {
            overlay.walkTo(overlay.places.homeX(), overlay.places.homeY(), THEN_SETTLE, true);
        } else {
            overlay.ownTouches.setThrowLimits();
            overlay.motion.x = MascotMotion.clamp(overlay.motion.x, overlay.motion.minX, overlay.motion.maxX);
            overlay.motion.throwWith(-overlay.edgeSide * 240 * overlay.density, -260 * overlay.density);
            overlay.then = THEN_HOME;
            overlay.headingHome = false;
            overlay.loop();
        }
        scheduleClimb(8000);
    }

    void scheduleClimb(long delay) {
        overlay.handler.removeCallbacks(climb);
        overlay.handler.postDelayed(climb, delay);
    }

    /** After a while on the bar, it goes back to the nearest wall. */
    final Runnable climb = this::climbBack;

    private void climbBack() {
        try {
            // Asleep or out of sight it stays put; waking up or coming back plans the climb again.
            if (overlay.destroyed || overlay.home != Mascot.Home.EDGES || !overlay.edgeOnBar || overlay.body.isAsleep() || !overlay.windowShown) return;
            if (overlay.dragging || overlay.grabbing || overlay.motion.mode != MascotMotion.REST) {
                scheduleClimb(4000);
                return;
            }
            overlay.edgeOnBar = false;
            overlay.edgeSide = overlay.motion.x < overlay.width / 2f ? -1 : 1;
            overlay.edgeY = overlay.places.edgeBottom();
            overlay.rotationTarget = overlay.places.wallRotation();
            if (!overlay.shown() || overlay.alpha < 0.05f) {
                overlay.places.placeHome();
                return;
            }
            overlay.hopTo(overlay.places.wallX(), overlay.edgeY, THEN_WALK_ON);
        } catch (Throwable t) {
            Log.e(TAG, "Mascot failed to climb", t);
        }
    }
}
