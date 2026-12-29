package dev.electroundead.gboardvoice;

import android.content.Context;
import android.content.SharedPreferences;
import org.json.JSONArray;
import org.json.JSONObject;
import java.util.ArrayList;
import java.util.List;

public final class VoiceSettings {
    public static final String PREFS_NAME = "gboard_voice_prefs";

    public static final String PROVIDER_GIGAAM_DEV = "gigaam_dev";
    public static final String PROVIDER_TINYASR = "tinyasr";
    public static final String PROVIDER_ELEVENLABS = "elevenlabs";
    public static final String PROVIDER_DEEPGRAM = "deepgram";
    public static final String PROVIDER_GROQ = "groq";
    public static final String PROVIDER_STOCK = "stock";

    public static final String VARIANT_DEFAULT = "default";
    public static final String VARIANT_10K = "10k";
    public static final String VARIANT_MULTI_V2_Q4 = "multi_v2_q4";
    public static final String VARIANT_MULTI_V2_Q8 = "multi_v2_q8";
    public static final String TINYASR_PACK_DEFAULT = "en-ru-uk";
    public static final String GIGAAM_MULTI_LANG_AUTO = "auto";

    public static final String DICTATION_MODE_MODAL = "modal";
    public static final String DICTATION_MODE_STREAM = "stream";

    public static final String INSERT_TARGET_EDITOR = "editor";
    public static final String INSERT_TARGET_MODAL = "modal";

    public static final String KEY_PROVIDER = "provider";
    public static final String KEY_MODEL_VARIANT = "model_variant";
    public static final String KEY_GIGAAM_MULTI_LANGUAGE = "gigaam_multi_language";
    public static final String KEY_TINYASR_PACK = "tinyasr_pack";
    public static final String KEY_TINYASR_LANGUAGE = "tinyasr_language";
    public static final String KEY_DICTATION_MODE = "dictation_mode";
    public static final String KEY_INSERT_TARGET = "dictation_insert_target";
    public static final String KEY_SHARED_FOLDER = "use_shared_folder";
    public static final String KEY_LANGUAGE = "language";
    public static final String KEY_THREADS = "threads";
    public static final String KEY_ELEVENLABS_KEY = "elevenlabs_api_key";
    public static final String KEY_DEEPGRAM_KEY = "deepgram_api_key";
    public static final String KEY_GROQ_KEY = "groq_api_key";
    public static final String KEY_SPACEBAR_VOICE = "spacebar_voice_enabled";
    public static final String KEY_SPACEBAR_HOLD = "spacebar_voice_hold_mode";
    public static final String KEY_HIDE_HEADER_MIC = "hide_header_mic";
    public static final String KEY_COPY_TO_CLIPBOARD = "copy_dictation_to_clipboard";
    public static final String KEY_SHOW_HISTORY_BUTTON = "show_history_quick_button";
    public static final String KEY_DICTATION_HISTORY = "dictation_history_json";
    public static final String KEY_IOS_EMOJI_ENABLED = "ios_emoji_enabled";
    public static final String KEY_IOS_SOUNDS_ENABLED = "ios_sounds_enabled";
    public static final String KEY_IOS_SOUNDS_VOLUME = "ios_sounds_volume";
    public static final String KEY_MIC_SENSITIVITY = "mic_sensitivity";
    private static final int MAX_HISTORY_ENTRIES = 100;

    public static final class HistoryEntry {
        public final long timestamp;
        public final String text;

        public HistoryEntry(long timestamp, String text) {
            this.timestamp = timestamp;
            this.text = text;
        }
    }

    private VoiceSettings() {}

