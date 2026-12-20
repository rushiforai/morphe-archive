package app.mapsvoice.extension.livecard.nowplaying;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.os.Build;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Which installed apps are YouTube Music or Spotify, under any name, and which copy each card uses (owner, 2026-12-19:
 * found the same way as BYD Destroyer Assistant's Actions.isSpotify, and a choice when several copies are installed).
 * <p>
 * An app counts as one of them when its package is one of the known names, when its name looks like it
 * (com.spotify.*, *.spotify.music; *youtube.music*), or when its player (media browser service) is that app's, whatever
 * the app is called: this catches fully renamed copies.
 */
final class MusicApps {
    static final String BROWSER_SERVICE = "android.media.browse.MediaBrowserService";
    static final String STOCK_YOUTUBE_MUSIC = "com.google.android.apps.youtube.music";
    static final String STOCK_SPOTIFY = "com.spotify.music";
    /** The names the patches give them, as BYD Destroyer Assistant lists them. */
    private static final String[] YOUTUBE_MUSIC_NAMES = {STOCK_YOUTUBE_MUSIC, "app.morphe.android.apps.youtube.music",
            "app.revanced.android.apps.youtube.music"};
    private static final String[] SPOTIFY_NAMES = {STOCK_SPOTIFY, "app.morphe.spotify.music", "com.spotify.music.morphe",
            "com.spotify.musia"};
    /** Their players' classes. */
    private static final String YOUTUBE_MUSIC_PLAYER = "com.google.android.apps.youtube.music.mediabrowser.MusicBrowserService";
    private static final String SPOTIFY_PLAYER = "com.spotify.mediabrowserservice.mediabrowserservice.SpotifyMediaBrowserService";
    /** The preference of a card's chosen copy (its package; none: Automatic). */
    static final String CHOICE_PREFIX = "card_app_";

    /** Packages found to be one of them by their player (the name alone doesn't say). */
    private static final Map<String, String> byPlayer = new ConcurrentHashMap<>();

    private MusicApps() {
    }

    /** One installed copy. */
    static final class Copy {
        final String pkg, label, version;
        final long versionCode;

        Copy(String pkg, String label, String version, long versionCode) {
            this.pkg = pkg;
            this.label = label;
            this.version = version;
            this.versionCode = versionCode;
        }

        /** "Spotify 9.2.14.22". */
        String title() {
            return version == null || version.isEmpty() ? label : label + " " + version;
        }
    }

    /** The app [pkg] is by its name only: YouTube Music, Spotify, or null. */
    static String byName(String pkg) {
        if (pkg == null) return null;
        for (String n : YOUTUBE_MUSIC_NAMES) if (n.equals(pkg)) return NowPlayingSettings.LiveApps.YOUTUBE_MUSIC;
        for (String n : SPOTIFY_NAMES) if (n.equals(pkg)) return NowPlayingSettings.LiveApps.SPOTIFY;
        if (pkg.contains("youtube.music")) return NowPlayingSettings.LiveApps.YOUTUBE_MUSIC;
        if (pkg.startsWith("com.spotify.") || pkg.startsWith("app.morphe.spotify.") || pkg.endsWith(".spotify.music")) return NowPlayingSettings.LiveApps.SPOTIFY;
        return null;
    }

    /** The app a player class is: YouTube Music, Spotify, or null. */
    private static String byPlayer(String serviceClass) {
        if (serviceClass == null) return null;
        if (YOUTUBE_MUSIC_PLAYER.equals(serviceClass)) return NowPlayingSettings.LiveApps.YOUTUBE_MUSIC;
        if (SPOTIFY_PLAYER.equals(serviceClass)) return NowPlayingSettings.LiveApps.SPOTIFY;
        String lower = serviceClass.toLowerCase(java.util.Locale.ROOT);
        if (lower.contains("spotify") && serviceClass.endsWith("MediaBrowserService")) return NowPlayingSettings.LiveApps.SPOTIFY;
        return null;
    }

    /** The app [pkg] is: by its name, else by its player once a search has seen it. */
    static String of(String pkg) {
        String app = byName(pkg);
        return app != null || pkg == null ? app : byPlayer.get(pkg);
    }

    /** Every music app's player Android lists (the manifest's queries let Maps see them). */
    static List<ResolveInfo> players(Context context) {
        try {
            List<ResolveInfo> all = context.getPackageManager().queryIntentServices(new Intent(BROWSER_SERVICE), 0);
            for (ResolveInfo info : all) {
                if (info.serviceInfo == null || byName(info.serviceInfo.packageName) != null) continue;
                String app = byPlayer(info.serviceInfo.name);
                if (app != null) byPlayer.put(info.serviceInfo.packageName, app);
            }
            return all;
        } catch (Throwable t) {
            return Collections.emptyList();
        }
    }

    /** The installed copies of [app] (YouTube Music or Spotify): patched, renamed ones first, newest first; the original last. */
    @SuppressWarnings("deprecation")
    static List<Copy> copies(Context context, List<ResolveInfo> players, String app) {
        List<Copy> found = new ArrayList<>();
        List<String> seen = new ArrayList<>();
        PackageManager pm = context.getPackageManager();
        for (ResolveInfo info : players) {
            if (info.serviceInfo == null) continue;
            String pkg = info.serviceInfo.packageName;
            if (seen.contains(pkg) || !app.equals(of(pkg))) continue;
            seen.add(pkg);
            String label = NowPlayingSettings.LiveApps.label(app), version = null;
            long code = Long.MIN_VALUE;
            try {
                PackageInfo p = pm.getPackageInfo(pkg, 0);
                version = p.versionName;
                code = Build.VERSION.SDK_INT >= 28 ? p.getLongVersionCode() : p.versionCode;
                CharSequence name = p.applicationInfo == null ? null : pm.getApplicationLabel(p.applicationInfo);
                if (name != null && name.length() > 0) label = name.toString();
            } catch (Throwable ignored) {
            }
            found.add(new Copy(pkg, label, version, code));
        }
        Collections.sort(found, (a, b) -> {
            boolean aStock = isStock(a.pkg), bStock = isStock(b.pkg);
            if (aStock != bStock) return aStock ? 1 : -1;
            return Long.compare(b.versionCode, a.versionCode);
        });
        return found;
    }

    static boolean isStock(String pkg) {
        return STOCK_YOUTUBE_MUSIC.equals(pkg) || STOCK_SPOTIFY.equals(pkg);
    }

    /** The copy chosen for [app]'s card, or null for Automatic. */
    static String chosen(SharedPreferences preferences, String app) {
        String pkg = preferences.getString(CHOICE_PREFIX + app, null);
        return pkg == null || pkg.isEmpty() ? null : pkg;
    }

    static void choose(SharedPreferences preferences, String app, String pkg) {
        if (pkg == null) preferences.edit().remove(CHOICE_PREFIX + app).apply();
        else preferences.edit().putString(CHOICE_PREFIX + app, pkg).apply();
    }

    /** The copy [app]'s card uses: the one chosen if it is installed, else the first of [copies] (Automatic). */
    static Copy used(SharedPreferences preferences, String app, List<Copy> copies) {
        String pick = chosen(preferences, app);
        if (pick != null) for (Copy c : copies) if (c.pkg.equals(pick)) return c;
        return copies.isEmpty() ? null : copies.get(0);
    }
}
