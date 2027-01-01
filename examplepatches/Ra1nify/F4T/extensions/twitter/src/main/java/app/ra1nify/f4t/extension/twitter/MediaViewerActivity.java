package app.ra1nify.f4t.extension.twitter;

import android.animation.Animator;
import android.animation.ValueAnimator;
import android.app.Activity;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.Matrix;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.view.GestureDetector;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.ScaleGestureDetector;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.animation.DecelerateInterpolator;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.VideoView;

import java.util.ArrayList;
import java.util.Locale;
import app.ra1nify.f4t.extension.twitter.backend.BackendTypes;
import app.ra1nify.f4t.extension.twitter.backend.HarpyBackend;

/** Full-screen media viewer for images and video. */
public final class MediaViewerActivity extends Activity {

    private ArrayList<String> urls = new ArrayList<>();
    private int index;
    private ZoomableImageView imageView;
    private VideoView videoView;
    private VideoPlayerOverlay videoOverlay;
    private View topBar;
    private LinearLayout bottomBar;
    private TextView captionView;
    private TextView showButton;
    private ImageView retweetBtn;
    private ImageView likeBtn;
    private ImageView downloadBtn;
    private FrameLayout root;
    private HarpyTheme theme;
    private String tweetText = "";
    private long tweetId;
    private boolean retweeted;
    private boolean liked;
    private boolean fromMedia;
    private boolean wasPlaying;
    private ArrayList<String> mediaKinds = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        BackendInstaller.bootstrap(getApplicationContext());
        ArrayList<String> extra = getIntent().getStringArrayListExtra("urls");
        if (extra != null) urls = extra;
        ArrayList<String> extraKinds = getIntent().getStringArrayListExtra("mediaKinds");
        if (extraKinds != null) mediaKinds = extraKinds;
        index = getIntent().getIntExtra("index", 0);
        if (index < 0 || index >= urls.size()) index = 0;
        tweetText = getIntent().getStringExtra("tweetText");
        if (tweetText == null) tweetText = "";
        tweetId = getIntent().getLongExtra("tweetId", 0);
        retweeted = getIntent().getBooleanExtra("retweeted", false);
        liked = getIntent().getBooleanExtra("liked", false);
        fromMedia = getIntent().getBooleanExtra("fromMedia", false);
        theme = HarpyActivity.currentTheme();
        if (theme == null) theme = HarpyTheme.predefined(0);

        if (getWindow() != null) {
            getWindow().setStatusBarColor(Color.TRANSPARENT);
            getWindow().getDecorView().setSystemUiVisibility(
                    getWindow().getDecorView().getSystemUiVisibility()
                            & ~View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);
        }

        root = new FrameLayout(this);
        root.setBackgroundColor(0xFF000000);
        root.setAlpha(0f);

        imageView = new ZoomableImageView(this);
        imageView.setListener(new ZoomableImageView.Listener() {
            @Override
            public boolean onNextPage() {
                return movePage(1);
            }

            @Override
            public boolean onPreviousPage() {
                return movePage(-1);
            }

            @Override
            public void onDismissRequest() {
                finish();
            }
        });
        videoView = new VideoView(this);
        videoView.setVisibility(View.GONE);
        root.addView(imageView, new FrameLayout.LayoutParams(-1, -1));
        FrameLayout.LayoutParams videoParams = new FrameLayout.LayoutParams(-1, -1);
        videoParams.gravity = Gravity.CENTER;
        root.addView(videoView, videoParams);

