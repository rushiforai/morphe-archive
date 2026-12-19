package app.mapsvoice.extension.livecard.nowplaying;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.media.MediaMetadata;
import android.media.browse.MediaBrowser;
import android.media.session.MediaController;
import android.media.session.PlaybackState;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.text.TextUtils;
import android.util.Log;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Maps' side of the "Live card: Now playing": connects to the music apps' players (their MediaBrowserService, like
 * Android Auto does) and keeps their media controllers. With several music apps, the card follows the one playing
 * (the one that started playing last, else the one shown last). Everything runs on the main thread.
 * <p>
 * YouTube Music only accepts apps on its allowlist; "Live card: Now playing support", applied to YouTube Music, adds
 * Maps to it.
 */
final class Player {
    interface Listener {
        /**
         * The song, its state, the session's extras (lyrics from YouTube Music) or the music app followed changed.
         * Each is null when nothing is known.
         */
        void onPlayerChanged(MediaMetadata metadata, PlaybackState state, Bundle extras);
    }

    private static final String BROWSER_SERVICE = "android.media.browse.MediaBrowserService";
    private static final String STOCK_YOUTUBE_MUSIC = "com.google.android.apps.youtube.music";
    private static final String STOCK_SPOTIFY = "com.spotify.music";

    /** Spotify (com.spotify.*: com.spotify.music, or renamed by Package name such as com.spotify.music.morphe). */
    private static boolean isSpotify(String pkg) {
        return pkg.startsWith("com.spotify.");
    }
    /** Wait before connecting again after a refusal or a lost player. */
    private static final long RETRY_MS = 15_000;
    /**
     * An app that refuses (not patched with "Live card: Now playing support") is asked again less and less often:
     * 15 s, 30 s, 1 min, ... up to 10 min. Each try starts the app's player service, so asking every 15 s kept waking
     * an unpatched app all the time. Reinstalling or updating the app (patching it) asks again straight away.
     */
    private static final long REFUSED_MAX_MS = 10 * 60_000;

    /** An app that refused: how many times in a row, when to ask next, and the install it refused from. */
    private static final class Refusal {
        int times;
        long nextAt;
        long installed;
    }

    private final Map<String, Refusal> refusals = new HashMap<>();

    private final Context context;
    private final Handler main = new Handler(Looper.getMainLooper());
    private final List<Listener> listeners = new ArrayList<>();
    /** One connection per music app (by package). */
    private final Map<String, Link> links = new LinkedHashMap<>();
    /** The music app the card follows, or null. */
    private Link active;
    /** The app chosen on the card (a sideways swipe), and when: followed until another app starts playing. */
    private Link chosen;
    private long chosenAt;
    /** The apps with a song, as last told to the card. */
    private List<String> songAppsBefore = new ArrayList<>();
    private boolean wanted;
    private final Runnable retry = this::connect;

    /** A connection to one music app's player. */
    private final class Link {
        final ComponentName service;
        MediaBrowser browser;
        MediaController controller;
        MediaMetadata metadata;
        PlaybackState state;
        Bundle extras;
        /** When it last started playing. */
        long playingSince;

        final MediaController.Callback callback = new MediaController.Callback() {
            @Override
            public void onMetadataChanged(MediaMetadata m) {
                metadata = m;
                changed(Link.this);
            }

            @Override
            public void onPlaybackStateChanged(PlaybackState s) {
                boolean was = isPlaying(state);
                state = s;
                if (!was && isPlaying(s)) playingSince = SystemClock.uptimeMillis();
                changed(Link.this);
            }

            @Override
            public void onExtrasChanged(Bundle e) {
                extras = e;
                changed(Link.this);
            }

            @Override
            public void onSessionDestroyed() {
                Log.i(NowPlaying.TAG, service.getPackageName() + "'s player closed");
                drop(Link.this);
                later();
            }
        };

        Link(ComponentName service) {
            this.service = service;
        }
    }

    Player(Context context) {
        this.context = context.getApplicationContext();
    }

    void addListener(Listener l) {
        if (!listeners.contains(l)) listeners.add(l);
        Link a = active;
        l.onPlayerChanged(a == null ? null : a.metadata, a == null ? null : a.state, a == null ? null : a.extras);
    }

    void removeListener(Listener l) {
        listeners.remove(l);
    }

    /** Maps is on screen: keep the connections. */
    void start() {
        if (wanted) return;
        wanted = true;
        connect();
    }

    /** Maps is in the background: let the music apps go. */
    void stop() {
        wanted = false;
        main.removeCallbacks(retry);
        for (Link link : new ArrayList<>(links.values())) drop(link);
        links.clear();
    }

