package app.bin0culars.extension.reddit;

import android.net.Uri;
import app.bin0culars.extension.reddit.settings.BinocularsMods;
import java.util.Locale;
import java.util.regex.Pattern;

public final class ShareDomainPatch {

    private static final String SETTING_KEY = "share_link_domain";
    private static final Pattern DOMAIN_PATTERN = Pattern.compile(
            "^[a-z0-9]([a-z0-9-]*[a-z0-9])?(\\.[a-z0-9]([a-z0-9-]*[a-z0-9])?)+$");

    public static Object rewrite(Object value) {
        return value instanceof String ? rewrite((String) value) : value;
    }

    public static String rewrite(String url) {
        String domain = activeDomain();
        if (url == null || domain == null) {
            return url;
        }
        try {
            Uri uri = Uri.parse(url);
            String host = uri.getHost();
            if (host == null) {
                return url;
            }
            if (isRedditHost(host.toLowerCase(Locale.ROOT))) {
                return uri.buildUpon().authority(domain).build().toString();
            }
            return url;
        } catch (Throwable ignored) {
            return url;
        }
    }

    public static boolean useFullLinks() {
        return activeDomain() != null;
    }

    private static String activeDomain() {
        String choice = BinocularsMods.getChoice(SETTING_KEY);
        if ("vxreddit".equals(choice)) {
            return "vxreddit.com";
        }
        if ("redditez".equals(choice)) {
            return "redditez.com";
        }
        if ("custom".equals(choice)) {
            return normalize(BinocularsMods.getChoiceText(SETTING_KEY));
        }
        return null;
    }

    private static String normalize(String text) {
        if (text == null) {
            return null;
        }
        String s = text.trim().toLowerCase(Locale.ROOT);
        if (s.startsWith("https://")) {
            s = s.substring("https://".length());
        } else if (s.startsWith("http://")) {
            s = s.substring("http://".length());
        }
        int cut = s.length();
        int slash = s.indexOf('/');
        if (slash >= 0 && slash < cut) {
            cut = slash;
        }
        int query = s.indexOf('?');
        if (query >= 0 && query < cut) {
            cut = query;
        }
        int hash = s.indexOf('#');
        if (hash >= 0 && hash < cut) {
            cut = hash;
        }
        s = s.substring(0, cut);
        if (!DOMAIN_PATTERN.matcher(s).matches() || isRedditHost(s)) {
            return null;
        }
        return s;
    }

    private static boolean isRedditHost(String host) {
        return "reddit.com".equals(host) || host.endsWith(".reddit.com");
    }
}
