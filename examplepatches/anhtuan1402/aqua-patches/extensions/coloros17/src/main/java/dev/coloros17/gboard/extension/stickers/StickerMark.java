package dev.coloros17.gboard.extension.stickers;

import android.graphics.*;
import android.graphics.drawable.Icon;

/** Stacked sticker sheets with a transparent four-point sparkle, also legible when tinted. */
final class StickerMark {
    private static Icon cached;

    static Icon icon() {
        if (cached == null) {
            Bitmap image = draw(0xff178e91, 0xff4856c9);
            image.setDensity(640);
            cached = Icon.createWithBitmap(image);
        }
        return cached;
    }

    static Bitmap draw(int start, int end) {
        Bitmap image = Bitmap.createBitmap(96, 96, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(image);
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setShader(new LinearGradient(18, 8, 76, 90, start, end, Shader.TileMode.CLAMP));
        canvas.save();
        canvas.rotate(-12, 42, 54);
        canvas.drawRoundRect(8, 19, 75, 87, 18, 18, p);
        canvas.restore();
        Paint erase = new Paint(Paint.ANTI_ALIAS_FLAG);
        erase.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.CLEAR));
        canvas.drawRoundRect(16, 0, 96, 82, 21, 21, erase);
        canvas.drawRoundRect(22, 7, 90, 76, 17, 17, p);
        Path star = new Path();
        star.moveTo(56, 16);
        star.cubicTo(59, 34, 63, 38, 81, 41);
        star.cubicTo(63, 44, 59, 48, 56, 66);
        star.cubicTo(53, 48, 49, 44, 31, 41);
        star.cubicTo(49, 38, 53, 34, 56, 16);
        star.close();
        canvas.drawPath(star, erase);
        return image;
    }
}