    /** Connects to every music app found that isn't connected yet. */
    private void connect() {
        main.removeCallbacks(retry);
        if (!wanted) return;
        // No card turned on (and no music apps set in the patch's options): nothing to look for, and no asking again.
        if (!NowPlayingSettings.LiveApps.anyOn(NowPlayingSettings.prefs(context)) && NowPlaying.musicApps().length == 0) {
            Log.i(NowPlaying.TAG, "no Live card turned on: not looking for music apps");
            return;
        }
        List<ComponentName> services = findServices();
        if (services.isEmpty()) {
            String[] apps = NowPlaying.musicApps();
            Log.i(NowPlaying.TAG, "no music app found" + (apps.length == 0 ? "" : " (" + TextUtils.join(", ", apps)
                    + ")"));
            later();
            return;
        }
        boolean missing = false;
        for (ComponentName service : services) {
            Link link = links.get(service.getPackageName());
            if (link != null && link.browser != null) continue;
            if (waitingAfterRefusal(service.getPackageName())) {
                missing = true;
                continue;
            }
            link = new Link(service);
            links.put(service.getPackageName(), link);
            if (!open(link)) missing = true;
        }
        if (missing) later();
    }

    private boolean open(final Link link) {
        final ComponentName service = link.service;
        try {
            final MediaBrowser[] b = new MediaBrowser[1];
            b[0] = new MediaBrowser(context, service, new MediaBrowser.ConnectionCallback() {
                @Override
                public void onConnected() {
                    if (link.browser != b[0]) return;
                    try {
                        link.controller = new MediaController(context, b[0].getSessionToken());
                        link.controller.registerCallback(link.callback, main);
                        link.metadata = link.controller.getMetadata();
                        link.state = link.controller.getPlaybackState();
                        link.extras = link.controller.getExtras();
                        if (isPlaying(link.state)) link.playingSince = SystemClock.uptimeMillis();
                        refusals.remove(service.getPackageName());
                        Log.i(NowPlaying.TAG, "connected to " + service.getPackageName());
                        changed(link);
                    } catch (Throwable t) {
                        Log.w(NowPlaying.TAG, "no media controller", t);
                        drop(link);
                        later();
                    }
                }

                @Override
                public void onConnectionFailed() {
                    if (link.browser != b[0]) return;
                    long wait = refused(service.getPackageName());
                    Log.w(NowPlaying.TAG, service.getPackageName() + " refused the connection (YouTube Music or Spotify: "
                            + "is it patched with \"Live card: Now playing support\"?); asking again in "
                            + (wait / 1000) + " s");
                    link.browser = null;
                    drop(link);
                    later();
                }

                @Override
                public void onConnectionSuspended() {
                    if (link.browser != b[0]) return;
                    link.browser = null;
                    drop(link);
                    later();
                }
            }, null);
            link.browser = b[0];
            link.browser.connect();
            return true;
        } catch (Throwable t) {
            Log.w(NowPlaying.TAG, "could not connect to " + service, t);
            link.browser = null;
            return false;
        }
    }

    /** Notes a refusal by [pkg]; returns how long until it is asked again. */
    private long refused(String pkg) {
        Refusal r = refusals.get(pkg);
        if (r == null) {
            r = new Refusal();
            refusals.put(pkg, r);
        }
        r.installed = installed(pkg);
        r.times++;
        long wait = Math.min(REFUSED_MAX_MS, RETRY_MS << Math.min(r.times - 1, 10));
        r.nextAt = SystemClock.uptimeMillis() + wait;
        return wait;
    }

    /** True while [pkg] refused lately and isn't due to be asked again (unless it was reinstalled or updated). */
    private boolean waitingAfterRefusal(String pkg) {
        Refusal r = refusals.get(pkg);
        if (r == null) return false;
        if (installed(pkg) != r.installed) {   // patched (reinstalled or updated) since: ask now
            refusals.remove(pkg);
            return false;
        }
        return SystemClock.uptimeMillis() < r.nextAt;
    }

    /** When [pkg] was last installed or updated, or 0. */
    private long installed(String pkg) {
        try {
            return context.getPackageManager().getPackageInfo(pkg, 0).lastUpdateTime;
        } catch (Throwable t) {
            return 0;
        }
    }

    private void later() {
        main.removeCallbacks(retry);
        if (wanted) main.postDelayed(retry, RETRY_MS);
    }

    private void drop(Link link) {
        if (link.controller != null) {
            try {
                link.controller.unregisterCallback(link.callback);
            } catch (Throwable ignored) {
            }
            link.controller = null;
        }
        if (link.browser != null) {
            try {
                link.browser.disconnect();
            } catch (Throwable ignored) {
            }
            link.browser = null;
        }
        link.metadata = null;
        link.state = null;
        link.extras = null;
        changed(link);
    }

