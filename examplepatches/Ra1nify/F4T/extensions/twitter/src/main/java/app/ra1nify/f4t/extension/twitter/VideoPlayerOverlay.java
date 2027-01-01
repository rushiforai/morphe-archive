package app.ra1nify.f4t.extension.twitter;

import android.app.Activity;
import android.content.pm.ActivityInfo;
import android.graphics.Color;
import android.graphics.Matrix;
import android.graphics.SurfaceTexture;
import android.graphics.drawable.GradientDrawable;
import android.media.AudioAttributes;
import android.media.MediaPlayer;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import app.ra1nify.f4t.extension.twitter.backend.HarpyBackend;
import app.ra1nify.f4t.extension.twitter.backend.BackendTypes;
import android.view.GestureDetector;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.Surface;
import android.view.TextureView;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.VideoView;

import java.io.File;
import java.io.FileInputStream;
import java.security.MessageDigest;
import java.util.Locale;

/** Full-screen video and GIF player overlay with playback controls. */
final class VideoPlayerOverlay {

    interface PageListener {
        boolean onPage(int delta);
    }

    interface ChromeListener {
        void onChromeVisibilityChanged(boolean visible);
    }

    interface GifImageListener {
        void onGifImageDetected(String localPath);
    }

    interface PipListener {
        void onPipRequested();
    }

    private static final float[] SPEED_OPTIONS = new float[] { 0.5f, 1.0f, 1.25f, 1.5f, 2.0f };

    private static final long AUTO_HIDE_MS = 2000L;
    private static final long BUFFER_DELAY_MS = 500L;
    private static final long TICK_MS = 250L;
    private static final int SEEK_STEP_MS = 5000;
    private static final String QUALITY_SHEET_TAG = "f4t_video_quality_sheet";

    private final Activity activity;
    private final VideoView videoView;
    private final HarpyTheme theme;
    private final int bottomInsetPx;
    private final FrameLayout container;
    private final Handler handler = new Handler(Looper.getMainLooper());

    private MediaPlayer activePlayer;
    private boolean muted;
    private boolean isGif;
    private boolean chromeVisible = true;
    private boolean completed;
    private boolean scrubbing;
    private boolean landscape;
    private boolean destroyed;
    private String selectedQuality = "best";
    private final java.util.Map<String, String> qualityUrls = new java.util.LinkedHashMap<>();
    private boolean pausedByLifecycle;
    private boolean pendingAutoStart;
    private boolean userPaused;
    private int pendingSeekMs = -1;
    private String currentUrl;
    private int bindGeneration;
    private boolean triedSignedCacheFallback;
    private boolean triedFdFallback;
    private TextureView fallbackTextureView;
    private MediaPlayer fallbackPlayer;
    private Surface fallbackSurface;
    private LocalVideoDecoder.Handle decodeHandle;
    private boolean decodePlaying;
    private int fallbackVideoWidth;
    private int fallbackVideoHeight;
    private PageListener pageListener;
    private ChromeListener chromeListener;
    private GifImageListener gifImageListener;
    private PipListener pipListener;
    private int speedIndex = 1;
    private boolean inPipMode;

    private LinearLayout bottomChrome;
    private HarpySlider seekBar;
    private ImageView playPauseBtn;
    private ImageView muteBtn;
    private TextView timeLabel;
    private TextView speedBtn;
    private ImageView pipBtn;
    private ImageView qualityBtn;
    private ImageView fullscreenBtn;
    private ImageView centerBurstIcon;
    private FrameLayout centerBurst;
    private FrameLayout replayBtn;
    private HarpySpinner bufferingSpinner;
    private TextView errorView;

    private final Runnable hideChromeTask = new Runnable() {
        @Override
        public void run() {
            if (destroyed || scrubbing || completed) return;
            if (videoView.isPlaying()) {
                setChromeVisible(false);
            }
        }
    };

    private final Runnable showBufferTask = new Runnable() {
        @Override
        public void run() {
            if (!destroyed && bufferingSpinner != null) {
                bufferingSpinner.setVisibility(View.VISIBLE);
            }
        }
    };

    private final Runnable progressTick = new Runnable() {
        @Override
        public void run() {
            if (destroyed || currentUrl == null) return;
            updateProgress();
            if (container.getVisibility() == View.VISIBLE) {
                handler.postDelayed(this, TICK_MS);
            }
        }
    };

    VideoPlayerOverlay(Activity activity, VideoView videoView, HarpyTheme theme,
                       int bottomInsetPx) {
        this.activity = activity;
        this.videoView = videoView;
        this.theme = theme != null ? theme : HarpyTheme.predefined(0);
        this.bottomInsetPx = Math.max(0, bottomInsetPx);

        container = new FrameLayout(activity);
        container.setLayoutParams(new FrameLayout.LayoutParams(-1, -1));

        buildCenterIndicators();
        buildBottomChrome(bottomInsetPx);
        attachGestureLayer();
    }

    void setPageListener(PageListener listener) {
        this.pageListener = listener;
    }

    void setChromeListener(ChromeListener listener) {
        this.chromeListener = listener;
    }

    void setGifImageListener(GifImageListener listener) {
        this.gifImageListener = listener;
    }

    void setPipListener(PipListener listener) {
        this.pipListener = listener;
    }

    boolean isPlaying() {
        try {
            if (fallbackPlayer != null && fallbackPlayer.isPlaying()) return true;
        } catch (Throwable ignored) {
        }
        try {
            return videoView != null && videoView.isPlaying();
        } catch (Throwable ignored) {
            return false;
        }
    }

    void setPipMode(boolean inPip) {
        this.inPipMode = inPip;
        if (inPip) {
            if (bottomChrome != null) bottomChrome.setVisibility(View.GONE);
            if (replayBtn != null) replayBtn.setVisibility(View.GONE);
            if (centerBurst != null) centerBurst.setVisibility(View.GONE);
        } else {
            if (bottomChrome != null) {
                bottomChrome.setVisibility(isGif ? View.GONE : View.VISIBLE);
            }
            setChromeVisible(true);
            scheduleAutoHide();
        }
    }

    View getView() {
        return container;
    }

    void bind(String url, boolean startMuted) {
        bind(url, startMuted, true, false);
    }

    void bind(String url, boolean startMuted, boolean autoStart) {
        bind(url, startMuted, autoStart, false);
    }

