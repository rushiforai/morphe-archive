package app.patchlab.music.aidj;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * Centralized private preferences for PatchLab AI DJ Intelligence 2.0.
 * Default state: DISABLED until user enables; SMART frequency (3–6 tracks, min 12 min);
 * Voice Engine default: Gemini 3.8 Flash TTS + Charon + exact Style Instructions V4.1 Signature DJ.
 * Supports secret-free JSON configuration export & import.
 */
public final class DjSettings {
    private static final String PREFS_NAME = "patchlab_aidj_prefs";

    /**
     * Exact validated Style Instructions V4.1 Signature DJ (verbatim from user specification).
     */
    public static final String DEFAULT_STYLE_INSTRUCTIONS_V4_1 =
            "Speak like a charismatic music DJ who is genuinely enjoying the moment.\n\n" +
            "Use a warm, youthful, conversational voice in Latin American Spanish with a subtle Colombian accent.\n\n" +
            "Sound relaxed but enthusiastic, with a natural smile, playful confidence and genuine excitement about music.\n\n" +
            "Keep a dynamic conversational rhythm, with expressive intonation, natural pauses and spontaneous emphasis.\n\n" +
            "Occasionally introduce subtle vocal reactions, light chuckles and playful changes in tone when they feel natural.\n\n" +
            "Adapt your energy to the mood of the music while maintaining a recognizable and consistent personality.\n\n" +
            "Be entertaining, friendly and energetic without sounding exaggerated, theatrical or overly professional.\n\n" +
            "Make it feel like a real conversation between friends, not a scripted performance.";

    public enum Frequency {
        EVERY_TRACK("Cada canción (muy seguido)", 1, 15_000L),
        VERY_FREQUENT("Cada 2 canciones (~1 min · recomendado)", 2, 60_000L),
        FREQUENT("Cada 3 canciones (~2 min)", 3, 120_000L),
        MODERATE("Cada 4 canciones (~4 min)", 4, 240_000L),
        SMART("Inteligente (3–6 canciones · ~8 min)", 3, 480_000L),
        OCCASIONAL("Ocasional (~6 canciones · ~12 min)", 6, 720_000L),
        VERY_OCCASIONAL("Muy ocasional (~10 canciones)", 10, 1_200_000L),
        CUSTOM("Intervalo personalizado", 2, 120_000L),
        ON_DEMAND("Solo cuando yo toque Hablar", 999, Long.MAX_VALUE),
        SILENT("Silencio (solo curaduría musical)", 999, Long.MAX_VALUE);

        public final String labelEs;
        public final int defaultMinTracks;
        public final long defaultMinIntervalMs;

        Frequency(String labelEs, int defaultMinTracks, long defaultMinIntervalMs) {
            this.labelEs = labelEs;
            this.defaultMinTracks = defaultMinTracks;
            this.defaultMinIntervalMs = defaultMinIntervalMs;
        }

        public static Frequency fromName(String name) {
            if (name != null) {
                for (Frequency f : values()) {
                    if (f.name().equalsIgnoreCase(name)) return f;
                }
            }
            return VERY_FREQUENT;
        }
    }

    public enum MusicMode {
        SMART_MIX("Mezcla para ti"),
        DISCOVERY("Descubrir música"),
        MY_FAVORITES("Mis favoritas"),
        THROWBACK("Volver a escuchar"),
        MOOD_SESSION("Por ambiente"),
        SURPRISE_ME("Sorpréndeme"),
        FLOW_MIX("Canciones similares"),
        CUSTOM_AI_SESSION("Mezcla personalizada");

        public final String labelEs;
        MusicMode(String labelEs) { this.labelEs = labelEs; }

        public static MusicMode fromName(String n) {
            if (n != null) {
                for (MusicMode m : values()) if (m.name().equalsIgnoreCase(n)) return m;
            }
            return SMART_MIX;
        }
    }

    public enum Mood {
        AUTO("Automático"),
        PARTY("Fiesta"),
        RELAX("Relajación"),
        WORKOUT("Entrenamiento"),
        FOCUS("Concentración"),
        TRAVEL("Viaje"),
        NIGHT("Nocturno"),
        NOSTALGIA("Nostalgia"),
        CUSTOM("Personalizado");

        public final String labelEs;
        Mood(String labelEs) { this.labelEs = labelEs; }

        public static Mood fromName(String n) {
            if (n != null) {
                for (Mood m : values()) if (m.name().equalsIgnoreCase(n)) return m;
            }
            return AUTO;
        }
    }

