package dev.jason.gboardpatches.extension.expressive;

import android.graphics.Path;
import android.graphics.RectF;

/** Generates Android vector Paths for all 36 Expressive Keyboard key shapes and Material 3 forms. */
public final class ExpressiveShapesPath {
    private ExpressiveShapesPath() {
    }

    public static Path buildKeyPath(
            ExpressiveConfig.ShapePreset preset,
            ExpressiveSkinModel.SkinShape skinShape,
            RectF bounds,
            float cornerPx,
            int waves,
            float amplitudePercent,
            boolean isAccentKey,
            ExpressiveConfig.ShapeScope scope) {
        Path path = new Path();
        if (bounds.width() <= 1f || bounds.height() <= 1f) {
            return path;
        }

        // Organic decorative shapes (cookies, flowers, stars, hearts) belong on accent badges
        // (mic, menu, square accents), never stretched across regular rectangular typing keys.
        boolean allowGeometricPreset = preset == ExpressiveConfig.ShapePreset.SQUARE
                || preset == ExpressiveConfig.ShapePreset.SQUIRCLE
                || preset == ExpressiveConfig.ShapePreset.PILL;
        boolean useOrganicShape = (scope == ExpressiveConfig.ShapeScope.FULL && (isAccentKey || allowGeometricPreset))
                || (scope == ExpressiveConfig.ShapeScope.ACCENTS && isAccentKey);

        if (skinShape != null && skinShape != ExpressiveSkinModel.SkinShape.ROUNDED) {
            switch (skinShape) {
                case PILL:
                    float pr = Math.min(bounds.width(), bounds.height()) * 0.5f;
                    path.addRoundRect(bounds, pr, pr, Path.Direction.CW);
                    return path;
                case CUT:
                    return buildCutCornersPath(bounds, cornerPx);
                case SQUIRCLE:
                    return buildSquirclePath(bounds, cornerPx);
                case WAVY:
                    if (isAccentKey) {
                        return buildStarWavePath(bounds, Math.max(4, waves), amplitudePercent / 100f, false);
                    }
                    break;
                default:
                    break;
            }
        }

        if (!useOrganicShape || preset == null || preset == ExpressiveConfig.ShapePreset.CIRCLE
                || scope == ExpressiveConfig.ShapeScope.NONE) {
            float r = Math.min(cornerPx, Math.min(bounds.width(), bounds.height()) * 0.5f);
            path.addRoundRect(bounds, r, r, Path.Direction.CW);
            return path;
        }

        switch (preset) {
            case SQUARE:
                float sr = Math.min(cornerPx * 0.25f, Math.min(bounds.width(), bounds.height()) * 0.15f);
                path.addRoundRect(bounds, sr, sr, Path.Direction.CW);
                return path;
            case SQUIRCLE:
                return buildSquirclePath(bounds, cornerPx);
            case PILL:
                float pillR = Math.min(bounds.width(), bounds.height()) * 0.5f;
                path.addRoundRect(bounds, pillR, pillR, Path.Direction.CW);
                return path;
            case OVAL:
                path.addOval(bounds, Path.Direction.CW);
                return path;
            case SLANTED:
                return buildSlantedPath(bounds, cornerPx);
            case ARCH:
                return buildArchPath(bounds, cornerPx);
            case SEMICIRCLE:
                return buildSemicirclePath(bounds);
            case TRIANGLE:
            case PIXEL_TRIANGLE:
                return buildPolygonPath(bounds, 3, -90.0, preset == ExpressiveConfig.ShapePreset.PIXEL_TRIANGLE ? 0.04f : 0.22f);
            case DIAMOND:
            case PUFFY_DIAMOND:
                return buildPolygonPath(bounds, 4, 0.0, preset == ExpressiveConfig.ShapePreset.PUFFY_DIAMOND ? 0.35f : 0.18f);
            case PENTAGON:
                return buildPolygonPath(bounds, 5, -90.0, 0.2f);
            case GEM:
                return buildPolygonPath(bounds, 6, -90.0, 0.12f);
            case ARROW:
                return buildArrowPath(bounds);
            case FAN:
                return buildFanPath(bounds);
            case CLAMSHELL:
                return buildClamshellPath(bounds);
            case HEART:
                return buildHeartPath(bounds);
            case BUN:
                return buildBunPath(bounds);
            case GHOSTISH:
                return buildGhostishPath(bounds);
            case PIXEL_CIRCLE:
                return buildPixelCirclePath(bounds);
            default:
                if (preset.profile == ExpressiveConfig.ShapeProfile.SINE
                        || preset.profile == ExpressiveConfig.ShapeProfile.LOBES) {
                    int w = waves > 0 ? waves : preset.defaultWaves;
                    float amp = (amplitudePercent >= 0f ? amplitudePercent : preset.defaultAmplitude) / 100f;
                    return buildStarWavePath(bounds, w, amp, preset.profile == ExpressiveConfig.ShapeProfile.LOBES);
                }
                float r = Math.min(cornerPx, Math.min(bounds.width(), bounds.height()) * 0.5f);
                path.addRoundRect(bounds, r, r, Path.Direction.CW);
                return path;
        }
    }

