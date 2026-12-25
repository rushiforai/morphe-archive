package me.toidicakhia.extension.tdtu.m3e.screens;

import static me.toidicakhia.extension.tdtu.m3e.data.TdtuText.isBlank;
import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.InputMethodManager;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

import me.toidicakhia.extension.tdtu.m3e.M3eColorScheme;
import me.toidicakhia.extension.tdtu.m3e.M3eComponents;
import me.toidicakhia.extension.tdtu.m3e.M3eIcons;
import me.toidicakhia.extension.tdtu.m3e.M3eMotion;
import me.toidicakhia.extension.tdtu.m3e.M3eShapes;
import me.toidicakhia.extension.tdtu.m3e.M3eTypography;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eModels.ApiResult;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eStrings;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuSkillsModels.SkillsAnnouncement;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuSkillsModels.SkillsAttendance;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuSkillsModels.SkillsCourse;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuSkillsModels.SkillsDocument;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuSkillsModels.SkillsGroupMember;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuSkillsModels.SkillsLesson;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuSkillsModels.SkillsResult;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuSkillsModels.SkillsSubject;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuSkillsModels.SkillsSubmission;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuSkillsModels.SkillsUnit;

/**
 * Material 3 Expressive (MD3EX) renderer for TDTU ELearning - Skills LMS.
 * Pure Android View system (no AndroidX/Compose), zero emoji glyphs, zero PII/token logging.
 */
@SuppressWarnings("deprecation")
// shortcut: single renderer holds hub + course detail; split into M3eSkillsCourseRenderer when adding another LMS module.
public final class M3eSkillsRenderer {
    final M3eSkillsHome homeView = new M3eSkillsHome(this);

    final M3eSkillsCatalog catalogView = new M3eSkillsCatalog(this);

    final M3eSkillsCoursesView coursesView = new M3eSkillsCoursesView(this);

    final M3eSkillsCourseDetail courseDetail = new M3eSkillsCourseDetail(this);

    final M3eSkillsUnitsView unitsView = new M3eSkillsUnitsView(this);

    final M3eSkillsLoaders loaders = new M3eSkillsLoaders(this);

    final M3eSkillsUi uiBuilders = new M3eSkillsUi(this);

    final M3eSkillsText textHelpers = new M3eSkillsText(this);

    public interface Host {
        void onSkillsBack();

        void openPortalWeb(String title, String url);

        void handleUnauthorized();

        int getTopInsetPx();

        int getBottomClearancePx();
    }

    static final int MATCH = ViewGroup.LayoutParams.MATCH_PARENT;
    static final int WRAP = ViewGroup.LayoutParams.WRAP_CONTENT;
    static final int MAX_CONTENT_WIDTH_DP = 680;
    static final String MOODLE_ACADEMIC_URL = "https://elearning.tdtu.edu.vn/";
    static final String MIDDLE_DOT = " \u00B7 ";
    static final String EN_DASH = " \u2013 ";

    static final int VIEW_HOME = 0;
    static final int VIEW_CATALOG = 1;
    static final int VIEW_MY_COURSES = 2;
    static final int VIEW_ATTENDANCE = 3;
    static final int VIEW_COURSE_DETAIL = 4;
    static final int VIEW_UNITS = 5;
    static final int VIEW_UNIT_VIEWER = 6;
    static final int VIEW_NEWS_DETAIL = 7;

    static final int TAB_ONLINE = 0;
    static final int TAB_RESULTS = 1;
    static final int TAB_ATTENDANCE = 2;
    static final int TAB_REPORTS = 3;
    static final int TAB_GROUP = 4;
    static final int TAB_INFO = 5;

    static final Pattern SKILLS_REL_ATTR_PATTERN = Pattern.compile(
            "(?i)\\b(href|src)\\s*=\\s*([\"'])(/(?!/)[^\"']*)\\2"
    );
    static final Pattern SKILLS_SCHEME_REL_PATTERN = Pattern.compile(
            "(?i)\\b(href|src)\\s*=\\s*([\"'])(//[^\"']*)\\2"
    );
    static final Pattern LEADING_STUDENT_ID_PREFIX = Pattern.compile(
            "^[A-Za-z0-9]{6,14}\\s*[-\\u2013\\u2014:|\\u00B7]\\s+"
    );

