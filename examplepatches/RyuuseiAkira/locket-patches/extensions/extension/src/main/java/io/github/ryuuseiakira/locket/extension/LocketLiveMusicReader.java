// extensions/extension/src/main/java/io/github/ryuuseiakira/locket/extension/LocketLiveMusicReader.java
// Java / Android API 26+ / Universal non-root Live Now Playing detector (YT Music, ReVanced, Spotify, SoundCloud, Apple Music)
//
// Upstream concept & attribution (GPL-3.0):
// - k4z3x0r/kazexor-patches (Non-root MediaSession + passive broadcast + iTunes Search API enrichment concept)

package io.github.ryuuseiakira.locket.extension;

import android.app.Activity;
import android.app.Dialog;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.graphics.drawable.GradientDrawable;
import android.media.MediaMetadata;
import android.media.session.MediaController;
import android.media.session.PlaybackState;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.lang.ref.WeakReference;
import java.lang.reflect.Method;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.text.Normalizer;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.regex.Pattern;

/**
 * Detects currently playing music without root using two cooperative layers:
 * <ol>
 *   <li><b>Primary:</b> Android {@code MediaSessionManager.getActiveSessions} backed by
 *       {@link LocketMediaListenerService} — works with YouTube Music, ReVanced / RVX YouTube Music,
 *       Spotify, Apple Music, SoundCloud, Zing MP3, NhacCuaTui, Poweramp, VLC, and standard players
 *       while excluding browsers, chat, and social apps.</li>
 *   <li><b>Zero-permission passive fallback:</b> standard Android music metadata broadcasts
 *       ({@code metachanged}, {@code metadatachanged}) when Notification Access is not yet granted.</li>
 * </ol>
 *
 * <p>Enriches live tracks with HD album cover art and 30-second audio previews via the keyless
 * HTTPS iTunes Search API (bounded 64-entry LRU cache, strict HTTPS CDN allowlist, 2.5s timeout).
 */
@SuppressWarnings("unused")
public final class LocketLiveMusicReader {

    public static final String PLATFORM_YOUTUBE_MUSIC = "youtube_music";
    public static final String PLATFORM_SPOTIFY = "spotify";
    public static final String PLATFORM_APPLE_MUSIC = "apple_music";
    public static final String PLATFORM_SOUNDCLOUD = "soundcloud";

    private static final int ITUNES_TIMEOUT_MS = 2_500;
    private static final int MAX_ITUNES_BODY_BYTES = 128 * 1024;
    private static final int MAX_BROADCAST_FIELD_LEN = 200;
    private static final int MAX_ENRICH_CACHE = 64;
    private static final long PASSIVE_TRACK_TTL_MS = 20L * 60L * 1000L;
    private static final long PAUSED_SESSION_TTL_MS = 5L * 60L * 1000L;
    private static final String DEFAULT_COVER_URL = "";
    private static volatile Handler cachedMainHandler;

    private static final String[] TRUSTED_CDN_EXACT_HOSTS = {
            "mzstatic.com",
            "apple.com",
            "scdn.co",
            "i.scdn.co",
            "googleusercontent.com",
            "ytimg.com",
            "sndcdn.com"
    };

    private static final String[] TRUSTED_CDN_SUBDOMAIN_SUFFIXES = {
            ".mzstatic.com",
            ".apple.com",
            ".scdn.co",
            ".googleusercontent.com",
            ".ytimg.com",
            ".sndcdn.com"
    };

    private static final String[] PASSIVE_BROADCAST_ACTIONS = {
            "com.android.music.metachanged",
            "com.android.music.playstatechanged",
            "com.spotify.music.metadatachanged",
            "com.spotify.music.playbackstatechanged",
            "com.apple.android.music.metachanged",
            "com.miui.player.metachanged",
            "com.samsung.sec.android.MusicPlayer.metachanged",
            "com.htc.music.metachanged"
    };

    /** Immutable normalized live track returned to {@link LocketOverlayFallback}. */
    public static final class LiveTrack {
        public final String title;
        public final String artist;
        public final String coverUrl;
        public final String openUrl;
        public final String platform;
        public final boolean isAppleMusic;
        public final String previewUrl;

        public LiveTrack(
                String title,
                String artist,
                String coverUrl,
                String openUrl,
                String platform,
                boolean isAppleMusic,
                String previewUrl
        ) {
            this.title = title != null ? title : "";
            this.artist = artist != null ? artist : "";
            this.coverUrl = coverUrl != null ? coverUrl : "";
            this.openUrl = openUrl != null ? openUrl : "";
            this.platform = platform != null ? platform : PLATFORM_SPOTIFY;
            this.isAppleMusic = isAppleMusic;
            this.previewUrl = previewUrl;
        }
    }

