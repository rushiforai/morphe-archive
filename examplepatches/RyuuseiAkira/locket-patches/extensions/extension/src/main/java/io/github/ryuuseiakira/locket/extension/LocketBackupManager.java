// extensions/extension/src/main/java/io/github/ryuuseiakira/locket/extension/LocketBackupManager.java
// Java / Android API 26+ / Versioned JSON export & atomic validated import for Locket Patches settings

package io.github.ryuuseiakira.locket.extension;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.net.URI;
import java.net.URISyntaxException;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TimeZone;

/**
 * Serializes and atomically restores Locket Patches toggles, sub-options, custom captions,
 * overlay spoofer places, VIP friends, friend mutes, Remote Config overrides, and (opt-in) the
 * 1-on-1 Anti-unsend DM vault using versioned JSON ({@code schemaVersion: 1}).
 */
@SuppressWarnings("unused")
public final class LocketBackupManager {

    public static final int SCHEMA_VERSION = 1;
    public static final String DEFAULT_FILENAME = "locket-patches-backup.json";
    public static final int MAX_BACKUP_BYTES = 2 * 1024 * 1024;
    private static final int MAX_SPOOF_LOCATION_LEN = 120;
    private static final int MAX_SPOOF_MUSIC_TEXT_LEN = 120;
    private static final int MAX_SPOOF_MUSIC_URL_LEN = 512;
    private static final String KEY_MIC_PROMPTED = "lp_mic_prompted";

    private LocketBackupManager() {
    }

    /** Validated in-memory restore plan produced by {@link #parseBackupJson(String)} before any write. */
    public static final class ImportPlan {
        public final int schemaVersion;
        public final String bundleVersion;
        public final Boolean paused;
        public final String logMode;
        public final String customCaptionsSpec;
        public final String spoofLocationName;
        public final String spoofLocationSubtitle;
        public final String spoofMusicTitle;
        public final String spoofMusicArtist;
        public final String spoofMusicArtUrl;
        public final Boolean viewfinderIconsVisible;
        public final Integer lastCustomTimerSec;
        public final Map<LocketPatchFeature, Boolean> features;
        public final Map<LocketPatchOption, Object> options;
        public final Map<String, String> rcOverrides;
        public final boolean hasRcOverrides;
        public final String unsentVaultJson;
        public final String friendMutesJson;
        public final boolean hasVipFriends;
        public final String vipUidsJson;

        ImportPlan(
                int schemaVersion,
                String bundleVersion,
                Boolean paused,
                String logMode,
                Boolean viewfinderIconsVisible,
                Integer lastCustomTimerSec,
                Map<LocketPatchFeature, Boolean> features,
                Map<LocketPatchOption, Object> options,
                Map<String, String> rcOverrides,
                boolean hasRcOverrides,
                String unsentVaultJson
        ) {
            this(
                    schemaVersion,
                    bundleVersion,
                    paused,
                    logMode,
                    null,
                    null,
                    null,
                    viewfinderIconsVisible,
                    lastCustomTimerSec,
                    features,
                    options,
                    rcOverrides,
                    hasRcOverrides,
                    unsentVaultJson,
                    null,
                    false,
                    null
            );
        }

        ImportPlan(
                int schemaVersion,
                String bundleVersion,
                Boolean paused,
                String logMode,
                Boolean viewfinderIconsVisible,
                Integer lastCustomTimerSec,
                Map<LocketPatchFeature, Boolean> features,
                Map<LocketPatchOption, Object> options,
                Map<String, String> rcOverrides,
                boolean hasRcOverrides,
                String unsentVaultJson,
                String friendMutesJson
        ) {
            this(
                    schemaVersion,
                    bundleVersion,
                    paused,
                    logMode,
                    null,
                    null,
                    null,
                    viewfinderIconsVisible,
                    lastCustomTimerSec,
                    features,
                    options,
                    rcOverrides,
                    hasRcOverrides,
                    unsentVaultJson,
                    friendMutesJson,
                    false,
                    null
            );
        }

        ImportPlan(
                int schemaVersion,
                String bundleVersion,
                Boolean paused,
                String logMode,
                String customCaptionsSpec,
                String spoofLocationName,
                String spoofLocationSubtitle,
                Boolean viewfinderIconsVisible,
                Integer lastCustomTimerSec,
                Map<LocketPatchFeature, Boolean> features,
                Map<LocketPatchOption, Object> options,
                Map<String, String> rcOverrides,
                boolean hasRcOverrides,
                String unsentVaultJson,
                String friendMutesJson,
                boolean hasVipFriends,
                String vipUidsJson
        ) {
            this(
                    schemaVersion,
                    bundleVersion,
                    paused,
                    logMode,
                    customCaptionsSpec,
                    spoofLocationName,
                    spoofLocationSubtitle,
                    null,
                    null,
                    null,
                    viewfinderIconsVisible,
                    lastCustomTimerSec,
                    features,
                    options,
                    rcOverrides,
                    hasRcOverrides,
                    unsentVaultJson,
                    friendMutesJson,
                    hasVipFriends,
                    vipUidsJson
            );
        }