    final Activity activity;
    final M3eScreen.HostActions hostActions;
    final Host host;
    M3eColorScheme scheme;

    ViewGroup activeContainer;
    private ScrollView activeScroll;
    private LinearLayout activeContentCol;
    private View activeTopScrim;
    private LinearLayout activeTopBarWrap;
    private int activeHeaderBarH = 0;
    private int activeTopInsetPx = 0;
    private boolean activeLand = false;
    HorizontalScrollView activeCourseTabScroll;
    LinearLayout catalogListHost;
    Runnable pendingCatalogFilterRunnable;
    private ImageView refreshIconView;
    Dialog activeSheetDialog;

    private int currentView = VIEW_HOME;
    int courseDetailOrigin = VIEW_MY_COURSES;
    int selectedTab = TAB_ONLINE;
    int courseTabScrollX = 0;
    String catalogQuery = "";
    int renderSeq = 0;
    int dataGen = 0;
    int refreshBatchSeq = 0;
    int lastStaleToastBatchSeq = -1;
    boolean inRefreshBatch = false;
    private int lastAnimateViewKey = -1;
    private final Map<Integer, Integer> scrollPositions = new HashMap<>();

    // Home / Hub lists
    List<SkillsAnnouncement> announcements = new ArrayList<>();
    boolean newsLoaded = false;
    boolean newsLoading = false;
    boolean newsFromCache = false;
    String newsError = "";

    List<SkillsSubject> subjects = new ArrayList<>();
    boolean subjectsLoaded = false;
    boolean subjectsLoading = false;
    boolean subjectsFromCache = false;
    String subjectsError = "";

    List<SkillsCourse> myCourses = new ArrayList<>();
    boolean coursesLoaded = false;
    boolean coursesLoading = false;
    boolean coursesFromCache = false;
    String coursesError = "";

    List<SkillsAttendance> aggregatedAttendance = new ArrayList<>();
    boolean aggAttLoaded = false;
    boolean aggAttLoading = false;
    boolean aggAttFromCache = false;
    String aggAttError = "";

    // Selected entities (preserved across theme & orientation changes)
    SkillsAnnouncement selectedNews;
    SkillsCourse selectedCourse;
    SkillsLesson selectedLesson;
    SkillsUnit selectedUnit;

    // Course-scoped caches
    String detailCourseId = "";
    SkillsCourse detailCourse;
    boolean detailLoading = false;
    boolean detailFromCache = false;
    String detailError = "";

    String rulesCourseId = "";
    String rulesHtml = "";
    boolean rulesLoading = false;
    boolean rulesFromCache = false;
    String rulesError = "";

    String resultsCourseId = "";
    SkillsResult courseResult;
    boolean resultsLoaded = false;
    boolean resultsLoading = false;
    boolean resultsFromCache = false;
    String resultsError = "";

    String courseAttCourseId = "";
    List<SkillsAttendance> courseAttendance = new ArrayList<>();
    boolean courseAttLoaded = false;
    boolean courseAttLoading = false;
    boolean courseAttFromCache = false;
    String courseAttError = "";

    String submissionsCourseId = "";
    List<SkillsSubmission> submissions = new ArrayList<>();
    boolean submissionsLoaded = false;
    boolean submissionsLoading = false;
    boolean submissionsFromCache = false;
    String submissionsError = "";

    String sampleReportsCourseId = "";
    List<SkillsDocument> sampleReports = new ArrayList<>();
    boolean sampleReportsLoaded = false;
    boolean sampleReportsLoading = false;

    String refDocsCourseId = "";
    List<SkillsDocument> refDocs = new ArrayList<>();
    boolean refDocsLoaded = false;
    boolean refDocsLoading = false;

    String groupRosterKey = "";
    List<SkillsGroupMember> groupMembers = new ArrayList<>();
    boolean groupLoaded = false;
    boolean groupLoading = false;
    boolean groupFromCache = false;
    String groupError = "";

    String lessonsCourseId = "";
    List<SkillsLesson> lessons = new ArrayList<>();
    boolean lessonsLoaded = false;
    boolean lessonsLoading = false;
    boolean lessonsFromCache = false;
    String lessonsError = "";