    private static final class RawSnapshot {
        final String packageName;
        final String title;
        final String artist;
        final String artUri;
        final boolean playing;
        final long updatedAtMs;

        RawSnapshot(String packageName, String title, String artist, String artUri, boolean playing, long updatedAtMs) {
            this.packageName = packageName != null ? packageName : "";
            this.title = title != null ? title : "";
            this.artist = artist != null ? artist : "";
            this.artUri = artUri != null ? artUri : "";
            this.playing = playing;
            this.updatedAtMs = updatedAtMs;
        }
    }

    private static final class ItunesMetadata {
        final String coverUrl;
        final String previewUrl;
        final String trackViewUrl;

        ItunesMetadata(String coverUrl, String previewUrl, String trackViewUrl) {
            this.coverUrl = coverUrl;
            this.previewUrl = previewUrl;
            this.trackViewUrl = trackViewUrl;
        }
    }

    private static final AtomicBoolean passiveReceiverRegistered = new AtomicBoolean(false);
    private static final Object TRACK_LOCK = new Object();
    private static volatile RawSnapshot lastSessionSnapshot;
    private static volatile RawSnapshot lastBroadcastSnapshot;

    private static final Map<String, ItunesMetadata> ITUNES_CACHE =
            new LinkedHashMap<String, ItunesMetadata>(32, 0.75f, true) {
                @Override
                protected boolean removeEldestEntry(Map.Entry<String, ItunesMetadata> eldest) {
                    return size() > MAX_ENRICH_CACHE;
                }
            };

    private static WeakReference<ChoiceSheetDialog> activeChoiceDialogRef;

    private LocketLiveMusicReader() {
    }

    /** Registers passive Android music metadata broadcast receiver once (idempotent, API 26–35 safe). */
    public static void ensurePassiveReceiverRegistered(Context context) {
        if (context == null || !passiveReceiverRegistered.compareAndSet(false, true)) {
            return;
        }
        Context app = context.getApplicationContext();
        Context target = app != null ? app : context;
        IntentFilter filter = new IntentFilter();
        for (String action : PASSIVE_BROADCAST_ACTIONS) {
            filter.addAction(action);
        }
        BroadcastReceiver receiver = new BroadcastReceiver() {
            @Override
            public void onReceive(Context ctx, Intent intent) {
                if (intent == null) {
                    return;
                }
                String title = clampBroadcastField(firstNonEmpty(
                        intent.getStringExtra("track"),
                        intent.getStringExtra("title")
                ));
                boolean hasPlayingExtra = intent.hasExtra("playing");
                boolean playing = intent.getBooleanExtra("playing", true);
                if (title.isEmpty()) {
                    if (hasPlayingExtra && !playing) {
                        synchronized (TRACK_LOCK) {
                            RawSnapshot prev = lastBroadcastSnapshot;
                            if (prev != null && prev.playing) {
                                lastBroadcastSnapshot = new RawSnapshot(
                                        prev.packageName,
                                        prev.title,
                                        prev.artist,
                                        prev.artUri,
                                        false,
                                        System.currentTimeMillis()
                                );
                            }
                        }
                    }
                    return;
                }
                String artist = clampBroadcastField(firstNonEmpty(
                        intent.getStringExtra("artist"),
                        intent.getStringExtra("albumArtist")
                ));
                String action = intent.getAction() != null ? intent.getAction() : "";
                String pkg = action.contains("spotify")
                        ? "com.spotify.music"
                        : (action.contains("apple") ? "com.apple.android.music" : "com.android.music");
                synchronized (TRACK_LOCK) {
                    lastBroadcastSnapshot = new RawSnapshot(
                            pkg,
                            title,
                            artist,
                            "",
                            playing,
                            System.currentTimeMillis()
                    );
                }
            }
        };
        try {
            if (Build.VERSION.SDK_INT >= 33) {
                // Context.RECEIVER_EXPORTED == 2 (reflective so it compiles on any compileSdk >= 26).
                Method reg = Context.class.getMethod(
                        "registerReceiver",
                        BroadcastReceiver.class,
                        IntentFilter.class,
                        int.class
                );
                reg.invoke(target, receiver, filter, Integer.valueOf(2));
            } else {
                target.registerReceiver(receiver, filter);
            }
        } catch (Throwable t) {
            passiveReceiverRegistered.set(false);
            LocketPatchesLogger.debug("LiveMusic", "Passive receiver skipped: " + t.getMessage());
        }
    }

