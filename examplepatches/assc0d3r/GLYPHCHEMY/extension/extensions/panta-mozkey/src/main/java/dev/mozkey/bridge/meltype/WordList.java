// SPDX-License-Identifier: GPL-3.0-or-later
// Derived from Meltype (https://github.com/yksr-melt/Meltype)
// Copyright (C) 2026 Meltype Contributors
package dev.mozkey.bridge.meltype;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/**
 * Word set with exact and prefix queries, backed by {@link PackedWordSet}.
 */
public final class WordList {
    private final PackedWordSet set;

    public WordList(Collection<String> words) {
        this.set = PackedWordSet.fromWords(words instanceof List ? (List<String>) words : new ArrayList<>(words));
    }

    public int count() {
        return set.count();
    }

    public boolean containsWord(CharSequence text) {
        return set.contains(text);
    }

    public boolean containsWord(CharSequence text, int start, int end) {
        return set.contains(text, start, end);
    }

    public boolean hasPrefix(CharSequence text) {
        return set.hasPrefix(text);
    }

    public boolean hasPrefix(CharSequence text, int start, int end) {
        return set.hasPrefix(text, start, end);
    }
}
