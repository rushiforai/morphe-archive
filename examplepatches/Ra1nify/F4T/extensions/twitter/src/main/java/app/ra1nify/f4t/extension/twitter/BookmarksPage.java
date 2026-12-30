package app.ra1nify.f4t.extension.twitter;

import android.app.Activity;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.InputType;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.InputMethodManager;
import android.widget.BaseAdapter;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import app.ra1nify.f4t.extension.twitter.backend.HarpyBackend;
import app.ra1nify.f4t.extension.twitter.backend.BackendTypes;
import app.ra1nify.f4t.extension.twitter.backend.BackendServices;

/**
 * Harpy-styled Bookmarks & Likes page (mirrors stock X's History dual-tab structure).
 *
 * Bookmarks tab consumes BOOKMARKS / BOOKMARK_COLLECTION / BOOKMARK_SEARCH streams;
 * Likes tab consumes USER_PROFILE_FAVS. Includes a collapsible local search bar for
 * instant filtering across captured items, full TweetCardView interactions, shimmer
 * loading, and an honest empty state with Open in X fallback.
 */
final class BookmarksPage implements HarpyPage, TweetCardView.Listener {

    interface Host {
        void onBookmarksBack();

        void openTweetDetail(TweetModel model);

        void openAuthor(TweetModel model);

        void openReply(TweetModel model);

        void openQuote(TweetModel model);

        void openRetweeters(TweetModel model);
    }

    private static final String BOOKMARKS_URL = "https://x.com/i/bookmarks";
    private static final long SKELETON_DELAY_MS = 1000L;
    private static final int SKELETON_CARDS = 6;

    private final Activity activity;
    private final Host host;
    private final int topInsetPx;
    private HarpyTheme theme;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private final List<TweetModel> bookmarkModels = new ArrayList<>();
    private final List<TweetModel> likeModels = new ArrayList<>();

    private boolean showLikes;
    private boolean searchVisible;
    private String searchQuery = "";
    private final List<TweetModel> bookmarkSearchModels = new ArrayList<>();
    private String bookmarkSearchCursor = "";
    private boolean bookmarkSearchLoading;
    private boolean bookmarkSearchError;
    private int bookmarkSearchGeneration;
    private final Runnable bookmarkSearchTask = new Runnable() {
        @Override
        public void run() {
            if (destroyed) return;
            runBookmarkSearch(false);
        }
    };
    private boolean loading = true;
    private boolean loadingMore;
    private boolean clearingBookmarks;
    private boolean cancelClearingBookmarks;
    private String activeFolderId;
    private final List<BackendTypes.BookmarkCollection> serverCollections = new ArrayList<>();
    private boolean serverCollectionsLoaded;
    private boolean fetchingCollections;
    private final List<TweetModel> collectionModels = new ArrayList<>();
    private String collectionNextCursor = "";
    private boolean collectionLoading;
    private boolean collectionError;
    private int collectionGeneration;
    private String bookmarkNextCursor = "";
    private String likeNextCursor = "";
    private volatile boolean destroyed;

    private LinearLayout rootView;
    private HarpyPullToRefreshLayout pullRefresh;
    private TextView bookmarksTab;
    private TextView likesTab;
    private HorizontalScrollView folderStripScroll;
    private LinearLayout folderStripRow;
    private FrameLayout searchBarWrap;
    private EditText searchInput;
    private View clearButton;
    private GradientDrawable unfocusedBg;
    private GradientDrawable focusedBg;
    private ListView listView;
    private TweetAdapter adapter;
    private LinearLayout loadingColumn;
    private LinearLayout emptyBox;
    private TextView emptyText;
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

    BookmarksPage(Activity activity, Host host, HarpyTheme theme, int topInsetPx) {
        this.activity = activity;
        this.host = host;
        this.theme = theme;
        this.topInsetPx = topInsetPx;
        this.topActions = new PageTopActions(activity, theme, "bookmarks",
                new PageTopActions.Provider() {
                    @Override
                    public List<PageAction> actions() {
                        return buildPageActions();
                    }
                });
    }

