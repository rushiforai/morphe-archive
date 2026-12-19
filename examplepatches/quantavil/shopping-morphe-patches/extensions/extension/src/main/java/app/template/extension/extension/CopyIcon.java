package app.template.extension.extension;

/** Two overlapping sheets icon on a 24x24 grid, paired with {@link #SVG_PATH} for the Amazon sheet. */
final class CopyIcon extends LineIcon {

    static final String SVG_PATH = "M9 9h11v11H9zM5 15H4V4h11v1";

    CopyIcon(int color) {
        super(color);
        seg(9, 9, 20, 9);
        seg(20, 9, 20, 20);
        seg(20, 20, 9, 20);
        seg(9, 20, 9, 9);
        seg(5, 15, 4, 15);
        seg(4, 15, 4, 4);
        seg(4, 4, 15, 4);
        seg(15, 4, 15, 5);
    }
}
