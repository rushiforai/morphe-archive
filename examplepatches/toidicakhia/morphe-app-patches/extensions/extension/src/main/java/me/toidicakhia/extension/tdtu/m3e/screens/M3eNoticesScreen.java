package me.toidicakhia.extension.tdtu.m3e.screens;

import static me.toidicakhia.extension.tdtu.m3e.data.TdtuText.isBlank;
import android.content.Context;
import android.text.Html;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityNodeInfo;
import android.webkit.WebView;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.ScrollView;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.regex.Pattern;

import me.toidicakhia.extension.tdtu.TdtuRuntimeConfig;
import me.toidicakhia.extension.tdtu.m3e.M3eColorScheme;
import me.toidicakhia.extension.tdtu.m3e.M3eComponents;
import me.toidicakhia.extension.tdtu.m3e.M3eIcons;
import me.toidicakhia.extension.tdtu.m3e.M3eMotion;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eApiClient;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eModels;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eSession;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eStrings;

/**
 * Material 3 Expressive Notices, Archive Topics, Personal Inbox, and Editorial Photo News screen
 * with live search filtering, ConnectedButtonGroup tabs, paginated SegmentedListContainer,
 * and an in-place animated Article Reader overlay (themed WebView + Html fallback + attachments).
 */
public final class M3eNoticesScreen implements M3eScreen {
    final M3eNoticesLoader loader = new M3eNoticesLoader(this);

    final M3eNoticesHeader header = new M3eNoticesHeader(this);

    final M3eNoticesList listView = new M3eNoticesList(this);

    final M3eNoticesUi uiHelpers = new M3eNoticesUi(this);

    public static final int FILTER_IMPORTANT = 0;
    public static final int FILTER_ALL = 1;
    public static final int FILTER_LATEST = FILTER_ALL;
    public static final int FILTER_PERSONAL = 2;
    public static final int FILTER_NEWS = 3;

    private static final int FILTER_COUNT = 4;
    static final int TOPIC_ALL_ID = 0;
    static final int TOPIC_LATEST_ID = -1;
    static final int QUICK_TOPIC_LIMIT = 6;
    static final int NOTICE_PAGE_SIZE = 20;
    static final int NEWS_PAGE_SIZE = 12;

    static final int MATCH = ViewGroup.LayoutParams.MATCH_PARENT;
    static final int WRAP = ViewGroup.LayoutParams.WRAP_CONTENT;
    static final Pattern IMG_TAG_PATTERN = Pattern.compile("(?is)<img\\b([^>]*?)>");
    static final Pattern LOADING_ATTR_PATTERN = Pattern.compile("(?i)\\bloading\\s*=");

    final Context ctx;
    M3eColorScheme scheme;
    final HostActions host;
    final TdtuM3eApiClient api;

    FrameLayout rootFrame;
    ScrollView listScroll;
    private View topScrim;
    private LinearLayout listRootCol;
    LinearLayout headerWrap;
    private M3eComponents.ConnectedButtonGroup filterGroup;
    M3eComponents.ExpressiveSearchBar searchBar;
    LinearLayout topicFilterBar;
    FrameLayout topicPickerBtn;
    HorizontalScrollView topicRailScroll;
    LinearLayout topicRailRow;
    android.app.Dialog activeTopicDialog;
    M3eComponents.WavyProgressView refreshBar;
    LinearLayout bodyCol;

    // In-place unified article reader overlay (notices + news)
    FrameLayout readerOverlay;
    LinearLayout readerTopBar;
    LinearLayout readerAttBar;
    WebView activeWebView;
    boolean readerOpen = false;
    TdtuM3eModels.NoticeItem readerNotice;
    TdtuM3eModels.NewsItem readerNews;
    String readerHtml = "";
    boolean readerLoading = false;
    String readerError = null;
    int readerGen = 0;

    int topInsetPx = 0;
    int bottomClearancePx = 0;
    boolean lastCompactLandscape = false;
    private Runnable pendingLayoutFlipRunnable;

    int activeFilter = FILTER_ALL;
    int lastRenderedFilter = -1;
    private boolean lastShowNews = TdtuRuntimeConfig.m3eShowNews;
    private boolean lastVietnamese = TdtuM3eStrings.isVietnamese();
    String searchQuery = "";

