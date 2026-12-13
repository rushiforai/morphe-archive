/*
 * Copyright 2026 HushTumblr contributors
 * https://github.com/SysAdminDoc/HushTumblr
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.hushtumblr.extension.tumblr.ui;

import app.hushtumblr.extension.shared.Utils;
import app.hushtumblr.extension.shared.diagnostics.HookStatus;
import app.hushtumblr.extension.tumblr.settings.FamilyNames;
import app.hushtumblr.extension.tumblr.settings.PatchFamily;
import app.hushtumblr.extension.tumblr.settings.Settings;

/**
 * Open replies without the keyboard (#28). A tap on the comment button under a post opens its
 * notes with the reply box focused, which brings the keyboard up over the replies. Whoever opens
 * the notes says whether the box should take the focus, and Tumblr writes that into the screen's
 * arguments. The patch asks {@link #focus} for the value as it's written, so with the switch on the
 * notes open with the keyboard down, and a tap on the reply box brings it up as usual.
 */
public final class ReplyKeyboard {
    /** What the report counts each time a notes screen is kept from focusing its reply box. */
    static final String KEPT_DOWN = "keyboard kept down";

    private ReplyKeyboard() {
    }

    /**
     * Injected where Tumblr writes whether a post's notes open with the reply box focused, with the
     * value it was about to write (0 or 1). Answers the value to write: Tumblr's, or false while the
     * switch is on. Never throws.
     */
    public static boolean focus(int focus) {
        try {
            if (focus == 0) return false;
            if (!on()) return true;
            HookStatus.counted(FamilyNames.NO_REPLY_KEYBOARD, KEPT_DOWN);
            return false;
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.NO_REPLY_KEYBOARD, "reply focus", failure);
            return focus != 0;
        }
    }

    private static boolean on() {
        if (!Utils.settingsReady() || !PatchFamily.Capability.REPLY_KEYBOARD.installed()) return false;
        HookStatus.invoked(FamilyNames.NO_REPLY_KEYBOARD);
        return Settings.NO_REPLY_KEYBOARD.get();
    }
}
