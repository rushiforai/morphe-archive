/*
 * Copyright 2026 HushTumblr contributors
 * https://github.com/SysAdminDoc/HushTumblr
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.hushtumblr.extension.tumblr.ui;

import android.graphics.Typeface;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.style.StyleSpan;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.Nullable;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.WeakHashMap;

import app.hushtumblr.extension.shared.L10n;
import app.hushtumblr.extension.shared.ResourceType;
import app.hushtumblr.extension.shared.ResourceUtils;
import app.hushtumblr.extension.shared.Utils;
import app.hushtumblr.extension.shared.diagnostics.HookStatus;
import app.hushtumblr.extension.tumblr.settings.FamilyNames;
import app.hushtumblr.extension.tumblr.settings.PatchFamily;
import app.hushtumblr.extension.tumblr.settings.Settings;

/**
 * Show tags on filtered posts. Tumblr covers a post that matched one of your filters with a card
 * saying so, and names at most two of the tags that matched. The patch asks this class first thing
 * in the code that fills that card: {@link #line} gets the post's matched tags and Tumblr's own
 * line of all its tags, and {@link #show} puts the answer on the card, in a line of text under
 * Tumblr's box of matched tags and above View post. The matched tags come first, in bold, then the
 * rest of the post's tags, 30 in all at most. Nothing comes from the post's body: a post covered
 * for a filtered word lists its tags only.
 *
 * <p>Tumblr draws the card at a fixed shape, so a long list would be cut off. While the list shows,
 * the card's minimum height is raised to what its lines need; without it the card goes back to its
 * own height. TalkBack reads the list as "Tags on this post:" and the tags.
 *
 * <p>Only while Hide filtered posts is off: that switch takes the covered posts out of the feed.
 */
public final class FilteredCoverTags {
    /** The most tags a card lists. */
    static final int MOST = 30;
    /** What the report counts each time a card lists a post's tags. */
    static final String SHOWN = "filtered post tags listed";
    /** Marks the list's own view on a card, so a card used again for another post finds it. */
    static final String LIST = "hushtumblr_filtered_post_tags";
    /** Tumblr's views on the card, by the names the declared build gives them. */
    static final String TITLE = "filtering_card_title";
    static final String MATCHED = "filtering_card_link";
    static final String VIEW_POST = "filtering_card_peek";
    /** Room left above and below the card's lines when it grows, in dp. */
    private static final int ROOM = 16;
    /** Keeps a tag of several words on one line. */
    private static final char NO_BREAK = (char) 0x00A0;

    /** The title, matched-tags box and View post ids in tests, whose resources don't have Tumblr's. */
    @Nullable
    static int[] idsForTests;

    /** Each card's own minimum height, from before the list first went on it. */
    private static final Map<View, Integer> OWN_HEIGHT = new WeakHashMap<>();

    /** The list as it shows, and as TalkBack reads it. */
    static final class Line extends SpannableStringBuilder {
        final String spoken;

        Line(String spoken) {
            this.spoken = spoken;
        }
    }

    private FilteredCoverTags() {
    }

    /**
     * Injected first thing where Tumblr fills a filtered post's cover, with that post's matched
     * tags and its tags joined by commas. The list to show, matched tags first, or null with the
     * switch off, paused, with Hide filtered posts on, for a post without tags, or before
     * HushTumblr has its settings. Never throws.
     */
    @Nullable
    public static CharSequence line(@Nullable List<?> matched, @Nullable String tags) {
        if (!Utils.settingsReady()) return null;
        try {
            if (!PatchFamily.Capability.FILTERED_COVER_TAGS.installed()) return null;
            HookStatus.invoked(FamilyNames.SHOW_FILTERED_POST_TAGS);
            if (!Settings.SHOW_FILTERED_POST_TAGS.get() || hidingFilteredPosts()) return null;
            List<String> names = new ArrayList<>();
            int leading = names(matched, tags, names);
            if (names.isEmpty()) return null;
            List<String> spoken = new ArrayList<>();
            for (String name : names) spoken.add(L10n.isolate(name));
            Line line = new Line(L10n.f("Tags on this post: %s", L10n.join(spoken)));
            for (int k = 0; k < names.size(); k++) {
                if (k > 0) line.append(' ');
                int start = line.length();
                line.append('#').append(names.get(k).replace(' ', NO_BREAK));
                if (k < leading) line.setSpan(new StyleSpan(Typeface.BOLD), start, line.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            }
            HookStatus.counted(FamilyNames.SHOW_FILTERED_POST_TAGS, SHOWN);
            return line;
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.SHOW_FILTERED_POST_TAGS, "tags", failure);
            return null;
        }
    }

