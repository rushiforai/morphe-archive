package app.saketh.extension.theme;

import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.view.View;
import android.view.ViewGroup;

public final class ThemeArtwork {
    public enum Tab { FEATURED, EXPLORE, LIBRARY, WRITING, PROFILE }

    private ThemeArtwork() {}

    public static Drawable page(CommunityTheme theme, boolean dark) {
        return new PageDrawable(theme, theme.palette(dark), null);
    }

    static Drawable chrome(CommunityTheme theme, boolean dark, View overlay) {
        return new PageDrawable(theme, theme.palette(dark), overlay);
    }

    static CommunityTheme.Palette pagePalette(Drawable drawable) {
        return drawable instanceof PageDrawable ? ((PageDrawable) drawable).palette : null;
    }

    public static Drawable icon(CommunityTheme theme, Tab tab, int color, int sizePx) {
        return new TabDrawable(theme, tab, color, sizePx);
    }

    private abstract static class ArtworkDrawable extends Drawable {
        final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final int colorAlpha;
        private int alpha = 255;

        ArtworkDrawable(int color) {
            paint.setColor(color);
            colorAlpha = color >>> 24;
        }

        @Override public final int getAlpha() { return alpha; }

        @Override public void setAlpha(int alpha) {
            if (this.alpha == alpha) return;
            this.alpha = alpha;
            paint.setAlpha(colorAlpha * alpha / 255);
            invalidateSelf();
        }

        @Override public final ColorFilter getColorFilter() { return paint.getColorFilter(); }

        @Override public void setColorFilter(ColorFilter filter) {
            if (paint.getColorFilter() == filter) return;
            paint.setColorFilter(filter);
            invalidateSelf();
        }

        @Override @SuppressWarnings("deprecation")
        public final int getOpacity() {
            return alpha == 0 ? PixelFormat.TRANSPARENT : PixelFormat.TRANSLUCENT;
        }
    }

    private static final class PageDrawable extends ArtworkDrawable {
        final CommunityTheme.Palette palette;
        private final View overlay;
        private final Path ornament;
        private final Paint ink = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final int inkAlpha;

        PageDrawable(CommunityTheme theme, CommunityTheme.Palette palette, View overlay) {
            super(palette.background);
            this.palette = palette;
            this.overlay = overlay;
            ornament = new Path();
            switch (theme) {
                case PARCHMENT: bookplate(ornament); break;
                case MIDNIGHT: constellation(ornament); break;
                case MOSS: fern(ornament); break;
                case CATPPUCCIN:
                    ornament.moveTo(19, 56);
                    ornament.lineTo(19, 28);
                    ornament.quadTo(19, 17, 30, 17);
                    ornament.lineTo(92, 17);
                    ornament.moveTo(35, 43);
                    ornament.cubicTo(35, 30, 65, 30, 65, 43);
                    ornament.cubicTo(65, 55, 44, 56, 44, 46);
                    ornament.cubicTo(44, 41, 57, 41, 57, 46);
                    break;
            }
            ink.setColor(0x28000000 | (palette.accent & 0x00ffffff));
            inkAlpha = ink.getAlpha();
            ink.setStyle(Paint.Style.STROKE);
            ink.setStrokeWidth(1.4f);
            ink.setStrokeCap(Paint.Cap.ROUND);
            ink.setStrokeJoin(Paint.Join.ROUND);
        }

        @Override public void draw(Canvas canvas) {
            Rect bounds = getBounds();
            if (bounds.isEmpty() || getAlpha() == 0) return;
            canvas.drawRect(bounds, paint);
            if (overlay == null) {
                drawOrnaments(canvas, bounds.left, bounds.top, bounds.width(), bounds.height());
                return;
            }
            // Opaque reader chrome covers the page. Draw the same artwork through its visible slice.
            if (!(overlay.getParent() instanceof ViewGroup)) return;
            View page = ((ViewGroup) overlay.getParent()).getChildAt(0);
            if (page == null || page == overlay || pagePalette(page.getBackground()) != palette) return;
            int saved = canvas.save();
            canvas.clipRect(bounds);
            drawOrnaments(canvas, bounds.left + page.getLeft() - overlay.getLeft(),
                    bounds.top + page.getTop() - overlay.getTop(), page.getWidth(), page.getHeight());
            canvas.restoreToCount(saved);
        }

        private void drawOrnaments(Canvas canvas, int left, int top, int width, int height) {
            if (width <= 0 || height <= 0) return;
            // Fit both ornaments inside the viewport, including short previews and landscape.
            float scale = Math.min(width / 360f, height / 180f);
            drawCorner(canvas, left, top, scale);
            drawCorner(canvas, left + width, top + height, -scale);
        }

