package app.czyeru.extension.tiktok.favorites;

import app.czyeru.extension.tiktok.settings.Settings;

/** Turns on the search TikTok already has on the Favorites video tab. */
@SuppressWarnings("unused")
public final class FavoritesSearch {
    private FavoritesSearch() {
    }

    public static boolean forceOn() {
        return Settings.FAVORITES_SEARCH.get();
    }
}