    void bind(String url, boolean startMuted, boolean autoStart, boolean forceGif) {
        this.currentUrl = url;
        this.bindGeneration++;
        final int generation = bindGeneration;
        this.triedSignedCacheFallback = false;
        this.triedFdFallback = false;
        releaseFdFallback();
        this.muted = startMuted;
        this.isGif = forceGif || MediaResolver.isGifPlaybackUrl(url);
        this.completed = false;
        this.activePlayer = null;
        this.pausedByLifecycle = false;
        this.pendingAutoStart = autoStart;
        this.userPaused = false;
        this.pendingSeekMs = -1;
        this.selectedQuality = "best";
        this.speedIndex = 1;
        updateSpeedButtonLabel();
        this.qualityUrls.clear();
        handler.removeCallbacks(showBufferTask);
        handler.removeCallbacks(hideChromeTask);
        handler.removeCallbacks(progressTick);
        if (replayBtn != null) replayBtn.setVisibility(View.GONE);
        if (bufferingSpinner != null) bufferingSpinner.setVisibility(View.GONE);
        if (errorView != null) errorView.setVisibility(View.GONE);
        if (seekBar != null) seekBar.setProgress(0);
        if (timeLabel != null) timeLabel.setText("0:00 / 0:00");
        if (bottomChrome != null) {
            bottomChrome.setVisibility(isGif ? View.GONE : View.VISIBLE);
        }
        setChromeVisible(true);
        updateButtons();

        videoView.setOnPreparedListener(new MediaPlayer.OnPreparedListener() {
            @Override
            public void onPrepared(MediaPlayer player) {
                if (destroyed || generation != bindGeneration) return;
                activePlayer = player;
                player.setLooping(isGif);
                applyVolume();
                if (speedIndex != 1) applyPlaybackSpeed();
                if (pendingSeekMs >= 0) {
                    try {
                        videoView.seekTo(pendingSeekMs);
                    } catch (Throwable ignored) {
                    }
                    pendingSeekMs = -1;
                }
                player.setOnInfoListener(new MediaPlayer.OnInfoListener() {
                    @Override
                    public boolean onInfo(MediaPlayer mp, int what, int extra) {
                        if (what == MediaPlayer.MEDIA_INFO_BUFFERING_START) {
                            handler.removeCallbacks(showBufferTask);
                            handler.postDelayed(showBufferTask, BUFFER_DELAY_MS);
                        } else if (what == MediaPlayer.MEDIA_INFO_BUFFERING_END
                                || what == MediaPlayer.MEDIA_INFO_VIDEO_RENDERING_START) {
                            handler.removeCallbacks(showBufferTask);
                            if (bufferingSpinner != null) {
                                bufferingSpinner.setVisibility(View.GONE);
                            }
                        }
                        return false;
                    }
                });
                updateProgress();
                handler.removeCallbacks(progressTick);
                handler.post(progressTick);
                if (pausedByLifecycle || !pendingAutoStart || userPaused) {
                    updateButtons();
                    return;
                }
                pendingAutoStart = false;
                videoView.start();
                updateButtons();
                scheduleAutoHide();
            }
        });

        videoView.setOnErrorListener(new MediaPlayer.OnErrorListener() {
            @Override
            public boolean onError(MediaPlayer mp, int what, int extra) {
                if (destroyed || generation != bindGeneration) return true;
                Log.w("F4THarpy", "video error url=" + currentUrl
                        + " isGif=" + isGif + " what=" + what + " extra=" + extra
                        + " triedCache=" + triedSignedCacheFallback);
                if (!triedSignedCacheFallback && currentUrl != null
                        && currentUrl.startsWith("http")) {
                    triedSignedCacheFallback = true;
                    fetchAndPlayLocal(currentUrl, generation);
                    return true;
                }
                if (!triedFdFallback && currentUrl != null && currentUrl.startsWith("http")) {
                    File cacheDir = new File(activity.getCacheDir(), "harpy_media_play");
                    File cached = new File(cacheDir, cacheKeyForUrl(currentUrl) + ".mp4");
                    if (cached.isFile() && cached.length() > 0L) {
                        triedFdFallback = true;
                        Log.i("F4THarpy", "video retrying via FD TextureView url=" + currentUrl
                                + " bytes=" + cached.length());
                        playWithFdFallback(cached, generation);
                        return true;
                    }
                }
                // Evict corrupt cached file on playback failure.
                if (currentUrl != null && currentUrl.startsWith("http")) {
                    File cacheDir = new File(activity.getCacheDir(), "harpy_media_play");
                    File cached = new File(cacheDir, cacheKeyForUrl(currentUrl) + ".mp4");
                    if (cached.exists()) cached.delete();
                }
                activePlayer = null;
                completed = false;
                pendingAutoStart = false;
                handler.removeCallbacks(showBufferTask);
                handler.removeCallbacks(progressTick);
                if (bufferingSpinner != null) bufferingSpinner.setVisibility(View.GONE);
                if (errorView != null) errorView.setVisibility(View.VISIBLE);
                setChromeVisible(true);
                updateButtons();
                return true;
            }
        });

        videoView.setOnCompletionListener(new MediaPlayer.OnCompletionListener() {
            @Override
            public void onCompletion(MediaPlayer mp) {
                if (destroyed || generation != bindGeneration) return;
                if (isGif) {
                    // Restart loop manually on completion.
                    try {
                        videoView.seekTo(0);
                        videoView.start();
                    } catch (Throwable ignored) {
                    }
                    return;
                }
                completed = true;
                if (replayBtn != null) {
                    replayBtn.setAlpha(0f);
                    replayBtn.setVisibility(View.VISIBLE);
                    replayBtn.animate().alpha(1f).setDuration(250).start();
                }
                setChromeVisible(true);
                updateButtons();
            }
        });

        prepareCurrent();
    }

    private void prepareCurrent() {
        if (currentUrl == null || currentUrl.isEmpty()) return;
        if (errorView != null) errorView.setVisibility(View.GONE);
        if (bufferingSpinner != null) bufferingSpinner.setVisibility(View.GONE);
        if (currentUrl.startsWith("file://") || currentUrl.startsWith("/")) {
            String path = currentUrl.startsWith("file://")
                    ? android.net.Uri.parse(currentUrl).getPath() : currentUrl;
            if (path != null && !path.isEmpty()) {
                File local = new File(path);
                if (local.isFile()) {
                    String magic = MediaResolver.sniffMagicKind(local);
                    if (("gif".equals(magic) || "webp".equals(magic))
                            && gifImageListener != null) {
                        gifImageListener.onGifImageDetected(local.getAbsolutePath());
                        return;
                    }
                    try {
                        // Play local files through FD-backed TextureView.
                        playWithFdFallback(local, bindGeneration);
                    } catch (Throwable t) {
                        Log.w("F4THarpy", "local video setVideoPath failed: " + path, t);
                        if (errorView != null) errorView.setVisibility(View.VISIBLE);
                    }
                    return;
                }
            }
        }
        if (shouldPrefetchSignedLocal(currentUrl)) {
            triedSignedCacheFallback = true;
            fetchAndPlayLocal(currentUrl, bindGeneration);
            return;
        }
        try {
            videoView.setVideoURI(android.net.Uri.parse(currentUrl));
        } catch (Throwable ignored) {
        }
    }

    private boolean shouldPrefetchSignedLocal(String url) {
        if (url == null || !url.startsWith("http")) return false;
        String lower = url.toLowerCase(Locale.ROOT);
        // Prefetch authenticated media; stream public media directly.
        return lower.contains("/dm_gif/") || lower.contains("/dm_video/")
                || lower.contains("ton.twitter.com") || lower.contains("ton.x.com");
    }