    List<TdtuM3eModels.NoticeItem> importantList = new ArrayList<>();
    List<TdtuM3eModels.NoticeItem> allList = new ArrayList<>();
    List<TdtuM3eModels.NoticeItem> personalList = new ArrayList<>();
    List<TdtuM3eModels.NewsItem> newsList = new ArrayList<>();

    // Archive topic rail & pagination state (FILTER_ALL)
    List<TdtuM3eModels.NoticeTopic> topics = new ArrayList<>();
    boolean topicsLoaded = false;
    boolean topicsLoading = false;
    int topicsGen = 0;
    int selectedTopicId = TOPIC_ALL_ID;
    int allOffset = 0;
    boolean allHasMore = false;
    boolean allLoadingMore = false;
    int allLoadingMoreGen = 0;

    // Editorial news pagination state (FILTER_NEWS)
    int newsOffset = 0;
    boolean newsHasMore = false;
    boolean newsLoadingMore = false;
    int newsLoadingMoreGen = 0;

    final boolean[] loading = new boolean[FILTER_COUNT];
    final String[] errors = new String[FILTER_COUNT];
    final String[] staleErrors = new String[FILTER_COUNT];
    final boolean[] loadedOnce = new boolean[FILTER_COUNT];
    final int[] gens = new int[FILTER_COUNT];
    int dataGeneration = 0;

    private final M3eComponents.ExpressiveSearchBar.OnQueryChange searchQueryListener = q -> {
        searchQuery = q != null ? q.trim() : "";
        listView.renderList();
    };

    public M3eNoticesScreen(Context ctx, M3eColorScheme scheme, HostActions host) {
        this.ctx = ctx;
        this.scheme = scheme != null
                ? scheme
                : M3eColorScheme.resolve(ctx, M3eColorScheme.SCHEME_TDTU_EXPRESSIVE, M3eColorScheme.MODE_DARK, true);
        this.host = host;
        this.api = TdtuM3eApiClient.getInstance(ctx);
    }

    boolean isNewsEnabled() {
        return TdtuRuntimeConfig.m3eShowNews;
    }

    private int maxFilterIndex() {
        return isNewsEnabled() ? FILTER_NEWS : FILTER_PERSONAL;
    }

    private String[] buildSegmentLabels() {
        boolean vi = TdtuM3eStrings.isVietnamese();
        String inboxLabel = vi ? "Cá nhân" : "Inbox";
        if (isNewsEnabled()) {
            return new String[]{
                    TdtuM3eStrings.get("notices_tab_important"),
                    TdtuM3eStrings.get("notices_tab_all"),
                    inboxLabel,
                    TdtuM3eStrings.get("notices_tab_news")
            };
        }
        return new String[]{
                TdtuM3eStrings.get("notices_tab_important"),
                TdtuM3eStrings.get("notices_tab_all"),
                inboxLabel
        };
    }

    private void applyFilterGroupItems() {
        if (filterGroup == null) {
            return;
        }
        List<String> labels = Arrays.asList(buildSegmentLabels());
        if (isNewsEnabled()) {
            List<M3eIcons.Icon> icons = Arrays.asList(null, null, null, M3eIcons.Icon.NEWS);
            filterGroup.setItems(labels, icons);
            filterGroup.setTertiaryAccentIndex(FILTER_NEWS);
        } else {
            filterGroup.setItems(labels, null);
            filterGroup.setTertiaryAccentIndex(-1);
        }
    }

    private void dismissTopicDialog() {
        android.app.Dialog dlg = activeTopicDialog;
        activeTopicDialog = null;
        if (dlg != null) {
            try {
                if (dlg.isShowing()) {
                    dlg.dismiss();
                }
            } catch (Throwable ignored) {
            }
        }
    }

    public boolean isReaderOpen() {
        return readerOpen;
    }

