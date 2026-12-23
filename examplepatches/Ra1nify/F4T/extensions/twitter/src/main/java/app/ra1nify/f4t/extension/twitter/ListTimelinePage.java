package app.ra1nify.f4t.extension.twitter;

import android.app.Activity;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import app.ra1nify.f4t.extension.twitter.backend.HarpyBackend;
import app.ra1nify.f4t.extension.twitter.backend.BackendTypes;
import app.ra1nify.f4t.extension.twitter.backend.BackendServices;

/**
 * List timeline page (Harpy ListTimelinePage):
 * Header with list name, top action row [Refresh] <spacer> [Members] [Filter],
 * LIST_POSTS stream rendering via TweetCardView, and shimmer -> honest empty fallback.
 */
final class ListTimelinePage implements HarpyPage, TweetCardView.Listener {

    interface Host {
        void onListTimelineBack();

        void onListMembers();

        void onListEdit(String listId, String listName, String description, boolean isPrivate);

        void openFilter();

        void openTweetDetail(TweetModel model);

        void openAuthor(TweetModel model);

        void openReply(TweetModel model);

        void openQuote(TweetModel model);

        void openRetweeters(TweetModel model);
    }

    private static final long SKELETON_DELAY_MS = 1200L;
    private static final int SKELETON_CARDS = 6;
    private static final String LIST_BASE_URL = "https://twitter.com/i/lists";

    private final Activity activity;
    private final Host host;
    private HarpyTheme theme;
    private final int topInsetPx;
    private final String displayName;
    private final String listId;
    private final String listUrl;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable showEmptyRunnable = new Runnable() {
        @Override
        public void run() {
            if (destroyed) return;
            showingLoading = false;
            applyState();
        }
    };

    private final boolean tabMode;
    private volatile boolean destroyed;
    private volatile FilterState filterState;
    private final List<TweetModel> unfilteredModels = new ArrayList<>();
    private String nextCursor = "";
    private boolean loadingMore;
    private boolean showingLoading = true;
    private boolean loadError;
    private ErrorRetryView errorView;
    private LinearLayout rootView;
    private HarpyPullToRefreshLayout pullRefresh;
    private ImageView backView;
    private TextView titleView;
    private final PageTopActions topActions;
    private ListView listView;
    private TweetAdapter adapter;
    private LinearLayout loadingColumn;
    private LinearLayout emptyBox;
    private TextView emptyText;
    private TextView openButton;
    private ImageView moreView;
    private ImageView lockView;
    private ListModel listModel;
    private String currentName;
    private String currentDescription = "";
    private boolean currentPrivate;
    private boolean currentMuted;
    private boolean currentFollowing;
    private boolean currentOwned;
    private boolean skipNextOnShowInfo;

    ListTimelinePage(Activity activity, Host host, HarpyTheme theme, int topInsetPx,
                     String listId, String listName) {
        this(activity, host, theme, topInsetPx, listId, listName, false);
    }

    ListTimelinePage(Activity activity, Host host, HarpyTheme theme, int topInsetPx,
                     String listId, String listName, boolean tabMode) {
        this.activity = activity;
        this.host = host;
        this.theme = theme;
        this.topInsetPx = topInsetPx;
        this.tabMode = tabMode;
        this.displayName = listName == null || listName.trim().isEmpty()
                ? HarpyI18n.t("lists.single_title", "list") : listName;
        this.currentName = this.displayName;
        String trimmedId = listId == null ? "" : listId.trim();
        this.listId = trimmedId;
        this.listUrl = trimmedId.isEmpty() ? LIST_BASE_URL : LIST_BASE_URL + "/" + trimmedId;
        this.topActions = new PageTopActions(activity, theme, "list:" + listId,
                new PageTopActions.Provider() {
                    @Override
                    public List<PageAction> actions() {
                        return buildPageActions();
                    }
                });
    }