    private void fetchAndPlayLocal(final String url, final int gen) {
        if (bufferingSpinner != null) bufferingSpinner.setVisibility(View.VISIBLE);
        File cacheDir = new File(activity.getCacheDir(), "harpy_media_play");
        if (!cacheDir.exists()) cacheDir.mkdirs();
        final File target = new File(cacheDir, cacheKeyForUrl(url) + ".mp4");
        String magic = target.isFile() && target.length() > 0L
                ? MediaResolver.sniffMagicKind(target) : "";
        if (target.isFile() && target.length() > 0L && !"error".equals(magic)) {
            handleLocalFile(target, magic, gen);
            return;
        }
        if ("error".equals(magic)) target.delete();
        if (HarpyBackend.get() == null || HarpyBackend.get().media() == null) {
            handleLocalFile(target, "error", gen);
            return;
        }
        HarpyBackend.get().media().downloadToFile(url, target,
                new BackendTypes.Callback<BackendTypes.BinaryDownloadResult>() {
                    @Override
                    public void onSuccess(BackendTypes.BinaryDownloadResult res) {
                        String m2 = target.isFile() ? MediaResolver.sniffMagicKind(target) : "error";
                        if ((m2 == null || m2.isEmpty()) && res != null && res.contentType != null) {
                            String ctLower = res.contentType.toLowerCase(Locale.ROOT);
                            if (ctLower.contains("image/gif")) m2 = "gif";
                            else if (ctLower.contains("image/webp")) m2 = "webp";
                            else if (ctLower.contains("text/html") || ctLower.contains("application/json")) {
                                m2 = "error";
                            }
                        }
                        Log.i("F4THarpy", "media prefetch url=" + url
                                + " code=" + (res != null ? res.code : 0)
                                + " ct=" + (res != null ? res.contentType : "")
                                + " bytes=" + (res != null ? res.bytesWritten : 0L)
                                + " magic=" + m2
                                + (res != null && res.error != null ? " err=" + res.error : ""));
                        handleLocalFile(target, m2, gen);
                    }

                    @Override
                    public void onError(BackendTypes.Error error) {
                        Log.i("F4THarpy", "media prefetch failed url=" + url
                                + " err=" + (error != null ? error.message : ""));
                        handleLocalFile(target, "error", gen);
                    }
                });
    }

    private void handleLocalFile(final File target, final String magic, final int gen) {
        handler.post(new Runnable() {
            @Override
            public void run() {
                if (destroyed || gen != bindGeneration) return;
                if (bufferingSpinner != null) bufferingSpinner.setVisibility(View.GONE);
                boolean validFile = target.isFile() && target.length() > 0L && !"error".equals(magic);
                if (!validFile) {
                    if (target.exists()) target.delete();
                    if (errorView != null) errorView.setVisibility(View.VISIBLE);
                    setChromeVisible(true);
                    updateButtons();
                    return;
                }
                if (("gif".equals(magic) || "webp".equals(magic)) && gifImageListener != null) {
                    gifImageListener.onGifImageDetected(target.getAbsolutePath());
                    return;
                }
                try {
                    playWithFdFallback(target, gen);
                } catch (Throwable t) {
                    Log.w("F4THarpy", "cached video setVideoPath failed", t);
                    if (errorView != null) errorView.setVisibility(View.VISIBLE);
                }
            }
        });
    }

