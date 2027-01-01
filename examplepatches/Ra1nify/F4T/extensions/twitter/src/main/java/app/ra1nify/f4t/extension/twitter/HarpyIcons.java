package app.ra1nify.f4t.extension.twitter;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.view.View;
import android.widget.ImageView;

/** Canvas-drawn monochrome icons. */
final class HarpyIcons {

    /** Drawn icons from the replacement plan (P0/P1), plus general extras. */
    enum Icon {
        // Navigation and shell icons
        BAR_CHART,
        MENU,
        HOME,
        PHOTO,
        SEARCH,
        SETTINGS,
        PERSON,
        LIST_BULLET,
        FEATHER,
        REFRESH,
        FILTER,
        FILTER_FILLED,

        // Tweet action icons
        REPLY,
        REPLY_ALL,
        BUBBLE_LEFT,
        REPEAT,
        HEART,
        HEART_SOLID,
        EYE,

        // Profile, media, and menu icons
        GRID_2X2,
        SPLIT_1X2,
        PLAY,
        GIF,
        OPEN_EXTERNAL,
        SHARE,

        // General icons
        ELLIPSIS_VERTICAL,
        BACK_CHEVRON,
        BOOKMARK,

        // Additional icons
        CLOSE,
        DOWNLOAD,
        COPY,
        CHECK,
        VERIFIED,
        PIN,
        PLUS,
        INFO,
        SUN,
        MOON,
        LINK,
        PAUSE,
        VOLUME_ON,
        VOLUME_OFF,
        FULLSCREEN,
        FULLSCREEN_EXIT,
        VIDEO_SETTINGS,
        REPLAY,
        SEEK_BACK,
        SEEK_FWD,
        SEND,
        EYE_SLASH,
        LOCK,
        CALENDAR,
        MAP_PIN,
        TRANSLATE,
        PALETTE,
        LAYOUT,
        SLIDERS,
        TEXTFORMAT,
        TEXTFORMAT_SIZE,
        CROP,
        PLAY_CIRCLE,
        FOLDER,
        GAUGE,
        HISTORY,
        PERSON_2,
        CHEVRON_DOWN,
        ARROW_UP,
        COMPACT,
        SHIELD,
        DELETE,
        EDIT,
        CLOCK,
        RECT,
        RECT_DOCK,
        TRENDING_UP,
        CHEVRONS_UP,
        LOGOUT,
        PHONE,
        VIDEO,
        KEY
    }

    private HarpyIcons() { }

    /** 24dp in px. */
    static int defaultSizePx(Context context) {
        if (context == null) return 24;
        float density = context.getResources().getDisplayMetrics().density;
        return Math.max(1, Math.round(24f * density));
    }

    /** Square ImageView with the drawable set; caller sets LayoutParams. */
    static ImageView create(Context context, Icon icon, int sizePx, int color) {
        int size = sizePx > 0 ? sizePx : defaultSizePx(context);
        ImageView view = new ImageView(context);
        view.setImageDrawable(new IconDrawable(icon, color, size));
        view.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
        return view;
    }

    /** Re-tints an icon view created above; no-op for other drawables/views. */
    static void setColor(ImageView view, int color) {
        if (view == null) return;
        Drawable drawable = view.getDrawable();
        if (drawable instanceof IconDrawable) {
            ((IconDrawable) drawable).setIconColor(color);
        }
    }

    /** Updates an existing icon view. */
    static void setIcon(ImageView view, Icon icon, int sizePx, int color) {
        if (view == null || icon == null) return;
        int size = sizePx > 0 ? sizePx : defaultSizePx(view.getContext());
        Drawable drawable = view.getDrawable();
        if (drawable instanceof IconDrawable) {
            IconDrawable iconDrawable = (IconDrawable) drawable;
            iconDrawable.icon = icon;
            iconDrawable.color = color;
            iconDrawable.sizePx = size;
            iconDrawable.invalidateSelf();
        } else {
            view.setImageDrawable(new IconDrawable(icon, color, size));
        }
        view.requestLayout();
    }

    /** Drawable form for custom containers such as the media badge. */
    static Drawable drawable(Context context, Icon icon, int sizePx, int color) {
        int size = sizePx > 0 ? sizePx : defaultSizePx(context);
        return new IconDrawable(icon, color, size);
    }

    private static final class IconDrawable extends Drawable {

        private Icon icon;
        private int color;
        private int sizePx;
        private int alpha = 255;
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path drawPath = new Path();

        IconDrawable(Icon icon, int color, int sizePx) {
            this.icon = icon;
            this.color = color;
            this.sizePx = sizePx;
        }

        void setIconColor(int newColor) {
            if (color != newColor) {
                color = newColor;
                invalidateSelf();
            }
        }

