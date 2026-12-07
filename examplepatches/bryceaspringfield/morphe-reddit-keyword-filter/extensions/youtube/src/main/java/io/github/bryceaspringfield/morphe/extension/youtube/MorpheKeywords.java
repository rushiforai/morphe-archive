package io.github.bryceaspringfield.morphe.extension.youtube;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import app.morphe.extension.youtube.settings.Settings;

final class MorpheKeywords {

    private static volatile String parsed;
    private static volatile List<String[]> phrases = new ArrayList<>();

    private MorpheKeywords() {
    }

    static boolean applies(boolean search, boolean subscriptions) {
        if (search) return Settings.HIDE_KEYWORD_CONTENT_SEARCH.get();
        if (subscriptions) return Settings.HIDE_KEYWORD_CONTENT_SUBSCRIPTIONS.get();
        return Settings.HIDE_KEYWORD_CONTENT_HOME.get();
    }

    private static List<String[]> phrases() {
        String raw = Settings.HIDE_KEYWORD_CONTENT_PHRASES.get();
        //noinspection StringEquality
        if (raw != parsed) {
            List<String[]> out = new ArrayList<>();
            for (String line : raw.split("\n")) {
                String p = line.trim();
                boolean whole = p.length() > 2 && p.startsWith("\"") && p.endsWith("\"");
                if (whole) p = p.substring(1, p.length() - 1);
                if (p.isEmpty() || (!whole && p.length() < 3)) continue;
                out.add(new String[]{normalize(p), whole ? "1" : ""});
            }
            phrases = out;
            parsed = raw;
        }
        return phrases;
    }

    static String signature() {
        return Settings.HIDE_KEYWORD_CONTENT_PHRASES.get() + "\u0001" + Settings.HIDE_KEYWORD_CONTENT_HOME.get()
                + Settings.HIDE_KEYWORD_CONTENT_SUBSCRIPTIONS.get() + Settings.HIDE_KEYWORD_CONTENT_SEARCH.get();
    }

    static volatile String usedSignature;

    static String match(VideoItem item) {
        usedSignature = signature();
        return match(item.text, item.channelName, item.handle, phrases());
    }

    static String normalize(String s) {
        if (s == null) return "";
        return Normalizer.normalize(s.toLowerCase(Locale.ROOT), Normalizer.Form.NFD).replaceAll("\\p{Mn}", "");
    }

    static String match(String text, String channelName, String handle, List<String[]> list) {
        if (list.isEmpty()) return null;
        String hay = normalize(text) + "\n" + normalize(channelName);
        String normHandle = normalize(handle);
        for (String[] p : list) {
            String phrase = p[0];
            if (normHandle.length() >= 3) {
                String bare = phrase.startsWith("@") ? phrase.substring(1) : phrase;
                if (bare.length() >= 3 && bare.equals(normHandle)) return phrase;
            }
            if (ChannelRules.containsKeyword(hay, phrase, !p[1].isEmpty())) return phrase;
        }
        return null;
    }
}
