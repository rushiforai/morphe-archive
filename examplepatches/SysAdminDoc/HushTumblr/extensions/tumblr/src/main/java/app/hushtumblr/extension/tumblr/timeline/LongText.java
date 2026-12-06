/*
 * Copyright 2026 HushTumblr contributors
 * https://github.com/SysAdminDoc/HushTumblr
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.hushtumblr.extension.tumblr.timeline;

import android.text.TextUtils;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.Nullable;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;

import app.hushtumblr.extension.shared.ResourceType;
import app.hushtumblr.extension.shared.ResourceUtils;
import app.hushtumblr.extension.shared.Utils;
import app.hushtumblr.extension.shared.diagnostics.HookStatus;
import app.hushtumblr.extension.tumblr.settings.FamilyNames;
import app.hushtumblr.extension.tumblr.settings.PatchFamily;
import app.hushtumblr.extension.tumblr.settings.Settings;

/**
 * Unfold long text (#24). Every place Tumblr folds text away behind a tap shows all of it instead.
 *
 * <ul>
 *   <li>An author's Keep reading cut. A post's own rows come out whole ({@link #authorCut}), and a
 *   reblog trail entry's cut is dropped where Tumblr builds the entry ({@link #trail}, asked by
 *   {@link LongPosts#trail}).</li>
 *   <li>Tumblr's own height cut, the fade with View post or Expand post under a long post
 *   ({@link #opened}). Posts Tumblr must cut, and the capped cards it draws, keep it.</li>
 *   <li>A blog's description under its avatar, which Tumblr fades out after 3 lines until it's
 *   tapped ({@link #description}).</li>
 *   <li>A Tumblr TV caption, one line with "more" next to it ({@link #tvCaption}).</li>
 *   <li>The reply previews under a post, 2 lines with "read more" ({@link #notePreview}).</li>
 * </ul>
 *
 * <p>With Collapse long posts on too, HushTumblr's own cut still applies to what this unfolds, so a
 * post is cut once, at the length picked there. Tumblr's own text stands while the switch is off,
 * HushTumblr is paused, the settings aren't ready or anything throws.
 */
public final class LongText {
    /** The steps a failure is reported under. */
    static final String CUT_STEP = "post cut";
    static final String DESCRIPTION_STEP = "blog description";
    static final String CAPTION_STEP = "Tumblr TV caption";
    static final String NOTE_STEP = "reply preview";
    static final String TRAIL_STEP = "trail entry cut";

    /** What the diagnostic report counts. Fixed text only. */
    static final String AUTHOR_CUT_UNFOLDED = "Keep reading cut unfolded";
    static final String HEIGHT_CUT_UNFOLDED = "height cut unfolded";
    static final String DESCRIPTION_UNFOLDED = "blog description unfolded";
    static final String DESCRIPTION_FOLDED = "blog description left folded";
    static final String CAPTION_UNFOLDED = "Tumblr TV caption unfolded";
    static final String NOTE_UNFOLDED = "reply preview unfolded";
    static final String TRAIL_UNFOLDED = "trail entry unfolded";

    /** The caption and its "more" link in a Tumblr TV card. Ids in Tumblr's layout, so their names are kept. */
    static final String CAPTION_ID = "post_card_post_text";
    static final String MORE_ID = "post_card_post_text_more";

    /**
     * How many lines a Tumblr TV caption gets. It's drawn over the video, so a very long one still
     * ends in an ellipsis here, and a tap on it opens the post as before.
     */
    static final int CAPTION_LINES = 8;

    /** The description view's one flag, whether it's expanded, found once. */
    @Nullable
    private static volatile Field expandedFlag;
    @Nullable
    private static volatile Class<?> expandedOwner;

    private LongText() {
    }

