package me.toidicakhia.extension.tdtu.m3e.qr;

import android.content.Context;
import android.content.res.AssetManager;
import android.graphics.Bitmap;
import android.graphics.ImageFormat;
import android.media.Image;
import android.os.Build;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * Reflection wrapper over the host APK's bundled {@code com.google.android.libraries.barhopper.BarhopperV3}
 * paired with a pure-Java Protobuf wire decoder and {@code YUV_420_888} -> NV21 converter.
 *
 * <p>Never logs decoded values, QR tokens, or attendance codes. Never throws on malformed input or
 * missing native libraries.
 */
public final class M3eBarhopperDecoder {

    private static final String BARHOPPER_CLASS =
            "com.google.android.libraries.barhopper.BarhopperV3";
    private static final String RECOGNITION_OPTIONS_CLASS =
            "com.google.android.libraries.barhopper.RecognitionOptions";

    private static final int WIRE_VARINT = 0;
    private static final int WIRE_FIXED64 = 1;
    private static final int WIRE_LENGTH_DELIMITED = 2;
    private static final int WIRE_FIXED32 = 5;

    private static final String ASSET_DETECTION_MODEL =
            "mlkit_barcode_models/barcode_ssd_mobilenet_v1_dmp25_quant.tflite";
    private static final String ASSET_ONED_AUTO_REGRESSOR =
            "mlkit_barcode_models/oned_auto_regressor_mobile.tflite";
    private static final String ASSET_ONED_FEATURE_EXTRACTOR =
            "mlkit_barcode_models/oned_feature_extractor_mobile.tflite";

    private static final double SSD_INPUT_SIZE = 320.0;
    private static final int[] ANCHOR_LAYER_COUNTS = {5, 7, 7, 7, 5, 5};
    private static final double[][] ANCHOR_SCALES_AND_ASPECTS = {
            // Layer 0 (stride 16, 5 anchors)
            {0.075, 1.0}, {0.1, 1.0}, {0.125, 1.0}, {0.2, 2.0}, {0.2, 0.5},
            // Layer 1 (stride 32, 7 anchors)
            {0.15, 1.0}, {0.2, 1.0}, {0.25, 1.0}, {0.35, 2.0}, {0.35, 0.5}, {0.35, 3.0}, {0.35, 0.3333},
            // Layer 2 (stride 64, 7 anchors)
            {0.3, 1.0}, {0.4, 1.0}, {0.5, 1.0}, {0.5, 2.0}, {0.5, 0.5}, {0.5, 3.0}, {0.5, 0.3333},
            // Layer 3 (stride 128, 7 anchors)
            {0.6, 1.0}, {0.8, 1.0}, {1.0, 1.0}, {0.65, 2.0}, {0.65, 0.5}, {0.65, 3.0}, {0.65, 0.3333},
            // Layer 4 (stride 256, 5 anchors)
            {1.0, 1.0}, {0.8, 2.0}, {0.8, 0.5}, {0.8, 3.0}, {0.8, 0.3333},
            // Layer 5 (stride 512, 5 anchors)
            {1.0, 1.0}, {0.95, 2.0}, {0.95, 0.5}, {0.95, 3.0}, {0.95, 0.3333}
    };

    private static final int MAX_DECODED_CODES = 128;
    private static final int MAX_PROTO_FIELD_NUMBER = 0x1FFFFFFF;

    /**
     * Bitmask of all standard 1D + 2D barcode formats supported by {@code RecognitionOptions}:
     * CODE_128 (1) | CODE_39 (2) | CODE_93 (4) | CODABAR (8) | DATA_MATRIX (16) | EAN_13 (32) |
     * EAN_8 (64) | ITF (128) | QR_CODE (256) | UPC_A (512) | UPC_E (1024) | PDF417 (2048) |
     * AZTEC (4096). Note: 0 is {@code UNRECOGNIZED} in BarhopperV3.
     */
    public static final int BARCODE_FORMATS_ALL = 0x1FFF;

    /** Single decoded barcode/QR result. */
    public static final class DecodedCode {
        public final int format;
        public final String rawValue;
        public final String displayValue;

        public DecodedCode(int format, String rawValue, String displayValue) {
            this.format = format;
            this.rawValue = rawValue != null ? rawValue : "";
            this.displayValue = displayValue != null ? displayValue : "";
        }
    }

    private static final class ProtoReader {
        final byte[] buf;
        final int end;
        int pos;
        boolean ok = true;

        ProtoReader(byte[] buf, int start, int end) {
            this.buf = buf;
            this.pos = start;
            this.end = end;
        }

