package app.template.extension.extension;

/**
 * A price-trend line with an arrowhead, drawn as a vector on a 24x24 grid, so it is crisp at any
 * size and takes the theme's colour (no emoji, no bitmap, no resources). The same shape is
 * {@link #SVG_PATH} for the Amazon page.
 */
final class TrendIcon extends LineIcon {

    /** The same strokes as SVG path data, for a WebView page. */
    static final String SVG_PATH = "M3 17l6-6 4 3 8-8M15 6h6v6";

    TrendIcon(int color) {
        super(color);
        seg(3, 17, 9, 11);
        seg(9, 11, 13, 14);
        seg(13, 14, 21, 6);
        seg(15, 6, 21, 6);
        seg(21, 6, 21, 12);
    }
}
