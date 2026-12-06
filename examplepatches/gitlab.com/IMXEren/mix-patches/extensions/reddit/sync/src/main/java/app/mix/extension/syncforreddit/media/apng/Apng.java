/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */
package app.mix.extension.syncforreddit.media.apng;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.BitmapShader;
import android.graphics.Canvas;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffXfermode;
import android.graphics.Rect;
import android.graphics.Shader;

import java.io.ByteArrayOutputStream;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.zip.CRC32;

/**
 * Animated PNGs. Android draws only an APNG's first frame, so the file is parsed once, keeping each frame's
 * compressed data, and frames are drawn one at a time as they are shown, the way GIF players do.
 */
final class Apng {
    private static final byte[] SIGNATURE = {(byte) 0x89, 'P', 'N', 'G', '\r', '\n', 0x1a, '\n'};
    // Enough to reach the animation chunk, which comes before the image data.
    static final int HEAD_BYTES = 4096;
    private static final int MAX_FRAMES = 1000;
    // Frames are drawn on a canvas the image's size, 16 MB at most.
    private static final long MAX_PIXELS = 2048L * 2048;
    private static final int DISPOSE_BACKGROUND = 1;
    private static final int DISPOSE_PREVIOUS = 2;
    private static final int BLEND_SOURCE = 0;
    // Browsers play frames shorter than this at 100 ms.
    private static final int MIN_DELAY_MS = 11;
    private static final int DEFAULT_DELAY_MS = 100;

    private Apng() {
    }

    /** Whether the start of a PNG, [head], names more than one frame. */
    static boolean animated(byte[] head, int length) {
        if (length < SIGNATURE.length || !startsWithSignature(head)) return false;
        String text = new String(head, 0, length, StandardCharsets.ISO_8859_1);
        int at = text.indexOf("acTL");
        return at >= 0 && at + 8 <= length && ByteBuffer.wrap(head, at + 4, 4).getInt() > 1;
    }

    private static boolean startsWithSignature(byte[] data) {
        for (int i = 0; i < SIGNATURE.length; i++) if (data[i] != SIGNATURE[i]) return false;
        return true;
    }

    private static final class Frame {
        int width, height, x, y, delayMs, dispose, blend;
        final List<byte[]> data = new ArrayList<>();
    }

    /** A parsed APNG: its frames still compressed, so it costs about the file's size. */
    static final class Animation {
        final int width, height, plays, bytes;
        private final byte[] header;
        private final List<byte[]> shared;
        private final List<Frame> frames;

        private Animation(int width, int height, int plays, int bytes, byte[] header, List<byte[]> shared, List<Frame> frames) {
            this.width = width;
            this.height = height;
            this.plays = plays;
            this.bytes = bytes;
            this.header = header;
            this.shared = shared;
            this.frames = frames;
        }

        int frameCount() {
            return frames.size();
        }

        int delayMs(int frame) {
            return frames.get(frame).delayMs;
        }
    }

