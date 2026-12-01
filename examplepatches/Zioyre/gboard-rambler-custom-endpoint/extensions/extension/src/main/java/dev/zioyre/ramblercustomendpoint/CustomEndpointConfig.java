package dev.zioyre.ramblercustomendpoint;

/**
 * Obfuscated Gboard bindings resolved at patch time.
 *
 * <p>The Morphe patch rewrites this class's {@code <clinit>} with the names its
 * {@code DynamicResolver} found in the target APK. The defaults below are the values verified
 * against Gboard {@code 18.5.4.993608717-release-arm64-v8a}; they only matter for unit tests or
 * if the clinit rewrite was skipped. Fields are deliberately non-final so D8 never inlines them.</p>
 */
@SuppressWarnings({"FieldCanBeLocal", "CanBeFinal"})
public final class CustomEndpointConfig {
    /** {@code true} once the patch rewrote the clinit (always true in a patched APK). */
    public static boolean PATCHED = false;

    // AgenticDictationExtension (fhv) bindings.
    public static String AGENTIC_CLASS = "fhv";
    public static String AGENTIC_TRIGGER_METHOD = "C";
    public static String AGENTIC_CONTEXT_FIELD = "b";
    public static String AGENTIC_PCN_PROVIDER_METHOD = "u";
    public static String AGENTIC_UI_MANAGER_FIELD = "c";
    public static String UI_MANAGER_GET_STATE_METHOD = "h";

    // Gboard InputConnection wrapper (pcn) interface bindings.
    public static String PCN_CLASS = "pcn";
    public static String PCN_COMMIT_TEXT_METHOD = "q";
    public static String PCN_SET_COMPOSING_TEXT_METHOD = "E";
    public static String PCN_FINISH_COMPOSING_METHOD = "u";
    public static String PCN_TEXT_BEFORE_CURSOR_METHOD = "L";
    public static String PCN_TEXT_AFTER_CURSOR_METHOD = "K";
    public static String PCN_SELECTED_TEXT_METHOD = "J";
    public static String PCN_GET_EDITOR_INFO_METHOD = "k";

    // androidx.preference.Preference bindings (for the explicit settings launcher).
    public static String PREF_CONTEXT_FIELD = "j";
    public static String PREF_INTENT_FIELD = "s";

    // Native Rambler UI (AgenticDictationUiManager fkj / state enum fkw) bindings. Empty string =
    // not resolved on this build → the status pill fallback is used.
    public static String UI_STATE_CLASS = "fkw";
    public static String UI_MANAGER_SET_STATE_METHOD = "x";
    public static String UI_MANAGER_SPEECH_LEVEL_METHOD = "w";
    public static String AGENTIC_ABORT_METHOD = "x";

    private CustomEndpointConfig() {
    }
}
