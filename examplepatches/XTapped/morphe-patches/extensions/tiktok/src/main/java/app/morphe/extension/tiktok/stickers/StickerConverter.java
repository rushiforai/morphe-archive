package app.morphe.extension.tiktok.stickers;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.media.MediaMetadataRetriever;
import android.os.Build;
import android.os.SystemClock;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Converts a downloaded sticker into the animated 512 x 512 WebP container WhatsApp accepts.
 *
 * <p>Static pictures become two identical full-canvas ANMF frames. Valid animated WebPs are
 * reused (with EXIF removed); other animations are replayed, fitted, re-encoded and reassembled
 * with dispose/blend handling. GIF and MP4 sources are decoded with the framework only.
 *
 * <p>Conversion logic is adapted in part from Sticker Search (MIT License, Copyright (c) 2026
 * Kris Garg).
 */
final class StickerConverter {
    static final int SIDE = 512;
    static final int TRAY_SIDE = 96;
    static final int MAX_INPUT_BYTES = 40 * 1024 * 1024;
    static final int MAX_SOURCE_SIDE = 4096;
    static final int MAX_SOURCE_PIXELS = 16_000_000;
    static final int MAX_FRAMES = 150;
    static final int MAX_VIDEO_FRAMES = 30;
    static final int STILL_FRAME_MS = 3_000;

    private static final int[] STATIC_QUALITIES = {80, 72, 64, 56, 48, 40, 32, 24, 16, 10, 1};
    private static final int ANIM_QUALITY = 65;
    private static final int[] LADDER_QUALITY = {65, 58, 50, 42, 35, 28, 20, 58, 48, 38, 48, 38, 28, 38, 28, 18, 20, 12};
    private static final int[] LADDER_EVERY = {1, 1, 1, 1, 1, 1, 1, 2, 2, 2, 3, 3, 3, 4, 4, 6, 6, 8};
    private static final Paint FIT_PAINT = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
    private static final Object PHASE_LOCK = new Object();
    private static final java.util.Map<String, long[]> PHASES = new java.util.HashMap<>();

    private StickerConverter() {}

    static void addPhase(String name, long elapsedMs) {
        if (elapsedMs < 0) return;
        synchronized (PHASE_LOCK) {
            long[] value = PHASES.get(name);
            if (value == null) {
                value = new long[2];
                PHASES.put(name, value);
            }
            value[0] += elapsedMs;
            value[1]++;
        }
    }

    static String drainPhaseSummary() {
        synchronized (PHASE_LOCK) {
            StringBuilder out = new StringBuilder();
            for (java.util.Map.Entry<String, long[]> entry : PHASES.entrySet()) {
                out.append(' ').append(entry.getKey()).append('=')
                        .append(entry.getValue()[0]).append("ms/").append(entry.getValue()[1]);
            }
            PHASES.clear();
            return out.toString();
        }
    }

    static final class Converted {
        final byte[] webp;
        final String format;
        final String path;

        Converted(byte[] webp, String format, String path) {
            this.webp = webp;
            this.format = format;
            this.path = path;
        }
    }

    private static final class StopPass extends RuntimeException {}

    private interface FrameConsumer {
        /** Receives a source-resolution frame; the consumer fits it only when it is kept. */
        void onFrame(Bitmap frame, int durationMs) throws Exception;
    }

    /** Reuses one 512 px canvas while fitting kept source frames instead of allocating per frame. */
    private static final class FitBuffer {
        Bitmap bitmap;
        Canvas canvas;

        Bitmap fit(Bitmap source) {
            if (source.getWidth() == SIDE && source.getHeight() == SIDE) return source;
            if (bitmap == null) {
                bitmap = Bitmap.createBitmap(SIDE, SIDE, Bitmap.Config.ARGB_8888);
                canvas = new Canvas(bitmap);
            }
            bitmap.eraseColor(Color.TRANSPARENT);
            drawFitted(canvas, bitmap, source);
            return bitmap;
        }

        void recycle() {
            if (bitmap != null) {
                bitmap.recycle();
                bitmap = null;
            }
            canvas = null;
        }
    }

    private interface FrameSource {
        int frameCount();
        void render(StickerCancellation cancellation, FrameConsumer consumer) throws Exception;
    }

    /** Converts one input file to a validated animated 512 x 512 WebP. */
    static Converted convert(byte[] input, File workDir, StickerCancellation cancellation) throws Exception {
        long started = SystemClock.elapsedRealtime();
        try {
            return convertInternal(input, workDir, cancellation);
        } finally {
            addPhase("all", SystemClock.elapsedRealtime() - started);
        }
    }

    private static Converted convertInternal(byte[] input, File workDir, StickerCancellation cancellation)
            throws Exception {
        cancellation.throwIfCancelled();
        if (input == null || input.length == 0) throw new StickerException("Sticker image is empty.");
        if (input.length > MAX_INPUT_BYTES) throw new StickerException("Sticker image is too large.");

        if (isWebp(input)) {
            if (WebpFrames.isAnimated(input)) {
                return convertAnimatedWebp(input, cancellation);
            }
            // A 512 px still WebP already carries a complete compressed image chunk. Wrapping
            // that chunk directly avoids a decode/encode round trip for the common sticker case.
            long wrapStart = SystemClock.elapsedRealtime();
            byte[] wrapped = tryWrapStillWebp(input, cancellation);
            addPhase("still-wrap", SystemClock.elapsedRealtime() - wrapStart);
            if (wrapped != null) return new Converted(wrapped, "webp", "still-webp-wrap");
            long decodeStart = SystemClock.elapsedRealtime();
            Bitmap source = decodeStatic(input);
            addPhase("still-decode", SystemClock.elapsedRealtime() - decodeStart);
            return new Converted(convertStill(source, cancellation), "webp", "still-webp");
        }
        if (isPng(input)) {
            if (isApng(input)) throw new StickerException("Animated PNG stickers aren't supported.");
            return new Converted(convertStill(decodeStatic(input), cancellation), "png", "still-png");
        }
        if (isJpeg(input)) {
            return new Converted(convertStill(decodeStatic(input), cancellation), "jpeg", "still-jpeg");
        }
        if (isGif(input)) {
            return new Converted(convertGif(input, cancellation), "gif", "gif");
        }
        if (isVideo(input)) {
            return new Converted(convertVideo(input, workDir, cancellation), "video", "video");
        }
        throw new StickerException("This sticker format isn't supported.");
    }

    private static boolean isWebp(byte[] b) {
        return b.length >= 12 && b[0] == 'R' && b[1] == 'I' && b[2] == 'F' && b[3] == 'F'
                && b[8] == 'W' && b[9] == 'E' && b[10] == 'B' && b[11] == 'P';
    }

    private static boolean isPng(byte[] b) {
        return b.length >= 8 && (b[0] & 0xff) == 0x89 && b[1] == 0x50 && b[2] == 0x4e
                && b[3] == 0x47 && b[4] == 0x0d && b[5] == 0x0a && b[6] == 0x1a && b[7] == 0x0a;
    }

