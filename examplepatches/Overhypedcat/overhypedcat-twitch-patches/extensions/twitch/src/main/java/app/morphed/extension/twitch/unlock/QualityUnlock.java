package app.morphed.extension.twitch.unlock;

import android.content.Context;
import android.content.SharedPreferences;

import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.ReentrantLock;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import app.morphed.extension.twitch.App;
import app.morphed.extension.twitch.Included;
import app.morphed.extension.twitch.Messages;
import app.morphed.extension.twitch.hls.UrlKey;
import app.morphed.extension.twitch.hls.MediaPlaylist;
import app.morphed.extension.twitch.net.Web;
import app.morphed.extension.twitch.patches.DebugLog;
import app.morphed.extension.twitch.patches.StreamAdsPatch;
import app.morphed.extension.twitch.patches.PlayerRefresher;
import app.morphed.extension.twitch.patches.Watching;
import app.morphed.extension.twitch.settings.PatchSettings;
import app.morphed.extension.twitch.vpn.VpnTunnel;
import app.morphed.extension.twitch.vpn.WgConfig;

/**
 * The quality unlock, the way Mor Assistant does it: Twitch offers Enhanced Broadcasting's higher qualities (1440p) only to
 * logged-in viewers in some countries who can play HEVC. When a stream starts, its playlist is also asked for
 * through the user's WireGuard VPN; when that one offers more, the player gets it, and that stream's video then
 * comes through the same tunnel. Nothing else in the app goes through it.
 * <p>
 * Each stream is decided on its first playlist request: when nothing is locked, later requests for it (the ad
 * blocker's reloads, the mini player, picture in picture) go straight on for a while ({@link UnlockMemo}: five minutes,
 * one after a failure), then it's asked again; an unlocked stream keeps getting its playlist through the VPN, a
 * player reload too. A server that didn't answer is left alone for a while, so streams don't each wait for
 * it. An idle tunnel is closed.
 */
public final class QualityUnlock {
    static final int TUNNEL_TIMEOUT_MS = 5_000;
    static final int WAIT_MS = 8_000; // the longest a stream's start waits for the unlock, everything included
    /** The longest a stream that plays on is decided for (before it's loaded again): nobody waits on it. */
    static final int AHEAD_WAIT_MS = 15_000;
    /** A playlist decided ahead is given to the load that follows it this long after. */
    static final long AHEAD_KEPT_MS = 30_000;
    static final long FAILED_SERVERS_REST_MS = 3 * 60_000; // no server answered: streams start direct this long
    static final long IDLE_CLOSE_MS = 5 * 60_000; // a tunnel nothing went through this long is closed
    private static final Pattern CHANNEL = Pattern.compile("/api/v2/channel/hls/([^/.?]+)\\.m3u8|/api/channel/hls/([^/.?]+)\\.m3u8");

    static final String ADD_SERVER = "Add a VPN server in Settings, Patch settings";

    /** Starved reports this soon after a move are left out: the move's own gap isn't the next server's doing. */
    static final long MOVE_SETTLE_MS = 30_000;
    /** The playlist had nothing new this long past its step in the waiting's window: the streamer's side stalled. */
    static final long SOURCE_STALL_MS = 2_000;
    /** The longest a move to another server may take, every server tried included. */
    static final int MOVE_WAIT_MS = 20_000;
    /** A tunnel left behind is closed this late: the requests on their way through it finish first. */
    static final long LEFT_TUNNEL_KEPT_MS = 20_000;
    static final String TOO_SLOW = "The VPN was too slow for the stream on every server, it plays Twitch's own"
            + " qualities. The unlock tries again in ";
    static final String TO_OWN = "reopen it to play Twitch's own qualities";

    private static final SlowServers SLOW = new SlowServers();
    private static final SourceStall SOURCE = new SourceStall();
    private static volatile long movedAt = Long.MIN_VALUE / 2;
    /** What the stream through the tunnel was unlocked with (a server moved to must offer it too). */
    private static volatile List<String> unlockedExtra = Collections.emptyList();

    /** What the unlock did for the stream being watched, for the player's Options. */
    public static final class Status {
        public final String text; // null: nothing to say (off, or on and waiting for a stream)
        public final boolean problem;

        Status(String text, boolean problem) {
            this.text = text;
            this.problem = problem;
        }
    }

    /** The status while no stream was decided yet: the one thing missing, or nothing. */
    static Status idle() {
        boolean none = servers().names().isEmpty();
        return new Status(none ? ADD_SERVER : null, none);
    }

    public interface StatusListener {
        void changed(Status status);
    }

