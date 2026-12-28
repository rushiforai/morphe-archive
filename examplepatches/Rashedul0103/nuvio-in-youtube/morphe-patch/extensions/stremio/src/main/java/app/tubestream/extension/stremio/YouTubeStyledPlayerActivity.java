package app.tubestream.extension.stremio;

import android.app.Activity;
import android.app.ActivityManager;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.content.res.ColorStateList;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.graphics.drawable.ClipDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.LayerDrawable;
import android.media.AudioManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.DisplayCutout;
import android.view.GestureDetector;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.ScaleGestureDetector;
import android.view.SurfaceView;
import android.graphics.ColorMatrix;
import android.graphics.ColorMatrixColorFilter;
import android.media.audiofx.LoudnessEnhancer;
import android.view.KeyEvent;
import android.view.TextureView;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.media3.common.AudioAttributes;
import androidx.media3.common.C;
import androidx.media3.common.Format;
import androidx.media3.common.MediaItem;
import androidx.media3.common.MimeTypes;
import androidx.media3.common.PlaybackException;
import androidx.media3.common.PlaybackParameters;
import androidx.media3.common.Player;
import androidx.media3.common.TrackSelectionOverride;
import androidx.media3.common.Tracks;
import androidx.media3.common.VideoSize;
import androidx.media3.common.text.Cue;
import androidx.media3.common.text.CueGroup;
import androidx.media3.datasource.DefaultHttpDataSource;
import androidx.media3.datasource.ResolvingDataSource;
import androidx.media3.exoplayer.DefaultLoadControl;
import androidx.media3.exoplayer.DefaultRenderersFactory;
import androidx.media3.exoplayer.ExoPlayer;
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory;

import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Default Player: Media3 ExoPlayer (~4.9 MB bundled AARs) with 100% programmatic
 * SurfaceView + TextView subtitle overlay + Nuvio-styled cinema controls and right-side glass drawer
 * (ZERO media3-ui, XML layout, or R.id lookups, preventing Resources$NotFoundException inside patched YouTube 21.35.448 APKs).
 *
 * Supports HLS, MKV, multi-audio, .srt/.vtt subtitles, quality/source/episode switching,
 * screen lock, brightness/volume/seek swipes, long-press 2x, pinch to fill, double-tap seek, next-episode countdown,
 * Stremio proxyHeaders forwarding (never logged), and external player (VLC / MX / mpv) fallback.
 */
public final class YouTubeStyledPlayerActivity extends Activity {
    private static final float[] SPEEDS = {0.5f, 0.75f, 1.0f, 1.25f, 1.5f, 2.0f};
    private static final String[] SUB_SIZES = {"Small", "Normal", "Large", "Extra large"};
    private static final float[] SUB_SIZE_SP = {14f, 18f, 24f, 30f};
    private static final String[] ASPECT_NAMES = {"Fit", "Fill", "Stretch"};
    private static final String ADDON_SUB_ID = "addon-sub";
    private static final float WATCHED_FRACTION = 0.92f;
    private static final int DRAG_NONE = 0;
    private static final int DRAG_VERTICAL = 1;
    private static final int DRAG_SEEK = 2;
    private static final int DRAG_BLOCKED = 3;

    // Nuvio OLED cinema palette
    private static final int NUVIO_DRAWER_BG = Color.argb(247, 13, 15, 20);
    private static final int NUVIO_DRAWER_BORDER = Color.argb(30, 255, 255, 255);
    private static final int NUVIO_GLASS_BG = Color.argb(199, 16, 18, 24);
    private static final int NUVIO_GLASS_BORDER = Color.argb(36, 255, 255, 255);
    private static final int NUVIO_GLASS_BORDER_STRONG = Color.argb(46, 255, 255, 255);
    private static final int NUVIO_SELECTED_ROW = Color.argb(28, 255, 255, 255);
    private static final int NUVIO_MUTED = Color.rgb(200, 204, 214);
    private static final int NUVIO_INK = Color.rgb(11, 13, 18);

    private final Handler main = new Handler(Looper.getMainLooper());
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private StremioClient client;

    private ExoPlayer player;
    private FrameLayout videoStage;
    private SurfaceView videoSurface;
    private TextView subtitleText;
    private AudioManager audioManager;
    private DefaultHttpDataSource.Factory httpFactory;
    // Set when a link's address doesn't reveal that it is an HLS or DASH playlist
    private String forcedMime;
    private String forcedMimeUrl;
    private String cappedUrl;
    static final String BROWSER_AGENT = "Mozilla/5.0 (Linux; Android 10; K) "
        + "AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0 Mobile Safari/537.36";
    private LibraryStore libraryStore;
    private AddonStore addonStore;

    private String streamUrl;
    private String proxyHeadersJson;
    private String metaId;
    private String mediaType;
    private String videoId;
    private String title;
    private String poster;
    private String episodeLabel;
    private String nextVideoId;

    private int videoW = 0;
    private int videoH = 0;
    private float videoPixelRatio = 1f;

    private boolean controlsVisible = true;
    private boolean userScrubbing = false;
    private boolean captionsActive = false;
    private boolean screenLocked = false;
    private boolean showRemainingTime = true;
    private boolean nextBannerDismissed = false;
    private boolean pinching = false;
    private int nextCountdownSec = 8;
    private int subtitleSizeIdx = 1;
    private int aspectMode = 0;

    // UI render caches to avoid redundant allocations / layout passes during playback ticks
    private Boolean lastPlayingUi = null;
    private long lastPosSec = -1L;
    private long lastDurSec = -2L;
    private boolean lastShowRemainingUi = true;
    private int lastSeekProgress = -1;
    private int lastBufferedProgress = -1;
    private int lastSubBottomMarginDp = -1;

