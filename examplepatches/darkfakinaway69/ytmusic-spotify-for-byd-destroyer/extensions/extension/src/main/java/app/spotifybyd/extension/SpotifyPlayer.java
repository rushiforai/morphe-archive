package app.spotifybyd.extension;

import android.content.Context;

/** Spotify's own player service (SpotifyMediaBrowserService), whose class has another name in each Spotify version. */
public final class SpotifyPlayer {
    private static final String[] SERVICES = {
            "com.spotify.mediabrowserservice.mediabrowserservice.SpotifyMediaBrowserService",   // 9.2
            "com.spotify.music.libs.mediabrowserservice.SpotifyMediaBrowserService"};           // 8.9

    private SpotifyPlayer() {
    }

    /** The class of Spotify's player service in this app, or null when the app isn't Spotify. */
    public static String service(Context context) {
        for (String name : SERVICES) {
            try {
                Class.forName(name, false, context.getClassLoader());
                return name;
            } catch (ClassNotFoundException | LinkageError notThisOne) {
                // the other version's, or another app
            }
        }
        return null;
    }
}
