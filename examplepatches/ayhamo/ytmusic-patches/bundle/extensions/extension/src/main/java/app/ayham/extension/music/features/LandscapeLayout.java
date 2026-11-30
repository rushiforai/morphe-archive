package app.ayham.extension.music.features;

/**
 * BitChord's landscape player, turned into pixel rectangles for YT's views.
 *
 * Pure arithmetic, no Android calls, so it runs in plain JUnit. Every rule
 * names the BitChord line it copies. Paths are short for
 * sharedUi/src/jvmSharedMain/kotlin/com/music/bitchord/ui/player/.
 */
final class LandscapeLayout {

    // NowPlayingScreen.kt:482 LANDSCAPE_PLAYER_MIN_WIDTH
    static final float MIN_WIDTH_DP = 560f;
    // LandscapePlayer.kt:83 LANDSCAPE_PLAYER_MAX_WIDTH
    static final float ROW_MAX_WIDTH_DP = 1100f;
    // LandscapePlayer.kt:91 LANDSCAPE_COMPACT_HEIGHT
    static final float COMPACT_HEIGHT_DP = 440f;
    // LandscapePlayer.kt:97 LANDSCAPE_GUTTER_COMPACT
    static final float GUTTER_COMPACT_DP = 20f;
    // NowPlayingScreen.kt:450 PLAYER_GUTTER
    static final float GUTTER_DP = 30f;
    // NowPlayingScreen.kt:457 PLAYER_MAX_WIDTH
    static final float PANE_MAX_WIDTH_DP = 560f;
    // LandscapePlayer.kt:112 LANDSCAPE_ART_CORNER
    static final float ART_CORNER_DP = 10f;
    // LandscapePlayer.kt:118 LANDSCAPE_HANDLE_STRIP
    static final float HANDLE_STRIP_DP = 24f;
    // Ours: the volume row is no shorter than its 20 dp speaker icons; below that it is dropped
    static final float MIN_VOLUME_DP = 20f;

    private LandscapeLayout() {
    }

    /** NowPlayingScreen.kt:690: wider than tall, and at least 560 dp wide. */
    static boolean available(int windowWidthPx, int windowHeightPx, float density) {
        if (density <= 0f) return false;
        return windowWidthPx > windowHeightPx && windowWidthPx / density >= MIN_WIDTH_DP;
    }

    /** Where everything goes, in window pixels. */
    static final class Spec {
        public boolean compact;
        public int gutter;
        /** The left column's outer edges (the gutter is inside them). */
        public int leftL, leftR;
        /** The right column's outer edges (the gutter is inside them). */
        public int rightL, rightR;
        /** The main pane after its max width, centred in the right column's content. */
        public int mainL, mainR;
        /** The sleeve: a square, the whole row's height at most (no actions row under it). */
        public int artL, artT, artSize, artCorner;
        /** Top of each element of the main pane. A hidden element gets the Y it would start at. */
        public int creditsY, lyricY, scrubberY, transportY, volumeY;
        /**
         * The lyric line's and volume row's heights as laid: the ones asked for, or, when the stack
         * would run past the row's bottom, the volume row shrunk (or 0: dropped) and then the lyric
         * line dropped.
         */
        public int lyricH, volumeH;
        /** Bottom of the main pane's stack. */
        public int paneBottom;
    }

    static Spec of(int windowW, int windowH, float density,
                   int insetL, int insetT, int insetR, int insetB,
                   int creditsH, int lyricH, int scrubberH, int transportH, int volumeH) {
        return of(windowW, windowH, density, insetL, insetT, insetR, insetB,
                creditsH, lyricH, scrubberH, transportH, volumeH, 0);
    }