    /** The APNG [data] parsed, or null when it isn't one or can't be read. */
    static Animation parse(byte[] data) {
        if (data.length < SIGNATURE.length || !startsWithSignature(data)) return null;
        ByteBuffer buffer = ByteBuffer.wrap(data);
        buffer.position(SIGNATURE.length);
        byte[] header = null;
        List<byte[]> shared = new ArrayList<>();
        List<Frame> frames = new ArrayList<>();
        Frame current = null;
        int plays = 0;
        boolean animated = false;
        while (buffer.remaining() >= 12) {
            int length = buffer.getInt();
            if (length < 0 || length > buffer.remaining() - 8) return null;
            byte[] type = new byte[4];
            buffer.get(type);
            byte[] body = new byte[length];
            buffer.get(body);
            buffer.getInt();
            String name = new String(type, StandardCharsets.ISO_8859_1);
            switch (name) {
                case "IHDR" -> header = body;
                case "acTL" -> {
                    animated = true;
                    plays = ByteBuffer.wrap(body, 4, 4).getInt();
                }
                case "fcTL" -> {
                    if (frames.size() >= MAX_FRAMES) return null;
                    ByteBuffer control = ByteBuffer.wrap(body);
                    current = new Frame();
                    control.getInt();
                    current.width = control.getInt();
                    current.height = control.getInt();
                    current.x = control.getInt();
                    current.y = control.getInt();
                    int numerator = control.getShort() & 0xffff;
                    int denominator = control.getShort() & 0xffff;
                    int delay = numerator * 1000 / (denominator == 0 ? 100 : denominator);
                    current.delayMs = delay < MIN_DELAY_MS ? DEFAULT_DELAY_MS : delay;
                    current.dispose = control.get();
                    current.blend = control.get();
                    frames.add(current);
                }
                // The default image is the first frame only when a frame control comes before it.
                case "IDAT" -> {
                    if (current != null) current.data.add(body);
                }
                case "fdAT" -> {
                    if (current != null && length > 4) {
                        byte[] stripped = new byte[length - 4];
                        System.arraycopy(body, 4, stripped, 0, stripped.length);
                        current.data.add(stripped);
                    }
                }
                case "IEND" -> buffer.position(buffer.limit());
                default -> {
                    // Palette, transparency and colour chunks apply to every frame.
                    if (current == null && Character.isLowerCase(name.charAt(0)) || "PLTE".equals(name)) shared.add(chunk(type, body));
                }
            }
        }
        if (!animated || header == null || frames.size() < 2) return null;
        int width = ByteBuffer.wrap(header).getInt();
        int height = ByteBuffer.wrap(header).getInt(4);
        if (width <= 0 || height <= 0 || (long) width * height > MAX_PIXELS) return null;
        for (Frame frame : frames) {
            if (frame.data.isEmpty() || frame.width <= 0 || frame.height <= 0
                    || frame.x < 0 || frame.y < 0 || frame.x + frame.width > width || frame.y + frame.height > height) return null;
        }
        return new Animation(width, height, plays, data.length, header, shared, frames);
    }

    /**
     * Draws an animation's frames in order onto one reused canvas, as each needs its predecessors. Its
     * output alternates between two bitmaps, so one can be shown while the next is drawn. One thread at a time.
     */
    static final class Player {
        private final Animation animation;
        private final Bitmap canvasBitmap;
        private final Canvas canvas;
        private final Bitmap[] outputs = new Bitmap[2];
        private final Canvas[] outputCanvases = new Canvas[2];
        private final boolean circle;
        private final Paint clear = new Paint();
        private final Paint source = new Paint();
        private final Paint scaled = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
        private final Rect bounds;
        private Bitmap previous;
        private int next;
        private int output;
        // What the frame just drawn leaves behind for the next one.
        private Frame disposing;