    /** Updates cached live session snapshot from {@link LocketMediaListenerService}. */
    static void updateFromControllers(List<MediaController> controllers) {
        RawSnapshot best = pickBestControllerSnapshot(controllers);
        synchronized (TRACK_LOCK) {
            if (best != null) {
                lastSessionSnapshot = best;
            } else if (lastSessionSnapshot != null && lastSessionSnapshot.playing) {
                RawSnapshot prev = lastSessionSnapshot;
                lastSessionSnapshot = new RawSnapshot(
                        prev.packageName, prev.title, prev.artist, prev.artUri, false, System.currentTimeMillis()
                );
            }
        }
    }

    /** Updates cached live session snapshot from a single {@link MediaController.Callback}. */
    static void onControllerMetadataUpdate(String packageName, MediaMetadata metadata, PlaybackState state) {
        if (packageName == null || LocketMediaListenerService.isPrivacyBlockedPackage(packageName) || metadata == null) {
            return;
        }
        RawSnapshot snap = extractSnapshot(packageName, metadata, state);
        if (snap != null && !snap.title.isEmpty()) {
            synchronized (TRACK_LOCK) {
                RawSnapshot cur = lastSessionSnapshot;
                if (cur == null || snap.playing || !cur.playing || packageName.equals(cur.packageName)) {
                    lastSessionSnapshot = snap;
                }
            }
        }
    }

    /** Returns a brief preview string of the currently detected live track for Settings UI, or {@code ""}. */
    public static String getCurrentLivePreviewLabel(Context context) {
        RawSnapshot snap = resolveBestRawSnapshot(context);
        if (snap == null || snap.title.isEmpty()) {
            return "";
        }
        return snap.artist.isEmpty() ? snap.title : (snap.title + " \u2014 " + snap.artist);
    }

    /**
     * Detects the best currently playing track on the device and enriches it with HD cover art
     * and 30-second audio preview via keyless iTunes Search API. Must run on a background thread.
     */
    public static LiveTrack detectAndEnrichLiveTrack(Context context) {
        RawSnapshot snap = resolveBestRawSnapshot(context);
        if (snap == null || snap.title.isEmpty()) {
            return null;
        }
        String title = snap.title;
        String artist = snap.artist.isEmpty() ? "Now Playing" : snap.artist;
        String platform = classifyPlatform(snap.packageName);
        boolean isApple = PLATFORM_APPLE_MUSIC.equals(platform);

        ItunesMetadata enriched = lookupItunesCached(title, artist);
        String coverUrl = "";
        if (isTrustedHttpsUrl(snap.artUri)) {
            coverUrl = snap.artUri;
        }
        if (coverUrl.isEmpty() && enriched != null && isTrustedHttpsUrl(enriched.coverUrl)) {
            coverUrl = enriched.coverUrl;
        }
        if (coverUrl.isEmpty()) {
            coverUrl = DEFAULT_COVER_URL;
        }

        String previewUrl = (enriched != null && isTrustedHttpsUrl(enriched.previewUrl))
                ? enriched.previewUrl
                : null;
        String openUrl;
        if (isApple && enriched != null && isTrustedHttpsUrl(enriched.trackViewUrl)) {
            openUrl = enriched.trackViewUrl;
        } else {
            openUrl = buildPlatformSearchUrl(platform, title, artist);
        }
        return new LiveTrack(title, artist, coverUrl, openUrl, platform, isApple, previewUrl);
    }

    /** Builds a clean HTTPS deep/search URL matching {@code isValidMusicUrl} allowlist. */
    public static String buildPlatformSearchUrl(String platform, String title, String artist) {
        String query = (title + " " + (artist != null ? artist : "")).trim();
        String encoded;
        try {
            encoded = URLEncoder.encode(query, "UTF-8").replace("+", "%20");
        } catch (Exception ignored) {
            encoded = "";
        }
        String norm = platform != null ? platform.trim().toLowerCase(Locale.US) : PLATFORM_SPOTIFY;
        if (PLATFORM_YOUTUBE_MUSIC.equals(norm)) {
            return "https://music.youtube.com/search?q=" + encoded;
        }
        if (PLATFORM_APPLE_MUSIC.equals(norm)) {
            return "https://music.apple.com/search?term=" + encoded;
        }
        if (PLATFORM_SOUNDCLOUD.equals(norm)) {
            return "https://soundcloud.com/search?q=" + encoded;
        }
        return "https://open.spotify.com/search/" + encoded;
    }

