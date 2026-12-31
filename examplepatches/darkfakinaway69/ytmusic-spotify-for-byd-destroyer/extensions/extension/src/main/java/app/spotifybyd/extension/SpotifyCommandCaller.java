package app.spotifybyd.extension;

import app.mapsvoice.extension.assistant.SpotifyAutoplay;
import app.spotifybyd.extension.livecard.SpotifySupport;
import app.spotifybyd.extension.resume.ResumeService;
import app.spotifybyd.extension.widget.MusicWidgets;

/**
 * Spotify's player sends each command (play from search, play, pause, ...) to the session it made for the app that
 * connected, found by that app's package name. The apps our patches let in connect under another name (the BYD
 * Destroyer Assistant as the Google app, a patched Maps as Waze), so their commands must be sent under that name too:
 * otherwise Spotify finds no session for the real name and drops the command without a word.
 * <p>
 * Injection point: Spotify's "package of this controller" (the media3 controller's RemoteUserInfo.getPackageName()
 * call), used for every command. Any other app keeps its own name.
 */
@SuppressWarnings("unused")
public final class SpotifyCommandCaller {
    private SpotifyCommandCaller() {
    }

    /**
     * The same for Spotify's older player session (SpotifyMediaBrowserService, the one apps connecting to its
     * MediaBrowserService use): called with the controller's package name as Android reports it, which no app can fake.
     */
    public static String legacyPackageName(String name) {
        try {
            name = SpotifyAutoplay.commandName(name);
            name = SpotifySupport.commandName(name);
            name = MusicWidgets.commandName(name);
            name = ResumeService.commandName(name);
        } catch (Throwable ignored) {
        }
        return name;
    }

    /** The name Spotify uses for this controller (androidx.media3.session.legacy.MediaSessionManager.RemoteUserInfo). */
    public static String packageName(Object remoteUserInfo) {
        String name;
        int uid;
        try {
            Class<?> type = remoteUserInfo.getClass();
            name = (String) type.getMethod("getPackageName").invoke(remoteUserInfo);
            uid = (Integer) type.getMethod("getUid").invoke(remoteUserInfo);
        } catch (Throwable t) {
            return null;
        }
        try {
            name = SpotifyAutoplay.commandName(name, uid);
            name = SpotifySupport.commandName(name, uid);
            name = MusicWidgets.commandName(name, uid);
            name = ResumeService.commandName(name, uid);
        } catch (Throwable ignored) {
        }
        return name;
    }
}