    long unitsLessonId = -1L;
    List<SkillsUnit> units = new ArrayList<>();
    boolean unitsLoaded = false;
    boolean unitsLoading = false;
    boolean unitsFromCache = false;
    String unitsError = "";

    long lessonFilesLessonId = -1L;
    List<SkillsDocument> lessonFiles = new ArrayList<>();
    boolean lessonFilesLoaded = false;
    boolean lessonFilesLoading = false;

    public M3eSkillsRenderer(
            Activity activity,
            M3eColorScheme scheme,
            M3eScreen.HostActions hostActions,
            Host host
    ) {
        this.activity = activity;
        this.scheme = scheme != null
                ? scheme
                : M3eColorScheme.resolve(activity, M3eColorScheme.SCHEME_TDTU_EXPRESSIVE, M3eColorScheme.MODE_DARK, true);
        this.hostActions = hostActions;
        this.host = host;
    }

    // -------------------------------------------------------------------------
    // Public lifecycle contract
    // -------------------------------------------------------------------------

    public void openHome(ViewGroup targetContainer) {
        if (targetContainer == null) {
            return;
        }
        saveCurrentScrollPosition();
        this.activeContainer = targetContainer;
        this.currentView = VIEW_HOME;
        this.renderSeq++;
        renderCurrent(targetContainer);
        loaders.loadHomeData(false);
    }

    public void renderCurrent(ViewGroup targetContainer) {
        if (targetContainer == null || activity == null) {
            return;
        }
        if (catalogListHost != null && pendingCatalogFilterRunnable != null) {
            catalogListHost.removeCallbacks(pendingCatalogFilterRunnable);
            pendingCatalogFilterRunnable = null;
        }
        this.activeContainer = targetContainer;
        this.activeContentCol = null;
        this.activeTopScrim = null;
        this.activeTopBarWrap = null;
        this.activeHeaderBarH = 0;
        this.activeTopInsetPx = 0;
        this.activeLand = false;
        this.activeCourseTabScroll = null;
        this.catalogListHost = null;
        this.refreshIconView = null;
        targetContainer.removeAllViews();

        FrameLayout shell = new FrameLayout(activity);
        shell.setBackgroundColor(scheme.background);

        boolean land = M3eComponents.isCompactLandscape(activity);
        int topInset = host != null ? Math.max(0, host.getTopInsetPx()) : 0;
        int bottomClear = host != null ? Math.max(0, host.getBottomClearancePx()) : 0;
        int headerBarH = M3eComponents.dp(activity, land ? 56 : 64);
        int headerPadTop = topInset + M3eComponents.dp(activity, land ? 4 : 8);
        int headerTotalBottom = headerPadTop + headerBarH + M3eComponents.dp(activity, 8);
        this.activeLand = land;
        this.activeHeaderBarH = headerBarH;
        this.activeTopInsetPx = topInset;

        // Scrollable content area underneath floating glass header
        ScrollView sv = new ScrollView(activity);
        sv.setVerticalScrollBarEnabled(false);
        sv.setClipToPadding(false);
        this.activeScroll = sv;

        boolean useWideHome = (currentView == VIEW_HOME && land);
        LinearLayout contentCol = uiBuilders.buildMeasuredContentColumn(!useWideHome);
        this.activeContentCol = contentCol;
        int hPad = M3eComponents.dp(activity, 16);
        contentCol.setPadding(
                hPad,
                headerTotalBottom + M3eComponents.dp(activity, 4),
                hPad,
                bottomClear + M3eComponents.dp(activity, land ? 18 : 26)
        );

        boolean shouldStagger = (lastAnimateViewKey != viewKey());
        lastAnimateViewKey = viewKey();

        switch (currentView) {
            case VIEW_HOME:
                homeView.buildHomeContent(contentCol, land, shouldStagger);
                break;
            case VIEW_CATALOG:
                catalogView.buildCatalogContent(contentCol, shouldStagger);
                break;
            case VIEW_MY_COURSES:
                coursesView.buildMyCoursesContent(contentCol, shouldStagger);
                break;
            case VIEW_ATTENDANCE:
                coursesView.buildAttendanceContent(contentCol, shouldStagger);
                break;
            case VIEW_COURSE_DETAIL:
                courseDetail.buildCourseDetailContent(contentCol, shouldStagger);
                break;
            case VIEW_UNITS:
                unitsView.buildUnitsContent(contentCol, shouldStagger);
                break;
            case VIEW_UNIT_VIEWER:
                unitsView.buildUnitViewerContent(contentCol);
                break;
            case VIEW_NEWS_DETAIL:
                unitsView.buildNewsDetailContent(contentCol);
                break;
            default:
                currentView = VIEW_HOME;
                homeView.buildHomeContent(contentCol, land, shouldStagger);
                break;
        }

        FrameLayout.LayoutParams colLp = new FrameLayout.LayoutParams(
                MATCH, WRAP, Gravity.CENTER_HORIZONTAL);
        sv.addView(contentCol, colLp);
        shell.addView(sv, new FrameLayout.LayoutParams(MATCH, MATCH));

        // Solid-to-transparent top scrim behind floating bar so scrolled HTML never bleeds behind status bar.
        View topScrim = new View(activity);
        this.activeTopScrim = topScrim;
        FrameLayout.LayoutParams scrimLp = new FrameLayout.LayoutParams(
                MATCH, headerTotalBottom + M3eComponents.dp(activity, 12));
        scrimLp.gravity = Gravity.TOP;
        shell.addView(topScrim, scrimLp);
        textHelpers.applyOpaqueTopScrim(topScrim);

        // Floating Expressive Glass Top Bar
        LinearLayout topBarWrap = M3eComponents.col(activity);
        this.activeTopBarWrap = topBarWrap;
        topBarWrap.setPadding(hPad, headerPadTop, hPad, 0);
        LinearLayout topBar = buildTopBar(headerBarH);
        topBarWrap.addView(topBar, new LinearLayout.LayoutParams(MATCH, headerBarH));

        if (isCurrentViewLoading()) {
            M3eComponents.WavyProgressView wavy = new M3eComponents.WavyProgressView(
                    activity, M3eComponents.WavyProgressView.Mode.LINEAR);
            wavy.applyScheme(scheme);
            wavy.setThicknessDp(3f);
            wavy.setAmplitudeDp(2.2f);
            wavy.setWavelengthDp(22f);
            wavy.setIndeterminate(true);
            topBarWrap.addView(wavy, M3eComponents.marginLp(
                    MATCH, M3eComponents.dp(activity, 8),
                    M3eComponents.dp(activity, 12), M3eComponents.dp(activity, 4),
                    M3eComponents.dp(activity, 12), 0));
        }

        FrameLayout.LayoutParams tbLp = new FrameLayout.LayoutParams(MATCH, WRAP);
        tbLp.gravity = Gravity.TOP;
        shell.addView(topBarWrap, tbLp);

        targetContainer.addView(shell, new ViewGroup.LayoutParams(MATCH, MATCH));

        // Restore saved scroll position if returning/rotating
        final Integer savedY = scrollPositions.get(viewKey());
        if (savedY != null && savedY > 0) {
            final ScrollView targetSv = sv;
            targetSv.post(() -> {
                if (targetSv == activeScroll) {
                    targetSv.scrollTo(0, savedY);
                }
            });
        }
    }