        ImportPlan(
                int schemaVersion,
                String bundleVersion,
                Boolean paused,
                String logMode,
                String customCaptionsSpec,
                String spoofLocationName,
                String spoofLocationSubtitle,
                String spoofMusicTitle,
                String spoofMusicArtist,
                String spoofMusicArtUrl,
                Boolean viewfinderIconsVisible,
                Integer lastCustomTimerSec,
                Map<LocketPatchFeature, Boolean> features,
                Map<LocketPatchOption, Object> options,
                Map<String, String> rcOverrides,
                boolean hasRcOverrides,
                String unsentVaultJson,
                String friendMutesJson,
                boolean hasVipFriends,
                String vipUidsJson
        ) {
            this.schemaVersion = schemaVersion;
            this.bundleVersion = bundleVersion;
            this.paused = paused;
            this.logMode = logMode;
            this.customCaptionsSpec = customCaptionsSpec;
            this.spoofLocationName = spoofLocationName;
            this.spoofLocationSubtitle = spoofLocationSubtitle;
            this.spoofMusicTitle = spoofMusicTitle;
            this.spoofMusicArtist = spoofMusicArtist;
            this.spoofMusicArtUrl = spoofMusicArtUrl;
            this.viewfinderIconsVisible = viewfinderIconsVisible;
            this.lastCustomTimerSec = lastCustomTimerSec;
            this.features = features;
            this.options = options;
            this.rcOverrides = rcOverrides;
            this.hasRcOverrides = hasRcOverrides;
            this.unsentVaultJson = unsentVaultJson;
            this.friendMutesJson = friendMutesJson;
            this.hasVipFriends = hasVipFriends;
            this.vipUidsJson = vipUidsJson;
        }

        public String summaryLine() {
            StringBuilder sb = new StringBuilder(112);
            sb.append(features.size()).append(" toggles, ")
                    .append(options.size()).append(" options");
            if (!rcOverrides.isEmpty()) {
                sb.append(", ").append(rcOverrides.size()).append(" RC overrides");
            }
            if (customCaptionsSpec != null && !customCaptionsSpec.isEmpty()) {
                sb.append(", custom captions");
            }
            if (unsentVaultJson != null) {
                sb.append(", unsent vault");
            }
            if (hasNonEmptyFriendMutes(friendMutesJson)) {
                sb.append(", friend mutes");
            }
            if (hasNonEmptyJsonArray(vipUidsJson)) {
                sb.append(", VIP friends");
            }
            return sb.toString();
        }
    }

    private static boolean hasNonEmptyFriendMutes(String rawJson) {
        if (rawJson == null || rawJson.trim().isEmpty()) {
            return false;
        }
        try {
            JSONObject obj = new JSONObject(rawJson.trim());
            JSONObject friends = (obj.has("v") || obj.has("version")) ? obj.optJSONObject("friends") : obj;
            return friends != null && friends.length() > 0;
        } catch (JSONException ignored) {
            return false;
        }
    }

    private static boolean hasNonEmptyJsonArray(String rawJson) {
        if (rawJson == null) {
            return false;
        }
        String trimmed = rawJson.trim();
        if (trimmed.isEmpty() || "[]".equals(trimmed)) {
            return false;
        }
        try {
            return new JSONArray(trimmed).length() > 0;
        } catch (JSONException ignored) {
            return false;
        }
    }

    /** Builds a formatted JSON v1 backup from live settings, RC overrides, VIPs, and optional unsent vault. */
    public static String exportBackupJson(Context context, boolean includeUnsentVault) {
        LocketPatchesSettings.init(context);
        Map<LocketPatchFeature, Boolean> features = new LinkedHashMap<>();
        for (LocketPatchFeature feature : LocketPatchFeature.values()) {
            if (feature.isToggleable()) {
                features.put(feature, Boolean.valueOf(LocketPatchesSettings.isEnabled(feature)));
            }
        }
        Map<LocketPatchOption, Object> options = new LinkedHashMap<>();
        for (LocketPatchOption option : LocketPatchOption.values()) {
            if (option.isNumeric()) {
                options.put(option, Integer.valueOf(LocketPatchesSettings.getOptionInt(option)));
            } else if (option.type == LocketPatchOption.Type.BOOL) {
                options.put(option, Boolean.valueOf(LocketPatchesSettings.getOptionBoolean(option)));
            } else {
                options.put(option, LocketPatchesSettings.getOptionString(option));
            }
        }
        SharedPreferences prefs = LocketPatchesSettings.getSharedPreferencesForBackup();
        String spoofLocName = (prefs != null && prefs.contains(LocketOverlaySpooferDialog.PREF_SPOOF_LOC_NAME))
                ? prefs.getString(LocketOverlaySpooferDialog.PREF_SPOOF_LOC_NAME, "")
                : "";
        String spoofLocSubtitle = (prefs != null && prefs.contains(LocketOverlaySpooferDialog.PREF_SPOOF_LOC_SUBTITLE))
                ? prefs.getString(LocketOverlaySpooferDialog.PREF_SPOOF_LOC_SUBTITLE, "")
                : "";
        String spoofMusicTitle = (prefs != null && prefs.contains(LocketMusicSpooferDialog.PREF_MUSIC_TITLE))
                ? prefs.getString(LocketMusicSpooferDialog.PREF_MUSIC_TITLE, "")
                : "";
        String spoofMusicArtist = (prefs != null && prefs.contains(LocketMusicSpooferDialog.PREF_MUSIC_ARTIST))
                ? prefs.getString(LocketMusicSpooferDialog.PREF_MUSIC_ARTIST, "")
                : "";
        String spoofMusicArtUrl = (prefs != null && prefs.contains(LocketMusicSpooferDialog.PREF_MUSIC_ART_URL))
                ? prefs.getString(LocketMusicSpooferDialog.PREF_MUSIC_ART_URL, "")
                : "";

        Map<String, String> rcOverrides = LocketRemoteConfigStore.exportOverridesMap();
        String vaultJson = includeUnsentVault ? LocketUnsentStore.exportRawVaultJson() : null;
        LocketFriendMuteStore.init(context);
        String friendMutesJson = LocketFriendMuteStore.exportRawJson();
        LocketVipStore.init(context);
        String vipUidsJson = LocketVipStore.exportVipUidsJson();

        return buildBackupJson(
                BuildConfig.BUNDLE_VERSION,
                formatIsoUtc(System.currentTimeMillis()),
                LocketPatchesSettings.isPaused(),
                LocketPatchesSettings.getLogMode().id,
                LocketPatchesSettings.getCustomCaptionsSpec(),
                spoofLocName,
                spoofLocSubtitle,
                spoofMusicTitle,
                spoofMusicArtist,
                spoofMusicArtUrl,
                LocketPatchesSettings.isViewfinderIconsVisible(),
                LocketPatchesSettings.getLastCustomTimerSec(),
                features,
                options,
                rcOverrides,
                vaultJson,
                friendMutesJson,
                vipUidsJson
        );
    }

