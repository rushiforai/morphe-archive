package dev.abotmaker.ramblerenhancements;

/**
 * Holds patch-time feature activation flags and dynamically fingerprinted Gboard
 * class/method/field bindings.
 *
 * <p>Default symbol values match Gboard 18.8.3 (the recommended version). At patch time,
 * {@code RamblerSharedExtensionPatch} rewrites {@code <clinit>} with the exact bindings
 * discovered in the target APK and sets each {@code FEATURE_*} flag to {@code true} only
 * when that patch was selected by the user in Morphe.</p>
 */
public final class RamblerDynamicConfig {
    // Feature selection flags (rewritten in <clinit> by selected patches)
    public static boolean FEATURE_WAVEFORM = false;
    public static boolean FEATURE_CUSTOM_INSTRUCTIONS = false;
    public static boolean FEATURE_SCRIPT_OUTPUT = false;
    public static boolean FEATURE_PERSONAL_DICTIONARY = false;
    public static boolean FEATURE_CONTACT_NAMES = false;
    public static boolean FEATURE_CURSOR_EDITING = false;
    public static boolean FEATURE_APP_CONTEXT = false;
    public static boolean FEATURE_PRODUCTIVITY_TOOLS = false;
    public static boolean FEATURE_RAMBLER_EXTRAS = false;
    public static boolean FEATURE_HIDDEN_FLAGS = false;
    public static boolean FEATURE_AT_MENTION_SUGGESTIONS = false;
    public static boolean FEATURE_AMOLED_DARK_KEYBOARD = false;
    public static boolean FEATURE_CLIPBOARD_REORDER = false;
    public static boolean FEATURE_MINIMIZE_KEYBOARD_BUTTON = false;
    public static boolean FEATURE_ROTATION_GRACE = false;
    public static boolean FEATURE_LIVE_PREVIEW = false;
    public static boolean FEATURE_WRITING_TOOLS = false;
    public static boolean FEATURE_PAUSE_RESUME = false;
    public static boolean FEATURE_FULL_TRANSCRIPT_CHIP = false;
    public static boolean FEATURE_VERBATIM_MODE = false;
    public static boolean FEATURE_UNLIMITED_UNDO = false;
    public static boolean FEATURE_ROW_SWIPE_UNDO = false;
    public static boolean FEATURE_ACCESSIBILITY_MENU_FIX = false;
    public static boolean FEATURE_SCRIPT_POLICY = false;
    public static boolean FEATURE_PHONETIC_ENGINE = false;
    public static boolean FEATURE_HINGLISH_LAYOUT = false;
    public static int HINGLISH_ZWNJ_VIEW_ID = 0x7f0b0006;

    // Patch targets that could not be fingerprinted and fell back to defaults or stayed off
    public static String UNDO_EXTENSION_CLASS = "ryr";
    public static String UNDO_EXTENSION_STACK_FIELD = "c";
    public static String UNDO_EXTENSION_SUSPENDED_FIELD = "f";
    public static String UNDO_EXTENSION_STEP_METHOD = "u";
    public static String UNDO_STACK_GET_RANGE_METHOD = "b";
    public static String UNDO_RANGE_OLDER_FIELD = "b";
    public static String UNDO_RANGE_NEWER_FIELD = "c";
    public static String UNDO_RANGE_CURRENT_ID_FIELD = "d";

    public static String DEFAULTED_BINDINGS = "";

    // Who makes this Gboard startable: "gboardwu", "other", "standalone" or "none"
    public static String BASE_PACK = "gboardwu";

    // Flag class (omn in Gboard 18.8.3, oki in 18.5.4)
    public static String FLAG_NAME_FIELD = "a";
    public static String FLAG_RECOMPUTE_METHOD = "x";
    public static String FLAG_NOTIFY_METHOD = "u";
    public static String FLAG_VALUE_METHOD = "g";
    public static String FLAG_MANAGER_CLASS = "omk";
    public static String FLAG_EDITOR_FACTORY_METHOD = "g";
    public static String FLAG_LAYER_ENUM_CLASS = "onp";
    public static String FLAG_EDITOR_SET_BOOL_METHOD = "e";

    // Waveform light bar
    public static String DRAWABLE_SHADER_FIELD = "e";
    public static String DRAWABLE_CORNER_RADIUS_FIELD = "h";
    public static String SHADER_PROCESSING_FIELD = "l";
    public static String SHADER_COLLAPSING_FIELD = "i";
    public static String SHADER_EXIT_FADE_FIELD = "j";
    public static String SHADER_GLOBAL_ALPHA_FIELD = "o";
    /** View field on AbstractRamblerUiController that hosts the light bar (18.5.4: "e"). */
    public static String LEGACY_CONTROLLER_VIEW_FIELD = "e";

