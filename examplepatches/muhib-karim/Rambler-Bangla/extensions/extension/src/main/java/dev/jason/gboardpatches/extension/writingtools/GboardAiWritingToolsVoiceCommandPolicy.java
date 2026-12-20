package dev.jason.gboardpatches.extension.writingtools;

import java.util.*;

public final class GboardAiWritingToolsVoiceCommandPolicy {
    public static final String VOICE_COMMAND_LANGUAGES_FLAG = "writing_tools_voice_commands_i18n_languages",
            MODELESS_SMART_EDIT_FLAG = "enable_nga_lab_modeless_smartedit",
            MODELESS_SMART_EDIT_REGEX_VERSION_FLAG = "nga_lab_modeless_smartedit_regex_version",
            UNKNOWN_CLIENT_TYPE = "CLIENT_TYPE_UNKNOWN", SMART_DICTATION_CLIENT_TYPE = "CLIENT_TYPE_SMART_DICTATION",
            DEFAULT_REGEX_VERSION = "v3";
    private static final List<String> REQUIRED_LANGUAGES = Collections.unmodifiableList(Arrays.asList("de", "es", "fr", "it", "ja"));

    private GboardAiWritingToolsVoiceCommandPolicy() {}

    public static List<String> mergeRequiredLanguages(List<String> orig) {
        if (orig == null || orig.containsAll(REQUIRED_LANGUAGES)) return orig;
        List<String> merged = new ArrayList<>(orig);
        for (String lang : REQUIRED_LANGUAGES) if (!merged.contains(lang)) merged.add(lang);
        return merged;
    }

    public static boolean shouldPromoteUnknownClientType(boolean en, boolean stock, String t) { return en && !stock && UNKNOWN_CLIENT_TYPE.equals(t); }
    public static boolean isSmartDictationClientType(String type) { return SMART_DICTATION_CLIENT_TYPE.equals(type); }
    public static boolean shouldRetryGenAiManager(boolean en, boolean smart, boolean miss, boolean init, boolean tried) { return en && smart && miss && init && !tried; }
    public static boolean shouldPromoteModulePredicate(boolean en, String f, boolean stock) { return en && !stock && MODELESS_SMART_EDIT_FLAG.equals(f); }
    public static boolean shouldPromoteCommandAmbiguityCapability(boolean en, boolean stock) { return en && !stock; }
    public static Object maybeOverrideClassifierModelessFlag(boolean en, Object stock) { return en && Boolean.FALSE.equals(stock) ? Boolean.TRUE : stock; }
    public static Object maybeOverrideRegexVersion(boolean en, Object stock) { return en && stock instanceof String s && s.isEmpty() ? DEFAULT_REGEX_VERSION : stock; }
}