        long readVarint() {
            long result = 0L;
            int shift = 0;
            for (int i = 0; i < 10; i++) {
                if (pos >= end) {
                    ok = false;
                    return 0L;
                }
                int b = buf[pos++] & 0xFF;
                if (i == 9 && (b & 0xFE) != 0) {
                    // 10th byte may only carry bit 63 (0x00 or 0x01); anything else overflows uint64.
                    ok = false;
                    return 0L;
                }
                result |= (long) (b & 0x7F) << shift;
                if ((b & 0x80) == 0) {
                    return result;
                }
                shift += 7;
            }
            // Exceeded 10 bytes with continuation bit still set.
            ok = false;
            return 0L;
        }

        int readLength() {
            long lenLong = readVarint();
            if (!ok) {
                return -1;
            }
            if (lenLong < 0L || lenLong > Integer.MAX_VALUE) {
                ok = false;
                return -1;
            }
            int len = (int) lenLong;
            if (len < 0 || len > end - pos) {
                ok = false;
                return -1;
            }
            return len;
        }

        boolean skipField(int wireType) {
            switch (wireType) {
                case WIRE_VARINT:
                    readVarint();
                    return ok;
                case WIRE_FIXED64:
                    if (end - pos < 8) {
                        ok = false;
                        return false;
                    }
                    pos += 8;
                    return true;
                case WIRE_LENGTH_DELIMITED:
                    int len = readLength();
                    if (!ok || len < 0) {
                        return false;
                    }
                    pos += len;
                    return true;
                case WIRE_FIXED32:
                    if (end - pos < 4) {
                        ok = false;
                        return false;
                    }
                    pos += 4;
                    return true;
                default:
                    // Wire types 3, 4 (deprecated groups) and 6, 7 (invalid) bail cleanly.
                    ok = false;
                    return false;
            }
        }
    }

    private static final class ReflectionHandles {
        final Constructor<?> barhopperCtor;
        final Method createMethod;
        final Method createWithClientOptionsMethod;
        final Field nativePointerField;
        final Method recognizeNativeMethod;
        final Method recognizeBitmapNativeMethod;
        final Method recognizeNv21FallbackMethod;
        final Method recognizeBitmapFallbackMethod;
        final Method closeMethod;
        final Constructor<?> optionsCtor;
        final Method setBarcodeFormatsMethod;

        ReflectionHandles(
                Constructor<?> barhopperCtor,
                Method createMethod,
                Method createWithClientOptionsMethod,
                Field nativePointerField,
                Method recognizeNativeMethod,
                Method recognizeBitmapNativeMethod,
                Method recognizeNv21FallbackMethod,
                Method recognizeBitmapFallbackMethod,
                Method closeMethod,
                Constructor<?> optionsCtor,
                Method setBarcodeFormatsMethod
        ) {
            this.barhopperCtor = barhopperCtor;
            this.createMethod = createMethod;
            this.createWithClientOptionsMethod = createWithClientOptionsMethod;
            this.nativePointerField = nativePointerField;
            this.recognizeNativeMethod = recognizeNativeMethod;
            this.recognizeBitmapNativeMethod = recognizeBitmapNativeMethod;
            this.recognizeNv21FallbackMethod = recognizeNv21FallbackMethod;
            this.recognizeBitmapFallbackMethod = recognizeBitmapFallbackMethod;
            this.closeMethod = closeMethod;
            this.optionsCtor = optionsCtor;
            this.setBarcodeFormatsMethod = setBarcodeFormatsMethod;
        }
    }

    private static final Object REFLECTION_LOCK = new Object();
    private static boolean sReflectionResolved;
    private static ReflectionHandles sHandles;

    private Object barhopper;
    private Object recognitionOptions;
    private boolean initialized;
    private boolean initializedWithModels;

    public M3eBarhopperDecoder() {
    }