        private void drawCorner(Canvas canvas, int x, int y, float scale) {
            int saved = canvas.save();
            canvas.translate(x, y);
            canvas.scale(scale, scale);
            canvas.drawPath(ornament, ink);
            canvas.restoreToCount(saved);
        }

        @Override public void setAlpha(int alpha) {
            ink.setAlpha(inkAlpha * alpha / 255);
            super.setAlpha(alpha);
        }

        @Override public void setColorFilter(ColorFilter filter) {
            ink.setColorFilter(filter);
            super.setColorFilter(filter);
        }
    }

    private static final class TabDrawable extends ArtworkDrawable {
        private final Path glyph = new Path();
        private final int sizePx;

        TabDrawable(CommunityTheme theme, Tab tab, int color, int sizePx) {
            super(color);
            this.sizePx = sizePx;
            if (theme == CommunityTheme.CATPPUCCIN) catppuccin(glyph, tab);
            else {
                switch (tab) {
                    case FEATURED: featured(glyph, theme); break;
                    case EXPLORE: explore(glyph, theme); break;
                    case LIBRARY: library(glyph, theme); break;
                    case WRITING: writing(glyph, theme); break;
                    case PROFILE: profile(glyph, theme); break;
                }
            }
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(theme == CommunityTheme.MOSS ? 1.85f : 1.65f);
            if (theme == CommunityTheme.PARCHMENT) {
                paint.setStrokeCap(Paint.Cap.SQUARE);
                paint.setStrokeMiter(2);
            } else {
                paint.setStrokeCap(Paint.Cap.ROUND);
                paint.setStrokeJoin(Paint.Join.ROUND);
            }
        }

        @Override public int getIntrinsicWidth() { return sizePx; }
        @Override public int getIntrinsicHeight() { return sizePx; }

        @Override public void draw(Canvas canvas) {
            Rect bounds = getBounds();
            if (bounds.isEmpty() || getAlpha() == 0) return;
            float side = Math.min(bounds.width(), bounds.height());
            float scale = side / 24f;
            int saved = canvas.save();
            canvas.translate(bounds.exactCenterX() - side / 2, bounds.exactCenterY() - side / 2);
            canvas.scale(scale, scale);
            canvas.drawPath(glyph, paint);
            canvas.restoreToCount(saved);
        }
    }

    private static void catppuccin(Path p, Tab tab) {
        switch (tab) {
            case FEATURED:
                p.moveTo(5, 10);
                p.lineTo(17, 10);
                p.lineTo(17, 14.5f);
                p.quadTo(17, 19, 11, 19);
                p.quadTo(5, 19, 5, 14.5f);
                p.close();
                p.moveTo(17, 11);
                p.cubicTo(23, 10, 22, 16, 17, 16);
                p.moveTo(9, 7);
                p.quadTo(7, 5.5f, 9, 3.5f);
                p.moveTo(13, 7);
                p.quadTo(11, 5.5f, 13, 3.5f);
                break;
            case EXPLORE:
                p.addCircle(12, 12, 8.5f, Path.Direction.CW);
                p.moveTo(16.5f, 7.5f);
                p.quadTo(14.5f, 14.5f, 7.5f, 16.5f);
                p.quadTo(9.5f, 9.5f, 16.5f, 7.5f);
                p.close();
                break;
            case LIBRARY:
                p.addRoundRect(4, 4.5f, 10, 19.5f, 1.5f, 1.5f, Path.Direction.CW);
                p.addRoundRect(10, 6.5f, 15, 19.5f, 1, 1, Path.Direction.CW);
                p.moveTo(15, 9);
                p.lineTo(18.5f, 8);
                p.lineTo(22, 18);
                p.lineTo(18, 19.5f);
                p.close();
                break;
            case WRITING:
                p.moveTo(5, 18.5f);
                p.cubicTo(6, 10, 12, 5, 20, 4);
                p.cubicTo(19, 12, 14, 18, 5, 18.5f);
                p.moveTo(3.5f, 21);
                p.lineTo(14, 11);
                break;
            case PROFILE:
                p.moveTo(5, 11);
                p.lineTo(5, 5);
                p.lineTo(9, 8);
                p.quadTo(12, 7, 15, 8);
                p.lineTo(19, 5);
                p.lineTo(19, 11);
                p.cubicTo(23, 20, 1, 20, 5, 11);
                p.close();
                p.moveTo(9, 13);
                p.lineTo(9.2f, 13);
                p.moveTo(14.8f, 13);
                p.lineTo(15, 13);
                break;
        }
    }

