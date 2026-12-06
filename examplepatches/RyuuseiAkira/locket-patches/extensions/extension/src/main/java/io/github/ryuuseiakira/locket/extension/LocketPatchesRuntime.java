// extensions/extension/src/main/java/io/github/ryuuseiakira/locket/extension/LocketPatchesRuntime.java
// Java / Android API 26+ / RNFirebaseConfigModule synchronous constants bridge (registry-driven)

package io.github.ryuuseiakira.locket.extension;

import java.util.List;
import java.util.Map;

/**
 * Publishes runtime patch-active flags from {@link LocketPatchFeature} and customizable option
 * values from {@link LocketPatchOption} into {@code ReactNativeFirebaseConfigModule.getConstants()}
 * so Hermes guards can cache and read them synchronously without JNI overhead on subsequent renders.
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
        boolean detailed = LocketPatchesLogger.isDetailed();
        int initialStockKeys = values.size();
        StringBuilder snapshot = new StringBuilder(256);
        snapshot.append("paused=").append(paused);
        StringBuilder detailBuf = detailed ? new StringBuilder(384) : null;

        for (LocketPatchFeature feature : LocketPatchFeature.values()) {
            boolean active = feature.isToggleable()
                    ? (!paused && LocketPatchesSettings.isEnabled(feature))
                    : true;

            if (feature.runtimeConfigKey != null) {
                values.put(feature.runtimeConfigKey, active);
                snapshot.append(", ").append(feature.id).append('=').append(active);
            }

            if (!active) {
                continue;
            }
            if (feature == LocketPatchFeature.ANTI_UNSEND) {
                String vaultJson = LocketUnsentStore.buildStartupSnapshotJson();
                values.put("deletedMoment", vaultJson);
                if (detailBuf != null) {
                    if (detailBuf.length() > 0) {
                        detailBuf.append(", ");
                    }
                    detailBuf.append("deletedMoment=<len=").append(vaultJson.length()).append('>');
                }
            }
            List<LocketPatchOption> options = LocketPatchOption.forFeature(feature);
            for (LocketPatchOption option : options) {
                if (option.valueKey == null) {
                    continue;
                }
                Object wire = resolveWireValue(option);
                if (wire != null) {
                    values.put(option.valueKey, wire);
                    snapshot.append(", ").append(option.id).append('=').append(wire);
                    if (detailBuf != null) {
                        if (detailBuf.length() > 0) {
                            detailBuf.append(", ");
                        }
                        detailBuf.append(option.valueKey)
                                .append('=')
                                .append(wire)
                                .append('(')
                                .append(wire.getClass().getSimpleName())
                                .append(')');
                    }
                }
            }
        }

        String summary = snapshot.toString();
        if (!summary.equals(lastLoggedSnapshot)) {
            lastLoggedSnapshot = summary;
            LocketPatchesLogger.info("Runtime", "Published RNFBConfigModule constants (" + summary + ")");
        }
        if (detailBuf != null) {
            LocketPatchesLogger.debug("Runtime", "RNFBConfigModule map: stockKeys=" + initialStockKeys
                    + ", totalKeys=" + values.size()
                    + ", wireOptions=[" + detailBuf + "]");
        }
    }

    private static Object resolveWireValue(LocketPatchOption option) {
        switch (option.type) {
            case INT_CHOICE: {
                int val = LocketPatchesSettings.getOptionInt(option);
                // Publish ANTI_UNSEND_RETENTION_HOURS as Double milliseconds to avoid 32-bit Int
                // overflow past 24.85 days (Integer.MAX_VALUE ms).
                if (option == LocketPatchOption.ANTI_UNSEND_RETENTION_HOURS) {
                    return Double.valueOf((double) LocketUnsentStore.hoursToRetentionMs(val));
                }
                return Integer.valueOf(val);
            }
            case PRESET_CHOICE: {
                if (option == LocketPatchOption.ANTI_UNSEND_MODE) {
                    return Integer.valueOf(
                            LocketUnsentStore.parseModeCode(LocketPatchesSettings.getOptionString(option))
                    );
                }
                return LocketPatchesSettings.getOptionString(option);
            }
            case INT_PERCENT_TO_DOUBLE:
                return Double.valueOf(LocketPatchesSettings.getOptionInt(option) / 100.0d);
            case INT_SECONDS_TO_MS:
                return Integer.valueOf(LocketPatchesSettings.getOptionInt(option) * 1000);
            case INT_MIB_TO_BYTES:
                return Integer.valueOf((int) ((long) LocketPatchesSettings.getOptionInt(option) * 1024L * 1024L));
            case BOOL: {
                boolean enabled = LocketPatchesSettings.getOptionBoolean(option);
                // ANTI_UNSEND_SHOW_BADGE publishes the wire badge prefix string directly so Hermes
                // can prepend "[unsent] " without adding any new strings to the HBC string table.
                if (option == LocketPatchOption.ANTI_UNSEND_SHOW_BADGE) {
                    return enabled ? "[unsent] " : "";
                }
                // QUICK_REACTIONS_PIN_ORDER maps onto `suggestions_enabled = !pinOrder`,
                // and TIMESTAMPS_24_HOUR maps onto `hour12 = !use24Hour`.
                if (option == LocketPatchOption.QUICK_REACTIONS_PIN_ORDER
                        || option == LocketPatchOption.TIMESTAMPS_24_HOUR) {
                    return Boolean.valueOf(!enabled);
                }
                return Boolean.valueOf(enabled);
            }
            case EMOJI_TEXT: {
                String raw = LocketPatchesSettings.getOptionString(option);
                try {
                    return LocketEmojiParser.toWireString(raw);
                } catch (IllegalArgumentException ignored) {
                    return LocketEmojiParser.toWireString(option.defaultValue);
                }
            }
            case ZOOM_STOPS_TEXT: {
                String raw = LocketPatchesSettings.getOptionString(option);
                try {
                    return LocketZoomStopsParser.toWireJsonArray(raw);
                } catch (IllegalArgumentException ignored) {
                    return LocketZoomStopsParser.toWireJsonArray(option.defaultValue);
                }
            }
            default:
                return null;
        }
    }
}
