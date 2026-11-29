package io.github.sabopura.violatv.privacy;

import android.content.Intent;

import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Settings;

/**
 * Feature C3. Links Twitch shares carry markers that tell Twitch who shared them and from where
 * (a stream link ends in "?sr=a"; campaigns add tt_ and utm_ parameters). While the switch is on,
 * those parameters leave the link; every other part, such as a VOD's start time, stays.
 */
public final class CleanLinks {
    private static final int FEATURE = Features.PRIVACY_CLEAN_LINKS;
    private static final Pattern TWITCH_URL = Pattern.compile("https?://(?:[a-z0-9-]+\\.)*twitch\\.tv/[^\\s]*", Pattern.CASE_INSENSITIVE);

    private CleanLinks() {
    }

    /** Hook (ReplaceReturn of a shareable item's link). */
    public static String link(String link) {
        try {
            return on() ? clean(link) : link;
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
            return link;
        }
    }

    /**
     * Hook (ReplaceReturn of a VOD's share text, which adds "&t=" to its already cleaned link: with
     * the link's own parameters gone, the first "&" becomes the "?").
     */
    public static String text(String text) {
        try {
            return on() ? cleanText(text) : text;
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
            return text;
        }
    }

    /** Hook (ReplaceCalls of Intent.putExtra(String, String) in React Native's share). */
    public static Intent putExtra(Intent intent, String key, String value) {
        String put = value;
        try {
            if (on() && Intent.EXTRA_TEXT.equals(key)) put = cleanText(value);
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
        }
        return intent.putExtra(key, put);
    }

    private static boolean on() {
        return Settings.enabled(FEATURE) && !Guard.failed(FEATURE);
    }

    /** [text] with every Twitch link in it cleaned. */
    static String cleanText(String text) {
        if (text == null) return null;
        Matcher found = TWITCH_URL.matcher(text);
        StringBuffer out = new StringBuffer();
        while (found.find()) found.appendReplacement(out, Matcher.quoteReplacement(clean(found.group())));
        found.appendTail(out);
        return out.toString();
    }

    /** [url] without tracking parameters (sr, tt_*, utm_*); the rest of it unchanged. */
    static String clean(String url) {
        if (url == null) return null;
        int hash = url.indexOf('#');
        String fragment = hash >= 0 ? url.substring(hash) : "";
        String rest = hash >= 0 ? url.substring(0, hash) : url;
        int question = rest.indexOf('?');
        // A link whose own query was removed before "&t=" was added to it.
        if (question < 0 && rest.indexOf('&') >= 0) question = rest.indexOf('&');
        if (question < 0) return url;
        String base = rest.substring(0, question);
        StringBuilder query = new StringBuilder();
        for (String parameter : rest.substring(question + 1).split("&")) {
            if (parameter.isEmpty() || tracking(parameter)) continue;
            query.append(query.length() == 0 ? '?' : '&').append(parameter);
        }
        return base + query + fragment;
    }

    private static boolean tracking(String parameter) {
        String name = parameter.split("=", 2)[0].toLowerCase(Locale.ROOT);
        return name.equals("sr") || name.startsWith("tt_") || name.startsWith("utm_");
    }
}