        @Override
        public void draw(Canvas canvas) {
            Rect bounds = getBounds();
            if (bounds.isEmpty() || icon == null) return;
            float scale = Math.min(bounds.width(), bounds.height()) / 24f;
            if (scale <= 0f) return;

            canvas.save();
            canvas.translate(bounds.left + (bounds.width() - 24f * scale) / 2f,
                    bounds.top + (bounds.height() - 24f * scale) / 2f);
            canvas.scale(scale, scale);
            if (isDirectional(icon) && shouldMirror()) {
                canvas.translate(24f, 0f);
                canvas.scale(-1f, 1f);
            }
            configurePaint();

            Path path = drawPath;
            path.reset();
            switch (icon) {
                case BAR_CHART:
                    path.moveTo(4f, 7f);
                    path.lineTo(15f, 7f);
                    path.moveTo(4f, 12f);
                    path.lineTo(20f, 12f);
                    path.moveTo(4f, 17f);
                    path.lineTo(11f, 17f);
                    stroke(canvas, path);
                    break;
                case MENU:
                    path.moveTo(4f, 6f);
                    path.lineTo(20f, 6f);
                    path.moveTo(4f, 12f);
                    path.lineTo(20f, 12f);
                    path.moveTo(4f, 18f);
                    path.lineTo(20f, 18f);
                    stroke(canvas, path);
                    break;
                case HOME:
                    path.moveTo(3f, 11f);
                    path.lineTo(12f, 3f);
                    path.lineTo(21f, 11f);
                    path.moveTo(5f, 10f);
                    path.lineTo(5f, 20f);
                    path.lineTo(19f, 20f);
                    path.lineTo(19f, 10f);
                    path.moveTo(10f, 20f);
                    path.lineTo(10f, 15f);
                    path.lineTo(14f, 15f);
                    path.lineTo(14f, 20f);
                    stroke(canvas, path);
                    break;
                case PHOTO:
                    path.addRoundRect(new RectF(3f, 5f, 21f, 19f), 2f, 2f,
                            Path.Direction.CW);
                    stroke(canvas, path);
                    fillCircle(canvas, 8.5f, 9.5f, 1.5f);
                    paint.setStyle(Paint.Style.STROKE);
                    path.reset();
                    path.moveTo(4f, 17f);
                    path.lineTo(10f, 12f);
                    path.lineTo(14f, 15f);
                    path.lineTo(17f, 12f);
                    path.lineTo(20f, 17f);
                    stroke(canvas, path);
                    break;
                case SEARCH:
                    path.addCircle(10.5f, 10.5f, 6.5f, Path.Direction.CW);
                    path.moveTo(15.2f, 15.2f);
                    path.lineTo(20.5f, 20.5f);
                    stroke(canvas, path);
                    break;
                case SETTINGS:
                    path.setFillType(Path.FillType.EVEN_ODD);
                    path.addPath(gearPath());
                    path.addCircle(12f, 12f, 3.3f, Path.Direction.CCW);
                    fill(canvas, path);
                    path.setFillType(Path.FillType.WINDING);
                    break;
                case PERSON:
                    path.addCircle(12f, 8f, 4f, Path.Direction.CW);
                    path.moveTo(4f, 20f);
                    path.quadTo(12f, 14f, 20f, 20f);
                    stroke(canvas, path);
                    break;
                case LIST_BULLET:
                    fillCircle(canvas, 4f, 7f, 1.3f);
                    fillCircle(canvas, 4f, 12f, 1.3f);
                    fillCircle(canvas, 4f, 17f, 1.3f);
                    paint.setStyle(Paint.Style.STROKE);
                    path.moveTo(8f, 7f);
                    path.lineTo(20f, 7f);
                    path.moveTo(8f, 12f);
                    path.lineTo(20f, 12f);
                    path.moveTo(8f, 17f);
                    path.lineTo(20f, 17f);
                    stroke(canvas, path);
                    break;
                case FEATHER:
                    path.moveTo(20.24f, 12.24f);
                    path.cubicTo(20f, 6f, 16f, 3.75f, 11.75f, 3.75f);
                    path.lineTo(5f, 10.5f);
                    path.lineTo(5f, 19f);
                    path.lineTo(13.5f, 19f);
                    path.close();
                    path.moveTo(16f, 8f);
                    path.lineTo(2f, 22f);
                    path.moveTo(9f, 15f);
                    path.lineTo(17.5f, 15f);
                    stroke(canvas, path);
                    break;
                case REFRESH:
                    path.addArc(new RectF(4.5f, 4.5f, 19.5f, 19.5f), 10f, 300f);
                    path.moveTo(13.3f, 6.1f);
                    path.lineTo(16.8f, 6.25f);
                    path.lineTo(16f, 2.8f);
                    stroke(canvas, path);
                    break;
                case FILTER:
                    stroke(canvas, funnelPath());
                    break;
                case FILTER_FILLED:
                    fill(canvas, funnelPath());
                    break;
                case REPLY:
                    path.moveTo(8.5f, 7.5f);
                    path.lineTo(3.5f, 12f);
                    path.lineTo(8.5f, 16.5f);
                    path.moveTo(4f, 12f);
                    path.lineTo(13f, 12f);
                    path.cubicTo(17.5f, 12f, 20.5f, 15f, 20.5f, 19.5f);
                    stroke(canvas, path);
                    break;
                case REPLY_ALL:
                    path.moveTo(7.5f, 7.5f);
                    path.lineTo(2.5f, 12f);
                    path.lineTo(7.5f, 16.5f);
                    path.moveTo(12.5f, 7.5f);
                    path.lineTo(7.5f, 12f);
                    path.lineTo(12.5f, 16.5f);
                    path.moveTo(3f, 12f);
                    path.lineTo(14f, 12f);
                    path.cubicTo(18f, 12f, 20.5f, 15f, 20.5f, 19.5f);
                    stroke(canvas, path);
                    break;
                case BUBBLE_LEFT:
                    path.moveTo(6f, 5f);
                    path.lineTo(18f, 5f);
                    path.quadTo(21f, 5f, 21f, 8f);
                    path.lineTo(21f, 14f);
                    path.quadTo(21f, 17f, 18f, 17f);
                    path.lineTo(10.5f, 17f);
                    path.lineTo(4.5f, 20f);
                    path.lineTo(7f, 17f);
                    path.lineTo(6f, 17f);
                    path.quadTo(3f, 17f, 3f, 14f);
                    path.lineTo(3f, 8f);
                    path.quadTo(3f, 5f, 6f, 5f);
                    path.close();
                    stroke(canvas, path);
                    break;
                case REPEAT:
                    path.moveTo(4.5f, 10f);
                    path.lineTo(4.5f, 7f);
                    path.lineTo(18.5f, 7f);
                    path.moveTo(15.2f, 3.9f);
                    path.lineTo(19f, 7f);
                    path.lineTo(15.2f, 10.1f);
                    path.moveTo(19.5f, 14f);
                    path.lineTo(19.5f, 17f);
                    path.lineTo(5.5f, 17f);
                    path.moveTo(8.8f, 13.9f);
                    path.lineTo(5f, 17f);
                    path.lineTo(8.8f, 20.1f);
                    stroke(canvas, path);
                    break;
                case HEART:
                    stroke(canvas, heartPath());
                    break;
                case HEART_SOLID:
                    fill(canvas, heartPath());
                    break;
                case EYE:
                    path.moveTo(2.5f, 12f);
                    path.quadTo(12f, 4.5f, 21.5f, 12f);
                    path.quadTo(12f, 19.5f, 2.5f, 12f);
                    stroke(canvas, path);
                    fillCircle(canvas, 12f, 12f, 3f);
                    break;
                case GRID_2X2:
                    path.addRect(new RectF(4f, 4f, 20f, 20f), Path.Direction.CW);
                    path.moveTo(12f, 4f);
                    path.lineTo(12f, 20f);
                    path.moveTo(4f, 12f);
                    path.lineTo(20f, 12f);
                    stroke(canvas, path);
                    break;
                case SPLIT_1X2:
                    path.addRect(new RectF(4f, 4f, 20f, 20f), Path.Direction.CW);
                    path.moveTo(4f, 12f);
                    path.lineTo(20f, 12f);
                    stroke(canvas, path);
                    break;
                case PLAY:
                    path.moveTo(8f, 5f);
                    path.lineTo(19.5f, 12f);
                    path.lineTo(8f, 19f);
                    path.close();
                    fill(canvas, path);
                    break;
                case GIF:
                    drawGifText(canvas);
                    break;
                case OPEN_EXTERNAL:
                    path.moveTo(10f, 8f);
                    path.lineTo(10f, 4f);
                    path.lineTo(20f, 4f);
                    path.lineTo(20f, 20f);
                    path.lineTo(10f, 20f);
                    path.lineTo(10f, 16f);
                    path.moveTo(19f, 12f);
                    path.lineTo(5f, 12f);
                    path.moveTo(8.5f, 8.5f);
                    path.lineTo(4.5f, 12f);
                    path.lineTo(8.5f, 15.5f);
                    stroke(canvas, path);
                    break;
                case SHARE:
                    path.moveTo(5f, 10.5f);
                    path.lineTo(5f, 20f);
                    path.lineTo(19f, 20f);
                    path.lineTo(19f, 10.5f);
                    path.moveTo(12f, 16f);
                    path.lineTo(12f, 4f);
                    path.moveTo(8f, 7.5f);
                    path.lineTo(12f, 3.5f);
                    path.lineTo(16f, 7.5f);
                    stroke(canvas, path);
                    break;
                case ELLIPSIS_VERTICAL:
                    fillCircle(canvas, 12f, 5.5f, 1.7f);
                    fillCircle(canvas, 12f, 12f, 1.7f);
                    fillCircle(canvas, 12f, 18.5f, 1.7f);
                    break;
                case BACK_CHEVRON:
                    path.moveTo(15f, 5f);
                    path.lineTo(8f, 12f);
                    path.lineTo(15f, 19f);
                    stroke(canvas, path);
                    break;
                case BOOKMARK:
                    path.moveTo(7f, 4f);
                    path.lineTo(17f, 4f);
                    path.lineTo(17f, 20f);
                    path.lineTo(12f, 15.5f);
                    path.lineTo(7f, 20f);
                    path.close();
                    stroke(canvas, path);
                    break;
                case CLOSE:
                    path.moveTo(5f, 5f);
                    path.lineTo(19f, 19f);
                    path.moveTo(19f, 5f);
                    path.lineTo(5f, 19f);
                    stroke(canvas, path);
                    break;
                case DOWNLOAD:
                    path.moveTo(12f, 4f);
                    path.lineTo(12f, 16f);
                    path.moveTo(8f, 12.5f);
                    path.lineTo(12f, 16.5f);
                    path.lineTo(16f, 12.5f);
                    path.moveTo(5f, 20f);
                    path.lineTo(19f, 20f);
                    stroke(canvas, path);
                    break;
                case COPY:
                    path.addRoundRect(new RectF(8f, 8f, 20f, 20f), 2f, 2f, Path.Direction.CW);
                    path.addRoundRect(new RectF(4f, 4f, 16f, 16f), 2f, 2f, Path.Direction.CW);
                    stroke(canvas, path);
                    break;
                case CHECK:
                    path.moveTo(5f, 12.5f);
                    path.lineTo(10f, 17.5f);
                    path.lineTo(19f, 6.5f);
                    stroke(canvas, path);
                    break;
                case VERIFIED:
                    path.addCircle(12f, 12f, 8.6f, Path.Direction.CW);
                    stroke(canvas, path);
                    path.reset();
                    path.moveTo(7.8f, 12.2f);
                    path.lineTo(10.8f, 15.1f);
                    path.lineTo(16.3f, 9.1f);
                    stroke(canvas, path);
                    break;
                case PIN:
                    path.moveTo(9f, 4f);
                    path.lineTo(15f, 4f);
                    path.lineTo(14.5f, 10f);
                    path.lineTo(17f, 13f);
                    path.lineTo(7f, 13f);
                    path.lineTo(9.5f, 10f);
                    path.close();
                    path.moveTo(12f, 13f);
                    path.lineTo(12f, 20f);
                    stroke(canvas, path);
                    break;
                case PLUS:
                    path.moveTo(12f, 5f);
                    path.lineTo(12f, 19f);
                    path.moveTo(5f, 12f);
                    path.lineTo(19f, 12f);
                    stroke(canvas, path);
                    break;
                case INFO:
                    path.addCircle(12f, 12f, 8.5f, Path.Direction.CW);
                    stroke(canvas, path);
                    fillCircle(canvas, 12f, 8f, 1.4f);
                    path.reset();
                    path.moveTo(12f, 11.5f);
                    path.lineTo(12f, 16.5f);
                    stroke(canvas, path);
                    break;
                case SUN:
                    path.addCircle(12f, 12f, 3.5f, Path.Direction.CW);
                    stroke(canvas, path);
                    path.reset();
                    for (int i = 0; i < 8; i++) {
                        double a = Math.toRadians(i * 45.0 - 90.0);
                        path.moveTo(12f + (float) Math.cos(a) * 5.8f,
                                12f + (float) Math.sin(a) * 5.8f);
                        path.lineTo(12f + (float) Math.cos(a) * 8.6f,
                                12f + (float) Math.sin(a) * 8.6f);
                    }
                    stroke(canvas, path);
                    break;
                case MOON: {
                    Path crescent = new Path();
                    crescent.setFillType(Path.FillType.EVEN_ODD);
                    crescent.addCircle(12f, 12f, 8f, Path.Direction.CW);
                    crescent.addCircle(16.5f, 9.5f, 6.5f, Path.Direction.CW);
                    fill(canvas, crescent);
                    break;
                }
                case LINK:
                    drawLink(canvas);
                    break;
                case PAUSE:
                    path.addRect(new RectF(7f, 5f, 10f, 19f), Path.Direction.CW);
                    path.addRect(new RectF(14f, 5f, 17f, 19f), Path.Direction.CW);
                    fill(canvas, path);
                    break;
                case VOLUME_ON:
                    speakerPath(path);
                    fill(canvas, path);
                    path.reset();
                    path.moveTo(15f, 9f);
                    path.quadTo(18f, 12f, 15f, 15f);
                    path.moveTo(16.5f, 7f);
                    path.quadTo(20.5f, 12f, 16.5f, 17f);
                    stroke(canvas, path);
                    break;
                case VOLUME_OFF:
                    speakerPath(path);
                    fill(canvas, path);
                    path.reset();
                    path.moveTo(16f, 9.5f);
                    path.lineTo(21f, 14.5f);
                    path.moveTo(21f, 9.5f);
                    path.lineTo(16f, 14.5f);
                    stroke(canvas, path);
                    break;
                case FULLSCREEN:
                    path.moveTo(8f, 4f);
                    path.lineTo(4f, 4f);
                    path.lineTo(4f, 8f);
                    path.moveTo(16f, 4f);
                    path.lineTo(20f, 4f);
                    path.lineTo(20f, 8f);
                    path.moveTo(20f, 16f);
                    path.lineTo(20f, 20f);
                    path.lineTo(16f, 20f);
                    path.moveTo(8f, 20f);
                    path.lineTo(4f, 20f);
                    path.lineTo(4f, 16f);
                    stroke(canvas, path);
                    break;
                case FULLSCREEN_EXIT:
                    path.moveTo(9f, 4f);
                    path.lineTo(9f, 9f);
                    path.lineTo(4f, 9f);
                    path.moveTo(15f, 9f);
                    path.lineTo(15f, 4f);
                    path.lineTo(20f, 4f);
                    path.moveTo(20f, 15f);
                    path.lineTo(15f, 15f);
                    path.lineTo(15f, 20f);
                    path.moveTo(9f, 15f);
                    path.lineTo(9f, 20f);
                    path.lineTo(4f, 20f);
                    stroke(canvas, path);
                    break;
                case VIDEO_SETTINGS:
                    path.addRoundRect(new RectF(3f, 6f, 21f, 18f), 2f, 2f, Path.Direction.CW);
                    stroke(canvas, path);
                    paint.setStyle(Paint.Style.FILL);
                    path.reset();
                    path.moveTo(10f, 9.5f);
                    path.lineTo(15f, 12f);
                    path.lineTo(10f, 14.5f);
                    path.close();
                    fill(canvas, path);
                    fillCircle(canvas, 17.5f, 17.5f, 2.4f);
                    break;
                case REPLAY:
                    path.addArc(new RectF(4.5f, 4.5f, 19.5f, 19.5f), 70f, 270f);
                    stroke(canvas, path);
                    path.reset();
                    double ra = Math.toRadians(70.0);
                    float rx = 12f + (float) Math.cos(ra) * 7.5f;
                    float ry = 12f + (float) Math.sin(ra) * 7.5f;
                    path.moveTo(rx, ry);
                    path.lineTo(rx + 3.4f, ry - 0.4f);
                    path.lineTo(rx - 0.4f, ry - 3.4f);
                    path.close();
                    fill(canvas, path);
                    break;
                case SEEK_BACK:
                    path.moveTo(11f, 6f);
                    path.lineTo(4f, 12f);
                    path.lineTo(11f, 18f);
                    path.close();
                    path.moveTo(19f, 6f);
                    path.lineTo(12f, 12f);
                    path.lineTo(19f, 18f);
                    path.close();
                    fill(canvas, path);
                    break;
                case SEEK_FWD:
                    path.moveTo(5f, 6f);
                    path.lineTo(12f, 12f);
                    path.lineTo(5f, 18f);
                    path.close();
                    path.moveTo(13f, 6f);
                    path.lineTo(20f, 12f);
                    path.lineTo(13f, 18f);
                    path.close();
                    fill(canvas, path);
                    break;
                case SEND:
                    path.moveTo(3f, 11.5f);
                    path.lineTo(21f, 4f);
                    path.lineTo(14f, 20f);
                    path.lineTo(10.5f, 15.5f);
                    path.close();
                    fill(canvas, path);
                    path.reset();
                    path.moveTo(10.5f, 15.5f);
                    path.lineTo(21f, 4f);
                    stroke(canvas, path);
                    break;
                case EYE_SLASH:
                    path.moveTo(2.5f, 12f);
                    path.quadTo(12f, 4.5f, 21.5f, 12f);
                    path.quadTo(12f, 19.5f, 2.5f, 12f);
                    stroke(canvas, path);
                    fillCircle(canvas, 12f, 12f, 2.2f);
                    path.reset();
                    path.moveTo(4f, 4f);
                    path.lineTo(20f, 20f);
                    stroke(canvas, path);
                    break;
                case LOCK:
                    path.addRoundRect(new RectF(5.5f, 10f, 18.5f, 20f), 2f, 2f, Path.Direction.CW);
                    stroke(canvas, path);
                    path.reset();
                    path.moveTo(8.5f, 10f);
                    path.lineTo(8.5f, 7.5f);
                    path.arcTo(new RectF(8.5f, 3.5f, 15.5f, 10.5f), 180f, 180f, false);
                    path.lineTo(15.5f, 10f);
                    stroke(canvas, path);
                    fillCircle(canvas, 12f, 14.5f, 1.6f);
                    break;
                case CALENDAR:
                    path.addRoundRect(new RectF(4f, 6f, 20f, 20f), 2f, 2f, Path.Direction.CW);
                    path.moveTo(4f, 10.5f);
                    path.lineTo(20f, 10.5f);
                    path.moveTo(8f, 3f);
                    path.lineTo(8f, 7f);
                    path.moveTo(16f, 3f);
                    path.lineTo(16f, 7f);
                    stroke(canvas, path);
                    break;
                case MAP_PIN:
                    path.addCircle(12f, 10f, 6f, Path.Direction.CW);
                    stroke(canvas, path);
                    path.reset();
                    path.moveTo(7.5f, 14.5f);
                    path.lineTo(12f, 21f);
                    path.lineTo(16.5f, 14.5f);
                    stroke(canvas, path);
                    fillCircle(canvas, 12f, 10f, 2.2f);
                    break;
                case TRANSLATE:
                    paint.setStyle(Paint.Style.FILL);
                    paint.setTextAlign(Paint.Align.CENTER);
                    paint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
                    paint.setTextSize(8.5f);
                    canvas.drawText("\u6587A", 12f, 15.5f, paint);
                    break;
                case PALETTE:
                    path.addCircle(12f, 12f, 8.5f, Path.Direction.CW);
                    stroke(canvas, path);
                    fillCircle(canvas, 8f, 9f, 1.3f);
                    fillCircle(canvas, 12f, 7.5f, 1.3f);
                    fillCircle(canvas, 16f, 9f, 1.3f);
                    fillCircle(canvas, 8.5f, 13.5f, 1.3f);
                    break;
                case LAYOUT:
                    path.addRoundRect(new RectF(4f, 4f, 20f, 20f), 2f, 2f, Path.Direction.CW);
                    path.moveTo(4f, 9.5f);
                    path.lineTo(20f, 9.5f);
                    path.moveTo(9.5f, 9.5f);
                    path.lineTo(9.5f, 20f);
                    stroke(canvas, path);
                    break;
                case SLIDERS:
                    path.moveTo(7f, 4f);
                    path.lineTo(7f, 20f);
                    path.moveTo(12f, 4f);
                    path.lineTo(12f, 20f);
                    path.moveTo(17f, 4f);
                    path.lineTo(17f, 20f);
                    stroke(canvas, path);
                    path.addCircle(7f, 9f, 2f, Path.Direction.CW);
                    path.addCircle(12f, 15f, 2f, Path.Direction.CW);
                    path.addCircle(17f, 7f, 2f, Path.Direction.CW);
                    stroke(canvas, path);
                    break;
                case TEXTFORMAT:
                    path.moveTo(5f, 6f);
                    path.lineTo(19f, 6f);
                    path.moveTo(12f, 6f);
                    path.lineTo(12f, 19f);
                    path.moveTo(8f, 19f);
                    path.lineTo(16f, 19f);
                    stroke(canvas, path);
                    break;
                case TEXTFORMAT_SIZE:
                    path.moveTo(4f, 5f);
                    path.lineTo(13f, 5f);
                    path.moveTo(8.5f, 5f);
                    path.lineTo(8.5f, 19f);
                    path.moveTo(15f, 10f);
                    path.lineTo(20f, 10f);
                    path.moveTo(17.5f, 10f);
                    path.lineTo(17.5f, 19f);
                    stroke(canvas, path);
                    break;
                case CROP:
                    path.moveTo(7f, 3f);
                    path.lineTo(3f, 3f);
                    path.lineTo(3f, 7f);
                    path.moveTo(21f, 17f);
                    path.lineTo(21f, 21f);
                    path.lineTo(17f, 21f);
                    path.moveTo(3f, 12f);
                    path.lineTo(12f, 12f);
                    path.lineTo(12f, 21f);
                    path.moveTo(12f, 3f);
                    path.lineTo(21f, 3f);
                    path.lineTo(21f, 12f);
                    stroke(canvas, path);
                    break;
                case PLAY_CIRCLE:
                    path.addCircle(12f, 12f, 8.5f, Path.Direction.CW);
                    stroke(canvas, path);
                    path.reset();
                    path.moveTo(10f, 8.5f);
                    path.lineTo(15.5f, 12f);
                    path.lineTo(10f, 15.5f);
                    path.close();
                    fill(canvas, path);
                    break;
                case FOLDER:
                    path.moveTo(3f, 7f);
                    path.lineTo(10f, 7f);
                    path.lineTo(12f, 9.5f);
                    path.lineTo(21f, 9.5f);
                    path.lineTo(21f, 18f);
                    path.lineTo(3f, 18f);
                    path.close();
                    stroke(canvas, path);
                    break;
                case GAUGE:
                    path.addArc(new RectF(4f, 4f, 20f, 20f), 180f, 180f);
                    path.moveTo(4f, 16f);
                    path.lineTo(20f, 16f);
                    path.moveTo(12f, 16f);
                    path.lineTo(16f, 10f);
                    stroke(canvas, path);
                    fillCircle(canvas, 12f, 16f, 1.8f);
                    break;
                case HISTORY:
                    path.addArc(new RectF(4.5f, 4.5f, 19.5f, 19.5f), 40f, 290f);
                    stroke(canvas, path);
                    path.reset();
                    path.moveTo(3.5f, 7f);
                    path.lineTo(3.5f, 3f);
                    path.lineTo(7.5f, 3.5f);
                    stroke(canvas, path);
                    path.reset();
                    path.moveTo(12f, 8f);
                    path.lineTo(12f, 12f);
                    path.lineTo(15.5f, 14f);
                    stroke(canvas, path);
                    break;
                case PERSON_2:
                    path.addCircle(9f, 8.5f, 3.5f, Path.Direction.CW);
                    path.moveTo(3.5f, 20f);
                    path.quadTo(9f, 14f, 14.5f, 20f);
                    stroke(canvas, path);
                    path.reset();
                    path.addCircle(16.5f, 9f, 2.5f, Path.Direction.CW);
                    path.moveTo(14.5f, 14.5f);
                    path.quadTo(18.5f, 14f, 21f, 19.5f);
                    stroke(canvas, path);
                    break;
                case CHEVRON_DOWN:
                    path.moveTo(5f, 9f);
                    path.lineTo(12f, 16f);
                    path.lineTo(19f, 9f);
                    stroke(canvas, path);
                    break;
                case ARROW_UP:
                    path.moveTo(12f, 19f);
                    path.lineTo(12f, 5f);
                    path.moveTo(6f, 11f);
                    path.lineTo(12f, 5f);
                    path.lineTo(18f, 11f);
                    stroke(canvas, path);
                    break;
                case COMPACT:
                    path.addRoundRect(new RectF(5f, 4f, 19f, 20f), 2f, 2f, Path.Direction.CW);
                    stroke(canvas, path);
                    path.reset();
                    path.moveTo(12f, 8f);
                    path.lineTo(9.5f, 10.5f);
                    path.moveTo(12f, 8f);
                    path.lineTo(14.5f, 10.5f);
                    path.moveTo(12f, 16f);
                    path.lineTo(9.5f, 13.5f);
                    path.moveTo(12f, 16f);
                    path.lineTo(14.5f, 13.5f);
                    stroke(canvas, path);
                    break;
                case SHIELD:
                    path.moveTo(12f, 3f);
                    path.lineTo(19f, 5.5f);
                    path.lineTo(19f, 11f);
                    path.cubicTo(19f, 16f, 16f, 19.5f, 12f, 21f);
                    path.cubicTo(8f, 19.5f, 5f, 16f, 5f, 11f);
                    path.lineTo(5f, 5.5f);
                    path.close();
                    stroke(canvas, path);
                    path.reset();
                    path.moveTo(8.5f, 12f);
                    path.lineTo(11f, 14.5f);
                    path.lineTo(15.5f, 9.5f);
                    stroke(canvas, path);
                    break;
                case DELETE:
                    path.moveTo(4f, 7f);
                    path.lineTo(20f, 7f);
                    path.moveTo(10f, 7f);
                    path.lineTo(10f, 4f);
                    path.lineTo(14f, 4f);
                    path.lineTo(14f, 7f);
                    path.moveTo(6.5f, 7f);
                    path.lineTo(17.5f, 7f);
                    path.lineTo(16.5f, 20f);
                    path.lineTo(7.5f, 20f);
                    path.close();
                    path.moveTo(10f, 10.5f);
                    path.lineTo(10f, 17f);
                    path.moveTo(14f, 10.5f);
                    path.lineTo(14f, 17f);
                    stroke(canvas, path);
                    break;
                case EDIT:
                    path.moveTo(4f, 20f);
                    path.lineTo(5f, 15f);
                    path.lineTo(16f, 4f);
                    path.lineTo(20f, 8f);
                    path.lineTo(9f, 19f);
                    path.close();
                    path.moveTo(14f, 6f);
                    path.lineTo(18f, 10f);
                    stroke(canvas, path);
                    break;
                case CLOCK:
                    path.addCircle(12f, 12f, 8.5f, Path.Direction.CW);
                    stroke(canvas, path);
                    path.reset();
                    path.moveTo(12f, 7.5f);
                    path.lineTo(12f, 12f);
                    path.lineTo(15.5f, 14f);
                    stroke(canvas, path);
                    break;
                case RECT:
                    path.addRoundRect(new RectF(4f, 5f, 20f, 19f), 2f, 2f, Path.Direction.CW);
                    stroke(canvas, path);
                    break;
                case RECT_DOCK:
                    path.addRoundRect(new RectF(4f, 5f, 20f, 19f), 2f, 2f, Path.Direction.CW);
                    stroke(canvas, path);
                    path.reset();
                    path.moveTo(4f, 14f);
                    path.lineTo(20f, 14f);
                    path.moveTo(8f, 16.5f);
                    path.lineTo(16f, 16.5f);
                    stroke(canvas, path);
                    break;
                case TRENDING_UP:
                    path.moveTo(3f, 17f);
                    path.lineTo(9f, 11f);
                    path.lineTo(13f, 15f);
                    path.lineTo(21f, 7f);
                    path.moveTo(16f, 7f);
                    path.lineTo(21f, 7f);
                    path.lineTo(21f, 12f);
                    stroke(canvas, path);
                    break;
                case CHEVRONS_UP:
                    path.moveTo(6f, 17f);
                    path.lineTo(12f, 11f);
                    path.lineTo(18f, 17f);
                    path.moveTo(6f, 11f);
                    path.lineTo(12f, 5f);
                    path.lineTo(18f, 11f);
                    stroke(canvas, path);
                    break;
                case LOGOUT:
                    path.moveTo(11f, 4f);
                    path.lineTo(19f, 4f);
                    path.lineTo(19f, 20f);
                    path.lineTo(11f, 20f);
                    path.moveTo(14f, 12f);
                    path.lineTo(4f, 12f);
                    path.moveTo(8f, 8f);
                    path.lineTo(4f, 12f);
                    path.lineTo(8f, 16f);
                    stroke(canvas, path);
                    break;
                case PHONE:
                    path.moveTo(6.5f, 4f);
                    path.lineTo(9.2f, 4f);
                    path.lineTo(10.6f, 8.2f);
                    path.lineTo(8.5f, 9.9f);
                    path.quadTo(10.1f, 13.7f, 14.1f, 15.5f);
                    path.lineTo(15.8f, 13.4f);
                    path.lineTo(20f, 14.8f);
                    path.lineTo(20f, 17.6f);
                    path.quadTo(20f, 20f, 17.5f, 20f);
                    path.quadTo(7f, 19.3f, 4f, 6.5f);
                    path.quadTo(4f, 4f, 6.5f, 4f);
                    path.close();
                    stroke(canvas, path);
                    break;
                case VIDEO:
                    path.addRoundRect(new RectF(2.5f, 6.5f, 15.5f, 17.5f), 2.2f, 2.2f,
                            Path.Direction.CW);
                    path.moveTo(15.5f, 10.5f);
                    path.lineTo(21.2f, 7.2f);
                    path.lineTo(21.2f, 16.8f);
                    path.lineTo(15.5f, 13.5f);
                    stroke(canvas, path);
                    break;
                case KEY:
                    path.addCircle(8.5f, 12f, 4.5f, Path.Direction.CW);
                    path.moveTo(13f, 12f);
                    path.lineTo(21f, 12f);
                    path.moveTo(18f, 12f);
                    path.lineTo(18f, 15.5f);
                    path.moveTo(21f, 12f);
                    path.lineTo(21f, 15f);
                    stroke(canvas, path);
                    break;
                default:
                    break;
            }
            canvas.restore();
        }

