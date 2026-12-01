package dev.abotmaker.ramblerenhancements;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertSame;

import org.junit.After;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.util.Arrays;
import java.util.List;

/**
 * Contract test for the six Gboard voice-dictionary / personalization flags Rambler forces.
 *
 * <p>All six are the flags upstream nl-morphe-patches'
 * {@code GboardRamblerDictionaryRuntime} supplies, so Gboard's own Voice correction list screen
 * and its Import/Export menu appear. Four were already handled by Rambler; the two
 * {@code enable_rambler_voice_correction_list_*} flags were missing and kept that UI hidden.</p>
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 33, manifest = Config.NONE)
public final class RamblerVoiceCorrectionFlagsTest {
    /** Exact spellings from upstream GboardRamblerDictionaryRuntime. */
    private static final List<String> FORCED_FLAGS = Arrays.asList(
            "enable_rambler_voice_correction_list_setting",
            "enable_rambler_voice_correction_list_import_export",
            RamblerFlagRuntime.SHOW_DICTIONARY_SETTINGS_FLAG,
            RamblerFlagRuntime.SHOW_CLEAR_ALL_FLAG,
            RamblerFlagRuntime.SEND_WORDS_FLAG,
            RamblerFlagRuntime.FEATURE_CACHE_FLAG);

    @After
    public void tearDown() {
        RamblerFlagRuntime.clearForTesting();
        RamblerDynamicConfig.FEATURE_PERSONAL_DICTIONARY = false;
        RamblerDynamicConfig.FLAG_NAME_FIELD = "a";
    }

    @Test
    public void flagConstantsMatchUpstreamSpelling() {
        assertEquals(
                "enable_rambler_voice_correction_list_setting",
                RamblerFlagRuntime.CORRECTION_LIST_SETTING_FLAG);
        assertEquals(
                "enable_rambler_voice_correction_list_import_export",
                RamblerFlagRuntime.CORRECTION_LIST_IMPORT_EXPORT_FLAG);
        assertEquals(
                "show_rambler_dict_settings",
                RamblerFlagRuntime.SHOW_DICTIONARY_SETTINGS_FLAG);
        assertEquals(
                "show_clear_all_corrected_words_settings",
                RamblerFlagRuntime.SHOW_CLEAR_ALL_FLAG);
        assertEquals(
                "enable_user_contact_biasing",
                RamblerFlagRuntime.SEND_WORDS_FLAG);
        assertEquals(
                "enable_user_feature_cache",
                RamblerFlagRuntime.FEATURE_CACHE_FLAG);
        assertEquals(6, FORCED_FLAGS.size());
    }

    @Test
    public void allSixVoiceDictionaryFlagsAreForcedToOne() {
        RamblerDynamicConfig.FLAG_NAME_FIELD = "flagName";
        RamblerDynamicConfig.FEATURE_PERSONAL_DICTIONARY = true;
        RamblerFlagRuntime.setUseDictionaryWordsOverrideForTesting(Boolean.TRUE);

        for (String flagName : FORCED_FLAGS) {
            assertSame(
                    flagName + " must be forced to TRUE",
                    Boolean.TRUE,
                    RamblerFlagRuntime.applyResolvedFlag(new FakeFlag(flagName), Boolean.FALSE));
        }
    }

    @Test
    public void unrelatedFlagsAndNonBooleanValuesAreLeftAlone() {
        RamblerDynamicConfig.FLAG_NAME_FIELD = "flagName";
        RamblerDynamicConfig.FEATURE_PERSONAL_DICTIONARY = true;

        assertSame(
                Boolean.FALSE,
                RamblerFlagRuntime.applyResolvedFlag(
                        new FakeFlag("enable_something_else"), Boolean.FALSE));

        Long nonBoolean = Long.valueOf(2L);
        assertSame(
                nonBoolean,
                RamblerFlagRuntime.applyResolvedFlag(
                        new FakeFlag(RamblerFlagRuntime.CORRECTION_LIST_SETTING_FLAG),
                        nonBoolean));
    }

    @Test
    public void flagsStayUntouchedWhenTheDictionaryPatchIsNotSelected() {
        RamblerDynamicConfig.FLAG_NAME_FIELD = "flagName";
        RamblerDynamicConfig.FEATURE_PERSONAL_DICTIONARY = false;

        for (String flagName : FORCED_FLAGS) {
            assertSame(
                    flagName + " must stay stock when the patch is not selected",
                    Boolean.FALSE,
                    RamblerFlagRuntime.applyResolvedFlag(new FakeFlag(flagName), Boolean.FALSE));
        }
    }

    @Test
    public void unresolvedFlagLayerLeavesEveryValueUnchanged() {
        // A flag instance with no String field at all: the flag layer cannot be resolved, so every
        // value must come back exactly as Gboard produced it - no forcing, no crash, no partial work.
        RamblerDynamicConfig.FEATURE_PERSONAL_DICTIONARY = true;

        for (String flagName : FORCED_FLAGS) {
            assertSame(
                    flagName + " must be unchanged when the flag layer cannot be resolved",
                    Boolean.FALSE,
                    RamblerFlagRuntime.applyResolvedFlag(new NamelessFlag(), Boolean.FALSE));
        }
    }

    /** Stand-in for Gboard's flag instance: its name lives in a String field called flagName. */
    private static final class FakeFlag {
        final String flagName;

        FakeFlag(String flagName) {
            this.flagName = flagName;
        }
    }

    /** Flag instance with no String field, so the flag layer must resolve to "unknown name". */
    private static final class NamelessFlag {
        final int rawValue = 0;
    }
}