    public static SharedPreferences prefs(Context ctx) {
        return ctx.getApplicationContext().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    public static String getProvider(Context ctx) {
        String configured = prefs(ctx).getString(KEY_PROVIDER, PROVIDER_GIGAAM_DEV);
        return VoiceFeatures.resolveEffectiveProvider(ctx, configured);
    }

    public static void setProvider(Context ctx, String provider) {
        prefs(ctx).edit().putString(KEY_PROVIDER, provider).apply();
    }

    public static String getModelVariant(Context ctx) {
        return prefs(ctx).getString(KEY_MODEL_VARIANT, VARIANT_DEFAULT);
    }

    public static void setModelVariant(Context ctx, String variant) {
        prefs(ctx).edit().putString(KEY_MODEL_VARIANT, variant).apply();
    }

    public static boolean isMultilingualVariant(String variant) {
        return VARIANT_MULTI_V2_Q4.equals(variant) || VARIANT_MULTI_V2_Q8.equals(variant);
    }

    public static String getGigaAmMultiLanguage(Context ctx) {
        return prefs(ctx).getString(KEY_GIGAAM_MULTI_LANGUAGE, GIGAAM_MULTI_LANG_AUTO);
    }

    public static void setGigaAmMultiLanguage(Context ctx, String lang) {
        String normalized = (lang == null || lang.trim().isEmpty()) ? GIGAAM_MULTI_LANG_AUTO : lang.trim();
        prefs(ctx).edit().putString(KEY_GIGAAM_MULTI_LANGUAGE, normalized).apply();
    }

    public static String getTinyAsrPack(Context ctx) {
        return prefs(ctx).getString(KEY_TINYASR_PACK, TINYASR_PACK_DEFAULT);
    }

    public static void setTinyAsrPack(Context ctx, String pack) {
        String normalized = (pack == null || pack.trim().isEmpty()) ? TINYASR_PACK_DEFAULT : pack.trim();
        prefs(ctx).edit().putString(KEY_TINYASR_PACK, normalized).apply();
    }

    public static String getTinyAsrLanguage(Context ctx) {
        return prefs(ctx).getString(KEY_TINYASR_LANGUAGE, "ru");
    }

    public static void setTinyAsrLanguage(Context ctx, String lang) {
        String normalized = (lang == null || lang.trim().isEmpty()) ? "ru" : lang.trim();
        prefs(ctx).edit().putString(KEY_TINYASR_LANGUAGE, normalized).apply();
    }

    public static String getDictationMode(Context ctx) {
        String mode = prefs(ctx).getString(KEY_DICTATION_MODE, DICTATION_MODE_MODAL);
        return DICTATION_MODE_STREAM.equals(mode) ? DICTATION_MODE_STREAM : DICTATION_MODE_MODAL;
    }

    public static void setDictationMode(Context ctx, String mode) {
        String normalized = DICTATION_MODE_STREAM.equals(mode) ? DICTATION_MODE_STREAM : DICTATION_MODE_MODAL;
        prefs(ctx).edit().putString(KEY_DICTATION_MODE, normalized).apply();
    }

    public static boolean isStreamMode(Context ctx) {
        return DICTATION_MODE_STREAM.equals(getDictationMode(ctx));
    }

    public static String getInsertTarget(Context ctx) {
        String target = prefs(ctx).getString(KEY_INSERT_TARGET, INSERT_TARGET_EDITOR);
        return INSERT_TARGET_MODAL.equals(target) ? INSERT_TARGET_MODAL : INSERT_TARGET_EDITOR;
    }

    public static void setInsertTarget(Context ctx, String target) {
        String normalized = INSERT_TARGET_MODAL.equals(target) ? INSERT_TARGET_MODAL : INSERT_TARGET_EDITOR;
        prefs(ctx).edit().putString(KEY_INSERT_TARGET, normalized).apply();
    }

    public static boolean isDirectEditorInsert(Context ctx) {
        return INSERT_TARGET_EDITOR.equals(getInsertTarget(ctx));
    }

    public static boolean isUseSharedFolder(Context ctx) {
        return prefs(ctx).getBoolean(KEY_SHARED_FOLDER, false);
    }

    public static void setUseSharedFolder(Context ctx, boolean enabled) {
        prefs(ctx).edit().putBoolean(KEY_SHARED_FOLDER, enabled).apply();
    }

    public static String getLanguage(Context ctx) {
        return prefs(ctx).getString(KEY_LANGUAGE, "ru");
    }

    public static void setLanguage(Context ctx, String lang) {
        prefs(ctx).edit().putString(KEY_LANGUAGE, lang).apply();
    }

    public static int getThreads(Context ctx) {
        int def = Math.max(2, Math.min(4, Runtime.getRuntime().availableProcessors() / 2));
        return prefs(ctx).getInt(KEY_THREADS, def);
    }

    public static void setThreads(Context ctx, int threads) {
        prefs(ctx).edit().putInt(KEY_THREADS, Math.max(1, Math.min(8, threads))).apply();
    }

    public static String getElevenLabsKey(Context ctx) {
        return prefs(ctx).getString(KEY_ELEVENLABS_KEY, "").trim();
    }

    public static void setElevenLabsKey(Context ctx, String key) {
        prefs(ctx).edit().putString(KEY_ELEVENLABS_KEY, key == null ? "" : key.trim()).apply();
    }

    public static String getDeepgramKey(Context ctx) {
        return prefs(ctx).getString(KEY_DEEPGRAM_KEY, "").trim();
    }

    public static void setDeepgramKey(Context ctx, String key) {
        prefs(ctx).edit().putString(KEY_DEEPGRAM_KEY, key == null ? "" : key.trim()).apply();
    }

    public static String getGroqKey(Context ctx) {
        return prefs(ctx).getString(KEY_GROQ_KEY, "").trim();
    }

    public static void setGroqKey(Context ctx, String key) {
        prefs(ctx).edit().putString(KEY_GROQ_KEY, key == null ? "" : key.trim()).apply();
    }

    public static boolean isSpacebarVoiceEnabled(Context ctx) {
        return prefs(ctx).getBoolean(KEY_SPACEBAR_VOICE, true);
    }

    public static void setSpacebarVoiceEnabled(Context ctx, boolean enabled) {
        prefs(ctx).edit().putBoolean(KEY_SPACEBAR_VOICE, enabled).apply();
    }

    public static boolean isSpacebarHoldMode(Context ctx) {
        return prefs(ctx).getBoolean(KEY_SPACEBAR_HOLD, true);
    }

    public static void setSpacebarHoldMode(Context ctx, boolean hold) {
        prefs(ctx).edit().putBoolean(KEY_SPACEBAR_HOLD, hold).apply();
    }

    public static boolean isHideHeaderMic(Context ctx) {
        return prefs(ctx).getBoolean(KEY_HIDE_HEADER_MIC, false);
    }

    public static void setHideHeaderMic(Context ctx, boolean hide) {
        prefs(ctx).edit().putBoolean(KEY_HIDE_HEADER_MIC, hide).apply();
    }

    public static boolean isCopyToClipboard(Context ctx) {
        return prefs(ctx).getBoolean(KEY_COPY_TO_CLIPBOARD, false);
    }

    public static void setCopyToClipboard(Context ctx, boolean enabled) {
        prefs(ctx).edit().putBoolean(KEY_COPY_TO_CLIPBOARD, enabled).apply();
    }

    public static boolean isShowHistoryButton(Context ctx) {
        return prefs(ctx).getBoolean(KEY_SHOW_HISTORY_BUTTON, true);
    }

    public static void setShowHistoryButton(Context ctx, boolean show) {
        prefs(ctx).edit().putBoolean(KEY_SHOW_HISTORY_BUTTON, show).apply();
    }

    public static synchronized void addHistoryEntry(Context ctx, String text) {
        if (ctx == null || text == null) return;
        String trimmed = text.trim();
        if (trimmed.isEmpty()) return;
        try {
            long now = System.currentTimeMillis();
            JSONArray existing = new JSONArray(prefs(ctx).getString(KEY_DICTATION_HISTORY, "[]"));
            if (existing.length() > 0) {
                JSONObject first = existing.optJSONObject(0);
                if (first != null
                        && trimmed.equals(first.optString("text", ""))
                        && (now - first.optLong("ts", 0L)) < 5000L) {
                    return;
                }
            }
            JSONArray next = new JSONArray();
            JSONObject item = new JSONObject();
            item.put("ts", now);
            item.put("text", trimmed);
            next.put(item);
            int limit = Math.min(existing.length(), MAX_HISTORY_ENTRIES - 1);
            for (int i = 0; i < limit; i++) {
                JSONObject prev = existing.optJSONObject(i);
                if (prev != null) next.put(prev);
            }
            prefs(ctx).edit().putString(KEY_DICTATION_HISTORY, next.toString()).apply();
        } catch (Throwable ignored) {}
    }

    public static synchronized List<HistoryEntry> getHistory(Context ctx) {
        List<HistoryEntry> out = new ArrayList<>();
        if (ctx == null) return out;
        try {
            JSONArray arr = new JSONArray(prefs(ctx).getString(KEY_DICTATION_HISTORY, "[]"));
            for (int i = 0; i < arr.length(); i++) {
                JSONObject obj = arr.optJSONObject(i);
                if (obj == null) continue;
                String text = obj.optString("text", "").trim();
                if (text.isEmpty()) continue;
                out.add(new HistoryEntry(obj.optLong("ts", 0L), text));
            }
        } catch (Throwable ignored) {}
        return out;
    }

    public static synchronized void clearHistory(Context ctx) {
        if (ctx == null) return;
        prefs(ctx).edit().remove(KEY_DICTATION_HISTORY).apply();
    }

    public static boolean isIosEmojiEnabled(Context ctx) {
        return prefs(ctx).getBoolean(KEY_IOS_EMOJI_ENABLED, true);
    }

    public static void setIosEmojiEnabled(Context ctx, boolean enabled) {
        prefs(ctx).edit().putBoolean(KEY_IOS_EMOJI_ENABLED, enabled).apply();
    }

    public static boolean isIosSoundsEnabled(Context ctx) {
        return prefs(ctx).getBoolean(KEY_IOS_SOUNDS_ENABLED, true);
    }

    public static void setIosSoundsEnabled(Context ctx, boolean enabled) {
        prefs(ctx).edit().putBoolean(KEY_IOS_SOUNDS_ENABLED, enabled).apply();
    }

    public static int getIosSoundsVolume(Context ctx) {
        return Math.max(0, Math.min(100, prefs(ctx).getInt(KEY_IOS_SOUNDS_VOLUME, 50)));
    }

    public static String getMicSensitivity(Context ctx) {
        String v = prefs(ctx).getString(KEY_MIC_SENSITIVITY, StreamSpeechGate.SENSITIVITY_AUTO);
        if (StreamSpeechGate.SENSITIVITY_HIGH.equals(v) || StreamSpeechGate.SENSITIVITY_LOW.equals(v)) {
            return v;
        }
        return StreamSpeechGate.SENSITIVITY_AUTO;
    }

    public static void setMicSensitivity(Context ctx, String sensitivity) {
        String clean = StreamSpeechGate.SENSITIVITY_HIGH.equals(sensitivity)
                || StreamSpeechGate.SENSITIVITY_LOW.equals(sensitivity)
                ? sensitivity
                : StreamSpeechGate.SENSITIVITY_AUTO;
        prefs(ctx).edit().putString(KEY_MIC_SENSITIVITY, clean).apply();
    }

    public static void setIosSoundsVolume(Context ctx, int volumePct) {
        prefs(ctx).edit().putInt(KEY_IOS_SOUNDS_VOLUME, Math.max(0, Math.min(100, volumePct))).apply();
    }

    public static boolean isInterceptEnabled(Context ctx) {
        return VoiceFeatures.hasVoiceCore(ctx) && !PROVIDER_STOCK.equals(getProvider(ctx));
    }
}