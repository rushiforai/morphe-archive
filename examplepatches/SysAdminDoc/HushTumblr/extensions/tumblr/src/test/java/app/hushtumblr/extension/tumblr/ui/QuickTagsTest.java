/*
 * Copyright 2026 HushTumblr contributors
 * https://github.com/SysAdminDoc/HushTumblr
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.hushtumblr.extension.tumblr.ui;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import android.view.View;
import android.widget.Button;

import com.tumblr.model.CanvasPostData;
import com.tumblr.posts.postform.blocks.AskWrapper;

import java.util.Arrays;
import java.util.Collections;
import java.util.EnumSet;
import java.util.List;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowLooper;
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

/** The row of tag sets on Tumblr's tag screen: one tap types a set in, tag by tag, within Tumblr's limits. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30)
public class QuickTagsTest {
    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();
    private QuickTagsForTests tumblr;

    @Before
    public void aBuildWithThePatch() throws Exception {
        PatchFamilyForTests.inBuild(EnumSet.allOf(PatchFamily.class));
        PatchFamilyForTests.capabilities(EnumSet.allOf(PatchFamily.Capability.class));
        HookStatus.clear();
        ShadowToast.reset();
        Settings.QUICK_TAGS.save(true);
        TextSettings.TAG_SETS.save("art: my art, sketches\ncats: cats of tumblr");
        tumblr = new QuickTagsForTests(RuntimeEnvironment.getApplication());
    }

    @After
    public void restore() {
        PauseForTests.resume();
        PatchFamilyForTests.inBuild(null);
        PatchFamilyForTests.capabilities(null);
        Settings.QUICK_TAGS.resetToDefault();
        Settings.QUICK_TAGS_ASKER.resetToDefault();
        TextSettings.TAG_SETS.resetToDefault();
        HookStatus.clear();
    }

    private static List<String> labels(List<Button> buttons) {
        String[] labels = new String[buttons.size()];
        for (int i = 0; i < labels.length; i++) labels[i] = buttons.get(i).getText().toString();
        return Arrays.asList(labels);
    }

    @Test
    public void theRowSitsAboveTheSuggestionsWithAButtonPerSet() {
        tumblr.open();
        assertEquals(Arrays.asList("art", "cats", "Save these tags"), labels(tumblr.buttons()));
        assertEquals(1, tumblr.screen.indexOfChild(tumblr.screen.findViewWithTag(QuickTags.ROW)));
        assertEquals(2, tumblr.screen.indexOfChild(tumblr.suggestions));
        assertTrue(tumblr.buttons().get(0).getContentDescription().toString().startsWith("Add the tags in "));
        for (Button button : tumblr.buttons()) {
            assertTrue(button.getMinimumHeight() >= 48 * button.getResources().getDisplayMetrics().density);
        }
        // The same screen got ready again keeps one row.
        tumblr.open();
        assertEquals(3, tumblr.screen.getChildCount());
    }

    @Test
    public void aTapAddsTheSetOnceAndKeepsWhatWasBeingTyped() {
        tumblr.type("My Art");
        tumblr.box.setText("half a t");
        tumblr.open();
        tumblr.buttons().get(0).performClick();
        assertEquals("a tag the post has isn't added again, in any case", Arrays.asList("#My Art", "#sketches"), tumblr.onPost());
        assertEquals("half a t", tumblr.box.getText().toString());
        assertNull(ShadowToast.getLatestToast());
        assertTrue(String.join("\n", HookStatus.report()).contains(QuickTags.ADDED + " 1"));

        tumblr.buttons().get(0).performClick();
        assertEquals(2, tumblr.onPost().size());
        assertEquals("The post has those tags already.", ShadowToast.getTextOfLatestToast());
    }

    @Test
    public void aFullPostSaysSo() {
        tumblr.most = 1;
        tumblr.open();
        tumblr.buttons().get(0).performClick();
        assertEquals(Collections.singletonList("#my art"), tumblr.onPost());
        assertEquals("The post is full. Not every tag fit.", ShadowToast.getTextOfLatestToast());
        assertEquals("", tumblr.box.getText().toString());
        tumblr.buttons().get(1).performClick();
        assertEquals("The post is full. Take a tag off first.", ShadowToast.getTextOfLatestToast());
        assertEquals(1, tumblr.onPost().size());
    }

    @Test
    public void thePostsTagsAreKeptAsASet() throws Exception {
        tumblr.open();
        Button save = tumblr.buttons().get(2);
        save.performClick();
        settle();
        assertEquals("Add a tag or two first, then save them as a set.", ShadowToast.getTextOfLatestToast());

        tumblr.type("Dogs", "good boys");
        save.performClick();
        settle();
        assertEquals("art: my art, sketches\ncats: cats of tumblr\nDogs: Dogs, good boys", TextSettings.TAG_SETS.savedValue());
        assertTrue(ShadowToast.getTextOfLatestToast().startsWith("Saved as "));
        assertEquals("the new set is offered at once", Arrays.asList("art", "cats", "Dogs", "Save these tags"), labels(tumblr.buttons()));

        tumblr.buttons().get(3).performClick();
        settle();
        assertTrue(ShadowToast.getTextOfLatestToast().startsWith("You have those tags as "));
        assertEquals(4, tumblr.buttons().size());
    }

    private static void settle() throws Exception {
        Utils.awaitBackgroundTasksForTests();
        ShadowLooper.idleMainLooper();
    }

    @Test
    public void offPausedOrWithoutThePatchTheScreenIsTumblrs() {
        Settings.QUICK_TAGS.save(false);
        tumblr.open();
        assertEquals(2, tumblr.screen.getChildCount());

        Settings.QUICK_TAGS.save(true);
        PauseForTests.pause(HushTumblrPause.Reason.SWITCH);
        tumblr.open();
        assertEquals(2, tumblr.screen.getChildCount());
        PauseForTests.resume();

        PatchFamilyForTests.capabilities(EnumSet.noneOf(PatchFamily.Capability.class));
        tumblr.open();
        assertEquals(2, tumblr.screen.getChildCount());
    }

    @Test
    public void answeringANamedAskOffersTheAskerAndNothingElseDoes() {
        Settings.QUICK_TAGS_ASKER.save(true);
        tumblr.openFor(new CanvasPostData(new AskWrapper("staff")));
        assertEquals(Arrays.asList("staff", "art", "cats", "Save these tags"), labels(tumblr.buttons()));
        assertEquals("Tag the asker, staff", tumblr.buttons().get(0).getContentDescription().toString().replaceAll("[^\\p{ASCII}]", ""));
        assertTrue("nothing is added without the tap", tumblr.onPost().isEmpty());
        tumblr.buttons().get(0).performClick();
        assertEquals(Collections.singletonList("#staff"), tumblr.onPost());

        // On the sheet the post comes after the views are set up.
        QuickTagsForTests sheet = new QuickTagsForTests(RuntimeEnvironment.getApplication());
        sheet.presenter.l = sheet.box;
        sheet.open();
        QuickTags.post(sheet.presenter, new CanvasPostData(new AskWrapper("photography")));
        ShadowLooper.idleMainLooper();
        assertEquals("photography", sheet.buttons().get(0).getText().toString());

        for (Object post : new Object[] {new CanvasPostData(new AskWrapper("anonymous")), new CanvasPostData(), new Object()}) {
            QuickTagsForTests other = new QuickTagsForTests(RuntimeEnvironment.getApplication());
            other.openFor(post);
            assertEquals(Arrays.asList("art", "cats", "Save these tags"), labels(other.buttons()));
        }
    }

    @Test
    public void withTheOptionOffTheAskerIsntOffered() {
        tumblr.openFor(new CanvasPostData(new AskWrapper("staff")));
        assertEquals(Arrays.asList("art", "cats", "Save these tags"), labels(tumblr.buttons()));
    }

    @Test
    public void theSwitchGoingOffWhileTheScreenIsOpenStopsTheNextTap() {
        tumblr.open();
        Button art = tumblr.buttons().get(0);
        Settings.QUICK_TAGS.save(false);
        art.performClick();
        assertTrue(tumblr.onPost().isEmpty());
        assertEquals(View.GONE, tumblr.screen.findViewWithTag(QuickTags.ROW).getVisibility());
        assertFalse(String.join("\n", HookStatus.report()).contains(QuickTags.ADDED));
    }
}
