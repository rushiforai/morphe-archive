/*
 * Original HushPinterest implementation, 2026.
 * Copyright 2026 HushPinterest contributors
 * https://github.com/SysAdminDoc/HushPinterest
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.hushpinterest.extension.pinterest.ads;

import androidx.annotation.Nullable;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import app.hushpinterest.extension.pinterest.settings.FamilyNames;
import app.hushpinterest.extension.pinterest.settings.MutedWordsSetting;
import app.hushpinterest.extension.pinterest.settings.Settings;
import app.hushpinterest.extension.shared.Utils;
import app.hushpinterest.extension.shared.diagnostics.HookStatus;

/**
 * Muted words: a pin whose title, grid title or description holds a word or phrase on the person's
 * list leaves the lists Pinterest shows, matched the way {@link PinWords} matches, so "cake" takes
 * out "Wedding Cake Ideas" but not "cupcakes". Boards, users and stories stay. An empty list, like
 * Pause, takes nothing out.
 *
 * <p>An entry that's an {@code @username} also mutes that account (#65): a pin it saved, made or
 * first pinned leaves too, matched on the username whatever its case, the way
 * {@link BlockedPeople} matches someone you've blocked. The entry still finds its text in a title
 * or description, as it always did.
 */
public final class MutedWords {
    private MutedWords() {}

    /** The family token a muted pin is taken out under, counted apart in Filter feed's report. */
    static final String MUTED = "muted word pin";

    /** The longest username an {@code @} entry is read as. Pinterest's run to 30 characters. */
    static final int MAX_USERNAME = 30;

    /** The list last read, its normalized phrases and its usernames, as one value so a reader never gets half of each. */
    private static final class Read {
        final String saved;
        final List<String> phrases;
        @Nullable final BlockedPeople.Match accounts;

        Read(String saved, List<String> phrases, @Nullable BlockedPeople.Match accounts) {
            this.saved = saved;
            this.phrases = phrases;
            this.accounts = accounts;
        }
    }

    private static volatile Read last = new Read("", Collections.emptyList(), null);

    /** The saved list's phrases, normalized, or none while paused or unreadable; never throws. */
    static List<String> phrases() {
        return saved().phrases;
    }

    /** Who the saved list's {@code @username} entries mute, or null when it has none, is paused or unreadable; never throws. */
    @Nullable
    static BlockedPeople.Match accounts() {
        return saved().accounts;
    }

    private static Read saved() {
        try {
            return Utils.settingsReady() ? readOf(Settings.MUTED_WORDS.get()) : readOf("");
        } catch (Throwable t) {
            HookStatus.threw(FamilyNames.FILTER_FEED, "muted words read", t);
            return readOf("");
        }
    }

    /** [saved]'s entries, normalized. A page reads the same list the one before did, so it's kept. */
    static List<String> phrasesOf(String saved) {
        return readOf(saved).phrases;
    }

    /** The usernames [saved]'s {@code @} entries name, lowercase and without the {@code @}. */
    static Set<String> usernamesOf(String saved) {
        BlockedPeople.Match accounts = readOf(saved).accounts;
        return accounts == null ? Collections.emptySet() : accounts.usernames;
    }

    private static Read readOf(String saved) {
        Read read = last;
        if (read.saved.equals(saved)) return read;
        List<String> phrases = new ArrayList<>();
        Set<String> usernames = new HashSet<>();
        for (String entry : MutedWordsSetting.entries(saved)) {
            String phrase = PinWords.normalize(entry);
            phrases.add(phrase);
            String username = username(phrase);
            if (username != null) usernames.add(username);
        }
        BlockedPeople.Match accounts = usernames.isEmpty() ? null
                : new BlockedPeople.Match(MUTED, Collections.emptySet(), Collections.unmodifiableSet(usernames), false);
        read = new Read(saved, Collections.unmodifiableList(phrases), accounts);
        last = read;
        return read;
    }

    /**
     * The username a normalized entry names when it's an {@code @} and then 1 to
     * {@link #MAX_USERNAME} letters, digits, underscores, dots or hyphens, or null. "@ cake", "@" and
     * "email@site" stay plain phrases.
     */
    @Nullable
    static String username(String phrase) {
        if (phrase.length() < 2 || phrase.charAt(0) != '@') return null;
        String name = phrase.substring(1);
        if (name.codePointCount(0, name.length()) > MAX_USERNAME) return null;
        for (int i = 0; i < name.length(); ) {
            int c = name.codePointAt(i);
            if (!Character.isLetterOrDigit(c) && c != '_' && c != '.' && c != '-') return null;
            i += Character.charCount(c);
        }
        return name;
    }

    /** True when [item] is a pin that says one of [phrases]. */
    static boolean isMuted(Object item, List<String> phrases) {
        if (item == null || phrases.isEmpty()) return false;
        Map<String, Field> fields = ModelFields.of(item.getClass());
        return PinWords.isPin(fields) && PinWords.says(fields, item, phrases);
    }
}
