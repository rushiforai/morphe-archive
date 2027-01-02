package io.github.kelsios.artistfix;

import android.animation.ValueAnimator;
import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.animation.DecelerateInterpolator;

import java.util.Locale;

/** Colours, shapes and texts that the settings and dialogs share. */
final class Look {

    static final Handler MAIN = new Handler(Looper.getMainLooper());

    private Look() {
    }

    /** The user's language: German, or English for everybody else. */
    static String text(String english, String german) {
        return "de".equals(Locale.getDefault().getLanguage()) ? german : english;
    }

    static int dp(float density, float dp) {
        return Math.round(dp * density);
    }

    static float dpf(float density, float dp) {
        return dp * density;
    }

    static int withAlpha(int color, int alpha) {
        return color & 0x00FFFFFF | alpha << 24;
    }

    static GradientDrawable createRoundedDrawable(int color, float radius) {
        GradientDrawable shape = new GradientDrawable();
        shape.setColor(color);
        shape.setCornerRadius(radius);
        return shape;
    }

    static Drawable wrapRipple(Drawable content, int color, float radius) {
        return new RippleDrawable(ColorStateList.valueOf(withAlpha(color, 0x30)), content, createRoundedDrawable(0xFFFFFFFF, radius));
    }

    /** One row of a group: round at the ends of the group, and almost square in between. */
    static Drawable groupRow(Palette palette, float density, boolean first, boolean last, boolean clickable) {
        float top = dpf(density, first ? 20f : 4f);
        float bottom = dpf(density, last ? 20f : 4f);
        float[] radii = {top, top, top, top, bottom, bottom, bottom, bottom};
        GradientDrawable shape = createRoundedDrawable(palette.surfaceContainer, 0f);
        shape.setCornerRadii(radii);
        if (!clickable) {
            return shape;
        }
        GradientDrawable mask = createRoundedDrawable(0xFFFFFFFF, 0f);
        mask.setCornerRadii(radii);
        return new RippleDrawable(ColorStateList.valueOf(withAlpha(palette.primary, 0x30)), shape, mask);
    }

    /** TIDAL's dark look, or MaterialTidal's colours if that is installed and uses its own. */
    static final class Palette {
        private static final String THEME = "dev.materialtidal.extension.tidal.theme.";

        final int surfaceBase;
        final int surfaceContainer;
        final int surfaceHigh;
        final int surfaceHighest;
        final int primary;
        final int onPrimary;
        final int onSurface;
        final int onSurfaceVar;
        final int outline;
        final boolean light;

        Palette(Context context) {
            Class<?> theme = themeOfMaterialTidal();
            surfaceBase = color(theme, "getSurfaceBase", 0xFF0E0E12);
            surfaceContainer = color(theme, "getSurfaceContainer", 0xFF191920);
            surfaceHigh = color(theme, "getSurfaceContainerHigh", 0xFF22222B);
            surfaceHighest = color(theme, "getSurfaceContainerHighest", 0xFF2D2D38);
            primary = color(theme, "getPrimaryAccent", 0xFF33FFEE);
            onPrimary = color(theme, "getOnPrimary", 0xFF00201D);
            onSurface = color(theme, "getOnSurface", 0xFFF4F4F8);
            onSurfaceVar = color(theme, "getOnSurfaceVariant", 0xFFAAAAB5);
            outline = color(theme, "getOutline", 0xFF7B7B86);
            light = (surfaceBase >> 16 & 0xFF) + (surfaceBase >> 8 & 0xFF) + (surfaceBase & 0xFF) > 3 * 0x80;
        }

        private static Class<?> themeOfMaterialTidal() {
            try {
                boolean used = Boolean.TRUE.equals(Class.forName(THEME + "MaterialYouConfig")
                        .getMethod("isMaterialYouEnabled").invoke(null));
                return used ? Class.forName(THEME + "MaterialYouColorEngine") : null;
            } catch (ReflectiveOperationException | LinkageError notInstalled) {
                return null;
            }
        }

