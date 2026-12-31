package io.github.sabopura.violatv.ads;

import android.util.Log;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InterruptedIOException;
import java.io.OutputStream;
import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URLEncoder;
import java.net.URL;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorCompletionService;
import java.util.concurrent.Future;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.SynchronousQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Function;
import java.util.zip.GZIPInputStream;
import java.util.zip.GZIPOutputStream;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Settings;
import io.github.sabopura.violatv.core.Totals;
import io.github.sabopura.violatv.core.Trace;

/**
 * Feature A1. Twitch puts some ads into the stream itself: the player's own session gets ad segments in
 * place of the stream's. The player (Amazon IVS) reads every playlist through one consumer of HTTP bodies.
 * While the switch is on, when a stream's playlist brings ad segments, ViolaTV opens a second session of
 * the same stream for a player type that gets no ads (full-picture types first, then up to 360p), verifies
 * its media playlist carries no ads before handing anything to IVS, and serves the player that session's
 * segments instead, under the stream's own segment numbers, until the player's session is back to the stream.
 * The player's own session, its account and its watch reports are left as they are; the second session asks
 * for no account, and the cues naming it are not served.
 */
public final class StitchedAds {
    private static final int FEATURE = Features.ADS_STITCHED;
    private static final long ORIGIN_NANOS = System.nanoTime();
    /** Twitch's Android app's public client ID, which the second session's Android request names (and the player features' GQL asks). */
    static final String CLIENT_ID = "kd1unb4b3q4t58fwlpcbzcbnm76a8fp";
    /** Twitch's public web client ID, used when asking for non-Android player profiles (site-ios, site-ps5, popout, frontpage, embed, thunderdome, picture-by-picture). */
    static final String WEB_CLIENT_ID = "kimne78kx3ncx6brgo4mv6wki5h1ko";
    /** Ephemeral signed-out device ID kept only for this app run, so Twitch's preroll cooldown recognizes consecutive backup asks. */
    static final String DEVICE_ID = UUID.randomUUID().toString().replace("-", "");
    public static final String GQL = "https://gql.twitch.tv/gql";
    /** Player profiles tried for an ad-free second session: full-picture profiles first, then 360p fallbacks. */
    static final String[] BACKUP_TYPES = {
            "mobile_feed", "site-ios", "site-ps5", "popout", "frontpage", "embed",
            "thunderdome", "picture-by-picture", "autoplay", "picture-by-picture-android"
    };
    /** Count of leading entries in [BACKUP_TYPES] that can serve full source quality. */
    static final int FULL_PICTURE_TYPES = 6;
    /** Max concurrent warming sessions tracked across polls (e.g. proxies + full-res direct + low-res). */
    static final int MAX_WARMING = 4;
    static final String PROXY_TYPE = "proxy";
    private static final String PROXY_CANDIDATE_PREFIX = "proxy-url:";
    /** How long a working full-picture direct player type stays promoted to #1 across breaks and channels. */
    static final long WINNER_MILLIS = 15 * 60_000L;
    /** Head start given to lane #0 (~3 fast HTTPS hops: GQL + usher + media) before fanning out sibling lanes. */
    static final long HEDGE_MILLIS = 350;
    static volatile String lastWinnerType;
    static volatile long lastWinnerAt;
    /** Rendition-capability query parameters sent by Twitch's native (bo2.java) and RN (index.android.bundle) usher builders; device, locale, and session identifiers are omitted. */
    private static final Set<String> ALLOWED_PARAMS = new HashSet<>(Arrays.asList(
            "allow_source", "allow_audio_only", "fast_bread", "player_backend",
            "cdm", "transcode_mode", "multigroup_video", "include_unavailable",
            "playlist_include_framerate", "reassignments_supported"));
    static final String WEB_ORIGIN = "https://www.twitch.tv";
    static final String WEB_REFERER = "https://www.twitch.tv/";
    static final String WEB_USER_AGENT = "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36";
    static final String IOS_USER_AGENT = "Mozilla/5.0 (iPhone; CPU iPhone OS 18_2 like Mac OS X) AppleWebKit/605.1.15 (KHTML, like Gecko) Version/18.2 Mobile/15E148 Safari/604.1";
    static final String PS5_USER_AGENT = "Mozilla/5.0 (PlayStation; PlayStation 5/10.40) AppleWebKit/605.1.15 (KHTML, like Gecko) Version/15.4 Safari/605.1.15";
    static final int WORKERS = 4;
    static final long UPGRADE_MILLIS = 600;
    /** Three ordinary two-second segment ticks without a new picture. */
    static final long STALL_MILLIS = 6_000;
    static final ThreadPoolExecutor POOL = createPool();

    private static ThreadPoolExecutor createPool() {
        ThreadPoolExecutor pool = new ThreadPoolExecutor(
                WORKERS, 16, 15L, TimeUnit.SECONDS,
                new SynchronousQueue<>(),
                runnable -> {
                    Thread thread = new Thread(runnable, "ViolaTV-AdRace");
                    thread.setDaemon(true);
                    return thread;
                });
        pool.allowCoreThreadTimeOut(true);
        return pool;
    }
    static final int TIMEOUT_MILLIS = 3000;
    /** The longest one answer may take to come whole: a slow trickle resets the read timeout with each piece (QA 1.1.0, Q6-V6). */
    static long totalMillis = 10_000;
    /** The most bytes read of one answer, or of a zipped body once unzipped: a playlist or a token is a few kB. */
    static final int MOST = 1 << 20;
    /** After no second session without ads could be had, how long until the candidate types are tried again. */
    static final long REST_MILLIS = 10_000;
    /**
     * The most time opening the second session may hold the stream's playlist, over every type tried: on a slow
     * network the token and the master, one after another for each type, held it near 24 seconds and the stream
     * stalled, worse than the ads (QA 1.1.0, Q6-R3-20). Past it the ads play, and the session is tried again after
     * [REST_MILLIS]. A playlist refreshes every two seconds or so; a low-latency buffer holds a few.
     */
    static long openMillis = 5_000;
    private static final int CHUNK = 16 * 1024;
    /** Renditions kept: several streams' (a stream has up to about ten), as the views watched together open. */
    private static final int KEPT = 128;
    /** How long after the last playlist served from another session a break counts as avoided. */
    static final long AVOIDING_MILLIS = 10_000;
    /** When a playlist was last served from another session (0: never), on [now()]. */
    static volatile long avoidedAt;
    /**
     * When a break was last avoided on each channel (by the user name its usher address has). The ad notice (A9) names
     * its channel, so another player's avoided break (multiview's, say) doesn't hide the line of an ad that plays.
     */
    static final Map<String, Long> AVOIDED_ON = Collections.synchronizedMap(new HashMap<>());

    /** The renditions of the streams the player opened, by their media playlist's address, the oldest let go first. */
    static final Map<String, Rendition> RENDITIONS = Collections.synchronizedMap(new LinkedHashMap<String, Rendition>(16, 0.75f, true) {
        @Override protected boolean removeEldestEntry(Map.Entry<String, Rendition> eldest) {
            return size() > KEPT;
        }
    });
    static final long HANDOFF_MILLIS = 30_000;
    /** Recent streams by lowercase channel name, so feed-preview -> full-player master handoff keeps active/warming backups. */
    static final Map<String, Stream> STREAMS = Collections.synchronizedMap(new LinkedHashMap<String, Stream>(16, 0.75f, true) {
        @Override protected boolean removeEldestEntry(Map.Entry<String, Stream> eldest) {
            return size() > 16;
        }
    });

    /** Last delivered program on the player's own direct connection. Does not retain its player or stream. */
    private static final class Preview {
        final Master.Variant variant;
        final long number;
        final String time;
        final long at;

        Preview(Rendition source, Master.Variant variant, String time) {
            this.variant = variant;
            number = source.lastProgram;
            this.time = time;
            at = source.advancedAt;
        }
    }

    /** One stream as the player opened it: its channel, its usher and opened master addresses, and its second session. */
    static final class Stream {
        final String channel;
        final String master;
        final String opened;
        volatile WeakReference<Object> opening;
        /** 0 until IVS has a first response, -1 for content, or the time an initial ad reached IVS. */
        volatile long firstResponse;
        Master.Variant firstAdVariant;
        /** A master refresh can follow hours of playback. Only advancing windows renew the handoff. */
        volatile long activeAt = now();
        volatile Backup backup;
        final Map<String, CompletableFuture<Master>> openingMasters = new ConcurrentHashMap<>();
        volatile Preview primary;
        volatile Preview preview;
        /** Direct profiles outside the four polling slots, in order of arrival. Guarded by warming. */
        final Map<String, Backup> deferred = new LinkedHashMap<>();
        /** An already-open alternative for this break. Never polled while the winner is healthy. */
        Backup standby;
        /** At most one advance opening for the current backup, guarded by warming. */
        Future<Backup> preparing;
        /** Opened candidates whose initial preroll is finishing, promoted as soon as live segments follow their ads. */
        final List<Backup> warming = Collections.synchronizedList(new ArrayList<>());
        volatile long restUntil;
        volatile long audioRestUntil;
        /** Stream sequence numbers are shared by all qualities, including when a break is played as a fallback. */
        private long adThrough = -1;
        /** Last program actually delivered to this player, across all its qualities. */
        volatile long programThrough = -1;
        /** Candidate keys (player types or proxy hosts) whose session brought ads too during the current attempt window. */
        final Set<String> refused = Collections.synchronizedSet(new HashSet<>());

        Stream(String channel, String master, String opened) {
            this.channel = channel;
            this.master = master;
            this.opened = opened;
            opening = StreamAds.openingFor(channel, master);
        }

        void stopPreparing() {
            if (preparing != null) {
                preparing.cancel(true);
                preparing = null;
            }
        }

        /** Called under warming. Never wait for the next master while the picture is changing. */
        Backup prepared() {
            if (preparing == null || !preparing.isDone()) return null;
            try {
                return preparing.get();
            } catch (ExecutionException | InterruptedException unavailable) {
                if (unavailable instanceof InterruptedException) Thread.currentThread().interrupt();
                return null;
            }
        }