    // UserFeatureCache / MUSE_STATS / Protobuf
    public static String MODULE_LOAD_METHOD = "b";
    public static String UFC_INTERFACE_CLASS = "sjz";
    public static String UFC_FEATURE_ENUM_CLASS = "sji";
    public static String UFC_ENUM_FROM_ID_METHOD = "a";
    public static String UFC_READ_METHOD = "d";
    public static String UFC_UPDATE_METHOD = "n";
    public static String FUNCTION_INTERFACE_CLASS = "wqz";
    public static String MUSE_STATS_CLASS = "sic";
    public static String MUSE_STATS_DEFAULT_FIELD = "a";
    public static String MUSE_STATS_WORDS_FIELD = "d";
    public static String MUSE_STATS_EXTRA_DELETE_FIELDS = "b,e,j";
    public static String MUSE_WORD_CLASS = "sib";
    public static String MUSE_WORD_DEFAULT_FIELD = "a";
    public static String MUSE_WORD_TEXT_FIELD = "c";
    public static String PROTO_BASE_CLASS = "aaxe";
    public static String PROTO_BUILDER_CLASS = "aawz";
    public static String PROTO_LIST_CLASS = "aaxu";
    public static String PROTO_PARSE_METHOD = "u";
    public static String PROTO_TO_BUILDER_METHOD = "q";
    public static String PROTO_MUTABLE_COPY_METHOD = "E";
    public static String BUILDER_COPY_ON_WRITE_METHOD = "O";
    public static String BUILDER_BUILD_METHOD = "J";
    public static String BUILDER_INSTANCE_FIELD = "b";
    public static String LIST_IS_MODIFIABLE_METHOD = "c";

    // Gboard Preferences
    public static String PREFS_CLASS = "qzm";
    public static String PREFS_GET_INSTANCE_METHOD = "I";
    public static String PREFS_READ_STRING_METHOD = "d";
    public static String PREFS_WRITE_STRING_METHOD = "i";

    // AndroidX Preference (Landroidx/preference/Preference;)
    public static String PREF_CONTEXT_FIELD = "j";
    public static String PREF_INTENT_FIELD = "s";
    public static String PREF_KEY_FIELD = "r";
    public static String PREF_SET_VISIBLE_METHOD = "W";

    // AgenticDictationExtension fields for per-app custom instructions
    public static String AGENTIC_CONTEXT_FIELD = "b";
    public static String AGENTIC_EDITOR_INFO_FIELD = "h";

    // InputConnection wrapper interface methods (pfg in 18.8.3, pcn in 18.5.4)
    public static String PCN_GET_EDITOR_INFO_METHOD = "l";
    public static String PCN_PERFORM_ACTION_METHOD = "y";
    public static String PCN_BEGIN_BATCH_EDIT_METHOD = "n";
    public static String PCN_END_BATCH_EDIT_METHOD = "u";
    public static String PCN_DELETE_SURROUNDING_METHOD = "t";
    public static String PCN_COMMIT_TEXT_METHOD = "r";
    public static String PCN_SURROUNDING_TEXT_METHOD = "m";
    public static String PDX_BEFORE_CURSOR_METHOD = "o";
    public static String PDX_AFTER_CURSOR_METHOD = "n";

    // Gboard Toolbar Access Point bindings
    public static String AP_CONTROLLER_CLASS = "myf";
    public static String AP_CONTROLLER_ORDER_HELPER_FIELD = "g";
    public static String AP_CONTROLLER_REGISTER_METHOD = "g";
    public static String AP_ORDER_HELPER_CLASS = "mxq";
    public static String AP_ORDER_HELPER_CATALOG_FIELD = "b";
    public static String AP_IMMUTABLE_SET_CLASS = "xaf";
    public static String AP_IMMUTABLE_SET_COPY_METHOD = "n";
    public static String AP_DESCRIPTOR_CLASS = "mvd";
    public static String AP_DESCRIPTOR_BUILDER_FACTORY_METHOD = "c";
    public static String AP_BUILDER_BASE_CLASS = "muy";
    public static String AP_BUILDER_CONCRETE_CLASS = "muy";
    public static String AP_BUILDER_TOKEN_METHOD = "l";
    public static String AP_BUILDER_RUNNABLE_METHOD = "q";
    public static String AP_BUILDER_BUILD_METHOD = "a";
    public static String AP_BUILDER_ICON_FIELD = "c";
    public static String AP_BUILDER_LABEL_FIELD = "d";

    // Spacebar long-press -> Rambler trigger bindings
    public static String SPACEBAR_LP_EVENT_GET_KEYDATA_METHOD = "g";
    public static String SPACEBAR_LP_EVENT_ACTION_FIELD = "a";
    public static String SPACEBAR_LP_KEYDATA_CODE_FIELD = "c";
    public static String SPACEBAR_LP_KEYDATA_DATA_FIELD = "e";
    public static String SPACEBAR_LP_EXT_GET_CONTEXT_METHOD = "af";
    public static String SPACEBAR_LP_AGENTIC_IS_ACTIVE_METHOD = "ai";
    public static String SPACEBAR_LP_AGENTIC_TRIGGER_METHOD = "C";
    public static String SPACEBAR_LP_AGENTIC_ABORT_METHOD = "";
    public static String SPACEBAR_LP_AGENTIC_CLASS = "fiu";
    public static String SPACEBAR_LP_AGENTIC_UI_MANAGER_FIELD = "c";
    public static String SPACEBAR_LP_UI_MANAGER_GET_STATE_METHOD = "h";

