// extensions/extension/src/main/java/io/github/ryuuseiakira/locket/extension/LocketBrandIcons.java
// Java / Android API 26+ / Pure Path-based vector Drawables for GitHub and Discord brand badges

package io.github.ryuuseiakira.locket.extension;

import android.content.Context;
import android.content.res.Resources;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffColorFilter;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.widget.ImageView;

/**
 * Self-contained vector {@link Drawable}s for brand glyphs absent from Locket's stock APK
 * resources ({@code GitHub} and {@code Discord}), plus vector drawable aliases for bookmarks,
 * built strictly with public Android API 26 primitives so D8 + AnimalSniffer verification
 * succeeds without {@code @hide} SDK calls.
 */
public final class LocketBrandIcons {

    private static final float VIEWPORT_SIZE = 24f;
    private static volatile Boolean cachedHasBookmarkUnfilled;
    private static volatile Boolean cachedHasBookmarkFilled;

    /** Official GitHub Octocat 24x24 silhouette (M/C/c/Z commands, space-delimited). */
    static final String GITHUB_PATH_DATA =
            "M 12 0.297 "
                    + "c -6.63 0 -12 5.373 -12 12 "
                    + "c 0 5.303 3.438 9.8 8.205 11.385 "
                    + "c 0.6 0.113 0.82 -0.258 0.82 -0.577 "
                    + "c 0 -0.285 -0.01 -1.04 -0.015 -2.04 "
                    + "c -3.338 0.724 -4.042 -1.61 -4.042 -1.61 "
                    + "C 4.422 18.07 3.633 17.7 3.633 17.7 "
                    + "c -1.087 -0.744 0.084 -0.729 0.084 -0.729 "
                    + "c 1.205 0.084 1.838 1.236 1.838 1.236 "
                    + "c 1.07 1.835 2.809 1.305 3.495 0.998 "
                    + "c 0.108 -0.776 0.417 -1.305 0.76 -1.605 "
                    + "c -2.665 -0.3 -5.466 -1.332 -5.466 -5.93 "
                    + "c 0 -1.31 0.465 -2.38 1.235 -3.22 "
                    + "c -0.135 -0.303 -0.54 -1.523 0.105 -3.176 "
                    + "c 0 0 1.005 -0.322 3.3 1.23 "
                    + "c 0.96 -0.267 1.98 -0.399 3 -0.405 "
                    + "c 1.02 0.006 2.04 0.138 3 0.405 "
                    + "c 2.28 -1.552 3.285 -1.23 3.285 -1.23 "
                    + "c 0.645 1.653 0.24 2.873 0.12 3.176 "
                    + "c 0.765 0.84 1.23 1.91 1.23 3.22 "
                    + "c 0 4.61 -2.805 5.625 -5.475 5.92 "
                    + "c 0.42 0.36 0.81 1.096 0.81 2.22 "
                    + "c 0 1.606 -0.015 2.896 -0.015 3.286 "
                    + "c 0 0.315 0.21 0.69 0.825 0.57 "
                    + "C 20.565 22.092 24 17.592 24 12.297 "
                    + "c 0 -6.627 -5.373 -12 -12 -12 Z";