    private static void bookplate(Path path) {
        path.moveTo(15, 64);
        path.lineTo(15, 31);
        path.quadTo(15, 15, 31, 15);
        path.lineTo(91, 15);
        path.moveTo(22, 45);
        path.lineTo(22, 32);
        path.quadTo(22, 22, 32, 22);
        path.lineTo(65, 22);
        path.moveTo(27, 27);
        path.cubicTo(44, 27, 47, 42, 37, 42);
        path.cubicTo(32, 42, 32, 36, 36, 36);
        path.moveTo(97, 15);
        path.lineTo(102, 11);
        path.lineTo(107, 15);
        path.lineTo(102, 19);
        path.close();
    }

    private static void constellation(Path path) {
        path.moveTo(17, 48);
        path.lineTo(37, 28);
        path.lineTo(65, 37);
        path.lineTo(88, 18);
        path.addCircle(17, 48, 1.7f, Path.Direction.CW);
        path.addCircle(37, 28, 1.7f, Path.Direction.CW);
        path.addCircle(65, 37, 1.7f, Path.Direction.CW);
        path.addCircle(88, 18, 1.7f, Path.Direction.CW);
        path.moveTo(103, 30);
        path.lineTo(103, 42);
        path.moveTo(97, 36);
        path.lineTo(109, 36);
        path.addCircle(36, 54, 0.8f, Path.Direction.CW);
        path.addCircle(70, 13, 0.8f, Path.Direction.CW);
    }

    private static void fern(Path path) {
        path.moveTo(15, 66);
        path.quadTo(20, 55, 31, 47);
        path.quadTo(42, 37, 53, 32);
        path.quadTo(74, 19, 106, 14);
        path.moveTo(31, 47);
        path.quadTo(16, 43, 18, 29);
        path.quadTo(32, 33, 31, 47);
        path.quadTo(42, 44, 51, 50);
        path.quadTo(40, 57, 31, 47);
        path.moveTo(53, 32);
        path.quadTo(38, 28, 42, 13);
        path.quadTo(55, 20, 53, 32);
        path.quadTo(65, 27, 76, 33);
        path.quadTo(66, 42, 53, 32);
        path.moveTo(77, 21);
        path.quadTo(65, 18, 68, 9);
        path.quadTo(78, 12, 77, 21);
    }

    private static void featured(Path path, CommunityTheme theme) {
        switch (theme) {
            case PARCHMENT:
                path.moveTo(5.5f, 4);
                path.lineTo(18.5f, 4);
                path.lineTo(18.5f, 20);
                path.lineTo(12, 16);
                path.lineTo(5.5f, 20);
                path.close();
                path.moveTo(12, 7);
                path.lineTo(14.5f, 10);
                path.lineTo(12, 13);
                path.lineTo(9.5f, 10);
                path.close();
                break;
            case MIDNIGHT:
                path.moveTo(11, 3.5f);
                path.quadTo(12.5f, 10.5f, 19.5f, 12);
                path.quadTo(12.5f, 13.5f, 11, 20.5f);
                path.quadTo(9.5f, 13.5f, 2.5f, 12);
                path.quadTo(9.5f, 10.5f, 11, 3.5f);
                path.close();
                path.addCircle(19.5f, 5, 0.7f, Path.Direction.CW);
                break;
            case MOSS:
                path.moveTo(12, 7.5f);
                path.cubicTo(13, 1, 20.5f, 4.5f, 16.5f, 12);
                path.cubicTo(23, 13, 19.5f, 20.5f, 12, 16.5f);
                path.cubicTo(11, 23, 3.5f, 19.5f, 7.5f, 12);
                path.cubicTo(1, 11, 4.5f, 3.5f, 12, 7.5f);
                path.close();
                path.addCircle(12, 12, 0.7f, Path.Direction.CW);
                break;
        }
    }

    private static void explore(Path path, CommunityTheme theme) {
        if (theme == CommunityTheme.MIDNIGHT) {
            path.addArc(4, 4, 20, 20, 13, 154);
            path.addArc(4, 4, 20, 20, 193, 154);
        } else {
            path.addCircle(12, 12, 8.25f, Path.Direction.CW);
        }
        path.moveTo(16, 8);
        if (theme == CommunityTheme.MOSS) {
            path.quadTo(16.5f, 16.5f, 8, 16);
            path.quadTo(7.5f, 7.5f, 16, 8);
            path.close();
            return;
        }
        path.lineTo(14, 14);
        path.lineTo(8, 16);
        path.lineTo(10, 10);
        path.close();
        if (theme == CommunityTheme.PARCHMENT) {
            path.moveTo(10, 10);
            path.lineTo(14, 14);
        }
    }