    /** Each stream's decision: through the VPN, or direct for a while. */
    private static final UnlockMemo DECIDED = new UnlockMemo();
    /**
     * The unlocked stream's addresses: its playlists (kept for the whole stream: they're named once, by its master
     * playlist) and its video pieces (new ones every few seconds, so forgotten in batches).
     */
    private static final Set<String> TUNNEL_PLAYLISTS = Collections.newSetFromMap(new ConcurrentHashMap<>());
    private static final Set<String> TUNNEL_PIECES = Collections.newSetFromMap(new ConcurrentHashMap<>());
    private static final CopyOnWriteArrayList<StatusListener> LISTENERS = new CopyOnWriteArrayList<>();
    private static final UnlockFetcher FETCHER = new UnlockFetcher();
    private static final Object TUNNEL_LOCK = new Object(); // only swaps the reference: no I/O under it
    private static final ReentrantLock MASTER_LOCK = new ReentrantLock(); // one stream decided at a time
    /** A stream's start waits for another stream's decision at most so long that this much is left for its own. */
    static final int OWN_DECISION_MS = 3_000;
    static final String BUSY = "The unlock was still deciding another stream, this one is asked for next";

    /** A decision ahead made void (switched off, or its tunnel dropped, meanwhile): asked again if still on. */
    static final class Voided extends java.io.IOException {
        Voided() {
            super("the VPN server changed while the stream was asked for");
        }
    }
    /** Counts up when the switch goes off or the tunnel is dropped: a decision ahead made across it is void. */
    private static volatile int generation;
    private static final ScheduledExecutorService BACKGROUND = Executors.newSingleThreadScheduledExecutor(r -> {
        Thread thread = new Thread(r, "TwitchMorphed-unlock");
        thread.setDaemon(true);
        return thread;
    });
    private static volatile VpnTunnel tunnel;
    private static volatile String lastChannel;
    private static int decisions; // streams decided so far (under MASTER_LOCK)
    /** The playlist decided ahead for the stream about to be loaded again (under MASTER_LOCK). */
    private static final UnlockMemo.Ahead AHEAD = new UnlockMemo.Ahead(AHEAD_KEPT_MS);
    private static volatile long lastUsedAt;
    private static volatile long serversFailedAt;
    private static volatile String serversFailure;
    private static volatile Status status = new Status(null, false);
    private static volatile VpnServers servers;

    static {
        PatchSettings.addListener((key, on) -> {
            if (!PatchSettings.QUALITY_UNLOCK.equals(key)) return;
            if (!on) {
                generation++;
                String unlockedOnScreen = QualityUnlock.servedThroughVpn; // (kept until its player gets Twitch's own playlist)
                DECIDED.clear();
                AHEAD.clear();
                forgetAddresses();
                // (an unlocked stream keeps the VPN's playlist until loaded again: it goes back to Twitch's own)
                StreamReload.switchedOff(BACKGROUND, unlockedOnScreen);
                BACKGROUND.execute(QualityUnlock::closeTunnel); // (closing sends packets: never on the main thread)
                publish(new Status(null, false));
            } else {
                serversFailedAt = 0;
                SLOW.clear(); // (switched on anew: every server is tried again)
                publish(idle());
                StreamReload.switchedOn(BACKGROUND); // (the stream on screen loaded again, through the unlock)
            }
        });
        BACKGROUND.scheduleWithFixedDelay(QualityUnlock::tidy, 1, 1, TimeUnit.MINUTES);
    }

    private QualityUnlock() {
    }

    public static VpnServers servers() {
        VpnServers kept = servers;
        if (kept != null) return kept;
        Context context = App.application();
        File folder = context == null ? new File("vpn") : new File(context.getFilesDir(), "vpn");
        VpnServers made = new VpnServers(folder);
        if (context != null) servers = made; // one instance: its locks keep adds and reads apart
        return made;
    }

    /** A problem the reload of the stream ran into, on the unlock's line (cleared by the next stream's decision). */
    static void reloadFailed(String why) {
        publish(new Status(why, true));
        if (!PatchSettings.qualityUnlock()) { // (switched off, Options shows no unlock line: said on screen)
            App.onMain(() -> {
                Context context = App.application();
                if (context != null) android.widget.Toast.makeText(context, "Quality unlock: " + why, android.widget.Toast.LENGTH_LONG).show();
            });
        }
    }

    /**
     * The channel whose stream was last given the VPN's playlist, until it is given Twitch's own again: switched
     * off, it is loaded again (its player keeps the VPN's qualities till then).
     */
    private static volatile String servedThroughVpn;

    /** channel's stream was loaded again with Twitch's own playlist, the unlock off (it no longer has the VPN's). */
    static void servedDirect(String channel) {
        servedThroughVpn = UnlockMemo.servedAfter(servedThroughVpn, channel, false);
    }


    public static Status status() {
        return status;
    }

    public static void addListener(StatusListener listener) {
        LISTENERS.add(listener);
    }

    public static void removeListener(StatusListener listener) {
        LISTENERS.remove(listener);
    }