    public enum TransitionMode {
        BETWEEN_TRACKS("Entre canciones"),
        DURING_TRANSITION("Durante transiciones"),
        SOFT_OVERLAY("Superposición suave (ducking)"),
        ON_DEMAND("Solo bajo solicitud manual");

        public final String labelEs;
        TransitionMode(String labelEs) { this.labelEs = labelEs; }

        public static TransitionMode fromName(String n) {
            if (n != null) {
                for (TransitionMode t : values()) if (t.name().equalsIgnoreCase(n)) return t;
            }
            return BETWEEN_TRACKS;
        }
    }

    public enum VoiceProvider {
        GOOGLE_GEMINI("Gemini con respaldo Deepgram"),
        ANDROID_LOCAL("Voz de Android · sin conexión"),
        OPENAI_COMPATIBLE_TTS("Endpoint de voz · OpenAI Audio Speech");

        public final String labelEs;
        VoiceProvider(String labelEs) { this.labelEs = labelEs; }

        public static VoiceProvider fromName(String n) {
            if (n != null) {
                for (VoiceProvider v : values()) if (v.name().equalsIgnoreCase(n)) return v;
            }
            return GOOGLE_GEMINI;
        }
    }

    public enum Language {
        AUTO("Automático"),
        ES("Español"),
        EN("Inglés");

        public final String labelEs;
        Language(String labelEs) { this.labelEs = labelEs; }

        public static Language fromName(String name) {
            if (name != null) {
                for (Language l : values()) if (l.name().equalsIgnoreCase(name)) return l;
            }
            return AUTO;
        }
    }

    public static final String DEFAULT_TTS_MODEL = "gemini-3.8-flash-tts";
    public static final String DEFAULT_VOICE = "Charon";
    public static final String DEFAULT_STYLE_PROFILE = "Signature_DJ_V4.1";

    private static volatile SharedPreferences prefs;

    private DjSettings() {}

    public static synchronized void init(Context ctx) {
        if (ctx == null) return;
        Context app = ctx.getApplicationContext();
        if (app == null) app = ctx;
        if (prefs == null) {
            prefs = app.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        }
    }

    private static boolean getBool(String k, boolean d) { return prefs != null ? prefs.getBoolean(k, d) : d; }
    private static int getInt(String k, int d) { return prefs != null ? prefs.getInt(k, d) : d; }
    private static long getLong(String k, long d) { return prefs != null ? prefs.getLong(k, d) : d; }
    private static String getStr(String k, String d) { return prefs != null ? prefs.getString(k, d) : d; }
    private static void putBool(String k, boolean v) { if (prefs != null) prefs.edit().putBoolean(k, v).apply(); }
    private static void putInt(String k, int v) { if (prefs != null) prefs.edit().putInt(k, v).apply(); }
    private static void putLong(String k, long v) { if (prefs != null) prefs.edit().putLong(k, v).apply(); }
    private static void putStr(String k, String v) { if (prefs != null) prefs.edit().putString(k, v == null ? "" : v).apply(); }

    // General & AI DJ
    public static boolean isEnabled() { return getBool("enabled", false); }
    public static void setEnabled(boolean v) { putBool("enabled", v); }

    public static boolean isShowPlayerButton() { return getBool("show_player_button", true); }
    public static void setShowPlayerButton(boolean v) { putBool("show_player_button", v); }
    public static int getPillPosX() { return getInt("pill_pos_x", -1); }
    public static void setPillPosX(int v) { putInt("pill_pos_x", v); }
    public static int getPillPosY() { return getInt("pill_pos_y", -1); }
    public static void setPillPosY(int v) { putInt("pill_pos_y", v); }

    public static boolean isMemoryEnabled() { return getBool("memory_enabled", true); }
    public static void setMemoryEnabled(boolean v) { putBool("memory_enabled", v); }

    public static boolean isShareProfileWithLlm() { return getBool("share_profile_llm", true); }
    public static void setShareProfileWithLlm(boolean v) { putBool("share_profile_llm", v); }

    public static boolean isAllowLocalTime() { return getBool("allow_local_time", true); }
    public static void setAllowLocalTime(boolean v) { putBool("allow_local_time", v); }

    public static boolean isAllowLocalHttp() { return getBool("allow_local_http", false); }
    public static void setAllowLocalHttp(boolean v) { putBool("allow_local_http", v); }

    public static boolean isAllowMidSongInterrupt() { return getBool("allow_mid_song_interrupt", false); }
    public static void setAllowMidSongInterrupt(boolean v) { putBool("allow_mid_song_interrupt", v); }

