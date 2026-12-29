/*
 * Copyright 2026 HushPine contributors
 * https://github.com/SysAdminDoc/HushPine
 */
package app.morphe.extension.pinedrama.popups;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.util.Arrays;
import java.util.Collections;

import app.morphe.extension.pinedrama.SettingsContextRule;
import app.morphe.extension.pinedrama.settings.Settings;
import app.morphe.extension.shared.settings.PausedProcess;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;

/** The popups Block popups names itself because PineDrama queues them without a label. */
@RunWith(RobolectricTestRunner.class)
public class PopupSwitchesTest {
    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();

    /** A popup layer task: its label, and the id of what raised it. */
    public static class Task {
        private final String label, trigger;
        Task(String label, String trigger) { this.label = label; this.trigger = trigger; }
        public String getElementLabel() { return label; }
        public String getTriggerId() { return trigger; }
    }

    public static final class WidgetTask extends Task implements PopupSwitches.WidgetPromptForTests {
        WidgetTask(String label, String trigger) { super(label, trigger); }
    }

    @Before @After public void emptyList() {
        PausedProcess.set(false);
        Settings.POPUP_LABEL_PICKS.save("");
        Settings.POPUP_LABEL_CATALOG.save("");
    }

    /** The rating sheet shows until it's ticked, and its first try puts it on the checklist. */
    @Test public void theRatingSheetJoinsTheChecklistAndStaysAwayOnceTicked() {
        assertFalse("it was dropped before anyone ticked it", PopupSwitches.dropRatingPrompt());
        assertEquals(Collections.singletonList(PopupSwitches.RATING_PROMPT), PopupLabelCatalog.labels());

        // The checklist saves a tick as the label's key.
        Settings.POPUP_LABEL_PICKS.save(PopupLabels.key(PopupLabelCatalog.labels().get(0)));
        assertTrue("a ticked rating sheet still shows", PopupSwitches.dropRatingPrompt());
    }

    /** A popup queued with only a trigger joins the checklist under it, and a tick stops it. */
    @Test public void aPopupWithNoLabelIsListedUnderWhatRaisedIt() {
        Task guide = new Task(null, "social_collaborative_collection_guide");
        assertFalse("it was dropped before anyone ticked it", PopupLabels.shouldDrop(guide));
        assertFalse(PopupLabels.shouldDrop(new Task(" ", "ug_feed_support_popup_trigger")));
        assertEquals(Arrays.asList("social_collaborative_collection_guide", "ug_feed_support_popup_trigger"),
                PopupLabelCatalog.labels());

        Settings.POPUP_LABEL_PICKS.save("social_collaborative_collection_guide");
        assertTrue("a ticked popup still shows", PopupLabels.shouldDrop(guide));
        assertFalse("another one went with it", PopupLabels.shouldDrop(new Task(null, "ug_feed_support_popup_trigger")));
    }

    @Test public void aLabelIsUsedBeforeTheTrigger() {
        PopupLabels.shouldDrop(new Task("friend_suggestions", "some_trigger"));
        assertEquals(Collections.singletonList("friend_suggestions"), PopupLabelCatalog.labels());
    }

    /** What the account has to answer stays, whichever of the two names says so. */
    @Test public void aPromptTheAccountHasToAnswerIsNeverListedByItsTrigger() {
        for (String trigger : new String[]{"pns_compliance_age_gate_trigger", "privacy_and_compliance_3p_ads_consent_prompt",
                "pns_compliance_recover_account_trigger", "91", "profile_view_did_appear", "", null}) {
            Settings.POPUP_LABEL_PICKS.save(trigger == null ? "" : trigger);
            assertFalse("dropped " + trigger, PopupLabels.shouldDrop(new Task(null, trigger)));
        }
        assertEquals(Collections.emptyList(), PopupLabelCatalog.labels());
    }

    /**
     * The labels and triggers PineDrama 48.3.4 gives these together. The label alone reads like any
     * other popup, or is only a number, and the trigger is what says the account has to answer.
     */
    @Test public void aHarmlessLabelDoesNotHideWhatRaisedThePopup() {
        String[][] prompts = {
                {"91", "account_91_one_click_login_profile"}, {"91", "account_91_one_click_login_inbox"},
                {"101", "account_101_inbox3p"},
                {"global_gradient_punish_warning", "pns_compliance_gradient_punish_warning_trigger"},
                {"store_region_changed_popup", "pns_compliance_store_region_change_trigger"}};
        for (String[] prompt : prompts) {
            Settings.POPUP_LABEL_PICKS.save(prompt[0]);
            assertFalse("dropped " + prompt[0], PopupLabels.shouldDrop(new Task(prompt[0], prompt[1])));
        }
        assertEquals(Collections.emptyList(), PopupLabelCatalog.labels());
    }

