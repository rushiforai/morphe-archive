/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/locket/src/main/java/app/zaxor/extension/locket/LocketLiveMusicReader.java
// Java / Android API 26+ / Universal non-root Live Now Playing detector (YouTube Music, Spotify, SoundCloud, Zing MP3...)

package app.zaxor.extension.locket;

import android.app.Activity;
import android.app.Dialog;
import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.media.MediaMetadata;
import android.media.session.MediaController;
import android.media.session.MediaSessionManager;
import android.media.session.PlaybackState;
import android.os.Build;
import android.provider.Settings;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.lang.ref.WeakReference;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.regex.Pattern;

/**
 * Detects currently playing music on the device completely without root using two cooperative layers:
 * <ol>
 *   <li>Primary: Android {@link MediaSessionManager#getActiveSessions} backed by
 *       {@link LocketMediaListenerService} — works for YouTube Music, ReVanced YT Music, Spotify,
 *       Apple Music, SoundCloud, Zing MP3, NhacCuaTui, Poweramp, VLC, and all modern players
 *       (excluding browsers/social/messaging apps so private page/chat titles never leak).</li>
 *   <li>Zero-permission passive fallback (only when Notification Access is not yet granted):
 *       hardened standard Android music metadata broadcasts ({@code metachanged},
 *       {@code metadatachanged}).</li>
 * </ol>
 * Enriches live tracks with HD album cover art and 30-second audio previews via the keyless HTTPS
 * iTunes Search API (bounded LRU cache, strict Apple/music-CDN HTTPS host allowlists, 2.5s timeout).
 */
@SuppressWarnings("unused")
public final class LocketLiveMusicReader {

    public static final String PLATFORM_YOUTUBE_MUSIC = "youtube_music";
    public static final String PLATFORM_SPOTIFY = "spotify";
    public static final String PLATFORM_APPLE_MUSIC = "apple_music";
    public static final String PLATFORM_SOUNDCLOUD = "soundcloud";
    public static final String PLATFORM_UNIVERSAL = "universal";

    /** Clean HTTPS fallback icon used only when neither trusted CDN metadata nor iTunes has artwork. */
    static final String DEFAULT_LIVE_COVER = LocketMusicSpoofer.DEFAULT_COVER;

    private static final String USER_AGENT = "KazeXorLocket/1.0 (https://github.com/K4Z3X0R/kazexor-patches)";
    private static final int ITUNES_CONNECT_TIMEOUT_MS = 2_000;
    private static final int ITUNES_READ_TIMEOUT_MS = 2_500;
    private static final long ITUNES_POSITIVE_CACHE_TTL_MS = 30L * 60L * 1000L;
    private static final long ITUNES_NEGATIVE_CACHE_TTL_MS = 60L * 1000L;
    private static final int MAX_ITUNES_CACHE = 128;
    private static final int MAX_RAW_IPC_CHARS = 256;
    private static final long BROADCAST_PLAYING_TTL_MS = 2L * 60L * 1000L;
    private static final long BROADCAST_PAUSED_TTL_MS = 60L * 1000L;

    private static final String[] MEDIA_BROADCAST_ACTIONS = {
            "com.android.music.metachanged",
            "com.android.music.playstatechanged",
            "com.spotify.music.metadatachanged",
            "com.spotify.music.playbackstatechanged",
            "com.htc.music.metachanged",
            "com.miui.player.metachanged",
            "com.samsung.sec.android.MusicPlayer.metachanged",
            "com.amazon.mp3.metachanged",
            "com.soundcloud.android.metachanged",
    };

    private static final String[] EXCLUDED_NON_MUSIC_PKG_TOKENS = {
            "chrome", "browser", "firefox", "opera", "emmx", "edge", "webview", "duckduckgo", "brave", "vivaldi",
            "tiktok", "musically", "trill", "facebook", "orca", "instagram", "barcelona",
            "whatsapp", "telegram", "zalo", "discord", "snapchat", "viber", "line", "wechat",
    };

    private static final AtomicBoolean RECEIVER_REGISTERED = new AtomicBoolean(false);
    private static final Object ENRICH_CACHE_LOCK = new Object();
    private static final LinkedHashMap<String, CachedEnrichment> ENRICH_CACHE =
            new LinkedHashMap<String, CachedEnrichment>(64, 0.75f, true) {
                @Override
                protected boolean removeEldestEntry(Map.Entry<String, CachedEnrichment> eldest) {
                    return size() > MAX_ITUNES_CACHE;
                }
            };

    private static volatile BroadcastSnapshot lastBroadcast;
    private static volatile WeakReference<Dialog> activeChoiceDialogRef = new WeakReference<>(null);

    private LocketLiveMusicReader() {
    }

    /** Normalized music track ready for Locket's {@code MusicCaptionData} schema. */
    public static final class LiveTrack {
        public final String title;
        public final String artist;
        public final String album;
        public final String packageName;
        public final String platform;
        public final String coverUrl;
        public final String openUrl;
        public final boolean isAppleMusic;
        public final String previewUrl;
        public final boolean playing;

        public LiveTrack(
                String title,
                String artist,
                String album,
                String packageName,
                String platform,
                String coverUrl,
                String openUrl,
                boolean isAppleMusic,
                String previewUrl,
                boolean playing
        ) {
            this.title = title;
            this.artist = artist;
            this.album = album;
            this.packageName = packageName;
            this.platform = platform;
            this.coverUrl = coverUrl;
            this.openUrl = openUrl;
            this.isAppleMusic = isAppleMusic;
            this.previewUrl = previewUrl;
            this.playing = playing;
        }
    }

    private static final class BroadcastSnapshot {
        final String title;
        final String artist;
        final String album;
        final String packageName;
        final boolean playing;
        final long updatedAtMs;

        BroadcastSnapshot(String title, String artist, String album, String packageName, boolean playing, long updatedAtMs) {
            this.title = title;
            this.artist = artist;
            this.album = album;
            this.packageName = packageName;
            this.playing = playing;
            this.updatedAtMs = updatedAtMs;
        }
    }

    static final class EnrichedMeta {
        final String coverUrl;
        final String previewUrl;

        EnrichedMeta(String coverUrl, String previewUrl) {
            this.coverUrl = coverUrl;
            this.previewUrl = previewUrl;
        }
    }

    private static final class CachedEnrichment {
        final EnrichedMeta meta;
        final long fetchedAtMs;

        CachedEnrichment(EnrichedMeta meta, long fetchedAtMs) {
            this.meta = meta;
            this.fetchedAtMs = fetchedAtMs;
        }
    }

    private static final class ItunesLookupResult {
        final boolean cacheable;
        final EnrichedMeta meta;

        ItunesLookupResult(boolean cacheable, EnrichedMeta meta) {
            this.cacheable = cacheable;
            this.meta = meta;
        }
    }

    /**
     * Registers the zero-permission passive media broadcast listener once when Now Playing
     * integration is active and Notification Access is not yet granted.
     */
    public static void ensureBroadcastReceiverRegistered(Context context) {
        if (context == null || LocketPatchesSettings.isPaused()) {
            return;
        }
        if (!LocketMusicSpoofer.isFeatureActive()) {
            return;
        }
        if (LocketMediaListenerService.isPermissionGranted(context)) {
            return;
        }
        if (!RECEIVER_REGISTERED.compareAndSet(false, true)) {
            return;
        }
        Context appCtx = context.getApplicationContext();
        if (appCtx == null) {
            RECEIVER_REGISTERED.set(false);
            return;
        }
        try {
            IntentFilter filter = new IntentFilter();
            for (String action : MEDIA_BROADCAST_ACTIONS) {
                filter.addAction(action);
            }
            BroadcastReceiver receiver = new BroadcastReceiver() {
                @Override
                public void onReceive(Context ctx, Intent intent) {
                    try {
                        if (intent == null || LocketPatchesSettings.isPaused()
                                || !LocketMusicSpoofer.isFeatureActive()
                                || LocketMediaListenerService.isPermissionGranted(ctx)) {
                            return;
                        }
                        onMediaBroadcast(intent);
                    } catch (Throwable ignored) {
                        // Guard against malformed / custom-Parcelable third-party broadcast Intents.
                    }
                }
            };
            if (Build.VERSION.SDK_INT >= 33) {
                appCtx.registerReceiver(receiver, filter, Context.RECEIVER_EXPORTED);
            } else {
                appCtx.registerReceiver(receiver, filter);
            }
        } catch (Throwable t) {
            RECEIVER_REGISTERED.set(false);
            LocketPatchesLogger.debug("LiveMusic", "Passive broadcast receiver skipped: " + t.getMessage());
        }
    }

