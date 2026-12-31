package me.toidicakhia.extension.tdtu.m3e.screens;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ValueAnimator;
import android.app.Dialog;
import android.content.Context;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;

import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;

import me.toidicakhia.extension.tdtu.TdtuPreferences;
import me.toidicakhia.extension.tdtu.TdtuTodayScheduleEngine;
import me.toidicakhia.extension.tdtu.m3e.M3eBackdropBlurView;
import me.toidicakhia.extension.tdtu.m3e.M3eBlur;
import me.toidicakhia.extension.tdtu.m3e.M3eColorScheme;
import me.toidicakhia.extension.tdtu.m3e.M3eComponents;
import me.toidicakhia.extension.tdtu.m3e.M3eMotion;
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
    final M3eScheduleHeader header = new M3eScheduleHeader(this);

    final M3eScheduleLoader loader = new M3eScheduleLoader(this);

    final M3eScheduleDaySwipe daySwipe = new M3eScheduleDaySwipe(this);

    final M3eScheduleTimetable timetable = new M3eScheduleTimetable(this);

    final M3eScheduleWeekStrip weekStrip = new M3eScheduleWeekStrip(this);

    final M3eScheduleAgenda agendaViews = new M3eScheduleAgenda(this);

    final M3eScheduleExams examSection = new M3eScheduleExams(this);

    final M3eScheduleFullscreenGrid fullscreenGrid = new M3eScheduleFullscreenGrid(this);

    final M3eScheduleDetailSheets detailSheets = new M3eScheduleDetailSheets(this);

    final M3eScheduleUi uiHelpers = new M3eScheduleUi(this);

    static final int MODE_SAVED = -1;
    public static final int MODE_AGENDA = 0;
    public static final int MODE_GRID = 1;
    public static final int MODE_EXAMS = 2;

    public interface FullScreenChromeListener {
        void onFullScreenChanged(boolean fullScreen);
    }

    static final int SECTION_TIMETABLE = 0;
    static final int SECTION_EXAMS = 1;

    static final int VIEW_MODE_AGENDA = 0;
    static final int VIEW_MODE_GRID = 1;

    static final int EXAM_SCOPE_DAY = 0;
    static final int EXAM_SCOPE_WEEK = 1;
    static final int EXAM_SCOPE_ALL = 2;

    static final int ANIM_NONE = 0;
    static final int ANIM_SECTION_SWITCH = 1;
    static final int ANIM_WEEK_NEXT = 2;
    static final int ANIM_WEEK_PREV = 3;
    static final int ANIM_STAGGER_AGENDA = 4;

    static final String VIEW_AGENDA = "agenda";
    static final String VIEW_GRID = "grid";
    static final String TERM_AUTO_VALUE = "__auto__";
    static final String EXAM_FILTER_ALL = "all";
    static final Pattern COLOR_KEY_PATTERN = Pattern.compile("^[A-Za-z0-9._-]+$");

    static final int MATCH = ViewGroup.LayoutParams.MATCH_PARENT;
    static final int WRAP = ViewGroup.LayoutParams.WRAP_CONTENT;
    static final int STAGGER_CAP = 6;
    static final long STAGGER_STEP_MS = 28L;

    final Context ctx;
    M3eColorScheme scheme;
    final HostActions host;
    final TdtuM3eApiClient api;

    FullScreenChromeListener fullScreenChromeListener;

    FrameLayout rootFrame;
    M3eScheduleDaySwipe.AgendaSwipeScrollView scrollView;
    View topScrim;
    LinearLayout rootCol;
    LinearLayout headerWrap;
    LinearLayout headerBtnRow;
    FrameLayout searchBtn;
    FrameLayout refreshBtn;
    ImageView searchBtnIcon;
    GradientDrawable searchBtnBg;
    GradientDrawable searchBtnMask;
    float searchBtnRadiusPx = -1f;
    ValueAnimator searchBtnCornerAnim;
    View searchIndicatorDot;
    FrameLayout viewTogglePill;
    FrameLayout viewToggleListCell;
    FrameLayout viewToggleGridCell;
    View viewToggleIndicator;
    GradientDrawable viewToggleIndicatorBg;
    ImageView viewToggleListIv;
    ImageView viewToggleGridIv;
    ValueAnimator viewToggleMorphAnim;
    M3eComponents.WavyProgressView refreshBar;
    LinearLayout domainTermRow;
    LinearLayout compactTermSlot;
    LinearLayout compactActionsSlot;
    M3eComponents.ConnectedButtonGroup domainGroup;
    boolean lastCompactLandscape = false;
    private Runnable pendingOrientationRunnable;
    LinearLayout searchPanel;
    M3eComponents.ExpressiveSearchBar searchBar;
    LinearLayout filterChipsRow;
    LinearLayout bodyCol;
    LinearLayout weekBodySlot;
    FrameLayout fullscreenOverlay;
    M3eBackdropBlurView fullscreenToolbarBlur;
    final Map<View, Integer> savedFullscreenA11y = new IdentityHashMap<>();
    ScrollView activeFsScroll;
    int fsScrollY = 0;
    boolean examGridAnimateEntrance = true;
    String lastLoadedExamTermId = null;
    boolean pendingMajorSwitchToast = false;
    boolean showingCachedTimetable = false;
    boolean showingCachedExams = false;
    String timetableStaleError = "";
    String examsStaleError = "";
    Dialog activeDialog;
    Runnable pendingScrollRestore;
    Runnable pendingFsScrollRestore;

    int topInsetPx = 0;
    int bottomClearancePx = 0;
    int systemBottomInsetPx = 0;

    int section = SECTION_TIMETABLE;
    int viewMode = VIEW_MODE_AGENDA;
    boolean agendaAllWeek = false;
    int examAgendaScope = EXAM_SCOPE_WEEK;
    boolean gridFullscreen = false;
    boolean gridFitToViewport = false;

    boolean hideAbsent = false;
    boolean showRoomHints = false;
    boolean conflictsOnly = false;
    boolean searchExpanded = false;
    String searchQuery = "";
    String examKindFilter = EXAM_FILTER_ALL;
    Map<String, String> subjectColorOverrides = new LinkedHashMap<>();

    int selectedMajor = 0; // 0 = Both merged, 1 = CN1, 2 = CN2
    boolean hasSecondMajorClasses = false;

    TdtuM3eModels.TermData activeTerm;
    boolean manualTermOverride = false;
    List<TdtuM3eModels.TermData> terms = new ArrayList<>();
    TdtuM3eModels.TimetableBundle bundle;
    int activeWeekIndex = -1;
    String selectedDateIso;
    String widgetTimetableDateIso;
    /** Shows the opened day's cancelled classes despite Hide absent, until that chip is used. */
    boolean widgetShowCancelled;

    List<TdtuM3eModels.TermData> examTerms = new ArrayList<>();
    TdtuM3eModels.TermData activeExamTerm;
    boolean manualExamTermOverride = false;
    List<TdtuM3eModels.ExamItem> exams = new ArrayList<>();
    String examWeekMondayIso;
    String examMinWeekMondayIso;
    String examMaxWeekMondayIso;
    String selectedExamDateIso;
    /** Exam day opened from a widget; stays shown, loaded or not, until the user picks another date. */
    String widgetExamDateIso;

    boolean loadingTimetable = false;
    String timetableError = null;
    boolean loadingExams = false;
    String examsError = null;
    boolean examsLoadedOnce = false;
    boolean triedTimetableForExams = false;
    int ttGen = 0;
    int examGen = 0;
    int dataGeneration = 0;

    String lastSelectedDayAnimKey = "";
    boolean lastTimetableTodayJumpShown = false;
    boolean lastExamJumpShown = false;
    final List<ValueAnimator> activeCornerAnims = new ArrayList<>();

    final M3eComponents.ExpressiveSearchBar.OnQueryChange searchQueryListener = query -> {
        String next = query != null ? query : "";
        if (next.equals(searchQuery)) {
            return;
        }
        searchQuery = next;
        header.syncSearchIndicatorDot();
        renderBody(ANIM_NONE);
        if (gridFullscreen) {
            fullscreenGrid.renderFullscreenOverlay();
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
            header.applyFullscreenPadding();
        }
    }

    public boolean isGridFullscreen() {
        return gridFullscreen;
    }

    public void exitFullscreenIfActive() {
        if (gridFullscreen) {
            fullscreenGrid.setGridFullscreen(false);
        }
    }

    public void onDefaultSemesterChanged() {
        resetSemesterSelection();
        if (TdtuM3eSession.isLoggedIn()) {
            loader.loadTimetable(false);
            if (section == SECTION_EXAMS || examsLoadedOnce) {
                loader.loadExams(false);
            }
        }
        if (rootFrame != null) {
            header.renderHeader();
            renderBody(ANIM_SECTION_SWITCH);
            if (gridFullscreen) {
                fullscreenGrid.renderFullscreenOverlay();
            }
        }
    }

    private void resetSemesterSelection() {
        ttGen++;
        examGen++;
        loadingTimetable = false;
        loadingExams = false;
        showingCachedTimetable = false;
        showingCachedExams = false;
        widgetTimetableDateIso = null;
        widgetExamDateIso = null;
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
                    loader.loadExams(false);
                }
                loader.ensureTimetableForExams();
            }
        } else {
            if (gridFullscreen && section != SECTION_TIMETABLE) {
                exitFullscreenIfActive();
            }
            section = SECTION_TIMETABLE;
            if (newMode >= MODE_AGENDA) {
                viewMode = (clamped == MODE_GRID) ? VIEW_MODE_GRID : VIEW_MODE_AGENDA;
                persistScheduleView(viewMode == VIEW_MODE_GRID ? VIEW_GRID : VIEW_AGENDA);
            }
        }
        renderSelectedSection();
    }

    private void renderSelectedSection() {
        if (domainGroup != null) {
            domainGroup.setSelectedIndex(section, true);
        }
        header.syncSearchIndicatorDot();
        header.renderHeaderTitle();
        header.renderFilterChips();
        renderBody(ANIM_SECTION_SWITCH);
        header.syncViewToggleVisuals(true);
    }

    /** Shows one day of classes or exams; ignores a malformed date. */
    public void openDate(String raw, boolean exams) {
        String iso = TdtuTodayScheduleEngine.parseTdtuDate(raw);
        if (iso == null) {
            return;
        }
        exitFullscreenIfActive();
        widgetTimetableDateIso = null;
        widgetExamDateIso = null;
        // Filters could hide the tapped item.
        conflictsOnly = false;
        examKindFilter = EXAM_FILTER_ALL;
        searchQuery = "";
        if (searchBar != null) {
            searchBar.setQuery("");
        }
        boolean resetSemester = manualTermOverride || manualExamTermOverride || selectedMajor != 0;
        if (resetSemester) {
            selectedMajor = 0;
            resetSemesterSelection();
        }
        section = exams ? SECTION_EXAMS : SECTION_TIMETABLE;
        fsScrollY = 0;
        lastSelectedDayAnimKey = "";
        if (exams) {
            widgetExamDateIso = iso;
            selectedExamDateIso = iso;
            examWeekMondayIso = M3eScheduleUi.mondayOfIso(iso);
            examAgendaScope = EXAM_SCOPE_DAY;
            examGridAnimateEntrance = true;
        } else {
            widgetTimetableDateIso = iso;
            widgetShowCancelled = true;
            selectedDateIso = iso;
            agendaAllWeek = false;
            loader.syncActiveWeekToSelectedDate();
        }
        if (TdtuM3eSession.isLoggedIn()) {
            triedTimetableForExams = true;
            loader.loadTimetable(false);
            if (exams || (resetSemester && examsLoadedOnce)) {
                loader.loadExams(false);
            }
        }
        renderSelectedSection();
        if (scrollView != null) scrollView.scrollTo(0, 0);
    }

    @Override
    public View buildView() {
        rootFrame = new FrameLayout(ctx);
        rootFrame.setBackgroundColor(scheme.background);

        scrollView = daySwipe.new AgendaSwipeScrollView(ctx);
        scrollView.setVerticalScrollBarEnabled(false);
        scrollView.setClipToPadding(false);
        scrollView.setBackgroundColor(scheme.background);

        rootCol = M3eComponents.col(ctx);
        header.applyScrollPadding();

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
        header.bindDomainGroupItems();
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
                    loader.loadExams(false);
                }
                loader.ensureTimetableForExams();
            }
            header.renderHeaderTitle();
            header.renderFilterChips();
            header.syncSearchIndicatorDot();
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
        searchPanel = header.buildSearchPanel();
        searchPanel.setVisibility(searchExpanded ? View.VISIBLE : View.GONE);
        rootCol.addView(searchPanel, M3eComponents.marginLp(
                MATCH, WRAP, 0, M3eComponents.dp(ctx, 6), 0, M3eComponents.dp(ctx, 2)));

        header.syncDomainTermRowLayout();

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
                    header.applyScrollPadding();
                    header.applyFullscreenPadding();
                    header.renderHeader();
                    renderBody(ANIM_NONE);
                    if (gridFullscreen) {
                        fullscreenGrid.renderFullscreenOverlay();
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
        header.applyTopScrim();
        rootFrame.addView(topScrim, new FrameLayout.LayoutParams(
                MATCH, topInsetPx + M3eComponents.dp(ctx, 18), Gravity.TOP));

        fullscreenOverlay = new FrameLayout(ctx);
        fullscreenOverlay.setBackgroundColor(scheme.background);
        fullscreenOverlay.setClickable(true);
        fullscreenOverlay.setFocusable(true);
        fullscreenOverlay.setVisibility(View.GONE);
        header.applyFullscreenPadding();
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

        header.ensureViewTogglePill();
        header.renderHeader();
        header.renderFilterChips();
        renderBody(ANIM_STAGGER_AGENDA);

        if (TdtuM3eSession.isLoggedIn()) {
            if (!loadingTimetable) loader.loadTimetable(false);
            if (!examsLoadedOnce) {
                triedTimetableForExams = true;
                loader.loadExams(false);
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
            header.applyTopScrim();
            header.cancelViewToggleAnim();
            if (compactActionsSlot != null) {
                compactActionsSlot.removeAllViews();
            }
            viewTogglePill = null;
            viewToggleListCell = null;
            viewToggleGridCell = null;
            header.ensureViewTogglePill();
            header.renderHeader();
            header.syncSearchButtonVisuals(false);
            M3eBlur.applyViewBlur(scrollView, ctx, gridFullscreen && M3eBlur.isEnabled());
            if (refreshBar != null) {
                refreshBar.setIndicatorColor(scheme.primary);
                refreshBar.setTrackColor(M3eColorScheme.withAlpha(scheme.primary, 40));
            }
            if (domainGroup != null) {
                header.bindDomainGroupItems();
                domainGroup.setSelectedIndex(section, false);
                domainGroup.updateTheme(scheme);
            }
            header.syncDomainTermRowLayout();
            if (searchBar != null) {
                searchBar.setHint(TdtuM3eStrings.get("schedule_search_hint"));
                searchBar.applyScheme(scheme);
            }
            header.renderFilterChips();
            renderBody(ANIM_NONE);
            if (gridFullscreen) {
                fullscreenGrid.renderFullscreenOverlay();
            }
        }
    }

    @Override
    public void onDataUpdated() {
        if (!TdtuM3eSession.isLoggedIn()) {
            resetForAccountChange();
            return;
        }
        loader.loadTimetable(true);
        loader.loadExams(true);
    }

    private void cancelAllAnimsAndCallbacks() {
        header.cancelCornerAnims();
        if (searchBtnCornerAnim != null) {
            searchBtnCornerAnim.cancel();
            searchBtnCornerAnim = null;
        }
        header.cancelViewToggleAnim();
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
        fullscreenGrid.exitFullscreenImmediate();
        fullscreenGrid.syncFullscreenA11yMask(false);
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
        widgetTimetableDateIso = null;
        widgetExamDateIso = null;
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
            header.renderHeader();
            header.syncSearchButtonVisuals(false);
            header.syncViewToggleVisuals(false);
            header.renderFilterChips();
            renderBody(ANIM_NONE);
        }
    }

    @Override
    public boolean onBackPressed() {
        if (gridFullscreen) {
            fullscreenGrid.setGridFullscreen(false);
            return true;
        }
        if (searchExpanded) {
            searchExpanded = false;
            header.syncSearchButtonVisuals(true);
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
        header.applyScrollPadding();
    }

    @Override
    public void setTopInsetPx(int px) {
        this.topInsetPx = Math.max(0, px);
        header.applyScrollPadding();
        header.applyTopScrim();
        header.applyFullscreenPadding();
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

    void persistScheduleView(String view) {
        String safe = VIEW_GRID.equalsIgnoreCase(view) ? VIEW_GRID : VIEW_AGENDA;
        try {
            TdtuPreferences.M3E_SCHEDULE_VIEW.set(ctx, safe);
            TdtuPreferences.syncToRuntimeConfig();
        } catch (Throwable ignored) {
        }
    }

    void persistHideAbsent(boolean value) {
        try {
            TdtuPreferences.M3E_SCHEDULE_HIDE_ABSENT.set(ctx, value);
            TdtuPreferences.syncToRuntimeConfig();
        } catch (Throwable ignored) {
        }
    }

    void persistRoomHints(boolean value) {
        try {
            TdtuPreferences.M3E_SCHEDULE_ROOM_HINTS.set(ctx, value);
            TdtuPreferences.syncToRuntimeConfig();
        } catch (Throwable ignored) {
        }
    }

    void persistSubjectColors() {
        try {
            String serialized = TdtuScheduleAnalytics.serializeSubjectColorMap(subjectColorOverrides);
            TdtuPreferences.M3E_SUBJECT_COLORS.set(ctx, serialized);
            TdtuPreferences.syncToRuntimeConfig();
        } catch (Throwable ignored) {
        }
    }

    // -------------------------------------------------------------------------
    // Body Dispatcher & Analytics Contexts
    // -------------------------------------------------------------------------

    static final class WeekContext {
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

    static final class ExamContext {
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

    WeekContext buildWeekContext(TdtuM3eModels.WeekData curWeek, String weekStartIso, String todayIso) {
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

    ExamContext buildExamContext(String todayIso, String weekMondayIso) {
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

    boolean passesClassFilters(
            TdtuM3eModels.ScheduleClassItem item,
            Set<TdtuM3eModels.ScheduleClassItem> clashingSet,
            Map<TdtuM3eModels.ScheduleClassItem, TdtuScheduleAnalytics.ExamClassClash> exByClass
    ) {
        if (item == null) {
            return false;
        }
        boolean openedDay = widgetShowCancelled && widgetTimetableDateIso != null && !agendaAllWeek
                && widgetTimetableDateIso.equals(selectedDateIso)
                && widgetTimetableDateIso.equals(item.dateIso);
        if (hideAbsent && !openedDay && "absent".equalsIgnoreCase(item.status)) {
            return false;
        }
        if (conflictsOnly && !clashingSet.contains(item) && !exByClass.containsKey(item)) {
            return false;
        }
        return TdtuScheduleAnalytics.matchesClassQuery(item, searchQuery);
    }

    void renderBody(int animMode) {
        if (bodyCol == null) {
            return;
        }
        if (scrollView != null) {
            scrollView.resetSwipeState();
        }
        header.cancelCornerAnims();
        loader.syncRefreshBar();
        bodyCol.animate().setListener(null).cancel();
        bodyCol.setAlpha(1f);
        bodyCol.setScaleX(1f);
        bodyCol.setScaleY(1f);
        bodyCol.setTranslationX(0f);
        bodyCol.removeAllViews();

        if (!TdtuM3eSession.isLoggedIn()) {
            bodyCol.addView(uiHelpers.buildGuestCard(), M3eComponents.matchWrap());
            return;
        }

        if (section == SECTION_EXAMS) {
            examSection.renderExamsSection(animMode);
        } else {
            timetable.renderTimetableSection(animMode);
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

    // ---------------------------------------------------------------------
    // Pure day-shift and swipe-direction logic (public for unit tests)
    // ---------------------------------------------------------------------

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
        // Week indices follow server order, not necessarily chronological order.
        String nearest = null;
        int nearestIndex = -1;
        for (int i = 0; i < weeks.size(); i++) {
            TdtuM3eModels.WeekData w = weeks.get(i);
            if (w == null || w.startIso.isEmpty()) {
                continue;
            }
            if (deltaDays > 0) {
                if (w.startIso.compareTo(candidate) > 0 && (nearest == null || w.startIso.compareTo(nearest) < 0)) {
                    nearest = w.startIso;
                    nearestIndex = i;
                }
            } else {
                String end = w.endIso.isEmpty() ? TdtuM3eModels.addDaysToIsoDate(w.startIso, 6) : w.endIso;
                if (end != null && end.compareTo(candidate) < 0 && (nearest == null || end.compareTo(nearest) > 0)) {
                    nearest = end;
                    nearestIndex = i;
                }
            }
        }
        return nearest == null ? new DayShiftResult(currentDateIso, currentWeekIndex, false)
                : new DayShiftResult(nearest, nearestIndex, true);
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
}