    /** Pure deterministic JSON v1 serializer shared by live export and JVM unit tests. */
    public static String buildBackupJson(
            String bundleVersion,
            String exportedAtIso,
            boolean paused,
            String logMode,
            boolean viewfinderIconsVisible,
            int lastCustomTimerSec,
            Map<LocketPatchFeature, Boolean> features,
            Map<LocketPatchOption, Object> options,
            Map<String, String> rcOverrides,
            String unsentVaultJson
    ) {
        return buildBackupJson(
                bundleVersion,
                exportedAtIso,
                paused,
                logMode,
                null,
                null,
                null,
                viewfinderIconsVisible,
                lastCustomTimerSec,
                features,
                options,
                rcOverrides,
                unsentVaultJson,
                null,
                null
        );
    }

    /** Pure deterministic JSON v1 serializer including optional unsent vault and friend mutes. */
    public static String buildBackupJson(
            String bundleVersion,
            String exportedAtIso,
            boolean paused,
            String logMode,
            boolean viewfinderIconsVisible,
            int lastCustomTimerSec,
            Map<LocketPatchFeature, Boolean> features,
            Map<LocketPatchOption, Object> options,
            Map<String, String> rcOverrides,
            String unsentVaultJson,
            String friendMutesJson
    ) {
        return buildBackupJson(
                bundleVersion,
                exportedAtIso,
                paused,
                logMode,
                null,
                null,
                null,
                viewfinderIconsVisible,
                lastCustomTimerSec,
                features,
                options,
                rcOverrides,
                unsentVaultJson,
                friendMutesJson,
                null
        );
    }

    /** Full deterministic JSON v1 serializer including custom captions, spoofer places, and VIP friends. */
    public static String buildBackupJson(
            String bundleVersion,
            String exportedAtIso,
            boolean paused,
            String logMode,
            String customCaptionsSpec,
            String spoofLocationName,
            String spoofLocationSubtitle,
            boolean viewfinderIconsVisible,
            int lastCustomTimerSec,
            Map<LocketPatchFeature, Boolean> features,
            Map<LocketPatchOption, Object> options,
            Map<String, String> rcOverrides,
            String unsentVaultJson,
            String friendMutesJson,
            String vipUidsJson
    ) {
        return buildBackupJson(
                bundleVersion,
                exportedAtIso,
                paused,
                logMode,
                customCaptionsSpec,
                spoofLocationName,
                spoofLocationSubtitle,
                null,
                null,
                null,
                viewfinderIconsVisible,
                lastCustomTimerSec,
                features,
                options,
                rcOverrides,
                unsentVaultJson,
                friendMutesJson,
                vipUidsJson
        );
    }

