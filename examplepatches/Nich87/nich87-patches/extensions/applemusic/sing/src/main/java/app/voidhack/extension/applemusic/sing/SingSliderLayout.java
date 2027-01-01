package app.voidhack.extension.applemusic.sing;

/** Pixel geometry for a slider whose visible bottom and end stay fixed as it grows. */
final class SingSliderLayout {
    interface TrackBounds {
        void set(float left, float top, float right, float bottom);
    }

    final int restingSize;
    final int startInset;
    final int topInset;
    final int endInset;
    final int bottomInset;
    final int adjustedMarginEnd;
    final int adjustedMarginBottom;
    final int activeTrackHeight;
    final int expandedTrackWidth;
    final int expandedTrackHeight;
    final int restingViewWidth;
    final int restingViewHeight;
    final int slotWidth;
    final int slotHeight;

    static SingSliderLayout fromSlot(int slotWidth, int slotHeight, int padStart, int padTop,
            int padEnd, int padBottom, int marginEnd, int marginBottom, float density, boolean tablet) {
        int width = slotWidth > 0 ? slotWidth - padStart - padEnd : 0;
        int height = slotHeight > 0 ? slotHeight - padTop - padBottom : 0;
        int size = width > 0 && height > 0 ? Math.min(width, height) : Math.round(36 * density);
        int extra = Math.max(0, Math.round(48 * density) - size);
        if (padStart == 0 && padTop == 0 && padEnd == 0 && padBottom == 0) {
            // The standard layout specifies the visual margins. Borrow space for the touch target.
            padEnd = Math.min(extra / 2, Math.max(0, marginEnd));
            padBottom = Math.min(extra / 2, Math.max(0, marginBottom));
            marginEnd -= padEnd;
            marginBottom -= padBottom;
        }
        // Padded slots already mirror the translation button. Grow only towards the top and start.
        return new SingSliderLayout(size, Math.max(padStart, extra - padEnd),
                Math.max(padTop, extra - padBottom), padEnd, padBottom,
                marginEnd, marginBottom, density, tablet);
    }

    private SingSliderLayout(int size, int start, int top, int end, int bottom,
            int marginEnd, int marginBottom, float density, boolean tablet) {
        restingSize = size;
        startInset = start;
        topInset = top;
        endInset = end;
        bottomInset = bottom;
        adjustedMarginEnd = marginEnd;
        adjustedMarginBottom = marginBottom;
        boolean large = tablet && size > Math.round(36 * density);
        activeTrackHeight = Math.round(size * (66f / 36f));
        expandedTrackWidth = Math.max(size, Math.round((large ? 88 : 72) * density));
        expandedTrackHeight = Math.max(activeTrackHeight, Math.round((large ? 184 : 156) * density));
        restingViewWidth = size + start + end;
        restingViewHeight = size + top + bottom;
        slotWidth = Math.max(restingViewWidth, expandedTrackWidth + end);
        slotHeight = Math.max(activeTrackHeight + top + bottom, expandedTrackHeight + bottom);
    }

    private float trackWidth(float shape) {
        return restingSize + (expandedTrackWidth - restingSize) * Math.max(0f, shape - 1f);
    }

    private float trackHeight(float shape) {
        return shape <= 1f ? restingSize + (activeTrackHeight - restingSize) * shape
                : activeTrackHeight + (expandedTrackHeight - activeTrackHeight) * (shape - 1f);
    }

    int viewWidth(float shape) {
        float expansion = Math.max(0f, shape - 1f);
        return (int) Math.ceil(trackWidth(shape) + startInset * (1f - expansion) + endInset);
    }

    int viewHeight(float shape) {
        float expansion = Math.max(0f, shape - 1f);
        return (int) Math.ceil(trackHeight(shape) + topInset * (1f - expansion) + bottomInset);
    }

    void trackBounds(float shape, int viewWidth, int viewHeight, boolean rtl, TrackBounds out) {
        float width = trackWidth(shape);
        float bottom = viewHeight - bottomInset;
        float end = rtl ? endInset : viewWidth - endInset;
        out.set(rtl ? end : end - width, bottom - trackHeight(shape), rtl ? end + width : end, bottom);
    }
}
