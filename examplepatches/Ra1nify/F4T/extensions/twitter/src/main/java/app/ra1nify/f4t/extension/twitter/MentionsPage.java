package app.ra1nify.f4t.extension.twitter;

import android.app.Activity;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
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
import android.widget.Toast;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import app.ra1nify.f4t.extension.twitter.backend.HarpyBackend;
import app.ra1nify.f4t.extension.twitter.backend.BackendTypes;
import app.ra1nify.f4t.extension.twitter.backend.BackendServices;

/**
 * Mentions / Notifications tab (PAGE_MENTIONS): refresh-only top action bar,
 * renders both UrtNotification (g0) notification cards and mixed TweetModel (j1) cards.
 */
final class MentionsPage implements HarpyPage, TweetCardView.Listener {

    private static final class Entry {
        final NotificationModel notification;
        final TweetModel tweet;

        Entry(NotificationModel notification, TweetModel tweet) {
            this.notification = notification;
            this.tweet = tweet;
        }
    }

    private final Activity activity;
    private final TimelinePage.Host host;
    private final int topInsetPx;
    private HarpyTheme theme;

    private FrameLayout rootView;
    private ListView listView;
    private MentionsAdapter adapter;
    private final PageTopActions topActions;
    private LinearLayout loadingBox;
    private LinearLayout emptyBox;
    private TextView emptyText;
    private ErrorRetryView errorView;
    private boolean showingLoading;
    private boolean loadError;

    private final ExecutorService convertPool = Executors.newSingleThreadExecutor();
    private volatile boolean destroyed;
    private HarpyPullToRefreshLayout pullRefresh;
    private boolean loadingMore;
    private int notificationsGeneration;
    private String nextCursor = "";
    private final List<Object> directItems = new ArrayList<>();
    private static final BackendServices.TimelineKind[] NOTIF_KINDS = {
            BackendServices.TimelineKind.NOTIFICATIONS_ALL,
            BackendServices.TimelineKind.NOTIFICATIONS_MENTIONS,
            BackendServices.TimelineKind.NOTIFICATIONS_PRIORITY,
            BackendServices.TimelineKind.NOTIFICATIONS_SUPER_FOLLOWERS
    };
    private int activeNotificationTab = 0;
    private final TextView[] notificationTabViews = new TextView[4];

    MentionsPage(Activity activity, TimelinePage.Host host, HarpyTheme theme, int topInsetPx) {
        this.activity = activity;
        this.host = host;
        this.theme = theme;
        this.topInsetPx = topInsetPx;
        this.topActions = new PageTopActions(activity, theme, "mentions",
                new PageTopActions.Provider() {
                    @Override
                    public List<PageAction> actions() {
                        return buildPageActions();
                    }
                });
    }