    public static boolean isAllowQueueAutomation() { return getBool("allow_queue_automation", true); }
    public static void setAllowQueueAutomation(boolean v) { putBool("allow_queue_automation", v); }

    public static String getListenerName() { return DjSecurity.sanitizeMetadata(getStr("listener_name", ""), 32); }
    public static void setListenerName(String n) { putStr("listener_name", DjSecurity.sanitizeMetadata(n, 32)); }

    public static Frequency getFrequency() { return Frequency.fromName(getStr("frequency", Frequency.VERY_FREQUENT.name())); }
    public static void setFrequency(Frequency f) { if (f != null) putStr("frequency", f.name()); }

    public static int getCustomIntervalMinutes() { return clamp(getInt("custom_interval_min", 3), 1, 60); }
    public static void setCustomIntervalMinutes(int m) { putInt("custom_interval_min", clamp(m, 1, 60)); }

    public static int getMaxSpeechSeconds() { return clamp(getInt("max_speech_sec", 15), 5, 25); }
    public static void setMaxSpeechSeconds(int s) { putInt("max_speech_sec", clamp(s, 5, 25)); }

    public static int getEnergyLevel() { return clamp(getInt("energy_level", 65), 10, 100); }
    public static void setEnergyLevel(int e) { putInt("energy_level", clamp(e, 10, 100)); }

    public static int getHumorLevel() { return clamp(getInt("humor_level", 50), 0, 100); }
    public static void setHumorLevel(int h) { putInt("humor_level", clamp(h, 0, 100)); }

    public static Language getLanguage() { return Language.fromName(getStr("language", Language.AUTO.name())); }
    public static void setLanguage(Language l) { if (l != null) putStr("language", l.name()); }

    public static TransitionMode getTransitionMode() { return TransitionMode.fromName(getStr("transition_mode", TransitionMode.BETWEEN_TRACKS.name())); }
    public static void setTransitionMode(TransitionMode t) { if (t != null) putStr("transition_mode", t.name()); }

    // Music Intelligence
    public static MusicMode getMusicMode() { return MusicMode.fromName(getStr("music_mode", MusicMode.SMART_MIX.name())); }
    public static void setMusicMode(MusicMode m) { if (m != null) putStr("music_mode", m.name()); }

    public static Mood getSessionMood() { return Mood.fromName(getStr("session_mood", Mood.AUTO.name())); }
    public static void setSessionMood(Mood m) { if (m != null) putStr("session_mood", m.name()); }

    public static String getCustomMoodLabel() { return DjSecurity.sanitizeMetadata(getStr("custom_mood_label", ""), 60); }
    public static void setCustomMoodLabel(String s) { putStr("custom_mood_label", DjSecurity.sanitizeMetadata(s, 60)); }

    public static String getCustomSessionPrompt() { return DjSecurity.sanitizeMetadata(getStr("custom_session_prompt", ""), 260); }
    public static void setCustomSessionPrompt(String s) { putStr("custom_session_prompt", DjSecurity.sanitizeMetadata(s, 260)); }

    public static int getDiscoveryPercent() { return clamp(getInt("discovery_pct", 30), 0, 100); }
    public static void setDiscoveryPercent(int pct) { putInt("discovery_pct", clamp(pct, 0, 100)); }

    public static int getDiversityPercent() { return clamp(getInt("diversity_pct", 60), 0, 100); }
    public static void setDiversityPercent(int pct) { putInt("diversity_pct", clamp(pct, 0, 100)); }

    // AI Brain Multi-provider
    public static LlmProviderConfig getBrainPrimaryConfig() {
        String raw = getStr("brain_primary_cfg", "");
        LlmProviderConfig saved = LlmProviderConfig.fromJson(raw);
        if (saved.isCustomBrainProtocol()) return saved;
        LlmProviderConfig custom = LlmProviderConfig.fromPreset(LlmProviderConfig.Preset.CUSTOM);
        custom.baseUrl = "";
        custom.endpointPath = "";
        custom.modelId = "";
        return custom;
    }

    public static void setBrainPrimaryConfig(LlmProviderConfig cfg) {
        if (cfg != null) putStr("brain_primary_cfg", cfg.toJson().toString());
    }

    public static boolean isBrainFallbackEnabled() { return getBool("brain_fallback_enabled", false); }
    public static void setBrainFallbackEnabled(boolean v) { putBool("brain_fallback_enabled", v); }

