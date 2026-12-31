package io.github.sabopura.violatv.watch;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * What is worth a notification among the listed channels, each reason once per stream (Seen):
 * - a channel live in a game of the list (by Twitch's name or the one in the viewer's language; letter case, spaces
 *   and marks don't matter, so "overwatch 2" finds "Overwatch 2"),
 * - a channel whose title has a word of the list (letter case doesn't matter),
 * - with Together ticked, two or more of them live in the same game: once for that set of streams.
 * A stream just starting is none of these on its own. At most MOST notes come of one look, so a burst can't flood.
 */
final class Situations {
    static final int MOST = 5;
    static final int GAME = 0;
    static final int WORD = 1;
    static final int TOGETHER = 2;
    static final int SOON = 3;

    private Situations() {
    }

    /** One notification: its reason [kind], the channel a tap opens, and the words it says in English and Japanese. */
    static final class Note {
        final String key;
        final int kind;
        final String login;
        final String titleEn;
        final String titleJa;
        final String textEn;
        final String textJa;

        Note(String key, int kind, String login, String titleEn, String titleJa, String textEn, String textJa) {
            this.key = key;
            this.kind = kind;
            this.login = login;
            this.titleEn = titleEn;
            this.titleJa = titleJa;
            this.textEn = textEn;
            this.textJa = textJa;
        }
    }

    static List<Note> find(List<Live> channels, String[] games, String[] words, boolean together, Seen seen, int limit) {
        List<Note> notes = new ArrayList<>();
        Map<String, List<Live>> playing = new LinkedHashMap<>();
        for (Live channel : channels) {
            if (channel.stream == null) continue;
            String game = simple(channel.game);
            if (!game.isEmpty()) playing.computeIfAbsent(game, g -> new ArrayList<>()).add(channel);
            if (listed(games, channel) && seen.first("g|" + channel.stream + "|" + game)) {
                String shown = channel.gameName();
                notes.add(new Note("g|" + channel.stream, GAME, channel.login, channel.name + " is playing " + shown,
                        channel.name + " が " + shown + " を配信中", channel.title, channel.title));
                if (notes.size() == limit) return notes;
            }
            String word = word(words, channel.title);
            if (word != null && seen.first("w|" + channel.stream + "|" + word.toLowerCase(Locale.ROOT))) {
                notes.add(new Note("w|" + channel.stream, WORD, channel.login, channel.name + ": “" + word + "” in the title",
                        channel.name + " の題に「" + word + "」", channel.title, channel.title));
                if (notes.size() == limit) return notes;
            }
        }
        if (!together) playing.clear();
        for (Map.Entry<String, List<Live>> game : playing.entrySet()) {
            List<Live> with = game.getValue();
            if (with.size() < 2) continue;
            // The streams in one order, however the answer lists them.
            List<String> ids = new ArrayList<>();
            for (Live channel : with) ids.add(channel.stream);
            ids.sort(null);
            StringBuilder streams = new StringBuilder();
            for (String id : ids) streams.append('|').append(id);
            if (!seen.first("t|" + game.getKey() + streams)) continue;
            String shown = with.get(0).gameName();
            notes.add(new Note("t|" + game.getKey(), TOGETHER, with.get(0).login, names(with, " and ", ", ") + " are playing " + shown,
                    names(with, " と ", "、") + " が " + shown + " を配信中",
                    with.size() + " of your favorites, at the same time", "お気に入りの " + with.size() + " 人が同じゲーム"));
            if (notes.size() == limit) return notes;
        }
        return notes;
    }

    /** Whether [channel]'s game is one of [games], by its name or the one in the viewer's language. */
    static boolean listed(String[] games, Live channel) {
        String game = simple(channel.game);
        String shown = simple(channel.gameShown);
        for (String wanted : games) {
            String simple = simple(wanted);
            if (!simple.isEmpty() && (simple.equals(game) || simple.equals(shown))) return true;
        }
        return false;
    }

    /**
     * The first of [words] in [title] (as written in the list), or null; full-width letters and digits match their plain
     * forms, as titles often have them (【ＡＰＥＸ】) (QA 1.1.0, R1a-3).
     */
    static String word(String[] words, String title) {
        String plain = plain(title);
        for (String word : words) {
            if (plain.contains(plain(word))) return word;
        }
        return null;
    }

    /** [text] with full-width letters and digits as their plain forms (NFKC), in lower case. */
    static String plain(String text) {
        return Normalizer.normalize(text, Normalizer.Form.NFKC).toLowerCase(Locale.ROOT);
    }

    /** [name] in lower case with only its letters and digits (full-width ones as plain), so spaces, dashes and marks don't matter. */
    static String simple(String name) {
        StringBuilder kept = new StringBuilder();
        String plain = Normalizer.normalize(name, Normalizer.Form.NFKC);
        for (int i = 0; i < plain.length(); ) {
            int c = plain.codePointAt(i);
            if (Character.isLetterOrDigit(c)) kept.appendCodePoint(Character.toLowerCase(c));
            i += Character.charCount(c);
        }
        return kept.toString();
    }

    /** "A and B", or "A, B and C", with [last] before the last name and [between] before the others. */
    static String names(List<Live> channels, String last, String between) {
        StringBuilder text = new StringBuilder();
        for (int i = 0; i < channels.size(); i++) {
            if (i > 0) text.append(i == channels.size() - 1 ? last : between);
            text.append(channels.get(i).name);
        }
        return text.toString();
    }
}