        private void configurePaint() {
            int combinedAlpha = Color.alpha(color) * alpha / 255;
            paint.setColor((combinedAlpha << 24) | (color & 0x00FFFFFF));
            paint.setAntiAlias(true);
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(1.75f);
            paint.setStrokeCap(Paint.Cap.ROUND);
            paint.setStrokeJoin(Paint.Join.ROUND);
            paint.setTextAlign(Paint.Align.CENTER);
            paint.setTypeface(Typeface.DEFAULT);
        }

        private void stroke(Canvas canvas, Path path) {
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(1.75f);
            canvas.drawPath(path, paint);
        }

        private void fill(Canvas canvas, Path path) {
            paint.setStyle(Paint.Style.FILL);
            canvas.drawPath(path, paint);
        }

        private void fillCircle(Canvas canvas, float x, float y, float radius) {
            paint.setStyle(Paint.Style.FILL);
            canvas.drawCircle(x, y, radius, paint);
        }

        private static void speakerPath(Path path) {
            path.moveTo(4f, 9f);
            path.lineTo(8f, 9f);
            path.lineTo(13f, 5f);
            path.lineTo(13f, 19f);
            path.lineTo(8f, 15f);
            path.lineTo(4f, 15f);
            path.close();
        }

        private void drawLink(Canvas canvas) {
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(1.75f);
            canvas.save();
            canvas.translate(9f, 9f);
            canvas.rotate(-45f);
            canvas.drawRoundRect(new RectF(-5.5f, -2.75f, 5.5f, 2.75f), 2.75f, 2.75f, paint);
            canvas.restore();
            canvas.save();
            canvas.translate(15f, 15f);
            canvas.rotate(-45f);
            canvas.drawRoundRect(new RectF(-5.5f, -2.75f, 5.5f, 2.75f), 2.75f, 2.75f, paint);
            canvas.restore();
        }