    public void updateInsets(int topInsetPx, int bottomClearancePx) {
        if (activity == null || activeContentCol == null) {
            return;
        }
        int top = Math.max(0, topInsetPx);
        int bottom = Math.max(0, bottomClearancePx);
        int hPad = M3eComponents.dp(activity, 16);
        int headerPadTop = top + M3eComponents.dp(activity, activeLand ? 4 : 8);
        int headerTotalBottom = headerPadTop + activeHeaderBarH + M3eComponents.dp(activity, 8);
        activeContentCol.setPadding(
                hPad,
                headerTotalBottom + M3eComponents.dp(activity, 4),
                hPad,
                bottom + M3eComponents.dp(activity, activeLand ? 18 : 26)
        );
        if (activeTopBarWrap != null) {
            activeTopBarWrap.setPadding(hPad, headerPadTop, hPad, 0);
        }
        if (activeTopScrim != null && top != activeTopInsetPx) {
            activeTopInsetPx = top;
            ViewGroup.LayoutParams scrimLp = activeTopScrim.getLayoutParams();
            int scrimH = headerTotalBottom + M3eComponents.dp(activity, 10);
            if (scrimLp != null && scrimLp.height != scrimH) {
                scrimLp.height = scrimH;
                activeTopScrim.setLayoutParams(scrimLp);
            }
            textHelpers.applyOpaqueTopScrim(activeTopScrim);
        }
    }