    /** Full deterministic JSON v1 serializer including custom captions, spoofer places, music track, and VIP friends. */
    public static String buildBackupJson(
            String bundleVersion,
            String exportedAtIso,
            boolean paused,
            String logMode,
            String customCaptionsSpec,
            String spoofLocationName,
            String spoofLocationSubtitle,
            String spoofMusicTitle,
            String spoofMusicArtist,
            String spoofMusicArtUrl,
            boolean viewfinderIconsVisible,
            int lastCustomTimerSec,
            Map<LocketPatchFeature, Boolean> features,
            Map<LocketPatchOption, Object> options,
            Map<String, String> rcOverrides,
            String unsentVaultJson,
            String friendMutesJson,
            String vipUidsJson
    ) {
        try {
            JSONObject root = new JSONObject();
            root.put("schemaVersion", SCHEMA_VERSION);
            root.put("bundleVersion", bundleVersion != null ? bundleVersion : "unknown");
            root.put("exportedAt", exportedAtIso != null ? exportedAtIso : "");

            JSONObject prefsObj = new JSONObject();
            prefsObj.put("paused", paused);
            prefsObj.put("logMode", logMode != null ? logMode : LocketPatchesLogger.LogMode.STANDARD.id);
            // Always serialize customCaptionsSpec (even "") so "" = explicitly empty vs null = legacy backup.
            String sanitizedCaptions = LocketCaptionPresets.sanitizeCustomSpec(customCaptionsSpec);
            prefsObj.put("customCaptionsSpec", sanitizedCaptions);
            if (spoofLocationName != null) {
                prefsObj.put("spoofLocationName", spoofLocationName.trim());
            }
            if (spoofLocationSubtitle != null) {
                prefsObj.put("spoofLocationSubtitle", spoofLocationSubtitle.trim());
            }
            if (spoofMusicTitle != null) {
                prefsObj.put("spoofMusicTitle", clampLength(spoofMusicTitle.trim(), MAX_SPOOF_MUSIC_TEXT_LEN));
            }
            if (spoofMusicArtist != null) {
                prefsObj.put("spoofMusicArtist", clampLength(spoofMusicArtist.trim(), MAX_SPOOF_MUSIC_TEXT_LEN));
            }
            if (spoofMusicArtUrl != null) {
                prefsObj.put("spoofMusicArtUrl", sanitizeSpoofMusicArtUrl(spoofMusicArtUrl));
            }
            prefsObj.put("viewfinderIconsVisible", viewfinderIconsVisible);
            if (lastCustomTimerSec > 0 && lastCustomTimerSec <= 60) {
                prefsObj.put("lastCustomTimerSec", lastCustomTimerSec);
            }
            root.put("prefs", prefsObj);

            JSONObject featObj = new JSONObject();
            if (features != null) {
                for (Map.Entry<LocketPatchFeature, Boolean> e : features.entrySet()) {
                    if (e.getKey() != null && e.getKey().isToggleable() && e.getValue() != null) {
                        featObj.put(e.getKey().id, e.getValue().booleanValue());
                    }
                }
            }
            root.put("features", featObj);

            JSONObject optObj = new JSONObject();
            if (options != null) {
                for (Map.Entry<LocketPatchOption, Object> e : options.entrySet()) {
                    if (e.getKey() != null && e.getValue() != null) {
                        optObj.put(e.getKey().id, e.getValue());
                    }
                }
            }
            root.put("options", optObj);

            JSONObject rcObj = new JSONObject();
            if (rcOverrides != null) {
                for (Map.Entry<String, String> e : rcOverrides.entrySet()) {
                    if (e.getKey() != null && !e.getKey().isEmpty() && e.getValue() != null) {
                        rcObj.put(e.getKey(), e.getValue());
                    }
                }
            }
            root.put("rcOverrides", rcObj);

            if (unsentVaultJson != null && !unsentVaultJson.trim().isEmpty()) {
                try {
                    JSONObject vaultObj = new JSONObject(unsentVaultJson);
                    if (vaultObj.has("conversations")) {
                        root.put("unsentVault", vaultObj);
                    }
                } catch (JSONException ignored) {
                    // Skip malformed vault snapshot during export.
                }
            }
            JSONObject friendMutesObj = null;
            if (friendMutesJson != null && !friendMutesJson.trim().isEmpty()) {
                try {
                    JSONObject parsed = new JSONObject(friendMutesJson.trim());
                    if (parsed.length() > 0) {
                        friendMutesObj = parsed;
                    }
                } catch (JSONException ignored) {
                    // Fall through to empty explicit friendMutes payload.
                }
            }
            if (friendMutesObj == null) {
                friendMutesObj = new JSONObject();
                friendMutesObj.put("version", 1);
                friendMutesObj.put("friends", new JSONObject());
            }
            root.put("friendMutes", friendMutesObj);
            if (vipUidsJson != null && !vipUidsJson.trim().isEmpty()) {
                try {
                    JSONArray vipArr = new JSONArray(vipUidsJson.trim());
                    JSONArray cleanVipArr = new JSONArray();
                    Set<String> seen = new LinkedHashSet<>();
                    for (int i = 0; i < vipArr.length(); i++) {
                        Object item = vipArr.opt(i);
                        if (item instanceof String) {
                            String uid = ((String) item).trim();
                            if (!uid.isEmpty() && seen.add(uid)) {
                                cleanVipArr.put(uid);
                            }
                        }
                    }
                    root.put("vipFriends", cleanVipArr);
                } catch (JSONException ignored) {
                    // Skip malformed VIP array snapshot during export.
                }
            }
            return escapeJsonControlChars(root.toString(2));
        } catch (JSONException ex) {
            throw new IllegalStateException("Failed serializing backup JSON: " + ex.getMessage(), ex);
        }
    }

    /**
     * Escapes any raw ASCII control character ({@code < 0x20}) inside serialized JSON string
     * literals as {@code \\u00XX} so exported backups remain strictly RFC 8259 compliant even on
     * runtimes whose {@code org.json} implementation passes control characters through verbatim.
     */
    static String escapeJsonControlChars(String json) {
        if (json == null || json.isEmpty()) {
            return json;
        }
        StringBuilder sb = null;
        boolean inString = false;
        boolean escaped = false;
        int len = json.length();
        for (int i = 0; i < len; i++) {
            char c = json.charAt(i);
            if (inString) {
                if (escaped) {
                    escaped = false;
                    if (sb != null) {
                        sb.append(c);
                    }
                } else if (c == '\\') {
                    escaped = true;
                    if (sb != null) {
                        sb.append(c);
                    }
                } else if (c == '"') {
                    inString = false;
                    if (sb != null) {
                        sb.append(c);
                    }
                } else if (c < 0x20) {
                    if (sb == null) {
                        sb = new StringBuilder(len + 16);
                        sb.append(json, 0, i);
                    }
                    sb.append(String.format(Locale.US, "\\u%04x", (int) c));
                } else if (sb != null) {
                    sb.append(c);
                }
            } else {
                if (c == '"') {
                    inString = true;
                }
                if (sb != null) {
                    sb.append(c);
                }
            }
        }
        return sb != null ? sb.toString() : json;
    }

    /** Safely reads a trimmed JSON string, rejecting {@code JSONObject.NULL} and literal {@code "null"}. */
    static String optCleanString(JSONObject obj, String key) {
        if (obj == null || key == null || obj.isNull(key)) {
            return "";
        }
        Object raw = obj.opt(key);
        if (!(raw instanceof String)) {
            return "";
        }
        String trimmed = ((String) raw).trim();
        return "null".equalsIgnoreCase(trimmed) ? "" : trimmed;
    }

