package dev.abotmaker.ramblerenhancements;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageInfo;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;

/** Who gets Rambler turned on, who gets asked, and who must not notice anything. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34)
public class RamblerBaseFeaturesTest {
    private static final String OTHER = "other";
    private static final String NONE = "none";
    private Context context;
    private String basePack;
    private boolean writingTools;
    private boolean dictionary;
    private boolean productivity;

    @Before
    public void setUp() {
        context = RuntimeEnvironment.getApplication();
        basePack = RamblerDynamicConfig.BASE_PACK;
        writingTools = RamblerDynamicConfig.FEATURE_WRITING_TOOLS;
        dictionary = RamblerDynamicConfig.FEATURE_PERSONAL_DICTIONARY;
        productivity = RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS;
        RamblerDynamicConfig.FEATURE_WRITING_TOOLS = true;
        RamblerDynamicConfig.FEATURE_PERSONAL_DICTIONARY = true;
        RamblerBaseFeatures.clearForTesting();
    }

    @After
    public void tearDown() {
        RamblerDynamicConfig.BASE_PACK = basePack;
        RamblerDynamicConfig.FEATURE_WRITING_TOOLS = writingTools;
        RamblerDynamicConfig.FEATURE_PERSONAL_DICTIONARY = dictionary;
        RamblerDynamicConfig.FEATURE_PRODUCTIVITY_TOOLS = productivity;
        RamblerBaseFeatures.clearForTesting();
    }

    private void updatedBefore() {
        PackageInfo info = Shadows.shadowOf(context.getPackageManager())
                .getInternalMutablePackageInfo(context.getPackageName());
        info.firstInstallTime = 1_000L;
        info.lastUpdateTime = 2_000L;
    }

    private RamblerEnhancementsActivity openHub() {
        return Robolectric.buildActivity(RamblerEnhancementsActivity.class,
                new Intent(context, RamblerEnhancementsActivity.class)).setup().get();
    }

    @Test
    public void onlyOurOwnBuildTurnsItselfOn() {
        for (boolean fresh : new boolean[]{true, false}) {
            for (boolean used : new boolean[]{true, false}) {
                assertEquals(fresh || used, RamblerBaseFeatures.startsTurnedOn(true, fresh, used));
                assertFalse(RamblerBaseFeatures.startsTurnedOn(false, fresh, used));
            }
        }
        for (String pack : new String[]{RamblerBaseFeatures.PACK_GBOARDWU, OTHER, NONE}) {
            RamblerDynamicConfig.BASE_PACK = pack;
            assertFalse(RamblerBaseFeatures.leadsVoice(context));
            assertFalse(RamblerBaseFeatures.leadsRewrite(context));
        }
    }

    @Test
    public void otherPacksKeepTheirOwnAiAndDictionarySettings() {
        for (String pack : new String[]{RamblerBaseFeatures.PACK_GBOARDWU, OTHER, NONE}) {
            RamblerDynamicConfig.BASE_PACK = pack;
            assertTrue(RamblerBaseFeatures.isBaseFlag(context, "enable_agentic_dictation"));
            assertFalse(RamblerBaseFeatures.isBaseFlag(context, "writing_tools"));
            assertFalse(RamblerBaseFeatures.isBaseFlag(context, "writing_tools_v2_backend_type"));
            assertFalse(RamblerBaseFeatures.isBaseFlag(context, "writing_helper_model_version"));
            assertFalse(RamblerBaseFeatures.isBaseFlag(context, "enable_rambler_voice_correction_list_setting"));
            assertFalse(RamblerBaseFeatures.shouldUnlockVoice(context));
        }
        RamblerDynamicConfig.BASE_PACK = RamblerBaseFeatures.PACK_STANDALONE;
        assertTrue(RamblerBaseFeatures.isBaseFlag(context, "writing_tools"));
        assertTrue(RamblerBaseFeatures.isBaseFlag(context, "enable_rambler_voice_correction_list_setting"));
        assertFalse(RamblerBaseFeatures.isBaseFlag(context, "some_other_flag"));
        RamblerDynamicConfig.FEATURE_WRITING_TOOLS = false;
        assertFalse(RamblerBaseFeatures.isBaseFlag(context, "writing_tools"));
    }

    private void gboardWuWith(String... marks) {
        RamblerDynamicConfig.BASE_PACK = RamblerBaseFeatures.PACK_GBOARDWU;
        Bundle bundle = new Bundle();
        for (String mark : marks) {
            bundle.putBoolean(mark, true);
        }
        Shadows.shadowOf(context.getPackageManager())
                .getInternalMutablePackageInfo(context.getPackageName())
                .applicationInfo.metaData = bundle;
        RamblerBaseFeatures.clearForTesting();
    }

    @Test
    public void fillsInForTheGboardWuPatchesThatWereNotPicked() {
        gboardWuWith(RamblerBaseFeatures.META_FILLS_IN);
        assertTrue(RamblerBaseFeatures.shouldUnlock(context, "enable_agentic_dictation"));
        assertTrue(RamblerBaseFeatures.isBaseFlag(context, "writing_tools"));
        assertTrue(RamblerBaseFeatures.shouldUnlock(context, "writing_tools"));
        assertTrue(RamblerBaseFeatures.isBaseFlag(
                context, "enable_rambler_voice_correction_list_setting"));
        assertEquals(2, RamblerFlagRuntime.rewriteHandler(1));
        assertEquals(true, RamblerBaseFeatures.isRamblerOn(context));
    }

    @Test
    public void gboardWusOwnVoiceAndRewritePatchesStayInCharge() {
        gboardWuWith(RamblerBaseFeatures.META_FILLS_IN, RamblerBaseFeatures.META_GBOARDWU_VOICE);
        assertFalse(RamblerBaseFeatures.shouldUnlock(context, "enable_agentic_dictation"));
        assertTrue(RamblerBaseFeatures.shouldUnlock(context, "writing_tools"));

        gboardWuWith(RamblerBaseFeatures.META_FILLS_IN, RamblerBaseFeatures.META_GBOARDWU_REWRITE);
        assertTrue(RamblerBaseFeatures.shouldUnlock(context, "enable_agentic_dictation"));
        assertFalse(RamblerBaseFeatures.isBaseFlag(context, "writing_tools"));
        assertEquals(1, RamblerFlagRuntime.rewriteHandler(1));
    }

    @Test
    public void gboardWuWithItsPackageRenameIsLeftAlone() {
        gboardWuWith();
        assertFalse(RamblerBaseFeatures.shouldUnlock(context, "enable_agentic_dictation"));
        assertFalse(RamblerBaseFeatures.isBaseFlag(context, "writing_tools"));
        assertFalse(RamblerBaseFeatures.isBaseFlag(
                context, "enable_rambler_voice_correction_list_setting"));
        assertEquals(1, RamblerFlagRuntime.rewriteHandler(1));
    }

    @Test
    public void addingAGboardWuPatchLaterKeepsRamblerOn() {
        RamblerDynamicConfig.BASE_PACK = RamblerBaseFeatures.PACK_STANDALONE;
        assertTrue(RamblerBaseFeatures.shouldUnlockVoice(context));
        updatedBefore();
        gboardWuWith(RamblerBaseFeatures.META_FILLS_IN);
        assertTrue(RamblerBaseFeatures.shouldUnlock(context, "enable_agentic_dictation"));
        assertTrue(RamblerBaseFeatures.shouldUnlock(context, "writing_tools"));
    }

    @Test
    public void unlockedValuesKeepTheirType() {
        assertEquals(true, RamblerBaseFeatures.unlockedValue("enable_agentic_dictation", false));
        assertEquals(false, RamblerBaseFeatures.unlockedValue("enable_on_device_proofread", true));
        assertEquals(2L, RamblerBaseFeatures.unlockedValue("ad_activation_type", 0L));
        assertEquals(1L, RamblerBaseFeatures.unlockedValue("writing_tools_v2_backend_type", 3L));
        String delay = "agentic_dictation_deactivation_delay_ms";
        assertEquals(250L, RamblerBaseFeatures.unlockedValue(delay, 0L));
        assertEquals(900L, RamblerBaseFeatures.unlockedValue(delay, 900L));
        assertEquals("*", RamblerBaseFeatures.unlockedValue(
                "writing_helper_supported_language_tags", "en-US"));
        assertEquals("202504090000_writing_tools_config", RamblerBaseFeatures.unlockedValue(
                "writing_helper_model_version", "old"));
        assertNull(RamblerBaseFeatures.unlockedValue("writing_helper_model_version", null));
        assertEquals(2, RamblerBaseFeatures.rewriteHandler(1));
        assertEquals(3, RamblerBaseFeatures.rewriteHandler(3));
    }

    @Test
    public void startCardOnlyHelpsPeopleWhoHaveNotDictated() {
        RamblerBaseFeatures.StartCard none = RamblerBaseFeatures.StartCard.NONE;
        assertEquals(RamblerBaseFeatures.StartCard.WELCOME,
                RamblerBaseFeatures.startCard(true, false, true, false, false));
        assertEquals(RamblerBaseFeatures.StartCard.RAMBLER_OFF,
                RamblerBaseFeatures.startCard(false, false, false, false, false));
        // Existing users: has dictated, updated the app, closed the card, or state unknown.
        assertEquals(none, RamblerBaseFeatures.startCard(true, true, true, false, false));
        assertEquals(none, RamblerBaseFeatures.startCard(false, true, false, false, false));
        assertEquals(none, RamblerBaseFeatures.startCard(true, false, false, false, false));
        assertEquals(none, RamblerBaseFeatures.startCard(true, false, true, false, true));
        assertEquals(none, RamblerBaseFeatures.startCard(false, false, true, true, false));
        assertEquals(none, RamblerBaseFeatures.startCard(null, false, true, false, false));
    }

    @Test
    public void olderGboardWuIsLeftAlone() {
        RamblerDynamicConfig.BASE_PACK = RamblerBaseFeatures.PACK_GBOARDWU;
        RamblerBaseFeatures.gboardWuUsesGboardsChoiceForTesting = false;
        assertNull(RamblerBaseFeatures.isRamblerOn(context));
        assertEquals(RamblerBaseFeatures.StartCard.NONE, RamblerBaseFeatures.startCard(context));
    }

    @Test
    public void newUserIsWelcomedOnceAndTakenToTheTryBox() {
        RamblerDynamicConfig.BASE_PACK = RamblerBaseFeatures.PACK_STANDALONE;
        assertTrue(RamblerBaseFeatures.shouldUnlockVoice(context));
        RamblerEnhancementsActivity activity = openHub();
        View card = activity.getContentContainerForTesting().findViewWithTag("hub_welcome_card");
        assertNotNull(card);
        card.findViewWithTag("hub_start_action").performClick();
        assertEquals(View.GONE, card.getVisibility());
        TextView input = activity.getContentContainerForTesting().findViewWithTag("try_sandbox_input");
        assertEquals(View.VISIBLE, ((View) input.getParent()).getVisibility());
        assertEquals(RamblerText.get(activity, R.string.rambler_start_welcome_title),
                input.getHint().toString());
        assertNull(openHub().getContentContainerForTesting().findViewWithTag("hub_welcome_card"));
    }

    @Test
    public void turnedOnStateSurvivesTheFirstUpdate() {
        RamblerDynamicConfig.BASE_PACK = RamblerBaseFeatures.PACK_STANDALONE;
        assertTrue(RamblerBaseFeatures.shouldUnlockVoice(context));
        updatedBefore();
        RamblerBaseFeatures.clearForTesting();
        assertTrue(RamblerBaseFeatures.shouldUnlockVoice(context));
    }

    @Test
    public void existingInstallIsAskedInsteadOfChanged() {
        RamblerDynamicConfig.BASE_PACK = RamblerBaseFeatures.PACK_STANDALONE;
        updatedBefore();
        assertFalse(RamblerBaseFeatures.shouldUnlockVoice(context));
        assertEquals(1, RamblerFlagRuntime.rewriteHandler(1));
        RamblerEnhancementsActivity activity = openHub();
        View card = activity.getContentContainerForTesting().findViewWithTag("hub_rambler_off_card");
        assertNotNull(card);
        card.findViewWithTag("hub_start_dismiss").performClick();
        assertNull(openHub().getContentContainerForTesting().findViewWithTag("hub_rambler_off_card"));
        assertFalse(RamblerBaseFeatures.shouldUnlockVoice(context));
    }
}