    private List<PageAction> buildPageActions() {
        boolean filterActive = filterState != null && filterState.isActive();
        List<PageAction> actions = new ArrayList<>();
        actions.add(new PageAction(HarpyIcons.Icon.REFRESH,
                HarpyI18n.t("common.refresh", "refresh"), false, false, new Runnable() {
            @Override
            public void run() {
                triggerRefresh();
            }
        }));
        actions.add(new PageAction(HarpyIcons.Icon.PERSON_2,
                HarpyI18n.t("fab.members", "members"), false, true, new Runnable() {
            @Override
            public void run() {
                host.onListMembers();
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
        topActions.setFloatingMode(floating);
    }

    @Override
    public void onShow() {
        topActions.notifyChanged();
        if (rootView == null) return;
        if (skipNextOnShowInfo) {
            skipNextOnShowInfo = false;
            return;
        }
        if (!listId.isEmpty() && HarpyBackend.isReady()) {
            fetchListInfo();
        }
    }

    String getListId() {
        return listId;
    }

    String getDisplayName() {
        return displayName;
    }

    @Override
    public View onCreateView() {
        if (rootView != null) return rootView;

        rootView = new LinearLayout(activity);
        rootView.setOrientation(LinearLayout.VERTICAL);

        View topSpacer = new View(activity);
        rootView.addView(topSpacer, new LinearLayout.LayoutParams(-1, topInsetPx));

        LinearLayout headerWrap = new LinearLayout(activity);
        headerWrap.setOrientation(LinearLayout.VERTICAL);
        headerWrap.setPadding(dp(16), 0, dp(16), 0);
        headerWrap.addView(buildHeader());
        headerWrap.addView(buildActionRow());
        rootView.addView(headerWrap, new LinearLayout.LayoutParams(-1, -2));

        FrameLayout body = new FrameLayout(activity);

        listView = new ListView(activity);
        listView.setDivider(null);
        listView.setDividerHeight(0);
        listView.setCacheColorHint(Color.TRANSPARENT);
        listView.setSelector(android.R.color.transparent);
        listView.setClipToPadding(false);
        listView.setPadding(dp(16), dp(8), dp(16), dp(24));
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
        loadingColumn.setPadding(dp(16), dp(8), dp(16), dp(24));
        addLoadingCards();
        body.addView(loadingColumn, new FrameLayout.LayoutParams(-1, -1));

        emptyBox = buildEmptyBox();
        body.addView(emptyBox, new FrameLayout.LayoutParams(-1, -1));

        errorView = new ErrorRetryView(activity, theme, null, new Runnable() {
            @Override
            public void run() {
                loadError = false;
                fetchListTimelineViaGraphql();
            }
        });
        errorView.setVisibility(View.GONE);
        body.addView(errorView, new FrameLayout.LayoutParams(-1, -1));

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

        if (!listId.isEmpty() && HarpyBackend.isReady()) {
            skipNextOnShowInfo = true;
            fetchListInfo();
            fetchListTimelineViaGraphql();
        } else {
            startSkeletonCycle();
        }
        return rootView;
    }

    private void triggerRefresh() {
        if (pullRefresh != null && adapter != null && adapter.getCount() > 0) {
            pullRefresh.setRefreshing(true);
        }
        if (!listId.isEmpty() && HarpyBackend.isReady()) {
            fetchListInfo();
            fetchListTimelineViaGraphql();
            return;
        }
        if (adapter == null || adapter.getCount() == 0) {
            startSkeletonCycle();
        }
    }

    private void fetchListTimelineViaGraphql() {
        if (listId.isEmpty() || !HarpyBackend.isReady()) return;
        handler.removeCallbacks(showEmptyRunnable);
        loadError = false;
        if (unfilteredModels.isEmpty()) {
            showingLoading = true;
            applyState();
        }
        HarpyBackend.get().timelines().fetchTimeline(BackendServices.TimelineKind.LIST_TIMELINE, listId, null, new BackendTypes.Callback<BackendTypes.PageResult<TweetModel>>() {
                    @Override
                    public void onSuccess(final BackendTypes.PageResult<TweetModel> page) {
                        if (destroyed) return;
                        activity.runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                if (destroyed || adapter == null) return;
                                showingLoading = false;
                                if (pullRefresh != null) pullRefresh.setRefreshing(false);
                                if (true && !false) {
                                    loadError = false;
                                    if (!page.items.isEmpty()) {
                                        nextCursor = page.bottomCursor;
                                        unfilteredModels.clear();
                                        unfilteredModels.addAll(page.items);
                                    }
                                } else {
                                    loadError = true;
                                }
                                applyFilteredModels();
                            }
                        });
                    
                    }

                    @Override
                    public void onError(BackendTypes.Error err) {
                        if (destroyed) return;
                        activity.runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                if (destroyed || adapter == null) return;
                                showingLoading = false;
                                if (pullRefresh != null) pullRefresh.setRefreshing(false);
                                if (false && !true) {
                                    loadError = false;
                                    if (!java.util.Collections.<TweetModel>emptyList().isEmpty()) {
                                        nextCursor = "";
                                        unfilteredModels.clear();
                                        unfilteredModels.addAll(java.util.Collections.<TweetModel>emptyList());
                                    }
                                } else {
                                    loadError = true;
                                }
                                applyFilteredModels();
                            }
                        });
                    
                    }
                });
    }

    private void loadMore() {
        if (loadingMore || nextCursor == null || nextCursor.isEmpty()
                || listId.isEmpty() || !HarpyBackend.isReady()) {
            return;
        }
        loadingMore = true;
        HarpyBackend.get().timelines().fetchTimeline(BackendServices.TimelineKind.LIST_TIMELINE, listId, nextCursor, new BackendTypes.Callback<BackendTypes.PageResult<TweetModel>>() {
                    @Override
                    public void onSuccess(final BackendTypes.PageResult<TweetModel> page) {
                        if (destroyed) return;
                        activity.runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                loadingMore = false;
                                if (destroyed || false || false) return;
                                nextCursor = page.bottomCursor;
                                if (page.items != null && !page.items.isEmpty()) {
                                    for (TweetModel model : page.items) {
                                        if (model == null) continue;
                                        boolean exists = false;
                                        for (TweetModel existing : unfilteredModels) {
                                            if (existing != null && model.tweetId > 0
                                                    && existing.tweetId == model.tweetId) {
                                                exists = true;
                                                break;
                                            }
                                        }
                                        if (!exists) unfilteredModels.add(model);
                                    }
                                    applyFilteredModels();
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
                                loadingMore = false;
                                if (destroyed || true || true) return;
                                nextCursor = "";
                                if (java.util.Collections.<TweetModel>emptyList() != null && !java.util.Collections.<TweetModel>emptyList().isEmpty()) {
                                    for (TweetModel model : java.util.Collections.<TweetModel>emptyList()) {
                                        if (model == null) continue;
                                        boolean exists = false;
                                        for (TweetModel existing : unfilteredModels) {
                                            if (existing != null && model.tweetId > 0
                                                    && existing.tweetId == model.tweetId) {
                                                exists = true;
                                                break;
                                            }
                                        }
                                        if (!exists) unfilteredModels.add(model);
                                    }
                                    applyFilteredModels();
                                }
                            }
                        });
                    
                    }
                });
    }

    void setFilterState(FilterState state) {
        filterState = state;
        topActions.notifyChanged();
        applyFilteredModels();
    }

    private void applyFilteredModels() {
        if (adapter == null) return;
        List<TweetModel> out = new ArrayList<>();
        for (TweetModel m : unfilteredModels) {
            if (filterState != null && filterState.shouldHide(m, activity)) continue;
            out.add(m);
        }
        adapter.setModels(out);
        applyState();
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
                                    if (adapter != null) adapter.notifyDataSetChanged();;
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
                                    if (adapter != null) adapter.notifyDataSetChanged();;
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
    private View buildHeader() {
        FrameLayout header = new FrameLayout(activity);

        backView = HarpyIcons.create(
                activity, HarpyIcons.Icon.BACK_CHEVRON, dp(20), theme.text);
        backView.setPadding(dp(10), dp(10), dp(10), dp(10));
        HarpyA11y.button(backView, HarpyI18n.t("common.back", "back"));
        backView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                host.onListTimelineBack();
            }
        });
        header.addView(backView, new FrameLayout.LayoutParams(dp(40), dp(40),
                Gravity.CENTER_VERTICAL | Gravity.START));

        LinearLayout titleRow = new LinearLayout(activity);
        titleRow.setOrientation(LinearLayout.HORIZONTAL);
        titleRow.setGravity(Gravity.CENTER_VERTICAL);

        lockView = HarpyIcons.create(activity, HarpyIcons.Icon.LOCK, dp(14), theme.accent);
        lockView.setVisibility(currentPrivate ? View.VISIBLE : View.GONE);
        HarpyA11y.decorative(lockView);
        LinearLayout.LayoutParams lockLp = new LinearLayout.LayoutParams(dp(14), dp(14));
        lockLp.rightMargin = dp(4);
        titleRow.addView(lockView, lockLp);

        titleView = new TextView(activity);
        titleView.setText(currentName);
        titleView.setTextSize(20 + theme.fontDelta);
        titleView.setTypeface(Fonts.comfortaaLight(activity));
        titleView.setTextColor(theme.text);
        titleView.setGravity(Gravity.CENTER);
        titleView.setSingleLine(true);
        titleView.setEllipsize(TextUtils.TruncateAt.END);
        titleView.setMaxWidth(Math.max(dp(80),
                HarpyLayout.pageContentWidthPx(activity) - dp(112)));
        titleRow.addView(titleView, new LinearLayout.LayoutParams(-2, -2));

        FrameLayout.LayoutParams tp = new FrameLayout.LayoutParams(-2, -2, Gravity.CENTER);
        tp.leftMargin = dp(48);
        tp.rightMargin = dp(48);
        header.addView(titleRow, tp);

        moreView = HarpyIcons.create(
                activity, HarpyIcons.Icon.ELLIPSIS_VERTICAL, dp(20), theme.text);
        moreView.setPadding(dp(10), dp(10), dp(10), dp(10));
        moreView.setBackground(HarpyButtons.transparentRipple(activity, theme, 20));
        HarpyA11y.button(moreView, HarpyI18n.t("action.more", "more actions"));
        moreView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showListMenu(v);
            }
        });
        header.addView(moreView, new FrameLayout.LayoutParams(dp(40), dp(40),
                Gravity.CENTER_VERTICAL | Gravity.END));
        return header;
    }

    private void fetchListInfo() {
        if (listId.isEmpty() || !HarpyBackend.isReady() || HarpyBackend.get() == null) return;
        HarpyBackend.get().lists().fetchListById(listId,
                new BackendTypes.Callback<ListModel>() {
                    @Override
                    public void onSuccess(final ListModel list) {
                        if (destroyed || list == null) return;
                        activity.runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                if (destroyed) return;
                                applyListModel(list);
                            }
                        });
                    }

                    @Override
                    public void onError(BackendTypes.Error err) {
                        // Keep the constructor-provided title and default menu flags.
                    }
                });
    }

    private void applyListModel(ListModel list) {
        if (list == null) return;
        listModel = list;
        if (list.name != null && !list.name.trim().isEmpty()) {
            currentName = list.name;
        }
        currentDescription = list.description != null ? list.description : "";
        currentPrivate = list.isPrivate;
        currentMuted = list.muted;
        currentFollowing = list.following;
        currentOwned = list.isOwned;
        if (titleView != null) titleView.setText(currentName);
        if (lockView != null) {
            lockView.setVisibility(currentPrivate ? View.VISIBLE : View.GONE);
        }
    }

    private void showListMenu(View anchor) {
        if (anchor == null) return;
        List<HarpyMenu.Item> items = new ArrayList<>();
        items.add(new HarpyMenu.Item(HarpyIcons.Icon.EDIT,
                HarpyI18n.t("common.edit", "edit"), false, false, new Runnable() {
            @Override
            public void run() {
                host.onListEdit(listId, currentName, currentDescription, currentPrivate);
            }
        }));
        items.add(new HarpyMenu.Item(HarpyIcons.Icon.PERSON_2,
                HarpyI18n.t("lists.members", "members"), false, false, new Runnable() {
            @Override
            public void run() {
                host.onListMembers();
            }
        }));
        items.add(new HarpyMenu.Item(
                currentMuted ? HarpyIcons.Icon.EYE_SLASH : HarpyIcons.Icon.EYE,
                currentMuted
                        ? HarpyI18n.t("lists.unmute", "unmute notifications")
                        : HarpyI18n.t("lists.mute", "mute notifications"),
                false, false, new Runnable() {
            @Override
            public void run() {
                toggleMute();
            }
        }));
        items.add(new HarpyMenu.Item(
                currentFollowing ? HarpyIcons.Icon.CLOSE : HarpyIcons.Icon.PLUS,
                currentFollowing
                        ? HarpyI18n.t("lists.unsubscribe", "unsubscribe")
                        : HarpyI18n.t("lists.subscribe", "subscribe"),
                false, false, new Runnable() {
            @Override
            public void run() {
                toggleSubscribed();
            }
        }));
        if (currentOwned) {
            items.add(new HarpyMenu.Item(HarpyIcons.Icon.DELETE,
                    HarpyI18n.t("common.delete", "delete"), false, true, new Runnable() {
                @Override
                public void run() {
                    confirmDelete();
                }
            }));
        }
        HarpyMenu.show(anchor, theme, items);
    }

    private void toggleMute() {
        if (listId.isEmpty() || !HarpyBackend.isReady() || HarpyBackend.get() == null) {
            HarpyToast.show(activity, theme,
                    HarpyI18n.t("common.load_failed", "something went wrong"), false);
            return;
        }
        final boolean target = !currentMuted;
        HarpyBackend.get().lists().setListMuted(listId, target,
                new BackendTypes.Callback<Boolean>() {
                    @Override
                    public void onSuccess(final Boolean ok) {
                        if (destroyed) return;
                        activity.runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                if (destroyed) return;
                                if (ok != null && !ok.booleanValue()) {
                                    HarpyToast.show(activity, theme,
                                            HarpyI18n.t("action.failed", "action failed"), false);
                                    return;
                                }
                                currentMuted = target;
                                if (listModel != null) listModel.muted = target;
                                HarpyToast.show(activity, theme, target
                                        ? HarpyI18n.t("lists.muted_toast",
                                                "notifications muted")
                                        : HarpyI18n.t("lists.unmuted_toast",
                                                "notifications unmuted"), false);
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
                                HarpyToast.show(activity, theme,
                                        errorText(err, HarpyI18n.t("action.failed",
                                                "action failed")), false);
                            }
                        });
                    }
                });
    }

    private void toggleSubscribed() {
        if (listId.isEmpty() || !HarpyBackend.isReady() || HarpyBackend.get() == null) {
            HarpyToast.show(activity, theme,
                    HarpyI18n.t("common.load_failed", "something went wrong"), false);
            return;
        }
        final boolean target = !currentFollowing;
        HarpyBackend.get().lists().setListSubscribed(listId, target,
                new BackendTypes.Callback<Boolean>() {
                    @Override
                    public void onSuccess(final Boolean ok) {
                        if (destroyed) return;
                        activity.runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                if (destroyed) return;
                                if (ok != null && !ok.booleanValue()) {
                                    HarpyToast.show(activity, theme,
                                            HarpyI18n.t("action.failed", "action failed"), false);
                                    return;
                                }
                                currentFollowing = target;
                                if (listModel != null) listModel.following = target;
                                HarpyToast.show(activity, theme, target
                                        ? HarpyI18n.t("lists.subscribed_toast", "subscribed")
                                        : HarpyI18n.t("lists.unsubscribed_toast",
                                                "unsubscribed"), false);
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
                                HarpyToast.show(activity, theme,
                                        errorText(err, HarpyI18n.t("action.failed",
                                                "action failed")), false);
                            }
                        });
                    }
                });
    }

    private void confirmDelete() {
        if (listId.isEmpty()) return;
        new HarpyDialog.Builder(activity, theme)
                .title(HarpyI18n.t("lists.delete_title", "delete list?"))
                .message(HarpyI18n.tf("lists.delete_message_named",
                        "delete \"%s\"? this cannot be undone", currentName))
                .negativeButton(HarpyI18n.t("common.cancel", "cancel"), null)
                .positiveButton(HarpyI18n.t("common.delete", "delete"), true,
                        new View.OnClickListener() {
                            @Override
                            public void onClick(View v) {
                                deleteList();
                            }
                        })
                .show();
    }

    private void deleteList() {
        if (listId.isEmpty() || !HarpyBackend.isReady() || HarpyBackend.get() == null) {
            HarpyToast.show(activity, theme,
                    HarpyI18n.t("common.load_failed", "something went wrong"), false);
            return;
        }
        HarpyBackend.get().lists().deleteList(listId,
                new BackendTypes.Callback<Boolean>() {
                    @Override
                    public void onSuccess(final Boolean ok) {
                        if (destroyed) return;
                        activity.runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                if (destroyed) return;
                                if (ok != null && !ok.booleanValue()) {
                                    HarpyToast.show(activity, theme,
                                            HarpyI18n.t("action.failed", "action failed"), false);
                                    return;
                                }
                                HarpyToast.show(activity, theme,
                                        HarpyI18n.t("lists.deleted", "list deleted"), false);
                                host.onListTimelineBack();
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
                                HarpyToast.show(activity, theme,
                                        errorText(err, HarpyI18n.t("action.failed",
                                                "action failed")), false);
                            }
                        });
                    }
                });
    }

    private String errorText(BackendTypes.Error err, String fallback) {
        if (err != null && err.message != null && !err.message.trim().isEmpty()) {
            return err.message;
        }
        return fallback;
    }

    /** Spec: [Refresh] <spacer> [Members] [Filter], no Compose button. */
    private LinearLayout buildActionRow() {
        LinearLayout row = topActions.createRow();
        row.setPadding(0, dp(8), 0, dp(8));
        return row;
    }

    private void addLoadingCards() {
        if (loadingColumn == null) return;
        loadingColumn.removeAllViews();
        for (int i = 0; i < SKELETON_CARDS; i++) {
            View card = Shimmer.tweetPlaceholder(activity, theme);
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, -2);
            if (i > 0) params.topMargin = dp(12);
            loadingColumn.addView(card, params);
        }
    }

    private LinearLayout buildEmptyBox() {
        LinearLayout box = new LinearLayout(activity);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setGravity(Gravity.CENTER);
        box.setPadding(dp(24), dp(16), dp(24), dp(16));

        emptyText = new TextView(activity);
        emptyText.setText(HarpyI18n.t("timeline.empty", "no tweets found"));
        emptyText.setTextSize(20);
        emptyText.setTypeface(Fonts.comfortaaLight(activity));
        emptyText.setTextColor(theme.subtext);
        emptyText.setGravity(Gravity.CENTER);
        box.addView(emptyText);

        openButton = new TextView(activity);
        openButton.setText(HarpyI18n.t("lists.view_members", "view members"));
        openButton.setTextSize(14);
        openButton.setTypeface(Fonts.comfortaa(activity, false));
        openButton.setGravity(Gravity.CENTER);
        openButton.setPadding(dp(18), dp(10), dp(18), dp(10));
        paintOpenButton(theme);
        openButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                host.onListMembers();
            }
        });
        LinearLayout.LayoutParams openParams = new LinearLayout.LayoutParams(-2, -2);
        openParams.topMargin = dp(16);
        openParams.gravity = Gravity.CENTER_HORIZONTAL;
        box.addView(openButton, openParams);
        return box;
    }

    private void paintOpenButton(HarpyTheme current) {
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(current.card);
        bg.setCornerRadius(dp(12));
        openButton.setBackground(bg);
        openButton.setTextColor(current.accent);
    }

    private void startSkeletonCycle() {
        handler.removeCallbacks(showEmptyRunnable);
        showingLoading = true;
        applyState();
        if (destroyed) return;
        handler.postDelayed(showEmptyRunnable, SKELETON_DELAY_MS);
    }

    private void applyState() {
        boolean hasTweets = adapter != null && adapter.getCount() > 0;
        if (loadingColumn != null) {
            loadingColumn.setVisibility(!hasTweets && showingLoading ? View.VISIBLE : View.GONE);
        }
        if (errorView != null) {
            errorView.setVisibility(!hasTweets && !showingLoading && loadError
                    ? View.VISIBLE : View.GONE);
        }
        if (emptyBox != null) {
            emptyBox.setVisibility(!hasTweets && !showingLoading && !loadError
                    ? View.VISIBLE : View.GONE);
        }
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
                wrapper.setPadding(0, 0, 0, dp(16));
                card = new TweetCardView(activity, theme, ListTimelinePage.this);
                wrapper.addView(card, new FrameLayout.LayoutParams(-1, -2));
            }
            card.setTheme(theme);
            TweetModel item = models.get(position);
            card.bind(item);
            card.setDetailSelected(selectedDetailTweetId > 0 && item != null
                    && item.tweetId == selectedDetailTweetId);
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
                applyFilteredModels();
            }
        });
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
    public void onThemeChanged(HarpyTheme newTheme) {
        if (newTheme == null) return;
        theme = newTheme;
        if (pullRefresh != null) pullRefresh.setTheme(theme);
        if (backView != null) HarpyIcons.setColor(backView, theme.text);
        if (titleView != null) titleView.setTextColor(theme.text);
        if (lockView != null) HarpyIcons.setColor(lockView, theme.accent);
        if (moreView != null) {
            HarpyIcons.setColor(moreView, theme.text);
            moreView.setBackground(HarpyButtons.transparentRipple(activity, theme, 20));
        }
        topActions.setTheme(theme);
        if (emptyText != null) emptyText.setTextColor(theme.subtext);
        if (openButton != null) paintOpenButton(theme);
        addLoadingCards();
        if (adapter != null) adapter.notifyDataSetChanged();
        applyState();
    }

    @Override
    public void onFilterStateChanged() {
        if (destroyed) return;
        filterState = FilterState.current;
        topActions.notifyChanged();
        applyFilteredModels();
        if (adapter != null) adapter.notifyDataSetChanged();
    }

    @Override
    public void onWindowSizeChanged(HarpyLayout layout) {
        if (adapter != null) adapter.notifyDataSetChanged();
        if (listView != null) listView.requestLayout();
    }

    @Override
    public boolean supportsDetail() {
        return tabMode;
    }

    private long selectedDetailTweetId;

    List<TweetModel> getModels() {
        return new ArrayList<>(unfilteredModels);
    }

    @Override
    public void setSelectedDetailTweetId(long tweetId) {
        long next = tweetId > 0 ? tweetId : 0L;
        if (selectedDetailTweetId == next) return;
        selectedDetailTweetId = next;
        if (adapter != null) adapter.notifyDataSetChanged();
    }

    @Override
    public boolean onBackPressed() {
        if (tabMode) return false;
        host.onListTimelineBack();
        return true;
    }

    @Override
    public void onDestroy() {
        destroyed = true;
        handler.removeCallbacks(showEmptyRunnable);
    }

    private int dp(float value) {
        return HarpySpacing.dp(activity, value);
    }
}
