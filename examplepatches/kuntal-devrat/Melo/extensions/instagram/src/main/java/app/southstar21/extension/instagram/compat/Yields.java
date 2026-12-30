package app.southstar21.extension.instagram.compat;

/** Minimal boundary stub: Melo owns compatibility, so southstar21 glass never stands down. */
public final class Yields {
    public enum Part {
        GLASS_BAR,
        COLORS,
        DARK,
        LIGHT,
        FONT,
        HEADER,
        STORY_RINGS,
        LARGE_STORIES,
        THICK_STORY_BAR,
        POST_SHAPES,
        GLOW_POSTS,
        GLOW_REELS,
        GLASS_CHATS,
        FROSTED_EDGES,
        BOTTOM_EDGES
    }

    private Yields() {
    }

    public static boolean yields(Part part) {
        return false;
    }

    public static boolean bottomEdgesYieldNow() {
        return false;
    }
}
