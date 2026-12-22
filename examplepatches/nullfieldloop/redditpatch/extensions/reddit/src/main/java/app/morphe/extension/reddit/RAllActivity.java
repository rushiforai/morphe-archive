/*
 * Copyright 2026 nullfieldloop.
 *
 * Licensed under the GNU General Public License v3.0 (see LICENSE).
 */

package app.morphe.extension.reddit;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.pm.ActivityInfo;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.ImageDecoder;
import android.graphics.Insets;
import android.graphics.Typeface;
import android.graphics.drawable.AnimatedImageDrawable;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.Html;
import android.text.InputType;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.TextPaint;
import android.text.TextWatcher;
import android.text.style.ClickableSpan;
import android.text.style.ImageSpan;
import android.text.style.URLSpan;
import android.text.TextUtils;
import android.text.method.LinkMovementMethod;
import android.util.Base64;
import android.util.LruCache;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.Menu;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.view.inputmethod.InputMethodManager;
import android.webkit.CookieManager;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.AbsListView;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.PopupMenu;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Native r/all feed Activity styled after the official Reddit app, backed by Reddit's OAuth2 API
 * (oauth.reddit.com). Posts open in the Reddit app itself.
 *
 * <p>Sign-in uses the same method as rifpatch: an in-app WebView login against
 * {@code www.reddit.com/api/v1/authorize.compact} with a known-working installed-app client
 * (overridable via patch options or the setup panel), intercepting the redirect URI in-process.
 */
public final class RAllActivity extends Activity {
    static final String EXTRA_RETURNING = "redditpatch_rall_returning";
    /** Set by the sidebar's r/random row: open a random subreddit once r/all is up. */
    static final String EXTRA_RANDOM = "redditpatch_rall_random";
    static final int RANDOM_SAFE = 1;
    static final int RANDOM_NSFW = 2;
    private static final long FEED_CACHE_TTL_MS = 30L * 60L * 1000L;

    /** Survives the Activity being destroyed while a post is open, so returning restores the feed and scroll. */
    private static final class FeedCache {
        String path;
        String account;
        String sort;
        String time;
        String after;
        List<PostItem> posts;
        int firstVisible;
        int topOffset;
        long savedAt;
    }

    private static volatile FeedCache feedCache;

    private static final String PREFS_NAME = "redditpatch_rall_oauth";
    private static final String KEY_CLIENT_ID = "client_id";
    private static final String KEY_ACCESS_TOKEN = "access_token";
    private static final String KEY_REFRESH_TOKEN = "refresh_token";
    private static final String KEY_EXPIRES_AT = "expires_at";
    private static final String KEY_OAUTH_STATE = "oauth_state";
    private static final String KEY_REDIRECT_URI = "redirect_uri";
    private static final String KEY_TOKEN_CLIENT_ID = "token_client_id";
    private static final String KEY_MIGRATED_V3 = "migrated_rif_login_v3";
    private static final String KEY_COMPACT = "compact_view";
    private static final String KEY_SORT = "sort";
    private static final String KEY_TIME = "time";
    private static final String KEY_LAST_ACCOUNT = "last_account";
    private static final String KEY_DEVICE_ID = "anon_device_id";
    private static final String KEY_PENDING_ACCOUNT = "pending_login_account";
    private static final String ANON = IncognitoQuickToggleHelper.ANONYMOUS_ACCOUNT;
    private static final String[] TOKEN_KEYS = {
        "access_token", "refresh_token", "expires_at", "token_client_id", "scope",
    };

    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final ExecutorService imageExecutor = Executors.newFixedThreadPool(3);
    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private final List<PostItem> posts = new ArrayList<>();
    private final Set<String> revealed = new HashSet<>();
    private final LruCache<String, Bitmap> imageCache = new LruCache<String, Bitmap>(
        (int) Math.min(Runtime.getRuntime().maxMemory() / 1024 / 8, 48 * 1024)) {
        @Override
        protected int sizeOf(String key, Bitmap value) {
            return Math.max(1, value.getByteCount() / 1024);
        }
    };

    private String sort = "hot";
    private String time = "day";
    private boolean compactView = false;
    private String afterToken = null;
    private boolean loading = false;
    private boolean loadFailed = false;
    private int screenWidth;

    private TextView statusView;
    private TextView sortSubtitle;
    private ImageView incognitoButton;
    private TextView incognitoBanner;
    private TextView signInBanner;
    private TextView accountLabel;
    /** Reddit identity r/all is currently shown for: a username, or {@link #ANON}. */
    private String account = ANON;
    private TextView footerView;
    private ProgressBar progressBar;
    private boolean userRefresh;
    private LinearLayout setupPanel;
    private EditText clientIdInput;
    private EditText redirectUriInput;
    private FrameLayout contentFrame;
    private LinearLayout loginOverlay;
    private WebView loginWebView;
    private boolean redirectHandled;
    private ListView listView;
    private TextView titleView;
    /** Listing currently shown: "/r/all" or "/r/<sub>". */
    private String currentPath = "/r/all";
    /** The current place was opened from the Go to box (see {@link #navigateTo(String, boolean)}). */
    private boolean currentFromGoTo;
    /** Feeds you navigated away from inside r/all (subreddits), restored by Back. */
    private final Deque<Snapshot> navStack = new ArrayDeque<>();
    /** Where you were before Refresh / jumping to the top; restored by the forward pill. */
    private Snapshot forwardSnapshot;
    private LinearLayout forwardPill;
    /** Full-screen layers (post view, media viewer) above the feed, top-most last. */
    private final List<View> overlays = new ArrayList<>();
    private final java.util.Set<View> mediaOverlays = new java.util.HashSet<>();
    private PostAdapter adapter;

    public static final class PostItem {
        public String id = "";
        public String title = "";
        public String subreddit = "";
        public String subredditIcon;
        public int subredditColor;
        public String author = "";
        public String domain = "";
        public String permalink = "";
        public String url = "";
        public String selftext = "";
        public String flair = "";
        /** Flair as text and emoji parts; {@link #flair} is its words without emoji codes. */
        public List<RAllFlair.Part> flairParts = java.util.Collections.emptyList();
        public long createdUtc;
        public int score;
        public int numComments;
        public boolean over18;
        public boolean spoiler;
        public boolean isSelf;
        public boolean isVideo;
        public boolean isGallery;
        public String previewUrl;
        public int previewW;
        public int previewH;
        public String thumbnailUrl;
        public int likes;              // 1 up, -1 down, 0 none
        public boolean archived;
        public boolean locked;
        public String selftextHtml = "";
        public String videoUrl;        // HLS (with audio) when available
        public String videoFallback;   // progressive MP4 (may lack audio)
        public String videoDash;       // DASH manifest; names the separate audio file
        public boolean hasAudio;
        public boolean isGif;
        public List<String> galleryUrls;
        /** Animated GIF to show for link posts without a Reddit video (giphy, i.redd.it/*.gif, …). */
        public String gifUrl;
        /** Images / GIFs embedded in a text post. */
        public List<RAllMediaLinks.Media> inlineMedia;
    }

    public static final class PageResult {
        public final List<PostItem> items;
        public final String after;

        public PageResult(List<PostItem> items, String after) {
            this.items = items;
            this.after = after;
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        shownPalette = RAllTheme.apply(this);
        if (!shownPalette.dark) setTheme(android.R.style.Theme_DeviceDefault_Light_NoActionBar);
        super.onCreate(savedInstanceState);
        migrateLegacyPrefs();
        SharedPreferences prefs = getPrefs();
        compactView = prefs.getBoolean(KEY_COMPACT, false);
        sort = prefs.getString(KEY_SORT, "hot");
        time = prefs.getString(KEY_TIME, "day");
        screenWidth = getResources().getDisplayMetrics().widthPixels;

        // Draw edge-to-edge and pad for the status/navigation bars ourselves so the toolbar is never covered.
        try {
            getWindow().setDecorFitsSystemWindows(false);
            getWindow().setStatusBarColor(Color.TRANSPARENT);
            getWindow().setNavigationBarColor(Color.TRANSPARENT);
        } catch (Throwable ignored) {
        }

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(RAllUi.BG);

        root.addView(buildToolbar(), new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, dp(56)
        ));

        View toolbarDivider = new View(this);
        toolbarDivider.setBackgroundColor(RAllUi.DIVIDER);
        root.addView(toolbarDivider, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 1));