        private static int color(Class<?> theme, String name, int otherwise) {
            try {
                return theme == null ? otherwise : (Integer) theme.getMethod(name).invoke(null);
            } catch (ReflectiveOperationException | RuntimeException | LinkageError changed) {
                return otherwise;
            }
        }
    }

    /** Only shows a state. The row around it takes the taps. */
    static final class Switch extends View {
        private final Palette palette;
        private final float density;
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private ValueAnimator moving;
        private float at;

        Switch(Context context, Palette palette, float density, boolean on) {
            super(context);
            this.palette = palette;
            this.density = density;
            at = on ? 1f : 0f;
        }

        void setChecked(boolean on, boolean animate) {
            float to = on ? 1f : 0f;
            if (moving != null) {
                moving.cancel();
            }
            if (!animate) {
                at = to;
                invalidate();
                return;
            }
            moving = ValueAnimator.ofFloat(at, to);
            moving.setDuration(160L);
            moving.setInterpolator(new DecelerateInterpolator());
            moving.addUpdateListener(a -> {
                at = (float) a.getAnimatedValue();
                invalidate();
            });
            moving.start();
        }

        @Override
        protected void onDraw(Canvas canvas) {
            float line = dpf(density, 2f);
            float round = getHeight() / 2f;
            paint.setStyle(Paint.Style.FILL);
            paint.setColor(palette.surfaceHighest);
            canvas.drawRoundRect(0f, 0f, getWidth(), getHeight(), round, round, paint);
            paint.setColor(withAlpha(palette.primary, Math.round(255f * at)));
            canvas.drawRoundRect(0f, 0f, getWidth(), getHeight(), round, round, paint);
            if (at < 1f) {
                paint.setStyle(Paint.Style.STROKE);
                paint.setStrokeWidth(line);
                paint.setColor(withAlpha(palette.outline, Math.round(255f * (1f - at))));
                canvas.drawRoundRect(line / 2f, line / 2f, getWidth() - line / 2f, getHeight() - line / 2f, round, round, paint);
            }
            paint.setStyle(Paint.Style.FILL);
            paint.setColor(at > 0.5f ? palette.onPrimary : palette.outline);
            canvas.drawCircle(round + (getWidth() - 2f * round) * at, round, dpf(density, 8f + 4f * at), paint);
        }
    }

    enum Icon {
        BACK, NEXT, ARTIST, HINT, DOT, AHEAD, MOBILE, MERGE, REFRESH, STORAGE, EXPORT, IMPORT, LOG
    }

    static Drawable icon(Icon icon, int color, float density) {
        return new IconDrawable(icon, color, dp(density, 22f));
    }

    /** Simple line icons on a grid of 24 by 24. */
    private static final class IconDrawable extends Drawable {
        private final Icon icon;
        private final int size;
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);

        IconDrawable(Icon icon, int color, int size) {
            this.icon = icon;
            this.size = size;
            paint.setColor(color);
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(1.9f);
            paint.setStrokeCap(Paint.Cap.ROUND);
            paint.setStrokeJoin(Paint.Join.ROUND);
        }