    private static boolean isApng(byte[] b) {
        int pos = 8;
        while (pos + 12 <= b.length) {
            long length = readU32BE(b, pos);
            if (length > b.length - pos - 12) break;
            String type = ascii(b, pos + 4, 4);
            if ("acTL".equals(type)) return true;
            if ("IEND".equals(type)) return false;
            pos += 12 + (int) length;
        }
        return false;
    }

    private static boolean isJpeg(byte[] b) {
        return b.length >= 3 && (b[0] & 0xff) == 0xff && (b[1] & 0xff) == 0xd8
                && (b[2] & 0xff) == 0xff;
    }

    private static boolean isGif(byte[] b) {
        return b.length >= 6 && b[0] == 'G' && b[1] == 'I' && b[2] == 'F'
                && b[3] == '8' && (b[4] == '7' || b[4] == '9') && b[5] == 'a';
    }

    private static boolean isVideo(byte[] b) {
        if (b.length >= 12) {
            String box = ascii(b, 4, 4);
            if ("ftyp".equals(box) || "moov".equals(box) || "mdat".equals(box)) return true;
            if ((b[0] & 0xff) == 0x1a && (b[1] & 0xff) == 0x45
                    && (b[2] & 0xff) == 0xdf && (b[3] & 0xff) == 0xa3) return true;
        }
        return false;
    }

    // ---- still images ----

    private static Bitmap decodeStatic(byte[] input) throws StickerException {
        BitmapFactory.Options bounds = new BitmapFactory.Options();
        bounds.inJustDecodeBounds = true;
        BitmapFactory.decodeByteArray(input, 0, input.length, bounds);
        int w = bounds.outWidth;
        int h = bounds.outHeight;
        if (w <= 0 || h <= 0) throw new StickerException("Could not read sticker image.");
        if (w > MAX_SOURCE_SIDE || h > MAX_SOURCE_SIDE || (long) w * h > MAX_SOURCE_PIXELS) {
            throw new StickerException("Sticker image is too large.");
        }
        int step = 1;
        while (Math.max(w, h) / (step * 2) >= SIDE) step *= 2;
        BitmapFactory.Options options = new BitmapFactory.Options();
        options.inSampleSize = step;
        options.inPreferredConfig = Bitmap.Config.ARGB_8888;
        Bitmap source;
        try {
            source = BitmapFactory.decodeByteArray(input, 0, input.length, options);
        } catch (Throwable error) {
            throw new StickerException("Could not read sticker image.", error);
        }
        if (source == null) throw new StickerException("Could not read sticker image.");
        Bitmap fitted = fitToCanvas(source);
        source.recycle();
        return fitted;
    }

    private static Bitmap fitToCanvas(Bitmap source) {
        Bitmap frame = Bitmap.createBitmap(SIDE, SIDE, Bitmap.Config.ARGB_8888);
        frame.eraseColor(Color.TRANSPARENT);
        if (source != null) drawFitted(new Canvas(frame), frame, source);
        return frame;
    }

    private static void drawFitted(Canvas canvas, Bitmap frame, Bitmap source) {
        float scale = Math.min(SIDE / (float) source.getWidth(), SIDE / (float) source.getHeight());
        float dw = Math.max(1f, source.getWidth() * scale);
        float dh = Math.max(1f, source.getHeight() * scale);
        float left = (frame.getWidth() - dw) / 2f;
        float top = (frame.getHeight() - dh) / 2f;
        canvas.drawBitmap(source, null, new RectF(left, top, left + dw, top + dh), FIT_PAINT);
    }

    private static byte[] tryWrapStillWebp(byte[] input, StickerCancellation cancellation)
            throws StickerCancelledException {
        try {
            int[] size = WebpWriter.stillSize(input);
            if (size == null) {
                addPhase("wrapfail-nosize", 0);
                return null;
            }
            if (size[0] != SIDE || size[1] != SIDE) {
                addPhase("wrapfail-dim-" + size[0] + "x" + size[1], 0);
                return null;
            }
            byte[] data = WebpWriter.frameData(input);
            if (data == null || data.length == 0) {
                addPhase("wrapfail-data", 0);
                return null;
            }
            List<WebpWriter.Frame> frames = Arrays.asList(
                    new WebpWriter.Frame(data, STILL_FRAME_MS),
                    new WebpWriter.Frame(data, STILL_FRAME_MS));
            if (WebpWriter.assembledSize(frames) > StickerContract.MAX_ANIMATED_WEBP_BYTES) {
                addPhase("wrapfail-big", 0);
                return null;
            }
            byte[] out = WebpWriter.assemble(SIDE, SIDE, frames, null);
            if (out.length > StickerContract.MAX_ANIMATED_WEBP_BYTES) {
                addPhase("wrapfail-outbig", 0);
                return null;
            }
            long validateStart = SystemClock.elapsedRealtime();
            validateDuplicateFrames(out, cancellation);
            addPhase("still-wrap-validate", SystemClock.elapsedRealtime() - validateStart);
            addPhase("wrap-ok", 0);
            return out;
        } catch (StickerCancelledException cancelled) {
            throw cancelled;
        } catch (Throwable unavailable) {
            addPhase("wrapfail-" + unavailable.getClass().getSimpleName(), 0);
            return null;
        }
    }

    private static byte[] convertStill(Bitmap frame, StickerCancellation cancellation) throws Exception {
        try {
            for (int quality : STATIC_QUALITIES) {
                cancellation.throwIfCancelled();
                long encodeStart = SystemClock.elapsedRealtime();
                byte[] still = encodeWebp(frame, quality);
                addPhase("still-encode", SystemClock.elapsedRealtime() - encodeStart);
                byte[] data = WebpWriter.frameData(still);
                if (data == null) continue;
                WebpWriter.Frame a = new WebpWriter.Frame(data, STILL_FRAME_MS);
                WebpWriter.Frame b = new WebpWriter.Frame(data, STILL_FRAME_MS);
                List<WebpWriter.Frame> frames = Arrays.asList(a, b);
                if (WebpWriter.assembledSize(frames) > StickerContract.MAX_ANIMATED_WEBP_BYTES) continue;
                byte[] out = WebpWriter.assemble(SIDE, SIDE, frames, null);
                if (out.length > StickerContract.MAX_ANIMATED_WEBP_BYTES) continue;
                long validateStart = SystemClock.elapsedRealtime();
                validateDuplicateFrames(out, cancellation);
                addPhase("still-validate", SystemClock.elapsedRealtime() - validateStart);
                return out;
            }
            throw new StickerException("Could not convert sticker image.");
        } finally {
            frame.recycle();
        }
    }

    private static byte[] encodeWebp(Bitmap bitmap, int quality) throws StickerException {
        ByteArrayOutputStream out = new ByteArrayOutputStream(64 * 1024);
        Bitmap.CompressFormat format = Build.VERSION.SDK_INT >= 30
                ? Bitmap.CompressFormat.WEBP_LOSSY : Bitmap.CompressFormat.WEBP;
        boolean ok = bitmap.compress(format, quality, out);
        byte[] bytes = out.toByteArray();
        if (!ok || bytes.length == 0) throw new StickerException("Could not encode sticker image.");
        return bytes;
    }

