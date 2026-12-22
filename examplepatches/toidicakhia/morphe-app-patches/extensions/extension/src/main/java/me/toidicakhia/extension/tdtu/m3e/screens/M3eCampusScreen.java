package me.toidicakhia.extension.tdtu.m3e.screens;

import android.annotation.SuppressLint;
import android.annotation.TargetApi;
import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.drawable.RippleDrawable;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.text.Html;
import android.text.Spanned;
import android.text.TextUtils;
import android.text.method.LinkMovementMethod;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.webkit.CookieManager;
import android.webkit.RenderProcessGoneDetail;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceError;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebStorage;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import org.json.JSONObject;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import me.toidicakhia.extension.tdtu.TdtuRuntimeConfig;
import me.toidicakhia.extension.tdtu.m3e.M3eColorScheme;
import me.toidicakhia.extension.tdtu.m3e.M3eComponents;
import me.toidicakhia.extension.tdtu.m3e.M3eIcons;
import me.toidicakhia.extension.tdtu.m3e.M3eMotion;
import me.toidicakhia.extension.tdtu.m3e.M3eNavigationRail;
import me.toidicakhia.extension.tdtu.m3e.M3eShapes;
import me.toidicakhia.extension.tdtu.m3e.M3eTypography;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eApiClient;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eModels;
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
import me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eModels.TuitionPaymentsData;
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

    public static final int MODE_HUB = 0;
    public static final int MODE_ID_PASS = 1;
    public static final int MODE_TUITION = 2;
    public static final int MODE_DRL = 3;
    public static final int MODE_PROFILE = 4;
    public static final int MODE_WEBVIEW = 5;
    public static final int MODE_MOODLE = 6;
    public static final int MODE_HANDBOOK = 7;
    public static final int MODE_REGULATIONS = 8;

    private static final int QR_TTL_SECONDS = 60;
    private static final int PASS_BG = 0xFFFFFFFF;
    private static final int PASS_MUTED = 0xFF4B5563;
    private static final int PASS_ACCENT = 0xFF0B57D0;

    private static final String URL_SYLLABUS = "https://decuongmonhoc.tdtu.edu.vn";
    private static final String URL_TOUR_360 = "https://360.tdtu.edu.vn/main";
    private static final String URL_DISCOVERY = "https://discovery.tdtu.edu.vn/";

    public interface SubScreenChromeListener {
        void onFullScreenChanged(boolean fullScreen);
    }

    public interface AccountActionCallback {
        void onSignedOut();
    }

    private final Activity activity;
    private final HostActions hostActions;
    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private SubScreenChromeListener chromeListener;
    private AccountActionCallback accountCallback;

    private M3eColorScheme scheme;
    private int topInsetPx = 0;
    private int bottomClearancePx = 0;
    private int rawBottomInsetPx = 0;

    private FrameLayout root;
    private ScrollView hubScroll;
    private LinearLayout hubContent;
    private FrameLayout subContainer;
    private WebView portalWebView;
    private LinearLayout webTopBar;
    private ImageView webBackBtn;
    private TextView webTitleTv;
    private ImageView webExtBtn;
    private M3eComponents.WavyProgressView webProgress;

    private int mode = MODE_HUB;
    private int previousMode = MODE_HUB;

    // Lifecycle & generation guards
    private int dataGeneration = 0;
    private int profileGen = 0;
    private int tuitionGen = 0;
    private int drlGen = 0;
    private int qrGen = 0;
    private int handbookGen = 0;
    private int regulationsGen = 0;
    private boolean hubRenderPosted = false;
    private boolean tuitionRenderPosted = false;
    private boolean lastCompactLandscape = false;
    private Runnable pendingOrientationRunnable;

    // Shared data
    private StudentProfileData profile;
    private Bitmap avatarBitmap;
    private boolean loadingProfile = false;

    // ID Pass state
    private int idPassCodeMode = 0; // 0 = Barcode, 1 = Dynamic QR
    private QrPayload qrPayload;
    private boolean qrLoading = false;
    private String qrError = "";
    private int qrCountdownSec = 0;
    private long qrGeneratedAtMs = 0L;
    private TextView qrCountdownView;
    private boolean brightnessBoosted = false;
    private Float savedBrightness = null;
    private Runnable qrTickRunnable;

    // Tuition state
    private List<TermData> tuitionTerms = new ArrayList<>();
    private TermData selectedTuitionTerm;
    private int tuitionTab = 0; // 0 = Học phí, 1 = Thanh toán, 2 = Biến động TK
    private TuitionSummaryData tuitionSummary;
    private List<TuitionDetailItem> tuitionDetails = new ArrayList<>();
    private List<UnbilledCourseItem> tuitionUnbilled = new ArrayList<>();
    private List<PaymentReceiptItem> tuitionReceipts = new ArrayList<>();
    private String tuitionPaymentGuideHtml = "";
    private List<PaymentBatchItem> tuitionPaymentBatches = new ArrayList<>();
    private List<AccountTxItem> accountLedger = new ArrayList<>();
    private boolean loadingTuition = false;
    private String tuitionError = "";
    private String ledgerError = "";
    private String tuitionStaleError = "";
    private String ledgerStaleError = "";
    private final M3eTuitionRenderer tuitionRenderer = new M3eTuitionRenderer();
    private String profileError = "";
    private int lastSubScrollMode = -1;
    private int savedSubScrollY = 0;

    // DRL state
    private List<DrlTermData> drlTerms = new ArrayList<>();
    private DrlTermData selectedDrlTerm;
    private DrlBundle drlBundle;
    private boolean loadingDrl = false;
    private String drlError = "";
    private String drlStaleError = "";
    private final M3eDrlRenderer drlRenderer = new M3eDrlRenderer();

    // Profile sub-screen tab: 0=Học vụ, 1=Cá nhân, 2=Gia đình, 3=Quyết định
    private int profileTab = 0;
    private List<FamilyData> familyList = new ArrayList<>();
    private List<DecisionData> decisionList = new ArrayList<>();

    // Elearning Skills LMS / Handbook / Regulations
    private M3eSkillsRenderer skillsRenderer;
    private M3eColorScheme skillsSyncedScheme;

    private List<HandbookSection> handbookSections = new ArrayList<>();
    private WebView handbookWebView;
    private String activeHandbookAnchor = "";
    private String handbookRenderedSignature = "";
    private boolean loadingHandbook = false;
    private String handbookError = "";

    private List<RegulationItem> regulations = new ArrayList<>();
    private boolean loadingRegulations = false;
    private String regulationsError = "";

    // WebView
    private String webTitle = "";
    private String webUrl = "";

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
                    applyWindowBrightness(1.0f);
                }
                if (mode == MODE_ID_PASS && idPassCodeMode == 1) {
                    syncOrRefreshDynamicQr();
                }
                if (mode == MODE_WEBVIEW) {
                    if (portalWebView != null) {
                        try {
                            portalWebView.onResume();
                        } catch (Throwable ignored) {
                        }
                    } else {
                        renderWebViewSubScreen();
                    }
                } else if (mode == MODE_HANDBOOK) {
                    if (handbookWebView != null) {
                        try {
                            handbookWebView.onResume();
                        } catch (Throwable ignored) {
                        }
                    } else {
                        renderHandbook();
                    }
                }
            }

            @Override
            public void onViewDetachedFromWindow(View v) {
                if (pendingOrientationRunnable != null && root != null) {
                    root.removeCallbacks(pendingOrientationRunnable);
                    pendingOrientationRunnable = null;
                }
                stopQrTimer();
                drlRenderer.cancelHeroAnimator();
                restoreWindowBrightness();
                if (skillsRenderer != null) {
                    skillsRenderer.cleanup();
                }
                destroyWebView();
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
                                renderHub();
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

        renderHub();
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
        renderHub();
        if (mode == MODE_MOODLE && subContainer != null && skillsRenderer != null) {
            skillsSyncedScheme = scheme;
            skillsRenderer.onThemeChanged(newScheme, subContainer);
        } else if (mode != MODE_HUB && mode != MODE_WEBVIEW) {
            renderActiveSubScreen();
        } else if (mode == MODE_WEBVIEW) {
            updateWebViewChromeTheme();
        }
    }

    @Override
    public void onDataUpdated() {
        if (TdtuM3eSession.isLoggedIn()) {
            preloadHubData(true);
            if (mode == MODE_TUITION) {
                loadTuitionData(true);
            } else if (mode == MODE_DRL) {
                loadDrlData(true);
            } else if (mode == MODE_PROFILE) {
                loadFullProfileData(true);
            } else if (mode == MODE_HANDBOOK) {
                loadHandbook(true);
            } else if (mode == MODE_REGULATIONS) {
                loadRegulations(true);
            } else if (mode == MODE_ID_PASS && idPassCodeMode == 1) {
                loadDynamicQr();
            } else if (mode == MODE_MOODLE && skillsRenderer != null) {
                skillsRenderer.refreshCurrent();
            }
            if (root != null) {
                renderHub();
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

        stopQrTimer();
        restoreWindowBrightness();
        destroyWebView();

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
            subContainer.removeAllViews();
            subContainer.setVisibility(View.GONE);
        }
        if (root != null) {
            renderHub();
        }
    }

    @Override
    public void onHostPaused() {
        stopQrTimer();
        drlRenderer.cancelHeroAnimator();
        restoreWindowBrightness();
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
                updateWebViewInsets();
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

    private void notifyChromeChanged() {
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
                updateWebViewInsets();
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
        previousMode = MODE_HUB;
        mode = MODE_ID_PASS;
        switchToSubContainer();
        notifyChromeChanged();
        renderIdPass();
        if (profile == null || avatarBitmap == null || avatarBitmap.isRecycled()) {
            loadProfile(false);
        }
        if (idPassCodeMode == 1) {
            syncOrRefreshDynamicQr();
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
        renderTuition();
        loadTuitionData(false);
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
        renderDrl();
        loadDrlData(false);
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
        renderFullProfile();
        loadFullProfileData(false);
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
                public void closeSkillsToHub() {
                    if (mode == MODE_MOODLE) {
                        closeSubScreen();
                    }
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
                openExternalBrowser(trimmed);
            } else if (hostActions != null) {
                hostActions.showToast(TdtuM3eStrings.get("error_generic"));
            }
            return;
        }
        if (mode != MODE_WEBVIEW) {
            previousMode = mode;
        }
        this.webTitle = (title != null && !title.trim().isEmpty()) ? title.trim() : "TDTU Portal";
        this.webUrl = trimmed;
        this.mode = MODE_WEBVIEW;
        switchToSubContainer();
        notifyChromeChanged();
        renderWebViewSubScreen();
    }

    public void closeSubScreen() {
        stopQrTimer();
        drlRenderer.cancelHeroAnimator();
        restoreWindowBrightness();
        qrCountdownView = null;
        if (mode == MODE_HANDBOOK) {
            destroyHandbookWebView();
        }
        if (mode == MODE_WEBVIEW) {
            destroyWebView();
            if (previousMode != MODE_HUB && previousMode != MODE_WEBVIEW) {
                mode = previousMode;
                previousMode = MODE_HUB;
                notifyChromeChanged();
                renderActiveSubScreen();
                return;
            }
        }
        mode = MODE_HUB;
        previousMode = MODE_HUB;
        notifyChromeChanged();
        if (hubScroll != null) {
            hubScroll.setVisibility(View.VISIBLE);
        }
        if (subContainer != null) {
            subContainer.removeAllViews();
            subContainer.setVisibility(View.GONE);
        }
        renderHub();
    }

    public void releaseTransientState() {
        stopQrTimer();
        drlRenderer.cancelHeroAnimator();
        restoreWindowBrightness();
        destroyWebView();
        qrCountdownView = null;
    }

    public boolean isInSubScreen() {
        return mode != MODE_HUB;
    }

    private void ensureBuilt() {
        if (root == null) {
            buildView();
        }
    }

    private void switchToSubContainer() {
        if (hubScroll != null) {
            hubScroll.setVisibility(View.GONE);
        }
        if (subContainer != null) {
            subContainer.setVisibility(View.VISIBLE);
        }
    }

    private void renderActiveSubScreen() {
        switch (mode) {
            case MODE_ID_PASS:
                renderIdPass();
                break;
            case MODE_TUITION:
                renderTuition();
                break;
            case MODE_DRL:
                renderDrl();
                break;
            case MODE_PROFILE:
                renderFullProfile();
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
                renderHandbook();
                break;
            case MODE_REGULATIONS:
                renderRegulations();
                break;
            case MODE_WEBVIEW:
                renderWebViewSubScreen();
                break;
            default:
                closeSubScreen();
                break;
        }
    }

    private void applyHubPadding() {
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

    private void preloadHubData(boolean force) {
        loadProfile(force);
        loadTuitionSummaryPreview(force);
        loadDrlPreview(force);
    }

    private void loadProfile(boolean force) {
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
            loadDrlData(false);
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
                    renderHub();
                }
            }
        });
    }

    private void scheduleTuitionRender() {
        if (root == null || tuitionRenderPosted) {
            return;
        }
        tuitionRenderPosted = true;
        root.post(new Runnable() {
            @Override
            public void run() {
                tuitionRenderPosted = false;
                if (root != null && mode == MODE_TUITION) {
                    renderTuition();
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

    private void handleUnauthorized() {
        if (hostActions != null) {
            hostActions.showToast(TdtuM3eStrings.get("error_unauthorized"));
        }
    }

    // -------------------------------------------------------------------------
    // HUB VIEW (Asymmetric MD3E layout)
    // -------------------------------------------------------------------------

    private void renderHub() {
        if (hubContent == null || hubScroll == null) {
            return;
        }
        hubScroll.setBackgroundColor(scheme.background);
        hubContent.removeAllViews();
        applyHubPadding();

        boolean vi = TdtuM3eStrings.isVietnamese();
        boolean loggedIn = TdtuM3eSession.isLoggedIn();
        boolean land = M3eComponents.isCompactLandscape(activity);
        lastCompactLandscape = land;

        // Header row
        LinearLayout header = M3eComponents.hRow(activity);
        TextView title = M3eTypography.text(
                activity,
                TdtuM3eStrings.get("nav_me"),
                land ? M3eTypography.Role.TITLE_LARGE : M3eTypography.Role.HEADLINE_LARGE,
                scheme.onBackground
        );
        header.addView(title, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        header.addView(createHeaderIconBtn(M3eIcons.Icon.REFRESH, TdtuM3eStrings.get("fab_refresh"),
                new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        if (loggedIn) {
                            preloadHubData(true);
                        }
                        if (hostActions != null) {
                            hostActions.showToast(TdtuM3eStrings.get("refreshing"));
                        }
                    }
                }));
        hubContent.addView(header, M3eComponents.marginLp(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                M3eComponents.dp(activity, 4), 0, 0, M3eComponents.dp(activity, land ? 8 : 14)));

        // Oversized Hero Student ID Wallet Pass card (HERO 32dp, primaryContainer)
        View heroCard = buildHubIdHeroCard(vi, loggedIn);

        // Asymmetric 50/50 colorful expressive bento pair: Tuition + DRL
        LinearLayout bentoRow = M3eComponents.hRow(activity);
        bentoRow.setBaselineAligned(false);
        bentoRow.setGravity(Gravity.TOP);
        View tuitionCard = buildHubTuitionCard(vi, loggedIn);
        View drlCard = buildHubDrlCard(vi, loggedIn);
        bentoRow.addView(tuitionCard,
                new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        bentoRow.addView(M3eComponents.hSpacer(activity, land ? 10 : 12));
        bentoRow.addView(drlCard,
                new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        // Section heading: Tiện ích sinh viên / Campus Hub
        TextView toolsHeader = M3eTypography.text(
                activity,
                TdtuM3eStrings.get("campus_title"),
                M3eTypography.Role.TITLE_MEDIUM,
                scheme.onBackground
        );

        // Segmented Academic Tools list (24dp/6dp, 2dp gap)
        M3eComponents.SegmentedListContainer tools =
                new M3eComponents.SegmentedListContainer(activity, scheme);

        tools.addRow(buildToolRow(
                M3eIcons.Icon.PERSON,
                TdtuM3eStrings.get("campus_tile_profile"),
                TdtuM3eStrings.get("campus_tile_profile_sub"),
                scheme.primary
        ), new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openFullProfile();
            }
        });

        tools.addRow(buildToolRow(
                M3eIcons.Icon.BOOK,
                TdtuM3eStrings.get("campus_tile_moodle"),
                TdtuM3eStrings.get("campus_tile_moodle_sub"),
                scheme.secondary
        ), new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openSkills();
            }
        });

        tools.addRow(buildToolRow(
                M3eIcons.Icon.DOCUMENT,
                TdtuM3eStrings.get("campus_tile_handbook"),
                TdtuM3eStrings.get("campus_tile_handbook_sub"),
                scheme.tertiary
        ), new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openHandbook();
            }
        });

        tools.addRow(buildToolRow(
                M3eIcons.Icon.SHIELD,
                TdtuM3eStrings.get("campus_tile_regulations"),
                TdtuM3eStrings.get("campus_tile_regulations_sub"),
                scheme.primary
        ), new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openRegulations();
            }
        });

        tools.addRow(buildToolRow(
                M3eIcons.Icon.SPARKLE,
                vi ? "Đề cương môn học" : "Course Syllabus",
                "decuongmonhoc.tdtu.edu.vn",
                scheme.secondary
        ), new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openPortalWebView(vi ? "Đề cương môn học" : "Course Syllabus", URL_SYLLABUS);
            }
        });

        tools.addRow(buildToolRow(
                M3eIcons.Icon.EXPLORE,
                vi ? "Tham quan 360°" : "360° Campus Tour",
                "360.tdtu.edu.vn",
                scheme.tertiary
        ), new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openPortalWebView(vi ? "Tham quan 360°" : "360° Campus Tour", URL_TOUR_360);
            }
        });

        tools.addRow(buildToolRow(
                M3eIcons.Icon.STAR,
                "TDTU Discovery",
                "discovery.tdtu.edu.vn",
                scheme.primary
        ), new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openPortalWebView("TDTU Discovery", URL_DISCOVERY);
            }
        });

        // Section heading: Cài đặt & Ứng dụng / Settings & App
        TextView settingsHeader = M3eTypography.text(
                activity,
                TdtuM3eStrings.get("me_section_settings"),
                M3eTypography.Role.TITLE_MEDIUM,
                scheme.onBackground
        );

        M3eComponents.SegmentedListContainer settings =
                new M3eComponents.SegmentedListContainer(activity, scheme);

        settings.addRow(buildToolRow(
                M3eIcons.Icon.TUNE,
                "TDTU Patches",
                TdtuM3eStrings.get("me_patches_sub"),
                scheme.onSurface,
                scheme.primary
        ), new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (hostActions != null) {
                    hostActions.openPatchesSheet();
                }
            }
        });

        settings.addRow(buildToolRow(
                M3eIcons.Icon.CLASSIC_APP,
                TdtuM3eStrings.get("me_switch_classic"),
                TdtuM3eStrings.get("me_switch_classic_sub"),
                scheme.onSurface,
                scheme.secondary
        ), new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (hostActions != null) {
                    hostActions.openClassicFlutter();
                }
            }
        });

        settings.addRow(buildToolRow(
                M3eIcons.Icon.REFRESH,
                TdtuM3eStrings.get("me_refresh_all"),
                TdtuM3eStrings.get("me_clear_cache_sub"),
                scheme.onSurface,
                scheme.tertiary
        ), new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (hostActions != null) {
                    hostActions.refreshAll();
                    hostActions.showToast(TdtuM3eStrings.get("refreshing"));
                }
            }
        });

        if (loggedIn) {
            settings.addRow(buildToolRow(
                    M3eIcons.Icon.LOGOUT,
                    TdtuM3eStrings.get("logout_action"),
                    TdtuM3eStrings.get("me_logout_sub"),
                    scheme.error,
                    scheme.error
            ), new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    showSignOutConfirmation();
                }
            });
        } else {
            settings.addRow(buildToolRow(
                    M3eIcons.Icon.PERSON,
                    TdtuM3eStrings.get("today_guest_sign_in"),
                    TdtuM3eStrings.get("login_required_sub"),
                    scheme.primary,
                    scheme.primary
            ), new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (hostActions != null) {
                        hostActions.openLogin();
                    }
                }
            });
        }

        if (land) {
            // 2-column landscape Me hub: 0.95f Profile/ID left, 1.05f Utilities/Services right (12dp gap)
            int gap = M3eComponents.dp(activity, 12);
            LinearLayout twoCol = M3eComponents.hRow(activity);
            twoCol.setBaselineAligned(false);
            twoCol.setGravity(Gravity.TOP);

            LinearLayout leftCol = M3eComponents.col(activity);
            leftCol.addView(heroCard, M3eComponents.marginLp(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                    0, 0, 0, M3eComponents.dp(activity, 12)));
            leftCol.addView(bentoRow, M3eComponents.matchWrap());
            LinearLayout.LayoutParams leftLp = new LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 0.95f);
            leftLp.rightMargin = gap / 2;
            twoCol.addView(leftCol, leftLp);

            LinearLayout rightCol = M3eComponents.col(activity);
            rightCol.addView(toolsHeader, M3eComponents.marginLp(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                    M3eComponents.dp(activity, 4), 0, 0, M3eComponents.dp(activity, 8)));
            rightCol.addView(tools, M3eComponents.marginLp(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                    0, 0, 0, M3eComponents.dp(activity, 16)));
            rightCol.addView(settingsHeader, M3eComponents.marginLp(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                    M3eComponents.dp(activity, 4), 0, 0, M3eComponents.dp(activity, 8)));
            rightCol.addView(settings, M3eComponents.matchWrap());
            LinearLayout.LayoutParams rightLp = new LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.05f);
            rightLp.leftMargin = gap - gap / 2;
            twoCol.addView(rightCol, rightLp);

            hubContent.addView(twoCol, M3eComponents.matchWrap());
        } else {
            hubContent.addView(heroCard, M3eComponents.marginLp(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                    0, 0, 0, M3eComponents.dp(activity, 12)));
            hubContent.addView(bentoRow, M3eComponents.marginLp(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                    0, 0, 0, M3eComponents.dp(activity, 20)));
            hubContent.addView(toolsHeader, M3eComponents.marginLp(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                    M3eComponents.dp(activity, 4), 0, 0, M3eComponents.dp(activity, 10)));
            hubContent.addView(tools, M3eComponents.marginLp(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                    0, 0, 0, M3eComponents.dp(activity, 20)));
            hubContent.addView(settingsHeader, M3eComponents.marginLp(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                    M3eComponents.dp(activity, 4), 0, 0, M3eComponents.dp(activity, 10)));
            hubContent.addView(settings, M3eComponents.matchWrap());
        }

        // Subtle version footer
        TextView footer = M3eTypography.text(
                activity,
                "TDTU Student v" + M3eScreenKit.readAppVersion(activity),
                M3eTypography.Role.BODY_SMALL,
                scheme.onSurfaceVariant
        );
        footer.setGravity(Gravity.CENTER);
        hubContent.addView(footer, M3eComponents.marginLp(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                0, M3eComponents.dp(activity, land ? 14 : 20), 0, 0));
    }

    private View buildHubIdHeroCard(boolean vi, boolean loggedIn) {
        boolean land = M3eComponents.isCompactLandscape(activity);
        LinearLayout card = M3eComponents.col(activity);
        card.setBackground(new RippleDrawable(
                ColorStateList.valueOf(M3eColorScheme.withAlpha(scheme.onPrimaryContainer, 30)),
                M3eShapes.segmentedDrawable(activity, M3eShapes.SegPos.HERO, scheme.primaryContainer, Color.TRANSPARENT, 0f),
                M3eShapes.segmentedDrawable(activity, M3eShapes.SegPos.HERO, Color.WHITE, Color.TRANSPARENT, 0f)
        ));
        card.setClickable(true);
        card.setFocusable(true);
        int pad = M3eComponents.dp(activity, land ? 14 : 20);
        card.setPadding(pad, pad, pad, pad);
        M3eMotion.attachSpringPress(card, 0.97f);
        card.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openStudentIdPass();
            }
        });

        LinearLayout top = M3eComponents.hRow(activity);
        boolean hasPhoto = M3eClassicStudentIdCard.shouldShowHubAvatar(
                loggedIn,
                avatarBitmap != null && !avatarBitmap.isRecycled(),
                TdtuRuntimeConfig.m3eMaskMeAvatar
        );
        M3eShapes.ExpressiveShapeView portrait = new M3eShapes.ExpressiveShapeView(
                activity,
                hasPhoto ? M3eShapes.ShapeType.SQUIRCLE : M3eShapes.ShapeType.COOKIE_9,
                scheme.primary
        );
        if (hasPhoto) {
            portrait.setBitmap(avatarBitmap);
            portrait.setStroke(M3eColorScheme.withAlpha(scheme.onPrimaryContainer, 64), 1f);
        } else if (loggedIn) {
            portrait.setLabel(resolveInitials(), scheme.onPrimary, 20f);
        } else {
            portrait.setIcon(M3eIcons.get(activity, M3eIcons.Icon.BARCODE, 28f, scheme.onPrimary), 0.50f);
        }
        int portraitSz = M3eComponents.dp(activity, land ? 52 : 64);
        top.addView(portrait, M3eComponents.marginLp(
                portraitSz, portraitSz,
                0, 0, M3eComponents.dp(activity, land ? 12 : 14), 0));

        LinearLayout info = M3eComponents.col(activity);
        TextView titleTv = M3eTypography.text(
                activity,
                loggedIn ? resolveDisplayName(vi) : TdtuM3eStrings.get("campus_tile_student_id"),
                M3eTypography.Role.TITLE_LARGE,
                scheme.onPrimaryContainer
        );
        titleTv.setMaxLines(1);
        titleTv.setEllipsize(TextUtils.TruncateAt.END);
        info.addView(titleTv);

        String subLine = loggedIn
                ? (resolveMssv().isEmpty()
                ? TdtuM3eStrings.get("campus_tile_student_id_sub")
                : resolveMssv() + (profile != null && !profile.className.isEmpty()
                ? " · " + profile.className : ""))
                : TdtuM3eStrings.get("login_required_sub");
        TextView subTv = M3eTypography.tabularText(
                activity, subLine, M3eTypography.Role.BODY_MEDIUM,
                M3eColorScheme.withAlpha(scheme.onPrimaryContainer, 210));
        subTv.setMaxLines(2);
        info.addView(subTv, M3eComponents.marginLp(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                0, M3eComponents.dp(activity, 3), 0, 0));
        top.addView(info, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        card.addView(top, M3eComponents.matchWrap());

        // Bottom strip: mini crisp barcode preview on physical #FFFFFF + "Mở thẻ SV" pill
        LinearLayout bottom = M3eComponents.hRow(activity);
        bottom.setGravity(Gravity.CENTER_VERTICAL);

        FrameLayout barcodeStrip = new FrameLayout(activity);
        barcodeStrip.setBackground(M3eShapes.roundedRect(activity, PASS_BG, 14f));
        barcodeStrip.setPadding(
                M3eComponents.dp(activity, 8), M3eComponents.dp(activity, 6),
                M3eComponents.dp(activity, 8), M3eComponents.dp(activity, 6));
        M3eComponents.ExpressiveBarcodeView miniBarcode = new M3eComponents.ExpressiveBarcodeView(activity);
        miniBarcode.setShowLabel(false);
        String previewCode = (loggedIn && !resolveMssv().isEmpty()) ? resolveMssv() : "TDTU2025";
        miniBarcode.setValue(previewCode);
        barcodeStrip.addView(miniBarcode, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, M3eComponents.dp(activity, 34)));
        bottom.addView(barcodeStrip, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        bottom.addView(M3eComponents.hSpacer(activity, 12));

        TextView openPill = M3eTypography.text(
                activity,
                vi ? (loggedIn ? "Mở thẻ SV" : "Đăng nhập")
                        : (loggedIn ? "Open ID" : "Sign in"),
                M3eTypography.Role.LABEL_LARGE,
                scheme.onPrimary
        );
        openPill.setGravity(Gravity.CENTER);
        openPill.setMinimumHeight(M3eComponents.dp(activity, 48));
        openPill.setPadding(
                M3eComponents.dp(activity, 18), M3eComponents.dp(activity, 10),
                M3eComponents.dp(activity, 18), M3eComponents.dp(activity, 10));
        openPill.setBackground(M3eShapes.pill(scheme.primary));
        bottom.addView(openPill, M3eComponents.wrapWrap());

        card.addView(bottom, M3eComponents.marginLp(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                0, M3eComponents.dp(activity, land ? 12 : 16), 0, 0));
        return card;
    }

    private View buildHubTuitionCard(boolean vi, boolean loggedIn) {
        boolean land = M3eComponents.isCompactLandscape(activity);
        LinearLayout card = M3eComponents.col(activity);
        card.setMinimumHeight(M3eComponents.dp(activity, land ? 128 : 148));
        int pad = M3eComponents.dp(activity, land ? 12 : 16);
        card.setPadding(pad, pad, pad, pad);
        card.setBackground(new RippleDrawable(
                ColorStateList.valueOf(M3eColorScheme.withAlpha(scheme.onTertiaryContainer, 30)),
                M3eShapes.roundedRect(activity, scheme.tertiaryContainer, 28f),
                M3eShapes.roundedRect(activity, Color.WHITE, 28f)
        ));
        card.setClickable(true);
        card.setFocusable(true);
        M3eMotion.attachSpringPress(card, 0.96f);
        card.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openTuition();
            }
        });

        M3eShapes.ExpressiveShapeView badge = new M3eShapes.ExpressiveShapeView(
                activity, M3eShapes.ShapeType.ARCH, scheme.tertiary);
        badge.setIcon(M3eIcons.get(activity, M3eIcons.Icon.WALLET, 22f, scheme.onTertiary), 0.48f);
        card.addView(badge, M3eComponents.marginLp(
                M3eComponents.dp(activity, 48), M3eComponents.dp(activity, 48),
                0, 0, 0, M3eComponents.dp(activity, 14)));

        card.addView(M3eTypography.text(
                activity,
                TdtuM3eStrings.get("campus_tile_tuition"),
                M3eTypography.Role.TITLE_MEDIUM,
                scheme.onTertiaryContainer
        ));

        String value;
        if (!loggedIn) {
            value = TdtuM3eStrings.get("campus_tile_tuition_sub");
        } else if (tuitionSummary != null && tuitionSummary.hasRecord) {
            if (tuitionSummary.remainingAmount < -0.5) {
                value = TdtuM3eStrings.format("tuition_hub_credit_fmt", formatVnd(Math.abs(tuitionSummary.remainingAmount)));
            } else if (Math.abs(tuitionSummary.remainingAmount) <= 0.5) {
                value = TdtuM3eStrings.get("tuition_status_paid");
            } else {
                value = formatVnd(tuitionSummary.remainingAmount);
            }
        } else {
            value = TdtuM3eStrings.get("campus_tile_tuition_sub");
        }
        TextView valTv = M3eTypography.tabularText(
                activity, value, M3eTypography.Role.BODY_MEDIUM,
                M3eColorScheme.withAlpha(scheme.onTertiaryContainer, 215));
        valTv.setMaxLines(2);
        valTv.setEllipsize(TextUtils.TruncateAt.END);
        card.addView(valTv, M3eComponents.marginLp(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                0, M3eComponents.dp(activity, 4), 0, 0));
        return card;
    }

    private View buildHubDrlCard(boolean vi, boolean loggedIn) {
        boolean land = M3eComponents.isCompactLandscape(activity);
        LinearLayout card = M3eComponents.col(activity);
        card.setMinimumHeight(M3eComponents.dp(activity, land ? 128 : 148));
        int pad = M3eComponents.dp(activity, land ? 12 : 16);
        card.setPadding(pad, pad, pad, pad);
        card.setBackground(new RippleDrawable(
                ColorStateList.valueOf(M3eColorScheme.withAlpha(scheme.onSecondaryContainer, 30)),
                M3eShapes.roundedRect(activity, scheme.secondaryContainer, 28f),
                M3eShapes.roundedRect(activity, Color.WHITE, 28f)
        ));
        card.setClickable(true);
        card.setFocusable(true);
        M3eMotion.attachSpringPress(card, 0.96f);
        card.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openDrl();
            }
        });

        LinearLayout top = M3eComponents.hRow(activity);
        M3eShapes.ExpressiveShapeView badge = new M3eShapes.ExpressiveShapeView(
                activity, M3eShapes.ShapeType.SUNNY, scheme.secondary);
        if (loggedIn && drlBundle != null) {
            badge.setLabel(formatScore(drlBundle.totalScore), scheme.onSecondary, 16f);
        } else {
            badge.setIcon(M3eIcons.get(activity, M3eIcons.Icon.TROPHY, 22f, scheme.onSecondary), 0.48f);
        }
        top.addView(badge, new LinearLayout.LayoutParams(
                M3eComponents.dp(activity, 52), M3eComponents.dp(activity, 52)));
        card.addView(top, M3eComponents.marginLp(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                0, 0, 0, M3eComponents.dp(activity, 10)));

        card.addView(M3eTypography.text(
                activity,
                TdtuM3eStrings.get("campus_tile_drl"),
                M3eTypography.Role.TITLE_MEDIUM,
                scheme.onSecondaryContainer
        ));

        String sub;
        if (loggedIn && drlBundle != null) {
            String rating = M3eDrlRenderer.resolveDrlRating(drlBundle, vi);
            sub = !rating.isEmpty()
                    ? rating
                    : formatScore(drlBundle.totalScore) + " / 100";
        } else {
            sub = TdtuM3eStrings.get("campus_tile_drl_sub");
        }
        TextView subTv = M3eTypography.tabularText(
                activity, sub, M3eTypography.Role.BODY_MEDIUM,
                M3eColorScheme.withAlpha(scheme.onSecondaryContainer, 215));
        subTv.setMaxLines(2);
        subTv.setEllipsize(TextUtils.TruncateAt.END);
        card.addView(subTv, M3eComponents.marginLp(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                0, M3eComponents.dp(activity, 4), 0, 0));
        return card;
    }

    private View buildToolRow(M3eIcons.Icon icon, String title, String subtitle, int iconTint) {
        return buildToolRow(icon, title, subtitle, scheme.onSurface, iconTint);
    }

    private View buildToolRow(M3eIcons.Icon icon, String title, String subtitle, int titleColor, int iconTint) {
        LinearLayout row = M3eComponents.hRow(activity);
        row.setMinimumHeight(M3eComponents.dp(activity, 64));
        row.setPadding(
                M3eComponents.dp(activity, 16), M3eComponents.dp(activity, 12),
                M3eComponents.dp(activity, 14), M3eComponents.dp(activity, 12));

        ImageView iv = new ImageView(activity);
        iv.setImageDrawable(M3eIcons.get(activity, icon, 22f, iconTint));
        row.addView(iv, M3eComponents.marginLp(
                M3eComponents.dp(activity, 22), M3eComponents.dp(activity, 22),
                0, 0, M3eComponents.dp(activity, 14), 0));

        LinearLayout textCol = M3eComponents.col(activity);
        textCol.addView(M3eTypography.text(activity, title, M3eTypography.Role.TITLE_SMALL, titleColor));
        textCol.addView(M3eTypography.text(activity, subtitle, M3eTypography.Role.BODY_SMALL, scheme.onSurfaceVariant),
                M3eComponents.marginLp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                        0, M3eComponents.dp(activity, 2), 0, 0));
        row.addView(textCol, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        ImageView chevron = new ImageView(activity);
        chevron.setImageDrawable(M3eIcons.get(activity, M3eIcons.Icon.CHEVRON_RIGHT, 20f, scheme.onSurfaceVariant));
        row.addView(chevron, M3eComponents.marginLp(
                M3eComponents.dp(activity, 20), M3eComponents.dp(activity, 20),
                M3eComponents.dp(activity, 8), 0, 0, 0));
        return row;
    }

    private void showSignOutConfirmation() {
        M3eComponents.showM3eConfirmSheet(
                activity,
                scheme,
                TdtuM3eStrings.get("logout_confirm_title"),
                TdtuM3eStrings.get("logout_confirm_msg"),
                TdtuM3eStrings.get("logout_action"),
                TdtuM3eStrings.get("cancel"),
                true,
                new Runnable() {
                    @Override
                    public void run() {
                        TdtuM3eApiClient api = TdtuM3eApiClient.getInstance(activity);
                        api.logout(null);
                        try {
                            CookieManager cm = CookieManager.getInstance();
                            cm.removeAllCookies(null);
                            cm.flush();
                        } catch (Throwable ignored) {
                        }
                        if (portalWebView != null) {
                            try {
                                portalWebView.clearCache(true);
                                portalWebView.clearHistory();
                            } catch (Throwable ignored) {
                            }
                        }
                        try {
                            WebStorage.getInstance().deleteAllData();
                        } catch (Throwable ignored) {
                        }
                        resetForAccountChange();
                        if (accountCallback != null) {
                            accountCallback.onSignedOut();
                        }
                    }
                }
        );
    }

    // -------------------------------------------------------------------------
    // SUB-SCREEN 1: Digital Student ID Wallet Pass (#FFFFFF protected card)
    // -------------------------------------------------------------------------

    private void renderIdPass() {
        if (subContainer == null) {
            return;
        }
        qrCountdownView = null;
        subContainer.setBackgroundColor(scheme.background);

        boolean vi = TdtuM3eStrings.isVietnamese();
        LinearLayout content = createSubScrollContent(
                TdtuM3eStrings.get("id_pass_title"),
                createHeaderIconBtn(
                        M3eIcons.Icon.BRIGHTNESS,
                        TdtuM3eStrings.get("id_pass_brightness_hint"),
                        new View.OnClickListener() {
                            @Override
                            public void onClick(View v) {
                                toggleBrightnessBoost();
                            }
                        }
                )
        );

        // Connected toggle: Barcode | Dynamic QR
        M3eComponents.ConnectedButtonGroup toggle = new M3eComponents.ConnectedButtonGroup(activity, scheme);
        toggle.setItems(
                Arrays.asList(
                        TdtuM3eStrings.get("id_pass_barcode_tab"),
                        vi ? "QR động" : "Dynamic QR"
                ),
                Arrays.asList(M3eIcons.Icon.BARCODE, M3eIcons.Icon.QR)
        );
        toggle.setSelectedIndex(idPassCodeMode, false);
        toggle.setOnSelectedListener(new M3eComponents.ConnectedButtonGroup.OnItemSelected() {
            @Override
            public void onSelected(int index, String label) {
                idPassCodeMode = index;
                if (index == 1) {
                    syncOrRefreshDynamicQr();
                } else {
                    stopQrTimer();
                }
                renderIdPass();
            }
        });
        content.addView(toggle, M3eComponents.marginLp(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                0, 0, 0, M3eComponents.dp(activity, 16)));

        M3eClassicStudentIdCard.CardFields fields = M3eClassicStudentIdCard.resolveCardFields(
                profile,
                resolveDisplayName(vi),
                resolveMssv(),
                resolveInitials()
        );

        View optionalQrSlot = null;
        if (idPassCodeMode == 1) {
            LinearLayout qrSlot = M3eComponents.col(activity);

            FrameLayout qrWrap = new FrameLayout(activity);
            qrWrap.setBackgroundColor(PASS_BG);
            int qrSize = M3eComponents.dp(activity, 196);
            if (qrLoading) {
                M3eComponents.MorphingLoadingView loader = new M3eComponents.MorphingLoadingView(activity);
                loader.setColors(0xFFDBEAFE, PASS_ACCENT);
                FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                        M3eComponents.dp(activity, 56), M3eComponents.dp(activity, 56));
                lp.gravity = Gravity.CENTER;
                qrWrap.addView(loader, lp);
            } else if (qrPayload != null && !qrPayload.rawPayload.isEmpty()) {
                M3eComponents.ExpressiveQrView qrView = new M3eComponents.ExpressiveQrView(activity);
                qrView.setQuietZoneModules(3);
                qrView.setValue(qrPayload.rawPayload, true);
                FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(qrSize, qrSize);
                lp.gravity = Gravity.CENTER;
                qrWrap.addView(qrView, lp);
            } else {
                TextView errTv = M3eTypography.text(
                        activity,
                        !qrError.isEmpty() ? qrError : TdtuM3eStrings.get("id_pass_qr_error"),
                        M3eTypography.Role.BODY_MEDIUM,
                        PASS_MUTED
                );
                errTv.setMinimumHeight(M3eComponents.dp(activity, 48));
                errTv.setPadding(M3eComponents.dp(activity, 12), M3eComponents.dp(activity, 8),
                        M3eComponents.dp(activity, 12), M3eComponents.dp(activity, 8));
                errTv.setGravity(Gravity.CENTER);
                errTv.setClickable(true);
                errTv.setFocusable(true);
                errTv.setBackground(new RippleDrawable(
                        ColorStateList.valueOf(M3eColorScheme.withAlpha(PASS_ACCENT, 28)),
                        null,
                        M3eShapes.roundedRect(activity, Color.WHITE, 16f)
                ));
                errTv.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        loadDynamicQr();
                    }
                });
                qrWrap.addView(errTv, new FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.CENTER));
            }
            qrSlot.addView(qrWrap, M3eComponents.marginLp(
                    ViewGroup.LayoutParams.MATCH_PARENT, qrSize,
                    0, 0, 0, M3eComponents.dp(activity, 12)));

            // Countdown + refresh row
            LinearLayout qrMeta = M3eComponents.hRow(activity);
            qrMeta.setGravity(Gravity.CENTER);
            TextView cdTv = M3eTypography.tabularText(
                    activity, formatQrCountdownLabel(vi), M3eTypography.Role.LABEL_MEDIUM, PASS_MUTED);
            qrCountdownView = cdTv;
            qrMeta.addView(cdTv, M3eComponents.marginLp(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                    0, 0, M3eComponents.dp(activity, 12), 0));
            TextView refreshBtn = M3eTypography.text(
                    activity, TdtuM3eStrings.get("id_pass_qr_refresh"), M3eTypography.Role.LABEL_LARGE, PASS_ACCENT);
            refreshBtn.setMinimumHeight(M3eComponents.dp(activity, 48));
            refreshBtn.setGravity(Gravity.CENTER);
            refreshBtn.setPadding(M3eComponents.dp(activity, 14), 0, M3eComponents.dp(activity, 14), 0);
            refreshBtn.setClickable(true);
            refreshBtn.setFocusable(true);
            refreshBtn.setBackground(new RippleDrawable(
                    ColorStateList.valueOf(M3eColorScheme.withAlpha(PASS_ACCENT, 28)),
                    null,
                    M3eShapes.pill(Color.WHITE)
            ));
            refreshBtn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    loadDynamicQr();
                }
            });
            qrMeta.addView(refreshBtn, M3eComponents.wrapWrap());
            qrSlot.addView(qrMeta, M3eComponents.matchWrap());

            optionalQrSlot = qrSlot;
        }

        android.util.DisplayMetrics dm = activity.getResources().getDisplayMetrics();
        int railPx = (M3eComponents.shouldUseNavigationRail(activity) && !isFullScreenSubScreen())
                ? M3eComponents.dp(activity, M3eNavigationRail.RAIL_WIDTH_DP)
                : 0;
        int containerW = (subContainer != null && subContainer.getWidth() > 0)
                ? subContainer.getWidth()
                : (dm.widthPixels - railPx);
        boolean isLandscape = dm.widthPixels > dm.heightPixels;
        int availableWidth = Math.max(0, containerW - M3eComponents.dp(activity, 32));
        int targetCardWidthPx = isLandscape
                ? Math.min(availableWidth, M3eComponents.dp(activity, 440))
                : availableWidth;

        // Classic pure #FFFFFF physical Student ID card (NEVER masked by Me-tab privacy toggle)
        LinearLayout passCard = M3eClassicStudentIdCard.buildClassicCard(
                activity, fields, avatarBitmap, optionalQrSlot, targetCardWidthPx);

        int cardWidth = isLandscape
                ? targetCardWidthPx
                : ViewGroup.LayoutParams.MATCH_PARENT;
        LinearLayout.LayoutParams cardLp = M3eComponents.marginLp(
                cardWidth,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                0, 0, 0, M3eComponents.dp(activity, idPassCodeMode == 0 ? 10 : 16)
        );
        if (isLandscape) {
            cardLp.gravity = Gravity.CENTER_HORIZONTAL;
        }
        content.addView(passCard, cardLp);

        if (idPassCodeMode == 0) {
            TextView hint = M3eTypography.text(
                    activity,
                    TdtuM3eStrings.get("id_pass_offline_hint"),
                    M3eTypography.Role.LABEL_SMALL,
                    scheme.onSurfaceVariant
            );
            hint.setGravity(Gravity.CENTER);
            content.addView(hint, M3eComponents.marginLp(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                    0, 0, 0, M3eComponents.dp(activity, 16)));
        }

        // Action row: Brightness boost + Copy MSSV
        LinearLayout utilRow = M3eComponents.hRow(activity);
        TextView brightBtn = createPillBtn(
                brightnessBoosted
                        ? (vi ? "Độ sáng: Tối đa" : "Brightness: Max")
                        : (vi ? "Tăng độ sáng" : "Boost brightness"),
                brightnessBoosted ? scheme.tertiaryContainer : scheme.surfaceContainerHigh,
                brightnessBoosted ? scheme.onTertiaryContainer : scheme.onSurface,
                new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        toggleBrightnessBoost();
                    }
                }
        );
        utilRow.addView(brightBtn, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        utilRow.addView(M3eComponents.hSpacer(activity, 10));
        TextView copyBtn = createPillBtn(
                TdtuM3eStrings.get("id_pass_copy_mssv"),
                scheme.surfaceContainerHigh,
                scheme.onSurface,
                new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        copyText(resolveMssv());
                    }
                }
        );
        utilRow.addView(copyBtn, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        content.addView(utilRow, M3eComponents.marginLp(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                0, 0, 0, M3eComponents.dp(activity, 12)));

        // Primary pill button: Quét QR điểm danh (Camera) -> Classic Flutter
        TextView scanBtn = createPillBtn(
                vi ? "Quét QR điểm danh (Camera)" : "Scan Attendance QR (Camera)",
                scheme.primary,
                scheme.onPrimary,
                new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        restoreWindowBrightness();
                        if (hostActions != null) {
                            hostActions.openQrScanner();
                        }
                    }
                }
        );
        scanBtn.setMinimumHeight(M3eComponents.dp(activity, 54));
        content.addView(scanBtn, M3eComponents.matchWrap());
    }

    private String formatQrCountdownLabel(boolean vi) {
        if (qrPayload != null && qrCountdownSec > 0) {
            return vi ? ("Hết hạn sau " + qrCountdownSec + "s") : ("Refreshes in " + qrCountdownSec + "s");
        }
        return TdtuM3eStrings.get("id_pass_qr_refresh");
    }

    private void loadDynamicQr() {
        if (qrLoading) {
            return;
        }
        final int gen = dataGeneration;
        final int qGen = ++qrGen;
        qrLoading = true;
        qrError = "";
        if (mode == MODE_ID_PASS) {
            renderIdPass();
        }
        TdtuM3eApiClient.getInstance(activity).getMyQr(new TdtuM3eApiClient.Callback<ApiResult<QrPayload>>() {
            @Override
            public void onResult(ApiResult<QrPayload> result) {
                if (gen != dataGeneration || qGen != qrGen) {
                    return;
                }
                qrLoading = false;
                if (result != null && result.ok && result.data != null && !result.data.rawPayload.isEmpty()) {
                    qrPayload = result.data;
                    qrGeneratedAtMs = System.currentTimeMillis();
                    qrCountdownSec = QR_TTL_SECONDS;
                    startQrTimer();
                } else if (result != null && result.unauthorized401) {
                    handleUnauthorized();
                    qrError = TdtuM3eStrings.get("error_unauthorized");
                } else {
                    qrError = (result != null && !result.errorMessage.isEmpty())
                            ? result.errorMessage : TdtuM3eStrings.get("id_pass_qr_error");
                }
                if (mode == MODE_ID_PASS) {
                    renderIdPass();
                }
            }
        });
    }

    private int computeRemainingQrSeconds() {
        if (qrPayload == null || qrGeneratedAtMs <= 0L) {
            return 0;
        }
        long elapsedSec = Math.max(0L, (System.currentTimeMillis() - qrGeneratedAtMs) / 1000L);
        long rem = QR_TTL_SECONDS - elapsedSec;
        return rem > 0L ? (int) rem : 0;
    }

    private void syncOrRefreshDynamicQr() {
        if (qrLoading) {
            return;
        }
        int rem = computeRemainingQrSeconds();
        if (qrPayload == null || rem <= 0) {
            loadDynamicQr();
        } else {
            qrCountdownSec = rem;
            if (qrCountdownView != null) {
                qrCountdownView.setText(formatQrCountdownLabel(TdtuM3eStrings.isVietnamese()));
            }
            startQrTimer();
        }
    }

    private void startQrTimer() {
        stopQrTimer();
        qrTickRunnable = new Runnable() {
            @Override
            public void run() {
                if (mode != MODE_ID_PASS || idPassCodeMode != 1) {
                    return;
                }
                int rem = computeRemainingQrSeconds();
                qrCountdownSec = rem;
                if (rem > 0) {
                    if (qrCountdownView != null) {
                        qrCountdownView.setText(formatQrCountdownLabel(TdtuM3eStrings.isVietnamese()));
                    }
                    mainHandler.postDelayed(this, 1000L);
                } else {
                    loadDynamicQr();
                }
            }
        };
        mainHandler.postDelayed(qrTickRunnable, 1000L);
    }

    private void stopQrTimer() {
        if (qrTickRunnable != null) {
            mainHandler.removeCallbacks(qrTickRunnable);
            qrTickRunnable = null;
        }
    }

    private void toggleBrightnessBoost() {
        if (brightnessBoosted) {
            restoreWindowBrightness();
        } else {
            brightnessBoosted = true;
            applyWindowBrightness(1.0f);
            if (hostActions != null) {
                hostActions.showToast(TdtuM3eStrings.get("id_pass_brightness_hint"));
            }
        }
        if (mode == MODE_ID_PASS) {
            renderIdPass();
        }
    }

    private void applyWindowBrightness(float value) {
        try {
            Window w = activity.getWindow();
            if (w == null) {
                return;
            }
            WindowManager.LayoutParams lp = w.getAttributes();
            if (savedBrightness == null) {
                savedBrightness = lp.screenBrightness;
            }
            lp.screenBrightness = value;
            w.setAttributes(lp);
        } catch (Throwable ignored) {
        }
    }

    private void restoreWindowBrightness() {
        if (savedBrightness != null) {
            try {
                Window w = activity.getWindow();
                if (w != null) {
                    WindowManager.LayoutParams lp = w.getAttributes();
                    lp.screenBrightness = savedBrightness;
                    w.setAttributes(lp);
                }
            } catch (Throwable ignored) {
            }
            savedBrightness = null;
        }
        brightnessBoosted = false;
    }

    // -------------------------------------------------------------------------
    // SUB-SCREEN 2: Tuition & Account Ledger
    // -------------------------------------------------------------------------

    private void renderTuition() {
        if (subContainer == null) {
            return;
        }
        subContainer.setBackgroundColor(scheme.background);
        boolean vi = TdtuM3eStrings.isVietnamese();

        LinearLayout content = createSubScrollContent(
                TdtuM3eStrings.get("tuition_title"),
                createHeaderIconBtn(M3eIcons.Icon.REFRESH, TdtuM3eStrings.get("fab_refresh"),
                        new View.OnClickListener() {
                            @Override
                            public void onClick(View v) {
                                loadTuitionData(true);
                            }
                        })
        );

        boolean showingFullError;
        if (tuitionTab == 0) {
            showingFullError = tuitionSummary == null && !tuitionError.isEmpty();
        } else if (tuitionTab == 1) {
            showingFullError = tuitionReceipts.isEmpty()
                    && tuitionPaymentBatches.isEmpty()
                    && tuitionPaymentGuideHtml.isEmpty()
                    && !tuitionError.isEmpty();
        } else {
            showingFullError = accountLedger.isEmpty() && !ledgerError.isEmpty();
        }
        String activeStaleError = (tuitionTab == 2) ? ledgerStaleError : tuitionStaleError;
        if (!activeStaleError.isEmpty() && !showingFullError) {
            View banner = M3eScreenKit.buildStaleHintBanner(
                    activity, scheme, activeStaleError,
                    new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            loadTuitionData(true);
                        }
                    });
            if (banner != null) {
                content.addView(banner, M3eComponents.marginLp(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                        0, 0, 0, M3eComponents.dp(activity, 12)));
            }
        }

        M3eTuitionRenderer.TuitionViewState state = new M3eTuitionRenderer.TuitionViewState(
                tuitionTab,
                loadingTuition,
                tuitionError,
                ledgerError,
                selectedTuitionTerm,
                tuitionSummary,
                tuitionDetails,
                tuitionUnbilled,
                tuitionReceipts,
                tuitionPaymentGuideHtml,
                tuitionPaymentBatches,
                accountLedger
        );
        tuitionRenderer.render(activity, scheme, content, vi, state, new M3eTuitionRenderer.Callbacks() {
            @Override
            public void onTabChanged(int tab) {
                tuitionTab = tab;
                savedSubScrollY = 0;
                renderTuition();
            }

            @Override
            public void onPickTerm() {
                openTuitionTermPicker();
            }

            @Override
            public void onRetry() {
                loadTuitionData(true);
            }

            @Override
            public void onCopyText(String text, String label) {
                copyText(label, text);
            }

            @Override
            public void onOpenPortalUrl(String url) {
                openPortalWebView(TdtuM3eStrings.get("tuition_title"), url);
            }
        });
    }

    private void loadTuitionData(final boolean force) {
        if (loadingTuition && !force) {
            return;
        }
        final int acctGen = dataGeneration;
        final int tGen = ++tuitionGen;
        loadingTuition = true;
        tuitionError = "";
        ledgerError = "";
        tuitionStaleError = "";
        ledgerStaleError = "";
        final boolean[] toastShown = new boolean[]{false};
        if (mode == MODE_TUITION && tuitionSummary == null && accountLedger.isEmpty()) {
            renderTuition();
        }
        final TdtuM3eApiClient client = TdtuM3eApiClient.getInstance(activity);
        client.getAccountLedger(force, new TdtuM3eApiClient.Callback<ApiResult<List<AccountTxItem>>>() {
            @Override
            public void onResult(ApiResult<List<AccountTxItem>> result) {
                if (acctGen != dataGeneration || tGen != tuitionGen) {
                    return;
                }
                if (result != null && result.ok && result.data != null) {
                    accountLedger = new ArrayList<>(result.data);
                    ledgerError = "";
                    recordTuitionStale(result, force, toastShown, true);
                } else if (result != null && result.unauthorized401) {
                    ledgerError = TdtuM3eStrings.get("error_unauthorized");
                } else {
                    ledgerError = (result != null && !result.errorMessage.isEmpty())
                            ? result.errorMessage : TdtuM3eStrings.get("error_generic");
                }
                if (mode == MODE_TUITION) {
                    scheduleTuitionRender();
                }
            }
        });
        client.getTuitionTerms(force, new TdtuM3eApiClient.Callback<ApiResult<List<TermData>>>() {
            @Override
            public void onResult(ApiResult<List<TermData>> result) {
                if (acctGen != dataGeneration || tGen != tuitionGen) {
                    return;
                }
                if (result == null || !result.ok || result.data == null || result.data.isEmpty()) {
                    loadingTuition = false;
                    boolean hasCached = tuitionSummary != null
                            || !tuitionDetails.isEmpty()
                            || !tuitionReceipts.isEmpty()
                            || !tuitionUnbilled.isEmpty()
                            || !tuitionPaymentBatches.isEmpty()
                            || !tuitionPaymentGuideHtml.isEmpty()
                            || !accountLedger.isEmpty();
                    if (result != null && result.unauthorized401) {
                        handleUnauthorized();
                        tuitionError = TdtuM3eStrings.get("error_unauthorized");
                    } else if (result != null && !result.ok) {
                        tuitionError = !result.errorMessage.isEmpty()
                                ? result.errorMessage : TdtuM3eStrings.get("error_generic");
                        if (force && hasCached && mode == MODE_TUITION && !toastShown[0] && hostActions != null) {
                            toastShown[0] = true;
                            hostActions.showToast(tuitionError);
                        }
                    } else {
                        tuitionError = TdtuM3eStrings.get("tuition_empty_summary");
                    }
                    if (mode == MODE_TUITION) {
                        scheduleTuitionRender();
                    }
                    return;
                }
                recordTuitionStale(result, force, toastShown);
                tuitionTerms = new ArrayList<>(result.data);
                if (selectedTuitionTerm == null) {
                    selectedTuitionTerm = M3eScreenKit.pickActiveTerm(tuitionTerms);
                }
                loadSelectedTuitionTerm(force, acctGen, tGen, toastShown);
            }
        });
    }

    private void recordTuitionCallError(
            ApiResult<?> r,
            boolean[] hadError,
            boolean[] unauthorizedSeen,
            String[] firstError
    ) {
        hadError[0] = true;
        if (r != null && r.unauthorized401) {
            if (!unauthorizedSeen[0]) {
                unauthorizedSeen[0] = true;
                handleUnauthorized();
            }
            if (firstError[0].isEmpty()) {
                firstError[0] = TdtuM3eStrings.get("error_unauthorized");
            }
        } else if (firstError[0].isEmpty()) {
            firstError[0] = (r != null && !r.errorMessage.isEmpty())
                    ? r.errorMessage : TdtuM3eStrings.get("error_generic");
        }
    }

    private void recordTuitionStale(ApiResult<?> r, boolean force, boolean[] toastShown) {
        recordTuitionStale(r, force, toastShown, false);
    }

    private void recordTuitionStale(ApiResult<?> r, boolean force, boolean[] toastShown, boolean isLedger) {
        if (r != null && r.isStaleFallback()) {
            if (isLedger) {
                ledgerStaleError = r.staleError;
            } else {
                tuitionStaleError = r.staleError;
            }
            if (force && !toastShown[0] && mode == MODE_TUITION && hostActions != null) {
                toastShown[0] = true;
                hostActions.showToast(r.staleError);
            }
        }
    }

    private void loadSelectedTuitionTerm(
            final boolean force, final int acctGen, final int tGen, final boolean[] toastShown
    ) {
        if (selectedTuitionTerm == null) {
            loadingTuition = false;
            return;
        }
        final String termId = selectedTuitionTerm.termId;
        final TdtuM3eModels.TermPeriodInfo period = TdtuM3eModels.parseTermPeriod(selectedTuitionTerm);
        final String hocKy = period.part > 0 ? String.valueOf(period.part) : "";
        final String year = selectedTuitionTerm.year;
        final TdtuM3eApiClient client = TdtuM3eApiClient.getInstance(activity);
        final int[] remaining = new int[]{5};
        final boolean[] slotDone = new boolean[5];
        final boolean[] hadError = new boolean[]{false};
        final boolean[] unauthorizedSeen = new boolean[]{false};
        final String[] firstError = new String[]{""};
        final Runnable finishCheck = new Runnable() {
            @Override
            public void run() {
                if (acctGen != dataGeneration || tGen != tuitionGen) {
                    return;
                }
                if (remaining[0] <= 0) {
                    loadingTuition = false;
                    if (hadError[0]) {
                        boolean hasAnyData = tuitionSummary != null
                                || !tuitionDetails.isEmpty()
                                || !tuitionUnbilled.isEmpty()
                                || !tuitionReceipts.isEmpty()
                                || !tuitionPaymentBatches.isEmpty();
                        if (!hasAnyData) {
                            tuitionError = firstError[0];
                        } else if (force && !unauthorizedSeen[0] && !toastShown[0]
                                && mode == MODE_TUITION && hostActions != null) {
                            toastShown[0] = true;
                            hostActions.showToast(firstError[0]);
                        }
                    }
                }
                if (mode == MODE_TUITION) {
                    scheduleTuitionRender();
                }
            }
        };
        client.getTuitionSummary(termId, force, new TdtuM3eApiClient.Callback<ApiResult<TuitionSummaryData>>() {
            @Override
            public void onResult(ApiResult<TuitionSummaryData> r) {
                if (acctGen != dataGeneration || tGen != tuitionGen) {
                    return;
                }
                if (r != null && r.ok) {
                    tuitionSummary = r.data;
                    recordTuitionStale(r, force, toastShown);
                } else {
                    recordTuitionCallError(r, hadError, unauthorizedSeen, firstError);
                }
                markTuitionSlotDone(0, slotDone, remaining, r, finishCheck);
            }
        });
        client.getTuitionDetails(termId, force, new TdtuM3eApiClient.Callback<ApiResult<List<TuitionDetailItem>>>() {
            @Override
            public void onResult(ApiResult<List<TuitionDetailItem>> r) {
                if (acctGen != dataGeneration || tGen != tuitionGen) {
                    return;
                }
                if (r != null && r.ok && r.data != null) {
                    tuitionDetails = new ArrayList<>(r.data);
                    recordTuitionStale(r, force, toastShown);
                } else if (r == null || !r.ok) {
                    recordTuitionCallError(r, hadError, unauthorizedSeen, firstError);
                }
                markTuitionSlotDone(1, slotDone, remaining, r, finishCheck);
            }
        });
        client.getTuitionPaymentsBundle(termId, force, new TdtuM3eApiClient.Callback<ApiResult<TuitionPaymentsData>>() {
            @Override
            public void onResult(ApiResult<TuitionPaymentsData> r) {
                if (acctGen != dataGeneration || tGen != tuitionGen) {
                    return;
                }
                if (r != null && r.ok && r.data != null) {
                    tuitionReceipts = new ArrayList<>(r.data.receipts);
                    tuitionPaymentGuideHtml = r.data.paymentGuideHtml;
                    recordTuitionStale(r, force, toastShown);
                } else if (r == null || !r.ok) {
                    recordTuitionCallError(r, hadError, unauthorizedSeen, firstError);
                }
                markTuitionSlotDone(2, slotDone, remaining, r, finishCheck);
            }
        });
        client.getTuitionUnbilled(termId, hocKy, year, force, new TdtuM3eApiClient.Callback<ApiResult<List<UnbilledCourseItem>>>() {
            @Override
            public void onResult(ApiResult<List<UnbilledCourseItem>> r) {
                if (acctGen != dataGeneration || tGen != tuitionGen) {
                    return;
                }
                if (r != null && r.ok && r.data != null) {
                    tuitionUnbilled = new ArrayList<>(r.data);
                    recordTuitionStale(r, force, toastShown);
                } else if (r == null || !r.ok) {
                    recordTuitionCallError(r, hadError, unauthorizedSeen, firstError);
                }
                markTuitionSlotDone(3, slotDone, remaining, r, finishCheck);
            }
        });
        client.getTuitionPaymentBatches(termId, year, force, new TdtuM3eApiClient.Callback<ApiResult<List<PaymentBatchItem>>>() {
            @Override
            public void onResult(ApiResult<List<PaymentBatchItem>> r) {
                if (acctGen != dataGeneration || tGen != tuitionGen) {
                    return;
                }
                if (r != null && r.ok && r.data != null) {
                    tuitionPaymentBatches = new ArrayList<>(r.data);
                    recordTuitionStale(r, force, toastShown);
                } else if (r == null || !r.ok) {
                    recordTuitionCallError(r, hadError, unauthorizedSeen, firstError);
                }
                markTuitionSlotDone(4, slotDone, remaining, r, finishCheck);
            }
        });
    }

    private static void markTuitionSlotDone(
            int slot,
            boolean[] slotDone,
            int[] remaining,
            ApiResult<?> r,
            Runnable finishCheck
    ) {
        if (!slotDone[slot]) {
            slotDone[slot] = true;
            remaining[0]--;
        }
        finishCheck.run();
    }

    private void openTuitionTermPicker() {
        if (tuitionTerms.isEmpty()) {
            return;
        }
        boolean vi = TdtuM3eStrings.isVietnamese();
        List<M3eComponents.SheetOption> opts = new ArrayList<>();
        for (TermData t : tuitionTerms) {
            opts.add(new M3eComponents.SheetOption(t.termId, localizeTermLabel(t.displayName, vi), t.year));
        }
        String current = selectedTuitionTerm != null ? selectedTuitionTerm.termId : "";
        M3eComponents.showM3eOptionSheet(
                activity, scheme, TdtuM3eStrings.get("tuition_term_picker"), opts, current,
                new M3eComponents.OnOptionPicked() {
                    @Override
                    public void onPicked(M3eComponents.SheetOption option) {
                        for (TermData t : tuitionTerms) {
                            if (t.termId.equals(option.value)) {
                                selectedTuitionTerm = t;
                                tuitionSummary = null;
                                tuitionDetails.clear();
                                tuitionUnbilled.clear();
                                tuitionReceipts.clear();
                                tuitionPaymentGuideHtml = "";
                                tuitionPaymentBatches.clear();
                                tuitionError = "";
                                tuitionStaleError = "";
                                final int acctGen = dataGeneration;
                                final int tGen = ++tuitionGen;
                                loadingTuition = true;
                                renderTuition();
                                loadSelectedTuitionTerm(true, acctGen, tGen, new boolean[]{false});
                                break;
                            }
                        }
                    }
                }
        );
    }

    // -------------------------------------------------------------------------
    // SUB-SCREEN 3: DRL Training Score
    // -------------------------------------------------------------------------

    private void renderDrl() {
        if (subContainer == null) {
            return;
        }
        drlRenderer.cancelHeroAnimator();
        subContainer.setBackgroundColor(scheme.background);
        boolean vi = TdtuM3eStrings.isVietnamese();

        LinearLayout content = createSubScrollContent(
                TdtuM3eStrings.get("drl_title"),
                createHeaderIconBtn(M3eIcons.Icon.REFRESH, TdtuM3eStrings.get("fab_refresh"),
                        new View.OnClickListener() {
                            @Override
                            public void onClick(View v) {
                                loadDrlData(true);
                            }
                        })
        );
        final ScrollView drlScroll = (subContainer.getChildCount() > 0
                && subContainer.getChildAt(0) instanceof ScrollView)
                ? (ScrollView) subContainer.getChildAt(0) : null;

        if (!drlStaleError.isEmpty() && drlBundle != null) {
            View banner = M3eScreenKit.buildStaleHintBanner(
                    activity, scheme, drlStaleError,
                    new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            loadDrlData(true);
                        }
                    });
            if (banner != null) {
                content.addView(banner, M3eComponents.marginLp(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                        0, 0, 0, M3eComponents.dp(activity, 12)));
            }
        }

        drlRenderer.render(
                activity,
                scheme,
                content,
                drlScroll,
                drlBundle,
                vi,
                loadingDrl,
                drlError,
                selectedDrlTerm,
                new Runnable() {
                    @Override
                    public void run() {
                        openDrlTermPicker();
                    }
                },
                new Runnable() {
                    @Override
                    public void run() {
                        loadDrlData(true);
                    }
                }
        );
    }

    private void loadDrlData(final boolean force) {
        if (loadingDrl && !force) {
            return;
        }
        final int acctGen = dataGeneration;
        final int dGen = ++drlGen;
        loadingDrl = true;
        drlError = "";
        drlStaleError = "";
        if (mode == MODE_DRL && drlBundle == null) {
            renderDrl();
        }
        final TdtuM3eApiClient client = TdtuM3eApiClient.getInstance(activity);
        client.getDrlBundle(selectedDrlTerm, force, new TdtuM3eApiClient.Callback<ApiResult<DrlBundle>>() {
            @Override
            public void onResult(ApiResult<DrlBundle> br) {
                if (acctGen != dataGeneration || dGen != drlGen) {
                    return;
                }
                loadingDrl = false;
                if (br != null && br.ok && br.data != null) {
                    drlTerms = new ArrayList<>(br.data.terms);
                    if (br.data.activeTerm != null) {
                        selectedDrlTerm = br.data.activeTerm;
                    }
                    drlBundle = br.data;
                    drlStaleError = br.isStaleFallback() ? br.staleError : "";
                    if (force && br.isStaleFallback() && mode == MODE_DRL && hostActions != null) {
                        hostActions.showToast(br.staleError);
                    }
                } else if (br != null && br.unauthorized401) {
                    handleUnauthorized();
                    drlError = TdtuM3eStrings.get("error_unauthorized");
                } else {
                    drlError = (br != null && !br.errorMessage.isEmpty())
                            ? br.errorMessage : TdtuM3eStrings.get("drl_empty");
                    if (force && drlBundle != null && mode == MODE_DRL && hostActions != null) {
                        hostActions.showToast(drlError);
                    }
                }
                if (mode == MODE_DRL) {
                    renderDrl();
                }
            }
        });
    }

    private void openDrlTermPicker() {
        if (drlTerms.isEmpty()) {
            return;
        }
        final boolean vi = TdtuM3eStrings.isVietnamese();
        List<M3eComponents.SheetOption> opts = new ArrayList<>();
        for (DrlTermData t : drlTerms) {
            opts.add(new M3eComponents.SheetOption(t.nhhk, t.displayLabel(vi), ""));
        }
        String current = selectedDrlTerm != null ? selectedDrlTerm.nhhk : "";
        M3eComponents.showM3eOptionSheet(
                activity, scheme, TdtuM3eStrings.get("drl_term_picker"), opts, current,
                new M3eComponents.OnOptionPicked() {
                    @Override
                    public void onPicked(M3eComponents.SheetOption option) {
                        for (DrlTermData t : drlTerms) {
                            if (t.nhhk.equals(option.value)) {
                                selectedDrlTerm = t;
                                drlBundle = null;
                                drlStaleError = "";
                                drlRenderer.resetAnimatedTerm();
                                drlRenderer.cancelHeroAnimator();
                                loadDrlData(true);
                                break;
                            }
                        }
                    }
                }
        );
    }

    // -------------------------------------------------------------------------
    // SUB-SCREEN 4: Full Student Profile
    // -------------------------------------------------------------------------

    private void renderFullProfile() {
        if (subContainer == null) {
            return;
        }
        subContainer.setBackgroundColor(scheme.background);
        boolean vi = TdtuM3eStrings.isVietnamese();

        LinearLayout content = createSubScrollContent(
                TdtuM3eStrings.get("profile_title"),
                createHeaderIconBtn(M3eIcons.Icon.REFRESH, TdtuM3eStrings.get("fab_refresh"),
                        new View.OnClickListener() {
                            @Override
                            public void onClick(View v) {
                                loadFullProfileData(true);
                            }
                        })
        );

        M3eComponents.ConnectedButtonGroup tabs = new M3eComponents.ConnectedButtonGroup(activity, scheme);
        tabs.setItems(new String[]{
                vi ? "Học vụ" : "Academic",
                vi ? "Cá nhân" : "Personal",
                vi ? "Gia đình" : "Family",
                vi ? "Quyết định" : "Decisions"
        });
        tabs.setSelectedIndex(profileTab, false);
        tabs.setOnSelectedListener(new M3eComponents.ConnectedButtonGroup.OnItemSelected() {
            @Override
            public void onSelected(int index, String label) {
                profileTab = index;
                renderFullProfile();
            }
        });
        content.addView(tabs, M3eComponents.marginLp(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                0, 0, 0, M3eComponents.dp(activity, 16)));

        if (profile == null && loadingProfile) {
            content.addView(buildLoadingState());
            return;
        }
        if (profile == null) {
            if (!profileError.isEmpty()) {
                content.addView(buildErrorState(profileError, new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        loadFullProfileData(true);
                    }
                }));
            } else {
                content.addView(buildEmptyState(TdtuM3eStrings.get("empty_data")));
            }
            return;
        }

        if (profileTab == 0) {
            M3eComponents.SegmentedListContainer list = new M3eComponents.SegmentedListContainer(activity, scheme);
            addKvRow(list, TdtuM3eStrings.get("profile_mssv"), profile.mssv, true);
            addKvRow(list, TdtuM3eStrings.get("profile_class"), profile.className, true);
            addKvRow(list, TdtuM3eStrings.get("profile_faculty"), profile.faculty, false);
            addKvRow(list, TdtuM3eStrings.get("profile_major"), profile.major, false);
            addKvRow(list, TdtuM3eStrings.get("profile_specialization"), profile.specialization, false);
            addKvRow(list, TdtuM3eStrings.get("profile_system"), profile.educationSystem, false);
            addKvRow(list, TdtuM3eStrings.get("profile_cohort"), profile.cohortYear, true);
            content.addView(list, M3eComponents.matchWrap());

            if (profile.hasDualMajor()) {
                content.addView(sectionHeading(TdtuM3eStrings.get("profile_section_dual_major")));
                M3eComponents.SegmentedListContainer dual = new M3eComponents.SegmentedListContainer(activity, scheme);
                addKvRow(dual, TdtuM3eStrings.get("profile_class"), profile.major2Class, true);
                addKvRow(dual, TdtuM3eStrings.get("profile_faculty"), profile.major2Faculty, false);
                addKvRow(dual, TdtuM3eStrings.get("profile_major"), profile.major2Name, false);
                content.addView(dual, M3eComponents.matchWrap());
            }
        } else if (profileTab == 1) {
            M3eComponents.SegmentedListContainer list = new M3eComponents.SegmentedListContainer(activity, scheme);
            addKvRow(list, TdtuM3eStrings.get("profile_full_name"), profile.fullName, false);
            addKvRow(list, TdtuM3eStrings.get("profile_full_name_en"), profile.fullNameEn, false);
            addKvRow(list, TdtuM3eStrings.get("profile_dob"), profile.dob, true);
            addKvRow(list, TdtuM3eStrings.get("profile_gender"), profile.gender, false);
            addKvRow(list, TdtuM3eStrings.get("profile_cccd"), profile.cccd, true);
            addKvRow(list, TdtuM3eStrings.get("profile_email"), profile.email, false);
            addKvRow(list, TdtuM3eStrings.get("profile_personal_email"), profile.personalEmail, false);
            addKvRow(list, TdtuM3eStrings.get("profile_phone"), profile.phone, true);
            addKvRow(list, TdtuM3eStrings.get("profile_address"), profile.address, false);
            addKvRow(list, TdtuM3eStrings.get("profile_dorm"), profile.dormRoom, true);
            content.addView(list, M3eComponents.matchWrap());
        } else if (profileTab == 2) {
            List<FamilyData> fams = !familyList.isEmpty() ? familyList : profile.family;
            if (fams.isEmpty()) {
                content.addView(buildEmptyState(TdtuM3eStrings.get("profile_empty_family")));
            } else {
                M3eComponents.SegmentedListContainer list = new M3eComponents.SegmentedListContainer(activity, scheme);
                for (FamilyData f : fams) {
                    LinearLayout row = M3eComponents.col(activity);
                    row.setPadding(M3eComponents.dp(activity, 16), M3eComponents.dp(activity, 13),
                            M3eComponents.dp(activity, 16), M3eComponents.dp(activity, 13));
                    row.addView(M3eTypography.text(
                            activity, f.name + (!f.relation.isEmpty() ? " (" + f.relation + ")" : ""),
                            M3eTypography.Role.TITLE_SMALL, scheme.onSurface));
                    StringBuilder sb = new StringBuilder();
                    if (!f.birthYear.isEmpty()) {
                        sb.append(TdtuM3eStrings.format("profile_family_birth_year", f.birthYear));
                    }
                    if (!f.job.isEmpty()) {
                        if (sb.length() > 0) sb.append(" · ");
                        sb.append(f.job);
                    }
                    if (!f.phone.isEmpty()) {
                        if (sb.length() > 0) sb.append(" · ");
                        sb.append(f.phone);
                    }
                    if (sb.length() > 0) {
                        row.addView(M3eTypography.tabularText(
                                activity, sb.toString(), M3eTypography.Role.BODY_SMALL, scheme.onSurfaceVariant));
                    }
                    list.addRow(row, null);
                }
                content.addView(list, M3eComponents.matchWrap());
            }
        } else {
            List<DecisionData> decs = !decisionList.isEmpty() ? decisionList : profile.decisions;
            if (decs.isEmpty()) {
                content.addView(buildEmptyState(TdtuM3eStrings.get("profile_empty_decisions")));
            } else {
                M3eComponents.SegmentedListContainer list = new M3eComponents.SegmentedListContainer(activity, scheme);
                for (DecisionData d : decs) {
                    LinearLayout row = M3eComponents.col(activity);
                    row.setPadding(M3eComponents.dp(activity, 16), M3eComponents.dp(activity, 13),
                            M3eComponents.dp(activity, 16), M3eComponents.dp(activity, 13));
                    row.addView(M3eTypography.text(
                            activity, !d.title.isEmpty() ? d.title : d.code,
                            M3eTypography.Role.TITLE_SMALL, scheme.onSurface));
                    String meta = joinMeta(d.code, d.date, d.term);
                    if (!meta.isEmpty()) {
                        row.addView(M3eTypography.tabularText(
                                activity, meta, M3eTypography.Role.BODY_SMALL, scheme.onSurfaceVariant));
                    }
                    if (!d.reason.isEmpty()) {
                        row.addView(M3eTypography.text(
                                activity, TdtuM3eStrings.format("profile_decision_reason", d.reason),
                                M3eTypography.Role.BODY_SMALL, scheme.onSurfaceVariant));
                    }
                    list.addRow(row, null);
                }
                content.addView(list, M3eComponents.matchWrap());
            }
        }
    }

    private void loadFullProfileData(boolean force) {
        loadProfile(force);
        final int gen = dataGeneration;
        final TdtuM3eApiClient client = TdtuM3eApiClient.getInstance(activity);
        client.getFamily(force, new TdtuM3eApiClient.Callback<ApiResult<List<FamilyData>>>() {
            @Override
            public void onResult(ApiResult<List<FamilyData>> r) {
                if (gen != dataGeneration) {
                    return;
                }
                if (r != null && r.ok && r.data != null) {
                    familyList = new ArrayList<>(r.data);
                    if (mode == MODE_PROFILE) {
                        renderFullProfile();
                    }
                }
            }
        });
        client.getDecisions(force, new TdtuM3eApiClient.Callback<ApiResult<List<DecisionData>>>() {
            @Override
            public void onResult(ApiResult<List<DecisionData>> r) {
                if (gen != dataGeneration) {
                    return;
                }
                if (r != null && r.ok && r.data != null) {
                    decisionList = new ArrayList<>(r.data);
                    if (mode == MODE_PROFILE) {
                        renderFullProfile();
                    }
                }
            }
        });
    }

    private void addKvRow(M3eComponents.SegmentedListContainer list, String key, String val, boolean tabular) {
        if (val == null || val.trim().isEmpty()) {
            return;
        }
        String trimmed = val.trim();
        if (trimmed.length() > 24) {
            LinearLayout stack = M3eComponents.col(activity);
            stack.setPadding(M3eComponents.dp(activity, 16), M3eComponents.dp(activity, 12),
                    M3eComponents.dp(activity, 16), M3eComponents.dp(activity, 12));
            stack.addView(M3eTypography.text(activity, key, M3eTypography.Role.LABEL_MEDIUM, scheme.onSurfaceVariant));
            TextView v = tabular
                    ? M3eTypography.tabularText(activity, trimmed, M3eTypography.Role.BODY_MEDIUM, scheme.onSurface)
                    : M3eTypography.text(activity, trimmed, M3eTypography.Role.BODY_MEDIUM, scheme.onSurface);
            v.setTypeface(M3eTypography.typeface(600));
            stack.addView(v, M3eComponents.marginLp(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                    0, M3eComponents.dp(activity, 3), 0, 0));
            list.addRow(stack, null);
            return;
        }
        LinearLayout row = M3eComponents.hRow(activity);
        row.setPadding(M3eComponents.dp(activity, 16), M3eComponents.dp(activity, 13),
                M3eComponents.dp(activity, 16), M3eComponents.dp(activity, 13));
        TextView k = M3eTypography.text(activity, key, M3eTypography.Role.BODY_MEDIUM, scheme.onSurfaceVariant);
        row.addView(k, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 0.50f));
        TextView v = tabular
                ? M3eTypography.tabularText(activity, trimmed, M3eTypography.Role.BODY_MEDIUM, scheme.onSurface)
                : M3eTypography.text(activity, trimmed, M3eTypography.Role.BODY_MEDIUM, scheme.onSurface);
        v.setTypeface(M3eTypography.typeface(600));
        v.setGravity(Gravity.END);
        row.addView(v, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 0.50f));
        list.addRow(row, null);
    }

    // -------------------------------------------------------------------------
    // SUB-SCREEN 6: Student Handbook (continuous M3E HTML V2 reader + TOC)
    // -------------------------------------------------------------------------

    public static final class HandbookTocEntry {
        public final String anchorId;
        public final String title;
        public final String subtitle;
        public final int level;

        public HandbookTocEntry(String anchorId, String title, String subtitle, int level) {
            this.anchorId = anchorId != null ? anchorId : "";
            this.title = title != null ? title : "";
            this.subtitle = subtitle != null ? subtitle : "";
            this.level = level > 0 ? level : 1;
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

    private static String allocateHandbookAnchor(String rawAnchor, String fallbackId, Set<String> used) {
        String base = sanitizeDomId(rawAnchor);
        if (base.isEmpty()) {
            String cleanId = sanitizeDomId(fallbackId);
            base = !cleanId.isEmpty() ? ("hb-" + cleanId) : ("hb-" + (used.size() + 1));
        }
        String candidate = base;
        int suffix = 2;
        while (used.contains(candidate)) {
            candidate = base + "-" + suffix++;
        }
        used.add(candidate);
        return candidate;
    }

    private static String sanitizeDomId(String raw) {
        if (raw == null) {
            return "";
        }
        StringBuilder sb = new StringBuilder(raw.length());
        for (int i = 0; i < raw.length(); i++) {
            char c = raw.charAt(i);
            if ((c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z')
                    || (c >= '0' && c <= '9') || c == '-' || c == '_') {
                sb.append(c);
            }
        }
        return sb.toString();
    }

    private static String formatHandbookHeading(String label, String title) {
        String lbl = label != null ? label.trim() : "";
        String t = title != null ? title.trim() : "";
        if (lbl.isEmpty()) {
            return t;
        }
        if (t.isEmpty()) {
            return lbl;
        }
        return lbl.endsWith(".") ? (lbl + " " + t) : (lbl + ". " + t);
    }

    public static List<HandbookTocEntry> buildHandbookToc(List<HandbookSection> sections) {
        if (sections == null || sections.isEmpty()) {
            return Collections.emptyList();
        }
        List<HandbookTocEntry> out = new ArrayList<>();
        Set<String> used = new HashSet<>();
        appendHandbookTocEntries(sections, "", 1, used, out);
        return out;
    }

    private static void appendHandbookTocEntries(
            List<HandbookSection> sections,
            String parentHeading,
            int depth,
            Set<String> used,
            List<HandbookTocEntry> out
    ) {
        for (HandbookSection s : sections) {
            if (s == null) {
                continue;
            }
            String anchor = allocateHandbookAnchor(s.anchor, s.id, used);
            String heading = formatHandbookHeading(s.label, s.title);
            int entryLevel = depth <= 1 ? 1 : Math.max(depth, s.level);
            String displayTitle = depth <= 1 ? heading : ("   " + heading);
            String subtitle = depth <= 1 ? "" : parentHeading;
            out.add(new HandbookTocEntry(anchor, displayTitle, subtitle, entryLevel));
            if (!s.children.isEmpty()) {
                appendHandbookTocEntries(s.children, heading, depth + 1, used, out);
            }
        }
    }

    public static String buildHandbookDocumentHtml(
            List<HandbookSection> sections,
            M3eColorScheme scheme,
            int bottomPadDp
    ) {
        M3eColorScheme cs = scheme != null
                ? scheme
                : M3eColorScheme.resolve(null, M3eColorScheme.SCHEME_TDTU_EXPRESSIVE, M3eColorScheme.MODE_DARK, false);
        String bg = toCssHex(cs.background);
        String cardBg = toCssHex(cs.surfaceContainerLow);
        String fg = toCssHex(cs.onSurface);
        String primary = toCssHex(cs.primary);
        String pCont = toCssHex(cs.primaryContainer);
        String onPCont = toCssHex(cs.onPrimaryContainer);
        String sCont = toCssHex(cs.secondaryContainer);
        String onSCont = toCssHex(cs.onSecondaryContainer);
        String outline = toCssHex(cs.outlineVariant);
        int safePad = Math.max(16, bottomPadDp);

        StringBuilder sb = new StringBuilder(4096);
        sb.append("<!DOCTYPE html><html><head><meta charset='utf-8'/>")
                .append("<meta http-equiv=\"Content-Security-Policy\" content=\"default-src 'none'; img-src https:; style-src 'unsafe-inline'\"/>")
                .append("<meta name='viewport' content='width=device-width,initial-scale=1.0'/>")
                .append("<style>")
                .append("*{box-sizing:border-box;}")
                .append("::selection{background:").append(pCont).append(";color:").append(onPCont).append(";}")
                .append("body{background:").append(bg).append(";color:").append(fg)
                .append(";margin:0;padding:14px 16px ").append(safePad)
                .append("px 16px;font-family:sans-serif;font-size:15px;line-height:1.62;word-wrap:break-word;}")
                .append(".hb-wrap{max-width:720px;margin:0 auto;}")
                .append(".hb-chapter{background:").append(cardBg)
                .append(";border-radius:22px;padding:16px;margin-bottom:14px;border:1px solid ").append(outline).append(";}")
                .append(".hb-head{display:flex;align-items:baseline;gap:10px;margin:0 0 10px 0;}")
                .append(".hb-badge{display:inline-block;flex-shrink:0;padding:3px 10px;border-radius:999px;background:")
                .append(pCont).append(";color:").append(onPCont)
                .append(";font-size:12px;font-weight:700;font-variant-numeric:tabular-nums;}")
                .append("h2.hb-title{margin:0;font-size:17px;line-height:1.32;font-weight:700;color:").append(fg).append(";}")
                .append(".hb-sub{margin-top:16px;padding-top:14px;border-top:1px solid ").append(outline).append(";}")
                .append("h3.hb-sub-title{margin:0 0 8px 0;font-size:15.5px;line-height:1.35;font-weight:700;color:")
                .append(fg).append(";display:flex;align-items:baseline;gap:8px;}")
                .append(".hb-body,.hb-body *{color:").append(fg)
                .append("!important;background-image:none!important;background-color:transparent!important;border-color:")
                .append(outline).append("!important;box-shadow:none!important;max-width:100%!important;}")
                .append(".hb-body div{border-left:none!important;}")
                .append(".hb-body p{margin:0 0 10px 0;text-align:left!important;}")
                .append(".hb-body ul,.hb-body ol{margin:4px 0 12px 0;padding-left:20px;}")
                .append(".hb-body li{margin-bottom:4px;}")
                .append(".hb-body strong,.hb-body b{color:").append(primary).append("!important;}")
                .append(".hb-body a,.hb-body a *{color:").append(primary)
                .append("!important;text-decoration:underline;text-underline-offset:2px;}")
                .append(".hb-body hr{border:none!important;border-top:1px solid ").append(outline)
                .append("!important;margin:12px 0!important;}")
                .append(".hb-body table{width:100%!important;border-collapse:collapse!important;display:block;overflow-x:auto;margin:10px 0;font-variant-numeric:tabular-nums;}")
                .append(".hb-body thead tr{background-color:").append(pCont).append("!important;}")
                .append(".hb-body thead th{color:").append(onPCont).append("!important;font-weight:700!important;}")
                .append(".hb-body td,.hb-body th{border:1px solid ").append(outline)
                .append("!important;padding:8px 10px!important;vertical-align:top;}")
                .append(".hb-fig{margin:10px 0 4px 0;padding:0;}")
                .append(".hb-fig img{max-width:100%!important;height:auto!important;border-radius:14px;display:block;border:1px solid ")
                .append(outline).append(";}")
                .append(".hb-link-pill{display:inline-block;padding:8px 14px;border-radius:999px;background:")
                .append(sCont).append(";color:").append(onSCont)
                .append("!important;text-decoration:none!important;font-size:13.5px;font-weight:600;margin-top:6px;}")
                .append("</style></head><body><div class='hb-wrap'>");

        if (sections != null && !sections.isEmpty()) {
            Set<String> used = new HashSet<>();
            String openLinkLabel = TdtuM3eStrings.get("handbook_open_link");
            appendHandbookSectionsHtml(sections, 1, used, openLinkLabel, sb);
        }
        sb.append("</div></body></html>");
        return sb.toString();
    }

    private static void appendHandbookSectionsHtml(
            List<HandbookSection> sections,
            int depth,
            Set<String> used,
            String openLinkLabel,
            StringBuilder sb
    ) {
        for (HandbookSection s : sections) {
            if (s == null) {
                continue;
            }
            String anchor = allocateHandbookAnchor(s.anchor, s.id, used);
            boolean rootSection = depth <= 1;
            sb.append("<section id=\"").append(escapeHtmlAttr(anchor))
                    .append("\" class=\"").append(rootSection ? "hb-chapter" : "hb-sub").append("\">");
            if (rootSection) {
                sb.append("<div class=\"hb-head\">");
                if (!s.label.isEmpty()) {
                    sb.append("<span class=\"hb-badge\">").append(escapeHtmlAttr(s.label)).append("</span>");
                }
                sb.append("<h2 class=\"hb-title\">").append(escapeHtmlAttr(s.title)).append("</h2></div>");
            } else {
                sb.append("<h3 class=\"hb-sub-title\">");
                if (!s.label.isEmpty()) {
                    sb.append("<span class=\"hb-badge\">").append(escapeHtmlAttr(s.label)).append("</span>");
                }
                sb.append("<span>").append(escapeHtmlAttr(s.title)).append("</span></h3>");
            }
            if (!s.htmlContent.trim().isEmpty()) {
                String safeBody = M3eScreenKit.sanitizeArticleHtml(
                        M3eScreenKit.resolveArticleRelativeUrls(s.htmlContent));
                sb.append("<div class=\"hb-body\">").append(safeBody).append("</div>");
            }
            if (!s.linkUrl.isEmpty()) {
                if (isHandbookImageUrl(s.linkUrl)) {
                    sb.append("<figure class=\"hb-fig\"><img src=\"").append(escapeHtmlAttr(s.linkUrl))
                            .append("\" loading=\"lazy\" alt=\"").append(escapeHtmlAttr(s.title))
                            .append("\"/></figure>");
                } else if (M3eScreenKit.isSafeHttpUrl(s.linkUrl)) {
                    sb.append("<p><a class=\"hb-link-pill\" href=\"").append(escapeHtmlAttr(s.linkUrl))
                            .append("\">").append(escapeHtmlAttr(openLinkLabel)).append("</a></p>");
                }
            }
            if (!s.children.isEmpty()) {
                appendHandbookSectionsHtml(s.children, depth + 1, used, openLinkLabel, sb);
            }
            sb.append("</section>");
        }
    }

    private static String toCssHex(int argb) {
        return String.format(Locale.US, "#%06X", (0xFFFFFF & argb));
    }

    private static String escapeHtmlAttr(String s) {
        if (s == null) {
            return "";
        }
        return s.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;");
    }

    private static String computeHandbookSignature(List<HandbookSection> sections, M3eColorScheme cs) {
        StringBuilder sb = new StringBuilder();
        sb.append(cs != null ? (cs.background + "|" + cs.primary + "|" + cs.onSurface + "|" + cs.surfaceContainerLow) : "default");
        sb.append("|").append(TdtuM3eStrings.getLanguage()).append("|");
        appendHandbookSig(sections, sb);
        return sb.toString();
    }

    private static void appendHandbookSig(List<HandbookSection> sections, StringBuilder sb) {
        if (sections == null) {
            return;
        }
        for (HandbookSection s : sections) {
            if (s == null) {
                continue;
            }
            sb.append(s.id).append(':').append(s.anchor).append(':').append(s.label).append(':')
                    .append(s.title.hashCode()).append(':').append(s.htmlContent.hashCode()).append(':')
                    .append(s.linkUrl.hashCode()).append(';');
            appendHandbookSig(s.children, sb);
        }
    }

    public void openHandbook() {
        ensureBuilt();
        previousMode = MODE_HUB;
        mode = MODE_HANDBOOK;
        switchToSubContainer();
        notifyChromeChanged();
        renderHandbook();
        loadHandbook(false);
    }

    @SuppressLint("SetJavaScriptEnabled")
    private void renderHandbook() {
        if (subContainer == null) {
            return;
        }
        String sig = computeHandbookSignature(handbookSections, scheme);
        if (!handbookSections.isEmpty() && handbookWebView != null
                && handbookWebView.getParent() != null && sig.equals(handbookRenderedSignature)) {
            return;
        }
        destroyHandbookWebView();
        subContainer.removeAllViews();
        subContainer.setBackgroundColor(scheme.background);

        final LinearLayout shell = M3eComponents.col(activity);
        shell.setPadding(0, topInsetPx, 0, rawBottomInsetPx);

        LinearLayout topBar = M3eComponents.hRow(activity);
        topBar.setBackgroundColor(scheme.surfaceContainerLow);
        int barPad = M3eComponents.dp(activity, 6);
        topBar.setPadding(barPad, barPad, barPad, barPad);
        topBar.addView(createHeaderIconBtn(M3eIcons.Icon.BACK, TdtuM3eStrings.get("back"),
                new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        closeSubScreen();
                    }
                }));

        TextView titleTv = M3eTypography.text(
                activity, TdtuM3eStrings.get("handbook_title"), M3eTypography.Role.TITLE_MEDIUM, scheme.onSurface);
        titleTv.setSingleLine(true);
        titleTv.setEllipsize(TextUtils.TruncateAt.END);
        topBar.addView(titleTv, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        if (!handbookSections.isEmpty()) {
            topBar.addView(createHeaderIconBtn(M3eIcons.Icon.LIST, TdtuM3eStrings.get("handbook_toc"),
                    new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            openHandbookTocSheet();
                        }
                    }));
        }
        topBar.addView(createHeaderIconBtn(M3eIcons.Icon.REFRESH, TdtuM3eStrings.get("fab_refresh"),
                new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        loadHandbook(true);
                    }
                }));
        shell.addView(topBar, M3eComponents.matchWrap());

        if (loadingHandbook && handbookSections.isEmpty()) {
            LinearLayout box = M3eComponents.col(activity);
            int p = M3eComponents.dp(activity, 16);
            box.setPadding(p, p, p, p);
            box.addView(buildLoadingState());
            shell.addView(box, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
            subContainer.addView(shell, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
            return;
        }
        if (handbookSections.isEmpty()) {
            LinearLayout box = M3eComponents.col(activity);
            int p = M3eComponents.dp(activity, 16);
            box.setPadding(p, p, p, p);
            box.addView(!handbookError.isEmpty()
                    ? buildErrorState(handbookError, new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    loadHandbook(true);
                }
            })
                    : buildEmptyState(TdtuM3eStrings.get("handbook_empty")));
            shell.addView(box, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
            subContainer.addView(shell, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
            return;
        }

        String html = buildHandbookDocumentHtml(handbookSections, scheme, 28);
        try {
            final WebView wv = new WebView(activity);
            WebSettings settings = wv.getSettings();
            settings.setJavaScriptEnabled(true);
            settings.setDomStorageEnabled(false);
            settings.setAllowFileAccess(false);
            settings.setAllowContentAccess(false);
            settings.setAllowFileAccessFromFileURLs(false);
            settings.setAllowUniversalAccessFromFileURLs(false);
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                settings.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);
            }
            settings.setBuiltInZoomControls(true);
            settings.setDisplayZoomControls(false);
            wv.setBackgroundColor(scheme.background);
            wv.setWebViewClient(new WebViewClient() {
                @Override
                public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                    String target = (request != null && request.getUrl() != null)
                            ? request.getUrl().toString() : null;
                    if (target != null && !target.trim().isEmpty()) {
                        openExternalBrowser(target);
                    }
                    return true;
                }

                @Override
                @SuppressWarnings("deprecation")
                public boolean shouldOverrideUrlLoading(WebView view, String url) {
                    if (url != null && !url.trim().isEmpty()) {
                        openExternalBrowser(url);
                    }
                    return true;
                }

                @Override
                @TargetApi(Build.VERSION_CODES.O)
                public boolean onRenderProcessGone(WebView view, RenderProcessGoneDetail detail) {
                    boolean isCurrent = view != null && handbookWebView == view && mode == MODE_HANDBOOK;
                    if (view != null) {
                        try {
                            ViewGroup parent = view.getParent() instanceof ViewGroup
                                    ? (ViewGroup) view.getParent() : null;
                            if (parent != null) {
                                parent.removeView(view);
                            }
                            view.destroy();
                        } catch (Throwable ignored) {
                        }
                        if (handbookWebView == view) {
                            handbookWebView = null;
                            handbookRenderedSignature = "";
                        }
                    }
                    if (isCurrent) {
                        LinearLayout errBox = M3eComponents.col(activity);
                        int p = M3eComponents.dp(activity, 16);
                        errBox.setPadding(p, p, p, p);
                        errBox.addView(buildErrorState(TdtuM3eStrings.get("error_generic"),
                                new View.OnClickListener() {
                                    @Override
                                    public void onClick(View v) {
                                        renderHandbook();
                                    }
                                }));
                        shell.addView(errBox, new LinearLayout.LayoutParams(
                                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
                    }
                    return true;
                }
            });
            wv.loadDataWithBaseURL("https://mobile-api.tdtu.edu.vn/", html, "text/html", "UTF-8", null);
            handbookWebView = wv;
            handbookRenderedSignature = sig;
            shell.addView(wv, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        } catch (Throwable ignored) {
            shell.addView(buildHandbookFallbackScroll(),
                    new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        }

        subContainer.addView(shell, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
    }

    private ScrollView buildHandbookFallbackScroll() {
        ScrollView sv = new ScrollView(activity);
        sv.setVerticalScrollBarEnabled(false);
        LinearLayout body = M3eComponents.col(activity);
        int p = M3eComponents.dp(activity, 16);
        body.setPadding(p, p, p, p + M3eComponents.dp(activity, 20));
        appendHandbookFallbackRows(body, handbookSections, 0);
        sv.addView(body, new ScrollView.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        return sv;
    }

    private void appendHandbookFallbackRows(LinearLayout container, List<HandbookSection> sections, int depth) {
        for (HandbookSection s : sections) {
            if (s == null) {
                continue;
            }
            String heading = formatHandbookHeading(s.label, s.title);
            TextView tv = M3eTypography.text(
                    activity, heading,
                    depth == 0 ? M3eTypography.Role.TITLE_SMALL : M3eTypography.Role.LABEL_LARGE,
                    scheme.onSurface);
            container.addView(tv, M3eComponents.marginLp(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                    M3eComponents.dp(activity, depth * 12), M3eComponents.dp(activity, depth == 0 ? 14 : 10), 0, 0));
            if (!s.htmlContent.trim().isEmpty()) {
                TextView contentTv = M3eTypography.text(
                        activity, "", M3eTypography.Role.BODY_MEDIUM, scheme.onSurfaceVariant);
                contentTv.setText(fromHtmlSafe(s.htmlContent));
                contentTv.setMovementMethod(LinkMovementMethod.getInstance());
                contentTv.setLinkTextColor(scheme.primary);
                container.addView(contentTv, M3eComponents.marginLp(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                        M3eComponents.dp(activity, depth * 12), M3eComponents.dp(activity, 4), 0, 0));
            }
            if (!s.children.isEmpty()) {
                appendHandbookFallbackRows(container, s.children, depth + 1);
            }
        }
    }

    private void openHandbookTocSheet() {
        List<HandbookTocEntry> entries = buildHandbookToc(handbookSections);
        if (entries.isEmpty()) {
            return;
        }
        List<M3eComponents.SheetOption> opts = new ArrayList<>(entries.size());
        for (HandbookTocEntry entry : entries) {
            opts.add(new M3eComponents.SheetOption(entry.anchorId, entry.title, entry.subtitle));
        }
        M3eComponents.showM3eOptionSheet(
                activity, scheme, TdtuM3eStrings.get("handbook_toc"), opts, activeHandbookAnchor,
                new M3eComponents.OnOptionPicked() {
                    @Override
                    public void onPicked(M3eComponents.SheetOption option) {
                        if (option == null) {
                            return;
                        }
                        activeHandbookAnchor = option.value;
                        scrollHandbookToAnchor(option.value);
                    }
                });
    }

    private void scrollHandbookToAnchor(String anchorId) {
        if (handbookWebView == null || anchorId == null || anchorId.isEmpty()) {
            return;
        }
        try {
            String js = "(function(){var el=document.getElementById(" + JSONObject.quote(anchorId)
                    + ");if(el){el.scrollIntoView({behavior:'smooth',block:'start'});}})();";
            handbookWebView.evaluateJavascript(js, null);
        } catch (Throwable ignored) {
        }
    }

    private void destroyHandbookWebView() {
        if (handbookWebView != null) {
            try {
                ViewGroup parent = handbookWebView.getParent() instanceof ViewGroup
                        ? (ViewGroup) handbookWebView.getParent() : null;
                if (parent != null) {
                    parent.removeView(handbookWebView);
                }
                handbookWebView.stopLoading();
                handbookWebView.loadUrl("about:blank");
                handbookWebView.removeAllViews();
                handbookWebView.destroy();
            } catch (Throwable ignored) {
            }
            handbookWebView = null;
        }
        handbookRenderedSignature = "";
    }

    private void loadHandbook(boolean force) {
        if (loadingHandbook && !force) {
            return;
        }
        final int acctGen = dataGeneration;
        final int hGen = ++handbookGen;
        loadingHandbook = true;
        handbookError = "";
        TdtuM3eApiClient.getInstance(activity).getHandbook(force,
                new TdtuM3eApiClient.Callback<ApiResult<List<HandbookSection>>>() {
                    @Override
                    public void onResult(ApiResult<List<HandbookSection>> r) {
                        if (acctGen != dataGeneration || hGen != handbookGen) {
                            return;
                        }
                        loadingHandbook = false;
                        if (r != null && r.ok && r.data != null) {
                            handbookSections = new ArrayList<>(r.data);
                        } else if (r != null && r.unauthorized401) {
                            handleUnauthorized();
                            handbookError = TdtuM3eStrings.get("error_unauthorized");
                        } else {
                            handbookError = (r != null && !r.errorMessage.isEmpty())
                                    ? r.errorMessage : TdtuM3eStrings.get("handbook_empty");
                            if (force && !handbookSections.isEmpty() && mode == MODE_HANDBOOK && hostActions != null) {
                                hostActions.showToast(handbookError);
                            }
                        }
                        if (mode == MODE_HANDBOOK) {
                            renderHandbook();
                        }
                    }
                });
    }

    // -------------------------------------------------------------------------
    // SUB-SCREEN 7: Regulations
    // -------------------------------------------------------------------------

    private void openRegulations() {
        if (!TdtuM3eSession.isLoggedIn()) {
            if (hostActions != null) {
                hostActions.openLogin();
            }
            return;
        }
        ensureBuilt();
        previousMode = MODE_HUB;
        mode = MODE_REGULATIONS;
        switchToSubContainer();
        renderRegulations();
        loadRegulations(false);
    }

    private void renderRegulations() {
        if (subContainer == null) {
            return;
        }
        subContainer.setBackgroundColor(scheme.background);
        LinearLayout content = createSubScrollContent(
                TdtuM3eStrings.get("regulations_title"),
                createHeaderIconBtn(M3eIcons.Icon.REFRESH, TdtuM3eStrings.get("fab_refresh"),
                        new View.OnClickListener() {
                            @Override
                            public void onClick(View v) {
                                loadRegulations(true);
                            }
                        })
        );
        if (loadingRegulations && regulations.isEmpty()) {
            content.addView(buildLoadingState());
            return;
        }
        if (regulations.isEmpty()) {
            content.addView(!regulationsError.isEmpty()
                    ? buildErrorState(regulationsError, new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    loadRegulations(true);
                }
            })
                    : buildEmptyState(TdtuM3eStrings.get("regulations_empty")));
            return;
        }
        M3eComponents.SegmentedListContainer list = new M3eComponents.SegmentedListContainer(activity, scheme);
        for (final RegulationItem reg : regulations) {
            list.addRow(buildToolRow(
                    M3eIcons.Icon.SHIELD, reg.title,
                    !reg.dateStr.isEmpty() ? reg.dateStr : TdtuM3eStrings.get("regulations_download"),
                    scheme.primary
            ), new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (!reg.fileUrl.isEmpty()) {
                        openPortalWebView(reg.title, reg.fileUrl);
                    }
                }
            });
        }
        content.addView(list, M3eComponents.matchWrap());
    }

    private void loadRegulations(boolean force) {
        if (loadingRegulations && !force) {
            return;
        }
        final int acctGen = dataGeneration;
        final int rGen = ++regulationsGen;
        loadingRegulations = true;
        regulationsError = "";
        TdtuM3eApiClient.getInstance(activity).getRegulations(force,
                new TdtuM3eApiClient.Callback<ApiResult<List<RegulationItem>>>() {
                    @Override
                    public void onResult(ApiResult<List<RegulationItem>> r) {
                        if (acctGen != dataGeneration || rGen != regulationsGen) {
                            return;
                        }
                        loadingRegulations = false;
                        if (r != null && r.ok && r.data != null) {
                            regulations = new ArrayList<>(r.data);
                        } else {
                            regulationsError = (r != null && !r.errorMessage.isEmpty())
                                    ? r.errorMessage : TdtuM3eStrings.get("regulations_empty");
                            if (force && !regulations.isEmpty() && mode == MODE_REGULATIONS && hostActions != null) {
                                hostActions.showToast(regulationsError);
                            }
                        }
                        if (mode == MODE_REGULATIONS) {
                            renderRegulations();
                        }
                    }
                });
    }

    // -------------------------------------------------------------------------
    // SUB-SCREEN 8: Themed In-App Portal WebView
    // -------------------------------------------------------------------------

    @SuppressLint("SetJavaScriptEnabled")
    private void renderWebViewSubScreen() {
        if (subContainer == null) {
            return;
        }
        destroyWebView();
        subContainer.removeAllViews();
        subContainer.setBackgroundColor(scheme.background);

        final LinearLayout shell = M3eComponents.col(activity);
        final boolean[] webErrorShown = new boolean[]{false};
        final String[] webErrorMsg = new String[]{TdtuM3eStrings.get("error_network")};
        final Runnable showWebError = new Runnable() {
            @Override
            public void run() {
                if (webErrorShown[0]) {
                    return;
                }
                webErrorShown[0] = true;
                if (webProgress != null) {
                    webProgress.setVisibility(View.GONE);
                }
                LinearLayout errBox = M3eComponents.col(activity);
                int p = M3eComponents.dp(activity, 16);
                errBox.setPadding(p, p, p, p);
                errBox.addView(buildErrorState(webErrorMsg[0], new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        renderWebViewSubScreen();
                    }
                }));
                TextView ext = createPillBtn(
                        TdtuM3eStrings.get("open_browser"),
                        scheme.secondaryContainer,
                        scheme.onSecondaryContainer,
                        new View.OnClickListener() {
                            @Override
                            public void onClick(View v) {
                                openExternalBrowser(webUrl);
                            }
                        });
                errBox.addView(ext, M3eComponents.marginLp(
                        ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                        0, M3eComponents.dp(activity, 12), 0, 0));
                errBox.setGravity(Gravity.CENTER_HORIZONTAL);
                shell.addView(errBox, new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
            }
        };
        shell.setPadding(0, topInsetPx, 0, rawBottomInsetPx);

        LinearLayout topBar = M3eComponents.hRow(activity);
        webTopBar = topBar;
        topBar.setBackgroundColor(scheme.surfaceContainerLow);
        topBar.setPadding(M3eComponents.dp(activity, 6), M3eComponents.dp(activity, 6),
                M3eComponents.dp(activity, 6), M3eComponents.dp(activity, 6));
        webBackBtn = createHeaderIconBtn(M3eIcons.Icon.BACK, TdtuM3eStrings.get("back"),
                new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        closeSubScreen();
                    }
                });
        topBar.addView(webBackBtn);

        TextView titleTv = M3eTypography.text(activity, webTitle, M3eTypography.Role.TITLE_MEDIUM, scheme.onSurface);
        webTitleTv = titleTv;
        titleTv.setSingleLine(true);
        titleTv.setEllipsize(TextUtils.TruncateAt.END);
        topBar.addView(titleTv, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        webExtBtn = createHeaderIconBtn(M3eIcons.Icon.EXTERNAL, TdtuM3eStrings.get("open_browser"),
                new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        openExternalBrowser(webUrl);
                    }
                });
        topBar.addView(webExtBtn);
        shell.addView(topBar, M3eComponents.matchWrap());

        webProgress = new M3eComponents.WavyProgressView(activity, M3eComponents.WavyProgressView.Mode.LINEAR);
        webProgress.applyScheme(scheme);
        webProgress.setThicknessDp(3f);
        webProgress.setAmplitudeDp(2f);
        webProgress.setIndeterminate(true);
        shell.addView(webProgress, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, M3eComponents.dp(activity, 12)));

        if (!M3eScreenKit.isAllowedTdtuPortalUrl(webUrl)) {
            if (M3eScreenKit.isSafeHttpUrl(webUrl)) {
                openExternalBrowser(webUrl);
            }
            shell.addView(buildErrorState(TdtuM3eStrings.get("error_generic"), new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    openExternalBrowser(webUrl);
                }
            }));
            subContainer.addView(shell, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
            return;
        }

        try {
            portalWebView = new WebView(activity);
            WebSettings settings = portalWebView.getSettings();
            settings.setJavaScriptEnabled(true);
            settings.setDomStorageEnabled(true);
            settings.setAllowFileAccess(false);
            settings.setAllowContentAccess(false);
            settings.setAllowFileAccessFromFileURLs(false);
            settings.setAllowUniversalAccessFromFileURLs(false);
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                settings.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);
            }
            settings.setBuiltInZoomControls(true);
            settings.setDisplayZoomControls(false);
            settings.setUseWideViewPort(true);
            settings.setLoadWithOverviewMode(true);
            portalWebView.setWebViewClient(new WebViewClient() {
                @Override
                public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                    String target = (request != null && request.getUrl() != null)
                            ? request.getUrl().toString() : null;
                    return handlePortalNavigation(target);
                }

                @Override
                @SuppressWarnings("deprecation")
                public boolean shouldOverrideUrlLoading(WebView view, String url) {
                    return handlePortalNavigation(url);
                }

                @Override
                public void onPageFinished(WebView view, String url) {
                    if (webProgress != null) {
                        webProgress.setVisibility(View.GONE);
                    }
                }

                @Override
                public void onReceivedError(WebView view, WebResourceRequest request, WebResourceError error) {
                    if ((request != null && !request.isForMainFrame()) || webErrorShown[0]
                            || view == null || portalWebView != view || mode != MODE_WEBVIEW) {
                        return;
                    }
                    view.setVisibility(View.GONE);
                    webErrorMsg[0] = TdtuM3eStrings.get("error_network");
                    showWebError.run();
                }

                @Override
                @TargetApi(Build.VERSION_CODES.O)
                public boolean onRenderProcessGone(WebView view, RenderProcessGoneDetail detail) {
                    if (webProgress != null) {
                        webProgress.setVisibility(View.GONE);
                    }
                    boolean isCurrent = view != null && portalWebView == view && mode == MODE_WEBVIEW;
                    if (view != null) {
                        try {
                            ViewGroup parent = view.getParent() instanceof ViewGroup
                                    ? (ViewGroup) view.getParent() : null;
                            if (parent != null) {
                                parent.removeView(view);
                            }
                            view.destroy();
                        } catch (Throwable ignored) {
                        }
                        if (portalWebView == view) {
                            portalWebView = null;
                        }
                    }
                    if (isCurrent) {
                        webErrorMsg[0] = TdtuM3eStrings.get("error_generic");
                        showWebError.run();
                    }
                    return true;
                }
            });
            portalWebView.setWebChromeClient(new WebChromeClient() {
                @Override
                public void onProgressChanged(WebView view, int newProgress) {
                    if (webProgress == null) {
                        return;
                    }
                    if (newProgress >= 100) {
                        webProgress.setVisibility(View.GONE);
                    } else {
                        webProgress.setVisibility(View.VISIBLE);
                        webProgress.setIndeterminate(false);
                        webProgress.setProgress(newProgress / 100f);
                    }
                }
            });
            portalWebView.loadUrl(webUrl);
            shell.addView(portalWebView, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        } catch (Throwable ignored) {
            shell.addView(buildErrorState(TdtuM3eStrings.get("error_generic"), new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    openExternalBrowser(webUrl);
                }
            }));
        }

        subContainer.addView(shell, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
    }

    private boolean handlePortalNavigation(String url) {
        if (M3eScreenKit.isAllowedTdtuPortalUrl(url)) {
            return false;
        }
        if (M3eScreenKit.isSafeHttpUrl(url)) {
            openExternalBrowser(url);
            return true;
        }
        return true;
    }

    private void updateWebViewChromeTheme() {
        if (subContainer != null) {
            subContainer.setBackgroundColor(scheme.background);
        }
        if (webTopBar != null) {
            webTopBar.setBackgroundColor(scheme.surfaceContainerLow);
        }
        if (webTitleTv != null) {
            webTitleTv.setTextColor(scheme.onSurface);
        }
        if (webBackBtn != null) {
            webBackBtn.setImageDrawable(M3eIcons.get(activity, M3eIcons.Icon.BACK, 22f, scheme.onSurface));
            webBackBtn.setBackground(new RippleDrawable(
                    ColorStateList.valueOf(M3eColorScheme.withAlpha(scheme.onSurface, 28)),
                    null,
                    M3eShapes.pill(Color.WHITE)
            ));
        }
        if (webExtBtn != null) {
            webExtBtn.setImageDrawable(M3eIcons.get(activity, M3eIcons.Icon.EXTERNAL, 22f, scheme.onSurface));
            webExtBtn.setBackground(new RippleDrawable(
                    ColorStateList.valueOf(M3eColorScheme.withAlpha(scheme.onSurface, 28)),
                    null,
                    M3eShapes.pill(Color.WHITE)
            ));
        }
        if (webProgress != null) {
            webProgress.applyScheme(scheme);
        }
    }

    private void updateWebViewInsets() {
        if (subContainer != null && subContainer.getChildCount() > 0) {
            View child = subContainer.getChildAt(0);
            child.setPadding(0, topInsetPx, 0, rawBottomInsetPx);
        }
    }

    private void destroyWebView() {
        if (portalWebView != null) {
            try {
                ViewGroup parent = portalWebView.getParent() instanceof ViewGroup
                        ? (ViewGroup) portalWebView.getParent() : null;
                if (parent != null) {
                    parent.removeView(portalWebView);
                }
                portalWebView.stopLoading();
                portalWebView.loadUrl("about:blank");
                portalWebView.removeAllViews();
                portalWebView.destroy();
            } catch (Throwable ignored) {
            }
            portalWebView = null;
        }
        webTopBar = null;
        webBackBtn = null;
        webTitleTv = null;
        webExtBtn = null;
        webProgress = null;
        destroyHandbookWebView();
    }

    // -------------------------------------------------------------------------
    // Shared UI builders & helpers
    // -------------------------------------------------------------------------

    private LinearLayout createSubScrollContent(String title, View trailingAction) {
        if (subContainer != null && subContainer.getChildCount() > 0) {
            View first = subContainer.getChildAt(0);
            if (first instanceof ScrollView && lastSubScrollMode == mode) {
                savedSubScrollY = first.getScrollY();
            } else {
                savedSubScrollY = 0;
            }
        } else if (lastSubScrollMode != mode) {
            savedSubScrollY = 0;
        }
        final int restoreY = (lastSubScrollMode == mode) ? savedSubScrollY : 0;
        lastSubScrollMode = mode;
        if (subContainer != null) {
            subContainer.removeAllViews();
        }

        final ScrollView sv = new ScrollView(activity);
        sv.setVerticalScrollBarEnabled(false);
        sv.setClipToPadding(false);

        final boolean fullScreen = isFullScreenSubScreen();
        final boolean land = M3eComponents.isCompactLandscape(activity);
        lastCompactLandscape = land;
        LinearLayout content = new LinearLayout(activity) {
            @Override
            protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
                int maxW = M3eComponents.dp(activity, 680) + getPaddingLeft() + getPaddingRight();
                int size = MeasureSpec.getSize(widthMeasureSpec);
                int wMode = MeasureSpec.getMode(widthMeasureSpec);
                if (!fullScreen && size > maxW && wMode != MeasureSpec.UNSPECIFIED) {
                    widthMeasureSpec = MeasureSpec.makeMeasureSpec(maxW, MeasureSpec.EXACTLY);
                }
                super.onMeasure(widthMeasureSpec, heightMeasureSpec);
            }
        };
        content.setOrientation(LinearLayout.VERTICAL);
        int hPad = M3eComponents.dp(activity, 16);
        int effectiveBottom = fullScreen
                ? rawBottomInsetPx + M3eComponents.dp(activity, 24)
                : bottomClearancePx + M3eComponents.dp(activity, land ? 14 : 20);
        content.setPadding(
                hPad,
                topInsetPx + M3eComponents.dp(activity, land ? 4 : 8),
                hPad,
                effectiveBottom
        );

        LinearLayout topBar = M3eComponents.hRow(activity);
        topBar.addView(createHeaderIconBtn(M3eIcons.Icon.BACK, TdtuM3eStrings.get("back"),
                new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        closeSubScreen();
                    }
                }));
        TextView tv = M3eTypography.text(
                activity, title,
                land ? M3eTypography.Role.TITLE_LARGE : M3eTypography.Role.HEADLINE_MEDIUM,
                scheme.onBackground);
        tv.setSingleLine(true);
        tv.setEllipsize(TextUtils.TruncateAt.END);
        topBar.addView(tv, M3eComponents.marginLp(
                0, ViewGroup.LayoutParams.WRAP_CONTENT,
                M3eComponents.dp(activity, 6), 0, M3eComponents.dp(activity, 6), 0));
        ((LinearLayout.LayoutParams) tv.getLayoutParams()).weight = 1f;
        if (trailingAction != null) {
            topBar.addView(trailingAction);
        }
        content.addView(topBar, M3eComponents.marginLp(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                -M3eComponents.dp(activity, 6), 0, -M3eComponents.dp(activity, 6), M3eComponents.dp(activity, land ? 6 : 12)));

        sv.addView(content, new ScrollView.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.CENTER_HORIZONTAL));
        subContainer.addView(sv, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        if (restoreY > 0) {
            sv.post(new Runnable() {
                @Override
                public void run() {
                    sv.scrollTo(0, restoreY);
                }
            });
        }
        return content;
    }

    private ImageView createHeaderIconBtn(M3eIcons.Icon icon, String contentDesc, View.OnClickListener click) {
        ImageView btn = new ImageView(activity);
        int size = M3eComponents.dp(activity, 48);
        int pad = M3eComponents.dp(activity, 13);
        btn.setLayoutParams(new LinearLayout.LayoutParams(size, size));
        btn.setPadding(pad, pad, pad, pad);
        btn.setScaleType(ImageView.ScaleType.FIT_CENTER);
        btn.setImageDrawable(M3eIcons.get(activity, icon, 22f, scheme.onSurface));
        btn.setContentDescription(contentDesc);
        btn.setClickable(true);
        btn.setFocusable(true);
        btn.setBackground(new RippleDrawable(
                ColorStateList.valueOf(M3eColorScheme.withAlpha(scheme.onSurface, 28)),
                null,
                M3eShapes.pill(Color.WHITE)
        ));
        M3eMotion.attachSpringPress(btn, 0.90f);
        btn.setOnClickListener(click);
        return btn;
    }

    private TextView createPillBtn(String text, int bg, int fg, View.OnClickListener click) {
        return M3eScreenKit.createPillButton(activity, text, bg, fg, click);
    }

    private View sectionHeading(String title) {
        TextView tv = M3eTypography.text(activity, title, M3eTypography.Role.TITLE_MEDIUM, scheme.onBackground);
        LinearLayout.LayoutParams lp = M3eComponents.marginLp(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                M3eComponents.dp(activity, 4), 0, 0, M3eComponents.dp(activity, 10));
        tv.setLayoutParams(lp);
        return tv;
    }

    private View buildLoadingState() {
        return M3eScreenKit.buildLoadingCard(activity, scheme);
    }

    private View buildEmptyState(String msg) {
        return M3eScreenKit.buildEmptyCard(activity, scheme, msg);
    }

    private View buildErrorState(String msg, View.OnClickListener retryClick) {
        return M3eScreenKit.buildErrorCard(activity, scheme, msg, retryClick);
    }

    private void copyText(String value) {
        copyText("MSSV", value);
    }

    private void copyText(String label, String value) {
        if (value == null || value.isEmpty()) {
            return;
        }
        try {
            ClipboardManager cm = (ClipboardManager) activity.getSystemService(Context.CLIPBOARD_SERVICE);
            if (cm != null) {
                cm.setPrimaryClip(ClipData.newPlainText(label != null ? label : "Text", value));
                if (hostActions != null) {
                    hostActions.showToast(TdtuM3eStrings.get("copied"));
                }
            }
        } catch (Throwable ignored) {
        }
    }

    private void openExternalBrowser(String url) {
        if (!M3eScreenKit.openHttpUrl(activity, url) && hostActions != null) {
            hostActions.showToast(TdtuM3eStrings.get("error_generic"));
        }
    }

    private static Spanned fromHtmlSafe(String html) {
        String safe = html != null
                ? M3eScreenKit.sanitizeArticleHtml(M3eScreenKit.resolveArticleRelativeUrls(html))
                : "";
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            return Html.fromHtml(safe, Html.FROM_HTML_MODE_COMPACT);
        }
        return Html.fromHtml(safe);
    }

    private static String localizeTermLabel(String raw, boolean vi) {
        return M3eScreenKit.localizeTermLabel(raw, vi);
    }

    private String resolveDisplayName(boolean vi) {
        if (profile != null && !profile.fullName.isEmpty()) {
            return profile.fullName;
        }
        String cached = TdtuM3eSession.getFullName();
        if (cached != null && !cached.isEmpty()) {
            return cached;
        }
        String u = TdtuM3eSession.getUsername();
        return (u != null && !u.isEmpty()) ? u : (vi ? "Sinh viên TDTU" : "TDTU Student");
    }

    private String resolveMssv() {
        if (profile != null && !profile.mssv.isEmpty()) {
            return profile.mssv;
        }
        String u = TdtuM3eSession.getUsername();
        return u != null ? u : "";
    }

    private String resolveInitials() {
        if (profile != null && !profile.initials.isEmpty()) {
            return profile.initials;
        }
        return TdtuM3eModels.computeInitials(resolveDisplayName(true), resolveMssv());
    }

    private static String formatVnd(double amount) {
        long rounded = Math.round(amount);
        NumberFormat nf = NumberFormat.getIntegerInstance(new Locale("vi", "VN"));
        return nf.format(rounded) + " đ";
    }

    private static String joinMeta(String... parts) {
        if (parts == null || parts.length == 0) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        for (String part : parts) {
            if (part == null) {
                continue;
            }
            String trimmed = part.trim();
            if (trimmed.isEmpty()) {
                continue;
            }
            if (sb.length() > 0) {
                sb.append(" · ");
            }
            sb.append(trimmed);
        }
        return sb.toString();
    }

    private static String formatScore(double score) {
        if (Math.abs(score - Math.rint(score)) < 0.01) {
            return String.valueOf(Math.round(score));
        }
        return String.format(Locale.US, "%.1f", score);
    }
}