    /**
     * Pure-Java Protobuf wire decoder for {@code BarhopperResponse}.
     *
     * <ul>
     *   <li>{@code BarhopperResponse} field 1 (length-delimited): repeated {@code Barcode}</li>
     *   <li>{@code Barcode} field 1 (varint): {@code format}</li>
     *   <li>{@code Barcode} field 2 (length-delimited): {@code raw_value} (UTF-8)</li>
     *   <li>{@code Barcode} field 3 (length-delimited): {@code display_value} (UTF-8)</li>
     * </ul>
     */
    public static List<DecodedCode> parseBarhopperResponse(byte[] protoBytes) {
        ArrayList<DecodedCode> out = new ArrayList<>();
        if (protoBytes == null || protoBytes.length == 0) {
            return out;
        }
        ProtoReader reader = new ProtoReader(protoBytes, 0, protoBytes.length);
        while (reader.pos < reader.end && out.size() < MAX_DECODED_CODES) {
            long tag = reader.readVarint();
            if (!reader.ok || tag <= 0L) {
                break;
            }
            long fieldNumber = tag >>> 3;
            int wireType = (int) (tag & 0x7L);
            if (fieldNumber <= 0L || fieldNumber > MAX_PROTO_FIELD_NUMBER) {
                break;
            }
            if (fieldNumber == 1L && wireType == WIRE_LENGTH_DELIMITED) {
                int len = reader.readLength();
                if (!reader.ok || len < 0) {
                    break;
                }
                int subStart = reader.pos;
                int subEnd = subStart + len;
                reader.pos = subEnd;
                DecodedCode code = parseBarcode(protoBytes, subStart, subEnd);
                if (code != null) {
                    out.add(code);
                }
            } else if (!reader.skipField(wireType)) {
                break;
            }
        }
        return out;
    }

    private static DecodedCode parseBarcode(byte[] buf, int start, int end) {
        if (start >= end) {
            return null;
        }
        ProtoReader reader = new ProtoReader(buf, start, end);
        int format = 0;
        String rawValue = "";
        String displayValue = "";

        while (reader.pos < reader.end) {
            long tag = reader.readVarint();
            if (!reader.ok || tag <= 0L) {
                return null;
            }
            long fieldNumber = tag >>> 3;
            int wireType = (int) (tag & 0x7L);
            if (fieldNumber <= 0L || fieldNumber > MAX_PROTO_FIELD_NUMBER) {
                return null;
            }
            if (fieldNumber == 1L && wireType == WIRE_VARINT) {
                long fmt = reader.readVarint();
                if (!reader.ok) {
                    return null;
                }
                format = (int) fmt;
            } else if (fieldNumber == 2L && wireType == WIRE_LENGTH_DELIMITED) {
                int len = reader.readLength();
                if (!reader.ok || len < 0) {
                    return null;
                }
                rawValue = new String(buf, reader.pos, len, StandardCharsets.UTF_8);
                reader.pos += len;
            } else if (fieldNumber == 3L && wireType == WIRE_LENGTH_DELIMITED) {
                int len = reader.readLength();
                if (!reader.ok || len < 0) {
                    return null;
                }
                displayValue = new String(buf, reader.pos, len, StandardCharsets.UTF_8);
                reader.pos += len;
            } else if (!reader.skipField(wireType)) {
                return null;
            }
        }

        if (rawValue.isEmpty() && displayValue.isEmpty()) {
            return null;
        }
        if (displayValue.isEmpty()) {
            displayValue = rawValue;
        } else if (rawValue.isEmpty()) {
            rawValue = displayValue;
        }
        return new DecodedCode(format, rawValue, displayValue);
    }

    /**
     * Converts a {@link ImageFormat#YUV_420_888} camera {@link Image} to an NV21 byte array,
     * respecting per-plane {@code rowStride} and {@code pixelStride} for NV21, NV12, and I420.
     *
     * @return NV21 bytes, or {@code null} if the image or its planes are invalid.
     */
    public static byte[] yuv420888ToNv21(Image image) {
        if (image == null) {
            return null;
        }
        try {
            if (image.getFormat() != ImageFormat.YUV_420_888) {
                return null;
            }
            int width = image.getWidth();
            int height = image.getHeight();
            if (width <= 0 || height <= 0) {
                return null;
            }
            Image.Plane[] planes = image.getPlanes();
            if (planes == null || planes.length < 3
                    || planes[0] == null || planes[1] == null || planes[2] == null) {
                return null;
            }
            ByteBuffer ySrc = planes[0].getBuffer();
            ByteBuffer uSrc = planes[1].getBuffer();
            ByteBuffer vSrc = planes[2].getBuffer();
            if (ySrc == null || uSrc == null || vSrc == null) {
                return null;
            }

            int yRowStride = planes[0].getRowStride();
            int yPixelStride = planes[0].getPixelStride();
            int uRowStride = planes[1].getRowStride();
            int uPixelStride = planes[1].getPixelStride();
            int vRowStride = planes[2].getRowStride();
            int vPixelStride = planes[2].getPixelStride();
            if (yRowStride <= 0 || uRowStride <= 0 || vRowStride <= 0
                    || yPixelStride <= 0 || uPixelStride <= 0 || vPixelStride <= 0) {
                return null;
            }

            int uvWidth = (width + 1) / 2;
            int uvHeight = (height + 1) / 2;
            long ySizeLong = (long) width * (long) height;
            long uvSizeLong = 2L * (long) uvWidth * (long) uvHeight;
            long totalSizeLong = ySizeLong + uvSizeLong;
            if (totalSizeLong <= 0L || totalSizeLong > Integer.MAX_VALUE) {
                return null;
            }

            ByteBuffer yBuf = ySrc.duplicate();
            ByteBuffer uBuf = uSrc.duplicate();
            ByteBuffer vBuf = vSrc.duplicate();
            int yBase = yBuf.position();
            int uBase = uBuf.position();
            int vBase = vBuf.position();
            int yLen = yBuf.limit() - yBase;
            int uLen = uBuf.limit() - uBase;
            int vLen = vBuf.limit() - vBase;
            if (yLen <= 0 || uLen <= 0 || vLen <= 0) {
                return null;
            }
            byte[] yBytes = new byte[yLen];
            byte[] uBytes = new byte[uLen];
            byte[] vBytes = new byte[vLen];
            yBuf.get(yBytes);
            uBuf.get(uBytes);
            vBuf.get(vBytes);

            return packYuvPlanesToNv21(
                    yBytes, yRowStride, yPixelStride,
                    uBytes, uRowStride, uPixelStride,
                    vBytes, vRowStride, vPixelStride,
                    width, height
            );
        } catch (Throwable ignored) {
            return null;
        }
    }

