package app.mapsvoice.extension.livecard.nowplaying;

import android.content.ComponentName;
import android.content.Context;
import android.content.pm.ResolveInfo;
import android.media.MediaMetadata;
import android.media.browse.MediaBrowser;
import android.media.session.MediaController;
import android.media.session.MediaSessionManager;
import android.media.session.PlaybackState;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.util.Log;
import android.view.KeyEvent;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Maps' side of the "Live card: Now playing": the media controllers of the music apps. With several, the card follows the
 * one playing (the one that started playing last, else the one shown last). Everything runs on the main thread.
 * <p>
 * Two ways to an app's player (owner, 2026-12-30):
 * <ul>
 * <li>with notification access ({@link MusicAccess}): Android tells which players there are, of any app, patched or not;</li>
 * <li>YouTube Music and Spotify are also asked to let Maps connect to their player service, like Android Auto. Only a copy
 * patched with "Live card: Now playing support" does. It then also sends lyrics (the only way to Spotify's), and
 * works without notification access.</li>
 * </ul>
 */
final class Player {
    interface Listener {
        /**
         * The song, its state, the session's extras (lyrics from YouTube Music) or the music app followed changed.
         * Each is null when nothing is known.
         */
        void onPlayerChanged(MediaMetadata metadata, PlaybackState state, Bundle extras);
    }

    /** Wait before connecting again after a refusal or a lost player. */
    private static final long RETRY_MS = 15_000;
    /**
     * An app that refuses (not patched with "Live card: Now playing support") is asked again less and less often:
     * 15 s, 30 s, 1 min, ... up to 10 min. Each try starts the app's player service, so asking every 15 s kept waking
     * an unpatched app all the time. With notification access it is asked only once: the card doesn't need it.
     * Reinstalling or updating the app (patching it) asks again straight away.
     */
    private static final long REFUSED_MAX_MS = 10 * 60_000;
    /** An app that refused starts playing: asked again after this. */
    private static final long AWAKE_MS = 1_000;
    /** An app that doesn't answer a button within this doesn't listen to Maps: it gets a media key instead. */
    private static final long ANSWER_MS = 1_500;

    /** An app that refused: how many times in a row, when to ask next, and the install it refused from. */
    private static final class Refusal {
        int times;
        long nextAt;
        long installed;
    }

    private final Map<String, Refusal> refusals = new HashMap<>();

    /**
     * The apps that played since Maps started. Only they get a card, also while paused (owner, 2027-01-01: a player that was only
     * left paused, like the radio after a drive, opened the card whenever Maps started).
     */
    private final Set<String> heard = new HashSet<>();
    /**
     * The car's radio has a card only while it plays: the card isn't there to start the radio (owner, 2027-01-01). It stays this
     * long after the last sound, because Media Center also stops for a moment while it changes the station.
     */
    private static final long RADIO_MS = 4_000;
    private final Runnable radioOver = () -> changed(null);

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
    /** Android's list of players, while Maps may see it; null: it may not (or not asked yet). */
    private MediaSessionManager sessions;
    /** Maps has notification access, and Android refuses the list all the same. */
    private boolean blocked;
    private final MediaSessionManager.OnActiveSessionsChangedListener sessionsChanged = this::follow;

    /** One music app's player. */
    private final class Link {
        final String pkg;
        /** Its player service, asked to let Maps connect (YouTube Music and Spotify only), or null. */
        ComponentName service;
        MediaBrowser browser;
        /** The service let Maps in: the app is patched. */
        boolean connected;
        MediaController controller;
        /** Its song and state changes so far: whether it answers Maps' buttons. */
        int changes;
        /** It doesn't: it gets media keys. */
        boolean keys;
        MediaMetadata metadata;
        PlaybackState state;
        Bundle extras;
        /** When it last started playing. */
        long playingSince;
        /** It is the car's radio, and when it was last heard playing. */
        boolean radio;
        long radioAt;

        final MediaController.Callback callback = new MediaController.Callback() {
            @Override
            public void onMetadataChanged(MediaMetadata m) {
                song(Link.this, m);
                changes++;
                changed(Link.this);
            }

            @Override
            public void onPlaybackStateChanged(PlaybackState s) {
                boolean was = isPlaying(state);
                state(Link.this, s);
                changes++;
                if (!was && isPlaying(s)) {
                    playingSince = SystemClock.uptimeMillis();
                    Refusal no = refusals.get(pkg);
                    if (!connected && no != null && wanted) {   // ready by now: may let Maps in after all
                        no.nextAt = 0;
                        main.removeCallbacks(retry);
                        main.postDelayed(retry, AWAKE_MS);
                    }
                }
                changed(Link.this);
            }

            @Override
            public void onExtrasChanged(Bundle e) {
                extras = e;
                changed(Link.this);
            }

            @Override
            public void onSessionDestroyed() {
                Log.i(NowPlaying.TAG, pkg + "'s player closed");
                drop(Link.this);
                if (sessions != null) follow(activeSessions());   // it may have another one
                later();
            }
        };

        Link(String pkg) {
            this.pkg = pkg;
        }
    }

    Player(Context context) {
        this.context = context.getApplicationContext();
    }

    void addListener(Listener l) {
        if (!listeners.contains(l)) listeners.add(l);
        Link a = active;
        l.onPlayerChanged(a == null ? null : a.metadata, a == null ? null : shownState(a), a == null ? null : a.extras);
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
        letGo();
    }

    private void letGo() {
        main.removeCallbacks(retry);
        unwatch();
        for (Link link : new ArrayList<>(links.values())) drop(link);
        links.clear();
    }

    /** Notification access may have been given, or taken away: looks again. */
    void accessChanged() {
        if (!wanted || MusicAccess.given(context) == (sessions != null || blocked)) return;
        refreshApps();
    }

    /** Notification access was given, but Android refuses the list of players. */
    boolean isBlocked() {
        return blocked;
    }

    /** Follows the players Android tells of, and connects to the apps that let Maps in and aren't connected yet. */
    private void connect() {
        main.removeCallbacks(retry);
        if (!wanted) return;
        if (!NowPlayingSettings.LiveApps.musicOn(NowPlayingSettings.prefs(context))) {
            Log.i(NowPlaying.TAG, "the music card is off: not looking for music apps");
            return;
        }
        boolean sees = watch();
        List<ComponentName> services = findServices();
        if (services.isEmpty() && !sees) {
            Log.i(NowPlaying.TAG, "no notification access, and no music app found");
            later();
            return;
        }
        boolean missing = false;
        for (ComponentName service : services) {
            Link link = link(service.getPackageName());
            link.service = service;
            if (link.browser != null) continue;
            boolean once = sees && !isPlaying(link.state);
            if (waitingAfterRefusal(link.pkg, once)) {
                missing |= !once;
                continue;
            }
            if (!open(link)) missing = true;
        }
        if (missing) later();
    }

    private Link link(String pkg) {
        Link link = links.get(pkg);
        if (link == null) {
            link = new Link(pkg);
            links.put(pkg, link);
        }
        return link;
    }

    // Android's list of players (notification access).

    /** Starts listening to the list, and follows what is in it now. False: Maps may not see it. */
    private boolean watch() {
        blocked = false;
        if (!MusicAccess.given(context)) {
            unwatch();
            return false;
        }
        if (sessions == null) {
            try {
                MediaSessionManager manager = context.getSystemService(MediaSessionManager.class);
                manager.addOnActiveSessionsChangedListener(sessionsChanged, MusicAccess.component(context), main);
                sessions = manager;
                Log.i(NowPlaying.TAG, "notification access: following every player");
            } catch (Throwable t) {   // on the list, but refused all the same
                Log.w(NowPlaying.TAG, "notification access doesn't show the players", t);
                blocked = true;
                return false;
            }
        }
        follow(activeSessions());
        return true;
    }

    private void unwatch() {
        if (sessions == null) return;
        try {
            sessions.removeOnActiveSessionsChangedListener(sessionsChanged);
        } catch (Throwable ignored) {
        }
        sessions = null;
    }

    private List<MediaController> activeSessions() {
        try {
            return sessions.getActiveSessions(MusicAccess.component(context));
        } catch (Throwable t) {
            Log.w(NowPlaying.TAG, "could not read the players", t);
            return null;
        }
    }

    /**
     * The players there are now, the most important first. An app Maps is connected to keeps that player. An app no longer
     * in the list keeps its card until its player closes: some leave the list while paused.
     */
    private void follow(List<MediaController> players) {
        if (!wanted || players == null) return;
        Map<String, MediaController> best = new LinkedHashMap<>();
        for (MediaController c : players) {
            String pkg = c.getPackageName();
            if (pkg == null || pkg.equals(context.getPackageName()) || !mayShow(pkg)) continue;
            Link now = links.get(pkg);
            // The player followed already stays, unless another one of the app has more to show.
            boolean followed = now != null && now.controller != null && now.controller.getSessionToken().equals(c.getSessionToken());
            MediaController other = best.get(pkg);
            if (followed && other != null && rank(c) == rank(other)) other = null;
            if (other == null || rank(c) > rank(other)) best.put(pkg, c);
        }
        for (Map.Entry<String, MediaController> e : best.entrySet()) {
            Link link = link(e.getKey());
            if (!link.connected) use(link, e.getValue());
        }
    }

    /** Of an app's several players: the one playing a song, else one with a song. */
    private static int rank(MediaController c) {
        if (title(c.getMetadata()) == null) return 0;
        return isPlaying(c.getPlaybackState()) ? 2 : 1;
    }

    /** The "Music apps" patch option limits the card to its apps. */
    private static boolean mayShow(String pkg) {
        String[] only = NowPlaying.musicApps();
        if (only.length == 0) return true;
        for (String app : only) if (app.equals(pkg)) return true;
        return false;
    }

    /** From now on the link follows this player. */
    private void use(Link link, MediaController controller) {
        if (link.controller != null) {
            if (link.controller.getSessionToken().equals(controller.getSessionToken())) return;
            release(link);
        }
        link.controller = controller;
        controller.registerCallback(link.callback, main);
        song(link, controller.getMetadata());
        state(link, controller.getPlaybackState());
        link.extras = controller.getExtras();
        if (isPlaying(link.state)) link.playingSince = SystemClock.uptimeMillis();
        changed(link);
    }

    // The player services of patched apps.

    private boolean open(final Link link) {
        final ComponentName service = link.service;
        try {
            final MediaBrowser[] b = new MediaBrowser[1];
            b[0] = new MediaBrowser(context, service, new MediaBrowser.ConnectionCallback() {
                @Override
                public void onConnected() {
                    if (link.browser != b[0]) return;
                    try {
                        MediaController controller = new MediaController(context, b[0].getSessionToken());
                        link.connected = true;
                        link.keys = false;
                        refusals.remove(link.pkg);
                        Log.i(NowPlaying.TAG, "connected to " + link.pkg);
                        use(link, controller);
                    } catch (Throwable t) {
                        Log.w(NowPlaying.TAG, "no media controller", t);
                        lost(link);
                    }
                }

                @Override
                public void onConnectionFailed() {
                    if (link.browser != b[0]) return;
                    link.browser = null;
                    long wait = refused(link.pkg);
                    boolean sees = sessions != null;
                    boolean again = !sees || isPlaying(link.state);
                    Log.i(NowPlaying.TAG, link.pkg + " doesn't let Maps in (not patched with \"Live card: Now playing support\", "
                            + "or not ready yet)" + (again ? "; asking again in " + (wait / 1000) + " s" : ""));
                    if (again) later();
                }

                @Override
                public void onConnectionSuspended() {
                    if (link.browser != b[0]) return;
                    link.browser = null;
                    lost(link);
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

    /** The app's player service went away: its player may still be in Android's list. */
    private void lost(Link link) {
        drop(link);
        if (sessions != null) follow(activeSessions());
        later();
    }

    /**
     * Whether the installed [app] (YouTube Music or Spotify) is patched for the card: true or false once it answered, null
     * before (or not installed).
     */
    Boolean patched(String app) {
        Boolean answer = null;
        for (Link l : links.values()) {
            if (!app.equals(MusicApps.of(l.pkg))) continue;
            if (l.connected) return true;
            if (refusals.containsKey(l.pkg)) answer = false;
        }
        return answer;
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

    /**
     * True while [pkg] refused lately and isn't due to be asked again (unless it was reinstalled or updated). With
     * notification access an app that isn't playing isn't asked again ([once]): that would wake it. One that plays is: a patched
     * Spotify also refuses while it is still starting, and was then left without lyrics until Maps started again.
     */
    private boolean waitingAfterRefusal(String pkg, boolean once) {
        Refusal r = refusals.get(pkg);
        if (r == null) return false;
        if (installed(pkg) != r.installed) {   // patched (reinstalled or updated) since: ask now
            refusals.remove(pkg);
            return false;
        }
        return once || SystemClock.uptimeMillis() < r.nextAt;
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
        release(link);
        if (link.browser != null) {
            try {
                link.browser.disconnect();
            } catch (Throwable ignored) {
            }
            link.browser = null;
        }
        link.connected = false;
        link.metadata = null;
        link.state = null;
        link.extras = null;
        link.radio = false;
        link.radioAt = 0;
        changed(link);
    }

    private static void release(Link link) {
        if (link.controller == null) return;
        try {
            link.controller.unregisterCallback(link.callback);
        } catch (Throwable ignored) {
        }
        link.controller = null;
    }

    /** The link's song is now [m]. The radio empties its station's name at times, also while it plays: the last one stays. */
    private static void song(Link link, MediaMetadata m) {
        if (title(m) == null && link.radio && !RadioStation.isMusic(m)) return;
        link.metadata = m;
        link.radio = RadioStation.of(link.pkg, title(m), m) != null;
        if (link.radio && isPlaying(link.state)) link.radioAt = SystemClock.uptimeMillis();
    }

    private void state(Link link, PlaybackState s) {
        if (link.radio && (isPlaying(link.state) || isPlaying(s))) link.radioAt = SystemClock.uptimeMillis();
        link.state = s;
        if (isPlaying(s)) heard.add(link.pkg);
    }

    /** It may have the card: it has a song, and plays or played since Maps started ({@link #heard}); the radio: {@link #RADIO_MS}. */
    private boolean shows(Link l) {
        if (title(l.metadata) == null) return false;
        if (isPlaying(l.state)) return true;
        return l.radio ? radioLeft(l) > 0 : heard.contains(l.pkg);
    }

    /** How long the radio, silent now, keeps its card. */
    private static long radioLeft(Link l) {
        return l.radioAt == 0 ? 0 : l.radioAt + RADIO_MS - SystemClock.uptimeMillis();
    }

    /** A music app's song or state changed: the card follows the one playing, and is told if that changed. */
    private void changed(Link link) {
        Link before = active;
        Link best = null;
        for (Link l : links.values()) {
            if (isPlaying(l.state) && shows(l) && (best == null || l.playingSince > best.playingSince)) {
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
        if (best == null && active != null && shows(active)) best = active;   // paused: stays
        if (best == null) {
            for (Link l : links.values()) {
                if (shows(l)) {
                    best = l;
                    break;
                }
            }
        }
        active = best;
        main.removeCallbacks(radioOver);
        for (Link l : links.values()) {
            if (l.radio && !isPlaying(l.state) && radioLeft(l) > 0) main.postDelayed(radioOver, radioLeft(l) + 20);
        }
        if (active != before && active != null && before != null) {
            Log.i(NowPlaying.TAG, "following " + active.pkg);
        }
        List<String> apps = songApps();
        boolean appsChanged = !apps.equals(songAppsBefore);
        songAppsBefore = apps;
        if (link == active || active != before || appsChanged) notifyListeners();
    }

    /** A song is playing or paused in this app (stopped or none: no). */
    private boolean hasSong(Link l) {
        if (!shows(l) || l.state == null) return false;
        if (l.radio) return true;
        int st = l.state.getState();
        return st != PlaybackState.STATE_NONE && st != PlaybackState.STATE_STOPPED && st != PlaybackState.STATE_ERROR;
    }

    /** The music apps with a song playing or paused, in a steady order: one card each, swiped sideways. */
    List<String> songApps() {
        List<String> apps = new ArrayList<>();
        for (Link l : links.values()) if (hasSong(l)) apps.add(l.pkg);
        return apps;
    }

    /** The package of the music app the card follows, or null. */
    String activePackage() {
        return active == null ? null : active.pkg;
    }

    /** Settings → Live cards changed, or what Maps may see: starts again with what is on now. */
    void refreshApps() {
        if (!wanted) return;
        letGo();
        active = null;
        chosen = null;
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
        Log.i(NowPlaying.TAG, "card swiped to " + l.pkg);
        changed(l);
        return true;
    }

    /** The radio between two stations is paused, whatever it says: the card stays as it is. */
    private static PlaybackState shownState(Link l) {
        if (!l.radio || isPlaying(l.state)) return l.state;
        PlaybackState.Builder b = l.state == null ? new PlaybackState.Builder() : new PlaybackState.Builder(l.state);
        return b.setState(PlaybackState.STATE_PAUSED, 0, 0f).build();
    }

    private void notifyListeners() {
        Link a = active;
        MediaMetadata m = a == null ? null : a.metadata;
        PlaybackState s = a == null ? null : shownState(a);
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
     * The player services that may let Maps in: of YouTube Music and Spotify, of each the copy playing now, else a patched,
     * renamed one before the original, the newest of several ({@link MusicApps}). With the "Music apps" option: its apps.
     */
    private List<ComponentName> findServices() {
        List<ComponentName> found = new ArrayList<>();
        try {
            List<ResolveInfo> all = MusicApps.players(context);
            for (String pkg : NowPlaying.musicApps()) {
                ComponentName c = service(all, pkg);
                if (c != null) found.add(c);
            }
            if (NowPlaying.musicApps().length > 0) return found;
            for (String app : MusicApps.ALL) {
                String pkg = null;
                for (Link l : links.values()) {
                    if (l.controller != null && app.equals(MusicApps.of(l.pkg))) {
                        if (pkg == null || isPlaying(l.state)) pkg = l.pkg;
                        if (isPlaying(l.state)) break;
                    }
                }
                if (pkg == null) {
                    List<MusicApps.Copy> copies = MusicApps.copies(context, all, app);
                    if (!copies.isEmpty()) pkg = copies.get(0).pkg;
                }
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
        return a == null ? null : a.pkg;
    }

    /** The app the card follows is patched: it sends lyrics itself. */
    boolean activePatched() {
        return active != null && active.connected;
    }

    private MediaController controller() {
        Link a = active;
        return a == null ? null : a.controller;
    }

    // Controls.

    private interface Press {
        void on(MediaController.TransportControls controls);
    }

    /**
     * Sends a button to the player. An app that isn't patched may drop buttons of apps it doesn't know, without a word
     * (Spotify looks the sender up): when nothing at all happens, it gets the media key instead, now and from then on.
     */
    private void press(int key, Press press) {
        final Link link = active;
        final MediaController c = controller();
        if (c == null) return;
        if (link.keys) {
            pressKey(c, key);
            return;
        }
        final int before = link.changes;
        press.on(c.getTransportControls());
        if (link.connected) return;
        main.postDelayed(() -> {
            if (link.controller != c || link.connected || link.changes != before) return;
            Log.i(NowPlaying.TAG, link.pkg + " didn't answer the button: media keys from now on");
            link.keys = true;
            pressKey(c, key);
        }, ANSWER_MS);
    }

    private static void pressKey(MediaController c, int key) {
        try {
            c.dispatchMediaButtonEvent(new KeyEvent(KeyEvent.ACTION_DOWN, key));
            c.dispatchMediaButtonEvent(new KeyEvent(KeyEvent.ACTION_UP, key));
        } catch (Throwable t) {
            Log.w(NowPlaying.TAG, "could not press a media key", t);
        }
    }

    void playPause() {
        if (active == null) return;
        if (isPlaying(active.state)) press(KeyEvent.KEYCODE_MEDIA_PAUSE, MediaController.TransportControls::pause);
        else press(KeyEvent.KEYCODE_MEDIA_PLAY, MediaController.TransportControls::play);
    }

    void previous() {
        press(KeyEvent.KEYCODE_MEDIA_PREVIOUS, MediaController.TransportControls::skipToPrevious);
    }

    void next() {
        press(KeyEvent.KEYCODE_MEDIA_NEXT, MediaController.TransportControls::skipToNext);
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

    /** The song's title, or null (some players name none, or only a blank). */
    static String title(MediaMetadata m) {
        if (m == null) return null;
        for (String key : new String[]{MediaMetadata.METADATA_KEY_TITLE, MediaMetadata.METADATA_KEY_DISPLAY_TITLE}) {
            String title = m.getString(key);
            if (title != null && !title.trim().isEmpty()) return title;
        }
        return null;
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
