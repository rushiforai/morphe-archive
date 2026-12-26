package me.toidicakhia.extension.tdtu.m3e.screens;

import java.util.concurrent.CountDownLatch;
import java.util.HashSet;
import java.util.Set;
import java.util.Collections;
import java.util.Locale;
import android.app.Activity;
import android.graphics.Bitmap;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.ViewGroup;
import android.webkit.WebView;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;

import me.toidicakhia.extension.tdtu.m3e.M3eColorScheme;
import me.toidicakhia.extension.tdtu.m3e.M3eComponents;
import me.toidicakhia.extension.tdtu.m3e.M3eMotion;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eApiClient;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eModels.AccountTxItem;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eModels.ApiResult;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eModels.DecisionData;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eModels.DrlBundle;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eModels.DrlTermData;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eModels.FamilyData;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eModels.HandbookSection;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eModels.PaymentBatchItem;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eModels.PaymentReceiptItem;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eModels.QrPayload;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eModels.RegulationItem;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eModels.StudentProfileData;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eModels.TermData;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eModels.TuitionDetailItem;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eModels.TuitionSummaryData;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eModels.UnbilledCourseItem;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eSession;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eStrings;

/**
 * Material 3 Expressive Campus Hub and all secondary utility sub-screens:
 * Digital Student ID Wallet Pass (protected pure #FFFFFF physical pass card),
 * Tuition & Account Ledger, DRL Training Score, Full Student Profile, Elearning Skills LMS,
 * Student Handbook, Regulations, and themed in-app Portal WebView.
 */
@SuppressWarnings("deprecation")
public final class M3eCampusScreen implements M3eScreen {
    final M3eCampusHub hubView = new M3eCampusHub(this);

    final M3eCampusStudentId studentIdView = new M3eCampusStudentId(this);

    final M3eCampusTuition tuitionView = new M3eCampusTuition(this);

    final M3eCampusProfile profileView = new M3eCampusProfile(this);

    final M3eCampusHandbook handbookView = new M3eCampusHandbook(this);

    final M3eCampusPortal portalView = new M3eCampusPortal(this);

    final M3eCampusUi uiBuilders = new M3eCampusUi(this);

    public static final int MODE_HUB = 0;
    public static final int MODE_ID_PASS = 1;
    public static final int MODE_TUITION = 2;
    public static final int MODE_DRL = 3;
    public static final int MODE_PROFILE = 4;
    public static final int MODE_WEBVIEW = 5;
    public static final int MODE_MOODLE = 6;
    public static final int MODE_HANDBOOK = 7;
    public static final int MODE_REGULATIONS = 8;

    static final int QR_TTL_SECONDS = 60;
    static final int PASS_BG = 0xFFFFFFFF;
    static final int PASS_MUTED = 0xFF4B5563;
    static final int PASS_ACCENT = 0xFF0B57D0;

    static final String URL_SYLLABUS = "https://decuongmonhoc.tdtu.edu.vn";
    static final String URL_TOUR_360 = "https://360.tdtu.edu.vn/main";
    static final String URL_DISCOVERY = "https://discovery.tdtu.edu.vn/";

    public interface SubScreenChromeListener {
        void onFullScreenChanged(boolean fullScreen);
    }

    public interface AccountActionCallback {
        /** {@code logoutSent} opens once the server logout request has finished. */
        void onSignedOut(CountDownLatch logoutSent);
    }

    final Activity activity;
    final HostActions hostActions;
    final Handler mainHandler = new Handler(Looper.getMainLooper());
    private SubScreenChromeListener chromeListener;
    AccountActionCallback accountCallback;

    M3eColorScheme scheme;
    int topInsetPx = 0;
    int bottomClearancePx = 0;
    int rawBottomInsetPx = 0;

    private FrameLayout root;
    ScrollView hubScroll;
    LinearLayout hubContent;
    FrameLayout subContainer;
    WebView portalWebView;
    LinearLayout webTopBar;
    ImageView webBackBtn;
    TextView webTitleTv;
    ImageView webExtBtn;
    M3eComponents.WavyProgressView webProgress;

    int mode = MODE_HUB;
    int previousMode = MODE_HUB;

    // Lifecycle & generation guards
    int dataGeneration = 0;
    private int profileGen = 0;
    int tuitionGen = 0;
    int drlGen = 0;
    int qrGen = 0;
    int handbookGen = 0;
    int regulationsGen = 0;
    private boolean hubRenderPosted = false;
    private boolean tuitionRenderPosted = false;
    boolean lastCompactLandscape = false;
    private Runnable pendingOrientationRunnable;

    // Shared data
    StudentProfileData profile;
    Bitmap avatarBitmap;
    boolean loadingProfile = false;

    // ID Pass state
    int idPassCodeMode = 0; // 0 = Barcode, 1 = Dynamic QR
    QrPayload qrPayload;
    boolean qrLoading = false;
    String qrError = "";
    int qrCountdownSec = 0;
    long qrGeneratedAtMs = 0L;
    TextView qrCountdownView;
    boolean brightnessBoosted = false;
    Float savedBrightness = null;
    Runnable qrTickRunnable;

