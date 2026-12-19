package app.dabrogost.extension.twitch.emotes;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.PorterDuff;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.os.Build;

import java.io.ByteArrayOutputStream;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Pure-Java GIF89a decoder/encoder and Android Bitmap compositor for:
 * <ul>
 *   <li>Compositing zero-width / overlay emotes onto static or animated base emotes.</li>
 *   <li>Converting static images or animated frames into Fresco/Glide-compatible PNG or GIF bytes.</li>
 * </ul>
 */
public final class GifCompositor {
    private static final int MAX_DIM = 112;
    private static final int MAX_FRAMES = 40;
    private static final int DEFAULT_DELAY_MS = 80;
    private static final int MIN_DELAY_MS = 20;

    private GifCompositor() {
    }

    public static final class Frame {
        public final int[] argb;
        public final int width;
        public final int height;
        public final int delayMs;

        public Frame(int[] argb, int width, int height, int delayMs) {
            this.argb = argb;
            this.width = width;
            this.height = height;
            this.delayMs = Math.max(MIN_DELAY_MS, delayMs);
        }
    }

    public static final class DecodedImage {
        public final int width;
        public final int height;
        public final List<Frame> frames;

        public DecodedImage(int width, int height, List<Frame> frames) {
            this.width = width;
            this.height = height;
            this.frames = frames;
        }

        public boolean isAnimated() {
            return frames.size() > 1;
        }
    }

    public static boolean isGif(byte[] data) {
        return data != null && data.length >= 6
                && data[0] == 'G' && data[1] == 'I' && data[2] == 'F'
                && data[3] == '8' && (data[4] == '7' || data[4] == '9') && data[5] == 'a';
    }

    public static boolean isPng(byte[] data) {
        return data != null && data.length >= 8
                && (data[0] & 0xFF) == 0x89 && data[1] == 'P' && data[2] == 'N' && data[3] == 'G';
    }

    public static boolean isWebP(byte[] data) {
        return data != null && data.length >= 12
                && data[0] == 'R' && data[1] == 'I' && data[2] == 'F' && data[3] == 'F'
                && data[8] == 'W' && data[9] == 'E' && data[10] == 'B' && data[11] == 'P';
    }

    /** Returns true if a WebP RIFF container carries an ANIM chunk (animated WebP). */
    public static boolean isAnimatedWebP(byte[] data) {
        if (!isWebP(data) || data.length < 30) {
            return false;
        }
        int limit = Math.min(data.length - 4, 256);
        for (int i = 12; i < limit; i++) {
            if (data[i] == 'A' && data[i + 1] == 'N' && data[i + 2] == 'I' && data[i + 3] == 'M') {
                return true;
            }
        }
        return false;
    }