    /** Official Discord Clyde 24x24 silhouette with eye cutouts (EVEN_ODD fill, space-delimited). */
    static final String DISCORD_PATH_DATA =
            "M 20.317 4.3698 "
                    + "a 19.7913 19.7913 0 0 0 -4.8851 -1.5152 "
                    + "a 0.0741 0.0741 0 0 0 -0.0785 0.0371 "
                    + "c -0.211 0.3753 -0.4447 0.8648 -0.6083 1.2495 "
                    + "c -1.8447 -0.2762 -3.68 -0.2762 -5.4868 0 "
                    + "c -0.1636 -0.3933 -0.4058 -0.8742 -0.6177 -1.2495 "
                    + "a 0.077 0.077 0 0 0 -0.0785 -0.037 "
                    + "a 19.7363 19.7363 0 0 0 -4.8852 1.515 "
                    + "a 0.0699 0.0699 0 0 0 -0.0321 0.0277 "
                    + "C 0.5334 9.0458 -0.319 13.5799 0.0992 18.0578 "
                    + "a 0.0824 0.0824 0 0 0 0.0312 0.0561 "
                    + "c 2.0528 1.5076 4.0413 2.4228 5.9929 3.0294 "
                    + "a 0.0777 0.0777 0 0 0 0.0842 -0.0276 "
                    + "c 0.4616 -0.6304 0.8731 -1.2952 1.226 -1.9942 "
                    + "a 0.076 0.076 0 0 0 -0.0416 -0.1057 "
                    + "c -0.6528 -0.2476 -1.2743 -0.5495 -1.8722 -0.8923 "
                    + "a 0.077 0.077 0 0 1 -0.0076 -0.1277 "
                    + "c 0.1258 -0.0943 0.2517 -0.1923 0.3718 -0.2914 "
                    + "a 0.0743 0.0743 0 0 1 0.0776 -0.0105 "
                    + "c 3.9278 1.7933 8.18 1.7933 12.0614 0 "
                    + "a 0.0739 0.0739 0 0 1 0.0785 0.0095 "
                    + "c 0.1202 0.099 0.246 0.1981 0.3728 0.2924 "
                    + "a 0.077 0.077 0 0 1 -0.0066 0.1276 "
                    + "a 12.2986 12.2986 0 0 1 -1.873 0.8914 "
                    + "a 0.0766 0.0766 0 0 0 -0.0407 0.1067 "
                    + "c 0.3604 0.698 0.7719 1.3628 1.225 1.9932 "
                    + "a 0.076 0.076 0 0 0 0.0842 0.0286 "
                    + "c 1.961 -0.6067 3.9495 -1.5219 6.0023 -3.0294 "
                    + "a 0.077 0.077 0 0 0 0.0313 -0.0552 "
                    + "c 0.5004 -5.177 -0.8382 -9.6739 -3.5485 -13.6604 "
                    + "a 0.061 0.061 0 0 0 -0.0312 -0.0286 Z "
                    + "M 8.02 15.3312 "
                    + "c -1.1825 0 -2.1569 -1.0857 -2.1569 -2.419 "
                    + "c 0 -1.3332 0.9555 -2.4189 2.157 -2.4189 "
                    + "c 1.2108 0 2.1757 1.0952 2.1568 2.419 "
                    + "c 0 1.3332 -0.9555 2.4189 -2.1569 2.4189 Z "
                    + "M 15.9948 15.3312 "
                    + "c -1.1825 0 -2.1569 -1.0857 -2.1569 -2.419 "
                    + "c 0 -1.3332 0.9554 -2.4189 2.1569 -2.4189 "
                    + "c 1.2108 0 2.1757 1.0952 2.1568 2.419 "
                    + "c 0 1.3332 -0.946 2.4189 -2.1568 2.4189 Z";

    private LocketBrandIcons() {
    }

    static Drawable buildGitHubDrawable(int tintColor) {
        return new VectorPathDrawable(parseViewportPath(GITHUB_PATH_DATA), tintColor);
    }

    static Drawable buildDiscordDrawable(int tintColor) {
        return new VectorPathDrawable(parseViewportPath(DISCORD_PATH_DATA), tintColor);
    }

    /**
     * Aliases Hermes bookmark icon identifiers ({@code "bookmark-outline"} / {@code "bookmark-filled"})
     * onto Locket's bundled Material bookmark vector drawables with heart fallback if stripped.
     */
    public static String resolveVectorResourceName(ImageView view, String resourceName) {
        if (!"bookmark-outline".equals(resourceName) && !"bookmark-filled".equals(resourceName)) {
            return resourceName;
        }
        boolean hasUnfilled = hasDrawableResource(view, true);
        boolean hasFilled = hasDrawableResource(view, false);
        return resolveVectorResourceName(resourceName, hasUnfilled, hasFilled);
    }

