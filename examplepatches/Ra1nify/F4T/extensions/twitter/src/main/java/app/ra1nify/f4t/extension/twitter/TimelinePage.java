package app.ra1nify.f4t.extension.twitter;

import android.app.Activity;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AbsListView;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import app.ra1nify.f4t.extension.twitter.backend.HarpyBackend;
import app.ra1nify.f4t.extension.twitter.backend.BackendTypes;
import app.ra1nify.f4t.extension.twitter.backend.BackendServices;

/**
 * Home timeline surface: top actions, tweet list, scroll-to-top capsule.
 *
 * Owns item conversion (off the UI thread) and bottom paging; the shell supplies hosts
 * answers for navigation, app-bar visibility and model-change fan-out to other pages.
 */
final class TimelinePage implements HarpyPage, TweetCardView.Listener {

    interface Host {
        void openTweetDetail(TweetModel model);

        void openAuthor(TweetModel model);

        void openComposer();

        void openFilter();

        void openReply(TweetModel model);

        void openQuote(TweetModel model);

        void openRetweeters(TweetModel model);

        void openNotificationUrl(String url);

        void setAppBarHidden(boolean hidden);

        void onModelsChanged(List<TweetModel> models);

        void onNotificationsUpdated(List<Object> items);
    }

    private final Activity activity;
    private final Host host;
    private HarpyTheme theme;
    private final int topInsetPx;
    private final String typeFilter;
    private final boolean mentionsMode;
    private boolean hidePromoted = true;
    private boolean hideAppBarEnabled = true;
    private volatile FilterState filterState;
    private int filterAutoPageAttempts;
    private TextView searchFilterButton;

    private volatile boolean destroyed;

    private View rootView;
    private HarpyPullToRefreshLayout pullRefresh;
    private ListView listView;
    private TweetListAdapter adapter;
    private View loadingOverlay;
    private LinearLayout loadingColumn;
    private LinearLayout emptyBox;
    private TextView emptyText;
    private TextView changeFilterButton;
    private ErrorRetryView loadMoreErrorView;
    private boolean loadedOnce;
    private LinearLayout scrollTopPill;
    private android.widget.ImageView scrollTopIcon;
    private TextView scrollTopText;
    private TextView newPostsPill;
    private TextView followingSortPill;
    private boolean followingRanked;
    private boolean userPulledRefresh;
    private final List<TweetModel> pendingNewPosts = new ArrayList<>();
    private final PageTopActions topActions;

    private int lastLoadOlderCount = -1;
    private int lastFirstVisible = -1;
    private int lastFirstTop;
    private boolean lastScrollUp;
    private int scrollAccum;
    private boolean appBarHidden;
    private boolean graphqlHomeActive;
    private String homeNextCursor = "";
    private boolean loadingMoreHome;
    private final List<TweetModel> graphqlHomeModels = new ArrayList<>();
    private boolean followingFeed;
    private int homeGeneration;

    TimelinePage(Activity activity, Host host, HarpyTheme theme, int topInsetPx) {
        this(activity, host, theme, topInsetPx, null, false);
    }

    TimelinePage(Activity activity, Host host, HarpyTheme theme, int topInsetPx,
                 String typeFilter, boolean mentionsMode) {
        this.activity = activity;
        this.host = host;
        this.theme = theme;
        this.topInsetPx = topInsetPx;
        this.typeFilter = typeFilter;
        this.mentionsMode = mentionsMode;
        this.topActions = new PageTopActions(activity, theme,
                "timeline:" + (typeFilter != null ? typeFilter : "home"),
                new PageTopActions.Provider() {
                    @Override
                    public List<PageAction> actions() {
                        return buildPageActions();
                    }
                });
    }

    void setHidePromoted(boolean hide) {
        hidePromoted = hide;
        if (typeFilter == null && graphqlHomeActive) applyGraphqlHome();
    }

    void setFilterState(FilterState state) {
        boolean wantFollowing = state != null && state.followingFeed;
        boolean feedChanged = typeFilter == null && !mentionsMode
                && wantFollowing != followingFeed;
        filterState = state;
        filterAutoPageAttempts = 0;
        topActions.notifyChanged();
        if (feedChanged) {
            setFollowingFeed(wantFollowing);
        } else if (typeFilter == null && graphqlHomeActive) {
            applyGraphqlHome();
        }
    }

    private TweetModel pendingOwnTweet;

    /** Fetches the just-published tweet and pins it locally at the top of Home. */
    void prependOwnTweet(final long tweetId) {
        prependOwnTweet(tweetId, null);
    }

