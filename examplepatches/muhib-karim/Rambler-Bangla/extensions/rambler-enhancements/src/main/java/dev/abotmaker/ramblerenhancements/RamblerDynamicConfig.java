package dev.abotmaker.ramblerenhancements;

/**
 * Patch-time feature flags and dynamically fingerprinted Gboard class/method/field bindings
 * (defaults match Gboard 18.5.4; {@code <clinit>} is rewritten at Morphe patch time).
 */
public final class RamblerDynamicConfig {
    // Feature selection flags (rewritten in <clinit> by selected patches)
    public static boolean FEATURE_WAVEFORM = false, FEATURE_CUSTOM_INSTRUCTIONS = false,
            FEATURE_PERSONAL_DICTIONARY = false, FEATURE_CONTACT_NAMES = false,
            FEATURE_CURSOR_EDITING = false, FEATURE_APP_CONTEXT = false,
            FEATURE_PRODUCTIVITY_TOOLS = false, FEATURE_BANGLA_LITE_SCRIPT = false,
            FEATURE_BANGLA_PHONETIC = false, FEATURE_RAMBLER_EXTRAS = false,
            FEATURE_HIDDEN_FLAGS = false, FEATURE_AT_MENTION_SUGGESTIONS = false,
            FEATURE_AMOLED_DARK_KEYBOARD = false, FEATURE_CLIPBOARD_REORDER = false,
            FEATURE_VOICE_ORB = false, FEATURE_ROW_SWIPE_UNDO = false,
            FEATURE_UNLIMITED_UNDO = false, FEATURE_UNLIMITED_TRANSLATE = false,
            FEATURE_SPELL_CHECKER_CHIPS = false, FEATURE_ACCESSIBILITY_MENU_FIX = false,
            FEATURE_PER_APP_AUTOCORRECT = false, FEATURE_BANGLA_AKKHOR_LAYOUT = false,
            FEATURE_BANGLA_RIDMIK_LAYOUTS = false, FEATURE_LIVE_THEMES = false;
    public static boolean OFFLINE_VOICE_DEV_BUILD = false;
    public static int AKKHOR_ZWNJ_VIEW_ID = 0x7F0B0006;

    // Flag class (oki in Gboard 18.5.4)
    public static String FLAG_NAME_FIELD = "a", FLAG_RECOMPUTE_METHOD = "x", FLAG_NOTIFY_METHOD = "t";

    // Hidden flag OVERRIDE layer (okf.g(olk.OVERRIDE) -> okp/okq.e(String, boolean))
    public static String HIDDEN_FLAG_FACTORY_CLASS = "okf", HIDDEN_FLAG_PRIORITY_CLASS = "olk",
            HIDDEN_FLAG_WRITER_FACTORY_METHOD = "g", HIDDEN_FLAG_SET_BOOL_METHOD = "e";

    // Waveform light bar (fkl / fkm) & AbstractRamblerUiController host view
    public static String DRAWABLE_SHADER_FIELD = "e", DRAWABLE_CORNER_RADIUS_FIELD = "h",
            SHADER_PROCESSING_FIELD = "l", SHADER_COLLAPSING_FIELD = "i",
            SHADER_EXIT_FADE_FIELD = "j", SHADER_GLOBAL_ALPHA_FIELD = "o",
            LEGACY_CONTROLLER_VIEW_FIELD = "e";

    // UserFeatureCache / MUSE_STATS / Protobuf
    public static String MODULE_LOAD_METHOD = "b", UFC_INTERFACE_CLASS = "see",
            UFC_FEATURE_ENUM_CLASS = "sdo", UFC_ENUM_FROM_ID_METHOD = "a",
            UFC_READ_METHOD = "c", UFC_UPDATE_METHOD = "n",
            FUNCTION_INTERFACE_CLASS = "wgh", MUSE_STATS_CLASS = "scf",
            MUSE_STATS_DEFAULT_FIELD = "a", MUSE_STATS_WORDS_FIELD = "b",
            MUSE_STATS_EXTRA_DELETE_FIELDS = "", MUSE_WORD_CLASS = "sce",
            MUSE_WORD_DEFAULT_FIELD = "a", MUSE_WORD_TEXT_FIELD = "b",
            PROTO_BASE_CLASS = "aaln", PROTO_BUILDER_CLASS = "aali",
            PROTO_LIST_CLASS = "aamd", PROTO_PARSE_METHOD = "t",
            PROTO_TO_BUILDER_METHOD = "o", PROTO_MUTABLE_COPY_METHOD = "E",
            BUILDER_COPY_ON_WRITE_METHOD = "t", BUILDER_BUILD_METHOD = "o",
            BUILDER_INSTANCE_FIELD = "b", LIST_IS_MODIFIABLE_METHOD = "c";

    // Gboard Preferences (qvt) & AndroidX Preference
    public static String PREFS_CLASS = "qvt", PREFS_GET_INSTANCE_METHOD = "I",
            PREFS_READ_STRING_METHOD = "d", PREFS_WRITE_STRING_METHOD = "i",
            PREF_CONTEXT_FIELD = "j", PREF_INTENT_FIELD = "s";

