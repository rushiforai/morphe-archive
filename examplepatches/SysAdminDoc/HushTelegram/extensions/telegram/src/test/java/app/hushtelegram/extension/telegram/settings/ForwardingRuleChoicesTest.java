/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.settings;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertTrue;
import static org.robolectric.Shadows.shadowOf;

import android.app.Activity;
import android.app.AlertDialog;
import android.os.Looper;
import android.view.View;
import android.widget.ListView;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowAlertDialog;
import org.robolectric.shadows.ShadowToast;

import java.util.Arrays;

import app.hushtelegram.extension.shared.SettingsContextRule;
import app.hushtelegram.extension.shared.Utils;
import app.hushtelegram.extension.telegram.misc.AutoForwarding;
import app.hushtelegram.extension.telegram.misc.AutoForwardingForTests;

/** A forwarding rule's two choices on the rules page (#115): without the sender's name, and without captions. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30)
@SuppressWarnings("deprecation")
public class ForwardingRuleChoicesTest {
    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();

    private AutoForwardingForTests.Fake telegram;

    @Before public void setUp() {
        telegram = AutoForwardingForTests.use(new AutoForwardingForTests.Fake());
        telegram.users.put(0, 1000L);
        telegram.chats(0, 0, 11L, 12L, 13L);
        telegram.names.put(11L, "Alice");
        telegram.names.put(12L, "Bob");
        telegram.names.put(13L, "News");
        ShadowToast.reset();
    }

    @After public void tearDown() {
        AutoForwardingForTests.restore();
        ShadowToast.reset();
    }

    private static HushTelegramPreferenceFragment pageOf(ActivityController<Activity> controller) {
        HushTelegramPreferenceFragment fragment = new HushTelegramPreferenceFragment();
        controller.get().getFragmentManager().beginTransaction()
                .add(android.R.id.content, fragment)
                .commitNow();
        return fragment;
    }

    private static void settle() throws Exception {
        Utils.awaitBackgroundTasksForTests();
        shadowOf(Looper.getMainLooper()).idle();
    }

    private static void tick(AlertDialog dialog, int position) {
        ListView list = dialog.getListView();
        list.performItemClick(list.getAdapter().getView(position, null, list), position, position);
        shadowOf(Looper.getMainLooper()).idle();
    }

    private static boolean[] ticks(AlertDialog dialog) {
        ListView list = dialog.getListView();
        // Bound as the list draws them, which is when a saved choice comes up ticked.
        for (int i = 0; i < 2; i++) list.getAdapter().getView(i, null, list);
        return new boolean[]{list.isItemChecked(0), list.isItemChecked(1)};
    }

    @Test public void aNewRuleSavesWithTheChoicesAndCaptionsTakeTheSenderToo() throws Exception {
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            HushTelegramPreferenceFragment page = pageOf(controller);
            page.forwardingRuleChoices(controller.get(), AutoForwarding.shown(), new AutoForwarding.Rule(1000, 11, 12, true), false);
            AlertDialog dialog = ShadowAlertDialog.getLatestAlertDialog();
            assertNotNull(dialog);
            assertEquals("Alice to Bob, media only", String.valueOf(shadowOf(dialog).getTitle()));
            assertEquals("Without sender name", String.valueOf(dialog.getListView().getAdapter().getItem(0)));
            assertEquals("Without caption", String.valueOf(dialog.getListView().getAdapter().getItem(1)));
            assertEquals("a new rule has no Remove", View.GONE, dialog.getButton(AlertDialog.BUTTON_NEUTRAL).getVisibility());
            assertEquals("both start off", "[false, false]", Arrays.toString(ticks(dialog)));

            tick(dialog, 1);
            assertEquals("without captions means without the sender's name too", "[true, true]", Arrays.toString(ticks(dialog)));
            tick(dialog, 0);
            assertEquals("showing the sender brings captions back", "[false, false]", Arrays.toString(ticks(dialog)));
            tick(dialog, 0);
            assertEquals("[true, false]", Arrays.toString(ticks(dialog)));

            dialog.getButton(AlertDialog.BUTTON_POSITIVE).performClick();
            settle();
            assertEquals("1000 11 12 1 1 0", Settings.AUTO_FORWARDING_RULES.get());
            assertEquals("Rule saved", ShadowToast.getTextOfLatestToast());
            assertFalse(dialog.isShowing());
            assertEquals("Alice to Bob, media only, without sender name", HushTelegramPreferenceFragment.forwardingRulesSummary(AutoForwarding.shown()));
        }
    }

    @Test public void aSavedRulesChoicesChangeOrItGoes() throws Exception {
        assertTrue(AutoForwarding.add(new AutoForwarding.Rule(1000, 11, 12, false)));
        assertTrue(AutoForwarding.add(new AutoForwarding.Rule(1000, 13, 12, false, true, true)));
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            HushTelegramPreferenceFragment page = pageOf(controller);
            assertEquals("Alice to Bob\nNews to Bob, without sender name or caption",
                    HushTelegramPreferenceFragment.forwardingRulesSummary(AutoForwarding.shown()));
            page.showForwardingRules(controller.get());
            AlertDialog list = ShadowAlertDialog.getLatestAlertDialog();
            assertEquals("Tap a rule to change or remove it", String.valueOf(shadowOf(list).getTitle()));
            shadowOf(list).clickOnItem(1);
            shadowOf(Looper.getMainLooper()).idle();
            AlertDialog choices = ShadowAlertDialog.getLatestAlertDialog();
            assertNotSame(list, choices);
            assertEquals("News to Bob", String.valueOf(shadowOf(choices).getTitle()));
            assertEquals("[true, true]", Arrays.toString(ticks(choices)));
            assertEquals(View.VISIBLE, choices.getButton(AlertDialog.BUTTON_NEUTRAL).getVisibility());

            tick(choices, 1);
            choices.getButton(AlertDialog.BUTTON_POSITIVE).performClick();
            settle();
            assertEquals("changed in place, the list's order kept", "1000 11 12 0\n1000 13 12 0 1 0",
                    Settings.AUTO_FORWARDING_RULES.get());
            assertEquals("Rule saved", ShadowToast.getTextOfLatestToast());

            AlertDialog again = ShadowAlertDialog.getLatestAlertDialog();
            assertEquals("the list comes back", "Tap a rule to change or remove it", String.valueOf(shadowOf(again).getTitle()));
            shadowOf(again).clickOnItem(0);
            shadowOf(Looper.getMainLooper()).idle();
            AlertDialog first = ShadowAlertDialog.getLatestAlertDialog();
            assertEquals("Alice to Bob", String.valueOf(shadowOf(first).getTitle()));
            first.getButton(AlertDialog.BUTTON_NEUTRAL).performClick();
            settle();
            assertEquals("1000 13 12 0 1 0", Settings.AUTO_FORWARDING_RULES.get());
            assertEquals("Rule removed", ShadowToast.getTextOfLatestToast());
        }
    }
}