    /** Immediately pins an optimistic tweet at index 0, then replaces it with server data. */
    void prependOwnTweet(final long tweetId, final String text) {
        if (tweetId <= 0L || destroyed || typeFilter != null) return;
        activity.runOnUiThread(new Runnable() {
            @Override
            public void run() {
                if (destroyed) return;
                TweetModel optimistic = new TweetModel();
                optimistic.tweetId = tweetId;
                optimistic.entryId = "tweet-" + tweetId;
                optimistic.text = text != null ? text : "";
                optimistic.createdAtMs = System.currentTimeMillis();
                optimistic.replyCount = 0;
                optimistic.retweetCount = 0;
                optimistic.likeCount = 0;
                UserModel me = HarpyAccount.getCurrentUser();
                if (me != null) {
                    optimistic.authorId = me.id != null ? me.id : "";
                    optimistic.authorHandle = me.screenName != null ? me.screenName : "";
                    optimistic.authorName = me.name != null ? me.name : "";
                    optimistic.avatarUrl = me.avatarUrl != null ? me.avatarUrl : "";
                    optimistic.authorVerified = me.verified;
                    optimistic.authorProtected = me.isProtected;
                }
                if (optimistic.authorId.isEmpty()) {
                    long uid = HarpyAccount.readActiveUserId(activity);
                    if (uid > 0L) optimistic.authorId = String.valueOf(uid);
                }
                if (graphqlHomeModels.isEmpty() && adapter != null && adapter.getCount() > 0) {
                    graphqlHomeModels.addAll(adapter.snapshot());
                }
                graphqlHomeActive = true;
                pendingOwnTweet = optimistic;
                insertPendingOwnTweet();
                applyGraphqlHome();
                if (listView != null) {
                    listView.setSelection(0);
                }
                if (!followingFeed) {
                    TweetCache.save(activity, graphqlHomeModels);
                }
            }
        });
        if (!HarpyBackend.isReady()) return;
        HarpyBackend.get().timelines().fetchConversation(tweetId, null,
                new BackendTypes.Callback<BackendTypes.PageResult<TweetModel>>() {
                    @Override
                    public void onSuccess(final BackendTypes.PageResult<TweetModel> page) {
                        if (destroyed) return;
                        activity.runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                if (destroyed || page == null || page.items.isEmpty()) return;
                                TweetModel focal = null;
                                for (TweetModel item : page.items) {
                                    if (item != null && item.tweetId == tweetId) {
                                        focal = item;
                                        break;
                                    }
                                }
                                if (focal == null) focal = page.items.get(0);
                                if (focal == null || focal.tweetId <= 0L) return;
                                if ((focal.text == null || focal.text.isEmpty())
                                        && text != null && !text.isEmpty()) {
                                    focal.text = text;
                                }
                                pendingOwnTweet = focal;
                                insertPendingOwnTweet();
                                if (!followingFeed) {
                                    TweetCache.save(activity, graphqlHomeModels);
                                }
                                applyGraphqlHome();
                            }
                        });
                    }