    private static void publish(Status next) {
        status = next;
        DebugLog.log("Quality unlock: " + next.text);
        App.onMain(() -> {
            for (StatusListener listener : LISTENERS) listener.changed(next);
        });
    }

    /** The channel of a live usher playlist request, or null. */
    public static String channelOf(String url) {
        if (url == null || !url.contains("usher.ttvnw.net")) return null;
        Matcher matcher = CHANNEL.matcher(url);
        if (!matcher.find()) return null;
        String channel = matcher.group(1) != null ? matcher.group(1) : matcher.group(2);
        return channel.toLowerCase(Locale.ROOT);
    }

    /**
     * Whether a request should go through the tunnel: exactly the playlists and video pieces of the stream that
     * was unlocked (named by its playlists from the tunnel); nothing else, previews included.
     */
    public static boolean routes(String url) {
        if ((TUNNEL_PLAYLISTS.isEmpty() && TUNNEL_PIECES.isEmpty()) || !Included.qualityUnlock()
                || !PatchSettings.qualityUnlock() || url.contains("usher.ttvnw.net")) return false;
        return knows(url);
    }

    /** Whether this address is one of the unlocked stream's (for tests: routes() also asks the switches). */
    static boolean knows(String url) {
        String key = UrlKey.of(url);
        return TUNNEL_PLAYLISTS.contains(key) || TUNNEL_PIECES.contains(key);
    }

    /** The unlocked stream's addresses forgotten: it's over, or its tunnel is. */
    private static void forgetAddresses() {
        TUNNEL_PLAYLISTS.clear();
        TUNNEL_PIECES.clear();
    }

    /** The tunnel's HTTP client for routed requests, or null when the tunnel is down. */
    public static Web tunnelWeb() {
        VpnTunnel current = tunnel;
        // Open is enough: keys that expired while the stream was paused are renewed by the next send.
        if (current == null || !current.isOpen()) return null;
        lastUsedAt = System.currentTimeMillis();
        return current.web();
    }

    /**
     * The tunnel's HTTP client for the ad blocker's own requests for this stream (its ad-free copies), or null: the
     * stream doesn't play through the VPN, or the tunnel is down.
     */
    public static Web tunnelWebFor(String channel) {
        if (!Included.qualityUnlock() || !PatchSettings.qualityUnlock() || channel == null
                || !channel.equals(lastChannel) || !Boolean.TRUE.equals(DECIDED.get(channel, System.currentTimeMillis()))) {
            return null;
        }
        return tunnelWeb();
    }

    /**
     * Whether web is the tunnel up now: a request that failed through a tunnel already left behind (moved from, or
     * left as too slow) says nothing about the stream's way now.
     */
    public static boolean isCurrent(Web web) {
        VpnTunnel current = tunnel;
        return current != null && current.web() == web;
    }

    /** The tunnel failed a routed request: the stream goes on over the normal connection, and that is told. */
    public static void tunnelFailed(String why) {
        DebugLog.log("Quality unlock: the VPN failed a request: " + why);
        if (!TUNNEL_FAILURE_TOLD.compareAndSet(false, true)) return; // (told once for each unlocked stream)
        // The stream leaves the tunnel at once: otherwise each of its requests would wait out the dead tunnel
        // (10 seconds and more) before going direct, by when the player has given up. Opened again, the stream
        // is decided afresh.
        forgetAddresses();
        String channel = lastChannel;
        if (channel != null) DECIDED.forget(channel);
        BACKGROUND.execute(QualityUnlock::closeTunnel); // (closing sends packets: never on this thread)
        String text = "The VPN stopped answering, the stream plays without the unlock";
        publish(new Status(text, true));
        // Said on screen too: the player's quality drops, and Options isn't where anyone looks then.
        App.onMain(() -> {
            Context context = App.application();
            if (context != null) android.widget.Toast.makeText(context, "Quality unlock: " + text + " (" + why + ")",
                    android.widget.Toast.LENGTH_LONG).show();
        });
    }

    /** Whether the unlocked stream's VPN failure was told (once for each unlocked stream). */
    static final java.util.concurrent.atomic.AtomicBoolean TUNNEL_FAILURE_TOLD = new java.util.concurrent.atomic.AtomicBoolean();

    private static final Pattern ADDRESS = Pattern.compile("https?://[^\\s\"]+");
    private static final int MAX_ADDRESSES = 4000;

    /** The addresses a playlist from the tunnel names (playlists, video pieces): they go through the tunnel too. */
    public static void learnAddresses(String playlist) {
        // Old pieces only; the current ones come again with the next playlist. The playlists are kept: nothing
        // names them again, and without them the stream would quietly leave the tunnel.
        if (TUNNEL_PIECES.size() > MAX_ADDRESSES) TUNNEL_PIECES.clear();
        Matcher address = ADDRESS.matcher(playlist);
        while (address.find()) {
            String url = address.group();
            if (url.contains("usher.")) continue;
            String key = UrlKey.of(url);
            (isPlaylist(key) ? TUNNEL_PLAYLISTS : TUNNEL_PIECES).add(key);
        }
    }