        /** A delayed response on one quality must not discard a replacement chosen on another. */
        Backup retire(Backup failed) {
            synchronized (warming) {
                if (backup != failed) return backup;
                stopPreparing();
                backup = null;
                if (standby != null) {
                    rememberWarming(this, standby);
                    standby = null;
                }
                return null;
            }
        }

        synchronized void noteAds(Playlist playlist, boolean skipped) {
            long last = playlist.lastAd();
            if (last <= adThrough) return;
            long first = last;
            for (int i = playlist.segments.size() - 1; i >= 0; i--) {
                Playlist.Segment segment = playlist.segments.get(i);
                if (segment.sequence > last) continue;
                if (!segment.ad()) break;
                first = segment.sequence;
            }
            if (skipped && (adThrough < 0 || first > adThrough + 1)) Totals.add(Totals.ADS_SKIPPED);
            adThrough = last;
        }
    }

    /** A second session of a stream: its kind, its refusal key, and its renditions. */
    static final class Backup {
        final String type;
        final String key;
        final Master master;
        final AtomicInteger timeouts = new AtomicInteger();
        volatile long returnHintAt;

        Backup(String type, Master master) {
            this(type, type, master);
        }

        Backup(String type, String key, Master master) {
            this.type = type;
            this.key = key;
            this.master = master;
        }

        Backup observed(Playlist playlist) {
            returnHintAt = playlist.lastAd() == playlist.last() && playlist.tail.contains("#EXT-X-DISCONTINUITY")
                    && playlist.tail.stream().anyMatch(line -> line.startsWith("#EXT-X-TWITCH-PREFETCH:")) ? StitchedAds.now() : 0;
            return this;
        }
    }

    /** A verified ad-free playlist ready to serve from a second session. */
    static final class Ready {
        /** Null for a verified preview, which is private to the current rendition. */
        final Backup backup;
        final Master.Variant variant;
        final Playlist playlist;

        Ready(Backup backup, Master.Variant variant, Playlist playlist) {
            this.backup = backup;
            this.variant = variant;
            this.playlist = playlist;
        }
    }

    /** Per-channel active ad-cue epoch (lowercase channel); absent means that channel's player is not in an ad. */
    static final Map<String, Integer> PLAYER_AD_EPOCH = Collections.synchronizedMap(new HashMap<>());
    static final AtomicInteger AD_CUE_EPOCH = new AtomicInteger();

    static void notePlayerAdCue(String channel) {
        if (channel == null || channel.isEmpty()) return;
        String key = channel.toLowerCase(Locale.ROOT);
        synchronized (PLAYER_AD_EPOCH) {
            if (PLAYER_AD_EPOCH.size() >= 32) PLAYER_AD_EPOCH.clear();
            PLAYER_AD_EPOCH.put(key, AD_CUE_EPOCH.incrementAndGet());
        }
    }

    static void notePlayerLiveCue(String channel) {
        if (channel == null || channel.isEmpty()) return;
        PLAYER_AD_EPOCH.remove(channel.toLowerCase(Locale.ROOT));
    }

    static int playerAdEpoch(String channel) {
        if (channel == null || channel.isEmpty()) return 0;
        Integer epoch = PLAYER_AD_EPOCH.get(channel.toLowerCase(Locale.ROOT));
        return epoch != null ? epoch : 0;
    }

    /** One rendition the player plays, and what it has been served. */
    static final class Rendition {
        final Stream stream;
        final Master.Variant variant;
        /** Once another session's segments were served, every playlist is served renumbered. */
        boolean renumbered;
        boolean inBreak;
        /** Whether an ad segment had to be handed to IVS in the current break before a clean session took over. */
        volatile boolean adServed;
        /** Player thread only. A frozen playlist must not keep extending a temporary cover. */
        long guardedThrough = -1;
        /** Ad counters can run ahead of the broadcast. Only genuine program segments advance this mark. */
        volatile long lastProgram = -1;
        long lastMedia = -1;
        long mediaOffset;
        long prerollOffset;
        /** Only a player's own HLS counter is known until the broadcast gets its first live anchor. */
        boolean localPreroll;
        Preview preview;
        volatile long advancedAt;
        /** Last [AD_CUE_EPOCH] for which this rendition stamped a live-source cue. */
        int clearedAdEpoch;
        volatile long served = -1;
        volatile long first = -1;
        int height;
        String codec;
        /** Whether the ads now in the playlist play because the viewer supports the channel (A8), noted once a break. */
        boolean aside;
        /** Last non-empty playlist served to IVS, re-served instead of a 0-segment playlist that would make IVS end the stream. */
        String lastServed;
        boolean lastServedAd;
        Playlist adWindow;
        boolean skipped;
        boolean advanced;
        final Set<Long> breaks = new TreeSet<>();
        final TreeSet<Long> liveCues = new TreeSet<>();

        Rendition(Stream stream, Master.Variant variant) {
            this.stream = stream;
            this.variant = variant;
            height = variant.height;
            codec = variant.codec;
        }

        /** Stage the HLS timeline until IVS has accepted the entire response, including its final chunk.
         * The player-thread cover and the stream's network sessions are not part of this cursor. */
        void copyTimeline(Rendition source) {
            renumbered = source.renumbered;
            inBreak = source.inBreak;
            adServed = source.adServed;
            lastProgram = source.lastProgram;
            lastMedia = source.lastMedia;
            mediaOffset = source.mediaOffset;
            prerollOffset = source.prerollOffset;
            localPreroll = source.localPreroll;
            preview = source.preview;
            advancedAt = source.advancedAt;
            clearedAdEpoch = source.clearedAdEpoch;
            served = source.served;
            first = source.first;
            height = source.height;
            codec = source.codec;
            aside = source.aside;
            lastServed = source.lastServed;
            lastServedAd = source.lastServedAd;
            breaks.clear();
            breaks.addAll(source.breaks);
            liveCues.clear();
            liveCues.addAll(source.liveCues);
        }

        /** Publish stream-wide effects only once IVS has the complete response. */
        void accepted() {
            if (adWindow != null) stream.noteAds(adWindow, skipped);
            adWindow = null;
            if (inBreak) avoided(stream.channel, now());
        }

        synchronized void noteAdServed(boolean servedAd) {
            adServed = servedAd;
        }

        /** A numbered return from an ad, close to the player and newer than any program it already has. */
        boolean returningLive(Playlist other) {
            long edge = other.last();
            long ad = other.lastAd();
            if (other.ended || edge <= ad || edge <= lastProgram || (!localPreroll && edge < served - 6)) return false;
            // The last ad may already have rolled out. Only the main session's own HLS
            // clock can then prove that an overlapping live number is a new picture.
            if (!localPreroll && ad < 0 && (lastProgram < 0 || other.mediaSequence + other.segments.size() - 1 <= lastMedia)) return false;
            return other.liveEdgeTime() != null;
        }

        boolean keepProgram(Playlist window) {
            return !adServed && lastProgram >= 0 && window.keepBeforeAds(Math.max(served, stream.programThrough));
        }

        long retryAt() {
            return variant.audioOnly() ? stream.audioRestUntil : stream.restUntil;
        }

        boolean stalled(Playlist other) {
            return other.last() <= served && advancedAt > 0 && now() - advancedAt >= STALL_MILLIS;
        }

        boolean canSwitchTo(Playlist other) {
            if (adServed && (localPreroll || other.hasAd()) && returningLive(other)) return true;
            if ((adServed && other.last() <= served) || stalled(other)) return false;
            return other.cleanAfter(first, served);
        }

        synchronized void leaveBackup(long from) {
            // The two timelines can overlap even at identical quality when Twitch ends a partial ad segment.
            if (served >= 0) breaks.add(Math.max(from, served + 1));
        }

        /** [playlist] as served: from where the player is on, with a discontinuity where the picture's size or codec changes. */
        synchronized String serve(Playlist playlist, int size, String nextCodec, boolean foreign) {
            return serve(playlist, size, nextCodec, foreign, false);
        }

        synchronized String serve(Playlist playlist, int size, String nextCodec, boolean foreign, boolean trim) {
            boolean withoutAds = trim || foreign || !playlist.adAfter(served);
            playlist.allowAdHints = !foreign && (!on() || Support.watches(stream.channel));
            if (!renumbered && lastProgram == served && lastMedia > served) mediaOffset = lastMedia - served;
            // The main preroll counts from zero. After a backup is lost, allow a short recovery
            // window, then resume its real media at the next HLS number instead of freezing forever.
            if (!withoutAds && !playlist.ended && !playlist.segments.isEmpty() && !playlist.segments.get(0).numbered
                    && lastProgram >= 0 && playlist.last() < lastProgram) {
                if (prerollOffset == 0 && (playlist.allowAdHints || stalled(playlist))) {
                    prerollOffset = served + 1 - playlist.last();
                    breaks.add(served + 1);
                }
                for (Playlist.Segment segment : playlist.segments) segment.sequence += prerollOffset;
            } else {
                prerollOffset = 0;
            }
            if (withoutAds && adServed && (playlist.last() > served || returningLive(playlist))) {
                // A new live anchor corrected provisional ad numbers. Keep IVS moving forward without
                // changing the stream's own clock or reusing an HLS number already assigned to an ad.
                long next = Math.min(playlist.last(), Math.max(playlist.lastAd(), served) + 1);
                first = next;
                served = Math.min(served, next - 1);
                mediaOffset = Math.max(mediaOffset, lastMedia + 1 - next);
            }
            // Neither a returning main stream nor another backup can reassign a buffered
            // preview number to a different instant, even if their live edges coincide.
            if (preview != null && withoutAds && !playlist.sameProgram(lastProgram, preview.time)) {
                first = Math.max(first, lastProgram + 1);
                breaks.add(lastProgram + 1);
            }
            long from = Math.max(first, 0);
            // Never change the meaning of an HLS number that already carried the program.
            if (!withoutAds && lastProgram >= from) from = lastProgram + 1;
            // Ads the player already has the stream for (from the second session) are not served again.
            if (withoutAds) from = Math.max(from, playlist.lastAd() + 1);
            // Never hand IVS a 0-segment live playlist (e.g. main still in unnumbered preroll or behind backup's window):
            // IVS treats an empty reload as stream-ended ("The broadcast has ended"). Re-serving the last valid window is RFC-legal.
            if (!playlist.ended && !playlist.hasSegmentsFrom(from) && lastServed != null) return lastServed;
            preview = null;
            renumbered = true;
            if ((size != height || !Master.sameCodec(codec, nextCodec)) && served >= 0) breaks.add(served + 1);
            height = size;
            if (!nextCodec.isEmpty()) codec = nextCodec;
            int epoch = playerAdEpoch(stream.channel);
            if (withoutAds && (adServed || (epoch > 0 && clearedAdEpoch != epoch))) {
                long boundary = served >= 0 ? Math.max(from, served + 1) : from;
                long firstNext = -1;
                long lastLive = -1;
                for (Playlist.Segment segment : playlist.segments) {
                    if (segment.sequence >= boundary) {
                        if (firstNext < 0) firstNext = segment.sequence;
                        lastLive = segment.sequence;
                    }
                }
                if (firstNext >= 0) {
                    adServed = false;
                    if (epoch > 0) clearedAdEpoch = epoch;
                    breaks.add(firstNext);
                    liveCues.add(firstNext);
                    if (served >= 0 && firstNext > boundary && lastLive > firstNext) liveCues.add(lastLive);
                }
            }
            liveCues.headSet(from).clear();
            adWindow = playlist;
            skipped = withoutAds;
            playlist.mediaOffset = mediaOffset;
            String text = playlist.serve(from, breaks, liveCues, withoutAds, foreign);
            if (playlist.hasSegmentsFrom(from)) {
                lastServed = text;
                lastServedAd = playlist.segments.get(playlist.segments.size() - 1).ad();
                // Opting out stops avoidance, but a renumbered player still needs the real boundary.
                if (lastServedAd) adServed = true;
            }
            noteServed(playlist, from);
            return text;
        }

