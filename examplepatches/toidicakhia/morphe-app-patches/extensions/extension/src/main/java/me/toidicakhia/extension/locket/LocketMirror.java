package me.toidicakhia.extension.locket;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * Mirror handling for the front camera in Locket 2.2.0.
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
                || LocketSettings.isMirrorFrontActive()) {
            return;
        }
        try {
            Class<?> optionsClass = Class.forName("ee7");
            Field optionField = optionsClass.getDeclaredField("H");
            optionField.setAccessible(true);
            Object mirrorOption = optionField.get(null);
            Method setOption = configBuilder.getClass().getMethod(
                    "n", Class.forName("co0"), Object.class);
            setOption.invoke(configBuilder, mirrorOption, Integer.valueOf(0));
        } catch (Throwable ignored) {
            // Keep the stock mirrored behaviour.
        }
    }
}