    // AgenticDictationExtension fields & InputConnection wrapper methods
    public static String AGENTIC_CONTEXT_FIELD = "b", AGENTIC_EDITOR_INFO_FIELD = "h",
            PCN_GET_EDITOR_INFO_METHOD = "k", PCN_PERFORM_ACTION_METHOD = "y",
            PCN_GET_SURROUNDING_METHOD = "l", PDX_BEFORE_CURSOR_METHOD = "n",
            PDX_AFTER_CURSOR_METHOD = "m";

    // Gboard Toolbar Access Point bindings
    public static String AP_CONTROLLER_CLASS = "mwv", AP_CONTROLLER_ORDER_HELPER_FIELD = "g",
            AP_CONTROLLER_REGISTER_METHOD = "g", AP_ORDER_HELPER_CLASS = "mwg",
            AP_ORDER_HELPER_CATALOG_FIELD = "c", AP_IMMUTABLE_SET_CLASS = "wpa",
            AP_IMMUTABLE_SET_COPY_METHOD = "n", AP_DESCRIPTOR_CLASS = "mtr",
            AP_DESCRIPTOR_BUILDER_FACTORY_METHOD = "c", AP_BUILDER_BASE_CLASS = "mtm",
            AP_BUILDER_CONCRETE_CLASS = "mtm", AP_BUILDER_TOKEN_METHOD = "l",
            AP_BUILDER_RUNNABLE_METHOD = "q", AP_BUILDER_BUILD_METHOD = "a",
            AP_BUILDER_ICON_FIELD = "c", AP_BUILDER_LABEL_FIELD = "d",
            AP_TO_BUILDER_METHOD = "d", AP_BUILDER_ICON_RES_METHOD = "i",
            AP_BUILDER_PRESS_KEY_METHOD = "p",
            AP_BUILDER_ACTIONS_FIELD = "a", AP_ACTION_ENUM_CLASS = "qae";

    // Spacebar long-press -> Rambler trigger bindings
    public static String SPACEBAR_LP_EVENT_GET_KEYDATA_METHOD = "g",
            SPACEBAR_LP_EVENT_ACTION_FIELD = "a", SPACEBAR_LP_KEYDATA_CODE_FIELD = "c",
            SPACEBAR_LP_KEYDATA_DATA_FIELD = "e", SPACEBAR_LP_EXT_GET_CONTEXT_METHOD = "ac",
            SPACEBAR_LP_AGENTIC_IS_ACTIVE_METHOD = "ag", SPACEBAR_LP_AGENTIC_TRIGGER_METHOD = "C",
            SPACEBAR_LP_AGENTIC_CLASS = "fhv", SPACEBAR_LP_AGENTIC_UI_MANAGER_FIELD = "c",
            SPACEBAR_LP_UI_MANAGER_GET_STATE_METHOD = "h";

    // Native Gboard suggestion-strip @mention integration bindings
    public static String AT_MENTION_IME_ACTIVE_BUNDLE_METHOD = "ah",
            AT_MENTION_TEXT_CANDIDATES_UPDATED_METHOD = "K",
            AT_MENTION_BUNDLE_WRAPPER_FIELD = "k", AT_MENTION_WRAPPER_CONTROLLER_FIELD = "s",
            AT_MENTION_WRAPPER_ACTIVE_METHOD = "p", AT_MENTION_CONTROLLER_APPEND_METHOD = "c",
            AT_MENTION_CANDIDATE_CLASS = "owu", AT_MENTION_CANDIDATE_BUILDER_CLASS = "owr",
            AT_MENTION_BUILDER_COPY_METHOD = "b", AT_MENTION_WRAPPER_KEYBOARD_FIELD = "d",
            AT_MENTION_KEYBOARD_GET_STATES_METHOD = "en",
            AT_MENTION_KEYBOARD_HAS_STATE_METHOD = "eA",
            AT_MENTION_KEYBOARD_CHANGE_STATE_METHOD = "ev";

    // Floating Voice Toolbar / Voice Orb IME language switching & native toolbar bindings
    public static String VOICE_ORB_IME_MANAGER_CLASS = "pga",
            VOICE_ORB_IME_MANAGER_GET_INSTANCE_METHOD = "F",
            VOICE_ORB_IME_MANAGER_GET_CURRENT_METHOD = "C",
            VOICE_ORB_IME_MANAGER_SWITCH_METHOD = "l",
            VOICE_ORB_ENABLED_ENTRIES_CLASS = "peu", VOICE_ORB_ENABLED_ENTRIES_METHOD = "a",
            VOICE_ORB_SWITCH_SOURCE_CLASS = "pfi", VOICE_ORB_SWITCH_SOURCE_FIELD = "c",
            VOICE_ORB_NATIVE_TOOLBAR_CLASS = "msg", VOICE_ORB_NATIVE_TOOLBAR_OPEN_METHOD = "p",
            VOICE_ORB_NATIVE_TOOLBAR_CLOSE_METHOD = "k";

