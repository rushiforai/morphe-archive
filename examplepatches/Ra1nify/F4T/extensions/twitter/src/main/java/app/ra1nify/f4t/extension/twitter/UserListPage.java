package app.ra1nify.f4t.extension.twitter;

import android.app.Activity;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AbsListView;
import android.widget.BaseAdapter;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;
import app.ra1nify.f4t.extension.twitter.backend.HarpyBackend;
import app.ra1nify.f4t.extension.twitter.backend.BackendTypes;
import app.ra1nify.f4t.extension.twitter.backend.BackendServices;

/** Relationship user list page for following, followers, retweeters, and list members. */
final class UserListPage implements HarpyPage, LegacyUserCardView.Listener {

    interface Host {
        void onUserListBack();

        void openAuthor(TweetModel seed);

        void openUserFollowing(String screenName);

        void openUserFollowers(String screenName);
    }

    private static final long LOADING_DELAY_MS = 1200L;
    private static final int PLACEHOLDER_ROWS = 8;

    private final Activity activity;
    private final Host host;
    private HarpyTheme theme;
    private final int topInsetPx;
    private final String title;
    private String emptyText;
    private final String hostUrl;
    private final String streamType;
    private final boolean closeStyle;
    private final boolean relationMode;
    private final String relationScreenName;
    private BackendServices.ConnectionKind relationKind;
    private final List<RelationTab> relationTabs = new ArrayList<>();

    private View rootView;
    private LinearLayout stateContainer;
    private ScrollView stateScroll;
    private ListView listView;
    private UserListAdapter adapter;
    private ImageView backView;
    private TextView titleView;
    private HorizontalScrollView relationTabsScroll;
    private LinearLayout relationTabRow;
    private int relationLoadGeneration;
    private final List<UserModel> users = new ArrayList<>();
    private boolean loading = true;
    private boolean loadError;
    private String lastErrorDetail = "";
    private boolean destroyed;
    private boolean loadingMore;
    private String nextCursor = "";
    private String pagedKind = "";
    private String pagedId = "";
    private String headerTitleOverride = "";

    void setHeaderTitleOverride(String title) {
        this.headerTitleOverride = title != null ? title.trim() : "";
        if (titleView != null && !this.headerTitleOverride.isEmpty()) {
            titleView.setText(this.headerTitleOverride);
        }
    }

    private final Runnable swapRunnable = new Runnable() {
        @Override
        public void run() {
            if (destroyed) return;
            loading = false;
            renderState();
        }
    };

    UserListPage(Activity activity, Host host, HarpyTheme theme, int topInsetPx,
                 String title, String emptyText, String hostUrl) {
        this(activity, host, theme, topInsetPx, title, emptyText, hostUrl, null, false);
    }

    UserListPage(Activity activity, Host host, HarpyTheme theme, int topInsetPx,
                 String title, String emptyText, String hostUrl,
                 String streamType, boolean closeStyle) {
        this(activity, host, theme, topInsetPx, title, emptyText, hostUrl,
                streamType, closeStyle, false, null, null);
    }

    UserListPage(Activity activity, Host host, HarpyTheme theme, int topInsetPx,
                 String screenName, BackendServices.ConnectionKind initialKind) {
        this(activity, host, theme, topInsetPx,
                labelForKind(initialKind != null
                        ? initialKind : BackendServices.ConnectionKind.FOLLOWING),
                emptyTextForKind(initialKind != null
                        ? initialKind : BackendServices.ConnectionKind.FOLLOWING),
                null, null, false, true, cleanHandle(screenName),
                initialKind != null ? initialKind
                        : BackendServices.ConnectionKind.FOLLOWING);
    }

    private UserListPage(Activity activity, Host host, HarpyTheme theme, int topInsetPx,
                         String title, String emptyText, String hostUrl,
                         String streamType, boolean closeStyle,
                         boolean relationMode, String relationScreenName,
                         BackendServices.ConnectionKind initialKind) {
        this.activity = activity;
        this.host = host;
        this.theme = theme;
        this.topInsetPx = topInsetPx;
        this.title = title;
        this.emptyText = emptyText;
        this.hostUrl = hostUrl;
        this.streamType = streamType;
        this.closeStyle = closeStyle;
        this.relationMode = relationMode;
        this.relationScreenName = relationScreenName;
        this.relationKind = initialKind;
    }

    void setUsers(List<UserModel> next) {
        users.clear();
        if (next != null) users.addAll(next);
        if (!users.isEmpty()) {
            loading = false;
            if (rootView != null) rootView.removeCallbacks(swapRunnable);
        }
        renderState();
    }

