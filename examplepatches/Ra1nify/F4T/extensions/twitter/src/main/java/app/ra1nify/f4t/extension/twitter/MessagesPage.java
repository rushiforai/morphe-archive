package app.ra1nify.f4t.extension.twitter;

import android.app.Activity;
import android.graphics.Color;
import android.graphics.Outline;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewOutlineProvider;
import android.widget.BaseAdapter;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import app.ra1nify.f4t.extension.twitter.backend.HarpyBackend;
import app.ra1nify.f4t.extension.twitter.backend.BackendServices;
import app.ra1nify.f4t.extension.twitter.backend.BackendTypes;

/** Direct Messages inbox and requests page. */
final class MessagesPage implements HarpyPage {

    interface Host {
        void onMessagesBack();

        void onOpenConversation(MessagesModel.Conversation conversation);

        void openKeySecurity();

        /** Returns whether split-pane layout is enabled. */
        default boolean isTwoPaneEnabled() {
            return false;
        }

        default ChatPage.Host chatHost() {
            return null;
        }
    }

    private static final long SKELETON_DELAY_MS = 1000L;
    private static final int PLACEHOLDER_COUNT = 6;

    private final Activity activity;
    private final Host host;
    private final int topInsetPx;
    private final boolean showBack;
    private HarpyTheme theme;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private final List<MessagesModel.Conversation> allConversations = new ArrayList<>();
    private boolean showRequests;
    private boolean showArchived;
    private boolean loading = true;
    private boolean destroyed;
    private String loadErrorReason;
    // Refresh local preference snapshots.
    private Set<String> pinnedSnapshot = new HashSet<>();
    private Set<String> mutedSnapshot = new HashSet<>();
    private Set<String> acceptedSnapshot = new HashSet<>();
    private Set<String> blockedSnapshot = new HashSet<>();

    private LinearLayout rootView;
    private LinearLayout listPane;
    private FrameLayout detailPane;
    private ChatPage detailChatPage;
    private MessagesModel.Conversation activeConversation;
    private boolean twoPaneLayout;
    private int listPaneWidthDp = 320;
    private TextView inboxTab;
    private TextView requestsTab;
    private TextView archivedTab;
    private LinearLayout securityBanner;
    private TextView securityBannerText;
    private View requestsDot;
    private ListView listView;
    private ConversationAdapter adapter;
    private HarpyPullToRefreshLayout pullRefresh;
    private LinearLayout loadingColumn;
    private LinearLayout emptyBox;
    private TextView emptyText;
    private LinearLayout errorBox;
    private TextView errorText;
    private TextView errorDetailView;
    private android.graphics.drawable.GradientDrawable errorDetailBg;
    private TextView errorCopyBtn;
    private android.graphics.drawable.GradientDrawable errorCopyBg;
    private final PageTopActions topActions;

    private final Runnable finishSkeletonTask = new Runnable() {
        @Override
        public void run() {
            if (destroyed) return;
            loading = false;
            if (pullRefresh != null) pullRefresh.setRefreshing(false);
            applyState();
        }
    };

    private final BackendServices.DmService.ConversationsListener storeListener = new BackendServices.DmService.ConversationsListener() {
        @Override
        public void onConversationsChanged(final List<MessagesModel.Conversation> conversations) {
            activity.runOnUiThread(new Runnable() {
                @Override
                public void run() {
                    if (destroyed) return;
                    allConversations.clear();
                    if (conversations != null) allConversations.addAll(conversations);
                    loadErrorReason = null;
                    loading = false;
                    if (pullRefresh != null) pullRefresh.setRefreshing(false);
                    handler.removeCallbacks(finishSkeletonTask);
                    applyState();
                }
            });
        }

        @Override
        public void onLoadError(final String reason) {
            activity.runOnUiThread(new Runnable() {
                @Override
                public void run() {
                    if (destroyed) return;
                    loadErrorReason = reason != null ? reason : "";
                    loading = false;
                    if (pullRefresh != null) pullRefresh.setRefreshing(false);
                    handler.removeCallbacks(finishSkeletonTask);
                    applyState();
                }
            });
        }
    };

    MessagesPage(Activity activity, Host host, HarpyTheme theme, int topInsetPx) {
        this(activity, host, theme, topInsetPx, true);
    }

    MessagesPage(Activity activity, Host host, HarpyTheme theme, int topInsetPx,
                 boolean showBack) {
        this.activity = activity;
        this.host = host;
        this.theme = theme;
        this.topInsetPx = topInsetPx;
        this.showBack = showBack;
        this.topActions = new PageTopActions(activity, theme, "messages",
                new PageTopActions.Provider() {
                    @Override
                    public List<PageAction> actions() {
                        return buildPageActions();
                    }
                });
        HarpyBackend.get().dm().addConversationsListener(storeListener);
    }

    private List<PageAction> buildPageActions() {
        List<PageAction> actions = new ArrayList<>();
        actions.add(new PageAction(HarpyIcons.Icon.KEY,
                HarpyI18n.t("xchat.security_title", "encryption & key backup"),
                false, false, new Runnable() {
            @Override
            public void run() {
                if (host != null) host.openKeySecurity();
            }
        }));
        actions.add(new PageAction(HarpyIcons.Icon.REFRESH,
                HarpyI18n.t("common.refresh", "refresh"), false, false, new Runnable() {
            @Override
            public void run() {
                triggerRefresh();
            }
        }));
        actions.add(new PageAction(HarpyIcons.Icon.FEATHER,
                HarpyI18n.t("fab.new_message", "new message"), false, false, new Runnable() {
            @Override
            public void run() {
                showNewConversationDialog();
            }
        }));
        return actions;
    }

    @Override
    public List<PageAction> pageActions() {
        return topActions.actions();
    }

    @Override
    public String pageActionsOwnerTag() {
        return topActions.ownerTag();
    }

    @Override
    public boolean pageActionsBadgeVisible() {
        return false;
    }

    @Override
    public void onTopActionsModeChanged(boolean floating) {
        topActions.setFloatingMode(floating);
    }

    @Override
    public void onShow() {
        topActions.notifyChanged();
        refreshSecurityBanner();
        if (detailChatPage != null) detailChatPage.onShow();
    }

    @Override
    public View onCreateView() {
        if (rootView != null) return rootView;

        rootView = new LinearLayout(activity);
        rootView.setOrientation(LinearLayout.HORIZONTAL);
        setupPanes();
        buildContent();

        List<MessagesModel.Conversation> cached = HarpyBackend.get().dm().getConversations();
        if (!cached.isEmpty()) {
            allConversations.clear();
            allConversations.addAll(cached);
            loading = false;
            applyState();
        } else {
            startSkeletonCycle();
        }
        HarpyBackend.get().dm().triggerSync();
        HarpyBackend.get().dm().refresh(activity);
        refreshSecurityBanner();
        return rootView;
    }