    /**
     * Composites one or more zero-width overlay images centered onto a base image.
     * Produces animated GIF bytes if any layer is animated and {@code allowAnimated} is true;
     * otherwise produces static PNG bytes.
     */
    public static EmoteImageCache.CachedImage compositeZeroWidth(
            byte[] baseBytes,
            List<byte[]> overlayBytesList,
            boolean allowAnimated
    ) {
        DecodedImage base = decodeImage(baseBytes, allowAnimated);
        if (base == null || base.frames.isEmpty()) {
            return null;
        }
        List<DecodedImage> overlays = new ArrayList<>(overlayBytesList.size());
        for (byte[] ovBytes : overlayBytesList) {
            DecodedImage ov = decodeImage(ovBytes, allowAnimated);
            if (ov != null && !ov.frames.isEmpty()) {
                overlays.add(ov);
            }
        }
        if (overlays.isEmpty()) {
            return null;
        }

        int canvasW = base.width;
        int canvasH = base.height;
        for (DecodedImage ov : overlays) {
            canvasW = Math.max(canvasW, ov.width);
            canvasH = Math.max(canvasH, ov.height);
        }
        if (canvasW > MAX_DIM || canvasH > MAX_DIM) {
            float scale = Math.min((float) MAX_DIM / canvasW, (float) MAX_DIM / canvasH);
            canvasW = Math.max(1, Math.round(canvasW * scale));
            canvasH = Math.max(1, Math.round(canvasH * scale));
        }

        boolean anyAnimated = allowAnimated && base.isAnimated();
        if (!anyAnimated && allowAnimated) {
            for (DecodedImage ov : overlays) {
                if (ov.isAnimated()) {
                    anyAnimated = true;
                    break;
                }
            }
        }

        if (!anyAnimated) {
            int[] composed = compositeSingleFrame(
                    canvasW,
                    canvasH,
                    base.frames.get(0),
                    collectFirstFrames(overlays)
            );
            byte[] png = encodePng(composed, canvasW, canvasH);
            return png != null ? new EmoteImageCache.CachedImage(png, "image/png") : null;
        }

        // Timeline-stepped multi-frame composition
        int baseDuration = totalDuration(base);
        int maxDuration = baseDuration;
        for (DecodedImage ov : overlays) {
            if (ov.isAnimated()) {
                maxDuration = Math.max(maxDuration, totalDuration(ov));
            }
        }
        int stepMs = chooseStepMs(base, overlays, maxDuration);
        int frameCount = Math.max(2, Math.min(MAX_FRAMES, Math.max(1, (maxDuration + stepMs - 1) / stepMs)));

        List<Frame> composedFrames = new ArrayList<>(frameCount);
        for (int i = 0; i < frameCount; i++) {
            int t = i * stepMs;
            Frame bFrame = frameAtTime(base, t);
            List<Frame> ovFrames = new ArrayList<>(overlays.size());
            for (DecodedImage ov : overlays) {
                ovFrames.add(frameAtTime(ov, t));
            }
            int[] pixels = compositeSingleFrame(canvasW, canvasH, bFrame, ovFrames);
            composedFrames.add(new Frame(pixels, canvasW, canvasH, stepMs));
        }

        byte[] gif = encodeGif(composedFrames, canvasW, canvasH);
        return gif != null ? new EmoteImageCache.CachedImage(gif, "image/gif") : null;
    }

    /** Extracts a static first-frame PNG from any animated GIF/WebP or static image. */
    public static EmoteImageCache.CachedImage toStaticPng(byte[] rawBytes) {
        if (isPng(rawBytes)) {
            return new EmoteImageCache.CachedImage(rawBytes, "image/png");
        }
        if (isGif(rawBytes)) {
            DecodedImage decoded = decodeGif(rawBytes, 1);
            if (decoded != null && !decoded.frames.isEmpty()) {
                Frame f = decoded.frames.get(0);
                byte[] png = encodePng(f.argb, f.width, f.height);
                if (png != null) {
                    return new EmoteImageCache.CachedImage(png, "image/png");
                }
            }
        }
        Bitmap bmp = BitmapFactory.decodeByteArray(rawBytes, 0, rawBytes.length);
        if (bmp == null) {
            return null;
        }
        try {
            ByteArrayOutputStream out = new ByteArrayOutputStream(4096);
            if (bmp.compress(Bitmap.CompressFormat.PNG, 100, out)) {
                return new EmoteImageCache.CachedImage(out.toByteArray(), "image/png");
            }
            return null;
        } finally {
            bmp.recycle();
        }
    }

    /**
     * Fallback for animated WebP emotes that do not have a CDN .gif rendition:
     * renders static first frame as PNG (or single frame via Android ImageDecoder) so Fresco
     * never fails to display them.
     */
    public static EmoteImageCache.CachedImage decodeAnimatedWebpFallback(byte[] webpBytes) {
        if (Build.VERSION.SDK_INT >= 28) {
            try {
                android.graphics.ImageDecoder.Source src =
                        android.graphics.ImageDecoder.createSource(ByteBuffer.wrap(webpBytes));
                Drawable drawable = android.graphics.ImageDecoder.decodeDrawable(src);
                int w = Math.max(1, Math.min(MAX_DIM, drawable.getIntrinsicWidth()));
                int h = Math.max(1, Math.min(MAX_DIM, drawable.getIntrinsicHeight()));
                Bitmap bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
                try {
                    Canvas c = new Canvas(bmp);
                    c.drawColor(0, PorterDuff.Mode.CLEAR);
                    drawable.setBounds(0, 0, w, h);
                    drawable.draw(c);
                    ByteArrayOutputStream out = new ByteArrayOutputStream(4096);
                    if (bmp.compress(Bitmap.CompressFormat.PNG, 100, out)) {
                        return new EmoteImageCache.CachedImage(out.toByteArray(), "image/png");
                    }
                } finally {
                    bmp.recycle();
                }
            } catch (Throwable ignored) {
            }
        }
        return toStaticPng(webpBytes);
    }

