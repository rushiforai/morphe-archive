/*
 * Copyright 2026 HushThreads contributors
 * https://github.com/SysAdminDoc/HushThreads
 *
 * Contributed by kuro1337WStuff (https://github.com/kuro1337WStuff) in pull request #45.
 */
package app.morphe.extension.hushthreads.settings;

import android.content.Context;
import android.widget.TextView;

import java.util.Locale;

import app.morphe.extension.shared.L10n;

/**
 * A saved author's first letter on a disc, beside their name. Only what was saved is shown: no
 * picture is looked up, so the viewer stays offline.
 */
final class SavedAvatar extends TextView {
    SavedAvatar(Context context) {
        super(context);
    }

    /** Shows [author] in [name] and its first letter here, or "Unknown author" and "?" when none was saved. */
    void bind(TextView name, String author) {
        name.setText(author == null ? L10n.t(name.getContext(), "Unknown author") : author);
        int first = author != null && author.startsWith("@") ? 1 : 0;
        setText(author == null || first == author.length() ? "?"
                : author.substring(first, author.offsetByCodePoints(first, 1)).toUpperCase(Locale.ROOT));
    }
}