    /**
     * Validates a raw backup JSON string and returns a sanitized {@link ImportPlan} without
     * mutating any persistent state. Throws {@link IllegalArgumentException} on invalid input.
     */
    public static ImportPlan parseBackupJson(String rawJson) {
        if (rawJson == null || rawJson.trim().isEmpty()) {
            throw new IllegalArgumentException("Backup file is empty.");
        }
        if (rawJson.length() > MAX_BACKUP_BYTES
                || rawJson.getBytes(StandardCharsets.UTF_8).length > MAX_BACKUP_BYTES) {
            throw new IllegalArgumentException("Backup JSON too large (> 2 MB).");
        }
        JSONObject root;
        try {
            root = new JSONObject(rawJson.trim());
        } catch (JSONException ex) {
            throw new IllegalArgumentException("Invalid JSON: " + ex.getMessage(), ex);
        }

        int version = root.optInt("schemaVersion", -1);
        if (version != SCHEMA_VERSION) {
            throw new IllegalArgumentException(
                    "Unsupported backup schemaVersion: " + version + " (expected " + SCHEMA_VERSION + ")."
            );
        }
        String bundleVersion = optCleanString(root, "bundleVersion");
        if (bundleVersion.isEmpty()) {
            bundleVersion = "unknown";
        }

        Boolean paused = null;
        String logMode = null;
        String customCaptionsSpec = null;
        String spoofLocationName = null;
        String spoofLocationSubtitle = null;
        String spoofMusicTitle = null;
        String spoofMusicArtist = null;
        String spoofMusicArtUrl = null;
        Boolean viewfinderIconsVisible = null;
        Integer lastCustomTimerSec = null;
        JSONObject prefsObj = root.optJSONObject("prefs");
        if (prefsObj != null) {
            if (prefsObj.has("paused") && prefsObj.opt("paused") instanceof Boolean) {
                paused = Boolean.valueOf(prefsObj.optBoolean("paused"));
            }
            if (prefsObj.has("logMode") && prefsObj.opt("logMode") instanceof String) {
                logMode = LocketPatchesLogger.LogMode.fromId(optCleanString(prefsObj, "logMode")).id;
            }
            // Legacy "language" and "lockedCustomIcon" keys from older backups are intentionally ignored.
            if (prefsObj.has("customCaptionsSpec") && prefsObj.opt("customCaptionsSpec") instanceof String) {
                customCaptionsSpec = LocketCaptionPresets.sanitizeCustomSpec(optCleanString(prefsObj, "customCaptionsSpec"));
            }
            if (prefsObj.has("spoofLocationName") && prefsObj.opt("spoofLocationName") instanceof String) {
                spoofLocationName = clampLength(optCleanString(prefsObj, "spoofLocationName"), MAX_SPOOF_LOCATION_LEN);
            }
            if (prefsObj.has("spoofLocationSubtitle") && prefsObj.opt("spoofLocationSubtitle") instanceof String) {
                spoofLocationSubtitle = clampLength(optCleanString(prefsObj, "spoofLocationSubtitle"), MAX_SPOOF_LOCATION_LEN);
            }
            if (prefsObj.has("spoofMusicTitle") && prefsObj.opt("spoofMusicTitle") instanceof String) {
                spoofMusicTitle = clampLength(optCleanString(prefsObj, "spoofMusicTitle"), MAX_SPOOF_MUSIC_TEXT_LEN);
            }
            if (prefsObj.has("spoofMusicArtist") && prefsObj.opt("spoofMusicArtist") instanceof String) {
                spoofMusicArtist = clampLength(optCleanString(prefsObj, "spoofMusicArtist"), MAX_SPOOF_MUSIC_TEXT_LEN);
            }
            if (prefsObj.has("spoofMusicArtUrl") && prefsObj.opt("spoofMusicArtUrl") instanceof String) {
                spoofMusicArtUrl = sanitizeSpoofMusicArtUrl(optCleanString(prefsObj, "spoofMusicArtUrl"));
            }
            if (prefsObj.has("viewfinderIconsVisible") && prefsObj.opt("viewfinderIconsVisible") instanceof Boolean) {
                viewfinderIconsVisible = Boolean.valueOf(prefsObj.optBoolean("viewfinderIconsVisible"));
            }
            if (prefsObj.has("lastCustomTimerSec") && prefsObj.opt("lastCustomTimerSec") instanceof Number) {
                int sec = prefsObj.optInt("lastCustomTimerSec", 0);
                if (sec > 0 && sec <= 60 && sec != 3 && sec != 5 && sec != 10) {
                    lastCustomTimerSec = Integer.valueOf(sec);
                }
            }
        }

        Map<LocketPatchFeature, Boolean> features = new LinkedHashMap<>();
        JSONObject featObj = root.optJSONObject("features");
        if (featObj != null) {
            Iterator<String> keys = featObj.keys();
            while (keys.hasNext()) {
                String id = keys.next();
                LocketPatchFeature feature = LocketPatchFeature.fromId(id);
                if (feature == null || !feature.isToggleable()) {
                    continue;
                }
                Object val = featObj.opt(id);
                if (val instanceof Boolean) {
                    features.put(feature, (Boolean) val);
                }
            }
        }

        Map<LocketPatchOption, Object> options = new LinkedHashMap<>();
        JSONObject optObj = root.optJSONObject("options");
        if (optObj != null) {
            Iterator<String> keys = optObj.keys();
            while (keys.hasNext()) {
                String id = keys.next();
                LocketPatchOption option = LocketPatchOption.fromId(id);
                if (option == null) {
                    continue;
                }
                Object raw = optObj.opt(id);
                if (raw == null || raw == JSONObject.NULL) {
                    continue;
                }
                Object sanitized = sanitizeOptionValue(option, raw);
                if (sanitized != null) {
                    options.put(option, sanitized);
                }
            }
        }

        Map<String, String> rcOverrides = new LinkedHashMap<>();
        JSONObject rcObj = root.optJSONObject("rcOverrides");
        boolean hasRcOverrides = rcObj != null;
        if (rcObj != null) {
            Iterator<String> keys = rcObj.keys();
            while (keys.hasNext()) {
                String key = keys.next();
                if (key == null || key.trim().isEmpty()) {
                    continue;
                }
                Object val = rcObj.opt(key);
                if (val instanceof String) {
                    rcOverrides.put(key, (String) val);
                }
            }
        }

        String unsentVaultJson = null;
        JSONObject vaultObj = root.optJSONObject("unsentVault");
        if (vaultObj != null && vaultObj.optJSONObject("conversations") != null) {
            unsentVaultJson = vaultObj.toString();
        }

        String friendMutesJson = null;
        JSONObject friendMutesObj = root.optJSONObject("friendMutes");
        if (friendMutesObj != null) {
            friendMutesJson = friendMutesObj.toString();
        }

        String vipUidsJson = null;
        JSONArray vipArr = root.optJSONArray("vipFriends");
        boolean hasVipFriends = vipArr != null;
        if (vipArr != null) {
            JSONArray cleanVips = new JSONArray();
            Set<String> seenVips = new LinkedHashSet<>();
            for (int i = 0; i < vipArr.length(); i++) {
                Object entry = vipArr.opt(i);
                if (entry instanceof String) {
                    String uid = ((String) entry).trim();
                    if (!uid.isEmpty() && seenVips.add(uid)) {
                        cleanVips.put(uid);
                    }
                }
            }
            vipUidsJson = cleanVips.toString();
        }

        boolean hasRecognizedPref = paused != null
                || logMode != null
                || customCaptionsSpec != null
                || spoofLocationName != null
                || spoofLocationSubtitle != null
                || spoofMusicTitle != null
                || spoofMusicArtist != null
                || spoofMusicArtUrl != null
                || viewfinderIconsVisible != null
                || lastCustomTimerSec != null;

        if (features.isEmpty() && options.isEmpty() && !hasRcOverrides
                && !hasRecognizedPref && unsentVaultJson == null
                && friendMutesJson == null && !hasVipFriends) {
            throw new IllegalArgumentException("Backup contains no recognized Akira Patches settings.");
        }

        return new ImportPlan(
                version,
                bundleVersion,
                paused,
                logMode,
                customCaptionsSpec,
                spoofLocationName,
                spoofLocationSubtitle,
                spoofMusicTitle,
                spoofMusicArtist,
                spoofMusicArtUrl,
                viewfinderIconsVisible,
                lastCustomTimerSec,
                features,
                options,
                rcOverrides,
                hasRcOverrides,
                unsentVaultJson,
                friendMutesJson,
                hasVipFriends,
                vipUidsJson
        );
    }

