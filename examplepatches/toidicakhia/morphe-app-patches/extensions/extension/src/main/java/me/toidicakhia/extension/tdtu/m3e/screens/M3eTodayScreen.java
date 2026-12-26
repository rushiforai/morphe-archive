package me.toidicakhia.extension.tdtu.m3e.screens;

import android.app.Dialog;
import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.drawable.RippleDrawable;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.TimeZone;

import me.toidicakhia.extension.tdtu.TdtuRuntimeConfig;
import me.toidicakhia.extension.tdtu.TdtuTodayScheduleEngine;
import me.toidicakhia.extension.tdtu.m3e.M3eColorScheme;
import me.toidicakhia.extension.tdtu.m3e.M3eComponents;
import me.toidicakhia.extension.tdtu.m3e.M3eIcons;
import me.toidicakhia.extension.tdtu.m3e.M3eMotion;
import me.toidicakhia.extension.tdtu.m3e.M3ePullRefreshLayout;
import me.toidicakhia.extension.tdtu.m3e.M3eShapes;
import me.toidicakhia.extension.tdtu.m3e.M3eTypography;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eApiClient;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eModels;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eSession;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eStrings;

/**
 * Unconventional asymmetric Material 3 Expressive Bento Dashboard for TDTU Student.
 * Zero uniform grids, zero left accent bars, zero eyebrows; uses expressive shapes,
 * tonal surface hierarchy, wavy live progress, SplitButton actions, and tabular numerals.
 */
public final class M3eTodayScreen implements M3eScreen {
    final M3eTodayLoader loader = new M3eTodayLoader(this);

    final M3eTodayHero heroCards = new M3eTodayHero(this);

    final M3eTodayActions actionRail = new M3eTodayActions(this);

    final M3eTodayNews newsViews = new M3eTodayNews(this);

    final M3eTodayUi uiBuilders = new M3eTodayUi(this);

    static final int MATCH = ViewGroup.LayoutParams.MATCH_PARENT;
    static final int WRAP = ViewGroup.LayoutParams.WRAP_CONTENT;

    final Context ctx;
    M3eColorScheme scheme;
    final HostActions host;
    final TdtuM3eApiClient api;

    FrameLayout rootFrame;
    M3ePullRefreshLayout pullRefreshLayout;
    private ScrollView scrollView;
    LinearLayout content;
    private View topScrim;
    private View scheduleHero;
    private View examBento;
    private String renderedDate;
    private final Runnable refreshClock = this::updateClock;
    private int topInsetPx = 0;
    private int bottomClearancePx = 0;

    // Live state
    TdtuM3eModels.StudentProfileData profile;
    TdtuM3eModels.TimetableBundle timetableBundle;
    List<TdtuM3eModels.ExamItem> exams = new ArrayList<>();
    TdtuM3eModels.DrlBundle drlBundle;
    List<TdtuM3eModels.NoticeItem> importantNotices = new ArrayList<>();
    int unreadCount = 0;
    List<TdtuM3eModels.NewsItem> newsItems = new ArrayList<>();

    boolean loadingTimetable = false;
    boolean loadingExams = false;
    boolean loadingDrl = false;
    boolean loadingNotices = false;
    boolean loadingNews = false;
    String timetableError = null;
    String examsError = null;
    String drlError = null;
    String noticesError = null;
    String newsError = null;
    boolean cachedProfile = false;
    boolean cachedTimetable = false;
    boolean cachedExams = false;
    boolean cachedDrl = false;
    boolean cachedNotices = false;
    String staleFallbackError = "";
    private boolean hasStaggeredOnce = false;
    int loadGeneration = 0;
    int timetableGen = 0;
    int examsGen = 0;
    int drlGen = 0;
    int newsGen = 0;
    int pullRefreshGen = 0;
    int pendingRefreshCount = 0;
    boolean pullRefreshAnyOk = false;
    long pullRefreshStartMs = 0L;
    Runnable pullRefreshWatchdog;
    Runnable pullRefreshSettleRunnable;
    boolean lastShowNews = TdtuRuntimeConfig.m3eShowNews;
    boolean renderPosted = false;
    Runnable pendingRenderRunnable;
    private Runnable pendingScrollRunnable;
    Dialog activeSheetDialog;
    FrameLayout quickAccessRailContainer;
    private boolean lastCompactLandscape = false;
    private Runnable pendingOrientationRunnable;

