package dev.arch.gboardairewrite;

/**
 * Holds dynamically fingerprinted Gboard class, method, and field bindings.
 *
 * <p>Default values match Gboard 18.8.3.1022711984-release-arm64-v8a. At patch time,
 * {@code AiRewritePatch} rewrites {@code <clinit>} with exact resolved symbols.</p>
 */
public final class AiRewriteDynamicConfig {
    public static String GENAI_GRPC_CLIENT_CLASS = "oso";
    public static String GENAI_CLIENT_PROMPT_METHOD = "c";

    public static String METRICS_SINGLETON_CLASS = "qht";
    public static String METRICS_SINGLETON_METHOD = "b";

    public static String GENAI_MESSAGE_CLASS = "url";
    public static String GENAI_MESSAGE_TEXT_FACTORY = "e";

    public static String IMMUTABLE_LIST_CLASS = "wyx";
    public static String IMMUTABLE_LIST_OF_METHOD = "q";
    public static String IMMUTABLE_LIST_COPY_METHOD = "n";

    public static String RESPONSE_CLASS = "ovv";
    public static String RESPONSE_TEXT_FIELD = "b";
    public static String RESPONSE_STATUS_FIELD = "h";

    public static String NATIVE_PROMPTER_CLASS =
            "com.google.android.libraries.inputmethod.genai.conversational.ConversationalRewritePrompterImpl";
    public static String NATIVE_PARSE_DRAFTS_METHOD = "nativeParseResponseDrafts";

    // Rambler / Gemini v3 streaming voice-edit S3 bindings (18.8.3 defaults; overwritten by patch)
    public static String S3_NETWORK_RECOGNIZER_CLASS = "iny";
    public static String S3_START_LISTENING_METHOD = "p";
    public static String S3_CANCEL_METHOD = "g";
    public static String S3_RECOGNITION_PARAMS_CLASS = "iom";
    public static String S3_HEADER_PRODUCER_INTF = "ioe";
    public static String S3_HEADER_MUTATOR_CLASS = "kup";
    public static String S3_CALLBACK_INTERFACE = "ino";
    public static String S3_AUDIO_DUMPER_CLASS = "tli";
    public static String S3_AUDIO_HELPER_CLASS = "kpp";
    public static String S3_SESSION_PARAMS_CLASS = "ktt";
    public static String S3_FALLBACK_REASON_ENUM = "kts";
    public static String LANGUAGE_TAG_CLASS = "skw";
    public static String LANGUAGE_TAG_FROM_LOCALE_METHOD = "e";
    public static String SURROUNDING_TEXT_CLASS = "pgo";
    public static String SURROUNDING_TEXT_OF_METHOD = "i";
    public static String FUTURES_CLASS = "xku";
    public static String FUTURES_IMMEDIATE_METHOD = "ai";

    public static String S3_CALLBACK_ON_RESULTS_METHOD = "i";
    public static String S3_CALLBACK_ON_PARTIALS_METHOD = "f";
    public static String S3_CALLBACK_ON_ERROR_METHOD = "d";
    public static String S3_CALLBACK_ON_FINISHED_METHOD = "g";
    public static String S3_CALLBACK_ON_TERMINATED_METHOD = "h";

    public static String SPAN_CLASS = "abib";
    public static String SPAN_TEXT_FIELD = "c";
    public static String SPAN_IS_FINAL_FIELD = "d";
    public static String SPAN_VOICE_ACTION_FIELD = "j";
    public static String VOICE_ACTION_CLASS = "abia";
    public static String VOICE_ACTION_INTENT_FIELD = "c";
    public static String VOICE_ACTION_EDITED_TEXT_FIELD = "e";
    public static String EDITED_TEXT_CLASS = "abiz";
    public static String EDITED_TEXT_BEFORE_FIELD = "c";
    public static String EDITED_TEXT_TARGET_FIELD = "d";
    public static String EDITED_TEXT_AFTER_FIELD = "e";

    private AiRewriteDynamicConfig() {
    }
}
