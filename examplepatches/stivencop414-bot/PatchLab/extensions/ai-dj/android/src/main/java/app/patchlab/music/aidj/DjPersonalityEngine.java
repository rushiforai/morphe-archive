package app.patchlab.music.aidj;

/**
 * Manages the validated Voice Engine personality profile:
 * Style Instructions V4.1 Signature DJ + Charon voice + Gemini 3.8 Flash TTS.
 * The original V4.1 instructions are preloaded verbatim by default and editable/restorable by the user.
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
     * Resolves the speech_metadata.style payload sent to Gemini TTS (never spoken aloud).
     */
    public static String resolveSpeechMetadataStyle() {
        String style = DjSettings.getStyleInstructionsV41();
        if (style == null || style.trim().isEmpty()) {
            return DjSettings.DEFAULT_STYLE_INSTRUCTIONS_V4_1;
        }
        return style.trim();
    }

    public static String getActiveVoice() {
        String v = DjSettings.getVoiceName();
        return (v == null || v.isEmpty()) ? DEFAULT_VOICE : v;
    }

    public static String getProfileSummary() {
        DjSettings.VoiceProvider vp = DjSettings.getVoiceProvider();
        if (vp == DjSettings.VoiceProvider.DEEPGRAM) {
            return "Deepgram Aura-2 · " + DjSettings.getDeepgramVoiceEs() + " / " + DjSettings.getDeepgramVoiceEn();
        }
        if (vp == DjSettings.VoiceProvider.ANDROID_LOCAL) {
            return "Android TTS (sin conexión)";
        }
        if (vp == DjSettings.VoiceProvider.OPENAI_COMPATIBLE_TTS) {
            return "TTS personalizado · " + DjSettings.getVoiceName() + " · " + DjSettings.getTtsModel();
        }
        String status = hasOriginalStyleV41() ? "V4.1" : "Personalizado";
        return "Gemini (" + status + ") · " + DjSettings.getGeminiVoiceName() + " · " + DjSettings.getGeminiTtsModel();
    }

    public static String getStyleHash() {
        return DjSecurity.sha256Hex(resolveSpeechMetadataStyle()).substring(0, 12);
    }
}
