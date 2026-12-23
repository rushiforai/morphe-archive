/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import android.view.View;

import java.util.Collections;
import java.util.Map;
import java.util.WeakHashMap;

import app.hushtelegram.extension.shared.L10n;
import app.hushtelegram.extension.shared.Utils;
import app.hushtelegram.extension.shared.diagnostics.HookStatus;
import app.hushtelegram.extension.shared.settings.StringSetting;
import app.hushtelegram.extension.telegram.settings.FamilyNames;
import app.hushtelegram.extension.telegram.settings.Settings;

/**
 * How a kept message looks in its chat: the person's own words for "deleted" and for Telegram's
 * "edited" next to the time, and, with a switch, the whole bubble at half strength.
 *
 * <p>The words only change what a mark that's already there says. {@link KeepDeleted} asks for the
 * first one when it labels a kept message, and Telegram's own time text asks for the second one
 * right after it reads its own word, which it does for edited messages only. An empty word, one
 * that can't be read, and Pause all leave the usual word.
 *
 * <p>The fade goes through the bubble's own {@code setAlpha}. Telegram's list sets it back to full
 * strength when it moves or reuses a bubble, so whatever Telegram asks for is halved while the
 * bubble shows a kept message, and {@link #showing} says which message that is at the end of each
 * layout.
 */
public final class KeptLook {
    /** The most either word may hold, in Unicode code points: it shares a line with the time. */
    public static final int MAX_MARK_CODE_POINTS = 16;

    /** What a kept message's bubble keeps of its strength. */
    static final float FADE = 0.5f;

    private KeptLook() {}

    /** The bubbles showing a kept message at half strength. Weak, so a closed chat's bubbles can go. */
    private static final Map<Object, Boolean> FADED = Collections.synchronizedMap(new WeakHashMap<Object, Boolean>());

    /** The word a kept message carries in front of its time. */
    static String deletedWord() {
        String own = word(Settings.DELETED_MARK, "deleted word");
        return own.isEmpty() ? L10n.t("deleted") : own;
    }

    /**
     * Called where a bubble's time text has just read Telegram's own word for an edited message.
     *
     * @param stock Telegram's word
     * @return the person's word, or Telegram's when there's none
     */
    public static String editedMark(String stock) {
        HookStatus.invoked(FamilyNames.KEEP_DELETED_MESSAGES);
        String own = word(Settings.EDITED_MARK, "edited word");
        if (own.isEmpty()) return stock;
        HookStatus.counted(FamilyNames.KEEP_DELETED_MESSAGES, "own edited word shown");
        return own;
    }

    /** Whether {@code text} can be saved as one of the words: clean, and short enough. Empty keeps the usual word. */
    public static boolean allowed(String text) {
        return text != null && TitleEmoji.clean(text).equals(text)
                && text.codePointCount(0, text.length()) <= MAX_MARK_CODE_POINTS;
    }

    private static String word(StringSetting setting, String part) {
        try {
            if (!Utils.settingsReady()) return "";
            String cleaned = TitleEmoji.clean(setting.get());
            return allowed(cleaned) ? cleaned : "";
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.KEEP_DELETED_MESSAGES, part, failure);
            return "";
        }
    }

    /**
     * Called at the end of a bubble's layout.
     *
     * @param cell the bubble
     * @param message the message it now shows
     */
    public static void showing(Object cell, Object message) {
        try {
            boolean was = FADED.containsKey(cell);
            boolean fade = message != null && fades() && kept(message);
            if (fade == was) return;
            View bubble = (View) cell;
            // Read before the switch over, so a bubble that's moving keeps the strength it moves at.
            float asked = bubble.getAlpha();
            if (fade) {
                FADED.put(cell, Boolean.TRUE);
                HookStatus.counted(FamilyNames.KEEP_DELETED_MESSAGES, "kept bubble faded");
            } else {
                FADED.remove(cell);
                asked = Math.min(1f, asked / FADE);
            }
            bubble.setAlpha(asked);
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.KEEP_DELETED_MESSAGES, "fade", failure);
        }
    }

    /**
     * Called first in a bubble's {@code setAlpha}.
     *
     * @return the strength to use in place of {@code alpha}: half of it for a kept message
     */
    public static float faded(Object cell, float alpha) {
        return !FADED.isEmpty() && FADED.containsKey(cell) ? alpha * FADE : alpha;
    }

    private static boolean fades() {
        return Utils.settingsReady() && Settings.FADE_DELETED.get() && (KeepDeleted.on() || DeleteForThem.on());
    }

    private static boolean kept(Object message) throws Exception {
        long[] key = KeepDeleted.keys.of(message);
        return KeepDeleted.isKept(key[0], key[1], key[2]);
    }
}
