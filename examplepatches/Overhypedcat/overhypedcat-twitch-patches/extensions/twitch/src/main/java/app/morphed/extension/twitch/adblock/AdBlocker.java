package app.morphed.extension.twitch.adblock;

import app.morphed.extension.twitch.hls.AdMarkers;
import app.morphed.extension.twitch.hls.MasterPlaylist;
import app.morphed.extension.twitch.hls.MediaPlaylist;
import app.morphed.extension.twitch.hls.PlaylistStitcher;
import app.morphed.extension.twitch.hls.UrlKey;

import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import java.util.Arrays;
import java.util.Collections;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.LongSupplier;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Rewrites the live playlists the player downloads so it never receives ad segments.
 * <ul>
 *     <li>Master playlist: remembered so each quality can be matched to a backup later.</li>
 *     <li>Media playlist without ads: passed through.</li>
 *     <li>Ad markers only (client side ad): markers removed so the app does not start the ad.</li>
 *     <li>Ad segments (stitched ad): replaced by a clean backup playlist; if none exists the ad
 *     segments are cut out and the player waits for live content.</li>
 * </ul>
 */
public final class AdBlocker {
    private static final Pattern CHANNEL = Pattern.compile("/channel/hls/([^/?]+)\\.m3u8");
    private static final long SESSION_MAX_IDLE_MS = 30 * 60 * 1000;
    private static final long REASSIGNMENT_WINDOW_MS = 30 * 1000;
    /**
     * A stream moved to another playlist server polls there a poll's time (~2 s) after its last poll at the old
     * URL; a playlist polled closer than this to the stream's own poll is another player's.
     */
    private static final long CONCURRENT_POLL_MS = 1_000;
    /** A stream's old URL not polled this long (a poll's time and more) has stopped: the stream moved. */
    private static final long MOVED_AFTER_MS = 2_500;
    private static final long STANDALONE_MAX_IDLE_MS = 2 * 60 * 1000;
    /** A watched stream polls every ~2 seconds; quiet this long means no stream is open. */
    private static final long WATCHING_MS = 6_000;
    private static final int MAX_PREVIEW_VARIANTS = 500;
    private static final Pattern TOKEN_PARAMETER = Pattern.compile("[?&]token=([^&]+)");
    private static final Pattern PLAYER_TYPE = Pattern.compile("\"player_type\"\\s*:\\s*\"([^\"]+)\"");

    /** Follows ad breaks, for the on-screen notice. */
    public interface BreakListener {
        BreakListener NONE = new BreakListener() {
            @Override
            public void onBlocking(String quality) {
            }

            @Override
            public void onBreakOver() {
            }
        };

        /**
         * Called on every playlist poll that has ad segments.
         *
         * @param quality the backup quality shown instead of the ad, like {@code 360p}, or null
         *                while the ad segments are cut out
         */
        void onBlocking(String quality);

        /** The ad segments are gone and the original stream plays again. */
        void onBreakOver();
    }

    private final BackupStreamFinder backups;
    private final Logger logger;
    private final LongSupplier clock;
    private final BreakListener breaks;
    private final Problem.Reporter problems;
    private final Map<String, StreamSession> sessionsByVariant = new ConcurrentHashMap<>();
    /**
     * Qualities of previews, oldest first. Only the oldest are dropped when it is full: forgetting a
     * preview that still plays would make its playlists look unrecognised (E4).
     */
    private final Set<String> previewVariants = Collections.synchronizedSet(Collections.newSetFromMap(
            new LinkedHashMap<String, Boolean>() {
                @Override
                protected boolean removeEldestEntry(Map.Entry<String, Boolean> eldest) {
                    return size() > MAX_PREVIEW_VARIANTS;
                }
            }));

    public AdBlocker(BackupStreamFinder backups, Logger logger, LongSupplier clock,
                     BreakListener breaks, Problem.Reporter problems) {
        this.backups = backups;
        this.logger = logger;
        this.clock = clock;
        this.breaks = breaks;
        this.problems = problems;
    }

    /**
     * A live usher playlist this blocker does not recognise, which means Twitch changed its usher
     * paths and streams bypass the ad blocker.
     */
    public boolean isUnrecognizedLivePlaylist(String url) {
        if (url == null || shouldInspect(url)) return false;
        String path = UrlKey.of(url);
        return path.contains("usher.") && path.endsWith(".m3u8")
                && !path.contains("/vod/") && !url.contains("picture-by-picture");
    }