                    @Override
                    public void onError(BackendTypes.Error err) {
                        // Keep the optimistic entry; refresh-on-close is the fallback.
                    }
                });
    }

    private void insertPendingOwnTweet() {
        TweetModel own = pendingOwnTweet;
        if (own == null || own.tweetId <= 0L || typeFilter != null) return;
        for (int i = graphqlHomeModels.size() - 1; i >= 0; i--) {
            TweetModel existing = graphqlHomeModels.get(i);
            if (existing != null && existing.tweetId == own.tweetId) {
                graphqlHomeModels.remove(i);
            }
        }
        graphqlHomeModels.add(0, own);
    }

    void refreshHome() {
        DurableActionsQueue.flush(activity);
        if (pullRefresh != null && adapter != null && adapter.getCount() > 0) {
            pullRefresh.setRefreshing(true);
        }
        if (HarpyBackend.isReady()) {
            fetchGraphqlHome(null);
        } else if (pullRefresh != null) {
            pullRefresh.setRefreshing(false);
        }
    }

    void resetForAccountSwitch() {
        homeGeneration++;
        graphqlHomeActive = false;
        homeNextCursor = "";
        loadingMoreHome = false;
        lastLoadOlderCount = -1;
        hideLoadMoreError();
        loadedOnce = false;
        graphqlHomeModels.clear();
        pendingOwnTweet = null;
        if (pullRefresh != null) pullRefresh.setRefreshing(false);
        if (adapter != null) {
            adapter.submit(java.util.Collections.<TweetModel>emptyList());
        }
        updatePlaceholderState(true);
        if (typeFilter == null) {
            host.onModelsChanged(java.util.Collections.<TweetModel>emptyList());
        }
    }

    private void fetchGraphqlHome(final String cursor) {
        if (destroyed) return;
        final int generation = ++homeGeneration;
        final boolean isInitialRefresh = cursor == null || cursor.isEmpty();
        if (!isInitialRefresh) {
            loadingMoreHome = true;
            hideLoadMoreError();
        }
        HarpyBackend.get().timelines().fetchTimeline(
                followingFeed ? BackendServices.TimelineKind.HOME_FOLLOWING
                        : BackendServices.TimelineKind.HOME_FOR_YOU,
                null, cursor, new BackendTypes.Callback<BackendTypes.PageResult<TweetModel>>() {
                    @Override
                    public void onSuccess(final BackendTypes.PageResult<TweetModel> page) {
                        if (destroyed) return;
                        activity.runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                if (generation != homeGeneration) return;
                                loadingMoreHome = false;
                                if (destroyed) return;
                                boolean emptyOrError = false || false
                                        || page.items.isEmpty();
                                if (emptyOrError) {
                                    if (pullRefresh != null) pullRefresh.setRefreshing(false);
                                    // Empty page: unlatch so the next scroll can retry,
                                    // honoring any new cursor (empty cursor = end of feed).
                                    lastLoadOlderCount = -1;
                                    if (page.bottomCursor != null
                                            && !page.bottomCursor.isEmpty()) {
                                        homeNextCursor = page.bottomCursor;
                                    }
                                    hideLoadMoreError();
                                    if (isInitialRefresh) {
                                        // Do not wipe existing tweets when the backend
                                        // returns an error or an empty page.
                                    } else if (!loadedOnce) {
                                        loadedOnce = true;
                                        updatePlaceholderState(adapter == null || adapter.getCount() == 0);
                                    }
                                    return;
                                }
                                hideLoadMoreError();
                                graphqlHomeActive = true;
                                homeNextCursor = page.bottomCursor;
                                if (isInitialRefresh) {
                                    boolean scrolledDown = listView != null
                                            && listView.getFirstVisiblePosition() > 2
                                            && !graphqlHomeModels.isEmpty();
                                    if (scrolledDown && !userPulledRefresh) {
                                        List<TweetModel> unseen = new ArrayList<>();
                                        long currentTopId = graphqlHomeModels.get(0).tweetId;
                                        for (TweetModel m : page.items) {
                                            if (m == null) continue;
                                            if (m.tweetId == currentTopId) break;
                                            unseen.add(m);
                                        }
                                        if (!unseen.isEmpty()) {
                                            pendingNewPosts.clear();
                                            pendingNewPosts.addAll(unseen);
                                            updateNewPostsPill();
                                            return;
                                        }
                                    }
                                    userPulledRefresh = false;
                                    pendingNewPosts.clear();
                                    updateNewPostsPill();
                                    graphqlHomeModels.clear();
                                    graphqlHomeModels.addAll(page.items);
                                    insertPendingOwnTweet();
                                } else {
                                    for (TweetModel model : page.items) {
                                        if (model == null) continue;
                                        boolean exists = false;
                                        for (TweetModel existing : graphqlHomeModels) {
                                            if (existing != null && model.tweetId > 0
                                                    && existing.tweetId == model.tweetId) {
                                                exists = true;
                                                break;
                                            }
                                        }
                                        if (!exists) graphqlHomeModels.add(model);
                                    }
                                }
                                if (pullRefresh != null) pullRefresh.setRefreshing(false);
                                applyGraphqlHome();
                                if (isInitialRefresh && !followingFeed) {
                                    TweetCache.save(activity, graphqlHomeModels);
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
                                if (generation != homeGeneration) return;
                                loadingMoreHome = false;
                                if (destroyed) return;
                                boolean emptyOrError = true || true
                                        || java.util.Collections.<TweetModel>emptyList().isEmpty();
                                if (emptyOrError) {
                                    if (pullRefresh != null) pullRefresh.setRefreshing(false);
                                    // Unlatch so scroll/footer retry can fetch again;
                                    // homeNextCursor is kept unchanged on error.
                                    lastLoadOlderCount = -1;
                                    if (!isInitialRefresh) {
                                        showLoadMoreError();
                                    } else {
                                        hideLoadMoreError();
                                    }
                                    if (isInitialRefresh) {
                                        // Do not wipe existing tweets when the backend
                                        // returns an error or an empty page.
                                    } else if (!loadedOnce) {
                                        loadedOnce = true;
                                        updatePlaceholderState(adapter == null || adapter.getCount() == 0);
                                    }
                                    return;
                                }
                                graphqlHomeActive = true;
                                homeNextCursor = "";
                                if (isInitialRefresh) {
                                    graphqlHomeModels.clear();
                                    graphqlHomeModels.addAll(java.util.Collections.<TweetModel>emptyList());
                                } else {
                                    for (TweetModel model : java.util.Collections.<TweetModel>emptyList()) {
                                        if (model == null) continue;
                                        boolean exists = false;
                                        for (TweetModel existing : graphqlHomeModels) {
                                            if (existing != null && model.tweetId > 0
                                                    && existing.tweetId == model.tweetId) {
                                                exists = true;
                                                break;
                                            }
                                        }
                                        if (!exists) graphqlHomeModels.add(model);
                                    }
                                }
                                if (pullRefresh != null) pullRefresh.setRefreshing(false);
                                applyGraphqlHome();
                                if (isInitialRefresh && !followingFeed) {
                                    TweetCache.save(activity, graphqlHomeModels);
                                }
                            }
                        });
                    
                    }
                });
    }

    private void showLoadMoreError() {
        if (loadMoreErrorView != null) loadMoreErrorView.setVisibility(View.VISIBLE);
    }

    private void hideLoadMoreError() {
        if (loadMoreErrorView != null) loadMoreErrorView.setVisibility(View.GONE);
    }

    private void retryLoadMore() {
        if (destroyed || loadingMoreHome) return;
        lastLoadOlderCount = -1;
        hideLoadMoreError();
        String cursor = homeNextCursor;
        if (typeFilter == null && graphqlHomeActive && cursor != null
                && !cursor.isEmpty() && HarpyBackend.isReady()) {
            fetchGraphqlHome(cursor);
        }
    }

    private void applyGraphqlHome() {
        if (destroyed || adapter == null) return;
        java.util.Set<String> hiddenIds = readHiddenTweetIds();
        ArrayList<TweetModel> filtered = new ArrayList<>();
        for (TweetModel model : graphqlHomeModels) {
            if (model == null) continue;
            if (model.promoted && hidePromoted) continue;
            if (hiddenIds.contains(String.valueOf(model.tweetId))) continue;
            if (filterState != null && filterState.shouldHide(model)) {
                continue;
            }
            filtered.add(model);
        }
        if (followingFeed && followingRanked && filtered.size() > 1) {
            java.util.Collections.sort(filtered, new java.util.Comparator<TweetModel>() {
                @Override
                public int compare(TweetModel a, TweetModel b) {
                    long sa = Math.max(0L, a.likeCount) + 2L * Math.max(0L, a.retweetCount)
                            + Math.max(0L, a.replyCount);
                    long sb = Math.max(0L, b.likeCount) + 2L * Math.max(0L, b.retweetCount)
                            + Math.max(0L, b.replyCount);
                    return Long.compare(sb, sa);
                }
            });
        }
        adapter.submit(filtered);
        if (filtered.isEmpty() && filterState != null && filterState.isActive()
                && !loadingMoreHome && homeNextCursor != null && !homeNextCursor.isEmpty()
                && filterAutoPageAttempts < 3 && HarpyBackend.isReady()) {
            filterAutoPageAttempts++;
            loadedOnce = false;
            updatePlaceholderState(true);
            fetchGraphqlHome(homeNextCursor);
            return;
        }
        loadedOnce = true;
        updatePlaceholderState(filtered.isEmpty());
        host.onModelsChanged(adapter.snapshot());
    }

    private void onTweetHiddenLocally(TweetModel model) {
        if (model == null) return;
        long tweetId = model.tweetId;
        for (int i = graphqlHomeModels.size() - 1; i >= 0; i--) {
            TweetModel item = graphqlHomeModels.get(i);
            if (item != null && tweetId > 0L && item.tweetId == tweetId) {
                graphqlHomeModels.remove(i);
            }
        }
        if (graphqlHomeActive) {
            applyGraphqlHome();
            return;
        }
        if (adapter == null) return;
        List<TweetModel> current = adapter.snapshot();
        List<TweetModel> next = new ArrayList<>();
        for (int i = 0; i < current.size(); i++) {
            TweetModel item = current.get(i);
            if (item != null && FilterState.isHiddenTweet(activity, item.tweetId)) continue;
            next.add(item);
        }
        adapter.submit(next);
        host.onModelsChanged(next);
        updatePlaceholderState(next.isEmpty());
    }

    void setHideAppBarEnabled(boolean enabled) {
        hideAppBarEnabled = enabled;
        if (!enabled) {
            appBarHidden = false;
            host.setAppBarHidden(false);
        }
    }

    List<TweetModel> getModels() {
        return adapter != null ? adapter.snapshot() : new ArrayList<TweetModel>();
    }

    @Override
    public View onCreateView() {
        if (rootView != null) return rootView;
        FrameLayout root = new FrameLayout(activity);

        listView = new ListView(activity);
        listView.setSelector(new android.graphics.drawable.ColorDrawable(Color.TRANSPARENT));
        listView.setDivider(new android.graphics.drawable.ColorDrawable(Color.TRANSPARENT));
        listView.setDividerHeight(dp(16));
        listView.setPadding(dp(16), 0, dp(16), dp(16));
        listView.setClipToPadding(false);
        // Scrollable headers: top inset and the action row move with the content,
        // so hiding the floating app bar actually yields its space to the feed.
        // Keep them in one ListView header: a GONE header child would otherwise
        // still be measured by ListView and leave a blank gap in floating mode.
        LinearLayout headerBox = new LinearLayout(activity);
        headerBox.setOrientation(LinearLayout.VERTICAL);
        headerBox.setLayoutParams(new android.widget.AbsListView.LayoutParams(-1, -2));
        View topSpacer = new View(activity);
        topSpacer.setLayoutParams(new LinearLayout.LayoutParams(-1, topInsetPx));
        headerBox.addView(topSpacer);
        headerBox.addView(buildTopActions(), new LinearLayout.LayoutParams(-1, -2));
        followingSortPill = new TextView(activity);
        followingSortPill.setTextSize(12);
        followingSortPill.setTypeface(Fonts.openSans(activity, true));
        followingSortPill.setPadding(dp(12), dp(6), dp(12), dp(6));
        followingSortPill.setVisibility(View.GONE);
        followingSortPill.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                followingRanked = !followingRanked;
                updateFollowingSortPill();
                applyGraphqlHome();
            }
        });
        LinearLayout.LayoutParams sortLp = new LinearLayout.LayoutParams(-2, -2);
        sortLp.topMargin = dp(8);
        sortLp.leftMargin = dp(16);
        headerBox.addView(followingSortPill, sortLp);
        listView.addHeaderView(headerBox);
        loadMoreErrorView = new ErrorRetryView(activity, theme,
                HarpyI18n.t("timeline.load_more_failed", "couldn't load more posts"),
                new Runnable() {
                    @Override
                    public void run() {
                        retryLoadMore();
                    }
                });
        loadMoreErrorView.setVisibility(View.GONE);
        listView.addFooterView(loadMoreErrorView, null, false);
        adapter = new TweetListAdapter();
        listView.setAdapter(adapter);
        listView.setOnScrollListener(new AbsListView.OnScrollListener() {
            @Override
            public void onScrollStateChanged(AbsListView view, int scrollState) {
                if (scrollState == AbsListView.OnScrollListener.SCROLL_STATE_FLING) {
                    InlineMediaPlayer.pauseAll();
                }
            }

            @Override
            public void onScroll(AbsListView view, int firstVisible, int visibleCount,
                                 int totalCount) {
                onScrolled(view, firstVisible, visibleCount, totalCount);
            }
        });
        pullRefresh = new HarpyPullToRefreshLayout(activity, theme);
        pullRefresh.setTopOffsetPx(topInsetPx);
        pullRefresh.setScrollTarget(listView);
        pullRefresh.setOnRefreshListener(new HarpyPullToRefreshLayout.OnRefreshListener() {
            @Override
            public void onRefresh() {
                userPulledRefresh = true;
                refreshHome();
            }
        });
        pullRefresh.addView(listView, new FrameLayout.LayoutParams(-1, -1));
        root.addView(pullRefresh, new FrameLayout.LayoutParams(-1, -1));

        loadingOverlay = buildLoadingOverlay();
        root.addView(loadingOverlay, new FrameLayout.LayoutParams(-1, -1));

        emptyBox = new LinearLayout(activity);
        emptyBox.setOrientation(LinearLayout.VERTICAL);
        emptyBox.setGravity(Gravity.CENTER);
        emptyBox.setVisibility(View.GONE);
        emptyText = new TextView(activity);
        emptyText.setText(HarpyI18n.t("timeline.empty", "no tweets found"));
        emptyText.setTextColor(theme.subtext);
        emptyText.setTextSize(20 + theme.fontDelta);
        emptyText.setTypeface(Fonts.comfortaaLight(activity));
        emptyText.setGravity(Gravity.CENTER);
        emptyBox.addView(emptyText);
        changeFilterButton = new TextView(activity);
        changeFilterButton.setText(HarpyI18n.t("timeline.change_filter", "change filter"));
        changeFilterButton.setTextColor(theme.accent);
        changeFilterButton.setTextSize(16 + theme.fontDelta);
        changeFilterButton.setTypeface(Fonts.comfortaaLight(activity));
        changeFilterButton.setGravity(Gravity.CENTER);
        changeFilterButton.setPadding(dp(16), dp(8), dp(16), dp(8));
        changeFilterButton.setVisibility(View.GONE);
        changeFilterButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                host.openFilter();
            }
        });
        LinearLayout.LayoutParams changeParams =
                new LinearLayout.LayoutParams(-2, -2);
        changeParams.topMargin = dp(16);
        changeParams.gravity = Gravity.CENTER_HORIZONTAL;
        changeFilterButton.setLayoutParams(changeParams);
        emptyBox.addView(changeFilterButton);

        searchFilterButton = new TextView(activity);
        searchFilterButton.setText(HarpyI18n.t("timeline.search_with_filter",
                "search matching tweets"));
        searchFilterButton.setTextColor(theme.onPrimary);
        searchFilterButton.setTextSize(14 + theme.fontDelta);
        searchFilterButton.setTypeface(Fonts.comfortaa(activity, false));
        searchFilterButton.setGravity(Gravity.CENTER);
        searchFilterButton.setPadding(dp(20), dp(10), dp(20), dp(10));
        GradientDrawable sfBg = new GradientDrawable();
        sfBg.setColor(theme.accent);
        sfBg.setCornerRadius(dp(16));
        searchFilterButton.setBackground(sfBg);
        searchFilterButton.setVisibility(View.GONE);
        HarpyA11y.button(searchFilterButton, HarpyI18n.t("timeline.search_with_filter",
                "search matching tweets"));
        searchFilterButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String query = (filterState != null ? filterState.toSearchQuery() : "");
                if (!query.isEmpty() && activity instanceof HarpyActivity) {
                    ((HarpyActivity) activity).onOpenTweetSearch(query);
                }
            }
        });
        LinearLayout.LayoutParams sfParams = new LinearLayout.LayoutParams(-2, -2);
        sfParams.topMargin = dp(12);
        sfParams.gravity = Gravity.CENTER_HORIZONTAL;
        emptyBox.addView(searchFilterButton, sfParams);

        root.addView(emptyBox, new FrameLayout.LayoutParams(-1, -1));

        scrollTopPill = new LinearLayout(activity);
        scrollTopPill.setOrientation(LinearLayout.HORIZONTAL);
        scrollTopPill.setGravity(Gravity.CENTER_VERTICAL);
        scrollTopPill.setPadding(dp(16), dp(12), dp(16), dp(12));
        GradientDrawable pillBg = new GradientDrawable();
        pillBg.setColor(theme.alternateCard);
        pillBg.setCornerRadius(dp(12));
        scrollTopPill.setBackground(pillBg);
        scrollTopIcon = HarpyIcons.create(
                activity, HarpyIcons.Icon.CHEVRONS_UP, dp(18), theme.text);
        scrollTopPill.addView(scrollTopIcon, new LinearLayout.LayoutParams(dp(18), dp(18)));
        scrollTopText = new TextView(activity);
        scrollTopText.setTextSize(16 + theme.fontDelta);
        scrollTopText.setTypeface(Fonts.comfortaaLight(activity));
        scrollTopText.setTextColor(theme.text);
        LinearLayout.LayoutParams textLp = new LinearLayout.LayoutParams(-2, -2);
        textLp.leftMargin = dp(8);
        scrollTopPill.addView(scrollTopText, textLp);
        scrollTopPill.setVisibility(View.GONE);
        scrollTopPill.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (listView != null) {
                    int first = listView.getFirstVisiblePosition();
                    if (first > visibleScreenCount() * 5) {
                        listView.setSelection(0);
                    } else {
                        listView.smoothScrollToPosition(0);
                    }
                }
            }
        });
        FrameLayout.LayoutParams pillParams =
                new FrameLayout.LayoutParams(-2, dp(52));
        pillParams.gravity = Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL;
        pillParams.bottomMargin = dp(16);
        root.addView(scrollTopPill, pillParams);

        newPostsPill = new TextView(activity);
        newPostsPill.setTextSize(13);
        newPostsPill.setTypeface(Fonts.comfortaa(activity, true));
        newPostsPill.setTextColor(theme.onPrimary);
        newPostsPill.setPadding(dp(16), dp(9), dp(16), dp(9));
        GradientDrawable npBg = new GradientDrawable();
        npBg.setColor(theme.primary);
        npBg.setCornerRadius(dp(20));
        newPostsPill.setBackground(npBg);
        newPostsPill.setElevation(dp(6));
        newPostsPill.setVisibility(View.GONE);
        newPostsPill.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                mergePendingNewPosts();
            }
        });
        FrameLayout.LayoutParams npParams = new FrameLayout.LayoutParams(-2, -2);
        npParams.gravity = Gravity.TOP | Gravity.CENTER_HORIZONTAL;
        npParams.topMargin = topInsetPx + dp(12);
        root.addView(newPostsPill, npParams);

        rootView = root;
        if (typeFilter == null) {
            List<TweetModel> cachedHome = TweetCache.load(activity);
            if (!cachedHome.isEmpty() && adapter != null && adapter.getCount() == 0) {
                graphqlHomeModels.clear();
                graphqlHomeModels.addAll(cachedHome);
                applyGraphqlHome();
            }
            if (HarpyBackend.isReady()) {
                fetchGraphqlHome(null);
            } else if (adapter == null || adapter.getCount() == 0) {
                loadedOnce = true;
                updatePlaceholderState(true);
            }
        }
        return rootView;
    }

    private int visibleScreenCount() {
        return listView != null ? Math.max(1, listView.getLastVisiblePosition()
                - listView.getFirstVisiblePosition() + 1) : 1;
    }

    private void setFollowingFeed(boolean following) {
        if (followingFeed == following) return;
        followingFeed = following;
        followingRanked = false;
        pendingNewPosts.clear();
        updateNewPostsPill();
        updateFollowingSortPill();
        graphqlHomeModels.clear();
        homeNextCursor = "";
        hideLoadMoreError();
        lastLoadOlderCount = -1;
        loadedOnce = false;
        if (adapter != null) {
            adapter.submit(java.util.Collections.<TweetModel>emptyList());
        }
        if (listView != null) listView.setSelection(0);
        fetchGraphqlHome(null);
    }

    private View buildTopActions() {
        LinearLayout row = topActions.createRow();
        row.setPadding(0, dp(8), 0, 0);
        return row;
    }

    private List<PageAction> buildPageActions() {
        boolean filterActive = filterState != null && filterState.isActive();
        List<PageAction> actions = new ArrayList<>();
        actions.add(new PageAction(HarpyIcons.Icon.REFRESH,
                HarpyI18n.t("common.refresh", "refresh"), false, false, new Runnable() {
            @Override
            public void run() {
                refreshHome();
            }
        }));
        if (mentionsMode) return actions;
        actions.add(new PageAction(HarpyIcons.Icon.FEATHER,
                HarpyI18n.t("fab.compose", "compose"), false, true, new Runnable() {
            @Override
            public void run() {
                host.openComposer();
            }
        }));
        actions.add(new PageAction(HarpyIcons.Icon.FILTER, HarpyIcons.Icon.FILTER_FILLED,
                HarpyI18n.t("fab.filter", "filter"), filterActive, true, new Runnable() {
            @Override
            public void run() {
                host.openFilter();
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
        return filterState != null && filterState.isActive();
    }

    @Override
    public void onTopActionsModeChanged(boolean floating) {
        topActions.setFloatingMode(!mentionsMode && floating);
    }

    @Override
    public void onShow() {
        topActions.notifyChanged();
    }

    @Override
    public void onFilterStateChanged() {
        if (destroyed) return;
        filterState = FilterState.current;
        if (adapter != null && !graphqlHomeActive) {
            adapter.notifyDataSetChanged();
        }
        topActions.notifyChanged();
    }

    private void onScrolled(AbsListView view, int firstVisible, int visibleCount,
                            int totalCount) {
        if (totalCount > 0 && firstVisible + visibleCount >= totalCount - 3
                && lastLoadOlderCount != totalCount) {
            lastLoadOlderCount = totalCount;
            if (typeFilter == null && graphqlHomeActive) {
                if (!loadingMoreHome && homeNextCursor != null
                        && !homeNextCursor.isEmpty()) {
                    fetchGraphqlHome(homeNextCursor);
                }
            }
        }
        int top = 0;
        if (view.getChildCount() > 0 && view.getChildAt(0) != null) {
            top = view.getChildAt(0).getTop();
        }
        int dy = 0;
        if (lastFirstVisible == -1) {
            lastFirstVisible = firstVisible;
            lastFirstTop = top;
        } else if (firstVisible == lastFirstVisible) {
            dy = lastFirstTop - top;
        } else {
            dy = firstVisible > lastFirstVisible ? dp(12) : -dp(12);
        }
        lastFirstVisible = firstVisible;
        lastFirstTop = top;
        if (dy != 0) lastScrollUp = dy < 0;

        if (firstVisible <= 0) {
            scrollAccum = 0;
            lastScrollUp = false;
            setAppBarHidden(false);
        } else if (hideAppBarEnabled) {
            if ((dy > 0 && scrollAccum < 0) || (dy < 0 && scrollAccum > 0)) {
                scrollAccum = 0;
            }
            scrollAccum += dy;
            if (!appBarHidden && scrollAccum > dp(15)) {
                scrollAccum = 0;
                setAppBarHidden(true);
            } else if (appBarHidden && scrollAccum < -dp(15)) {
                scrollAccum = 0;
                setAppBarHidden(false);
            }
        }
        int headers = listView.getHeaderViewsCount();
        int itemPos = Math.max(0, firstVisible - headers);
        boolean showTop = lastScrollUp && visibleCount > 0 && itemPos >= visibleCount;
        if (scrollTopPill != null) {
            if (scrollTopText != null) scrollTopText.setText(String.valueOf(itemPos + 1));
            if (showTop && scrollTopPill.getVisibility() != View.VISIBLE) {
                scrollTopPill.animate().cancel();
                scrollTopPill.setVisibility(View.VISIBLE);
                scrollTopPill.setAlpha(0f);
                scrollTopPill.setTranslationY(dp(16));
                scrollTopPill.animate().alpha(1f).translationY(0f).setDuration(250).start();
            } else if (!showTop && scrollTopPill.getVisibility() == View.VISIBLE) {
                scrollTopPill.animate().cancel();
                scrollTopPill.animate().alpha(0f).translationY(dp(16)).setDuration(250)
                        .withEndAction(new Runnable() {
                            @Override
                            public void run() {
                                if (scrollTopPill != null) {
                                    scrollTopPill.setVisibility(View.GONE);
                                }
                            }
                        }).start();
            }
        }
    }

    private void setAppBarHidden(boolean hidden) {
        if (appBarHidden == hidden) return;
        appBarHidden = hidden;
        host.setAppBarHidden(hidden);
    }

    /** Renders already-converted models (disk cache) without touching the host items. */
    void submitModels(List<TweetModel> cached) {
        if (destroyed || adapter == null) return;
        java.util.Set<String> hiddenIds = readHiddenTweetIds();
        ArrayList<TweetModel> models = new ArrayList<>();
        for (TweetModel model : cached) {
            if (model.promoted && hidePromoted) continue;
            if (hiddenIds.contains(String.valueOf(model.tweetId))) continue;
            if (filterState != null && filterState.shouldHide(model)) continue;
            models.add(model);
        }
        adapter.submit(models);
        loadedOnce = true;
        updatePlaceholderState(models.isEmpty());
        if (typeFilter == null) host.onModelsChanged(adapter.snapshot());
    }

    private java.util.Set<String> readHiddenTweetIds() {
        try {
            android.content.SharedPreferences prefs =
                    activity.getSharedPreferences("f4t_harpy", android.content.Context.MODE_PRIVATE);
            java.util.Set<String> s = prefs.getStringSet("hiddenTweetIds", null);
            return s != null ? s : java.util.Collections.<String>emptySet();
        } catch (Throwable ignored) {
            return java.util.Collections.emptySet();
        }
    }

    private void updateNewPostsPill() {
        if (newPostsPill == null) return;
        if (pendingNewPosts.isEmpty()) {
            newPostsPill.setVisibility(View.GONE);
            return;
        }
        newPostsPill.setText(HarpyI18n.tf("timeline.new_posts_pill",
                "↑ %d new posts", Integer.valueOf(pendingNewPosts.size())));
        newPostsPill.setVisibility(View.VISIBLE);
    }

    private void mergePendingNewPosts() {
        if (pendingNewPosts.isEmpty()) return;
        List<TweetModel> merged = new ArrayList<>(pendingNewPosts.size() + graphqlHomeModels.size());
        merged.addAll(pendingNewPosts);
        merged.addAll(graphqlHomeModels);
        pendingNewPosts.clear();
        updateNewPostsPill();
        graphqlHomeModels.clear();
        graphqlHomeModels.addAll(merged);
        applyGraphqlHome();
        if (listView != null) listView.smoothScrollToPosition(0);
    }

    private void updateFollowingSortPill() {
        if (followingSortPill == null) return;
        if (!followingFeed) {
            followingSortPill.setVisibility(View.GONE);
            return;
        }
        followingSortPill.setVisibility(View.VISIBLE);
        followingSortPill.setText(followingRanked
                ? HarpyI18n.t("timeline.sort_ranked", "sort: ranked")
                : HarpyI18n.t("timeline.sort_latest", "sort: latest"));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(followingRanked ? theme.primary : theme.card);
        bg.setCornerRadius(dp(10));
        followingSortPill.setBackground(bg);
        followingSortPill.setTextColor(followingRanked ? theme.onPrimary : theme.subtext);
    }

    private void updatePlaceholderState(boolean empty) {
        if (loadingOverlay != null) {
            loadingOverlay.setVisibility(loadedOnce ? View.GONE : View.VISIBLE);
        }
        if (emptyBox != null) {
            emptyBox.setVisibility(loadedOnce && empty ? View.VISIBLE : View.GONE);
        }
        if (changeFilterButton != null) {
            boolean filterActive = filterState != null && filterState.isActive();
            changeFilterButton.setVisibility(filterActive ? View.VISIBLE : View.GONE);
            if (searchFilterButton != null) {
                boolean canSearch = filterActive
                        && !(filterState != null ? filterState.toSearchQuery() : "").isEmpty();
                searchFilterButton.setVisibility(canSearch ? View.VISIBLE : View.GONE);
            }
        }
    }

    private View buildLoadingOverlay() {
        android.widget.ScrollView scroll = new android.widget.ScrollView(activity);
        loadingColumn = new LinearLayout(activity);
        loadingColumn.setOrientation(LinearLayout.VERTICAL);
        loadingColumn.setPadding(dp(16), topInsetPx + dp(8), dp(16), dp(16));
        scroll.addView(loadingColumn,
                new android.widget.ScrollView.LayoutParams(-1, -2));
        addLoadingCards();
        return scroll;
    }

    private void addLoadingCards() {
        if (loadingColumn == null) return;
        loadingColumn.removeAllViews();
        for (int i = 0; i < 6; i++) {
            View card = Shimmer.tweetPlaceholder(activity, theme);
            LinearLayout.LayoutParams params =
                    new LinearLayout.LayoutParams(-1, -2);
            if (i > 0) params.topMargin = dp(16);
            loadingColumn.addView(card, params);
        }
    }

    @Override
    public void onThemeChanged(HarpyTheme newTheme) {
        theme = newTheme;
        if (pullRefresh != null) pullRefresh.setTheme(theme);
        if (emptyText != null) emptyText.setTextColor(theme.subtext);
        if (changeFilterButton != null) {
            changeFilterButton.setTextColor(theme.accent);
        }
        addLoadingCards();
        topActions.setTheme(theme);
        if (loadMoreErrorView != null) loadMoreErrorView.applyTheme(theme);
        if (scrollTopPill != null) {
            GradientDrawable pillBg = new GradientDrawable();
            pillBg.setColor(theme.alternateCard);
            pillBg.setCornerRadius(dp(12));
            scrollTopPill.setBackground(pillBg);
            if (scrollTopIcon != null) HarpyIcons.setColor(scrollTopIcon, theme.text);
            if (scrollTopText != null) scrollTopText.setTextColor(theme.text);
        }
        if (adapter != null) adapter.notifyDataSetChanged();
    }

    @Override
    public void onWindowSizeChanged(HarpyLayout layout) {
        if (adapter != null) adapter.notifyDataSetChanged();
        if (listView != null) listView.requestLayout();
    }

    @Override
    public boolean supportsDetail() {
        return true;
    }

    private long selectedDetailTweetId;

    @Override
    public void setSelectedDetailTweetId(long tweetId) {
        long next = tweetId > 0 ? tweetId : 0L;
        if (selectedDetailTweetId == next) return;
        selectedDetailTweetId = next;
        if (adapter != null) adapter.notifyDataSetChanged();
    }

    @Override
    public void onDestroy() {
        destroyed = true;
    }

    // ---- TweetCardView.Listener ----

    @Override
    public void onOpenTweet(TweetModel model) {
        host.openTweetDetail(model);
    }

    @Override
    public void onOpenAuthor(TweetModel model) {
        if (model != null && model.authorHandle != null && !model.authorHandle.isEmpty()
                && activity instanceof HarpyActivity) {
            ((HarpyActivity) activity).openMiniProfile(
                    model.authorHandle, model.authorName, model.avatarUrl, model.authorId);
            return;
        }
        host.openAuthor(model);
    }

    @Override
    public void onMediaClick(TweetModel model, int index) {
        NavIntents.openMedia(activity, model, index);
    }

    @Override
    public void onMediaLongClick(TweetModel model, int index) {
        if (index >= 0 && index < model.mediaUrls.size()) {
            MediaActionsSheet.show(activity, theme, model.mediaUrls.get(index));
        }
    }

    @Override
    public void onLike(TweetModel model) {
        if (model == null) return;
        model.liked = !model.liked;
        if (model.likeCount >= 0) {
            model.likeCount += model.liked ? 1 : -1;
            if (model.likeCount < 0) model.likeCount = 0;
        }
        PostActions.setLiked(model, model.liked, new Runnable() {
            @Override
            public void run() {
                if (adapter != null) adapter.notifyDataSetChanged();
            }
        });
        if (adapter != null) adapter.notifyDataSetChanged();
    }

    @Override
    public void onReply(TweetModel model) {
        host.openReply(model);
    }

    @Override
    public void onRetweetMenu(final TweetModel model, View anchor) {
        RetweetPopup.show(anchor, theme, model, new RetweetPopup.Listener() {
            @Override
            public void onRetweetToggled(TweetModel clicked) {
                if (adapter != null) adapter.notifyDataSetChanged();
            }

            @Override
            public void onQuote(TweetModel clicked) {
                host.openQuote(clicked);
            }

            @Override
            public void onViewRetweeters(TweetModel clicked) {
                host.openRetweeters(clicked);
            }
        });
    }

    @Override
    public void onMore(TweetModel model) {
        TweetActionsSheet.show(activity, theme, model, new TweetActionsSheet.Listener() {
            @Override
            public void onReply(TweetModel clicked) {
                host.openReply(clicked);
            }

            @Override
            public void onQuote(TweetModel clicked) {
                host.openQuote(clicked);
            }

            @Override
            public void onDeleted(TweetModel clicked) {
                onTweetHiddenLocally(clicked);
            }
        });
    }

    @Override
    public void onTranslate(final TweetModel model) {
        if (model == null) return;
        if (!model.translatedText.isEmpty()) {
            model.translatedText = "";
            model.translatedFromLang = "";
            if (adapter != null) adapter.notifyDataSetChanged();
            return;
        }
        Translator.fetch(model.tweetId, model.text, new BackendTypes.Callback<BackendTypes.TranslationResult>() {
                    @Override
                    public void onSuccess(final BackendTypes.TranslationResult result) {
                        if (destroyed) return;
                        activity.runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                if (destroyed) return;
                                if (result != null && !result.text.isEmpty()) {
                                    model.translatedText = result.text;
                                    model.translatedFromLang = result.sourceLanguage;
                                    if (adapter != null) adapter.notifyDataSetChanged();
                                } else {
                                    HarpyToast.show(activity, theme,
                                            HarpyI18n.t("tweet.translate_failed",
                                                    "translation unavailable"),
                                            false);
                                }
                            }
                        });
                    
                    }

                    @Override
                    public void onError(BackendTypes.Error err) {
                        final BackendTypes.TranslationResult result = null;

                        if (destroyed) return;
                        activity.runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                if (destroyed) return;
                                if (result != null && !result.text.isEmpty()) {
                                    model.translatedText = result.text;
                                    model.translatedFromLang = result.sourceLanguage;
                                    if (adapter != null) adapter.notifyDataSetChanged();
                                } else {
                                    HarpyToast.show(activity, theme,
                                            HarpyI18n.t("tweet.translate_failed",
                                                    "translation unavailable"),
                                            false);
                                }
                            }
                        });
                    
                    }
                });
    }

    private int dp(float value) {
        return HarpySpacing.dp(activity, value);
    }

    private final class TweetListAdapter extends android.widget.BaseAdapter {

        private final List<TweetModel> models = new ArrayList<>();

        void submit(List<TweetModel> newModels) {
            models.clear();
            models.addAll(newModels);
            notifyDataSetChanged();
        }

        List<TweetModel> snapshot() {
            return new ArrayList<>(models);
        }

        @Override
        public int getCount() {
            return models.size();
        }

        @Override
        public TweetModel getItem(int position) {
            return models.get(position);
        }

        @Override
        public long getItemId(int position) {
            TweetModel model = models.get(position);
            return model.tweetId != 0 ? model.tweetId : position;
        }

        @Override
        public boolean hasStableIds() {
            return true;
        }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            TweetCardView card;
            if (convertView instanceof TweetCardView) {
                card = (TweetCardView) convertView;
            } else {
                card = new TweetCardView(parent.getContext(), theme, TimelinePage.this);
                card.setLayoutParams(new AbsListView.LayoutParams(-1, -2));
            }
            card.setTheme(theme);
            TweetModel item = models.get(position);
            card.bind(item);
            card.setDetailSelected(selectedDetailTweetId > 0 && item != null
                    && item.tweetId == selectedDetailTweetId);
            return card;
        }
    }
}