    static boolean isPlaylist(String key) {
        return key.endsWith(".m3u8");
    }

    /**
     * A playlist came through the tunnel: the addresses it names go through it too, and a media playlist's newest
     * segment tells whether the streamer's side stalls ({@link SourceStall}).
     */
    public static void tunneledPlaylist(String url, String text) {
        learnAddresses(text);
        if (!text.contains("#EXTINF")) return; // (a list of qualities)
        try {
            MediaPlaylist playlist = MediaPlaylist.parse(text, url);
            String newest = playlist.segments.isEmpty() ? null : playlist.segments.get(playlist.segments.size() - 1).uri;
            SOURCE.read(UrlKey.of(url), newest, playlist.hasAds(), System.currentTimeMillis());
        } catch (RuntimeException e) {
            DebugLog.log("Quality unlock: a playlist through the VPN couldn't be read: " + e);
        }
    }

    /** The channel whose stream goes through the tunnel now, or null. */
    static String tunneledChannel() {
        if (tunnel == null || TUNNEL_PLAYLISTS.isEmpty() || !Included.qualityUnlock() || !PatchSettings.qualityUnlock()) {
            return null;
        }
        return lastChannel;
    }

    /** The stream through the tunnel kept running out of video ({@link StarveWatch}): looked into off the main thread. */
    static void starved(String channel, long starvedMs) {
        BACKGROUND.execute(() -> {
            try {
                onStarved(channel, starvedMs);
            } catch (Throwable t) {
                DebugLog.log("Quality unlock: moving to another server failed: " + android.util.Log.getStackTraceString(t));
                publish(new Status("The stream ran out of video through the VPN, and moving to another server ran into"
                        + " an error: " + Messages.of(t), true));
            }
        });
    }

    /**
     * Through the tunnel, outside an ad break and with the streamer's side not stalling: its server is marked slow and
     * the tunnel moves to the next one under the playing stream (its playlists and video pieces load through any
     * server), so the player carries on without a reload. With no other server that works, the stream leaves the
     * tunnel and plays Twitch's own qualities until the slow servers are tried again.
     */
    private static void onStarved(String channel, long starvedMs) throws Exception {
        String waited = String.format(Locale.ROOT, "%.1f s of the last %d s", starvedMs / 1000.0,
                StarveWatch.WINDOW_MS / 1000);
        VpnTunnel slow = tunnel;
        if (slow == null || !channel.equals(tunneledChannel())) return; // (left the tunnel meanwhile)
        long now = System.currentTimeMillis();
        if (StreamAdsPatch.inBreak()) {
            DebugLog.log("Quality unlock: the stream ran out of video for " + waited + " in an ad break, "
                    + slow.config.name + " is kept");
            return;
        }
        long stalled = SOURCE.stalledMs(StarveWatch.WINDOW_MS, now);
        if (stalled >= SOURCE_STALL_MS) {
            DebugLog.log("Quality unlock: the stream ran out of video for " + waited + " while its playlist got nothing"
                    + " new for " + stalled + " ms: the streamer's side stalled, " + slow.config.name + " is kept");
            return;
        }
        if (now - movedAt < MOVE_SETTLE_MS) return;
        SLOW.mark(slow.config.name, now);
        DebugLog.log("Quality unlock: the stream ran out of video for " + waited + " through " + slow.config.name
                + ", moving to another server");
        try {
            VpnTunnel moved = nextServer(channel, slow);
            if (moved != null) {
                boolean swapped;
                synchronized (TUNNEL_LOCK) {
                    // (still routed: a failed request meanwhile took the stream off the tunnel, and that stands)
                    swapped = tunnel == slow && channel.equals(lastChannel) && !TUNNEL_PLAYLISTS.isEmpty();
                    if (swapped) tunnel = moved;
                }
                if (!swapped) { // (the stream or the tunnel changed meanwhile: that decides)
                    moved.close();
                    return;
                }
                lastUsedAt = System.currentTimeMillis();
                BACKGROUND.schedule(slow::close, LEFT_TUNNEL_KEPT_MS, TimeUnit.MILLISECONDS);
                DebugLog.log("Quality unlock: moved to " + moved.config.name + " (" + slow.config.name + " was too slow)");
                publish(new Status("Unlocked " + String.join(", ", unlockedExtra) + " through " + moved.config.name, false));
                return;
            }
            leaveTunnel(channel, slow);
        } finally {
            movedAt = System.currentTimeMillis();
        }
    }

