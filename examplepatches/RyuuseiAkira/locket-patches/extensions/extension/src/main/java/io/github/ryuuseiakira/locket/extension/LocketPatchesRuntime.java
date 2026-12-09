// extensions/extension/src/main/java/io/github/ryuuseiakira/locket/extension/LocketPatchesRuntime.java
// Java / Android API 26+ / RNFirebaseConfigModule synchronous constants bridge (registry-driven)

package io.github.ryuuseiakira.locket.extension;

import java.util.Calendar;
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

    /**
     * Pushes a live boolean config flag update over {@link LocketJsChannel} ({@code type="config"})
     * so Hermes guards reading {@code globalThis["RNFBConfigModule"][key]} stay synced live on
     * toggle changes and Master Pause without restarting Locket.
     */
    public static void pushLiveConfigFlag(String key, boolean active) {
        if (key == null || key.isEmpty()) {
            return;
        }
        LocketJsChannel.emit("config", key, active ? 1.0d : 0.0d);
    }

    public static void addConfigConstants(Map values) {
        if (values == null) {
            LocketPatchesLogger.warn("Runtime", "addConfigConstants called with null map");
            return;
        }
        boolean paused = LocketPatchesSettings.isPaused();
        boolean detailed = LocketPatchesLogger.isDetailed();
        int initialStockKeys = values.size();
        int appliedCount = 0;
        int activeCount = 0;
        int injectedKeys = 0;
        StringBuilder snapshot = detailed ? new StringBuilder(256) : null;
        if (snapshot != null) {
            snapshot.append("paused=").append(paused);
        }
        StringBuilder detailBuf = detailed ? new StringBuilder(384) : null;

        for (LocketPatchFeature feature : LocketPatchFeature.values()) {
            boolean applied = LocketPatchesSettings.isApplied(feature);
            if (!applied) {
                if (feature.runtimeConfigKey != null) {
                    values.put(feature.runtimeConfigKey, Boolean.FALSE);
                    injectedKeys++;
                }
                continue;
            }
            appliedCount++;
            boolean active = LocketPatchesSettings.isActive(feature);
            if (active) {
                activeCount++;
            }

            if (feature.runtimeConfigKey != null) {
                values.put(feature.runtimeConfigKey, Boolean.valueOf(active));
                injectedKeys++;
                if (snapshot != null) {
                    snapshot.append(", ").append(feature.id).append('=').append(active);
                }
            }

            if (feature == LocketPatchFeature.UNLOCK_OVERLAYS) {
                values.put("overlayItemsConfig", Boolean.valueOf(active));
                injectedKeys++;
                if (detailBuf != null) {
                    if (detailBuf.length() > 0) {
                        detailBuf.append(", ");
                    }
                    detailBuf.append("overlayItemsConfig=").append(active);
                }
            } else if (feature == LocketPatchFeature.WEATHER_LOCATION_SPOOFER) {
                boolean showSpooferShortcut = !paused;
                values.put("weatherCaptionData", Boolean.valueOf(showSpooferShortcut));
                injectedKeys++;
                if (detailBuf != null) {
                    if (detailBuf.length() > 0) {
                        detailBuf.append(", ");
                    }
                    detailBuf.append("weatherCaptionData=").append(showSpooferShortcut);
                }
            }

            if (!active) {
                continue;
            }
            if (feature == LocketPatchFeature.ANTI_UNSEND) {
                String vaultJson = LocketUnsentStore.buildStartupSnapshotJson();
                values.put("deletedMoment", vaultJson);
                injectedKeys++;
                if (detailBuf != null) {
                    if (detailBuf.length() > 0) {
                        detailBuf.append(", ");
                    }
                    detailBuf.append("deletedMoment=<len=").append(vaultJson.length()).append('>');
                }
                if (LocketPatchesSettings.getOptionBoolean(LocketPatchOption.ANTI_UNSEND_KEEP_LOCKETS)) {
                    String deletedMomentsJson = LocketDeletedMomentsStore.exportJsonObjectString();
                    values.put("deletedMomentUids", deletedMomentsJson);
                    injectedKeys++;
                    if (detailBuf != null) {
                        if (detailBuf.length() > 0) {
                            detailBuf.append(", ");
                        }
                        detailBuf.append("deletedMomentUids=<len=").append(deletedMomentsJson.length()).append('>');
                    }
                }
            }
            if (feature == LocketPatchFeature.DEFAULT_START_TAB) {
                boolean coldLauncher = LocketPatchesSettings.isPlainColdLauncherStart();
                values.put("coldStart", Boolean.valueOf(coldLauncher));
                injectedKeys++;
                if (detailBuf != null) {
                    if (detailBuf.length() > 0) {
                        detailBuf.append(", ");
                    }
                    detailBuf.append("coldStart=").append(coldLauncher);
                }
            }
            if (feature == LocketPatchFeature.LOCAL_FRIEND_MUTE) {
                String rawMutedJson = LocketFriendMuteStore.buildFeedMutedUidsStartupJson();
                String mutedJson = rawMutedJson != null ? rawMutedJson : "[]";
                values.put("friendsMinusHidden", mutedJson);
                injectedKeys++;
                if (detailBuf != null) {
                    if (detailBuf.length() > 0) {
                        detailBuf.append(", ");
                    }
                    detailBuf.append("friendsMinusHidden=<len=").append(mutedJson.length()).append('>');
                }
            }
            if (feature == LocketPatchFeature.VIDEO_PLAYBACK_CONTROL) {
                boolean metered = LocketNetworkMonitor.isActiveNetworkMetered();
                values.put("cellular", Boolean.valueOf(metered));
                injectedKeys++;
                if (detailBuf != null) {
                    if (detailBuf.length() > 0) {
                        detailBuf.append(", ");
                    }
                    detailBuf.append("cellular=").append(metered);
                }
            }
            if (feature == LocketPatchFeature.MONTHLY_REWIND_247) {
                String rewindScheduleJson = buildMonthlyRewindScheduleJsonNow();
                values.put("RewindScheduleJsonCodec", rewindScheduleJson);
                injectedKeys++;
                if (detailBuf != null) {
                    if (detailBuf.length() > 0) {
                        detailBuf.append(", ");
                    }
                    detailBuf.append("RewindScheduleJsonCodec=<len=").append(rewindScheduleJson.length()).append('>');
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
                    injectedKeys++;
                    if (snapshot != null) {
                        snapshot.append(", ").append(option.id).append('=').append(wire);
                    }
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

        String summary = snapshot != null
                ? snapshot.toString()
                : ("paused=" + paused + ", applied=" + appliedCount
                        + ", active=" + activeCount + ", keys=" + injectedKeys);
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
                if (option == LocketPatchOption.SELFIE_FLASH_TONE) {
                    return LocketScreenFlash.resolveToneHex(LocketPatchesSettings.getOptionString(option));
                }
                if (option == LocketPatchOption.ZODIAC_OVERRIDE_SIGN) {
                    int mmdd = LocketCaptionPresets.resolveZodiacOverrideMmdd(
                            LocketPatchesSettings.getOptionString(option)
                    );
                    return Integer.valueOf(mmdd);
                }
                // DEFAULT_START_TAB_TARGET and VIDEO_AUTOPLAY_MODE publish raw preset strings
                // ("camera"/"history"/"chat", "always"/"wifi_only"/"off") directly.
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

    /**
     * Builds a 24/7 Monthly Rewind schedule JSON accepted by Locket's {@code RewindScheduleJsonCodec}.
     *
     * <p>Adapted from {@code k4z3x0r/kazexor-patches} (GPL-3.0). Setting
     * {@code opens_hours_before_month_turn = 0} and
     * {@code closes_hours_after_month_turn = min(744, max(48, dayOfMonth * 24 + 24))} keeps the
     * active window open across every day of the current calendar month cleanly without
     * month-boundary overlap.
     */
    public static String buildMonthlyRewindScheduleJson(int dayOfMonth) {
        int clampedDay = Math.max(1, Math.min(31, dayOfMonth));
        int closesHours = Math.min(744, Math.max(48, clampedDay * 24 + 24));
        return "{\"opens_hours_before_month_turn\":0"
                + ",\"closes_hours_after_month_turn\":" + closesHours
                + ",\"time_zone\":\"current\""
                + ",\"event_id_template\":\"rewind_monthly_#month#_#year#\""
                + ",\"prefetch_moments\":false"
                + ",\"playback_config\":{}}";
    }

    public static String buildMonthlyRewindScheduleJsonNow() {
        return buildMonthlyRewindScheduleJson(Calendar.getInstance().get(Calendar.DAY_OF_MONTH));
    }
}
