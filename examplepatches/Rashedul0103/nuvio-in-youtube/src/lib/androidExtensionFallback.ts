export function buildHostReusePlayerSource(pkg: string): string {
  return `package ${pkg}.extension.stremio;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.media.AudioManager;
import android.media.MediaPlayer;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.GestureDetector;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.MediaController;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.VideoView;

import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * ULTRA-LIGHTWEIGHT Host-Reuse / VideoView Fallback Player (0 KB Media3 AARs bundled).
 * Always provides an "Open in external player" (VLC / MX Player / mpv) handoff inside Settings
 * and on playback errors so MKV/AC3/DTS streams never trap the user.
 */
public final class YouTubeStyledPlayerActivity extends Activity implements HostUiBridge.HostActionHandler {
    private static final float[] SPEEDS = {0.5f, 0.75f, 1.0f, 1.25f, 1.5f, 2.0f};
    private static final String[] SUB_SIZES = {"Small", "Normal", "Large"};

    private final Handler main = new Handler(Looper.getMainLooper());
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private StremioClient client;

    private VideoView fallbackVideoView;
    private MediaPlayer activeMediaPlayer;
    private MediaController mediaController;
    private AudioManager audioManager;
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

    private boolean captionsActive = false;
    private boolean fullscreenLocked = true;
    private boolean screenLocked = false;
    private boolean nextBannerDismissed = false;
    private int nextCountdownSec = 8;
    private int subtitleSizeIdx = 1;

    private float gestureStartY = 0f;
    private float gestureStartBrightness = 0.5f;
    private int gestureStartVolume = 0;
    private boolean gestureVerticalActive = false;
    private boolean gestureRightSide = false;

    private View ccButtonView;
    private LinearLayout topBar;
    private Button unlockBtn;
    private TextView gestureHud;
    private LinearLayout nextBanner;
    private TextView nextBannerText;

    private final Runnable hideHudRunnable = () -> {
        if (gestureHud != null) gestureHud.setVisibility(View.GONE);
    };

    private final Runnable hideUnlockRunnable = () -> {
        if (unlockBtn != null && screenLocked) unlockBtn.setVisibility(View.GONE);
    };

    private final Runnable progressSaver = new Runnable() {
        @Override
        public void run() {
            saveCurrentPosition();
            main.postDelayed(this, 5000L);
        }
    };

    private final Runnable nextCountdownTick = new Runnable() {
        @Override
        public void run() {
            if (nextVideoId == null || nextVideoId.isEmpty() || nextBannerDismissed || !libraryStore.getAutoplayNext()) {
                hideNextBanner();
                return;
            }
            if (fallbackVideoView != null && fallbackVideoView.isPlaying()) {
                int dur = fallbackVideoView.getDuration();
                int pos = fallbackVideoView.getCurrentPosition();
                int remaining = dur - pos;
                if (dur > 30_000 && remaining > 0 && remaining <= 20_000) {
                    if (nextBanner != null && nextBanner.getVisibility() != View.VISIBLE) {
                        nextCountdownSec = 8;
                        nextBanner.setVisibility(View.VISIBLE);
                    }
                    if (nextBannerText != null) {
                        nextBannerText.setText("Up next in " + nextCountdownSec + "s");
                    }
                    if (nextCountdownSec <= 0) {
                        hideNextBanner();
                        onNextEpisodeClick(YouTubeStyledPlayerActivity.this);
                        return;
                    }
                    nextCountdownSec--;
                } else if (nextBanner != null && nextBanner.getVisibility() == View.VISIBLE) {
                    hideNextBanner();
                }
            }
            main.postDelayed(this, 1000L);
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE);

        libraryStore = new LibraryStore(this);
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

        if (streamUrl == null || (!streamUrl.startsWith("https://") && !streamUrl.startsWith("http://"))) {
            Toast.makeText(this, "Only direct HTTP/HTTPS streams are supported.", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        long resumeMs = (libraryStore.getRememberProgress() && videoId != null) ? libraryStore.getPositionMs(videoId) : 0L;

        HostUiBridge.setActiveSession(
            HostUiBridge.STREAM_ID_PREFIX + (videoId != null ? videoId : "stream"),
            streamUrl,
            this
        );

        if (HostUiBridge.tryLaunchHostPlayer(this, streamUrl, title, resumeMs)) {
            finish();
            return;
        }

        FrameLayout root = new FrameLayout(this);
        root.setBackgroundColor(Color.BLACK);

        fallbackVideoView = new VideoView(this);
        mediaController = new MediaController(this);
        mediaController.setAnchorView(fallbackVideoView);
        fallbackVideoView.setMediaController(mediaController);
        root.addView(fallbackVideoView, new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT, Gravity.CENTER
        ));

        topBar = new LinearLayout(this);
        topBar.setOrientation(LinearLayout.HORIZONTAL);
        topBar.setGravity(Gravity.CENTER_VERTICAL);
        int pad = dp(10);
        topBar.setPadding(pad, pad, pad, pad);
        rebuildOverlayBar();
        root.addView(topBar, new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.TOP
        ));

        // Transient HUD for brightness / volume vertical swipes
        gestureHud = new TextView(this);
        gestureHud.setTextColor(Color.WHITE);
        gestureHud.setTextSize(14f);
        gestureHud.setPadding(dp(16), dp(8), dp(16), dp(8));
        gestureHud.setBackground(pillBg(Color.argb(190, 12, 12, 16), 12));
        gestureHud.setVisibility(View.GONE);
        root.addView(gestureHud, new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.CENTER
        ));

        // Screen-lock floating unlock button
        unlockBtn = new Button(this);
        unlockBtn.setText("🔒 Unlock");
        unlockBtn.setAllCaps(false);
        unlockBtn.setTextSize(12f);
        unlockBtn.setTextColor(Color.WHITE);
        unlockBtn.setPadding(dp(14), 0, dp(14), 0);
        unlockBtn.setBackground(pillBg(Color.argb(210, 20, 20, 26), 16));
        unlockBtn.setVisibility(View.GONE);
        unlockBtn.setOnClickListener(v -> setScreenLocked(false));
        FrameLayout.LayoutParams ulp = new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, dp(36), Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL
        );
        ulp.setMargins(0, 0, 0, dp(24));
        root.addView(unlockBtn, ulp);

        // Next-episode countdown banner
        nextBanner = new LinearLayout(this);
        nextBanner.setOrientation(LinearLayout.HORIZONTAL);
        nextBanner.setGravity(Gravity.CENTER_VERTICAL);
        nextBanner.setPadding(dp(14), dp(8), dp(10), dp(8));
        nextBanner.setBackground(pillBg(Color.argb(225, 16, 16, 20), 12));
        nextBanner.setVisibility(View.GONE);

        nextBannerText = new TextView(this);
        nextBannerText.setTextColor(Color.WHITE);
        nextBannerText.setTextSize(12f);
        nextBanner.addView(nextBannerText);

        Button cancelNext = new Button(this);
        cancelNext.setText("Cancel");
        cancelNext.setAllCaps(false);
        cancelNext.setTextSize(11f);
        cancelNext.setTextColor(Color.LTGRAY);
        cancelNext.setBackgroundColor(Color.TRANSPARENT);
        cancelNext.setOnClickListener(v -> {
            nextBannerDismissed = true;
            hideNextBanner();
        });
        nextBanner.addView(cancelNext);

        Button playNow = new Button(this);
        playNow.setText("Play now");
        playNow.setAllCaps(false);
        playNow.setTextSize(11f);
        playNow.setTextColor(Color.WHITE);
        playNow.setBackground(pillBg(Color.rgb(225, 29, 72), 10));
        playNow.setPadding(dp(10), 0, dp(10), 0);
        playNow.setOnClickListener(v -> {
            hideNextBanner();
            onNextEpisodeClick(this);
        });
        nextBanner.addView(playNow, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, dp(30)));

        FrameLayout.LayoutParams nlp = new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.BOTTOM | Gravity.END
        );
        nlp.setMargins(0, 0, dp(16), dp(22));
        root.addView(nextBanner, nlp);

        setContentView(root);

        fallbackVideoView.setVideoURI(Uri.parse(streamUrl));
        fallbackVideoView.setOnPreparedListener(mp -> {
            activeMediaPlayer = mp;
            if (resumeMs > 5000L) fallbackVideoView.seekTo((int) resumeMs);
            fallbackVideoView.start();
        });
        fallbackVideoView.setOnCompletionListener(mp -> {
            hideNextBanner();
            if (videoId != null) {
                libraryStore.setWatched(videoId, true);
                if (libraryStore.getRememberProgress()) {
                    libraryStore.saveProgress(buildProgressItem(0L, mp.getDuration()));
                }
            }
            if (libraryStore.getAutoplayNext() && nextVideoId != null && !nextVideoId.isEmpty() && !nextBannerDismissed) {
                onNextEpisodeClick(this);
            }
        });
        fallbackVideoView.setOnErrorListener((mp, what, extra) -> {
            if (libraryStore.getAutoExternalOnError()) {
                Toast.makeText(this, "Stream failed — opening in external player...", Toast.LENGTH_SHORT).show();
                openInExternalPlayer();
                return true;
            }
            new AlertDialog.Builder(this)
                .setTitle("Codec or stream error")
                .setMessage("Android's built-in VideoView couldn't play this stream (MKV/AC3/custom headers). Open it in VLC, MX Player, or mpv?")
                .setPositiveButton("Open in external player", (d, w) -> openInExternalPlayer())
                .setNegativeButton("Close", (d, w) -> finish())
                .show();
            return true;
        });

        GestureDetector detector = new GestureDetector(this, new GestureDetector.SimpleOnGestureListener() {
            @Override
            public boolean onSingleTapConfirmed(MotionEvent e) {
                if (screenLocked && unlockBtn != null) {
                    unlockBtn.setVisibility(View.VISIBLE);
                    main.removeCallbacks(hideUnlockRunnable);
                    main.postDelayed(hideUnlockRunnable, 2600L);
                    return true;
                }
                return false;
            }

            @Override
            public boolean onDoubleTap(MotionEvent e) {
                if (screenLocked || fallbackVideoView == null) return true;
                boolean forward = e.getX() > (fallbackVideoView.getWidth() / 2f);
                int stepMs = libraryStore.getDoubleTapSeekSec() * 1000;
                int target = fallbackVideoView.getCurrentPosition() + (forward ? stepMs : -stepMs);
                fallbackVideoView.seekTo(Math.max(0, target));
                showHud((forward ? "+" : "-") + libraryStore.getDoubleTapSeekSec() + "s");
                return true;
            }
        });

        fallbackVideoView.setOnTouchListener((v, ev) -> {
            detector.onTouchEvent(ev);
            if (screenLocked) return true;
            if (ev.getActionMasked() == MotionEvent.ACTION_DOWN) {
                gestureStartY = ev.getY();
                gestureVerticalActive = false;
                gestureRightSide = ev.getX() > (v.getWidth() / 2f);
                float b = getWindow().getAttributes().screenBrightness;
                gestureStartBrightness = b < 0f ? 0.5f : b;
                gestureStartVolume = audioManager != null ? audioManager.getStreamVolume(AudioManager.STREAM_MUSIC) : 0;
            } else if (ev.getActionMasked() == MotionEvent.ACTION_MOVE) {
                float dy = gestureStartY - ev.getY();
                if (!gestureVerticalActive && Math.abs(dy) > dp(22)) {
                    gestureVerticalActive = true;
                }
                if (gestureVerticalActive && v.getHeight() > 0) {
                    float delta = dy / (v.getHeight() * 0.7f);
                    if (gestureRightSide && audioManager != null) {
                        int maxVol = Math.max(1, audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC));
                        int target = Math.max(0, Math.min(maxVol, gestureStartVolume + Math.round(delta * maxVol)));
                        audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, target, 0);
                        showHud("Volume " + Math.round((target * 100f) / maxVol) + "%");
                    } else {
                        float nextB = Math.max(0.05f, Math.min(1.0f, gestureStartBrightness + delta));
                        WindowManager.LayoutParams lp = getWindow().getAttributes();
                        lp.screenBrightness = nextB;
                        getWindow().setAttributes(lp);
                        showHud("Brightness " + Math.round(nextB * 100f) + "%");
                    }
                    return true;
                }
            }
            return false;
        });

        main.postDelayed(progressSaver, 5000L);
        main.postDelayed(nextCountdownTick, 1000L);
    }

    private void setScreenLocked(boolean locked) {
        screenLocked = locked;
        if (topBar != null) topBar.setVisibility(locked ? View.GONE : View.VISIBLE);
        if (mediaController != null) {
            mediaController.setVisibility(locked ? View.GONE : View.VISIBLE);
        }
        if (unlockBtn != null) {
            unlockBtn.setVisibility(locked ? View.VISIBLE : View.GONE);
            main.removeCallbacks(hideUnlockRunnable);
            if (locked) main.postDelayed(hideUnlockRunnable, 2200L);
        }
        Toast.makeText(this, locked ? "Controls locked" : "Controls unlocked", Toast.LENGTH_SHORT).show();
    }

    private void hideNextBanner() {
        if (nextBanner != null) nextBanner.setVisibility(View.GONE);
    }

    private void showHud(String text) {
        if (gestureHud == null) return;
        gestureHud.setText(text);
        gestureHud.setVisibility(View.VISIBLE);
        main.removeCallbacks(hideHudRunnable);
        main.postDelayed(hideHudRunnable, 900L);
    }

    private void rebuildOverlayBar() {
        if (topBar == null) return;
        topBar.removeAllViews();

        topBar.addView(HostUiBridge.createOverlayButton(
            this, HostUiBridge.ICON_BACK, "←", "Back", false, v -> finish()
        ));

        View spacer = new View(this);
        topBar.addView(spacer, new LinearLayout.LayoutParams(0, 1, 1f));

        Button lockBtn = new Button(this);
        lockBtn.setText("Lock");
        lockBtn.setAllCaps(false);
        lockBtn.setTextSize(11f);
        lockBtn.setTextColor(Color.WHITE);
        lockBtn.setBackground(pillBg(Color.argb(140, 20, 20, 26), 10));
        lockBtn.setPadding(dp(10), 0, dp(10), 0);
        lockBtn.setOnClickListener(v -> setScreenLocked(true));
        LinearLayout.LayoutParams lLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, dp(32));
        lLp.setMargins(0, 0, dp(4), 0);
        topBar.addView(lockBtn, lLp);

        ccButtonView = HostUiBridge.createOverlayButton(
            this, HostUiBridge.ICON_CAPTION, "CC", "Captions / Subtitles", captionsActive,
            v -> onCaptionButtonClick(this)
        );
        topBar.addView(ccButtonView);

        topBar.addView(HostUiBridge.createOverlayButton(
            this, HostUiBridge.ICON_SETTINGS, "⚙", "Settings (Audio, Speed & External Player)", false,
            v -> onSettingsButtonClick(this)
        ));

        if (nextVideoId != null && !nextVideoId.isEmpty()) {
            topBar.addView(HostUiBridge.createOverlayButton(
                this, HostUiBridge.ICON_NEXT, "Next", "Next episode", false,
                v -> onNextEpisodeClick(this)
            ));
        }

        topBar.addView(HostUiBridge.createOverlayButton(
            this,
            fullscreenLocked ? HostUiBridge.ICON_FULLSCREEN_EXIT : HostUiBridge.ICON_FULLSCREEN_ENTER,
            "FS", "Toggle orientation", false,
            v -> {
                fullscreenLocked = !fullscreenLocked;
                setRequestedOrientation(fullscreenLocked
                    ? ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
                    : ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED);
                rebuildOverlayBar();
            }
        ));
    }

    private void openInExternalPlayer() {
        if (streamUrl == null || (!streamUrl.startsWith("https://") && !streamUrl.startsWith("http://"))) return;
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
            startActivity(Intent.createChooser(intent, "Open stream in player"));
        } catch (Throwable t) {
            Toast.makeText(this, "No external video player installed.", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onCaptionButtonClick(Context context) {
        Toast.makeText(context, "Loading addon subtitles...", Toast.LENGTH_SHORT).show();
        executor.execute(() -> {
            List<StremioClient.SubtitleCandidate> found = new ArrayList<>();
            for (String url : addonStore.getManifestUrls()) {
                if (!addonStore.isEnabled(url)) continue;
                StremioClient.Result<JSONObject> mRes = client.fetchManifest(url);
                String subType = mediaType != null ? mediaType : "movie";
                if (mRes.data == null || !StremioClient.supportsResource(mRes.data, "subtitles", subType, videoId)) continue;
                String addonName = mRes.data.optString("name", "Subtitle addon");
                StremioClient.Result<List<StremioClient.SubtitleCandidate>> sRes =
                    client.fetchSubtitles(url, addonName, mediaType != null ? mediaType : "movie", videoId);
                if (sRes.data != null) found.addAll(sRes.data);
            }
            main.post(() -> {
                List<CharSequence> labels = new ArrayList<>();
                labels.add("Off");
                labels.add("Text size: " + SUB_SIZES[subtitleSizeIdx]);
                for (StremioClient.SubtitleCandidate sc : found) labels.add(sc.lang + " · " + sc.addonName);
                new AlertDialog.Builder(context)
                    .setTitle("Captions (Stremio Addons)")
                    .setItems(labels.toArray(new CharSequence[0]), (d, idx) -> {
                        if (idx == 0) {
                            captionsActive = false;
                            Toast.makeText(context, "Captions off", Toast.LENGTH_SHORT).show();
                        } else if (idx == 1) {
                            subtitleSizeIdx = (subtitleSizeIdx + 1) % SUB_SIZES.length;
                            Toast.makeText(context, "Subtitle size: " + SUB_SIZES[subtitleSizeIdx], Toast.LENGTH_SHORT).show();
                        } else {
                            captionsActive = true;
                            StremioClient.SubtitleCandidate sub = found.get(idx - 2);
                            try {
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P && activeMediaPlayer != null) {
                                    if (sub.url.toLowerCase().contains(".vtt")) {
                                        activeMediaPlayer.addTimedTextSource(sub.url, MediaPlayer.MEDIA_MIMETYPE_TEXT_SUBRIP);
                                    }
                                }
                            } catch (Throwable ignored) {}
                            Toast.makeText(context, "Caption selected: " + sub.lang, Toast.LENGTH_SHORT).show();
                        }
                        rebuildOverlayBar();
                    })
                    .show();
            });
        });
    }

    @Override
    public void onSettingsButtonClick(Context context) {
        CharSequence[] options = {"Playback speed", "Audio tracks", "Open in external player"};
        new AlertDialog.Builder(context)
            .setTitle("Player settings")
            .setItems(options, (d, which) -> {
                if (which == 0) openSpeedDialog(context);
                else if (which == 1) openAudioDialog(context);
                else openInExternalPlayer();
            })
            .show();
    }

    private void openSpeedDialog(Context context) {
        CharSequence[] labels = new CharSequence[SPEEDS.length];
        for (int i = 0; i < SPEEDS.length; i++) labels[i] = SPEEDS[i] + "×";
        new AlertDialog.Builder(context)
            .setTitle("Playback speed")
            .setItems(labels, (d, idx) -> {
                try {
                    if (activeMediaPlayer != null) {
                        activeMediaPlayer.setPlaybackParams(
                            activeMediaPlayer.getPlaybackParams().setSpeed(SPEEDS[idx])
                        );
                    }
                } catch (Throwable ignored) {
                    Toast.makeText(context, "Speed control not supported on this stream.", Toast.LENGTH_SHORT).show();
                }
            })
            .show();
    }

    private void openAudioDialog(Context context) {
        if (activeMediaPlayer == null) return;
        try {
            MediaPlayer.TrackInfo[] tracks = activeMediaPlayer.getTrackInfo();
            List<Integer> audioIndices = new ArrayList<>();
            List<CharSequence> labels = new ArrayList<>();
            for (int i = 0; i < tracks.length; i++) {
                if (tracks[i].getTrackType() == MediaPlayer.TrackInfo.MEDIA_TRACK_TYPE_AUDIO) {
                    audioIndices.add(i);
                    String lang = tracks[i].getLanguage();
                    labels.add((lang != null && !lang.isEmpty() ? lang.toUpperCase() : "Track " + audioIndices.size()));
                }
            }
            if (labels.isEmpty()) {
                Toast.makeText(context, "Single audio track active.", Toast.LENGTH_SHORT).show();
                return;
            }
            new AlertDialog.Builder(context)
                .setTitle("Audio tracks")
                .setItems(labels.toArray(new CharSequence[0]), (d, idx) -> activeMediaPlayer.selectTrack(audioIndices.get(idx)))
                .show();
        } catch (Throwable t) {
            Toast.makeText(context, "Try opening in VLC/MX for multi-audio.", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onNextEpisodeClick(Context context) {
        if (nextVideoId == null || nextVideoId.isEmpty()) return;
        Toast.makeText(context, "Loading next episode streams...", Toast.LENGTH_SHORT).show();
        final String targetId = nextVideoId;
        executor.execute(() -> {
            List<StremioClient.StreamCandidate> candidates = new ArrayList<>();
            for (String url : addonStore.getManifestUrls()) {
                if (!addonStore.isEnabled(url)) continue;
                StremioClient.Result<JSONObject> mRes = client.fetchManifest(url);
                if (mRes.data == null || !StremioClient.supportsResource(mRes.data, "stream", "series", targetId)) continue;
                String addonName = mRes.data.optString("name", "Addon");
                StremioClient.Result<StremioClient.StreamBatch> res =
                    client.fetchHttpStreams(url, addonName, "series", targetId);
                if (res.data != null) candidates.addAll(res.data.httpStreams);
            }
            main.post(() -> {
                if (candidates.isEmpty()) {
                    Toast.makeText(context, "No HTTP streams found for next episode.", Toast.LENGTH_SHORT).show();
                    return;
                }
                saveCurrentPosition();
                videoId = targetId;
                nextVideoId = null;
                nextBannerDismissed = false;
                streamUrl = candidates.get(0).url;
                proxyHeadersJson = candidates.get(0).proxyHeadersJson;
                if (fallbackVideoView != null) {
                    fallbackVideoView.setVideoURI(Uri.parse(streamUrl));
                    fallbackVideoView.start();
                }
                rebuildOverlayBar();
            });
        });
    }

    private void saveCurrentPosition() {
        if (!libraryStore.getRememberProgress() || fallbackVideoView == null || videoId == null) return;
        try {
            long pos = fallbackVideoView.getCurrentPosition();
            long dur = fallbackVideoView.getDuration();
            if (dur > 0) libraryStore.saveProgress(buildProgressItem(pos, dur));
        } catch (Throwable ignored) {}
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

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    @Override
    protected void onPause() {
        super.onPause();
        saveCurrentPosition();
        if (fallbackVideoView != null && fallbackVideoView.isPlaying()) fallbackVideoView.pause();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        main.removeCallbacks(progressSaver);
        main.removeCallbacks(nextCountdownTick);
        main.removeCallbacks(hideHudRunnable);
        main.removeCallbacks(hideUnlockRunnable);
        executor.shutdownNow();
        HostUiBridge.clearActiveSession();
        if (fallbackVideoView != null) {
            fallbackVideoView.stopPlayback();
            fallbackVideoView = null;
        }
        activeMediaPlayer = null;
    }
}
`;
}