    public void cleanup() {
        if (catalogListHost != null && pendingCatalogFilterRunnable != null) {
            catalogListHost.removeCallbacks(pendingCatalogFilterRunnable);
            pendingCatalogFilterRunnable = null;
        }
        dismissActiveSheet();
    }

    public void refreshCurrent() {
        triggerRefreshCurrentView();
    }

    public void onThemeChanged(M3eColorScheme newScheme, ViewGroup targetContainer) {
        if (newScheme != null) {
            this.scheme = newScheme;
        }
        saveCurrentScrollPosition();
        dismissActiveSheet();
        if (targetContainer != null) {
            renderCurrent(targetContainer);
        }
    }

    public void onOrientationChanged(ViewGroup targetContainer) {
        saveCurrentScrollPosition();
        if (targetContainer != null) {
            renderCurrent(targetContainer);
        }
    }

    public void resetForAccountChange() {
        hideSoftKeyboard();
        dataGen++;
        renderSeq++;
        dismissActiveSheet();
        scrollPositions.clear();
        lastAnimateViewKey = -1;
        activeContentCol = null;
        activeTopScrim = null;
        activeTopBarWrap = null;
        activeHeaderBarH = 0;
        activeTopInsetPx = 0;
        activeLand = false;
        activeCourseTabScroll = null;

        currentView = VIEW_HOME;
        courseDetailOrigin = VIEW_MY_COURSES;
        selectedTab = TAB_ONLINE;
        courseTabScrollX = 0;
        catalogQuery = "";

        announcements = new ArrayList<>();
        newsLoaded = false;
        newsLoading = false;
        newsFromCache = false;
        newsError = "";

        subjects = new ArrayList<>();
        subjectsLoaded = false;
        subjectsLoading = false;
        subjectsFromCache = false;
        subjectsError = "";

        myCourses = new ArrayList<>();
        coursesLoaded = false;
        coursesLoading = false;
        coursesFromCache = false;
        coursesError = "";

        aggregatedAttendance = new ArrayList<>();
        aggAttLoaded = false;
        aggAttLoading = false;
        aggAttFromCache = false;
        aggAttError = "";

        selectedNews = null;
        selectedCourse = null;
        selectedLesson = null;
        selectedUnit = null;

        clearCourseScopedState();
        clearUnitScopedState();
    }

    public boolean onBackPressed(ViewGroup targetContainer) {
        if (activeSheetDialog != null && activeSheetDialog.isShowing()) {
            dismissActiveSheet();
            return true;
        }
        if (currentView == VIEW_HOME) {
            return false;
        }
        saveCurrentScrollPosition();
        if (currentView == VIEW_UNIT_VIEWER) {
            navigateTo(VIEW_UNITS, targetContainer, false);
        } else if (currentView == VIEW_UNITS) {
            navigateTo(VIEW_COURSE_DETAIL, targetContainer, false);
        } else if (currentView == VIEW_COURSE_DETAIL) {
            navigateTo(courseDetailOrigin == VIEW_HOME ? VIEW_HOME : VIEW_MY_COURSES, targetContainer, false);
        } else {
            navigateTo(VIEW_HOME, targetContainer, false);
        }
        return true;
    }

    // -------------------------------------------------------------------------
    // Navigation & state helpers
    // -------------------------------------------------------------------------

    void navigateTo(int nextView, ViewGroup targetContainer, boolean resetScroll) {
        ViewGroup container = targetContainer != null ? targetContainer : activeContainer;
        if (container == null) {
            return;
        }
        if (currentView == VIEW_CATALOG && nextView != VIEW_CATALOG) {
            hideSoftKeyboard();
        }
        saveCurrentScrollPosition();
        if (resetScroll) {
            scrollPositions.remove(viewKeyFor(nextView));
        }
        currentView = nextView;
        renderSeq++;
        lastAnimateViewKey = resetScroll ? -1 : viewKey();
        renderCurrent(container);
        if (!resetScroll) M3eMotion.animateSharedAxisX(container, null, -1, 220L);
    }

