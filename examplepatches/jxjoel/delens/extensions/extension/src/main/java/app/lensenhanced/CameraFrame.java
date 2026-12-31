// SPDX-License-Identifier: GPL-3.0-only
package app.lensenhanced;

import android.graphics.*;
import android.util.Size;
import java.util.List;

/** Preview, shutter and detector share one rear-camera NV21 stream and rotation. */
final class CameraFrame {
    final int width, height, rotation, displayWidth, displayHeight;
    CameraFrame(int w, int h, int angle) {
        width = w;
        height = h;
        rotation = angle;
        displayWidth = angle % 180 == 0 ? w : h;
        displayHeight = angle % 180 == 0 ? h : w;
    }

    static Size choose(List<Size> supported) {
        Size best = null;
        double distance = Double.MAX_VALUE;
        int area = 0;
        for (Size s : supported) {
            int w = s.getWidth(), h = s.getHeight();
            if (w < 2 || h < 2 || w % 2 != 0 || h % 2 != 0 || (long) w*h > 4000000L) continue;
            double diff = Math.abs(Math.max(w,h) / (double) Math.min(w,h) - 4.0 / 3);
            if (diff < distance || diff == distance && w*h > area) {
                distance = diff;
                best = s;
                area = w*h;
            }
        }
        return best;
    }

    Size fit(int availableWidth, int availableHeight) {
        double scale = Math.min(availableWidth / (double) displayWidth, availableHeight / (double) displayHeight);
        return new Size((int)Math.round(displayWidth * scale), (int)Math.round(displayHeight * scale));
    }

    private int index(int x, int y) {
        switch (rotation) {
            case 90: return x * height + height - 1 - y;
            case 180: return width * height - 1 - (y * width + x);
            case 270: return (width - 1 - x) * height + y;
            default: return y * width + x;
        }
    }

    byte[] luma(byte[] nv21) {
        int length = width * height;
        if (nv21 == null || nv21.length < length) throw new IllegalArgumentException();
        byte[] plane = new byte[length];
        for (int y = 0; y < height; y++) for (int x = 0; x < width; x++)
            plane[index(x,y)] = nv21[y*width+x];
        return plane;
    }

    // Camera preview callbacks are sensor-oriented even after setDisplayOrientation.
    // Convert the same field of view directly, without a second JPEG or EXIF rotation.
    Bitmap capture(byte[] nv21) {
        int size = width * height;
        if (nv21 == null || nv21.length < size + size/2) throw new IllegalArgumentException();
        int[] pixels = new int[size];
        for (int y = 0; y < height; y++) {
            int row = size + (y/2)*width;
            for (int x = 0; x < width; x++) {
                int uv = row + (x & ~1);
                int v = (nv21[uv] & 255) - 128, u = (nv21[uv+1] & 255) - 128;
                int l = 298 * Math.max(0, (nv21[y*width+x] & 255) - 16) + 128;
                pixels[index(x,y)] = Color.rgb(channel(l + 409*v), channel(l - 100*u - 208*v), channel(l + 516*u));
            }
        }
        return Bitmap.createBitmap(pixels, displayWidth, displayHeight, Bitmap.Config.ARGB_8888);
    }
    private static int channel(int value) { return Math.max(0, Math.min(255, value >> 8)); }
}