    // Gboard StyledLayoutInflater CSS color lookup methods
    public static String STYLED_INFLATER_BG_COLOR_METHOD = "a";
    public static String STYLED_INFLATER_FG_COLOR_METHOD = "d";

    // Gboard AccessoryInputModeNotification minimize/expand bindings
    public static String ACCESSORY_MODE_CLASS = "";
    public static String ACCESSORY_MODE_MINIMIZE_METHOD = "";
    public static String ACCESSORY_MODE_EXPAND_METHOD = "";

    // Gboard GoogleInputMethodService InputConnectionProvider switch (EditTextOnKeyboard routing)
    public static String IME_INPUT_CONNECTION_PROVIDER_CLASS = "";
    public static String IME_SET_INPUT_CONNECTION_PROVIDER_METHOD = "";

    // Writing Tools V2 ("AI Write") panel controller & main-panel bindings
    public static String WRITING_TOOLS_SUBMIT_PROMPT_METHOD = "m";
    public static String WRITING_TOOLS_IMMUTABLE_LIST_COPY_METHOD = "n";
    public static String WRITING_TOOLS_CHIP_ICON_METHOD = "p";
    public static String WRITING_TOOLS_ADAPTER_CALLBACK_FIELD = "a";
    public static String WRITING_TOOLS_MAIN_DELIVER_METHOD = "s";
    public static String WRITING_TOOLS_MAIN_ERROR_METHOD = "q";
    public static String WRITING_TOOLS_MAIN_STATE_METHOD = "P";
    public static String WRITING_TOOLS_MAIN_MODE_FIELD = "Z";
    public static String WRITING_TOOLS_MAIN_TRIGGER_FIELD = "n";
    public static String WRITING_TOOLS_MAIN_REQUEST_CTRL_FIELD = "J";
    public static String WRITING_TOOLS_MAIN_REQUEST_CANCEL_METHOD = "a";
    public static String WRITING_TOOLS_MAIN_HANDLER_METHOD = "N";
    public static String WRITING_TOOLS_MAIN_ADAPTER_FIELD = "H";
    public static String WRITING_TOOLS_MAIN_DELEGATE_FIELD = "k";
    public static String WRITING_TOOLS_MAIN_DELEGATE_BEFORE_METHOD = "E";
    public static String WRITING_TOOLS_MAIN_DELEGATE_AFTER_METHOD = "F";
    public static String WRITING_TOOLS_PROMPT_CLONE_METHOD = "r";
    public static String WRITING_TOOLS_PROMPT_SETTER_METHOD = "i";
    public static String WRITING_TOOLS_PROMPT_BUILD_METHOD = "a";
    public static String WRITING_TOOLS_PROMPT_FETCH_METHOD = "h";

    // Writing Tools V2 BYOK async response bridge bindings
    public static String WRITING_TOOLS_BYOK_EXECUTOR_FIELD = "e";
    public static String WRITING_TOOLS_BYOK_EXECUTOR_SCHEDULE_METHOD = "b";
    public static String WRITING_TOOLS_BYOK_MSG_TEXT_METHOD = "c";
    public static String WRITING_TOOLS_BYOK_RESPONSE_CLASS = "ovv";
    public static String WRITING_TOOLS_BYOK_RESPONSE_EMPTY_BUILDER_METHOD = "r";
    public static String WRITING_TOOLS_BYOK_BUILDER_TEXT_METHOD = "i";
    public static String WRITING_TOOLS_BYOK_BUILDER_ERROR_METHOD = "c";
    public static String WRITING_TOOLS_BYOK_BUILDER_BUILD_METHOD = "a";
    public static String WRITING_TOOLS_BYOK_LIST_CLASS = "wyx";
    public static String WRITING_TOOLS_BYOK_LIST_OF_METHOD = "q";

    // Native Gboard suggestion-strip @mention integration bindings (18.5.4 defaults)
    public static String AT_MENTION_IME_ACTIVE_BUNDLE_METHOD = "ah";
    public static String AT_MENTION_TEXT_CANDIDATES_UPDATED_METHOD = "K";
    public static String AT_MENTION_BUNDLE_WRAPPER_FIELD = "k";
    public static String AT_MENTION_WRAPPER_CONTROLLER_FIELD = "s";
    public static String AT_MENTION_WRAPPER_ACTIVE_METHOD = "p";
    public static String AT_MENTION_CONTROLLER_APPEND_METHOD = "c";
    public static String AT_MENTION_CANDIDATE_CLASS = "owu";
    public static String AT_MENTION_CANDIDATE_BUILDER_CLASS = "owr";


    private RamblerDynamicConfig() {
    }
}