    void hideSoftKeyboard() {
        if (activity == null) {
            return;
        }
        try {
            View focused = activity.getCurrentFocus();
            android.os.IBinder token = focused != null
                    ? focused.getWindowToken()
                    : (activeContainer != null ? activeContainer.getWindowToken() : null);
            if (token != null) {
                InputMethodManager imm = (InputMethodManager) activity.getSystemService(Context.INPUT_METHOD_SERVICE);
                if (imm != null) {
                    imm.hideSoftInputFromWindow(token, 0);
                }
            }
            if (focused != null) {
                focused.clearFocus();
            }
        } catch (Throwable ignored) {
        }
    }

    void saveCurrentScrollPosition() {
        if (activeScroll != null) {
            scrollPositions.put(viewKey(), activeScroll.getScrollY());
        }
        if (activeCourseTabScroll != null) {
            courseTabScrollX = Math.max(0, activeCourseTabScroll.getScrollX());
        }
    }

    private int viewKey() {
        return viewKeyFor(currentView);
    }

    private int viewKeyFor(int view) {
        if (view == VIEW_COURSE_DETAIL) {
            return VIEW_COURSE_DETAIL * 10 + selectedTab;
        }
        return view * 10;
    }

    void clearCourseScopedState() {
        detailCourseId = "";
        detailCourse = null;
        detailLoading = false;
        detailFromCache = false;
        detailError = "";

        rulesCourseId = "";
        rulesHtml = "";
        rulesLoading = false;
        rulesFromCache = false;
        rulesError = "";

        resultsCourseId = "";
        courseResult = null;
        resultsLoaded = false;
        resultsLoading = false;
        resultsFromCache = false;
        resultsError = "";

        courseAttCourseId = "";
        courseAttendance = new ArrayList<>();
        courseAttLoaded = false;
        courseAttLoading = false;
        courseAttFromCache = false;
        courseAttError = "";

        submissionsCourseId = "";
        submissions = new ArrayList<>();
        submissionsLoaded = false;
        submissionsLoading = false;
        submissionsFromCache = false;
        submissionsError = "";

        sampleReportsCourseId = "";
        sampleReports = new ArrayList<>();
        sampleReportsLoaded = false;
        sampleReportsLoading = false;

        refDocsCourseId = "";
        refDocs = new ArrayList<>();
        refDocsLoaded = false;
        refDocsLoading = false;

        groupRosterKey = "";
        groupMembers = new ArrayList<>();
        groupLoaded = false;
        groupLoading = false;
        groupFromCache = false;
        groupError = "";

        lessonsCourseId = "";
        lessons = new ArrayList<>();
        lessonsLoaded = false;
        lessonsLoading = false;
        lessonsFromCache = false;
        lessonsError = "";
    }

    void clearUnitScopedState() {
        unitsLessonId = -1L;
        units = new ArrayList<>();
        unitsLoaded = false;
        unitsLoading = false;
        unitsFromCache = false;
        unitsError = "";

        lessonFilesLessonId = -1L;
        lessonFiles = new ArrayList<>();
        lessonFilesLoaded = false;
        lessonFilesLoading = false;
    }

    void dismissActiveSheet() {
        Dialog d = activeSheetDialog;
        activeSheetDialog = null;
        if (d != null) {
            try {
                if (d.isShowing()) {
                    d.dismiss();
                }
            } catch (Throwable ignored) {
            }
        }
    }

    private boolean isCurrentViewLoading() {
        switch (currentView) {
            case VIEW_HOME:
                return newsLoading || coursesLoading;
            case VIEW_CATALOG:
                return subjectsLoading;
            case VIEW_MY_COURSES:
                return coursesLoading;
            case VIEW_ATTENDANCE:
                return aggAttLoading;
            case VIEW_COURSE_DETAIL:
                switch (selectedTab) {
                    case TAB_ONLINE:
                        return lessonsLoading;
                    case TAB_RESULTS:
                        return resultsLoading || submissionsLoading;
                    case TAB_ATTENDANCE:
                        return courseAttLoading;
                    case TAB_REPORTS:
                        return submissionsLoading || sampleReportsLoading;
                    case TAB_GROUP:
                        return groupLoading;
                    case TAB_INFO:
                        return detailLoading || rulesLoading || refDocsLoading;
                    default:
                        return false;
                }
            case VIEW_UNITS:
                return unitsLoading || lessonFilesLoading;
            default:
                return false;
        }
    }

