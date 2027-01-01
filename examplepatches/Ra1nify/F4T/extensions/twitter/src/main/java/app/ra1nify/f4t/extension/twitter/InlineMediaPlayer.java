package app.ra1nify.f4t.extension.twitter;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Matrix;
import android.graphics.SurfaceTexture;
import android.media.AudioAttributes;
import android.media.AudioFocusRequest;
import android.media.AudioManager;
import android.media.MediaPlayer;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.net.Uri;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.Gravity;
import android.view.Surface;
import android.view.TextureView;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;

import app.ra1nify.f4t.extension.twitter.backend.BackendTypes;
import app.ra1nify.f4t.extension.twitter.backend.HarpyBackend;

import java.io.File;
import java.io.FileInputStream;
import java.lang.ref.WeakReference;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** Inline video/GIF autoplay coordinator. */
final class InlineMediaPlayer {

    private static final String TAG = "F4THarpy";
    private static final String PREFS = "f4t_harpy";
    private static final String CACHE_DIR_NAME = "harpy_media_play";
    private static final long CACHE_CAP_BYTES = 64L * 1024L * 1024L;
    private static final int CACHE_MAX_FILES = 80;
    private static final long PRUNE_INTERVAL_MS = 30_000L;

    private static final int MODE_ALWAYS = 0;
    private static final int MODE_WIFI = 1;
    private static final int MODE_NEVER = 2;

    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final ExecutorService BG = Executors.newSingleThreadExecutor();
    private static final Object CACHE_LOCK = new Object();
    private static volatile long lastPruneMs;

    private static final List<Candidate> PENDING_CANDIDATES = new ArrayList<>();
    private static final List<AttachedTile> ATTACHED_TILES = new ArrayList<AttachedTile>();
    private static final long CANDIDATE_RETRY_MS = 300L;
    private static final float MIN_VISIBLE_FRACTION = 0.5f;
    private static boolean candidateRetryScheduled;

    private static final class AttachedTile {
        final WeakReference<FrameLayout> tile;
        final WeakReference<ImageView> thumb;
        final String url;
        final boolean isGif;

        AttachedTile(FrameLayout tile, ImageView thumb, String url, boolean isGif) {
            this.tile = new WeakReference<FrameLayout>(tile);
            this.thumb = thumb != null ? new WeakReference<ImageView>(thumb) : null;
            this.url = url != null ? url : "";
            this.isGif = isGif;
        }
    }

    private static final class Candidate {
        final WeakReference<FrameLayout> tile;
        final WeakReference<ImageView> thumb;
        final String url;
        final boolean isGif;
        int attempts;

        Candidate(FrameLayout tile, ImageView thumb, String url, boolean isGif) {
            this.tile = new WeakReference<FrameLayout>(tile);
            this.thumb = thumb != null ? new WeakReference<ImageView>(thumb) : null;
            this.url = url != null ? url : "";
            this.isGif = isGif;
        }
    }

    private static final Runnable CANDIDATE_RETRY = new Runnable() {
        @Override
        public void run() {
            candidateRetryScheduled = false;
            List<Candidate> snapshot;
            synchronized (PENDING_CANDIDATES) {
                snapshot = new ArrayList<>(PENDING_CANDIDATES);
            }
            boolean keepRetrying = false;
            for (int i = 0; i < snapshot.size(); i++) {
                Candidate candidate = snapshot.get(i);
                FrameLayout tile = candidate.tile.get();
                if (tile == null || !tile.isAttachedToWindow() || !tile.isShown()) {
                    removeCandidate(candidate);
                    continue;
                }
                if (!isMostlyVisible(tile)) {
                    candidate.attempts++;
                    if (candidate.attempts >= 16) {
                        removeCandidate(candidate);
                    } else {
                        keepRetrying = true;
                    }
                    continue;
                }
                removeCandidate(candidate);
                attachIfEligible(tile,
                        candidate.thumb != null ? candidate.thumb.get() : null,
                        candidate.url, candidate.isGif);
            }
            if (keepRetrying && hasCandidates()) scheduleCandidateRetry();
        }
    };

    private static int generation;
    private static boolean releasing;

    private static WeakReference<FrameLayout> pendingTileRef;
    private static String pendingUrl;

    private static WeakReference<FrameLayout> activeTileRef;
    private static WeakReference<ImageView> activeThumbRef;
    private static TextureView activeTextureView;
    private static View.OnAttachStateChangeListener activeAttachListener;
    private static Surface activeSurface;
    private static MediaPlayer activePlayer;
    private static LocalVideoDecoder.Handle activeDecodeHandle;
    private static String activeUrl;
    private static boolean activePrepared;
    private static boolean activeStarted;
    private static boolean activeFrameRevealed;
    private static int activeVideoWidth;
    private static int activeVideoHeight;

    private static AudioManager activeAudioManager;
    private static AudioFocusRequest activeAudioFocusRequest;
    private static boolean hasAudioFocus;