    /** Called for requests that are not inspected, to notice playlists that slip past. */
    public void checkRequest(String url) {
        if (url == null || !url.contains(".m3u8")) return;
        if (isUnrecognizedLivePlaylist(url)) problems.report(Problem.UNRECOGNIZED_PLAYLIST, UrlKey.of(url));
    }

    public boolean isMasterPlaylist(String url) {
        return url.contains("usher.ttvnw.net") && CHANNEL.matcher(url).find() && !url.contains("picture-by-picture");
    }

    /**
     * Whether a stream is being watched right now: a stream's player asks for a new playlist about
     * every 2 seconds, previews are not streams here (they are ignored), and the main page has none.
     */
    public boolean isWatching() {
        long now = clock.getAsLong();
        for (StreamSession session : sessionsByVariant.values()) {
            if (!session.quiet && session.lastVariantUrl != null && now - session.lastSeen < WATCHING_MS) return true;
        }
        return false;
    }

    public boolean isKnownMediaPlaylist(String url) {
        return sessionsByVariant.containsKey(UrlKey.of(url));
    }

    /** A quality of a stream preview, which is left alone. */
    boolean isPreviewPlaylist(String url) {
        return previewVariants.contains(UrlKey.of(url));
    }

    /**
     * The player type in the access token of an usher URL, such as {@code mobile-feed}, or null.
     * The token is URL encoded JSON in the {@code token} parameter.
     */
    static String tokenPlayerType(String usherUrl) {
        Matcher token = TOKEN_PARAMETER.matcher(usherUrl);
        if (!token.find()) return null;
        String json;
        try {
            json = URLDecoder.decode(token.group(1), "UTF-8");
        } catch (UnsupportedEncodingException | IllegalArgumentException e) {
            return null;
        }
        Matcher playerType = PLAYER_TYPE.matcher(json);
        return playerType.find() ? playerType.group(1) : null;
    }

    /** Player types the app uses for previews and other players that are not the stream being watched. */
    private static final List<String> PREVIEW_PLAYER_TYPES = Arrays.asList(
            "autoplay", "preview_theatre_mode", "creator_mode_preview", "clips", "creator_stories");

    /** Stream previews (the home feed thumbnails that play) request their token as a feed or preview player. */
    public static boolean isPreview(String usherUrl) {
        String playerType = tokenPlayerType(usherUrl);
        return playerType != null && (playerType.contains("feed") || PREVIEW_PLAYER_TYPES.contains(playerType));
    }

    /**
     * A live media playlist on Twitch's playlist servers, known or not: video-weaver hosts, and
     * since 2026 hosts like {@code euc11.playlist.ttvnw.net/v1/playlist/...}.
     */
    static boolean isLiveMediaPlaylist(String url) {
        String path = UrlKey.of(url);
        if (!path.endsWith(".m3u8")) return false;
        return path.contains("video-weaver.") || path.contains(".playlist.ttvnw.net/") || path.contains("/v1/playlist/");
    }

    public boolean shouldInspect(String url) {
        // Every player request comes here (video segments too, several a second): only playlists
        // can be inspected, and the check for that is the cheap one.
        if (url == null || !url.contains(".m3u8") || isPreviewPlaylist(url)) return false;
        return isMasterPlaylist(url) || isKnownMediaPlaylist(url) || isLiveMediaPlaylist(url);
    }