        /** Frames [size] pixels square and cropped to a circle when [circle], else with the longer side at most [size]. */
        Player(Animation animation, int size, boolean circle) {
            this.animation = animation;
            this.circle = circle;
            canvasBitmap = Bitmap.createBitmap(animation.width, animation.height, Bitmap.Config.ARGB_8888);
            canvas = new Canvas(canvasBitmap);
            clear.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.CLEAR));
            source.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.SRC));
            int width, height;
            if (circle) {
                width = height = Math.min(size, Math.min(animation.width, animation.height));
                BitmapShader shader = new BitmapShader(canvasBitmap, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP);
                float scale = (float) width / Math.min(animation.width, animation.height);
                Matrix matrix = new Matrix();
                matrix.setScale(scale, scale);
                matrix.postTranslate((width - animation.width * scale) / 2f, (height - animation.height * scale) / 2f);
                shader.setLocalMatrix(matrix);
                scaled.setShader(shader);
            } else {
                float scale = Math.min(1f, (float) size / Math.max(animation.width, animation.height));
                width = Math.max(1, Math.round(animation.width * scale));
                height = Math.max(1, Math.round(animation.height * scale));
            }
            bounds = new Rect(0, 0, width, height);
            for (int i = 0; i < outputs.length; i++) {
                outputs[i] = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
                outputCanvases[i] = new Canvas(outputs[i]);
            }
        }

        /** The frame that [render] draws next. */
        int nextFrame() {
            return next;
        }

        /** Draws the next frame and returns it, or null when a frame can't be read. */
        Bitmap render() {
            Frame frame = animation.frames.get(next);
            if (next == 0) {
                // Each play starts from a transparent canvas.
                canvas.drawColor(0, PorterDuff.Mode.CLEAR);
                disposing = null;
            } else if (disposing != null) {
                Rect area = area(disposing);
                if (disposing.dispose == DISPOSE_BACKGROUND) canvas.drawRect(area, clear);
                else if (disposing.dispose == DISPOSE_PREVIOUS && previous != null) canvas.drawBitmap(previous, 0, 0, source);
            }
            if (frame.dispose == DISPOSE_PREVIOUS) {
                if (previous == null) previous = Bitmap.createBitmap(animation.width, animation.height, Bitmap.Config.ARGB_8888);
                new Canvas(previous).drawBitmap(canvasBitmap, 0, 0, source);
            }
            Bitmap image = decode(animation, frame);
            if (image == null) return null;
            if (frame.blend == BLEND_SOURCE) canvas.drawRect(area(frame), clear);
            canvas.drawBitmap(image, frame.x, frame.y, frame.blend == BLEND_SOURCE ? source : null);
            image.recycle();
            disposing = frame;
            next = (next + 1) % animation.frames.size();

            output = 1 - output;
            Canvas target = outputCanvases[output];
            target.drawColor(0, PorterDuff.Mode.CLEAR);
            if (circle) target.drawCircle(bounds.width() / 2f, bounds.height() / 2f, bounds.width() / 2f, scaled);
            else target.drawBitmap(canvasBitmap, null, bounds, scaled);
            return outputs[output];
        }

        int width() {
            return bounds.width();
        }

        int height() {
            return bounds.height();
        }

        private static Rect area(Frame frame) {
            return new Rect(frame.x, frame.y, frame.x + frame.width, frame.y + frame.height);
        }
    }

    /** One frame's image data rebuilt as a standalone PNG of the frame's size, decoded. */
    private static Bitmap decode(Animation animation, Frame frame) {
        ByteArrayOutputStream png = new ByteArrayOutputStream();
        png.write(SIGNATURE, 0, SIGNATURE.length);
        byte[] frameHeader = animation.header.clone();
        ByteBuffer.wrap(frameHeader).putInt(frame.width).putInt(frame.height);
        byte[] ihdr = chunk("IHDR".getBytes(StandardCharsets.ISO_8859_1), frameHeader);
        png.write(ihdr, 0, ihdr.length);
        for (byte[] chunk : animation.shared) png.write(chunk, 0, chunk.length);
        for (byte[] data : frame.data) {
            byte[] idat = chunk("IDAT".getBytes(StandardCharsets.ISO_8859_1), data);
            png.write(idat, 0, idat.length);
        }
        byte[] end = chunk("IEND".getBytes(StandardCharsets.ISO_8859_1), new byte[0]);
        png.write(end, 0, end.length);
        byte[] bytes = png.toByteArray();
        BitmapFactory.Options options = new BitmapFactory.Options();
        options.inPreferredConfig = Bitmap.Config.ARGB_8888;
        return BitmapFactory.decodeByteArray(bytes, 0, bytes.length, options);
    }

    private static byte[] chunk(byte[] type, byte[] body) {
        ByteBuffer chunk = ByteBuffer.allocate(12 + body.length);
        chunk.putInt(body.length).put(type).put(body);
        CRC32 crc = new CRC32();
        crc.update(type);
        crc.update(body);
        chunk.putInt((int) crc.getValue());
        return chunk.array();
    }
}
