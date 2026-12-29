package app.voidhack.extension.applemusic.canvas;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffXfermode;
import android.graphics.Rect;
import android.graphics.Shader;
import android.view.View;

/** Nửa dưới làm mờ: chụp khung hình thu nhỏ của video, làm nhoè rồi phóng to lại. */
final class BlurShade extends View {
    private final CanvasView video;
    private final Paint image = new Paint(Paint.FILTER_BITMAP_FLAG);
    private final Paint mask = new Paint();
    private final Rect full = new Rect();
    private Bitmap frame;
    private int[] pixels, temp;
    private volatile boolean frozen;
    private boolean drawn;

    /** Đứng yên ở khung hình hiện tại: không đọc lại video khi đang kéo hoặc chuyển cảnh. */
    void setFrozen(boolean on) {
        frozen = on;
    }

    BlurShade(Context c, CanvasView video) {
        super(c);
        this.video = video;
        // Vẽ lại mỗi khi video có khung mới, nên lớp mờ chạy đúng tốc độ của Canvas.
        video.onFrame = () -> {
            if (!frozen) invalidate();
        };
        mask.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.DST_IN));
    }

    @Override protected void onSizeChanged(int w, int h, int oldW, int oldH) {
        if (w < 40 || h < 40) return;
        full.set(0, 0, w, h);
        frame = Bitmap.createBitmap(w / 20, h / 20, Bitmap.Config.ARGB_8888);
        pixels = new int[frame.getWidth() * frame.getHeight()];
        temp = new int[pixels.length];
        // Trong suốt ở phần trên, mờ hẳn từ khoảng 66% chiều cao.
        mask.setShader(new LinearGradient(0, h * 0.48f, 0, h * 0.66f, 0x00000000, 0xFF000000, Shader.TileMode.CLAMP));
    }

    @Override protected void onDraw(Canvas canvas) {
        if (frame == null) return;
        // Đã mờ hẳn thì không vẽ, đỡ tốn pin.
        if (video.playing && getAlpha() > 0f) {
            // Đang đóng băng thì vẽ lại khung đã làm mờ gần nhất, không đọc video nữa.
            if (!frozen || !drawn) {
                video.getBitmap(frame);
                blur();
                drawn = true;
            }
            int layer = canvas.saveLayer(0, 0, getWidth(), getHeight(), null);
            canvas.drawBitmap(frame, null, full, image);
            canvas.drawColor(0x66000000);
            canvas.drawRect(full, mask);
            canvas.restoreToCount(layer);
        }
    }

    private void blur() {
        int w = frame.getWidth(), h = frame.getHeight();
        frame.getPixels(pixels, 0, w, 0, 0, w, h);
        for (int pass = 0; pass < 2; pass++) {
            average(pixels, temp, w, h, 1, w);
            average(temp, pixels, h, w, w, 1);
        }
        frame.setPixels(pixels, 0, w, 0, 0, w, h);
    }

    private static void average(int[] from, int[] to, int length, int lines, int step, int lineStep) {
        final int radius = 3;
        for (int line = 0; line < lines; line++) {
            for (int i = 0; i < length; i++) {
                int r = 0, g = 0, b = 0;
                for (int k = -radius; k <= radius; k++) {
                    int p = from[line * lineStep + Math.max(0, Math.min(length - 1, i + k)) * step];
                    r += (p >> 16) & 255;
                    g += (p >> 8) & 255;
                    b += p & 255;
                }
                int n = radius * 2 + 1;
                to[line * lineStep + i * step] = 0xFF000000 | (r / n) << 16 | (g / n) << 8 | (b / n);
            }
        }
    }
}