    private List<PageAction> buildPageActions() {
        List<PageAction> actions = new ArrayList<>();
        actions.add(new PageAction(HarpyIcons.Icon.REFRESH,
                HarpyI18n.t("common.refresh", "refresh"), false, false, new Runnable() {
            @Override
            public void run() {
                triggerRefresh(true);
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

        rootView = new FrameLayout(activity);
        listView = new ListView(activity);
        listView.setDivider(null);
        listView.setDividerHeight(0);
        listView.setCacheColorHint(Color.TRANSPARENT);
        listView.setSelector(android.R.color.transparent);
        listView.setClipToPadding(false);
        listView.setPadding(dp(16), 0, dp(16), dp(24));

        LinearLayout headerBox = new LinearLayout(activity);
        headerBox.setOrientation(LinearLayout.VERTICAL);
        View topSpacer = new View(activity);
        headerBox.addView(topSpacer, new LinearLayout.LayoutParams(-1, topInsetPx));
        LinearLayout actionRow = topActions.createRow();
        actionRow.setPadding(0, dp(8), 0, dp(12));
        headerBox.addView(actionRow);
        headerBox.addView(buildNotificationTabs());
        listView.addHeaderView(headerBox, null, false);

        adapter = new MentionsAdapter();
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
        pullRefresh = new HarpyPullToRefreshLayout(activity, theme);
        pullRefresh.setTopOffsetPx(topInsetPx);
        pullRefresh.setScrollTarget(listView);
        pullRefresh.setOnRefreshListener(new HarpyPullToRefreshLayout.OnRefreshListener() {
            @Override
            public void onRefresh() {
                triggerRefresh(false);
            }
        });
        pullRefresh.addView(listView, new FrameLayout.LayoutParams(-1, -1));
        rootView.addView(pullRefresh, new FrameLayout.LayoutParams(-1, -1));

        loadingBox = new LinearLayout(activity);
        loadingBox.setOrientation(LinearLayout.VERTICAL);
        loadingBox.setPadding(dp(16), topInsetPx + dp(68), dp(16), dp(24));
        for (int i = 0; i < 6; i++) {
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
            if (i > 0) lp.topMargin = dp(12);
            loadingBox.addView(Shimmer.tweetPlaceholder(activity, theme), lp);
        }
        loadingBox.setVisibility(View.GONE);
        rootView.addView(loadingBox, new FrameLayout.LayoutParams(-1, -1));

        emptyBox = new LinearLayout(activity);
        emptyBox.setOrientation(LinearLayout.VERTICAL);
        emptyBox.setGravity(Gravity.CENTER);
        emptyBox.setPadding(dp(24), topInsetPx + dp(72), dp(24), dp(24));
        emptyText = new TextView(activity);
        emptyText.setText(HarpyI18n.t("mentions.empty", "no tweets found"));
        emptyText.setTextSize(18);
        emptyText.setTypeface(Fonts.comfortaaLight(activity));
        emptyText.setTextColor(theme.subtext);
        emptyText.setGravity(Gravity.CENTER);
        emptyBox.addView(emptyText);
        rootView.addView(emptyBox, new FrameLayout.LayoutParams(-1, -1));

        errorView = new ErrorRetryView(activity, theme, null, new Runnable() {
            @Override
            public void run() {
                loadError = false;
                if (errorView != null) errorView.setVisibility(View.GONE);
                triggerRefresh(false);
            }
        });
        errorView.setPadding(dp(24), topInsetPx + dp(72), dp(24), dp(24));
        errorView.setVisibility(View.GONE);
        rootView.addView(errorView, new FrameLayout.LayoutParams(-1, -1));

        if (!directItems.isEmpty()) {
            submitItems(directItems);
        } else if (HarpyBackend.isReady()) {
            showingLoading = true;
            if (loadingBox != null) loadingBox.setVisibility(View.VISIBLE);
            if (emptyBox != null) emptyBox.setVisibility(View.GONE);
        }
        if (HarpyBackend.isReady()) fetchGraphqlNotifications(null);
        return rootView;
    }

    private View buildNotificationTabs() {
        android.widget.HorizontalScrollView scroll =
                new android.widget.HorizontalScrollView(activity);
        scroll.setHorizontalScrollBarEnabled(false);
        scroll.setOverScrollMode(View.OVER_SCROLL_NEVER);
        scroll.setFillViewport(false);
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(0, 0, 0, dp(10));
        String[] labels = {
                HarpyI18n.t("notifications.tab_all", "all"),
                HarpyI18n.t("notifications.tab_mentions", "mentions"),
                HarpyI18n.t("notifications.tab_priority", "priority"),
                HarpyI18n.t("notifications.tab_super_followers", "super followers")
        };
        for (int i = 0; i < labels.length; i++) {
            final int index = i;
            TextView tab = new TextView(activity);
            tab.setText(labels[i]);
            tab.setTextSize(14 + theme.fontDelta);
            tab.setTypeface(Fonts.comfortaa(activity, false));
            tab.setSingleLine(true);
            tab.setPadding(dp(14), dp(8), dp(14), dp(8));
            tab.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    selectNotificationTab(index);
                }
            });
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-2, dp(36));
            if (i > 0) lp.leftMargin = dp(6);
            row.addView(tab, lp);
            notificationTabViews[i] = tab;
        }
        restyleNotificationTabs();
        scroll.addView(row, new android.widget.HorizontalScrollView.LayoutParams(
                android.widget.HorizontalScrollView.LayoutParams.WRAP_CONTENT,
                android.widget.HorizontalScrollView.LayoutParams.WRAP_CONTENT));
        return scroll;
    }

