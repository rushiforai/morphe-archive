package me.toidicakhia.extension.tdtu.m3e.screens;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.drawable.RippleDrawable;
import android.os.SystemClock;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;
import java.util.TimeZone;

import me.toidicakhia.extension.tdtu.TdtuPreferences;
import me.toidicakhia.extension.tdtu.TdtuRuntimeConfig;
import me.toidicakhia.extension.tdtu.TdtuTodayScheduleEngine;
import me.toidicakhia.extension.tdtu.m3e.M3eColorScheme;
import me.toidicakhia.extension.tdtu.m3e.M3eComponents;
import me.toidicakhia.extension.tdtu.m3e.M3eIcons;
import me.toidicakhia.extension.tdtu.m3e.M3eMotion;
import me.toidicakhia.extension.tdtu.m3e.M3ePullRefreshLayout;
import me.toidicakhia.extension.tdtu.m3e.M3eShapes;
import me.toidicakhia.extension.tdtu.m3e.M3eTypography;
import me.toidicakhia.extension.tdtu.m3e.TdtuM3eHost;
import me.toidicakhia.extension.tdtu.m3e.data.M3eImageLoader;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eApiClient;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eModels;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eSession;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eStrings;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuScheduleAnalytics;

/**
 * Unconventional asymmetric Material 3 Expressive Bento Dashboard for TDTU Student.
 * Zero uniform grids, zero left accent bars, zero eyebrows; uses expressive shapes,
 * tonal surface hierarchy, wavy live progress, SplitButton actions, and tabular numerals.
 */
public final class M3eTodayScreen implements M3eScreen {

    private static final int MATCH = ViewGroup.LayoutParams.MATCH_PARENT;
    private static final int WRAP = ViewGroup.LayoutParams.WRAP_CONTENT;

    private final Context ctx;
    private M3eColorScheme scheme;
    private final HostActions host;
    private final TdtuM3eApiClient api;

    private FrameLayout rootFrame;
    private M3ePullRefreshLayout pullRefreshLayout;
    private ScrollView scrollView;
    private LinearLayout content;
    private View topScrim;
    private int topInsetPx = 0;
    private int bottomClearancePx = 0;

    // Live state
    private TdtuM3eModels.StudentProfileData profile;
    private TdtuM3eModels.TimetableBundle timetableBundle;
    private List<TdtuM3eModels.ExamItem> exams = new ArrayList<>();
    private TdtuM3eModels.DrlBundle drlBundle;
    private List<TdtuM3eModels.NoticeItem> importantNotices = new ArrayList<>();
    private int unreadCount = 0;
    private List<TdtuM3eModels.NewsItem> newsItems = new ArrayList<>();

    private boolean loadingTimetable = false;
    private boolean loadingExams = false;
    private boolean loadingDrl = false;
    private boolean loadingNotices = false;
    private boolean loadingNews = false;
    private String timetableError = null;
    private String examsError = null;
    private String drlError = null;
    private String noticesError = null;
    private String newsError = null;
    private boolean cachedProfile = false;
    private boolean cachedTimetable = false;
    private boolean cachedExams = false;
    private boolean cachedDrl = false;
    private boolean cachedNotices = false;
    private String staleFallbackError = "";
    private boolean hasStaggeredOnce = false;
    private int loadGeneration = 0;
    private int timetableGen = 0;
    private int examsGen = 0;
    private int drlGen = 0;
    private int newsGen = 0;
    private int pullRefreshGen = 0;
    private int pendingRefreshCount = 0;
    private boolean pullRefreshAnyOk = false;
    private long pullRefreshStartMs = 0L;
    private Runnable pullRefreshWatchdog;
    private Runnable pullRefreshSettleRunnable;
    private boolean lastShowNews = TdtuRuntimeConfig.m3eShowNews;
    private boolean renderPosted = false;
    private Runnable pendingRenderRunnable;
    private Runnable pendingScrollRunnable;
    private Dialog activeSheetDialog;
    private FrameLayout quickAccessRailContainer;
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
        rootFrame = new FrameLayout(ctx);
        rootFrame.setBackgroundColor(scheme.background);