    private List<PageAction> buildPageActions() {
        List<PageAction> actions = new ArrayList<>();
        if (!showLikes) {
            actions.add(new PageAction(HarpyIcons.Icon.DELETE,
                    HarpyI18n.t("common.clear", "clear"), false, false, new Runnable() {
                @Override
                public void run() {
                    onClearClicked();
                }
            }));
        }
        actions.add(new PageAction(HarpyIcons.Icon.REFRESH,
                HarpyI18n.t("common.refresh", "refresh"), false, false, new Runnable() {
            @Override
            public void run() {
                triggerRefresh();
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
    }

    @Override
    public View onCreateView() {
        if (rootView != null) return rootView;
        rootView = new LinearLayout(activity);
        rootView.setOrientation(LinearLayout.VERTICAL);
        buildContent();

        startSkeletonCycle();
        fetchBookmarksViaGraphql();
        fetchBookmarkCollections();
        fetchFavoritesViaGraphql();
        return rootView;
    }

    private void fetchFavoritesViaGraphql() {
        if (!HarpyBackend.isReady()) return;
        final UserModel current = HarpyAccount.getCurrentUser();
        if (current == null) return;
        if (current.id != null && !current.id.isEmpty()) {
            HarpyBackend.get().timelines().fetchTimeline(BackendServices.TimelineKind.USER_LIKES, current.id, null, new BackendTypes.Callback<BackendTypes.PageResult<TweetModel>>() {
                    @Override
                    public void onSuccess(final BackendTypes.PageResult<TweetModel> page) {
                            if (destroyed) return;
                            activity.runOnUiThread(new Runnable() {
                                @Override
                                public void run() {
                                    if (destroyed) return;
                                    if (true && !false) {
                                        likeNextCursor = page.bottomCursor;
                                        if (!page.items.isEmpty()) {
                                            likeModels.clear();
                                            likeModels.addAll(page.items);
                                        }
                                    }
                                    loading = false;
                                    if (pullRefresh != null) pullRefresh.setRefreshing(false);
                                    handler.removeCallbacks(finishSkeletonTask);
                                    applyState();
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
                                    if (false && !true) {
                                        likeNextCursor = "";
                                        if (!java.util.Collections.<TweetModel>emptyList().isEmpty()) {
                                            likeModels.clear();
                                            likeModels.addAll(java.util.Collections.<TweetModel>emptyList());
                                        }
                                    }
                                    loading = false;
                                    if (pullRefresh != null) pullRefresh.setRefreshing(false);
                                    handler.removeCallbacks(finishSkeletonTask);
                                    applyState();
                                }
                            });
                        
                    }
                });
            return;
        }
        if (current.screenName != null && !current.screenName.isEmpty()) {
            HarpyBackend.get().users().fetchByScreenName(current.screenName, new BackendTypes.Callback<UserModel>() {
                    @Override
                    public void onSuccess(UserModel resolved) {
                            if (destroyed || resolved == null || resolved.id.isEmpty()) {
                                activity.runOnUiThread(new Runnable() {
                                    @Override
                                    public void run() {
                                        if (destroyed) return;
                                        loading = false;
                                        if (pullRefresh != null) pullRefresh.setRefreshing(false);
                                        handler.removeCallbacks(finishSkeletonTask);
                                        applyState();
                                    }
                                });
                                return;
                            }
                            HarpyAccount.cacheProfile(resolved);
                            fetchFavoritesViaGraphql();
                        
                    }

                    @Override
                    public void onError(BackendTypes.Error err) {
                        final UserModel resolved = null;

                            if (destroyed || resolved == null || resolved.id.isEmpty()) {
                                activity.runOnUiThread(new Runnable() {
                                    @Override
                                    public void run() {
                                        if (destroyed) return;
                                        loading = false;
                                        if (pullRefresh != null) pullRefresh.setRefreshing(false);
                                        handler.removeCallbacks(finishSkeletonTask);
                                        applyState();
                                    }
                                });
                                return;
                            }
                            HarpyAccount.cacheProfile(resolved);
                            fetchFavoritesViaGraphql();
                        
                    }
                });
        }
    }

    private void fetchBookmarksViaGraphql() {
        if (!HarpyBackend.isReady()) return;
        HarpyBackend.get().timelines().fetchTimeline(BackendServices.TimelineKind.BOOKMARKS, null, null, new BackendTypes.Callback<BackendTypes.PageResult<TweetModel>>() {
                    @Override
                    public void onSuccess(final BackendTypes.PageResult<TweetModel> page) {
                        if (destroyed) return;
                        activity.runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                if (destroyed) return;
                                if (true && !false) {
                                    bookmarkNextCursor = page.bottomCursor;
                                    if (!page.items.isEmpty()) {
                                        bookmarkModels.clear();
                                        bookmarkModels.addAll(page.items);
                                    }
                                }
                                loading = false;
                                if (pullRefresh != null) pullRefresh.setRefreshing(false);
                                handler.removeCallbacks(finishSkeletonTask);
                                applyState();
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
                                if (false && !true) {
                                    bookmarkNextCursor = "";
                                    if (!java.util.Collections.<TweetModel>emptyList().isEmpty()) {
                                        bookmarkModels.clear();
                                        bookmarkModels.addAll(java.util.Collections.<TweetModel>emptyList());
                                    }
                                }
                                loading = false;
                                if (pullRefresh != null) pullRefresh.setRefreshing(false);
                                handler.removeCallbacks(finishSkeletonTask);
                                applyState();
                            }
                        });
                    
                    }
                });
    }

    private void fetchBookmarkCollections() {
        if (!HarpyBackend.isReady() || fetchingCollections) return;
        fetchingCollections = true;
        HarpyBackend.get().tweets().fetchBookmarkCollections(null, null,
                new BackendTypes.Callback<BackendTypes.PageResult<BackendTypes.BookmarkCollection>>() {
                    @Override
                    public void onSuccess(
                            final BackendTypes.PageResult<BackendTypes.BookmarkCollection> page) {
                        if (destroyed) return;
                        activity.runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                fetchingCollections = false;
                                if (destroyed) return;
                                serverCollections.clear();
                                if (page != null && page.items != null) {
                                    for (BackendTypes.BookmarkCollection col : page.items) {
                                        if (col != null && col.id != null && !col.id.isEmpty()
                                                && col.name != null && !col.name.isEmpty()) {
                                            serverCollections.add(col);
                                        }
                                    }
                                }
                                serverCollectionsLoaded = true;
                                rebuildFolderStrip();
                                applyState();
                            }
                        });
                    }

                    @Override
                    public void onError(BackendTypes.Error err) {
                        if (destroyed) return;
                        activity.runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                fetchingCollections = false;
                            }
                        });
                    }
                });
    }

    private void fetchBookmarkCollectionTimeline(final String collectionId, final boolean loadMore) {
        if (!HarpyBackend.isReady() || collectionId == null || collectionId.isEmpty()) return;
        if (loadMore) {
            if (loadingMore || collectionNextCursor == null || collectionNextCursor.isEmpty()) {
                return;
            }
            loadingMore = true;
        } else {
            collectionLoading = true;
            collectionError = false;
            collectionNextCursor = "";
        }
        final int generation = loadMore ? collectionGeneration : ++collectionGeneration;
        applyState();
        HarpyBackend.get().tweets().fetchBookmarkCollectionTimeline(
                collectionId, loadMore ? collectionNextCursor : null,
                new BackendTypes.Callback<BackendTypes.PageResult<TweetModel>>() {
                    @Override
                    public void onSuccess(final BackendTypes.PageResult<TweetModel> page) {
                        if (destroyed) return;
                        activity.runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                if (destroyed || generation != collectionGeneration
                                        || !collectionId.equals(activeFolderId)) {
                                    return;
                                }
                                loadingMore = false;
                                collectionLoading = false;
                                collectionError = false;
                                if (pullRefresh != null) pullRefresh.setRefreshing(false);
                                collectionNextCursor = page != null && page.bottomCursor != null
                                        ? page.bottomCursor : "";
                                if (loadMore) {
                                    appendUnique(collectionModels, page != null ? page.items : null);
                                } else {
                                    collectionModels.clear();
                                    if (page != null && page.items != null) {
                                        collectionModels.addAll(page.items);
                                    }
                                }
                                applyState();
                            }
                        });
                    }

                    @Override
                    public void onError(BackendTypes.Error err) {
                        if (destroyed) return;
                        activity.runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                if (destroyed || generation != collectionGeneration
                                        || !collectionId.equals(activeFolderId)) {
                                    return;
                                }
                                loadingMore = false;
                                collectionLoading = false;
                                collectionError = true;
                                if (pullRefresh != null) pullRefresh.setRefreshing(false);
                                applyState();
                            }
                        });
                    }
                });
    }

    private void loadMore() {
        if (loadingMore || !HarpyBackend.isReady()) return;
        if (!showLikes && activeFolderId != null && isServerCollection(activeFolderId)) {
            fetchBookmarkCollectionTimeline(activeFolderId, true);
            return;
        }
        if (!showLikes && !searchQuery.isEmpty() && activeFolderId == null) {
            runBookmarkSearch(true);
            return;
        }
        if (showLikes) {
            if (likeNextCursor == null || likeNextCursor.isEmpty()) return;
            final UserModel current = HarpyAccount.getCurrentUser();
            if (current == null || current.id == null || current.id.isEmpty()) return;
            loadingMore = true;
            HarpyBackend.get().timelines().fetchTimeline(BackendServices.TimelineKind.USER_LIKES, current.id, likeNextCursor, new BackendTypes.Callback<BackendTypes.PageResult<TweetModel>>() {
                    @Override
                    public void onSuccess(final BackendTypes.PageResult<TweetModel> page) {
                            if (destroyed) return;
                            activity.runOnUiThread(new Runnable() {
                                @Override
                                public void run() {
                                    loadingMore = false;
                                    if (destroyed || false || false) return;
                                    likeNextCursor = page.bottomCursor;
                                    appendUnique(likeModels, page.items);
                                    applyState();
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
                                    likeNextCursor = "";
                                    appendUnique(likeModels, java.util.Collections.<TweetModel>emptyList());
                                    applyState();
                                }
                            });
                        
                    }
                });
            return;
        }
        if (bookmarkNextCursor == null || bookmarkNextCursor.isEmpty()) return;
        loadingMore = true;
        HarpyBackend.get().timelines().fetchTimeline(BackendServices.TimelineKind.BOOKMARKS, null, bookmarkNextCursor, new BackendTypes.Callback<BackendTypes.PageResult<TweetModel>>() {
                    @Override
                    public void onSuccess(final BackendTypes.PageResult<TweetModel> page) {
                        if (destroyed) return;
                        activity.runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                loadingMore = false;
                                if (destroyed || false || false) return;
                                bookmarkNextCursor = page.bottomCursor;
                                appendUnique(bookmarkModels, page.items);
                                applyState();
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
                                bookmarkNextCursor = "";
                                appendUnique(bookmarkModels, java.util.Collections.<TweetModel>emptyList());
                                applyState();
                            }
                        });
                    
                    }
                });
    }

    private static void appendUnique(List<TweetModel> target, List<TweetModel> incoming) {
        if (incoming == null) return;
        for (TweetModel model : incoming) {
            if (model == null) continue;
            boolean exists = false;
            for (TweetModel existing : target) {
                if (existing == null) continue;
                if (model.tweetId > 0 && existing.tweetId == model.tweetId) {
                    exists = true;
                    break;
                }
                if (model.entryId != null && !model.entryId.isEmpty()
                        && model.entryId.equals(existing.entryId)) {
                    exists = true;
                    break;
                }
            }
            if (!exists) target.add(model);
        }
    }

    private void buildContent() {
        topActions.clearContainers();
        rootView.removeAllViews();

        View topSpacer = new View(activity);
        rootView.addView(topSpacer, new LinearLayout.LayoutParams(-1, topInsetPx));

        LinearLayout headerWrap = new LinearLayout(activity);
        headerWrap.setOrientation(LinearLayout.VERTICAL);
        headerWrap.setPadding(dp(16), 0, dp(16), 0);
        headerWrap.addView(buildHeader(), topMarginParams(8));
        headerWrap.addView(buildCapsulesRow(), topMarginParams(12));
        headerWrap.addView(buildFolderStrip(), topMarginParams(10));
        headerWrap.addView(buildSearchBar(), topMarginParams(10));
        rootView.addView(headerWrap, new LinearLayout.LayoutParams(-1, -2));

        FrameLayout body = new FrameLayout(activity);

        listView = new ListView(activity);
        listView.setDivider(null);
        listView.setDividerHeight(0);
        listView.setCacheColorHint(Color.TRANSPARENT);
        listView.setSelector(android.R.color.transparent);
        listView.setClipToPadding(false);
        listView.setPadding(dp(16), dp(12), dp(16), dp(24));
        adapter = new TweetAdapter();
        listView.setAdapter(adapter);
        listView.setOnScrollListener(new android.widget.AbsListView.OnScrollListener() {
            @Override
            public void onScrollStateChanged(android.widget.AbsListView view, int scrollState) {
            }

            @Override
            public void onScroll(android.widget.AbsListView view, int firstVisible,
                                 int visibleCount, int totalCount) {
                if (totalCount > 0 && firstVisible + visibleCount >= totalCount - 3) {
                    loadMore();
                }
            }
        });
        body.addView(listView, new FrameLayout.LayoutParams(-1, -1));

        loadingColumn = new LinearLayout(activity);
        loadingColumn.setOrientation(LinearLayout.VERTICAL);
        loadingColumn.setPadding(dp(16), dp(12), dp(16), dp(24));
        for (int i = 0; i < SKELETON_CARDS; i++) {
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
            if (i > 0) lp.topMargin = dp(16);
            loadingColumn.addView(Shimmer.tweetPlaceholder(activity, theme), lp);
        }
        body.addView(loadingColumn, new FrameLayout.LayoutParams(-1, -1));

        emptyBox = buildEmptyBox();
        body.addView(emptyBox, new FrameLayout.LayoutParams(-1, -1));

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
        rootView.addView(pullRefresh, new LinearLayout.LayoutParams(-1, 0, 1f));
        restyleCapsules();
        rebuildFolderStrip();
        updateSearchVisibility();
    }

    private void runBookmarkSearch(final boolean loadMore) {
        if (!HarpyBackend.isReady() || searchQuery.isEmpty() || showLikes) return;
        if (loadMore) {
            if (loadingMore || bookmarkSearchCursor == null || bookmarkSearchCursor.isEmpty()) return;
            loadingMore = true;
        } else {
            bookmarkSearchLoading = true;
            bookmarkSearchError = false;
            bookmarkSearchCursor = "";
        }
        final int generation = loadMore ? bookmarkSearchGeneration : ++bookmarkSearchGeneration;
        final String query = searchQuery;
        applyState();
        HarpyBackend.get().search().searchBookmarks(query, loadMore ? bookmarkSearchCursor : null,
                new BackendTypes.Callback<BackendTypes.PageResult<TweetModel>>() {
                    @Override
                    public void onSuccess(final BackendTypes.PageResult<TweetModel> page) {
                        if (destroyed) return;
                        activity.runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                if (destroyed || generation != bookmarkSearchGeneration) return;
                                loadingMore = false;
                                bookmarkSearchLoading = false;
                                bookmarkSearchError = false;
                                if (pullRefresh != null) pullRefresh.setRefreshing(false);
                                bookmarkSearchCursor = page.bottomCursor;
                                if (loadMore) {
                                    appendUnique(bookmarkSearchModels, page.items);
                                } else {
                                    bookmarkSearchModels.clear();
                                    bookmarkSearchModels.addAll(page.items);
                                }
                                applyState();
                            }
                        });
                    }

                    @Override
                    public void onError(BackendTypes.Error err) {
                        if (destroyed) return;
                        activity.runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                if (destroyed || generation != bookmarkSearchGeneration) return;
                                loadingMore = false;
                                bookmarkSearchLoading = false;
                                bookmarkSearchError = true;
                                if (pullRefresh != null) pullRefresh.setRefreshing(false);
                                applyState();
                            }
                        });
                    }
                });
    }

    private void triggerRefresh() {
        if (!showLikes && activeFolderId != null && isServerCollection(activeFolderId)) {
            if (pullRefresh != null && adapter != null && adapter.getCount() > 0) {
                pullRefresh.setRefreshing(true);
            }
            fetchBookmarkCollectionTimeline(activeFolderId, false);
            fetchBookmarkCollections();
            return;
        }
        if (!showLikes && !searchQuery.isEmpty() && activeFolderId == null) {
            runBookmarkSearch(false);
            return;
        }
        boolean hasItems = adapter != null && adapter.getCount() > 0;
        if (pullRefresh != null && hasItems) {
            pullRefresh.setRefreshing(true);
        }
        if (HarpyBackend.isReady()) {
            if (!hasItems) startSkeletonCycle();
            if (showLikes) {
                fetchFavoritesViaGraphql();
            } else {
                fetchBookmarksViaGraphql();
                fetchBookmarkCollections();
            }
            return;
        }
        if (!hasItems) {
            startSkeletonCycle();
        }
    }

    private View buildHeader() {
        FrameLayout bar = new FrameLayout(activity);
        LinearLayout header = new LinearLayout(activity);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);

        ImageView back = HarpyIcons.create(activity,
                HarpyIcons.Icon.BACK_CHEVRON, dp(20), theme.text);
        back.setPadding(dp(10), dp(10), dp(10), dp(10));
        back.setLayoutParams(new LinearLayout.LayoutParams(dp(40), dp(40)));
        back.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                hideKeyboard();
                host.onBookmarksBack();
            }
        });
        header.addView(back);
        header.addView(new View(activity), new LinearLayout.LayoutParams(0, 1, 1f));

        View searchBtn = headerActionCard(HarpyIcons.Icon.SEARCH, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                searchVisible = !searchVisible;
                updateSearchVisibility();
                if (!searchVisible) {
                    searchQuery = "";
                    if (searchInput != null) searchInput.setText("");
                    hideKeyboard();
                    applyState();
                } else if (searchInput != null) {
                    searchInput.requestFocus();
                }
            }
        });
        header.addView(searchBtn, new LinearLayout.LayoutParams(dp(44), dp(44)));

        LinearLayout strip = topActions.createActionStrip();
        LinearLayout.LayoutParams stripParams = new LinearLayout.LayoutParams(-2, -2);
        stripParams.leftMargin = dp(8);
        header.addView(strip, stripParams);
        bar.addView(header, new FrameLayout.LayoutParams(-1, -2, Gravity.CENTER_VERTICAL));

        TextView title = new TextView(activity);
        title.setText(HarpyI18n.t("bookmarks.title", "bookmarks & likes"));
        title.setTextSize(20 + theme.fontDelta);
        title.setTypeface(Fonts.comfortaaLight(activity));
        title.setTextColor(theme.text);
        title.setGravity(Gravity.CENTER);
        title.setSingleLine(true);
        bar.addView(title, new FrameLayout.LayoutParams(-2, -2, Gravity.CENTER));
        return bar;
    }

    private View headerActionCard(HarpyIcons.Icon iconKind, View.OnClickListener onClick) {
        FrameLayout card = new FrameLayout(activity);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(theme.card);
        bg.setCornerRadius(dp(12));
        card.setBackground(bg);
        ImageView icon = HarpyIcons.create(activity, iconKind, dp(20), theme.text);
        FrameLayout.LayoutParams ip = new FrameLayout.LayoutParams(dp(20), dp(20));
        ip.gravity = Gravity.CENTER;
        card.addView(icon, ip);
        card.setOnClickListener(onClick);
        return card;
    }

    private View buildCapsulesRow() {
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);

        bookmarksTab = capsuleText(
                HarpyI18n.t("bookmarks.tab_bookmarks", "bookmarks"));
        bookmarksTab.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (showLikes) {
                    showLikes = false;
                    restyleCapsules();
                    updateFolderStripVisibility();
                    topActions.notifyChanged();
                    if (!searchQuery.isEmpty() && activeFolderId == null) {
                        runBookmarkSearch(false);
                    } else {
                        applyState();
                    }
                }
            }
        });
        row.addView(bookmarksTab, new LinearLayout.LayoutParams(0, -2, 1f));

        likesTab = capsuleText(HarpyI18n.t("bookmarks.tab_likes", "likes"));
        likesTab.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (!showLikes) {
                    showLikes = true;
                    loadingMore = false;
                    restyleCapsules();
                    updateFolderStripVisibility();
                    topActions.notifyChanged();
                    applyState();
                }
            }
        });
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, -2, 1f);
        lp.leftMargin = dp(12);
        row.addView(likesTab, lp);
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

    private void restyleCapsules() {
        if (bookmarksTab != null) {
            GradientDrawable bg = new GradientDrawable();
            bg.setColor(!showLikes ? theme.alternateCard : theme.card);
            bg.setCornerRadius(dp(12));
            bookmarksTab.setBackground(bg);
            bookmarksTab.setTextColor(!showLikes ? theme.primary : theme.text);
        }
        if (likesTab != null) {
            GradientDrawable bg = new GradientDrawable();
            bg.setColor(showLikes ? theme.alternateCard : theme.card);
            bg.setCornerRadius(dp(12));
            likesTab.setBackground(bg);
            likesTab.setTextColor(showLikes ? theme.primary : theme.text);
        }
    }

    private View buildFolderStrip() {
        folderStripScroll = new HorizontalScrollView(activity);
        folderStripScroll.setHorizontalScrollBarEnabled(false);
        folderStripScroll.setFillViewport(false);
        folderStripScroll.setOverScrollMode(View.OVER_SCROLL_IF_CONTENT_SCROLLS);

        folderStripRow = new LinearLayout(activity);
        folderStripRow.setOrientation(LinearLayout.HORIZONTAL);
        folderStripRow.setGravity(Gravity.CENTER_VERTICAL);
        folderStripScroll.addView(folderStripRow,
                new HorizontalScrollView.LayoutParams(-2, -2));
        return folderStripScroll;
    }

    private void updateFolderStripVisibility() {
        if (folderStripScroll != null) {
            folderStripScroll.setVisibility(showLikes ? View.GONE : View.VISIBLE);
        }
    }

    private void rebuildFolderStrip() {
        if (folderStripRow == null) return;
        folderStripRow.removeAllViews();

        List<BookmarkFoldersStore.Folder> localFolders = BookmarkFoldersStore.list(activity);
        boolean activeExists = activeFolderId == null;
        if (activeFolderId != null) {
            if (isServerCollection(activeFolderId)) {
                activeExists = true;
            } else {
                for (BookmarkFoldersStore.Folder folder : localFolders) {
                    if (activeFolderId.equals(folder.id)) {
                        activeExists = true;
                        break;
                    }
                }
            }
            if (!activeExists) {
                activeFolderId = null;
                collectionGeneration++;
                collectionModels.clear();
                collectionNextCursor = "";
                collectionLoading = false;
                collectionError = false;
            }
        }

        TextView allChip = folderChip(
                HarpyI18n.t("bookmarks.folders_all", "All"),
                activeFolderId == null, false);
        allChip.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (activeFolderId != null) {
                    activeFolderId = null;
                    loadingMore = false;
                    collectionGeneration++;
                    collectionModels.clear();
                    collectionNextCursor = "";
                    collectionLoading = false;
                    collectionError = false;
                    rebuildFolderStrip();
                    topActions.notifyChanged();
                    if (!searchQuery.isEmpty()) {
                        runBookmarkSearch(false);
                    } else {
                        applyState();
                    }
                }
            }
        });
        folderStripRow.addView(allChip, new LinearLayout.LayoutParams(-2, -2));

        Set<String> shownIds = new LinkedHashSet<>();
        if (serverCollectionsLoaded) {
            for (final BackendTypes.BookmarkCollection col : serverCollections) {
                if (col == null || col.id == null || col.id.isEmpty()
                        || col.name == null || col.name.isEmpty()) {
                    continue;
                }
                shownIds.add(col.id);
                boolean selected = activeFolderId != null && activeFolderId.equals(col.id);
                TextView chip = folderChip(col.name, selected, false);
                chip.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        if (!col.id.equals(activeFolderId)) {
                            activeFolderId = col.id;
                            loadingMore = false;
                            collectionModels.clear();
                            collectionNextCursor = "";
                            collectionError = false;
                            rebuildFolderStrip();
                            topActions.notifyChanged();
                            fetchBookmarkCollectionTimeline(col.id, false);
                        }
                    }
                });
                chip.setOnLongClickListener(new View.OnLongClickListener() {
                    @Override
                    public boolean onLongClick(View v) {
                        showFolderOptionsDialog(col.id, col.name, true);
                        return true;
                    }
                });
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-2, -2);
                lp.leftMargin = dp(8);
                folderStripRow.addView(chip, lp);
            }
        }

        for (final BookmarkFoldersStore.Folder folder : localFolders) {
            if (shownIds.contains(folder.id)) continue;
            boolean selected = activeFolderId != null && activeFolderId.equals(folder.id);
            String label = folder.tweetIds.isEmpty()
                    ? folder.name : folder.name + " (" + folder.tweetIds.size() + ")";
            TextView chip = folderChip(label, selected, false);
            chip.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (!folder.id.equals(activeFolderId)) {
                        activeFolderId = folder.id;
                        loadingMore = false;
                        collectionGeneration++;
                        collectionModels.clear();
                        collectionNextCursor = "";
                        collectionLoading = false;
                        collectionError = false;
                        rebuildFolderStrip();
                        topActions.notifyChanged();
                        applyState();
                    }
                }
            });
            chip.setOnLongClickListener(new View.OnLongClickListener() {
                @Override
                public boolean onLongClick(View v) {
                    showFolderOptionsDialog(folder.id, folder.name, false);
                    return true;
                }
            });
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-2, -2);
            lp.leftMargin = dp(8);
            folderStripRow.addView(chip, lp);
        }

        TextView addChip = folderChip(
                HarpyI18n.t("bookmarks.folders_add", "+ Folder"),
                false, true);
        addChip.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showCreateFolderDialog(null);
            }
        });
        LinearLayout.LayoutParams addLp = new LinearLayout.LayoutParams(-2, -2);
        addLp.leftMargin = dp(8);
        folderStripRow.addView(addChip, addLp);

        updateFolderStripVisibility();
    }

    private TextView folderChip(String label, boolean selected, boolean isAddAction) {
        TextView chip = new TextView(activity);
        chip.setText(label);
        chip.setTextSize(13);
        chip.setTypeface(Fonts.comfortaa(activity, selected));
        chip.setSingleLine(true);
        chip.setEllipsize(TextUtils.TruncateAt.END);
        chip.setMaxWidth(dp(180));
        chip.setGravity(Gravity.CENTER);
        chip.setPadding(dp(12), dp(6), dp(12), dp(6));

        GradientDrawable bg = new GradientDrawable();
        bg.setColor(selected ? theme.alternateCard : theme.card);
        bg.setCornerRadius(dp(12));
        if (selected) {
            bg.setStroke(Math.max(1, dp(1)), theme.primary);
        } else if (isAddAction) {
            bg.setStroke(Math.max(1, dp(1)), HarpyTheme.withAlpha(theme.divider, 0x60));
        }
        chip.setBackground(bg);
        if (selected) {
            chip.setTextColor(theme.primary);
        } else if (isAddAction) {
            chip.setTextColor(theme.subtext);
        } else {
            chip.setTextColor(theme.text);
        }
        return chip;
    }

    private boolean isServerCollection(String folderId) {
        return findServerCollection(folderId) != null;
    }

    private BackendTypes.BookmarkCollection findServerCollection(String folderId) {
        if (folderId == null || folderId.isEmpty()) return null;
        for (BackendTypes.BookmarkCollection col : serverCollections) {
            if (col != null && folderId.equals(col.id)) {
                return col;
            }
        }
        return null;
    }

    private BookmarkFoldersStore.Folder findActiveFolder() {
        if (activeFolderId == null || isServerCollection(activeFolderId)) return null;
        List<BookmarkFoldersStore.Folder> folders = BookmarkFoldersStore.list(activity);
        for (BookmarkFoldersStore.Folder folder : folders) {
            if (activeFolderId.equals(folder.id)) {
                return folder;
            }
        }
        return null;
    }

    private EditText createDialogInput(String hint, String initialText) {
        EditText input = new EditText(activity);
        input.setSingleLine(true);
        input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
        input.setTextSize(15);
        input.setTypeface(Fonts.openSans(activity, false));
        input.setTextColor(theme.text);
        input.setHint(hint);
        input.setHintTextColor(theme.subtext);
        input.setPadding(dp(12), dp(10), dp(12), dp(10));
        input.setBackground(fieldDrawable(1, theme.divider));
        if (initialText != null && !initialText.isEmpty()) {
            input.setText(initialText);
            input.setSelection(initialText.length());
        }
        return input;
    }

    private void showCreateFolderDialog(final TweetModel autoAddTweet) {
        final EditText input = createDialogInput(
                HarpyI18n.t("bookmarks.folder_name_hint", "folder name"), null);
        new HarpyDialog.Builder(activity, theme)
                .title(HarpyI18n.t("bookmarks.folder_create_title", "new folder"))
                .view(input)
                .negativeButton(HarpyI18n.t("common.cancel", "cancel"), null)
                .positiveButton(HarpyI18n.t("common.save", "save"), false,
                        new View.OnClickListener() {
                            @Override
                            public void onClick(View v) {
                                final String name = input.getText() != null
                                        ? input.getText().toString().trim() : "";
                                if (name.isEmpty()) return;
                                if (!HarpyBackend.isReady()) {
                                    BookmarkFoldersStore.Folder created =
                                            BookmarkFoldersStore.create(activity, name);
                                    if (created == null) return;
                                    if (autoAddTweet != null && autoAddTweet.tweetId > 0L) {
                                        BookmarkFoldersStore.toggleTweet(
                                                activity, created.id, autoAddTweet.tweetId);
                                    }
                                    rebuildFolderStrip();
                                    applyState();
                                    HarpyToast.show(activity, theme,
                                            HarpyI18n.tf("bookmarks.folder_created",
                                                    "created \"%s\"", created.name),
                                            false);
                                    return;
                                }
                                HarpyBackend.get().tweets().createBookmarkCollection(name,
                                        new BackendTypes.Callback<BackendTypes.BookmarkCollection>() {
                                            @Override
                                            public void onSuccess(
                                                    final BackendTypes.BookmarkCollection created) {
                                                if (destroyed) return;
                                                activity.runOnUiThread(new Runnable() {
                                                    @Override
                                                    public void run() {
                                                        if (destroyed) return;
                                                        if (created == null || created.id == null
                                                                || created.id.isEmpty()) {
                                                            HarpyToast.show(activity, theme,
                                                                    HarpyI18n.t("bookmarks.folder_create_failed",
                                                                            "failed to create folder"),
                                                                    true);
                                                            return;
                                                        }
                                                        if (created.name == null
                                                                || created.name.isEmpty()) {
                                                            created.name = name;
                                                        }
                                                        if (!isServerCollection(created.id)) {
                                                            serverCollections.add(created);
                                                        }
                                                        serverCollectionsLoaded = true;
                                                        if (autoAddTweet != null
                                                                && autoAddTweet.tweetId > 0L) {
                                                            HarpyBackend.get().tweets()
                                                                    .addTweetToBookmarkCollection(
                                                                            created.id,
                                                                            autoAddTweet.tweetId,
                                                                            null);
                                                        }
                                                        rebuildFolderStrip();
                                                        applyState();
                                                        HarpyToast.show(activity, theme,
                                                                HarpyI18n.tf("bookmarks.folder_created",
                                                                        "created \"%s\"",
                                                                        created.name),
                                                                false);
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
                                                        String msg = err != null
                                                                && err.message != null
                                                                && !err.message.isEmpty()
                                                                ? err.message
                                                                : HarpyI18n.t(
                                                                        "bookmarks.folder_create_failed",
                                                                        "failed to create folder");
                                                        HarpyToast.show(activity, theme, msg, true);
                                                    }
                                                });
                                            }
                                        });
                            }
                        })
                .tag("f4t_bookmark_folder_create")
                .show();
    }

    private void showFolderOptionsDialog(final String folderId, final String folderName,
                                         final boolean isServer) {
        String[] options = isServer
                ? new String[]{
                        HarpyI18n.t("bookmarks.folder_rename", "rename"),
                        HarpyI18n.t("bookmarks.folder_delete", "delete folder")
                }
                : new String[]{
                        HarpyI18n.t("bookmarks.folder_rename", "rename"),
                        HarpyI18n.t("bookmarks.folder_clear", "clear folder"),
                        HarpyI18n.t("bookmarks.folder_delete", "delete folder")
                };
        new HarpyDialog.Builder(activity, theme)
                .title(folderName)
                .items(options, new HarpyDialog.OnItemClickListener() {
                    @Override
                    public void onItemClick(HarpyDialog dialog, int index) {
                        if (isServer) {
                            if (index == 0) {
                                showRenameFolderDialog(folderId, folderName, true);
                            } else if (index == 1) {
                                showDeleteFolderConfirm(folderId, folderName, true);
                            }
                        } else {
                            if (index == 0) {
                                showRenameFolderDialog(folderId, folderName, false);
                            } else if (index == 1) {
                                showClearFolderConfirm(folderId, folderName);
                            } else if (index == 2) {
                                showDeleteFolderConfirm(folderId, folderName, false);
                            }
                        }
                    }
                })
                .negativeButton(HarpyI18n.t("common.cancel", "cancel"), null)
                .tag("f4t_bookmark_folder_options")
                .show();
    }

    private void showRenameFolderDialog(final String folderId, final String currentName,
                                        final boolean isServer) {
        final EditText input = createDialogInput(
                HarpyI18n.t("bookmarks.folder_name_hint", "folder name"), currentName);
        new HarpyDialog.Builder(activity, theme)
                .title(HarpyI18n.t("bookmarks.folder_rename", "rename"))
                .view(input)
                .negativeButton(HarpyI18n.t("common.cancel", "cancel"), null)
                .positiveButton(HarpyI18n.t("common.save", "save"), false,
                        new View.OnClickListener() {
                            @Override
                            public void onClick(View v) {
                                final String newName = input.getText() != null
                                        ? input.getText().toString().trim() : "";
                                if (newName.isEmpty()) return;
                                if (!isServer || !HarpyBackend.isReady()) {
                                    if (BookmarkFoldersStore.rename(activity, folderId, newName)) {
                                        rebuildFolderStrip();
                                        HarpyToast.show(activity, theme,
                                                HarpyI18n.t("bookmarks.folder_renamed",
                                                        "folder renamed"),
                                                false);
                                    }
                                    return;
                                }
                                HarpyBackend.get().tweets().renameBookmarkCollection(
                                        folderId, newName,
                                        new BackendTypes.Callback<BackendTypes.BookmarkCollection>() {
                                            @Override
                                            public void onSuccess(
                                                    final BackendTypes.BookmarkCollection updated) {
                                                if (destroyed) return;
                                                activity.runOnUiThread(new Runnable() {
                                                    @Override
                                                    public void run() {
                                                        if (destroyed) return;
                                                        String finalName = (updated != null
                                                                && updated.name != null
                                                                && !updated.name.isEmpty())
                                                                ? updated.name : newName;
                                                        BackendTypes.BookmarkCollection col =
                                                                findServerCollection(folderId);
                                                        if (col != null) {
                                                            col.name = finalName;
                                                        }
                                                        BookmarkFoldersStore.rename(
                                                                activity, folderId, finalName);
                                                        rebuildFolderStrip();
                                                        HarpyToast.show(activity, theme,
                                                                HarpyI18n.t("bookmarks.folder_renamed",
                                                                        "folder renamed"),
                                                                false);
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
                                                        String msg = err != null
                                                                && err.message != null
                                                                && !err.message.isEmpty()
                                                                ? err.message
                                                                : HarpyI18n.t(
                                                                        "bookmarks.folder_rename_failed",
                                                                        "failed to rename folder");
                                                        HarpyToast.show(activity, theme, msg, true);
                                                    }
                                                });
                                            }
                                        });
                            }
                        })
                .tag("f4t_bookmark_folder_rename")
                .show();
    }

    private void showClearFolderConfirm(final String folderId, final String folderName) {
        new HarpyDialog.Builder(activity, theme)
                .title(HarpyI18n.t("bookmarks.folder_clear", "clear folder"))
                .message(HarpyI18n.tf("bookmarks.folder_clear_confirm",
                        "Remove all saved references from \"%s\"? Tweets stay bookmarked on X.",
                        folderName))
                .negativeButton(HarpyI18n.t("common.cancel", "cancel"), null)
                .positiveButton(HarpyI18n.t("common.clear", "clear"), true,
                        new View.OnClickListener() {
                            @Override
                            public void onClick(View v) {
                                BookmarkFoldersStore.clearFolder(activity, folderId);
                                rebuildFolderStrip();
                                applyState();
                                HarpyToast.show(activity, theme,
                                        HarpyI18n.tf("bookmarks.folder_cleared",
                                                "cleared \"%s\"", folderName),
                                        false);
                            }
                        })
                .tag("f4t_bookmark_folder_clear")
                .show();
    }

    private void showDeleteFolderConfirm(final String folderId, final String folderName,
                                         final boolean isServer) {
        new HarpyDialog.Builder(activity, theme)
                .title(HarpyI18n.t("bookmarks.folder_delete", "delete folder"))
                .message(HarpyI18n.tf("bookmarks.folder_delete_confirm",
                        "Delete \"%s\"? Tweets stay bookmarked on X.",
                        folderName))
                .negativeButton(HarpyI18n.t("common.cancel", "cancel"), null)
                .positiveButton(HarpyI18n.t("common.delete", "delete"), true,
                        new View.OnClickListener() {
                            @Override
                            public void onClick(View v) {
                                if (!isServer || !HarpyBackend.isReady()) {
                                    if (BookmarkFoldersStore.delete(activity, folderId)) {
                                        if (folderId.equals(activeFolderId)) {
                                            activeFolderId = null;
                                        }
                                        rebuildFolderStrip();
                                        topActions.notifyChanged();
                                        applyState();
                                        HarpyToast.show(activity, theme,
                                                HarpyI18n.tf("bookmarks.folder_deleted",
                                                        "deleted \"%s\"", folderName),
                                                false);
                                    }
                                    return;
                                }
                                HarpyBackend.get().tweets().deleteBookmarkCollection(folderId,
                                        new BackendTypes.Callback<Boolean>() {
                                            @Override
                                            public void onSuccess(final Boolean ok) {
                                                if (destroyed) return;
                                                activity.runOnUiThread(new Runnable() {
                                                    @Override
                                                    public void run() {
                                                        if (destroyed) return;
                                                        if (!Boolean.TRUE.equals(ok)) {
                                                            HarpyToast.show(activity, theme,
                                                                    HarpyI18n.t(
                                                                            "bookmarks.folder_delete_failed",
                                                                            "failed to delete folder"),
                                                                    true);
                                                            return;
                                                        }
                                                        for (int i = serverCollections.size() - 1;
                                                                i >= 0; i--) {
                                                            BackendTypes.BookmarkCollection col =
                                                                    serverCollections.get(i);
                                                            if (col != null
                                                                    && folderId.equals(col.id)) {
                                                                serverCollections.remove(i);
                                                            }
                                                        }
                                                        BookmarkFoldersStore.delete(
                                                                activity, folderId);
                                                        if (folderId.equals(activeFolderId)) {
                                                            activeFolderId = null;
                                                            loadingMore = false;
                                                            collectionGeneration++;
                                                            collectionModels.clear();
                                                            collectionNextCursor = "";
                                                            collectionLoading = false;
                                                            collectionError = false;
                                                        }
                                                        rebuildFolderStrip();
                                                        topActions.notifyChanged();
                                                        applyState();
                                                        HarpyToast.show(activity, theme,
                                                                HarpyI18n.tf("bookmarks.folder_deleted",
                                                                        "deleted \"%s\"",
                                                                        folderName),
                                                                false);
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
                                                        String msg = err != null
                                                                && err.message != null
                                                                && !err.message.isEmpty()
                                                                ? err.message
                                                                : HarpyI18n.t(
                                                                        "bookmarks.folder_delete_failed",
                                                                        "failed to delete folder");
                                                        HarpyToast.show(activity, theme, msg, true);
                                                    }
                                                });
                                            }
                                        });
                            }
                        })
                .tag("f4t_bookmark_folder_delete")
                .show();
    }

    private void showFolderPickerDialog(final TweetModel model) {
        if (model == null || model.tweetId <= 0L) return;
        List<BookmarkFoldersStore.Folder> folders = BookmarkFoldersStore.list(activity);

        LinearLayout container = new LinearLayout(activity);
        container.setOrientation(LinearLayout.VERTICAL);

        if (folders.isEmpty()) {
            TextView empty = new TextView(activity);
            empty.setText(HarpyI18n.t("bookmarks.folders_none",
                    "no folders yet — create one to organize bookmarks"));
            empty.setTextSize(14);
            empty.setTypeface(Fonts.openSans(activity, false));
            empty.setTextColor(theme.subtext);
            empty.setPadding(dp(4), dp(8), dp(4), dp(8));
            container.addView(empty, new LinearLayout.LayoutParams(-1, -2));
        } else {
            for (final BookmarkFoldersStore.Folder folder : folders) {
                LinearLayout row = new LinearLayout(activity);
                row.setOrientation(LinearLayout.HORIZONTAL);
                row.setGravity(Gravity.CENTER_VERTICAL);
                row.setPadding(dp(12), dp(12), dp(12), dp(12));
                row.setBackground(HarpyButtons.transparentRipple(activity, theme, 12));
                row.setClickable(true);

                ImageView folderIcon = HarpyIcons.create(
                        activity, HarpyIcons.Icon.FOLDER, dp(18), theme.subtext);
                row.addView(folderIcon, new LinearLayout.LayoutParams(dp(18), dp(18)));

                TextView label = new TextView(activity);
                label.setText(folder.name);
                label.setTextSize(15);
                label.setTypeface(Fonts.comfortaa(activity, false));
                label.setTextColor(theme.text);
                label.setSingleLine(true);
                label.setEllipsize(TextUtils.TruncateAt.END);
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, -2, 1f);
                lp.leftMargin = dp(12);
                lp.rightMargin = dp(8);
                row.addView(label, lp);

                final ImageView check = HarpyIcons.create(
                        activity, HarpyIcons.Icon.CHECK, dp(18), theme.primary);
                final boolean initiallyIn = folder.tweetIds.contains(model.tweetId);
                check.setVisibility(initiallyIn ? View.VISIBLE : View.INVISIBLE);
                row.addView(check, new LinearLayout.LayoutParams(dp(18), dp(18)));

                row.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        boolean nowIn = BookmarkFoldersStore.toggleTweet(
                                activity, folder.id, model.tweetId);
                        check.setVisibility(nowIn ? View.VISIBLE : View.INVISIBLE);
                        rebuildFolderStrip();
                        applyState();
                    }
                });
                container.addView(row, new LinearLayout.LayoutParams(-1, -2));
            }
        }

        new HarpyDialog.Builder(activity, theme)
                .title(HarpyI18n.t("bookmarks.folder_picker_title", "add to folders"))
                .view(container)
                .negativeButton(HarpyI18n.t("common.ok", "ok"), null)
                .positiveButton(HarpyI18n.t("bookmarks.folders_new", "new folder"), false,
                        new View.OnClickListener() {
                            @Override
                            public void onClick(View v) {
                                showCreateFolderDialog(model);
                            }
                        })
                .tag("f4t_bookmark_folder_picker")
                .show();
    }

    private void onClearClicked() {
        if (showLikes) return;
        if (clearingBookmarks) {
            cancelClearingBookmarks = true;
            HarpyToast.show(activity, theme,
                    HarpyI18n.t("bookmarks.clear_cancelled", "cancelling bookmark clear..."),
                    false);
            return;
        }
        BookmarkFoldersStore.Folder active = findActiveFolder();
        if (active != null) {
            showClearFolderConfirm(active.id, active.name);
            return;
        }
        BackendTypes.BookmarkCollection activeServer = findServerCollection(activeFolderId);
        if (activeServer != null) {
            showDeleteFolderConfirm(activeServer.id, activeServer.name, true);
            return;
        }
        final List<Long> targetIds = new ArrayList<>();
        Set<Long> seen = new LinkedHashSet<>();
        for (TweetModel model : bookmarkModels) {
            if (model != null && model.tweetId > 0L && seen.add(model.tweetId)) {
                targetIds.add(model.tweetId);
            }
        }
        if (targetIds.isEmpty()) {
            HarpyToast.show(activity, theme,
                    HarpyI18n.t("bookmarks.empty", "no bookmarks found"), false);
            return;
        }
        if (!HarpyBackend.isReady()) {
            HarpyToast.show(activity, theme,
                    HarpyI18n.t("bookmarks.clear_unavailable", "backend unavailable"), false);
            return;
        }
        final boolean hasMorePages = bookmarkNextCursor != null && !bookmarkNextCursor.isEmpty();
        final boolean[] allPagesSelected = new boolean[]{false};
        HarpyDialog.Builder builder = new HarpyDialog.Builder(activity, theme)
                .title(HarpyI18n.t("bookmarks.clear_all_title", "clear bookmarks"))
                .message(hasMorePages
                        ? HarpyI18n.tf("bookmarks.clear_all_pages_server_confirm",
                                "Unbookmark %d loaded bookmarks, or clear all bookmarks on the server (all pages)?",
                                targetIds.size())
                        : HarpyI18n.tf("bookmarks.clear_all_confirm",
                                "Unbookmark %d currently loaded bookmarks?",
                                targetIds.size()))
                .negativeButton(HarpyI18n.t("common.cancel", "cancel"), null)
                .positiveButton(HarpyI18n.t("common.clear", "clear"), true,
                        new View.OnClickListener() {
                            @Override
                            public void onClick(View v) {
                                clearingBookmarks = true;
                                cancelClearingBookmarks = false;
                                HarpyToast.show(activity, theme,
                                        HarpyI18n.tf("bookmarks.clear_started",
                                                "clearing %d bookmarks...",
                                                targetIds.size()),
                                        false);
                                if (allPagesSelected[0]) {
                                    clearAllBookmarksServerSide();
                                } else {
                                    unbookmarkSequentially(targetIds, 0, 0, 0, false);
                                }
                            }
                        });
        if (hasMorePages) {
            LinearLayout optRow = new LinearLayout(activity);
            optRow.setOrientation(LinearLayout.HORIZONTAL);
            optRow.setGravity(Gravity.CENTER_VERTICAL);
            optRow.setPadding(0, dp(4), 0, dp(4));
            final HarpySwitch allPagesSwitch = new HarpySwitch(activity, theme);
            allPagesSwitch.setChecked(false);
            allPagesSwitch.setOnCheckedChangeListener(new HarpySwitch.OnCheckedChangeListener() {
                @Override
                public void onCheckedChanged(HarpySwitch view, boolean checked) {
                    allPagesSelected[0] = checked;
                }
            });
            TextView optLabel = new TextView(activity);
            optLabel.setText(HarpyI18n.t("bookmarks.clear_all_pages", "all pages"));
            optLabel.setTextSize(14);
            optLabel.setTextColor(theme.text);
            optLabel.setPadding(dp(10), 0, 0, 0);
            optLabel.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    allPagesSwitch.setChecked(!allPagesSwitch.isChecked());
                }
            });
            optRow.addView(allPagesSwitch);
            optRow.addView(optLabel);
            builder.view(optRow);
        }
        builder.tag("f4t_bookmark_clear_all").show();
    }

    // All-pages scope: single BookmarkAllDelete call instead of paging+looping.
    private void clearAllBookmarksServerSide() {
        HarpyBackend.get().tweets().clearAllBookmarks(new BackendTypes.Callback<Boolean>() {
            @Override
            public void onSuccess(final Boolean ok) {
                activity.runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        clearingBookmarks = false;
                        cancelClearingBookmarks = false;
                        if (destroyed) return;
                        if (Boolean.TRUE.equals(ok)) {
                            bookmarkModels.clear();
                            bookmarkSearchModels.clear();
                            bookmarkNextCursor = "";
                            rebuildFolderStrip();
                            applyState();
                            HarpyToast.show(activity, theme,
                                    HarpyI18n.t("bookmarks.clear_all_pages_done",
                                            "all bookmarks cleared"),
                                    true);
                        } else {
                            HarpyToast.show(activity, theme,
                                    HarpyI18n.t("bookmarks.clear_failed",
                                            "failed to clear bookmarks"),
                                    false);
                        }
                    }
                });
            }

            @Override
            public void onError(BackendTypes.Error err) {
                activity.runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        clearingBookmarks = false;
                        cancelClearingBookmarks = false;
                        if (destroyed) return;
                        HarpyToast.show(activity, theme,
                                HarpyI18n.t("bookmarks.clear_failed",
                                        "failed to clear bookmarks"),
                                false);
                    }
                });
            }
        });
    }

    private void unbookmarkSequentially(final List<Long> ids, final int index,
                                        final int removed, final int failed,
                                        final boolean continuePages) {
        if (destroyed || cancelClearingBookmarks) {
            clearingBookmarks = false;
            cancelClearingBookmarks = false;
            rebuildFolderStrip();
            applyState();
            if (!destroyed) {
                HarpyToast.show(activity, theme,
                        HarpyI18n.tf("bookmarks.clear_all_done",
                                "cleared %d bookmarks", removed),
                        true);
            }
            return;
        }
        if (index >= ids.size()) {
            if (continuePages && bookmarkNextCursor != null && !bookmarkNextCursor.isEmpty()
                    && HarpyBackend.isReady()) {
                final String cursor = bookmarkNextCursor;
                HarpyBackend.get().timelines().fetchTimeline(
                        BackendServices.TimelineKind.BOOKMARKS, null, cursor,
                        new BackendTypes.Callback<BackendTypes.PageResult<TweetModel>>() {
                            @Override
                            public void onSuccess(final BackendTypes.PageResult<TweetModel> page) {
                                activity.runOnUiThread(new Runnable() {
                                    @Override
                                    public void run() {
                                        if (destroyed || cancelClearingBookmarks) {
                                            finishClearAll(removed, failed);
                                            return;
                                        }
                                        bookmarkNextCursor = page != null ? page.bottomCursor : "";
                                        List<Long> nextIds = new ArrayList<>();
                                        if (page != null && page.items != null) {
                                            for (TweetModel m : page.items) {
                                                if (m != null && m.tweetId > 0L) {
                                                    bookmarkModels.add(m);
                                                    nextIds.add(m.tweetId);
                                                }
                                            }
                                        }
                                        if (nextIds.isEmpty()) {
                                            finishClearAll(removed, failed);
                                            return;
                                        }
                                        unbookmarkSequentially(nextIds, 0, removed, failed, true);
                                    }
                                });
                            }

                            @Override
                            public void onError(BackendTypes.Error err) {
                                activity.runOnUiThread(new Runnable() {
                                    @Override
                                    public void run() {
                                        finishClearAll(removed, failed);
                                    }
                                });
                            }
                        });
                return;
            }
            finishClearAll(removed, failed);
            return;
        }
        final long tweetId = ids.get(index).longValue();
        HarpyBackend.get().tweets().setBookmarked(tweetId, false,
                new BackendTypes.Callback<Boolean>() {
                    @Override
                    public void onSuccess(Boolean result) {
                        activity.runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                if (destroyed) {
                                    clearingBookmarks = false;
                                    cancelClearingBookmarks = false;
                                    return;
                                }
                                removeBookmarkById(tweetId);
                                unbookmarkSequentially(ids, index + 1, removed + 1, failed,
                                        continuePages);
                            }
                        });
                    }

                    @Override
                    public void onError(BackendTypes.Error err) {
                        activity.runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                if (destroyed) {
                                    clearingBookmarks = false;
                                    cancelClearingBookmarks = false;
                                    return;
                                }
                                unbookmarkSequentially(ids, index + 1, removed, failed + 1,
                                        continuePages);
                            }
                        });
                    }
                });
    }

    private void finishClearAll(int removed, int failed) {
        clearingBookmarks = false;
        cancelClearingBookmarks = false;
        if (destroyed) return;
        rebuildFolderStrip();
        applyState();
        if (failed == 0) {
            HarpyToast.show(activity, theme,
                    HarpyI18n.tf("bookmarks.clear_all_done",
                            "cleared %d bookmarks", removed),
                    true);
        } else {
            HarpyToast.show(activity, theme,
                    HarpyI18n.tf("bookmarks.clear_all_partial",
                            "cleared %d bookmarks (%d failed)", removed, failed),
                    true);
        }
    }

    private void removeBookmarkById(long tweetId) {
        for (int i = bookmarkModels.size() - 1; i >= 0; i--) {
            TweetModel m = bookmarkModels.get(i);
            if (m != null && m.tweetId == tweetId) {
                bookmarkModels.remove(i);
            }
        }
        for (int i = bookmarkSearchModels.size() - 1; i >= 0; i--) {
            TweetModel m = bookmarkSearchModels.get(i);
            if (m != null && m.tweetId == tweetId) {
                bookmarkSearchModels.remove(i);
            }
        }
        applyState();
    }

    private View buildSearchBar() {
        searchBarWrap = new FrameLayout(activity);
        unfocusedBg = fieldDrawable(1, theme.divider);
        focusedBg = fieldDrawable(2, theme.accent);
        searchBarWrap.setBackground(unfocusedBg);

        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        searchBarWrap.addView(row, new FrameLayout.LayoutParams(-1, dp(44)));

        searchInput = new EditText(activity);
        searchInput.setBackground(null);
        searchInput.setHint(
                HarpyI18n.t("bookmarks.search_hint", "search bookmarks..."));
        searchInput.setHintTextColor(theme.subtext);
        searchInput.setSingleLine(true);
        searchInput.setInputType(InputType.TYPE_CLASS_TEXT);
        searchInput.setTextSize(15);
        searchInput.setTypeface(Fonts.openSans(activity, false));
        searchInput.setTextColor(theme.text);
        searchInput.setPadding(dp(12), 0, dp(8), 0);
        if (!searchQuery.isEmpty()) {
            searchInput.setText(searchQuery);
            searchInput.setSelection(searchQuery.length());
        }
        searchInput.setOnFocusChangeListener(new View.OnFocusChangeListener() {
            @Override
            public void onFocusChange(View v, boolean hasFocus) {
                if (searchBarWrap != null) {
                    searchBarWrap.setBackground(hasFocus ? focusedBg : unfocusedBg);
                }
            }
        });
        searchInput.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                searchQuery = s != null ? s.toString().trim() : "";
                updateClearButton();
                handler.removeCallbacks(bookmarkSearchTask);
                if (searchQuery.isEmpty()) {
                    bookmarkSearchGeneration++;
                    bookmarkSearchLoading = false;
                    bookmarkSearchError = false;
                    bookmarkSearchCursor = "";
                    bookmarkSearchModels.clear();
                    applyState();
                } else if (showLikes || activeFolderId != null) {
                    applyState();
                } else {
                    bookmarkSearchLoading = true;
                    bookmarkSearchError = false;
                    applyState();
                    handler.postDelayed(bookmarkSearchTask, 320L);
                }
            }
        });
        row.addView(searchInput, new LinearLayout.LayoutParams(0, -1, 1f));

        FrameLayout clearWrap = new FrameLayout(activity);
        ImageView clearIcon = HarpyIcons.create(
                activity, HarpyIcons.Icon.CLOSE, dp(16), theme.text);
        clearWrap.addView(clearIcon,
                new FrameLayout.LayoutParams(dp(16), dp(16), Gravity.CENTER));
        clearButton = clearWrap;
        clearWrap.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (searchInput != null) {
                    searchInput.setText("");
                    searchInput.clearFocus();
                    hideKeyboard();
                }
            }
        });
        row.addView(clearWrap, new LinearLayout.LayoutParams(dp(40), -1));
        updateClearButton();
        return searchBarWrap;
    }

    private void updateSearchVisibility() {
        if (searchBarWrap != null) {
            searchBarWrap.setVisibility(searchVisible ? View.VISIBLE : View.GONE);
        }
    }

    private void updateClearButton() {
        if (clearButton == null) return;
        boolean hasText = !searchQuery.isEmpty();
        clearButton.setEnabled(hasText);
        clearButton.setAlpha(hasText ? 1f : 0.38f);
    }

    private LinearLayout buildEmptyBox() {
        LinearLayout box = new LinearLayout(activity);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setGravity(Gravity.CENTER);
        box.setPadding(dp(24), dp(24), dp(24), dp(24));

        emptyText = new TextView(activity);
        emptyText.setText(HarpyI18n.t("bookmarks.empty", "no bookmarks found"));
        emptyText.setTextSize(18);
        emptyText.setTypeface(Fonts.comfortaaLight(activity));
        emptyText.setTextColor(theme.subtext);
        emptyText.setGravity(Gravity.CENTER);
        box.addView(emptyText);

        TextView openBtn = new TextView(activity);
        openBtn.setText(HarpyI18n.t("common.open_in_x", "open in X"));
        openBtn.setTextSize(15);
        openBtn.setTypeface(Fonts.comfortaa(activity, false));
        openBtn.setTextColor(theme.onPrimary);
        openBtn.setGravity(Gravity.CENTER);
        openBtn.setPadding(dp(20), dp(10), dp(20), dp(10));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(theme.accent);
        bg.setCornerRadius(dp(16));
        openBtn.setBackground(bg);
        openBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String targetUrl = BOOKMARKS_URL;
                if (showLikes) {
                    UserModel cur = HarpyAccount.getCurrentUser();
                    String handle = cur != null && cur.screenName != null
                            ? cur.screenName.trim() : "";
                    targetUrl = !handle.isEmpty()
                            ? "https://x.com/" + handle + "/likes"
                            : "https://x.com/i/likes";
                }
                NavIntents.openUrl(activity, targetUrl);
            }
        });
        LinearLayout.LayoutParams bp = new LinearLayout.LayoutParams(-2, -2);
        bp.topMargin = dp(16);
        box.addView(openBtn, bp);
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
        boolean serverCollectionActive =
                !showLikes && activeFolderId != null && isServerCollection(activeFolderId);
        BookmarkFoldersStore.Folder activeFolder =
                (!showLikes && !serverCollectionActive) ? findActiveFolder() : null;
        boolean serverSearch = !showLikes && activeFolderId == null && !searchQuery.isEmpty();
        List<TweetModel> source = serverCollectionActive
                ? collectionModels
                : (serverSearch
                        ? bookmarkSearchModels
                        : (showLikes ? likeModels : bookmarkModels));
        List<TweetModel> visible = new ArrayList<>();
        for (TweetModel model : source) {
            if (model != null && FilterState.isHiddenTweet(activity, model.tweetId)) {
                continue;
            }
            if (serverSearch) {
                visible.add(model);
            } else {
                if (activeFolder != null
                        && (model == null || !activeFolder.tweetIds.contains(model.tweetId))) {
                    continue;
                }
                if (searchQuery.isEmpty() || matchesQuery(model, searchQuery)) visible.add(model);
            }
        }
        if (adapter != null) adapter.setModels(visible);
        boolean hasItems = !visible.isEmpty();
        boolean isLoading = serverCollectionActive
                ? collectionLoading
                : (serverSearch ? bookmarkSearchLoading : loading);
        if (loadingColumn != null) {
            loadingColumn.setVisibility(!hasItems && isLoading ? View.VISIBLE : View.GONE);
        }
        if (emptyBox != null) {
            if (emptyText != null) {
                if (serverCollectionActive && collectionError && !hasItems) {
                    emptyText.setText(HarpyI18n.t("bookmarks.folder_load_failed",
                            "failed to load folder"));
                } else if (serverSearch && bookmarkSearchError && !hasItems) {
                    emptyText.setText(HarpyI18n.t("bookmarks.search_failed", "search failed"));
                } else if (!searchQuery.isEmpty()) {
                    emptyText.setText(HarpyI18n.t("bookmarks.no_matches", "no matching tweets"));
                } else if (serverCollectionActive || activeFolder != null) {
                    emptyText.setText(HarpyI18n.t("bookmarks.folder_empty",
                            "no bookmarks in this folder"));
                } else {
                    emptyText.setText(showLikes
                            ? HarpyI18n.t("bookmarks.empty_likes", "no liked tweets found")
                            : HarpyI18n.t("bookmarks.empty", "no bookmarks found"));
                }
            }
            emptyBox.setVisibility(!hasItems && !isLoading ? View.VISIBLE : View.GONE);
        }
    }

    private static boolean matchesQuery(TweetModel model, String query) {
        if (query == null || query.isEmpty()) return true;
        String needle = query.toLowerCase(Locale.ROOT);
        if (model.text != null && model.text.toLowerCase(Locale.ROOT).contains(needle)) {
            return true;
        }
        if (model.authorName != null
                && model.authorName.toLowerCase(Locale.ROOT).contains(needle)) {
            return true;
        }
        return model.authorHandle != null
                && model.authorHandle.toLowerCase(Locale.ROOT).contains(needle);
    }

    private final class TweetAdapter extends BaseAdapter {
        private final List<TweetModel> models = new ArrayList<>();

        void setModels(List<TweetModel> next) {
            models.clear();
            if (next != null) models.addAll(next);
            notifyDataSetChanged();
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
            return position;
        }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            FrameLayout wrapper;
            TweetCardView card;
            if (convertView instanceof FrameLayout
                    && ((FrameLayout) convertView).getChildCount() == 1
                    && ((FrameLayout) convertView).getChildAt(0) instanceof TweetCardView) {
                wrapper = (FrameLayout) convertView;
                card = (TweetCardView) wrapper.getChildAt(0);
            } else {
                wrapper = new FrameLayout(activity);
                wrapper.setPadding(0, 0, 0, dp(12));
                card = new TweetCardView(activity, theme, BookmarksPage.this);
                wrapper.addView(card, new FrameLayout.LayoutParams(-1, -2));
            }
            final TweetModel model = models.get(position);
            card.setTheme(theme);
            card.bind(model);
            if (!showLikes && model != null && model.tweetId > 0L) {
                card.setOnLongClickListener(new View.OnLongClickListener() {
                    @Override
                    public boolean onLongClick(View v) {
                        showFolderPickerDialog(model);
                        return true;
                    }
                });
            } else {
                card.setOnLongClickListener(null);
            }
            return wrapper;
        }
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
        if (model != null && index >= 0 && index < model.mediaUrls.size()) {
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
                removeHiddenModel(clicked);
            }
        });
    }

    private void removeHiddenModel(TweetModel model) {
        if (model == null || model.tweetId <= 0L) return;
        removeModelById(bookmarkModels, model.tweetId);
        removeModelById(likeModels, model.tweetId);
        removeModelById(bookmarkSearchModels, model.tweetId);
        removeModelById(collectionModels, model.tweetId);
        applyState();
    }

    private static void removeModelById(List<TweetModel> list, long tweetId) {
        if (list == null || tweetId <= 0L) return;
        for (int i = list.size() - 1; i >= 0; i--) {
            TweetModel item = list.get(i);
            if (item != null && item.tweetId == tweetId) list.remove(i);
        }
    }

    @Override
    public void onRetweetMenu(TweetModel model, View anchor) {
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
    private GradientDrawable fieldDrawable(int strokeDp, int color) {
        GradientDrawable bg = new GradientDrawable();
        bg.setShape(GradientDrawable.RECTANGLE);
        bg.setColor(0x00000000);
        bg.setCornerRadius(dp(12));
        bg.setStroke(Math.max(1, dp(strokeDp)), color);
        return bg;
    }

    private void hideKeyboard() {
        if (searchInput == null) return;
        InputMethodManager imm = (InputMethodManager) activity.getSystemService(
                Activity.INPUT_METHOD_SERVICE);
        if (imm != null && searchInput.getWindowToken() != null) {
            imm.hideSoftInputFromWindow(searchInput.getWindowToken(), 0);
        }
    }

    @Override
    public void onThemeChanged(HarpyTheme newTheme) {
        theme = newTheme;
        topActions.setTheme(newTheme);
        if (rootView == null) return;
        buildContent();
        applyState();
    }

    @Override
    public boolean onBackPressed() {
        hideKeyboard();
        host.onBookmarksBack();
        return true;
    }

    @Override
    public void onDestroy() {
        destroyed = true;
        collectionGeneration++;
        handler.removeCallbacks(finishSkeletonTask);
        handler.removeCallbacks(bookmarkSearchTask);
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