    /** A music app's song or state changed: the card follows the one playing, and is told if that changed. */
    private void changed(Link link) {
        Link before = active;
        Link best = null;
        for (Link l : links.values()) {
            if (isPlaying(l.state) && l.metadata != null && (best == null || l.playingSince > best.playingSince)) {
                best = l;
            }
        }
        // The app chosen on the card stays, unless another one started playing since.
        if (chosen != null && hasSong(chosen) && links.containsValue(chosen)
                && (best == null || best == chosen || best.playingSince <= chosenAt)) {
            best = chosen;
        } else {
            chosen = null;
        }
        if (best == null && active != null && active.metadata != null) best = active;   // paused: stays
        if (best == null) {
            for (Link l : links.values()) {
                if (l.metadata != null) {
                    best = l;
                    break;
                }
            }
        }
        active = best;
        if (active != before && active != null && before != null) {
            Log.i(NowPlaying.TAG, "following " + active.service.getPackageName());
        }
        List<String> apps = songApps();
        boolean appsChanged = !apps.equals(songAppsBefore);
        songAppsBefore = apps;
        if (link == active || active != before || appsChanged) notifyListeners();
    }

    /** A song is playing or paused in this app (stopped or none: no). */
    private static boolean hasSong(Link l) {
        if (l.metadata == null || l.state == null) return false;
        int st = l.state.getState();
        return st != PlaybackState.STATE_NONE && st != PlaybackState.STATE_STOPPED && st != PlaybackState.STATE_ERROR;
    }

    /** The music apps with a song playing or paused, in a steady order: one card each, swiped sideways. */
    List<String> songApps() {
        List<String> apps = new ArrayList<>();
        for (Link l : links.values()) if (hasSong(l)) apps.add(l.service.getPackageName());
        return apps;
    }

    /** The package of the music app the card follows, or null. */
    String activePackage() {
        return active == null ? null : active.service.getPackageName();
    }

    /**
     * Settings → Live cards → Cards shown changed: lets go of the apps whose card is off, connects to the ones turned
     * on, and the card follows another app if its own went.
     */
    void refreshApps() {
        if (!wanted) return;
        android.content.SharedPreferences prefs = NowPlayingSettings.prefs(context);
        for (Link link : new ArrayList<>(links.values())) {
            if (NowPlayingSettings.LiveApps.shown(prefs, link.service.getPackageName())) continue;
            drop(link);
            links.remove(link.service.getPackageName());
            if (link == active) active = null;
            if (link == chosen) chosen = null;
        }
        connect();
        changed(null);
    }

    /** The card was swiped to the music app [pkg]; false when it is gone. */
    boolean choose(String pkg) {
        Link l = links.get(pkg);
        if (l == null) return false;
        if (l == active) return true;
        chosen = l;
        chosenAt = SystemClock.uptimeMillis();
        Log.i(NowPlaying.TAG, "card swiped to " + l.service.getPackageName());
        changed(l);
        return true;
    }

    private void notifyListeners() {
        Link a = active;
        MediaMetadata m = a == null ? null : a.metadata;
        PlaybackState s = a == null ? null : a.state;
        Bundle e = a == null ? null : a.extras;
        for (Listener l : new ArrayList<>(listeners)) {
            try {
                l.onPlayerChanged(m, s, e);
            } catch (Throwable t) {
                Log.w(NowPlaying.TAG, "card update failed", t);
            }
        }
    }

    /**
     * The music apps' players: the patch option's apps (in its order), else YouTube Music (a renamed, patched one
     * first, else Google's).
     */
    private List<ComponentName> findServices() {
        List<ComponentName> found = new ArrayList<>();
        android.content.SharedPreferences prefs = NowPlayingSettings.prefs(context);
        for (ComponentName c : findAllServices()) {
            if (NowPlayingSettings.LiveApps.shown(prefs, c.getPackageName())) found.add(c);   // Cards shown
        }
        return found;
    }

    /** An app's version code, or Long.MIN_VALUE if unknown. */
    @SuppressWarnings("deprecation")
    private static long versionCode(PackageManager pm, String pkg) {
        try {
            android.content.pm.PackageInfo info = pm.getPackageInfo(pkg, 0);
            return android.os.Build.VERSION.SDK_INT >= 28 ? info.getLongVersionCode() : info.versionCode;
        } catch (Throwable t) {
            return Long.MIN_VALUE;
        }
    }

