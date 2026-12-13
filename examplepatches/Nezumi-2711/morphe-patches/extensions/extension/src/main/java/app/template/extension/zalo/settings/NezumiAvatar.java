package app.template.extension.zalo.settings;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.BitmapShader;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.Shader;
import android.graphics.drawable.Drawable;
import android.util.Base64;

import app.template.extension.zalo.buglog.NezumiLog;
import app.template.extension.zalo.buglog.Patch;
import app.template.extension.zalo.ui.ZaloUi;

/** The Nezumi-2711 GitHub avatar, bundled offline, drawn as a circle with a thin ring. */
final class NezumiAvatar {
    private NezumiAvatar() { }

    /** 128x128 JPEG of the repository owner's avatar. */
    private static final String AVATAR = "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";

    private static Bitmap cached;

    private static boolean failed;

    private static synchronized Bitmap bitmap() {
        if (cached != null || failed) return cached;
        try {
            byte[] bytes = Base64.decode(AVATAR, Base64.DEFAULT);
            cached = BitmapFactory.decodeByteArray(bytes, 0, bytes.length);
            if (cached == null) throw new IllegalStateException("Invalid avatar image");
        } catch (RuntimeException failure) {
            failed = true;
            NezumiLog.swallowedOnce(Patch.CORE, "NezumiAvatar", "avatar unavailable, using gear icon", failure);
        }
        return cached;
    }

    /** A {@code sizeDp} circular avatar; the tinted gear icon when the image cannot be decoded. */
    static Drawable drawable(Context context, int sizeDp, boolean darkMode) {
        Bitmap bitmap = bitmap();
        if (bitmap == null) return ZaloUi.icon(context, "gear", darkMode);
        return new Circle(bitmap, ZaloUi.px(context, sizeDp), ZaloUi.divider(context, darkMode),
            Math.max(1, ZaloUi.px(context, 1)));
    }

    private static final class Circle extends Drawable {
        private final Bitmap bitmap;
        private final int size;
        private final Paint image = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
        private final Paint ring = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Matrix matrix = new Matrix();

        Circle(Bitmap bitmap, int size, int ringColor, int ringWidth) {
            this.bitmap = bitmap;
            this.size = size;
            image.setShader(new BitmapShader(bitmap, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP));
            ring.setStyle(Paint.Style.STROKE);
            ring.setColor(ringColor);
            ring.setStrokeWidth(ringWidth);
        }

        @Override protected void onBoundsChange(Rect bounds) {
            float side = Math.min(bounds.width(), bounds.height());
            float scale = side / Math.min(bitmap.getWidth(), bitmap.getHeight());
            matrix.setScale(scale, scale);
            matrix.postTranslate(bounds.exactCenterX() - bitmap.getWidth() * scale / 2f,
                bounds.exactCenterY() - bitmap.getHeight() * scale / 2f);
            image.getShader().setLocalMatrix(matrix);
        }

        @Override public void draw(Canvas canvas) {
            Rect bounds = getBounds();
            float radius = Math.min(bounds.width(), bounds.height()) / 2f;
            canvas.drawCircle(bounds.exactCenterX(), bounds.exactCenterY(), radius, image);
            canvas.drawCircle(bounds.exactCenterX(), bounds.exactCenterY(),
                radius - ring.getStrokeWidth() / 2f, ring);
        }

        @Override public int getIntrinsicWidth() { return size; }
        @Override public int getIntrinsicHeight() { return size; }
        @Override public void setAlpha(int alpha) { image.setAlpha(alpha); ring.setAlpha(alpha); }
        @Override public void setColorFilter(ColorFilter filter) { image.setColorFilter(filter); }
        @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
    }
}