    /**
     * The personalized ads choice on 48.3.4. PineDrama's compliance service shows it, but neither
     * its label nor the trigger it's queued with says consent or compliance.
     */
    @Test public void theAdPersonalizationChoiceIsNeverListed() {
        String[][] prompts = {
                {"global_personalized_ad", "global_personalized_ad_ads_ad_gatekeeper_task"},
                {"global_personalized_ad", null}, {null, "global_personalized_ad_ads_ad_gatekeeper_task"}};
        for (String[] prompt : prompts) {
            Settings.POPUP_LABEL_PICKS.save("global_personalized_ad, global_personalized_ad_ads_ad_gatekeeper_task");
            assertFalse("dropped " + prompt[0] + " raised by " + prompt[1],
                    PopupLabels.shouldDrop(new Task(prompt[0], prompt[1])));
        }
        assertEquals(Collections.emptyList(), PopupLabelCatalog.labels());
    }

    /**
     * The sheet that has you link an account, on 48.3.4: labels 101 and 93, and the trigger unknown
     * when none of the three screens PineDrama names raised it.
     */
    @Test public void theAccountLinkingSheetIsNeverListedAsUnknown() {
        String[][] prompts = {{"101", "unknown"}, {"93", "unknown"}, {"101", "account_101_feed1pbind"},
                {"101", "account_101_profile3p"}, {"93", "account_93_profile"}, {"93", "account_93_feed3pbind"}};
        for (String[] prompt : prompts) {
            Settings.POPUP_LABEL_PICKS.save("unknown, " + prompt[0] + ", " + prompt[1]);
            assertFalse("dropped " + prompt[0] + " raised by " + prompt[1],
                    PopupLabels.shouldDrop(new Task(prompt[0], prompt[1])));
        }
        assertEquals(Collections.emptyList(), PopupLabelCatalog.labels());
    }

    /** A list an older build saved loses what wouldn't be listed today, so it can't be ticked. */
    @Test public void anOlderListLosesNamesThatSayNothing() {
        Settings.POPUP_LABEL_CATALOG.save("91\n101\nunknown\nglobal_personalized_ad\nfriend_suggestions\n477");
        assertEquals(Collections.singletonList("friend_suggestions"), PopupLabelCatalog.labels());
    }

    /** A number names nothing: with no trigger beside it there's no telling what the popup asks. */
    @Test public void aLabelThatIsOnlyANumberIsNeverListed() {
        for (String trigger : new String[]{"", null}) {
            Settings.POPUP_LABEL_PICKS.save("91");
            assertFalse("dropped 91 with the trigger " + trigger, PopupLabels.shouldDrop(new Task("91", trigger)));
        }
        assertEquals(Collections.emptyList(), PopupLabelCatalog.labels());
        // A name no other test uses: each is only put on the list the first time the process sees it.
        PopupLabels.shouldDrop(new Task("12", "social_bb_archive_reminder_popup"));
        assertEquals(Collections.singletonList("social_bb_archive_reminder_popup"), PopupLabelCatalog.labels());
    }

    /**
     * PineDrama's own widget offer has no name at all, and the one shared with TikTok has a label
     * and a trigger once the server turns those on.
     */
    @Test public void bothWidgetOffersAreOneEntry() {
        WidgetTask own = new WidgetTask(null, null),
                shared = new WidgetTask("drama_widget_install_guide", "drama_inner_feed_exit_widget_install_guide");
        assertFalse(PopupLabels.shouldDrop(own));
        assertFalse(PopupLabels.shouldDrop(shared));
        assertEquals(Collections.singletonList(PopupSwitches.WIDGET_PROMPT), PopupLabelCatalog.labels());
        Settings.POPUP_LABEL_PICKS.save(PopupLabels.key(PopupSwitches.WIDGET_PROMPT));
        assertTrue(PopupLabels.shouldDrop(own));
        assertTrue(PopupLabels.shouldDrop(shared));
    }

    /** With HushPine paused PineDrama shows what it would without it. */
    @Test public void aPausedHushPineLeavesTheRatingSheetAlone() {
        Settings.POPUP_LABEL_PICKS.save(PopupLabels.key(PopupSwitches.RATING_PROMPT));
        PausedProcess.set(true);
        assertFalse(PopupSwitches.dropRatingPrompt());
    }
}