    /**
     * Injected right after {@link #line}, with Tumblr's cover card and that answer. Puts the list on
     * the card, or takes it off for null, so a card Tumblr fills again for another post never keeps
     * the last one's tags. Never throws.
     */
    public static void show(@Nullable View card, @Nullable CharSequence line) {
        try {
            if (!PatchFamily.Capability.FILTERED_COVER_TAGS.installed() || !(card instanceof RelativeLayout)) return;
            RelativeLayout cover = (RelativeLayout) card;
            View found = cover.findViewWithTag(LIST);
            TextView list = found instanceof TextView ? (TextView) found : null;
            if (line == null) {
                if (list == null) return;
                list.setVisibility(View.GONE);
                list.setText(null);
                list.setContentDescription(null);
                fit(cover);
                return;
            }
            if (list == null) list = add(cover);
            if (list == null) return;
            list.setText(line);
            list.setContentDescription(line instanceof Line ? ((Line) line).spoken : null);
            list.setVisibility(View.VISIBLE);
            fit(cover);
            // Tumblr fills its own box of matched tags after this, which can change its height.
            cover.post(() -> fit(cover));
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.SHOW_FILTERED_POST_TAGS, "cover", failure);
        }
    }

    /** Whether Hide filtered posts is in and on, which takes covered posts out of the feed. */
    private static boolean hidingFilteredPosts() {
        return PatchFamily.Capability.FILTERED_POSTS.installed() && Settings.HIDE_FILTERED_POSTS.get();
    }

    /**
     * Puts the tags to list in [out], each once whatever its case and without its #: the matched
     * ones first, then the rest of [tags], Tumblr's comma-joined line of the post's tags, 30 at
     * most. How many matched ones lead.
     */
    static int names(@Nullable List<?> matched, @Nullable String tags, List<String> out) {
        Map<String, String> seen = new LinkedHashMap<>();
        if (matched != null) for (Object tag : matched) {
            if (tag instanceof CharSequence) add(seen, tag.toString());
        }
        int leading = Math.min(seen.size(), MOST);
        if (tags != null) for (String tag : tags.split(",")) add(seen, tag);
        for (String name : seen.values()) {
            if (out.size() == MOST) break;
            out.add(name);
        }
        return leading;
    }

    private static void add(Map<String, String> seen, String raw) {
        String name = trimmed(raw);
        while (name.startsWith("#")) name = trimmed(name.substring(1));
        if (name.isEmpty()) return;
        String key = name.toLowerCase(Locale.ROOT);
        if (!seen.containsKey(key)) seen.put(key, name);
    }

    private static String trimmed(String text) {
        int start = 0, end = text.length();
        while (start < end && blank(text.charAt(start))) start++;
        while (end > start && blank(text.charAt(end - 1))) end--;
        return text.substring(start, end);
    }

    private static boolean blank(char c) {
        return Character.isWhitespace(c) || Character.isSpaceChar(c);
    }

    /**
     * The list's view, made and put on [cover] under Tumblr's box of matched tags, with View post
     * moved under it. Null, reported, when the card doesn't hold those two the way the declared
     * build lays them out.
     */
    @Nullable
    private static TextView add(RelativeLayout cover) {
        int[] ids = ids(cover);
        View matched = ids[1] == 0 ? null : cover.findViewById(ids[1]);
        View viewPost = ids[2] == 0 ? null : cover.findViewById(ids[2]);
        if (matched == null || matched.getParent() != cover) {
            HookStatus.missingViewId(FamilyNames.SHOW_FILTERED_POST_TAGS, MATCHED);
            return null;
        }
        if (viewPost == null || viewPost.getParent() != cover || !(viewPost.getLayoutParams() instanceof RelativeLayout.LayoutParams)
                || ((RelativeLayout.LayoutParams) viewPost.getLayoutParams()).getRules()[RelativeLayout.BELOW] != matched.getId()) {
            HookStatus.missingViewId(FamilyNames.SHOW_FILTERED_POST_TAGS, VIEW_POST);
            return null;
        }
        TextView list = new TextView(cover.getContext());
        list.setId(View.generateViewId());
        list.setTag(LIST);
        list.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        View title = ids[0] == 0 ? null : cover.findViewById(ids[0]);
        if (title instanceof TextView) list.setTextColor(((TextView) title).getTextColors());
        list.setGravity(Gravity.CENTER_HORIZONTAL);
        list.setPaddingRelative(dp(cover, 24), 0, dp(cover, 24), 0);
        list.setClickable(false);
        list.setLongClickable(false);
        list.setLinksClickable(false);
        RelativeLayout.LayoutParams under = new RelativeLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        under.addRule(RelativeLayout.BELOW, matched.getId());
        under.topMargin = dp(cover, 12);
        // Right after the box, so TalkBack reads the list before View post. Gone, RelativeLayout
        // puts View post under the box again, as Tumblr has it.
        cover.addView(list, cover.indexOfChild(matched) + 1, under);
        RelativeLayout.LayoutParams below = (RelativeLayout.LayoutParams) viewPost.getLayoutParams();
        below.addRule(RelativeLayout.BELOW, list.getId());
        viewPost.setLayoutParams(below);
        OWN_HEIGHT.put(cover, cover.getMinimumHeight());
        cover.addOnLayoutChangeListener((view, left, top, right, bottom, oldLeft, oldTop, oldRight, oldBottom) -> {
            if (right - left != oldRight - oldLeft) view.post(() -> fit(cover));
        });
        return list;
    }

    private static int[] ids(View cover) {
        int[] forTests = idsForTests;
        if (forTests != null) return forTests;
        return new int[] {
                ResourceUtils.getIdentifier(cover.getContext(), ResourceType.ID, TITLE),
                ResourceUtils.getIdentifier(cover.getContext(), ResourceType.ID, MATCHED),
                ResourceUtils.getIdentifier(cover.getContext(), ResourceType.ID, VIEW_POST),
        };
    }

    /**
     * Sets [cover]'s minimum height: tall enough for all its lines while the list shows, its own
     * otherwise. Tumblr's card takes the larger of that and its usual shape. Does nothing until the
     * card has a width to measure its lines at.
     */
    static void fit(RelativeLayout cover) {
        try {
            Integer own = OWN_HEIGHT.get(cover);
            if (own == null) return;
            View list = cover.findViewWithTag(LIST);
            int wanted = own;
            if (list != null && list.getVisibility() == View.VISIBLE) {
                int needed = needed(cover);
                if (needed < 0) return;
                wanted = Math.max(own, needed);
            }
            if (cover.getMinimumHeight() != wanted) cover.setMinimumHeight(wanted);
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.SHOW_FILTERED_POST_TAGS, "cover height", failure);
        }
    }

    /** The height [cover]'s lines take, one under the next, with room above and below; -1 before it has a width. */
    private static int needed(RelativeLayout cover) {
        int inner = cover.getWidth() - cover.getPaddingLeft() - cover.getPaddingRight();
        if (inner <= 0) return -1;
        int height = cover.getPaddingTop() + cover.getPaddingBottom() + 2 * dp(cover, ROOM);
        for (int k = 0; k < cover.getChildCount(); k++) {
            View child = cover.getChildAt(k);
            if (child.getVisibility() == View.GONE) continue;
            ViewGroup.LayoutParams params = child.getLayoutParams();
            int above = 0, beneath = 0, sides = 0;
            if (params instanceof ViewGroup.MarginLayoutParams) {
                ViewGroup.MarginLayoutParams margins = (ViewGroup.MarginLayoutParams) params;
                above = margins.topMargin;
                beneath = margins.bottomMargin;
                sides = margins.leftMargin + margins.rightMargin;
            }
            int width = Math.max(0, inner - sides);
            int across;
            if (params != null && params.width >= 0) across = View.MeasureSpec.makeMeasureSpec(Math.min(width, params.width), View.MeasureSpec.EXACTLY);
            else if (params != null && params.width == ViewGroup.LayoutParams.MATCH_PARENT) across = View.MeasureSpec.makeMeasureSpec(width, View.MeasureSpec.EXACTLY);
            else across = View.MeasureSpec.makeMeasureSpec(width, View.MeasureSpec.AT_MOST);
            child.measure(across, View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED));
            height += above + child.getMeasuredHeight() + beneath;
        }
        return height;
    }

    private static int dp(View view, int value) {
        return Math.round(value * view.getResources().getDisplayMetrics().density);
    }
}