    static void onMediaBroadcast(Intent intent) {
        if (intent == null) {
            return;
        }
        try {
            String action = intent.getAction();
            String track = firstNonEmpty(
                    safeBoundedExtra(intent, "track"),
                    safeBoundedExtra(intent, "title"),
                    safeBoundedExtra(intent, "song")
            );
            String artist = firstNonEmpty(
                    safeBoundedExtra(intent, "artist"),
                    safeBoundedExtra(intent, "album_artist"),
                    safeBoundedExtra(intent, "author")
            );
            String album = cleanAlbumName(safeBoundedExtra(intent, "album"));
            boolean playing = intent.hasExtra("playing")
                    ? intent.getBooleanExtra("playing", false)
                    : intent.getBooleanExtra("playstate", true);
            String pkg = inferPackageFromAction(action);
            BroadcastSnapshot prev = lastBroadcast;
            if (track.isEmpty()) {
                if (prev != null && action != null
                        && (action.contains("playstate") || action.contains("playbackstate"))) {
                    lastBroadcast = new BroadcastSnapshot(
                            prev.title, prev.artist, prev.album, prev.packageName, playing, System.currentTimeMillis());
                }
                return;
            }
            String cleanTitle = cleanTrackTitle(track);
            String cleanArtist = cleanArtistName(artist, album);
            if (cleanTitle.isEmpty()) {
                return;
            }
            lastBroadcast = new BroadcastSnapshot(
                    cleanTitle,
                    cleanArtist.isEmpty() ? inferPlatformDisplayName(classifyPlatform(pkg)) : cleanArtist,
                    album,
                    pkg,
                    playing,
                    System.currentTimeMillis()
            );
        } catch (Throwable ignored) {
            // Never propagate BadParcelableException or malformed extra failures on main thread.
        }
    }

    private static String safeBoundedExtra(Intent intent, String key) {
        String raw = intent.getStringExtra(key);
        if (raw == null || raw.isEmpty()) {
            return "";
        }
        return raw.length() > MAX_RAW_IPC_CHARS ? raw.substring(0, MAX_RAW_IPC_CHARS) : raw;
    }

    /**
     * Native 2.4.1 bridge hooked at entry of {@code getSpotifyCurrentlyPlayingTrack}.
     * Returns a 6-element array {@code [artist, songName, openUrl, imageUrl, isrc, previewUrl]}
     * from live playback (Apple Music, YouTube Music, Zing MP3, SoundCloud, Spotify) or custom
     * spoof settings when {@link LocketPatchFeature#MUSIC_CAPTION_SPOOFER} is active, or {@code null}
     * to fall through to stock Locket Spotify backend.
     */
    public static String[] resolveNative241TrackPayload() {
        if (LocketPatchesSettings.isPaused() || !LocketMusicSpoofer.isFeatureActive()) {
            return null;
        }
        try {
            Context ctx = LocketPatchesSettings.getAppContext();
            LiveTrack live = null;
            if (ctx != null) {
                boolean onMain = android.os.Looper.getMainLooper() != null
                        && android.os.Looper.getMainLooper().getThread() == Thread.currentThread();
                live = onMain ? peekLocalLiveTrack(ctx) : detectAndEnrichLiveTrack(ctx);
            }
            if (live != null && live.title != null && !live.title.trim().isEmpty()) {
                String artist = (live.artist != null && !live.artist.trim().isEmpty())
                        ? live.artist.trim()
                        : inferPlatformDisplayName(live.platform);
                String openUrl = (live.openUrl != null && !live.openUrl.trim().isEmpty())
                        ? live.openUrl.trim()
                        : (live.isAppleMusic ? "https://music.apple.com/" : "https://open.spotify.com/");
                LocketPatchesLogger.info("LiveMusic", "Native 2.4.1 injected live track [" + live.platform + "]: "
                        + live.title + " - " + artist);
                return new String[]{
                        artist,
                        live.title.trim(),
                        openUrl,
                        live.coverUrl,
                        null,
                        live.previewUrl
                };
            }
            String spoofTitle = LocketPatchesSettings.getExtraString("lp_spoof_music_title", "").trim();
            String spoofArtist = LocketPatchesSettings.getExtraString("lp_spoof_music_artist", "").trim();
            if (!spoofTitle.isEmpty()) {
                String provider = LocketPatchesSettings.getOptionString(LocketPatchOption.MUSIC_SPOOF_PROVIDER);
                String url = PLATFORM_APPLE_MUSIC.equals(provider)
                        ? "https://music.apple.com/"
                        : (PLATFORM_YOUTUBE_MUSIC.equals(provider) ? "https://music.youtube.com/" : "https://open.spotify.com/");
                String cover = LocketPatchesSettings.getExtraString("lp_spoof_music_cover", "");
                return new String[]{
                        spoofArtist.isEmpty() ? inferPlatformDisplayName(provider) : spoofArtist,
                        spoofTitle,
                        url,
                        cover.isEmpty() ? null : cover,
                        null,
                        null
                };
            }
        } catch (Throwable t) {
            LocketPatchesLogger.warn("LiveMusic", "Native 2.4.1 music bridge fallback: " + t.getMessage());
        }
        return null;
    }

    /**
     * Reads ONLY verified system {@link MediaSessionManager} playback (no passive broadcasts).
     * Safe for automatic photo badge stamping so unauthenticated third-party broadcasts cannot
     * spoof photo overlays.
     */
    public static LiveTrack peekVerifiedMediaSessionTrack(Context context) {
        if (context == null) {
            return null;
        }
        return readFromMediaSessions(context);
    }

    /**
     * Reads the current live track synchronously without any network calls (safe for UI previews).
     * Uses verified {@link MediaSessionManager} exclusively when Notification Access is granted,
     * falling back to passive broadcasts only when Notification Access has not yet been enabled.
     */
    public static LiveTrack peekLocalLiveTrack(Context context) {
        if (context == null) {
            return null;
        }
        if (LocketMediaListenerService.isPermissionGranted(context)) {
            return readFromMediaSessions(context);
        }
        ensureBroadcastReceiverRegistered(context);
        return readFromBroadcastSnapshot(System.currentTimeMillis());
    }