    static String resolveVectorResourceName(String resourceName, boolean hasUnfilled, boolean hasFilled) {
        if ("bookmark-outline".equals(resourceName)) {
            return hasUnfilled ? "media3_icon_bookmark_unfilled" : "ic_heart";
        }
        if ("bookmark-filled".equals(resourceName)) {
            return hasFilled ? "media3_icon_bookmark_filled" : "ic_gold_heart";
        }
        return resourceName;
    }

    private static boolean hasDrawableResource(ImageView view, boolean unfilled) {
        Boolean cached = unfilled ? cachedHasBookmarkUnfilled : cachedHasBookmarkFilled;
        if (cached != null) {
            return cached.booleanValue();
        }
        Context ctx = view != null ? view.getContext() : null;
        Resources res = ctx != null ? ctx.getResources() : null;
        if (res == null) {
            return false;
        }
        String name = unfilled ? "media3_icon_bookmark_unfilled" : "media3_icon_bookmark_filled";
        boolean found = res.getIdentifier(name, "drawable", ctx.getPackageName()) != 0;
        if (unfilled) {
            cachedHasBookmarkUnfilled = Boolean.valueOf(found);
        } else {
            cachedHasBookmarkFilled = Boolean.valueOf(found);
        }
        return found;
    }

    /** Parses a space-delimited 24x24 SVG path string (M/m, L/l, C/c, A/a, Z/z) into a {@link Path}. */
    static Path parseViewportPath(String spec) {
        Path path = new Path();
        path.setFillType(Path.FillType.EVEN_ODD);
        if (spec == null || spec.isEmpty()) {
            return path;
        }
        String[] tokens = spec.trim().split("\\s+");
        int idx = 0;
        char cmd = 0;
        float curX = 0f;
        float curY = 0f;
        float startX = 0f;
        float startY = 0f;

        while (idx < tokens.length) {
            String tok = tokens[idx];
            if (tok.length() == 1 && Character.isLetter(tok.charAt(0))) {
                cmd = tok.charAt(0);
                idx++;
                if (cmd == 'Z' || cmd == 'z') {
                    path.close();
                    curX = startX;
                    curY = startY;
                    continue;
                }
            }
            switch (cmd) {
                case 'M': {
                    float x = Float.parseFloat(tokens[idx++]);
                    float y = Float.parseFloat(tokens[idx++]);
                    path.moveTo(x, y);
                    curX = x;
                    curY = y;
                    startX = x;
                    startY = y;
                    cmd = 'L';
                    break;
                }
                case 'm': {
                    float x = curX + Float.parseFloat(tokens[idx++]);
                    float y = curY + Float.parseFloat(tokens[idx++]);
                    path.moveTo(x, y);
                    curX = x;
                    curY = y;
                    startX = x;
                    startY = y;
                    cmd = 'l';
                    break;
                }
                case 'L': {
                    float x = Float.parseFloat(tokens[idx++]);
                    float y = Float.parseFloat(tokens[idx++]);
                    path.lineTo(x, y);
                    curX = x;
                    curY = y;
                    break;
                }
                case 'l': {
                    float x = curX + Float.parseFloat(tokens[idx++]);
                    float y = curY + Float.parseFloat(tokens[idx++]);
                    path.lineTo(x, y);
                    curX = x;
                    curY = y;
                    break;
                }
                case 'C': {
                    float x1 = Float.parseFloat(tokens[idx++]);
                    float y1 = Float.parseFloat(tokens[idx++]);
                    float x2 = Float.parseFloat(tokens[idx++]);
                    float y2 = Float.parseFloat(tokens[idx++]);
                    float x = Float.parseFloat(tokens[idx++]);
                    float y = Float.parseFloat(tokens[idx++]);
                    path.cubicTo(x1, y1, x2, y2, x, y);
                    curX = x;
                    curY = y;
                    break;
                }
                case 'c': {
                    float x1 = curX + Float.parseFloat(tokens[idx++]);
                    float y1 = curY + Float.parseFloat(tokens[idx++]);
                    float x2 = curX + Float.parseFloat(tokens[idx++]);
                    float y2 = curY + Float.parseFloat(tokens[idx++]);
                    float x = curX + Float.parseFloat(tokens[idx++]);
                    float y = curY + Float.parseFloat(tokens[idx++]);
                    path.cubicTo(x1, y1, x2, y2, x, y);
                    curX = x;
                    curY = y;
                    break;
                }
                case 'A':
                case 'a': {
                    float rx = Float.parseFloat(tokens[idx++]);
                    float ry = Float.parseFloat(tokens[idx++]);
                    float xAxisRot = Float.parseFloat(tokens[idx++]);
                    boolean largeArc = Float.parseFloat(tokens[idx++]) != 0f;
                    boolean sweep = Float.parseFloat(tokens[idx++]) != 0f;
                    float nx = Float.parseFloat(tokens[idx++]);
                    float ny = Float.parseFloat(tokens[idx++]);
                    if (cmd == 'a') {
                        nx += curX;
                        ny += curY;
                    }
                    appendSvgArc(path, curX, curY, nx, ny, rx, ry, xAxisRot, largeArc, sweep);
                    curX = nx;
                    curY = ny;
                    break;
                }
                default:
                    idx++;
                    break;
            }
        }
        return path;
    }

