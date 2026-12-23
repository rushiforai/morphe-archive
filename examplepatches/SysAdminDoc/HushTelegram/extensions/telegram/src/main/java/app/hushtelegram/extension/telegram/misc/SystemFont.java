/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import android.content.Context;
import android.graphics.Paint;
import android.graphics.Typeface;

import androidx.annotation.Nullable;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import app.hushtelegram.extension.shared.Utils;
import app.hushtelegram.extension.shared.diagnostics.HookStatus;
import app.hushtelegram.extension.telegram.settings.FamilyNames;
import app.hushtelegram.extension.telegram.settings.Settings;

/**
 * Telegram draws its regular text in the phone's font but loads bundled Roboto files for medium,
 * italic, extra bold, condensed and monospace text. Each of those loads goes through one method,
 * which asks here first. Telegram 13.0's Wallet also builds a variable Roboto Mono itself, at the
 * weight it wants, and hands the result here. Digits, Instant View and rich-text faces keep
 * Telegram's own files, and so does Wallet's Gram face: it carries the Gram currency sign, which
 * no phone font has.
 *
 * <p>Telegram keeps the medium face it loaded first for the rest of the process, so a change shows
 * everywhere only after a restart.
 */
public final class SystemFont {
    private SystemFont() {}

    /** What code is drawn in while Use system font is on: the phone's monospace, as before there was a choice. */
    public static final String CODE_PHONE = "";
    /** Telegram's own Roboto Mono, with the rest of the text in the phone's font. */
    public static final String CODE_TELEGRAM = "telegram";
    /** Android's typewriter face. */
    public static final String CODE_SERIF = "serif";
    /** The Code font choices, in the order they're listed. */
    public static final List<String> CODE_FONTS =
            Collections.unmodifiableList(Arrays.asList(CODE_PHONE, CODE_TELEGRAM, CODE_SERIF));

    private static final String MONO = "fonts/rmono.ttf";

    /**
     * The face code in messages takes, settled the first time one is drawn or measured. Lines laid
     * out in one face can't be drawn in another, so it holds until Telegram starts again.
     */
    @Nullable
    private static volatile Typeface messageCode;

    /**
     * Asked before Telegram loads a font from its assets.
     *
     * @param asset the asset path Telegram asked for, such as fonts/rmedium.ttf
     * @return the phone's own face for it, or null for Telegram's file
     */
    public static Typeface typeface(String asset) {
        if (asset == null) return null;
        HookStatus.invoked(FamilyNames.USE_SYSTEM_FONT);
        try {
            if (!Utils.settingsReady() || !Settings.USE_SYSTEM_FONT.get()) return null;
            // A font file of your own takes the medium, italic and bold files first (#79).
            Typeface own = CustomFont.forAsset(asset);
            if (own != null) {
                HookStatus.counted(FamilyNames.USE_SYSTEM_FONT, "font file used");
                return own;
            }
            Typeface typeface = forAsset(asset);
            if (typeface != null) HookStatus.counted(FamilyNames.USE_SYSTEM_FONT, "system font used");
            return typeface;
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.USE_SYSTEM_FONT, "system font", failure);
            return null;
        }
    }

    /**
     * Asked after Telegram builds a face from one of its asset files itself rather than through
     * the loader above. Wallet does that for card numbers and amounts, with a weight it sets.
     *
     * @param asset the asset path the face was built from, such as fonts/rmono_var.ttf
     * @param built the face Telegram built
     * @return the phone's face for that file at the same weight and slant, or Telegram's own
     */
    public static Typeface built(String asset, Typeface built) {
        if (asset == null || built == null) return built;
        HookStatus.invoked(FamilyNames.USE_SYSTEM_FONT);
        try {
            if (!Utils.settingsReady() || !Settings.USE_SYSTEM_FONT.get()) return built;
            Typeface family = forAsset(asset);
            if (family == null) return built;
            Typeface typeface = Typeface.create(family, built.getWeight(), built.isItalic());
            HookStatus.counted(FamilyNames.USE_SYSTEM_FONT, "system font used");
            return typeface;
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.USE_SYSTEM_FONT, "system font", failure);
            return built;
        }
    }

    /**
     * Asked each time Telegram puts a face on the paint that measures or draws code in a message.
     * That text never loads a file: Telegram names the phone's monospace face itself, so
     * {@link #typeface} doesn't see it. Telegram also tells code apart by that very face when it
     * sends a message, so only what goes onto a paint is changed, never what a style says it is.
     *
     * @param face the face Telegram is about to use, for code or for any other style
     * @return the face picked for code when it was the phone's monospace, or the same face
     */
    public static Typeface monospace(Typeface face) {
        if (face == null || face != Typeface.MONOSPACE) return face;
        Typeface settled = messageCode;
        if (settled != null) return settled;
        HookStatus.invoked(FamilyNames.USE_SYSTEM_FONT);
        try {
            if (!Utils.settingsReady()) return face;
            Typeface picked = Settings.USE_SYSTEM_FONT.get()
                    ? preview(Utils.getContext(), Settings.CODE_FONT.get()) : face;
            if (picked == null) picked = face;
            if (picked != face) HookStatus.counted(FamilyNames.USE_SYSTEM_FONT, "code font used");
            messageCode = picked;
            return picked;
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.USE_SYSTEM_FONT, "code font", failure);
            return face;
        }
    }

    /** Takes the pick up again, as a new start would. */
    static void startAgain() {
        messageCode = null;
    }

    /** The phone's face matching a bundled file's weight and style, or null for one this leaves alone. */
    static Typeface forAsset(String asset) {
        switch (asset) {
            case "fonts/rmedium.ttf":
                return Typeface.create(null, 500, false);
            case "fonts/rmediumitalic.ttf":
                return Typeface.create(null, 500, true);
            case "fonts/ritalic.ttf":
                return Typeface.create(null, 400, true);
            case "fonts/rextrabold.ttf":
                return Typeface.create(null, 800, false);
            case "fonts/rcondensedbold.ttf":
                return Typeface.create(Typeface.create("sans-serif-condensed", Typeface.NORMAL), 700, false);
            case MONO:
            // Wallet's variable Roboto Mono. The phone's monospace keeps the fixed-width columns
            // its card numbers rely on; the weight Wallet asked for comes from built().
            case "fonts/rmono_var.ttf":
                return code(Settings.CODE_FONT.get());
            default:
                return null;
        }
    }

    /** The face code is drawn in under a saved choice, or null for Telegram's own file. Anything unknown reads as the phone's. */
    @Nullable
    private static Typeface code(String choice) {
        if (CODE_TELEGRAM.equals(choice)) return null;
        if (CODE_SERIF.equals(choice)) {
            Typeface serif = Typeface.create("serif-monospace", Typeface.NORMAL);
            // A phone without that family answers with its regular face, which would break code's columns.
            if (fixedWidth(serif)) return serif;
        }
        return Typeface.MONOSPACE;
    }

    /** Whether narrow and wide letters take the same room in the face. */
    static boolean fixedWidth(@Nullable Typeface face) {
        if (face == null) return false;
        Paint paint = new Paint();
        paint.setTextSize(100);
        paint.setTypeface(face);
        return Math.abs(paint.measureText("iiii") - paint.measureText("MMMM")) < 1;
    }

    /** The face a choice stands for, to draw its own name in the list, or null when it can't be loaded. */
    @Nullable
    public static Typeface preview(Context context, String choice) {
        try {
            return CODE_TELEGRAM.equals(choice) ? Typeface.createFromAsset(context.getAssets(), MONO) : code(choice);
        } catch (RuntimeException missing) {
            return null;
        }
    }
}