        private void drawGifText(Canvas canvas) {
            Path rect = new Path();
            rect.addRoundRect(new RectF(2.5f, 6.5f, 21.5f, 17.5f), 2f, 2f,
                    Path.Direction.CW);
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(1.4f);
            canvas.drawPath(rect, paint);

            paint.setStyle(Paint.Style.FILL);
            paint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
            paint.setTextAlign(Paint.Align.CENTER);
            paint.setTextSize(7.2f);
            Paint.FontMetrics metrics = paint.getFontMetrics();
            float baseline = 12f - (metrics.ascent + metrics.descent) / 2f;
            canvas.drawText("GIF", 12f, baseline, paint);
        }

        private static Path funnelPath() {
            Path path = new Path();
            path.moveTo(4f, 5f);
            path.lineTo(20f, 5f);
            path.lineTo(14f, 12f);
            path.lineTo(14f, 19f);
            path.lineTo(10f, 17f);
            path.lineTo(10f, 12f);
            path.close();
            return path;
        }

        private static Path heartPath() {
            Path path = new Path();
            path.moveTo(12f, 21.35f);
            path.lineTo(10.55f, 20.03f);
            path.cubicTo(5.4f, 15.36f, 2f, 12.28f, 2f, 8.5f);
            path.cubicTo(2f, 5.42f, 4.42f, 3f, 7.5f, 3f);
            path.cubicTo(9.24f, 3f, 10.91f, 3.81f, 12f, 5.09f);
            path.cubicTo(13.09f, 3.81f, 14.76f, 3f, 16.5f, 3f);
            path.cubicTo(19.58f, 3f, 22f, 5.42f, 22f, 8.5f);
            path.cubicTo(22f, 12.28f, 18.6f, 15.36f, 13.45f, 20.04f);
            path.lineTo(12f, 21.35f);
            path.close();
            return path;
        }

