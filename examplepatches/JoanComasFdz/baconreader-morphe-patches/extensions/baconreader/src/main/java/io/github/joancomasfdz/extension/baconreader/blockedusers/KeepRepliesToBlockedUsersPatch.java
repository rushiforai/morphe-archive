// SPDX-FileCopyrightText: 2026 JoanComasFdz
// SPDX-License-Identifier: GPL-3.0-only

package io.github.joancomasfdz.extension.baconreader.blockedusers;

import static app.morphe.extension.shared.StringRef.str;

import android.text.TextUtils;
import android.view.View;

import com.onelouder.baconreader.Preferences;
import com.onelouder.baconreader.reddit.Comment;

/**
 * Keep replies to blocked users.
 * <p>
 * With BaconReader's "Hide Blocked User comments" on, a blocked user's comment was left out of the thread with every
 * reply under it. The thread now keeps the comment, and its replies show, but the comment's row shows only "Comment
 * from a blocked user": no author line, no text, no media, no awards. With the setting off, BaconReader shows the
 * comment as any other, as before.
 */
@SuppressWarnings("unused")
public final class KeepRepliesToBlockedUsersPatch {
    private KeepRepliesToBlockedUsersPatch() {
    }

    /**
     * Replaces Preferences.getHideBlockedUserComments() in ThreadManager.flattenReplies: a blocked user's comment stays
     * in the thread, with its replies.
     */
    public static boolean hideBlockedComment() {
        return false;
    }

    /** Whether the row of <code>comment</code> stands in for a blocked user's comment. */
    public static boolean isCensored(Object comment) {
        return comment instanceof Comment && ((Comment) comment).author_is_blocked
                && Preferences.getHideBlockedUserComments();
    }

    /** After CommentHolder.updateView reads the comment's body_html: the placeholder's, in Reddit's escaped HTML. */
    public static String html(Object comment, String bodyHtml) {
        if (!isCensored(comment)) return bodyHtml;
        String text = TextUtils.htmlEncode(str("revanced_blocked_user_comment"));
        return TextUtils.htmlEncode("<div class=\"md\"><p><em>" + text + "</em></p></div>");
    }

    /**
     * At the end of CommentHolder.updateView: the author line and the awards of a blocked user's comment are hidden.
     * The row is reused for other comments, so the author line shows again for them; the app sets the awards' own.
     */
    public static void showAuthor(Object comment, View authorLine, View awards) {
        boolean censored = isCensored(comment);
        if (authorLine != null) authorLine.setVisibility(censored ? View.GONE : View.VISIBLE);
        if (censored && awards != null) awards.setVisibility(View.GONE);
    }
}