    // Tuition state
    List<TermData> tuitionTerms = new ArrayList<>();
    TermData selectedTuitionTerm;
    int tuitionTab = 0; // 0 = Học phí, 1 = Thanh toán, 2 = Biến động TK
    TuitionSummaryData tuitionSummary;
    List<TuitionDetailItem> tuitionDetails = new ArrayList<>();
    List<UnbilledCourseItem> tuitionUnbilled = new ArrayList<>();
    List<PaymentReceiptItem> tuitionReceipts = new ArrayList<>();
    String tuitionPaymentGuideHtml = "";
    List<PaymentBatchItem> tuitionPaymentBatches = new ArrayList<>();
    List<AccountTxItem> accountLedger = new ArrayList<>();
    boolean loadingTuition = false;
    String tuitionError = "";
    String ledgerError = "";
    String tuitionStaleError = "";
    String ledgerStaleError = "";
    final M3eTuitionRenderer tuitionRenderer = new M3eTuitionRenderer();
    String profileError = "";
    int lastSubScrollMode = -1;
    int savedSubScrollY = 0;

    // DRL state
    List<DrlTermData> drlTerms = new ArrayList<>();
    DrlTermData selectedDrlTerm;
    DrlBundle drlBundle;
    boolean loadingDrl = false;
    String drlError = "";
    String drlStaleError = "";
    final M3eDrlRenderer drlRenderer = new M3eDrlRenderer();

    // Profile sub-screen tab: 0=Học vụ, 1=Cá nhân, 2=Gia đình, 3=Quyết định
    int profileTab = 0;
    List<FamilyData> familyList = new ArrayList<>();
    List<DecisionData> decisionList = new ArrayList<>();

    // Elearning Skills LMS / Handbook / Regulations
    private M3eSkillsRenderer skillsRenderer;
    private M3eColorScheme skillsSyncedScheme;

    List<HandbookSection> handbookSections = new ArrayList<>();
    WebView handbookWebView;
    String activeHandbookAnchor = "";
    String handbookRenderedSignature = "";
    boolean loadingHandbook = false;
    String handbookError = "";

    List<RegulationItem> regulations = new ArrayList<>();
    boolean loadingRegulations = false;
    String regulationsError = "";

    // WebView
    String webTitle = "";
    String webUrl = "";

    public M3eCampusScreen(Activity activity, M3eColorScheme scheme, HostActions hostActions) {
        this.activity = activity;
        this.scheme = scheme;
        this.hostActions = hostActions;
    }