    public static LlmProviderConfig getBrainFallbackConfig() {
        String raw = getStr("brain_fallback_cfg", "");
        if (raw.isEmpty()) return LlmProviderConfig.fromPreset(LlmProviderConfig.Preset.OPENAI);
        return LlmProviderConfig.fromJson(raw);
    }

    public static void setBrainFallbackConfig(LlmProviderConfig cfg) {
        if (cfg != null) putStr("brain_fallback_cfg", cfg.toJson().toString());
    }

    public static String getCustomSystemPrompt() { return getStr("custom_system_prompt", ""); }
    public static void setCustomSystemPrompt(String p) { putStr("custom_system_prompt", p == null ? "" : p.trim()); }

    // Voice Engine
    public static VoiceProvider getVoiceProvider() { return VoiceProvider.fromName(getStr("voice_provider", VoiceProvider.GOOGLE_GEMINI.name())); }
    public static void setVoiceProvider(VoiceProvider p) { if (p != null) putStr("voice_provider", p.name()); }

    public static boolean isShareBrainKeyForVoice() { return getBool("share_brain_key_voice", true); }
    public static void setShareBrainKeyForVoice(boolean v) { putBool("share_brain_key_voice", v); }

    public static String getVoiceEndpoint() {
        String url = getStr("voice_endpoint", "");
        return DjSecurity.sameEndpointOrigin(url, GeminiTtsClient.INTERACTIONS_URL) ? "" : url;
    }
    public static void setVoiceEndpoint(String u) { putStr("voice_endpoint", u == null ? "" : u.trim()); }

    public static boolean isLocalVoiceFallbackEnabled() { return getBool("local_voice_fallback", true); }
    public static void setLocalVoiceFallbackEnabled(boolean enabled) { putBool("local_voice_fallback", enabled); }

    public static String getTtsModel() { return getStr("tts_model", DEFAULT_TTS_MODEL); }
    public static void setTtsModel(String m) { putStr("tts_model", (m == null || m.trim().isEmpty()) ? DEFAULT_TTS_MODEL : m.trim()); }

    public static String getVoiceName() { return getStr("voice_name", DEFAULT_VOICE); }
    public static void setVoiceName(String v) { putStr("voice_name", (v == null || v.trim().isEmpty()) ? DEFAULT_VOICE : v.trim()); }

    public static String getGeminiTtsModel() {
        return getStr("gemini_tts_model", getVoiceEndpoint().isEmpty() ? getTtsModel() : DEFAULT_TTS_MODEL);
    }

    public static void setGeminiTtsModel(String model) { putStr("gemini_tts_model", model); }

    public static String getGeminiVoiceName() {
        return getStr("gemini_voice_name", getVoiceEndpoint().isEmpty() ? getVoiceName() : DEFAULT_VOICE);
    }

    public static void setGeminiVoiceName(String voice) { putStr("gemini_voice_name", voice); }

    public static String getStyleProfile() { return getStr("style_profile", DEFAULT_STYLE_PROFILE); }

    public static String getStyleInstructionsV41() {
        String saved = getStr("style_instructions_v4_1", "");
        return saved.trim().isEmpty() ? DEFAULT_STYLE_INSTRUCTIONS_V4_1 : saved.trim();
    }

    public static void setStyleInstructionsV41(String text) {
        putStr("style_instructions_v4_1", text == null ? "" : text.trim());
    }

    public static void restoreDefaultVoiceConfig() {
        setVoiceProvider(VoiceProvider.GOOGLE_GEMINI);
        setVoiceEndpoint("");
        setTtsModel(DEFAULT_TTS_MODEL);
        setVoiceName(DEFAULT_VOICE);
        setGeminiTtsModel(DEFAULT_TTS_MODEL);
        setGeminiVoiceName(DEFAULT_VOICE);
        setStyleInstructionsV41(DEFAULT_STYLE_INSTRUCTIONS_V4_1);
        setMusicDuckPercent(25);
        setDuckFadeInMs(700);
        setDuckFadeOutMs(900);
        setDjVoicePercent(100);
    }

    // Audio Mixing
    public static int getMusicDuckPercent() { return clamp(getInt("music_duck_pct", 25), 10, 70); }
    public static float getMusicDuckLevel() { return getMusicDuckPercent() / 100.0f; }
    public static void setMusicDuckPercent(int pct) { putInt("music_duck_pct", clamp(pct, 10, 70)); }