    public static Path buildStarWavePath(RectF bounds, int waves, float amplitudeFrac, boolean lobes) {
        Path path = new Path();
        float cx = bounds.centerX();
        float cy = bounds.centerY();
        float rx = bounds.width() * 0.5f;
        float ry = bounds.height() * 0.5f;
        // Clamp aspect stretch on organic waves so slightly rectangular badges stay crisp.
        float maxRx = ry * 1.35f;
        if (rx > maxRx) rx = maxRx;
        float amp = Math.max(0.02f, Math.min(0.20f, amplitudeFrac * (lobes ? 1.35f : 0.9f)));
        int steps = Math.max(96, waves * 20);
        for (int i = 0; i <= steps; i++) {
            double theta = (2.0 * Math.PI * i) / steps;
            double wave = Math.cos(waves * theta);
            if (lobes) {
                wave = Math.abs(wave) * 2.0 - 1.0;
            }
            float scale = (1f - amp) + amp * (float) ((wave + 1.0) * 0.5);
            // Stretch smoothly across rectangular keys by blending superellipse corner bias.
            double cosT = Math.cos(theta);
            double sinT = Math.sin(theta);
            float x = cx + rx * scale * (float) cosT;
            float y = cy + ry * scale * (float) sinT;
            if (i == 0) path.moveTo(x, y);
            else path.lineTo(x, y);
        }
        path.close();
        return path;
    }

    public static Path buildSquirclePath(RectF bounds, float cornerPx) {
        Path path = new Path();
        float cx = bounds.centerX();
        float cy = bounds.centerY();
        float rx = bounds.width() * 0.5f;
        float ry = bounds.height() * 0.5f;
        float n = 3.2f;
        int steps = 64;
        for (int i = 0; i <= steps; i++) {
            double theta = (2.0 * Math.PI * i) / steps;
            double cosT = Math.cos(theta);
            double sinT = Math.sin(theta);
            float x = cx + rx * (float) (Math.signum(cosT) * Math.pow(Math.abs(cosT), 2.0 / n));
            float y = cy + ry * (float) (Math.signum(sinT) * Math.pow(Math.abs(sinT), 2.0 / n));
            if (i == 0) path.moveTo(x, y);
            else path.lineTo(x, y);
        }
        path.close();
        return path;
    }

    public static Path buildCutCornersPath(RectF bounds, float cutPx) {
        float c = Math.min(cutPx, Math.min(bounds.width(), bounds.height()) * 0.42f);
        Path path = new Path();
        path.moveTo(bounds.left + c, bounds.top);
        path.lineTo(bounds.right - c, bounds.top);
        path.lineTo(bounds.right, bounds.top + c);
        path.lineTo(bounds.right, bounds.bottom - c);
        path.lineTo(bounds.right - c, bounds.bottom);
        path.lineTo(bounds.left + c, bounds.bottom);
        path.lineTo(bounds.left, bounds.bottom - c);
        path.lineTo(bounds.left, bounds.top + c);
        path.close();
        return path;
    }