    /** Converts an SVG endpoint-parameterized arc into cubic Bezier segments per W3C SVG 1.1 F.6.5. */
    private static void appendSvgArc(
            Path out,
            float x0,
            float y0,
            float x1,
            float y1,
            float rxIn,
            float ryIn,
            float angleDeg,
            boolean largeArcFlag,
            boolean sweepFlag
    ) {
        if (x0 == x1 && y0 == y1) {
            return;
        }
        double rx = Math.abs(rxIn);
        double ry = Math.abs(ryIn);
        if (rx == 0.0 || ry == 0.0) {
            out.lineTo(x1, y1);
            return;
        }

        double phi = Math.toRadians(angleDeg % 360.0);
        double cosPhi = Math.cos(phi);
        double sinPhi = Math.sin(phi);

        double dx2 = (x0 - x1) / 2.0;
        double dy2 = (y0 - y1) / 2.0;
        double x1p = cosPhi * dx2 + sinPhi * dy2;
        double y1p = -sinPhi * dx2 + cosPhi * dy2;

        double rxSq = rx * rx;
        double rySq = ry * ry;
        double x1pSq = x1p * x1p;
        double y1pSq = y1p * y1p;

        double radiiCheck = x1pSq / rxSq + y1pSq / rySq;
        if (radiiCheck > 1.0) {
            double scale = Math.sqrt(radiiCheck);
            rx *= scale;
            ry *= scale;
            rxSq = rx * rx;
            rySq = ry * ry;
        }

        double sign = (largeArcFlag == sweepFlag) ? -1.0 : 1.0;
        double sq = ((rxSq * rySq) - (rxSq * y1pSq) - (rySq * x1pSq))
                / ((rxSq * y1pSq) + (rySq * x1pSq));
        double coef = sign * Math.sqrt(Math.max(0.0, sq));
        double cxp = coef * ((rx * y1p) / ry);
        double cyp = coef * (-(ry * x1p) / rx);

        double cx = cosPhi * cxp - sinPhi * cyp + (x0 + x1) / 2.0;
        double cy = sinPhi * cxp + cosPhi * cyp + (y0 + y1) / 2.0;

        double ux = (x1p - cxp) / rx;
        double uy = (y1p - cyp) / ry;
        double vx = (-x1p - cxp) / rx;
        double vy = (-y1p - cyp) / ry;

        double theta1 = vectorAngle(1.0, 0.0, ux, uy);
        double dTheta = vectorAngle(ux, uy, vx, vy);
        if (!sweepFlag && dTheta > 0.0) {
            dTheta -= 2.0 * Math.PI;
        } else if (sweepFlag && dTheta < 0.0) {
            dTheta += 2.0 * Math.PI;
        }

        int segments = Math.max(1, (int) Math.ceil(Math.abs(dTheta) / (Math.PI / 2.0)));
        double delta = dTheta / segments;
        double alpha = (4.0 / 3.0) * Math.tan(delta / 4.0);

        double curTheta = theta1;
        for (int i = 0; i < segments; i++) {
            double nextTheta = curTheta + delta;
            double cosT1 = Math.cos(curTheta);
            double sinT1 = Math.sin(curTheta);
            double cosT2 = Math.cos(nextTheta);
            double sinT2 = Math.sin(nextTheta);

            double ep1x = rx * (cosT1 - alpha * sinT1);
            double ep1y = ry * (sinT1 + alpha * cosT1);
            double ep2x = rx * (cosT2 + alpha * sinT2);
            double ep2y = ry * (sinT2 - alpha * cosT2);
            double epx = rx * cosT2;
            double epy = ry * sinT2;

            float c1x = (float) (cx + cosPhi * ep1x - sinPhi * ep1y);
            float c1y = (float) (cy + sinPhi * ep1x + cosPhi * ep1y);
            float c2x = (float) (cx + cosPhi * ep2x - sinPhi * ep2y);
            float c2y = (float) (cy + sinPhi * ep2x + cosPhi * ep2y);
            float ex = (float) (cx + cosPhi * epx - sinPhi * epy);
            float ey = (float) (cy + sinPhi * epx + cosPhi * epy);

            out.cubicTo(c1x, c1y, c2x, c2y, ex, ey);
            curTheta = nextTheta;
        }
    }

