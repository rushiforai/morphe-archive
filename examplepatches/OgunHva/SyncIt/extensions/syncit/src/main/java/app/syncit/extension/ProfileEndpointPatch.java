package app.syncit.extension;

/**
 * Rewrites the deprecated `/u/` profile path to `/user/` when a Reddit request is built.
 *
 * <p>The rewrite happens at the one request constructor every OAuth request goes through, so it
 * does not touch the endpoint strings another patch may still be looking for.
 *
 * @noinspection unused
 */
public final class ProfileEndpointPatch {
    private ProfileEndpointPatch() {}

    /**
     * @param url The request URL, or null.
     * @return The same URL with a `/u/` first path segment changed to `/user/`.
     */
    public static String fix(String url) {
        if (url == null) {
            return null;
        }

        int scheme = url.indexOf("://");
        int path = url.indexOf('/', scheme < 0 ? 0 : scheme + 3);
        if (path < 0 || !url.startsWith("/u/", path)) {
            return url;
        }

        return url.substring(0, path) + "/user/" + url.substring(path + 3);
    }
}