        /** Notes what the player got: the window from [from] on (a later window never starts before it) and its last segment. */
        synchronized void noteServed(Playlist playlist, long from) {
            if (playlist.last() > served && !playlist.ended) {
                advanced = true;
                advancedAt = now();
            }
            if (!playlist.segments.isEmpty()) {
                localPreroll = adServed && lastProgram < 0 && !playlist.segments.get(playlist.segments.size() - 1).numbered;
                lastMedia = Math.max(lastMedia, renumbered ? playlist.last() + mediaOffset
                        : playlist.mediaSequence + playlist.segments.size() - 1);
            }
            for (Playlist.Segment segment : playlist.segments) {
                if (segment.sequence >= from) {
                    first = Math.max(first, segment.sequence);
                    break;
                }
            }
            for (Playlist.Segment segment : playlist.segments) {
                if (segment.numbered && !segment.ad() && segment.sequence >= from) lastProgram = Math.max(lastProgram, segment.sequence);
            }
            served = Math.max(served, playlist.last());
        }
    }

    private StitchedAds() {
    }

    /** Monotonic milliseconds since this class loaded (starts at 1,000,000 so 0 means "never" and arithmetic stays positive). */
    static long now() {
        return 1_000_000L + (System.nanoTime() - ORIGIN_NANOS) / 1_000_000L;
    }

    /**
     * Hook (SkipIf at the entry of IVS's body consumer): a stream's playlist is read here and handed to the
     * player as it should be served; true when it was (IVS then does nothing more with it).
     */
    public static boolean consume(Object consumer, Object callback) {
        Object request;
        String url;
        Rendition rendition;
        boolean master;
        PlaylistProxy.Route route;
        try {
            request = field(consumer, "request");
            route = PlaylistProxy.ROUTED.get(request);
            if (route != null) PlaylistProxy.ROUTED.remove(request);
            url = urlOf(request);
            rendition = route == null ? RENDITIONS.get(url) : null;
            String usher = PlaylistProxy.usherOf(url);
            if (rendition == null && (usher == null || !usher.contains(".m3u8"))) return false;
            boolean on = StitchedAds.on();
            boolean trackSupport = !on && !Guard.failed(FEATURE) && Support.on() && StreamAds.on()
                    && Settings.words(Features.LIST_ADS_SUPPORT_CHANNELS_CHANNELS).length > 0;
            master = rendition == null && (on || trackSupport) && channelOf(usher) != null;
            // Off, a playlist is left to IVS, unless the player already plays another session's numbering.
            if (rendition == null ? !master && route == null : !on && !rendition.renumbered) return false;
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
            return false;
        }
        byte[] body;
        try {
            body = read(field(consumer, "provider"));
        } catch (Throwable failed) {
            fail(request, callback, failed);
            return true;
        }
        byte[] served = body;
        Playlist original = null;
        Rendition pending = null;
        boolean fallback = false;
        try {
            synchronized (lockOf(request)) {
                if (cancelled(request)) return true;
            }
            if (route != null && PlaylistProxy.atOpen() && PlaylistProxy.allowsHost(PlaylistProxy.hostOf(route.url))
                    && !Support.watches(channelOf(url))) {
                PlaylistProxy.ORIGINS.put(route.url, url);
                url = route.url;
                served = bytes(route.body, body);
            }
            if (master) served = opened(url, served);
            else if (rendition != null) {
                String raw = text(body);
                Playlist playlist = Playlist.read(raw);
                boolean playing = rendition.stream.programThrough >= 0;
                pending = new Rendition(rendition.stream, rendition.variant);
                synchronized (rendition) {
                    pending.copyTimeline(rendition);
                }
                String replacement = served(pending, playlist);
                if (replacement == null && !pending.aside && on()) {
                    int limit = playlist.programTail();
                    if (limit < playlist.tail.size() && !Support.watches(rendition.stream.channel)) {
                        int cut = raw.length();
                        for (int i = playlist.tail.size() - 1; i >= limit; i--) {
                            cut = raw.lastIndexOf("\n" + playlist.tail.get(i), cut - 1);
                        }
                        if (cut >= 0) replacement = raw.substring(0, cut + 1);
                    }
                }
                if (replacement != null) served = bytes(replacement, body);
                // A carried ad may have started before the first segment that actually reached IVS.
                // Its timed cue can be late or absent. A repeat of the last good window is not an ad.
                fallback = playing && pending.adServed && !pending.inBreak && !pending.aside
                        && !playlist.ended && !playlist.segments.isEmpty() && playlist.segments.get(playlist.segments.size() - 1).ad()
                        && (replacement == null || pending.lastServedAd);
                original = playlist;
            }
        } catch (IOException | NumberFormatException malformed) {
            Trace.note(FEATURE, "unreadable playlist passed through to the player");
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
        }
        try {
            if (deliver(request, callback, served) && original != null) {
                synchronized (rendition) {
                    // A newer response for this quality can finish during the lookup or the callback.
                    if (pending.lastMedia < rendition.lastMedia ||
                            (pending.lastMedia == rendition.lastMedia && pending.lastProgram < rendition.lastProgram)) return true;
                    // A delayed ad can still extend past that newer picture. Keep the picture's
                    // watermark and account for every additional HLS number IVS just received.
                    pending.lastProgram = Math.max(pending.lastProgram, rendition.lastProgram);
                    Stream stream = rendition.stream;
                    if (original.ended) stream.primary = null;
                    if (pending.advanced) {
                        stream.activeAt = Math.max(stream.activeAt, pending.advancedAt);
                        stream.preview = null;
                        stream.primary = null;
                        if (!pending.inBreak && !pending.adServed && !pending.aside
                                && pending.lastProgram == original.last() && pending.lastProgram >= 0
                                && stream.master.equals(stream.opened) && StitchedAds.on() && !Support.watches(stream.channel)) {
                            String time = original.liveEdgeTime();
                            if (time != null) stream.primary = new Preview(pending, pending.variant, time);
                        }
                    }
                    pending.accepted();
                    rendition.copyTimeline(pending);
                }
                if (!rendition.adServed && rendition.lastProgram > rendition.stream.programThrough) {
                    synchronized (rendition.stream) {
                        rendition.stream.programThrough = Math.max(rendition.stream.programThrough, rendition.lastProgram);
                    }
                }
                if (rendition.stream.firstResponse >= 0) StreamAds.firstMedia(rendition, served == body ? original : null);
                if (fallback) {
                    try {
                        StreamAds.fallback(rendition, original);
                    } catch (Throwable error) {
                        Guard.failed(Features.ADS_COVER, error);
                    }
                }
            }
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
        }
        return true;
    }

    /** The channel a master playlist's [url] is for (Twitch's usher), or null for any other address. */
    static String channelOf(String url) {
        if (url == null) return null;
        URI uri;
        try {
            uri = new URI(url);
        } catch (URISyntaxException notAnAddress) {
            return null;
        }
        String path = uri.getPath();
        if (!"usher.ttvnw.net".equals(uri.getHost()) || path == null || !path.endsWith(".m3u8")) return null;
        int at = path.indexOf("/channel/hls/");
        return at < 0 ? null : path.substring(at + "/channel/hls/".length(), path.length() - ".m3u8".length());
    }

