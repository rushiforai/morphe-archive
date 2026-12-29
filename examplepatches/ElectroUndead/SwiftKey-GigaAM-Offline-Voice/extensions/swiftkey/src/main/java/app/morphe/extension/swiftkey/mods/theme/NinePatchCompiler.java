package app.morphe.extension.swiftkey.mods.theme;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;

import java.io.ByteArrayOutputStream;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.ArrayList;
import java.util.List;
import java.util.zip.CRC32;

/**
 * Compiles raw Android {@code .9.png} images (with 1px black stretch/padding border lines)
 * into compiled NinePatch PNGs containing an {@code npTc} chunk that Android's
 * {@link BitmapFactory} and SwiftKey's theme engine decode natively as {@code NinePatchDrawable}.
 *
 * Also provides WebP/JPG -> PNG conversion for theme backgrounds so SwiftKey's loader
 * and Theme Studio's preview render them reliably.
 */
public final class NinePatchCompiler {

    private static final byte[] PNG_SIGNATURE = new byte[]{
            (byte) 0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A
    };
    private static final int NO_COLOR = 0x00000001;

    private NinePatchCompiler() {
    }

    /** Returns true if {@code bytes} starts with the 8-byte PNG signature. */
    public static boolean isPng(byte[] bytes) {
        if (bytes == null || bytes.length < 33) return false;
        for (int i = 0; i < PNG_SIGNATURE.length; i++) {
            if (bytes[i] != PNG_SIGNATURE[i]) return false;
        }
        return true;
    }

    /** Returns true if {@code pngBytes} already contains a compiled Android {@code npTc} chunk. */
    public static boolean hasNpTcChunk(byte[] pngBytes) {
        if (!isPng(pngBytes)) return false;
        int pos = 8;
        while (pos + 12 <= pngBytes.length) {
            int len = readIntBE(pngBytes, pos);
            if (len < 0 || pos + 12L + len > pngBytes.length) break;
            if (pngBytes[pos + 4] == 'n'
                    && pngBytes[pos + 5] == 'p'
                    && pngBytes[pos + 6] == 'T'
                    && pngBytes[pos + 7] == 'c') {
                return true;
            }
            pos += 12 + len;
        }
        return false;
    }

    /**
     * Builds the big-endian Android {@code Res_png_9patch} payload for an {@code npTc} PNG chunk.
     * Coordinates are in the cropped (border-stripped) image space {@code [0..cw]} / {@code [0..ch]}.
     */
    public static byte[] buildNpTcChunk(
            int[] xDivs,
            int[] yDivs,
            int padLeft,
            int padRight,
            int padTop,
            int padBottom
    ) {
        int numX = xDivs.length;
        int numY = yDivs.length;
        int numColors = (numX + 1) * (numY + 1);
        int size = 32 + (numX + numY + numColors) * 4;
        ByteBuffer buf = ByteBuffer.allocate(size).order(ByteOrder.BIG_ENDIAN);
        buf.put((byte) 0);           // wasDeserialized = 0 (on-disk format)
        buf.put((byte) numX);
        buf.put((byte) numY);
        buf.put((byte) numColors);
        buf.putInt(0);               // xDivsOffset (0 in file)
        buf.putInt(0);               // yDivsOffset (0 in file)
        buf.putInt(Math.max(0, padLeft));
        buf.putInt(Math.max(0, padRight));
        buf.putInt(Math.max(0, padTop));
        buf.putInt(Math.max(0, padBottom));
        buf.putInt(0);               // colorsOffset (0 in file)
        for (int x : xDivs) buf.putInt(x);
        for (int y : yDivs) buf.putInt(y);
        for (int i = 0; i < numColors; i++) buf.putInt(NO_COLOR);
        return buf.array();
    }

    /**
     * Injects an {@code npTc} chunk immediately after {@code IHDR} in a valid PNG byte stream.
     * Pure Java (safe on both JVM tests and Android).
     */
    public static byte[] injectNpTcChunk(byte[] pngBytes, byte[] npTcPayload) {
        if (!isPng(pngBytes) || npTcPayload == null || npTcPayload.length < 32) {
            return pngBytes;
        }
        int ihdrLen = readIntBE(pngBytes, 8);
        int afterIhdr = 8 + 12 + ihdrLen;
        if (ihdrLen <= 0 || afterIhdr > pngBytes.length) {
            return pngBytes;
        }

        byte[] typeBytes = new byte[]{'n', 'p', 'T', 'c'};
        CRC32 crc = new CRC32();
        crc.update(typeBytes);
        crc.update(npTcPayload);
        int crcVal = (int) crc.getValue();

        ByteArrayOutputStream out = new ByteArrayOutputStream(pngBytes.length + 12 + npTcPayload.length);
        out.write(pngBytes, 0, afterIhdr);
        writeIntBE(out, npTcPayload.length);
        out.write(typeBytes, 0, 4);
        out.write(npTcPayload, 0, npTcPayload.length);
        writeIntBE(out, crcVal);
        out.write(pngBytes, afterIhdr, pngBytes.length - afterIhdr);
        return out.toByteArray();
    }

