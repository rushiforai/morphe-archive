package app.template.extension.extension;

/** An upward send arrow drawn on a 24x24 grid, paired with {@link #SVG_PATH} for the Amazon sheet. */
final class SendIcon extends LineIcon {

    static final String SVG_PATH = "M12 19V5M6 11l6-6 6 6";

    SendIcon(int color) {
        super(color);
        seg(12, 19, 12, 5);
        seg(6, 11, 12, 5);
        seg(12, 5, 18, 11);
    }
}