    private static List<Frame> collectFirstFrames(List<DecodedImage> images) {
        List<Frame> out = new ArrayList<>(images.size());
        for (DecodedImage img : images) {
            out.add(img.frames.get(0));
        }
        return out;
    }

    private static int totalDuration(DecodedImage img) {
        int sum = 0;
        for (Frame f : img.frames) {
            sum += Math.max(MIN_DELAY_MS, f.delayMs);
        }
        return Math.max(DEFAULT_DELAY_MS, sum);
    }

    private static int chooseStepMs(DecodedImage base, List<DecodedImage> overlays, int maxDuration) {
        int minDelay = Integer.MAX_VALUE;
        if (base.isAnimated()) {
            for (Frame f : base.frames) {
                minDelay = Math.min(minDelay, f.delayMs);
            }
        }
        for (DecodedImage ov : overlays) {
            if (ov.isAnimated()) {
                for (Frame f : ov.frames) {
                    minDelay = Math.min(minDelay, f.delayMs);
                }
            }
        }
        if (minDelay == Integer.MAX_VALUE) {
            minDelay = DEFAULT_DELAY_MS;
        }
        int minForCap = Math.max(MIN_DELAY_MS, (maxDuration + MAX_FRAMES - 1) / MAX_FRAMES);
        return Math.max(Math.max(30, minDelay), minForCap);
    }

    private static Frame frameAtTime(DecodedImage img, int timeMs) {
        if (img.frames.size() == 1) {
            return img.frames.get(0);
        }
        int total = totalDuration(img);
        int pos = timeMs % total;
        int acc = 0;
        for (Frame f : img.frames) {
            acc += f.delayMs;
            if (pos < acc) {
                return f;
            }
        }
        return img.frames.get(img.frames.size() - 1);
    }

    public static int[] compositeSingleFrame(
            int canvasW,
            int canvasH,
            Frame base,
            List<Frame> overlays
    ) {
        int[] out = new int[canvasW * canvasH];
        blitCenteredScaled(out, canvasW, canvasH, base.argb, base.width, base.height);
        for (Frame ov : overlays) {
            blitCenteredScaled(out, canvasW, canvasH, ov.argb, ov.width, ov.height);
        }
        return out;
    }

