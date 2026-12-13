package me.toidicakhia.extension.locket;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * Mirror handling for the front camera in Locket 2.2.3.
 *
 * <p>Stock CameraX mirrors front-camera captures (the `mirrorMode` image
 * output option defaults to ON). While the Mirror front camera Extra switch
 * is off, {@link #applyToConfig(Object)} sets that option to OFF on the
 * still-capture config builder so captures keep the unmirrored camera
 * orientation. The builder and option are R8-flattened, so both are handled
 * reflectively and failures keep the stock behaviour.
 */
@SuppressWarnings("unused")
public final class LocketMirror {

    private LocketMirror() {
    }

    /** Sets mirrorMode=OFF on a capture-config builder while the switch is off. */
    public static void applyToConfig(Object configBuilder) {
        if (configBuilder == null
                || !LocketSettings.isMirrorFrontPatchApplied()
                || LocketSettings.isPaused()
                || LocketSettings.isMirrorFrontActive()) {
            return;
        }
        try {
            Class<?> optionsClass = Class.forName("of7");
            Field optionField = optionsClass.getDeclaredField("H");
            optionField.setAccessible(true);
            Object mirrorOption = optionField.get(null);
            Method setOption = findSetOption(configBuilder.getClass());
            setOption.invoke(configBuilder, mirrorOption, Integer.valueOf(0));
        } catch (Throwable ignored) {
            // Keep the stock mirrored behaviour.
        }
    }

    private static Method findSetOption(Class<?> builderClass) throws Exception {
        try {
            return builderClass.getMethod("n", Class.forName("co0"), Object.class);
        } catch (NoSuchMethodException ignored) {
            for (Class<?> type = builderClass; type != null; type = type.getSuperclass()) {
                try {
                    Method method = type.getDeclaredMethod(
                            "n", Class.forName("co0"), Object.class);
                    method.setAccessible(true);
                    return method;
                } catch (NoSuchMethodException ignored2) {
                    // Keep walking up the hierarchy.
                }
            }
            throw new NoSuchMethodException("mirror-mode setter n(co0, Object)");
        }
    }
}