    // ---- animated WebP ----

    private static Converted convertAnimatedWebp(byte[] input, StickerCancellation cancellation)
            throws Exception {
        WebpFrames.Parsed parsed = WebpFrames.parse(input);
        if (parsed == null) throw new StickerException("Could not read animated sticker.");
        if (parsed.frames.size() > MAX_FRAMES) throw new StickerException("Animation has too many frames.");
        addPhase("anim-in-" + parsed.frames.size(), 0);

        if (isReusableAnimation(input, parsed)) {
            byte[] stripped = WebpWriter.replaceExif(input, null);
            if (stripped.length <= StickerContract.MAX_ANIMATED_WEBP_BYTES) {
                WebpFrames.Parsed strippedParsed = WebpFrames.parse(stripped);
                if (strippedParsed != null && isReusableAnimation(stripped, strippedParsed)) {
                    try {
                        // Validate the stripped output once (container + sampled frame decodes).
                        validateOutput(stripped, cancellation);
                        return new Converted(stripped, "webp", "anim-webp-reuse");
                    } catch (StickerCancelledException cancelled) {
                        throw cancelled;
                    } catch (StickerException fallBackToEncode) {
                        // Fall through to a full re-encode if stripping changed validity.
                    }
                }
            }
        }

        // If every frame already covers the full 512 px canvas as a standalone image chunk,
        // rebuild the container without decoding/re-encoding frame pixels (normalizes
        // loop/durations, removes EXIF, and trims frames if the file is over the byte cap).
        if (parsed.width == SIDE && parsed.height == SIDE && hasFullCanvasReplaceFrames(parsed)) {
            try {
                byte[] rebuilt = rebuildFullCanvasAnimation(input, parsed, cancellation);
                return new Converted(rebuilt, "webp", "anim-webp-rewrite");
            } catch (StickerCancelledException cancelled) {
                throw cancelled;
            } catch (StickerException tooLarge) {
                // Fall through to re-encode with frame dropping/quality reduction.
            }
        }

        final int frameCount = parsed.frames.size();
        final boolean direct = hasFullCanvasReplaceFrames(parsed);
        FrameSource source = new FrameSource() {
            @Override
            public int frameCount() {
                return frameCount;
            }

            @Override
            public void render(StickerCancellation cancel, FrameConsumer consumer) throws Exception {
                cancel.throwIfCancelled();
                if (direct) {
                    for (WebpFrames.FrameInfo frame : parsed.frames) {
                        cancel.throwIfCancelled();
                        Bitmap raw = WebpFrames.decodeFrame(input, frame);
                        if (raw == null) throw new StickerException("Could not read animated sticker.");
                        try {
                            consumer.onFrame(raw, frame.durationMs);
                        } finally {
                            raw.recycle();
                        }
                    }
                    return;
                }
                boolean ok = WebpFrames.replay(input, new WebpFrames.FrameCallback() {
                    @Override
                    public void onFrame(int index, int total, Bitmap screen, int durationMs) throws Exception {
                        cancel.throwIfCancelled();
                        // The replay screen is reused synchronously; encodeAnimated fits it
                        // only for kept frames and encodes before this callback returns.
                        consumer.onFrame(screen, durationMs);
                    }
                });
                if (!ok) throw new StickerException("Could not read animated sticker.");
            }
        };
        String path = "anim-encode-" + parsed.width + "x" + parsed.height
                + (direct ? "-direct" : "-composite");
        return new Converted(encodeAnimated(source, cancellation), "webp", path);
    }

    private static boolean hasFullCanvasReplaceFrames(WebpFrames.Parsed parsed) {
        if (parsed == null || parsed.frames.size() < 2) return false;
        int width = parsed.width;
        int height = parsed.height;
        for (WebpFrames.FrameInfo frame : parsed.frames) {
            if (frame.x != 0 || frame.y != 0 || frame.w != width || frame.h != height
                    || frame.blend) {
                return false;
            }
        }
        return true;
    }

    private static byte[] rebuildFullCanvasAnimation(byte[] input, WebpFrames.Parsed parsed,
                                                     StickerCancellation cancellation)
            throws StickerException, StickerCancelledException {
        if (!hasFullCanvasReplaceFrames(parsed) || parsed.width != SIDE || parsed.height != SIDE
                || parsed.frames.size() > MAX_FRAMES) {
            throw new StickerException("Could not rebuild sticker animation.");
        }
        List<WebpWriter.Frame> frames = new ArrayList<>(parsed.frames.size());
        for (WebpFrames.FrameInfo frame : parsed.frames) {
            if (frame.dataLength <= 0 || frame.dataStart < 0
                    || frame.dataStart + frame.dataLength > input.length) {
                throw new StickerException("Could not rebuild sticker animation.");
            }
            byte[] data = new byte[frame.dataLength];
            System.arraycopy(input, frame.dataStart, data, 0, frame.dataLength);
            frames.add(new WebpWriter.Frame(data, Math.max(WebpWriter.MIN_FRAME_MS, frame.durationMs)));
        }
        // Trim compressed frames (merging durations) rather than re-encoding pixels when the
        // original is simply over the 500 KB WhatsApp cap.
        while (WebpWriter.assembledSize(frames) > StickerContract.MAX_ANIMATED_WEBP_BYTES
                && frames.size() > 2) {
            List<WebpWriter.Frame> reduced = new ArrayList<>((frames.size() + 1) / 2);
            for (int i = 0; i < frames.size(); i++) {
                WebpWriter.Frame frame = frames.get(i);
                if ((i & 1) == 0) {
                    reduced.add(new WebpWriter.Frame(frame.data, frame.durationMs));
                } else {
                    reduced.get(reduced.size() - 1).durationMs += frame.durationMs;
                }
            }
            frames = reduced;
        }
        if (WebpWriter.assembledSize(frames) > StickerContract.MAX_ANIMATED_WEBP_BYTES) {
            throw new StickerException("Sticker animation is too large.");
        }
        int[] durations = new int[frames.size()];
        for (int i = 0; i < frames.size(); i++) durations[i] = frames.get(i).durationMs;
        int[] legal = WebpWriter.legalDurations(durations);
        for (int i = 0; i < frames.size(); i++) frames.get(i).durationMs = legal[i];
        if (WebpWriter.assembledSize(frames) > StickerContract.MAX_ANIMATED_WEBP_BYTES) {
            throw new StickerException("Sticker animation is too large.");
        }
        byte[] out = WebpWriter.assemble(SIDE, SIDE, frames, null);
        if (out.length > StickerContract.MAX_ANIMATED_WEBP_BYTES) {
            throw new StickerException("Sticker animation is too large.");
        }
        validateOutput(out, cancellation);
        return out;
    }

