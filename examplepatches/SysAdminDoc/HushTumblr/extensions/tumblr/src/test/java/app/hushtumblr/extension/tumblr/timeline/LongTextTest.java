/*
 * Copyright 2026 HushTumblr contributors
 * https://github.com/SysAdminDoc/HushTumblr
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.hushtumblr.extension.tumblr.timeline;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import android.content.Context;
import android.text.TextUtils;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.TextView;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.util.Collections;
import java.util.EnumSet;

import app.hushtumblr.extension.shared.SettingsContextRule;
import app.hushtumblr.extension.shared.Utils;
import app.hushtumblr.extension.shared.diagnostics.HookStatus;
import app.hushtumblr.extension.shared.settings.HushTumblrPause;
import app.hushtumblr.extension.shared.settings.PauseForTests;
import app.hushtumblr.extension.tumblr.settings.PatchFamily;
import app.hushtumblr.extension.tumblr.settings.PatchFamilyForTests;
import app.hushtumblr.extension.tumblr.settings.Settings;

/**
 * #24: "Auto unfold text in feed and profiles for text posts, description posts, video description
 * and comments and profile description". Each place Tumblr folds text shows all of it while the
 * switch is on, and nothing changes while it's off or HushTumblr is paused.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30)
public class LongTextTest {
    /** Tumblr's 3-line height for a folded description, any fixed size will do. */
    private static final int FOLDED_HEIGHT = 120;

    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();

    private Context context;

    /** Tumblr's description view as R8 leaves it: one boolean of its own, the expanded flag. */
    static final class FoldingText extends TextView {
        private boolean h;

        FoldingText(Context context) {
            super(context);
        }
    }

    /** A view with two flags, where the patch can't tell which one is the expanded one. */
    static final class TwoFlags extends TextView {
        private boolean first;
        private boolean second;

        TwoFlags(Context context) {
            super(context);
        }
    }

    @Before public void aBuildWithBothPatches() {
        PatchFamilyForTests.inBuild(EnumSet.allOf(PatchFamily.class));
        PatchFamilyForTests.capabilities(EnumSet.allOf(PatchFamily.Capability.class));
        Settings.UNFOLD_LONG_TEXT.resetToDefault();
        Settings.COLLAPSE_LONG_POSTS.resetToDefault();
        PauseForTests.resume();
        HookStatus.clear();
        context = Utils.getContext();
    }

    @After public void restore() {
        Settings.UNFOLD_LONG_TEXT.resetToDefault();
        Settings.COLLAPSE_LONG_POSTS.resetToDefault();
        PatchFamilyForTests.inBuild(null);
        PatchFamilyForTests.capabilities(null);
        PauseForTests.resume();
        HookStatus.clear();
    }

    private FoldingText foldedDescription() {
        FoldingText view = new FoldingText(context);
        new FrameLayout(context).addView(view, new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, FOLDED_HEIGHT));
        return view;
    }

    private static boolean expanded(TextView view) throws ReflectiveOperationException {
        java.lang.reflect.Field flag = view.getClass().getDeclaredField("h");
        flag.setAccessible(true);
        return flag.getBoolean(view);
    }

    /** A Tumblr TV caption as its style builds it: one line, with "more" showing next to it. */
    private TextView oneLineCaption() {
        TextView caption = new TextView(context);
        caption.setLines(1);
        caption.setSingleLine(true);
        caption.setEllipsize(TextUtils.TruncateAt.END);
        return caption;
    }

    /** A reply preview as Tumblr's TruncatingTextView keeps it: 2 lines. */
    private TextView twoLinePreview() {
        TextView preview = new TextView(context);
        preview.setMaxLines(2);
        return preview;
    }

    private static String report() {
        return String.join("\n", HookStatus.report());
    }

    private void assertTumblrsFolds() throws ReflectiveOperationException {
        assertTrue("the author's cut stands", LongText.authorCut(true));
        assertFalse("Tumblr's height cut stands", LongText.opened(false));
        FoldingText description = foldedDescription();
        LongText.description(description);
        assertFalse(expanded(description));
        assertEquals(FOLDED_HEIGHT, description.getLayoutParams().height);
        TextView preview = twoLinePreview();
        LongText.notePreview(preview);
        assertEquals(2, preview.getMaxLines());
        assertFalse("a trail entry keeps its author's cut", LongText.trail());
        assertEquals(Integer.valueOf(3), LongPosts.trail(3, null, Collections.emptyList(), Collections.emptyList()));
    }

    @Test public void theSwitchStartsOffAndTumblrKeepsItsFolds() throws ReflectiveOperationException {
        assertFalse(Settings.UNFOLD_LONG_TEXT.defaultValue);
        assertFalse("each fold reads the switch as it's bound", Settings.UNFOLD_LONG_TEXT.rebootApp);
        assertTumblrsFolds();
    }

    @Test public void pausedHushTumblrKeepsTumblrsFolds() throws ReflectiveOperationException {
        Settings.UNFOLD_LONG_TEXT.save(true);
        for (HushTumblrPause.Reason reason : HushTumblrPause.Reason.values()) {
            if (reason == HushTumblrPause.Reason.NONE) continue;
            PauseForTests.pause(reason);
            assertTumblrsFolds();
            PauseForTests.resume();
        }
    }

    @Test public void aBuildWithoutThePatchKeepsTumblrsFolds() throws ReflectiveOperationException {
        Settings.UNFOLD_LONG_TEXT.save(true);
        PatchFamilyForTests.capabilities(EnumSet.complementOf(EnumSet.of(PatchFamily.Capability.LONG_TEXT)));
        assertTumblrsFolds();
    }

    @Test public void aPostCutByItsAuthorOrByHeightComesOutWhole() {
        Settings.UNFOLD_LONG_TEXT.save(true);
        assertFalse("no Keep reading", LongText.authorCut(true));
        assertFalse("an uncut post stays uncut", LongText.authorCut(false));
        assertTrue("no View post fade", LongText.opened(false));
        assertTrue(LongText.opened(true));
        String report = report();
        assertTrue(report, report.contains(LongText.AUTHOR_CUT_UNFOLDED + " 1"));
        assertTrue(report, report.contains(LongText.HEIGHT_CUT_UNFOLDED + " 1"));
    }

    @Test public void aTrailEntryLosesItsAuthorsCutButAnAskKeepsItsLayout() {
        Settings.UNFOLD_LONG_TEXT.save(true);
        assertNull("the entry is built whole", LongPosts.trail(3, null, Collections.emptyList(), Collections.emptyList()));
        Object ask = new Object();
        assertEquals(Integer.valueOf(3), LongPosts.trail(3, ask, Collections.emptyList(), Collections.emptyList()));
        assertNull("an uncut entry stays uncut", LongPosts.trail(null, null, Collections.emptyList(), Collections.emptyList()));
        String report = report();
        assertTrue(report, report.contains(LongText.TRAIL_UNFOLDED + " 1"));
    }

    @Test public void theBlogDescriptionIsExpandedAtItsFullHeight() throws ReflectiveOperationException {
        Settings.UNFOLD_LONG_TEXT.save(true);
        FoldingText description = foldedDescription();
        LongText.description(description);
        assertTrue("marked expanded, so Tumblr neither holds it to 3 lines nor fades it", expanded(description));
        assertEquals(ViewGroup.LayoutParams.WRAP_CONTENT, description.getLayoutParams().height);
        // The next setText finds it expanded and leaves it as it is.
        LongText.description(description);
        assertTrue(expanded(description));
        String report = report();
        assertTrue(report, report.contains(LongText.DESCRIPTION_UNFOLDED + " 1"));
    }

    @Test public void aDescriptionViewWithSeveralFlagsIsLeftAlone() {
        Settings.UNFOLD_LONG_TEXT.save(true);
        TwoFlags view = new TwoFlags(context);
        LongText.description(view);
        assertNull(LongText.expandedFlag(TwoFlags.class));
        String report = report();
        assertTrue(report, report.contains(LongText.DESCRIPTION_FOLDED + " 1"));
        assertFalse(report, report.contains(LongText.DESCRIPTION_UNFOLDED));
    }

    @Test public void aTumblrTvCaptionRunsToEightLinesWithoutMore() {
        Settings.UNFOLD_LONG_TEXT.save(true);
        TextView caption = oneLineCaption();
        View more = new TextView(context);
        LongText.caption(caption, more);
        assertEquals(LongText.CAPTION_LINES, caption.getMaxLines());
        assertEquals(TextUtils.TruncateAt.END, caption.getEllipsize());
        assertEquals("more only opened the post, which a tap on the caption still does", View.GONE, more.getVisibility());
        String report = report();
        assertTrue(report, report.contains(LongText.CAPTION_UNFOLDED + " 1"));
    }

    @Test public void aCardWithoutTumblrsCaptionIsLeftAlone() {
        Settings.UNFOLD_LONG_TEXT.save(true);
        FrameLayout card = new FrameLayout(context);
        TextView text = oneLineCaption();
        card.addView(text);
        LongText.tvCaption(card);
        assertEquals(1, text.getMaxLines());
        assertFalse(report().contains(LongText.CAPTION_UNFOLDED));
        LongText.tvCaption(null);
    }

    @Test public void aReplyPreviewShowsItsWholeText() {
        Settings.UNFOLD_LONG_TEXT.save(true);
        TextView preview = twoLinePreview();
        LongText.notePreview(preview);
        assertEquals(Integer.MAX_VALUE, preview.getMaxLines());
        LongText.notePreview(preview);
        String report = report();
        assertTrue("counted once, when it was lifted", report.contains(LongText.NOTE_UNFOLDED + " 1"));
    }
}
