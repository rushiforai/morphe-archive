// Ported from euthopiar-patches (GPL-3.0): app.euthopiar.extension.pixelcamera.ImageReaderUsage.java
package app.morphe.extension.pixelcamera;

import android.graphics.ImageFormat;
import android.hardware.HardwareBuffer;
import android.media.ImageReader;

import java.util.Collections;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * La Pixel Camera chiede i buffer RAW del sensore anche come texture GPU. Il gralloc Qualcomm rifiuta
 * questa combinazione per i formati RAW ("Failed to allocate ... format 37"), quindi nessun fotogramma
 * RAW arriva a HDR+ e la foto non viene salvata. Qui il flag GPU viene tolto solo per i formati RAW.
 */
@SuppressWarnings("unused")
public final class ImageReaderUsage {
    private ImageReaderUsage() {}

    private static final Map<ImageReader.Builder, Integer> FORMATS =
            Collections.synchronizedMap(new WeakHashMap<>());

    private static boolean isRaw(int format) {
        return format == ImageFormat.RAW_SENSOR
                || format == ImageFormat.RAW_PRIVATE
                || format == ImageFormat.RAW10
                || format == ImageFormat.RAW12;
    }

    public static ImageReader.Builder setImageFormat(ImageReader.Builder builder, int format) {
        FORMATS.put(builder, format);
        return builder.setImageFormat(format);
    }

    public static ImageReader.Builder setUsage(ImageReader.Builder builder, long usage) {
        Integer format = FORMATS.get(builder);
        if (format != null && isRaw(format)) {
            usage &= ~(HardwareBuffer.USAGE_GPU_SAMPLED_IMAGE | HardwareBuffer.USAGE_GPU_COLOR_OUTPUT);
        }
        return builder.setUsage(usage);
    }
}