    /** Maps a music player package name to its normalized platform identifier. */
    static String classifyPlatform(String packageName) {
        if (packageName == null) {
            return PLATFORM_SPOTIFY;
        }
        String lower = packageName.toLowerCase(Locale.US);
        if (lower.contains("youtube.music") || lower.contains("vanced.music")
                || lower.contains("revanced.android.apps.youtube.music")
                || lower.contains("rvx") || lower.contains("ytmusic")) {
            return PLATFORM_YOUTUBE_MUSIC;
        }
        if (lower.contains("apple.android.music")) {
            return PLATFORM_APPLE_MUSIC;
        }
        if (lower.contains("soundcloud")) {
            return PLATFORM_SOUNDCLOUD;
        }
        if (lower.contains("spotify")) {
            return PLATFORM_SPOTIFY;
        }
        return PLATFORM_YOUTUBE_MUSIC;
    }

    static boolean isTrustedHttpsUrl(String raw) {
        if (raw == null || raw.trim().isEmpty()) {
            return false;
        }
        String trimmed = raw.trim();
        if (!trimmed.startsWith("https://")) {
            return false;
        }
        try {
            URI uri = new URI(trimmed);
            if (!"https".equalsIgnoreCase(uri.getScheme())) {
                return false;
            }
            if (uri.getUserInfo() != null) {
                return false;
            }
            int port = uri.getPort();
            if (port != -1 && port != 443) {
                return false;
            }
            String host = uri.getHost();
            if (host == null || host.isEmpty()) {
                return false;
            }
            String lower = host.toLowerCase(Locale.US);
            for (String exact : TRUSTED_CDN_EXACT_HOSTS) {
                if (lower.equals(exact)) {
                    return true;
                }
            }
            for (String suffix : TRUSTED_CDN_SUBDOMAIN_SUFFIXES) {
                if (lower.endsWith(suffix)) {
                    return true;
                }
            }
        } catch (Throwable ignored) {
        }
        return false;
    }

