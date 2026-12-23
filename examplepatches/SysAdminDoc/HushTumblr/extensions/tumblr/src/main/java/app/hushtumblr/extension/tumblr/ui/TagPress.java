/*
 * Copyright 2026 HushTumblr contributors
 * https://github.com/SysAdminDoc/HushTumblr
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.hushtumblr.extension.tumblr.ui;

import android.view.View;
import android.widget.TextView;

import app.hushtumblr.extension.shared.L10n;
import app.hushtumblr.extension.shared.Utils;
import app.hushtumblr.extension.shared.diagnostics.HookStatus;
import app.hushtumblr.extension.tumblr.settings.FamilyNames;
import app.hushtumblr.extension.tumblr.settings.HiddenWords;
import app.hushtumblr.extension.tumblr.settings.PatchFamily;
import app.hushtumblr.extension.tumblr.settings.Settings;

/** Touch and hold a tag under a post to add it to the hidden words, with an Undo. A tap still opens the tag. */
public final class TagPress {
    private TagPress() {}

    /**
     * Called right after Tumblr writes [tag] on [chip]. Tumblr reuses its chips, so one that isn't
     * wanted anymore gives its long press back.
     */
    public static void bind(TextView chip, String tag) {
        try {
            String word = wanted() ? HiddenWords.entry(tag) : null;
            if (word != null) {
                chip.setOnLongClickListener(new Press(word, chip.getText().toString()));
            } else if (chip.isLongClickable()) {
                chip.setOnLongClickListener(null);
                chip.setLongClickable(false);
            }
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.HIDE_POSTS_WITH_WORDS, "long press on a tag", failure);
        }
    }

    /** Only while the added word would hide anything: the filter is on and it looks at tags. */
    static boolean wanted() {
        if (!Utils.settingsReady() || !PatchFamily.Capability.TAG_PRESS.installed()) return false;
        HookStatus.invoked(FamilyNames.HIDE_POSTS_WITH_WORDS);
        return Settings.TAG_PRESS_TO_HIDE.get() && Settings.HIDE_POSTS_WITH_WORDS.get() && Settings.WORDS_TAGS.get();
    }

    private static final class Press implements View.OnLongClickListener {
        private final String word;
        /** What the chip read with this tag on it. */
        private final String written;

        Press(String word, String written) {
            this.word = word;
            this.written = written;
        }

        @Override public boolean onLongClick(View view) {
            // Tumblr's tag carousel takes chips from the same pool and writes its own tag on them.
            if (!written.contentEquals(((TextView) view).getText()) || !wanted()) return false;
            Utils.runOnBackgroundThread(() -> hide(view, word));
            return true;
        }
    }

    private static void hide(View chip, String word) {
        String shown = L10n.isolate("#" + word);
        if (HiddenWords.has(word)) {
            Utils.showToastShort(L10n.f("%1$s is already in your words to hide", shown));
            return;
        }
        HiddenWords.Added added = HiddenWords.add(word);
        if (added == null) {
            Utils.showToastShort(L10n.t("Couldn't save the word. Your list may be full."));
            return;
        }
        Utils.runOnMainThread(() -> UndoBar.show(chip.getContext(), L10n.f("Hiding posts with %1$s from now on", shown),
                () -> Utils.runOnBackgroundThread(() -> Utils.showToastShort(HiddenWords.undo(added)
                        ? L10n.f("%1$s isn't hidden anymore", shown) : L10n.t("Couldn't undo that. Edit Words to hide instead.")))));
    }
}
