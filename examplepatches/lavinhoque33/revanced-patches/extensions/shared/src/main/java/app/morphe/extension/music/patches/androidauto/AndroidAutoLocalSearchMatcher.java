/*
 * Copyright (C) 2026 lavin33
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavin33, 2026-12-04
 * Written by lavin33, 2026-12-04.
 */
package app.morphe.extension.music.patches.androidauto;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Android-free matching of an Android Auto search query against downloaded songs: case and accents are folded,
 * title and artist are searched, and the best matches come first.
 */
final class AndroidAutoLocalSearchMatcher {
    static final int MAX_SONGS = 50;
    static final int MAX_LISTS = 5;

    private static final int TIER_TITLE_EQUALS = 0;
    private static final int TIER_TITLE_STARTS = 1;
    private static final int TIER_TITLE_WORDS = 2;
    private static final int TIER_TITLE_OR_ARTIST_WORDS = 3;
    private static final int TIER_SUBSTRING = 4;
    private static final int NO_MATCH = -1;

    /** A downloaded song. {@code handle} is whatever the caller needs to build its row; it is never inspected. */
    record Song<T>(T handle, String listId, String title, String artist) {}

    /** A downloaded list the songs sit in. {@code id} is the key {@link Song#listId()} refers to. */
    record Playlist<T>(String id, T handle, String title) {}

    record Found<T>(List<Song<T>> songs, List<Playlist<T>> playlists) {}

    private AndroidAutoLocalSearchMatcher() {}

    /**
     * Lower case, without accents, letters and digits only, words separated by one space. Apostrophes vanish, so
     * "dont" finds "Don't".
     */
    static String fold(String text) {
        String decomposed = Normalizer.normalize(text, Normalizer.Form.NFKD);
        StringBuilder folded = new StringBuilder(decomposed.length());
        boolean pendingSpace = false;
        for (int index = 0; index < decomposed.length(); ) {
            int codePoint = decomposed.codePointAt(index);
            index += Character.charCount(codePoint);
            if (isCombiningMark(codePoint) || isApostrophe(codePoint)) continue;

            if (!Character.isLetterOrDigit(codePoint)) {
                pendingSpace = folded.length() > 0;
                continue;
            }
            if (pendingSpace) folded.append(' ');
            pendingSpace = false;
            appendLetter(folded, codePoint);
        }
        return folded.toString();
    }

    /**
     * The songs that match, best first and each song once, and the playlists that hold a match or whose title
     * matches. Playlists that match by title come first.
     */
    static <T> Found<T> search(String query, List<Song<T>> songs, List<Playlist<T>> playlists) {
        String folded = fold(query);
        if (folded.isEmpty()) return new Found<>(List.of(), List.of());

        List<String> tokens = List.of(folded.split(" "));
        List<Ranked<Song<T>>> matches = new ArrayList<>();
        for (Song<T> song : songs) {
            int tier = tier(folded, tokens, fold(song.title()), fold(song.artist()));
            if (tier != NO_MATCH) matches.add(new Ranked<>(song, tier, song.title().length()));
        }
        matches.sort(RANK_ORDER);

        List<Song<T>> found = new ArrayList<>();
        Set<String> seen = new HashSet<>();
        Set<String> holders = new LinkedHashSet<>();
        for (Ranked<Song<T>> match : matches) {
            Song<T> song = match.item();
            holders.add(song.listId());
            // One row per song, even when several downloaded playlists hold it.
            if (found.size() < MAX_SONGS && seen.add(fold(song.title()) + "|" + fold(song.artist()))) {
                found.add(song);
            }
        }
        return new Found<>(found, matchingPlaylists(folded, tokens, playlists, holders));
    }

    private static <T> List<Playlist<T>> matchingPlaylists(String folded, List<String> tokens,
            List<Playlist<T>> playlists, Set<String> holders) {
        List<Ranked<Playlist<T>>> byTitle = new ArrayList<>();
        Map<String, Playlist<T>> byId = new LinkedHashMap<>();
        for (Playlist<T> playlist : playlists) {
            byId.putIfAbsent(playlist.id(), playlist);
            int tier = tier(folded, tokens, fold(playlist.title()), "");
            if (tier != NO_MATCH) byTitle.add(new Ranked<>(playlist, tier, playlist.title().length()));
        }
        byTitle.sort(RANK_ORDER);

        Map<String, Playlist<T>> chosen = new LinkedHashMap<>();
        for (Ranked<Playlist<T>> match : byTitle) chosen.putIfAbsent(match.item().id(), match.item());
        for (String holder : holders) {
            Playlist<T> playlist = byId.get(holder);
            if (playlist != null) chosen.putIfAbsent(holder, playlist);
        }
        List<Playlist<T>> result = new ArrayList<>(chosen.values());
        return result.size() > MAX_LISTS ? new ArrayList<>(result.subList(0, MAX_LISTS)) : result;
    }

    /** Lower tiers are better; {@link #NO_MATCH} when a word of the query is nowhere to be found. */
    static int tier(String folded, List<String> tokens, String title, String artist) {
        if (title.equals(folded)) return TIER_TITLE_EQUALS;
        if (title.startsWith(folded)) return TIER_TITLE_STARTS;

        List<String> titleWords = words(title);
        if (allStartAWord(tokens, titleWords)) return TIER_TITLE_WORDS;

        List<String> allWords = new ArrayList<>(titleWords);
        allWords.addAll(words(artist));
        if (allStartAWord(tokens, allWords)) return TIER_TITLE_OR_ARTIST_WORDS;

        String both = title + " " + artist;
        for (String token : tokens) if (!both.contains(token)) return NO_MATCH;
        return TIER_SUBSTRING;
    }

    private static boolean allStartAWord(List<String> tokens, List<String> words) {
        for (String token : tokens) {
            boolean found = false;
            for (String word : words) {
                if (word.startsWith(token)) {
                    found = true;
                    break;
                }
            }
            if (!found) return false;
        }
        return true;
    }

    private static List<String> words(String folded) {
        return folded.isEmpty() ? List.of() : List.of(folded.split(" "));
    }

    private record Ranked<I>(I item, int tier, int titleLength) {}

    /** Stable: equal matches keep the order the caller listed them in. */
    private static final Comparator<Ranked<?>> RANK_ORDER = Comparator.<Ranked<?>>comparingInt(Ranked::tier)
            .thenComparingInt(Ranked::titleLength);

    private static boolean isCombiningMark(int codePoint) {
        int type = Character.getType(codePoint);
        return type == Character.NON_SPACING_MARK || type == Character.COMBINING_SPACING_MARK
                || type == Character.ENCLOSING_MARK;
    }

    private static boolean isApostrophe(int codePoint) {
        return codePoint == '\'' || codePoint == '\u2019' || codePoint == '\u2018' || codePoint == '\u02BC';
    }

    /** Letters that have no accent form still fold to their plain spelling. */
    private static void appendLetter(StringBuilder folded, int codePoint) {
        switch (codePoint) {
            case '\u00DF' -> folded.append("ss");
            case '\u00E6', '\u00C6' -> folded.append("ae");
            case '\u0153', '\u0152' -> folded.append("oe");
            case '\u00F8', '\u00D8' -> folded.append('o');
            case '\u0111', '\u0110' -> folded.append('d');
            case '\u0142', '\u0141' -> folded.append('l');
            default -> folded.appendCodePoint(Character.toLowerCase(codePoint));
        }
    }
}
