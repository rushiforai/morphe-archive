package dev.jason.gboardpatches.extension.japaneseqwertyglide;

import java.util.List;

/** Converts Gboard pixel geometry to the normalized inputs of {@link GboardRomajiGlideBackend}. */
final class GboardRomajiGlideGeometry {
    static final int KEY_COUNT = 27;
    private static final float MAX_DT_MS = 500f;

    final float left;
    final float top;
    final float width;
    final float height;
    final float[] coords = new float[KEY_COUNT * 2];
    final byte[] mask = new byte[KEY_COUNT];

    private GboardRomajiGlideGeometry(float left, float top, float width, float height) {
        this.left = left;
        this.top = top;
        this.width = width;
        this.height = height;
    }

    /** Letter bounds are the union of the letter key rectangles (center plus/minus half size). */
    static GboardRomajiGlideGeometry of(List<GboardJapaneseRomajiGlide.KeyRect> keys) {
        float minX = Float.MAX_VALUE;
        float minY = Float.MAX_VALUE;
        float maxX = -Float.MAX_VALUE;
        float maxY = -Float.MAX_VALUE;
        for (GboardJapaneseRomajiGlide.KeyRect key : keys) {
            minX = Math.min(minX, key.x - key.width / 2f);
            minY = Math.min(minY, key.y - key.height / 2f);
            maxX = Math.max(maxX, key.x + key.width / 2f);
            maxY = Math.max(maxY, key.y + key.height / 2f);
        }
        if (keys.isEmpty() || !(maxX > minX) || !(maxY > minY)) {
            return null;
        }
        GboardRomajiGlideGeometry geometry = new GboardRomajiGlideGeometry(minX, minY, maxX - minX, maxY - minY);
        for (GboardJapaneseRomajiGlide.KeyRect key : keys) {
            int index = index(key.letter);
            if (index < 0) {
                continue;
            }
            geometry.coords[index * 2] = (key.x - minX) / geometry.width;
            geometry.coords[index * 2 + 1] = (key.y - minY) / geometry.height;
            geometry.mask[index] = 1;
        }
        return geometry;
    }

    static int index(char letter) {
        if (letter >= 'a' && letter <= 'z') {
            return letter - 'a';
        }
        return letter == '-' ? 26 : -1;
    }

    /** Packs (x, y, dtMs) per point; times are elapsed milliseconds, or null for a fixed 12 ms step. */
    float[] pack(List<GboardJapaneseRomajiGlide.Point> points) {
        float[] packed = new float[points.size() * 3];
        long previous = 0;
        for (int index = 0; index < points.size(); index++) {
            GboardJapaneseRomajiGlide.Point point = points.get(index);
            packed[index * 3] = (point.x - left) / width;
            packed[index * 3 + 1] = (point.y - top) / height;
            float dt;
            if (index == 0) {
                dt = 0f;
            } else if (point.timeMs < 0) {
                dt = 12f;
            } else {
                dt = Math.max(0f, Math.min(MAX_DT_MS, point.timeMs - previous));
            }
            packed[index * 3 + 2] = dt;
            previous = point.timeMs;
        }
        return packed;
    }
}