    /**
     * Compiles a raw {@code .9.png} on Android: reads the 1px black border guides,
     * crops off the 1px border, re-encodes as PNG, and injects the {@code npTc} chunk.
     * Already-compiled {@code .9.png} files are returned unchanged.
     */
    public static byte[] compileRawNinePatchAndroid(byte[] rawBytes) {
        if (rawBytes == null || rawBytes.length == 0) return rawBytes;
        if (hasNpTcChunk(rawBytes)) return rawBytes;
        try {
            BitmapFactory.Options opts = new BitmapFactory.Options();
            opts.inScaled = false;
            Bitmap src = BitmapFactory.decodeByteArray(rawBytes, 0, rawBytes.length, opts);
            if (src == null) return rawBytes;
            int w = src.getWidth();
            int h = src.getHeight();
            if (w <= 2 || h <= 2) {
                src.recycle();
                return rawBytes;
            }
            int cw = w - 2;
            int ch = h - 2;

            int[] topRow = new int[cw];
            int[] bottomRow = new int[cw];
            int[] leftCol = new int[ch];
            int[] rightCol = new int[ch];
            src.getPixels(topRow, 0, cw, 1, 0, cw, 1);
            src.getPixels(bottomRow, 0, cw, 1, h - 1, cw, 1);
            src.getPixels(leftCol, 0, 1, 0, 1, 1, ch);
            src.getPixels(rightCol, 0, 1, w - 1, 1, 1, ch);

            int[] xDivs = extractDivs(topRow, cw);
            int[] yDivs = extractDivs(leftCol, ch);
            int[] padX = extractPadding(bottomRow, xDivs, cw);
            int[] padY = extractPadding(rightCol, yDivs, ch);

            Bitmap cropped = Bitmap.createBitmap(src, 1, 1, cw, ch);
            src.recycle();

            ByteArrayOutputStream pngOut = new ByteArrayOutputStream();
            boolean compressed = cropped.compress(Bitmap.CompressFormat.PNG, 100, pngOut);
            cropped.recycle();
            if (!compressed) return rawBytes;

            byte[] npTc = buildNpTcChunk(xDivs, yDivs, padX[0], padX[1], padY[0], padY[1]);
            return injectNpTcChunk(pngOut.toByteArray(), npTc);
        } catch (Throwable ignored) {
            return rawBytes;
        }
    }

    /**
     * Converts WebP/JPG images to PNG on Android so SwiftKey's asset loader and preview
     * decode them uniformly. PNG inputs are returned unchanged.
     */
    public static byte[] convertToPngAndroid(byte[] rawBytes) {
        if (rawBytes == null || rawBytes.length == 0) return rawBytes;
        if (isPng(rawBytes)) return rawBytes;
        try {
            BitmapFactory.Options opts = new BitmapFactory.Options();
            opts.inScaled = false;
            Bitmap bmp = BitmapFactory.decodeByteArray(rawBytes, 0, rawBytes.length, opts);
            if (bmp == null) return rawBytes;
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            boolean ok = bmp.compress(Bitmap.CompressFormat.PNG, 100, out);
            bmp.recycle();
            return ok ? out.toByteArray() : rawBytes;
        } catch (Throwable ignored) {
            return rawBytes;
        }
    }

    static int[] extractDivs(int[] line, int len) {
        List<Integer> divs = new ArrayList<>();
        boolean inMark = false;
        for (int i = 0; i < len; i++) {
            boolean black = isGuideBlack(line[i]);
            if (black && !inMark) {
                divs.add(i);
                inMark = true;
            } else if (!black && inMark) {
                divs.add(i);
                inMark = false;
            }
        }
        if (inMark) {
            divs.add(len);
        }
        if (divs.isEmpty()) {
            // Fallback: stretch center third so the drawable still scales cleanly.
            int a = Math.max(0, len / 3);
            int b = Math.max(a + 1, (len * 2) / 3);
            return new int[]{a, Math.min(b, len)};
        }
        int[] arr = new int[divs.size()];
        for (int i = 0; i < divs.size(); i++) arr[i] = divs.get(i);
        return arr;
    }

    static int[] extractPadding(int[] line, int[] fallbackDivs, int len) {
        int first = -1;
        int last = -1;
        for (int i = 0; i < len; i++) {
            if (isGuideBlack(line[i])) {
                if (first < 0) first = i;
                last = i;
            }
        }
        if (first >= 0 && last >= first) {
            return new int[]{first, len - 1 - last};
        }
        if (fallbackDivs != null && fallbackDivs.length >= 2) {
            return new int[]{fallbackDivs[0], Math.max(0, len - fallbackDivs[fallbackDivs.length - 1])};
        }
        return new int[]{0, 0};
    }

    private static boolean isGuideBlack(int argb) {
        int a = (argb >>> 24) & 0xFF;
        int r = (argb >>> 16) & 0xFF;
        int g = (argb >>> 8) & 0xFF;
        int b = argb & 0xFF;
        return a > 128 && r < 64 && g < 64 && b < 64;
    }

    private static int readIntBE(byte[] b, int off) {
        return ((b[off] & 0xFF) << 24)
                | ((b[off + 1] & 0xFF) << 16)
                | ((b[off + 2] & 0xFF) << 8)
                | (b[off + 3] & 0xFF);
    }

    private static void writeIntBE(ByteArrayOutputStream out, int v) {
        out.write((v >>> 24) & 0xFF);
        out.write((v >>> 16) & 0xFF);
        out.write((v >>> 8) & 0xFF);
        out.write(v & 0xFF);
    }
}