    /**
     * Pure-Java packer converting Y, U, and V plane byte arrays into an NV21 byte array,
     * respecting per-plane {@code rowStride} and {@code pixelStride} for NV21, NV12, and I420.
     *
     * @return NV21 bytes, or {@code null} if inputs or strides are invalid or out of bounds.
     */
    public static byte[] packYuvPlanesToNv21(
            byte[] y, int yRowStride, int yPixelStride,
            byte[] u, int uRowStride, int uPixelStride,
            byte[] v, int vRowStride, int vPixelStride,
            int width, int height
    ) {
        if (y == null || u == null || v == null || width <= 0 || height <= 0) {
            return null;
        }
        if (yRowStride <= 0 || uRowStride <= 0 || vRowStride <= 0
                || yPixelStride <= 0 || uPixelStride <= 0 || vPixelStride <= 0) {
            return null;
        }
        int uvWidth = (width + 1) / 2;
        int uvHeight = (height + 1) / 2;
        long ySizeLong = (long) width * (long) height;
        long uvSizeLong = 2L * (long) uvWidth * (long) uvHeight;
        long totalSizeLong = ySizeLong + uvSizeLong;
        if (totalSizeLong <= 0L || totalSizeLong > Integer.MAX_VALUE) {
            return null;
        }

        long yRowNeedLong = ((long) width - 1L) * yPixelStride + 1L;
        long uRowNeedLong = ((long) uvWidth - 1L) * uPixelStride + 1L;
        long vRowNeedLong = ((long) uvWidth - 1L) * vPixelStride + 1L;
        if (yRowNeedLong > Integer.MAX_VALUE
                || uRowNeedLong > Integer.MAX_VALUE
                || vRowNeedLong > Integer.MAX_VALUE) {
            return null;
        }
        int yRowNeed = (int) yRowNeedLong;
        int uRowNeed = (int) uRowNeedLong;
        int vRowNeed = (int) vRowNeedLong;

        byte[] nv21 = new byte[(int) totalSizeLong];
        int dst = 0;

        // Copy Y plane.
        for (int row = 0; row < height; row++) {
            long rowPosLong = (long) row * yRowStride;
            if (rowPosLong < 0L || rowPosLong >= y.length || y.length - rowPosLong < yRowNeed) {
                return null;
            }
            int rowPos = (int) rowPosLong;
            if (yPixelStride == 1) {
                System.arraycopy(y, rowPos, nv21, dst, width);
                dst += width;
            } else {
                for (int col = 0; col < width; col++) {
                    nv21[dst++] = y[rowPos + col * yPixelStride];
                }
            }
        }

        // Copy interleaved VU plane (NV21 order: V then U).
        for (int row = 0; row < uvHeight; row++) {
            long uRowPosLong = (long) row * uRowStride;
            long vRowPosLong = (long) row * vRowStride;
            if (uRowPosLong < 0L || vRowPosLong < 0L
                    || uRowPosLong >= u.length || vRowPosLong >= v.length
                    || u.length - uRowPosLong < uRowNeed
                    || v.length - vRowPosLong < vRowNeed) {
                return null;
            }
            int uRowPos = (int) uRowPosLong;
            int vRowPos = (int) vRowPosLong;
            for (int col = 0; col < uvWidth; col++) {
                nv21[dst++] = v[vRowPos + col * vPixelStride];
                nv21[dst++] = u[uRowPos + col * uPixelStride];
            }
        }
        return nv21;
    }