    /** Pure-Java alpha-blended nearest/box centered blit (works in both Android and JVM tests). */
    private static void blitCenteredScaled(
            int[] dst,
            int dstW,
            int dstH,
            int[] src,
            int srcW,
            int srcH
    ) {
        if (srcW <= 0 || srcH <= 0 || dstW <= 0 || dstH <= 0) {
            return;
        }
        float scale = Math.min(1f, Math.min((float) dstW / srcW, (float) dstH / srcH));
        int drawW = Math.max(1, Math.round(srcW * scale));
        int drawH = Math.max(1, Math.round(srcH * scale));
        int offX = (dstW - drawW) / 2;
        int offY = (dstH - drawH) / 2;

        for (int y = 0; y < drawH; y++) {
            int dy = offY + y;
            if (dy < 0 || dy >= dstH) continue;
            int sy = Math.min(srcH - 1, (int) ((long) y * srcH / drawH));
            int dstRow = dy * dstW;
            int srcRow = sy * srcW;
            for (int x = 0; x < drawW; x++) {
                int dx = offX + x;
                if (dx < 0 || dx >= dstW) continue;
                int sx = Math.min(srcW - 1, (int) ((long) x * srcW / drawW));
                int sp = src[srcRow + sx];
                int sa = (sp >>> 24) & 0xFF;
                if (sa == 0) continue;
                if (sa == 255) {
                    dst[dstRow + dx] = sp;
                    continue;
                }
                int dp = dst[dstRow + dx];
                int da = (dp >>> 24) & 0xFF;
                int outA = sa + (da * (255 - sa)) / 255;
                if (outA == 0) {
                    dst[dstRow + dx] = 0;
                    continue;
                }
                int sr = (sp >>> 16) & 0xFF;
                int sg = (sp >>> 8) & 0xFF;
                int sb = sp & 0xFF;
                int dr = (dp >>> 16) & 0xFF;
                int dg = (dp >>> 8) & 0xFF;
                int db = dp & 0xFF;
                int invSa = 255 - sa;
                int or = (sr * sa + dr * da * invSa / 255) / outA;
                int og = (sg * sa + dg * da * invSa / 255) / outA;
                int ob = (sb * sa + db * da * invSa / 255) / outA;
                dst[dstRow + dx] = (outA << 24) | (or << 16) | (og << 8) | ob;
            }
        }
    }

    private static byte[] encodePng(int[] argb, int width, int height) {
        Bitmap bmp = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
        try {
            bmp.setPixels(argb, 0, width, 0, 0, width, height);
            ByteArrayOutputStream out = new ByteArrayOutputStream(4096);
            if (!bmp.compress(Bitmap.CompressFormat.PNG, 100, out)) {
                return null;
            }
            return out.toByteArray();
        } finally {
            bmp.recycle();
        }
    }

    public static DecodedImage decodeImage(byte[] bytes, boolean allowAnimated) {
        if (bytes == null || bytes.length == 0) {
            return null;
        }
        if (isGif(bytes)) {
            DecodedImage gif = decodeGif(bytes, allowAnimated ? MAX_FRAMES : 1);
            if (gif != null && !gif.frames.isEmpty()) {
                return gif;
            }
        }
        Bitmap bmp = BitmapFactory.decodeByteArray(bytes, 0, bytes.length);
        if (bmp == null) {
            return null;
        }
        try {
            int w = bmp.getWidth();
            int h = bmp.getHeight();
            if (w <= 0 || h <= 0) {
                return null;
            }
            int targetW = w;
            int targetH = h;
            Bitmap working = bmp;
            if (w > MAX_DIM || h > MAX_DIM) {
                float s = Math.min((float) MAX_DIM / w, (float) MAX_DIM / h);
                targetW = Math.max(1, Math.round(w * s));
                targetH = Math.max(1, Math.round(h * s));
                working = Bitmap.createBitmap(targetW, targetH, Bitmap.Config.ARGB_8888);
                Canvas c = new Canvas(working);
                Paint p = new Paint(Paint.FILTER_BITMAP_FLAG);
                c.drawBitmap(bmp, null, new Rect(0, 0, targetW, targetH), p);
            }
            try {
                int[] pixels = new int[targetW * targetH];
                working.getPixels(pixels, 0, targetW, 0, 0, targetW, targetH);
                return new DecodedImage(targetW, targetH, Collections.singletonList(
                        new Frame(pixels, targetW, targetH, DEFAULT_DELAY_MS)));
            } finally {
                if (working != bmp) {
                    working.recycle();
                }
            }
        } finally {
            bmp.recycle();
        }
    }

    // -------------------------------------------------------------------------
    // Pure-Java GIF89a Decoder
    // -------------------------------------------------------------------------