    public static int getDuckFadeInMs() { return clamp(getInt("duck_fade_in_ms", 700), 150, 2500); }
    public static void setDuckFadeInMs(int ms) { putInt("duck_fade_in_ms", clamp(ms, 150, 2500)); }

    public static int getDuckFadeOutMs() { return clamp(getInt("duck_fade_out_ms", 900), 150, 3000); }
    public static void setDuckFadeOutMs(int ms) { putInt("duck_fade_out_ms", clamp(ms, 150, 3000)); }

    public static int getDjVoicePercent() { return clamp(getInt("dj_voice_pct", 100), 20, 100); }
    public static float getDjVoiceVolume() { return getDjVoicePercent() / 100.0f; }
    public static void setDjVoicePercent(int pct) { putInt("dj_voice_pct", clamp(pct, 20, 100)); }

    // Cache & Cost Budgets
    public static int getCacheMaxMb() { return clamp(getInt("cache_max_mb", 25), 5, 150); }
    public static void setCacheMaxMb(int mb) { putInt("cache_max_mb", clamp(mb, 5, 150)); }

    public static int getHourlyRequestLimit() { return clamp(getInt("hourly_req_limit", 30), 2, 150); }
    public static void setHourlyRequestLimit(int limit) { putInt("hourly_req_limit", clamp(limit, 2, 150)); }

    public static int getDailyRequestLimit() { return clamp(getInt("daily_req_limit", 150), 5, 1000); }
    public static void setDailyRequestLimit(int limit) { putInt("daily_req_limit", clamp(limit, 5, 1000)); }

    public static long getDailyTokenBudget() { return Math.max(10_000L, Math.min(2_000_000L, getLong("daily_tok_budget", 150_000L))); }
    public static void setDailyTokenBudget(long budget) { putLong("daily_tok_budget", Math.max(10_000L, Math.min(2_000_000L, budget))); }

    // Legacy daily counter kept compatible
    public static synchronized int getDailyRequestsUsed() { return ResourceCostManager.getDailyRequests(); }
    public static synchronized boolean consumeDailyRequestBudget() { return ResourceCostManager.canConsumeBrainRequest(); }

    public static void resetAllPreferences() {
        if (prefs != null) prefs.edit().clear().apply();
    }

