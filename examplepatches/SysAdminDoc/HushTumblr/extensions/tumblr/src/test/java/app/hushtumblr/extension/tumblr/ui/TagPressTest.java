/*
 * Copyright 2026 HushTumblr contributors
 * https://github.com/SysAdminDoc/HushTumblr
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.hushtumblr.extension.tumblr.ui;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import android.app.Activity;
import android.os.Looper;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import java.time.Duration;
import java.util.EnumSet;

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
import org.robolectric.shadows.ShadowToast;

import app.hushtumblr.extension.shared.SettingsContextRule;
import app.hushtumblr.extension.shared.Utils;
import app.hushtumblr.extension.shared.diagnostics.HookStatus;
import app.hushtumblr.extension.shared.settings.HushTumblrPause;
import app.hushtumblr.extension.shared.settings.PauseForTests;
import app.hushtumblr.extension.tumblr.settings.PatchFamily;
import app.hushtumblr.extension.tumblr.settings.PatchFamilyForTests;
import app.hushtumblr.extension.tumblr.settings.Settings;
import app.hushtumblr.extension.tumblr.settings.TextSettings;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30)
public class TagPressTest {
    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();
    private ActivityController<Activity> controller;

    @Before public void setUp() {
        controller = Robolectric.buildActivity(Activity.class).setup().visible();
        PatchFamilyForTests.inBuild(EnumSet.of(PatchFamily.HIDE_POSTS_WITH_WORDS));
        PauseForTests.resume();
        Settings.HIDE_POSTS_WITH_WORDS.save(true);
        Settings.TAG_PRESS_TO_HIDE.save(true);
        ShadowToast.reset();
        HookStatus.clear();
    }

    @After public void restore() {
        controller.close();
        Settings.HIDE_POSTS_WITH_WORDS.resetToDefault();
        Settings.TAG_PRESS_TO_HIDE.resetToDefault();
        Settings.WORDS_TAGS.resetToDefault();
        TextSettings.HIDDEN_WORDS.resetToDefault();
        PatchFamilyForTests.inBuild(null);
        PatchFamilyForTests.capabilities(null);
        PauseForTests.resume();
        HookStatus.clear();
    }

    /** A chip as Tumblr leaves it: the tag written on it, then the hook. */
    private TextView chip(String tag) {
        TextView chip = inPost();
        write(chip, tag);
        return chip;
    }

    /** Android hands a long press nobody takes to the view's parent, so a chip needs one. */
    private TextView inPost() {
        TextView chip = new TextView(controller.get());
        ((ViewGroup) controller.get().findViewById(android.R.id.content)).addView(chip);
        return chip;
    }

    private static void write(TextView chip, String tag) {
        chip.setText("#" + tag);
        TagPress.bind(chip, tag);
    }

    private static boolean hold(View chip) {
        boolean taken = chip.performLongClick();
        settle();
        return taken;
    }

    private static void settle() {
        try {
            Utils.awaitBackgroundTasksForTests();
        } catch (Exception failure) {
            throw new AssertionError(failure);
        }
        Shadows.shadowOf(Looper.getMainLooper()).idle();
    }

    private View bar() { return controller.get().findViewById(android.R.id.content).findViewWithTag(UndoBar.BAR); }
    private String said() { return ((TextView) bar().findViewWithTag(UndoBar.LINE)).getText().toString(); }

    @Test public void theSwitchStartsOff() {
        Settings.TAG_PRESS_TO_HIDE.resetToDefault();
        assertFalse(chip("cats").isLongClickable());
    }

    @Test public void holdingATagAddsItAndUndoTakesItBackOut() {
        TextSettings.HIDDEN_WORDS.save("dogs, birds\nfish");
        TextView chip = chip("Black Cats");
        View.OnClickListener tap = view -> { };
        chip.setOnClickListener(tap);

        assertTrue(hold(chip));
        assertEquals("dogs, birds\nfish\nBlack Cats", TextSettings.HIDDEN_WORDS.savedValue());
        assertTrue(said(), said().contains("#Black Cats"));
        assertTrue("a tap is still Tumblr's", chip.hasOnClickListeners());

        bar().findViewWithTag(UndoBar.UNDO).performClick();
        settle();
        assertEquals("dogs, birds\nfish", TextSettings.HIDDEN_WORDS.savedValue());
        assertNull(bar());
        assertTrue(ShadowToast.getTextOfLatestToast().contains("#Black Cats"));
    }

    @Test public void undoAfterAnotherEditTakesOutOnlyTheTag() {
        hold(chip("cats"));
        TextSettings.HIDDEN_WORDS.save("horses, CATS, cows\ncats\nsheep");
        bar().findViewWithTag(UndoBar.UNDO).performClick();
        settle();
        assertEquals("horses, cows\nsheep", TextSettings.HIDDEN_WORDS.savedValue());
    }

    @Test public void aTagAlreadyOnTheListIsLeftAlone() {
        TextSettings.HIDDEN_WORDS.save("Cats");
        assertTrue(hold(chip("cats")));
        assertEquals("Cats", TextSettings.HIDDEN_WORDS.savedValue());
        assertNull(bar());
        assertTrue(ShadowToast.getTextOfLatestToast().contains("already"));
    }

    @Test public void aListWithNoRoomLeftStaysAsItWas() {
        StringBuilder full = new StringBuilder("a");
        while (full.length() < 64 * 1024) full.append('a');
        TextSettings.HIDDEN_WORDS.save(full.toString());
        assertTrue(hold(chip("cats")));
        assertEquals(full.toString(), TextSettings.HIDDEN_WORDS.savedValue());
        assertNull(bar());
        assertEquals("Couldn't save the word. Your list may be full.", ShadowToast.getTextOfLatestToast());
    }

    /** Tumblr keeps chips in a pool, so the next post's tag, or the tag carousel's, lands on the same view. */
    @Test public void aReusedChipHidesOnlyTheTagItShows() {
        TextView chip = chip("cats");
        write(chip, "dogs");
        assertTrue(hold(chip));
        assertEquals("dogs", TextSettings.HIDDEN_WORDS.savedValue());

        chip.setText("#carousel");
        assertFalse("written without the hook", hold(chip));
        assertEquals("dogs", TextSettings.HIDDEN_WORDS.savedValue());

        Settings.TAG_PRESS_TO_HIDE.save(false);
        write(chip, "birds");
        assertFalse(chip.isLongClickable());
    }

    @Test public void aTagTumblrCutsShortIsAddedWhole() {
        TextView chip = inPost();
        chip.setText("#a very long…");
        TagPress.bind(chip, "a very long tag about cats");
        assertTrue(hold(chip));
        assertEquals("a very long tag about cats", TextSettings.HIDDEN_WORDS.savedValue());
    }

    @Test public void nothingIsOfferedWhenTheWordCouldNotHideAPost() {
        Settings.WORDS_TAGS.save(false);
        assertFalse("tags aren't looked at", chip("cats").isLongClickable());
        Settings.WORDS_TAGS.save(true);
        Settings.HIDE_POSTS_WITH_WORDS.save(false);
        assertFalse("the filter is off", chip("cats").isLongClickable());
        Settings.HIDE_POSTS_WITH_WORDS.save(true);
        assertFalse("nothing but signs", chip("#").isLongClickable());
        assertFalse("not one entry", chip("cats,dogs").isLongClickable());
        TagPress.bind(chip("cats"), null);
        PatchFamilyForTests.capabilities(EnumSet.of(PatchFamily.Capability.POST_WORDS));
        assertFalse("the hook isn't in the build", chip("cats").isLongClickable());
    }

    @Test public void aPauseStopsAPressAlreadyOnTheChip() {
        TextView chip = chip("cats");
        for (HushTumblrPause.Reason reason : HushTumblrPause.Reason.values()) {
            if (reason == HushTumblrPause.Reason.NONE) continue;
            PauseForTests.pause(reason);
            assertFalse(reason.name(), hold(chip));
            assertFalse(reason.name(), chip("dogs").isLongClickable());
            PauseForTests.resume();
        }
        assertEquals("", TextSettings.HIDDEN_WORDS.savedValue());
    }

    @Test public void theBarLeavesOnItsOwnAndTheNextOneReplacesIt() {
        hold(chip("cats"));
        View first = bar();
        assertNotNull(first);
        hold(chip("dogs"));
        assertNull("one bar at a time", first.getParent());
        assertEquals(1, bars());
        Shadows.shadowOf(Looper.getMainLooper()).idleFor(Duration.ofSeconds(11));
        assertNull(bar());
        assertEquals("cats\ndogs", TextSettings.HIDDEN_WORDS.savedValue());
    }

    private int bars() {
        ViewGroup screen = controller.get().findViewById(android.R.id.content);
        int count = 0;
        for (int i = 0; i < screen.getChildCount(); i++) if (screen.getChildAt(i) instanceof UndoBar) count++;
        return count;
    }
}