    private void restyleNotificationTabs() {
        for (int i = 0; i < notificationTabViews.length; i++) {
            TextView tab = notificationTabViews[i];
            if (tab == null) continue;
            boolean selected = i == activeNotificationTab;
            GradientDrawable bg = new GradientDrawable();
            bg.setColor(selected ? theme.alternateCard : theme.card);
            bg.setCornerRadius(dp(12));
            tab.setBackground(bg);
            tab.setTextColor(selected ? theme.primary : theme.subtext);
            HarpyA11y.tab(tab, tab.getText(), selected);
        }
    }

    private void selectNotificationTab(int index) {
        if (index < 0 || index >= NOTIF_KINDS.length || index == activeNotificationTab) return;
        activeNotificationTab = index;
        notificationsGeneration++;
        directItems.clear();
        nextCursor = "";
        loadingMore = false;
        loadError = false;
        showingLoading = true;
        restyleNotificationTabs();
        if (adapter != null) adapter.setEntries(new ArrayList<Entry>());
        if (errorView != null) errorView.setVisibility(View.GONE);
        if (emptyBox != null) emptyBox.setVisibility(View.GONE);
        if (loadingBox != null) loadingBox.setVisibility(View.VISIBLE);
        if (pullRefresh != null) pullRefresh.setRefreshing(false);
        if (HarpyBackend.isReady()) fetchGraphqlNotifications(null);
    }

    private void triggerRefresh(boolean showToast) {
        if (pullRefresh != null && adapter != null && adapter.getCount() > 0) {
            pullRefresh.setRefreshing(true);
        }
        if (HarpyBackend.isReady()) {
            fetchGraphqlNotifications(null);
        } else if (adapter == null || adapter.getCount() == 0) {
            loadError = true;
            if (errorView != null) errorView.setVisibility(View.VISIBLE);
        }
        if (showToast) {
            HarpyToast.show(activity, theme,
                    HarpyI18n.t("mentions.refreshing", "refreshing mentions"),
                    false);
        }
    }

    void prefetchNotifications() {
        if (HarpyBackend.isReady()) fetchGraphqlNotifications(null);
    }

    void resetForAccountSwitch() {
        notificationsGeneration++;
        directItems.clear();
        nextCursor = "";
        loadingMore = false;
        loadError = false;
        submitItems(new java.util.ArrayList<>());
    }