    @Override
    public View buildView() {
        if (root != null) {
            return root;
        }
        root = new FrameLayout(activity);
        root.setBackgroundColor(scheme.background);
        root.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
            @Override
            public void onViewAttachedToWindow(View v) {
                if (mode == MODE_ID_PASS && brightnessBoosted) {
                    studentIdView.applyWindowBrightness(1.0f);
                }
                if (mode == MODE_ID_PASS && idPassCodeMode == 1) {
                    studentIdView.syncOrRefreshDynamicQr();
                }
                if (mode == MODE_WEBVIEW) {
                    if (portalWebView != null) {
                        try {
                            portalWebView.onResume();
                        } catch (Throwable ignored) {
                        }
                    } else {
                        portalView.renderWebViewSubScreen();
                    }
                } else if (mode == MODE_HANDBOOK) {
                    if (handbookWebView != null) {
                        try {
                            handbookWebView.onResume();
                        } catch (Throwable ignored) {
                        }
                    } else {
                        handbookView.renderHandbook();
                    }
                }
            }

            @Override
            public void onViewDetachedFromWindow(View v) {
                if (pendingOrientationRunnable != null && root != null) {
                    root.removeCallbacks(pendingOrientationRunnable);
                    pendingOrientationRunnable = null;
                }
                studentIdView.stopQrTimer();
                drlRenderer.cancelHeroAnimator();
                studentIdView.restoreWindowBrightness();
                if (skillsRenderer != null) {
                    skillsRenderer.cleanup();
                }
                portalView.destroyWebView();
            }
        });

        lastCompactLandscape = M3eComponents.isCompactLandscape(activity);
        View.OnLayoutChangeListener orientationListener = new View.OnLayoutChangeListener() {
            @Override
            public void onLayoutChange(
                    View v, int left, int top, int right, int bottom,
                    int oldLeft, int oldTop, int oldRight, int oldBottom
            ) {
                boolean nextLand = M3eComponents.isCompactLandscape(activity);
                if (nextLand != lastCompactLandscape) {
                    lastCompactLandscape = nextLand;
                    if (pendingOrientationRunnable != null && root != null) {
                        root.removeCallbacks(pendingOrientationRunnable);
                    }
                    pendingOrientationRunnable = new Runnable() {
                        @Override
                        public void run() {
                            pendingOrientationRunnable = null;
                            if (root == null) {
                                return;
                            }
                            applyHubPadding();
                            if (mode == MODE_HUB) {
                                hubView.renderHub();
                            } else if (mode == MODE_MOODLE && subContainer != null) {
                                ensureSkillsRenderer().onOrientationChanged(subContainer);
                            } else if (mode != MODE_WEBVIEW && mode != MODE_HANDBOOK) {
                                renderActiveSubScreen();
                            }
                        }
                    };
                    if (root != null) {
                        root.post(pendingOrientationRunnable);
                    }
                }
            }
        };

        hubScroll = new ScrollView(activity);
        hubScroll.setVerticalScrollBarEnabled(false);
        hubScroll.setClipToPadding(false);
        hubContent = M3eComponents.col(activity);
        hubContent.addOnLayoutChangeListener(orientationListener);
        hubScroll.addView(hubContent, new ScrollView.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        root.addView(hubScroll, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        subContainer = new FrameLayout(activity);
        subContainer.setVisibility(View.GONE);
        subContainer.addOnLayoutChangeListener(orientationListener);
        root.addView(subContainer, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        hubView.renderHub();
        if (TdtuM3eSession.isLoggedIn()) {
            preloadHubData(false);
        }
        return root;
    }

    @Override
    public void onThemeChanged(M3eColorScheme newScheme) {
        if (newScheme == null) {
            return;
        }
        this.scheme = newScheme;
        if (root == null) {
            return;
        }
        root.setBackgroundColor(scheme.background);
        applyHubPadding();
        hubView.renderHub();
        if (mode == MODE_MOODLE && subContainer != null && skillsRenderer != null) {
            skillsSyncedScheme = scheme;
            skillsRenderer.onThemeChanged(newScheme, subContainer);
        } else if (mode != MODE_HUB && mode != MODE_WEBVIEW) {
            renderActiveSubScreen();
        } else if (mode == MODE_WEBVIEW) {
            portalView.updateWebViewChromeTheme();
        }
    }

    @Override
    public void onDataUpdated() {
        if (TdtuM3eSession.isLoggedIn()) {
            preloadHubData(true);
            if (mode == MODE_TUITION) {
                tuitionView.loadTuitionData(true);
            } else if (mode == MODE_DRL) {
                profileView.loadDrlData(true);
            } else if (mode == MODE_PROFILE) {
                profileView.loadFullProfileData(true);
            } else if (mode == MODE_HANDBOOK) {
                handbookView.loadHandbook(true);
            } else if (mode == MODE_REGULATIONS) {
                handbookView.loadRegulations(true);
            } else if (mode == MODE_ID_PASS && idPassCodeMode == 1) {
                studentIdView.loadDynamicQr();
            } else if (mode == MODE_MOODLE && skillsRenderer != null) {
                skillsRenderer.refreshCurrent();
            }
            if (root != null) {
                hubView.renderHub();
                if (mode != MODE_HUB && mode != MODE_WEBVIEW && mode != MODE_MOODLE
                        && !(mode == MODE_HANDBOOK && handbookWebView != null)) {
                    renderActiveSubScreen();
                }
            }
        } else {
            resetForAccountChange();
        }
    }

    @Override
    public void resetForAccountChange() {
        dataGeneration++;
        profileGen++;
        tuitionGen++;
        drlGen++;
        qrGen++;
        handbookGen++;
        regulationsGen++;

        studentIdView.stopQrTimer();
        studentIdView.restoreWindowBrightness();
        portalView.destroyWebView();

        profile = null;
        avatarBitmap = null;
        loadingProfile = false;

        idPassCodeMode = 0;
        qrPayload = null;
        qrLoading = false;
        qrError = "";
        qrCountdownSec = 0;
        qrGeneratedAtMs = 0L;
        qrCountdownView = null;

        tuitionTerms.clear();
        selectedTuitionTerm = null;
        tuitionTab = 0;
        tuitionSummary = null;
        tuitionDetails.clear();
        tuitionUnbilled.clear();
        tuitionReceipts.clear();
        tuitionPaymentGuideHtml = "";
        tuitionPaymentBatches.clear();
        accountLedger.clear();
        loadingTuition = false;
        tuitionError = "";
        ledgerError = "";
        tuitionStaleError = "";
        ledgerStaleError = "";
        profileError = "";
        lastSubScrollMode = -1;
        savedSubScrollY = 0;

        drlRenderer.resetForAccountChange();
        drlTerms.clear();
        selectedDrlTerm = null;
        drlBundle = null;
        loadingDrl = false;
        drlError = "";
        drlStaleError = "";

        profileTab = 0;
        familyList.clear();
        decisionList.clear();

        if (skillsRenderer != null) {
            skillsRenderer.resetForAccountChange();
        }

        handbookSections.clear();
        activeHandbookAnchor = "";
        handbookRenderedSignature = "";
        loadingHandbook = false;
        handbookError = "";

        regulations.clear();
        loadingRegulations = false;
        regulationsError = "";

        webTitle = "";
        webUrl = "";
        mode = MODE_HUB;
        previousMode = MODE_HUB;
        notifyChromeChanged();
        if (hubScroll != null) {
            hubScroll.setVisibility(View.VISIBLE);
        }
        if (subContainer != null) {
            subContainer.animate().cancel();
            finishSubScreenExit();
        }
        if (root != null) {
            hubView.renderHub();
        }
    }

    @Override
    public void onHostPaused() {
        studentIdView.stopQrTimer();
        drlRenderer.cancelHeroAnimator();
        studentIdView.restoreWindowBrightness();
        if (portalWebView != null) {
            try {
                portalWebView.onPause();
            } catch (Throwable ignored) {
            }
        }
        if (handbookWebView != null) {
            try {
                handbookWebView.onPause();
            } catch (Throwable ignored) {
            }
        }
    }

    @Override
    public boolean onBackPressed() {
        if (mode == MODE_HUB && subContainer != null && subContainer.getVisibility() == View.VISIBLE) {
            subContainer.animate().cancel();
            finishSubScreenExit();
        }
        if (mode == MODE_WEBVIEW && portalWebView != null && portalWebView.canGoBack()) {
            portalWebView.goBack();
            return true;
        }
        if (mode == MODE_MOODLE && skillsRenderer != null && subContainer != null) {
            if (skillsRenderer.onBackPressed(subContainer)) {
                return true;
            }
            closeSubScreen();
            return true;
        }
        if (mode != MODE_HUB) {
            closeSubScreen();
            return true;
        }
        return false;
    }

    @Override
    public void setBottomClearancePx(int px) {
        int safe = Math.max(0, px);
        if (this.bottomClearancePx == safe) {
            return;
        }
        this.bottomClearancePx = safe;
        applyHubPadding();
        if (mode != MODE_HUB && mode != MODE_WEBVIEW && mode != MODE_MOODLE
                && mode != MODE_HANDBOOK && subContainer != null) {
            renderActiveSubScreen();
        }
    }

    public void setRawBottomInsetPx(int px) {
        int safe = Math.max(0, px);
        if (this.rawBottomInsetPx == safe) {
            return;
        }
        this.rawBottomInsetPx = safe;
        if (mode == MODE_ID_PASS || mode == MODE_WEBVIEW || mode == MODE_MOODLE || mode == MODE_HANDBOOK) {
            if (mode == MODE_WEBVIEW || mode == MODE_HANDBOOK) {
                portalView.updateWebViewInsets();
            } else if (mode == MODE_MOODLE) {
                if (skillsRenderer != null) {
                    skillsRenderer.updateInsets(topInsetPx, rawBottomInsetPx);
                }
            } else if (subContainer != null) {
                renderActiveSubScreen();
            }
        }
    }

    public void setSubScreenChromeListener(SubScreenChromeListener listener) {
        this.chromeListener = listener;
    }

    public void setAccountActionCallback(AccountActionCallback cb) {
        this.accountCallback = cb;
    }

    public boolean isFullScreenSubScreen() {
        return mode == MODE_ID_PASS || mode == MODE_WEBVIEW || mode == MODE_MOODLE || mode == MODE_HANDBOOK;
    }

    void notifyChromeChanged() {
        if (chromeListener != null) {
            chromeListener.onFullScreenChanged(isFullScreenSubScreen());
        }
    }

    @Override
    public void setTopInsetPx(int px) {
        int safe = Math.max(0, px);
        if (this.topInsetPx == safe) {
            return;
        }
        this.topInsetPx = safe;
        applyHubPadding();
        if (mode != MODE_HUB && subContainer != null) {
            if (mode == MODE_WEBVIEW || mode == MODE_HANDBOOK) {
                portalView.updateWebViewInsets();
            } else if (mode == MODE_MOODLE) {
                if (skillsRenderer != null) {
                    skillsRenderer.updateInsets(topInsetPx, rawBottomInsetPx);
                }
            } else {
                renderActiveSubScreen();
            }
        }
    }

    // -------------------------------------------------------------------------
    // Public navigation helpers
    // -------------------------------------------------------------------------

    public void openStudentIdPass() {
        ensureBuilt();
        if (!TdtuM3eSession.isLoggedIn()) {
            if (hostActions != null) {
                hostActions.openLogin();
            }
            return;
        }
        if (mode != MODE_ID_PASS) {
            previousMode = mode;
            if (mode == MODE_MOODLE && skillsRenderer != null) skillsRenderer.saveCurrentScrollPosition();
        }
        mode = MODE_ID_PASS;
        switchToSubContainer();
        notifyChromeChanged();
        studentIdView.renderIdPass();
        if (profile == null || avatarBitmap == null || avatarBitmap.isRecycled()) {
            loadProfile(false);
        }
        if (idPassCodeMode == 1) {
            studentIdView.syncOrRefreshDynamicQr();
        }
    }

    public void openTuition() {
        ensureBuilt();
        if (!TdtuM3eSession.isLoggedIn()) {
            if (hostActions != null) {
                hostActions.openLogin();
            }
            return;
        }
        previousMode = MODE_HUB;
        mode = MODE_TUITION;
        switchToSubContainer();
        tuitionView.renderTuition();
        tuitionView.loadTuitionData(false);
    }

    public void openDrl() {
        ensureBuilt();
        if (!TdtuM3eSession.isLoggedIn()) {
            if (hostActions != null) {
                hostActions.openLogin();
            }
            return;
        }
        previousMode = MODE_HUB;
        mode = MODE_DRL;
        switchToSubContainer();
        profileView.renderDrl();
        profileView.loadDrlData(false);
    }

    public void openFullProfile() {
        ensureBuilt();
        if (!TdtuM3eSession.isLoggedIn()) {
            if (hostActions != null) {
                hostActions.openLogin();
            }
            return;
        }
        previousMode = MODE_HUB;
        mode = MODE_PROFILE;
        switchToSubContainer();
        profileView.renderFullProfile();
        profileView.loadFullProfileData(false);
    }

    public void openSkills() {
        ensureBuilt();
        if (!TdtuM3eSession.isLoggedIn()) {
            if (hostActions != null) {
                hostActions.openLogin();
            }
            return;
        }
        previousMode = MODE_HUB;
        mode = MODE_MOODLE;
        switchToSubContainer();
        notifyChromeChanged();
        if (subContainer != null) {
            subContainer.setBackgroundColor(scheme.background);
            M3eSkillsRenderer r = ensureSkillsRenderer();
            if (skillsSyncedScheme != scheme) {
                skillsSyncedScheme = scheme;
                r.onThemeChanged(scheme, subContainer);
            }
            r.openHome(subContainer);
        }
    }

    private M3eSkillsRenderer ensureSkillsRenderer() {
        if (skillsRenderer == null) {
            skillsSyncedScheme = scheme;
            skillsRenderer = new M3eSkillsRenderer(activity, scheme, hostActions, new M3eSkillsRenderer.Host() {
                @Override
                public void onSkillsBack() {
                    if (mode == MODE_MOODLE) backFromToolbar();
                }

                @Override
                public void openPortalWeb(String title, String url) {
                    openPortalWebView(title, url);
                }

                @Override
                public void handleUnauthorized() {
                    M3eCampusScreen.this.handleUnauthorized();
                }

                @Override
                public int getTopInsetPx() {
                    return topInsetPx;
                }

                @Override
                public int getBottomClearancePx() {
                    return isFullScreenSubScreen() ? rawBottomInsetPx : bottomClearancePx;
                }
            });
        }
        return skillsRenderer;
    }

    public void openPortalWebView(String title, String url) {
        ensureBuilt();
        if (url == null || url.trim().isEmpty()) {
            return;
        }
        String trimmed = url.trim();
        if (!M3eScreenKit.isAllowedTdtuPortalUrl(trimmed)) {
            if (M3eScreenKit.isSafeHttpUrl(trimmed)) {
                uiBuilders.openExternalBrowser(trimmed);
            } else if (hostActions != null) {
                hostActions.showToast(TdtuM3eStrings.get("error_generic"));
            }
            return;
        }
        if (mode != MODE_WEBVIEW) {
            previousMode = mode;
            if (mode == MODE_MOODLE && skillsRenderer != null) skillsRenderer.saveCurrentScrollPosition();
        }
        this.webTitle = (title != null && !title.trim().isEmpty()) ? title.trim() : "TDTU Portal";
        this.webUrl = trimmed;
        this.mode = MODE_WEBVIEW;
        switchToSubContainer();
        notifyChromeChanged();
        portalView.renderWebViewSubScreen();
    }

    void backFromToolbar() {
        if (hostActions != null) hostActions.handleBack();
        else onBackPressed();
    }

    public void closeSubScreen() {
        studentIdView.stopQrTimer();
        drlRenderer.cancelHeroAnimator();
        studentIdView.restoreWindowBrightness();
        qrCountdownView = null;
        if (previousMode != MODE_HUB) {
            if (mode == MODE_WEBVIEW) portalView.destroyWebView();
            mode = previousMode;
            previousMode = MODE_HUB;
            notifyChromeChanged();
            renderActiveSubScreen();
            M3eMotion.animateSharedAxisX(subContainer, null, -1, 220L);
            return;
        }
        mode = MODE_HUB;
        notifyChromeChanged();
        if (hubScroll == null || subContainer == null) return;
        hubScroll.setVisibility(View.VISIBLE);
        hubView.renderHub();
        subContainer.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
        if (M3eMotion.areAnimationsEnabled()) {
            subContainer.animate().cancel();
            subContainer.animate().translationX(M3eComponents.dpF(activity, 28f)).alpha(0f)
                    .setDuration(180L).setInterpolator(M3eMotion.defaultEffects())
                    .withEndAction(this::finishSubScreenExit).start();
        } else {
            finishSubScreenExit();
        }
    }

    private void finishSubScreenExit() {
        portalView.destroyWebView();
        subContainer.removeAllViews();
        subContainer.setVisibility(View.GONE);
    }

    static boolean needsWebViewRestore(int mode, boolean hasPortal, boolean hasHandbook) {
        return (mode == MODE_WEBVIEW && !hasPortal) || (mode == MODE_HANDBOOK && !hasHandbook);
    }

    /** Rebuilds a portal or handbook WebView released while the tab was hidden without detaching. */
    public void restoreWebViewIfDestroyed() {
        if (root == null || !needsWebViewRestore(mode, portalWebView != null, handbookWebView != null)) {
            return;
        }
        if (mode == MODE_WEBVIEW) {
            portalView.renderWebViewSubScreen();
        } else {
            handbookView.renderHandbook();
        }
    }

    public void releaseTransientState() {
        studentIdView.stopQrTimer();
        drlRenderer.cancelHeroAnimator();
        studentIdView.restoreWindowBrightness();
        portalView.destroyWebView();
        qrCountdownView = null;
    }

    public boolean isInSubScreen() {
        return mode != MODE_HUB;
    }

    void ensureBuilt() {
        if (root == null) {
            buildView();
        }
    }

    void switchToSubContainer() {
        subContainer.animate().cancel();
        subContainer.setAlpha(1f);
        subContainer.setTranslationX(0f);
        subContainer.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_AUTO);
        if (portalWebView != null || handbookWebView != null) portalView.destroyWebView();
        hubScroll.setVisibility(View.GONE);
        subContainer.setVisibility(View.VISIBLE);
    }

    private void renderActiveSubScreen() {
        switch (mode) {
            case MODE_ID_PASS:
                studentIdView.renderIdPass();
                break;
            case MODE_TUITION:
                tuitionView.renderTuition();
                break;
            case MODE_DRL:
                profileView.renderDrl();
                break;
            case MODE_PROFILE:
                profileView.renderFullProfile();
                break;
            case MODE_MOODLE:
                if (subContainer != null) {
                    subContainer.setBackgroundColor(scheme.background);
                    M3eSkillsRenderer r = ensureSkillsRenderer();
                    if (skillsSyncedScheme != scheme) {
                        skillsSyncedScheme = scheme;
                        r.onThemeChanged(scheme, subContainer);
                    } else {
                        r.renderCurrent(subContainer);
                    }
                }
                break;
            case MODE_HANDBOOK:
                handbookView.renderHandbook();
                break;
            case MODE_REGULATIONS:
                handbookView.renderRegulations();
                break;
            case MODE_WEBVIEW:
                portalView.renderWebViewSubScreen();
                break;
            default:
                closeSubScreen();
                break;
        }
    }

    void applyHubPadding() {
        if (hubContent != null) {
            boolean land = M3eComponents.isCompactLandscape(activity);
            int hPad = M3eComponents.dp(activity, 16);
            hubContent.setPadding(
                    hPad,
                    topInsetPx + M3eComponents.dp(activity, land ? 4 : 12),
                    hPad,
                    bottomClearancePx + M3eComponents.dp(activity, land ? 16 : 20)
            );
        }
    }

    // -------------------------------------------------------------------------
    // Data preloading
    // -------------------------------------------------------------------------

    void preloadHubData(boolean force) {
        loadProfile(force);
        loadTuitionSummaryPreview(force);
        loadDrlPreview(force);
    }

    void loadProfile(boolean force) {
        if ((loadingProfile && !force) || !TdtuM3eSession.isLoggedIn()) {
            return;
        }
        final int gen = dataGeneration;
        final int pGen = ++profileGen;
        loadingProfile = true;
        profileError = "";
        final TdtuM3eApiClient client = TdtuM3eApiClient.getInstance(activity);
        client.getProfile(force, new TdtuM3eApiClient.Callback<ApiResult<StudentProfileData>>() {
            @Override
            public void onResult(ApiResult<StudentProfileData> result) {
                if (gen != dataGeneration || pGen != profileGen) {
                    return;
                }
                loadingProfile = false;
                if (result != null && result.ok && result.data != null) {
                    profile = result.data;
                    profileError = "";
                    refreshVisibleViews();
                } else if (result != null && result.unauthorized401) {
                    profileError = TdtuM3eStrings.get("error_unauthorized");
                    handleUnauthorized();
                } else {
                    profileError = (result != null && !result.errorMessage.isEmpty())
                            ? result.errorMessage : TdtuM3eStrings.get("error_generic");
                    if (mode == MODE_PROFILE) {
                        refreshVisibleViews();
                    }
                }
            }
        });
        client.getProfilePhoto(force, new TdtuM3eApiClient.Callback<ApiResult<Bitmap>>() {
            @Override
            public void onResult(ApiResult<Bitmap> result) {
                if (gen != dataGeneration || pGen != profileGen) {
                    return;
                }
                if (result != null && result.ok && result.data != null) {
                    avatarBitmap = result.data;
                    refreshVisibleViews();
                }
            }
        });
    }

    private void loadTuitionSummaryPreview(final boolean force) {
        if (!TdtuM3eSession.isLoggedIn()) {
            return;
        }
        final int gen = dataGeneration;
        final int tGen = tuitionGen;
        final TdtuM3eApiClient client = TdtuM3eApiClient.getInstance(activity);
        client.getTuitionTerms(force, new TdtuM3eApiClient.Callback<ApiResult<List<TermData>>>() {
            @Override
            public void onResult(ApiResult<List<TermData>> result) {
                if (gen != dataGeneration || tGen != tuitionGen
                        || result == null || !result.ok || result.data == null || result.data.isEmpty()) {
                    return;
                }
                tuitionTerms = new ArrayList<>(result.data);
                if (selectedTuitionTerm == null) {
                    selectedTuitionTerm = M3eScreenKit.pickActiveTerm(tuitionTerms);
                }
                if (selectedTuitionTerm != null) {
                    client.getTuitionSummary(selectedTuitionTerm.termId, force,
                            new TdtuM3eApiClient.Callback<ApiResult<TuitionSummaryData>>() {
                                @Override
                                public void onResult(ApiResult<TuitionSummaryData> sr) {
                                    if (gen != dataGeneration || tGen != tuitionGen) {
                                        return;
                                    }
                                    if (sr != null && sr.ok && sr.data != null) {
                                        tuitionSummary = sr.data;
                                        if (mode == MODE_HUB) {
                                            scheduleHubRender();
                                        }
                                    }
                                }
                            });
                }
            }
        });
    }

    public void onDefaultSemesterChanged() {
        drlGen++;
        loadingDrl = false;
        selectedDrlTerm = null;
        drlBundle = null;
        drlRenderer.resetAnimatedTerm();
        drlRenderer.cancelHeroAnimator();
        if (!TdtuM3eSession.isLoggedIn()) {
            return;
        }
        if (mode == MODE_DRL) {
            profileView.loadDrlData(false);
        } else if (mode == MODE_HUB) {
            loadDrlPreview(false);
        }
    }

    private void loadDrlPreview(final boolean force) {
        if (!TdtuM3eSession.isLoggedIn()) {
            return;
        }
        final int gen = dataGeneration;
        final int dGen = drlGen;
        final TdtuM3eApiClient client = TdtuM3eApiClient.getInstance(activity);
        client.getDrlBundle(selectedDrlTerm, force,
                new TdtuM3eApiClient.Callback<ApiResult<DrlBundle>>() {
                    @Override
                    public void onResult(ApiResult<DrlBundle> br) {
                        if (gen != dataGeneration || dGen != drlGen) {
                            return;
                        }
                        if (br != null && br.ok && br.data != null) {
                            drlTerms = new ArrayList<>(br.data.terms);
                            if (br.data.activeTerm != null) {
                                selectedDrlTerm = br.data.activeTerm;
                            }
                            drlBundle = br.data;
                            drlStaleError = br.isStaleFallback() ? br.staleError : "";
                            if (mode == MODE_HUB) {
                                scheduleHubRender();
                            }
                        }
                    }
                });
    }

    private void scheduleHubRender() {
        if (root == null || hubRenderPosted) {
            return;
        }
        hubRenderPosted = true;
        root.post(new Runnable() {
            @Override
            public void run() {
                hubRenderPosted = false;
                if (root != null && mode == MODE_HUB) {
                    hubView.renderHub();
                }
            }
        });
    }

    void scheduleTuitionRender() {
        if (root == null || tuitionRenderPosted) {
            return;
        }
        tuitionRenderPosted = true;
        root.post(new Runnable() {
            @Override
            public void run() {
                tuitionRenderPosted = false;
                if (root != null && mode == MODE_TUITION) {
                    tuitionView.renderTuition();
                }
            }
        });
    }

    private void refreshVisibleViews() {
        if (root == null) {
            return;
        }
        if (mode == MODE_HUB) {
            scheduleHubRender();
        } else if (mode == MODE_ID_PASS || mode == MODE_PROFILE) {
            renderActiveSubScreen();
        }
    }

    void handleUnauthorized() {
        if (hostActions != null) {
            hostActions.showToast(TdtuM3eStrings.get("error_unauthorized"));
        }
    }

    public static boolean isHandbookImageUrl(String url) {
        if (!M3eScreenKit.isSafeHttpUrl(url)) {
            return false;
        }
        String trimmed = url.trim();
        int q = trimmed.indexOf('?');
        if (q >= 0) {
            trimmed = trimmed.substring(0, q);
        }
        int hash = trimmed.indexOf('#');
        if (hash >= 0) {
            trimmed = trimmed.substring(0, hash);
        }
        String lower = trimmed.toLowerCase(Locale.ROOT);
        return lower.endsWith(".png")
                || lower.endsWith(".jpg")
                || lower.endsWith(".jpeg")
                || lower.endsWith(".webp")
                || lower.endsWith(".gif");
    }

    public static final class HandbookTocEntry {
        public final String anchorId;
        public final String title;
         public final int level;
 
         HandbookTocEntry(String anchorId, String title, int level) {
             this.anchorId = anchorId;
             this.title = title;
            this.level = level > 0 ? level : 1;
        }
    }

    public static List<HandbookTocEntry> buildHandbookToc(List<HandbookSection> sections) {
        if (sections == null || sections.isEmpty()) {
            return Collections.emptyList();
        }
        List<HandbookTocEntry> out = new ArrayList<>();
        Set<String> used = new HashSet<>();
         M3eCampusHandbook.appendHandbookTocEntries(sections, 1, used, out);
        return out;
    }

    public static String buildHandbookDocumentHtml(
            List<HandbookSection> sections,
            M3eColorScheme scheme,
            int bottomPadDp
    ) {
        M3eColorScheme cs = scheme != null
                ? scheme
                : M3eColorScheme.resolve(null, M3eColorScheme.SCHEME_TDTU_EXPRESSIVE, M3eColorScheme.MODE_DARK, false);
        String bg = M3eCampusHandbook.toCssHex(cs.background);
        String cardBg = M3eCampusHandbook.toCssHex(cs.surfaceContainerLow);
        String fg = M3eCampusHandbook.toCssHex(cs.onSurface);
        String primary = M3eCampusHandbook.toCssHex(cs.primary);
        String pCont = M3eCampusHandbook.toCssHex(cs.primaryContainer);
        String onPCont = M3eCampusHandbook.toCssHex(cs.onPrimaryContainer);
        String sCont = M3eCampusHandbook.toCssHex(cs.secondaryContainer);
        String onSCont = M3eCampusHandbook.toCssHex(cs.onSecondaryContainer);
        String outline = M3eCampusHandbook.toCssHex(cs.outlineVariant);
        int safePad = Math.max(16, bottomPadDp);

        StringBuilder sb = new StringBuilder(4096);
        sb.append("<!DOCTYPE html><html><head><meta charset='utf-8'/>")
                .append("<meta http-equiv=\"Content-Security-Policy\" content=\"default-src 'none'; img-src https:; style-src 'unsafe-inline'\"/>")
                 .append("<meta name='viewport' content='width=device-width,initial-scale=1,minimum-scale=1'/>")
                .append("<style>")
                .append("*{box-sizing:border-box;}")
                .append("::selection{background:").append(pCont).append(";color:").append(onPCont).append(";}")
                .append("body{background:").append(bg).append(";color:").append(fg)
                 .append(";margin:0;padding:12px 12px ").append(safePad)
                 .append("px;font-family:sans-serif;font-size:16px;line-height:1.5;overflow-wrap:anywhere;}")
                 .append(".hb-wrap{width:100%;max-width:720px;margin:0 auto;}")
                 .append(".hb-head>*,.hb-sub-title>*{min-width:0;}")
                .append(".hb-chapter{background:").append(cardBg)
                .append(";border-radius:22px;padding:16px;margin-bottom:14px;border:1px solid ").append(outline).append(";}")
                .append(".hb-head{display:flex;align-items:baseline;gap:10px;margin:0 0 10px 0;}")
                .append(".hb-badge{display:inline-block;flex-shrink:0;padding:3px 10px;border-radius:999px;background:")
                .append(pCont).append(";color:").append(onPCont)
                .append(";font-size:12px;font-weight:700;font-variant-numeric:tabular-nums;}")
                 .append("h2.hb-title{margin:0;font-size:18px;line-height:1.32;font-weight:700;color:").append(fg).append(";}")
                .append(".hb-sub{margin-top:16px;padding-top:14px;border-top:1px solid ").append(outline).append(";}")
                .append("h3.hb-sub-title{margin:0 0 8px 0;font-size:15.5px;line-height:1.35;font-weight:700;color:")
                .append(fg).append(";display:flex;align-items:baseline;gap:8px;}")
                .append(".hb-body,.hb-body *{color:").append(fg)
                .append("!important;background-image:none!important;background-color:transparent!important;border-color:")
                .append(outline).append("!important;box-shadow:none!important;max-width:100%!important;}")
                 // The directory ships desktop grids (including 350px 1fr). Keep overflow local to each entry.
                 .append(".hb-body{overflow-x:auto;}")
                 .append(".hb-body div{border-left:none!important;grid-template-columns:repeat(auto-fit,minmax(min(100%,300px),1fr))!important;}")
                 .append(".hb-body div>*,.hb-body span{min-width:0;}")
                 .append(".hb-body img{height:auto!important;}")
                .append(".hb-body p{margin:0 0 10px 0;text-align:left!important;}")
                .append(".hb-body ul,.hb-body ol{margin:4px 0 12px 0;padding-left:20px;}")
                .append(".hb-body li{margin-bottom:4px;}")
                .append(".hb-body strong,.hb-body b{color:").append(primary).append("!important;}")
                .append(".hb-body a,.hb-body a *{color:").append(primary)
                .append("!important;text-decoration:underline;text-underline-offset:2px;}")
                .append(".hb-body hr{border:none!important;border-top:1px solid ").append(outline)
                .append("!important;margin:12px 0!important;}")
                 .append(".hb-body table{width:100%!important;border-collapse:collapse!important;display:block;overflow-x:auto!important;margin:10px 0;font-variant-numeric:tabular-nums;}")
                .append(".hb-body thead tr{background-color:").append(pCont).append("!important;}")
                .append(".hb-body thead th{color:").append(onPCont).append("!important;font-weight:700!important;}")
                .append(".hb-body td,.hb-body th{border:1px solid ").append(outline)
                .append("!important;padding:8px 10px!important;vertical-align:top;}")
                .append(".hb-fig{margin:10px 0 4px 0;padding:0;}")
                 .append(".hb-fig img{max-width:100%!important;height:auto!important;margin:auto;border-radius:14px;display:block;border:1px solid ")
                .append(outline).append(";}")
                .append(".hb-link-pill{display:inline-block;padding:8px 14px;border-radius:999px;background:")
                .append(sCont).append(";color:").append(onSCont)
                .append("!important;text-decoration:none!important;font-size:13.5px;font-weight:600;margin-top:6px;}")
                .append("</style></head><body><div class='hb-wrap'>");

        if (sections != null && !sections.isEmpty()) {
            Set<String> used = new HashSet<>();
            String openLinkLabel = TdtuM3eStrings.get("handbook_open_link");
            M3eCampusHandbook.appendHandbookSectionsHtml(sections, 1, used, openLinkLabel, sb);
        }
        sb.append("</div></body></html>");
        return sb.toString();
    }

    public void openHandbook() {
        hubView.self.ensureBuilt();
        hubView.self.previousMode = M3eCampusScreen.MODE_HUB;
        hubView.self.mode = M3eCampusScreen.MODE_HANDBOOK;
        hubView.self.switchToSubContainer();
        hubView.self.notifyChromeChanged();
        handbookView.renderHandbook();
        handbookView.loadHandbook(false);
    }
}