    private static boolean isReusableAnimation(byte[] bytes, WebpFrames.Parsed parsed) {
        if (parsed == null || parsed.width != SIDE || parsed.height != SIDE) return false;
        if (bytes.length > StickerContract.MAX_ANIMATED_WEBP_BYTES) return false;
        if (parsed.frames.size() < 2 || parsed.frames.size() > MAX_FRAMES) return false;
        if (!parsed.hasAnim || !parsed.loopPresent || parsed.loopCount != 0) return false;
        int total = 0;
        for (WebpFrames.FrameInfo frame : parsed.frames) {
            if (frame.durationMs < WebpWriter.MIN_FRAME_MS) return false;
            total += frame.durationMs;
        }
        return total <= WebpWriter.MAX_TOTAL_MS;
    }

    // ---- GIF ----

    private static final class GifFrame {
        int x;
        int y;
        int w;
        int h;
        int disposal;
        int delayMs;
        int transparentIndex = -1;
        boolean interlaced;
        int[] palette;
        byte[] indices;
    }

    private static final class GifImage {
        int width;
        int height;
        List<GifFrame> frames;
    }

    private static byte[] convertGif(byte[] input, StickerCancellation cancellation) throws Exception {
        final GifImage gif = parseGif(input);
        if (gif.frames.isEmpty()) throw new StickerException("Could not read sticker animation.");
        if (gif.frames.size() == 1) {
            GifFrame only = gif.frames.get(0);
            int[] pixels = new int[gif.width * gif.height];
            drawGifFramePixels(pixels, gif.width, gif.height, only);
            Bitmap logical = bitmapFromPixels(pixels, gif.width, gif.height);
            Bitmap fitted;
            if (gif.width == SIDE && gif.height == SIDE) {
                fitted = logical;
            } else {
                fitted = fitToCanvas(logical);
                logical.recycle();
            }
            return convertStill(fitted, cancellation);
        }
        if (gif.frames.size() > MAX_FRAMES) throw new StickerException("Animation has too many frames.");
        FrameSource source = new FrameSource() {
            @Override
            public int frameCount() {
                return gif.frames.size();
            }

            @Override
            public void render(StickerCancellation cancel, FrameConsumer consumer) throws Exception {
                final int width = gif.width;
                final int height = gif.height;
                int[] logical = new int[width * height];
                int[] previous = null;
                GifFrame prior = null;
                Bitmap rendered = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
                try {
                    for (GifFrame frame : gif.frames) {
                        cancel.throwIfCancelled();
                        if (prior != null) {
                            if (prior.disposal == 2) {
                                clearRect(logical, width, height,
                                        prior.x, prior.y, prior.w, prior.h);
                            } else if (prior.disposal == 3 && previous != null) {
                                System.arraycopy(previous, 0, logical, 0, logical.length);
                            }
                        }
                        if (frame.disposal == 3) previous = logical.clone();
                        drawGifFramePixels(logical, width, height, frame);
                        rendered.setPixels(logical, 0, width, 0, 0, width, height);
                        consumer.onFrame(rendered, Math.max(8, frame.delayMs));
                        prior = frame;
                    }
                } finally {
                    rendered.recycle();
                }
            }
        };
        return encodeAnimated(source, cancellation);
    }

    private static Bitmap bitmapFromPixels(int[] pixels, int width, int height) {
        return Bitmap.createBitmap(pixels, width, height, Bitmap.Config.ARGB_8888);
    }

    private static void clearRect(int[] pixels, int width, int height,
                                  int x, int y, int w, int h) {
        int endY = Math.min(height, y + h);
        int endX = Math.min(width, x + w);
        for (int row = Math.max(0, y); row < endY; row++) {
            int base = row * width;
            for (int col = Math.max(0, x); col < endX; col++) {
                pixels[base + col] = 0;
            }
        }
    }

    private static void drawGifFramePixels(int[] logical, int width, int height, GifFrame frame) {
        byte[] indices = frame.indices;
        int[] palette = frame.palette;
        int transparent = frame.transparentIndex;
        int index = 0;
        for (int row = frame.y; row < frame.y + frame.h; row++) {
            int base = row * width + frame.x;
            for (int col = 0; col < frame.w; col++, index++) {
                int colorIndex = indices[index] & 0xff;
                if (colorIndex == transparent) continue;
                int color = colorIndex < palette.length ? palette[colorIndex] : 0;
                logical[base + col] = 0xff000000 | (color & 0x00ffffff);
            }
        }
    }

    private static GifImage parseGif(byte[] data) throws StickerException {
        try {
            if (!isGif(data)) throw new StickerException("Could not read sticker animation.");
            int width = u16le(data, 6);
            int height = u16le(data, 8);
            if (width < 1 || height < 1 || width > MAX_SOURCE_SIDE || height > MAX_SOURCE_SIDE
                    || (long) width * height > MAX_SOURCE_PIXELS) {
                throw new StickerException("Sticker image is too large.");
            }
            int packed = data[10] & 0xff;
            int pos = 13;
            int[] globalPalette = null;
            if ((packed & 0x80) != 0) {
                int colors = 1 << ((packed & 7) + 1);
                globalPalette = readPalette(data, pos, colors);
                pos += colors * 3;
            }
            GifImage gif = new GifImage();
            gif.width = width;
            gif.height = height;
            gif.frames = new ArrayList<>();
            int pendingDelay = 0;
            int pendingDisposal = 0;
            int pendingTransparent = -1;
            long totalPatchPixels = 0;
            while (pos < data.length) {
                int marker = data[pos++] & 0xff;
                if (marker == 0x3b) break;
                if (marker == 0x21) {
                    if (pos >= data.length) break;
                    int label = data[pos++] & 0xff;
                    if (label == 0xf9) {
                        int size = data[pos++] & 0xff;
                        if (size != 4 || pos + 4 > data.length) throw new StickerException("Could not read sticker animation.");
                        int gcePacked = data[pos] & 0xff;
                        pendingDisposal = (gcePacked >> 2) & 7;
                        pendingDelay = u16le(data, pos + 1) * 10;
                        pendingTransparent = (gcePacked & 1) != 0 ? (data[pos + 3] & 0xff) : -1;
                        pos += 4;
                        int terminator = data[pos++] & 0xff;
                        if (terminator != 0) throw new StickerException("Could not read sticker animation.");
                    } else {
                        pos = skipGifSubBlocks(data, pos);
                    }
                } else if (marker == 0x2c) {
                    if (pos + 9 > data.length) throw new StickerException("Could not read sticker animation.");
                    GifFrame frame = new GifFrame();
                    frame.x = u16le(data, pos);
                    frame.y = u16le(data, pos + 2);
                    frame.w = u16le(data, pos + 4);
                    frame.h = u16le(data, pos + 6);
                    int imagePacked = data[pos + 8] & 0xff;
                    pos += 9;
                    if (frame.w < 1 || frame.h < 1 || frame.x + frame.w > width || frame.y + frame.h > height) {
                        throw new StickerException("Could not read sticker animation.");
                    }
                    frame.palette = globalPalette;
                    if ((imagePacked & 0x80) != 0) {
                        int colors = 1 << ((imagePacked & 7) + 1);
                        if (pos + colors * 3 > data.length) throw new StickerException("Could not read sticker animation.");
                        frame.palette = readPalette(data, pos, colors);
                        pos += colors * 3;
                    }
                    if (frame.palette == null) throw new StickerException("Could not read sticker animation.");
                    frame.interlaced = (imagePacked & 0x40) != 0;
                    frame.disposal = pendingDisposal;
                    frame.delayMs = pendingDelay <= 0 ? 100 : pendingDelay;
                    frame.transparentIndex = pendingTransparent;
                    pendingDelay = 0;
                    pendingDisposal = 0;
                    pendingTransparent = -1;
                    if (pos >= data.length) throw new StickerException("Could not read sticker animation.");
                    int minCodeSize = data[pos++] & 0xff;
                    if (minCodeSize < 2 || minCodeSize > 8) throw new StickerException("Could not read sticker animation.");
                    ByteArrayOutputStream lzw = new ByteArrayOutputStream();
                    boolean terminated = false;
                    while (pos < data.length) {
                        int blockLength = data[pos++] & 0xff;
                        if (blockLength == 0) {
                            terminated = true;
                            break;
                        }
                        if (pos + blockLength > data.length) throw new StickerException("Could not read sticker animation.");
                        lzw.write(data, pos, blockLength);
                        pos += blockLength;
                    }
                    if (!terminated) throw new StickerException("Could not read sticker animation.");
                    frame.indices = decodeGifLzw(lzw.toByteArray(), minCodeSize, frame.w * frame.h);
                    if (frame.interlaced) frame.indices = deinterlace(frame.indices, frame.w, frame.h);
                    totalPatchPixels += (long) frame.w * frame.h;
                    if (totalPatchPixels > 16_000_000L) throw new StickerException("Animation is too large.");
                    gif.frames.add(frame);
                    if (gif.frames.size() > MAX_FRAMES) throw new StickerException("Animation has too many frames.");
                } else {
                    throw new StickerException("Could not read sticker animation.");
                }
            }
            if (gif.frames.isEmpty()) throw new StickerException("Could not read sticker animation.");
            return gif;
        } catch (StickerException error) {
            throw error;
        } catch (Throwable error) {
            throw new StickerException("Could not read sticker animation.", error);
        }
    }

