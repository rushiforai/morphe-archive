/*
 * Copyright (C) 2026 toidicakhia
 * This file is part of morphe-app-patches; GPL-3.0-only.
 */
package me.toidicakhia.extension.locket.reply;

import java.util.Locale;

/** Immutable, UI-independent reference geometry and local-editor export policy. */
public final class LocketReplyReference {
    public static final float DEFAULT_OPACITY = 0.45f;
    public static final float MIN_SCALE = 0.5f;
    public static final float MAX_SCALE = 8f;
    public static final float MAX_PAN = 4f;
    public static final int MAX_DECODED_EDGE = 2048;

    public final float panX;
    public final float panY;
    public final float scale;
    public final float rotationDegrees;
    public final float opacity;
    public final boolean visible;

    public LocketReplyReference() {
        this(0f, 0f, 1f, 0f, DEFAULT_OPACITY, true);
    }

    public LocketReplyReference(float panX, float panY, float scale, float rotationDegrees,
            float opacity, boolean visible) {
        this.panX = clamp(panX, -MAX_PAN, MAX_PAN);
        this.panY = clamp(panY, -MAX_PAN, MAX_PAN);
        this.scale = clamp(scale, MIN_SCALE, MAX_SCALE);
        this.rotationDegrees = normalizeAngle(rotationDegrees);
        this.opacity = clamp(opacity, 0f, 1f);
        this.visible = visible;
    }

    public static LocketReplyReference sanitize(LocketReplyReference value) {
        return value == null ? new LocketReplyReference() : value;
    }

    public LocketReplyReference panBy(float deltaX, float deltaY) {
        return copy(panX + deltaX, panY + deltaY, scale, rotationDegrees, opacity, visible);
    }

    public LocketReplyReference scaledBy(float factor) {
        return copy(panX, panY, scale * factor, rotationDegrees, opacity, visible);
    }

    public LocketReplyReference rotatedBy(float degrees) {
        return copy(panX, panY, scale, rotationDegrees + degrees, opacity, visible);
    }

    public LocketReplyReference withScale(float value) {
        return copy(panX, panY, value, rotationDegrees, opacity, visible);
    }

    public LocketReplyReference withOpacity(float value) {
        return copy(panX, panY, scale, rotationDegrees, value, visible);
    }

    public LocketReplyReference withVisible(boolean value) {
        return copy(panX, panY, scale, rotationDegrees, opacity, value);
    }

    private LocketReplyReference copy(float x, float y, float z, float degrees, float alpha, boolean show) {
        return new LocketReplyReference(x, y, z, degrees, alpha, show);
    }

    /** Fit, rather than crop, the complete source into the editor/output surface. */
    public static float fitScale(int sourceWidth, int sourceHeight, int targetWidth, int targetHeight) {
        if (sourceWidth <= 0 || sourceHeight <= 0 || targetWidth <= 0 || targetHeight <= 0) {
            return 0f;
        }
        return Math.min((float) targetWidth / sourceWidth, (float) targetHeight / sourceHeight);
    }

    /**
     * Maps a source pixel to destination pixels. The returned values are translate-x/y and a
     * source-to-destination matrix, not an Android-specific type. Tests can validate this with a
     * regular JVM; Android applies the same values to its drawing Matrix.
     */
    public static Mapping mapping(int sourceWidth, int sourceHeight, int targetWidth, int targetHeight,
            LocketReplyReference reference) {
        if (sourceWidth <= 0 || sourceHeight <= 0 || targetWidth <= 0 || targetHeight <= 0) {
            return new Mapping(new Matrix2D(), 0f, 0f);
        }
        LocketReplyReference r = sanitize(reference);
        float fitted = fitScale(sourceWidth, sourceHeight, targetWidth, targetHeight);
        Matrix2D transformed = Matrix2D.scale(fitted * r.scale).rotate(r.rotationDegrees);
        float[] values = transformed.values;
        float sourceCenterX = sourceWidth * 0.5f;
        float sourceCenterY = sourceHeight * 0.5f;
        transformed = transformed.translate(
                targetWidth * (0.5f + r.panX) - values[0] * sourceCenterX - values[1] * sourceCenterY,
                targetHeight * (0.5f + r.panY) - values[3] * sourceCenterX - values[4] * sourceCenterY);
        return new Mapping(transformed, targetWidth * (0.5f + r.panX), targetHeight * (0.5f + r.panY));
    }