    private void fetchGraphqlNotifications(final String cursor) {
        if (destroyed) return;
        final int generation = ++notificationsGeneration;
        final boolean isInitial = cursor == null || cursor.isEmpty();
        if (!isInitial) {
            loadingMore = true;
        } else if (adapter == null || adapter.getCount() == 0) {
            showingLoading = true;
            if (loadingBox != null) loadingBox.setVisibility(View.VISIBLE);
            if (emptyBox != null) emptyBox.setVisibility(View.GONE);
            if (errorView != null) errorView.setVisibility(View.GONE);
        }
        final BackendServices.TimelineKind kind = NOTIF_KINDS[activeNotificationTab];
        HarpyBackend.get().timelines().fetchTimeline(kind, null, cursor, new BackendTypes.Callback<BackendTypes.PageResult<TweetModel>>() {
                    @Override
                    public void onSuccess(final BackendTypes.PageResult<TweetModel> page) {
                        if (destroyed) return;
                        activity.runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                if (generation != notificationsGeneration) return;
                                loadingMore = false;
                                if (destroyed) return;
                                if (isInitial) {
                                    showingLoading = false;
                                    if (loadingBox != null) loadingBox.setVisibility(View.GONE);
                                }
                                boolean isError = false || false;
                                boolean emptyOrError = isError
                                        || (isInitial && page.items.isEmpty());
                                if (emptyOrError) {
                                    if (pullRefresh != null) pullRefresh.setRefreshing(false);
                                    if (isInitial && (adapter == null || adapter.getCount() == 0)) {
                                        if (isError) {
                                            loadError = true;
                                            if (emptyBox != null) emptyBox.setVisibility(View.GONE);
                                            if (errorView != null) {
                                                errorView.setVisibility(View.VISIBLE);
                                            }
                                        } else {
                                            loadError = false;
                                            if (errorView != null) {
                                                errorView.setVisibility(View.GONE);
                                            }
                                            if (emptyBox != null) {
                                                emptyBox.setVisibility(View.VISIBLE);
                                            }
                                        }
                                    }
                                    return;
                                }
                                loadError = false;
                                if (errorView != null) errorView.setVisibility(View.GONE);
                                nextCursor = page.bottomCursor;
                                if (isInitial) {
                                    directItems.clear();
                                    directItems.addAll(page.items);
                                } else {
                                    appendUnique(directItems, page.items);
                                }
                                if (pullRefresh != null) pullRefresh.setRefreshing(false);
                                host.onNotificationsUpdated(new ArrayList<Object>(directItems));
                                submitItems(directItems);
                            }
                        });
                    
                    }