    boolean canUpdateUi(int expectedGen, int expectedView, int expectedSeq) {
        if (expectedGen != dataGen || activity == null || activity.isFinishing() || activity.isDestroyed()) {
            return false;
        }
        if (activeContainer == null || currentView != expectedView) {
            return false;
        }
        return expectedSeq < 0 || renderSeq == expectedSeq;
    }

    private void triggerRefreshCurrentView() {
        refreshBatchSeq++;
        inRefreshBatch = true;
        try {
            switch (currentView) {
                case VIEW_HOME:
                    loaders.loadHomeData(true);
                    break;
                case VIEW_CATALOG:
                    loaders.loadCatalog(true);
                    break;
                case VIEW_MY_COURSES:
                    loaders.loadMyCourses(true);
                    break;
                case VIEW_ATTENDANCE:
                    loaders.loadAggregatedAttendance(true);
                    break;
                case VIEW_COURSE_DETAIL:
                    if (selectedCourse != null) {
                        loaders.loadCourseDetailHeader(selectedCourse.courseId, true);
                        loaders.loadCourseTab(selectedTab, true);
                    }
                    break;
                case VIEW_UNITS:
                    if (selectedLesson != null) {
                        loaders.loadUnits(selectedLesson.id, true);
                        loaders.loadLessonFiles(selectedLesson.id, true);
                    }
                    break;
                default:
                    break;
            }
        } finally {
            inRefreshBatch = false;
        }
        if (activeContainer != null) {
            renderCurrent(activeContainer);
        }
        animateRefreshSpin();
    }

    private void animateRefreshSpin() {
        ImageView iv = refreshIconView;
        if (iv == null || !M3eMotion.areAnimationsEnabled()) {
            return;
        }
        iv.animate().cancel();
        iv.setRotation(0f);
        iv.animate()
                .rotation(360f)
                .setDuration(520L)
                .setInterpolator(M3eMotion.expressiveSpatial())
                .start();
    }

    void handleUnauthorizedIfNeeded(ApiResult<?> result) {
        if (result != null && result.unauthorized401 && host != null) {
            host.handleUnauthorized();
        }
    }

    // -------------------------------------------------------------------------
    // Top Bar (MD3EX Floating Glass)
    // -------------------------------------------------------------------------