    /**
     * Injected where Tumblr's post row composer reads whether the author cut the post, on a screen
     * that draws cuts. Answers the cut to go on with: none while the switch is on, so the post's
     * rows come out whole. Never throws.
     */
    public static boolean authorCut(boolean cut) {
        try {
            if (!cut || !on()) return cut;
            HookStatus.counted(FamilyNames.UNFOLD_LONG_TEXT, AUTHOR_CUT_UNFOLDED);
            return false;
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.UNFOLD_LONG_TEXT, CUT_STEP, failure);
            return cut;
        }
    }

    /**
     * Injected where Tumblr's post card binder reads whether a post was opened, as it decides on its
     * own height cut. Answers opened while the switch is on, so the post isn't cut. Never throws.
     */
    public static boolean opened(boolean opened) {
        try {
            if (opened || !on()) return opened;
            HookStatus.counted(FamilyNames.UNFOLD_LONG_TEXT, HEIGHT_CUT_UNFOLDED);
            return true;
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.UNFOLD_LONG_TEXT, CUT_STEP, failure);
            return opened;
        }
    }

    /**
     * Injected in the blog description's setText, right after the text is set and before Tumblr
     * schedules the 3-line height. Marks the view expanded while the switch is on, which skips that
     * height and the fade, and gives back the full height if it was cut before. A tap still folds it.
     * Never throws.
     */
    public static void description(@Nullable TextView view) {
        try {
            if (view == null || !on()) return;
            Field flag = expandedFlag(view.getClass());
            if (flag == null) {
                HookStatus.counted(FamilyNames.UNFOLD_LONG_TEXT, DESCRIPTION_FOLDED);
                return;
            }
            if (flag.getBoolean(view)) return;
            flag.setBoolean(view, true);
            ViewGroup.LayoutParams params = view.getLayoutParams();
            if (params != null && params.height >= 0) {
                params.height = ViewGroup.LayoutParams.WRAP_CONTENT;
                view.setLayoutParams(params);
            }
            view.invalidate();
            HookStatus.counted(FamilyNames.UNFOLD_LONG_TEXT, DESCRIPTION_UNFOLDED);
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.UNFOLD_LONG_TEXT, DESCRIPTION_STEP, failure);
        }
    }

    /**
     * The one boolean field [owner] declares for itself, its expanded flag, or null when it has none
     * or several. The patch checks the description view has exactly one and that it's the flag its
     * height runnable reads.
     */
    @Nullable
    static Field expandedFlag(Class<?> owner) {
        if (owner == expandedOwner) return expandedFlag;
        Field found = null;
        for (Field field : owner.getDeclaredFields()) {
            if (Modifier.isStatic(field.getModifiers()) || field.getType() != boolean.class) continue;
            if (found != null) {
                found = null;
                break;
            }
            found = field;
        }
        if (found != null) found.setAccessible(true);
        expandedFlag = found;
        expandedOwner = owner;
        return found;
    }

    /**
     * Injected first thing where a Tumblr TV card hands its caption and "more" link their taps,
     * after the caption's text is set. Never throws.
     */
    public static void tvCaption(@Nullable View card) {
        try {
            if (card == null || !on()) return;
            View caption = card.findViewById(ResourceUtils.getIdentifier(card.getContext(), ResourceType.ID, CAPTION_ID));
            View more = card.findViewById(ResourceUtils.getIdentifier(card.getContext(), ResourceType.ID, MORE_ID));
            if (caption instanceof TextView) caption((TextView) caption, more);
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.UNFOLD_LONG_TEXT, CAPTION_STEP, failure);
        }
    }

    /**
     * Lets the caption run to [CAPTION_LINES] lines with an ellipsis after, and takes off "more",
     * which only opened the post the caption opens too.
     */
    static void caption(TextView caption, @Nullable View more) {
        if (caption.getMaxLines() != CAPTION_LINES) {
            caption.setSingleLine(false);
            caption.setMaxLines(CAPTION_LINES);
            caption.setEllipsize(TextUtils.TruncateAt.END);
        }
        if (more != null) more.setVisibility(View.GONE);
        HookStatus.counted(FamilyNames.UNFOLD_LONG_TEXT, CAPTION_UNFOLDED);
    }

    /**
     * Injected first thing in the reply preview's setText. Lifts its 2-line limit while the switch
     * is on, so the preview never adds its "read more". Never throws.
     */
    public static void notePreview(@Nullable TextView view) {
        try {
            if (view == null || view.getMaxLines() == Integer.MAX_VALUE || !on()) return;
            view.setMaxLines(Integer.MAX_VALUE);
            HookStatus.counted(FamilyNames.UNFOLD_LONG_TEXT, NOTE_UNFOLDED);
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.UNFOLD_LONG_TEXT, NOTE_STEP, failure);
        }
    }

    /**
     * Asked by {@link LongPosts#trail} for a reblog trail entry its author cut: whether to drop that
     * cut, so the entry is built whole. Never throws.
     */
    static boolean trail() {
        try {
            if (!on()) return false;
            HookStatus.counted(FamilyNames.UNFOLD_LONG_TEXT, TRAIL_UNFOLDED);
            return true;
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.UNFOLD_LONG_TEXT, TRAIL_STEP, failure);
            return false;
        }
    }

    private static boolean on() {
        if (!Utils.settingsReady() || !PatchFamily.Capability.LONG_TEXT.installed()) return false;
        HookStatus.invoked(FamilyNames.UNFOLD_LONG_TEXT);
        return Settings.UNFOLD_LONG_TEXT.get();
    }
}