    private static final AudioManager.OnAudioFocusChangeListener AUDIO_FOCUS_LISTENER =
            new AudioManager.OnAudioFocusChangeListener() {
                @Override
                public void onAudioFocusChange(int focusChange) {
                    if (focusChange == AudioManager.AUDIOFOCUS_LOSS
                            || focusChange == AudioManager.AUDIOFOCUS_LOSS_TRANSIENT) {
                        MAIN.post(new Runnable() {
                            @Override
                            public void run() {
                                MediaPlayer mp = activePlayer;
                                if (mp != null) {
                                    releaseActivePlayerOnly(false);
                                }
                            }
                        });
                    } else if (focusChange == AudioManager.AUDIOFOCUS_LOSS_TRANSIENT_CAN_DUCK) {
                        MAIN.post(new Runnable() {
                            @Override
                            public void run() {
                                MediaPlayer mp = activePlayer;
                                if (mp != null) {
                                    try {
                                        mp.setVolume(0.2f, 0.2f);
                                    } catch (Throwable ignored) {
                                    }
                                }
                            }
                        });
                    } else if (focusChange == AudioManager.AUDIOFOCUS_GAIN) {
                        MAIN.post(new Runnable() {
                            @Override
                            public void run() {
                                MediaPlayer mp = activePlayer;
                                if (mp != null) {
                                    try {
                                        mp.setVolume(1f, 1f);
                                    } catch (Throwable ignored) {
                                    }
                                }
                            }
                        });
                    }
                }
            };

    private static final class CacheEntry {
        final File file;
        final long lastModified;
        final long length;

        CacheEntry(File file, long lastModified, long length) {
            this.file = file;
            this.lastModified = lastModified;
            this.length = length;
        }
    }

    private InlineMediaPlayer() {
    }

    /** Returns whether autoplay is allowed. */
    static boolean shouldAutoplay(Context context, boolean isGif) {
        if (context == null) return false;
        SharedPreferences prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        if (prefs.getBoolean("dataSaver", false)) {
            return false;
        }
        int mode = isGif
                ? prefs.getInt("autoplayGifsMode", MODE_WIFI)
                : prefs.getInt("autoplayVideosMode", MODE_NEVER);
        if (mode == MODE_ALWAYS) return true;
        if (mode == MODE_WIFI) return isOnWifi(context);
        return false;
    }

    /** Returns start-muted preference. */
    static boolean startVideoMuted(Context context) {
        if (context == null) return false;
        SharedPreferences prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        return prefs.getBoolean("startVideoMuted", false);
    }

    /** Attaches inline playback to a media tile when autoplay is allowed. */
    static void attachIfEligible(final FrameLayout tile, final ImageView thumbView,
                                 final String url, final boolean isGif) {
        if (tile == null) return;
        final Context context = tile.getContext();
        if (context == null) return;

        if (url == null || url.isEmpty() || !shouldAutoplay(context, isGif)) {
            removeCandidatesForTile(tile);
            detachFromTile(tile);
            return;
        }

        if (isAlreadyActiveFor(tile, url) || isAlreadyPendingFor(tile, url)) {
            removeCandidatesForTile(tile);
            return;
        }

        if (!isMostlyVisible(tile)) {
            enqueueCandidate(tile, thumbView, url, isGif);
            return;
        }
        removeCandidatesForTile(tile);

        final int gen = ++generation;
        pendingTileRef = new WeakReference<FrameLayout>(tile);
        pendingUrl = url;
        final WeakReference<FrameLayout> tileRef = new WeakReference<FrameLayout>(tile);
        final WeakReference<ImageView> thumbRef =
                thumbView != null ? new WeakReference<ImageView>(thumbView) : null;

        final boolean muted = isGif || startVideoMuted(context);
        final File cacheDir = getCacheDir(context);

        if (url.startsWith("file://") || url.startsWith("/")) {
            final String path = url.startsWith("file://") ? Uri.parse(url).getPath() : url;
            if (path == null || path.isEmpty()) {
                clearPendingIfMatches(gen);
                restoreThumb(thumbView);
                return;
            }
            BG.execute(new Runnable() {
                @Override
                public void run() {
                    final File local = new File(path);
                    final String magic = local.isFile() && local.length() > 0L
                            ? MediaResolver.sniffMagicKind(local) : "error";
                    MAIN.post(new Runnable() {
                        @Override
                        public void run() {
                            if (gen != generation) return;
                            handleLocalFile(tileRef.get(), thumbRef != null ? thumbRef.get() : null,
                                    local, cacheDir, url, magic, isGif, muted, gen);
                        }
                    });
                }
            });
            return;
        }

        if (!url.startsWith("http://") && !url.startsWith("https://")) {
            clearPendingIfMatches(gen);
            restoreThumb(thumbView);
            return;
        }

        final File target = new File(cacheDir, cacheKeyForUrl(url) + ".mp4");
        BG.execute(new Runnable() {
            @Override
            public void run() {
                if (!cacheDir.exists()) {
                    cacheDir.mkdirs();
                }
                final String cachedMagic;
                synchronized (CACHE_LOCK) {
                    if (target.isFile() && target.length() > 0L) {
                        String m = MediaResolver.sniffMagicKind(target);
                        if (!"error".equals(m)) {
                            target.setLastModified(System.currentTimeMillis());
                            cachedMagic = m;
                        } else {
                            if (gen == generation) {
                                deleteIfCacheFile(target, cacheDir);
                            }
                            cachedMagic = null;
                        }
                    } else {
                        cachedMagic = null;
                    }
                }
                MAIN.post(new Runnable() {
                    @Override
                    public void run() {
                        if (gen != generation) return;
                        FrameLayout t = tileRef.get();
                        ImageView th = thumbRef != null ? thumbRef.get() : null;
                        if (cachedMagic != null) {
                            handleLocalFile(t, th, target, cacheDir, url,
                                    cachedMagic, isGif, muted, gen);
                            return;
                        }
                        if (isStreamableRemoteVideo(url)) {
                            // Stream public media; decode locally on error.
                            playInTile(t, th, null, cacheDir, url, isGif, muted, gen, true);
                            return;
                        }
                        startRemoteDownload(tileRef, thumbRef, target, cacheDir,
                                url, isGif, muted, gen);
                    }
                });
            }
        });
    }

