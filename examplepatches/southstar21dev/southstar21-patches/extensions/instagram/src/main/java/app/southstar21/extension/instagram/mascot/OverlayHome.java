package app.southstar21.extension.instagram.mascot;

import static app.southstar21.extension.instagram.mascot.MascotOverlay.BUBBLE_PEEK;
import static app.southstar21.extension.instagram.mascot.MascotOverlay.RIM_DP;
import static app.southstar21.extension.instagram.mascot.MascotOverlay.REELS_SCALE;
import static app.southstar21.extension.instagram.mascot.MascotOverlay.REELS_ABOVE_BAR_DP;
import static app.southstar21.extension.instagram.mascot.MascotOverlay.REELS_ICON_DP;
import static app.southstar21.extension.instagram.mascot.MascotOverlay.TAB_ICON_DP;
import static app.southstar21.extension.instagram.mascot.MascotOverlay.REELS_BUBBLE_BOTTOM;
import static app.southstar21.extension.instagram.mascot.MascotOverlay.THEN_NOTHING;


/** Where the mascot's home is: on the tab bar, on a screen edge, or as a bubble, and the floor and walls around it. */
final class OverlayHome {
    private final MascotOverlay overlay;

    OverlayHome(MascotOverlay overlay) {
        this.overlay = overlay;
    }

    float homeX() {
        switch (overlay.home) {
            case BUBBLE: {
                float r = overlay.bubbleRadius * overlay.scaleTarget;
                if (overlay.bubbleOut) return bubbleSide() < 0 ? 8 * overlay.density + r : overlay.width - 8 * overlay.density - r;
                // Tucked into the edge, only a slice showing: the window clips the rest.
                float peek = 2 * r * BUBBLE_PEEK;
                return bubbleSide() < 0 ? peek - r : overlay.width - peek + r;
            }
            case EDGES:
                if (overlay.edgeOnBar) return clampToBar(Float.isNaN(overlay.edgeBarX) ? overlay.motion.x : overlay.edgeBarX);
                return wallX();
            default:
                if (!Float.isNaN(overlay.awayX)) return clampToBar(overlay.awayX);
                // Stepped aside along the rim from a button above its tab.
                if (!Float.isNaN(overlay.dodgeX)) return clampToBar(overlay.dodgeX);
                if (!Float.isNaN(overlay.tabX)) return clampToBar(overlay.tabX);
                return overlay.hasBar ? overlay.bar.centerX() : overlay.width - overlay.size;
        }
    }

    float homeY() {
        switch (overlay.home) {
            case BUBBLE:
                return bubbleCenterY(overlay.dodgeY) + overlay.bodyHeight / 2f;
            case EDGES:
                if (overlay.edgeOnBar) return floorY();
                if (Float.isNaN(overlay.edgeY)) overlay.edgeY = edgeBottom();
                return MascotMotion.clamp(overlay.edgeY, edgeTop(), edgeBottom());
            default:
                return floorY();
        }
    }

    /** The bar's rim, or just above the navigation bar when there is no bar. */
    float floorY() {
        if (!overlay.hasBar) return overlay.height - overlay.bottomInset - 4 * overlay.density;
        float y = overlay.bar.top + RIM_DP * overlay.density;
        if (overlay.home == Mascot.Home.BAR && (overlay.screen == Mascot.Screen.REELS || overlay.rimSunk)) y += sinkDepth();
        return y;
    }

    /**
     * How far the mascot living on the bar sits down into the bar's top edge, in Reels (the
     * seek line runs just above the bar) or with buttons just above the bar wherever it could
     * stand: its head stays within {@link #REELS_ABOVE_BAR_DP} of the bar, never deeper than
     * about half of itself, and its feet stay clear of the tab icons (centred in the bar,
     * however far the bar has shrunk).
     */
    private float sinkDepth() {
        boolean reels = overlay.screen == Mascot.Screen.REELS;
        float tall = overlay.bodyHeight * (reels ? REELS_SCALE : 1f);
        float sink = tall - REELS_ABOVE_BAR_DP * overlay.density;
        float icon = (reels ? REELS_ICON_DP : TAB_ICON_DP) * overlay.density;
        float aboveIcons = (overlay.bar.height() - icon) / 2f - (RIM_DP + 2f) * overlay.density;
        return MascotMotion.clamp(sink, 0f, Math.max(0f, Math.min(tall * 0.45f, aboveIcons)));
    }

    /** The bubble's side here: in Reels always the left, away from the reel's buttons on the right. */
    int bubbleSide() {
        if (overlay.screen == Mascot.Screen.REELS) return -1;
        return overlay.bubbleSideNow < 0 ? -1 : 1;
    }

    /** The bubble's center y with its spot moved by {@code offset} px, kept on screen and above the bar. */
    float bubbleCenterY(float offset) {
        float r = overlay.bubbleRadius, pad = 8 * overlay.density;
        float top = overlay.topInset + r + pad;
        float bottom = (overlay.hasBar ? overlay.bar.top : overlay.height - overlay.bottomInset) - r - pad;
        if (overlay.screen == Mascot.Screen.REELS) bottom = Math.min(bottom, overlay.height * REELS_BUBBLE_BOTTOM - r);
        return MascotMotion.clamp(overlay.bubbleYNow * overlay.height + offset, top, Math.max(top, bottom));
    }

    /** Keeps x on the flat part of the bar's rim, clear of its rounded ends. */
    float clampToBar(float x) {
        if (!overlay.hasBar) return MascotMotion.clamp(x, overlay.size, Math.max(overlay.size, overlay.width - overlay.size));
        float inset = Math.max(overlay.bar.height() / 2f, overlay.size * 0.6f);
        float lo = overlay.bar.left + inset, hi = overlay.bar.right - inset;
        return hi < lo ? overlay.bar.centerX() : MascotMotion.clamp(x, lo, hi);
    }

    float wallX() {
        return overlay.edgeSide > 0 ? overlay.width - overlay.density : overlay.density;
    }

    /** Feet against the wall: turned a quarter so it stands on the screen edge. */
    float wallRotation() {
        return overlay.edgeSide > 0 ? -90f : 90f;
    }

    float edgeTop() {
        return overlay.topInset + 72 * overlay.density + overlay.size * 0.6f;
    }

    float edgeBottom() {
        float bottom = (overlay.hasBar ? overlay.bar.top : overlay.height - overlay.bottomInset) - overlay.size * 1.2f - 16 * overlay.density;
        return Math.max(edgeTop(), bottom);
    }

    void placeHome() {
        if (!overlay.placed || overlay.width == 0) return;
        if (overlay.motion.mode != MascotMotion.REST) overlay.motion.stop();
        if (overlay.walking) overlay.stopWalking();
        overlay.then = THEN_NOTHING;
        overlay.headingHome = false;
        if (overlay.home == Mascot.Home.EDGES && !overlay.edgeOnBar) overlay.rotationTarget = wallRotation();
        else if (overlay.home != Mascot.Home.EDGES) overlay.rotationTarget = 0f;
        if (overlay.rotation != overlay.rotationTarget) {
            overlay.rotation = overlay.rotationTarget;
            overlay.view.setRotation(overlay.rotation);
        }
        overlay.motion.jumpTo(homeX(), homeY());
        overlay.apply();
    }
}
