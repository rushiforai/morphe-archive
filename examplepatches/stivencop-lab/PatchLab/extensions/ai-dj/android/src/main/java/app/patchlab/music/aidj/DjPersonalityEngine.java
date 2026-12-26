package app.patchlab.music.aidj;

import java.util.Locale;

/**
 * Manages the Voice Engine personality profile and mood-adaptive vocal direction:
 * - Preserves Style Instructions V4.1 Signature DJ verbatim as base style.
 * - Dynamically layers active Mood, Energy level, and Language cues so Gemini TTS
 *   and OpenAI gpt-4o-mini-tts sound intimate at night, electric at parties, and effortless mid-song.
 */
public final class DjPersonalityEngine {

    public static final String PROFILE_ID = "Signature_DJ_V4.1";
    public static final String DEFAULT_VOICE = "Charon";

    private DjPersonalityEngine() {}

    public static boolean hasOriginalStyleV41() {
        String s = DjSettings.getStyleInstructionsV41();
        return s != null && s.contains("charismatic music DJ");
    }

    /**
     * Resolves the base speech style payload (never spoken aloud).
     */
    public static String resolveSpeechMetadataStyle() {
        String style = DjSettings.getStyleInstructionsV41();
        if (style == null || style.trim().isEmpty()) {
            return DjSettings.DEFAULT_STYLE_INSTRUCTIONS_V4_1;
        }
        return style.trim();
    }

    /**
     * Builds dynamic, mood- and energy-aware vocal direction on top of the user's base style.
     */
    public static String resolveDynamicStyleInstructions(
            DjSettings.Mood mood,
            int energyLevel,
            String language,
            boolean isMidSong
    ) {
        boolean en = language != null && language.toLowerCase(Locale.ROOT).startsWith("en");
        String baseStyle = resolveSpeechMetadataStyle();
        if (en && hasOriginalStyleV41()) {
            baseStyle = baseStyle.replace(
                    "in Latin American Spanish with a subtle Colombian accent",
                    "in natural, modern conversational English");
        }
        StringBuilder sb = new StringBuilder(baseStyle);
        sb.append("\n\n").append(personaDeliveryCue(DjSettings.getHostPersona()));
        sb.append(" ").append(moodDeliveryCue(mood, energyLevel));
        if (en) {
            sb.append(" Speak naturally in warm, modern conversational English.");
        } else {
            sb.append(" Pronounce English artist and song names smoothly while speaking natural Latin American Spanish.");
        }
        if (isMidSong) {
            sb.append(" Keep delivery quick, breezy, and light so it floats seamlessly over the music.");
        }
        return sb.toString().trim();
    }

    /**
     * Compact single-paragraph voice direction ideal for OpenAI gpt-4o-mini-tts `instructions`
     * and Gemini 2.5 generateContent style lead-ins.
     */
    public static String resolveShortVoiceDirection(
            DjSettings.Mood mood,
            int energyLevel,
            String language,
            boolean isMidSong
    ) {
        boolean en = language != null && language.toLowerCase(Locale.ROOT).startsWith("en");
        StringBuilder sb = new StringBuilder();
        if (en) {
            sb.append("Speak like a charismatic, warm, youthful music DJ having a real moment with a friend");
        } else {
            sb.append("Speak like a charismatic, warm, youthful Latin American music DJ with a subtle Colombian warmth");
        }
        sb.append(". ").append(personaDeliveryCue(DjSettings.getHostPersona()));
        sb.append(" ").append(moodDeliveryCue(mood, energyLevel));
        if (isMidSong) {
            sb.append(" Keep it breezy and concise so it glides over the track.");
        }
        return sb.toString();
    }

    private static String personaDeliveryCue(DjSettings.HostPersona persona) {
        DjSettings.HostPersona eff = persona != null ? persona : DjSettings.HostPersona.NATURAL;
        switch (eff) {
            case LATE_NIGHT:
                return "Persona: hushed late-night radio host, velvety unhurried phrasing, intimate pause between thoughts.";
            case CLUB_HOST:
                return "Persona: crisp club selector with agile bounce and clean momentum, never shouting or theatrical.";
            case MELOMANO:
                return "Persona: thoughtful music curator who sounds genuinely fascinated by records and contrasts.";
            case WITTY:
                return "Persona: playful friend with subtle dry smile and light cheeky timing.";
            case MINIMAL:
                return "Persona: calm, understated, whisper-light delivery that steps right out of the music's way.";
            case NATURAL:
            default:
                return "Persona: authentic, relaxed friend on mic with effortless conversational timing.";
        }
    }