    public static DecodedImage decodeGif(byte[] data, int maxFrames) {
        if (!isGif(data) || data.length < 13) {
            return null;
        }
        int pos = 6;
        int lsdW = readU16(data, pos);
        int lsdH = readU16(data, pos + 2);
        int packed = data[pos + 4] & 0xFF;
        pos += 7;
        if (lsdW <= 0 || lsdH <= 0 || lsdW > 1024 || lsdH > 1024) {
            return null;
        }

        int[] gct = null;
        if ((packed & 0x80) != 0) {
            int gctSize = 1 << ((packed & 0x07) + 1);
            if (pos + gctSize * 3 > data.length) {
                return null;
            }
            gct = readColorTable(data, pos, gctSize);
            pos += gctSize * 3;
        }

        int[] canvas = new int[lsdW * lsdH];
        int[] prevCanvas = null;
        List<Frame> frames = new ArrayList<>();

        int disposal = 0;
        boolean hasTrans = false;
        int transIdx = -1;
        int delayMs = DEFAULT_DELAY_MS;

        while (pos < data.length && frames.size() < maxFrames) {
            int block = data[pos++] & 0xFF;
            if (block == 0x3B) { // Trailer
                break;
            } else if (block == 0x21) { // Extension
                if (pos >= data.length) break;
                int label = data[pos++] & 0xFF;
                if (label == 0xF9 && pos + 5 < data.length) {
                    int size = data[pos++] & 0xFF;
                    if (size == 4) {
                        int gcePacked = data[pos] & 0xFF;
                        disposal = (gcePacked >>> 2) & 0x07;
                        hasTrans = (gcePacked & 0x01) != 0;
                        int delayCs = readU16(data, pos + 1);
                        delayMs = delayCs <= 1 ? DEFAULT_DELAY_MS : delayCs * 10;
                        transIdx = data[pos + 3] & 0xFF;
                        pos += 4;
                    } else {
                        pos += size;
                    }
                    pos = skipSubBlocks(data, pos);
                } else {
                    pos = skipSubBlocks(data, pos);
                }
            } else if (block == 0x2C) { // Image Descriptor
                if (pos + 9 > data.length) break;
                int ix = readU16(data, pos);
                int iy = readU16(data, pos + 2);
                int iw = readU16(data, pos + 4);
                int ih = readU16(data, pos + 6);
                int imgPacked = data[pos + 8] & 0xFF;
                pos += 9;

                int[] ct = gct;
                if ((imgPacked & 0x80) != 0) {
                    int lctSize = 1 << ((imgPacked & 0x07) + 1);
                    if (pos + lctSize * 3 > data.length) break;
                    ct = readColorTable(data, pos, lctSize);
                    pos += lctSize * 3;
                }
                boolean interlaced = (imgPacked & 0x40) != 0;
                if (pos >= data.length) break;
                int minCodeSize = data[pos++] & 0xFF;

                ByteArrayOutputStream lzwBuf = new ByteArrayOutputStream(1024);
                while (pos < data.length) {
                    int subLen = data[pos++] & 0xFF;
                    if (subLen == 0) break;
                    int avail = Math.min(subLen, data.length - pos);
                    lzwBuf.write(data, pos, avail);
                    pos += avail;
                }
                if (ct == null || iw <= 0 || ih <= 0) {
                    continue;
                }

                byte[] indices = lzwDecode(lzwBuf.toByteArray(), minCodeSize, iw * ih);
                if (indices == null) {
                    break;
                }

                if (disposal == 3) {
                    prevCanvas = Arrays.copyOf(canvas, canvas.length);
                }

                int pass = 1;
                int inc = 8;
                int iline = 0;
                for (int row = 0; row < ih; row++) {
                    int destRow = row;
                    if (interlaced) {
                        if (iline >= ih) {
                            pass++;
                            switch (pass) {
                                case 2: iline = 4; break;
                                case 3: iline = 2; inc = 4; break;
                                case 4: iline = 1; inc = 2; break;
                                default: break;
                            }
                        }
                        destRow = iline;
                        iline += inc;
                    }
                    int dy = iy + destRow;
                    if (dy < 0 || dy >= lsdH) continue;
                    int srcOff = row * iw;
                    int dstOff = dy * lsdW;
                    for (int col = 0; col < iw; col++) {
                        int dx = ix + col;
                        if (dx < 0 || dx >= lsdW) continue;
                        int idx = indices[srcOff + col] & 0xFF;
                        if (hasTrans && idx == transIdx) continue;
                        if (idx < ct.length) {
                            canvas[dstOff + dx] = ct[idx];
                        }
                    }
                }

                frames.add(new Frame(Arrays.copyOf(canvas, canvas.length), lsdW, lsdH, delayMs));

                if (disposal == 2) {
                    for (int row = 0; row < ih; row++) {
                        int dy = iy + row;
                        if (dy < 0 || dy >= lsdH) continue;
                        int dstOff = dy * lsdW;
                        for (int col = 0; col < iw; col++) {
                            int dx = ix + col;
                            if (dx >= 0 && dx < lsdW) {
                                canvas[dstOff + dx] = 0;
                            }
                        }
                    }
                } else if (disposal == 3 && prevCanvas != null) {
                    System.arraycopy(prevCanvas, 0, canvas, 0, canvas.length);
                }

                disposal = 0;
                hasTrans = false;
                transIdx = -1;
                delayMs = DEFAULT_DELAY_MS;
            } else if (block == 0) {
                continue;
            } else {
                break;
            }
        }
        return frames.isEmpty() ? null : new DecodedImage(lsdW, lsdH, frames);
    }