    /** Remote mp4s from the video CDN can stream progressively; other endpoints need sniffing. */
    private static boolean isStreamableRemoteVideo(String url) {
        return MediaResolver.isPlayableVideoUrl(url)
                && url.contains("video.twimg.com/");
    }

    private static void startRemoteDownload(final WeakReference<FrameLayout> tileRef,
                                            final WeakReference<ImageView> thumbRef,
                                            final File target, final File cacheDir,
                                            final String url, final boolean isGif,
                                            final boolean muted, final int gen) {
        if (!HarpyBackend.isInstalled() || HarpyBackend.get() == null
                || HarpyBackend.get().media() == null) {
            Log.w(TAG, "inline media prefetch skipped: backend media service unavailable");
            clearPendingIfMatches(gen);
            restoreThumb(thumbRef != null ? thumbRef.get() : null);
            return;
        }

        HarpyBackend.get().media().downloadToFile(url, target,
                new BackendTypes.Callback<BackendTypes.BinaryDownloadResult>() {
                    @Override
                    public void onSuccess(final BackendTypes.BinaryDownloadResult res) {
                        BG.execute(new Runnable() {
                            @Override
                            public void run() {
                                final String magic = resolveMagicKind(target, res);
                                if (!isDownloadValid(target, res, magic)) {
                                    Log.w(TAG, "inline media prefetch invalid url=" + url
                                            + " code=" + (res != null ? res.code : 0)
                                            + " ct=" + (res != null ? res.contentType : "")
                                            + " bytes=" + (res != null ? res.bytesWritten : 0L)
                                            + " magic=" + magic
                                            + (res != null && res.error != null ? " err=" + res.error : ""));
                                    deleteIfCurrentInvalidCacheFile(target, cacheDir, gen);
                                    postRestoreIfCurrent(thumbRef, gen);
                                    return;
                                }
                                schedulePrune(cacheDir);
                                MAIN.post(new Runnable() {
                                    @Override
                                    public void run() {
                                        handleLocalFile(tileRef.get(),
                                                thumbRef != null ? thumbRef.get() : null,
                                                target, cacheDir, url, magic, isGif, muted, gen);
                                    }
                                });
                            }
                        });
                    }

                    @Override
                    public void onError(BackendTypes.Error error) {
                        Log.w(TAG, "inline media prefetch failed url=" + url
                                + " err=" + (error != null ? error.message : ""));
                        BG.execute(new Runnable() {
                            @Override
                            public void run() {
                                deleteIfCurrentInvalidCacheFile(target, cacheDir, gen);
                            }
                        });
                        postRestoreIfCurrent(thumbRef, gen);
                    }
                });
    }

    /** Registers a currently attached single-media tile for scroll-idle autoplay selection. */
    static void registerAttachedTile(FrameLayout tile, ImageView thumb,
                                     String url, boolean isGif) {
        if (tile == null || url == null || url.isEmpty()) return;
        synchronized (ATTACHED_TILES) {
            for (int i = ATTACHED_TILES.size() - 1; i >= 0; i--) {
                FrameLayout existing = ATTACHED_TILES.get(i).tile.get();
                if (existing == null || existing == tile) {
                    ATTACHED_TILES.remove(i);
                }
            }
            ATTACHED_TILES.add(new AttachedTile(tile, thumb, url, isGif));
        }
    }

    /** Unregisters a detached tile and stops playback if active. */
    static void unregisterAttachedTile(FrameLayout tile) {
        if (tile == null) return;
        synchronized (ATTACHED_TILES) {
            for (int i = ATTACHED_TILES.size() - 1; i >= 0; i--) {
                FrameLayout existing = ATTACHED_TILES.get(i).tile.get();
                if (existing == null || existing == tile) {
                    ATTACHED_TILES.remove(i);
                }
            }
        }
        detachFromTile(tile);
    }

    /** Coordinates inline autoplay with ListView scroll state transitions. */
    static void onScrollStateChanged(int scrollState) {
        if (scrollState == android.widget.AbsListView.OnScrollListener.SCROLL_STATE_FLING) {
            pauseAll();
        } else if (scrollState == android.widget.AbsListView.OnScrollListener.SCROLL_STATE_IDLE) {
            onScrollIdle();
        }
    }

    /** Picks the most visible centered attached tile (>= 50% visible) once scrolling settles. */
    static void onScrollIdle() {
        List<AttachedTile> snapshot;
        synchronized (ATTACHED_TILES) {
            for (int i = ATTACHED_TILES.size() - 1; i >= 0; i--) {
                FrameLayout t = ATTACHED_TILES.get(i).tile.get();
                if (t == null || !t.isAttachedToWindow()) {
                    ATTACHED_TILES.remove(i);
                }
            }
            snapshot = new ArrayList<AttachedTile>(ATTACHED_TILES);
        }
        AttachedTile best = null;
        FrameLayout bestTile = null;
        float bestDist = Float.MAX_VALUE;
        float bestFraction = 0f;
        android.graphics.Rect rect = new android.graphics.Rect();
        for (int i = 0; i < snapshot.size(); i++) {
            AttachedTile entry = snapshot.get(i);
            FrameLayout tile = entry.tile.get();
            if (tile == null || !tile.isAttachedToWindow() || !tile.isShown()) continue;
            int w = tile.getWidth();
            int h = tile.getHeight();
            if (w <= 0 || h <= 0) continue;
            Context ctx = tile.getContext();
            if (ctx == null || !shouldAutoplay(ctx, entry.isGif)) continue;
            if (!tile.getGlobalVisibleRect(rect)) continue;
            float visibleFraction = (float) Math.max(0, rect.height()) / (float) h;
            if (visibleFraction < MIN_VISIBLE_FRACTION) continue;
            View root = tile.getRootView();
            int rootH = (root != null && root.getHeight() > 0) ? root.getHeight() : rect.bottom;
            float dist = Math.abs(rect.exactCenterY() - rootH * 0.5f);
            boolean better = (best == null)
                    || (dist < bestDist - 1f)
                    || (Math.abs(dist - bestDist) <= 1f && visibleFraction > bestFraction);
            if (better) {
                best = entry;
                bestTile = tile;
                bestDist = dist;
                bestFraction = visibleFraction;
            }
        }
        if (best != null && bestTile != null) {
            if (!isAlreadyActiveFor(bestTile, best.url)
                    && !isAlreadyPendingFor(bestTile, best.url)) {
                ImageView thumb = best.thumb != null ? best.thumb.get() : null;
                attachIfEligible(bestTile, thumb, best.url, best.isGif);
            }
            return;
        }
        FrameLayout active = activeTileRef != null ? activeTileRef.get() : null;
        if (active != null && !isMostlyVisible(active)) {
            pauseAll();
        }
    }