    /**
     * Detects the active live track and enriches cover artwork + 30s audio preview on a background thread.
     * MUST NOT be called on the Android main thread.
     */
    public static LiveTrack detectAndEnrichLiveTrack(Context context) {
        LiveTrack raw = peekLocalLiveTrack(context);
        if (raw == null) {
            return null;
        }
        EnrichedMeta enriched = fetchItunesEnrichmentCached(raw.title, raw.artist);
        String cover = isSafeTrustedArtworkUrl(raw.coverUrl) ? raw.coverUrl : "";
        String preview = isSafeAppleCdnUrl(raw.previewUrl) ? raw.previewUrl : null;
        if (enriched != null) {
            if (!isSafeTrustedArtworkUrl(cover) && isSafeAppleCdnUrl(enriched.coverUrl)) {
                cover = enriched.coverUrl;
            } else if (isSafeAppleCdnUrl(enriched.coverUrl) && !isHighResTrustedCoverUrl(cover)) {
                cover = enriched.coverUrl;
            }
            if (isSafeAppleCdnUrl(enriched.previewUrl)) {
                preview = enriched.previewUrl;
            }
        }
        if (!isSafeTrustedArtworkUrl(cover)) {
            cover = DEFAULT_LIVE_COVER;
        }
        return new LiveTrack(
                raw.title,
                raw.artist,
                raw.album,
                raw.packageName,
                raw.platform,
                cover,
                raw.openUrl,
                raw.isAppleMusic,
                preview,
                raw.playing
        );
    }

    private static LiveTrack readFromMediaSessions(Context context) {
        if (!LocketMediaListenerService.isPermissionGranted(context)) {
            return null;
        }
        try {
            MediaSessionManager mgr = (MediaSessionManager) context.getSystemService(Context.MEDIA_SESSION_SERVICE);
            ComponentName cn = LocketMediaListenerService.componentName(context);
            if (mgr == null || cn == null) {
                return null;
            }
            List<MediaController> controllers = mgr.getActiveSessions(cn);
            if (controllers == null || controllers.isEmpty()) {
                return null;
            }
            String selfPkg = context.getPackageName();
            LiveTrack best = null;
            int bestScore = Integer.MIN_VALUE;
            for (MediaController ctrl : controllers) {
                if (ctrl == null) {
                    continue;
                }
                String pkg = ctrl.getPackageName();
                if (pkg == null || pkg.equals(selfPkg) || isExcludedNonMusicPackage(pkg)) {
                    continue;
                }
                MediaMetadata meta = ctrl.getMetadata();
                if (meta == null) {
                    continue;
                }
                String rawTitle = firstNonEmpty(
                        boundRaw(meta.getString(MediaMetadata.METADATA_KEY_TITLE)),
                        boundRaw(meta.getString(MediaMetadata.METADATA_KEY_DISPLAY_TITLE))
                );
                String title = cleanTrackTitle(rawTitle);
                if (title.isEmpty()) {
                    continue;
                }
                String rawArtist = firstNonEmpty(
                        boundRaw(meta.getString(MediaMetadata.METADATA_KEY_ARTIST)),
                        boundRaw(meta.getString(MediaMetadata.METADATA_KEY_ALBUM_ARTIST)),
                        boundRaw(meta.getString(MediaMetadata.METADATA_KEY_DISPLAY_SUBTITLE)),
                        boundRaw(meta.getString(MediaMetadata.METADATA_KEY_WRITER))
                );
                String album = cleanAlbumName(boundRaw(meta.getString(MediaMetadata.METADATA_KEY_ALBUM)));
                String platform = classifyPlatform(pkg);
                String artist = cleanArtistName(rawArtist, album);
                if (artist.isEmpty()) {
                    artist = inferPlatformDisplayName(platform);
                }
                PlaybackState pb = ctrl.getPlaybackState();
                int state = pb != null ? pb.getState() : PlaybackState.STATE_NONE;
                boolean playing = state == PlaybackState.STATE_PLAYING
                        || state == PlaybackState.STATE_BUFFERING
                        || state == PlaybackState.STATE_FAST_FORWARDING
                        || state == PlaybackState.STATE_REWINDING;
                boolean paused = state == PlaybackState.STATE_PAUSED;
                if (!playing && !paused && state != PlaybackState.STATE_NONE) {
                    continue;
                }
                int score = scoreMediaCandidate(pkg, playing, paused, !rawArtist.isEmpty());
                if (score > bestScore) {
                    bestScore = score;
                    String coverCandidate = firstNonEmpty(
                            meta.getString(MediaMetadata.METADATA_KEY_ALBUM_ART_URI),
                            meta.getString(MediaMetadata.METADATA_KEY_ART_URI),
                            meta.getString(MediaMetadata.METADATA_KEY_DISPLAY_ICON_URI)
                    );
                    String safeCover = isSafeTrustedArtworkUrl(coverCandidate) ? coverCandidate : "";
                    String openUrl = buildPlatformSearchUrl(platform, title, artist);
                    boolean apple = PLATFORM_APPLE_MUSIC.equals(platform);
                    best = new LiveTrack(title, artist, album, pkg, platform, safeCover, openUrl, apple, null, playing);
                }
            }
            return best;
        } catch (SecurityException se) {
            LocketPatchesLogger.debug("LiveMusic", "MediaSessionManager access not yet granted");
            return null;
        } catch (Throwable t) {
            LocketPatchesLogger.warn("LiveMusic", "Failed to inspect active media sessions: " + t.getMessage());
            return null;
        }
    }

    private static LiveTrack readFromBroadcastSnapshot(long nowMs) {
        BroadcastSnapshot snap = lastBroadcast;
        if (snap == null) {
            return null;
        }
        long age = Math.max(0L, nowMs - snap.updatedAtMs);
        long ttl = snap.playing ? BROADCAST_PLAYING_TTL_MS : BROADCAST_PAUSED_TTL_MS;
        if (age > ttl) {
            return null;
        }
        String platform = classifyPlatform(snap.packageName);
        String openUrl = buildPlatformSearchUrl(platform, snap.title, snap.artist);
        return new LiveTrack(
                snap.title,
                snap.artist,
                snap.album,
                snap.packageName,
                platform,
                "",
                openUrl,
                PLATFORM_APPLE_MUSIC.equals(platform),
                null,
                snap.playing
        );
    }

    // -------------------------------------------------------------------------
    // Keyless HTTPS iTunes Search enrichment (bounded LRU, short negative TTL)
    // -------------------------------------------------------------------------

    private static EnrichedMeta fetchItunesEnrichmentCached(String title, String artist) {
        if (title == null || title.trim().isEmpty()) {
            return null;
        }
        String key = (title.trim().toLowerCase(Locale.US) + "|"
                + (artist != null ? artist.trim().toLowerCase(Locale.US) : ""));
        long now = System.currentTimeMillis();
        synchronized (ENRICH_CACHE_LOCK) {
            CachedEnrichment cached = ENRICH_CACHE.get(key);
            if (cached != null) {
                long ttl = cached.meta != null ? ITUNES_POSITIVE_CACHE_TTL_MS : ITUNES_NEGATIVE_CACHE_TTL_MS;
                if ((now - cached.fetchedAtMs) < ttl) {
                    return cached.meta;
                }
            }
        }
        ItunesLookupResult res = queryItunesSearch(title, artist);
        if (res.cacheable) {
            synchronized (ENRICH_CACHE_LOCK) {
                ENRICH_CACHE.put(key, new CachedEnrichment(res.meta, System.currentTimeMillis()));
            }
        }
        return res.meta;
    }