    /** Atomically commits a validated {@link ImportPlan} and refreshes all live subsystems. */
    public static void applyImportPlan(Context context, ImportPlan plan) {
        if (context == null || plan == null) {
            throw new IllegalArgumentException("Missing context or import plan.");
        }
        LocketPatchesSettings.init(context);

        // 1. Atomic SharedPreferences replace for main settings.
        SharedPreferences prefs = LocketPatchesSettings.getSharedPreferencesForBackup();
        if (prefs != null) {
            String preservedCustomCaptions = prefs.getString(LocketPatchesSettings.KEY_CUSTOM_CAPTIONS_SPEC, null);
            String preservedSpoofName = prefs.contains(LocketOverlaySpooferDialog.PREF_SPOOF_LOC_NAME)
                    ? prefs.getString(LocketOverlaySpooferDialog.PREF_SPOOF_LOC_NAME, null)
                    : null;
            String preservedSpoofSub = prefs.contains(LocketOverlaySpooferDialog.PREF_SPOOF_LOC_SUBTITLE)
                    ? prefs.getString(LocketOverlaySpooferDialog.PREF_SPOOF_LOC_SUBTITLE, null)
                    : null;
            String preservedMusicTitle = prefs.contains(LocketMusicSpooferDialog.PREF_MUSIC_TITLE)
                    ? prefs.getString(LocketMusicSpooferDialog.PREF_MUSIC_TITLE, null)
                    : null;
            String preservedMusicArtist = prefs.contains(LocketMusicSpooferDialog.PREF_MUSIC_ARTIST)
                    ? prefs.getString(LocketMusicSpooferDialog.PREF_MUSIC_ARTIST, null)
                    : null;
            String preservedMusicArtUrl = prefs.contains(LocketMusicSpooferDialog.PREF_MUSIC_ART_URL)
                    ? prefs.getString(LocketMusicSpooferDialog.PREF_MUSIC_ART_URL, null)
                    : null;
            boolean preservedMicPrompted = prefs.getBoolean(KEY_MIC_PROMPTED, false);

            SharedPreferences.Editor editor = prefs.edit().clear();
            if (preservedMicPrompted) {
                editor.putBoolean(KEY_MIC_PROMPTED, true);
            }
            if (plan.paused != null) {
                editor.putBoolean(LocketPatchesSettings.KEY_PAUSED, plan.paused.booleanValue());
            }
            if (plan.logMode != null) {
                editor.putString(LocketPatchesSettings.KEY_LOG_MODE, plan.logMode);
            }
            if (plan.customCaptionsSpec != null) {
                String cleanSpec = LocketCaptionPresets.sanitizeCustomSpec(plan.customCaptionsSpec);
                if (!cleanSpec.isEmpty()) {
                    editor.putString(LocketPatchesSettings.KEY_CUSTOM_CAPTIONS_SPEC, cleanSpec);
                }
            } else if (preservedCustomCaptions != null && !preservedCustomCaptions.isEmpty()) {
                String cleanPreserved = LocketCaptionPresets.sanitizeCustomSpec(preservedCustomCaptions);
                if (!cleanPreserved.isEmpty()) {
                    editor.putString(LocketPatchesSettings.KEY_CUSTOM_CAPTIONS_SPEC, cleanPreserved);
                }
            }

            String effectiveSpoofName = clampLength(
                    plan.spoofLocationName != null ? plan.spoofLocationName : preservedSpoofName,
                    MAX_SPOOF_LOCATION_LEN
            );
            if (effectiveSpoofName != null && !effectiveSpoofName.isEmpty()) {
                editor.putString(LocketOverlaySpooferDialog.PREF_SPOOF_LOC_NAME, effectiveSpoofName);
            }
            String effectiveSpoofSub = clampLength(
                    plan.spoofLocationSubtitle != null ? plan.spoofLocationSubtitle : preservedSpoofSub,
                    MAX_SPOOF_LOCATION_LEN
            );
            if (effectiveSpoofSub != null
                    && (!effectiveSpoofSub.isEmpty() || (effectiveSpoofName != null && !effectiveSpoofName.isEmpty()))) {
                editor.putString(LocketOverlaySpooferDialog.PREF_SPOOF_LOC_SUBTITLE, effectiveSpoofSub);
            }

            String effectiveMusicTitle = clampLength(
                    plan.spoofMusicTitle != null ? plan.spoofMusicTitle : preservedMusicTitle,
                    MAX_SPOOF_MUSIC_TEXT_LEN
            );
            if (effectiveMusicTitle != null && !effectiveMusicTitle.isEmpty()) {
                editor.putString(LocketMusicSpooferDialog.PREF_MUSIC_TITLE, effectiveMusicTitle);
            }
            String effectiveMusicArtist = clampLength(
                    plan.spoofMusicArtist != null ? plan.spoofMusicArtist : preservedMusicArtist,
                    MAX_SPOOF_MUSIC_TEXT_LEN
            );
            if (effectiveMusicArtist != null && !effectiveMusicArtist.isEmpty()) {
                editor.putString(LocketMusicSpooferDialog.PREF_MUSIC_ARTIST, effectiveMusicArtist);
            }
            String effectiveMusicArtUrl = sanitizeSpoofMusicArtUrl(
                    plan.spoofMusicArtUrl != null ? plan.spoofMusicArtUrl : preservedMusicArtUrl
            );
            if (!effectiveMusicArtUrl.isEmpty()) {
                editor.putString(LocketMusicSpooferDialog.PREF_MUSIC_ART_URL, effectiveMusicArtUrl);
            }

            if (plan.viewfinderIconsVisible != null) {
                editor.putBoolean(
                        LocketPatchesSettings.KEY_VIEWFINDER_ICONS_VISIBLE,
                        plan.viewfinderIconsVisible.booleanValue()
                );
            }
            if (plan.lastCustomTimerSec != null) {
                editor.putInt(
                        LocketPatchesSettings.KEY_LAST_CUSTOM_TIMER_SEC,
                        plan.lastCustomTimerSec.intValue()
                );
            }
            for (Map.Entry<LocketPatchFeature, Boolean> e : plan.features.entrySet()) {
                editor.putBoolean(e.getKey().prefKey, e.getValue().booleanValue());
            }
            for (Map.Entry<LocketPatchOption, Object> e : plan.options.entrySet()) {
                LocketPatchOption opt = e.getKey();
                Object val = e.getValue();
                if (opt.isNumeric() && val instanceof Integer) {
                    editor.putInt(opt.prefKey, ((Integer) val).intValue());
                } else if (opt.type == LocketPatchOption.Type.BOOL && val instanceof Boolean) {
                    editor.putBoolean(opt.prefKey, ((Boolean) val).booleanValue());
                } else if (val instanceof String) {
                    editor.putString(opt.prefKey, (String) val);
                }
            }
            if (!editor.commit()) {
                throw new IllegalStateException("Failed committing restored SharedPreferences.");
            }
        }

        // 2. Atomic replace for Remote Config overrides (only when present in backup JSON).
        if (plan.hasRcOverrides) {
            LocketRemoteConfigStore.replaceAllOverrides(plan.rcOverrides);
        }

        // 3. Optional restore for Anti-unsend DM vault.
        if (plan.unsentVaultJson != null) {
            LocketUnsentStore.importRawVaultJson(plan.unsentVaultJson);
            LocketUnsentStore.pruneNow();
        }

        // 4. Optional restore for per-friend feed & notification mutes.
        if (plan.friendMutesJson != null) {
            LocketFriendMuteStore.importRawJson(context, plan.friendMutesJson);
        }

        // 5. Optional restore for VIP auto-save friends.
        if (plan.vipUidsJson != null) {
            LocketVipStore.importVipUidsJson(context, plan.vipUidsJson);
        }

        // 6. Refresh all live subsystems; mark pending restart for JS-side options.
        Context appCtx = context.getApplicationContext() != null ? context.getApplicationContext() : context;
        LocketPatchesLogger.applyMode(LocketPatchesSettings.getLogMode());
        LocketPatchesSettings.syncAllLiveSubsystems(appCtx);
        LocketPatchesSettings.markPendingRestart();
        LocketPatchesLogger.info("Backup", "Restored backup (" + plan.summaryLine() + ")");
    }

