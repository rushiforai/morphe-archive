// extensions/locket/src/main/java/app/zaxor/extension/locket/LocketPatchesRuntime.java
// Java / Android API 26+ / RNFirebaseConfigModule synchronous constants bridge (registry-driven)

package app.zaxor.extension.locket;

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
        String oneShotTab = LocketPatchesSettings.consumeOneShotShortcutTab();
        boolean hasOneShotTab = "camera".equals(oneShotTab)
                || "history".equals(oneShotTab)
                || "chat".equals(oneShotTab);
        int initialStockKeys = values.size();
        StringBuilder snapshot = new StringBuilder(256);
        snapshot.append("paused=").append(paused);
        StringBuilder detailBuf = detailed ? new StringBuilder(384) : null;

        for (LocketPatchFeature feature : LocketPatchFeature.values()) {
            boolean applied = LocketPatchesSettings.isApplied(feature);
            boolean active = feature.isToggleable()
                    ? (!paused && applied && LocketPatchesSettings.isEnabled(feature))
                    : applied;

            if (feature.runtimeConfigKey != null) {
                values.put(feature.runtimeConfigKey, active);
                snapshot.append(", ").append(feature.id).append('=').append(active);
            }

            if (!active) {
                continue;
            }
            if (feature == LocketPatchFeature.CHAT_GHOST_MODE) {
                String groupUnreadJson = LocketBridgeDispatcher.getGroupGhostUnreadJson();
                values.put("unread", groupUnreadJson);
                if (detailBuf != null) {
                    if (detailBuf.length() > 0) {
                        detailBuf.append(", ");
                    }
                    detailBuf.append("unread=<len=").append(groupUnreadJson.length()).append('>');
                }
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
            if (feature == LocketPatchFeature.DEFAULT_START_TAB) {
                boolean coldLauncher = hasOneShotTab || LocketPatchesSettings.isPlainColdLauncherStart();
                values.put("coldStart", Boolean.valueOf(coldLauncher));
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
                if (detailBuf != null) {
                    if (detailBuf.length() > 0) {
                        detailBuf.append(", ");
                    }
                    detailBuf.append("cellular=").append(metered);
                }
            }
            if (feature == LocketPatchFeature.MONTHLY_REWIND_247) {
                String rewindScheduleJson = LocketCaptionPresets.buildMonthlyRewindScheduleJsonNow();
                values.put("RewindScheduleJsonCodec", rewindScheduleJson);
                if (detailBuf != null) {
                    if (detailBuf.length() > 0) {
                        detailBuf.append(", ");
                    }
                    detailBuf.append("RewindScheduleJsonCodec=<len=").append(rewindScheduleJson.length()).append('>');
                }
            }
            if (feature == LocketPatchFeature.MUSIC_CAPTION_SPOOFER) {
                String musicJson = LocketMusicSpoofer.buildActiveJson();
                values.put("song_title", musicJson);
                if (detailBuf != null) {
                    if (detailBuf.length() > 0) {
                        detailBuf.append(", ");
                    }
                    detailBuf.append("song_title=<len=").append(musicJson.length()).append('>');
                }
            }
            if (feature == LocketPatchFeature.VIETNAMESE_CAPTION_PRESETS
                    || feature == LocketPatchFeature.POLL_STREAK_ZODIAC_CAPTIONS
                    || feature == LocketPatchFeature.GRANULAR_CAPTION_FILTERS) {
                if (!values.containsKey("Invalid JSON in overlay_items")) {
                    boolean vnActive = !paused
                            && LocketPatchesSettings.isApplied(LocketPatchFeature.VIETNAMESE_CAPTION_PRESETS)
                            && LocketPatchesSettings.isEnabled(LocketPatchFeature.VIETNAMESE_CAPTION_PRESETS);
                    boolean pollFeatureActive = !paused
                            && LocketPatchesSettings.isApplied(LocketPatchFeature.POLL_STREAK_ZODIAC_CAPTIONS)
                            && LocketPatchesSettings.isEnabled(LocketPatchFeature.POLL_STREAK_ZODIAC_CAPTIONS);
                    boolean filterFeatureActive = !paused
                            && LocketPatchesSettings.isApplied(LocketPatchFeature.GRANULAR_CAPTION_FILTERS)
                            && LocketPatchesSettings.isEnabled(LocketPatchFeature.GRANULAR_CAPTION_FILTERS);
                    if (!vnActive && !pollFeatureActive && !filterFeatureActive) {
                        values.put("overlay_items", Boolean.FALSE);
                        continue;
                    }
                    boolean includeExtra = LocketPatchesSettings.isApplied(LocketPatchFeature.EXTRA_CAPTION_PRESETS);
                    String mergedCustom = vnActive
                            ? LocketCaptionPresets.resolveEffectiveCustomPresets(
                                    LocketPatchesSettings.getCustomCaptionsSpec())
                            : "";
                    boolean incPoll = pollFeatureActive
                            && LocketPatchesSettings.getOptionBoolean(LocketPatchOption.CAPTION_INCLUDE_POLL);
                    boolean incStreak = pollFeatureActive
                            && LocketPatchesSettings.getOptionBoolean(LocketPatchOption.CAPTION_INCLUDE_STREAK);
                    boolean incStar = pollFeatureActive
                            && LocketPatchesSettings.getOptionBoolean(LocketPatchOption.CAPTION_INCLUDE_STAR_SIGN);
                    boolean showMusic = !filterFeatureActive
                            || LocketPatchesSettings.getOptionBoolean(LocketPatchOption.CAPTION_SHOW_MUSIC);
                    boolean showWeather = !filterFeatureActive
                            || LocketPatchesSettings.getOptionBoolean(LocketPatchOption.CAPTION_SHOW_WEATHER);
                    boolean showLocation = !filterFeatureActive
                            || LocketPatchesSettings.getOptionBoolean(LocketPatchOption.CAPTION_SHOW_LOCATION);
                    boolean showReview = !filterFeatureActive
                            || LocketPatchesSettings.getOptionBoolean(LocketPatchOption.CAPTION_SHOW_REVIEW);
                    boolean showTime = !filterFeatureActive
                            || LocketPatchesSettings.getOptionBoolean(LocketPatchOption.CAPTION_SHOW_TIME);
                    boolean showDeco = !filterFeatureActive
                            || LocketPatchesSettings.getOptionBoolean(LocketPatchOption.CAPTION_SHOW_DECORATIVE);
                    String overlayJson = LocketCaptionPresets.buildOverlayItemsJson(
                            includeExtra, vnActive, mergedCustom, LocketI18n.isVietnamese(),
                            incPoll, incStreak, incStar,
                            showMusic, showWeather, showLocation, showReview, showTime, showDeco);
                    values.put("overlay_items", Boolean.TRUE);
                    values.put("Invalid JSON in overlay_items", overlayJson);
                    if (detailBuf != null) {
                        if (detailBuf.length() > 0) {
                            detailBuf.append(", ");
                        }
                        detailBuf.append("overlay_items_json=<len=").append(overlayJson.length()).append('>');
                    }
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

        if (hasOneShotTab) {
            if (LocketPatchFeature.DEFAULT_START_TAB.runtimeConfigKey != null) {
                values.put(LocketPatchFeature.DEFAULT_START_TAB.runtimeConfigKey, Boolean.TRUE);
            }
            values.put("coldStart", Boolean.TRUE);
            if (LocketPatchOption.DEFAULT_START_TAB_TARGET.valueKey != null) {
                values.put(LocketPatchOption.DEFAULT_START_TAB_TARGET.valueKey, oneShotTab);
            }
            snapshot.append(", oneShotShortcutTab=").append(oneShotTab);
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
                if (option == LocketPatchOption.SELFIE_FLASH_TONE) {
                    return LocketScreenFlash.resolveToneHex(LocketPatchesSettings.getOptionString(option));
                }
                if (option == LocketPatchOption.ZODIAC_OVERRIDE_SIGN) {
                    return Integer.valueOf(
                            LocketZodiacSpoofer.resolveMmddForSign(LocketPatchesSettings.getOptionString(option))
                    );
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
}
