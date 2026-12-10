/*
 * Original HushPinterest implementation, 2026.
 * Copyright 2026 HushPinterest contributors
 * https://github.com/SysAdminDoc/HushPinterest
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.hushpinterest.extension.pinterest.ui;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import app.hushpinterest.extension.pinterest.settings.Settings;
import app.hushpinterest.extension.shared.SettingsContextRule;
import app.hushpinterest.extension.shared.settings.HushPinterestPause;
import app.hushpinterest.extension.shared.settings.PauseForTests;

/**
 * Hide tips and tooltips (#48): which experiences Pinterest's server hands the app read as tips, and
 * what the store and the code that shows one get back. Names are the ones 14.46.0's enums carry.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30)
public class EducationTipsTest {
    @Rule public final SettingsContextRule context = new SettingsContextRule();

    /** An experience the server sent, by the names the patch's stubs read. */
    private static final class Experience {
        final String name, display;

        Experience(String name, String display) {
            this.name = name;
            this.display = display;
        }
    }

    @Before public void on() {
        Settings.HIDE_TIPS.save(true);
        EducationTips.namesForTests = new EducationTips.Names() {
            @Override public String experience(Object model) { return ((Experience) model).name; }
            @Override public String display(Object model) { return ((Experience) model).display; }
        };
    }

    @After public void restore() {
        EducationTips.namesForTests = null;
        PauseForTests.resume();
        Settings.HIDE_TIPS.resetToDefault();
        Settings.HIDE_SAVE_BUTTON_HINT.resetToDefault();
    }

    @Test public void howToTipsAreTips() {
        assertTrue("the hint on the Save button", EducationTips.isTip("ANDROID_SABR_SAVE_FOR_LATER_TOOLTIP", "TOOLTIP"));
        assertTrue("any tooltip, whatever it's called", EducationTips.isTip("ANDROID_BOARD_MORE_IDEAS_TAB", "TOOLTIP"));
        assertTrue(EducationTips.isTip("ANDROID_CREATOR_HUB_UPSELL_TOOLTIP", null));
        assertTrue("a guide", EducationTips.isTip("ANDROID_HOMEFEED_TUNER", "GUIDE"));
        assertTrue(EducationTips.isTip("ANDROID_BOARD_INVITE_EDUCATION_ACTIONUPSELL", "MODAL"));
        assertTrue("a first-run tour shown again", EducationTips.isTip("ANDROID_RENUX_HOMEFEED", "FULL_SCREEN_TAKEOVER"));
        assertTrue(EducationTips.isTip("android_quick_save_board_create_edu", "upsell"));
    }

    @Test public void consentAccountAndSetupPromptsStay() {
        assertFalse("a cookie banner", EducationTips.isTip("ANDROID_COOKIE_CONSENT_TOOLTIP", "TOOLTIP"));
        assertFalse(EducationTips.isTip("UPSELL_PAID_PARTNERSHIP_LEGAL_PRIVACY_CONSENT", "TOOLTIP"));
        assertFalse(EducationTips.isTip("HOMEFEED_AMAZON_STOREFRONT_CONSENT_UPDATED_UPSELL", "MODAL"));
        assertFalse("new-account setup", EducationTips.isTip("ANDROID_NUX_START", "NUX"));
        assertFalse("surveys have their own switch", EducationTips.isTip("ANDROID_PIN_SURVEY_TOOLTIP", "SURVEY"));
        assertFalse(EducationTips.isTip("ANDROID_TEEN_SAFETY_EDUCATION", "MODAL"));
        assertFalse(EducationTips.isTip("ANDROID_PASSWORD_RESET_GUIDE", "GUIDE"));
        assertFalse(EducationTips.isTip("ANDROID_PHONE_NUMBER", "PHONE_NUMBER_COLLECTION_MODAL"));
    }

    @Test public void anythingElseOrUnreadableStays() {
        assertFalse(EducationTips.isTip(null, null));
        assertFalse("a banner that isn't a tip", EducationTips.isTip("ANDROID_LIVE_APPLICATION_UPSELL_BANNER", "BANNER"));
        assertFalse(EducationTips.isTip("ANDROID_REPIN_ANIMATION_AFTER_SAVE", null));
        assertTrue("whole words only, so PAGE isn't AGE", EducationTips.isTip("ANDROID_HOMEFEED_PAGE_TOOLTIP", null));
    }

    @Test public void theInvitePopUpAfterASaveIsTurnedDown() {
        assertTrue("Invite collaborators after a save", EducationTips.isTip("ANDROID_POST_REPIN_BOARD_UPSELL", "UPSELL"));
        assertTrue("the same after making a board", EducationTips.isTip("ANDROID_POST_REPIN_BOARD_UPSELL_POST_CREATE", null));
        assertTrue("board invite nudges", EducationTips.isTip("ANDROID_BOARD_PREVIEW_INVITE_UPSELL", "BANNER"));
        assertTrue(EducationTips.isTip("ANDROID_BOARDLESS_PREVIEW_INVITE_UPSELL", null));
        assertFalse("an invite that isn't an upsell stays", EducationTips.isTip("ANDROID_NAG_INVITER", "MODAL"));
        assertFalse("other upsells stay", EducationTips.isTip("ANDROID_PUSH_RESUB_UPSELL_AFTER_SAVE", "MODAL"));
    }

    @Test public void theStoreAnswersNothingForATip() {
        Experience tip = new Experience("ANDROID_SABR_SAVE_FOR_LATER_TOOLTIP", "TOOLTIP");
        Experience banner = new Experience("ANDROID_LIVE_APPLICATION_UPSELL_BANNER", "BANNER");
        assertNull(EducationTips.kept(tip));
        assertSame(banner, EducationTips.kept(banner));
        assertNull(EducationTips.kept(null));
        assertTrue(EducationTips.decline(tip));
        assertFalse(EducationTips.decline(banner));
        assertFalse(EducationTips.decline(null));
    }

    @Test public void offOrPausedEverythingStays() {
        Experience tip = new Experience("ANDROID_SABR_SAVE_FOR_LATER_TOOLTIP", "TOOLTIP");
        Settings.HIDE_TIPS.save(false);
        assertSame(tip, EducationTips.kept(tip));
        assertFalse(EducationTips.decline(tip));
        Settings.HIDE_TIPS.save(true);
        PauseForTests.pause(HushPinterestPause.Reason.SWITCH);
        assertSame(tip, EducationTips.kept(tip));
        assertFalse(EducationTips.decline(tip));
    }

    @Test public void theSaveButtonHintSwitchTurnsDownThatHintAndNoOtherTip() {
        Settings.HIDE_TIPS.save(false);
        Settings.HIDE_SAVE_BUTTON_HINT.save(true);
        Experience hint = new Experience("ANDROID_SABR_SAVE_FOR_LATER_TOOLTIP", "TOOLTIP");
        assertNull("the store answers nothing for the Save button hint", EducationTips.kept(hint));
        assertTrue(EducationTips.decline(hint));
        assertTrue("whatever it's shown as", EducationTips.decline(new Experience("ANDROID_SABR_SAVE_FOR_LATER_TOOLTIP", null)));
        for (Experience other : new Experience[]{
                new Experience("ANDROID_CREATOR_HUB_UPSELL_TOOLTIP", "TOOLTIP"),
                new Experience("ANDROID_CLOSEUP_DOWNLOAD_EDUCATION_TOOLTIP", "TOOLTIP"),
                new Experience("ANDROID_POST_REPIN_BOARD_UPSELL", "UPSELL"),
                new Experience("ANDROID_RENUX_HOMEFEED", "FULL_SCREEN_TAKEOVER"),
                new Experience("ANDROID_SABR_SAVE_FOR_LATER_TOOLTIP_V2", "TOOLTIP"),
                new Experience(null, "TOOLTIP")}) {
            assertSame("other tips keep showing: " + other.name, other, EducationTips.kept(other));
            assertFalse(other.name, EducationTips.decline(other));
        }
    }

    @Test public void theSaveButtonHintSwitchOffOrPausedKeepsTheHint() {
        Settings.HIDE_TIPS.save(false);
        Experience hint = new Experience("ANDROID_SABR_SAVE_FOR_LATER_TOOLTIP", "TOOLTIP");
        assertSame(hint, EducationTips.kept(hint));
        assertFalse(EducationTips.decline(hint));
        Settings.HIDE_SAVE_BUTTON_HINT.save(true);
        PauseForTests.pause(HushPinterestPause.Reason.SWITCH);
        assertSame(hint, EducationTips.kept(hint));
        assertFalse(EducationTips.decline(hint));
    }

    @Test public void withBothSwitchesOnEveryTipStillGoes() {
        Settings.HIDE_SAVE_BUTTON_HINT.save(true);
        assertTrue(EducationTips.decline(new Experience("ANDROID_SABR_SAVE_FOR_LATER_TOOLTIP", "TOOLTIP")));
        assertTrue(EducationTips.decline(new Experience("ANDROID_CREATOR_HUB_UPSELL_TOOLTIP", "TOOLTIP")));
        assertFalse("consent prompts still stay", EducationTips.decline(new Experience("ANDROID_COOKIE_CONSENT_TOOLTIP", "TOOLTIP")));
    }

    @Test public void aModelWhoseNamesCantBeReadStays() {
        EducationTips.namesForTests = null;
        Object model = new Object();
        assertSame("the stubs answer null until the patch writes them", model, EducationTips.kept(model));
        EducationTips.namesForTests = new EducationTips.Names() {
            @Override public String experience(Object m) { throw new IllegalStateException("enum moved"); }
            @Override public String display(Object m) { return "TOOLTIP"; }
        };
        assertSame("a failure keeps it", model, EducationTips.kept(model));
    }
}
