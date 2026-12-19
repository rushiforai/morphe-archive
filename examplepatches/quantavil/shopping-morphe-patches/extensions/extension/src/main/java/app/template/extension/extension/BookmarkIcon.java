package app.template.extension.extension;

/** Bookmark icon drawn on a 24x24 grid (outlined when unsaved, filled when saved). */
final class BookmarkIcon extends LineIcon {

    static final String SVG_PATH = "M6 4h12v17l-6-4-6 4z";

    BookmarkIcon(int color, boolean filled) {
        super(color);
        polygon(filled, 6, 4, 18, 4, 18, 21, 12, 17, 6, 21);
    }
}
