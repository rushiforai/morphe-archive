package dev.cliplink.extension.android;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.BinaryBitmap;
import com.google.zxing.DecodeHintType;
import com.google.zxing.LuminanceSource;
import com.google.zxing.PlanarYUVLuminanceSource;
import com.google.zxing.ReaderException;
import com.google.zxing.Result;
import com.google.zxing.common.HybridBinarizer;
import com.google.zxing.qrcode.QRCodeReader;

import java.nio.ByteBuffer;
import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;

/**
 * Pure-Java on-device QR decoder backed by ZXing core.
 *
 * <p>Decodes grayscale luminance planes without any network calls or logging of decoded payloads.
 */
final class ClinkQrDecoder {
    private static final Map<DecodeHintType, Object> HINTS = createHints();

    private ClinkQrDecoder() {
    }

    private static Map<DecodeHintType, Object> createHints() {
        Map<DecodeHintType, Object> hints = new EnumMap<DecodeHintType, Object>(DecodeHintType.class);
        hints.put(DecodeHintType.CHARACTER_SET, "UTF-8");
        hints.put(DecodeHintType.POSSIBLE_FORMATS, Collections.singletonList(BarcodeFormat.QR_CODE));
        return Collections.unmodifiableMap(hints);
    }

    /**
     * Copies a tight {@code width * height} Y-luminance plane from {@code buffer}, accounting for
     * {@code rowStride} and {@code pixelStride}. Returns {@code null} if inputs are invalid.
     */
    static byte[] extractLuminance(
            ByteBuffer buffer,
            int width,
            int height,
            int rowStride,
            int pixelStride,
            byte[] reuse) {
        if (buffer == null || width <= 0 || height <= 0 || rowStride < width || pixelStride < 1) {
            return null;
        }
        int total = width * height;
        if (total / width != height) {
            return null;
        }
        ByteBuffer view = buffer.duplicate();
        view.clear();
        int minRequired = (height - 1) * rowStride + (width - 1) * pixelStride + 1;
        if (view.capacity() < minRequired) {
            return null;
        }
        byte[] out = (reuse != null && reuse.length == total) ? reuse : new byte[total];
        if (pixelStride == 1 && rowStride == width) {
            view.get(out, 0, total);
            return out;
        }
        if (pixelStride == 1) {
            for (int row = 0; row < height; row++) {
                view.position(row * rowStride);
                view.get(out, row * width, width);
            }
            return out;
        }
        for (int row = 0; row < height; row++) {
            int rowOffset = row * rowStride;
            int outOffset = row * width;
            for (int col = 0; col < width; col++) {
                out[outOffset + col] = view.get(rowOffset + (col * pixelStride));
            }
        }
        return out;
    }

    /**
     * Decodes a QR code from a tight {@code width * height} luminance buffer.
     *
     * @param tryInverted when true, retries with inverted luminance if normal binarization misses
     * @return decoded QR text, or {@code null} when no QR code is detected
     */
    static String decodeQr(byte[] luminance, int width, int height, boolean tryInverted) {
        if (luminance == null || width <= 0 || height <= 0 || luminance.length < width * height) {
            return null;
        }
        PlanarYUVLuminanceSource source = new PlanarYUVLuminanceSource(
                luminance, width, height, 0, 0, width, height, false);
        QRCodeReader reader = new QRCodeReader();
        String text = tryDecode(reader, source);
        if (text != null || !tryInverted) {
            return text;
        }
        return tryDecode(reader, source.invert());
    }

    private static String tryDecode(QRCodeReader reader, LuminanceSource source) {
        try {
            BinaryBitmap bitmap = new BinaryBitmap(new HybridBinarizer(source));
            Result result = reader.decode(bitmap, HINTS);
            return result != null ? result.getText() : null;
        } catch (ReaderException notFound) {
            return null;
        } finally {
            reader.reset();
        }
    }
}