    /** Stops playback if the tile owns the session. */
    static void detachFromTile(FrameLayout tile) {
        if (tile == null) return;
        removeCandidatesForTile(tile);
        FrameLayout pending = pendingTileRef != null ? pendingTileRef.get() : null;
        if (pending == tile) {
            generation++;
            pendingTileRef = null;
            pendingUrl = null;
        }
        FrameLayout active = activeTileRef != null ? activeTileRef.get() : null;
        if (active == tile) {
            releaseActivePlayerOnly();
        }
    }

    /** Stops and releases any active inline player and cancels pending downloads. */
    static void pauseAll() {
        generation++;
        pendingTileRef = null;
        pendingUrl = null;
        clearCandidates();
        releaseActivePlayerOnly();
    }

    private static void enqueueCandidate(final FrameLayout tile, final ImageView thumbView,
                                         final String url, final boolean isGif) {
        if (tile == null) return;
        synchronized (PENDING_CANDIDATES) {
            boolean replaced = false;
            for (int i = PENDING_CANDIDATES.size() - 1; i >= 0; i--) {
                Candidate existing = PENDING_CANDIDATES.get(i);
                if (existing.tile.get() == tile && existing.url.equals(url)) {
                    PENDING_CANDIDATES.set(i,
                            new Candidate(tile, thumbView, url, isGif));
                    replaced = true;
                    break;
                }
            }
            if (!replaced) {
                PENDING_CANDIDATES.add(new Candidate(tile, thumbView, url, isGif));
                while (PENDING_CANDIDATES.size() > 24) {
                    PENDING_CANDIDATES.remove(0);
                }
            }
        }
        scheduleCandidateRetry();
    }

    private static void removeCandidate(Candidate candidate) {
        if (candidate == null) return;
        synchronized (PENDING_CANDIDATES) {
            PENDING_CANDIDATES.remove(candidate);
        }
    }

    private static void removeCandidatesForTile(FrameLayout tile) {
        if (tile == null) return;
        synchronized (PENDING_CANDIDATES) {
            for (int i = PENDING_CANDIDATES.size() - 1; i >= 0; i--) {
                if (PENDING_CANDIDATES.get(i).tile.get() == tile) {
                    PENDING_CANDIDATES.remove(i);
                }
            }
        }
    }

    private static boolean hasCandidates() {
        synchronized (PENDING_CANDIDATES) {
            return !PENDING_CANDIDATES.isEmpty();
        }
    }

    private static void clearCandidates() {
        synchronized (PENDING_CANDIDATES) {
            PENDING_CANDIDATES.clear();
        }
    }

    private static void scheduleCandidateRetry() {
        if (candidateRetryScheduled || !hasCandidates()) return;
        candidateRetryScheduled = true;
        MAIN.postDelayed(CANDIDATE_RETRY, CANDIDATE_RETRY_MS);
    }

    private static boolean isMostlyVisible(View view) {
        if (view == null || !view.isAttachedToWindow() || !view.isShown()) return false;
        int height = view.getHeight();
        if (height <= 0) return false;
        android.graphics.Rect visible = new android.graphics.Rect();
        if (!view.getLocalVisibleRect(visible)) return false;
        int visibleHeight = Math.max(0, visible.bottom - visible.top);
        return visibleHeight >= height * MIN_VISIBLE_FRACTION;
    }

    private static void handleLocalFile(FrameLayout tile, ImageView thumbView, File localFile,
                                        File cacheDir, String sourceUrl, String magic,
                                        boolean isGif, boolean muted, int gen) {
        if (gen != generation) return;
        clearPendingIfMatches(gen);

        if (tile == null || localFile == null || !localFile.isFile()
                || localFile.length() <= 0L || "error".equals(magic)) {
            deleteIfCacheFile(localFile, cacheDir);
            restoreThumb(thumbView);
            return;
        }

        if ("gif".equals(magic) || "webp".equals(magic)) {
            FrameLayout active = activeTileRef != null ? activeTileRef.get() : null;
            if (active == tile) {
                releaseActivePlayerOnly();
            }
            if (thumbView != null) {
                thumbView.setVisibility(View.VISIBLE);
                MediaResolver.loadAnimatedGif(Uri.fromFile(localFile).toString(), thumbView);
            }
            return;
        }

        playInTile(tile, thumbView, localFile, cacheDir, sourceUrl, isGif, muted, gen, false);
    }

