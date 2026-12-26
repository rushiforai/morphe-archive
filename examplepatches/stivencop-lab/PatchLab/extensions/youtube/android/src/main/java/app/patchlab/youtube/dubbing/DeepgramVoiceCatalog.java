package app.patchlab.youtube.dubbing;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/**
 * Verified catalog of Deepgram Aura-2 Spanish TTS voices (`aura-2-{voice}-es`),
 * including accent, gender, tone/style, and English-Spanish code-switching support
 * used by Gemini Voice Casting to match each video naturally.
 */
public final class DeepgramVoiceCatalog {

    public static final String DEFAULT_VOICE_ID = "aura-2-javier-es";

    public static final class VoiceProfile {
        public final String modelId;
        public final String displayName;
        public final String gender;     // "M" or "F"
        public final String accent;     // "mx", "latam", "es"
        public final String style;      // concise tone description for Gemini + UI
        public final boolean codeSwitch;

        VoiceProfile(String modelId, String displayName, String gender,
                     String accent, String style, boolean codeSwitch) {
            this.modelId = modelId;
            this.displayName = displayName;
            this.gender = gender;
            this.accent = accent;
            this.style = style;
            this.codeSwitch = codeSwitch;
        }

        public String accentLabel() {
            if ("mx".equals(accent)) return "MX";
            if ("latam".equals(accent)) return "LatAm";
            return "ES";
        }

        public String uiLabel() {
            return displayName + " (" + gender + ", " + accentLabel()
                    + (codeSwitch ? ", EN/ES" : "") + ") — " + style;
        }
    }

    private static final List<VoiceProfile> ALL_VOICES;

    static {
        List<VoiceProfile> v = new ArrayList<VoiceProfile>();
        // Code-switching EN<->ES voices (ideal for tech, coding, science & mixed-language videos)
        v.add(new VoiceProfile("aura-2-javier-es", "Javier", "M", "mx",
                "cercana, profesional, amigable, storytelling", true));
        v.add(new VoiceProfile("aura-2-aquila-es", "Aquila", "M", "latam",
                "expresiva, entusiasta, casual, dinámica", true));
        v.add(new VoiceProfile("aura-2-selena-es", "Selena", "F", "latam",
                "cercana, clara, moderna", true));
        v.add(new VoiceProfile("aura-2-carina-es", "Carina", "F", "es",
                "clara, profesional, natural", true));
        v.add(new VoiceProfile("aura-2-diana-es", "Diana", "F", "es",
                "expresiva, cercana, versátil", true));
        // Expressive / YouTube / Storytelling
        v.add(new VoiceProfile("aura-2-luciano-es", "Luciano", "M", "mx",
                "carismática, alegre, enérgica, expresiva", false));
        v.add(new VoiceProfile("aura-2-estrella-es", "Estrella", "F", "mx",
                "madura, natural, calmada, expresiva", false));
        v.add(new VoiceProfile("aura-2-olivia-es", "Olivia", "F", "mx",
                "cálida, suave, casual, calmada", false));
        v.add(new VoiceProfile("aura-2-celeste-es", "Celeste", "F", "es",
                "clara, amigable, enérgica", false));
        v.add(new VoiceProfile("aura-2-silvia-es", "Silvia", "F", "es",
                "natural, clara, cálida, carismática", false));
        // Calm / Documentary / Tutorial
        v.add(new VoiceProfile("aura-2-sirio-es", "Sirio", "M", "mx",
                "barítono, calmada, empática, profesional", false));
        v.add(new VoiceProfile("aura-2-alvaro-es", "Álvaro", "M", "es",
                "calmada, didáctica, clara, profesional", false));
        v.add(new VoiceProfile("aura-2-nestor-es", "Néstor", "M", "es",
                "calmada, segura, profesional", false));
        ALL_VOICES = Collections.unmodifiableList(v);
    }

    private DeepgramVoiceCatalog() {}

    public static List<VoiceProfile> all() {
        return ALL_VOICES;
    }

    public static VoiceProfile findById(String modelId) {
        if (modelId == null) return null;
        String clean = modelId.trim().toLowerCase(Locale.ROOT);
        for (VoiceProfile vp : ALL_VOICES) {
            if (vp.modelId.equals(clean)) return vp;
        }
        return null;
    }

    public static VoiceProfile resolveOrDefault(String modelId) {
        VoiceProfile vp = findById(modelId);
        return vp != null ? vp : findById(DEFAULT_VOICE_ID);
    }

    /**
     * Filters voices by accent preference: "auto", "latam", "mx", or "es".
     * Always falls back to ALL_VOICES if a filter yields nothing.
     */
    public static List<VoiceProfile> filterByAccent(String accentPref) {
        String pref = accentPref == null ? "auto" : accentPref.trim().toLowerCase(Locale.ROOT);
        if ("auto".equals(pref) || pref.isEmpty()) return ALL_VOICES;
        List<VoiceProfile> out = new ArrayList<VoiceProfile>();
        for (VoiceProfile vp : ALL_VOICES) {
            if ("latam".equals(pref) && ("latam".equals(vp.accent) || "mx".equals(vp.accent))) {
                out.add(vp);
            } else if (pref.equals(vp.accent)) {
                out.add(vp);
            }
        }
        return out.isEmpty() ? ALL_VOICES : out;
    }

    public static String buildCatalogForPrompt(String accentPref) {
        List<VoiceProfile> list = filterByAccent(accentPref);
        StringBuilder sb = new StringBuilder();
        for (VoiceProfile vp : list) {
            sb.append("- ").append(vp.modelId)
                    .append(" | ").append(vp.gender)
                    .append(" | ").append(vp.accentLabel())
                    .append(" | codeSwitch=").append(vp.codeSwitch)
                    .append(" | ").append(vp.style)
                    .append('\n');
        }
        return sb.toString();
    }
}