    private String[] episodeIds;
    private String[] episodeLabels;
    private String streamAddon;
    private String streamQuality;
    private volatile String currentSubUrl;
    private volatile Map<String, String> streamHeaders = Collections.emptyMap();
    private boolean inForeground = true;
    private String currentSubLang;
    private boolean pendingAddonSub = false;
    private boolean launchingNext = false;
    private final SourceFallback fallback = new SourceFallback();
    private boolean[] episodeUnaired;
    private String imdbId;
    private final ExecutorService skipExecutor = Executors.newSingleThreadExecutor();
    private List<SkipSegments.Segment> skipSegments = Collections.emptyList();
    private SkipSegments.Segment offeredSkip;
    /** Episode whose credits were skipped: it counts as finished even below the usual mark. */
    private String creditsSkippedFor;
    private String skipLoadedFor;
    private Button skipBtn;
    private final Runnable skipTick = new Runnable() {
        @Override
        public void run() {
            if (isFinishing() || isDestroyed() || player == null) return;
            updateSkipButton();
            if (player.isPlaying()) main.postDelayed(this, 500L);
        }
    };
    private boolean switchingSource = false;
    private boolean inPip = false;
    private boolean stopped = false;
    private boolean pipExitPending = false;
    private boolean leavingForExternal = false;
    private boolean errorShowing = false;
    private static final String PIP_TOGGLE = "app.tubestream.extension.stremio.PIP_TOGGLE";
    private boolean pipReceiverOn = false;
    private final android.content.BroadcastReceiver pipReceiver = new android.content.BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            if (player == null || isFinishing()) return;
            if (player.getPlaybackState() == Player.STATE_ENDED) player.seekTo(0L);
            if (player.isPlaying()) player.pause();
            else player.play();
            updatePipParams();
        }
    };
    /** Only one player at a time, or a picture-in-picture window would keep playing underneath. */
    private static java.lang.ref.WeakReference<YouTubeStyledPlayerActivity> current;
    private boolean sheetLoading = false;
    private final List<StremioClient.SubtitleCandidate> subCache = new ArrayList<>();
    private String subCacheVideoId;
    private Button startOverBtn;
    private long subtitleDelayMs = 0L;
    private final ArrayDeque<Runnable> pendingCueRunnables = new ArrayDeque<>();
    private String currentSubRawCacheUrl = null;
    private String currentSubRawCacheText = null;
    private boolean currentSubUsesShiftedFile = false;
    private int subtitleShiftGen = 0;
    private static final Pattern SUB_TS_PATTERN =
        Pattern.compile("(\\d{2}):(\\d{2}):(\\d{2})([,.])(\\d{3})");

    private float speed = 1.0f;
    private boolean speedBoost = false;
    private float gestureStartX = 0f;
    private long gestureStartPos = 0L;
    private long gestureSeekTarget = -1L;
    private int dragMode = DRAG_NONE;

    private float gestureStartY = 0f;
    private float gestureStartBrightness = 0.5f;
    private float gestureStartVolume = 0f;
    // Boost above 100%, kept only while this player is open
    private float volumeBoost = 0f;      // 0..1  ->  +0..+10 dB
    private float brightnessBoost = 0f;  // 0..0.5  ->  picture up to 150%
    private LoudnessEnhancer loudness;
    private TextureView boostSurface;    // used only while the picture is brightened
    private boolean gestureRightSide = false;

    private LinearLayout topBar;
    private LinearLayout bottomBar;
    private SeekBar seekBar;
    private TextView timeCurrent;
    private TextView timeEnd;
    private FrameLayout centerControls;
    private FrameLayout centerPlaySlot;
    private View bufferingSpinner;
    private View dockSubDot;
    private Button unlockBtn;
    private TextView gestureHud;
    private LinearLayout nextBanner;
    private TextView nextBannerText;

    // Nuvio right-side glass drawer & error overlay
    private FrameLayout drawerScrim;
    private LinearLayout drawerPanel;
    private TextView drawerTitle;
    private TextView drawerBackBtn;
    private LinearLayout drawerList;
    private FrameLayout errorOverlay;
    private TextView errorDetailText;

    private final Runnable hideControlsRunnable = () -> {
        if (!userScrubbing && !isDrawerOpen() && player != null && player.isPlaying()) {
            setControlsVisible(false);
        }
    };

    private final Runnable hideHudRunnable = () -> {
        if (gestureHud != null) gestureHud.setVisibility(View.GONE);
    };

    private final Runnable hideUnlockRunnable = () -> {
        if (unlockBtn != null && screenLocked) unlockBtn.setVisibility(View.GONE);
    };

    private final Runnable hideStartOverRunnable = () -> {
        if (startOverBtn != null) startOverBtn.setVisibility(View.GONE);
    };

    // Progress UI only polls while visible and actively playing; hidden controls do no periodic UI work.
    private final Runnable uiTick = new Runnable() {
        @Override
        public void run() {
            if (isFinishing() || isDestroyed()) return;
            if (!controlsVisible || screenLocked || player == null || !player.isPlaying()) return;
            updateProgressUi();
            main.postDelayed(this, 500L);
        }
    };

    // Continue Watching is persisted every 15 seconds while playing, plus on pause/destroy.
    private final Runnable progressSaver = new Runnable() {
        @Override
        public void run() {
            if (isFinishing() || isDestroyed()) return;
            if (player != null && player.isPlaying() && libraryStore.getRememberProgress()) {
                saveCurrentPosition();
                main.postDelayed(this, 15_000L);
            }
        }
    };

    private final Runnable nextCountdownTick = new Runnable() {
        @Override
        public void run() {
            if (isFinishing() || isDestroyed()) return;
            if (!hasNext() || launchingNext || nextBannerDismissed || !libraryStore.getAutoplayNext()) {
                hideNextBanner();
                return;
            }
            if (player == null || !player.isPlaying()) return;
            long dur = player.getDuration();
            long remaining = dur - player.getCurrentPosition();
            if (dur > 30_000L && remaining > 0L && remaining <= 20_000L) {
                if (nextBanner.getVisibility() != View.VISIBLE) {
                    nextCountdownSec = 8;
                    nextBanner.setVisibility(View.VISIBLE);
                }
                nextBannerText.setText("Next episode in " + nextCountdownSec + "s");
                if (nextCountdownSec <= 0) {
                    hideNextBanner();
                    launchNextEpisode();
                    return;
                }
                nextCountdownSec--;
            } else {
                hideNextBanner();
            }
            main.postDelayed(this, 1000L);
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        YouTubeStyledPlayerActivity previous = current != null ? current.get() : null;
        if (previous != null && previous != this) previous.finish();
        current = new java.lang.ref.WeakReference<>(this);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE);
        applyImmersiveMode();

        libraryStore = LibraryStore.getInstance(this);
        addonStore = AddonStore.getInstance(this);
        client = new StremioClient(this);
        audioManager = (AudioManager) getSystemService(Context.AUDIO_SERVICE);

        streamUrl = getIntent().getStringExtra("stream_url");
        proxyHeadersJson = getIntent().getStringExtra("proxy_headers");
        metaId = getIntent().getStringExtra("meta_id");
        mediaType = getIntent().getStringExtra("media_type");
        videoId = getIntent().getStringExtra("video_id");
        title = getIntent().getStringExtra("title");
        poster = getIntent().getStringExtra("poster");
        episodeLabel = getIntent().getStringExtra("episode_label");
        nextVideoId = getIntent().getStringExtra("next_video_id");
        episodeIds = getIntent().getStringArrayExtra("episode_ids");
        episodeLabels = getIntent().getStringArrayExtra("episode_labels");
        episodeUnaired = getIntent().getBooleanArrayExtra("episode_unaired");
        imdbId = getIntent().getStringExtra("imdb_id");
        streamAddon = getIntent().getStringExtra("stream_addon");
        streamQuality = getIntent().getStringExtra("stream_quality");
        subtitleSizeIdx = libraryStore.getSubSizeIdx();
        aspectMode = libraryStore.getAspectMode();

        if (streamUrl == null || (!streamUrl.startsWith("https://") && !streamUrl.startsWith("http://"))) {
            Toast.makeText(this, "Only direct HTTP/HTTPS streams are supported.", Toast.LENGTH_LONG).show();
            finish();
            return;
        }
        HostUiBridge.setActiveSession(videoId, streamUrl, null);

        FrameLayout root = new FrameLayout(this);
        root.setBackgroundColor(Color.BLACK);

        // Pure programmatic video surface (avoids media3-ui PlayerView XML/R.layout lookups)
        videoStage = new FrameLayout(this);
        videoStage.setBackgroundColor(Color.BLACK);
        videoSurface = new SurfaceView(this);
        videoStage.addView(videoSurface, new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT, Gravity.CENTER
        ));
        videoStage.addOnLayoutChangeListener((v, l, t, r, b, ol, ot, or, ob) -> updateSurfaceAspect());
        root.addView(videoStage, new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT
        ));

        // Zero-dependency crisp subtitle overlay
        subtitleText = new TextView(this);
        subtitleText.setTextColor(Color.WHITE);
        subtitleText.setGravity(Gravity.CENTER_HORIZONTAL);
        subtitleText.setShadowLayer(6f, 0f, 2f, Color.BLACK);
        subtitleText.setPadding(dp(14), dp(5), dp(14), dp(5));
        subtitleText.setVisibility(View.GONE);
        FrameLayout.LayoutParams flp = new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT,
            Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL
        );
        flp.setMargins(dp(28), 0, dp(28), dp(104));
        root.addView(subtitleText, flp);
        applySubtitleStyle();

        // Nuvio top bar (soft dark scrim, clean title stack, minimal glass icon controls)
        topBar = new LinearLayout(this);
        topBar.setOrientation(LinearLayout.HORIZONTAL);
        topBar.setGravity(Gravity.CENTER_VERTICAL);
        topBar.setPadding(dp(18), dp(14), dp(18), dp(22));
        topBar.setBackground(new GradientDrawable(
            GradientDrawable.Orientation.TOP_BOTTOM,
            new int[]{Color.argb(214, 0, 0, 0), Color.argb(108, 0, 0, 0), Color.argb(24, 0, 0, 0), Color.TRANSPARENT}
        ));
        rebuildOverlayBar();
        root.addView(topBar, new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.TOP
        ));

        // Nuvio bottom cinema dock (white seekbar, elapsed/remaining time, quick action row)
        bottomBar = buildBottomBar();
        root.addView(bottomBar, new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.BOTTOM
        ));

        // Respect camera cutout safe insets while video & scrims extend full-bleed edge-to-edge
        root.setOnApplyWindowInsetsListener((v, insets) -> {
            if (Build.VERSION.SDK_INT >= 28) {
                DisplayCutout cutout = insets.getDisplayCutout();
                int safeLeft = cutout != null ? cutout.getSafeInsetLeft() : 0;
                int safeRight = cutout != null ? cutout.getSafeInsetRight() : 0;
                int topPad = Math.max(dp(14), cutout != null ? cutout.getSafeInsetTop() : 0);
                int baseH = dp(18);
                if (topBar != null) {
                    topBar.setPadding(baseH + safeLeft, topPad, baseH + safeRight, dp(22));
                }
                if (bottomBar != null) {
                    bottomBar.setPadding(baseH + safeLeft, dp(22), baseH + safeRight, dp(8));
                }
            }
            return insets;
        });

        // Nuvio borderless center transport cluster (glass -10 / white Play / glass +10)
        centerControls = buildCenterControls();
        root.addView(centerControls, new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.CENTER
        ));

        // Subtle buffering spinner shown during STATE_BUFFERING
        bufferingSpinner = new LoadingRingView(this);
        bufferingSpinner.setContentDescription("Loading");
        bufferingSpinner.setVisibility(View.GONE);
        root.addView(bufferingSpinner, new FrameLayout.LayoutParams(dp(72), dp(72), Gravity.CENTER));

        // Transient HUD for brightness / volume / seek swipes & double-tap seeks
        gestureHud = new TextView(this);
        gestureHud.setTextColor(Color.WHITE);
        gestureHud.setTextSize(13f);
        gestureHud.setTypeface(Typeface.DEFAULT_BOLD);
        gestureHud.setPadding(dp(16), dp(9), dp(16), dp(9));
        gestureHud.setBackground(roundedStrokeBg(Color.argb(210, 14, 16, 22), NUVIO_GLASS_BORDER, 14));
        gestureHud.setVisibility(View.GONE);
        FrameLayout.LayoutParams hudLp = new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.TOP | Gravity.CENTER_HORIZONTAL
        );
        hudLp.topMargin = dp(58);
        root.addView(gestureHud, hudLp);

        // Screen-lock floating unlock button
        unlockBtn = new Button(this);
        unlockBtn.setText("Tap to unlock controls");
        unlockBtn.setAllCaps(false);
        unlockBtn.setTextSize(12f);
        unlockBtn.setTypeface(Typeface.DEFAULT_BOLD);
        unlockBtn.setTextColor(Color.WHITE);
        unlockBtn.setPadding(dp(18), 0, dp(18), 0);
        unlockBtn.setBackground(roundedStrokeBg(Color.argb(225, 16, 18, 24), NUVIO_GLASS_BORDER, 20));
        unlockBtn.setVisibility(View.GONE);
        unlockBtn.setOnClickListener(v -> setScreenLocked(false));
        FrameLayout.LayoutParams ulp = new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, dp(40), Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL
        );
        ulp.setMargins(0, 0, 0, dp(26));
        root.addView(unlockBtn, ulp);

        // Nuvio next-episode glass card
        nextBanner = new LinearLayout(this);
        nextBanner.setOrientation(LinearLayout.HORIZONTAL);
        nextBanner.setGravity(Gravity.CENTER_VERTICAL);
        nextBanner.setPadding(dp(16), dp(10), dp(10), dp(10));
        nextBanner.setBackground(roundedStrokeBg(Color.argb(232, 14, 16, 22), NUVIO_GLASS_BORDER, 14));
        nextBanner.setVisibility(View.GONE);

        nextBannerText = new TextView(this);
        nextBannerText.setTextColor(Color.WHITE);
        nextBannerText.setTextSize(12.5f);
        nextBannerText.setTypeface(Typeface.DEFAULT_BOLD);
        nextBanner.addView(nextBannerText);

        Button cancelNext = new Button(this);
        cancelNext.setText("Dismiss");
        cancelNext.setAllCaps(false);
        cancelNext.setTextSize(11.5f);
        cancelNext.setTextColor(NUVIO_MUTED);
        cancelNext.setBackgroundColor(Color.TRANSPARENT);
        cancelNext.setOnClickListener(v -> {
            nextBannerDismissed = true;
            hideNextBanner();
        });
        nextBanner.addView(cancelNext);

        Button playNow = new Button(this);
        playNow.setText("Play now");
        playNow.setAllCaps(false);
        playNow.setTextSize(11.5f);
        playNow.setTypeface(Typeface.DEFAULT_BOLD);
        playNow.setTextColor(NUVIO_INK);
        playNow.setBackground(pillBg(Color.WHITE, 10));
        playNow.setPadding(dp(12), 0, dp(12), 0);
        playNow.setOnClickListener(v -> {
            hideNextBanner();
            launchNextEpisode();
        });
        nextBanner.addView(playNow, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, dp(32)));

        FrameLayout.LayoutParams nlp = new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.BOTTOM | Gravity.END
        );
        nlp.setMargins(0, 0, dp(18), dp(108));
        root.addView(nextBanner, nlp);

        startOverBtn = new Button(this);
        startOverBtn.setAllCaps(false);
        startOverBtn.setTextSize(11.5f);
        startOverBtn.setTextColor(Color.WHITE);
        startOverBtn.setPadding(dp(14), 0, dp(14), 0);
        startOverBtn.setBackground(roundedStrokeBg(Color.argb(225, 16, 18, 24), NUVIO_GLASS_BORDER, 14));
        startOverBtn.setVisibility(View.GONE);
        startOverBtn.setOnClickListener(v -> {
            if (player != null) player.seekTo(0L);
            startOverBtn.setVisibility(View.GONE);
        });
        FrameLayout.LayoutParams solp = new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, dp(36), Gravity.BOTTOM | Gravity.START
        );
        solp.setMargins(dp(18), 0, 0, dp(110));
        root.addView(startOverBtn, solp);

        skipBtn = new Button(this);
        skipBtn.setAllCaps(false);
        skipBtn.setTextSize(12.5f);
        skipBtn.setTypeface(Typeface.DEFAULT_BOLD);
        skipBtn.setTextColor(NUVIO_INK);
        skipBtn.setPadding(dp(18), 0, dp(18), 0);
        skipBtn.setBackground(pillBg(Color.WHITE, 12));
        skipBtn.setVisibility(View.GONE);
        skipBtn.setOnClickListener(v -> skipNow());
        FrameLayout.LayoutParams sklp = new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, dp(40), Gravity.BOTTOM | Gravity.END
        );
        sklp.setMargins(0, 0, dp(18), dp(110));
        root.addView(skipBtn, sklp);

        // Nuvio right-side glass drawer (replaces jarring stock AlertDialogs)
        buildSideDrawer(root);

        // Nuvio dark error card overlay
        buildErrorOverlay(root);

        setContentView(root);
        registerPipButton();

        httpFactory = new DefaultHttpDataSource.Factory()
            .setUserAgent(BROWSER_AGENT)
            .setAllowCrossProtocolRedirects(true);
        applyProxyHeaders(proxyHeadersJson);

        try {
            ActivityManager activityManager =
                (ActivityManager) getSystemService(Context.ACTIVITY_SERVICE);
            boolean lowRamDevice = activityManager != null && activityManager.isLowRamDevice();

            int bufferMode = libraryStore.getBufferMode();
            int minBufferMs;
            int maxBufferMs;
            int bufferForPlaybackMs = 1_500;
            int bufferAfterRebufferMs = 3_000;
            int targetBufferBytes;
            if (bufferMode == 0) {
                minBufferMs = 10_000;
                maxBufferMs = 25_000;
                targetBufferBytes = 48 * 1024 * 1024;
            } else if (bufferMode == 2) {
                minBufferMs = lowRamDevice ? 30_000 : 60_000;
                maxBufferMs = lowRamDevice ? 90_000 : 180_000;
                bufferForPlaybackMs = 2_000;
                bufferAfterRebufferMs = 4_000;
                targetBufferBytes = (lowRamDevice ? 64 : 128) * 1024 * 1024;
            } else {
                minBufferMs = lowRamDevice ? 10_000 : 15_000;
                maxBufferMs = lowRamDevice ? 25_000 : 40_000;
                targetBufferBytes = (lowRamDevice ? 48 : 96) * 1024 * 1024;
            }

            // Keep a useful forward buffer without retaining a large amount of media in memory.
            DefaultLoadControl loadControl = new DefaultLoadControl.Builder()
                .setBufferDurationsMs(minBufferMs, maxBufferMs, bufferForPlaybackMs, bufferAfterRebufferMs)
                .setTargetBufferBytes(targetBufferBytes)
                .setBackBuffer(0, false)
                .setPrioritizeTimeOverSizeThresholds(true)
                .build();

            // Fall back to another decoder when the device's first choice can't handle the video
            ExoPlayer.Builder playerBuilder = new ExoPlayer.Builder(this,
                    new DefaultRenderersFactory(this).setEnableDecoderFallback(true))
                .setLoadControl(loadControl)
                .setMediaSourceFactory(new DefaultMediaSourceFactory(new ResolvingDataSource.Factory(httpFactory,
                    // The stream's private headers must not reach the subtitle host
                    spec -> spec.uri.toString().equals(currentSubUrl)
                        ? spec : spec.withAdditionalHeaders(streamHeaders))));
            player = playerBuilder.build();
            player.setAudioAttributes(
                new AudioAttributes.Builder()
                    .setUsage(C.USAGE_MEDIA)
                    .setContentType(C.AUDIO_CONTENT_TYPE_MOVIE)
                    .build(),
                true
            );
            player.setHandleAudioBecomingNoisy(true);
            player.setVideoSurfaceView(videoSurface);
            applyTrackPreferences();

            long resumeMs = savedPositionMs();
            loadMediaItem(streamUrl, null, resumeMs);
            offerStartOver(resumeMs);
        } catch (Throwable t) {
            android.util.Log.e("TubeStream", "ExoPlayer init failed", t);
            Toast.makeText(this, "Built-in player unavailable (" + t.getClass().getSimpleName() + ") — opening external player.", Toast.LENGTH_LONG).show();
            openInExternalPlayer();
            finish();
            return;
        }

        player.addListener(new Player.Listener() {
            @Override
            public void onVideoSizeChanged(VideoSize videoSize) {
                if (videoSize != null && videoSize.width > 0 && videoSize.height > 0) {
                    videoW = videoSize.width;
                    videoH = videoSize.height;
                    videoPixelRatio = videoSize.pixelWidthHeightRatio > 0f ? videoSize.pixelWidthHeightRatio : 1f;
                    updateSurfaceAspect();
                }
            }

            @Override
            public void onPositionDiscontinuity(
                Player.PositionInfo oldPosition,
                Player.PositionInfo newPosition,
                int reason
            ) {
                clearPendingCues();
            }

            @Override
            public void onCues(CueGroup cueGroup) {
                if (cueGroup == null || subtitleText == null) return;
                StringBuilder sb = new StringBuilder();
                for (Cue cue : cueGroup.cues) {
                    if (cue.text != null && cue.text.length() > 0) {
                        if (sb.length() > 0) sb.append('\n');
                        sb.append(cue.text);
                    }
                }
                final String cueText = sb.toString();
                if (subtitleDelayMs > 0L && !currentSubUsesShiftedFile) {
                    long delay = Math.max(0L, Math.round(subtitleDelayMs / Math.max(0.25f, speed)));
                    final Runnable[] ref = new Runnable[1];
                    ref[0] = () -> {
                        pendingCueRunnables.remove(ref[0]);
                        if (isFinishing() || isDestroyed() || !captionsActive) return;
                        applyCueText(cueText);
                    };
                    pendingCueRunnables.addLast(ref[0]);
                    main.postDelayed(ref[0], delay);
                } else {
                    applyCueText(cueText);
                }
            }

            @Override
            public void onTracksChanged(Tracks tracks) {
                if (!pendingAddonSub) return;
                for (Tracks.Group g : tracks.getGroups()) {
                    if (g.getType() != C.TRACK_TYPE_TEXT) continue;
                    for (int i = 0; i < g.length; i++) {
                        String id = g.getTrackFormat(i).id;
                        if (id != null && id.endsWith(ADDON_SUB_ID)) {
                            pendingAddonSub = false;
                            selectTrack(g, i);
                            return;
                        }
                    }
                }
            }

            @Override
            public void onIsPlayingChanged(boolean isPlaying) {
                updatePlayPauseButton();
                updateProgressUi();
                updatePipParams();
                if (isPlaying) scheduleControlsAutoHide();
                else main.removeCallbacks(hideControlsRunnable);
                syncUiTicker();
                syncProgressSaver();
                syncNextCountdown();
                syncSkipTicker();
            }

            @Override
            public void onPlayerError(PlaybackException error) {
                if (isFinishing() || isDestroyed()) return;
                hideBuffering();
                if (retryAsPlaylist(error) || retryAtLowerResolution(error)) return;
                if (libraryStore.getAutoExternalOnError()) {
                    Toast.makeText(YouTubeStyledPlayerActivity.this, "Playback failed — opening in external player...", Toast.LENGTH_SHORT).show();
                    if (openInExternalPlayer()) return;
                }
                String message = "This source didn't play (" + error.getErrorCodeName()
                    + "). Retry, pick another source, or open it in VLC, MX Player, or mpv.";
                if (!tryAnotherSource(message)) showErrorOverlay(message);
            }

            @Override
            public void onPlaybackStateChanged(int state) {
                setBuffering(state == Player.STATE_BUFFERING);
                updatePlayPauseButton();
                updateProgressUi();
                updatePipParams();
                if (state == Player.STATE_READY) loadSkipSegments();
                if (state == Player.STATE_ENDED && videoId != null) {
                    hideNextBanner();
                    libraryStore.setWatched(videoId, true);
                    if (libraryStore.getRememberProgress()) {
                        libraryStore.removeProgress(videoId);
                        queueNextUp();
                    }
                    if (libraryStore.getAutoplayNext() && hasNext() && !nextBannerDismissed) {
                        launchNextEpisode();
                    }
                }
            }
        });

        // Loading began before the listener was attached, so show the ring for it now
        setBuffering(player.getPlaybackState() == Player.STATE_BUFFERING);

        GestureDetector detector = new GestureDetector(this, new GestureDetector.SimpleOnGestureListener() {
            @Override
            public boolean onDown(MotionEvent e) {
                return true;
            }

            @Override
            public boolean onSingleTapConfirmed(MotionEvent e) {
                if (isDrawerOpen()) {
                    closeDrawer();
                    return true;
                }
                if (screenLocked && unlockBtn != null) {
                    unlockBtn.setVisibility(View.VISIBLE);
                    main.removeCallbacks(hideUnlockRunnable);
                    main.postDelayed(hideUnlockRunnable, 2600L);
                    return true;
                }
                setControlsVisible(!controlsVisible);
                return true;
            }

            @Override
            public boolean onDoubleTap(MotionEvent e) {
                if (screenLocked || isDrawerOpen() || pinching || player == null) return true;
                float third = videoStage.getWidth() / 3f;
                if (e.getX() > third && e.getX() < third * 2f) {
                    if (player.getPlaybackState() == Player.STATE_ENDED) {
                        player.seekTo(0L);
                        player.play();
                    } else if (player.isPlaying()) {
                        player.pause();
                    } else {
                        player.play();
                    }
                    return true;
                }
                boolean forward = e.getX() >= third * 2f;
                long stepMs = libraryStore.getDoubleTapSeekSec() * 1000L;
                seekRelative(forward ? stepMs : -stepMs);
                showHud((forward ? "+" : "-") + libraryStore.getDoubleTapSeekSec() + "s");
                return true;
            }

            @Override
            public void onLongPress(MotionEvent e) {
                if (screenLocked || isDrawerOpen() || pinching || player == null || !player.isPlaying() || dragMode != DRAG_NONE) return;
                speedBoost = true;
                player.setPlaybackParameters(new PlaybackParameters(2.0f));
                showHud("2× speed");
                main.removeCallbacks(hideHudRunnable);
            }
        });

        ScaleGestureDetector pinch = new ScaleGestureDetector(this, new ScaleGestureDetector.SimpleOnScaleGestureListener() {
            private float total = 1f;

            @Override
            public boolean onScaleBegin(ScaleGestureDetector d) {
                total = 1f;
                pinching = true;
                dragMode = DRAG_BLOCKED;
                gestureSeekTarget = -1L;
                return true;
            }

            @Override
            public boolean onScale(ScaleGestureDetector d) {
                total *= d.getScaleFactor();
                return true;
            }

            @Override
            public void onScaleEnd(ScaleGestureDetector d) {
                if (screenLocked || isDrawerOpen()) return;
                if (total > 1.08f && aspectMode != 1) {
                    setAspectMode(1);
                } else if (total < 0.92f && aspectMode != 0) {
                    setAspectMode(0);
                }
            }
        });

        videoStage.setOnTouchListener((v, ev) -> {
            if (!screenLocked && !isDrawerOpen()) pinch.onTouchEvent(ev);
            if (!pinching) detector.onTouchEvent(ev);
            int action = ev.getActionMasked();
            if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
                finishDrag(action == MotionEvent.ACTION_UP && !pinching);
                pinching = false;
                return true;
            }
            if (screenLocked || isDrawerOpen() || pinching) return true;
            if (ev.getPointerCount() > 1) {
                dragMode = DRAG_BLOCKED;
                gestureSeekTarget = -1L;
                return true;
            }
            if (action == MotionEvent.ACTION_DOWN) {
                gestureStartX = ev.getX();
                gestureStartY = ev.getY();
                gestureSeekTarget = -1L;
                // Leave the screen edges to Android's own swipe gestures
                boolean edge = ev.getY() < dp(32) || ev.getY() > v.getHeight() - dp(32)
                    || ev.getX() < dp(24) || ev.getX() > v.getWidth() - dp(24);
                dragMode = edge ? DRAG_BLOCKED : DRAG_NONE;
                gestureRightSide = ev.getX() > (v.getWidth() / 2f);
                gestureStartPos = player != null ? player.getCurrentPosition() : 0L;
                float b = getWindow().getAttributes().screenBrightness;
                gestureStartBrightness = brightnessBoost > 0f ? 1f + brightnessBoost : (b < 0f ? 0.5f : b);
                gestureStartVolume = 0f;
                if (audioManager != null) {
                    int max = Math.max(1, audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC));
                    int now = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC);
                    gestureStartVolume = now >= max ? 1f + volumeBoost : now / (float) max;
                }
            } else if (action == MotionEvent.ACTION_MOVE && !speedBoost) {
                float dx = ev.getX() - gestureStartX;
                float dy = gestureStartY - ev.getY();
                if (dragMode == DRAG_NONE && Math.max(Math.abs(dx), Math.abs(dy)) > dp(22)) {
                    dragMode = Math.abs(dx) > Math.abs(dy) ? DRAG_SEEK : DRAG_VERTICAL;
                }
                if (dragMode == DRAG_VERTICAL && v.getHeight() > 0) {
                    float delta = dy / (v.getHeight() * 0.7f);
                    if (gestureRightSide && audioManager != null) {
                        int maxVol = Math.max(1, audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC));
                        float level = Math.max(0f, Math.min(2f, gestureStartVolume + delta));
                        int target = Math.round(Math.min(1f, level) * maxVol);
                        audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, target, 0);
                        setVolumeBoost(level - 1f);
                        showHud("Volume " + Math.round(volumeBoost > 0f
                            ? 100f + volumeBoost * 100f : (target * 100f) / maxVol) + "%");
                    } else {
                        float level = Math.max(0.05f, Math.min(1.5f, gestureStartBrightness + delta));
                        WindowManager.LayoutParams lp = getWindow().getAttributes();
                        lp.screenBrightness = Math.min(1f, level);
                        getWindow().setAttributes(lp);
                        setBrightnessBoost(level - 1f);
                        showHud("Brightness " + Math.round(level * 100f) + "%");
                    }
                } else if (dragMode == DRAG_SEEK && player != null && v.getWidth() > 0 && player.getDuration() > 0) {
                    // A full-width swipe moves two minutes
                    long offset = (long) ((dx / v.getWidth()) * 120_000f);
                    gestureSeekTarget = Math.max(0L, Math.min(player.getDuration(), gestureStartPos + offset));
                    long moved = gestureSeekTarget - gestureStartPos;
                    showHud((moved >= 0 ? "+" : "-") + formatMs(Math.abs(moved)) + "  →  " + formatMs(gestureSeekTarget));
                }
            }
            return true;
        });

        scheduleControlsAutoHide();
        syncUiTicker();
        syncProgressSaver();
        syncNextCountdown();
    }

    @SuppressWarnings("deprecation")
    private void applyImmersiveMode() {
        try {
            if (Build.VERSION.SDK_INT >= 28) {
                WindowManager.LayoutParams attrs = getWindow().getAttributes();
                if (attrs.layoutInDisplayCutoutMode != WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES) {
                    attrs.layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES;
                    getWindow().setAttributes(attrs);
                }
            }
            getWindow().getDecorView().setSystemUiVisibility(
                View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                    | View.SYSTEM_UI_FLAG_FULLSCREEN
                    | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                    | View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                    | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                    | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
            );
        } catch (Throwable ignored) {}
    }

    /** The ring takes the play button's place; the button stays tappable underneath. */
    private void setBuffering(boolean buffering) {
        if (bufferingSpinner != null) bufferingSpinner.setVisibility(buffering ? View.VISIBLE : View.GONE);
        if (centerPlaySlot != null) centerPlaySlot.setAlpha(buffering ? 0f : 1f);
    }

    private void hideBuffering() {
        setBuffering(false);
    }

    private void buildSideDrawer(FrameLayout root) {
        drawerScrim = new FrameLayout(this);
        drawerScrim.setBackgroundColor(Color.argb(125, 0, 0, 0));
        drawerScrim.setVisibility(View.GONE);
        drawerScrim.setOnClickListener(v -> closeDrawer());

        drawerPanel = new LinearLayout(this);
        drawerPanel.setOrientation(LinearLayout.VERTICAL);
        drawerPanel.setBackground(drawerBg());
        drawerPanel.setClickable(true);
        drawerPanel.setFocusable(true);
        drawerPanel.setPadding(dp(18), dp(18), dp(18), dp(14));

        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPadding(0, 0, 0, dp(12));

        drawerBackBtn = new TextView(this);
        drawerBackBtn.setText("←");
        drawerBackBtn.setTextColor(Color.WHITE);
        drawerBackBtn.setTextSize(18f);
        drawerBackBtn.setPadding(dp(4), dp(4), dp(12), dp(4));
        drawerBackBtn.setVisibility(View.GONE);
        header.addView(drawerBackBtn);

        drawerTitle = new TextView(this);
        drawerTitle.setTextColor(Color.WHITE);
        drawerTitle.setTextSize(16f);
        drawerTitle.setTypeface(Typeface.DEFAULT_BOLD);
        drawerTitle.setSingleLine(true);
        drawerTitle.setEllipsize(TextUtils.TruncateAt.END);
        header.addView(drawerTitle, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView closeBtn = new TextView(this);
        closeBtn.setText("✕");
        closeBtn.setTextColor(NUVIO_MUTED);
        closeBtn.setTextSize(15f);
        closeBtn.setGravity(Gravity.CENTER);
        closeBtn.setBackground(pillBg(Color.argb(24, 255, 255, 255), 16));
        closeBtn.setOnClickListener(v -> closeDrawer());
        header.addView(closeBtn, new LinearLayout.LayoutParams(dp(32), dp(32)));

        drawerPanel.addView(header);

        View divider = new View(this);
        divider.setBackgroundColor(Color.argb(24, 255, 255, 255));
        LinearLayout.LayoutParams divLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 1);
        divLp.bottomMargin = dp(8);
        drawerPanel.addView(divider, divLp);

        ScrollView scroll = new ScrollView(this);
        scroll.setVerticalScrollBarEnabled(false);
        drawerList = new LinearLayout(this);
        drawerList.setOrientation(LinearLayout.VERTICAL);
        scroll.addView(drawerList, new ViewGroup.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
        ));
        drawerPanel.addView(scroll, new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f
        ));

        int widthPx = Math.min(dp(320), Math.round(getResources().getDisplayMetrics().widthPixels * 0.46f));
        drawerScrim.addView(drawerPanel, new FrameLayout.LayoutParams(
            Math.max(dp(260), widthPx), ViewGroup.LayoutParams.MATCH_PARENT, Gravity.END
        ));
        root.addView(drawerScrim, new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT
        ));
    }

    private void buildErrorOverlay(FrameLayout root) {
        errorOverlay = new FrameLayout(this);
        errorOverlay.setBackgroundColor(Color.argb(205, 0, 0, 0));
        errorOverlay.setVisibility(View.GONE);
        errorOverlay.setClickable(true);

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackground(roundedStrokeBg(Color.rgb(18, 20, 26), NUVIO_GLASS_BORDER, 16));
        card.setPadding(dp(22), dp(20), dp(22), dp(18));

        TextView heading = new TextView(this);
        heading.setText("Playback unavailable");
        heading.setTextColor(Color.WHITE);
        heading.setTextSize(16f);
        heading.setTypeface(Typeface.DEFAULT_BOLD);
        card.addView(heading);

        errorDetailText = new TextView(this);
        errorDetailText.setTextColor(NUVIO_MUTED);
        errorDetailText.setTextSize(12.5f);
        errorDetailText.setPadding(0, dp(8), 0, dp(16));
        card.addView(errorDetailText);

        LinearLayout btnRow = new LinearLayout(this);
        btnRow.setOrientation(LinearLayout.HORIZONTAL);
        btnRow.setGravity(Gravity.END);

        Button closeBtn = new Button(this);
        closeBtn.setText("Close");
        closeBtn.setAllCaps(false);
        closeBtn.setTextSize(12f);
        closeBtn.setTextColor(NUVIO_MUTED);
        closeBtn.setBackgroundColor(Color.TRANSPARENT);
        closeBtn.setOnClickListener(v -> finish());
        btnRow.addView(closeBtn);

        Button retryBtn = new Button(this);
        retryBtn.setText("Retry");
        retryBtn.setAllCaps(false);
        retryBtn.setTextSize(12f);
        retryBtn.setTextColor(Color.WHITE);
        retryBtn.setBackground(roundedStrokeBg(Color.argb(30, 255, 255, 255), NUVIO_GLASS_BORDER, 10));
        retryBtn.setPadding(dp(14), 0, dp(14), 0);
        retryBtn.setOnClickListener(v -> {
            hideErrorOverlay();
            fallback.reset();
            if (player != null) { player.prepare(); player.play(); }
        });
        LinearLayout.LayoutParams retryLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, dp(36));
        retryLp.setMargins(dp(6), 0, dp(8), 0);
        btnRow.addView(retryBtn, retryLp);

        Button sourcesBtn = new Button(this);
        sourcesBtn.setText("Sources");
        sourcesBtn.setAllCaps(false);
        sourcesBtn.setTextSize(12f);
        sourcesBtn.setTextColor(Color.WHITE);
        sourcesBtn.setBackground(roundedStrokeBg(Color.argb(30, 255, 255, 255), NUVIO_GLASS_BORDER, 10));
        sourcesBtn.setPadding(dp(14), 0, dp(14), 0);
        sourcesBtn.setOnClickListener(v -> {
            hideErrorOverlay();
            openSourceMenu();
        });
        LinearLayout.LayoutParams sourcesLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, dp(36));
        sourcesLp.setMargins(0, 0, dp(8), 0);
        btnRow.addView(sourcesBtn, sourcesLp);

        Button extBtn = new Button(this);
        extBtn.setText("Open external");
        extBtn.setAllCaps(false);
        extBtn.setTextSize(12f);
        extBtn.setTypeface(Typeface.DEFAULT_BOLD);
        extBtn.setTextColor(NUVIO_INK);
        extBtn.setBackground(pillBg(Color.WHITE, 10));
        extBtn.setPadding(dp(14), 0, dp(14), 0);
        extBtn.setOnClickListener(v -> openInExternalPlayer());
        btnRow.addView(extBtn, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, dp(36)));

        card.addView(btnRow);
        errorOverlay.addView(card, new FrameLayout.LayoutParams(dp(420), ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.CENTER));
        root.addView(errorOverlay, new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT
        ));
    }

    private void showErrorOverlay(String message) {
        if (errorOverlay == null || errorDetailText == null) return;
        errorDetailText.setText(message);
        errorShowing = true;
        errorOverlay.setVisibility(inPip ? View.GONE : View.VISIBLE);
        setControlsVisible(false);
    }

    private void hideErrorOverlay() {
        errorShowing = false;
        if (errorOverlay != null) errorOverlay.setVisibility(View.GONE);
    }

    private boolean isDrawerOpen() {
        return drawerScrim != null && drawerScrim.getVisibility() == View.VISIBLE;
    }

    private void closeDrawer() {
        if (drawerScrim != null) drawerScrim.setVisibility(View.GONE);
        if (player != null && player.isPlaying()) scheduleControlsAutoHide();
    }

    private void openDrawer(String heading, List<Choice> choices) {
        openDrawer(heading, choices, null);
    }

    private void openDrawer(String heading, List<Choice> choices, Runnable onBack) {
        if (isFinishing() || isDestroyed() || drawerScrim == null) return;
        main.removeCallbacks(hideControlsRunnable);
        drawerTitle.setText(heading);
        if (onBack != null) {
            drawerBackBtn.setVisibility(View.VISIBLE);
            drawerBackBtn.setOnClickListener(v -> onBack.run());
        } else {
            drawerBackBtn.setVisibility(View.GONE);
            drawerBackBtn.setOnClickListener(null);
        }
        drawerList.removeAllViews();
        for (Choice c : choices) {
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setMinimumHeight(dp(48));
            row.setPadding(dp(12), dp(10), dp(12), dp(10));
            if (c.selected) {
                row.setBackground(pillBg(NUVIO_SELECTED_ROW, 10));
            } else {
                HostUiBridge.applyBoundedRipple(row);
            }

            LinearLayout textCol = new LinearLayout(this);
            textCol.setOrientation(LinearLayout.VERTICAL);

            TextView labelTv = new TextView(this);
            labelTv.setText(c.label);
            labelTv.setTextColor(c.selected ? Color.WHITE : Color.rgb(228, 232, 240));
            labelTv.setTextSize(13f);
            labelTv.setTypeface(c.selected ? Typeface.DEFAULT_BOLD : Typeface.DEFAULT);
            textCol.addView(labelTv);

            if (c.subtitle != null && !c.subtitle.isEmpty()) {
                TextView subTv = new TextView(this);
                subTv.setText(c.subtitle);
                subTv.setTextColor(NUVIO_MUTED);
                subTv.setTextSize(11f);
                subTv.setPadding(0, dp(2), 0, 0);
                textCol.addView(subTv);
            }
            row.addView(textCol, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

            if (c.selected) {
                TextView check = new TextView(this);
                check.setText("✓");
                check.setTextColor(Color.WHITE);
                check.setTextSize(14f);
                check.setTypeface(Typeface.DEFAULT_BOLD);
                check.setPadding(dp(10), 0, 0, 0);
                row.addView(check);
            } else if (c.trailing != null && !c.trailing.isEmpty()) {
                TextView trail = new TextView(this);
                trail.setText(c.trailing);
                trail.setTextColor(NUVIO_MUTED);
                trail.setTextSize(11.5f);
                trail.setPadding(dp(10), 0, 0, 0);
                row.addView(trail);
            }

            row.setOnClickListener(v -> {
                if (player == null) return;
                if (c.closeOnClick) closeDrawer();
                c.action.run();
            });
            LinearLayout.LayoutParams rLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
            );
            rLp.bottomMargin = dp(2);
            drawerList.addView(row, rLp);
        }
        drawerScrim.setVisibility(View.VISIBLE);
    }

    private LinearLayout buildBottomBar() {
        LinearLayout bar = new LinearLayout(this);
        bar.setOrientation(LinearLayout.VERTICAL);
        bar.setPadding(dp(18), dp(22), dp(18), dp(8));
        bar.setBackground(new GradientDrawable(
            GradientDrawable.Orientation.BOTTOM_TOP,
            new int[]{Color.argb(235, 0, 0, 0), Color.argb(165, 0, 0, 0), Color.argb(42, 0, 0, 0), Color.TRANSPARENT}
        ));

        // Sleek Nuvio 3.5dp white cinema seekbar with circular thumb
        seekBar = new SeekBar(this);
        seekBar.setMax(1000);
        seekBar.setBackground(null);
        seekBar.setProgressDrawable(makeSeekBarTrackDrawable());
        seekBar.setThumb(makeSeekBarThumbDrawable());
        seekBar.setThumbOffset(dp(7));
        seekBar.setSplitTrack(false);
        seekBar.setMinimumHeight(dp(22));
        seekBar.setPadding(dp(7), dp(4), dp(7), dp(4));
        seekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar sb, int progress, boolean fromUser) {
                if (fromUser && player != null) {
                    long dur = player.getDuration();
                    if (dur > 0) {
                        long pos = (dur * progress) / 1000L;
                        if (timeCurrent != null) timeCurrent.setText(formatMs(pos));
                        if (timeEnd != null) {
                            timeEnd.setText(showRemainingTime ? "-" + formatMs(Math.max(0L, dur - pos)) : formatMs(dur));
                        }
                    }
                }
            }

            @Override
            public void onStartTrackingTouch(SeekBar sb) {
                userScrubbing = true;
                main.removeCallbacks(hideControlsRunnable);
            }

            @Override
            public void onStopTrackingTouch(SeekBar sb) {
                userScrubbing = false;
                if (player != null) {
                    long dur = player.getDuration();
                    if (dur > 0) {
                        long target = Math.max(0L, Math.min(dur, (dur * sb.getProgress()) / 1000L));
                        player.seekTo(target);
                    }
                }
                scheduleControlsAutoHide();
            }
        });
        bar.addView(seekBar, new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, dp(24)
        ));

        // Time row (elapsed on left, tappable remaining/total on right)
        LinearLayout timeRow = new LinearLayout(this);
        timeRow.setOrientation(LinearLayout.HORIZONTAL);
        timeRow.setGravity(Gravity.CENTER_VERTICAL);
        timeRow.setPadding(dp(7), 0, dp(7), dp(4));

        timeCurrent = new TextView(this);
        timeCurrent.setText("0:00");
        timeCurrent.setTextColor(Color.WHITE);
        timeCurrent.setTextSize(11.5f);
        timeCurrent.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        timeCurrent.setFontFeatureSettings("tnum");
        timeRow.addView(timeCurrent);

        timeRow.addView(new View(this), new LinearLayout.LayoutParams(0, 1, 1f));

        timeEnd = new TextView(this);
        timeEnd.setText("-0:00");
        timeEnd.setTextColor(NUVIO_MUTED);
        timeEnd.setTextSize(11.5f);
        timeEnd.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        timeEnd.setFontFeatureSettings("tnum");
        timeEnd.setOnClickListener(v -> {
            showRemainingTime = !showRemainingTime;
            updateProgressUi();
        });
        timeRow.addView(timeEnd);
        bar.addView(timeRow);

        // Nuvio centered vector quick-action dock
        LinearLayout dock = new LinearLayout(this);
        dock.setOrientation(LinearLayout.HORIZONTAL);
        dock.setGravity(Gravity.CENTER);
        dock.setPadding(0, dp(2), 0, 0);

        dock.addView(createDockAction(makeSourcesDrawable(Color.WHITE), "Sources", v -> openSourceMenu()), dockItemLp());
        dock.addView(createDockAction(makeAudioDrawable(Color.WHITE), "Audio", v -> openAudioMenu()), dockItemLp());

        LinearLayout subAction = createDockAction(makeSubtitlesDrawable(Color.WHITE), "Subtitles", v -> openSubtitleMenu());
        dockSubDot = new View(this);
        dockSubDot.setBackground(pillBg(Color.WHITE, 2));
        dockSubDot.setVisibility(captionsActive ? View.VISIBLE : View.GONE);
        LinearLayout.LayoutParams dotLp = new LinearLayout.LayoutParams(dp(14), dp(2));
        dotLp.gravity = Gravity.CENTER_HORIZONTAL;
        dotLp.topMargin = dp(2);
        subAction.addView(dockSubDot, dotLp);
        dock.addView(subAction, dockItemLp());

        dock.addView(createDockAction(makeQualityDrawable(Color.WHITE), "Quality", v -> openQualityMenu(null)), dockItemLp());

        if (episodeIds != null && episodeIds.length > 0) {
            dock.addView(createDockAction(makeEpisodesDrawable(Color.WHITE), "Episodes", v -> openEpisodesMenu()), dockItemLp());
        }

        bar.addView(dock, new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
        ));
        return bar;
    }

    private LinearLayout.LayoutParams dockItemLp() {
        return new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
    }

    private LinearLayout createDockAction(Drawable icon, String label, View.OnClickListener listener) {
        LinearLayout item = new LinearLayout(this);
        item.setOrientation(LinearLayout.VERTICAL);
        item.setGravity(Gravity.CENTER);
        item.setMinimumHeight(dp(44));
        item.setPadding(dp(4), dp(5), dp(4), dp(4));
        HostUiBridge.applyBoundedRipple(item);
        item.setOnClickListener(listener);

        ImageView iconIv = new ImageView(this);
        iconIv.setImageDrawable(icon);
        iconIv.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
        LinearLayout.LayoutParams iconLp = new LinearLayout.LayoutParams(dp(18), dp(18));
        iconLp.gravity = Gravity.CENTER_HORIZONTAL;
        item.addView(iconIv, iconLp);

        TextView textTv = new TextView(this);
        textTv.setText(label);
        textTv.setTextColor(NUVIO_MUTED);
        textTv.setTextSize(10.5f);
        textTv.setGravity(Gravity.CENTER_HORIZONTAL);
        textTv.setIncludeFontPadding(false);
        textTv.setSingleLine(true);
        textTv.setEllipsize(TextUtils.TruncateAt.END);
        LinearLayout.LayoutParams textLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT
        );
        textLp.gravity = Gravity.CENTER_HORIZONTAL;
        textLp.topMargin = dp(3);
        item.addView(textTv, textLp);
        return item;
    }

    private Drawable makeSeekBarTrackDrawable() {
        int trackHeight = Math.max(dp(3), Math.round(3.5f * getResources().getDisplayMetrics().density));
        float radius = trackHeight / 2f;

        GradientDrawable bg = new GradientDrawable();
        bg.setShape(GradientDrawable.RECTANGLE);
        bg.setCornerRadius(radius);
        bg.setColor(Color.argb(62, 255, 255, 255));

        GradientDrawable secFill = new GradientDrawable();
        secFill.setShape(GradientDrawable.RECTANGLE);
        secFill.setCornerRadius(radius);
        secFill.setColor(Color.argb(96, 255, 255, 255));
        ClipDrawable secClip = new ClipDrawable(secFill, Gravity.START, ClipDrawable.HORIZONTAL);

        GradientDrawable progFill = new GradientDrawable();
        progFill.setShape(GradientDrawable.RECTANGLE);
        progFill.setCornerRadius(radius);
        progFill.setColor(Color.WHITE);
        ClipDrawable progClip = new ClipDrawable(progFill, Gravity.START, ClipDrawable.HORIZONTAL);

        LayerDrawable layers = new LayerDrawable(new Drawable[]{bg, secClip, progClip});
        layers.setId(0, android.R.id.background);
        layers.setId(1, android.R.id.secondaryProgress);
        layers.setId(2, android.R.id.progress);
        for (int i = 0; i < 3; i++) {
            layers.setLayerHeight(i, trackHeight);
            layers.setLayerGravity(i, Gravity.CENTER_VERTICAL);
        }
        return layers;
    }

    private Drawable makeSeekBarThumbDrawable() {
        int size = dp(14);
        GradientDrawable thumb = new GradientDrawable();
        thumb.setShape(GradientDrawable.OVAL);
        thumb.setColor(Color.WHITE);
        thumb.setSize(size, size);
        return thumb;
    }

    private FrameLayout buildCenterControls() {
        FrameLayout shell = new FrameLayout(this);

        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER);
        shell.addView(row, new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.CENTER
        ));

        FrameLayout rewind = createPlayerCircle(
            HostUiBridge.ICON_REPLAY_10, "↺ 10", 50, NUVIO_GLASS_BG, NUVIO_GLASS_BORDER_STRONG, Color.WHITE,
            "Rewind 10 seconds", v -> {
                seekRelative(-10_000L);
                showHud("-10s");
                scheduleControlsAutoHide();
            }
        );
        LinearLayout.LayoutParams rewindLp = new LinearLayout.LayoutParams(dp(50), dp(50));
        rewindLp.setMargins(0, 0, dp(28), 0);
        row.addView(rewind, rewindLp);

        // Nuvio hero Play/Pause button: crisp white circle with dark glyph
        centerPlaySlot = new FrameLayout(this);
        centerPlaySlot.setBackground(pillBg(Color.WHITE, 32));
        centerPlaySlot.setContentDescription("Play");
        centerPlaySlot.setOnClickListener(v -> {
            if (player == null) return;
            if (player.getPlaybackState() == Player.STATE_ENDED) {
                player.seekTo(0L);
                player.play();
            } else if (player.isPlaying()) {
                player.pause();
            } else {
                player.play();
            }
            scheduleControlsAutoHide();
        });
        row.addView(centerPlaySlot, new LinearLayout.LayoutParams(dp(64), dp(64)));
        updatePlayPauseButton();

        FrameLayout forward = createPlayerCircle(
            HostUiBridge.ICON_FORWARD_10, "10 ↻", 50, NUVIO_GLASS_BG, NUVIO_GLASS_BORDER_STRONG, Color.WHITE,
            "Forward 10 seconds", v -> {
                seekRelative(10_000L);
                showHud("+10s");
                scheduleControlsAutoHide();
            }
        );
        LinearLayout.LayoutParams forwardLp = new LinearLayout.LayoutParams(dp(50), dp(50));
        forwardLp.setMargins(dp(28), 0, 0, 0);
        row.addView(forward, forwardLp);

        return shell;
    }

    private FrameLayout createPlayerCircle(
        String[] icons, String fallback, int sizeDp, int backgroundColor, int strokeColor, int tintColor,
        String description, View.OnClickListener listener
    ) {
        FrameLayout button = new FrameLayout(this);
        button.setBackground(roundedStrokeBg(backgroundColor, strokeColor, sizeDp / 2));
        button.setContentDescription(description);
        button.setClickable(true);
        button.setFocusable(true);
        button.setOnClickListener(listener);

        Drawable icon = HostUiBridge.resolveDrawable(this, icons);
        if (icon != null) {
            ImageView image = new ImageView(this);
            image.setImageDrawable(icon);
            image.setColorFilter(tintColor);
            image.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
            image.setPadding(dp(13), dp(13), dp(13), dp(13));
            button.addView(image, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT
            ));
        } else {
            TextView text = new TextView(this);
            text.setText(fallback);
            text.setTextColor(tintColor);
            text.setTextSize(12f);
            text.setTypeface(Typeface.DEFAULT_BOLD);
            text.setGravity(Gravity.CENTER);
            button.addView(text, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT
            ));
        }
        return button;
    }

    private void updatePlayPauseButton() {
        if (centerPlaySlot == null) return;
        boolean playing = player != null && player.isPlaying();
        if (lastPlayingUi != null && lastPlayingUi == playing && centerPlaySlot.getChildCount() > 0) return;
        lastPlayingUi = playing;
        centerPlaySlot.removeAllViews();
        centerPlaySlot.setContentDescription(playing ? "Pause" : "Play");

        Drawable icon = HostUiBridge.resolveDrawable(
            this, playing ? HostUiBridge.ICON_PAUSE : HostUiBridge.ICON_PLAY
        );
        if (icon != null) {
            ImageView image = new ImageView(this);
            image.setImageDrawable(icon);
            image.setColorFilter(NUVIO_INK);
            image.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
            image.setPadding(dp(19), dp(19), dp(19), dp(19));
            centerPlaySlot.addView(image, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT
            ));
        } else {
            TextView text = new TextView(this);
            text.setText(playing ? "❚❚" : "▶");
            text.setTextColor(NUVIO_INK);
            text.setTextSize(21f);
            text.setGravity(Gravity.CENTER);
            if (!playing) text.setPadding(dp(3), 0, 0, 0);
            centerPlaySlot.addView(text, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT
            ));
        }
    }

    private void updateProgressUi() {
        if (player == null || userScrubbing) return;
        long pos = Math.max(0L, player.getCurrentPosition());
        long dur = player.getDuration();
        long posSec = pos / 1000L;
        long durSec = dur > 0L ? dur / 1000L : -1L;
        if (posSec != lastPosSec || durSec != lastDurSec || showRemainingTime != lastShowRemainingUi) {
            lastPosSec = posSec;
            lastDurSec = durSec;
            lastShowRemainingUi = showRemainingTime;
            if (timeCurrent != null) timeCurrent.setText(formatMs(pos));
            if (timeEnd != null) {
                if (dur > 0L) {
                    timeEnd.setText(showRemainingTime ? "-" + formatMs(Math.max(0L, dur - pos)) : formatMs(dur));
                } else {
                    timeEnd.setText("--:--");
                }
            }
        }
        if (seekBar != null && dur > 0L) {
            int progress = (int) Math.min(1000L, Math.max(0L, (pos * 1000L) / dur));
            long buffered = Math.max(pos, player.getBufferedPosition());
            int secondary = (int) Math.min(1000L, Math.max(0L, (buffered * 1000L) / dur));
            if (progress != lastSeekProgress) {
                lastSeekProgress = progress;
                seekBar.setProgress(progress);
            }
            if (secondary != lastBufferedProgress) {
                lastBufferedProgress = secondary;
                seekBar.setSecondaryProgress(secondary);
            }
        }
    }

    /** Past full system volume, Android's loudness effect adds gain to this player's audio only. */
    private void setVolumeBoost(float boost) {
        boost = Math.max(0f, Math.min(1f, boost));
        if (boost == volumeBoost) return;
        try {
            if (loudness == null && player != null) loudness = new LoudnessEnhancer(player.getAudioSessionId());
            if (loudness == null) return;
            loudness.setTargetGain(Math.round(boost * 1000f));
            loudness.setEnabled(boost > 0f);
            volumeBoost = boost;
        } catch (Throwable t) {
            volumeBoost = 0f;
            android.util.Log.w("TubeStream", "Volume boost unavailable", t);
        }
    }

    /**
     * A screen cannot exceed its own maximum, so the picture itself is brightened. That needs a
     * TextureView; the lighter SurfaceView comes back as soon as the level is 100% or less.
     */
    private void setBrightnessBoost(float boost) {
        boost = Math.max(0f, Math.min(0.5f, boost));
        if (boost == brightnessBoost || player == null || videoStage == null) return;
        brightnessBoost = boost;
        if (boost > 0f) {
            boolean attach = boostSurface == null;
            if (attach) {
                boostSurface = new TextureView(this);
                videoStage.addView(boostSurface, new FrameLayout.LayoutParams(videoSurface.getLayoutParams()));
            }
            ColorMatrix gain = new ColorMatrix();
            gain.setScale(1f + boost, 1f + boost, 1f + boost, 1f);
            Paint paint = new Paint();
            paint.setColorFilter(new ColorMatrixColorFilter(gain));
            boostSurface.setLayerPaint(paint);
            if (!attach) return;
            updateSurfaceAspect();
            player.setVideoTextureView(boostSurface);
            videoSurface.setVisibility(View.GONE);
        } else if (boostSurface != null) {
            videoSurface.setVisibility(View.VISIBLE);
            player.setVideoSurfaceView(videoSurface);
            videoStage.removeView(boostSurface);
            boostSurface = null;
        }
        // A paused video draws nothing on a new surface until it is asked for a frame again
        if (!player.isPlaying()) player.seekTo(player.getCurrentPosition());
    }

    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        // Turning the volume down with the side keys also ends the boost
        if (keyCode == KeyEvent.KEYCODE_VOLUME_DOWN) setVolumeBoost(0f);
        return super.onKeyDown(keyCode, event);
    }

    private void updateSurfaceAspect() {
        if (videoSurface == null || videoStage == null) return;
        int containerW = videoStage.getWidth();
        int containerH = videoStage.getHeight();
        if (containerW <= 0 || containerH <= 0 || videoW <= 0 || videoH <= 0) return;
        float videoAspect = (videoW * videoPixelRatio) / (float) videoH;
        float containerAspect = containerW / (float) containerH;
        int targetW = containerW;
        int targetH = containerH;
        if (aspectMode == 0) {
            if (videoAspect > containerAspect) targetH = Math.round(containerW / videoAspect);
            else targetW = Math.round(containerH * videoAspect);
        } else if (aspectMode == 1) {
            if (videoAspect > containerAspect) targetW = Math.round(containerH * videoAspect);
            else targetH = Math.round(containerW / videoAspect);
        }
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
            Math.max(1, targetW), Math.max(1, targetH), Gravity.CENTER
        );
        videoSurface.setLayoutParams(lp);
        if (boostSurface != null) boostSurface.setLayoutParams(new FrameLayout.LayoutParams(lp));
    }

    private void setAspectMode(int mode) {
        aspectMode = mode;
        libraryStore.setAspectMode(mode);
        updateSurfaceAspect();
        showHud("Aspect · " + ASPECT_NAMES[mode]);
    }

    private void finishDrag(boolean commit) {
        if (speedBoost) {
            speedBoost = false;
            if (player != null) player.setPlaybackParameters(new PlaybackParameters(speed));
            main.post(hideHudRunnable);
        }
        if (commit && dragMode == DRAG_SEEK && gestureSeekTarget >= 0 && player != null) {
            player.seekTo(gestureSeekTarget);
            updateProgressUi();
        }
        gestureSeekTarget = -1L;
        dragMode = DRAG_NONE;
    }

    private long savedPositionMs() {
        return (libraryStore.getRememberProgress() && videoId != null) ? libraryStore.getPositionMs(videoId) : 0L;
    }

    private void offerStartOver(long resumeMs) {
        if (startOverBtn == null) return;
        main.removeCallbacks(hideStartOverRunnable);
        if (resumeMs <= 5000L) {
            startOverBtn.setVisibility(View.GONE);
            return;
        }
        startOverBtn.setText("Resumed at " + formatMs(resumeMs) + " · Start over");
        startOverBtn.setVisibility(View.VISIBLE);
        main.postDelayed(hideStartOverRunnable, 7000L);
    }

    private void seekRelative(long deltaMs) {
        if (player == null) return;
        long dur = player.getDuration();
        long target = Math.max(0L, player.getCurrentPosition() + deltaMs);
        if (dur > 0) target = Math.min(dur, target);
        player.seekTo(target);
        updateProgressUi();
    }

    private void setControlsVisible(boolean visible) {
        controlsVisible = visible && !screenLocked && !inPip;
        int visibility = controlsVisible ? View.VISIBLE : View.GONE;
        if (topBar != null) topBar.setVisibility(visibility);
        if (bottomBar != null) bottomBar.setVisibility(visibility);
        if (centerControls != null) centerControls.setVisibility(visibility);
        positionSubtitles();
        if (controlsVisible) scheduleControlsAutoHide();
        else main.removeCallbacks(hideControlsRunnable);
        syncUiTicker();
    }

    private void syncUiTicker() {
        main.removeCallbacks(uiTick);
        if (controlsVisible && !screenLocked && player != null && player.isPlaying()
            && !isFinishing() && !isDestroyed()) {
            main.post(uiTick);
        } else {
            updateProgressUi();
        }
    }

    private void syncProgressSaver() {
        main.removeCallbacks(progressSaver);
        if (player != null && player.isPlaying() && libraryStore != null
            && libraryStore.getRememberProgress() && !isFinishing() && !isDestroyed()) {
            main.postDelayed(progressSaver, 15_000L);
        }
    }

    private void syncNextCountdown() {
        main.removeCallbacks(nextCountdownTick);
        if (!inPip && player != null && player.isPlaying() && hasNext() && !launchingNext
            && !nextBannerDismissed && libraryStore != null && libraryStore.getAutoplayNext()
            && !isFinishing() && !isDestroyed()) {
            main.postDelayed(nextCountdownTick, 1000L);
        } else {
            hideNextBanner();
        }
    }

    private void scheduleControlsAutoHide() {
        main.removeCallbacks(hideControlsRunnable);
        if (controlsVisible && !screenLocked && !isDrawerOpen()) {
            main.postDelayed(hideControlsRunnable, 3500L);
        }
    }

    private void setScreenLocked(boolean locked) {
        screenLocked = locked;
        if (locked) {
            closeDrawer();
            controlsVisible = false;
            if (topBar != null) topBar.setVisibility(View.GONE);
            if (bottomBar != null) bottomBar.setVisibility(View.GONE);
            if (centerControls != null) centerControls.setVisibility(View.GONE);
            positionSubtitles();
            main.removeCallbacks(hideControlsRunnable);
            syncUiTicker();
        } else {
            setControlsVisible(true);
        }
        if (unlockBtn != null) {
            unlockBtn.setVisibility(locked ? View.VISIBLE : View.GONE);
            main.removeCallbacks(hideUnlockRunnable);
            if (locked) main.postDelayed(hideUnlockRunnable, 2400L);
        }
    }

    private void applySubtitleStyle() {
        if (subtitleText == null) return;
        subtitleText.setTextSize(TypedValue.COMPLEX_UNIT_SP, SUB_SIZE_SP[subtitleSizeIdx]);
        int[] colors = {Color.WHITE, Color.YELLOW, Color.CYAN};
        subtitleText.setTextColor(colors[libraryStore.getSubColorIdx()]);
        subtitleText.setTypeface(Typeface.DEFAULT,
            libraryStore.getSubBold() ? Typeface.BOLD : Typeface.NORMAL);
        subtitleText.setBackground(libraryStore.getSubBackground() ? pillBg(Color.argb(155, 0, 0, 0), 6) : null);
        subtitleText.setPadding(dp(14), dp(5), dp(14), dp(5));
        positionSubtitles();
    }

    private void positionSubtitles() {
        if (subtitleText == null || !(subtitleText.getLayoutParams() instanceof FrameLayout.LayoutParams lp)) return;
        int targetDp = inPip ? 4 : controlsVisible && !screenLocked ? 98 : 28;
        if (targetDp == lastSubBottomMarginDp) return;
        lastSubBottomMarginDp = targetDp;
        lp.bottomMargin = dp(targetDp);
        subtitleText.setLayoutParams(lp);
    }

    private void hideNextBanner() {
        if (nextBanner != null) nextBanner.setVisibility(View.GONE);
    }

    private void showHud(String text) {
        if (gestureHud == null || inPip) return;
        gestureHud.setText(text);
        gestureHud.setVisibility(View.VISIBLE);
        main.removeCallbacks(hideHudRunnable);
        main.postDelayed(hideHudRunnable, 900L);
    }

    // Safely forward Stremio behaviorHints.proxyHeaders.request (never logged!)
    private void applyProxyHeaders(String headersJson) {
        if (httpFactory == null) return;
        Map<String, String> headers = new HashMap<>();
        if (headersJson != null && !headersJson.isEmpty()) {
            try {
                JSONObject obj = new JSONObject(headersJson);
                Iterator<String> keys = obj.keys();
                while (keys.hasNext()) {
                    String k = keys.next();
                    String val = obj.optString(k, "");
                    if (k != null && !k.trim().isEmpty() && !val.trim().isEmpty()) {
                        headers.put(k.trim(), val.trim());
                    }
                }
            } catch (Throwable ignored) {}
        }
        // A User-Agent set on the factory would override one sent as a plain header
        String userAgent = BROWSER_AGENT;
        for (Iterator<Map.Entry<String, String>> it = headers.entrySet().iterator(); it.hasNext(); ) {
            Map.Entry<String, String> header = it.next();
            if ("user-agent".equalsIgnoreCase(header.getKey())) {
                userAgent = header.getValue();
                it.remove();
            }
        }
        httpFactory.setUserAgent(userAgent);
        streamHeaders = headers;
    }

    private void rebuildOverlayBar() {
        if (topBar == null) return;
        topBar.removeAllViews();

        FrameLayout backBtn = createIconCircle(
            makeBackArrowDrawable(Color.WHITE), 38, NUVIO_GLASS_BG, NUVIO_GLASS_BORDER,
            "Back", v -> finish()
        );
        topBar.addView(backBtn, new LinearLayout.LayoutParams(dp(38), dp(38)));

        LinearLayout titleCol = new LinearLayout(this);
        titleCol.setOrientation(LinearLayout.VERTICAL);
        titleCol.setPadding(dp(14), 0, dp(12), 0);

        TextView titleView = new TextView(this);
        titleView.setText(title != null && !title.isEmpty() ? title : "Now playing");
        titleView.setTextColor(Color.WHITE);
        titleView.setTextSize(15.5f);
        titleView.setTypeface(Typeface.DEFAULT_BOLD);
        titleView.setSingleLine(true);
        titleView.setEllipsize(TextUtils.TruncateAt.END);
        titleCol.addView(titleView);

        StringBuilder meta = new StringBuilder();
        if (episodeLabel != null && !episodeLabel.isEmpty()) meta.append(episodeLabel);
        if (streamQuality != null && !streamQuality.isEmpty()) {
            if (meta.length() > 0) meta.append(" · ");
            meta.append(streamQuality);
        }
        if (streamAddon != null && !streamAddon.isEmpty()) {
            if (meta.length() > 0) meta.append(" · ");
            meta.append(streamAddon);
        }
        if (meta.length() > 0) {
            TextView subView = new TextView(this);
            subView.setText(meta.toString());
            subView.setTextColor(NUVIO_MUTED);
            subView.setTextSize(11.5f);
            subView.setSingleLine(true);
            subView.setEllipsize(TextUtils.TruncateAt.END);
            subView.setPadding(0, dp(1), 0, 0);
            titleCol.addView(subView);
        }
        topBar.addView(titleCol, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        FrameLayout lockBtn = createIconCircle(
            makePadlockDrawable(Color.WHITE), 38, NUVIO_GLASS_BG, NUVIO_GLASS_BORDER,
            "Lock screen controls", v -> setScreenLocked(true)
        );
        LinearLayout.LayoutParams lockLp = new LinearLayout.LayoutParams(dp(38), dp(38));
        lockLp.rightMargin = dp(8);
        topBar.addView(lockBtn, lockLp);

        Drawable settingsDrawable = HostUiBridge.resolveDrawable(this, HostUiBridge.ICON_SETTINGS);
        FrameLayout settingsBtn = createIconCircle(
            settingsDrawable != null ? settingsDrawable : makeGearDrawable(Color.WHITE),
            38, NUVIO_GLASS_BG, NUVIO_GLASS_BORDER,
            "Player settings", v -> openSettingsMenu()
        );
        topBar.addView(settingsBtn, new LinearLayout.LayoutParams(dp(38), dp(38)));
    }

    private FrameLayout createIconCircle(
        Drawable drawable, int sizeDp, int backgroundColor, int strokeColor,
        String description, View.OnClickListener listener
    ) {
        FrameLayout button = new FrameLayout(this);
        button.setBackground(roundedStrokeBg(backgroundColor, strokeColor, sizeDp / 2));
        button.setContentDescription(description);
        button.setClickable(true);
        button.setFocusable(true);
        button.setOnClickListener(listener);

        ImageView image = new ImageView(this);
        image.setImageDrawable(drawable);
        image.setColorFilter(Color.WHITE);
        image.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
        image.setPadding(dp(10), dp(10), dp(10), dp(10));
        button.addView(image, new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT
        ));
        return button;
    }

    private Drawable makeBackArrowDrawable(final int color) {
        return makeLucideDrawable(color, (canvas, stroke, fill) -> {
            canvas.drawLine(19f, 12f, 5f, 12f, stroke);
            Path head = new Path();
            head.moveTo(12f, 19f);
            head.lineTo(5f, 12f);
            head.lineTo(12f, 5f);
            canvas.drawPath(head, stroke);
        });
    }

    private Drawable makeSourcesDrawable(final int color) {
        return makeLucideDrawable(color, (canvas, stroke, fill) -> {
            canvas.drawLine(4f, 8f, 20f, 8f, stroke);
            Path right = new Path();
            right.moveTo(16f, 4f);
            right.lineTo(20f, 8f);
            right.lineTo(16f, 12f);
            canvas.drawPath(right, stroke);
            canvas.drawLine(20f, 16f, 4f, 16f, stroke);
            Path left = new Path();
            left.moveTo(8f, 12f);
            left.lineTo(4f, 16f);
            left.lineTo(8f, 20f);
            canvas.drawPath(left, stroke);
        });
    }

    private Drawable makeAudioDrawable(final int color) {
        return makeLucideDrawable(color, (canvas, stroke, fill) -> {
            canvas.drawLine(2f, 10f, 2f, 13f, stroke);
            canvas.drawLine(6f, 6f, 6f, 17f, stroke);
            canvas.drawLine(10f, 3f, 10f, 21f, stroke);
            canvas.drawLine(14f, 8f, 14f, 15f, stroke);
            canvas.drawLine(18f, 5f, 18f, 18f, stroke);
            canvas.drawLine(22f, 10f, 22f, 13f, stroke);
        });
    }

    private Drawable makeSubtitlesDrawable(final int color) {
        return makeLucideDrawable(color, (canvas, stroke, fill) -> {
            RectF frame = new RectF(2f, 5f, 22f, 19f);
            canvas.drawRoundRect(frame, 2.5f, 2.5f, stroke);
            canvas.drawLine(6f, 15f, 10f, 15f, stroke);
            canvas.drawLine(14f, 15f, 18f, 15f, stroke);
            canvas.drawLine(6f, 11f, 8f, 11f, stroke);
            canvas.drawLine(12f, 11f, 18f, 11f, stroke);
        });
    }

    private Drawable makeQualityDrawable(final int color) {
        return makeLucideDrawable(color, (canvas, stroke, fill) -> {
            canvas.drawLine(3f, 6f, 10f, 6f, stroke);
            canvas.drawLine(14f, 6f, 21f, 6f, stroke);
            canvas.drawCircle(12f, 6f, 2f, stroke);
            canvas.drawLine(3f, 12f, 7f, 12f, stroke);
            canvas.drawLine(11f, 12f, 21f, 12f, stroke);
            canvas.drawCircle(9f, 12f, 2f, stroke);
            canvas.drawLine(3f, 18f, 14f, 18f, stroke);
            canvas.drawLine(18f, 18f, 21f, 18f, stroke);
            canvas.drawCircle(16f, 18f, 2f, stroke);
        });
    }

    private Drawable makeEpisodesDrawable(final int color) {
        return makeLucideDrawable(color, (canvas, stroke, fill) -> {
            canvas.drawLine(3f, 6f, 16f, 6f, stroke);
            canvas.drawLine(3f, 12f, 12f, 12f, stroke);
            canvas.drawLine(3f, 18f, 12f, 18f, stroke);
            Path play = new Path();
            play.moveTo(16f, 12f);
            play.lineTo(21f, 15f);
            play.lineTo(16f, 18f);
            play.close();
            canvas.drawPath(play, fill);
        });
    }

    private interface VectorPainter {
        void draw(Canvas canvas, Paint stroke, Paint fill);
    }

    private Drawable makeLucideDrawable(final int color, final VectorPainter painter) {
        return new Drawable() {
            private final Paint stroke = new Paint(Paint.ANTI_ALIAS_FLAG);
            private final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);

            {
                stroke.setColor(color);
                stroke.setStyle(Paint.Style.STROKE);
                stroke.setStrokeWidth(2.0f);
                stroke.setStrokeCap(Paint.Cap.ROUND);
                stroke.setStrokeJoin(Paint.Join.ROUND);

                fill.setColor(color);
                fill.setStyle(Paint.Style.FILL);
            }

            @Override
            public void draw(Canvas canvas) {
                float w = getBounds().width();
                float h = getBounds().height();
                if (w <= 0f || h <= 0f) return;
                float scale = Math.min(w, h) / 24f;
                float ox = getBounds().left + (w - 24f * scale) * 0.5f;
                float oy = getBounds().top + (h - 24f * scale) * 0.5f;
                canvas.save();
                canvas.translate(ox, oy);
                canvas.scale(scale, scale);
                painter.draw(canvas, stroke, fill);
                canvas.restore();
            }

            @Override
            public void setAlpha(int alpha) {
                stroke.setAlpha(alpha);
                fill.setAlpha(alpha);
            }

            @Override
            public void setColorFilter(ColorFilter cf) {
                stroke.setColorFilter(cf);
                fill.setColorFilter(cf);
            }

            @Override
            @SuppressWarnings("deprecation")
            public int getOpacity() {
                return PixelFormat.TRANSLUCENT;
            }
        };
    }

    private Drawable makePadlockDrawable(final int color) {
        return new Drawable() {
            private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
            private final RectF rect = new RectF();

            @Override
            public void draw(Canvas canvas) {
                float w = getBounds().width();
                float h = getBounds().height();
                float stroke = Math.max(2f, w * 0.11f);
                paint.setColor(color);
                paint.setStyle(Paint.Style.STROKE);
                paint.setStrokeWidth(stroke);
                paint.setStrokeCap(Paint.Cap.ROUND);
                rect.set(w * 0.30f, h * 0.14f, w * 0.70f, h * 0.54f);
                canvas.drawArc(rect, 180f, 180f, false, paint);
                canvas.drawLine(w * 0.30f, h * 0.34f, w * 0.30f, h * 0.48f, paint);
                canvas.drawLine(w * 0.70f, h * 0.34f, w * 0.70f, h * 0.48f, paint);
                rect.set(w * 0.20f, h * 0.46f, w * 0.80f, h * 0.86f);
                canvas.drawRoundRect(rect, w * 0.12f, w * 0.12f, paint);
            }

            @Override public void setAlpha(int alpha) { paint.setAlpha(alpha); }
            @Override public void setColorFilter(ColorFilter cf) { paint.setColorFilter(cf); }
            @Override @SuppressWarnings("deprecation") public int getOpacity() { return PixelFormat.TRANSLUCENT; }
        };
    }

    private Drawable makeGearDrawable(final int color) {
        return new Drawable() {
            private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);

            @Override
            public void draw(Canvas canvas) {
                float cx = getBounds().exactCenterX();
                float cy = getBounds().exactCenterY();
                float r = Math.min(getBounds().width(), getBounds().height()) * 0.30f;
                paint.setColor(color);
                paint.setStyle(Paint.Style.STROKE);
                paint.setStrokeWidth(Math.max(2f, r * 0.34f));
                canvas.drawCircle(cx, cy, r * 0.82f, paint);
                canvas.drawCircle(cx, cy, r * 0.28f, paint);
                paint.setStrokeCap(Paint.Cap.ROUND);
                for (int i = 0; i < 8; i++) {
                    double a = i * Math.PI / 4.0;
                    canvas.drawLine(
                        cx + (float) Math.cos(a) * r * 1.0f,
                        cy + (float) Math.sin(a) * r * 1.0f,
                        cx + (float) Math.cos(a) * r * 1.32f,
                        cy + (float) Math.sin(a) * r * 1.32f,
                        paint
                    );
                }
            }

            @Override public void setAlpha(int alpha) { paint.setAlpha(alpha); }
            @Override public void setColorFilter(ColorFilter cf) { paint.setColorFilter(cf); }
            @Override @SuppressWarnings("deprecation") public int getOpacity() { return PixelFormat.TRANSLUCENT; }
        };
    }

    /** A decoder that gives up on a large picture often copes with 720p, if the stream has it. */
    private boolean retryAtLowerResolution(PlaybackException error) {
        if (player == null || streamUrl == null || streamUrl.equals(cappedUrl)) return false;
        int code = error.errorCode;
        if (code != PlaybackException.ERROR_CODE_DECODING_FAILED
                && code != PlaybackException.ERROR_CODE_DECODER_INIT_FAILED
                && code != PlaybackException.ERROR_CODE_DECODING_FORMAT_EXCEEDS_CAPABILITIES) return false;
        cappedUrl = streamUrl;
        player.setTrackSelectionParameters(player.getTrackSelectionParameters()
            .buildUpon().setMaxVideoSize(1280, 720).build());
        long at = Math.max(Math.max(0L, player.getCurrentPosition()), savedPositionMs());
        loadMediaItem(streamUrl, currentSubUrl, at);
        return true;
    }

    /** An unreadable file is often a playlist behind a plain-looking link: try HLS, then DASH. */
    private boolean retryAsPlaylist(PlaybackException error) {
        if (player == null || streamUrl == null) return false;
        int code = error.errorCode;
        if (code != PlaybackException.ERROR_CODE_PARSING_CONTAINER_UNSUPPORTED
                && code != PlaybackException.ERROR_CODE_PARSING_CONTAINER_MALFORMED
                && code != PlaybackException.ERROR_CODE_PARSING_MANIFEST_MALFORMED) return false;
        boolean sameLink = streamUrl.equals(forcedMimeUrl);
        String next = !sameLink || forcedMime == null ? MimeTypes.APPLICATION_M3U8
            : MimeTypes.APPLICATION_M3U8.equals(forcedMime) ? MimeTypes.APPLICATION_MPD : null;
        if (next == null) return false;
        forcedMime = next;
        forcedMimeUrl = streamUrl;
        long at = Math.max(Math.max(0L, player.getCurrentPosition()), savedPositionMs());
        loadMediaItem(streamUrl, currentSubUrl, at);
        return true;
    }

    private void loadMediaItem(String url, String subUrl, long startMs) {
        loadMediaItemInternal(url, subUrl, null, startMs);
    }

    private void loadMediaItemInternal(String url, String subUrl, File shiftedSubFile, long startMs) {
        if (player == null) return;
        hideErrorOverlay();
        clearPendingCues();
        MediaItem.Builder builder = new MediaItem.Builder().setUri(Uri.parse(url));
        if (forcedMime != null && url.equals(forcedMimeUrl)) builder.setMimeType(forcedMime);
        pendingAddonSub = false;
        currentSubUrl = null;
        currentSubUsesShiftedFile = false;
        if (subUrl != null && (subUrl.startsWith("https://") || subUrl.startsWith("http://"))) {
            String lower = subUrl.toLowerCase(Locale.US);
            String mime = lower.contains(".vtt") ? MimeTypes.TEXT_VTT
                : (lower.contains(".ass") || lower.contains(".ssa")) ? MimeTypes.TEXT_SSA
                : MimeTypes.APPLICATION_SUBRIP;
            Uri subUri = shiftedSubFile != null ? Uri.fromFile(shiftedSubFile) : Uri.parse(subUrl);
            builder.setSubtitleConfigurations(Collections.singletonList(
                new MediaItem.SubtitleConfiguration.Builder(subUri)
                    .setId(ADDON_SUB_ID).setLanguage(currentSubLang)
                    .setMimeType(mime).setSelectionFlags(C.SELECTION_FLAG_DEFAULT).build()
            ));
            currentSubUrl = subUrl;
            currentSubUsesShiftedFile = (shiftedSubFile != null);
            pendingAddonSub = true;
        }
        player.setTrackSelectionParameters(player.getTrackSelectionParameters().buildUpon()
            .clearOverridesOfType(C.TRACK_TYPE_VIDEO)
            .clearOverridesOfType(C.TRACK_TYPE_AUDIO)
            .clearOverridesOfType(C.TRACK_TYPE_TEXT)
            .build());
        player.setMediaItem(builder.build(), startMs > 5000L ? startMs : C.TIME_UNSET);
        player.prepare();
        player.setPlayWhenReady(inForeground);
    }

    private void applyTrackPreferences() {
        String sub = libraryStore.getSubLang();
        String audio = libraryStore.getAudioLang();
        player.setTrackSelectionParameters(player.getTrackSelectionParameters().buildUpon()
            .setTrackTypeDisabled(C.TRACK_TYPE_TEXT, "off".equals(sub))
            .setPreferredTextLanguage(sub.isEmpty() || "off".equals(sub) ? null : sub)
            .setPreferredAudioLanguage(audio.isEmpty() ? null : audio)
            .build());
    }

    private void selectTrack(Tracks.Group group, int index) {
        if (player == null) return;
        player.setTrackSelectionParameters(player.getTrackSelectionParameters().buildUpon()
            .setTrackTypeDisabled(group.getType(), false)
            .setOverrideForType(new TrackSelectionOverride(group.getMediaTrackGroup(), index))
            .build());
    }

    private boolean openInExternalPlayer() {
        if (streamUrl == null || (!streamUrl.startsWith("https://") && !streamUrl.startsWith("http://"))) return false;
        try {
            Intent intent = new Intent(Intent.ACTION_VIEW);
            intent.setDataAndType(Uri.parse(streamUrl), "video/*");
            if (title != null) intent.putExtra("title", title);
            if (proxyHeadersJson != null && !proxyHeadersJson.isEmpty()) {
                JSONObject obj = new JSONObject(proxyHeadersJson);
                List<String> flat = new ArrayList<>();
                Iterator<String> keys = obj.keys();
                while (keys.hasNext()) {
                    String k = keys.next();
                    String val = obj.optString(k, "");
                    if (!k.isEmpty() && !val.isEmpty()) {
                        flat.add(k);
                        flat.add(val);
                    }
                }
                if (!flat.isEmpty()) intent.putExtra("headers", flat.toArray(new String[0]));
            }
            leavingForExternal = true;
            updatePipParams();
            startActivity(Intent.createChooser(intent, "Open stream in player"));
            return true;
        } catch (Throwable t) {
            Toast.makeText(this, "No external video player installed.", Toast.LENGTH_SHORT).show();
            return false;
        }
    }

    /** One selectable row inside the Nuvio side drawer. */
    private static final class Choice {
        final String label;
        final String subtitle;
        final String trailing;
        final boolean selected;
        final boolean closeOnClick;
        final Runnable action;

        Choice(String label, Runnable action) {
            this(label, null, null, false, true, action);
        }

        Choice(String label, String subtitle, String trailing, boolean selected, boolean closeOnClick, Runnable action) {
            this.label = label;
            this.subtitle = subtitle;
            this.trailing = trailing;
            this.selected = selected;
            this.closeOnClick = closeOnClick;
            this.action = action;
        }
    }

    private static String formatSpeed(float s) {
        return s == (int) s ? ((int) s) + "×" : s + "×";
    }

    private static String languageName(String code, String fallback) {
        if (code == null || code.isEmpty() || "und".equalsIgnoreCase(code)) return fallback;
        String name = Locale.forLanguageTag(code.toLowerCase(Locale.US)).getDisplayLanguage(Locale.ENGLISH);
        return name.isEmpty() ? code.toUpperCase(Locale.US) : name;
    }

    private void openSettingsMenu() {
        List<Choice> menu = new ArrayList<>();
        menu.add(new Choice("Video quality", null, "›", false, false, () -> openQualityMenu(this::openSettingsMenu)));
        menu.add(new Choice("Playback speed", null, formatSpeed(speed), false, false, this::openSpeedMenu));
        menu.add(new Choice("Aspect ratio", null, ASPECT_NAMES[aspectMode], false, false, this::openAspectMenu));
        menu.add(new Choice("Open in external player", "VLC, MX Player, mpv", "↗", false, true, this::openInExternalPlayer));
        openDrawer("Settings", menu);
    }

    private void openAspectMenu() {
        List<Choice> menu = new ArrayList<>();
        for (int i = 0; i < ASPECT_NAMES.length; i++) {
            final int mode = i;
            menu.add(new Choice(ASPECT_NAMES[i], null, null, aspectMode == mode, true, () -> setAspectMode(mode)));
        }
        openDrawer("Aspect ratio", menu, this::openSettingsMenu);
    }

    private void openSpeedMenu() {
        List<Choice> menu = new ArrayList<>();
        for (float s : SPEEDS) {
            menu.add(new Choice(s == 1.0f ? "Normal (1×)" : formatSpeed(s), null, null, s == speed, true, () -> {
                speed = s;
                player.setPlaybackParameters(new PlaybackParameters(s));
                showHud("Speed · " + formatSpeed(s));
            }));
        }
        openDrawer("Playback speed", menu, this::openSettingsMenu);
    }

    private void openQualityMenu(Runnable back) {
        if (player == null) return;
        List<Choice> menu = new ArrayList<>();
        boolean overridden = false;
        for (Tracks.Group g : player.getCurrentTracks().getGroups()) {
            if (g.getType() != C.TRACK_TYPE_VIDEO) continue;
            TrackSelectionOverride o = player.getTrackSelectionParameters().overrides.get(g.getMediaTrackGroup());
            for (int i = 0; i < g.length; i++) {
                if (!g.isTrackSupported(i)) continue;
                Format f = g.getTrackFormat(i);
                String label = f.height > 0 ? f.height + "p" : "Video " + (i + 1);
                String sub = f.bitrate > 0 ? String.format(Locale.US, "%.1f Mbps", f.bitrate / 1_000_000f) : null;
                boolean selected = o != null && o.trackIndices.contains(i);
                overridden |= selected;
                final int index = i;
                menu.add(new Choice(label, sub, null, selected, true, () -> selectTrack(g, index)));
            }
        }
        if (menu.size() < 2) {
            Toast.makeText(this, "Single quality stream. Use Sources to switch streams.", Toast.LENGTH_SHORT).show();
            return;
        }
        menu.add(0, new Choice("Auto", "Adaptive quality", null, !overridden, true, () -> player.setTrackSelectionParameters(
            player.getTrackSelectionParameters().buildUpon().clearOverridesOfType(C.TRACK_TYPE_VIDEO).build())));
        openDrawer("Video quality", menu, back);
    }

    private void openAudioMenu() {
        if (player == null) return;
        List<Choice> menu = new ArrayList<>();
        for (Tracks.Group g : player.getCurrentTracks().getGroups()) {
            if (g.getType() != C.TRACK_TYPE_AUDIO) continue;
            for (int i = 0; i < g.length; i++) {
                Format f = g.getTrackFormat(i);
                String label = languageName(f.language, "Track " + (menu.size() + 1));
                StringBuilder sub = new StringBuilder();
                if (f.label != null && !f.label.isEmpty()) sub.append(f.label);
                if (f.channelCount == 2) sub.append(sub.length() > 0 ? " · Stereo" : "Stereo");
                else if (f.channelCount == 6) sub.append(sub.length() > 0 ? " · 5.1" : "5.1");
                else if (f.channelCount == 8) sub.append(sub.length() > 0 ? " · 7.1" : "7.1");
                if (!g.isTrackSupported(i)) sub.append(sub.length() > 0 ? " · unsupported" : "Unsupported");
                final int index = i;
                menu.add(new Choice(label, sub.toString(), null, g.isTrackSelected(i), true, () -> {
                    libraryStore.setAudioLang(f.language != null ? f.language : "");
                    selectTrack(g, index);
                }));
            }
        }
        if (menu.isEmpty()) {
            Toast.makeText(this, "No selectable audio tracks.", Toast.LENGTH_SHORT).show();
            return;
        }
        openDrawer("Audio tracks", menu);
    }

    private void openEpisodesMenu() {
        if (episodeIds == null || episodeIds.length == 0) return;
        List<Choice> menu = new ArrayList<>();
        for (int i = 0; i < episodeIds.length; i++) {
            final String targetId = episodeIds[i];
            final String epLabel = (episodeLabels != null && i < episodeLabels.length) ? episodeLabels[i] : ("Episode " + (i + 1));
            boolean current = targetId.equals(videoId);
            menu.add(new Choice(epLabel, current ? "Now playing" : "Tap to switch episode", null, current, true, () -> {
                if (current) return;
                switchToEpisode(targetId, epLabel);
            }));
        }
        openDrawer("Episodes", menu);
    }

    private void switchToEpisode(String targetId, String targetLabel) {
        if (launchingNext) return;
        launchingNext = true;
        showHud("Loading episode...");
        safeExec(() -> {
            List<StremioClient.StreamCandidate> candidates;
            try {
                candidates = fetchStreams("series", targetId, targetLabel);
            } catch (Throwable t) {
                candidates = Collections.emptyList();
            }
            final List<StremioClient.StreamCandidate> result = candidates;
            main.post(() -> {
                launchingNext = false;
                if (isFinishing() || isDestroyed() || player == null) return;
                if (result.isEmpty()) {
                    Toast.makeText(this, "No HTTP streams found for this episode.", Toast.LENGTH_SHORT).show();
                    return;
                }
                saveCurrentPosition();
                videoId = targetId;
                episodeLabel = targetLabel;
                nextVideoId = null;
                nextBannerDismissed = false;
                subCache.clear();
                clearSkipSegments();
                subCacheVideoId = null;
                currentSubUrl = null;
                currentSubRawCacheUrl = null;
                currentSubRawCacheText = null;
                currentSubUsesShiftedFile = false;
                subtitleDelayMs = 0L;
                clearPendingCues();
                pendingAddonSub = false;
                if (subtitleText != null) {
                    subtitleText.setText("");
                    subtitleText.setVisibility(View.GONE);
                }
                setCaptionsActive(false);
                fallback.reset();
                lastPosSec = -1L;
                lastDurSec = -2L;
                lastSeekProgress = -1;
                lastBufferedProgress = -1;
                useStream(closestStream(result));
                HostUiBridge.setActiveSession(videoId, streamUrl, null);
                long resumeMs = savedPositionMs();
                loadMediaItem(streamUrl, null, resumeMs);
                offerStartOver(resumeMs);
                rebuildOverlayBar();
                syncNextCountdown();
            });
        });
    }

    /** Blocking: call only from the executor. Waits a short while for stragglers once it can play. */
    private List<StremioClient.StreamCandidate> fetchStreams(String type, String id, String label) {
        return fetchStreams(type, id, label, 15_000L, null);
    }

    private interface SourceListener {
        void onSources(List<StremioClient.StreamCandidate> streams, List<StremioClient.StreamCandidate> web);
    }

    private List<StremioClient.StreamCandidate> fetchStreams(
            String type, String id, String label, long graceMs, SourceListener listener) {
        List<StremioClient.StreamCandidate> out = new ArrayList<>();
        List<StremioClient.StreamCandidate> web = new ArrayList<>();
        final String imdbVideo = StremioClient.imdbVideoId(imdbId, type, id, label);
        java.util.concurrent.ExecutorService pool = java.util.concurrent.Executors.newCachedThreadPool();
        java.util.concurrent.CompletionService<StremioClient.StreamBatch> done =
            new java.util.concurrent.ExecutorCompletionService<>(pool);
        int asked = 0;
        try {
            for (String url : addonStore.getManifestUrls()) {
                if (!addonStore.isEnabled(url)) continue;
                asked++;
                done.submit(() -> {
                    StremioClient.StreamBatch none = new StremioClient.StreamBatch();
                    StremioClient.Result<JSONObject> mRes = client.fetchManifest(url);
                    if (mRes.data == null) return none;
                    boolean takesId = StremioClient.supportsResource(mRes.data, "stream", type, id);
                    boolean takesImdb = imdbVideo != null
                        && StremioClient.supportsResource(mRes.data, "stream", type, imdbVideo);
                    if (!takesId && !takesImdb) return none;
                    String name = mRes.data.optString("name", "Addon");
                    StremioClient.Result<StremioClient.StreamBatch> res =
                        client.fetchHttpStreamsWithRetry(url, name, type, takesId ? id : imdbVideo);
                    if (takesId && takesImdb && res.data != null && res.data.httpStreams.isEmpty()) {
                        StremioClient.Result<StremioClient.StreamBatch> again =
                            client.fetchHttpStreams(url, name, type, imdbVideo);
                        if (again.data != null && !again.data.httpStreams.isEmpty()) res = again;
                    }
                    return res.data != null ? res.data : none;
                });
            }
            long deadline = System.currentTimeMillis() + 75_000L;
            boolean shortened = false;
            for (int i = 0; i < asked; i++) {
                java.util.concurrent.Future<StremioClient.StreamBatch> f = done.poll(
                    Math.max(0L, deadline - System.currentTimeMillis()), java.util.concurrent.TimeUnit.MILLISECONDS);
                if (f == null) break;
                try {
                    StremioClient.StreamBatch batch = f.get();
                    out.addAll(batch.httpStreams);
                    web.addAll(batch.externalStreams);
                    if (!shortened && graceMs > 0L && !out.isEmpty()) {
                        shortened = true;
                        deadline = Math.min(deadline, System.currentTimeMillis() + graceMs);
                    }
                    if (listener != null && !(batch.httpStreams.isEmpty() && batch.externalStreams.isEmpty())) {
                        out.sort((a, b) -> qualityRank(b.quality) - qualityRank(a.quality));
                        listener.onSources(new ArrayList<>(out), new ArrayList<>(web));
                    }
                } catch (java.util.concurrent.ExecutionException ignored) {
                    // one broken addon must not hide the others
                }
            }
        } catch (InterruptedException ie) {
            Thread.currentThread().interrupt();
        } finally {
            pool.shutdownNow();
        }
        out.sort((a, b) -> qualityRank(b.quality) - qualityRank(a.quality));
        return out;
    }

    private static int qualityRank(String q) {
        if ("4K".equals(q)) return 5;
        if ("1080p".equals(q)) return 4;
        if ("720p".equals(q)) return 3;
        if ("576p".equals(q) || "480p".equals(q)) return 2;
        if ("360p".equals(q)) return 1;
        return 0;
    }

    private void useStream(StremioClient.StreamCandidate sc) {
        streamUrl = sc.url;
        proxyHeadersJson = sc.proxyHeadersJson;
        streamAddon = sc.addonName;
        streamQuality = sc.quality;
        applyProxyHeaders(proxyHeadersJson);
    }

    /** Switches to the closest source that hasn't failed. False if nothing will be tried. */
    private boolean tryAnotherSource(String giveUpMessage) {
        if (switchingSource) return true;
        if (videoId == null || player == null || !isOnline() || !fallback.fail(videoId, streamUrl)) return false;
        switchingSource = true;
        final String id = videoId;
        final String failedUrl = streamUrl;
        final String type = mediaType != null ? mediaType : "movie";
        final long pos = Math.max(0L, player.getCurrentPosition());
        showHud("Source failed, trying another…");
        safeExec(() -> {
            List<StremioClient.StreamCandidate> found;
            try {
                found = fetchStreams(type, id, episodeLabel);
            } catch (Throwable t) {
                found = Collections.emptyList();
            }
            final List<StremioClient.StreamCandidate> result = new ArrayList<>(found);
            main.post(() -> {
                switchingSource = false;
                if (isFinishing() || isDestroyed() || player == null
                        || !id.equals(videoId) || !failedUrl.equals(streamUrl)) return;
                result.removeIf(sc -> fallback.hasFailed(sc.url));
                // An automatic switch after Instant Play must still respect its filters
                if (getIntent().getBooleanExtra("instant_play", false)) {
                    InstantPlayRules rules = new InstantPlayRules(LibraryStore.getInstance(this));
                    result.removeIf(sc -> !rules.accepts(sc));
                }
                if (result.isEmpty()) {
                    showErrorOverlay(giveUpMessage);
                    return;
                }
                // A broken subtitle file can be the culprit, so drop it after the second failure
                String sub = fallback.failures() > 1 ? null : currentSubUrl;
                useStream(closestStream(result));
                rebuildOverlayBar();
                loadMediaItem(streamUrl, sub, pos);
                showHud("Now playing " + streamQuality + " · " + streamAddon);
            });
        });
        return true;
    }

    private boolean isOnline() {
        try {
            android.net.ConnectivityManager cm =
                (android.net.ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);
            return cm == null || cm.getActiveNetwork() != null;
        } catch (Throwable t) {
            return true;
        }
    }

    private void openSourceMenu() {
        if (videoId == null || sheetLoading) return;
        sheetLoading = true;
        final String id = videoId;
        final String type = mediaType != null ? mediaType : "movie";
        final String label = episodeLabel;
        final boolean[] shown = {false};
        showHud("Finding sources...");
        safeExec(() -> {
            try {
                // No grace limit here: the list simply grows while slower addons answer
                fetchStreams(type, id, label, 0L, (streams, web) -> main.post(() -> {
                    if (isFinishing() || isDestroyed() || player == null || !id.equals(videoId)) return;
                    // Once the user has closed the list or opened another menu, leave the screen alone
                    if (shown[0] && !(drawerScrim != null && drawerScrim.getVisibility() == View.VISIBLE
                            && "Sources".contentEquals(drawerTitle.getText()))) return;
                    shown[0] = true;
                    showSourceMenu(streams, web);
                }));
            } catch (Throwable ignored) {}
            main.post(() -> {
                sheetLoading = false;
                if (!shown[0] && !isFinishing() && !isDestroyed() && id.equals(videoId)) {
                    Toast.makeText(this, "No other streams found.", Toast.LENGTH_SHORT).show();
                }
            });
        });
    }

    private void showSourceMenu(List<StremioClient.StreamCandidate> streams, List<StremioClient.StreamCandidate> web) {
        List<Choice> menu = new ArrayList<>();
        for (StremioClient.StreamCandidate sc : streams) {
            String size = sc.formattedSize();
            String heading = sc.quality + " · " + sc.addonName + (size.isEmpty() ? "" : " · " + size);
            menu.add(new Choice(heading, sc.title, null, sc.url.equals(streamUrl), true, () -> {
                if (player == null) return;
                long pos = Math.max(0L, player.getCurrentPosition());
                String sub = currentSubUrl;
                fallback.reset();
                useStream(sc);
                rebuildOverlayBar();
                loadMediaItem(streamUrl, sub, pos);
            }));
        }
        for (StremioClient.StreamCandidate sc : web) {
            menu.add(new Choice(sc.addonName + " · Web link", sc.title, "↗", false, true,
                () -> ExternalLinks.open(this, sc.url)));
        }
        openDrawer("Sources", menu);
    }

    private void openSubtitleMenu() {
        if (videoId != null && videoId.equals(subCacheVideoId)) {
            showSubtitleMenu();
            return;
        }
        if (sheetLoading) return;
        sheetLoading = true;
        final String id = videoId;
        final String subType = mediaType != null ? mediaType : "movie";
        showHud("Loading subtitles...");
        safeExec(() -> {
            final List<StremioClient.SubtitleCandidate> found = new ArrayList<>();
            try {
                for (String url : addonStore.getManifestUrls()) {
                    if (!addonStore.isEnabled(url)) continue;
                    StremioClient.Result<JSONObject> mRes = client.fetchManifest(url);
                    if (mRes.data == null || !StremioClient.supportsResource(mRes.data, "subtitles", subType, id)) continue;
                    String addonName = mRes.data.optString("name", "Subtitle addon");
                    StremioClient.Result<List<StremioClient.SubtitleCandidate>> sRes =
                        client.fetchSubtitles(url, addonName, subType, id);
                    if (sRes.data != null) found.addAll(sRes.data);
                }
            } catch (Throwable ignored) {}
            main.post(() -> {
                sheetLoading = false;
                if (isFinishing() || isDestroyed() || player == null || (id != null && !id.equals(videoId))) return;
                String preferred = languageName(libraryStore.getSubLang(), "");
                found.sort((a, b) -> Boolean.compare(
                    !languageName(a.lang, "").equals(preferred), !languageName(b.lang, "").equals(preferred)));
                subCache.clear();
                subCache.addAll(found);
                subCacheVideoId = found.isEmpty() ? null : id;
                showSubtitleMenu();
            });
        });
    }

    private void showSubtitleMenu() {
        if (player == null || isFinishing() || isDestroyed()) return;
        boolean off = player.getTrackSelectionParameters().disabledTrackTypes.contains(C.TRACK_TYPE_TEXT);
        List<Choice> menu = new ArrayList<>();
        menu.add(new Choice("Appearance", "Size & background box", "›", false, false, this::openSubtitleStyleMenu));
        menu.add(new Choice("Sync delay", formatDelayLabel(subtitleDelayMs), "›", false, false, this::openSubtitleDelayMenu));
        menu.add(new Choice("Off", null, null, off, true, () -> {
            currentSubUrl = null;
            currentSubUsesShiftedFile = false;
            pendingAddonSub = false;
            clearPendingCues();
            libraryStore.setSubLang("off");
            applyTrackPreferences();
            subtitleText.setVisibility(View.GONE);
            setCaptionsActive(false);
        }));
        int embedded = 0;
        for (Tracks.Group g : player.getCurrentTracks().getGroups()) {
            if (g.getType() != C.TRACK_TYPE_TEXT) continue;
            for (int i = 0; i < g.length; i++) {
                Format f = g.getTrackFormat(i);
                if (f.id != null && f.id.endsWith(ADDON_SUB_ID)) continue;
                if (!g.isTrackSupported(i) || isImageSubtitle(f)) continue;
                embedded++;
                String label = languageName(f.language, "Track " + embedded);
                String sub = "Embedded" + (f.label != null ? " · " + f.label : "");
                final int index = i;
                menu.add(new Choice(label, sub, null, !off && g.isTrackSelected(i), true, () -> {
                    currentSubUrl = null;
                    currentSubUsesShiftedFile = false;
                    pendingAddonSub = false;
                    clearPendingCues();
                    libraryStore.setSubLang(f.language != null ? f.language : "");
                    applyTrackPreferences();
                    selectTrack(g, index);
                    setCaptionsActive(true);
                }));
            }
        }
        for (StremioClient.SubtitleCandidate sc : subCache) {
            if (subCacheVideoId == null || !subCacheVideoId.equals(videoId)) break;
            String label = languageName(sc.lang, sc.lang);
            menu.add(new Choice(label, sc.addonName, null, !off && sc.url.equals(currentSubUrl), true, () -> {
                if (!sc.url.equals(currentSubUrl)) {
                    subtitleDelayMs = 0L;
                }
                currentSubLang = sc.lang.toLowerCase(Locale.US);
                libraryStore.setSubLang(currentSubLang);
                applyTrackPreferences();
                loadMediaItem(streamUrl, sc.url, player.getCurrentPosition());
                setCaptionsActive(true);
            }));
        }
        openDrawer("Subtitles", menu);
    }

    private void applyCueText(String text) {
        if (subtitleText == null) return;
        if (text != null && !text.isEmpty()) {
            subtitleText.setText(text);
            subtitleText.setVisibility(View.VISIBLE);
        } else {
            subtitleText.setText("");
            subtitleText.setVisibility(View.GONE);
        }
    }

    private void clearPendingCues() {
        while (!pendingCueRunnables.isEmpty()) {
            Runnable r = pendingCueRunnables.pollFirst();
            if (r != null) main.removeCallbacks(r);
        }
    }

    private static String formatDelayLabel(long delayMs) {
        if (delayMs == 0L) return "0.0s";
        double sec = delayMs / 1000.0;
        return String.format(Locale.US, "%+.1fs", sec);
    }

    private void openSubtitleDelayMenu() {
        boolean hasExternalSrtVtt = isExternalShiftableSubtitle(currentSubUrl);
        List<Choice> menu = new ArrayList<>();
        String modeHint = hasExternalSrtVtt
            ? "Shifts external .srt/.vtt timestamps"
            : "Positive delay works on embedded tracks; negative needs external .srt/.vtt";
        menu.add(new Choice("Current offset: " + formatDelayLabel(subtitleDelayMs), modeHint, null, false, false, () -> {}));
        menu.add(new Choice("-0.5s (earlier)", "Show captions sooner", null, false, false, () -> adjustSubtitleDelay(-500L)));
        menu.add(new Choice("+0.5s (later)", "Delay captions", null, false, false, () -> adjustSubtitleDelay(500L)));
        menu.add(new Choice("Reset (0.0s)", "Default subtitle timing", null, subtitleDelayMs == 0L, false, () -> {
            if (subtitleDelayMs != 0L) adjustSubtitleDelay(-subtitleDelayMs);
        }));
        openDrawer("Sync delay", menu, this::showSubtitleMenu);
    }

    private boolean isExternalShiftableSubtitle(String url) {
        if (url == null || (!url.startsWith("http://") && !url.startsWith("https://"))) return false;
        String lower = url.toLowerCase(Locale.US);
        int q = lower.indexOf('?');
        if (q >= 0) lower = lower.substring(0, q);
        return lower.endsWith(".srt") || lower.endsWith(".vtt");
    }

    private void adjustSubtitleDelay(long deltaMs) {
        boolean shiftable = isExternalShiftableSubtitle(currentSubUrl);
        long minAllowed = shiftable ? -5000L : 0L;
        long next = Math.max(minAllowed, Math.min(5000L, subtitleDelayMs + deltaMs));
        if (!shiftable && subtitleDelayMs + deltaMs < 0L) {
            showHud("Negative offset needs external .srt/.vtt");
            return;
        }
        subtitleDelayMs = next;
        clearPendingCues();
        showHud("Subtitle sync · " + formatDelayLabel(subtitleDelayMs));

        if (shiftable && player != null) {
            final String targetUrl = currentSubUrl;
            final long offset = subtitleDelayMs;
            final int gen = ++subtitleShiftGen;
            if (offset == 0L) {
                long pos = Math.max(0L, player.getCurrentPosition());
                loadMediaItemInternal(streamUrl, targetUrl, null, pos);
                openSubtitleDelayMenu();
                return;
            }
            safeExec(() -> {
                File shifted = buildShiftedSubtitleFile(targetUrl, offset);
                main.post(() -> {
                    if (gen != subtitleShiftGen || isFinishing() || isDestroyed() || player == null) return;
                    if (!targetUrl.equals(currentSubUrl)) return;
                    if (shifted != null && shifted.exists()) {
                        long pos = Math.max(0L, player.getCurrentPosition());
                        loadMediaItemInternal(streamUrl, targetUrl, shifted, pos);
                    } else {
                        Toast.makeText(this, "Could not shift external subtitle file.", Toast.LENGTH_SHORT).show();
                    }
                });
            });
        }
        openSubtitleDelayMenu();
    }

    private File buildShiftedSubtitleFile(String subUrl, long offsetMs) {
        try {
            String raw = null;
            if (subUrl.equals(currentSubRawCacheUrl) && currentSubRawCacheText != null) {
                raw = currentSubRawCacheText;
            } else {
                HttpURLConnection conn = (HttpURLConnection) new URL(subUrl).openConnection();
                conn.setConnectTimeout(6000);
                conn.setReadTimeout(8000);
                conn.setInstanceFollowRedirects(true);
                int code = conn.getResponseCode();
                if (code >= 200 && code < 300) {
                    try (InputStream is = conn.getInputStream();
                         ByteArrayOutputStream bos = new ByteArrayOutputStream()) {
                        byte[] buf = new byte[4096];
                        int n;
                        int total = 0;
                        while ((n = is.read(buf)) >= 0 && total < 2 * 1024 * 1024) {
                            bos.write(buf, 0, n);
                            total += n;
                        }
                        raw = new String(bos.toByteArray(), StandardCharsets.UTF_8);
                    }
                }
                conn.disconnect();
                if (raw != null && !raw.isEmpty()) {
                    currentSubRawCacheUrl = subUrl;
                    currentSubRawCacheText = raw;
                }
            }
            if (raw == null || raw.isEmpty()) return null;

            String shifted = shiftSubtitleTimestamps(raw, offsetMs);
            String ext = subUrl.toLowerCase(Locale.US).contains(".vtt") ? ".vtt" : ".srt";
            File out = new File(getCacheDir(), "tubestream_sub_shifted" + ext);
            try (FileOutputStream fos = new FileOutputStream(out, false)) {
                fos.write(shifted.getBytes(StandardCharsets.UTF_8));
            }
            return out;
        } catch (Throwable t) {
            return null;
        }
    }

    private static String shiftSubtitleTimestamps(String content, long offsetMs) {
        StringBuilder out = new StringBuilder(content.length());
        String[] lines = content.split("\n", -1);
        for (int i = 0; i < lines.length; i++) {
            String line = lines[i];
            if (line.contains("-->")) {
                Matcher m = SUB_TS_PATTERN.matcher(line);
                StringBuffer sb = new StringBuffer();
                while (m.find()) {
                    long h = Long.parseLong(m.group(1));
                    long min = Long.parseLong(m.group(2));
                    long sec = Long.parseLong(m.group(3));
                    String sep = m.group(4);
                    long ms = Long.parseLong(m.group(5));
                    long total = Math.max(0L, h * 3600000L + min * 60000L + sec * 1000L + ms + offsetMs);
                    long nh = total / 3600000L;
                    long nmin = (total % 3600000L) / 60000L;
                    long nsec = (total % 60000L) / 1000L;
                    long nms = total % 1000L;
                    String repl = String.format(Locale.US, "%02d:%02d:%02d%s%03d", nh, nmin, nsec, sep, nms);
                    m.appendReplacement(sb, Matcher.quoteReplacement(repl));
                }
                m.appendTail(sb);
                out.append(sb);
            } else {
                out.append(line);
            }
            if (i < lines.length - 1) out.append('\n');
        }
        return out.toString();
    }

    private static boolean isImageSubtitle(Format f) {
        String kind = (f.sampleMimeType + " " + f.codecs).toLowerCase(Locale.US);
        return kind.contains("pgs") || kind.contains("vobsub") || kind.contains("dvbsubs");
    }

    private void setCaptionsActive(boolean active) {
        captionsActive = active;
        if (dockSubDot != null) dockSubDot.setVisibility(active ? View.VISIBLE : View.GONE);
    }

    private void openSubtitleStyleMenu() {
        List<Choice> menu = new ArrayList<>();
        for (int i = 0; i < SUB_SIZES.length; i++) {
            final int size = i;
            menu.add(new Choice("Size: " + SUB_SIZES[i], null, null, size == subtitleSizeIdx, false, () -> {
                subtitleSizeIdx = size;
                libraryStore.setSubSizeIdx(size);
                applySubtitleStyle();
                openSubtitleStyleMenu();
            }));
        }
        boolean bg = libraryStore.getSubBackground();
        menu.add(new Choice("Background box", bg ? "Visible behind captions" : "Off (drop shadow only)", bg ? "On" : "Off", bg, false, () -> {
            libraryStore.setSubBackground(!bg);
            applySubtitleStyle();
            openSubtitleStyleMenu();
        }));
        openDrawer("Subtitle appearance", menu, this::showSubtitleMenu);
    }

    private String formatMs(long ms) {
        long sec = Math.max(0L, ms / 1000L);
        long h = sec / 3600L;
        long min = (sec % 3600L) / 60L;
        long seconds = sec % 60L;
        if (h > 0) return String.format(Locale.US, "%d:%02d:%02d", h, min, seconds);
        return String.format(Locale.US, "%d:%02d", min, seconds);
    }

    /** Position of the following episode in the series list, or -1. */
    private int nextEpisodeIndex() {
        if (episodeIds == null || videoId == null) return -1;
        for (int i = 0; i < episodeIds.length - 1; i++) {
            if (videoId.equals(episodeIds[i])) return i + 1;
        }
        return -1;
    }

    private String upcomingVideoId() {
        int i = nextEpisodeIndex();
        return i >= 0 ? episodeIds[i] : nextVideoId;
    }

    private boolean hasNext() {
        String id = upcomingVideoId();
        return id != null && !id.isEmpty();
    }

    private StremioClient.StreamCandidate closestStream(List<StremioClient.StreamCandidate> list) {
        StremioClient.StreamCandidate sameQuality = null;
        StremioClient.StreamCandidate sameAddon = null;
        for (StremioClient.StreamCandidate sc : list) {
            boolean q = sc.quality.equals(streamQuality);
            boolean a = sc.addonName.equals(streamAddon);
            if (q && a) return sc;
            if (q && sameQuality == null) sameQuality = sc;
            if (a && sameAddon == null) sameAddon = sc;
        }
        if (sameQuality != null) return sameQuality;
        return sameAddon != null ? sameAddon : list.get(0);
    }

    private void launchNextEpisode() {
        if (!hasNext() || launchingNext) return;
        final String targetId = upcomingVideoId();
        final int targetIndex = nextEpisodeIndex();
        final String nextLabel = (targetIndex >= 0 && episodeLabels != null && targetIndex < episodeLabels.length)
            ? episodeLabels[targetIndex] : "";
        switchToEpisode(targetId, nextLabel);
    }

    private void saveCurrentPosition() {
        if (libraryStore == null || !libraryStore.getRememberProgress() || player == null || videoId == null) return;
        long pos = Math.max(0L, player.getCurrentPosition());
        long rawDur = player.getDuration();
        long dur = rawDur > 0L ? rawDur : 0L;
        if (videoId.equals(creditsSkippedFor) || (dur > 0L && pos >= (long) (dur * WATCHED_FRACTION))) {
            if (!libraryStore.isWatched(videoId)) libraryStore.setWatched(videoId, true);
            libraryStore.removeProgress(videoId);
            queueNextUp();
            return;
        }
        libraryStore.saveProgress(buildProgressItem(pos, dur));
    }

    /** After an episode finishes, Continue Watching offers the one that follows. */
    private void queueNextUp() {
        int i = nextEpisodeIndex();
        if (!"series".equals(mediaType) || i < 0 || libraryStore.isWatched(episodeIds[i])
                || (episodeUnaired != null && i < episodeUnaired.length && episodeUnaired[i])) return;
        LibraryStore.ProgressItem next = buildProgressItem(0L, 0L);
        next.videoId = episodeIds[i];
        next.episodeLabel = episodeLabels != null && i < episodeLabels.length ? episodeLabels[i] : "";
        libraryStore.saveNextUp(next);
    }

    // ---- Skip intro / recap / outro ----
    private void loadSkipSegments() {
        if (videoId == null || videoId.equals(skipLoadedFor) || !libraryStore.getSkipIntro()) return;
        final SkipSegments.Target target = SkipSegments.target(videoId, mediaType, imdbId);
        skipLoadedFor = videoId;
        if (target == null || skipExecutor.isShutdown()) return;
        final String id = videoId;
        final long duration = player != null ? player.getDuration() : 0L;
        skipExecutor.execute(() -> {
            List<SkipSegments.Segment> found = Collections.emptyList();
            try {
                if (target.imdb != null) {
                    JSONObject res = skipJson(SkipSegments.introDbUrl(target));
                    found = SkipSegments.parseIntroDb(res);
                } else {
                    String malId = "mal".equals(target.animeSite) ? target.animeId : malIdOfKitsu(target.animeId);
                    if (malId != null) {
                        found = SkipSegments.parseAniSkip(
                            skipJson(SkipSegments.aniSkipUrl(malId, target.episode, duration)));
                    }
                }
            } catch (Throwable ignored) {
                // No timings is normal; the button just stays hidden
            }
            final List<SkipSegments.Segment> result = found;
            main.post(() -> {
                if (isFinishing() || isDestroyed() || !id.equals(videoId)) return;
                skipSegments = result;
                syncSkipTicker();
            });
        });
    }

    private JSONObject skipJson(String url) throws org.json.JSONException {
        StremioClient.Result<String> res = client.fetchRawJsonUrl(url);
        return res.data != null ? new JSONObject(res.data) : null;
    }

    private String malIdOfKitsu(String kitsuId) throws org.json.JSONException {
        JSONObject res = skipJson("https://kitsu.io/api/edge/anime/" + kitsuId + "/mappings");
        org.json.JSONArray data = res != null ? res.optJSONArray("data") : null;
        for (int i = 0; data != null && i < data.length(); i++) {
            JSONObject attrs = data.getJSONObject(i).optJSONObject("attributes");
            if (attrs != null && "myanimelist/anime".equals(attrs.optString("externalSite"))) {
                return attrs.optString("externalId");
            }
        }
        return null;
    }

    private void clearSkipSegments() {
        skipSegments = Collections.emptyList();
        skipLoadedFor = null;
        offeredSkip = null;
        main.removeCallbacks(skipTick);
        if (skipBtn != null) skipBtn.setVisibility(View.GONE);
    }

    private void syncSkipTicker() {
        main.removeCallbacks(skipTick);
        if (!skipSegments.isEmpty()) main.post(skipTick);
    }

    private void updateSkipButton() {
        if (skipBtn == null || player == null) return;
        long duration = Math.max(0L, player.getDuration());
        offeredSkip = inPip || screenLocked || isDrawerOpen() || errorShowing
                || (nextBanner != null && nextBanner.getVisibility() == View.VISIBLE)
            ? null : SkipSegments.at(skipSegments, player.getCurrentPosition(), duration);
        if (offeredSkip == null) {
            skipBtn.setVisibility(View.GONE);
            return;
        }
        boolean toNext = skipsToNextEpisode(offeredSkip, duration);
        skipBtn.setText(toNext ? "Next episode" : "Skip " + offeredSkip.label);
        skipBtn.setVisibility(View.VISIBLE);
    }

    /** An outro that lasts until the end leads straight to the next episode. */
    private boolean skipsToNextEpisode(SkipSegments.Segment s, long duration) {
        return "outro".equals(s.label) && hasNext() && (s.endMs < 0 || s.endMs >= duration - 15_000L);
    }

    private void skipNow() {
        if (player == null || offeredSkip == null) return;
        long duration = Math.max(0L, player.getDuration());
        SkipSegments.Segment s = offeredSkip;
        skipBtn.setVisibility(View.GONE);
        if (skipsToNextEpisode(s, duration)) {
            if (videoId != null) {
                creditsSkippedFor = videoId;
                libraryStore.setWatched(videoId, true);
            }
            launchNextEpisode();
        } else {
            long end = s.endMs < 0 ? duration : s.endMs;
            if (end > 0) player.seekTo(duration > 0 ? Math.min(end, duration) : end);
        }
    }

    private LibraryStore.ProgressItem buildProgressItem(long pos, long dur) {
        LibraryStore.ProgressItem p = new LibraryStore.ProgressItem();
        p.metaId = metaId != null ? metaId : videoId;
        p.videoId = videoId;
        p.type = mediaType != null ? mediaType : "movie";
        p.name = title != null ? title : "";
        p.poster = poster != null ? poster : "";
        p.episodeLabel = episodeLabel != null ? episodeLabel : "";
        p.positionMs = Math.max(0L, pos);
        p.durationMs = Math.max(0L, dur);
        return p;
    }

    private GradientDrawable pillBg(int color, int radiusDp) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(dp(radiusDp));
        return d;
    }

    private GradientDrawable roundedStrokeBg(int fillColor, int strokeColor, int radiusDp) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(fillColor);
        d.setCornerRadius(dp(radiusDp));
        d.setStroke(Math.max(1, dp(1)), strokeColor);
        return d;
    }

    private GradientDrawable drawerBg() {
        GradientDrawable d = new GradientDrawable();
        d.setColor(NUVIO_DRAWER_BG);
        d.setStroke(Math.max(1, dp(1)), NUVIO_DRAWER_BORDER);
        return d;
    }

    private void safeExec(Runnable task) {
        if (task == null || isFinishing() || isDestroyed() || executor.isShutdown()) return;
        try {
            executor.execute(task);
        } catch (Throwable ignored) {}
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    @Override
    @SuppressWarnings("deprecation")
    public void onBackPressed() {
        if (isDrawerOpen()) {
            closeDrawer();
            return;
        }
        super.onBackPressed();
    }

    @android.annotation.SuppressLint("UnspecifiedRegisterReceiverFlag")
    private void registerPipButton() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return;
        try {
            android.content.IntentFilter filter = new android.content.IntentFilter(PIP_TOGGLE);
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                registerReceiver(pipReceiver, filter, Context.RECEIVER_NOT_EXPORTED);
            } else {
                registerReceiver(pipReceiver, filter);
            }
            pipReceiverOn = true;
        } catch (Throwable ignored) {}
    }

    /** The play/pause button shown inside the small window. */
    private android.app.RemoteAction pipToggleAction() {
        boolean playing = player.getPlayWhenReady() && player.getPlaybackState() != Player.STATE_ENDED;
        String name = playing ? "Pause" : "Play";
        android.app.PendingIntent tap = android.app.PendingIntent.getBroadcast(this, 0,
            new Intent(PIP_TOGGLE).setPackage(getPackageName()),
            android.app.PendingIntent.FLAG_IMMUTABLE | android.app.PendingIntent.FLAG_UPDATE_CURRENT);
        return new android.app.RemoteAction(
            android.graphics.drawable.Icon.createWithResource(this,
                playing ? android.R.drawable.ic_media_pause : android.R.drawable.ic_media_play),
            name, name, tap);
    }

    private boolean canUsePip() {
        return Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && !leavingForExternal && player != null
            && getPackageManager().hasSystemFeature(android.content.pm.PackageManager.FEATURE_PICTURE_IN_PICTURE);
    }

    private boolean isWatching() {
        int state = player.getPlaybackState();
        return player.getPlayWhenReady() && (state == Player.STATE_READY || state == Player.STATE_BUFFERING);
    }

    private android.app.PictureInPictureParams pipParams() {
        android.app.PictureInPictureParams.Builder b = new android.app.PictureInPictureParams.Builder();
        if (videoW > 0 && videoH > 0) {
            // Android rejects windows narrower or wider than 1:2.39
            float ratio = Math.max(0.42f, Math.min(2.38f, videoW * videoPixelRatio / videoH));
            b.setAspectRatio(new android.util.Rational(Math.round(ratio * 1000f), 1000));
        }
        if (pipReceiverOn) b.setActions(Collections.singletonList(pipToggleAction()));
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) b.setAutoEnterEnabled(!leavingForExternal && isWatching());
        return b.build();
    }

    /** Keeps the window shape current; on Android 12+ this also arms the swipe-home gesture. */
    private void updatePipParams() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O || player == null || isFinishing()) return;
        try {
            setPictureInPictureParams(pipParams());
        } catch (Throwable ignored) {}
    }

    @Override
    protected void onUserLeaveHint() {
        super.onUserLeaveHint();
        if (!canUsePip() || !isWatching()) return;
        try {
            enterPictureInPictureMode(pipParams());
        } catch (Throwable ignored) {
            // Turned off for YouTube in Android settings: playback simply pauses
        }
    }

    @Override
    public void onPictureInPictureModeChanged(boolean active, android.content.res.Configuration config) {
        super.onPictureInPictureModeChanged(active, config);
        inPip = active;
        if (active) {
            closeDrawer();
            setControlsVisible(false);
            hideNextBanner();
            main.removeCallbacks(nextCountdownTick);
            if (startOverBtn != null) startOverBtn.setVisibility(View.GONE);
            if (skipBtn != null) skipBtn.setVisibility(View.GONE);
            if (unlockBtn != null) unlockBtn.setVisibility(View.GONE);
            if (gestureHud != null) gestureHud.setVisibility(View.GONE);
            if (errorOverlay != null) errorOverlay.setVisibility(View.GONE);
            if (subtitleText != null) subtitleText.setTextSize(TypedValue.COMPLEX_UNIT_SP, 9f);
            positionSubtitles();
        } else {
            applySubtitleStyle();
            if (errorShowing && errorOverlay != null) errorOverlay.setVisibility(View.VISIBLE);
            else if (!screenLocked) setControlsVisible(true);
            else if (unlockBtn != null) unlockBtn.setVisibility(View.VISIBLE);
            // Closing the small window leaves the activity stopped; expanding it resumes
            if (stopped) finish();
            else pipExitPending = true;
        }
    }

    @Override
    protected void onStart() {
        super.onStart();
        stopped = false;
    }

    @Override
    protected void onStop() {
        super.onStop();
        stopped = true;
        saveCurrentPosition();
        main.removeCallbacks(uiTick);
        main.removeCallbacks(progressSaver);
        main.removeCallbacks(nextCountdownTick);
        inForeground = false;
        if (player != null) player.pause();
        if (pipExitPending) finish();
    }

    @Override
    protected void onResume() {
        super.onResume();
        inForeground = true;
        pipExitPending = false;
        leavingForExternal = false;
        updatePipParams();
        applyImmersiveMode();
        syncUiTicker();
        syncProgressSaver();
        syncNextCountdown();
    }

    @Override
    protected void onPause() {
        super.onPause();
        // In the small window the video is still on screen, so keep it going
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N && isInPictureInPictureMode()) {
            saveCurrentPosition();
            return;
        }
        inForeground = false;
        saveCurrentPosition();
        main.removeCallbacks(uiTick);
        main.removeCallbacks(progressSaver);
        main.removeCallbacks(nextCountdownTick);
        clearPendingCues();
        if (player != null) player.pause();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        main.removeCallbacks(uiTick);
        main.removeCallbacks(progressSaver);
        main.removeCallbacks(nextCountdownTick);
        main.removeCallbacks(hideControlsRunnable);
        main.removeCallbacks(hideHudRunnable);
        main.removeCallbacks(hideUnlockRunnable);
        main.removeCallbacks(hideStartOverRunnable);
        clearPendingCues();
        try {
            new File(getCacheDir(), "tubestream_sub_shifted.srt").delete();
            new File(getCacheDir(), "tubestream_sub_shifted.vtt").delete();
        } catch (Throwable ignored) {}
        saveCurrentPosition();
        if (pipReceiverOn) {
            pipReceiverOn = false;
            try { unregisterReceiver(pipReceiver); } catch (Throwable ignored) {}
        }
        main.removeCallbacks(skipTick);
        skipExecutor.shutdownNow();
        executor.shutdownNow();
        if (loudness != null) { loudness.release(); loudness = null; }
        if (current != null && current.get() == this) {
            HostUiBridge.clearActiveSession();
            current = null;
        }
        if (player != null) { player.release(); player = null; }
    }
}
