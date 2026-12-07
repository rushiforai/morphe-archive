/*
 * Ported and adapted for KazeXor Patches (Threads X0R) from
 * https://github.com/SysAdminDoc/HushThreads (GPL-3.0).
 * Original upstream copyright and license notices preserved below.
 */
/*
 * Copyright 2026 HushThreads contributors
 * https://github.com/SysAdminDoc/HushThreads
 */
package app.zaxor.extension.threads.comments;

import app.zaxor.extension.threads.shared.settings.StringSetting;

/**
 * What a reply is matched against, which isn't a switch. {@link
 * app.zaxor.extension.threads.settings.Settings} holds only switches, which is all a settings
 * file carries, so the patterns are kept here, the way a save's choices are.
 */
public final class CommentSettings {
    private CommentSettings() {
    }

    /**
     * The words and domains a reply is matched against, one a line or separated by commas. A shop's
     * domain such as shopee.vn takes out the replies linking to it. Matched whatever the letter
     * case. Empty by default.
     */
    public static final StringSetting FILTER_COMMENT_PATTERNS =
            new StringSetting("hushthreads_filter_comment_patterns", "", false);
}
