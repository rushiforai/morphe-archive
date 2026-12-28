/*
 * Copyright (C) 2026 piko <https://github.com/crimera/piko>
 *
 * See the included NOTICE file for GPLv3 §7(b) terms that apply to this code.
 */

package app.morphe.extension.instagram.patches.comment;

import app.morphe.extension.crimera.sharedPreference.SharedPref;
import app.morphe.extension.instagram.settings.Settings;
import app.morphe.extension.instagram.settings.SettingsStatus;

/** Tells the comment thread to hide its emoji row while the switch is on; otherwise Instagram's own value stays. */
public final class HideCommentEmojiRow {
    private HideCommentEmojiRow() {}

    public static boolean hide(boolean original) {
        return original || (SettingsStatus.hideCommentEmojiRow && SharedPref.getBooleanPref(Settings.HIDE_COMMENT_EMOJI_ROW));
    }
}
