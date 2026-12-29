package app.voidhack.extension.applemusic.playlist;

import java.util.List;

public final class ClassicPlaylistArtwork {
    public static final String DEFERRED_RECIPE_VERSION = "0.1";

    private ClassicPlaylistArtwork() {
    }

    /**
     * Returns true for Apple Music's deferred auto-generation cover recipe ("0.1"),
     * which causes the client to generate and upload an Expression 9 title-gradient cover
     * once tracks exist in the playlist.
     */
    public static boolean isDeferredRecipeVersion(String version) {
        return DEFERRED_RECIPE_VERSION.equals(version);
    }

    /**
     * Strips the deferred auto-generation marker ("0.1") when resolving playlist header
     * artwork so Apple Music loads the classic 4-up track collage immediately.
     */
    public static String sanitizeRecipeVersion(String version) {
        return isDeferredRecipeVersion(version) ? null : version;
    }

    /**
     * Returns the artwork URL list only when it contains at least one non-blank URL.
     * Native playlist sessions return "" for an unset PLAYLIST_ARTWORK_URL, which would
     * otherwise be misclassified as a custom photo ("0.0") and suppress 4-up fallback.
     */
    public static List<?> normalizeCustomArtworkUrls(List<?> urls) {
        if (urls == null || urls.isEmpty()) {
            return null;
        }
        for (int i = 0; i < urls.size(); i++) {
            Object entry = urls.get(i);
            if (entry instanceof CharSequence && !entry.toString().trim().isEmpty()) {
                return urls;
            }
        }
        return null;
    }
}