    private static int readU16(byte[] b, int off) {
        return (b[off] & 0xFF) | ((b[off + 1] & 0xFF) << 8);
    }

    private static int[] readColorTable(byte[] data, int off, int count) {
        int[] ct = new int[count];
        for (int i = 0; i < count; i++) {
            int r = data[off + i * 3] & 0xFF;
            int g = data[off + i * 3 + 1] & 0xFF;
            int b = data[off + i * 3 + 2] & 0xFF;
            ct[i] = 0xFF000000 | (r << 16) | (g << 8) | b;
        }
        return ct;
    }

    private static int skipSubBlocks(byte[] data, int pos) {
        while (pos < data.length) {
            int len = data[pos++] & 0xFF;
            if (len == 0) break;
            pos += len;
        }
        return Math.min(pos, data.length);
    }

    private static byte[] lzwDecode(byte[] input, int minCodeSize, int pixelCount) {
        if (minCodeSize < 2 || minCodeSize > 8 || pixelCount <= 0) {
            return null;
        }
        final int maxStack = 4096;
        int clearCode = 1 << minCodeSize;
        int endCode = clearCode + 1;
        int available = clearCode + 2;
        int oldCode = -1;
        int codeSize = minCodeSize + 1;
        int codeMask = (1 << codeSize) - 1;

        int[] prefix = new int[maxStack];
        byte[] suffix = new byte[maxStack];
        byte[] pixelStack = new byte[maxStack + 1];
        for (int code = 0; code < clearCode; code++) {
            prefix[code] = 0;
            suffix[code] = (byte) code;
        }

        byte[] out = new byte[pixelCount];
        int outPos = 0;
        int inPos = 0;
        int datum = 0;
        int bits = 0;
        int first = 0;
        int top = 0;

        while (outPos < pixelCount) {
            if (top == 0) {
                while (bits < codeSize) {
                    if (inPos >= input.length) {
                        return out;
                    }
                    datum |= (input[inPos++] & 0xFF) << bits;
                    bits += 8;
                }
                int code = datum & codeMask;
                datum >>>= codeSize;
                bits -= codeSize;

                if (code == clearCode) {
                    codeSize = minCodeSize + 1;
                    codeMask = (1 << codeSize) - 1;
                    available = clearCode + 2;
                    oldCode = -1;
                    continue;
                }
                if (code == endCode) {
                    break;
                }
                if (oldCode == -1) {
                    if (code >= clearCode) return null;
                    out[outPos++] = suffix[code];
                    oldCode = code;
                    first = code;
                    continue;
                }
                int inCode = code;
                if (code >= available) {
                    if (code > available) return null;
                    pixelStack[top++] = (byte) first;
                    code = oldCode;
                }
                while (code >= clearCode) {
                    if (top >= maxStack) return null;
                    pixelStack[top++] = suffix[code];
                    code = prefix[code];
                }
                first = suffix[code] & 0xFF;
                pixelStack[top++] = (byte) first;
                if (available < maxStack) {
                    prefix[available] = oldCode;
                    suffix[available] = (byte) first;
                    available++;
                    if ((available & codeMask) == 0 && available < maxStack) {
                        codeSize++;
                        codeMask += available;
                    }
                }
                oldCode = inCode;
            }
            top--;
            out[outPos++] = pixelStack[top];
        }
        return out;
    }