                    @Override
                    public void onError(BackendTypes.Error err) {
                        if (destroyed) return;
                        activity.runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                if (generation != notificationsGeneration) return;
                                loadingMore = false;
                                if (destroyed) return;
                                if (isInitial) {
                                    showingLoading = false;
                                    if (loadingBox != null) loadingBox.setVisibility(View.GONE);
                                }
                                boolean isError = true || true;
                                boolean emptyOrError = isError
                                        || (isInitial && java.util.Collections.<TweetModel>emptyList().isEmpty());
                                if (emptyOrError) {
                                    if (pullRefresh != null) pullRefresh.setRefreshing(false);
                                    if (isInitial && (adapter == null || adapter.getCount() == 0)) {
                                        if (isError) {
                                            loadError = true;
                                            if (emptyBox != null) emptyBox.setVisibility(View.GONE);
                                            if (errorView != null) {
                                                errorView.setVisibility(View.VISIBLE);
                                            }
                                        } else {
                                            loadError = false;
                                            if (errorView != null) {
                                                errorView.setVisibility(View.GONE);
                                            }
                                            if (emptyBox != null) {
                                                emptyBox.setVisibility(View.VISIBLE);
                                            }
                                        }
                                    }
                                    return;
                                }
                                loadError = false;
                                if (errorView != null) errorView.setVisibility(View.GONE);
                                nextCursor = "";
                                if (isInitial) {
                                    directItems.clear();
                                    directItems.addAll(java.util.Collections.<TweetModel>emptyList());
                                } else {
                                    appendUnique(directItems, java.util.Collections.<TweetModel>emptyList());
                                }
                                if (pullRefresh != null) pullRefresh.setRefreshing(false);
                                host.onNotificationsUpdated(new ArrayList<Object>(directItems));
                                submitItems(directItems);
                            }
                        });
                    
                    }
                });
    }

    private void loadMore() {
        if (destroyed || loadingMore || nextCursor == null || nextCursor.isEmpty()
                || !HarpyBackend.isReady()) {
            return;
        }
        fetchGraphqlNotifications(nextCursor);
    }

    private static void appendUnique(List<Object> target, List<?> incoming) {
        if (incoming == null) return;
        for (Object item : incoming) {
            if (item == null) continue;
            boolean exists = false;
            NotificationModel parsed = NotificationModel.fromItem(item);
            for (Object existing : target) {
                NotificationModel current = NotificationModel.fromItem(existing);
                if (parsed != null && current != null) {
                    if (!parsed.notificationId.isEmpty()
                            && parsed.notificationId.equals(current.notificationId)) {
                        exists = true;
                        break;
                    }
                    if (parsed.notificationId.isEmpty()
                            && parsed.message.equals(current.message)
                            && parsed.timestampMs == current.timestampMs) {
                        exists = true;
                        break;
                    }
                } else if (item.equals(existing)) {
                    exists = true;
                    break;
                }
            }
            if (!exists) target.add(item);
        }
    }

    private void submitItems(final List<Object> rawItems) {
        if (destroyed || convertPool.isShutdown()) return;
        final int submitGeneration = notificationsGeneration;
        final List<Object> snapshot = rawItems != null
                ? new ArrayList<Object>(rawItems) : new ArrayList<Object>();
        try {
            convertPool.execute(new Runnable() {
                @Override
                public void run() {
                    final List<Entry> parsed = new ArrayList<>();
                    for (Object item : snapshot) {
                        if (item instanceof NotificationModel) {
                            parsed.add(new Entry((NotificationModel) item, null));
                            continue;
                        }
                        if (item instanceof TweetModel) {
                            TweetModel tweet = (TweetModel) item;
                            if (tweet.isNotification) {
                                NotificationModel notif = NotificationModel.fromTweet(tweet);
                                if (notif != null) {
                                    boolean hasTweet = tweet.tweetId > 0L
                                            || (tweet.text != null && !tweet.text.isEmpty())
                                            || (tweet.authorHandle != null
                                                && !tweet.authorHandle.isEmpty())
                                            || !tweet.mediaUrls.isEmpty();
                                    if (hasTweet && FilterState.isHiddenTweet(activity, tweet.tweetId)) {
                                        continue;
                                    }
                                    parsed.add(new Entry(notif, hasTweet ? tweet : null));
                                }
                                continue;
                            }
                            if (!tweet.text.isEmpty() || !tweet.authorHandle.isEmpty()
                                    || !tweet.mediaUrls.isEmpty()) {
                                if (!FilterState.isHiddenTweet(activity, tweet.tweetId)) {
                                    parsed.add(new Entry(null, tweet));
                                }
                            }
                            continue;
                        }
                        NotificationModel notif = NotificationModel.fromItem(item);
                        if (notif != null) {
                            parsed.add(new Entry(notif, null));
                            continue;
                        }
                        TweetModel tweet = TweetModel.fromItem(item);
                        if (!tweet.text.isEmpty() || !tweet.authorHandle.isEmpty()
                                || !tweet.mediaUrls.isEmpty()) {
                            if (!FilterState.isHiddenTweet(activity, tweet.tweetId)) {
                                parsed.add(new Entry(null, tweet));
                            }
                        }
                    }
                    if (destroyed) return;
                    activity.runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            if (destroyed || adapter == null
                                    || submitGeneration != notificationsGeneration) return;
                            if (pullRefresh != null) pullRefresh.setRefreshing(false);
                            if (parsed.isEmpty() && adapter.getCount() > 0) {
                                return;
                            }
                            if (!parsed.isEmpty()) {
                                showingLoading = false;
                                loadError = false;
                                if (loadingBox != null) loadingBox.setVisibility(View.GONE);
                                if (errorView != null) errorView.setVisibility(View.GONE);
                            }
                            adapter.setEntries(parsed);
                            if (emptyBox != null) {
                                emptyBox.setVisibility(parsed.isEmpty() && !showingLoading
                                        && !loadError ? View.VISIBLE : View.GONE);
                            }
                        }
                    });
                }
            });
        } catch (java.util.concurrent.RejectedExecutionException ignored) {
        }
    }

    private View buildNotificationCard(final NotificationModel notif,
                                       final TweetModel targetTweet) {
        LinearLayout card = new LinearLayout(activity);
        card.setOrientation(LinearLayout.HORIZONTAL);
        card.setGravity(Gravity.CENTER_VERTICAL);
        card.setPadding(dp(16), dp(14), dp(16), dp(14));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(theme.card);
        bg.setCornerRadius(dp(12));
        card.setBackground(bg);

        ImageView icon = HarpyIcons.create(activity, notif.resolveIcon(), dp(20), theme.accent);
        icon.setPadding(dp(8), dp(8), dp(8), dp(8));
        icon.setLayoutParams(new LinearLayout.LayoutParams(dp(36), dp(36)));
        card.addView(icon);

        LinearLayout texts = new LinearLayout(activity);
        texts.setOrientation(LinearLayout.VERTICAL);

        LinearLayout topRow = new LinearLayout(activity);
        topRow.setOrientation(LinearLayout.HORIZONTAL);
        topRow.setGravity(Gravity.CENTER_VERTICAL);

        TextView msg = new TextView(activity);
        msg.setText(notif.message);
        msg.setTextSize(15 + theme.fontDelta);
        msg.setTypeface(Fonts.openSans(activity, false));
        msg.setTextColor(theme.text);
        msg.setMaxLines(3);
        msg.setEllipsize(TextUtils.TruncateAt.END);
        topRow.addView(msg, new LinearLayout.LayoutParams(0, -2, 1f));

        String when = formatTime(notif.timestampMs);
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

        if (!notif.contextText.isEmpty()) {
            TextView ctx = new TextView(activity);
            ctx.setText(notif.contextText);
            ctx.setTextSize(13 + theme.fontDelta);
            ctx.setTypeface(Fonts.openSans(activity, false));
            ctx.setTextColor(theme.subtext);
            ctx.setMaxLines(2);
            ctx.setEllipsize(TextUtils.TruncateAt.END);
            LinearLayout.LayoutParams cp = new LinearLayout.LayoutParams(-1, -2);
            cp.topMargin = dp(4);
            texts.addView(ctx, cp);
        }

        LinearLayout.LayoutParams textParams = new LinearLayout.LayoutParams(0, -2, 1f);
        textParams.leftMargin = dp(12);
        card.addView(texts, textParams);

        card.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (!notif.url.isEmpty() && host != null) {
                    host.openNotificationUrl(notif.url);
                } else if (targetTweet != null) {
                    host.openTweetDetail(targetTweet);
                }
            }
        });
        return card;
    }

    private final class MentionsAdapter extends BaseAdapter {
        private final List<Entry> entries = new ArrayList<>();

        void setEntries(List<Entry> next) {
            entries.clear();
            if (next != null) entries.addAll(next);
            notifyDataSetChanged();
        }

        void removeTweet(long tweetId) {
            if (tweetId <= 0L) return;
            boolean changed = false;
            for (int i = entries.size() - 1; i >= 0; i--) {
                Entry entry = entries.get(i);
                if (entry != null && entry.tweet != null && entry.tweet.tweetId == tweetId) {
                    entries.remove(i);
                    changed = true;
                }
            }
            if (changed) notifyDataSetChanged();
        }

        @Override
        public int getCount() {
            return entries.size();
        }

        @Override
        public Entry getItem(int position) {
            return entries.get(position);
        }

        @Override
        public long getItemId(int position) {
            return position;
        }

        @Override
        public int getViewTypeCount() {
            return 3;
        }

        @Override
        public int getItemViewType(int position) {
            Entry entry = entries.get(position);
            if (entry.notification != null && entry.tweet != null) return 2;
            return entry.tweet != null ? 1 : 0;
        }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            Entry entry = entries.get(position);
            if (entry.notification != null && entry.tweet != null) {
                LinearLayout wrapper = new LinearLayout(activity);
                wrapper.setOrientation(LinearLayout.VERTICAL);
                wrapper.setPadding(0, 0, 0, dp(16));
                wrapper.addView(buildNotificationCard(entry.notification, entry.tweet),
                        new LinearLayout.LayoutParams(-1, -2));
                TweetCardView card = new TweetCardView(activity, theme, MentionsPage.this);
                card.setTheme(theme);
                card.bind(entry.tweet);
                card.setDetailSelected(selectedDetailTweetId > 0
                        && entry.tweet.tweetId == selectedDetailTweetId);
                LinearLayout.LayoutParams cp = new LinearLayout.LayoutParams(-1, -2);
                cp.topMargin = dp(8);
                wrapper.addView(card, cp);
                return wrapper;
            }
            if (entry.tweet != null) {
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
                    card = new TweetCardView(activity, theme, MentionsPage.this);
                    wrapper.addView(card, new FrameLayout.LayoutParams(-1, -2));
                }
                card.setTheme(theme);
                card.bind(entry.tweet);
                card.setDetailSelected(selectedDetailTweetId > 0
                        && entry.tweet.tweetId == selectedDetailTweetId);
                return wrapper;
            }
            FrameLayout wrapper = convertView instanceof FrameLayout
                    ? (FrameLayout) convertView : new FrameLayout(activity);
            wrapper.setPadding(0, 0, 0, dp(16));
            wrapper.removeAllViews();
            if (entry.notification != null) {
                wrapper.addView(buildNotificationCard(entry.notification, null),
                        new FrameLayout.LayoutParams(-1, -2));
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
                if (clicked != null && adapter != null) {
                    adapter.removeTweet(clicked.tweetId);
                }
            }
        });
    }

    @Override
    public void onRetweetMenu(TweetModel model, View anchor) {
        RetweetPopup.show(anchor, theme, model, new RetweetPopup.Listener() {
            @Override
            public void onRetweetToggled(TweetModel target) {
                if (adapter != null) adapter.notifyDataSetChanged();
            }

            @Override
            public void onQuote(TweetModel target) {
                host.openQuote(target);
            }

            @Override
            public void onViewRetweeters(TweetModel target) {
                host.openRetweeters(target);
            }
        });
    }

    @Override
    public void onThemeChanged(HarpyTheme newTheme) {
        theme = newTheme;
        if (pullRefresh != null) pullRefresh.setTheme(theme);
        topActions.setTheme(theme);
        if (emptyText != null) emptyText.setTextColor(theme.subtext);
        restyleNotificationTabs();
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

    List<TweetModel> getModels() {
        List<TweetModel> models = new ArrayList<>();
        if (adapter == null) return models;
        for (Entry entry : adapter.entries) {
            if (entry != null && entry.tweet != null) models.add(entry.tweet);
        }
        return models;
    }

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
        convertPool.shutdownNow();
    }

    private static String formatTime(long millis) {
        if (millis <= 0) return "";
        long diff = System.currentTimeMillis() - millis;
        if (diff < 60_000) return HarpyI18n.t("time.now", "now");
        if (diff < 3_600_000) {
            return HarpyI18n.tf("time.minutes_short", "%dm",
                    Integer.valueOf((int) (diff / 60_000)));
        }
        if (diff < 86_400_000) {
            return HarpyI18n.tf("time.hours_short", "%dh",
                    Integer.valueOf((int) (diff / 3_600_000)));
        }
        if (diff < 7 * 86_400_000L) {
            return HarpyI18n.tf("time.days_short", "%dd",
                    Integer.valueOf((int) (diff / 86_400_000L)));
        }
        return new SimpleDateFormat("MMM d", Locale.US).format(new Date(millis));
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
    private int dp(float value) {
        return HarpySpacing.dp(activity, value);
    }
}