    /** A stream's master playlist came: its renditions are known from now on. It is served as it came. */
    static byte[] opened(String url, byte[] body) throws IOException {
        String usher = PlaylistProxy.usherOf(url);
        String channel = channelOf(usher);
        Master master = url.equals(usher) ? Master.read(text(body)) : Master.fromProxy(text(body), url);
        if (master.variants.isEmpty()) return body;
        Stream stream = new Stream(channel, usher, url);
        String key = channel.toLowerCase(Locale.ROOT);
        Stream previous = STREAMS.get(key);
        boolean recent = previous != null && stream.activeAt - previous.activeAt < HANDOFF_MILLIS;
        // A refresh of the exact same session may update the variant list. Keep the timeline
        // IVS already uses, including the last program number and the time it last advanced.
        if (recent && previous.opened.equals(url)) {
            for (Master.Variant variant : master.variants) {
                Rendition old = RENDITIONS.get(variant.url);
                // A new startSource needs its own first-frame ticket even if RN reused the URL.
                if (old != null && old.stream == previous && (old.renumbered || (stream.opening == null && old.served >= 0))) {
                    stream = previous;
                    break;
                }
            }
        }
        if (recent && stream != previous) {
            synchronized (previous.warming) {
                previous.stopPreparing();
                stream.backup = previous.backup;
                if (previous.opened.equals(url)) {
                    stream.primary = previous.primary;
                    stream.preview = previous.preview;
                    stream.restUntil = previous.restUntil;
                    stream.audioRestUntil = previous.audioRestUntil;
                } else if (url.equals(usher) && !PlaylistProxy.on()) {
                    stream.preview = previous.primary;
                }
                stream.standby = previous.standby;
                stream.deferred.putAll(previous.deferred);
                for (Backup warming : previous.warming) {
                    rememberWarming(stream, warming);
                    stream.refused.add(warming.key);
                }
            }
        }
        STREAMS.put(key, stream);
        for (Master.Variant variant : master.variants) {
            Rendition old = RENDITIONS.get(variant.url);
            if (old == null || old.stream != stream) RENDITIONS.put(variant.url, new Rendition(stream, variant));
        }
        return body;
    }

    /** The text to serve for [playlist] of [rendition], or null to serve it as it came. */
    static String served(Rendition rendition, Playlist playlist) {
        boolean finish = playlist.ended && (rendition.renumbered || rendition.adServed)
                && playlist.hasAd() && on() && !Support.watches(rendition.stream.channel);
        if (finish) {
            playlist.finishProgram();
            if (!rendition.renumbered && !playlist.segments.isEmpty()) {
                rendition.mediaOffset = playlist.mediaSequence - playlist.segments.get(0).sequence;
            }
        }
        boolean trim = finish || (rendition.adServed || playlist.adAfter(rendition.served)
                || (!rendition.renumbered && playlist.correctedAdMedia > rendition.lastMedia)) && rendition.returningLive(playlist)
                && on() && !Support.watches(rendition.stream.channel);
        boolean ads = !playlist.ended && !trim && (playlist.adAfter(rendition.served)
                || ((rendition.inBreak || rendition.adServed) && !playlist.canResume(rendition.first, rendition.served))) && on();
        boolean aside = ads && Support.watches(rendition.stream.channel);
        if (aside && !rendition.aside) {
            synchronized (rendition.stream.warming) {
                rendition.stream.stopPreparing();
            }
            Log.i(Guard.TAG, "stitched ads on " + rendition.stream.channel + ": a channel you support, so they play");
            Trace.note(FEATURE, "ads in the playlist of a channel you support: they play");
        }
        rendition.aside = aside;
        if (ads && !aside) {
            // While the primary is advancing, hand over its last live segments without waiting
            // for a network race. Once on a backup, stay on it unless only the primary advanced.
            boolean primary = !rendition.inBreak && rendition.keepProgram(playlist);
            Ready ready = primary ? null : cleanSession(rendition);
            if (ready == null && Thread.currentThread().isInterrupted()) return null;
            if (primary || (rendition.inBreak && (ready == null || ready.playlist.last() <= rendition.served)
                    && rendition.keepProgram(playlist))) {
                // This is the same HLS window, even if the channel has been live much longer.
                if (!rendition.renumbered) rendition.mediaOffset = rendition.lastMedia - rendition.served;
                if (rendition.inBreak) {
                    synchronized (rendition.stream.warming) {
                        rendition.stream.stopPreparing();
                    }
                    rendition.inBreak = false;
                    rendition.leaveBackup(0);
                }
                return rendition.serve(playlist, rendition.variant.height, rendition.variant.codec, false, true);
            }
            if (ready != null) {
                String type = ready.backup == null ? "preview" : ready.backup.type;
                if (!rendition.inBreak) {
                    rendition.inBreak = true;
                    Log.i(Guard.TAG, "stitched ads on " + rendition.stream.channel + ": playing its " + type + " session (" + ready.variant.height + "p) until they end");
                    Trace.note(FEATURE, "ads in the playlist: playing the " + type + " session (" + ready.variant.height + "p) until they end");
                } else if (ready.variant.height > rendition.height) {
                    Log.i(Guard.TAG, "stitched ads on " + rendition.stream.channel + ": upgraded backup to " + type + " (" + ready.variant.height + "p) mid-break");
                    Trace.note(FEATURE, "upgraded the second session to " + type + " (" + ready.variant.height + "p) mid-break");
                }
                if (ready.backup != null && ready.playlist.programTail() < ready.playlist.tail.size()) {
                    prepareNext(rendition.stream, ready.backup, rendition.variant);
                }
                String body = rendition.serve(ready.playlist, ready.variant.height, ready.variant.codec, true);
                if (ready.backup == null) rendition.preview = new Preview(rendition, ready.variant, ready.playlist.liveEdgeTime());
                return body;
            }
            rendition.noteAdServed(true);
        } else if (!ads) {
            // Another quality may still be polling the live window from before this break.
            boolean returning = rendition.inBreak || rendition.adServed;
            if (returning) {
                rendition.stream.refused.clear();
                rendition.stream.restUntil = 0;
                rendition.stream.audioRestUntil = 0;
            }
            synchronized (rendition.stream.warming) {
                if (returning) {
                    rendition.stream.stopPreparing();
                    rendition.stream.standby = null;
                    rendition.stream.deferred.clear();
                }
                rendition.stream.warming.removeIf(b -> PROXY_TYPE.equals(b.type) ? !keepProxyBackup(b) : returning);
                for (Backup warming : rendition.stream.warming) rendition.stream.refused.add(warming.key);
            }
            Backup open = rendition.stream.backup;
            Master.Variant like = !returning || open == null ? null : open.master.like(rendition.variant);
            if (like != null && like.height < rendition.variant.height) rendition.stream.retire(open);
            if (open != null && !keepProxyBackup(open)) rendition.stream.retire(open);
        }
        if (trim && !rendition.inBreak && !rendition.adServed && rendition.served >= 0) rendition.leaveBackup(playlist.lastAd() + 1);
        if (rendition.inBreak) {
            rendition.inBreak = false;
            rendition.leaveBackup(trim ? playlist.lastAd() + 1 : 0);
            if (ads) {
                Log.i(Guard.TAG, "stitched ads on " + rendition.stream.channel + ": backup lost, back to its own session");
            } else {
                Log.i(Guard.TAG, "stitched ads on " + rendition.stream.channel + " ended: back to its own session");
            }
        }
        if (rendition.renumbered || trim) return rendition.serve(playlist, rendition.variant.height, rendition.variant.codec, false, trim);
        if (ads) rendition.adWindow = playlist;
        if (!ads) rendition.noteAdServed(false);
        rendition.noteServed(playlist, 0);
        return null;
    }

    /** Whether a break is being avoided now: a playlist was served from another session in the last [AVOIDING_MILLIS]. */
    static boolean avoiding() {
        long at = avoidedAt;
        return at > 0 && now() - at < AVOIDING_MILLIS;
    }

    /** Whether a break of [channel]'s (a user name, any case) is being avoided now. */
    static boolean avoiding(String channel) {
        Long at = channel == null ? null : AVOIDED_ON.get(channel.toLowerCase(Locale.ROOT));
        return at != null && now() - at < AVOIDING_MILLIS;
    }

    /** Notes that a break of [channel]'s (null when unknown) was avoided [at]; the channels long done are let go. */
    static void avoided(String channel, long at) {
        avoidedAt = at;
        if (channel == null) return;
        synchronized (AVOIDED_ON) {
            AVOIDED_ON.values().removeIf(then -> at - then >= AVOIDING_MILLIS);
            AVOIDED_ON.put(channel.toLowerCase(Locale.ROOT), at);
        }
    }