    /**
     * [stackLimit]: the window y the main pane's stack must end above (the Up next sheet's handle
     * bar), which may lie below the row's bottom (its 8 / 20 dp margin and the handle's padding
     * are room the stack can use); 0: the row's bottom.
     */
    static Spec of(int windowW, int windowH, float density,
                   int insetL, int insetT, int insetR, int insetB,
                   int creditsH, int lyricH, int scrubberH, int transportH, int volumeH, int stackLimit) {
        Spec s = new Spec();

        // LandscapePlayer.kt:163 content inside the safe-drawing insets.
        int areaL = insetL;
        int areaT = insetT;
        int areaW = Math.max(0, windowW - insetL - insetR);
        int areaH = Math.max(0, windowH - insetT - insetB);

        // LandscapePlayer.kt:166-167 compact below 440 dp, and its gutter.
        s.compact = areaH < px(COMPACT_HEIGHT_DP, density);
        s.gutter = px(s.compact ? GUTTER_COMPACT_DP : GUTTER_DP, density);
        s.artCorner = px(ART_CORNER_DP, density);

        // LandscapePlayer.kt:164 and 172: the row held to 1100 dp, centred (TopCenter).
        int rowW = Math.min(areaW, px(ROW_MAX_WIDTH_DP, density));
        int rowL = areaL + center(areaW - rowW);
        int rowR = rowL + rowW;
        // LandscapePlayer.kt:174-177 top = handle strip, bottom = 8 / 20 dp.
        int rowT = areaT + px(HANDLE_STRIP_DP, density);
        int rowB = areaT + areaH - px(s.compact ? 8f : 20f, density);
        int rowH = Math.max(0, rowB - rowT);

        // LandscapePlayer.kt:180 and 215: two columns, weight 1 each.
        int half = Math.round(rowW / 2f);
        s.leftL = rowL;
        s.leftR = rowL + half;
        s.rightL = s.leftR;
        s.rightR = rowR;

        // LandscapePlayer.kt:183 the left column's padding(horizontal = gutter).
        int leftCL = s.leftL + s.gutter;
        int leftCW = Math.max(0, s.leftR - s.gutter - leftCL);
        // LandscapePlayer.kt:191-197 a square of min(width, height), centred in its box. BitChord's
        // actions row under it (LandscapePlayer.kt:199-200) is left out: YT's chips go in its top
        // bar, so the box is the whole row.
        s.artSize = Math.min(leftCW, rowH);
        s.artL = leftCL + center(leftCW - s.artSize);
        s.artT = rowT + center(rowH - s.artSize);

        // LandscapePlayer.kt:223 the main pane's padding(horizontal = gutter).
        int rightCL = s.rightL + s.gutter;
        int rightCW = Math.max(0, s.rightR - s.gutter - rightCL);
        // LandscapePlayer.kt:425-426 widthIn(max = PLAYER_MAX_WIDTH).fillMaxWidth(),
        // centred by the Box's contentAlignment = Center (LandscapePlayer.kt:224).
        int mainW = Math.min(rightCW, px(PANE_MAX_WIDTH_DP, density));
        s.mainL = rightCL + center(rightCW - mainW);
        s.mainR = s.mainL + mainW;

        // LandscapePlayer.kt:437-446 the stack and its gaps. The caption
        // (LandscapePlayer.kt:428-436) is left out. A gap is only laid when its
        // element is shown and something is already above it.
        int gapCredits = px(s.compact ? 2f : 10f, density);   // LandscapePlayer.kt:438
        int gapTransport = px(s.compact ? 0f : 8f, density);  // LandscapePlayer.kt:441
        int gapVolume = px(s.compact ? 0f : 12f, density);    // LandscapePlayer.kt:444

        int[] heights = {Math.max(0, creditsH), Math.max(0, lyricH), Math.max(0, scrubberH),
                Math.max(0, transportH), Math.max(0, volumeH)};
        int[] offsets = new int[heights.length];
        int total = stack(heights, offsets, gapCredits, gapTransport, gapVolume);
        // Ours: a stack taller than the room down to [stackLimit] (a short phone on its side: YT's
        // views are taller than BitChord's) would run into the Up next sheet's handle. Our own
        // pieces give way, YT's can't: the volume row shrinks (down to its icons) or goes, then the
        // lyric line goes. A stack that only runs past the row's bottom keeps everything.
        int room = stackLimit > 0 ? Math.max(rowH, stackLimit - rowT) : rowH;
        if (total > room && heights[4] > 0) {
            int shrunk = heights[4] - (total - room);
            heights[4] = shrunk >= px(MIN_VOLUME_DP, density) ? shrunk : 0;
            total = stack(heights, offsets, gapCredits, gapTransport, gapVolume);
        }
        if (total > room && heights[1] > 0) {
            heights[1] = 0;
            total = stack(heights, offsets, gapCredits, gapTransport, gapVolume);
        }
        s.lyricH = heights[1];
        s.volumeH = heights[4];
        // LandscapePlayer.kt:224 centred vertically in the column (Alignment.Center). Taller than the
        // row: it starts at the row's top (rather than going up under the page's top bar) and runs on
        // toward [stackLimit].
        int top = rowT + Math.max(0, center(rowH - total));
        s.creditsY = top + offsets[0];
        s.lyricY = top + offsets[1];
        s.scrubberY = top + offsets[2];
        s.transportY = top + offsets[3];
        s.volumeY = top + offsets[4];
        s.paneBottom = top + total;
        return s;
    }

    /**
     * The lyric line's {left, width} in the main pane: from the title's left edge (YT's title row
     * and seek bar are inset inside their views) to the seek bar's right edge, both held to the
     * pane's [mainL, mainR]. A content edge of 0 or less (not known): the pane's own.
     */
    static int[] lyricSpan(int mainL, int mainR, int contentL, int contentR) {
        int l = contentL > 0 ? Math.max(mainL, Math.min(contentL, mainR)) : mainL;
        int r = contentR > l ? Math.min(contentR, mainR) : mainR;
        return new int[]{l, Math.max(0, r - l)};
    }

    /** The stack's offsets from its top for these heights (0: not shown); its total height. */
    private static int stack(int[] heights, int[] offsets, int gapCredits, int gapTransport, int gapVolume) {
        // BitChord's credits spacer sits before the lyric strip, which is
        // optional, so with no lyric it lands before the scrubber instead.
        int[] gaps = {0, gapCredits, heights[1] > 0 ? 0 : gapCredits, gapTransport, gapVolume};
        int y = 0;
        boolean any = false;
        for (int i = 0; i < heights.length; i++) {
            int h = heights[i];
            if (h > 0 && any) y += gaps[i];
            offsets[i] = y;
            if (h > 0) {
                y += h;
                any = true;
            }
        }
        return y;
    }

    /** dp to px, rounded as Compose's roundToPx does. */
    private static int px(float dp, float density) {
        return Math.round(dp * density);
    }

    /** Compose's Alignment.Center offset for the given spare space. */
    private static int center(int space) {
        return Math.round(space / 2f);
    }
}
