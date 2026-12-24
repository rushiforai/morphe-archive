package app.tweakbox.extension.reddit;

/**
 * Pure sizes and text cuts of the filter buttons in a tab's header. It holds numbers only, so the strip's fit can be
 * tested without Reddit. {@link FilterPills} measures the text and draws.
 */
final class FilterLayout {
    private FilterLayout() {}

    static final float ICON = 16, EDGE = 16, GAP = 8, BORDER = 2;
    /** Reddit's bundled Compose font is slightly wider than Android sans-serif-medium; pad estimates safely. */
    static final float TEXT_SCALE = 1.08f;
    static final float MIN_PADDING = 6, MAX_PADDING = 28;
    /** Minimum height of every tab's strip, above its separator line. */
    static final float STRIP = 52;
    /** Longest community name a button shows whole, so one name does not push Filters out of sight. */
    static final int NAME_LENGTH = 14;
    /** Letters of a shortened name, with its r/. */
    static final int SHORTEST_NAME = 6;

    /** The side padding with which buttons of these label widths fill {@code width}, within our limits. */
    static float padding(float width, float... labels) {
        float used = 2 * EDGE + (labels.length - 1) * GAP;
        for (float label : labels) used += ICON + GAP + BORDER + label;
        return Math.max(MIN_PADDING, Math.min(MAX_PADDING, (width - used) / (2 * labels.length)));
    }

    /** The room label {@code index} may use so that every button fits {@code width} at its narrowest. */
    static float labelRoom(float width, int index, float... labels) {
        float room = width - 2 * EDGE - (labels.length - 1) * GAP - labels.length * (ICON + GAP + BORDER + 2 * MIN_PADDING);
        for (int i = 0; i < labels.length; i++) if (i != index) room -= labels[i];
        return room;
    }

    /** A chosen name one letter shorter, or null when it is as short as it stays readable. */
    static String shorter(String name) {
        int letters = name.endsWith("\u2026") ? name.length() - 1 : name.length();
        return letters <= SHORTEST_NAME ? null : name.substring(0, letters - 1) + "\u2026";
    }

    /** A name cut to {@link #NAME_LENGTH} letters, ending in an ellipsis when it was longer. */
    static String shortened(String name) {
        return name.length() <= NAME_LENGTH ? name : name.substring(0, NAME_LENGTH - 1) + "\u2026";
    }

    /** Strip height for a font scale: grows with it so larger text is not clipped. */
    static float barHeightForScale(float fontScale) {
        return fontScale <= 1f ? STRIP : Math.round(STRIP + (fontScale - 1f) * 24f);
    }
}