    private static Path buildSlantedPath(RectF b, float cornerPx) {
        float skew = Math.min(b.width() * 0.14f, b.height() * 0.25f);
        Path p = new Path();
        p.moveTo(b.left + skew, b.top);
        p.lineTo(b.right, b.top);
        p.lineTo(b.right - skew, b.bottom);
        p.lineTo(b.left, b.bottom);
        p.close();
        return p;
    }

    private static Path buildArchPath(RectF b, float cornerPx) {
        float topR = Math.min(b.width() * 0.5f, b.height() * 0.65f);
        float botR = Math.min(cornerPx * 0.4f, Math.min(b.width(), b.height()) * 0.2f);
        Path p = new Path();
        p.addRoundRect(b, new float[]{topR, topR, topR, topR, botR, botR, botR, botR},
                Path.Direction.CW);
        return p;
    }

    private static Path buildSemicirclePath(RectF b) {
        Path p = new Path();
        float topR = b.width() * 0.5f;
        p.addRoundRect(b, new float[]{topR, topR, topR, topR, 6f, 6f, 6f, 6f}, Path.Direction.CW);
        return p;
    }

    private static Path buildPolygonPath(RectF b, int sides, double startAngleDeg, float roundFrac) {
        Path p = new Path();
        float cx = b.centerX();
        float cy = b.centerY();
        float rx = b.width() * 0.48f;
        float ry = b.height() * 0.48f;
        float[] vx = new float[sides];
        float[] vy = new float[sides];
        for (int i = 0; i < sides; i++) {
            double a = Math.toRadians(startAngleDeg + (360.0 * i) / sides);
            vx[i] = cx + rx * (float) Math.cos(a);
            vy[i] = cy + ry * (float) Math.sin(a);
        }
        float t = Math.max(0.02f, Math.min(0.45f, roundFrac));
        for (int i = 0; i < sides; i++) {
            int prev = (i - 1 + sides) % sides;
            int next = (i + 1) % sides;
            float sx = vx[i] + (vx[prev] - vx[i]) * t;
            float sy = vy[i] + (vy[prev] - vy[i]) * t;
            float ex = vx[i] + (vx[next] - vx[i]) * t;
            float ey = vy[i] + (vy[next] - vy[i]) * t;
            if (i == 0) p.moveTo(sx, sy);
            else p.lineTo(sx, sy);
            p.quadTo(vx[i], vy[i], ex, ey);
        }
        p.close();
        return p;
    }

    private static Path buildArrowPath(RectF b) {
        Path p = new Path();
        float cx = b.centerX();
        float cy = b.centerY();
        p.moveTo(b.left + b.width() * 0.12f, b.top + b.height() * 0.25f);
        p.lineTo(cx + b.width() * 0.05f, b.top + b.height() * 0.25f);
        p.lineTo(cx + b.width() * 0.05f, b.top + b.height() * 0.08f);
        p.lineTo(b.right - b.width() * 0.08f, cy);
        p.lineTo(cx + b.width() * 0.05f, b.bottom - b.height() * 0.08f);
        p.lineTo(cx + b.width() * 0.05f, b.bottom - b.height() * 0.25f);
        p.lineTo(b.left + b.width() * 0.12f, b.bottom - b.height() * 0.25f);
        p.close();
        return p;
    }

    private static Path buildFanPath(RectF b) {
        Path p = new Path();
        float r = Math.min(b.width(), b.height()) * 0.45f;
        p.addRoundRect(b, new float[]{r, r, 4f, 4f, r, r, r, r}, Path.Direction.CW);
        return p;
    }

    private static Path buildClamshellPath(RectF b) {
        return buildStarWavePath(b, 7, 0.09f, true);
    }