    @Override
    public View onCreateView() {
        if (rootView != null) return rootView;
        destroyed = false;

        LinearLayout root = new LinearLayout(activity);
        root.setOrientation(LinearLayout.VERTICAL);

        View topSpacer = new View(activity);
        topSpacer.setLayoutParams(new LinearLayout.LayoutParams(-1, topInsetPx));
        root.addView(topSpacer);

        FrameLayout header = new FrameLayout(activity);
        header.setPadding(dp(16), 0, dp(16), dp(8));
        backView = HarpyIcons.create(activity,
                closeStyle ? HarpyIcons.Icon.CLOSE : HarpyIcons.Icon.BACK_CHEVRON,
                dp(20), theme.text);
        backView.setPadding(dp(10), dp(10), dp(10), dp(10));
        HarpyA11y.button(backView, closeStyle
                ? HarpyI18n.t("common.close", "close")
                : HarpyI18n.t("common.back", "back"));
        backView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                host.onUserListBack();
            }
        });
        header.addView(backView, new FrameLayout.LayoutParams(dp(40), dp(40),
                Gravity.CENTER_VERTICAL | Gravity.START));

        titleView = new TextView(activity);
        titleView.setText(!headerTitleOverride.isEmpty() ? headerTitleOverride : title);
        titleView.setTextSize(20 + theme.fontDelta);
        titleView.setTypeface(Fonts.comfortaaLight(activity));
        titleView.setTextColor(theme.text);
        titleView.setGravity(Gravity.CENTER);
        titleView.setSingleLine(true);
        titleView.setEllipsize(TextUtils.TruncateAt.END);
        FrameLayout.LayoutParams tp = new FrameLayout.LayoutParams(-2, -2, Gravity.CENTER);
        tp.leftMargin = dp(48);
        tp.rightMargin = dp(48);
        header.addView(titleView, tp);
        root.addView(header, new LinearLayout.LayoutParams(-1, -2));

        if (relationMode) {
            relationTabsScroll = new HorizontalScrollView(activity);
            relationTabsScroll.setHorizontalScrollBarEnabled(false);
            relationTabsScroll.setVisibility(View.GONE);
            relationTabRow = new LinearLayout(activity);
            relationTabRow.setOrientation(LinearLayout.HORIZONTAL);
            relationTabRow.setPadding(dp(16), 0, dp(16), dp(8));
            relationTabsScroll.addView(relationTabRow,
                    new HorizontalScrollView.LayoutParams(-2, -2));
            root.addView(relationTabsScroll, new LinearLayout.LayoutParams(-1, -2));
        }

        FrameLayout body = new FrameLayout(activity);
        listView = new ListView(activity);
        listView.setDivider(new ColorDrawable(Color.TRANSPARENT));
        listView.setDividerHeight(dp(16));
        listView.setSelector(new ColorDrawable(Color.TRANSPARENT));
        listView.setPadding(dp(16), dp(8), dp(16), dp(24));
        listView.setClipToPadding(false);
        adapter = new UserListAdapter();
        listView.setAdapter(adapter);
        listView.setOnScrollListener(new AbsListView.OnScrollListener() {
            @Override
            public void onScrollStateChanged(AbsListView view, int scrollState) {
            }

            @Override
            public void onScroll(AbsListView view, int firstVisibleItem,
                                 int visibleItemCount, int totalItemCount) {
                if (destroyed || loadingMore || nextCursor == null || nextCursor.isEmpty()) {
                    return;
                }
                if (totalItemCount > 0 && firstVisibleItem + visibleItemCount >= totalItemCount - 3) {
                    loadMore();
                }
            }
        });
        body.addView(listView, new FrameLayout.LayoutParams(-1, -1));

        stateScroll = new ScrollView(activity);
        stateContainer = new LinearLayout(activity);
        stateContainer.setOrientation(LinearLayout.VERTICAL);
        stateContainer.setPadding(dp(16), 0, dp(16), dp(24));
        stateScroll.addView(stateContainer, new ScrollView.LayoutParams(-1, -2));
        body.addView(stateScroll, new FrameLayout.LayoutParams(-1, -1));
        root.addView(body, new LinearLayout.LayoutParams(-1, 0, 1f));

        if (!users.isEmpty()) {
            loading = false;
        }
        renderState();

        rootView = root;
        if (relationMode) {
            seedDefaultRelationTabs();
            renderRelationTabs();
            fetchConnectionTabs();
            if (loading && users.isEmpty()) {
                loading = false;
                loadRelationList(relationKind, true);
            }
        } else if (loading && users.isEmpty()) {
            if (!fetchViaGraphqlIfSupported()) {
                rootView.postDelayed(swapRunnable, LOADING_DELAY_MS);
            }
        }
        return rootView;
    }

    // ---- Relationship tabs ----

    private static final class RelationTab {
        final BackendServices.ConnectionKind kind;
        final String title;

        RelationTab(BackendServices.ConnectionKind kind, String title) {
            this.kind = kind;
            this.title = title != null ? title : "";
        }
    }

    private static String cleanHandle(String value) {
        String clean = value != null ? value.trim() : "";
        if (clean.startsWith("@")) clean = clean.substring(1);
        return clean;
    }

    private static BackendServices.ConnectionKind connectionKindFromString(String raw) {
        String clean = raw != null ? raw.trim().toLowerCase(java.util.Locale.ROOT) : "";
        if ("following".equals(clean)) return BackendServices.ConnectionKind.FOLLOWING;
        if ("followers".equals(clean)) return BackendServices.ConnectionKind.FOLLOWERS;
        if ("followers_you_follow".equals(clean)) {
            return BackendServices.ConnectionKind.FOLLOWERS_YOU_FOLLOW;
        }
        if ("verified_followers".equals(clean)) {
            return BackendServices.ConnectionKind.VERIFIED_FOLLOWERS;
        }
        if ("subscribers".equals(clean)) return BackendServices.ConnectionKind.SUBSCRIBERS;
        if ("subscriptions".equals(clean)) return BackendServices.ConnectionKind.SUBSCRIPTIONS;
        return null;
    }

    private static String kindToPagedKind(BackendServices.ConnectionKind kind) {
        if (kind == null) return "following";
        switch (kind) {
            case FOLLOWERS:
                return "followers";
            case FOLLOWERS_YOU_FOLLOW:
                return "followers_you_follow";
            case VERIFIED_FOLLOWERS:
                return "verified_followers";
            case SUBSCRIBERS:
                return "subscribers";
            case SUBSCRIPTIONS:
                return "subscriptions";
            case FOLLOWING:
            default:
                return "following";
        }
    }

    private static BackendServices.ConnectionKind pagedKindToConnectionKind(String pagedKind) {
        return connectionKindFromString(pagedKind);
    }

    private static String labelForKind(BackendServices.ConnectionKind kind) {
        if (kind == null) return HarpyI18n.t("profile.following", "following");
        switch (kind) {
            case FOLLOWERS:
                return HarpyI18n.t("profile.followers", "followers");
            case FOLLOWERS_YOU_FOLLOW:
                return HarpyI18n.t("profile.followers_you_follow",
                        "followers you follow");
            case VERIFIED_FOLLOWERS:
                return HarpyI18n.t("profile.verified_followers",
                        "verified followers");
            case SUBSCRIBERS:
                return HarpyI18n.t("profile.subscribers", "subscribers");
            case SUBSCRIPTIONS:
                return HarpyI18n.t("profile.subscriptions", "subscriptions");
            case FOLLOWING:
            default:
                return HarpyI18n.t("profile.following", "following");
        }
    }

    private static String emptyTextForKind(BackendServices.ConnectionKind kind) {
        if (kind == null) return HarpyI18n.t("profile.no_following", "no following users exist");
        switch (kind) {
            case FOLLOWERS:
                return HarpyI18n.t("profile.no_followers", "no followers exist");
            case FOLLOWING:
                return HarpyI18n.t("profile.no_following", "no following users exist");
            case FOLLOWERS_YOU_FOLLOW:
                return HarpyI18n.t("profile.no_followers_you_follow",
                        "no followers you follow exist");
            case VERIFIED_FOLLOWERS:
                return HarpyI18n.t("profile.no_verified_followers",
                        "no verified followers exist");
            case SUBSCRIBERS:
                return HarpyI18n.t("profile.no_subscribers", "no subscribers exist");
            case SUBSCRIPTIONS:
                return HarpyI18n.t("profile.no_subscriptions", "no subscriptions exist");
            default:
                return HarpyI18n.t("profile.no_users", "no users found");
        }
    }

    private String titleForKind(BackendServices.ConnectionKind kind) {
        for (RelationTab tab : relationTabs) {
            if (tab.kind == kind && !tab.title.isEmpty()) return tab.title;
        }
        return labelForKind(kind);
    }

    private void renderRelationTabs() {
        if (relationTabRow == null || relationTabsScroll == null) return;
        relationTabRow.removeAllViews();
        if (relationTabs.isEmpty()) {
            relationTabsScroll.setVisibility(View.GONE);
            return;
        }
        relationTabsScroll.setVisibility(View.VISIBLE);
        for (int i = 0; i < relationTabs.size(); i++) {
            final RelationTab tab = relationTabs.get(i);
            boolean active = tab.kind == relationKind;
            TextView pill = new TextView(activity);
            pill.setText(tab.title);
            pill.setTextSize(14);
            pill.setTypeface(Fonts.comfortaa(activity, active));
            pill.setGravity(Gravity.CENTER);
            pill.setPadding(dp(14), dp(8), dp(14), dp(8));
            pill.setSingleLine(true);
            GradientDrawable bg = new GradientDrawable();
            bg.setCornerRadius(dp(16));
            bg.setColor(active ? theme.accent : theme.card);
            if (!active) {
                bg.setStroke(Math.max(1, dp(1)), HarpyTheme.withAlpha(theme.divider, 0x80));
            }
            pill.setBackground(bg);
            pill.setTextColor(active ? theme.onPrimary : theme.text);
            HarpyA11y.tab(pill, tab.title, active);
            pill.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (destroyed || tab.kind == relationKind) return;
                    relationKind = tab.kind;
                    if (titleView != null) {
            titleView.setText(!headerTitleOverride.isEmpty()
                    ? headerTitleOverride : titleForKind(relationKind));
        }
                    renderRelationTabs();
                    loadRelationList(relationKind, true);
                }
            });
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-2, -2);
            if (i > 0) lp.leftMargin = dp(8);
            relationTabRow.addView(pill, lp);
        }
    }

    private void seedDefaultRelationTabs() {
        if (!relationTabs.isEmpty()) return;
        relationTabs.add(new RelationTab(
                BackendServices.ConnectionKind.FOLLOWING,
                labelForKind(BackendServices.ConnectionKind.FOLLOWING)));
        relationTabs.add(new RelationTab(
                BackendServices.ConnectionKind.FOLLOWERS,
                labelForKind(BackendServices.ConnectionKind.FOLLOWERS)));
        relationTabs.add(new RelationTab(
                BackendServices.ConnectionKind.FOLLOWERS_YOU_FOLLOW,
                labelForKind(BackendServices.ConnectionKind.FOLLOWERS_YOU_FOLLOW)));
    }

    private void fetchConnectionTabs() {
        if (!HarpyBackend.isReady() || relationScreenName == null
                || relationScreenName.isEmpty()) {
            return;
        }
        HarpyBackend.get().users().fetchConnectionTabs(relationScreenName,
                new BackendTypes.Callback<List<BackendTypes.ConnectionTab>>() {
                    @Override
                    public void onSuccess(final List<BackendTypes.ConnectionTab> tabs) {
                        if (destroyed) return;
                        activity.runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                if (destroyed || tabs == null) return;
                                List<RelationTab> fetched = new ArrayList<>();
                                boolean hasCurrent = false;
                                for (BackendTypes.ConnectionTab tab : tabs) {
                                    if (tab == null) continue;
                                    BackendServices.ConnectionKind kind =
                                            connectionKindFromString(tab.kind);
                                    if (kind == null) continue;
                                    String label = tab.title != null && !tab.title.trim().isEmpty()
                                            ? tab.title.trim() : labelForKind(kind);
                                    boolean duplicate = false;
                                    for (RelationTab existing : fetched) {
                                        if (existing.kind == kind) {
                                            duplicate = true;
                                            break;
                                        }
                                    }
                                    if (duplicate) continue;
                                    fetched.add(new RelationTab(kind, label));
                                    if (kind == relationKind) hasCurrent = true;
                                }
                                if (fetched.isEmpty()) {
                                    seedDefaultRelationTabs();
                                } else {
                                    relationTabs.clear();
                                    relationTabs.addAll(fetched);
                                    if (!hasCurrent && relationKind != null) {
                                        relationTabs.add(0, new RelationTab(
                                                relationKind, labelForKind(relationKind)));
                                    }
                                }
                                renderRelationTabs();
                            }
                        });
                    }

                    @Override
                    public void onError(BackendTypes.Error err) {
                        // Keeps the initial relation list on tab failure.
                    }
                });
    }

    private void loadRelationList(final BackendServices.ConnectionKind kind,
                                  final boolean fresh) {
        if (destroyed || kind == null) return;
        if (!fresh && loadingMore) return;
        final int generation = ++relationLoadGeneration;
        if (fresh) {
            loading = true;
            loadError = false;
            nextCursor = "";
            loadingMore = false;
        } else {
            loadingMore = true;
        }
        pagedKind = kindToPagedKind(kind);
        pagedId = relationScreenName;
        if (fresh) renderState();
        if (!HarpyBackend.isReady() || relationScreenName == null
                || relationScreenName.isEmpty()) {
            loading = false;
            loadingMore = false;
            if (fresh) {
                loadError = true;
                renderState();
            }
            return;
        }
        HarpyBackend.get().users().fetchConnections(relationScreenName, kind,
                fresh ? null : nextCursor,
                new BackendTypes.Callback<BackendTypes.PageResult<UserModel>>() {
                    @Override
                    public void onSuccess(final BackendTypes.PageResult<UserModel> page) {
                        if (destroyed) return;
                        activity.runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                if (destroyed || generation != relationLoadGeneration) return;
                                if (fresh) {
                                    loading = false;
                                    loadingMore = false;
                                    loadError = false;
                                    nextCursor = page != null ? page.bottomCursor : "";
                                    users.clear();
                                    if (page != null) {
                                        for (UserModel user : page.items) {
                                            if (user != null) users.add(user);
                                        }
                                    }
                                    renderState();
                                } else {
                                    loadingMore = false;
                                    if (page != null) {
                                        nextCursor = page.bottomCursor;
                                        appendUsers(page.items);
                                    }
                                }
                            }
                        });
                    }

                    @Override
                    public void onError(BackendTypes.Error err) {
                        if (destroyed) return;
                        activity.runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                if (destroyed || generation != relationLoadGeneration) return;
                                loadingMore = false;
                                if (fresh) {
                                    loading = false;
                                    loadError = true;
                                    users.clear();
                                    nextCursor = "";
                                    renderState();
                                } else {
                                    nextCursor = "";
                                }
                            }
                        });
                    }
                });
    }

    private boolean fetchViaGraphqlIfSupported() {
        if (!HarpyBackend.isReady() || hostUrl == null || hostUrl.isEmpty()) return false;
        android.net.Uri uri;
        try {
            uri = android.net.Uri.parse(hostUrl);
        } catch (Throwable ignored) {
            return false;
        }
        List<String> segs = uri.getPathSegments();
        if (segs == null) return false;

        if (segs.size() >= 4 && "i".equals(segs.get(0)) && "lists".equals(segs.get(1))
                && "members".equals(segs.get(3))) {
            pagedKind = "listMembers";
            pagedId = segs.get(2);
            HarpyBackend.get().lists().fetchListMembers(pagedId, null, new BackendTypes.Callback<BackendTypes.PageResult<UserModel>>() {
                    @Override
                    public void onSuccess(final BackendTypes.PageResult<UserModel> page) {
                            if (destroyed) return;
                            activity.runOnUiThread(new Runnable() {
                                @Override
                                public void run() {
                                    if (destroyed) return;
                                    loading = false;
                                    if (true && !false) {
                                        loadError = false;
                                        nextCursor = page.bottomCursor;
                                        setUsers(page.items);
                                    } else {
                                        loadError = true;
                                        setUsers(new ArrayList<UserModel>());
                                    }
                                }
                            });
                        
                    }

                    @Override
                    public void onError(BackendTypes.Error err) {
                            if (destroyed) return;
                            activity.runOnUiThread(new Runnable() {
                                @Override
                                public void run() {
                                    if (destroyed) return;
                                    loading = false;
                                    if (false && !true) {
                                        loadError = false;
                                        nextCursor = "";
                                        setUsers(java.util.Collections.<UserModel>emptyList());
                                    } else {
                                        loadError = true;
                                        setUsers(new ArrayList<UserModel>());
                                    }
                                }
                            });
                        
                    }
                });
            return true;
        }

        if (segs.size() >= 4 && "i".equals(segs.get(0)) && "lists".equals(segs.get(1))
                && "subscribers".equals(segs.get(3))) {
            pagedKind = "listSubscribers";
            pagedId = segs.get(2);
            HarpyBackend.get().lists().fetchListSubscribers(pagedId, null,
                    new BackendTypes.Callback<BackendTypes.PageResult<UserModel>>() {
                        @Override
                        public void onSuccess(final BackendTypes.PageResult<UserModel> page) {
                            if (destroyed) return;
                            activity.runOnUiThread(new Runnable() {
                                @Override
                                public void run() {
                                    if (destroyed) return;
                                    loading = false;
                                    loadError = false;
                                    nextCursor = page != null ? page.bottomCursor : "";
                                    setUsers(page != null ? page.items
                                            : new ArrayList<UserModel>());
                                }
                            });
                        }

                        @Override
                        public void onError(BackendTypes.Error err) {
                            if (destroyed) return;
                            activity.runOnUiThread(new Runnable() {
                                @Override
                                public void run() {
                                    if (destroyed) return;
                                    loading = false;
                                    loadError = true;
                                    nextCursor = "";
                                    setUsers(new ArrayList<UserModel>());
                                }
                            });
                        }
                    });
            return true;
        }

        if (segs.size() >= 4 && "i".equals(segs.get(0))
                && "status".equals(segs.get(1)) && "retweets".equals(segs.get(3))) {
            final long tweetId;
            try {
                tweetId = Long.parseLong(segs.get(2));
            } catch (Throwable ignored) {
                return false;
            }
            if (tweetId <= 0) return false;
            pagedKind = "reposters";
            pagedId = Long.toString(tweetId);
            HarpyBackend.get().tweets().fetchReposters(tweetId, null, new BackendTypes.Callback<BackendTypes.PageResult<UserModel>>() {
                    @Override
                    public void onSuccess(final BackendTypes.PageResult<UserModel> page) {
                            if (destroyed) return;
                            activity.runOnUiThread(new Runnable() {
                                @Override
                                public void run() {
                                    if (destroyed) return;
                                    loading = false;
                                    if (true && !false) {
                                        loadError = false;
                                        nextCursor = page.bottomCursor;
                                        setUsers(page.items);
                                    } else {
                                        loadError = true;
                                        setUsers(new ArrayList<UserModel>());
                                    }
                                }
                            });
                        
                    }

                    @Override
                    public void onError(BackendTypes.Error err) {
                            if (destroyed) return;
                            activity.runOnUiThread(new Runnable() {
                                @Override
                                public void run() {
                                    if (destroyed) return;
                                    loading = false;
                                    if (false && !true) {
                                        loadError = false;
                                        nextCursor = "";
                                        setUsers(java.util.Collections.<UserModel>emptyList());
                                    } else {
                                        loadError = true;
                                        setUsers(new ArrayList<UserModel>());
                                    }
                                }
                            });
                        
                    }
                });
            return true;
        }

        if (segs.size() >= 4 && "i".equals(segs.get(0))
                && "status".equals(segs.get(1)) && "likes".equals(segs.get(3))) {
            final long tweetId;
            try {
                tweetId = Long.parseLong(segs.get(2));
            } catch (Throwable ignored) {
                return false;
            }
            if (tweetId <= 0) return false;
            pagedKind = "likers";
            pagedId = Long.toString(tweetId);
            HarpyBackend.get().tweets().fetchLikers(tweetId, null, new BackendTypes.Callback<BackendTypes.PageResult<UserModel>>() {
                    @Override
                    public void onSuccess(final BackendTypes.PageResult<UserModel> page) {
                        if (destroyed) return;
                        activity.runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                if (destroyed) return;
                                loading = false;
                                loadError = false;
                                nextCursor = page.bottomCursor;
                                setUsers(page.items);
                            }
                        });
                    }

                    @Override
                    public void onError(final BackendTypes.Error err) {
                        if (destroyed) return;
                        activity.runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                if (destroyed) return;
                                loading = false;
                                loadError = true;
                                lastErrorDetail = ErrorRetryView.formatError("UserListPage", err);
                                setUsers(new ArrayList<UserModel>());
                            }
                        });
                    }
                });
            return true;
        }

        if (segs.size() >= 2) {
            final BackendServices.ConnectionKind pathKind =
                    connectionKindFromString(segs.get(1));
            if (pathKind != null) {
                String handle = cleanHandle(segs.get(0));
                if (!handle.isEmpty() && !"i".equals(handle)
                        && connectionKindFromString(handle) == null) {
                    pagedKind = kindToPagedKind(pathKind);
                    pagedId = handle;
                    HarpyBackend.get().users().fetchConnections(handle, pathKind, null,
                            new BackendTypes.Callback<BackendTypes.PageResult<UserModel>>() {
                                @Override
                                public void onSuccess(final BackendTypes.PageResult<UserModel> page) {
                                    if (destroyed) return;
                                    activity.runOnUiThread(new Runnable() {
                                        @Override
                                        public void run() {
                                            if (destroyed) return;
                                            loading = false;
                                            loadError = false;
                                            nextCursor = page != null ? page.bottomCursor : "";
                                            setUsers(page != null ? page.items
                                                    : new ArrayList<UserModel>());
                                        }
                                    });
                                }

                                @Override
                                public void onError(final BackendTypes.Error err) {
                                    if (destroyed) return;
                                    activity.runOnUiThread(new Runnable() {
                                        @Override
                                        public void run() {
                                            if (destroyed) return;
                                            loading = false;
                                            loadError = true;
                                            lastErrorDetail = ErrorRetryView.formatError(
                                                    "UserListPage", err);
                                            nextCursor = "";
                                            setUsers(new ArrayList<UserModel>());
                                        }
                                    });
                                }
                            });
                    return true;
                }
            }
        }
        return false;
    }

    private void loadMore() {
        if (loadingMore || nextCursor == null || nextCursor.isEmpty()
                || pagedKind.isEmpty() || !HarpyBackend.isReady()) {
            return;
        }
        loadingMore = true;
        if ("listMembers".equals(pagedKind) || "listSubscribers".equals(pagedKind)) {
            final boolean subscribers = "listSubscribers".equals(pagedKind);
            BackendTypes.Callback<BackendTypes.PageResult<UserModel>> moreCallback =
                    new BackendTypes.Callback<BackendTypes.PageResult<UserModel>>() {
                        @Override
                        public void onSuccess(final BackendTypes.PageResult<UserModel> page) {
                            if (destroyed) return;
                            activity.runOnUiThread(new Runnable() {
                                @Override
                                public void run() {
                                    loadingMore = false;
                                    if (destroyed) return;
                                    if (page == null) {
                                        nextCursor = "";
                                        return;
                                    }
                                    nextCursor = page.bottomCursor;
                                    appendUsers(page.items);
                                }
                            });
                        }

                        @Override
                        public void onError(BackendTypes.Error err) {
                            if (destroyed) return;
                            activity.runOnUiThread(new Runnable() {
                                @Override
                                public void run() {
                                    loadingMore = false;
                                    if (destroyed) return;
                                    nextCursor = "";
                                }
                            });
                        }
                    };
            if (subscribers) {
                HarpyBackend.get().lists().fetchListSubscribers(pagedId, nextCursor,
                        moreCallback);
            } else {
                HarpyBackend.get().lists().fetchListMembers(pagedId, nextCursor,
                        moreCallback);
            }
        } else if ("reposters".equals(pagedKind)) {
            long tweetId;
            try {
                tweetId = Long.parseLong(pagedId);
            } catch (Throwable ignored) {
                loadingMore = false;
                return;
            }
            HarpyBackend.get().tweets().fetchReposters(tweetId, nextCursor, new BackendTypes.Callback<BackendTypes.PageResult<UserModel>>() {
                    @Override
                    public void onSuccess(final BackendTypes.PageResult<UserModel> page) {
                            if (destroyed) return;
                            activity.runOnUiThread(new Runnable() {
                                @Override
                                public void run() {
                                    loadingMore = false;
                                    if (destroyed || false || false) return;
                                    nextCursor = page.bottomCursor;
                                    appendUsers(page.items);
                                }
                            });
                        
                    }

                    @Override
                    public void onError(BackendTypes.Error err) {
                            if (destroyed) return;
                            activity.runOnUiThread(new Runnable() {
                                @Override
                                public void run() {
                                    loadingMore = false;
                                    if (destroyed || true || true) return;
                                    nextCursor = "";
                                    appendUsers(java.util.Collections.<UserModel>emptyList());
                                }
                            });
                        
                    }
                });
        } else if ("likers".equals(pagedKind)) {
            long tweetId;
            try {
                tweetId = Long.parseLong(pagedId);
            } catch (Throwable ignored) {
                loadingMore = false;
                return;
            }
            HarpyBackend.get().tweets().fetchLikers(tweetId, nextCursor, new BackendTypes.Callback<BackendTypes.PageResult<UserModel>>() {
                    @Override
                    public void onSuccess(final BackendTypes.PageResult<UserModel> page) {
                        if (destroyed) return;
                        activity.runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                loadingMore = false;
                                if (destroyed) return;
                                nextCursor = page.bottomCursor;
                                appendUsers(page.items);
                            }
                        });
                    }

                    @Override
                    public void onError(BackendTypes.Error err) {
                        if (destroyed) return;
                        activity.runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                loadingMore = false;
                                nextCursor = "";
                            }
                        });
                    }
                });
        } else {
            final BackendServices.ConnectionKind connectionKind =
                    pagedKindToConnectionKind(pagedKind);
            if (connectionKind == null) {
                loadingMore = false;
                return;
            }
            final int gen = relationLoadGeneration;
            HarpyBackend.get().users().fetchConnections(pagedId, connectionKind,
                    nextCursor,
                    new BackendTypes.Callback<BackendTypes.PageResult<UserModel>>() {
                        @Override
                        public void onSuccess(final BackendTypes.PageResult<UserModel> page) {
                            if (destroyed) return;
                            activity.runOnUiThread(new Runnable() {
                                @Override
                                public void run() {
                                    loadingMore = false;
                                    if (destroyed) return;
                                    if (relationMode && gen != relationLoadGeneration) return;
                                    nextCursor = page != null ? page.bottomCursor : "";
                                    appendUsers(page != null ? page.items
                                            : java.util.Collections.<UserModel>emptyList());
                                }
                            });
                        }

                        @Override
                        public void onError(BackendTypes.Error err) {
                            if (destroyed) return;
                            activity.runOnUiThread(new Runnable() {
                                @Override
                                public void run() {
                                    loadingMore = false;
                                    if (destroyed) return;
                                    if (relationMode && gen != relationLoadGeneration) return;
                                    nextCursor = "";
                                }
                            });
                        }
                    });
        }
    }

    private void appendUsers(List<UserModel> incoming) {
        if (incoming == null || incoming.isEmpty()) return;
        for (UserModel user : incoming) {
            if (user == null) continue;
            boolean exists = false;
            for (UserModel existing : users) {
                if (existing == null) continue;
                if (!user.id.isEmpty() && user.id.equals(existing.id)) {
                    exists = true;
                    break;
                }
                if (!user.screenName.isEmpty()
                        && user.screenName.equalsIgnoreCase(existing.screenName)) {
                    exists = true;
                    break;
                }
            }
            if (!exists) users.add(user);
        }
        loading = false;
        renderState();
    }

    private void renderState() {
        if (stateContainer == null) return;
        if (!users.isEmpty()) {
            if (listView != null) listView.setVisibility(View.VISIBLE);
            if (stateScroll != null) stateScroll.setVisibility(View.GONE);
            if (adapter != null) adapter.notifyDataSetChanged();
            return;
        }
        if (listView != null) listView.setVisibility(View.GONE);
        if (stateScroll != null) stateScroll.setVisibility(View.VISIBLE);
        stateContainer.removeAllViews();
        if (loading) {
            for (int i = 0; i < PLACEHOLDER_ROWS; i++) {
                LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, -2);
                params.topMargin = dp(16);
                stateContainer.addView(Shimmer.userPlaceholder(activity, theme), params);
            }
        } else if (loadError) {
            ErrorRetryView retry = new ErrorRetryView(activity, theme, null,
                    lastErrorDetail, new Runnable() {
                @Override
                public void run() {
                    if (relationMode) {
                        loadRelationList(relationKind, true);
                        return;
                    }
                    loadError = false;
                    loading = true;
                    renderState();
                    if (!fetchViaGraphqlIfSupported()) {
                        loading = false;
                        renderState();
                    }
                }
            });
            LinearLayout.LayoutParams rp = new LinearLayout.LayoutParams(-1, -2);
            rp.topMargin = dp(24);
            stateContainer.addView(retry, rp);
        } else {
            buildEmptyState();
        }
    }

    private void buildEmptyState() {
        TextView emptyView = new TextView(activity);
        emptyView.setText(emptyText);
        emptyView.setTextSize(16);
        emptyView.setTypeface(Fonts.openSans(activity, false));
        emptyView.setTextColor(theme.subtext);
        emptyView.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams emptyParams = new LinearLayout.LayoutParams(-1, -2);
        emptyParams.topMargin = dp(32);
        stateContainer.addView(emptyView, emptyParams);
    }

    @Override
    public void onUserClick(UserModel user) {
        if (user != null) {
            host.openAuthor(user.toSeedTweet());
        }
    }

    @Override
    public void onFollowingClick(UserModel user) {
        if (user != null && user.screenName != null && !user.screenName.isEmpty()) {
            host.openUserFollowing(user.screenName);
        }
    }

    @Override
    public void onFollowersClick(UserModel user) {
        if (user != null && user.screenName != null && !user.screenName.isEmpty()) {
            host.openUserFollowers(user.screenName);
        }
    }

    @Override
    public void onThemeChanged(HarpyTheme newTheme) {
        if (newTheme == null) return;
        theme = newTheme;
        if (backView != null) HarpyIcons.setColor(backView, theme.text);
        if (titleView != null) titleView.setTextColor(theme.text);
        if (relationMode) renderRelationTabs();
        renderState();
    }

    @Override
    public boolean onBackPressed() {
        host.onUserListBack();
        return true;
    }

    @Override
    public void onDestroy() {
        destroyed = true;
        relationLoadGeneration++;
        if (streamType != null && !streamType.isEmpty()) {
        }
        if (rootView != null) {
            rootView.removeCallbacks(swapRunnable);
        }
    }

    private int dp(float value) {
        return HarpySpacing.dp(activity, value);
    }

    private final class UserListAdapter extends BaseAdapter {
        @Override
        public int getCount() {
            return users.size();
        }

        @Override
        public Object getItem(int position) {
            return users.get(position);
        }

        @Override
        public long getItemId(int position) {
            return position;
        }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            LegacyUserCardView card = convertView instanceof LegacyUserCardView
                    ? (LegacyUserCardView) convertView
                    : new LegacyUserCardView(activity, theme, UserListPage.this);
            card.bind(theme, users.get(position));
            return card;
        }
    }
}