    /**
     * An ad-free media playlist from [rendition]'s open second session (upgrading mid-break if a higher-resolution
     * warming session finished its cold preroll), a warming session, or a newly raced session across [BACKUP_TYPES]
     * and ordered [PlaylistProxy] candidates.
     */
    static Ready cleanSession(Rendition rendition) {
        if (Thread.currentThread().isInterrupted()) return null;
        long until = now() + openMillis;
        Stream stream = rendition.stream;
        // A preview belongs only to this quality. Never publish its URL as a channel-wide
        // backup, copy it into the next master or put it in the general retry pool.
        Preview preview = rendition.served < 0 ? stream.preview : rendition.preview;
        if (preview != null && !PlaylistProxy.on() && now() - preview.at < STALL_MILLIS
                && !preview.variant.url.equals(rendition.variant.url) && preview.variant.height == rendition.variant.height
                && preview.variant.audioOnly() == rendition.variant.audioOnly()
                && Master.sameCodec(preview.variant.codec, rendition.variant.codec)
                && PlaylistProxy.variantUrl(preview.variant.url, null) != null) {
            try {
                Playlist live = Playlist.read(fetchText(preview.variant.url, null, MOST, Math.min(until, now() + UPGRADE_MILLIS)));
                if (live.sameProgram(preview.number, preview.time) && live.cleanReload(preview.number)
                        && live.liveEdgeTime() != null) {
                    return new Ready(null, preview.variant, live);
                }
            } catch (IOException | RuntimeException unavailable) {
                if (Thread.currentThread().isInterrupted()) return null;
            }
        }
        Backup open = stream.backup;
        boolean checkedWarming = false;
        Backup retry = null;
        Backup lower = null;
        for (int attempt = 0; open != null && attempt < 2; attempt++) {
            if (!keepProxyBackup(open)) {
                open = stream.retire(open);
                continue;
            }
            Master.Variant like = open.master.like(rendition.variant);
            // Audio-only polls can overlap the video player's last and next refresh.
            // A missing audio track says nothing about the health of its live video.
            if (like == null && rendition.variant.audioOnly()) break;
            if (like != null && like.height < rendition.variant.height && !stream.warming.isEmpty()) {
                long upgradeUntil = Math.min(until, now() + UPGRADE_MILLIS);
                Ready upgraded = promoteWarming(stream, rendition, upgradeUntil, like.height);
                if (upgraded != null) return upgraded;
                if (Thread.currentThread().isInterrupted()) return null;
                checkedWarming = now() < upgradeUntil;
            }
            Playlist other = null;
            if (like != null) {
                try {
                    other = Playlist.read(fetchText(like.url, null, MOST, until, open.type));
                } catch (IOException | RuntimeException ignored) {
                    if (Thread.currentThread().isInterrupted()) return null;
                }
            }
            if (other != null && (rendition.adServed ? rendition.canSwitchTo(other)
                    : !rendition.stalled(other) && other.cleanReload(Math.max(rendition.first, rendition.served)))) {
                return new Ready(open, like, other);
            }
            if (other != null && rendition.inBreak && rendition.keepProgram(other)) {
                // The first warning can be a complete ad pod following the last live segment.
                // keepProgram removed it, so the prefetch check in served() cannot see it.
                prepareNext(stream, open, rendition.variant);
                return new Ready(open, like, other);
            }
            Backup newer;
            synchronized (stream.warming) {
                Backup next = stream.backup == open ? stream.prepared() : null;
                if (next != null) {
                    Master.Variant match = next.master.like(rendition.variant);
                    if (match != null && match.height < rendition.variant.height) lower = next;
                    else stream.standby = next;
                }
                newer = stream.retire(open);
            }
            if (other != null && newer == null) {
                stream.refused.add(open.key);
                if (!other.ended && !other.segments.isEmpty() && (other.hasAd() || !rendition.stalled(other))) retry = open;
                Trace.note(FEATURE, "the " + open.type + " session has no current live picture; the next type is tried");
            }
            open = newer;
        }
        if (!checkedWarming) {
            Ready warmed = promoteWarming(stream, rendition, until, -1);
            if (warmed != null) return warmed;
        }
        // Let an ad or stale window clear on the next poll, without fetching the same playlist twice now.
        if (retry != null) rememberWarming(stream, retry);
        if (now() >= until || Thread.currentThread().isInterrupted()) return null;
        List<String> proxyMasters = unrefusedProxies(stream);
        boolean audio = rendition.variant.audioOnly();
        long retryAt = rendition.retryAt();
        if (now() < retryAt && proxyMasters.isEmpty()) return null;
        if (retryAt > 0 && now() >= retryAt) {
            synchronized (stream.warming) {
                stream.refused.clear();
                for (Backup warming : stream.warming) stream.refused.add(warming.key);
            }
            if (audio) stream.audioRestUntil = 0;
            else stream.restUntil = 0;
            proxyMasters = unrefusedProxies(stream);
        }
        int refusedBefore = stream.refused.size();
        boolean[] skipped = new boolean[1];
        boolean customProxy = !proxyMasters.isEmpty() && PlaylistProxy.customPicked();
        boolean proxyExhausted = false;
        if (customProxy) {
            Ready proxied = tryProxies(stream, rendition, proxyMasters, until, skipped);
            if (proxied != null) return proxied;
            proxyExhausted = now() >= until;
        }
        String racedPrimaryProxy = !proxyMasters.isEmpty() && !customProxy ? proxyMasters.get(0) : null;
        List<String> full = orderedTypes(stream, 0, FULL_PICTURE_TYPES);
        // An open, slightly lagging master is already being polled. A dead URL, in
        // contrast, has just left the pool and can be opened again on this refresh.
        synchronized (stream.warming) {
            for (Backup held : stream.warming) full.remove(held.type);
        }
        if (lower != null) full.remove(lower.type);
        long fullUntil = lower == null ? until : Math.min(until, now() + UPGRADE_MILLIS);
        // On direct starts the smaller pictures can use spare workers while a slow full-quality
        // request finishes. Keep a single deadline and cancel only after we have a playable picture.
        boolean together = lower == null && rendition.served < 0 && !rendition.variant.audioOnly() && !PlaylistProxy.on();
        int smallFrom = together ? full.size() : -1;
        if (together) full.addAll(orderedTypes(stream, FULL_PICTURE_TYPES, BACKUP_TYPES.length));
        Ready direct = tryCandidates(stream, rendition, full, racedPrimaryProxy, fullUntil, skipped, smallFrom);
        if (direct != null) return direct;
        if (lower != null) {
            rememberWarming(stream, lower);
            Ready bridge = pollWarmingFifo(stream, rendition, Collections.singletonList(lower), until,
                    Long.MAX_VALUE, Thread.currentThread());
            if (bridge != null) return bridge;
            // An expired advance URL should not bar this profile from getting a fresh one.
            if (!stream.warming.contains(lower) && !stream.refused.contains(lower.key)) {
                Ready fresh = tryCandidates(stream, rendition, Collections.singletonList(lower.type), null, until, skipped, -1);
                if (fresh != null) return fresh;
            }
        }
        if (racedPrimaryProxy != null) {
            proxyMasters = unrefusedProxies(stream);
            if (proxyMasters.isEmpty()) proxyExhausted = now() >= until;
        }
        if (!proxyMasters.isEmpty() && !customProxy) {
            Ready proxied = tryProxies(stream, rendition, proxyMasters, until, skipped);
            if (proxied != null) return proxied;
            proxyExhausted = now() >= until;
        }
        if (!together) {
            List<String> small = orderedTypes(stream, FULL_PICTURE_TYPES, BACKUP_TYPES.length);
            Ready fallback = tryCandidates(stream, rendition, small, null, until, skipped, -1);
            if (fallback != null) return fallback;
        }
        // A slow search can span the first program segment. Recheck at most one announced transition
        // inside the original budget. A speculative prefetch URI alone is never served as video.
        Backup near = null;
        synchronized (stream.warming) {
            List<Backup> checked = new ArrayList<>(stream.warming);
            checked.addAll(stream.deferred.values());
            for (Backup candidate : checked) {
                if (candidate.returnHintAt >= until - openMillis && now() - candidate.returnHintAt >= HEDGE_MILLIS
                        && !PROXY_TYPE.equals(candidate.type) && candidate.master.like(rendition.variant) != null) {
                    near = candidate;
                    break;
                }
            }
        }
        if (near != null && now() < until) {
            Ready back = pollWarmingFifo(stream, rendition, Collections.singletonList(near),
                    Math.min(until, now() + HEDGE_MILLIS), Long.MAX_VALUE, Thread.currentThread());
            if (back != null) return back;
        }
        if (Thread.currentThread().isInterrupted()) return null;
        // Another quality can promote a session and empty the polling list while we are
        // still looking. Decide whether to rest under the same lock as that promotion.
        Backup arrived;
        synchronized (stream.warming) {
            arrived = stream.backup;
            if (arrived == null || arrived.master.like(rendition.variant) == null) {
                if (skipped[0] && (proxyExhausted || stream.refused.size() > refusedBefore)) return null;
                if (audio) stream.audioRestUntil = now() + REST_MILLIS;
                else stream.restUntil = now() + REST_MILLIS;
                arrived = null;
            }
        }
        if (arrived != null) return checkShared(rendition, arrived, until);
        Log.i(Guard.TAG, "stitched ads on " + stream.channel + ": no session without ads could be opened, so they play");
        Trace.note(FEATURE, "no session without ads could be opened, so the ads play");
        return null;
    }

    /** An overlapping quality found a session. Its media and timeline still belong to that quality. */
    private static Ready checkShared(Rendition rendition, Backup session, long until) {
        Master.Variant like = session.master.like(rendition.variant);
        if (like == null || now() >= until || !keepProxyBackup(session)) return null;
        try {
            Playlist media = Playlist.read(fetchText(like.url, null, MOST, until, session.type));
            if (rendition.canSwitchTo(media)) return new Ready(session, like, media);
        } catch (IOException | RuntimeException unavailable) {
            // A failed read here must not retire the other quality's working session.
        }
        return null;
    }

    /** The active backup can announce its own ad two refreshes before losing the program.
     * Open just the next direct master then. Its media is checked afresh only if we actually switch. */
    private static void prepareNext(Stream stream, Backup open, Master.Variant wanted) {
        synchronized (stream.warming) {
            if (stream.backup != open || stream.preparing != null || stream.standby != null
                    || !stream.warming.isEmpty() || PROXY_TYPE.equals(open.type) || PlaylistProxy.on()) return;
            List<String> types = orderedTypes(stream, 0, FULL_PICTURE_TYPES);
            types.remove(open.type);
            if (types.isEmpty()) return;
            String type = types.get(0);
            long until = now() + Math.min(openMillis, TIMEOUT_MILLIS);
            try {
                stream.preparing = POOL.submit(() -> {
                    if (!on() || Support.watches(stream.channel)) return null;
                    String[] ticket = token(stream.channel, type, until);
                    if (Thread.currentThread().isInterrupted() || !on() || Support.watches(stream.channel)) return null;
                    Master master = Master.read(fetchText(backupMaster(stream.master, ticket), null, MOST, until, type));
                    Master.Variant like = master.like(wanted);
                    return like != null ? new Backup(type, master) : null;
                });
            } catch (RejectedExecutionException busy) {
                // Never hold the player's current picture waiting for a free worker.
            }
        }
    }

    /** Unrefused direct backup types in [from, to), promoting the recent clean full-picture winner to #1 when still fresh. */
    static List<String> orderedTypes(Stream stream, int from, int to) {
        List<String> list = new ArrayList<>(to - from);
        String winner = lastWinnerType;
        if (winner != null && now() - lastWinnerAt < WINNER_MILLIS && !stream.refused.contains(winner)) {
            for (int i = from; i < to; i++) {
                if (BACKUP_TYPES[i].equals(winner)) {
                    list.add(winner);
                    break;
                }
            }
        }
        for (int i = from; i < to; i++) {
            String type = BACKUP_TYPES[i];
            if (!stream.refused.contains(type) && !list.contains(type)) list.add(type);
        }
        return list;
    }

    static boolean isFullPictureType(String type) {
        for (int i = 0; i < FULL_PICTURE_TYPES; i++) if (BACKUP_TYPES[i].equals(type)) return true;
        return false;
    }