    // -------------------------------------------------------------------------
    // Pure-Java GIF89a Encoder (fixed 6x6x6 + grayscale + transparent palette)
    // -------------------------------------------------------------------------

    private static final int TRANS_INDEX = 255;
    private static final byte[] GLOBAL_PALETTE_256 = buildWebSafePalette256();

    private static byte[] buildWebSafePalette256() {
        byte[] pal = new byte[256 * 3];
        int idx = 0;
        // 0..215: 6x6x6 RGB color cube
        for (int r = 0; r < 6; r++) {
            for (int g = 0; g < 6; g++) {
                for (int b = 0; b < 6; b++) {
                    pal[idx * 3] = (byte) (r * 51);
                    pal[idx * 3 + 1] = (byte) (g * 51);
                    pal[idx * 3 + 2] = (byte) (b * 51);
                    idx++;
                }
            }
        }
        // 216..254: 39 grayscale shades
        for (int i = 0; i < 39; i++) {
            int v = (i * 255) / 38;
            pal[idx * 3] = (byte) v;
            pal[idx * 3 + 1] = (byte) v;
            pal[idx * 3 + 2] = (byte) v;
            idx++;
        }
        // 255: transparent placeholder
        pal[TRANS_INDEX * 3] = 0;
        pal[TRANS_INDEX * 3 + 1] = 0;
        pal[TRANS_INDEX * 3 + 2] = 0;
        return pal;
    }

    private static int quantizeRgb(int argb) {
        int a = (argb >>> 24) & 0xFF;
        if (a < 128) {
            return TRANS_INDEX;
        }
        int r = (argb >>> 16) & 0xFF;
        int g = (argb >>> 8) & 0xFF;
        int b = argb & 0xFF;
        if (Math.abs(r - g) <= 8 && Math.abs(g - b) <= 8 && Math.abs(r - b) <= 8) {
            int gray = (r + g + b) / 3;
            return 216 + (gray * 38 + 127) / 255;
        }
        int ri = (r * 5 + 127) / 255;
        int gi = (g * 5 + 127) / 255;
        int bi = (b * 5 + 127) / 255;
        return ri * 36 + gi * 6 + bi;
    }

    public static byte[] encodeGif(List<Frame> frames, int width, int height) {
        if (frames == null || frames.isEmpty() || width <= 0 || height <= 0) {
            return null;
        }
        ByteArrayOutputStream out = new ByteArrayOutputStream(8192);
        // Header
        out.write('G'); out.write('I'); out.write('F');
        out.write('8'); out.write('9'); out.write('a');
        // Logical Screen Descriptor
        writeU16(out, width);
        writeU16(out, height);
        out.write(0xF7); // GCT present, 8-bit color, 256 entries
        out.write(TRANS_INDEX);
        out.write(0);
        // Global Color Table (256 * 3)
        out.write(GLOBAL_PALETTE_256, 0, GLOBAL_PALETTE_256.length);

        // NETSCAPE2.0 looping application extension
        if (frames.size() > 1) {
            out.write(0x21);
            out.write(0xFF);
            out.write(11);
            out.write('N'); out.write('E'); out.write('T'); out.write('S');
            out.write('C'); out.write('A'); out.write('P'); out.write('E');
            out.write('2'); out.write('.'); out.write('0');
            out.write(3);
            out.write(1);
            writeU16(out, 0); // Infinite loop
            out.write(0);
        }

        byte[] indexed = new byte[width * height];
        for (Frame frame : frames) {
            int[] pixels = frame.argb;
            for (int i = 0; i < indexed.length; i++) {
                indexed[i] = (byte) quantizeRgb(pixels[i]);
            }
            // Graphic Control Extension (disposal=2 restore-to-bg, transparent=TRANS_INDEX)
            int delayCs = Math.max(2, (frame.delayMs + 5) / 10);
            out.write(0x21);
            out.write(0xF9);
            out.write(4);
            out.write(0x09); // disposal=2 (010), transparent=1
            writeU16(out, delayCs);
            out.write(TRANS_INDEX);
            out.write(0);

            // Image Descriptor
            out.write(0x2C);
            writeU16(out, 0);
            writeU16(out, 0);
            writeU16(out, width);
            writeU16(out, height);
            out.write(0);

            // Image Data (LZW minCodeSize = 8)
            out.write(8);
            lzwEncodeToSubBlocks(indexed, 8, out);
            out.write(0); // Block terminator
        }
        out.write(0x3B); // GIF Trailer
        return out.toByteArray();
    }

