// extensions/locket/src/main/java/app/zaxor/extension/locket/LocketBackupManager.java
// Java / Android API 26+ / Versioned JSON export & atomic validated import for Locket Patches settings

package app.zaxor.extension.locket;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONException;
import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.TimeZone;

/**
 * Serializes and atomically restores Locket Patches toggles, sub-options, Remote Config overrides,
 * and (opt-in) the 1-on-1 Anti-unsend DM vault using versioned JSON ({@code schemaVersion: 1}).
 */
@SuppressWarnings("unused")
public final class LocketBackupManager {

    public static final int SCHEMA_VERSION = 1;
    public static final int MAX_BACKUP_CHARS = 2 * 1024 * 1024;
    public static final String DEFAULT_FILENAME = "locket-patches-backup.json";

    /** All persistent Studio `lp_*` auxiliary string keys included in versioned JSON backups. */
    static final String[] BACKUP_EXTRA_KEYS = {
            LocketAppIconManager.PREF_LOCKED_CUSTOM_ICON,
            LocketCustomFontManager.PREF_CUSTOM_FONT_LABEL,
            LocketDynamicBadgeEngine.PREF_LOVE_START_DATE,
            LocketDynamicBadgeEngine.PREF_LOVE_LABEL,
            LocketExifMetadata.PREF_SIGNATURE_TEXT,
            LocketExifMetadata.PREF_EXIF_BRAND_OVERRIDE,
            LocketLutEngine.PREF_CUSTOM_LUT_NAME,
            LocketMusicSpoofer.PREF_TITLE,
            LocketMusicSpoofer.PREF_ARTIST,
            LocketMusicSpoofer.PREF_COVER,
            LocketMusicSpoofer.PREF_CUSTOM_OVERRIDE,
            LocketOverlaySpooferDialog.PREF_SPOOF_LOC_NAME,
            LocketOverlaySpooferDialog.PREF_SPOOF_LOC_SUBTITLE,
            "lp_selfie_flash_custom_hex",
            LocketStoryCardRenderer.PREF_STORY_HANDLE,
            LocketTextStatusRenderer.PREF_TEXT_BODY,
            LocketTextStatusRenderer.PREF_TEXT_EMOJI,
            LocketTextStatusRenderer.PREF_TEXT_SIZE,
            LocketTextStatusRenderer.PREF_TEXT_ALIGN,
    };

    private LocketBackupManager() {
    }