    /** Commits the winning [ready] session onto [stream] while retaining higher-resolution warming sessions when on a low-res bridge. */
    static Ready activateBackup(Stream stream, Rendition rendition, Ready ready) {
        if (ready == null) return null;
        synchronized (stream.warming) {
            stream.refused.remove(ready.backup.key);
            stream.restUntil = 0;
            stream.audioRestUntil = 0;
            // A late result can serve this request without replacing a better shared session.
            Backup active = stream.backup;
            if (active != null && active != ready.backup
                    && !PROXY_TYPE.equals(active.type) && !PROXY_TYPE.equals(ready.backup.type)) {
                Master.Variant current = active.master.like(rendition.variant);
                if (current != null && current.height >= ready.variant.height) return ready;
            }
            if (isFullPictureType(ready.backup.type)) {
                lastWinnerType = ready.backup.type;
                lastWinnerAt = now();
            }
            stream.stopPreparing();
            stream.backup = ready.backup;
            stream.deferred.clear();
            if (ready.variant.height >= rendition.variant.height) {
                for (Backup other : stream.warming) {
                    if (other.key.equals(ready.backup.key) || PROXY_TYPE.equals(other.type)) continue;
                    Master.Variant like = other.master.like(rendition.variant);
                    if (like != null && like.height >= ready.variant.height) {
                        stream.standby = other;
                        break;
                    }
                }
                stream.warming.clear();
            } else {
                stream.warming.removeIf(candidate -> {
                    Master.Variant like = candidate.master.like(rendition.variant);
                    return like == null || like.height <= ready.variant.height;
                });
            }
        }
        return ready;
    }

    /** Adds [candidate] to [stream]'s bounded warming pool (deduped by key; proxies kept FIFO ahead of direct sessions). */
    static void rememberWarming(Stream stream, Backup candidate) {
        synchronized (stream.warming) {
            for (Backup existing : stream.warming) {
                if (existing.key.equals(candidate.key)) return;
            }
            if (PROXY_TYPE.equals(candidate.type)) {
                int proxies = 0;
                while (proxies < stream.warming.size() && PROXY_TYPE.equals(stream.warming.get(proxies).type)) proxies++;
                if (proxies >= MAX_WARMING) return;
                stream.warming.add(proxies, candidate);
                if (stream.warming.size() > MAX_WARMING) stream.warming.remove(stream.warming.size() - 1);
            } else if (stream.warming.size() < MAX_WARMING) {
                stream.warming.add(candidate);
            } else if (Arrays.asList(BACKUP_TYPES).contains(candidate.type)) {
                stream.deferred.put(candidate.type, candidate);
            }
        }
    }

    static boolean keepProxyBackup(Backup backup) {
        return !PROXY_TYPE.equals(backup.type)
                || PlaylistProxy.allowsHost(backup.key.substring(PROXY_TYPE.length() + 1));
    }

    /** Polls warming sessions above [minHeight] (-1 accepts audio_only too) within [warmUntil] (custom proxies FIFO, others in parallel). */
    private static Ready promoteWarming(Stream stream, Rendition rendition, long warmUntil, int minHeight) {
        List<Backup> proxies = new ArrayList<>();
        List<Backup> direct = new ArrayList<>();
        synchronized (stream.warming) {
            // Keep the first full-quality candidate hot. Rotate two of the remaining slots
            // while resting, without issuing extra polls or restarting a short preroll.
            long retryAt = rendition.retryAt();
            if (minHeight < 0 && now() < retryAt && !stream.deferred.isEmpty() && !PlaylistProxy.on()) {
                int rotate = Math.min(2, stream.deferred.size());
                for (int i = 0; i < rotate; i++) {
                    Backup next = stream.deferred.remove(stream.deferred.keySet().iterator().next());
                    if (stream.warming.size() == MAX_WARMING) {
                        Backup old = stream.warming.remove(1);
                        stream.deferred.put(old.key, old);
                    }
                    stream.warming.add(next);
                }
            }
            Iterator<Backup> it = stream.warming.iterator();
            while (it.hasNext()) {
                Backup candidate = it.next();
                if (!keepProxyBackup(candidate)) {
                    it.remove();
                    stream.refused.remove(candidate.key);
                    continue;
                }
                Master.Variant like = candidate.master.like(rendition.variant);
                if (like == null) {
                    if (rendition.variant.audioOnly()) continue;
                    it.remove();
                    if (PROXY_TYPE.equals(candidate.type)) stream.refused.remove(candidate.key);
                } else if (like.height > minHeight) {
                    (PROXY_TYPE.equals(candidate.type) ? proxies : direct).add(candidate);
                }
            }
            if (proxies.isEmpty() && direct.isEmpty()) return null;
        }
        long minBudget = minHeight < 0 ? Math.max(1L, (warmUntil - now()) / 2) : Long.MAX_VALUE;
        Thread caller = Thread.currentThread();
        if (!proxies.isEmpty()) {
            Ready proxied = PlaylistProxy.customPicked()
                    ? pollWarmingFifo(stream, rendition, proxies, warmUntil, minBudget, caller)
                    : pollWarmingGroup(stream, rendition, proxies, warmUntil, minBudget, caller);
            if (proxied != null) return proxied;
        }
        if (direct.isEmpty()) return null;
        return pollWarmingGroup(stream, rendition, direct, warmUntil, minBudget, caller);
    }

    private static Ready pollWarmingFifo(Stream stream, Rendition rendition, List<Backup> proxies, long warmUntil, long minBudget, Thread caller) {
        AtomicBoolean neverWon = new AtomicBoolean();
        for (Backup warming : proxies) {
            if (now() >= warmUntil || caller.isInterrupted()) break;
            Master.Variant like = warming.master.like(rendition.variant);
            Playlist other = fetchWarming(stream, warming, like.url, warmUntil, minBudget, caller, neverWon);
            if (other != null && rendition.canSwitchTo(other)) {
                return activateBackup(stream, rendition, new Ready(warming, like, other));
            }
        }
        return null;
    }

    private static Ready pollWarmingGroup(Stream stream, Rendition rendition, List<Backup> group, long warmUntil, long minBudget, Thread caller) {
        AtomicBoolean won = new AtomicBoolean();
        Ready promoted;
        try {
            promoted = race(group, warmUntil, 0L, new boolean[1], warming -> {
                Master.Variant like = warming.master.like(rendition.variant);
                Playlist other = fetchWarming(stream, warming, like.url, warmUntil, minBudget, caller, won);
                if (other == null) return null;
                long retryAt = rendition.retryAt();
                if (other.lastAd() != other.last() && other.last() < rendition.served && !rendition.canSwitchTo(other)
                        && retryAt > 0 && now() >= retryAt) {
                    stream.warming.remove(warming);
                    return null;
                }
                synchronized (won) {
                    if (!rendition.canSwitchTo(other) || !won.compareAndSet(false, true)) return null;
                    return new Ready(warming, like, other);
                }
            });
        } finally {
            if (caller.isInterrupted()) {
                synchronized (won) {
                    won.set(true);
                }
            }
        }
        return activateBackup(stream, rendition, promoted);
    }

    private static Ready tryCandidates(Stream stream, Rendition rendition, List<String> directTypes,
            String primaryProxy, long until, boolean[] skipped, int smallFrom) {
        List<String> candidates;
        if (primaryProxy == null) {
            candidates = directTypes;
        } else {
            candidates = new ArrayList<>(directTypes.size() + 1);
            if (directTypes.isEmpty()) {
                candidates.add(PROXY_CANDIDATE_PREFIX + primaryProxy);
            } else {
                candidates.add(directTypes.get(0));
                candidates.add(PROXY_CANDIDATE_PREFIX + primaryProxy);
                for (int i = 1; i < directTypes.size(); i++) candidates.add(directTypes.get(i));
            }
        }
        AtomicBoolean won = new AtomicBoolean();
        Ready ready;
        try {
            ready = race(candidates, until, HEDGE_MILLIS, skipped, smallFrom, candidate ->
                    candidate.startsWith(PROXY_CANDIDATE_PREFIX)
                            ? proxySession(stream, rendition, candidate.substring(PROXY_CANDIDATE_PREFIX.length()), until, won)
                            : openDirect(stream, rendition, candidate, until, won));
        } finally {
            synchronized (won) {
                won.set(true);
            }
        }
        return activateBackup(stream, rendition, ready);
    }

    static Ready openDirect(Stream stream, Rendition rendition, String type, long until, AtomicBoolean won) {
        CompletableFuture<Master> opening = new CompletableFuture<>();
        try {
            if (won.get() || Thread.currentThread().isInterrupted()) return null;
            Backup waiting;
            Backup known;
            synchronized (stream.warming) {
                known = stream.backup;
                if (known == null || !known.type.equals(type)) {
                    known = null;
                    for (Backup held : stream.warming) if (held.type.equals(type)) known = held;
                }
                waiting = stream.deferred.get(type);
            }
            if (known != null) {
                Ready ready = checkShared(rendition, known, until);
                return ready != null && won.compareAndSet(false, true) ? ready : null;
            }
            if (waiting != null) {
                Master.Variant match = waiting.master.like(rendition.variant);
                if (match != null) {
                    Playlist window = fetchWarming(stream, waiting, match.url, until, Long.MAX_VALUE, Thread.currentThread(), won);
                    if (window != null && rendition.canSwitchTo(window) && won.compareAndSet(false, true)) {
                        return new Ready(waiting, match, window);
                    }
                    if (window != null && window.lastAd() == window.last()) return null;
                } else if (rendition.variant.audioOnly()) {
                    return null;
                }
                if (won.get() || Thread.currentThread().isInterrupted() || now() >= until) return null;
                synchronized (stream.warming) {
                    stream.deferred.remove(type, waiting);
                }
            }
            // IVS can request another quality before the first media response. Only the ticket
            // and master are common. Each quality still checks its own media and timeline.
            Master master;
            do {
                if (won.get() || Thread.currentThread().isInterrupted() || now() >= until) return null;
                CompletableFuture<Master> existing = stream.openingMasters.putIfAbsent(type, opening);
                if (existing == null) {
                    String[] accessToken = token(stream.channel, type, until);
                    if (won.get() || Thread.currentThread().isInterrupted()) return null;
                    master = Master.read(fetchText(backupMaster(stream.master, accessToken), null, MOST, until, type));
                    opening.complete(master);
                } else {
                    master = existing.get(Math.max(0L, until - now()), TimeUnit.MILLISECONDS);
                    // Only cancellation permits a takeover. The next owner must register too.
                    if (master == null) stream.openingMasters.remove(type, existing);
                }
            } while (master == null);
            Master.Variant like = master.like(rendition.variant);
            if (like == null || won.get() || Thread.currentThread().isInterrupted()) return null;
            Playlist other = Playlist.read(fetchText(like.url, null, MOST, until, type));
            synchronized (won) {
                if (won.get()) return null;
                if (!rendition.canSwitchTo(other)) {
                    stream.refused.add(type);
                    if (!other.ended && !other.segments.isEmpty()) rememberWarming(stream, new Backup(type, master).observed(other));
                    Trace.note(FEATURE, "the " + type + " session has no fresh live picture; the next type is tried");
                    return null;
                }
                won.set(true);
                return new Ready(new Backup(type, master), like, other);
            }
        } catch (InterruptedException stopped) {
            Thread.currentThread().interrupt();
            return null;
        } catch (Exception failed) {
            // A sibling winning this race does not invalidate a denial for the other qualities.
            // Only an interrupted request leaves the outcome unknown.
            if (!Thread.currentThread().isInterrupted()) opening.completeExceptionally(failed);
            return null;
        } finally {
            stream.openingMasters.remove(type, opening);
            opening.complete(null); // A cancelled opener must not strand other qualities.
        }
    }