    private static double vectorAngle(double ux, double uy, double vx, double vy) {
        double dot = ux * vx + uy * vy;
        double len = Math.sqrt((ux * ux + uy * uy) * (vx * vx + vy * vy));
        double cos = Math.max(-1.0, Math.min(1.0, dot / len));
        double angle = Math.acos(cos);
        return (ux * vy - uy * vx) < 0.0 ? -angle : angle;
    }

    private static final class VectorPathDrawable extends Drawable {
        private final Path sourcePath;
        private final Path scaledPath = new Path();
        private final Matrix scaleMatrix = new Matrix();
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);

        VectorPathDrawable(Path sourcePath, int tintColor) {
            this.sourcePath = sourcePath;
            this.scaledPath.setFillType(Path.FillType.EVEN_ODD);
            this.paint.setStyle(Paint.Style.FILL);
            this.paint.setColor(0xFFFFFFFF);
            this.paint.setColorFilter(new PorterDuffColorFilter(tintColor, PorterDuff.Mode.SRC_IN));
        }

        @Override
        protected void onBoundsChange(Rect bounds) {
            super.onBoundsChange(bounds);
            scaledPath.reset();
            scaledPath.setFillType(Path.FillType.EVEN_ODD);
            if (bounds == null || bounds.width() <= 0 || bounds.height() <= 0) {
                return;
            }
            float sx = bounds.width() / VIEWPORT_SIZE;
            float sy = bounds.height() / VIEWPORT_SIZE;
            float scale = Math.min(sx, sy);
            float dx = bounds.left + (bounds.width() - VIEWPORT_SIZE * scale) * 0.5f;
            float dy = bounds.top + (bounds.height() - VIEWPORT_SIZE * scale) * 0.5f;
            scaleMatrix.reset();
            scaleMatrix.postScale(scale, scale);
            scaleMatrix.postTranslate(dx, dy);
            sourcePath.transform(scaleMatrix, scaledPath);
        }

        @Override
        public void draw(Canvas canvas) {
            canvas.drawPath(scaledPath, paint);
        }

        @Override
        public void setAlpha(int alpha) {
            paint.setAlpha(alpha);
            invalidateSelf();
        }

        @Override
        public void setColorFilter(ColorFilter colorFilter) {
            paint.setColorFilter(colorFilter);
            invalidateSelf();
        }

        @Override
        @SuppressWarnings("deprecation")
        public int getOpacity() {
            return PixelFormat.TRANSLUCENT;
        }
    }
}