    private List<ComponentName> findAllServices() {
        List<ComponentName> found = new ArrayList<>();
        try {
            PackageManager pm = context.getPackageManager();
            List<ResolveInfo> all = pm.queryIntentServices(new Intent(BROWSER_SERVICE), 0);
            String[] apps = NowPlaying.musicApps();
            if (apps.length > 0) {
                for (String app : apps) {
                    ComponentName c = service(all, app);
                    if (c != null) found.add(c);
                }
                return found;
            }
            // No "Music apps" option: YouTube Music and Spotify, a patched, renamed one before the original. Of
            // several renamed Spotifys (an older patched one left on the head unit), the newest version.
            String youTubeMusic = null, spotify = null;
            long spotifyVersion = Long.MIN_VALUE;
            for (ResolveInfo info : all) {
                if (info.serviceInfo == null) continue;
                String pkg = info.serviceInfo.packageName;
                if (pkg.contains("youtube.music")) {
                    if (youTubeMusic == null || STOCK_YOUTUBE_MUSIC.equals(youTubeMusic)) youTubeMusic = pkg;
                } else if (isSpotify(pkg)) {
                    long version = STOCK_SPOTIFY.equals(pkg) ? Long.MIN_VALUE + 1 : versionCode(pm, pkg);
                    if (spotify == null || version > spotifyVersion) {
                        spotify = pkg;
                        spotifyVersion = version;
                    }
                }
            }
            for (String pkg : new String[]{youTubeMusic, spotify}) {
                ComponentName c = pkg == null ? null : service(all, pkg);
                if (c != null) found.add(c);
            }
        } catch (Throwable t) {
            Log.w(NowPlaying.TAG, "could not look for the music apps", t);
        }
        return found;
    }

    /**
     * The player service of [pkg]. An app can have two (Spotify: its media browser service and a newer media library
     * service); the media browser service is the one "Live card: Now playing support" opens to Maps.
     */
    private static ComponentName service(List<ResolveInfo> all, String pkg) {
        ComponentName first = null;
        for (ResolveInfo info : all) {
            if (info.serviceInfo == null || !pkg.equals(info.serviceInfo.packageName)) continue;
            ComponentName c = new ComponentName(pkg, info.serviceInfo.name);
            if (info.serviceInfo.name.endsWith("MediaBrowserService")) return c;
            if (first == null) first = c;
        }
        return first;
    }

    /** The music app the card follows (for its icon), or null. */
    String connectedPackage() {
        Link a = active;
        return a == null ? null : a.service.getPackageName();
    }

    private MediaController controller() {
        Link a = active;
        return a == null ? null : a.controller;
    }

    // Controls.

    void playPause() {
        MediaController c = controller();
        if (c == null) return;
        if (isPlaying(active.state)) c.getTransportControls().pause();
        else c.getTransportControls().play();
    }

    void previous() {
        MediaController c = controller();
        if (c != null) c.getTransportControls().skipToPrevious();
    }

    void next() {
        MediaController c = controller();
        if (c != null) c.getTransportControls().skipToNext();
    }

    /** One of the music app's own actions (like, shuffle, repeat: its PlaybackState custom actions, or compat's). */
    void sendCustomAction(String action, Bundle args) {
        MediaController c = controller();
        if (c == null || action == null) return;
        try {
            c.getTransportControls().sendCustomAction(action, args);
        } catch (Throwable t) {
            Log.w(NowPlaying.TAG, "could not send " + action, t);
        }
    }

    /** Rates the song (a thumb up or not), for apps that take ratings instead of a like action. */
    void rate(android.media.Rating rating) {
        MediaController c = controller();
        if (c == null || rating == null) return;
        try {
            c.getTransportControls().setRating(rating);
        } catch (Throwable t) {
            Log.w(NowPlaying.TAG, "could not rate the song", t);
        }
    }

    void seekTo(long ms) {
        MediaController c = controller();
        if (c != null) c.getTransportControls().seekTo(Math.max(0, ms));
    }

    static boolean isPlaying(PlaybackState s) {
        return s != null && (s.getState() == PlaybackState.STATE_PLAYING
                || s.getState() == PlaybackState.STATE_BUFFERING
                || s.getState() == PlaybackState.STATE_CONNECTING);
    }

    /** Where the song is now, from the last reported position and the time since. */
    static long position(PlaybackState s) {
        if (s == null) return 0;
        long pos = s.getPosition();
        if (s.getState() == PlaybackState.STATE_PLAYING && s.getLastPositionUpdateTime() > 0) {
            long since = SystemClock.elapsedRealtime() - s.getLastPositionUpdateTime();
            pos += (long) (since * s.getPlaybackSpeed());
        }
        return Math.max(0, pos);
    }

    /** Whether the player takes this action (players that report none take them all). */
    static boolean can(PlaybackState s, long action) {
        return s == null || s.getActions() == 0 || (s.getActions() & action) != 0;
    }
}
