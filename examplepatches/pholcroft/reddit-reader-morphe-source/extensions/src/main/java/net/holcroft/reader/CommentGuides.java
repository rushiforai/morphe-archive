package net.holcroft.reader;

/** RiF 5.6.22 CommentIndentView. Keep fractional dp until the final pixel conversion. */
final class CommentGuides {
    static final int MAX_DEPTH = 10;
    static final int STEP = 10;
    static final int START = 5;
    static final int WIDTH = 1;

    static int depth(int value) {
        return Math.max(0, Math.min(MAX_DEPTH, value));
    }

    static float center(int level) {
        return (level - 1) * STEP + START + WIDTH / 2f;
    }

    static int grey(boolean dark) {
        return dark ? 0xff3f3f3f : 0xffdfdfdf;
    }
}
