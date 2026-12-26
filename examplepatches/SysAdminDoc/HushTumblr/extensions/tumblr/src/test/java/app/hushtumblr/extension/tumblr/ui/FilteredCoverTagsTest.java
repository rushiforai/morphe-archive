/*
 * Copyright 2026 HushTumblr contributors
 * https://github.com/SysAdminDoc/HushTumblr
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.hushtumblr.extension.tumblr.ui;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import android.content.Context;
import android.graphics.Typeface;
import android.text.Spanned;
import android.text.style.StyleSpan;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.GraphicsMode;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumSet;
import java.util.List;

import app.hushtumblr.extension.shared.SettingsContextRule;
import app.hushtumblr.extension.shared.diagnostics.HookStatus;
import app.hushtumblr.extension.tumblr.settings.PatchFamily;
import app.hushtumblr.extension.tumblr.settings.PatchFamilyForTests;
import app.hushtumblr.extension.tumblr.settings.Settings;

/** Show tags on filtered posts: the cover over a filtered post lists the post's tags, matched ones first. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 33)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
public class FilteredCoverTagsTest {
    private static final char NO_BREAK = (char) 0x00A0;

    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();

    @Before
    public void aBuildWithThePatch() {
        PatchFamilyForTests.inBuild(EnumSet.allOf(PatchFamily.class));
        PatchFamilyForTests.capabilities(EnumSet.allOf(PatchFamily.Capability.class));
        HookStatus.clear();
    }

    @After
    public void restore() {
        FilteredCoverTags.idsForTests = null;
        PatchFamilyForTests.inBuild(null);
        PatchFamilyForTests.capabilities(null);
        Settings.SHOW_FILTERED_POST_TAGS.resetToDefault();
        Settings.HIDE_FILTERED_POSTS.resetToDefault();
        HookStatus.clear();
    }

    @Test
    public void theListLeadsWithTheMatchedTagsInBoldAndStopsAtThirty() {
        assertEquals(Boolean.FALSE, Settings.SHOW_FILTERED_POST_TAGS.defaultValue);
        assertNull("off, the cover is Tumblr's", FilteredCoverTags.line(Arrays.asList("spoilers"), "cats, spoilers"));

        Settings.SHOW_FILTERED_POST_TAGS.save(true);
        CharSequence line = FilteredCoverTags.line(Arrays.asList("Spoilers", "#art"), "cats, my art, SPOILERS, art, , #dogs ");
        assertNotNull(line);
        assertEquals("#Spoilers #art #cats #my" + NO_BREAK + "art #dogs", line.toString());
        StyleSpan[] bold = ((Spanned) line).getSpans(0, line.length(), StyleSpan.class);
        assertEquals("the two matched tags are bold", 2, bold.length);
        List<String> boldTags = new ArrayList<>();
        for (StyleSpan span : bold) {
            assertEquals(Typeface.BOLD, span.getStyle());
            boldTags.add(line.subSequence(((Spanned) line).getSpanStart(span), ((Spanned) line).getSpanEnd(span)).toString());
        }
        boldTags.sort(String.CASE_INSENSITIVE_ORDER);
        assertEquals(Arrays.asList("#art", "#Spoilers"), boldTags);
        String spoken = ((FilteredCoverTags.Line) line).spoken;
        assertTrue(spoken, spoken.startsWith("Tags on this post: ") && spoken.contains("dogs") && !spoken.contains("#"));
        assertTrue(String.join("\n", HookStatus.report()).contains(FilteredCoverTags.SHOWN + " 1"));

        StringBuilder many = new StringBuilder();
        for (int i = 1; i <= 40; i++) many.append(i == 1 ? "" : ", ").append("tag").append(i);
        String[] listed = FilteredCoverTags.line(Arrays.asList("tag40"), many.toString()).toString().split(" ");
        assertEquals(FilteredCoverTags.MOST, listed.length);
        assertEquals("#tag40", listed[0]);
        assertEquals("#tag29", listed[29]);

        assertNull("a post without tags gets no list", FilteredCoverTags.line(new ArrayList<>(), " "));
        Settings.HIDE_FILTERED_POSTS.save(true);
        assertNull("Hide filtered posts takes the covered posts out", FilteredCoverTags.line(Arrays.asList("art"), "art"));
    }

    @Test
    public void theListGoesUnderTheMatchedTagsAndTheCardGrowsUntilItsTakenOff() {
        Context context = RuntimeEnvironment.getApplication();
        RelativeLayout card = new RelativeLayout(context);
        TextView title = text(context, "This post contains filtered tags");
        title.setId(View.generateViewId());
        card.addView(title, below(0, 0));
        LinearLayout matched = new LinearLayout(context);
        matched.setId(View.generateViewId());
        matched.addView(text(context, "#spoilers"));
        card.addView(matched, below(title.getId(), 0));
        TextView viewPost = text(context, "View post");
        viewPost.setId(View.generateViewId());
        card.addView(viewPost, below(matched.getId(), 20));
        FilteredCoverTags.idsForTests = new int[] {title.getId(), matched.getId(), viewPost.getId()};
        layOut(card, 60);

        Settings.SHOW_FILTERED_POST_TAGS.save(true);
        List<String> tags = new ArrayList<>();
        for (int i = 1; i <= 30; i++) tags.add("a much longer tag number " + i);
        FilteredCoverTags.show(card, FilteredCoverTags.line(Arrays.asList("spoilers"), String.join(", ", tags)));

        TextView list = (TextView) card.findViewWithTag(FilteredCoverTags.LIST);
        assertNotNull(list);
        assertEquals("right after the box, so TalkBack reads it before View post", card.indexOfChild(matched) + 1, card.indexOfChild(list));
        assertEquals(View.VISIBLE, list.getVisibility());
        assertEquals(matched.getId(), ((RelativeLayout.LayoutParams) list.getLayoutParams()).getRules()[RelativeLayout.BELOW]);
        assertEquals(list.getId(), ((RelativeLayout.LayoutParams) viewPost.getLayoutParams()).getRules()[RelativeLayout.BELOW]);
        String described = String.valueOf(list.getContentDescription());
        assertTrue(described, described.startsWith("Tags on this post: ") && described.contains("spoilers") && described.indexOf("spoilers") < described.indexOf("number 1"));
        int grown = card.getMinimumHeight();
        assertTrue("grown to hold every line: " + grown, grown > 60 && grown > list.getMeasuredHeight() + title.getMeasuredHeight());

        layOut(card, grown);
        assertTrue("View post sits under the list", viewPost.getTop() >= list.getBottom());

        FilteredCoverTags.show(card, null);
        assertEquals(View.GONE, list.getVisibility());
        assertEquals("the card's own height again", 0, card.getMinimumHeight());
        layOut(card, 60);
        assertEquals("View post back under the box, as Tumblr lays it out", matched.getBottom() + 20, viewPost.getTop());
        assertEquals(1, countTagged(card));

        FilteredCoverTags.show(card, FilteredCoverTags.line(Arrays.asList("spoilers"), "cats"));
        assertEquals("a card filled again keeps one list", 1, countTagged(card));
        assertEquals("#spoilers #cats", list.getText().toString());
    }

    private static TextView text(Context context, String words) {
        TextView view = new TextView(context);
        view.setText(words);
        return view;
    }

    private static RelativeLayout.LayoutParams below(int anchor, int margin) {
        RelativeLayout.LayoutParams params = new RelativeLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        if (anchor != 0) params.addRule(RelativeLayout.BELOW, anchor);
        params.addRule(RelativeLayout.CENTER_HORIZONTAL);
        params.topMargin = margin;
        return params;
    }

    private static void layOut(RelativeLayout card, int height) {
        card.measure(View.MeasureSpec.makeMeasureSpec(400, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(height, View.MeasureSpec.EXACTLY));
        card.layout(0, 0, 400, height);
    }

    private static int countTagged(ViewGroup card) {
        int count = 0;
        for (int k = 0; k < card.getChildCount(); k++) if (FilteredCoverTags.LIST.equals(card.getChildAt(k).getTag())) count++;
        return count;
    }
}