    /**
     * A tunnel to the next server not found slow that offers the stream's unlocked qualities, opened beside the slow
     * one (which carries the stream meanwhile); null when none does in time.
     */
    private static VpnTunnel nextServer(String channel, VpnTunnel slow) {
        String token = TwitchLogin.token();
        if (token == null) return null;
        long deadline = System.currentTimeMillis() + MOVE_WAIT_MS;
        List<String> problems = new ArrayList<>();
        for (WgConfig config : SLOW.usable(servers().configs(problems), System.currentTimeMillis())) {
            if (config.name.equals(slow.config.name)) continue;
            int left = (int) (deadline - System.currentTimeMillis());
            if (left < 1500) break;
            VpnTunnel opened;
            try {
                opened = VpnTunnel.open(config, Math.min(TUNNEL_TIMEOUT_MS, left));
            } catch (Exception e) {
                DebugLog.log("Quality unlock: " + config.name + " failed: " + e.getMessage());
                continue;
            }
            try {
                UnlockFetcher.Result result = FETCHER.fetch(opened.web(), channel, token,
                        (int) Math.max(500, deadline - System.currentTimeMillis()));
                if (UnlockFetcher.unlockedOnly(result.qualities, unlockedExtra).isEmpty()) return opened;
                DebugLog.log("Quality unlock: " + config.name + " doesn't offer " + String.join(", ", unlockedExtra));
            } catch (UnlockFetcher.Failed failed) {
                DebugLog.log("Quality unlock: " + config.name + ": " + failed.getMessage());
            }
            opened.close();
        }
        return null;
    }

    /**
     * No other server for the stream: it leaves the tunnel and is loaded again, so the player gets Twitch's own list
     * of qualities (the unlocked list would keep asking for 1440p). Tried again once the slow servers' time is out.
     */
    private static void leaveTunnel(String channel, VpnTunnel slow) {
        synchronized (TUNNEL_LOCK) {
            if (tunnel != slow) return;
            tunnel = null;
        }
        TUNNEL_FAILURE_TOLD.set(true); // (the stream left on purpose: nothing failed to tell)
        forgetAddresses();
        long now = System.currentTimeMillis();
        long rest = Math.max(SLOW.leftMs(now), 60_000);
        DECIDED.directFor(channel, rest, now);
        BACKGROUND.schedule(slow::close, LEFT_TUNNEL_KEPT_MS, TimeUnit.MILLISECONDS);
        Status told = new Status(TOO_SLOW + minutes(rest), true);
        DebugLog.log("Quality unlock: no other server for " + channel + ", it leaves the VPN");
        publish(told);
        StreamReload.again(BACKGROUND, TO_OWN);
        BACKGROUND.schedule(() -> tryAgain(channel, told), rest + 1_000, TimeUnit.MILLISECONDS);
    }

    /** The slow servers' time is out: the stream still on screen is loaded again through the unlock. */
    private static void tryAgain(String channel, Status told) {
        if (status != told) return; // (something else was decided since: that stands)
        if (PatchSettings.qualityUnlock() && channel.equals(channelOf(String.valueOf(Watching.watchedUrl())))) {
            DebugLog.log("Quality unlock: trying " + channel + " through the VPN again");
            StreamReload.again(BACKGROUND, StreamReload.TO_UNLOCK);
        } else {
            publish(idle());
        }
    }

    static String minutes(long ms) {
        long minutes = Math.max(1, Math.round(ms / 60_000.0));
        return minutes == 1 ? "a minute" : minutes + " minutes";
    }

    /**
     * A stream's master playlist came in over the normal connection: the playlist to give the player (the one
     * through the VPN when it offers more), or the same one. Never throws: the stream must play either way.
     */
    public static String master(String usherUrl, String direct, boolean preview) {
        String chosen = chosenMaster(usherUrl, direct, preview);
        String channel = preview ? null : channelOf(usherUrl);
        if (channel != null) servedThroughVpn = UnlockMemo.servedAfter(servedThroughVpn, channel, !chosen.equals(direct));
        return chosen;
    }