    private static void playInTile(final FrameLayout tile, final ImageView thumbView,
                                   final File localFile, final File cacheDir,
                                   final String sourceUrl, final boolean isGif,
                                   final boolean muted, final int gen,
                                   final boolean allowDownloadFallback) {
        releaseActivePlayerOnly();
        if (gen != generation || tile == null || tile.getContext() == null) {
            return;
        }

        final TextureView tv = new TextureView(tile.getContext());
        tv.setOpaque(false);
        tv.setAlpha(0f);

        activeTileRef = new WeakReference<FrameLayout>(tile);
        activeThumbRef = thumbView != null ? new WeakReference<ImageView>(thumbView) : null;
        activeTextureView = tv;
        activeUrl = sourceUrl;
        activePrepared = false;
        activeStarted = false;
        activeFrameRevealed = false;
        activeVideoWidth = 0;
        activeVideoHeight = 0;

        activeAttachListener = new View.OnAttachStateChangeListener() {
            @Override
            public void onViewAttachedToWindow(View v) {
            }

            @Override
            public void onViewDetachedFromWindow(View v) {
                if (!releasing && v == activeTextureView) {
                    FrameLayout pending = pendingTileRef != null ? pendingTileRef.get() : null;
                    if (gen == generation && (pending == null || pending == tile)) {
                        generation++;
                        pendingTileRef = null;
                        pendingUrl = null;
                    }
                    releaseActivePlayerOnly(false);
                }
            }
        };
        tv.addOnAttachStateChangeListener(activeAttachListener);

        tv.setSurfaceTextureListener(new TextureView.SurfaceTextureListener() {
            @Override
            public void onSurfaceTextureAvailable(SurfaceTexture surface, int width, int height) {
                if (gen != generation || activeTextureView != tv) return;
                startPlayer(tv, surface, localFile, cacheDir, sourceUrl, isGif, muted, gen,
                        allowDownloadFallback);
            }

            @Override
            public void onSurfaceTextureSizeChanged(SurfaceTexture surface, int width, int height) {
                if (activeTextureView != tv) return;
                applyVideoTransform(tv, activeVideoWidth, activeVideoHeight);
            }

            @Override
            public boolean onSurfaceTextureDestroyed(SurfaceTexture surface) {
                if (activeTextureView == tv && !releasing) {
                    // Defer removeView until after surface teardown.
                    releaseActivePlayerOnly(true);
                }
                return true;
            }

            @Override
            public void onSurfaceTextureUpdated(SurfaceTexture surface) {
                if (activeTextureView == tv && activePrepared && activeStarted
                        && !activeFrameRevealed) {
                    revealActiveTextureView();
                }
            }
        });

        FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT,
                Gravity.CENTER);
        int insertIndex = -1;
        if (thumbView != null && thumbView.getParent() == tile) {
            int thumbIdx = tile.indexOfChild(thumbView);
            if (thumbIdx >= 0) {
                insertIndex = thumbIdx + 1;
            }
        }
        if (insertIndex >= 0 && insertIndex <= tile.getChildCount()) {
            tile.addView(tv, insertIndex, params);
        } else {
            tile.addView(tv, params);
        }