    /**
     * Secret-free JSON export of all AI DJ 2.0 configuration (NEVER exports API keys).
     */
    public static String exportConfigWithoutSecrets() {
        JSONObject root = new JSONObject();
        try {
            root.put("schema", "patchlab_ai_dj_config_v2");
            root.put("exported_at", new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US).format(new Date()));
            root.put("listener_name", getListenerName());
            root.put("frequency", getFrequency().name());
            root.put("custom_interval_min", getCustomIntervalMinutes());
            root.put("max_speech_sec", getMaxSpeechSeconds());
            root.put("energy_level", getEnergyLevel());
            root.put("humor_level", getHumorLevel());
            root.put("language", getLanguage().name());
            root.put("transition_mode", getTransitionMode().name());
            root.put("music_mode", getMusicMode().name());
            root.put("session_mood", getSessionMood().name());
            root.put("discovery_pct", getDiscoveryPercent());
            root.put("diversity_pct", getDiversityPercent());
            JSONObject brain = getBrainPrimaryConfig().toJson();
            brain.remove("extraHeadersJson");
            root.put("brain_primary", brain);
            root.put("brain_fallback_enabled", isBrainFallbackEnabled());
            JSONObject fallback = getBrainFallbackConfig().toJson();
            fallback.remove("extraHeadersJson");
            root.put("brain_fallback", fallback);
            root.put("voice_provider", getVoiceProvider().name());
            root.put("local_voice_fallback", isLocalVoiceFallbackEnabled());
            root.put("voice_endpoint", getVoiceEndpoint());
            root.put("tts_model", getTtsModel());
            root.put("voice_name", getVoiceName());
            root.put("gemini_tts_model", getGeminiTtsModel());
            root.put("gemini_voice_name", getGeminiVoiceName());
            root.put("style_instructions_v4_1", getStyleInstructionsV41());
            root.put("music_duck_pct", getMusicDuckPercent());
            root.put("duck_fade_in_ms", getDuckFadeInMs());
            root.put("duck_fade_out_ms", getDuckFadeOutMs());
            root.put("dj_voice_pct", getDjVoicePercent());
            root.put("hourly_req_limit", getHourlyRequestLimit());
            root.put("daily_req_limit", getDailyRequestLimit());
            root.put("daily_tok_budget", getDailyTokenBudget());
            root.put("allow_local_http", isAllowLocalHttp());
            root.put("secrets_included", false);
        } catch (Throwable ignored) {}
        return DjSecurity.redactText(root.toString());
    }

    public static boolean importConfigWithoutSecrets(String json) {
        if (json == null || json.trim().isEmpty()) return false;
        try {
            JSONObject r = new JSONObject(json);
            if (!"patchlab_ai_dj_config_v2".equals(r.optString("schema"))) return false;
            JSONObject bp = r.optJSONObject("brain_primary");
            LlmProviderConfig importedBrain = bp != null ? LlmProviderConfig.fromJson(bp.toString()) : null;
            LlmProviderConfig existingBrain = getBrainPrimaryConfig();
            String importedVoiceEndpoint = r.optString("voice_endpoint", "");
            if (importedBrain != null && DjSecurity.hasSecret(DjSecurity.SLOT_BRAIN_PRIMARY_KEY)
                    && ((importedBrain.protocol == LlmProviderConfig.Protocol.ANTHROPIC_MESSAGES)
                            != (existingBrain.protocol == LlmProviderConfig.Protocol.ANTHROPIC_MESSAGES)
                    || !DjSecurity.sameEndpointOrigin(importedBrain.resolvedEndpointUrl(), existingBrain.resolvedEndpointUrl()))) {
                return false;
            }
            if (!importedVoiceEndpoint.isEmpty() && DjSecurity.hasSecret(DjSecurity.SLOT_CUSTOM_VOICE_KEY)
                    && !DjSecurity.sameEndpointOrigin(importedVoiceEndpoint, getVoiceEndpoint())) return false;
            setListenerName(r.optString("listener_name", ""));
            setFrequency(Frequency.fromName(r.optString("frequency")));
            setCustomIntervalMinutes(r.optInt("custom_interval_min", 12));
            setMaxSpeechSeconds(r.optInt("max_speech_sec", 15));
            setEnergyLevel(r.optInt("energy_level", 65));
            setHumorLevel(r.optInt("humor_level", 50));
            setLanguage(Language.fromName(r.optString("language")));
            setTransitionMode(TransitionMode.fromName(r.optString("transition_mode")));
            setMusicMode(MusicMode.fromName(r.optString("music_mode")));
            setSessionMood(Mood.fromName(r.optString("session_mood")));
            setDiscoveryPercent(r.optInt("discovery_pct", 30));
            setDiversityPercent(r.optInt("diversity_pct", 60));
            if (importedBrain != null) setBrainPrimaryConfig(importedBrain);
            setBrainFallbackEnabled(r.optBoolean("brain_fallback_enabled", false));
            JSONObject bf = r.optJSONObject("brain_fallback");
            if (bf != null) setBrainFallbackConfig(LlmProviderConfig.fromJson(bf.toString()));
            setVoiceProvider(VoiceProvider.fromName(r.optString("voice_provider")));
            if (r.has("voice_endpoint")) setVoiceEndpoint(importedVoiceEndpoint);
            setLocalVoiceFallbackEnabled(r.optBoolean("local_voice_fallback", true));
            setTtsModel(r.optString("tts_model", DEFAULT_TTS_MODEL));
            setVoiceName(r.optString("voice_name", DEFAULT_VOICE));
            setGeminiTtsModel(r.optString("gemini_tts_model",
                    getVoiceEndpoint().isEmpty() ? getTtsModel() : DEFAULT_TTS_MODEL));
            setGeminiVoiceName(r.optString("gemini_voice_name",
                    getVoiceEndpoint().isEmpty() ? getVoiceName() : DEFAULT_VOICE));
            if (!r.optString("style_instructions_v4_1", "").isEmpty()) setStyleInstructionsV41(r.optString("style_instructions_v4_1"));
            setMusicDuckPercent(r.optInt("music_duck_pct", 25));
            setDuckFadeInMs(r.optInt("duck_fade_in_ms", 700));
            setDuckFadeOutMs(r.optInt("duck_fade_out_ms", 900));
            setDjVoicePercent(r.optInt("dj_voice_pct", 100));
            setHourlyRequestLimit(r.optInt("hourly_req_limit", 12));
            setDailyRequestLimit(r.optInt("daily_req_limit", 60));
            setDailyTokenBudget(r.optLong("daily_tok_budget", 150_000L));
            setAllowLocalHttp(r.optBoolean("allow_local_http", false));
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static int clamp(int v, int min, int max) { return Math.max(min, Math.min(max, v)); }
}
