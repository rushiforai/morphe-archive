package app.voidhack.extension.applemusic.glass;

final class GlassPyramidLayout {
    static final int LEVELS = 6;
    static final int BASE_SCALE = 2;
    private static final int ALIGN = BASE_SCALE << (LEVELS - 1);
    final float[] tiles = new float[LEVELS * 4];
    int width;
    int height;
    int count;
    int trim;
    int inputHeight;
    int tileLeft;
    int tileTop;

    private static int align(int size) {
        return (size + ALIGN - 1) / ALIGN * ALIGN;
    }

    boolean update(int captureWidth, int captureHeight, float maxRadius) {
        int alignedWidth = align(captureWidth);
        int alignedHeight = align(captureHeight);
        double lod = Math.log(maxRadius < 2f ? 1f + 0.5f * maxRadius : maxRadius) / Math.log(2);
        int levels = Math.max(2, Math.min(LEVELS, (int) Math.ceil(lod) + 1));
        if (width == alignedWidth && height == alignedHeight && count == levels) return false;
        width = alignedWidth;
        height = alignedHeight;
        count = levels;
        int tileY = 0;
        for (int level = 0; level < count; level++) {
            int index = level * 4;
            tiles[index] = level == 0 ? 0 : width / BASE_SCALE;
            tiles[index + 1] = tileY;
            tiles[index + 2] = width >> (level + 1);
            tiles[index + 3] = height >> (level + 1);
            if (level > 0) tileY += height >> (level + 1);
        }
        return true;
    }

    boolean crop(float targetX, float targetY, int targetWidth, float targetBottom) {
        int previousTrim = trim;
        int previousHeight = inputHeight;
        int previousLeft = tileLeft;
        int previousTop = tileTop;
        float gutter = Math.min(targetX, width - targetX - targetWidth);
        trim = targetWidth <= 0 ? 0 : Math.min(width / 4, Math.max(0, (int) gutter - 2) / 16 * 16);
        int below = Math.max(0, (int) (height - targetBottom) - 2);
        inputHeight = height - Math.min(height / 2, below / 16 * 16);
        int firstColumn = (int) Math.floor(targetX / BASE_SCALE);
        tileLeft = Math.min(inputWidth() - width / BASE_SCALE,
                Math.max(0, (int) Math.ceil(targetX) - trim - firstColumn));
        tileTop = Math.min(inputHeight - height / BASE_SCALE, Math.max(0, (int) Math.ceil(targetY)));
        return trim != previousTrim || inputHeight != previousHeight
                || tileLeft != previousLeft || tileTop != previousTop;
    }

    int inputWidth() { return width - 2 * trim; }
    int atlasWidth() { return width / 2 + width / 4; }
    int atlasHeight() { return height / 2; }
}