    /** Returns the playlist to hand to the player in place of {@code body}. */
    public String process(String url, String body) {
        if (isMasterPlaylist(url)) {
            onMasterPlaylist(url, body);
            return body;
        }
        StreamSession session = sessionsByVariant.get(UrlKey.of(url));
        if (session != null && !session.standalone) return onMediaPlaylist(session, url, body);
        if (session == null && !isLiveMediaPlaylist(url)) return body;

        long now = clock.getAsLong();
        StreamSession latest = latestSession(now);
        // The stream watched moving to another playlist server: its old URL has stopped being polled (a first
        // poll a second after its last; a playlist blocked on its own so far, a whole poll's time after), and
        // only the same stream shares segments with it. Anything else (picture-by-picture, another player, a
        // preview that wasn't recognised) must not mix its segments and ads into the stream watched.
        long quietFor = latest == null ? 0 : now - latest.lastSeen;
        if (latest != null && quietFor >= (session == null ? CONCURRENT_POLL_MS : MOVED_AFTER_MS)) {
            boolean sameStream;
            synchronized (latest) {
                sameStream = latest.stitcherFor(latest.lastVariantUrl).recognises(MediaPlaylist.parse(body, url));
            }
            if (sameStream) return onMediaPlaylist(adoptMovedPlaylist(latest, url), url, body);
        }
        if (session != null) return onMediaPlaylist(session, url, body);
        // Blocked on its own: its ads cut out (a backup needs the playlist list).
        if (latest == null) {
            // Its stream's playlist list wasn't seen: a stream picked up again after a long pause or from the
            // background, or loaded past the player's client. Likely the one on screen: it shows the label.
            return onMediaPlaylist(standaloneSession(url, now, "its playlist list wasn't seen", false), url, body);
        }
        return onMediaPlaylist(standaloneSession(url, now, quietFor < CONCURRENT_POLL_MS ? "another player"
                : "no segments shared with the stream watched", true), url, body);
    }

    /**
     * A live playlist none of the streams it knows owns, made a stream of its own: its ads are cut out (no backup:
     * that needs its playlist list), its playlist otherwise handed on as Twitch sent it.
     */
    private StreamSession standaloneSession(String url, long now, String why, boolean quiet) {
        forgetIdleSessions(now); // (the masters that would tidy up may never come here)
        String key = UrlKey.of(url);
        StreamSession made = new StreamSession(hostOf(key), url, MasterPlaylist.parse(""), now);
        made.standalone = true;
        made.quiet = quiet;
        StreamSession session = sessionsByVariant.putIfAbsent(key, made);
        if (session != null) return session; // (another poll of it made one first)
        logger.log("Blocking a playlist on its own (" + why + "): " + key);
        return made;
    }

    private static String hostOf(String key) {
        int start = key.indexOf("://");
        int end = key.indexOf('/', start + 3);
        return start < 0 ? "a stream" : "a stream on " + key.substring(start + 3, end < 0 ? key.length() : end);
    }

    /** The stream polled most recently within the reassignment window, or null. */
    private StreamSession latestSession(long now) {
        StreamSession latest = null;
        for (StreamSession session : sessionsByVariant.values()) {
            if (session.standalone || session.lastVariantUrl == null || now - session.lastSeen > REASSIGNMENT_WINDOW_MS) continue;
            if (latest == null || session.lastSeen > latest.lastSeen) latest = session;
        }
        return latest;
    }

    /**
     * Twitch can move a running stream to another playlist server. The new URL is not in the master
     * playlist, so it is attached to the quality that was playing, once that one has stopped being polled.
     */
    private StreamSession adoptMovedPlaylist(StreamSession latest, String url) {
        synchronized (latest) {
            latest.aliases.put(UrlKey.of(url), latest.lastVariantUrl);
        }
        sessionsByVariant.put(UrlKey.of(url), latest);
        logger.log("Playlist moved to " + UrlKey.of(url));
        return latest;
    }

    private void onMasterPlaylist(String url, String body) {
        Matcher matcher = CHANNEL.matcher(url);
        if (!matcher.find()) return;

        long now = clock.getAsLong();
        forgetIdleSessions(now);

        String channel = matcher.group(1).toLowerCase();
        MasterPlaylist master = MasterPlaylist.parse(body);
        if (isPreview(url)) {
            // Previews have no ads to block; remember their qualities only to leave them alone.
            for (MasterPlaylist.Variant variant : master.variants) {
                String key = UrlKey.of(variant.url);
                synchronized (previewVariants) {
                    // Moved to the newest end, so a preview that is opened again is kept longest.
                    previewVariants.remove(key);
                    previewVariants.add(key);
                }
            }
            logger.log("Ignoring preview of " + channel);
            return;
        }
        StreamSession session = new StreamSession(channel, url, master, now);
        for (MasterPlaylist.Variant variant : master.variants) {
            sessionsByVariant.put(UrlKey.of(variant.url), session);
        }
        StringBuilder qualities = new StringBuilder();
        for (MasterPlaylist.Variant variant : master.variants) {
            if (qualities.length() > 0) qualities.append(", ");
            qualities.append(variant.resolution == null ? "audio" : variant.resolution).append(' ').append(variant.codecs);
        }
        logger.log("Watching " + channel + " as " + tokenPlayerType(url) + ": " + qualities);
        AdBlockStatus.watching(); // (the line under the switch starts afresh for this stream)
    }