    private static Path buildHeartPath(RectF b) {
        Path p = new Path();
        float w = b.width();
        float h = b.height();
        float x = b.left;
        float y = b.top;
        p.moveTo(x + w * 0.5f, y + h * 0.28f);
        p.cubicTo(x + w * 0.35f, y + h * 0.02f, x + w * 0.02f, y + h * 0.18f,
                x + w * 0.06f, y + h * 0.48f);
        p.cubicTo(x + w * 0.1f, y + h * 0.72f, x + w * 0.35f, y + h * 0.88f,
                x + w * 0.5f, y + h * 0.96f);
        p.cubicTo(x + w * 0.65f, y + h * 0.88f, x + w * 0.9f, y + h * 0.72f,
                x + w * 0.94f, y + h * 0.48f);
        p.cubicTo(x + w * 0.98f, y + h * 0.18f, x + w * 0.65f, y + h * 0.02f,
                x + w * 0.5f, y + h * 0.28f);
        p.close();
        return p;
    }

    private static Path buildBunPath(RectF b) {
        Path p = new Path();
        float r = Math.min(b.width(), b.height()) * 0.46f;
        p.addRoundRect(b, new float[]{r, r, r, r, r * 0.45f, r * 0.45f, r * 0.45f, r * 0.45f},
                Path.Direction.CW);
        return p;
    }

    private static Path buildGhostishPath(RectF b) {
        Path p = new Path();
        float w = b.width();
        float h = b.height();
        float topR = Math.min(w * 0.5f, h * 0.55f);
        p.moveTo(b.left, b.bottom - h * 0.12f);
        p.lineTo(b.left, b.top + topR);
        p.quadTo(b.left, b.top, b.centerX(), b.top);
        p.quadTo(b.right, b.top, b.right, b.top + topR);
        p.lineTo(b.right, b.bottom - h * 0.12f);
        p.quadTo(b.left + w * 0.75f, b.bottom - h * 0.25f, b.centerX(), b.bottom);
        p.quadTo(b.left + w * 0.25f, b.bottom - h * 0.25f, b.left, b.bottom - h * 0.12f);
        p.close();
        return p;
    }

    private static Path buildPixelCirclePath(RectF b) {
        Path p = new Path();
        float stepX = b.width() * 0.18f;
        float stepY = b.height() * 0.18f;
        p.moveTo(b.left + stepX * 1.5f, b.top);
        p.lineTo(b.right - stepX * 1.5f, b.top);
        p.lineTo(b.right - stepX * 1.5f, b.top + stepY);
        p.lineTo(b.right - stepX * 0.5f, b.top + stepY);
        p.lineTo(b.right - stepX * 0.5f, b.top + stepY * 2f);
        p.lineTo(b.right, b.top + stepY * 2f);
        p.lineTo(b.right, b.bottom - stepY * 2f);
        p.lineTo(b.right - stepX * 0.5f, b.bottom - stepY * 2f);
        p.lineTo(b.right - stepX * 0.5f, b.bottom - stepY);
        p.lineTo(b.right - stepX * 1.5f, b.bottom - stepY);
        p.lineTo(b.right - stepX * 1.5f, b.bottom);
        p.lineTo(b.left + stepX * 1.5f, b.bottom);
        p.lineTo(b.left + stepX * 1.5f, b.bottom - stepY);
        p.lineTo(b.left + stepX * 0.5f, b.bottom - stepY);
        p.lineTo(b.left + stepX * 0.5f, b.bottom - stepY * 2f);
        p.lineTo(b.left, b.bottom - stepY * 2f);
        p.lineTo(b.left, b.top + stepY * 2f);
        p.lineTo(b.left + stepX * 0.5f, b.top + stepY * 2f);
        p.lineTo(b.left + stepX * 0.5f, b.top + stepY);
        p.lineTo(b.left + stepX * 1.5f, b.top + stepY);
        p.close();
        return p;
    }
}