    private static String moodDeliveryCue(DjSettings.Mood mood, int energyLevel) {
        DjSettings.Mood eff = mood != null ? mood : DjSettings.Mood.AUTO;
        switch (eff) {
            case PARTY:
                return "Delivery: upbeat smile, crisp celebratory energy, punchy rhythm and playful hype without shouting.";
            case WORKOUT:
                return "Delivery: motivated, high-momentum cadence, crisp articulation and encouraging energy.";
            case NIGHT:
                return "Delivery: intimate late-night radio tone, warm low-key chest voice, unhurried soothing cadence.";
            case RELAX:
                return "Delivery: calm, cozy, mellow studio tone with soft breathy warmth and relaxed pacing.";
            case FOCUS:
                return "Delivery: quiet, minimal, calm and unobtrusive voice with gentle steady phrasing.";
            case NOSTALGIA:
                return "Delivery: warm, affectionate storyteller tone with genuine emotional nostalgia.";
            case TRAVEL:
                return "Delivery: open, breezy road-trip host vibe, uplifting and effortlessly friendly.";
            case AUTO:
            case CUSTOM:
            default:
                if (energyLevel >= 76) {
                    return "Delivery: lively, enthusiastic smile with bouncy conversational rhythm.";
                }
                if (energyLevel <= 36) {
                    return "Delivery: calm, warm, laid-back voice with soft natural pacing.";
                }
                return "Delivery: warm, natural conversational flow with expressive intonation and relaxed confidence.";
        }
    }

    public static String getActiveVoice() {
        DjSettings.VoiceProvider vp = DjSettings.getVoiceProvider();
        if (vp == DjSettings.VoiceProvider.ELEVENLABS) {
            return resolveVoiceLabel(DjSettings.ELEVENLABS_VOICES, DjSettings.getElevenLabsVoiceId());
        }
        if (vp == DjSettings.VoiceProvider.DEEPGRAM) {
            return DjSettings.getDeepgramVoiceForLanguage(DjI18n.isEnglish() ? "en" : "es");
        }
        if (vp == DjSettings.VoiceProvider.OPENAI_COMPATIBLE_TTS) {
            return DjSettings.getVoiceName();
        }
        String v = DjSettings.getGeminiVoiceName();
        return (v == null || v.isEmpty()) ? DEFAULT_VOICE : v;
    }

    public static String getProfileSummary() {
        DjSettings.VoiceProvider vp = DjSettings.getVoiceProvider();
        String personaTag = DjSettings.getHostPersona().shortLabel();
        if (vp == DjSettings.VoiceProvider.ELEVENLABS) {
            String voiceLabel = resolveVoiceLabel(DjSettings.ELEVENLABS_VOICES, DjSettings.getElevenLabsVoiceId());
            return personaTag + " · ElevenLabs · " + voiceLabel + " · " + DjSettings.getElevenLabsModelId();
        }
        if (vp == DjSettings.VoiceProvider.DEEPGRAM) {
            return personaTag + " · Deepgram Aura-2 · " + DjSettings.getDeepgramVoiceEs() + " / " + DjSettings.getDeepgramVoiceEn();
        }
        if (vp == DjSettings.VoiceProvider.ANDROID_LOCAL) {
            return personaTag + " · Android Neural TTS";
        }
        if (vp == DjSettings.VoiceProvider.OPENAI_COMPATIBLE_TTS) {
            return personaTag + " · OpenAI / TTS · " + DjSettings.getVoiceName() + " · " + DjSettings.getTtsModel();
        }
        String status = hasOriginalStyleV41() ? "V4.1" : DjI18n.t("Personalizado", "Custom");
        return personaTag + " · Gemini (" + status + ") · " + DjSettings.getGeminiVoiceName() + " · " + DjSettings.getGeminiTtsModel();
    }

    private static String resolveVoiceLabel(DjSettings.VoiceOption[] options, String id) {
        if (id == null || id.isEmpty()) return DEFAULT_VOICE;
        for (DjSettings.VoiceOption opt : options) {
            if (opt.id.equalsIgnoreCase(id)) {
                int paren = opt.labelEs.indexOf(" (");
                return paren > 0 ? opt.labelEs.substring(0, paren) : opt.labelEs;
            }
        }
        return id.length() > 14 ? id.substring(0, 10) + "…" : id;
    }

    public static String getStyleHash() {
        return DjSecurity.sha256Hex(resolveSpeechMetadataStyle()).substring(0, 12);
    }
}