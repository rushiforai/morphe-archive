package app.dutchpharaoh.extension.gearslip;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.List;

/**
 * Sharp video for cars whose touchscreen reports a smaller size than their best video format.
 *
 * Gearslip 0.4.0-alpha keeps touch coordinates and video pixels 1:1, so on a car whose
 * touchscreen reports 800x480 it picks the 800x480 video format, even when the car also
 * offers 1920x1080. The car then upscales that small picture, which looks pixelated.
 *
 * With this patch Gearslip picks the largest offered format (up to 1920x1080). The Kona sends
 * touches in the coordinates of the chosen format, so they need no scaling.
 *
 * Called from bytecode added by the "High resolution video" patch.
 */
@SuppressWarnings("unused")
public final class HighResolutionPatch {
    /** Largest frame Gearslip's encoder handles: 1920x1080. */
    private static final int MAX_PIXELS = 1920 * 1080;

    private static volatile int touchWidth;
    private static volatile int touchHeight;

    private HighResolutionPatch() {
    }

    /**
     * Stores the touchscreen size the car reports.
     *
     * @param inputService Gearslip's ServiceDiscovery.InputService.
     */
    public static void setInputService(Object inputService) {
        try {
            touchWidth = ((Number) field(inputService, "touchWidth")).intValue();
            touchHeight = ((Number) field(inputService, "touchHeight")).intValue();
        } catch (Throwable t) {
            touchWidth = 0;
            touchHeight = 0;
        }
    }

    /**
     * @param current        The video format index Gearslip chose.
     * @param configs        Gearslip's video formats, as offered by the car.
     * @param vehicleProfile The matching vehicles.json profile, or null.
     * @return The index of the largest format up to 1920x1080, or {@code current}.
     */
    public static Integer chooseConfig(Integer current, List<?> configs, Object vehicleProfile) {
        try {
            if (touchWidth <= 0 || touchHeight <= 0 || configs == null) return current;

            // A resolution set in vehicles.json wins.
            if (vehicleProfile != null && field(vehicleProfile, "resolution") != null) return current;

            int best = -1;
            int bestPixels = 0;
            for (int i = 0; i < configs.size(); i++) {
                Object config = configs.get(i);
                if (config == null || call(config, "pixelSize") == null) continue;

                int pixels = ((Number) call(config, "pixelCount")).intValue();
                if (pixels <= 0 || pixels > MAX_PIXELS) continue;

                if (pixels > bestPixels) {
                    bestPixels = pixels;
                    best = i;
                }
            }

            return best >= 0 ? Integer.valueOf(best) : current;
        } catch (Throwable t) {
            return current;
        }
    }

    private static Object field(Object instance, String name) throws ReflectiveOperationException {
        Class<?> type = instance.getClass();
        while (type != null) {
            try {
                Field field = type.getDeclaredField(name);
                field.setAccessible(true);
                return field.get(instance);
            } catch (NoSuchFieldException e) {
                type = type.getSuperclass();
            }
        }
        throw new NoSuchFieldException(name);
    }

    private static Object call(Object instance, String name) throws ReflectiveOperationException {
        Method method = instance.getClass().getMethod(name);
        return method.invoke(instance);
    }
}