    /**
     * Validates a custom music album art URL for backup export/import without touching Android APIs:
     * requires {@code https://}, port {@code -1} or {@code 443}, no embedded userinfo, and rejects
     * localhost, single-label hosts, and private/loopback/link-local/reserved IP literals.
     */
    static String sanitizeSpoofMusicArtUrl(String rawUrl) {
        if (rawUrl == null) {
            return "";
        }
        String trimmed = rawUrl.trim();
        if (trimmed.isEmpty() || trimmed.length() > MAX_SPOOF_MUSIC_URL_LEN) {
            return "";
        }
        try {
            URI uri = new URI(trimmed);
            String scheme = uri.getScheme();
            if (scheme == null || !"https".equalsIgnoreCase(scheme)) {
                return "";
            }
            if (uri.getRawUserInfo() != null) {
                return "";
            }
            int port = uri.getPort();
            if (port != -1 && port != 443) {
                return "";
            }
            String host = uri.getHost();
            if (host == null || host.isEmpty() || isPrivateOrLocalHost(host)) {
                return "";
            }
            return trimmed;
        } catch (URISyntaxException | IllegalArgumentException ignored) {
            return "";
        }
    }

    private static boolean isPrivateOrLocalHost(String rawHost) {
        String host = rawHost.trim().toLowerCase(Locale.US);
        if (host.startsWith("[") && host.endsWith("]") && host.length() >= 2) {
            host = host.substring(1, host.length() - 1);
        }
        while (host.endsWith(".")) {
            host = host.substring(0, host.length() - 1);
        }
        if (host.isEmpty()
                || "localhost".equals(host)
                || host.endsWith(".localhost")
                || host.endsWith(".local")
                || host.endsWith(".internal")) {
            return true;
        }
        if (host.indexOf(':') >= 0) {
            if ("::1".equals(host) || "::".equals(host) || "0:0:0:0:0:0:0:1".equals(host)
                    || host.startsWith("fe8") || host.startsWith("fe9")
                    || host.startsWith("fea") || host.startsWith("feb")
                    || host.startsWith("fc") || host.startsWith("fd")
                    || host.startsWith("ff")
                    || host.startsWith("::ffff:")) {
                return true;
            }
            return false;
        }
        if (host.indexOf('.') < 0) {
            return true;
        }
        String[] parts = host.split("\\.");
        if (parts.length == 4) {
            int[] octets = new int[4];
            boolean allNumeric = true;
            for (int i = 0; i < 4; i++) {
                if (parts[i].isEmpty() || parts[i].length() > 3) {
                    allNumeric = false;
                    break;
                }
                int val = 0;
                for (int j = 0; j < parts[i].length(); j++) {
                    char ch = parts[i].charAt(j);
                    if (ch < '0' || ch > '9') {
                        allNumeric = false;
                        break;
                    }
                    val = val * 10 + (ch - '0');
                }
                if (!allNumeric || val > 255) {
                    allNumeric = false;
                    break;
                }
                octets[i] = val;
            }
            if (allNumeric) {
                int a = octets[0];
                int b = octets[1];
                if (a == 0 || a == 10 || a == 127 || a >= 224) {
                    return true;
                }
                if (a == 169 && b == 254) {
                    return true;
                }
                if (a == 172 && b >= 16 && b <= 31) {
                    return true;
                }
                if (a == 192 && b == 168) {
                    return true;
                }
                if (a == 100 && b >= 64 && b <= 127) {
                    return true;
                }
            }
        }
        return false;
    }