    public void setFilter(int filterIndex) {
        if (readerOpen) {
            listView.closeReaderOverlay();
        }
        int target = (!isNewsEnabled() && filterIndex == FILTER_NEWS) ? FILTER_ALL : filterIndex;
        int clamped = Math.max(FILTER_IMPORTANT, Math.min(maxFilterIndex(), target));
        boolean changed = (this.activeFilter != clamped);
        this.activeFilter = clamped;
        if (filterGroup != null) {
            filterGroup.setSelectedIndex(clamped, true);
        }
        if (changed && listScroll != null) {
            listScroll.scrollTo(0, 0);
        }
        header.renderHeader();
        header.renderTopicRail();
        if (clamped == FILTER_ALL && TdtuM3eSession.isLoggedIn() && !topicsLoaded && !topicsLoading) {
            loader.loadTopics(false);
        }
        if (!loadedOnce[clamped]) {
            loader.loadFilter(clamped, false);
        } else {
            listView.renderList();
        }
    }

    public void openNotice(TdtuM3eModels.NoticeItem item) {
        if (item == null) {
            return;
        }
        this.readerNews = null;
        this.readerNotice = item;
        this.readerHtml = item.htmlContent;
        this.readerError = null;
        this.readerLoading = item.htmlContent.isEmpty() && !item.isPersonalInbox;

        listView.showReaderOverlay();
        listView.renderReaderContent();

        if (item.isPersonalInbox && item.isUnread && !item.id.isEmpty()) {
            final int gen = dataGeneration;
            loader.markLocalRead(item.id);
            api.markNotificationRead(item.id, result -> {
                if (gen != dataGeneration) {
                    return;
                }
                if (result != null && result.ok && Boolean.TRUE.equals(result.data)) {
                    header.renderHeader();
                    listView.renderList();
                } else {
                    loader.loadFilter(FILTER_PERSONAL, true);
                }
            });
        }

        if (item.htmlContent.isEmpty() && !item.isPersonalInbox) {
            final int gen = ++readerGen;
            final int acctGen = dataGeneration;
            api.getNoticeDetail(item, result -> {
                if (gen != readerGen || acctGen != dataGeneration || !readerOpen || readerNotice == null) {
                    return;
                }
                readerLoading = false;
                if (result != null && result.ok && result.data != null) {
                    readerNotice = result.data;
                    readerHtml = result.data.htmlContent;
                    readerError = null;
                } else if (result != null && !result.ok) {
                    readerError = result.errorMessage;
                }
                listView.renderReaderContent();
            });
        }
    }

    public void openNews(TdtuM3eModels.NewsItem item) {
        if (item == null || !isNewsEnabled()) {
            return;
        }
        this.readerNotice = null;
        this.readerNews = item;
        this.readerHtml = item.htmlContent != null ? item.htmlContent : "";
        this.readerError = null;
        this.readerLoading = isBlank(this.readerHtml);

        listView.showReaderOverlay();
        listView.renderReaderContent();

        if (isBlank(this.readerHtml)) {
            final int gen = ++readerGen;
            final int acctGen = dataGeneration;
            api.getNewsDetail(item, result -> {
                if (gen != readerGen || acctGen != dataGeneration || !readerOpen || readerNews == null) {
                    return;
                }
                readerLoading = false;
                if (result != null && result.ok && result.data != null) {
                    readerNews = result.data;
                    readerHtml = result.data.htmlContent != null ? result.data.htmlContent : "";
                    readerError = null;
                } else {
                    readerError = (result != null && !isBlank(result.errorMessage))
                            ? result.errorMessage
                            : TdtuM3eStrings.get("error_generic");
                }
                listView.renderReaderContent();
            });
        }
    }

