/*
 * Copyright 2026 HushGram contributors
 * https://github.com/SysAdminDoc/HushGram
 *
 * Ported for Melo. See the included NOTICE file for GPLv3 §7(b) terms.
 */

package app.morphe.extension.instagram.patches.comment;

import java.util.function.BooleanSupplier;

import app.morphe.extension.instagram.utils.Pref;
import app.morphe.extension.shared.Logger;

/**
 * Prevents tapping a comment row from opening the reply bar and keyboard while keeping the
 * explicit Reply link functional.
 */
@SuppressWarnings("unused")
public final class CommentTapReply {
    private CommentTapReply() {
    }

    /**
     * Injected right before a comment row's single-tap handler starts a reply.
     * Returns 1 to suppress the reply, 0 to let Instagram open the reply bar as usual.
     */
    public static int skipReply() {
        return skipReplyWhen(Pref::commentTapNoReply);
    }

    static int skipReplyWhen(BooleanSupplier enabled) {
        try {
            return enabled.getAsBoolean() ? 1 : 0;
        } catch (Throwable failure) {
            Logger.printException(() -> "CommentTapReply skipReply failure", failure);
            return 0;
        }
    }
}
