/*
 * Original HushPinterest implementation, 2026.
 * Copyright 2026 HushPinterest contributors
 * https://github.com/SysAdminDoc/HushPinterest
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.hushpinterest.extension.pinterest.ui;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import android.app.Activity;
import android.os.Looper;
import android.view.MotionEvent;
import android.view.View;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.Shadows;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowSystemClock;

import java.time.Duration;

import app.hushpinterest.extension.pinterest.settings.Settings;
import app.hushpinterest.extension.pinterest.ui.MessagesBar.Tab;
import app.hushpinterest.extension.shared.SettingsContextRule;
import app.hushpinterest.extension.shared.diagnostics.HookStatus;
import app.hushpinterest.extension.shared.settings.HushPinterestPause;
import app.hushpinterest.extension.shared.settings.PauseForTests;

/** The Messages tab after Pinterest's own in the bottom bar. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30, qualifiers = "w360dp-h740dp-mdpi")
public class MessagesTabTest {
    @Rule public final SettingsContextRule context = new SettingsContextRule();

    private ActivityController<Activity> screen;

    @Before public void on() {
        Settings.MESSAGES_TAB.save(true);
    }

    @After public void restore() {
        if (screen != null) screen.close();
        PauseForTests.resume();
        MessagesBar.forget();
        Settings.MESSAGES_TAB.resetToDefault();
        Settings.HIDE_NAV_NOTIFICATIONS.resetToDefault();
        HookStatus.clear();
    }

    private static String names(MessagesBar bar) {
        StringBuilder names = new StringBuilder();
        for (int index = 0; index < bar.row.getChildCount(); index++) {
            if (bar.tab(index).getVisibility() == View.VISIBLE) names.append(bar.tab(index).name.getText()).append(' ');
        }
        return names.toString().trim();
    }

    private static View dot(MessagesBar bar) {
        return bar.messages().findViewWithTag(MessagesTab.DOT);
    }

    @Test public void startsOffAndLeavesTheBarAlone() {
        Settings.MESSAGES_TAB.resetToDefault();
        assertFalse(Settings.MESSAGES_TAB.get());
        MessagesBar bar = MessagesBar.of(true, Tab.HOME, Tab.SEARCH, Tab.PROFILE);
        bar.frame();
        assertEquals("HOME SEARCH PROFILE", names(bar));
        assertEquals("Pinterest's code isn't asked for a tab", 0, bar.built);
    }

    @Test public void goesAfterPinterestsTabsOnceAndLooksLikeThem() {
        MessagesBar bar = MessagesBar.of(true, Tab.HOME, Tab.SEARCH, Tab.PROFILE);
        View[] own = {bar.tab(0), bar.tab(1), bar.tab(2)};
        bar.frame();
        bar.frame();
        assertEquals("HOME SEARCH PROFILE Messages", names(bar));
        for (int index = 0; index < own.length; index++) assertSame("Pinterest's tab " + index, own[index], bar.tab(index));
        assertEquals("one tab, built once", 1, bar.built);
        assertEquals("named like the others", View.VISIBLE, bar.messages().name.getVisibility());
        assertEquals(bar.tab(2).box.getWidth(), bar.messages().box.getWidth());
        assertEquals("beside the last one", bar.tab(2).getRight(), bar.messages().getLeft());
        assertTrue(String.join("\n", HookStatus.report()).contains(MessagesTab.ADDED));
    }

    @Test public void offOrPausedTheBarIsPinterestsAgain() {
        MessagesBar bar = MessagesBar.of(true, Tab.HOME, Tab.PROFILE);
        bar.frame();
        assertNotNull(bar.messages());
        PauseForTests.pause(HushPinterestPause.Reason.SWITCH);
        bar.frame();
        assertEquals("paused", "HOME PROFILE", names(bar));
        PauseForTests.resume();
        bar.frame();
        assertEquals("HOME PROFILE Messages", names(bar));
        Settings.MESSAGES_TAB.save(false);
        bar.frame();
        assertEquals("off", "HOME PROFILE", names(bar));
        assertEquals(MessagesBar.NAMED_BOX, bar.tab(0).box.getWidth());
    }

    @Test public void hidingAButtonStillWorksAndMessagesStays() {
        Settings.HIDE_NAV_NOTIFICATIONS.save(true);
        MessagesBar bar = MessagesBar.of(true, Tab.HOME, Tab.SEARCH, Tab.PROFILE, Tab.NOTIFICATIONS);
        bar.frame();
        assertEquals("HOME SEARCH PROFILE Messages", names(bar));
        assertEquals("a tab for a visible neighbor", bar.tab(2).box.getWidth(), bar.messages().box.getWidth());
    }

    /** Pinterest shows or hides the names of its tabs as the bar changes shape, and replaces their views. */
    @Test public void aBarThatHidesItsNamesGetsATabWithoutOne() {
        MessagesBar bar = MessagesBar.of(true, Tab.HOME, Tab.PROFILE);
        bar.frame();
        View before = bar.messages();
        for (int index = 0; index < 2; index++) bar.tab(index).showName(false);
        bar.frame();
        assertNotSame(before, bar.messages());
        assertEquals("HOME PROFILE Messages", names(bar));
        assertEquals(View.GONE, bar.messages().name.getVisibility());
        assertEquals(MessagesBar.PLAIN_BOX, bar.messages().box.getWidth());
        assertEquals("the unread dot sits on the icon either way", bar.messages().findViewWithTag(MessagesTab.DOT).getParent(),
                bar.messages().box.getChildAt(0));
    }

    @Test public void aTapOpensTheListOnce() {
        MessagesBar bar = MessagesBar.of(true, Tab.HOME, Tab.PROFILE);
        bar.frame();
        bar.messages().performClick();
        bar.messages().performClick();
        assertEquals("a second tap on the way is left out", 1, bar.opened);
        ShadowSystemClock.advanceBy(Duration.ofSeconds(2));
        bar.messages().performClick();
        assertEquals("after coming back it opens again", 2, bar.opened);
        assertTrue(String.join("\n", HookStatus.report()).contains(MessagesTab.OPENED));
    }

    /** The bar hands a touch it doesn't know to the page underneath, which would open a pin there. */
    @Test public void onlyATouchThatStartsOnTheTabIsKept() {
        MessagesBar bar = MessagesBar.of(true, Tab.HOME, Tab.PROFILE);
        // Views only count as shown, and only take a tap, inside a window.
        screen = Robolectric.buildActivity(Activity.class).setup();
        screen.get().setContentView(bar);
        bar.frame();
        assertTrue(bar.touch(MotionEvent.ACTION_DOWN, bar.messages()));
        assertTrue(bar.touch(MotionEvent.ACTION_UP, bar.messages()));
        Shadows.shadowOf(Looper.getMainLooper()).idle();
        assertEquals("the tap reached the tab", 1, bar.opened);
        assertEquals("nothing went to the page", 0, bar.passedOn);

        // One that starts on Pinterest's tab stays Pinterest's, over ours too.
        bar.touch(MotionEvent.ACTION_DOWN, bar.tab(0));
        bar.touch(MotionEvent.ACTION_MOVE, bar.messages());
        bar.touch(MotionEvent.ACTION_UP, bar.messages());
        assertEquals(3, bar.passedOn);
        assertEquals(1, bar.opened);

        // Off, every touch is Pinterest's.
        View was = bar.messages();
        Settings.MESSAGES_TAB.save(false);
        bar.frame();
        assertNull(was.getParent());
        bar.touch(MotionEvent.ACTION_DOWN, bar.tab(1));
        assertEquals(4, bar.passedOn);
    }

    /** Pinterest may not lay its bar out again after the switch went off, so the next touch or count has it do so. */
    @Test public void offOrPausedATabStillOnTheBarTakesNothingAndGoes() {
        MessagesBar bar = MessagesBar.of(true, Tab.HOME, Tab.PROFILE);
        screen = Robolectric.buildActivity(Activity.class).setup();
        screen.get().setContentView(bar);
        for (String reason : new String[] {"off", "paused"}) {
            Settings.MESSAGES_TAB.save(true);
            bar.unread = 0;
            bar.passedOn = 0;
            bar.frame();
            // A touch that began while it was on is still the tab's when it ends.
            assertTrue(bar.touch(MotionEvent.ACTION_DOWN, bar.messages()));
            if (reason.equals("off")) Settings.MESSAGES_TAB.save(false);
            else PauseForTests.pause(HushPinterestPause.Reason.SWITCH);
            assertTrue(bar.touch(MotionEvent.ACTION_CANCEL, bar.messages()));
            assertEquals(reason, 0, bar.passedOn);

            assertFalse(bar.isLayoutRequested());
            bar.touch(MotionEvent.ACTION_DOWN, bar.messages());
            assertEquals(reason + ": a new touch is Pinterest's", 1, bar.passedOn);
            assertTrue(reason + ": and has the bar measured", bar.isLayoutRequested());

            bar.layout(0, 0, bar.getMeasuredWidth(), bar.getMeasuredHeight());
            assertFalse(bar.isLayoutRequested());
            bar.unread = 2;
            MessagesTab.countChanged(bar);
            assertEquals(reason + ": no dot", View.GONE, dot(bar).getVisibility());
            assertTrue(reason + ": a new count too", bar.isLayoutRequested());
            bar.frame();
            assertEquals(reason, "HOME PROFILE", names(bar));
            PauseForTests.resume();
        }
    }

    @Test public void theDotAndTheSpokenCountFollowPinterestsUnreadCount() {
        MessagesBar bar = MessagesBar.of(true, Tab.HOME, Tab.PROFILE);
        bar.frame();
        assertEquals(View.GONE, dot(bar).getVisibility());
        assertEquals("Messages", String.valueOf(bar.messages().getContentDescription()));
        bar.unread = 3;
        MessagesTab.countChanged(bar);
        assertEquals(View.VISIBLE, dot(bar).getVisibility());
        assertEquals("Messages, 3 messages", String.valueOf(bar.messages().getContentDescription()));
        bar.unread = 1;
        MessagesTab.countChanged(bar);
        assertEquals("Messages, 1 message", String.valueOf(bar.messages().getContentDescription()));
        bar.unread = 0;
        MessagesTab.countChanged(bar);
        assertEquals(View.GONE, dot(bar).getVisibility());
        assertEquals("Messages", String.valueOf(bar.messages().getContentDescription()));
    }

    @Test public void aNarrowScreenKeepsTheLastTabOnIt() {
        // Six of Pinterest's 60 dp boxes are 40 dp more than this screen has.
        org.robolectric.RuntimeEnvironment.setQualifiers("w320dp-h640dp-mdpi");
        MessagesBar bar = MessagesBar.of(true, Tab.values());
        bar.frame();
        assertEquals("HOME SEARCH CREATE NOTIFICATIONS PROFILE Messages", names(bar));
        assertTrue("past the edge: " + bar.messages().getRight(), bar.messages().getRight() <= 320);
        for (int index = 0; index < 6; index++) assertEquals("tab " + index, 320 / 6, bar.tab(index).box.getWidth());
        bar.frame();
        assertEquals("the same on the next layout", 320 / 6, bar.messages().box.getWidth());

        Settings.MESSAGES_TAB.save(false);
        bar.frame();
        for (int index = 0; index < 5; index++) assertEquals("tab " + index, MessagesBar.NAMED_BOX, bar.tab(index).box.getWidth());
    }

    @Test public void aBarPinterestGivesNoTabForIsAskedOnceAndLeftAlone() {
        MessagesBar bar = MessagesBar.of(true, Tab.HOME, Tab.PROFILE);
        bar.refuses = true;
        bar.frame();
        bar.frame();
        assertEquals("HOME PROFILE", names(bar));
        assertEquals(1, bar.built);
    }
}