    /** Tries [proxyMasters] sequentially in exact configured/preset order so secondary proxies are never contacted unnecessarily. */
    private static Ready tryProxies(Stream stream, Rendition rendition, List<String> proxyMasters, long proxyUntil, boolean[] skipped) {
        for (String proxyMaster : proxyMasters) {
            if (now() >= proxyUntil || Thread.currentThread().isInterrupted()) {
                skipped[0] = true;
                break;
            }
            Ready proxied = proxySession(stream, rendition, proxyMaster, proxyUntil);
            if (proxied != null) return activateBackup(stream, rendition, proxied);
        }
        if (now() >= proxyUntil || Thread.currentThread().isInterrupted()) skipped[0] = true;
        return null;
    }

    /**
     * Races [candidates] within [until] across up to [WORKERS] hedged parallel lanes (a single candidate runs directly;
     * with multiple candidates, lane #0 starts immediately and additional lanes join after [hedge] ms or an early miss).
     */
    static <T> Ready race(List<T> candidates, long until, long hedge, boolean[] skipped, Function<T, Ready> opener) {
        return race(candidates, until, hedge, skipped, -1, opener);
    }

    private static <T> Ready race(List<T> candidates, long until, long hedge, boolean[] skipped,
            int smallFrom, Function<T, Ready> opener) {
        if (candidates.isEmpty()) return null;
        if (now() >= until) {
            skipped[0] = true;
            return null;
        }
        if (candidates.size() == 1) {
            Ready one = opener.apply(candidates.get(0));
            if (one == null && (now() >= until || Thread.currentThread().isInterrupted())) skipped[0] = true;
            return one;
        }
        ExecutorCompletionService<Ready> service = new ExecutorCompletionService<>(POOL);
        List<Future<Ready>> futures = new ArrayList<>(candidates.size());
        int next = 0;
        int active = 0;
        long hedgeAt = 0;
        long start = now();
        long smallAt = start + Math.min(TIMEOUT_MILLIS, (until - start) * 2 / 3);
        try {
            while (active > 0 || next < candidates.size()) {
                if (now() >= until || Thread.currentThread().isInterrupted()) {
                    skipped[0] = true;
                    return null;
                }
                while (next < candidates.size() && active < WORKERS && now() >= hedgeAt) {
                    if (next == smallFrom && active > 0 && now() < smallAt) {
                        hedgeAt = smallAt;
                        break;
                    }
                    int index = next;
                    try {
                        futures.add(service.submit(() -> opener.apply(candidates.get(index))));
                        next++;
                        if ((index == 0 || (index == smallFrom && active == 0)) && hedge > 0)
                            hedgeAt = Math.min(until, now() + hedge);
                        active++;
                    } catch (RejectedExecutionException saturated) {
                        if (active > 0) {
                            hedgeAt = until;
                            break;
                        }
                        Ready inline = opener.apply(candidates.get(next++));
                        if (inline != null) return inline;
                        break;
                    }
                }
                if (active == 0) continue;
                long waitUntil = (next < candidates.size() && active < WORKERS) ? hedgeAt : until;
                Future<Ready> done = service.poll(Math.max(0L, waitUntil - now()), TimeUnit.MILLISECONDS);
                if (done != null) {
                    active--;
                    Ready ready = done.get();
                    if (ready != null) return ready;
                    hedgeAt = 0;
                }
            }
            if (now() >= until || Thread.currentThread().isInterrupted()) skipped[0] = true;
            return null;
        } catch (InterruptedException woken) {
            Thread.currentThread().interrupt();
            skipped[0] = true;
            return null;
        } catch (ExecutionException failed) {
            Throwable cause = failed.getCause();
            if (cause instanceof Error) throw (Error) cause;
            throw (RuntimeException) cause;
        } finally {
            for (Future<Ready> future : futures) future.cancel(true);
        }
    }

    static List<String> unrefusedProxies(Stream stream) {
        List<String> list = new ArrayList<>();
        for (String candidate : PlaylistProxy.forBreakCandidates(stream.master, stream.opened)) {
            if (!stream.refused.contains(proxyKey(candidate))) list.add(candidate);
        }
        return list;
    }

    static String proxyKey(String proxyMaster) {
        return PROXY_TYPE + ":" + PlaylistProxy.hostOf(proxyMaster);
    }

    /** Opens an ad-free backup session from [proxyMaster], or null. */
    static Ready proxySession(Stream stream, Rendition rendition, String proxyMaster, long until) {
        return proxySession(stream, rendition, proxyMaster, until, new AtomicBoolean());
    }

    static Ready proxySession(Stream stream, Rendition rendition, String proxyMaster, long until, AtomicBoolean won) {
        if (won.get() || Thread.currentThread().isInterrupted()) return null;
        String key = proxyKey(proxyMaster);
        long hopBudget = until - now();
        long fairBudget = Math.min(openMillis, (long) TIMEOUT_MILLIS) / 2;
        String masterText;
        try {
            masterText = fetchText(proxyMaster, null, MOST, until);
        } catch (Exception unreachable) {
            boolean starved = (unreachable instanceof InterruptedIOException || hopBudget <= 0) && now() >= until && hopBudget < fairBudget;
            if (Thread.currentThread().isInterrupted() || starved || !refuseIfActive(stream, key, won, null)) return null;
            if (!(unreachable instanceof java.io.FileNotFoundException)) PlaylistProxy.note(proxyMaster, false, now());
            return null;
        }
        long afterMaster = now();
        if (won.get() || Thread.currentThread().isInterrupted()) return null;
        long mediaBudget = until - afterMaster;
        Master master = null;
        try {
            master = Master.fromProxy(masterText, proxyMaster);
            Master.Variant like = master.like(rendition.variant);
            if (like == null) {
                refuseIfActive(stream, key, won, null);
                return null;
            }
            Playlist other = Playlist.read(fetchText(like.url, null, MOST, until));
            synchronized (won) {
                if (won.get() || Thread.currentThread().isInterrupted()) return null;
                if (rendition.canSwitchTo(other)) {
                    PlaylistProxy.note(proxyMaster, true, afterMaster);
                    won.set(true);
                    return new Ready(new Backup(PROXY_TYPE, key, master), like, other);
                }
                stream.refused.add(key);
                if (!other.ended && !other.segments.isEmpty()) rememberWarming(stream, new Backup(PROXY_TYPE, key, master));
                Trace.note(FEATURE, "the proxy session brings ads too");
            }
        } catch (Exception failed) {
            boolean warm = master != null && !Thread.currentThread().isInterrupted()
                    && (failed instanceof InterruptedIOException || mediaBudget <= 0) && now() >= until && mediaBudget < TIMEOUT_MILLIS;
            refuseIfActive(stream, key, won, warm ? new Backup(PROXY_TYPE, key, master) : null);
        }
        return null;
    }

    private static boolean refuseIfActive(Stream stream, String key, AtomicBoolean won, Backup warming) {
        synchronized (won) {
            if (won.get()) return false;
            stream.refused.add(key);
            if (warming != null) rememberWarming(stream, warming);
            return true;
        }
    }

    /** A media playlist of a warming candidate session within [until], preserving its headers and evicting broken or twice-timed-out sessions. */
    static Playlist fetchWarming(Stream stream, Backup warming, String url, long until, long minBudget, Thread caller, AtomicBoolean won) {
        if (won.get() || caller.isInterrupted() || Thread.currentThread().isInterrupted()) return null;
        long budget = until - now();
        try {
            Playlist playlist = Playlist.read(fetchText(url, null, MOST, until, warming.type));
            if (playlist.ended || playlist.segments.isEmpty()) throw new IOException("no live playlist");
            if (playlist.lastAd() == playlist.last()) stream.refused.add(warming.key);
            warming.observed(playlist);
            warming.timeouts.set(0);
            return playlist;
        } catch (IOException | RuntimeException failed) {
            if (caller.isInterrupted()) return null;
            boolean timedOut = failed instanceof InterruptedIOException || now() >= until;
            synchronized (won) {
                if (!won.get() && (!timedOut || (budget >= minBudget && warming.timeouts.incrementAndGet() >= 2))) {
                    synchronized (stream.warming) {
                        stream.warming.remove(warming);
                        stream.deferred.remove(warming.key, warming);
                    }
                    if (PROXY_TYPE.equals(warming.type)) stream.refused.remove(warming.key);
                }
            }
            return null;
        }
    }