    @Override
    public View buildView() {
        lastShowNews = isNewsEnabled();
        lastVietnamese = TdtuM3eStrings.isVietnamese();
        if (!lastShowNews && activeFilter == FILTER_NEWS) {
            activeFilter = FILTER_ALL;
        }

        rootFrame = new FrameLayout(ctx);
        rootFrame.setBackgroundColor(scheme.background);
        rootFrame.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
            @Override
            public void onViewAttachedToWindow(View v) {
                if (readerOpen) {
                    if (activeWebView != null) {
                        try {
                            activeWebView.onResume();
                        } catch (Throwable ignored) {
                        }
                    } else if (readerNews != null) {
                        if (isBlank(readerHtml) && isBlank(readerNews.htmlContent) && readerError == null) {
                            openNews(readerNews);
                        } else {
                            listView.renderReaderContent();
                        }
                    } else if (readerNotice != null) {
                        if (isBlank(readerHtml)
                                && readerNotice.htmlContent.isEmpty()
                                && !readerNotice.isPersonalInbox
                                && readerError == null) {
                            openNotice(readerNotice);
                        } else {
                            listView.renderReaderContent();
                        }
                    }
                }
            }

            @Override
            public void onViewDetachedFromWindow(View v) {
                if (listRootCol != null && pendingLayoutFlipRunnable != null) {
                    listRootCol.removeCallbacks(pendingLayoutFlipRunnable);
                    pendingLayoutFlipRunnable = null;
                }
                dismissTopicDialog();
                readerGen++;
                readerLoading = false;
                listView.destroyActiveWebView();
            }
        });

        // Main scrollable list view
        listScroll = new ScrollView(ctx);
        listScroll.setVerticalScrollBarEnabled(false);
        listScroll.setClipToPadding(false);
        listScroll.setBackgroundColor(scheme.background);

        listRootCol = M3eComponents.col(ctx);
        applyScrollPadding();

        headerWrap = M3eComponents.col(ctx);
        listRootCol.addView(headerWrap, M3eComponents.matchWrap());

        filterGroup = new M3eComponents.ConnectedButtonGroup(ctx, scheme);
        applyFilterGroupItems();
        filterGroup.setSelectedIndex(Math.min(activeFilter, maxFilterIndex()), false);
        filterGroup.setOnSelectedListener((index, label) -> {
            int clamped = Math.max(FILTER_IMPORTANT, Math.min(maxFilterIndex(), index));
            boolean changed = (this.activeFilter != clamped);
            this.activeFilter = clamped;
            if (changed && listScroll != null) {
                listScroll.scrollTo(0, 0);
            }
            header.renderHeader();
            header.renderTopicRail();
            if (clamped == FILTER_ALL && TdtuM3eSession.isLoggedIn() && !topicsLoaded && !topicsLoading) {
                loader.loadTopics(false);
            }
            if (!loadedOnce[clamped]) {
                loader.loadFilter(clamped, false);
            } else {
                listView.renderList();
            }
        });
        boolean land = M3eComponents.isCompactLandscape(ctx);
        lastCompactLandscape = land;
        listRootCol.addOnLayoutChangeListener((v, left, top, right, bottom, oldLeft, oldTop, oldRight, oldBottom) -> {
            boolean nextLand = M3eComponents.isCompactLandscape(ctx);
            if (nextLand != lastCompactLandscape) {
                lastCompactLandscape = nextLand;
                if (pendingLayoutFlipRunnable != null) {
                    listRootCol.removeCallbacks(pendingLayoutFlipRunnable);
                }
                pendingLayoutFlipRunnable = () -> {
                    pendingLayoutFlipRunnable = null;
                    if (listRootCol == null) {
                        return;
                    }
                    applyScrollPadding();
                    applyCompactControlMargins();
                    header.renderHeader();
                    listView.renderList();
                };
                listRootCol.post(pendingLayoutFlipRunnable);
            }
        });
        listRootCol.addView(filterGroup, M3eComponents.marginLp(
                MATCH, WRAP, 0, M3eComponents.dp(ctx, land ? 4 : 14), 0, M3eComponents.dp(ctx, land ? 4 : 10)));

        searchBar = new M3eComponents.ExpressiveSearchBar(ctx, scheme, TdtuM3eStrings.get("search"));
        searchBar.setOnQueryChangeListener(searchQueryListener);
        listRootCol.addView(searchBar, M3eComponents.marginLp(
                MATCH, WRAP, 0, 0, 0, M3eComponents.dp(ctx, land ? 4 : 8)));

        topicFilterBar = M3eComponents.hRow(ctx);
        topicFilterBar.setGravity(Gravity.CENTER_VERTICAL);

        topicPickerBtn = new FrameLayout(ctx);
        topicPickerBtn.setMinimumHeight(M3eComponents.dp(ctx, 48));
        topicPickerBtn.setClickable(true);
        topicPickerBtn.setFocusable(true);
        topicPickerBtn.setAccessibilityDelegate(new View.AccessibilityDelegate() {
            @Override
            public void onInitializeAccessibilityEvent(View host, AccessibilityEvent event) {
                super.onInitializeAccessibilityEvent(host, event);
                event.setClassName("android.widget.Button");
            }

            @Override
            public void onInitializeAccessibilityNodeInfo(View host, AccessibilityNodeInfo info) {
                super.onInitializeAccessibilityNodeInfo(host, info);
                info.setClassName("android.widget.Button");
            }
        });
        M3eMotion.attachSpringPress(topicPickerBtn, 0.94f);
        topicPickerBtn.setOnClickListener(v -> header.openTopicPickerSheet());
        topicFilterBar.addView(topicPickerBtn, M3eComponents.marginLp(
                WRAP, M3eComponents.dp(ctx, 48), 0, 0, M3eComponents.dp(ctx, 6), 0));

        topicRailScroll = new HorizontalScrollView(ctx);
        topicRailScroll.setHorizontalScrollBarEnabled(false);
        topicRailScroll.setClipToPadding(false);
        topicRailScroll.setHorizontalFadingEdgeEnabled(true);
        topicRailScroll.setFadingEdgeLength(M3eComponents.dp(ctx, 20));
        topicRailScroll.setOverScrollMode(View.OVER_SCROLL_NEVER);
        topicRailRow = M3eComponents.hRow(ctx);
        topicRailRow.setGravity(Gravity.CENTER_VERTICAL);
        topicRailScroll.addView(topicRailRow, new FrameLayout.LayoutParams(WRAP, WRAP));
        topicFilterBar.addView(topicRailScroll, new LinearLayout.LayoutParams(0, WRAP, 1f));

        listRootCol.addView(topicFilterBar, M3eComponents.marginLp(
                MATCH, WRAP, 0, 0, 0, M3eComponents.dp(ctx, land ? 4 : 8)));

        refreshBar = new M3eComponents.WavyProgressView(ctx, M3eComponents.WavyProgressView.Mode.LINEAR);
        refreshBar.setIndeterminate(true);
        refreshBar.setThicknessDp(2.5f);
        refreshBar.setAmplitudeDp(1.5f);
        refreshBar.setWavelengthDp(22f);
        refreshBar.setIndicatorColor(scheme.primary);
        refreshBar.setTrackColor(M3eColorScheme.withAlpha(scheme.primary, 40));
        refreshBar.setVisibility(View.GONE);
        listRootCol.addView(refreshBar, M3eComponents.marginLp(
                MATCH, M3eComponents.dp(ctx, 4), 0, 0, 0, M3eComponents.dp(ctx, land ? 4 : 8)));

        bodyCol = M3eComponents.col(ctx);
        listRootCol.addView(bodyCol, M3eComponents.matchWrap());

        listScroll.addView(listRootCol, new FrameLayout.LayoutParams(MATCH, WRAP));
        rootFrame.addView(listScroll, new FrameLayout.LayoutParams(MATCH, MATCH));

        topScrim = new View(ctx);
        topScrim.setClickable(false);
        topScrim.setFocusable(false);
        topScrim.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        applyTopScrim();
        rootFrame.addView(topScrim, new FrameLayout.LayoutParams(MATCH, topInsetPx + M3eComponents.dp(ctx, 18), Gravity.TOP));

        // Reader overlay container (initially hidden)
        readerOverlay = new FrameLayout(ctx);
        readerOverlay.setVisibility(View.GONE);
        readerOverlay.setClickable(true);
        readerOverlay.setFocusable(true);
        readerOverlay.setBackgroundColor(scheme.surface);
        rootFrame.addView(readerOverlay, new FrameLayout.LayoutParams(MATCH, MATCH));

        header.renderHeader();
        header.renderTopicRail();
        if (activeFilter == FILTER_NEWS && isNewsEnabled()) {
            loader.loadFilter(FILTER_NEWS, false);
        } else if (!TdtuM3eSession.isLoggedIn()) {
            listView.renderList();
        } else {
            if (activeFilter == FILTER_ALL) {
                loader.loadTopics(false);
            }
            loader.loadFilter(activeFilter, false);
        }
        return rootFrame;
    }

    @Override
    public void onThemeChanged(M3eColorScheme newScheme) {
        if (newScheme == null) {
            return;
        }
        this.scheme = newScheme;
        boolean showNewsNow = isNewsEnabled();
        boolean viNow = TdtuM3eStrings.isVietnamese();
        boolean showNewsChanged = (showNewsNow != lastShowNews);
        boolean langChanged = (viNow != lastVietnamese);
        lastShowNews = showNewsNow;
        lastVietnamese = viNow;

        boolean needReloadFilter = false;
        if (!showNewsNow) {
            if (readerOpen && readerNews != null) {
                listView.closeReaderOverlay();
            }
            if (activeFilter == FILTER_NEWS) {
                activeFilter = FILTER_ALL;
                if (TdtuM3eSession.isLoggedIn() && !loadedOnce[FILTER_ALL]) {
                    needReloadFilter = true;
                }
            }
        }
        if (langChanged) {
            loadedOnce[FILTER_NEWS] = false;
            newsOffset = 0;
            newsHasMore = false;
            newsLoadingMore = false;
            newsLoadingMoreGen++;
            newsList.clear();
            if (activeFilter == FILTER_NEWS && showNewsNow) {
                needReloadFilter = true;
            }
        }

        if (rootFrame != null) {
            dismissTopicDialog();
            rootFrame.setBackgroundColor(scheme.background);
            listScroll.setBackgroundColor(scheme.background);
            readerOverlay.setBackgroundColor(scheme.surface);
            applyTopScrim();
            applyScrollPadding();
            applyCompactControlMargins();
            header.renderHeader();
            if (filterGroup != null) {
                if (showNewsChanged || langChanged) {
                    applyFilterGroupItems();
                }
                filterGroup.setSelectedIndex(Math.min(activeFilter, maxFilterIndex()), false);
                filterGroup.updateTheme(scheme);
            }
            if (searchBar != null) {
                searchBar.setHint(TdtuM3eStrings.get("search"));
                searchBar.applyScheme(scheme);
            }
            if (refreshBar != null) {
                refreshBar.setIndicatorColor(scheme.primary);
                refreshBar.setTrackColor(M3eColorScheme.withAlpha(scheme.primary, 40));
            }
            header.renderTopicRail();
            if (langChanged && activeFilter == FILTER_ALL && TdtuM3eSession.isLoggedIn() && !topicsLoading) {
                loader.loadTopics(false);
            }
            if (needReloadFilter) {
                loader.loadFilter(activeFilter, false);
            } else {
                listView.renderList();
            }
            if (readerOpen) {
                listView.renderReaderContent();
            }
        }
    }

    @Override
    public void onDataUpdated() {
        if (!TdtuM3eSession.isLoggedIn()) {
            resetForAccountChange();
            if (activeFilter == FILTER_NEWS && isNewsEnabled()) {
                loader.loadFilter(FILTER_NEWS, true);
            }
            return;
        }
        if (activeFilter == FILTER_ALL) {
            loader.loadTopics(true);
        } else {
            topicsLoaded = false;
        }
        loader.loadFilter(activeFilter, true);
    }

    @Override
    public void resetForAccountChange() {
        dismissTopicDialog();
        dataGeneration++;
        readerGen++;
        topicsGen++;
        allLoadingMoreGen++;
        newsLoadingMoreGen++;
        for (int i = 0; i < FILTER_COUNT; i++) {
            gens[i]++;
            loading[i] = false;
            errors[i] = null;
            staleErrors[i] = null;
            if (i != FILTER_NEWS) {
                loadedOnce[i] = false;
            }
        }
        importantList.clear();
        allList.clear();
        personalList.clear();
        topics.clear();
        topicsLoaded = false;
        topicsLoading = false;
        selectedTopicId = TOPIC_ALL_ID;
        allOffset = 0;
        allHasMore = false;
        allLoadingMore = false;
        newsLoadingMore = false;
        // News is public; preserve fetched feed across account switches to avoid unnecessary flicker.
        loadedOnce[FILTER_NEWS] = !newsList.isEmpty();

        searchQuery = "";
        if (searchBar != null) {
            searchBar.setOnQueryChangeListener(null);
            searchBar.setQuery("");
            searchBar.setOnQueryChangeListener(searchQueryListener);
        }
        readerOpen = false;
        readerNotice = null;
        readerNews = null;
        readerHtml = "";
        readerLoading = false;
        readerError = null;
        readerTopBar = null;
        readerAttBar = null;
        if (listScroll != null) {
            listScroll.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_AUTO);
        }
        listView.destroyActiveWebView();
        if (readerOverlay != null) {
            readerOverlay.animate().cancel();
            readerOverlay.setVisibility(View.GONE);
            readerOverlay.removeAllViews();
        }
        if (rootFrame != null) {
            header.renderHeader();
            header.renderTopicRail();
            listView.renderList();
        }
    }

    @Override
    public void onHostPaused() {
        if (activeWebView != null) {
            try {
                activeWebView.onPause();
            } catch (Throwable ignored) {
            }
        }
    }

    @Override
    public boolean onBackPressed() {
        if (readerOpen) {
            listView.closeReaderOverlay();
            return true;
        }
        return false;
    }

    @Override
    public void setBottomClearancePx(int px) {
        int next = Math.max(0, px);
        if (next == this.bottomClearancePx) {
            return;
        }
        this.bottomClearancePx = next;
        applyScrollPadding();
        if (readerOpen && readerAttBar != null) {
            readerAttBar.setPadding(
                    M3eComponents.dp(ctx, 16),
                    M3eComponents.dp(ctx, 12),
                    M3eComponents.dp(ctx, 16),
                    bottomClearancePx + M3eComponents.dp(ctx, 14)
            );
        }
    }

    @Override
    public void setTopInsetPx(int px) {
        int next = Math.max(0, px);
        if (next == this.topInsetPx) {
            return;
        }
        this.topInsetPx = next;
        applyScrollPadding();
        applyTopScrim();
        if (readerOpen && readerTopBar != null) {
            readerTopBar.setPadding(
                    M3eComponents.dp(ctx, 8),
                    topInsetPx + M3eComponents.dp(ctx, 6),
                    M3eComponents.dp(ctx, 8),
                    M3eComponents.dp(ctx, 8)
            );
        }
    }

    private void applyTopScrim() {
        M3eScreenKit.applyTopScrim(ctx, topScrim, scheme, topInsetPx);
    }

    private void applyScrollPadding() {
        if (listRootCol == null) {
            return;
        }
        boolean land = M3eComponents.isCompactLandscape(ctx);
        int hPad = M3eComponents.dp(ctx, 16);
        int topPad = topInsetPx + M3eComponents.dp(ctx, land ? 4 : 12);
        int bottomPad = bottomClearancePx + M3eComponents.dp(ctx, land ? 16 : 20);
        listRootCol.setPadding(hPad, topPad, hPad, bottomPad);
    }

    private void applyCompactControlMargins() {
        boolean land = M3eComponents.isCompactLandscape(ctx);
        setVerticalMargins(filterGroup, M3eComponents.dp(ctx, land ? 4 : 14), M3eComponents.dp(ctx, land ? 4 : 10));
        setVerticalMargins(searchBar, 0, M3eComponents.dp(ctx, land ? 4 : 8));
        setVerticalMargins(topicFilterBar, 0, M3eComponents.dp(ctx, land ? 4 : 8));
        setVerticalMargins(refreshBar, 0, M3eComponents.dp(ctx, land ? 4 : 8));
    }

    private static void setVerticalMargins(View v, int topPx, int bottomPx) {
        if (v != null && v.getLayoutParams() instanceof ViewGroup.MarginLayoutParams) {
            ViewGroup.MarginLayoutParams lp = (ViewGroup.MarginLayoutParams) v.getLayoutParams();
            lp.topMargin = topPx;
            lp.bottomMargin = bottomPx;
            v.setLayoutParams(lp);
        }
    }

    public static String buildReaderDocumentHtml(
            String headline,
            String dateStr,
            String dept,
            String heroImageUrl,
            String rawBody,
            M3eColorScheme scheme,
            int bottomPadDp
    ) {
        return M3eNoticesList.buildReaderDocumentHtml(
                headline, dateStr, dept, heroImageUrl, rawBody, scheme, bottomPadDp);
    }

}
