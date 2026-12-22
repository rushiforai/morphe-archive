/*
 * Copyright 2026 HushTumblr contributors
 * https://github.com/SysAdminDoc/HushTumblr
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.hushtumblr.extension.tumblr.ui;

import java.util.function.BooleanSupplier;

/** Lets a test outside this package ask a footer button hook as a fresh start of Tumblr would. */
public final class PostFooterForTests {
    private PostFooterForTests() {}

    /** Forgets the answers {@link PostFooter} kept, then asks [hook]. */
    public static boolean askedAfresh(BooleanSupplier hook) {
        PostFooter.forgetAnswersForTests();
        return hook.getAsBoolean();
    }

    /**
     * Keeps [total] as the note count of the footer this thread builds, as {@link PostFooter#footerNotes}
     * does once the patch has written the getters it reads, then answers the comment button's count
     * text for [text].
     */
    public static String commentTextWithNotes(int total, String text) {
        PostFooter.forgetAnswersForTests();
        PostFooter.keepTotal(total);
        try {
            return PostFooter.commentCountText(text);
        } finally {
            PostFooter.forgetNotesForTests();
        }
    }
}