    private static byte[] deinterlace(byte[] indices, int width, int height) {
        byte[] out = new byte[indices.length];
        int src = 0;
        int[] starts = {0, 4, 2, 1};
        int[] steps = {8, 8, 4, 2};
        for (int pass = 0; pass < 4; pass++) {
            for (int row = starts[pass]; row < height; row += steps[pass]) {
                if (src + width > indices.length) return indices;
                System.arraycopy(indices, src, out, row * width, width);
                src += width;
            }
        }
        return out;
    }

    private static int[] readPalette(byte[] data, int pos, int colors) throws StickerException {
        if (pos + colors * 3 > data.length) throw new StickerException("Could not read sticker animation.");
        int[] palette = new int[colors];
        for (int i = 0; i < colors; i++) {
            int r = data[pos++] & 0xff;
            int g = data[pos++] & 0xff;
            int b = data[pos++] & 0xff;
            palette[i] = (r << 16) | (g << 8) | b;
        }
        return palette;
    }

    private static int skipGifSubBlocks(byte[] data, int pos) {
        while (pos < data.length) {
            int len = data[pos++] & 0xff;
            if (len == 0) break;
            pos += len;
        }
        return Math.min(pos, data.length);
    }

    private static byte[] decodeGifLzw(byte[] data, int minCodeSize, int pixelCount) throws StickerException {
        int clear = 1 << minCodeSize;
        int end = clear + 1;
        int[] prefix = new int[4096];
        byte[] suffix = new byte[4096];
        byte[] stack = new byte[4096];
        for (int i = 0; i < clear; i++) suffix[i] = (byte) i;
        byte[] out = new byte[pixelCount];
        int outPos = 0;
        int next = end + 1;
        int codeSize = minCodeSize + 1;
        int old = -1;
        byte first = 0;
        int bitBuffer = 0;
        int bitCount = 0;
        int pos = 0;
        while (outPos < pixelCount) {
            while (bitCount < codeSize) {
                if (pos >= data.length) {
                    if (outPos >= pixelCount) break;
                    throw new StickerException("Could not read sticker animation.");
                }
                bitBuffer |= (data[pos++] & 0xff) << bitCount;
                bitCount += 8;
            }
            if (bitCount < codeSize) {
                if (outPos >= pixelCount) break;
                throw new StickerException("Could not read sticker animation.");
            }
            int code = bitBuffer & ((1 << codeSize) - 1);
            bitBuffer >>>= codeSize;
            bitCount -= codeSize;
            if (code == clear) {
                next = end + 1;
                codeSize = minCodeSize + 1;
                old = -1;
                continue;
            }
            if (code == end) break;
            int inCode = code;
            int stackTop = 0;
            if (code >= next) {
                if (old < 0 || code > next) throw new StickerException("Could not read sticker animation.");
                stack[stackTop++] = first;
                code = old;
            }
            while (code >= clear) {
                if (code >= next || stackTop >= stack.length) {
                    throw new StickerException("Could not read sticker animation.");
                }
                stack[stackTop++] = suffix[code];
                code = prefix[code];
            }
            byte c = suffix[code];
            stack[stackTop++] = c;
            first = c;
            while (stackTop > 0 && outPos < pixelCount) out[outPos++] = stack[--stackTop];
            if (old >= 0 && next < 4096) {
                prefix[next] = old;
                suffix[next] = first;
                next++;
                if (next == (1 << codeSize) && codeSize < 12) codeSize++;
            }
            old = inCode;
        }
        if (outPos != pixelCount) throw new StickerException("Could not read sticker animation.");
        return out;
    }

    // ---- MP4 / video ----

