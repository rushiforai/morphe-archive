package dev.abotmaker.ramblerenhancements;

/**
 * Holds patch-time resource IDs and R8-extracted DEX field/class/method names for VoiceFirst /
 * Verbatim Mode. Defaults match Gboard 18.8.3.1022711984-release-arm64-v8a; {@code VerbatimModePatch}
 * verifies and rewrites {@code <clinit>} from the target APK at patch time.
 */
public final class VoiceFirstConfig {
    public static int LABEL_CLEANED_UP = 0x7f140036;
    public static int LABEL_FULL_TRANSCRIPT = 0x7f140037;

    // Surrounding text helper (knh / aepx / aesm in beta -> fhz / pfg / pgo in 18.8.3 release)
    public static String SURROUNDING_HELPER_CLASS = "fhz";
    public static String SURROUNDING_HELPER_METHOD = "a";
    public static String TEXT_OPERATOR_CLASS = "pfg";
    public static String EXTENSION_SURROUNDING_FIELD = "j";
    public static String EXTENSION_OPERATOR_METHOD = "w";
    public static String SURROUNDING_BEFORE_METHOD = "o";
    public static String SURROUNDING_SELECTED_METHOD = "m";
    public static String SURROUNDING_AFTER_METHOD = "n";

    // VoiceText proto graph (bbhx / bbhu / bbht / bbig in beta -> abhx / abib / abia / abiz in 18.8.3 release)
    public static String VOICE_TEXT_SPANS_FIELD = "b";
    public static String SPAN_TEXT_FIELD = "c";
    public static String SPAN_IS_FINAL_FIELD = "d";
    public static String SPAN_ACTION_FIELD = "j";
    public static String ACTION_FLAGS_FIELD = "b";
    public static String ACTION_INTENT_FIELD = "c";
    public static String ACTION_RAW_TEXT_FIELD = "d";
    public static String ACTION_DIFF_FIELD = "e";
    public static String DIFF_FLAGS_FIELD = "b";
    public static String DIFF_PREFIX_FIELD = "c";
    public static String DIFF_MIDDLE_FIELD = "d";
    public static String DIFF_SUFFIX_FIELD = "e";

    // S3 final result mapper (bbis.c -> abil.c; bbhu.j.d -> abib.j.d in 18.8.3 release)
    public static String S3_INPUT_RAW_FIELD = "c";
    public static String S3_OUTPUT_ACTION_FIELD = "j";
    public static String S3_OUTPUT_ACTION_RAW_FIELD = "d";

    private VoiceFirstConfig() {
    }
}
