package me.toidicakhia.extension.tdtu.m3e.screens;

import android.annotation.TargetApi;
import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.os.Build;
import android.text.Editable;
import android.text.Html;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.TextPaint;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.text.method.LinkMovementMethod;
import android.text.style.BackgroundColorSpan;
import android.text.style.ClickableSpan;
import android.text.style.ForegroundColorSpan;
import android.text.style.URLSpan;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityNodeInfo;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Pattern;

import me.toidicakhia.extension.tdtu.m3e.M3eBlur;
import me.toidicakhia.extension.tdtu.m3e.M3eColorScheme;
import me.toidicakhia.extension.tdtu.m3e.M3eComponents;
import me.toidicakhia.extension.tdtu.m3e.M3eIcons;
import me.toidicakhia.extension.tdtu.m3e.M3eMotion;
import me.toidicakhia.extension.tdtu.m3e.M3eShapes;
import me.toidicakhia.extension.tdtu.m3e.M3eTypography;
import me.toidicakhia.extension.tdtu.m3e.TdtuM3eHost;
import me.toidicakhia.extension.tdtu.m3e.data.M3eImageLoader;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eApiClient;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eModels.ApiResult;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eStrings;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuSkillsApiClient;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuSkillsModels;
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

    public interface Host {
        void closeSkillsToHub();

        void openPortalWeb(String title, String url);

        void handleUnauthorized();

        int getTopInsetPx();

        int getBottomClearancePx();
    }

    private static final int MATCH = ViewGroup.LayoutParams.MATCH_PARENT;
    private static final int WRAP = ViewGroup.LayoutParams.WRAP_CONTENT;
    private static final int MAX_CONTENT_WIDTH_DP = 680;
    private static final String MOODLE_ACADEMIC_URL = "https://elearning.tdtu.edu.vn/";
    private static final String MIDDLE_DOT = " \u00B7 ";
    private static final String EN_DASH = " \u2013 ";

    private static final int VIEW_HOME = 0;
    private static final int VIEW_CATALOG = 1;
    private static final int VIEW_MY_COURSES = 2;
    private static final int VIEW_ATTENDANCE = 3;
    private static final int VIEW_COURSE_DETAIL = 4;
    private static final int VIEW_UNITS = 5;
    private static final int VIEW_UNIT_VIEWER = 6;
    private static final int VIEW_NEWS_DETAIL = 7;

    private static final int TAB_ONLINE = 0;
    private static final int TAB_RESULTS = 1;
    private static final int TAB_ATTENDANCE = 2;
    private static final int TAB_REPORTS = 3;
    private static final int TAB_GROUP = 4;
    private static final int TAB_INFO = 5;

    private static final Pattern SKILLS_REL_ATTR_PATTERN = Pattern.compile(
            "(?i)\\b(href|src)\\s*=\\s*([\"'])(/(?!/)[^\"']*)\\2"
    );
    private static final Pattern SKILLS_SCHEME_REL_PATTERN = Pattern.compile(
            "(?i)\\b(href|src)\\s*=\\s*([\"'])(//[^\"']*)\\2"
    );
    private static final Pattern LEADING_STUDENT_ID_PREFIX = Pattern.compile(
            "^[A-Za-z0-9]{6,14}\\s*[-\\u2013\\u2014:|\\u00B7]\\s+"
    );

    private final Activity activity;
    private final M3eScreen.HostActions hostActions;
    private final Host host;
    private M3eColorScheme scheme;

    private ViewGroup activeContainer;
    private ScrollView activeScroll;
    private LinearLayout activeContentCol;
    private View activeTopScrim;
    private LinearLayout activeTopBarWrap;
    private int activeHeaderBarH = 0;
    private int activeTopInsetPx = 0;
    private boolean activeLand = false;
    private HorizontalScrollView activeCourseTabScroll;
    private LinearLayout catalogListHost;
    private Runnable pendingCatalogFilterRunnable;
    private ImageView refreshIconView;
    private Dialog activeSheetDialog;

    private int currentView = VIEW_HOME;
    private int courseDetailOrigin = VIEW_MY_COURSES;
    private int selectedTab = TAB_ONLINE;
    private int courseTabScrollX = 0;
    private String catalogQuery = "";
    private int renderSeq = 0;
    private int dataGen = 0;
    private int refreshBatchSeq = 0;
    private int lastStaleToastBatchSeq = -1;
    private boolean inRefreshBatch = false;
    private int lastAnimateViewKey = -1;
    private final Map<Integer, Integer> scrollPositions = new HashMap<>();

    // Home / Hub lists
    private List<SkillsAnnouncement> announcements = new ArrayList<>();
    private boolean newsLoaded = false;
    private boolean newsLoading = false;
    private boolean newsFromCache = false;
    private String newsError = "";

    private List<SkillsSubject> subjects = new ArrayList<>();
    private boolean subjectsLoaded = false;
    private boolean subjectsLoading = false;
    private boolean subjectsFromCache = false;
    private String subjectsError = "";

    private List<SkillsCourse> myCourses = new ArrayList<>();
    private boolean coursesLoaded = false;
    private boolean coursesLoading = false;
    private boolean coursesFromCache = false;
    private String coursesError = "";

    private List<SkillsAttendance> aggregatedAttendance = new ArrayList<>();
    private boolean aggAttLoaded = false;
    private boolean aggAttLoading = false;
    private boolean aggAttFromCache = false;
    private String aggAttError = "";

    // Selected entities (preserved across theme & orientation changes)
    private SkillsAnnouncement selectedNews;
    private SkillsCourse selectedCourse;
    private SkillsLesson selectedLesson;
    private SkillsUnit selectedUnit;

    // Course-scoped caches
    private String detailCourseId = "";
    private SkillsCourse detailCourse;
    private boolean detailLoading = false;
    private boolean detailFromCache = false;
    private String detailError = "";

    private String rulesCourseId = "";
    private String rulesHtml = "";
    private boolean rulesLoading = false;
    private boolean rulesFromCache = false;
    private String rulesError = "";

    private String resultsCourseId = "";
    private SkillsResult courseResult;
    private boolean resultsLoaded = false;
    private boolean resultsLoading = false;
    private boolean resultsFromCache = false;
    private String resultsError = "";

    private String courseAttCourseId = "";
    private List<SkillsAttendance> courseAttendance = new ArrayList<>();
    private boolean courseAttLoaded = false;
    private boolean courseAttLoading = false;
    private boolean courseAttFromCache = false;
    private String courseAttError = "";

    private String submissionsCourseId = "";
    private List<SkillsSubmission> submissions = new ArrayList<>();
    private boolean submissionsLoaded = false;
    private boolean submissionsLoading = false;
    private boolean submissionsFromCache = false;
    private String submissionsError = "";

    private String sampleReportsCourseId = "";
    private List<SkillsDocument> sampleReports = new ArrayList<>();
    private boolean sampleReportsLoaded = false;
    private boolean sampleReportsLoading = false;

    private String refDocsCourseId = "";
    private List<SkillsDocument> refDocs = new ArrayList<>();
    private boolean refDocsLoaded = false;
    private boolean refDocsLoading = false;

    private String groupRosterKey = "";
    private List<SkillsGroupMember> groupMembers = new ArrayList<>();
    private boolean groupLoaded = false;
    private boolean groupLoading = false;
    private boolean groupFromCache = false;
    private String groupError = "";

    private String lessonsCourseId = "";
    private List<SkillsLesson> lessons = new ArrayList<>();
    private boolean lessonsLoaded = false;
    private boolean lessonsLoading = false;
    private boolean lessonsFromCache = false;
    private String lessonsError = "";

    private long unitsLessonId = -1L;
    private List<SkillsUnit> units = new ArrayList<>();
    private boolean unitsLoaded = false;
    private boolean unitsLoading = false;
    private boolean unitsFromCache = false;
    private String unitsError = "";

    private long lessonFilesLessonId = -1L;
    private List<SkillsDocument> lessonFiles = new ArrayList<>();
    private boolean lessonFilesLoaded = false;
    private boolean lessonFilesLoading = false;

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
        loadHomeData(false);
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
        LinearLayout contentCol = buildMeasuredContentColumn(!useWideHome);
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
                buildHomeContent(contentCol, land, shouldStagger);
                break;
            case VIEW_CATALOG:
                buildCatalogContent(contentCol, shouldStagger);
                break;
            case VIEW_MY_COURSES:
                buildMyCoursesContent(contentCol, shouldStagger);
                break;
            case VIEW_ATTENDANCE:
                buildAttendanceContent(contentCol, shouldStagger);
                break;
            case VIEW_COURSE_DETAIL:
                buildCourseDetailContent(contentCol, shouldStagger);
                break;
            case VIEW_UNITS:
                buildUnitsContent(contentCol, shouldStagger);
                break;
            case VIEW_UNIT_VIEWER:
                buildUnitViewerContent(contentCol);
                break;
            case VIEW_NEWS_DETAIL:
                buildNewsDetailContent(contentCol);
                break;
            default:
                currentView = VIEW_HOME;
                buildHomeContent(contentCol, land, shouldStagger);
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
        applyOpaqueTopScrim(topScrim);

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
            applyOpaqueTopScrim(activeTopScrim);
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

    private void navigateTo(int nextView, ViewGroup targetContainer, boolean resetScroll) {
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
        lastAnimateViewKey = -1;
        renderCurrent(container);
    }

    private void hideSoftKeyboard() {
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

    private void saveCurrentScrollPosition() {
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

    private void clearCourseScopedState() {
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

    private void clearUnitScopedState() {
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

    private void dismissActiveSheet() {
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

    private boolean canUpdateUi(int expectedGen, int expectedView, int expectedSeq) {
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
                    loadHomeData(true);
                    break;
                case VIEW_CATALOG:
                    loadCatalog(true);
                    break;
                case VIEW_MY_COURSES:
                    loadMyCourses(true);
                    break;
                case VIEW_ATTENDANCE:
                    loadAggregatedAttendance(true);
                    break;
                case VIEW_COURSE_DETAIL:
                    if (selectedCourse != null) {
                        loadCourseDetailHeader(selectedCourse.courseId, true);
                        loadCourseTab(selectedTab, true);
                    }
                    break;
                case VIEW_UNITS:
                    if (selectedLesson != null) {
                        loadUnits(selectedLesson.id, true);
                        loadLessonFiles(selectedLesson.id, true);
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

    private void handleUnauthorizedIfNeeded(ApiResult<?> result) {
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

        FrameLayout backBtn = buildTransparentIconButton(
                M3eIcons.Icon.BACK,
                TdtuM3eStrings.get("back"),
                scheme.onSurface,
                v -> {
                    if (!onBackPressed(activeContainer) && host != null) {
                        hideSoftKeyboard();
                        host.closeSkillsToHub();
                    }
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
        FrameLayout qrBtn = buildTonalIconButton(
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
            FrameLayout refreshBtn = buildTransparentIconButton(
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
                    return joinNonEmpty(MIDDLE_DOT, selectedCourse.subjectId, formatGroupLabel(selectedCourse.groupId));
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

    // -------------------------------------------------------------------------
    // VIEW_HOME — Expressive Hero + 3 Sculpted Action Tiles + Announcements
    // -------------------------------------------------------------------------

    private void buildHomeContent(LinearLayout root, boolean compactLandscape, boolean stagger) {
        List<View> animateList = new ArrayList<>();

        if (compactLandscape) {
            LinearLayout split = new LinearLayout(activity);
            split.setOrientation(LinearLayout.HORIZONTAL);
            split.setGravity(Gravity.TOP);

            LinearLayout leftCol = M3eComponents.col(activity);
            View hero = buildHomeHeroCard(true);
            leftCol.addView(hero, M3eComponents.matchWrap());
            animateList.add(hero);

            View tiles = buildHomeActionTiles(true);
            leftCol.addView(tiles, M3eComponents.marginLp(
                    MATCH, WRAP, 0, M3eComponents.dp(activity, 12), 0, 0));
            animateList.add(tiles);

            View links = buildFooterLinks();
            leftCol.addView(links, M3eComponents.marginLp(
                    MATCH, WRAP, 0, M3eComponents.dp(activity, 14), 0, 0));
            animateList.add(links);

            LinearLayout rightCol = M3eComponents.col(activity);
            buildAnnouncementsSection(rightCol, animateList);

            split.addView(leftCol, new LinearLayout.LayoutParams(0, WRAP, 0.46f));
            split.addView(M3eComponents.hSpacer(activity, 16));
            split.addView(rightCol, new LinearLayout.LayoutParams(0, WRAP, 0.54f));
            root.addView(split, M3eComponents.matchWrap());
        } else {
            View hero = buildHomeHeroCard(false);
            root.addView(hero, M3eComponents.matchWrap());
            animateList.add(hero);

            View tiles = buildHomeActionTiles(false);
            root.addView(tiles, M3eComponents.marginLp(
                    MATCH, WRAP, 0, M3eComponents.dp(activity, 14), 0, 0));
            animateList.add(tiles);

            LinearLayout newsWrap = M3eComponents.col(activity);
            buildAnnouncementsSection(newsWrap, animateList);
            root.addView(newsWrap, M3eComponents.marginLp(
                    MATCH, WRAP, 0, M3eComponents.dp(activity, 20), 0, 0));

            View links = buildFooterLinks();
            root.addView(links, M3eComponents.marginLp(
                    MATCH, WRAP, 0, M3eComponents.dp(activity, 22), 0, 0));
            animateList.add(links);
        }

        if (stagger) {
            M3eMotion.staggerEntrance(animateList, 0L, 42L);
        }
    }

    private View buildHomeHeroCard(boolean compact) {
        FrameLayout card = new FrameLayout(activity);
        card.setBackground(M3eShapes.roundedRect(activity, scheme.primaryContainer, compact ? 24f : 32f));
        M3eShapes.clipToRoundedRect(card, compact ? 24f : 32f);

        // Decorative organic shapes tucked cleanly into the trailing corner
        M3eShapes.ExpressiveShapeView burst = new M3eShapes.ExpressiveShapeView(
                activity,
                M3eShapes.ShapeType.SOFT_BURST,
                M3eColorScheme.withAlpha(scheme.primary, scheme.isDark ? 68 : 40)
        );
        burst.setRotationDeg(18f);
        burst.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        int burstSz = M3eComponents.dp(activity, compact ? 88 : 116);
        FrameLayout.LayoutParams burstLp = new FrameLayout.LayoutParams(burstSz, burstSz);
        burstLp.gravity = Gravity.TOP | Gravity.END;
        burstLp.topMargin = -M3eComponents.dp(activity, 24);
        burstLp.rightMargin = -M3eComponents.dp(activity, 22);
        card.addView(burst, burstLp);

        M3eShapes.ExpressiveShapeView cookie = new M3eShapes.ExpressiveShapeView(
                activity,
                M3eShapes.ShapeType.COOKIE_7,
                M3eColorScheme.withAlpha(scheme.tertiary, scheme.isDark ? 72 : 46)
        );
        cookie.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        int cSz = M3eComponents.dp(activity, compact ? 42 : 52);
        FrameLayout.LayoutParams cLp = new FrameLayout.LayoutParams(cSz, cSz);
        cLp.gravity = Gravity.BOTTOM | Gravity.END;
        cLp.bottomMargin = -M3eComponents.dp(activity, 12);
        cLp.rightMargin = M3eComponents.dp(activity, compact ? 38 : 54);
        card.addView(cookie, cLp);

        LinearLayout inner = M3eComponents.col(activity);
        int padH = M3eComponents.dp(activity, compact ? 16 : 22);
        int padV = M3eComponents.dp(activity, compact ? 14 : 20);
        inner.setPadding(padH, padV, padH, padV);

        LinearLayout badgeRow = M3eComponents.hRow(activity);
        badgeRow.addView(M3eScreenKit.buildSmallPill(
                activity,
                M3eIcons.Icon.SPARKLE,
                TdtuM3eStrings.get("skills_title"),
                M3eColorScheme.withAlpha(scheme.primary, 36),
                scheme.onPrimaryContainer,
                false
        ));
        if (coursesLoaded && !myCourses.isEmpty()) {
            badgeRow.addView(M3eComponents.hSpacer(activity, 8));
            badgeRow.addView(M3eScreenKit.buildSmallPill(
                    activity,
                    M3eIcons.Icon.CHECK,
                    myCourses.size() + " " + TdtuM3eStrings.get("skills_enrolled"),
                    scheme.secondaryContainer,
                    scheme.onSecondaryContainer,
                    true
            ));
        }
        inner.addView(badgeRow, M3eComponents.wrapWrap());

        TextView headline = M3eTypography.text(
                activity,
                TdtuM3eStrings.get("skills_sub"),
                compact ? M3eTypography.Role.TITLE_MEDIUM : M3eTypography.Role.HEADLINE_MEDIUM,
                scheme.onPrimaryContainer
        );
        headline.setTypeface(M3eTypography.typeface(800));
        headline.setMaxLines(3);
        inner.addView(headline, M3eComponents.marginLp(
                MATCH, WRAP, 0, M3eComponents.dp(activity, compact ? 8 : 12),
                M3eComponents.dp(activity, compact ? 16 : 28), 0));

        if (newsFromCache || coursesFromCache) {
            inner.addView(M3eScreenKit.buildSmallPill(
                    activity,
                    M3eIcons.Icon.INFO,
                    TdtuM3eStrings.get("cached_offline_hint"),
                    M3eColorScheme.withAlpha(scheme.onPrimaryContainer, 24),
                    scheme.onPrimaryContainer,
                    false
            ), M3eComponents.marginLp(WRAP, WRAP, 0, M3eComponents.dp(activity, 10), 0, 0));
        }

        card.addView(inner, new FrameLayout.LayoutParams(MATCH, WRAP));
        return card;
    }

    private View buildHomeActionTiles(boolean compact) {
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.TOP);

        View catalogTile = buildActionTile(
                M3eShapes.ShapeType.COOKIE_4,
                M3eIcons.Icon.BOOK,
                TdtuM3eStrings.get("skills_catalog"),
                scheme.primaryContainer,
                scheme.onPrimaryContainer,
                scheme.primary,
                scheme.onPrimary,
                0,
                compact,
                v -> {
                    navigateTo(VIEW_CATALOG, activeContainer, true);
                    loadCatalog(false);
                }
        );

        int enrolledCount = coursesLoaded ? myCourses.size() : 0;
        View myCoursesTile = buildActionTile(
                M3eShapes.ShapeType.GEM,
                M3eIcons.Icon.STAR,
                TdtuM3eStrings.get("skills_my_courses"),
                scheme.secondaryContainer,
                scheme.onSecondaryContainer,
                scheme.secondary,
                scheme.onSecondary,
                enrolledCount,
                compact,
                v -> {
                    navigateTo(VIEW_MY_COURSES, activeContainer, true);
                    loadMyCourses(false);
                }
        );

        View attendanceTile = buildActionTile(
                M3eShapes.ShapeType.CLOVER_4,
                M3eIcons.Icon.CALENDAR,
                TdtuM3eStrings.get("skills_attendance"),
                scheme.tertiaryContainer,
                scheme.onTertiaryContainer,
                scheme.tertiary,
                scheme.onTertiary,
                0,
                compact,
                v -> {
                    navigateTo(VIEW_ATTENDANCE, activeContainer, true);
                    loadAggregatedAttendance(false);
                }
        );

        int gap = M3eComponents.dp(activity, compact ? 8 : 10);
        LinearLayout.LayoutParams lp1 = new LinearLayout.LayoutParams(0, WRAP, 1f);
        LinearLayout.LayoutParams lp2 = new LinearLayout.LayoutParams(0, WRAP, 1f);
        lp2.leftMargin = gap;
        LinearLayout.LayoutParams lp3 = new LinearLayout.LayoutParams(0, WRAP, 1f);
        lp3.leftMargin = gap;
        row.addView(catalogTile, lp1);
        row.addView(myCoursesTile, lp2);
        row.addView(attendanceTile, lp3);
        return row;
    }

    private View buildActionTile(
            M3eShapes.ShapeType shape,
            M3eIcons.Icon icon,
            String label,
            int medallionBg,
            int medallionFg,
            int badgeBg,
            int badgeFg,
            int badgeCount,
            boolean compact,
            View.OnClickListener onClick
    ) {
        FrameLayout outer = new FrameLayout(activity);
        outer.setClickable(true);
        outer.setFocusable(true);
        outer.setMinimumHeight(M3eComponents.dp(activity, compact ? 98 : 120));
        outer.setBackground(new RippleDrawable(
                ColorStateList.valueOf(M3eColorScheme.withAlpha(scheme.onSurface, 28)),
                M3eShapes.roundedRectWithStroke(
                        activity, scheme.surfaceContainer, 24f,
                        M3eColorScheme.withAlpha(scheme.outlineVariant, 90), 0.75f),
                M3eShapes.roundedRect(activity, Color.WHITE, 24f)
        ));
        applyButtonAccessibility(outer);

        LinearLayout inner = M3eComponents.col(activity);
        inner.setGravity(Gravity.CENTER_HORIZONTAL);
        int padH = M3eComponents.dp(activity, compact ? 6 : 8);
        int padV = M3eComponents.dp(activity, compact ? 10 : 14);
        inner.setPadding(padH, padV, padH, padV);

        FrameLayout medallionWrap = new FrameLayout(activity);
        int medSize = M3eComponents.dp(activity, compact ? 44 : 52);
        M3eShapes.ExpressiveShapeView medallion = new M3eShapes.ExpressiveShapeView(
                activity, shape, medallionBg);
        medallion.setIcon(M3eIcons.get(activity, icon, compact ? 20f : 23f, medallionFg), 0.48f);
        medallionWrap.addView(medallion, new FrameLayout.LayoutParams(medSize, medSize, Gravity.CENTER));
        inner.addView(medallionWrap, new LinearLayout.LayoutParams(medSize, medSize));

        TextView tv = M3eTypography.text(
                activity, label,
                compact ? M3eTypography.Role.LABEL_SMALL : M3eTypography.Role.LABEL_MEDIUM,
                scheme.onSurface
        );
        tv.setGravity(Gravity.CENTER_HORIZONTAL);
        tv.setMaxLines(2);
        tv.setTypeface(M3eTypography.typeface(700));
        tv.setLineSpacing(0f, 1.15f);
        inner.addView(tv, M3eComponents.marginLp(
                MATCH, WRAP, 0, M3eComponents.dp(activity, compact ? 6 : 10), 0, 0));

        outer.addView(inner, new FrameLayout.LayoutParams(MATCH, WRAP, Gravity.CENTER));

        if (badgeCount > 0) {
            TextView badge = M3eTypography.tabularText(
                    activity, String.valueOf(badgeCount), M3eTypography.Role.LABEL_SMALL, badgeFg);
            badge.setGravity(Gravity.CENTER);
            badge.setMinWidth(M3eComponents.dp(activity, 22));
            badge.setMinHeight(M3eComponents.dp(activity, 22));
            badge.setPadding(
                    M3eComponents.dp(activity, 6), M3eComponents.dp(activity, 2),
                    M3eComponents.dp(activity, 6), M3eComponents.dp(activity, 2));
            badge.setBackground(M3eShapes.pill(badgeBg));
            FrameLayout.LayoutParams bLp = new FrameLayout.LayoutParams(WRAP, WRAP);
            bLp.gravity = Gravity.TOP | Gravity.END;
            bLp.topMargin = M3eComponents.dp(activity, 8);
            bLp.rightMargin = M3eComponents.dp(activity, 8);
            outer.addView(badge, bLp);
        }

        M3eMotion.attachSpringPress(outer, 0.93f);
        outer.setOnClickListener(onClick);
        return outer;
    }

    private void buildAnnouncementsSection(LinearLayout parent, List<View> animateList) {
        LinearLayout header = buildSectionHeader(
                M3eIcons.Icon.BELL,
                TdtuM3eStrings.get("skills_announcements"),
                newsFromCache ? TdtuM3eStrings.get("cached_offline_hint") : null
        );
        parent.addView(header, M3eComponents.matchWrap());
        animateList.add(header);

        if (newsLoading && !newsLoaded) {
            View loading = M3eScreenKit.buildLoadingCard(activity, scheme);
            parent.addView(loading, M3eComponents.marginLp(
                    MATCH, WRAP, 0, M3eComponents.dp(activity, 10), 0, 0));
            return;
        }
        if (!isBlank(newsError) && announcements.isEmpty()) {
            View err = M3eScreenKit.buildErrorCard(activity, scheme, newsError, v -> loadHomeData(true));
            parent.addView(err, M3eComponents.marginLp(
                    MATCH, WRAP, 0, M3eComponents.dp(activity, 10), 0, 0));
            return;
        }
        if (announcements.isEmpty()) {
            View empty = M3eScreenKit.buildEmptyCard(
                    activity, scheme, TdtuM3eStrings.get("skills_announcements_empty"));
            parent.addView(empty, M3eComponents.marginLp(
                    MATCH, WRAP, 0, M3eComponents.dp(activity, 10), 0, 0));
            return;
        }

        M3eComponents.SegmentedListContainer list = new M3eComponents.SegmentedListContainer(activity, scheme);
        for (int i = 0; i < announcements.size(); i++) {
            final SkillsAnnouncement item = announcements.get(i);
            LinearLayout row = M3eComponents.hRow(activity);
            int padH = M3eComponents.dp(activity, 14);
            int padV = M3eComponents.dp(activity, 13);
            row.setPadding(padH, padV, padH, padV);
            row.setMinimumHeight(M3eComponents.dp(activity, 64));

            M3eShapes.ExpressiveShapeView bellBadge = new M3eShapes.ExpressiveShapeView(
                    activity, M3eShapes.ShapeType.ARCH, scheme.tertiaryContainer);
            bellBadge.setIcon(M3eIcons.get(activity, M3eIcons.Icon.BELL, 18f, scheme.onTertiaryContainer), 0.50f);
            row.addView(bellBadge, M3eComponents.marginLp(
                    M3eComponents.dp(activity, 40), M3eComponents.dp(activity, 40),
                    0, 0, M3eComponents.dp(activity, 12), 0));

            LinearLayout textCol = M3eComponents.col(activity);
            TextView titleTv = M3eTypography.text(
                    activity, safeStr(item.title), M3eTypography.Role.TITLE_SMALL, scheme.onSurface);
            titleTv.setMaxLines(2);
            titleTv.setEllipsize(TextUtils.TruncateAt.END);
            textCol.addView(titleTv, M3eComponents.matchWrap());

            LinearLayout metaRow = M3eComponents.hRow(activity);
            String postDate = formatSkillsDate(item.postDateStr);
            if (!isBlank(postDate)) {
                metaRow.addView(M3eScreenKit.buildSmallPill(
                        activity,
                        M3eIcons.Icon.CLOCK,
                        postDate,
                        scheme.surfaceContainerHigh,
                        scheme.onSurfaceVariant,
                        true
                ));
            }
            String termTag = !isBlank(item.term) ? item.term : joinNonEmpty(" ", item.semester, item.academicYear);
            if (!isBlank(termTag)) {
                if (metaRow.getChildCount() > 0) {
                    metaRow.addView(M3eComponents.hSpacer(activity, 6));
                }
                metaRow.addView(M3eScreenKit.buildSmallPill(
                        activity,
                        null,
                        termTag,
                        scheme.secondaryContainer,
                        scheme.onSecondaryContainer,
                        false
                ));
            }
            if (metaRow.getChildCount() > 0) {
                textCol.addView(metaRow, M3eComponents.marginLp(
                        WRAP, WRAP, 0, M3eComponents.dp(activity, 6), 0, 0));
            }
            row.addView(textCol, new LinearLayout.LayoutParams(0, WRAP, 1f));

            ImageView chev = new ImageView(activity);
            chev.setImageDrawable(M3eIcons.get(activity, M3eIcons.Icon.CHEVRON_RIGHT, 18f, scheme.onSurfaceVariant));
            chev.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            row.addView(chev, M3eComponents.marginLp(
                    M3eComponents.dp(activity, 18), M3eComponents.dp(activity, 18),
                    M3eComponents.dp(activity, 8), 0, 0, 0));

            list.addRow(row, v -> {
                selectedNews = item;
                navigateTo(VIEW_NEWS_DETAIL, activeContainer, true);
            });
            animateList.add(row);
        }
        parent.addView(list, M3eComponents.marginLp(
                MATCH, WRAP, 0, M3eComponents.dp(activity, 10), 0, 0));
    }

    private View buildFooterLinks() {
        LinearLayout wrap = M3eComponents.col(activity);
        wrap.addView(buildSectionHeader(
                M3eIcons.Icon.EXTERNAL,
                TdtuM3eStrings.get("skills_portals_section"),
                null
        ), M3eComponents.marginLp(MATCH, WRAP, 0, 0, 0, M3eComponents.dp(activity, 8)));

        M3eComponents.SegmentedListContainer list = new M3eComponents.SegmentedListContainer(activity, scheme);
        list.addRow(buildPortalRow(
                M3eShapes.ShapeType.SOFT_BURST,
                scheme.primaryContainer,
                scheme.onPrimaryContainer,
                M3eIcons.Icon.EXTERNAL,
                TdtuM3eStrings.get("skills_open_web"),
                TdtuM3eStrings.get("skills_web_sub")
        ), v -> openPortal(TdtuM3eStrings.get("skills_title"), TdtuSkillsModels.SKILLS_BASE_URL + "/"));

        list.addRow(buildPortalRow(
                M3eShapes.ShapeType.COOKIE_4,
                scheme.secondaryContainer,
                scheme.onSecondaryContainer,
                M3eIcons.Icon.BOOK,
                TdtuM3eStrings.get("skills_moodle_academic"),
                TdtuM3eStrings.get("skills_academic_sub")
        ), v -> openPortal(TdtuM3eStrings.get("skills_moodle_academic"), MOODLE_ACADEMIC_URL));

        wrap.addView(list, M3eComponents.matchWrap());
        return wrap;
    }

    private View buildPortalRow(
            M3eShapes.ShapeType shape,
            int badgeBg,
            int badgeFg,
            M3eIcons.Icon icon,
            String title,
            String subtitle
    ) {
        LinearLayout row = M3eComponents.hRow(activity);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setMinimumHeight(M3eComponents.dp(activity, 64));
        row.setPadding(
                M3eComponents.dp(activity, 14), M3eComponents.dp(activity, 12),
                M3eComponents.dp(activity, 14), M3eComponents.dp(activity, 12));

        FrameLayout medallion = new FrameLayout(activity);
        int mSz = M3eComponents.dp(activity, 44);
        M3eShapes.ExpressiveShapeView shapeView = new M3eShapes.ExpressiveShapeView(activity, shape, badgeBg);
        shapeView.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        medallion.addView(shapeView, new FrameLayout.LayoutParams(MATCH, MATCH));
        ImageView iconIv = new ImageView(activity);
        iconIv.setImageDrawable(M3eIcons.get(activity, icon, 20f, badgeFg));
        iconIv.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        medallion.addView(iconIv, new FrameLayout.LayoutParams(
                M3eComponents.dp(activity, 20), M3eComponents.dp(activity, 20), Gravity.CENTER));
        row.addView(medallion, M3eComponents.marginLp(
                mSz, mSz, 0, 0, M3eComponents.dp(activity, 14), 0));

        LinearLayout textCol = M3eComponents.col(activity);
        TextView titleTv = M3eTypography.text(activity, title, M3eTypography.Role.TITLE_SMALL, scheme.onSurface);
        titleTv.setTypeface(M3eTypography.typeface(800));
        textCol.addView(titleTv, M3eComponents.matchWrap());
        if (!isBlank(subtitle)) {
            TextView subTv = M3eTypography.text(activity, subtitle, M3eTypography.Role.BODY_SMALL, scheme.onSurfaceVariant);
            subTv.setMaxLines(2);
            subTv.setEllipsize(TextUtils.TruncateAt.END);
            textCol.addView(subTv, M3eComponents.marginLp(
                    MATCH, WRAP, 0, M3eComponents.dp(activity, 2), 0, 0));
        }
        row.addView(textCol, new LinearLayout.LayoutParams(0, WRAP, 1f));

        FrameLayout arrowWrap = new FrameLayout(activity);
        int aSz = M3eComponents.dp(activity, 32);
        arrowWrap.setBackground(M3eShapes.roundedRect(activity, scheme.surfaceContainerHighest, 16f));
        ImageView arrowIv = new ImageView(activity);
        arrowIv.setImageDrawable(M3eIcons.get(activity, M3eIcons.Icon.CHEVRON_RIGHT, 16f, scheme.onSurfaceVariant));
        arrowIv.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        arrowWrap.addView(arrowIv, new FrameLayout.LayoutParams(
                M3eComponents.dp(activity, 16), M3eComponents.dp(activity, 16), Gravity.CENTER));
        row.addView(arrowWrap, M3eComponents.marginLp(
                aSz, aSz, M3eComponents.dp(activity, 10), 0, 0, 0));
        return row;
    }

    // -------------------------------------------------------------------------
    // VIEW_CATALOG — Searchable Skills Subject Catalog
    // -------------------------------------------------------------------------

    private void buildCatalogContent(LinearLayout root, boolean stagger) {
        View searchBar = buildStableCatalogSearchBar(TdtuM3eStrings.get("skills_search_hint"));
        root.addView(searchBar, M3eComponents.matchWrap());

        if (subjectsFromCache) {
            root.addView(M3eScreenKit.buildSmallPill(
                    activity, M3eIcons.Icon.INFO, TdtuM3eStrings.get("cached_offline_hint"),
                    scheme.secondaryContainer, scheme.onSecondaryContainer, false
            ), M3eComponents.marginLp(WRAP, WRAP, 0, M3eComponents.dp(activity, 10), 0, 0));
        }

        catalogListHost = M3eComponents.col(activity);
        root.addView(catalogListHost, M3eComponents.marginLp(
                MATCH, WRAP, 0, M3eComponents.dp(activity, 12), 0, 0));
        populateCatalogList(stagger);
    }

    private View buildStableCatalogSearchBar(String hint) {
        LinearLayout bar = M3eComponents.hRow(activity);
        bar.setMinimumHeight(M3eComponents.dp(activity, 52));
        bar.setPadding(
                M3eComponents.dp(activity, 16), M3eComponents.dp(activity, 4),
                M3eComponents.dp(activity, 4), M3eComponents.dp(activity, 4));
        bar.setBackground(M3eShapes.roundedRectWithStroke(
                activity, scheme.surfaceContainerHigh, 28f, scheme.outlineVariant, 0.75f));

        ImageView searchIcon = new ImageView(activity);
        searchIcon.setImageDrawable(M3eIcons.get(activity, M3eIcons.Icon.SEARCH, 20f, scheme.onSurfaceVariant));
        searchIcon.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        bar.addView(searchIcon, M3eComponents.marginLp(
                M3eComponents.dp(activity, 20), M3eComponents.dp(activity, 20),
                0, 0, M3eComponents.dp(activity, 10), 0));

        final EditText input = new EditText(activity);
        input.setBackgroundColor(Color.TRANSPARENT);
        input.setSingleLine(true);
        input.setImeOptions(EditorInfo.IME_ACTION_SEARCH | EditorInfo.IME_FLAG_NO_EXTRACT_UI);
        input.setHint(hint != null ? hint : "");
        M3eTypography.apply(input, M3eTypography.Role.BODY_LARGE, scheme.onSurface);
        input.setHintTextColor(scheme.onSurfaceVariant);
        input.setPadding(0, M3eComponents.dp(activity, 8), 0, M3eComponents.dp(activity, 8));
        if (!catalogQuery.isEmpty()) {
            input.setText(catalogQuery);
            input.setSelection(input.getText().length());
        }
        bar.addView(input, new LinearLayout.LayoutParams(0, WRAP, 1f));

        // Keep INVISIBLE (never GONE) and non-focusable so typing never changes EditText width or steals focus.
        final ImageView clearBtn = new ImageView(activity);
        int cbSize = M3eComponents.dp(activity, 48);
        int cbPad = M3eComponents.dp(activity, 15);
        clearBtn.setPadding(cbPad, cbPad, cbPad, cbPad);
        clearBtn.setImageDrawable(M3eIcons.get(activity, M3eIcons.Icon.CLOSE, 18f, scheme.onSurfaceVariant));
        clearBtn.setContentDescription(TdtuM3eStrings.get("cd_clear_search"));
        applyButtonAccessibility(clearBtn);
        clearBtn.setFocusable(false);
        clearBtn.setFocusableInTouchMode(false);
        clearBtn.setClickable(!catalogQuery.isEmpty());
        clearBtn.setVisibility(catalogQuery.isEmpty() ? View.INVISIBLE : View.VISIBLE);
        clearBtn.setOnClickListener(v -> {
            input.setText("");
            input.requestFocus();
        });
        bar.addView(clearBtn, new LinearLayout.LayoutParams(cbSize, cbSize));

        input.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                String q = s != null ? s.toString() : "";
                boolean hasText = !q.isEmpty();
                clearBtn.setVisibility(hasText ? View.VISIBLE : View.INVISIBLE);
                clearBtn.setClickable(hasText);
                catalogQuery = q;
                scheduleCatalogFilter();
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });
        return bar;
    }

    private void scheduleCatalogFilter() {
        final LinearLayout host = catalogListHost;
        if (host == null) {
            return;
        }
        if (pendingCatalogFilterRunnable != null) {
            host.removeCallbacks(pendingCatalogFilterRunnable);
        }
        final int expectedGen = dataGen;
        final int expectedSeq = renderSeq;
        pendingCatalogFilterRunnable = () -> {
            pendingCatalogFilterRunnable = null;
            if (canUpdateUi(expectedGen, VIEW_CATALOG, expectedSeq) && catalogListHost == host) {
                populateCatalogList(false);
            }
        };
        host.post(pendingCatalogFilterRunnable);
    }

    private void populateCatalogList(boolean stagger) {
        if (catalogListHost == null) {
            return;
        }
        catalogListHost.removeAllViews();

        if (subjectsLoading && !subjectsLoaded) {
            catalogListHost.addView(M3eScreenKit.buildLoadingCard(activity, scheme), M3eComponents.matchWrap());
            return;
        }
        if (!isBlank(subjectsError) && subjects.isEmpty()) {
            catalogListHost.addView(
                    M3eScreenKit.buildErrorCard(activity, scheme, subjectsError, v -> loadCatalog(true)),
                    M3eComponents.matchWrap());
            return;
        }
        if (subjects.isEmpty()) {
            catalogListHost.addView(
                    M3eScreenKit.buildEmptyCard(activity, scheme, TdtuM3eStrings.get("skills_catalog_empty")),
                    M3eComponents.matchWrap());
            return;
        }

        String q = catalogQuery.trim().toLowerCase(Locale.ROOT);
        boolean vi = TdtuM3eStrings.isVietnamese();
        List<SkillsSubject> filtered = new ArrayList<>();
        for (int i = 0; i < subjects.size(); i++) {
            SkillsSubject s = subjects.get(i);
            if (q.isEmpty()
                    || safeLower(s.subjectId).contains(q)
                    || safeLower(s.subjectName).contains(q)
                    || safeLower(s.subjectNameEn).contains(q)) {
                filtered.add(s);
            }
        }

        if (filtered.isEmpty()) {
            catalogListHost.addView(
                    M3eScreenKit.buildEmptyCard(activity, scheme, TdtuM3eStrings.get("search_no_results")),
                    M3eComponents.matchWrap());
            return;
        }

        List<View> cards = new ArrayList<>();
        for (int i = 0; i < filtered.size(); i++) {
            final SkillsSubject subject = filtered.get(i);
            LinearLayout card = M3eComponents.hRow(activity);
            card.setGravity(Gravity.CENTER_VERTICAL);
            int pad = M3eComponents.dp(activity, 12);
            card.setPadding(pad, pad, pad, pad);
            card.setClickable(true);
            card.setFocusable(true);
            card.setBackground(new RippleDrawable(
                    ColorStateList.valueOf(M3eColorScheme.withAlpha(scheme.onSurface, 26)),
                    M3eShapes.roundedRectWithStroke(
                            activity, scheme.surfaceContainer, 24f,
                            M3eColorScheme.withAlpha(scheme.outlineVariant, 90), 0.75f),
                    M3eShapes.roundedRect(activity, Color.WHITE, 24f)
            ));
            applyButtonAccessibility(card);

            View thumb = buildThumbnailView(
                    subject.imageUrl, 68, 16f, M3eShapes.ShapeType.COOKIE_4,
                    scheme.primaryContainer, scheme.onPrimaryContainer, M3eIcons.Icon.BOOK);
            card.addView(thumb, M3eComponents.marginLp(
                    M3eComponents.dp(activity, 68), M3eComponents.dp(activity, 68),
                    0, 0, M3eComponents.dp(activity, 12), 0));

            LinearLayout col = M3eComponents.col(activity);
            TextView title = M3eTypography.text(
                    activity, safeStr(subject.displayName(vi)),
                    M3eTypography.Role.TITLE_SMALL, scheme.onSurface);
            title.setMaxLines(2);
            title.setEllipsize(TextUtils.TruncateAt.END);
            col.addView(title, M3eComponents.matchWrap());

            LinearLayout pills = M3eComponents.hRow(activity);
            if (!isBlank(subject.subjectId)) {
                pills.addView(M3eScreenKit.buildSmallPill(
                        activity, null, subject.subjectId,
                        scheme.surfaceContainerHigh, scheme.onSurfaceVariant, true));
            }
            if (subject.periodCount > 0) {
                if (pills.getChildCount() > 0) {
                    pills.addView(M3eComponents.hSpacer(activity, 6));
                }
                pills.addView(M3eScreenKit.buildSmallPill(
                        activity, M3eIcons.Icon.CLOCK,
                        formatWithFallback("skills_periods_fmt", subject.periodCount + " periods", subject.periodCount),
                        scheme.secondaryContainer, scheme.onSecondaryContainer, true));
            }
            if (pills.getChildCount() > 0) {
                col.addView(pills, M3eComponents.marginLp(
                        WRAP, WRAP, 0, M3eComponents.dp(activity, 6), 0, 0));
            }
            if (subject.enrolled) {
                col.addView(M3eScreenKit.buildSmallPill(
                        activity, M3eIcons.Icon.CHECK, TdtuM3eStrings.get("skills_enrolled"),
                        scheme.primaryContainer, scheme.onPrimaryContainer, false
                ), M3eComponents.marginLp(WRAP, WRAP, 0, M3eComponents.dp(activity, 6), 0, 0));
            }
            card.addView(col, new LinearLayout.LayoutParams(0, WRAP, 1f));

            ImageView chev = new ImageView(activity);
            chev.setImageDrawable(M3eIcons.get(activity, M3eIcons.Icon.CHEVRON_RIGHT, 18f, scheme.onSurfaceVariant));
            chev.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            card.addView(chev, M3eComponents.marginLp(
                    M3eComponents.dp(activity, 18), M3eComponents.dp(activity, 18),
                    M3eComponents.dp(activity, 8), 0, 0, 0));

            M3eMotion.attachSpringPress(card, 0.96f);
            card.setOnClickListener(v -> {
                hideSoftKeyboard();
                showSubjectDetailSheet(subject);
            });
            catalogListHost.addView(card, M3eComponents.marginLp(
                    MATCH, WRAP, 0, 0, 0, M3eComponents.dp(activity, 10)));
            cards.add(card);
        }

        if (stagger) {
            M3eMotion.staggerEntrance(cards, 0L, 32L);
        }
    }

    private void showSubjectDetailSheet(final SkillsSubject subject) {
        if (subject == null || activity == null || activity.isFinishing() || activity.isDestroyed()) {
            return;
        }
        dismissActiveSheet();

        final Dialog dialog = new Dialog(activity, android.R.style.Theme_DeviceDefault_NoActionBar);
        dialog.requestWindowFeature(android.view.Window.FEATURE_NO_TITLE);
        dialog.setCanceledOnTouchOutside(true);

        LinearLayout sheetRoot = M3eComponents.col(activity);
        sheetRoot.setBackground(M3eBlur.createAsymmetricGlassBackground(
                activity, scheme, scheme.surfaceContainerLow, 32f, 32f, 0f, 0f));
        int hPad = M3eComponents.dp(activity, 20);
        sheetRoot.setPadding(hPad, M3eComponents.dp(activity, 10), hPad, M3eComponents.dp(activity, 20));
        sheetRoot.addView(M3eComponents.createDragHandle(activity, scheme));

        M3eComponents.MaxHeightScrollView sv = new M3eComponents.MaxHeightScrollView(activity, 0.72f);
        sv.setVerticalScrollBarEnabled(false);
        final LinearLayout body = M3eComponents.col(activity);
        body.setPadding(0, M3eComponents.dp(activity, 12), 0, M3eComponents.dp(activity, 8));

        LinearLayout topRow = M3eComponents.hRow(activity);
        View thumb = buildThumbnailView(
                subject.imageUrl, 64, 16f, M3eShapes.ShapeType.COOKIE_4,
                scheme.primaryContainer, scheme.onPrimaryContainer, M3eIcons.Icon.BOOK);
        topRow.addView(thumb, M3eComponents.marginLp(
                M3eComponents.dp(activity, 64), M3eComponents.dp(activity, 64),
                0, 0, M3eComponents.dp(activity, 12), 0));

        LinearLayout meta = M3eComponents.col(activity);
        TextView title = M3eTypography.text(
                activity, safeStr(subject.displayName(TdtuM3eStrings.isVietnamese())),
                M3eTypography.Role.TITLE_LARGE, scheme.onSurface);
        meta.addView(title, M3eComponents.matchWrap());

        LinearLayout pills = M3eComponents.hRow(activity);
        if (!isBlank(subject.subjectId)) {
            pills.addView(M3eScreenKit.buildSmallPill(
                    activity, null, subject.subjectId,
                    scheme.surfaceContainerHigh, scheme.onSurfaceVariant, true));
        }
        if (subject.periodCount > 0) {
            if (pills.getChildCount() > 0) {
                pills.addView(M3eComponents.hSpacer(activity, 6));
            }
            pills.addView(M3eScreenKit.buildSmallPill(
                    activity, M3eIcons.Icon.CLOCK,
                    formatWithFallback("skills_periods_fmt", subject.periodCount + " periods", subject.periodCount),
                    scheme.secondaryContainer, scheme.onSecondaryContainer, true));
        }
        if (pills.getChildCount() > 0) {
            meta.addView(pills, M3eComponents.marginLp(
                    WRAP, WRAP, 0, M3eComponents.dp(activity, 6), 0, 0));
        }
        topRow.addView(meta, new LinearLayout.LayoutParams(0, WRAP, 1f));
        body.addView(topRow, M3eComponents.matchWrap());

        if (!isBlank(subject.targetHtml)) {
            LinearLayout targetBox = M3eComponents.col(activity);
            int pad = M3eComponents.dp(activity, 14);
            targetBox.setPadding(pad, pad, pad, pad);
            targetBox.setBackground(M3eShapes.roundedRect(activity, scheme.surfaceContainer, 20f));
            targetBox.addView(M3eTypography.text(
                    activity, TdtuM3eStrings.get("skills_intro_title"),
                    M3eTypography.Role.LABEL_LARGE, scheme.primary));
            targetBox.addView(buildSafeHtmlTextView(subject.targetHtml, M3eTypography.Role.BODY_MEDIUM),
                    M3eComponents.marginLp(MATCH, WRAP, 0, M3eComponents.dp(activity, 6), 0, 0));
            body.addView(targetBox, M3eComponents.marginLp(
                    MATCH, WRAP, 0, M3eComponents.dp(activity, 14), 0, 0));
        }

        final LinearLayout rulesSlot = M3eComponents.col(activity);
        body.addView(rulesSlot, M3eComponents.marginLp(
                MATCH, WRAP, 0, M3eComponents.dp(activity, 12), 0, 0));

        final TextView rulesBtn = M3eScreenKit.createPillButton(
                activity,
                TdtuM3eStrings.get("skills_rules_title"),
                scheme.primaryContainer,
                scheme.onPrimaryContainer,
                null
        );
        final int gen = dataGen;
        rulesBtn.setOnClickListener(v -> {
            if (isBlank(subject.subjectId)) {
                return;
            }
            rulesBtn.setEnabled(false);
            rulesSlot.removeAllViews();
            rulesSlot.addView(M3eScreenKit.buildLoadingCard(activity, scheme), M3eComponents.matchWrap());
            TdtuSkillsApiClient.getInstance(activity).getOpenCourseIdBySubject(
                    subject.subjectId,
                    new TdtuM3eApiClient.Callback<ApiResult<String>>() {
                        @Override
                        public void onResult(ApiResult<String> result) {
                            if (gen != dataGen || !dialog.isShowing()) {
                                return;
                            }
                            if (result != null && result.unauthorized401) {
                                dismissActiveSheet();
                                handleUnauthorizedIfNeeded(result);
                                return;
                            }
                            if (result == null || !result.ok || isBlank(result.data)) {
                                rulesBtn.setEnabled(true);
                                rulesSlot.removeAllViews();
                                String msg = result != null && !isBlank(result.errorMessage)
                                        ? result.errorMessage
                                        : TdtuM3eStrings.get("error_generic");
                                rulesSlot.addView(M3eScreenKit.buildEmptyCard(activity, scheme, msg),
                                        M3eComponents.matchWrap());
                                return;
                            }
                            TdtuSkillsApiClient.getInstance(activity).getCourseRules(
                                    result.data,
                                    false,
                                    new TdtuM3eApiClient.Callback<ApiResult<String>>() {
                                        @Override
                                        public void onResult(ApiResult<String> rulesRes) {
                                            if (gen != dataGen || !dialog.isShowing()) {
                                                return;
                                            }
                                            rulesBtn.setEnabled(true);
                                            if (rulesRes != null && rulesRes.unauthorized401) {
                                                dismissActiveSheet();
                                                handleUnauthorizedIfNeeded(rulesRes);
                                                return;
                                            }
                                            rulesSlot.removeAllViews();
                                            if (rulesRes == null || !rulesRes.ok || isBlank(rulesRes.data)) {
                                                rulesSlot.addView(M3eScreenKit.buildEmptyCard(
                                                        activity, scheme, TdtuM3eStrings.get("error_generic")),
                                                        M3eComponents.matchWrap());
                                                return;
                                            }
                                            LinearLayout box = M3eComponents.col(activity);
                                            int pad = M3eComponents.dp(activity, 14);
                                            box.setPadding(pad, pad, pad, pad);
                                            box.setBackground(M3eShapes.roundedRect(
                                                    activity, scheme.surfaceContainerHigh, 20f));
                                            box.addView(M3eTypography.text(
                                                    activity, TdtuM3eStrings.get("skills_rules_title"),
                                                    M3eTypography.Role.LABEL_LARGE, scheme.tertiary));
                                            box.addView(buildSafeHtmlTextView(
                                                    rulesRes.data, M3eTypography.Role.BODY_MEDIUM,
                                                    scheme.primary, scheme.surfaceContainerHigh),
                                                    M3eComponents.marginLp(MATCH, WRAP, 0, M3eComponents.dp(activity, 6), 0, 0));
                                            rulesSlot.addView(box, M3eComponents.matchWrap());
                                        }
                                    }
                            );
                        }
                    }
            );
        });
        body.addView(rulesBtn, M3eComponents.marginLp(
                MATCH, WRAP, 0, M3eComponents.dp(activity, 14), 0, 0));

        LinearLayout actionRow = new LinearLayout(activity);
        actionRow.setOrientation(LinearLayout.HORIZONTAL);
        TextView webBtn = M3eScreenKit.createPillButton(
                activity,
                TdtuM3eStrings.get("skills_open_web"),
                scheme.primary,
                scheme.onPrimary,
                v -> {
                    dismissActiveSheet();
                    openPortal(subject.displayName(TdtuM3eStrings.isVietnamese()),
                            TdtuSkillsModels.SKILLS_BASE_URL + "/");
                }
        );
        TextView closeBtn = M3eScreenKit.createPillButton(
                activity,
                TdtuM3eStrings.get("close"),
                scheme.surfaceContainerHigh,
                scheme.onSurface,
                v -> dismissActiveSheet()
        );
        LinearLayout.LayoutParams lpW = new LinearLayout.LayoutParams(0, WRAP, 1f);
        LinearLayout.LayoutParams lpC = new LinearLayout.LayoutParams(WRAP, WRAP);
        lpC.leftMargin = M3eComponents.dp(activity, 8);
        actionRow.addView(webBtn, lpW);
        actionRow.addView(closeBtn, lpC);
        body.addView(actionRow, M3eComponents.marginLp(
                MATCH, WRAP, 0, M3eComponents.dp(activity, 10), 0, 0));

        sv.addView(body, new FrameLayout.LayoutParams(MATCH, WRAP));
        sheetRoot.addView(sv, M3eComponents.matchWrap());

        dialog.setContentView(sheetRoot);
        M3eComponents.configureSheetWindow(
                dialog, activity, sheetRoot, M3eComponents.dp(activity, 18), scheme.scrim, !scheme.isDark);
        TdtuM3eHost.trackDialog(activity, dialog);
        dialog.setOnDismissListener(d -> {
            if (activeSheetDialog == dialog) {
                activeSheetDialog = null;
            }
        });
        try {
            activeSheetDialog = dialog;
            dialog.show();
        } catch (WindowManager.BadTokenException ignored) {
            activeSheetDialog = null;
        }
    }

    // -------------------------------------------------------------------------
    // VIEW_MY_COURSES
    // -------------------------------------------------------------------------

    private void buildMyCoursesContent(LinearLayout root, boolean stagger) {
        if (coursesFromCache) {
            root.addView(M3eScreenKit.buildSmallPill(
                    activity, M3eIcons.Icon.INFO, TdtuM3eStrings.get("cached_offline_hint"),
                    scheme.secondaryContainer, scheme.onSecondaryContainer, false
            ), M3eComponents.marginLp(WRAP, WRAP, 0, 0, 0, M3eComponents.dp(activity, 10)));
        }

        if (coursesLoading && !coursesLoaded) {
            root.addView(M3eScreenKit.buildLoadingCard(activity, scheme), M3eComponents.matchWrap());
            return;
        }
        if (!isBlank(coursesError) && myCourses.isEmpty()) {
            root.addView(
                    M3eScreenKit.buildErrorCard(activity, scheme, coursesError, v -> loadMyCourses(true)),
                    M3eComponents.matchWrap());
            return;
        }
        if (myCourses.isEmpty()) {
            root.addView(
                    M3eScreenKit.buildEmptyCard(activity, scheme, TdtuM3eStrings.get("skills_courses_empty")),
                    M3eComponents.matchWrap());
            return;
        }

        long nowMs = System.currentTimeMillis();
        List<SkillsCourse> activeCourses = new ArrayList<>();
        List<SkillsCourse> upcomingCourses = new ArrayList<>();
        List<SkillsCourse> endedCourses = new ArrayList<>();
        List<SkillsCourse> unknownCourses = new ArrayList<>();
        for (int i = 0; i < myCourses.size(); i++) {
            SkillsCourse c = myCourses.get(i);
            int phase = TdtuSkillsModels.classifyCoursePhase(c, nowMs);
            if (phase == TdtuSkillsModels.COURSE_PHASE_ACTIVE) {
                activeCourses.add(c);
            } else if (phase == TdtuSkillsModels.COURSE_PHASE_UPCOMING) {
                upcomingCourses.add(c);
            } else if (phase == TdtuSkillsModels.COURSE_PHASE_ENDED) {
                endedCourses.add(c);
            } else {
                unknownCourses.add(c);
            }
        }

        List<View> cards = new ArrayList<>();
        if (!activeCourses.isEmpty()) {
            root.addView(buildSectionHeader(
                    M3eIcons.Icon.STAR,
                    TdtuM3eStrings.get("skills_course_active"),
                    String.valueOf(activeCourses.size())
            ), M3eComponents.marginLp(MATCH, WRAP, 0, 0, 0, M3eComponents.dp(activity, 10)));
            for (int i = 0; i < activeCourses.size(); i++) {
                View card = buildCourseListCard(activeCourses.get(i), TdtuSkillsModels.COURSE_PHASE_ACTIVE);
                root.addView(card, M3eComponents.marginLp(
                        MATCH, WRAP, 0, 0, 0, M3eComponents.dp(activity, 12)));
                cards.add(card);
            }
        }

        if (!upcomingCourses.isEmpty()) {
            root.addView(buildSectionHeader(
                    M3eIcons.Icon.CALENDAR,
                    TdtuM3eStrings.get("skills_course_upcoming"),
                    String.valueOf(upcomingCourses.size())
            ), M3eComponents.marginLp(
                    MATCH, WRAP, 0,
                    activeCourses.isEmpty() ? 0 : M3eComponents.dp(activity, 8),
                    0, M3eComponents.dp(activity, 10)));
            for (int i = 0; i < upcomingCourses.size(); i++) {
                View card = buildCourseListCard(upcomingCourses.get(i), TdtuSkillsModels.COURSE_PHASE_UPCOMING);
                root.addView(card, M3eComponents.marginLp(
                        MATCH, WRAP, 0, 0, 0, M3eComponents.dp(activity, 12)));
                cards.add(card);
            }
        }

        if (!endedCourses.isEmpty()) {
            root.addView(buildSectionHeader(
                    M3eIcons.Icon.CHECK,
                    TdtuM3eStrings.get("skills_course_ended"),
                    String.valueOf(endedCourses.size())
            ), M3eComponents.marginLp(
                    MATCH, WRAP, 0,
                    (activeCourses.isEmpty() && upcomingCourses.isEmpty()) ? 0 : M3eComponents.dp(activity, 8),
                    0, M3eComponents.dp(activity, 10)));
            for (int i = 0; i < endedCourses.size(); i++) {
                View card = buildCourseListCard(endedCourses.get(i), TdtuSkillsModels.COURSE_PHASE_ENDED);
                root.addView(card, M3eComponents.marginLp(
                        MATCH, WRAP, 0, 0, 0, M3eComponents.dp(activity, 12)));
                cards.add(card);
            }
        }

        if (!unknownCourses.isEmpty()) {
            for (int i = 0; i < unknownCourses.size(); i++) {
                View card = buildCourseListCard(unknownCourses.get(i), TdtuSkillsModels.COURSE_PHASE_UNKNOWN);
                root.addView(card, M3eComponents.marginLp(
                        MATCH, WRAP, 0, 0, 0, M3eComponents.dp(activity, 12)));
                cards.add(card);
            }
        }

        if (stagger) {
            M3eMotion.staggerEntrance(cards, 0L, 38L);
        }
    }

    private View buildCourseListCard(final SkillsCourse course, int phase) {
        boolean isActive = (phase == TdtuSkillsModels.COURSE_PHASE_ACTIVE);
        boolean isUpcoming = (phase == TdtuSkillsModels.COURSE_PHASE_UPCOMING);
        boolean isEnded = (phase == TdtuSkillsModels.COURSE_PHASE_ENDED);

        LinearLayout card = M3eComponents.hRow(activity);
        card.setGravity(Gravity.CENTER_VERTICAL);
        int pad = M3eComponents.dp(activity, 14);
        card.setPadding(pad, pad, pad, pad);
        card.setClickable(true);
        card.setFocusable(true);
        int cardBg = isActive
                ? M3eColorScheme.blendArgb(scheme.surfaceContainer, scheme.primaryContainer, 0.28f)
                : scheme.surfaceContainerLow;
        int strokeColor = isActive
                ? scheme.primary
                : M3eColorScheme.withAlpha(scheme.outlineVariant, 90);
        float strokeWidth = isActive ? 1.5f : 0.75f;
        card.setBackground(new RippleDrawable(
                ColorStateList.valueOf(M3eColorScheme.withAlpha(scheme.onSurface, 26)),
                M3eShapes.roundedRectWithStroke(activity, cardBg, 28f, strokeColor, strokeWidth),
                M3eShapes.roundedRect(activity, Color.WHITE, 28f)
        ));
        applyButtonAccessibility(card);

        View thumb = buildThumbnailView(
                course.imageUrl, 74, 18f, M3eShapes.ShapeType.GEM,
                isActive ? scheme.primaryContainer : scheme.secondaryContainer,
                isActive ? scheme.onPrimaryContainer : scheme.onSecondaryContainer,
                M3eIcons.Icon.STAR);
        card.addView(thumb, M3eComponents.marginLp(
                M3eComponents.dp(activity, 74), M3eComponents.dp(activity, 74),
                0, 0, M3eComponents.dp(activity, 14), 0));

        LinearLayout col = M3eComponents.col(activity);
        if (isActive) {
            col.addView(M3eScreenKit.buildSmallPill(
                    activity, M3eIcons.Icon.STAR, TdtuM3eStrings.get("skills_course_active"),
                    scheme.primary, scheme.onPrimary, false
            ), M3eComponents.marginLp(WRAP, WRAP, 0, 0, 0, M3eComponents.dp(activity, 6)));
        }

        TextView title = M3eTypography.text(
                activity, safeStr(course.courseName), M3eTypography.Role.TITLE_MEDIUM,
                isActive ? scheme.onSurface : M3eColorScheme.withAlpha(scheme.onSurface, 225));
        title.setTypeface(M3eTypography.typeface(800));
        title.setMaxLines(2);
        title.setEllipsize(TextUtils.TruncateAt.END);
        col.addView(title, M3eComponents.matchWrap());

        String termLabel = TdtuSkillsModels.formatCourseTermLabel(course, TdtuM3eStrings.isVietnamese());
        String subMeta = joinNonEmpty(MIDDLE_DOT, course.subjectId, formatGroupLabel(course.groupId));
        if (!isBlank(subMeta)) {
            TextView metaTv = M3eTypography.text(
                    activity, subMeta, M3eTypography.Role.BODY_SMALL, scheme.onSurfaceVariant);
            metaTv.setMaxLines(1);
            metaTv.setEllipsize(TextUtils.TruncateAt.END);
            col.addView(metaTv, M3eComponents.marginLp(
                    MATCH, WRAP, 0, M3eComponents.dp(activity, 4), 0, 0));
        }
        if (!isBlank(termLabel)) {
            TextView termTv = M3eTypography.tabularText(
                    activity, termLabel, M3eTypography.Role.BODY_SMALL, scheme.onSurfaceVariant);
            termTv.setMaxLines(1);
            termTv.setEllipsize(TextUtils.TruncateAt.END);
            col.addView(termTv, M3eComponents.marginLp(
                    MATCH, WRAP, 0, M3eComponents.dp(activity, 1), 0, 0));
        }

        if (isUpcoming && !isBlank(course.startDate)) {
            String startFmt = formatSkillsDate(course.startDate);
            col.addView(buildWrappingPill(
                    M3eIcons.Icon.CALENDAR,
                    formatWithFallback("skills_course_starts_fmt", startFmt, startFmt),
                    scheme.surfaceContainerHigh, scheme.onSurfaceVariant, true
            ), M3eComponents.marginLp(WRAP, WRAP, 0, M3eComponents.dp(activity, 8), 0, 0));
        } else if (isEnded) {
            col.addView(buildWrappingPill(
                    M3eIcons.Icon.CHECK,
                    TdtuM3eStrings.get("skills_course_ended"),
                    scheme.surfaceContainerHigh, scheme.onSurfaceVariant, false
            ), M3eComponents.marginLp(WRAP, WRAP, 0, M3eComponents.dp(activity, 8), 0, 0));
        } else if (!isBlank(course.endOnlineTime) || !isBlank(course.startDate)) {
            String cleanEndOnline = formatSkillsDate(course.endOnlineTime);
            String cleanStart = formatSkillsDate(course.startDate);
            String cleanEnd = TdtuSkillsModels.isSentinelEndDate(course.endDate)
                    ? "" : formatSkillsDate(course.endDate);
            String dateText = !isBlank(cleanEndOnline)
                    ? formatWithFallback("skills_online_until_fmt", cleanEndOnline, cleanEndOnline)
                    : joinNonEmpty(EN_DASH, cleanStart, cleanEnd);
            if (!isBlank(dateText)) {
                col.addView(buildWrappingPill(
                        M3eIcons.Icon.CLOCK, dateText,
                        isActive ? scheme.tertiaryContainer : scheme.surfaceContainerHigh,
                        isActive ? scheme.onTertiaryContainer : scheme.onSurfaceVariant,
                        true
                ), M3eComponents.marginLp(WRAP, WRAP, 0, M3eComponents.dp(activity, 8), 0, 0));
            }
        }
        card.addView(col, new LinearLayout.LayoutParams(0, WRAP, 1f));

        ImageView chev = new ImageView(activity);
        chev.setImageDrawable(M3eIcons.get(
                activity, M3eIcons.Icon.CHEVRON_RIGHT, 18f,
                isActive ? scheme.primary : scheme.onSurfaceVariant));
        chev.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        card.addView(chev, M3eComponents.marginLp(
                M3eComponents.dp(activity, 18), M3eComponents.dp(activity, 18),
                M3eComponents.dp(activity, 8), 0, 0, 0));

        M3eMotion.attachSpringPress(card, 0.96f);
        card.setOnClickListener(v -> openCourseDetail(course, VIEW_MY_COURSES));
        return card;
    }

    private void openCourseDetail(SkillsCourse course, int originView) {
        if (course == null) {
            return;
        }
        if (selectedCourse == null || !safeStr(selectedCourse.courseId).equals(safeStr(course.courseId))) {
            clearCourseScopedState();
            clearUnitScopedState();
            selectedTab = TAB_ONLINE;
            courseTabScrollX = 0;
        }
        selectedCourse = course;
        courseDetailOrigin = originView;
        navigateTo(VIEW_COURSE_DETAIL, activeContainer, true);
        loadCourseDetailHeader(course.courseId, false);
        loadCourseTab(selectedTab, false);
    }

    // -------------------------------------------------------------------------
    // VIEW_ATTENDANCE — Aggregated History
    // -------------------------------------------------------------------------

    private void buildAttendanceContent(LinearLayout root, boolean stagger) {
        if (aggAttFromCache) {
            root.addView(M3eScreenKit.buildSmallPill(
                    activity, M3eIcons.Icon.INFO, TdtuM3eStrings.get("cached_offline_hint"),
                    scheme.secondaryContainer, scheme.onSecondaryContainer, false
            ), M3eComponents.marginLp(WRAP, WRAP, 0, 0, 0, M3eComponents.dp(activity, 10)));
        }
        buildAttendanceListInto(root, aggregatedAttendance, aggAttLoading && !aggAttLoaded,
                aggAttError, v -> loadAggregatedAttendance(true), true, stagger);
    }

    private void buildAttendanceListInto(
            LinearLayout parent,
            List<SkillsAttendance> items,
            boolean showLoading,
            String errorMsg,
            View.OnClickListener onRetry,
            boolean showCourseName,
            boolean stagger
    ) {
        if (showLoading) {
            parent.addView(M3eScreenKit.buildLoadingCard(activity, scheme), M3eComponents.matchWrap());
            return;
        }
        if (!isBlank(errorMsg) && items.isEmpty()) {
            parent.addView(M3eScreenKit.buildErrorCard(activity, scheme, errorMsg, onRetry),
                    M3eComponents.matchWrap());
            return;
        }
        if (items.isEmpty()) {
            parent.addView(M3eScreenKit.buildEmptyCard(
                    activity, scheme, TdtuM3eStrings.get("skills_attendance_empty")),
                    M3eComponents.matchWrap());
            return;
        }

        // Semantic summary strip
        int passCount = 0;
        int failCount = 0;
        for (int i = 0; i < items.size(); i++) {
            int tone = classifyStatusTone(items.get(i).status);
            if (tone > 0) {
                passCount++;
            } else if (tone < 0) {
                failCount++;
            }
        }
        LinearLayout summaryRow = M3eComponents.hRow(activity);
        summaryRow.addView(M3eScreenKit.buildSmallPill(
                activity, M3eIcons.Icon.LIST, String.valueOf(items.size()),
                scheme.surfaceContainerHigh, scheme.onSurface, true));
        if (passCount > 0) {
            summaryRow.addView(M3eComponents.hSpacer(activity, 6));
            summaryRow.addView(M3eScreenKit.buildSmallPill(
                    activity, M3eIcons.Icon.CHECK, String.valueOf(passCount),
                    positiveBg(), positiveFg(), true));
        }
        if (failCount > 0) {
            summaryRow.addView(M3eComponents.hSpacer(activity, 6));
            summaryRow.addView(M3eScreenKit.buildSmallPill(
                    activity, M3eIcons.Icon.ERROR, String.valueOf(failCount),
                    scheme.errorContainer, scheme.onErrorContainer, true));
        }
        parent.addView(summaryRow, M3eComponents.marginLp(
                WRAP, WRAP, 0, 0, 0, M3eComponents.dp(activity, 12)));

        M3eComponents.SegmentedListContainer list = new M3eComponents.SegmentedListContainer(activity, scheme);
        List<View> animateRows = new ArrayList<>();
        for (int i = 0; i < items.size(); i++) {
            SkillsAttendance att = items.get(i);
            LinearLayout row = M3eComponents.hRow(activity);
            int padH = M3eComponents.dp(activity, 14);
            int padV = M3eComponents.dp(activity, 12);
            row.setPadding(padH, padV, padH, padV);

            LinearLayout col = M3eComponents.col(activity);
            String cleanDate = formatSkillsDate(att.dateStr);
            String primary = showCourseName && !isBlank(att.courseName)
                    ? att.courseName
                    : (!isBlank(cleanDate) ? cleanDate : safeStr(att.courseId));
            TextView title = M3eTypography.text(
                    activity, primary, M3eTypography.Role.TITLE_SMALL, scheme.onSurface);
            title.setMaxLines(2);
            col.addView(title, M3eComponents.matchWrap());

            String meta = joinNonEmpty(
                    MIDDLE_DOT,
                    showCourseName ? cleanDate : "",
                    formatGroupLabel(att.groupId),
                    att.semester
            );
            if (!isBlank(meta)) {
                TextView metaTv = M3eTypography.tabularText(
                        activity, meta, M3eTypography.Role.BODY_SMALL, scheme.onSurfaceVariant);
                col.addView(metaTv, M3eComponents.marginLp(
                        MATCH, WRAP, 0, M3eComponents.dp(activity, 4), 0, 0));
            }
            row.addView(col, new LinearLayout.LayoutParams(0, WRAP, 1f));

            if (!isRawBooleanOrNullStatus(att.status)) {
                row.addView(buildStatusPill(att.status), M3eComponents.marginLp(
                        WRAP, WRAP, M3eComponents.dp(activity, 10), 0, 0, 0));
            }
            list.addRow(row, null);
            animateRows.add(row);
        }
        parent.addView(list, M3eComponents.matchWrap());
        if (stagger) {
            M3eMotion.staggerEntrance(animateRows, 0L, 28L);
        }
    }

    // -------------------------------------------------------------------------
    // VIEW_COURSE_DETAIL — 6 Tabs
    // -------------------------------------------------------------------------

    private void buildCourseDetailContent(LinearLayout root, boolean stagger) {
        if (selectedCourse == null) {
            root.addView(M3eScreenKit.buildEmptyCard(
                    activity, scheme, TdtuM3eStrings.get("skills_courses_empty")),
                    M3eComponents.matchWrap());
            return;
        }
        SkillsCourse displayCourse = detailCourse != null
                && safeStr(detailCourse.courseId).equals(safeStr(selectedCourse.courseId))
                ? detailCourse : selectedCourse;

        List<View> animateItems = new ArrayList<>();
        View headerCard = buildCourseHeaderCard(displayCourse);
        root.addView(headerCard, M3eComponents.matchWrap());
        animateItems.add(headerCard);

        View tabStrip = buildCourseTabStrip();
        root.addView(tabStrip, M3eComponents.marginLp(
                MATCH, WRAP, 0, M3eComponents.dp(activity, 14), 0, M3eComponents.dp(activity, 14)));

        LinearLayout tabBody = M3eComponents.col(activity);
        switch (selectedTab) {
            case TAB_ONLINE:
                buildTabOnline(tabBody);
                break;
            case TAB_RESULTS:
                buildTabResults(tabBody);
                break;
            case TAB_ATTENDANCE:
                buildAttendanceListInto(
                        tabBody,
                        courseAttendance,
                        courseAttLoading && !courseAttLoaded,
                        courseAttError,
                        v -> loadCourseAttendance(selectedCourse.courseId, true),
                        false,
                        false
                );
                break;
            case TAB_REPORTS:
                buildTabReports(tabBody);
                break;
            case TAB_GROUP:
                buildTabGroup(tabBody);
                break;
            case TAB_INFO:
                buildTabInfo(tabBody, displayCourse);
                break;
            default:
                selectedTab = TAB_ONLINE;
                buildTabOnline(tabBody);
                break;
        }
        root.addView(tabBody, M3eComponents.matchWrap());
        animateItems.add(tabBody);

        if (stagger) {
            M3eMotion.staggerEntrance(animateItems, 0L, 40L);
        }
    }

    private View buildCourseHeaderCard(final SkillsCourse course) {
        LinearLayout card = M3eComponents.col(activity);
        int pad = M3eComponents.dp(activity, 16);
        card.setPadding(pad, pad, pad, pad);
        card.setBackground(M3eShapes.roundedRectWithStroke(
                activity, scheme.surfaceContainerLow, 28f,
                M3eColorScheme.withAlpha(scheme.outlineVariant, 90), 0.75f));

        LinearLayout row = M3eComponents.hRow(activity);
        View thumb = buildThumbnailView(
                course.imageUrl, 68, 18f, M3eShapes.ShapeType.GEM,
                scheme.primaryContainer, scheme.onPrimaryContainer, M3eIcons.Icon.STAR);
        row.addView(thumb, M3eComponents.marginLp(
                M3eComponents.dp(activity, 68), M3eComponents.dp(activity, 68),
                0, 0, M3eComponents.dp(activity, 12), 0));

        LinearLayout col = M3eComponents.col(activity);
        TextView title = M3eTypography.text(
                activity, safeStr(course.courseName), M3eTypography.Role.TITLE_MEDIUM, scheme.onSurface);
        title.setTypeface(M3eTypography.typeface(800));
        col.addView(title, M3eComponents.matchWrap());

        LinearLayout pills = M3eComponents.hRow(activity);
        if (!isBlank(course.subjectId)) {
            pills.addView(M3eScreenKit.buildSmallPill(
                    activity, null, course.subjectId,
                    scheme.surfaceContainerHigh, scheme.onSurfaceVariant, true));
        }
        String grp = formatGroupLabel(course.groupId);
        if (!isBlank(grp)) {
            if (pills.getChildCount() > 0) {
                pills.addView(M3eComponents.hSpacer(activity, 6));
            }
            pills.addView(M3eScreenKit.buildSmallPill(
                    activity, M3eIcons.Icon.PERSON, grp,
                    scheme.secondaryContainer, scheme.onSecondaryContainer, true));
        }
        if (pills.getChildCount() > 0) {
            col.addView(pills, M3eComponents.marginLp(
                    WRAP, WRAP, 0, M3eComponents.dp(activity, 6), 0, 0));
        }
        row.addView(col, new LinearLayout.LayoutParams(0, WRAP, 1f));
        card.addView(row, M3eComponents.matchWrap());

        String termText = TdtuSkillsModels.formatCourseTermLabel(course, TdtuM3eStrings.isVietnamese());
        String rawEnd = !isBlank(course.endOnlineTime)
                ? course.endOnlineTime
                : (TdtuSkillsModels.isSentinelEndDate(course.endDate) ? "" : course.endDate);
        String endText = formatSkillsDate(rawEnd);
        String dateRange = joinNonEmpty(EN_DASH, formatSkillsDate(course.startDate), endText);
        String termAndDates = joinNonEmpty(MIDDLE_DOT, termText, dateRange);

        if (!isBlank(termAndDates)) {
            TextView dt = M3eTypography.tabularText(
                    activity, termAndDates, M3eTypography.Role.BODY_SMALL, scheme.onSurfaceVariant);
            card.addView(dt, M3eComponents.marginLp(
                    MATCH, WRAP, 0, M3eComponents.dp(activity, 12), 0, 0));
        }

        card.addView(M3eScreenKit.createPillButton(
                activity,
                TdtuM3eStrings.get("skills_open_web"),
                scheme.primaryContainer,
                scheme.onPrimaryContainer,
                v -> openPortal(course.courseName, TdtuSkillsModels.SKILLS_BASE_URL + "/")
        ), M3eComponents.marginLp(MATCH, WRAP, 0, M3eComponents.dp(activity, 12), 0, 0));
        return card;
    }

    private View buildCourseTabStrip() {
        final HorizontalScrollView hsv = new HorizontalScrollView(activity);
        hsv.setHorizontalScrollBarEnabled(false);
        hsv.setHorizontalFadingEdgeEnabled(true);
        hsv.setFadingEdgeLength(M3eComponents.dp(activity, 28));
        hsv.setClipToPadding(false);
        this.activeCourseTabScroll = hsv;

        final LinearLayout row = M3eComponents.hRow(activity);
        String[] labels = new String[]{
                TdtuM3eStrings.get("skills_tab_online"),
                TdtuM3eStrings.get("skills_tab_results"),
                TdtuM3eStrings.get("skills_tab_attendance"),
                TdtuM3eStrings.get("skills_tab_reports"),
                TdtuM3eStrings.get("skills_tab_group"),
                TdtuM3eStrings.get("skills_tab_info")
        };
        M3eIcons.Icon[] icons = new M3eIcons.Icon[]{
                M3eIcons.Icon.EXPLORE,
                M3eIcons.Icon.STAR,
                M3eIcons.Icon.CALENDAR,
                M3eIcons.Icon.DOCUMENT,
                M3eIcons.Icon.PERSON,
                M3eIcons.Icon.INFO
        };

        int gap = M3eComponents.dp(activity, 6);
        View selectedChipView = null;
        for (int i = 0; i < labels.length; i++) {
            final int tabIdx = i;
            boolean active = (i == selectedTab);
            LinearLayout chip = M3eComponents.hRow(activity);
            chip.setGravity(Gravity.CENTER);
            chip.setMinimumHeight(M3eComponents.dp(activity, 48));
            chip.setPadding(
                    M3eComponents.dp(activity, 14), M3eComponents.dp(activity, 10),
                    M3eComponents.dp(activity, 16), M3eComponents.dp(activity, 10));
            chip.setClickable(true);
            chip.setFocusable(true);
            chip.setSelected(active);
            applyButtonAccessibility(chip);

            int bg = active ? scheme.primary : scheme.surfaceContainerHigh;
            int fg = active ? scheme.onPrimary : scheme.onSurface;
            float radius = active ? 24f : 14f;
            chip.setBackground(new RippleDrawable(
                    ColorStateList.valueOf(M3eColorScheme.withAlpha(fg, 34)),
                    M3eShapes.roundedRect(activity, bg, radius),
                    M3eShapes.roundedRect(activity, Color.WHITE, radius)
            ));

            ImageView iv = new ImageView(activity);
            iv.setImageDrawable(M3eIcons.get(activity, icons[i], 16f, fg));
            iv.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            chip.addView(iv, M3eComponents.marginLp(
                    M3eComponents.dp(activity, 16), M3eComponents.dp(activity, 16),
                    0, 0, M3eComponents.dp(activity, 6), 0));

            TextView tv = M3eTypography.text(activity, labels[i], M3eTypography.Role.LABEL_LARGE, fg);
            tv.setSingleLine(true);
            chip.addView(tv, M3eComponents.wrapWrap());

            M3eMotion.attachSpringPress(chip, 0.94f);
            chip.setOnClickListener(v -> {
                courseTabScrollX = Math.max(0, hsv.getScrollX());
                if (selectedTab != tabIdx) {
                    saveCurrentScrollPosition();
                    selectedTab = tabIdx;
                    renderSeq++;
                    loadCourseTab(tabIdx, false);
                    renderCurrent(activeContainer);
                }
            });

            LinearLayout.LayoutParams lp = M3eComponents.wrapWrap();
            if (i > 0) {
                lp.leftMargin = gap;
            }
            row.addView(chip, lp);
            if (active) {
                selectedChipView = chip;
            }
        }

        hsv.addView(row, new FrameLayout.LayoutParams(WRAP, WRAP));
        final View targetChip = selectedChipView;
        final int savedScrollX = courseTabScrollX;
        hsv.post(() -> {
            if (hsv != activeCourseTabScroll) {
                return;
            }
            int viewportW = hsv.getWidth();
            int maxScroll = Math.max(0, row.getWidth() - viewportW);
            int targetX = Math.max(0, Math.min(savedScrollX, maxScroll));
            if (targetChip != null && viewportW > 0) {
                int chipL = targetChip.getLeft();
                int chipR = targetChip.getRight();
                int margin = M3eComponents.dp(activity, 16);
                if (chipL - margin < targetX || chipR + margin > targetX + viewportW) {
                    int centered = chipL - (viewportW - targetChip.getWidth()) / 2;
                    targetX = Math.max(0, Math.min(centered, maxScroll));
                }
            }
            hsv.scrollTo(targetX, 0);
            courseTabScrollX = targetX;
        });
        return hsv;
    }

    private void buildTabOnline(LinearLayout parent) {
        if (lessonsFromCache) {
            parent.addView(M3eScreenKit.buildSmallPill(
                    activity, M3eIcons.Icon.INFO, TdtuM3eStrings.get("cached_offline_hint"),
                    scheme.secondaryContainer, scheme.onSecondaryContainer, false
            ), M3eComponents.marginLp(WRAP, WRAP, 0, 0, 0, M3eComponents.dp(activity, 10)));
        }
        if (lessonsLoading && !lessonsLoaded) {
            parent.addView(M3eScreenKit.buildLoadingCard(activity, scheme), M3eComponents.matchWrap());
            return;
        }
        if (!isBlank(lessonsError) && lessons.isEmpty()) {
            parent.addView(M3eScreenKit.buildErrorCard(
                    activity, scheme, lessonsError,
                    v -> loadLessons(selectedCourse.courseId, true)), M3eComponents.matchWrap());
            return;
        }
        if (lessons.isEmpty()) {
            parent.addView(M3eScreenKit.buildEmptyCard(
                    activity, scheme, TdtuM3eStrings.get("skills_lessons_empty")),
                    M3eComponents.matchWrap());
            return;
        }

        for (int i = 0; i < lessons.size(); i++) {
            final SkillsLesson lesson = lessons.get(i);
            LinearLayout card = M3eComponents.hRow(activity);
            card.setGravity(Gravity.CENTER_VERTICAL);
            int pad = M3eComponents.dp(activity, 14);
            card.setPadding(pad, pad, pad, pad);
            card.setClickable(true);
            card.setFocusable(true);
            card.setBackground(new RippleDrawable(
                    ColorStateList.valueOf(M3eColorScheme.withAlpha(scheme.onSurface, 26)),
                    M3eShapes.roundedRectWithStroke(
                            activity, scheme.surfaceContainer, 24f,
                            M3eColorScheme.withAlpha(scheme.outlineVariant, 90), 0.75f),
                    M3eShapes.roundedRect(activity, Color.WHITE, 24f)
            ));
            applyButtonAccessibility(card);

            M3eShapes.ExpressiveShapeView indexBadge = new M3eShapes.ExpressiveShapeView(
                    activity,
                    i % 2 == 0 ? M3eShapes.ShapeType.COOKIE_4 : M3eShapes.ShapeType.SQUIRCLE,
                    scheme.primaryContainer
            );
            indexBadge.setLabel(String.valueOf(i + 1), scheme.onPrimaryContainer, 15f);
            card.addView(indexBadge, M3eComponents.marginLp(
                    M3eComponents.dp(activity, 44), M3eComponents.dp(activity, 44),
                    0, 0, M3eComponents.dp(activity, 12), 0));

            LinearLayout col = M3eComponents.col(activity);
            TextView title = M3eTypography.text(
                    activity, safeStr(lesson.lessonName), M3eTypography.Role.TITLE_SMALL, scheme.onSurface);
            title.setMaxLines(2);
            col.addView(title, M3eComponents.matchWrap());

            String dateRange = joinNonEmpty(
                    EN_DASH, formatSkillsDate(lesson.startDate), formatSkillsDate(lesson.endDate));
            if (!isBlank(dateRange)) {
                col.addView(buildWrappingPill(
                        M3eIcons.Icon.CLOCK, dateRange,
                        scheme.surfaceContainerHigh, scheme.onSurfaceVariant, true
                ), M3eComponents.marginLp(WRAP, WRAP, 0, M3eComponents.dp(activity, 6), 0, 0));
            }
            String preview = stripHtmlPreview(lesson.descriptionHtml);
            if (!isBlank(preview)) {
                TextView pv = M3eTypography.text(
                        activity, preview, M3eTypography.Role.BODY_SMALL, scheme.onSurfaceVariant);
                pv.setMaxLines(2);
                pv.setEllipsize(TextUtils.TruncateAt.END);
                col.addView(pv, M3eComponents.marginLp(
                        MATCH, WRAP, 0, M3eComponents.dp(activity, 5), 0, 0));
            }
            card.addView(col, new LinearLayout.LayoutParams(0, WRAP, 1f));

            ImageView chev = new ImageView(activity);
            chev.setImageDrawable(M3eIcons.get(activity, M3eIcons.Icon.CHEVRON_RIGHT, 18f, scheme.onSurfaceVariant));
            chev.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            card.addView(chev, M3eComponents.marginLp(
                    M3eComponents.dp(activity, 18), M3eComponents.dp(activity, 18),
                    M3eComponents.dp(activity, 8), 0, 0, 0));

            M3eMotion.attachSpringPress(card, 0.96f);
            card.setOnClickListener(v -> openLessonUnits(lesson));
            parent.addView(card, M3eComponents.marginLp(
                    MATCH, WRAP, 0, 0, 0, M3eComponents.dp(activity, 10)));
        }
    }

    private void openLessonUnits(SkillsLesson lesson) {
        if (lesson == null) {
            return;
        }
        if (selectedLesson == null || selectedLesson.id != lesson.id) {
            clearUnitScopedState();
        }
        selectedLesson = lesson;
        navigateTo(VIEW_UNITS, activeContainer, true);
        loadUnits(lesson.id, false);
        loadLessonFiles(lesson.id, false);
    }

    private void buildTabResults(LinearLayout parent) {
        if (resultsFromCache) {
            parent.addView(M3eScreenKit.buildSmallPill(
                    activity, M3eIcons.Icon.INFO, TdtuM3eStrings.get("cached_offline_hint"),
                    scheme.secondaryContainer, scheme.onSecondaryContainer, false
            ), M3eComponents.marginLp(WRAP, WRAP, 0, 0, 0, M3eComponents.dp(activity, 10)));
        }
        if (resultsLoading && !resultsLoaded) {
            parent.addView(M3eScreenKit.buildLoadingCard(activity, scheme), M3eComponents.matchWrap());
            return;
        }
        if (!isBlank(resultsError) && courseResult == null) {
            parent.addView(M3eScreenKit.buildErrorCard(
                    activity, scheme, resultsError,
                    v -> loadCourseTab(TAB_RESULTS, true)), M3eComponents.matchWrap());
            return;
        }
        if (courseResult == null || (isBlank(courseResult.onlineResult)
                && isBlank(courseResult.attendanceResult)
                && isBlank(courseResult.practiceResult)
                && isBlank(courseResult.overallResult)
                && isBlank(courseResult.note))) {
            parent.addView(M3eScreenKit.buildEmptyCard(
                    activity, scheme, TdtuM3eStrings.get("skills_results_empty")),
                    M3eComponents.matchWrap());
            return;
        }

        // Calm MD3EX status hero
        int overallTone = classifyStatusTone(courseResult.overallResult);
        int heroBg = overallTone > 0 ? positiveBg()
                : (overallTone < 0 ? mutedErrorBg() : scheme.primaryContainer);
        int heroFg = overallTone > 0 ? positiveFg()
                : (overallTone < 0 ? mutedErrorFg() : scheme.onPrimaryContainer);
        int heroStroke = overallTone < 0 ? mutedErrorStroke() : M3eColorScheme.withAlpha(heroFg, 38);

        LinearLayout hero = M3eComponents.hRow(activity);
        hero.setGravity(Gravity.CENTER_VERTICAL);
        int hPad = M3eComponents.dp(activity, 18);
        hero.setPadding(hPad, hPad, hPad, hPad);
        hero.setBackground(M3eShapes.roundedRectWithStroke(activity, heroBg, 28f, heroStroke, 1f));

        FrameLayout medal = new FrameLayout(activity);
        int mSz = M3eComponents.dp(activity, 52);
        M3eShapes.ShapeType mShape = overallTone > 0 ? M3eShapes.ShapeType.CLOVER_4 : M3eShapes.ShapeType.COOKIE_7;
        M3eShapes.ExpressiveShapeView mShapeView = new M3eShapes.ExpressiveShapeView(
                activity, mShape, M3eColorScheme.withAlpha(heroFg, scheme.isDark ? 42 : 28));
        mShapeView.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        medal.addView(mShapeView, new FrameLayout.LayoutParams(MATCH, MATCH));
        ImageView mIcon = new ImageView(activity);
        mIcon.setImageDrawable(M3eIcons.get(
                activity,
                overallTone > 0 ? M3eIcons.Icon.CHECK
                        : (overallTone < 0 ? M3eIcons.Icon.ERROR : M3eIcons.Icon.STAR),
                24f, heroFg));
        mIcon.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        medal.addView(mIcon, new FrameLayout.LayoutParams(
                M3eComponents.dp(activity, 24), M3eComponents.dp(activity, 24), Gravity.CENTER));
        hero.addView(medal, M3eComponents.marginLp(
                mSz, mSz, 0, 0, M3eComponents.dp(activity, 16), 0));

        LinearLayout heroText = M3eComponents.col(activity);
        heroText.addView(M3eTypography.text(
                activity, TdtuM3eStrings.get("skills_results_overall"),
                M3eTypography.Role.LABEL_LARGE, M3eColorScheme.withAlpha(heroFg, 215)));
        TextView overallTv = M3eTypography.text(
                activity,
                !isBlank(courseResult.overallResult) ? courseResult.overallResult : "-",
                M3eTypography.Role.HEADLINE_MEDIUM,
                heroFg
        );
        overallTv.setTypeface(M3eTypography.typeface(900));
        heroText.addView(overallTv, M3eComponents.marginLp(
                WRAP, WRAP, 0, M3eComponents.dp(activity, 2), 0, 0));
        hero.addView(heroText, new LinearLayout.LayoutParams(0, WRAP, 1f));
        parent.addView(hero, M3eComponents.marginLp(
                MATCH, WRAP, 0, 0, 0, M3eComponents.dp(activity, 12)));

        // Actionable "Why it's not passed yet" callout card
        int onlineTone = classifyStatusTone(courseResult.onlineResult);
        int attTone = classifyStatusTone(courseResult.attendanceResult);
        int practiceTone = classifyStatusTone(courseResult.practiceResult);
        if (overallTone < 0 || onlineTone < 0 || attTone < 0 || practiceTone < 0) {
            View whyCard = buildResultWhyCard(onlineTone, attTone, practiceTone);
            if (whyCard != null) {
                parent.addView(whyCard, M3eComponents.marginLp(
                        MATCH, WRAP, 0, 0, 0, M3eComponents.dp(activity, 12)));
            }
        }

        // Balanced 3-row breakdown
        M3eComponents.SegmentedListContainer breakdown = new M3eComponents.SegmentedListContainer(activity, scheme);
        breakdown.addRow(buildResultBreakdownRow(
                M3eIcons.Icon.EXPLORE,
                scheme.primaryContainer,
                scheme.onPrimaryContainer,
                TdtuM3eStrings.get("skills_results_online"),
                courseResult.onlineResult), null);
        breakdown.addRow(buildResultBreakdownRow(
                M3eIcons.Icon.CALENDAR,
                scheme.secondaryContainer,
                scheme.onSecondaryContainer,
                TdtuM3eStrings.get("skills_results_attendance"),
                courseResult.attendanceResult), null);
        breakdown.addRow(buildResultBreakdownRow(
                M3eIcons.Icon.DOCUMENT,
                scheme.tertiaryContainer,
                scheme.onTertiaryContainer,
                TdtuM3eStrings.get("skills_results_practice"),
                courseResult.practiceResult), null);
        parent.addView(breakdown, M3eComponents.matchWrap());

        if (!isBlank(courseResult.note)) {
            LinearLayout noteCard = M3eComponents.col(activity);
            int np = M3eComponents.dp(activity, 16);
            noteCard.setPadding(np, np, np, np);
            noteCard.setBackground(M3eShapes.roundedRect(activity, scheme.surfaceContainer, 22f));
            noteCard.addView(M3eTypography.text(
                    activity, courseResult.note, M3eTypography.Role.BODY_MEDIUM, scheme.onSurface));
            parent.addView(noteCard, M3eComponents.marginLp(
                    MATCH, WRAP, 0, M3eComponents.dp(activity, 12), 0, 0));
        }
    }

    private View buildResultWhyCard(int onlineTone, int attTone, int practiceTone) {
        LinearLayout card = M3eComponents.col(activity);
        int pad = M3eComponents.dp(activity, 16);
        card.setPadding(pad, pad, pad, pad);
        card.setBackground(M3eShapes.roundedRectWithStroke(
                activity, cautionBg(), 24f,
                M3eColorScheme.withAlpha(cautionFg(), 64), 1f));

        LinearLayout header = M3eComponents.hRow(activity);
        ImageView icon = new ImageView(activity);
        icon.setImageDrawable(M3eIcons.get(activity, M3eIcons.Icon.INFO, 18f, cautionFg()));
        icon.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        header.addView(icon, M3eComponents.marginLp(
                M3eComponents.dp(activity, 18), M3eComponents.dp(activity, 18),
                0, 0, M3eComponents.dp(activity, 8), 0));
        TextView title = M3eTypography.text(
                activity, TdtuM3eStrings.get("skills_result_why_title"),
                M3eTypography.Role.TITLE_SMALL, cautionFg());
        title.setTypeface(M3eTypography.typeface(800));
        header.addView(title, M3eComponents.wrapWrap());
        card.addView(header, M3eComponents.matchWrap());

        int reasonsAdded = 0;
        long nowMs = System.currentTimeMillis();

        if (practiceTone < 0) {
            SkillsSubmission targetSub = null;
            for (int i = 0; i < submissions.size(); i++) {
                SkillsSubmission s = submissions.get(i);
                if (!s.isSubmitted()) {
                    targetSub = s;
                    break;
                }
            }
            if (targetSub == null && !submissions.isEmpty()) {
                targetSub = submissions.get(0);
            }
            boolean hasUnsubmitted = (targetSub != null && !targetSub.isSubmitted());
            String msg = hasUnsubmitted
                    ? TdtuM3eStrings.get("skills_result_reason_practice_unsubmitted")
                    : TdtuM3eStrings.get("skills_result_reason_practice_generic");
            TextView rTv = M3eTypography.text(activity, msg, M3eTypography.Role.BODY_MEDIUM, cautionFg());
            card.addView(rTv, M3eComponents.marginLp(
                    MATCH, WRAP, 0, M3eComponents.dp(activity, 10), 0, 0));

            if (targetSub != null && !isBlank(targetSub.endTime)) {
                String dueText = formatDueBadge(targetSub.endTime, nowMs);
                card.addView(buildWrappingPill(
                        M3eIcons.Icon.CLOCK, dueText,
                        M3eColorScheme.withAlpha(cautionFg(), scheme.isDark ? 36 : 26),
                        cautionFg(), true
                ), M3eComponents.marginLp(WRAP, WRAP, 0, M3eComponents.dp(activity, 8), 0, 0));
            }
            card.addView(M3eScreenKit.createPillButton(
                    activity,
                    TdtuM3eStrings.get("skills_result_go_reports"),
                    M3eColorScheme.withAlpha(cautionFg(), scheme.isDark ? 38 : 28),
                    cautionFg(),
                    v -> switchCourseTab(TAB_REPORTS)
            ), M3eComponents.marginLp(WRAP, WRAP, 0, M3eComponents.dp(activity, 10), 0, 0));
            reasonsAdded++;
        }

        if (onlineTone < 0) {
            TextView oTv = M3eTypography.text(
                    activity, TdtuM3eStrings.get("skills_result_reason_online"),
                    M3eTypography.Role.BODY_MEDIUM, cautionFg());
            card.addView(oTv, M3eComponents.marginLp(
                    MATCH, WRAP, 0, M3eComponents.dp(activity, 10), 0, 0));
            SkillsCourse c = detailCourse != null ? detailCourse : selectedCourse;
            if (c != null && !isBlank(c.endOnlineTime)) {
                String onDue = formatSkillsDate(c.endOnlineTime);
                card.addView(buildWrappingPill(
                        M3eIcons.Icon.CLOCK,
                        formatWithFallback("skills_online_until_fmt", onDue, onDue),
                        M3eColorScheme.withAlpha(cautionFg(), scheme.isDark ? 36 : 26),
                        cautionFg(), true
                ), M3eComponents.marginLp(WRAP, WRAP, 0, M3eComponents.dp(activity, 8), 0, 0));
            }
            card.addView(M3eScreenKit.createPillButton(
                    activity,
                    TdtuM3eStrings.get("skills_result_go_online"),
                    M3eColorScheme.withAlpha(cautionFg(), scheme.isDark ? 38 : 28),
                    cautionFg(),
                    v -> switchCourseTab(TAB_ONLINE)
            ), M3eComponents.marginLp(WRAP, WRAP, 0, M3eComponents.dp(activity, 10), 0, 0));
            reasonsAdded++;
        }

        if (attTone < 0) {
            TextView aTv = M3eTypography.text(
                    activity, TdtuM3eStrings.get("skills_result_reason_attendance"),
                    M3eTypography.Role.BODY_MEDIUM, cautionFg());
            card.addView(aTv, M3eComponents.marginLp(
                    MATCH, WRAP, 0, M3eComponents.dp(activity, 10), 0, 0));
            reasonsAdded++;
        }

        return reasonsAdded > 0 ? card : null;
    }

    private void switchCourseTab(int tabIdx) {
        if (selectedTab == tabIdx) {
            return;
        }
        saveCurrentScrollPosition();
        selectedTab = tabIdx;
        renderSeq++;
        loadCourseTab(tabIdx, false);
        renderCurrent(activeContainer);
    }

    private View buildResultBreakdownRow(
            M3eIcons.Icon icon,
            int badgeBg,
            int badgeFg,
            String label,
            String value
    ) {
        LinearLayout row = M3eComponents.hRow(activity);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setMinimumHeight(M3eComponents.dp(activity, 60));
        row.setPadding(
                M3eComponents.dp(activity, 14), M3eComponents.dp(activity, 12),
                M3eComponents.dp(activity, 14), M3eComponents.dp(activity, 12));

        FrameLayout badge = new FrameLayout(activity);
        int bSz = M3eComponents.dp(activity, 36);
        M3eShapes.ExpressiveShapeView bShape = new M3eShapes.ExpressiveShapeView(
                activity, M3eShapes.ShapeType.COOKIE_4, badgeBg);
        bShape.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        badge.addView(bShape, new FrameLayout.LayoutParams(MATCH, MATCH));
        ImageView iv = new ImageView(activity);
        iv.setImageDrawable(M3eIcons.get(activity, icon, 17f, badgeFg));
        iv.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        badge.addView(iv, new FrameLayout.LayoutParams(
                M3eComponents.dp(activity, 17), M3eComponents.dp(activity, 17), Gravity.CENTER));
        row.addView(badge, M3eComponents.marginLp(
                bSz, bSz, 0, 0, M3eComponents.dp(activity, 12), 0));

        TextView lbl = M3eTypography.text(activity, label, M3eTypography.Role.TITLE_SMALL, scheme.onSurface);
        lbl.setTypeface(M3eTypography.typeface(700));
        row.addView(lbl, new LinearLayout.LayoutParams(0, WRAP, 1f));

        String resolved = !isBlank(value) ? value : "-";
        row.addView(buildStatusPill(resolved), M3eComponents.marginLp(
                WRAP, WRAP, M3eComponents.dp(activity, 10), 0, 0, 0));
        return row;
    }

    private String formatDueBadge(String endRaw, long nowMs) {
        String dueFmt = formatSkillsDate(endRaw);
        String base = formatWithFallback("skills_report_due_fmt", dueFmt, dueFmt);
        int days = TdtuSkillsModels.daysRemaining(endRaw, nowMs);
        if (days == 0) {
            return base + MIDDLE_DOT + TdtuM3eStrings.get("skills_report_due_today");
        }
        if (days > 0) {
            String left = formatWithFallback("skills_report_days_left_fmt", days + "d", days);
            return base + MIDDLE_DOT + left;
        }
        return base;
    }

    private void buildTabReports(LinearLayout parent) {
        if (submissionsFromCache) {
            parent.addView(M3eScreenKit.buildSmallPill(
                    activity, M3eIcons.Icon.INFO, TdtuM3eStrings.get("cached_offline_hint"),
                    scheme.secondaryContainer, scheme.onSecondaryContainer, false
            ), M3eComponents.marginLp(WRAP, WRAP, 0, 0, 0, M3eComponents.dp(activity, 10)));
        }
        if (submissionsLoading && !submissionsLoaded) {
            parent.addView(M3eScreenKit.buildLoadingCard(activity, scheme), M3eComponents.matchWrap());
            return;
        }
        if (!isBlank(submissionsError) && submissions.isEmpty()) {
            parent.addView(M3eScreenKit.buildErrorCard(
                    activity, scheme, submissionsError,
                    v -> loadCourseSubmissions(selectedCourse.courseId, true)), M3eComponents.matchWrap());
            return;
        }

        if (submissions.isEmpty()) {
            parent.addView(M3eScreenKit.buildEmptyCard(
                    activity, scheme, TdtuM3eStrings.get("skills_reports_empty")),
                    M3eComponents.matchWrap());
        } else {
            long nowMs = System.currentTimeMillis();
            for (int i = 0; i < submissions.size(); i++) {
                final SkillsSubmission sub = submissions.get(i);
                int subState = TdtuSkillsModels.classifySubmissionState(sub, nowMs);
                LinearLayout card = M3eComponents.col(activity);
                int pad = M3eComponents.dp(activity, 16);
                card.setPadding(pad, pad, pad, pad);
                int borderColor = subState == TdtuSkillsModels.SUBMISSION_STATE_OPEN_PENDING
                        ? M3eColorScheme.withAlpha(cautionFg(), 120)
                        : (subState == TdtuSkillsModels.SUBMISSION_STATE_OVERDUE
                                ? mutedErrorStroke()
                                : M3eColorScheme.withAlpha(scheme.outlineVariant, 90));
                card.setBackground(M3eShapes.roundedRectWithStroke(
                        activity, scheme.surfaceContainer, 24f, borderColor,
                        subState == TdtuSkillsModels.SUBMISSION_STATE_OPEN_PENDING ? 1.25f : 0.75f));

                TextView title = M3eTypography.text(
                        activity, safeStr(sub.submissionName), M3eTypography.Role.TITLE_SMALL, scheme.onSurface);
                title.setTypeface(M3eTypography.typeface(800));
                card.addView(title, M3eComponents.matchWrap());

                if (subState == TdtuSkillsModels.SUBMISSION_STATE_OPEN_PENDING) {
                    card.addView(buildSubmissionWarningBanner(
                            cautionBg(), cautionFg(), M3eIcons.Icon.ERROR,
                            TdtuM3eStrings.get("skills_report_not_submitted"),
                            TdtuM3eStrings.get("skills_report_not_submitted_msg"),
                            !isBlank(sub.endTime) ? formatDueBadge(sub.endTime, nowMs) : "",
                            sub.allowLate
                    ), M3eComponents.marginLp(MATCH, WRAP, 0, M3eComponents.dp(activity, 10), 0, 0));
                } else if (subState == TdtuSkillsModels.SUBMISSION_STATE_OVERDUE) {
                    card.addView(buildSubmissionWarningBanner(
                            mutedErrorBg(), mutedErrorFg(), M3eIcons.Icon.ERROR,
                            TdtuM3eStrings.get("skills_report_overdue"),
                            TdtuM3eStrings.get("skills_report_overdue_msg"),
                            !isBlank(sub.endTime) ? formatDueBadge(sub.endTime, nowMs) : "",
                            sub.allowLate
                    ), M3eComponents.marginLp(MATCH, WRAP, 0, M3eComponents.dp(activity, 10), 0, 0));
                } else if (subState == TdtuSkillsModels.SUBMISSION_STATE_SUBMITTED) {
                    card.addView(M3eScreenKit.buildSmallPill(
                            activity, M3eIcons.Icon.CHECK, TdtuM3eStrings.get("skills_report_submitted"),
                            positiveBg(), positiveFg(), false
                    ), M3eComponents.marginLp(WRAP, WRAP, 0, M3eComponents.dp(activity, 8), 0, 0));
                } else {
                    card.addView(M3eScreenKit.buildSmallPill(
                            activity, M3eIcons.Icon.CALENDAR, TdtuM3eStrings.get("skills_report_upcoming"),
                            scheme.secondaryContainer, scheme.onSecondaryContainer, false
                    ), M3eComponents.marginLp(WRAP, WRAP, 0, M3eComponents.dp(activity, 8), 0, 0));
                }

                String window = joinNonEmpty(
                        EN_DASH, formatSkillsDate(sub.startTime), formatSkillsDate(sub.endTime));
                if (!isBlank(window)) {
                    card.addView(buildWrappingPill(
                            M3eIcons.Icon.CLOCK, window,
                            scheme.surfaceContainerHigh, scheme.onSurfaceVariant, true
                    ), M3eComponents.marginLp(WRAP, WRAP, 0, M3eComponents.dp(activity, 8), 0, 0));
                }
                if (!isBlank(sub.submissionType)) {
                    card.addView(M3eScreenKit.buildSmallPill(
                            activity, null, sub.submissionType,
                            scheme.secondaryContainer, scheme.onSecondaryContainer, false
                    ), M3eComponents.marginLp(WRAP, WRAP, 0, M3eComponents.dp(activity, 6), 0, 0));
                }

                if (!isBlank(sub.descriptionHtml)) {
                    card.addView(buildSafeHtmlTextView(
                            sub.descriptionHtml, M3eTypography.Role.BODY_MEDIUM,
                            scheme.primary, scheme.surfaceContainer),
                            M3eComponents.marginLp(MATCH, WRAP, 0, M3eComponents.dp(activity, 10), 0, 0));
                }
                if (!isBlank(sub.uploadedFiles)) {
                    card.addView(buildWrappingPill(
                            M3eIcons.Icon.DOCUMENT, sub.uploadedFiles,
                            scheme.surfaceContainerHigh, scheme.onSurfaceVariant, false
                    ), M3eComponents.marginLp(WRAP, WRAP, 0, M3eComponents.dp(activity, 8), 0, 0));
                }

                card.addView(M3eScreenKit.createPillButton(
                        activity,
                        TdtuM3eStrings.get("skills_open_web"),
                        scheme.primaryContainer,
                        scheme.onPrimaryContainer,
                        v -> openPortal(sub.submissionName, TdtuSkillsModels.SKILLS_BASE_URL + "/")
                ), M3eComponents.marginLp(WRAP, WRAP, 0, M3eComponents.dp(activity, 12), 0, 0));

                parent.addView(card, M3eComponents.marginLp(
                        MATCH, WRAP, 0, 0, 0, M3eComponents.dp(activity, 10)));
            }
        }

        if (!sampleReports.isEmpty()) {
            parent.addView(buildSectionHeader(
                    M3eIcons.Icon.DOCUMENT, TdtuM3eStrings.get("skills_sample_reports"), null),
                    M3eComponents.marginLp(MATCH, WRAP, 0, M3eComponents.dp(activity, 14), 0, M3eComponents.dp(activity, 8)));
            parent.addView(buildDocumentList(sampleReports), M3eComponents.matchWrap());
        }
    }

    private View buildSubmissionWarningBanner(
            int bg,
            int fg,
            M3eIcons.Icon icon,
            String headline,
            String bodyMsg,
            String dueBadge,
            boolean allowLate
    ) {
        LinearLayout box = M3eComponents.col(activity);
        int pad = M3eComponents.dp(activity, 12);
        box.setPadding(pad, pad, pad, pad);
        box.setBackground(M3eShapes.roundedRectWithStroke(
                activity, bg, 18f, M3eColorScheme.withAlpha(fg, 76), 1f));

        LinearLayout top = M3eComponents.hRow(activity);
        ImageView iv = new ImageView(activity);
        iv.setImageDrawable(M3eIcons.get(activity, icon, 18f, fg));
        iv.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        top.addView(iv, M3eComponents.marginLp(
                M3eComponents.dp(activity, 18), M3eComponents.dp(activity, 18),
                0, 0, M3eComponents.dp(activity, 8), 0));
        TextView headTv = M3eTypography.text(activity, headline, M3eTypography.Role.LABEL_LARGE, fg);
        headTv.setTypeface(M3eTypography.typeface(800));
        top.addView(headTv, M3eComponents.wrapWrap());
        box.addView(top, M3eComponents.matchWrap());

        if (!isBlank(bodyMsg)) {
            box.addView(M3eTypography.text(activity, bodyMsg, M3eTypography.Role.BODY_SMALL, fg),
                    M3eComponents.marginLp(MATCH, WRAP, 0, M3eComponents.dp(activity, 6), 0, 0));
        }
        if (!isBlank(dueBadge)) {
            box.addView(buildWrappingPill(
                    M3eIcons.Icon.CLOCK, dueBadge,
                    M3eColorScheme.withAlpha(fg, scheme.isDark ? 36 : 24), fg, true
            ), M3eComponents.marginLp(WRAP, WRAP, 0, M3eComponents.dp(activity, 8), 0, 0));
        }
        if (allowLate) {
            box.addView(M3eScreenKit.buildSmallPill(
                    activity, M3eIcons.Icon.INFO, TdtuM3eStrings.get("skills_report_late_allowed"),
                    M3eColorScheme.withAlpha(fg, scheme.isDark ? 28 : 20), fg, false
            ), M3eComponents.marginLp(WRAP, WRAP, 0, M3eComponents.dp(activity, 6), 0, 0));
        }
        return box;
    }

    private void buildTabGroup(LinearLayout parent) {
        if (groupFromCache) {
            parent.addView(M3eScreenKit.buildSmallPill(
                    activity, M3eIcons.Icon.INFO, TdtuM3eStrings.get("cached_offline_hint"),
                    scheme.secondaryContainer, scheme.onSecondaryContainer, false
            ), M3eComponents.marginLp(WRAP, WRAP, 0, 0, 0, M3eComponents.dp(activity, 10)));
        }
        if (groupLoading && !groupLoaded) {
            parent.addView(M3eScreenKit.buildLoadingCard(activity, scheme), M3eComponents.matchWrap());
            return;
        }
        if (!isBlank(groupError) && groupMembers.isEmpty()) {
            parent.addView(M3eScreenKit.buildErrorCard(
                    activity, scheme, groupError,
                    v -> loadGroupRoster(selectedCourse.courseId, selectedCourse.groupId, true)),
                    M3eComponents.matchWrap());
            return;
        }
        if (groupMembers.isEmpty()) {
            parent.addView(M3eScreenKit.buildEmptyCard(
                    activity, scheme, TdtuM3eStrings.get("skills_group_empty")),
                    M3eComponents.matchWrap());
            return;
        }

        String groupTitle = !isBlank(groupMembers.get(0).groupName)
                ? groupMembers.get(0).groupName
                : formatGroupLabel(selectedCourse != null ? selectedCourse.groupId : "");
        if (!isBlank(groupTitle)) {
            parent.addView(buildSectionHeader(
                    M3eIcons.Icon.PERSON, groupTitle, String.valueOf(groupMembers.size())),
                    M3eComponents.marginLp(MATCH, WRAP, 0, 0, 0, M3eComponents.dp(activity, 10)));
        }

        M3eComponents.SegmentedListContainer list = new M3eComponents.SegmentedListContainer(activity, scheme);
        for (int i = 0; i < groupMembers.size(); i++) {
            SkillsGroupMember m = groupMembers.get(i);
            LinearLayout row = M3eComponents.hRow(activity);
            int padH = M3eComponents.dp(activity, 14);
            int padV = M3eComponents.dp(activity, 12);
            row.setPadding(padH, padV, padH, padV);

            String cleanName = stripLeadingStudentId(m.studentName, m.studentId);
            String displayName = !isBlank(cleanName) ? cleanName : safeStr(m.studentName);

            int avatarBg = m.leader ? scheme.tertiaryContainer
                    : (i % 2 == 0 ? scheme.primaryContainer : scheme.secondaryContainer);
            int avatarFg = m.leader ? scheme.onTertiaryContainer
                    : (i % 2 == 0 ? scheme.onPrimaryContainer : scheme.onSecondaryContainer);
            M3eShapes.ExpressiveShapeView avatar = new M3eShapes.ExpressiveShapeView(
                    activity, m.leader ? M3eShapes.ShapeType.COOKIE_7 : M3eShapes.ShapeType.SQUIRCLE, avatarBg);
            avatar.setLabel(computeInitials(displayName, m.studentId), avatarFg, 13f);
            row.addView(avatar, M3eComponents.marginLp(
                    M3eComponents.dp(activity, 42), M3eComponents.dp(activity, 42),
                    0, 0, M3eComponents.dp(activity, 12), 0));

            LinearLayout col = M3eComponents.col(activity);
            TextView name = M3eTypography.text(
                    activity, displayName, M3eTypography.Role.TITLE_SMALL, scheme.onSurface);
            col.addView(name, M3eComponents.matchWrap());
            if (!isBlank(m.studentId)) {
                TextView id = M3eTypography.tabularText(
                        activity, m.studentId, M3eTypography.Role.BODY_SMALL, scheme.onSurfaceVariant);
                col.addView(id, M3eComponents.marginLp(
                        MATCH, WRAP, 0, M3eComponents.dp(activity, 2), 0, 0));
            }
            row.addView(col, new LinearLayout.LayoutParams(0, WRAP, 1f));

            if (m.leader) {
                row.addView(M3eScreenKit.buildSmallPill(
                        activity, M3eIcons.Icon.STAR, TdtuM3eStrings.get("skills_group_leader"),
                        scheme.tertiaryContainer, scheme.onTertiaryContainer, false),
                        M3eComponents.marginLp(WRAP, WRAP, M3eComponents.dp(activity, 8), 0, 0, 0));
            }
            list.addRow(row, null);
        }
        parent.addView(list, M3eComponents.matchWrap());
    }

    private void buildTabInfo(LinearLayout parent, SkillsCourse course) {
        if (detailLoading && isBlank(course.descriptionHtml)) {
            parent.addView(M3eScreenKit.buildLoadingCard(activity, scheme), M3eComponents.matchWrap());
        } else if (!isBlank(course.descriptionHtml)) {
            parent.addView(buildHtmlSectionCard(
                    M3eIcons.Icon.INFO,
                    TdtuM3eStrings.get("skills_intro_title"),
                    course.descriptionHtml,
                    scheme.surfaceContainer,
                    scheme.primary
            ), M3eComponents.marginLp(MATCH, WRAP, 0, 0, 0, M3eComponents.dp(activity, 12)));
        }

        if (rulesLoading && isBlank(rulesHtml)) {
            parent.addView(M3eScreenKit.buildLoadingCard(activity, scheme), M3eComponents.marginLp(
                    MATCH, WRAP, 0, 0, 0, M3eComponents.dp(activity, 12)));
        } else if (!isBlank(rulesHtml)) {
            parent.addView(buildHtmlSectionCard(
                    M3eIcons.Icon.SHIELD,
                    TdtuM3eStrings.get("skills_rules_title"),
                    rulesHtml,
                    scheme.surfaceContainer,
                    scheme.tertiary
            ), M3eComponents.marginLp(MATCH, WRAP, 0, 0, 0, M3eComponents.dp(activity, 12)));
        } else if (!isBlank(rulesError)) {
            parent.addView(M3eScreenKit.buildErrorCard(
                    activity, scheme, rulesError,
                    v -> loadCourseRules(course.courseId, true)),
                    M3eComponents.marginLp(MATCH, WRAP, 0, 0, 0, M3eComponents.dp(activity, 12)));
        }

        if (!refDocs.isEmpty()) {
            parent.addView(buildSectionHeader(
                    M3eIcons.Icon.DOCUMENT, TdtuM3eStrings.get("skills_ref_docs"), null),
                    M3eComponents.marginLp(MATCH, WRAP, 0, M3eComponents.dp(activity, 4), 0, M3eComponents.dp(activity, 8)));
            parent.addView(buildDocumentList(refDocs), M3eComponents.matchWrap());
        }

        if (isBlank(course.descriptionHtml) && isBlank(rulesHtml) && refDocs.isEmpty()
                && !detailLoading && !rulesLoading && !refDocsLoading) {
            parent.addView(M3eScreenKit.buildEmptyCard(
                    activity, scheme, TdtuM3eStrings.get("empty_data")), M3eComponents.matchWrap());
        }
    }

    // -------------------------------------------------------------------------
    // VIEW_UNITS & VIEW_UNIT_VIEWER
    // -------------------------------------------------------------------------

    private void buildUnitsContent(LinearLayout root, boolean stagger) {
        if (selectedLesson == null) {
            root.addView(M3eScreenKit.buildEmptyCard(
                    activity, scheme, TdtuM3eStrings.get("skills_units_empty")),
                    M3eComponents.matchWrap());
            return;
        }

        List<View> animateItems = new ArrayList<>();

        // Lesson header card
        LinearLayout header = M3eComponents.col(activity);
        int hp = M3eComponents.dp(activity, 16);
        header.setPadding(hp, hp, hp, hp);
        header.setBackground(M3eShapes.roundedRect(activity, scheme.primaryContainer, 28f));

        TextView lt = M3eTypography.text(
                activity, safeStr(selectedLesson.lessonName),
                M3eTypography.Role.TITLE_LARGE, scheme.onPrimaryContainer);
        lt.setTypeface(M3eTypography.typeface(800));
        header.addView(lt, M3eComponents.matchWrap());

        String dateRange = joinNonEmpty(
                EN_DASH,
                formatSkillsDate(selectedLesson.startDate),
                formatSkillsDate(selectedLesson.endDate));
        if (!isBlank(dateRange)) {
            header.addView(buildWrappingPill(
                    M3eIcons.Icon.CLOCK, dateRange,
                    M3eColorScheme.withAlpha(scheme.primary, 36), scheme.onPrimaryContainer, true
            ), M3eComponents.marginLp(WRAP, WRAP, 0, M3eComponents.dp(activity, 8), 0, 0));
        }
        if (!isBlank(selectedLesson.descriptionHtml)) {
            TextView desc = buildSafeHtmlTextView(
                    selectedLesson.descriptionHtml,
                    M3eTypography.Role.BODY_MEDIUM,
                    scheme.onPrimaryContainer,
                    scheme.primaryContainer);
            desc.setTextColor(M3eColorScheme.withAlpha(scheme.onPrimaryContainer, 225));
            header.addView(desc, M3eComponents.marginLp(
                    MATCH, WRAP, 0, M3eComponents.dp(activity, 8), 0, 0));
        }
        root.addView(header, M3eComponents.marginLp(
                MATCH, WRAP, 0, 0, 0, M3eComponents.dp(activity, 14)));
        animateItems.add(header);

        if (unitsFromCache) {
            root.addView(M3eScreenKit.buildSmallPill(
                    activity, M3eIcons.Icon.INFO, TdtuM3eStrings.get("cached_offline_hint"),
                    scheme.secondaryContainer, scheme.onSecondaryContainer, false
            ), M3eComponents.marginLp(WRAP, WRAP, 0, 0, 0, M3eComponents.dp(activity, 10)));
        }

        if (unitsLoading && !unitsLoaded) {
            root.addView(M3eScreenKit.buildLoadingCard(activity, scheme), M3eComponents.matchWrap());
            return;
        }
        if (!isBlank(unitsError) && units.isEmpty()) {
            root.addView(M3eScreenKit.buildErrorCard(
                    activity, scheme, unitsError, v -> loadUnits(selectedLesson.id, true)),
                    M3eComponents.matchWrap());
            return;
        }
        if (units.isEmpty()) {
            root.addView(M3eScreenKit.buildEmptyCard(
                    activity, scheme, TdtuM3eStrings.get("skills_units_empty")),
                    M3eComponents.matchWrap());
        } else {
            M3eComponents.SegmentedListContainer list = new M3eComponents.SegmentedListContainer(activity, scheme);
            for (int i = 0; i < units.size(); i++) {
                final SkillsUnit unit = units.get(i);
                LinearLayout row = M3eComponents.hRow(activity);
                int padH = M3eComponents.dp(activity, 14);
                int padV = M3eComponents.dp(activity, 13);
                row.setPadding(padH, padV, padH, padV);

                M3eShapes.ExpressiveShapeView num = new M3eShapes.ExpressiveShapeView(
                        activity, M3eShapes.ShapeType.SQUIRCLE,
                        classifyStatusTone(unit.studyStatus) > 0 ? positiveBg() : scheme.secondaryContainer);
                num.setLabel(String.valueOf(i + 1),
                        classifyStatusTone(unit.studyStatus) > 0 ? positiveFg() : scheme.onSecondaryContainer, 13f);
                row.addView(num, M3eComponents.marginLp(
                        M3eComponents.dp(activity, 38), M3eComponents.dp(activity, 38),
                        0, 0, M3eComponents.dp(activity, 12), 0));

                LinearLayout col = M3eComponents.col(activity);
                TextView title = M3eTypography.text(
                        activity, safeStr(unit.unitName), M3eTypography.Role.TITLE_SMALL, scheme.onSurface);
                title.setMaxLines(2);
                col.addView(title, M3eComponents.matchWrap());

                LinearLayout pills = M3eComponents.hRow(activity);
                if (!isRawBooleanOrNullStatus(unit.studyStatus)) {
                    pills.addView(buildStatusPill(unit.studyStatus));
                }
                if (!isBlank(unit.fileType)) {
                    if (pills.getChildCount() > 0) {
                        pills.addView(M3eComponents.hSpacer(activity, 6));
                    }
                    pills.addView(M3eScreenKit.buildSmallPill(
                            activity, M3eIcons.Icon.DOCUMENT, unit.fileType.toUpperCase(Locale.ROOT),
                            scheme.surfaceContainerHigh, scheme.onSurfaceVariant, false));
                }
                if (!isBlank(unit.linkVideo)) {
                    if (pills.getChildCount() > 0) {
                        pills.addView(M3eComponents.hSpacer(activity, 6));
                    }
                    pills.addView(M3eScreenKit.buildSmallPill(
                            activity, M3eIcons.Icon.ARROW_UP_RIGHT, "Video",
                            scheme.tertiaryContainer, scheme.onTertiaryContainer, false));
                }
                if (unit.timeOut > 0) {
                    if (pills.getChildCount() > 0) {
                        pills.addView(M3eComponents.hSpacer(activity, 6));
                    }
                    pills.addView(M3eScreenKit.buildSmallPill(
                            activity, M3eIcons.Icon.CLOCK, unit.timeOut + "s",
                            scheme.surfaceContainerHigh, scheme.onSurfaceVariant, true));
                }
                if (pills.getChildCount() > 0) {
                    col.addView(pills, M3eComponents.marginLp(
                            WRAP, WRAP, 0, M3eComponents.dp(activity, 6), 0, 0));
                }
                row.addView(col, new LinearLayout.LayoutParams(0, WRAP, 1f));

                ImageView chev = new ImageView(activity);
                chev.setImageDrawable(M3eIcons.get(activity, M3eIcons.Icon.CHEVRON_RIGHT, 18f, scheme.onSurfaceVariant));
                chev.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
                row.addView(chev, M3eComponents.marginLp(
                        M3eComponents.dp(activity, 18), M3eComponents.dp(activity, 18),
                        M3eComponents.dp(activity, 8), 0, 0, 0));

                list.addRow(row, v -> {
                    selectedUnit = unit;
                    navigateTo(VIEW_UNIT_VIEWER, activeContainer, true);
                });
                animateItems.add(row);
            }
            root.addView(list, M3eComponents.matchWrap());
        }

        if (!lessonFiles.isEmpty()) {
            root.addView(buildSectionHeader(
                    M3eIcons.Icon.DOCUMENT, TdtuM3eStrings.get("skills_ref_docs"), null),
                    M3eComponents.marginLp(MATCH, WRAP, 0, M3eComponents.dp(activity, 18), 0, M3eComponents.dp(activity, 8)));
            root.addView(buildDocumentList(lessonFiles), M3eComponents.matchWrap());
        }

        if (stagger) {
            M3eMotion.staggerEntrance(animateItems, 0L, 32L);
        }
    }

    private void buildUnitViewerContent(LinearLayout root) {
        if (selectedUnit == null) {
            root.addView(M3eScreenKit.buildEmptyCard(
                    activity, scheme, TdtuM3eStrings.get("skills_units_empty")),
                    M3eComponents.matchWrap());
            return;
        }
        final SkillsUnit unit = selectedUnit;

        TextView title = M3eTypography.text(
                activity, safeStr(unit.unitName), M3eTypography.Role.HEADLINE_MEDIUM, scheme.onSurface);
        title.setTypeface(M3eTypography.typeface(800));
        root.addView(title, M3eComponents.matchWrap());

        LinearLayout pills = M3eComponents.hRow(activity);
        if (!isRawBooleanOrNullStatus(unit.studyStatus)) {
            pills.addView(buildStatusPill(unit.studyStatus));
        }
        if (!isBlank(unit.fileType)) {
            if (pills.getChildCount() > 0) {
                pills.addView(M3eComponents.hSpacer(activity, 6));
            }
            pills.addView(M3eScreenKit.buildSmallPill(
                    activity, M3eIcons.Icon.DOCUMENT, unit.fileType.toUpperCase(Locale.ROOT),
                    scheme.surfaceContainerHigh, scheme.onSurfaceVariant, false));
        }
        if (pills.getChildCount() > 0) {
            root.addView(pills, M3eComponents.marginLp(
                    WRAP, WRAP, 0, M3eComponents.dp(activity, 10), 0, 0));
        }

        // Slide image (aspect-fit full width)
        String imgUrl = resolveSkillsUrl(unit.imageUrl);
        if (M3eImageLoader.isSafeImageUrl(imgUrl)) {
            FrameLayout imgCard = new FrameLayout(activity);
            imgCard.setBackground(M3eShapes.roundedRectWithStroke(
                    activity, scheme.surfaceContainer, 24f,
                    M3eColorScheme.withAlpha(scheme.outlineVariant, 90), 0.75f));
            M3eShapes.clipToRoundedRect(imgCard, 24f);
            ImageView iv = new ImageView(activity);
            iv.setAdjustViewBounds(true);
            iv.setScaleType(ImageView.ScaleType.FIT_CENTER);
            iv.setMinimumHeight(M3eComponents.dp(activity, 180));
            M3eImageLoader.getInstance(activity).loadInto(
                    iv, imgUrl, 1080, 1080, scheme.surfaceContainer);
            imgCard.addView(iv, new FrameLayout.LayoutParams(MATCH, WRAP));
            imgCard.setClickable(true);
            imgCard.setOnClickListener(v -> M3eScreenKit.openHttpUrl(activity, imgUrl));
            root.addView(imgCard, M3eComponents.marginLp(
                    MATCH, WRAP, 0, M3eComponents.dp(activity, 14), 0, 0));
        }

        if (!isBlank(unit.contentHtml)) {
            LinearLayout htmlCard = M3eComponents.col(activity);
            int pad = M3eComponents.dp(activity, 18);
            htmlCard.setPadding(pad, pad, pad, pad);
            htmlCard.setBackground(M3eShapes.roundedRect(activity, scheme.surfaceContainer, 24f));
            htmlCard.addView(buildSafeHtmlTextView(unit.contentHtml, M3eTypography.Role.BODY_LARGE),
                    M3eComponents.matchWrap());
            root.addView(htmlCard, M3eComponents.marginLp(
                    MATCH, WRAP, 0, M3eComponents.dp(activity, 14), 0, 0));
        }

        // Action buttons (video / file / external link / survey)
        LinearLayout actions = M3eComponents.col(activity);
        final String videoUrl = resolveSkillsUrl(unit.linkVideo);
        if (M3eScreenKit.isSafeHttpUrl(videoUrl)) {
            actions.addView(M3eScreenKit.createPillButton(
                    activity,
                    TdtuM3eStrings.get("skills_watch_video"),
                    scheme.primary,
                    scheme.onPrimary,
                    v -> M3eScreenKit.openHttpUrl(activity, videoUrl)
            ), M3eComponents.marginLp(MATCH, WRAP, 0, 0, 0, M3eComponents.dp(activity, 10)));
        }
        final String fileUrl = resolveSkillsUrl(unit.fileUrl);
        if (M3eScreenKit.isSafeHttpUrl(fileUrl)) {
            String fLabel = !isBlank(unit.fileName)
                    ? TdtuM3eStrings.get("skills_open_file") + " (" + unit.fileName + ")"
                    : TdtuM3eStrings.get("skills_open_file");
            actions.addView(M3eScreenKit.createPillButton(
                    activity, fLabel, scheme.secondaryContainer, scheme.onSecondaryContainer,
                    v -> openDocumentUrl(fileUrl)
            ), M3eComponents.marginLp(MATCH, WRAP, 0, 0, 0, M3eComponents.dp(activity, 10)));
        }
        final String extUrl = resolveSkillsUrl(unit.externalLink);
        if (M3eScreenKit.isSafeHttpUrl(extUrl)) {
            actions.addView(M3eScreenKit.createPillButton(
                    activity, TdtuM3eStrings.get("skills_open_web"),
                    scheme.tertiaryContainer, scheme.onTertiaryContainer,
                    v -> openPortal(TdtuM3eStrings.get("skills_title"), extUrl)
            ), M3eComponents.marginLp(MATCH, WRAP, 0, 0, 0, M3eComponents.dp(activity, 10)));
        } else if (unit.surveyId > 0) {
            actions.addView(M3eScreenKit.createPillButton(
                    activity, TdtuM3eStrings.get("skills_open_web"),
                    scheme.tertiaryContainer, scheme.onTertiaryContainer,
                    v -> openPortal(unit.unitName, TdtuSkillsModels.SKILLS_BASE_URL + "/")
            ), M3eComponents.marginLp(MATCH, WRAP, 0, 0, 0, M3eComponents.dp(activity, 10)));
        }
        if (actions.getChildCount() > 0) {
            root.addView(actions, M3eComponents.marginLp(
                    MATCH, WRAP, 0, M3eComponents.dp(activity, 16), 0, 0));
        }
    }

    // -------------------------------------------------------------------------
    // VIEW_NEWS_DETAIL — Sanitized Reader
    // -------------------------------------------------------------------------

    private void buildNewsDetailContent(LinearLayout root) {
        if (selectedNews == null) {
            root.addView(M3eScreenKit.buildEmptyCard(
                    activity, scheme, TdtuM3eStrings.get("skills_announcements_empty")),
                    M3eComponents.matchWrap());
            return;
        }
        final SkillsAnnouncement item = selectedNews;

        LinearLayout card = M3eComponents.col(activity);
        int pad = M3eComponents.dp(activity, 20);
        card.setPadding(pad, pad, pad, pad);
        card.setBackground(M3eShapes.roundedRectWithStroke(
                activity, scheme.surfaceContainer, 28f,
                M3eColorScheme.withAlpha(scheme.outlineVariant, 90), 0.75f));

        TextView title = M3eTypography.text(
                activity, safeStr(item.title), M3eTypography.Role.HEADLINE_MEDIUM, scheme.onSurface);
        title.setTypeface(M3eTypography.typeface(800));
        card.addView(title, M3eComponents.matchWrap());

        LinearLayout meta = M3eComponents.hRow(activity);
        String newsDate = formatSkillsDate(item.postDateStr);
        if (!isBlank(newsDate)) {
            meta.addView(M3eScreenKit.buildSmallPill(
                    activity, M3eIcons.Icon.CLOCK, newsDate,
                    scheme.surfaceContainerHigh, scheme.onSurfaceVariant, true));
        }
        String termTag = !isBlank(item.term) ? item.term : joinNonEmpty(" ", item.semester, item.academicYear);
        if (!isBlank(termTag)) {
            if (meta.getChildCount() > 0) {
                meta.addView(M3eComponents.hSpacer(activity, 6));
            }
            meta.addView(M3eScreenKit.buildSmallPill(
                    activity, null, termTag,
                    scheme.secondaryContainer, scheme.onSecondaryContainer, false));
        }
        if (meta.getChildCount() > 0) {
            card.addView(meta, M3eComponents.marginLp(
                    WRAP, WRAP, 0, M3eComponents.dp(activity, 10), 0, 0));
        }

        if (!isBlank(item.contentHtml)) {
            View divider = new View(activity);
            divider.setBackgroundColor(M3eColorScheme.withAlpha(scheme.outlineVariant, 120));
            card.addView(divider, M3eComponents.marginLp(
                    MATCH, Math.max(1, M3eComponents.dp(activity, 1)),
                    0, M3eComponents.dp(activity, 14), 0, M3eComponents.dp(activity, 14)));
            card.addView(buildSafeHtmlTextView(item.contentHtml, M3eTypography.Role.BODY_LARGE),
                    M3eComponents.matchWrap());
        }

        card.addView(M3eScreenKit.createPillButton(
                activity, TdtuM3eStrings.get("skills_open_web"),
                scheme.primaryContainer, scheme.onPrimaryContainer,
                v -> openPortal(item.title, TdtuSkillsModels.SKILLS_BASE_URL + "/")
        ), M3eComponents.marginLp(WRAP, WRAP, 0, M3eComponents.dp(activity, 18), 0, 0));

        root.addView(card, M3eComponents.matchWrap());
    }

    // -------------------------------------------------------------------------
    // Async Data Loaders
    // -------------------------------------------------------------------------

    private int beginRefreshBatch(boolean force) {
        if (!force) {
            return -1;
        }
        return inRefreshBatch ? refreshBatchSeq : ++refreshBatchSeq;
    }

    private void maybeToastStaleFallback(ApiResult<?> result, int batchSeq) {
        if (batchSeq <= 0 || batchSeq == lastStaleToastBatchSeq || result == null || !result.isStaleFallback()) {
            return;
        }
        lastStaleToastBatchSeq = batchSeq;
        if (hostActions != null && !isBlank(result.staleError)) {
            hostActions.showToast(result.staleError);
        }
    }

    private void loadHomeData(boolean force) {
        final int gen = dataGen;
        final int batchSeq = beginRefreshBatch(force);
        boolean startedBatch = force && !inRefreshBatch;
        if (startedBatch) {
            inRefreshBatch = true;
        }
        try {
            if (force || !newsLoaded) {
                newsLoading = true;
                newsError = "";
                TdtuSkillsApiClient.getInstance(activity).getTop5News(
                        force,
                        new TdtuM3eApiClient.Callback<ApiResult<List<SkillsAnnouncement>>>() {
                            @Override
                            public void onResult(ApiResult<List<SkillsAnnouncement>> result) {
                                if (gen != dataGen) {
                                    return;
                                }
                                newsLoading = false;
                                if (result != null && result.unauthorized401) {
                                    handleUnauthorizedIfNeeded(result);
                                    return;
                                }
                                if (result != null && result.ok && result.data != null) {
                                    announcements = new ArrayList<>(result.data);
                                    newsLoaded = true;
                                    newsFromCache = result.fromCache;
                                    newsError = "";
                                    maybeToastStaleFallback(result, batchSeq);
                                } else {
                                    newsError = errMsg(result);
                                }
                                if (canUpdateUi(gen, VIEW_HOME, -1)) {
                                    renderCurrent(activeContainer);
                                }
                            }
                        }
                );
            }
            if (force || !coursesLoaded) {
                loadMyCourses(force);
            }
        } finally {
            if (startedBatch) {
                inRefreshBatch = false;
            }
        }
    }

    private void loadCatalog(boolean force) {
        if (subjectsLoading && !force) {
            return;
        }
        final int gen = dataGen;
        final int batchSeq = beginRefreshBatch(force);
        subjectsLoading = true;
        subjectsError = "";
        TdtuSkillsApiClient.getInstance(activity).getSubjects(
                force,
                new TdtuM3eApiClient.Callback<ApiResult<List<SkillsSubject>>>() {
                    @Override
                    public void onResult(ApiResult<List<SkillsSubject>> result) {
                        if (gen != dataGen) {
                            return;
                        }
                        subjectsLoading = false;
                        if (result != null && result.unauthorized401) {
                            handleUnauthorizedIfNeeded(result);
                            return;
                        }
                        if (result != null && result.ok && result.data != null) {
                            subjects = new ArrayList<>(result.data);
                            subjectsLoaded = true;
                            subjectsFromCache = result.fromCache;
                            subjectsError = "";
                            maybeToastStaleFallback(result, batchSeq);
                        } else {
                            subjectsError = errMsg(result);
                        }
                        if (canUpdateUi(gen, VIEW_CATALOG, -1)) {
                            populateCatalogList(false);
                        }
                    }
                }
        );
    }

    private void loadMyCourses(boolean force) {
        if (coursesLoading && !force) {
            return;
        }
        final int gen = dataGen;
        final int batchSeq = beginRefreshBatch(force);
        coursesLoading = true;
        coursesError = "";
        TdtuSkillsApiClient.getInstance(activity).getMyCourses(
                force,
                new TdtuM3eApiClient.Callback<ApiResult<List<SkillsCourse>>>() {
                    @Override
                    public void onResult(ApiResult<List<SkillsCourse>> result) {
                        if (gen != dataGen) {
                            return;
                        }
                        coursesLoading = false;
                        if (result != null && result.unauthorized401) {
                            handleUnauthorizedIfNeeded(result);
                            return;
                        }
                        if (result != null && result.ok && result.data != null) {
                            myCourses = new ArrayList<>(result.data);
                            coursesLoaded = true;
                            coursesFromCache = result.fromCache;
                            coursesError = "";
                            maybeToastStaleFallback(result, batchSeq);
                        } else {
                            coursesError = errMsg(result);
                        }
                        if (canUpdateUi(gen, VIEW_HOME, -1) || canUpdateUi(gen, VIEW_MY_COURSES, -1)) {
                            renderCurrent(activeContainer);
                        }
                    }
                }
        );
    }

    private void loadAggregatedAttendance(boolean force) {
        if (aggAttLoading && !force) {
            return;
        }
        final int gen = dataGen;
        final int batchSeq = beginRefreshBatch(force);
        aggAttLoading = true;
        aggAttError = "";
        TdtuSkillsApiClient.getInstance(activity).getAggregatedAttendance(
                force,
                new TdtuM3eApiClient.Callback<ApiResult<List<SkillsAttendance>>>() {
                    @Override
                    public void onResult(ApiResult<List<SkillsAttendance>> result) {
                        if (gen != dataGen) {
                            return;
                        }
                        aggAttLoading = false;
                        if (result != null && result.unauthorized401) {
                            handleUnauthorizedIfNeeded(result);
                            return;
                        }
                        if (result != null && result.ok && result.data != null) {
                            aggregatedAttendance = new ArrayList<>(result.data);
                            aggAttLoaded = true;
                            aggAttFromCache = result.fromCache;
                            aggAttError = "";
                            maybeToastStaleFallback(result, batchSeq);
                        } else {
                            aggAttError = errMsg(result);
                        }
                        if (canUpdateUi(gen, VIEW_ATTENDANCE, -1)) {
                            renderCurrent(activeContainer);
                        }
                    }
                }
        );
    }

    private void loadCourseTab(int tab, boolean force) {
        if (selectedCourse == null || isBlank(selectedCourse.courseId)) {
            return;
        }
        String cid = selectedCourse.courseId;
        if (force && !inRefreshBatch) {
            refreshBatchSeq++;
        }
        boolean startedBatch = force && !inRefreshBatch;
        if (startedBatch) {
            inRefreshBatch = true;
        }
        try {
            switch (tab) {
                case TAB_ONLINE:
                    loadLessons(cid, force);
                    break;
                case TAB_RESULTS:
                    loadCourseResults(cid, force);
                    loadCourseSubmissions(cid, force);
                    break;
                case TAB_ATTENDANCE:
                    loadCourseAttendance(cid, force);
                    break;
                case TAB_REPORTS:
                    loadCourseSubmissions(cid, force);
                    loadSampleReports(cid, force);
                    break;
                case TAB_GROUP:
                    loadGroupRoster(cid, selectedCourse.groupId, force);
                    break;
                case TAB_INFO:
                    loadCourseDetailHeader(cid, force);
                    loadCourseRules(cid, force);
                    loadRefDocs(cid, force);
                    break;
                default:
                    break;
            }
        } finally {
            if (startedBatch) {
                inRefreshBatch = false;
            }
        }
    }

    private void loadCourseDetailHeader(final String courseId, boolean force) {
        if (isBlank(courseId)) {
            return;
        }
        if (!force && courseId.equals(detailCourseId) && (detailCourse != null || detailLoading)) {
            return;
        }
        final int gen = dataGen;
        final int batchSeq = beginRefreshBatch(force);
        detailCourseId = courseId;
        detailLoading = true;
        detailError = "";
        TdtuSkillsApiClient.getInstance(activity).getCourseDetail(
                courseId, force,
                new TdtuM3eApiClient.Callback<ApiResult<SkillsCourse>>() {
                    @Override
                    public void onResult(ApiResult<SkillsCourse> result) {
                        if (gen != dataGen || !courseId.equals(detailCourseId)) {
                            return;
                        }
                        detailLoading = false;
                        if (result != null && result.unauthorized401) {
                            handleUnauthorizedIfNeeded(result);
                            return;
                        }
                        if (result != null && result.ok && result.data != null) {
                            detailCourse = result.data;
                            detailFromCache = result.fromCache;
                            detailError = "";
                            maybeToastStaleFallback(result, batchSeq);
                        } else {
                            detailError = errMsg(result);
                        }
                        if (canUpdateUi(gen, VIEW_COURSE_DETAIL, -1)) {
                            renderCurrent(activeContainer);
                        }
                    }
                }
        );
    }

    private void loadCourseRules(final String courseId, boolean force) {
        if (isBlank(courseId)) {
            return;
        }
        if (!force && courseId.equals(rulesCourseId) && (!isBlank(rulesHtml) || rulesLoading)) {
            return;
        }
        final int gen = dataGen;
        final int batchSeq = beginRefreshBatch(force);
        rulesCourseId = courseId;
        rulesLoading = true;
        rulesError = "";
        TdtuSkillsApiClient.getInstance(activity).getCourseRules(
                courseId, force,
                new TdtuM3eApiClient.Callback<ApiResult<String>>() {
                    @Override
                    public void onResult(ApiResult<String> result) {
                        if (gen != dataGen || !courseId.equals(rulesCourseId)) {
                            return;
                        }
                        rulesLoading = false;
                        if (result != null && result.unauthorized401) {
                            handleUnauthorizedIfNeeded(result);
                            return;
                        }
                        if (result != null && result.ok && result.data != null) {
                            rulesHtml = result.data;
                            rulesFromCache = result.fromCache;
                            rulesError = "";
                            maybeToastStaleFallback(result, batchSeq);
                        } else {
                            rulesError = errMsg(result);
                        }
                        if (canUpdateUi(gen, VIEW_COURSE_DETAIL, -1) && selectedTab == TAB_INFO) {
                            renderCurrent(activeContainer);
                        }
                    }
                }
        );
    }

    private void loadCourseResults(final String courseId, boolean force) {
        if (isBlank(courseId)) {
            return;
        }
        if (!force && courseId.equals(resultsCourseId) && (resultsLoaded || resultsLoading)) {
            return;
        }
        final int gen = dataGen;
        final int batchSeq = beginRefreshBatch(force);
        resultsCourseId = courseId;
        resultsLoading = true;
        resultsError = "";
        TdtuSkillsApiClient.getInstance(activity).getCourseResults(
                courseId, force,
                new TdtuM3eApiClient.Callback<ApiResult<List<SkillsResult>>>() {
                    @Override
                    public void onResult(ApiResult<List<SkillsResult>> result) {
                        if (gen != dataGen || !courseId.equals(resultsCourseId)) {
                            return;
                        }
                        resultsLoading = false;
                        if (result != null && result.unauthorized401) {
                            handleUnauthorizedIfNeeded(result);
                            return;
                        }
                        if (result != null && result.ok) {
                            courseResult = (result.data != null && !result.data.isEmpty())
                                    ? result.data.get(0) : null;
                            resultsLoaded = true;
                            resultsFromCache = result.fromCache;
                            resultsError = "";
                            maybeToastStaleFallback(result, batchSeq);
                        } else {
                            resultsError = errMsg(result);
                        }
                        if (canUpdateUi(gen, VIEW_COURSE_DETAIL, -1) && selectedTab == TAB_RESULTS) {
                            renderCurrent(activeContainer);
                        }
                    }
                }
        );
    }

    private void loadCourseAttendance(final String courseId, boolean force) {
        if (isBlank(courseId)) {
            return;
        }
        if (!force && courseId.equals(courseAttCourseId) && (courseAttLoaded || courseAttLoading)) {
            return;
        }
        final int gen = dataGen;
        final int batchSeq = beginRefreshBatch(force);
        courseAttCourseId = courseId;
        courseAttLoading = true;
        courseAttError = "";
        TdtuSkillsApiClient.getInstance(activity).getCourseAttendance(
                courseId, force,
                new TdtuM3eApiClient.Callback<ApiResult<List<SkillsAttendance>>>() {
                    @Override
                    public void onResult(ApiResult<List<SkillsAttendance>> result) {
                        if (gen != dataGen || !courseId.equals(courseAttCourseId)) {
                            return;
                        }
                        courseAttLoading = false;
                        if (result != null && result.unauthorized401) {
                            handleUnauthorizedIfNeeded(result);
                            return;
                        }
                        if (result != null && result.ok && result.data != null) {
                            courseAttendance = new ArrayList<>(result.data);
                            courseAttLoaded = true;
                            courseAttFromCache = result.fromCache;
                            courseAttError = "";
                            maybeToastStaleFallback(result, batchSeq);
                        } else {
                            courseAttError = errMsg(result);
                        }
                        if (canUpdateUi(gen, VIEW_COURSE_DETAIL, -1) && selectedTab == TAB_ATTENDANCE) {
                            renderCurrent(activeContainer);
                        }
                    }
                }
        );
    }

    private void loadCourseSubmissions(final String courseId, boolean force) {
        if (isBlank(courseId)) {
            return;
        }
        if (!force && courseId.equals(submissionsCourseId) && (submissionsLoaded || submissionsLoading)) {
            return;
        }
        final int gen = dataGen;
        final int batchSeq = beginRefreshBatch(force);
        submissionsCourseId = courseId;
        submissionsLoading = true;
        submissionsError = "";
        TdtuSkillsApiClient.getInstance(activity).getCourseSubmissions(
                courseId, force,
                new TdtuM3eApiClient.Callback<ApiResult<List<SkillsSubmission>>>() {
                    @Override
                    public void onResult(ApiResult<List<SkillsSubmission>> result) {
                        if (gen != dataGen || !courseId.equals(submissionsCourseId)) {
                            return;
                        }
                        submissionsLoading = false;
                        if (result != null && result.unauthorized401) {
                            handleUnauthorizedIfNeeded(result);
                            return;
                        }
                        if (result != null && result.ok && result.data != null) {
                            submissions = new ArrayList<>(result.data);
                            submissionsLoaded = true;
                            submissionsFromCache = result.fromCache;
                            submissionsError = "";
                            maybeToastStaleFallback(result, batchSeq);
                        } else {
                            submissionsError = errMsg(result);
                        }
                        if (canUpdateUi(gen, VIEW_COURSE_DETAIL, -1)
                                && (selectedTab == TAB_REPORTS || selectedTab == TAB_RESULTS)) {
                            renderCurrent(activeContainer);
                        }
                    }
                }
        );
    }

    private void loadSampleReports(final String courseId, boolean force) {
        if (isBlank(courseId)) {
            return;
        }
        if (!force && courseId.equals(sampleReportsCourseId) && (sampleReportsLoaded || sampleReportsLoading)) {
            return;
        }
        final int gen = dataGen;
        final int batchSeq = beginRefreshBatch(force);
        sampleReportsCourseId = courseId;
        sampleReportsLoading = true;
        TdtuSkillsApiClient.getInstance(activity).getSampleReports(
                courseId, force,
                new TdtuM3eApiClient.Callback<ApiResult<List<SkillsDocument>>>() {
                    @Override
                    public void onResult(ApiResult<List<SkillsDocument>> result) {
                        if (gen != dataGen || !courseId.equals(sampleReportsCourseId)) {
                            return;
                        }
                        sampleReportsLoading = false;
                        if (result != null && result.ok && result.data != null) {
                            sampleReports = new ArrayList<>(result.data);
                            sampleReportsLoaded = true;
                            maybeToastStaleFallback(result, batchSeq);
                        }
                        if (canUpdateUi(gen, VIEW_COURSE_DETAIL, -1) && selectedTab == TAB_REPORTS) {
                            renderCurrent(activeContainer);
                        }
                    }
                }
        );
    }

    private void loadRefDocs(final String courseId, boolean force) {
        if (isBlank(courseId)) {
            return;
        }
        if (!force && courseId.equals(refDocsCourseId) && (refDocsLoaded || refDocsLoading)) {
            return;
        }
        final int gen = dataGen;
        final int batchSeq = beginRefreshBatch(force);
        refDocsCourseId = courseId;
        refDocsLoading = true;
        TdtuSkillsApiClient.getInstance(activity).getReferenceDocs(
                courseId, force,
                new TdtuM3eApiClient.Callback<ApiResult<List<SkillsDocument>>>() {
                    @Override
                    public void onResult(ApiResult<List<SkillsDocument>> result) {
                        if (gen != dataGen || !courseId.equals(refDocsCourseId)) {
                            return;
                        }
                        refDocsLoading = false;
                        if (result != null && result.ok && result.data != null) {
                            refDocs = new ArrayList<>(result.data);
                            refDocsLoaded = true;
                            maybeToastStaleFallback(result, batchSeq);
                        }
                        if (canUpdateUi(gen, VIEW_COURSE_DETAIL, -1) && selectedTab == TAB_INFO) {
                            renderCurrent(activeContainer);
                        }
                    }
                }
        );
    }

    private void loadGroupRoster(final String courseId, final String groupId, boolean force) {
        if (isBlank(courseId)) {
            return;
        }
        final String key = courseId + "|" + safeStr(groupId);
        if (!force && key.equals(groupRosterKey) && (groupLoaded || groupLoading)) {
            return;
        }
        final int gen = dataGen;
        final int batchSeq = beginRefreshBatch(force);
        groupRosterKey = key;
        groupLoading = true;
        groupError = "";
        TdtuSkillsApiClient.getInstance(activity).getGroupRoster(
                courseId, safeStr(groupId), force,
                new TdtuM3eApiClient.Callback<ApiResult<List<SkillsGroupMember>>>() {
                    @Override
                    public void onResult(ApiResult<List<SkillsGroupMember>> result) {
                        if (gen != dataGen || !key.equals(groupRosterKey)) {
                            return;
                        }
                        groupLoading = false;
                        if (result != null && result.unauthorized401) {
                            handleUnauthorizedIfNeeded(result);
                            return;
                        }
                        if (result != null && result.ok && result.data != null) {
                            groupMembers = new ArrayList<>(result.data);
                            groupLoaded = true;
                            groupFromCache = result.fromCache;
                            groupError = "";
                            maybeToastStaleFallback(result, batchSeq);
                        } else {
                            groupError = errMsg(result);
                        }
                        if (canUpdateUi(gen, VIEW_COURSE_DETAIL, -1) && selectedTab == TAB_GROUP) {
                            renderCurrent(activeContainer);
                        }
                    }
                }
        );
    }

    private void loadLessons(final String courseId, boolean force) {
        if (isBlank(courseId)) {
            return;
        }
        if (!force && courseId.equals(lessonsCourseId) && (lessonsLoaded || lessonsLoading)) {
            return;
        }
        final int gen = dataGen;
        final int batchSeq = beginRefreshBatch(force);
        lessonsCourseId = courseId;
        lessonsLoading = true;
        lessonsError = "";
        TdtuSkillsApiClient.getInstance(activity).getLessons(
                courseId, force,
                new TdtuM3eApiClient.Callback<ApiResult<List<SkillsLesson>>>() {
                    @Override
                    public void onResult(ApiResult<List<SkillsLesson>> result) {
                        if (gen != dataGen || !courseId.equals(lessonsCourseId)) {
                            return;
                        }
                        lessonsLoading = false;
                        if (result != null && result.unauthorized401) {
                            handleUnauthorizedIfNeeded(result);
                            return;
                        }
                        if (result != null && result.ok && result.data != null) {
                            lessons = new ArrayList<>(result.data);
                            lessonsLoaded = true;
                            lessonsFromCache = result.fromCache;
                            lessonsError = "";
                            maybeToastStaleFallback(result, batchSeq);
                        } else {
                            lessonsError = errMsg(result);
                        }
                        if (canUpdateUi(gen, VIEW_COURSE_DETAIL, -1) && selectedTab == TAB_ONLINE) {
                            renderCurrent(activeContainer);
                        }
                    }
                }
        );
    }

    private void loadUnits(final long lessonId, boolean force) {
        if (lessonId <= 0) {
            return;
        }
        if (!force && unitsLessonId == lessonId && (unitsLoaded || unitsLoading)) {
            return;
        }
        final int gen = dataGen;
        final int batchSeq = beginRefreshBatch(force);
        unitsLessonId = lessonId;
        unitsLoading = true;
        unitsError = "";
        TdtuSkillsApiClient.getInstance(activity).getUnits(
                lessonId, force,
                new TdtuM3eApiClient.Callback<ApiResult<List<SkillsUnit>>>() {
                    @Override
                    public void onResult(ApiResult<List<SkillsUnit>> result) {
                        if (gen != dataGen || unitsLessonId != lessonId) {
                            return;
                        }
                        unitsLoading = false;
                        if (result != null && result.unauthorized401) {
                            handleUnauthorizedIfNeeded(result);
                            return;
                        }
                        if (result != null && result.ok && result.data != null) {
                            units = new ArrayList<>(result.data);
                            unitsLoaded = true;
                            unitsFromCache = result.fromCache;
                            unitsError = "";
                            maybeToastStaleFallback(result, batchSeq);
                        } else {
                            unitsError = errMsg(result);
                        }
                        if (canUpdateUi(gen, VIEW_UNITS, -1)) {
                            renderCurrent(activeContainer);
                        }
                    }
                }
        );
    }

    private void loadLessonFiles(final long lessonId, boolean force) {
        if (lessonId <= 0) {
            return;
        }
        if (!force && lessonFilesLessonId == lessonId && (lessonFilesLoaded || lessonFilesLoading)) {
            return;
        }
        final int gen = dataGen;
        final int batchSeq = beginRefreshBatch(force);
        lessonFilesLessonId = lessonId;
        lessonFilesLoading = true;
        TdtuSkillsApiClient.getInstance(activity).getLessonFiles(
                lessonId, force,
                new TdtuM3eApiClient.Callback<ApiResult<List<SkillsDocument>>>() {
                    @Override
                    public void onResult(ApiResult<List<SkillsDocument>> result) {
                        if (gen != dataGen || lessonFilesLessonId != lessonId) {
                            return;
                        }
                        lessonFilesLoading = false;
                        if (result != null && result.ok && result.data != null) {
                            lessonFiles = new ArrayList<>(result.data);
                            lessonFilesLoaded = true;
                            maybeToastStaleFallback(result, batchSeq);
                        }
                        if (canUpdateUi(gen, VIEW_UNITS, -1)) {
                            renderCurrent(activeContainer);
                        }
                    }
                }
        );
    }

    // -------------------------------------------------------------------------
    // Reusable MD3EX UI Builders
    // -------------------------------------------------------------------------

    private LinearLayout buildMeasuredContentColumn(final boolean capWidth) {
        LinearLayout col = new LinearLayout(activity) {
            @Override
            protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
                if (capWidth) {
                    int maxW = M3eComponents.dp(activity, MAX_CONTENT_WIDTH_DP)
                            + getPaddingLeft() + getPaddingRight();
                    int size = MeasureSpec.getSize(widthMeasureSpec);
                    int wMode = MeasureSpec.getMode(widthMeasureSpec);
                    if (size > maxW && wMode != MeasureSpec.UNSPECIFIED) {
                        widthMeasureSpec = MeasureSpec.makeMeasureSpec(maxW, MeasureSpec.EXACTLY);
                    }
                }
                super.onMeasure(widthMeasureSpec, heightMeasureSpec);
            }
        };
        col.setOrientation(LinearLayout.VERTICAL);
        return col;
    }

    private LinearLayout buildSectionHeader(M3eIcons.Icon icon, String title, String badgeText) {
        LinearLayout row = M3eComponents.hRow(activity);
        if (icon != null) {
            ImageView iv = new ImageView(activity);
            iv.setImageDrawable(M3eIcons.get(activity, icon, 18f, scheme.primary));
            iv.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            row.addView(iv, M3eComponents.marginLp(
                    M3eComponents.dp(activity, 18), M3eComponents.dp(activity, 18),
                    0, 0, M3eComponents.dp(activity, 8), 0));
        }
        TextView tv = M3eTypography.text(activity, title, M3eTypography.Role.TITLE_MEDIUM, scheme.onSurface);
        tv.setTypeface(M3eTypography.typeface(800));
        row.addView(tv, new LinearLayout.LayoutParams(0, WRAP, 1f));
        if (!isBlank(badgeText)) {
            row.addView(M3eScreenKit.buildSmallPill(
                    activity, null, badgeText,
                    scheme.secondaryContainer, scheme.onSecondaryContainer, false));
        }
        return row;
    }

    private View buildHtmlSectionCard(
            M3eIcons.Icon icon, String title, String html, int bgColor, int accentColor
    ) {
        LinearLayout card = M3eComponents.col(activity);
        int pad = M3eComponents.dp(activity, 16);
        card.setPadding(pad, pad, pad, pad);
        card.setBackground(M3eShapes.roundedRectWithStroke(
                activity, bgColor, 24f,
                M3eColorScheme.withAlpha(scheme.outlineVariant, 90), 0.75f));

        LinearLayout header = M3eComponents.hRow(activity);
        ImageView iv = new ImageView(activity);
        iv.setImageDrawable(M3eIcons.get(activity, icon, 18f, accentColor));
        iv.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        header.addView(iv, M3eComponents.marginLp(
                M3eComponents.dp(activity, 18), M3eComponents.dp(activity, 18),
                0, 0, M3eComponents.dp(activity, 8), 0));
        TextView tv = M3eTypography.text(activity, title, M3eTypography.Role.TITLE_SMALL, accentColor);
        tv.setTypeface(M3eTypography.typeface(800));
        header.addView(tv, M3eComponents.wrapWrap());
        card.addView(header, M3eComponents.matchWrap());

        card.addView(buildSafeHtmlTextView(html, M3eTypography.Role.BODY_MEDIUM, scheme.primary, bgColor),
                M3eComponents.marginLp(MATCH, WRAP, 0, M3eComponents.dp(activity, 10), 0, 0));
        return card;
    }

    private View buildDocumentList(List<SkillsDocument> docs) {
        M3eComponents.SegmentedListContainer list = new M3eComponents.SegmentedListContainer(activity, scheme);
        for (int i = 0; i < docs.size(); i++) {
            final SkillsDocument doc = docs.get(i);
            final String resolvedUrl = resolveSkillsUrl(doc.fileUrl);
            final boolean hasUrl = M3eScreenKit.isSafeHttpUrl(resolvedUrl);

            LinearLayout row = M3eComponents.hRow(activity);
            int padH = M3eComponents.dp(activity, 14);
            int padV = M3eComponents.dp(activity, 12);
            row.setPadding(padH, padV, padH, padV);

            M3eShapes.ExpressiveShapeView badge = new M3eShapes.ExpressiveShapeView(
                    activity, M3eShapes.ShapeType.ARCH, scheme.secondaryContainer);
            badge.setIcon(M3eIcons.get(activity, M3eIcons.Icon.DOCUMENT, 17f, scheme.onSecondaryContainer), 0.50f);
            row.addView(badge, M3eComponents.marginLp(
                    M3eComponents.dp(activity, 38), M3eComponents.dp(activity, 38),
                    0, 0, M3eComponents.dp(activity, 12), 0));

            LinearLayout col = M3eComponents.col(activity);
            String titleStr = !isBlank(doc.name) ? doc.name : safeStr(doc.fileName);
            TextView tv = M3eTypography.text(
                    activity, titleStr, M3eTypography.Role.TITLE_SMALL, scheme.onSurface);
            tv.setMaxLines(2);
            col.addView(tv, M3eComponents.matchWrap());
            if (!isBlank(doc.fileName) && !doc.fileName.equals(titleStr)) {
                TextView sub = M3eTypography.text(
                        activity, doc.fileName, M3eTypography.Role.BODY_SMALL, scheme.onSurfaceVariant);
                sub.setMaxLines(1);
                sub.setEllipsize(TextUtils.TruncateAt.END);
                col.addView(sub, M3eComponents.marginLp(
                        MATCH, WRAP, 0, M3eComponents.dp(activity, 2), 0, 0));
            }
            row.addView(col, new LinearLayout.LayoutParams(0, WRAP, 1f));

            if (hasUrl) {
                ImageView ext = new ImageView(activity);
                ext.setImageDrawable(M3eIcons.get(activity, M3eIcons.Icon.EXTERNAL, 18f, scheme.primary));
                ext.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
                row.addView(ext, M3eComponents.marginLp(
                        M3eComponents.dp(activity, 18), M3eComponents.dp(activity, 18),
                        M3eComponents.dp(activity, 8), 0, 0, 0));
            }
            list.addRow(row, hasUrl ? v -> openDocumentUrl(resolvedUrl) : null);
        }
        return list;
    }

    private View buildThumbnailView(
            String rawUrl,
            int sizeDp,
            float radiusDp,
            M3eShapes.ShapeType fallbackShape,
            int fallbackBg,
            int fallbackFg,
            M3eIcons.Icon fallbackIcon
    ) {
        int px = M3eComponents.dp(activity, sizeDp);
        FrameLayout frame = new FrameLayout(activity);
        frame.setLayoutParams(new ViewGroup.LayoutParams(px, px));
        M3eShapes.clipToRoundedRect(frame, radiusDp);

        M3eShapes.ExpressiveShapeView fallback = new M3eShapes.ExpressiveShapeView(
                activity, fallbackShape, fallbackBg);
        fallback.setIcon(M3eIcons.get(activity, fallbackIcon, sizeDp * 0.36f, fallbackFg), 0.48f);
        frame.addView(fallback, new FrameLayout.LayoutParams(px, px));

        String url = resolveSkillsUrl(rawUrl);
        if (M3eImageLoader.isSafeImageUrl(url)) {
            ImageView iv = new ImageView(activity);
            iv.setScaleType(ImageView.ScaleType.CENTER_CROP);
            M3eImageLoader.getInstance(activity).loadInto(iv, url, px * 2, px * 2, Color.TRANSPARENT);
            frame.addView(iv, new FrameLayout.LayoutParams(px, px));
        }
        return frame;
    }

    private FrameLayout buildTransparentIconButton(
            M3eIcons.Icon icon, String contentDesc, int tint, View.OnClickListener onClick
    ) {
        FrameLayout fl = new FrameLayout(activity);
        fl.setClickable(true);
        fl.setFocusable(true);
        if (!isBlank(contentDesc)) {
            fl.setContentDescription(contentDesc);
        }
        fl.setBackground(new RippleDrawable(
                ColorStateList.valueOf(M3eColorScheme.withAlpha(scheme.onSurface, 26)),
                null,
                M3eShapes.pill(Color.WHITE)
        ));
        applyButtonAccessibility(fl);
        ImageView iv = new ImageView(activity);
        iv.setImageDrawable(M3eIcons.get(activity, icon, 21f, tint));
        iv.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                M3eComponents.dp(activity, 21), M3eComponents.dp(activity, 21), Gravity.CENTER);
        fl.addView(iv, lp);
        M3eMotion.attachSpringPress(fl, 0.90f);
        fl.setOnClickListener(onClick);
        return fl;
    }

    private FrameLayout buildTonalIconButton(
            M3eIcons.Icon icon, String contentDesc, int bg, int tint, View.OnClickListener onClick
    ) {
        FrameLayout fl = new FrameLayout(activity);
        fl.setClickable(true);
        fl.setFocusable(true);
        if (!isBlank(contentDesc)) {
            fl.setContentDescription(contentDesc);
        }
        fl.setBackground(new RippleDrawable(
                ColorStateList.valueOf(M3eColorScheme.withAlpha(tint, 34)),
                M3eShapes.pill(bg),
                M3eShapes.pill(Color.WHITE)
        ));
        applyButtonAccessibility(fl);
        ImageView iv = new ImageView(activity);
        iv.setImageDrawable(M3eIcons.get(activity, icon, 20f, tint));
        iv.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                M3eComponents.dp(activity, 20), M3eComponents.dp(activity, 20), Gravity.CENTER);
        fl.addView(iv, lp);
        M3eMotion.attachSpringPress(fl, 0.90f);
        fl.setOnClickListener(onClick);
        return fl;
    }

    private View buildStatusPill(String rawStatus) {
        int tone = classifyStatusTone(rawStatus);
        int bg;
        int fg;
        M3eIcons.Icon icon = null;
        if (tone > 0) {
            bg = positiveBg();
            fg = positiveFg();
            icon = M3eIcons.Icon.CHECK;
        } else if (tone < 0) {
            bg = scheme.errorContainer;
            fg = scheme.onErrorContainer;
            icon = M3eIcons.Icon.ERROR;
        } else {
            bg = scheme.secondaryContainer;
            fg = scheme.onSecondaryContainer;
        }
        return M3eScreenKit.buildSmallPill(activity, icon, safeStr(rawStatus), bg, fg, false);
    }

    private View buildWrappingPill(
            M3eIcons.Icon icon,
            String text,
            int fill,
            int fg,
            boolean tabular
    ) {
        LinearLayout p = M3eComponents.hRow(activity);
        p.setPadding(
                M3eComponents.dp(activity, 9), M3eComponents.dp(activity, 4),
                M3eComponents.dp(activity, 10), M3eComponents.dp(activity, 4)
        );
        p.setBackground(M3eShapes.roundedRect(activity, fill, 12f));
        if (icon != null) {
            ImageView iv = new ImageView(activity);
            iv.setImageDrawable(M3eIcons.get(activity, icon, 13f, fg));
            iv.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            p.addView(iv, M3eComponents.marginLp(
                    M3eComponents.dp(activity, 13), M3eComponents.dp(activity, 13),
                    0, 0, M3eComponents.dp(activity, 4), 0));
        }
        TextView tv = tabular
                ? M3eTypography.tabularText(activity, text, M3eTypography.Role.LABEL_SMALL, fg)
                : M3eTypography.text(activity, text, M3eTypography.Role.LABEL_SMALL, fg);
        tv.setMaxLines(2);
        tv.setEllipsize(TextUtils.TruncateAt.END);
        p.addView(tv, M3eComponents.wrapWrap());
        return p;
    }

    private TextView buildSafeHtmlTextView(String rawHtml, M3eTypography.Role role) {
        return buildSafeHtmlTextView(rawHtml, role, scheme.primary, scheme.surfaceContainer);
    }

    private TextView buildSafeHtmlTextView(String rawHtml, M3eTypography.Role role, final int linkColor) {
        return buildSafeHtmlTextView(rawHtml, role, linkColor, scheme.surfaceContainer);
    }

    private TextView buildSafeHtmlTextView(
            String rawHtml,
            M3eTypography.Role role,
            final int linkColor,
            final int surfaceBg
    ) {
        String safe = sanitizeSkillsHtml(rawHtml);
        Spanned spanned = parseHtmlCompat(safe);
        SpannableStringBuilder ssb = new SpannableStringBuilder(spanned);

        // Strip inline highlight backgrounds that break readability on dark/tinted cards.
        BackgroundColorSpan[] bgSpans = ssb.getSpans(0, ssb.length(), BackgroundColorSpan.class);
        for (BackgroundColorSpan bgSpan : bgSpans) {
            ssb.removeSpan(bgSpan);
        }

        // Convert links first and track their ranges so link contrast always wins.
        List<int[]> linkRanges = new ArrayList<>();
        URLSpan[] spans = ssb.getSpans(0, ssb.length(), URLSpan.class);
        for (URLSpan span : spans) {
            final String url = resolveSkillsUrl(span.getURL());
            int start = ssb.getSpanStart(span);
            int end = ssb.getSpanEnd(span);
            int flags = ssb.getSpanFlags(span);
            ssb.removeSpan(span);
            ForegroundColorSpan[] fgs = ssb.getSpans(start, end, ForegroundColorSpan.class);
            for (ForegroundColorSpan fgSpan : fgs) {
                ssb.removeSpan(fgSpan);
            }
            if (M3eScreenKit.isSafeHttpUrl(url)) {
                linkRanges.add(new int[]{start, end});
                ssb.setSpan(new ClickableSpan() {
                    @Override
                    public void onClick(View widget) {
                        openPortal(TdtuM3eStrings.get("skills_title"), url);
                    }

                    @Override
                    public void updateDrawState(TextPaint ds) {
                        super.updateDrawState(ds);
                        ds.setColor(linkColor);
                        ds.setUnderlineText(true);
                    }
                }, start, end, flags);
            }
        }

        // Remap unreadable inline HTML foreground colors (black on dark, white on light, harsh red/blue).
        ForegroundColorSpan[] remainingFgs = ssb.getSpans(0, ssb.length(), ForegroundColorSpan.class);
        for (ForegroundColorSpan fgSpan : remainingFgs) {
            int start = ssb.getSpanStart(fgSpan);
            int end = ssb.getSpanEnd(fgSpan);
            int flags = ssb.getSpanFlags(fgSpan);
            boolean insideLink = false;
            for (int i = 0; i < linkRanges.size(); i++) {
                int[] r = linkRanges.get(i);
                if (start < r[1] && end > r[0]) {
                    insideLink = true;
                    break;
                }
            }
            if (insideLink) {
                ssb.removeSpan(fgSpan);
                continue;
            }
            int mapped = TdtuSkillsModels.remapHtmlColorForSurface(
                    fgSpan.getForegroundColor(), surfaceBg, scheme.isDark,
                    scheme.primary, positiveFg(), warningInk());
            ssb.removeSpan(fgSpan);
            if (mapped != 0) {
                ssb.setSpan(new ForegroundColorSpan(mapped), start, end, flags);
            }
        }

        // Trim trailing blank newlines produced by Html.fromHtml block elements
        while (ssb.length() > 0 && Character.isWhitespace(ssb.charAt(ssb.length() - 1))) {
            ssb.delete(ssb.length() - 1, ssb.length());
        }
        TextView tv = M3eTypography.text(activity, "", role, scheme.onSurface);
        tv.setText(ssb);
        tv.setMovementMethod(LinkMovementMethod.getInstance());
        tv.setLinkTextColor(linkColor);
        return tv;
    }

    // -------------------------------------------------------------------------
    // Safe HTML / URL / Color / String helpers
    // -------------------------------------------------------------------------

    private static String sanitizeSkillsHtml(String rawHtml) {
        if (isBlank(rawHtml)) {
            return "";
        }
        String resolved = SKILLS_SCHEME_REL_PATTERN.matcher(rawHtml).replaceAll("$1=$2https:$3$2");
        resolved = SKILLS_REL_ATTR_PATTERN.matcher(resolved)
                .replaceAll("$1=$2" + TdtuSkillsModels.SKILLS_BASE_URL + "$3$2");
        return M3eScreenKit.sanitizeArticleHtml(resolved);
    }

    private static String resolveSkillsUrl(String rawUrl) {
        if (isBlank(rawUrl)) {
            return "";
        }
        String u = rawUrl.trim();
        if (u.startsWith("//")) {
            return "https:" + u;
        }
        if (u.startsWith("/")) {
            return TdtuSkillsModels.SKILLS_BASE_URL + u;
        }
        return u;
    }

    private static String stripHtmlPreview(String rawHtml) {
        if (isBlank(rawHtml)) {
            return "";
        }
        String text = parseHtmlCompat(sanitizeSkillsHtml(rawHtml)).toString();
        return text.replace('\u00A0', ' ').replaceAll("\\s+", " ").trim();
    }

    private static Spanned parseHtmlCompat(String html) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            return Api24Html.fromHtml(html);
        }
        return Html.fromHtml(html);
    }

    @TargetApi(Build.VERSION_CODES.N)
    private static final class Api24Html {
        static Spanned fromHtml(String html) {
            return Html.fromHtml(html, Html.FROM_HTML_MODE_COMPACT);
        }
    }

    private void applyOpaqueTopScrim(View scrim) {
        if (scrim == null) {
            return;
        }
        int solid = scheme.background | 0xFF000000;
        int clear = M3eColorScheme.withAlpha(scheme.background, 0);
        GradientDrawable grad = new GradientDrawable(
                GradientDrawable.Orientation.TOP_BOTTOM,
                new int[]{solid, solid, M3eColorScheme.withAlpha(scheme.background, 220), clear}
        );
        scrim.setBackground(grad);
    }

    private void openDocumentUrl(String rawUrl) {
        String resolved = resolveSkillsUrl(rawUrl);
        if (!M3eScreenKit.isSafeHttpUrl(resolved)) {
            return;
        }
        M3eScreenKit.openHttpUrl(activity, resolved);
    }

    private void openPortal(String title, String url) {
        String resolved = resolveSkillsUrl(url);
        if (!M3eScreenKit.isSafeHttpUrl(resolved)) {
            return;
        }
        if (host != null && M3eScreenKit.isAllowedTdtuPortalUrl(resolved)) {
            host.openPortalWeb(title, resolved);
        } else {
            M3eScreenKit.openHttpUrl(activity, resolved);
        }
    }

    private static boolean isRawBooleanOrNullStatus(String status) {
        if (isBlank(status)) {
            return true;
        }
        String s = status.trim().toLowerCase(Locale.ROOT);
        return "false".equals(s) || "true".equals(s) || "null".equals(s);
    }

    private static String formatSkillsDate(String raw) {
        return TdtuSkillsModels.formatDisplayDate(raw);
    }

    private static String stripLeadingStudentId(String name, String studentId) {
        if (isBlank(name)) {
            return "";
        }
        String s = name.trim();
        if (!isBlank(studentId)) {
            String id = studentId.trim();
            if (s.length() > id.length()
                    && s.substring(0, id.length()).equalsIgnoreCase(id)) {
                int i = id.length();
                while (i < s.length()) {
                    char c = s.charAt(i);
                    if (c == ' ' || c == '\t' || c == '-' || c == '\u2013'
                            || c == '\u2014' || c == ':' || c == '|' || c == '\u00B7') {
                        i++;
                    } else {
                        break;
                    }
                }
                String rest = s.substring(i).trim();
                if (!rest.isEmpty()) {
                    return rest;
                }
            }
        }
        java.util.regex.Matcher m = LEADING_STUDENT_ID_PREFIX.matcher(s);
        if (m.find()) {
            String rest = s.substring(m.end()).trim();
            if (!rest.isEmpty()) {
                return rest;
            }
        }
        return s;
    }

    private int classifyStatusTone(String status) {
        if (isRawBooleanOrNullStatus(status)) {
            return 0;
        }
        String s = status.trim().toLowerCase(Locale.ROOT);
        if (s.contains("ch\u01b0a") || s.contains("kh\u00f4ng") || s.contains("v\u1eafng")
                || s.contains("absent") || s.contains("fail") || s.contains("not pass")
                || s.contains("miss") || s.contains("incomplete") || s.contains("r\u1edbt")) {
            return -1;
        }
        if (s.contains("\u0111\u1ea1t") || s.contains("c\u00f3 m\u1eb7t") || s.contains("ho\u00e0n th\u00e0nh")
                || s.contains("pass") || s.contains("present") || s.contains("done")
                || s.contains("complete") || s.equals("ok")) {
            return 1;
        }
        return 0;
    }

    private int positiveBg() {
        return scheme.isDark ? 0xFF123C2C : 0xFFD0F0DF;
    }

    private int positiveFg() {
        return scheme.isDark ? 0xFF9DE6C0 : 0xFF0A3D28;
    }

    private int warningInk() {
        return scheme.isDark ? 0xFFFF8A80 : 0xFFB3261E;
    }

    private int cautionBg() {
        return scheme.isDark ? 0xFF3A280A : 0xFFFFF0D4;
    }

    private int cautionFg() {
        return scheme.isDark ? 0xFFFFD699 : 0xFF6B4200;
    }

    private int mutedErrorBg() {
        return scheme.isDark ? 0xFF2C1619 : 0xFFFDECEE;
    }

    private int mutedErrorFg() {
        return scheme.isDark ? 0xFFFFB4AB : 0xFF8C1D18;
    }

    private int mutedErrorStroke() {
        return scheme.isDark ? 0xFF6E2F34 : 0xFFE5B4B0;
    }

    private static String computeInitials(String name, String fallbackId) {
        String cleaned = stripLeadingStudentId(name, fallbackId);
        if (!isBlank(cleaned)) {
            String[] parts = cleaned.trim().split("\\s+");
            if (parts.length >= 2) {
                return (parts[0].substring(0, 1) + parts[parts.length - 1].substring(0, 1))
                        .toUpperCase(Locale.ROOT);
            }
            if (parts.length == 1 && !parts[0].isEmpty()) {
                return parts[0].substring(0, Math.min(2, parts[0].length())).toUpperCase(Locale.ROOT);
            }
        }
        if (!isBlank(fallbackId)) {
            String id = fallbackId.trim();
            return id.substring(Math.max(0, id.length() - 2)).toUpperCase(Locale.ROOT);
        }
        return "SV";
    }

    private static String formatGroupLabel(String groupId) {
        if (isBlank(groupId)) {
            return "";
        }
        return formatWithFallback("skills_group_fmt", "G" + groupId, groupId);
    }

    private static String formatWithFallback(String key, String fallback, Object... args) {
        String formatted = TdtuM3eStrings.format(key, args);
        return !isBlank(formatted) ? formatted : fallback;
    }

    private static String errMsg(ApiResult<?> result) {
        if (result != null && !isBlank(result.errorMessage)) {
            return result.errorMessage;
        }
        return TdtuM3eStrings.get("error_generic");
    }

    private static String joinNonEmpty(String sep, String... parts) {
        StringBuilder sb = new StringBuilder();
        if (parts != null) {
            for (String p : parts) {
                if (!isBlank(p)) {
                    if (sb.length() > 0) {
                        sb.append(sep);
                    }
                    sb.append(p.trim());
                }
            }
        }
        return sb.toString();
    }

    private static String safeStr(String s) {
        return s != null ? s.trim() : "";
    }

    private static String safeLower(String s) {
        return s != null ? s.toLowerCase(Locale.ROOT) : "";
    }

    private static boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
    }

    private static void applyButtonAccessibility(View view) {
        view.setAccessibilityDelegate(new View.AccessibilityDelegate() {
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
    }
}
