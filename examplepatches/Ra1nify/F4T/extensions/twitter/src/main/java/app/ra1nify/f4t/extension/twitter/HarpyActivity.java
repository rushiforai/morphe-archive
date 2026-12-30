package app.ra1nify.f4t.extension.twitter;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.net.ConnectivityManager;
import android.net.NetworkCapabilities;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.view.animation.PathInterpolator;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.List;
import app.ra1nify.f4t.extension.twitter.backend.HarpyBackend;
import app.ra1nify.f4t.extension.twitter.backend.BackendServices;
import app.ra1nify.f4t.extension.twitter.backend.BackendTypes;

/**
 * Harpy shell shown over the host main activity.
 *
 * Structure mirrors Harpy's HomePage: a full-screen page container (drawer page, timeline
 * pages, fallbacks and transient detail pages) with a floating capsule tab bar on top.
 * Items arrive through {@link HarpyEntry} captures of the host timeline state.
 */
public final class HarpyActivity extends Activity
        implements TimelinePage.Host, TweetDetailPage.Host, DrawerPage.Host,
        UserProfilePage.Host, SettingsPage.Host, ComposePage.Host,
        FilterSettingsPage.Host, CustomThemePage.Host, UserListPage.Host,
        ListShowPage.Host, ListTimelinePage.Host, TweetSearchFilterPage.Host,
        SearchPage.Host, TabCustomizationPage.Host, SetupPage.Host,
        AboutPage.Host, LanguagePickerPage.Host, FontSelectionPage.Host,
        WebviewPage.Host, UserSearchPage.Host, TweetSearchPage.Host,
        MessagesPage.Host, ChatPage.Host, BookmarksPage.Host, ErrorPage.Host,
        MuteBlockPage.Host, AboutAccountPage.Host, FollowRequestsPage.Host,
        ListEditPage.Host, ProfileEditPage.Host, DraftsPage.Host,
        CommunitiesPage.Host, CommunityDetailPage.Host, CommunitySearchPage.Host,
        SafetyNumberPage.Host, XChatKeySecurityPage.Host,
        EditHistoryPage.Host, ArticlesListPage.Host, ArticleComposerPage.Host,
        ArticleReaderPage.Host, NotificationsSettingsPage.Host,
        PrivacyAccessibilityPage.Host, OfflineCenterPage.Host, ExplorePage.Host {

    private static final String TAG = "F4THarpy";
    private static final String PREFS = "f4t_harpy";
    private android.net.ConnectivityManager.NetworkCallback networkCallback;
    private boolean networkCallbackRegistered;
    private static final String STATE_CURRENT_INDEX = "harpy_state_index";
    private static final String STATE_LIST_TAB_ID = "harpy_state_list_tab";
    private static final String STATE_SETTINGS_SECTION = "harpy_state_settings_section";
    private static final String STATE_MESSAGES_CONV_PRESENT = "harpy_state_msg_conv";
    private static final String STATE_MESSAGES_CONV_ID = "harpy_state_msg_id";
    private static final String STATE_MESSAGES_CONV_TITLE = "harpy_state_msg_title";
    private static final String STATE_MESSAGES_CONV_HANDLE = "harpy_state_msg_handle";
    private static final String STATE_MESSAGES_CONV_PEER = "harpy_state_msg_peer";
    private static final String STATE_MESSAGES_CONV_AVATAR = "harpy_state_msg_avatar";
    private static final String STATE_MESSAGES_CONV_GROUP = "harpy_state_msg_group";
    private static final String STATE_MESSAGES_CONV_REQUEST = "harpy_state_msg_request";
    private static final String STATE_DETAIL_COUNT = "harpy_state_detail_count";
    private static final String STATE_DETAIL_IDS = "harpy_state_detail_ids";
    private static final String STATE_DETAIL_TEXTS = "harpy_state_detail_texts";
    private static final String STATE_DETAIL_NAMES = "harpy_state_detail_names";
    private static final String STATE_DETAIL_HANDLES = "harpy_state_detail_handles";
    private static final String STATE_DETAIL_AUTHOR_IDS = "harpy_state_detail_author_ids";
    private static final String STATE_DETAIL_AVATARS = "harpy_state_detail_avatars";
    private static final String STATE_DETAIL_CREATED = "harpy_state_detail_created";
    private static final String STATE_DETAIL_PARENTS = "harpy_state_detail_parents";
    private static final int PAGE_DRAWER = 0;
    private static final int PAGE_TIMELINE = 1;
    private static final int PAGE_MEDIA = 2;
    private static final int PAGE_MENTIONS = 3;
    private static final int PAGE_SEARCH = 4;
    private static final int PAGE_MESSAGES = 5;
    private static final int PAGE_COMMUNITIES = 6;
    private static final int PAGE_CUSTOMIZE = 7;
    private static final int PAGE_COUNT = 8;
    private static final int TRANSITION_NONE = 0;
    private static final int TRANSITION_TAB = 1;
    private static final int TRANSITION_PUSH = 2;
    private static final int TRANSITION_POP = 3;
    private static final String[] TAB_GLYPHS = {"☰", "⌂", "🖼", "@", "⌕", "✉", "◎", "⚙"};
    private static final HarpyIcons.Icon[] TAB_ICONS = {
            HarpyIcons.Icon.BAR_CHART, HarpyIcons.Icon.HOME, HarpyIcons.Icon.PHOTO, null,
            HarpyIcons.Icon.SEARCH, HarpyIcons.Icon.BUBBLE_LEFT, HarpyIcons.Icon.PERSON_2,
            HarpyIcons.Icon.SETTINGS,
    };

    private HarpyTheme theme = HarpyTheme.predefined(0);
    private boolean hidePromoted = true;
    private boolean hideAppBar = true;
    private boolean compactMode;
    private int fontDelta;
    private boolean bottomAppBar;
    private boolean floatingCompose;
    private boolean performanceMode;
    private boolean use24Hour;
    private boolean mediaQualityHigh;
    private boolean startVideoMuted;
    private boolean autoplayGifs = true;
    private boolean autoplayVideos;
    private int mediaQualityMode = 2;
    private int autoplayGifsMode = 1;
    private int autoplayVideosMode = 2;
    private boolean dataSaver;
    private boolean cropTweetImage;
    private boolean hidePossiblySensitive;
    private boolean showAbsoluteTime;
    private boolean showDownloadDialog = true;
    private int systemLightIndex = 1;
    private int systemDarkIndex = 0;
    private static volatile HarpyTheme currentThemeInstance;
    private static volatile HarpyLayout currentLayoutInstance;
    private static volatile HarpyActivity activeInstance;

    static HarpyTheme currentTheme() {
        HarpyTheme current = currentThemeInstance;
        return current != null ? current : HarpyTheme.predefined(0);
    }

    static HarpyLayout currentLayoutForSizing() {
        return currentLayoutInstance;
    }

    static boolean openTweetFromViewer(final long tweetId, final String text) {
        final HarpyActivity activity = activeInstance;
        if (activity == null || activity.isFinishing() || activity.isDestroyed() || tweetId <= 0) {
            return false;
        }
        activity.runOnUiThread(new Runnable() {
            @Override
            public void run() {
                if (activity.isFinishing() || activity.isDestroyed()) return;
                TweetModel target = null;
                if (activity.timelinePage != null) {
                    for (TweetModel candidate : activity.timelinePage.getModels()) {
                        if (candidate != null && candidate.tweetId == tweetId) {
                            target = candidate;
                            break;
                        }
                    }
                }
                if (target == null) {
                    for (TweetModel candidate : TweetCache.load(activity)) {
                        if (candidate != null && candidate.tweetId == tweetId) {
                            target = candidate;
                            break;
                        }
                    }
                }
                if (target == null) {
                    target = new TweetModel();
                    target.tweetId = tweetId;
                    target.text = text != null ? text : "";
                }
                activity.openTweetDetail(target);
            }
        });
        return true;
    }
    private int hiddenTabsMask;
    private final List<TabSpec> tabSpecs = new ArrayList<>();
    private final java.util.Map<String, ListTimelinePage> listTabPages =
            new java.util.HashMap<>();
    private String activeListTabId = "";
    private boolean setupDone;
    private boolean setupNeedsRecreate;
    private boolean openLinksExternally;
    private String translateLanguage = LanguagePickerPage.CODE_SYSTEM;
    private String appLanguage = HarpyI18n.LANG_SYSTEM;
    private String bodyFontFamily = Fonts.FAMILY_OPEN_SANS;
    private String displayFontFamily = Fonts.FAMILY_COMFORTAA;
    private String lastViewedMention = "";
    private String latestMentionKey = "";
    private FrameLayout composeFab;
    private android.widget.ImageView composeFabIcon;
    private boolean fabVisible;
    private PageActionFab pageActionFab;
    private FilterState filterState = new FilterState();
    private final List<HarpyTheme> customThemes = new ArrayList<>();
    private int pendingCustomEditIndex = -1;
    private String pendingListId = "";
    private String pendingListName = "";
    private String layoutMode = HarpyLayout.MODE_AUTO;
    private HarpyLayout currentLayout;
    private HarpyShellLayout shellLayout;
    private HarpySideColumn sideColumn;
    private boolean sideColumnEnabled = HarpyLayout.SIDE_COLUMN_DEFAULT;
    private DrawerPage tabletDrawerPage;
    private int statusBarHeightPx;
    private int navBarHeightPx;

    private FrameLayout rootView;
    private FrameLayout pageHost;
    private LinearLayout contentSplitHost;
    private FrameLayout primaryHost;
    private View detailHostDivider;
    private FrameLayout detailHostView;
    private HarpyDetailHost detailHost;
    private LoginPage loginPage;
    private boolean showsLoginOverlay;
    private boolean loginAddMode;
    private long loginOverlayInitialUid;
    private int loginOverlayInitialAccountCount;
    private Runnable backendReadyListener;
    private boolean initialHomeRefreshTriggered;
    private android.view.ViewTreeObserver.OnGlobalLayoutListener imeLayoutListener;
    private int lastImeInsetPx;
    private LinearLayout topBar;
    private HorizontalScrollView tabsScroller;
    private LinearLayout tabsRow;
    private TextView exitSnackBar;
    private int snackBarGen;

    private final HarpyPage[] pages = new HarpyPage[PAGE_COUNT];
    private TimelinePage timelinePage;
    private MediaTimelinePage mediaPage;
    private final List<HarpyPage> createdPages = new ArrayList<>();
    private HarpyPage currentPage;
    private final java.util.Deque<HarpyPage> transientStack = new java.util.ArrayDeque<>();
    private int currentIndex = PAGE_TIMELINE;
    private String pendingRestoreSettingsSection;
    private int transitionGen;
    private boolean appBarHidden;
    private long lastBackAt;

    HarpyTheme getHarpyTheme() {
        return theme;
    }

    /** Height reserved under the floating capsule bar (status bar + 60dp bar zone). */
    int getTopInsetPx() {
        if (currentLayout != null && currentLayout.isTablet()) {
            return statusBarHeightPx;
        }
        if (bottomAppBar) return statusBarHeightPx;
        return statusBarHeightPx + dp(compactMode ? 50 : 60);
    }

    /** Top inset for pushed secondary pages where the floating home capsule bar is hidden. */
    private int getTransientTopInsetPx() {
        return statusBarHeightPx;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        activeInstance = this;
        BackendInstaller.bootstrap(getApplicationContext());
        loadPreferences();
        HarpyI18n.init(this, appLanguage);
        if (TabSpec.migrateLegacyNames(tabSpecs)) {
            savePreferences();
        }
        HarpyAccount.loadCurrentAccount(this);
        currentLayout = HarpyLayout.resolve(this, layoutMode);

        rootView = new FrameLayout(this);
        rootView.setBackground(backgroundDrawable());

        int statusBarHeight = resourceDimen("status_bar_height");
        statusBarHeightPx = statusBarHeight;
        int navBarHeight = resourceDimen("navigation_bar_height");
        navBarHeightPx = navBarHeight;

        pageHost = new FrameLayout(this);
        // Capsule bar (top or bottom) floats over scroll content so hiding it leaves zero dead gap.
        pageHost.setPadding(0, 0, 0, navBarHeight);
        contentSplitHost = new LinearLayout(this);
        contentSplitHost.setOrientation(LinearLayout.HORIZONTAL);
        primaryHost = new FrameLayout(this);
        contentSplitHost.addView(primaryHost, new LinearLayout.LayoutParams(0, -1, 1f));
        detailHostDivider = new View(this);
        detailHostDivider.setBackgroundColor(theme.divider);
        detailHostDivider.setVisibility(View.GONE);
        contentSplitHost.addView(detailHostDivider,
                new LinearLayout.LayoutParams(Math.max(1, dp(1)), -1));
        detailHostView = new FrameLayout(this);
        detailHostView.setVisibility(View.GONE);
        contentSplitHost.addView(detailHostView, new LinearLayout.LayoutParams(0, -1, 1f));
        pageHost.addView(contentSplitHost, new FrameLayout.LayoutParams(-1, -1));
        detailHost = new HarpyDetailHost(this, detailHostView, detailHostDivider,
                new HarpyDetailHost.Host() {
                    @Override
                    public void onDetailHostChanged() {
                        syncDetailHostState();
                    }
                }, theme, getTransientTopInsetPx());
        rootView.addView(pageHost, new FrameLayout.LayoutParams(-1, -1));

        topBar = buildTopBar(statusBarHeight);
        FrameLayout.LayoutParams topParams = new FrameLayout.LayoutParams(-1, -2);
        topParams.gravity = bottomAppBar ? Gravity.BOTTOM : Gravity.TOP;
        rootView.addView(topBar, topParams);

        composeFab = buildComposeFab(navBarHeight);
        rootView.addView(composeFab);

        pageActionFab = new PageActionFab(this, theme, navBarHeight, bottomAppBar);
        PageActionFab.install(pageActionFab);
        rootView.addView(pageActionFab.getView());

        shellLayout = new HarpyShellLayout(this, rootView, new HarpyShellLayout.Host() {
            @Override
            public void onSidebarTab(TabSpec spec) {
                if (spec == null) return;
                if (spec.isList()) {
                    showListTab(spec);
                } else {
                    showPage(spec.pageIndex);
                }
            }

            @Override
            public void onSidebarMenu() {
                openTabletDrawer();
            }

            @Override
            public void onSidebarCompose() {
                openComposer();
            }

            @Override
            public void onSidebarSettings() {
                openSettings();
            }
        });
        shellLayout.bindViews(pageHost, topBar, composeFab, pageActionFab.getView());
        shellLayout.setSideColumnEnabled(sideColumnEnabled);
        sideColumn = new HarpySideColumn(this, new HarpySideColumn.Host() {
            @Override
            public void onOpenTweetSearch(String query) {
                HarpyActivity.this.onOpenTweetSearch(query);
            }

            @Override
            public void onOpenExplore() {
                HarpyActivity.this.onOpenExplore();
            }

            @Override
            public void openUserProfile(UserModel user) {
                if (user != null) openAuthor(user.toSeedTweet());
            }
        }, theme);
        shellLayout.sideColumnHost().addView(sideColumn.getView(),
                new FrameLayout.LayoutParams(-1, -1));
        applyShellGeometry();

        setContentView(rootView);
        applySystemBars();
        installImeInsetListener();
        registerNetworkCallback();

        boolean hasSession = HarpyAccount.readActiveUserId(this) > 0L;
        timelinePage = new TimelinePage(this, this, theme, getTopInsetPx());
        timelinePage.setHidePromoted(hidePromoted);
        timelinePage.setHideAppBarEnabled(hideAppBar);
        mediaPage = new MediaTimelinePage(this, theme, getTopInsetPx());
        mediaPage.setOnRefreshListener(new Runnable() {
            @Override
            public void run() {
                if (timelinePage != null) {
                    timelinePage.refreshHome();
                }
            }
        });
        pages[PAGE_DRAWER] = new DrawerPage(this, this, theme, getTopInsetPx());
        pages[PAGE_TIMELINE] = timelinePage;
        pages[PAGE_MEDIA] = mediaPage;
        pages[PAGE_MENTIONS] = new MentionsPage(this, this, theme, getTopInsetPx());
        pages[PAGE_SEARCH] = new SearchPage(this, this, theme, getTopInsetPx());
        pages[PAGE_MESSAGES] = new MessagesPage(this, this, theme, getTopInsetPx(), false);
        pages[PAGE_COMMUNITIES] = new CommunitiesPage(this, this, theme, getTopInsetPx());
        pages[PAGE_CUSTOMIZE] = null;
        for (HarpyPage page : pages) {
            if (page != null) createdPages.add(page);
        }

        rebuildTabs();
        int initialIndex = firstVisiblePage();
        String restoredListTab = "";
        String restoredSettingsSection = null;
        MessagesModel.Conversation restoredMessagesConv = null;
        List<TweetModel> restoredDetailModels = null;
        if (savedInstanceState != null) {
            int savedIdx = savedInstanceState.getInt(STATE_CURRENT_INDEX, -1);
            restoredListTab = savedInstanceState.getString(STATE_LIST_TAB_ID, "");
            if (restoredListTab == null) restoredListTab = "";
            restoredSettingsSection = savedInstanceState.getString(STATE_SETTINGS_SECTION, null);
            restoredMessagesConv = readMessagesConversation(savedInstanceState);
            restoredDetailModels = readDetailHostState(savedInstanceState);
            if (savedIdx >= 0 && savedIdx < pages.length && pages[savedIdx] != null) {
                initialIndex = savedIdx;
            }
        }
        TabSpec restoredListSpec = !restoredListTab.isEmpty()
                ? findListSpec(restoredListTab) : null;
        if (hasSession) {
            if (restoredListSpec != null) {
                showListTab(restoredListSpec);
            } else {
                showPage(initialIndex);
            }
            if (pages[PAGE_MENTIONS] instanceof MentionsPage) {
                ((MentionsPage) pages[PAGE_MENTIONS]).prefetchNotifications();
            }
            if (!setupDone) {
                openTransient(new SetupPage(this, this, theme, compactMode, fontDelta,
                        getTransientTopInsetPx()));
            } else {
                restoreDetailHostState(restoredDetailModels);
                if (restoredSettingsSection != null && !restoredSettingsSection.isEmpty()) {
                    SettingsPage restoredSettings = buildSettingsPage();
                    restoredSettings.setInitialSection(restoredSettingsSection);
                    openTransientImmediate(restoredSettings);
                } else if (restoredMessagesConv != null && restoredListSpec == null
                        && initialIndex == PAGE_MESSAGES) {
                    if (currentLayout != null && currentLayout.canUseTwoPane()
                            && pages[PAGE_MESSAGES] instanceof MessagesPage) {
                        ((MessagesPage) pages[PAGE_MESSAGES])
                                .restoreActiveConversation(restoredMessagesConv);
                    } else {
                        ChatPage restoredChat = new ChatPage(this, this, theme,
                                getTransientTopInsetPx(), restoredMessagesConv);
                        openTransientImmediate(restoredChat);
                    }
                }
            }
            syncChromeForStack();

            timelinePage.setFilterState(filterState);
            List<TweetModel> cached = TweetCache.load(this);
            if (!cached.isEmpty()) timelinePage.submitModels(cached);
            initialHomeRefreshTriggered = HarpyBackend.isReady();
            hydrateCurrentUserProfile();
            routeLaunchDeepLink(getIntent());
        } else {
            timelinePage.setFilterState(filterState);
            showLoginOverlay();
        }
        backendReadyListener = new Runnable() {
            @Override
            public void run() {
                if (isFinishing() || isDestroyed()) return;
                HarpyAccount.loadCurrentAccount(HarpyActivity.this);
                if (!showsLoginOverlay && HarpyAccount.readActiveUserId(HarpyActivity.this) > 0L) {
                    hydrateCurrentUserProfile();
                    if (!initialHomeRefreshTriggered && timelinePage != null) {
                        initialHomeRefreshTriggered = true;
                        timelinePage.refreshHome();
                    }
                    if (pages[PAGE_MENTIONS] instanceof MentionsPage) {
                        ((MentionsPage) pages[PAGE_MENTIONS]).prefetchNotifications();
                    }
                    routeLaunchDeepLink(getIntent());
                }
            }
        };
        HarpyAccount.addBackendReadyListener(backendReadyListener);
    }

    private void showLoginOverlay() {
        showLoginOverlay(false);
    }

    private void showLoginOverlay(final boolean addMode) {
        if (loginPage != null) {
            try {
                if (loginPage.getView().getParent() instanceof ViewGroup) {
                    ((ViewGroup) loginPage.getView().getParent()).removeView(loginPage.getView());
                }
            } catch (Throwable ignored) {
            }
            loginPage.destroy();
            loginPage = null;
        }
        HarpyOverlays.dismissAll(this, true);
        dismissTabletDrawer();
        if (topBar != null) topBar.setVisibility(View.GONE);
        if (composeFab != null) composeFab.setVisibility(View.GONE);
        if (pageActionFab != null) pageActionFab.hide();
        if (pageHost != null) pageHost.setVisibility(View.INVISIBLE);
        if (shellLayout != null) shellLayout.setVisible(false);
        loginAddMode = addMode;
        loginOverlayInitialUid = HarpyAccount.readActiveUserId(this);
        loginOverlayInitialAccountCount = HarpyAccount.listAccounts(this).size();
        loginPage = new LoginPage(this, new LoginPage.Host() {
            @Override
            public void onLoginSuccess(StockLoginClient.LoginAccount account) {
                final long savedUid = account != null ? account.userId : 0L;
                activateAndFinishLogin(savedUid, 0);
            }

            @Override
            public void onCancel() {
                dismissAddAccountOverlay();
            }

            @Override
            public void onOpenStockLogin() {
                Intent stockIntent = new Intent();
                stockIntent.setComponent(new android.content.ComponentName(
                        getPackageName(), "com.x.android.main.MainActivity"));
                try {
                    startActivity(stockIntent);
                } catch (Throwable ignored) {
                }
            }
        }, theme, statusBarHeightPx, resourceDimen("navigation_bar_height"),
                addMode, addMode);
        rootView.addView(loginPage.getView(), new FrameLayout.LayoutParams(-1, -1));
        showsLoginOverlay = true;
        loginPage.startFlow();
    }

    private void activateAndFinishLogin(final long savedUid, final int attempt) {
        if (savedUid <= 0L || HarpyAccount.readActiveUserId(this) == savedUid) {
            handleLoginSuccess();
            return;
        }
        HarpyAccount.switchAccount(savedUid, new Runnable() {
            @Override
            public void run() {
                if (isFinishing() || isDestroyed()) return;
                if (!showsLoginOverlay || loginPage == null) return;
                if (HarpyAccount.readActiveUserId(HarpyActivity.this) == savedUid) {
                    handleLoginSuccess();
                    return;
                }
                if (attempt < 1) {
                    activateAndFinishLogin(savedUid, attempt + 1);
                    return;
                }
                android.util.Log.w("F4THarpy",
                        "new account activation not confirmed uid=" + savedUid);
                if (loginPage != null) {
                    loginPage.showActivationFailure(
                            HarpyI18n.t("login.account_not_ready",
                                    "account session is not ready yet"),
                            new Runnable() {
                                @Override
                                public void run() {
                                    if (!isFinishing() && !isDestroyed()
                                            && showsLoginOverlay) {
                                        activateAndFinishLogin(savedUid, 0);
                                    }
                                }
                            });
                }
            }
        });
    }

    private void dismissAddAccountOverlay() {
        if (loginPage != null) {
            try {
                if (loginPage.getView().getParent() instanceof ViewGroup) {
                    ((ViewGroup) loginPage.getView().getParent()).removeView(loginPage.getView());
                }
            } catch (Throwable ignored) {
            }
            loginPage.destroy();
            loginPage = null;
        }
        showsLoginOverlay = false;
        loginAddMode = false;
        if (topBar != null) topBar.setVisibility(
                currentLayout != null && currentLayout.isTablet()
                        ? View.GONE : View.VISIBLE);
        if (composeFab != null) composeFab.setVisibility(View.VISIBLE);
        if (pageHost != null) pageHost.setVisibility(View.VISIBLE);
        if (shellLayout != null) shellLayout.setVisible(true);
        syncChromeForStack();
        syncPageActionFab();
    }

    private void handleLoginSuccess() {
        if (loginPage != null) {
            try {
                if (loginPage.getView().getParent() instanceof ViewGroup) {
                    ((ViewGroup) loginPage.getView().getParent()).removeView(loginPage.getView());
                }
            } catch (Throwable ignored) {
            }
            loginPage.destroy();
            loginPage = null;
        }
        showsLoginOverlay = false;
        loginAddMode = false;
        HarpyAccount.loadCurrentAccount(this);
        if (topBar != null) topBar.setVisibility(
                currentLayout != null && currentLayout.isTablet()
                        ? View.GONE : View.VISIBLE);
        if (composeFab != null) composeFab.setVisibility(View.VISIBLE);
        if (pageHost != null) pageHost.setVisibility(View.VISIBLE);
        if (shellLayout != null) shellLayout.setVisible(true);
        handleAccountSwitched();
        syncChromeForStack();
        syncPageActionFab();
        if (!setupDone) {
            openTransient(new SetupPage(this, this, theme, compactMode, fontDelta,
                    getTransientTopInsetPx()));
        } else {
            routeLaunchDeepLink(getIntent());
        }
    }

    private long lastPauseTimeMs;
    private String lastBannerMentionKey = "";

    @SuppressWarnings("deprecation")
    private List<android.net.Uri> extractSharedMediaUris(Intent intent) {
        List<android.net.Uri> result = new ArrayList<>();
        if (intent == null) return result;
        String action = intent.getAction();
        try {
            if (Intent.ACTION_SEND.equals(action)) {
                android.net.Uri uri;
                if (android.os.Build.VERSION.SDK_INT >= 33) {
                    uri = intent.getParcelableExtra(Intent.EXTRA_STREAM, android.net.Uri.class);
                } else {
                    android.os.Parcelable extra = intent.getParcelableExtra(Intent.EXTRA_STREAM);
                    uri = extra instanceof android.net.Uri ? (android.net.Uri) extra : null;
                }
                if (uri != null) {
                    result.add(uri);
                }
            } else if (Intent.ACTION_SEND_MULTIPLE.equals(action)) {
                if (android.os.Build.VERSION.SDK_INT >= 33) {
                    ArrayList<android.net.Uri> list = intent.getParcelableArrayListExtra(
                            Intent.EXTRA_STREAM, android.net.Uri.class);
                    if (list != null) {
                        for (int i = 0; i < list.size(); i++) {
                            android.net.Uri uri = list.get(i);
                            if (uri != null) result.add(uri);
                        }
                    }
                } else {
                    ArrayList<android.os.Parcelable> raw =
                            intent.getParcelableArrayListExtra(Intent.EXTRA_STREAM);
                    if (raw != null) {
                        for (int i = 0; i < raw.size(); i++) {
                            android.os.Parcelable extra = raw.get(i);
                            if (extra instanceof android.net.Uri) {
                                result.add((android.net.Uri) extra);
                            }
                        }
                    }
                }
            }
        } catch (Throwable ignored) {
            // Malformed or unexpected EXTRA_STREAM payloads are ignored safely.
        }
        return result;
    }

    private void applyShellGeometry() {
        if (currentLayout == null) {
            currentLayout = HarpyLayout.resolve(this, layoutMode);
        }
        if (shellLayout == null) return;
        currentLayoutInstance = currentLayout;
        int navBar = navBarHeightPx > 0 ? navBarHeightPx : resourceDimen("navigation_bar_height");
        int bottomInset = lastImeInsetPx > 0 ? lastImeInsetPx : navBar;
        int composeBottom = navBar + (currentLayout.isTablet()
                ? dp(16)
                : (bottomAppBar ? dp((compactMode ? 50 : 60) + 16) : dp(16)));
        int actionBottom = navBar + (currentLayout.isTablet()
                ? dp(16)
                : dp(bottomAppBar ? 76 : 16));
        shellLayout.setSideColumnEnabled(sideColumnEnabled);
        int safeLeft = 0;
        int safeRight = 0;
        if (android.os.Build.VERSION.SDK_INT >= 28 && rootView != null) {
            try {
                android.view.WindowInsets insets = rootView.getRootWindowInsets();
                if (insets != null) {
                    android.view.DisplayCutout cutout = insets.getDisplayCutout();
                    if (cutout != null) {
                        safeLeft = Math.max(0, cutout.getSafeInsetLeft());
                        safeRight = Math.max(0, cutout.getSafeInsetRight());
                    }
                }
            } catch (Throwable ignored) {
            }
        }
        shellLayout.setSafeCutoutInsets(safeLeft, safeRight);
        shellLayout.applyGeometry(currentLayout, theme, statusBarHeightPx, navBar,
                bottomInset, composeBottom, actionBottom);
        if (sideColumn != null) {
            sideColumn.setInsets(statusBarHeightPx, bottomInset);
            sideColumn.onLayoutChanged(currentLayout, sideColumnEnabled);
        }
    }

    private void rebuildSidebar() {
        if (shellLayout == null || currentLayout == null) return;
        shellLayout.rebuildSidebar(currentLayout, theme, tabSpecs, currentIndex,
                activeListTabId, hasUnreadMentions(),
                currentIndex == PAGE_DRAWER && transientStack.isEmpty());
    }

    private void notifyPagesWindowSizeChanged() {
        for (HarpyPage page : new ArrayList<>(createdPages)) {
            try {
                page.onWindowSizeChanged(currentLayout);
            } catch (Throwable ignored) {
            }
        }
    }

    /**
     * When a transcript ChatPage opened from the Messages tab (e.g. tablet rail width)
     * widens into two-pane, move it into the Messages detail pane instead of leaving a
     * full-content transient above the list.
     */
    private boolean adoptTransientChatIntoTwoPane() {
        if (currentLayout == null || !currentLayout.canUseTwoPane()) return false;
        if (currentIndex != PAGE_MESSAGES
                || (activeListTabId != null && !activeListTabId.isEmpty())) {
            return false;
        }
        if (transientStack.size() != 1 || transientStack.peek() != currentPage
                || !(currentPage instanceof ChatPage)) {
            return false;
        }
        if (!(pages[PAGE_MESSAGES] instanceof MessagesPage)) return false;
        MessagesModel.Conversation conv = ((ChatPage) currentPage).getConversation();
        if (conv == null || conv.conversationId == null
                || conv.conversationId.isEmpty()) {
            return false;
        }
        showPage(PAGE_MESSAGES);
        ((MessagesPage) pages[PAGE_MESSAGES]).restoreActiveConversation(conv);
        return true;
    }

    private void syncDetailHostState() {
        if (detailHost == null) return;
        boolean show = detailHost.hasContent()
                && currentLayout != null
                && currentLayout.canUseTwoPane()
                && transientStack.isEmpty()
                && !showsLoginOverlay
                && underlyingPageSupportsDetail();
        detailHost.setPaneVisible(show);
        long selectedId = detailHost.hasContent() && currentLayout != null
                && currentLayout.canUseTwoPane()
                && detailHost.getRootModel() != null
                ? detailHost.getRootModel().tweetId : 0L;
        for (HarpyPage page : pages) {
            if (page != null) page.setSelectedDetailTweetId(selectedId);
        }
        for (ListTimelinePage listPage : listTabPages.values()) {
            if (listPage != null) listPage.setSelectedDetailTweetId(selectedId);
        }
        updateFab();
    }

    private HarpyPage underlyingPrimaryPage() {
        if (activeListTabId != null && !activeListTabId.isEmpty()) {
            return listTabPages.get(activeListTabId);
        }
        if (currentIndex >= 0 && currentIndex < pages.length) {
            return pages[currentIndex];
        }
        return null;
    }

    private boolean underlyingPageSupportsDetail() {
        if (transientStack.isEmpty()) {
            return currentPage != null && currentPage.supportsDetail();
        }
        HarpyPage primary = underlyingPrimaryPage();
        return primary != null && primary.supportsDetail();
    }

    private List<TweetModel> collectDetailModelsForState() {
        if (detailHost != null && detailHost.hasContent()) {
            return detailHost.getModels();
        }
        if (transientStack.isEmpty() || !underlyingPageSupportsDetail()) return null;
        List<TweetModel> models = new ArrayList<>();
        java.util.Iterator<HarpyPage> it = transientStack.descendingIterator();
        while (it.hasNext()) {
            HarpyPage page = it.next();
            if (!(page instanceof TweetDetailPage)) return null;
            TweetModel model = ((TweetDetailPage) page).getModel();
            if (model != null) models.add(model);
        }
        return models.isEmpty() ? null : models;
    }

    private void restoreDetailHostState(List<TweetModel> models) {
        if (models == null || models.isEmpty()) return;
        if (currentLayout == null || !underlyingPageSupportsDetail()) return;
        List<TweetModel> resolved = new ArrayList<>();
        for (TweetModel model : models) {
            if (model == null) continue;
            boolean empty = model.tweetId <= 0
                    && (model.text == null || model.text.isEmpty())
                    && (model.authorHandle == null || model.authorHandle.isEmpty());
            if (empty) continue;
            resolved.add(findRestoredDetailModel(model));
        }
        if (resolved.isEmpty()) return;
        if (currentLayout.canUseTwoPane() && detailHost != null) {
            detailHost.showRoot(resolved.get(0));
            for (int i = 1; i < resolved.size(); i++) {
                detailHost.pushNested(resolved.get(i));
            }
        } else {
            for (TweetModel model : resolved) {
                openTransientImmediate(new TweetDetailPage(this, this, model, theme,
                        getTransientTopInsetPx()));
            }
        }
        syncDetailHostState();
    }

    private TweetModel findRestoredDetailModel(TweetModel stub) {
        if (stub == null || stub.tweetId <= 0) return stub;
        if (timelinePage != null) {
            for (TweetModel item : timelinePage.getModels()) {
                if (item != null && item.tweetId == stub.tweetId
                        && item.text != null && !item.text.isEmpty()) {
                    return item;
                }
            }
        }
        HarpyPage active = underlyingPrimaryPage();
        if (active instanceof ListTimelinePage) {
            for (TweetModel item : ((ListTimelinePage) active).getModels()) {
                if (item != null && item.tweetId == stub.tweetId
                        && item.text != null && !item.text.isEmpty()) {
                    return item;
                }
            }
        } else if (active instanceof MentionsPage) {
            for (TweetModel item : ((MentionsPage) active).getModels()) {
                if (item != null && item.tweetId == stub.tweetId
                        && item.text != null && !item.text.isEmpty()) {
                    return item;
                }
            }
        }
        try {
            for (TweetModel item : TweetCache.load(this)) {
                if (item != null && item.tweetId == stub.tweetId
                        && item.text != null && !item.text.isEmpty()) {
                    return item;
                }
            }
        } catch (Throwable ignored) {
        }
        return stub;
    }

    private void writeDetailHostState(Bundle outState, List<TweetModel> models) {
        int count = models.size();
        long[] ids = new long[count];
        long[] created = new long[count];
        long[] parents = new long[count];
        String[] texts = new String[count];
        String[] names = new String[count];
        String[] handles = new String[count];
        String[] authorIds = new String[count];
        String[] avatars = new String[count];
        for (int i = 0; i < count; i++) {
            TweetModel model = models.get(i);
            if (model == null) model = new TweetModel();
            ids[i] = model.tweetId;
            created[i] = model.createdAtMs;
            parents[i] = model.parentTweetId;
            texts[i] = model.text != null ? model.text : "";
            names[i] = model.authorName != null ? model.authorName : "";
            handles[i] = model.authorHandle != null ? model.authorHandle : "";
            authorIds[i] = model.authorId != null ? model.authorId : "";
            avatars[i] = model.avatarUrl != null ? model.avatarUrl : "";
        }
        outState.putInt(STATE_DETAIL_COUNT, count);
        outState.putLongArray(STATE_DETAIL_IDS, ids);
        outState.putLongArray(STATE_DETAIL_CREATED, created);
        outState.putLongArray(STATE_DETAIL_PARENTS, parents);
        outState.putStringArray(STATE_DETAIL_TEXTS, texts);
        outState.putStringArray(STATE_DETAIL_NAMES, names);
        outState.putStringArray(STATE_DETAIL_HANDLES, handles);
        outState.putStringArray(STATE_DETAIL_AUTHOR_IDS, authorIds);
        outState.putStringArray(STATE_DETAIL_AVATARS, avatars);
    }

    private List<TweetModel> readDetailHostState(Bundle state) {
        if (state == null) return null;
        int count = state.getInt(STATE_DETAIL_COUNT, 0);
        if (count <= 0) return null;
        long[] ids = state.getLongArray(STATE_DETAIL_IDS);
        long[] created = state.getLongArray(STATE_DETAIL_CREATED);
        long[] parents = state.getLongArray(STATE_DETAIL_PARENTS);
        String[] texts = state.getStringArray(STATE_DETAIL_TEXTS);
        String[] names = state.getStringArray(STATE_DETAIL_NAMES);
        String[] handles = state.getStringArray(STATE_DETAIL_HANDLES);
        String[] authorIds = state.getStringArray(STATE_DETAIL_AUTHOR_IDS);
        String[] avatars = state.getStringArray(STATE_DETAIL_AVATARS);
        if (ids == null || ids.length < count) return null;
        List<TweetModel> models = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            TweetModel model = new TweetModel();
            model.tweetId = ids[i];
            if (created != null && i < created.length) model.createdAtMs = created[i];
            if (parents != null && i < parents.length) model.parentTweetId = parents[i];
            if (texts != null && i < texts.length && texts[i] != null) model.text = texts[i];
            if (names != null && i < names.length && names[i] != null) model.authorName = names[i];
            if (handles != null && i < handles.length && handles[i] != null) {
                model.authorHandle = handles[i];
            }
            if (authorIds != null && i < authorIds.length && authorIds[i] != null) {
                model.authorId = authorIds[i];
            }
            if (avatars != null && i < avatars.length && avatars[i] != null) {
                model.avatarUrl = avatars[i];
            }
            models.add(model);
        }
        return models;
    }

    private void syncDetailHostForLayoutChange() {
        if (detailHost == null || currentLayout == null) return;
        if (!currentLayout.canUseTwoPane()) {
            if (detailHost.hasContent()) {
                promoteDetailIfNeeded();
            }
            syncDetailHostState();
            return;
        }
        adoptTransientDetailIntoDetailHost();
        syncDetailHostState();
    }

    private void promoteDetailIfNeeded() {
        if (detailHost == null || !detailHost.hasContent()) return;
        if (currentLayout == null || currentLayout.canUseTwoPane()) return;
        if (!transientStack.isEmpty()) return;
        if (!underlyingPageSupportsDetail()) {
            detailHost.clear();
            return;
        }
        List<TweetDetailPage> pages = detailHost.detachAllAsPages();
        if (pages.isEmpty()) return;
        for (TweetDetailPage page : pages) {
            openTransientImmediate(page);
        }
    }

    private boolean adoptTransientDetailIntoDetailHost() {
        if (detailHost == null || currentLayout == null
                || !currentLayout.canUseTwoPane() || detailHost.hasContent()) {
            return false;
        }
        if (transientStack.isEmpty() || !underlyingPageSupportsDetail()) return false;
        List<TweetDetailPage> pages = new ArrayList<>();
        java.util.Iterator<HarpyPage> it = transientStack.descendingIterator();
        while (it.hasNext()) {
            HarpyPage page = it.next();
            if (!(page instanceof TweetDetailPage)) return false;
            pages.add((TweetDetailPage) page);
        }
        HarpyPage primary = underlyingPrimaryPage();
        if (primary == null) return false;
        while (!transientStack.isEmpty()) {
            HarpyPage page = transientStack.pop();
            createdPages.remove(page);
        }
        if (currentPage != null) currentPage.onHide();
        currentPage = primary;
        currentPage.onTopActionsModeChanged(floatingCompose);
        swapPageView(currentPage.onCreateView(), TRANSITION_NONE, -1);
        currentPage.onShow();
        rebuildTabs();
        syncPageActionFab();
        appBarHidden = false;
        detailHost.adoptPages(pages);
        syncChromeForStack();
        syncDetailHostState();
        updateFab();
        return true;
    }

    private void openTabletDrawer() {
        if (currentLayout == null || !currentLayout.isTablet()
                || rootView == null || isFinishing() || isDestroyed()) {
            return;
        }
        if (rootView.findViewWithTag("f4t_tablet_drawer") != null) return;
        HarpyOverlays.dismissAll(this, false);
        drawTabletDrawer();
    }

    private void drawTabletDrawer() {
        if (rootView == null) return;
        dismissTabletDrawer();
        final HarpyOverlays.OverlayFrame overlay =
                new HarpyOverlays.OverlayFrame(this);
        overlay.setTag("f4t_tablet_drawer");
        overlay.cancelable = true;
        overlay.dismissAction = new Runnable() {
            @Override
            public void run() {
                dismissTabletDrawer();
            }
        };
        overlay.setLayoutParams(new FrameLayout.LayoutParams(-1, -1));

        View scrim = new View(this);
        scrim.setBackgroundColor(0x99000000);
        scrim.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dismissTabletDrawer();
            }
        });
        overlay.addView(scrim, new FrameLayout.LayoutParams(-1, -1));

        FrameLayout panel = new FrameLayout(this);
        panel.setClickable(true);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(theme.solidCard1);
        panel.setBackground(bg);

        DrawerPage drawer = new DrawerPage(this, this, theme, statusBarHeightPx);
        panel.addView(drawer.onCreateView(), new FrameLayout.LayoutParams(-1, -1));
        int maxWidth = Math.max(dp(280), HarpyLayout.windowWidthPx(this) - dp(48));
        int panelWidth = Math.min(dp(320), maxWidth);
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(panelWidth, -1, Gravity.START);
        overlay.addView(panel, lp);

        rootView.addView(overlay, new FrameLayout.LayoutParams(-1, -1));
        tabletDrawerPage = drawer;
        drawer.onShow();
    }

    private void dismissTabletDrawer() {
        if (tabletDrawerPage != null) {
            try {
                tabletDrawerPage.onDestroy();
            } catch (Throwable ignored) {
            }
            tabletDrawerPage = null;
        }
        if (rootView != null) {
            View existing = rootView.findViewWithTag("f4t_tablet_drawer");
            if (existing != null) {
                rootView.removeView(existing);
            }
        }
    }

    private static final String EXTRA_DEEPLINK_CONSUMED = "f4t_deeplink_consumed";
    private static final String EXTRA_HOST_DEEP_LINK_INTENT = "com.x.deeplink.EXTRA_DEEP_LINK_INTENT";

    @SuppressWarnings("deprecation")
    private Intent unwrapIncomingIntent(Intent raw) {
        if (raw == null) return null;
        if ((raw.getFlags() & Intent.FLAG_ACTIVITY_LAUNCHED_FROM_HISTORY) != 0) {
            return null;
        }
        try {
            Intent nested;
            if (android.os.Build.VERSION.SDK_INT >= 33) {
                nested = raw.getParcelableExtra(EXTRA_HOST_DEEP_LINK_INTENT, Intent.class);
            } else {
                android.os.Parcelable extra = raw.getParcelableExtra(EXTRA_HOST_DEEP_LINK_INTENT);
                nested = extra instanceof Intent ? (Intent) extra : null;
            }
            if (nested != null) return nested;
        } catch (Throwable ignored) {
        }
        try {
            android.content.ClipData clip = raw.getClipData();
            if (clip != null && clip.getItemCount() > 0) {
                Intent clipIntent = clip.getItemAt(0).getIntent();
                if (clipIntent != null) return clipIntent;
            }
        } catch (Throwable ignored) {
        }
        return raw;
    }

    private void routeLaunchDeepLink(Intent intent) {
        if (intent == null) return;
        if ((intent.getFlags() & Intent.FLAG_ACTIVITY_LAUNCHED_FROM_HISTORY) != 0) return;
        if (intent.getBooleanExtra(EXTRA_DEEPLINK_CONSUMED, false)) return;
        if (showsLoginOverlay) return;
        Intent effective = unwrapIncomingIntent(intent);
        if (effective == null) return;
        String action = effective.getAction();
        if (Intent.ACTION_SEND.equals(action) || Intent.ACTION_SEND_MULTIPLE.equals(action)) {
            intent.putExtra(EXTRA_DEEPLINK_CONSUMED, true);
            final String sharedText = effective.getStringExtra(Intent.EXTRA_TEXT);
            final String trimmedText = sharedText != null ? sharedText.trim() : "";
            final List<android.net.Uri> sharedUris = extractSharedMediaUris(effective);
            if (!trimmedText.isEmpty() || !sharedUris.isEmpty()) {
                rootView.post(new Runnable() {
                    @Override
                    public void run() {
                        if (isFinishing() || isDestroyed()) return;
                        ComposePage cp = new ComposePage(HarpyActivity.this,
                                HarpyActivity.this, theme, getTransientTopInsetPx(), null, false);
                        if (!trimmedText.isEmpty()) {
                            cp.applyExternalDraft(trimmedText, 0L, "", "");
                        }
                        if (!sharedUris.isEmpty()) {
                            cp.addSharedMediaUris(sharedUris);
                        }
                        openTransient(cp);
                    }
                });
            }
            return;
        }
        if (!Intent.ACTION_VIEW.equals(action) || effective.getData() == null) {
            return;
        }
        final String url = effective.getDataString();
        if (url == null || url.isEmpty()) return;
        intent.putExtra(EXTRA_DEEPLINK_CONSUMED, true);
        rootView.post(new Runnable() {
            @Override
            public void run() {
                if (isFinishing() || isDestroyed()) return;
                if (!openXUrlInternally(url)) {
                    android.net.Uri parsed = null;
                    try {
                        parsed = android.net.Uri.parse(url);
                    } catch (Throwable ignored) {
                    }
                    String sch = parsed != null ? parsed.getScheme() : null;
                    if ("http".equalsIgnoreCase(sch) || "https".equalsIgnoreCase(sch)) {
                        openTransient(new WebviewPage(HarpyActivity.this, HarpyActivity.this,
                                theme, getTransientTopInsetPx(), url));
                    }
                }
            }
        });
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        routeLaunchDeepLink(intent);
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putInt(STATE_CURRENT_INDEX, currentIndex);
        outState.putString(STATE_LIST_TAB_ID, activeListTabId != null ? activeListTabId : "");
        String sectionToSave = pendingRestoreSettingsSection;
        if (sectionToSave == null) {
            SettingsPage activeSettings = findActiveSettingsPage();
            if (activeSettings != null) {
                sectionToSave = activeSettings.getSectionName();
            }
        }
        if (sectionToSave != null && !sectionToSave.isEmpty()) {
            outState.putString(STATE_SETTINGS_SECTION, sectionToSave);
        }
        MessagesModel.Conversation activeMessages = null;
        if (pages[PAGE_MESSAGES] instanceof MessagesPage) {
            activeMessages = ((MessagesPage) pages[PAGE_MESSAGES]).getActiveConversation();
        }
        if (activeMessages == null && currentIndex == PAGE_MESSAGES
                && currentPage instanceof ChatPage) {
            activeMessages = ((ChatPage) currentPage).getConversation();
        }
        if (activeMessages != null && activeMessages.conversationId != null
                && !activeMessages.conversationId.isEmpty()) {
            outState.putBoolean(STATE_MESSAGES_CONV_PRESENT, true);
            outState.putString(STATE_MESSAGES_CONV_ID, activeMessages.conversationId);
            outState.putString(STATE_MESSAGES_CONV_TITLE,
                    activeMessages.title != null ? activeMessages.title : "");
            outState.putString(STATE_MESSAGES_CONV_HANDLE,
                    activeMessages.handle != null ? activeMessages.handle : "");
            outState.putString(STATE_MESSAGES_CONV_PEER,
                    activeMessages.peerUserId != null ? activeMessages.peerUserId : "");
            outState.putString(STATE_MESSAGES_CONV_AVATAR,
                    activeMessages.avatarUrl != null ? activeMessages.avatarUrl : "");
            outState.putBoolean(STATE_MESSAGES_CONV_GROUP, activeMessages.isGroup);
            outState.putBoolean(STATE_MESSAGES_CONV_REQUEST, activeMessages.isRequest);
        }
        List<TweetModel> detailModels = collectDetailModelsForState();
        if (detailModels != null && !detailModels.isEmpty()) {
            writeDetailHostState(outState, detailModels);
        }
    }

    private MessagesModel.Conversation readMessagesConversation(Bundle state) {
        if (state == null || !state.getBoolean(STATE_MESSAGES_CONV_PRESENT, false)) {
            return null;
        }
        String id = state.getString(STATE_MESSAGES_CONV_ID, "");
        if (id == null || id.isEmpty()) return null;
        MessagesModel.Conversation conv = new MessagesModel.Conversation();
        conv.conversationId = id;
        conv.title = state.getString(STATE_MESSAGES_CONV_TITLE, "");
        conv.handle = state.getString(STATE_MESSAGES_CONV_HANDLE, "");
        conv.peerUserId = state.getString(STATE_MESSAGES_CONV_PEER, "");
        conv.avatarUrl = state.getString(STATE_MESSAGES_CONV_AVATAR, "");
        conv.isGroup = state.getBoolean(STATE_MESSAGES_CONV_GROUP, false);
        conv.isRequest = state.getBoolean(STATE_MESSAGES_CONV_REQUEST, false);
        return conv;
    }

    private void recreateKeepingSettings(String sectionName) {
        pendingRestoreSettingsSection = sectionName;
        recreate();
        overridePendingTransition(0, 0);
    }

    @Override
    public void onConfigurationChanged(Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        if (newConfig == null || isFinishing() || isDestroyed()) return;
        int statusBarHeight = resourceDimen("status_bar_height");
        int navBarHeight = resourceDimen("navigation_bar_height");
        statusBarHeightPx = statusBarHeight;
        navBarHeightPx = navBarHeight;
        HarpyLayout next = HarpyLayout.resolveStable(this, layoutMode, newConfig,
                currentLayout, lastImeInsetPx > 0);
        if (currentLayout != null && next.posture != currentLayout.posture) {
            android.util.Log.i("F4THarpy", "posture " + currentLayout.posture
                    + " -> " + next.posture + " window=" + next.widthDp + "x"
                    + next.heightDp + " tier=" + next.tier);
        }
        if (currentLayout != null && next.isTablet() != currentLayout.isTablet()) {
            // Mobile/tablet shell trees differ (capsule bar vs sidebar, page top insets),
            // so rebuild once while keeping the current page/settings section state.
            dismissTabletDrawer();
            recreate();
            overridePendingTransition(0, 0);
            return;
        }
        currentLayout = next;
        applyShellGeometry();
        rebuildTabs();
        syncDetailHostForLayoutChange();
        adoptTransientChatIntoTwoPane();
        notifyPagesWindowSizeChanged();
        SettingsPage activeSettings = findActiveSettingsPage();
        if (activeSettings != null) {
            activeSettings.setLayoutMode(layoutMode, currentLayout.isTablet(),
                    currentLayout.widthDp, currentLayout.heightDp);
        }
        if (topBar != null) {
            topBar.setPadding(0,
                    bottomAppBar ? dp(8) : statusBarHeight,
                    0,
                    bottomAppBar ? navBarHeight : dp(8));
        }
        applySystemBars();
        boolean nightNow = (newConfig.uiMode & Configuration.UI_MODE_NIGHT_MASK)
                == Configuration.UI_MODE_NIGHT_YES;
        int expectedSystemIndex = nightNow ? systemDarkIndex : systemLightIndex;
        int oppositeSystemIndex = nightNow ? systemLightIndex : systemDarkIndex;
        if (theme != null && theme.index == oppositeSystemIndex
                && expectedSystemIndex != oppositeSystemIndex) {
            theme = resolveTheme(expectedSystemIndex);
            stampThemePrefs(theme);
            savePreferences();
            applyTheme();
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        lastPauseTimeMs = System.currentTimeMillis();
        InlineMediaPlayer.pauseAll();
    }

    @Override
    protected void onResume() {
        super.onResume();
        boolean hasSession = HarpyAccount.readActiveUserId(this) > 0L;
        if (!hasSession) {
            if (!showsLoginOverlay) showLoginOverlay();
            return;
        }
        if (showsLoginOverlay) {
            if (loginAddMode) {
                long currentUid = HarpyAccount.readActiveUserId(this);
                int accountCount = HarpyAccount.listAccounts(this).size();
                if ((currentUid > 0L && currentUid != loginOverlayInitialUid)
                        || accountCount > loginOverlayInitialAccountCount) {
                    handleLoginSuccess();
                }
            } else if (hasSession) {
                handleLoginSuccess();
            }
            return;
        }
        if (HarpyAccount.syncActiveAccount(this)) {
            handleAccountSwitched();
        }
        maybeShowReturnDmReminder();
        DurableActionsQueue.flush(this);
        refreshVisibleNotificationsSettings();
        if (sideColumn != null) sideColumn.onResume();
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions,
                                           int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == 4301) {
            refreshVisibleNotificationsSettings();
        }
        HarpyPage visible = !transientStack.isEmpty() ? transientStack.peek() : currentPage;
        if (visible != null) {
            visible.onRequestPermissionsResult(requestCode, permissions, grantResults);
        }
    }

    private void refreshVisibleNotificationsSettings() {
        HarpyPage visible = !transientStack.isEmpty() ? transientStack.peek() : currentPage;
        if (visible instanceof NotificationsSettingsPage) {
            visible.onShow();
        }
    }

    private void maybeShowReturnDmReminder() {
        if (lastPauseTimeMs <= 0L) return;
        long awayMs = System.currentTimeMillis() - lastPauseTimeMs;
        if (awayMs < 30_000L) return;
        if (!InAppNotifBanner.isDmReturnBannerEnabled(this)) return;
        if (currentIndex == PAGE_MESSAGES && transientStack.isEmpty()) return;
        try {
            List<MessagesModel.Conversation> convs = HarpyBackend.get().dm().getConversations();
            int unread = 0;
            if (convs != null) {
                for (MessagesModel.Conversation c : convs) {
                    if (c != null && c.unread
                            && !DmLocalPrefs.isRequestBlocked(this, c.conversationId)
                            && !DmLocalPrefs.isConversationMuted(this, c.conversationId)) {
                        unread++;
                    }
                }
            }
            if (unread > 0) {
                final int count = unread;
                InAppNotifBanner.show(this, theme, HarpyIcons.Icon.BUBBLE_LEFT,
                        HarpyI18n.tf("notif.unread_dm_title", "%d unread message(s)",
                                Integer.valueOf(count)),
                        HarpyI18n.t("notif.tap_to_open_dm", "tap to open messages"),
                        new Runnable() {
                            @Override
                            public void run() {
                                while (!transientStack.isEmpty()) closeTransient();
                                showPage(PAGE_MESSAGES);
                            }
                        });
            }
        } catch (Throwable ignored) {
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (showsLoginOverlay && loginPage != null
                && loginPage.onActivityResult(requestCode, resultCode, data)) {
            return;
        }
        if (currentPage != null) {
            currentPage.onActivityResult(requestCode, resultCode, data);
        }
    }

    private void registerNetworkCallback() {
        if (networkCallbackRegistered) return;
        try {
            android.net.ConnectivityManager cm =
                    (android.net.ConnectivityManager) getSystemService(CONNECTIVITY_SERVICE);
            if (cm == null) return;
            networkCallback = new android.net.ConnectivityManager.NetworkCallback() {
                @Override
                public void onAvailable(android.net.Network network) {
                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            if (!isFinishing() && !isDestroyed()) {
                                DurableActionsQueue.flush(HarpyActivity.this);
                            }
                        }
                    });
                }
            };
            cm.registerDefaultNetworkCallback(networkCallback);
            networkCallbackRegistered = true;
        } catch (Throwable ignored) {
        }
    }

    private void unregisterNetworkCallback() {
        if (!networkCallbackRegistered || networkCallback == null) return;
        try {
            android.net.ConnectivityManager cm =
                    (android.net.ConnectivityManager) getSystemService(CONNECTIVITY_SERVICE);
            if (cm != null) cm.unregisterNetworkCallback(networkCallback);
        } catch (Throwable ignored) {
        }
        networkCallbackRegistered = false;
        networkCallback = null;
    }

    @Override
    protected void onDestroy() {
        InlineMediaPlayer.pauseAll();
        if (backendReadyListener != null) {
            HarpyAccount.removeBackendReadyListener(backendReadyListener);
            backendReadyListener = null;
        }
        unregisterNetworkCallback();
        dismissTabletDrawer();
        if (activeInstance == this) activeInstance = null;
        PageActionFab.destroyActive(this);
        removeImeInsetListener();
        HarpyOverlays.dismissAll(this, true);
        if (sideColumn != null) {
            sideColumn.destroy();
            sideColumn = null;
        }
        if (detailHost != null) detailHost.destroy();
        if (loginPage != null) {
            try {
                loginPage.destroy();
            } catch (Throwable ignored) {
            }
            loginPage = null;
        }
        for (HarpyPage page : new ArrayList<>(createdPages)) {
            try {
                page.onDestroy();
            } catch (Throwable ignored) {
            }
        }
        super.onDestroy();
    }

    @Override
    public void onBackPressed() {
        if (showsLoginOverlay) {
            if (loginAddMode) {
                dismissAddAccountOverlay();
            } else {
                finish();
            }
            return;
        }
        handleBack();
    }

    private void installImeInsetListener() {
        try {
            android.view.Window window = getWindow();
            if (window == null) return;
            window.setSoftInputMode(
                    android.view.WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE
                            | android.view.WindowManager.LayoutParams.SOFT_INPUT_STATE_HIDDEN);
            final View decor = window.getDecorView();
            if (decor == null) return;
            imeLayoutListener = new android.view.ViewTreeObserver.OnGlobalLayoutListener() {
                private final android.graphics.Rect visibleRect = new android.graphics.Rect();

                @Override
                public void onGlobalLayout() {
                    if (pageHost == null) return;
                    decor.getWindowVisibleDisplayFrame(visibleRect);
                    int rootHeight = decor.getHeight();
                    if (rootHeight <= 0) return;
                    int obscured = rootHeight - visibleRect.bottom;
                    int imeHeight = obscured > rootHeight / 6 ? obscured : 0;
                    if (imeHeight != lastImeInsetPx) {
                        lastImeInsetPx = imeHeight;
                        int bottomPad = imeHeight > 0 ? imeHeight
                                : (navBarHeightPx > 0 ? navBarHeightPx
                                        : resourceDimen("navigation_bar_height"));
                        pageHost.setPadding(pageHost.getPaddingLeft(), pageHost.getPaddingTop(),
                                pageHost.getPaddingRight(), bottomPad);
                        if (sideColumn != null) {
                            sideColumn.setInsets(statusBarHeightPx, bottomPad);
                        }
                    }
                }
            };
            decor.getViewTreeObserver().addOnGlobalLayoutListener(imeLayoutListener);
        } catch (Throwable ignored) {
        }
    }

    private void removeImeInsetListener() {
        try {
            if (imeLayoutListener != null && getWindow() != null
                    && getWindow().getDecorView() != null) {
                getWindow().getDecorView().getViewTreeObserver()
                        .removeOnGlobalLayoutListener(imeLayoutListener);
            }
        } catch (Throwable ignored) {
        }
        imeLayoutListener = null;
    }

    /** Dismisses the topmost f4t_* decor overlay (sheet/dialog/popup), if any. */
    private boolean dismissTopOverlay() {
        return HarpyOverlays.dismissTop(this);
    }

    private void handleBack() {
        if (dismissTopOverlay()) return;
        if (currentPage != null && currentPage.onBackPressed()) return;
        if (!transientStack.isEmpty()) {
            closeTransient();
            return;
        }
        if (detailHost != null && detailHost.handleBack()) return;
        int homeTarget = isTabVisible(PAGE_TIMELINE) ? PAGE_TIMELINE
                : firstVisiblePage();
        if (currentIndex != homeTarget) {
            showPage(homeTarget);
            return;
        }
        long now = System.currentTimeMillis();
        if (now - lastBackAt < 5000) {
            finish();
            return;
        }
        lastBackAt = now;
        showExitSnackBar();
    }

    private void showExitSnackBar() {
        if (rootView == null) return;
        final int gen = ++snackBarGen;
        if (exitSnackBar == null) {
            exitSnackBar = new TextView(this);
            exitSnackBar.setTextSize(14);
            exitSnackBar.setTypeface(Fonts.comfortaaLight(this));
            exitSnackBar.setGravity(Gravity.CENTER);
            exitSnackBar.setPadding(dp(18), dp(10), dp(18), dp(10));
        }
        exitSnackBar.setText(HarpyI18n.t("shell.press_back_exit",
                "press back again to exit harpy"));
        exitSnackBar.setTextColor(theme.text);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(theme.solidCard1);
        bg.setCornerRadius(dp(12));
        bg.setStroke(Math.max(1, dp(1)), theme.divider);
        exitSnackBar.setBackground(bg);
        if (exitSnackBar.getParent() instanceof ViewGroup) {
            ((ViewGroup) exitSnackBar.getParent()).removeView(exitSnackBar);
        }
        FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(-2, -2);
        params.gravity = Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL;
        params.bottomMargin = resourceDimen("navigation_bar_height")
                + (bottomAppBar ? dp(compactMode ? 62 : 72) : dp(18));
        rootView.addView(exitSnackBar, params);
        exitSnackBar.animate().cancel();
        exitSnackBar.setAlpha(0f);
        exitSnackBar.animate().alpha(1f).setDuration(180).start();
        exitSnackBar.postDelayed(new Runnable() {
            @Override
            public void run() {
                if (gen != snackBarGen || exitSnackBar == null) return;
                exitSnackBar.animate().alpha(0f).setDuration(200)
                        .withEndAction(new Runnable() {
                            @Override
                            public void run() {
                                if (gen == snackBarGen && exitSnackBar != null
                                        && exitSnackBar.getParent() instanceof ViewGroup) {
                                    ((ViewGroup) exitSnackBar.getParent()).removeView(exitSnackBar);
                                }
                            }
                        }).start();
            }
        }, 2500L);
    }

    // ---- navigation ----

    private void syncChromeForStack() {
        if (topBar == null) return;
        if (showsLoginOverlay) {
            topBar.setVisibility(View.GONE);
            return;
        }
        if (currentLayout != null && currentLayout.isTablet()) {
            topBar.animate().cancel();
            topBar.setVisibility(View.GONE);
            return;
        }
        boolean show = transientStack.isEmpty();
        if (show) {
            topBar.setVisibility(View.VISIBLE);
            topBar.setTranslationY(0f);
        } else {
            topBar.animate().cancel();
            topBar.setVisibility(View.GONE);
        }
    }

    private void showPage(int index) {
        if (index == PAGE_CUSTOMIZE) {
            onOpenTabCustomization();
            return;
        }
        dismissTabletDrawer();
        HarpyOverlays.dismissAll(this, false);
        if (detailHost != null) detailHost.clear();
        int prevOrder = tabVisualOrder(currentIndex, activeListTabId);
        int nextOrder = tabVisualOrder(index, "");
        int kind = (primaryHost.getChildCount() > 0 && (index != currentIndex || !activeListTabId.isEmpty() || !transientStack.isEmpty()))
                ? TRANSITION_TAB : TRANSITION_NONE;
        if (currentPage != null) currentPage.onHide();
        while (!transientStack.isEmpty()) {
            HarpyPage transientToClose = transientStack.pop();
            createdPages.remove(transientToClose);
            try {
                transientToClose.onDestroy();
            } catch (Throwable ignored) {
            }
        }
        activeListTabId = "";
        currentIndex = index;
        if (index == PAGE_MENTIONS && !latestMentionKey.isEmpty()
                && !latestMentionKey.equals(lastViewedMention)) {
            lastViewedMention = latestMentionKey;
            savePreferences();
        }
        currentPage = pages[index];
        currentPage.onTopActionsModeChanged(floatingCompose);
        swapPageView(currentPage.onCreateView(), kind, nextOrder >= prevOrder ? 1 : -1);
        currentPage.onShow();
        syncPageActionFab();
        rebuildTabs();
        syncChromeForStack();
        setAppBarHidden(false);
        updateFab();
    }

    private void showListTab(TabSpec spec) {
        if (spec == null || !spec.isList()) return;
        dismissTabletDrawer();
        HarpyOverlays.dismissAll(this, false);
        if (detailHost != null) detailHost.clear();
        int prevOrder = tabVisualOrder(currentIndex, activeListTabId);
        int nextOrder = tabVisualOrder(-1, spec.id);
        int kind = (primaryHost.getChildCount() > 0 && (!spec.id.equals(activeListTabId) || !transientStack.isEmpty()))
                ? TRANSITION_TAB : TRANSITION_NONE;
        if (currentPage != null) currentPage.onHide();
        while (!transientStack.isEmpty()) {
            HarpyPage transientToClose = transientStack.pop();
            createdPages.remove(transientToClose);
            try {
                transientToClose.onDestroy();
            } catch (Throwable ignored) {
            }
        }
        activeListTabId = spec.id;
        currentIndex = -1;
        pendingListId = spec.listId;
        pendingListName = spec.displayName();
        ListTimelinePage page = listTabPages.get(spec.id);
        if (page == null) {
            page = new ListTimelinePage(this, this, theme, getTopInsetPx(),
                    spec.listId, spec.displayName(), true);
            page.setFilterState(filterState);
            listTabPages.put(spec.id, page);
            createdPages.add(page);
        } else {
            page.setFilterState(filterState);
        }
        currentPage = page;
        currentPage.onTopActionsModeChanged(floatingCompose);
        swapPageView(currentPage.onCreateView(), kind, nextOrder >= prevOrder ? 1 : -1);
        currentPage.onShow();
        syncPageActionFab();
        rebuildTabs();
        syncChromeForStack();
        setAppBarHidden(false);
        updateFab();
    }

    private void openTransient(HarpyPage page) {
        openTransientWithKind(page, TRANSITION_PUSH);
    }

    private void openTransientImmediate(HarpyPage page) {
        openTransientWithKind(page, TRANSITION_NONE);
    }

    private void openTransientWithKind(HarpyPage page, int transitionKind) {
        InlineMediaPlayer.pauseAll();
        dismissTabletDrawer();
        HarpyOverlays.dismissAll(this, false);
        if (currentPage != null) currentPage.onHide();
        transientStack.push(page);
        currentPage = page;
        createdPages.add(page);
        try {
            page.onTopActionsModeChanged(floatingCompose);
            swapPageView(page.onCreateView(), transitionKind, 1);
            page.onShow();
            syncPageActionFab();
        } catch (Throwable t) {
            android.util.Log.e("F4T.HarpyActivity",
                    "transient page failed: " + page.getClass().getSimpleName(), t);
            transientStack.remove(page);
            createdPages.remove(page);
            try {
                page.onDestroy();
            } catch (Throwable ignored) {
            }
            if (!(page instanceof ErrorPage)) {
                ErrorPage err = new ErrorPage(this, this, theme,
                        getTransientTopInsetPx(), t.getMessage(), null);
                transientStack.push(err);
                currentPage = err;
                createdPages.add(err);
                swapPageView(err.onCreateView(), TRANSITION_NONE, 1);
                err.onShow();
                syncPageActionFab();
            }
        }
        appBarHidden = false;
        syncChromeForStack();
        syncDetailHostState();
        updateFab();
    }

    private void openErrorPage(String detail, String fallbackUrl) {
        openTransient(new ErrorPage(this, this, theme,
                getTransientTopInsetPx(), detail, fallbackUrl));
    }

    private void closeTransient() {
        if (transientStack.isEmpty()) return;
        dismissTabletDrawer();
        HarpyOverlays.dismissAll(this, false);
        HarpyPage closing = transientStack.pop();
        closing.onHide();
        try {
            closing.onDestroy();
        } catch (Throwable ignored) {
        }
        createdPages.remove(closing);
        if (transientStack.isEmpty()) {
            if (!activeListTabId.isEmpty()) {
                currentPage = listTabPages.get(activeListTabId);
                if (currentPage == null) {
                    activeListTabId = "";
                    currentIndex = firstVisiblePage();
                    currentPage = pages[currentIndex];
                }
            } else {
                if (currentIndex < 0 || currentIndex >= pages.length
                        || pages[currentIndex] == null) {
                    currentIndex = firstVisiblePage();
                }
                currentPage = pages[currentIndex];
            }
            rebuildTabs();
        } else {
            currentPage = transientStack.peek();
        }
        swapPageView(currentPage.onCreateView(), TRANSITION_POP, -1);
        currentPage.onShow();
        syncPageActionFab();
        appBarHidden = false;
        syncChromeForStack();
        syncDetailHostForLayoutChange();
        updateFab();
    }

    private int tabVisualOrder(int pageIndex, String listTabId) {
        if ((listTabId == null || listTabId.isEmpty()) && pageIndex == PAGE_DRAWER) return 0;
        int pos = 1;
        for (TabSpec spec : tabSpecs) {
            if (spec.hidden) continue;
            if (listTabId != null && !listTabId.isEmpty()) {
                if (spec.isList() && listTabId.equals(spec.id)) return pos;
            } else if (!spec.isList() && spec.pageIndex == pageIndex) {
                return pos;
            }
            pos++;
        }
        return pageIndex == PAGE_CUSTOMIZE ? pos + 1 : pos;
    }

    private void swapPageView(final View nextView, int kind, int direction) {
        if (primaryHost == null || nextView == null) return;
        transitionGen++;
        nextView.animate().cancel();
        if (nextView.getParent() instanceof ViewGroup) {
            ((ViewGroup) nextView.getParent()).removeView(nextView);
        }
        nextView.setAlpha(1f);
        nextView.setTranslationX(0f);

        int existingCount = primaryHost.getChildCount();
        final View oldView = existingCount > 0 ? primaryHost.getChildAt(existingCount - 1) : null;
        for (int i = existingCount - 2; i >= 0; i--) {
            View stale = primaryHost.getChildAt(i);
            stale.animate().cancel();
            primaryHost.removeViewAt(i);
        }
        if (oldView == nextView) {
            if (oldView != null) {
                oldView.animate().cancel();
                oldView.setAlpha(1f);
                oldView.setTranslationX(0f);
            }
            return;
        }

        int hostWidth = primaryHost.getWidth();
        if (theme.performanceMode || kind == TRANSITION_NONE || oldView == null || hostWidth <= 0) {
            if (oldView != null) oldView.animate().cancel();
            primaryHost.removeAllViews();
            primaryHost.addView(nextView, new FrameLayout.LayoutParams(-1, -1));
            return;
        }

        oldView.animate().cancel();
        final PathInterpolator easing = new PathInterpolator(0.2f, 0f, 0f, 1f);
        if (kind == TRANSITION_POP) {
            primaryHost.addView(nextView, 0, new FrameLayout.LayoutParams(-1, -1));
            nextView.setTranslationX(-hostWidth * 0.05f);
            nextView.setAlpha(0.85f);
            nextView.animate()
                    .translationX(0f)
                    .alpha(1f)
                    .setDuration(180)
                    .setInterpolator(easing)
                    .start();
            oldView.animate()
                    .translationX(hostWidth * 0.20f)
                    .alpha(0f)
                    .setDuration(180)
                    .setInterpolator(easing)
                    .withEndAction(new Runnable() {
                        @Override
                        public void run() {
                            if (oldView.getParent() == primaryHost && oldView != nextView) {
                                primaryHost.removeView(oldView);
                            }
                            oldView.setAlpha(1f);
                            oldView.setTranslationX(0f);
                        }
                    })
                    .start();
            return;
        }

        primaryHost.addView(nextView, new FrameLayout.LayoutParams(-1, -1));
        if (kind == TRANSITION_PUSH) {
            nextView.setTranslationX(hostWidth * 0.16f);
            nextView.setAlpha(0f);
            nextView.animate()
                    .translationX(0f)
                    .alpha(1f)
                    .setDuration(220)
                    .setInterpolator(easing)
                    .start();
            oldView.animate()
                    .translationX(-hostWidth * 0.05f)
                    .alpha(0f)
                    .setDuration(160)
                    .setInterpolator(easing)
                    .withEndAction(new Runnable() {
                        @Override
                        public void run() {
                            if (oldView.getParent() == primaryHost && oldView != nextView) {
                                primaryHost.removeView(oldView);
                            }
                            oldView.setAlpha(1f);
                            oldView.setTranslationX(0f);
                        }
                    })
                    .start();
            return;
        }

        // TRANSITION_TAB
        float shift = dp(28) * (direction >= 0 ? 1f : -1f);
        float startShift = (currentIndex == PAGE_DRAWER && activeListTabId.isEmpty()) ? 0f : shift;
        nextView.setTranslationX(startShift);
        nextView.setAlpha(0f);
        nextView.animate()
                .translationX(0f)
                .alpha(1f)
                .setDuration(200)
                .setInterpolator(easing)
                .start();
        oldView.animate()
                .translationX(-shift * 0.6f)
                .alpha(0f)
                .setDuration(160)
                .setInterpolator(easing)
                .withEndAction(new Runnable() {
                    @Override
                    public void run() {
                        if (oldView.getParent() == primaryHost && oldView != nextView) {
                            primaryHost.removeView(oldView);
                        }
                        oldView.setAlpha(1f);
                        oldView.setTranslationX(0f);
                    }
                })
                .start();
    }

    // ---- top capsule bar ----

    private LinearLayout buildTopBar(int statusBarHeight) {
        LinearLayout holder = new LinearLayout(this);
        holder.setOrientation(LinearLayout.VERTICAL);
        holder.setPadding(0,
                bottomAppBar ? dp(8) : statusBarHeight,
                0,
                bottomAppBar ? resourceDimen("navigation_bar_height") : dp(8));
        tabsScroller = new HorizontalScrollView(this);
        tabsScroller.setHorizontalScrollBarEnabled(false);
        tabsScroller.setClipToPadding(false);
        tabsScroller.setFillViewport(true);
        tabsRow = new LinearLayout(this);
        tabsRow.setOrientation(LinearLayout.HORIZONTAL);
        tabsRow.setGravity(Gravity.CENTER_HORIZONTAL | Gravity.CENTER_VERTICAL);
        tabsRow.setPadding(dp(16), 0, dp(16), 0);
        tabsScroller.addView(tabsRow, new HorizontalScrollView.LayoutParams(-2, -2));
        holder.addView(tabsScroller);
        return holder;
    }

    private void rebuildTabs() {
        if (tabsRow == null) return;
        tabsRow.removeAllViews();
        View selectedTab = null;

        // Fixed tab 0: Drawer
        boolean drawerSelected = activeListTabId.isEmpty()
                && currentIndex == PAGE_DRAWER && transientStack.isEmpty();
        View drawerTab = buildTab(PAGE_DRAWER, drawerSelected);
        HarpyA11y.tab(drawerTab, HarpyI18n.t("tab.menu", "menu"), drawerSelected);
        tabsRow.addView(drawerTab);
        if (activeListTabId.isEmpty() && currentIndex == PAGE_DRAWER) selectedTab = drawerTab;

        // Dynamic ordered tabs (defaults + up to 10 list tabs)
        for (TabSpec spec : tabSpecs) {
            if (spec.hidden) continue;
            boolean selected;
            if (spec.isList()) {
                selected = spec.id.equals(activeListTabId) && transientStack.isEmpty();
            } else {
                selected = activeListTabId.isEmpty() && currentIndex == spec.pageIndex
                        && transientStack.isEmpty();
            }
            View tab = buildDynamicTab(spec, selected);
            tabsRow.addView(tab);
            if (selected) selectedTab = tab;
        }

        final View target = selectedTab;
        if (target != null) {
            tabsScroller.post(new Runnable() {
                @Override
                public void run() {
                    int scrollWidth = tabsScroller.getWidth();
                    int targetCenter = target.getLeft() + target.getWidth() / 2;
                    int desired = targetCenter - scrollWidth / 2;
                    int max = Math.max(0, tabsRow.getWidth() - scrollWidth);
                    desired = Math.max(0, Math.min(desired, max));
                    tabsScroller.smoothScrollTo(desired, 0);
                }
            });
        }
        rebuildSidebar();
    }

    private View buildDynamicTab(final TabSpec spec, boolean selected) {
        LinearLayout tab = new LinearLayout(this);
        tab.setOrientation(LinearLayout.HORIZONTAL);
        tab.setGravity(Gravity.CENTER);
        tab.setPadding(dp(16), 0, dp(16), 0);
        GradientDrawable bg = new GradientDrawable();
        bg.setCornerRadius(dp(12));
        bg.setColor(selected ? theme.alternateCard
                : HarpyTheme.withAlpha(theme.alternateCard, 0xB8));
        int fg = selected ? theme.accent : theme.text;
        tab.setBackground(bg);

        HarpyIcons.Icon icon = TabSpec.resolveIcon(spec.iconKey);
        if (icon != null) {
            android.widget.ImageView image = HarpyIcons.create(this, icon, dp(20), fg);
            image.setLayoutParams(new LinearLayout.LayoutParams(dp(20), dp(20)));
            tab.addView(image);
        } else {
            TextView glyph = new TextView(this);
            glyph.setText(TabSpec.resolveGlyph(spec));
            glyph.setTextSize(20);
            glyph.setTextColor(fg);
            glyph.setGravity(Gravity.CENTER);
            tab.addView(glyph);
        }

        String dynamicLabel = resolveDynamicTabLabel(spec);
        if (!dynamicLabel.isEmpty()) {
            TextView label = new TextView(this);
            label.setText(dynamicLabel);
            label.setTextSize(16);
            label.setTypeface(Fonts.comfortaa(this, false));
            label.setTextColor(fg);
            label.setVisibility(selected ? View.VISIBLE : View.GONE);
            LinearLayout.LayoutParams labelParams = new LinearLayout.LayoutParams(-2, -2);
            labelParams.leftMargin = dp(8);
            label.setLayoutParams(labelParams);
            tab.addView(label);
        }

        int tabHeight = dp(compactMode ? 44 : 52);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-2, tabHeight);
        params.leftMargin = dp(8);
        HarpyA11y.tab(tab, dynamicLabel.isEmpty() ? spec.displayName() : dynamicLabel, selected);
        tab.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (spec.isList()) {
                    showListTab(spec);
                } else {
                    showPage(spec.pageIndex);
                }
            }
        });
        if (!spec.isList() && spec.pageIndex == PAGE_MENTIONS && hasUnreadMentions()) {
            FrameLayout badgeWrap = new FrameLayout(this);
            badgeWrap.setLayoutParams(params);
            badgeWrap.addView(tab, new FrameLayout.LayoutParams(-2, tabHeight));
            View dot = new View(this);
            GradientDrawable dotBg = new GradientDrawable();
            dotBg.setShape(GradientDrawable.OVAL);
            dotBg.setColor(theme.primary);
            dot.setBackground(dotBg);
            FrameLayout.LayoutParams dotParams = new FrameLayout.LayoutParams(dp(12), dp(12));
            dotParams.gravity = Gravity.TOP | Gravity.START;
            badgeWrap.addView(dot, dotParams);
            return badgeWrap;
        }
        tab.setLayoutParams(params);
        return tab;
    }

    private String resolveDynamicTabLabel(TabSpec spec) {
        String label = spec.displayName();
        return label != null ? label.trim() : "";
    }

    private String tabLabelFor(int index) {
        switch (index) {
            case PAGE_TIMELINE:
                return HarpyI18n.t("tab.timeline", "timeline");
            case PAGE_MEDIA:
                return HarpyI18n.t("tab.media", "media");
            case PAGE_MENTIONS:
                return HarpyI18n.t("tab.mentions", "mentions");
            case PAGE_SEARCH:
                return HarpyI18n.t("tab.search", "search");
            case PAGE_MESSAGES:
                return HarpyI18n.t("tab.messages", "messages");
            case PAGE_COMMUNITIES:
                return HarpyI18n.t("tab.communities", "communities");
            case PAGE_CUSTOMIZE:
                return HarpyI18n.t("tab.customize", "customize");
            default:
                return "";
        }
    }

    private View buildTab(final int index, boolean selected) {
        LinearLayout tab = new LinearLayout(this);
        tab.setOrientation(LinearLayout.HORIZONTAL);
        tab.setGravity(Gravity.CENTER);
        tab.setPadding(dp(16), 0, dp(16), 0);
        int fg;
        GradientDrawable bg = new GradientDrawable();
        bg.setCornerRadius(dp(12));
        if (index == PAGE_CUSTOMIZE) {
            bg.setColor(android.graphics.Color.TRANSPARENT);
            fg = selected ? theme.accent : theme.text;
        } else if (index == PAGE_DRAWER) {
            bg.setColor(selected ? theme.primary
                    : HarpyTheme.withAlpha(theme.alternateCard, 0xB8));
            fg = selected ? theme.onPrimary : theme.text;
        } else {
            bg.setColor(selected ? theme.alternateCard
                    : HarpyTheme.withAlpha(theme.alternateCard, 0xB8));
            fg = selected ? theme.accent : theme.text;
        }
        tab.setBackground(bg);

        HarpyIcons.Icon tabIcon = TAB_ICONS[index];
        if (tabIcon != null) {
            android.widget.ImageView image = HarpyIcons.create(this, tabIcon, dp(20), fg);
            image.setLayoutParams(new LinearLayout.LayoutParams(dp(20), dp(20)));
            tab.addView(image);
        } else {
            TextView icon = new TextView(this);
            icon.setText(TAB_GLYPHS[index]);
            icon.setTextSize(20);
            icon.setTextColor(fg);
            icon.setGravity(Gravity.CENTER);
            tab.addView(icon);
        }

        if (index != PAGE_CUSTOMIZE) {
            String tabLabel = tabLabelFor(index);
            if (!tabLabel.isEmpty()) {
                TextView label = new TextView(this);
                label.setText(tabLabel);
                label.setTextSize(16);
                label.setTypeface(Fonts.comfortaa(this, false));
                label.setTextColor(fg);
                label.setVisibility(selected ? View.VISIBLE : View.GONE);
                LinearLayout.LayoutParams labelParams =
                        new LinearLayout.LayoutParams(-2, -2);
                labelParams.leftMargin = dp(8);
                label.setLayoutParams(labelParams);
                tab.addView(label);
            }
        }

        int tabHeight = dp(compactMode ? 44 : 52);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-2, tabHeight);
        if (index > 0) params.leftMargin = dp(8);
        tab.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (index == PAGE_CUSTOMIZE) {
                    onOpenTabCustomization();
                } else {
                    showPage(index);
                }
            }
        });
        if (index == PAGE_MENTIONS && hasUnreadMentions()) {
            FrameLayout badgeWrap = new FrameLayout(this);
            badgeWrap.setLayoutParams(params);
            badgeWrap.addView(tab, new FrameLayout.LayoutParams(-2, tabHeight));
            View dot = new View(this);
            GradientDrawable dotBg = new GradientDrawable();
            dotBg.setShape(GradientDrawable.OVAL);
            dotBg.setColor(theme.primary);
            dot.setBackground(dotBg);
            FrameLayout.LayoutParams dotParams = new FrameLayout.LayoutParams(dp(12), dp(12));
            dotParams.gravity = Gravity.TOP | Gravity.START;
            badgeWrap.addView(dot, dotParams);
            return badgeWrap;
        }
        tab.setLayoutParams(params);
        return tab;
    }

    private boolean hasUnreadMentions() {
        return !latestMentionKey.isEmpty() && !latestMentionKey.equals(lastViewedMention);
    }

    private void updateAppBarVisibility(boolean hidden) {
        if (topBar == null) return;
        if (currentLayout != null && currentLayout.isTablet()) {
            appBarHidden = false;
            topBar.animate().cancel();
            topBar.setVisibility(View.GONE);
            return;
        }
        if (appBarHidden == hidden) {
            appBarHidden = hidden;
            return;
        }
        appBarHidden = hidden;
        float targetY = hidden
                ? (bottomAppBar ? topBar.getHeight() : -topBar.getHeight()) : 0f;
        topBar.animate().translationY(targetY).setDuration(250)
                .setInterpolator(new AccelerateDecelerateInterpolator()).start();
        updateFab();
    }

    private FrameLayout buildComposeFab(int navBarHeight) {
        FrameLayout fab = new FrameLayout(this);
        fab.setPadding(dp(16), dp(16), dp(16), dp(16));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(theme.alternateCard);
        bg.setCornerRadius(dp(12));
        fab.setBackground(bg);
        composeFabIcon = HarpyIcons.create(this, HarpyIcons.Icon.FEATHER, dp(20),
                theme.text);
        FrameLayout.LayoutParams iconParams =
                new FrameLayout.LayoutParams(dp(20), dp(20));
        iconParams.gravity = Gravity.CENTER;
        composeFabIcon.setLayoutParams(iconParams);
        fab.addView(composeFabIcon, iconParams);
        fab.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openComposer();
            }
        });
        FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(-2, -2);
        params.gravity = Gravity.BOTTOM | Gravity.END;
        params.rightMargin = dp(16);
        params.bottomMargin = navBarHeight
                + (bottomAppBar ? dp((compactMode ? 50 : 60) + 16) : dp(16));
        fab.setLayoutParams(params);
        fab.setVisibility(View.GONE);
        return fab;
    }

    private void updateFab() {
        if (composeFab == null) return;
        boolean onFeed = !activeListTabId.isEmpty()
                || (currentIndex >= PAGE_TIMELINE && currentIndex <= PAGE_SEARCH);
        boolean detailOpen = detailHost != null && detailHost.isPaneVisible();
        boolean show = floatingCompose && transientStack.isEmpty() && onFeed && !appBarHidden
                && !detailOpen
                && (pageActionFab == null || !pageActionFab.hasActions());
        if (show == fabVisible && (show ? composeFab.getVisibility() == View.VISIBLE
                : composeFab.getVisibility() != View.VISIBLE)) {
            return;
        }
        fabVisible = show;
        composeFab.animate().cancel();
        if (theme.performanceMode) {
            composeFab.setAlpha(1f);
            composeFab.setScaleX(1f);
            composeFab.setScaleY(1f);
            composeFab.setVisibility(show ? View.VISIBLE : View.GONE);
            return;
        }
        if (show) {
            if (composeFab.getVisibility() != View.VISIBLE) {
                composeFab.setAlpha(0f);
                composeFab.setScaleX(0.8f);
                composeFab.setScaleY(0.8f);
                composeFab.setVisibility(View.VISIBLE);
            }
            composeFab.animate()
                    .alpha(1f).scaleX(1f).scaleY(1f)
                    .setDuration(250L)
                    .setInterpolator(new AccelerateDecelerateInterpolator())
                    .start();
        } else if (composeFab.getVisibility() == View.VISIBLE) {
            composeFab.animate()
                    .alpha(0f).scaleX(0.8f).scaleY(0.8f)
                    .setDuration(250L)
                    .setInterpolator(new AccelerateDecelerateInterpolator())
                    .withEndAction(new Runnable() {
                        @Override
                        public void run() {
                            if (!fabVisible && composeFab != null) {
                                composeFab.setVisibility(View.GONE);
                            }
                        }
                    })
                    .start();
        }
    }

    private void restyleFab() {
        if (composeFab == null) return;
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(theme.alternateCard);
        bg.setCornerRadius(dp(12));
        composeFab.setBackground(bg);
        if (composeFabIcon != null) {
            HarpyIcons.setColor(composeFabIcon, theme.text);
        }
        if (pageActionFab != null) {
            pageActionFab.setTheme(theme);
        }
    }

    private boolean isTabVisible(int pageIndex) {
        return (hiddenTabsMask & (1 << pageIndex)) == 0;
    }

    private int firstVisiblePage() {
        int[] order = {PAGE_TIMELINE, PAGE_MEDIA, PAGE_MENTIONS, PAGE_SEARCH,
                PAGE_COMMUNITIES, PAGE_MESSAGES};
        for (int page : order) {
            if (isTabVisible(page)) return page;
        }
        return PAGE_TIMELINE;
    }

    // ---- theme ----

    private void applyTheme() {
        dismissTabletDrawer();
        currentThemeInstance = theme;
        rootView.setBackground(backgroundDrawable());
        applySystemBars();
        restyleFab();
        rebuildTabs();
        for (HarpyPage page : new ArrayList<>(createdPages)) {
            page.onThemeChanged(theme);
        }
        if (detailHost != null) detailHost.onThemeChanged(theme);
        if (sideColumn != null) sideColumn.setTheme(theme);
        applyShellGeometry();
    }

    @SuppressWarnings("deprecation")
    private void applySystemBars() {
        android.view.Window window = getWindow();
        if (window == null) return;
        window.addFlags(android.view.WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
        window.clearFlags(android.view.WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS
                | android.view.WindowManager.LayoutParams.FLAG_TRANSLUCENT_NAVIGATION);
        int statusColor = android.graphics.Color.TRANSPARENT;
        int navColor = android.graphics.Color.TRANSPARENT;
        if (theme.backgroundColors.length > 0) {
            if (android.graphics.Color.alpha(theme.statusBarColor) > 0) {
                statusColor = HarpyTheme.compositeOver(theme.statusBarColor,
                        theme.backgroundColors[0]);
            }
            if (android.graphics.Color.alpha(theme.navBarColor) > 0) {
                navColor = HarpyTheme.compositeOver(theme.navBarColor,
                        theme.backgroundColors[theme.backgroundColors.length - 1]);
            }
        }
        window.setStatusBarColor(statusColor);
        window.setNavigationBarColor(navColor);
        View decor = window.getDecorView();
        if (decor == null) return;
        int flags = View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION;
        if (!theme.dark) {
            flags |= View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
            flags |= View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;
        }
        decor.setSystemUiVisibility(flags);
    }

    // ---- TimelinePage.Host ----

    @Override
    public void onNotificationsUpdated(List<Object> items) {
        String key = NotificationModel.latestKey(items);
        if (key.isEmpty()) return;
        boolean isFresh = !latestMentionKey.isEmpty()
                && !key.equals(latestMentionKey)
                && !key.equals(lastBannerMentionKey);
        latestMentionKey = key;
        if (currentIndex == PAGE_MENTIONS && transientStack.isEmpty()) {
            lastViewedMention = key;
            savePreferences();
        } else if (isFresh && InAppNotifBanner.isBannerEnabled(this)) {
            lastBannerMentionKey = key;
            InAppNotifBanner.show(this, theme, HarpyIcons.Icon.INFO,
                    HarpyI18n.t("notif.new_activity", "new activity"),
                    HarpyI18n.t("notif.tap_to_open_mentions", "tap to view notifications"),
                    new Runnable() {
                        @Override
                        public void run() {
                            while (!transientStack.isEmpty()) closeTransient();
                            showPage(PAGE_MENTIONS);
                        }
                    });
        }
        rebuildTabs();
    }

    @Override
    public void openTweetDetail(TweetModel model) {
        if (model == null) return;
        if (detailHost != null && currentLayout != null
                && currentLayout.canUseTwoPane()
                && transientStack.isEmpty()
                && underlyingPageSupportsDetail()) {
            detailHost.showRoot(model);
            syncDetailHostState();
            return;
        }
        openTransient(new TweetDetailPage(this, this, model, theme, getTransientTopInsetPx()));
    }

    @Override
    public void openAuthor(TweetModel model) {
        openAuthorWithTab(model, UserProfilePage.TAB_TIMELINE);
    }

    private void openAuthorWithTab(TweetModel model, int tabId) {
        List<TweetModel> authorTweets = new ArrayList<>();
        if (model != null && model.authorHandle != null
                && !model.authorHandle.isEmpty()) {
            for (TweetModel item : timelinePage.getModels()) {
                if (item != null && model.authorHandle.equals(item.authorHandle)) {
                    authorTweets.add(item);
                }
            }
        }
        UserProfilePage page = new UserProfilePage(this, this, model, authorTweets,
                theme, getTransientTopInsetPx());
        page.setInitialTabId(tabId);
        openTransient(page);
    }

    void openMiniProfile(final String handle, final String displayName,
                         final String avatarUrl, final String userId) {
        if (handle == null || handle.isEmpty()) {
            TweetModel seed = new TweetModel();
            seed.authorName = displayName != null ? displayName : "";
            seed.avatarUrl = avatarUrl != null ? avatarUrl : "";
            seed.authorId = userId != null ? userId : "";
            openAuthorWithTab(seed, UserProfilePage.TAB_TIMELINE);
            return;
        }
        MiniProfileSheet.show(this, theme, handle, displayName, avatarUrl, userId,
                new MiniProfileSheet.Callbacks() {
                    @Override
                    public void onViewProfile(String targetHandle) {
                        TweetModel seed = new TweetModel();
                        seed.authorHandle = targetHandle != null ? targetHandle : handle;
                        seed.authorName = displayName != null ? displayName : "";
                        seed.avatarUrl = avatarUrl != null ? avatarUrl : "";
                        seed.authorId = userId != null ? userId : "";
                        openAuthorWithTab(seed, UserProfilePage.TAB_TIMELINE);
                    }

                    @Override
                    public void onMessage(String targetUserId, String targetHandle,
                                          String targetDisplayName, String targetAvatarUrl) {
                        MessagesModel.Conversation conv = null;
                        String uid = targetUserId != null ? targetUserId : "";
                        String h = targetHandle != null ? targetHandle : "";
                        try {
                            List<MessagesModel.Conversation> existing =
                                    HarpyBackend.get().dm().getConversations();
                            if (existing != null) {
                                for (MessagesModel.Conversation c : existing) {
                                    if (c == null) continue;
                                    if (!uid.isEmpty() && uid.equals(c.peerUserId)) {
                                        conv = c;
                                        break;
                                    }
                                    if (!h.isEmpty() && c.handle != null
                                            && h.equalsIgnoreCase(c.handle)) {
                                        conv = c;
                                        break;
                                    }
                                }
                            }
                        } catch (Throwable ignored) {
                        }
                        if (conv == null) {
                            conv = new MessagesModel.Conversation();
                            conv.peerUserId = uid;
                            conv.handle = h;
                            conv.title = (targetDisplayName != null && !targetDisplayName.isEmpty())
                                    ? targetDisplayName : (h.isEmpty() ? "" : "@" + h);
                            conv.avatarUrl = targetAvatarUrl != null ? targetAvatarUrl : "";
                            if (!uid.isEmpty()) {
                                long myUid = HarpyAccount.readActiveUserId(HarpyActivity.this);
                                try {
                                    long peer = Long.parseLong(uid);
                                    if (myUid > 0L && peer > 0L) {
                                        conv.conversationId = Math.min(myUid, peer)
                                                + "-" + Math.max(myUid, peer);
                                    }
                                } catch (NumberFormatException ignored) {
                                }
                            }
                        }
                        onOpenConversation(conv);
                    }
                });
    }

    @Override
    public void openComposer() {
        openTransient(new ComposePage(this, this, theme, getTransientTopInsetPx(), null, false));
    }

    @Override
    public void openFilter() {
        openTransient(new FilterSettingsPage(this, this, theme, getTransientTopInsetPx()));
    }

    private void applyFilterState() {
        FilterState.current = filterState;
        if (timelinePage != null) timelinePage.setFilterState(filterState);
        for (ListTimelinePage lp : listTabPages.values()) {
            if (lp != null) lp.setFilterState(filterState);
        }
        for (HarpyPage page : transientStack) {
            if (page instanceof ListTimelinePage) {
                ((ListTimelinePage) page).setFilterState(filterState);
            }
        }
        for (HarpyPage page : new ArrayList<>(createdPages)) {
            if (page instanceof TimelinePage || page instanceof ListTimelinePage) continue;
            page.onFilterStateChanged();
        }
    }

    @Override
    public void openReply(TweetModel model) {
        openTransient(new ComposePage(this, this, theme, getTransientTopInsetPx(), model, false));
    }

    @Override
    public void openQuote(TweetModel model) {
        openTransient(new ComposePage(this, this, theme, getTransientTopInsetPx(), model, true));
    }

    @Override
    public void openArticle(String articleRestId) {
        openArticle(articleRestId, "", "", "");
    }

    void openArticle(String articleRestId, String title, String previewText, String coverUrl) {
        if (articleRestId == null || articleRestId.isEmpty()) return;
        ArticleReaderPage reader = new ArticleReaderPage(this, this, theme,
                getTransientTopInsetPx(), articleRestId);
        reader.setSeed(title, previewText, coverUrl);
        openTransient(reader);
    }

    @Override
    public void onArticleReaderBack() {
        closeTransient();
    }

    @Override
    public void openArticleWebFallback(String url) {
        if (url == null || url.trim().isEmpty()) return;
        openTransient(new WebviewPage(this, this, theme, getTransientTopInsetPx(), url));
    }

    public void openLikers(TweetModel model) {
        String url = model != null && model.tweetId > 0
                ? "https://twitter.com/i/status/" + model.tweetId + "/likes"
                : "https://twitter.com/i/status/";
        openTransient(new UserListPage(this, this, theme, getTransientTopInsetPx(),
                HarpyI18n.t("tweet.liked_by_title", "liked by"),
                HarpyI18n.t("tweet.no_likers", "no likers"),
                url, "LIKERS", true));
    }

    @Override
    public void openRetweeters(TweetModel model) {
        String url = model != null && model.tweetId > 0
                ? "https://twitter.com/i/status/" + model.tweetId + "/retweets"
                : "https://twitter.com/i/status/";
        openTransient(new UserListPage(this, this, theme, getTransientTopInsetPx(),
                HarpyI18n.t("tweet.retweeted_by_title", "retweeted by"),
                HarpyI18n.t("tweet.no_retweeters", "no retweeters"),
                url, "REPOSTERS", true));
    }

    // ---- ComposePage.Host ----

    @Override
    public void onComposeClose() {
        if (timelinePage != null) {
            timelinePage.refreshHome();
        }
        closeTransient();
    }

    @Override
    public void onPostPublished(long tweetId) {
        onPostPublished(tweetId, null);
    }

    @Override
    public void onPostPublished(long tweetId, String text) {
        if (timelinePage != null) {
            timelinePage.prependOwnTweet(tweetId, text);
        }
    }

    @Override
    public void switchAccount(long userId) {
        onSwitchAccount(userId);
    }

    // ---- FilterSettingsPage.Host ----

    @Override
    public void onFilterStateChanged() {
        savePreferences();
        applyFilterState();
    }

    @Override
    public void onFilterClose() {
        closeTransient();
    }

    // ---- CustomThemePage.Host ----

    @Override
    public void onCustomThemeSaved(HarpyTheme saved) {
        int slot;
        if (pendingCustomEditIndex >= 0
                && pendingCustomEditIndex < customThemes.size()) {
            slot = pendingCustomEditIndex;
        } else {
            slot = customThemes.size();
        }
        HarpyTheme stamped = HarpyTheme.custom(100 + slot, saved.name,
                saved.backgroundColors, saved.primary, saved.secondary,
                saved.cardColor, saved.statusBarColor, saved.navBarColor);
        stampThemePrefs(stamped);
        if (slot < customThemes.size()) {
            customThemes.set(slot, stamped);
        } else {
            customThemes.add(stamped);
        }
        pendingCustomEditIndex = -1;
        theme = stamped;
        savePreferences();
        SettingsPage activeSettings = findActiveSettingsPage();
        if (activeSettings != null) {
            activeSettings.setCustomThemes(customThemes);
        }
        applyTheme();
        closeTransient();
    }

    @Override
    public void onCustomThemeClose() {
        pendingCustomEditIndex = -1;
        closeTransient();
    }

    // ---- UserListPage.Host / ListShowPage.Host / ListTimelinePage.Host ----

    @Override
    public void onUserListBack() {
        closeTransient();
    }

    @Override
    public void onListShowBack() {
        closeTransient();
    }

    @Override
    public void onListClick(String listId, String listName) {
        pendingListId = listId != null ? listId : "";
        pendingListName = listName != null ? listName : "";
        ListTimelinePage page = new ListTimelinePage(this, this, theme,
                getTransientTopInsetPx(), pendingListId, pendingListName);
        page.setFilterState(filterState);
        openTransient(page);
    }

    @Override
    public void onListTimelineBack() {
        closeTransient();
    }

    @Override
    public void onListMembers() {
        onListMembersFor(pendingListId, pendingListName);
    }

    @Override
    public void onListMembersFor(String listId, String listName) {
        String id = listId != null ? listId : "";
        String name = listName != null ? listName.trim() : "";
        String title = name.isEmpty()
                ? HarpyI18n.t("lists.members", "members")
                : HarpyI18n.tf("lists.list_members", "%s members", name);
        openTransient(new UserListPage(this, this, theme, getTransientTopInsetPx(),
                title, HarpyI18n.t("lists.no_members", "no members found"),
                "https://twitter.com/i/lists/" + id + "/members",
                "LIST_MEMBERS", false));
    }

    @Override
    public void onListSubscribersFor(String listId, String listName) {
        String id = listId != null ? listId : "";
        String name = listName != null ? listName.trim() : "";
        String title = name.isEmpty()
                ? HarpyI18n.t("lists.subscribers", "subscribers")
                : HarpyI18n.tf("lists.list_subscribers", "%s subscribers", name);
        openTransient(new UserListPage(this, this, theme, getTransientTopInsetPx(),
                title, HarpyI18n.t("lists.no_subscribers", "no subscribers found"),
                "https://twitter.com/i/lists/" + id + "/subscribers",
                "LIST_SUBSCRIBERS", false));
    }

    @Override
    public void openListCreate() {
        openTransient(new ListEditPage(this, this, theme, getTransientTopInsetPx(),
                "", "", "", false));
    }

    @Override
    public void openListEdit(String listId, String listName, String description,
                             boolean isPrivate) {
        openTransient(new ListEditPage(this, this, theme, getTransientTopInsetPx(),
                listId != null ? listId : "", listName != null ? listName : "",
                description != null ? description : "", isPrivate));
    }

    @Override
    public void onListEdit(String listId, String listName, String description,
                           boolean isPrivate) {
        openListEdit(listId, listName, description, isPrivate);
    }

    // ---- TweetSearchFilterPage.Host / SearchPage.Host ----

    @Override
    public void onSearchFilterClose() {
        closeTransient();
    }

    @Override
    public void onSearchFilterSubmit(String query, String suffix,
                                     TweetSearchFilterPage.FilterState state) {
        closeTransient();
        if (currentPage instanceof TweetSearchPage) {
            ((TweetSearchPage) currentPage).applyFilterQuery(query, suffix, state);
        } else {
            openTransient(new TweetSearchPage(this, this, theme, getTransientTopInsetPx(),
                    query, suffix, true, state));
        }
    }

    @Override
    public void onOpenTweetSearchFilter() {
        onOpenTweetSearchFilter(null);
    }

    @Override
    public void onOpenTweetSearchFilter(TweetSearchFilterPage.FilterState current) {
        openTransient(new TweetSearchFilterPage(this, this, theme, getTransientTopInsetPx(),
                current));
    }

    @Override
    public void onOpenUserSearch(String query) {
        openTransient(new UserSearchPage(this, this, theme, getTransientTopInsetPx(), query));
    }

    @Override
    public void onOpenTweetSearch(String query) {
        openTransient(new TweetSearchPage(this, this, theme, getTransientTopInsetPx(),
                query, "", false));
    }

    @Override
    public void onOpenExplore() {
        openExplorePage("");
    }

    private void openExplorePage(String initialTab) {
        openTransient(new ExplorePage(this, this, theme, getTransientTopInsetPx(),
                initialTab));
    }

    @Override
    public void onExploreBack() {
        closeTransient();
    }

    @Override
    public void onExploreSearch() {
        onOpenTweetSearch("");
    }

    @Override
    public void onUserSearchBack() {
        closeTransient();
    }

    @Override
    public void onTweetSearchBack() {
        closeTransient();
    }

    @Override
    public void setAppBarHidden(boolean hidden) {
        updateAppBarVisibility(hidden);
    }

    @Override
    public void onModelsChanged(List<TweetModel> models) {
        if (mediaPage != null) mediaPage.setModels(models);
    }

    @Override
    public void openNotificationUrl(String url) {
        if (url == null || url.isEmpty()) return;
        if (!openXUrlInternally(url)) {
            NavIntents.openUrl(this, url);
        }
    }

    // ---- TweetDetailPage.Host ----

    @Override
    public void onDetailBack() {
        closeTransient();
    }
    // ---- UserProfilePage.Host ----

    @Override
    public void onProfileBack() {
        closeTransient();
    }

    private void openListById(final String listId) {
        if (!app.ra1nify.f4t.extension.twitter.backend.HarpyBackend.isReady()) {
            openTransient(new ListShowPage(this, this, theme, getTransientTopInsetPx()));
            return;
        }
        app.ra1nify.f4t.extension.twitter.backend.HarpyBackend.get().lists()
                .fetchListById(listId,
                        new app.ra1nify.f4t.extension.twitter.backend.BackendTypes.Callback<ListModel>() {
                            @Override
                            public void onSuccess(final ListModel list) {
                                runOnUiThread(new Runnable() {
                                    @Override
                                    public void run() {
                                        openTransient(new ListTimelinePage(HarpyActivity.this,
                                                HarpyActivity.this, theme, getTransientTopInsetPx(),
                                                list.id, list.name));
                                    }
                                });
                            }

                            @Override
                            public void onError(app.ra1nify.f4t.extension.twitter.backend.BackendTypes.Error err) {
                                runOnUiThread(new Runnable() {
                                    @Override
                                    public void run() {
                                        openTransient(new ListTimelinePage(HarpyActivity.this,
                                                HarpyActivity.this, theme, getTransientTopInsetPx(),
                                                listId, ""));
                                    }
                                });
                            }
                        });
    }

    @Override
    public void openUserLists(String handle) {
        openTransient(new ProfileListsPage(this, this, theme, getTransientTopInsetPx(), handle));
    }

    @Override
    public void openUserFollowing(String handle) {
        openUserConnections(BackendServices.ConnectionKind.FOLLOWING, handle);
    }

    @Override
    public void openUserFollowers(String handle) {
        openUserConnections(BackendServices.ConnectionKind.FOLLOWERS, handle);
    }

    @Override
    public void openUserFollowersYouFollow(String handle) {
        openUserConnections(BackendServices.ConnectionKind.FOLLOWERS_YOU_FOLLOW, handle);
    }

    private void openUserConnections(BackendServices.ConnectionKind kind, String handle) {
        String clean = handle != null ? handle.trim() : "";
        if (clean.startsWith("@")) clean = clean.substring(1);
        openTransient(new UserListPage(this, this, theme, getTransientTopInsetPx(),
                clean, kind));
    }

    @Override
    public void openAboutAccount(String handle) {
        String clean = handle != null ? handle.trim() : "";
        if (clean.startsWith("@")) clean = clean.substring(1);
        openTransient(new AboutAccountPage(this, this, theme, getTransientTopInsetPx(), clean));
    }

    @Override
    public void openProfileEdit(String handle) {
        openTransient(new ProfileEditPage(this, this, theme, getTransientTopInsetPx()));
    }

    @Override
    public void onAboutAccountBack() {
        closeTransient();
    }

    @Override
    public void onFollowRequestsBack() {
        closeTransient();
    }

    @Override
    public void onListEditBack() {
        closeTransient();
    }

    @Override
    public void onListSaved(ListModel list) {
        closeTransient();
    }

    @Override
    public void onProfileEditBack() {
        closeTransient();
    }

    @Override
    public void onProfileUpdated() {
        closeTransient();
    }

    @Override
    public void onDraftsBack() {
        closeTransient();
    }

    @Override
    public void openComposeFromLocalDraft(String draftId) {
        DraftStore.LocalDraft draft = DraftStore.get(this, draftId);
        ComposePage page = new ComposePage(this, this, theme, getTransientTopInsetPx(), null, false);
        page.loadLocalDraft(draft);
        openTransient(page);
    }

    @Override
    public void openComposeWithText(String text, long replyToId, String quoteUrl,
                                    String serverDraftId) {
        ComposePage page = new ComposePage(this, this, theme, getTransientTopInsetPx(), null, false);
        page.applyExternalDraft(text, replyToId, quoteUrl, serverDraftId);
        openTransient(page);
    }

    @Override
    public void openComposeForScheduled(String scheduledId, String text, long executeAtMs,
                                        java.util.List<String> mediaIds,
                                        long replyToTweetId, String quoteUrl) {
        ComposePage page = new ComposePage(this, this, theme, getTransientTopInsetPx(),
                null, false);
        page.applyScheduledDraft(scheduledId, text, executeAtMs, mediaIds,
                replyToTweetId, quoteUrl);
        openTransient(page);
    }

    @Override
    public void onOpenFollowRequests() {
        openTransient(new FollowRequestsPage(this, this, theme, getTransientTopInsetPx()));
    }

    public void onOpenDrafts() {
        openTransient(new DraftsPage(this, this, theme, getTransientTopInsetPx()));
    }

    public void onOpenArticles() {
        openTransient(new ArticlesListPage(this, this, theme, getTransientTopInsetPx()));
    }

    // ---- SettingsPage.Host ----

    private SettingsPage buildSettingsPage() {
        SettingsPage settingsPage = new SettingsPage(this, this, theme, hidePromoted,
                hideAppBar, compactMode, fontDelta, mediaQualityMode, startVideoMuted,
                performanceMode, use24Hour, floatingCompose, bottomAppBar,
                getTransientTopInsetPx());
        settingsPage.setCustomThemes(customThemes);
        settingsPage.setExtraSettings(openLinksExternally, translateLanguage,
                bodyFontFamily, displayFontFamily);
        settingsPage.setAppLanguage(appLanguage);
        settingsPage.setAutoplaySettings(autoplayGifsMode, autoplayVideosMode);
        settingsPage.setMediaExtras(cropTweetImage, hidePossiblySensitive,
                showAbsoluteTime, showDownloadDialog);
        settingsPage.setSystemThemeAssignments(systemLightIndex, systemDarkIndex);
        settingsPage.setSideColumnEnabled(sideColumnEnabled);
        settingsPage.setLayoutMode(layoutMode,
                currentLayout != null && currentLayout.isTablet(),
                currentLayout != null ? currentLayout.widthDp : 0,
                currentLayout != null ? currentLayout.heightDp : 0);
        return settingsPage;
    }

    private void openSettings() {
        openTransient(buildSettingsPage());
    }

    private SettingsPage findActiveSettingsPage() {
        if (currentPage instanceof SettingsPage) return (SettingsPage) currentPage;
        for (HarpyPage page : transientStack) {
            if (page instanceof SettingsPage) return (SettingsPage) page;
        }
        return null;
    }

    @Override
    public void onSettingsBack() {
        closeTransient();
    }

    @Override
    public void onHideAppBarChanged(boolean hide) {
        hideAppBar = hide;
        savePreferences();
        timelinePage.setHideAppBarEnabled(hide);
        if (!hide) setAppBarHidden(false);
    }

    @Override
    public void onCompactChanged(boolean compact) {
        compactMode = compact;
        HarpySpacing.compact = compact;
        savePreferences();
        recreateKeepingSettings("DISPLAY");
    }

    @Override
    public void onFontDeltaChanged(int delta) {
        fontDelta = delta;
        theme.fontDelta = delta;
        savePreferences();
        recreateKeepingSettings("DISPLAY");
    }

    @Override
    public void onMediaQualityModeChanged(int mode) {
        mediaQualityMode = clampMode(mode);
        mediaQualityHigh = mediaQualityMode == 0;
        theme.mediaQualityMode = dataSaver ? 2 : mediaQualityMode;
        ImageLoader.setHighQuality(effectiveHighQuality());
        savePreferences();
    }

    @Override
    public void onStartMutedChanged(boolean muted) {
        startVideoMuted = muted;
        savePreferences();
    }

    @Override
    public void onAutoplayGifsModeChanged(int mode) {
        autoplayGifsMode = clampMode(mode);
        autoplayGifs = autoplayGifsMode == 0;
        theme.autoplayGifsMode = dataSaver ? 2 : autoplayGifsMode;
        savePreferences();
    }

    @Override
    public void onAutoplayVideosModeChanged(int mode) {
        autoplayVideosMode = clampMode(mode);
        autoplayVideos = autoplayVideosMode == 0;
        theme.autoplayVideosMode = dataSaver ? 2 : autoplayVideosMode;
        savePreferences();
    }

    @Override
    public void onDataSaverChanged(boolean enabled) {
        dataSaver = enabled;
        savePreferences();
        theme.mediaQualityMode = dataSaver ? 2 : mediaQualityMode;
        theme.autoplayGifsMode = dataSaver ? 2 : autoplayGifsMode;
        theme.autoplayVideosMode = dataSaver ? 2 : autoplayVideosMode;
        ImageLoader.setHighQuality(effectiveHighQuality());
        HarpyToast.show(this, theme,
                dataSaver
                        ? HarpyI18n.t("settings.data_saver_on", "data saver enabled")
                        : HarpyI18n.t("settings.data_saver_off", "data saver disabled"),
                false);
    }

    @Override
    public void onOpenMuteBlock() {
        openTransient(new MuteBlockPage(this, this, theme, getTransientTopInsetPx()));
    }

    @Override
    public void onMuteBlockBack() {
        closeTransient();
    }

    @Override
    public void onClearCache() {
        HarpyCache.clearAll(this);
        HarpyToast.show(this, theme,
                HarpyI18n.t("settings.cache_cleared", "cache cleared"), false);
    }

    @Override
    public void onOpenSettingsSection(String section, String anchor) {
        closeTransient();
        String target = section != null && !section.isEmpty() ? section : "HUB";
        SettingsPage active = findActiveSettingsPage();
        if (active != null) {
            active.openSection(target, anchor);
            return;
        }
        SettingsPage page = buildSettingsPage();
        page.openSection(target, anchor);
        openTransient(page);
    }

    @Override
    public void onCropImageChanged(boolean crop) {
        cropTweetImage = crop;
        theme.cropTweetImage = crop;
        savePreferences();
        applyTheme();
    }

    @Override
    public void onHideSensitiveChanged(boolean hide) {
        hidePossiblySensitive = hide;
        theme.hidePossiblySensitive = hide;
        savePreferences();
        applyTheme();
    }

    @Override
    public void onAbsoluteTimeChanged(boolean absolute) {
        showAbsoluteTime = absolute;
        theme.showAbsoluteTime = absolute;
        savePreferences();
        applyTheme();
    }

    @Override
    public void onShowDownloadDialogChanged(boolean show) {
        showDownloadDialog = show;
        theme.showDownloadDialog = show;
        savePreferences();
    }

    @Override
    public void onDownloadLocationChanged(String kind, String baseDir, String subDir) {
        String baseKey;
        String subKey;
        if (DownloadPathDialog.KIND_VIDEO.equals(kind)) {
            baseKey = DownloadPathDialog.PREF_VIDEO_BASE;
            subKey = DownloadPathDialog.PREF_VIDEO_SUB;
        } else if (DownloadPathDialog.KIND_GIF.equals(kind)) {
            baseKey = DownloadPathDialog.PREF_GIF_BASE;
            subKey = DownloadPathDialog.PREF_GIF_SUB;
        } else {
            baseKey = DownloadPathDialog.PREF_IMAGE_BASE;
            subKey = DownloadPathDialog.PREF_IMAGE_SUB;
        }
        getSharedPreferences(PREFS, MODE_PRIVATE).edit()
                .putString(baseKey, DownloadPathDialog.normalizeBase(baseDir))
                .putString(subKey, subDir != null ? subDir : "")
                .apply();
    }

    @Override
    public void onPerformanceChanged(boolean enabled) {
        performanceMode = enabled;
        theme.performanceMode = enabled;
        savePreferences();
        applyTheme();
    }

    @Override
    public void onUse24HourChanged(boolean use24) {
        use24Hour = use24;
        theme.use24Hour = use24;
        savePreferences();
        applyTheme();
    }

    @Override
    public void onFunctionButtonPositionChanged(boolean floating) {
        floatingCompose = floating;
        savePreferences();
        java.util.Set<HarpyPage> seen = new java.util.HashSet<>();
        for (HarpyPage page : pages) {
            if (page != null && seen.add(page)) page.onTopActionsModeChanged(floatingCompose);
        }
        for (HarpyPage page : listTabPages.values()) {
            if (page != null && seen.add(page)) page.onTopActionsModeChanged(floatingCompose);
        }
        for (HarpyPage page : createdPages) {
            if (page != null && seen.add(page)) page.onTopActionsModeChanged(floatingCompose);
        }
        updateFab();
        syncPageActionFab();
    }

    public boolean isFloatingFunctionButtons() {
        return floatingCompose;
    }

    /**
     * Sole owner of PageActionFab state. Recomputes actions from the currently
     * visible page only; pages provide pure getters and never touch the fab.
     */
    void syncPageActionFab() {
        PageActionFab fab = pageActionFab;
        if (fab == null) return;
        if (showsLoginOverlay || !floatingCompose || currentPage == null) {
            fab.hide();
            return;
        }
        java.util.List<PageAction> actions = currentPage.pageActions();
        if (actions == null || actions.isEmpty()) {
            fab.hide();
            return;
        }
        fab.setBadgeVisible(currentPage.pageActionsBadgeVisible());
        fab.setActions(currentPage.pageActionsOwnerTag(), actions);
    }

    @Override
    public void onBottomAppBarChanged(boolean bottom) {
        bottomAppBar = bottom;
        savePreferences();
        recreateKeepingSettings("GENERAL");
    }

    @Override
    public void onOpenTabCustomization() {
        openTransient(new TabCustomizationPage(this, this, theme,
                getTransientTopInsetPx(), tabSpecs));
    }

    @Override
    public void onOpenFontSelection(String mode) {
        String current = FontSelectionPage.MODE_DISPLAY.equals(mode)
                ? displayFontFamily : bodyFontFamily;
        openTransient(new FontSelectionPage(this, this, theme, getTransientTopInsetPx(),
                mode, current));
    }

    @Override
    public void onOpenLanguagePicker() {
        openTransient(new LanguagePickerPage(this, this, theme, getTransientTopInsetPx(),
                translateLanguage));
    }

    @Override
    public void onAppLanguageChanged(String code) {
        appLanguage = (code == null || code.isEmpty())
                ? HarpyI18n.LANG_SYSTEM : code;
        HarpyI18n.init(this, appLanguage);
        savePreferences();
        recreateKeepingSettings("LANGUAGE");
    }

    @Override
    public void onOpenLinksExternallyChanged(boolean external) {
        openLinksExternally = external;
        savePreferences();
    }

    @Override
    public void onOpenSetup() {
        openTransient(new SetupPage(this, this, theme, compactMode, fontDelta,
                getTransientTopInsetPx()));
    }

    @Override
    public void onOpenAbout() {
        openTransient(new AboutPage(this, this, theme, getTransientTopInsetPx()));
    }

    @Override
    public void onResetDisplaySettings() {
        compactMode = false;
        HarpySpacing.compact = false;
        fontDelta = 0;
        showAbsoluteTime = false;
        bodyFontFamily = Fonts.FAMILY_OPEN_SANS;
        displayFontFamily = Fonts.FAMILY_COMFORTAA;
        Fonts.setFamilies(bodyFontFamily, displayFontFamily);
        layoutMode = HarpyLayout.MODE_AUTO;
        sideColumnEnabled = HarpyLayout.SIDE_COLUMN_DEFAULT;
        theme.fontDelta = 0;
        theme.showAbsoluteTime = false;
        savePreferences();
        recreateKeepingSettings("DISPLAY");
    }

    @Override
    public void onLayoutModeChanged(String mode) {
        String normalized = HarpyLayout.normalizeMode(mode);
        layoutMode = normalized;
        savePreferences();
        HarpyLayout next = HarpyLayout.resolveStable(this, layoutMode,
                getResources().getConfiguration(), currentLayout, lastImeInsetPx > 0);
        boolean familyChanged = currentLayout == null
                || next.isTablet() != currentLayout.isTablet();
        if (familyChanged) {
            recreateKeepingSettings("DISPLAY");
            return;
        }
        currentLayout = next;
        applyShellGeometry();
        rebuildTabs();
        syncDetailHostForLayoutChange();
        adoptTransientChatIntoTwoPane();
        notifyPagesWindowSizeChanged();
        SettingsPage activeSettings = findActiveSettingsPage();
        if (activeSettings != null) {
            activeSettings.setLayoutMode(layoutMode, currentLayout.isTablet(),
                    currentLayout.widthDp, currentLayout.heightDp);
        }
    }

    @Override
    public void onSideColumnEnabledChanged(boolean enabled) {
        sideColumnEnabled = enabled;
        savePreferences();
        applyShellGeometry();
        notifyPagesWindowSizeChanged();
        SettingsPage activeSettings = findActiveSettingsPage();
        if (activeSettings != null) {
            activeSettings.setSideColumnEnabled(enabled);
        }
    }

    @Override
    public void onResetMediaSettings() {
        dataSaver = false;
        mediaQualityMode = 2;
        mediaQualityHigh = false;
        startVideoMuted = false;
        autoplayGifsMode = 1;
        autoplayGifs = false;
        autoplayVideosMode = 2;
        autoplayVideos = false;
        cropTweetImage = false;
        hidePossiblySensitive = false;
        openLinksExternally = false;
        showDownloadDialog = true;
        theme.cropTweetImage = false;
        theme.hidePossiblySensitive = false;
        theme.mediaQualityMode = mediaQualityMode;
        theme.autoplayGifsMode = autoplayGifsMode;
        theme.autoplayVideosMode = autoplayVideosMode;
        theme.showDownloadDialog = showDownloadDialog;
        ImageLoader.setHighQuality(effectiveHighQuality());
        savePreferences();
        recreateKeepingSettings("MEDIA");
    }

    @Override
    public void onResetGeneralSettings() {
        performanceMode = false;
        use24Hour = false;
        floatingCompose = false;
        hideAppBar = true;
        bottomAppBar = false;
        hidePromoted = true;
        theme.performanceMode = false;
        theme.use24Hour = false;
        savePreferences();
        recreateKeepingSettings("GENERAL");
    }

    boolean isOpenLinksExternallyEnabled() {
        return openLinksExternally;
    }

    /** Routes clicked web links inside Harpy when X-native, or via WebView / external browser. */
    void openWebLink(String url) {
        if (url == null || url.isEmpty()) return;
        if (openXUrlInternally(url)) return;
        if (openLinksExternally) {
            UrlActionsSheet.openExternally(this, url);
        } else {
            openTransient(new WebviewPage(this, this, theme, getTransientTopInsetPx(), url));
        }
    }

    boolean openXUrlInternally(String rawUrl) {
        if (rawUrl == null || rawUrl.isEmpty()) return false;
        android.net.Uri uri;
        try {
            uri = android.net.Uri.parse(rawUrl);
        } catch (Throwable ignored) {
            return false;
        }
        String scheme = uri.getScheme();
        if ("twitter".equalsIgnoreCase(scheme) || "x".equalsIgnoreCase(scheme)) {
            return openCustomSchemeUrl(uri);
        }
        String hostName = uri.getHost();
        if (hostName == null) return false;
        String lowerHost = hostName.toLowerCase(java.util.Locale.ROOT);
        if (!"x.com".equals(lowerHost) && !"www.x.com".equals(lowerHost)
                && !"mobile.x.com".equals(lowerHost) && !"m.x.com".equals(lowerHost)
                && !"twitter.com".equals(lowerHost) && !"www.twitter.com".equals(lowerHost)
                && !"mobile.twitter.com".equals(lowerHost) && !"m.twitter.com".equals(lowerHost)) {
            return false;
        }
        List<String> segs = uri.getPathSegments();
        if (segs == null || segs.isEmpty()) {
            showPage(PAGE_TIMELINE);
            return true;
        }

        // Tweet status URL: /<user>/status/<id>, /<user>/statuses/<id>, or /i/status/<id>
        for (int i = 0; i < segs.size() - 1; i++) {
            String seg = segs.get(i);
            if ("status".equalsIgnoreCase(seg) || "statuses".equalsIgnoreCase(seg)) {
                try {
                    final long tweetId = Long.parseLong(segs.get(i + 1));
                    if (tweetId > 0) {
                        TweetModel found = findTweetById(tweetId);
                        if (found == null) {
                            found = new TweetModel();
                            found.tweetId = tweetId;
                            if (i > 0 && !"i".equals(segs.get(0))) {
                                found.authorHandle = stripAt(segs.get(0));
                            }
                        }
                        if (i + 2 < segs.size()
                                && "retweets".equalsIgnoreCase(segs.get(i + 2))) {
                            openRetweeters(found);
                            return true;
                        }
                        if (i + 2 < segs.size()
                                && "likes".equalsIgnoreCase(segs.get(i + 2))) {
                            openLikers(found);
                            return true;
                        }
                        openTweetDetail(found);
                        return true;
                    }
                } catch (NumberFormatException ignored) {
                    openErrorPage(null, rawUrl);
                    return true;
                }
                openErrorPage(null, rawUrl);
                return true;
            }
        }

        String first = segs.get(0).toLowerCase(java.util.Locale.ROOT);
        if ("hashtag".equals(first) && segs.size() >= 2) {
            onOpenTweetSearch("#" + segs.get(1));
            return true;
        }
        if ("search".equals(first)) {
            String q = uri.getQueryParameter("q");
            String f = uri.getQueryParameter("f");
            if (q != null && !q.isEmpty()) {
                if ("user".equals(f)) {
                    onOpenUserSearch(q);
                } else {
                    String suffix = "live".equals(f) ? "&f=live" : "";
                    openTransient(new TweetSearchPage(this, this, theme,
                            getTransientTopInsetPx(), q, suffix, true));
                }
                return true;
            }
            showPage(PAGE_SEARCH);
            return true;
        }
        if ("lists".equals(first) || ("i".equals(first) && segs.size() >= 2
                && "lists".equals(segs.get(1)))) {
            String listId = null;
            if ("lists".equals(first) && segs.size() >= 2) listId = segs.get(1);
            if ("i".equals(first) && segs.size() >= 3) listId = segs.get(2);
            if (listId != null && !listId.isEmpty()) {
                openListById(listId);
            } else {
                openTransient(new ListShowPage(this, this, theme, getTransientTopInsetPx()));
            }
            return true;
        }
        if ("i".equals(first) && segs.size() >= 3 && "article".equals(segs.get(1))) {
            openArticle(segs.get(2));
            return true;
        }
        if ("i".equals(first) && segs.size() >= 2 && "communities".equals(segs.get(1))) {
            if (segs.size() >= 3 && !segs.get(2).isEmpty()
                    && !"explore".equalsIgnoreCase(segs.get(2))) {
                openCommunityById(segs.get(2));
            } else {
                showPage(PAGE_COMMUNITIES);
            }
            return true;
        }
        if ("i".equals(first) && segs.size() >= 2 && "bookmarks".equals(segs.get(1))) {
            openTransient(new BookmarksPage(this, this, theme, getTransientTopInsetPx()));
            return true;
        }
        if ("home".equals(first)) {
            showPage(PAGE_TIMELINE);
            return true;
        }
        if ("intent".equals(first) && segs.size() >= 2) {
            String intentKind = segs.get(1).toLowerCase(java.util.Locale.ROOT);
            String screenName = uri.getQueryParameter("screen_name");
            if (screenName != null && screenName.isEmpty()) screenName = null;
            if ("user".equals(intentKind) || "follow".equals(intentKind)) {
                if (screenName != null) {
                    TweetModel seed = new TweetModel();
                    seed.authorHandle = stripAt(screenName);
                    openAuthor(seed);
                    return true;
                }
                return false;
            }
            if ("tweet".equals(intentKind) || "post".equals(intentKind)) {
                String idParam = uri.getQueryParameter("in_reply_to");
                if (idParam == null || idParam.isEmpty()) {
                    idParam = uri.getQueryParameter("tweet_id");
                }
                long intentTweetId = 0L;
                if (idParam != null && !idParam.isEmpty()) {
                    try {
                        intentTweetId = Long.parseLong(idParam);
                    } catch (NumberFormatException ignored) {
                    }
                }
                String prefill = buildShareIntentText(uri);
                if (!prefill.isEmpty()) {
                    openComposeWithText(prefill, intentTweetId > 0L ? intentTweetId : 0L, "", "");
                    return true;
                }
                if (intentTweetId > 0L) {
                    TweetModel found = findTweetById(intentTweetId);
                    if (found == null) {
                        found = new TweetModel();
                        found.tweetId = intentTweetId;
                    }
                    openTweetDetail(found);
                    return true;
                }
                openComposer();
                return true;
            }
            return false;
        }
        if ("share".equals(first)) {
            String prefill = buildShareIntentText(uri);
            if (!prefill.isEmpty()) {
                openComposeWithText(prefill, 0L, "", "");
            } else {
                openComposer();
            }
            return true;
        }
        if ("explore".equals(first)) {
            String tab = "";
            if (segs.size() >= 3 && "tabs".equalsIgnoreCase(segs.get(1))) {
                tab = segs.get(2);
            } else if (segs.size() >= 2) {
                tab = segs.get(1);
            }
            openExplorePage(tab);
            return true;
        }
        if ("notifications".equals(first)) {
            showPage(PAGE_MENTIONS);
            return true;
        }
        if ("messages".equals(first)) {
            showPage(PAGE_MESSAGES);
            return true;
        }
        if ("compose".equals(first)) {
            String prefill = buildShareIntentText(uri);
            if (!prefill.isEmpty()) {
                openComposeWithText(prefill, 0L, "", "");
            } else {
                openComposer();
            }
            return true;
        }
        if ("settings".equals(first)) {
            if (segs.size() == 1) {
                openSettings();
                return true;
            }
            return false;
        }

        String handle = stripAt(segs.get(0));
        if (!handle.isEmpty() && !isReservedPathSegment(first)) {
            if (segs.size() >= 2 && "following".equals(segs.get(1))) {
                openUserFollowing(handle);
                return true;
            }
            if (segs.size() >= 2 && "followers".equals(segs.get(1))) {
                openUserFollowers(handle);
                return true;
            }
            if (segs.size() >= 2 && "media".equalsIgnoreCase(segs.get(1))) {
                TweetModel seed = new TweetModel();
                seed.authorHandle = handle;
                openAuthorWithTab(seed, UserProfilePage.TAB_MEDIA);
                return true;
            }
            if (segs.size() >= 2 && "likes".equalsIgnoreCase(segs.get(1))) {
                UserModel current = HarpyAccount.getCurrentUser();
                if (current != null && handle.equalsIgnoreCase(
                        current.screenName != null ? current.screenName : "")) {
                    openTransient(new BookmarksPage(this, this, theme,
                            getTransientTopInsetPx()));
                } else {
                    TweetModel seed = new TweetModel();
                    seed.authorHandle = handle;
                    openAuthor(seed);
                }
                return true;
            }
            if (segs.size() >= 2 && "lists".equalsIgnoreCase(segs.get(1))) {
                if (segs.size() >= 3 && !segs.get(2).isEmpty()) {
                    openListById(segs.get(2));
                } else {
                    openUserLists(handle);
                }
                return true;
            }
            TweetModel seed = new TweetModel();
            seed.authorHandle = handle;
            openAuthor(seed);
            return true;
        }
        return false;
    }

    private boolean openCustomSchemeUrl(android.net.Uri uri) {
        if (uri == null) return false;
        String cmd = uri.getHost();
        List<String> segs = uri.getPathSegments();
        if (cmd == null || cmd.isEmpty()) {
            if (segs != null && !segs.isEmpty()) {
                cmd = segs.get(0);
            } else {
                showPage(PAGE_TIMELINE);
                return true;
            }
        }
        String lower = cmd.toLowerCase(java.util.Locale.ROOT);
        if ("status".equals(lower) || "tweet".equals(lower) || "post".equals(lower)) {
            String idStr = firstNonEmptyParam(uri, "status_id", "id", "tweet_id");
            if (idStr.isEmpty() && segs != null && !segs.isEmpty()) {
                idStr = segs.get(segs.size() - 1);
            }
            if (!idStr.isEmpty()) {
                try {
                    long tweetId = Long.parseLong(idStr);
                    if (tweetId > 0L) {
                        TweetModel found = findTweetById(tweetId);
                        if (found == null) {
                            found = new TweetModel();
                            found.tweetId = tweetId;
                        }
                        openTweetDetail(found);
                        return true;
                    }
                } catch (NumberFormatException ignored) {
                }
            }
            String prefill = buildShareIntentText(uri);
            if (!prefill.isEmpty()) {
                openComposeWithText(prefill, 0L, "", "");
                return true;
            }
            if ("post".equals(lower)) {
                openComposer();
                return true;
            }
            showPage(PAGE_TIMELINE);
            return true;
        }
        if ("explore".equals(lower)) {
            openExplorePage("");
            return true;
        }
        if ("user".equals(lower) || "profile".equals(lower)) {
            String handle = stripAt(firstNonEmptyParam(uri, "screen_name", "handle"));
            if (!handle.isEmpty()) {
                TweetModel seed = new TweetModel();
                seed.authorHandle = handle;
                openAuthor(seed);
                return true;
            }
            String userId = firstNonEmptyParam(uri, "user_id", "id");
            if (!userId.isEmpty()) {
                openTransient(new WebviewPage(this, this, theme, getTransientTopInsetPx(),
                        "https://x.com/i/user/" + android.net.Uri.encode(userId)));
                return true;
            }
            showPage(PAGE_TIMELINE);
            return true;
        }
        if ("hashtag".equals(lower)) {
            String tag = firstNonEmptyParam(uri, "tag");
            if (tag.isEmpty() && segs != null && !segs.isEmpty()) {
                tag = segs.get(0);
            }
            tag = tag.trim();
            if (tag.startsWith("#")) tag = tag.substring(1).trim();
            if (!tag.isEmpty()) {
                onOpenTweetSearch("#" + tag);
            } else {
                showPage(PAGE_SEARCH);
            }
            return true;
        }
        if ("search".equals(lower)) {
            String q = firstNonEmptyParam(uri, "query", "q");
            if (!q.isEmpty()) {
                onOpenTweetSearch(q);
            } else {
                showPage(PAGE_SEARCH);
            }
            return true;
        }
        if ("timeline".equals(lower) || "home".equals(lower) || "feed".equals(lower)) {
            showPage(PAGE_TIMELINE);
            return true;
        }
        if ("mentions".equals(lower) || "notifications".equals(lower) || "connect".equals(lower)) {
            showPage(PAGE_MENTIONS);
            return true;
        }
        if ("messages".equals(lower) || "dm".equals(lower) || "direct_messages".equals(lower)) {
            showPage(PAGE_MESSAGES);
            return true;
        }
        if ("compose".equals(lower) || "intent".equals(lower)) {
            String prefill = buildShareIntentText(uri);
            if (!prefill.isEmpty()) {
                openComposeWithText(prefill, 0L, "", "");
            } else {
                openComposer();
            }
            return true;
        }
        if ("lists".equals(lower)) {
            String listId = firstNonEmptyParam(uri, "list_id", "id");
            if (!listId.isEmpty()) {
                openListById(listId);
            } else {
                openTransient(new ListShowPage(this, this, theme, getTransientTopInsetPx()));
            }
            return true;
        }
        showPage(PAGE_TIMELINE);
        return true;
    }

    private static String firstNonEmptyParam(android.net.Uri uri, String... names) {
        if (uri == null || names == null) return "";
        for (int i = 0; i < names.length; i++) {
            String val = uri.getQueryParameter(names[i]);
            if (val != null && !val.trim().isEmpty()) {
                return val.trim();
            }
        }
        return "";
    }

    private static String buildShareIntentText(android.net.Uri uri) {
        if (uri == null) return "";
        StringBuilder sb = new StringBuilder();
        String text = firstNonEmptyParam(uri, "text", "message");
        String url = firstNonEmptyParam(uri, "url");
        String hashtags = firstNonEmptyParam(uri, "hashtags");
        if (!text.isEmpty()) {
            sb.append(text);
        }
        if (!url.isEmpty()) {
            if (sb.length() > 0) sb.append(' ');
            sb.append(url);
        }
        if (!hashtags.isEmpty()) {
            String[] parts = hashtags.split(",");
            for (int i = 0; i < parts.length; i++) {
                String tag = parts[i] != null ? parts[i].trim() : "";
                if (tag.isEmpty()) continue;
                if (tag.startsWith("#")) tag = tag.substring(1).trim();
                if (tag.isEmpty()) continue;
                if (sb.length() > 0) sb.append(' ');
                sb.append('#').append(tag);
            }
        }
        return sb.toString().trim();
    }

    private TweetModel findTweetById(long tweetId) {
        if (timelinePage != null) {
            for (TweetModel item : timelinePage.getModels()) {
                if (item != null && item.tweetId == tweetId) return item;
            }
        }
        for (TweetModel item : TweetCache.load(this)) {
            if (item != null && item.tweetId == tweetId) return item;
        }
        return null;
    }

    private static String stripAt(String raw) {
        if (raw == null) return "";
        String t = raw.trim();
        return t.startsWith("@") ? t.substring(1) : t;
    }

    private static boolean isReservedPathSegment(String lower) {
        return "home".equals(lower) || "i".equals(lower) || "intent".equals(lower)
                || "tos".equals(lower) || "privacy".equals(lower)
                || "login".equals(lower) || "signup".equals(lower)
                || "download".equals(lower) || "account".equals(lower);
    }

    // ---- SetupPage.Host ----

    @Override
    public void onSetupAppearanceApplied(boolean compact, int delta) {
        if (compactMode != compact || fontDelta != delta) {
            compactMode = compact;
            HarpySpacing.compact = compact;
            fontDelta = delta;
            theme.fontDelta = delta;
            setupNeedsRecreate = true;
            savePreferences();
            applyTheme();
        }
    }

    @Override
    public void onSetupFinished() {
        setupDone = true;
        savePreferences();
        closeTransient();
        if (setupNeedsRecreate) {
            setupNeedsRecreate = false;
            recreate();
        }
    }

    // ---- AboutPage.Host ----

    @Override
    public void onAboutBack() {
        closeTransient();
    }

    @Override
    public void onOpenUrl(String url) {
        openWebLink(url);
    }

    // ---- LanguagePickerPage.Host ----

    @Override
    public void onLanguageSelected(String code) {
        translateLanguage = (code == null || code.isEmpty())
                ? LanguagePickerPage.CODE_SYSTEM : code;
        savePreferences();
        syncExtraSettings();
        closeTransient();
    }

    @Override
    public void onLanguagePickerBack() {
        closeTransient();
    }

    // ---- FontSelectionPage.Host ----

    @Override
    public void onFontSelected(String mode, String family) {
        if (FontSelectionPage.MODE_DISPLAY.equals(mode)) {
            displayFontFamily = family;
        } else {
            bodyFontFamily = family;
        }
        Fonts.setFamilies(bodyFontFamily, displayFontFamily);
        savePreferences();
        recreateKeepingSettings("DISPLAY");
    }

    @Override
    public void onFontSelectionBack() {
        closeTransient();
    }

    // ---- WebviewPage.Host ----

    @Override
    public void onWebviewBack() {
        closeTransient();
    }

    // ---- MessagesPage.Host / ChatPage.Host ----

    @Override
    public void onMessagesBack() {
        closeTransient();
    }

    @Override
    public void onOpenConversation(MessagesModel.Conversation conversation) {
        openTransient(new ChatPage(this, this, theme, getTransientTopInsetPx(), conversation));
    }

    @Override
    public void onChatBack() {
        closeTransient();
    }

    @Override
    public boolean isTwoPaneEnabled() {
        return currentLayout != null && currentLayout.canUseTwoPane();
    }

    @Override
    public ChatPage.Host chatHost() {
        return this;
    }

    @Override
    public void openKeySecurity() {
        openTransient(new XChatKeySecurityPage(this, this, theme, getTransientTopInsetPx()));
    }

    @Override
    public void onKeySecurityBack() {
        closeTransient();
    }

    @Override
    public void openSafetyNumber(MessagesModel.Conversation conversation) {
        if (conversation == null) return;
        openTransient(new SafetyNumberPage(this, this, theme, getTransientTopInsetPx(),
                conversation.peerUserId, conversation.title, conversation.handle));
    }

    @Override
    public void openConversationInfo(final MessagesModel.Conversation conversation) {
        if (conversation == null) return;
        final ChatPage origin = currentPage instanceof ChatPage ? (ChatPage) currentPage : null;
        openTransient(new ConversationInfoPage(this, new ConversationInfoPage.Host() {
            @Override
            public void onConversationInfoBack() {
                closeTransient();
            }

            @Override
            public void onSearchMessagesRequested() {
                closeTransient();
                if (origin != null) origin.openSearchBar();
            }

            @Override
            public void onJumpToMessage(String messageId) {
                closeTransient();
                if (origin != null) origin.jumpToMessage(messageId);
            }

            @Override
            public void openSafetyNumber(MessagesModel.Conversation conv) {
                HarpyActivity.this.openSafetyNumber(conv);
            }

            @Override
            public void openAuthor(TweetModel seed) {
                HarpyActivity.this.openAuthor(seed);
            }

            @Override
            public void onConversationBlocked() {
                closeTransient();
                if (currentPage instanceof ChatPage) {
                    closeTransient();
                }
            }
        }, theme, getTransientTopInsetPx(), conversation));
    }

    @Override
    public void onSafetyNumberBack() {
        closeTransient();
    }

    @Override
    public void openTweetById(long tweetId) {
        if (tweetId <= 0L) return;
        TweetModel seed = new TweetModel();
        seed.tweetId = tweetId;
        openTweetDetail(seed);
    }

    @Override
    public void openLink(String url) {
        if (url == null || url.isEmpty()) return;
        if (openLinksExternally) {
            NavIntents.openUrl(this, url);
        } else {
            openTransient(new WebviewPage(this, this, theme, getTransientTopInsetPx(), url));
        }
    }

    // ---- BookmarksPage.Host ----

    @Override
    public void onBookmarksBack() {
        closeTransient();
    }

    // ---- ErrorPage.Host ----

    @Override
    public void onErrorGoHome() {
        int homeTarget = isTabVisible(PAGE_TIMELINE) ? PAGE_TIMELINE : firstVisiblePage();
        showPage(homeTarget);
    }

    @Override
    public void onErrorBack() {
        closeTransient();
    }

    private void syncExtraSettings() {
        SettingsPage settings = findActiveSettingsPage();
        if (settings != null) {
            settings.setExtraSettings(openLinksExternally, translateLanguage,
                    bodyFontFamily, displayFontFamily);
            settings.setAppLanguage(appLanguage);
        }
    }

    // ---- TabCustomizationPage.Host ----

    @Override
    public void onTabsChanged(List<TabSpec> updated) {
        tabSpecs.clear();
        if (updated != null && !updated.isEmpty()) {
            tabSpecs.addAll(updated);
        } else {
            tabSpecs.addAll(TabSpec.defaults());
        }
        sanitizeTabSpecs(tabSpecs);
        pruneRemovedListTabs();
        hiddenTabsMask = computeHiddenMask();
        savePreferences();
        rebuildTabs();
    }

    private void sanitizeTabSpecs(List<TabSpec> specs) {
        java.util.Set<String> seenListIds = new java.util.HashSet<>();
        int listCount = 0;
        for (int i = specs.size() - 1; i >= 0; i--) {
            TabSpec spec = specs.get(i);
            if (spec == null) {
                specs.remove(i);
                continue;
            }
            if (spec.isList()) {
                if (spec.listId == null || spec.listId.isEmpty()
                        || !seenListIds.add(spec.listId)) {
                    specs.remove(i);
                    continue;
                }
                listCount++;
                if (listCount > TabSpec.MAX_LIST_TABS) {
                    specs.remove(i);
                }
            }
        }
        boolean anyVisible = false;
        for (TabSpec spec : specs) {
            if (!spec.hidden) {
                anyVisible = true;
                break;
            }
        }
        if (!anyVisible && !specs.isEmpty()) {
            specs.get(0).hidden = false;
        }
    }

    @Override
    public void onTabsReset() {
        tabSpecs.clear();
        tabSpecs.addAll(TabSpec.defaults());
        pruneRemovedListTabs();
        hiddenTabsMask = 0;
        savePreferences();
        rebuildTabs();
    }

    private void pruneRemovedListTabs() {
        java.util.Iterator<java.util.Map.Entry<String, ListTimelinePage>> it =
                listTabPages.entrySet().iterator();
        while (it.hasNext()) {
            java.util.Map.Entry<String, ListTimelinePage> entry = it.next();
            if (findListSpec(entry.getKey()) == null) {
                ListTimelinePage page = entry.getValue();
                it.remove();
                createdPages.remove(page);
                try {
                    page.onDestroy();
                } catch (Throwable ignored) {
                }
            }
        }
    }

    @Override
    public void onTabCustomizationClose() {
        closeTransient();
        if (!activeListTabId.isEmpty() && findListSpec(activeListTabId) == null) {
            showPage(firstVisiblePage());
        } else if (activeListTabId.isEmpty() && currentIndex >= PAGE_TIMELINE
                && currentIndex <= PAGE_COMMUNITIES && !isTabVisible(currentIndex)) {
            showPage(firstVisiblePage());
        }
    }

    private int computeHiddenMask() {
        int mask = 0;
        for (TabSpec spec : tabSpecs) {
            if (!spec.isList() && spec.hidden && spec.pageIndex >= PAGE_TIMELINE
                    && spec.pageIndex <= PAGE_COMMUNITIES) {
                mask |= (1 << spec.pageIndex);
            }
        }
        return mask;
    }

    private TabSpec findListSpec(String id) {
        for (TabSpec spec : tabSpecs) {
            if (spec.isList() && spec.id.equals(id)) return spec;
        }
        return null;
    }

    @Override
    public void onCreateCustomTheme() {
        pendingCustomEditIndex = -1;
        openTransient(new CustomThemePage(this, this, theme, null, null, 0, 0, 0,
                0, 0, getTransientTopInsetPx()));
    }

    @Override
    public void onDeleteCustomTheme(int index) {
        int slot = index - 100;
        if (slot < 0 || slot >= customThemes.size()) return;
        boolean wasCurrent = theme.index == index;
        customThemes.remove(slot);
        // Reindex remaining customs so stored indices stay contiguous.
        List<HarpyTheme> kept = new ArrayList<>();
        for (int i = 0; i < customThemes.size(); i++) {
            HarpyTheme old = customThemes.get(i);
            kept.add(HarpyTheme.custom(100 + i, old.name, old.backgroundColors,
                    old.primary, old.secondary, old.cardColor,
                    old.statusBarColor, old.navBarColor));
        }
        customThemes.clear();
        customThemes.addAll(kept);
        if (wasCurrent) {
            theme = resolveTheme(
                    SettingsPage.isNight(this) ? systemDarkIndex : systemLightIndex);
            stampThemePrefs(theme);
        }
        savePreferences();
        SettingsPage activeSettings = findActiveSettingsPage();
        if (activeSettings != null) {
            activeSettings.setCustomThemes(customThemes);
        }
        applyTheme();
    }

    @Override
    public void onSystemThemeAssigned(boolean light, int index) {
        if (light) {
            systemLightIndex = index;
        } else {
            systemDarkIndex = index;
        }
        savePreferences();
        SettingsPage activeSettings = findActiveSettingsPage();
        if (activeSettings != null) {
            activeSettings.setSystemThemeAssignments(systemLightIndex, systemDarkIndex);
        }
        boolean night = SettingsPage.isNight(this);
        if ((light && !night) || (!light && night)) {
            theme = resolveTheme(index);
            stampThemePrefs(theme);
            savePreferences();
            applyTheme();
        }
    }

    @Override
    public void onEditCustomTheme(int index) {
        int slot = index - 100;
        if (slot < 0 || slot >= customThemes.size()) return;
        pendingCustomEditIndex = slot;
        HarpyTheme stored = customThemes.get(slot);
        openTransient(new CustomThemePage(this, this, theme, stored.name,
                stored.backgroundColors, stored.primary, stored.secondary,
                stored.cardColor, stored.statusBarColor, stored.navBarColor,
                getTransientTopInsetPx()));
    }

    // ---- DrawerPage.Host ----

    @Override
    public void onThemeSelected(int index) {
        theme = resolveTheme(index);
        stampThemePrefs(theme);
        savePreferences();
        applyTheme();
    }

    private void stampThemePrefs(HarpyTheme target) {
        target.fontDelta = fontDelta;
        target.performanceMode = performanceMode;
        target.use24Hour = use24Hour;
        target.cropTweetImage = cropTweetImage;
        target.hidePossiblySensitive = hidePossiblySensitive;
        target.showAbsoluteTime = showAbsoluteTime;
        target.mediaQualityMode = dataSaver ? 2 : mediaQualityMode;
        target.autoplayGifsMode = dataSaver ? 2 : autoplayGifsMode;
        target.autoplayVideosMode = dataSaver ? 2 : autoplayVideosMode;
        target.showDownloadDialog = showDownloadDialog;
    }

    private static int clampMode(int mode) {
        return Math.max(0, Math.min(2, mode));
    }

    private boolean effectiveHighQuality() {
        if (dataSaver) return false;
        return mediaQualityMode == 0
                || (mediaQualityMode == 1 && isOnWifi());
    }

    private boolean isOnWifi() {
        try {
            ConnectivityManager cm = (ConnectivityManager)
                    getSystemService(Context.CONNECTIVITY_SERVICE);
            if (cm == null) return false;
            android.net.Network network = cm.getActiveNetwork();
            if (network == null) return false;
            NetworkCapabilities caps = cm.getNetworkCapabilities(network);
            return caps != null
                    && caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI);
        } catch (Throwable ignored) {
            return false;
        }
    }

    private HarpyTheme resolveTheme(int index) {
        if (index >= 100) {
            int slot = index - 100;
            if (slot >= 0 && slot < customThemes.size()) {
                return customThemes.get(slot);
            }
            return HarpyTheme.predefined(0);
        }
        if (index == -2 || index == -1) {
            return HarpyTheme.materialYou(this, index == -1);
        }
        return HarpyTheme.predefined(index >= 0 && index <= 5 ? index : 0);
    }

    @Override
    public void onHidePromotedChanged(boolean hide) {
        hidePromoted = hide;
        savePreferences();
        timelinePage.setHidePromoted(hide);
    }

    @Override
    public void onOpenOriginal() {
        Intent stockIntent = new Intent();
        stockIntent.setComponent(new android.content.ComponentName(
                getPackageName(), "com.x.android.main.MainActivity"));
        try {
            startActivity(stockIntent);
        } catch (Throwable t) {
            android.util.Log.w("F4THarpy", "open original X failed", t);
        }
    }

    @Override
    public void onLogout() {
        dismissTabletDrawer();
        HarpyToast.show(this, theme,
                HarpyI18n.t("drawer.logging_out", "logging out..."), false);
        HarpyAccount.logoutCurrentAccount(this, new HarpyAccount.LogoutCallback() {
            @Override
            public void onDone(final long nextActiveUserId) {
                if (isFinishing() || isDestroyed()) return;
                if (nextActiveUserId > 0L) {
                    handleAccountSwitched();
                } else {
                    showLoginOverlay();
                }
            }

            @Override
            public void onError(String message) {
                HarpyToast.show(HarpyActivity.this, theme,
                        HarpyI18n.t("drawer.logout_failed", "logout failed")
                                + (message != null && !message.isEmpty() ? ": " + message : ""),
                        false);
            }
        });
    }

    @Override
    public void onSwitchAccount(final long userId) {
        if (userId <= 0L) return;
        HarpyToast.show(this, theme,
                HarpyI18n.t("drawer.switching_account", "switching account..."), false);
        HarpyAccount.switchAccount(userId, new Runnable() {
            @Override
            public void run() {
                if (isFinishing() || isDestroyed()) return;
                if (HarpyAccount.readActiveUserId(HarpyActivity.this) == userId) {
                    handleAccountSwitched();
                } else {
                    HarpyToast.show(HarpyActivity.this, theme,
                            HarpyI18n.t("drawer.switch_failed", "failed to switch account"), false);
                }
            }
        });
    }

    @Override
    public void onAddAccount() {
        if (HarpyAccount.readActiveUserId(this) <= 0L) {
            showLoginOverlay();
            return;
        }
        showLoginOverlay(true);
    }

    private void handleAccountSwitched() {
        dismissTabletDrawer();
        while (!transientStack.isEmpty()) {
            HarpyPage transientToClose = transientStack.pop();
            createdPages.remove(transientToClose);
            try {
                transientToClose.onDestroy();
            } catch (Throwable ignored) {
            }
        }
        activeListTabId = "";
        latestMentionKey = "";
        if (timelinePage != null) {
            timelinePage.resetForAccountSwitch();
        }
        if (mediaPage != null) {
            mediaPage.clear();
        }
        for (HarpyPage page : pages) {
            if (page instanceof MentionsPage) {
                ((MentionsPage) page).resetForAccountSwitch();
            } else if (page instanceof SearchPage) {
                ((SearchPage) page).resetForAccountSwitch();
            }
        }
        for (ListTimelinePage listPage
                : new ArrayList<>(listTabPages.values())) {
            try {
                listPage.onDestroy();
            } catch (Throwable ignored) {
            }
            createdPages.remove(listPage);
        }
        listTabPages.clear();
        if (sideColumn != null) sideColumn.resetForAccountSwitch();
        if (HarpyBackend.isInstalled()) {
            HarpyBackend.get().dm().clearConversations();
            HarpyBackend.get().dm().triggerSync();
            HarpyBackend.get().dm().refresh(this);
        }
        showPage(PAGE_TIMELINE);
        hydrateCurrentUserProfile();
        if (timelinePage != null) {
            timelinePage.refreshHome();
        }
    }

    private void hydrateCurrentUserProfile() {
        UserModel current = HarpyAccount.getCurrentUser();
        if (current == null || current.screenName == null || current.screenName.isEmpty()) {
            return;
        }
        if (!current.avatarUrl.isEmpty() && current.followersCount >= 0) return;
        if (!HarpyBackend.isReady()) return;
        HarpyBackend.get().users().fetchByScreenName(current.screenName, new BackendTypes.Callback<UserModel>() {
                    @Override
                    public void onSuccess(UserModel user) {
                if (user != null) HarpyAccount.cacheProfile(user);
            
                    }

                    @Override
                    public void onError(BackendTypes.Error err) {
                        final UserModel user = null;

                if (user != null) HarpyAccount.cacheProfile(user);
            
                    }
                });
    }

    @Override
    public void navigate(DrawerPage.Destination destination) {
        if (destination == null) return;
        switch (destination) {
            case PROFILE:
                UserModel current = HarpyAccount.getCurrentUser();
                TweetModel seed = current != null ? current.toSeedTweet() : new TweetModel();
                if ((seed.authorHandle == null || seed.authorHandle.isEmpty())
                        && (seed.authorName == null || seed.authorName.isEmpty())) {
                    openTransient(new ErrorPage(this, this, theme, getTransientTopInsetPx(),
                            HarpyI18n.t("drawer.account_fallback", "your account"),
                            "https://twitter.com/profile"));
                } else {
                    openAuthor(seed);
                }
                break;
            case FOLLOWING:
                UserModel followingUser = HarpyAccount.getCurrentUser();
                openUserConnections(BackendServices.ConnectionKind.FOLLOWING,
                        followingUser != null ? followingUser.screenName : "");
                break;
            case FOLLOWERS:
                UserModel followersUser = HarpyAccount.getCurrentUser();
                openUserConnections(BackendServices.ConnectionKind.FOLLOWERS,
                        followersUser != null ? followersUser.screenName : "");
                break;
            case COMPOSE:
                openComposer();
                break;
            case DRAFTS:
                onOpenDrafts();
                break;
            case ARTICLES:
                onOpenArticles();
                break;
            case LISTS:
                openTransient(new ListShowPage(this, this, theme, getTransientTopInsetPx()));
                break;
            case BOOKMARKS:
                openTransient(new BookmarksPage(this, this, theme, getTransientTopInsetPx()));
                break;
            case OFFLINE_CENTER:
                onOpenOfflineCenter();
                break;
            case FOLLOW_REQUESTS:
                onOpenFollowRequests();
                break;
            case MUTE_BLOCK:
                onOpenMuteBlock();
                break;
            case PRIVACY_CENTER:
                onOpenPrivacyCenter();
                break;
            case SETTINGS:
                openSettings();
                break;
            case ABOUT:
                onOpenAbout();
                break;
            default:
                break;
        }
    }

    // ---- preferences ----

    private void loadPreferences() {
        SharedPreferences prefs = getSharedPreferences(PREFS, MODE_PRIVATE);
        loadCustomThemes(prefs.getString("customThemesJson", null));
        int themeIndex = prefs.getInt("themeIndex", 0);
        theme = resolveTheme(themeIndex);
        hidePromoted = prefs.getBoolean("hidePromoted", true);
        hideAppBar = prefs.getBoolean("hideAppBar", true);
        compactMode = prefs.getBoolean("compactMode", false);
        fontDelta = prefs.getInt("fontDelta", 0);
        bottomAppBar = prefs.getBoolean("bottomAppBar", false);
        floatingCompose = prefs.getBoolean("floatingCompose", false);
        performanceMode = prefs.getBoolean("performanceMode", false);
        use24Hour = prefs.getBoolean("use24Hour", false);
        mediaQualityHigh = prefs.getBoolean("mediaQualityHigh", false);
        startVideoMuted = prefs.getBoolean("startVideoMuted", false);
        autoplayGifs = prefs.getBoolean("autoplayGifs", true);
        autoplayVideos = prefs.getBoolean("autoplayVideos", false);
        mediaQualityMode = prefs.contains("mediaQualityMode")
                ? clampMode(prefs.getInt("mediaQualityMode", 2))
                : (mediaQualityHigh ? 0 : 2);
        autoplayGifsMode = prefs.contains("autoplayGifsMode")
                ? clampMode(prefs.getInt("autoplayGifsMode", 1))
                : (autoplayGifs ? 1 : 2);
        autoplayVideosMode = prefs.contains("autoplayVideosMode")
                ? clampMode(prefs.getInt("autoplayVideosMode", 2))
                : (autoplayVideos ? 0 : 2);
        dataSaver = prefs.getBoolean("dataSaver", false);
        cropTweetImage = prefs.getBoolean("cropTweetImage", false);
        hidePossiblySensitive = prefs.getBoolean("hidePossiblySensitive", false);
        showAbsoluteTime = prefs.getBoolean("showAbsoluteTime", false);
        showDownloadDialog = prefs.getBoolean(DownloadPathDialog.PREF_SHOW_DIALOG, true);
        sideColumnEnabled = HarpyLayout.readSideColumnEnabled(this);
        layoutMode = HarpyLayout.normalizeMode(prefs.getString("layoutMode",
                HarpyLayout.MODE_AUTO));
        systemLightIndex = prefs.getInt("systemLightTheme", 1);
        systemDarkIndex = prefs.getInt("systemDarkTheme", 0);
        hiddenTabsMask = prefs.getInt("hiddenTabs", 0);
        tabSpecs.clear();
        tabSpecs.addAll(TabSpec.fromJson(prefs.getString("customTabsJson", null),
                hiddenTabsMask));
        hiddenTabsMask = computeHiddenMask();
        setupDone = prefs.getBoolean("setupDone", false);
        openLinksExternally = prefs.getBoolean("openLinksExternally", false);
        translateLanguage = prefs.getString("translateLanguage",
                LanguagePickerPage.CODE_SYSTEM);
        appLanguage = prefs.getString("appLanguage", HarpyI18n.LANG_SYSTEM);
        bodyFontFamily = prefs.getString("bodyFontFamily", Fonts.FAMILY_OPEN_SANS);
        displayFontFamily = prefs.getString("displayFontFamily", Fonts.FAMILY_COMFORTAA);
        lastViewedMention = prefs.getString("lastViewedMention", "");
        Fonts.setFamilies(bodyFontFamily, displayFontFamily);
        HarpySpacing.compact = compactMode;
        theme.fontDelta = fontDelta;
        theme.performanceMode = performanceMode;
        theme.use24Hour = use24Hour;
        theme.cropTweetImage = cropTweetImage;
        theme.hidePossiblySensitive = hidePossiblySensitive;
        theme.showAbsoluteTime = showAbsoluteTime;
        theme.mediaQualityMode = dataSaver ? 2 : mediaQualityMode;
        theme.autoplayGifsMode = dataSaver ? 2 : autoplayGifsMode;
        theme.autoplayVideosMode = dataSaver ? 2 : autoplayVideosMode;
        theme.showDownloadDialog = showDownloadDialog;
        currentThemeInstance = theme;
        ImageLoader.setHighQuality(effectiveHighQuality());
        loadFilterState(prefs);
    }

    private void loadCustomThemes(String json) {
        customThemes.clear();
        if (json == null || json.isEmpty()) return;
        try {
            org.json.JSONArray array = new org.json.JSONArray(json);
            for (int i = 0; i < array.length(); i++) {
                org.json.JSONObject item = array.optJSONObject(i);
                if (item == null) continue;
                org.json.JSONArray bgArray = item.optJSONArray("bg");
                int[] bg = new int[bgArray != null ? bgArray.length() : 0];
                for (int j = 0; j < bg.length; j++) {
                    bg[j] = bgArray.optInt(j, 0xFF000000);
                }
                if (bg.length == 0) bg = new int[]{0xFF000000};
                customThemes.add(HarpyTheme.custom(100 + i,
                        item.optString("name", "custom"), bg,
                        item.optInt("primary", 0xFFF3AA2F),
                        item.optInt("secondary", 0xFF4689FF),
                        item.optInt("card", 0x161C85DF),
                        item.optInt("statusBar", 0),
                        item.optInt("navBar", 0)));
            }
        } catch (Throwable ignored) {
            customThemes.clear();
        }
    }

    private String customThemesToJson() {
        try {
            org.json.JSONArray array = new org.json.JSONArray();
            for (HarpyTheme custom : customThemes) {
                org.json.JSONObject item = new org.json.JSONObject();
                item.put("name", custom.name);
                org.json.JSONArray bg = new org.json.JSONArray();
                for (int color : custom.backgroundColors) bg.put(color);
                item.put("bg", bg);
                item.put("primary", custom.primary);
                item.put("secondary", custom.secondary);
                item.put("card", custom.cardColor);
                item.put("statusBar", custom.statusBarColor);
                item.put("navBar", custom.navBarColor);
                array.put(item);
            }
            return array.toString();
        } catch (Throwable ignored) {
            return null;
        }
    }

    private void loadFilterState(SharedPreferences prefs) {
        String v3 = prefs.getString("filterStateV3", null);
        if (v3 != null && !v3.isEmpty()) {
            filterState = FilterState.fromJson(v3);
        } else {
            String migrated = null;
            String listJson = prefs.getString("timelineFiltersJson", null);
            if (listJson != null && !listJson.isEmpty()) {
                try {
                    org.json.JSONArray array = new org.json.JSONArray(listJson);
                    int idx = prefs.getInt("activeFilterIndex", -1);
                    if (idx >= 0 && idx < array.length()) {
                        migrated = array.optString(idx, null);
                    }
                    if (migrated == null && array.length() > 0) {
                        migrated = array.optString(0, null);
                    }
                } catch (Throwable ignored) {
                }
            }
            if (migrated == null) {
                migrated = prefs.getString("timelineFilterJson", null);
            }
            filterState = FilterState.fromLegacySpecJson(migrated);
        }
        FilterState.current = filterState;
    }

    private void savePreferences() {
        SharedPreferences.Editor editor = getSharedPreferences(PREFS, MODE_PRIVATE).edit()
                .putInt("themeIndex", theme.index)
                .putBoolean("hidePromoted", hidePromoted)
                .putBoolean("hideAppBar", hideAppBar)
                .putBoolean("compactMode", compactMode)
                .putInt("fontDelta", fontDelta)
                .putBoolean("bottomAppBar", bottomAppBar)
                .putBoolean("floatingCompose", floatingCompose)
                .putBoolean("performanceMode", performanceMode)
                .putBoolean("use24Hour", use24Hour)
                .putBoolean("mediaQualityHigh", mediaQualityMode == 0)
                .putBoolean("startVideoMuted", startVideoMuted)
                .putBoolean("autoplayGifs", autoplayGifsMode == 0)
                .putBoolean("autoplayVideos", autoplayVideosMode == 0)
                .putInt("mediaQualityMode", mediaQualityMode)
                .putInt("autoplayGifsMode", autoplayGifsMode)
                .putInt("autoplayVideosMode", autoplayVideosMode)
                .putBoolean("dataSaver", dataSaver)
                .putBoolean("cropTweetImage", cropTweetImage)
                .putBoolean("hidePossiblySensitive", hidePossiblySensitive)
                .putBoolean("showAbsoluteTime", showAbsoluteTime)
                .putBoolean(DownloadPathDialog.PREF_SHOW_DIALOG, showDownloadDialog)
                .putString("layoutMode", layoutMode)
                .putBoolean(HarpyLayout.PREF_SIDE_COLUMN, sideColumnEnabled)
                .putInt("systemLightTheme", systemLightIndex)
                .putInt("systemDarkTheme", systemDarkIndex)
                .putInt("hiddenTabs", hiddenTabsMask)
                .putString("customTabsJson", TabSpec.toJson(tabSpecs))
                .putBoolean("setupDone", setupDone)
                .putBoolean("openLinksExternally", openLinksExternally)
                .putString("translateLanguage", translateLanguage)
                .putString("appLanguage", appLanguage)
                .putString("bodyFontFamily", bodyFontFamily)
                .putString("displayFontFamily", displayFontFamily)
                .putString("lastViewedMention", lastViewedMention);
        String filterJson = filterState.toJson();
        if (filterJson != null) {
            editor.putString("filterStateV3", filterJson);
        }
        editor.remove("timelineFilterJson");
        editor.remove("timelineFiltersJson");
        editor.remove("listFiltersJson");
        editor.remove("activeFilterIndex");
        String customsJson = customThemesToJson();
        if (customsJson != null) editor.putString("customThemesJson", customsJson);
        editor.apply();
    }

    private GradientDrawable backgroundDrawable() {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setOrientation(GradientDrawable.Orientation.TOP_BOTTOM);
        drawable.setColors(theme.backgroundColors.length > 1
                ? theme.backgroundColors
                : new int[]{theme.backgroundColors[0], theme.backgroundColors[0]});
        return drawable;
    }

    private int resourceDimen(String name) {
        int id = getResources().getIdentifier(name, "dimen", "android");
        return id != 0 ? getResources().getDimensionPixelSize(id) : 0;
    }

    private int dp(float value) {
        return HarpySpacing.dp(this, value);
    }

    // ---- CommunitiesPage.Host / CommunityDetailPage.Host / CommunitySearchPage.Host ----

    @Override
    public void openMedia(TweetModel model, int index) {
        NavIntents.openMedia(this, model, index);
    }

    @Override
    public void openMediaActions(TweetModel model, int index) {
        if (model != null && model.mediaUrls != null
                && index >= 0 && index < model.mediaUrls.size()) {
            MediaActionsSheet.show(this, theme, model.mediaUrls.get(index));
        }
    }

    @Override
    public void openUrl(String url) {
        onOpenUrl(url);
    }

    @Override
    public void openUrlActions(String url) {
        if (url != null && !url.isEmpty()) {
            UrlActionsSheet.show(this, theme, url);
        }
    }

    @Override
    public void openTweetActions(TweetModel model) {
        if (model == null) return;
        TweetActionsSheet.show(this, theme, model, new TweetActionsSheet.Listener() {
            @Override
            public void onReply(TweetModel clicked) {
                openReply(clicked);
            }

            @Override
            public void onQuote(TweetModel clicked) {
                openQuote(clicked);
            }

            @Override
            public void onDeleted(TweetModel clicked) {
                applyFilterState();
            }
        });
    }

    @Override
    public void openRetweetPopup(TweetModel model, View anchor) {
        if (model == null || anchor == null) return;
        RetweetPopup.show(anchor, theme, model, new RetweetPopup.Listener() {
            @Override
            public void onRetweetToggled(TweetModel clicked) {
                // Card state updates inside RetweetPopup.
            }

            @Override
            public void onQuote(TweetModel clicked) {
                openQuote(clicked);
            }

            @Override
            public void onViewRetweeters(TweetModel clicked) {
                openRetweeters(clicked);
            }
        });
    }

    @Override
    public void openCommunity(CommunityModel seed) {
        if (seed == null || seed.id == null || seed.id.isEmpty()) return;
        openTransient(new CommunityDetailPage(this, this, theme,
                getTransientTopInsetPx(), seed.id, seed));
    }

    @Override
    public void openCommunityById(String communityId) {
        if (communityId == null || communityId.trim().isEmpty()) return;
        openTransient(new CommunityDetailPage(this, this, theme,
                getTransientTopInsetPx(), communityId.trim(), null));
    }

    @Override
    public void openCommunitySearch() {
        openTransient(new CommunitySearchPage(this, this, theme,
                getTransientTopInsetPx(), null));
    }

    @Override
    public void openCommunitySearchIn(CommunityModel community) {
        openTransient(new CommunitySearchPage(this, this, theme,
                getTransientTopInsetPx(), community));
    }

    @Override
    public void openCommunityCompose(CommunityModel community) {
        ComposePage page = new ComposePage(this, this, theme, getTransientTopInsetPx(), null, false);
        page.setTargetCommunity(community);
        openTransient(page);
    }

    @Override
    public void onCommunityDetailBack() {
        closeTransient();
    }

    @Override
    public void onCommunitySearchBack() {
        closeTransient();
    }

    // ---- Compose completeness hosts ----

    void openEditTweet(TweetModel model) {
        if (model == null || model.tweetId <= 0L) return;
        ComposePage page = new ComposePage(this, this, theme, getTransientTopInsetPx(), null, false);
        page.setEditTarget(model);
        openTransient(page);
    }

    void openEditHistory(TweetModel model) {
        if (model == null || model.tweetId <= 0L) return;
        openTransient(new EditHistoryPage(this, this, theme, getTransientTopInsetPx(), model.tweetId));
    }

    @Override
    public void openGifPicker(final ComposePage origin) {
        openTransient(new GifPickerPage(this, new GifPickerPage.Host() {
            @Override
            public void onGifPickerCancel() {
                closeTransient();
            }

            @Override
            public void onGifSelected(android.net.Uri localGifUri, String altText) {
                closeTransient();
                if (origin != null) {
                    origin.onGifPicked(localGifUri, altText);
                }
            }
        }, theme, getTransientTopInsetPx()));
    }

    @Override
    public void openMediaPicker(final ComposePage origin, final int targetThreadIndex) {
        openTransient(new MediaPickerPage(this, new MediaPickerPage.Host() {
            @Override
            public void onMediaPickerCancel() {
                closeTransient();
            }

            @Override
            public void onMediaPickerPicked(java.util.List<android.net.Uri> uris,
                                            int threadSlotIndex) {
                closeTransient();
                if (origin != null) {
                    origin.onMediaPicked(uris, threadSlotIndex);
                }
            }
        }, theme, getTransientTopInsetPx(), targetThreadIndex));
    }

    @Override
    public void openPhotoEditor(final ComposePage origin, android.net.Uri uri, final int mediaIndex) {
        if (uri == null) return;
        openTransient(new PhotoEditorPage(this, new PhotoEditorPage.Host() {
            @Override
            public void onPhotoEditorCancel() {
                closeTransient();
            }

            @Override
            public void onPhotoEditorSaved(android.net.Uri editedUri) {
                closeTransient();
                if (origin != null) {
                    origin.onPhotoEdited(mediaIndex, editedUri);
                }
            }
        }, theme, getTransientTopInsetPx(), uri));
    }

    @Override
    public void openVideoTrim(final ComposePage origin, android.net.Uri uri, final int mediaIndex) {
        if (uri == null) return;
        openTransient(new VideoTrimPage(this, new VideoTrimPage.Host() {
            @Override
            public void onVideoTrimCancel() {
                closeTransient();
            }

            @Override
            public void onVideoTrimSaved(android.net.Uri trimmedUri, android.net.Uri coverUri) {
                closeTransient();
                if (origin != null) {
                    origin.onVideoTrimmed(mediaIndex, trimmedUri, coverUri);
                }
            }
        }, theme, getTransientTopInsetPx(), uri));
    }

    @Override
    public void onEditHistoryBack() {
        closeTransient();
    }

    @Override
    public void onArticlesBack() {
        closeTransient();
    }

    @Override
    public void openArticleComposer(BackendTypes.ArticleEntityItem seed) {
        openTransient(new ArticleComposerPage(this, this, theme, getTransientTopInsetPx(), seed));
    }

    @Override
    public void openArticleUrl(String url) {
        if (url == null || url.trim().isEmpty()) return;
        openTransient(new WebviewPage(this, this, theme, getTransientTopInsetPx(), url));
    }

    @Override
    public void onArticleComposerClose(boolean changed) {
        closeTransient();
        if (changed && currentPage instanceof ArticlesListPage) {
            ((ArticlesListPage) currentPage).reload();
        }
    }

    // ---- Notifications / Privacy / Accessibility hosts ----

    @Override
    public void onOpenNotificationsSettings() {
        openTransient(new NotificationsSettingsPage(this, this, theme, getTransientTopInsetPx()));
    }

    @Override
    public void onNotificationsSettingsBack() {
        closeTransient();
    }

    @Override
    public void onOpenPrivacyCenter() {
        openTransient(new PrivacyCenterPage(this, this, theme, getTransientTopInsetPx()));
    }

    @Override
    public void onOpenAccessibilitySettings() {
        openTransient(new AccessibilitySettingsPage(this, this, theme,
                getTransientTopInsetPx()));
    }

    @Override
    public void onPrivacyAccessibilityBack() {
        closeTransient();
    }

    @Override
    public void onOpenKeySecurity() {
        openKeySecurity();
    }

    @Override
    public void openWebSettings(String url) {
        if (url == null || url.trim().isEmpty()) return;
        openTransient(new WebviewPage(this, this, theme, getTransientTopInsetPx(), url));
    }

    // ---- Offline Center + horizontal tab swipe ----

    @Override
    public void onOpenOfflineCenter() {
        openTransient(new OfflineCenterPage(this, this, theme, getTransientTopInsetPx()));
    }

    @Override
    public void onOfflineCenterBack() {
        closeTransient();
    }

    @Override
    public void onOpenCachedTimeline() {
        while (!transientStack.isEmpty()) closeTransient();
        showPage(PAGE_TIMELINE);
    }

    private float swipeDownX;
    private float swipeDownY;
    private boolean swipeTracking;

    @Override
    public boolean dispatchTouchEvent(android.view.MotionEvent ev) {
        if (currentLayout != null && currentLayout.isTablet()) {
            swipeTracking = false;
            return super.dispatchTouchEvent(ev);
        }
        if (ev != null && transientStack.isEmpty() && !showsLoginOverlay) {
            int action = ev.getActionMasked();
            if (action == android.view.MotionEvent.ACTION_DOWN) {
                swipeDownX = ev.getX();
                swipeDownY = ev.getY();
                swipeTracking = true;
            } else if (action == android.view.MotionEvent.ACTION_UP && swipeTracking) {
                swipeTracking = false;
                if (TweetCardView.isSwipeActiveOrRecent()) {
                    return super.dispatchTouchEvent(ev);
                }
                float dx = ev.getX() - swipeDownX;
                float dy = ev.getY() - swipeDownY;
                float minDx = HarpySpacing.dp(this, 96);
                if (Math.abs(dx) > minDx && Math.abs(dx) > Math.abs(dy) * 2.2f) {
                    stepVisibleTab(dx < 0f ? 1 : -1);
                }
            } else if (action == android.view.MotionEvent.ACTION_CANCEL) {
                swipeTracking = false;
            }
        } else {
            swipeTracking = false;
        }
        return super.dispatchTouchEvent(ev);
    }

    private void stepVisibleTab(int delta) {
        List<Integer> order = new ArrayList<>();
        for (TabSpec spec : tabSpecs) {
            if (!spec.hidden && !spec.isList() && spec.pageIndex != PAGE_CUSTOMIZE
                    && spec.pageIndex >= 0 && spec.pageIndex < pages.length
                    && pages[spec.pageIndex] != null) {
                order.add(Integer.valueOf(spec.pageIndex));
            }
        }
        if (order.size() < 2) return;
        int idx = order.indexOf(Integer.valueOf(currentIndex));
        if (idx < 0) return;
        int next = idx + delta;
        if (next < 0 || next >= order.size()) return;
        showPage(order.get(next).intValue());
    }
}