    private String onMediaPlaylist(StreamSession session, String url, String body) {
        MediaPlaylist playlist = MediaPlaylist.parse(body, url);

        // The search can take seconds, so it runs without the session lock: a retry of a timed out
        // request must not queue up behind it. One search per stream at a time; a poll arriving
        // during one cuts the ad out instead of starting another.
        BackupStreamFinder.Result backup = null;
        String searchNote = "";
        if (playlist.hasAdSegments()) {
            MasterPlaylist.Variant variant = session.master.byUrl(session.variantUrlFor(url));
            if (variant == null) {
                searchNote = " (quality unknown)";
            } else if (!session.searching.compareAndSet(false, true)) {
                // Another poll (a retry, another quality) is asking right now: use the backup already in
                // use without waiting, so the stream stays on one source instead of cutting the ad.
                backup = session.backupResults.get(UrlKey.of(variant.url));
                searchNote = " (another poll is searching)";
            } else {
                long searchStart = clock.getAsLong();
                try {
                    backup = backups.find(session, variant);
                } finally {
                    session.searching.set(false);
                }
                searchNote = " (searched " + (clock.getAsLong() - searchStart) + "ms)";
            }
        }

        long waitStart = clock.getAsLong();
        synchronized (session) {
            long waited = clock.getAsLong() - waitStart;
            if (waited > 100 && logger.detailed()) logger.log("Waited " + waited + "ms for " + session.channel + " (another playlist was being handled)");
            String output = handleMediaPlaylist(session, url, body, playlist, backup, searchNote);
            if (logger.detailed() && output != null) logger.log("Served " + session.channel + ": " + servedSummary(MediaPlaylist.parse(output, url)));
            return output;
        }
    }

    /** Called with the session locked. */
    private String handleMediaPlaylist(StreamSession session, String url, String body, MediaPlaylist playlist,
                                       BackupStreamFinder.Result backup, String searchNote) {
        // A playlist of another player (not the stream on screen) is blocked without a label.
        BreakListener breaks = session.quiet ? BreakListener.NONE : this.breaks;
        session.lastSeen = clock.getAsLong();
        session.lastVariantUrl = session.variantUrlFor(url);
        PlaylistStitcher stitcher = session.stitcherFor(url);
        StreamSession.QualityState quality = session.qualityFor(url);
        quality.lastPoll = session.lastSeen;
        if (logger.detailed()) logger.log(pollSummary(session, url, playlist, quality));

        if (!playlist.hasAds()) {
            Set<String> suspicious = AdMarkers.suspiciousMarkers(body);
            if (!suspicious.isEmpty()) {
                problems.report(Problem.UNRECOGNIZED_AD_MARKERS, String.join(", ", suspicious));
            }
            if (session.inAdBreak) {
                logger.log("Ad markers gone on " + session.channel);
                session.inAdBreak = false;
            }
        } else if (!session.inAdBreak) {
            session.inAdBreak = true;
            logger.log("Ad markers on " + session.channel + (playlist.hasAdSegments() ? " (stitched ad)" : " (markers only)"));
        }

        if (playlist.hasAdSegments()) {
            quality.swappingAds = true;
            quality.cleanPolls = 0;
            if (backup != null) {
                logger.log("Serving " + backup.playerType + " " + backup.resolution + " instead" + searchNote);
                breaks.onBlocking(qualityLabel(backup.resolution));
                MediaPlaylist backupPlaylist = MediaPlaylist.parse(backup.playlist, backup.url);
                return stitcher.process(backupPlaylist, backup.playlist, "backup:" + backup.playerType);
            }
            logger.log("No ad-free stream" + searchNote + ", cutting the ad out");
            breaks.onBlocking(null);
            return stitcher.process(playlist, body, PlaylistStitcher.NATIVE);
        }

        // Ad markers can stay in the playlist a while after the ad itself, so the break follows the
        // ad segments. It ends after two clean polls in a row, so a single clean window (for example
        // between two ads) does not end it and start it again moments later.
        if (quality.swappingAds) {
            // Still in this quality's break: stitched on until it's over, so the player's numbering carries on.
            String output = stitcher.process(playlist, body, PlaylistStitcher.NATIVE);
            // Another quality still in the break (polled moments ago) keeps it open: the label and
            // the player refresh wait for the break as a whole to end.
            if (++quality.cleanPolls >= 2 && session.endAdSwap(url, clock.getAsLong())) {
                logger.log("Ad break over on " + session.channel);
                breaks.onBreakOver();
            }
            return output;
        }
        if (session.endLeftBreaks(clock.getAsLong(), url)) {
            // The player switched to this (clean) quality during the break and left the other one.
            logger.log("Ad break over on " + session.channel + " (quality changed)");
            breaks.onBreakOver();
        }
        // No ad on this quality: Twitch's own playlist, only its ad markers taken out (a break announced ahead
        // takes the prefetch hints too). Its numbering, low latency hints and parts stay as Twitch sent them.
        boolean wasStitched = stitcher.isRewriting();
        if (wasStitched && !stitcher.readyToHandBack(playlist)) {
            // Twitch's playlist still holds what the player was given otherwise (an ad cut, a backup's
            // segments): stitched on until it doesn't, so no number goes back or skips.
            return stitcher.process(playlist, body, PlaylistStitcher.NATIVE);
        }
        String output = stitcher.passThrough(playlist, body);
        if (wasStitched) logger.log("Back to Twitch's own playlist on " + session.channel);
        return output;
    }