    private static final Pattern YT_NOISE_BRACKETS = Pattern.compile(
            "(?i)\\s*[(\\[\\{]\\s*(?:official\\s*(?:music\\s*)?(?:video|mv|audio|lyric(?:s)?\\s*video|visualizer)|"
                    + "music\\s*video|lyric(?:s)?\\s*video|lyrics?|mv|audio|visualizer|hd|hq|4k|explicit|clean|"
                    + "video\\s*oficial|audio\\s*oficial|ch[ií]nh\\s*th[uứ]c|prod\\.?[^)\\]\\}]{0,40})\\s*[)\\]\\}]");
    private static final Pattern FEAT_BRACKETS = Pattern.compile(
            "(?i)\\s*[(\\[\\{]\\s*(?:feat\\.?|ft\\.?|featuring|with)\\s+[^)\\]\\}]{1,60}[)\\]\\}]");
    private static final Pattern FEAT_TRAILING = Pattern.compile(
            "(?i)\\s+(?:feat\\.?|ft\\.?|featuring)\\s+.+$");
    private static final Pattern CHANNEL_SUFFIX = Pattern.compile(
            "(?i)\\b(?:official|vevo|music|channel|entertainment|records|studio|media|tv|vietnam|vn)\\b");
    private static final String[] EXCLUDED_DERIVATIVE_TAGS = {
            "karaoke", "instrumental", "tribute", "ringtone", "8 bit", "8bit", "music box", "lullaby",
            "cover", "piano version", "guitar version"
    };
    private static final String[] VERSION_MODIFIER_TAGS = {
            "remix", "sped up", "speed up", "slowed", "nightcore", "acoustic", "cover", "mashup",
            "lofi", "lo fi", "live"
    };

    private static ItunesLookupResult queryItunesSearch(String title, String artist) {
        String cleanTitle = stripTitleForSearch(title);
        String cleanArtist = isGenericPlatformArtist(artist) ? "" : stripArtistNoise(artist);
        String primaryArtist = extractPrimaryArtist(cleanArtist);
        if (cleanTitle.isEmpty()) {
            return new ItunesLookupResult(true, null);
        }
        String localCountry = resolveDeviceStorefrontCountry();
        boolean anyNetworkSuccess = false;

        // 1. Primary query on device storefront (e.g. VN for Vietnamese tracks on Apple Music Vietnam)
        String q1 = primaryArtist.isEmpty() ? cleanTitle : (cleanTitle + " " + primaryArtist);
        ItunesLookupResult r1 = executeItunesQuery(q1, localCountry, title, artist);
        if (r1.cacheable) {
            anyNetworkSuccess = true;
            if (r1.meta != null) {
                return r1;
            }
        }

        // 2. Fallback to US storefront when local storefront differs (catches global catalog tracks)
        if (!"US".equals(localCountry)) {
            ItunesLookupResult r2 = executeItunesQuery(q1, "US", title, artist);
            if (r2.cacheable) {
                anyNetworkSuccess = true;
                if (r2.meta != null) {
                    return r2;
                }
            }
        }

        // 3. Fallback title-only query when YouTube Music artist is a channel/uploader name
        //    (still strictly gated by title + artist verification in parseItunesResponse).
        if (!primaryArtist.isEmpty() && !q1.equals(cleanTitle)) {
            ItunesLookupResult r3 = executeItunesQuery(cleanTitle, localCountry, title, artist);
            if (r3.cacheable) {
                anyNetworkSuccess = true;
                if (r3.meta != null) {
                    return r3;
                }
            }
        }

        return new ItunesLookupResult(anyNetworkSuccess, null);
    }

