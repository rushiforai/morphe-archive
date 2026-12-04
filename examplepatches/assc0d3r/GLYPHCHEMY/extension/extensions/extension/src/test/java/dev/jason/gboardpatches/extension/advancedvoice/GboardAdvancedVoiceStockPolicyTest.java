package dev.jason.gboardpatches.extension.advancedvoice;

import org.junit.Assert;
import org.junit.Test;

public final class GboardAdvancedVoiceStockPolicyTest {
    @Test
    public void formalBooleanFlagsAreEnabledWithStrictTyping() {
        String[] flags = new String[] {
                GboardAdvancedVoiceStockPolicy.ENABLE_NGA_FLAG,
                GboardAdvancedVoiceStockPolicy.ENABLE_ADVANCED_FEATURES_FLAG,
                GboardAdvancedVoiceStockPolicy.ENABLE_DICTATION_SPLIT_INSTALL_FLAG,
                GboardAdvancedVoiceStockPolicy.HANDLE_FALLBACK_INSIDE_SD_STACK_FLAG,
                GboardAdvancedVoiceStockPolicy.ENABLE_STICKY_MIC_BACKGROUND_FLAG,
                GboardAdvancedVoiceStockPolicy.ENABLE_SODA_LONGFORM_EXPERIMENT_FLAG,
                GboardAdvancedVoiceStockPolicy.ENABLE_S3_AS_FALLBACK_FLAG,
                GboardAdvancedVoiceStockPolicy.CACHE_AND_COALESCE_SBG_AVAILABILITY_CHECKS_FLAG
        };
        for (String flag : flags) {
            Assert.assertSame(Boolean.TRUE,
                    GboardAdvancedVoiceStockPolicy.maybeForceStockFlag(
                            flag, Boolean.FALSE));
        }
        Object wrongType = "false";
        Assert.assertSame(wrongType,
                GboardAdvancedVoiceStockPolicy.maybeForceStockFlag(
                        flags[0], wrongType));
    }

    @Test
    public void ramblerSelectionKeepsAdvancedVoiceFlagsAtTheirStockValues() {
        String[] flags = new String[] {
                GboardAdvancedVoiceStockPolicy.ENABLE_NGA_FLAG,
                GboardAdvancedVoiceStockPolicy.ENABLE_ADVANCED_FEATURES_FLAG,
                GboardAdvancedVoiceStockPolicy.ENABLE_DICTATION_SPLIT_INSTALL_FLAG,
                GboardAdvancedVoiceStockPolicy.HANDLE_FALLBACK_INSIDE_SD_STACK_FLAG,
                GboardAdvancedVoiceStockPolicy.ENABLE_STICKY_MIC_BACKGROUND_FLAG,
                GboardAdvancedVoiceStockPolicy.ENABLE_SODA_LONGFORM_EXPERIMENT_FLAG,
                GboardAdvancedVoiceStockPolicy.ENABLE_S3_AS_FALLBACK_FLAG,
                GboardAdvancedVoiceStockPolicy.CACHE_AND_COALESCE_SBG_AVAILABILITY_CHECKS_FLAG
        };
        for (String flag : flags) {
            Assert.assertSame(Boolean.FALSE,
                    GboardAdvancedVoiceStockPolicy.maybeForceStockFlag(
                            flag, Boolean.FALSE, true));
        }
    }
}
