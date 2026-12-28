package app.spotifybyd.extension.widget;

/** The colours of a widget: the BYD Destroyer apps' own, by day or by night, or the launcher's. */
final class Look {
    static final Look DAY = new Look(0xFFEBE6F2, 0xFFFFFFFF, 0xFFE5E0EC, 0xFF534E82, 0xFFFFFFFF, 0xFF1C1B23, 0xFF474554);
    static final Look NIGHT = new Look(0xFF1C1B23, 0xFF2A2931, 0xFF35343D, 0xFFB5AEEA, 0xFF28234C, 0xFFE5E0EC, 0xFFC8C4D6);

    /** Card, tiles on it, keys on those, the main colour, what is on it, texts and lesser texts. */
    final int frame, tile, key, main, onMain, strong, soft;

    Look(int frame, int tile, int key, int main, int onMain, int strong, int soft) {
        this.frame = frame;
        this.tile = tile;
        this.key = key;
        this.main = main;
        this.onMain = onMain;
        this.strong = strong;
        this.soft = soft;
    }

    int hash() {
        return java.util.Arrays.hashCode(new int[]{frame, tile, key, main, onMain, strong, soft});
    }
}
