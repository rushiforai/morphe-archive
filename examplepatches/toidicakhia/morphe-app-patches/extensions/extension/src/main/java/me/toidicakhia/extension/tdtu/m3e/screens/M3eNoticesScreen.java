package me.toidicakhia.extension.tdtu.m3e.screens;

import android.annotation.TargetApi;
import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.os.Build;
import android.text.Html;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.TextUtils;
import android.text.method.LinkMovementMethod;
import android.text.style.ClickableSpan;
import android.text.style.URLSpan;
import android.util.DisplayMetrics;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityNodeInfo;
import android.webkit.RenderProcessGoneDetail;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import me.toidicakhia.extension.tdtu.TdtuRuntimeConfig;
import me.toidicakhia.extension.tdtu.m3e.M3eColorScheme;
import me.toidicakhia.extension.tdtu.m3e.M3eComponents;
import me.toidicakhia.extension.tdtu.m3e.M3eIcons;
import me.toidicakhia.extension.tdtu.m3e.M3eMotion;
import me.toidicakhia.extension.tdtu.m3e.M3eNavigationRail;
import me.toidicakhia.extension.tdtu.m3e.M3eShapes;
import me.toidicakhia.extension.tdtu.m3e.M3eTypography;
import me.toidicakhia.extension.tdtu.m3e.data.M3eImageLoader;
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

    public static final int FILTER_IMPORTANT = 0;
    public static final int FILTER_ALL = 1;
    public static final int FILTER_LATEST = FILTER_ALL;
    public static final int FILTER_PERSONAL = 2;
    public static final int FILTER_NEWS = 3;

    private static final int FILTER_COUNT = 4;
    private static final int TOPIC_ALL_ID = 0;
    private static final int TOPIC_LATEST_ID = -1;
    private static final int QUICK_TOPIC_LIMIT = 6;
    private static final int NOTICE_PAGE_SIZE = 20;
    private static final int NEWS_PAGE_SIZE = 12;

    private static final int MATCH = ViewGroup.LayoutParams.MATCH_PARENT;
    private static final int WRAP = ViewGroup.LayoutParams.WRAP_CONTENT;
    private static final Pattern IMG_TAG_PATTERN = Pattern.compile("(?is)<img\\b([^>]*?)>");
    private static final Pattern LOADING_ATTR_PATTERN = Pattern.compile("(?i)\\bloading\\s*=");

    private final Context ctx;
    private M3eColorScheme scheme;
    private final HostActions host;
    private final TdtuM3eApiClient api;

    private FrameLayout rootFrame;
    private ScrollView listScroll;
    private View topScrim;
    private LinearLayout listRootCol;
    private LinearLayout headerWrap;
    private M3eComponents.ConnectedButtonGroup filterGroup;
    private M3eComponents.ExpressiveSearchBar searchBar;
    private LinearLayout topicFilterBar;
    private FrameLayout topicPickerBtn;
    private HorizontalScrollView topicRailScroll;
    private LinearLayout topicRailRow;
    private android.app.Dialog activeTopicDialog;
    private M3eComponents.WavyProgressView refreshBar;
    private LinearLayout bodyCol;

    // In-place unified article reader overlay (notices + news)
    private FrameLayout readerOverlay;
    private LinearLayout readerTopBar;
    private LinearLayout readerAttBar;
    private WebView activeWebView;
    private boolean readerOpen = false;
    private TdtuM3eModels.NoticeItem readerNotice;
    private TdtuM3eModels.NewsItem readerNews;
    private String readerHtml = "";
    private boolean readerLoading = false;
    private String readerError = null;
    private int readerGen = 0;

    private int topInsetPx = 0;
    private int bottomClearancePx = 0;
    private boolean lastCompactLandscape = false;
    private Runnable pendingLayoutFlipRunnable;

    private int activeFilter = FILTER_ALL;
    private int lastRenderedFilter = -1;
    private boolean lastShowNews = TdtuRuntimeConfig.m3eShowNews;
    private boolean lastVietnamese = TdtuM3eStrings.isVietnamese();
    private String searchQuery = "";

    private List<TdtuM3eModels.NoticeItem> importantList = new ArrayList<>();
    private List<TdtuM3eModels.NoticeItem> allList = new ArrayList<>();
    private List<TdtuM3eModels.NoticeItem> personalList = new ArrayList<>();
    private List<TdtuM3eModels.NewsItem> newsList = new ArrayList<>();

    // Archive topic rail & pagination state (FILTER_ALL)
    private List<TdtuM3eModels.NoticeTopic> topics = new ArrayList<>();
    private boolean topicsLoaded = false;
    private boolean topicsLoading = false;
    private int topicsGen = 0;
    private int selectedTopicId = TOPIC_ALL_ID;
    private int allOffset = 0;
    private boolean allHasMore = false;
    private boolean allLoadingMore = false;
    private int allLoadingMoreGen = 0;

    // Editorial news pagination state (FILTER_NEWS)
    private int newsOffset = 0;
    private boolean newsHasMore = false;
    private boolean newsLoadingMore = false;
    private int newsLoadingMoreGen = 0;

    private final boolean[] loading = new boolean[FILTER_COUNT];
    private final String[] errors = new String[FILTER_COUNT];
    private final String[] staleErrors = new String[FILTER_COUNT];
    private final boolean[] loadedOnce = new boolean[FILTER_COUNT];
    private final int[] gens = new int[FILTER_COUNT];
    private int dataGeneration = 0;

    private final M3eComponents.ExpressiveSearchBar.OnQueryChange searchQueryListener = q -> {
        searchQuery = q != null ? q.trim() : "";
        renderList();
    };

    public M3eNoticesScreen(Context ctx, M3eColorScheme scheme, HostActions host) {
        this.ctx = ctx;
        this.scheme = scheme != null
                ? scheme
                : M3eColorScheme.resolve(ctx, M3eColorScheme.SCHEME_TDTU_EXPRESSIVE, M3eColorScheme.MODE_DARK, true);
        this.host = host;
        this.api = TdtuM3eApiClient.getInstance(ctx);
    }

    private boolean isNewsEnabled() {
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
        renderHeader();
        renderTopicRail();
        if (clamped == FILTER_ALL && TdtuM3eSession.isLoggedIn() && !topicsLoaded && !topicsLoading) {
            loadTopics(false);
        }
        if (!loadedOnce[clamped]) {
            loadFilter(clamped, false);
        } else {
            renderList();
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

        showReaderOverlay();
        renderReaderContent();

        if (item.isPersonalInbox && item.isUnread && !item.id.isEmpty()) {
            final int gen = dataGeneration;
            markLocalRead(item.id);
            api.markNotificationRead(item.id, result -> {
                if (gen != dataGeneration) {
                    return;
                }
                if (result != null && result.ok && Boolean.TRUE.equals(result.data)) {
                    renderHeader();
                    renderList();
                } else {
                    loadFilter(FILTER_PERSONAL, true);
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
                renderReaderContent();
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

        showReaderOverlay();
        renderReaderContent();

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
                renderReaderContent();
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
                            renderReaderContent();
                        }
                    } else if (readerNotice != null) {
                        if (isBlank(readerHtml)
                                && readerNotice.htmlContent.isEmpty()
                                && !readerNotice.isPersonalInbox
                                && readerError == null) {
                            openNotice(readerNotice);
                        } else {
                            renderReaderContent();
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
                destroyActiveWebView();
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
            renderHeader();
            renderTopicRail();
            if (clamped == FILTER_ALL && TdtuM3eSession.isLoggedIn() && !topicsLoaded && !topicsLoading) {
                loadTopics(false);
            }
            if (!loadedOnce[clamped]) {
                loadFilter(clamped, false);
            } else {
                renderList();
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
                    renderHeader();
                    renderList();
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
        topicPickerBtn.setOnClickListener(v -> openTopicPickerSheet());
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

        renderHeader();
        renderTopicRail();
        if (activeFilter == FILTER_NEWS && isNewsEnabled()) {
            loadFilter(FILTER_NEWS, false);
        } else if (!TdtuM3eSession.isLoggedIn()) {
            renderList();
        } else {
            if (activeFilter == FILTER_ALL) {
                loadTopics(false);
            }
            loadFilter(activeFilter, false);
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
                closeReaderOverlay();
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
            renderHeader();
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
            renderTopicRail();
            if (langChanged && activeFilter == FILTER_ALL && TdtuM3eSession.isLoggedIn() && !topicsLoading) {
                loadTopics(false);
            }
            if (needReloadFilter) {
                loadFilter(activeFilter, false);
            } else {
                renderList();
            }
            if (readerOpen) {
                renderReaderContent();
            }
        }
    }

    @Override
    public void onDataUpdated() {
        if (!TdtuM3eSession.isLoggedIn()) {
            resetForAccountChange();
            if (activeFilter == FILTER_NEWS && isNewsEnabled()) {
                loadFilter(FILTER_NEWS, true);
            }
            return;
        }
        if (activeFilter == FILTER_ALL) {
            loadTopics(true);
        } else {
            topicsLoaded = false;
        }
        loadFilter(activeFilter, true);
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
        destroyActiveWebView();
        if (readerOverlay != null) {
            readerOverlay.animate().cancel();
            readerOverlay.setVisibility(View.GONE);
            readerOverlay.removeAllViews();
        }
        if (rootFrame != null) {
            renderHeader();
            renderTopicRail();
            renderList();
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
            closeReaderOverlay();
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

    // -------------------------------------------------------------------------
    // Data Loading
    // -------------------------------------------------------------------------

    private void syncRefreshBar() {
        if (refreshBar == null) {
            return;
        }
        boolean allowed = (activeFilter == FILTER_NEWS) ? isNewsEnabled() : TdtuM3eSession.isLoggedIn();
        boolean show = allowed && loading[activeFilter] && !isCurrentListEmpty();
        refreshBar.setVisibility(show ? View.VISIBLE : View.GONE);
    }

    private void loadTopics(boolean force) {
        if (!TdtuM3eSession.isLoggedIn()) {
            return;
        }
        final int gen = ++topicsGen;
        final int acctGen = dataGeneration;
        topicsLoading = true;
        api.getNoticeTopics(force, res -> {
            if (gen != topicsGen || acctGen != dataGeneration) {
                return;
            }
            topicsLoading = false;
            if (res != null && res.ok && res.data != null) {
                List<TdtuM3eModels.NoticeTopic> valid = new ArrayList<>();
                for (TdtuM3eModels.NoticeTopic t : res.data) {
                    if (t != null && t.id > 0 && !isBlank(t.localizedName(TdtuM3eStrings.isVietnamese()))) {
                        valid.add(t);
                    }
                }
                topics = valid;
                topicsLoaded = true;
                if (activeFilter == FILTER_ALL) {
                    renderTopicRail();
                }
            }
        });
    }

    private void loadFilter(final int filter, boolean force) {
        if (filter == FILTER_NEWS) {
            loadNewsFirstPage(force);
            return;
        }
        if (!TdtuM3eSession.isLoggedIn()) {
            loading[filter] = false;
            renderTopicRail();
            renderList();
            return;
        }
        final int gen = ++gens[filter];
        final int acctGen = dataGeneration;
        loading[filter] = true;
        errors[filter] = null;
        staleErrors[filter] = null;
        loadedOnce[filter] = true;
        if (filter == activeFilter) {
            if (isCurrentListEmpty()) {
                renderList();
            } else {
                syncRefreshBar();
            }
        }

        if (filter == FILTER_IMPORTANT) {
            api.getImportantNotices(force, res -> handleNoticeResult(filter, gen, acctGen, force, res));
        } else if (filter == FILTER_ALL) {
            if (!topicsLoaded || force) {
                loadTopics(force);
            }
            allLoadingMoreGen++;
            allLoadingMore = false;
            final int reqTopicId = selectedTopicId;
            if (reqTopicId == TOPIC_ALL_ID) {
                api.getAllNoticesMergedFirstPage(force,
                        res -> handleAllFirstPageResult(gen, acctGen, reqTopicId, force, res));
            } else if (reqTopicId == TOPIC_LATEST_ID) {
                api.getLatestNotices(0, NOTICE_PAGE_SIZE, force,
                        res -> handleAllFirstPageResult(gen, acctGen, reqTopicId, force, res));
            } else {
                api.getNoticesByTopic(reqTopicId, 0, NOTICE_PAGE_SIZE, force,
                        res -> handleAllFirstPageResult(gen, acctGen, reqTopicId, force, res));
            }
        } else {
            api.getPersonalNotifications(force, res -> handleNoticeResult(filter, gen, acctGen, force, res));
        }
    }

    private void handleAllFirstPageResult(
            int gen, int acctGen, int reqTopicId, boolean force,
            TdtuM3eModels.ApiResult<List<TdtuM3eModels.NoticeItem>> res
    ) {
        if (gen != gens[FILTER_ALL] || acctGen != dataGeneration || reqTopicId != selectedTopicId) {
            return;
        }
        loading[FILTER_ALL] = false;
        if (res != null && res.ok && res.data != null) {
            allList = new ArrayList<>(res.data);
            if (reqTopicId == TOPIC_LATEST_ID) {
                allOffset = res.data.size();
                allHasMore = false;
            } else {
                allOffset = NOTICE_PAGE_SIZE;
                allHasMore = res.data.size() >= NOTICE_PAGE_SIZE;
            }
            errors[FILTER_ALL] = null;
            staleErrors[FILTER_ALL] = res.isStaleFallback() ? res.staleError : null;
            if (activeFilter == FILTER_ALL) {
                if (force && res.isStaleFallback() && host != null) {
                    host.showToast(res.staleError);
                }
                renderHeader();
                renderTopicRail();
                renderList();
            }
        } else {
            errors[FILTER_ALL] = res != null ? res.errorMessage : TdtuM3eStrings.get("error_generic");
            if (activeFilter == FILTER_ALL) {
                syncRefreshBar();
                if (!allList.isEmpty()) {
                    if (host != null && force) {
                        host.showToast(errors[FILTER_ALL]);
                    }
                } else {
                    renderHeader();
                    renderList();
                }
            }
        }
    }

    private void loadMoreAllNotices() {
        if (allLoadingMore || !allHasMore || selectedTopicId == TOPIC_LATEST_ID || !TdtuM3eSession.isLoggedIn()) {
            return;
        }
        final int loadMoreGen = ++allLoadingMoreGen;
        final int acctGen = dataGeneration;
        final int reqTopicId = selectedTopicId;
        final int reqOffset = allOffset;
        final int queryTopicId = (reqTopicId == TOPIC_ALL_ID) ? 0 : reqTopicId;
        allLoadingMore = true;
        renderList();
        api.getNoticesByTopic(queryTopicId, reqOffset, NOTICE_PAGE_SIZE, false, res -> {
            if (loadMoreGen != allLoadingMoreGen || acctGen != dataGeneration || reqTopicId != selectedTopicId) {
                return;
            }
            allLoadingMore = false;
            if (res != null && res.ok && res.data != null) {
                int prevSize = allList.size();
                allList = new ArrayList<>(TdtuM3eModels.mergeNoticeLists(allList, res.data));
                int added = allList.size() - prevSize;
                allOffset = reqOffset + NOTICE_PAGE_SIZE;
                allHasMore = res.data.size() >= NOTICE_PAGE_SIZE && added > 0;
            } else if (host != null) {
                String err = (res != null && !isBlank(res.errorMessage))
                        ? res.errorMessage
                        : TdtuM3eStrings.get("error_generic");
                host.showToast(err);
            }
            if (activeFilter == FILTER_ALL) {
                renderList();
            }
        });
    }

    private void loadNewsFirstPage(boolean force) {
        if (!isNewsEnabled()) {
            loading[FILTER_NEWS] = false;
            return;
        }
        final int gen = ++gens[FILTER_NEWS];
        final int acctGen = dataGeneration;
        newsLoadingMoreGen++;
        newsLoadingMore = false;
        loading[FILTER_NEWS] = true;
        errors[FILTER_NEWS] = null;
        staleErrors[FILTER_NEWS] = null;
        loadedOnce[FILTER_NEWS] = true;
        if (activeFilter == FILTER_NEWS) {
            if (newsList.isEmpty()) {
                renderList();
            } else {
                syncRefreshBar();
            }
        }
        api.getNews(NEWS_PAGE_SIZE, 0, force, res -> {
            if (gen != gens[FILTER_NEWS] || acctGen != dataGeneration) {
                return;
            }
            loading[FILTER_NEWS] = false;
            if (res != null && res.ok && res.data != null) {
                newsList = mergeNewsLists(Collections.<TdtuM3eModels.NewsItem>emptyList(), res.data);
                newsOffset = res.data.size();
                newsHasMore = res.data.size() >= NEWS_PAGE_SIZE;
                errors[FILTER_NEWS] = null;
                staleErrors[FILTER_NEWS] = res.isStaleFallback() ? res.staleError : null;
                if (activeFilter == FILTER_NEWS) {
                    if (force && res.isStaleFallback() && host != null) {
                        host.showToast(res.staleError);
                    }
                    renderHeader();
                    renderList();
                }
            } else {
                errors[FILTER_NEWS] = res != null ? res.errorMessage : TdtuM3eStrings.get("error_generic");
                if (activeFilter == FILTER_NEWS) {
                    syncRefreshBar();
                    if (!newsList.isEmpty()) {
                        if (host != null && force) {
                            host.showToast(errors[FILTER_NEWS]);
                        }
                    } else {
                        renderHeader();
                        renderList();
                    }
                }
            }
        });
    }

    private void loadMoreNews() {
        if (newsLoadingMore || !newsHasMore || !isNewsEnabled()) {
            return;
        }
        final int loadMoreGen = ++newsLoadingMoreGen;
        final int acctGen = dataGeneration;
        final int reqOffset = newsOffset;
        newsLoadingMore = true;
        renderList();
        api.getNews(NEWS_PAGE_SIZE, reqOffset, false, res -> {
            if (loadMoreGen != newsLoadingMoreGen || acctGen != dataGeneration) {
                return;
            }
            newsLoadingMore = false;
            if (res != null && res.ok && res.data != null) {
                int prevSize = newsList.size();
                newsList = mergeNewsLists(newsList, res.data);
                int added = newsList.size() - prevSize;
                newsOffset = reqOffset + res.data.size();
                newsHasMore = res.data.size() >= NEWS_PAGE_SIZE && added > 0;
            } else if (host != null) {
                String err = (res != null && !isBlank(res.errorMessage))
                        ? res.errorMessage
                        : TdtuM3eStrings.get("error_generic");
                host.showToast(err);
            }
            if (activeFilter == FILTER_NEWS) {
                renderList();
            }
        });
    }

    private void handleNoticeResult(
            int filter, int gen, int acctGen, boolean force,
            TdtuM3eModels.ApiResult<List<TdtuM3eModels.NoticeItem>> res
    ) {
        if (gen != gens[filter] || acctGen != dataGeneration) {
            return;
        }
        loading[filter] = false;
        if (res != null && res.ok && res.data != null) {
            if (filter == FILTER_IMPORTANT) {
                importantList = new ArrayList<>(res.data);
            } else if (filter == FILTER_PERSONAL) {
                personalList = new ArrayList<>(res.data);
            }
            errors[filter] = null;
            staleErrors[filter] = res.isStaleFallback() ? res.staleError : null;
            if (filter == activeFilter) {
                if (force && res.isStaleFallback() && host != null) {
                    host.showToast(res.staleError);
                }
                renderHeader();
                renderList();
            }
        } else {
            errors[filter] = res != null ? res.errorMessage : TdtuM3eStrings.get("error_generic");
            if (filter == activeFilter) {
                syncRefreshBar();
                if (!isCurrentListEmpty()) {
                    if (host != null && force) {
                        host.showToast(errors[filter]);
                    }
                } else {
                    renderHeader();
                    renderList();
                }
            }
        }
    }

    private void markLocalRead(String id) {
        for (int i = 0; i < personalList.size(); i++) {
            TdtuM3eModels.NoticeItem item = personalList.get(i);
            if (item != null && id.equals(item.id) && item.isUnread) {
                personalList.set(i, item.withRead());
            }
        }
    }

    private void markAllPersonalRead() {
        for (int i = 0; i < personalList.size(); i++) {
            TdtuM3eModels.NoticeItem item = personalList.get(i);
            if (item != null && item.isUnread) {
                personalList.set(i, item.withRead());
            }
        }
        renderHeader();
        renderList();
        final int acctGen = dataGeneration;
        api.markAllNotificationsRead(res -> {
            if (acctGen != dataGeneration) {
                return;
            }
            if (res != null && res.ok && Boolean.TRUE.equals(res.data)) {
                if (host != null) {
                    host.showToast(TdtuM3eStrings.get("notices_mark_all_done"));
                }
            } else {
                loadFilter(FILTER_PERSONAL, true);
                if (host != null) {
                    String err = (res != null && !isBlank(res.errorMessage))
                            ? res.errorMessage
                            : TdtuM3eStrings.get("error_generic");
                    host.showToast(err);
                }
            }
        });
    }

    // -------------------------------------------------------------------------
    // Header & Topic Chip Rail
    // -------------------------------------------------------------------------

    private void renderHeader() {
        if (headerWrap == null) {
            return;
        }
        boolean land = M3eComponents.isCompactLandscape(ctx);
        lastCompactLandscape = land;
        headerWrap.removeAllViews();

        LinearLayout row = M3eComponents.hRow(ctx);
        row.setGravity(Gravity.CENTER_VERTICAL);
        TextView title = M3eTypography.text(
                ctx, TdtuM3eStrings.get("notices_title"),
                land ? M3eTypography.Role.TITLE_LARGE : M3eTypography.Role.HEADLINE_LARGE,
                scheme.onSurface);
        row.addView(title, new LinearLayout.LayoutParams(0, WRAP, 1f));

        // Conditional "Đọc hết" pill button on Personal tab
        if (activeFilter == FILTER_PERSONAL && TdtuM3eSession.isLoggedIn() && hasUnreadPersonal()) {
            TextView readAll = M3eTypography.text(
                    ctx,
                    TdtuM3eStrings.isVietnamese() ? "Đọc hết" : "Read all",
                    M3eTypography.Role.LABEL_MEDIUM,
                    scheme.onPrimaryContainer
            );
            readAll.setGravity(Gravity.CENTER);
            readAll.setMinimumHeight(M3eComponents.dp(ctx, 48));
            readAll.setPadding(
                    M3eComponents.dp(ctx, 14), M3eComponents.dp(ctx, 8),
                    M3eComponents.dp(ctx, 14), M3eComponents.dp(ctx, 8)
            );
            readAll.setBackground(new RippleDrawable(
                    ColorStateList.valueOf(M3eColorScheme.withAlpha(scheme.onPrimaryContainer, 32)),
                    M3eShapes.pill(scheme.primaryContainer),
                    M3eShapes.pill(Color.WHITE)
            ));
            M3eMotion.attachSpringPress(readAll, 0.94f);
            readAll.setOnClickListener(v -> markAllPersonalRead());
            row.addView(readAll, M3eComponents.marginLp(WRAP, WRAP, 0, 0, M3eComponents.dp(ctx, 8), 0));
        }

        FrameLayout refreshBtn = buildIconButton(
                M3eIcons.Icon.REFRESH,
                TdtuM3eStrings.get("fab_refresh"),
                v -> loadFilter(activeFilter, true)
        );
        row.addView(refreshBtn, new LinearLayout.LayoutParams(M3eComponents.dp(ctx, 48), M3eComponents.dp(ctx, 48)));

        headerWrap.addView(row, M3eComponents.matchWrap());
    }

    private void renderTopicPickerButton(boolean hasTopics) {
        if (topicPickerBtn == null) {
            return;
        }
        topicPickerBtn.setVisibility(hasTopics ? View.VISIBLE : View.GONE);
        if (!hasTopics) {
            return;
        }
        topicPickerBtn.removeAllViews();
        boolean active = selectedTopicId > 0;
        int bgColor = active ? scheme.primaryContainer : scheme.surfaceContainerHigh;
        int fgColor = active ? scheme.onPrimaryContainer : scheme.onSurfaceVariant;
        GradientDrawable bg = active
                ? M3eShapes.pill(bgColor)
                : M3eShapes.roundedRectWithStroke(ctx, bgColor, 12f, scheme.outlineVariant, 1f);
        android.graphics.drawable.Drawable mask = active
                ? M3eShapes.pill(Color.WHITE)
                : M3eShapes.roundedRect(ctx, Color.WHITE, 12f);

        LinearLayout pill = M3eComponents.hRow(ctx);
        pill.setGravity(Gravity.CENTER);
        pill.setPadding(
                M3eComponents.dp(ctx, 10), M3eComponents.dp(ctx, 6),
                M3eComponents.dp(ctx, 10), M3eComponents.dp(ctx, 6)
        );
        pill.setBackground(new RippleDrawable(
                ColorStateList.valueOf(M3eColorScheme.withAlpha(fgColor, 28)),
                bg,
                mask
        ));

        ImageView tuneIv = new ImageView(ctx);
        tuneIv.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        tuneIv.setImageDrawable(M3eIcons.get(ctx, M3eIcons.Icon.TUNE, 16f, fgColor));
        pill.addView(tuneIv, new LinearLayout.LayoutParams(M3eComponents.dp(ctx, 16), M3eComponents.dp(ctx, 16)));

        ImageView chevIv = new ImageView(ctx);
        chevIv.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        chevIv.setImageDrawable(M3eIcons.get(ctx, M3eIcons.Icon.CHEVRON_DOWN, 14f, fgColor));
        pill.addView(chevIv, M3eComponents.marginLp(
                M3eComponents.dp(ctx, 14), M3eComponents.dp(ctx, 14), M3eComponents.dp(ctx, 2), 0, 0, 0));

        FrameLayout.LayoutParams pillLp = new FrameLayout.LayoutParams(WRAP, M3eComponents.dp(ctx, 36));
        pillLp.gravity = Gravity.CENTER;
        topicPickerBtn.addView(pill, pillLp);
        topicPickerBtn.setContentDescription(TdtuM3eStrings.get("notices_topic_picker_cd"));
    }

    private void renderTopicRail() {
        if (topicFilterBar == null || topicRailScroll == null || topicRailRow == null) {
            return;
        }
        boolean visible = (activeFilter == FILTER_ALL) && TdtuM3eSession.isLoggedIn();
        topicFilterBar.setVisibility(visible ? View.VISIBLE : View.GONE);
        if (!visible) {
            return;
        }
        boolean vi = TdtuM3eStrings.isVietnamese();
        List<TdtuM3eModels.NoticeTopic> sorted = TdtuM3eModels.sortTopicsByActivity(topics, vi);
        List<TdtuM3eModels.NoticeTopic> quick = TdtuM3eModels.selectQuickTopics(sorted, selectedTopicId, QUICK_TOPIC_LIMIT);
        renderTopicPickerButton(!sorted.isEmpty());

        topicRailRow.removeAllViews();
        addTopicChip(TOPIC_ALL_ID, TdtuM3eStrings.get("notices_topic_all"), 0);
        addTopicChip(TOPIC_LATEST_ID, TdtuM3eStrings.get("notices_topic_latest"), 0);
        for (TdtuM3eModels.NoticeTopic topic : quick) {
            addTopicChip(topic.id, topic.localizedName(vi), topic.count);
        }
        if (sorted.size() > quick.size()) {
            addMoreTopicsChip(sorted.size());
        }
    }

    private void addMoreTopicsChip(int totalCount) {
        String label = TdtuM3eStrings.format("notices_topic_more_fmt", totalCount);
        FrameLayout touchWrap = new FrameLayout(ctx);
        touchWrap.setMinimumHeight(M3eComponents.dp(ctx, 48));
        touchWrap.setClickable(true);
        touchWrap.setFocusable(true);
        touchWrap.setContentDescription(label);
        touchWrap.setAccessibilityDelegate(new View.AccessibilityDelegate() {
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

        LinearLayout chip = M3eComponents.hRow(ctx);
        chip.setGravity(Gravity.CENTER_VERTICAL);
        chip.setPadding(
                M3eComponents.dp(ctx, 12), M3eComponents.dp(ctx, 6),
                M3eComponents.dp(ctx, 10), M3eComponents.dp(ctx, 6)
        );
        chip.setBackground(new RippleDrawable(
                ColorStateList.valueOf(M3eColorScheme.withAlpha(scheme.primary, 28)),
                M3eShapes.roundedRectWithStroke(ctx, scheme.surfaceContainerHigh, 12f, scheme.outlineVariant, 1f),
                M3eShapes.roundedRect(ctx, Color.WHITE, 12f)
        ));

        TextView tv = M3eTypography.tabularText(ctx, label, M3eTypography.Role.LABEL_MEDIUM, scheme.primary);
        tv.setSingleLine(true);
        tv.setMaxLines(1);
        tv.setTypeface(M3eTypography.typeface(700));
        chip.addView(tv);

        ImageView chevIv = new ImageView(ctx);
        chevIv.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        chevIv.setImageDrawable(M3eIcons.get(ctx, M3eIcons.Icon.CHEVRON_DOWN, 14f, scheme.primary));
        chip.addView(chevIv, M3eComponents.marginLp(
                M3eComponents.dp(ctx, 14), M3eComponents.dp(ctx, 14), M3eComponents.dp(ctx, 4), 0, 0, 0));

        FrameLayout.LayoutParams chipLp = new FrameLayout.LayoutParams(WRAP, M3eComponents.dp(ctx, 36));
        chipLp.gravity = Gravity.CENTER;
        touchWrap.addView(chip, chipLp);

        M3eMotion.attachSpringPress(touchWrap, 0.94f);
        touchWrap.setOnClickListener(v -> openTopicPickerSheet());
        topicRailRow.addView(touchWrap, M3eComponents.marginLp(WRAP, M3eComponents.dp(ctx, 48), 0, 0, 0, 0));
    }

    private void addTopicChip(final int topicId, String label, int count) {
        final boolean selected = (selectedTopicId == topicId);
        FrameLayout touchWrap = new FrameLayout(ctx);
        touchWrap.setMinimumHeight(M3eComponents.dp(ctx, 48));
        touchWrap.setClickable(true);
        touchWrap.setFocusable(true);
        touchWrap.setSelected(selected);
        touchWrap.setAccessibilityDelegate(new View.AccessibilityDelegate() {
            @Override
            public void onInitializeAccessibilityEvent(View host, AccessibilityEvent event) {
                super.onInitializeAccessibilityEvent(host, event);
                event.setClassName("android.widget.Button");
                event.setChecked(selected);
            }

            @Override
            public void onInitializeAccessibilityNodeInfo(View host, AccessibilityNodeInfo info) {
                super.onInitializeAccessibilityNodeInfo(host, info);
                info.setClassName("android.widget.Button");
                info.setCheckable(true);
                info.setChecked(selected);
            }
        });

        int bgColor = selected ? scheme.primaryContainer : scheme.surfaceContainerLow;
        int fgColor = selected ? scheme.onPrimaryContainer : scheme.onSurfaceVariant;
        GradientDrawable pillBg = selected
                ? M3eShapes.pill(bgColor)
                : M3eShapes.roundedRectWithStroke(ctx, bgColor, 12f, scheme.outlineVariant, 1f);
        android.graphics.drawable.Drawable mask = selected
                ? M3eShapes.pill(Color.WHITE)
                : M3eShapes.roundedRect(ctx, Color.WHITE, 12f);

        LinearLayout chip = M3eComponents.hRow(ctx);
        chip.setGravity(Gravity.CENTER_VERTICAL);
        chip.setPadding(
                M3eComponents.dp(ctx, 12), M3eComponents.dp(ctx, 6),
                M3eComponents.dp(ctx, 12), M3eComponents.dp(ctx, 6)
        );
        chip.setBackground(new RippleDrawable(
                ColorStateList.valueOf(M3eColorScheme.withAlpha(fgColor, 28)),
                pillBg,
                mask
        ));

        if (selected) {
            ImageView checkIv = new ImageView(ctx);
            checkIv.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            checkIv.setImageDrawable(M3eIcons.get(ctx, M3eIcons.Icon.CHECK, 15f, fgColor));
            chip.addView(checkIv, M3eComponents.marginLp(
                    M3eComponents.dp(ctx, 15), M3eComponents.dp(ctx, 15), 0, 0, M3eComponents.dp(ctx, 4), 0));
        }

        TextView tv = M3eTypography.text(ctx, label, M3eTypography.Role.LABEL_MEDIUM, fgColor);
        tv.setSingleLine(true);
        tv.setMaxLines(1);
        tv.setGravity(Gravity.CENTER);
        tv.setTypeface(M3eTypography.typeface(selected ? 700 : 600));
        chip.addView(tv);

        if (count > 0) {
            TextView countTv = M3eTypography.tabularText(
                    ctx, String.valueOf(count), M3eTypography.Role.LABEL_SMALL, fgColor);
            countTv.setSingleLine(true);
            countTv.setMaxLines(1);
            countTv.setGravity(Gravity.CENTER);
            countTv.setPadding(
                    M3eComponents.dp(ctx, 6), M3eComponents.dp(ctx, 1),
                    M3eComponents.dp(ctx, 6), M3eComponents.dp(ctx, 1)
            );
            countTv.setBackground(M3eShapes.pill(M3eColorScheme.withAlpha(fgColor, selected ? 28 : 20)));
            chip.addView(countTv, M3eComponents.marginLp(WRAP, WRAP, M3eComponents.dp(ctx, 6), 0, 0, 0));
        }

        FrameLayout.LayoutParams chipLp = new FrameLayout.LayoutParams(WRAP, M3eComponents.dp(ctx, 36));
        chipLp.gravity = Gravity.CENTER;
        touchWrap.addView(chip, chipLp);
        touchWrap.setContentDescription(count > 0 ? (label + ", " + count) : label);

        M3eMotion.attachSpringPress(touchWrap, 0.94f);
        touchWrap.setOnClickListener(v -> selectTopic(topicId, false));

        int rightGap = M3eComponents.dp(ctx, 8);
        topicRailRow.addView(touchWrap, M3eComponents.marginLp(WRAP, M3eComponents.dp(ctx, 48), 0, 0, rightGap, 0));
    }

    private void selectTopic(int topicId, boolean scrollRailToStart) {
        if (selectedTopicId == topicId) {
            return;
        }
        selectedTopicId = topicId;
        allLoadingMoreGen++;
        allLoadingMore = false;
        allOffset = 0;
        allHasMore = false;
        allList.clear();
        if (listScroll != null) {
            listScroll.scrollTo(0, 0);
        }
        renderTopicRail();
        if (scrollRailToStart && topicRailScroll != null) {
            topicRailScroll.post(() -> {
                if (topicRailScroll != null) {
                    topicRailScroll.scrollTo(0, 0);
                }
            });
        }
        loadFilter(FILTER_ALL, false);
    }

    private void openTopicPickerSheet() {
        if (topics.isEmpty() || (activeTopicDialog != null && activeTopicDialog.isShowing())) {
            return;
        }
        boolean vi = TdtuM3eStrings.isVietnamese();
        List<TdtuM3eModels.NoticeTopic> sorted = TdtuM3eModels.sortTopicsByActivity(topics, vi);
        if (sorted.isEmpty()) {
            return;
        }
        List<M3eComponents.SheetOption> opts = new ArrayList<>();
        opts.add(new M3eComponents.SheetOption(
                String.valueOf(TOPIC_ALL_ID),
                TdtuM3eStrings.get("notices_topic_all"),
                TdtuM3eStrings.get("notices_topic_all_sub"),
                null,
                M3eIcons.Icon.LIST
        ));
        opts.add(new M3eComponents.SheetOption(
                String.valueOf(TOPIC_LATEST_ID),
                TdtuM3eStrings.get("notices_topic_latest"),
                TdtuM3eStrings.get("notices_topic_latest_sub"),
                null,
                M3eIcons.Icon.SPARKLE
        ));
        for (TdtuM3eModels.NoticeTopic t : sorted) {
            String sub = null;
            if (t.count > 0 && t.unreadCount > 0) {
                sub = TdtuM3eStrings.format("notices_topic_count_unread_fmt", t.count, t.unreadCount);
            } else if (t.count > 0) {
                sub = TdtuM3eStrings.format("notices_topic_count_fmt", t.count);
            } else if (t.unreadCount > 0) {
                sub = TdtuM3eStrings.format("cd_unread_count", t.unreadCount);
            }
            opts.add(new M3eComponents.SheetOption(
                    String.valueOf(t.id),
                    t.localizedName(vi),
                    sub,
                    null,
                    M3eIcons.Icon.BELL
            ));
        }
        android.app.Dialog dlg = M3eComponents.showM3eOptionSheet(
                ctx,
                scheme,
                TdtuM3eStrings.get("notices_topic_picker_title"),
                opts,
                String.valueOf(selectedTopicId),
                picked -> {
                    if (picked == null || picked.value == null) {
                        return;
                    }
                    try {
                        selectTopic(Integer.parseInt(picked.value), true);
                    } catch (NumberFormatException ignored) {
                    }
                }
        );
        if (dlg != null) {
            activeTopicDialog = dlg;
            dlg.setOnDismissListener(d -> {
                if (activeTopicDialog == dlg) {
                    activeTopicDialog = null;
                }
            });
        }
    }

    private boolean hasUnreadPersonal() {
        for (TdtuM3eModels.NoticeItem n : personalList) {
            if (n != null && n.isUnread) {
                return true;
            }
        }
        return false;
    }

    // -------------------------------------------------------------------------
    // List Rendering (Notices + Editorial Photo News)
    // -------------------------------------------------------------------------

    private void renderList() {
        if (bodyCol == null) {
            return;
        }
        boolean filterChanged = (lastRenderedFilter != activeFilter);
        final int savedY = (!filterChanged && listScroll != null) ? listScroll.getScrollY() : 0;
        lastRenderedFilter = activeFilter;
        if (filterChanged && listScroll != null) {
            listScroll.scrollTo(0, 0);
        }
        syncRefreshBar();
        bodyCol.removeAllViews();

        if (activeFilter == FILTER_NEWS) {
            renderNewsList(savedY);
            return;
        }

        if (!TdtuM3eSession.isLoggedIn()) {
            bodyCol.addView(buildGuestCard(), M3eComponents.matchWrap());
            return;
        }

        if (loading[activeFilter] && isCurrentListEmpty()) {
            bodyCol.addView(buildLoadingCard(), M3eComponents.matchWrap());
            return;
        }

        if (errors[activeFilter] != null && isCurrentListEmpty()) {
            bodyCol.addView(buildErrorCard(errors[activeFilter], v -> loadFilter(activeFilter, true)),
                    M3eComponents.matchWrap());
            return;
        }

        String q = searchQuery.toLowerCase(Locale.ROOT);
        List<TdtuM3eModels.NoticeItem> source = getCurrentNoticeSource();
        List<TdtuM3eModels.NoticeItem> filtered = new ArrayList<>();
        for (TdtuM3eModels.NoticeItem n : source) {
            if (n == null) {
                continue;
            }
            if (q.isEmpty() || matches(n.title, q) || matches(n.summary, q) || matches(n.department, q)) {
                filtered.add(n);
            }
        }
        if (!isBlank(staleErrors[activeFilter])) {
            View banner = M3eScreenKit.buildStaleHintBanner(
                    ctx, scheme, staleErrors[activeFilter], v -> loadFilter(activeFilter, true));
            if (banner != null) {
                bodyCol.addView(banner, M3eComponents.marginLp(
                        MATCH, WRAP, 0, 0, 0, M3eComponents.dp(ctx, 10)));
            }
        }

        if (filtered.isEmpty()) {
            if (!q.isEmpty()) {
                bodyCol.addView(buildSearchEmptyCard(), M3eComponents.matchWrap());
            } else {
                String emptyKey;
                if (activeFilter == FILTER_IMPORTANT) {
                    emptyKey = "notices_empty_important";
                } else if (activeFilter == FILTER_PERSONAL) {
                    emptyKey = "notices_empty_inbox";
                } else {
                    emptyKey = "notices_empty_all";
                }
                bodyCol.addView(buildEmptyCard(TdtuM3eStrings.get(emptyKey)), M3eComponents.matchWrap());
            }
            return;
        }

        M3eComponents.SegmentedListContainer list = new M3eComponents.SegmentedListContainer(ctx, scheme);
        for (final TdtuM3eModels.NoticeItem item : filtered) {
            list.addRow(buildNoticeRow(item), v -> openNotice(item));
        }
        bodyCol.addView(list, M3eComponents.matchWrap());

        if (activeFilter == FILTER_ALL
                && allHasMore
                && q.isEmpty()
                && selectedTopicId != TOPIC_LATEST_ID) {
            bodyCol.addView(
                    buildLoadMoreButton(
                            TdtuM3eStrings.get("notices_load_more"),
                            allLoadingMore,
                            v -> loadMoreAllNotices()
                    ),
                    M3eComponents.marginLp(MATCH, WRAP, 0, M3eComponents.dp(ctx, 14), 0, 0)
            );
        }

        restoreScrollY(savedY);
    }

    private void renderNewsList(int savedY) {
        if (!isNewsEnabled()) {
            return;
        }
        if (loading[FILTER_NEWS] && newsList.isEmpty()) {
            bodyCol.addView(buildLoadingCard(), M3eComponents.matchWrap());
            return;
        }
        if (errors[FILTER_NEWS] != null && newsList.isEmpty()) {
            bodyCol.addView(buildErrorCard(errors[FILTER_NEWS], v -> loadFilter(FILTER_NEWS, true)),
                    M3eComponents.matchWrap());
            return;
        }

        String q = searchQuery.toLowerCase(Locale.ROOT);
        List<TdtuM3eModels.NewsItem> filtered = new ArrayList<>();
        for (TdtuM3eModels.NewsItem item : newsList) {
            if (item == null) {
                continue;
            }
            if (q.isEmpty() || matches(item.title, q) || matches(item.summary, q) || matches(item.dateStr, q)) {
                filtered.add(item);
            }
        }
        if (!isBlank(staleErrors[activeFilter])) {
            View banner = M3eScreenKit.buildStaleHintBanner(
                    ctx, scheme, staleErrors[activeFilter], v -> loadFilter(activeFilter, true));
            if (banner != null) {
                bodyCol.addView(banner, M3eComponents.marginLp(
                        MATCH, WRAP, 0, 0, 0, M3eComponents.dp(ctx, 10)));
            }
        }

        if (filtered.isEmpty()) {
            if (!q.isEmpty()) {
                bodyCol.addView(buildSearchEmptyCard(), M3eComponents.matchWrap());
            } else {
                bodyCol.addView(buildEmptyCard(TdtuM3eStrings.get("news_empty")), M3eComponents.matchWrap());
            }
            return;
        }

        int startIdx = 0;
        if (q.isEmpty()) {
            TdtuM3eModels.NewsItem hero = filtered.get(0);
            bodyCol.addView(buildNewsHeroCard(hero),
                    M3eComponents.marginLp(MATCH, WRAP, 0, 0, 0, M3eComponents.dp(ctx, 12)));
            startIdx = 1;
            if (filtered.size() > 1) {
                LinearLayout sectionRow = M3eComponents.hRow(ctx);
                sectionRow.setGravity(Gravity.CENTER_VERTICAL);
                ImageView newsIc = new ImageView(ctx);
                newsIc.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
                newsIc.setImageDrawable(M3eIcons.get(ctx, M3eIcons.Icon.NEWS, 16f, scheme.tertiary));
                sectionRow.addView(newsIc, M3eComponents.marginLp(
                        M3eComponents.dp(ctx, 16), M3eComponents.dp(ctx, 16), 0, 0, M3eComponents.dp(ctx, 8), 0));
                TextView sectionTv = M3eTypography.text(
                        ctx, TdtuM3eStrings.get("news_more_stories"), M3eTypography.Role.TITLE_SMALL, scheme.onSurface);
                sectionRow.addView(sectionTv, new LinearLayout.LayoutParams(0, WRAP, 1f));
                sectionRow.addView(buildSmallPill(
                        String.valueOf(filtered.size() - 1),
                        scheme.tertiaryContainer,
                        scheme.onTertiaryContainer,
                        true
                ));
                bodyCol.addView(sectionRow, M3eComponents.marginLp(
                        MATCH, WRAP, M3eComponents.dp(ctx, 2), M3eComponents.dp(ctx, 14), 0, M3eComponents.dp(ctx, 8)));
            }
        }

        for (int i = startIdx; i < filtered.size(); i++) {
            TdtuM3eModels.NewsItem item = filtered.get(i);
            bodyCol.addView(buildNewsStoryCard(item),
                    M3eComponents.marginLp(MATCH, WRAP, 0, 0, 0, M3eComponents.dp(ctx, 10)));
        }

        if (newsHasMore && q.isEmpty()) {
            bodyCol.addView(
                    buildLoadMoreButton(
                            TdtuM3eStrings.get("news_load_more"),
                            newsLoadingMore,
                            v -> loadMoreNews()
                    ),
                    M3eComponents.marginLp(MATCH, WRAP, 0, M3eComponents.dp(ctx, 6), 0, 0)
            );
        }

        restoreScrollY(savedY);
    }

    private View buildNewsHeroCard(final TdtuM3eModels.NewsItem item) {
        LinearLayout card = M3eComponents.col(ctx);
        card.setClickable(true);
        card.setFocusable(true);
        card.setBackground(new RippleDrawable(
                ColorStateList.valueOf(M3eColorScheme.withAlpha(scheme.onSurface, 22)),
                M3eShapes.roundedRectWithStroke(
                        ctx, scheme.surfaceContainerHigh, 32f,
                        M3eColorScheme.withAlpha(scheme.tertiary, 120), 1.25f),
                M3eShapes.roundedRect(ctx, Color.WHITE, 32f)
        ));
        M3eShapes.clipToRoundedRect(card, 32f);
        M3eMotion.attachSpringPress(card, 0.98f);

        DisplayMetrics dm = ctx.getResources().getDisplayMetrics();
        int measuredW = bodyCol != null ? bodyCol.getWidth() : 0;
        int railPx = M3eComponents.shouldUseNavigationRail(ctx)
                ? M3eComponents.dp(ctx, M3eNavigationRail.RAIL_WIDTH_DP)
                : 0;
        int availW = measuredW > 0
                ? measuredW
                : (dm.widthPixels - railPx - M3eComponents.dp(ctx, 32));
        int cardWidthPx = Math.max(M3eComponents.dp(ctx, 240), availW);
        int rawHeroH = Math.round(cardWidthPx * 9f / 16f);
        int heroHeightPx = M3eComponents.isCompactLandscape(ctx)
                ? Math.min(rawHeroH, M3eComponents.dp(ctx, 220))
                : rawHeroH;

        FrameLayout coverWrap = new FrameLayout(ctx);
        ImageView cover = new ImageView(ctx);
        cover.setScaleType(ImageView.ScaleType.CENTER_CROP);
        cover.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        coverWrap.addView(cover, new FrameLayout.LayoutParams(MATCH, heroHeightPx));
        M3eImageLoader.getInstance(ctx).loadInto(
                cover, item.imageUrl, cardWidthPx, heroHeightPx, scheme.surfaceContainerHighest);

        // Top-left floating Featured badge
        View featuredPill = M3eScreenKit.buildSmallPill(
                ctx, M3eIcons.Icon.SPARKLE,
                TdtuM3eStrings.get("news_featured_badge"),
                scheme.tertiary, scheme.onTertiary, false);
        FrameLayout.LayoutParams featLp = new FrameLayout.LayoutParams(WRAP, WRAP);
        featLp.gravity = Gravity.TOP | Gravity.START;
        featLp.setMargins(M3eComponents.dp(ctx, 14), M3eComponents.dp(ctx, 14), 0, 0);
        coverWrap.addView(featuredPill, featLp);

        // Bottom 3-stop dark scrim for legible date + Read CTA overlay
        View scrim = new View(ctx);
        scrim.setBackground(new GradientDrawable(
                GradientDrawable.Orientation.TOP_BOTTOM,
                new int[]{0x00000000, 0x70000000, 0xE6000000}
        ));
        FrameLayout.LayoutParams scrimLp = new FrameLayout.LayoutParams(MATCH, M3eComponents.dp(ctx, 112));
        scrimLp.gravity = Gravity.BOTTOM;
        coverWrap.addView(scrim, scrimLp);

        LinearLayout overlayMeta = M3eComponents.hRow(ctx);
        overlayMeta.setGravity(Gravity.CENTER_VERTICAL);
        overlayMeta.setPadding(
                M3eComponents.dp(ctx, 14), M3eComponents.dp(ctx, 8),
                M3eComponents.dp(ctx, 14), M3eComponents.dp(ctx, 12)
        );
        if (!isBlank(item.dateStr)) {
            View datePill = buildSmallPill(
                    item.dateStr,
                    M3eColorScheme.withAlpha(Color.BLACK, 180),
                    Color.WHITE,
                    true);
            overlayMeta.addView(datePill);
        }
        overlayMeta.addView(new View(ctx), new LinearLayout.LayoutParams(0, 1, 1f));

        LinearLayout readPill = M3eComponents.hRow(ctx);
        readPill.setGravity(Gravity.CENTER_VERTICAL);
        readPill.setPadding(
                M3eComponents.dp(ctx, 10), M3eComponents.dp(ctx, 4),
                M3eComponents.dp(ctx, 8), M3eComponents.dp(ctx, 4)
        );
        readPill.setBackground(M3eShapes.pill(scheme.tertiaryContainer));
        TextView readTv = M3eTypography.text(
                ctx, TdtuM3eStrings.get("news_read_cta"), M3eTypography.Role.LABEL_SMALL, scheme.onTertiaryContainer);
        readTv.setSingleLine(true);
        readTv.setTypeface(M3eTypography.typeface(700));
        readPill.addView(readTv);
        ImageView readArrow = new ImageView(ctx);
        readArrow.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        readArrow.setImageDrawable(M3eIcons.get(ctx, M3eIcons.Icon.ARROW_UP_RIGHT, 13f, scheme.onTertiaryContainer));
        readPill.addView(readArrow, M3eComponents.marginLp(
                M3eComponents.dp(ctx, 13), M3eComponents.dp(ctx, 13), M3eComponents.dp(ctx, 4), 0, 0, 0));
        overlayMeta.addView(readPill);

        FrameLayout.LayoutParams metaLp = new FrameLayout.LayoutParams(MATCH, WRAP);
        metaLp.gravity = Gravity.BOTTOM | Gravity.START;
        coverWrap.addView(overlayMeta, metaLp);

        card.addView(coverWrap, new LinearLayout.LayoutParams(MATCH, heroHeightPx));

        LinearLayout textCol = M3eComponents.col(ctx);
        int pad = M3eComponents.dp(ctx, 16);
        textCol.setPadding(pad, M3eComponents.dp(ctx, 14), pad, pad);

        TextView headline = M3eTypography.text(ctx, item.title, M3eTypography.Role.TITLE_LARGE, scheme.onSurface);
        headline.setTypeface(M3eTypography.typeface(800));
        headline.setMaxLines(3);
        headline.setEllipsize(TextUtils.TruncateAt.END);
        textCol.addView(headline, M3eComponents.matchWrap());

        if (!isBlank(item.summary)) {
            TextView sum = M3eTypography.text(ctx, item.summary, M3eTypography.Role.BODY_MEDIUM, scheme.onSurfaceVariant);
            sum.setMaxLines(2);
            sum.setEllipsize(TextUtils.TruncateAt.END);
            textCol.addView(sum, M3eComponents.marginLp(MATCH, WRAP, 0, M3eComponents.dp(ctx, 6), 0, 0));
        }

        card.addView(textCol, M3eComponents.matchWrap());
        card.setContentDescription(buildNewsContentDescription(item, true));
        card.setOnClickListener(v -> openNews(item));
        return card;
    }

    private View buildNewsStoryCard(final TdtuM3eModels.NewsItem item) {
        LinearLayout card = M3eComponents.hRow(ctx);
        card.setGravity(Gravity.TOP);
        int pad = M3eComponents.dp(ctx, 12);
        card.setPadding(pad, pad, pad, pad);
        card.setMinimumHeight(M3eComponents.dp(ctx, 108));
        card.setClickable(true);
        card.setFocusable(true);
        card.setBackground(new RippleDrawable(
                ColorStateList.valueOf(M3eColorScheme.withAlpha(scheme.onSurface, 20)),
                M3eShapes.roundedRectWithStroke(
                        ctx, scheme.surfaceContainer, 24f,
                        M3eColorScheme.withAlpha(scheme.outlineVariant, 130), 1f),
                M3eShapes.roundedRect(ctx, Color.WHITE, 24f)
        ));
        M3eMotion.attachSpringPress(card, 0.97f);

        int thumbW = M3eComponents.dp(ctx, 112);
        int thumbH = M3eComponents.dp(ctx, 84);
        FrameLayout thumbWrap = new FrameLayout(ctx);
        thumbWrap.setBackground(M3eShapes.roundedRectWithStroke(
                ctx, scheme.surfaceContainerHighest, 16f,
                M3eColorScheme.withAlpha(scheme.outlineVariant, 110), 1f));
        M3eShapes.clipToRoundedRect(thumbWrap, 16f);
        ImageView thumb = new ImageView(ctx);
        thumb.setScaleType(ImageView.ScaleType.CENTER_CROP);
        thumb.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        thumbWrap.addView(thumb, new FrameLayout.LayoutParams(MATCH, MATCH));
        card.addView(thumbWrap, M3eComponents.marginLp(thumbW, thumbH, 0, 0, M3eComponents.dp(ctx, 12), 0));
        M3eImageLoader.getInstance(ctx).loadInto(
                thumb, item.imageUrl, thumbW, thumbH, scheme.surfaceContainerHighest);

        LinearLayout textCol = M3eComponents.col(ctx);
        TextView title = M3eTypography.text(ctx, item.title, M3eTypography.Role.TITLE_SMALL, scheme.onSurface);
        title.setMaxLines(2);
        title.setEllipsize(TextUtils.TruncateAt.END);
        textCol.addView(title, M3eComponents.matchWrap());

        if (!isBlank(item.summary)) {
            TextView sum = M3eTypography.text(ctx, item.summary, M3eTypography.Role.BODY_SMALL, scheme.onSurfaceVariant);
            sum.setMaxLines(2);
            sum.setEllipsize(TextUtils.TruncateAt.END);
            textCol.addView(sum, M3eComponents.marginLp(MATCH, WRAP, 0, M3eComponents.dp(ctx, 3), 0, 0));
        }

        LinearLayout metaRow = M3eComponents.hRow(ctx);
        metaRow.setGravity(Gravity.CENTER_VERTICAL);
        if (!isBlank(item.dateStr)) {
            View datePill = buildSmallPill(item.dateStr, scheme.surfaceContainerHigh, scheme.onSurfaceVariant, true);
            metaRow.addView(datePill);
        }
        metaRow.addView(new View(ctx), new LinearLayout.LayoutParams(0, 1, 1f));
        ImageView arrowIv = new ImageView(ctx);
        arrowIv.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        arrowIv.setImageDrawable(M3eIcons.get(ctx, M3eIcons.Icon.ARROW_UP_RIGHT, 15f, scheme.tertiary));
        metaRow.addView(arrowIv, new LinearLayout.LayoutParams(M3eComponents.dp(ctx, 15), M3eComponents.dp(ctx, 15)));
        textCol.addView(metaRow, M3eComponents.marginLp(MATCH, WRAP, 0, M3eComponents.dp(ctx, 6), 0, 0));

        card.addView(textCol, new LinearLayout.LayoutParams(0, WRAP, 1f));
        card.setContentDescription(buildNewsContentDescription(item, false));
        card.setOnClickListener(v -> openNews(item));
        return card;
    }

    private String buildNewsContentDescription(TdtuM3eModels.NewsItem item, boolean featured) {
        StringBuilder sb = new StringBuilder();
        if (featured) {
            sb.append(TdtuM3eStrings.get("news_featured_badge"));
        }
        if (!isBlank(item.title)) {
            if (sb.length() > 0) sb.append(", ");
            sb.append(item.title);
        }
        if (!isBlank(item.dateStr)) {
            if (sb.length() > 0) sb.append(", ");
            sb.append(item.dateStr);
        }
        return sb.toString();
    }

    private View buildLoadMoreButton(String label, boolean isLoading, View.OnClickListener onClick) {
        LinearLayout btn = M3eComponents.hRow(ctx);
        btn.setGravity(Gravity.CENTER);
        btn.setMinimumHeight(M3eComponents.dp(ctx, 48));
        btn.setPadding(
                M3eComponents.dp(ctx, 20), M3eComponents.dp(ctx, 10),
                M3eComponents.dp(ctx, 20), M3eComponents.dp(ctx, 10)
        );
        GradientDrawable bg = new GradientDrawable();
        bg.setShape(GradientDrawable.RECTANGLE);
        bg.setCornerRadius(M3eComponents.dpF(ctx, 99f));
        bg.setColor(scheme.surfaceContainerHigh);
        bg.setStroke(Math.max(1, M3eComponents.dp(ctx, 1)), scheme.outlineVariant);
        btn.setBackground(new RippleDrawable(
                ColorStateList.valueOf(M3eColorScheme.withAlpha(scheme.primary, 28)),
                bg,
                M3eShapes.pill(Color.WHITE)
        ));
        btn.setClickable(!isLoading);
        btn.setFocusable(true);
        btn.setAccessibilityDelegate(new View.AccessibilityDelegate() {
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

        if (isLoading) {
            M3eComponents.MorphingLoadingView loader = new M3eComponents.MorphingLoadingView(ctx);
            loader.applyScheme(scheme);
            int sz = M3eComponents.dp(ctx, 22);
            btn.addView(loader, M3eComponents.marginLp(sz, sz, 0, 0, M3eComponents.dp(ctx, 10), 0));
        }

        TextView tv = M3eTypography.text(
                ctx,
                isLoading ? TdtuM3eStrings.get("loading") : label,
                M3eTypography.Role.LABEL_LARGE,
                scheme.primary
        );
        tv.setSingleLine(true);
        tv.setEllipsize(TextUtils.TruncateAt.END);
        btn.addView(tv);

        if (!isLoading) {
            M3eMotion.attachSpringPress(btn, 0.96f);
            btn.setOnClickListener(onClick);
        }
        return btn;
    }

    private void restoreScrollY(final int savedY) {
        if (savedY > 0 && listScroll != null) {
            listScroll.post(() -> {
                if (listScroll != null) {
                    listScroll.scrollTo(0, savedY);
                }
            });
        }
    }

    private View buildNoticeRow(TdtuM3eModels.NoticeItem n) {
        LinearLayout row = M3eComponents.hRow(ctx);
        row.setGravity(Gravity.TOP);
        row.setMinimumHeight(M3eComponents.dp(ctx, 68));
        row.setPadding(
                M3eComponents.dp(ctx, 16), M3eComponents.dp(ctx, 15),
                M3eComponents.dp(ctx, 14), M3eComponents.dp(ctx, 15)
        );

        if (n.isUnread) {
            View dot = new View(ctx);
            int sz = M3eComponents.dp(ctx, 9);
            dot.setBackground(M3eShapes.pill(scheme.primary));
            LinearLayout.LayoutParams dlp = M3eComponents.marginLp(
                    sz, sz, 0, M3eComponents.dp(ctx, 6), M3eComponents.dp(ctx, 10), 0);
            row.addView(dot, dlp);
        }

        LinearLayout col = M3eComponents.col(ctx);
        TextView title = M3eTypography.text(ctx, n.title, M3eTypography.Role.TITLE_SMALL, scheme.onSurface);
        if (n.isUnread) {
            title.setTypeface(title.getTypeface(), Typeface.BOLD);
        }
        title.setMaxLines(2);
        title.setEllipsize(TextUtils.TruncateAt.END);
        col.addView(title);

        if (!n.summary.isEmpty()) {
            TextView sum = M3eTypography.text(ctx, n.summary, M3eTypography.Role.BODY_SMALL, scheme.onSurfaceVariant);
            sum.setMaxLines(2);
            sum.setEllipsize(TextUtils.TruncateAt.END);
            col.addView(sum, M3eComponents.marginLp(MATCH, WRAP, 0, M3eComponents.dp(ctx, 4), 0, 0));
        }

        LinearLayout meta = M3eComponents.hRow(ctx);
        meta.setGravity(Gravity.CENTER_VERTICAL);
        if (n.isImportant) {
            View imp = buildSmallPill(TdtuM3eStrings.get("notices_badge_important"),
                    scheme.tertiaryContainer, scheme.onTertiaryContainer, false);
            meta.addView(imp, M3eComponents.marginLp(WRAP, WRAP, 0, 0, M3eComponents.dp(ctx, 6), 0));
        }
        if (!n.department.isEmpty()) {
            View dep = buildSmallPill(shorten(n.department, 22),
                    scheme.secondaryContainer, scheme.onSecondaryContainer, false);
            LinearLayout.LayoutParams depLp = M3eComponents.marginLp(0, WRAP, 0, 0, M3eComponents.dp(ctx, 6), 0);
            depLp.weight = 1f;
            if (n.dateStr.isEmpty()) {
                depLp.width = WRAP;
                depLp.weight = 0f;
            }
            meta.addView(dep, depLp);
        }
        if (!n.dateStr.isEmpty()) {
            TextView dTv = M3eTypography.tabularText(ctx, n.dateStr, M3eTypography.Role.LABEL_SMALL, scheme.onSurfaceVariant);
            dTv.setSingleLine(true);
            meta.addView(dTv);
        }
        col.addView(meta, M3eComponents.marginLp(MATCH, WRAP, 0, M3eComponents.dp(ctx, 8), 0, 0));

        row.addView(col, new LinearLayout.LayoutParams(0, WRAP, 1f));

        StringBuilder cd = new StringBuilder();
        if (n.isUnread) {
            cd.append(TdtuM3eStrings.get("unread_label"));
        }
        if (!isBlank(n.title)) {
            if (cd.length() > 0) cd.append(", ");
            cd.append(n.title);
        }
        if (n.isImportant) {
            if (cd.length() > 0) cd.append(", ");
            cd.append(TdtuM3eStrings.get("notices_badge_important"));
        }
        if (!isBlank(n.department)) {
            if (cd.length() > 0) cd.append(", ");
            cd.append(n.department);
        }
        if (!isBlank(n.dateStr)) {
            if (cd.length() > 0) cd.append(", ");
            cd.append(n.dateStr);
        }
        if (cd.length() > 0) {
            row.setContentDescription(cd.toString());
        }

        ImageView chev = new ImageView(ctx);
        chev.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        chev.setImageDrawable(M3eIcons.get(ctx, M3eIcons.Icon.CHEVRON_RIGHT, 18f, scheme.onSurfaceVariant));
        row.addView(chev, M3eComponents.marginLp(
                M3eComponents.dp(ctx, 18), M3eComponents.dp(ctx, 18), M3eComponents.dp(ctx, 8), M3eComponents.dp(ctx, 4), 0, 0));
        return row;
    }

    private List<TdtuM3eModels.NoticeItem> getCurrentNoticeSource() {
        if (activeFilter == FILTER_IMPORTANT) {
            return importantList;
        }
        if (activeFilter == FILTER_PERSONAL) {
            return personalList;
        }
        return allList;
    }

    private boolean isCurrentListEmpty() {
        if (activeFilter == FILTER_NEWS) {
            return newsList.isEmpty();
        }
        return getCurrentNoticeSource().isEmpty();
    }

    // -------------------------------------------------------------------------
    // In-Place Unified M3E Article Reader Overlay
    // -------------------------------------------------------------------------

    private void showReaderOverlay() {
        if (readerOverlay == null) {
            return;
        }
        readerOverlay.animate().cancel();
        readerOpen = true;
        if (listScroll != null) {
            listScroll.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
        }
        readerOverlay.setVisibility(View.VISIBLE);
        readerOverlay.setAlpha(1f);
        if (M3eMotion.areAnimationsEnabled()) {
            float startY = Math.max(M3eComponents.dpF(ctx, 80f), rootFrame.getHeight() * 0.14f);
            readerOverlay.setTranslationY(startY);
            readerOverlay.animate()
                    .translationY(0f)
                    .setDuration(280L)
                    .setInterpolator(M3eMotion.defaultSpatial())
                    .withEndAction(() -> {
                        WebView wv = activeWebView;
                        if (wv != null) {
                            wv.invalidate();
                        }
                    })
                    .start();
        } else {
            readerOverlay.setTranslationY(0f);
            WebView wv = activeWebView;
            if (wv != null) {
                wv.invalidate();
            }
        }
    }

    private void closeReaderOverlay() {
        if (readerOverlay == null) {
            readerOpen = false;
            readerNotice = null;
            readerNews = null;
            return;
        }
        readerOverlay.animate().cancel();
        readerOpen = false;
        readerNotice = null;
        readerNews = null;
        readerGen++;
        readerTopBar = null;
        readerAttBar = null;
        if (listScroll != null) {
            listScroll.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_AUTO);
        }
        destroyActiveWebView();
        if (M3eMotion.areAnimationsEnabled()) {
            readerOverlay.animate()
                    .translationY(M3eComponents.dpF(ctx, 64f))
                    .alpha(0f)
                    .setDuration(220L)
                    .setInterpolator(M3eMotion.defaultEffects())
                    .withEndAction(() -> {
                        if (!readerOpen && readerOverlay != null) {
                            readerOverlay.setVisibility(View.GONE);
                            readerOverlay.removeAllViews();
                        }
                    })
                    .start();
        } else {
            readerOverlay.setVisibility(View.GONE);
            readerOverlay.removeAllViews();
        }
    }

    private void destroyActiveWebView() {
        WebView wv = activeWebView;
        activeWebView = null;
        if (wv != null) {
            try {
                ViewParent parent = wv.getParent();
                if (parent instanceof ViewGroup) {
                    ((ViewGroup) parent).removeView(wv);
                }
                wv.stopLoading();
                wv.loadUrl("about:blank");
                wv.onPause();
                wv.removeAllViews();
                wv.destroy();
            } catch (Throwable ignored) {
            }
        }
    }

    private void retryActiveReaderItem() {
        if (readerNews != null) {
            openNews(readerNews);
        } else if (readerNotice != null) {
            openNotice(readerNotice);
        }
    }

    private void renderReaderContent() {
        if (readerOverlay == null) {
            return;
        }
        readerTopBar = null;
        readerAttBar = null;
        destroyActiveWebView();
        readerOverlay.removeAllViews();
        readerOverlay.setBackgroundColor(scheme.surface);

        LinearLayout container = M3eComponents.col(ctx);

        // Top Bar
        LinearLayout topBar = M3eComponents.hRow(ctx);
        this.readerTopBar = topBar;
        topBar.setGravity(Gravity.CENTER_VERTICAL);
        topBar.setBackgroundColor(scheme.surfaceContainerLow);
        topBar.setPadding(
                M3eComponents.dp(ctx, 8),
                topInsetPx + M3eComponents.dp(ctx, 6),
                M3eComponents.dp(ctx, 8),
                M3eComponents.dp(ctx, 8)
        );

        FrameLayout backBtn = buildIconButton(
                M3eIcons.Icon.BACK,
                TdtuM3eStrings.get("back"),
                v -> closeReaderOverlay()
        );
        topBar.addView(backBtn, new LinearLayout.LayoutParams(M3eComponents.dp(ctx, 48), M3eComponents.dp(ctx, 48)));
        backBtn.post(() -> {
            if (readerOpen) {
                backBtn.sendAccessibilityEvent(AccessibilityEvent.TYPE_VIEW_FOCUSED);
            }
        });

        TextView topTitle = M3eTypography.text(
                ctx,
                readerNews != null ? TdtuM3eStrings.get("news_title") : TdtuM3eStrings.get("reader_title"),
                M3eTypography.Role.TITLE_MEDIUM,
                scheme.onSurface
        );
        topTitle.setSingleLine(true);
        topTitle.setEllipsize(TextUtils.TruncateAt.END);
        topBar.addView(topTitle, M3eComponents.marginLp(0, WRAP, M3eComponents.dp(ctx, 12), 0, M3eComponents.dp(ctx, 8), 0));
        ((LinearLayout.LayoutParams) topTitle.getLayoutParams()).weight = 1f;

        final String extUrl = readerNews != null
                ? readerNews.detailUrl()
                : (readerNotice != null ? readerNotice.detailUrl : "");
        if (!extUrl.isEmpty()) {
            FrameLayout extBtn = buildIconButton(
                    M3eIcons.Icon.EXTERNAL,
                    TdtuM3eStrings.get("cd_open_in_browser"),
                    v -> openExternalUrl(extUrl)
            );
            topBar.addView(extBtn, new LinearLayout.LayoutParams(M3eComponents.dp(ctx, 48), M3eComponents.dp(ctx, 48)));
        }

        container.addView(topBar, M3eComponents.matchWrap());

        final String headline;
        final String dateStr;
        final String dept;
        final String fallbackSummary;
        final String heroImageUrl;
        if (readerNews != null) {
            headline = readerNews.title;
            dateStr = readerNews.dateStr;
            dept = TdtuM3eStrings.get("news_title");
            fallbackSummary = readerNews.summary;
            heroImageUrl = readerNews.imageUrl;
        } else {
            headline = readerNotice != null ? readerNotice.title : "";
            dateStr = readerNotice != null ? readerNotice.dateStr : "";
            dept = readerNotice != null ? readerNotice.department : "";
            fallbackSummary = readerNotice != null ? readerNotice.summary : "";
            heroImageUrl = "";
        }

        String bodyContent = !isBlank(readerHtml) ? readerHtml : fallbackSummary;
        int bottomPadDp = Math.max(24, Math.round(bottomClearancePx / Math.max(1f, ctx.getResources().getDisplayMetrics().density)) + 24);
        boolean hasAttachments = readerNotice != null && !readerNotice.attachments.isEmpty();

        if (readerLoading) {
            LinearLayout loadWrap = M3eComponents.col(ctx);
            int pad = M3eComponents.dp(ctx, 18);
            loadWrap.setPadding(pad, pad, pad, pad);
            addNativeReaderHeader(loadWrap, headline, dateStr, dept);
            loadWrap.addView(buildLoadingCard(), M3eComponents.matchWrap());
            container.addView(loadWrap, new LinearLayout.LayoutParams(MATCH, 0, 1f));
        } else if (readerError != null && isBlank(bodyContent)) {
            ScrollView errScroll = new ScrollView(ctx);
            LinearLayout errWrap = M3eComponents.col(ctx);
            int pad = M3eComponents.dp(ctx, 18);
            errWrap.setPadding(pad, pad, pad, M3eComponents.dp(ctx, bottomPadDp));
            addNativeReaderHeader(errWrap, headline, dateStr, dept);
            errWrap.addView(buildErrorCard(readerError, v -> retryActiveReaderItem()), M3eComponents.matchWrap());
            errScroll.addView(errWrap, new FrameLayout.LayoutParams(MATCH, WRAP));
            container.addView(errScroll, new LinearLayout.LayoutParams(MATCH, 0, 1f));
        } else {
            if (readerError != null) {
                LinearLayout banner = M3eComponents.hRow(ctx);
                banner.setGravity(Gravity.CENTER_VERTICAL);
                banner.setBackgroundColor(scheme.errorContainer);
                banner.setPadding(
                        M3eComponents.dp(ctx, 16), M3eComponents.dp(ctx, 8),
                        M3eComponents.dp(ctx, 12), M3eComponents.dp(ctx, 8)
                );
                TextView errTv = M3eTypography.text(ctx, readerError, M3eTypography.Role.BODY_SMALL, scheme.onErrorContainer);
                errTv.setMaxLines(2);
                errTv.setEllipsize(TextUtils.TruncateAt.END);
                banner.addView(errTv, new LinearLayout.LayoutParams(0, WRAP, 1f));
                TextView retryTv = M3eTypography.text(ctx, TdtuM3eStrings.get("retry"), M3eTypography.Role.LABEL_LARGE, scheme.onErrorContainer);
                retryTv.setGravity(Gravity.CENTER);
                retryTv.setMinimumHeight(M3eComponents.dp(ctx, 48));
                retryTv.setPadding(M3eComponents.dp(ctx, 12), 0, M3eComponents.dp(ctx, 12), 0);
                retryTv.setClickable(true);
                retryTv.setFocusable(true);
                retryTv.setOnClickListener(v -> retryActiveReaderItem());
                banner.addView(retryTv, M3eComponents.marginLp(WRAP, WRAP, M3eComponents.dp(ctx, 8), 0, 0, 0));
                container.addView(banner, M3eComponents.matchWrap());
            }
            String effectiveBody = !isBlank(bodyContent) ? bodyContent : TdtuM3eStrings.get("reader_empty");
            View readerBody = buildFullHeightReaderView(
                    headline, dateStr, dept, heroImageUrl, effectiveBody, hasAttachments ? 20 : bottomPadDp);
            container.addView(readerBody, new LinearLayout.LayoutParams(MATCH, 0, 1f));
        }

        // Compact attachment bar pinned above floating nav bar when attachments exist
        if (hasAttachments) {
            LinearLayout attBar = M3eComponents.col(ctx);
            this.readerAttBar = attBar;
            attBar.setBackgroundColor(scheme.surfaceContainerLow);
            attBar.setPadding(
                    M3eComponents.dp(ctx, 16), M3eComponents.dp(ctx, 12),
                    M3eComponents.dp(ctx, 16), bottomClearancePx + M3eComponents.dp(ctx, 14)
            );
            TextView attHeader = M3eTypography.text(
                    ctx, TdtuM3eStrings.get("notices_attachments"),
                    M3eTypography.Role.TITLE_SMALL, scheme.onSurface);
            attBar.addView(attHeader, M3eComponents.marginLp(MATCH, WRAP, 0, 0, 0, M3eComponents.dp(ctx, 8)));

            for (final TdtuM3eModels.AttachmentItem att : readerNotice.attachments) {
                LinearLayout chip = M3eComponents.hRow(ctx);
                chip.setMinimumHeight(M3eComponents.dp(ctx, 48));
                chip.setPadding(
                        M3eComponents.dp(ctx, 14), M3eComponents.dp(ctx, 10),
                        M3eComponents.dp(ctx, 14), M3eComponents.dp(ctx, 10)
                );
                chip.setClickable(true);
                chip.setFocusable(true);
                chip.setBackground(new RippleDrawable(
                        ColorStateList.valueOf(M3eColorScheme.withAlpha(scheme.onSecondaryContainer, 30)),
                        M3eShapes.roundedRect(ctx, scheme.secondaryContainer, 18f),
                        M3eShapes.roundedRect(ctx, Color.WHITE, 18f)
                ));
                M3eMotion.attachSpringPress(chip, 0.96f);
                ImageView iv = new ImageView(ctx);
                iv.setImageDrawable(M3eIcons.get(ctx, M3eIcons.Icon.DOCUMENT, 18f, scheme.onSecondaryContainer));
                chip.addView(iv, M3eComponents.marginLp(
                        M3eComponents.dp(ctx, 18), M3eComponents.dp(ctx, 18), 0, 0, M3eComponents.dp(ctx, 10), 0));
                TextView nameTv = M3eTypography.text(
                        ctx, !att.name.isEmpty() ? att.name : TdtuM3eStrings.get("reader_open_attachment"),
                        M3eTypography.Role.LABEL_LARGE, scheme.onSecondaryContainer);
                nameTv.setMaxLines(2);
                nameTv.setEllipsize(TextUtils.TruncateAt.END);
                chip.addView(nameTv, new LinearLayout.LayoutParams(0, WRAP, 1f));
                ImageView ext = new ImageView(ctx);
                ext.setImageDrawable(M3eIcons.get(ctx, M3eIcons.Icon.ARROW_UP_RIGHT, 16f, scheme.onSecondaryContainer));
                chip.addView(ext, M3eComponents.marginLp(
                        M3eComponents.dp(ctx, 16), M3eComponents.dp(ctx, 16), M3eComponents.dp(ctx, 8), 0, 0, 0));
                chip.setOnClickListener(v -> openExternalUrl(att.url));
                attBar.addView(chip, M3eComponents.marginLp(MATCH, WRAP, 0, 0, 0, M3eComponents.dp(ctx, 6)));
            }
            container.addView(attBar, M3eComponents.matchWrap());
        }

        readerOverlay.addView(container, new FrameLayout.LayoutParams(MATCH, MATCH));
    }

    private void addNativeReaderHeader(LinearLayout parent, String headline, String dateStr, String dept) {
        if (!dateStr.isEmpty() || !dept.isEmpty()) {
            float fontScale = ctx.getResources().getConfiguration().fontScale;
            boolean stackMeta = fontScale >= 1.2f && !dateStr.isEmpty() && !dept.isEmpty();
            LinearLayout meta = stackMeta ? M3eComponents.col(ctx) : M3eComponents.hRow(ctx);
            if (!dateStr.isEmpty()) {
                meta.addView(buildSmallPill(dateStr, scheme.primaryContainer, scheme.onPrimaryContainer, true));
            }
            if (!dept.isEmpty()) {
                View dp = buildSmallPill(dept, scheme.secondaryContainer, scheme.onSecondaryContainer, false);
                meta.addView(dp, M3eComponents.marginLp(
                        WRAP, WRAP,
                        stackMeta ? 0 : M3eComponents.dp(ctx, 8),
                        stackMeta ? M3eComponents.dp(ctx, 6) : 0,
                        0, 0
                ));
            }
            parent.addView(meta, M3eComponents.marginLp(MATCH, WRAP, 0, 0, 0, M3eComponents.dp(ctx, 12)));
        }
        TextView headTv = M3eTypography.text(ctx, headline, M3eTypography.Role.HEADLINE_MEDIUM, scheme.onSurface);
        parent.addView(headTv, M3eComponents.marginLp(MATCH, WRAP, 0, 0, 0, M3eComponents.dp(ctx, 16)));
    }

    private View buildFullHeightReaderView(
            String headline, String dateStr, String dept, String heroImageUrl, String rawBody, int bottomPadDp
    ) {
        String safeBody = normalizeBodyHtml(rawBody);
        String heroHtml = (!isBlank(heroImageUrl) && M3eImageLoader.isSafeImageUrl(heroImageUrl))
                ? "<img class='hero' decoding='async' src='" + escapeHtml(heroImageUrl) + "' alt=''/>"
                : "";
        try {
            WebView wv = new WebView(ctx);
            wv.setBackgroundColor(scheme.surface);
            wv.setOverScrollMode(View.OVER_SCROLL_NEVER);
            WebSettings settings = wv.getSettings();
            settings.setJavaScriptEnabled(false);
            settings.setAllowFileAccess(false);
            settings.setAllowContentAccess(false);
            settings.setDomStorageEnabled(false);
            settings.setLoadWithOverviewMode(false);
            settings.setUseWideViewPort(false);
            try {
                float fontScale = Math.max(0.75f, Math.min(2.0f, ctx.getResources().getConfiguration().fontScale));
                settings.setTextZoom(Math.round(fontScale * 100f));
            } catch (Throwable ignored) {
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                settings.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);
            }
            wv.setWebViewClient(new WebViewClient() {
                @Override
                public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                    String target = (request != null && request.getUrl() != null)
                            ? request.getUrl().toString() : null;
                    openExternalUrl(target);
                    return true;
                }

                @Override
                @SuppressWarnings("deprecation")
                public boolean shouldOverrideUrlLoading(WebView view, String url) {
                    openExternalUrl(url);
                    return true;
                }

                @Override
                public void onPageFinished(WebView view, String url) {
                    super.onPageFinished(view, url);
                    if (view != null) {
                        view.invalidate();
                    }
                }

                @Override
                @TargetApi(Build.VERSION_CODES.O)
                public boolean onRenderProcessGone(WebView view, RenderProcessGoneDetail detail) {
                    ViewGroup parent = null;
                    int idx = -1;
                    if (view != null) {
                        ViewParent vp = view.getParent();
                        if (vp instanceof ViewGroup) {
                            parent = (ViewGroup) vp;
                            idx = parent.indexOfChild(view);
                            parent.removeView(view);
                        }
                        try {
                            view.destroy();
                        } catch (Throwable ignored) {
                        }
                        if (activeWebView == view) {
                            activeWebView = null;
                        }
                    }
                    readerError = TdtuM3eStrings.get("error_generic");
                    readerLoading = false;
                    if (parent != null && readerOpen) {
                        ScrollView errScroll = new ScrollView(ctx);
                        LinearLayout errWrap = M3eComponents.col(ctx);
                        int pad = M3eComponents.dp(ctx, 18);
                        errWrap.setPadding(pad, pad, pad, M3eComponents.dp(ctx, bottomPadDp));
                        addNativeReaderHeader(errWrap, headline, dateStr, dept);
                        errWrap.addView(buildErrorCard(readerError, v -> {
                            readerError = null;
                            renderReaderContent();
                        }), M3eComponents.matchWrap());
                        errScroll.addView(errWrap, new FrameLayout.LayoutParams(MATCH, WRAP));
                        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(MATCH, 0, 1f);
                        if (idx >= 0 && idx <= parent.getChildCount()) {
                            parent.addView(errScroll, idx, lp);
                        } else {
                            parent.addView(errScroll, lp);
                        }
                    }
                    return true;
                }
            });

            String bgHex = toCssHex(scheme.surface);
            String fgHex = toCssHex(scheme.onSurface);
            String mutedHex = toCssHex(scheme.onSurfaceVariant);
            String linkHex = toCssHex(scheme.primary);
            String borderHex = toCssHex(scheme.outlineVariant);
            String pillBg = toCssHex(scheme.primaryContainer);
            String pillFg = toCssHex(scheme.onPrimaryContainer);
            String deptBg = toCssHex(scheme.secondaryContainer);
            String deptFg = toCssHex(scheme.onSecondaryContainer);

            StringBuilder metaHtml = new StringBuilder();
            if (!isBlank(dateStr) || !isBlank(dept)) {
                metaHtml.append("<div class='meta'>");
                if (!isBlank(dateStr)) {
                    metaHtml.append("<span class='pill p1'>").append(escapeHtml(dateStr)).append("</span>");
                }
                if (!isBlank(dept)) {
                    metaHtml.append("<span class='pill p2'>").append(escapeHtml(dept)).append("</span>");
                }
                metaHtml.append("</div>");
            }

            String doc = "<!DOCTYPE html><html><head><meta charset='utf-8'/>"
                    + "<meta http-equiv=\"Content-Security-Policy\" content=\"default-src 'none'; img-src https:; style-src 'unsafe-inline'\"/>"
                    + "<meta name='viewport' content='width=device-width,initial-scale=1.0'/>"
                    + "<style>"
                    + "*{box-sizing:border-box;}"
                    + "body{background:" + bgHex + ";color:" + fgHex + ";margin:0;"
                    + "padding:16px 18px " + bottomPadDp + "px 18px;"
                    + "font-family:sans-serif;font-size:15.5px;line-height:1.62;word-wrap:break-word;}"
                    + ".article-wrap{max-width:680px;margin:0 auto;}"
                    + ".meta{display:flex;flex-wrap:wrap;gap:8px;margin-bottom:12px;}"
                    + ".pill{display:inline-block;padding:4px 10px;border-radius:999px;font-size:12px;font-weight:700;font-variant-numeric:tabular-nums;}"
                    + ".p1{background:" + pillBg + ";color:" + pillFg + ";}"
                    + ".p2{background:" + deptBg + ";color:" + deptFg + ";}"
                    + "h1.headline{font-size:22px;line-height:1.25;font-weight:700;letter-spacing:-0.015em;margin:0 0 16px 0;color:" + fgHex + ";}"
                    + "a{color:" + linkHex + ";text-decoration:underline;}"
                    + ".content, .content *{color:inherit!important;background-color:transparent!important;}"
                    + ".content a, .content a *{color:" + linkHex + "!important;}"
                    + ".content font{color:inherit!important;}"
                    + "img{max-width:100%!important;height:auto!important;border-radius:14px;margin:10px 0;}"
                    + "img.hero{max-height:240px;width:100%!important;aspect-ratio:16/9;object-fit:cover;border-radius:18px;margin:0 0 14px 0;display:block;}"
                    + "table{max-width:100%!important;border-collapse:collapse;display:block;overflow-x:auto;margin:10px 0;}"
                    + "td,th{border:1px solid " + borderHex + ";padding:6px 8px;color:" + fgHex + ";}"
                    + "blockquote{margin:10px 0;padding:8px 12px;color:" + mutedHex + ";border-radius:10px;}"
                    + "p{margin:0 0 12px 0;}"
                    + ".content div{max-width:100%!important;}"
                    + "</style></head><body><div class='article-wrap'>"
                    + metaHtml
                    + (!isBlank(headline) ? "<h1 class='headline'>" + escapeHtml(headline) + "</h1>" : "")
                    + heroHtml
                    + "<div class='content'>" + safeBody + "</div>"
                    + "</div></body></html>";

            wv.loadDataWithBaseURL("about:blank", doc, "text/html", "UTF-8", null);
            activeWebView = wv;
            return wv;
        } catch (Throwable ignored) {
            ScrollView sv = new ScrollView(ctx);
            sv.setVerticalScrollBarEnabled(false);
            sv.setClipToPadding(false);
            LinearLayout fallback = new LinearLayout(ctx) {
                @Override
                protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
                    int maxW = M3eComponents.dp(ctx, 680) + getPaddingLeft() + getPaddingRight();
                    int size = MeasureSpec.getSize(widthMeasureSpec);
                    int mode = MeasureSpec.getMode(widthMeasureSpec);
                    if (size > maxW && mode != MeasureSpec.UNSPECIFIED) {
                        widthMeasureSpec = MeasureSpec.makeMeasureSpec(maxW, MeasureSpec.EXACTLY);
                    }
                    super.onMeasure(widthMeasureSpec, heightMeasureSpec);
                }
            };
            fallback.setOrientation(LinearLayout.VERTICAL);
            int hPad = M3eComponents.dp(ctx, 18);
            fallback.setPadding(hPad, M3eComponents.dp(ctx, 16), hPad, M3eComponents.dp(ctx, bottomPadDp));
            addNativeReaderHeader(fallback, headline, dateStr, dept);
            TextView tv = M3eTypography.text(ctx, "", M3eTypography.Role.BODY_LARGE, scheme.onSurface);
            Spanned spanned;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                spanned = Html.fromHtml(safeBody, Html.FROM_HTML_MODE_COMPACT);
            } else {
                spanned = Html.fromHtml(safeBody);
            }
            SpannableStringBuilder ssb = new SpannableStringBuilder(spanned);
            URLSpan[] spans = ssb.getSpans(0, ssb.length(), URLSpan.class);
            for (URLSpan span : spans) {
                final String url = span.getURL();
                int start = ssb.getSpanStart(span);
                int end = ssb.getSpanEnd(span);
                int flags = ssb.getSpanFlags(span);
                ssb.removeSpan(span);
                ssb.setSpan(new ClickableSpan() {
                    @Override
                    public void onClick(View widget) {
                        openExternalUrl(url);
                    }
                }, start, end, flags);
            }
            tv.setText(ssb);
            tv.setMovementMethod(LinkMovementMethod.getInstance());
            tv.setLinkTextColor(scheme.primary);
            fallback.addView(tv, M3eComponents.matchWrap());
            sv.addView(fallback, new FrameLayout.LayoutParams(MATCH, WRAP, Gravity.CENTER_HORIZONTAL));
            return sv;
        }
    }

    private static List<TdtuM3eModels.NewsItem> mergeNewsLists(
            List<TdtuM3eModels.NewsItem> primary,
            List<TdtuM3eModels.NewsItem> secondary
    ) {
        Map<String, TdtuM3eModels.NewsItem> seen = new LinkedHashMap<>();
        appendNewsUnique(seen, primary);
        appendNewsUnique(seen, secondary);
        return new ArrayList<>(seen.values());
    }

    private static void appendNewsUnique(
            Map<String, TdtuM3eModels.NewsItem> seen,
            List<TdtuM3eModels.NewsItem> items
    ) {
        if (items == null) {
            return;
        }
        for (TdtuM3eModels.NewsItem item : items) {
            if (item == null) {
                continue;
            }
            String key = !isBlank(item.id)
                    ? ("id:" + item.id.trim())
                    : ("td:" + item.title.trim() + "|" + item.dateStr.trim());
            if (!seen.containsKey(key)) {
                seen.put(key, item);
            }
        }
    }

    private static boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
    }

    private static String normalizeBodyHtml(String raw) {
        if (isBlank(raw)) {
            return "";
        }
        String trimmed = raw.trim();
        if (trimmed.indexOf('<') >= 0 && trimmed.indexOf('>') > trimmed.indexOf('<')) {
            String resolved = M3eScreenKit.resolveArticleRelativeUrls(trimmed);
            return addLazyLoadingToImages(M3eScreenKit.sanitizeArticleHtml(resolved));
        }
        return "<p>" + escapeHtml(trimmed).replace("\r\n", "<br/>").replace("\n", "<br/>") + "</p>";
    }

    private static String addLazyLoadingToImages(String html) {
        if (html == null || html.isEmpty() || html.indexOf('<') < 0) {
            return html;
        }
        Matcher m = IMG_TAG_PATTERN.matcher(html);
        StringBuffer sb = new StringBuffer(html.length() + 64);
        while (m.find()) {
            String attrs = m.group(1);
            if (attrs != null && LOADING_ATTR_PATTERN.matcher(attrs).find()) {
                m.appendReplacement(sb, Matcher.quoteReplacement(m.group(0)));
            } else {
                m.appendReplacement(
                        sb,
                        Matcher.quoteReplacement("<img loading=\"lazy\" decoding=\"async\"" + (attrs != null ? attrs : "") + ">")
                );
            }
        }
        m.appendTail(sb);
        return sb.toString();
    }

    private static String escapeHtml(String s) {
        if (s == null) {
            return "";
        }
        return s.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;");
    }

    private static String toCssHex(int argb) {
        return String.format(Locale.US, "#%06X", (0xFFFFFF & argb));
    }

    private void openExternalUrl(String url) {
        if (!M3eScreenKit.openHttpUrl(ctx, url) && host != null) {
            host.showToast(TdtuM3eStrings.get("error_generic"));
        }
    }

    // -------------------------------------------------------------------------
    // Helpers
    // -------------------------------------------------------------------------

    private FrameLayout buildIconButton(M3eIcons.Icon icon, String contentDesc, View.OnClickListener onClick) {
        return M3eScreenKit.buildIconButton(ctx, scheme, icon, contentDesc, onClick);
    }

    private View buildSearchEmptyCard() {
        boolean land = M3eComponents.isCompactLandscape(ctx);
        LinearLayout card = M3eComponents.col(ctx);
        card.setGravity(Gravity.CENTER_HORIZONTAL);
        card.setPadding(
                M3eComponents.dp(ctx, land ? 18 : 24), M3eComponents.dp(ctx, land ? 14 : 32),
                M3eComponents.dp(ctx, land ? 18 : 24), M3eComponents.dp(ctx, land ? 14 : 32)
        );
        card.setBackground(M3eShapes.roundedRect(ctx, scheme.surfaceContainerLow, land ? 20f : 24f));
        TextView msg = M3eTypography.text(ctx, TdtuM3eStrings.get("search_no_results"),
                M3eTypography.Role.BODY_MEDIUM, scheme.onSurfaceVariant);
        msg.setGravity(Gravity.CENTER);
        card.addView(msg, M3eComponents.matchWrap());
        TextView clearBtn = M3eTypography.text(ctx, TdtuM3eStrings.get("cd_clear_search"),
                M3eTypography.Role.LABEL_LARGE, scheme.onSecondaryContainer);
        clearBtn.setGravity(Gravity.CENTER);
        clearBtn.setMinimumHeight(M3eComponents.dp(ctx, 48));
        clearBtn.setPadding(
                M3eComponents.dp(ctx, 20), M3eComponents.dp(ctx, 10),
                M3eComponents.dp(ctx, 20), M3eComponents.dp(ctx, 10)
        );
        clearBtn.setBackground(new RippleDrawable(
                ColorStateList.valueOf(M3eColorScheme.withAlpha(scheme.onSecondaryContainer, 30)),
                M3eShapes.pill(scheme.secondaryContainer),
                M3eShapes.pill(Color.WHITE)
        ));
        clearBtn.setClickable(true);
        clearBtn.setFocusable(true);
        M3eMotion.attachSpringPress(clearBtn, 0.94f);
        clearBtn.setOnClickListener(v -> {
            searchQuery = "";
            if (searchBar != null) {
                searchBar.setQuery("");
            }
            renderList();
        });
        card.addView(clearBtn, M3eComponents.marginLp(WRAP, WRAP, 0, M3eComponents.dp(ctx, land ? 10 : 16), 0, 0));
        return card;
    }

    private View buildSmallPill(String text, int fill, int fg, boolean tabular) {
        return M3eScreenKit.buildSmallPill(ctx, null, text, fill, fg, tabular);
    }

    private View buildLoadingCard() {
        return M3eScreenKit.buildLoadingCard(ctx, scheme);
    }

    private View buildEmptyCard(String message) {
        if (M3eComponents.isCompactLandscape(ctx)) {
            LinearLayout card = M3eComponents.hRow(ctx);
            card.setGravity(Gravity.CENTER_VERTICAL);
            int padV = M3eComponents.dp(ctx, 12);
            int padH = M3eComponents.dp(ctx, 16);
            card.setPadding(padH, padV, padH, padV);
            card.setBackground(M3eShapes.roundedRect(ctx, scheme.surfaceContainerLow, 20f));
            M3eShapes.ExpressiveShapeView badge = new M3eShapes.ExpressiveShapeView(
                    ctx, M3eShapes.ShapeType.ARCH, scheme.secondaryContainer);
            badge.setIcon(M3eIcons.get(ctx, M3eIcons.Icon.EMPTY, 20f, scheme.onSecondaryContainer), 0.48f);
            int sz = M3eComponents.dp(ctx, 44);
            card.addView(badge, M3eComponents.marginLp(sz, sz, 0, 0, M3eComponents.dp(ctx, 12), 0));
            TextView tv = M3eTypography.text(ctx, message, M3eTypography.Role.TITLE_SMALL, scheme.onSurfaceVariant);
            card.addView(tv, new LinearLayout.LayoutParams(0, WRAP, 1f));
            return card;
        }
        return M3eScreenKit.buildEmptyCard(ctx, scheme, message);
    }

    private View buildErrorCard(String errMsg, View.OnClickListener onRetry) {
        return M3eScreenKit.buildErrorCard(ctx, scheme, errMsg, onRetry);
    }

    private View buildGuestCard() {
        return M3eScreenKit.buildGuestCard(ctx, scheme, M3eIcons.Icon.BELL, v -> {
            if (host != null) {
                host.openLogin();
            }
        });
    }

    private static boolean matches(String text, String queryLower) {
        return text != null && text.toLowerCase(Locale.ROOT).contains(queryLower);
    }

    private static String shorten(String s, int max) {
        if (s == null || s.length() <= max) {
            return s != null ? s : "";
        }
        return s.substring(0, max - 1) + "…";
    }
}
