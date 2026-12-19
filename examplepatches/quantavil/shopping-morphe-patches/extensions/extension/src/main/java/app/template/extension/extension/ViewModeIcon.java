package app.template.extension.extension;

/**
 * The Ranked sheet's layout toggle, on a 24x24 grid. It shows the layout a tap switches to:
 * four tiles ({@link #SVG_GRID}) while the sheet is a list, three rows ({@link #SVG_LIST}) while
 * it is a grid. The SVG paths match for the Amazon sheet.
 */
final class ViewModeIcon extends LineIcon {

    static final String SVG_GRID = "M4 4h6v6H4zM14 4h6v6h-6zM4 14h6v6H4zM14 14h6v6h-6z";
    static final String SVG_LIST = "M4 6h16M4 12h16M4 18h16";

    ViewModeIcon(int color, boolean grid) {
        super(color);
        if (grid) {
            tile(4, 4);
            tile(14, 4);
            tile(4, 14);
            tile(14, 14);
        } else {
            seg(4, 6, 20, 6);
            seg(4, 12, 20, 12);
            seg(4, 18, 20, 18);
        }
    }

    private void tile(float x, float y) {
        seg(x, y, x + 6, y);
        seg(x + 6, y, x + 6, y + 6);
        seg(x + 6, y + 6, x, y + 6);
        seg(x, y + 6, x, y);
    }
}
