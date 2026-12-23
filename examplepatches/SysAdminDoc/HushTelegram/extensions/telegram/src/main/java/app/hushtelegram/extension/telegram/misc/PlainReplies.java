/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import app.hushtelegram.extension.shared.Utils;
import app.hushtelegram.extension.shared.diagnostics.HookStatus;
import app.hushtelegram.extension.telegram.settings.FamilyNames;
import app.hushtelegram.extension.telegram.settings.Settings;

/**
 * Replies, quotes and link previews in the theme's own color. Telegram draws each one in the colors
 * the person or channel picked for their name, with stripes of two or three colors, a pattern of
 * small emoji or a gift behind it. With {@link Settings#PLAIN_REPLIES} on, its lookup takes the
 * answer it already has for a line that belongs to nobody.
 *
 * <p>Contact cards and code blocks aren't asked about, and neither is the preview on the page where
 * you pick your own color.
 */
public final class PlainReplies {
    private PlainReplies() {}

    static final String PLAIN = "plain replies and quotes";

    /** Telegram's number for a code block's line, whose color is the theme's already. */
    private static final int CODE = 2;

    /**
     * Called as Telegram is about to look up whose colors a line takes, each time it's drawn.
     *
     * @param picked the color Telegram's color page is trying out on this message, below zero for none
     * @param kind   0 for a reply, 1 a quote, 2 a code block, 3 a link preview
     * @return whether the line takes the theme's own color
     */
    public static boolean plain(int picked, int kind) {
        HookStatus.invoked(FamilyNames.AMOLED_BLACK);
        try {
            if (picked >= 0 || kind == CODE || !Utils.settingsReady() || !Settings.PLAIN_REPLIES.get()) return false;
            HookStatus.counted(FamilyNames.AMOLED_BLACK, PLAIN);
            return true;
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.AMOLED_BLACK, "plain replies", failure);
            return false;
        }
    }
}
