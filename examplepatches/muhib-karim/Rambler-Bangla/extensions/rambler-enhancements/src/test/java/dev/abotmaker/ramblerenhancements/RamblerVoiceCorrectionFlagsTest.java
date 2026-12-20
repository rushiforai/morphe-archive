package dev.abotmaker.ramblerenhancements;

import static org.junit.Assert.*;

import org.junit.*;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.util.*;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 33, manifest = Config.NONE)
public final class RamblerVoiceCorrectionFlagsTest {
    private static final List<String> FORCED_FLAGS = Arrays.asList(
            "enable_rambler_voice_correction_list_setting", "enable_rambler_voice_correction_list_import_export",
            RamblerFlagRuntime.SHOW_DICTIONARY_SETTINGS_FLAG, RamblerFlagRuntime.SHOW_CLEAR_ALL_FLAG,
            RamblerFlagRuntime.SEND_WORDS_FLAG, RamblerFlagRuntime.FEATURE_CACHE_FLAG);

    @After
    public void tearDown() {
        RamblerFlagRuntime.clearForTesting(); RamblerDynamicConfig.FEATURE_PERSONAL_DICTIONARY = false; RamblerDynamicConfig.FLAG_NAME_FIELD = "a";
    }

    @Test
    public void flagConstantsMatchUpstreamSpelling() {
        assertEquals("enable_rambler_voice_correction_list_setting", RamblerFlagRuntime.CORRECTION_LIST_SETTING_FLAG);
        assertEquals("enable_rambler_voice_correction_list_import_export", RamblerFlagRuntime.CORRECTION_LIST_IMPORT_EXPORT_FLAG);
        assertEquals("show_rambler_dict_settings", RamblerFlagRuntime.SHOW_DICTIONARY_SETTINGS_FLAG);
        assertEquals("show_clear_all_corrected_words_settings", RamblerFlagRuntime.SHOW_CLEAR_ALL_FLAG);
        assertEquals("enable_user_contact_biasing", RamblerFlagRuntime.SEND_WORDS_FLAG);
        assertEquals("enable_user_feature_cache", RamblerFlagRuntime.FEATURE_CACHE_FLAG);
        assertEquals(6, FORCED_FLAGS.size());
    }

    @Test
    public void allSixVoiceDictionaryFlagsAreForcedToOne() {
        RamblerDynamicConfig.FLAG_NAME_FIELD = "flagName"; RamblerDynamicConfig.FEATURE_PERSONAL_DICTIONARY = true;
        RamblerFlagRuntime.setUseDictionaryWordsOverrideForTesting(Boolean.TRUE);
        for (String f : FORCED_FLAGS) assertSame(Boolean.TRUE, RamblerFlagRuntime.applyResolvedFlag(new FakeFlag(f), Boolean.FALSE));
    }

    @Test
    public void unrelatedFlagsAndNonBooleanValuesAreLeftAlone() {
        RamblerDynamicConfig.FLAG_NAME_FIELD = "flagName"; RamblerDynamicConfig.FEATURE_PERSONAL_DICTIONARY = true;
        assertSame(Boolean.FALSE, RamblerFlagRuntime.applyResolvedFlag(new FakeFlag("enable_something_else"), Boolean.FALSE));
        Long nonBool = Long.valueOf(2L);
        assertSame(nonBool, RamblerFlagRuntime.applyResolvedFlag(new FakeFlag(RamblerFlagRuntime.CORRECTION_LIST_SETTING_FLAG), nonBool));
    }

    @Test
    public void flagsStayUntouchedWhenTheDictionaryPatchIsNotSelected() {
        RamblerDynamicConfig.FLAG_NAME_FIELD = "flagName"; RamblerDynamicConfig.FEATURE_PERSONAL_DICTIONARY = false;
        for (String f : FORCED_FLAGS) assertSame(Boolean.FALSE, RamblerFlagRuntime.applyResolvedFlag(new FakeFlag(f), Boolean.FALSE));
    }

    @Test
    public void unresolvedFlagLayerLeavesEveryValueUnchanged() {
        RamblerDynamicConfig.FEATURE_PERSONAL_DICTIONARY = true;
        for (String f : FORCED_FLAGS) assertSame(Boolean.FALSE, RamblerFlagRuntime.applyResolvedFlag(new NamelessFlag(), Boolean.FALSE));
    }

    private static final class FakeFlag { final String flagName; FakeFlag(String n) { flagName = n; } }
    private static final class NamelessFlag { @SuppressWarnings("unused") final int rawValue = 0; }
}
