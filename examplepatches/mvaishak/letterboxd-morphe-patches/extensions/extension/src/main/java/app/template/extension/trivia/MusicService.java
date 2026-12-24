package app.template.extension.trivia;

import android.net.Uri;

enum MusicService {
    YOUTUBE("youtube", "YouTube", "https://www.youtube.com/results?search_query="),
    YOUTUBE_MUSIC("youtube_music", "YouTube Music", "https://music.youtube.com/search?q="),
    SPOTIFY("spotify", "Spotify", "https://open.spotify.com/search/"),
    APPLE_MUSIC("apple_music", "Apple Music", "https://music.apple.com/search?term=");

    final String key;
    final String label;
    private final String searchBase;

    MusicService(String key, String label, String searchBase) {
        this.key = key;
        this.label = label;
        this.searchBase = searchBase;
    }

    static MusicService fromKey(String key) {
        for (MusicService service : values()) {
            if (service.key.equals(key)) return service;
        }
        return YOUTUBE;
    }

    String searchUrl(String song, String credits) {
        String query = song;
        for (String credit : credits.split("\\n")) {
            if (credit.regionMatches(true, 0, "Performed by ", 0, "Performed by ".length())) {
                query += " " + credit.substring("Performed by ".length()).trim();
                break;
            }
        }
        return searchBase + Uri.encode(query);
    }
}