    private static String cacheKeyForUrl(String url) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] dig = md.digest(url.getBytes("UTF-8"));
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

    void hide() {
        handler.removeCallbacks(hideChromeTask);
        handler.removeCallbacks(showBufferTask);
        handler.removeCallbacks(progressTick);
        container.setVisibility(View.GONE);
    }

    void show() {
        container.setVisibility(View.VISIBLE);
    }

    /** Sets quality tier URL mappings. */
    void setQualityUrls(java.util.Map<String, String> variants) {
        qualityUrls.clear();
        if (variants != null) qualityUrls.putAll(variants);
        updateButtons();
    }

    /** Pauses playback for activity lifecycle pause; resume via {@link #resumePlayback}. */
    void pausePlayback() {
        pausedByLifecycle = true;
        if (decodeHandle != null) {
            boolean wasPlaying = decodePlaying;
            LocalVideoDecoder.pause(decodeHandle);
            decodePlaying = false;
            pendingAutoStart = pendingAutoStart || wasPlaying;
            handler.removeCallbacks(hideChromeTask);
            handler.removeCallbacks(showBufferTask);
            handler.removeCallbacks(progressTick);
            updateButtons();
            return;
        }
        boolean playing = false;
        try {
            playing = videoView.isPlaying();
            if (playing) videoView.pause();
        } catch (Throwable ignored) {
        }
        // Saves playback state before rebind.
        pendingAutoStart = pendingAutoStart || playing || activePlayer == null;
        handler.removeCallbacks(hideChromeTask);
        handler.removeCallbacks(showBufferTask);
        handler.removeCallbacks(progressTick);
        updateButtons();
    }

    void resumePlayback() {
        pausedByLifecycle = false;
        if (destroyed || completed) return;
        if (decodeHandle != null) {
            if (!pendingAutoStart) return;
            pendingAutoStart = false;
            LocalVideoDecoder.play(decodeHandle);
            decodePlaying = true;
            updateButtons();
            scheduleAutoHide();
            handler.removeCallbacks(progressTick);
            handler.post(progressTick);
            return;
        }
        if (activePlayer == null || !pendingAutoStart) return;
        pendingAutoStart = false;
        try {
            if (!videoView.isPlaying()) videoView.start();
        } catch (Throwable ignored) {
            return;
        }
        updateButtons();
        scheduleAutoHide();
        handler.removeCallbacks(progressTick);
        handler.post(progressTick);
    }

    private void playWithFdFallback(final File localFile, final int generation) {
        releaseFdFallback();
        if (destroyed || generation != bindGeneration || container == null) return;
        videoView.setVisibility(View.INVISIBLE);
        if (errorView != null) errorView.setVisibility(View.GONE);
        if (bufferingSpinner != null) bufferingSpinner.setVisibility(View.VISIBLE);

        final TextureView tv = new TextureView(activity);
        tv.setOpaque(false);
        fallbackTextureView = tv;
        fallbackVideoWidth = 0;
        fallbackVideoHeight = 0;
        tv.setSurfaceTextureListener(new TextureView.SurfaceTextureListener() {
            @Override
            public void onSurfaceTextureAvailable(SurfaceTexture surface, int width, int height) {
                if (destroyed || generation != bindGeneration || fallbackTextureView != tv) return;
                startFdMediaPlayer(tv, surface, localFile, generation);
            }

            @Override
            public void onSurfaceTextureSizeChanged(SurfaceTexture surface, int width, int height) {
                if (fallbackTextureView != tv) return;
                applyFallbackTransform(tv, fallbackVideoWidth, fallbackVideoHeight);
            }

            @Override
            public boolean onSurfaceTextureDestroyed(SurfaceTexture surface) {
                if (fallbackTextureView == tv) {
                    releaseFdMediaPlayerOnly();
                }
                return true;
            }

            @Override
            public void onSurfaceTextureUpdated(SurfaceTexture surface) {
            }
        });
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT,
                Gravity.CENTER);
        int idx = container.indexOfChild(videoView);
        if (idx >= 0) {
            container.addView(tv, idx + 1, lp);
        } else {
            container.addView(tv, 0, lp);
        }
        if (tv.isAvailable() && tv.getSurfaceTexture() != null) {
            startFdMediaPlayer(tv, tv.getSurfaceTexture(), localFile, generation);
        }
    }

    private void startFdMediaPlayer(final TextureView tv, SurfaceTexture surfaceTexture,
                                    final File localFile, final int generation) {
        releaseFdMediaPlayerOnly();
        if (destroyed || generation != bindGeneration || fallbackTextureView != tv) return;
        // Release previous Surface before creating a new one.
        final Surface decodeSurface = new Surface(surfaceTexture);
        fallbackSurface = decodeSurface;
        // Use in-process MediaExtractor/MediaCodec for local and authenticated files.
        LocalVideoDecoder.Handle dh = LocalVideoDecoder.start(localFile, decodeSurface,
                isGif, !pausedByLifecycle && !userPaused,
                new LocalVideoDecoder.Listener() {
                    @Override
                    public void onPrepared(long durationMs, int width, int height) {
                        if (destroyed || generation != bindGeneration
                                || fallbackTextureView != tv) return;
                        decodePlaying = !pausedByLifecycle && !userPaused;
                        Log.i("F4THarpy", "decode prepared url=" + currentUrl
                                + " dur=" + durationMs
                                + " size=" + width + "x" + height);
                        if (bufferingSpinner != null) {
                            bufferingSpinner.setVisibility(View.GONE);
                        }
                        if (errorView != null) errorView.setVisibility(View.GONE);
                        fallbackVideoWidth = width;
                        fallbackVideoHeight = height;
                        applyFallbackTransform(tv, width, height);
                        updateButtons();
                        scheduleAutoHide();
                    }

                    @Override
                    public void onFirstFrame() {
                    }

                    @Override
                    public void onError() {
                        if (decodeHandle == null) return;
                        if (destroyed || generation != bindGeneration) return;
                        Log.w("F4THarpy", "decode error url=" + currentUrl);
                        showFdFallbackError(localFile);
                    }

                    @Override
                    public void onCompletion() {
                        if (destroyed || generation != bindGeneration) return;
                        decodePlaying = false;
                        if (!isGif) {
                            completed = true;
                            updateButtons();
                            setChromeVisible(true);
                        }
                    }

                    @Override
                    public void onStateChanged(boolean playing) {
                        decodePlaying = playing;
                        if (!destroyed && generation == bindGeneration) {
                            updateButtons();
                        }
                    }
                });
        if (dh != null) {
            decodeHandle = dh;
            return;
        }
        try {
            decodeSurface.release();
        } catch (Throwable ignored) {
        }
        fallbackSurface = null;
        final MediaPlayer mp = new MediaPlayer();
        fallbackPlayer = mp;
        final Surface mpSurface = new Surface(surfaceTexture);
        fallbackSurface = mpSurface;
        try {
            mp.setSurface(mpSurface);
            mp.setAudioAttributes(new AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_MOVIE)
                    .build());
            mp.setOnPreparedListener(new MediaPlayer.OnPreparedListener() {
                @Override
                public void onPrepared(MediaPlayer player) {
                    if (destroyed || generation != bindGeneration || fallbackPlayer != mp) return;
                    activePlayer = player;
                    Log.i("F4THarpy", "FD media prepared url=" + currentUrl
                            + " dur=" + player.getDuration()
                            + " size=" + player.getVideoWidth() + "x" + player.getVideoHeight());
                    if (bufferingSpinner != null) bufferingSpinner.setVisibility(View.GONE);
                    if (errorView != null) errorView.setVisibility(View.GONE);
                    try {
                        player.setLooping(isGif);
                        float vol = (isGif || muted) ? 0f : 1f;
                        player.setVolume(vol, vol);
                        if (speedIndex != 1) applyPlaybackSpeed();
                        fallbackVideoWidth = player.getVideoWidth();
                        fallbackVideoHeight = player.getVideoHeight();
                        applyFallbackTransform(tv, fallbackVideoWidth, fallbackVideoHeight);
                        if (!pausedByLifecycle && !userPaused) {
                            player.start();
                        }
                        updateButtons();
                        scheduleAutoHide();
                    } catch (Throwable t) {
                        Log.w("F4THarpy", "FD fallback start failed", t);
                        showFdFallbackError(localFile);
                    }
                }
            });
            mp.setOnVideoSizeChangedListener(new MediaPlayer.OnVideoSizeChangedListener() {
                @Override
                public void onVideoSizeChanged(MediaPlayer player, int width, int height) {
                    if (destroyed || generation != bindGeneration || fallbackPlayer != mp) return;
                    fallbackVideoWidth = width;
                    fallbackVideoHeight = height;
                    applyFallbackTransform(tv, width, height);
                }
            });
            mp.setOnCompletionListener(new MediaPlayer.OnCompletionListener() {
                @Override
                public void onCompletion(MediaPlayer player) {
                    if (destroyed || generation != bindGeneration || fallbackPlayer != mp) return;
                    if (isGif) {
                        try {
                            player.seekTo(0);
                            player.start();
                        } catch (Throwable ignored) {
                        }
                    } else {
                        completed = true;
                        updateButtons();
                        setChromeVisible(true);
                    }
                }
            });
            mp.setOnErrorListener(new MediaPlayer.OnErrorListener() {
                @Override
                public boolean onError(MediaPlayer player, int what, int extra) {
                    if (destroyed || generation != bindGeneration || fallbackPlayer != mp) return true;
                    Log.w("F4THarpy", "FD fallback error url=" + currentUrl
                            + " what=" + what + " extra=" + extra
                            + " bytes=" + localFile.length());
                    showFdFallbackError(localFile);
                    return true;
                }
            });
            // Open local files through framework-managed path.
            mp.setDataSource(activity, android.net.Uri.fromFile(localFile));
            mp.prepareAsync();
        } catch (Throwable t) {
            Log.w("F4THarpy", "FD fallback prepare failed", t);
            showFdFallbackError(localFile);
        }
    }

    private void showFdFallbackError(File localFile) {
        releaseFdFallback();
        if (localFile != null && localFile.exists()) localFile.delete();
        activePlayer = null;
        if (bufferingSpinner != null) bufferingSpinner.setVisibility(View.GONE);
        if (errorView != null) errorView.setVisibility(View.VISIBLE);
        setChromeVisible(true);
        updateButtons();
    }

    private void applyFallbackTransform(TextureView tv, int videoWidth, int videoHeight) {
        if (tv == null || videoWidth <= 0 || videoHeight <= 0) return;
        int vw = tv.getWidth();
        int vh = tv.getHeight();
        if (vw <= 0 || vh <= 0) return;
        float viewRatio = (float) vw / (float) vh;
        float videoRatio = (float) videoWidth / (float) videoHeight;
        float scaleX = 1f;
        float scaleY = 1f;
        if (videoRatio < viewRatio) {
            scaleX = videoRatio / viewRatio;
        } else {
            scaleY = viewRatio / videoRatio;
        }
        Matrix m = new Matrix();
        m.setScale(scaleX, scaleY, vw / 2f, vh / 2f);
        tv.setTransform(m);
    }

    private void releaseFdMediaPlayerOnly() {
        if (decodeHandle != null) {
            LocalVideoDecoder.release(decodeHandle);
            decodeHandle = null;
            decodePlaying = false;
        }
        MediaPlayer mp = fallbackPlayer;
        fallbackPlayer = null;
        if (activePlayer == mp) activePlayer = null;
        if (mp != null) {
            try {
                mp.stop();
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
        if (fallbackSurface != null) {
            try {
                fallbackSurface.release();
            } catch (Throwable ignored) {
            }
            fallbackSurface = null;
        }
    }

    private void releaseFdFallback() {
        releaseFdMediaPlayerOnly();
        if (fallbackTextureView != null) {
            fallbackTextureView.setSurfaceTextureListener(null);
            ViewGroup parent = (ViewGroup) fallbackTextureView.getParent();
            if (parent != null) parent.removeView(fallbackTextureView);
            fallbackTextureView = null;
        }
        videoView.setVisibility(View.VISIBLE);
    }

    void destroy() {
        destroyed = true;
        releaseFdFallback();
        handler.removeCallbacks(hideChromeTask);
        handler.removeCallbacks(showBufferTask);
        handler.removeCallbacks(progressTick);
        dismissQualitySheetIfOpen();
        if (landscape) {
            landscape = false;
            try {
                activity.setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED);
            } catch (Throwable ignored) {
            }
        }
        try {
            videoView.setKeepScreenOn(false);
            videoView.stopPlayback();
        } catch (Throwable ignored) {
        }
        activePlayer = null;
    }

    /** Exits landscape fullscreen. */
    boolean exitFullscreenIfActive() {
        if (!landscape) return false;
        toggleFullscreenRotation();
        return true;
    }

    private void buildCenterIndicators() {
        centerBurst = makeCenterCircle();
        centerBurstIcon = new ImageView(activity);
        centerBurstIcon.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
        centerBurst.addView(centerBurstIcon, new FrameLayout.LayoutParams(
                dp(42), dp(42), Gravity.CENTER));
        centerBurst.setVisibility(View.GONE);
        container.addView(centerBurst, new FrameLayout.LayoutParams(
                dp(72), dp(72), Gravity.CENTER));

        replayBtn = makeCenterCircle();
        ImageView replayIcon = HarpyIcons.create(activity,
                HarpyIcons.Icon.REPLAY, dp(42), Color.WHITE);
        FrameLayout.LayoutParams replayParams = new FrameLayout.LayoutParams(
                dp(42), dp(42), Gravity.CENTER);
        replayBtn.addView(replayIcon, replayParams);
        HarpyA11y.decorative(replayIcon);
        HarpyA11y.button(replayBtn, HarpyI18n.t("video.replay", "replay"));
        replayBtn.setVisibility(View.GONE);
        replayBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                completed = false;
                replayBtn.setVisibility(View.GONE);
                videoView.seekTo(0);
                videoView.start();
                updateButtons();
                scheduleAutoHide();
                handler.removeCallbacks(progressTick);
                handler.post(progressTick);
            }
        });
        container.addView(replayBtn, new FrameLayout.LayoutParams(
                dp(72), dp(72), Gravity.CENTER));

        bufferingSpinner = new HarpySpinner(activity, theme.primary);
        bufferingSpinner.setVisibility(View.GONE);
        container.addView(bufferingSpinner, new FrameLayout.LayoutParams(
                dp(44), dp(44), Gravity.CENTER));

        errorView = new TextView(activity);
        errorView.setText(HarpyI18n.t("video.play_error", "couldn't play video, tap to retry"));
        errorView.setTextColor(Color.WHITE);
        errorView.setTextSize(16);
        errorView.setTypeface(Fonts.comfortaaLight(activity));
        errorView.setGravity(Gravity.CENTER);
        errorView.setPadding(dp(16), dp(12), dp(16), dp(12));
        GradientDrawable errorBg = new GradientDrawable();
        errorBg.setColor(0xB3000000);
        errorBg.setCornerRadius(dp(8));
        errorView.setBackground(errorBg);
        errorView.setClickable(true);
        HarpyA11y.button(errorView,
                HarpyI18n.t("video.play_error", "couldn't play video, tap to retry"));
        errorView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                pendingAutoStart = true;
                userPaused = false;
                pausedByLifecycle = false;
                completed = false;
                if (replayBtn != null) replayBtn.setVisibility(View.GONE);
                prepareCurrent();
            }
        });
        errorView.setVisibility(View.GONE);
        container.addView(errorView, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.WRAP_CONTENT,
                FrameLayout.LayoutParams.WRAP_CONTENT, Gravity.CENTER));
    }

    private FrameLayout makeCenterCircle() {
        FrameLayout view = new FrameLayout(activity);
        GradientDrawable bg = new GradientDrawable();
        bg.setShape(GradientDrawable.OVAL);
        bg.setColor(0x73000000);
        view.setBackground(bg);
        return view;
    }

    private void buildBottomChrome(int bottomInsetPx) {
        bottomChrome = new LinearLayout(activity);
        bottomChrome.setOrientation(LinearLayout.VERTICAL);
        GradientDrawable grad = new GradientDrawable(
                GradientDrawable.Orientation.BOTTOM_TOP,
                new int[]{0x99000000, 0x00000000});
        bottomChrome.setBackground(grad);
        bottomChrome.setPadding(dp(12), dp(12), dp(12), bottomInsetPx + dp(10));

        seekBar = new HarpySlider(activity, theme);
        seekBar.setMax(1000);
        seekBar.setPadding(dp(4), dp(4), dp(4), dp(4));
        seekBar.setCustomColors(0x4DFFFFFF, theme.primary);
        seekBar.setOnChangeListener(new HarpySlider.OnChangeListener() {
            @Override
            public void onProgressChanged(HarpySlider bar, int progress, boolean fromUser) {
                if (!fromUser) return;
                if (decodeHandle != null) {
                    long decodeDur = LocalVideoDecoder.getDurationMs(decodeHandle);
                    if (decodeDur > 0L) {
                        long target = decodeDur * progress / 1000L;
                        LocalVideoDecoder.seekTo(decodeHandle, target);
                        if (timeLabel != null) {
                            timeLabel.setText(formatMs((int) target)
                                    + " / " + formatMs((int) decodeDur));
                        }
                    }
                    return;
                }
                int dur = videoView.getDuration();
                if (dur > 0) {
                    int target = (int) ((long) dur * progress / 1000L);
                    videoView.seekTo(target);
                    if (timeLabel != null) {
                        timeLabel.setText(formatMs(target) + " / " + formatMs(dur));
                    }
                }
            }

            @Override
            public void onStartTrackingTouch(HarpySlider bar) {
                scrubbing = true;
                handler.removeCallbacks(hideChromeTask);
            }

            @Override
            public void onStopTrackingTouch(HarpySlider bar) {
                scrubbing = false;
                scheduleAutoHide();
            }
        });
        bottomChrome.addView(seekBar, new LinearLayout.LayoutParams(-1, dp(28)));

        LinearLayout controls = new LinearLayout(activity);
        controls.setOrientation(LinearLayout.HORIZONTAL);
        controls.setGravity(Gravity.CENTER_VERTICAL);
        controls.setPadding(0, dp(4), 0, 0);

        playPauseBtn = controlIconButton(HarpyIcons.Icon.PLAY, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                togglePlayPause();
            }
        });
        HarpyA11y.button(playPauseBtn, HarpyI18n.t("video.play_pause", "play or pause"));
        controls.addView(playPauseBtn);

        muteBtn = controlIconButton(HarpyIcons.Icon.VOLUME_ON, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                muted = !muted;
                applyVolume();
                updateButtons();
                scheduleAutoHide();
            }
        });
        HarpyA11y.button(muteBtn, HarpyI18n.t("video.mute", "toggle mute"));
        controls.addView(muteBtn);

        timeLabel = new TextView(activity);
        timeLabel.setText("0:00 / 0:00");
        timeLabel.setTextSize(13);
        timeLabel.setTextColor(Color.WHITE);
        timeLabel.setTypeface(Fonts.openSans(activity, false));
        LinearLayout.LayoutParams tp = new LinearLayout.LayoutParams(-2, -2);
        tp.leftMargin = dp(8);
        controls.addView(timeLabel, tp);

        controls.addView(new View(activity), new LinearLayout.LayoutParams(0, 1, 1f));

        speedBtn = new TextView(activity);
        speedBtn.setText(formatSpeed(SPEED_OPTIONS[speedIndex]));
        speedBtn.setTextSize(12);
        speedBtn.setTextColor(Color.WHITE);
        speedBtn.setTypeface(Fonts.openSans(activity, true));
        speedBtn.setGravity(Gravity.CENTER);
        speedBtn.setPadding(dp(8), dp(4), dp(8), dp(4));
        speedBtn.setBackground(HarpyButtons.transparentRipple(activity, theme, 12));
        HarpyA11y.button(speedBtn, HarpyI18n.t("video.speed", "playback speed"));
        speedBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                speedIndex = (speedIndex + 1) % SPEED_OPTIONS.length;
                updateSpeedButtonLabel();
                applyPlaybackSpeed();
                scheduleAutoHide();
            }
        });
        controls.addView(speedBtn, new LinearLayout.LayoutParams(-2, dp(32)));

        if (android.os.Build.VERSION.SDK_INT >= 26) {
            pipBtn = controlIconButton(HarpyIcons.Icon.RECT_DOCK,
                    new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            if (pipListener != null) pipListener.onPipRequested();
                        }
                    });
            HarpyA11y.button(pipBtn, HarpyI18n.t("video.pip", "picture-in-picture"));
            controls.addView(pipBtn);
        }

        qualityBtn = controlIconButton(HarpyIcons.Icon.VIDEO_SETTINGS,
                new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        showQualitySheet();
                    }
                });
        HarpyA11y.button(qualityBtn, HarpyI18n.t("video.quality", "video quality"));
        controls.addView(qualityBtn);

        fullscreenBtn = controlIconButton(HarpyIcons.Icon.FULLSCREEN,
                new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        toggleFullscreenRotation();
                    }
                });
        HarpyA11y.button(fullscreenBtn, HarpyI18n.t("video.fullscreen", "toggle fullscreen"));
        controls.addView(fullscreenBtn);

        bottomChrome.addView(controls, new LinearLayout.LayoutParams(-1, -2));

        FrameLayout.LayoutParams chromeParams = new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.WRAP_CONTENT,
                Gravity.BOTTOM);
        container.addView(bottomChrome, chromeParams);
    }

    private ImageView controlIconButton(HarpyIcons.Icon icon, View.OnClickListener onClick) {
        ImageView btn = HarpyIcons.create(activity, icon, dp(20), Color.WHITE);
        btn.setPadding(dp(14), dp(14), dp(14), dp(14));
        btn.setMinimumWidth(dp(48));
        btn.setMinimumHeight(dp(48));
        btn.setLayoutParams(new LinearLayout.LayoutParams(dp(48), dp(48)));
        btn.setClickable(true);
        btn.setOnClickListener(onClick);
        return btn;
    }

    private void attachGestureLayer() {
        final GestureDetector detector = new GestureDetector(activity,
                new GestureDetector.SimpleOnGestureListener() {
                    @Override
                    public boolean onDown(MotionEvent e) {
                        return true;
                    }

                    @Override
                    public boolean onSingleTapConfirmed(MotionEvent e) {
                        if (isGif) {
                            if (activePlayer != null && !videoView.isPlaying()) {
                                userPaused = false;
                                pendingAutoStart = false;
                                try {
                                    videoView.start();
                                } catch (Throwable ignored) {
                                }
                                updateButtons();
                            } else if (errorView != null && errorView.getVisibility() == View.VISIBLE) {
                                pendingAutoStart = true;
                                prepareCurrent();
                            } else {
                                setChromeVisible(!chromeVisible);
                            }
                            return true;
                        }
                        if (!chromeVisible) {
                            setChromeVisible(true);
                            scheduleAutoHide();
                        } else {
                            togglePlayPause();
                        }
                        return true;
                    }

                    @Override
                    public boolean onDoubleTap(MotionEvent e) {
                        if (isGif) return false;
                        int w = container.getWidth();
                        if (w <= 0) return false;
                        float x = e.getX();
                        if (x < w / 3f) {
                            seekBy(-SEEK_STEP_MS);
                            return true;
                        } else if (x > w * 2f / 3f) {
                            seekBy(SEEK_STEP_MS);
                            return true;
                        }
                        return false;
                    }

                    @Override
                    public boolean onFling(MotionEvent e1, MotionEvent e2,
                                           float velocityX, float velocityY) {
                        if (pageListener == null || e1 == null || e2 == null) return false;
                        float dx = e2.getX() - e1.getX();
                        float dy = e2.getY() - e1.getY();
                        if (Math.abs(dx) <= Math.abs(dy) * 1.5f) return false;
                        if (Math.abs(dx) < container.getWidth() * 0.18f) return false;
                        if (Math.abs(velocityX) < 200f) return false;
                        return pageListener.onPage(dx < 0 ? 1 : -1);
                    }
                });

        container.setOnTouchListener(new View.OnTouchListener() {
            @Override
            public boolean onTouch(View v, MotionEvent event) {
                return detector.onTouchEvent(event);
            }
        });
    }

    private void togglePlayPause() {
        if (decodeHandle != null) {
            if (completed) {
                completed = false;
                userPaused = false;
                if (replayBtn != null) replayBtn.setVisibility(View.GONE);
                LocalVideoDecoder.seekTo(decodeHandle, 0L);
                LocalVideoDecoder.play(decodeHandle);
                decodePlaying = true;
                flashCenter(HarpyIcons.Icon.PLAY);
            } else if (decodePlaying) {
                LocalVideoDecoder.pause(decodeHandle);
                decodePlaying = false;
                userPaused = true;
                pendingAutoStart = false;
                flashCenter(HarpyIcons.Icon.PAUSE);
            } else {
                userPaused = false;
                LocalVideoDecoder.play(decodeHandle);
                decodePlaying = true;
                flashCenter(HarpyIcons.Icon.PLAY);
            }
            handler.removeCallbacks(progressTick);
            handler.post(progressTick);
            updateButtons();
            scheduleAutoHide();
            return;
        }
        if (completed) {
            completed = false;
            userPaused = false;
            if (replayBtn != null) replayBtn.setVisibility(View.GONE);
            videoView.seekTo(0);
            videoView.start();
            flashCenter(HarpyIcons.Icon.PLAY);
            handler.removeCallbacks(progressTick);
            handler.post(progressTick);
        } else if (videoView.isPlaying()) {
            videoView.pause();
            userPaused = true;
            pendingAutoStart = false;
            flashCenter(HarpyIcons.Icon.PAUSE);
        } else {
            userPaused = false;
            if (activePlayer != null) {
                videoView.start();
            } else {
                pendingAutoStart = true;
            }
            flashCenter(HarpyIcons.Icon.PLAY);
            handler.removeCallbacks(progressTick);
            handler.post(progressTick);
        }
        updateButtons();
        scheduleAutoHide();
    }

    private void seekBy(int deltaMs) {
        if (decodeHandle != null) {
            long dur = LocalVideoDecoder.getDurationMs(decodeHandle);
            if (dur <= 0L) return;
            long next = Math.max(0L, Math.min(dur,
                    LocalVideoDecoder.getPositionMs(decodeHandle) + deltaMs));
            LocalVideoDecoder.seekTo(decodeHandle, next);
            try {
                container.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
            } catch (Throwable ignored) {
            }
            flashCenter(deltaMs < 0 ? HarpyIcons.Icon.SEEK_BACK : HarpyIcons.Icon.SEEK_FWD);
            updateProgress();
            scheduleAutoHide();
            return;
        }
        int dur = videoView.getDuration();
        if (dur <= 0) return;
        int next = Math.max(0, Math.min(dur, videoView.getCurrentPosition() + deltaMs));
        videoView.seekTo(next);
        try {
            container.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
        } catch (Throwable ignored) {
        }
        flashCenter(deltaMs < 0 ? HarpyIcons.Icon.SEEK_BACK : HarpyIcons.Icon.SEEK_FWD);
        updateProgress();
        scheduleAutoHide();
    }

    private void flashCenter(HarpyIcons.Icon icon) {
        if (centerBurst == null || centerBurstIcon == null) return;
        HarpyIcons.setIcon(centerBurstIcon, icon, dp(42), Color.WHITE);
        centerBurst.animate().cancel();
        centerBurst.setScaleX(0.8f);
        centerBurst.setScaleY(0.8f);
        centerBurst.setAlpha(1f);
        centerBurst.setVisibility(View.VISIBLE);
        centerBurst.animate()
                .scaleX(1.2f)
                .scaleY(1.2f)
                .alpha(0f)
                .setDuration(500L)
                .withEndAction(new Runnable() {
                    @Override
                    public void run() {
                        if (centerBurst != null) centerBurst.setVisibility(View.GONE);
                    }
                })
                .start();
    }

    private void setChromeVisible(boolean visible) {
        chromeVisible = visible;
        if (chromeListener != null) {
            chromeListener.onChromeVisibilityChanged(visible);
        }
        if (bottomChrome == null) return;
        if (isGif) {
            bottomChrome.animate().cancel();
            bottomChrome.setVisibility(View.GONE);
            return;
        }
        bottomChrome.animate().cancel();
        if (visible) {
            bottomChrome.setVisibility(View.VISIBLE);
            bottomChrome.animate().translationY(0f).alpha(1f).setDuration(250L).start();
        } else {
            float shift = bottomChrome.getHeight() > 0
                    ? bottomChrome.getHeight() * 0.33f : dp(32);
            bottomChrome.animate().translationY(shift).alpha(0f).setDuration(250L)
                    .withEndAction(new Runnable() {
                        @Override
                        public void run() {
                            if (!chromeVisible && bottomChrome != null) {
                                bottomChrome.setVisibility(View.INVISIBLE);
                            }
                        }
                    }).start();
        }
    }

    private void scheduleAutoHide() {
        handler.removeCallbacks(hideChromeTask);
        if (isGif) return;
        if (videoView.isPlaying() && !scrubbing && !completed) {
            handler.postDelayed(hideChromeTask, AUTO_HIDE_MS);
        }
    }

    private void applyVolume() {
        if (activePlayer != null) {
            try {
                float v = muted ? 0f : 1f;
                activePlayer.setVolume(v, v);
            } catch (Throwable ignored) {
            }
        }
    }

    private void updateButtons() {
        if (playPauseBtn != null) {
            HarpyIcons.setIcon(playPauseBtn,
                    videoView.isPlaying() ? HarpyIcons.Icon.PAUSE : HarpyIcons.Icon.PLAY,
                    dp(20), Color.WHITE);
        }
        if (muteBtn != null) {
            HarpyIcons.setIcon(muteBtn,
                    muted ? HarpyIcons.Icon.VOLUME_OFF : HarpyIcons.Icon.VOLUME_ON,
                    dp(20), Color.WHITE);
        }
        if (qualityBtn != null) {
            qualityBtn.setVisibility(!isGif && qualityUrls.size() > 1 ? View.VISIBLE : View.GONE);
        }
        if (fullscreenBtn != null) {
            HarpyIcons.setIcon(fullscreenBtn,
                    landscape ? HarpyIcons.Icon.FULLSCREEN_EXIT : HarpyIcons.Icon.FULLSCREEN,
                    dp(20), Color.WHITE);
        }
        videoView.setKeepScreenOn(videoView.isPlaying());
    }

    private void updateProgress() {
        if (scrubbing) return;
        if (decodeHandle != null) {
            long dur = LocalVideoDecoder.getDurationMs(decodeHandle);
            long pos = LocalVideoDecoder.getPositionMs(decodeHandle);
            if (dur > 0L) {
                if (seekBar != null) {
                    seekBar.setProgress((int) (pos * 1000L / dur));
                }
                if (timeLabel != null) {
                    timeLabel.setText(formatMs((int) pos) + " / " + formatMs((int) dur));
                }
            }
            return;
        }
        int dur = videoView.getDuration();
        int pos = videoView.getCurrentPosition();
        if (dur > 0) {
            if (seekBar != null) {
                seekBar.setProgress((int) ((long) pos * 1000L / dur));
            }
            if (timeLabel != null) {
                timeLabel.setText(formatMs(pos) + " / " + formatMs(dur));
            }
        }
    }

    private void toggleFullscreenRotation() {
        landscape = !landscape;
        try {
            activity.setRequestedOrientation(landscape
                    ? ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
                    : ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED);
        } catch (Throwable ignored) {
        }
        updateButtons();
        scheduleAutoHide();
    }

    /** Quality selector bottom sheet. */
    private void showQualitySheet() {
        if (activity.getWindow() == null) return;
        View decorView = activity.getWindow().getDecorView();
        if (!(decorView instanceof ViewGroup)) return;
        final ViewGroup decor = (ViewGroup) decorView;
        if (decor.findViewWithTag(QUALITY_SHEET_TAG) != null) return;

        final FrameLayout overlay = new FrameLayout(activity);
        overlay.setTag(QUALITY_SHEET_TAG);
        overlay.setLayoutParams(new FrameLayout.LayoutParams(-1, -1));

        final View scrim = new View(activity);
        scrim.setBackgroundColor(0x99000000);
        scrim.setAlpha(0f);
        overlay.addView(scrim, new FrameLayout.LayoutParams(-1, -1));

        final LinearLayout panel = new LinearLayout(activity);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setPadding(0, dp(8), 0, bottomInsetPx + dp(16));
        panel.setClickable(true);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(theme.solidCard1);
        float r = dp(12);
        bg.setCornerRadii(new float[]{r, r, r, r, 0f, 0f, 0f, 0f});
        panel.setBackground(bg);

        scrim.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dismissOverlayAnimated(overlay, scrim, panel);
            }
        });
        overlay.setFocusableInTouchMode(true);
        overlay.requestFocus();
        overlay.setOnKeyListener(new View.OnKeyListener() {
            @Override
            public boolean onKey(View v, int keyCode, KeyEvent event) {
                if (keyCode == KeyEvent.KEYCODE_BACK
                        && event.getAction() == KeyEvent.ACTION_UP) {
                    dismissOverlayAnimated(overlay, scrim, panel);
                    return true;
                }
                return false;
            }
        });

        View handle = new View(activity);
        GradientDrawable handleBg = new GradientDrawable();
        handleBg.setColor(HarpyTheme.withAlpha(theme.text, 0x33));
        handleBg.setCornerRadius(dp(2));
        handle.setBackground(handleBg);
        LinearLayout.LayoutParams handleParams =
                new LinearLayout.LayoutParams(dp(50), dp(4));
        handleParams.gravity = Gravity.CENTER_HORIZONTAL;
        handleParams.topMargin = dp(8);
        handleParams.bottomMargin = dp(8);
        panel.addView(handle, handleParams);

        TextView title = new TextView(activity);
        title.setText(HarpyI18n.t("media.video_quality", "video quality"));
        title.setTextSize(16);
        title.setTypeface(Fonts.comfortaaLight(activity));
        title.setTextColor(theme.accent);
        title.setGravity(Gravity.CENTER);
        title.setPadding(dp(16), dp(4), dp(16), dp(12));
        panel.addView(title);

        final String[] tiers = {"best", "normal", "small"};
        for (final String tier : tiers) {
            LinearLayout row = new LinearLayout(activity);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(dp(20), 0, dp(20), 0);
            row.setMinimumHeight(dp(52));
            row.addView(buildRadio(tier.equals(selectedQuality)));
            TextView label = new TextView(activity);
            label.setText("best".equals(tier)
                    ? HarpyI18n.t("media.quality_best", "best")
                    : "normal".equals(tier)
                    ? HarpyI18n.t("media.quality_normal", "normal")
                    : HarpyI18n.t("media.quality_small", "small"));
            label.setTextSize(16);
            label.setTypeface(Fonts.comfortaaLight(activity));
            label.setTextColor(theme.text);
            LinearLayout.LayoutParams labelParams =
                    new LinearLayout.LayoutParams(0, -2, 1f);
            labelParams.leftMargin = dp(12);
            row.addView(label, labelParams);
            row.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (!tier.equals(selectedQuality)) {
                        selectedQuality = tier;
                        String targetUrl = qualityUrls.get(tier);
                        if (targetUrl != null && !targetUrl.isEmpty()) {
                            try {
                                pendingSeekMs = Math.max(0, videoView.getCurrentPosition());
                                pendingAutoStart = !userPaused;
                                activePlayer = null;
                                completed = false;
                                currentUrl = targetUrl;
                                prepareCurrent();
                            } catch (Throwable ignored) {
                            }
                        }
                    }
                    dismissOverlayAnimated(overlay, scrim, panel);
                }
            });
            panel.addView(row);
        }

        overlay.addView(panel, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                Gravity.BOTTOM));
        decor.addView(overlay);
        int fallback = activity.getResources().getDisplayMetrics().heightPixels;
        panel.setTranslationY(fallback);
        scrim.animate().alpha(1f).setDuration(250).start();
        panel.post(new Runnable() {
            @Override
            public void run() {
                int h = panel.getHeight();
                panel.setTranslationY(h > 0 ? h : panel.getTranslationY());
                panel.animate().translationY(0f).setDuration(250).start();
            }
        });
    }

    boolean dismissQualitySheetIfOpen() {
        if (activity.getWindow() == null) return false;
        View decorView = activity.getWindow().getDecorView();
        if (!(decorView instanceof ViewGroup)) return false;
        View overlay = ((ViewGroup) decorView).findViewWithTag(QUALITY_SHEET_TAG);
        if (overlay == null) return false;
        dismissOverlay(overlay);
        return true;
    }

    private void dismissOverlayAnimated(final View overlay, View scrim, View panel) {
        if (overlay.getTag() == null) return;
        overlay.setTag(null);
        scrim.animate().alpha(0f).setDuration(200).start();
        float targetY = panel.getHeight() > 0 ? panel.getHeight() : dp(280);
        panel.animate().translationY(targetY).setDuration(200)
                .withEndAction(new Runnable() {
                    @Override
                    public void run() {
                        dismissOverlay(overlay);
                    }
                }).start();
    }

    private View buildRadio(boolean selected) {
        FrameLayout radio = new FrameLayout(activity);
        GradientDrawable outer = new GradientDrawable();
        outer.setShape(GradientDrawable.OVAL);
        outer.setColor(Color.TRANSPARENT);
        outer.setStroke(Math.max(1, dp(2)), selected ? theme.accent : theme.subtext);
        radio.setBackground(outer);
        radio.setLayoutParams(new LinearLayout.LayoutParams(dp(20), dp(20)));
        if (selected) {
            View dot = new View(activity);
            GradientDrawable dotBg = new GradientDrawable();
            dotBg.setShape(GradientDrawable.OVAL);
            dotBg.setColor(theme.accent);
            dot.setBackground(dotBg);
            radio.addView(dot, new FrameLayout.LayoutParams(
                    dp(10), dp(10), Gravity.CENTER));
        }
        return radio;
    }

    private static void dismissOverlay(View overlay) {
        if (overlay != null && overlay.getParent() instanceof ViewGroup) {
            ((ViewGroup) overlay.getParent()).removeView(overlay);
        }
    }

    private void updateSpeedButtonLabel() {
        if (speedBtn != null && speedIndex >= 0 && speedIndex < SPEED_OPTIONS.length) {
            speedBtn.setText(formatSpeed(SPEED_OPTIONS[speedIndex]));
        }
    }

    private void applyPlaybackSpeed() {
        if (android.os.Build.VERSION.SDK_INT < 23 || isGif) return;
        MediaPlayer mp = activePlayer != null ? activePlayer : fallbackPlayer;
        if (mp == null) return;
        try {
            boolean wasPlaying = mp.isPlaying();
            android.media.PlaybackParams params = mp.getPlaybackParams();
            params.setSpeed(SPEED_OPTIONS[speedIndex]);
            mp.setPlaybackParams(params);
            if (!wasPlaying && mp.isPlaying()) {
                mp.pause();
            }
        } catch (Throwable ignored) {
        }
    }

    private static String formatSpeed(float speed) {
        if (Math.abs(speed - 0.5f) < 0.01f) return "0.5x";
        if (Math.abs(speed - 1.0f) < 0.01f) return "1x";
        if (Math.abs(speed - 1.25f) < 0.01f) return "1.25x";
        if (Math.abs(speed - 1.5f) < 0.01f) return "1.5x";
        if (Math.abs(speed - 2.0f) < 0.01f) return "2x";
        return String.format(Locale.US, "%.2fx", Float.valueOf(speed));
    }

    private static String formatMs(int ms) {
        int totalSeconds = Math.max(0, ms / 1000);
        int minutes = totalSeconds / 60;
        int seconds = totalSeconds % 60;
        return String.format(Locale.US, "%d:%02d", minutes, seconds);
    }

    private int dp(float value) {
        return HarpySpacing.dp(activity, value);
    }
}