    /** Validated in-memory restore plan produced by {@link #parseBackupJson(String)} before any write. */
    public static final class ImportPlan {
        public final int schemaVersion;
        public final String bundleVersion;
        public final Boolean paused;
        public final String logMode;
        public final String language;
        public final String customCaptionsSpec;
        public final Boolean viewfinderIconsVisible;
        public final Integer lastCustomTimerSec;
        public final Map<LocketPatchFeature, Boolean> features;
        public final Map<LocketPatchOption, Object> options;
        public final Map<String, String> rcOverrides;
        public final boolean hasRcOverrides;
        public final String unsentVaultJson;
        public final String friendMutesJson;
        public final String customCaptionTemplatesSpec;
        public final java.util.List<String> vipUids;
        public final Map<String, String> extras;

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
                    viewfinderIconsVisible,
                    lastCustomTimerSec,
                    features,
                    options,
                    rcOverrides,
                    hasRcOverrides,
                    unsentVaultJson,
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
                    viewfinderIconsVisible,
                    lastCustomTimerSec,
                    features,
                    options,
                    rcOverrides,
                    hasRcOverrides,
                    unsentVaultJson,
                    friendMutesJson
            );
        }

        ImportPlan(
                int schemaVersion,
                String bundleVersion,
                Boolean paused,
                String logMode,
                String language,
                String customCaptionsSpec,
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
                    language,
                    customCaptionsSpec,
                    viewfinderIconsVisible,
                    lastCustomTimerSec,
                    features,
                    options,
                    rcOverrides,
                    hasRcOverrides,
                    unsentVaultJson,
                    friendMutesJson,
                    null,
                    null
            );
        }

        ImportPlan(
                int schemaVersion,
                String bundleVersion,
                Boolean paused,
                String logMode,
                String language,
                String customCaptionsSpec,
                Boolean viewfinderIconsVisible,
                Integer lastCustomTimerSec,
                Map<LocketPatchFeature, Boolean> features,
                Map<LocketPatchOption, Object> options,
                Map<String, String> rcOverrides,
                boolean hasRcOverrides,
                String unsentVaultJson,
                String friendMutesJson,
                String customCaptionTemplatesSpec,
                java.util.List<String> vipUids
        ) {
            this(
                    schemaVersion,
                    bundleVersion,
                    paused,
                    logMode,
                    language,
                    customCaptionsSpec,
                    viewfinderIconsVisible,
                    lastCustomTimerSec,
                    features,
                    options,
                    rcOverrides,
                    hasRcOverrides,
                    unsentVaultJson,
                    friendMutesJson,
                    customCaptionTemplatesSpec,
                    vipUids,
                    null
            );
        }

        ImportPlan(
                int schemaVersion,
                String bundleVersion,
                Boolean paused,
                String logMode,
                String language,
                String customCaptionsSpec,
                Boolean viewfinderIconsVisible,
                Integer lastCustomTimerSec,
                Map<LocketPatchFeature, Boolean> features,
                Map<LocketPatchOption, Object> options,
                Map<String, String> rcOverrides,
                boolean hasRcOverrides,
                String unsentVaultJson,
                String friendMutesJson,
                String customCaptionTemplatesSpec,
                java.util.List<String> vipUids,
                Map<String, String> extras
        ) {
            this.schemaVersion = schemaVersion;
            this.bundleVersion = bundleVersion;
            this.paused = paused;
            this.logMode = logMode;
            this.language = language;
            this.customCaptionsSpec = customCaptionsSpec;
            this.viewfinderIconsVisible = viewfinderIconsVisible;
            this.lastCustomTimerSec = lastCustomTimerSec;
            this.features = features;
            this.options = options;
            this.rcOverrides = rcOverrides;
            this.hasRcOverrides = hasRcOverrides;
            this.unsentVaultJson = unsentVaultJson;
            this.friendMutesJson = friendMutesJson;
            this.customCaptionTemplatesSpec = customCaptionTemplatesSpec;
            this.vipUids = vipUids;
            this.extras = extras;
        }

        public String summaryLine() {
            StringBuilder sb = new StringBuilder(96);
            sb.append(features.size()).append(LocketI18n.tr(" công tắc, ", " toggles, "))
                    .append(options.size()).append(LocketI18n.tr(" tùy chọn", " options"));
            if (!rcOverrides.isEmpty()) {
                sb.append(", ").append(rcOverrides.size()).append(LocketI18n.tr(" ghi đè RC", " RC overrides"));
            }
            if (unsentVaultJson != null) {
                sb.append(LocketI18n.tr(", kho tin thu hồi", ", unsent vault"));
            }
            if (friendMutesJson != null) {
                sb.append(LocketI18n.tr(", danh sách tắt tiếng", ", friend mutes"));
            }
            if (vipUids != null && !vipUids.isEmpty()) {
                sb.append(", ").append(vipUids.size()).append(" VIP");
            }
            return sb.toString();
        }
    }

    static boolean isSecurityExcludedFeature(LocketPatchFeature feature) {
        return feature == LocketPatchFeature.APP_CHAT_LOCK
                || feature == LocketPatchFeature.PANIC_PRIVACY_SHIELD
                || feature == LocketPatchFeature.BYPASS_SSL_PINNING;
    }

    static boolean isSecurityExcludedOption(LocketPatchOption option) {
        return option == LocketPatchOption.APP_LOCK_SCOPE
                || option == LocketPatchOption.APP_LOCK_TIMEOUT_SEC
                || option == LocketPatchOption.PANIC_REQUIRE_BIOMETRIC
                || option == LocketPatchOption.PANIC_SHAKE_TRIGGER
                || option == LocketPatchOption.PANIC_SHIELD_STYLE;
    }

    /** Builds a formatted JSON v1 backup from live settings, RC overrides, and optional unsent vault. */
    public static String exportBackupJson(Context context, boolean includeUnsentVault) {
        LocketPatchesSettings.init(context);
        Map<LocketPatchFeature, Boolean> features = new LinkedHashMap<>();
        for (LocketPatchFeature feature : LocketPatchFeature.values()) {
            if (feature.isToggleable() && !isSecurityExcludedFeature(feature)) {
                features.put(feature, Boolean.valueOf(LocketPatchesSettings.isEnabled(feature)));
            }
        }
        Map<LocketPatchOption, Object> options = new LinkedHashMap<>();
        for (LocketPatchOption option : LocketPatchOption.values()) {
            if (isSecurityExcludedOption(option)) {
                continue;
            }
            if (option.isNumeric()) {
                options.put(option, Integer.valueOf(LocketPatchesSettings.getOptionInt(option)));
            } else if (option.type == LocketPatchOption.Type.BOOL) {
                options.put(option, Boolean.valueOf(LocketPatchesSettings.getOptionBoolean(option)));
            } else {
                options.put(option, LocketPatchesSettings.getOptionString(option));
            }
        }
        Map<String, String> rcOverrides = LocketRemoteConfigStore.exportOverridesMap();
        String vaultJson = includeUnsentVault ? LocketUnsentStore.exportRawVaultJson() : null;
        LocketFriendMuteStore.init(context);
        String friendMutesJson = LocketFriendMuteStore.exportRawJson();
        LocketVipStore.init(context);
        java.util.List<String> vipList = new java.util.ArrayList<>(LocketVipStore.getVipUidsSnapshot());
        String templatesSpec = LocketCaptionTemplatesStore.serializeCustomTemplates(
                LocketCaptionTemplatesStore.getCustomTemplates());
        Map<String, String> extras = new LinkedHashMap<>();
        for (String key : BACKUP_EXTRA_KEYS) {
            String val = LocketPatchesSettings.getExtraString(key, "");
            if (val != null && !val.isEmpty()) {
                extras.put(key, val);
            }
        }
        return buildBackupJson(
                BuildConfig.BUNDLE_VERSION,
                formatIsoUtc(System.currentTimeMillis()),
                false,
                LocketPatchesSettings.getLogMode().id,
                LocketPatchesSettings.getLanguage().id,
                LocketPatchesSettings.getCustomCaptionsSpec(),
                LocketPatchesSettings.isViewfinderIconsVisible(),
                LocketPatchesSettings.getLastCustomTimerSec(),
                features,
                options,
                rcOverrides,
                vaultJson,
                friendMutesJson,
                templatesSpec,
                vipList,
                extras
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
                viewfinderIconsVisible,
                lastCustomTimerSec,
                features,
                options,
                rcOverrides,
                unsentVaultJson,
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
                viewfinderIconsVisible,
                lastCustomTimerSec,
                features,
                options,
                rcOverrides,
                unsentVaultJson,
                friendMutesJson
        );
    }

    /** Pure deterministic JSON v1 serializer including language, custom captions, unsent vault, and friend mutes. */
    public static String buildBackupJson(
            String bundleVersion,
            String exportedAtIso,
            boolean paused,
            String logMode,
            String language,
            String customCaptionsSpec,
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
                language,
                customCaptionsSpec,
                viewfinderIconsVisible,
                lastCustomTimerSec,
                features,
                options,
                rcOverrides,
                unsentVaultJson,
                friendMutesJson,
                null,
                null
        );
    }

    /** Full deterministic JSON v1 serializer including Wave 10–12 custom caption templates and VIP friend UIDs. */
    public static String buildBackupJson(
            String bundleVersion,
            String exportedAtIso,
            boolean paused,
            String logMode,
            String language,
            String customCaptionsSpec,
            boolean viewfinderIconsVisible,
            int lastCustomTimerSec,
            Map<LocketPatchFeature, Boolean> features,
            Map<LocketPatchOption, Object> options,
            Map<String, String> rcOverrides,
            String unsentVaultJson,
            String friendMutesJson,
            String customCaptionTemplatesSpec,
            java.util.List<String> vipUids
    ) {
        return buildBackupJson(
                bundleVersion,
                exportedAtIso,
                paused,
                logMode,
                language,
                customCaptionsSpec,
                viewfinderIconsVisible,
                lastCustomTimerSec,
                features,
                options,
                rcOverrides,
                unsentVaultJson,
                friendMutesJson,
                customCaptionTemplatesSpec,
                vipUids,
                null
        );
    }

    /** Full deterministic JSON v1 serializer including Studio auxiliary `lp_*` extras. */
    public static String buildBackupJson(
            String bundleVersion,
            String exportedAtIso,
            boolean paused,
            String logMode,
            String language,
            String customCaptionsSpec,
            boolean viewfinderIconsVisible,
            int lastCustomTimerSec,
            Map<LocketPatchFeature, Boolean> features,
            Map<LocketPatchOption, Object> options,
            Map<String, String> rcOverrides,
            String unsentVaultJson,
            String friendMutesJson,
            String customCaptionTemplatesSpec,
            java.util.List<String> vipUids,
            Map<String, String> extras
    ) {
        try {
            JSONObject root = new JSONObject();
            root.put("schemaVersion", SCHEMA_VERSION);
            root.put("bundleVersion", bundleVersion != null ? bundleVersion : "unknown");
            root.put("exportedAt", exportedAtIso != null ? exportedAtIso : "");

            JSONObject prefsObj = new JSONObject();
            prefsObj.put("paused", paused);
            prefsObj.put("logMode", logMode != null ? logMode : LocketPatchesLogger.LogMode.STANDARD.id);
            if (language != null && !language.isEmpty()) {
                prefsObj.put("language", language);
            }
            if (customCaptionsSpec != null && !customCaptionsSpec.trim().isEmpty()) {
                prefsObj.put("customCaptionsSpec", customCaptionsSpec.trim());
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
            if (friendMutesJson != null && !friendMutesJson.trim().isEmpty()) {
                try {
                    JSONObject friendMutesObj = new JSONObject(friendMutesJson.trim());
                    if (friendMutesObj.length() > 0) {
                        root.put("friendMutes", friendMutesObj);
                    }
                } catch (JSONException ignored) {
                    // Skip malformed friend-mutes snapshot during export.
                }
            }
            if (customCaptionTemplatesSpec != null && !customCaptionTemplatesSpec.trim().isEmpty()) {
                java.util.List<String> parsedTemplates = LocketCaptionTemplatesStore.parseCustomTemplates(customCaptionTemplatesSpec);
                if (!parsedTemplates.isEmpty()) {
                    org.json.JSONArray arr = new org.json.JSONArray();
                    for (String tpl : parsedTemplates) {
                        arr.put(tpl);
                    }
                    root.put("customCaptionTemplates", arr);
                }
            }
            if (vipUids != null && !vipUids.isEmpty()) {
                org.json.JSONArray arr = new org.json.JSONArray();
                for (String uid : vipUids) {
                    String clean = LocketVipStore.sanitizeVipUid(uid);
                    if (clean != null && arr.length() < LocketVipStore.MAX_VIP_UIDS) {
                        arr.put(clean);
                    }
                }
                if (arr.length() > 0) {
                    root.put("vipFriends", arr);
                }
            }
            if (extras != null && !extras.isEmpty()) {
                JSONObject extrasObj = new JSONObject();
                for (String key : BACKUP_EXTRA_KEYS) {
                    String val = extras.get(key);
                    if (val != null && !val.isEmpty()) {
                        extrasObj.put(key, val);
                    }
                }
                if (extrasObj.length() > 0) {
                    root.put("extras", extrasObj);
                }
            }
            return root.toString(2);
        } catch (JSONException ex) {
            throw new IllegalStateException("Failed serializing backup JSON: " + ex.getMessage(), ex);
        }
    }

    /**
     * Validates a raw backup JSON string and returns a sanitized {@link ImportPlan} without
     * mutating any persistent state. Throws {@link IllegalArgumentException} on invalid input.
     */
    public static ImportPlan parseBackupJson(String rawJson) {
        if (rawJson == null || rawJson.trim().isEmpty()) {
            throw new IllegalArgumentException("Backup file is empty.");
        }
        if (rawJson.length() > MAX_BACKUP_CHARS) {
            throw new IllegalArgumentException("Backup JSON exceeds maximum allowed size.");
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
        String bundleVersion = root.optString("bundleVersion", "unknown");

        Boolean paused = null;
        String logMode = null;
        String language = null;
        String customCaptionsSpec = null;
        Boolean viewfinderIconsVisible = null;
        Integer lastCustomTimerSec = null;
        JSONObject prefsObj = root.optJSONObject("prefs");
        if (prefsObj != null) {
            // Security boundary: ignore legacy "paused" field in backups so an import cannot toggle Master Pause or wipe prefs.
            if (prefsObj.has("logMode") && prefsObj.opt("logMode") instanceof String) {
                logMode = LocketPatchesLogger.LogMode.fromId(prefsObj.optString("logMode")).id;
            }
            if (prefsObj.has("language") && prefsObj.opt("language") instanceof String) {
                String rawLang = prefsObj.optString("language").trim();
                if (app.zaxor.aurora.AuroraI18n.isSupportedMode(rawLang)) {
                    language = app.zaxor.aurora.AuroraI18n.normalizeMode(rawLang);
                } else {
                    language = LocketI18n.Language.fromId(rawLang).id;
                }
            }
            if (prefsObj.has("customCaptionsSpec") && prefsObj.opt("customCaptionsSpec") instanceof String) {
                customCaptionsSpec = LocketCaptionPresets.serializeCustomCards(
                        LocketCaptionPresets.parseCustomCards(prefsObj.optString("customCaptionsSpec")));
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
                if (feature == null || !feature.isToggleable() || isSecurityExcludedFeature(feature)) {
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
                if (option == null || isSecurityExcludedOption(option)) {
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
        if (friendMutesObj != null && friendMutesObj.length() > 0) {
            friendMutesJson = friendMutesObj.toString();
        }

        String customCaptionTemplatesSpec = null;
        org.json.JSONArray tplArr = root.optJSONArray("customCaptionTemplates");
        if (tplArr != null) {
            java.util.List<String> parsed = new java.util.ArrayList<>();
            for (int i = 0; i < tplArr.length() && parsed.size() < LocketCaptionTemplatesStore.MAX_CUSTOM_TEMPLATES; i++) {
                Object rawItem = tplArr.opt(i);
                if (!(rawItem instanceof String)) continue;
                String clean = LocketCaptionTemplatesStore.sanitizeTemplate((String) rawItem);
                if (!clean.isEmpty() && !parsed.contains(clean)) {
                    parsed.add(clean);
                }
            }
            customCaptionTemplatesSpec = LocketCaptionTemplatesStore.serializeCustomTemplates(parsed);
        }

        java.util.List<String> vipUids = null;
        org.json.JSONArray vipArr = root.optJSONArray("vipFriends");
        if (vipArr != null) {
            vipUids = new java.util.ArrayList<>();
            for (int i = 0; i < vipArr.length() && vipUids.size() < LocketVipStore.MAX_VIP_UIDS; i++) {
                Object rawUid = vipArr.opt(i);
                if (!(rawUid instanceof String)) continue;
                String cleanUid = LocketVipStore.sanitizeVipUid((String) rawUid);
                if (cleanUid != null && !vipUids.contains(cleanUid)) {
                    vipUids.add(cleanUid);
                }
            }
        }

        Map<String, String> extras = null;
        JSONObject extrasObj = root.optJSONObject("extras");
        if (extrasObj != null) {
            extras = new LinkedHashMap<>();
            for (String key : BACKUP_EXTRA_KEYS) {
                Object rawExtra = extrasObj.opt(key);
                if (rawExtra instanceof String) {
                    String s = ((String) rawExtra).trim();
                    if (!s.isEmpty() && s.length() <= 512) {
                        extras.put(key, s);
                    }
                }
            }
        }

        if (features.isEmpty() && options.isEmpty() && !hasRcOverrides
                && prefsObj == null && unsentVaultJson == null && friendMutesJson == null
                && customCaptionTemplatesSpec == null && vipUids == null && extras == null) {
            throw new IllegalArgumentException("Backup contains no recognized Locket Patches settings.");
        }

        return new ImportPlan(
                version,
                bundleVersion,
                paused,
                logMode,
                language,
                customCaptionsSpec,
                viewfinderIconsVisible,
                lastCustomTimerSec,
                features,
                options,
                rcOverrides,
                hasRcOverrides,
                unsentVaultJson,
                friendMutesJson,
                customCaptionTemplatesSpec,
                vipUids,
                extras
        );
    }

    /** Atomically commits a validated {@link ImportPlan} and refreshes all live subsystems. */
    public static void applyImportPlan(Context context, ImportPlan plan) {
        if (context == null || plan == null) {
            throw new IllegalArgumentException("Missing context or import plan.");
        }
        LocketPatchesSettings.init(context);

        // 1. Atomic SharedPreferences replace for main settings ONLY when core prefs/features/options are present.
        //    Partial backups containing only vipFriends or customCaptionTemplates update those keys without wiping user settings.
        boolean hasCoreSettings = !plan.features.isEmpty() || !plan.options.isEmpty()
                || plan.logMode != null || plan.language != null
                || plan.customCaptionsSpec != null || plan.viewfinderIconsVisible != null
                || plan.lastCustomTimerSec != null;
        SharedPreferences prefs = LocketPatchesSettings.getSharedPreferencesForBackup();
        if (prefs != null && hasCoreSettings) {
            String preservedLang = prefs.getString(LocketPatchesSettings.KEY_LANGUAGE, null);
            String preservedCustomCaptions = prefs.getString(LocketPatchesSettings.KEY_CUSTOM_CAPTIONS_SPEC, null);
            String preservedTemplates = prefs.getString(LocketCaptionTemplatesStore.PREF_KEY_CUSTOM_TEMPLATES, null);
            boolean hadPaused = prefs.contains(LocketPatchesSettings.KEY_PAUSED);
            boolean preservedPaused = prefs.getBoolean(LocketPatchesSettings.KEY_PAUSED, false);
            boolean hadAppLock = prefs.contains(LocketPatchFeature.APP_CHAT_LOCK.prefKey);
            boolean preservedAppLock = prefs.getBoolean(LocketPatchFeature.APP_CHAT_LOCK.prefKey, false);
            boolean hadPanic = prefs.contains(LocketPatchFeature.PANIC_PRIVACY_SHIELD.prefKey);
            boolean preservedPanic = prefs.getBoolean(LocketPatchFeature.PANIC_PRIVACY_SHIELD.prefKey, false);
            boolean hadSslBypass = prefs.contains(LocketPatchFeature.BYPASS_SSL_PINNING.prefKey);
            boolean preservedSslBypass = prefs.getBoolean(LocketPatchFeature.BYPASS_SSL_PINNING.prefKey, false);
            Map<String, Object> preservedSecurityOptions = new LinkedHashMap<>();
            Map<String, ?> currentAll = prefs.getAll();
            for (LocketPatchOption opt : LocketPatchOption.values()) {
                if (isSecurityExcludedOption(opt) && currentAll != null && currentAll.containsKey(opt.prefKey)) {
                    Object existingOpt = currentAll.get(opt.prefKey);
                    if (existingOpt != null) {
                        preservedSecurityOptions.put(opt.prefKey, existingOpt);
                    }
                }
            }
            Map<String, String> preservedExtras = new LinkedHashMap<>();
            for (String key : BACKUP_EXTRA_KEYS) {
                String existing = prefs.getString(key, null);
                if (existing != null && !existing.isEmpty()) {
                    preservedExtras.put(key, existing);
                }
            }
            SharedPreferences.Editor editor = prefs.edit().clear();
            if (hadPaused) {
                editor.putBoolean(LocketPatchesSettings.KEY_PAUSED, preservedPaused);
            }
            if (hadAppLock) {
                editor.putBoolean(LocketPatchFeature.APP_CHAT_LOCK.prefKey, preservedAppLock);
            }
            if (hadPanic) {
                editor.putBoolean(LocketPatchFeature.PANIC_PRIVACY_SHIELD.prefKey, preservedPanic);
            }
            if (hadSslBypass) {
                editor.putBoolean(LocketPatchFeature.BYPASS_SSL_PINNING.prefKey, preservedSslBypass);
            }
            for (Map.Entry<String, Object> entry : preservedSecurityOptions.entrySet()) {
                Object val = entry.getValue();
                if (val instanceof Boolean) {
                    editor.putBoolean(entry.getKey(), (Boolean) val);
                } else if (val instanceof Integer) {
                    editor.putInt(entry.getKey(), (Integer) val);
                } else if (val instanceof String) {
                    editor.putString(entry.getKey(), (String) val);
                }
            }
            if (plan.logMode != null) {
                editor.putString(LocketPatchesSettings.KEY_LOG_MODE, plan.logMode);
            }
            if (plan.language != null) {
                editor.putString(LocketPatchesSettings.KEY_LANGUAGE, plan.language);
            } else if (preservedLang != null) {
                editor.putString(LocketPatchesSettings.KEY_LANGUAGE, preservedLang);
            }
            if (plan.customCaptionsSpec != null) {
                if (!plan.customCaptionsSpec.isEmpty()) {
                    editor.putString(LocketPatchesSettings.KEY_CUSTOM_CAPTIONS_SPEC, plan.customCaptionsSpec);
                }
            } else if (preservedCustomCaptions != null && !preservedCustomCaptions.isEmpty()) {
                editor.putString(LocketPatchesSettings.KEY_CUSTOM_CAPTIONS_SPEC, preservedCustomCaptions);
            }
            if (plan.customCaptionTemplatesSpec != null) {
                if (!plan.customCaptionTemplatesSpec.isEmpty()) {
                    editor.putString(LocketCaptionTemplatesStore.PREF_KEY_CUSTOM_TEMPLATES, plan.customCaptionTemplatesSpec);
                }
            } else if (preservedTemplates != null && !preservedTemplates.isEmpty()) {
                editor.putString(LocketCaptionTemplatesStore.PREF_KEY_CUSTOM_TEMPLATES, preservedTemplates);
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
            Map<String, String> extrasToWrite = plan.extras != null ? plan.extras : preservedExtras;
            for (Map.Entry<String, String> e : extrasToWrite.entrySet()) {
                if (e.getKey() != null && e.getValue() != null && !e.getValue().isEmpty()) {
                    editor.putString(e.getKey(), e.getValue());
                }
            }
            if (!editor.commit()) {
                throw new IllegalStateException("Failed committing restored SharedPreferences.");
            }
        } else if (prefs != null && (plan.customCaptionTemplatesSpec != null || plan.extras != null)) {
            SharedPreferences.Editor editor = prefs.edit();
            if (plan.customCaptionTemplatesSpec != null) {
                if (plan.customCaptionTemplatesSpec.isEmpty()) {
                    editor.remove(LocketCaptionTemplatesStore.PREF_KEY_CUSTOM_TEMPLATES);
                } else {
                    editor.putString(LocketCaptionTemplatesStore.PREF_KEY_CUSTOM_TEMPLATES, plan.customCaptionTemplatesSpec);
                }
            }
            if (plan.extras != null) {
                for (String key : BACKUP_EXTRA_KEYS) {
                    String val = plan.extras.get(key);
                    if (val != null && !val.isEmpty()) {
                        editor.putString(key, val);
                    } else {
                        editor.remove(key);
                    }
                }
            }
            editor.commit();
        }

        // 2. Atomic replace for Remote Config overrides (only when present in backup JSON).
        if (plan.hasRcOverrides) {
            LocketRemoteConfigStore.replaceAllOverrides(plan.rcOverrides);
        }

        // 3. Optional restore for Anti-unsend DM vault (immediately enforce retention limits).
        if (plan.unsentVaultJson != null) {
            LocketUnsentStore.importRawVaultJson(plan.unsentVaultJson);
            LocketUnsentStore.pruneNow();
        }

        // 4. Optional restore for per-friend feed & notification mutes and VIP auto-save list.
        if (plan.friendMutesJson != null) {
            LocketFriendMuteStore.importRawJson(context, plan.friendMutesJson);
        }
        if (plan.vipUids != null) {
            LocketVipStore.replaceVipUids(context, plan.vipUids);
        }

        // 5. Refresh all live subsystems and mark pending restart for JS-side options.
        Context appCtx = context.getApplicationContext();
        Context safeCtx = appCtx != null ? appCtx : context;
        LocketPatchesLogger.applyMode(LocketPatchesSettings.getLogMode());
        LocketPatchesEntry.applyWindowPreferences(LocketPatchesEntry.getCurrentActivity());
        LocketGridDrawable.refreshAll();
        LocketBridgeDispatcher.cancelTimerCountdown();
        LocketWidgetController.rescheduleNow(safeCtx);
        LocketCleanWidget.requestWidgetRefresh(safeCtx);
        LocketBridgeDispatcher.pushTimerConfigFromSettings();
        LocketAppLock.onSettingsChanged();
        LocketScreenFlash.resetCustomHexCache();
        LocketScreenFlash.restoreImmediate();
        LocketVideoHelper.clearVideoRgbMatrix();
        LocketCameraProController.applyCurrentExposureBiasLive();
        LocketCameraHardwarePro.applyLiveOpticalConfig();
        LocketCameraGestures.refreshRegistration();
        LocketPanicShield.refreshRegistration();
        if (!LocketPanicShield.isFeatureActive()) {
            LocketPanicShield.dismissPanicShield(LocketPatchesEntry.getCurrentActivity());
        }
        LocketPatchesEntry.refreshLauncherShortcuts(safeCtx);
        LocketBackdropTheme.refreshAttachedViews();
        LocketStreakGuard.scheduleNextDailyReminder(safeCtx);
        LocketPatchesSettings.markPendingRestart();
        LocketPatchesLogger.info("Backup", "Restored backup (" + plan.summaryLine() + ")");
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