        videoOverlay = new VideoPlayerOverlay(this, videoView, theme,
                resourceDimen("navigation_bar_height"));
        videoOverlay.setPageListener(new VideoPlayerOverlay.PageListener() {
            @Override
            public boolean onPage(int delta) {
                return movePage(delta);
            }
        });
        videoOverlay.setChromeListener(new VideoPlayerOverlay.ChromeListener() {
            @Override
            public void onChromeVisibilityChanged(boolean visible) {
                if (bottomBar == null || videoView.getVisibility() != View.VISIBLE) return;
                float targetY = visible ? -dp(84) : 0f;
                bottomBar.animate().translationY(targetY).setDuration(250L).start();
            }
        });
        videoOverlay.setGifImageListener(new VideoPlayerOverlay.GifImageListener() {
            @Override
            public void onGifImageDetected(final String localPath) {
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        if (isFinishing() || isDestroyed() || localPath == null) return;
                        videoView.stopPlayback();
                        videoView.setVisibility(View.GONE);
                        videoView.setKeepScreenOn(false);
                        videoOverlay.hide();
                        imageView.setVisibility(View.VISIBLE);
                        imageView.setTranslationX(0f);
                        imageView.setTranslationY(0f);
                        MediaResolver.loadAnimatedGif(
                                android.net.Uri.fromFile(new java.io.File(localPath)).toString(),
                                imageView);
                        updateBottomBar(false);
                    }
                });
            }
        });
        videoOverlay.setPipListener(new VideoPlayerOverlay.PipListener() {
            @Override
            public void onPipRequested() {
                enterPipIfSupported();
            }
        });
        videoOverlay.hide();
        root.addView(videoOverlay.getView(), new FrameLayout.LayoutParams(-1, -1));

        bottomBar = buildBottomBar();
        bottomBar.setAlpha(0f);
        root.addView(bottomBar, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.WRAP_CONTENT, Gravity.BOTTOM));

        topBar = buildTopBar();
        topBar.setAlpha(0f);
        root.addView(topBar, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.WRAP_CONTENT, Gravity.TOP));

        setContentView(root);
        showCurrent();
        startChromeEntrance(0);
    }

    private void showCurrent() {
        if (urls.isEmpty()) {
            finish();
            return;
        }
        String url = urls.get(index);
        if (url == null) {
            finish();
            return;
        }
        String explicitKind = (index >= 0 && index < mediaKinds.size())
                ? mediaKinds.get(index) : "";
        MediaResolver.ViewerRoute route = MediaResolver.routeForViewer(url, explicitKind);
        if (route == MediaResolver.ViewerRoute.VIDEO
                || route == MediaResolver.ViewerRoute.GIF_VIDEO) {
            imageView.setVisibility(View.GONE);
            videoView.setVisibility(View.VISIBLE);
            android.content.SharedPreferences prefs =
                    getSharedPreferences("f4t_harpy", MODE_PRIVATE);
            boolean isGif = route == MediaResolver.ViewerRoute.GIF_VIDEO;
            int autoplayMode = prefs.getBoolean("dataSaver", false) ? 2 : (isGif
                    ? prefs.getInt("autoplayGifsMode", 1)
                    : prefs.getInt("autoplayVideosMode", 2));
            // Auto-play GIFs in fullscreen viewer.
            boolean autoPlay = isGif || autoplayMode == 0 || (autoplayMode == 1 && isOnWifi());
            boolean muted = isGif || prefs.getBoolean("startVideoMuted", false);
            videoOverlay.show();
            videoOverlay.bind(url, muted, autoPlay, isGif);
            videoOverlay.setQualityUrls(isGif ? null : TweetModel.variantsForUrl(url));
            updateBottomBar(!isGif);
        } else {
            videoView.stopPlayback();
            videoView.setVisibility(View.GONE);
            videoView.setKeepScreenOn(false);
            videoOverlay.hide();
            imageView.setVisibility(View.VISIBLE);
            imageView.setTranslationX(0f);
            imageView.setTranslationY(0f);
            if (route == MediaResolver.ViewerRoute.GIF_IMAGE) {
                MediaResolver.loadAnimatedGif(url, imageView);
            } else {
                ImageLoader.loadFull(url, imageView);
            }
            updateBottomBar(false);
        }
    }

    private boolean isInPipModeCompat() {
        if (android.os.Build.VERSION.SDK_INT >= 24) {
            try {
                return isInPictureInPictureMode();
            } catch (Throwable ignored) {
            }
        }
        return false;
    }

    private void enterPipIfSupported() {
        if (android.os.Build.VERSION.SDK_INT < 26) return;
        if (videoView == null || videoView.getVisibility() != View.VISIBLE) return;
        if (videoOverlay == null) return;
        try {
            android.app.PictureInPictureParams.Builder builder =
                    new android.app.PictureInPictureParams.Builder();
            int vw = videoView.getWidth();
            int vh = videoView.getHeight();
            if (vw > 0 && vh > 0) {
                float ratio = (float) vw / (float) vh;
                if (ratio < 0.42f) ratio = 0.42f;
                if (ratio > 2.38f) ratio = 2.38f;
                builder.setAspectRatio(new android.util.Rational(
                        Math.round(ratio * 100f), 100));
            }
            enterPictureInPictureMode(builder.build());
        } catch (Throwable ignored) {
        }
    }

    @Override
    protected void onUserLeaveHint() {
        super.onUserLeaveHint();
        if (android.os.Build.VERSION.SDK_INT >= 26
                && videoView != null && videoView.getVisibility() == View.VISIBLE
                && videoOverlay != null && videoOverlay.isPlaying()) {
            enterPipIfSupported();
        }
    }

    @Override
    public void onPictureInPictureModeChanged(
            boolean isInPictureInPictureMode,
            android.content.res.Configuration newConfig) {
        super.onPictureInPictureModeChanged(isInPictureInPictureMode, newConfig);
        if (topBar != null) {
            topBar.setVisibility(isInPictureInPictureMode ? View.GONE : View.VISIBLE);
        }
        if (bottomBar != null) {
            bottomBar.setVisibility(isInPictureInPictureMode ? View.GONE : View.VISIBLE);
        }
        if (videoOverlay != null) {
            videoOverlay.setPipMode(isInPictureInPictureMode);
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (isInPipModeCompat()) return;
        wasPlaying = videoView != null && videoView.getVisibility() == View.VISIBLE;
        if (videoOverlay != null) videoOverlay.pausePlayback();
    }

    @Override
    protected void onStop() {
        super.onStop();
        if (isInPipModeCompat() && videoOverlay != null) {
            videoOverlay.pausePlayback();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (wasPlaying && videoView != null && videoView.getVisibility() == View.VISIBLE
                && videoOverlay != null) {
            videoOverlay.resumePlayback();
        }
        wasPlaying = false;
    }

    @Override
    protected void onDestroy() {
        HarpyOverlays.dismissAll(this, true);
        if (videoOverlay != null) videoOverlay.destroy();
        if (videoView != null) {
            try {
                videoView.stopPlayback();
            } catch (Throwable ignored) {
            }
        }
        super.onDestroy();
    }

    private LinearLayout buildBottomBar() {
        LinearLayout bar = new LinearLayout(this);
        bar.setOrientation(LinearLayout.VERTICAL);
        GradientDrawable background = new GradientDrawable(
                GradientDrawable.Orientation.BOTTOM_TOP,
                new int[]{0xDD000000, 0x00000000});
        bar.setBackground(background);
        bar.setPadding(dp(16), dp(24), dp(8), dp(8));

        captionView = new TextView(this);
        captionView.setText(tweetText);
        captionView.setTextColor(Color.WHITE);
        captionView.setTextSize(16);
        captionView.setTypeface(Fonts.comfortaaLight(this));
        captionView.setMaxLines(2);
        captionView.setEllipsize(android.text.TextUtils.TruncateAt.END);
        captionView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openHostTweet();
            }
        });
        LinearLayout.LayoutParams captionParams =
                new LinearLayout.LayoutParams(-1, -2);
        captionParams.rightMargin = dp(8);
        captionParams.bottomMargin = dp(6);
        bar.addView(captionView, captionParams);

        LinearLayout actionsRow = new LinearLayout(this);
        actionsRow.setOrientation(LinearLayout.HORIZONTAL);
        actionsRow.setGravity(Gravity.CENTER_VERTICAL);

        showButton = new TextView(this);
        showButton.setText(HarpyI18n.t("media.show", "show"));
        showButton.setTextColor(Color.WHITE);
        showButton.setTextSize(15);
        showButton.setTypeface(Fonts.comfortaa(this, false));
        showButton.setGravity(Gravity.CENTER);
        showButton.setPadding(dp(4), dp(8), dp(12), dp(8));
        showButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openHostTweet();
            }
        });
        HarpyA11y.button(showButton, HarpyI18n.t("media.show", "show"));
        actionsRow.addView(showButton, new LinearLayout.LayoutParams(-2, -2));

        retweetBtn = HarpyIcons.create(this, HarpyIcons.Icon.REPEAT, dp(20),
                retweeted ? theme.retweet : Color.WHITE);
        retweetBtn.setPadding(dp(10), dp(10), dp(10), dp(10));
        retweetBtn.setLayoutParams(new LinearLayout.LayoutParams(dp(48), dp(48)));
        HarpyA11y.button(retweetBtn, retweeted
                ? HarpyI18n.t("action.unretweet", "unretweet")
                : HarpyI18n.t("action.retweet", "retweet"));
        retweetBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                toggleViewerRetweet();
            }
        });
        actionsRow.addView(retweetBtn);

        likeBtn = HarpyIcons.create(this,
                liked ? HarpyIcons.Icon.HEART_SOLID : HarpyIcons.Icon.HEART, dp(20),
                liked ? theme.favorite : Color.WHITE);
        likeBtn.setPadding(dp(10), dp(10), dp(10), dp(10));
        likeBtn.setLayoutParams(new LinearLayout.LayoutParams(dp(48), dp(48)));
        HarpyA11y.button(likeBtn, liked
                ? HarpyI18n.t("action.unlike", "unlike")
                : HarpyI18n.t("action.like", "like"));
        likeBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                toggleViewerLike();
            }
        });
        actionsRow.addView(likeBtn);

        actionsRow.addView(new View(this), new LinearLayout.LayoutParams(0, 1, 1f));

        downloadBtn = HarpyIcons.create(this,
                HarpyIcons.Icon.DOWNLOAD, dp(20), Color.WHITE);
        downloadBtn.setPadding(dp(10), dp(10), dp(10), dp(10));
        downloadBtn.setLayoutParams(new LinearLayout.LayoutParams(dp(48), dp(48)));
        HarpyA11y.button(downloadBtn, HarpyI18n.t("media.download", "download"));
        downloadBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (index >= 0 && index < urls.size()) {
                    MediaActionsSheet.startDownloadFlow(
                            MediaViewerActivity.this, theme, urls.get(index));
                }
            }
        });
        actionsRow.addView(downloadBtn);

        ImageView moreBtn = HarpyIcons.create(this,
                HarpyIcons.Icon.ELLIPSIS_VERTICAL, dp(20), Color.WHITE);
        moreBtn.setPadding(dp(10), dp(10), dp(10), dp(10));
        moreBtn.setLayoutParams(new LinearLayout.LayoutParams(dp(48), dp(48)));
        HarpyA11y.button(moreBtn, HarpyI18n.t("action.more", "more actions"));
        moreBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (index >= 0 && index < urls.size()) {
                    MediaActionsSheet.show(
                            MediaViewerActivity.this, theme, urls.get(index));
                }
            }
        });
        actionsRow.addView(moreBtn);
        bar.addView(actionsRow, new LinearLayout.LayoutParams(-1, -2));
        return bar;
    }

    private void updateBottomBar(boolean video) {
        if (bottomBar == null) return;
        FrameLayout.LayoutParams params =
                (FrameLayout.LayoutParams) bottomBar.getLayoutParams();
        int navInset = resourceDimen("navigation_bar_height");
        params.bottomMargin = navInset + dp(4);
        bottomBar.setLayoutParams(params);
        bottomBar.animate().cancel();
        bottomBar.setTranslationY(video ? -dp(84) : 0f);
        if (captionView != null) {
            captionView.setVisibility(video || tweetText.isEmpty()
                    ? View.GONE : View.VISIBLE);
        }
        if (showButton != null) {
            showButton.setVisibility(
                    fromMedia && tweetId > 0 ? View.VISIBLE : View.GONE);
        }
        int actionVis = tweetId > 0 ? View.VISIBLE : View.GONE;
        if (retweetBtn != null) retweetBtn.setVisibility(actionVis);
        if (likeBtn != null) likeBtn.setVisibility(actionVis);
        if (downloadBtn != null) {
            downloadBtn.setVisibility(fromMedia ? View.GONE : View.VISIBLE);
        }
    }

    private void toggleViewerRetweet() {
        if (tweetId <= 0) return;
        final boolean target = !retweeted;
        retweeted = target;
        if (retweetBtn != null) {
            HarpyIcons.setColor(retweetBtn, retweeted ? theme.retweet : Color.WHITE);
            HarpyA11y.button(retweetBtn, retweeted
                    ? HarpyI18n.t("action.unretweet", "unretweet")
                    : HarpyI18n.t("action.retweet", "retweet"));
        }
        if (HarpyBackend.isReady()) {
            HarpyBackend.get().tweets().setRetweeted(tweetId, target,
                    new BackendTypes.Callback<Boolean>() {
                        @Override
                        public void onSuccess(final Boolean ok) {
                            if (Boolean.TRUE.equals(ok)) return;
                            runOnUiThread(new Runnable() {
                                @Override
                                public void run() {
                                    if (isFinishing() || isDestroyed()) return;
                                    retweeted = !target;
                                    if (retweetBtn != null) {
                                        HarpyIcons.setColor(retweetBtn,
                                                retweeted ? theme.retweet : Color.WHITE);
                                        HarpyA11y.button(retweetBtn, retweeted
                                                ? HarpyI18n.t("action.unretweet", "unretweet")
                                                : HarpyI18n.t("action.retweet", "retweet"));
                                    }
                                    HarpyToast.show(MediaViewerActivity.this, theme,
                                            HarpyI18n.t("action.failed", "action failed"), false);
                                }
                            });
                        
                        }

                        @Override
                        public void onError(BackendTypes.Error err) {
                            final Boolean ok = Boolean.FALSE;
                            if (Boolean.TRUE.equals(ok)) return;
                            runOnUiThread(new Runnable() {
                                @Override
                                public void run() {
                                    if (isFinishing() || isDestroyed()) return;
                                    retweeted = !target;
                                    if (retweetBtn != null) {
                                        HarpyIcons.setColor(retweetBtn,
                                                retweeted ? theme.retweet : Color.WHITE);
                                        HarpyA11y.button(retweetBtn, retweeted
                                                ? HarpyI18n.t("action.unretweet", "unretweet")
                                                : HarpyI18n.t("action.retweet", "retweet"));
                                    }
                                    HarpyToast.show(MediaViewerActivity.this, theme,
                                            HarpyI18n.t("action.failed", "action failed"), false);
                                }
                            });
                        
                        }
                    });
        }
    }

    private void toggleViewerLike() {
        if (tweetId <= 0) return;
        final boolean target = !liked;
        liked = target;
        if (likeBtn != null) {
            HarpyIcons.setIcon(likeBtn,
                    liked ? HarpyIcons.Icon.HEART_SOLID : HarpyIcons.Icon.HEART,
                    dp(20), liked ? theme.favorite : Color.WHITE);
            HarpyA11y.button(likeBtn, liked
                    ? HarpyI18n.t("action.unlike", "unlike")
                    : HarpyI18n.t("action.like", "like"));
        }
        if (HarpyBackend.isReady()) {
            HarpyBackend.get().tweets().setLiked(tweetId, target,
                    new BackendTypes.Callback<Boolean>() {
                        @Override
                        public void onSuccess(final Boolean ok) {
                            if (Boolean.TRUE.equals(ok)) return;
                            runOnUiThread(new Runnable() {
                                @Override
                                public void run() {
                                    if (isFinishing() || isDestroyed()) return;
                                    liked = !target;
                                    if (likeBtn != null) {
                                        HarpyIcons.setIcon(likeBtn,
                                                liked ? HarpyIcons.Icon.HEART_SOLID
                                                        : HarpyIcons.Icon.HEART,
                                                dp(20), liked ? theme.favorite : Color.WHITE);
                                        HarpyA11y.button(likeBtn, liked
                                                ? HarpyI18n.t("action.unlike", "unlike")
                                                : HarpyI18n.t("action.like", "like"));
                                    }
                                    HarpyToast.show(MediaViewerActivity.this, theme,
                                            HarpyI18n.t("action.failed", "action failed"), false);
                                }
                            });
                        
                        }

                        @Override
                        public void onError(BackendTypes.Error err) {
                            final Boolean ok = Boolean.FALSE;
                            if (Boolean.TRUE.equals(ok)) return;
                            runOnUiThread(new Runnable() {
                                @Override
                                public void run() {
                                    if (isFinishing() || isDestroyed()) return;
                                    liked = !target;
                                    if (likeBtn != null) {
                                        HarpyIcons.setIcon(likeBtn,
                                                liked ? HarpyIcons.Icon.HEART_SOLID
                                                        : HarpyIcons.Icon.HEART,
                                                dp(20), liked ? theme.favorite : Color.WHITE);
                                        HarpyA11y.button(likeBtn, liked
                                                ? HarpyI18n.t("action.unlike", "unlike")
                                                : HarpyI18n.t("action.like", "like"));
                                    }
                                    HarpyToast.show(MediaViewerActivity.this, theme,
                                            HarpyI18n.t("action.failed", "action failed"), false);
                                }
                            });
                        
                        }
                    });
        }
    }

    private boolean isOnWifi() {
        try {
            android.net.ConnectivityManager cm = (android.net.ConnectivityManager)
                    getSystemService(CONNECTIVITY_SERVICE);
            if (cm == null) return false;
            android.net.Network active = cm.getActiveNetwork();
            if (active == null) return false;
            android.net.NetworkCapabilities caps = cm.getNetworkCapabilities(active);
            return caps != null
                    && caps.hasTransport(android.net.NetworkCapabilities.TRANSPORT_WIFI);
        } catch (Throwable ignored) {
            return false;
        }
    }

    private void openHostTweet() {
        if (tweetId <= 0) return;
        if (HarpyActivity.openTweetFromViewer(tweetId, tweetText)) {
            finish();
            return;
        }
        finish();
    }

    private boolean movePage(int delta) {
        if (urls.size() <= 1) return false;
        index = (index + delta + urls.size()) % urls.size();
        showCurrent();
        return true;
    }

    private View buildTopBar() {
        LinearLayout bar = new LinearLayout(this);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        GradientDrawable background = new GradientDrawable(
                GradientDrawable.Orientation.TOP_BOTTOM,
                new int[]{0xDD000000, 0x00000000});
        bar.setBackground(background);
        int padH = dp(8f);
        bar.setPadding(padH, resourceDimen("status_bar_height") + dp(8f), padH, dp(8f));

        ImageView close = HarpyIcons.create(this,
                HarpyIcons.Icon.CLOSE, dp(22), Color.WHITE);
        close.setScaleType(ImageView.ScaleType.CENTER);
        close.setClickable(true);
        HarpyA11y.button(close, HarpyI18n.t("common.close", "close"));
        close.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                finish();
            }
        });
        bar.addView(close, new LinearLayout.LayoutParams(dp(48), dp(48)));
        return bar;
    }

    @Override
    public void onBackPressed() {
        if (videoOverlay != null && videoOverlay.dismissQualitySheetIfOpen()) {
            return;
        }
        if (HarpyOverlays.dismissTop(this)) {
            return;
        }
        if (videoOverlay != null && videoOverlay.exitFullscreenIfActive()) {
            return;
        }
        super.onBackPressed();
    }

    private void startChromeEntrance(final int attempt) {
        if (isFinishing()) return;
        root.post(new Runnable() {
            @Override
            public void run() {
                if (isFinishing()) return;
                int height = topBar.getHeight();
                if (height <= 0 && attempt < 30) {
                    topBar.postDelayed(new Runnable() {
                        @Override
                        public void run() {
                            startChromeEntrance(attempt + 1);
                        }
                    }, 16);
                    return;
                }
                topBar.setTranslationY(-height);
                topBar.animate().translationY(0f).alpha(1f).setDuration(250).start();
                if (bottomBar != null) {
                    float baseY = bottomBar.getTranslationY();
                    float bh = bottomBar.getHeight() > 0
                            ? bottomBar.getHeight() * 0.4f : dp(36);
                    bottomBar.setTranslationY(baseY + bh);
                    bottomBar.animate().translationY(baseY).alpha(1f)
                            .setDuration(250).start();
                }
                root.animate().alpha(1f).setDuration(300).start();
            }
        });
    }

    private int resourceDimen(String name) {
        int id = getResources().getIdentifier(name, "dimen", "android");
        return id != 0 ? getResources().getDimensionPixelSize(id) : 0;
    }

    private int dp(float value) {
        return HarpySpacing.dp(this, value);
    }

    /** Matrix image view: fit base, pinch/double-tap zoom, pan, drag-dismiss and paging. */
    private static final class ZoomableImageView extends ImageView {

        interface Listener {
            boolean onNextPage();

            boolean onPreviousPage();

            void onDismissRequest();
        }

        private static final int DRAG_NONE = 0;
        private static final int DRAG_PAN = 1;
        private static final int DRAG_VERTICAL = 2;
        private static final int DRAG_HORIZONTAL = 3;
        private static final float MIN_SCALE = 1f;
        private static final float MAX_SCALE = 3f;
        private static final float DOUBLE_TAP_SCALE = 2.5f;

        private final Matrix matrix = new Matrix();
        private final ScaleGestureDetector scaleDetector;
        private final GestureDetector gestureDetector;
        private final int touchSlop;

        private float baseScale;
        private float baseTx;
        private float baseTy;
        private float scale = 1f;
        private float matTx;
        private float matTy;
        private float downX;
        private float downY;
        private float lastX;
        private float lastY;
        private int dragMode = DRAG_NONE;
        private ValueAnimator zoomAnimator;
        private ValueAnimator springAnimator;
        private Listener listener;

        ZoomableImageView(Context context) {
            super(context);
            // Disable hardware layer during drags.
            setLayerType(View.LAYER_TYPE_NONE, null);
            setScaleType(ScaleType.MATRIX);
            setClickable(true);
            touchSlop = ViewConfiguration.get(context).getScaledTouchSlop();
            scaleDetector = new ScaleGestureDetector(context,
                    new ScaleGestureDetector.SimpleOnScaleGestureListener() {
                        @Override
                        public boolean onScaleBegin(ScaleGestureDetector detector) {
                            dragMode = DRAG_NONE;
                            setTranslationX(0f);
                            setTranslationY(0f);
                            cancelZoomAnimator();
                            cancelSpringAnimator();
                            return true;
                        }

                        @Override
                        public boolean onScale(ScaleGestureDetector detector) {
                            zoomBy(detector.getScaleFactor(),
                                    detector.getFocusX(), detector.getFocusY());
                            return true;
                        }
                    });
            gestureDetector = new GestureDetector(context,
                    new GestureDetector.SimpleOnGestureListener() {
                        @Override
                        public boolean onDown(MotionEvent event) {
                            return true;
                        }

                        @Override
                        public boolean onDoubleTap(MotionEvent event) {
                            animateZoomTo(scale > 1f ? MIN_SCALE : DOUBLE_TAP_SCALE,
                                    event.getX(), event.getY());
                            return true;
                        }

                        @Override
                        public boolean onSingleTapConfirmed(MotionEvent event) {
                            if (scale <= 1f && listener != null) {
                                listener.onDismissRequest();
                            }
                            return true;
                        }
                    });
        }

        void setListener(Listener listener) {
            this.listener = listener;
        }

        @Override
        public void setImageDrawable(Drawable drawable) {
            super.setImageDrawable(drawable);
            resetZoom();
        }

        @Override
        public void setImageBitmap(Bitmap bitmap) {
            super.setImageBitmap(bitmap);
            resetZoom();
        }

        @Override
        protected void onSizeChanged(int width, int height, int oldWidth, int oldHeight) {
            super.onSizeChanged(width, height, oldWidth, oldHeight);
            if (computeBase()) {
                if (scale <= 1f) {
                    scale = 1f;
                    matTx = baseTx;
                    matTy = baseTy;
                } else {
                    clampTranslation();
                }
            }
            updateMatrix();
        }

        @Override
        public boolean onTouchEvent(MotionEvent event) {
            int action = event.getActionMasked();
            // Reset detectors on touch down.
            if (action == MotionEvent.ACTION_DOWN) {
                cancelZoomAnimator();
                cancelSpringAnimator();
            }
            scaleDetector.onTouchEvent(event);
            gestureDetector.onTouchEvent(event);
            if (action == MotionEvent.ACTION_MOVE && scaleDetector.isInProgress()) {
                return true;
            }
            switch (action) {
                case MotionEvent.ACTION_DOWN:
                    downX = event.getX();
                    downY = event.getY();
                    lastX = downX;
                    lastY = downY;
                    dragMode = DRAG_NONE;
                    break;
                case MotionEvent.ACTION_POINTER_DOWN:
                    dragMode = DRAG_NONE;
                    setTranslationX(0f);
                    setTranslationY(0f);
                    cancelZoomAnimator();
                    cancelSpringAnimator();
                    break;
                case MotionEvent.ACTION_MOVE:
                    handleMove(event);
                    break;
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL:
                    handleRelease(event);
                    break;
                default:
                    break;
            }
            return true;
        }

        private void handleMove(MotionEvent event) {
            if (event.getPointerCount() != 1) return;
            float x = event.getX();
            float y = event.getY();
            if (dragMode == DRAG_NONE) {
                float dxTotal = x - downX;
                float dyTotal = y - downY;
                if (Math.abs(dxTotal) > touchSlop || Math.abs(dyTotal) > touchSlop) {
                    if (scale > 1f) {
                        dragMode = DRAG_PAN;
                    } else if (Math.abs(dyTotal) > Math.abs(dxTotal)) {
                        dragMode = DRAG_VERTICAL;
                    } else {
                        dragMode = DRAG_HORIZONTAL;
                    }
                }
            }
            if (dragMode == DRAG_PAN) {
                matTx += x - lastX;
                matTy += y - lastY;
                clampTranslation();
                updateMatrix();
            } else if (dragMode == DRAG_VERTICAL) {
                setTranslationY(y - downY);
            } else if (dragMode == DRAG_HORIZONTAL) {
                setTranslationX(x - downX);
            }
            lastX = x;
            lastY = y;
        }

        private void handleRelease(MotionEvent event) {
            float dxTotal = event.getX() - downX;
            float dyTotal = event.getY() - downY;
            if (dragMode == DRAG_VERTICAL) {
                if (listener != null && Math.abs(dyTotal) > 0.05f * getHeight()) {
                    listener.onDismissRequest();
                } else {
                    springViewTranslation(true, 500);
                }
            } else if (dragMode == DRAG_HORIZONTAL) {
                boolean handled = false;
                if (listener != null) {
                    if (dxTotal < -0.25f * getWidth()) {
                        handled = listener.onNextPage();
                    } else if (dxTotal > 0.25f * getWidth()) {
                        handled = listener.onPreviousPage();
                    }
                }
                if (!handled) {
                    springViewTranslation(false, 250);
                }
            }
            dragMode = DRAG_NONE;
            lastX = downX;
            lastY = downY;
        }

        private void zoomBy(float factor, float focusX, float focusY) {
            if (baseScale <= 0f) return;
            float newScale = clampScale(scale * factor);
            if (newScale == scale) {
                clampTranslation();
                updateMatrix();
                return;
            }
            float actual = newScale / scale;
            scale = newScale;
            matTx = focusX - actual * (focusX - matTx);
            matTy = focusY - actual * (focusY - matTy);
            clampTranslation();
            updateMatrix();
        }

        private void animateZoomTo(float targetScale, float focusX, float focusY) {
            if (baseScale <= 0f) return;
            cancelZoomAnimator();
            cancelSpringAnimator();
            setTranslationX(0f);
            setTranslationY(0f);
            final float fromScale = scale;
            final float fromTx = matTx;
            final float fromTy = matTy;
            final float toScale = clampScale(targetScale);
            final float toTx;
            final float toTy;
            if (toScale <= MIN_SCALE) {
                toTx = baseTx;
                toTy = baseTy;
            } else {
                float actual = fromScale == 0f ? 1f : toScale / fromScale;
                float endTx = focusX - actual * (focusX - fromTx);
                float endTy = focusY - actual * (focusY - fromTy);
                scale = toScale;
                matTx = endTx;
                matTy = endTy;
                clampTranslation();
                endTx = matTx;
                endTy = matTy;
                toTx = endTx;
                toTy = endTy;
                scale = fromScale;
                matTx = fromTx;
                matTy = fromTy;
                updateMatrix();
            }
            zoomAnimator = ValueAnimator.ofFloat(0f, 1f);
            zoomAnimator.setDuration(250);
            zoomAnimator.setInterpolator(new DecelerateInterpolator());
            zoomAnimator.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
                @Override
                public void onAnimationUpdate(ValueAnimator animation) {
                    float fraction = (Float) animation.getAnimatedValue();
                    scale = fromScale + (toScale - fromScale) * fraction;
                    matTx = fromTx + (toTx - fromTx) * fraction;
                    matTy = fromTy + (toTy - fromTy) * fraction;
                    updateMatrix();
                }
            });
            zoomAnimator.addListener(new Animator.AnimatorListener() {
                @Override
                public void onAnimationStart(Animator animation) {
                }

                @Override
                public void onAnimationEnd(Animator animation) {
                    scale = toScale;
                    matTx = toTx;
                    matTy = toTy;
                    updateMatrix();
                }

                @Override
                public void onAnimationCancel(Animator animation) {
                }

                @Override
                public void onAnimationRepeat(Animator animation) {
                }
            });
            zoomAnimator.start();
        }

        private void springViewTranslation(final boolean vertical, long duration) {
            cancelSpringAnimator();
            float from = vertical ? getTranslationY() : getTranslationX();
            springAnimator = ValueAnimator.ofFloat(from, 0f);
            springAnimator.setDuration(duration);
            springAnimator.setInterpolator(new DecelerateInterpolator());
            springAnimator.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
                @Override
                public void onAnimationUpdate(ValueAnimator animation) {
                    float value = (Float) animation.getAnimatedValue();
                    if (vertical) {
                        setTranslationY(value);
                    } else {
                        setTranslationX(value);
                    }
                }
            });
            springAnimator.start();
        }

        private void resetZoom() {
            cancelZoomAnimator();
            cancelSpringAnimator();
            scale = 1f;
            setTranslationX(0f);
            setTranslationY(0f);
            computeBase();
            matTx = baseTx;
            matTy = baseTy;
            updateMatrix();
        }

        private boolean computeBase() {
            Drawable drawable = getDrawable();
            int viewWidth = getWidth();
            int viewHeight = getHeight();
            if (drawable == null || viewWidth <= 0 || viewHeight <= 0) return false;
            int drawableWidth = drawable.getIntrinsicWidth();
            int drawableHeight = drawable.getIntrinsicHeight();
            if (drawableWidth <= 0 || drawableHeight <= 0) return false;
            baseScale = Math.min(viewWidth / (float) drawableWidth,
                    viewHeight / (float) drawableHeight);
            baseTx = (viewWidth - drawableWidth * baseScale) / 2f;
            baseTy = (viewHeight - drawableHeight * baseScale) / 2f;
            return true;
        }

        private void clampTranslation() {
            Drawable drawable = getDrawable();
            if (drawable == null || baseScale <= 0f) return;
            int drawableWidth = drawable.getIntrinsicWidth();
            int drawableHeight = drawable.getIntrinsicHeight();
            if (drawableWidth <= 0 || drawableHeight <= 0) return;
            float displayedWidth = drawableWidth * baseScale * scale;
            float displayedHeight = drawableHeight * baseScale * scale;
            if (displayedWidth <= getWidth()) {
                matTx = (getWidth() - displayedWidth) / 2f;
            } else {
                matTx = Math.max(getWidth() - displayedWidth, Math.min(0f, matTx));
            }
            if (displayedHeight <= getHeight()) {
                matTy = (getHeight() - displayedHeight) / 2f;
            } else {
                matTy = Math.max(getHeight() - displayedHeight, Math.min(0f, matTy));
            }
        }

        private void updateMatrix() {
            matrix.reset();
            if (baseScale > 0f) {
                float combined = baseScale * scale;
                matrix.setScale(combined, combined);
                matrix.postTranslate(matTx, matTy);
            }
            setImageMatrix(matrix);
        }

        private float clampScale(float value) {
            return Math.max(MIN_SCALE, Math.min(MAX_SCALE, value));
        }

        private void cancelZoomAnimator() {
            if (zoomAnimator != null) {
                ValueAnimator animator = zoomAnimator;
                zoomAnimator = null;
                animator.cancel();
            }
        }

        private void cancelSpringAnimator() {
            if (springAnimator != null) {
                ValueAnimator animator = springAnimator;
                springAnimator = null;
                animator.cancel();
            }
        }
    }
}
