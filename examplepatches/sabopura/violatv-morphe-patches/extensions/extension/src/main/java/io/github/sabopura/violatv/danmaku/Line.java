package io.github.sabopura.violatv.danmaku;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import io.github.sabopura.violatv.emotes.Emotes;

/**
 * A message as it flies: its pieces in order, each some words or one emote. An emote is its name and its
 * image's address: Twitch's own (the message names it), or a BetterTTV, FrankerFaceZ or 7TV one (a word that
 * is its code, while feature E1 has its lists). With [images] off (Twitch's emotes shown as text) every piece is words.
 */
final class Line {
    /** Twitch's emote images, at twice the base size (about the text's height on a phone). */
    static final String TWITCH = "https://static-cdn.jtvnw.net/emoticons/v2/%s/default/dark/2.0";
    /** Each piece's words, or its emote's name. */
    final List<String> texts = new ArrayList<>();
    /** Each piece's emote image address, or null for words. */
    final List<String> urls = new ArrayList<>();
    private final boolean images;
    private final StringBuilder words = new StringBuilder();
    private final StringBuilder plain = new StringBuilder();

    Line(boolean images) {
        this.images = images;
    }

    /** Adds [text]; each word in it that [emotes] names (word to image address), or that is a third-party code, is an emote. */
    void text(String text, Map<String, String> emotes) {
        int length = text.length();
        int start = 0;
        while (start < length) {
            boolean space = Character.isWhitespace(text.charAt(start));
            int end = start;
            while (end < length && Character.isWhitespace(text.charAt(end)) == space) end++;
            String word = text.substring(start, end);
            String url = space || !images ? null : emotes.containsKey(word) ? emotes.get(word) : Emotes.urlOf(word);
            if (url == null) {
                words.append(word);
                plain.append(word);
            } else {
                emote(word, url);
            }
            start = end;
        }
    }

    void text(String text) {
        text(text, Collections.emptyMap());
    }

    /** Adds Twitch's emote [id], which the message types as [name]. */
    void twitch(String name, String id) {
        if (images) emote(name, String.format(TWITCH, id));
        else text(name);
    }

    private void emote(String name, String url) {
        end();
        texts.add(name);
        urls.add(url);
        plain.append(name);
    }

    /** Ends the words so far as a piece. */
    private void end() {
        if (words.length() == 0) return;
        texts.add(words.toString());
        urls.add(null);
        words.setLength(0);
    }

    /** Ends the line: its last words become a piece, and the spaces at either end go. */
    Line done() {
        end();
        int last = texts.size() - 1;
        if (last >= 0 && urls.get(last) == null) trim(last, texts.get(last).replaceAll("\\s+$", ""));
        if (!texts.isEmpty() && urls.get(0) == null) trim(0, texts.get(0).replaceAll("^\\s+", ""));
        return this;
    }

    /** Sets the words of [piece] to [text], or drops the piece when nothing is left. */
    private void trim(int piece, String text) {
        if (text.isEmpty()) {
            texts.remove(piece);
            urls.remove(piece);
        } else {
            texts.set(piece, text);
        }
    }

    /** Adds one final piece (words with null [url], or an emote with its image [url]) directly; for filtered/translated lines. */
    void piece(String text, String url) {
        texts.add(text);
        urls.add(url);
        plain.append(text);
    }

    /** The message as plain text (emotes as their names), as the chat filters read it. */
    String plain() {
        return plain.toString().trim();
    }
}