    private static String clampLength(String value, int maxLen) {
        if (value == null || value.length() <= maxLen) {
            return value;
        }
        return value.substring(0, maxLen).trim();
    }

    private static Object sanitizeOptionValue(LocketPatchOption option, Object raw) {
        if (option.isNumeric()) {
            if (raw instanceof Number) {
                return Integer.valueOf(option.clampInt(((Number) raw).intValue()));
            }
            if (raw instanceof String) {
                try {
                    return Integer.valueOf(option.clampInt(Integer.parseInt(((String) raw).trim())));
                } catch (NumberFormatException ignored) {
                    return null;
                }
            }
            return null;
        }
        if (option.type == LocketPatchOption.Type.BOOL) {
            if (raw instanceof Boolean) {
                return raw;
            }
            if (raw instanceof String) {
                String trimmed = ((String) raw).trim();
                if ("true".equalsIgnoreCase(trimmed)) {
                    return Boolean.TRUE;
                }
                if ("false".equalsIgnoreCase(trimmed)) {
                    return Boolean.FALSE;
                }
                return null;
            }
            return null;
        }
        if (!(raw instanceof String)) {
            return null;
        }
        String str = (String) raw;
        if (option.type == LocketPatchOption.Type.PRESET_CHOICE) {
            for (LocketPatchOption.Preset p : option.presets) {
                if (str.equals(p.value)) {
                    return p.value;
                }
            }
            return option.defaultValue;
        }
        if (option.type == LocketPatchOption.Type.EMOJI_TEXT) {
            try {
                return LocketEmojiParser.toDisplayString(str);
            } catch (IllegalArgumentException ignored) {
                return null;
            }
        }
        if (option.type == LocketPatchOption.Type.ZOOM_STOPS_TEXT) {
            try {
                return LocketZoomStopsParser.toEditableString(str);
            } catch (IllegalArgumentException ignored) {
                return null;
            }
        }
        return str;
    }

    private static String formatIsoUtc(long epochMs) {
        SimpleDateFormat fmt = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US);
        fmt.setTimeZone(TimeZone.getTimeZone("UTC"));
        return fmt.format(new Date(epochMs));
    }
}
