package app.eviepatches.extension;

public final class FolderColours {
    private FolderColours() {}

    public static int[] tint(int[] original, int colour) {
        int maximum = 0;
        for (int pixel : original) maximum = Math.max(maximum, pixel >>> 24);
        if (maximum == 0) throw new IllegalArgumentException("Folder background has no visible shape.");
        int[] pixels = original.clone();
        int opacity = colour >>> 24;
        for (int i = 0; i < pixels.length; i++) {
            int alpha = ((original[i] >>> 24) * opacity + maximum / 2) / maximum;
            pixels[i] = (alpha << 24) | (colour & 0x00ffffff);
        }
        return pixels;
    }
}