        if (tv.isAvailable()) {
            SurfaceTexture st = tv.getSurfaceTexture();
            if (st != null) {
                startPlayer(tv, st, localFile, cacheDir, sourceUrl, isGif, muted, gen,
                        allowDownloadFallback);
            }
        }
    }

    private static void startPlayer(final TextureView tv, SurfaceTexture surfaceTexture,
                                    final File localFile, final File cacheDir,
                                    final String sourceUrl, final boolean isGif,
                                    final boolean muted, final int gen,
                                    final boolean allowDownloadFallback) {
        if (gen != generation || activeTextureView != tv || surfaceTexture == null) return;
        releaseMediaPlayerOnly();

        final Surface surface = new Surface(surfaceTexture);
        activeSurface = surface;
        if (localFile != null) {
            // In-process decode path for local files.
            LocalVideoDecoder.Handle dh = LocalVideoDecoder.start(localFile, surface,
                    isGif, true, new LocalVideoDecoder.Listener() {
                        @Override
                        public void onPrepared(long durationMs, int width, int height) {
                            if (gen != generation || activeTextureView != tv) return;
                            activePrepared = true;
                            activeVideoWidth = width;
                            activeVideoHeight = height;
                            applyVideoTransform(tv, width, height);
                            Log.i(TAG, "inline decode prepared url=" + sourceUrl
                                    + " dur=" + durationMs
                                    + " size=" + width + "x" + height);
                        }

                        @Override
                        public void onFirstFrame() {
                            if (gen != generation || activeTextureView != tv) return;
                            activeStarted = true;
                            revealActiveTextureView();
                        }

                        @Override
                        public void onError() {
                            if (gen != generation) return;
                            Log.w(TAG, "inline decode error url=" + sourceUrl);
                            scheduleDeleteIfCurrentInvalid(localFile, cacheDir, gen);
                            releaseActivePlayerOnly(false);
                        }

                        @Override
                        public void onCompletion() {
                            if (!isGif) releaseActivePlayerOnly();
                        }

                        @Override
                        public void onStateChanged(boolean playing) {
                        }
                    });
            if (dh != null) {
                activeDecodeHandle = dh;
                return;
            }
        }

        final MediaPlayer mp = new MediaPlayer();
        activePlayer = mp;

        try {
            mp.setSurface(surface);
            mp.setAudioAttributes(new AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_MOVIE)
                    .build());

            mp.setOnPreparedListener(new MediaPlayer.OnPreparedListener() {
                @Override
                public void onPrepared(MediaPlayer player) {
                    if (gen != generation || activePlayer != mp) return;
                    activePrepared = true;
                    Log.i(TAG, "inline media prepared url=" + sourceUrl
                            + " dur=" + player.getDuration()
                            + " size=" + player.getVideoWidth() + "x" + player.getVideoHeight());
                    try {
                        player.setLooping(isGif);
                        boolean audible = !isGif && !muted;
                        if (audible && !requestAudioFocus(tv.getContext())) {
                            audible = false;
                        }
                        float vol = audible ? 1f : 0f;
                        player.setVolume(vol, vol);
                        activeVideoWidth = player.getVideoWidth();
                        activeVideoHeight = player.getVideoHeight();
                        applyVideoTransform(tv, activeVideoWidth, activeVideoHeight);
                        activeStarted = true;
                        player.start();
                    } catch (Throwable t) {
                        Log.w(TAG, "inline media start failed url=" + sourceUrl, t);
                        scheduleDeleteIfCurrentInvalid(localFile, cacheDir, gen);
                        releaseActivePlayerOnly(false);
                    }
                }
            });

            mp.setOnInfoListener(new MediaPlayer.OnInfoListener() {
                @Override
                public boolean onInfo(MediaPlayer player, int what, int extra) {
                    if (gen != generation || activePlayer != mp) return false;
                    if (what == MediaPlayer.MEDIA_INFO_VIDEO_RENDERING_START) {
                        revealActiveTextureView();
                    }
                    return false;
                }
            });

            mp.setOnVideoSizeChangedListener(new MediaPlayer.OnVideoSizeChangedListener() {
                @Override
                public void onVideoSizeChanged(MediaPlayer player, int width, int height) {
                    if (gen != generation || activePlayer != mp) return;
                    activeVideoWidth = width;
                    activeVideoHeight = height;
                    applyVideoTransform(tv, width, height);
                }
            });

            mp.setOnCompletionListener(new MediaPlayer.OnCompletionListener() {
                @Override
                public void onCompletion(MediaPlayer player) {
                    if (gen != generation || activePlayer != mp) return;
                    if (isGif) {
                        // Restart playback manually on completion.
                        try {
                            player.seekTo(0);
                            player.start();
                        } catch (Throwable t) {
                            Log.w(TAG, "inline gif loop restart failed url=" + sourceUrl, t);
                            releaseActivePlayerOnly();
                        }
                        return;
                    }
                    releaseActivePlayerOnly();
                }
            });

            mp.setOnErrorListener(new MediaPlayer.OnErrorListener() {
                @Override
                public boolean onError(MediaPlayer player, final int what, final int extra) {
                    if (gen != generation || activePlayer != mp) return true;
                    if (allowDownloadFallback && localFile == null && sourceUrl != null
                            && sourceUrl.startsWith("http")) {
                        Log.i(TAG, "inline stream error, retrying local decode url=" + sourceUrl
                                + " isGif=" + isGif + " what=" + what + " extra=" + extra);
                        FrameLayout retryTile = activeTileRef != null ? activeTileRef.get() : null;
                        ImageView retryThumb = activeThumbRef != null ? activeThumbRef.get() : null;
                        releaseActivePlayerOnly(false);
                        if (retryTile != null) {
                            File target = new File(cacheDir, cacheKeyForUrl(sourceUrl) + ".mp4");
                            pendingTileRef = new WeakReference<FrameLayout>(retryTile);
                            pendingUrl = sourceUrl;
                            startRemoteDownload(new WeakReference<FrameLayout>(retryTile),
                                    retryThumb != null ? new WeakReference<ImageView>(retryThumb) : null,
                                    target, cacheDir, sourceUrl, isGif, muted, gen);
                        }
                        return true;
                    }
                    BG.execute(new Runnable() {
                        @Override
                        public void run() {
                            String magic = localFile != null
                                    ? MediaResolver.sniffMagicKind(localFile) : "null";
                            Log.w(TAG, "inline media error url=" + sourceUrl
                                    + " isGif=" + isGif + " what=" + what + " extra=" + extra
                                    + " bytes=" + (localFile != null ? localFile.length() : -1L)
                                    + " magic=" + magic);
                            if (gen == generation && ("error".equals(magic)
                                    || localFile == null || localFile.length() <= 0L)) {
                                deleteIfCacheFile(localFile, cacheDir);
                            }
                        }
                    });
                    releaseActivePlayerOnly(false);
                    return true;
                }
            });

            // Open local files through framework-managed path.
            if (localFile != null) {
                mp.setDataSource(tv.getContext(), android.net.Uri.fromFile(localFile));
            } else {
                mp.setDataSource(sourceUrl);
            }
            mp.prepareAsync();
        } catch (Throwable t) {
            Log.w(TAG, "inline media prepare failed url=" + sourceUrl, t);
            scheduleDeleteIfCurrentInvalid(localFile, cacheDir, gen);
            releaseActivePlayerOnly(false);
        }
    }

    private static void revealActiveTextureView() {
        if (activeFrameRevealed || activeTextureView == null) return;
        activeFrameRevealed = true;
        activeTextureView.setAlpha(1f);
        ImageView thumb = activeThumbRef != null ? activeThumbRef.get() : null;
        if (thumb != null) {
            thumb.setVisibility(View.INVISIBLE);
        }
    }

    private static void applyVideoTransform(TextureView tv, int videoWidth, int videoHeight) {
        if (tv == null || videoWidth <= 0 || videoHeight <= 0) return;
        int viewWidth = tv.getWidth();
        int viewHeight = tv.getHeight();
        if (viewWidth <= 0 || viewHeight <= 0) return;

        float viewRatio = (float) viewWidth / (float) viewHeight;
        float videoRatio = (float) videoWidth / (float) videoHeight;
        float scaleX;
        float scaleY;
        if (videoRatio > viewRatio) {
            scaleX = videoRatio / viewRatio;
            scaleY = 1f;
        } else {
            scaleX = 1f;
            scaleY = viewRatio / videoRatio;
        }
        Matrix matrix = new Matrix();
        matrix.setScale(scaleX, scaleY, viewWidth * 0.5f, viewHeight * 0.5f);
        tv.setTransform(matrix);
    }

    private static void releaseMediaPlayerOnly() {
        if (activeDecodeHandle != null) {
            LocalVideoDecoder.release(activeDecodeHandle);
            activeDecodeHandle = null;
        }
        MediaPlayer mp = activePlayer;
        activePlayer = null;
        if (mp != null) {
            try {
                mp.setOnPreparedListener(null);
                mp.setOnInfoListener(null);
                mp.setOnVideoSizeChangedListener(null);
                mp.setOnCompletionListener(null);
                mp.setOnErrorListener(null);
                if (mp.isPlaying()) {
                    mp.stop();
                }
            } catch (Throwable ignored) {
            }
            try {
                mp.reset();
            } catch (Throwable ignored) {
            }
            try {
                mp.release();
            } catch (Throwable ignored) {
            }
        }
        Surface surface = activeSurface;
        activeSurface = null;
        if (surface != null) {
            try {
                surface.release();
            } catch (Throwable ignored) {
            }
        }
        activePrepared = false;
        activeStarted = false;
        activeFrameRevealed = false;
        abandonAudioFocus();
    }

    private static boolean requestAudioFocus(Context context) {
        if (context == null) return false;
        try {
            AudioManager am = (AudioManager) context.getApplicationContext()
                    .getSystemService(Context.AUDIO_SERVICE);
            if (am == null) return false;
            int result;
            if (Build.VERSION.SDK_INT >= 26) {
                AudioAttributes attrs = new AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MOVIE)
                        .build();
                AudioFocusRequest req = new AudioFocusRequest.Builder(
                        AudioManager.AUDIOFOCUS_GAIN_TRANSIENT)
                        .setAudioAttributes(attrs)
                        .setOnAudioFocusChangeListener(AUDIO_FOCUS_LISTENER, MAIN)
                        .build();
                result = am.requestAudioFocus(req);
                if (result == AudioManager.AUDIOFOCUS_REQUEST_GRANTED) {
                    activeAudioManager = am;
                    activeAudioFocusRequest = req;
                    hasAudioFocus = true;
                    return true;
                }
            } else {
                result = am.requestAudioFocus(AUDIO_FOCUS_LISTENER,
                        AudioManager.STREAM_MUSIC,
                        AudioManager.AUDIOFOCUS_GAIN_TRANSIENT);
                if (result == AudioManager.AUDIOFOCUS_REQUEST_GRANTED) {
                    activeAudioManager = am;
                    hasAudioFocus = true;
                    return true;
                }
            }
        } catch (Throwable ignored) {
        }
        return false;
    }

    private static void abandonAudioFocus() {
        AudioManager am = activeAudioManager;
        AudioFocusRequest req = activeAudioFocusRequest;
        boolean hadFocus = hasAudioFocus;
        activeAudioManager = null;
        activeAudioFocusRequest = null;
        hasAudioFocus = false;
        if (!hadFocus || am == null) return;
        try {
            if (Build.VERSION.SDK_INT >= 26 && req != null) {
                am.abandonAudioFocusRequest(req);
            } else {
                am.abandonAudioFocus(AUDIO_FOCUS_LISTENER);
            }
        } catch (Throwable ignored) {
        }
    }

    private static void releaseActivePlayerOnly() {
        releaseActivePlayerOnly(false);
    }

    private static void releaseActivePlayerOnly(boolean deferRemoveView) {
        if (releasing) return;
        releasing = true;
        try {
            releaseMediaPlayerOnly();

            final TextureView tv = activeTextureView;
            activeTextureView = null;
            View.OnAttachStateChangeListener attachListener = activeAttachListener;
            activeAttachListener = null;
            if (tv != null) {
                try {
                    if (attachListener != null) {
                        tv.removeOnAttachStateChangeListener(attachListener);
                    }
                    tv.setSurfaceTextureListener(null);
                    if (deferRemoveView) {
                        tv.post(new Runnable() {
                            @Override
                            public void run() {
                                try {
                                    if (tv.getParent() instanceof ViewGroup) {
                                        ((ViewGroup) tv.getParent()).removeView(tv);
                                    }
                                } catch (Throwable ignored) {
                                }
                            }
                        });
                    } else if (tv.getParent() instanceof ViewGroup) {
                        ((ViewGroup) tv.getParent()).removeView(tv);
                    }
                } catch (Throwable ignored) {
                }
            }

            ImageView thumb = activeThumbRef != null ? activeThumbRef.get() : null;
            restoreThumb(thumb);

            activeTileRef = null;
            activeThumbRef = null;
            activeUrl = null;
            activeVideoWidth = 0;
            activeVideoHeight = 0;
        } finally {
            releasing = false;
        }
    }

    private static void postRestoreIfCurrent(final WeakReference<ImageView> thumbRef,
                                             final int gen) {
        MAIN.post(new Runnable() {
            @Override
            public void run() {
                if (gen != generation) return;
                clearPendingIfMatches(gen);
                restoreThumb(thumbRef != null ? thumbRef.get() : null);
            }
        });
    }

    private static void clearPendingIfMatches(int gen) {
        if (gen == generation) {
            pendingTileRef = null;
            pendingUrl = null;
        }
    }

    private static void restoreThumb(ImageView thumbView) {
        if (thumbView != null && thumbView.getVisibility() != View.VISIBLE) {
            thumbView.setVisibility(View.VISIBLE);
        }
    }

    private static boolean isAlreadyActiveFor(FrameLayout tile, String url) {
        FrameLayout active = activeTileRef != null ? activeTileRef.get() : null;
        return active == tile && url.equals(activeUrl)
                && (activePlayer != null || activeTextureView != null);
    }

    private static boolean isAlreadyPendingFor(FrameLayout tile, String url) {
        FrameLayout pending = pendingTileRef != null ? pendingTileRef.get() : null;
        return pending == tile && url.equals(pendingUrl);
    }

    private static String resolveMagicKind(File target, BackendTypes.BinaryDownloadResult res) {
        String magic = target != null && target.isFile()
                ? MediaResolver.sniffMagicKind(target) : "error";
        if ((magic == null || magic.isEmpty()) && res != null && res.contentType != null) {
            String ctLower = res.contentType.toLowerCase(Locale.ROOT);
            if (ctLower.contains("image/gif")) {
                magic = "gif";
            } else if (ctLower.contains("image/webp")) {
                magic = "webp";
            } else if (ctLower.contains("text/html") || ctLower.contains("application/json")) {
                magic = "error";
            }
        }
        return magic;
    }

    private static boolean isDownloadValid(File target, BackendTypes.BinaryDownloadResult res,
                                           String magic) {
        if (res != null && res.code >= 400) return false;
        if (res != null && res.error != null && !res.error.isEmpty()) return false;
        return target != null && target.isFile() && target.length() > 0L
                && !"error".equals(magic);
    }

    private static boolean isOnWifi(Context context) {
        try {
            ConnectivityManager cm = (ConnectivityManager)
                    context.getSystemService(Context.CONNECTIVITY_SERVICE);
            if (cm == null) return false;
            Network network = cm.getActiveNetwork();
            if (network == null) return false;
            NetworkCapabilities caps = cm.getNetworkCapabilities(network);
            return caps != null && caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI);
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static File getCacheDir(Context context) {
        return new File(context.getCacheDir(), CACHE_DIR_NAME);
    }

    private static void deleteIfCacheFile(File file, File cacheDir) {
        if (file == null || cacheDir == null || !file.exists()) return;
        synchronized (CACHE_LOCK) {
            try {
                File parent = file.getParentFile();
                if (parent != null && parent.getCanonicalPath().equals(cacheDir.getCanonicalPath())) {
                    file.delete();
                }
            } catch (Throwable ignored) {
            }
        }
    }

    private static void deleteIfCurrentInvalidCacheFile(File file, File cacheDir, int gen) {
        if (gen != generation) return;
        synchronized (CACHE_LOCK) {
            if (gen != generation || file == null || cacheDir == null || !file.exists()) return;
            String magic = MediaResolver.sniffMagicKind(file);
            if ("error".equals(magic) || file.length() <= 0L) {
                deleteIfCacheFile(file, cacheDir);
            }
        }
    }

    private static void scheduleDeleteIfCurrentInvalid(final File file, final File cacheDir,
                                                       final int gen) {
        if (gen != generation) return;
        BG.execute(new Runnable() {
            @Override
            public void run() {
                deleteIfCurrentInvalidCacheFile(file, cacheDir, gen);
            }
        });
    }

    private static void schedulePrune(final File cacheDir) {
        if (cacheDir == null) return;
        long now = System.currentTimeMillis();
        if (now - lastPruneMs < PRUNE_INTERVAL_MS) return;
        lastPruneMs = now;
        BG.execute(new Runnable() {
            @Override
            public void run() {
                pruneCache(cacheDir);
            }
        });
    }

    private static void pruneCache(File dir) {
        if (dir == null || !dir.isDirectory()) return;
        synchronized (CACHE_LOCK) {
            try {
                File[] files = dir.listFiles();
                if (files == null) return;
                List<CacheEntry> entries = new ArrayList<>(files.length);
                long total = 0L;
                for (int i = 0; i < files.length; i++) {
                    File file = files[i];
                    if (file == null || !file.isFile()) continue;
                    String name = file.getName();
                    if (name != null && name.endsWith(".tmp")) continue;
                    long size = Math.max(0L, file.length());
                    long mtime = file.lastModified();
                    total += size;
                    entries.add(new CacheEntry(file, mtime, size));
                }
                if (total <= CACHE_CAP_BYTES && entries.size() <= CACHE_MAX_FILES) {
                    return;
                }
                Collections.sort(entries, new Comparator<CacheEntry>() {
                    @Override
                    public int compare(CacheEntry a, CacheEntry b) {
                        return Long.compare(a.lastModified, b.lastModified);
                    }
                });
                int remaining = entries.size();
                for (int i = 0; i < entries.size()
                        && (total > CACHE_CAP_BYTES || remaining > CACHE_MAX_FILES); i++) {
                    CacheEntry entry = entries.get(i);
                    if (entry.file.delete()) {
                        total -= entry.length;
                        remaining--;
                    }
                }
            } catch (Throwable ignored) {
            }
        }
    }

    private static String cacheKeyForUrl(String url) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] dig = md.digest(url.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder(dig.length * 2);
            for (int i = 0; i < dig.length; i++) {
                int v = dig[i] & 0xFF;
                if (v < 16) sb.append('0');
                sb.append(Integer.toHexString(v));
            }
            return sb.toString();
        } catch (Throwable ignored) {
            return String.valueOf(url.hashCode());
        }
    }
}
