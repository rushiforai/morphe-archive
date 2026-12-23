/*
 * Copyright 2026 HushTumblr contributors
 * https://github.com/SysAdminDoc/HushTumblr
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.hushtumblr.extension.tumblr.ui;

import androidx.annotation.Nullable;

import java.util.ArrayList;
import java.util.List;

import app.hushtumblr.extension.shared.Utils;
import app.hushtumblr.extension.shared.diagnostics.HookStatus;
import app.hushtumblr.extension.tumblr.settings.FamilyNames;
import app.hushtumblr.extension.tumblr.settings.PatchFamily;
import app.hushtumblr.extension.tumblr.settings.Settings;

/**
 * Plain post text. Tumblr lets a post's author pick a style for each paragraph, and three of them
 * bring a font of their own: Quote (Calluna), Chat (Source Code Pro) and Lucille (Fairwater, a
 * script). Any words can also get a color. With the switch on every paragraph is drawn in Favorit,
 * the font Tumblr uses for the rest, so App font's replacement applies to it too, and in the theme's
 * own text color.
 *
 * <p>One class of Tumblr's draws a post's text and measures it ahead of time. Both ask the
 * paragraph's style for its font, which {@link #font} answers for, and both color the words through
 * one method that walks the paragraph's formats, which {@link #formats} hands a list without the
 * colors. A style's size, spacing, indent and list marks stay, and so do bold, links and mentions.
 * Code keeps its font, since its columns only line up in it.
 *
 * <p>Read as each paragraph is drawn, so a change shows on posts drawn after it.
 */
public final class PlainPostText {
    /** The names Tumblr's font and style enums give their constants. R8 keeps those strings. */
    static final String PLAIN_FONT = "FAVORIT";
    static final String CODE_STYLE = "CODE";

    /** The format that colors words. Tumblr's API models keep their names. */
    static final String COLOR = "com.tumblr.rumblr.model.post.blocks.format.ColorFormat";

    /** What the diagnostic report counts. Fixed text only. */
    static final String FONT = "author's font left out";
    static final String COLORS = "author's colors left out";

    private PlainPostText() {
    }

    /**
     * Injected where Tumblr gets the font of the paragraph it's drawing or measuring, with the
     * paragraph's style and that font. Answers the font to use: the plain one while the switch is
     * on, or the same one. Never throws.
     */
    @Nullable
    public static Object font(@Nullable Object style, @Nullable Object font) {
        try {
            if (!(font instanceof Enum) || !(style instanceof Enum) || !on()) return font;
            Enum<?> picked = (Enum<?>) font;
            if (picked.name().startsWith(PLAIN_FONT) || CODE_STYLE.equals(((Enum<?>) style).name())) return font;
            Object plain = plain(picked);
            if (plain == null) return font;
            HookStatus.counted(FamilyNames.PLAIN_POST_TEXT, FONT);
            return plain;
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.PLAIN_POST_TEXT, "font", failure);
            return font;
        }
    }

    /** The plain font among the constants of the enum {@code picked} is one of, or null. */
    @Nullable
    private static Object plain(Enum<?> picked) {
        for (Object each : picked.getDeclaringClass().getEnumConstants()) {
            if (PLAIN_FONT.equals(((Enum<?>) each).name())) return each;
        }
        return null;
    }

    /**
     * Injected first thing in the method that puts a paragraph's formats on its text, with those
     * formats. Answers the list to use: one without the colors while the switch is on and there are
     * any, or the same one. The post's own list isn't changed. Never throws.
     */
    @Nullable
    public static List<?> formats(@Nullable List<?> formats) {
        try {
            if (formats == null || formats.isEmpty() || !on()) return formats;
            List<Object> kept = new ArrayList<>(formats.size());
            for (Object format : formats) {
                if (format == null || !COLOR.equals(format.getClass().getName())) kept.add(format);
            }
            if (kept.size() == formats.size()) return formats;
            HookStatus.counted(FamilyNames.PLAIN_POST_TEXT, COLORS);
            return kept;
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.PLAIN_POST_TEXT, "colors", failure);
            return formats;
        }
    }

    private static boolean on() {
        if (!Utils.settingsReady() || !PatchFamily.Capability.POST_TEXT_STYLE.installed()) return false;
        HookStatus.invoked(FamilyNames.PLAIN_POST_TEXT);
        return Settings.PLAIN_POST_TEXT.get();
    }
}