    private static String chosenMaster(String usherUrl, String direct, boolean preview) {
        String channel = channelOf(usherUrl);
        if (channel == null || preview || !Included.qualityUnlock() || !PatchSettings.qualityUnlock()) return direct;
        long asked = System.currentTimeMillis();
        try {
            // (a stream decided ahead may hold it long: this one's player gives up on its playlist after 10 s)
            if (!MASTER_LOCK.tryLock(WAIT_MS - OWN_DECISION_MS, TimeUnit.MILLISECONDS)) {
                DebugLog.log("Quality unlock: " + channel + " starts with Twitch's own qualities, another stream was being decided");
                publish(new Status(BUSY, true));
                // Asked for once the other decision is done (it runs there): loaded again only if it gains.
                StreamReload.again(BACKGROUND, StreamReload.TO_UNLOCK);
                return direct;
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return direct;
        }
        try {
            return decide(channel, direct, (int) (WAIT_MS - (System.currentTimeMillis() - asked)));
        } catch (Throwable t) {
            DebugLog.log("Quality unlock: error: " + android.util.Log.getStackTraceString(t));
            publish(new Status("The quality unlock ran into an error: " + Messages.of(t), true));
            return direct;
        } finally {
            MASTER_LOCK.unlock();
        }
    }

    /**
     * A preview's player goes on as the stream watched, with the unlock on: its list of qualities was never decided
     * (previews are left alone). Decided now, while it plays on; only when there is more to get is it loaded again.
     * skipped: run on the main thread when it couldn't be (paused, muted or left meanwhile), to ask again later.
     */
    public static void previewWatched(String url, String list, Runnable skipped) {
        String channel = channelOf(url);
        if (channel == null || !Included.qualityUnlock() || !PatchSettings.qualityUnlock()) return;
        String decidedBefore = lastChannel;
        BACKGROUND.execute(() -> {
            int decision;
            MASTER_LOCK.lock();
            try {
                // (another stream opened meanwhile: deciding this one would forget that one's addresses)
                if (!stillTheOne(url, Watching.watchedUrl(), decidedBefore, lastChannel)) {
                    App.onMain(skipped);
                    return;
                }
                try {
                    if (!decideAhead(url, list)) return; // (nothing gained, or the status line says why)
                } catch (Voided voided) {
                    App.onMain(() -> StreamReload.again(BACKGROUND, StreamReload.TO_UNLOCK)); // (asked afresh)
                    return;
                }
                decision = decisions;
            } finally {
                MASTER_LOCK.unlock();
            }
            App.onMain(() -> { // (the app uses its players there)
                if (url.equals(Watching.watchedUrl()) && PlayerRefresher.shownPlayer() != null) {
                    DebugLog.log("Quality unlock: " + channel + " started as a preview and has more to unlock, loading it again");
                    StreamReload.again(BACKGROUND, StreamReload.TO_UNLOCK);
                    return;
                }
                DebugLog.log("Quality unlock: " + channel + " isn't playing now, loaded again once it does");
                BACKGROUND.execute(() -> notLoaded(decision));
                skipped.run();
            });
        });
    }

    /**
     * The stream at url plays on and is to be loaded again through the unlock: decided now, with more time than a
     * stream's start can wait (nobody waits on it). True when the VPN's playlist offers more: the load that follows
     * gets that playlist at once. False when nothing is gained or it failed (the status line says which): loading it
     * again would bring back the same list. direct: the playlist the stream has over the normal connection.
     */
    static boolean decideAhead(String url, String direct) throws Voided {
        String channel = channelOf(url);
        if (channel == null || !Included.qualityUnlock() || !PatchSettings.qualityUnlock()) return false;
        MASTER_LOCK.lock();
        try {
            long now = System.currentTimeMillis();
            if (AHEAD.has(channel, now) && Boolean.TRUE.equals(DECIDED.get(channel, now)) && tunnelUp()) return true; // (its load is to come)
            int before = generation;
            String master = decide(channel, direct, AHEAD_WAIT_MS);
            boolean on = PatchSettings.qualityUnlock();
            if (before != generation || !on) { // switched off, or its tunnel dropped, while it was decided: void
                DECIDED.clear();
                AHEAD.clear();
                forgetAddresses();
                publish(on ? idle() : new Status(null, false));
                if (on) throw new Voided();
                return false;
            }
            return !master.equals(direct);
        } catch (Voided voided) {
            throw voided;
        } catch (Throwable t) {
            DebugLog.log("Quality unlock: error: " + android.util.Log.getStackTraceString(t));
            publish(new Status("The quality unlock ran into an error: " + Messages.of(t), true));
            return false;
        } finally {
            MASTER_LOCK.unlock();
        }
    }

    private static boolean tunnelUp() {
        VpnTunnel current = tunnel;
        return current != null && current.isUp();
    }

    /** The stream decided as unlocked still plays directly: nothing goes through the VPN, and the line says so. */
    private static void notLoaded(int decision) {
        MASTER_LOCK.lock();
        try {
            if (decision != decisions || !PatchSettings.qualityUnlock()) return; // (decided anew since: that one stands)
            AHEAD.clear();
            forgetAddresses();
            publish(idle());
        } finally {
            MASTER_LOCK.unlock();
        }
    }

    /** Whether the preview at url is still the stream watched, with no other stream decided since it was taken over. */
    static boolean stillTheOne(String url, String watchedUrl, String decidedBefore, String decidedNow) {
        return url.equals(watchedUrl) && java.util.Objects.equals(decidedBefore, decidedNow);
    }

    private static String decide(String channel, String direct, int waitMs) {
        decisions++;
        if (!channel.equals(lastChannel)) { // a new stream: the previous one's routing is done with
            lastChannel = channel;
            forgetAddresses();
            SOURCE.clear();
            DECIDED.keepOnly(channel);
        }
        long now = System.currentTimeMillis();
        Boolean decision = DECIDED.get(channel, now);
        if (decision != null && !decision) return direct;
        UnlockMemo.Ahead.Kept ahead = decision != null ? AHEAD.take(channel, now) : null;
        if (ahead != null && !tunnelUp()) ahead = null; // (its tunnel is gone: asked afresh)
        if (ahead != null) { // decided a moment ago, while it played on: given at once
            DebugLog.log("Quality unlock: " + channel + " gets the playlist decided before it was loaded again");
            return unlocked(channel, ahead.extra, ahead.master);
        }
        if (decision == null && now - serversFailedAt < FAILED_SERVERS_REST_MS) {
            DECIDED.directFor(channel, FAILED_SERVERS_REST_MS - (now - serversFailedAt), now);
            publish(new Status(serversFailure + ". Trying again in a few minutes", true));
            return direct;
        }
        String token = TwitchLogin.token();
        if (token == null) {
            publish(new Status("Log in to Twitch to unlock higher qualities", true));
            return direct;
        }
        List<String> problems = new ArrayList<>();
        List<WgConfig> configs = servers().configs(problems);
        if (configs.isEmpty()) {
            publish(new Status(problems.isEmpty() ? ADD_SERVER : "No usable VPN server: " + problems.get(0), true));
            return direct;
        }
        List<WgConfig> usable = SLOW.usable(configs, now);
        if (usable.isEmpty()) { // every server was too slow for a stream lately: none is tried until its time is out
            long rest = Math.max(SLOW.leftMs(now), 60_000);
            DECIDED.directFor(channel, rest, now);
            Status told = new Status("Every VPN server was too slow for streams lately, this one plays Twitch's own"
                    + " qualities. The unlock tries again in " + minutes(rest), true);
            publish(told);
            BACKGROUND.schedule(() -> tryAgain(channel, told), rest + 1_000, TimeUnit.MILLISECONDS);
            return direct;
        }
        long deadline = now + waitMs;
        UnlockFetcher.Result result = null;
        String failure = null;
        boolean anyAnswered = false;
        for (WgConfig config : ordered(usable)) {
            int left = (int) (deadline - System.currentTimeMillis());
            if (left < 1500) break;
            VpnTunnel up;
            long started = System.currentTimeMillis();
            try {
                up = ensureTunnel(config, Math.min(TUNNEL_TIMEOUT_MS, left));
            } catch (Exception e) { // the server's own reason (keys refused, name not found, no answer)
                if (failure == null) failure = "Couldn't connect to " + config.name + ": " + Messages.of(e);
                continue;
            }
            anyAnswered = true;
            long fetching = System.currentTimeMillis();
            try {
                result = FETCHER.fetch(up.web(), channel, token, (int) Math.max(500, deadline - fetching));
                DebugLog.log("Quality unlock: " + channel + "'s playlist through " + config.name + " in "
                        + (System.currentTimeMillis() - fetching) + " ms (the tunnel took " + (fetching - started) + " ms)");
                break;
            } catch (UnlockFetcher.Failed failed) {
                DebugLog.log("Quality unlock: " + config.name + " failed after " + (System.currentTimeMillis() - started)
                        + " ms (the tunnel took " + (fetching - started) + " ms): " + failed.getMessage());
                if (failed.login) { // the login, not the server: no point trying the others
                    DebugLog.log("Quality unlock: Twitch refused the login: " + failed.getMessage());
                    failure = "Twitch didn't accept your login, log out and in again";
                    break;
                }
                failure = failed.getMessage();
            }
        }
        if (result == null) {
            DECIDED.direct(channel, true, System.currentTimeMillis());
            String why = failure != null ? failure : "No VPN server answered in time";
            if (!anyAnswered) { // no server came up: the next streams start at once instead of waiting again
                serversFailedAt = System.currentTimeMillis();
                serversFailure = why;
            }
            publish(new Status(why, true));
            return direct;
        }
        lastUsedAt = System.currentTimeMillis();
        List<String> extra = UnlockFetcher.unlockedOnly(UnlockFetcher.qualities(direct), result.qualities);
        if (extra.isEmpty()) {
            DECIDED.direct(channel, false, System.currentTimeMillis());
            publish(new Status(channel + "'s stream has no higher quality to unlock", false));
            return direct;
        }
        if (waitMs > WAIT_MS) AHEAD.put(channel, extra, result.master, System.currentTimeMillis()); // (for the load to come)
        return unlocked(channel, extra, result.master);
    }

    /** The stream goes through the VPN with master, which offers extra over its own. */
    private static String unlocked(String channel, List<String> extra, String master) {
        VpnTunnel current = tunnel;
        DECIDED.unlocked(channel);
        TUNNEL_FAILURE_TOLD.set(false); // a new unlocked stream: its failure is told again
        unlockedExtra = extra;
        learnAddresses(master);
        StarveTicker.start(); // (its speed is watched while it goes through the tunnel)
        publish(new Status("Unlocked " + String.join(", ", extra)
                + (current != null ? " through " + current.config.name : ""), false));
        return master;
    }

    /** The server that's up first (no reconnect), then the rest in name order. */
    private static List<WgConfig> ordered(List<WgConfig> configs) {
        VpnTunnel current = tunnel;
        List<WgConfig> out = new ArrayList<>();
        if (current != null && current.isUp()) {
            for (WgConfig config : configs) if (config.name.equals(current.config.name)) out.add(config);
        }
        for (WgConfig config : configs) if (!out.contains(config)) out.add(config);
        return out;
    }

    /** The tunnel to this server, connected when needed (outside any lock: it takes seconds); why not, if not. */
    private static VpnTunnel ensureTunnel(WgConfig config, int timeoutMs) throws Exception {
        VpnTunnel current = tunnel;
        if (current != null && current.isUp() && current.config.name.equals(config.name)) return current;
        closeTunnel();
        try {
            VpnTunnel opened = VpnTunnel.open(config, timeoutMs);
            synchronized (TUNNEL_LOCK) {
                tunnel = opened;
            }
            DebugLog.log("Quality unlock: tunnel up through " + config.name);
            return opened;
        } catch (Exception e) {
            DebugLog.log("Quality unlock: " + config.name + " failed: " + e.getMessage());
            throw e;
        }
    }

    /**
     * The tunnel to this server, if it's the one up, is taken out of use at once (no stream can pick it up again
     * in the meantime) and closed in the background; its streams are decided afresh.
     */
    private static void dropTunnel(String name) {
        VpnTunnel closing = null;
        synchronized (TUNNEL_LOCK) {
            if (tunnel != null && tunnel.config.name.equals(name)) {
                closing = tunnel;
                tunnel = null;
            }
        }
        if (closing == null) return;
        generation++;
        forgetAddresses();
        DECIDED.clear();
        AHEAD.clear();
        tunnelClosed(name); // (the stream plays direct until decided afresh)
        VpnTunnel old = closing;
        BACKGROUND.execute(old::close);
    }

    /** A tunnel closed: the status no longer says a stream is unlocked through it (another stream's stays). */
    private static void tunnelClosed(String name) {
        if (saysUnlockedThrough(status, name)) publish(idle());
    }

    static boolean saysUnlockedThrough(Status shown, String name) {
        return shown != null && shown.text != null && !shown.problem && shown.text.startsWith("Unlocked ")
                && shown.text.endsWith(" through " + name);
    }

    private static void closeTunnel() {
        VpnTunnel closing;
        synchronized (TUNNEL_LOCK) {
            closing = tunnel;
            tunnel = null;
        }
        if (closing != null) closing.close();
    }

    /** Every minute: kept connections idle too long are dropped, and a tunnel nothing used for a while closed. */
    private static void tidy() {
        try {
            VpnTunnel current = tunnel;
            if (current == null) return;
            if (System.currentTimeMillis() - lastUsedAt >= IDLE_CLOSE_MS) {
                DebugLog.log("Quality unlock: tunnel idle, closed");
                closeTunnel();
                forgetAddresses();
                // Only the streams that went through it are decided again; "nothing locked" stays decided.
                generation++;
                DECIDED.forgetUnlocked();
                AHEAD.clear();
                tunnelClosed(current.config.name);
            } else {
                current.tidy();
            }
        } catch (Throwable t) {
            DebugLog.log("Quality unlock: tidying failed: " + t);
        }
    }

    /**
     * A server was added (or replaced): the unlock is switched on the first time there is one, a rest after
     * failures ends, and a tunnel up with the old keys of a replaced one is closed.
     */
    public static void serverAdded(String name) {
        SLOW.forget(name); // (new keys: tried afresh)
        serversFailedAt = 0;
        dropTunnel(name);
        // (a stream decided already keeps its line, "Unlocked 1440p" stays true)
        if (ADD_SERVER.equals(status.text) || (DECIDED.isEmpty() && !status.problem)) publish(idle());
        Context context = App.application();
        if (context == null) return;
        SharedPreferences preferences = PatchSettings.preferences(context);
        if (!preferences.contains(PatchSettings.QUALITY_UNLOCK)) PatchSettings.set(PatchSettings.QUALITY_UNLOCK, true);
    }

    /** A server was removed: its tunnel, if it's the one up, is closed. */
    public static void serverRemoved(String name) {
        SLOW.forget(name);
        dropTunnel(name);
        if (servers().names().isEmpty()) publish(idle()); // the last one gone: say what's missing
    }
}
