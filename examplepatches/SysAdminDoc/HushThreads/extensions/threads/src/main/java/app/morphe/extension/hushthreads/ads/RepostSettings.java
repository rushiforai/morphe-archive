/*
 * Copyright 2026 HushThreads contributors
 * https://github.com/SysAdminDoc/HushThreads
 */
package app.morphe.extension.hushthreads.ads;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;

import app.morphe.extension.hushthreads.comments.CommentFilter;
import app.morphe.extension.shared.settings.StringSetting;

/**
 * Whose reposts Hide reposts takes out, which isn't a switch. {@link
 * app.morphe.extension.hushthreads.settings.Settings} holds only switches, so the list is kept
 * here, the way Filter comments keeps its words. A settings file carries it as a value.
 */
public final class RepostSettings {
    private RepostSettings() {
    }

    /**
     * The usernames whose reposts come out, one a line or separated by commas, with or without the
     * @ in front. Empty, the default, means every repost.
     */
    public static final StringSetting ACCOUNTS =
            new StringSetting("hushthreads_hide_repost_accounts", "", false);

    /** The last list read, and the text it was read from. */
    private static volatile Parsed last = new Parsed("", Collections.emptySet());

    /**
     * The usernames in {@link #ACCOUNTS}, lower-cased and without the @, or an empty set for every
     * repost. Read once for each change of the list, since every feed item asks.
     */
    static Set<String> accounts() {
        String saved = ACCOUNTS.get();
        Parsed known = last;
        if (known.text.equals(saved)) return known.accounts;
        Parsed parsed = new Parsed(saved, parse(saved));
        last = parsed;
        return parsed.accounts;
    }

    /** The usernames written in [saved], the way Filter comments reads its list, each without its @. */
    static Set<String> parse(String saved) {
        Set<String> accounts = new LinkedHashSet<>();
        for (String entry : CommentFilter.patterns(saved)) {
            // FF20 is the wider @ a Chinese or Japanese keyboard types.
            boolean at = entry.charAt(0) == '@' || entry.charAt(0) == 0xFF20;
            String name = at ? CommentFilter.trimmed(entry.substring(1)) : entry;
            if (!name.isEmpty()) accounts.add(name);
        }
        return Collections.unmodifiableSet(accounts);
    }

    private static final class Parsed {
        final String text;
        final Set<String> accounts;

        Parsed(String text, Set<String> accounts) {
            this.text = text;
            this.accounts = accounts;
        }
    }
}