    private LinearLayout buildTopBar(int barHeightPx) {
        LinearLayout bar = M3eComponents.hRow(activity);
        bar.setElevation(M3eComponents.dpF(activity, 6f));
        bar.setBackground(M3eShapes.roundedRectWithStroke(
                activity, M3eColorScheme.withAlpha(scheme.surfaceContainerHigh, 245), 28f,
                M3eColorScheme.withAlpha(scheme.outlineVariant, 110), 0.75f));
        int padH = M3eComponents.dp(activity, 6);
        bar.setPadding(padH, 0, padH, 0);

        FrameLayout backBtn = uiBuilders.buildTransparentIconButton(
                M3eIcons.Icon.BACK,
                TdtuM3eStrings.get("back"),
                scheme.onSurface,
                v -> {
                    if (currentView == VIEW_HOME) hideSoftKeyboard();
                    if (host != null) host.onSkillsBack();
                    else onBackPressed(activeContainer);
                }
        );
        bar.addView(backBtn, new LinearLayout.LayoutParams(
                M3eComponents.dp(activity, 48), M3eComponents.dp(activity, 48)));

        LinearLayout titleWrap = M3eComponents.col(activity);
        titleWrap.setGravity(Gravity.CENTER_VERTICAL);
        String title = resolveTopBarTitle();
        String sub = resolveTopBarSubtitle();
        TextView titleTv = M3eTypography.text(
                activity, title, M3eTypography.Role.TITLE_MEDIUM, scheme.onSurface);
        titleTv.setTypeface(M3eTypography.typeface(800));
        titleTv.setSingleLine(true);
        titleTv.setMaxLines(1);
        titleTv.setEllipsize(TextUtils.TruncateAt.END);
        titleWrap.addView(titleTv, M3eComponents.matchWrap());

        if (!isBlank(sub)) {
            TextView subTv = M3eTypography.text(
                    activity, sub, M3eTypography.Role.LABEL_SMALL, scheme.onSurfaceVariant);
            subTv.setSingleLine(true);
            subTv.setMaxLines(1);
            subTv.setEllipsize(TextUtils.TruncateAt.END);
            titleWrap.addView(subTv, M3eComponents.matchWrap());
        }
        LinearLayout.LayoutParams twLp = new LinearLayout.LayoutParams(0, WRAP, 1f);
        twLp.leftMargin = M3eComponents.dp(activity, 6);
        twLp.rightMargin = M3eComponents.dp(activity, 4);
        bar.addView(titleWrap, twLp);

        // Attendance QR shortcut -> dynamic GetMyQR Student ID Pass
        FrameLayout qrBtn = uiBuilders.buildTonalIconButton(
                M3eIcons.Icon.QR,
                TdtuM3eStrings.get("skills_qr_cd"),
                scheme.primaryContainer,
                scheme.onPrimaryContainer,
                v -> {
                    if (hostActions != null) {
                        hostActions.openStudentIdPass();
                    }
                }
        );
        bar.addView(qrBtn, M3eComponents.marginLp(
                M3eComponents.dp(activity, 48), M3eComponents.dp(activity, 48),
                0, 0, M3eComponents.dp(activity, 2), 0));

        if (currentView != VIEW_UNIT_VIEWER && currentView != VIEW_NEWS_DETAIL) {
            FrameLayout refreshBtn = uiBuilders.buildTransparentIconButton(
                    M3eIcons.Icon.REFRESH,
                    TdtuM3eStrings.get("fab_refresh"),
                    scheme.onSurfaceVariant,
                    v -> triggerRefreshCurrentView()
            );
            if (refreshBtn.getChildCount() > 0 && refreshBtn.getChildAt(0) instanceof ImageView) {
                this.refreshIconView = (ImageView) refreshBtn.getChildAt(0);
            }
            bar.addView(refreshBtn, new LinearLayout.LayoutParams(
                    M3eComponents.dp(activity, 48), M3eComponents.dp(activity, 48)));
        }

        bar.setMinimumHeight(barHeightPx);
        return bar;
    }

    private String resolveTopBarTitle() {
        switch (currentView) {
            case VIEW_CATALOG:
                return TdtuM3eStrings.get("skills_catalog");
            case VIEW_MY_COURSES:
                return TdtuM3eStrings.get("skills_my_courses");
            case VIEW_ATTENDANCE:
                return TdtuM3eStrings.get("skills_attendance");
            case VIEW_COURSE_DETAIL:
                return selectedCourse != null && !isBlank(selectedCourse.courseName)
                        ? selectedCourse.courseName
                        : TdtuM3eStrings.get("skills_title");
            case VIEW_UNITS:
                return selectedLesson != null && !isBlank(selectedLesson.lessonName)
                        ? selectedLesson.lessonName
                        : TdtuM3eStrings.get("skills_tab_online");
            case VIEW_UNIT_VIEWER:
                return selectedUnit != null && !isBlank(selectedUnit.unitName)
                        ? selectedUnit.unitName
                        : TdtuM3eStrings.get("skills_tab_online");
            case VIEW_NEWS_DETAIL:
                return TdtuM3eStrings.get("skills_announcements");
            case VIEW_HOME:
            default:
                return TdtuM3eStrings.get("skills_title");
        }
    }

    private String resolveTopBarSubtitle() {
        switch (currentView) {
            case VIEW_COURSE_DETAIL:
                if (selectedCourse != null) {
                    return M3eSkillsText.joinNonEmpty(MIDDLE_DOT, selectedCourse.subjectId, M3eSkillsText.formatGroupLabel(selectedCourse.groupId));
                }
                return "";
            case VIEW_UNITS:
                if (selectedCourse != null && !isBlank(selectedCourse.courseName)) {
                    return selectedCourse.courseName;
                }
                return "";
            case VIEW_UNIT_VIEWER:
                if (selectedLesson != null && !isBlank(selectedLesson.lessonName)) {
                    return selectedLesson.lessonName;
                }
                return "";
            case VIEW_CATALOG:
                return subjectsLoaded ? String.valueOf(subjects.size()) : "";
            case VIEW_MY_COURSES:
                return coursesLoaded ? String.valueOf(myCourses.size()) : "";
            default:
                return "";
        }
    }

}