        @Override
        public void draw(Canvas canvas) {
            canvas.save();
            canvas.translate(getBounds().left, getBounds().top);
            canvas.scale(getBounds().width() / 24f, getBounds().height() / 24f);
            switch (icon) {
                case BACK:
                    lines(canvas, 19, 12, 5, 12, 11, 6, 5, 12, 11, 18);
                    break;
                case NEXT:
                    lines(canvas, 9.5f, 6.5f, 15, 12, 9.5f, 17.5f);
                    break;
                case ARTIST:
                    canvas.drawCircle(12f, 8f, 3.6f, paint);
                    canvas.drawArc(5f, 14f, 19f, 26f, 180f, 180f, false, paint);
                    break;
                case HINT:
                    canvas.drawRoundRect(4f, 5f, 20f, 16f, 3f, 3f, paint);
                    lines(canvas, 8, 16, 8, 20, 12, 16);
                    lines(canvas, 8, 10.5f, 16, 10.5f);
                    break;
                case DOT:
                    canvas.drawCircle(6.5f, 12f, 2.6f, paint);
                    lines(canvas, 13, 9.5f, 20, 9.5f);
                    lines(canvas, 13, 14.5f, 18, 14.5f);
                    break;
                case AHEAD:
                    canvas.drawCircle(12f, 12f, 8f, paint);
                    lines(canvas, 12, 7.5f, 12, 12, 15, 14);
                    break;
                case MOBILE:
                    lines(canvas, 5, 19, 5, 15);
                    lines(canvas, 9.7f, 19, 9.7f, 12);
                    lines(canvas, 14.4f, 19, 14.4f, 8.5f);
                    lines(canvas, 19, 19, 19, 5);
                    break;
                case MERGE:
                    lines(canvas, 6, 4.5f, 6, 9, 12, 13.5f, 12, 19.5f);
                    lines(canvas, 18, 4.5f, 18, 9, 12, 13.5f);
                    lines(canvas, 9, 16.7f, 12, 19.7f, 15, 16.7f);
                    break;
                case REFRESH:
                    canvas.drawArc(4.5f, 4.5f, 19.5f, 19.5f, -40f, 285f, false, paint);
                    lines(canvas, 18.6f, 3.6f, 18.2f, 7.6f, 14.2f, 7.2f);
                    break;
                case STORAGE:
                    canvas.drawRoundRect(4.5f, 5f, 19.5f, 11f, 2f, 2f, paint);
                    canvas.drawRoundRect(4.5f, 13f, 19.5f, 19f, 2f, 2f, paint);
                    lines(canvas, 8, 8, 8.1f, 8);
                    lines(canvas, 8, 16, 8.1f, 16);
                    break;
                case EXPORT:
                    lines(canvas, 4.5f, 14.5f, 4.5f, 19.5f, 19.5f, 19.5f, 19.5f, 14.5f);
                    lines(canvas, 12, 15.5f, 12, 4.5f);
                    lines(canvas, 8, 8.5f, 12, 4.5f, 16, 8.5f);
                    break;
                case IMPORT:
                    lines(canvas, 4.5f, 14.5f, 4.5f, 19.5f, 19.5f, 19.5f, 19.5f, 14.5f);
                    lines(canvas, 12, 4.5f, 12, 15.5f);
                    lines(canvas, 8, 11.5f, 12, 15.5f, 16, 11.5f);
                    break;
                case LOG:
                    canvas.drawRoundRect(5f, 4f, 19f, 20f, 2.5f, 2.5f, paint);
                    lines(canvas, 8.5f, 9, 15.5f, 9);
                    lines(canvas, 8.5f, 12.5f, 15.5f, 12.5f);
                    lines(canvas, 8.5f, 16, 12.5f, 16);
                    break;
            }
            canvas.restore();
        }

        private void lines(Canvas canvas, float... points) {
            Path path = new Path();
            path.moveTo(points[0], points[1]);
            for (int i = 2; i < points.length; i += 2) {
                path.lineTo(points[i], points[i + 1]);
            }
            canvas.drawPath(path, paint);
        }

        @Override
        public int getIntrinsicWidth() {
            return size;
        }

        @Override
        public int getIntrinsicHeight() {
            return size;
        }

        @Override
        public void setAlpha(int alpha) {
            paint.setAlpha(alpha);
        }

        @Override
        public void setColorFilter(ColorFilter filter) {
            paint.setColorFilter(filter);
        }

        @SuppressWarnings("deprecation")
        @Override
        public int getOpacity() {
            return PixelFormat.TRANSLUCENT;
        }
    }
}
