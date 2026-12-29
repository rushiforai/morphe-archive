package app.voidhack.extension.applemusic.glass;

/** Pixel geometry shared by the native controls and the glass behind them. */
final class CompactBarLayout {
    final int width;
    final int size;
    private final int gap;
    final int edge;
    final boolean search;
    int left;
    int miniWidth;
    int shift;
    int buttonY;
    float navigationFade;
    float buttonAlpha;
    float buttonScale;
    private float lastProgress = Float.NaN;

    CompactBarLayout(int width, int size, int gap, int edge, boolean search) {
        this.width = width;
        this.size = size;
        this.gap = gap;
        this.edge = edge;
        this.search = search;
    }

    boolean update(float progress, int travelY) {
        if (progress == lastProgress && travelY == shift + buttonY) return false;
        lastProgress = progress;
        float travel = progress * progress * (3f - 2f * progress) - 0.07f * (float) Math.sin(2d * Math.PI * progress);
        shift = Math.round(travel * travelY);
        buttonY = travelY - shift;
        // Make room for each circle before it fades in alongside the player.
        float squeeze = progress * (2f - progress);
        left = Math.round((edge + size + gap) * squeeze);
        miniWidth = width - left - Math.round((edge + (search ? size + gap : 0)) * squeeze);
        navigationFade = Math.max(0f, 1f - progress / 0.55f);
        buttonAlpha = Math.max(0f, (progress - 0.45f) / 0.55f);
        buttonScale = 0.7f + 0.3f * buttonAlpha;
        return true;
    }

    float leftCenter() { return edge + size * 0.5f - left - miniWidth * 0.5f; }
    float rightCenter() { return search ? width - edge - size * 0.5f - left - miniWidth * 0.5f : 0f; }

    float sheetShift(float slide) { return shift * (1f - slide); }

    float sideAlpha(float slide) {
        // The shortcuts stay in place until the growing sheet crosses the gap.
        float overlap = (left * slide - gap) / (size * 0.5f);
        return buttonAlpha * (1f - GlassPlayerMorph.smoothStep(overlap));
    }

    boolean drawsSideGlass(float slide) {
        return slide > 0f && sideAlpha(slide) > 0f;
    }

    boolean animating() { return lastProgress < 1f; }

    boolean needsNavigationRedraw(boolean liveGlass) {
        return liveGlass && navigationFade > 0f && navigationFade < 1f;
    }

    long geometry() {
        return (left & 0xffffL) | ((width - left - miniWidth & 0xffffL) << 16)
                | ((buttonY + 32768L & 0xffffL) << 32) | ((long) Math.round(buttonAlpha * 65535f) << 48);
    }
}
