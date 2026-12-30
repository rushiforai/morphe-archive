package app.morphe.extension.tiktok.stickers;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffXfermode;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * Parses and replays animated WebP frames with Android's bitmap decoder.
 *
 * <p>Portions adapted from Sticker Search's WebpFrames (MIT License, Copyright (c) 2026 Kris Garg).
 */
final class WebpFrames {
    private static final int MAX_FRAMES = 150;
    private static final int MAX_SIDE = 2048;

    private WebpFrames() {}

    static final class FrameInfo {
        final int x;
        final int y;
        final int w;
        final int h;
        final int durationMs;
        final boolean blend;
        final boolean clearAfter;
        final int dataStart;
        final int dataLength;

        FrameInfo(int x, int y, int w, int h, int durationMs, boolean blend, boolean clearAfter,
                  int dataStart, int dataLength) {
            this.x = x;
            this.y = y;
            this.w = w;
            this.h = h;
            this.durationMs = durationMs;
            this.blend = blend;
            this.clearAfter = clearAfter;
            this.dataStart = dataStart;
            this.dataLength = dataLength;
        }
    }

    static final class Parsed {
        final int width;
        final int height;
        final List<FrameInfo> frames;
        final boolean hasAnim;
        final boolean loopPresent;
        final int loopCount;
        final boolean hasAlphaFlag;

        Parsed(int width, int height, List<FrameInfo> frames, boolean hasAnim,
               boolean loopPresent, int loopCount, boolean hasAlphaFlag) {
            this.width = width;
            this.height = height;
            this.frames = frames;
            this.hasAnim = hasAnim;
            this.loopPresent = loopPresent;
            this.loopCount = loopCount;
            this.hasAlphaFlag = hasAlphaFlag;
        }
    }

    interface FrameCallback {
        void onFrame(int index, int total, Bitmap screen, int durationMs) throws Exception;
    }

    static boolean isAnimated(byte[] b) {
        return b != null && b.length > 21 && tag(b, 0).equals("RIFF") && tag(b, 8).equals("WEBP")
                && tag(b, 12).equals("VP8X") && (b[20] & 0x02) != 0;
    }

    static Parsed parse(byte[] b) {
        if (!isAnimated(b)) return null;
        int width = 0;
        int height = 0;
        boolean hasAnim = false;
        boolean loopPresent = false;
        int loopCount = 0;
        boolean hasAlphaFlag = false;
        List<FrameInfo> frames = new ArrayList<>();
        int pos = 12;
        while (pos + 8 <= b.length) {
            String name = tag(b, pos);
            int length = u32(b, pos + 4);
            int body = pos + 8;
            if (length < 0 || length > b.length - body) break;
            if ("VP8X".equals(name) && length >= 10) {
                int flags = b[body] & 0xff;
                hasAlphaFlag = (flags & 0x10) != 0;
                width = 1 + u24(b, body + 4);
                height = 1 + u24(b, body + 7);
            } else if ("ANIM".equals(name) && length >= 6) {
                hasAnim = true;
                loopPresent = true;
                loopCount = u16(b, body + 4);
            } else if ("ANMF".equals(name) && length >= 16) {
                int flags = b[body + 15] & 0xff;
                frames.add(new FrameInfo(
                        2 * u24(b, body),
                        2 * u24(b, body + 3),
                        1 + u24(b, body + 6),
                        1 + u24(b, body + 9),
                        u24(b, body + 12),
                        (flags & 0x02) == 0,
                        (flags & 0x01) != 0,
                        body + 16,
                        length - 16));
            }
            pos = body + length + (length & 1);
        }
        if (width < 1 || width > MAX_SIDE || height < 1 || height > MAX_SIDE || frames.isEmpty()) {
            return null;
        }
        for (FrameInfo frame : frames) {
            if (frame.x + frame.w > width || frame.y + frame.h > height) return null;
        }
        return new Parsed(width, height, frames, hasAnim, loopPresent, loopCount, hasAlphaFlag);
    }

    static byte[] standalone(byte[] b, FrameInfo frame) {
        int padded = frame.dataLength + (frame.dataLength & 1);
        ByteArrayOutputStream out = new ByteArrayOutputStream(30 + padded);
        writeAscii(out, "RIFF");
        le32(out, 4 + 18 + padded);
        writeAscii(out, "WEBP");
        writeAscii(out, "VP8X");
        le32(out, 10);
        out.write(0x10); // has transparency
        out.write(0);
        out.write(0);
        out.write(0);
        le24(out, frame.w - 1);
        le24(out, frame.h - 1);
        out.write(b, frame.dataStart, frame.dataLength);
        if ((frame.dataLength & 1) == 1) out.write(0);
        return out.toByteArray();
    }

    static Bitmap decodeFrame(byte[] b, FrameInfo frame) {
        try {
            byte[] standalone = standalone(b, frame);
            return BitmapFactory.decodeByteArray(standalone, 0, standalone.length);
        } catch (Throwable error) {
            return null;
        }
    }

    static boolean replay(byte[] b, FrameCallback callback) throws Exception {
        Parsed parsed = parse(b);
        if (parsed == null) return false;
        int total = Math.min(parsed.frames.size(), MAX_FRAMES);
        Bitmap screen = Bitmap.createBitmap(parsed.width, parsed.height, Bitmap.Config.ARGB_8888);
        try {
            Canvas canvas = new Canvas(screen);
            Paint erase = new Paint();
            erase.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.CLEAR));
            FrameInfo previous = null;
            for (int i = 0; i < total; i++) {
                FrameInfo frame = parsed.frames.get(i);
                if (previous != null && previous.clearAfter) {
                    canvas.drawRect(previous.x, previous.y,
                            previous.x + previous.w, previous.y + previous.h, erase);
                }
                byte[] standalone = standalone(b, frame);
                Bitmap patch = BitmapFactory.decodeByteArray(standalone, 0, standalone.length);
                if (patch == null) return false;
                try {
                    if (!frame.blend) {
                        canvas.drawRect(frame.x, frame.y,
                                frame.x + frame.w, frame.y + frame.h, erase);
                    }
                    canvas.drawBitmap(patch, frame.x, frame.y, null);
                } finally {
                    patch.recycle();
                }
                callback.onFrame(i, total, screen, frame.durationMs);
                previous = frame;
            }
            return true;
        } finally {
            screen.recycle();
        }
    }

    private static boolean isTag(byte[] b, int at, String value) {
        return at >= 0 && at + 4 <= b.length && value.equals(tag(b, at));
    }

    private static String tag(byte[] b, int at) {
        return new String(b, at, 4, StandardCharsets.US_ASCII);
    }

    private static int u16(byte[] b, int at) {
        return (b[at] & 0xff) | ((b[at + 1] & 0xff) << 8);
    }

    private static int u24(byte[] b, int at) {
        return (b[at] & 0xff) | ((b[at + 1] & 0xff) << 8) | ((b[at + 2] & 0xff) << 16);
    }

    private static int u32(byte[] b, int at) {
        return u24(b, at) | ((b[at + 3] & 0xff) << 24);
    }

    private static void writeAscii(ByteArrayOutputStream out, String value) {
        byte[] bytes = value.getBytes(StandardCharsets.US_ASCII);
        out.write(bytes, 0, bytes.length);
    }

    private static void le24(ByteArrayOutputStream out, int value) {
        out.write(value & 0xff);
        out.write((value >>> 8) & 0xff);
        out.write((value >>> 16) & 0xff);
    }

    private static void le32(ByteArrayOutputStream out, int value) {
        le24(out, value);
        out.write((value >>> 24) & 0xff);
    }
}
