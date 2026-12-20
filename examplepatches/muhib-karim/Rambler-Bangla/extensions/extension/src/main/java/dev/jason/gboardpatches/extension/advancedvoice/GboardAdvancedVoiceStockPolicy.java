package dev.jason.gboardpatches.extension.advancedvoice;

import java.util.*;

/** Typed stock capability policy for the formal Gboard 18.0.3 release. */
public final class GboardAdvancedVoiceStockPolicy {
    public static final String ENABLE_NGA_FLAG = "enable_nga",
            ENABLE_ADVANCED_FEATURES_FLAG = "enable_advanced_features_in_consolidated_sd_stack",
            ENABLE_DICTATION_SPLIT_INSTALL_FLAG = "enable_dictation_feature_split_install",
            HANDLE_FALLBACK_INSIDE_SD_STACK_FLAG = "handle_fallback_inside_sd_stack",
            ENABLE_STICKY_MIC_BACKGROUND_FLAG = "enable_sticky_mic_background",
            ENABLE_SODA_LONGFORM_EXPERIMENT_FLAG = "enable_soda_longform_experiment",
            ENABLE_S3_AS_FALLBACK_FLAG = "enable_s3_as_fallback_in_smart_dictation",
            CACHE_AND_COALESCE_SBG_AVAILABILITY_CHECKS_FLAG = "cache_and_coalesce_sbg_availability_checks";
    private static final Set<String> STOCK_FLAGS = Collections.unmodifiableSet(new HashSet<>(Arrays.asList(
            ENABLE_NGA_FLAG, ENABLE_ADVANCED_FEATURES_FLAG, ENABLE_DICTATION_SPLIT_INSTALL_FLAG, HANDLE_FALLBACK_INSIDE_SD_STACK_FLAG,
            ENABLE_STICKY_MIC_BACKGROUND_FLAG, ENABLE_SODA_LONGFORM_EXPERIMENT_FLAG, ENABLE_S3_AS_FALLBACK_FLAG, CACHE_AND_COALESCE_SBG_AVAILABILITY_CHECKS_FLAG)));
    private GboardAdvancedVoiceStockPolicy() {}

    public static Object maybeForceStockFlag(String flagName, Object orig) { return maybeForceStockFlag(flagName, orig, false); }
    public static Object maybeForceStockFlag(String flagName, Object orig, boolean rambler) {
        return !rambler && STOCK_FLAGS.contains(flagName) && orig instanceof Boolean ? Boolean.TRUE : orig;
    }
    public static boolean isTargetFlagName(String flagName) { return STOCK_FLAGS.contains(flagName); }
}