    // Native Voice Toolbar Rambler+ parity bindings
    public static String VOICE_TOOLBAR_RAMBLER_SELECTOR_CLASS = "nca",
            VOICE_TOOLBAR_RAMBLER_SELECTOR_METHOD = "b", VOICE_TOOLBAR_EVENT_SOURCE_FIELD = "l",
            VOICE_TOOLBAR_ACCESS_POINT_SOURCE_CLASS = "mua",
            VOICE_TOOLBAR_ACCESS_POINT_SOURCE_FIELD = "a",
            VOICE_TOOLBAR_MODE_NOTIFICATION_GET_METHOD = "d",
            VOICE_TOOLBAR_MODE_NOTIFICATION_LIST_FIELD = "a",
            VOICE_TOOLBAR_MODE_NOTIFICATION_IS_RAMBLER_METHOD = "t",
            VOICE_TOOLBAR_MODE_NOTIFICATION_END_RAMBLER_METHOD = "g",
            VOICE_TOOLBAR_MODE_ENUM_CLASS = "mqz", VOICE_TOOLBAR_MODE_ENUM_VOICE_FIELD = "c";

    // Native Gboard UndoExtension / UndoStack / UndoRange bindings
    public static String UNDO_EXTENSION_CLASS = "ryr", UNDO_EXTENSION_STACK_FIELD = "c",
            UNDO_EXTENSION_SUSPENDED_FIELD = "f", UNDO_EXTENSION_STEP_METHOD = "u",
            UNDO_STACK_GET_RANGE_METHOD = "b", UNDO_RANGE_OLDER_FIELD = "b",
            UNDO_RANGE_NEWER_FIELD = "c", UNDO_RANGE_CURRENT_ID_FIELD = "d";

    // Standard Gboard LatinIme voice result bindings (Laaru / Laary), session params & Offline event fields
    public static String LATIN_IME_RESULT_LIST_FIELD = "b",
            LATIN_IME_TOKEN_TEXT_FIELD = "c",
            LATIN_IME_TOKEN_FINAL_FIELD = "d",
            LATIN_IME_TOKEN_PARTIAL_FIELD = "e",
            OFFLINE_EVENT_KEYDATA_FIELD = "b",
            OFFLINE_KEYDATA_CODE_FIELD = "c",
            SESSION_PARAMS_PRIMARY_LANG_FIELD = "b",
            SESSION_PARAMS_SECONDARY_LANGS_FIELD = "c",
            SESSION_PARAMS_JETSON_FIELD = "n",
            SESSION_PARAMS_BUILDER_CLASS = "ktg",
            SESSION_PARAMS_BUILDER_PRIMARY_FIELD = "a",
            SESSION_PARAMS_BUILDER_SECONDARY_FIELD = "b",
            SESSION_PARAMS_BUILDER_BUILD_METHOD = "a",
            LANGUAGE_TAG_CLASS = "sfc",
            LANGUAGE_TAG_FACTORY_METHOD = "f";

    // 3-Way VoiceSettingsFragment, SelectorWithWidgetPreference & VoiceIconAccessPointProviderModule bindings
    public static String PREF_FRAG_FIND_PREFERENCE_METHOD = "d",
            PREF_SET_SUMMARY_METHOD = "n",
            PREF_SET_ENABLED_METHOD = "L",
            PREF_FRAGMENT_FIELD = "t",
            SELECTOR_LISTENER_FIELD = "c",
            SELECTOR_EXTRA_CLICK_METHOD = "an",
            TWO_STATE_SET_CHECKED_METHOD = "k",
            VOICE_ICON_REFRESH_METHOD = "a",
            VOICE_ICON_CONTEXT_FIELD = "b",
            VOICE_ICON_STATE_FIELD = "d";

    // Avro Phonetic & Ridmik Fixed Layouts (LatinIme / AbstractIme / IImeDelegate) bindings
    public static String RIDMIK_IME_CONTEXT_FIELD = "C",
            RIDMIK_IME_DELEGATE_FIELD = "D",
            RIDMIK_IME_DEF_FIELD = "F",
            RIDMIK_IME_EDITOR_INFO_FIELD = "H",
            RIDMIK_IMEDEF_GROUP_FIELD = "h",
            RIDMIK_KBDGROUP_VARIANT_FIELD = "c",
            RIDMIK_KBDTYPE_NAME_FIELD = "m",
            RIDMIK_DELEGATE_SET_COMPOSING_METHOD = "t",
            RIDMIK_DELEGATE_COMMIT_TEXT_METHOD = "e",
            RIDMIK_DELEGATE_FINISH_COMPOSING_METHOD = "j",
            RIDMIK_DELEGATE_TEXT_CANDIDATES_UPDATED_METHOD = "w",
            RIDMIK_DELEGATE_APPEND_CANDIDATES_METHOD = "a",
            RIDMIK_DELEGATE_BEFORE_CURSOR_METHOD = "gh",
            RIDMIK_DELEGATE_AFTER_CURSOR_METHOD = "gg",
            RIDMIK_DELEGATE_REPLACE_TEXT_METHOD = "r";

    private RamblerDynamicConfig() {}
}