    /** Platform for each direct profile. The two picture-by-picture clients can get different playlists. */
    static String platformFor(String profile) {
        if ("site-ios".equals(profile)) return "ios";
        if ("site-ps5".equals(profile)) return "ps5";
        return "mobile_feed".equals(profile) || "autoplay".equals(profile) || "picture-by-picture-android".equals(profile)
                ? "android" : "web";
    }

    /** Twitch GQL playerType sent for [profile] (site-ios / site-ps5 both send "site"). */
    static String playerTypeOf(String profile) {
        if ("picture-by-picture-android".equals(profile)) return "picture-by-picture";
        return "site-ios".equals(profile) || "site-ps5".equals(profile) ? "site" : profile;
    }

    /** A playback token for [channel] as [type], asked for without the account by [until]: its value and signature. */
    static String[] token(String channel, String type, long until) throws IOException, org.json.JSONException {
        String platform = platformFor(type);
        String playerType = playerTypeOf(type);
        String query = "query { streamPlaybackAccessToken(channelName: " + org.json.JSONObject.quote(channel)
                + ", params: {platform: " + org.json.JSONObject.quote(platform)
                + ", playerBackend: \"mediaplayer\", playerType: " + org.json.JSONObject.quote(playerType) + "}) { signature value } }";
        String body = new org.json.JSONObject().put("query", query).toString();
        org.json.JSONObject token = new org.json.JSONObject(fetchText(GQL, body, MOST, until, type)).getJSONObject("data").getJSONObject("streamPlaybackAccessToken");
        return new String[] {token.getString("value"), token.getString("signature")};
    }

    /** The player's master playlist [address] with [token], a fresh session ID, and only allowlisted rendition query parameters. */
    static String backupMaster(String address, String[] token) throws IOException {
        int mark = address.indexOf('?');
        StringBuilder out = new StringBuilder(mark < 0 ? address : address.substring(0, mark)).append('?');
        for (String pair : mark < 0 ? new String[0] : address.substring(mark + 1).split("&")) {
            String name = pair.split("=", 2)[0];
            if (pair.isEmpty() || !ALLOWED_PARAMS.contains(name)) continue;
            out.append(pair).append('&');
        }
        return out.append("token=").append(URLEncoder.encode(token[0], "UTF-8")).append("&sig=").append(URLEncoder.encode(token[1], "UTF-8"))
                .append("&play_session_id=").append(UUID.randomUUID().toString().replace("-", "")).toString();
    }

    /** GETs [url], or POSTs [post] (JSON) to it; the body, or an IOException for any answer but 200 or over [most] bytes. */
    public static String fetchText(String url, String post, int most) throws IOException {
        return fetchText(url, post, most, Long.MAX_VALUE);
    }

    /** As fetchText(url, post, most), with an IOException once it would go on past [until] ([now()] milliseconds). */
    static String fetchText(String url, String post, int most, long until) throws IOException {
        return fetchText(url, post, most, until, null);
    }

    /** As fetchText(url, post, most, until), sending platform-matched headers and Client-ID for [profile] (null = default Android). */
    static String fetchText(String url, String post, int most, long until, String profile) throws IOException {
        long left = until - now();
        if (left <= 0) throw new IOException(url + ": no time left");
        int timeout = (int) Math.min(TIMEOUT_MILLIS, left);
        String platform = profile == null || PROXY_TYPE.equals(profile) ? "android" : platformFor(profile);
        HttpURLConnection connection = (HttpURLConnection) new URL(url).openConnection();
        try {
            connection.setInstanceFollowRedirects(false);
            connection.setConnectTimeout(timeout);
            connection.setReadTimeout(timeout);
            if ("ios".equals(platform)) connection.setRequestProperty("User-Agent", IOS_USER_AGENT);
            else if ("ps5".equals(platform)) connection.setRequestProperty("User-Agent", PS5_USER_AGENT);
            else if ("web".equals(platform)) {
                connection.setRequestProperty("User-Agent", WEB_USER_AGENT);
                connection.setRequestProperty("Origin", WEB_ORIGIN);
                connection.setRequestProperty("Referer", WEB_REFERER);
            }
            if (post != null) {
                boolean web = !"android".equals(platform);
                connection.setRequestMethod("POST");
                connection.setDoOutput(true);
                connection.setRequestProperty("Client-ID", web ? WEB_CLIENT_ID : CLIENT_ID);
                if (!web) connection.setRequestProperty("X-Device-Id", DEVICE_ID);
                connection.setRequestProperty("Content-Type", "application/json");
                try (OutputStream out = connection.getOutputStream()) {
                    out.write(post.getBytes(StandardCharsets.UTF_8));
                }
            }
            int status = connection.getResponseCode();
            if (status == 404) throw new java.io.FileNotFoundException("playlist not found");
            if (status != 200) throw new IOException("server answered " + status);
            try (InputStream in = connection.getInputStream()) {
                return new String(all(in, most, Math.min(until, now() + totalMillis)), StandardCharsets.UTF_8);
            }
        } finally {
            connection.disconnect();
        }
    }

    /** All of [in], or an IOException once it runs past [most] bytes. */
    static byte[] all(InputStream in, int most) throws IOException {
        return all(in, most, Long.MAX_VALUE);
    }

    /** All of [in], or an IOException once it runs past [most] bytes or reading it goes on past [until] ([now()] milliseconds). */
    static byte[] all(InputStream in, int most, long until) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        byte[] buffer = new byte[8192];
        for (int read; (read = in.read(buffer)) > 0; ) {
            if (out.size() > most - read) throw new IOException("an answer longer than " + most + " bytes");
            if (now() > until) throw new IOException("an answer slower than " + totalMillis + " ms");
            out.write(buffer, 0, read);
        }
        return out.toByteArray();
    }

    /** A body's text, unzipped if it came zipped. */
    static String text(byte[] body) throws IOException {
        if (zipped(body)) {
            try (InputStream in = new GZIPInputStream(new ByteArrayInputStream(body))) {
                return new String(all(in, MOST), StandardCharsets.UTF_8);
            }
        }
        return new String(body, StandardCharsets.UTF_8);
    }

    /** [text] as a body, zipped if [like] came zipped. */
    static byte[] bytes(String text, byte[] like) throws IOException {
        byte[] plain = text.getBytes(StandardCharsets.UTF_8);
        if (!zipped(like)) return plain;
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        try (OutputStream zip = new GZIPOutputStream(out)) {
            zip.write(plain);
        }
        return out.toByteArray();
    }

    static boolean zipped(byte[] body) {
        return body.length > 1 && (body[0] & 0xff) == 0x1f && (body[1] & 0xff) == 0x8b;
    }

    /**
     * The whole body, read from IVS's provider as its own consumer reads it, or an IOException past [MOST] bytes (a
     * playlist is a few kB; one larger fails as a failed request does, and IVS asks again, QA 1.1.0, Q6-V6).
     */
    static byte[] read(Object provider) throws Throwable {
        Method writeTo = method(provider.getClass().getClassLoader(), "com.amazonaws.ivs.net.ByteBufferConsumer$Provider", "writeTo", ByteBuffer.class);
        ByteBuffer buffer = ByteBuffer.allocateDirect(CHUNK);
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        while (true) {
            buffer.clear();
            int read = (Integer) invoke(writeTo, provider, buffer);
            buffer.flip();
            byte[] chunk = new byte[buffer.remaining()];
            buffer.get(chunk);
            if (out.size() > MOST - chunk.length) throw new IOException("a playlist longer than " + MOST + " bytes");
            out.write(chunk);
            if (read == -1) return out.toByteArray();
        }
    }

    /** Hands IVS's callback [body] as its own consumer does, unless the request was cancelled. */
    static boolean deliver(Object request, Object callback, byte[] body) throws Throwable {
        Method onData = method(callback.getClass().getClassLoader(), "com.amazonaws.ivs.net.ReadCallback", "onData", ByteBuffer.class, boolean.class);
        int at = 0;
        do {
            int length = Math.min(CHUNK, body.length - at);
            ByteBuffer chunk = ByteBuffer.allocateDirect(length);
            chunk.put(body, at, length);
            chunk.flip();
            at += length;
            synchronized (lockOf(request)) {
                if (cancelled(request)) return false;
                invoke(onData, callback, chunk, at >= body.length);
            }
        } while (at < body.length);
        return true;
    }

    /** Tells IVS's callback the body could not be read, as its own consumer does. */
    static void fail(Object request, Object callback, Throwable failed) {
        try {
            Method onError = method(callback.getClass().getClassLoader(), "com.amazonaws.ivs.net.ReadCallback", "onError", Exception.class);
            synchronized (lockOf(request)) {
                if (!cancelled(request)) invoke(onError, callback, failed instanceof Exception ? failed : new IOException(failed));
            }
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
        }
    }

    /** A field of IVS's body consumer (private, and its types are IVS's own package's, so read by reflection; the patch checks the names). */
    static Object field(Object consumer, String name) throws ReflectiveOperationException {
        Field field = consumer.getClass().getDeclaredField(name);
        field.setAccessible(true);
        return field.get(consumer);
    }

    static Method method(ClassLoader loader, String type, String name, Class<?>... parameters) throws ReflectiveOperationException {
        Method method = Class.forName(type, false, loader).getDeclaredMethod(name, parameters);
        method.setAccessible(true);
        return method;
    }

    /** Calls [method], passing on what it throws as itself. */
    static Object invoke(Method method, Object target, Object... arguments) throws Throwable {
        try {
            return method.invoke(target, arguments);
        } catch (InvocationTargetException thrown) {
            throw thrown.getCause();
        }
    }

    static boolean on() {
        return Settings.enabled(FEATURE) && !Guard.failed(FEATURE);
    }

    /** A bridge: the patch fills this with IVS's Request.getUrl(). */
    static String urlOf(Object request) {
        return null;
    }

    /** A bridge: the patch fills this with IVS's Request.lock(). */
    static Object lockOf(Object request) {
        return null;
    }

    /** A bridge: the patch fills this with IVS's Request.isCancelled(). */
    static boolean cancelled(Object request) {
        return false;
    }
}