    /**
     * Builds the pure-Java {@code BarhopperClientOptions} protobuf ({@code LF3/a;}) passed to
     * {@code BarhopperV3.createNativeWithClientOptions(byte[])}, matching ML Kit's bundled
     * {@code LQ4/a;.e()} layout byte-for-byte.
     *
     * <p>Field layout verified from {@code classes.dex}:
     * <ul>
     *   <li>Root ({@code LF3/a;}): field 1 = detection model ({@code LF3/i;}), field 2 = 1D model ({@code LF3/c;})</li>
     *   <li>{@code LF3/i;}: field 2 = SSD model bytes, field 6 = anchor config ({@code LF3/g;})</li>
     *   <li>{@code LF3/g;}: field 1 (repeated) = 6 anchor layers ({@code LF3/e;}, strides 16..512)</li>
     *   <li>{@code LF3/e;}: field 1 (repeated fixed32 float) = heights, field 2 (repeated fixed32 float) = widths,
     *       field 3 = stride, field 4 = stride</li>
     *   <li>{@code LF3/c;}: field 2 = 1D feature extractor bytes, field 4 = 1D auto regressor bytes</li>
     * </ul>
     */
    public static byte[] buildClientOptionsProto(
            byte[] detectionModel,
            byte[] onedAutoRegressorModel,
            byte[] onedFeatureExtractorModel
    ) {
        if (detectionModel == null || detectionModel.length == 0
                || onedAutoRegressorModel == null || onedAutoRegressorModel.length == 0
                || onedFeatureExtractorModel == null || onedFeatureExtractorModel.length == 0) {
            return null;
        }
        try {
            ByteArrayOutputStream anchorConfig = new ByteArrayOutputStream();
            int stride = 16;
            int pairIdx = 0;
            for (int count : ANCHOR_LAYER_COUNTS) {
                ByteArrayOutputStream layer = new ByteArrayOutputStream();
                writeProtoVarintField(layer, 3, stride);
                writeProtoVarintField(layer, 4, stride);
                for (int j = 0; j < count; j++) {
                    double[] spec = ANCHOR_SCALES_AND_ASPECTS[pairIdx++];
                    float scaled = (float) (spec[0] * SSD_INPUT_SIZE);
                    float sqrtAspect = (float) Math.sqrt(spec[1]);
                    writeProtoFloatField(layer, 1, scaled / sqrtAspect);
                    writeProtoFloatField(layer, 2, scaled * sqrtAspect);
                }
                writeProtoBytesField(anchorConfig, 1, layer.toByteArray());
                stride += stride;
            }

            ByteArrayOutputStream detConfig = new ByteArrayOutputStream(detectionModel.length + 512);
            writeProtoBytesField(detConfig, 2, detectionModel);
            writeProtoBytesField(detConfig, 6, anchorConfig.toByteArray());

            ByteArrayOutputStream onedConfig = new ByteArrayOutputStream(
                    onedFeatureExtractorModel.length + onedAutoRegressorModel.length + 32);
            // Verified in LQ4/a.e(): LF3/c.o (zzf, field 2) = feature extractor,
            // LF3/c.p (zzh, field 4) = auto regressor.
            writeProtoBytesField(onedConfig, 2, onedFeatureExtractorModel);
            writeProtoBytesField(onedConfig, 4, onedAutoRegressorModel);

            ByteArrayOutputStream root = new ByteArrayOutputStream(
                    detConfig.size() + onedConfig.size() + 32);
            writeProtoBytesField(root, 1, detConfig.toByteArray());
            writeProtoBytesField(root, 2, onedConfig.toByteArray());
            return root.toByteArray();
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static void writeProtoVarint(ByteArrayOutputStream out, long value) {
        long v = value;
        while (true) {
            if ((v & ~0x7FL) == 0L) {
                out.write((int) v);
                return;
            }
            out.write((int) ((v & 0x7FL) | 0x80L));
            v >>>= 7;
        }
    }

    private static void writeProtoTag(ByteArrayOutputStream out, int fieldNumber, int wireType) {
        writeProtoVarint(out, ((long) fieldNumber << 3) | (wireType & 0x7L));
    }

    private static void writeProtoVarintField(ByteArrayOutputStream out, int fieldNumber, long value) {
        writeProtoTag(out, fieldNumber, WIRE_VARINT);
        writeProtoVarint(out, value);
    }

    private static void writeProtoBytesField(ByteArrayOutputStream out, int fieldNumber, byte[] data) {
        writeProtoTag(out, fieldNumber, WIRE_LENGTH_DELIMITED);
        writeProtoVarint(out, data.length);
        out.write(data, 0, data.length);
    }

    private static void writeProtoFloatField(ByteArrayOutputStream out, int fieldNumber, float value) {
        writeProtoTag(out, fieldNumber, WIRE_FIXED32);
        int bits = Float.floatToRawIntBits(value);
        out.write(bits & 0xFF);
        out.write((bits >>> 8) & 0xFF);
        out.write((bits >>> 16) & 0xFF);
        out.write((bits >>> 24) & 0xFF);
    }

    private static byte[] readAssetBytes(AssetManager assets, String path) {
        try (InputStream in = assets.open(path);
             ByteArrayOutputStream out = new ByteArrayOutputStream(65536)) {
            byte[] buf = new byte[8192];
            int n;
            while ((n = in.read(buf)) >= 0) {
                if (n > 0) {
                    out.write(buf, 0, n);
                }
            }
            return out.toByteArray();
        } catch (Throwable ignored) {
            return null;
        }
    }

    /**
     * Initializes {@code BarhopperV3} with the host APK's bundled ML Kit barcode TFLite models via
     * {@code createNativeWithClientOptions(byte[])}. Falls back cleanly to {@link #init()} when
     * {@code context} is {@code null} or model assets cannot be loaded. Safe to call repeatedly.
     */
    public synchronized boolean init(Context context) {
        if (initialized && initializedWithModels && barhopper != null) {
            return true;
        }
        ReflectionHandles handles = getHandles();
        if (handles == null) {
            return false;
        }
        if (context != null
                && handles.createWithClientOptionsMethod != null
                && handles.nativePointerField != null) {
            if (initialized && !initializedWithModels) {
                close();
            }
            Object instance = null;
            try {
                Context appCtx = context.getApplicationContext();
                AssetManager assets = (appCtx != null ? appCtx : context).getAssets();
                byte[] ssdModel = readAssetBytes(assets, ASSET_DETECTION_MODEL);
                byte[] autoRegressor = readAssetBytes(assets, ASSET_ONED_AUTO_REGRESSOR);
                byte[] featureExtractor = readAssetBytes(assets, ASSET_ONED_FEATURE_EXTRACTOR);
                byte[] clientOptions = buildClientOptionsProto(ssdModel, autoRegressor, featureExtractor);
                if (clientOptions != null) {
                    instance = handles.barhopperCtor.newInstance();
                    Object ptrObj = handles.createWithClientOptionsMethod.invoke(
                            instance, (Object) clientOptions);
                    long ptr = ptrObj instanceof Long ? (Long) ptrObj : 0L;
                    if (ptr != 0L) {
                        handles.nativePointerField.setLong(instance, ptr);
                        Object opts = buildRecognitionOptions(handles);
                        barhopper = instance;
                        recognitionOptions = opts;
                        initialized = true;
                        initializedWithModels = true;
                        return true;
                    }
                    closeInstanceQuietly(handles, instance);
                }
            } catch (Throwable ignored) {
                closeInstanceQuietly(handles, instance);
                barhopper = null;
                recognitionOptions = null;
                initialized = false;
                initializedWithModels = false;
            }
        }
        return init();
    }

    /**
     * Initializes the underlying {@code BarhopperV3} native instance without model assets.
     * Prefer {@link #init(Context)} so bundled ML Kit barcode models are loaded.
     *
     * @return {@code true} if ready to decode, {@code false} if unavailable on this host/ABI.
     */
    public synchronized boolean init() {
        if (initialized && barhopper != null) {
            return true;
        }
        ReflectionHandles handles = getHandles();
        if (handles == null) {
            return false;
        }
        Object instance = null;
        try {
            instance = handles.barhopperCtor.newInstance();
            if (handles.createMethod != null) {
                handles.createMethod.invoke(instance);
            }
            if (handles.nativePointerField != null) {
                long ptr = handles.nativePointerField.getLong(instance);
                if (ptr == 0L) {
                    closeInstanceQuietly(handles, instance);
                    return false;
                }
            }
            Object opts = buildRecognitionOptions(handles);
            barhopper = instance;
            recognitionOptions = opts;
            initialized = true;
            initializedWithModels = false;
            return true;
        } catch (Throwable ignored) {
            closeInstanceQuietly(handles, instance);
            barhopper = null;
            recognitionOptions = null;
            initialized = false;
            initializedWithModels = false;
            return false;
        }
    }

    private static Object buildRecognitionOptions(ReflectionHandles handles) throws Throwable {
        if (handles.optionsCtor == null) {
            return null;
        }
        Object opts = handles.optionsCtor.newInstance();
        if (handles.setBarcodeFormatsMethod != null) {
            handles.setBarcodeFormatsMethod.invoke(opts, BARCODE_FORMATS_ALL);
        }
        return opts;
    }

    /**
     * Decodes barcodes/QR codes from an NV21 camera frame buffer.
     * Never throws; returns an empty list on any error.
     */
    public synchronized List<DecodedCode> decodeNv21(byte[] nv21, int width, int height) {
        if (nv21 == null || width <= 0 || height <= 0) {
            return new ArrayList<>();
        }
        long minBytes = (long) width * (long) height
                + 2L * ((width + 1L) / 2L) * ((height + 1L) / 2L);
        if (nv21.length < minBytes) {
            return new ArrayList<>();
        }
        if (!initialized && !init()) {
            return new ArrayList<>();
        }
        ReflectionHandles handles = getHandles();
        if (handles == null || barhopper == null) {
            return new ArrayList<>();
        }
        try {
            Object rawResult = null;
            if (handles.recognizeNativeMethod != null && handles.nativePointerField != null) {
                long ptr = handles.nativePointerField.getLong(barhopper);
                if (ptr == 0L) {
                    return new ArrayList<>();
                }
                rawResult = handles.recognizeNativeMethod.invoke(
                        barhopper, ptr, width, height, nv21, recognitionOptions);
            } else if (handles.recognizeNv21FallbackMethod != null) {
                rawResult = handles.recognizeNv21FallbackMethod.invoke(
                        barhopper, width, height, nv21, recognitionOptions);
            }
            return parseBarhopperResponse(extractProtoBytes(rawResult));
        } catch (Throwable ignored) {
            return new ArrayList<>();
        }
    }

    /**
     * Decodes barcodes/QR codes from a {@link Bitmap} (e.g. gallery image).
     * Never throws and never recycles the caller's bitmap.
     */
    public synchronized List<DecodedCode> decodeBitmap(Bitmap bmp) {
        if (bmp == null || bmp.isRecycled() || bmp.getWidth() <= 0 || bmp.getHeight() <= 0) {
            return new ArrayList<>();
        }
        if (!initialized && !init()) {
            return new ArrayList<>();
        }
        ReflectionHandles handles = getHandles();
        if (handles == null || barhopper == null) {
            return new ArrayList<>();
        }
        Bitmap workBmp = bmp;
        boolean createdCopy = false;
        try {
            Bitmap.Config config = bmp.getConfig();
            boolean isHardware = Build.VERSION.SDK_INT >= 26 && config == Bitmap.Config.HARDWARE;
            if (isHardware || config != Bitmap.Config.ARGB_8888) {
                Bitmap copy = bmp.copy(Bitmap.Config.ARGB_8888, false);
                if (copy == null) {
                    return new ArrayList<>();
                }
                workBmp = copy;
                createdCopy = true;
            }
            Object rawResult = null;
            if (handles.recognizeBitmapNativeMethod != null && handles.nativePointerField != null) {
                long ptr = handles.nativePointerField.getLong(barhopper);
                if (ptr == 0L) {
                    return new ArrayList<>();
                }
                rawResult = handles.recognizeBitmapNativeMethod.invoke(
                        barhopper, ptr, workBmp, recognitionOptions);
            } else if (handles.recognizeBitmapFallbackMethod != null) {
                rawResult = handles.recognizeBitmapFallbackMethod.invoke(
                        barhopper, workBmp, recognitionOptions);
            }
            return parseBarhopperResponse(extractProtoBytes(rawResult));
        } catch (Throwable ignored) {
            return new ArrayList<>();
        } finally {
            if (createdCopy && workBmp != null && !workBmp.isRecycled()) {
                try {
                    workBmp.recycle();
                } catch (Throwable ignored) {
                    // Best-effort cleanup.
                }
            }
        }
    }

    /** Idempotently releases the native {@code BarhopperV3} instance. */
    public synchronized void close() {
        Object instance = barhopper;
        barhopper = null;
        recognitionOptions = null;
        initialized = false;
        initializedWithModels = false;
        if (instance == null) {
            return;
        }
        ReflectionHandles handles = getHandles();
        closeInstanceQuietly(handles, instance);
    }

    private static byte[] extractProtoBytes(Object rawResult) {
        if (rawResult == null) {
            return null;
        }
        if (rawResult instanceof byte[]) {
            return (byte[]) rawResult;
        }
        try {
            Method toByteArray = rawResult.getClass().getMethod("toByteArray");
            Object bytes = toByteArray.invoke(rawResult);
            if (bytes instanceof byte[]) {
                return (byte[]) bytes;
            }
        } catch (Throwable ignored) {
            // Unsupported result type.
        }
        return null;
    }

    private static void closeInstanceQuietly(ReflectionHandles handles, Object instance) {
        if (handles == null || instance == null || handles.closeMethod == null) {
            return;
        }
        try {
            handles.closeMethod.invoke(instance);
        } catch (Throwable ignored) {
            // Ignore close errors during teardown.
        }
    }

    private static ReflectionHandles getHandles() {
        synchronized (REFLECTION_LOCK) {
            if (sReflectionResolved) {
                return sHandles;
            }
            sReflectionResolved = true;
            try {
                ClassLoader loader = M3eBarhopperDecoder.class.getClassLoader();
                Class<?> barhopperClass = loadClass(BARHOPPER_CLASS, loader);
                Class<?> optionsClass = loadClass(RECOGNITION_OPTIONS_CLASS, loader);
                if (barhopperClass == null) {
                    return null;
                }
                Constructor<?> barhopperCtor = barhopperClass.getDeclaredConstructor();
                barhopperCtor.setAccessible(true);

                Method createMethod = findMethod(barhopperClass, "create");
                Method createWithClientOptionsMethod = findMethod(
                        barhopperClass, "createNativeWithClientOptions", byte[].class);
                Field nativePointerField = findField(barhopperClass, "nativePointer");
                Method closeMethod = findMethod(barhopperClass, "close");

                Method recognizeNative = null;
                Method recognizeBitmapNative = null;
                Method recognizeNv21Fallback = null;
                Method recognizeBitmapFallback = null;
                Constructor<?> optionsCtor = null;
                Method setBarcodeFormats = null;

                if (optionsClass != null) {
                    optionsCtor = optionsClass.getDeclaredConstructor();
                    optionsCtor.setAccessible(true);
                    setBarcodeFormats = findMethod(optionsClass, "setBarcodeFormats", int.class);

                    recognizeNative = findMethod(
                            barhopperClass,
                            "recognizeNative",
                            long.class, int.class, int.class, byte[].class, optionsClass
                    );
                    recognizeBitmapNative = findMethod(
                            barhopperClass,
                            "recognizeBitmapNative",
                            long.class, Bitmap.class, optionsClass
                    );
                    recognizeNv21Fallback = findMethod(
                            barhopperClass,
                            "recognize",
                            int.class, int.class, byte[].class, optionsClass
                    );
                    recognizeBitmapFallback = findMethod(
                            barhopperClass,
                            "recognize",
                            Bitmap.class, optionsClass
                    );
                }

                if (recognizeNative == null && recognizeBitmapNative == null
                        && recognizeNv21Fallback == null && recognizeBitmapFallback == null) {
                    return null;
                }

                sHandles = new ReflectionHandles(
                        barhopperCtor,
                        createMethod,
                        createWithClientOptionsMethod,
                        nativePointerField,
                        recognizeNative,
                        recognizeBitmapNative,
                        recognizeNv21Fallback,
                        recognizeBitmapFallback,
                        closeMethod,
                        optionsCtor,
                        setBarcodeFormats
                );
                return sHandles;
            } catch (Throwable ignored) {
                sHandles = null;
                return null;
            }
        }
    }

    private static Class<?> loadClass(String name, ClassLoader preferred) {
        try {
            return Class.forName(name, false, preferred);
        } catch (Throwable ignored) {
            try {
                return Class.forName(name);
            } catch (Throwable ignoredAgain) {
                return null;
            }
        }
    }

    private static Method findMethod(Class<?> type, String name, Class<?>... params) {
        Class<?> current = type;
        while (current != null) {
            try {
                Method m = current.getDeclaredMethod(name, params);
                m.setAccessible(true);
                return m;
            } catch (NoSuchMethodException ignored) {
                current = current.getSuperclass();
            } catch (Throwable ignored) {
                return null;
            }
        }
        try {
            Method m = type.getMethod(name, params);
            m.setAccessible(true);
            return m;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static Field findField(Class<?> type, String name) {
        Class<?> current = type;
        while (current != null) {
            try {
                Field f = current.getDeclaredField(name);
                f.setAccessible(true);
                return f;
            } catch (NoSuchFieldException ignored) {
                current = current.getSuperclass();
            } catch (Throwable ignored) {
                return null;
            }
        }
        return null;
    }
}