    private void setupPanes() {
        if (rootView == null) return;
        twoPaneLayout = host != null && host.isTwoPaneEnabled();
        listPaneWidthDp = resolveListPaneWidthDp();
        rootView.removeAllViews();
        listPane = new LinearLayout(activity);
        listPane.setOrientation(LinearLayout.VERTICAL);
        if (twoPaneLayout) {
            rootView.addView(listPane, new LinearLayout.LayoutParams(
                    dp(listPaneWidthDp), LinearLayout.LayoutParams.MATCH_PARENT));
            View divider = new View(activity);
            divider.setBackgroundColor(theme.divider);
            rootView.addView(divider, new LinearLayout.LayoutParams(
                    Math.max(1, dp(1)), LinearLayout.LayoutParams.MATCH_PARENT));
            detailPane = new FrameLayout(activity);
            rootView.addView(detailPane, new LinearLayout.LayoutParams(
                    0, LinearLayout.LayoutParams.MATCH_PARENT, 1f));
            showDetailPlaceholder();
        } else {
            detailPane = null;
            rootView.addView(listPane, new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.MATCH_PARENT));
        }
    }

    private int resolveListPaneWidthDp() {
        HarpyLayout layout = HarpyLayout.active(activity);
        return layout != null && layout.isBookPosture() ? 280 : 320;
    }

    private void buildContent() {
        if (listPane == null) return;
        topActions.clearContainers();
        listPane.removeAllViews();

        View topSpacer = new View(activity);
        listPane.addView(topSpacer, new LinearLayout.LayoutParams(-1, topInsetPx));

        LinearLayout headerWrap = new LinearLayout(activity);
        headerWrap.setOrientation(LinearLayout.VERTICAL);
        headerWrap.setPadding(dp(16), 0, dp(16), 0);
        headerWrap.addView(buildHeader(), topMarginParams(8));
        headerWrap.addView(buildFilterCapsules(), topMarginParams(12));
        securityBanner = buildSecurityBanner();
        headerWrap.addView(securityBanner, topMarginParams(10));
        listPane.addView(headerWrap, new LinearLayout.LayoutParams(-1, -2));

        FrameLayout body = new FrameLayout(activity);

        listView = new ListView(activity);
        listView.setDivider(null);
        listView.setDividerHeight(0);
        listView.setCacheColorHint(Color.TRANSPARENT);
        listView.setSelector(android.R.color.transparent);
        listView.setClipToPadding(false);
        listView.setPadding(dp(16), dp(12), dp(16), dp(24));
        adapter = new ConversationAdapter();
        listView.setAdapter(adapter);
        body.addView(listView, new FrameLayout.LayoutParams(-1, -1));

        loadingColumn = new LinearLayout(activity);
        loadingColumn.setOrientation(LinearLayout.VERTICAL);
        loadingColumn.setPadding(dp(16), dp(12), dp(16), dp(24));
        for (int i = 0; i < PLACEHOLDER_COUNT; i++) {
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
            if (i > 0) lp.topMargin = dp(12);
            loadingColumn.addView(Shimmer.userPlaceholder(activity, theme), lp);
        }
        body.addView(loadingColumn, new FrameLayout.LayoutParams(-1, -1));

        emptyBox = buildEmptyBox();
        body.addView(emptyBox, new FrameLayout.LayoutParams(-1, -1));

        errorBox = buildErrorBox();
        body.addView(errorBox, new FrameLayout.LayoutParams(-1, -1));

        pullRefresh = new HarpyPullToRefreshLayout(activity, theme);
        pullRefresh.setTopOffsetPx(0);
        pullRefresh.setScrollTarget(listView);
        pullRefresh.setOnRefreshListener(new HarpyPullToRefreshLayout.OnRefreshListener() {
            @Override
            public void onRefresh() {
                triggerRefresh();
            }
        });
        pullRefresh.addView(body, new FrameLayout.LayoutParams(-1, -1));
        listPane.addView(pullRefresh, new LinearLayout.LayoutParams(-1, 0, 1f));
        restyleCapsules();
    }

    private void showDetailPlaceholder() {
        if (detailPane == null) return;
        detailPane.removeAllViews();
        TextView placeholder = new TextView(activity);
        placeholder.setText(HarpyI18n.t("messages.select_conversation",
                "select a conversation"));
        placeholder.setTextSize(16 + theme.fontDelta);
        placeholder.setTypeface(Fonts.comfortaaLight(activity));
        placeholder.setTextColor(theme.subtext);
        placeholder.setGravity(Gravity.CENTER);
        placeholder.setPadding(dp(24), dp(24), dp(24), dp(24));
        detailPane.addView(placeholder, new FrameLayout.LayoutParams(-1, -1));
    }

    private void destroyDetailChat() {
        if (detailChatPage != null) {
            try {
                detailChatPage.onHide();
                detailChatPage.onDestroy();
            } catch (Throwable ignored) {
            }
            detailChatPage = null;
        }
        if (detailPane != null) detailPane.removeAllViews();
    }

    private void openConversationInDetail(final MessagesModel.Conversation conv) {
        if (detailPane == null || host == null || host.chatHost() == null || conv == null) {
            return;
        }
        destroyDetailChat();
        activeConversation = conv;
        ChatPage page = new ChatPage(activity, host.chatHost(), theme, topInsetPx, conv);
        page.setInlineBackHandler(new Runnable() {
            @Override
            public void run() {
                closeDetailPane();
            }
        });
        detailChatPage = page;
        detailPane.addView(page.onCreateView(), new FrameLayout.LayoutParams(-1, -1));
        page.onShow();
        if (adapter != null) adapter.notifyDataSetChanged();
    }

    private void closeDetailPane() {
        destroyDetailChat();
        activeConversation = null;
        showDetailPlaceholder();
        if (adapter != null) adapter.notifyDataSetChanged();
    }

    MessagesModel.Conversation getActiveConversation() {
        return activeConversation;
    }

    void restoreActiveConversation(MessagesModel.Conversation conv) {
        if (conv == null) return;
        activeConversation = conv;
        if (rootView == null) return;
        boolean twoPaneNow = host != null && host.isTwoPaneEnabled();
        if (twoPaneNow && !twoPaneLayout) {
            destroyDetailChat();
            setupPanes();
            buildContent();
            applyState();
        }
        if (twoPaneNow && detailPane != null && host != null && host.chatHost() != null) {
            openConversationInDetail(conv);
        } else if (adapter != null) {
            adapter.notifyDataSetChanged();
        }
    }

    private void handleConversationOpen(final MessagesModel.Conversation conv) {
        if (conv == null) return;
        if (detailPane != null && host != null && host.isTwoPaneEnabled()
                && host.chatHost() != null) {
            openConversationInDetail(conv);
        } else if (host != null) {
            host.onOpenConversation(conv);
        }
    }

    @Override
    public void onWindowSizeChanged(HarpyLayout layout) {
        if (rootView == null) return;
        boolean twoPaneNow = host != null && host.isTwoPaneEnabled();
        if (twoPaneNow == twoPaneLayout) {
            int nextWidthDp = twoPaneNow ? resolveListPaneWidthDp() : listPaneWidthDp;
            if (twoPaneNow && nextWidthDp != listPaneWidthDp) {
                MessagesModel.Conversation conv = activeConversation;
                destroyDetailChat();
                setupPanes();
                buildContent();
                applyState();
                if (conv != null) restoreActiveConversation(conv);
            } else if (detailChatPage != null) {
                detailChatPage.onWindowSizeChanged(layout);
            }
            return;
        }
        if (!twoPaneNow && detailChatPage != null) {
            final MessagesModel.Conversation conv = activeConversation;
            destroyDetailChat();
            activeConversation = null;
            setupPanes();
            buildContent();
            applyState();
            if (conv != null && host != null) {
                host.onOpenConversation(conv);
            }
            return;
        }
        destroyDetailChat();
        setupPanes();
        buildContent();
        applyState();
        if (twoPaneLayout && activeConversation != null && host != null
                && host.chatHost() != null) {
            openConversationInDetail(activeConversation);
        }
    }

    private void triggerRefresh() {
        if (allConversations.isEmpty()) {
            startSkeletonCycle();
        } else {
            if (pullRefresh != null) pullRefresh.setRefreshing(true);
            applyState();
        }
        HarpyBackend.get().dm().triggerSync();
        HarpyBackend.get().dm().refresh(activity);
        refreshSecurityBanner();
    }

    private LinearLayout buildSecurityBanner() {
        LinearLayout banner = new LinearLayout(activity);
        banner.setOrientation(LinearLayout.HORIZONTAL);
        banner.setGravity(Gravity.CENTER_VERTICAL);
        banner.setPadding(dp(12), dp(10), dp(12), dp(10));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(HarpyTheme.withAlpha(0xFFF39C12, 0x1F));
        bg.setCornerRadius(dp(12));
        bg.setStroke(Math.max(1, dp(1)), HarpyTheme.withAlpha(0xFFF39C12, 0x66));
        banner.setBackground(bg);
        banner.addView(HarpyIcons.create(activity, HarpyIcons.Icon.KEY, dp(16), 0xFFF39C12),
                new LinearLayout.LayoutParams(dp(16), dp(16)));
        securityBannerText = new TextView(activity);
        securityBannerText.setTextSize(12.5f + theme.fontDelta);
        securityBannerText.setTypeface(Fonts.comfortaa(activity, true));
        securityBannerText.setTextColor(theme.text);
        securityBannerText.setSingleLine(true);
        securityBannerText.setEllipsize(TextUtils.TruncateAt.END);
        LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(0, -2, 1f);
        tlp.leftMargin = dp(8);
        banner.addView(securityBannerText, tlp);
        banner.setVisibility(View.GONE);
        banner.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (host != null) host.openKeySecurity();
            }
        });
        return banner;
    }

    private void refreshSecurityBanner() {
        if (securityBanner == null || !HarpyBackend.isInstalled()) return;
        HarpyBackend.get().dm().fetchSecurityStatus(activity,
                new BackendTypes.Callback<MessagesModel.SecurityStatus>() {
                    @Override
                    public void onSuccess(MessagesModel.SecurityStatus status) {
                        if (destroyed || securityBanner == null || status == null) return;
                        // Show banner when chats are blocked on a missing key.
                        if (status.blockedConversationCount <= 0) {
                            securityBanner.setVisibility(View.GONE);
                            return;
                        }
                        if (securityBannerText != null) {
                            securityBannerText.setText(HarpyI18n.tf("xchat.banner_blocked",
                                    "%d chat(s) locked — tap to unlock key backup",
                                    status.blockedConversationCount));
                        }
                        securityBanner.setVisibility(View.VISIBLE);
                    }

                    @Override
                    public void onError(BackendTypes.Error error) {
                    }
                });
    }

    private View buildHeader() {
        LinearLayout header = new LinearLayout(activity);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);

        if (showBack) {
            ImageView back = HarpyIcons.create(activity,
                    HarpyIcons.Icon.BACK_CHEVRON, dp(20), theme.text);
            back.setPadding(dp(10), dp(10), dp(10), dp(10));
            back.setLayoutParams(new LinearLayout.LayoutParams(dp(40), dp(40)));
            back.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    host.onMessagesBack();
                }
            });
            header.addView(back);
        }

        TextView title = new TextView(activity);
        title.setText(HarpyI18n.t("messages.title", "messages"));
        title.setTextSize(20);
        title.setTypeface(Fonts.comfortaaLight(activity));
        title.setTextColor(theme.text);
        LinearLayout.LayoutParams tp = new LinearLayout.LayoutParams(0, -2, 1f);
        if (showBack) tp.leftMargin = dp(4);
        header.addView(title, tp);

        LinearLayout strip = topActions.createActionStrip();
        LinearLayout.LayoutParams stripParams = new LinearLayout.LayoutParams(-2, -2);
        stripParams.leftMargin = dp(8);
        header.addView(strip, stripParams);
        return header;
    }

    private View buildFilterCapsules() {
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);

        inboxTab = capsuleText(HarpyI18n.t("messages.inbox", "inbox"));
        inboxTab.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (showRequests || showArchived) {
                    showRequests = false;
                    showArchived = false;
                    restyleCapsules();
                    applyState();
                }
            }
        });
        row.addView(inboxTab, new LinearLayout.LayoutParams(0, -2, 1f));

        FrameLayout reqWrap = new FrameLayout(activity);
        requestsTab = capsuleText(HarpyI18n.t("messages.requests", "requests"));
        requestsTab.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (!showRequests || showArchived) {
                    showRequests = true;
                    showArchived = false;
                    restyleCapsules();
                    applyState();
                }
            }
        });
        reqWrap.addView(requestsTab, new FrameLayout.LayoutParams(-1, -2));

        requestsDot = new View(activity);
        GradientDrawable dotBg = new GradientDrawable();
        dotBg.setShape(GradientDrawable.OVAL);
        dotBg.setColor(theme.primary);
        requestsDot.setBackground(dotBg);
        FrameLayout.LayoutParams dpParams = new FrameLayout.LayoutParams(dp(10), dp(10));
        dpParams.gravity = Gravity.TOP | Gravity.START;
        dpParams.leftMargin = dp(8);
        dpParams.topMargin = dp(8);
        requestsDot.setVisibility(View.GONE);
        reqWrap.addView(requestsDot, dpParams);

        LinearLayout.LayoutParams rp = new LinearLayout.LayoutParams(0, -2, 1f);
        rp.leftMargin = dp(12);
        row.addView(reqWrap, rp);

        archivedTab = capsuleText(HarpyI18n.t("messages.archived", "archived"));
        archivedTab.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (!showArchived) {
                    showArchived = true;
                    showRequests = false;
                    restyleCapsules();
                    applyState();
                }
            }
        });
        LinearLayout.LayoutParams ap = new LinearLayout.LayoutParams(0, -2, 1f);
        ap.leftMargin = dp(12);
        row.addView(archivedTab, ap);
        return row;
    }

    private TextView capsuleText(String label) {
        TextView view = new TextView(activity);
        view.setText(label);
        view.setTextSize(15);
        view.setTypeface(Fonts.comfortaa(activity, false));
        view.setGravity(Gravity.CENTER);
        view.setPadding(dp(12), dp(12), dp(12), dp(12));
        return view;
    }

    private void refreshPreferenceSnapshots() {
        pinnedSnapshot = DmLocalPrefs.pinnedConversationIdsSnapshot(activity);
        mutedSnapshot = DmLocalPrefs.mutedConversationIdsSnapshot(activity);
        acceptedSnapshot = DmLocalPrefs.acceptedRequestIdsSnapshot(activity);
        blockedSnapshot = DmLocalPrefs.blockedRequestIdsSnapshot(activity);
    }

    private void restyleCapsules() {
        boolean inboxSelected = !showRequests && !showArchived;
        if (inboxTab != null) {
            GradientDrawable bg = new GradientDrawable();
            bg.setColor(inboxSelected ? theme.alternateCard : theme.card);
            bg.setCornerRadius(dp(12));
            inboxTab.setBackground(bg);
            inboxTab.setTextColor(inboxSelected ? theme.primary : theme.text);
        }
        if (requestsTab != null) {
            GradientDrawable bg = new GradientDrawable();
            bg.setColor(showRequests ? theme.alternateCard : theme.card);
            bg.setCornerRadius(dp(12));
            requestsTab.setBackground(bg);
            requestsTab.setTextColor(showRequests ? theme.primary : theme.text);
        }
        if (archivedTab != null) {
            GradientDrawable bg = new GradientDrawable();
            bg.setColor(showArchived ? theme.alternateCard : theme.card);
            bg.setCornerRadius(dp(12));
            archivedTab.setBackground(bg);
            archivedTab.setTextColor(showArchived ? theme.primary : theme.text);
        }
        if (requestsDot != null) {
            boolean unreadReq = false;
            for (MessagesModel.Conversation c : allConversations) {
                boolean effReq = c.isRequest
                        && !acceptedSnapshot.contains(c.conversationId);
                if (effReq && !blockedSnapshot.contains(c.conversationId)
                        && c.unread) {
                    unreadReq = true;
                    break;
                }
            }
            requestsDot.setVisibility(unreadReq ? View.VISIBLE : View.GONE);
        }
    }

    private LinearLayout buildEmptyBox() {
        LinearLayout box = new LinearLayout(activity);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setGravity(Gravity.CENTER);
        box.setPadding(dp(24), dp(24), dp(24), dp(24));

        emptyText = new TextView(activity);
        emptyText.setText(HarpyI18n.t("messages.no_messages", "no messages found"));
        emptyText.setTextSize(18);
        emptyText.setTypeface(Fonts.comfortaaLight(activity));
        emptyText.setTextColor(theme.subtext);
        emptyText.setGravity(Gravity.CENTER);
        box.addView(emptyText);
        return box;
    }

    private LinearLayout buildErrorBox() {
        LinearLayout box = new LinearLayout(activity);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setGravity(Gravity.CENTER);
        box.setPadding(dp(24), dp(24), dp(24), dp(24));

        errorText = new TextView(activity);
        errorText.setText(HarpyI18n.t("messages.load_failed", "couldn't load messages"));
        errorText.setTextSize(18);
        errorText.setTypeface(Fonts.comfortaaLight(activity));
        errorText.setTextColor(theme.error);
        errorText.setGravity(Gravity.CENTER);
        box.addView(errorText);

        errorDetailView = new TextView(activity);
        errorDetailView.setTextSize(11);
        errorDetailView.setTypeface(android.graphics.Typeface.MONOSPACE);
        errorDetailView.setTextColor(theme.subtext);
        errorDetailView.setGravity(Gravity.START);
        errorDetailView.setMaxLines(8);
        errorDetailView.setEllipsize(android.text.TextUtils.TruncateAt.END);
        errorDetailView.setTextIsSelectable(true);
        errorDetailView.setPadding(dp(12), dp(8), dp(12), dp(8));
        errorDetailBg = new GradientDrawable();
        errorDetailBg.setColor(theme.card);
        errorDetailBg.setCornerRadius(dp(10));
        errorDetailView.setBackground(errorDetailBg);
        LinearLayout.LayoutParams edp = new LinearLayout.LayoutParams(-1, -2);
        edp.topMargin = dp(10);
        box.addView(errorDetailView, edp);

        LinearLayout actions = new LinearLayout(activity);
        actions.setOrientation(LinearLayout.HORIZONTAL);
        actions.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams ap = new LinearLayout.LayoutParams(-2, -2);
        ap.topMargin = dp(16);

        TextView retryBtn = new TextView(activity);
        retryBtn.setText(HarpyI18n.t("common.retry", "retry"));
        retryBtn.setTextSize(15);
        retryBtn.setTypeface(Fonts.comfortaa(activity, false));
        retryBtn.setTextColor(theme.onPrimary);
        retryBtn.setGravity(Gravity.CENTER);
        retryBtn.setPadding(dp(20), dp(10), dp(20), dp(10));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(theme.accent);
        bg.setCornerRadius(dp(16));
        retryBtn.setBackground(bg);
        retryBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                loadErrorReason = null;
                startSkeletonCycle();
                HarpyBackend.get().dm().refresh(activity);
            }
        });
        actions.addView(retryBtn, new LinearLayout.LayoutParams(-2, -2));

        errorCopyBtn = new TextView(activity);
        errorCopyBtn.setText(HarpyI18n.t("action.copy_error", "copy error"));
        errorCopyBtn.setTextSize(13);
        errorCopyBtn.setTypeface(Fonts.comfortaa(activity, false));
        errorCopyBtn.setTextColor(theme.primary);
        errorCopyBtn.setGravity(Gravity.CENTER);
        errorCopyBtn.setPadding(dp(16), dp(10), dp(16), dp(10));
        errorCopyBg = new GradientDrawable();
        errorCopyBg.setColor(theme.card);
        errorCopyBg.setCornerRadius(dp(16));
        errorCopyBtn.setBackground(errorCopyBg);
        errorCopyBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String text = loadErrorReason != null && !loadErrorReason.trim().isEmpty()
                        ? "[MessagesPage] " + loadErrorReason.trim() : "";
                ErrorRetryView.copyErrorText(activity, theme, text);
            }
        });
        HarpyA11y.button(errorCopyBtn, HarpyI18n.t("action.copy_error", "copy error"));
        LinearLayout.LayoutParams cp = new LinearLayout.LayoutParams(-2, -2);
        cp.leftMargin = dp(10);
        actions.addView(errorCopyBtn, cp);

        box.addView(actions, ap);
        return box;
    }

    private void startSkeletonCycle() {
        handler.removeCallbacks(finishSkeletonTask);
        loading = true;
        applyState();
        if (!destroyed) {
            handler.postDelayed(finishSkeletonTask, SKELETON_DELAY_MS);
        }
    }

    private void applyState() {
        refreshPreferenceSnapshots();
        List<MessagesModel.Conversation> source = allConversations;
        if (showArchived) {
            List<MessagesModel.Conversation> archived = null;
            try {
                archived = HarpyBackend.get().dm().getArchivedConversations();
            } catch (Throwable ignored) {
            }
            source = archived != null ? archived
                    : Collections.<MessagesModel.Conversation>emptyList();
        }
        List<MessagesModel.Conversation> pinned = new ArrayList<>();
        List<MessagesModel.Conversation> normal = new ArrayList<>();
        for (MessagesModel.Conversation c : source) {
            if (c == null) continue;
            if (!showArchived && c.archived) continue;
            if (blockedSnapshot.contains(c.conversationId)) continue;
            if (!showArchived) {
                boolean effReq = c.isRequest
                        && !acceptedSnapshot.contains(c.conversationId);
                if (effReq != showRequests) continue;
            }
            if (pinnedSnapshot.contains(c.conversationId)) {
                pinned.add(c);
            } else {
                normal.add(c);
            }
        }
        List<MessagesModel.Conversation> filtered = new ArrayList<>(pinned.size() + normal.size());
        filtered.addAll(pinned);
        filtered.addAll(normal);
        if (adapter != null) adapter.setItems(filtered);
        restyleCapsules();
        boolean hasItems = !filtered.isEmpty();
        boolean showError = loadErrorReason != null && !hasItems && !loading && !showArchived;
        if (loadingColumn != null) {
            loadingColumn.setVisibility(!hasItems && loading ? View.VISIBLE : View.GONE);
        }
        if (errorBox != null) {
            errorBox.setVisibility(showError ? View.VISIBLE : View.GONE);
            String detail = loadErrorReason != null ? loadErrorReason.trim() : "";
            boolean hasDetail = !detail.isEmpty();
            if (errorDetailView != null) {
                errorDetailView.setText(hasDetail ? "[MessagesPage] " + detail : "");
                errorDetailView.setVisibility(hasDetail ? View.VISIBLE : View.GONE);
            }
            if (errorCopyBtn != null) {
                errorCopyBtn.setVisibility(hasDetail ? View.VISIBLE : View.GONE);
            }
        }
        if (emptyBox != null) {
            if (emptyText != null) {
                emptyText.setText(showArchived
                        ? HarpyI18n.t("messages.no_archived", "no archived conversations")
                        : showRequests
                            ? HarpyI18n.t("messages.no_requests", "no message requests")
                            : HarpyI18n.t("messages.no_messages", "no messages found"));
            }
            emptyBox.setVisibility(!hasItems && !loading && !showError ? View.VISIBLE : View.GONE);
        }
    }

    private View buildConversationCard(final MessagesModel.Conversation conv) {
        LinearLayout card = new LinearLayout(activity);
        card.setOrientation(LinearLayout.HORIZONTAL);
        card.setGravity(Gravity.CENTER_VERTICAL);
        card.setPadding(dp(16), dp(14), dp(16), dp(14));
        GradientDrawable bg = new GradientDrawable();
        boolean selected = twoPaneLayout && activeConversation != null
                && conv.conversationId != null
                && conv.conversationId.equals(activeConversation.conversationId);
        if (selected) {
            bg.setColor(theme.alternateCard);
            bg.setStroke(Math.max(1, dp(1)), theme.primary);
        } else {
            bg.setColor(theme.card);
        }
        bg.setCornerRadius(dp(12));
        card.setBackground(bg);

        FrameLayout avatarSlot = new FrameLayout(activity);
        int avatarSize = dp(44);
        GradientDrawable avatarBg = new GradientDrawable();
        avatarBg.setShape(GradientDrawable.OVAL);
        avatarBg.setColor(HarpyTheme.withAlpha(theme.accent, 0x33));
        avatarSlot.setBackground(avatarBg);

        if (conv.avatarUrl != null && !conv.avatarUrl.isEmpty()) {
            ImageView avatar = new ImageView(activity);
            avatar.setScaleType(ImageView.ScaleType.CENTER_CROP);
            avatar.setOutlineProvider(new ViewOutlineProvider() {
                @Override
                public void getOutline(View view, Outline outline) {
                    outline.setOval(0, 0, view.getWidth(), view.getHeight());
                }
            });
            avatar.setClipToOutline(true);
            avatarSlot.addView(avatar, new FrameLayout.LayoutParams(avatarSize, avatarSize));
            ImageLoader.load(conv.avatarUrl, avatar);
        } else {
            TextView initial = new TextView(activity);
            String first = !conv.title.isEmpty()
                    ? conv.title.substring(0, 1).toUpperCase(Locale.ROOT) : "M";
            initial.setText(first);
            initial.setTextSize(18);
            initial.setTypeface(Fonts.comfortaa(activity, false));
            initial.setTextColor(theme.accent);
            initial.setGravity(Gravity.CENTER);
            avatarSlot.addView(initial, new FrameLayout.LayoutParams(avatarSize, avatarSize));
        }
        card.addView(avatarSlot, new LinearLayout.LayoutParams(avatarSize, avatarSize));

        LinearLayout texts = new LinearLayout(activity);
        texts.setOrientation(LinearLayout.VERTICAL);

        LinearLayout topRow = new LinearLayout(activity);
        topRow.setOrientation(LinearLayout.HORIZONTAL);
        topRow.setGravity(Gravity.CENTER_VERTICAL);

        TextView nameView = new TextView(activity);
        nameView.setText(conv.title.isEmpty() ? "@" + conv.handle : conv.title);
        nameView.setTextSize(16 + theme.fontDelta);
        nameView.setTypeface(Fonts.comfortaa(activity, conv.unread));
        nameView.setTextColor(theme.text);
        nameView.setSingleLine(true);
        nameView.setEllipsize(TextUtils.TruncateAt.END);
        topRow.addView(nameView, new LinearLayout.LayoutParams(0, -2, 1f));

        if (pinnedSnapshot.contains(conv.conversationId)) {
            ImageView pinIcon = HarpyIcons.create(activity, HarpyIcons.Icon.PIN,
                    dp(13), theme.primary);
            LinearLayout.LayoutParams pip = new LinearLayout.LayoutParams(dp(13), dp(13));
            pip.leftMargin = dp(6);
            topRow.addView(pinIcon, pip);
        }
        if (mutedSnapshot.contains(conv.conversationId)) {
            ImageView muteIcon = HarpyIcons.create(activity, HarpyIcons.Icon.VOLUME_OFF,
                    dp(13), theme.subtext);
            LinearLayout.LayoutParams mip = new LinearLayout.LayoutParams(dp(13), dp(13));
            mip.leftMargin = dp(6);
            topRow.addView(muteIcon, mip);
        }

        String when = formatTime(conv.lastTimestampMs);
        if (!when.isEmpty()) {
            TextView timeView = new TextView(activity);
            timeView.setText(when);
            timeView.setTextSize(12);
            timeView.setTypeface(Fonts.openSans(activity, false));
            timeView.setTextColor(theme.subtext);
            LinearLayout.LayoutParams tp = new LinearLayout.LayoutParams(-2, -2);
            tp.leftMargin = dp(8);
            topRow.addView(timeView, tp);
        }
        texts.addView(topRow);

        LinearLayout bottomRow = new LinearLayout(activity);
        bottomRow.setOrientation(LinearLayout.HORIZONTAL);
        bottomRow.setGravity(Gravity.CENTER_VERTICAL);
        TextView preview = new TextView(activity);
        preview.setText(conv.lastMessage);
        preview.setTextSize(14 + theme.fontDelta);
        preview.setTypeface(Fonts.openSans(activity, conv.unread));
        preview.setTextColor(conv.unread ? theme.text : theme.subtext);
        preview.setSingleLine(true);
        preview.setEllipsize(TextUtils.TruncateAt.END);
        bottomRow.addView(preview, new LinearLayout.LayoutParams(0, -2, 1f));

        if (conv.unread) {
            View dot = new View(activity);
            GradientDrawable dotBg = new GradientDrawable();
            dotBg.setShape(GradientDrawable.OVAL);
            dotBg.setColor(theme.primary);
            dot.setBackground(dotBg);
            LinearLayout.LayoutParams dpParams = new LinearLayout.LayoutParams(dp(10), dp(10));
            dpParams.leftMargin = dp(8);
            bottomRow.addView(dot, dpParams);
        }

        LinearLayout.LayoutParams bp = new LinearLayout.LayoutParams(-1, -2);
        bp.topMargin = dp(4);
        texts.addView(bottomRow, bp);

        boolean effRequest = conv.isRequest
                && !acceptedSnapshot.contains(conv.conversationId);
        if (effRequest) {
            LinearLayout reqRow = new LinearLayout(activity);
            reqRow.setOrientation(LinearLayout.HORIZONTAL);
            LinearLayout.LayoutParams rrp = new LinearLayout.LayoutParams(-1, -2);
            rrp.topMargin = dp(8);

            TextView acceptBtn = new TextView(activity);
            acceptBtn.setText(HarpyI18n.t("dm.accept", "accept"));
            acceptBtn.setTextSize(12);
            acceptBtn.setTypeface(Fonts.openSans(activity, true));
            acceptBtn.setTextColor(theme.onPrimary);
            acceptBtn.setPadding(dp(12), dp(5), dp(12), dp(5));
            GradientDrawable aBg = new GradientDrawable();
            aBg.setColor(theme.primary);
            aBg.setCornerRadius(dp(10));
            acceptBtn.setBackground(aBg);
            acceptBtn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    DmLocalPrefs.markRequestAccepted(activity, conv.conversationId);
                    HarpyToast.show(activity, theme,
                            HarpyI18n.t("dm.request_accepted", "request accepted"), false);
                    applyState();
                }
            });
            reqRow.addView(acceptBtn);

            TextView blockBtn = new TextView(activity);
            blockBtn.setText(HarpyI18n.t("dm.block", "block"));
            blockBtn.setTextSize(12);
            blockBtn.setTypeface(Fonts.openSans(activity, false));
            blockBtn.setTextColor(theme.error);
            blockBtn.setPadding(dp(12), dp(5), dp(12), dp(5));
            GradientDrawable bBg = new GradientDrawable();
            bBg.setColor(HarpyTheme.withAlpha(theme.error, 0x1A));
            bBg.setCornerRadius(dp(10));
            blockBtn.setBackground(bBg);
            LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(-2, -2);
            blp.leftMargin = dp(8);
            blockBtn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    blockConversationRequest(conv);
                }
            });
            reqRow.addView(blockBtn, blp);
            texts.addView(reqRow, rrp);
        }

        LinearLayout.LayoutParams textsParams = new LinearLayout.LayoutParams(0, -2, 1f);
        textsParams.leftMargin = dp(12);
        card.addView(texts, textsParams);

        card.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (conv.conversationId != null && !conv.conversationId.isEmpty()) {
                    HarpyBackend.get().dm().markRead(conv.conversationId);
                } else {
                    conv.unread = false;
                }
                handleConversationOpen(conv);
            }
        });
        card.setOnLongClickListener(new View.OnLongClickListener() {
            @Override
            public boolean onLongClick(View v) {
                showConversationActionsDialog(conv);
                return true;
            }
        });
        return card;
    }

    private void blockConversationRequest(final MessagesModel.Conversation conv) {
        if (conv == null || conv.conversationId == null) return;
        HarpyBackend.get().dm().blockMessageRequest(conv.conversationId, null);
        if (conv.peerUserId != null && !conv.peerUserId.isEmpty()) {
            HarpyBackend.get().users().setBlocking(conv.peerUserId, true, null);
        }
        DmLocalPrefs.markRequestBlocked(activity, conv.conversationId);
        HarpyToast.show(activity, theme,
                HarpyI18n.t("dm.request_blocked", "blocked & removed"), false);
        applyState();
    }

    private void showConversationActionsDialog(final MessagesModel.Conversation conv) {
        if (conv == null || conv.conversationId == null) return;
        LinearLayout list = new LinearLayout(activity);
        list.setOrientation(LinearLayout.VERTICAL);
        final HarpyDialog[] holder = new HarpyDialog[1];
        final boolean isPinned = DmLocalPrefs.isConversationPinned(activity, conv.conversationId);
        final boolean isMuted = DmLocalPrefs.isConversationMuted(activity, conv.conversationId);

        list.addView(dmMenuRow(
                isPinned ? HarpyI18n.t("dm.unpin_conv", "unpin conversation")
                        : HarpyI18n.t("dm.pin_conv", "pin conversation"),
                theme.text,
                new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        if (holder[0] != null) holder[0].dismiss();
                        boolean nextPinned = DmLocalPrefs.toggleConversationPinned(
                                activity, conv.conversationId);
                        HarpyBackend.get().dm().setConversationPinned(
                                conv.conversationId, nextPinned, null);
                        applyState();
                    }
                }));
        list.addView(dmMenuRow(
                isMuted ? HarpyI18n.t("dm.unmute_conv", "unmute conversation")
                        : HarpyI18n.t("dm.mute_conv", "mute conversation"),
                theme.text,
                new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        if (holder[0] != null) holder[0].dismiss();
                        boolean next = DmLocalPrefs.toggleConversationMuted(activity, conv.conversationId);
                        HarpyBackend.get().dm().setConversationMuted(conv.conversationId, next, null);
                        applyState();
                    }
                }));
        if (conv.isRequest && !DmLocalPrefs.isRequestAccepted(activity, conv.conversationId)) {
            list.addView(dmMenuRow(
                    HarpyI18n.t("dm.accept", "accept"),
                    theme.primary,
                    new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            if (holder[0] != null) holder[0].dismiss();
                            DmLocalPrefs.markRequestAccepted(activity, conv.conversationId);
                            HarpyBackend.get().dm().acceptMessageRequest(conv.conversationId, null);
                            applyState();
                        }
                    }));
            list.addView(dmMenuRow(
                    HarpyI18n.t("common.delete", "delete"),
                    theme.error,
                    new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            if (holder[0] != null) holder[0].dismiss();
                            DmLocalPrefs.markRequestBlocked(activity, conv.conversationId);
                            HarpyBackend.get().dm().deleteMessageRequest(conv.conversationId, null);
                            applyState();
                        }
                    }));
            list.addView(dmMenuRow(
                    HarpyI18n.t("dm.block", "block"),
                    theme.error,
                    new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            if (holder[0] != null) holder[0].dismiss();
                            blockConversationRequest(conv);
                        }
                    }));
        }
        list.addView(dmMenuRow(
                HarpyI18n.t("dm.report", "report conversation"),
                theme.error,
                new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        if (holder[0] != null) holder[0].dismiss();
                        NavIntents.openLink(activity,
                                "https://x.com/i/safety/report_story?source=dm&conversation_id="
                                        + conv.conversationId);
                    }
                }));

        holder[0] = new HarpyDialog.Builder(activity, theme)
                .title(conv.title.isEmpty() ? "@" + conv.handle : conv.title)
                .view(list)
                .negativeButton(HarpyI18n.t("common.close", "close"), null)
                .show();
    }

    private TextView dmMenuRow(String label, int color, View.OnClickListener click) {
        TextView tv = new TextView(activity);
        tv.setText(label);
        tv.setTextSize(15);
        tv.setTypeface(Fonts.openSans(activity, false));
        tv.setTextColor(color);
        tv.setPadding(dp(8), dp(12), dp(8), dp(12));
        tv.setOnClickListener(click);
        return tv;
    }

    private final class ConversationAdapter extends BaseAdapter {
        private final List<MessagesModel.Conversation> items = new ArrayList<>();

        void setItems(List<MessagesModel.Conversation> next) {
            items.clear();
            if (next != null) items.addAll(next);
            notifyDataSetChanged();
        }

        @Override
        public int getCount() {
            return items.size();
        }

        @Override
        public MessagesModel.Conversation getItem(int position) {
            return items.get(position);
        }

        @Override
        public long getItemId(int position) {
            MessagesModel.Conversation c = items.get(position);
            if (c.conversationId != null && !c.conversationId.isEmpty()) {
                return c.conversationId.hashCode() & 0xFFFFFFFFL;
            }
            return position;
        }

        @Override
        public boolean hasStableIds() {
            return true;
        }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            FrameLayout wrapper = new FrameLayout(activity);
            wrapper.setPadding(0, 0, 0, dp(12));
            wrapper.addView(buildConversationCard(items.get(position)),
                    new FrameLayout.LayoutParams(-1, -2));
            return wrapper;
        }
    }

    private static String formatTime(long millis) {
        if (millis <= 0) return "";
        long diff = System.currentTimeMillis() - millis;
        if (diff < 60_000) return HarpyI18n.t("messages.now", "now");
        if (diff < 3_600_000) return (diff / 60_000) + "m";
        if (diff < 86_400_000) return (diff / 3_600_000) + "h";
        if (diff < 7 * 86_400_000L) return (diff / 86_400_000L) + "d";
        return new SimpleDateFormat("MMM d", Locale.US).format(new Date(millis));
    }

    @Override
    public void onHide() {
        if (detailChatPage != null) detailChatPage.onHide();
    }

    @Override
    public void onThemeChanged(HarpyTheme newTheme) {
        theme = newTheme;
        topActions.setTheme(newTheme);
        if (rootView == null) return;
        if (detailChatPage != null) detailChatPage.onThemeChanged(newTheme);
        if (detailPane != null && detailChatPage == null) showDetailPlaceholder();
        buildContent();
        applyState();
    }

    @Override
    public boolean onBackPressed() {
        if (detailChatPage != null) {
            closeDetailPane();
            return true;
        }
        if (!showBack) return false;
        host.onMessagesBack();
        return true;
    }

    @Override
    public void onDestroy() {
        destroyed = true;
        destroyDetailChat();
        HarpyBackend.get().dm().removeConversationsListener(storeListener);
        handler.removeCallbacks(finishSkeletonTask);
    }

    private void showNewConversationDialog() {
        if (!HarpyBackend.isReady()) {
            HarpyToast.show(activity, theme,
                    HarpyI18n.t("chat.dm_not_ready", "messages backend is not ready yet"),
                    true);
            return;
        }
        LinearLayout box = new LinearLayout(activity);
        box.setOrientation(LinearLayout.VERTICAL);

        TextView groupRow = new TextView(activity);
        groupRow.setText("+ " + HarpyI18n.t("dm.create_group", "create group chat"));
        groupRow.setTextSize(13);
        groupRow.setTypeface(Fonts.openSans(activity, true));
        groupRow.setTextColor(theme.primary);
        groupRow.setPadding(dp(6), dp(4), dp(6), dp(10));
        final HarpyDialog[] newDmHolder = new HarpyDialog[1];
        groupRow.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (newDmHolder[0] != null) newDmHolder[0].dismiss();
                showCreateGroupDialog();
            }
        });
        box.addView(groupRow);

        TextView inviteRow = new TextView(activity);
        inviteRow.setText("+ " + HarpyI18n.t("dm.join_invite_link", "join via invite link"));
        inviteRow.setTextSize(13);
        inviteRow.setTypeface(Fonts.openSans(activity, true));
        inviteRow.setTextColor(theme.accent);
        inviteRow.setPadding(dp(6), dp(2), dp(6), dp(10));
        inviteRow.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (newDmHolder[0] != null) newDmHolder[0].dismiss();
                showJoinInviteDialog(activity, theme, "", new JoinInviteCallback() {
                    @Override
                    public void onJoined(MessagesModel.Conversation conv) {
                        if (!destroyed && conv != null) {
                            handleConversationOpen(conv);
                        }
                    }
                });
            }
        });
        box.addView(inviteRow);

        TextView callLinkRow = new TextView(activity);
        callLinkRow.setText("+ " + HarpyI18n.t("chat.join_call_link", "join call link"));
        callLinkRow.setTextSize(13);
        callLinkRow.setTypeface(Fonts.openSans(activity, true));
        callLinkRow.setTextColor(theme.secondary);
        callLinkRow.setPadding(dp(6), dp(2), dp(6), dp(10));
        callLinkRow.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (newDmHolder[0] != null) newDmHolder[0].dismiss();
                showJoinCallLinkDialog();
            }
        });
        box.addView(callLinkRow);

        final android.widget.EditText searchBox = new android.widget.EditText(activity);
        searchBox.setHint(HarpyI18n.t("messages.new_dm_hint", "search people by @handle or name"));
        searchBox.setTextSize(15);
        searchBox.setTypeface(Fonts.openSans(activity, false));
        searchBox.setSingleLine(true);
        LinearLayout searchWrap = HarpyInputs.wrapClearable(activity, searchBox, theme, null);
        box.addView(searchWrap, new LinearLayout.LayoutParams(-1, -2));

        final LinearLayout resultsList = new LinearLayout(activity);
        resultsList.setOrientation(LinearLayout.VERTICAL);
        android.widget.ScrollView scroller = new android.widget.ScrollView(activity);
        scroller.addView(resultsList, new android.widget.ScrollView.LayoutParams(-1, -2));
        LinearLayout.LayoutParams sp = new LinearLayout.LayoutParams(-1, dp(240));
        sp.topMargin = dp(10);
        box.addView(scroller, sp);

        final HarpyDialog dialog = new HarpyDialog.Builder(activity, theme)
                .tag("f4t_new_dm_dialog")
                .title(HarpyI18n.t("messages.new_dm_title", "new message"))
                .view(box)
                .negativeButton(HarpyI18n.t("common.cancel", "cancel"), null)
                .show();
        newDmHolder[0] = dialog;

        final Runnable[] pendingSearch = new Runnable[1];
        // Invalidate callbacks on each keystroke.
        final int[] searchGeneration = new int[1];
        searchBox.addTextChangedListener(new android.text.TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(android.text.Editable s) {
                searchGeneration[0]++;
                final int generation = searchGeneration[0];
                if (pendingSearch[0] != null) handler.removeCallbacks(pendingSearch[0]);
                final String q = s != null ? s.toString().trim() : "";
                if (q.length() < 2) {
                    resultsList.removeAllViews();
                    return;
                }
                pendingSearch[0] = new Runnable() {
                    @Override
                    public void run() {
                        if (generation != searchGeneration[0]) return;
                        HarpyBackend.get().search().searchUsers(q, null, new BackendTypes.Callback<BackendTypes.PageResult<UserModel>>() {
                    @Override
                    public void onSuccess(final BackendTypes.PageResult<UserModel> result) {
                        final java.util.List<UserModel> users = result.items;

                                activity.runOnUiThread(new Runnable() {
                                    @Override
                                    public void run() {
                                        if (destroyed || !dialog.isShowing()) return;
                                        if (generation != searchGeneration[0]) return;
                                        resultsList.removeAllViews();
                                        if (users == null || users.isEmpty()) return;
                                        for (int i = 0; i < users.size() && i < 10; i++) {
                                            final UserModel u = users.get(i);
                                            if (u == null || u.id == null || u.id.isEmpty()) continue;
                                            resultsList.addView(buildNewDmUserRow(u, dialog));
                                        }
                                    }
                                });
                            
                    }

                    @Override
                    public void onError(BackendTypes.Error err) {
                        activity.runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                if (destroyed || !dialog.isShowing()) return;
                                if (generation != searchGeneration[0]) return;
                                resultsList.removeAllViews();
                                TextView errorRow = new TextView(activity);
                                errorRow.setText(HarpyI18n.t("messages.search_failed",
                                        "people search failed — try again"));
                                errorRow.setTextSize(14);
                                errorRow.setTypeface(Fonts.openSans(activity, false));
                                errorRow.setTextColor(theme.error);
                                errorRow.setPadding(dp(8), dp(12), dp(8), dp(12));
                                resultsList.addView(errorRow);
                            }
                        });

                    }
                });
                    }
                };
                handler.postDelayed(pendingSearch[0], 350L);
            }
        });
    }

    interface JoinInviteCallback {
        void onJoined(MessagesModel.Conversation conversation);
    }

    static final class InviteLinkTarget {
        final boolean isGroup;
        final String inviteId;
        final String conversationId;
        final String token;

        private InviteLinkTarget(boolean isGroup, String inviteId,
                                 String conversationId, String token) {
            this.isGroup = isGroup;
            this.inviteId = inviteId != null ? inviteId : "";
            this.conversationId = conversationId != null ? conversationId : "";
            this.token = token != null ? token : "";
        }
    }

    /** Parses XChat 1:1 (/i/chat/invite/<id>) and group invite URLs/tokens. */
    static InviteLinkTarget parseInviteLink(String raw) {
        if (raw == null) return null;
        String trimmed = raw.trim();
        if (trimmed.isEmpty()) return null;
        if (trimmed.startsWith("http://") || trimmed.startsWith("https://")
                || trimmed.startsWith("x://") || trimmed.startsWith("twitter://")) {
            android.net.Uri uri;
            try {
                uri = android.net.Uri.parse(trimmed);
            } catch (Throwable ignored) {
                return null;
            }
            java.util.List<String> segs = uri.getPathSegments();
            String qConv = uri.getQueryParameter("conversation_id");
            if (qConv == null || qConv.isEmpty()) qConv = uri.getQueryParameter("conv_id");
            String qTok = uri.getQueryParameter("token");
            if (qTok == null || qTok.isEmpty()) qTok = uri.getQueryParameter("invite_token");
            if (qConv != null && !qConv.isEmpty() && qTok != null && !qTok.isEmpty()) {
                return new InviteLinkTarget(true, "", qConv.trim(), qTok.trim());
            }
            if (segs != null) {
                // /i/chat/group-invite/<convId>/<token>
                if (segs.size() >= 5
                        && "chat".equalsIgnoreCase(segs.get(1))
                        && "group-invite".equalsIgnoreCase(segs.get(2))) {
                    return new InviteLinkTarget(true, "", segs.get(3), segs.get(4));
                }
                // /i/chat/invite/<inviteId>
                if (segs.size() >= 4
                        && "chat".equalsIgnoreCase(segs.get(1))
                        && "invite".equalsIgnoreCase(segs.get(2))) {
                    return new InviteLinkTarget(false, segs.get(3), "", "");
                }
                // /messages/group-invite/<convId>/<token>
                if (segs.size() >= 4
                        && "messages".equalsIgnoreCase(segs.get(0))
                        && "group-invite".equalsIgnoreCase(segs.get(1))) {
                    return new InviteLinkTarget(true, "", segs.get(2), segs.get(3));
                }
            }
            return null;
        }
        if (trimmed.contains(":")) {
            int idx = trimmed.indexOf(':');
            String c = trimmed.substring(0, idx).trim();
            String t = trimmed.substring(idx + 1).trim();
            if (!c.isEmpty() && !t.isEmpty()) {
                return new InviteLinkTarget(true, "", c, t);
            }
        }
        return new InviteLinkTarget(false, trimmed, "", "");
    }

    /** Shows a dialog to enter and join a call link (call.x.com/... or raw slug). */
    private void showJoinCallLinkDialog() {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        LinearLayout box = new LinearLayout(activity);
        box.setOrientation(LinearLayout.VERTICAL);

        final android.widget.EditText input = new android.widget.EditText(activity);
        input.setHint(HarpyI18n.t("chat.join_call_link_hint",
                "paste call.x.com link or call code"));
        input.setTextSize(14);
        input.setTypeface(Fonts.openSans(activity, false));
        input.setTextColor(theme.text);
        input.setHintTextColor(theme.subtext);
        input.setSingleLine(true);
        box.addView(HarpyInputs.wrapClearable(activity, input, theme, null),
                new LinearLayout.LayoutParams(-1, -2));

        new HarpyDialog.Builder(activity, theme)
                .tag("f4t_join_call_link_dialog")
                .title(HarpyI18n.t("chat.join_call_link", "join call link"))
                .view(box)
                .negativeButton(HarpyI18n.t("common.cancel", "cancel"), null)
                .positiveButton(HarpyI18n.t("chat.join_call", "join"), false,
                        new View.OnClickListener() {
                            @Override
                            public void onClick(View v) {
                                String raw = input.getText() != null
                                        ? input.getText().toString().trim() : "";
                                String normalized = normalizeCallInput(raw);
                                if (normalized == null) {
                                    HarpyToast.show(activity, theme,
                                            HarpyI18n.t("chat.join_call_invalid",
                                                    "enter a valid call.x.com link"),
                                            true);
                                    return;
                                }
                                HarpyBackend.get().dm().joinCallLink(normalized,
                                        new BackendTypes.Callback<Boolean>() {
                                            @Override
                                            public void onSuccess(Boolean ok) {
                                                if (destroyed) return;
                                                HarpyToast.show(activity, theme,
                                                        HarpyI18n.t("chat.call_joining",
                                                                "joining call..."),
                                                        false);
                                            }

                                            @Override
                                            public void onError(BackendTypes.Error err) {
                                                if (destroyed) return;
                                                String msg = err != null && err.message != null
                                                        && "calling_navigator_unavailable".equals(err.message)
                                                        ? HarpyI18n.t("chat.call_unavailable",
                                                                "calling unavailable — open in X to place a call")
                                                        : HarpyI18n.t("chat.join_call_failed",
                                                                "unable to join call link");
                                                HarpyToast.show(activity, theme, msg, true);
                                            }
                                        });
                            }
                        })
                .show();
    }

    private static String normalizeCallInput(String raw) {
        if (raw == null) return null;
        String trimmed = raw.trim();
        if (trimmed.isEmpty()) return null;
        if (!trimmed.contains("/") && !trimmed.contains(".")) {
            trimmed = "https://call.x.com/" + trimmed;
        }
        return HarpyActivity.normalizeCallLinkUrl(trimmed);
    }

    /** Shows an in-app dialog to preview/accept a group or 1:1 XChat invite link. */
    static void showJoinInviteDialog(final Activity activity,
                                     final HarpyTheme theme,
                                     final String prefillUrl,
                                     final JoinInviteCallback cb) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        LinearLayout box = new LinearLayout(activity);
        box.setOrientation(LinearLayout.VERTICAL);

        final android.widget.EditText input = new android.widget.EditText(activity);
        input.setHint(HarpyI18n.t("dm.join_invite_hint",
                "paste invite link or code"));
        input.setTextSize(14);
        input.setTypeface(Fonts.openSans(activity, false));
        input.setTextColor(theme.text);
        input.setHintTextColor(theme.subtext);
        input.setSingleLine(true);
        if (prefillUrl != null && !prefillUrl.isEmpty()) {
            input.setText(prefillUrl);
        }
        box.addView(HarpyInputs.wrapClearable(activity, input, theme, null),
                new LinearLayout.LayoutParams(-1, -2));

        final TextView preview = new TextView(activity);
        preview.setTextSize(13);
        preview.setTypeface(Fonts.openSans(activity, false));
        preview.setTextColor(theme.subtext);
        LinearLayout.LayoutParams pp = new LinearLayout.LayoutParams(-1, -2);
        pp.topMargin = Math.round(8f * activity.getResources().getDisplayMetrics().density);
        box.addView(preview, pp);

        InviteLinkTarget initial = parseInviteLink(prefillUrl);
        if (initial != null && initial.isGroup) {
            preview.setText(HarpyI18n.t("common.loading", "loading..."));
            HarpyBackend.get().dm().fetchGroupInviteDetails(
                    initial.conversationId, initial.token,
                    new BackendTypes.Callback<BackendTypes.GroupInviteDetails>() {
                        @Override
                        public void onSuccess(final BackendTypes.GroupInviteDetails d) {
                            activity.runOnUiThread(new Runnable() {
                                @Override
                                public void run() {
                                    if (activity.isFinishing() || activity.isDestroyed()) return;
                                    StringBuilder sb = new StringBuilder();
                                    if (!d.groupName.isEmpty()) sb.append(d.groupName);
                                    if (d.memberCount > 0) {
                                        if (sb.length() > 0) sb.append(" · ");
                                        sb.append(HarpyI18n.tf("dm.invite_member_count",
                                                "%d members", d.memberCount));
                                    }
                                    if (!d.welcomeMessage.isEmpty()) {
                                        if (sb.length() > 0) sb.append('\n');
                                        sb.append(d.welcomeMessage);
                                    }
                                    preview.setText(sb.toString());
                                }
                            });
                        }

                        @Override
                        public void onError(BackendTypes.Error err) {
                            activity.runOnUiThread(new Runnable() {
                                @Override
                                public void run() {
                                    if (activity.isFinishing() || activity.isDestroyed()) return;
                                    preview.setText(HarpyI18n.t("dm.invite_preview_failed",
                                            "could not load invite preview"));
                                }
                            });
                        }
                    });
        }

        new HarpyDialog.Builder(activity, theme)
                .tag("f4t_join_invite_dialog")
                .title(HarpyI18n.t("dm.join_invite_link", "join via invite link"))
                .view(box)
                .negativeButton(HarpyI18n.t("common.cancel", "cancel"), null)
                .positiveButton(HarpyI18n.t("dm.join_invite_btn", "join"), false,
                        new View.OnClickListener() {
                            @Override
                            public void onClick(View v) {
                                String raw = input.getText() != null
                                        ? input.getText().toString().trim() : "";
                                final InviteLinkTarget target = parseInviteLink(raw);
                                if (target == null) {
                                    HarpyToast.show(activity, theme,
                                            HarpyI18n.t("dm.invite_invalid",
                                                    "invalid invite link"), true);
                                    return;
                                }
                                BackendTypes.Callback<BackendTypes.RedeemInviteResult> resCb =
                                        new BackendTypes.Callback<BackendTypes.RedeemInviteResult>() {
                                            @Override
                                            public void onSuccess(
                                                    final BackendTypes.RedeemInviteResult r) {
                                                activity.runOnUiThread(new Runnable() {
                                                    @Override
                                                    public void run() {
                                                        if (activity.isFinishing()
                                                                || activity.isDestroyed()) return;
                                                        HarpyToast.show(activity, theme,
                                                                HarpyI18n.t("dm.invite_joined",
                                                                        "joined conversation"),
                                                                false);
                                                        HarpyBackend.get().dm().refresh(activity);
                                                        if (cb != null && r != null
                                                                && !r.conversationId.isEmpty()) {
                                                            MessagesModel.Conversation conv =
                                                                    new MessagesModel.Conversation();
                                                            conv.conversationId = r.conversationId;
                                                            conv.isGroup = target.isGroup;
                                                            cb.onJoined(conv);
                                                        }
                                                    }
                                                });
                                            }

                                            @Override
                                            public void onError(BackendTypes.Error err) {
                                                activity.runOnUiThread(new Runnable() {
                                                    @Override
                                                    public void run() {
                                                        if (activity.isFinishing()
                                                                || activity.isDestroyed()) return;
                                                        HarpyToast.show(activity, theme,
                                                                HarpyI18n.t("dm.invite_join_failed",
                                                                        "failed to join via invite"),
                                                                true);
                                                    }
                                                });
                                            }
                                        };
                                if (target.isGroup) {
                                    HarpyBackend.get().dm().requestToJoinGroup(
                                            target.conversationId, target.token, resCb);
                                } else {
                                    HarpyBackend.get().dm().redeemInviteLink(
                                            target.inviteId, resCb);
                                }
                            }
                        })
                .show();
    }

    private void showCreateGroupDialog() {
        final java.util.LinkedHashMap<String, String> selected =
                new java.util.LinkedHashMap<String, String>();
        LinearLayout box = new LinearLayout(activity);
        box.setOrientation(LinearLayout.VERTICAL);

        final android.widget.EditText nameInput = new android.widget.EditText(activity);
        nameInput.setHint(HarpyI18n.t("dm.group_name_hint", "group name (optional)"));
        nameInput.setTextSize(14);
        nameInput.setTypeface(Fonts.openSans(activity, false));
        nameInput.setTextColor(theme.text);
        nameInput.setHintTextColor(theme.subtext);
        nameInput.setSingleLine(true);
        nameInput.setPadding(dp(10), dp(8), dp(10), dp(8));
        box.addView(nameInput, new LinearLayout.LayoutParams(-1, -2));

        final TextView selectedLabel = new TextView(activity);
        selectedLabel.setTextSize(12);
        selectedLabel.setTypeface(Fonts.comfortaa(activity, true));
        selectedLabel.setTextColor(theme.accent);
        selectedLabel.setPadding(dp(4), dp(8), dp(4), dp(4));
        selectedLabel.setText(String.format(java.util.Locale.US,
                HarpyI18n.t("dm.selected_count", "%d selected"), 0));
        box.addView(selectedLabel);

        final android.widget.EditText searchBox = new android.widget.EditText(activity);
        searchBox.setHint(HarpyI18n.t("dm.select_people_hint", "search @handle to add"));
        searchBox.setTextSize(14);
        searchBox.setTypeface(Fonts.openSans(activity, false));
        searchBox.setSingleLine(true);
        box.addView(HarpyInputs.wrapClearable(activity, searchBox, theme, null),
                new LinearLayout.LayoutParams(-1, -2));

        final LinearLayout resultsList = new LinearLayout(activity);
        resultsList.setOrientation(LinearLayout.VERTICAL);
        android.widget.ScrollView scroller = new android.widget.ScrollView(activity);
        scroller.addView(resultsList, new android.widget.ScrollView.LayoutParams(-1, -2));
        LinearLayout.LayoutParams sp = new LinearLayout.LayoutParams(-1, dp(220));
        sp.topMargin = dp(8);
        box.addView(scroller, sp);

        final HarpyDialog dialog = new HarpyDialog.Builder(activity, theme)
                .tag("f4t_create_group_dialog")
                .title(HarpyI18n.t("dm.create_group", "create group chat"))
                .view(box)
                .negativeButton(HarpyI18n.t("common.cancel", "cancel"), null)
                .positiveButton(HarpyI18n.t("dm.create_btn", "create"), false,
                        new View.OnClickListener() {
                            @Override
                            public void onClick(View v) {
                                if (selected.isEmpty()) return;
                                final String gName = nameInput.getText() != null
                                        ? nameInput.getText().toString().trim() : "";
                                java.util.List<String> ids =
                                        new java.util.ArrayList<String>(selected.keySet());
                                HarpyBackend.get().dm().createGroup(gName, ids,
                                        new BackendTypes.Callback<String>() {
                                            @Override
                                            public void onSuccess(final String convId) {
                                                activity.runOnUiThread(new Runnable() {
                                                    @Override
                                                    public void run() {
                                                        if (destroyed) return;
                                                        HarpyToast.show(activity, theme,
                                                                HarpyI18n.t("dm.group_created",
                                                                        "group created"), false);
                                                        HarpyBackend.get().dm().refresh(activity);
                                                        if (convId != null && !convId.isEmpty()) {
                                                            MessagesModel.Conversation conv =
                                                                    new MessagesModel.Conversation();
                                                            conv.conversationId = convId;
                                                            conv.title = gName;
                                                            conv.isGroup = true;
                                                            handleConversationOpen(conv);
                                                        }
                                                    }
                                                });
                                            }

                                            @Override
                                            public void onError(BackendTypes.Error err) {
                                                activity.runOnUiThread(new Runnable() {
                                                    @Override
                                                    public void run() {
                                                        if (destroyed) return;
                                                        HarpyToast.show(activity, theme,
                                                                HarpyI18n.t("dm.group_create_failed",
                                                                        "failed to create group"),
                                                                true);
                                                    }
                                                });
                                            }
                                        });
                            }
                        })
                .show();

        final Runnable[] pending = new Runnable[1];
        final int[] gen = new int[1];
        searchBox.addTextChangedListener(new android.text.TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(android.text.Editable s) {
                gen[0]++;
                final int myGen = gen[0];
                if (pending[0] != null) handler.removeCallbacks(pending[0]);
                final String q = s != null ? s.toString().trim() : "";
                if (q.length() < 2) {
                    resultsList.removeAllViews();
                    return;
                }
                pending[0] = new Runnable() {
                    @Override
                    public void run() {
                        if (myGen != gen[0]) return;
                        HarpyBackend.get().search().searchUsers(q, null,
                                new BackendTypes.Callback<BackendTypes.PageResult<UserModel>>() {
                                    @Override
                                    public void onSuccess(final BackendTypes.PageResult<UserModel> res) {
                                        activity.runOnUiThread(new Runnable() {
                                            @Override
                                            public void run() {
                                                if (destroyed || !dialog.isShowing()
                                                        || myGen != gen[0]) return;
                                                resultsList.removeAllViews();
                                                if (res == null || res.items == null) return;
                                                for (int i = 0; i < res.items.size() && i < 12; i++) {
                                                    final UserModel u = res.items.get(i);
                                                    if (u == null || u.id == null
                                                            || u.id.isEmpty()) continue;
                                                    final TextView row = new TextView(activity);
                                                    final boolean isSel = selected.containsKey(u.id);
                                                    String label = (!u.name.isEmpty()
                                                            ? u.name : u.screenName)
                                                            + " (@" + u.screenName + ")";
                                                    row.setText((isSel ? "[x] " : "[ ] ") + label);
                                                    row.setTextSize(14);
                                                    row.setTypeface(Fonts.openSans(activity, isSel));
                                                    row.setTextColor(isSel ? theme.accent : theme.text);
                                                    row.setPadding(dp(8), dp(10), dp(8), dp(10));
                                                    row.setBackground(HarpyButtons.transparentRipple(
                                                            activity, theme, 10));
                                                    row.setOnClickListener(new View.OnClickListener() {
                                                        @Override
                                                        public void onClick(View v) {
                                                            boolean nowSel;
                                                            if (selected.containsKey(u.id)) {
                                                                selected.remove(u.id);
                                                                nowSel = false;
                                                            } else {
                                                                selected.put(u.id, u.screenName);
                                                                nowSel = true;
                                                            }
                                                            String txt = (!u.name.isEmpty()
                                                                    ? u.name : u.screenName)
                                                                    + " (@" + u.screenName + ")";
                                                            row.setText((nowSel ? "[x] " : "[ ] ") + txt);
                                                            row.setTextColor(nowSel
                                                                    ? theme.accent : theme.text);
                                                            row.setTypeface(Fonts.openSans(
                                                                    activity, nowSel));
                                                            selectedLabel.setText(String.format(
                                                                    java.util.Locale.US,
                                                                    HarpyI18n.t("dm.selected_count",
                                                                            "%d selected"),
                                                                    selected.size()));
                                                        }
                                                    });
                                                    resultsList.addView(row);
                                                }
                                            }
                                        });
                                    }

                                    @Override
                                    public void onError(BackendTypes.Error err) {
                                    }
                                });
                    }
                };
                handler.postDelayed(pending[0], 300L);
            }
        });
    }

    private View buildNewDmUserRow(final UserModel user, final HarpyDialog dialog) {
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(8), dp(10), dp(8), dp(10));
        row.setBackground(HarpyButtons.transparentRipple(activity, theme, 12));

        ImageView avatar = new ImageView(activity);
        avatar.setScaleType(ImageView.ScaleType.CENTER_CROP);
        row.addView(avatar, new LinearLayout.LayoutParams(dp(36), dp(36)));
        if (user.avatarUrl != null && !user.avatarUrl.isEmpty()) {
            ImageLoader.load(user.avatarUrl, avatar);
        }

        LinearLayout texts = new LinearLayout(activity);
        texts.setOrientation(LinearLayout.VERTICAL);
        TextView name = new TextView(activity);
        name.setText(!user.name.isEmpty() ? user.name : user.screenName);
        name.setTextSize(15);
        name.setTypeface(Fonts.openSans(activity, true));
        name.setTextColor(theme.text);
        name.setSingleLine(true);
        texts.addView(name);

        if (!user.screenName.isEmpty()) {
            TextView handle = new TextView(activity);
            handle.setText("@" + user.screenName);
            handle.setTextSize(12);
            handle.setTypeface(Fonts.openSans(activity, false));
            handle.setTextColor(theme.subtext);
            handle.setSingleLine(true);
            texts.addView(handle);
        }
        LinearLayout.LayoutParams tp = new LinearLayout.LayoutParams(0, -2, 1f);
        tp.leftMargin = dp(10);
        row.addView(texts, tp);

        row.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialog.dismiss();
                String myId = HarpyBackend.get().dm().resolveUserId(activity);
                String convId = HarpyBackend.get().dm().canonicalOneToOneId(myId, user.id);
                if (convId.isEmpty()) {
                    HarpyToast.show(activity, theme,
                            HarpyI18n.t("chat.dm_not_ready", "messages backend is not ready yet"),
                            true);
                    return;
                }
                MessagesModel.Conversation seed = new MessagesModel.Conversation();
                seed.conversationId = convId;
                seed.peerUserId = user.id;
                seed.title = !user.name.isEmpty() ? user.name : user.screenName;
                seed.handle = user.screenName;
                seed.avatarUrl = user.avatarUrl;
                seed.lastTimestampMs = System.currentTimeMillis();
                MessagesModel.Conversation conv = HarpyBackend.get().dm().ensureConversation(seed);
                handleConversationOpen(conv);
            }
        });
        return row;
    }

    private LinearLayout.LayoutParams topMarginParams(int dpValue) {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, -2);
        params.topMargin = dp(dpValue);
        return params;
    }

    private int dp(float value) {
        return HarpySpacing.dp(activity, value);
    }
}
