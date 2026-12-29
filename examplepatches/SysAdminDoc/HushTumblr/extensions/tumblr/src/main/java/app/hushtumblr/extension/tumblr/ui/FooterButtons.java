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
 * Footer buttons on the right. Tumblr lays a post's footer buttons out in one Compose row that
 * starts at the left edge: reply, reblog and like each take an equal share of the width, so they
 * spread across the footer, and save and share follow at their own size. The patch hands this
 * class the row's arrangement with the one that packs a row against its right edge, and each of
 * the three shares with the plain size the other buttons get. While the switch is on the row is
 * packed right and the buttons sit together at the right edge, the way older Tumblr versions
 * drew them; off, it's Tumblr's own layout. Every button keeps its tap and its count.
 */
public final class FooterButtons {
    /** What the report counts each time a footer row is packed against its right edge. */
    static final String GROUPED = "footer rows packed right";

    private FooterButtons() {
    }

    /**
     * Injected where the footer picks its row's arrangement, with Tumblr's own in {@code start} and
     * Compose's right-edge arrangement in {@code end}. Answers {@code end} while the switch is on,
     * {@code start} otherwise. Never throws.
     */
    public static Object arrangement(Object start, Object end) {
        if (end == null || !grouped(true)) return start;
        return end;
    }

    /**
     * Injected right after the footer gives reply, reblog or like its share of the row, with that
     * share in {@code weighted} and the plain size it was made from in {@code plain}. Answers
     * {@code plain} while the switch is on, so the button takes only its own width, and
     * {@code weighted} otherwise. Never throws.
     */
    public static Object width(Object weighted, Object plain) {
        if (plain == null || !grouped(false)) return weighted;
        return plain;
    }

    /** Whether the switch is on and its hooks are in, counting a packed row when {@code count}. */
    private static boolean grouped(boolean count) {
        if (!Utils.settingsReady()) return false;
        try {
            if (!PatchFamily.Capability.FOOTER_LAYOUT.installed()) return false;
            if (count) HookStatus.invoked(FamilyNames.FOOTER_BUTTONS_RIGHT);
            if (!Settings.FOOTER_BUTTONS_RIGHT.get()) return false;
            if (count) HookStatus.counted(FamilyNames.FOOTER_BUTTONS_RIGHT, GROUPED);
            return true;
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.FOOTER_BUTTONS_RIGHT, "footer", failure);
            return false;
        }
    }
}
