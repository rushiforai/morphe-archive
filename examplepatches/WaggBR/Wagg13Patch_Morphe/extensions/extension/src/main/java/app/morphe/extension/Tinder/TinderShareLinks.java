package app.morphe.extension.tinder.patches;

import android.net.Uri;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Remove parâmetros de rastreamento dos links compartilhados pelo Tinder.
 *
 * <p>O texto compartilhado pode conter mais de uma URL; cada uma é limpa
 * individualmente e o resto do texto é preservado. Qualquer falha devolve a
 * string original.
 */
public final class TinderShareLinks {
    private static final Pattern URL = Pattern.compile("https?://[^\\s]+");

    private static final Set<String> TRACKING = new HashSet<>(Arrays.asList(
            "utm_source", "utm_medium", "utm_campaign", "utm_term", "utm_content", "utm_id",
            "fbclid", "gclid", "dclid", "msclkid", "igshid", "twclid",
            "ref", "referrer", "referral", "referral_code", "affiliate", "aff_id",
            "source", "campaign", "partner", "share_source"
    ));

    private TinderShareLinks() {
    }

    public static String clean(String text) {
        if (text == null || text.isEmpty()) return text;
        try {
            Matcher matcher = URL.matcher(text);
            StringBuilder out = new StringBuilder();
            int last = 0;
            while (matcher.find()) {
                out.append(text, last, matcher.start());
                out.append(cleanUrl(matcher.group()));
                last = matcher.end();
            }
            out.append(text.substring(last));
            return out.toString();
        } catch (Throwable ignored) {
            return text;
        }
    }

    private static String cleanUrl(String url) {
        try {
            Uri uri = Uri.parse(url);
            Uri.Builder builder = uri.buildUpon().clearQuery().fragment(null);
            for (String name : uri.getQueryParameterNames()) {
                if (TRACKING.contains(name.toLowerCase())) continue;
                for (String value : uri.getQueryParameters(name)) {
                    builder.appendQueryParameter(name, value);
                }
            }
            return builder.build().toString();
        } catch (Throwable ignored) {
            return url;
        }
    }
}