        private static Path gearPath() {
            float[] angles = {-16f, -8f, 8f, 16f};
            float[] radii = {7f, 9.3f, 9.3f, 7f};
            Path path = new Path();
            boolean first = true;
            for (int tooth = 0; tooth < 8; tooth++) {
                double base = Math.toRadians(tooth * 45.0 - 90.0);
                for (int i = 0; i < angles.length; i++) {
                    double angle = base + Math.toRadians(angles[i]);
                    float x = 12f + (float) (Math.cos(angle) * radii[i]);
                    float y = 12f + (float) (Math.sin(angle) * radii[i]);
                    if (first) {
                        path.moveTo(x, y);
                        first = false;
                    } else {
                        path.lineTo(x, y);
                    }
                }
            }
            path.close();
            return path;
        }

        @Override
        public void setAlpha(int newAlpha) {
            if (alpha != newAlpha) {
                alpha = newAlpha;
                invalidateSelf();
            }
        }

        @Override
        public void setColorFilter(ColorFilter colorFilter) {
            paint.setColorFilter(colorFilter);
            invalidateSelf();
        }

        private static boolean isDirectional(Icon target) {
            return target == Icon.BACK_CHEVRON
                    || target == Icon.REPLY
                    || target == Icon.REPLY_ALL;
        }

        private boolean shouldMirror() {
            return getLayoutDirection() == View.LAYOUT_DIRECTION_RTL
                    || HarpyI18n.isRtl();
        }

        @Override
        public boolean isAutoMirrored() {
            return isDirectional(icon);
        }

        @Override
        public int getOpacity() {
            return PixelFormat.TRANSLUCENT;
        }

        @Override
        public int getIntrinsicWidth() {
            return sizePx > 0 ? sizePx : -1;
        }

        @Override
        public int getIntrinsicHeight() {
            return sizePx > 0 ? sizePx : -1;
        }
    }
}