    private static ItunesLookupResult executeItunesQuery(
            String query, String country, String wantedTitle, String wantedArtist) {
        HttpURLConnection conn = null;
        try {
            String urlStr = "https://itunes.apple.com/search?term="
                    + URLEncoder.encode(query, "UTF-8")
                    + "&entity=song&limit=10&country=" + country;
            conn = (HttpURLConnection) new URL(urlStr).openConnection();
            conn.setRequestMethod("GET");
            conn.setConnectTimeout(ITUNES_CONNECT_TIMEOUT_MS);
            conn.setReadTimeout(ITUNES_READ_TIMEOUT_MS);
            conn.setInstanceFollowRedirects(false);
            conn.setRequestProperty("User-Agent", USER_AGENT);
            conn.setRequestProperty("Accept", "application/json");
            int status = conn.getResponseCode();
            if (status < 200 || status >= 300) {
                return new ItunesLookupResult(false, null);
            }
            InputStream stream = conn.getInputStream();
            if (stream == null) {
                return new ItunesLookupResult(false, null);
            }
            StringBuilder sb = new StringBuilder(4096);
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(stream, StandardCharsets.UTF_8))) {
                char[] buf = new char[1024];
                int n;
                int total = 0;
                while ((n = reader.read(buf)) > 0 && total < 98_304) {
                    sb.append(buf, 0, n);
                    total += n;
                }
            }
            return new ItunesLookupResult(true, parseItunesResponse(sb.toString(), wantedTitle, wantedArtist));
        } catch (Throwable t) {
            LocketPatchesLogger.debug("LiveMusic", "iTunes artwork lookup skipped: " + t.getMessage());
            return new ItunesLookupResult(false, null);
        } finally {
            if (conn != null) {
                conn.disconnect();
            }
        }
    }

    static String resolveDeviceStorefrontCountry() {
        try {
            String cc = Locale.getDefault().getCountry();
            if (cc != null && cc.length() == 2
                    && cc.charAt(0) >= 'A' && cc.charAt(0) <= 'Z'
                    && cc.charAt(1) >= 'A' && cc.charAt(1) <= 'Z') {
                return cc;
            }
        } catch (Throwable ignored) {
        }
        return "US";
    }

    /**
     * Pure-JVM parser picking ONLY an accurately verified iTunes song match with strict Apple CDN
     * host checks. Never accepts an artist-only mismatch (fixes GitHub Issue #19: wrong song
     * preview played when YouTube Music title does not match iTunes result).
     */
    static EnrichedMeta parseItunesResponse(String json, String wantedTitle, String wantedArtist) {
        if (json == null || json.isEmpty()) {
            return null;
        }
        try {
            JSONObject root = new JSONObject(json);
            JSONArray results = root.optJSONArray("results");
            if (results == null || results.length() == 0) {
                return null;
            }
            String effTitleRaw = wantedTitle == null ? "" : wantedTitle;
            String effArtistRaw = isGenericPlatformArtist(wantedArtist) ? "" : (wantedArtist == null ? "" : wantedArtist);

            // Handle YouTube Music uploads formatted as "Artist - Song Title (Official MV)" (hyphen, en-dash, em-dash)
            String[] dashSeps = { " - ", " \u2013 ", " \u2014 " };
            int dashIdx = -1;
            for (String sep : dashSeps) {
                int idx = effTitleRaw.indexOf(sep);
                if (idx > 1 && idx + sep.length() < effTitleRaw.length()) {
                    dashIdx = idx;
                    break;
                }
            }
            if (dashIdx > 1) {
                String left = effTitleRaw.substring(0, dashIdx).trim();
                String right = effTitleRaw.substring(dashIdx + 3).trim();
                if (effArtistRaw.isEmpty() || artistTokensOverlap(normalizeMatchToken(left), normalizeMatchToken(effArtistRaw))) {
                    if (effArtistRaw.isEmpty()) {
                        effArtistRaw = left;
                    }
                    effTitleRaw = right;
                }
            }

            String wantFullFold = normalizeMatchToken(effTitleRaw);
            String wantTitle = normalizeMatchToken(stripTitleForMatching(effTitleRaw));
            if (wantTitle.isEmpty()) {
                return null;
            }
            List<String> wantTitleTokens = splitTokens(wantTitle);
            String wantArtist = normalizeMatchToken(stripArtistNoise(effArtistRaw));
            String wantPrimaryArtist = normalizeMatchToken(extractPrimaryArtist(stripArtistNoise(effArtistRaw)));
            boolean requireArtist = !wantArtist.isEmpty() && !looksLikeUploaderChannel(effArtistRaw);

            JSONObject bestObj = null;
            int bestScore = Integer.MIN_VALUE;
            for (int i = 0; i < results.length(); i++) {
                JSONObject item = results.optJSONObject(i);
                if (item == null) {
                    continue;
                }
                String candTitleRaw = item.optString("trackName", "");
                String candArtistRaw = item.optString("artistName", "");
                String candFullFold = normalizeMatchToken(candTitleRaw);
                String candTitle = normalizeMatchToken(stripTitleForMatching(candTitleRaw));
                String candArtist = normalizeMatchToken(candArtistRaw);
                if (candTitle.isEmpty()) {
                    continue;
                }

                // 1. HARD TITLE GATE — never accept a song whose title does not genuinely match!
                int titleScore = scoreTitleMatch(wantTitle, wantTitleTokens, candTitle);
                if (titleScore <= 0) {
                    continue;
                }

                // 2. HARD DERIVATIVE & VERSION GUARD — reject karaoke/instrumental/tribute/cover/remix/live mismatches
                if (hasUnwantedDerivativeTag(wantFullFold, candFullFold, candArtist)) {
                    continue;
                }
                if (hasVersionModifierMismatch(wantFullFold, candFullFold)) {
                    continue;
                }
                int versionPenalty = 0;

                // 3. HARD ARTIST VERIFICATION GATE — prevent playing a different artist's song with the same title
                int artistScore = scoreArtistMatch(wantArtist, wantPrimaryArtist, candArtist, candFullFold);
                if (requireArtist && artistScore <= 0) {
                    continue;
                }

                int totalScore = titleScore + artistScore + versionPenalty;
                String previewCand = item.optString("previewUrl", "").trim();
                if (previewCand.startsWith("http://")) {
                    previewCand = "https://" + previewCand.substring("http://".length());
                }
                if (isSafeAppleCdnUrl(previewCand)) {
                    totalScore += 12; // Prefer preview-capable version of the exact verified song
                }
                if (i == 0) {
                    totalScore += 1;
                }
                int minRequired = requireArtist ? 70 : 75;
                if (totalScore >= minRequired && totalScore > bestScore) {
                    bestScore = totalScore;
                    bestObj = item;
                }
            }
            if (bestObj == null) {
                return null;
            }
            String art = firstNonEmpty(
                    bestObj.optString("artworkUrl100", ""),
                    bestObj.optString("artworkUrl60", "")
            );
            if (!art.isEmpty()) {
                art = art.replace("100x100bb", "600x600bb").replace("60x60bb", "600x600bb");
                if (art.startsWith("http://")) {
                    art = "https://" + art.substring("http://".length());
                }
            }
            String preview = bestObj.optString("previewUrl", "").trim();
            if (preview.startsWith("http://")) {
                preview = "https://" + preview.substring("http://".length());
            }
            String safeArt = isSafeAppleCdnUrl(art) ? art : null;
            String safePreview = isSafeAppleCdnUrl(preview) ? preview : null;
            if (safeArt == null && safePreview == null) {
                return null;
            }
            return new EnrichedMeta(safeArt, safePreview);
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static int scoreTitleMatch(String wantTitle, List<String> wantTokens, String candTitle) {
        if (candTitle.equals(wantTitle)) {
            return 100;
        }
        List<String> candTokens = splitTokens(candTitle);
        if (wantTokens.isEmpty() || candTokens.isEmpty()) {
            return 0;
        }
        Set<String> candSet = new HashSet<>(candTokens);
        int shared = 0;
        for (String t : wantTokens) {
            if (candSet.contains(t)) {
                shared++;
            }
        }
        if (shared == 0) {
            if (wantTokens.size() == 1 && candTokens.size() == 1
                    && wantTitle.length() >= 5 && candTitle.length() >= 5
                    && (candTitle.startsWith(wantTitle) || wantTitle.startsWith(candTitle))) {
                return 60;
            }
            return 0;
        }
        double wantCov = (double) shared / (double) wantTokens.size();
        double candCov = (double) shared / (double) candTokens.size();
        if (wantCov >= 0.99 && candCov >= 0.60) {
            return 85;
        }
        if (wantCov >= 0.75 && candCov >= 0.60) {
            return 72;
        }
        if (wantCov >= 0.65 && candCov >= 0.50 && (shared >= 2 || wantTitle.length() >= 5)) {
            return 55;
        }
        return 0;
    }

    private static int scoreArtistMatch(String wantArtist, String wantPrimary, String candArtist, String candTitleFold) {
        if (wantArtist.isEmpty() || candArtist.isEmpty()) {
            return 0;
        }
        if (candArtist.equals(wantArtist) || (!wantPrimary.isEmpty() && candArtist.equals(wantPrimary))) {
            return 50;
        }
        if (wantArtist.length() >= 3 && (candArtist.contains(wantArtist) || wantArtist.contains(candArtist))) {
            return 38;
        }
        if (wantPrimary.length() >= 3 && (candArtist.contains(wantPrimary) || wantPrimary.contains(candArtist))) {
            return 34;
        }
        if (artistTokensOverlap(wantArtist, candArtist)) {
            return 28;
        }
        if (wantPrimary.length() >= 4 && candTitleFold.contains(wantPrimary)) {
            return 20;
        }
        return 0;
    }

    private static boolean artistTokensOverlap(String a, String b) {
        List<String> ta = splitTokens(a);
        List<String> tb = splitTokens(b);
        if (ta.isEmpty() || tb.isEmpty()) {
            return false;
        }
        Set<String> setB = new HashSet<>(tb);
        int shared = 0;
        for (String t : ta) {
            if (t.length() >= 2 && setB.contains(t)) {
                shared++;
            }
        }
        return shared > 0 && ((double) shared / (double) Math.min(ta.size(), tb.size())) >= 0.5;
    }

    private static boolean containsWordPhrase(String normalizedText, String phrase) {
        if (normalizedText == null || phrase == null || normalizedText.isEmpty() || phrase.isEmpty()) {
            return false;
        }
        String paddedText = " " + normalizedText + " ";
        String paddedPhrase = " " + phrase + " ";
        return paddedText.contains(paddedPhrase);
    }

    private static boolean hasUnwantedDerivativeTag(String wantFull, String candFull, String candArtist) {
        for (String tag : EXCLUDED_DERIVATIVE_TAGS) {
            boolean candHas = containsWordPhrase(candFull, tag) || containsWordPhrase(candArtist, tag);
            if (candHas && !containsWordPhrase(wantFull, tag)) {
                return true;
            }
        }
        return false;
    }

    private static boolean hasVersionModifierMismatch(String wantFull, String candFull) {
        for (String tag : VERSION_MODIFIER_TAGS) {
            boolean w = containsWordPhrase(wantFull, tag);
            boolean c = containsWordPhrase(candFull, tag);
            if (w != c) {
                return true;
            }
        }
        return false;
    }

    private static boolean looksLikeUploaderChannel(String rawArtist) {
        if (rawArtist == null || rawArtist.trim().isEmpty()) {
            return true;
        }
        String stripped = CHANNEL_SUFFIX.matcher(normalizeMatchToken(rawArtist)).replaceAll("").trim();
        return stripped.isEmpty();
    }

    static String stripTitleForSearch(String raw) {
        if (raw == null) {
            return "";
        }
        String s = raw.trim();
        int pipe = s.indexOf('|');
        if (pipe > 2) {
            s = s.substring(0, pipe).trim();
        }
        s = YT_NOISE_BRACKETS.matcher(s).replaceAll("").trim();
        return s.replaceAll("\\s+", " ").trim();
    }

    static String stripTitleForMatching(String raw) {
        String s = stripTitleForSearch(raw);
        s = FEAT_BRACKETS.matcher(s).replaceAll("").trim();
        s = FEAT_TRAILING.matcher(s).replaceAll("").trim();
        return s.replaceAll("\\s+", " ").trim();
    }

    private static String stripArtistNoise(String raw) {
        if (raw == null) {
            return "";
        }
        String s = cleanArtistName(raw, null);
        s = s.replaceAll("(?i)\\s+(?:vevo|official)$", "").trim();
        return s;
    }

    private static String extractPrimaryArtist(String artist) {
        if (artist == null || artist.isEmpty()) {
            return "";
        }
        String[] parts = artist.split("(?i)\\s*(?:,|&|/|•|·|\\bfeat\\.?\\b|\\bft\\.?\\b|\\bx\\b)\\s*");
        for (String p : parts) {
            String t = p.trim();
            if (!t.isEmpty()) {
                return t;
            }
        }
        return artist.trim();
    }

    private static List<String> splitTokens(String norm) {
        List<String> out = new ArrayList<>();
        if (norm == null || norm.isEmpty()) {
            return out;
        }
        int start = -1;
        for (int i = 0; i <= norm.length(); i++) {
            boolean ws = (i == norm.length()) || Character.isWhitespace(norm.charAt(i));
            if (ws) {
                if (start >= 0) {
                    out.add(norm.substring(start, i));
                    start = -1;
                }
            } else if (start < 0) {
                start = i;
            }
        }
        return out;
    }

    // -------------------------------------------------------------------------
    // 1-Tap Bilingual Permission & Music Source Prompt (AppLock/Insets/Leak Safe)
    // -------------------------------------------------------------------------

    /** Launches Android's Notification Access settings screen so the user can grant live music access. */
    public static void openNotificationListenerSettings(Context context) {
        if (context == null) {
            return;
        }
        try {
            Intent intent = new Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS);
            if (!(context instanceof Activity)) {
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            }
            context.startActivity(intent);
        } catch (Throwable t) {
            Toast.makeText(
                    context.getApplicationContext() != null ? context.getApplicationContext() : context,
                    LocketI18n.tr(
                            "Mở Cài đặt Android → Quyền truy cập thông báo → bật Locket Live Now Playing",
                            "Open Android Settings → Notification access → enable Locket Live Now Playing"
                    ),
                    Toast.LENGTH_LONG
            ).show();
        }
    }

    /**
     * Shown on {@code MainActivity} when the user taps "Now Playing" while Live Mode is active
     * and Notification Access has not been granted yet.
     *
     * @param onCustomTrackSaved invoked immediately if the user opens Studio and saves a custom track
     */
    public static void showPermissionOrChoiceSheet(
            Activity activity,
            Runnable onChooseStockProvider,
            Runnable onCustomTrackSaved,
            Runnable onDismissWithoutStock
    ) {
        if (!LocketTheme.isActivityAlive(activity)
                || LocketAppLock.isLocked()
                || LocketPanicShield.isShieldActive()) {
            if (onDismissWithoutStock != null) {
                onDismissWithoutStock.run();
            }
            return;
        }
        activity.runOnUiThread(() -> {
            final AtomicBoolean settled = new AtomicBoolean(false);
            final Runnable settleDismiss = () -> {
                if (settled.compareAndSet(false, true) && onDismissWithoutStock != null) {
                    onDismissWithoutStock.run();
                }
            };
            if (!LocketTheme.isActivityAlive(activity)
                    || LocketAppLock.isLocked()
                    || LocketPanicShield.isShieldActive()) {
                settleDismiss.run();
                return;
            }
            Dialog existing = activeChoiceDialogRef.get();
            if (existing != null && existing.isShowing()) {
                settleDismiss.run();
                return;
            }

            Dialog dialog = null;
            try {
                final LocketTheme theme = new LocketTheme(activity);
                final int accent = LocketAccentColorEngine.getActiveAccentArgb();
                final Dialog dlg = new Dialog(activity, android.R.style.Theme_Translucent_NoTitleBar);
                dialog = dlg;
                dlg.requestWindowFeature(Window.FEATURE_NO_TITLE);
                dlg.setCanceledOnTouchOutside(true);
                dlg.setOnDismissListener(d -> {
                    LocketPatchesEntry.unregisterDialog(dlg);
                    if (activeChoiceDialogRef.get() == dlg) {
                        activeChoiceDialogRef.clear();
                    }
                    settleDismiss.run();
                });

                FrameLayout backdrop = new FrameLayout(activity);
                backdrop.setBackgroundColor(LocketTheme.COLOR_BACKDROP);
                backdrop.setOnClickListener(v -> dlg.dismiss());

                LinearLayout sheet = new LinearLayout(activity);
                sheet.setOrientation(LinearLayout.VERTICAL);
                sheet.setPadding(theme.dp(20), theme.dp(14), theme.dp(20), theme.dp(28));
                GradientDrawable sheetBg = new GradientDrawable();
                sheetBg.setColor(LocketTheme.COLOR_SHEET_BG);
                float r = theme.dp(24);
                sheetBg.setCornerRadii(new float[]{r, r, r, r, 0, 0, 0, 0});
                sheet.setBackground(sheetBg);
                sheet.setOnClickListener(v -> {});
                backdrop.addView(sheet, new FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.BOTTOM));

                LocketSheetComponents.applyBottomInsets(
                        backdrop, sheet, theme.dp(20), theme.dp(14), theme.dp(20), theme.dp(28), false);

                View handle = new View(activity);
                GradientDrawable hBg = new GradientDrawable();
                hBg.setColor(0x4DFFFFFF);
                hBg.setCornerRadius(theme.dp(3));
                handle.setBackground(hBg);
                LinearLayout.LayoutParams hlp = new LinearLayout.LayoutParams(theme.dp(40), theme.dp(4));
                hlp.gravity = Gravity.CENTER_HORIZONTAL;
                hlp.bottomMargin = theme.dp(14);
                sheet.addView(handle, hlp);

                TextView heading = new TextView(activity);
                heading.setText(LocketI18n.tr(
                        "🎵 Nhạc Đang Phát (YouTube Music / Universal)",
                        "🎵 Live Now Playing (YouTube Music / Universal)"
                ));
                heading.setTextColor(Color.WHITE);
                heading.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
                heading.setTypeface(Typeface.DEFAULT_BOLD);
                sheet.addView(heading);

                TextView desc = new TextView(activity);
                desc.setText(LocketI18n.tr(
                        "Bật quyền 'Locket Live Now Playing' trong Quyền truy cập thông báo để tự lấy bài đang nghe từ YouTube Music, Spotify, SoundCloud, Zing MP3...\n\n🔒 Chỉ đọc tên bài hát đang phát — tuyệt đối không đọc tin nhắn hay thông báo cá nhân.\n💡 Android 13+: nếu nút bị mờ, vào Thông tin ứng dụng Locket → ⋮ → Cho phép cài đặt bị hạn chế.",
                        "Enable 'Locket Live Now Playing' in Notification Access to auto-detect live tracks from YouTube Music, Spotify, SoundCloud, Apple Music & more.\n\n🔒 Reads active media metadata only — never reads or stores personal notifications.\n💡 Android 13+: if greyed out, open Locket App info → ⋮ → Allow restricted settings."
                ));
                desc.setTextColor(LocketTheme.COLOR_WHITE_60);
                desc.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
                LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                dlp.topMargin = theme.dp(8);
                dlp.bottomMargin = theme.dp(16);
                sheet.addView(desc, dlp);

                // Button 1: Grant Notification Access (1-tap)
                TextView enableBtn = buildSheetButton(
                        activity,
                        theme,
                        LocketI18n.tr("🔓 Bật quyền đọc nhạc trực tiếp (1 chạm)", "🔓 Enable Live Music Access (1 Tap)"),
                        accent,
                        Color.BLACK
                );
                enableBtn.setOnClickListener(v -> {
                    settleDismiss.run();
                    dlg.dismiss();
                    openNotificationListenerSettings(activity);
                });
                sheet.addView(enableBtn, buttonParams(theme, 10));

                // Button 2: Connect Stock Spotify / Apple Music
                TextView stockBtn = buildSheetButton(
                        activity,
                        theme,
                        LocketI18n.tr("🎧 Kết nối Spotify / Apple Music (Gốc)", "🎧 Connect Spotify / Apple Music (Stock)"),
                        0xFF282830,
                        Color.WHITE
                );
                stockBtn.setOnClickListener(v -> {
                    if (settled.compareAndSet(false, true) && onChooseStockProvider != null) {
                        onChooseStockProvider.run();
                    }
                    dlg.dismiss();
                });
                sheet.addView(stockBtn, buttonParams(theme, 10));

                // Button 3: Open Custom Music Studio (defers promise settlement so Save applies immediately!)
                TextView studioBtn = buildSheetButton(
                        activity,
                        theme,
                        LocketI18n.tr("✨ Mở Studio chọn / Fake bài hát", "✨ Open Custom / Fake Song Studio"),
                        0xFF1F1F26,
                        LocketTheme.COLOR_WHITE_60
                );
                studioBtn.setOnClickListener(v -> {
                    if (!LocketTheme.isActivityAlive(activity)
                            || LocketAppLock.isLocked()
                            || LocketPanicShield.isShieldActive()) {
                        settleDismiss.run();
                        dlg.dismiss();
                        return;
                    }
                    // Hand off settlement responsibility to LocketMusicSpooferDialog before dismissing choice sheet.
                    final AtomicBoolean handedOff = new AtomicBoolean(false);
                    try {
                        LocketMusicSpooferDialog studio = new LocketMusicSpooferDialog(activity, theme, () -> {
                            if (LocketMusicSpoofer.isCustomOverrideEnabled()
                                    && settled.compareAndSet(false, true)
                                    && onCustomTrackSaved != null) {
                                onCustomTrackSaved.run();
                            }
                        });
                        studio.setOnDismissListener(sd -> settleDismiss.run());
                        handedOff.set(true);
                        // Prevent choice sheet dismiss from firing settleDismiss prematurely while Studio is open.
                        dlg.setOnDismissListener(d -> {
                            LocketPatchesEntry.unregisterDialog(dlg);
                            if (activeChoiceDialogRef.get() == dlg) {
                                activeChoiceDialogRef.clear();
                            }
                        });
                        dlg.dismiss();
                        studio.show();
                    } catch (Throwable ex) {
                        if (!handedOff.get()) {
                            dlg.dismiss();
                        }
                        settleDismiss.run();
                    }
                });
                sheet.addView(studioBtn, buttonParams(theme, 0));

                dlg.setContentView(backdrop);
                // Configure window (incl. FLAG_SECURE + registerDialog) BEFORE show().
                LocketSheetComponents.configureEdgeToEdgeWindow(dlg, false);
                activeChoiceDialogRef = new WeakReference<>(dlg);
                dlg.show();
                backdrop.requestApplyInsets();
            } catch (Throwable t) {
                if (dialog != null) {
                    LocketPatchesEntry.unregisterDialog(dialog);
                    if (activeChoiceDialogRef.get() == dialog) {
                        activeChoiceDialogRef.clear();
                    }
                }
                LocketPatchesLogger.warn("LiveMusic", "Failed to show music permission sheet: " + t.getMessage());
                settleDismiss.run();
            }
        });
    }

    private static TextView buildSheetButton(Activity act, LocketTheme theme, String text, int bgColor, int fgColor) {
        TextView tv = new TextView(act);
        tv.setText(text);
        tv.setTextColor(fgColor);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        tv.setTypeface(Typeface.DEFAULT_BOLD);
        tv.setGravity(Gravity.CENTER);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(bgColor);
        bg.setCornerRadius(theme.dp(15));
        tv.setBackground(bg);
        return tv;
    }

    private static LinearLayout.LayoutParams buttonParams(LocketTheme theme, int bottomDp) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, theme.dp(46));
        lp.bottomMargin = theme.dp(bottomDp);
        return lp;
    }

    // -------------------------------------------------------------------------
    // Pure-JVM classification, scoring, sanitization & strict URI/CDN helpers
    // -------------------------------------------------------------------------

    static boolean isExcludedNonMusicPackage(String packageName) {
        if (packageName == null || packageName.isEmpty()) {
            return false;
        }
        String pkg = packageName.toLowerCase(Locale.US);
        for (String token : EXCLUDED_NON_MUSIC_PKG_TOKENS) {
            if (pkg.contains(token)) {
                return true;
            }
        }
        return false;
    }

    static String classifyPlatform(String packageName) {
        if (packageName == null || packageName.isEmpty()) {
            return PLATFORM_UNIVERSAL;
        }
        String pkg = packageName.toLowerCase(Locale.US);
        if (pkg.contains("youtube.music") || pkg.contains("vanced.music") || pkg.contains("rvx.music")
                || pkg.contains("ytmusic") || pkg.contains("youtube")) {
            return PLATFORM_YOUTUBE_MUSIC;
        }
        if (pkg.contains("spotify")) {
            return PLATFORM_SPOTIFY;
        }
        if (pkg.contains("apple.android.music") || pkg.contains("apple.music")) {
            return PLATFORM_APPLE_MUSIC;
        }
        if (pkg.contains("soundcloud")) {
            return PLATFORM_SOUNDCLOUD;
        }
        return PLATFORM_UNIVERSAL;
    }

    static String inferPlatformDisplayName(String platform) {
        if (PLATFORM_YOUTUBE_MUSIC.equals(platform)) {
            return "YouTube Music";
        }
        if (PLATFORM_SPOTIFY.equals(platform)) {
            return "Spotify";
        }
        if (PLATFORM_APPLE_MUSIC.equals(platform)) {
            return "Apple Music";
        }
        if (PLATFORM_SOUNDCLOUD.equals(platform)) {
            return "SoundCloud";
        }
        return "Now Playing";
    }

    static int scoreMediaCandidate(String packageName, boolean playing, boolean paused, boolean hasArtist) {
        int score = playing ? 100 : (paused ? 20 : 5);
        String pkg = packageName != null ? packageName.toLowerCase(Locale.US) : "";
        if (pkg.contains("youtube.music") || pkg.contains("spotify") || pkg.contains("apple.android.music")
                || pkg.contains("soundcloud") || pkg.contains("zing.mp3") || pkg.contains("nhaccuatui")
                || pkg.contains("deezer") || pkg.contains("tidal") || pkg.contains("amazon.mp3")
                || pkg.contains("audioplayer") || pkg.contains("miui.player") || pkg.contains("samsung.android.app.music")
                || pkg.contains("ytmusic")) {
            score += 40;
        } else if (pkg.contains("youtube") || pkg.contains("vlc") || pkg.contains("music")) {
            score += 20;
        } else if (isExcludedNonMusicPackage(pkg)) {
            score -= 100;
        }
        if (hasArtist) {
            score += 10;
        }
        return score;
    }

    /**
     * Builds a safe HTTPS search URL matching Locket's allowlisted {@code isValidMusicUrl} domains
     * ({@code open.spotify.com}, {@code music.apple.com}, {@code music.youtube.com}, {@code soundcloud.com}).
     */
    public static String buildPlatformSearchUrl(String platform, String title, String artist) {
        String cleanTitle = cleanTrackTitle(title);
        String cleanArtist = isGenericPlatformArtist(artist) ? "" : cleanArtistName(artist, null);
        String query = cleanArtist.isEmpty() ? cleanTitle : (cleanTitle + " " + cleanArtist);
        if (".".equals(query) || "..".equals(query)) {
            query = "";
        }
        String encoded = urlEncode(query);
        if (PLATFORM_APPLE_MUSIC.equals(platform)) {
            return encoded.isEmpty() ? "https://music.apple.com" : "https://music.apple.com/search?term=" + encoded;
        }
        if (PLATFORM_SPOTIFY.equals(platform)) {
            return encoded.isEmpty() ? "https://open.spotify.com" : "https://open.spotify.com/search/" + encoded.replace("+", "%20");
        }
        if (PLATFORM_SOUNDCLOUD.equals(platform)) {
            return encoded.isEmpty() ? "https://soundcloud.com" : "https://soundcloud.com/search?q=" + encoded;
        }
        return encoded.isEmpty() ? "https://music.youtube.com" : "https://music.youtube.com/search?q=" + encoded;
    }

    static String cleanTrackTitle(String raw) {
        return stripControlAndBidi(boundRaw(raw), 72);
    }

    static String cleanAlbumName(String raw) {
        return stripControlAndBidi(boundRaw(raw), 64);
    }

    static String cleanArtistName(String rawArtist, String album) {
        String clean = stripControlAndBidi(boundRaw(rawArtist), 96);
        if (clean.isEmpty()) {
            return "";
        }
        if (clean.endsWith(" - Topic") && clean.length() > 8) {
            clean = clean.substring(0, clean.length() - 8).trim();
        }
        String safeAlbum = cleanAlbumName(album);
        if (!safeAlbum.isEmpty()) {
            String bulletSuffix = " \u00B7 " + safeAlbum;
            if (clean.endsWith(bulletSuffix) && clean.length() > bulletSuffix.length()) {
                clean = clean.substring(0, clean.length() - bulletSuffix.length()).trim();
            }
        }
        if (clean.length() > 64) {
            clean = clean.substring(0, 64).trim();
        }
        return clean;
    }

    private static String boundRaw(String raw) {
        if (raw == null || raw.isEmpty()) {
            return "";
        }
        return raw.length() > MAX_RAW_IPC_CHARS ? raw.substring(0, MAX_RAW_IPC_CHARS) : raw;
    }

    private static String stripControlAndBidi(String raw, int maxLen) {
        if (raw == null || raw.isEmpty()) {
            return "";
        }
        StringBuilder sb = new StringBuilder(Math.min(raw.length(), maxLen + 8));
        for (int i = 0; i < raw.length(); i++) {
            char ch = raw.charAt(i);
            if (ch < 0x20 || ch == 0x7F) {
                sb.append(' ');
            } else if ((ch >= '\u202A' && ch <= '\u202E') || (ch >= '\u2066' && ch <= '\u2069')) {
                continue;
            } else {
                sb.append(ch);
            }
        }
        String clean = sb.toString().replaceAll("\\s+", " ").trim();
        if (clean.length() > maxLen) {
            int cut = maxLen;
            if (cut > 0 && Character.isHighSurrogate(clean.charAt(cut - 1))) {
                cut--;
            }
            clean = clean.substring(0, cut).trim();
        }
        return clean;
    }

    /**
     * Strict HTTPS URI validator: requires {@code https} scheme, zero userinfo, non-empty public
     * DNS hostname (rejects IP literals, localhost, whitespace/control chars), and length <= 512.
     */
    static boolean isSafeHttpsUrl(String url) {
        return parseSafeHttpsHost(url) != null;
    }

    private static String parseSafeHttpsHost(String url) {
        if (url == null) {
            return null;
        }
        String t = url.trim();
        if (t.length() < 12 || t.length() > 512) {
            return null;
        }
        for (int i = 0; i < t.length(); i++) {
            char ch = t.charAt(i);
            if (ch <= 0x20 || ch == 0x7F) {
                return null;
            }
        }
        try {
            URI uri = new URI(t);
            if (!"https".equalsIgnoreCase(uri.getScheme())) {
                return null;
            }
            if (uri.getRawUserInfo() != null) {
                return null;
            }
            String host = uri.getHost();
            if (host == null || host.isEmpty() || !host.contains(".")) {
                return null;
            }
            String lower = host.toLowerCase(Locale.US);
            if ("localhost".equals(lower) || lower.endsWith(".local") || lower.endsWith(".internal")
                    || lower.contains(":") || isIpv4Literal(lower)) {
                return null;
            }
            return lower;
        } catch (Exception ignored) {
            return null;
        }
    }

    private static boolean isIpv4Literal(String host) {
        for (int i = 0; i < host.length(); i++) {
            char ch = host.charAt(i);
            if ((ch < '0' || ch > '9') && ch != '.') {
                return false;
            }
        }
        return true;
    }

    /** Restricts iTunes Search API artwork/preview URLs strictly to Apple CDN hosts. */
    static boolean isSafeAppleCdnUrl(String url) {
        String host = parseSafeHttpsHost(url);
        if (host == null) {
            return false;
        }
        return host.endsWith(".mzstatic.com")
                || host.endsWith(".itunes.apple.com")
                || host.endsWith(".apple.com");
    }

    /** Restricts MediaSession artwork URLs to trusted music-service image CDNs (blocks tracking pixels). */
    static boolean isSafeTrustedArtworkUrl(String url) {
        String host = parseSafeHttpsHost(url);
        if (host == null) {
            return false;
        }
        return "lh3.googleusercontent.com".equals(host)
                || host.endsWith(".googleusercontent.com")
                || "i.ytimg.com".equals(host)
                || host.endsWith(".ytimg.com")
                || "i.scdn.co".equals(host)
                || host.endsWith(".scdn.co")
                || host.endsWith(".mzstatic.com")
                || "i1.sndcdn.com".equals(host)
                || host.endsWith(".sndcdn.com");
    }

    private static boolean isHighResTrustedCoverUrl(String url) {
        String host = parseSafeHttpsHost(url);
        if (host == null) {
            return false;
        }
        return "lh3.googleusercontent.com".equals(host)
                || "i.scdn.co".equals(host)
                || (host.endsWith(".mzstatic.com") && url.contains("600x600"));
    }

    private static boolean isGenericPlatformArtist(String artist) {
        if (artist == null) {
            return true;
        }
        String a = artist.trim();
        return a.isEmpty() || "YouTube Music".equalsIgnoreCase(a) || "Now Playing".equalsIgnoreCase(a);
    }

    private static String inferPackageFromAction(String action) {
        if (action == null) {
            return "";
        }
        if (action.startsWith("com.spotify.music.")) {
            return "com.spotify.music";
        }
        if (action.startsWith("com.soundcloud.android.")) {
            return "com.soundcloud.android";
        }
        if (action.startsWith("com.miui.player.")) {
            return "com.miui.player";
        }
        if (action.startsWith("com.samsung.")) {
            return "com.samsung.android.app.music";
        }
        return "";
    }

    private static String normalizeMatchToken(String raw) {
        if (raw == null || raw.isEmpty()) {
            return "";
        }
        String nfd = Normalizer.normalize(raw, Normalizer.Form.NFD);
        StringBuilder sb = new StringBuilder(nfd.length());
        for (int i = 0; i < nfd.length(); i++) {
            char ch = nfd.charAt(i);
            if (Character.getType(ch) == Character.NON_SPACING_MARK) {
                continue;
            }
            if (ch == '\u0111' || ch == '\u0110') {
                sb.append('d');
            } else if (ch == '\u0131' || ch == '\u0130') {
                sb.append('i');
            } else if (Character.isLetterOrDigit(ch)) {
                sb.append(Character.toLowerCase(ch));
            } else {
                sb.append(' ');
            }
        }
        return sb.toString().replaceAll("\\s+", " ").trim();
    }

    private static String urlEncode(String s) {
        if (s == null || s.trim().isEmpty()) {
            return "";
        }
        try {
            return URLEncoder.encode(s.trim(), "UTF-8");
        } catch (Exception ignored) {
            return "";
        }
    }

    private static String firstNonEmpty(String... values) {
        for (String v : values) {
            if (v != null && !v.trim().isEmpty()) {
                return v.trim();
            }
        }
        return "";
    }
}
