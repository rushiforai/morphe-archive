package app.patchlab.music.aidj;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * Centralized private preferences for PatchLab AI DJ Intelligence 3.0.
 * Default state: DISABLED until user enables; smooth studio DSP defaults (100% natural voice speed/pitch,
 * perceptual 24% ducking, smooth track transition cross-fades); supports Gemini TTS (2.5 / 3.1 / 3.8),
 * ElevenLabs (Flash v2.5 / Multilingual v2), Deepgram Aura-2 (with ES/EN code-switching),
 * OpenAI gpt-4o-mini-tts, and warm Android Neural TTS.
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
        EVERY_TRACK("Cada canción (muy activo)", "Every track (very active)", 1, 8_000L, 45_000L),
        VERY_FREQUENT("Cada 2 canciones (~1 min)", "Every 2 tracks (~1 min)", 2, 45_000L, 70_000L),
        FREQUENT("Cada 3 canciones (~2 min · recomendado)", "Every 3 tracks (~2 min · recommended)", 3, 95_000L, 105_000L),
        MODERATE("Cada 4 canciones (~4 min)", "Every 4 tracks (~4 min)", 4, 180_000L, 150_000L),
        SMART("Inteligente (3–5 canciones · ~5 min)", "Smart (3–5 tracks · ~5 min)", 3, 240_000L, 180_000L),
        OCCASIONAL("Ocasional (~6 canciones · ~10 min)", "Occasional (~6 tracks · ~10 min)", 6, 540_000L, 300_000L),
        VERY_OCCASIONAL("Muy ocasional (~10 canciones)", "Very occasional (~10 tracks)", 10, 900_000L, 480_000L),
        CUSTOM("Intervalo personalizado", "Custom interval", 1, 90_000L, 90_000L),
        ON_DEMAND("Solo cuando yo toque Hablar", "Only when I tap Speak", 999, Long.MAX_VALUE, Long.MAX_VALUE),
        SILENT("Silencio (desactivado)", "Silent (muted)", 999, Long.MAX_VALUE, Long.MAX_VALUE);

        public final String labelEs;
        public final String labelEn;
        public final int defaultMinTracks;
        public final long defaultMinIntervalMs;
        public final long defaultMidSongCooldownMs;

        Frequency(String labelEs, String labelEn, int defaultMinTracks, long defaultMinIntervalMs, long defaultMidSongCooldownMs) {
            this.labelEs = labelEs;
            this.labelEn = labelEn;
            this.defaultMinTracks = defaultMinTracks;
            this.defaultMinIntervalMs = defaultMinIntervalMs;
            this.defaultMidSongCooldownMs = defaultMidSongCooldownMs;
        }

        public String label() { return DjI18n.t(labelEs, labelEn); }

        public static Frequency fromName(String name) {
            if (name != null) {
                for (Frequency f : values()) {
                    if (f.name().equalsIgnoreCase(name)) return f;
                }
            }
            return FREQUENT;
        }
    }

    /** Controls how rarely (if ever) the DJ speaks the listener's name. */
    public enum NameFrequency {
        OFF("Nunca (no decir mi nombre)", "Never (skip my name)", 999_999, Long.MAX_VALUE),
        RARE("Muy raro (cada ~12 locuciones y 20 min · recomendado)", "Very rare (every ~12 remarks & 20 min · recommended)", 12, 20 * 60_000L),
        OCCASIONAL("Ocasional (cada ~7 locuciones y 12 min)", "Occasional (every ~7 remarks & 12 min)", 7, 12 * 60_000L);

        public final String labelEs;
        public final String labelEn;
        public final int minRemarksBetween;
        public final long minIntervalMs;

        NameFrequency(String labelEs, String labelEn, int minRemarksBetween, long minIntervalMs) {
            this.labelEs = labelEs;
            this.labelEn = labelEn;
            this.minRemarksBetween = minRemarksBetween;
            this.minIntervalMs = minIntervalMs;
        }

        public String label() { return DjI18n.t(labelEs, labelEn); }
        public String shortLabel() {
            switch (this) {
                case OFF: return DjI18n.t("Nunca", "Never");
                case OCCASIONAL: return DjI18n.t("Ocasional", "Occasional");
                case RARE:
                default: return DjI18n.t("Muy raro", "Very rare");
            }
        }

        public static NameFrequency fromName(String name) {
            if (name != null) {
                for (NameFrequency nf : values()) {
                    if (nf.name().equalsIgnoreCase(name)) return nf;
                }
            }
            return RARE;
        }
    }

    /** Distinct DJ host personalities shaping both LLM Brain scripts, local script pool, and voice direction. */
    public enum HostPersona {
        NATURAL("Natural / Pana", "Natural / Friend",
                "Natural, laid-back friend on the mic with genuine taste and zero radio clichés.",
                "Pana cercano y auténtico con buen oído musical, conversacional y cero clichés de locutor radial."),
        LATE_NIGHT("Cabina Nocturna", "Late-Night",
                "Intimate, unhurried late-night FM storyteller with warm poetic restraint.",
                "Locutor nocturno íntimo, sereno y reflexivo; frases suaves, sin afán y con calidez real."),
        CLUB_HOST("Club / Energía", "Club / Energy",
                "Crisp, rhythmic club host who lifts momentum in short punches without shouting.",
                "Anfitrión de club ágil y con pulso arriba; frases cortas, precisas y con energía sin gritar ni exagerar."),
        MELOMANO("Melómano / Curador", "Music Curator",
                "Observant music curator who notices real album, duration, streak, and style contrasts (never invents trivia).",
                "Melómano observador que nota contrastes reales de álbum, duración, rachas y estilos sin inventar datos."),
        WITTY("Con chispa / Humor", "Playful / Witty",
                "Dry, clever, relatable humor and light banter without cheesy jokes or forced catchphrases.",
                "Humor sutil, ingenioso y cotidiano; comentarios cómplices con chispa sin chistes flojos ni muletillas."),
        MINIMAL("Mínimo / Zen", "Minimal / Zen",
                "Ultra-brief, understated remarks that leave maximum room for the music.",
                "Intervenciones mínimas y discretas de una sola frase corta para dejar respirar la canción.");

        public final String labelEs;
        public final String labelEn;
        public final String promptEn;
        public final String promptEs;

        HostPersona(String labelEs, String labelEn, String promptEn, String promptEs) {
            this.labelEs = labelEs;
            this.labelEn = labelEn;
            this.promptEn = promptEn;
            this.promptEs = promptEs;
        }

        public String label() { return DjI18n.t(labelEs, labelEn); }
        public String shortLabel() {
            switch (this) {
                case LATE_NIGHT: return DjI18n.t("Nocturna", "Late-Night");
                case CLUB_HOST: return DjI18n.t("Club", "Club");
                case MELOMANO: return DjI18n.t("Melómano", "Curator");
                case WITTY: return DjI18n.t("Chispa", "Witty");
                case MINIMAL: return DjI18n.t("Minimal", "Minimal");
                case NATURAL:
                default: return DjI18n.t("Natural", "Natural");
            }
        }
        public String prompt(boolean spanish) { return spanish ? promptEs : promptEn; }

        public static HostPersona fromName(String name) {
            if (name != null) {
                for (HostPersona p : values()) {
                    if (p.name().equalsIgnoreCase(name)) return p;
                }
            }
            return NATURAL;
        }
    }

    public enum MusicMode {
        SMART_MIX("Mezcla para ti", "Mix for you"),
        DISCOVERY("Descubrir música", "Discover music"),
        MY_FAVORITES("Mis favoritas", "My favorites"),
        THROWBACK("Volver a escuchar", "Throwback"),
        MOOD_SESSION("Por ambiente", "By mood"),
        SURPRISE_ME("Sorpréndeme", "Surprise me"),
        FLOW_MIX("Canciones similares", "Similar songs"),
        CUSTOM_AI_SESSION("Mezcla personalizada", "Custom mix");

        public final String labelEs;
        public final String labelEn;
        MusicMode(String labelEs, String labelEn) { this.labelEs = labelEs; this.labelEn = labelEn; }
        public String label() { return DjI18n.t(labelEs, labelEn); }

        public static MusicMode fromName(String n) {
            if (n != null) {
                for (MusicMode m : values()) if (m.name().equalsIgnoreCase(n)) return m;
            }
            return SMART_MIX;
        }
    }

    public enum Mood {
        AUTO("Automático", "Auto"),
        PARTY("Fiesta", "Party"),
        RELAX("Relajación", "Relax"),
        WORKOUT("Entrenamiento", "Workout"),
        FOCUS("Concentración", "Focus"),
        TRAVEL("Viaje", "Travel"),
        NIGHT("Nocturno", "Night"),
        NOSTALGIA("Nostalgia", "Nostalgia"),
        CUSTOM("Personalizado", "Custom");

        public final String labelEs;
        public final String labelEn;
        Mood(String labelEs, String labelEn) { this.labelEs = labelEs; this.labelEn = labelEn; }
        public String label() { return DjI18n.t(labelEs, labelEn); }

        public static Mood fromName(String n) {
            if (n != null) {
                for (Mood m : values()) if (m.name().equalsIgnoreCase(n)) return m;
            }
            return AUTO;
        }
    }

    public enum TransitionMode {
        BETWEEN_TRACKS("Entre canciones", "Between tracks"),
        DURING_TRANSITION("Durante transiciones", "During transitions"),
        SOFT_OVERLAY("Superposición suave (ducking)", "Soft overlay (ducking)"),
        ON_DEMAND("Solo bajo solicitud manual", "Manual trigger only");

        public final String labelEs;
        public final String labelEn;
        TransitionMode(String labelEs, String labelEn) { this.labelEs = labelEs; this.labelEn = labelEn; }
        public String label() { return DjI18n.t(labelEs, labelEn); }

        public static TransitionMode fromName(String n) {
            if (n != null) {
                for (TransitionMode t : values()) if (t.name().equalsIgnoreCase(n)) return t;
            }
            return BETWEEN_TRACKS;
        }
    }

    public enum VoiceProvider {
        GOOGLE_GEMINI("Gemini TTS (expresiva · 2.5 / 3.1 Flash)", "Gemini TTS (expressive · 2.5 / 3.1 Flash)"),
        ELEVENLABS("ElevenLabs (hiperrealista · Flash v2.5 / Multilingual)", "ElevenLabs (hyper-realistic · Flash v2.5 / Multilingual)"),
        DEEPGRAM("Deepgram Aura-2 (baja latencia · ES/EN bilingüe)", "Deepgram Aura-2 (low latency · ES/EN bilingual)"),
        OPENAI_COMPATIBLE_TTS("OpenAI / TTS personalizado (gpt-4o-mini-tts)", "OpenAI / Custom TTS (gpt-4o-mini-tts)"),
        ANDROID_LOCAL("Voz de Android (Google Neural / sin conexión)", "Android Voice (Google Neural / offline)");

        public final String labelEs;
        public final String labelEn;
        VoiceProvider(String labelEs, String labelEn) { this.labelEs = labelEs; this.labelEn = labelEn; }
        public String label() { return DjI18n.t(labelEs, labelEn); }

        public static VoiceProvider fromName(String n) {
            if (n != null) {
                for (VoiceProvider v : values()) if (v.name().equalsIgnoreCase(n)) return v;
            }
            return GOOGLE_GEMINI;
        }
    }

    public static final class VoiceOption {
        public final String id;
        public final String labelEs;
        public final String labelEn;

        public VoiceOption(String id, String labelEs, String labelEn) {
            this.id = id;
            this.labelEs = labelEs;
            this.labelEn = labelEn;
        }

        public String label() { return DjI18n.t(labelEs, labelEn); }
    }

    public static final class DeepgramVoiceOption {
        public final String modelId;
        public final String labelEs;
        public final String labelEn;
        public final String lang;

        public DeepgramVoiceOption(String modelId, String labelEs, String labelEn, String lang) {
            this.modelId = modelId;
            this.labelEs = labelEs;
            this.labelEn = labelEn;
            this.lang = lang;
        }

        public String label() { return DjI18n.t(labelEs, labelEn); }
    }

    public enum InterventionStyle {
        RADIO_FM("Cabina Radio FM (barrido suave + mic estudio · recomendado)", "FM Radio Booth (soft sweep + studio mic · recommended)"),
        CLUB_DROP("Club / Fiesta (riser filtrado + sub-drop limpio)", "Club / Party (filtered riser + clean sub-drop)"),
        VINTAGE_RADIO("Vinilo / Radio Retro (calidez analógica suave)", "Vinyl / Retro Radio (soft analog warmth)"),
        CLEAN_DUCK("Cabina limpia (solo voz de estudio + ducking)", "Clean Booth (studio voice + ducking only)");

        public final String labelEs;
        public final String labelEn;
        InterventionStyle(String labelEs, String labelEn) { this.labelEs = labelEs; this.labelEn = labelEn; }
        public String label() { return DjI18n.t(labelEs, labelEn); }

        public static InterventionStyle fromName(String n) {
            if (n != null) {
                for (InterventionStyle s : values()) if (s.name().equalsIgnoreCase(n)) return s;
            }
            return RADIO_FM;
        }
    }

    public static final VoiceOption[] GEMINI_VOICES = new VoiceOption[] {
            new VoiceOption("Charon", "Charon (cálida, cercana · clásica DJ)", "Charon (warm, friendly · classic DJ)"),
            new VoiceOption("Puck", "Puck (alegre, juvenil y dinámica · recomendada)", "Puck (upbeat, youthful & dynamic · recommended)"),
            new VoiceOption("Fenrir", "Fenrir (enérgica, expresiva · fiesta / club)", "Fenrir (energetic, expressive · party / club)"),
            new VoiceOption("Aoede", "Aoede (melódica, fresca y fluida)", "Aoede (melodic, fresh & smooth)"),
            new VoiceOption("Zephyr", "Zephyr (brillante, ágil y moderna)", "Zephyr (bright, agile & modern)"),
            new VoiceOption("Kore", "Kore (firme, clara y segura)", "Kore (firm, clear & confident)"),
            new VoiceOption("Orus", "Orus (grave, locutor profesional)", "Orus (deep, pro radio host)"),
            new VoiceOption("Leda", "Leda (suave, relajada · noche / chill)", "Leda (soft, relaxed · night / chill)"),
            new VoiceOption("Enceladus", "Enceladus (íntima, nocturna)", "Enceladus (intimate, late-night)")
    };

    public static final VoiceOption[] GEMINI_TTS_MODELS = new VoiceOption[] {
            new VoiceOption("gemini-2.5-flash-preview-tts", "Gemini 2.5 Flash TTS (recomendado · compatible)", "Gemini 2.5 Flash TTS (recommended · compatible)"),
            new VoiceOption("gemini-2.5-pro-preview-tts", "Gemini 2.5 Pro TTS (máxima naturalidad)", "Gemini 2.5 Pro TTS (maximum naturalness)"),
            new VoiceOption("gemini-3.1-flash-tts", "Gemini 3.1 Flash TTS (nueva generación)", "Gemini 3.1 Flash TTS (next-gen)"),
            new VoiceOption("gemini-3.8-flash-tts", "Gemini 3.8 Flash TTS (Interactions)", "Gemini 3.8 Flash TTS (Interactions)")
    };

    public static final VoiceOption[] ELEVENLABS_VOICES = new VoiceOption[] {
            new VoiceOption("JBFqnCBsd6RMkjVDRZzb", "George (locutor cálido · multilingüe · recomendado)", "George (warm host · multilingual · recommended)"),
            new VoiceOption("pFZP5JQG7iQjIQuC4Bku", "Lily (aterciopelada, expresiva · multilingüe)", "Lily (velvety, expressive · multilingual)"),
            new VoiceOption("TX3LPaxmHKxFdv7VOQHJ", "Liam (joven, enérgico y cercano)", "Liam (young, energetic & friendly)"),
            new VoiceOption("EXAVITQu4vr4xnSDxMaL", "Sarah (suave, moderna y natural)", "Sarah (soft, modern & natural)"),
            new VoiceOption("cgSgspJ2msm6clMCkdW9", "Jessica (alegre, conversacional)", "Jessica (cheerful, conversational)"),
            new VoiceOption("nPczCjzI2devNBz1zQrb", "Brian (grave, estilo cabina nocturna)", "Brian (deep, late-night booth style)"),
            new VoiceOption("CwhRBWXzGAHq8TQ4Fs17", "Roger (carismático y relajado)", "Roger (charismatic & laid-back)")
    };

    public static final VoiceOption[] ELEVENLABS_MODELS = new VoiceOption[] {
            new VoiceOption("eleven_flash_v2_5", "Flash v2.5 (ultra rápida ~75ms · 32 idiomas)", "Flash v2.5 (ultra fast ~75ms · 32 languages)"),
            new VoiceOption("eleven_multilingual_v2", "Multilingual v2 (máxima emoción y realismo)", "Multilingual v2 (maximum emotion & realism)"),
            new VoiceOption("eleven_turbo_v2_5", "Turbo v2.5 (balance velocidad / calidad)", "Turbo v2.5 (speed / quality balance)")
    };

    public static final VoiceOption[] OPENAI_VOICES = new VoiceOption[] {
            new VoiceOption("coral", "Coral (cálida y expresiva · recomendada)", "Coral (warm & expressive · recommended)"),
            new VoiceOption("ash", "Ash (ágil, moderna y directa)", "Ash (agile, modern & direct)"),
            new VoiceOption("ballad", "Ballad (suave y melódica)", "Ballad (soft & melodic)"),
            new VoiceOption("verse", "Verse (carismática y versátil)", "Verse (charismatic & versatile)"),
            new VoiceOption("sage", "Sage (tranquila y clara)", "Sage (calm & clear)"),
            new VoiceOption("nova", "Nova (juvenil y brillante)", "Nova (youthful & bright)"),
            new VoiceOption("onyx", "Onyx (grave, locutor)", "Onyx (deep, radio host)"),
            new VoiceOption("alloy", "Alloy (neutra y equilibrada)", "Alloy (neutral & balanced)")
    };

    public static final DeepgramVoiceOption[] DEEPGRAM_VOICES_ES = new DeepgramVoiceOption[] {
            new DeepgramVoiceOption("aura-2-celeste-es", "Celeste (ES · colombiana, cálida · recomendada)", "Celeste (ES · Colombian, warm · recommended)", "es"),
            new DeepgramVoiceOption("aura-2-aquila-es", "Aquila (ES/EN bilingüe · energética · code-switch)", "Aquila (ES/EN bilingual · energetic · code-switch)", "es"),
            new DeepgramVoiceOption("aura-2-javier-es", "Javier (ES/EN · ágil y carismático)", "Javier (ES/EN · agile & charismatic)", "es"),
            new DeepgramVoiceOption("aura-2-diana-es", "Diana (ES/EN bilingüe · fluida y natural)", "Diana (ES/EN bilingual · fluid & natural)", "es"),
            new DeepgramVoiceOption("aura-2-carina-es", "Carina (ES/EN · dinámica y alegre)", "Carina (ES/EN · dynamic & upbeat)", "es"),
            new DeepgramVoiceOption("aura-2-estrella-es", "Estrella (ES · mexicana, cálida)", "Estrella (ES · Mexican, warm)", "es"),
            new DeepgramVoiceOption("aura-2-alvaro-es", "Álvaro (ES · expresiva, locutor)", "Álvaro (ES · expressive, radio host)", "es"),
            new DeepgramVoiceOption("aura-2-selena-es", "Selena (ES/EN · joven y fresca)", "Selena (ES/EN · youthful & fresh)", "es"),
            new DeepgramVoiceOption("aura-2-nestor-es", "Néstor (ES · calmada, nocturna)", "Néstor (ES · calm, late-night)", "es"),
            new DeepgramVoiceOption("aura-2-sirio-es", "Sirio (ES · grave y serena)", "Sirio (ES · deep & serene)", "es")
    };

    public static final DeepgramVoiceOption[] DEEPGRAM_VOICES_EN = new DeepgramVoiceOption[] {
            new DeepgramVoiceOption("aura-2-orion-en", "Orion (EN · locutor cálido)", "Orion (EN · warm radio host)", "en"),
            new DeepgramVoiceOption("aura-2-thalia-en", "Thalia (EN · clara y expresiva)", "Thalia (EN · clear & expressive)", "en"),
            new DeepgramVoiceOption("aura-2-apollo-en", "Apollo (EN · relajada y fluida)", "Apollo (EN · laid-back & smooth)", "en"),
            new DeepgramVoiceOption("aura-2-luna-en", "Luna (EN · suave y amigable)", "Luna (EN · soft & friendly)", "en")
    };

    public enum Language {
        AUTO("Automático", "Automatic"),
        ES("Español", "Spanish"),
        EN("Inglés", "English");

        public final String labelEs;
        public final String labelEn;
        Language(String labelEs, String labelEn) { this.labelEs = labelEs; this.labelEn = labelEn; }
        public String label() { return DjI18n.t(labelEs, labelEn); }

        public static Language fromName(String name) {
            if (name != null) {
                for (Language l : values()) if (l.name().equalsIgnoreCase(name)) return l;
            }
            return AUTO;
        }
    }

    public static final String DEFAULT_TTS_MODEL = "gemini-2.5-flash-preview-tts";
    public static final String DEFAULT_VOICE = "Charon";
    public static final String DEFAULT_ELEVENLABS_VOICE = "JBFqnCBsd6RMkjVDRZzb";
    public static final String DEFAULT_ELEVENLABS_MODEL = "eleven_flash_v2_5";
    public static final String DEFAULT_OPENAI_TTS_ENDPOINT = "https://api.openai.com/v1/audio/speech";
    public static final String DEFAULT_OPENAI_TTS_MODEL = "gpt-4o-mini-tts";
    public static final String DEFAULT_OPENAI_VOICE = "coral";
    public static final String DEFAULT_DEEPGRAM_VOICE_ES = "aura-2-celeste-es";
    public static final String DEFAULT_DEEPGRAM_VOICE_EN = "aura-2-orion-en";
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
        DjI18n.init(app);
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
    public static boolean isLongPressSpeakEnabled() { return getBool("long_press_speak_enabled", true); }
    public static void setLongPressSpeakEnabled(boolean v) { putBool("long_press_speak_enabled", v); }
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

    public static boolean isAllowMidSongInterrupt() { return getBool("allow_mid_song_interrupt", true); }
    public static void setAllowMidSongInterrupt(boolean v) { putBool("allow_mid_song_interrupt", v); }

    public static boolean isAllowQueueAutomation() { return getBool("allow_queue_automation", false); }
    public static void setAllowQueueAutomation(boolean v) { putBool("allow_queue_automation", v); }

    public static String getListenerName() { return DjSecurity.sanitizeMetadata(getStr("listener_name", ""), 32); }
    public static void setListenerName(String n) { putStr("listener_name", DjSecurity.sanitizeMetadata(n, 32)); }

    public static NameFrequency getNameFrequency() { return NameFrequency.fromName(getStr("name_frequency", NameFrequency.RARE.name())); }
    public static void setNameFrequency(NameFrequency nf) { if (nf != null) putStr("name_frequency", nf.name()); }

    public static long getLastNameMentionMs() { return Math.max(0L, getLong("last_name_mention_ms", 0L)); }
    public static void setLastNameMentionMs(long ms) { putLong("last_name_mention_ms", Math.max(0L, ms)); }

    public static HostPersona getHostPersona() { return HostPersona.fromName(getStr("host_persona", HostPersona.NATURAL.name())); }
    public static void setHostPersona(HostPersona p) { if (p != null) putStr("host_persona", p.name()); }

    public static boolean isShowSegmentsEnabled() { return getBool("show_segments_enabled", true); }
    public static void setShowSegmentsEnabled(boolean v) { putBool("show_segments_enabled", v); }

    public static Frequency getFrequency() { return Frequency.fromName(getStr("frequency", Frequency.FREQUENT.name())); }
    public static void setFrequency(Frequency f) { if (f != null) putStr("frequency", f.name()); }

    public static int getCustomIntervalMinutes() { return clamp(getInt("custom_interval_min", 2), 1, 60); }
    public static void setCustomIntervalMinutes(int m) { putInt("custom_interval_min", clamp(m, 1, 60)); }

    public static int getMaxSpeechSeconds() { return clamp(getInt("max_speech_sec", 9), 4, 20); }
    public static void setMaxSpeechSeconds(int s) { putInt("max_speech_sec", clamp(s, 4, 20)); }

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

    // AI Brain Multi-provider (preserves ALL saved protocols: OpenAI, OpenRouter, Claude, Gemini, Custom)
    public static LlmProviderConfig getBrainPrimaryConfig() {
        String raw = getStr("brain_primary_cfg", "");
        if (raw != null && !raw.trim().isEmpty()) {
            return LlmProviderConfig.fromJson(raw);
        }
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

    public static boolean isCloudVoiceFallbackEnabled() { return getBool("cloud_voice_fallback", true); }
    public static void setCloudVoiceFallbackEnabled(boolean enabled) { putBool("cloud_voice_fallback", enabled); }

    public static String getDeepgramVoiceEs() {
        String v = getStr("deepgram_voice_es", DEFAULT_DEEPGRAM_VOICE_ES);
        return (v == null || v.trim().isEmpty()) ? DEFAULT_DEEPGRAM_VOICE_ES : v.trim();
    }
    public static void setDeepgramVoiceEs(String v) {
        putStr("deepgram_voice_es", (v == null || v.trim().isEmpty()) ? DEFAULT_DEEPGRAM_VOICE_ES : v.trim());
    }

    public static String getDeepgramVoiceEn() {
        String v = getStr("deepgram_voice_en", DEFAULT_DEEPGRAM_VOICE_EN);
        return (v == null || v.trim().isEmpty()) ? DEFAULT_DEEPGRAM_VOICE_EN : v.trim();
    }
    public static void setDeepgramVoiceEn(String v) {
        putStr("deepgram_voice_en", (v == null || v.trim().isEmpty()) ? DEFAULT_DEEPGRAM_VOICE_EN : v.trim());
    }

    public static String getDeepgramVoiceForLanguage(String lang) {
        boolean en = lang != null && lang.toLowerCase(Locale.ROOT).startsWith("en");
        return en ? getDeepgramVoiceEn() : getDeepgramVoiceEs();
    }

    // ElevenLabs Voice Engine
    public static String getElevenLabsVoiceId() {
        String v = getStr("elevenlabs_voice_id", DEFAULT_ELEVENLABS_VOICE);
        return (v == null || v.trim().isEmpty()) ? DEFAULT_ELEVENLABS_VOICE : v.trim();
    }
    public static void setElevenLabsVoiceId(String id) {
        putStr("elevenlabs_voice_id", (id == null || id.trim().isEmpty()) ? DEFAULT_ELEVENLABS_VOICE : id.trim());
    }

    public static String getElevenLabsModelId() {
        String m = getStr("elevenlabs_model_id", DEFAULT_ELEVENLABS_MODEL);
        return (m == null || m.trim().isEmpty()) ? DEFAULT_ELEVENLABS_MODEL : m.trim();
    }
    public static void setElevenLabsModelId(String model) {
        putStr("elevenlabs_model_id", (model == null || model.trim().isEmpty()) ? DEFAULT_ELEVENLABS_MODEL : model.trim());
    }

    public static int getElevenLabsStabilityPercent() { return clamp(getInt("elevenlabs_stability_pct", 48), 20, 90); }
    public static void setElevenLabsStabilityPercent(int pct) { putInt("elevenlabs_stability_pct", clamp(pct, 20, 90)); }

    public static int getElevenLabsStylePercent() { return clamp(getInt("elevenlabs_style_pct", 35), 0, 85); }
    public static void setElevenLabsStylePercent(int pct) { putInt("elevenlabs_style_pct", clamp(pct, 0, 85)); }

    public static String getTtsModel() { return getStr("tts_model", DEFAULT_OPENAI_TTS_MODEL); }
    public static void setTtsModel(String m) { putStr("tts_model", (m == null || m.trim().isEmpty()) ? DEFAULT_OPENAI_TTS_MODEL : m.trim()); }

    public static String getVoiceName() { return getStr("voice_name", DEFAULT_OPENAI_VOICE); }
    public static void setVoiceName(String v) { putStr("voice_name", (v == null || v.trim().isEmpty()) ? DEFAULT_OPENAI_VOICE : v.trim()); }

    public static String getGeminiTtsModel() {
        String saved = getStr("gemini_tts_model", "");
        if (saved != null && !saved.trim().isEmpty()) return saved.trim();
        return DEFAULT_TTS_MODEL;
    }

    public static void setGeminiTtsModel(String model) {
        putStr("gemini_tts_model", (model == null || model.trim().isEmpty()) ? DEFAULT_TTS_MODEL : model.trim());
    }

    public static String getGeminiVoiceName() {
        String saved = getStr("gemini_voice_name", "");
        if (saved != null && !saved.trim().isEmpty()) return saved.trim();
        return DEFAULT_VOICE;
    }

    public static void setGeminiVoiceName(String voice) {
        putStr("gemini_voice_name", (voice == null || voice.trim().isEmpty()) ? DEFAULT_VOICE : voice.trim());
    }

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
        setTtsModel(DEFAULT_OPENAI_TTS_MODEL);
        setVoiceName(DEFAULT_OPENAI_VOICE);
        setGeminiTtsModel(DEFAULT_TTS_MODEL);
        setGeminiVoiceName(DEFAULT_VOICE);
        setElevenLabsVoiceId(DEFAULT_ELEVENLABS_VOICE);
        setElevenLabsModelId(DEFAULT_ELEVENLABS_MODEL);
        setDeepgramVoiceEs(DEFAULT_DEEPGRAM_VOICE_ES);
        setDeepgramVoiceEn(DEFAULT_DEEPGRAM_VOICE_EN);
        setStyleInstructionsV41(DEFAULT_STYLE_INSTRUCTIONS_V4_1);
        setMusicDuckPercent(24);
        setDuckFadeInMs(550);
        setDuckFadeOutMs(800);
        setDjVoicePercent(100);
        setVoiceSpeedPercent(100);
        setVoicePitchPercent(100);
        setSmoothTrackFadesEnabled(true);
    }

    // Audio Mixing
    public static int getMusicDuckPercent() { return clamp(getInt("music_duck_pct", 24), 10, 70); }
    public static float getMusicDuckLevel() { return getMusicDuckPercent() / 100.0f; }
    public static void setMusicDuckPercent(int pct) { putInt("music_duck_pct", clamp(pct, 10, 70)); }

    public static int getDuckFadeInMs() { return clamp(getInt("duck_fade_in_ms", 550), 150, 2500); }
    public static void setDuckFadeInMs(int ms) { putInt("duck_fade_in_ms", clamp(ms, 150, 2500)); }

    public static int getDuckFadeOutMs() { return clamp(getInt("duck_fade_out_ms", 800), 150, 3000); }
    public static void setDuckFadeOutMs(int ms) { putInt("duck_fade_out_ms", clamp(ms, 150, 3000)); }

    public static int getDjVoicePercent() { return clamp(getInt("dj_voice_pct", 100), 20, 100); }
    public static float getDjVoiceVolume() { return getDjVoicePercent() / 100.0f; }
    public static void setDjVoicePercent(int pct) { putInt("dj_voice_pct", clamp(pct, 20, 100)); }

    /** Defaults to 100% (natural cadence without WSOLA time-stretching artifacts). */
    public static int getVoiceSpeedPercent() { return clamp(getInt("voice_speed_pct", 100), 85, 130); }
    public static float getVoiceSpeed() { return getVoiceSpeedPercent() / 100.0f; }
    public static void setVoiceSpeedPercent(int pct) { putInt("voice_speed_pct", clamp(pct, 85, 130)); }

    /** Defaults to 100% (natural timbre without pitch-shifting artifacts). */
    public static int getVoicePitchPercent() { return clamp(getInt("voice_pitch_pct", 100), 92, 112); }
    public static float getVoicePitch() { return getVoicePitchPercent() / 100.0f; }
    public static void setVoicePitchPercent(int pct) { putInt("voice_pitch_pct", clamp(pct, 92, 112)); }

    public static InterventionStyle getInterventionStyle() {
        return InterventionStyle.fromName(getStr("intervention_style", InterventionStyle.RADIO_FM.name()));
    }
    public static void setInterventionStyle(InterventionStyle style) {
        if (style != null) putStr("intervention_style", style.name());
    }

    // Advanced toggleable cabin upgrades (all independently disableable to restore normal mode!)
    public static boolean isStudioEffectsEnabled() { return getBool("studio_reverb_sidechain", true); }
    public static void setStudioEffectsEnabled(boolean v) { putBool("studio_reverb_sidechain", v); }

    public static boolean isSmoothTrackFadesEnabled() { return getBool("smooth_track_fades", true); }
    public static void setSmoothTrackFadesEnabled(boolean v) { putBool("smooth_track_fades", v); }

    public static boolean isReactiveContextEnabled() { return getBool("reactive_context_dj", true); }
    public static void setReactiveContextEnabled(boolean v) { putBool("reactive_context_dj", v); }

    public static boolean isSmartRespectEnabled() { return getBool("smart_respect_rewind", true); }
    public static void setSmartRespectEnabled(boolean v) { putBool("smart_respect_rewind", v); }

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
     * Secret-free JSON export of all AI DJ configuration (NEVER exports API keys).
     */
    public static String exportConfigWithoutSecrets() {
        JSONObject root = new JSONObject();
        try {
            root.put("schema", "patchlab_ai_dj_config_v2");
            root.put("exported_at", new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US).format(new Date()));
            root.put("listener_name", getListenerName());
            root.put("name_frequency", getNameFrequency().name());
            root.put("host_persona", getHostPersona().name());
            root.put("show_segments_enabled", isShowSegmentsEnabled());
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
            root.put("share_brain_key_voice", isShareBrainKeyForVoice());
            root.put("local_voice_fallback", isLocalVoiceFallbackEnabled());
            root.put("cloud_voice_fallback", isCloudVoiceFallbackEnabled());
            root.put("deepgram_voice_es", getDeepgramVoiceEs());
            root.put("deepgram_voice_en", getDeepgramVoiceEn());
            root.put("elevenlabs_voice_id", getElevenLabsVoiceId());
            root.put("elevenlabs_model_id", getElevenLabsModelId());
            root.put("elevenlabs_stability_pct", getElevenLabsStabilityPercent());
            root.put("elevenlabs_style_pct", getElevenLabsStylePercent());
            root.put("allow_mid_song_interrupt", isAllowMidSongInterrupt());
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
            root.put("voice_speed_pct", getVoiceSpeedPercent());
            root.put("voice_pitch_pct", getVoicePitchPercent());
            root.put("intervention_style", getInterventionStyle().name());
            root.put("long_press_speak_enabled", isLongPressSpeakEnabled());
            root.put("studio_reverb_sidechain", isStudioEffectsEnabled());
            root.put("smooth_track_fades", isSmoothTrackFadesEnabled());
            root.put("reactive_context_dj", isReactiveContextEnabled());
            root.put("smart_respect_rewind", isSmartRespectEnabled());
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
            if (r.has("name_frequency")) setNameFrequency(NameFrequency.fromName(r.optString("name_frequency")));
            if (r.has("host_persona")) setHostPersona(HostPersona.fromName(r.optString("host_persona")));
            if (r.has("show_segments_enabled")) setShowSegmentsEnabled(r.optBoolean("show_segments_enabled", true));
            setFrequency(Frequency.fromName(r.optString("frequency")));
            setCustomIntervalMinutes(r.optInt("custom_interval_min", 12));
            setMaxSpeechSeconds(r.optInt("max_speech_sec", 9));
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
            if (r.has("share_brain_key_voice")) setShareBrainKeyForVoice(r.optBoolean("share_brain_key_voice", true));
            if (r.has("voice_endpoint")) setVoiceEndpoint(importedVoiceEndpoint);
            setLocalVoiceFallbackEnabled(r.optBoolean("local_voice_fallback", true));
            setCloudVoiceFallbackEnabled(r.optBoolean("cloud_voice_fallback", true));
            if (r.has("deepgram_voice_es")) setDeepgramVoiceEs(r.optString("deepgram_voice_es", DEFAULT_DEEPGRAM_VOICE_ES));
            if (r.has("deepgram_voice_en")) setDeepgramVoiceEn(r.optString("deepgram_voice_en", DEFAULT_DEEPGRAM_VOICE_EN));
            if (r.has("elevenlabs_voice_id")) setElevenLabsVoiceId(r.optString("elevenlabs_voice_id", DEFAULT_ELEVENLABS_VOICE));
            if (r.has("elevenlabs_model_id")) setElevenLabsModelId(r.optString("elevenlabs_model_id", DEFAULT_ELEVENLABS_MODEL));
            if (r.has("elevenlabs_stability_pct")) setElevenLabsStabilityPercent(r.optInt("elevenlabs_stability_pct", 48));
            if (r.has("elevenlabs_style_pct")) setElevenLabsStylePercent(r.optInt("elevenlabs_style_pct", 35));
            if (r.has("allow_mid_song_interrupt")) setAllowMidSongInterrupt(r.optBoolean("allow_mid_song_interrupt", true));
            setTtsModel(r.optString("tts_model", DEFAULT_OPENAI_TTS_MODEL));
            setVoiceName(r.optString("voice_name", DEFAULT_OPENAI_VOICE));
            setGeminiTtsModel(r.optString("gemini_tts_model", DEFAULT_TTS_MODEL));
            setGeminiVoiceName(r.optString("gemini_voice_name", DEFAULT_VOICE));
            if (!r.optString("style_instructions_v4_1", "").isEmpty()) setStyleInstructionsV41(r.optString("style_instructions_v4_1"));
            setMusicDuckPercent(r.optInt("music_duck_pct", 24));
            setDuckFadeInMs(r.optInt("duck_fade_in_ms", 550));
            setDuckFadeOutMs(r.optInt("duck_fade_out_ms", 800));
            setDjVoicePercent(r.optInt("dj_voice_pct", 100));
            if (r.has("voice_speed_pct")) setVoiceSpeedPercent(r.optInt("voice_speed_pct", 100));
            if (r.has("voice_pitch_pct")) setVoicePitchPercent(r.optInt("voice_pitch_pct", 100));
            if (r.has("intervention_style")) setInterventionStyle(InterventionStyle.fromName(r.optString("intervention_style")));
            if (r.has("long_press_speak_enabled")) setLongPressSpeakEnabled(r.optBoolean("long_press_speak_enabled", true));
            if (r.has("studio_reverb_sidechain")) setStudioEffectsEnabled(r.optBoolean("studio_reverb_sidechain", true));
            if (r.has("smooth_track_fades")) setSmoothTrackFadesEnabled(r.optBoolean("smooth_track_fades", true));
            if (r.has("reactive_context_dj")) setReactiveContextEnabled(r.optBoolean("reactive_context_dj", true));
            if (r.has("smart_respect_rewind")) setSmartRespectEnabled(r.optBoolean("smart_respect_rewind", true));
            setHourlyRequestLimit(r.optInt("hourly_req_limit", 30));
            setDailyRequestLimit(r.optInt("daily_req_limit", 150));
            setDailyTokenBudget(r.optLong("daily_tok_budget", 150_000L));
            setAllowLocalHttp(r.optBoolean("allow_local_http", false));
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static int clamp(int v, int min, int max) { return Math.max(min, Math.min(max, v)); }
}