    /** Two-dimensional affine matrix. Translation is applied in destination-pixel coordinates. */
    public static final class Matrix2D {
        final float[] values;

        Matrix2D() {
            values = new float[] {1f, 0f, 0f, 0f, 1f, 0f};
        }

        private Matrix2D(float[] values) {
            this.values = values;
        }

        static Matrix2D scale(float factor) {
            return new Matrix2D(new float[] {factor, 0f, 0f, 0f, factor, 0f});
        }

        Matrix2D rotate(float degrees) {
            double radians = Math.toRadians(degrees);
            float c = (float) Math.cos(radians);
            float s = (float) Math.sin(radians);
            float[] v = values;
            return new Matrix2D(new float[] {
                    v[0] * c + v[1] * s, -v[0] * s + v[1] * c, v[2],
                    v[3] * c + v[4] * s, -v[3] * s + v[4] * c, v[5],
            });
        }

        Matrix2D translate(float x, float y) {
            return new Matrix2D(new float[] {values[0], values[1], values[2] + x,
                    values[3], values[4], values[5] + y});
        }

        /** Android-compatible [scaleX, skewX, tx, skewY, scaleY, ty]. */
        public float[] values() {
            return values.clone();
        }
    }

    public static final class Mapping {
        public final Matrix2D matrix;
        public final float pivotX;
        public final float pivotY;

        Mapping(Matrix2D matrix, float pivotX, float pivotY) {
            this.matrix = matrix;
            this.pivotX = pivotX;
            this.pivotY = pivotY;
        }
    }

    /** Integer-halving bitmap sample; prevents a long edge exceeding MAX_DECODED_EDGE. */
    public static int decodeSampleSize(int width, int height) {
        if (width <= 0 || height <= 0) {
            return 1;
        }
        int sample = 1;
        while (ceilHalf(width, sample) > MAX_DECODED_EDGE
                || ceilHalf(height, sample) > MAX_DECODED_EDGE) {
            if (sample > (Integer.MAX_VALUE / 2)) {
                return 1 << 30;
            }
            sample *= 2;
        }
        return sample;
    }

    static int decodedDimension(int source, int sample) {
        return source <= 0 || sample <= 0 ? 0 : (source + sample - 1) / sample;
    }

    private static int ceilHalf(int dimension, int sample) {
        return (int) Math.ceil((double) dimension / sample);
    }

    /** Serializes local state, never a stock reply id, credential or outbound protocol payload. */
    public String serialize() {
        return panX + "," + panY + "," + scale + "," + rotationDegrees + "," + opacity + "," + visible;
    }

    public static LocketReplyReference deserialize(String serialized) {
        if (serialized == null) {
            return new LocketReplyReference();
        }
        String[] parts = serialized.split(",", -1);
        if (parts.length != 6) {
            return new LocketReplyReference();
        }
        try {
            float[] values = new float[5];
            for (int index = 0; index < values.length; index++) {
                values[index] = Float.parseFloat(parts[index]);
                if (!Float.isFinite(values[index])) return new LocketReplyReference();
            }
            if (!"true".equals(parts[5]) && !"false".equals(parts[5])) return new LocketReplyReference();
            return new LocketReplyReference(values[0], values[1], values[2], values[3], values[4],
                    Boolean.parseBoolean(parts[5]));
        } catch (RuntimeException ignored) {
            return new LocketReplyReference();
        }
    }

    /** Explicit opt-in to flattening reference pixels into the exported new photo. */
    public enum ExportMode {
        NEW_PHOTO,
        NEW_PHOTO_WITH_REFERENCE,
    }

    static float clamp(float value, float min, float max) {
        return Float.isNaN(value) || Float.isInfinite(value) ? min : Math.max(min, Math.min(max, value));
    }

    static float normalizeAngle(float degrees) {
        if (Float.isNaN(degrees) || Float.isInfinite(degrees)) {
            return 0f;
        }
        float result = degrees % 360f;
        if (result > 180f) {
            result -= 360f;
        } else if (result <= -180f) {
            result += 360f;
        }
        return result == -0f ? 0f : result;
    }
}