        progressBar = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
        progressBar.setIndeterminate(true);
        progressBar.setIndeterminateTintList(android.content.res.ColorStateList.valueOf(RAllUi.ACCENT));
        progressBar.setVisibility(View.INVISIBLE);
        root.addView(progressBar, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(3)));

        incognitoBanner = new TextView(this);
        incognitoBanner.setText("🕶  You're browsing anonymously — posts open in Incognito");
        incognitoBanner.setTextColor(RAllUi.TEXT);
        incognitoBanner.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        incognitoBanner.setBackgroundColor(RAllUi.INCOGNITO_BANNER);
        incognitoBanner.setPadding(dp(16), dp(6), dp(16), dp(6));
        incognitoBanner.setVisibility(View.GONE);
        root.addView(incognitoBanner);

        signInBanner = new TextView(this);
        signInBanner.setTextColor(RAllUi.TEXT);
        signInBanner.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        signInBanner.setBackgroundColor(RAllUi.SIGN_IN_BANNER);
        signInBanner.setPadding(dp(16), dp(8), dp(16), dp(8));
        signInBanner.setVisibility(View.GONE);
        signInBanner.setOnClickListener(v -> startOAuthLogin());
        root.addView(signInBanner);

        setupPanel = buildSetupPanel();
        setupPanel.setVisibility(View.GONE);
        root.addView(setupPanel, new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
        ));

        statusView = new TextView(this);
        statusView.setTextColor(RAllUi.TEXT_2);
        statusView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        statusView.setPadding(dp(16), dp(10), dp(16), dp(10));
        statusView.setVisibility(View.GONE);
        root.addView(statusView);

        listView = new ListView(this);
        listView.setBackgroundColor(RAllUi.BG);
        listView.setCacheColorHint(RAllUi.BG);
        listView.setDivider(new ColorDrawable(RAllUi.DIVIDER));
        listView.setDividerHeight(Math.max(1, dp(1) / 2));
        listView.setSelector(new ColorDrawable(Color.TRANSPARENT));

        footerView = new TextView(this);
        footerView.setGravity(Gravity.CENTER);
        footerView.setTextColor(RAllUi.TEXT_2);
        footerView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        footerView.setPadding(0, dp(18), 0, dp(18));
        footerView.setOnClickListener(v -> {
            if (loadFailed) {
                loadPage(posts.isEmpty());
            } else if (emptyPagesInARow >= MAX_EMPTY_PAGES && afterToken != null && !loading) {
                emptyPagesInARow = 0;
                loadPage(false);
            }
        });
        listView.addFooterView(footerView, null, false);

        adapter = new PostAdapter();
        listView.setAdapter(adapter);
        listView.setOnItemClickListener((parent, view, position, id) -> {
            if (position >= 0 && position < posts.size()) openPost(posts.get(position));
        });
        listView.setOnItemLongClickListener((parent, view, position, id) -> {
            if (position < 0 || position >= posts.size()) return false;
            showPostMenu(view, posts.get(position));
            return true;
        });
        listView.setOnScrollListener(new AbsListView.OnScrollListener() {
            @Override
            public void onScrollStateChanged(AbsListView view, int scrollState) {
                if (scrollState == SCROLL_STATE_TOUCH_SCROLL) userScrolling = true;
                else if (scrollState == SCROLL_STATE_IDLE) userScrolling = false;
            }

            @Override
            public void onScroll(AbsListView view, int first, int visible, int total) {
                trackForwardScroll(view, first);
                if (!loading && !loadFailed && afterToken != null && total > 0 && first + visible >= total - 5
                    && emptyPagesInARow < MAX_EMPTY_PAGES) {
                    loadPage(false);
                }
            }
        });

        root.addView(listView, new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f
        ));

        contentFrame = new FrameLayout(this);
        contentFrame.setBackgroundColor(RAllUi.BG);
        contentFrame.addView(root, new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT
        ));
        contentFrame.setOnApplyWindowInsetsListener((v, insets) -> {
            Insets bars = insets.getInsets(WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout());
            Insets ime = insets.getInsets(WindowInsets.Type.ime());
            v.setPadding(bars.left, bars.top, bars.right, Math.max(bars.bottom, ime.bottom));
            return WindowInsets.CONSUMED;
        });
        setContentView(contentFrame);
        updateSystemBars();
        buildForwardPill();
        // targetSdk 36 enables predictive back: onBackPressed() is no longer called for the system Back gesture.
        if (android.os.Build.VERSION.SDK_INT >= 33) {
            getOnBackInvokedDispatcher().registerOnBackInvokedCallback(
                android.window.OnBackInvokedDispatcher.PRIORITY_DEFAULT, this::handleBack);
        }
        updateSortLabel();
        IncognitoQuickToggleHelper.syncPersistenceWithLiveSession();
        account = resolveAccount();
        updateAccountUi();
        if (!restoreFromCache()) loadPage(true);
        if (savedInstanceState == null) handleRandomExtra(getIntent());
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        handleRandomExtra(intent);
    }

    private void handleRandomExtra(Intent intent) {
        int random = intent == null ? 0 : intent.getIntExtra(EXTRA_RANDOM, 0);
        if (random == 0) return;
        intent.removeExtra(EXTRA_RANDOM);
        while (!overlays.isEmpty()) popOverlay(true);
        openRandom(random == RANDOM_NSFW);
    }

    private boolean restoreFromCache() {
        FeedCache c = feedCache;
        if (c == null || c.posts == null || c.posts.isEmpty()) return false;
        if (System.currentTimeMillis() - c.savedAt > FEED_CACHE_TTL_MS) return false;
        String cachedPath = c.path == null ? "/r/all" : c.path;
        if (!account.equals(c.account)) return false;
        if (isRootPath(cachedPath)) {
            if (!sort.equals(c.sort) || !time.equals(c.time)) return false;
        } else if (c.sort != null && c.time != null) {
            // A subreddit or profile keeps the sort it was shown with; r/all's saved sort doesn't apply to it.
            sort = c.sort;
            time = c.time;
            updateSortLabel();
        }
        currentPath = cachedPath;
        updateTitle();
        posts.clear();
        posts.addAll(c.posts);
        // Drop posts filtered since the cache was saved. Read posts stay: they were on screen a moment ago.
        RAllPostFilter filter = RAllFeedHelper.activePostFilter(currentPath);
        if (filter != null) {
            java.util.Iterator<PostItem> it = posts.iterator();
            while (it.hasNext()) {
                PostItem p = it.next();
                if (filter.hides(null, p.subreddit, p.title, p.selftext, p.flair)) it.remove();
            }
        }
        afterToken = c.after;
        adapter.notifyDataSetChanged();
        footerView.setText(afterToken != null ? "Loading…" : "You've reached the end");
        statusView.setVisibility(View.GONE);
        final int first = c.firstVisible;
        final int top = c.topOffset;
        listView.post(() -> listView.setSelectionFromTop(first, top));
        return true;
    }

    private void saveToCache() {
        if (posts.isEmpty()) return;
        FeedCache c = new FeedCache();
        c.path = currentPath;
        c.account = account;
        c.sort = sort;
        c.time = time;
        c.after = afterToken;
        c.posts = new ArrayList<>(posts);
        c.firstVisible = listView.getFirstVisiblePosition();
        View top = listView.getChildAt(0);
        c.topOffset = top == null ? 0 : top.getTop() - listView.getPaddingTop();
        c.savedAt = System.currentTimeMillis();
        feedCache = c;
    }

    @Override
    protected void onStart() {
        super.onStart();
        recreateIfThemeChanged();
    }

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (hasFocus && !recreateIfThemeChanged()) updateSystemBars();
    }

    /**
     * Rebuilds the screen when the theme setting, Reddit's theme or MorpheApp's colors changed while r/all was in
     * the background. True when a rebuild was started.
     */
    private boolean recreateIfThemeChanged() {
        if (shownPalette == null || isFinishing() || themeRecreatePending) return themeRecreatePending;
        if (!RAllTheme.changedSince(this, shownPalette)) return false;
        android.util.Log.i("redditpatch", "r/all theme changed, rebuilding the screen");
        themeRecreatePending = true;
        mainHandler.post(this::recreate);
        return true;
    }

    private boolean themeRecreatePending;

    @Override
    protected void onPause() {
        super.onPause();
        if (contentFrame != null) pausePlayers(contentFrame);
        saveToCache();
    }

    /** Leave r/all on purpose: Reddit's Home pager goes back to the tab you came from. */
    private void exitRAll() {
        // Keep the feed cache so the "Forward to r/all" bar can bring the user back to the same spot.
        saveToCache();
        RAllFeedHelper.onExplicitExit();
        finish();
    }

    private void refreshFeed() {
        rememberPositionForForward();
        userRefresh = true;
        feedCache = null;
        revealed.clear();
        listView.smoothScrollToPosition(0);
        loadPage(true);
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (recreateIfThemeChanged()) return;
        // Other code may restyle the bars when a screen resumes, so set them again once it has run.
        if (contentFrame != null) contentFrame.post(this::updateSystemBars);
        IncognitoQuickToggleHelper.syncPersistenceWithLiveSession();
        refreshAccountContext();
    }

    /** Re-reads the active Reddit identity (account switch / Incognito) and reloads r/all if it changed. */
    private void refreshAccountContext() {
        if (account == null) return;
        String next = resolveAccount();
        boolean changed = !next.equals(account);
        account = next;
        updateAccountUi();
        if (changed) {
            posts.clear();
            adapter.notifyDataSetChanged();
            loadPage(true);
        }
    }

    private String resolveAccount() {
        String key = null;
        try {
            key = IncognitoQuickToggleHelper.currentAccountKey();
        } catch (Throwable t) {
            CrashLogHelper.logException("RAllActivity", t);
        }
        SharedPreferences prefs = getPrefs();
        if (key == null) key = prefs.getString(KEY_LAST_ACCOUNT, ANON);
        prefs.edit().putString(KEY_LAST_ACCOUNT, key).apply();
        if (!ANON.equals(key)) migrateLegacyTokensTo(key);
        return key;
    }

    private void updateAccountUi() {
        boolean anonymous = ANON.equals(account);
        boolean incognito = false;
        try {
            incognito = IncognitoQuickToggleHelper.isIncognitoActive();
        } catch (Throwable ignored) {
        }
        if (accountLabel != null) {
            accountLabel.setText(anonymous ? (incognito ? "Incognito · anonymous" : "Anonymous")
                : hasUserToken(account) ? "u/" + account : "u/" + account + " · not signed in");
        }
        if (signInBanner != null) {
            boolean suggest = !anonymous && !hasUserToken(account);
            signInBanner.setVisibility(suggest ? View.VISIBLE : View.GONE);
            if (suggest) {
                signInBanner.setText("Showing r/all anonymously. Tap to sign in as u/" + account
                    + " for your account's r/all (one time per account).");
            }
        }
        updateIncognitoState();
    }

    @Override
    protected void onDestroy() {
        dismissLoginWebView();
        super.onDestroy();
        executor.shutdownNow();
        imageExecutor.shutdownNow();
    }

    // region Toolbar

    private View buildToolbar() {
        LinearLayout toolbar = new LinearLayout(this);
        toolbar.setOrientation(LinearLayout.HORIZONTAL);
        toolbar.setGravity(Gravity.CENTER_VERTICAL);
        toolbar.setBackgroundColor(RAllUi.BG);
        toolbar.setPadding(dp(4), 0, dp(4), 0);

        ImageView back = RAllUi.iconButton(this, RAllUi.Icon.BACK, RAllUi.TEXT);
        back.setOnClickListener(v -> handleBack());
        toolbar.addView(back);

        LinearLayout titleCol = new LinearLayout(this);
        titleCol.setOrientation(LinearLayout.VERTICAL);
        titleCol.setGravity(Gravity.CENTER_VERTICAL);
        titleCol.setPadding(dp(4), 0, dp(4), 0);
        titleCol.setOnClickListener(v -> scrollToTopRememberingPosition());
        titleCol.setOnLongClickListener(v -> {
            showGoToDialog();
            return true;
        });

        LinearLayout titleRow = new LinearLayout(this);
        titleRow.setOrientation(LinearLayout.HORIZONTAL);
        titleRow.setGravity(Gravity.CENTER_VERTICAL);
        ImageView allIcon = new ImageView(this);
        GradientDrawable allBg = new GradientDrawable();
        allBg.setShape(GradientDrawable.OVAL);
        allBg.setColor(RAllUi.ACCENT);
        allIcon.setBackground(allBg);
        titleRow.addView(allIcon, new LinearLayout.LayoutParams(dp(22), dp(22)));
        TextView title = new TextView(this);
        titleView = title;
        title.setText("r/all");
        title.setTextColor(RAllUi.TEXT);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setSingleLine(true);
        title.setEllipsize(TextUtils.TruncateAt.END);
        LinearLayout.LayoutParams tLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        tLp.leftMargin = dp(8);
        titleRow.addView(title, tLp);
        titleCol.addView(titleRow);
        accountLabel = new TextView(this);
        accountLabel.setTextColor(RAllUi.TEXT_2);
        accountLabel.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
        accountLabel.setSingleLine(true);
        accountLabel.setEllipsize(TextUtils.TruncateAt.END);
        accountLabel.setPadding(dp(30), 0, 0, 0);
        titleCol.addView(accountLabel);

        toolbar.addView(titleCol, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f));

        sortSubtitle = new TextView(this);
        sortSubtitle.setTextColor(RAllUi.TEXT);
        sortSubtitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        sortSubtitle.setTypeface(Typeface.DEFAULT_BOLD);
        sortSubtitle.setGravity(Gravity.CENTER);
        sortSubtitle.setPadding(dp(12), 0, dp(12), 0);
        sortSubtitle.setBackground(pill(RAllUi.PILL));
        sortSubtitle.setOnClickListener(this::showSortMenu);
        LinearLayout.LayoutParams sortLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, dp(34));
        sortLp.rightMargin = dp(4);
        toolbar.addView(sortSubtitle, sortLp);

        ImageView refresh = RAllUi.iconButton(this, RAllUi.Icon.REFRESH, RAllUi.TEXT);
        refresh.setOnClickListener(v -> refreshFeed());
        toolbar.addView(refresh);

        incognitoButton = RAllUi.iconButton(this, RAllUi.Icon.INCOGNITO, RAllUi.TEXT);
        incognitoButton.setOnClickListener(v -> toggleIncognito());
        toolbar.addView(incognitoButton);

        ImageView overflow = RAllUi.iconButton(this, RAllUi.Icon.MORE, RAllUi.TEXT);
        overflow.setOnClickListener(this::showOverflowMenu);
        toolbar.addView(overflow);
        return toolbar;
    }

    /** Kept for the login overlay close button. */
    private Button makeToolbarButton(String label) {
        Button btn = new Button(this);
        btn.setText(label);
        btn.setAllCaps(false);
        btn.setTextColor(RAllUi.TEXT);
        btn.setBackgroundColor(Color.TRANSPARENT);
        btn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        btn.setMinWidth(dp(44));
        btn.setMinimumWidth(dp(44));
        return btn;
    }

    private void showSortMenu(View anchor) {
        PopupMenu menu = new PopupMenu(this, anchor);
        Menu m = menu.getMenu();
        m.add(0, 1, 0, "Hot");
        m.add(0, 2, 1, "New");
        m.add(0, 3, 2, "Rising");
        Menu top = m.addSubMenu(0, 4, 3, "Top");
        String[] times = {"hour", "day", "week", "month", "year", "all"};
        for (int i = 0; i < times.length; i++) {
            top.add(1, 100 + i, i, RAllFormat.timeLabel(times[i]));
        }
        Menu controversial = m.addSubMenu(0, 5, 4, "Controversial");
        for (int i = 0; i < times.length; i++) {
            controversial.add(2, 200 + i, i, RAllFormat.timeLabel(times[i]));
        }
        menu.setOnMenuItemClickListener(item -> {
            int id = item.getItemId();
            if (id == 1) setSort("hot", time);
            else if (id == 2) setSort("new", time);
            else if (id == 3) setSort("rising", time);
            else if (id >= 100 && id < 106) setSort("top", times[id - 100]);
            else if (id >= 200 && id < 206) setSort("controversial", times[id - 200]);
            else return false;
            return true;
        });
        menu.show();
    }

    private void setSort(String newSort, String newTime) {
        sort = newSort;
        time = newTime;
        // Only r/all's own sort is remembered. A sort picked on a subreddit or profile stays with that place.
        if (isRootPath(currentPath)) getPrefs().edit().putString(KEY_SORT, sort).putString(KEY_TIME, time).apply();
        updateSortLabel();
        loadPage(true);
        listView.setSelection(0);
    }

    /** Long-press menu on a post: open or filter its subreddit, or filter a keyword. */
    private void showPostMenu(View anchor, PostItem item) {
        boolean hasSubreddit = item.subreddit != null && !item.subreddit.isEmpty();
        PopupMenu menu = new PopupMenu(this, anchor);
        Menu m = menu.getMenu();
        if (hasSubreddit) {
            m.add(0, 1, 0, "Open r/" + item.subreddit);
            boolean filtered = RAllFeedHelper.getSubredditFilter().matches(item.subreddit);
            m.add(0, 2, 1, filtered ? "Unfilter r/" + item.subreddit : "Filter r/" + item.subreddit);
        }
        m.add(0, 3, 2, "Filter keyword…");
        menu.setOnMenuItemClickListener(mi -> {
            if (mi.getItemId() == 1) {
                openSubreddit(item);
            } else if (mi.getItemId() == 2) {
                toggleSubredditFilter(item.subreddit);
            } else if (mi.getItemId() == 3) {
                askKeywordFilter();
            } else {
                return false;
            }
            return true;
        });
        menu.show();
    }

    /** Asks for a word or phrase, adds it to the keyword list and drops matching posts on screen. */
    private void askKeywordFilter() {
        android.widget.EditText input = new android.widget.EditText(this);
        input.setSingleLine(true);
        input.setHint("Word or phrase");
        int pad = dp(20);
        FrameLayout box = new FrameLayout(this);
        box.setPadding(pad, pad / 2, pad, 0);
        box.addView(input);
        new AlertDialog.Builder(this, RAllUi.dialogTheme())
            .setTitle("Filter keyword")
            .setMessage("Hides r/all posts with this word in the title or text. End it with * to match words "
                + "that start with it.")
            .setView(box)
            .setPositiveButton("Filter", (d, w) -> addKeywordFilter(input.getText().toString()))
            .setNegativeButton("Cancel", null)
            .show();
    }

    private void addKeywordFilter(String entry) {
        if (KeywordFilter.normalize(entry) == null) return;
        KeywordFilter current = RAllFeedHelper.getKeywordFilter();
        if (KeywordFilter.compile(entry) == null) {
            Toast.makeText(this, "That isn't a valid filter", Toast.LENGTH_SHORT).show();
            return;
        }
        RAllFeedHelper.setKeywordFilter(current.with(entry));
        if (!RAllFeedHelper.isKeywordFilterEnabled()) RAllFeedHelper.setKeywordFilterEnabled(true);
        if (KeywordFilter.appliesToPath(currentPath)) {
            KeywordFilter only = KeywordFilter.parse(entry);
            java.util.Iterator<PostItem> it = posts.iterator();
            while (it.hasNext()) {
                PostItem p = it.next();
                if (only.matches(p.title, p.selftext)) it.remove();
            }
            adapter.notifyDataSetChanged();
        }
        Toast.makeText(this, "\"" + KeywordFilter.normalize(entry) + "\" filtered from r/all", Toast.LENGTH_SHORT).show();
    }

    private void toggleSubredditFilter(String subreddit) {
        SubredditFilter current = RAllFeedHelper.getSubredditFilter();
        if (current.matches(subreddit)) {
            RAllFeedHelper.setSubredditFilter(current.without(subreddit));
            Toast.makeText(this, "r/" + subreddit + " unfiltered", Toast.LENGTH_SHORT).show();
            return;
        }
        RAllFeedHelper.setSubredditFilter(current.with(subreddit));
        if (!RAllFeedHelper.isSubredditFilterEnabled()) RAllFeedHelper.setSubredditFilterEnabled(true);
        if (SubredditFilter.appliesToPath(currentPath)) {
            // Drop the subreddit's posts from what's already on screen.
            SubredditFilter f = RAllFeedHelper.getSubredditFilter();
            java.util.Iterator<PostItem> it = posts.iterator();
            while (it.hasNext()) if (f.matches(it.next().subreddit)) it.remove();
            adapter.notifyDataSetChanged();
        }
        Toast.makeText(this, "r/" + subreddit + " filtered from r/all", Toast.LENGTH_SHORT).show();
    }

    private void showOverflowMenu(View anchor) {
        PopupMenu menu = new PopupMenu(this, anchor);
        Menu m = menu.getMenu();
        m.add(0, 8, 0, "Go to subreddit…");
        m.add(0, 1, 0, "Return to r/all after posts").setCheckable(true)
            .setChecked(RAllFeedHelper.isReturnToRAllEnabled());
        m.add(0, 2, 1, compactView ? "Card view" : "Compact view");
        m.add(0, 3, 2, IncognitoQuickToggleHelper.isIncognitoActive() ? "Exit Incognito" : "Go Incognito");
        m.add(0, 4, 3, "Sign-in settings");
        m.add(0, 5, 4, "Open posts inside r/all").setCheckable(true)
            .setChecked(RAllFeedHelper.isOpenPostsInsideEnabled());
        m.add(0, 6, 5, "Bring back Popular (r/all as own tab)").setCheckable(true)
            .setChecked(RAllFeedHelper.isSeparateTabEnabled());
        m.add(0, 7, 6, "All redditpatch settings…");
        menu.setOnMenuItemClickListener(item -> {
            switch (item.getItemId()) {
                case 8:
                    showGoToDialog();
                    return true;
                case 1: {
                    boolean enable = !RAllFeedHelper.isReturnToRAllEnabled();
                    RAllFeedHelper.setReturnToRAllEnabled(enable);
                    Toast.makeText(this, enable
                        ? "Closing a post returns to r/all"
                        : "Closing a post returns to Reddit's home feed", Toast.LENGTH_SHORT).show();
                    return true;
                }
                case 2:
                    compactView = !compactView;
                    getPrefs().edit().putBoolean(KEY_COMPACT, compactView).apply();
                    adapter.notifyDataSetChanged();
                    return true;
                case 3:
                    toggleIncognito();
                    return true;
                case 4:
                    toggleSetupPanel();
                    return true;
                case 5:
                    RAllFeedHelper.setOpenPostsInsideEnabled(!RAllFeedHelper.isOpenPostsInsideEnabled());
                    Toast.makeText(this, RAllFeedHelper.isOpenPostsInsideEnabled()
                        ? "Posts open inside r/all" : "Posts open in Reddit", Toast.LENGTH_SHORT).show();
                    return true;
                case 6: {
                    boolean enable = !RAllFeedHelper.isSeparateTabEnabled();
                    RAllFeedHelper.setSeparateTabEnabled(enable);
                    Toast.makeText(this, (enable
                        ? "Popular stays as-is and r/all gets its own tab"
                        : "r/all replaces the Popular tab") + " — restart Reddit to apply", Toast.LENGTH_LONG).show();
                    return true;
                }
                case 7:
                    MorpheSettingsBridge.openSettings(this);
                    return true;
                default:
                    return false;
            }
        });
        menu.show();
    }

    private void updateSortLabel() {
        if (sortSubtitle != null) sortSubtitle.setText(RAllFormat.sortLabel(sort, time) + "  ▾");
    }

    // endregion

    // region Incognito

    private void toggleIncognito() {
        if (!IncognitoQuickToggleHelper.isQuickToggleReady()) {
            Toast.makeText(this, "Open Reddit's home feed once, then try again — Incognito isn't ready yet.",
                Toast.LENGTH_LONG).show();
            return;
        }
        boolean wasIncognito = IncognitoQuickToggleHelper.isIncognitoActive();
        boolean ok;
        RAllFeedHelper.markReopenAfterSessionSwitch();
        try {
            ok = IncognitoQuickToggleHelper.triggerQuickToggle();
        } catch (Throwable t) {
            CrashLogHelper.logException("RAllActivity", t);
            ok = false;
        }
        if (!ok) {
            RAllFeedHelper.cancelReopenAfterSessionSwitch();
            Toast.makeText(this, "Couldn't switch Incognito from here. Use the toggle in Reddit's menu.",
                Toast.LENGTH_LONG).show();
            return;
        }
        Toast.makeText(this, wasIncognito ? "Leaving Incognito…" : "Going Incognito…", Toast.LENGTH_SHORT).show();
        // Reddit rebuilds its main screen for the new session, which covers r/all; come back once it settles.
        RAllFeedHelper.markReopenAfterSessionSwitch();
        // The session switch is asynchronous; refresh the indicator once it settles.
        mainHandler.postDelayed(this::refreshAccountContext, 800);
        mainHandler.postDelayed(this::refreshAccountContext, 2500);
    }

    private void updateIncognitoState() {
        if (incognitoButton == null) return;
        boolean on;
        try {
            on = IncognitoQuickToggleHelper.isIncognitoActive();
        } catch (Throwable t) {
            on = false;
        }
        GradientDrawable bg = new GradientDrawable();
        bg.setShape(GradientDrawable.OVAL);
        bg.setColor(on ? Color.parseColor("#5B3E8C") : Color.TRANSPARENT);
        incognitoButton.setBackground(bg);
        RAllUi.setIcon(incognitoButton, RAllUi.Icon.INCOGNITO, on ? Color.WHITE : RAllUi.TEXT);
        incognitoButton.setAlpha(on ? 1f : 0.75f);
        incognitoBanner.setVisibility(on ? View.VISIBLE : View.GONE);
    }

    // endregion

    // region Sign-in (rifpatch login method)

    private LinearLayout buildSetupPanel() {
        LinearLayout panel = new LinearLayout(this);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setBackgroundColor(RAllUi.SURFACE);
        panel.setPadding(dp(14), dp(12), dp(14), dp(12));

        TextView help = new TextView(this);
        help.setText(
            "r/all follows the Reddit account you're using: each account signs in once (same login method "
                + "as rifpatch); Incognito and logged-out browsing load r/all anonymously.\n"
                + "Advanced: leave the fields below empty to use the patch defaults, or enter your own "
                + "installed-app Client ID and its redirect URI."
        );
        help.setTextColor(RAllUi.TEXT_2);
        help.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        panel.addView(help);

        clientIdInput = makeSetupInput("Client ID (default: " + RAllOAuth.getDefaultClientId() + ")");
        clientIdInput.setText(getPrefs().getString(KEY_CLIENT_ID, ""));
        panel.addView(clientIdInput, setupInputParams());

        redirectUriInput = makeSetupInput("Redirect URI (default: " + RAllOAuth.getDefaultRedirectUri() + ")");
        redirectUriInput.setText(getPrefs().getString(KEY_REDIRECT_URI, ""));
        panel.addView(redirectUriInput, setupInputParams());

        LinearLayout btnRow = new LinearLayout(this);
        btnRow.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams rowLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
        );
        rowLp.topMargin = dp(8);

        Button signInBtn = new Button(this);
        signInBtn.setText("Sign in with Reddit");
        signInBtn.setAllCaps(false);
        signInBtn.setTextColor(Color.WHITE);
        signInBtn.setBackgroundColor(RAllUi.ACCENT);
        signInBtn.setOnClickListener(v -> startOAuthLogin());
        btnRow.addView(signInBtn, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        Button signOutBtn = new Button(this);
        signOutBtn.setText("Sign out");
        signOutBtn.setAllCaps(false);
        signOutBtn.setTextColor(RAllUi.TEXT);
        signOutBtn.setBackgroundColor(RAllUi.PILL_ACTIVE);
        signOutBtn.setOnClickListener(v -> {
            if (ANON.equals(account)) {
                Toast.makeText(this, "Not signed in — r/all is anonymous", Toast.LENGTH_SHORT).show();
                return;
            }
            clearTokens(account);
            clearLoginCookies();
            Toast.makeText(this, "Signed u/" + account + " out of r/all", Toast.LENGTH_SHORT).show();
            updateAccountUi();
            loadPage(true);
        });
        LinearLayout.LayoutParams signOutLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT
        );
        signOutLp.leftMargin = dp(8);
        btnRow.addView(signOutBtn, signOutLp);

        Button defaultsBtn = new Button(this);
        defaultsBtn.setText("Use defaults");
        defaultsBtn.setAllCaps(false);
        defaultsBtn.setTextColor(RAllUi.TEXT);
        defaultsBtn.setBackgroundColor(RAllUi.PILL_ACTIVE);
        defaultsBtn.setOnClickListener(v -> resetToDefaults());
        LinearLayout.LayoutParams defaultsLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT
        );
        defaultsLp.leftMargin = dp(8);
        btnRow.addView(defaultsBtn, defaultsLp);

        panel.addView(btnRow, rowLp);
        return panel;
    }

    private EditText makeSetupInput(String hint) {
        EditText input = new EditText(this);
        input.setHint(hint);
        input.setHintTextColor(RAllUi.TEXT_2);
        input.setTextColor(RAllUi.TEXT);
        input.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        input.setSingleLine(true);
        return input;
    }

    private LinearLayout.LayoutParams setupInputParams() {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
        );
        lp.topMargin = dp(8);
        return lp;
    }

    private void toggleSetupPanel() {
        setupPanel.setVisibility(setupPanel.getVisibility() == View.VISIBLE ? View.GONE : View.VISIBLE);
    }

    private SharedPreferences getPrefs() {
        return getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
    }

    /**
     * Before the rifpatch login port, a user-supplied client ID always used {@link RAllOAuth#LEGACY_REDIRECT_URI}.
     * If that legacy setup produced working tokens, keep it (pin the legacy redirect URI). Otherwise it never
     * worked, so drop it and fall back to the rifpatch defaults.
     */
    private void migrateLegacyPrefs() {
        SharedPreferences prefs = getPrefs();
        if (prefs.getBoolean(KEY_MIGRATED_V3, false)) return;
        SharedPreferences.Editor ed = prefs.edit().putBoolean(KEY_MIGRATED_V3, true);
        String legacyClientId = prefs.getString(KEY_CLIENT_ID, "");
        String savedRedirect = prefs.getString(KEY_REDIRECT_URI, "");
        boolean legacyRedirect = TextUtils.isEmpty(savedRedirect)
            || RAllOAuth.LEGACY_REDIRECT_URI.equals(savedRedirect.trim());
        if (!TextUtils.isEmpty(legacyClientId) && legacyRedirect) {
            if (hasLegacyToken()) {
                ed.putString(KEY_REDIRECT_URI, RAllOAuth.LEGACY_REDIRECT_URI);
            } else {
                ed.remove(KEY_CLIENT_ID).remove(KEY_REDIRECT_URI);
            }
        }
        ed.apply();
    }

    private void resetToDefaults() {
        getPrefs().edit().remove(KEY_CLIENT_ID).remove(KEY_REDIRECT_URI).apply();
        clearAllTokens();
        clientIdInput.setText("");
        redirectUriInput.setText("");
        Toast.makeText(this, "Using default r/all login settings", Toast.LENGTH_SHORT).show();
        updateAccountUi();
        loadPage(true);
    }

    private String clientId() {
        return RAllOAuth.orDefault(getPrefs().getString(KEY_CLIENT_ID, ""), RAllOAuth.getDefaultClientId());
    }

    private String redirectUri() {
        return RAllOAuth.orDefault(getPrefs().getString(KEY_REDIRECT_URI, ""), RAllOAuth.getDefaultRedirectUri());
    }

    private String userAgent() {
        return RAllOAuth.getDefaultUserAgent();
    }

    /** Per-account preference key, e.g. {@code refresh_token|someuser}. */
    private static String acctKey(String base, String acct) {
        return base + "|" + acct.toLowerCase(java.util.Locale.US);
    }

    private boolean hasLegacyToken() {
        SharedPreferences prefs = getPrefs();
        return !TextUtils.isEmpty(prefs.getString(KEY_REFRESH_TOKEN, null))
            || !TextUtils.isEmpty(prefs.getString(KEY_ACCESS_TOKEN, null));
    }

    /** Tokens saved before per-account support belong to whichever account was active; adopt them once. */
    private void migrateLegacyTokensTo(String acct) {
        SharedPreferences prefs = getPrefs();
        if (!hasLegacyToken()) return;
        SharedPreferences.Editor ed = prefs.edit();
        if (!hasUserToken(acct)) {
            ed.putString(acctKey(KEY_ACCESS_TOKEN, acct), prefs.getString(KEY_ACCESS_TOKEN, ""))
                .putString(acctKey(KEY_REFRESH_TOKEN, acct), prefs.getString(KEY_REFRESH_TOKEN, ""))
                .putLong(acctKey(KEY_EXPIRES_AT, acct), prefs.getLong(KEY_EXPIRES_AT, 0L))
                .putString(acctKey(KEY_TOKEN_CLIENT_ID, acct), prefs.getString(KEY_TOKEN_CLIENT_ID, ""));
        }
        ed.remove(KEY_ACCESS_TOKEN).remove(KEY_REFRESH_TOKEN).remove(KEY_EXPIRES_AT).remove(KEY_TOKEN_CLIENT_ID)
            .apply();
    }

    private boolean hasUserToken(String acct) {
        if (acct == null || ANON.equals(acct)) return false;
        SharedPreferences prefs = getPrefs();
        return !TextUtils.isEmpty(prefs.getString(acctKey(KEY_REFRESH_TOKEN, acct), null))
            || !TextUtils.isEmpty(prefs.getString(acctKey(KEY_ACCESS_TOKEN, acct), null));
    }

    /** The identity whose token loads the feed: the account if it signed in to r/all, otherwise anonymous. */
    private String feedAccount() {
        return hasUserToken(account) ? account : ANON;
    }

    private void clearTokens(String acct) {
        SharedPreferences.Editor ed = getPrefs().edit();
        for (String k : TOKEN_KEYS) ed.remove(acctKey(k, acct));
        ed.apply();
    }

    private void clearAllTokens() {
        SharedPreferences prefs = getPrefs();
        SharedPreferences.Editor ed = prefs.edit();
        for (String key : prefs.getAll().keySet()) {
            for (String k : TOKEN_KEYS) {
                if (key.equals(k) || key.startsWith(k + "|")) ed.remove(key);
            }
        }
        ed.apply();
    }

    private String anonymousDeviceId() {
        SharedPreferences prefs = getPrefs();
        String id = prefs.getString(KEY_DEVICE_ID, null);
        if (TextUtils.isEmpty(id)) {
            id = UUID.randomUUID().toString().replace("-", "").substring(0, 30);
            prefs.edit().putString(KEY_DEVICE_ID, id).apply();
        }
        return id;
    }

    private static void clearLoginCookies() {
        try {
            CookieManager cm = CookieManager.getInstance();
            cm.removeAllCookies(null);
            cm.flush();
        } catch (Throwable t) {
            CrashLogHelper.logException("RAllActivity", t);
        }
    }

    private void startOAuthLogin() {
        if (ANON.equals(account)) {
            Toast.makeText(this, "You're in Incognito / logged out — r/all is shown anonymously. "
                + "Switch to an account to sign in.", Toast.LENGTH_LONG).show();
            return;
        }
        String typedClientId = textOf(clientIdInput);
        String typedRedirect = textOf(redirectUriInput);
        if (!typedClientId.isEmpty() && !RAllOAuth.isValidClientId(typedClientId)) {
            Toast.makeText(this, "That Client ID doesn't look valid", Toast.LENGTH_SHORT).show();
            return;
        }
        String previousClientId = clientId();
        String state = UUID.randomUUID().toString();
        getPrefs().edit()
            .putString(KEY_PENDING_ACCOUNT, account)
            .putString(KEY_CLIENT_ID, typedClientId)
            .putString(KEY_REDIRECT_URI, typedRedirect)
            .putString(KEY_OAUTH_STATE, state)
            .apply();
        if (!previousClientId.equals(clientId())) {
            // Tokens are bound to the client that issued them.
            clearAllTokens();
        }
        final String authUrl = RAllOAuth.buildAuthorizeUrl(clientId(), redirectUri(), state);
        // Start from a clean web session so the login form is shown for the intended account
        // instead of silently authorizing whichever account the WebView last used.
        try {
            CookieManager.getInstance().removeAllCookies(done -> {
                if (!isFinishing() && !isDestroyed()) showLoginWebView(authUrl);
            });
        } catch (Throwable t) {
            showLoginWebView(authUrl);
        }
    }

    private static String textOf(EditText input) {
        return input == null || input.getText() == null ? "" : input.getText().toString().trim();
    }

    /** In-app login WebView, configured like rifpatch's ModifyWebViewPatch. */
    @SuppressLint("SetJavaScriptEnabled")
    private void showLoginWebView(String authUrl) {
        dismissLoginWebView();
        redirectHandled = false;
        try {
            WebView webView = new WebView(this);
            WebSettings ws = webView.getSettings();
            ws.setJavaScriptEnabled(true);
            ws.setDomStorageEnabled(true);
            ws.setUserAgentString(RAllOAuth.WEBVIEW_USER_AGENT);
            CookieManager.getInstance().setAcceptCookie(true);
            webView.setBackgroundColor(Color.BLACK);
            webView.setWebViewClient(new WebViewClient() {
                @Override
                public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                    return interceptRedirect(request.getUrl().toString());
                }

                @Override
                public void onPageStarted(WebView view, String url, Bitmap favicon) {
                    if (interceptRedirect(url)) {
                        view.stopLoading();
                    }
                }

                @Override
                public void onPageFinished(WebView view, String url) {
                    if (url != null && (url.contains("reddit.com/login") || url.contains("reddit.com/api/v1/authorize"))) {
                        view.evaluateJavascript(RAllOAuth.DISMISS_CONSENT_JS, null);
                        view.evaluateJavascript(RAllOAuth.FORCE_ALLOW_JS, null);
                    }
                }
            });

            LinearLayout overlay = new LinearLayout(this);
            overlay.setOrientation(LinearLayout.VERTICAL);
            overlay.setBackgroundColor(Color.BLACK);
            overlay.setClickable(true);

            LinearLayout bar = new LinearLayout(this);
            bar.setOrientation(LinearLayout.HORIZONTAL);
            bar.setGravity(Gravity.CENTER_VERTICAL);
            bar.setBackgroundColor(Color.parseColor("#141414"));
            bar.setPadding(dp(8), dp(6), dp(8), dp(6));
            Button close = makeToolbarButton("✕");
            close.setOnClickListener(v -> {
                dismissLoginWebView();
                statusView.setText("Sign-in cancelled. Use ⋮ → Sign-in settings to try again.");
                statusView.setVisibility(View.VISIBLE);
            });
            bar.addView(close);
            TextView label = new TextView(this);
            label.setText("Sign in as u/" + account + " for r/all\nclient " + clientId() + " · " + redirectUri());
            label.setTextColor(Color.WHITE);
            label.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
            LinearLayout.LayoutParams labelLp = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f
            );
            labelLp.leftMargin = dp(8);
            bar.addView(label, labelLp);
            overlay.addView(bar, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
            ));
            overlay.addView(webView, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f
            ));

            contentFrame.addView(overlay, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT
            ));
            loginOverlay = overlay;
            loginWebView = webView;
            webView.loadUrl(authUrl);
        } catch (Throwable t) {
            CrashLogHelper.logException("RAllActivity", t);
            dismissLoginWebView();
            Toast.makeText(this, "Could not open the Reddit sign-in page", Toast.LENGTH_SHORT).show();
        }
    }

    private void dismissLoginWebView() {
        if (loginOverlay != null) {
            contentFrame.removeView(loginOverlay);
            loginOverlay = null;
        }
        if (loginWebView != null) {
            try {
                loginWebView.stopLoading();
                loginWebView.destroy();
            } catch (Throwable ignored) {
            }
            loginWebView = null;
        }
    }

    @Override
    public void onBackPressed() {
        handleBack();
    }

    /**
     * Single back handler (system Back gesture via OnBackInvokedCallback, legacy onBackPressed, and the ← button):
     * login page → overlays (media, post) → subreddit navigation → leave r/all.
     */
    private void handleBack() {
        if (loginWebView != null) {
            if (loginWebView.canGoBack()) {
                loginWebView.goBack();
            } else {
                dismissLoginWebView();
            }
            return;
        }
        if (!overlays.isEmpty()) {
            popOverlay();
            return;
        }
        if (!navStack.isEmpty()) {
            restoreSnapshot(navStack.pop());
            return;
        }
        exitRAll();
    }

    /** Returns true (and consumes the navigation) when the WebView hits the OAuth redirect URI. */
    private boolean interceptRedirect(String url) {
        if (!RAllOAuth.isRedirect(url, redirectUri())) return false;
        if (redirectHandled) return true;
        redirectHandled = true;
        mainHandler.post(() -> {
            dismissLoginWebView();
            handleRedirect(RAllOAuth.parseRedirectParams(url));
        });
        return true;
    }

    private void handleRedirect(Map<String, String> params) {
        String error = params.get("error");
        if (!TextUtils.isEmpty(error)) {
            statusView.setText("Reddit sign-in cancelled/failed: " + error);
            statusView.setVisibility(View.VISIBLE);
            setupPanel.setVisibility(View.VISIBLE);
            return;
        }
        String code = params.get("code");
        String state = params.get("state");
        String expectedState = getPrefs().getString(KEY_OAUTH_STATE, null);
        if (TextUtils.isEmpty(code)) {
            statusView.setText("Reddit sign-in returned no authorization code.");
            statusView.setVisibility(View.VISIBLE);
            return;
        }
        if (TextUtils.isEmpty(expectedState) || !expectedState.equals(state)) {
            statusView.setText("Sign-in state mismatch. Please try again.");
            statusView.setVisibility(View.VISIBLE);
            return;
        }
        getPrefs().edit().remove(KEY_OAUTH_STATE).apply();

        final String clientId = clientId();
        final String redirectUri = redirectUri();
        statusView.setText("Completing Reddit sign-in...");
        statusView.setVisibility(View.VISIBLE);
        executor.execute(() -> {
            try {
                JSONObject tokenJson = postTokenRequest(clientId,
                    RAllOAuth.buildCodeExchangeBody(code, redirectUri));
                String intended = getPrefs().getString(KEY_PENDING_ACCOUNT, account);
                String signedInAs = fetchUsername(tokenJson.optString("access_token", ""));
                String owner = TextUtils.isEmpty(signedInAs) ? intended : signedInAs;
                saveTokenResponse(owner, clientId, tokenJson);
                getPrefs().edit().remove(KEY_PENDING_ACCOUNT).apply();
                mainHandler.post(() -> {
                    setupPanel.setVisibility(View.GONE);
                    if (!owner.equalsIgnoreCase(account)) {
                        Toast.makeText(this, "Signed in as u/" + owner + ", but Reddit is using u/" + account
                            + ". Saved for u/" + owner + " — sign in again with u/" + account + ".",
                            Toast.LENGTH_LONG).show();
                    } else {
                        Toast.makeText(this, "r/all signed in as u/" + owner, Toast.LENGTH_SHORT).show();
                    }
                    updateAccountUi();
                    loadPage(true);
                });
            } catch (Throwable t) {
                CrashLogHelper.logException("RAllActivity", t);
                mainHandler.post(() -> {
                    statusView.setText("Reddit sign-in failed: " + t.getMessage());
                    statusView.setVisibility(View.VISIBLE);
                    setupPanel.setVisibility(View.VISIBLE);
                });
            }
        });
    }

    private String getValidAccessToken(String acct) throws Exception {
        return getValidAccessToken(acct, false);
    }

    /** @param forceRefresh ignore a cached access token (e.g. after the API answered 401). */
    private String getValidAccessToken(String acct, boolean forceRefresh) throws Exception {
        SharedPreferences prefs = getPrefs();
        String access = prefs.getString(acctKey(KEY_ACCESS_TOKEN, acct), null);
        String refresh = prefs.getString(acctKey(KEY_REFRESH_TOKEN, acct), null);
        long expiresAt = prefs.getLong(acctKey(KEY_EXPIRES_AT, acct), 0L);
        // Refresh with the client that issued the token (legacy tokens: the saved client ID).
        String tokenClientId = RAllOAuth.orDefault(prefs.getString(acctKey(KEY_TOKEN_CLIENT_ID, acct), ""), clientId());

        if (!forceRefresh && !TextUtils.isEmpty(access) && System.currentTimeMillis() < expiresAt - 60_000L) {
            return access;
        }
        if (ANON.equals(acct)) {
            // Userless "installed client" token: not tied to any Reddit account (Incognito-safe).
            JSONObject tokenJson = postTokenRequest(clientId(),
                RAllOAuth.buildInstalledClientBody(anonymousDeviceId()));
            saveTokenResponse(ANON, clientId(), tokenJson);
            return tokenJson.optString("access_token", "");
        }
        if (TextUtils.isEmpty(refresh)) {
            clearTokens(acct);
            throw new IllegalStateException("r/all sign-in for u/" + acct + " expired");
        }
        JSONObject tokenJson;
        try {
            tokenJson = postTokenRequest(tokenClientId, RAllOAuth.buildRefreshBody(refresh));
        } catch (IllegalStateException e) {
            String msg = String.valueOf(e.getMessage());
            if (msg.startsWith("HTTP 400") || msg.startsWith("HTTP 401") || msg.contains("invalid_grant")) {
                clearTokens(acct); // Revoked: fall back to anonymous until the user signs in again.
            }
            throw e;
        }
        saveTokenResponse(acct, tokenClientId, tokenJson);
        return tokenJson.optString("access_token", "");
    }

    /** Returns the username a token belongs to (needs the identity scope), or null. */
    private String fetchUsername(String accessToken) {
        try {
            JSONObject me = new JSONObject(fetchAuthorizedJson("https://oauth.reddit.com/api/v1/me",
                accessToken, userAgent()));
            String name = me.optString("name", "");
            return name.isEmpty() ? null : name;
        } catch (Throwable t) {
            CrashLogHelper.logException("RAllActivity", t);
            return null;
        }
    }

    private JSONObject postTokenRequest(String clientId, String formBody) throws Exception {
        HttpURLConnection conn = null;
        try {
            URL url = new URL(RAllOAuth.ACCESS_TOKEN_URL);
            conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("POST");
            conn.setDoOutput(true);
            conn.setConnectTimeout(10000);
            conn.setReadTimeout(10000);
            String basic = Base64.encodeToString(
                (clientId + ":").getBytes(StandardCharsets.UTF_8), Base64.NO_WRAP
            );
            conn.setRequestProperty("Authorization", "Basic " + basic);
            conn.setRequestProperty("User-Agent", userAgent());
            conn.setRequestProperty("Content-Type", "application/x-www-form-urlencoded");
            byte[] bytes = formBody.getBytes(StandardCharsets.UTF_8);
            try (OutputStream os = conn.getOutputStream()) {
                os.write(bytes);
            }
            int code = conn.getResponseCode();
            String resp = readStream(code >= 200 && code < 300 ? conn.getInputStream() : conn.getErrorStream());
            if (code < 200 || code >= 300) {
                throw new IllegalStateException("HTTP " + code + ": " + resp);
            }
            JSONObject json = new JSONObject(resp);
            if (json.has("error")) {
                throw new IllegalStateException("token error: " + json.optString("error"));
            }
            return json;
        } finally {
            if (conn != null) conn.disconnect();
        }
    }

    private void saveTokenResponse(String acct, String clientId, JSONObject json) {
        String access = json.optString("access_token", "");
        String refresh = json.optString("refresh_token", "");
        long expiresIn = json.optLong("expires_in", 3600L);
        SharedPreferences.Editor ed = getPrefs().edit()
            .putString(acctKey(KEY_ACCESS_TOKEN, acct), access)
            .putString(acctKey(KEY_TOKEN_CLIENT_ID, acct), clientId)
            .putLong(acctKey(KEY_EXPIRES_AT, acct), System.currentTimeMillis() + expiresIn * 1000L);
        if (!refresh.isEmpty()) {
            ed.putString(acctKey(KEY_REFRESH_TOKEN, acct), refresh);
        }
        String scope = json.optString("scope", "");
        if (!scope.isEmpty()) ed.putString(acctKey(KEY_SCOPE, acct), scope);
        ed.commit();
    }

    // endregion

    // region Feed loading

    private void loadPage(boolean reset) {
        if (loading && !reset) return;
        loading = true;
        loadFailed = false;
        final int generation = ++loadGeneration;
        if (reset) {
            afterToken = null;
            statusView.setVisibility(View.GONE);
            if (posts.isEmpty()) {
                statusView.setText("Loading " + RAllFormat.pathTitle(currentPath) + "…");
                statusView.setVisibility(View.VISIBLE);
            }
        }
        footerView.setText("Loading…");
        if (reset) progressBar.setVisibility(View.VISIBLE);

        final String feedAcct = feedAccount();
        final String path = currentPath;
        // Profiles need the "history" scope. Sign-ins made before r/all asked for it load profiles anonymously.
        final String listingAcct = path != null && path.startsWith("/user/") && !ANON.equals(feedAcct)
            && !hasScope(feedAcct, "history") ? ANON : feedAcct;
        // Reddit's own database for the sidebar's "Recently visited" list; null when nothing should be recorded.
        final String visitName = reset ? RAllRecentVisits.subredditName(path) : null;
        final String visitDb = visitName != null && RAllFeedHelper.isShareRecentEnabled()
            ? RAllRecentVisits.databaseName(account, ANON, isIncognitoOn()) : null;
        final String s = sort;
        final String t = time;
        final String after = reset ? null : afterToken;

        executor.execute(() -> {
            try {
                String token = getValidAccessToken(listingAcct);
                String url = RAllFormat.buildListingUrl("https://oauth.reddit.com", path, s, t, after);
                String json = fetchAuthorizedJson(url, token, userAgent());
                PageResult result = parseListingJson(json);
                RAllPostFilter filter = RAllFeedHelper.activePostFilter(path);
                int fetched = result.items.size();
                if (filter != null) {
                    java.util.Iterator<PostItem> it = result.items.iterator();
                    while (it.hasNext()) {
                        PostItem p = it.next();
                        if (filter.hides(p.id, p.subreddit, p.title, p.selftext, p.flair)) it.remove();
                    }
                }
                final boolean wholePageFiltered = fetched > 0 && result.items.isEmpty();
                if (visitDb != null && fetched > 0) recordVisit(visitName, visitDb, token);
                mainHandler.post(() -> {
                    if (generation != loadGeneration) return;
                    loading = false;
                    progressBar.setVisibility(View.INVISIBLE);
                    if (reset) {
                        posts.clear();
                        revealed.clear();
                    }
                    posts.addAll(result.items);
                    // A page with no posts at all ends the listing, even if Reddit sent an "after" token (it does
                    // for an unknown subreddit, which it answers with subreddit search results).
                    afterToken = fetched == 0 ? null : result.after;
                    if (reset) rememberIfPendingRecent(path, fetched > 0);
                    adapter.notifyDataSetChanged();
                    statusView.setVisibility(posts.isEmpty() ? View.VISIBLE : View.GONE);
                    if (posts.isEmpty()) statusView.setText(fetched == 0 && path.startsWith("/r/")
                        ? RAllFormat.pathTitle(path) + " has no posts, or doesn't exist."
                        : fetched == 0 && path.startsWith("/user/")
                        ? RAllFormat.pathTitle(path) + " has no posts here, or hides them from their profile."
                        : "No posts returned.");
                    footerView.setText(afterToken != null ? "Loading…" : "You've reached the end");
                    emptyPagesInARow = wholePageFiltered ? (reset ? 0 : emptyPagesInARow) + 1 : 0;
                    if (wholePageFiltered && afterToken != null && emptyPagesInARow < MAX_EMPTY_PAGES) {
                        // Every post on this page was filtered: fetch the next one instead of stalling.
                        statusView.setVisibility(View.GONE);
                        mainHandler.post(() -> { if (!loading) loadPage(false); });
                    } else if (wholePageFiltered) {
                        // Stop here: scrolling won't load more until the footer is tapped.
                        if (posts.isEmpty()) statusView.setText("Every post here matches your filters.");
                        if (afterToken != null) {
                            footerView.setText("Your filters hid the last " + MAX_EMPTY_PAGES
                                + " pages. Tap to keep looking.");
                        }
                    }
                    if (reset) {
                        listView.setSelection(0);
                        saveToCache();
                    }
                    if (reset && userRefresh) {
                        userRefresh = false;
                        Toast.makeText(RAllActivity.this, "r/all refreshed", Toast.LENGTH_SHORT).show();
                    }
                });
            } catch (Throwable e) {
                CrashLogHelper.logException("RAllActivity", e);
                mainHandler.post(() -> {
                    if (generation != loadGeneration) return;
                    loading = false;
                    progressBar.setVisibility(View.INVISIBLE);
                    if (reset && userRefresh) {
                        userRefresh = false;
                        Toast.makeText(RAllActivity.this, "Refresh failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                    if (!ANON.equals(feedAcct) && !hasUserToken(feedAcct)) {
                        // The account's r/all sign-in was revoked/expired: show anonymous r/all instead.
                        updateAccountUi();
                        loadPage(reset);
                        return;
                    }
                    loadFailed = true;
                    if (reset) rememberIfPendingRecent(path, false);
                    if (posts.isEmpty()) {
                        String missing = missingSubredditMessage(path, e);
                        statusView.setText(missing != null ? missing : "Failed to load r/all: " + e.getMessage());
                        statusView.setVisibility(View.VISIBLE);
                    }
                    footerView.setText("Couldn't load posts. Tap to retry.");
                });
            }
        });
    }

    private int loadGeneration = 0;
    /** Pages in a row where filters hid every post. Loading stops after a few so a broad filter can't loop. */
    private int emptyPagesInARow = 0;
    private static final int MAX_EMPTY_PAGES = 5;
    /** The palette this screen was built with; a different choice on resume rebuilds it. */
    private RAllTheme.Palette shownPalette;

    private void openPost(PostItem item) {
        if (item == null || TextUtils.isEmpty(item.permalink)) return;
        RAllFeedHelper.markRead(item.id);
        if (adapter != null) adapter.notifyDataSetChanged();
        if (RAllFeedHelper.isOpenPostsInsideEnabled()) {
            showPostView(item);
            return;
        }
        openPostInReddit(item);
    }

    private void openPostInReddit(PostItem item) {
        try {
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(absolutePermalink(item)));
            intent.setPackage(getPackageName());
            saveToCache();
            RAllFeedHelper.markOpeningFromRAll();
            startActivity(intent);
        } catch (Throwable t) {
            CrashLogHelper.logException("RAllActivity", t);
            Toast.makeText(this, "Could not open post", Toast.LENGTH_SHORT).show();
        }
    }

    /** Opens a post or comment permalink (e.g. the thread a "more replies" row hangs under) in Reddit. */
    private void openPermalinkInReddit(String permalink) {
        try {
            String url = permalink.startsWith("http") ? permalink : "https://www.reddit.com" + permalink;
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
            intent.setPackage(getPackageName());
            saveToCache();
            RAllFeedHelper.markOpeningFromRAll();
            startActivity(intent);
        } catch (Throwable t) {
            CrashLogHelper.logException("RAllActivity", t);
            Toast.makeText(this, "Could not open in Reddit", Toast.LENGTH_SHORT).show();
        }
    }

    private void openSubreddit(PostItem item) {
        if (RAllFeedHelper.isOpenPostsInsideEnabled()) {
            openInsideKeepingPost("/r/" + item.subreddit);
            return;
        }
        openSubredditInReddit(item.subreddit, false);
    }

    /**
     * Opens a subreddit in Reddit's own screens; closing it comes back to r/all when "Return to r/all after posts"
     * is on, or always with {@code alwaysReturn}.
     */
    private void openSubredditInReddit(String name, boolean alwaysReturn) {
        try {
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse("https://www.reddit.com/r/" + name + "/"));
            intent.setPackage(getPackageName());
            saveToCache();
            RAllFeedHelper.markOpeningFromRAll(alwaysReturn);
            startActivity(intent);
        } catch (Throwable t) {
            CrashLogHelper.logException("RAllActivity", t);
            Toast.makeText(this, "Could not open r/" + name + " in Reddit", Toast.LENGTH_SHORT).show();
        }
    }

    private void sharePost(PostItem item) {
        try {
            Intent send = new Intent(Intent.ACTION_SEND);
            send.setType("text/plain");
            send.putExtra(Intent.EXTRA_SUBJECT, item.title);
            send.putExtra(Intent.EXTRA_TEXT, absolutePermalink(item));
            startActivity(Intent.createChooser(send, "Share post"));
        } catch (Throwable t) {
            CrashLogHelper.logException("RAllActivity", t);
        }
    }

    private static String absolutePermalink(PostItem item) {
        return item.permalink.startsWith("http") ? item.permalink : "https://www.reddit.com" + item.permalink;
    }

    public static String buildFeedUrl(String baseUrl, String sort, String after) {
        return RAllFormat.buildFeedUrl(baseUrl, sort, null, after);
    }

    public static PageResult parseListingJson(String jsonText) throws Exception {
        JSONObject root = new JSONObject(jsonText);
        JSONObject data = root.optJSONObject("data");
        List<PostItem> items = new ArrayList<>();
        String after = null;
        if (data != null) {
            if (!data.isNull("after")) after = data.optString("after", null);
            JSONArray children = data.optJSONArray("children");
            if (children != null) {
                for (int i = 0; i < children.length(); i++) {
                    JSONObject child = children.optJSONObject(i);
                    JSONObject post = child == null ? null : child.optJSONObject("data");
                    if (post == null) continue;
                    // Reddit answers an unknown subreddit with subreddit search results (t5); keep posts only.
                    String kind = child.optString("kind", "t3");
                    if (!"t3".equals(kind)) continue;
                    items.add(parsePost(post));
                }
            }
        }
        return new PageResult(items, after);
    }

    private static PostItem parsePost(JSONObject post) {
        PostItem p = new PostItem();
        p.id = post.optString("name", post.optString("id", ""));
        p.title = post.optString("title", "");
        p.subreddit = post.optString("subreddit", "");
        p.author = post.optString("author", "");
        p.domain = post.optString("domain", "");
        p.permalink = post.optString("permalink", "");
        p.url = post.optString("url", "");
        p.selftext = post.optString("selftext", "");
        p.flairParts = RAllFlair.parts(post.optJSONArray("link_flair_richtext"),
            post.isNull("link_flair_text") ? "" : post.optString("link_flair_text", ""));
        p.flair = RAllFlair.plainText(p.flairParts);
        p.createdUtc = (long) post.optDouble("created_utc", 0);
        p.score = post.optInt("score", 0);
        p.numComments = post.optInt("num_comments", 0);
        p.over18 = post.optBoolean("over_18", false);
        p.spoiler = post.optBoolean("spoiler", false);
        p.isSelf = post.optBoolean("is_self", false);
        p.isVideo = post.optBoolean("is_video", false);
        p.isGallery = post.optBoolean("is_gallery", false);

        JSONObject sr = post.optJSONObject("sr_detail");
        if (sr != null) {
            String icon = RAllFormat.cleanUrl(sr.optString("community_icon", ""));
            if (icon == null) icon = RAllFormat.cleanUrl(sr.optString("icon_img", ""));
            p.subredditIcon = icon;
            p.subredditColor = parseColor(sr.optString("primary_color", ""),
                parseColor(sr.optString("key_color", ""), 0));
        }

        JSONObject preview = post.optJSONObject("preview");
        JSONArray images = preview == null ? null : preview.optJSONArray("images");
        JSONObject image = images == null ? null : images.optJSONObject(0);
        if (image != null) {
            JSONObject best = image.optJSONObject("source");
            JSONArray res = image.optJSONArray("resolutions");
            if (res != null) {
                // Pick the smallest resolution that is at least ~1080px wide (or the largest available).
                JSONObject pick = null;
                for (int i = 0; i < res.length(); i++) {
                    JSONObject r = res.optJSONObject(i);
                    if (r == null) continue;
                    pick = r;
                    if (r.optInt("width", 0) >= 960) break;
                }
                if (pick != null && (best == null || pick.optInt("width", 0) >= 640)) best = pick;
            }
            if (best != null) {
                p.previewUrl = RAllFormat.cleanUrl(best.optString("url", ""));
                p.previewW = best.optInt("width", 0);
                p.previewH = best.optInt("height", 0);
            }
        }
        if (p.previewUrl == null && p.isGallery) {
            JSONObject meta = post.optJSONObject("media_metadata");
            if (meta != null && meta.keys().hasNext()) {
                JSONObject first = meta.optJSONObject(meta.keys().next());
                JSONObject s = first == null ? null : first.optJSONObject("s");
                if (s != null) {
                    p.previewUrl = RAllFormat.cleanUrl(s.optString("u", s.optString("gif", "")));
                    p.previewW = s.optInt("x", 0);
                    p.previewH = s.optInt("y", 0);
                }
            }
        }
        p.thumbnailUrl = RAllFormat.cleanUrl(post.optString("thumbnail", ""));
        p.likes = post.isNull("likes") ? 0 : (post.optBoolean("likes") ? 1 : -1);
        p.archived = post.optBoolean("archived", false);
        p.locked = post.optBoolean("locked", false);
        p.selftextHtml = post.isNull("selftext_html") ? "" : post.optString("selftext_html", "");
        parseMedia(post, p);
        if (p.videoUrl == null && p.videoFallback == null) {
            JSONArray xposts = post.optJSONArray("crosspost_parent_list");
            JSONObject parent = xposts == null ? null : xposts.optJSONObject(0);
            if (parent != null) parseMedia(parent, p);
        }
        parseLinkMedia(post, p);
        if (p.isSelf) {
            p.inlineMedia = RAllComments.inlineMedia(p.isGallery ? null : post.optJSONObject("media_metadata"), p.selftext,
                p.selftextHtml);
        }
        return p;
    }

    /**
     * Link posts whose URL is itself media (giphy, imgur, i.redd.it / preview.redd.it GIFs and images) and that
     * Reddit gave no video for: show the GIF / looping MP4 / image instead of a bare link.
     */
    private static void parseLinkMedia(JSONObject post, PostItem p) {
        if (p.isSelf || p.isGallery || (p.isVideo && (p.videoUrl != null || p.videoFallback != null))) return;
        RAllMediaLinks.Media m = RAllMediaLinks.fromLink(p.url);
        JSONObject media = post.optJSONObject("secure_media");
        if (media == null) media = post.optJSONObject("media");
        JSONObject oembed = media == null ? null : media.optJSONObject("oembed");
        if (m == null && oembed != null) {
            m = RAllMediaLinks.fromLink(oembed.optString("thumbnail_url", ""));
        }
        if (m == null) return;
        if (m.animated) {
            if (m.url != null) {
                p.gifUrl = m.url;
            } else if (m.mp4 != null) {
                p.videoFallback = m.mp4;
                p.isVideo = true;
                p.isGif = true;
            }
        }
        if (p.previewUrl == null) {
            p.previewUrl = m.poster != null ? m.poster : m.url;
            int w = oembed == null ? 0 : oembed.optInt("thumbnail_width", oembed.optInt("width", 0));
            int h = oembed == null ? 0 : oembed.optInt("thumbnail_height", oembed.optInt("height", 0));
            p.previewW = w > 0 && h > 0 ? w : 4;
            p.previewH = w > 0 && h > 0 ? h : 3;
        }
    }

    /** Extracts playable video and gallery URLs. */
    private static void parseMedia(JSONObject post, PostItem p) {
        JSONObject media = post.optJSONObject("secure_media");
        if (media == null) media = post.optJSONObject("media");
        JSONObject rv = media == null ? null : media.optJSONObject("reddit_video");
        JSONObject preview = post.optJSONObject("preview");
        if (rv == null && preview != null) rv = preview.optJSONObject("reddit_video_preview");
        if (rv != null) {
            p.videoUrl = RAllFormat.cleanUrl(rv.optString("hls_url", ""));
            p.videoFallback = RAllFormat.cleanUrl(rv.optString("fallback_url", ""));
            p.videoDash = RAllFormat.cleanUrl(rv.optString("dash_url", ""));
            p.hasAudio = rv.optBoolean("has_audio", true) && !rv.optBoolean("is_gif", false);
            p.isGif = rv.optBoolean("is_gif", false);
            p.isVideo = true;
        } else if (preview != null) {
            JSONArray images = preview.optJSONArray("images");
            JSONObject image = images == null ? null : images.optJSONObject(0);
            JSONObject variants = image == null ? null : image.optJSONObject("variants");
            JSONObject mp4 = variants == null ? null : variants.optJSONObject("mp4");
            JSONObject src = mp4 == null ? null : mp4.optJSONObject("source");
            if (src != null) {
                p.videoFallback = RAllFormat.cleanUrl(src.optString("url", ""));
                p.isGif = true;
                p.isVideo = p.videoFallback != null;
            }
        }
        JSONObject meta = post.optJSONObject("media_metadata");
        JSONObject gallery = post.optJSONObject("gallery_data");
        JSONArray items = gallery == null ? null : gallery.optJSONArray("items");
        if (meta != null && items != null) {
            List<String> urls = new ArrayList<>();
            for (int i = 0; i < items.length(); i++) {
                JSONObject it = items.optJSONObject(i);
                JSONObject m = it == null ? null : meta.optJSONObject(it.optString("media_id", ""));
                JSONObject s = m == null ? null : m.optJSONObject("s");
                if (s == null) continue;
                String u = RAllFormat.cleanUrl(s.optString("u", s.optString("gif", "")));
                if (u != null) urls.add(u);
            }
            if (!urls.isEmpty()) {
                p.galleryUrls = urls;
                p.isGallery = true;
            }
        }
    }

    private static int parseColor(String hex, int fallback) {
        try {
            return TextUtils.isEmpty(hex) ? fallback : Color.parseColor(hex);
        } catch (Throwable t) {
            return fallback;
        }
    }

    private static String fetchAuthorizedJson(String urlStr, String bearerToken, String userAgent) throws Exception {
        HttpURLConnection conn = null;
        try {
            URL url = new URL(urlStr);
            conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            conn.setConnectTimeout(10000);
            conn.setReadTimeout(10000);
            conn.setRequestProperty("User-Agent", userAgent);
            conn.setRequestProperty("Accept", "application/json");
            conn.setRequestProperty("Authorization", "Bearer " + bearerToken);
            conn.setUseCaches(false);
            conn.setRequestProperty("Cache-Control", "no-cache");
            int code = conn.getResponseCode();
            String body = readStream(code >= 200 && code < 300 ? conn.getInputStream() : conn.getErrorStream());
            if (code < 200 || code >= 300) {
                throw new HttpStatusException(code);
            }
            return body;
        } finally {
            if (conn != null) conn.disconnect();
        }
    }

    private static String readStream(InputStream is) throws Exception {
        if (is == null) return "";
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line);
            }
            return sb.toString();
        }
    }

    // endregion

    // region Images

    private void loadImage(ImageView view, String url, int targetWidth) {
        view.setTag(url);
        if (url == null) {
            view.setImageDrawable(null);
            return;
        }
        Bitmap cached = imageCache.get(url);
        if (cached != null) {
            view.setImageBitmap(cached);
            return;
        }
        view.setImageDrawable(null);
        imageExecutor.execute(() -> {
            Bitmap bmp = downloadBitmap(url, targetWidth);
            if (bmp == null) return;
            imageCache.put(url, bmp);
            mainHandler.post(() -> {
                if (url.equals(view.getTag())) view.setImageBitmap(bmp);
            });
        });
    }

    private static Bitmap downloadBitmap(String url, int targetWidth) {
        HttpURLConnection conn = null;
        try {
            conn = (HttpURLConnection) new URL(url).openConnection();
            conn.setConnectTimeout(10000);
            conn.setReadTimeout(15000);
            conn.setRequestProperty("User-Agent", RAllOAuth.WEBVIEW_USER_AGENT);
            if (conn.getResponseCode() != 200) return null;
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            try (InputStream in = conn.getInputStream()) {
                byte[] buf = new byte[16384];
                int n;
                while ((n = in.read(buf)) > 0) out.write(buf, 0, n);
            }
            byte[] bytes = out.toByteArray();
            BitmapFactory.Options bounds = new BitmapFactory.Options();
            bounds.inJustDecodeBounds = true;
            BitmapFactory.decodeByteArray(bytes, 0, bytes.length, bounds);
            int sample = 1;
            while (targetWidth > 0 && bounds.outWidth / (sample * 2) >= targetWidth) sample *= 2;
            BitmapFactory.Options opts = new BitmapFactory.Options();
            opts.inSampleSize = sample;
            return BitmapFactory.decodeByteArray(bytes, 0, bytes.length, opts);
        } catch (Throwable t) {
            return null;
        } finally {
            if (conn != null) conn.disconnect();
        }
    }

    /** Shows flair text with its emojis drawn inline at text height; emojis still loading leave a gap. */
    private void bindFlair(TextView view, PostItem item) {
        List<RAllFlair.Part> parts = item.flairParts;
        if (parts == null || parts.isEmpty()) {
            view.setTag(null);
            view.setVisibility(View.GONE);
            return;
        }
        view.setTag(item.id);
        view.setVisibility(View.VISIBLE);
        int size = Math.round(view.getTextSize() * 1.2f);
        android.text.SpannableStringBuilder sb = new android.text.SpannableStringBuilder();
        for (RAllFlair.Part part : parts) {
            if (!part.isEmoji()) {
                sb.append(part.text);
                continue;
            }
            Bitmap bmp = imageCache.get(part.emojiUrl);
            if (bmp == null) {
                final String url = part.emojiUrl;
                imageExecutor.execute(() -> {
                    Bitmap loaded = downloadBitmap(url, size);
                    if (loaded == null) return;
                    imageCache.put(url, loaded);
                    mainHandler.post(() -> {
                        if (item.id.equals(view.getTag())) bindFlair(view, item);
                    });
                });
                sb.append(" ");
                continue;
            }
            android.graphics.drawable.BitmapDrawable d =
                new android.graphics.drawable.BitmapDrawable(getResources(), bmp);
            int w = bmp.getHeight() > 0 ? Math.round(size * (bmp.getWidth() / (float) bmp.getHeight())) : size;
            d.setBounds(0, 0, w, size);
            int start = sb.length();
            sb.append(part.text.isEmpty() ? "?" : part.text);
            sb.setSpan(new android.text.style.ImageSpan(d, android.text.style.DynamicDrawableSpan.ALIGN_BASELINE),
                start, sb.length(), android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        }
        view.setText(sb);
        // Screen readers get the words, not the emoji codes under the images.
        view.setContentDescription(item.flair.isEmpty() ? null : "Flair: " + item.flair);
    }

    // endregion

    // region Post rows

    private GradientDrawable pill(int color) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(dp(20));
        return d;
    }

    private GradientDrawable rounded(int color, int radiusDp) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(dp(radiusDp));
        return d;
    }

    private TextView makePill(String text) {
        TextView t = new TextView(this);
        t.setText(text);
        t.setTextColor(RAllUi.TEXT);
        t.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        t.setTypeface(Typeface.DEFAULT_BOLD);
        t.setGravity(Gravity.CENTER);
        t.setPadding(dp(12), 0, dp(12), 0);
        t.setBackground(pill(RAllUi.PILL));
        return t;
    }

    private TextView makeTag(String text, int color) {
        TextView t = new TextView(this);
        t.setText(text);
        t.setTextColor(Color.WHITE);
        t.setTextSize(TypedValue.COMPLEX_UNIT_SP, 10);
        t.setTypeface(Typeface.DEFAULT_BOLD);
        t.setPadding(dp(6), dp(1), dp(6), dp(1));
        t.setBackground(rounded(color, 4));
        return t;
    }

    private static final class RowHolder {
        ImageView subIcon;
        TextView subLetter;
        TextView header;
        LinearLayout tags;
        TextView title;
        TextView flair;
        TextView body;
        FrameLayout media;
        ImageView mediaImage;
        TextView mediaOverlay;
        TextView mediaLabel;
        ImageView thumb;
        RAllUi.VoteBar vote;
        RAllUi.ActionPill comments;
        RAllUi.ActionPill share;
        /** Post view: an inline player/gallery lives in {@link #media}; keep it shown across re-binds. */
        boolean inlineMedia;
        /** Images / GIFs embedded in a text post (post view only). */
        LinearLayout inlineBox;
        /** Text written with an image, gallery, video or link post; shown under the media in the post view. */
        TextView mediaText;
    }

    private View buildRow() {
        RowHolder h = new RowHolder();
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.VERTICAL);
        row.setPadding(dp(16), dp(12), dp(16), dp(10));
        row.setBackgroundColor(RAllUi.BG);

        // Header: icon · r/sub · 5h   [NSFW]
        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);

        FrameLayout iconFrame = new FrameLayout(this);
        h.subLetter = new TextView(this);
        h.subLetter.setGravity(Gravity.CENTER);
        h.subLetter.setTextColor(Color.WHITE);
        h.subLetter.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
        h.subLetter.setTypeface(Typeface.DEFAULT_BOLD);
        iconFrame.addView(h.subLetter, new FrameLayout.LayoutParams(dp(24), dp(24)));
        h.subIcon = new ImageView(this);
        h.subIcon.setScaleType(ImageView.ScaleType.CENTER_CROP);
        GradientDrawable oval = new GradientDrawable();
        oval.setShape(GradientDrawable.OVAL);
        oval.setColor(Color.TRANSPARENT);
        h.subIcon.setBackground(oval);
        h.subIcon.setClipToOutline(true);
        iconFrame.addView(h.subIcon, new FrameLayout.LayoutParams(dp(24), dp(24)));
        header.addView(iconFrame, new LinearLayout.LayoutParams(dp(24), dp(24)));

        h.header = new TextView(this);
        h.header.setTextColor(RAllUi.TEXT_2);
        h.header.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        h.header.setSingleLine(true);
        h.header.setEllipsize(TextUtils.TruncateAt.END);
        LinearLayout.LayoutParams hLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        hLp.leftMargin = dp(8);
        header.addView(h.header, hLp);

        h.tags = new LinearLayout(this);
        h.tags.setOrientation(LinearLayout.HORIZONTAL);
        header.addView(h.tags);
        row.addView(header);

        // Title + optional compact thumbnail
        LinearLayout titleRow = new LinearLayout(this);
        titleRow.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout textCol = new LinearLayout(this);
        textCol.setOrientation(LinearLayout.VERTICAL);

        h.title = new TextView(this);
        h.title.setTextColor(RAllUi.TEXT);
        h.title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        h.title.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        h.title.setLineSpacing(dp(2), 1f);
        h.title.setMaxLines(4);
        h.title.setEllipsize(TextUtils.TruncateAt.END);
        textCol.addView(h.title);

        h.flair = new TextView(this);
        h.flair.setTextColor(RAllUi.TEXT);
        h.flair.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
        h.flair.setPadding(dp(8), dp(2), dp(8), dp(2));
        h.flair.setBackground(pill(RAllUi.PILL_ACTIVE));
        h.flair.setSingleLine(true);
        h.flair.setEllipsize(TextUtils.TruncateAt.END);
        LinearLayout.LayoutParams flairLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        flairLp.topMargin = dp(6);
        textCol.addView(h.flair, flairLp);

        h.body = new TextView(this);
        h.body.setTextColor(RAllUi.TEXT_2);
        h.body.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        h.body.setMaxLines(3);
        h.body.setEllipsize(TextUtils.TruncateAt.END);
        LinearLayout.LayoutParams bodyLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        bodyLp.topMargin = dp(6);
        textCol.addView(h.body, bodyLp);
        h.inlineBox = new LinearLayout(this);
        h.inlineBox.setOrientation(LinearLayout.VERTICAL);
        h.inlineBox.setVisibility(View.GONE);
        textCol.addView(h.inlineBox);

        LinearLayout.LayoutParams colLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        colLp.topMargin = dp(8);
        titleRow.addView(textCol, colLp);

        h.thumb = new ImageView(this);
        h.thumb.setScaleType(ImageView.ScaleType.CENTER_CROP);
        h.thumb.setBackground(rounded(RAllUi.MEDIA_BG, 8));
        h.thumb.setClipToOutline(true);
        LinearLayout.LayoutParams thumbLp = new LinearLayout.LayoutParams(dp(72), dp(72));
        thumbLp.leftMargin = dp(12);
        thumbLp.topMargin = dp(8);
        titleRow.addView(h.thumb, thumbLp);
        row.addView(titleRow);

        // Large media (card view)
        h.media = new FrameLayout(this);
        h.media.setBackground(rounded(RAllUi.MEDIA_BG, 16));
        h.media.setClipToOutline(true);
        h.mediaImage = new ImageView(this);
        h.mediaImage.setScaleType(ImageView.ScaleType.CENTER_CROP);
        h.media.addView(h.mediaImage, new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        h.mediaOverlay = new TextView(this);
        h.mediaOverlay.setGravity(Gravity.CENTER);
        h.mediaOverlay.setTextColor(RAllUi.TEXT);
        h.mediaOverlay.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        h.mediaOverlay.setTypeface(Typeface.DEFAULT_BOLD);
        h.media.addView(h.mediaOverlay, new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        h.mediaLabel = new TextView(this);
        h.mediaLabel.setTextColor(Color.WHITE);
        h.mediaLabel.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
        h.mediaLabel.setTypeface(Typeface.DEFAULT_BOLD);
        h.mediaLabel.setPadding(dp(8), dp(3), dp(8), dp(3));
        h.mediaLabel.setBackground(rounded(Color.parseColor("#B3000000"), 12));
        FrameLayout.LayoutParams labelLp = new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.BOTTOM | Gravity.START);
        labelLp.setMargins(dp(10), dp(10), dp(10), dp(10));
        h.media.addView(h.mediaLabel, labelLp);
        LinearLayout.LayoutParams mediaLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(200));
        mediaLp.topMargin = dp(10);
        row.addView(h.media, mediaLp);

        h.mediaText = new TextView(this);
        h.mediaText.setTextColor(RAllUi.TEXT);
        h.mediaText.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        h.mediaText.setVisibility(View.GONE);
        LinearLayout.LayoutParams mediaTextLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        mediaTextLp.topMargin = dp(10);
        row.addView(h.mediaText, mediaTextLp);

        // Action pills
        LinearLayout actions = new LinearLayout(this);
        actions.setOrientation(LinearLayout.HORIZONTAL);
        actions.setGravity(Gravity.CENTER_VERTICAL);
        h.vote = new RAllUi.VoteBar(this, true);
        h.comments = new RAllUi.ActionPill(this, RAllUi.Icon.COMMENT, "", true);
        h.share = new RAllUi.ActionPill(this, RAllUi.Icon.SHARE, "Share", true);
        LinearLayout.LayoutParams p1 = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, dp(32));
        actions.addView(h.vote, p1);
        LinearLayout.LayoutParams p2 = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, dp(32));
        p2.leftMargin = dp(8);
        actions.addView(h.comments, p2);
        LinearLayout.LayoutParams p3 = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, dp(32));
        p3.leftMargin = dp(8);
        actions.addView(h.share, p3);
        LinearLayout.LayoutParams actLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        actLp.topMargin = dp(10);
        row.addView(actions, actLp);

        row.setTag(h);
        return row;
    }

    private void bindRow(View row, PostItem item) {
        bindRow(row, item, false);
    }

    private void bindRow(View row, PostItem item, boolean detail) {
        RowHolder h = (RowHolder) row.getTag();
        boolean compact = compactView && !detail;
        long now = System.currentTimeMillis() / 1000L;

        // Subreddit icon (falls back to a coloured letter avatar).
        String letter = item.subreddit.isEmpty() ? "r" : item.subreddit.substring(0, 1).toUpperCase();
        h.subLetter.setText(letter);
        GradientDrawable letterBg = new GradientDrawable();
        letterBg.setShape(GradientDrawable.OVAL);
        letterBg.setColor(item.subredditColor != 0 ? item.subredditColor : avatarColor(item.subreddit));
        h.subLetter.setBackground(letterBg);
        loadImage(h.subIcon, item.subredditIcon, dp(24));

        if (detail) {
            SpannableStringBuilder hb = new SpannableStringBuilder();
            appendLink(hb, "r/" + item.subreddit, RAllUi.TEXT, true, () -> openSubreddit(item));
            hb.append(" • ").append(RAllFormat.timeAgo(item.createdUtc, now));
            if (!TextUtils.isEmpty(item.author)) {
                hb.append(" • ");
                appendLink(hb, "u/" + item.author, RAllUi.LINK, false, () -> openUser(item.author));
            }
            h.header.setText(hb);
            h.header.setMovementMethod(LinkMovementMethod.getInstance());
            h.header.setOnClickListener(null);
        } else {
            h.header.setText("r/" + item.subreddit + " • " + RAllFormat.timeAgo(item.createdUtc, now));
            h.header.setOnClickListener(v -> openSubreddit(item));
        }
        h.tags.removeAllViews();
        if (item.over18) addTag(h, "NSFW", RAllUi.NSFW);
        if (item.spoiler) addTag(h, "SPOILER", RAllUi.SPOILER);

        h.title.setText(item.title);
        h.title.setMaxLines(detail ? Integer.MAX_VALUE : 4);
        boolean dim = !detail && RAllFeedHelper.isDimReadEnabled() && RAllFeedHelper.readPosts().contains(item.id);
        h.title.setTextColor(dim ? RAllUi.TEXT_2 : RAllUi.TEXT);
        bindFlair(h.flair, item);

        boolean coverNsfw = item.over18 && !RAllFeedHelper.isShowNsfwMediaEnabled();
        boolean obscured = (coverNsfw || item.spoiler) && !revealed.contains(item.id);
        boolean hasPreview = item.previewUrl != null && item.previewW > 0 && item.previewH > 0;
        boolean showBody = !compact && item.isSelf && !TextUtils.isEmpty(item.selftext);
        h.body.setVisibility(showBody ? View.VISIBLE : View.GONE);
        if (showBody && detail) {
            h.body.setMaxLines(Integer.MAX_VALUE);
            h.body.setTextColor(RAllUi.TEXT);
            h.body.setText(renderBody(item.selftextHtml, item.selftext, item.inlineMedia));
            h.body.setMovementMethod(LinkMovementMethod.getInstance());
        } else if (showBody) {
            h.body.setMaxLines(3);
            h.body.setTextColor(RAllUi.TEXT_2);
            h.body.setMovementMethod(null);
            h.body.setText(item.selftext.trim());
        }
        boolean showMediaText = detail && !item.isSelf && !TextUtils.isEmpty(item.selftext);
        h.mediaText.setVisibility(showMediaText ? View.VISIBLE : View.GONE);
        if (showMediaText) {
            h.mediaText.setText(renderBody(item.selftextHtml, item.selftext, null));
            h.mediaText.setMovementMethod(LinkMovementMethod.getInstance());
        }

        if (compact || (!hasPreview && !item.isSelf)) {
            // Compact row: small thumbnail on the right.
            h.media.setVisibility(View.GONE);
            String thumbUrl = hasPreview ? item.previewUrl : item.thumbnailUrl;
            boolean showThumb = thumbUrl != null && !item.isSelf;
            h.thumb.setVisibility(showThumb ? View.VISIBLE : View.GONE);
            if (showThumb) {
                if (obscured) {
                    h.thumb.setTag(null);
                    h.thumb.setImageDrawable(new ColorDrawable(RAllUi.PILL_ACTIVE));
                } else {
                    loadImage(h.thumb, thumbUrl, dp(72) * 2);
                }
                h.thumb.setOnClickListener(v -> openMedia(item));
            }
        } else if (hasPreview) {
            h.thumb.setVisibility(View.GONE);
            h.media.setVisibility(View.VISIBLE);
            int width = screenWidth - dp(32);
            int height = (int) Math.min(width * 1.25f, Math.max(width * 0.5f, width * (item.previewH / (float) item.previewW)));
            ViewGroup.LayoutParams lp = h.media.getLayoutParams();
            lp.height = height;
            h.media.setLayoutParams(lp);
            if (obscured) {
                h.mediaImage.setTag(null);
                h.mediaImage.setImageDrawable(null);
                h.mediaOverlay.setVisibility(View.VISIBLE);
                h.mediaOverlay.setText(coverNsfw ? "NSFW\nTap to view" : "Spoiler\nTap to view");
                h.mediaOverlay.setBackgroundColor(RAllUi.PILL_ACTIVE);
                h.media.setOnClickListener(v -> {
                    revealed.add(item.id);
                    adapter.notifyDataSetChanged();
                });
            } else {
                h.mediaOverlay.setVisibility(View.GONE);
                h.media.setOnClickListener(v -> {
                    if (detail || item.isVideo || item.isGallery || item.gifUrl != null || isImagePost(item)) {
                        openMedia(item);
                    }
                    else openPost(item);
                });
                loadImage(h.mediaImage, item.previewUrl, width);
            }
            String label = item.gifUrl != null ? "GIF" : item.isVideo ? (item.isGif ? "GIF" : "▶  Video")
                : item.isGallery ? "1 / " + (item.galleryUrls == null ? "?" : item.galleryUrls.size())
                : (item.domain.startsWith("i.") || item.domain.startsWith("self.")) ? null : item.domain;
            h.mediaLabel.setVisibility(label == null ? View.GONE : View.VISIBLE);
            h.mediaLabel.setText(label);
        } else {
            h.thumb.setVisibility(View.GONE);
            h.media.setVisibility(View.GONE);
        }

        if (detail) bindInlineMedia(h.inlineBox, item.inlineMedia, screenWidth - dp(32), item.title);
        else h.inlineBox.setVisibility(View.GONE);
        if (h.inlineMedia) {
            h.media.setVisibility(View.VISIBLE);
            h.thumb.setVisibility(View.GONE);
            h.mediaLabel.setVisibility(View.GONE);
            h.mediaOverlay.setVisibility(View.GONE);
        }
        bindPostActions(h.vote, h.comments, h.share, item, v -> {
            if (!detail) openPost(item);
        });
    }

    private void addTag(RowHolder h, String text, int color) {
        TextView tag = makeTag(text, color);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.leftMargin = dp(6);
        h.tags.addView(tag, lp);
    }

    private static int avatarColor(String name) {
        int[] palette = {
            Color.parseColor("#FF4500"), Color.parseColor("#0079D3"), Color.parseColor("#46D160"),
            Color.parseColor("#FFB000"), Color.parseColor("#7193FF"), Color.parseColor("#FF66AC"),
            Color.parseColor("#00A6A5"), Color.parseColor("#9147FF"),
        };
        return palette[Math.abs(name.hashCode() % palette.length)];
    }

    private int dp(int value) {
        return Math.round(TypedValue.applyDimension(
            TypedValue.COMPLEX_UNIT_DIP, value, getResources().getDisplayMetrics()
        ));
    }

    // region In-r/all navigation & forward pill

    private static final class Snapshot {
        String path;
        String sort;
        String time;
        String after;
        boolean fromGoTo;
        View post;
        Runnable postRefresher;
        List<PostItem> posts;
        int first;
        int top;
    }

    private Snapshot snapshot() {
        Snapshot sn = new Snapshot();
        sn.path = currentPath;
        sn.sort = sort;
        sn.time = time;
        sn.after = afterToken;
        sn.fromGoTo = currentFromGoTo;
        sn.post = parkedPost;
        sn.postRefresher = parkedPostRefresher;
        sn.posts = new ArrayList<>(posts);
        sn.first = listView.getFirstVisiblePosition();
        View top = listView.getChildAt(0);
        sn.top = top == null ? 0 : top.getTop() - listView.getPaddingTop();
        return sn;
    }

    private void restoreSnapshot(Snapshot sn) {
        loadGeneration++; // drop any in-flight load for the feed we're leaving
        loading = false;
        loadFailed = false;
        progressBar.setVisibility(View.INVISIBLE);
        currentPath = sn.path;
        currentFromGoTo = sn.fromGoTo;
        sort = sn.sort;
        time = sn.time;
        posts.clear();
        posts.addAll(sn.posts);
        afterToken = sn.after;
        adapter.notifyDataSetChanged();
        updateTitle();
        updateSortLabel();
        statusView.setVisibility(posts.isEmpty() ? View.VISIBLE : View.GONE);
        footerView.setText(afterToken != null ? "Loading…" : "You've reached the end");
        final int first = sn.first;
        final int top = sn.top;
        listView.post(() -> listView.setSelectionFromTop(first, top));
        if (posts.isEmpty()) loadPage(true);
        if (sn.post != null && sn.post.getParent() == contentFrame) {
            // Back to the post that was open when this place was left.
            sn.post.setVisibility(View.VISIBLE);
            overlays.add(sn.post);
            postOverlay = sn.post;
            postHeaderRefresher = sn.postRefresher;
            if (forwardPill != null) forwardPill.setVisibility(View.GONE);
            updateSystemBars();
        }
    }

    /**
     * Opens a subreddit or profile from wherever you are. From an open post, the post is hidden and kept on the
     * Back stack, so Back returns to it with its comments and scroll position. Anything else open (image viewer,
     * video, comment box) is closed as before.
     */
    private void openInsideKeepingPost(String path) {
        boolean onlyPostOpen = overlays.size() == 1 && overlays.get(0) == postOverlay && postOverlay != null;
        if (!onlyPostOpen || path.equalsIgnoreCase(currentPath)) {
            while (!overlays.isEmpty()) popOverlay(true);
            navigateTo(path);
            return;
        }
        View post = postOverlay;
        pausePlayers(post);
        hideKeyboard(post);
        post.setVisibility(View.GONE);
        overlays.clear();
        updateSystemBars();
        parkedPost = post;
        parkedPostRefresher = postHeaderRefresher;
        navigateTo(path);
        parkedPost = null;
        parkedPostRefresher = null;
    }

    /** A post hidden by {@link #openInsideKeepingPost}; {@link #snapshot()} stores it with the place it covers. */
    private View parkedPost;
    private Runnable parkedPostRefresher;

    private static boolean isRootPath(String path) {
        return path == null || "/r/all".equalsIgnoreCase(path);
    }

    /** Opens a subreddit (or other listing) inside r/all; Back returns to the previous feed and position. */
    private void navigateTo(String path) {
        navigateTo(path, false);
    }

    /**
     * @param fromGoTo the place comes from the Go to box. It then replaces a place that also came from Go to, so
     *                 Back returns to where the first Go to started instead of stepping through every jump.
     */
    private void navigateTo(String path, boolean fromGoTo) {
        if (path.equalsIgnoreCase(currentPath)) return;
        if (!(fromGoTo && currentFromGoTo)) navStack.push(snapshot());
        currentFromGoTo = fromGoTo;
        if (!path.startsWith("/user/") && currentPath != null && currentPath.startsWith("/user/")) {
            // Leaving a profile for a subreddit: use r/all's saved sort, not the profile's New.
            sort = getPrefs().getString(KEY_SORT, "hot");
            time = getPrefs().getString(KEY_TIME, "day");
            updateSortLabel();
        }
        if (path.startsWith("/user/")) {
            // A profile starts on New: r/all's sort (such as Top of this week) often leaves a profile empty.
            // Back restores r/all's own sort from the snapshot.
            sort = "new";
            updateSortLabel();
        }
        hideForwardPill();
        currentPath = path;
        posts.clear();
        afterToken = null;
        adapter.notifyDataSetChanged();
        updateTitle();
        listView.setSelection(0);
        loadPage(true);
    }

    private void updateTitle() {
        if (titleView != null) titleView.setText(RAllFormat.pathTitle(currentPath));
    }

    // region Go to and Random

    /** A non-2xx answer from oauth.reddit.com. The message stays "oauth HTTP <code>" as before. */
    static final class HttpStatusException extends IllegalStateException {
        final int code;

        HttpStatusException(int code) {
            super("oauth HTTP " + code);
            this.code = code;
        }
    }

    /** A readable message when a subreddit listing failed because the subreddit is missing, private or banned. */
    private static String missingSubredditMessage(String path, Throwable e) {
        if (!(e instanceof HttpStatusException) || path == null) return null;
        int code = ((HttpStatusException) e).code;
        if (code != 403 && code != 404) return null;
        if (path.startsWith("/user/")) return RAllFormat.pathTitle(path) + " doesn't exist or is suspended.";
        if (!path.startsWith("/r/")) return null;
        return RAllFormat.pathTitle(path) + " doesn't exist, is private or is banned.";
    }

    /** The "Go to" box: a name, a list joined by +, a user or a link, plus Random and recent places. */
    private void showGoToDialog() {
        final android.widget.EditText input = new android.widget.EditText(this);
        input.setSingleLine(true);
        input.setHint("Subreddit, a+b, u/name or link");
        input.setImeOptions(android.view.inputmethod.EditorInfo.IME_ACTION_GO);
        // A URI field gets no autocorrect or suggestions on common keyboards.
        input.setInputType(android.text.InputType.TYPE_CLASS_TEXT
            | android.text.InputType.TYPE_TEXT_VARIATION_URI
            | android.text.InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        int pad = dp(20);
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(pad, pad / 2, pad, 0);
        box.addView(input);

        final AlertDialog[] dialog = new AlertDialog[1];
        LinearLayout randoms = new LinearLayout(this);
        randoms.setOrientation(LinearLayout.HORIZONTAL);
        randoms.addView(goToChip("Random", () -> {
            dialog[0].dismiss();
            openRandom(false);
        }));
        if (RAllFeedHelper.isRandomNsfwEnabled()) {
            randoms.addView(goToChip("Random NSFW", () -> {
                dialog[0].dismiss();
                openRandom(true);
            }));
        }
        LinearLayout.LayoutParams rowLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        rowLp.topMargin = dp(12);
        box.addView(randoms, rowLp);

        List<String> recent = RAllFeedHelper.getRecentPaths();
        if (!recent.isEmpty()) {
            final List<View> recentViews = new ArrayList<>();
            LinearLayout header = new LinearLayout(this);
            header.setOrientation(LinearLayout.HORIZONTAL);
            header.setGravity(Gravity.CENTER_VERTICAL);
            TextView label = new TextView(this);
            label.setText("Recent");
            label.setTextColor(RAllUi.TEXT_2);
            label.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
            header.addView(label, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            TextView clearAll = new TextView(this);
            clearAll.setText("Clear all");
            clearAll.setTextColor(RAllUi.TEXT_2);
            clearAll.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
            clearAll.setTypeface(Typeface.DEFAULT_BOLD);
            clearAll.setPadding(dp(12), dp(6), 0, dp(6));
            clearAll.setContentDescription("Clear all recent places");
            header.addView(clearAll);
            LinearLayout.LayoutParams headerLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            headerLp.topMargin = dp(10);
            box.addView(header, headerLp);
            recentViews.add(header);
            final int[] shown = {recent.size()};
            for (String path : recent) {
                LinearLayout row = new LinearLayout(this);
                row.setOrientation(LinearLayout.HORIZONTAL);
                row.setGravity(Gravity.CENTER_VERTICAL);
                TextView name = new TextView(this);
                name.setText(RAllFormat.pathTitle(path));
                name.setTextColor(RAllUi.TEXT);
                name.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
                name.setSingleLine(true);
                name.setEllipsize(TextUtils.TruncateAt.END);
                name.setPadding(0, dp(10), 0, dp(10));
                row.addView(name, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
                TextView remove = new TextView(this);
                remove.setText("\u00D7");
                remove.setTextColor(RAllUi.TEXT_2);
                remove.setTextSize(TypedValue.COMPLEX_UNIT_SP, 20);
                remove.setGravity(Gravity.CENTER);
                remove.setPadding(dp(14), dp(4), dp(4), dp(4));
                remove.setContentDescription("Remove " + RAllFormat.pathTitle(path) + " from recent");
                row.addView(remove);
                Runnable removeRow = () -> {
                    List<String> left = new ArrayList<>(RAllFeedHelper.getRecentPaths());
                    left.removeIf(p -> p.equalsIgnoreCase(path));
                    RAllFeedHelper.setRecentPaths(left);
                    row.setVisibility(View.GONE);
                    if (--shown[0] <= 0) header.setVisibility(View.GONE);
                };
                remove.setOnClickListener(v -> removeRow.run());
                name.setOnClickListener(v -> {
                    dialog[0].dismiss();
                    goTo(path);
                });
                name.setOnLongClickListener(v -> {
                    removeRow.run();
                    return true;
                });
                box.addView(row);
                recentViews.add(row);
            }
            clearAll.setOnClickListener(v -> {
                RAllFeedHelper.setRecentPaths(new ArrayList<>());
                for (View view : recentViews) view.setVisibility(View.GONE);
            });
        }
        android.widget.ScrollView scroll = new android.widget.ScrollView(this);
        scroll.addView(box);

        dialog[0] = new AlertDialog.Builder(this, RAllUi.dialogTheme())
            .setTitle("Go to")
            .setView(scroll)
            .setPositiveButton("Go", null)
            .setNegativeButton("Cancel", null)
            .create();
        Runnable submit = () -> {
            String path = RAllGoTo.parse(input.getText().toString());
            if (path == null) {
                input.setError(RAllGoTo.looksLikeUser(input.getText().toString())
                    ? "Not a valid username (3 to 20 letters, numbers, _ or -)"
                    : "Not a subreddit name (2 to 21 letters, numbers or _)");
                return;
            }
            dialog[0].dismiss();
            goTo(path);
        };
        input.setOnEditorActionListener((v, actionId, event) -> {
            submit.run();
            return true;
        });
        dialog[0].setOnShowListener(d -> dialog[0].getButton(AlertDialog.BUTTON_POSITIVE)
            .setOnClickListener(v -> submit.run()));
        dialog[0].show();
        if (dialog[0].getWindow() != null) {
            // Resize with the keyboard so Go and Cancel stay visible above it; the list scrolls instead.
            dialog[0].getWindow().setSoftInputMode(
                android.view.WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
        }
    }

    private TextView goToChip(String label, Runnable action) {
        TextView chip = new TextView(this);
        chip.setText(label);
        chip.setTextColor(RAllUi.TEXT);
        chip.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        chip.setTypeface(Typeface.DEFAULT_BOLD);
        chip.setGravity(Gravity.CENTER);
        chip.setPadding(dp(14), dp(8), dp(14), dp(8));
        chip.setBackground(pill(RAllUi.PILL));
        chip.setOnClickListener(v -> action.run());
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.rightMargin = dp(8);
        chip.setLayoutParams(lp);
        return chip;
    }

    /** Opens a path from the Go to box inside r/all and remembers it. */
    private void goTo(String path) {
        if (RAllGoTo.isRandom(path)) {
            openRandom(RAllGoTo.RANDOM_NSFW.equals(path));
            return;
        }
        // Incognito leaves no history, so places opened in it don't join the recent list.
        pendingRecentPath = isIncognitoOn() ? null : path;
        while (!overlays.isEmpty()) popOverlay(true);
        navigateTo(path, true);
    }

    /** Adds a subreddit to Reddit's "Recently visited" list. Runs on the loader thread; failures are only logged. */
    private void recordVisit(String name, String databaseName, String token) {
        try {
            JSONObject about = new JSONObject(fetchAuthorizedJson(
                "https://oauth.reddit.com/r/" + name + "/about?raw_json=1", token, userAgent()));
            RAllRecentVisits.record(getApplicationContext(), databaseName,
                RAllRecentVisits.row(about.optJSONObject("data"), System.currentTimeMillis()));
        } catch (Throwable t) {
            CrashLogHelper.logException("RAllActivity", t);
        }
    }

    private static boolean isIncognitoOn() {
        try {
            return IncognitoQuickToggleHelper.isIncognitoActive();
        } catch (Throwable t) {
            return false;
        }
    }

    /** A place opened from the Go to box; it joins the recent list once its first page has posts. */
    private String pendingRecentPath;

    private void rememberIfPendingRecent(String path, boolean hasPosts) {
        if (pendingRecentPath == null || !pendingRecentPath.equalsIgnoreCase(path)) return;
        pendingRecentPath = null;
        if (hasPosts && !isIncognitoOn()) RAllFeedHelper.setRecentPaths(RAllGoTo.withRecent(RAllFeedHelper.getRecentPaths(), path));
    }

    /** Bumped on each Random request so only the newest one navigates. */
    private int randomGeneration;

    /** Looks up a random subreddit in the background and opens it inside r/all. */
    private void openRandom(boolean nsfw) {
        if (nsfw && !RAllFeedHelper.isRandomNsfwEnabled()) {
            Toast.makeText(this, "Random NSFW is off. Turn on \"Allow Random NSFW\" in redditpatch settings.",
                Toast.LENGTH_LONG).show();
            return;
        }
        final int generation = ++randomGeneration;
        final String acct = feedAccount();
        final String source = RAllFeedHelper.getRandomSource();
        final SubredditFilter filter = RAllFeedHelper.isSubredditFilterEnabled()
            ? RAllFeedHelper.getSubredditFilter() : null;
        progressBar.setVisibility(View.VISIBLE);
        Toast.makeText(this, "Finding a random subreddit…", Toast.LENGTH_SHORT).show();
        new Thread(() -> {
            String name = null;
            String error = null;
            try {
                String token = getValidAccessToken(acct);
                name = RAllRandom.pick(nsfw, source, token, userAgent(), filter == null ? null : filter::matches);
            } catch (Throwable t) {
                CrashLogHelper.logException("RAllActivity", t);
                error = t.getMessage();
            }
            final String picked = name;
            final String failure = error;
            mainHandler.post(() -> {
                if (generation != randomGeneration || isFinishing()) return;
                if (!loading) progressBar.setVisibility(View.INVISIBLE);
                if (picked == null) {
                    Toast.makeText(this, failure != null ? failure : "Couldn't find a random subreddit",
                        Toast.LENGTH_LONG).show();
                    return;
                }
                if (nsfw) {
                    // 18+ subreddits open in Reddit itself, which handles their age gate; Back comes to r/all.
                    openSubredditInReddit(picked, true);
                    return;
                }
                while (!overlays.isEmpty()) popOverlay(true);
                navigateTo("/r/" + picked);
            });
        }, "rall-random").start();
    }

    // endregion

    private void scrollToTopRememberingPosition() {
        if (listView == null) return;
        rememberPositionForForward();
        listView.setSelection(0);
    }

    /** Saves the current feed position so the forward pill can bring the user back to it. */
    private void rememberPositionForForward() {
        if (posts.isEmpty() || listView.getFirstVisiblePosition() < 1) return;
        forwardSnapshot = snapshot();
        showForwardPill();
    }

    private void buildForwardPill() {
        LinearLayout pillView = new LinearLayout(this);
        pillView.setOrientation(LinearLayout.HORIZONTAL);
        pillView.setGravity(Gravity.CENTER_VERTICAL);
        pillView.setPadding(dp(16), dp(4), dp(4), dp(4));
        pillView.setBackground(pill(RAllUi.ACCENT));
        pillView.setElevation(dp(8));
        TextView label = new TextView(this);
        label.setText("↓  Back to where you were");
        label.setTextColor(Color.WHITE);
        label.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        label.setTypeface(Typeface.DEFAULT_BOLD);
        pillView.addView(label);
        TextView close = new TextView(this);
        close.setText("✕");
        close.setTextColor(Color.WHITE);
        close.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        close.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams closeLp = new LinearLayout.LayoutParams(dp(36), dp(36));
        closeLp.leftMargin = dp(4);
        pillView.addView(close, closeLp);
        View.OnClickListener go = v -> {
            Snapshot sn = forwardSnapshot;
            hideForwardPill();
            if (sn != null) restoreSnapshot(sn);
        };
        pillView.setOnClickListener(go);
        label.setOnClickListener(go);
        close.setOnClickListener(v -> hideForwardPill());
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT,
            Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL);
        lp.bottomMargin = dp(24);
        pillView.setVisibility(View.GONE);
        contentFrame.addView(pillView, lp);
        forwardPill = pillView;
    }

    /** Distance scrolled by the user since the forward pill appeared, in px. */
    private int forwardScrolled;
    private int lastScrollFirst = -1;
    private int lastScrollTop;
    private boolean userScrolling;

    /**
     * Dismisses the forward pill once the user has scrolled the set distance (Settings → redditpatch);
     * programmatic jumps (refresh, title tap, restoring a position) don't count.
     */
    private void trackForwardScroll(AbsListView view, int first) {
        View top = view.getChildAt(0);
        if (top == null) return;
        int topY = top.getTop();
        if (forwardSnapshot != null && userScrolling && lastScrollFirst >= 0
            && RAllFeedHelper.isHideForwardOnScrollEnabled()) {
            int delta = first == lastScrollFirst ? topY - lastScrollTop
                : (first - lastScrollFirst) * Math.max(top.getHeight(), 1) + (lastScrollTop - topY);
            forwardScrolled += Math.abs(delta);
            if (forwardScrolled >= dp(RAllFeedHelper.getForwardHideScrollDp())) hideForwardPill();
        }
        lastScrollFirst = first;
        lastScrollTop = topY;
    }

    private void showForwardPill() {
        if (forwardPill == null) return;
        forwardScrolled = 0;
        userScrolling = false;
        lastScrollFirst = -1;
        forwardPill.setVisibility(View.VISIBLE);
        forwardPill.bringToFront();
    }

    private void hideForwardPill() {
        forwardSnapshot = null;
        if (forwardPill != null) forwardPill.setVisibility(View.GONE);
    }

    // endregion

    // region Voting & permissions

    private static final String KEY_SCOPE = "scope";
    private static final String VOTE_URL = "https://oauth.reddit.com/api/vote";
    private static final String COMMENT_URL = "https://oauth.reddit.com/api/comment";

    private boolean hasScope(String acct, String scope) {
        String granted = getPrefs().getString(acctKey(KEY_SCOPE, acct), "");
        return (" " + granted.replace(',', ' ') + " ").contains(" " + scope + " ");
    }

    /**
     * True when the current account may vote/comment from r/all. Otherwise explains why and offers the
     * one-time sign-in (also needed once by sign-ins made before voting/commenting existed).
     */
    private boolean ensureCanAct(String scope, String verb) {
        if (ANON.equals(account)) {
            Toast.makeText(this, "You're browsing anonymously (Incognito / logged out) — switch to an account to "
                + verb + ".", Toast.LENGTH_LONG).show();
            return false;
        }
        if (!hasUserToken(account)) {
            askSignIn("Sign in to " + verb, "r/all needs a one-time sign-in for u/" + account + " before you can "
                + verb + ".");
            return false;
        }
        if (!hasScope(account, scope)) {
            askSignIn("Allow voting & commenting", "Your r/all sign-in for u/" + account
                + " doesn't include permission to vote and comment yet. Sign in again once to allow it.");
            return false;
        }
        return true;
    }

    private void askSignIn(String title, String message) {
        new AlertDialog.Builder(this, RAllUi.dialogTheme())
            .setTitle(title)
            .setMessage(message)
            .setPositiveButton("Sign in", (d, w) -> startOAuthLogin())
            .setNegativeButton("Not now", null)
            .show();
    }

    private void bindPostActions(RAllUi.VoteBar vote, RAllUi.ActionPill comments, RAllUi.ActionPill share,
                                 PostItem item, View.OnClickListener onComments) {
        vote.bind(item.score, item.likes, false, dir -> votePost(item, dir));
        comments.setText(RAllFormat.formatCount(item.numComments));
        comments.setOnClickListener(onComments);
        share.setOnClickListener(v -> sharePost(item));
    }

    private void votePost(PostItem item, int dir) {
        if (item.archived) {
            Toast.makeText(this, "This post is archived — voting is closed", Toast.LENGTH_SHORT).show();
            return;
        }
        if (!ensureCanAct("vote", "vote")) return;
        final int oldLikes = item.likes;
        item.score += dir - oldLikes;
        item.likes = dir;
        notifyVoteChanged();
        sendVote(item.id, dir, (code, msg) -> {
            item.score -= dir - oldLikes;
            item.likes = oldLikes;
            notifyVoteChanged();
            showActionError("Vote", code, msg);
        });
    }

    private void voteComment(RAllComments.CommentItem c, int dir, Runnable changed) {
        if (c.archived) {
            Toast.makeText(this, "This thread is archived — voting is closed", Toast.LENGTH_SHORT).show();
            return;
        }
        if (!ensureCanAct("vote", "vote")) return;
        final int oldLikes = c.likes;
        c.score += dir - oldLikes;
        c.likes = dir;
        changed.run();
        sendVote(c.id, dir, (code, msg) -> {
            c.score -= dir - oldLikes;
            c.likes = oldLikes;
            changed.run();
            showActionError("Vote", code, msg);
        });
    }

    private void notifyVoteChanged() {
        adapter.notifyDataSetChanged();
        if (postHeaderRefresher != null) postHeaderRefresher.run();
        if (videoActionsRefresher != null) videoActionsRefresher.run();
    }

    private void showActionError(String what, int code, String msg) {
        if (code == 401 || code == 403) {
            getPrefs().edit().remove(acctKey(KEY_SCOPE, account)).apply();
            askSignIn("Sign in again", "Reddit didn't accept r/all's sign-in for u/" + account + " (HTTP " + code
                + "). Sign in again to " + (what.equals("Vote") ? "vote" : "comment") + ".");
        } else {
            Toast.makeText(this, what + " failed: " + (msg != null ? msg : "HTTP " + code), Toast.LENGTH_LONG).show();
        }
    }

    private interface Failure {
        void onFail(int code, String message);
    }

    private void sendVote(String fullname, int dir, Failure onFail) {
        final String acct = account;
        executor.execute(() -> {
            int code = 0;
            String msg = null;
            try {
                HttpResult r = postAsAccount(acct, VOTE_URL,
                    "id=" + RAllOAuth.encode(fullname) + "&dir=" + dir + "&rank=2");
                code = r.code;
                if (code >= 200 && code < 300) return;
            } catch (Throwable t) {
                CrashLogHelper.logException("RAllActivity", t);
                msg = String.valueOf(t.getMessage());
            }
            final int c = code;
            final String m = msg;
            mainHandler.post(() -> onFail.onFail(c, m));
        });
    }

    private static final class HttpResult {
        int code;
        String body = "";
    }

    /** POSTs as {@code acct}; on 401 refreshes the access token once and retries. */
    private HttpResult postAsAccount(String acct, String url, String body) throws Exception {
        HttpResult r = postAuthorized(url, body, getValidAccessToken(acct, false));
        if (r.code == 401) r = postAuthorized(url, body, getValidAccessToken(acct, true));
        return r;
    }

    private HttpResult postAuthorized(String urlStr, String formBody, String token) throws Exception {
        HttpURLConnection conn = null;
        try {
            conn = (HttpURLConnection) new URL(urlStr).openConnection();
            conn.setRequestMethod("POST");
            conn.setDoOutput(true);
            conn.setConnectTimeout(10000);
            conn.setReadTimeout(15000);
            conn.setUseCaches(false);
            conn.setRequestProperty("Authorization", "Bearer " + token);
            conn.setRequestProperty("User-Agent", userAgent());
            conn.setRequestProperty("Content-Type", "application/x-www-form-urlencoded");
            try (OutputStream os = conn.getOutputStream()) {
                os.write(formBody.getBytes(StandardCharsets.UTF_8));
            }
            HttpResult r = new HttpResult();
            r.code = conn.getResponseCode();
            InputStream in = r.code >= 200 && r.code < 300 ? conn.getInputStream() : conn.getErrorStream();
            r.body = in == null ? "" : readStream(in);
            return r;
        } finally {
            if (conn != null) conn.disconnect();
        }
    }

    // endregion

    // region Overlays: image viewer & video player

    private View fullscreenVideoOverlay;
    private Runnable videoActionsRefresher;

    private void pushOverlay(View v) {
        v.setClickable(true);
        contentFrame.addView(v, new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        overlays.add(v);
        if (forwardPill != null) forwardPill.setVisibility(View.GONE);
        updateSystemBars();
    }

    /** Image viewer and video player: black in every theme, so the system bars go dark around them. */
    private void pushMediaOverlay(View v) {
        mediaOverlays.add(v);
        pushOverlay(v);
    }

    /**
     * Status and navigation bar look for what is on top: dark icons on a light r/all screen, light icons on a dark
     * one or on the image viewer and video player. The area behind the bars matches.
     */
    private void updateSystemBars() {
        try {
            if (contentFrame == null || shownPalette == null) return;
            boolean media = !overlays.isEmpty() && mediaOverlays.contains(overlays.get(overlays.size() - 1));
            contentFrame.setBackgroundColor(media ? Color.BLACK : RAllUi.BG);
            boolean lightBars = !shownPalette.dark && !media;
            int mask = android.view.WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS
                | android.view.WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS;
            android.view.WindowInsetsController c = getWindow().getDecorView().getWindowInsetsController();
            if (c == null) c = getWindow().getInsetsController();
            if (c != null) c.setSystemBarsAppearance(lightBars ? mask : 0, mask);
        } catch (Throwable t) {
            CrashLogHelper.logException("RAllActivity", t);
        }
    }

    private void popOverlay() {
        popOverlay(false);
    }

    private void popOverlay(boolean force) {
        if (overlays.isEmpty()) return;
        View v = overlays.get(overlays.size() - 1);
        if (!force && v == composerOverlay && composerInput != null
            && composerInput.getText().toString().trim().length() > 0) {
            new AlertDialog.Builder(this, RAllUi.dialogTheme())
                .setTitle("Discard comment?")
                .setPositiveButton("Discard", (d, w) -> popOverlay(true))
                .setNegativeButton("Keep editing", null)
                .show();
            return;
        }
        overlays.remove(overlays.size() - 1);
        mediaOverlays.remove(v);
        releasePlayers(v);
        if (v == composerOverlay) {
            hideKeyboard(v);
            composerOverlay = null;
            composerInput = null;
        }
        if (v == fullscreenVideoOverlay) {
            fullscreenVideoOverlay = null;
            videoActionsRefresher = null;
            setVideoFullscreen(false);
        }
        if (v == postOverlay) {
            postOverlay = null;
            postHeaderRefresher = null;
            adapter.notifyDataSetChanged();
        }
        contentFrame.removeView(v);
        updateSystemBars();
        if (overlays.isEmpty() && forwardSnapshot != null) showForwardPill();
    }

    private static void releasePlayers(View v) {
        if (v instanceof RAllVideoPlayer) {
            ((RAllVideoPlayer) v).release();
        } else if (v instanceof ViewGroup) {
            ViewGroup g = (ViewGroup) v;
            for (int i = 0; i < g.getChildCount(); i++) releasePlayers(g.getChildAt(i));
        }
    }

    private static void pausePlayers(View v) {
        if (v instanceof RAllVideoPlayer) {
            ((RAllVideoPlayer) v).pause();
        } else if (v instanceof ViewGroup) {
            ViewGroup g = (ViewGroup) v;
            for (int i = 0; i < g.getChildCount(); i++) pausePlayers(g.getChildAt(i));
        }
    }

    private void setVideoFullscreen(boolean on) {
        try {
            WindowInsetsController c = getWindow().getInsetsController();
            if (c != null) {
                if (on) {
                    c.setSystemBarsBehavior(WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE);
                    c.hide(WindowInsets.Type.systemBars());
                } else {
                    c.show(WindowInsets.Type.systemBars());
                }
            }
            setRequestedOrientation(on ? ActivityInfo.SCREEN_ORIENTATION_FULL_USER
                : ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED);
        } catch (Throwable t) {
            CrashLogHelper.logException("RAllActivity", t);
        }
    }

    private void hideKeyboard(View v) {
        try {
            InputMethodManager imm = (InputMethodManager) getSystemService(INPUT_METHOD_SERVICE);
            if (imm != null) imm.hideSoftInputFromWindow(v.getWindowToken(), 0);
        } catch (Throwable ignored) {
        }
    }

    private boolean hasVideo(PostItem p) {
        return p.isVideo && (p.videoUrl != null || p.videoFallback != null);
    }

    private boolean isImagePost(PostItem p) {
        if (p.isSelf || p.isVideo || p.isGallery) return false;
        String u = p.url == null ? "" : p.url.toLowerCase(Locale.US);
        return p.domain.startsWith("i.") || u.matches(".*\\.(jpe?g|png|gif|webp)(\\?.*)?$")
            || RAllMediaLinks.fromLink(p.url) != null;
    }

    private String fullImageUrl(PostItem item) {
        if (item.url != null && RAllMediaLinks.isGif(item.url)) return item.url;
        return item.url != null && item.url.matches("(?i).*\\.(jpe?g|png|webp)(\\?.*)?$") ? item.url : item.previewUrl;
    }

    /** Opens a post's media inside r/all: video player, image/gallery viewer, or the external link. */
    private void openMedia(PostItem item) {
        if (RAllFeedHelper.isMarkReadOnMediaEnabled()) {
            RAllFeedHelper.markRead(item.id);
            if (adapter != null) adapter.notifyDataSetChanged();
        }
        if (hasVideo(item)) {
            showVideo(item, 0, false);
        } else if (item.isGallery && item.galleryUrls != null && !item.galleryUrls.isEmpty()) {
            showImageViewer(item.galleryUrls, 0, item.title);
        } else if (item.gifUrl != null || isImagePost(item)) {
            List<String> one = new ArrayList<>();
            one.add(item.gifUrl != null ? item.gifUrl : fullImageUrl(item));
            showImageViewer(one, 0, item.title);
        } else if (!item.isSelf && !TextUtils.isEmpty(item.url) && !item.url.contains("reddit.com/")) {
            try {
                startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(item.url)));
            } catch (Throwable t) {
                Toast.makeText(this, "No app can open this link", Toast.LENGTH_SHORT).show();
            }
        } else {
            openPost(item);
        }
    }

    private void showImageViewer(List<String> urls, int index, String title) {
        pushMediaOverlay(new RAllImageViewer(this, urls, index, title, (v, u, w) -> loadAny(v, u, w, true),
            this::popOverlay));
    }

    /** Full-screen player with Reddit's chrome: title bar on top, vote / comments / share below. */
    private void showVideo(PostItem item, int fromMs, boolean fromPostView) {
        FrameLayout overlay = new FrameLayout(this);
        overlay.setBackgroundColor(Color.BLACK);
        RAllVideoPlayer player = new RAllVideoPlayer(this, item.videoUrl, item.videoFallback, item.isGif, true,
            this::loadImage, item.previewUrl);
        player.setAudio(item.videoDash, item.hasAudio);
        overlay.addView(player, new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        LinearLayout top = RAllUi.topBar(this, RAllUi.Icon.BACK, item.title, v -> popOverlay(), Color.TRANSPARENT,
            Color.WHITE);
        top.setBackground(new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
            new int[]{Color.parseColor("#B3000000"), Color.TRANSPARENT}));
        ImageView ext = RAllUi.iconButton(this, RAllUi.Icon.OPEN_EXTERNAL, Color.WHITE);
        ext.setOnClickListener(v -> openPostInReddit(item));
        top.addView(ext);
        overlay.addView(top, new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.TOP));

        LinearLayout actions = new LinearLayout(this);
        actions.setOrientation(LinearLayout.HORIZONTAL);
        actions.setGravity(Gravity.CENTER_VERTICAL);
        actions.setPadding(dp(12), 0, dp(12), 0);
        RAllUi.VoteBar vote = new RAllUi.VoteBar(this, true);
        RAllUi.ActionPill comments = new RAllUi.ActionPill(this, RAllUi.Icon.COMMENT, "", true);
        RAllUi.ActionPill share = new RAllUi.ActionPill(this, RAllUi.Icon.SHARE, "Share", true);
        actions.addView(vote, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, dp(34)));
        LinearLayout.LayoutParams pLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, dp(34));
        pLp.leftMargin = dp(8);
        actions.addView(comments, pLp);
        LinearLayout.LayoutParams sLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, dp(34));
        sLp.leftMargin = dp(8);
        actions.addView(share, sLp);
        View.OnClickListener toComments = v -> {
            popOverlay();
            if (!fromPostView) showPostView(item);
        };
        videoActionsRefresher = () -> bindPostActions(vote, comments, share, item, toComments);
        videoActionsRefresher.run();
        FrameLayout.LayoutParams aLp = new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.BOTTOM);
        aLp.bottomMargin = dp(64); // above the player's seek bar
        overlay.addView(actions, aLp);

        player.setListener(new RAllVideoPlayer.Listener() {
            @Override public void onFullscreen(RAllVideoPlayer p) {
                popOverlay();
            }

            @Override public void onControlsVisible(boolean visible) {
                float a = visible ? 1f : 0f;
                top.animate().alpha(a).setDuration(150).start();
                actions.animate().alpha(a).setDuration(150).start();
            }
        });
        fullscreenVideoOverlay = overlay;
        pushMediaOverlay(overlay);
        setVideoFullscreen(true);
        player.play(fromMs);
    }

    // endregion

    // region Post view (comments)

    private View postOverlay;
    private Runnable postHeaderRefresher;

    private void jumpTopLevel(ListView list, List<RAllComments.CommentItem> visible, boolean forward) {
        int headers = list.getHeaderViewsCount();
        int[] depths = new int[visible.size()];
        for (int i = 0; i < depths.length; i++) depths[i] = visible.get(i).depth;
        int current = list.getFirstVisiblePosition() - headers;
        // If the top row is only partly visible, treat the next one as current when going forward.
        View top = list.getChildAt(0);
        if (forward && current >= 0 && top != null && top.getTop() < -dp(8)) current++;
        int target = RAllComments.nextTopLevelIndex(depths, current, forward);
        if (target < 0) {
            if (!forward) list.setSelection(0);
            else Toast.makeText(this, "No more top-level comments", Toast.LENGTH_SHORT).show();
            return;
        }
        list.setSelectionFromTop(target + headers, 0);
    }

    private void showPostView(PostItem item) {
        revealed.add(item.id); // opening a post is consent to see its media
        RAllFeedHelper.markRead(item.id);
        if (adapter != null) adapter.notifyDataSetChanged();
        LinearLayout overlay = new LinearLayout(this);
        overlay.setOrientation(LinearLayout.VERTICAL);
        overlay.setBackgroundColor(RAllUi.BG);
        LinearLayout bar = RAllUi.topBar(this, RAllUi.Icon.BACK, "r/" + item.subreddit, v -> popOverlay(), RAllUi.BG);
        ImageView inReddit = RAllUi.iconButton(this, RAllUi.Icon.OPEN_EXTERNAL, RAllUi.TEXT);
        inReddit.setOnClickListener(v -> openPostInReddit(item));
        bar.addView(inReddit);
        overlay.addView(bar);
        overlay.addView(RAllUi.divider(this));

        ListView list = new ListView(this);
        list.setBackgroundColor(RAllUi.BG);
        list.setCacheColorHint(RAllUi.BG);
        list.setDivider(null);
        list.setSelector(new ColorDrawable(Color.TRANSPARENT));

        View header = buildRow();
        bindRow(header, item, true);
        attachInlineMedia(header, item);
        list.addHeaderView(header, null, false);
        postHeaderRefresher = () -> bindRow(header, item, true);

        TextView commentsStatus = RAllUi.text(this, 13, RAllUi.TEXT_2, false);
        commentsStatus.setPadding(dp(16), dp(14), dp(16), dp(10));
        commentsStatus.setText("Loading comments…");
        commentsStatus.setBackgroundColor(RAllUi.BG);
        list.addHeaderView(commentsStatus, null, false);

        final List<RAllComments.CommentItem> all = new ArrayList<>();
        final List<RAllComments.CommentItem> visible = new ArrayList<>();
        final BaseAdapter[] ref = new BaseAdapter[1];
        final Runnable recompute = () -> {
            visible.clear();
            for (int i = 0; i < all.size(); i++) {
                if (!RAllComments.isHidden(all, i)) visible.add(all.get(i));
            }
            ref[0].notifyDataSetChanged();
        };
        final ReplyStarter replies = (parent) -> {
            if (item.locked || item.archived) {
                Toast.makeText(this, item.locked ? "Comments are locked" : "This post is archived",
                    Toast.LENGTH_SHORT).show();
                return;
            }
            String parentId = parent == null ? item.id : parent.id;
            CharSequence quote = parent == null ? item.title : renderHtml(parent.bodyHtml, parent.body);
            int depth = parent == null ? 0 : parent.depth + 1;
            openComposer(parentId, parent == null ? null : parent.author, quote, depth, posted -> {
                if (parent == null) {
                    all.add(0, posted);
                } else {
                    parent.collapsed = false;
                    int idx = all.indexOf(parent);
                    all.add(idx + 1, posted);
                }
                item.numComments++;
                bindRow(header, item, true);
                recompute.run();
                commentsStatus.setText(RAllFormat.formatCount(item.numComments) + " comments");
                int pos = visible.indexOf(posted);
                if (pos >= 0) list.setSelection(pos + list.getHeaderViewsCount());
            });
        };
        BaseAdapter commentAdapter = new BaseAdapter() {
            @Override public int getCount() { return visible.size(); }
            @Override public Object getItem(int position) { return visible.get(position); }
            @Override public long getItemId(int position) { return position; }
            @Override
            public View getView(int position, View convertView, ViewGroup parent) {
                View row = convertView != null ? convertView : buildCommentRow();
                bindCommentRow(row, visible.get(position), item, all, recompute, replies);
                return row;
            }
        };
        ref[0] = commentAdapter;
        list.setAdapter(commentAdapter);
        if (RAllFeedHelper.isCommentNavEnabled()) {
            // RIF-style jump button: tap = next top-level comment, long-press = previous.
            FrameLayout listBox = new FrameLayout(this);
            listBox.addView(list, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT));
            TextView jump = new TextView(this);
            jump.setText("\u2193");
            jump.setTextColor(RAllUi.TEXT);
            jump.setTextSize(TypedValue.COMPLEX_UNIT_SP, 20);
            jump.setGravity(Gravity.CENTER);
            jump.setBackground(RAllUi.circle(RAllUi.PILL_ACTIVE));
            jump.setElevation(dp(4));
            jump.setContentDescription("Next top-level comment");
            FrameLayout.LayoutParams jLp = new FrameLayout.LayoutParams(dp(48), dp(48), Gravity.BOTTOM | Gravity.END);
            jLp.setMargins(0, 0, dp(16), dp(16));
            listBox.addView(jump, jLp);
            jump.setOnClickListener(v -> jumpTopLevel(list, visible, true));
            jump.setOnLongClickListener(v -> {
                jumpTopLevel(list, visible, false);
                return true;
            });
            overlay.addView(listBox, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        } else {
            overlay.addView(list, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        }

        // "Add a comment" bar, like Reddit's.
        overlay.addView(RAllUi.divider(this));
        LinearLayout composeBar = new LinearLayout(this);
        composeBar.setPadding(dp(12), dp(8), dp(12), dp(8));
        composeBar.setBackgroundColor(RAllUi.BG);
        TextView fakeInput = RAllUi.text(this, 14, RAllUi.TEXT_2, false);
        fakeInput.setText(item.locked ? "Comments are locked" : item.archived ? "Archived — no new comments"
            : "Add a comment");
        fakeInput.setGravity(Gravity.CENTER_VERTICAL);
        fakeInput.setPadding(dp(16), 0, dp(16), 0);
        fakeInput.setBackground(RAllUi.ripple(RAllUi.pill(this, RAllUi.PILL)));
        fakeInput.setOnClickListener(v -> replies.start(null));
        composeBar.addView(fakeInput, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(40)));
        overlay.addView(composeBar);

        postOverlay = overlay;
        pushOverlay(overlay);

        final String acct = feedAccount();
        executor.execute(() -> {
            try {
                String token = getValidAccessToken(acct);
                String json = fetchAuthorizedJson(
                    RAllFormat.buildCommentsUrl("https://oauth.reddit.com", item.permalink, "confidence"),
                    token, userAgent());
                RAllComments.Result result = RAllComments.parse(json, item.permalink);
                PostItem fresh = result.post == null ? null : parsePost(result.post);
                mainHandler.post(() -> {
                    if (postOverlay != overlay) return;
                    if (fresh != null) mergeFresh(item, fresh);
                    bindRow(header, item, true);
                    all.clear();
                    all.addAll(result.comments);
                    recompute.run();
                    commentsStatus.setText(all.isEmpty() ? "No comments yet — be the first."
                        : RAllFormat.formatCount(item.numComments) + " comments · tap a comment to collapse it");
                });
            } catch (Throwable t) {
                CrashLogHelper.logException("RAllActivity", t);
                mainHandler.post(() -> commentsStatus.setText("Couldn't load comments: " + t.getMessage()));
            }
        });
    }

    /** Post view header: an inline player for videos and a swipeable strip for galleries. */
    private void attachInlineMedia(View header, PostItem item) {
        RowHolder h = (RowHolder) header.getTag();
        int width = screenWidth - dp(32);
        if (hasVideo(item) || (item.isGallery && item.galleryUrls != null && !item.galleryUrls.isEmpty())) {
            ViewGroup.LayoutParams lp = h.media.getLayoutParams();
            if (h.media.getVisibility() != View.VISIBLE || lp.height <= 0) {
                h.media.setVisibility(View.VISIBLE);
                h.thumb.setVisibility(View.GONE);
                lp.height = hasVideo(item) ? width * 9 / 16 : width;
                h.media.setLayoutParams(lp);
            }
            h.mediaLabel.setVisibility(View.GONE);
            h.mediaOverlay.setVisibility(View.GONE);
            h.inlineMedia = true;
            FrameLayout.LayoutParams fill = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
            if (hasVideo(item)) {
                RAllVideoPlayer inline = new RAllVideoPlayer(this, item.videoUrl, item.videoFallback, item.isGif,
                    false, this::loadImage, item.previewUrl);
                inline.setAudio(item.videoDash, item.hasAudio);
                inline.setListener(new RAllVideoPlayer.Listener() {
                    @Override public void onFullscreen(RAllVideoPlayer p) {
                        int pos = p.safePosition();
                        p.pause();
                        showVideo(item, pos, true);
                    }

                    @Override public void onControlsVisible(boolean visible) {}
                });
                h.media.addView(inline, fill);
            } else {
                h.media.addView(RAllImageViewer.galleryStrip(this, item.galleryUrls, width, lp.height,
                    this::loadImage, i -> showImageViewer(item.galleryUrls, i, item.title)), fill);
            }
        }
    }

    private static void mergeFresh(PostItem item, PostItem fresh) {
        item.score = fresh.score;
        item.likes = fresh.likes;
        item.numComments = fresh.numComments;
        item.archived = fresh.archived;
        item.locked = fresh.locked;
        if (!TextUtils.isEmpty(fresh.selftextHtml)) item.selftextHtml = fresh.selftextHtml;
        if (!TextUtils.isEmpty(fresh.selftext)) item.selftext = fresh.selftext;
        if (item.videoUrl == null) item.videoUrl = fresh.videoUrl;
        if (item.videoFallback == null) item.videoFallback = fresh.videoFallback;
        if (item.videoDash == null) {
            item.videoDash = fresh.videoDash;
            item.hasAudio = fresh.hasAudio;
        }
        if (item.galleryUrls == null) item.galleryUrls = fresh.galleryUrls;
        if (TextUtils.isEmpty(item.author)) item.author = fresh.author;
    }

    /**
     * Replaces a "more replies" / "continue this thread" row with the comments it stands for, loaded inside r/all.
     * Long-pressing the row still opens the post in Reddit.
     */
    private void loadMoreComments(RAllComments.CommentItem more, PostItem post,
                                  List<RAllComments.CommentItem> all, Runnable recompute) {
        if (more.moreLoading) return;
        more.moreLoading = true;
        recompute.run();
        final View overlay = postOverlay;
        final String acct = feedAccount();
        executor.execute(() -> {
            try {
                String token = getValidAccessToken(acct);
                List<RAllComments.CommentItem> loaded;
                if (RAllComments.isContinueThread(more) || more.parentId.startsWith("t1_")) {
                    // Replies under a comment: load that comment's thread (the same comments endpoint the post
                    // view uses) and keep only what isn't on screen yet.
                    String json = fetchAuthorizedJson(RAllComments.continueThreadUrl("https://oauth.reddit.com",
                        post.permalink, more), token, userAgent());
                    java.util.Set<String> shown = new java.util.HashSet<>();
                    for (RAllComments.CommentItem c : all) {
                        if (!c.isMore) shown.add(c.id);
                    }
                    loaded = RAllComments.withoutShown(
                        RAllComments.continueThread(RAllComments.parse(json, post.permalink), more), shown);
                } else {
                    List<RAllComments.CommentItem> fromMore;
                    try {
                        String json = fetchAuthorizedJson(RAllComments.moreChildrenUrl("https://oauth.reddit.com",
                            post.id, more), token, userAgent());
                        fromMore = RAllComments.parseMoreChildren(json, more, post.permalink);
                    } catch (Throwable t) {
                        // morechildren refused: reload the post's comments with a bigger limit instead.
                        CrashLogHelper.logException("RAllActivity", t);
                        String json = fetchAuthorizedJson(RAllFormat.buildCommentsUrl("https://oauth.reddit.com",
                            post.permalink, "confidence").replace("limit=200", "limit=500"), token, userAgent());
                        java.util.Set<String> shown = new java.util.HashSet<>();
                        for (RAllComments.CommentItem c : all) {
                            if (!c.isMore) shown.add(c.id);
                        }
                        List<RAllComments.CommentItem> rest = new ArrayList<>();
                        for (RAllComments.CommentItem c : RAllComments.withoutShown(
                            RAllComments.parse(json, post.permalink).comments, shown)) {
                            if (!c.isMore || !c.id.equals(more.id)) rest.add(c);
                        }
                        fromMore = rest;
                    }
                    loaded = fromMore;
                }
                final List<RAllComments.CommentItem> result = loaded;
                mainHandler.post(() -> {
                    if (postOverlay != overlay) return;
                    more.moreLoading = false;
                    int idx = all.indexOf(more);
                    if (idx >= 0) {
                        all.remove(idx);
                        all.addAll(idx, result);
                    }
                    if (result.isEmpty()) Toast.makeText(this, "No more replies", Toast.LENGTH_SHORT).show();
                    recompute.run();
                });
            } catch (Throwable t) {
                CrashLogHelper.logException("RAllActivity", t);
                mainHandler.post(() -> {
                    more.moreLoading = false;
                    recompute.run();
                    Toast.makeText(this, "Couldn't load replies (" + t.getMessage()
                        + "). Long-press to open them in Reddit.", Toast.LENGTH_LONG).show();
                });
            }
        });
    }

    private interface ReplyStarter {
        void start(RAllComments.CommentItem parent);
    }

    private static final int[] DEPTH_COLORS = {
        Color.parseColor("#0079D3"), Color.parseColor("#46D160"), Color.parseColor("#FFB000"),
        Color.parseColor("#FF66AC"), Color.parseColor("#7193FF"), Color.parseColor("#00A6A5"),
    };

    private static final class CommentHolder {
        View indent;
        View bar;
        TextView meta;
        TextView body;
        LinearLayout actions;
        LinearLayout mediaBox;
        RAllUi.VoteBar vote;
        RAllUi.ActionPill reply;
    }

    private View buildCommentRow() {
        CommentHolder h = new CommentHolder();
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setPadding(dp(12), dp(10), dp(8), dp(2));
        row.setBackground(RAllUi.ripple(new ColorDrawable(RAllUi.BG)));
        h.indent = new View(this);
        row.addView(h.indent, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT));
        h.bar = new View(this);
        LinearLayout.LayoutParams barLp = new LinearLayout.LayoutParams(dp(2), ViewGroup.LayoutParams.MATCH_PARENT);
        barLp.rightMargin = dp(10);
        row.addView(h.bar, barLp);

        LinearLayout col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);
        h.meta = RAllUi.text(this, 12, RAllUi.TEXT_2, false);
        col.addView(h.meta);
        h.body = RAllUi.text(this, 14, RAllUi.TEXT, false);
        h.body.setLineSpacing(dp(2), 1f);
        h.body.setLinkTextColor(RAllUi.LINK);
        h.body.setMovementMethod(LinkMovementMethod.getInstance());
        LinearLayout.LayoutParams bodyLp = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        bodyLp.topMargin = dp(4);
        col.addView(h.body, bodyLp);
        h.mediaBox = new LinearLayout(this);
        h.mediaBox.setOrientation(LinearLayout.VERTICAL);
        h.mediaBox.setVisibility(View.GONE);
        col.addView(h.mediaBox);
        h.meta.setMovementMethod(LinkMovementMethod.getInstance());
        h.actions = new LinearLayout(this);
        h.actions.setOrientation(LinearLayout.HORIZONTAL);
        h.actions.setGravity(Gravity.CENTER_VERTICAL | Gravity.END);
        h.reply = new RAllUi.ActionPill(this, RAllUi.Icon.REPLY, "Reply", false);
        h.reply.label.setTextColor(RAllUi.TEXT_2);
        RAllUi.setIcon(h.reply.iconView, RAllUi.Icon.REPLY, RAllUi.TEXT_2);
        h.actions.addView(h.reply, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, dp(32)));
        h.vote = new RAllUi.VoteBar(this, false);
        LinearLayout.LayoutParams vLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, dp(32));
        vLp.leftMargin = dp(4);
        h.actions.addView(h.vote, vLp);
        col.addView(h.actions, new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        row.addView(col, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        row.setTag(h);
        return row;
    }

    private void bindCommentRow(View row, RAllComments.CommentItem c, PostItem post,
                                List<RAllComments.CommentItem> all, Runnable recompute, ReplyStarter replies) {
        CommentHolder h = (CommentHolder) row.getTag();
        ViewGroup.LayoutParams ilp = h.indent.getLayoutParams();
        ilp.width = dp(12) * Math.min(c.depth, 8);
        h.indent.setLayoutParams(ilp);
        h.bar.setBackgroundColor(c.depth == 0 ? Color.TRANSPARENT : DEPTH_COLORS[(c.depth - 1) % DEPTH_COLORS.length]);

        if (c.isMore) {
            stopAnimations(h.mediaBox);
            h.mediaBox.removeAllViews();
            h.mediaBox.setVisibility(View.GONE);
            h.meta.setVisibility(View.GONE);
            h.body.setTextColor(RAllUi.LINK);
            h.body.setText(c.moreLoading ? "Loading…" : RAllComments.moreLabel(c));
            h.actions.setVisibility(View.GONE);
            View.OnClickListener load = v -> loadMoreComments(c, post, all, recompute);
            View.OnLongClickListener inReddit = v -> {
                openPermalinkInReddit(RAllComments.morePermalink(post.permalink, c));
                return true;
            };
            row.setOnClickListener(load);
            h.body.setOnClickListener(load);
            row.setOnLongClickListener(inReddit);
            h.body.setOnLongClickListener(inReddit);
            return;
        }
        long now = System.currentTimeMillis() / 1000L;
        h.meta.setVisibility(View.VISIBLE);
        SpannableStringBuilder meta = new SpannableStringBuilder();
        appendLink(meta, c.author, c.submitter ? RAllUi.LINK : RAllUi.TEXT, true, () -> openUser(c.author));
        if (c.submitter) meta.append("  OP");
        meta.append(" • ").append(RAllFormat.timeAgo(c.createdUtc, now));
        if (c.stickied) meta.append(" • pinned");
        if (c.collapsed) {
            int hidden = 0;
            int idx = all.indexOf(c);
            for (int i = idx + 1; i < all.size() && all.get(i).depth > c.depth; i++) hidden++;
            meta.append(hidden > 0 ? "  +" + hidden + " more" : "  collapsed");
        }
        h.meta.setText(meta);
        h.body.setTextColor(RAllUi.TEXT);
        h.body.setVisibility(c.collapsed ? View.GONE : View.VISIBLE);
        h.body.setText(renderBody(c.bodyHtml, c.body, c.media));
        if (c.collapsed) {
            stopAnimations(h.mediaBox);
            h.mediaBox.removeAllViews();
            h.mediaBox.setVisibility(View.GONE);
        } else {
            int indent = dp(12) * Math.min(c.depth, 8) + dp(12 + 2 + 10 + 8);
            bindInlineMedia(h.mediaBox, c.media, Math.min(screenWidth - indent, dp(320)), "Comment by u/" + c.author);
        }
        h.actions.setVisibility(c.collapsed ? View.GONE : View.VISIBLE);
        h.vote.bind(c.score, c.likes, c.scoreHidden, dir -> voteComment(c, dir, recompute));
        h.reply.setOnClickListener(v -> replies.start(c));
        View.OnClickListener toggle = v -> {
            if (consumedBySpan()) return;
            c.collapsed = !c.collapsed;
            recompute.run();
        };
        row.setOnClickListener(toggle);
        h.body.setOnClickListener(toggle);
        h.meta.setOnClickListener(toggle);
    }

    private static CharSequence renderHtml(String html, String fallback) {
        if (TextUtils.isEmpty(html)) return fallback == null ? "" : fallback;
        try {
            // Compact (single line breaks) for lists, headings and quotes, but a blank line between paragraphs.
            int flags = Html.FROM_HTML_MODE_COMPACT & ~Html.FROM_HTML_SEPARATOR_LINE_BREAK_PARAGRAPH;
            CharSequence out = Html.fromHtml(html, flags);
            int end = out.length();
            while (end > 0 && Character.isWhitespace(out.charAt(end - 1))) end--;
            return out.subSequence(0, end);
        } catch (Throwable t) {
            return fallback == null ? "" : fallback;
        }
    }

    // endregion

    // region Inline media, GIFs & links

    private final LruCache<String, byte[]> gifCache = new LruCache<String, byte[]>(16 * 1024 * 1024) {
        @Override
        protected int sizeOf(String key, byte[] value) {
            return value.length;
        }
    };

    /** Loads a still image, or an animated GIF (via ImageDecoder) when the URL is a GIF. */
    private void loadAny(ImageView view, String url, int targetWidth, boolean autoStart) {
        if (url != null && RAllMediaLinks.isGif(url)) loadAnimated(view, url, targetWidth, autoStart);
        else loadImage(view, url, targetWidth);
    }

    private void loadAnimated(ImageView view, String url, int targetWidth, boolean autoStart) {
        view.setTag(url);
        view.setImageDrawable(null);
        imageExecutor.execute(() -> {
            try {
                byte[] bytes = gifCache.get(url);
                if (bytes == null) {
                    bytes = downloadBytes(url, 20 * 1024 * 1024);
                    if (bytes == null) return;
                    gifCache.put(url, bytes);
                }
                Drawable d = ImageDecoder.decodeDrawable(ImageDecoder.createSource(ByteBuffer.wrap(bytes)),
                    (decoder, info, src) -> {
                        int w = info.getSize().getWidth();
                        int h = info.getSize().getHeight();
                        if (targetWidth > 0 && w > targetWidth) {
                            decoder.setTargetSize(targetWidth, Math.max(1, Math.round(h * (targetWidth / (float) w))));
                        }
                    });
                mainHandler.post(() -> {
                    if (!url.equals(view.getTag())) return;
                    view.setImageDrawable(d);
                    if (d instanceof AnimatedImageDrawable) {
                        AnimatedImageDrawable a = (AnimatedImageDrawable) d;
                        a.setRepeatCount(AnimatedImageDrawable.REPEAT_INFINITE);
                        if (autoStart) a.start();
                    }
                });
            } catch (Throwable t) {
                // Not decodable as an animation: fall back to a still frame.
                mainHandler.post(() -> {
                    if (url.equals(view.getTag())) loadImage(view, url, targetWidth);
                });
            }
        });
    }

    private static byte[] downloadBytes(String url, int maxBytes) {
        HttpURLConnection conn = null;
        try {
            conn = (HttpURLConnection) new URL(url).openConnection();
            conn.setConnectTimeout(10000);
            conn.setReadTimeout(20000);
            conn.setRequestProperty("User-Agent", RAllOAuth.WEBVIEW_USER_AGENT);
            if (conn.getResponseCode() != 200) return null;
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            try (InputStream in = conn.getInputStream()) {
                byte[] buf = new byte[16384];
                int n;
                while ((n = in.read(buf)) > 0) {
                    out.write(buf, 0, n);
                    if (out.size() > maxBytes) return null;
                }
            }
            return out.toByteArray();
        } catch (Throwable t) {
            return null;
        } finally {
            if (conn != null) conn.disconnect();
        }
    }

    private static void stopAnimations(ViewGroup box) {
        for (int i = 0; i < box.getChildCount(); i++) {
            View c = box.getChildAt(i);
            if (c instanceof ImageView && ((ImageView) c).getDrawable() instanceof AnimatedImageDrawable) {
                ((AnimatedImageDrawable) ((ImageView) c).getDrawable()).stop();
            } else if (c instanceof ViewGroup) {
                stopAnimations((ViewGroup) c);
            }
        }
    }

    /** Fills {@code box} with the embedded images / GIFs; tap a still to zoom, tap a GIF to play/pause. */
    private void bindInlineMedia(LinearLayout box, List<RAllMediaLinks.Media> media, int maxWidth, String title) {
        stopAnimations(box);
        box.removeAllViews();
        media = RAllFeedHelper.visibleMedia(media);
        if (media.isEmpty()) {
            box.setVisibility(View.GONE);
            return;
        }
        box.setVisibility(View.VISIBLE);
        final List<String> stills = new ArrayList<>();
        for (RAllMediaLinks.Media m : media) {
            if (!m.animated && m.url != null && m.openUrl == null) stills.add(m.url);
        }
        boolean autoplay = RAllFeedHelper.isGifAutoplayEnabled();
        for (RAllMediaLinks.Media m : media) {
            if (m.card) {
                box.addView(linkCard(m), linkCardParams(maxWidth));
                continue;
            }
            FrameLayout frame = new FrameLayout(this);
            frame.setBackground(RAllUi.rounded(this, RAllUi.MEDIA_BG, 10));
            frame.setClipToOutline(true);
            ImageView iv = new ImageView(this);
            iv.setScaleType(ImageView.ScaleType.FIT_CENTER);
            int w = maxWidth;
            int h;
            if (m.width > 0 && m.height > 0) {
                h = Math.round(w * (m.height / (float) m.width));
                if (h > dp(320)) {
                    h = dp(320);
                    w = Math.min(maxWidth, Math.round(h * (m.width / (float) m.height)));
                }
            } else {
                h = dp(220);
            }
            frame.addView(iv, new FrameLayout.LayoutParams(w, h));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(w, h);
            lp.topMargin = dp(8);
            box.addView(frame, lp);

            if (m.openUrl != null) {
                // YouTube: thumbnail with a play badge; tapping opens the video in the YouTube app / browser.
                iv.setScaleType(ImageView.ScaleType.CENTER_CROP);
                loadImage(iv, m.url, w);
                ImageView play = RAllUi.icon(this, RAllUi.Icon.PLAY, Color.WHITE);
                play.setPadding(dp(12), dp(12), dp(12), dp(12));
                play.setBackground(RAllUi.circle(RAllUi.SCRIM));
                frame.addView(play, new FrameLayout.LayoutParams(dp(48), dp(48), Gravity.CENTER));
                TextView badge = RAllUi.text(this, 11, Color.WHITE, true);
                badge.setText("YouTube");
                badge.setPadding(dp(8), dp(2), dp(8), dp(2));
                badge.setBackground(RAllUi.pill(this, RAllUi.SCRIM));
                FrameLayout.LayoutParams bLp = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.BOTTOM | Gravity.START);
                bLp.setMargins(dp(8), 0, 0, dp(8));
                frame.addView(badge, bLp);
                String open = m.openUrl;
                frame.setOnClickListener(v -> handleLink(open));
                continue;
            }
            if (!m.animated) {
                loadImage(iv, m.url, w);
                frame.setOnClickListener(v -> showImageViewer(stills, Math.max(0, stills.indexOf(m.url)), title));
                continue;
            }
            TextView badge = RAllUi.text(this, 11, Color.WHITE, true);
            badge.setText("GIF");
            badge.setPadding(dp(8), dp(2), dp(8), dp(2));
            badge.setBackground(RAllUi.pill(this, RAllUi.SCRIM));
            FrameLayout.LayoutParams bLp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.BOTTOM | Gravity.START);
            bLp.setMargins(dp(8), 0, 0, dp(8));
            frame.addView(badge, bLp);
            ImageView play = RAllUi.icon(this, RAllUi.Icon.PLAY, Color.WHITE);
            play.setPadding(dp(12), dp(12), dp(12), dp(12));
            play.setBackground(RAllUi.circle(RAllUi.SCRIM));
            frame.addView(play, new FrameLayout.LayoutParams(dp(48), dp(48), Gravity.CENTER));
            if (m.url != null) {
                loadAnimated(iv, m.url, w, autoplay);
                play.setVisibility(autoplay ? View.GONE : View.VISIBLE);
                frame.setOnClickListener(v -> {
                    if (iv.getDrawable() instanceof AnimatedImageDrawable) {
                        AnimatedImageDrawable a = (AnimatedImageDrawable) iv.getDrawable();
                        if (a.isRunning()) a.stop();
                        else a.start();
                        play.setVisibility(a.isRunning() ? View.GONE : View.VISIBLE);
                    }
                });
            } else {
                // MP4-only (imgur .gifv): show the poster, play full screen on tap.
                loadImage(iv, m.poster, w);
                frame.setOnClickListener(v -> showLoopingVideo(m.mp4, m.poster, title));
            }
        }
    }

    /** Text card for a link with no preview image (Instagram); tapping opens it. */
    private View linkCard(RAllMediaLinks.Media m) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(12), dp(10), dp(12), dp(10));
        card.setBackground(RAllUi.ripple(RAllUi.rounded(this, RAllUi.MEDIA_BG, 10)));
        TextView site = RAllUi.text(this, 13, RAllUi.TEXT, true);
        site.setText(RAllMediaLinks.SOURCE_INSTAGRAM.equals(m.source) ? "Instagram" : "Link");
        TextView url = RAllUi.text(this, 12, RAllUi.LINK, false);
        url.setText(m.openUrl.replaceFirst("(?i)^https?://(www\\.)?", ""));
        url.setSingleLine(true);
        url.setEllipsize(android.text.TextUtils.TruncateAt.END);
        card.addView(site);
        card.addView(url);
        String open = m.openUrl;
        card.setOnClickListener(v -> handleLink(open));
        return card;
    }

    private LinearLayout.LayoutParams linkCardParams(int maxWidth) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(maxWidth, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = dp(8);
        return lp;
    }

    /** Full-screen looping, silent player for GIF-style MP4s. */
    private void showLoopingVideo(String mp4, String poster, String title) {
        PostItem p = new PostItem();
        p.title = title == null ? "" : title;
        p.videoFallback = mp4;
        p.previewUrl = poster;
        p.isVideo = true;
        p.isGif = true;
        FrameLayout overlay = new FrameLayout(this);
        overlay.setBackgroundColor(Color.BLACK);
        RAllVideoPlayer player = new RAllVideoPlayer(this, null, mp4, true, true, this::loadImage, poster);
        overlay.addView(player, new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        LinearLayout top = RAllUi.topBar(this, RAllUi.Icon.CLOSE, p.title, v -> popOverlay(), Color.TRANSPARENT,
            Color.WHITE);
        overlay.addView(top, new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.TOP));
        player.setListener(new RAllVideoPlayer.Listener() {
            @Override public void onFullscreen(RAllVideoPlayer pl) {
                popOverlay();
            }

            @Override public void onControlsVisible(boolean visible) {
                top.animate().alpha(visible ? 1f : 0f).setDuration(150).start();
            }
        });
        pushMediaOverlay(overlay);
        player.play(0);
    }

    /**
     * Renders Reddit body HTML: removes links that are shown as inline media, and routes links to
     * subreddits / users / media inside r/all (other links open normally).
     */
    private CharSequence renderBody(String html, String fallback, List<RAllMediaLinks.Media> shown) {
        CharSequence base = renderHtml(html, fallback);
        SpannableStringBuilder sb = new SpannableStringBuilder(base);
        // <img> becomes an "object replacement" box in TextView; the media is rendered separately.
        ImageSpan[] images = sb.getSpans(0, sb.length(), ImageSpan.class);
        for (int i = images.length - 1; i >= 0; i--) {
            int st = sb.getSpanStart(images[i]);
            int en = sb.getSpanEnd(images[i]);
            sb.removeSpan(images[i]);
            if (st >= 0 && en > st) sb.delete(st, en);
        }
        shown = RAllFeedHelper.visibleMedia(shown);
        boolean stripMedia = !shown.isEmpty();
        URLSpan[] spans = sb.getSpans(0, sb.length(), URLSpan.class);
        for (int i = spans.length - 1; i >= 0; i--) {
            URLSpan span = spans[i];
            String href = span.getURL();
            int start = sb.getSpanStart(span);
            int end = sb.getSpanEnd(span);
            sb.removeSpan(span);
            if (stripMedia) {
                String key = RAllMediaLinks.keyOf(absoluteUrl(href));
                String text = sb.subSequence(start, end).toString().trim();
                boolean placeholder = text.isEmpty() || text.startsWith("http") || text.equalsIgnoreCase("gif")
                    || text.equalsIgnoreCase("image") || text.startsWith("<image") || text.startsWith("giphy");
                if (placeholder && RAllMediaLinks.containsKey(shown, key)) {
                    sb.delete(start, end);
                    continue;
                }
            }
            sb.setSpan(new ClickableSpan() {
                @Override
                public void onClick(View widget) {
                    lastSpanClickMs = System.currentTimeMillis();
                    handleLink(href);
                }

                @Override
                public void updateDrawState(TextPaint ds) {
                    ds.setColor(RAllUi.LINK);
                    ds.setUnderlineText(false);
                }
            }, start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        }
        // Tidy blank lines left behind by removed media links.
        String s = sb.toString();
        int end = s.length();
        while (end > 0 && Character.isWhitespace(s.charAt(end - 1))) end--;
        int start = 0;
        while (start < end && Character.isWhitespace(s.charAt(start))) start++;
        return sb.subSequence(start, end);
    }

    private long lastSpanClickMs;

    /** True right after a link inside a row was tapped, so the row's own click (collapse/open) is skipped. */
    private boolean consumedBySpan() {
        return System.currentTimeMillis() - lastSpanClickMs < 500;
    }

    private static String absoluteUrl(String href) {
        if (href == null) return "";
        if (href.startsWith("//")) return "https:" + href;
        if (href.startsWith("/")) return "https://www.reddit.com" + href;
        return href;
    }

    private static final Pattern SUB_LINK = Pattern.compile(
        "(?i)^https?://(?:(?:www|old|new|np)\\.)?reddit\\.com/r/([A-Za-z0-9_]+)/?(?:\\?.*)?$");
    private static final Pattern USER_LINK = Pattern.compile(
        "(?i)^https?://(?:(?:www|old|new|np)\\.)?reddit\\.com/(?:u|user)/([A-Za-z0-9_-]+)/?(?:\\?.*)?$");

    private void handleLink(String href) {
        String url = absoluteUrl(href);
        Matcher m = SUB_LINK.matcher(url);
        if (m.matches()) {
            openSubredditByName(m.group(1));
            return;
        }
        m = USER_LINK.matcher(url);
        if (m.matches()) {
            openUser(m.group(1));
            return;
        }
        RAllMediaLinks.Media media = RAllMediaLinks.fromLink(url);
        if (media != null) {
            if (media.url != null) {
                List<String> one = new ArrayList<>();
                one.add(media.url);
                showImageViewer(one, 0, "");
            } else {
                showLoopingVideo(media.mp4, media.poster, "");
            }
            return;
        }
        try {
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
            if (url.contains("reddit.com/") || url.contains("redd.it/")) {
                intent.setPackage(getPackageName());
                saveToCache();
                RAllFeedHelper.markOpeningFromRAll();
            }
            startActivity(intent);
        } catch (Throwable t) {
            Toast.makeText(this, "No app can open this link", Toast.LENGTH_SHORT).show();
        }
    }

    private void openSubredditByName(String name) {
        String path = RAllGoTo.parse(name);
        if (RAllGoTo.isRandom(path)) {
            while (!overlays.isEmpty()) popOverlay(true);
            openRandom(RAllGoTo.RANDOM_NSFW.equals(path));
            return;
        }
        PostItem p = new PostItem();
        p.subreddit = name;
        openSubreddit(p);
    }

    /** Opens a user's posts inside r/all (or their profile in Reddit when that's switched off). */
    private void openUser(String name) {
        if (TextUtils.isEmpty(name) || "[deleted]".equals(name)) return;
        if (RAllFeedHelper.isOpenPostsInsideEnabled() && RAllFeedHelper.isProfilesInsideEnabled()) {
            openInsideKeepingPost("/user/" + name + "/submitted");
            return;
        }
        try {
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse("https://www.reddit.com/user/" + name + "/"));
            intent.setPackage(getPackageName());
            saveToCache();
            RAllFeedHelper.markOpeningFromRAll();
            startActivity(intent);
        } catch (Throwable t) {
            CrashLogHelper.logException("RAllActivity", t);
        }
    }

    /** "label" styled as a tappable link inside a TextView that uses LinkMovementMethod. */
    private void appendLink(SpannableStringBuilder sb, String label, int color, boolean bold, Runnable action) {
        int start = sb.length();
        sb.append(label);
        sb.setSpan(new ClickableSpan() {
            @Override
            public void onClick(View widget) {
                lastSpanClickMs = System.currentTimeMillis();
                action.run();
            }

            @Override
            public void updateDrawState(TextPaint ds) {
                ds.setColor(color);
                ds.setUnderlineText(false);
                if (bold) ds.setFakeBoldText(true);
            }
        }, start, sb.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
    }

    // endregion

    // region Comment composer

    private View composerOverlay;
    private EditText composerInput;

    private interface PostedCallback {
        void onPosted(RAllComments.CommentItem comment);
    }

    private void openComposer(String parentFullname, String replyingTo, CharSequence quote, int depth,
                              PostedCallback done) {
        if (!ensureCanAct("submit", "comment")) return;
        LinearLayout overlay = new LinearLayout(this);
        overlay.setOrientation(LinearLayout.VERTICAL);
        overlay.setBackgroundColor(RAllUi.BG);
        LinearLayout bar = RAllUi.topBar(this, RAllUi.Icon.CLOSE,
            replyingTo == null ? "Add a comment" : "Reply to u/" + replyingTo, v -> popOverlay(), RAllUi.BG);
        TextView postBtn = RAllUi.text(this, 14, Color.WHITE, true);
        postBtn.setText("Post");
        postBtn.setGravity(Gravity.CENTER);
        postBtn.setPadding(dp(18), 0, dp(18), 0);
        postBtn.setBackground(RAllUi.ripple(RAllUi.pill(this, RAllUi.ACCENT)));
        postBtn.setEnabled(false);
        postBtn.setAlpha(0.45f);
        LinearLayout.LayoutParams postLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, dp(36));
        postLp.rightMargin = dp(8);
        bar.addView(postBtn, postLp);
        overlay.addView(bar);
        overlay.addView(RAllUi.divider(this));

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        LinearLayout col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);
        col.setPadding(dp(16), dp(12), dp(16), dp(16));
        if (!TextUtils.isEmpty(quote)) {
            TextView q = RAllUi.text(this, 13, RAllUi.TEXT_2, false);
            q.setText(quote);
            q.setMaxLines(4);
            q.setEllipsize(TextUtils.TruncateAt.END);
            q.setPadding(dp(12), dp(10), dp(12), dp(10));
            q.setBackground(RAllUi.rounded(this, RAllUi.SURFACE, 10));
            LinearLayout.LayoutParams qLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            qLp.bottomMargin = dp(12);
            col.addView(q, qLp);
        }
        EditText input = new EditText(this);
        input.setBackground(null);
        input.setTextColor(RAllUi.TEXT);
        input.setHintTextColor(RAllUi.TEXT_2);
        input.setHint(replyingTo == null ? "Your comment" : "Your reply");
        input.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        input.setGravity(Gravity.TOP | Gravity.START);
        input.setMinLines(6);
        input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE
            | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
        col.addView(input, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        TextView hint = RAllUi.text(this, 11, RAllUi.TEXT_2, false);
        hint.setText("Markdown supported · posting as u/" + account);
        col.addView(hint);
        scroll.addView(col);
        overlay.addView(scroll, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        input.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a, int b, int c) {}
            @Override public void onTextChanged(CharSequence s, int a, int b, int c) {}
            @Override public void afterTextChanged(Editable s) {
                boolean ok = s.toString().trim().length() > 0;
                postBtn.setEnabled(ok);
                postBtn.setAlpha(ok ? 1f : 0.45f);
            }
        });
        final String acct = account;
        postBtn.setOnClickListener(v -> {
            String text = input.getText().toString().trim();
            if (text.isEmpty()) return;
            postBtn.setEnabled(false);
            postBtn.setText("Posting…");
            executor.execute(() -> {
                int code = 0;
                String error;
                try {
                    HttpResult r = postAsAccount(acct, COMMENT_URL, "api_type=json&raw_json=1&thing_id="
                        + RAllOAuth.encode(parentFullname) + "&text=" + RAllOAuth.encode(text));
                    code = r.code;
                    if (code >= 200 && code < 300) {
                        RAllComments.CommentItem posted = RAllComments.parsePosted(r.body, depth);
                        if (TextUtils.isEmpty(posted.author)) posted.author = acct;
                        mainHandler.post(() -> {
                            popOverlay(true);
                            done.onPosted(posted);
                            Toast.makeText(this, "Comment posted", Toast.LENGTH_SHORT).show();
                        });
                        return;
                    }
                    error = "HTTP " + code;
                } catch (Throwable t) {
                    CrashLogHelper.logException("RAllActivity", t);
                    error = String.valueOf(t.getMessage());
                }
                final int c = code;
                final String e = error;
                mainHandler.post(() -> {
                    postBtn.setEnabled(true);
                    postBtn.setText("Post");
                    showActionError("Comment", c, e);
                });
            });
        });

        composerOverlay = overlay;
        composerInput = input;
        pushOverlay(overlay);
        input.requestFocus();
        input.postDelayed(() -> {
            InputMethodManager imm = (InputMethodManager) getSystemService(INPUT_METHOD_SERVICE);
            if (imm != null) imm.showSoftInput(input, InputMethodManager.SHOW_IMPLICIT);
        }, 200);
    }

    // endregion

    private final class PostAdapter extends BaseAdapter {
        @Override
        public int getCount() {
            return posts.size();
        }

        @Override
        public Object getItem(int position) {
            return posts.get(position);
        }

        @Override
        public long getItemId(int position) {
            return position;
        }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            View row = convertView != null ? convertView : buildRow();
            bindRow(row, posts.get(position));
            return row;
        }
    }

    // endregion
}
