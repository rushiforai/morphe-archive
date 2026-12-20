package dev.jason.gboardpatches.extension.advancedvoice;

import java.util.*;

public final class GboardAdvancedVoicePolicy {
    public static final String ENABLE_NGA_FLAG = "enable_nga",
            ENABLE_ADVANCED_FEATURES_FLAG = "enable_advanced_features_in_consolidated_sd_stack",
            ENABLE_DICTATION_SPLIT_INSTALL_FLAG = "enable_dictation_feature_split_install",
            HANDLE_FALLBACK_INSIDE_SD_STACK_FLAG = "handle_fallback_inside_sd_stack",
            ENABLE_STICKY_MIC_BACKGROUND_FLAG = "enable_sticky_mic_background",
            ENABLE_SODA_LONGFORM_EXPERIMENT_FLAG = "enable_soda_longform_experiment";
    private static final Set<String> FLAGS = new HashSet<>(Arrays.asList(ENABLE_NGA_FLAG, ENABLE_ADVANCED_FEATURES_FLAG,
            ENABLE_DICTATION_SPLIT_INSTALL_FLAG, HANDLE_FALLBACK_INSIDE_SD_STACK_FLAG, ENABLE_STICKY_MIC_BACKGROUND_FLAG, ENABLE_SODA_LONGFORM_EXPERIMENT_FLAG));
    private GboardAdvancedVoicePolicy() {}

    public static Object maybeForceFlag(String f, Object orig) { return FLAGS.contains(f) && Boolean.FALSE.equals(orig) ? Boolean.TRUE : orig; }
    public static boolean shouldPromoteNativeReadiness(Object orig, boolean loaded) { return Boolean.FALSE.equals(orig) && loaded; }
    public static Object maybeEnableExactZhTwFormatter(Locale loc, boolean stockDis, Object origDis) {
        return loc != null && "zh-TW".equals(loc.toLanguageTag()) && !stockDis && Boolean.TRUE.equals(origDis) ? Boolean.FALSE : origDis;
    }
}
