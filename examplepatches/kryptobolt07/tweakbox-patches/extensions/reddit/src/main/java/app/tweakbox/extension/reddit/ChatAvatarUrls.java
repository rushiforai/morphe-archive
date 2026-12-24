package app.tweakbox.extension.reddit;

import java.util.Map;

/**
 * Pure rules for choosing a person's avatar URL: Reddit's own precedence, the deterministic default
 * avatar, and the user-key forms a map lookup accepts. No database, cursor or Android state, so
 * {@link ChatCache} only feeds it rows and the rules can be tested alone.
 */
final class ChatAvatarUrls {
    private ChatAvatarUrls() {}

    static boolean isSnoovatarUrl(String url) {
        if (url == null || url.isEmpty()) return false;
        return (url.contains("/snoovatar/") && !url.contains("-headshot"))
                || url.contains("/nft-") || url.contains("/nftv2_") || url.contains("-nftv2_");
    }

    static void putUserAvatar(Map<String, String> map, String userId, String url) {
        if (userId == null || userId.isEmpty() || url == null || url.isEmpty()) return;
        map.put(userId, url);
        String norm = normalizeUserKey(userId);
        if (norm != null && !norm.equals(userId)) {
            map.put(norm, url);
        }
    }

    static String lookupUserAvatar(Map<String, String> map, String userId) {
        if (map == null || userId == null || userId.isEmpty()) return null;
        String exact = map.get(userId);
        if (exact != null && !exact.isEmpty()) return exact;
        String norm = normalizeUserKey(userId);
        if (norm != null) {
            String byNorm = map.get(norm);
            if (byNorm != null && !byNorm.isEmpty()) return byNorm;
        }
        return null;
    }

    private static String normalizeUserKey(String userId) {
        if (userId == null || userId.isEmpty()) return null;
        String s = userId.startsWith("@") ? userId.substring(1) : userId;
        int colon = s.indexOf(':');
        if (colon > 0) s = s.substring(0, colon);
        return s.isEmpty() ? null : s;
    }

    /** Matches native Reddit avatar precedence (Snoovatar/NFT beats NSFW, NSFW hides custom icon behind default). */
    static String pickUserAvatar(String userId, String snoovatarUrl, String iconUrl, boolean isNsfw) {
        if (snoovatarUrl != null && !snoovatarUrl.isEmpty()) return snoovatarUrl;
        if (iconUrl != null && !iconUrl.isEmpty() && iconUrl.contains("-nftv2_")) return iconUrl;
        if (isNsfw) return defaultRedditAvatarUrl(userId);
        if (iconUrl != null && !iconUrl.isEmpty()) return iconUrl;
        return defaultRedditAvatarUrl(userId);
    }

    static String resolveAvatarUrl(Map<String, String> userAvatars, String userId, String fallback) {
        String known = lookupUserAvatar(userAvatars, userId);
        if (known != null && !known.isEmpty()) return known;
        if (fallback != null && (fallback.startsWith("https://") || fallback.startsWith("mxc://")
                || fallback.startsWith("http"))) {
            return fallback;
        }
        String defaultUrl = defaultRedditAvatarUrl(userId);
        if (defaultUrl != null) return defaultUrl;
        return fallback;
    }

    /** One text per picture, shared by every message that shows it. */
    private static final String[] DEFAULTS = new String[8];
    static {
        for (int i = 0; i < DEFAULTS.length; i++) {
            DEFAULTS[i] = "https://www.redditstatic.com/avatars/defaults/v2/avatar_default_" + i + ".png";
        }
    }

    /** Computes Reddit's deterministic default avatar URL (same base-36 mod 8 formula as nuf.a). */
    static String defaultRedditAvatarUrl(String userId) {
        if (userId == null || userId.isEmpty()) return null;
        String local = userId.startsWith("@") ? userId.substring(1) : userId;
        int colon = local.indexOf(':');
        if (colon > 0) local = local.substring(0, colon);
        int underscore = local.lastIndexOf('_');
        String base36 = underscore >= 0 ? local.substring(underscore + 1) : local;
        if (base36.isEmpty()) return null;
        try {
            long numeric = Long.parseLong(base36, 36);
            if (numeric < 0) return null;
            return DEFAULTS[(int) (numeric % 8L)];
        } catch (NumberFormatException ignored) {
            return null;
        }
    }

    static String cleanUrl(String url) {
        if (url == null || url.isEmpty()) return null;
        return url.replace("&amp;", "&");
    }
}