    public M3eTodayScreen(Context ctx, M3eColorScheme scheme, HostActions host) {
        this.ctx = ctx;
        this.scheme = scheme != null
                ? scheme
                : M3eColorScheme.resolve(ctx, M3eColorScheme.SCHEME_TDTU_EXPRESSIVE, M3eColorScheme.MODE_DARK, true);
        this.host = host;
        this.api = TdtuM3eApiClient.getInstance(ctx);
    }

    @Override
    public View buildView() {
        rootFrame = new FrameLayout(ctx) {
            @Override
            protected void onVisibilityChanged(View changedView, int visibility) {
                super.onVisibilityChanged(changedView, visibility);
                scheduleClockUpdate(true);
            }

            @Override
            protected void onWindowVisibilityChanged(int visibility) {
                super.onWindowVisibilityChanged(visibility);
                scheduleClockUpdate(true);
            }
        };
        rootFrame.setBackgroundColor(scheme.background);

        pullRefreshLayout = new M3ePullRefreshLayout(ctx, scheme);
        pullRefreshLayout.setTopInsetPx(topInsetPx);
        pullRefreshLayout.setOnRefreshListener(loader::triggerPullRefresh);

        scrollView = new ScrollView(ctx);
        scrollView.setVerticalScrollBarEnabled(false);
        scrollView.setClipToPadding(false);
        scrollView.setFillViewport(false);
        scrollView.setBackgroundColor(scheme.background);

        content = M3eComponents.col(ctx);
        applyScrollPadding();
        lastCompactLandscape = M3eComponents.isCompactLandscape(ctx);
        content.addOnLayoutChangeListener((v, left, top, right, bottom, oldLeft, oldTop, oldRight, oldBottom) -> {
            boolean nextLand = M3eComponents.isCompactLandscape(ctx);
            if (nextLand != lastCompactLandscape) {
                lastCompactLandscape = nextLand;
                if (pendingOrientationRunnable != null) {
                    content.removeCallbacks(pendingOrientationRunnable);
                }
                pendingOrientationRunnable = () -> {
                    pendingOrientationRunnable = null;
                    if (content != null) {
                        applyScrollPadding();
                        render();
                    }
                };
                content.post(pendingOrientationRunnable);
            }
        });
        scrollView.addView(content, new FrameLayout.LayoutParams(MATCH, WRAP));
        pullRefreshLayout.addView(scrollView, new FrameLayout.LayoutParams(MATCH, MATCH));
        pullRefreshLayout.setTargetScrollView(scrollView);
        rootFrame.addView(pullRefreshLayout, new FrameLayout.LayoutParams(MATCH, MATCH));

        topScrim = new View(ctx);
        topScrim.setClickable(false);
        topScrim.setFocusable(false);
        topScrim.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        applyTopScrim();
        rootFrame.addView(topScrim, new FrameLayout.LayoutParams(MATCH, topInsetPx + M3eComponents.dp(ctx, 18), Gravity.TOP));

        rootFrame.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
            @Override
            public void onViewAttachedToWindow(View v) {
                scheduleClockUpdate(false);
            }

            @Override
            public void onViewDetachedFromWindow(View v) {
                rootFrame.removeCallbacks(refreshClock);
                cancelPendingCallbacksAndAnims();
            }
        });
        render();
        loader.loadData(false);
        return rootFrame;
    }

    private void cancelPendingCallbacksAndAnims() {
        if (content != null) {
            if (pendingOrientationRunnable != null) {
                content.removeCallbacks(pendingOrientationRunnable);
                pendingOrientationRunnable = null;
            }
            if (pendingRenderRunnable != null) {
                content.removeCallbacks(pendingRenderRunnable);
                pendingRenderRunnable = null;
            }
            renderPosted = false;
            for (int i = 0; i < content.getChildCount(); i++) {
                content.getChildAt(i).animate().cancel();
            }
        }
        if (scrollView != null && pendingScrollRunnable != null) {
            scrollView.removeCallbacks(pendingScrollRunnable);
            pendingScrollRunnable = null;
        }
        cancelPullRefreshTracking();
    }

    void cancelPullRefreshCallbacks() {
        if (rootFrame != null) {
            if (pullRefreshWatchdog != null) {
                rootFrame.removeCallbacks(pullRefreshWatchdog);
                pullRefreshWatchdog = null;
            }
            if (pullRefreshSettleRunnable != null) {
                rootFrame.removeCallbacks(pullRefreshSettleRunnable);
                pullRefreshSettleRunnable = null;
            }
        } else {
            pullRefreshWatchdog = null;
            pullRefreshSettleRunnable = null;
        }
    }

    void cancelPullRefreshTracking() {
        pullRefreshGen++;
        pendingRefreshCount = 0;
        pullRefreshAnyOk = false;
        pullRefreshStartMs = 0L;
        cancelPullRefreshCallbacks();
        if (pullRefreshLayout != null) {
            pullRefreshLayout.cancelAnimations();
        }
    }

    @Override
    public void onThemeChanged(M3eColorScheme newScheme) {
        if (newScheme == null) {
            return;
        }
        this.scheme = newScheme;
        boolean showNewsNow = TdtuRuntimeConfig.m3eShowNews;
        boolean newsToggledOn = !lastShowNews && showNewsNow;
        lastShowNews = showNewsNow;
        if (rootFrame != null) {
            rootFrame.setBackgroundColor(scheme.background);
            scrollView.setBackgroundColor(scheme.background);
            if (pullRefreshLayout != null) {
                pullRefreshLayout.applyScheme(scheme);
            }
            applyTopScrim();
            applyScrollPadding();
            if (newsToggledOn && newsItems.isEmpty() && !loadingNews) {
                loader.loadNews(false);
            }
            render();
        }
    }

    @Override
    public void onDataUpdated() {
        if (!TdtuM3eSession.isLoggedIn()) {
            resetForAccountChange();
            return;
        }
        loader.loadData(true);
    }

    @Override
    public void resetForAccountChange() {
        loadGeneration++;
        timetableGen++;
        examsGen++;
        drlGen++;
        newsGen++;
        profile = null;
        timetableBundle = null;
        exams.clear();
        drlBundle = null;
        importantNotices.clear();
        unreadCount = 0;
        loadingTimetable = false;
        loadingExams = false;
        loadingDrl = false;
        loadingNotices = false;
        loadingNews = false;
        timetableError = null;
        examsError = null;
        drlError = null;
        noticesError = null;
        newsError = null;
        loader.resetAllCachedFlags();
        staleFallbackError = "";
        cancelPendingCallbacksAndAnims();
        if (activeSheetDialog != null && activeSheetDialog.isShowing()) {
            try {
                activeSheetDialog.dismiss();
            } catch (Throwable ignored) {
            }
            activeSheetDialog = null;
        }
        if (content != null) {
            render();
        }
    }

    @Override
    public boolean onBackPressed() {
        return false;
    }

    @Override
    public void setBottomClearancePx(int px) {
        this.bottomClearancePx = Math.max(0, px);
        applyScrollPadding();
    }

    @Override
    public void setTopInsetPx(int px) {
        this.topInsetPx = Math.max(0, px);
        if (pullRefreshLayout != null) {
            pullRefreshLayout.setTopInsetPx(this.topInsetPx);
        }
        applyScrollPadding();
        applyTopScrim();
    }

    private void applyTopScrim() {
        M3eScreenKit.applyTopScrim(ctx, topScrim, scheme, topInsetPx);
    }

    private void applyScrollPadding() {
        if (content == null) {
            return;
        }
        boolean land = M3eComponents.isCompactLandscape(ctx);
        int hPad = M3eComponents.dp(ctx, 16);
        int topPad = topInsetPx + M3eComponents.dp(ctx, land ? 4 : 12);
        int bottomPad = bottomClearancePx + M3eComponents.dp(ctx, land ? 20 : 36);
        content.setPadding(hPad, topPad, hPad, bottomPad);
    }

    // -------------------------------------------------------------------------
    // Root rendering
    // -------------------------------------------------------------------------

    void render() {
        if (content == null) {
            return;
        }
        final int savedY = scrollView != null ? scrollView.getScrollY() : 0;
        scheduleHero = null;
        examBento = null;
        renderedDate = TdtuTodayScheduleEngine.todayIsoDateVietnam();
        content.removeAllViews();
        List<View> staggerTargets = new ArrayList<>();

        boolean loggedIn = TdtuM3eSession.isLoggedIn();

        boolean land = M3eComponents.isCompactLandscape(ctx);
        lastCompactLandscape = land;
        // 1. Editorial Top Bar
        View topBar = buildTopBar(loggedIn);
        content.addView(topBar, M3eComponents.matchWrap());
        staggerTargets.add(topBar);

        if (loggedIn && loader.hasCachedFallback()) {
            View cacheHint = M3eScreenKit.buildStaleHintBanner(
                    ctx,
                    scheme,
                    staleFallbackError,
                    !staleFallbackError.isEmpty() ? v -> loader.loadData(true) : null
            );
            if (cacheHint != null) {
                content.addView(cacheHint, M3eComponents.marginLp(
                        MATCH, WRAP, 0, M3eComponents.dp(ctx, 4), 0, 0));
            }
        }

        content.addView(M3eComponents.spacer(ctx, land ? 10 : 18));

        if (!loggedIn) {
            // Guest Hero Card
            View guestHero = heroCards.buildGuestHeroCard();
            content.addView(guestHero, M3eComponents.matchWrap());
            staggerTargets.add(guestHero);

            content.addView(M3eComponents.spacer(ctx, 20));

            // Guest action rail
            quickAccessRailContainer = null;
            View rail = actionRail.buildExpressiveActionRail(false);
            content.addView(rail, M3eComponents.matchWrap());
            staggerTargets.add(rail);

            if (TdtuRuntimeConfig.m3eShowNews) {
                content.addView(M3eComponents.spacer(ctx, 20));
                View newsSection = newsViews.buildNewsCarouselSection();
                content.addView(newsSection, M3eComponents.matchWrap());
                staggerTargets.add(newsSection);
            }
        } else if (land) {
            // 2-column M3E landscape bento (gap 12dp): 1.15f left / 0.85f right
            int colGap = M3eComponents.dp(ctx, 12);
            LinearLayout twoCol = M3eComponents.hRow(ctx);
            twoCol.setBaselineAligned(false);
            twoCol.setGravity(Gravity.TOP);

            LinearLayout leftCol = M3eComponents.col(ctx);
            View heroCard = scheduleHero = heroCards.buildScheduleHeroCard();
            leftCol.addView(heroCard, M3eComponents.matchWrap());
            staggerTargets.add(heroCard);

            leftCol.addView(M3eComponents.spacer(ctx, 12));

            LinearLayout railHeader = M3eComponents.hRow(ctx);
            railHeader.setGravity(Gravity.CENTER_VERTICAL);
            TextView railTitle = M3eTypography.text(
                    ctx,
                    TdtuM3eStrings.get("today_quick_actions"),
                    M3eTypography.Role.TITLE_MEDIUM,
                    scheme.onSurface
            );
            LinearLayout.LayoutParams rtLp = new LinearLayout.LayoutParams(0, WRAP, 1f);
            rtLp.leftMargin = M3eComponents.dp(ctx, 4);
            railHeader.addView(railTitle, rtLp);
            railHeader.addView(actionRail.buildQuickEditPillButton(), M3eComponents.wrapWrap());
            leftCol.addView(railHeader, M3eComponents.marginLp(MATCH, WRAP, 0, 0, 0, M3eComponents.dp(ctx, 4)));

            quickAccessRailContainer = new FrameLayout(ctx);
            quickAccessRailContainer.addView(actionRail.buildExpressiveActionRail(true), new FrameLayout.LayoutParams(MATCH, WRAP));
            leftCol.addView(quickAccessRailContainer, M3eComponents.matchWrap());
            staggerTargets.add(quickAccessRailContainer);

            LinearLayout.LayoutParams leftLp = new LinearLayout.LayoutParams(0, WRAP, 1.15f);
            leftLp.rightMargin = colGap / 2;
            twoCol.addView(leftCol, leftLp);

            LinearLayout rightCol = M3eComponents.col(ctx);
            View bentoRow = examBento = heroCards.buildAsymmetricBentoRow();
            rightCol.addView(bentoRow, M3eComponents.matchWrap());
            staggerTargets.add(bentoRow);

            rightCol.addView(M3eComponents.spacer(ctx, 12));

            View noticesSection = newsViews.buildNoticesStackSection();
            rightCol.addView(noticesSection, M3eComponents.matchWrap());
            staggerTargets.add(noticesSection);

            LinearLayout.LayoutParams rightLp = new LinearLayout.LayoutParams(0, WRAP, 0.85f);
            rightLp.leftMargin = colGap - colGap / 2;
            twoCol.addView(rightCol, rightLp);

            content.addView(twoCol, M3eComponents.matchWrap());

            if (TdtuRuntimeConfig.m3eShowNews) {
                content.addView(M3eComponents.spacer(ctx, 16));
                View newsSection = newsViews.buildNewsCarouselSection();
                content.addView(newsSection, M3eComponents.matchWrap());
                staggerTargets.add(newsSection);
            }
        } else {
            // 2. Hero Live/Next Schedule Card (32dp radius)
            View heroCard = scheduleHero = heroCards.buildScheduleHeroCard();
            content.addView(heroCard, M3eComponents.matchWrap());
            staggerTargets.add(heroCard);

            content.addView(M3eComponents.spacer(ctx, 14));

            // 3. Asymmetric 58% / 42% Bento Row (Exam Countdown + DRL Score Medallion)
            View bentoRow = examBento = heroCards.buildAsymmetricBentoRow();
            content.addView(bentoRow, M3eComponents.matchWrap());
            staggerTargets.add(bentoRow);

            content.addView(M3eComponents.spacer(ctx, 22));

            // 4. Sculpted Expressive Action Rail (horizontal, customizable)
            LinearLayout railHeader = M3eComponents.hRow(ctx);
            railHeader.setGravity(Gravity.CENTER_VERTICAL);
            TextView railTitle = M3eTypography.text(
                    ctx,
                    TdtuM3eStrings.get("today_quick_actions"),
                    M3eTypography.Role.TITLE_MEDIUM,
                    scheme.onSurface
            );
            LinearLayout.LayoutParams rtLp = new LinearLayout.LayoutParams(0, WRAP, 1f);
            rtLp.leftMargin = M3eComponents.dp(ctx, 4);
            railHeader.addView(railTitle, rtLp);

            railHeader.addView(actionRail.buildQuickEditPillButton(), M3eComponents.wrapWrap());
            content.addView(railHeader, M3eComponents.marginLp(MATCH, WRAP, 0, 0, 0, M3eComponents.dp(ctx, 4)));

            quickAccessRailContainer = new FrameLayout(ctx);
            quickAccessRailContainer.addView(actionRail.buildExpressiveActionRail(true), new FrameLayout.LayoutParams(MATCH, WRAP));
            content.addView(quickAccessRailContainer, M3eComponents.matchWrap());
            staggerTargets.add(quickAccessRailContainer);

            content.addView(M3eComponents.spacer(ctx, 22));

            // 5. Segmented Important Notices Stack (top 4)
            View noticesSection = newsViews.buildNoticesStackSection();
            content.addView(noticesSection, M3eComponents.matchWrap());
            staggerTargets.add(noticesSection);

            if (TdtuRuntimeConfig.m3eShowNews) {
                content.addView(M3eComponents.spacer(ctx, 22));
                View newsSection = newsViews.buildNewsCarouselSection();
                content.addView(newsSection, M3eComponents.matchWrap());
                staggerTargets.add(newsSection);
            }
        }

        if (!hasStaggeredOnce && M3eMotion.areAnimationsEnabled()) {
            hasStaggeredOnce = true;
            M3eMotion.staggerEntrance(staggerTargets, 40L, 55L);
        }

        if (savedY > 0 && scrollView != null) {
            if (pendingScrollRunnable != null) {
                scrollView.removeCallbacks(pendingScrollRunnable);
            }
            pendingScrollRunnable = () -> {
                pendingScrollRunnable = null;
                if (scrollView != null) {
                    scrollView.scrollTo(0, savedY);
                }
            };
            scrollView.post(pendingScrollRunnable);
        }
        scheduleClockUpdate(false);
    }

    private void scheduleClockUpdate(boolean immediately) {
        if (rootFrame == null) {
            return;
        }
        rootFrame.removeCallbacks(refreshClock);
        if (rootFrame.isAttachedToWindow() && rootFrame.isShown()
                && rootFrame.getWindowVisibility() == View.VISIBLE) {
            rootFrame.postDelayed(refreshClock, immediately ? 0L : 60_000L - System.currentTimeMillis() % 60_000L);
        }
    }

    private void updateClock() {
        if (!TdtuTodayScheduleEngine.todayIsoDateVietnam().equals(renderedDate)) {
            render();
            return;
        }
        if (scheduleHero != null && heroCards.scheduleChangesToday) {
            scheduleHero = replaceCard(scheduleHero, heroCards.buildScheduleHeroCard());
        }
        if (examBento != null && heroCards.examChangesToday) {
            View oldExam = ((LinearLayout) examBento).getChildAt(0);
            replaceCard(oldExam, heroCards.buildExamBentoCard());
        }
        scheduleClockUpdate(false);
    }

    private static View replaceCard(View old, View next) {
        ViewGroup parent = (ViewGroup) old.getParent();
        int index = parent.indexOfChild(old);
        ViewGroup.LayoutParams params = old.getLayoutParams();
        boolean focused = old.hasFocus();
        parent.removeViewAt(index);
        parent.addView(next, index, params);
        if (focused) {
            next.requestFocus();
        }
        return next;
    }

    // -------------------------------------------------------------------------
    // Editorial Top Bar
    // -------------------------------------------------------------------------

    private View buildTopBar(boolean loggedIn) {
        boolean land = M3eComponents.isCompactLandscape(ctx);
        LinearLayout row = M3eComponents.hRow(ctx);
        row.setGravity(Gravity.CENTER_VERTICAL);

        String greeting = resolveGreeting(loggedIn);
        // Date pill chip with tabular numerals
        String todayIso = TdtuTodayScheduleEngine.todayIsoDateVietnam();
        int thu = TdtuTodayScheduleEngine.isoDateToTdtuThu(todayIso);
        String dateText = (thu >= 2 ? TdtuM3eStrings.dayFull(thu) + " · " : "") + TdtuM3eModels.isoToDmy(todayIso);
        TextView dateChip = M3eTypography.tabularText(
                ctx, dateText, M3eTypography.Role.LABEL_MEDIUM, scheme.onSecondaryContainer);
        dateChip.setSingleLine(true);
        dateChip.setPadding(
                M3eComponents.dp(ctx, 12), M3eComponents.dp(ctx, land ? 5 : 6),
                M3eComponents.dp(ctx, 12), M3eComponents.dp(ctx, land ? 5 : 6)
        );
        dateChip.setBackground(M3eShapes.pill(scheme.secondaryContainer));

        if (land) {
            TextView greetTv = M3eTypography.text(ctx, greeting, M3eTypography.Role.TITLE_LARGE, scheme.onSurface);
            greetTv.setMaxLines(1);
            greetTv.setEllipsize(TextUtils.TruncateAt.END);
            row.addView(greetTv, new LinearLayout.LayoutParams(0, WRAP, 1f));
            row.addView(dateChip, M3eComponents.marginLp(WRAP, WRAP, M3eComponents.dp(ctx, 10), 0, 0, 0));
        } else {
            LinearLayout leftCol = M3eComponents.col(ctx);
            TextView greetTv = M3eTypography.text(ctx, greeting, M3eTypography.Role.HEADLINE_LARGE, scheme.onSurface);
            greetTv.setMaxLines(2);
            greetTv.setEllipsize(TextUtils.TruncateAt.END);
            leftCol.addView(greetTv);
            leftCol.addView(dateChip, M3eComponents.marginLp(WRAP, WRAP, 0, M3eComponents.dp(ctx, 8), 0, 0));
            row.addView(leftCol, new LinearLayout.LayoutParams(0, WRAP, 1f));
        }

        // Circular Bell button with unread badge dot (48dp touch target)
        if (loggedIn) {
            FrameLayout bellWrap = new FrameLayout(ctx);
            int bellSize = M3eComponents.dp(ctx, 48);
            bellWrap.setMinimumWidth(bellSize);
            bellWrap.setMinimumHeight(bellSize);
            bellWrap.setClickable(true);
            bellWrap.setFocusable(true);
            String bellLabel = TdtuM3eStrings.get("cd_notifications");
            if (bellLabel.isEmpty()) {
                bellLabel = TdtuM3eStrings.get("notices_title");
            }
            if (unreadCount > 0) {
                String unreadSuffix = TdtuM3eStrings.format("cd_unread_count", unreadCount);
                if (!unreadSuffix.isEmpty()) {
                    bellLabel = bellLabel + ", " + unreadSuffix;
                }
            }
            bellWrap.setContentDescription(bellLabel);
            bellWrap.setBackground(new RippleDrawable(
                    ColorStateList.valueOf(M3eColorScheme.withAlpha(scheme.onSurface, 32)),
                    M3eShapes.pillWithStroke(ctx, scheme.surfaceContainerHigh, M3eColorScheme.withAlpha(scheme.outlineVariant, 90), 0.75f),
                    M3eShapes.pill(Color.WHITE)
            ));
            ImageView bellIcon = new ImageView(ctx);
            bellIcon.setImageDrawable(M3eIcons.get(ctx, M3eIcons.Icon.BELL, 22f, scheme.onSurface));
            FrameLayout.LayoutParams biLp = new FrameLayout.LayoutParams(
                    M3eComponents.dp(ctx, 22), M3eComponents.dp(ctx, 22));
            biLp.gravity = Gravity.CENTER;
            bellWrap.addView(bellIcon, biLp);

            if (unreadCount > 0) {
                View dot = new View(ctx);
                dot.setBackground(M3eShapes.pillWithStroke(ctx, scheme.error, scheme.surfaceContainerHigh, 1.5f));
                FrameLayout.LayoutParams dotLp = new FrameLayout.LayoutParams(
                        M3eComponents.dp(ctx, 11), M3eComponents.dp(ctx, 11));
                dotLp.gravity = Gravity.TOP | Gravity.END;
                dotLp.setMargins(0, M3eComponents.dp(ctx, 9), M3eComponents.dp(ctx, 9), 0);
                bellWrap.addView(dot, dotLp);
            }
            M3eMotion.attachSpringPress(bellWrap, 0.92f);
            bellWrap.setOnClickListener(v -> {
                if (host != null) {
                    host.openNoticesTab(2); // Personal Inbox
                }
            });
            row.addView(bellWrap, M3eComponents.marginLp(bellSize, bellSize, M3eComponents.dp(ctx, 8), 0, 0, 0));
        }

        return row;
    }

    private String resolveGreeting(boolean loggedIn) {
        if (!loggedIn) {
            return TdtuM3eStrings.get("today_greeting_guest");
        }
        int hour = Calendar.getInstance(TimeZone.getTimeZone("Asia/Ho_Chi_Minh")).get(Calendar.HOUR_OF_DAY);
        String base;
        if (hour < 12) {
            base = TdtuM3eStrings.get("today_greeting_morning");
        } else if (hour < 18) {
            base = TdtuM3eStrings.get("today_greeting_afternoon");
        } else {
            base = TdtuM3eStrings.get("today_greeting_evening");
        }
        String first = extractFirstName();
        if (!first.isEmpty()) {
            return base + ", " + first;
        }
        return base;
    }

    private String extractFirstName() {
        String full = (profile != null && !profile.fullName.isEmpty())
                ? profile.fullName
                : TdtuM3eSession.getFullName();
        if (full == null) {
            return "";
        }
        String trimmed = full.trim();
        if (trimmed.isEmpty()) {
            return "";
        }
        String[] parts = trimmed.split("\\s+");
        return parts[parts.length - 1];
    }

    public void onDefaultSemesterChanged() {
        loader.self.cachedTimetable = false;
        loader.self.cachedExams = false;
        loader.self.cachedDrl = false;
        loader.self.staleFallbackError = "";
        if (!TdtuM3eSession.isLoggedIn()) {
            return;
        }
        loader.loadTimetableAndExams(false, false, new boolean[]{false}, 0);
        loader.loadDrl(false, false, new boolean[]{false}, 0);
    }
}