    /**
     * Shows a compact dark 3-choice sheet when Notification Access is not yet granted:
     * Grant Notification Access / Use Custom Track / Use Stock Spotify or Apple Music.
     */
    public static void showPermissionOrChoiceSheet(
            final Activity activity,
            final Runnable onStock,
            final Runnable onCustom,
            final Runnable onCancel
    ) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
            if (onCancel != null) {
                onCancel.run();
            }
            return;
        }
        Handler main = resolveMainHandler();
        if (main == null) {
            if (onCancel != null) {
                onCancel.run();
            }
            return;
        }
        main.post(new Runnable() {
            @Override
            public void run() {
                if (activity.isFinishing() || activity.isDestroyed()) {
                    if (onCancel != null) {
                        onCancel.run();
                    }
                    return;
                }
                ChoiceSheetDialog existing = activeChoiceDialogRef != null ? activeChoiceDialogRef.get() : null;
                if (existing != null && existing.isShowing()) {
                    try {
                        existing.dismiss();
                    } catch (RuntimeException ignored) {
                    }
                }
                ChoiceSheetDialog dialog = new ChoiceSheetDialog(activity, onStock, onCustom, onCancel);
                activeChoiceDialogRef = new WeakReference<>(dialog);
                dialog.show();
            }
        });
    }

    private static RawSnapshot resolveBestRawSnapshot(Context context) {
        List<MediaController> liveControllers = LocketMediaListenerService.queryActiveSessions(context);
        RawSnapshot best = pickBestControllerSnapshot(liveControllers);
        boolean hasCustomFallback = LocketMusicSpooferDialog.hasCustomTrack();
        if (best != null) {
            synchronized (TRACK_LOCK) {
                lastSessionSnapshot = best;
            }
            if (best.playing || !hasCustomFallback) {
                return best;
            }
            return null;
        }
        long now = System.currentTimeMillis();
        RawSnapshot cached;
        RawSnapshot bcast;
        synchronized (TRACK_LOCK) {
            cached = lastSessionSnapshot;
            bcast = lastBroadcastSnapshot;
        }
        if (cached != null && cached.playing && (now - cached.updatedAtMs) < PASSIVE_TRACK_TTL_MS) {
            return cached;
        }
        if (bcast != null && bcast.playing && (now - bcast.updatedAtMs) < PASSIVE_TRACK_TTL_MS) {
            return bcast;
        }
        return null;
    }

    private static RawSnapshot pickBestControllerSnapshot(List<MediaController> controllers) {
        if (controllers == null || controllers.isEmpty()) {
            return null;
        }
        RawSnapshot playingPick = null;
        RawSnapshot pausedPick = null;
        long nowElapsed = 0L;
        try {
            nowElapsed = android.os.SystemClock.elapsedRealtime();
        } catch (Throwable ignored) {
        }
        for (MediaController controller : controllers) {
            if (controller == null) {
                continue;
            }
            String pkg = controller.getPackageName();
            if (LocketMediaListenerService.isPrivacyBlockedPackage(pkg)) {
                continue;
            }
            PlaybackState state = controller.getPlaybackState();
            RawSnapshot snap = extractSnapshot(pkg, controller.getMetadata(), state);
            if (snap == null || snap.title.isEmpty()) {
                continue;
            }
            if (snap.playing) {
                if (playingPick == null) {
                    playingPick = snap;
                }
            } else if (pausedPick == null) {
                boolean recentPause = true;
                if (state != null && nowElapsed > 0L) {
                    long lastUpdate = state.getLastPositionUpdateTime();
                    if (lastUpdate > 0L && (nowElapsed - lastUpdate) > PAUSED_SESSION_TTL_MS) {
                        recentPause = false;
                    }
                }
                if (recentPause) {
                    pausedPick = snap;
                }
            }
        }
        return playingPick != null ? playingPick : pausedPick;
    }

    private static RawSnapshot extractSnapshot(String packageName, MediaMetadata meta, PlaybackState state) {
        if (meta == null) {
            return null;
        }
        String title = firstNonEmpty(
                meta.getString(MediaMetadata.METADATA_KEY_TITLE),
                meta.getString(MediaMetadata.METADATA_KEY_DISPLAY_TITLE)
        );
        if (title.isEmpty()) {
            return null;
        }
        String artist = firstNonEmpty(
                meta.getString(MediaMetadata.METADATA_KEY_ARTIST),
                meta.getString(MediaMetadata.METADATA_KEY_ALBUM_ARTIST),
                meta.getString(MediaMetadata.METADATA_KEY_DISPLAY_SUBTITLE)
        );
        String artUri = firstNonEmpty(
                meta.getString(MediaMetadata.METADATA_KEY_ALBUM_ART_URI),
                meta.getString(MediaMetadata.METADATA_KEY_ART_URI),
                meta.getString(MediaMetadata.METADATA_KEY_DISPLAY_ICON_URI)
        );
        boolean playing = state != null && (state.getState() == PlaybackState.STATE_PLAYING
                || state.getState() == PlaybackState.STATE_BUFFERING);
        return new RawSnapshot(packageName, title, artist, artUri, playing, System.currentTimeMillis());
    }

    private static ItunesMetadata lookupItunesCached(String title, String artist) {
        String key = (title + "|" + artist).toLowerCase(Locale.US);
        synchronized (ITUNES_CACHE) {
            ItunesMetadata cached = ITUNES_CACHE.get(key);
            if (cached != null) {
                return cached;
            }
        }
        ItunesMetadata fetched = fetchItunesMetadata(title, artist);
        if (fetched != null) {
            synchronized (ITUNES_CACHE) {
                ITUNES_CACHE.put(key, fetched);
            }
        }
        return fetched;
    }

    private static final int ITUNES_RESULT_LIMIT = 8;
    private static final Pattern BRACKET_NOISE = Pattern.compile("\\s*[(\\[\\{][^)\\]\\}]*[)\\]\\}]");
    private static final Pattern FEAT_SPLIT = Pattern.compile("(?i)\\s+(?:feat\\.?|ft\\.?|featuring)\\b.*$");
    private static final Pattern CHANNEL_SUFFIX = Pattern.compile(
            "(?i)\\b(?:official|vevo|music|channel|entertainment|records|studio|media|tv|vietnam|vn|topic)\\b");
    private static final String[] DERIVATIVE_TAGS = {
            "karaoke", "instrumental", "tribute", "ringtone", "8 bit", "8bit", "music box", "lullaby",
            "cover", "piano version", "guitar version", "remix", "sped up", "speed up", "slowed",
            "nightcore", "acoustic", "mashup", "lofi", "lo fi", "live"
    };

    private static ItunesMetadata fetchItunesMetadata(String title, String artist) {
        HttpURLConnection conn = null;
        try {
            String term = (title + " " + artist).trim();
            String urlStr = "https://itunes.apple.com/search?media=music&entity=song&limit="
                    + ITUNES_RESULT_LIMIT + "&term=" + URLEncoder.encode(term, "UTF-8");
            conn = (HttpURLConnection) new URL(urlStr).openConnection();
            conn.setRequestMethod("GET");
            conn.setInstanceFollowRedirects(false);
            conn.setConnectTimeout(ITUNES_TIMEOUT_MS);
            conn.setReadTimeout(ITUNES_TIMEOUT_MS);
            conn.setRequestProperty("Accept", "application/json");
            if (conn.getResponseCode() != 200) {
                return null;
            }
            InputStream stream = conn.getInputStream();
            if (stream == null) {
                return null;
            }
            ByteArrayOutputStream baos = new ByteArrayOutputStream(2048);
            byte[] buf = new byte[4096];
            int total = 0;
            int n;
            try (InputStream in = stream) {
                while ((n = in.read(buf)) != -1) {
                    if (n == 0) {
                        continue;
                    }
                    total += n;
                    if (total > MAX_ITUNES_BODY_BYTES) {
                        return null;
                    }
                    baos.write(buf, 0, n);
                }
            }
            JSONObject root = new JSONObject(new String(baos.toByteArray(), StandardCharsets.UTF_8));
            JSONArray results = root.optJSONArray("results");
            if (results == null || results.length() == 0) {
                return null;
            }
            int count = Math.min(results.length(), ITUNES_RESULT_LIMIT);
            String[] candTitles = new String[count];
            String[] candArtists = new String[count];
            for (int i = 0; i < count; i++) {
                JSONObject item = results.optJSONObject(i);
                candTitles[i] = item != null ? item.optString("trackName", "").trim() : "";
                candArtists[i] = item != null ? item.optString("artistName", "").trim() : "";
            }
            int bestIdx = selectBestItunesIndex(title, artist, candTitles, candArtists);
            if (bestIdx < 0) {
                return null;
            }
            JSONObject best = results.optJSONObject(bestIdx);
            if (best == null) {
                return null;
            }
            String art = best.optString("artworkUrl100", "").trim();
            if (!art.isEmpty()) {
                art = art.replace("100x100bb", "600x600bb");
            }
            String preview = best.optString("previewUrl", "").trim();
            String viewUrl = best.optString("trackViewUrl", "").trim();
            return new ItunesMetadata(
                    isTrustedHttpsUrl(art) ? art : null,
                    isTrustedHttpsUrl(preview) ? preview : null,
                    isTrustedHttpsUrl(viewUrl) ? viewUrl : null
            );
        } catch (Throwable t) {
            LocketPatchesLogger.debug("LiveMusic", "iTunes lookup skipped: " + t.getMessage());
            return null;
        } finally {
            if (conn != null) {
                conn.disconnect();
            }
        }
    }

    static int selectBestItunesIndex(
            String wantedTitle,
            String wantedArtist,
            String[] candTitles,
            String[] candArtists
    ) {
        if (wantedTitle == null || wantedTitle.trim().isEmpty()
                || candTitles == null || candArtists == null
                || candTitles.length == 0 || candTitles.length != candArtists.length) {
            return -1;
        }
        String effTitle = wantedTitle.trim();
        String effArtist = wantedArtist == null ? "" : wantedArtist.trim();
        for (String sep : new String[]{" - ", " \u2013 ", " \u2014 "}) {
            int dashIdx = effTitle.indexOf(sep);
            if (dashIdx > 1 && dashIdx + sep.length() < effTitle.length()) {
                String left = effTitle.substring(0, dashIdx).trim();
                String right = effTitle.substring(dashIdx + sep.length()).trim();
                boolean genericArtist = isGenericArtistLabel(effArtist);
                if (genericArtist || countTokenOverlap(stripArtistNoise(left), stripArtistNoise(effArtist)) > 0) {
                    if (genericArtist) {
                        effArtist = left;
                    }
                    effTitle = right;
                }
                break;
            }
        }

        String wantCore = stripTitleNoise(effTitle);
        if (wantCore.isEmpty()) {
            return -1;
        }
        String wantArtistCore = stripArtistNoise(effArtist);
        String wantAllFold = foldTokens(effTitle + " " + effArtist);
        Set<String> wantTokens = toTokenSet(wantCore);

        int bestIdx = -1;
        int bestScore = Integer.MIN_VALUE;
        for (int i = 0; i < candTitles.length; i++) {
            String cTitle = candTitles[i] == null ? "" : candTitles[i];
            String cArtist = candArtists[i] == null ? "" : candArtists[i];
            String candCore = stripTitleNoise(cTitle);
            if (candCore.isEmpty()) {
                continue;
            }
            String candAllFold = foldTokens(cTitle + " " + cArtist);
            boolean derivativeMismatch = false;
            for (String tag : DERIVATIVE_TAGS) {
                if (containsWholeTag(candAllFold, tag) != containsWholeTag(wantAllFold, tag)) {
                    derivativeMismatch = true;
                    break;
                }
            }
            if (derivativeMismatch) {
                continue;
            }

            int score = 0;
            if (wantCore.equals(candCore)) {
                score += 100;
            } else {
                Set<String> candTokens = toTokenSet(candCore);
                int overlap = countSetOverlap(wantTokens, candTokens);
                if (overlap * 4 < wantTokens.size() * 3 || overlap * 4 < candTokens.size() * 3) {
                    continue;
                }
                score += 60;
            }

            if (!wantArtistCore.isEmpty()) {
                String candArtistCore = stripArtistNoise(cArtist);
                if (wantArtistCore.equals(candArtistCore)) {
                    score += 30;
                } else if (countTokenOverlap(wantArtistCore, candArtistCore) > 0) {
                    score += 15;
                } else {
                    continue;
                }
            }

            if (score > bestScore) {
                bestScore = score;
                bestIdx = i;
            }
        }
        return bestIdx;
    }

    private static boolean isGenericArtistLabel(String artist) {
        String fold = foldTokens(artist);
        return fold.isEmpty() || "youtube".equals(fold) || "youtube music".equals(fold)
                || "soundcloud".equals(fold) || "spotify".equals(fold) || "unknown".equals(fold);
    }

    private static String stripTitleNoise(String raw) {
        String cleaned = raw == null ? "" : raw;
        cleaned = BRACKET_NOISE.matcher(cleaned).replaceAll(" ");
        cleaned = FEAT_SPLIT.matcher(cleaned).replaceAll(" ");
        String folded = foldTokens(cleaned);
        return folded.isEmpty() ? foldTokens(raw) : folded;
    }

    private static String stripArtistNoise(String raw) {
        String cleaned = raw == null ? "" : CHANNEL_SUFFIX.matcher(raw).replaceAll(" ");
        String folded = foldTokens(cleaned);
        return folded.isEmpty() ? foldTokens(raw) : folded;
    }

    private static String foldTokens(String raw) {
        if (raw == null || raw.isEmpty()) {
            return "";
        }
        String nfd = Normalizer.normalize(raw, Normalizer.Form.NFD);
        StringBuilder sb = new StringBuilder(nfd.length());
        for (int i = 0; i < nfd.length(); i++) {
            char c = nfd.charAt(i);
            if (Character.getType(c) == Character.NON_SPACING_MARK) {
                continue;
            }
            if (c == '\u0111' || c == '\u0110') {
                c = 'd';
            } else {
                c = Character.toLowerCase(c);
            }
            if (Character.isLetterOrDigit(c)) {
                sb.append(c);
            } else if (sb.length() > 0 && sb.charAt(sb.length() - 1) != ' ') {
                sb.append(' ');
            }
        }
        int end = sb.length();
        while (end > 0 && sb.charAt(end - 1) == ' ') {
            end--;
        }
        return sb.substring(0, end);
    }

    private static boolean containsWholeTag(String folded, String tag) {
        return !folded.isEmpty() && (" " + folded + " ").contains(" " + tag + " ");
    }

    private static Set<String> toTokenSet(String folded) {
        Set<String> set = new HashSet<>();
        if (folded.isEmpty()) {
            return set;
        }
        for (String tok : folded.split(" ")) {
            if (!tok.isEmpty()) {
                set.add(tok);
            }
        }
        return set;
    }

    private static int countTokenOverlap(String a, String b) {
        return countSetOverlap(toTokenSet(a), toTokenSet(b));
    }

    private static int countSetOverlap(Set<String> a, Set<String> b) {
        int count = 0;
        for (String tok : a) {
            if (b.contains(tok)) {
                count++;
            }
        }
        return count;
    }

    private static Handler resolveMainHandler() {
        Handler cached = cachedMainHandler;
        if (cached != null) {
            return cached;
        }
        try {
            Looper main = Looper.getMainLooper();
            if (main != null) {
                Handler h = new Handler(main);
                cachedMainHandler = h;
                return h;
            }
        } catch (RuntimeException ignored) {
        }
        return null;
    }

    static String clampBroadcastField(String raw) {
        if (raw == null) {
            return "";
        }
        String s = raw.trim();
        if (s.length() > MAX_BROADCAST_FIELD_LEN) {
            s = s.substring(0, MAX_BROADCAST_FIELD_LEN).trim();
        }
        return s;
    }

    private static String firstNonEmpty(String... values) {
        if (values == null) {
            return "";
        }
        for (String v : values) {
            if (v != null && !v.trim().isEmpty()) {
                return v.trim();
            }
        }
        return "";
    }

    /** Dark Locket-styled bottom sheet prompting for Notification Access, Custom Track, or Stock. */
    private static final class ChoiceSheetDialog extends LocketBaseSheetDialog {

        private final Runnable onStock;
        private final Runnable onCustom;
        private final Runnable onCancel;
        private boolean settled;

        ChoiceSheetDialog(Activity activity, Runnable onStock, Runnable onCustom, Runnable onCancel) {
            super(activity, null);
            this.onStock = onStock;
            this.onCustom = onCustom;
            this.onCancel = onCancel;
            setContentView(buildView());
        }

        @Override
        public void show() {
            if (hostActivity == null || hostActivity.isFinishing() || hostActivity.isDestroyed()) {
                settleCancel();
                return;
            }
            super.show();
        }

        @Override
        protected void onShowFailed(RuntimeException error) {
            clearActiveRef();
            settleCancel();
        }

        @Override
        protected void onSheetDismissed() {
            clearActiveRef();
            settleCancel();
        }

        private void clearActiveRef() {
            ChoiceSheetDialog cur = activeChoiceDialogRef != null ? activeChoiceDialogRef.get() : null;
            if (cur == this) {
                activeChoiceDialogRef = null;
            }
        }

        private void settleCancel() {
            if (!settled) {
                settled = true;
                if (onCancel != null) {
                    onCancel.run();
                }
            }
        }

        private View buildView() {
            FrameLayout root = new FrameLayout(hostActivity);
            root.setBackgroundColor(LocketTheme.COLOR_BACKDROP);
            root.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    dismiss();
                }
            });

            LinearLayout sheet = new LinearLayout(hostActivity);
            sheet.setOrientation(LinearLayout.VERTICAL);
            sheet.setBackground(theme.buildSheetBackground());
            sheet.setPadding(theme.dp(20), theme.dp(16), theme.dp(20), theme.dp(26));
            sheet.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    // consume
                }
            });

            TextView title = new TextView(hostActivity);
            title.setText("Now Playing Music Sync");
            title.setTextColor(LocketTheme.COLOR_WHITE);
            title.setTypeface(theme.fontBold);
            title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18f);
            sheet.addView(title);

            TextView sub = new TextView(hostActivity);
            sub.setText("Grant Notification Access once to auto-detect live songs from YouTube Music, ReVanced, Spotify & SoundCloud, or pick an option below.");
            sub.setTextColor(LocketTheme.COLOR_WHITE_60);
            sub.setTypeface(theme.fontMedium);
            sub.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
            sub.setPadding(0, theme.dp(6), 0, theme.dp(14));
            sheet.addView(sub);

            TextView grantBtn = buildButton("Grant Notification Access (Recommended)", LocketTheme.COLOR_GOLD, 0xFF101010);
            grantBtn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    settled = true;
                    if (onCancel != null) {
                        onCancel.run();
                    }
                    try {
                        Intent intent = new Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS);
                        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                        hostActivity.startActivity(intent);
                    } catch (Throwable ignored) {
                    }
                    dismiss();
                }
            });
            sheet.addView(grantBtn);

            if (LocketMusicSpooferDialog.hasCustomTrack()) {
                TextView customBtn = buildButton(
                        "Use Custom Track (" + LocketMusicSpooferDialog.getTitle() + ")",
                        LocketTheme.COLOR_CARD_BG,
                        LocketTheme.COLOR_WHITE
                );
                customBtn.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        settled = true;
                        if (onCustom != null) {
                            onCustom.run();
                        }
                        dismiss();
                    }
                });
                sheet.addView(customBtn);
            }

            TextView stockBtn = buildButton("Use Stock Spotify / Apple Music", LocketTheme.COLOR_CARD_BG, LocketTheme.COLOR_WHITE_60);
            stockBtn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    settled = true;
                    if (onStock != null) {
                        onStock.run();
                    }
                    dismiss();
                }
            });
            sheet.addView(stockBtn);

            FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    Gravity.BOTTOM
            );
            root.addView(sheet, lp);
            return root;
        }

        private TextView buildButton(String label, int bgColor, int fgColor) {
            TextView btn = new TextView(hostActivity);
            btn.setText(label);
            btn.setTextColor(fgColor);
            btn.setTypeface(theme.fontSemibold);
            btn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
            btn.setGravity(Gravity.CENTER);
            btn.setPadding(theme.dp(14), theme.dp(12), theme.dp(14), theme.dp(12));
            GradientDrawable bg = new GradientDrawable();
            bg.setColor(bgColor);
            bg.setCornerRadius(theme.dp(12));
            btn.setBackground(bg);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
            );
            lp.bottomMargin = theme.dp(8);
            btn.setLayoutParams(lp);
            return btn;
        }
    }
}