        pullRefreshLayout = new M3ePullRefreshLayout(ctx, scheme);
        pullRefreshLayout.setTopInsetPx(topInsetPx);
        pullRefreshLayout.setOnRefreshListener(this::triggerPullRefresh);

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
            }

            @Override
            public void onViewDetachedFromWindow(View v) {
                cancelPendingCallbacksAndAnims();
            }
        });

        render();
        loadData(false);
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

    private void cancelPullRefreshCallbacks() {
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

    private void cancelPullRefreshTracking() {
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
                loadNews(false);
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
        loadData(true);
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
        resetAllCachedFlags();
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
    // Data loading
    // -------------------------------------------------------------------------

    public void onDefaultSemesterChanged() {
        cachedTimetable = false;
        cachedExams = false;
        cachedDrl = false;
        staleFallbackError = "";
        if (!TdtuM3eSession.isLoggedIn()) {
            return;
        }
        loadTimetableAndExams(false, false, new boolean[]{false}, 0);
        loadDrl(false, false, new boolean[]{false}, 0);
    }

    private void triggerPullRefresh() {
        cancelPullRefreshCallbacks();
        final int activePullGen = ++pullRefreshGen;
        pullRefreshAnyOk = false;
        pullRefreshStartMs = SystemClock.elapsedRealtime();

        boolean loggedIn = TdtuM3eSession.isLoggedIn();
        boolean includeNews = TdtuRuntimeConfig.m3eShowNews;
        if (loggedIn) {
            // Profile + Timetable + Exams + DRL + Notices + Unread (+ optional News)
            pendingRefreshCount = 6 + (includeNews ? 1 : 0);
        } else {
            // Guest: optional News only
            pendingRefreshCount = includeNews ? 1 : 0;
        }

        if (pullRefreshLayout != null && !pullRefreshLayout.isRefreshing()) {
            pullRefreshLayout.setRefreshing(true);
        }

        if (rootFrame != null) {
            pullRefreshWatchdog = () -> {
                pullRefreshWatchdog = null;
                if (activePullGen != pullRefreshGen) {
                    return;
                }
                pendingRefreshCount = 0;
                finishPullRefresh(activePullGen, pullRefreshAnyOk);
            };
            rootFrame.postDelayed(pullRefreshWatchdog, 12_000L);
        }

        if (pendingRefreshCount == 0) {
            finishPullRefresh(activePullGen, true);
            return;
        }

        loadData(true, activePullGen);
    }

    private void onPullRefreshLegFinished(int activePullGen, boolean ok) {
        if (activePullGen <= 0 || activePullGen != pullRefreshGen || pendingRefreshCount <= 0) {
            return;
        }
        if (ok) {
            pullRefreshAnyOk = true;
        }
        pendingRefreshCount--;
        if (pendingRefreshCount == 0) {
            finishPullRefresh(activePullGen, pullRefreshAnyOk);
        }
    }

    private void finishPullRefresh(int activePullGen, boolean success) {
        if (activePullGen != pullRefreshGen) {
            return;
        }
        cancelPullRefreshCallbacks();
        long elapsed = pullRefreshStartMs > 0L ? Math.max(0L, SystemClock.elapsedRealtime() - pullRefreshStartMs) : 450L;
        long remaining = Math.max(0L, 450L - elapsed);
        if (remaining <= 0L || rootFrame == null) {
            pullRefreshGen++;
            if (pullRefreshLayout != null) {
                pullRefreshLayout.completeRefresh(success);
            }
            return;
        }
        pullRefreshSettleRunnable = () -> {
            pullRefreshSettleRunnable = null;
            if (activePullGen != pullRefreshGen) {
                return;
            }
            pullRefreshGen++;
            if (pullRefreshLayout != null) {
                pullRefreshLayout.completeRefresh(success);
            }
        };
        rootFrame.postDelayed(pullRefreshSettleRunnable, remaining);
    }

    private void resetAllCachedFlags() {
        cachedProfile = false;
        cachedTimetable = false;
        cachedExams = false;
        cachedDrl = false;
        cachedNotices = false;
    }

    private boolean hasCachedFallback() {
        return cachedProfile || cachedTimetable || cachedExams || cachedDrl || cachedNotices
                || !staleFallbackError.isEmpty();
    }

    private void loadData(boolean force) {
        loadData(force, 0);
    }

    private void loadData(boolean force, int activePullGen) {
        if (activePullGen <= 0 && pendingRefreshCount > 0) {
            cancelPullRefreshTracking();
        }
        final int gen = ++loadGeneration;
        boolean loggedIn = TdtuM3eSession.isLoggedIn();
        boolean includeNews = TdtuRuntimeConfig.m3eShowNews;
        lastShowNews = includeNews;

        if (!loggedIn) {
            timetableGen++;
            examsGen++;
            drlGen++;
            loadingTimetable = false;
            loadingExams = false;
            loadingDrl = false;
            loadingNotices = false;
            timetableError = null;
            if (includeNews) {
                loadNews(force, activePullGen);
            } else {
                newsGen++;
                loadingNews = false;
                newsError = null;
            }
            render();
            return;
        }

        loadingTimetable = true;
        loadingExams = true;
        loadingDrl = true;
        loadingNotices = true;
        timetableError = null;
        examsError = null;
        drlError = null;
        noticesError = null;
        resetAllCachedFlags();
        staleFallbackError = "";
        final boolean[] refreshErrorToastShown = new boolean[]{false};
        if (includeNews) {
            loadNews(force, activePullGen, refreshErrorToastShown);
        } else {
            newsGen++;
            loadingNews = false;
            newsError = null;
        }
        final boolean hasCachedData = profile != null || timetableBundle != null
                || !exams.isEmpty() || drlBundle != null || !importantNotices.isEmpty();
        if (timetableBundle == null && drlBundle == null && importantNotices.isEmpty()) {
            render();
        }

        // Profile
        api.getProfile(force, result -> {
            if (gen != loadGeneration) {
                onPullRefreshLegFinished(activePullGen, false);
                return;
            }
            boolean ok = result != null && result.ok && result.data != null;
            if (ok) {
                profile = result.data;
                cachedProfile = result.fromCache;
                recordStaleFallback(result, force, refreshErrorToastShown);
                scheduleRender();
            } else if (force && hasCachedData && (result == null || !result.ok)) {
                maybeShowRefreshErrorToast(refreshErrorToastShown, result);
            }
            onPullRefreshLegFinished(activePullGen, ok && !result.isStaleFallback());
        });

        loadTimetableAndExams(force, hasCachedData, refreshErrorToastShown, activePullGen);

        // DRL bundle (preferred term)
        loadDrl(force, hasCachedData, refreshErrorToastShown, activePullGen);

        // Important notices + unread badge
        api.getImportantNotices(force, result -> {
            if (gen != loadGeneration) {
                onPullRefreshLegFinished(activePullGen, false);
                return;
            }
            loadingNotices = false;
            boolean ok = result != null && result.ok && result.data != null;
            if (ok) {
                importantNotices = new ArrayList<>(result.data);
                noticesError = null;
                cachedNotices = result.fromCache;
                recordStaleFallback(result, force, refreshErrorToastShown);
            } else {
                noticesError = (result != null && !TextUtils.isEmpty(result.errorMessage))
                        ? result.errorMessage
                        : TdtuM3eStrings.get("error_generic");
                if (force && hasCachedData && (result == null || !result.ok)) {
                    maybeShowRefreshErrorToast(refreshErrorToastShown, result);
                }
            }
            scheduleRender();
            onPullRefreshLegFinished(activePullGen, ok && !result.isStaleFallback());
        });
        api.getUnreadNotificationCount(result -> {
            if (gen != loadGeneration) {
                onPullRefreshLegFinished(activePullGen, false);
                return;
            }
            boolean ok = result != null && result.ok && result.data != null;
            if (ok) {
                unreadCount = Math.max(0, result.data);
                recordStaleFallback(result, force, refreshErrorToastShown);
                scheduleRender();
            } else if (force && hasCachedData && (result == null || !result.ok)) {
                maybeShowRefreshErrorToast(refreshErrorToastShown, result);
            }
            onPullRefreshLegFinished(activePullGen, ok && !result.isStaleFallback());
        });
    }

    private void loadNews(boolean force) {
        loadNews(force, 0);
    }

    private void loadNews(boolean force, int activePullGen) {
        loadNews(force, activePullGen, null);
    }

    private void loadNews(boolean force, int activePullGen, boolean[] refreshErrorToastShown) {
        if (!TdtuRuntimeConfig.m3eShowNews) {
            newsGen++;
            loadingNews = false;
            newsError = null;
            onPullRefreshLegFinished(activePullGen, false);
            return;
        }
        final int gen = ++newsGen;
        final boolean[] toastShown = refreshErrorToastShown != null
                ? refreshErrorToastShown : new boolean[]{false};
        loadingNews = true;
        newsError = null;
        api.getNews(6, 0, force, result -> {
            if (gen != newsGen || rootFrame == null) {
                onPullRefreshLegFinished(activePullGen, false);
                return;
            }
            loadingNews = false;
            boolean ok = result != null && result.ok && result.data != null;
            if (ok) {
                newsItems = new ArrayList<>(result.data);
                newsError = null;
                recordStaleFallback(result, force, toastShown);
            } else {
                newsError = (result != null && !TextUtils.isEmpty(result.errorMessage))
                        ? result.errorMessage
                        : TdtuM3eStrings.get("error_generic");
            }
            scheduleRender();
            onPullRefreshLegFinished(activePullGen, ok && !result.isStaleFallback());
        });
    }

    private void loadDrl(
            boolean force, boolean hasCachedData, boolean[] refreshErrorToastShown, int activePullGen
    ) {
        final int dGen = ++drlGen;
        loadingDrl = true;
        drlError = null;
        cachedDrl = false;
        api.getDrlBundle(null, force, result -> {
            if (dGen != drlGen) {
                onPullRefreshLegFinished(activePullGen, false);
                return;
            }
            loadingDrl = false;
            boolean ok = result != null && result.ok && result.data != null;
            if (ok) {
                drlBundle = result.data;
                drlError = null;
                cachedDrl = result.fromCache;
                recordStaleFallback(result, force, refreshErrorToastShown);
            } else {
                drlError = (result != null && !TextUtils.isEmpty(result.errorMessage))
                        ? result.errorMessage
                        : TdtuM3eStrings.get("error_generic");
                if (force && hasCachedData && (result == null || !result.ok)) {
                    maybeShowRefreshErrorToast(refreshErrorToastShown, result);
                }
            }
            scheduleRender();
            onPullRefreshLegFinished(activePullGen, ok && !result.isStaleFallback());
        });
    }

    private void loadTimetableAndExams(
            boolean force, boolean hasCachedData, boolean[] refreshErrorToastShown, int activePullGen
    ) {
        final int ttGen = ++timetableGen;
        final int exGen = ++examsGen;
        loadingTimetable = true;
        loadingExams = true;
        timetableError = null;
        examsError = null;
        cachedTimetable = false;
        cachedExams = false;

        // Timetable (both majors merged for accurate Today Hero)
        api.getTimetableBothMajors(null, force, result -> {
            if (ttGen != timetableGen) {
                onPullRefreshLegFinished(activePullGen, false);
                return;
            }
            loadingTimetable = false;
            boolean ok = result != null && result.ok && result.data != null;
            if (ok) {
                timetableBundle = result.data;
                timetableError = null;
                cachedTimetable = result.fromCache;
                recordStaleFallback(result, force, refreshErrorToastShown);
            } else {
                String err = (result != null && !TextUtils.isEmpty(result.errorMessage))
                        ? result.errorMessage
                        : TdtuM3eStrings.get("error_generic");
                if (timetableBundle == null) {
                    timetableError = err;
                } else if (force) {
                    maybeShowRefreshErrorToast(refreshErrorToastShown, err);
                }
            }
            scheduleRender();
            onPullRefreshLegFinished(activePullGen, ok && !result.isStaleFallback());
        });

        // Exams (preferred semester)
        api.getExamTerms(force, termsRes -> {
            if (exGen != examsGen) {
                onPullRefreshLegFinished(activePullGen, false);
                return;
            }
            if (termsRes == null || !termsRes.ok) {
                loadingExams = false;
                examsError = (termsRes != null && !TextUtils.isEmpty(termsRes.errorMessage))
                        ? termsRes.errorMessage
                        : TdtuM3eStrings.get("error_generic");
                if (force && hasCachedData) {
                    maybeShowRefreshErrorToast(refreshErrorToastShown, termsRes);
                }
                scheduleRender();
                onPullRefreshLegFinished(activePullGen, false);
                return;
            }
            if (termsRes.data == null || termsRes.data.isEmpty()) {
                loadingExams = false;
                exams.clear();
                examsError = null;
                recordStaleFallback(termsRes, force, refreshErrorToastShown);
                scheduleRender();
                onPullRefreshLegFinished(activePullGen, !termsRes.isStaleFallback());
                return;
            }
            recordStaleFallback(termsRes, force, refreshErrorToastShown);
            TdtuM3eModels.TermData chosen = M3eScreenKit.pickPreferredTerm(
                    termsRes.data, TdtuRuntimeConfig.m3eDefaultSemester);
            if (chosen == null) {
                loadingExams = false;
                exams.clear();
                examsError = null;
                scheduleRender();
                onPullRefreshLegFinished(activePullGen, !termsRes.isStaleFallback());
                return;
            }
            api.getExams(chosen.termId, force, examRes -> {
                if (exGen != examsGen) {
                    onPullRefreshLegFinished(activePullGen, false);
                    return;
                }
                loadingExams = false;
                boolean ok = examRes != null && examRes.ok && examRes.data != null;
                if (ok) {
                    exams = new ArrayList<>(examRes.data);
                    examsError = null;
                    cachedExams = termsRes.fromCache || examRes.fromCache;
                    recordStaleFallback(examRes, force, refreshErrorToastShown);
                } else {
                    examsError = (examRes != null && !TextUtils.isEmpty(examRes.errorMessage))
                            ? examRes.errorMessage
                            : TdtuM3eStrings.get("error_generic");
                    if (force && hasCachedData && (examRes == null || !examRes.ok)) {
                        maybeShowRefreshErrorToast(refreshErrorToastShown, examRes);
                    }
                }
                scheduleRender();
                onPullRefreshLegFinished(activePullGen, ok && !examRes.isStaleFallback());
            });
        });
    }

    private void recordStaleFallback(TdtuM3eModels.ApiResult<?> res, boolean force, boolean[] toastShown) {
        if (res != null && res.isStaleFallback()) {
            staleFallbackError = res.staleError;
            if (force) {
                maybeShowRefreshErrorToast(toastShown, res.staleError);
            }
        }
    }

    private void maybeShowRefreshErrorToast(boolean[] toastShown, TdtuM3eModels.ApiResult<?> res) {
        String msg = (res != null && !TextUtils.isEmpty(res.errorMessage))
                ? res.errorMessage
                : TdtuM3eStrings.get("error_generic");
        maybeShowRefreshErrorToast(toastShown, msg);
    }

    private void maybeShowRefreshErrorToast(boolean[] toastShown, String message) {
        if (toastShown[0] || host == null) {
            return;
        }
        toastShown[0] = true;
        String msg = !TextUtils.isEmpty(message) ? message : TdtuM3eStrings.get("error_generic");
        host.showToast(msg);
    }

    private void scheduleRender() {
        if (content == null || renderPosted) {
            return;
        }
        renderPosted = true;
        pendingRenderRunnable = () -> {
            pendingRenderRunnable = null;
            renderPosted = false;
            render();
        };
        content.post(pendingRenderRunnable);
    }

    // -------------------------------------------------------------------------
    // Root rendering
    // -------------------------------------------------------------------------

    private void render() {
        if (content == null) {
            return;
        }
        final int savedY = scrollView != null ? scrollView.getScrollY() : 0;
        content.removeAllViews();
        List<View> staggerTargets = new ArrayList<>();

        boolean loggedIn = TdtuM3eSession.isLoggedIn();

        boolean land = M3eComponents.isCompactLandscape(ctx);
        lastCompactLandscape = land;
        // 1. Editorial Top Bar
        View topBar = buildTopBar(loggedIn);
        content.addView(topBar, M3eComponents.matchWrap());
        staggerTargets.add(topBar);

        if (loggedIn && hasCachedFallback()) {
            View cacheHint = M3eScreenKit.buildStaleHintBanner(
                    ctx,
                    scheme,
                    staleFallbackError,
                    !staleFallbackError.isEmpty() ? v -> loadData(true) : null
            );
            if (cacheHint != null) {
                content.addView(cacheHint, M3eComponents.marginLp(
                        MATCH, WRAP, 0, M3eComponents.dp(ctx, 4), 0, 0));
            }
        }

        content.addView(M3eComponents.spacer(ctx, land ? 10 : 18));

        if (!loggedIn) {
            // Guest Hero Card
            View guestHero = buildGuestHeroCard();
            content.addView(guestHero, M3eComponents.matchWrap());
            staggerTargets.add(guestHero);

            content.addView(M3eComponents.spacer(ctx, 20));

            // Guest action rail
            quickAccessRailContainer = null;
            View rail = buildExpressiveActionRail(false);
            content.addView(rail, M3eComponents.matchWrap());
            staggerTargets.add(rail);

            if (TdtuRuntimeConfig.m3eShowNews) {
                content.addView(M3eComponents.spacer(ctx, 20));
                View newsSection = buildNewsCarouselSection();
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
            View heroCard = buildScheduleHeroCard();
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
            railHeader.addView(buildQuickEditPillButton(), M3eComponents.wrapWrap());
            leftCol.addView(railHeader, M3eComponents.marginLp(MATCH, WRAP, 0, 0, 0, M3eComponents.dp(ctx, 4)));

            quickAccessRailContainer = new FrameLayout(ctx);
            quickAccessRailContainer.addView(buildExpressiveActionRail(true), new FrameLayout.LayoutParams(MATCH, WRAP));
            leftCol.addView(quickAccessRailContainer, M3eComponents.matchWrap());
            staggerTargets.add(quickAccessRailContainer);

            LinearLayout.LayoutParams leftLp = new LinearLayout.LayoutParams(0, WRAP, 1.15f);
            leftLp.rightMargin = colGap / 2;
            twoCol.addView(leftCol, leftLp);

            LinearLayout rightCol = M3eComponents.col(ctx);
            View bentoRow = buildAsymmetricBentoRow();
            rightCol.addView(bentoRow, M3eComponents.matchWrap());
            staggerTargets.add(bentoRow);

            rightCol.addView(M3eComponents.spacer(ctx, 12));

            View noticesSection = buildNoticesStackSection();
            rightCol.addView(noticesSection, M3eComponents.matchWrap());
            staggerTargets.add(noticesSection);

            LinearLayout.LayoutParams rightLp = new LinearLayout.LayoutParams(0, WRAP, 0.85f);
            rightLp.leftMargin = colGap - colGap / 2;
            twoCol.addView(rightCol, rightLp);

            content.addView(twoCol, M3eComponents.matchWrap());

            if (TdtuRuntimeConfig.m3eShowNews) {
                content.addView(M3eComponents.spacer(ctx, 16));
                View newsSection = buildNewsCarouselSection();
                content.addView(newsSection, M3eComponents.matchWrap());
                staggerTargets.add(newsSection);
            }
        } else {
            // 2. Hero Live/Next Schedule Card (32dp radius)
            View heroCard = buildScheduleHeroCard();
            content.addView(heroCard, M3eComponents.matchWrap());
            staggerTargets.add(heroCard);

            content.addView(M3eComponents.spacer(ctx, 14));

            // 3. Asymmetric 58% / 42% Bento Row (Exam Countdown + DRL Score Medallion)
            View bentoRow = buildAsymmetricBentoRow();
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

            railHeader.addView(buildQuickEditPillButton(), M3eComponents.wrapWrap());
            content.addView(railHeader, M3eComponents.marginLp(MATCH, WRAP, 0, 0, 0, M3eComponents.dp(ctx, 4)));

            quickAccessRailContainer = new FrameLayout(ctx);
            quickAccessRailContainer.addView(buildExpressiveActionRail(true), new FrameLayout.LayoutParams(MATCH, WRAP));
            content.addView(quickAccessRailContainer, M3eComponents.matchWrap());
            staggerTargets.add(quickAccessRailContainer);

            content.addView(M3eComponents.spacer(ctx, 22));

            // 5. Segmented Important Notices Stack (top 4)
            View noticesSection = buildNoticesStackSection();
            content.addView(noticesSection, M3eComponents.matchWrap());
            staggerTargets.add(noticesSection);

            if (TdtuRuntimeConfig.m3eShowNews) {
                content.addView(M3eComponents.spacer(ctx, 22));
                View newsSection = buildNewsCarouselSection();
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

    // -------------------------------------------------------------------------
    // Guest Hero Card
    // -------------------------------------------------------------------------

    private View buildGuestHeroCard() {
        FrameLayout outer = new FrameLayout(ctx);
        outer.setBackground(M3eShapes.roundedRect(ctx, scheme.primaryContainer, 32f));
        M3eShapes.clipToRoundedRect(outer, 32f);

        // Decorative geometric shape peeking off corner
        M3eShapes.ExpressiveShapeView deco = new M3eShapes.ExpressiveShapeView(
                ctx, M3eShapes.ShapeType.SOFT_BURST, M3eColorScheme.withAlpha(scheme.primary, 36));
        deco.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        int decoSize = M3eComponents.dp(ctx, 140);
        FrameLayout.LayoutParams dLp = new FrameLayout.LayoutParams(decoSize, decoSize);
        dLp.gravity = Gravity.TOP | Gravity.END;
        dLp.setMargins(0, -M3eComponents.dp(ctx, 36), -M3eComponents.dp(ctx, 32), 0);
        outer.addView(deco, dLp);

        LinearLayout inner = M3eComponents.col(ctx);
        int pad = M3eComponents.dp(ctx, 22);
        inner.setPadding(pad, pad, pad, pad);

        M3eShapes.ExpressiveShapeView badge = new M3eShapes.ExpressiveShapeView(
                ctx, M3eShapes.ShapeType.COOKIE_7, scheme.primary);
        badge.setIcon(M3eIcons.get(ctx, M3eIcons.Icon.SPARKLE, 22f, scheme.onPrimary), 0.48f);
        inner.addView(badge, new LinearLayout.LayoutParams(M3eComponents.dp(ctx, 48), M3eComponents.dp(ctx, 48)));

        TextView title = M3eTypography.text(
                ctx,
                TdtuM3eStrings.get("today_guest_banner_title"),
                M3eTypography.Role.HEADLINE_MEDIUM,
                scheme.onPrimaryContainer
        );
        inner.addView(title, M3eComponents.marginLp(MATCH, WRAP, 0, M3eComponents.dp(ctx, 14), 0, 0));

        TextView sub = M3eTypography.text(
                ctx,
                TdtuM3eStrings.get("today_guest_banner_sub"),
                M3eTypography.Role.BODY_MEDIUM,
                M3eColorScheme.withAlpha(scheme.onPrimaryContainer, 215)
        );
        inner.addView(sub, M3eComponents.marginLp(MATCH, WRAP, 0, M3eComponents.dp(ctx, 6), 0, M3eComponents.dp(ctx, 18)));

        TextView cta = M3eTypography.text(
                ctx,
                TdtuM3eStrings.get("today_guest_sign_in"),
                M3eTypography.Role.LABEL_LARGE,
                scheme.onPrimary
        );
        cta.setGravity(Gravity.CENTER);
        cta.setMinimumHeight(M3eComponents.dp(ctx, 48));
        cta.setPadding(M3eComponents.dp(ctx, 24), M3eComponents.dp(ctx, 12), M3eComponents.dp(ctx, 24), M3eComponents.dp(ctx, 12));
        cta.setBackground(new RippleDrawable(
                ColorStateList.valueOf(M3eColorScheme.withAlpha(scheme.onPrimary, 40)),
                M3eShapes.pill(scheme.primary),
                M3eShapes.pill(Color.WHITE)
        ));
        M3eMotion.attachSpringPress(cta, 0.95f);
        cta.setOnClickListener(v -> {
            if (host != null) {
                host.openLogin();
            }
        });
        inner.addView(cta, M3eComponents.wrapWrap());

        outer.addView(inner, new FrameLayout.LayoutParams(MATCH, WRAP));
        return outer;
    }

    // -------------------------------------------------------------------------
    // Hero Live / Next Schedule Card (32dp radius)
    // -------------------------------------------------------------------------

    private View buildScheduleHeroCard() {
        FrameLayout outer = new FrameLayout(ctx);
        outer.setBackground(M3eShapes.roundedRect(ctx, scheme.primaryContainer, 32f));
        M3eShapes.clipToRoundedRect(outer, 32f);

        // Subtle sculpted shape motif in top-right corner
        M3eShapes.ExpressiveShapeView deco = new M3eShapes.ExpressiveShapeView(
                ctx, M3eShapes.ShapeType.SUNNY, M3eColorScheme.withAlpha(scheme.primary, 28));
        deco.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        int decoSize = M3eComponents.dp(ctx, 156);
        FrameLayout.LayoutParams dLp = new FrameLayout.LayoutParams(decoSize, decoSize);
        dLp.gravity = Gravity.TOP | Gravity.END;
        dLp.setMargins(0, -M3eComponents.dp(ctx, 44), -M3eComponents.dp(ctx, 40), 0);
        outer.addView(deco, dLp);

        LinearLayout inner = M3eComponents.col(ctx);
        int pad = M3eComponents.dp(ctx, M3eComponents.isCompactLandscape(ctx) ? 14 : 20);
        inner.setPadding(pad, pad, pad, pad);

        if (loadingTimetable && timetableBundle == null) {
            LinearLayout loadRow = M3eComponents.hRow(ctx);
            M3eComponents.MorphingLoadingView loader = new M3eComponents.MorphingLoadingView(ctx);
            loader.setColors(scheme.primary, scheme.onPrimary);
            loadRow.addView(loader, new LinearLayout.LayoutParams(M3eComponents.dp(ctx, 44), M3eComponents.dp(ctx, 44)));
            TextView loadTv = M3eTypography.text(
                    ctx, TdtuM3eStrings.get("loading"), M3eTypography.Role.TITLE_MEDIUM, scheme.onPrimaryContainer);
            loadRow.addView(loadTv, M3eComponents.marginLp(WRAP, WRAP, M3eComponents.dp(ctx, 14), 0, 0, 0));
            inner.addView(loadRow, M3eComponents.marginLp(MATCH, WRAP, 0, M3eComponents.dp(ctx, 14), 0, M3eComponents.dp(ctx, 14)));
            outer.addView(inner, new FrameLayout.LayoutParams(MATCH, WRAP));
            return outer;
        }

        if (timetableError != null && timetableBundle == null) {
            String msg = !TextUtils.isEmpty(timetableError)
                    ? timetableError : TdtuM3eStrings.get("error_generic");
            TextView errTitle = M3eTypography.text(
                    ctx,
                    M3eScreenKit.resolveErrorTitle(msg),
                    M3eTypography.Role.TITLE_MEDIUM,
                    scheme.onPrimaryContainer);
            inner.addView(errTitle);
            TextView errDetail = M3eTypography.text(
                    ctx,
                    msg,
                    M3eTypography.Role.BODY_MEDIUM,
                    M3eColorScheme.withAlpha(scheme.onPrimaryContainer, 215));
            inner.addView(errDetail, M3eComponents.marginLp(
                    MATCH, WRAP, 0, M3eComponents.dp(ctx, 4), 0, 0));
            TextView retryBtn = buildInlinePillButton(
                    TdtuM3eStrings.get("retry"), scheme.primary, scheme.onPrimary, v -> loadData(true));
            inner.addView(retryBtn, M3eComponents.marginLp(WRAP, WRAP, 0, M3eComponents.dp(ctx, 14), 0, 0));
            outer.addView(inner, new FrameLayout.LayoutParams(MATCH, WRAP));
            return outer;
        }

        String todayIso = TdtuTodayScheduleEngine.todayIsoDateVietnam();
        int nowMin = TdtuM3eModels.currentMinutesOfDayVietnam();
        List<TdtuM3eModels.ScheduleClassItem> todayClasses =
                TdtuM3eModels.expandClassesForDate(timetableBundle, todayIso);
        TdtuM3eModels.ActiveClassState activeState =
                TdtuM3eModels.findCurrentOrNextClass(todayClasses, nowMin);

        TdtuM3eModels.ScheduleClassItem heroClass = null;
        String statusBadgeText;
        String timeHintText = "";
        boolean isLiveNow = false;
        boolean showingFutureDay = false;
        String futureDateIso = null;
        List<TdtuM3eModels.ScheduleClassItem> previewClasses = new ArrayList<>();

        if (activeState.current != null) {
            heroClass = activeState.current;
            isLiveNow = true;
            statusBadgeText = TdtuM3eStrings.get("today_hero_ongoing");
            timeHintText = TdtuM3eStrings.format("today_minutes_left", activeState.minutesUntilOrRemaining);
            for (TdtuM3eModels.ScheduleClassItem item : todayClasses) {
                if (item != heroClass && !"absent".equalsIgnoreCase(item.status) && !hasClassEnded(item, nowMin)) {
                    previewClasses.add(item);
                }
            }
        } else if (activeState.next != null) {
            heroClass = activeState.next;
            statusBadgeText = TdtuM3eStrings.get("today_hero_upcoming");
            int mins = activeState.minutesUntilOrRemaining;
            if (mins >= 60) {
                timeHintText = TdtuM3eStrings.format("today_hours_until", mins / 60, mins % 60);
            } else {
                timeHintText = TdtuM3eStrings.format("today_minutes_until", Math.max(1, mins));
            }
            for (TdtuM3eModels.ScheduleClassItem item : todayClasses) {
                if (item != heroClass && !"absent".equalsIgnoreCase(item.status) && !hasClassEnded(item, nowMin)) {
                    previewClasses.add(item);
                }
            }
        } else {
            // Either done for today or no classes today -> look ahead for next scheduled class day
            TdtuM3eModels.NextClassDay nextDay =
                    TdtuM3eModels.findNextScheduledClassDay(timetableBundle, todayIso, 60);
            if (nextDay != null && !nextDay.classes.isEmpty()) {
                showingFutureDay = true;
                futureDateIso = nextDay.dateIso;
                heroClass = nextDay.classes.get(0);
                int diff = TdtuM3eModels.diffDaysIso(todayIso, nextDay.dateIso);
                if (diff == 1) {
                    statusBadgeText = TdtuM3eStrings.get("tomorrow");
                } else {
                    int thu = TdtuTodayScheduleEngine.isoDateToTdtuThu(nextDay.dateIso);
                    statusBadgeText = (thu >= 2 ? TdtuM3eStrings.dayShort(thu) + " · " : "")
                            + TdtuM3eModels.isoToDmy(nextDay.dateIso);
                }
                for (int i = 1; i < nextDay.classes.size(); i++) {
                    previewClasses.add(nextDay.classes.get(i));
                }
            } else {
                if (todayClasses.isEmpty()) {
                    int todayThu = TdtuTodayScheduleEngine.isoDateToTdtuThu(todayIso);
                    boolean isWeekend = (todayThu == 7 || todayThu == 8);
                    if (TdtuM3eStrings.isVietnamese()) {
                        statusBadgeText = isWeekend ? "Cuối tuần" : "Trống lịch";
                    } else {
                        statusBadgeText = isWeekend ? "Weekend" : "Free day";
                    }
                } else {
                    statusBadgeText = TdtuM3eStrings.isVietnamese() ? "Hoàn thành" : "All done";
                }
            }
        }

        // Top Row: Live Status Pill + COOKIE_4 / SUNNY count medallion
        LinearLayout topRow = M3eComponents.hRow(ctx);
        topRow.setGravity(Gravity.CENTER_VERTICAL);

        int statusBg = isLiveNow ? scheme.primary : (showingFutureDay ? scheme.tertiaryContainer : scheme.surfaceContainerLowest);
        int statusFg = isLiveNow ? scheme.onPrimary : (showingFutureDay ? scheme.onTertiaryContainer : scheme.onSurface);
        LinearLayout statusPill = M3eComponents.hRow(ctx);
        statusPill.setPadding(
                M3eComponents.dp(ctx, 12), M3eComponents.dp(ctx, 6),
                M3eComponents.dp(ctx, 12), M3eComponents.dp(ctx, 6)
        );
        statusPill.setBackground(M3eShapes.pill(statusBg));
        if (isLiveNow) {
            View liveDot = new View(ctx);
            liveDot.setBackground(M3eShapes.pill(statusFg));
            statusPill.addView(liveDot, M3eComponents.marginLp(
                    M3eComponents.dp(ctx, 7), M3eComponents.dp(ctx, 7), 0, 0, M3eComponents.dp(ctx, 7), 0));
        }
        TextView statusTv = M3eTypography.tabularText(ctx, statusBadgeText, M3eTypography.Role.LABEL_MEDIUM, statusFg);
        statusTv.setSingleLine(true);
        statusPill.addView(statusTv);
        topRow.addView(statusPill, M3eComponents.wrapWrap());

        if (!timeHintText.isEmpty()) {
            TextView hintTv = M3eTypography.tabularText(
                    ctx, timeHintText, M3eTypography.Role.LABEL_MEDIUM,
                    M3eColorScheme.withAlpha(scheme.onPrimaryContainer, 210)
            );
            hintTv.setSingleLine(true);
            hintTv.setEllipsize(TextUtils.TruncateAt.END);
            topRow.addView(hintTv, M3eComponents.marginLp(0, WRAP, M3eComponents.dp(ctx, 10), 0, 0, 0));
            ((LinearLayout.LayoutParams) hintTv.getLayoutParams()).weight = 1f;
        } else {
            View fill = new View(ctx);
            topRow.addView(fill, new LinearLayout.LayoutParams(0, 1, 1f));
        }

        // Expressive medallion showing count of classes today (or SUNNY badge when free)
        int medallionSize = M3eComponents.dp(ctx, 44);
        M3eShapes.ExpressiveShapeView medallion = new M3eShapes.ExpressiveShapeView(
                ctx,
                showingFutureDay ? M3eShapes.ShapeType.SUNNY : M3eShapes.ShapeType.COOKIE_4,
                showingFutureDay ? scheme.tertiary : scheme.primary
        );
        int displayCount = showingFutureDay
                ? (previewClasses.size() + (heroClass != null ? 1 : 0))
                : countNonAbsent(todayClasses);
        if (displayCount > 0) {
            medallion.setLabel(String.valueOf(displayCount),
                    showingFutureDay ? scheme.onTertiary : scheme.onPrimary, 15f);
        } else {
            medallion.setIcon(M3eIcons.get(ctx, M3eIcons.Icon.SUN, 20f,
                    showingFutureDay ? scheme.onTertiary : scheme.onPrimary), 0.50f);
        }
        topRow.addView(medallion, new LinearLayout.LayoutParams(medallionSize, medallionSize));
        inner.addView(topRow, M3eComponents.matchWrap());

        // Center content
        if (heroClass != null) {
            TextView courseTv = M3eTypography.text(
                    ctx,
                    !heroClass.courseName.isEmpty() ? heroClass.courseName : heroClass.courseCode,
                    M3eTypography.Role.HEADLINE_MEDIUM,
                    scheme.onPrimaryContainer
            );
            courseTv.setMaxLines(2);
            courseTv.setEllipsize(TextUtils.TruncateAt.END);
            inner.addView(courseTv, M3eComponents.marginLp(MATCH, WRAP, 0, M3eComponents.dp(ctx, 14), 0, 0));

            // Meta pills flow row: wraps cleanly so chips never clip at any width or font scale
            boolean vi = TdtuM3eStrings.isVietnamese();
            boolean showRoomHints = isRoomHintsEnabled();
            final int metaHSpacing = M3eComponents.dp(ctx, 6);
            final int metaVSpacing = M3eComponents.dp(ctx, 6);
            ViewGroup metaRow = new ViewGroup(ctx) {
                @Override
                protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
                    int maxW = MeasureSpec.getSize(widthMeasureSpec);
                    boolean bounded = MeasureSpec.getMode(widthMeasureSpec) != MeasureSpec.UNSPECIFIED;
                    int padL = getPaddingLeft();
                    int padR = getPaddingRight();
                    int padT = getPaddingTop();
                    int padB = getPaddingBottom();
                    int availW = bounded ? Math.max(0, maxW - padL - padR) : Integer.MAX_VALUE;
                    int x = 0;
                    int y = 0;
                    int rowH = 0;
                    int usedW = 0;
                    int childHSpec = MeasureSpec.makeMeasureSpec(0, MeasureSpec.UNSPECIFIED);
                    for (int i = 0; i < getChildCount(); i++) {
                        View child = getChildAt(i);
                        if (child.getVisibility() == GONE) {
                            continue;
                        }
                        int childWSpec = bounded
                                ? MeasureSpec.makeMeasureSpec(availW, MeasureSpec.AT_MOST)
                                : MeasureSpec.makeMeasureSpec(0, MeasureSpec.UNSPECIFIED);
                        child.measure(childWSpec, childHSpec);
                        int cw = child.getMeasuredWidth();
                        int ch = child.getMeasuredHeight();
                        if (x > 0 && x + metaHSpacing + cw > availW) {
                            y += rowH + metaVSpacing;
                            x = 0;
                            rowH = 0;
                        }
                        if (x > 0) {
                            x += metaHSpacing;
                        }
                        x += cw;
                        rowH = Math.max(rowH, ch);
                        usedW = Math.max(usedW, x);
                    }
                    int totalH = padT + padB + (getChildCount() > 0 ? y + rowH : 0);
                    int totalW = bounded ? maxW : (usedW + padL + padR);
                    setMeasuredDimension(
                            resolveSize(totalW, widthMeasureSpec),
                            resolveSize(totalH, heightMeasureSpec));
                }

                @Override
                protected void onLayout(boolean changed, int l, int t, int r, int b) {
                    int availW = Math.max(0, (r - l) - getPaddingLeft() - getPaddingRight());
                    int x = 0;
                    int y = 0;
                    int rowH = 0;
                    for (int i = 0; i < getChildCount(); i++) {
                        View child = getChildAt(i);
                        if (child.getVisibility() == GONE) {
                            continue;
                        }
                        int cw = child.getMeasuredWidth();
                        int ch = child.getMeasuredHeight();
                        if (x > 0 && x + metaHSpacing + cw > availW) {
                            y += rowH + metaVSpacing;
                            x = 0;
                            rowH = 0;
                        }
                        if (x > 0) {
                            x += metaHSpacing;
                        }
                        int cl = getPaddingLeft() + x;
                        int ct = getPaddingTop() + y;
                        child.layout(cl, ct, cl + cw, ct + ch);
                        x += cw;
                        rowH = Math.max(rowH, ch);
                    }
                }
            };
            int[] heroShiftRange = TdtuScheduleAnalytics.shiftRangeForClass(heroClass);
            if (heroShiftRange != null) {
                String shiftLabel = TdtuScheduleAnalytics.formatShiftLabel(
                        heroShiftRange[0], heroShiftRange[1], vi);
                if (!shiftLabel.isEmpty()) {
                    metaRow.addView(buildTextPill(
                            shiftLabel, scheme.primary, scheme.onPrimary, true),
                            new ViewGroup.LayoutParams(WRAP, WRAP));
                }
            }
            String timeStr = formatTimeRange(heroClass);
            if (!timeStr.isEmpty()) {
                View timePill = buildIconPill(
                        M3eIcons.Icon.CLOCK, timeStr,
                        M3eColorScheme.withAlpha(scheme.surfaceContainerLowest, 220),
                        scheme.onSurface, true
                );
                metaRow.addView(timePill, new ViewGroup.LayoutParams(WRAP, WRAP));
            }
            if (!heroClass.room.isEmpty()) {
                String roomLabel = heroClass.room;
                if (showRoomHints) {
                    TdtuScheduleAnalytics.RoomInfo info = TdtuScheduleAnalytics.parseRoomInfo(heroClass.room);
                    if (info != null) {
                        String hint = info.label(vi);
                        String roomLower = heroClass.room.toLowerCase(Locale.ROOT);
                        if (!hint.isEmpty()
                                && !(info.online && roomLower.contains("online"))
                                && !roomLower.equals(hint.toLowerCase(Locale.ROOT))) {
                            roomLabel = heroClass.room + " \u00B7 " + hint;
                        }
                    }
                }
                View chip = buildIconPill(
                        M3eIcons.Icon.ROOM, roomLabel,
                        M3eColorScheme.withAlpha(scheme.surfaceContainerLowest, 220),
                        scheme.onSurface, true
                );
                metaRow.addView(chip, new ViewGroup.LayoutParams(WRAP, WRAP));
            }
            if (showingFutureDay && futureDateIso != null) {
                TextView nextLbl = M3eTypography.text(
                        ctx, TdtuM3eStrings.get("today_next_day_title"),
                        M3eTypography.Role.LABEL_MEDIUM,
                        M3eColorScheme.withAlpha(scheme.onPrimaryContainer, 200)
                );
                nextLbl.setPadding(M3eComponents.dp(ctx, 2), 0, 0, 0);
                inner.addView(nextLbl, M3eComponents.marginLp(MATCH, WRAP, 0, M3eComponents.dp(ctx, 8), 0, 0));
            }
            inner.addView(metaRow, M3eComponents.marginLp(MATCH, WRAP, 0, M3eComponents.dp(ctx, 10), 0, 0));

            // Wavy live progress bar when a class is in session!
            if (isLiveNow) {
                M3eComponents.WavyProgressView wave = new M3eComponents.WavyProgressView(
                        ctx, M3eComponents.WavyProgressView.Mode.LINEAR);
                wave.setIndicatorColor(scheme.primary);
                wave.setTrackColor(M3eColorScheme.withAlpha(scheme.onPrimaryContainer, 55));
                wave.setThicknessDp(4.5f);
                wave.setAmplitudeDp(3.2f);
                wave.setWavelengthDp(26f);
                wave.setProgress(activeState.progress);
                inner.addView(wave, M3eComponents.marginLp(
                        MATCH, M3eComponents.dp(ctx, 18), 0, M3eComponents.dp(ctx, 14), 0, 0));
            }

            // Compact preview of up to 2 remaining classes
            int maxPreview = Math.min(2, previewClasses.size());
            if (maxPreview > 0) {
                LinearLayout prevCol = M3eComponents.col(ctx);
                for (int i = 0; i < maxPreview; i++) {
                    TdtuM3eModels.ScheduleClassItem pc = previewClasses.get(i);
                    LinearLayout pRow = M3eComponents.hRow(ctx);
                    pRow.setPadding(
                            M3eComponents.dp(ctx, 12), M3eComponents.dp(ctx, 8),
                            M3eComponents.dp(ctx, 12), M3eComponents.dp(ctx, 8)
                    );
                    pRow.setBackground(M3eShapes.roundedRect(
                            ctx, M3eColorScheme.withAlpha(scheme.surfaceContainerLowest, 140), 14f));
                    int[] pcShiftRange = TdtuScheduleAnalytics.shiftRangeForClass(pc);
                    if (pcShiftRange != null) {
                        String pcShiftCompact = TdtuScheduleAnalytics.formatShiftCompact(
                                pcShiftRange[0], pcShiftRange[1], vi);
                        if (!pcShiftCompact.isEmpty()) {
                            TextView pShift = M3eTypography.tabularText(
                                    ctx, pcShiftCompact, M3eTypography.Role.LABEL_SMALL, scheme.onSecondaryContainer);
                            pShift.setPadding(
                                    M3eComponents.dp(ctx, 6), M3eComponents.dp(ctx, 2),
                                    M3eComponents.dp(ctx, 6), M3eComponents.dp(ctx, 2)
                            );
                            pShift.setBackground(M3eShapes.pill(scheme.secondaryContainer));
                            pShift.setSingleLine(true);
                            pRow.addView(pShift, M3eComponents.marginLp(WRAP, WRAP, 0, 0, M3eComponents.dp(ctx, 6), 0));
                        }
                    }
                    TextView pTime = M3eTypography.tabularText(
                            ctx, pc.startTime, M3eTypography.Role.LABEL_MEDIUM, scheme.primary);
                    pRow.addView(pTime, M3eComponents.marginLp(WRAP, WRAP, 0, 0, M3eComponents.dp(ctx, 10), 0));
                    TextView pName = M3eTypography.text(
                            ctx, pc.courseName, M3eTypography.Role.BODY_MEDIUM, scheme.onSurface);
                    pName.setSingleLine(true);
                    pName.setEllipsize(TextUtils.TruncateAt.END);
                    pRow.addView(pName, new LinearLayout.LayoutParams(0, WRAP, 1f));
                    if (!pc.room.isEmpty()) {
                        TextView pRoom = M3eTypography.tabularText(
                                ctx, pc.room, M3eTypography.Role.LABEL_SMALL,
                                M3eColorScheme.withAlpha(scheme.onSurface, 190));
                        pRow.addView(pRoom, M3eComponents.marginLp(WRAP, WRAP, M3eComponents.dp(ctx, 8), 0, 0, 0));
                    }
                    prevCol.addView(pRow, M3eComponents.marginLp(MATCH, WRAP, 0, i == 0 ? 0 : M3eComponents.dp(ctx, 6), 0, 0));
                }
                inner.addView(prevCol, M3eComponents.marginLp(MATCH, WRAP, 0, M3eComponents.dp(ctx, 14), 0, 0));
            }
        } else {
            TextView emptyTitle = M3eTypography.text(
                    ctx,
                    todayClasses.isEmpty()
                            ? TdtuM3eStrings.get("today_hero_free")
                            : TdtuM3eStrings.get("today_hero_done"),
                    M3eTypography.Role.HEADLINE_MEDIUM,
                    scheme.onPrimaryContainer
            );
            inner.addView(emptyTitle, M3eComponents.marginLp(MATCH, WRAP, 0, M3eComponents.dp(ctx, 14), 0, 0));
            TextView emptySub = M3eTypography.text(
                    ctx,
                    todayClasses.isEmpty()
                            ? TdtuM3eStrings.get("today_hero_free_sub")
                            : TdtuM3eStrings.get("today_hero_done_sub"),
                    M3eTypography.Role.BODY_MEDIUM,
                    M3eColorScheme.withAlpha(scheme.onPrimaryContainer, 210)
            );
            inner.addView(emptySub, M3eComponents.marginLp(MATCH, WRAP, 0, M3eComponents.dp(ctx, 6), 0, 0));
        }

        // Bottom SplitButton ("Xem TKB | v")
        final M3eComponents.SplitButton splitBtn = new M3eComponents.SplitButton(
                ctx,
                scheme,
                M3eComponents.SplitButton.Variant.PRIMARY,
                TdtuM3eStrings.get("nav_schedule"),
                M3eIcons.Icon.CALENDAR
        );
        splitBtn.setOnPrimaryClick(v -> {
            if (host != null) {
                host.scheduleSubView(0);
            }
        });
        splitBtn.setOnMenuClick(v -> {
            if (activeSheetDialog != null && activeSheetDialog.isShowing()) {
                return;
            }
            splitBtn.setMenuExpanded(true, true);
            List<M3eComponents.SheetOption> opts = new ArrayList<>();
            opts.add(new M3eComponents.SheetOption("day", TdtuM3eStrings.get("schedule_view_agenda"), null, null, M3eIcons.Icon.LIST));
            opts.add(new M3eComponents.SheetOption("week", TdtuM3eStrings.get("schedule_view_grid"), null, null, M3eIcons.Icon.GRID));
            opts.add(new M3eComponents.SheetOption("exams", TdtuM3eStrings.get("nav_exams"), null, null, M3eIcons.Icon.EXAM));
            opts.add(new M3eComponents.SheetOption("refresh", TdtuM3eStrings.get("fab_refresh"), null, null, M3eIcons.Icon.REFRESH));
            android.app.Dialog dlg = M3eComponents.showM3eOptionSheet(
                    ctx, scheme, TdtuM3eStrings.get("schedule_title"), opts, "day",
                    picked -> {
                        if ("day".equals(picked.value) && host != null) {
                            host.scheduleSubView(0);
                        } else if ("week".equals(picked.value) && host != null) {
                            host.scheduleSubView(1);
                        } else if ("exams".equals(picked.value) && host != null) {
                            host.scheduleSubView(2);
                        } else if ("refresh".equals(picked.value)) {
                            loadData(true);
                        }
                    }
            );
            if (dlg != null) {
                activeSheetDialog = dlg;
                dlg.setOnDismissListener(d -> {
                    if (activeSheetDialog == dlg) {
                        activeSheetDialog = null;
                    }
                    splitBtn.setMenuExpanded(false, true);
                });
            } else {
                splitBtn.setMenuExpanded(false, false);
            }
        });
        inner.addView(splitBtn, M3eComponents.marginLp(WRAP, WRAP, 0, M3eComponents.dp(ctx, M3eComponents.isCompactLandscape(ctx) ? 10 : 18), 0, 0));

        outer.addView(inner, new FrameLayout.LayoutParams(MATCH, WRAP));
        return outer;
    }

    // -------------------------------------------------------------------------
    // Asymmetric 58% / 42% Bento Row: Exam Countdown & DRL Score Medallion
    // -------------------------------------------------------------------------

    private View buildAsymmetricBentoRow() {
        final int gapPx = M3eComponents.dp(ctx, 6);
        LinearLayout row = new LinearLayout(ctx) {
            @Override
            protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
                int totalW = MeasureSpec.getSize(widthMeasureSpec);
                int availW = Math.max(0, totalW - getPaddingLeft() - getPaddingRight() - gapPx * 2);
                int leftW = Math.round(availW * 0.58f);
                int rightW = Math.max(0, availW - leftW);
                View left = getChildAt(0);
                View right = getChildAt(1);
                if (left == null || right == null) {
                    super.onMeasure(widthMeasureSpec, heightMeasureSpec);
                    return;
                }
                int unspecH = MeasureSpec.makeMeasureSpec(0, MeasureSpec.UNSPECIFIED);
                left.measure(MeasureSpec.makeMeasureSpec(leftW, MeasureSpec.EXACTLY), unspecH);
                right.measure(MeasureSpec.makeMeasureSpec(rightW, MeasureSpec.EXACTLY), unspecH);
                int maxH = Math.max(left.getMeasuredHeight(), right.getMeasuredHeight());
                int exactH = MeasureSpec.makeMeasureSpec(maxH, MeasureSpec.EXACTLY);
                left.measure(MeasureSpec.makeMeasureSpec(leftW, MeasureSpec.EXACTLY), exactH);
                right.measure(MeasureSpec.makeMeasureSpec(rightW, MeasureSpec.EXACTLY), exactH);
                setMeasuredDimension(
                        resolveSize(totalW, widthMeasureSpec),
                        resolveSize(maxH + getPaddingTop() + getPaddingBottom(), heightMeasureSpec)
                );
            }
        };
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setBaselineAligned(false);
        row.setGravity(Gravity.TOP);

        View examCard = buildExamBentoCard();
        LinearLayout.LayoutParams leftLp = new LinearLayout.LayoutParams(0, WRAP, 0.58f);
        leftLp.rightMargin = gapPx;
        row.addView(examCard, leftLp);

        View drlCard = buildDrlBentoCard();
        LinearLayout.LayoutParams rightLp = new LinearLayout.LayoutParams(0, WRAP, 0.42f);
        rightLp.leftMargin = gapPx;
        row.addView(drlCard, rightLp);

        return row;
    }

    private View buildExamBentoCard() {
        boolean land = M3eComponents.isCompactLandscape(ctx);
        LinearLayout card = M3eComponents.col(ctx);
        int pad = M3eComponents.dp(ctx, land ? 12 : 18);
        card.setPadding(pad, pad, pad, pad);
        card.setMinimumHeight(M3eComponents.dp(ctx, land ? 140 : 168));
        card.setClickable(true);
        card.setFocusable(true);
        card.setBackground(new RippleDrawable(
                ColorStateList.valueOf(M3eColorScheme.withAlpha(scheme.onTertiaryContainer, 30)),
                M3eShapes.roundedRect(ctx, scheme.tertiaryContainer, 28f),
                M3eShapes.roundedRect(ctx, Color.WHITE, 28f)
        ));
        M3eMotion.attachSpringPress(card, 0.96f);
        card.setOnClickListener(v -> {
            if (host != null) {
                host.scheduleSubView(2);
            }
        });

        TdtuM3eModels.ExamItem nextExam = findNextUpcomingExam();

        LinearLayout topRow = M3eComponents.hRow(ctx);
        topRow.setGravity(Gravity.CENTER_VERTICAL);
        TextView cardTitle = M3eTypography.text(
                ctx, TdtuM3eStrings.get("exams_title"), M3eTypography.Role.TITLE_SMALL, scheme.onTertiaryContainer);
        topRow.addView(cardTitle, new LinearLayout.LayoutParams(0, WRAP, 1f));

        // COOKIE_7 countdown badge
        M3eShapes.ExpressiveShapeView badge = new M3eShapes.ExpressiveShapeView(
                ctx, M3eShapes.ShapeType.COOKIE_7, scheme.tertiary);
        if (nextExam != null) {
            badge.setLabel(nextExam.daysFromToday <= 0 ? "0" : String.valueOf(nextExam.daysFromToday),
                    scheme.onTertiary, 17f);
        } else {
            badge.setIcon(M3eIcons.get(ctx, M3eIcons.Icon.EXAM, 20f, scheme.onTertiary), 0.48f);
        }
        topRow.addView(badge, new LinearLayout.LayoutParams(M3eComponents.dp(ctx, 48), M3eComponents.dp(ctx, 48)));
        card.addView(topRow, M3eComponents.matchWrap());

        if (loadingExams && exams.isEmpty()) {
            TextView loadTv = M3eTypography.text(
                    ctx, TdtuM3eStrings.get("loading"), M3eTypography.Role.BODY_MEDIUM,
                    M3eColorScheme.withAlpha(scheme.onTertiaryContainer, 190));
            card.addView(loadTv, M3eComponents.marginLp(MATCH, WRAP, 0, M3eComponents.dp(ctx, 18), 0, 0));
        } else if (examsError != null && exams.isEmpty()) {
            TextView errTv = M3eTypography.text(
                    ctx, examsError, M3eTypography.Role.BODY_SMALL, scheme.onTertiaryContainer);
            errTv.setMaxLines(2);
            errTv.setEllipsize(TextUtils.TruncateAt.END);
            card.addView(errTv, M3eComponents.marginLp(MATCH, WRAP, 0, M3eComponents.dp(ctx, 10), 0, 0));
            TextView retryBtn = buildInlinePillButton(
                    TdtuM3eStrings.get("retry"), scheme.tertiary, scheme.onTertiary, v -> loadData(true));
            card.addView(retryBtn, M3eComponents.marginLp(WRAP, WRAP, 0, M3eComponents.dp(ctx, 10), 0, 0));
        } else if (nextExam != null) {
            String countdown = nextExam.daysFromToday == 0
                    ? TdtuM3eStrings.get("exams_countdown_today")
                    : (nextExam.daysFromToday == 1
                        ? TdtuM3eStrings.get("exams_countdown_tomorrow")
                        : TdtuM3eStrings.format("exams_countdown_in_days", nextExam.daysFromToday));
            TextView cdTv = M3eTypography.tabularText(
                    ctx, countdown, M3eTypography.Role.LABEL_LARGE, scheme.tertiary);
            card.addView(cdTv, M3eComponents.marginLp(MATCH, WRAP, 0, M3eComponents.dp(ctx, 8), 0, 0));

            TextView nameTv = M3eTypography.text(
                    ctx, nextExam.courseName, M3eTypography.Role.TITLE_SMALL, scheme.onTertiaryContainer);
            nameTv.setMaxLines(2);
            nameTv.setEllipsize(TextUtils.TruncateAt.END);
            card.addView(nameTv, M3eComponents.marginLp(MATCH, WRAP, 0, M3eComponents.dp(ctx, 4), 0, 0));

            String meta = nextExam.dateStr;
            if (!nextExam.room.isEmpty()) {
                meta = meta.isEmpty() ? nextExam.room : meta + " · " + nextExam.room;
            }
            if (!meta.isEmpty()) {
                TextView metaTv = M3eTypography.tabularText(
                        ctx, meta, M3eTypography.Role.LABEL_SMALL,
                        M3eColorScheme.withAlpha(scheme.onTertiaryContainer, 200));
                metaTv.setSingleLine(true);
                metaTv.setEllipsize(TextUtils.TruncateAt.END);
                card.addView(metaTv, M3eComponents.marginLp(MATCH, WRAP, 0, M3eComponents.dp(ctx, 8), 0, 0));
            }
        } else {
            TextView emptyTv = M3eTypography.text(
                    ctx, TdtuM3eStrings.get("exams_empty"), M3eTypography.Role.BODY_MEDIUM,
                    M3eColorScheme.withAlpha(scheme.onTertiaryContainer, 200));
            emptyTv.setMaxLines(3);
            card.addView(emptyTv, M3eComponents.marginLp(MATCH, WRAP, 0, M3eComponents.dp(ctx, 16), 0, 0));
        }

        return card;
    }

    private View buildDrlBentoCard() {
        boolean land = M3eComponents.isCompactLandscape(ctx);
        LinearLayout card = M3eComponents.col(ctx);
        card.setGravity(Gravity.CENTER_HORIZONTAL);
        int pad = M3eComponents.dp(ctx, land ? 10 : 16);
        card.setPadding(pad, pad, pad, pad);
        card.setMinimumHeight(M3eComponents.dp(ctx, land ? 140 : 168));
        card.setClickable(true);
        card.setFocusable(true);
        card.setBackground(new RippleDrawable(
                ColorStateList.valueOf(M3eColorScheme.withAlpha(scheme.onSecondaryContainer, 30)),
                M3eShapes.roundedRect(ctx, scheme.secondaryContainer, 28f),
                M3eShapes.roundedRect(ctx, Color.WHITE, 28f)
        ));
        M3eMotion.attachSpringPress(card, 0.96f);
        card.setOnClickListener(v -> {
            if (host != null) {
                host.openDrl();
            }
        });

        String drlTitle = TdtuM3eStrings.get("drl_term_points");
        if (drlTitle.isEmpty()) {
            drlTitle = TdtuM3eStrings.get("drl_title");
        }
        TextView cardTitle = M3eTypography.text(
                ctx,
                drlTitle,
                M3eTypography.Role.TITLE_SMALL,
                scheme.onSecondaryContainer
        );
        cardTitle.setGravity(Gravity.CENTER);
        cardTitle.setMaxLines(2);
        cardTitle.setEllipsize(TextUtils.TruncateAt.END);
        card.addView(cardTitle, M3eComponents.matchWrap());

        if (drlError != null && drlBundle == null && !loadingDrl) {
            TextView errTv = M3eTypography.text(
                    ctx, drlError, M3eTypography.Role.BODY_SMALL, scheme.onSecondaryContainer);
            errTv.setGravity(Gravity.CENTER);
            errTv.setMaxLines(2);
            errTv.setEllipsize(TextUtils.TruncateAt.END);
            card.addView(errTv, M3eComponents.marginLp(MATCH, WRAP, 0, M3eComponents.dp(ctx, 14), 0, 0));
            TextView retryBtn = buildInlinePillButton(
                    TdtuM3eStrings.get("retry"), scheme.secondary, scheme.onSecondary, v -> loadData(true));
            card.addView(retryBtn, M3eComponents.marginLp(WRAP, WRAP, 0, M3eComponents.dp(ctx, 10), 0, 0));
            return card;
        }

        // Circular WavyProgressView ring wrapping CLOVER_4 shape displaying score
        FrameLayout ringWrap = new FrameLayout(ctx);
        int ringSize = M3eComponents.dp(ctx, land ? 64 : 78);

        double score = drlBundle != null ? drlBundle.totalScore : 0;
        float frac = (float) Math.max(0.0, Math.min(1.0, score / 100.0));

        M3eComponents.WavyProgressView ring = new M3eComponents.WavyProgressView(
                ctx, M3eComponents.WavyProgressView.Mode.CIRCULAR);
        ring.setIndicatorColor(scheme.secondary);
        ring.setTrackColor(M3eColorScheme.withAlpha(scheme.onSecondaryContainer, 50));
        ring.setThicknessDp(land ? 3.5f : 4.5f);
        ring.setAmplitudeDp(land ? 1.6f : 2.0f);
        ring.setWavelengthDp(18f);
        ring.setProgress(drlBundle != null ? frac : 0f);
        ring.setIndeterminate(loadingDrl && drlBundle == null);
        ringWrap.addView(ring, new FrameLayout.LayoutParams(ringSize, ringSize));

        int shapeSize = M3eComponents.dp(ctx, land ? 46 : 56);
        M3eShapes.ExpressiveShapeView clover = new M3eShapes.ExpressiveShapeView(
                ctx, M3eShapes.ShapeType.CLOVER_4, scheme.secondary);
        String scoreText = drlBundle != null ? String.valueOf((int) Math.round(score)) : "\u2014";
        clover.setLabel(scoreText, scheme.onSecondary, land ? 15f : 18f);
        FrameLayout.LayoutParams cLp = new FrameLayout.LayoutParams(shapeSize, shapeSize);
        cLp.gravity = Gravity.CENTER;
        ringWrap.addView(clover, cLp);

        card.addView(ringWrap, M3eComponents.marginLp(ringSize, ringSize, 0, M3eComponents.dp(ctx, 10), 0, 0));

        String ratingText = resolveDrlRatingDisplay(drlBundle);
        TextView ratingTv = M3eTypography.text(
                ctx, ratingText, M3eTypography.Role.LABEL_MEDIUM, scheme.onSecondaryContainer);
        ratingTv.setMaxLines(2);
        ratingTv.setEllipsize(TextUtils.TruncateAt.END);
        ratingTv.setGravity(Gravity.CENTER);
        card.addView(ratingTv, M3eComponents.marginLp(MATCH, WRAP, 0, M3eComponents.dp(ctx, 8), 0, 0));

        return card;
    }

    private String resolveDrlRatingDisplay(TdtuM3eModels.DrlBundle b) {
        boolean vi = TdtuM3eStrings.isVietnamese();
        if (b == null) {
            return loadingDrl ? TdtuM3eStrings.get("loading") : TdtuM3eStrings.get("unknown");
        }
        String localized = TdtuM3eModels.localizeDrlRating(b.rating, b.totalScore, vi);
        return !localized.isEmpty() ? localized : TdtuM3eStrings.get("unknown");
    }

    private TdtuM3eModels.ExamItem findNextUpcomingExam() {
        int nowMinutes = TdtuM3eModels.currentMinutesOfDayVietnam();
        TdtuM3eModels.ExamItem best = null;
        for (TdtuM3eModels.ExamItem e : exams) {
            if (e == null || e.daysFromToday == Integer.MIN_VALUE || e.daysFromToday < 0) {
                continue;
            }
            if (e.daysFromToday == 0 && M3eExamGridRenderer.isPastExamToday(e, nowMinutes)) {
                continue;
            }
            if (best == null || e.daysFromToday < best.daysFromToday) {
                best = e;
            }
        }
        return best;
    }

    // -------------------------------------------------------------------------
    // Sculpted Expressive Action Rail (Horizontal — NO uniform 3x2 box grid!)
    // -------------------------------------------------------------------------

    private static final class QuickAccessSpec {
        final String id;
        final M3eShapes.ShapeType shape;
        final M3eIcons.Icon icon;
        final String label;
        final int fill;
        final int fg;
        final View.OnClickListener onClick;

        QuickAccessSpec(
                String id,
                M3eShapes.ShapeType shape,
                M3eIcons.Icon icon,
                String label,
                int fill,
                int fg,
                View.OnClickListener onClick
        ) {
            this.id = id;
            this.shape = shape;
            this.icon = icon;
            this.label = label;
            this.fill = fill;
            this.fg = fg;
            this.onClick = onClick;
        }
    }

    private QuickAccessSpec resolveQuickAccessSpec(String id) {
        boolean vi = TdtuM3eStrings.isVietnamese();
        if ("id_pass".equals(id)) {
            return new QuickAccessSpec(id, M3eShapes.ShapeType.COOKIE_4, M3eIcons.Icon.BARCODE,
                    vi ? "Thẻ SV" : "ID Pass",
                    scheme.primaryContainer, scheme.onPrimaryContainer,
                    v -> { if (host != null) host.openStudentIdPass(); });
        } else if ("scan_qr".equals(id)) {
            return new QuickAccessSpec(id, M3eShapes.ShapeType.COOKIE_7, M3eIcons.Icon.QR,
                    vi ? "Quét QR" : "Scan QR",
                    scheme.tertiaryContainer, scheme.onTertiaryContainer,
                    v -> { if (host != null) host.openQrScanner(); });
        } else if ("tuition".equals(id)) {
            return new QuickAccessSpec(id, M3eShapes.ShapeType.ARCH, M3eIcons.Icon.WALLET,
                    TdtuM3eStrings.get("tuition_title"),
                    scheme.secondaryContainer, scheme.onSecondaryContainer,
                    v -> { if (host != null) host.openTuition(); });
        } else if ("drl".equals(id)) {
            return new QuickAccessSpec(id, M3eShapes.ShapeType.GEM, M3eIcons.Icon.TROPHY,
                    vi ? "Điểm RL" : "DRL",
                    scheme.tertiaryContainer, scheme.onTertiaryContainer,
                    v -> { if (host != null) host.openDrl(); });
        } else if ("exams".equals(id)) {
            return new QuickAccessSpec(id, M3eShapes.ShapeType.SUNNY, M3eIcons.Icon.EXAM,
                    TdtuM3eStrings.get("nav_exams"),
                    scheme.primaryContainer, scheme.onPrimaryContainer,
                    v -> { if (host != null) host.scheduleSubView(2); });
        } else if ("schedule_grid".equals(id)) {
            return new QuickAccessSpec(id, M3eShapes.ShapeType.COOKIE_9, M3eIcons.Icon.GRID,
                    TdtuM3eStrings.get("schedule_view_grid_plain"),
                    scheme.secondaryContainer, scheme.onSecondaryContainer,
                    v -> { if (host != null) host.scheduleSubView(1); });
        } else if ("elearning".equals(id)) {
            String title = TdtuM3eStrings.get("campus_tile_moodle");
            return new QuickAccessSpec(id, M3eShapes.ShapeType.SLANTED, M3eIcons.Icon.BOOK,
                    title,
                    scheme.secondaryContainer, scheme.onSecondaryContainer,
                    v -> { if (host != null) host.openSkillsLms(); });
        } else if ("profile".equals(id)) {
            return new QuickAccessSpec(id, M3eShapes.ShapeType.OVAL, M3eIcons.Icon.PERSON,
                    vi ? "Hồ sơ" : "Profile",
                    scheme.tertiaryContainer, scheme.onTertiaryContainer,
                    v -> { if (host != null) host.openFullProfile(); });
        } else if ("handbook".equals(id)) {
            return new QuickAccessSpec(id, M3eShapes.ShapeType.COOKIE_7, M3eIcons.Icon.DOCUMENT,
                    vi ? "Sổ tay" : "Handbook",
                    scheme.tertiaryContainer, scheme.onTertiaryContainer,
                    v -> { if (host != null) host.openHandbook(); });
        } else if ("notices".equals(id)) {
            return new QuickAccessSpec(id, M3eShapes.ShapeType.SOFT_BURST, M3eIcons.Icon.BELL,
                    TdtuM3eStrings.get("nav_notices"),
                    scheme.primaryContainer, scheme.onPrimaryContainer,
                    v -> { if (host != null) host.openNoticesTab(0); });
        } else if ("patches".equals(id)) {
            return new QuickAccessSpec(id, M3eShapes.ShapeType.SQUIRCLE, M3eIcons.Icon.TUNE,
                    vi ? "Tùy biến" : "Patches",
                    scheme.surfaceContainerHigh, scheme.onSurface,
                    v -> { if (host != null) host.openPatchesSheet(); });
        } else if ("classic".equals(id)) {
            return new QuickAccessSpec(id, M3eShapes.ShapeType.CLOVER_4, M3eIcons.Icon.CLASSIC_APP,
                    vi ? "Bản cũ" : "Classic",
                    scheme.surfaceContainerHigh, scheme.onSurface,
                    v -> { if (host != null) host.openClassicFlutter(); });
        }
        return null;
    }

    private View buildQuickEditPillButton() {
        int minTouch = M3eComponents.dp(ctx, 48);
        FrameLayout wrap = new FrameLayout(ctx);
        wrap.setMinimumWidth(minTouch);
        wrap.setMinimumHeight(minTouch);
        wrap.setClickable(true);
        wrap.setFocusable(true);
        wrap.setContentDescription(TdtuM3eStrings.get("today_quick_edit_title"));

        LinearLayout pill = M3eComponents.hRow(ctx);
        pill.setGravity(Gravity.CENTER_VERTICAL);
        pill.setPadding(
                M3eComponents.dp(ctx, 12), M3eComponents.dp(ctx, 7),
                M3eComponents.dp(ctx, 14), M3eComponents.dp(ctx, 7)
        );
        pill.setDuplicateParentStateEnabled(true);
        pill.setBackground(new RippleDrawable(
                ColorStateList.valueOf(M3eColorScheme.withAlpha(scheme.onSecondaryContainer, 34)),
                M3eShapes.pill(scheme.secondaryContainer),
                M3eShapes.pill(Color.WHITE)
        ));

        ImageView icon = new ImageView(ctx);
        icon.setImageDrawable(M3eIcons.get(ctx, M3eIcons.Icon.TUNE, 15f, scheme.onSecondaryContainer));
        pill.addView(icon, M3eComponents.marginLp(
                M3eComponents.dp(ctx, 15), M3eComponents.dp(ctx, 15), 0, 0, M3eComponents.dp(ctx, 6), 0));

        TextView tv = M3eTypography.text(
                ctx, TdtuM3eStrings.get("today_quick_edit"),
                M3eTypography.Role.LABEL_MEDIUM, scheme.onSecondaryContainer
        );
        tv.setSingleLine(true);
        pill.addView(tv, M3eComponents.wrapWrap());

        FrameLayout.LayoutParams pillLp = new FrameLayout.LayoutParams(WRAP, WRAP);
        pillLp.gravity = Gravity.CENTER_VERTICAL | Gravity.END;
        wrap.addView(pill, pillLp);

        M3eMotion.attachSpringPress(wrap, 0.93f);
        wrap.setOnClickListener(v -> showQuickAccessEditorSheet());
        return wrap;
    }

    private void rebuildQuickAccessRail() {
        if (quickAccessRailContainer == null) {
            return;
        }
        quickAccessRailContainer.removeAllViews();
        quickAccessRailContainer.addView(
                buildExpressiveActionRail(TdtuM3eSession.isLoggedIn()),
                new FrameLayout.LayoutParams(MATCH, WRAP)
        );
    }

    private void persistQuickAccess(List<String> enabledIds) {
        String serialized = TdtuPreferences.serializeQuickAccessIds(enabledIds);
        TdtuPreferences.M3E_QUICK_ACCESS.set(ctx, serialized);
        TdtuPreferences.syncToRuntimeConfig();
        rebuildQuickAccessRail();
    }

    private void showQuickAccessEditorSheet() {
        if (ctx == null || (activeSheetDialog != null && activeSheetDialog.isShowing())) {
            return;
        }
        if (ctx instanceof Activity) {
            Activity act = (Activity) ctx;
            if (act.isFinishing() || act.isDestroyed()) {
                return;
            }
        }

        final Dialog dialog = new Dialog(ctx, android.R.style.Theme_DeviceDefault_NoActionBar);
        activeSheetDialog = dialog;
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setCanceledOnTouchOutside(true);

        LinearLayout root = M3eComponents.col(ctx);
        root.setBackground(M3eShapes.asymmetricRect(ctx, scheme.surfaceContainerLow, 28f, 28f, 0f, 0f));
        int hPad = M3eComponents.dp(ctx, 14);
        root.setPadding(hPad, M3eComponents.dp(ctx, 10), hPad, M3eComponents.dp(ctx, 18));
        root.addView(M3eComponents.createDragHandle(ctx, scheme));

        TextView titleView = M3eTypography.text(
                ctx, TdtuM3eStrings.get("today_quick_edit_title"),
                M3eTypography.Role.TITLE_LARGE, scheme.onSurface
        );
        titleView.setPadding(M3eComponents.dp(ctx, 6), M3eComponents.dp(ctx, 10), M3eComponents.dp(ctx, 6), 0);
        root.addView(titleView, M3eComponents.matchWrap());

        TextView hintView = M3eTypography.text(
                ctx, TdtuM3eStrings.get("today_quick_edit_hint"),
                M3eTypography.Role.BODY_SMALL, scheme.onSurfaceVariant
        );
        hintView.setPadding(M3eComponents.dp(ctx, 6), M3eComponents.dp(ctx, 4), M3eComponents.dp(ctx, 6), M3eComponents.dp(ctx, 12));
        root.addView(hintView, M3eComponents.matchWrap());

        final float scrollFraction = M3eComponents.isCompactLandscape(ctx) ? 0.42f : 0.52f;
        final M3eComponents.MaxHeightScrollView scroll = new M3eComponents.MaxHeightScrollView(ctx, scrollFraction);
        scroll.setVerticalScrollBarEnabled(false);
        scroll.setVerticalFadingEdgeEnabled(true);
        scroll.setFadingEdgeLength(M3eComponents.dp(ctx, 24));
        final LinearLayout listHost = M3eComponents.col(ctx);
        scroll.addView(listHost, M3eComponents.matchWrap());
        root.addView(scroll, new LinearLayout.LayoutParams(MATCH, 0, 1f));

        final List<String> enabledIds = new ArrayList<>(
                TdtuPreferences.parseQuickAccessIds(TdtuRuntimeConfig.m3eQuickAccess));
        final Runnable[] rebuildRef = new Runnable[1];
        final Runnable[] pendingRebuildRef = new Runnable[1];
        final Runnable scheduleSheetRebuild = () -> {
            if (pendingRebuildRef[0] != null) {
                listHost.removeCallbacks(pendingRebuildRef[0]);
            }
            if (!M3eMotion.areAnimationsEnabled()) {
                if (rebuildRef[0] != null) {
                    rebuildRef[0].run();
                }
                return;
            }
            pendingRebuildRef[0] = () -> {
                pendingRebuildRef[0] = null;
                if (dialog.isShowing() && rebuildRef[0] != null) {
                    rebuildRef[0].run();
                }
            };
            listHost.postDelayed(pendingRebuildRef[0], 190L);
        };

        rebuildRef[0] = () -> {
            if (pendingRebuildRef[0] != null) {
                listHost.removeCallbacks(pendingRebuildRef[0]);
                pendingRebuildRef[0] = null;
            }
            final int savedScrollY = scroll.getScrollY();
            listHost.removeAllViews();

            List<String> orderedIds = new ArrayList<>(enabledIds);
            for (String catalogId : TdtuPreferences.QUICK_ACCESS_CATALOG) {
                if (!orderedIds.contains(catalogId)) {
                    orderedIds.add(catalogId);
                }
            }

            M3eComponents.SegmentedListContainer list = new M3eComponents.SegmentedListContainer(ctx, scheme);
            final int touchSz = M3eComponents.dp(ctx, 48);
            final int shapeSz = M3eComponents.dp(ctx, 36);

            for (int i = 0; i < orderedIds.size(); i++) {
                final String id = orderedIds.get(i);
                final QuickAccessSpec spec = resolveQuickAccessSpec(id);
                if (spec == null) {
                    continue;
                }
                final int enabledIdx = enabledIds.indexOf(id);
                final boolean isEnabled = enabledIdx >= 0;

                LinearLayout row = M3eComponents.hRow(ctx);
                row.setGravity(Gravity.CENTER_VERTICAL);
                row.setMinimumHeight(M3eComponents.dp(ctx, 56));
                row.setPadding(
                        M3eComponents.dp(ctx, 12), M3eComponents.dp(ctx, 6),
                        M3eComponents.dp(ctx, 8), M3eComponents.dp(ctx, 6)
                );

                M3eShapes.ExpressiveShapeView shapeIcon = new M3eShapes.ExpressiveShapeView(
                        ctx, spec.shape, isEnabled ? spec.fill : scheme.surfaceContainerHighest);
                shapeIcon.setIcon(M3eIcons.get(
                        ctx, spec.icon, 16f, isEnabled ? spec.fg : scheme.onSurfaceVariant), 0.46f);
                shapeIcon.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
                row.addView(shapeIcon, M3eComponents.marginLp(
                        shapeSz, shapeSz, 0, 0, M3eComponents.dp(ctx, 10), 0));

                TextView labelTv = M3eTypography.text(
                        ctx, spec.label, M3eTypography.Role.TITLE_SMALL,
                        isEnabled ? scheme.onSurface : scheme.onSurfaceVariant
                );
                labelTv.setMaxLines(2);
                labelTv.setEllipsize(TextUtils.TruncateAt.END);
                row.addView(labelTv, new LinearLayout.LayoutParams(0, WRAP, 1f));

                if (isEnabled) {
                    boolean canMoveUp = enabledIdx > 0;
                    boolean canMoveDown = enabledIdx < enabledIds.size() - 1;

                    FrameLayout upBtn = buildReorderButton(
                            touchSz, true, canMoveUp,
                            v -> {
                                int cur = enabledIds.indexOf(id);
                                if (cur > 0) {
                                    String prev = enabledIds.get(cur - 1);
                                    enabledIds.set(cur - 1, id);
                                    enabledIds.set(cur, prev);
                                    persistQuickAccess(enabledIds);
                                    rebuildRef[0].run();
                                }
                            }
                    );
                    row.addView(upBtn, new LinearLayout.LayoutParams(touchSz, touchSz));

                    FrameLayout downBtn = buildReorderButton(
                            touchSz, false, canMoveDown,
                            v -> {
                                int cur = enabledIds.indexOf(id);
                                if (cur >= 0 && cur < enabledIds.size() - 1) {
                                    String next = enabledIds.get(cur + 1);
                                    enabledIds.set(cur + 1, id);
                                    enabledIds.set(cur, next);
                                    persistQuickAccess(enabledIds);
                                    rebuildRef[0].run();
                                }
                            }
                    );
                    row.addView(downBtn, new LinearLayout.LayoutParams(touchSz, touchSz));
                }

                M3eComponents.ExpressiveSwitch sw = new M3eComponents.ExpressiveSwitch(ctx, scheme);
                sw.setChecked(isEnabled, false);
                sw.setContentDescription(spec.label);
                sw.setOnCheckedChangeListener((toggle, checked) -> {
                    if (!checked) {
                        if (enabledIds.size() <= 1 && enabledIds.contains(id)) {
                            toggle.setChecked(true, true);
                            if (host != null) {
                                host.showToast(TdtuM3eStrings.get("today_quick_min_one"));
                            }
                            return;
                        }
                        enabledIds.remove(id);
                    } else if (!enabledIds.contains(id)) {
                        enabledIds.add(id);
                    }
                    persistQuickAccess(enabledIds);
                    scheduleSheetRebuild.run();
                });
                row.addView(sw, M3eComponents.marginLp(WRAP, WRAP, M3eComponents.dp(ctx, 2), 0, 0, 0));

                list.addRow(row, null);
            }
            listHost.addView(list, M3eComponents.matchWrap());
            if (savedScrollY > 0) {
                scroll.post(() -> scroll.scrollTo(0, savedScrollY));
            }
        };

        rebuildRef[0].run();

        int footerBtnH = M3eComponents.dp(ctx, 48);
        int footerPadH = M3eComponents.dp(ctx, 16);
        LinearLayout footer = M3eComponents.hRow(ctx);
        footer.setGravity(Gravity.CENTER_VERTICAL);
        TextView resetBtn = M3eScreenKit.createPillButton(
                ctx, TdtuM3eStrings.get("today_quick_reset"),
                scheme.secondaryContainer, scheme.onSecondaryContainer,
                v -> {
                    enabledIds.clear();
                    enabledIds.addAll(TdtuPreferences.DEFAULT_QUICK_ACCESS_IDS);
                    persistQuickAccess(enabledIds);
                    rebuildRef[0].run();
                }
        );
        resetBtn.setSingleLine(true);
        resetBtn.setPadding(footerPadH, 0, footerPadH, 0);
        resetBtn.setGravity(Gravity.CENTER);
        footer.addView(resetBtn, new LinearLayout.LayoutParams(0, footerBtnH, 1f));
        footer.addView(M3eComponents.hSpacer(ctx, 10));
        TextView doneBtn = M3eScreenKit.createPillButton(
                ctx, TdtuM3eStrings.get("today_quick_done"),
                scheme.primary, scheme.onPrimary,
                v -> dialog.dismiss()
        );
        doneBtn.setSingleLine(true);
        doneBtn.setPadding(footerPadH, 0, footerPadH, 0);
        doneBtn.setGravity(Gravity.CENTER);
        footer.addView(doneBtn, new LinearLayout.LayoutParams(0, footerBtnH, 1f));
        root.addView(footer, M3eComponents.marginLp(MATCH, footerBtnH, 0, M3eComponents.dp(ctx, 14), 0, 0));

        dialog.setOnDismissListener(d -> {
            if (activeSheetDialog == dialog) {
                activeSheetDialog = null;
            }
            if (pendingRebuildRef[0] != null) {
                listHost.removeCallbacks(pendingRebuildRef[0]);
                pendingRebuildRef[0] = null;
            }
        });

        dialog.setContentView(root);
        M3eComponents.configureSheetWindow(
                dialog, ctx, root, M3eComponents.dp(ctx, 18), scheme.scrim, !scheme.isDark);
        if (ctx instanceof Activity) {
            TdtuM3eHost.trackDialog((Activity) ctx, dialog);
        }
        dialog.show();
    }

    private FrameLayout buildReorderButton(
            int touchSz,
            boolean moveUp,
            boolean enabled,
            View.OnClickListener onClick
    ) {
        FrameLayout btn = new FrameLayout(ctx);
        btn.setMinimumWidth(touchSz);
        btn.setMinimumHeight(touchSz);
        btn.setEnabled(enabled);
        btn.setClickable(enabled);
        btn.setFocusable(enabled);
        btn.setAlpha(enabled ? 1f : 0.32f);
        if (enabled) {
            btn.setBackground(new RippleDrawable(
                    ColorStateList.valueOf(M3eColorScheme.withAlpha(scheme.onSurface, 28)),
                    null,
                    M3eShapes.pill(Color.WHITE)
            ));
            btn.setOnClickListener(onClick);
            M3eMotion.attachSpringPress(btn, 0.88f);
        }
        btn.setContentDescription(TdtuM3eStrings.isVietnamese()
                ? (moveUp ? "Di chuyển lên" : "Di chuyển xuống")
                : (moveUp ? "Move up" : "Move down"));
        ImageView iv = new ImageView(ctx);
        iv.setImageDrawable(M3eIcons.get(ctx, M3eIcons.Icon.CHEVRON_DOWN, 18f, scheme.onSurface));
        if (moveUp) {
            iv.setRotation(180f);
        }
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                M3eComponents.dp(ctx, 18), M3eComponents.dp(ctx, 18));
        lp.gravity = Gravity.CENTER;
        btn.addView(iv, lp);
        return btn;
    }

    private View buildExpressiveActionRail(boolean loggedIn) {
        HorizontalScrollView hsv = new HorizontalScrollView(ctx);
        hsv.setHorizontalScrollBarEnabled(false);
        hsv.setClipToPadding(false);

        LinearLayout row = M3eComponents.hRow(ctx);
        row.setGravity(Gravity.TOP);
        row.setPadding(M3eComponents.dp(ctx, 2), M3eComponents.dp(ctx, 2), M3eComponents.dp(ctx, 2), M3eComponents.dp(ctx, 4));

        if (loggedIn) {
            List<String> enabledIds = TdtuPreferences.parseQuickAccessIds(TdtuRuntimeConfig.m3eQuickAccess);
            View.OnLongClickListener openEditor = v -> {
                showQuickAccessEditorSheet();
                return true;
            };
            for (String id : enabledIds) {
                QuickAccessSpec spec = resolveQuickAccessSpec(id);
                if (spec != null) {
                    addRailItem(row, spec.shape, spec.icon, spec.label,
                            spec.fill, spec.fg, spec.onClick, openEditor);
                }
            }
        } else {
            addRailItem(row, M3eShapes.ShapeType.SUNNY, M3eIcons.Icon.DOCUMENT,
                    TdtuM3eStrings.isVietnamese() ? "Sổ tay" : "Handbook",
                    scheme.secondaryContainer, scheme.onSecondaryContainer,
                    v -> { if (host != null) host.openHandbook(); },
                    null);
            addRailItem(row, M3eShapes.ShapeType.CLOVER_4, M3eIcons.Icon.CLASSIC_APP,
                    TdtuM3eStrings.isVietnamese() ? "Bản cũ" : "Classic",
                    scheme.tertiaryContainer, scheme.onTertiaryContainer,
                    v -> { if (host != null) host.openClassicFlutter(); },
                    null);
        }

        hsv.addView(row, new ViewGroup.LayoutParams(WRAP, WRAP));
        return hsv;
    }

    private void addRailItem(
            LinearLayout parent,
            M3eShapes.ShapeType shape,
            M3eIcons.Icon icon,
            String label,
            int fill,
            int fg,
            View.OnClickListener onClick,
            View.OnLongClickListener onLongClick
    ) {
        int tileWidth = M3eComponents.dp(ctx, 82);
        LinearLayout item = M3eComponents.col(ctx);
        item.setGravity(Gravity.CENTER_HORIZONTAL);
        item.setMinimumWidth(M3eComponents.dp(ctx, 74));
        item.setPadding(M3eComponents.dp(ctx, 4), M3eComponents.dp(ctx, 4), M3eComponents.dp(ctx, 4), M3eComponents.dp(ctx, 4));
        item.setClickable(true);
        item.setFocusable(true);
        M3eMotion.attachSpringPress(item, 0.90f);
        item.setOnClickListener(onClick);
        if (onLongClick != null) {
            item.setOnLongClickListener(onLongClick);
        }

        int size = M3eComponents.dp(ctx, 60);
        M3eShapes.ExpressiveShapeView sv = new M3eShapes.ExpressiveShapeView(ctx, shape, fill);
        sv.setIcon(M3eIcons.get(ctx, icon, 24f, fg), 0.44f);
        item.addView(sv, new LinearLayout.LayoutParams(size, size));

        TextView tv = M3eTypography.text(ctx, label, M3eTypography.Role.LABEL_MEDIUM, scheme.onSurface);
        tv.setGravity(Gravity.CENTER);
        tv.setMaxLines(2);
        tv.setEllipsize(TextUtils.TruncateAt.END);
        item.addView(tv, M3eComponents.marginLp(
                M3eComponents.dp(ctx, 74), WRAP, 0, M3eComponents.dp(ctx, 7), 0, 0));

        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(tileWidth, WRAP);
        lp.rightMargin = M3eComponents.dp(ctx, 8);
        parent.addView(item, lp);
    }

    // -------------------------------------------------------------------------
    // Segmented Important Notices Stack (top 4)
    // -------------------------------------------------------------------------

    private View buildNoticesStackSection() {
        LinearLayout section = M3eComponents.col(ctx);

        LinearLayout header = M3eComponents.hRow(ctx);
        header.setGravity(Gravity.CENTER_VERTICAL);
        TextView title = M3eTypography.text(
                ctx, TdtuM3eStrings.get("notices_tab_important"), M3eTypography.Role.TITLE_MEDIUM, scheme.onSurface);
        header.addView(title, M3eComponents.marginLp(0, WRAP, M3eComponents.dp(ctx, 4), 0, 0, 0));
        ((LinearLayout.LayoutParams) title.getLayoutParams()).weight = 1f;

        TextView seeAll = M3eTypography.text(
                ctx, TdtuM3eStrings.get("view_all"), M3eTypography.Role.LABEL_LARGE, scheme.primary);
        seeAll.setMinimumHeight(M3eComponents.dp(ctx, 48));
        seeAll.setGravity(Gravity.CENTER_VERTICAL);
        seeAll.setPadding(M3eComponents.dp(ctx, 10), 0, M3eComponents.dp(ctx, 6), 0);
        seeAll.setClickable(true);
        seeAll.setFocusable(true);
        seeAll.setOnClickListener(v -> {
            if (host != null) {
                host.openNoticesTab(0);
            }
        });
        header.addView(seeAll, M3eComponents.wrapWrap());
        section.addView(header, M3eComponents.matchWrap());

        M3eComponents.SegmentedListContainer list = new M3eComponents.SegmentedListContainer(ctx, scheme);

        if (loadingNotices && importantNotices.isEmpty()) {
            LinearLayout loadRow = M3eComponents.hRow(ctx);
            loadRow.setPadding(M3eComponents.dp(ctx, 16), M3eComponents.dp(ctx, 18), M3eComponents.dp(ctx, 16), M3eComponents.dp(ctx, 18));
            M3eComponents.MorphingLoadingView loader = new M3eComponents.MorphingLoadingView(ctx);
            loader.applyScheme(scheme);
            loadRow.addView(loader, new LinearLayout.LayoutParams(M3eComponents.dp(ctx, 28), M3eComponents.dp(ctx, 28)));
            TextView tv = M3eTypography.text(ctx, TdtuM3eStrings.get("loading"), M3eTypography.Role.BODY_MEDIUM, scheme.onSurfaceVariant);
            loadRow.addView(tv, M3eComponents.marginLp(WRAP, WRAP, M3eComponents.dp(ctx, 12), 0, 0, 0));
            list.addRow(loadRow, null);
        } else if (noticesError != null && importantNotices.isEmpty()) {
            LinearLayout errRow = M3eComponents.hRow(ctx);
            errRow.setGravity(Gravity.CENTER_VERTICAL);
            errRow.setPadding(M3eComponents.dp(ctx, 18), M3eComponents.dp(ctx, 14), M3eComponents.dp(ctx, 14), M3eComponents.dp(ctx, 14));
            TextView tv = M3eTypography.text(
                    ctx, noticesError, M3eTypography.Role.BODY_MEDIUM, scheme.onSurfaceVariant);
            tv.setMaxLines(2);
            tv.setEllipsize(TextUtils.TruncateAt.END);
            errRow.addView(tv, new LinearLayout.LayoutParams(0, WRAP, 1f));
            TextView retryBtn = buildInlinePillButton(
                    TdtuM3eStrings.get("retry"), scheme.primaryContainer, scheme.onPrimaryContainer,
                    v -> loadData(true));
            errRow.addView(retryBtn, M3eComponents.marginLp(WRAP, WRAP, M3eComponents.dp(ctx, 10), 0, 0, 0));
            list.addRow(errRow, null);
        } else if (importantNotices.isEmpty()) {
            LinearLayout emptyRow = M3eComponents.hRow(ctx);
            emptyRow.setPadding(M3eComponents.dp(ctx, 18), M3eComponents.dp(ctx, 18), M3eComponents.dp(ctx, 18), M3eComponents.dp(ctx, 18));
            TextView tv = M3eTypography.text(
                    ctx, TdtuM3eStrings.get("notices_empty_important"),
                    M3eTypography.Role.BODY_MEDIUM, scheme.onSurfaceVariant);
            emptyRow.addView(tv);
            list.addRow(emptyRow, null);
        } else {
            int count = Math.min(4, importantNotices.size());
            for (int i = 0; i < count; i++) {
                TdtuM3eModels.NoticeItem n = importantNotices.get(i);
                LinearLayout row = M3eComponents.hRow(ctx);
                row.setPadding(
                        M3eComponents.dp(ctx, 16), M3eComponents.dp(ctx, 14),
                        M3eComponents.dp(ctx, 14), M3eComponents.dp(ctx, 14)
                );
                row.setMinimumHeight(M3eComponents.dp(ctx, 64));

                LinearLayout col = M3eComponents.col(ctx);
                TextView nt = M3eTypography.text(ctx, n.title, M3eTypography.Role.TITLE_SMALL, scheme.onSurface);
                nt.setMaxLines(2);
                nt.setEllipsize(TextUtils.TruncateAt.END);
                col.addView(nt);

                LinearLayout meta = M3eComponents.hRow(ctx);
                if (!n.dateStr.isEmpty()) {
                    TextView dTv = M3eTypography.tabularText(
                            ctx, n.dateStr, M3eTypography.Role.LABEL_SMALL, scheme.primary);
                    meta.addView(dTv, M3eComponents.marginLp(WRAP, WRAP, 0, 0, M3eComponents.dp(ctx, 8), 0));
                }
                if (!n.department.isEmpty()) {
                    TextView depTv = M3eTypography.text(
                            ctx, n.department, M3eTypography.Role.LABEL_SMALL, scheme.onSurfaceVariant);
                    depTv.setSingleLine(true);
                    depTv.setEllipsize(TextUtils.TruncateAt.END);
                    meta.addView(depTv);
                }
                col.addView(meta, M3eComponents.marginLp(MATCH, WRAP, 0, M3eComponents.dp(ctx, 5), 0, 0));

                row.addView(col, new LinearLayout.LayoutParams(0, WRAP, 1f));

                ImageView chev = new ImageView(ctx);
                chev.setImageDrawable(M3eIcons.get(ctx, M3eIcons.Icon.CHEVRON_RIGHT, 18f, scheme.onSurfaceVariant));
                row.addView(chev, M3eComponents.marginLp(
                        M3eComponents.dp(ctx, 18), M3eComponents.dp(ctx, 18), M3eComponents.dp(ctx, 10), 0, 0, 0));

                list.addRow(row, v -> {
                    if (host != null) {
                        host.openNoticeItem(n);
                    }
                });
            }
        }

        section.addView(list, M3eComponents.matchWrap());
        return section;
    }

    // -------------------------------------------------------------------------
    // Editorial News Carousel (public TDTU news, gated by m3eShowNews)
    // -------------------------------------------------------------------------

    private View buildNewsCarouselSection() {
        LinearLayout section = M3eComponents.col(ctx);

        LinearLayout header = M3eComponents.hRow(ctx);
        header.setGravity(Gravity.CENTER_VERTICAL);
        TextView title = M3eTypography.text(
                ctx, TdtuM3eStrings.get("news_title"), M3eTypography.Role.TITLE_MEDIUM, scheme.onSurface);
        header.addView(title, M3eComponents.marginLp(0, WRAP, M3eComponents.dp(ctx, 4), 0, 0, 0));
        ((LinearLayout.LayoutParams) title.getLayoutParams()).weight = 1f;

        TextView seeAll = M3eTypography.text(
                ctx, TdtuM3eStrings.get("view_all"), M3eTypography.Role.LABEL_LARGE, scheme.primary);
        seeAll.setMinimumHeight(M3eComponents.dp(ctx, 48));
        seeAll.setGravity(Gravity.CENTER_VERTICAL);
        seeAll.setPadding(M3eComponents.dp(ctx, 10), 0, M3eComponents.dp(ctx, 6), 0);
        seeAll.setClickable(true);
        seeAll.setFocusable(true);
        M3eMotion.attachSpringPress(seeAll, 0.94f);
        seeAll.setOnClickListener(v -> {
            if (host != null) {
                host.openNoticesTab(3);
            }
        });
        header.addView(seeAll, M3eComponents.wrapWrap());
        section.addView(header, M3eComponents.matchWrap());

        int strokeColor = M3eColorScheme.withAlpha(scheme.outlineVariant, 90);

        if (loadingNews && newsItems.isEmpty()) {
            LinearLayout loadCard = M3eComponents.hRow(ctx);
            loadCard.setGravity(Gravity.CENTER_VERTICAL);
            loadCard.setPadding(
                    M3eComponents.dp(ctx, 16), M3eComponents.dp(ctx, 18),
                    M3eComponents.dp(ctx, 16), M3eComponents.dp(ctx, 18));
            loadCard.setBackground(M3eShapes.roundedRectWithStroke(
                    ctx, scheme.surfaceContainerLow, 22f, strokeColor, 0.75f));
            M3eComponents.MorphingLoadingView loader = new M3eComponents.MorphingLoadingView(ctx);
            loader.applyScheme(scheme);
            loadCard.addView(loader, new LinearLayout.LayoutParams(
                    M3eComponents.dp(ctx, 28), M3eComponents.dp(ctx, 28)));
            TextView tv = M3eTypography.text(
                    ctx, TdtuM3eStrings.get("loading"), M3eTypography.Role.BODY_MEDIUM, scheme.onSurfaceVariant);
            loadCard.addView(tv, M3eComponents.marginLp(WRAP, WRAP, M3eComponents.dp(ctx, 12), 0, 0, 0));
            section.addView(loadCard, M3eComponents.matchWrap());
            return section;
        }

        if (newsError != null && newsItems.isEmpty()) {
            LinearLayout errCard = M3eComponents.hRow(ctx);
            errCard.setGravity(Gravity.CENTER_VERTICAL);
            errCard.setPadding(
                    M3eComponents.dp(ctx, 18), M3eComponents.dp(ctx, 14),
                    M3eComponents.dp(ctx, 14), M3eComponents.dp(ctx, 14));
            errCard.setBackground(M3eShapes.roundedRectWithStroke(
                    ctx, scheme.surfaceContainerLow, 22f, strokeColor, 0.75f));
            TextView tv = M3eTypography.text(
                    ctx, newsError, M3eTypography.Role.BODY_MEDIUM, scheme.onSurfaceVariant);
            tv.setMaxLines(2);
            tv.setEllipsize(TextUtils.TruncateAt.END);
            errCard.addView(tv, new LinearLayout.LayoutParams(0, WRAP, 1f));
            TextView retryBtn = buildInlinePillButton(
                    TdtuM3eStrings.get("retry"),
                    scheme.primaryContainer,
                    scheme.onPrimaryContainer,
                    v -> {
                        loadNews(true);
                        render();
                    });
            errCard.addView(retryBtn, M3eComponents.marginLp(WRAP, WRAP, M3eComponents.dp(ctx, 10), 0, 0, 0));
            section.addView(errCard, M3eComponents.matchWrap());
            return section;
        }

        if (newsItems.isEmpty()) {
            LinearLayout emptyCard = M3eComponents.hRow(ctx);
            emptyCard.setPadding(
                    M3eComponents.dp(ctx, 18), M3eComponents.dp(ctx, 18),
                    M3eComponents.dp(ctx, 18), M3eComponents.dp(ctx, 18));
            emptyCard.setBackground(M3eShapes.roundedRectWithStroke(
                    ctx, scheme.surfaceContainerLow, 22f, strokeColor, 0.75f));
            TextView tv = M3eTypography.text(
                    ctx, TdtuM3eStrings.get("news_empty"),
                    M3eTypography.Role.BODY_MEDIUM, scheme.onSurfaceVariant);
            emptyCard.addView(tv);
            section.addView(emptyCard, M3eComponents.matchWrap());
            return section;
        }

        HorizontalScrollView hsv = new HorizontalScrollView(ctx);
        hsv.setHorizontalScrollBarEnabled(false);
        hsv.setClipToPadding(false);

        LinearLayout row = M3eComponents.hRow(ctx);
        row.setGravity(Gravity.TOP);
        row.setPadding(
                M3eComponents.dp(ctx, 2), M3eComponents.dp(ctx, 2),
                M3eComponents.dp(ctx, 2), M3eComponents.dp(ctx, 4));

        int cardW = M3eComponents.dp(ctx, 236);
        int imgH = M3eComponents.dp(ctx, 128);
        int bodyPad = M3eComponents.dp(ctx, 12);
        int cardGap = M3eComponents.dp(ctx, 12);
        int rippleColor = M3eColorScheme.withAlpha(scheme.onSurface, 28);
        M3eImageLoader imageLoader = M3eImageLoader.getInstance(ctx);

        for (int i = 0; i < newsItems.size(); i++) {
            final TdtuM3eModels.NewsItem item = newsItems.get(i);
            if (item == null) {
                continue;
            }
            LinearLayout card = M3eComponents.col(ctx);
            card.setClickable(true);
            card.setFocusable(true);
            card.setBackground(M3eShapes.roundedRectWithStroke(
                    ctx, scheme.surfaceContainerLow, 22f, strokeColor, 0.75f));
            card.setForeground(new RippleDrawable(
                    ColorStateList.valueOf(rippleColor),
                    null,
                    M3eShapes.roundedRect(ctx, Color.WHITE, 22f)
            ));
            M3eShapes.clipToRoundedRect(card, 22f);

            ImageView cover = new ImageView(ctx);
            cover.setScaleType(ImageView.ScaleType.CENTER_CROP);
            cover.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            cover.setBackgroundColor(scheme.surfaceContainerHighest);
            card.addView(cover, new LinearLayout.LayoutParams(MATCH, imgH));
            imageLoader.loadInto(cover, item.imageUrl, cardW, imgH, scheme.surfaceContainerHighest);

            LinearLayout body = M3eComponents.col(ctx);
            body.setPadding(bodyPad, bodyPad, bodyPad, bodyPad);
            body.setMinimumHeight(M3eComponents.dp(ctx, 74));

            if (!TextUtils.isEmpty(item.dateStr)) {
                TextView dateTv = M3eTypography.tabularText(
                        ctx, item.dateStr, M3eTypography.Role.LABEL_SMALL, scheme.primary);
                dateTv.setSingleLine(true);
                dateTv.setEllipsize(TextUtils.TruncateAt.END);
                body.addView(dateTv, M3eComponents.marginLp(MATCH, WRAP, 0, 0, 0, M3eComponents.dp(ctx, 4)));
            }

            TextView headlineTv = M3eTypography.text(
                    ctx, item.title, M3eTypography.Role.TITLE_SMALL, scheme.onSurface);
            headlineTv.setMaxLines(2);
            headlineTv.setEllipsize(TextUtils.TruncateAt.END);
            body.addView(headlineTv, M3eComponents.matchWrap());

            card.addView(body, M3eComponents.matchWrap());

            String desc = !TextUtils.isEmpty(item.dateStr)
                    ? (item.title + ", " + item.dateStr)
                    : item.title;
            card.setContentDescription(desc);

            M3eMotion.attachSpringPress(card, 0.96f);
            card.setOnClickListener(v -> {
                if (host != null) {
                    host.openNewsItem(item);
                }
            });

            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(cardW, WRAP);
            if (i < newsItems.size() - 1) {
                lp.rightMargin = cardGap;
            }
            row.addView(card, lp);
        }

        hsv.addView(row, new ViewGroup.LayoutParams(WRAP, WRAP));
        section.addView(hsv, M3eComponents.matchWrap());
        return section;
    }

    // -------------------------------------------------------------------------
    // Small reusable builders
    // -------------------------------------------------------------------------

    private View buildTextPill(String text, int fill, int fg, boolean tabular) {
        TextView tv = tabular
                ? M3eTypography.tabularText(ctx, text, M3eTypography.Role.LABEL_MEDIUM, fg)
                : M3eTypography.text(ctx, text, M3eTypography.Role.LABEL_MEDIUM, fg);
        tv.setSingleLine(true);
        tv.setEllipsize(TextUtils.TruncateAt.END);
        tv.setPadding(
                M3eComponents.dp(ctx, 9), M3eComponents.dp(ctx, 6),
                M3eComponents.dp(ctx, 9), M3eComponents.dp(ctx, 6)
        );
        tv.setBackground(M3eShapes.pill(fill));
        return tv;
    }

    private View buildIconPill(M3eIcons.Icon icon, String text, int fill, int fg, boolean tabular) {
        LinearLayout pill = M3eComponents.hRow(ctx);
        pill.setPadding(
                M3eComponents.dp(ctx, 8), M3eComponents.dp(ctx, 6),
                M3eComponents.dp(ctx, 10), M3eComponents.dp(ctx, 6)
        );
        pill.setBackground(M3eShapes.pill(fill));
        ImageView iv = new ImageView(ctx);
        iv.setImageDrawable(M3eIcons.get(ctx, icon, 15f, fg));
        pill.addView(iv, M3eComponents.marginLp(
                M3eComponents.dp(ctx, 15), M3eComponents.dp(ctx, 15), 0, 0, M3eComponents.dp(ctx, 5), 0));
        TextView tv = tabular
                ? M3eTypography.tabularText(ctx, text, M3eTypography.Role.LABEL_MEDIUM, fg)
                : M3eTypography.text(ctx, text, M3eTypography.Role.LABEL_MEDIUM, fg);
        tv.setSingleLine(true);
        tv.setEllipsize(TextUtils.TruncateAt.END);
        pill.addView(tv);
        return pill;
    }

    private boolean isRoomHintsEnabled() {
        try {
            if (ctx != null) {
                SharedPreferences prefs = ctx.getSharedPreferences(
                        TdtuPreferences.PREFERENCES_NAME, Context.MODE_PRIVATE);
                if (prefs.contains(TdtuPreferences.M3E_SCHEDULE_ROOM_HINTS.key())) {
                    return prefs.getBoolean(
                            TdtuPreferences.M3E_SCHEDULE_ROOM_HINTS.key(),
                            TdtuRuntimeConfig.m3eScheduleRoomHints
                    );
                }
            }
        } catch (Throwable ignored) {
        }
        return TdtuRuntimeConfig.m3eScheduleRoomHints;
    }

    private TextView buildInlinePillButton(String text, int fill, int fg, View.OnClickListener onClick) {
        return M3eScreenKit.createPillButton(ctx, text, fill, fg, onClick);
    }

    private static String formatTimeRange(TdtuM3eModels.ScheduleClassItem c) {
        if (!c.startTime.isEmpty() && !c.endTime.isEmpty()) {
            return c.startTime + " – " + c.endTime;
        }
        return !c.startTime.isEmpty() ? c.startTime : c.endTime;
    }

    private static boolean hasClassEnded(TdtuM3eModels.ScheduleClassItem item, int nowMinutesOfDay) {
        if (item == null) {
            return false;
        }
        int endMin = M3eExamGridRenderer.parseMinutesOfDay(item.endTime);
        return M3eExamGridRenderer.isPastExamEnd(endMin, nowMinutesOfDay);
    }

    private static int countNonAbsent(List<TdtuM3eModels.ScheduleClassItem> items) {
        if (items == null) {
            return 0;
        }
        int c = 0;
        for (TdtuM3eModels.ScheduleClassItem item : items) {
            if (item != null && !"absent".equalsIgnoreCase(item.status)) {
                c++;
            }
        }
        return c;
    }
}
