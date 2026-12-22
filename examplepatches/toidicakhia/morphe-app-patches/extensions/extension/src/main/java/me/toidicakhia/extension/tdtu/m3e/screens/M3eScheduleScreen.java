package me.toidicakhia.extension.tdtu.m3e.screens;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ValueAnimator;
import android.app.Dialog;
import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Outline;
import android.graphics.Paint;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.MotionEvent;
import android.view.VelocityTracker;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.view.ViewOutlineProvider;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;

import me.toidicakhia.extension.tdtu.TdtuPreferences;
import me.toidicakhia.extension.tdtu.TdtuRuntimeConfig;
import me.toidicakhia.extension.tdtu.TdtuTodayScheduleEngine;
import me.toidicakhia.extension.tdtu.m3e.M3eBackdropBlurView;
import me.toidicakhia.extension.tdtu.m3e.M3eBlur;
import me.toidicakhia.extension.tdtu.m3e.M3eColorScheme;
import me.toidicakhia.extension.tdtu.m3e.M3eComponents;
import me.toidicakhia.extension.tdtu.m3e.M3eIcons;
import me.toidicakhia.extension.tdtu.m3e.M3eMotion;
import me.toidicakhia.extension.tdtu.m3e.M3eShapes;
import me.toidicakhia.extension.tdtu.m3e.M3eTypography;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eApiClient;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eModels;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eSession;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eStrings;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuScheduleAnalytics;

/**
 * Material 3 Expressive Timetable &amp; Exam Schedule screen.
 * Splits top-level domain into {@code Lịch học} and {@code Lịch thi}, each supporting
 * synchronized Agenda and Grid views plus an edge-to-edge Fullscreen Grid overlay.
 */
public final class M3eScheduleScreen implements M3eScreen {

    public static final int MODE_AGENDA = 0;
    public static final int MODE_GRID = 1;
    public static final int MODE_EXAMS = 2;

    public interface FullScreenChromeListener {
        void onFullScreenChanged(boolean fullScreen);
    }

    private static final int SECTION_TIMETABLE = 0;
    private static final int SECTION_EXAMS = 1;

    private static final int VIEW_MODE_AGENDA = 0;
    private static final int VIEW_MODE_GRID = 1;

    private static final int EXAM_SCOPE_DAY = 0;
    private static final int EXAM_SCOPE_WEEK = 1;
    private static final int EXAM_SCOPE_ALL = 2;

    private static final int ANIM_NONE = 0;
    private static final int ANIM_SECTION_SWITCH = 1;
    private static final int ANIM_WEEK_NEXT = 2;
    private static final int ANIM_WEEK_PREV = 3;
    private static final int ANIM_STAGGER_AGENDA = 4;

    private static final String VIEW_AGENDA = "agenda";
    private static final String VIEW_GRID = "grid";
    private static final String TERM_AUTO_VALUE = "__auto__";
    private static final String EXAM_FILTER_ALL = "all";
    private static final Pattern COLOR_KEY_PATTERN = Pattern.compile("^[A-Za-z0-9._-]+$");

    private static final int MATCH = ViewGroup.LayoutParams.MATCH_PARENT;
    private static final int WRAP = ViewGroup.LayoutParams.WRAP_CONTENT;
    private static final int STAGGER_CAP = 6;
    private static final long STAGGER_STEP_MS = 28L;

    private final Context ctx;
    private M3eColorScheme scheme;
    private final HostActions host;
    private final TdtuM3eApiClient api;

    private FullScreenChromeListener fullScreenChromeListener;

    private FrameLayout rootFrame;
    private AgendaSwipeScrollView scrollView;
    private View topScrim;
    private LinearLayout rootCol;
    private LinearLayout headerWrap;
    private LinearLayout headerBtnRow;
    private FrameLayout searchBtn;
    private FrameLayout refreshBtn;
    private ImageView searchBtnIcon;
    private GradientDrawable searchBtnBg;
    private GradientDrawable searchBtnMask;
    private float searchBtnRadiusPx = -1f;
    private ValueAnimator searchBtnCornerAnim;
    private View searchIndicatorDot;
    private FrameLayout viewTogglePill;
    private FrameLayout viewToggleListCell;
    private FrameLayout viewToggleGridCell;
    private View viewToggleIndicator;
    private GradientDrawable viewToggleIndicatorBg;
    private ImageView viewToggleListIv;
    private ImageView viewToggleGridIv;
    private ValueAnimator viewToggleMorphAnim;
    private M3eComponents.WavyProgressView refreshBar;
    private LinearLayout domainTermRow;
    private LinearLayout compactTermSlot;
    private LinearLayout compactActionsSlot;
    private M3eComponents.ConnectedButtonGroup domainGroup;
    private boolean lastCompactLandscape = false;
    private Runnable pendingOrientationRunnable;
    private LinearLayout searchPanel;
    private M3eComponents.ExpressiveSearchBar searchBar;
    private LinearLayout filterChipsRow;
    private LinearLayout bodyCol;
    private LinearLayout weekBodySlot;
    private FrameLayout fullscreenOverlay;
    private M3eBackdropBlurView fullscreenToolbarBlur;
    private final Map<View, Integer> savedFullscreenA11y = new IdentityHashMap<>();
    private ScrollView activeFsScroll;
    private int fsScrollY = 0;
    private boolean examGridAnimateEntrance = true;
    private String lastLoadedExamTermId = null;
    private boolean pendingMajorSwitchToast = false;
    private boolean showingCachedTimetable = false;
    private boolean showingCachedExams = false;
    private String timetableStaleError = "";
    private String examsStaleError = "";
    private Dialog activeDialog;
    private Runnable pendingScrollRestore;
    private Runnable pendingFsScrollRestore;

    private int topInsetPx = 0;
    private int bottomClearancePx = 0;
    private int systemBottomInsetPx = 0;

    private int section = SECTION_TIMETABLE;
    private int viewMode = VIEW_MODE_AGENDA;
    private boolean agendaAllWeek = false;
    private int examAgendaScope = EXAM_SCOPE_WEEK;
    private boolean gridFullscreen = false;
    private boolean gridFitToViewport = false;

    private boolean hideAbsent = false;
    private boolean showRoomHints = false;
    private boolean conflictsOnly = false;
    private boolean searchExpanded = false;
    private String searchQuery = "";
    private String examKindFilter = EXAM_FILTER_ALL;
    private Map<String, String> subjectColorOverrides = new LinkedHashMap<>();

    private int selectedMajor = 0; // 0 = Both merged, 1 = CN1, 2 = CN2
    private boolean hasSecondMajorClasses = false;

    private TdtuM3eModels.TermData activeTerm;
    private boolean manualTermOverride = false;
    private List<TdtuM3eModels.TermData> terms = new ArrayList<>();
    private TdtuM3eModels.TimetableBundle bundle;
    private int activeWeekIndex = -1;
    private String selectedDateIso;

    private List<TdtuM3eModels.TermData> examTerms = new ArrayList<>();
    private TdtuM3eModels.TermData activeExamTerm;
    private boolean manualExamTermOverride = false;
    private List<TdtuM3eModels.ExamItem> exams = new ArrayList<>();
    private String examWeekMondayIso;
    private String examMinWeekMondayIso;
    private String examMaxWeekMondayIso;
    private String selectedExamDateIso;

    private boolean loadingTimetable = false;
    private String timetableError = null;
    private boolean loadingExams = false;
    private String examsError = null;
    private boolean examsLoadedOnce = false;
    private boolean triedTimetableForExams = false;
    private int ttGen = 0;
    private int examGen = 0;
    private int dataGeneration = 0;

    private String lastSelectedDayAnimKey = "";
    private boolean lastTimetableTodayJumpShown = false;
    private boolean lastExamJumpShown = false;
    private final List<ValueAnimator> activeCornerAnims = new ArrayList<>();

    private final M3eComponents.ExpressiveSearchBar.OnQueryChange searchQueryListener = query -> {
        String next = query != null ? query : "";
        if (next.equals(searchQuery)) {
            return;
        }
        searchQuery = next;
        syncSearchIndicatorDot();
        renderBody(ANIM_NONE);
        if (gridFullscreen) {
            renderFullscreenOverlay();
        }
    };

    public M3eScheduleScreen(Context ctx, M3eColorScheme scheme, HostActions host) {
        this.ctx = ctx;
        this.scheme = scheme != null
                ? scheme
                : M3eColorScheme.resolve(ctx, M3eColorScheme.SCHEME_TDTU_EXPRESSIVE, M3eColorScheme.MODE_DARK, true);
        this.host = host;
        this.api = TdtuM3eApiClient.getInstance(ctx);
        String todayIso = TdtuTodayScheduleEngine.todayIsoDateVietnam();
        this.selectedDateIso = todayIso;
        this.selectedExamDateIso = todayIso;
        reloadSchedulePrefs();
    }

    public void setFullScreenChromeListener(FullScreenChromeListener listener) {
        this.fullScreenChromeListener = listener;
    }

    public void setSystemBottomInsetPx(int px) {
        this.systemBottomInsetPx = Math.max(0, px);
        if (fullscreenOverlay != null) {
            applyFullscreenPadding();
        }
    }

    public boolean isGridFullscreen() {
        return gridFullscreen;
    }

    public void exitFullscreenIfActive() {
        if (gridFullscreen) {
            setGridFullscreen(false);
        }
    }

    public void onDefaultSemesterChanged() {
        manualTermOverride = false;
        manualExamTermOverride = false;
        activeTerm = null;
        activeExamTerm = null;
        bundle = null;
        activeWeekIndex = -1;
        timetableError = null;
        exams.clear();
        examWeekMondayIso = null;
        examMinWeekMondayIso = null;
        examMaxWeekMondayIso = null;
        String todayIso = TdtuTodayScheduleEngine.todayIsoDateVietnam();
        selectedDateIso = todayIso;
        selectedExamDateIso = todayIso;
        examsError = null;
        examKindFilter = EXAM_FILTER_ALL;
        fsScrollY = 0;
        lastLoadedExamTermId = null;
        examGridAnimateEntrance = true;
        if (TdtuM3eSession.isLoggedIn()) {
            loadTimetable(false);
            if (section == SECTION_EXAMS || examsLoadedOnce) {
                loadExams(false);
            }
        }
        if (rootFrame != null) {
            renderHeader();
            renderBody(ANIM_SECTION_SWITCH);
            if (gridFullscreen) {
                renderFullscreenOverlay();
            }
        }
    }

    public void setMode(int newMode) {
        int clamped = Math.max(MODE_AGENDA, Math.min(MODE_EXAMS, newMode));
        if (clamped == MODE_EXAMS) {
            if (gridFullscreen && section != SECTION_EXAMS) {
                exitFullscreenIfActive();
            }
            section = SECTION_EXAMS;
            fsScrollY = 0;
            examGridAnimateEntrance = true;
            if (TdtuM3eSession.isLoggedIn()) {
                if (!examsLoadedOnce) {
                    loadExams(false);
                }
                ensureTimetableForExams();
            }
        } else {
            if (gridFullscreen && section != SECTION_TIMETABLE) {
                exitFullscreenIfActive();
            }
            section = SECTION_TIMETABLE;
            viewMode = (clamped == MODE_GRID) ? VIEW_MODE_GRID : VIEW_MODE_AGENDA;
            persistScheduleView(viewMode == VIEW_MODE_GRID ? VIEW_GRID : VIEW_AGENDA);
        }
        if (domainGroup != null) {
            domainGroup.setSelectedIndex(section, true);
        }
        syncSearchIndicatorDot();
        renderHeaderTitle();
        renderFilterChips();
        renderBody(ANIM_SECTION_SWITCH);
        syncViewToggleVisuals(true);
    }

