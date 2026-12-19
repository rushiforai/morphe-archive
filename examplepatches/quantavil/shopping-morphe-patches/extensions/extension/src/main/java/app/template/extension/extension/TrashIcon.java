package app.template.extension.extension;

/** A dustbin icon drawn on a 24x24 grid, paired with {@link #SVG_PATH} for the Amazon sheet. */
final class TrashIcon extends LineIcon {

    static final String SVG_PATH = "M4 7h16M9 7V4h6v3M6 7l1 13h10l1-13M10 11v5M14 11v5";

    TrashIcon(int color) {
        super(color);
        seg(4, 7, 20, 7);
        seg(9, 7, 9, 4);
        seg(9, 4, 15, 4);
        seg(15, 4, 15, 7);
        seg(6, 7, 7, 20);
        seg(7, 20, 17, 20);
        seg(17, 20, 18, 7);
        seg(10, 11, 10, 16);
        seg(14, 11, 14, 16);
    }
}