    private static byte[] convertVideo(byte[] input, File workDir, final StickerCancellation cancellation) throws Exception {
        File dir = workDir;
        if (dir == null) throw new StickerException("Could not prepare sticker.");
        if (!dir.exists() && !dir.mkdirs() && !dir.isDirectory()) {
            throw new StickerException("Could not prepare sticker.");
        }
        File file = new File(dir, "sticker_" + StickerUtil.randomHex(6) + ".mp4");
        try {
            StickerUtil.writeFile(file, input);
            final MediaMetadataRetriever retriever = new MediaMetadataRetriever();
            try {
                retriever.setDataSource(file.getAbsolutePath());
                String durationText = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION);
                long durationMs;
                try {
                    durationMs = Long.parseLong(durationText == null ? "" : durationText.trim());
                } catch (NumberFormatException error) {
                    throw new StickerException("Could not read sticker animation.");
                }
                if (durationMs <= 0) throw new StickerException("Could not read sticker animation.");
                int width = parseDimension(retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_WIDTH));
                int height = parseDimension(retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_HEIGHT));
                if (width > 0 && height > 0) {
                    if (width > MAX_SOURCE_SIDE || height > MAX_SOURCE_SIDE
                            || (long) width * height > MAX_SOURCE_PIXELS) {
                        throw new StickerException("Sticker image is too large.");
                    }
                }
                final int count = Math.max(2, (int) Math.min(MAX_VIDEO_FRAMES,
                        Math.ceil(durationMs / 80.0)));
                final long durationUs = durationMs * 1000L;
                final int perFrameDuration = (int) Math.max(8, Math.min(1000, durationMs / count));
                FrameSource source = new FrameSource() {
                    @Override
                    public int frameCount() {
                        return count;
                    }

                    @Override
                    public void render(StickerCancellation cancel, FrameConsumer consumer) throws Exception {
                        boolean produced = false;
                        for (int i = 0; i < count; i++) {
                            cancel.throwIfCancelled();
                            long timeUs = count == 1 ? 0 : (durationUs * i) / count;
                            Bitmap raw = retriever.getFrameAtTime(timeUs, MediaMetadataRetriever.OPTION_CLOSEST);
                            if (raw == null) {
                                raw = retriever.getFrameAtTime(timeUs, MediaMetadataRetriever.OPTION_CLOSEST_SYNC);
                            }
                            if (raw == null) {
                                raw = retriever.getFrameAtTime(0, MediaMetadataRetriever.OPTION_CLOSEST_SYNC);
                            }
                            if (raw == null) continue;
                            if (raw.getWidth() > MAX_SOURCE_SIDE || raw.getHeight() > MAX_SOURCE_SIDE) {
                                raw.recycle();
                                throw new StickerException("Sticker image is too large.");
                            }
                            try {
                                produced = true;
                                consumer.onFrame(raw, perFrameDuration);
                            } finally {
                                raw.recycle();
                            }
                        }
                        if (!produced) throw new StickerException("Could not read sticker animation.");
                    }
                };
                return encodeAnimated(source, cancellation);
            } finally {
                try {
                    retriever.release();
                } catch (Throwable ignored) {
                    // Retriever already released.
                }
            }
        } finally {
            //noinspection ResultOfMethodCallIgnored
            file.delete();
        }
    }

    private static int parseDimension(String value) {
        try {
            return Integer.parseInt(value == null ? "" : value.trim());
        } catch (NumberFormatException error) {
            return 0;
        }
    }

    // ---- shared animation encoder ----

    private static byte[] encodeAnimated(FrameSource source, StickerCancellation cancellation)
            throws Exception {
        final int count = source.frameCount();
        if (count < 2) throw new StickerException("Could not read sticker animation.");
        final int[] frameIndex = new int[]{0};
        final int[] qualityHolder = new int[]{ANIM_QUALITY};
        final boolean[][] keepHolder = new boolean[][]{null};
        final long[] totalDuration = new long[]{0};
        final List<WebpWriter.Frame> frames = new ArrayList<>();
        final FitBuffer fitBuffer = new FitBuffer();
        long renderStart = SystemClock.elapsedRealtime();
        try {
            source.render(cancellation, new FrameConsumer() {
                @Override
                public void onFrame(Bitmap frame, int durationMs) throws Exception {
                    cancellation.throwIfCancelled();
                    int index = frameIndex[0]++;
                    if (index >= count) return;
                    totalDuration[0] += Math.max(0, durationMs);
                    if (index == 0) {
                        int quality = ANIM_QUALITY;
                        Bitmap fitted = fitBuffer.fit(frame);
                        byte[] data = timedEncodeFrame(fitted, quality);
                        long budget = StickerContract.MAX_ANIMATED_WEBP_BYTES * 9L / 10L;
                        int every = 1;
                        int keptCount = count;
                        long projected = (12 + 18 + 14)
                                + (long) keptCount * (24 + data.length + (data.length & 1));
                        while (projected > budget && every < count - 1) {
                            every++;
                            keptCount = Math.min(count, Math.max(2, (count + every - 1) / every));
                            projected = (12 + 18 + 14)
                                    + (long) keptCount * (24 + data.length + (data.length & 1));
                        }
                        if (projected > budget) {
                            double ratio = (double) budget / (double) projected;
                            int adjusted = (int) Math.floor(quality * Math.pow(ratio, 0.75));
                            if (adjusted < 20) adjusted = 20;
                            if (adjusted < quality) {
                                qualityHolder[0] = adjusted;
                                data = timedEncodeFrame(fitted, adjusted);
                            }
                        }
                        int[] kept = sampleIndices(count, Math.min(count, Math.max(2, keptCount)));
                        boolean[] keep = new boolean[count];
                        for (int keptIndex : kept) keep[keptIndex] = true;
                        keepHolder[0] = keep;
                        frames.add(new WebpWriter.Frame(data,
                                Math.max(WebpWriter.MIN_FRAME_MS, durationMs)));
                        return;
                    }
                    boolean[] keep = keepHolder[0];
                    if (keep == null || !keep[index]) return;
                    Bitmap fitted = fitBuffer.fit(frame);
                    byte[] data = timedEncodeFrame(fitted, qualityHolder[0]);
                    frames.add(new WebpWriter.Frame(data,
                            Math.max(WebpWriter.MIN_FRAME_MS, durationMs)));
                }
            });
        } finally {
            fitBuffer.recycle();
            addPhase("anim-render", SystemClock.elapsedRealtime() - renderStart);
        }
        if (frameIndex[0] < count) {
            throw new StickerException("Could not read sticker animation.");
        }
        if (frames.size() < 2) throw new StickerException("Could not convert animated sticker.");

        while (WebpWriter.assembledSize(frames) > StickerContract.MAX_ANIMATED_WEBP_BYTES
                && frames.size() > 2) {
            List<WebpWriter.Frame> reduced = new ArrayList<>((frames.size() + 1) / 2);
            for (int i = 0; i < frames.size(); i++) {
                WebpWriter.Frame frame = frames.get(i);
                if ((i & 1) == 0) {
                    reduced.add(frame);
                } else {
                    reduced.get(reduced.size() - 1).durationMs += frame.durationMs;
                }
            }
            frames.clear();
            frames.addAll(reduced);
        }
        if (frames.size() < count) {
            // Uniform timing over sampled key frames preserves the source loop length smoothly
            // even when the source frame count is not divisible by the kept count or size trimming.
            long total = Math.max((long) frames.size() * WebpWriter.MIN_FRAME_MS, totalDuration[0]);
            long base = total / frames.size();
            long remainder = total - base * frames.size();
            for (int i = 0; i < frames.size(); i++) {
                long duration = base + (i < remainder ? 1 : 0);
                frames.get(i).durationMs = (int) Math.min(WebpWriter.MAX_TOTAL_MS, duration);
            }
        }
        if (WebpWriter.assembledSize(frames) <= StickerContract.MAX_ANIMATED_WEBP_BYTES) {
            try {
                byte[] out = finishAnimation(frames, cancellation);
                if (out != null) return out;
            } catch (StickerException invalid) {
                // Fall through to the conservative ladder below.
            }
        }
        long fallbackStart = SystemClock.elapsedRealtime();
        try {
            return encodeAnimatedFallback(source, cancellation, count);
        } finally {
            addPhase("anim-fallback", SystemClock.elapsedRealtime() - fallbackStart);
        }
    }

    private static byte[] encodeFrameData(Bitmap frame, int quality) throws StickerException {
        byte[] still = encodeWebp(frame, quality);
        byte[] data = WebpWriter.frameData(still);
        if (data == null) throw new StickerException("Could not encode sticker image.");
        return data;
    }

    private static byte[] timedEncodeFrame(Bitmap frame, int quality) throws StickerException {
        long start = SystemClock.elapsedRealtime();
        try {
            return encodeFrameData(frame, quality);
        } finally {
            addPhase("anim-encode", SystemClock.elapsedRealtime() - start);
        }
    }

    private static byte[] finishAnimation(List<WebpWriter.Frame> frames,
                                          StickerCancellation cancellation)
            throws StickerException, StickerCancelledException {
        long start = SystemClock.elapsedRealtime();
        try {
            if (frames.size() < 2) return null;
            int[] durations = new int[frames.size()];
            for (int i = 0; i < frames.size(); i++) durations[i] = frames.get(i).durationMs;
            int[] legal = WebpWriter.legalDurations(durations);
            for (int i = 0; i < frames.size(); i++) frames.get(i).durationMs = legal[i];
            if (WebpWriter.assembledSize(frames) > StickerContract.MAX_ANIMATED_WEBP_BYTES) {
                return null;
            }
            byte[] out = WebpWriter.assemble(SIDE, SIDE, frames, null);
            if (out.length > StickerContract.MAX_ANIMATED_WEBP_BYTES) return null;
            validateOutput(out, cancellation);
            return out;
        } finally {
            addPhase("anim-finish", SystemClock.elapsedRealtime() - start);
        }
    }

    private static byte[] encodeAnimatedFallback(FrameSource source, StickerCancellation cancellation,
                                                 int count) throws Exception {
        final FitBuffer fitBuffer = new FitBuffer();
        try {
            for (int attempt = 0; attempt < LADDER_QUALITY.length; attempt++) {
                cancellation.throwIfCancelled();
                final int quality = LADDER_QUALITY[attempt];
                final int every = Math.max(1, LADDER_EVERY[attempt]);
                int target = Math.min(count, Math.max(2, (count + every - 1) / every));
                final int[] kept = sampleIndices(count, target);
                final boolean[] keep = new boolean[count];
                for (int index : kept) keep[index] = true;
                final List<WebpWriter.Frame> frames = new ArrayList<>();
                final int[] pendingDuration = new int[]{0};
                final int[] frameIndex = new int[]{0};
                final boolean[] attemptFailed = new boolean[]{false};
                try {
                    source.render(cancellation, new FrameConsumer() {
                        @Override
                        public void onFrame(Bitmap frame, int durationMs) throws Exception {
                            cancellation.throwIfCancelled();
                            int index = frameIndex[0]++;
                            if (index >= count) return;
                            if (!keep[index]) {
                                if (!frames.isEmpty()) {
                                    WebpWriter.Frame previous = frames.get(frames.size() - 1);
                                    previous.durationMs += durationMs;
                                } else {
                                    pendingDuration[0] += durationMs;
                                }
                                return;
                            }
                            Bitmap fitted = fitBuffer.fit(frame);
                            byte[] still = encodeWebp(fitted, quality);
                            byte[] data = WebpWriter.frameData(still);
                            if (data == null) throw new StickerException("Could not encode sticker image.");
                            int dur = Math.max(WebpWriter.MIN_FRAME_MS, durationMs + pendingDuration[0]);
                            pendingDuration[0] = 0;
                            frames.add(new WebpWriter.Frame(data, dur));
                            int size = 12 + 18 + 14;
                            for (WebpWriter.Frame f : frames) {
                                size += 24 + f.data.length + (f.data.length & 1);
                            }
                            if (size > StickerContract.MAX_ANIMATED_WEBP_BYTES) {
                                attemptFailed[0] = true;
                                throw new StopPass();
                            }
                        }
                    });
                } catch (StopPass stop) {
                    attemptFailed[0] = true;
                } catch (StickerException error) {
                    if (attemptFailed[0]) continue;
                    throw error;
                }
                if (attemptFailed[0] || frameIndex[0] < count || frames.size() < 2) continue;
                try {
                    byte[] out = finishAnimation(frames, cancellation);
                    if (out != null) return out;
                } catch (StickerException invalid) {
                    if (attempt + 1 < LADDER_QUALITY.length) continue;
                    throw invalid;
                }
            }
            throw new StickerException("Could not convert animated sticker.");
        } finally {
            fitBuffer.recycle();
        }
    }

    private static int[] sampleIndices(int count, int maxKeep) {
        if (count <= 2 || maxKeep >= count) {
            int[] all = new int[count];
            for (int i = 0; i < count; i++) all[i] = i;
            return all;
        }
        int keepCount = Math.max(2, Math.min(count, maxKeep));
        int[] result = new int[keepCount];
        for (int i = 0; i < keepCount; i++) {
            result[i] = (int) (((long) i * (count - 1)) / (keepCount - 1));
        }
        for (int i = 1; i < result.length; i++) {
            if (result[i] <= result[i - 1]) {
                result[i] = Math.min(count - 1, result[i - 1] + 1);
            }
        }
        return result;
    }

    // ---- independent validation ----

    static void validateOutput(byte[] webp, StickerCancellation cancellation)
            throws StickerException, StickerCancelledException {
        validateContainer(webp);
        validateFrames(webp, cancellation);
    }

    private static WebpFrames.Parsed validateContainer(byte[] webp) throws StickerException {
        if (webp == null || webp.length == 0 || webp.length > StickerContract.MAX_ANIMATED_WEBP_BYTES) {
            throw new StickerException("Converted sticker is outside the size limit.");
        }
        WebpWriter.Verdict verdict = WebpWriter.check(webp);
        if (!verdict.ok()) {
            throw new StickerException("Converted sticker failed validation: " + verdict.problems.get(0));
        }
        WebpFrames.Parsed parsed = WebpFrames.parse(webp);
        if (parsed == null || parsed.frames.size() < 2) {
            throw new StickerException("Converted sticker is not an animation.");
        }
        if (parsed.width != SIDE || parsed.height != SIDE) {
            throw new StickerException("Converted sticker is not 512 by 512.");
        }
        if (!parsed.hasAnim || !parsed.loopPresent || parsed.loopCount != 0) {
            throw new StickerException("Converted sticker does not loop forever.");
        }
        return parsed;
    }

    /**
     * Static wrappers use the exact same compressed frame chunk twice. Verify both frames carry
     * identical standalone chunks, then independently decode one copy: the second frame is by
     * construction identically decodable without paying for a duplicate 512 px decode.
     */
    private static void validateDuplicateFrames(byte[] webp, StickerCancellation cancellation)
            throws StickerException, StickerCancelledException {
        WebpFrames.Parsed parsed = validateContainer(webp);
        if (parsed.frames.size() != 2) {
            validateFrames(webp, cancellation);
            return;
        }
        WebpFrames.FrameInfo a = parsed.frames.get(0);
        WebpFrames.FrameInfo b = parsed.frames.get(1);
        boolean identical = a.w == b.w && a.h == b.h && a.x == b.x && a.y == b.y
                && a.dataLength == b.dataLength && a.dataLength > 0
                && a.dataStart >= 0 && b.dataStart >= 0
                && a.dataStart + a.dataLength <= webp.length
                && b.dataStart + b.dataLength <= webp.length;
        if (identical) {
            for (int i = 0; i < a.dataLength; i++) {
                if (webp[a.dataStart + i] != webp[b.dataStart + i]) {
                    identical = false;
                    break;
                }
            }
        }
        if (!identical) {
            validateFrames(webp, cancellation);
            return;
        }
        if (cancellation != null) cancellation.throwIfCancelled();
        long decodeStart = SystemClock.elapsedRealtime();
        Bitmap bitmap = WebpFrames.decodeFrame(webp, a);
        addPhase("validate-decode", SystemClock.elapsedRealtime() - decodeStart);
        if (bitmap == null) {
            throw new StickerException("Converted sticker frame could not be decoded.");
        }
        try {
            if (bitmap.getWidth() < 1 || bitmap.getHeight() < 1) {
                throw new StickerException("Converted sticker frame could not be decoded.");
            }
        } finally {
            bitmap.recycle();
        }
    }

    private static boolean validateFrames(byte[] webp, StickerCancellation cancellation)
            throws StickerException, StickerCancelledException {
        WebpFrames.Parsed parsed = WebpFrames.parse(webp);
        if (parsed == null || parsed.frames.isEmpty()) return false;
        List<WebpFrames.FrameInfo> frames = parsed.frames;
        int count = frames.size();
        int[] sampleIndices;
        if (count <= 4) {
            sampleIndices = new int[count];
            for (int i = 0; i < count; i++) sampleIndices[i] = i;
        } else {
            // Independently decode first, two interior, and last frames. Every frame is still
            // structurally validated as a standalone chunk by WebpFrames.parse / WebpWriter.check.
            sampleIndices = new int[]{0, count / 3, (count * 2) / 3, count - 1};
        }
        int decoded = 0;
        for (int index : sampleIndices) {
            if (cancellation != null) cancellation.throwIfCancelled();
            long decodeStart = SystemClock.elapsedRealtime();
            Bitmap bitmap = WebpFrames.decodeFrame(webp, frames.get(index));
            addPhase("validate-decode", SystemClock.elapsedRealtime() - decodeStart);
            if (bitmap == null) {
                throw new StickerException("Converted sticker frame could not be decoded.");
            }
            try {
                if (bitmap.getWidth() < 1 || bitmap.getHeight() < 1) {
                    throw new StickerException("Converted sticker frame could not be decoded.");
                }
                decoded++;
            } finally {
                bitmap.recycle();
            }
        }
        if (decoded < 2) throw new StickerException("Converted sticker needs at least two frames.");
        return true;
    }

    // ---- tray icon ----

    static byte[] makeTray(byte[] webp) throws StickerException {
        Bitmap first = null;
        try {
            if (WebpFrames.isAnimated(webp)) {
                WebpFrames.Parsed parsed = WebpFrames.parse(webp);
                if (parsed != null && !parsed.frames.isEmpty()) {
                    WebpFrames.FrameInfo frame = parsed.frames.get(0);
                    if (frame.x == 0 && frame.y == 0
                            && frame.w == parsed.width && frame.h == parsed.height) {
                        first = WebpFrames.decodeFrame(webp, frame);
                    }
                }
                if (first == null) {
                    final Bitmap[] holder = new Bitmap[1];
                    try {
                        WebpFrames.replay(webp, new WebpFrames.FrameCallback() {
                            @Override
                            public void onFrame(int index, int total, Bitmap screen, int durationMs) {
                                if (holder[0] == null) holder[0] = screen.copy(Bitmap.Config.ARGB_8888, false);
                                throw new StopTray();
                            }
                        });
                    } catch (StopTray expected) {
                        // The first composited frame is in the holder.
                    } catch (Throwable ignored) {
                        // Fall through to the direct decoder below.
                    }
                    first = holder[0];
                }
            }
            if (first == null) {
                first = BitmapFactory.decodeByteArray(webp, 0, webp.length);
            }
            if (first == null) throw new StickerException("Could not create sticker pack icon.");
            Bitmap tray = Bitmap.createBitmap(TRAY_SIDE, TRAY_SIDE, Bitmap.Config.ARGB_8888);
            tray.eraseColor(Color.TRANSPARENT);
            float scale = Math.min(TRAY_SIDE / (float) first.getWidth(), TRAY_SIDE / (float) first.getHeight());
            float dw = Math.max(1f, first.getWidth() * scale);
            float dh = Math.max(1f, first.getHeight() * scale);
            float left = (TRAY_SIDE - dw) / 2f;
            float top = (TRAY_SIDE - dh) / 2f;
            Canvas canvas = new Canvas(tray);
            canvas.drawBitmap(first, null, new RectF(left, top, left + dw, top + dh), FIT_PAINT);
            ByteArrayOutputStream out = new ByteArrayOutputStream(16 * 1024);
            if (!tray.compress(Bitmap.CompressFormat.PNG, 100, out)) {
                tray.recycle();
                throw new StickerException("Could not create sticker pack icon.");
            }
            tray.recycle();
            byte[] png = out.toByteArray();
            if (png.length > StickerContract.MAX_TRAY_BYTES) {
                throw new StickerException("Sticker pack icon is too large.");
            }
            BitmapFactory.Options check = new BitmapFactory.Options();
            check.inJustDecodeBounds = true;
            BitmapFactory.decodeByteArray(png, 0, png.length, check);
            if (check.outWidth != TRAY_SIDE || check.outHeight != TRAY_SIDE) {
                throw new StickerException("Sticker pack icon is not 96 by 96.");
            }
            return png;
        } finally {
            if (first != null) first.recycle();
        }
    }

    private static final class StopTray extends RuntimeException {}

    private static String ascii(byte[] b, int at, int length) {
        if (at < 0 || length < 0 || at + length > b.length) return "";
        return new String(b, at, length, java.nio.charset.StandardCharsets.US_ASCII);
    }

    private static int u16le(byte[] b, int at) {
        return (b[at] & 0xff) | ((b[at + 1] & 0xff) << 8);
    }

    private static long readU32BE(byte[] b, int at) {
        return ((long) (b[at] & 0xff) << 24) | ((long) (b[at + 1] & 0xff) << 16)
                | ((long) (b[at + 2] & 0xff) << 8) | (long) (b[at + 3] & 0xff);
    }
}