    @Override
    public View buildView() {
        rootFrame = new FrameLayout(ctx);
        rootFrame.setBackgroundColor(scheme.background);

        scrollView = new AgendaSwipeScrollView(ctx);
        scrollView.setVerticalScrollBarEnabled(false);
        scrollView.setClipToPadding(false);
        scrollView.setBackgroundColor(scheme.background);

        rootCol = M3eComponents.col(ctx);
        applyScrollPadding();

        headerWrap = M3eComponents.col(ctx);
        rootCol.addView(headerWrap, M3eComponents.matchWrap());

        refreshBar = new M3eComponents.WavyProgressView(ctx, M3eComponents.WavyProgressView.Mode.LINEAR);
        refreshBar.setIndeterminate(true);
        refreshBar.setThicknessDp(2.5f);
        refreshBar.setAmplitudeDp(1.5f);
        refreshBar.setWavelengthDp(22f);
        refreshBar.setIndicatorColor(scheme.primary);
        refreshBar.setTrackColor(M3eColorScheme.withAlpha(scheme.primary, 40));
        refreshBar.setVisibility(View.GONE);
        rootCol.addView(refreshBar, M3eComponents.marginLp(
                MATCH, M3eComponents.dp(ctx, 4), 0, M3eComponents.dp(ctx, 6), 0, 0));

        domainTermRow = M3eComponents.hRow(ctx);
        domainTermRow.setGravity(Gravity.CENTER_VERTICAL);
        domainGroup = new M3eComponents.ConnectedButtonGroup(ctx, scheme);
        bindDomainGroupItems();
        domainGroup.setSelectedIndex(section, false);
        domainGroup.setOnSelectedListener((index, label) -> {
            int nextSection = (index == SECTION_EXAMS) ? SECTION_EXAMS : SECTION_TIMETABLE;
            if (nextSection == section) {
                return;
            }
            section = nextSection;
            fsScrollY = 0;
            examGridAnimateEntrance = (section == SECTION_EXAMS);
            lastSelectedDayAnimKey = "";
            if (section == SECTION_EXAMS && TdtuM3eSession.isLoggedIn()) {
                if (!examsLoadedOnce) {
                    loadExams(false);
                }
                ensureTimetableForExams();
            }
            renderHeaderTitle();
            renderFilterChips();
            syncSearchIndicatorDot();
            renderBody(ANIM_SECTION_SWITCH);
        });
        compactTermSlot = M3eComponents.hRow(ctx);
        compactTermSlot.setGravity(Gravity.CENTER_VERTICAL);
        compactActionsSlot = M3eComponents.hRow(ctx);
        compactActionsSlot.setGravity(Gravity.CENTER_VERTICAL);
        domainTermRow.addView(domainGroup, new LinearLayout.LayoutParams(MATCH, WRAP));
        domainTermRow.addView(compactTermSlot, M3eComponents.wrapWrap());
        domainTermRow.addView(compactActionsSlot, M3eComponents.wrapWrap());
        rootCol.addView(domainTermRow, M3eComponents.matchWrap());

        // Keep ExpressiveSearchBar instance directly below domainTermRow (outside bodyCol) so IME focus is never lost.
        searchPanel = buildSearchPanel();
        searchPanel.setVisibility(searchExpanded ? View.VISIBLE : View.GONE);
        rootCol.addView(searchPanel, M3eComponents.marginLp(
                MATCH, WRAP, 0, M3eComponents.dp(ctx, 6), 0, M3eComponents.dp(ctx, 2)));

        syncDomainTermRowLayout();

        rootCol.addOnLayoutChangeListener((v, l, t, r, b, ol, ot, or, ob) -> {
            if ((r - l) == (or - ol) && (b - t) == (ob - ot)) {
                return;
            }
            boolean nowLand = M3eComponents.isCompactLandscape(ctx);
            if (nowLand != lastCompactLandscape) {
                lastCompactLandscape = nowLand;
                if (pendingOrientationRunnable != null) {
                    rootCol.removeCallbacks(pendingOrientationRunnable);
                }
                pendingOrientationRunnable = () -> {
                    pendingOrientationRunnable = null;
                    if (rootFrame == null || !rootFrame.isAttachedToWindow()) {
                        return;
                    }
                    applyScrollPadding();
                    applyFullscreenPadding();
                    renderHeader();
                    renderBody(ANIM_NONE);
                    if (gridFullscreen) {
                        renderFullscreenOverlay();
                    }
                };
                rootCol.post(pendingOrientationRunnable);
            }
        });

        bodyCol = M3eComponents.col(ctx);
        rootCol.addView(bodyCol, M3eComponents.matchWrap());

        scrollView.addView(rootCol, new FrameLayout.LayoutParams(MATCH, WRAP));
        rootFrame.addView(scrollView, new FrameLayout.LayoutParams(MATCH, MATCH));

        topScrim = new View(ctx);
        topScrim.setClickable(false);
        topScrim.setFocusable(false);
        topScrim.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        applyTopScrim();
        rootFrame.addView(topScrim, new FrameLayout.LayoutParams(
                MATCH, topInsetPx + M3eComponents.dp(ctx, 18), Gravity.TOP));

        fullscreenOverlay = new FrameLayout(ctx);
        fullscreenOverlay.setBackgroundColor(scheme.background);
        fullscreenOverlay.setClickable(true);
        fullscreenOverlay.setFocusable(true);
        fullscreenOverlay.setVisibility(View.GONE);
        applyFullscreenPadding();
        rootFrame.addView(fullscreenOverlay, new FrameLayout.LayoutParams(MATCH, MATCH));

        rootFrame.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
            @Override
            public void onViewAttachedToWindow(View v) {
            }

            @Override
            public void onViewDetachedFromWindow(View v) {
                cancelAllAnimsAndCallbacks();
            }
        });

        ensureViewTogglePill();
        renderHeader();
        renderFilterChips();
        renderBody(ANIM_STAGGER_AGENDA);

        if (TdtuM3eSession.isLoggedIn()) {
            loadTimetable(false);
            if (section == SECTION_EXAMS) {
                triedTimetableForExams = true;
                loadExams(false);
            }
        }
        return rootFrame;
    }

    @Override
    public void onThemeChanged(M3eColorScheme newScheme) {
        if (newScheme == null) {
            return;
        }
        this.scheme = newScheme;
        // Re-read display prefs without resetting active section or viewMode.
        reloadDisplayPrefs();
        if (rootFrame != null) {
            rootFrame.setBackgroundColor(scheme.background);
            scrollView.setBackgroundColor(scheme.background);
            if (fullscreenOverlay != null) {
                fullscreenOverlay.setBackgroundColor(scheme.background);
            }
            applyTopScrim();
            cancelViewToggleAnim();
            if (compactActionsSlot != null) {
                compactActionsSlot.removeAllViews();
            }
            viewTogglePill = null;
            viewToggleListCell = null;
            viewToggleGridCell = null;
            ensureViewTogglePill();
            renderHeader();
            syncSearchButtonVisuals(false);
            M3eBlur.applyViewBlur(scrollView, ctx, gridFullscreen && M3eBlur.isEnabled());
            if (refreshBar != null) {
                refreshBar.setIndicatorColor(scheme.primary);
                refreshBar.setTrackColor(M3eColorScheme.withAlpha(scheme.primary, 40));
            }
            if (domainGroup != null) {
                bindDomainGroupItems();
                domainGroup.setSelectedIndex(section, false);
                domainGroup.updateTheme(scheme);
            }
            syncDomainTermRowLayout();
            if (searchBar != null) {
                searchBar.setHint(TdtuM3eStrings.get("schedule_search_hint"));
                searchBar.applyScheme(scheme);
            }
            renderFilterChips();
            renderBody(ANIM_NONE);
            if (gridFullscreen) {
                renderFullscreenOverlay();
            }
        }
    }

    @Override
    public void onDataUpdated() {
        if (!TdtuM3eSession.isLoggedIn()) {
            resetForAccountChange();
            return;
        }
        loadTimetable(true);
        if (section == SECTION_EXAMS || examsLoadedOnce) {
            loadExams(true);
        }
    }

    private void cancelAllAnimsAndCallbacks() {
        cancelCornerAnims();
        if (searchBtnCornerAnim != null) {
            searchBtnCornerAnim.cancel();
            searchBtnCornerAnim = null;
        }
        cancelViewToggleAnim();
        if (bodyCol != null) {
            bodyCol.animate().cancel();
        }
        if (scrollView != null) {
            scrollView.resetSwipeState();
        }
        if (weekBodySlot != null) {
            weekBodySlot.animate().cancel();
        }
        if (fullscreenOverlay != null) {
            fullscreenOverlay.animate().cancel();
        }
        if (rootCol != null && pendingOrientationRunnable != null) {
            rootCol.removeCallbacks(pendingOrientationRunnable);
            pendingOrientationRunnable = null;
        }
        if (scrollView != null && pendingScrollRestore != null) {
            scrollView.removeCallbacks(pendingScrollRestore);
            pendingScrollRestore = null;
        }
        if (activeFsScroll != null && pendingFsScrollRestore != null) {
            activeFsScroll.removeCallbacks(pendingFsScrollRestore);
            pendingFsScrollRestore = null;
        }
    }

    @Override
    public void resetForAccountChange() {
        cancelAllAnimsAndCallbacks();
        if (activeDialog != null && activeDialog.isShowing()) {
            try {
                activeDialog.dismiss();
            } catch (Throwable ignored) {
            }
            activeDialog = null;
        }
        exitFullscreenImmediate();
        syncFullscreenA11yMask(false);
        M3eBlur.applyViewBlur(scrollView, ctx, false);
        dataGeneration++;
        ttGen++;
        examGen++;
        fsScrollY = 0;
        examGridAnimateEntrance = true;
        lastLoadedExamTermId = null;
        pendingMajorSwitchToast = false;
        showingCachedTimetable = false;
        showingCachedExams = false;
        timetableStaleError = "";
        examsStaleError = "";
        selectedMajor = 0;
        hasSecondMajorClasses = false;
        activeTerm = null;
        manualTermOverride = false;
        terms.clear();
        bundle = null;
        activeWeekIndex = -1;
        String todayIso = TdtuTodayScheduleEngine.todayIsoDateVietnam();
        selectedDateIso = todayIso;
        examTerms.clear();
        activeExamTerm = null;
        manualExamTermOverride = false;
        exams.clear();
        examWeekMondayIso = null;
        examMinWeekMondayIso = null;
        examMaxWeekMondayIso = null;
        selectedExamDateIso = todayIso;
        examAgendaScope = EXAM_SCOPE_WEEK;
        gridFitToViewport = false;
        loadingTimetable = false;
        timetableError = null;
        loadingExams = false;
        examsError = null;
        examsLoadedOnce = false;
        triedTimetableForExams = false;
        searchQuery = "";
        conflictsOnly = false;
        agendaAllWeek = false;
        examKindFilter = EXAM_FILTER_ALL;
        searchExpanded = false;
        section = SECTION_TIMETABLE;
        lastSelectedDayAnimKey = "";
        lastTimetableTodayJumpShown = false;
        lastExamJumpShown = false;
        reloadSchedulePrefs();
        if (searchBar != null) {
            searchBar.setOnQueryChangeListener(null);
            searchBar.setQuery("");
            searchBar.setOnQueryChangeListener(searchQueryListener);
        }
        if (searchPanel != null) {
            searchPanel.animate().setListener(null).cancel();
            searchPanel.setVisibility(View.GONE);
            searchPanel.setAlpha(1f);
            searchPanel.setTranslationY(0f);
        }
        if (domainGroup != null) {
            domainGroup.setSelectedIndex(section, false);
        }
        if (rootFrame != null) {
            renderHeader();
            syncSearchButtonVisuals(false);
            syncViewToggleVisuals(false);
            renderFilterChips();
            renderBody(ANIM_NONE);
        }
    }

    @Override
    public boolean onBackPressed() {
        if (gridFullscreen) {
            setGridFullscreen(false);
            return true;
        }
        if (searchExpanded) {
            searchExpanded = false;
            syncSearchButtonVisuals(true);
            if (searchPanel != null) {
                M3eMotion.animateReveal(searchPanel, false, -10f, null);
            }
            return true;
        }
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
        applyScrollPadding();
        applyTopScrim();
        applyFullscreenPadding();
    }

    // -------------------------------------------------------------------------
    // Preferences Persistence
    // -------------------------------------------------------------------------

    private void reloadSchedulePrefs() {
        try {
            String savedView = TdtuPreferences.M3E_SCHEDULE_VIEW.get();
            this.viewMode = VIEW_GRID.equalsIgnoreCase(savedView) ? VIEW_MODE_GRID : VIEW_MODE_AGENDA;
        } catch (Throwable ignored) {
            this.viewMode = VIEW_MODE_AGENDA;
        }
        reloadDisplayPrefs();
    }

    private void reloadDisplayPrefs() {
        try {
            this.hideAbsent = Boolean.TRUE.equals(TdtuPreferences.M3E_SCHEDULE_HIDE_ABSENT.get());
        } catch (Throwable ignored) {
            this.hideAbsent = false;
        }
        try {
            this.showRoomHints = Boolean.TRUE.equals(TdtuPreferences.M3E_SCHEDULE_ROOM_HINTS.get());
        } catch (Throwable ignored) {
            this.showRoomHints = false;
        }
        try {
            String rawColors = TdtuPreferences.M3E_SUBJECT_COLORS.get();
            this.subjectColorOverrides = new LinkedHashMap<>(TdtuScheduleAnalytics.parseSubjectColorMap(rawColors));
        } catch (Throwable ignored) {
            this.subjectColorOverrides = new LinkedHashMap<>();
        }
    }

    private void persistScheduleView(String view) {
        String safe = VIEW_GRID.equalsIgnoreCase(view) ? VIEW_GRID : VIEW_AGENDA;
        try {
            TdtuPreferences.M3E_SCHEDULE_VIEW.set(ctx, safe);
            TdtuPreferences.syncToRuntimeConfig();
        } catch (Throwable ignored) {
        }
    }

    private void persistHideAbsent(boolean value) {
        try {
            TdtuPreferences.M3E_SCHEDULE_HIDE_ABSENT.set(ctx, value);
            TdtuPreferences.syncToRuntimeConfig();
        } catch (Throwable ignored) {
        }
    }

    private void persistRoomHints(boolean value) {
        try {
            TdtuPreferences.M3E_SCHEDULE_ROOM_HINTS.set(ctx, value);
            TdtuPreferences.syncToRuntimeConfig();
        } catch (Throwable ignored) {
        }
    }

    private void persistSubjectColors() {
        try {
            String serialized = TdtuScheduleAnalytics.serializeSubjectColorMap(subjectColorOverrides);
            TdtuPreferences.M3E_SUBJECT_COLORS.set(ctx, serialized);
            TdtuPreferences.syncToRuntimeConfig();
        } catch (Throwable ignored) {
        }
    }

    // -------------------------------------------------------------------------
    // Chrome Helpers & Header
    // -------------------------------------------------------------------------

    private void bindDomainGroupItems() {
        domainGroup.setItems(
                Arrays.asList(
                        TdtuM3eStrings.get("nav_schedule"),
                        TdtuM3eStrings.get("nav_exams")
                ),
                Arrays.asList(M3eIcons.Icon.CALENDAR, M3eIcons.Icon.EXAM)
        );
    }

    private void applyTopScrim() {
        M3eScreenKit.applyTopScrim(ctx, topScrim, scheme, topInsetPx);
    }

    private void syncDomainTermRowLayout() {
        boolean land = M3eComponents.isCompactLandscape(ctx);
        lastCompactLandscape = land;
        if (headerWrap != null) {
            headerWrap.setVisibility(land ? View.GONE : View.VISIBLE);
        }
        if (domainTermRow == null || domainGroup == null || compactTermSlot == null) {
            return;
        }
        domainTermRow.setMinimumHeight(land ? M3eComponents.dp(ctx, 48) : 0);
        int targetTop = M3eComponents.dp(ctx, land ? 0 : 10);
        int targetBot = M3eComponents.dp(ctx, land ? 2 : 10);
        if (domainTermRow.getLayoutParams() instanceof LinearLayout.LayoutParams) {
            LinearLayout.LayoutParams rowLp = (LinearLayout.LayoutParams) domainTermRow.getLayoutParams();
            if (rowLp.topMargin != targetTop || rowLp.bottomMargin != targetBot) {
                rowLp.topMargin = targetTop;
                rowLp.bottomMargin = targetBot;
                domainTermRow.setLayoutParams(rowLp);
            }
        }
        if (land) {
            LinearLayout.LayoutParams dgLp = (domainGroup.getLayoutParams() instanceof LinearLayout.LayoutParams)
                    ? (LinearLayout.LayoutParams) domainGroup.getLayoutParams()
                    : new LinearLayout.LayoutParams(0, WRAP, 0.46f);
            if (dgLp.width != 0 || dgLp.weight != 0.46f) {
                dgLp.width = 0;
                dgLp.height = WRAP;
                dgLp.weight = 0.46f;
                domainGroup.setLayoutParams(dgLp);
            }
            LinearLayout.LayoutParams slotLp = (compactTermSlot.getLayoutParams() instanceof LinearLayout.LayoutParams)
                    ? (LinearLayout.LayoutParams) compactTermSlot.getLayoutParams()
                    : new LinearLayout.LayoutParams(0, WRAP, 0.54f);
            int slotLeft = M3eComponents.dp(ctx, 6);
            if (slotLp.width != 0 || slotLp.weight != 0.54f || slotLp.leftMargin != slotLeft) {
                slotLp.width = 0;
                slotLp.height = WRAP;
                slotLp.weight = 0.54f;
                slotLp.leftMargin = slotLeft;
                compactTermSlot.setLayoutParams(slotLp);
            }
            compactTermSlot.setVisibility(View.VISIBLE);

            if (compactActionsSlot != null) {
                LinearLayout.LayoutParams actLp = (compactActionsSlot.getLayoutParams() instanceof LinearLayout.LayoutParams)
                        ? (LinearLayout.LayoutParams) compactActionsSlot.getLayoutParams()
                        : M3eComponents.wrapWrap();
                if (actLp.width != WRAP || actLp.weight != 0f || actLp.leftMargin != slotLeft) {
                    actLp.width = WRAP;
                    actLp.height = WRAP;
                    actLp.weight = 0f;
                    actLp.leftMargin = slotLeft;
                    compactActionsSlot.setLayoutParams(actLp);
                }
                compactActionsSlot.setVisibility(View.VISIBLE);

                FrameLayout pill = viewTogglePill;
                boolean alreadyOrdered = pill != null && searchBtn != null && refreshBtn != null
                        && compactActionsSlot.getChildCount() == 3
                        && compactActionsSlot.getChildAt(0) == pill
                        && compactActionsSlot.getChildAt(1) == searchBtn
                        && compactActionsSlot.getChildAt(2) == refreshBtn;
                if (!alreadyOrdered) {
                    int btnSize = M3eComponents.dp(ctx, 48);
                    int gap = M3eComponents.dp(ctx, 4);
                    compactActionsSlot.removeAllViews();
                    if (pill != null) {
                        detachViewToggle();
                        compactActionsSlot.addView(pill, new LinearLayout.LayoutParams(
                                M3eComponents.dp(ctx, 96), btnSize));
                    }
                    if (searchBtn != null) {
                        detachFromParent(searchBtn);
                        LinearLayout.LayoutParams sLp = new LinearLayout.LayoutParams(btnSize, btnSize);
                        sLp.leftMargin = pill != null ? gap : 0;
                        compactActionsSlot.addView(searchBtn, sLp);
                    }
                    if (refreshBtn != null) {
                        detachFromParent(refreshBtn);
                        LinearLayout.LayoutParams rLp = new LinearLayout.LayoutParams(btnSize, btnSize);
                        rLp.leftMargin = (pill != null || searchBtn != null) ? gap : 0;
                        compactActionsSlot.addView(refreshBtn, rLp);
                    }
                }
            }
        } else {
            LinearLayout.LayoutParams dgLp = (domainGroup.getLayoutParams() instanceof LinearLayout.LayoutParams)
                    ? (LinearLayout.LayoutParams) domainGroup.getLayoutParams()
                    : new LinearLayout.LayoutParams(MATCH, WRAP);
            if (dgLp.width != MATCH || dgLp.weight != 0f) {
                dgLp.width = MATCH;
                dgLp.height = WRAP;
                dgLp.weight = 0f;
                domainGroup.setLayoutParams(dgLp);
            }
            LinearLayout.LayoutParams slotLp = (compactTermSlot.getLayoutParams() instanceof LinearLayout.LayoutParams)
                    ? (LinearLayout.LayoutParams) compactTermSlot.getLayoutParams()
                    : M3eComponents.wrapWrap();
            if (slotLp.width != WRAP || slotLp.weight != 0f || slotLp.leftMargin != 0) {
                slotLp.width = WRAP;
                slotLp.height = WRAP;
                slotLp.weight = 0f;
                slotLp.leftMargin = 0;
                compactTermSlot.setLayoutParams(slotLp);
            }
            compactTermSlot.setVisibility(View.GONE);

            if (compactActionsSlot != null) {
                if (viewTogglePill != null && viewTogglePill.getParent() == compactActionsSlot) {
                    detachViewToggle();
                }
                LinearLayout.LayoutParams actLp = (compactActionsSlot.getLayoutParams() instanceof LinearLayout.LayoutParams)
                        ? (LinearLayout.LayoutParams) compactActionsSlot.getLayoutParams()
                        : M3eComponents.wrapWrap();
                if (actLp.width != WRAP || actLp.weight != 0f || actLp.leftMargin != 0) {
                    actLp.width = WRAP;
                    actLp.height = WRAP;
                    actLp.weight = 0f;
                    actLp.leftMargin = 0;
                    compactActionsSlot.setLayoutParams(actLp);
                }
                compactActionsSlot.setVisibility(View.GONE);
            }
            if (headerBtnRow != null && searchBtn != null && refreshBtn != null) {
                boolean alreadyInHeader = searchBtn.getParent() == headerBtnRow
                        && refreshBtn.getParent() == headerBtnRow;
                if (!alreadyInHeader) {
                    int btnSize = M3eComponents.dp(ctx, 48);
                    detachFromParent(searchBtn);
                    detachFromParent(refreshBtn);
                    LinearLayout.LayoutParams sLp = new LinearLayout.LayoutParams(btnSize, btnSize);
                    sLp.rightMargin = M3eComponents.dp(ctx, 4);
                    headerBtnRow.addView(searchBtn, sLp);
                    headerBtnRow.addView(refreshBtn, new LinearLayout.LayoutParams(btnSize, btnSize));
                }
            }
        }
    }

    private static void detachFromParent(View v) {
        if (v == null) {
            return;
        }
        v.animate().cancel();
        v.setScaleX(1f);
        v.setScaleY(1f);
        ViewGroup parent = (ViewGroup) v.getParent();
        if (parent != null) {
            parent.removeView(v);
        }
    }

    private boolean isNarrowPortrait() {
        if (ctx == null || ctx.getResources() == null || ctx.getResources().getDisplayMetrics() == null) {
            return false;
        }
        android.util.DisplayMetrics dm = ctx.getResources().getDisplayMetrics();
        float wDp = dm.density > 0f ? dm.widthPixels / dm.density : dm.widthPixels;
        return wDp < 380f;
    }

    private void applyScrollPadding() {
        if (rootCol == null) {
            return;
        }
        boolean land = M3eComponents.isCompactLandscape(ctx);
        int hPad = M3eComponents.dp(ctx, 16);
        int topPad = topInsetPx + M3eComponents.dp(ctx, land ? 0 : 10);
        int bottomPad = bottomClearancePx + M3eComponents.dp(ctx, 28);
        rootCol.setPadding(hPad, topPad, hPad, bottomPad);
    }

    private void applyFullscreenPadding() {
        if (fullscreenOverlay == null) {
            return;
        }
        boolean land = M3eComponents.isCompactLandscape(ctx);
        int hPad = M3eComponents.dp(ctx, 6);
        int topPad = topInsetPx + M3eComponents.dp(ctx, land ? 2 : 6);
        // Strictly uses system navigation bar inset, never bottomClearancePx.
        int bottomPad = systemBottomInsetPx + M3eComponents.dp(ctx, land ? 4 : 8);
        fullscreenOverlay.setPadding(hPad, topPad, hPad, bottomPad);
    }

    private void renderHeaderTitle() {
        if (headerWrap == null || headerWrap.getChildCount() == 0) {
            return;
        }
        View child = headerWrap.getChildAt(0);
        if (child instanceof LinearLayout) {
            View first = ((LinearLayout) child).getChildAt(0);
            if (first instanceof TextView) {
                String heading = section == SECTION_EXAMS
                        ? TdtuM3eStrings.get("exams_title")
                        : TdtuM3eStrings.get("schedule_title");
                ((TextView) first).setText(heading);
            }
        }
    }

    private void renderHeader() {
        if (headerWrap == null) {
            return;
        }
        if (searchBtnCornerAnim != null) {
            searchBtnCornerAnim.cancel();
            searchBtnCornerAnim = null;
        }
        headerWrap.removeAllViews();

        boolean land = M3eComponents.isCompactLandscape(ctx);
        int btnSize = M3eComponents.dp(ctx, 48);
        LinearLayout row = M3eComponents.hRow(ctx);
        headerBtnRow = row;
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setMinimumHeight(M3eComponents.dp(ctx, land ? 44 : 48));

        String heading = section == SECTION_EXAMS
                ? TdtuM3eStrings.get("exams_title")
                : TdtuM3eStrings.get("schedule_title");
        TextView titleTv = M3eTypography.text(
                ctx, heading,
                land ? M3eTypography.Role.TITLE_LARGE : M3eTypography.Role.HEADLINE_MEDIUM,
                scheme.onSurface);
        titleTv.setSingleLine(true);
        titleTv.setEllipsize(TextUtils.TruncateAt.END);
        LinearLayout.LayoutParams titleLp = new LinearLayout.LayoutParams(0, WRAP, 1f);
        titleLp.rightMargin = M3eComponents.dp(ctx, 6);
        row.addView(titleTv, titleLp);

        float initRadiusDp = searchExpanded ? 14f : 24f;
        searchBtnRadiusPx = M3eComponents.dp(ctx, initRadiusDp);
        searchBtn = new FrameLayout(ctx);
        searchBtn.setMinimumWidth(btnSize);
        searchBtn.setMinimumHeight(btnSize);
        searchBtn.setClickable(true);
        searchBtn.setFocusable(true);
        searchBtn.setContentDescription(TdtuM3eStrings.get("search"));
        searchBtnBg = M3eShapes.roundedRect(
                ctx, searchExpanded ? scheme.primaryContainer : scheme.surfaceContainerHigh, initRadiusDp);
        searchBtnMask = M3eShapes.roundedRect(ctx, Color.WHITE, initRadiusDp);
        searchBtn.setBackground(new RippleDrawable(
                ColorStateList.valueOf(M3eColorScheme.withAlpha(
                        searchExpanded ? scheme.onPrimaryContainer : scheme.onSurface, 30)),
                searchBtnBg,
                searchBtnMask
        ));

        searchBtnIcon = new ImageView(ctx);
        FrameLayout.LayoutParams iconLp = new FrameLayout.LayoutParams(
                M3eComponents.dp(ctx, 20), M3eComponents.dp(ctx, 20), Gravity.CENTER);
        searchBtn.addView(searchBtnIcon, iconLp);

        M3eMotion.attachSpringPress(searchBtn, 0.90f);
        searchBtn.setOnClickListener(v -> {
            searchExpanded = !searchExpanded;
            syncSearchButtonVisuals(true);
            if (searchPanel != null) {
                M3eMotion.animateReveal(searchPanel, searchExpanded, -10f, null);
            }
        });

        searchIndicatorDot = new View(ctx);
        int dotPx = M3eComponents.dp(ctx, 8);
        searchIndicatorDot.setBackground(M3eShapes.pill(scheme.primary));
        FrameLayout.LayoutParams dotLp = new FrameLayout.LayoutParams(dotPx, dotPx, Gravity.TOP | Gravity.END);
        dotLp.setMargins(0, M3eComponents.dp(ctx, 9), M3eComponents.dp(ctx, 9), 0);
        searchBtn.addView(searchIndicatorDot, dotLp);
        syncSearchIndicatorDot();
        syncSearchButtonVisuals(false);

        LinearLayout.LayoutParams searchLp = new LinearLayout.LayoutParams(btnSize, btnSize);
        searchLp.rightMargin = M3eComponents.dp(ctx, 4);
        row.addView(searchBtn, searchLp);

        refreshBtn = buildIconButton(M3eIcons.Icon.REFRESH, TdtuM3eStrings.get("fab_refresh"), v -> {
            if (!TdtuM3eSession.isLoggedIn()) {
                return;
            }
            if (section == SECTION_EXAMS) {
                loadExams(true);
            } else {
                loadTimetable(true);
            }
        });
        row.addView(refreshBtn, new LinearLayout.LayoutParams(btnSize, btnSize));
        headerWrap.addView(row, M3eComponents.matchWrap());
        syncDomainTermRowLayout();
    }

    private void syncSearchButtonVisuals(boolean animate) {
        if (searchBtn == null || searchBtnBg == null || searchBtnIcon == null) {
            return;
        }
        int bg = searchExpanded ? scheme.primaryContainer : scheme.surfaceContainerHigh;
        int fg = searchExpanded ? scheme.onPrimaryContainer : scheme.onSurface;
        float targetR = M3eComponents.dp(ctx, searchExpanded ? 14f : 24f);

        searchBtnBg.setColor(bg);
        searchBtnIcon.setImageDrawable(M3eIcons.get(ctx, M3eIcons.Icon.SEARCH, 20f, fg));
        if (searchBtn.getBackground() instanceof RippleDrawable) {
            ((RippleDrawable) searchBtn.getBackground()).setColor(
                    ColorStateList.valueOf(M3eColorScheme.withAlpha(fg, 30)));
        }

        if (searchBtnCornerAnim != null) {
            searchBtnCornerAnim.cancel();
            searchBtnCornerAnim = null;
        }

        if (!animate || !M3eMotion.areAnimationsEnabled()) {
            searchBtnRadiusPx = targetR;
            searchBtnBg.setCornerRadius(targetR);
            if (searchBtnMask != null) {
                searchBtnMask.setCornerRadius(targetR);
            }
            return;
        }

        float startR = searchBtnRadiusPx >= 0f
                ? searchBtnRadiusPx
                : M3eComponents.dp(ctx, searchExpanded ? 24f : 14f);
        ValueAnimator rAnim = M3eMotion.animateFloat(
                startR, targetR, 240L, M3eMotion.defaultSpatial(),
                r -> {
                    float clamped = Math.max(0f, r);
                    searchBtnRadiusPx = clamped;
                    searchBtnBg.setCornerRadius(clamped);
                    if (searchBtnMask != null) {
                        searchBtnMask.setCornerRadius(clamped);
                    }
                },
                () -> {
                    searchBtnRadiusPx = targetR;
                    searchBtnBg.setCornerRadius(targetR);
                    if (searchBtnMask != null) {
                        searchBtnMask.setCornerRadius(targetR);
                    }
                    searchBtnCornerAnim = null;
                }
        );
        searchBtnCornerAnim = rAnim;
    }

    private FrameLayout ensureViewTogglePill() {
        if (viewTogglePill == null) {
            viewTogglePill = buildViewTogglePill();
        }
        return viewTogglePill;
    }

    private FrameLayout detachViewToggle() {
        FrameLayout pill = ensureViewTogglePill();
        ViewGroup prevParent = (ViewGroup) pill.getParent();
        if (prevParent != null) {
            if (viewToggleListCell != null) {
                viewToggleListCell.animate().cancel();
                viewToggleListCell.setScaleX(1f);
                viewToggleListCell.setScaleY(1f);
            }
            if (viewToggleGridCell != null) {
                viewToggleGridCell.animate().cancel();
                viewToggleGridCell.setScaleX(1f);
                viewToggleGridCell.setScaleY(1f);
            }
            prevParent.removeView(pill);
        }
        return pill;
    }

    private void attachViewToggleTo(LinearLayout bar, int leftMarginPx) {
        if (bar == null) {
            return;
        }
        FrameLayout pill = detachViewToggle();
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                M3eComponents.dp(ctx, 96), M3eComponents.dp(ctx, 48));
        lp.leftMargin = leftMarginPx;
        bar.addView(pill, lp);
    }

    private FrameLayout buildViewTogglePill() {
        int totalW = M3eComponents.dp(ctx, 96);
        int totalH = M3eComponents.dp(ctx, 48);
        int cellW = M3eComponents.dp(ctx, 48);
        int insetX = M3eComponents.dp(ctx, 3);
        int insetY = M3eComponents.dp(ctx, 4);
        int indW = cellW - insetX * 2;
        int indH = totalH - insetY * 2;

        FrameLayout pill = new FrameLayout(ctx);
        pill.setBackground(M3eShapes.roundedRectWithStroke(
                ctx, scheme.surfaceContainerHigh, 99f,
                M3eColorScheme.withAlpha(scheme.outlineVariant, 90), 0.75f
        ));
        pill.setMinimumWidth(totalW);
        pill.setMinimumHeight(totalH);

        viewToggleIndicatorBg = M3eShapes.roundedRect(ctx, scheme.primaryContainer, 20f);
        viewToggleIndicator = new View(ctx);
        viewToggleIndicator.setBackground(viewToggleIndicatorBg);
        FrameLayout.LayoutParams indLp = new FrameLayout.LayoutParams(indW, indH, Gravity.START | Gravity.CENTER_VERTICAL);
        indLp.leftMargin = insetX;
        viewToggleIndicator.setTranslationX(viewMode == VIEW_MODE_GRID ? cellW : 0f);
        pill.addView(viewToggleIndicator, indLp);

        LinearLayout iconsRow = M3eComponents.hRow(ctx);
        iconsRow.setGravity(Gravity.CENTER_VERTICAL);

        FrameLayout listCell = new FrameLayout(ctx);
        viewToggleListCell = listCell;
        listCell.setMinimumWidth(cellW);
        listCell.setMinimumHeight(totalH);
        listCell.setClickable(true);
        listCell.setFocusable(true);
        listCell.setContentDescription(TdtuM3eStrings.get("schedule_view_agenda"));
        listCell.setBackground(new RippleDrawable(
                ColorStateList.valueOf(M3eColorScheme.withAlpha(scheme.onSurface, 22)),
                null,
                M3eShapes.pill(Color.WHITE)
        ));
        viewToggleListIv = new ImageView(ctx);
        listCell.addView(viewToggleListIv, new FrameLayout.LayoutParams(
                M3eComponents.dp(ctx, 20), M3eComponents.dp(ctx, 20), Gravity.CENTER));
        M3eMotion.attachSpringPress(listCell, 0.90f);
        listCell.setOnClickListener(v -> onViewToggleSelected(VIEW_MODE_AGENDA));
        iconsRow.addView(listCell, new LinearLayout.LayoutParams(cellW, totalH));

        FrameLayout gridCell = new FrameLayout(ctx);
        viewToggleGridCell = gridCell;
        gridCell.setMinimumWidth(cellW);
        gridCell.setMinimumHeight(totalH);
        gridCell.setClickable(true);
        gridCell.setFocusable(true);
        gridCell.setContentDescription(TdtuM3eStrings.get("schedule_view_grid_plain"));
        gridCell.setBackground(new RippleDrawable(
                ColorStateList.valueOf(M3eColorScheme.withAlpha(scheme.onSurface, 22)),
                null,
                M3eShapes.pill(Color.WHITE)
        ));
        viewToggleGridIv = new ImageView(ctx);
        gridCell.addView(viewToggleGridIv, new FrameLayout.LayoutParams(
                M3eComponents.dp(ctx, 20), M3eComponents.dp(ctx, 20), Gravity.CENTER));
        M3eMotion.attachSpringPress(gridCell, 0.90f);
        gridCell.setOnClickListener(v -> onViewToggleSelected(VIEW_MODE_GRID));
        iconsRow.addView(gridCell, new LinearLayout.LayoutParams(cellW, totalH));

        pill.addView(iconsRow, new FrameLayout.LayoutParams(MATCH, MATCH));
        syncViewToggleVisuals(false);
        return pill;
    }

    private void onViewToggleSelected(int nextView) {
        if (nextView == viewMode) {
            ImageView activeIv = nextView == VIEW_MODE_GRID ? viewToggleGridIv : viewToggleListIv;
            M3eMotion.animateIconHop(activeIv);
            return;
        }
        viewMode = nextView;
        persistScheduleView(viewMode == VIEW_MODE_GRID ? VIEW_GRID : VIEW_AGENDA);
        lastSelectedDayAnimKey = "";
        renderBody(ANIM_SECTION_SWITCH);
        syncViewToggleVisuals(true);
    }

    private void syncViewToggleVisuals(boolean animate) {
        if (viewToggleIndicator == null || viewToggleListIv == null || viewToggleGridIv == null) {
            return;
        }
        boolean isGrid = (viewMode == VIEW_MODE_GRID);
        int listColor = isGrid ? scheme.onSurfaceVariant : scheme.onPrimaryContainer;
        int gridColor = isGrid ? scheme.onPrimaryContainer : scheme.onSurfaceVariant;
        if (viewToggleListCell != null) {
            viewToggleListCell.setSelected(!isGrid);
        }
        if (viewToggleGridCell != null) {
            viewToggleGridCell.setSelected(isGrid);
        }
        viewToggleListIv.setImageDrawable(M3eIcons.get(ctx, M3eIcons.Icon.LIST, 20f, listColor));
        viewToggleGridIv.setImageDrawable(M3eIcons.get(ctx, M3eIcons.Icon.GRID, 20f, gridColor));

        float targetX = isGrid ? M3eComponents.dp(ctx, 48) : 0f;
        float restR = M3eComponents.dp(ctx, 20f);
        float midR = M3eComponents.dp(ctx, 13f);
        cancelViewToggleAnim();

        if (!animate || !M3eMotion.areAnimationsEnabled()) {
            viewToggleIndicator.setTranslationX(targetX);
            viewToggleIndicator.setScaleX(1f);
            viewToggleIndicator.setScaleY(1f);
            if (viewToggleIndicatorBg != null) {
                viewToggleIndicatorBg.setCornerRadius(restR);
            }
            return;
        }

        final float startX = viewToggleIndicator.getTranslationX();
        final ImageView activeIv = isGrid ? viewToggleGridIv : viewToggleListIv;
        activeIv.animate().setListener(null).cancel();
        activeIv.setScaleX(0.80f);
        activeIv.setScaleY(0.80f);
        activeIv.animate()
                .scaleX(1f)
                .scaleY(1f)
                .setDuration(260L)
                .setInterpolator(M3eMotion.bouncyFab())
                .start();

        viewToggleMorphAnim = ValueAnimator.ofFloat(0f, 1f);
        viewToggleMorphAnim.setDuration(260L);
        viewToggleMorphAnim.setInterpolator(M3eMotion.expressiveSpatial());
        viewToggleMorphAnim.addUpdateListener(anim -> {
            float t = (float) anim.getAnimatedValue();
            float clamped = Math.max(0f, Math.min(1f, t));
            viewToggleIndicator.setTranslationX(startX + (targetX - startX) * t);
            float pulse = (float) Math.sin(Math.PI * clamped);
            viewToggleIndicator.setScaleX(1f + 0.08f * pulse);
            viewToggleIndicator.setScaleY(1f - 0.08f * pulse);
            if (viewToggleIndicatorBg != null) {
                viewToggleIndicatorBg.setCornerRadius(restR + (midR - restR) * pulse);
            }
        });
        viewToggleMorphAnim.addListener(new AnimatorListenerAdapter() {
            private boolean done;

            private void finish() {
                if (done) {
                    return;
                }
                done = true;
                viewToggleIndicator.setTranslationX(targetX);
                viewToggleIndicator.setScaleX(1f);
                viewToggleIndicator.setScaleY(1f);
                if (viewToggleIndicatorBg != null) {
                    viewToggleIndicatorBg.setCornerRadius(restR);
                }
                viewToggleMorphAnim = null;
            }

            @Override
            public void onAnimationCancel(Animator animation) {
                finish();
            }

            @Override
            public void onAnimationEnd(Animator animation) {
                finish();
            }
        });
        viewToggleMorphAnim.start();
    }

    private void cancelViewToggleAnim() {
        if (viewToggleMorphAnim != null) {
            viewToggleMorphAnim.cancel();
            viewToggleMorphAnim = null;
        }
    }

    private void cancelCornerAnims() {
        for (int i = 0; i < activeCornerAnims.size(); i++) {
            ValueAnimator a = activeCornerAnims.get(i);
            if (a != null) {
                a.cancel();
            }
        }
        activeCornerAnims.clear();
    }

    private LinearLayout buildSearchPanel() {
        LinearLayout panel = M3eComponents.col(ctx);
        searchBar = new M3eComponents.ExpressiveSearchBar(
                ctx, scheme, TdtuM3eStrings.get("schedule_search_hint"));
        searchBar.setQuery(searchQuery);
        searchBar.setOnQueryChangeListener(searchQueryListener);
        panel.addView(searchBar, M3eComponents.matchWrap());

        HorizontalScrollView chipsHsv = new HorizontalScrollView(ctx);
        chipsHsv.setHorizontalScrollBarEnabled(false);
        filterChipsRow = M3eComponents.hRow(ctx);
        filterChipsRow.setGravity(Gravity.CENTER_VERTICAL);
        chipsHsv.addView(filterChipsRow, new ViewGroup.LayoutParams(WRAP, WRAP));
        panel.addView(chipsHsv, M3eComponents.marginLp(MATCH, WRAP, 0, M3eComponents.dp(ctx, 6), 0, 0));
        return panel;
    }

    private void renderFilterChips() {
        if (filterChipsRow == null) {
            return;
        }
        filterChipsRow.removeAllViews();

        if (section != SECTION_EXAMS) {
            addFilterChip(
                    filterChipsRow,
                    TdtuM3eStrings.get("schedule_filter_hide_absent"),
                    hideAbsent,
                    false,
                    v -> {
                        hideAbsent = !hideAbsent;
                        persistHideAbsent(hideAbsent);
                        renderFilterChips();
                        renderBody(ANIM_NONE);
                        if (gridFullscreen) {
                            renderFullscreenOverlay();
                        }
                    }
            );
        }
        addFilterChip(
                filterChipsRow,
                TdtuM3eStrings.get("schedule_filter_room_hints"),
                showRoomHints,
                false,
                v -> {
                    showRoomHints = !showRoomHints;
                    persistRoomHints(showRoomHints);
                    renderFilterChips();
                    renderBody(ANIM_NONE);
                    if (gridFullscreen) {
                        renderFullscreenOverlay();
                    }
                }
        );
        addFilterChip(
                filterChipsRow,
                TdtuM3eStrings.get("schedule_filter_conflicts"),
                conflictsOnly,
                true,
                v -> {
                    conflictsOnly = !conflictsOnly;
                    syncSearchIndicatorDot();
                    renderFilterChips();
                    renderBody(ANIM_NONE);
                    if (gridFullscreen) {
                        renderFullscreenOverlay();
                    }
                }
        );
    }

    private void addFilterChip(
            LinearLayout parent,
            String label,
            boolean selected,
            boolean dangerTone,
            View.OnClickListener onClick
    ) {
        int bg;
        int fg;
        if (selected) {
            bg = dangerTone ? scheme.errorContainer : scheme.primaryContainer;
            fg = dangerTone ? scheme.onErrorContainer : scheme.onPrimaryContainer;
        } else {
            bg = scheme.surfaceContainerHigh;
            fg = scheme.onSurfaceVariant;
        }
        FrameLayout target = buildTouchPill(
                label,
                selected ? M3eIcons.Icon.CHECK : null,
                bg,
                fg,
                selected ? Color.TRANSPARENT : M3eColorScheme.withAlpha(scheme.outlineVariant, 90),
                12,
                selected,
                onClick
        );
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(WRAP, WRAP);
        if (parent.getChildCount() > 0) {
            lp.leftMargin = M3eComponents.dp(ctx, 8);
        }
        parent.addView(target, lp);
    }

    private void syncSearchIndicatorDot() {
        if (searchIndicatorDot == null) {
            return;
        }
        boolean active = !searchQuery.trim().isEmpty() || conflictsOnly;
        searchIndicatorDot.setVisibility(active ? View.VISIBLE : View.GONE);
    }

    // -------------------------------------------------------------------------
    // Data Loading
    // -------------------------------------------------------------------------

    private void syncRefreshBar() {
        if (refreshBar == null) {
            return;
        }
        boolean show = (section != SECTION_EXAMS && loadingTimetable && bundle != null)
                || (section == SECTION_EXAMS && loadingExams && !exams.isEmpty());
        refreshBar.setVisibility(show ? View.VISIBLE : View.GONE);
    }

    private void renderBodyPreservingScroll() {
        final int savedY = scrollView != null ? scrollView.getScrollY() : 0;
        renderBody(ANIM_NONE);
        if (gridFullscreen) {
            renderFullscreenOverlay();
        }
        if (savedY > 0 && scrollView != null) {
            if (pendingScrollRestore != null) {
                scrollView.removeCallbacks(pendingScrollRestore);
            }
            pendingScrollRestore = () -> {
                pendingScrollRestore = null;
                if (scrollView != null) {
                    scrollView.scrollTo(0, savedY);
                }
            };
            scrollView.post(pendingScrollRestore);
        }
    }

    private void ensureTimetableForExams() {
        if (!TdtuM3eSession.isLoggedIn() || bundle != null || loadingTimetable || triedTimetableForExams) {
            return;
        }
        triedTimetableForExams = true;
        loadTimetable(false);
    }

    private void loadTimetable(boolean force) {
        final int gen = ++ttGen;
        final int acctGen = dataGeneration;
        loadingTimetable = true;
        timetableError = null;
        timetableStaleError = "";
        if (section != SECTION_EXAMS) {
            if (bundle == null) {
                renderBody(ANIM_NONE);
            } else {
                syncRefreshBar();
            }
        }

        final TdtuM3eModels.TermData requestedTerm = manualTermOverride ? activeTerm : null;
        TdtuM3eApiClient.Callback<TdtuM3eModels.ApiResult<TdtuM3eModels.TimetableBundle>> cb = result -> {
            if (gen != ttGen || acctGen != dataGeneration) {
                return;
            }
            loadingTimetable = false;
            boolean wasMajorSwitch = pendingMajorSwitchToast;
            pendingMajorSwitchToast = false;
            syncRefreshBar();
            if (result != null && result.ok && result.data != null) {
                bundle = result.data;
                showingCachedTimetable = result.fromCache;
                timetableStaleError = result.isStaleFallback() ? result.staleError : "";
                if (force && result.isStaleFallback() && section != SECTION_EXAMS && host != null) {
                    host.showToast(result.staleError);
                }
                terms = new ArrayList<>(bundle.terms);
                if (!manualTermOverride || activeTerm == null) {
                    if (bundle.activeTerm != null) {
                        activeTerm = bundle.activeTerm;
                    }
                }
                if (selectedMajor == 2 && !bundle.classes.isEmpty()) {
                    hasSecondMajorClasses = true;
                }
                syncActiveWeekToSelectedDate();
                timetableError = null;
                renderBodyPreservingScroll();
            } else if (result != null && !result.ok) {
                timetableError = result.errorMessage;
                if (section != SECTION_EXAMS) {
                    if (bundle != null) {
                        if (host != null && (force || wasMajorSwitch)) {
                            host.showToast(timetableError);
                        }
                    } else {
                        if (host != null && wasMajorSwitch) {
                            host.showToast(timetableError);
                        }
                        renderBody(ANIM_NONE);
                    }
                }
            } else if (bundle == null && section != SECTION_EXAMS) {
                renderBody(ANIM_NONE);
            }
        };

        if (selectedMajor == 0) {
            api.getTimetableBothMajors(requestedTerm, force, cb);
        } else {
            api.getTimetable(requestedTerm, selectedMajor, force, cb);
        }

        api.getProfile(false, pRes -> {
            if (gen != ttGen || acctGen != dataGeneration) {
                return;
            }
            if (pRes != null && pRes.ok && pRes.data != null
                    && pRes.data.hasDualMajor() && !hasSecondMajorClasses) {
                hasSecondMajorClasses = true;
                if (section != SECTION_EXAMS) {
                    renderBodyPreservingScroll();
                }
            }
        });
    }

    private void loadExams(boolean force) {
        final int gen = ++examGen;
        final int acctGen = dataGeneration;
        loadingExams = true;
        examsError = null;
        examsStaleError = "";
        examsLoadedOnce = true;
        if (exams.isEmpty()) {
            if (section == SECTION_EXAMS) {
                renderBody(ANIM_NONE);
            }
        } else {
            syncRefreshBar();
        }

        api.getExamTerms(force, termsRes -> {
            if (gen != examGen || acctGen != dataGeneration) {
                return;
            }
            if (termsRes == null || !termsRes.ok) {
                loadingExams = false;
                examsError = termsRes != null ? termsRes.errorMessage : TdtuM3eStrings.get("error_generic");
                syncRefreshBar();
                if (section == SECTION_EXAMS) {
                    if (!exams.isEmpty()) {
                        if (host != null && force) {
                            host.showToast(examsError);
                        }
                    } else {
                        renderBody(ANIM_NONE);
                    }
                }
                return;
            }
            final String termsStale = termsRes.isStaleFallback() ? termsRes.staleError : "";
            if (termsRes.data == null || termsRes.data.isEmpty()) {
                loadingExams = false;
                examTerms = new ArrayList<>();
                exams = new ArrayList<>();
                showingCachedExams = termsRes.fromCache;
                examsStaleError = termsStale;
                if (force && !termsStale.isEmpty() && section == SECTION_EXAMS && host != null) {
                    host.showToast(termsStale);
                }
                recomputeExamWeekBounds();
                syncRefreshBar();
                if (section == SECTION_EXAMS) {
                    renderBodyPreservingScroll();
                }
                return;
            }
            examTerms = new ArrayList<>(termsRes.data);
            if (!manualExamTermOverride || activeExamTerm == null) {
                activeExamTerm = resolveAutoExamTerm(examTerms);
            }
            if (activeExamTerm == null) {
                loadingExams = false;
                syncRefreshBar();
                if (section == SECTION_EXAMS) {
                    renderBodyPreservingScroll();
                }
                return;
            }
            api.getExams(activeExamTerm.termId, force, exRes -> {
                if (gen != examGen || acctGen != dataGeneration) {
                    return;
                }
                loadingExams = false;
                syncRefreshBar();
                if (exRes != null && exRes.ok && exRes.data != null) {
                    String loadedTermId = activeExamTerm != null && activeExamTerm.termId != null
                            ? activeExamTerm.termId
                            : "";
                    boolean termChanged = lastLoadedExamTermId == null || !loadedTermId.equals(lastLoadedExamTermId);
                    lastLoadedExamTermId = loadedTermId;
                    showingCachedExams = termsRes.fromCache || exRes.fromCache;
                    String exStale = exRes.isStaleFallback() ? exRes.staleError : termsStale;
                    examsStaleError = exStale;
                    if (force && !exStale.isEmpty() && section == SECTION_EXAMS && host != null) {
                        host.showToast(exStale);
                    }
                    exams = new ArrayList<>(exRes.data);
                    if (termChanged) {
                        examWeekMondayIso = null;
                        selectedExamDateIso = null;
                        fsScrollY = 0;
                        examGridAnimateEntrance = true;
                    }
                    recomputeExamWeekBounds();
                    examsError = null;
                    renderBodyPreservingScroll();
                } else {
                    examsError = exRes != null ? exRes.errorMessage : TdtuM3eStrings.get("error_generic");
                    if (section == SECTION_EXAMS) {
                        if (!exams.isEmpty()) {
                            if (host != null && force) {
                                host.showToast(examsError);
                            }
                        } else {
                            renderBody(ANIM_NONE);
                        }
                    }
                }
            });
        });
    }

    private TdtuM3eModels.TermData resolveAutoTimetableTerm() {
        if (terms.isEmpty()) {
            return null;
        }
        List<TdtuM3eModels.WeekData> allWeeks = bundle != null ? bundle.weeks : Collections.<TdtuM3eModels.WeekData>emptyList();
        TdtuM3eModels.TermData resolved = TdtuM3eModels.selectActiveTerm(
                terms,
                allWeeks,
                TdtuTodayScheduleEngine.todayIsoDateVietnam(),
                TdtuRuntimeConfig.m3eDefaultSemester
        );
        return resolved != null ? resolved : terms.get(0);
    }

    private TdtuM3eModels.TermData resolveAutoExamTerm(List<TdtuM3eModels.TermData> list) {
        if (list == null || list.isEmpty()) {
            return null;
        }
        TdtuM3eModels.TermData resolved = TdtuM3eModels.selectActiveTerm(
                list,
                Collections.<TdtuM3eModels.WeekData>emptyList(),
                TdtuTodayScheduleEngine.todayIsoDateVietnam(),
                TdtuRuntimeConfig.m3eDefaultSemester
        );
        return resolved != null ? resolved : list.get(0);
    }

    private void syncActiveWeekToSelectedDate() {
        if (bundle == null || bundle.weeks.isEmpty()) {
            activeWeekIndex = -1;
            return;
        }
        int matched = TdtuM3eModels.findWeekIndexForDate(bundle.weeks, selectedDateIso);
        if (matched >= 0) {
            activeWeekIndex = matched;
            return;
        }
        if (bundle.activeWeekIndex >= 0 && bundle.activeWeekIndex < bundle.weeks.size()) {
            activeWeekIndex = bundle.activeWeekIndex;
        } else {
            activeWeekIndex = 0;
        }
        TdtuM3eModels.WeekData resolved = bundle.weeks.get(activeWeekIndex);
        if (resolved != null && resolved.startIso != null && !resolved.startIso.isEmpty()) {
            String todayIso = TdtuTodayScheduleEngine.todayIsoDateVietnam();
            String endIso = (resolved.endIso != null && !resolved.endIso.isEmpty())
                    ? resolved.endIso
                    : TdtuM3eModels.addDaysToIsoDate(resolved.startIso, 6);
            if (todayIso != null && endIso != null
                    && todayIso.compareTo(resolved.startIso) >= 0
                    && todayIso.compareTo(endIso) <= 0) {
                selectedDateIso = todayIso;
            } else {
                selectedDateIso = resolved.startIso;
            }
        }
    }

    // -------------------------------------------------------------------------
    // Body Dispatcher & Analytics Contexts
    // -------------------------------------------------------------------------

    private static final class WeekContext {
        final String weekStartIso;
        final String todayIso;
        final Map<Integer, List<TdtuM3eModels.ScheduleClassItem>> rawWeekMap;
        final Map<Integer, List<TdtuM3eModels.ScheduleClassItem>> filteredWeekMap;
        final List<TdtuM3eModels.ScheduleClassItem> rawWeekClasses;
        final List<TdtuM3eModels.ScheduleClassItem> filteredWeekClasses;
        final List<TdtuScheduleAnalytics.ClassOverlap> weekOverlaps;
        final Set<TdtuM3eModels.ScheduleClassItem> clashingClasses;
        final List<TdtuScheduleAnalytics.ExamClassClash> weekExamClashes;
        final Map<TdtuM3eModels.ScheduleClassItem, TdtuScheduleAnalytics.ExamClassClash> examClashByClass;

        WeekContext(
                String weekStartIso,
                String todayIso,
                Map<Integer, List<TdtuM3eModels.ScheduleClassItem>> rawWeekMap,
                Map<Integer, List<TdtuM3eModels.ScheduleClassItem>> filteredWeekMap,
                List<TdtuM3eModels.ScheduleClassItem> rawWeekClasses,
                List<TdtuM3eModels.ScheduleClassItem> filteredWeekClasses,
                List<TdtuScheduleAnalytics.ClassOverlap> weekOverlaps,
                Set<TdtuM3eModels.ScheduleClassItem> clashingClasses,
                List<TdtuScheduleAnalytics.ExamClassClash> weekExamClashes,
                Map<TdtuM3eModels.ScheduleClassItem, TdtuScheduleAnalytics.ExamClassClash> examClashByClass
        ) {
            this.weekStartIso = weekStartIso;
            this.todayIso = todayIso;
            this.rawWeekMap = rawWeekMap;
            this.filteredWeekMap = filteredWeekMap;
            this.rawWeekClasses = rawWeekClasses;
            this.filteredWeekClasses = filteredWeekClasses;
            this.weekOverlaps = weekOverlaps;
            this.clashingClasses = clashingClasses;
            this.weekExamClashes = weekExamClashes;
            this.examClashByClass = examClashByClass;
        }
    }

    private static final class ExamContext {
        final String todayIso;
        final String weekMondayIso;
        final Set<String> presentKinds;
        final List<TdtuScheduleAnalytics.ExamOverlap> allExamOverlaps;
        final Map<TdtuM3eModels.ExamItem, TdtuScheduleAnalytics.ExamOverlap> examOverlapByExam;
        final List<TdtuScheduleAnalytics.ExamClassClash> allClassClashes;
        final Map<TdtuM3eModels.ExamItem, TdtuScheduleAnalytics.ExamClassClash> classClashByExam;
        final Set<TdtuM3eModels.ExamItem> clashingExams;
        final List<TdtuM3eModels.ExamItem> filteredAllExams;
        final Map<String, List<TdtuM3eModels.ExamItem>> filteredByDate;
        final List<TdtuM3eModels.ExamItem> datelessFiltered;

        ExamContext(
                String todayIso,
                String weekMondayIso,
                Set<String> presentKinds,
                List<TdtuScheduleAnalytics.ExamOverlap> allExamOverlaps,
                Map<TdtuM3eModels.ExamItem, TdtuScheduleAnalytics.ExamOverlap> examOverlapByExam,
                List<TdtuScheduleAnalytics.ExamClassClash> allClassClashes,
                Map<TdtuM3eModels.ExamItem, TdtuScheduleAnalytics.ExamClassClash> classClashByExam,
                Set<TdtuM3eModels.ExamItem> clashingExams,
                List<TdtuM3eModels.ExamItem> filteredAllExams,
                Map<String, List<TdtuM3eModels.ExamItem>> filteredByDate,
                List<TdtuM3eModels.ExamItem> datelessFiltered
        ) {
            this.todayIso = todayIso;
            this.weekMondayIso = weekMondayIso;
            this.presentKinds = presentKinds;
            this.allExamOverlaps = allExamOverlaps;
            this.examOverlapByExam = examOverlapByExam;
            this.allClassClashes = allClassClashes;
            this.classClashByExam = classClashByExam;
            this.clashingExams = clashingExams;
            this.filteredAllExams = filteredAllExams;
            this.filteredByDate = filteredByDate;
            this.datelessFiltered = datelessFiltered;
        }
    }

    private WeekContext buildWeekContext(TdtuM3eModels.WeekData curWeek, String weekStartIso, String todayIso) {
        Map<Integer, List<TdtuM3eModels.ScheduleClassItem>> rawWeekMap;
        if (curWeek != null) {
            rawWeekMap = TdtuM3eModels.expandClassesForWeek(bundle, curWeek);
        } else {
            Map<Integer, List<TdtuM3eModels.ScheduleClassItem>> tmp = new LinkedHashMap<>();
            for (int d = 0; d < 7; d++) {
                String iso = TdtuM3eModels.addDaysToIsoDate(weekStartIso, d);
                tmp.put(2 + d, TdtuM3eModels.expandClassesForDate(bundle, iso));
            }
            rawWeekMap = tmp;
        }

        List<TdtuM3eModels.ScheduleClassItem> rawAll = new ArrayList<>();
        for (int thu = 2; thu <= 8; thu++) {
            List<TdtuM3eModels.ScheduleClassItem> dayList = rawWeekMap.get(thu);
            if (dayList != null) {
                for (TdtuM3eModels.ScheduleClassItem item : dayList) {
                    if (item != null) {
                        rawAll.add(item);
                    }
                }
            }
        }

        List<TdtuScheduleAnalytics.ClassOverlap> overlaps = TdtuScheduleAnalytics.findClassOverlaps(rawAll);
        Set<TdtuM3eModels.ScheduleClassItem> clashingSet = Collections.newSetFromMap(new IdentityHashMap<>());
        for (TdtuScheduleAnalytics.ClassOverlap ov : overlaps) {
            if (ov.a != null) {
                clashingSet.add(ov.a);
            }
            if (ov.b != null) {
                clashingSet.add(ov.b);
            }
        }

        List<TdtuScheduleAnalytics.ExamClassClash> exClashes = exams.isEmpty()
                ? Collections.emptyList()
                : TdtuScheduleAnalytics.findExamClassOverlaps(exams, rawAll);
        Map<TdtuM3eModels.ScheduleClassItem, TdtuScheduleAnalytics.ExamClassClash> exByClass =
                new IdentityHashMap<>();
        for (TdtuScheduleAnalytics.ExamClassClash cl : exClashes) {
            if (cl.cls != null && !exByClass.containsKey(cl.cls)) {
                exByClass.put(cl.cls, cl);
            }
        }

        Map<Integer, List<TdtuM3eModels.ScheduleClassItem>> filteredMap = new LinkedHashMap<>();
        List<TdtuM3eModels.ScheduleClassItem> filteredAll = new ArrayList<>();
        for (int thu = 2; thu <= 8; thu++) {
            List<TdtuM3eModels.ScheduleClassItem> dayList = rawWeekMap.get(thu);
            List<TdtuM3eModels.ScheduleClassItem> keep = new ArrayList<>();
            if (dayList != null) {
                for (TdtuM3eModels.ScheduleClassItem item : dayList) {
                    if (passesClassFilters(item, clashingSet, exByClass)) {
                        keep.add(item);
                        filteredAll.add(item);
                    }
                }
            }
            filteredMap.put(thu, keep);
        }

        return new WeekContext(
                weekStartIso,
                todayIso,
                rawWeekMap,
                filteredMap,
                rawAll,
                filteredAll,
                overlaps,
                clashingSet,
                exClashes,
                exByClass
        );
    }

    private ExamContext buildExamContext(String todayIso, String weekMondayIso) {
        Set<String> presentKinds = new LinkedHashSet<>();
        for (TdtuM3eModels.ExamItem e : exams) {
            if (e != null) {
                presentKinds.add(TdtuScheduleAnalytics.classifyExamKind(e));
            }
        }
        if (!EXAM_FILTER_ALL.equals(examKindFilter) && !presentKinds.contains(examKindFilter)) {
            examKindFilter = EXAM_FILTER_ALL;
        }

        List<TdtuScheduleAnalytics.ExamOverlap> examOverlaps = TdtuScheduleAnalytics.findExamOverlaps(exams);
        Map<TdtuM3eModels.ExamItem, TdtuScheduleAnalytics.ExamOverlap> overlapByExam = new IdentityHashMap<>();
        Set<TdtuM3eModels.ExamItem> clashingExams = Collections.newSetFromMap(new IdentityHashMap<>());
        for (TdtuScheduleAnalytics.ExamOverlap ov : examOverlaps) {
            if (ov.a != null) {
                clashingExams.add(ov.a);
                if (!overlapByExam.containsKey(ov.a)) {
                    overlapByExam.put(ov.a, ov);
                }
            }
            if (ov.b != null) {
                clashingExams.add(ov.b);
                if (!overlapByExam.containsKey(ov.b)) {
                    overlapByExam.put(ov.b, ov);
                }
            }
        }

        List<TdtuM3eModels.ScheduleClassItem> examDateClasses = new ArrayList<>();
        if (bundle != null && !bundle.classes.isEmpty()) {
            Set<String> expandedDates = new LinkedHashSet<>();
            for (TdtuM3eModels.ExamItem e : exams) {
                if (e == null) {
                    continue;
                }
                String iso = TdtuTodayScheduleEngine.parseTdtuDate(e.dateIso);
                if (iso != null && expandedDates.add(iso)) {
                    examDateClasses.addAll(TdtuM3eModels.expandClassesForDate(bundle, iso));
                }
            }
        }
        List<TdtuScheduleAnalytics.ExamClassClash> classClashes = examDateClasses.isEmpty()
                ? Collections.emptyList()
                : TdtuScheduleAnalytics.findExamClassOverlaps(exams, examDateClasses);
        Map<TdtuM3eModels.ExamItem, TdtuScheduleAnalytics.ExamClassClash> classClashByExam = new IdentityHashMap<>();
        for (TdtuScheduleAnalytics.ExamClassClash cl : classClashes) {
            if (cl.exam != null) {
                clashingExams.add(cl.exam);
                if (!classClashByExam.containsKey(cl.exam)) {
                    classClashByExam.put(cl.exam, cl);
                }
            }
        }

        List<TdtuM3eModels.ExamItem> filteredAll = new ArrayList<>();
        Map<String, List<TdtuM3eModels.ExamItem>> filteredByDate = new LinkedHashMap<>();
        List<TdtuM3eModels.ExamItem> dateless = new ArrayList<>();
        for (TdtuM3eModels.ExamItem e : exams) {
            if (e == null) {
                continue;
            }
            if (!EXAM_FILTER_ALL.equals(examKindFilter)
                    && !examKindFilter.equals(TdtuScheduleAnalytics.classifyExamKind(e))) {
                continue;
            }
            if (conflictsOnly && !clashingExams.contains(e)) {
                continue;
            }
            if (!TdtuScheduleAnalytics.matchesExamQuery(e, searchQuery)) {
                continue;
            }
            filteredAll.add(e);
            String normIso = TdtuTodayScheduleEngine.parseTdtuDate(e.dateIso);
            if (normIso == null) {
                dateless.add(e);
            } else {
                List<TdtuM3eModels.ExamItem> dayList = filteredByDate.get(normIso);
                if (dayList == null) {
                    dayList = new ArrayList<>();
                    filteredByDate.put(normIso, dayList);
                }
                dayList.add(e);
            }
        }

        return new ExamContext(
                todayIso,
                weekMondayIso,
                presentKinds,
                examOverlaps,
                overlapByExam,
                classClashes,
                classClashByExam,
                clashingExams,
                filteredAll,
                filteredByDate,
                dateless
        );
    }

    private boolean passesClassFilters(
            TdtuM3eModels.ScheduleClassItem item,
            Set<TdtuM3eModels.ScheduleClassItem> clashingSet,
            Map<TdtuM3eModels.ScheduleClassItem, TdtuScheduleAnalytics.ExamClassClash> exByClass
    ) {
        if (item == null) {
            return false;
        }
        if (hideAbsent && "absent".equalsIgnoreCase(item.status)) {
            return false;
        }
        if (conflictsOnly && !clashingSet.contains(item) && !exByClass.containsKey(item)) {
            return false;
        }
        return TdtuScheduleAnalytics.matchesClassQuery(item, searchQuery);
    }

    private void renderBody(int animMode) {
        if (bodyCol == null) {
            return;
        }
        if (scrollView != null) {
            scrollView.resetSwipeState();
        }
        cancelCornerAnims();
        syncRefreshBar();
        bodyCol.animate().setListener(null).cancel();
        bodyCol.setAlpha(1f);
        bodyCol.setScaleX(1f);
        bodyCol.setScaleY(1f);
        bodyCol.setTranslationX(0f);
        bodyCol.removeAllViews();

        if (!TdtuM3eSession.isLoggedIn()) {
            bodyCol.addView(buildGuestCard(), M3eComponents.matchWrap());
            return;
        }

        if (section == SECTION_EXAMS) {
            renderExamsSection(animMode);
        } else {
            renderTimetableSection(animMode);
        }

        if (animMode == ANIM_SECTION_SWITCH) {
            applySectionSwitchAnim(bodyCol);
        } else if (weekBodySlot != null && (animMode == ANIM_WEEK_NEXT || animMode == ANIM_WEEK_PREV)) {
            applyWeekSlideAnim(weekBodySlot, animMode == ANIM_WEEK_NEXT ? 1 : -1);
        }
    }

    private void applySectionSwitchAnim(final View target) {
        if (target == null || !M3eMotion.areAnimationsEnabled()) {
            return;
        }
        target.animate().setListener(null).cancel();
        target.setAlpha(0f);
        target.setScaleX(0.97f);
        target.setScaleY(0.97f);
        target.animate()
                .alpha(1f)
                .scaleX(1f)
                .scaleY(1f)
                .setDuration(220L)
                .setInterpolator(M3eMotion.expressiveSpatial())
                .setListener(new AnimatorListenerAdapter() {
                    private boolean done;

                    private void finish() {
                        if (done) {
                            return;
                        }
                        done = true;
                        target.setAlpha(1f);
                        target.setScaleX(1f);
                        target.setScaleY(1f);
                        target.animate().setListener(null);
                    }

                    @Override
                    public void onAnimationCancel(Animator animation) {
                        finish();
                    }

                    @Override
                    public void onAnimationEnd(Animator animation) {
                        finish();
                    }
                })
                .start();
    }

    private void applyWeekSlideAnim(final View target, int direction) {
        if (target == null || !M3eMotion.areAnimationsEnabled()) {
            return;
        }
        target.animate().setListener(null).cancel();
        float shiftPx = (direction >= 0 ? 1 : -1) * M3eComponents.dp(ctx, 28);
        target.setAlpha(0f);
        target.setTranslationX(shiftPx);
        target.animate()
                .alpha(1f)
                .translationX(0f)
                .setDuration(240L)
                .setInterpolator(M3eMotion.expressiveSpatial())
                .setListener(new AnimatorListenerAdapter() {
                    private boolean done;

                    private void finish() {
                        if (done) {
                            return;
                        }
                        done = true;
                        target.setAlpha(1f);
                        target.setTranslationX(0f);
                        target.animate().setListener(null);
                    }

                    @Override
                    public void onAnimationCancel(Animator animation) {
                        finish();
                    }

                    @Override
                    public void onAnimationEnd(Animator animation) {
                        finish();
                    }
                })
                .start();
    }

    // -------------------------------------------------------------------------
    // Agenda Horizontal Day-Swipe Helpers & Scroll Container
    // -------------------------------------------------------------------------

    public static final class DayShiftResult {
        public final String dateIso;
        public final int weekIndex;
        public final boolean changed;

        public DayShiftResult(String dateIso, int weekIndex, boolean changed) {
            this.dateIso = dateIso;
            this.weekIndex = weekIndex;
            this.changed = changed;
        }
    }

    public static DayShiftResult resolveShiftedTimetableDay(
            List<TdtuM3eModels.WeekData> weeks,
            int currentWeekIndex,
            String currentDateIso,
            int deltaDays
    ) {
        if (deltaDays == 0 || currentDateIso == null) {
            return new DayShiftResult(currentDateIso, currentWeekIndex, false);
        }
        String candidate = TdtuM3eModels.addDaysToIsoDate(currentDateIso, deltaDays);
        if (candidate == null) {
            return new DayShiftResult(currentDateIso, currentWeekIndex, false);
        }
        if (weeks == null || weeks.isEmpty()) {
            return new DayShiftResult(candidate, -1, true);
        }
        int matched = TdtuM3eModels.findWeekIndexForDate(weeks, candidate);
        if (matched >= 0) {
            return new DayShiftResult(candidate, matched, true);
        }
        if (deltaDays > 0) {
            for (int i = 0; i < weeks.size(); i++) {
                TdtuM3eModels.WeekData w = weeks.get(i);
                if (w != null && !w.startIso.isEmpty() && w.startIso.compareTo(candidate) > 0) {
                    return new DayShiftResult(w.startIso, i, true);
                }
            }
            return new DayShiftResult(currentDateIso, currentWeekIndex, false);
        }
        for (int i = weeks.size() - 1; i >= 0; i--) {
            TdtuM3eModels.WeekData w = weeks.get(i);
            if (w == null || w.startIso.isEmpty()) {
                continue;
            }
            String endIso = !w.endIso.isEmpty() ? w.endIso : TdtuM3eModels.addDaysToIsoDate(w.startIso, 6);
            if (endIso != null && endIso.compareTo(candidate) < 0) {
                return new DayShiftResult(endIso, i, true);
            }
        }
        return new DayShiftResult(currentDateIso, currentWeekIndex, false);
    }

    public static String resolveShiftedExamDay(
            String currentDateIso,
            String minWeekMondayIso,
            String maxWeekMondayIso,
            int deltaDays
    ) {
        if (deltaDays == 0 || currentDateIso == null) {
            return null;
        }
        String candidate = TdtuM3eModels.addDaysToIsoDate(currentDateIso, deltaDays);
        if (candidate == null) {
            return null;
        }
        if (minWeekMondayIso != null && !minWeekMondayIso.isEmpty()
                && candidate.compareTo(minWeekMondayIso) < 0) {
            return null;
        }
        if (maxWeekMondayIso != null && !maxWeekMondayIso.isEmpty()) {
            String maxSunday = TdtuM3eModels.addDaysToIsoDate(maxWeekMondayIso, 6);
            if (maxSunday != null && candidate.compareTo(maxSunday) > 0) {
                return null;
            }
        }
        return candidate;
    }

    public static int resolveHorizontalSwipeDirection(
            float dxPx,
            float velocityXPxPerSec,
            float commitDistancePx,
            float minFlingVelocityPxPerSec,
            float touchSlopPx
    ) {
        float absDx = Math.abs(dxPx);
        if (absDx <= touchSlopPx) {
            return 0;
        }
        if (absDx >= commitDistancePx) {
            return dxPx < 0f ? 1 : -1;
        }
        if (Math.abs(velocityXPxPerSec) >= minFlingVelocityPxPerSec && (dxPx * velocityXPxPerSec) > 0f) {
            return dxPx < 0f ? 1 : -1;
        }
        return 0;
    }

    private boolean isAgendaSwipeEnabled() {
        return TdtuM3eSession.isLoggedIn()
                && !gridFullscreen
                && viewMode == VIEW_MODE_AGENDA
                && (activeDialog == null || !activeDialog.isShowing())
                && !(section == SECTION_TIMETABLE && bundle == null)
                && !(section == SECTION_EXAMS && exams.isEmpty())
                && !(section == SECTION_EXAMS && examAgendaScope == EXAM_SCOPE_ALL);
    }

    private boolean canShiftAgenda(int direction) {
        if (direction == 0) {
            return false;
        }
        if (section == SECTION_EXAMS) {
            if (examAgendaScope == EXAM_SCOPE_DAY) {
                return resolveShiftedExamDay(
                        selectedExamDateIso, examMinWeekMondayIso, examMaxWeekMondayIso, direction) != null;
            }
            if (examAgendaScope == EXAM_SCOPE_WEEK) {
                if (examWeekMondayIso == null || examWeekMondayIso.isEmpty()) {
                    return false;
                }
                return direction > 0
                        ? (examMaxWeekMondayIso != null && !examMaxWeekMondayIso.isEmpty()
                            && examWeekMondayIso.compareTo(examMaxWeekMondayIso) < 0)
                        : (examMinWeekMondayIso != null && !examMinWeekMondayIso.isEmpty()
                            && examWeekMondayIso.compareTo(examMinWeekMondayIso) > 0);
            }
            return false;
        }
        if (!agendaAllWeek) {
            List<TdtuM3eModels.WeekData> weeks = bundle != null ? bundle.weeks : null;
            return resolveShiftedTimetableDay(weeks, activeWeekIndex, selectedDateIso, direction).changed;
        }
        if (bundle == null || bundle.weeks.isEmpty() || activeWeekIndex < 0) {
            return true;
        }
        return direction > 0 ? activeWeekIndex < bundle.weeks.size() - 1 : activeWeekIndex > 0;
    }

    private boolean performAgendaSwipe(int direction) {
        if (direction == 0) {
            return false;
        }
        if (section == SECTION_EXAMS) {
            if (examAgendaScope == EXAM_SCOPE_DAY) {
                String nextIso = resolveShiftedExamDay(
                        selectedExamDateIso, examMinWeekMondayIso, examMaxWeekMondayIso, direction);
                if (nextIso == null) {
                    return false;
                }
                selectedExamDateIso = nextIso;
                String nextMon = mondayOfIso(nextIso);
                if (nextMon != null && !nextMon.isEmpty()) {
                    examWeekMondayIso = nextMon;
                }
                fsScrollY = 0;
                examGridAnimateEntrance = true;
                renderBody(direction > 0 ? ANIM_WEEK_NEXT : ANIM_WEEK_PREV);
                return true;
            }
            if (examAgendaScope == EXAM_SCOPE_WEEK) {
                String prevMon = examWeekMondayIso;
                shiftExamWeek(direction);
                return prevMon == null ? examWeekMondayIso != null : !prevMon.equals(examWeekMondayIso);
            }
            return false;
        }
        if (!agendaAllWeek) {
            List<TdtuM3eModels.WeekData> weeks = bundle != null ? bundle.weeks : null;
            DayShiftResult res = resolveShiftedTimetableDay(weeks, activeWeekIndex, selectedDateIso, direction);
            if (!res.changed) {
                return false;
            }
            selectedDateIso = res.dateIso;
            activeWeekIndex = res.weekIndex;
            fsScrollY = 0;
            renderBody(direction > 0 ? ANIM_WEEK_NEXT : ANIM_WEEK_PREV);
            return true;
        }
        int prevWeek = activeWeekIndex;
        String prevDate = selectedDateIso;
        shiftWeek(direction);
        return activeWeekIndex != prevWeek
                || (prevDate == null ? selectedDateIso != null : !prevDate.equals(selectedDateIso));
    }

    private final class AgendaSwipeScrollView extends ScrollView {
        private static final int INVALID_POINTER = -1;

        private final int touchSlop;
        private final float minFlingVel;
        private final float edgeSlopPx;
        private final int[] locBuf = new int[2];

        private int activePointerId = INVALID_POINTER;
        private float downX;
        private float downY;
        private float lastDragDx;
        private boolean canGoNext;
        private boolean canGoPrev;
        private boolean swipeArmed;
        private boolean dragging;
        private boolean verticalLocked;
        private VelocityTracker velocityTracker;

        AgendaSwipeScrollView(Context c) {
            super(c);
            ViewConfiguration vc = ViewConfiguration.get(c);
            this.touchSlop = vc.getScaledTouchSlop();
            this.minFlingVel = Math.max(vc.getScaledMinimumFlingVelocity(), M3eComponents.dpF(c, 320f));
            this.edgeSlopPx = M3eComponents.dpF(c, 24f);
        }

        void resetSwipeState() {
            recycleTracker();
            activePointerId = INVALID_POINTER;
            lastDragDx = 0f;
            canGoNext = false;
            canGoPrev = false;
            swipeArmed = false;
            dragging = false;
            verticalLocked = false;
        }

        private void recycleTracker() {
            if (velocityTracker != null) {
                velocityTracker.recycle();
                velocityTracker = null;
            }
        }

        private boolean shouldArmSwipe(MotionEvent ev) {
            if (!isAgendaSwipeEnabled()) {
                return false;
            }
            float x = ev.getX(0);
            int w = getWidth();
            if (w <= 0 || x < edgeSlopPx || x > w - edgeSlopPx) {
                return false;
            }
            float rawX = ev.getRawX();
            float rawY = ev.getRawY();
            if (weekBodySlot == null) {
                return false;
            }
            weekBodySlot.getLocationOnScreen(locBuf);
            if (rawY < locBuf[1]) {
                return false;
            }
            return !hitsHorizontalScrollChild(this, rawX, rawY);
        }

        private boolean hitsHorizontalScrollChild(View v, float rawX, float rawY) {
            if (v == null || v.getVisibility() != View.VISIBLE) {
                return false;
            }
            if (v instanceof HorizontalScrollView) {
                v.getLocationOnScreen(locBuf);
                return rawX >= locBuf[0] && rawX <= locBuf[0] + v.getWidth()
                        && rawY >= locBuf[1] && rawY <= locBuf[1] + v.getHeight();
            }
            if (v instanceof ViewGroup) {
                ViewGroup vg = (ViewGroup) v;
                for (int i = vg.getChildCount() - 1; i >= 0; i--) {
                    if (hitsHorizontalScrollChild(vg.getChildAt(i), rawX, rawY)) {
                        return true;
                    }
                }
            }
            return false;
        }

        private void trackPointerDown(MotionEvent ev) {
            activePointerId = ev.getPointerId(0);
            downX = ev.getX(0);
            downY = ev.getY(0);
            dragging = false;
            verticalLocked = false;
            swipeArmed = shouldArmSwipe(ev);
            recycleTracker();
        }

        private boolean maybeStartDrag(float x, float y) {
            if (!swipeArmed || verticalLocked || dragging) {
                return false;
            }
            float dx = x - downX;
            float dy = y - downY;
            if (Math.abs(dy) > touchSlop && Math.abs(dy) >= Math.abs(dx)) {
                verticalLocked = true;
                return false;
            }
            if (Math.abs(dx) > touchSlop && Math.abs(dx) > Math.abs(dy) * 1.35f) {
                dragging = true;
                canGoNext = canShiftAgenda(1);
                canGoPrev = canShiftAgenda(-1);
                lastDragDx = 0f;
                if (getParent() != null) {
                    getParent().requestDisallowInterceptTouchEvent(true);
                }
                velocityTracker = VelocityTracker.obtain();
                return true;
            }
            return false;
        }

        private void applyDragVisual(float dx) {
            lastDragDx = dx;
            if (weekBodySlot == null || !M3eMotion.areAnimationsEnabled()) {
                return;
            }
            weekBodySlot.animate().setListener(null).cancel();
            boolean canGo = dx < 0f ? canGoNext : canGoPrev;
            float visualDx = canGo
                    ? dx * 0.55f
                    : Math.signum(dx) * Math.min(M3eComponents.dpF(ctx, 28f), Math.abs(dx) * 0.18f);
            float alpha = canGo
                    ? 1f - Math.min(0.28f, Math.abs(dx) / Math.max(1f, getWidth() * 1.4f))
                    : 1f;
            weekBodySlot.setTranslationX(visualDx);
            weekBodySlot.setAlpha(alpha);
        }

        private void springBackBody(boolean animate) {
            final View slot = weekBodySlot;
            if (slot == null) {
                return;
            }
            slot.animate().setListener(null).cancel();
            if (!animate || !M3eMotion.areAnimationsEnabled()) {
                slot.setTranslationX(0f);
                slot.setAlpha(1f);
                return;
            }
            slot.animate()
                    .translationX(0f)
                    .alpha(1f)
                    .setDuration(240L)
                    .setInterpolator(M3eMotion.expressiveSpatial())
                    .setListener(new AnimatorListenerAdapter() {
                        private boolean done;

                        private void finish() {
                            if (done) {
                                return;
                            }
                            done = true;
                            slot.setTranslationX(0f);
                            slot.setAlpha(1f);
                            slot.animate().setListener(null);
                        }

                        @Override
                        public void onAnimationCancel(Animator animation) {
                            finish();
                        }

                        @Override
                        public void onAnimationEnd(Animator animation) {
                            finish();
                        }
                    })
                    .start();
        }

        @Override
        public boolean onInterceptTouchEvent(MotionEvent ev) {
            int action = ev.getActionMasked();
            if (action == MotionEvent.ACTION_DOWN) {
                trackPointerDown(ev);
                return super.onInterceptTouchEvent(ev);
            }
            if (action == MotionEvent.ACTION_MOVE && swipeArmed && !verticalLocked) {
                int idx = ev.findPointerIndex(activePointerId);
                if (idx >= 0 && maybeStartDrag(ev.getX(idx), ev.getY(idx))) {
                    velocityTracker.addMovement(ev);
                    applyDragVisual(ev.getX(idx) - downX);
                    return true;
                }
            } else if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
                resetSwipeState();
            }
            return super.onInterceptTouchEvent(ev);
        }

        @Override
        public boolean onTouchEvent(MotionEvent ev) {
            int action = ev.getActionMasked();
            if (action == MotionEvent.ACTION_DOWN && !dragging) {
                trackPointerDown(ev);
                return super.onTouchEvent(ev);
            }
            if (action == MotionEvent.ACTION_POINTER_UP && dragging) {
                int pointerIndex = ev.getActionIndex();
                if (ev.getPointerId(pointerIndex) == activePointerId) {
                    int newIdx = pointerIndex == 0 ? 1 : 0;
                    if (newIdx < ev.getPointerCount()) {
                        activePointerId = ev.getPointerId(newIdx);
                        downX = ev.getX(newIdx) - lastDragDx;
                        downY = ev.getY(newIdx);
                    } else {
                        activePointerId = INVALID_POINTER;
                    }
                }
                return true;
            }
            if (action == MotionEvent.ACTION_MOVE) {
                int idx = ev.findPointerIndex(activePointerId);
                if (idx >= 0) {
                    float x = ev.getX(idx);
                    float y = ev.getY(idx);
                    if (!dragging && maybeStartDrag(x, y)) {
                        MotionEvent cancel = MotionEvent.obtain(ev);
                        cancel.setAction(MotionEvent.ACTION_CANCEL);
                        super.onTouchEvent(cancel);
                        cancel.recycle();
                        velocityTracker.addMovement(ev);
                        applyDragVisual(x - downX);
                        return true;
                    }
                    if (dragging) {
                        if (velocityTracker != null) {
                            velocityTracker.addMovement(ev);
                        }
                        applyDragVisual(x - downX);
                        return true;
                    }
                } else if (dragging) {
                    return true;
                }
            } else if (action == MotionEvent.ACTION_UP && dragging) {
                int idx = ev.findPointerIndex(activePointerId);
                float dx = idx >= 0 ? ev.getX(idx) - downX : 0f;
                float vx = 0f;
                if (velocityTracker != null) {
                    velocityTracker.addMovement(ev);
                    velocityTracker.computeCurrentVelocity(1000);
                    vx = velocityTracker.getXVelocity(activePointerId);
                }
                resetSwipeState();
                float commitDist = Math.min(
                        M3eComponents.dpF(ctx, 72f),
                        Math.max(M3eComponents.dpF(ctx, 48f), getWidth() * 0.20f));
                int dir = resolveHorizontalSwipeDirection(dx, vx, commitDist, minFlingVel, touchSlop);
                if (dir != 0 && performAgendaSwipe(dir)) {
                    performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
                } else {
                    springBackBody(true);
                }
                return true;
            } else if (action == MotionEvent.ACTION_CANCEL && dragging) {
                resetSwipeState();
                springBackBody(true);
                return true;
            } else if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
                resetSwipeState();
            }
            return super.onTouchEvent(ev);
        }

        @Override
        protected void onDetachedFromWindow() {
            resetSwipeState();
            springBackBody(false);
            super.onDetachedFromWindow();
        }
    }

    // -------------------------------------------------------------------------
    // Timetable Section (Term + Week Strip + Context Bar + Agenda/Grid)
    // -------------------------------------------------------------------------

    private void renderTimetableSection(int animMode) {
        boolean land = M3eComponents.isCompactLandscape(ctx);
        renderTimetableTermRow();
        if (!land) {
            bodyCol.addView(M3eComponents.spacer(ctx, 10));
        }

        String todayIso = TdtuTodayScheduleEngine.todayIsoDateVietnam();
        TdtuM3eModels.WeekData curWeek = getActiveWeekData();
        String weekStartIso = resolveWeekMondayIso(curWeek, selectedDateIso);
        WeekContext wc = buildWeekContext(curWeek, weekStartIso, todayIso);

        if (!(land && viewMode == VIEW_MODE_GRID)) {
            renderTimetableWeekStrip(curWeek, wc);
        }
        renderTimetableContextActionBar(curWeek, wc);

        if (!land && showingCachedTimetable) {
            addCachedHintLine(bodyCol, timetableStaleError,
                    !timetableStaleError.isEmpty() ? v -> loadTimetable(true) : null);
        }

        weekBodySlot = M3eComponents.col(ctx);
        bodyCol.addView(weekBodySlot, M3eComponents.marginLp(
                MATCH, WRAP, 0, M3eComponents.dp(ctx, land ? 2 : 12), 0, 0));
        if (land && showingCachedTimetable) {
            addCachedHintLine(bodyCol, timetableStaleError,
                    !timetableStaleError.isEmpty() ? v -> loadTimetable(true) : null);
        }

        if (loadingTimetable && bundle == null) {
            weekBodySlot.addView(buildLoadingCard(), M3eComponents.matchWrap());
            return;
        }
        if (timetableError != null && bundle == null) {
            weekBodySlot.addView(buildErrorCard(timetableError, v -> loadTimetable(true)), M3eComponents.matchWrap());
            return;
        }

        View conflictBanner = buildConflictBannerForScope(wc);
        if (conflictBanner != null) {
            weekBodySlot.addView(conflictBanner, M3eComponents.marginLp(
                    MATCH, WRAP, 0, 0, 0, M3eComponents.dp(ctx, 12)));
        }

        if (viewMode == VIEW_MODE_AGENDA) {
            boolean stagger = (animMode == ANIM_STAGGER_AGENDA || animMode == ANIM_SECTION_SWITCH);
            renderAgendaView(weekBodySlot, wc, stagger);
        } else {
            renderShiftGridView(weekBodySlot, wc, false, gridFitToViewport);
        }
    }

    private void renderTimetableTermRow() {
        View trailing = null;
        if (hasSecondMajorClasses) {
            LinearLayout majorPill = M3eComponents.hRow(ctx);
            majorPill.setBackground(M3eShapes.pill(scheme.surfaceContainerHigh));
            majorPill.setMinimumHeight(M3eComponents.dp(ctx, 48));
            majorPill.setGravity(Gravity.CENTER_VERTICAL);
            majorPill.setPadding(
                    M3eComponents.dp(ctx, 3), 0,
                    M3eComponents.dp(ctx, 3), 0);
            String m1 = TdtuM3eStrings.get("major_1");
            String m2 = TdtuM3eStrings.get("major_2");
            addMajorSegment(majorPill, !m1.isEmpty() ? m1 : "CN1", 1);
            addMajorSegment(majorPill, !m2.isEmpty() ? m2 : "CN2", 2);
            trailing = majorPill;
        }
        renderTermRow(
                terms,
                activeTerm,
                manualTermOverride,
                "schedule_term_picker",
                M3eIcons.Icon.CALENDAR,
                resolveAutoTimetableTerm(),
                trailing,
                false
        );
    }

    private void renderTermRow(
            final List<TdtuM3eModels.TermData> termList,
            final TdtuM3eModels.TermData currentTerm,
            final boolean manualOverride,
            final String pickerTitleKey,
            final M3eIcons.Icon icon,
            final TdtuM3eModels.TermData autoResolved,
            final View trailingView,
            final boolean isExamRow
    ) {
        LinearLayout row = M3eComponents.hRow(ctx);
        row.setGravity(Gravity.CENTER_VERTICAL);

        String termLabel = currentTerm != null && !currentTerm.displayName.isEmpty()
                ? localizedTermLabel(currentTerm.displayName)
                : TdtuM3eStrings.get(pickerTitleKey);
        final M3eComponents.SplitButton termBtn = new M3eComponents.SplitButton(
                ctx, scheme, M3eComponents.SplitButton.Variant.TONAL, termLabel, icon);
        View.OnClickListener openPicker = v -> {
            if (termList.isEmpty() || (activeDialog != null && activeDialog.isShowing())) {
                return;
            }
            termBtn.setMenuExpanded(true, true);
            List<M3eComponents.SheetOption> opts = new ArrayList<>();
            String autoLabel = autoResolved != null && !autoResolved.displayName.isEmpty()
                    ? TdtuM3eStrings.format("term_auto_resolved", localizedTermLabel(autoResolved.displayName))
                    : TdtuM3eStrings.get("term_auto_option");
            opts.add(new M3eComponents.SheetOption(
                    TERM_AUTO_VALUE,
                    autoLabel,
                    null,
                    null,
                    M3eIcons.Icon.SPARKLE
            ));
            int selectedIdx = -1;
            for (int i = 0; i < termList.size(); i++) {
                TdtuM3eModels.TermData t = termList.get(i);
                if (currentTerm != null && sameTerm(t, currentTerm) && selectedIdx < 0) {
                    selectedIdx = i;
                }
                opts.add(new M3eComponents.SheetOption(
                        String.valueOf(i),
                        localizedTermLabel(t.displayName),
                        t.isCurrent ? TdtuM3eStrings.get("today") : null,
                        null,
                        icon
                ));
            }
            String curVal = !manualOverride ? TERM_AUTO_VALUE
                    : (selectedIdx >= 0 ? String.valueOf(selectedIdx) : TERM_AUTO_VALUE);
            Dialog dlg = M3eComponents.showM3eOptionSheet(
                    ctx, scheme, TdtuM3eStrings.get(pickerTitleKey), opts, curVal,
                    picked -> onTermPicked(picked.value, isExamRow)
            );
            if (dlg != null) {
                activeDialog = dlg;
                dlg.setOnDismissListener(d -> {
                    if (activeDialog == dlg) {
                        activeDialog = null;
                    }
                    termBtn.setMenuExpanded(false, true);
                });
            } else {
                termBtn.setMenuExpanded(false, false);
            }
        };
        termBtn.setOnPrimaryClick(openPicker);
        termBtn.setOnMenuClick(openPicker);

        boolean land = M3eComponents.isCompactLandscape(ctx);
        LinearLayout.LayoutParams termLp = new LinearLayout.LayoutParams(0, WRAP, 1f);
        if (trailingView != null) {
            termLp.rightMargin = M3eComponents.dp(ctx, land ? 6 : 10);
        }
        row.addView(termBtn, termLp);
        if (trailingView != null) {
            row.addView(trailingView, M3eComponents.wrapWrap());
        }

        syncDomainTermRowLayout();
        if (land && compactTermSlot != null) {
            compactTermSlot.removeAllViews();
            compactTermSlot.setVisibility(View.VISIBLE);
            compactTermSlot.addView(row, M3eComponents.matchWrap());
        } else {
            if (compactTermSlot != null) {
                compactTermSlot.removeAllViews();
                compactTermSlot.setVisibility(View.GONE);
            }
            bodyCol.addView(row, M3eComponents.matchWrap());
        }
    }

    private void onTermPicked(String pickedValue, boolean isExamRow) {
        if (TERM_AUTO_VALUE.equals(pickedValue)) {
            manualTermOverride = false;
            manualExamTermOverride = false;
            activeTerm = null;
            activeExamTerm = null;
            bundle = null;
            activeWeekIndex = -1;
            timetableError = null;
            exams.clear();
            examWeekMondayIso = null;
            examMinWeekMondayIso = null;
            examMaxWeekMondayIso = null;
            examsError = null;
            examKindFilter = EXAM_FILTER_ALL;
            String todayIso = TdtuTodayScheduleEngine.todayIsoDateVietnam();
            selectedDateIso = todayIso;
            selectedExamDateIso = todayIso;
            loadTimetable(false);
            if (isExamRow || examsLoadedOnce || section == SECTION_EXAMS) {
                loadExams(false);
            }
            return;
        }
        try {
            int idx = Integer.parseInt(pickedValue);
            if (isExamRow) {
                if (idx >= 0 && idx < examTerms.size()) {
                    TdtuM3eModels.TermData next = examTerms.get(idx);
                    if (!manualExamTermOverride || activeExamTerm == null || !sameTerm(next, activeExamTerm)) {
                        manualExamTermOverride = true;
                        activeExamTerm = next;
                        exams.clear();
                        examWeekMondayIso = null;
                        examMinWeekMondayIso = null;
                        examMaxWeekMondayIso = null;
                        examsError = null;
                        examKindFilter = EXAM_FILTER_ALL;
                        // Cross-sync Timetable term if already loaded.
                        if (!terms.isEmpty()) {
                            TdtuM3eModels.TermData matchedTt =
                                    TdtuM3eModels.matchCorrespondingTerm(terms, next);
                            if (matchedTt != null && !sameTerm(matchedTt, activeTerm)) {
                                manualTermOverride = true;
                                activeTerm = matchedTt;
                                bundle = null;
                                activeWeekIndex = -1;
                                timetableError = null;
                                loadTimetable(false);
                            }
                        }
                        loadExams(false);
                    }
                }
            } else {
                if (idx >= 0 && idx < terms.size()) {
                    TdtuM3eModels.TermData next = terms.get(idx);
                    if (!manualTermOverride || activeTerm == null || !sameTerm(next, activeTerm)) {
                        manualTermOverride = true;
                        activeTerm = next;
                        bundle = null;
                        activeWeekIndex = -1;
                        timetableError = null;
                        // Cross-sync Exam schedule term if already loaded.
                        if (!examTerms.isEmpty()) {
                            TdtuM3eModels.TermData matchedExam =
                                    TdtuM3eModels.matchCorrespondingTerm(examTerms, next);
                            if (matchedExam != null && !sameTerm(matchedExam, activeExamTerm)) {
                                manualExamTermOverride = true;
                                activeExamTerm = matchedExam;
                                exams.clear();
                                examWeekMondayIso = null;
                                examMinWeekMondayIso = null;
                                examMaxWeekMondayIso = null;
                                examsError = null;
                                if (examsLoadedOnce) {
                                    loadExams(false);
                                }
                            }
                        }
                        loadTimetable(false);
                    }
                }
            }
        } catch (NumberFormatException ignored) {
        }
    }

    private void addMajorSegment(LinearLayout parent, String label, int majorVal) {
        boolean active = (selectedMajor == majorVal);
        TextView tv = M3eTypography.tabularText(
                ctx, label, M3eTypography.Role.LABEL_MEDIUM,
                active ? scheme.onPrimary : scheme.onSurfaceVariant
        );
        tv.setGravity(Gravity.CENTER);
        tv.setMinimumHeight(M3eComponents.dp(ctx, 48));
        tv.setPadding(
                M3eComponents.dp(ctx, 12), 0,
                M3eComponents.dp(ctx, 12), 0);
        tv.setBackground(M3eShapes.pill(active ? scheme.primary : Color.TRANSPARENT));
        tv.setClickable(true);
        tv.setFocusable(true);
        tv.setSelected(active);
        M3eMotion.attachSpringPress(tv, 0.92f);
        tv.setOnClickListener(v -> {
            selectedMajor = (selectedMajor == majorVal) ? 0 : majorVal;
            pendingMajorSwitchToast = true;
            loadTimetable(false);
        });
        parent.addView(tv, M3eComponents.wrapWrap());
    }

    private void renderTimetableWeekStrip(TdtuM3eModels.WeekData curWeek, WeekContext wc) {
        boolean hasBoundWeeks = bundle != null && !bundle.weeks.isEmpty() && activeWeekIndex >= 0;
        boolean canPrev = !hasBoundWeeks || activeWeekIndex > 0;
        boolean canNext = !hasBoundWeeks || activeWeekIndex < bundle.weeks.size() - 1;

        String weekTitle = (curWeek != null && !curWeek.label.isEmpty())
                ? curWeek.label
                : formatConciseWeekRange(wc.weekStartIso);

        LinearLayout card = buildWeekStripCard(
                weekTitle,
                canPrev,
                canNext,
                v -> shiftWeek(-1),
                v -> shiftWeek(1),
                wc.weekStartIso,
                wc.todayIso,
                selectedDateIso,
                !(viewMode == VIEW_MODE_AGENDA && agendaAllWeek),
                dayIso -> {
                    List<TdtuM3eModels.ScheduleClassItem> filteredDay =
                            wc.filteredWeekMap.get(TdtuTodayScheduleEngine.isoDateToTdtuThu(dayIso));
                    return filteredDay != null ? Math.min(3, filteredDay.size()) : 0;
                },
                dayIso -> {
                    if (viewMode == VIEW_MODE_GRID) {
                        selectedDateIso = dayIso;
                        renderBodyPreservingScroll();
                    } else {
                        if (!agendaAllWeek && dayIso.equals(selectedDateIso)) {
                            agendaAllWeek = true;
                            lastSelectedDayAnimKey = "";
                        } else {
                            selectedDateIso = dayIso;
                            agendaAllWeek = false;
                        }
                        renderBody(ANIM_STAGGER_AGENDA);
                    }
                }
        );
        bodyCol.addView(card, M3eComponents.matchWrap());
    }

    private void renderTimetableContextActionBar(TdtuM3eModels.WeekData curWeek, WeekContext wc) {
        boolean land = M3eComponents.isCompactLandscape(ctx);
        LinearLayout bar = M3eComponents.hRow(ctx);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        bar.setMinimumHeight(M3eComponents.dp(ctx, 48));

        boolean showTodayJump = !wc.todayIso.equals(selectedDateIso)
                || (curWeek != null && bundle != null
                    && TdtuM3eModels.findWeekIndexForDate(bundle.weeks, wc.todayIso) != activeWeekIndex);

        if (viewMode == VIEW_MODE_AGENDA) {
            LinearLayout scopeGroup = buildM3eConnectedGroup();
            addM3eConnectedSegment(
                    scopeGroup,
                    TdtuM3eStrings.get("schedule_scope_day"),
                    null,
                    !agendaAllWeek,
                    !agendaAllWeek ? scheme.primaryContainer : scheme.surfaceContainerHigh,
                    !agendaAllWeek ? scheme.onPrimaryContainer : scheme.onSurfaceVariant,
                    1f,
                    10,
                    0,
                    2,
                    v -> {
                        if (agendaAllWeek) {
                            agendaAllWeek = false;
                            renderBody(ANIM_STAGGER_AGENDA);
                        }
                    }
            );
            addM3eConnectedSegment(
                    scopeGroup,
                    TdtuM3eStrings.get("schedule_all_week"),
                    null,
                    agendaAllWeek,
                    agendaAllWeek ? scheme.primaryContainer : scheme.surfaceContainerHigh,
                    agendaAllWeek ? scheme.onPrimaryContainer : scheme.onSurfaceVariant,
                    1f,
                    10,
                    1,
                    2,
                    v -> {
                        if (!agendaAllWeek) {
                            agendaAllWeek = true;
                            lastSelectedDayAnimKey = "";
                            renderBody(ANIM_STAGGER_AGENDA);
                        }
                    }
            );
            bar.addView(scopeGroup, new LinearLayout.LayoutParams(0, WRAP, 1f));

            if (showTodayJump) {
                FrameLayout todayBtn = buildTouchPill(
                        TdtuM3eStrings.get("today"),
                        null,
                        scheme.primaryContainer,
                        scheme.onPrimaryContainer,
                        Color.TRANSPARENT,
                        10,
                        v -> jumpTimetableToToday(wc.todayIso)
                );
                LinearLayout.LayoutParams todayLp = new LinearLayout.LayoutParams(WRAP, WRAP);
                todayLp.leftMargin = M3eComponents.dp(ctx, 6);
                bar.addView(todayBtn, todayLp);
                if (!lastTimetableTodayJumpShown) {
                    todayBtn.setVisibility(View.INVISIBLE);
                    M3eMotion.animateReveal(todayBtn, true, -6f, null);
                }
            }
            lastTimetableTodayJumpShown = showTodayJump;
            if (!land) {
                attachViewToggleTo(bar, M3eComponents.dp(ctx, 6));
            }
        } else {
            if (land) {
                boolean hasBoundWeeks = bundle != null && !bundle.weeks.isEmpty() && activeWeekIndex >= 0;
                boolean canPrev = !hasBoundWeeks || activeWeekIndex > 0;
                boolean canNext = !hasBoundWeeks || activeWeekIndex < bundle.weeks.size() - 1;
                LinearLayout navGroup = buildInlineWeekNavGroup(
                        wc.weekStartIso, canPrev, canNext, v -> shiftWeek(-1), v -> shiftWeek(1));
                LinearLayout.LayoutParams navLp = M3eComponents.wrapWrap();
                navLp.rightMargin = M3eComponents.dp(ctx, 8);
                bar.addView(navGroup, navLp);
            }
            LinearLayout gridGroup = buildM3eConnectedGroup();
            if (showTodayJump) {
                addM3eConnectedSegment(
                        gridGroup,
                        TdtuM3eStrings.get("today"),
                        null,
                        false,
                        scheme.primaryContainer,
                        scheme.onPrimaryContainer,
                        1f,
                        10,
                        0,
                        2,
                        v -> jumpTimetableToToday(wc.todayIso)
                );
                if (!lastTimetableTodayJumpShown) {
                    View firstSeg = gridGroup.getChildAt(0);
                    if (firstSeg != null) {
                        firstSeg.setVisibility(View.INVISIBLE);
                        M3eMotion.animateReveal(firstSeg, true, -6f, null);
                    }
                }
            } else {
                String fitLabel = gridFitToViewport
                        ? TdtuM3eStrings.get("schedule_grid_scroll_week")
                        : TdtuM3eStrings.get("schedule_grid_fit_week");
                addM3eConnectedSegment(
                        gridGroup,
                        fitLabel,
                        null,
                        gridFitToViewport,
                        gridFitToViewport ? scheme.primaryContainer : scheme.surfaceContainerHigh,
                        gridFitToViewport ? scheme.onPrimaryContainer : scheme.onSurfaceVariant,
                        1f,
                        10,
                        0,
                        2,
                        v -> {
                            gridFitToViewport = !gridFitToViewport;
                            renderBodyPreservingScroll();
                        }
                );
            }
            lastTimetableTodayJumpShown = showTodayJump;
            String fsLabel = resolveFullscreenButtonLabel();
            addM3eConnectedSegment(
                    gridGroup,
                    fsLabel,
                    M3eIcons.Icon.FULLSCREEN_ENTER,
                    false,
                    scheme.secondaryContainer,
                    scheme.onSecondaryContainer,
                    isNarrowPortrait() ? 1.0f : 1.35f,
                    isNarrowPortrait() ? 6 : 8,
                    1,
                    2,
                    v -> setGridFullscreen(true)
            );
            bar.addView(gridGroup, new LinearLayout.LayoutParams(0, WRAP, 1f));
            if (!land) {
                attachViewToggleTo(bar, M3eComponents.dp(ctx, 8));
            }
        }

        bodyCol.addView(bar, M3eComponents.marginLp(
                MATCH, WRAP, 0, M3eComponents.dp(ctx, land ? 2 : 8), 0, 0));
    }

    private void jumpTimetableToToday(String todayIso) {
        String prevMonday = resolveWeekMondayIso(getActiveWeekData(), selectedDateIso);
        String nextMonday = mondayOfIso(todayIso);
        int anim = ANIM_STAGGER_AGENDA;
        if (prevMonday != null && nextMonday != null && !prevMonday.equals(nextMonday)) {
            anim = nextMonday.compareTo(prevMonday) > 0 ? ANIM_WEEK_NEXT : ANIM_WEEK_PREV;
            fsScrollY = 0;
        }
        selectedDateIso = todayIso;
        agendaAllWeek = false;
        syncActiveWeekToSelectedDate();
        renderBody(anim);
        if (gridFullscreen) {
            renderFullscreenOverlay();
        }
    }

    private void shiftWeek(int deltaWeeks) {
        if (bundle != null && !bundle.weeks.isEmpty() && activeWeekIndex >= 0) {
            int nextIdx = Math.max(0, Math.min(bundle.weeks.size() - 1, activeWeekIndex + deltaWeeks));
            if (nextIdx == activeWeekIndex) {
                return;
            }
            activeWeekIndex = nextIdx;
            fsScrollY = 0;
            TdtuM3eModels.WeekData w = bundle.weeks.get(nextIdx);
            if (w != null && !w.startIso.isEmpty()) {
                selectedDateIso = w.startIso;
            }
            renderBody(deltaWeeks >= 0 ? ANIM_WEEK_NEXT : ANIM_WEEK_PREV);
            if (gridFullscreen) {
                renderFullscreenOverlay();
            }
            return;
        }
        String shifted = TdtuM3eModels.addDaysToIsoDate(selectedDateIso, deltaWeeks * 7);
        if (shifted != null) {
            selectedDateIso = shifted;
            fsScrollY = 0;
            syncActiveWeekToSelectedDate();
            renderBody(deltaWeeks >= 0 ? ANIM_WEEK_NEXT : ANIM_WEEK_PREV);
            if (gridFullscreen) {
                renderFullscreenOverlay();
            }
        }
    }

    // -------------------------------------------------------------------------
    // Shared Compact Week Strip Card (Single-Row Header + 54dp Day Pills)
    // -------------------------------------------------------------------------

    private interface DayCountProvider {
        int getCount(String dayIso);
    }

    private interface DayClickHandler {
        void onDayClick(String dayIso);
    }

    private LinearLayout buildInlineWeekNavGroup(
            String mondayIso,
            boolean canPrev,
            boolean canNext,
            View.OnClickListener onPrev,
            View.OnClickListener onNext
    ) {
        LinearLayout navGroup = M3eComponents.hRow(ctx);
        navGroup.setGravity(Gravity.CENTER_VERTICAL);
        navGroup.setBackground(M3eBlur.createGlassBackground(
                ctx, scheme, scheme.surfaceContainerLow, 20f, true));
        int arrowSize = M3eComponents.dp(ctx, 48);
        navGroup.addView(buildSmallNavBtn(true, canPrev, 48, onPrev),
                new LinearLayout.LayoutParams(arrowSize, arrowSize));
        String range = formatCompactDayMonthRange(mondayIso);
        TextView wTv = M3eTypography.tabularText(
                ctx, range, M3eTypography.Role.LABEL_MEDIUM, scheme.onSurface);
        wTv.setSingleLine(true);
        wTv.setEllipsize(TextUtils.TruncateAt.END);
        wTv.setGravity(Gravity.CENTER);
        wTv.setPadding(M3eComponents.dp(ctx, 2), 0, M3eComponents.dp(ctx, 2), 0);
        navGroup.addView(wTv, M3eComponents.wrapWrap());
        navGroup.addView(buildSmallNavBtn(false, canNext, 48, onNext),
                new LinearLayout.LayoutParams(arrowSize, arrowSize));
        return navGroup;
    }

    private LinearLayout buildWeekStripCard(
            String weekTitle,
            boolean canPrev,
            boolean canNext,
            View.OnClickListener onPrev,
            View.OnClickListener onNext,
            String weekStartIso,
            String todayIso,
            String activeSelectedIso,
            boolean allowDaySelection,
            DayCountProvider countProvider,
            DayClickHandler dayClickHandler
    ) {
        boolean land = M3eComponents.isCompactLandscape(ctx);
        LinearLayout card;
        LinearLayout daysRow;
        if (land) {
            card = M3eComponents.hRow(ctx);
            card.setGravity(Gravity.CENTER_VERTICAL);
            card.setMinimumHeight(M3eComponents.dp(ctx, 48));
            card.setPadding(
                    M3eComponents.dp(ctx, 2), 0,
                    M3eComponents.dp(ctx, 4), 0
            );
            card.setBackground(M3eBlur.createGlassBackground(
                    ctx, scheme, scheme.surfaceContainerLow, 18f, true));

            LinearLayout navGroup = M3eComponents.hRow(ctx);
            navGroup.setGravity(Gravity.CENTER_VERTICAL);

            int arrowSize = M3eComponents.dp(ctx, 48);
            FrameLayout prevBtn = buildSmallNavBtn(true, canPrev, 48, onPrev);
            navGroup.addView(prevBtn, new LinearLayout.LayoutParams(arrowSize, arrowSize));

            String compactRange = formatCompactDayMonthRange(weekStartIso);
            String navLabel = !compactRange.isEmpty() ? compactRange : weekTitle;
            TextView wTv = M3eTypography.tabularText(
                    ctx, navLabel, M3eTypography.Role.LABEL_MEDIUM, scheme.onSurface);
            wTv.setSingleLine(true);
            wTv.setEllipsize(TextUtils.TruncateAt.END);
            wTv.setGravity(Gravity.CENTER);
            wTv.setPadding(0, 0, 0, 0);
            navGroup.addView(wTv, M3eComponents.wrapWrap());

            FrameLayout nextBtn = buildSmallNavBtn(false, canNext, 48, onNext);
            navGroup.addView(nextBtn, new LinearLayout.LayoutParams(arrowSize, arrowSize));

            LinearLayout.LayoutParams navLp = M3eComponents.wrapWrap();
            navLp.rightMargin = M3eComponents.dp(ctx, 2);
            card.addView(navGroup, navLp);

            daysRow = M3eComponents.hRow(ctx);
            daysRow.setGravity(Gravity.CENTER_VERTICAL);
        } else {
            card = M3eComponents.col(ctx);
            card.setPadding(
                    M3eComponents.dp(ctx, 10), M3eComponents.dp(ctx, 6),
                    M3eComponents.dp(ctx, 10), M3eComponents.dp(ctx, 10)
            );
            card.setBackground(M3eBlur.createGlassBackground(
                    ctx, scheme, scheme.surfaceContainerLow, 24f, true));

            LinearLayout navRow = M3eComponents.hRow(ctx);
            navRow.setGravity(Gravity.CENTER_VERTICAL);

            int arrowSize = M3eComponents.dp(ctx, 48);
            FrameLayout prevBtn = buildSmallNavBtn(true, canPrev, 48, onPrev);
            navRow.addView(prevBtn, new LinearLayout.LayoutParams(arrowSize, arrowSize));

            TextView wTv = M3eTypography.tabularText(ctx, weekTitle, M3eTypography.Role.TITLE_SMALL, scheme.onSurface);
            wTv.setSingleLine(true);
            wTv.setEllipsize(TextUtils.TruncateAt.END);
            wTv.setGravity(Gravity.CENTER);
            navRow.addView(wTv, new LinearLayout.LayoutParams(0, WRAP, 1f));

            FrameLayout nextBtn = buildSmallNavBtn(false, canNext, 48, onNext);
            navRow.addView(nextBtn, new LinearLayout.LayoutParams(arrowSize, arrowSize));

            card.addView(navRow, M3eComponents.matchWrap());
            daysRow = M3eComponents.hRow(ctx);
        }
        for (int i = 0; i < 7; i++) {
            final int thu = 2 + i;
            final String dayIso = TdtuM3eModels.addDaysToIsoDate(weekStartIso, i);
            boolean isSelectedDate = allowDaySelection && dayIso != null && dayIso.equals(activeSelectedIso);
            boolean isToday = dayIso != null && dayIso.equals(todayIso);
            int densityCount = dayIso != null ? Math.min(3, Math.max(0, countProvider.getCount(dayIso))) : 0;

            LinearLayout pill = M3eComponents.col(ctx);
            pill.setGravity(Gravity.CENTER);
            pill.setMinimumHeight(M3eComponents.dp(ctx, land ? 48 : 54));
            pill.setPadding(
                    M3eComponents.dp(ctx, 2), M3eComponents.dp(ctx, land ? 0 : 6),
                    M3eComponents.dp(ctx, 2), M3eComponents.dp(ctx, land ? 0 : 6));
            pill.setClickable(true);
            pill.setFocusable(true);
            pill.setSelected(isSelectedDate);

            int bg = isSelectedDate
                    ? scheme.primary
                    : (isToday ? scheme.primaryContainer : Color.TRANSPARENT);
            int fgDay = isSelectedDate
                    ? scheme.onPrimary
                    : (isToday ? scheme.onPrimaryContainer : scheme.onSurfaceVariant);
            int fgNum = isSelectedDate
                    ? scheme.onPrimary
                    : (isToday ? scheme.onPrimaryContainer : scheme.onSurface);

            float targetCornerDp = isSelectedDate ? 24f : 18f;
            GradientDrawable pillBg = M3eShapes.roundedRect(ctx, bg, targetCornerDp);
            pill.setBackground(new RippleDrawable(
                    ColorStateList.valueOf(M3eColorScheme.withAlpha(scheme.onSurface, 26)),
                    pillBg,
                    M3eShapes.roundedRect(ctx, Color.WHITE, targetCornerDp)
            ));

            String shortName = TdtuM3eStrings.dayShort(thu);
            String dayNum = (dayIso != null && dayIso.length() >= 10) ? dayIso.substring(8, 10) : "--";
            if (land) {
                TextView compactTv = M3eTypography.tabularText(
                        ctx, shortName + " " + dayNum, M3eTypography.Role.LABEL_SMALL, fgNum);
                compactTv.setGravity(Gravity.CENTER);
                compactTv.setIncludeFontPadding(false);
                compactTv.setSingleLine(true);
                compactTv.setEllipsize(TextUtils.TruncateAt.END);
                pill.addView(compactTv, M3eComponents.wrapWrap());
            } else {
                TextView dLabel = M3eTypography.text(
                        ctx, shortName, M3eTypography.Role.LABEL_SMALL, fgDay);
                dLabel.setGravity(Gravity.CENTER);
                pill.addView(dLabel, M3eComponents.wrapWrap());

                TextView numTv = M3eTypography.tabularText(ctx, dayNum, M3eTypography.Role.TITLE_SMALL, fgNum);
                numTv.setGravity(Gravity.CENTER);
                pill.addView(numTv, M3eComponents.marginLp(WRAP, WRAP, 0, M3eComponents.dp(ctx, 1), 0, 0));
            }

            String fullDay = TdtuM3eStrings.dayFull(thu);
            String dmy = dayIso != null ? TdtuM3eModels.isoToDmy(dayIso) : "";
            StringBuilder cd = new StringBuilder();
            if (!fullDay.isEmpty()) {
                cd.append(fullDay);
            }
            if (!dmy.isEmpty()) {
                if (cd.length() > 0) {
                    cd.append(' ');
                }
                cd.append(dmy);
            }
            if (isToday) {
                cd.append(", ").append(TdtuM3eStrings.get("today"));
            }
            if (densityCount > 0) {
                cd.append(", ").append(densityCount);
            }
            pill.setContentDescription(cd.toString());

            LinearLayout dotsRow = M3eComponents.hRow(ctx);
            dotsRow.setGravity(Gravity.CENTER);
            int dotSize = M3eComponents.dp(ctx, 4f);
            int dotColor = isSelectedDate ? scheme.onPrimary : (isToday ? scheme.onPrimaryContainer : scheme.primary);
            for (int d = 0; d < densityCount; d++) {
                View dot = new View(ctx);
                dot.setBackground(M3eShapes.pill(dotColor));
                LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(dotSize, dotSize);
                if (d > 0) {
                    dlp.leftMargin = M3eComponents.dp(ctx, 2.5f);
                }
                dotsRow.addView(dot, dlp);
            }
            pill.addView(dotsRow, M3eComponents.marginLp(WRAP, dotSize, 0, M3eComponents.dp(ctx, land ? 2 : 4), 0, 0));

            M3eMotion.attachSpringPress(pill, 0.90f);
            pill.setOnClickListener(v -> {
                if (dayIso != null) {
                    dayClickHandler.onDayClick(dayIso);
                }
            });

            if (isSelectedDate && M3eMotion.areAnimationsEnabled()) {
                String animKey = section + ":" + dayIso;
                if (!animKey.equals(lastSelectedDayAnimKey)) {
                    lastSelectedDayAnimKey = animKey;
                    pill.setScaleX(0.90f);
                    pill.setScaleY(0.90f);
                    pill.animate()
                            .scaleX(1f)
                            .scaleY(1f)
                            .setDuration(280L)
                            .setInterpolator(M3eMotion.bouncyFab())
                            .start();
                    float startR = M3eComponents.dp(ctx, 18f);
                    float endR = M3eComponents.dp(ctx, 24f);
                    pillBg.setCornerRadius(startR);
                    final ValueAnimator[] ref = new ValueAnimator[1];
                    ValueAnimator rAnim = M3eMotion.animateFloat(
                            startR, endR, 240L, M3eMotion.defaultSpatial(),
                            r -> pillBg.setCornerRadius(Math.max(0f, r)),
                            () -> activeCornerAnims.remove(ref[0])
                    );
                    if (rAnim != null) {
                        ref[0] = rAnim;
                        activeCornerAnims.add(rAnim);
                    }
                }
            }

            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, WRAP, 1f);
            if (i > 0) {
                lp.leftMargin = M3eComponents.dp(ctx, 3);
            }
            daysRow.addView(pill, lp);
        }

        if (land) {
            card.addView(daysRow, new LinearLayout.LayoutParams(0, WRAP, 1f));
        } else {
            card.addView(daysRow, M3eComponents.marginLp(MATCH, WRAP, 0, M3eComponents.dp(ctx, 2), 0, 0));
        }
        return card;
    }

    private LinearLayout buildM3eConnectedGroup() {
        LinearLayout group = M3eComponents.hRow(ctx);
        group.setGravity(Gravity.CENTER_VERTICAL);
        group.setMinimumHeight(M3eComponents.dp(ctx, 48));
        return group;
    }

    private void addM3eConnectedSegment(
            LinearLayout parent,
            String label,
            M3eIcons.Icon icon,
            boolean selected,
            int bg,
            int fg,
            float weight,
            int hPadDp,
            int index,
            int count,
            View.OnClickListener onClick
    ) {
        FrameLayout wrap = new FrameLayout(ctx);
        wrap.setMinimumWidth(0);
        wrap.setMinimumHeight(M3eComponents.dp(ctx, 48));
        wrap.setClickable(true);
        wrap.setFocusable(true);
        wrap.setSelected(selected);

        float outer = 20f;
        float inner = 6f;
        float tl;
        float tr;
        float br;
        float bl;
        if (selected || count <= 1) {
            tl = outer;
            tr = outer;
            br = outer;
            bl = outer;
        } else {
            boolean isFirst = (index == 0);
            boolean isLast = (index == count - 1);
            tl = isFirst ? outer : inner;
            bl = isFirst ? outer : inner;
            tr = isLast ? outer : inner;
            br = isLast ? outer : inner;
        }

        LinearLayout seg = M3eComponents.hRow(ctx);
        seg.setGravity(Gravity.CENTER);
        int hPad = M3eComponents.dp(ctx, hPadDp);
        seg.setPadding(hPad, 0, hPad, 0);
        seg.setBackground(new RippleDrawable(
                ColorStateList.valueOf(M3eColorScheme.withAlpha(fg, 28)),
                M3eShapes.asymmetricRect(ctx, bg, tl, tr, br, bl),
                M3eShapes.asymmetricRect(ctx, Color.WHITE, tl, tr, br, bl)
        ));

        if (icon != null) {
            ImageView iv = new ImageView(ctx);
            iv.setImageDrawable(M3eIcons.get(ctx, icon, 15f, fg));
            seg.addView(iv, M3eComponents.marginLp(
                    M3eComponents.dp(ctx, 15), M3eComponents.dp(ctx, 15),
                    0, 0, M3eComponents.dp(ctx, 5), 0));
        }

        TextView tv = M3eTypography.tabularText(ctx, label, M3eTypography.Role.LABEL_MEDIUM, fg);
        M3eTypography.apply(tv, M3eTypography.Role.LABEL_MEDIUM, fg, selected ? 800 : 600);
        tv.setMinimumWidth(0);
        tv.setIncludeFontPadding(false);
        tv.setHorizontallyScrolling(false);
        tv.setMaxLines(1);
        tv.setEllipsize(TextUtils.TruncateAt.END);
        tv.setGravity(Gravity.CENTER);
        seg.addView(tv, M3eComponents.wrapWrap());

        FrameLayout.LayoutParams segLp = new FrameLayout.LayoutParams(
                MATCH, M3eComponents.dp(ctx, 40), Gravity.CENTER);
        wrap.addView(seg, segLp);

        M3eMotion.attachSpringPress(wrap, 0.94f);
        wrap.setOnClickListener(onClick);

        LinearLayout.LayoutParams wrapLp = weight > 0f
                ? new LinearLayout.LayoutParams(0, WRAP, weight)
                : new LinearLayout.LayoutParams(WRAP, WRAP);
        if (index > 0) {
            wrapLp.leftMargin = M3eComponents.dp(ctx, 2);
        }
        parent.addView(wrap, wrapLp);
    }

    // -------------------------------------------------------------------------
    // Conflict & Warning Banners
    // -------------------------------------------------------------------------

    private View buildConflictBannerForScope(WeekContext wc) {
        boolean singleDayScope = (viewMode == VIEW_MODE_AGENDA && !agendaAllWeek);
        List<TdtuScheduleAnalytics.ClassOverlap> scopedOverlaps = new ArrayList<>();
        List<TdtuScheduleAnalytics.ExamClassClash> scopedExamClashes = new ArrayList<>();

        for (TdtuScheduleAnalytics.ClassOverlap ov : wc.weekOverlaps) {
            if (!singleDayScope || (selectedDateIso != null && selectedDateIso.equals(ov.dateIso))) {
                scopedOverlaps.add(ov);
            }
        }
        for (TdtuScheduleAnalytics.ExamClassClash cl : wc.weekExamClashes) {
            if (!singleDayScope || (selectedDateIso != null && selectedDateIso.equals(cl.dateIso))) {
                scopedExamClashes.add(cl);
            }
        }

        if (scopedOverlaps.isEmpty() && scopedExamClashes.isEmpty()) {
            return null;
        }

        List<String> lines = new ArrayList<>();
        if (!scopedOverlaps.isEmpty()) {
            lines.add(TdtuM3eStrings.format("schedule_conflict_banner", scopedOverlaps.size()));
        }
        for (int i = 0; i < Math.min(2, scopedExamClashes.size()); i++) {
            TdtuScheduleAnalytics.ExamClassClash cl = scopedExamClashes.get(i);
            String exName = !cl.exam.courseName.isEmpty() ? cl.exam.courseName : cl.exam.courseCode;
            lines.add(TdtuM3eStrings.format("schedule_exam_clash_badge", exName, cl.fromHm, cl.toHm));
        }
        return buildWarningBanner(lines);
    }

    private View buildExamWarningBanner(ExamContext ec, List<TdtuM3eModels.ExamItem> visibleExams) {
        if (visibleExams == null || visibleExams.isEmpty()) {
            return null;
        }
        Set<TdtuM3eModels.ExamItem> visibleSet = Collections.newSetFromMap(new IdentityHashMap<>());
        for (TdtuM3eModels.ExamItem e : visibleExams) {
            if (e != null) {
                visibleSet.add(e);
            }
        }
        int overlapCount = 0;
        for (TdtuScheduleAnalytics.ExamOverlap ov : ec.allExamOverlaps) {
            if (visibleSet.contains(ov.a) || visibleSet.contains(ov.b)) {
                overlapCount++;
            }
        }
        List<String> lines = new ArrayList<>();
        if (overlapCount > 0) {
            lines.add(TdtuM3eStrings.format("exams_overlap_banner", overlapCount));
        }
        for (TdtuM3eModels.ExamItem e : visibleExams) {
            TdtuScheduleAnalytics.ExamClassClash cl = ec.classClashByExam.get(e);
            if (cl != null && lines.size() < 3) {
                String clsName = !cl.cls.courseName.isEmpty() ? cl.cls.courseName : cl.cls.courseCode;
                lines.add(TdtuM3eStrings.format("schedule_class_clash_badge", clsName, cl.fromHm, cl.toHm));
            }
        }
        return buildWarningBanner(lines);
    }

    private View buildWarningBanner(List<String> lines) {
        if (lines == null || lines.isEmpty()) {
            return null;
        }
        LinearLayout banner = M3eComponents.hRow(ctx);
        banner.setGravity(Gravity.TOP);
        banner.setPadding(
                M3eComponents.dp(ctx, 14), M3eComponents.dp(ctx, 12),
                M3eComponents.dp(ctx, 14), M3eComponents.dp(ctx, 12));
        banner.setBackground(M3eShapes.roundedRect(ctx, scheme.errorContainer, 20f));

        ImageView iv = new ImageView(ctx);
        iv.setImageDrawable(M3eIcons.get(ctx, M3eIcons.Icon.ERROR, 20f, scheme.onErrorContainer));
        banner.addView(iv, M3eComponents.marginLp(
                M3eComponents.dp(ctx, 20), M3eComponents.dp(ctx, 20),
                0, M3eComponents.dp(ctx, 1), M3eComponents.dp(ctx, 10), 0));

        LinearLayout textCol = M3eComponents.col(ctx);
        for (int i = 0; i < lines.size(); i++) {
            TextView tv = M3eTypography.tabularText(
                    ctx,
                    lines.get(i),
                    i == 0 ? M3eTypography.Role.LABEL_LARGE : M3eTypography.Role.BODY_SMALL,
                    scheme.onErrorContainer
            );
            textCol.addView(tv, i == 0
                    ? M3eComponents.matchWrap()
                    : M3eComponents.marginLp(MATCH, WRAP, 0, M3eComponents.dp(ctx, 2), 0, 0));
        }
        banner.addView(textCol, new LinearLayout.LayoutParams(0, WRAP, 1f));
        return banner;
    }

    // -------------------------------------------------------------------------
    // Timetable Agenda View (Single-Day & All-Week)
    // -------------------------------------------------------------------------

    private void renderAgendaView(LinearLayout target, WeekContext wc, boolean stagger) {
        boolean vi = TdtuM3eStrings.isVietnamese();
        int nowMin = TdtuM3eModels.currentMinutesOfDayVietnam();
        List<View> staggerTargets = stagger ? new ArrayList<View>(STAGGER_CAP) : null;

        if (agendaAllWeek) {
            if (wc.rawWeekClasses.isEmpty()) {
                target.addView(buildEmptyCard(TdtuM3eStrings.get("schedule_empty_week")), M3eComponents.matchWrap());
                return;
            }
            if (wc.filteredWeekClasses.isEmpty()) {
                target.addView(buildEmptyCard(TdtuM3eStrings.get("schedule_filter_empty")), M3eComponents.matchWrap());
                return;
            }

            boolean firstSection = true;
            for (int i = 0; i < 7; i++) {
                int thu = 2 + i;
                String dayIso = TdtuM3eModels.addDaysToIsoDate(wc.weekStartIso, i);
                List<TdtuM3eModels.ScheduleClassItem> dayItems = wc.filteredWeekMap.get(thu);
                if (dayItems == null || dayItems.isEmpty()) {
                    continue;
                }
                if (!firstSection) {
                    target.addView(M3eComponents.spacer(ctx, 16));
                }
                firstSection = false;
                boolean isToday = dayIso != null && dayIso.equals(wc.todayIso);
                renderAgendaDaySection(target, dayIso, thu, dayItems, isToday, nowMin, wc, vi, staggerTargets);
            }
            if (staggerTargets != null && !staggerTargets.isEmpty()) {
                M3eMotion.staggerEntrance(staggerTargets, 0L, STAGGER_STEP_MS);
            }
            return;
        }

        int thu = TdtuTodayScheduleEngine.isoDateToTdtuThu(selectedDateIso);
        List<TdtuM3eModels.ScheduleClassItem> rawDay = TdtuM3eModels.expandClassesForDate(bundle, selectedDateIso);
        List<TdtuM3eModels.ScheduleClassItem> filteredDay = new ArrayList<>();
        if (thu >= 2 && thu <= 8 && wc.weekStartIso != null) {
            String expectedIso = TdtuM3eModels.addDaysToIsoDate(wc.weekStartIso, thu - 2);
            if (selectedDateIso != null && selectedDateIso.equals(expectedIso)) {
                List<TdtuM3eModels.ScheduleClassItem> cached = wc.filteredWeekMap.get(thu);
                if (cached != null) {
                    filteredDay.addAll(cached);
                }
            } else {
                for (TdtuM3eModels.ScheduleClassItem c : rawDay) {
                    if (passesClassFilters(c, wc.clashingClasses, wc.examClashByClass)) {
                        filteredDay.add(c);
                    }
                }
            }
        } else {
            for (TdtuM3eModels.ScheduleClassItem c : rawDay) {
                if (passesClassFilters(c, wc.clashingClasses, wc.examClashByClass)) {
                    filteredDay.add(c);
                }
            }
        }

        boolean isToday = selectedDateIso != null && selectedDateIso.equals(wc.todayIso);
        addAgendaDayHeader(target, selectedDateIso, thu, filteredDay.size(), isToday);

        if (rawDay.isEmpty()) {
            target.addView(buildEmptyCard(TdtuM3eStrings.get("schedule_empty_day")), M3eComponents.matchWrap());
            return;
        }
        if (filteredDay.isEmpty()) {
            target.addView(buildEmptyCard(TdtuM3eStrings.get("schedule_filter_empty")), M3eComponents.matchWrap());
            return;
        }

        TdtuM3eModels.ActiveClassState activeState = isToday
                ? TdtuM3eModels.findCurrentOrNextClass(rawDay, nowMin)
                : null;
        M3eComponents.SegmentedListContainer list = new M3eComponents.SegmentedListContainer(ctx, scheme);
        for (final TdtuM3eModels.ScheduleClassItem c : filteredDay) {
            boolean isLive = activeState != null && isSameScheduleSlot(activeState.current, c);
            boolean isNext = activeState != null && !isLive && isSameScheduleSlot(activeState.next, c);
            float liveProgress = isLive ? activeState.progress : 0f;
            boolean clashing = wc.clashingClasses.contains(c);
            TdtuScheduleAnalytics.ExamClassClash exClash = wc.examClashByClass.get(c);
            View row = buildAgendaCardRow(c, isLive, isNext, liveProgress, clashing, exClash, vi);
            list.addRow(row, v -> showClassDetailSheet(c, clashing, exClash, selectedDateIso));
            collectStaggerChild(list, staggerTargets);
        }
        target.addView(list, M3eComponents.matchWrap());
        if (staggerTargets != null && !staggerTargets.isEmpty()) {
            M3eMotion.staggerEntrance(staggerTargets, 0L, STAGGER_STEP_MS);
        }
    }

    private void renderAgendaDaySection(
            LinearLayout target,
            String dayIso,
            int thu,
            List<TdtuM3eModels.ScheduleClassItem> dayItems,
            boolean isToday,
            int nowMin,
            WeekContext wc,
            boolean vi,
            List<View> staggerTargets
    ) {
        addAgendaDayHeader(target, dayIso, thu, dayItems.size(), isToday);
        List<TdtuM3eModels.ScheduleClassItem> rawDay = wc.rawWeekMap.get(thu);
        TdtuM3eModels.ActiveClassState activeState = isToday
                ? TdtuM3eModels.findCurrentOrNextClass(rawDay != null ? rawDay : dayItems, nowMin)
                : null;

        M3eComponents.SegmentedListContainer list = new M3eComponents.SegmentedListContainer(ctx, scheme);
        for (final TdtuM3eModels.ScheduleClassItem c : dayItems) {
            boolean isLive = activeState != null && isSameScheduleSlot(activeState.current, c);
            boolean isNext = activeState != null && !isLive && isSameScheduleSlot(activeState.next, c);
            float liveProgress = isLive ? activeState.progress : 0f;
            boolean clashing = wc.clashingClasses.contains(c);
            TdtuScheduleAnalytics.ExamClassClash exClash = wc.examClashByClass.get(c);
            View row = buildAgendaCardRow(c, isLive, isNext, liveProgress, clashing, exClash, vi);
            list.addRow(row, v -> showClassDetailSheet(c, clashing, exClash, dayIso));
            collectStaggerChild(list, staggerTargets);
        }
        target.addView(list, M3eComponents.matchWrap());
    }

    private void addAgendaDayHeader(LinearLayout target, String dayIso, int thu, int count, boolean isToday) {
        LinearLayout header = M3eComponents.hRow(ctx);
        header.setGravity(Gravity.CENTER_VERTICAL);

        String dmy = TdtuM3eModels.isoToDmy(dayIso);
        String label = (thu >= 2 ? TdtuM3eStrings.dayFull(thu) + " \u00B7 " : "") + dmy;
        TextView dayTv = M3eTypography.tabularText(ctx, label, M3eTypography.Role.TITLE_MEDIUM, scheme.onSurface);
        dayTv.setSingleLine(true);
        dayTv.setEllipsize(TextUtils.TruncateAt.END);
        header.addView(dayTv, new LinearLayout.LayoutParams(0, WRAP, 1f));

        if (isToday) {
            View tPill = buildSmallPill(null, TdtuM3eStrings.get("today"),
                    scheme.primaryContainer, scheme.onPrimaryContainer, false);
            header.addView(tPill, M3eComponents.marginLp(
                    WRAP, WRAP, M3eComponents.dp(ctx, 8), 0, count > 0 ? M3eComponents.dp(ctx, 6) : 0, 0));
        }

        if (count > 0) {
            TextView badge = M3eTypography.tabularText(
                    ctx, String.valueOf(count), M3eTypography.Role.LABEL_MEDIUM, scheme.onSecondaryContainer);
            badge.setPadding(
                    M3eComponents.dp(ctx, 10), M3eComponents.dp(ctx, 3),
                    M3eComponents.dp(ctx, 10), M3eComponents.dp(ctx, 3));
            badge.setBackground(M3eShapes.pill(scheme.secondaryContainer));
            header.addView(badge, M3eComponents.marginLp(
                    WRAP, WRAP, isToday ? 0 : M3eComponents.dp(ctx, 8), 0, 0, 0));
        }

        target.addView(header, M3eComponents.marginLp(
                MATCH, WRAP, M3eComponents.dp(ctx, 4), 0, M3eComponents.dp(ctx, 4), M3eComponents.dp(ctx, 10)));
    }

    private void addPlainSectionHeader(LinearLayout target, String label, int count) {
        LinearLayout header = M3eComponents.hRow(ctx);
        header.setGravity(Gravity.CENTER_VERTICAL);

        TextView titleTv = M3eTypography.text(ctx, label, M3eTypography.Role.TITLE_MEDIUM, scheme.onSurface);
        header.addView(titleTv, new LinearLayout.LayoutParams(0, WRAP, 1f));

        if (count > 0) {
            TextView badge = M3eTypography.tabularText(
                    ctx, String.valueOf(count), M3eTypography.Role.LABEL_MEDIUM, scheme.onSecondaryContainer);
            badge.setPadding(
                    M3eComponents.dp(ctx, 10), M3eComponents.dp(ctx, 3),
                    M3eComponents.dp(ctx, 10), M3eComponents.dp(ctx, 3));
            badge.setBackground(M3eShapes.pill(scheme.secondaryContainer));
            header.addView(badge, M3eComponents.wrapWrap());
        }

        target.addView(header, M3eComponents.marginLp(
                MATCH, WRAP, M3eComponents.dp(ctx, 4), 0, M3eComponents.dp(ctx, 4), M3eComponents.dp(ctx, 10)));
    }

    private static void collectStaggerChild(LinearLayout list, List<View> staggerTargets) {
        if (staggerTargets == null || staggerTargets.size() >= STAGGER_CAP) {
            return;
        }
        int idx = list.getChildCount() - 1;
        if (idx >= 0) {
            staggerTargets.add(list.getChildAt(idx));
        }
    }

    private View buildAgendaCardRow(
            TdtuM3eModels.ScheduleClassItem c,
            boolean isLive,
            boolean isNext,
            float liveProgress,
            boolean isClashing,
            TdtuScheduleAnalytics.ExamClassClash examClash,
            boolean vi
    ) {
        boolean isAbsent = "absent".equalsIgnoreCase(c.status);
        TdtuScheduleAnalytics.SubjectColorSpec colorSpec =
                TdtuScheduleAnalytics.resolveSubjectColor(c.courseCode, c.courseName, subjectColorOverrides);

        LinearLayout row = M3eComponents.hRow(ctx);
        row.setGravity(Gravity.TOP);
        row.setPadding(
                M3eComponents.dp(ctx, 16), M3eComponents.dp(ctx, 14),
                M3eComponents.dp(ctx, 16), M3eComponents.dp(ctx, 14));

        View dot = new View(ctx);
        int dotPx = M3eComponents.dp(ctx, 10);
        dot.setBackground(M3eShapes.pill(isAbsent
                ? M3eColorScheme.withAlpha(colorSpec.dotArgb, 130)
                : colorSpec.dotArgb));
        row.addView(dot, M3eComponents.marginLp(
                dotPx, dotPx, 0, M3eComponents.dp(ctx, 7), M3eComponents.dp(ctx, 12), 0));

        LinearLayout infoCol = M3eComponents.col(ctx);

        FlowRowLayout metaFlow = new FlowRowLayout(ctx, M3eComponents.dp(ctx, 8), M3eComponents.dp(ctx, 4));
        int[] shiftRange = TdtuScheduleAnalytics.shiftRangeForClass(c);
        if (shiftRange != null) {
            String shiftLbl = TdtuScheduleAnalytics.formatShiftLabel(shiftRange[0], shiftRange[1], vi);
            int sBg = isAbsent ? scheme.surfaceContainerHighest : colorSpec.bg(scheme.isDark);
            int sFg = isAbsent ? scheme.onSurfaceVariant : colorSpec.fg(scheme.isDark);
            metaFlow.addView(buildSmallPill(null, shiftLbl, sBg, sFg, true));
        }

        String timeRange = (!c.startTime.isEmpty() ? c.startTime : "--:--")
                + (!c.endTime.isEmpty() ? "\u2013" + c.endTime : "");
        TextView timeTv = M3eTypography.tabularText(
                ctx, timeRange, M3eTypography.Role.LABEL_LARGE,
                isAbsent ? scheme.onSurfaceVariant : scheme.onSurface);
        metaFlow.addView(timeTv);

        if (c.startPeriod > 0) {
            String pLabel = c.periodCount > 1
                    ? TdtuM3eStrings.format("today_period_range", c.startPeriod, c.endPeriod())
                    : TdtuM3eStrings.format("today_period_single", c.startPeriod);
            TextView pTv = M3eTypography.tabularText(
                    ctx, pLabel, M3eTypography.Role.LABEL_SMALL, scheme.onSurfaceVariant);
            metaFlow.addView(pTv);
        }

        if (isLive) {
            metaFlow.addView(buildSmallPill(null, TdtuM3eStrings.get("schedule_live_badge"),
                    scheme.primary, scheme.onPrimary, false));
        } else if (isNext) {
            metaFlow.addView(buildSmallPill(null, TdtuM3eStrings.get("schedule_next_badge"),
                    scheme.tertiaryContainer, scheme.onTertiaryContainer, false));
        }
        infoCol.addView(metaFlow, M3eComponents.matchWrap());

        if (isLive) {
            M3eComponents.WavyProgressView wave = new M3eComponents.WavyProgressView(
                    ctx, M3eComponents.WavyProgressView.Mode.LINEAR);
            wave.setIndeterminate(false);
            wave.setProgress(liveProgress);
            wave.setThicknessDp(2.5f);
            wave.setAmplitudeDp(1.5f);
            wave.setWavelengthDp(20f);
            wave.setIndicatorColor(scheme.primary);
            wave.setTrackColor(M3eColorScheme.withAlpha(scheme.primary, 40));
            infoCol.addView(wave, M3eComponents.marginLp(
                    MATCH, M3eComponents.dp(ctx, 6), 0, M3eComponents.dp(ctx, 8), 0, 0));
        }

        TextView nameTv = M3eTypography.text(
                ctx,
                !c.courseName.isEmpty() ? c.courseName : c.courseCode,
                M3eTypography.Role.TITLE_SMALL,
                isAbsent ? scheme.onSurfaceVariant : scheme.onSurface
        );
        nameTv.setMaxLines(2);
        nameTv.setEllipsize(TextUtils.TruncateAt.END);
        if (isAbsent) {
            nameTv.setPaintFlags(nameTv.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
        }
        infoCol.addView(nameTv, M3eComponents.marginLp(MATCH, WRAP, 0, M3eComponents.dp(ctx, 7), 0, 0));

        FlowRowLayout pills = new FlowRowLayout(ctx, M3eComponents.dp(ctx, 6), M3eComponents.dp(ctx, 6));
        if (!c.room.isEmpty()) {
            pills.addView(buildSmallPill(M3eIcons.Icon.ROOM, c.room,
                    scheme.secondaryContainer, scheme.onSecondaryContainer, true));
            if (showRoomHints) {
                TdtuScheduleAnalytics.RoomInfo rInfo = TdtuScheduleAnalytics.parseRoomInfo(c.room);
                if (rInfo != null) {
                    String hint = rInfo.online ? TdtuM3eStrings.get("schedule_detail_online") : rInfo.label(vi);
                    pills.addView(buildSmallPill(null, hint,
                            scheme.surfaceContainerHigh, scheme.onSurfaceVariant, false));
                }
            }
        }
        if (!c.group.isEmpty() || !c.subGroup.isEmpty()) {
            String grp = !c.group.isEmpty()
                    ? TdtuM3eStrings.format("schedule_group_label", c.group)
                    : "";
            if (!c.subGroup.isEmpty()) {
                String lab = (vi ? "T\u1ED5 " : "Lab ") + c.subGroup;
                grp = grp.isEmpty() ? lab : (grp + " \u00B7 " + lab);
            }
            pills.addView(buildSmallPill(null, grp,
                    scheme.surfaceContainerHigh, scheme.onSurfaceVariant, true));
        }
        if ("makeup".equalsIgnoreCase(c.status)) {
            pills.addView(buildSmallPill(null, TdtuM3eStrings.get("schedule_status_makeup"),
                    scheme.tertiaryContainer, scheme.onTertiaryContainer, false));
        } else if (isAbsent) {
            pills.addView(buildSmallPill(null, TdtuM3eStrings.get("schedule_status_absent"),
                    scheme.errorContainer, scheme.onErrorContainer, false));
        }
        if (isClashing) {
            pills.addView(buildSmallPill(M3eIcons.Icon.ERROR, TdtuM3eStrings.get("schedule_conflict_badge"),
                    scheme.error, scheme.onError, false));
        }
        if (examClash != null) {
            String exName = !examClash.exam.courseName.isEmpty()
                    ? examClash.exam.courseName
                    : examClash.exam.courseCode;
            pills.addView(buildSmallPill(M3eIcons.Icon.EXAM,
                    TdtuM3eStrings.format("schedule_exam_clash_badge", exName, examClash.fromHm, examClash.toHm),
                    scheme.errorContainer, scheme.onErrorContainer, true));
        }
        if (pills.getChildCount() > 0) {
            infoCol.addView(pills, M3eComponents.marginLp(MATCH, WRAP, 0, M3eComponents.dp(ctx, 8), 0, 0));
        }

        if (!c.courseCode.isEmpty()) {
            TextView codeTv = M3eTypography.tabularText(
                    ctx, c.courseCode, M3eTypography.Role.BODY_SMALL, scheme.onSurfaceVariant);
            infoCol.addView(codeTv, M3eComponents.marginLp(MATCH, WRAP, 0, M3eComponents.dp(ctx, 6), 0, 0));
        }

        row.addView(infoCol, new LinearLayout.LayoutParams(0, WRAP, 1f));
        return row;
    }

    // -------------------------------------------------------------------------
    // 5-Shift x 7-Day Grid View (delegates to M3eScheduleGridRenderer)
    // -------------------------------------------------------------------------

    private void renderShiftGridView(
            LinearLayout target,
            final WeekContext wc,
            boolean fullscreen,
            boolean fitToViewport
    ) {
        if (wc.rawWeekClasses.isEmpty()) {
            target.addView(buildEmptyCard(TdtuM3eStrings.get("schedule_empty_week")), M3eComponents.matchWrap());
            return;
        }
        if (wc.filteredWeekClasses.isEmpty()) {
            target.addView(buildEmptyCard(TdtuM3eStrings.get("schedule_filter_empty")), M3eComponents.matchWrap());
            return;
        }

        TdtuScheduleAnalytics.ShiftGridLayout layout =
                TdtuScheduleAnalytics.computeShiftGridLayout(wc.filteredWeekMap, wc.weekStartIso);

        TdtuM3eModels.ScheduleClassItem liveClass = null;
        TdtuM3eModels.ScheduleClassItem nextClass = null;
        if (layout.dayIsos.contains(wc.todayIso)) {
            int todayThu = TdtuTodayScheduleEngine.isoDateToTdtuThu(wc.todayIso);
            List<TdtuM3eModels.ScheduleClassItem> todayFiltered = wc.filteredWeekMap.get(todayThu);
            if (todayFiltered != null && !todayFiltered.isEmpty()) {
                TdtuM3eModels.ActiveClassState activeState = TdtuM3eModels.findCurrentOrNextClass(
                        todayFiltered, TdtuM3eModels.currentMinutesOfDayVietnam());
                liveClass = activeState.current;
                nextClass = activeState.next;
            }
        }

        M3eScheduleGridRenderer.GridOptions options = new M3eScheduleGridRenderer.GridOptions(
                layout,
                wc.todayIso,
                selectedDateIso,
                subjectColorOverrides,
                wc.clashingClasses,
                wc.examClashByClass,
                liveClass,
                nextClass,
                showRoomHints,
                fullscreen,
                fitToViewport
        );

        int containerW = fullscreen
                ? (fullscreenOverlay != null && fullscreenOverlay.getWidth() > 0
                        ? fullscreenOverlay.getWidth() - fullscreenOverlay.getPaddingLeft() - fullscreenOverlay.getPaddingRight()
                        : 0)
                : (bodyCol != null ? bodyCol.getWidth() : 0);

        View gridView = M3eScheduleGridRenderer.buildWeekShiftGrid(
                ctx,
                scheme,
                options,
                containerW,
                new M3eScheduleGridRenderer.Callbacks() {
                    @Override
                    public void onDayHeaderClick(String dateIso) {
                        if (dateIso != null && !dateIso.isEmpty()) {
                            selectedDateIso = dateIso;
                        }
                        renderBodyPreservingScroll();
                    }

                    @Override
                    public void onBlockClick(TdtuM3eModels.ScheduleClassItem item) {
                        if (item == null) {
                            return;
                        }
                        showClassDetailSheet(
                                item,
                                wc.clashingClasses.contains(item),
                                wc.examClashByClass.get(item),
                                item.dateIso
                        );
                    }
                }
        );

        target.addView(gridView, M3eComponents.matchWrap());
    }

    // -------------------------------------------------------------------------
    // Mirrored Exam Section (Term + Clamped Week Strip + Context Bar + Agenda/Grid)
    // -------------------------------------------------------------------------

    private void renderExamsSection(int animMode) {
        boolean land = M3eComponents.isCompactLandscape(ctx);
        ensureTimetableForExams();
        renderExamTermRow();
        if (!land) {
            bodyCol.addView(M3eComponents.spacer(ctx, 10));
        }

        String todayIso = TdtuTodayScheduleEngine.todayIsoDateVietnam();
        recomputeExamWeekBounds();
        String weekMondayIso = examWeekMondayIso != null && !examWeekMondayIso.isEmpty()
                ? examWeekMondayIso
                : mondayOfIso(todayIso);
        ExamContext ec = buildExamContext(todayIso, weekMondayIso);

        if (!(land && viewMode == VIEW_MODE_GRID)) {
            renderExamWeekStrip(ec);
        }
        boolean barHasJump = renderExamsContextActionBar(ec);

        if (!land && showingCachedExams) {
            addCachedHintLine(bodyCol, examsStaleError,
                    !examsStaleError.isEmpty() ? v -> loadExams(true) : null);
        }

        weekBodySlot = M3eComponents.col(ctx);
        bodyCol.addView(weekBodySlot, M3eComponents.marginLp(
                MATCH, WRAP, 0, M3eComponents.dp(ctx, land ? 2 : 12), 0, 0));
        if (land && showingCachedExams) {
            addCachedHintLine(bodyCol, examsStaleError,
                    !examsStaleError.isEmpty() ? v -> loadExams(true) : null);
        }

        if (loadingExams && exams.isEmpty()) {
            weekBodySlot.addView(buildLoadingCard(), M3eComponents.matchWrap());
            return;
        }
        if (examsError != null && exams.isEmpty()) {
            weekBodySlot.addView(buildErrorCard(examsError, v -> loadExams(true)), M3eComponents.matchWrap());
            return;
        }
        if (exams.isEmpty()) {
            weekBodySlot.addView(buildEmptyCard(TdtuM3eStrings.get("exams_empty")), M3eComponents.matchWrap());
            return;
        }

        if (ec.presentKinds.size() > 1) {
            HorizontalScrollView kindHsv = new HorizontalScrollView(ctx);
            kindHsv.setHorizontalScrollBarEnabled(false);
            LinearLayout kindRow = M3eComponents.hRow(ctx);
            kindRow.setGravity(Gravity.CENTER_VERTICAL);
            addExamKindChip(kindRow, EXAM_FILTER_ALL, TdtuM3eStrings.get("exams_filter_all"));
            if (ec.presentKinds.contains("midterm")) {
                addExamKindChip(kindRow, "midterm", TdtuM3eStrings.get("exams_filter_midterm"));
            }
            if (ec.presentKinds.contains("final")) {
                addExamKindChip(kindRow, "final", TdtuM3eStrings.get("exams_filter_final"));
            }
            if (ec.presentKinds.contains("second-final")) {
                addExamKindChip(kindRow, "second-final", TdtuM3eStrings.get("exams_filter_second_final"));
            }
            kindHsv.addView(kindRow, new ViewGroup.LayoutParams(WRAP, WRAP));
            weekBodySlot.addView(kindHsv, M3eComponents.marginLp(
                    MATCH, WRAP, 0, 0, 0, M3eComponents.dp(ctx, 10)));
        }

        if (viewMode == VIEW_MODE_AGENDA) {
            boolean stagger = (animMode == ANIM_STAGGER_AGENDA || animMode == ANIM_SECTION_SWITCH);
            renderExamAgendaView(weekBodySlot, ec, stagger, barHasJump);
        } else {
            renderExamGridView(weekBodySlot, ec, false, gridFitToViewport, barHasJump);
        }
    }

    private void renderExamTermRow() {
        int upcoming = 0;
        for (TdtuM3eModels.ExamItem e : exams) {
            if (e != null && e.daysFromToday >= 0) {
                upcoming++;
            }
        }
        View countPill = null;
        if (upcoming > 0) {
            TextView tv = M3eTypography.tabularText(
                    ctx, TdtuM3eStrings.format("exams_upcoming_count", upcoming),
                    M3eTypography.Role.LABEL_MEDIUM, scheme.onTertiaryContainer);
            tv.setPadding(
                    M3eComponents.dp(ctx, 12), M3eComponents.dp(ctx, 7),
                    M3eComponents.dp(ctx, 12), M3eComponents.dp(ctx, 7));
            tv.setBackground(M3eShapes.pill(scheme.tertiaryContainer));
            countPill = tv;
        }
        renderTermRow(
                examTerms,
                activeExamTerm,
                manualExamTermOverride,
                "exams_term_picker",
                M3eIcons.Icon.EXAM,
                resolveAutoExamTerm(examTerms),
                countPill,
                true
        );
    }

    private void renderExamWeekStrip(ExamContext ec) {
        boolean canPrev = examMinWeekMondayIso != null && ec.weekMondayIso != null
                && ec.weekMondayIso.compareTo(examMinWeekMondayIso) > 0;
        boolean canNext = examMaxWeekMondayIso != null && ec.weekMondayIso != null
                && ec.weekMondayIso.compareTo(examMaxWeekMondayIso) < 0;

        String weekTitle = formatConciseWeekRange(ec.weekMondayIso);
        // Deselect individual day pills whenever examAgendaScope != EXAM_SCOPE_DAY in Agenda mode.
        boolean allowDaySelection = (viewMode == VIEW_MODE_GRID) || (examAgendaScope == EXAM_SCOPE_DAY);

        LinearLayout card = buildWeekStripCard(
                weekTitle,
                canPrev,
                canNext,
                v -> shiftExamWeek(-1),
                v -> shiftExamWeek(1),
                ec.weekMondayIso,
                ec.todayIso,
                selectedExamDateIso,
                allowDaySelection,
                dayIso -> {
                    List<TdtuM3eModels.ExamItem> dayList = ec.filteredByDate.get(dayIso);
                    return dayList != null ? Math.min(3, dayList.size()) : 0;
                },
                dayIso -> {
                    if (viewMode == VIEW_MODE_GRID) {
                        selectedExamDateIso = dayIso;
                        renderBodyPreservingScroll();
                    } else {
                        if (examAgendaScope == EXAM_SCOPE_DAY && dayIso.equals(selectedExamDateIso)) {
                            examAgendaScope = EXAM_SCOPE_WEEK;
                            lastSelectedDayAnimKey = "";
                        } else {
                            selectedExamDateIso = dayIso;
                            examAgendaScope = EXAM_SCOPE_DAY;
                        }
                        renderBody(ANIM_STAGGER_AGENDA);
                    }
                }
        );
        bodyCol.addView(card, M3eComponents.matchWrap());
    }

    private boolean renderExamsContextActionBar(ExamContext ec) {
        boolean land = M3eComponents.isCompactLandscape(ctx);
        LinearLayout bar = M3eComponents.hRow(ctx);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        bar.setMinimumHeight(M3eComponents.dp(ctx, 48));

        String anchorMonday = resolveExamAnchorMonday(ec.todayIso);
        String todayMonday = mondayOfIso(ec.todayIso);
        boolean anchorIsTodayWeek = todayMonday != null && todayMonday.equals(anchorMonday);
        boolean onAnchorWeek = anchorMonday != null && anchorMonday.equals(ec.weekMondayIso);
        boolean showJump = !exams.isEmpty() && (!onAnchorWeek
                || (viewMode == VIEW_MODE_AGENDA && examAgendaScope == EXAM_SCOPE_DAY
                    && anchorIsTodayWeek && !ec.todayIso.equals(selectedExamDateIso)));
        String jumpLabel = anchorIsTodayWeek
                ? TdtuM3eStrings.get("today")
                : TdtuM3eStrings.get("exams_jump_short");

        if (viewMode == VIEW_MODE_AGENDA) {
            LinearLayout scopeGroup = buildM3eConnectedGroup();
            addM3eConnectedSegment(
                    scopeGroup,
                    TdtuM3eStrings.get("schedule_scope_day"),
                    null,
                    examAgendaScope == EXAM_SCOPE_DAY,
                    examAgendaScope == EXAM_SCOPE_DAY ? scheme.primaryContainer : scheme.surfaceContainerHigh,
                    examAgendaScope == EXAM_SCOPE_DAY ? scheme.onPrimaryContainer : scheme.onSurfaceVariant,
                    1f,
                    4,
                    0,
                    3,
                    v -> {
                        if (examAgendaScope != EXAM_SCOPE_DAY) {
                            examAgendaScope = EXAM_SCOPE_DAY;
                            if (selectedExamDateIso == null || selectedExamDateIso.isEmpty()) {
                                selectedExamDateIso = pickDefaultDateInExamWeek(ec.weekMondayIso, ec.todayIso);
                            }
                            renderBody(ANIM_STAGGER_AGENDA);
                        }
                    }
            );
            addM3eConnectedSegment(
                    scopeGroup,
                    TdtuM3eStrings.get("schedule_view_week"),
                    null,
                    examAgendaScope == EXAM_SCOPE_WEEK,
                    examAgendaScope == EXAM_SCOPE_WEEK ? scheme.primaryContainer : scheme.surfaceContainerHigh,
                    examAgendaScope == EXAM_SCOPE_WEEK ? scheme.onPrimaryContainer : scheme.onSurfaceVariant,
                    1f,
                    4,
                    1,
                    3,
                    v -> {
                        if (examAgendaScope != EXAM_SCOPE_WEEK) {
                            examAgendaScope = EXAM_SCOPE_WEEK;
                            lastSelectedDayAnimKey = "";
                            renderBody(ANIM_STAGGER_AGENDA);
                        }
                    }
            );
            addM3eConnectedSegment(
                    scopeGroup,
                    TdtuM3eStrings.get("exams_all_term"),
                    null,
                    examAgendaScope == EXAM_SCOPE_ALL,
                    examAgendaScope == EXAM_SCOPE_ALL ? scheme.primaryContainer : scheme.surfaceContainerHigh,
                    examAgendaScope == EXAM_SCOPE_ALL ? scheme.onPrimaryContainer : scheme.onSurfaceVariant,
                    1.15f,
                    4,
                    2,
                    3,
                    v -> {
                        if (examAgendaScope != EXAM_SCOPE_ALL) {
                            examAgendaScope = EXAM_SCOPE_ALL;
                            lastSelectedDayAnimKey = "";
                            renderBody(ANIM_STAGGER_AGENDA);
                        }
                    }
            );
            bar.addView(scopeGroup, new LinearLayout.LayoutParams(0, WRAP, 1f));

            if (showJump) {
                FrameLayout jumpBtn = buildTouchPill(
                        jumpLabel,
                        null,
                        scheme.primaryContainer,
                        scheme.onPrimaryContainer,
                        Color.TRANSPARENT,
                        8,
                        v -> jumpToExamAnchor(ec.todayIso)
                );
                LinearLayout.LayoutParams jumpLp = new LinearLayout.LayoutParams(WRAP, WRAP);
                jumpLp.leftMargin = M3eComponents.dp(ctx, 6);
                bar.addView(jumpBtn, jumpLp);
                if (!lastExamJumpShown) {
                    jumpBtn.setVisibility(View.INVISIBLE);
                    M3eMotion.animateReveal(jumpBtn, true, -6f, null);
                }
            }
            lastExamJumpShown = showJump;
            if (!land) {
                attachViewToggleTo(bar, M3eComponents.dp(ctx, 6));
            }
        } else {
            if (land) {
                boolean canPrev = examMinWeekMondayIso != null && ec.weekMondayIso != null
                        && ec.weekMondayIso.compareTo(examMinWeekMondayIso) > 0;
                boolean canNext = examMaxWeekMondayIso != null && ec.weekMondayIso != null
                        && ec.weekMondayIso.compareTo(examMaxWeekMondayIso) < 0;
                LinearLayout navGroup = buildInlineWeekNavGroup(
                        ec.weekMondayIso, canPrev, canNext, v -> shiftExamWeek(-1), v -> shiftExamWeek(1));
                LinearLayout.LayoutParams navLp = M3eComponents.wrapWrap();
                navLp.rightMargin = M3eComponents.dp(ctx, 8);
                bar.addView(navGroup, navLp);
            }
            LinearLayout gridGroup = buildM3eConnectedGroup();
            if (showJump) {
                addM3eConnectedSegment(
                        gridGroup,
                        jumpLabel,
                        null,
                        false,
                        scheme.primaryContainer,
                        scheme.onPrimaryContainer,
                        1f,
                        10,
                        0,
                        2,
                        v -> jumpToExamAnchor(ec.todayIso)
                );
                if (!lastExamJumpShown) {
                    View firstSeg = gridGroup.getChildAt(0);
                    if (firstSeg != null) {
                        firstSeg.setVisibility(View.INVISIBLE);
                        M3eMotion.animateReveal(firstSeg, true, -6f, null);
                    }
                }
            } else {
                String fitLabel = gridFitToViewport
                        ? TdtuM3eStrings.get("schedule_grid_scroll_week")
                        : TdtuM3eStrings.get("schedule_grid_fit_week");
                addM3eConnectedSegment(
                        gridGroup,
                        fitLabel,
                        null,
                        gridFitToViewport,
                        gridFitToViewport ? scheme.primaryContainer : scheme.surfaceContainerHigh,
                        gridFitToViewport ? scheme.onPrimaryContainer : scheme.onSurfaceVariant,
                        1f,
                        10,
                        0,
                        2,
                        v -> {
                            gridFitToViewport = !gridFitToViewport;
                            renderBodyPreservingScroll();
                        }
                );
            }
            lastExamJumpShown = showJump;
            String fsLabel = resolveFullscreenButtonLabel();
            addM3eConnectedSegment(
                    gridGroup,
                    fsLabel,
                    M3eIcons.Icon.FULLSCREEN_ENTER,
                    false,
                    scheme.secondaryContainer,
                    scheme.onSecondaryContainer,
                    isNarrowPortrait() ? 1.0f : 1.35f,
                    isNarrowPortrait() ? 6 : 8,
                    1,
                    2,
                    v -> setGridFullscreen(true)
            );
            bar.addView(gridGroup, new LinearLayout.LayoutParams(0, WRAP, 1f));
            if (!land) {
                attachViewToggleTo(bar, M3eComponents.dp(ctx, 8));
            }
        }

        bodyCol.addView(bar, M3eComponents.marginLp(
                MATCH, WRAP, 0, M3eComponents.dp(ctx, land ? 2 : 8), 0, 0));
        return showJump;
    }

    private void renderExamAgendaView(LinearLayout target, ExamContext ec, boolean stagger, boolean barHasJump) {
        List<View> staggerTargets = stagger ? new ArrayList<View>(STAGGER_CAP) : null;
        Map<String, List<TdtuM3eModels.ExamItem>> scopedByDate = new LinkedHashMap<>();
        List<TdtuM3eModels.ExamItem> visibleFlat = new ArrayList<>();
        boolean includeDateless = (examAgendaScope == EXAM_SCOPE_ALL);

        if (examAgendaScope == EXAM_SCOPE_DAY) {
            String key = TdtuTodayScheduleEngine.parseTdtuDate(selectedExamDateIso);
            if (key != null && ec.filteredByDate.containsKey(key)) {
                List<TdtuM3eModels.ExamItem> dayList = ec.filteredByDate.get(key);
                if (dayList != null && !dayList.isEmpty()) {
                    scopedByDate.put(key, dayList);
                    visibleFlat.addAll(dayList);
                }
            }
        } else if (examAgendaScope == EXAM_SCOPE_WEEK) {
            for (int d = 0; d < 7; d++) {
                String iso = TdtuM3eModels.addDaysToIsoDate(ec.weekMondayIso, d);
                if (iso == null) {
                    continue;
                }
                List<TdtuM3eModels.ExamItem> dayList = ec.filteredByDate.get(iso);
                if (dayList != null && !dayList.isEmpty()) {
                    scopedByDate.put(iso, dayList);
                    visibleFlat.addAll(dayList);
                }
            }
        } else {
            List<String> sortedDates = new ArrayList<>(ec.filteredByDate.keySet());
            Collections.sort(sortedDates);
            for (String iso : sortedDates) {
                List<TdtuM3eModels.ExamItem> dayList = ec.filteredByDate.get(iso);
                if (dayList != null && !dayList.isEmpty()) {
                    scopedByDate.put(iso, dayList);
                    visibleFlat.addAll(dayList);
                }
            }
        }
        if (includeDateless && !ec.datelessFiltered.isEmpty()) {
            visibleFlat.addAll(ec.datelessFiltered);
        }

        View banner = buildExamWarningBanner(ec, visibleFlat);
        if (banner != null) {
            target.addView(banner, M3eComponents.marginLp(
                    MATCH, WRAP, 0, 0, 0, M3eComponents.dp(ctx, 12)));
        }

        if (scopedByDate.isEmpty() && (!includeDateless || ec.datelessFiltered.isEmpty())) {
            boolean hasFilters = !searchQuery.trim().isEmpty()
                    || conflictsOnly
                    || !EXAM_FILTER_ALL.equals(examKindFilter);
            if (hasFilters && ec.filteredAllExams.isEmpty()) {
                target.addView(buildEmptyCard(TdtuM3eStrings.get("schedule_filter_empty")), M3eComponents.matchWrap());
                return;
            }
            String emptyMsg = examAgendaScope == EXAM_SCOPE_DAY
                    ? TdtuM3eStrings.get("exams_empty_day")
                    : (examAgendaScope == EXAM_SCOPE_WEEK
                        ? TdtuM3eStrings.get("exams_empty_week")
                        : TdtuM3eStrings.get("exams_empty"));
            boolean hasDatedOutside = !ec.filteredByDate.isEmpty() && examAgendaScope != EXAM_SCOPE_ALL && !barHasJump;
            target.addView(
                    buildExamEmptyCardWithJump(emptyMsg, hasDatedOutside, ec.todayIso),
                    M3eComponents.matchWrap()
            );
            return;
        }

        boolean vi = TdtuM3eStrings.isVietnamese();
        boolean firstSection = true;
        for (Map.Entry<String, List<TdtuM3eModels.ExamItem>> entry : scopedByDate.entrySet()) {
            String dateIso = entry.getKey();
            List<TdtuM3eModels.ExamItem> dayExams = new ArrayList<>(entry.getValue());
            Collections.sort(dayExams, examStartComparator());
            if (!firstSection) {
                target.addView(M3eComponents.spacer(ctx, 16));
            }
            firstSection = false;
            int thu = TdtuTodayScheduleEngine.isoDateToTdtuThu(dateIso);
            boolean isToday = dateIso.equals(ec.todayIso);
            addAgendaDayHeader(target, dateIso, thu, dayExams.size(), isToday);

            M3eComponents.SegmentedListContainer list = new M3eComponents.SegmentedListContainer(ctx, scheme);
            for (final TdtuM3eModels.ExamItem e : dayExams) {
                final TdtuScheduleAnalytics.ExamOverlap exOv = ec.examOverlapByExam.get(e);
                final TdtuScheduleAnalytics.ExamClassClash clsCl = ec.classClashByExam.get(e);
                View row = buildExamAgendaRow(e, exOv, clsCl, vi);
                list.addRow(row, v -> showExamDetailSheet(e, exOv, clsCl));
                collectStaggerChild(list, staggerTargets);
            }
            target.addView(list, M3eComponents.matchWrap());
        }

        if (includeDateless && !ec.datelessFiltered.isEmpty()) {
            if (!firstSection) {
                target.addView(M3eComponents.spacer(ctx, 16));
            }
            addPlainSectionHeader(target, TdtuM3eStrings.get("exams_date_tbd"), ec.datelessFiltered.size());
            M3eComponents.SegmentedListContainer datelessList = new M3eComponents.SegmentedListContainer(ctx, scheme);
            for (final TdtuM3eModels.ExamItem e : ec.datelessFiltered) {
                final TdtuScheduleAnalytics.ExamOverlap exOv = ec.examOverlapByExam.get(e);
                final TdtuScheduleAnalytics.ExamClassClash clsCl = ec.classClashByExam.get(e);
                View row = buildExamAgendaRow(e, exOv, clsCl, vi);
                datelessList.addRow(row, v -> showExamDetailSheet(e, exOv, clsCl));
                collectStaggerChild(datelessList, staggerTargets);
            }
            target.addView(datelessList, M3eComponents.matchWrap());
        }

        if (staggerTargets != null && !staggerTargets.isEmpty()) {
            M3eMotion.staggerEntrance(staggerTargets, 0L, STAGGER_STEP_MS);
        }
    }

    private View buildExamEmptyCardWithJump(String message, boolean showJumpCta, String todayIso) {
        if (!showJumpCta) {
            return buildEmptyCard(message);
        }
        LinearLayout card = M3eComponents.col(ctx);
        card.setGravity(Gravity.CENTER_HORIZONTAL);
        int pad = M3eComponents.dp(ctx, 24);
        card.setPadding(pad, pad, pad, pad);
        card.setBackground(M3eShapes.roundedRect(ctx, scheme.surfaceContainerLow, 28f));

        M3eShapes.ExpressiveShapeView badge = new M3eShapes.ExpressiveShapeView(
                ctx, M3eShapes.ShapeType.ARCH, scheme.secondaryContainer);
        badge.setIcon(M3eIcons.get(ctx, M3eIcons.Icon.EXAM, 26f, scheme.onSecondaryContainer), 0.48f);
        card.addView(badge, new LinearLayout.LayoutParams(
                M3eComponents.dp(ctx, 60), M3eComponents.dp(ctx, 60)));

        TextView tv = M3eTypography.text(ctx, message, M3eTypography.Role.TITLE_SMALL, scheme.onSurfaceVariant);
        tv.setGravity(Gravity.CENTER);
        card.addView(tv, M3eComponents.marginLp(MATCH, WRAP, 0, M3eComponents.dp(ctx, 12), 0, 0));

        String anchorMonday = resolveExamAnchorMonday(todayIso);
        String todayMonday = mondayOfIso(todayIso);
        String ctaLabel = (todayMonday != null && todayMonday.equals(anchorMonday))
                ? TdtuM3eStrings.get("today")
                : TdtuM3eStrings.get("exams_jump_next_week");
        TextView cta = M3eScreenKit.createPillButton(
                ctx, ctaLabel, scheme.primaryContainer, scheme.onPrimaryContainer,
                v -> jumpToExamAnchor(todayIso)
        );
        card.addView(cta, M3eComponents.marginLp(WRAP, WRAP, 0, M3eComponents.dp(ctx, 14), 0, 0));
        return card;
    }

    private View buildExamAgendaRow(
            TdtuM3eModels.ExamItem e,
            TdtuScheduleAnalytics.ExamOverlap examOverlap,
            TdtuScheduleAnalytics.ExamClassClash classClash,
            boolean vi
    ) {
        TdtuScheduleAnalytics.SubjectColorSpec colorSpec =
                TdtuScheduleAnalytics.resolveSubjectColor(e.courseCode, e.courseName, subjectColorOverrides);

        LinearLayout row = M3eComponents.hRow(ctx);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(
                M3eComponents.dp(ctx, 14), M3eComponents.dp(ctx, 14),
                M3eComponents.dp(ctx, 16), M3eComponents.dp(ctx, 14));

        boolean dateless = e.daysFromToday == Integer.MIN_VALUE;
        boolean passed = !dateless && e.daysFromToday < 0;
        boolean neutral = dateless || passed;
        int badgeBg = neutral ? scheme.surfaceContainerHighest
                : (e.daysFromToday <= 3 ? scheme.tertiary : scheme.primaryContainer);
        int badgeFg = neutral ? scheme.onSurfaceVariant
                : (e.daysFromToday <= 3 ? scheme.onTertiary : scheme.onPrimaryContainer);
        M3eShapes.ExpressiveShapeView badge = new M3eShapes.ExpressiveShapeView(
                ctx, M3eShapes.ShapeType.COOKIE_4, badgeBg);
        badge.setLabel(neutral ? "\u2014" : String.valueOf(e.daysFromToday), badgeFg, 16f);
        row.addView(badge, M3eComponents.marginLp(
                M3eComponents.dp(ctx, 48), M3eComponents.dp(ctx, 48),
                0, 0, M3eComponents.dp(ctx, 14), 0));

        LinearLayout col = M3eComponents.col(ctx);

        LinearLayout titleRow = M3eComponents.hRow(ctx);
        titleRow.setGravity(Gravity.CENTER_VERTICAL);
        View colorDot = new View(ctx);
        int dotPx = M3eComponents.dp(ctx, 9);
        colorDot.setBackground(M3eShapes.pill(colorSpec.dotArgb));
        titleRow.addView(colorDot, M3eComponents.marginLp(
                dotPx, dotPx, 0, 0, M3eComponents.dp(ctx, 8), 0));
        TextView title = M3eTypography.text(
                ctx,
                !e.courseName.isEmpty() ? e.courseName : e.courseCode,
                M3eTypography.Role.TITLE_SMALL,
                passed ? scheme.onSurfaceVariant : scheme.onSurface
        );
        title.setMaxLines(2);
        title.setEllipsize(TextUtils.TruncateAt.END);
        titleRow.addView(title, new LinearLayout.LayoutParams(0, WRAP, 1f));
        col.addView(titleRow, M3eComponents.matchWrap());

        // Clock time line ONLY: HH:MM-HH:MM · X min (zero Ca 1-Ca 5 text).
        StringBuilder timeSb = new StringBuilder();
        if (!e.startTime.isEmpty()) {
            timeSb.append(e.startTime);
            if (!e.endTime.isEmpty()) {
                timeSb.append('\u2013').append(e.endTime);
            }
        }
        if (e.durationMin > 0) {
            if (timeSb.length() > 0) {
                timeSb.append(" \u00B7 ");
            }
            timeSb.append(TdtuM3eStrings.format("exams_duration_min", e.durationMin));
        }
        if (timeSb.length() > 0) {
            TextView dtTv = M3eTypography.tabularText(
                    ctx, timeSb.toString(), M3eTypography.Role.LABEL_LARGE,
                    passed ? scheme.onSurfaceVariant : scheme.onSurface);
            col.addView(dtTv, M3eComponents.marginLp(MATCH, WRAP, 0, M3eComponents.dp(ctx, 4), 0, 0));
        }

        String cdText;
        if (dateless) {
            cdText = TdtuM3eStrings.get("unknown");
        } else if (passed) {
            cdText = TdtuM3eStrings.get("exams_countdown_passed");
        } else if (e.daysFromToday == 0) {
            cdText = TdtuM3eStrings.get("exams_countdown_today");
        } else if (e.daysFromToday == 1) {
            cdText = TdtuM3eStrings.get("exams_countdown_tomorrow");
        } else {
            cdText = TdtuM3eStrings.format("exams_countdown_in_days", e.daysFromToday);
        }

        FlowRowLayout pills = new FlowRowLayout(ctx, M3eComponents.dp(ctx, 6), M3eComponents.dp(ctx, 6));
        pills.addView(buildSmallPill(null, cdText,
                neutral ? scheme.surfaceContainerHighest : scheme.tertiaryContainer,
                neutral ? scheme.onSurfaceVariant : scheme.onTertiaryContainer, true));

        String kind = TdtuScheduleAnalytics.classifyExamKind(e);
        String kindLabel = examKindLabel(kind);
        if (!kindLabel.isEmpty()) {
            pills.addView(buildSmallPill(null, kindLabel,
                    colorSpec.bg(scheme.isDark), colorSpec.fg(scheme.isDark), false));
        }
        if (!e.room.isEmpty()) {
            pills.addView(buildSmallPill(M3eIcons.Icon.ROOM, e.room,
                    scheme.secondaryContainer, scheme.onSecondaryContainer, true));
            if (showRoomHints) {
                TdtuScheduleAnalytics.RoomInfo rInfo = TdtuScheduleAnalytics.parseRoomInfo(e.room);
                if (rInfo != null) {
                    String hint = rInfo.online ? TdtuM3eStrings.get("schedule_detail_online") : rInfo.label(vi);
                    pills.addView(buildSmallPill(null, hint,
                            scheme.surfaceContainerHigh, scheme.onSurfaceVariant, false));
                }
            }
        }
        if (!e.stt.isEmpty()) {
            pills.addView(buildSmallPill(null, TdtuM3eStrings.format("exams_stt", e.stt),
                    scheme.surfaceContainerHigh, scheme.onSurface, true));
        }
        if (examOverlap != null) {
            pills.addView(buildSmallPill(M3eIcons.Icon.ERROR, TdtuM3eStrings.get("schedule_conflict_badge"),
                    scheme.error, scheme.onError, false));
        }
        if (classClash != null) {
            String clsName = !classClash.cls.courseName.isEmpty()
                    ? classClash.cls.courseName
                    : classClash.cls.courseCode;
            pills.addView(buildSmallPill(M3eIcons.Icon.ERROR,
                    TdtuM3eStrings.format("schedule_class_clash_badge", clsName, classClash.fromHm, classClash.toHm),
                    scheme.errorContainer, scheme.onErrorContainer, true));
        }
        col.addView(pills, M3eComponents.marginLp(MATCH, WRAP, 0, M3eComponents.dp(ctx, 8), 0, 0));

        row.addView(col, new LinearLayout.LayoutParams(0, WRAP, 1f));
        return row;
    }

    private void renderExamGridView(
            LinearLayout target,
            final ExamContext ec,
            boolean fullscreen,
            boolean fitToViewport,
            boolean barHasJump
    ) {
        if (exams.isEmpty()) {
            target.addView(buildEmptyCard(TdtuM3eStrings.get("exams_empty")), M3eComponents.matchWrap());
            return;
        }
        TdtuScheduleAnalytics.ExamTimeGridLayout layout =
                TdtuScheduleAnalytics.computeExamTimeGridLayout(ec.filteredAllExams, ec.weekMondayIso);

        if (layout.blocks.isEmpty()) {
            boolean hasFilters = !searchQuery.trim().isEmpty()
                    || conflictsOnly
                    || !EXAM_FILTER_ALL.equals(examKindFilter);
            if (hasFilters && ec.filteredAllExams.isEmpty()) {
                target.addView(buildEmptyCard(TdtuM3eStrings.get("schedule_filter_empty")), M3eComponents.matchWrap());
            } else {
                target.addView(
                        buildExamEmptyCardWithJump(
                                TdtuM3eStrings.get("exams_empty_week"),
                                !ec.filteredByDate.isEmpty() && !barHasJump,
                                ec.todayIso
                        ),
                        M3eComponents.matchWrap()
                );
            }
        } else {
            if (!fullscreen) {
                List<TdtuM3eModels.ExamItem> visibleExams = new ArrayList<>(layout.blocks.size());
                for (int i = 0; i < layout.blocks.size(); i++) {
                    TdtuScheduleAnalytics.ExamGridBlock blk = layout.blocks.get(i);
                    if (blk != null && blk.exam != null) {
                        visibleExams.add(blk.exam);
                    }
                }
                View warnBanner = buildExamWarningBanner(ec, visibleExams);
                if (warnBanner != null) {
                    target.addView(warnBanner, M3eComponents.marginLp(
                            MATCH, WRAP, 0, 0, 0, M3eComponents.dp(ctx, 12)));
                }
            }
            boolean shouldAnimate = examGridAnimateEntrance;
            examGridAnimateEntrance = false;
            int nowMinutes = TdtuM3eModels.currentMinutesOfDayVietnam();
            M3eExamGridRenderer.ExamGridOptions options = new M3eExamGridRenderer.ExamGridOptions(
                    layout,
                    ec.todayIso,
                    selectedExamDateIso,
                    nowMinutes,
                    subjectColorOverrides,
                    ec.clashingExams,
                    ec.classClashByExam,
                    showRoomHints,
                    fullscreen,
                    fitToViewport,
                    shouldAnimate
            );

            int containerW = fullscreen
                    ? (fullscreenOverlay != null && fullscreenOverlay.getWidth() > 0
                            ? fullscreenOverlay.getWidth() - fullscreenOverlay.getPaddingLeft() - fullscreenOverlay.getPaddingRight()
                            : 0)
                    : (bodyCol != null ? bodyCol.getWidth() : 0);

            View gridView = M3eExamGridRenderer.buildWeekExamGrid(
                    ctx,
                    scheme,
                    options,
                    containerW,
                    new M3eExamGridRenderer.Callbacks() {
                        @Override
                        public void onDayHeaderClick(String dateIso) {
                            if (dateIso != null && !dateIso.isEmpty()) {
                                selectedExamDateIso = dateIso;
                            }
                            renderBodyPreservingScroll();
                        }

                        @Override
                        public void onExamClick(TdtuM3eModels.ExamItem exam) {
                            if (exam == null) {
                                return;
                            }
                            showExamDetailSheet(
                                    exam,
                                    ec.examOverlapByExam.get(exam),
                                    ec.classClashByExam.get(exam)
                            );
                        }
                    }
            );
            target.addView(gridView, M3eComponents.matchWrap());
        }

        if (!fullscreen && !layout.datelessExams.isEmpty()) {
            target.addView(M3eComponents.spacer(ctx, 16));
            addPlainSectionHeader(target, TdtuM3eStrings.get("exams_date_tbd"), layout.datelessExams.size());
            boolean vi = TdtuM3eStrings.isVietnamese();
            M3eComponents.SegmentedListContainer datelessList = new M3eComponents.SegmentedListContainer(ctx, scheme);
            for (final TdtuM3eModels.ExamItem e : layout.datelessExams) {
                final TdtuScheduleAnalytics.ExamOverlap exOv = ec.examOverlapByExam.get(e);
                final TdtuScheduleAnalytics.ExamClassClash clsCl = ec.classClashByExam.get(e);
                datelessList.addRow(buildExamAgendaRow(e, exOv, clsCl, vi), v -> showExamDetailSheet(e, exOv, clsCl));
            }
            target.addView(datelessList, M3eComponents.matchWrap());
        }
    }

    private void addExamKindChip(LinearLayout parent, final String kind, String label) {
        boolean sel = kind.equals(examKindFilter);
        FrameLayout chip = buildTouchPill(
                label,
                sel ? M3eIcons.Icon.CHECK : null,
                sel ? scheme.primaryContainer : scheme.surfaceContainerHigh,
                sel ? scheme.onPrimaryContainer : scheme.onSurfaceVariant,
                sel ? Color.TRANSPARENT : M3eColorScheme.withAlpha(scheme.outlineVariant, 90),
                12,
                sel,
                v -> {
                    examKindFilter = kind;
                    renderBody(ANIM_NONE);
                    if (gridFullscreen) {
                        renderFullscreenOverlay();
                    }
                }
        );
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(WRAP, WRAP);
        if (parent.getChildCount() > 0) {
            lp.leftMargin = M3eComponents.dp(ctx, 8);
        }
        parent.addView(chip, lp);
    }

    private void shiftExamWeek(int deltaWeeks) {
        if (examWeekMondayIso == null || examWeekMondayIso.isEmpty()) {
            recomputeExamWeekBounds();
        }
        String candidate = TdtuM3eModels.addDaysToIsoDate(examWeekMondayIso, deltaWeeks * 7);
        if (candidate == null) {
            return;
        }
        if (examMinWeekMondayIso != null && !examMinWeekMondayIso.isEmpty()
                && candidate.compareTo(examMinWeekMondayIso) < 0) {
            candidate = examMinWeekMondayIso;
        }
        if (examMaxWeekMondayIso != null && !examMaxWeekMondayIso.isEmpty()
                && candidate.compareTo(examMaxWeekMondayIso) > 0) {
            candidate = examMaxWeekMondayIso;
        }
        if (candidate.equals(examWeekMondayIso)) {
            return;
        }
        examWeekMondayIso = candidate;
        fsScrollY = 0;
        examGridAnimateEntrance = true;
        selectedExamDateIso = pickDefaultDateInExamWeek(candidate, TdtuTodayScheduleEngine.todayIsoDateVietnam());
        renderBody(deltaWeeks >= 0 ? ANIM_WEEK_NEXT : ANIM_WEEK_PREV);
        if (gridFullscreen) {
            renderFullscreenOverlay();
        }
    }

    private void jumpToExamAnchor(String todayIso) {
        String prevMonday = examWeekMondayIso;
        String anchor = resolveExamAnchorMonday(todayIso);
        if (anchor == null || anchor.isEmpty()) {
            anchor = mondayOfIso(todayIso);
        }
        int anim = ANIM_STAGGER_AGENDA;
        if (prevMonday != null && anchor != null && !prevMonday.equals(anchor)) {
            anim = anchor.compareTo(prevMonday) > 0 ? ANIM_WEEK_NEXT : ANIM_WEEK_PREV;
            fsScrollY = 0;
            examGridAnimateEntrance = true;
        }
        examWeekMondayIso = anchor;
        selectedExamDateIso = pickDefaultDateInExamWeek(anchor, todayIso);
        if (examAgendaScope == EXAM_SCOPE_ALL) {
            examAgendaScope = EXAM_SCOPE_WEEK;
        }
        renderBody(anim);
        if (gridFullscreen) {
            renderFullscreenOverlay();
        }
    }

    private void recomputeExamWeekBounds() {
        String todayIso = TdtuTodayScheduleEngine.todayIsoDateVietnam();
        String todayMonday = mondayOfIso(todayIso);
        String minMon = todayMonday;
        String maxMon = todayMonday;
        for (TdtuM3eModels.ExamItem e : exams) {
            if (e == null) {
                continue;
            }
            String iso = TdtuTodayScheduleEngine.parseTdtuDate(e.dateIso);
            if (iso == null) {
                continue;
            }
            String mon = mondayOfIso(iso);
            if (mon == null || mon.isEmpty()) {
                continue;
            }
            if (minMon == null || minMon.isEmpty() || mon.compareTo(minMon) < 0) {
                minMon = mon;
            }
            if (maxMon == null || maxMon.isEmpty() || mon.compareTo(maxMon) > 0) {
                maxMon = mon;
            }
        }
        examMinWeekMondayIso = minMon;
        examMaxWeekMondayIso = maxMon;
        String anchor = resolveExamAnchorMonday(todayIso);
        if (anchor == null || anchor.isEmpty()) {
            anchor = todayMonday;
        }
        if (examWeekMondayIso == null || examWeekMondayIso.isEmpty()) {
            examWeekMondayIso = anchor;
        } else if (examMinWeekMondayIso != null && !examMinWeekMondayIso.isEmpty()
                && examWeekMondayIso.compareTo(examMinWeekMondayIso) < 0) {
            examWeekMondayIso = examMinWeekMondayIso;
        } else if (examMaxWeekMondayIso != null && !examMaxWeekMondayIso.isEmpty()
                && examWeekMondayIso.compareTo(examMaxWeekMondayIso) > 0) {
            examWeekMondayIso = examMaxWeekMondayIso;
        }
        String sundayIso = TdtuM3eModels.addDaysToIsoDate(examWeekMondayIso, 6);
        boolean selOutOfBounds = selectedExamDateIso == null || selectedExamDateIso.isEmpty()
                || (examWeekMondayIso != null && selectedExamDateIso.compareTo(examWeekMondayIso) < 0)
                || (sundayIso != null && selectedExamDateIso.compareTo(sundayIso) > 0);
        if (selOutOfBounds) {
            selectedExamDateIso = pickDefaultDateInExamWeek(examWeekMondayIso, todayIso);
        }
    }

    private String resolveExamAnchorMonday(String todayIso) {
        String anchor = TdtuScheduleAnalytics.findDefaultExamWeekMonday(exams, todayIso);
        if (anchor == null || anchor.isEmpty()) {
            return mondayOfIso(todayIso);
        }
        return anchor;
    }

    private String pickDefaultDateInExamWeek(String mondayIso, String todayIso) {
        if (mondayIso == null || mondayIso.isEmpty()) {
            return todayIso;
        }
        String sundayIso = TdtuM3eModels.addDaysToIsoDate(mondayIso, 6);
        if (todayIso != null && todayIso.compareTo(mondayIso) >= 0
                && (sundayIso == null || todayIso.compareTo(sundayIso) <= 0)) {
            return todayIso;
        }
        String earliest = null;
        for (TdtuM3eModels.ExamItem e : exams) {
            if (e == null) {
                continue;
            }
            String iso = TdtuTodayScheduleEngine.parseTdtuDate(e.dateIso);
            if (iso != null && iso.compareTo(mondayIso) >= 0
                    && (sundayIso == null || iso.compareTo(sundayIso) <= 0)) {
                if (earliest == null || iso.compareTo(earliest) < 0) {
                    earliest = iso;
                }
            }
        }
        return earliest != null ? earliest : mondayIso;
    }

    // -------------------------------------------------------------------------
    // Fullscreen Grid Overlay
    // -------------------------------------------------------------------------

    private void syncFullscreenA11yMask(boolean fullScreen) {
        if (rootFrame == null) {
            return;
        }
        if (fullScreen) {
            for (int i = 0; i < rootFrame.getChildCount(); i++) {
                View child = rootFrame.getChildAt(i);
                if (child == null || child == fullscreenOverlay) {
                    continue;
                }
                if (!savedFullscreenA11y.containsKey(child)) {
                    savedFullscreenA11y.put(child, child.getImportantForAccessibility());
                }
                if (child.getImportantForAccessibility() != View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS) {
                    child.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
                }
            }
        } else {
            for (int i = 0; i < rootFrame.getChildCount(); i++) {
                View child = rootFrame.getChildAt(i);
                if (child == null || child == fullscreenOverlay) {
                    continue;
                }
                Integer prev = savedFullscreenA11y.remove(child);
                int restore = prev != null
                        ? prev
                        : (child == topScrim
                                ? View.IMPORTANT_FOR_ACCESSIBILITY_NO
                                : View.IMPORTANT_FOR_ACCESSIBILITY_AUTO);
                if (child.getImportantForAccessibility() != restore) {
                    child.setImportantForAccessibility(restore);
                }
            }
            for (Map.Entry<View, Integer> entry : savedFullscreenA11y.entrySet()) {
                View v = entry.getKey();
                Integer prev = entry.getValue();
                if (v != null && prev != null && v.getImportantForAccessibility() != prev) {
                    v.setImportantForAccessibility(prev);
                }
            }
            savedFullscreenA11y.clear();
        }
    }

    private void setGridFullscreen(boolean enter) {
        if (fullscreenOverlay == null || enter == gridFullscreen) {
            return;
        }
        gridFullscreen = enter;
        fullscreenOverlay.animate().setListener(null).cancel();
        M3eBlur.applyViewBlur(scrollView, ctx, enter);

        if (enter) {
            syncFullscreenA11yMask(true);
            applyFullscreenPadding();
            renderFullscreenOverlay();
            fullscreenOverlay.setVisibility(View.VISIBLE);
            if (fullScreenChromeListener != null) {
                fullScreenChromeListener.onFullScreenChanged(true);
            }
            if (M3eMotion.areAnimationsEnabled()) {
                fullscreenOverlay.setAlpha(0f);
                fullscreenOverlay.setScaleX(0.94f);
                fullscreenOverlay.setScaleY(0.94f);
                fullscreenOverlay.animate()
                        .alpha(1f)
                        .scaleX(1f)
                        .scaleY(1f)
                        .setDuration(260L)
                        .setInterpolator(M3eMotion.expressiveSpatial())
                        .setListener(new AnimatorListenerAdapter() {
                            private boolean done;

                            private void finish() {
                                if (done) {
                                    return;
                                }
                                done = true;
                                fullscreenOverlay.setAlpha(1f);
                                fullscreenOverlay.setScaleX(1f);
                                fullscreenOverlay.setScaleY(1f);
                                fullscreenOverlay.animate().setListener(null);
                                if (gridFullscreen && scrollView != null) {
                                    scrollView.setVisibility(View.INVISIBLE);
                                }
                            }

                            @Override
                            public void onAnimationCancel(Animator animation) {
                                finish();
                            }

                            @Override
                            public void onAnimationEnd(Animator animation) {
                                finish();
                            }
                        })
                        .start();
            } else {
                fullscreenOverlay.setAlpha(1f);
                fullscreenOverlay.setScaleX(1f);
                fullscreenOverlay.setScaleY(1f);
                if (scrollView != null) {
                    scrollView.setVisibility(View.INVISIBLE);
                }
            }
        } else {
            if (scrollView != null) {
                scrollView.setVisibility(View.VISIBLE);
            }
            syncFullscreenA11yMask(false);
            if (fullScreenChromeListener != null) {
                fullScreenChromeListener.onFullScreenChanged(false);
            }
            if (M3eMotion.areAnimationsEnabled()) {
                fullscreenOverlay.animate()
                        .alpha(0f)
                        .scaleX(0.94f)
                        .scaleY(0.94f)
                        .setDuration(200L)
                        .setInterpolator(M3eMotion.defaultEffects())
                        .setListener(new AnimatorListenerAdapter() {
                            private boolean done;

                            private void finish() {
                                if (done) {
                                    return;
                                }
                                done = true;
                                fullscreenOverlay.setVisibility(View.GONE);
                                if (fullscreenToolbarBlur != null) {
                                    fullscreenToolbarBlur.detachBackdropSource();
                                    fullscreenToolbarBlur = null;
                                }
                                fullscreenOverlay.removeAllViews();
                                fullscreenOverlay.setAlpha(1f);
                                fullscreenOverlay.setScaleX(1f);
                                fullscreenOverlay.setScaleY(1f);
                                fullscreenOverlay.animate().setListener(null);
                            }

                            @Override
                            public void onAnimationCancel(Animator animation) {
                                finish();
                            }

                            @Override
                            public void onAnimationEnd(Animator animation) {
                                finish();
                            }
                        })
                        .start();
            } else {
                fullscreenOverlay.setVisibility(View.GONE);
                if (fullscreenToolbarBlur != null) {
                    fullscreenToolbarBlur.detachBackdropSource();
                    fullscreenToolbarBlur = null;
                }
                fullscreenOverlay.removeAllViews();
                fullscreenOverlay.setAlpha(1f);
                fullscreenOverlay.setScaleX(1f);
                fullscreenOverlay.setScaleY(1f);
            }
        }
    }

    private void exitFullscreenImmediate() {
        boolean wasOpen = gridFullscreen;
        gridFullscreen = false;
        fsScrollY = 0;
        if (activeFsScroll != null && pendingFsScrollRestore != null) {
            activeFsScroll.removeCallbacks(pendingFsScrollRestore);
            pendingFsScrollRestore = null;
        }
        activeFsScroll = null;
        if (scrollView != null) {
            scrollView.setVisibility(View.VISIBLE);
        }
        syncFullscreenA11yMask(false);
        M3eBlur.applyViewBlur(scrollView, ctx, false);
        if (fullscreenOverlay != null) {
            fullscreenOverlay.animate().setListener(null).cancel();
            fullscreenOverlay.setVisibility(View.GONE);
            if (fullscreenToolbarBlur != null) {
                fullscreenToolbarBlur.detachBackdropSource();
                fullscreenToolbarBlur = null;
            }
            fullscreenOverlay.removeAllViews();
            fullscreenOverlay.setAlpha(1f);
            fullscreenOverlay.setScaleX(1f);
            fullscreenOverlay.setScaleY(1f);
        }
        if (wasOpen && fullScreenChromeListener != null) {
            fullScreenChromeListener.onFullScreenChanged(false);
        }
    }

    private void renderFullscreenOverlay() {
        if (fullscreenOverlay == null) {
            return;
        }
        if (activeFsScroll != null) {
            if (pendingFsScrollRestore != null) {
                activeFsScroll.removeCallbacks(pendingFsScrollRestore);
                pendingFsScrollRestore = null;
            }
            fsScrollY = activeFsScroll.getScrollY();
            activeFsScroll = null;
        }
        if (fullscreenToolbarBlur != null) {
            fullscreenToolbarBlur.detachBackdropSource();
            fullscreenToolbarBlur = null;
        }
        fullscreenOverlay.removeAllViews();

        FrameLayout container = new FrameLayout(ctx);
        String todayIso = TdtuTodayScheduleEngine.todayIsoDateVietnam();

        boolean isExams = (section == SECTION_EXAMS);
        boolean canPrev;
        boolean canNext;
        String rangeLabel;
        View.OnClickListener onPrev;
        View.OnClickListener onNext;

        if (isExams) {
            recomputeExamWeekBounds();
            String monday = examWeekMondayIso != null && !examWeekMondayIso.isEmpty()
                    ? examWeekMondayIso
                    : mondayOfIso(todayIso);
            canPrev = examMinWeekMondayIso != null && monday != null
                    && monday.compareTo(examMinWeekMondayIso) > 0;
            canNext = examMaxWeekMondayIso != null && monday != null
                    && monday.compareTo(examMaxWeekMondayIso) < 0;
            rangeLabel = formatCompactDayMonthRange(monday);
            onPrev = v -> shiftExamWeek(-1);
            onNext = v -> shiftExamWeek(1);
        } else {
            TdtuM3eModels.WeekData curWeek = getActiveWeekData();
            String monday = resolveWeekMondayIso(curWeek, selectedDateIso);
            boolean hasBoundWeeks = bundle != null && !bundle.weeks.isEmpty() && activeWeekIndex >= 0;
            canPrev = !hasBoundWeeks || activeWeekIndex > 0;
            canNext = !hasBoundWeeks || activeWeekIndex < bundle.weeks.size() - 1;
            rangeLabel = formatCompactDayMonthRange(monday);
            onPrev = v -> shiftWeek(-1);
            onNext = v -> shiftWeek(1);
        }

        // Floating 48dp MD3E toolbar wrapped in a clipped 24dp blur surface
        FrameLayout toolbarWrap = new FrameLayout(ctx);
        toolbarWrap.setElevation(M3eComponents.dpF(ctx, 8f));
        toolbarWrap.setOutlineProvider(new ViewOutlineProvider() {
            @Override
            public void getOutline(View view, Outline outline) {
                if (view.getWidth() > 0 && view.getHeight() > 0) {
                    outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(), M3eComponents.dpF(ctx, 24f));
                }
            }
        });
        toolbarWrap.setClipToOutline(true);

        M3eBackdropBlurView toolbarBlur = new M3eBackdropBlurView(ctx);
        toolbarWrap.addView(toolbarBlur, new FrameLayout.LayoutParams(MATCH, MATCH));

        LinearLayout toolbar = M3eComponents.hRow(ctx);
        toolbar.setGravity(Gravity.CENTER_VERTICAL);
        toolbar.setMinimumHeight(M3eComponents.dp(ctx, 48));
        toolbar.setPadding(
                M3eComponents.dp(ctx, 2), 0,
                M3eComponents.dp(ctx, 2), 0
        );
        if (M3eBlur.isEnabled()) {
            toolbar.setBackground(null);
            toolbarBlur.updateStyle(scheme, scheme.surfaceContainerHigh, 24f, true);
        } else {
            toolbarBlur.updateStyle(scheme, scheme.surfaceContainerHigh, 24f, true);
            toolbar.setBackground(M3eBlur.createGlassBackground(
                    ctx, scheme, scheme.surfaceContainerHigh, 24f, true));
        }
        toolbarWrap.addView(toolbar, new FrameLayout.LayoutParams(MATCH, MATCH));

        int btnSize = M3eComponents.dp(ctx, 48);
        FrameLayout exitBtn = buildIconButton(
                M3eIcons.Icon.FULLSCREEN_EXIT,
                TdtuM3eStrings.get("schedule_grid_exit_fullscreen"),
                v -> setGridFullscreen(false)
        );
        toolbar.addView(exitBtn, new LinearLayout.LayoutParams(btnSize, btnSize));

        LinearLayout weekNav = M3eComponents.hRow(ctx);
        weekNav.setGravity(Gravity.CENTER);
        weekNav.addView(buildSmallNavBtn(true, canPrev, onPrev), new LinearLayout.LayoutParams(btnSize, btnSize));

        boolean narrowFs = isNarrowPortrait();
        TextView rangeTv = M3eTypography.tabularText(ctx, rangeLabel, M3eTypography.Role.LABEL_LARGE, scheme.onSurface);
        rangeTv.setSingleLine(true);
        rangeTv.setEllipsize(TextUtils.TruncateAt.END);
        rangeTv.setGravity(Gravity.CENTER);
        rangeTv.setPadding(0, 0, 0, 0);
        if (narrowFs) {
            rangeTv.setLetterSpacing(-0.02f);
        }
        weekNav.addView(rangeTv, new LinearLayout.LayoutParams(0, WRAP, 1f));

        weekNav.addView(buildSmallNavBtn(false, canNext, onNext), new LinearLayout.LayoutParams(btnSize, btnSize));
        toolbar.addView(weekNav, new LinearLayout.LayoutParams(0, btnSize, 1f));

        String fitLabel = gridFitToViewport
                ? TdtuM3eStrings.get("schedule_grid_scroll_week")
                : TdtuM3eStrings.get("schedule_grid_fit_week");
        FrameLayout fitBtn = buildTouchPill(
                fitLabel,
                null,
                gridFitToViewport ? scheme.primaryContainer : scheme.secondaryContainer,
                gridFitToViewport ? scheme.onPrimaryContainer : scheme.onSecondaryContainer,
                Color.TRANSPARENT,
                narrowFs ? 8 : 10,
                v -> {
                    gridFitToViewport = !gridFitToViewport;
                    renderBodyPreservingScroll();
                }
        );
        toolbar.addView(fitBtn, M3eComponents.wrapWrap());

        ScrollView fsScroll = new ScrollView(ctx);
        activeFsScroll = fsScroll;
        fsScroll.setVerticalScrollBarEnabled(false);
        fsScroll.setFillViewport(false);
        fsScroll.setClipToPadding(false);
        boolean landFs = M3eComponents.isCompactLandscape(ctx);
        fsScroll.setPadding(0, M3eComponents.dp(ctx, landFs ? 50 : 56), 0, M3eComponents.dp(ctx, landFs ? 4 : 8));
        LinearLayout fsBody = M3eComponents.col(ctx);

        if (isExams) {
            if (loadingExams && exams.isEmpty()) {
                fsBody.addView(buildLoadingCard(), M3eComponents.matchWrap());
            } else if (examsError != null && exams.isEmpty()) {
                fsBody.addView(buildErrorCard(examsError, v -> loadExams(true)), M3eComponents.matchWrap());
            } else {
                String monday = examWeekMondayIso != null && !examWeekMondayIso.isEmpty()
                        ? examWeekMondayIso
                        : mondayOfIso(todayIso);
                ExamContext ec = buildExamContext(todayIso, monday);
                renderExamGridView(fsBody, ec, true, gridFitToViewport, false);
            }
        } else {
            if (loadingTimetable && bundle == null) {
                fsBody.addView(buildLoadingCard(), M3eComponents.matchWrap());
            } else if (timetableError != null && bundle == null) {
                fsBody.addView(buildErrorCard(timetableError, v -> loadTimetable(true)), M3eComponents.matchWrap());
            } else {
                TdtuM3eModels.WeekData curWeek = getActiveWeekData();
                String monday = resolveWeekMondayIso(curWeek, selectedDateIso);
                WeekContext wc = buildWeekContext(curWeek, monday, todayIso);
                renderShiftGridView(fsBody, wc, true, gridFitToViewport);
            }
        }

        if (fsScrollY > 0) {
            final int targetY = fsScrollY;
            pendingFsScrollRestore = () -> {
                pendingFsScrollRestore = null;
                if (activeFsScroll == fsScroll) {
                    fsScroll.scrollTo(0, targetY);
                }
            };
            fsScroll.post(pendingFsScrollRestore);
        }

        M3eBlur.BackdropSourceLayout fsBackdropSource = new M3eBlur.BackdropSourceLayout(ctx);
        fsScroll.addView(fsBody, new FrameLayout.LayoutParams(MATCH, WRAP));
        fsBackdropSource.addView(fsScroll, new FrameLayout.LayoutParams(MATCH, MATCH));
        if (M3eBlur.isEnabled()) {
            toolbarBlur.setBackdropSource(fsBackdropSource);
            fullscreenToolbarBlur = toolbarBlur;
        } else {
            fullscreenToolbarBlur = null;
        }
        container.addView(fsBackdropSource, new FrameLayout.LayoutParams(MATCH, MATCH));
        container.addView(toolbarWrap, new FrameLayout.LayoutParams(MATCH, M3eComponents.dp(ctx, 48), Gravity.TOP));
        fullscreenOverlay.addView(container, new FrameLayout.LayoutParams(MATCH, MATCH));
    }

    // -------------------------------------------------------------------------
    // Detail Bottom Sheets & 2x5 Subject Color Picker
    // -------------------------------------------------------------------------

    private void showClassDetailSheet(
            final TdtuM3eModels.ScheduleClassItem c,
            boolean isClashing,
            TdtuScheduleAnalytics.ExamClassClash examClash,
            String dateIsoOverride
    ) {
        if (activeDialog != null && activeDialog.isShowing()) {
            return;
        }
        boolean vi = TdtuM3eStrings.isVietnamese();
        LinearLayout box = M3eComponents.col(ctx);

        List<String> warnings = new ArrayList<>();
        if (isClashing) {
            warnings.add(TdtuM3eStrings.get("schedule_conflict_badge"));
        }
        if (examClash != null) {
            String exName = !examClash.exam.courseName.isEmpty()
                    ? examClash.exam.courseName
                    : examClash.exam.courseCode;
            warnings.add(TdtuM3eStrings.format(
                    "schedule_exam_clash_badge", exName, examClash.fromHm, examClash.toHm));
        }
        if (!warnings.isEmpty()) {
            View warnBanner = buildWarningBanner(warnings);
            if (warnBanner != null) {
                box.addView(warnBanner, M3eComponents.marginLp(MATCH, WRAP, 0, 0, 0, M3eComponents.dp(ctx, 10)));
            }
        }

        addDetailRow(box,
                TdtuM3eStrings.get("schedule_detail_time"),
                !c.startTime.isEmpty() ? (c.startTime + " \u2013 " + c.endTime) : "",
                true);

        String shiftAndPeriod = TdtuScheduleAnalytics.formatShiftAndPeriod(c, vi);
        if (!shiftAndPeriod.isEmpty()) {
            addDetailRow(box, TdtuM3eStrings.get("schedule_detail_shift"), shiftAndPeriod, true);
        } else if (c.startPeriod > 0) {
            String pFallback = c.periodCount > 1
                    ? TdtuM3eStrings.format("today_period_range", c.startPeriod, c.endPeriod())
                    : TdtuM3eStrings.format("today_period_single", c.startPeriod);
            addDetailRow(box, TdtuM3eStrings.get("schedule_detail_shift"), pFallback, true);
        }

        String dateIso = (dateIsoOverride != null && !dateIsoOverride.isEmpty()) ? dateIsoOverride : c.dateIso;
        if (dateIso != null && !dateIso.isEmpty()) {
            int thu = TdtuTodayScheduleEngine.isoDateToTdtuThu(dateIso);
            String dmy = TdtuM3eModels.isoToDmy(dateIso);
            String dateLabel = (thu >= 2 ? TdtuM3eStrings.dayFull(thu) + " \u00B7 " : "") + dmy;
            addDetailRow(box, TdtuM3eStrings.get("schedule_detail_date"), dateLabel, true);
        }

        if (!c.room.isEmpty()) {
            TdtuScheduleAnalytics.RoomInfo rInfo = TdtuScheduleAnalytics.parseRoomInfo(c.room);
            String roomDisplay = c.room;
            if (rInfo != null) {
                String hint = rInfo.online ? TdtuM3eStrings.get("schedule_detail_online") : rInfo.label(vi);
                if (!hint.equalsIgnoreCase(c.room)) {
                    roomDisplay = c.room + " \u00B7 " + hint;
                }
            }
            addDetailRow(box, vi ? "Ph\u00F2ng" : "Room", roomDisplay, true);
        }
        if (!c.courseCode.isEmpty()) {
            addDetailRow(box, vi ? "M\u00E3 m\u00F4n" : "Course code", c.courseCode, true);
        }
        if (!c.group.isEmpty()) {
            addDetailRow(box, vi ? "Nh\u00F3m" : "Group", c.group, true);
        }
        if (!c.subGroup.isEmpty()) {
            String subDisplay = "0".equals(c.subGroup.trim())
                    ? nonEmpty(TdtuM3eStrings.get("none_label"), vi ? "Kh\u00F4ng c\u00F3" : "None")
                    : c.subGroup;
            addDetailRow(box, vi ? "T\u1ED5 th\u1EF1c h\u00E0nh" : "Lab group", subDisplay, !"0".equals(c.subGroup.trim()));
        }
        String stLabel = "makeup".equalsIgnoreCase(c.status)
                ? TdtuM3eStrings.get("schedule_status_makeup")
                : ("absent".equalsIgnoreCase(c.status)
                    ? TdtuM3eStrings.get("schedule_status_absent")
                    : TdtuM3eStrings.get("schedule_status_regular"));
        addDetailRow(box, vi ? "Tr\u1EA1ng th\u00E1i" : "Status", stLabel, false);

        final String colorKey = c.courseCode != null ? c.courseCode.trim() : "";
        if (!colorKey.isEmpty() && COLOR_KEY_PATTERN.matcher(colorKey).matches()) {
            box.addView(buildSubjectColorPicker(colorKey), M3eComponents.marginLp(
                    MATCH, WRAP, 0, M3eComponents.dp(ctx, 8), 0, 0));
        }

        String sheetTitle = !c.courseName.isEmpty() ? c.courseName : c.courseCode;
        Dialog dlg = M3eComponents.showM3eInfoSheet(ctx, scheme, sheetTitle, box, TdtuM3eStrings.get("close"));
        if (dlg != null) {
            activeDialog = dlg;
            dlg.setOnDismissListener(d -> {
                if (activeDialog == dlg) {
                    activeDialog = null;
                }
            });
        }
    }

    private void showExamDetailSheet(
            TdtuM3eModels.ExamItem e,
            TdtuScheduleAnalytics.ExamOverlap examOverlap,
            TdtuScheduleAnalytics.ExamClassClash clash
    ) {
        if (activeDialog != null && activeDialog.isShowing()) {
            return;
        }
        boolean vi = TdtuM3eStrings.isVietnamese();
        LinearLayout box = M3eComponents.col(ctx);

        List<String> warnings = new ArrayList<>();
        if (examOverlap != null) {
            TdtuM3eModels.ExamItem other = (examOverlap.a == e) ? examOverlap.b : examOverlap.a;
            String otherName = other != null
                    ? (!other.courseName.isEmpty() ? other.courseName : other.courseCode)
                    : "";
            if (!otherName.isEmpty()) {
                warnings.add(TdtuM3eStrings.format(
                        "schedule_exam_clash_badge", otherName, examOverlap.fromHm, examOverlap.toHm));
            } else {
                warnings.add(TdtuM3eStrings.get("schedule_conflict_badge"));
            }
        }
        if (clash != null) {
            String clsName = !clash.cls.courseName.isEmpty() ? clash.cls.courseName : clash.cls.courseCode;
            warnings.add(TdtuM3eStrings.format(
                    "schedule_class_clash_badge", clsName, clash.fromHm, clash.toHm));
        }
        if (!warnings.isEmpty()) {
            View warn = buildWarningBanner(warnings);
            if (warn != null) {
                box.addView(warn, M3eComponents.marginLp(MATCH, WRAP, 0, 0, 0, M3eComponents.dp(ctx, 10)));
            }
        }

        String dateIso = TdtuTodayScheduleEngine.parseTdtuDate(e.dateIso);
        String dateDisplay = e.dateStr;
        if (dateIso != null) {
            int thu = TdtuTodayScheduleEngine.isoDateToTdtuThu(dateIso);
            String dmy = TdtuM3eModels.isoToDmy(dateIso);
            dateDisplay = (thu >= 2 ? TdtuM3eStrings.dayFull(thu) + " \u00B7 " : "") + dmy;
        }
        addDetailRow(box, vi ? "Ng\u00E0y thi" : "Date", dateDisplay, true);
        addDetailRow(box, vi ? "Gi\u1EDD thi" : "Time",
                e.startTime + (!e.endTime.isEmpty() ? " \u2013 " + e.endTime : ""), true);
        if (e.durationMin > 0) {
            addDetailRow(box, vi ? "Th\u1EDDi l\u01B0\u1EE3ng" : "Duration",
                    TdtuM3eStrings.format("exams_duration_min", e.durationMin), true);
        }
        if (!e.room.isEmpty()) {
            TdtuScheduleAnalytics.RoomInfo rInfo = TdtuScheduleAnalytics.parseRoomInfo(e.room);
            String roomDisplay = e.room;
            if (rInfo != null) {
                String hint = rInfo.online ? TdtuM3eStrings.get("schedule_detail_online") : rInfo.label(vi);
                if (!hint.equalsIgnoreCase(e.room)) {
                    roomDisplay = e.room + " \u00B7 " + hint;
                }
            }
            addDetailRow(box, vi ? "Ph\u00F2ng thi" : "Room", roomDisplay, true);
        }
        if (!e.stt.isEmpty()) {
            addDetailRow(box, nonEmpty(TdtuM3eStrings.get("exam_seat"), vi ? "STT" : "Seat"), e.stt, true);
        }
        String examTypeDisplay = TdtuScheduleAnalytics.formatExamTypeDisplay(e);
        if (!examTypeDisplay.isEmpty()) {
            addDetailRow(box, vi ? "Lo\u1EA1i thi" : "Type", examTypeDisplay, false);
        }
        if (!e.courseCode.isEmpty()) {
            addDetailRow(box, vi ? "M\u00E3 m\u00F4n" : "Course code", e.courseCode, true);
        }
        if (!e.note.isEmpty()) {
            addDetailRow(box, vi ? "Ghi ch\u00FA" : "Note", e.note, false);
        }

        final String colorKey = e.courseCode != null ? e.courseCode.trim() : "";
        if (!colorKey.isEmpty() && COLOR_KEY_PATTERN.matcher(colorKey).matches()) {
            box.addView(buildSubjectColorPicker(colorKey), M3eComponents.marginLp(
                    MATCH, WRAP, 0, M3eComponents.dp(ctx, 8), 0, 0));
        }

        String sheetTitle = !e.courseName.isEmpty() ? e.courseName : e.courseCode;
        Dialog dlg = M3eComponents.showM3eInfoSheet(ctx, scheme, sheetTitle, box, TdtuM3eStrings.get("close"));
        if (dlg != null) {
            activeDialog = dlg;
            dlg.setOnDismissListener(d -> {
                if (activeDialog == dlg) {
                    activeDialog = null;
                }
            });
        }
    }

    private View buildSubjectColorPicker(final String courseCodeKey) {
        LinearLayout card = M3eComponents.col(ctx);
        card.setPadding(
                M3eComponents.dp(ctx, 14), M3eComponents.dp(ctx, 10),
                M3eComponents.dp(ctx, 14), M3eComponents.dp(ctx, 10));
        card.setBackground(M3eShapes.roundedRect(ctx, scheme.surfaceContainer, 18f));

        LinearLayout header = M3eComponents.hRow(ctx);
        header.setGravity(Gravity.CENTER_VERTICAL);
        TextView lbl = M3eTypography.text(
                ctx, TdtuM3eStrings.get("schedule_detail_color"),
                M3eTypography.Role.TITLE_SMALL, scheme.onSurface);
        header.addView(lbl, new LinearLayout.LayoutParams(0, WRAP, 1f));

        final List<TdtuScheduleAnalytics.SubjectColorSpec> palette = TdtuScheduleAnalytics.getSubjectColors();
        final List<View> ringViews = new ArrayList<>(palette.size());
        final List<ImageView> checkViews = new ArrayList<>(palette.size());
        final TextView[] autoTextRef = new TextView[1];

        final Runnable refreshSelection = () -> {
            String currentOverride = subjectColorOverrides.get(courseCodeKey);
            if (currentOverride == null) {
                currentOverride = subjectColorOverrides.get(courseCodeKey.toUpperCase(Locale.ROOT));
            }
            boolean isAuto = (currentOverride == null || currentOverride.trim().isEmpty());
            if (autoTextRef[0] != null) {
                autoTextRef[0].setTextColor(isAuto ? scheme.onPrimary : scheme.onSurfaceVariant);
                autoTextRef[0].setBackground(M3eShapes.roundedRectWithStroke(
                        ctx,
                        isAuto ? scheme.primary : scheme.surfaceContainerHigh,
                        99f,
                        isAuto ? Color.TRANSPARENT : M3eColorScheme.withAlpha(scheme.outlineVariant, 90),
                        0.75f
                ));
            }
            TdtuScheduleAnalytics.SubjectColorSpec autoSpec =
                    TdtuScheduleAnalytics.resolveSubjectColor(courseCodeKey, "", null);
            for (int i = 0; i < palette.size(); i++) {
                TdtuScheduleAnalytics.SubjectColorSpec spec = palette.get(i);
                boolean selected = !isAuto && spec.id.equalsIgnoreCase(currentOverride.trim());
                boolean isAutoResolved = isAuto && spec.id.equals(autoSpec.id);
                View ring = ringViews.get(i);
                GradientDrawable bg = M3eShapes.pill(spec.dotArgb);
                if (selected) {
                    bg.setStroke(M3eComponents.dp(ctx, 2.5f), scheme.onSurface);
                } else if (isAutoResolved) {
                    bg.setStroke(M3eComponents.dp(ctx, 2f), M3eColorScheme.withAlpha(scheme.onSurface, 150));
                }
                ring.setBackground(bg);
                ImageView checkIv = checkViews.get(i);
                checkIv.setVisibility(selected ? View.VISIBLE : View.GONE);
            }
        };

        FrameLayout autoWrap = new FrameLayout(ctx);
        autoWrap.setMinimumHeight(M3eComponents.dp(ctx, 48));
        autoWrap.setClickable(true);
        autoWrap.setFocusable(true);
        TextView autoTv = M3eTypography.text(
                ctx, TdtuM3eStrings.get("schedule_detail_color_auto"),
                M3eTypography.Role.LABEL_MEDIUM, scheme.onPrimary);
        autoTv.setPadding(
                M3eComponents.dp(ctx, 12), M3eComponents.dp(ctx, 6),
                M3eComponents.dp(ctx, 12), M3eComponents.dp(ctx, 6));
        autoTv.setGravity(Gravity.CENTER);
        autoWrap.addView(autoTv, new FrameLayout.LayoutParams(WRAP, WRAP, Gravity.CENTER));
        M3eMotion.attachSpringPress(autoWrap, 0.92f);
        autoWrap.setOnClickListener(v -> {
            subjectColorOverrides.remove(courseCodeKey);
            subjectColorOverrides.remove(courseCodeKey.toUpperCase(Locale.ROOT));
            persistSubjectColors();
            refreshSelection.run();
            renderBodyPreservingScroll();
        });
        autoTextRef[0] = autoTv;
        header.addView(autoWrap, M3eComponents.wrapWrap());
        card.addView(header, M3eComponents.matchWrap());

        // 2x5 swatch grid (all 10 swatches visible with >=48dp touch cells, zero horizontal scroll)
        final int cols = 5;
        int touchPx = M3eComponents.dp(ctx, 48);
        int circlePx = M3eComponents.dp(ctx, 30);
        boolean vi = TdtuM3eStrings.isVietnamese();
        LinearLayout grid = M3eComponents.col(ctx);

        for (int start = 0; start < palette.size(); start += cols) {
            LinearLayout row = M3eComponents.hRow(ctx);
            row.setGravity(Gravity.CENTER_VERTICAL);
            for (int c = 0; c < cols; c++) {
                int idx = start + c;
                if (idx >= palette.size()) {
                    row.addView(new View(ctx), new LinearLayout.LayoutParams(0, touchPx, 1f));
                    continue;
                }
                final TdtuScheduleAnalytics.SubjectColorSpec spec = palette.get(idx);
                FrameLayout cell = new FrameLayout(ctx);
                cell.setMinimumWidth(touchPx);
                cell.setMinimumHeight(touchPx);
                cell.setClickable(true);
                cell.setFocusable(true);
                cell.setContentDescription(spec.label(vi));
                cell.setBackground(new RippleDrawable(
                        ColorStateList.valueOf(M3eColorScheme.withAlpha(scheme.onSurface, 26)),
                        null,
                        M3eShapes.pill(Color.WHITE)
                ));

                View circle = new View(ctx);
                circle.setBackground(M3eShapes.pill(spec.dotArgb));
                cell.addView(circle, new FrameLayout.LayoutParams(circlePx, circlePx, Gravity.CENTER));
                ringViews.add(circle);

                int darkCheck = scheme.isDark ? scheme.surface : scheme.onSurface;
                int checkFg = M3eColorScheme.contrastRatio(Color.WHITE, spec.dotArgb)
                        >= M3eColorScheme.contrastRatio(darkCheck, spec.dotArgb)
                        ? Color.WHITE
                        : darkCheck;
                ImageView checkIv = new ImageView(ctx);
                checkIv.setImageDrawable(M3eIcons.get(ctx, M3eIcons.Icon.CHECK, 16f, checkFg));
                checkIv.setVisibility(View.GONE);
                cell.addView(checkIv, new FrameLayout.LayoutParams(
                        M3eComponents.dp(ctx, 16), M3eComponents.dp(ctx, 16), Gravity.CENTER));
                checkViews.add(checkIv);

                M3eMotion.attachSpringPress(cell, 0.88f);
                cell.setOnClickListener(v -> {
                    subjectColorOverrides.remove(courseCodeKey.toUpperCase(Locale.ROOT));
                    subjectColorOverrides.put(courseCodeKey, spec.id);
                    persistSubjectColors();
                    refreshSelection.run();
                    renderBodyPreservingScroll();
                });

                row.addView(cell, new LinearLayout.LayoutParams(0, touchPx, 1f));
            }
            LinearLayout.LayoutParams rLp = new LinearLayout.LayoutParams(MATCH, WRAP);
            if (start > 0) {
                rLp.topMargin = M3eComponents.dp(ctx, 2);
            }
            grid.addView(row, rLp);
        }

        card.addView(grid, M3eComponents.marginLp(MATCH, WRAP, 0, M3eComponents.dp(ctx, 4), 0, 0));

        refreshSelection.run();
        return card;
    }

    private void addDetailRow(LinearLayout parent, String label, String value, boolean tabular) {
        if (value == null || value.isEmpty()) {
            return;
        }
        LinearLayout r = M3eComponents.hRow(ctx);
        r.setPadding(
                M3eComponents.dp(ctx, 14), M3eComponents.dp(ctx, 12),
                M3eComponents.dp(ctx, 14), M3eComponents.dp(ctx, 12));
        r.setBackground(M3eShapes.roundedRect(ctx, scheme.surfaceContainer, 16f));
        TextView lbl = M3eTypography.text(ctx, label, M3eTypography.Role.BODY_MEDIUM, scheme.onSurfaceVariant);
        LinearLayout.LayoutParams lblLp = new LinearLayout.LayoutParams(0, WRAP, 0.42f);
        lblLp.rightMargin = M3eComponents.dp(ctx, 12);
        r.addView(lbl, lblLp);
        TextView val = tabular
                ? M3eTypography.tabularText(ctx, value, M3eTypography.Role.TITLE_SMALL, scheme.onSurface)
                : M3eTypography.text(ctx, value, M3eTypography.Role.TITLE_SMALL, scheme.onSurface);
        val.setGravity(Gravity.END);
        r.addView(val, new LinearLayout.LayoutParams(0, WRAP, 0.58f));
        parent.addView(r, M3eComponents.marginLp(MATCH, WRAP, 0, 0, 0, M3eComponents.dp(ctx, 6)));
    }

    // -------------------------------------------------------------------------
    // Common UI & Date Helpers
    // -------------------------------------------------------------------------

    private TdtuM3eModels.WeekData getActiveWeekData() {
        if (bundle == null || bundle.weeks.isEmpty()) {
            return null;
        }
        if (activeWeekIndex >= 0 && activeWeekIndex < bundle.weeks.size()) {
            return bundle.weeks.get(activeWeekIndex);
        }
        return null;
    }

    private String resolveWeekMondayIso(TdtuM3eModels.WeekData week, String fallbackIso) {
        if (week != null && !week.startIso.isEmpty()) {
            String mon = mondayOfIso(week.startIso);
            return (mon != null && !mon.isEmpty()) ? mon : week.startIso;
        }
        String mon = mondayOfIso(fallbackIso);
        return (mon != null && !mon.isEmpty()) ? mon : fallbackIso;
    }

    private static String mondayOfIso(String iso) {
        String norm = TdtuTodayScheduleEngine.parseTdtuDate(iso);
        if (norm == null) {
            return "";
        }
        int thu = TdtuTodayScheduleEngine.isoDateToTdtuThu(norm);
        if (thu < 2 || thu > 8) {
            return norm;
        }
        String mon = TdtuM3eModels.addDaysToIsoDate(norm, -(thu - 2));
        return mon != null ? mon : norm;
    }

    private static String formatConciseWeekRange(String mondayIso) {
        if (mondayIso == null || mondayIso.isEmpty()) {
            return "";
        }
        String sundayIso = TdtuM3eModels.addDaysToIsoDate(mondayIso, 6);
        String d1 = TdtuM3eModels.isoToDmy(mondayIso);
        String d2 = TdtuM3eModels.isoToDmy(sundayIso);
        if (d1.length() >= 10 && d2.length() >= 10) {
            String y1 = d1.substring(6, 10);
            String y2 = d2.substring(6, 10);
            if (y1.equals(y2)) {
                return d1.substring(0, 5) + " \u2013 " + d2;
            }
        }
        return d1 + " \u2013 " + d2;
    }

    private static String formatCompactDayMonthRange(String mondayIso) {
        if (mondayIso == null || mondayIso.isEmpty()) {
            return "";
        }
        String sundayIso = TdtuM3eModels.addDaysToIsoDate(mondayIso, 6);
        String d1 = TdtuM3eModels.isoToDmy(mondayIso);
        String d2 = TdtuM3eModels.isoToDmy(sundayIso);
        if (d1.length() >= 5 && d2.length() >= 5) {
            return d1.substring(0, 5) + "\u2013" + d2.substring(0, 5);
        }
        return d1 + "\u2013" + d2;
    }

    private static String examKindLabel(String kind) {
        return TdtuScheduleAnalytics.examKindLabel(kind);
    }

    private static Comparator<TdtuM3eModels.ExamItem> examStartComparator() {
        return (a, b) -> {
            String ta = a != null && a.startTime != null ? a.startTime : "";
            String tb = b != null && b.startTime != null ? b.startTime : "";
            int cmp = ta.compareTo(tb);
            if (cmp != 0) {
                return cmp;
            }
            String ca = a != null && a.courseCode != null ? a.courseCode : "";
            String cb = b != null && b.courseCode != null ? b.courseCode : "";
            return ca.compareTo(cb);
        };
    }

    private static boolean sameTerm(TdtuM3eModels.TermData a, TdtuM3eModels.TermData b) {
        if (a == b) {
            return true;
        }
        if (a == null || b == null) {
            return false;
        }
        return a.termId.equals(b.termId)
                && a.year.equals(b.year)
                && a.displayName.equals(b.displayName);
    }

    private boolean isSameScheduleSlot(TdtuM3eModels.ScheduleClassItem a, TdtuM3eModels.ScheduleClassItem b) {
        if (a == null || b == null) {
            return false;
        }
        if (a == b) {
            return true;
        }
        return a.startPeriod == b.startPeriod
                && a.periodCount == b.periodCount
                && a.courseCode.equals(b.courseCode)
                && a.room.equals(b.room);
    }

    private FrameLayout buildTouchPill(
            String label,
            M3eIcons.Icon icon,
            int bg,
            int fg,
            int strokeColor,
            int hPadDp,
            View.OnClickListener onClick
    ) {
        return buildTouchPill(label, icon, bg, fg, strokeColor, hPadDp, false, onClick);
    }

    private FrameLayout buildTouchPill(
            String label,
            M3eIcons.Icon icon,
            int bg,
            int fg,
            int strokeColor,
            int hPadDp,
            boolean selected,
            View.OnClickListener onClick
    ) {
        FrameLayout wrapper = new FrameLayout(ctx);
        wrapper.setMinimumHeight(M3eComponents.dp(ctx, 48));
        wrapper.setClickable(true);
        wrapper.setFocusable(true);
        wrapper.setSelected(selected);

        LinearLayout pill = M3eComponents.hRow(ctx);
        pill.setGravity(Gravity.CENTER_VERTICAL);
        pill.setPadding(
                M3eComponents.dp(ctx, hPadDp), M3eComponents.dp(ctx, 7),
                M3eComponents.dp(ctx, hPadDp), M3eComponents.dp(ctx, 7));
        GradientDrawable gd = strokeColor != Color.TRANSPARENT
                ? M3eShapes.roundedRectWithStroke(ctx, bg, 99f, strokeColor, 0.75f)
                : M3eShapes.pill(bg);
        pill.setBackground(new RippleDrawable(
                ColorStateList.valueOf(M3eColorScheme.withAlpha(fg, 28)),
                gd,
                M3eShapes.pill(Color.WHITE)
        ));
        if (icon != null) {
            ImageView iv = new ImageView(ctx);
            iv.setImageDrawable(M3eIcons.get(ctx, icon, 14f, fg));
            pill.addView(iv, M3eComponents.marginLp(
                    M3eComponents.dp(ctx, 14), M3eComponents.dp(ctx, 14),
                    0, 0, M3eComponents.dp(ctx, 5), 0));
        }
        TextView tv = M3eTypography.tabularText(ctx, label, M3eTypography.Role.LABEL_MEDIUM, fg);
        tv.setSingleLine(true);
        pill.addView(tv);

        wrapper.addView(pill, new FrameLayout.LayoutParams(WRAP, WRAP, Gravity.CENTER));
        M3eMotion.attachSpringPress(wrapper, 0.94f);
        wrapper.setOnClickListener(onClick);
        return wrapper;
    }

    private FrameLayout buildIconButton(M3eIcons.Icon icon, String contentDesc, View.OnClickListener onClick) {
        return M3eScreenKit.buildIconButton(ctx, scheme, icon, contentDesc, onClick);
    }

    private FrameLayout buildSmallNavBtn(boolean isPrev, boolean enabled, View.OnClickListener onClick) {
        return buildSmallNavBtn(isPrev, enabled, 48, onClick);
    }

    private FrameLayout buildSmallNavBtn(boolean isPrev, boolean enabled, int sizeDp, View.OnClickListener onClick) {
        FrameLayout fl = new FrameLayout(ctx);
        int sz = M3eComponents.dp(ctx, sizeDp);
        fl.setMinimumWidth(sz);
        fl.setMinimumHeight(sz);
        fl.setEnabled(enabled);
        fl.setClickable(enabled);
        fl.setFocusable(enabled);
        fl.setAlpha(enabled ? 1f : 0.38f);
        String navCd = TdtuM3eStrings.get(isPrev ? "cd_prev_week" : "cd_next_week");
        if (!navCd.isEmpty()) {
            fl.setContentDescription(navCd);
        }
        if (enabled) {
            fl.setBackground(new RippleDrawable(
                    ColorStateList.valueOf(M3eColorScheme.withAlpha(scheme.onSurface, 26)),
                    M3eShapes.pill(Color.TRANSPARENT),
                    M3eShapes.pill(Color.WHITE)
            ));
        }
        ImageView iv = new ImageView(ctx);
        iv.setImageDrawable(M3eIcons.get(ctx, M3eIcons.Icon.CHEVRON_RIGHT, 20f, scheme.onSurface));
        if (isPrev) {
            iv.setScaleX(-1f);
        }
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                M3eComponents.dp(ctx, 20), M3eComponents.dp(ctx, 20));
        lp.gravity = Gravity.CENTER;
        fl.addView(iv, lp);
        if (enabled) {
            M3eMotion.attachSpringPress(fl, 0.88f);
            fl.setOnClickListener(onClick);
        }
        return fl;
    }

    private View buildSmallPill(M3eIcons.Icon icon, String text, int fill, int fg, boolean tabular) {
        return M3eScreenKit.buildSmallPill(ctx, icon, text, fill, fg, tabular);
    }

    private View buildLoadingCard() {
        return M3eScreenKit.buildLoadingCard(ctx, scheme);
    }

    private View buildEmptyCard(String message) {
        return M3eScreenKit.buildEmptyCard(ctx, scheme, message);
    }

    private View buildErrorCard(String errMsg, View.OnClickListener onRetry) {
        return M3eScreenKit.buildErrorCard(ctx, scheme, errMsg, onRetry);
    }

    private View buildGuestCard() {
        return M3eScreenKit.buildGuestCard(ctx, scheme, M3eIcons.Icon.CALENDAR, v -> {
            if (host != null) {
                host.openLogin();
            }
        });
    }

    private String resolveFullscreenButtonLabel() {
        if (isNarrowPortrait()) {
            String shortLabel = TdtuM3eStrings.get("schedule_grid_fullscreen_short");
            if (!shortLabel.isEmpty()) {
                return shortLabel;
            }
        }
        return TdtuM3eStrings.get("schedule_grid_fullscreen");
    }

    private void addCachedHintLine(LinearLayout parent, String staleError, View.OnClickListener onRetry) {
        if (parent == null) {
            return;
        }
        View banner = M3eScreenKit.buildStaleHintBanner(ctx, scheme, staleError, onRetry);
        if (banner == null) {
            return;
        }
        boolean land = M3eComponents.isCompactLandscape(ctx);
        int topMargin = M3eComponents.dp(ctx, land ? 2 : 6);
        parent.addView(banner, M3eComponents.marginLp(MATCH, WRAP, 0, topMargin, 0, 0));
    }

    private static String nonEmpty(String value, String fallback) {
        return (value != null && !value.trim().isEmpty()) ? value : fallback;
    }

    private static String localizedTermLabel(String raw) {
        return M3eScreenKit.localizeTermLabel(raw);
    }

    /**
     * Minimal pure-Android horizontal wrapping flow layout for metadata and status pills.
     */
    private static final class FlowRowLayout extends ViewGroup {
        private final int hGap;
        private final int vGap;

        FlowRowLayout(Context ctx, int hGapPx, int vGapPx) {
            super(ctx);
            this.hGap = hGapPx;
            this.vGap = vGapPx;
        }

        @Override
        protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
            int maxW = MeasureSpec.getMode(widthMeasureSpec) == MeasureSpec.UNSPECIFIED
                    ? Integer.MAX_VALUE
                    : MeasureSpec.getSize(widthMeasureSpec) - getPaddingLeft() - getPaddingRight();
            int count = getChildCount();
            int lineW = 0;
            int lineH = 0;
            int totalW = 0;
            int totalH = 0;

            for (int i = 0; i < count; i++) {
                View child = getChildAt(i);
                if (child.getVisibility() == GONE) {
                    continue;
                }
                measureChild(child, widthMeasureSpec, heightMeasureSpec);
                int cw = child.getMeasuredWidth();
                int ch = child.getMeasuredHeight();
                if (lineW > 0 && lineW + hGap + cw > maxW) {
                    totalW = Math.max(totalW, lineW);
                    totalH += lineH + vGap;
                    lineW = cw;
                    lineH = ch;
                } else {
                    if (lineW > 0) {
                        lineW += hGap;
                    }
                    lineW += cw;
                    lineH = Math.max(lineH, ch);
                }
            }
            totalW = Math.max(totalW, lineW) + getPaddingLeft() + getPaddingRight();
            totalH += lineH + getPaddingTop() + getPaddingBottom();

            setMeasuredDimension(
                    resolveSize(totalW, widthMeasureSpec),
                    resolveSize(totalH, heightMeasureSpec)
            );
        }

        @Override
        protected void onLayout(boolean changed, int l, int t, int r, int b) {
            int maxW = (r - l) - getPaddingRight();
            int startX = getPaddingLeft();
            int x = startX;
            int y = getPaddingTop();
            int lineH = 0;
            int count = getChildCount();

            int lineStart = 0;
            while (lineStart < count) {
                int lineEnd = lineStart;
                lineH = 0;
                int lineW = 0;
                while (lineEnd < count) {
                    View child = getChildAt(lineEnd);
                    if (child.getVisibility() == GONE) {
                        lineEnd++;
                        continue;
                    }
                    int cw = child.getMeasuredWidth();
                    int ch = child.getMeasuredHeight();
                    if (lineW > 0 && startX + lineW + hGap + cw > maxW) {
                        break;
                    }
                    if (lineW > 0) {
                        lineW += hGap;
                    }
                    lineW += cw;
                    lineH = Math.max(lineH, ch);
                    lineEnd++;
                }
                x = startX;
                for (int i = lineStart; i < lineEnd; i++) {
                    View child = getChildAt(i);
                    if (child.getVisibility() == GONE) {
                        continue;
                    }
                    int cw = child.getMeasuredWidth();
                    int ch = child.getMeasuredHeight();
                    int cy = y + (lineH - ch) / 2;
                    child.layout(x, cy, x + cw, cy + ch);
                    x += cw + hGap;
                }
                y += lineH + vGap;
                lineStart = lineEnd;
            }
        }
    }
}