    private static void writeU16(ByteArrayOutputStream out, int v) {
        out.write(v & 0xFF);
        out.write((v >>> 8) & 0xFF);
    }

    private static void lzwEncodeToSubBlocks(byte[] pixels, int minCodeSize, ByteArrayOutputStream out) {
        final int clearCode = 1 << minCodeSize;
        final int eofCode = clearCode + 1;
        final int maxCode = 4095;
        final int hashSize = 5003;

        int[] htab = new int[hashSize];
        int[] codetab = new int[hashSize];
        Arrays.fill(htab, -1);

        int nBits = minCodeSize + 1;
        int nextCode = eofCode + 1;
        int curAccum = 0;
        int curBits = 0;

        byte[] block = new byte[255];
        int blockLen = 0;

        // Helper inline via small local object
        class BitWriter {
            int acc = 0;
            int bits = 0;
            int bLen = 0;

            void emit(int code, int width) {
                acc |= (code << bits);
                bits += width;
                while (bits >= 8) {
                    block[bLen++] = (byte) (acc & 0xFF);
                    acc >>>= 8;
                    bits -= 8;
                    if (bLen == 255) {
                        out.write(255);
                        out.write(block, 0, 255);
                        bLen = 0;
                    }
                }
            }

            void finish() {
                if (bits > 0) {
                    block[bLen++] = (byte) (acc & 0xFF);
                }
                if (bLen > 0) {
                    out.write(bLen);
                    out.write(block, 0, bLen);
                    bLen = 0;
                }
            }
        }
        BitWriter bw = new BitWriter();
        bw.emit(clearCode, nBits);

        int ent = pixels[0] & 0xFF;
        for (int i = 1; i < pixels.length; i++) {
            int c = pixels[i] & 0xFF;
            int fcode = (c << 12) | ent;
            int h = (c << 4) ^ ent;
            if (h >= hashSize) h %= hashSize;

            boolean matched = false;
            if (htab[h] == fcode) {
                ent = codetab[h];
                matched = true;
            } else if (htab[h] >= 0) {
                int disp = hashSize - h;
                if (h == 0) disp = 1;
                while (true) {
                    h -= disp;
                    if (h < 0) h += hashSize;
                    if (htab[h] == fcode) {
                        ent = codetab[h];
                        matched = true;
                        break;
                    }
                    if (htab[h] < 0) {
                        break;
                    }
                }
            }
            if (!matched) {
                bw.emit(ent, nBits);
                ent = c;
                if (nextCode <= maxCode) {
                    if (nextCode > (1 << nBits) - 1 && nBits < 12) {
                        nBits++;
                    }
                    codetab[h] = nextCode++;
                    htab[h] = fcode;
                } else {
                    bw.emit(clearCode, nBits);
                    Arrays.fill(htab, -1);
                    nextCode = eofCode + 1;
                    nBits = minCodeSize + 1;
                }
            }
        }
        bw.emit(ent, nBits);
        bw.emit(eofCode, nBits);
        bw.finish();
    }
}