    private static void library(Path path, CommunityTheme theme) {
        switch (theme) {
            case PARCHMENT:
                path.moveTo(12, 7);
                path.lineTo(8, 5);
                path.lineTo(3.5f, 5);
                path.lineTo(3.5f, 18);
                path.lineTo(8, 18);
                path.lineTo(12, 20);
                path.lineTo(16, 18);
                path.lineTo(20.5f, 18);
                path.lineTo(20.5f, 5);
                path.lineTo(16, 5);
                path.close();
                path.moveTo(12, 7);
                path.lineTo(12, 20);
                break;
            case MIDNIGHT:
                path.addRect(4, 4.5f, 10, 19.5f, Path.Direction.CW);
                path.moveTo(4, 9);
                path.lineTo(10, 9);
                path.moveTo(12.5f, 7);
                path.lineTo(17, 5.5f);
                path.lineTo(21, 18);
                path.lineTo(16.5f, 19.5f);
                path.close();
                break;
            case MOSS:
                path.addRoundRect(4.5f, 4, 19.5f, 20, 2, 2, Path.Direction.CW);
                path.moveTo(8, 4);
                path.lineTo(8, 20);
                path.moveTo(16, 8.5f);
                path.quadTo(17, 15, 11.5f, 15.5f);
                path.quadTo(10, 10, 16, 8.5f);
                path.close();
                break;
        }
    }

    private static void writing(Path path, CommunityTheme theme) {
        switch (theme) {
            case PARCHMENT:
                path.moveTo(4, 20);
                path.lineTo(6.5f, 10);
                path.lineTo(13.5f, 8);
                path.lineTo(17, 11.5f);
                path.lineTo(15, 18);
                path.close();
                path.moveTo(13.5f, 8);
                path.lineTo(15.5f, 4.5f);
                path.lineTo(20, 9);
                path.lineTo(17, 11.5f);
                path.moveTo(4, 20);
                path.lineTo(10.3f, 13.7f);
                path.addCircle(11.3f, 12.7f, 1, Path.Direction.CW);
                break;
            case MIDNIGHT:
                path.moveTo(4.5f, 19.5f);
                path.lineTo(6, 14);
                path.lineTo(15.8f, 4.2f);
                path.quadTo(17.2f, 2.8f, 18.7f, 4.2f);
                path.lineTo(19.8f, 5.3f);
                path.quadTo(21.2f, 6.8f, 19.8f, 8.2f);
                path.lineTo(10, 18);
                path.close();
                path.moveTo(14.8f, 5.2f);
                path.lineTo(18.8f, 9.2f);
                path.moveTo(6, 14);
                path.lineTo(10, 18);
                break;
            case MOSS:
                path.moveTo(4.5f, 20);
                path.quadTo(8.5f, 14.5f, 15.5f, 9.5f);
                path.moveTo(7.5f, 16.5f);
                path.cubicTo(7.5f, 8, 13, 4.2f, 20, 4.5f);
                path.cubicTo(19, 12, 15, 17.5f, 7.5f, 16.5f);
                path.close();
                path.moveTo(11.5f, 12.6f);
                path.lineTo(11.5f, 9.5f);
                break;
        }
    }

    private static void profile(Path path, CommunityTheme theme) {
        switch (theme) {
            case PARCHMENT:
                path.addRect(3.75f, 4.5f, 20.25f, 19.5f, Path.Direction.CW);
                path.addCircle(12, 9.5f, 2.25f, Path.Direction.CW);
                path.moveTo(7.5f, 16.5f);
                path.quadTo(12, 12, 16.5f, 16.5f);
                break;
            case MIDNIGHT:
                path.addCircle(12, 12, 8.5f, Path.Direction.CW);
                path.addCircle(12, 9, 2.4f, Path.Direction.CW);
                path.moveTo(7.8f, 16.5f);
                path.quadTo(12, 11.5f, 16.2f, 16.5f);
                break;
            case MOSS:
                path.addCircle(12, 7.7f, 3.3f, Path.Direction.CW);
                path.moveTo(4.8f, 20);
                path.cubicTo(5.4f, 16.3f, 8.2f, 14.2f, 12, 14.2f);
                path.cubicTo(15.8f, 14.2f, 18.6f, 16.3f, 19.2f, 20);
                break;
        }
    }
}