    /**
     * What the player was given, for the detailed log: its numbers, the newest segment's broadcast time, the
     * discontinuities and prefetch hints in it. Stalls and the end of a break are read from these lines (does the
     * player's number go on, does the time jump or go back at a seam).
     */
    static String servedSummary(MediaPlaylist served) {
        if (served.segments.isEmpty()) return "no segments";
        MediaPlaylist.Segment first = served.segments.get(0), last = served.segments.get(served.segments.size() - 1);
        int discontinuities = 0;
        for (MediaPlaylist.Segment segment : served.segments) if (segment.discontinuity) discontinuities++;
        int prefetch = 0;
        for (String line : served.trailer) if (MediaPlaylist.isPrefetchTag(line)) prefetch++;
        String newest = last.programDateTime == MediaPlaylist.UNKNOWN_TIME ? "unknown"
                : java.time.Instant.ofEpochMilli(last.programDateTime).atZone(java.time.ZoneId.systemDefault())
                        .toLocalTime().format(java.time.format.DateTimeFormatter.ofPattern("HH:mm:ss.SSS"));
        return "numbers " + first.sequence + "-" + last.sequence + ", newest from " + newest
                + (discontinuities > 0 ? ", " + discontinuities + " discontinuities" : "")
                + ", " + prefetch + " prefetch";
    }

    /** One line per playlist refresh for the detailed log. */
    private static String pollSummary(StreamSession session, String url, MediaPlaylist playlist,
                                      StreamSession.QualityState quality) {
        MasterPlaylist.Variant variant = session.master.byUrl(session.variantUrlFor(url));
        int ads = 0;
        int untitled = 0;
        for (MediaPlaylist.Segment segment : playlist.segments) {
            if (segment.isAd()) ads++;
            else if (!segment.live) untitled++;
        }
        return "Playlist " + session.channel + " " + (variant == null ? "?" : variant.resolution == null ? "audio" : variant.resolution)
                + ": sequence " + playlist.mediaSequence + ", " + playlist.segments.size() + " segments, " + ads + " ads"
                // Not titled "live" without a stitched ad marker: if these are ads, Twitch changed its markers.
                + (untitled > 0 ? ", " + untitled + " not titled live" : "")
                + (playlist.hasAdTags ? ", ad markers" : "") + (quality.swappingAds ? ", in break" : "");
    }

    /** {@code 640x360} becomes {@code 360p}; audio only (no resolution) gives null. */
    static String qualityLabel(String resolution) {
        if (resolution == null) return null;
        int x = resolution.indexOf('x');
        return x < 0 ? resolution : resolution.substring(x + 1) + "p";
    }

    private void forgetIdleSessions(long now) {
        Iterator<StreamSession> iterator = sessionsByVariant.values().iterator();
        while (iterator.hasNext()) {
            StreamSession session = iterator.next();
            // (one blocked on its own goes sooner: nothing else tidies up after the playlists it stands for)
            long idle = session.standalone ? STANDALONE_MAX_IDLE_MS : SESSION_MAX_IDLE_MS;
            if (now - session.lastSeen > idle) iterator.remove();
        }
    }
}
