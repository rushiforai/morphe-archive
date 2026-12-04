// extensions/extension/src/main/java/io/github/ryuuseiakira/locket/extension/LocketPatchesRuntime.java
// Java / Android API 26+ / RNFirebaseConfigModule synchronous constants bridge (registry-driven)

package io.github.ryuuseiakira.locket.extension;

import java.util.Map;

/**
 * Publishes runtime patch-active flags from {@link LocketPatchFeature} into
 * {@code ReactNativeFirebaseConfigModule.getConstants()} so Hermes guards can cache and read them
 * synchronously without JNI overhead on subsequent renders.
 */
@SuppressWarnings({"unused", "unchecked", "rawtypes"})
public final class LocketPatchesRuntime {

    private static volatile String lastLoggedSnapshot;

    private LocketPatchesRuntime() {
    }

    public static void addConfigConstants(Map values) {
        if (values == null) {
            LocketPatchesLogger.warn("Runtime", "addConfigConstants called with null map");
            return;
        }
        boolean paused = LocketPatchesSettings.isPaused();
        StringBuilder snapshot = new StringBuilder(160);
        snapshot.append("paused=").append(paused);

        for (LocketPatchFeature feature : LocketPatchFeature.values()) {
            if (feature.runtimeConfigKey == null) {
                continue;
            }
            boolean active = !paused && LocketPatchesSettings.isEnabled(feature);
            values.put(feature.runtimeConfigKey, active);
            snapshot.append(", ").append(feature.id).append('=').append(active);
        }

        String summary = snapshot.toString();
        if (!summary.equals(lastLoggedSnapshot)) {
            lastLoggedSnapshot = summary;
            LocketPatchesLogger.info("Runtime", "Published RNFBConfigModule constants (" + summary + ")");
        }
    }
}
