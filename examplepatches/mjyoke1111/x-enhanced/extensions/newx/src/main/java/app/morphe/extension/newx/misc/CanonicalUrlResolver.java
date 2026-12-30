package app.morphe.extension.newx.misc;

import app.morphe.extension.newx.utils.ToStringParser;

/** Resolves legacy card short URLs through the post's URL entities. */
public final class CanonicalUrlResolver {
    private static final String URL_ENTITY_PREFIX = "UrlEntity(";

    private CanonicalUrlResolver() {
    }

    /** Returns true when a candidate expanded URL is non-null and non-blank. */
    public static boolean isUsableUrl(String url) {
        return url != null && !url.trim().isEmpty();
    }

    public static String resolve(Object post, String cardUrl) {
        if (post == null || cardUrl == null) return cardUrl;

        String postText = post.toString();
        if (postText == null || postText.isEmpty()) return cardUrl;

        String repostedPost = ToStringParser.fieldValue(postText, "rePostedPost");
        if (repostedPost != null) {
            String resolved = resolveFromCanonicalPost(
                    ToStringParser.fieldValue(repostedPost, "canonicalPost"),
                    cardUrl
            );
            if (resolved != null) return resolved;

            String repostedQuoted = ToStringParser.fieldValue(repostedPost, "quotedPost");
            if (repostedQuoted != null) {
                resolved = resolveFromCanonicalPost(
                        ToStringParser.fieldValue(repostedQuoted, "canonicalPost"),
                        cardUrl
                );
                if (resolved != null) return resolved;
            }
        }

        String resolved = resolveFromCanonicalPost(
                ToStringParser.fieldValue(postText, "canonicalPost"),
                cardUrl
        );
        if (resolved != null) return resolved;

        String quotedPost = ToStringParser.fieldValue(postText, "quotedPost");
        if (quotedPost != null) {
            resolved = resolveFromCanonicalPost(
                    ToStringParser.fieldValue(quotedPost, "canonicalPost"),
                    cardUrl
            );
            if (resolved != null) return resolved;
        }
        return cardUrl;
    }

    private static String resolveFromCanonicalPost(String canonicalPost, String cardUrl) {
        if (canonicalPost == null) return null;

        String entityList = ToStringParser.fieldValue(canonicalPost, "entityList");
        if (entityList == null) return null;

        String urls = ToStringParser.fieldValue(entityList, "urls");
        if (urls == null) return null;

        for (int start = urls.indexOf(URL_ENTITY_PREFIX);
             start >= 0;
             start = urls.indexOf(URL_ENTITY_PREFIX, start + URL_ENTITY_PREFIX.length())) {
            String entity = urls.substring(start);
            String shortUrl = ToStringParser.fieldValue(entity, "url");
            if (!cardUrl.equals(shortUrl)) continue;

            String expandedUrl = ToStringParser.fieldValue(entity, "expandedUrl");
            return isUsableUrl(expandedUrl) ? expandedUrl : null;
        }
        return null;
    }
}
