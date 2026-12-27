package app.ra1nify.f4t.extension.twitter;

import android.app.Activity;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import app.ra1nify.f4t.extension.twitter.backend.BackendTypes;
import app.ra1nify.f4t.extension.twitter.backend.ExploreTypes;
import app.ra1nify.f4t.extension.twitter.backend.HarpyBackend;

/**
 * Self-drawn Explore page backed by the existing Explore + TimelineById GraphQL ops.
 * Server-side segmented timelines render as tabs; each tab timeline renders trends
 * and tweet cards, with honest loading/error/empty states and an X fallback.
 */
final class ExplorePage implements HarpyPage, TweetCardView.Listener {

    interface Host {
        void onExploreBack();

        void onExploreSearch();

        void onOpenTweetSearch(String query);

        void openTweetDetail(TweetModel model);

        void openAuthor(TweetModel model);

        void openReply(TweetModel model);

        void openQuote(TweetModel model);

        void openRetweeters(TweetModel model);

        void openArticle(String articleRestId);
    }

    private final Activity activity;
    private final Host host;
    private HarpyTheme theme;
    private final int topInsetPx;
    private final String initialTabId;

    private LinearLayout rootView;
    private LinearLayout feedBox;
    private LinearLayout tabsRow;
    private HorizontalScrollView tabsScroll;
    private TextView titleView;
    private ImageView refreshButton;
    private TextView searchHintView;

    private final List<ExploreTypes.ExploreTab> tabs = new ArrayList<>();
    private final Map<String, ExploreTypes.ExploreFeed> feedByTab = new LinkedHashMap<>();
    private String activeTabId = "";
    private String activeCursor = "";
    private boolean loadingTabs;
    private boolean loadingFeed;
    private boolean loadingMore;
    private int tabsGeneration;
    private int feedGeneration;
    private String tabsError = "";
    private String feedError = "";
    // AI trend / topic landing overlay (null title = inactive).
    private BackendTypes.TrendItem landingTrend;
    private String landingTitle = "";
    private ExploreTypes.ExploreFeed landingFeed;
    private String landingError = "";
    private boolean landingLoading;
    private int landingGeneration;
    private volatile boolean destroyed;

    ExplorePage(Activity activity, Host host, HarpyTheme theme, int topInsetPx) {
        this(activity, host, theme, topInsetPx, "");
    }

    ExplorePage(Activity activity, Host host, HarpyTheme theme, int topInsetPx,
                String initialTabId) {
        this.activity = activity;
        this.host = host;
        this.theme = theme;
        this.topInsetPx = topInsetPx;
        this.initialTabId = initialTabId != null ? initialTabId.trim() : "";
    }

    @Override
    public View onCreateView() {
        if (rootView != null) return rootView;
        rootView = new LinearLayout(activity);
        rootView.setOrientation(LinearLayout.VERTICAL);
        buildUi();
        loadTabs(false);
        return rootView;
    }

    private void buildUi() {
        if (rootView == null) return;
        rootView.removeAllViews();

        View topSpacer = new View(activity);
        rootView.addView(topSpacer, new LinearLayout.LayoutParams(-1, topInsetPx));
        rootView.addView(buildHeader(), new LinearLayout.LayoutParams(-1, dp(56)));
        rootView.addView(buildSearchCard(), margins(16, 0, 16, 12));

        tabsScroll = new HorizontalScrollView(activity);
        tabsScroll.setHorizontalScrollBarEnabled(false);
        tabsScroll.setOverScrollMode(View.OVER_SCROLL_NEVER);
        tabsScroll.setFillViewport(false);
        tabsScroll.setClipToPadding(false);
        tabsRow = new LinearLayout(activity);
        tabsRow.setOrientation(LinearLayout.HORIZONTAL);
        tabsRow.setGravity(Gravity.CENTER_VERTICAL);
        tabsRow.setPadding(dp(16), 0, dp(16), dp(12));
        tabsScroll.addView(tabsRow, new FrameLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT));
        tabsScroll.setVisibility(View.GONE);
        rootView.addView(tabsScroll, new LinearLayout.LayoutParams(-1, -2));

        ScrollView scroll = new ScrollView(activity);
        scroll.setFillViewport(true);
        feedBox = new LinearLayout(activity);
        feedBox.setOrientation(LinearLayout.VERTICAL);
        feedBox.setPadding(dp(16), dp(4), dp(16), dp(32));
        scroll.addView(feedBox, new ScrollView.LayoutParams(-1, -2));
        rootView.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1f));

        renderTabs();
        render();
    }

    private View buildHeader() {
        FrameLayout header = new FrameLayout(activity);
        header.setMinimumHeight(dp(56));

        ImageView back = HarpyIcons.create(activity, HarpyIcons.Icon.BACK_CHEVRON,
                dp(22), theme.text);
        back.setPadding(dp(10), dp(10), dp(10), dp(10));
        HarpyA11y.button(back, HarpyI18n.t("common.back", "back"));
        back.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (isLandingActive()) {
                    closeLanding();
                } else {
                    host.onExploreBack();
                }
            }
        });
        header.addView(back, new FrameLayout.LayoutParams(
                dp(44), dp(44), Gravity.START | Gravity.CENTER_VERTICAL));

        titleView = new TextView(activity);
        titleView.setText(HarpyI18n.t("explore.title", "explore"));
        titleView.setTextSize(20 + theme.fontDelta);
        titleView.setTypeface(Fonts.comfortaaLight(activity));
        titleView.setTextColor(theme.text);
        titleView.setGravity(Gravity.CENTER);
        titleView.setSingleLine(true);
        titleView.setPadding(dp(48), 0, dp(48), 0);
        header.addView(titleView, new FrameLayout.LayoutParams(
                -1, -2, Gravity.CENTER));

        refreshButton = HarpyIcons.create(activity, HarpyIcons.Icon.REFRESH,
                dp(21), theme.text);
        refreshButton.setPadding(dp(10), dp(10), dp(10), dp(10));
        HarpyA11y.button(refreshButton, HarpyI18n.t("common.refresh", "refresh"));
        refreshButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                refreshExplore();
            }
        });
        header.addView(refreshButton, new FrameLayout.LayoutParams(
                dp(44), dp(44), Gravity.END | Gravity.CENTER_VERTICAL));
        return header;
    }

    private View buildSearchCard() {
        LinearLayout card = new LinearLayout(activity);
        card.setOrientation(LinearLayout.HORIZONTAL);
        card.setGravity(Gravity.CENTER_VERTICAL);
        card.setPadding(dp(14), dp(12), dp(14), dp(12));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(theme.card);
        bg.setCornerRadius(dp(14));
        card.setBackground(bg);
        card.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                host.onExploreSearch();
            }
        });
        HarpyA11y.button(card, HarpyI18n.t("explore.search_hint", "search X"));

        ImageView icon = HarpyIcons.create(activity, HarpyIcons.Icon.SEARCH,
                dp(18), theme.subtext);
        card.addView(icon, new LinearLayout.LayoutParams(dp(18), dp(18)));

        searchHintView = new TextView(activity);
        searchHintView.setText(HarpyI18n.t("explore.search_hint", "search X"));
        searchHintView.setTextSize(15 + theme.fontDelta);
        searchHintView.setTypeface(Fonts.openSans(activity, false));
        searchHintView.setTextColor(theme.subtext);
        searchHintView.setSingleLine(true);
        LinearLayout.LayoutParams tp = new LinearLayout.LayoutParams(0, -2, 1f);
        tp.leftMargin = dp(12);
        card.addView(searchHintView, tp);
        return card;
    }

    private void renderTabs() {
        if (tabsRow == null || tabsScroll == null) return;
        tabsRow.removeAllViews();
        if (tabs.isEmpty()) {
            tabsScroll.setVisibility(View.GONE);
            return;
        }
        tabsScroll.setVisibility(View.VISIBLE);
        for (int i = 0; i < tabs.size(); i++) {
            final ExploreTypes.ExploreTab tab = tabs.get(i);
            final String tabKey = tab.id;
            final boolean selected = tabKey.equals(activeTabId);
            TextView chip = new TextView(activity);
            chip.setText(displayTitle(tab, i));
            chip.setTextSize(15 + theme.fontDelta);
            chip.setTypeface(Fonts.comfortaa(activity, selected));
            chip.setSingleLine(true);
            chip.setGravity(Gravity.CENTER);
            chip.setPadding(dp(14), dp(8), dp(14), dp(8));
            GradientDrawable chipBg = new GradientDrawable();
            chipBg.setColor(selected ? theme.alternateCard : theme.card);
            chipBg.setCornerRadius(dp(16));
            chip.setBackground(chipBg);
            chip.setTextColor(selected ? theme.primary : theme.text);
            HarpyA11y.tab(chip, displayTitle(tab, i), selected);
            chip.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (tabKey.equals(activeTabId)) return;
                    clearLanding();
                    activeTabId = tabKey;
                    activeCursor = "";
                    feedError = "";
                    loadingMore = false;
                    renderTabs();
                    render();
                    loadActiveFeed(false);
                }
            });
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-2, -2);
            if (i > 0) lp.leftMargin = dp(8);
            tabsRow.addView(chip, lp);
        }
    }

    private String displayTitle(ExploreTypes.ExploreTab tab, int index) {
        String title = tab != null && tab.title != null ? tab.title.trim() : "";
        if (!title.isEmpty() && !title.startsWith("{")) return title;
        String key = ((tab != null ? tab.id : "") + " "
                + (tab != null ? tab.timelineId : "") + " "
                + (tab != null ? tab.section : "")).toLowerCase(Locale.ROOT);
        if (key.contains("sport")) return HarpyI18n.t("explore.tab_sports", "Sports");
        if (key.contains("news")) return HarpyI18n.t("explore.tab_news", "News");
        if (key.contains("trend")) return HarpyI18n.t("explore.tab_trending", "Trending");
        if (key.contains("for") || key.contains("foryou")) {
            return HarpyI18n.t("explore.tab_for_you", "For you");
        }
        if (index == 0) return HarpyI18n.t("explore.tab_for_you", "For you");
        if (index == 1) return HarpyI18n.t("explore.tab_trending", "Trending");
        if (index == 2) return HarpyI18n.t("explore.tab_news", "News");
        if (index == 3) return HarpyI18n.t("explore.tab_sports", "Sports");
        return HarpyI18n.t("explore.title", "explore") + " " + (index + 1);
    }

    private ExploreTypes.ExploreTab activeTab() {
        if (tabs.isEmpty()) return null;
        for (int i = 0; i < tabs.size(); i++) {
            ExploreTypes.ExploreTab tab = tabs.get(i);
            if (tab != null && tab.id.equals(activeTabId)) return tab;
        }
        return tabs.get(0);
    }

    private void loadTabs(final boolean force) {
        if (loadingTabs || destroyed) return;
        final int gen = ++tabsGeneration;
        loadingTabs = true;
        tabsError = "";
        if (force) {
            feedByTab.clear();
            feedError = "";
            loadingFeed = false;
            loadingMore = false;
            feedGeneration++;
            clearLanding();
        }
        render();
        if (!HarpyBackend.isInstalled()) {
            loadingTabs = false;
            tabsError = HarpyI18n.t("common.load_failed", "something went wrong");
            render();
            return;
        }
        HarpyBackend.get().search().fetchExploreTabs(
                new BackendTypes.Callback<List<ExploreTypes.ExploreTab>>() {
                    @Override
                    public void onSuccess(final List<ExploreTypes.ExploreTab> result) {
                        if (destroyed) return;
                        activity.runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                if (destroyed || gen != tabsGeneration) return;
                                loadingTabs = false;
                                tabsError = "";
                                tabs.clear();
                                if (result != null) {
                                    for (int i = 0; i < result.size(); i++) {
                                        ExploreTypes.ExploreTab tab = result.get(i);
                                        if (tab != null && tab.timelineId != null
                                                && !tab.timelineId.isEmpty()) {
                                            tabs.add(tab);
                                        }
                                    }
                                }
                                activeTabId = chooseActiveTab();
                                renderTabs();
                                if (tabs.isEmpty()) {
                                    render();
                                } else {
                                    render();
                                    loadActiveFeed(false);
                                }
                            }
                        });
                    }

                    @Override
                    public void onError(BackendTypes.Error err) {
                        if (destroyed) return;
                        final String message = err != null && err.message != null
                                && !err.message.isEmpty()
                                ? err.message : HarpyI18n.t("common.load_failed",
                                "something went wrong");
                        activity.runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                if (destroyed || gen != tabsGeneration) return;
                                loadingTabs = false;
                                tabsError = message;
                                render();
                            }
                        });
                    }
                });
    }

    private String chooseActiveTab() {
        if (tabs.isEmpty()) return "";
        if (!initialTabId.isEmpty()) {
            for (int i = 0; i < tabs.size(); i++) {
                ExploreTypes.ExploreTab tab = tabs.get(i);
                if (tab == null) continue;
                if (initialTabId.equalsIgnoreCase(tab.id)
                        || initialTabId.equalsIgnoreCase(tab.section)
                        || initialTabId.equalsIgnoreCase(tab.title)) {
                    return tab.id;
                }
            }
        }
        if (!activeTabId.isEmpty()) {
            for (int i = 0; i < tabs.size(); i++) {
                if (tabs.get(i) != null && tabs.get(i).id.equals(activeTabId)) {
                    return activeTabId;
                }
            }
        }
        ExploreTypes.ExploreTab first = tabs.get(0);
        return first != null ? first.id : "";
    }

    private void loadActiveFeed(final boolean force) {
        final ExploreTypes.ExploreTab tab = activeTab();
        if (tab == null || tab.timelineId.isEmpty() || destroyed) {
            render();
            return;
        }
        if (!force && feedByTab.containsKey(tab.id)) {
            render();
            return;
        }
        final String tabId = tab.id;
        final int gen = ++feedGeneration;
        loadingFeed = true;
        loadingMore = false;
        feedError = "";
        render();
        if (!HarpyBackend.isInstalled()) {
            loadingFeed = false;
            feedError = HarpyI18n.t("common.load_failed", "something went wrong");
            render();
            return;
        }
        HarpyBackend.get().search().fetchExploreTimeline(tab.timelineId, null,
                new BackendTypes.Callback<ExploreTypes.ExploreFeed>() {
                    @Override
                    public void onSuccess(final ExploreTypes.ExploreFeed feed) {
                        if (destroyed) return;
                        activity.runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                if (destroyed || gen != feedGeneration
                                        || !tabId.equals(activeTabId)) return;
                                if (feed != null) {
                                    feedByTab.put(tabId, feed);
                                }
                                loadingFeed = false;
                                feedError = "";
                                render();
                            }
                        });
                    }

                    @Override
                    public void onError(BackendTypes.Error err) {
                        if (destroyed) return;
                        final String message = err != null && err.message != null
                                && !err.message.isEmpty()
                                ? err.message : HarpyI18n.t("common.load_failed",
                                "something went wrong");
                        activity.runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                if (destroyed || gen != feedGeneration
                                        || !tabId.equals(activeTabId)) return;
                                loadingFeed = false;
                                feedError = message;
                                render();
                            }
                        });
                    }
                });
    }

    private void loadMore() {
        final ExploreTypes.ExploreTab tab = activeTab();
        if (tab == null || loadingMore || loadingFeed || destroyed) return;
        final ExploreTypes.ExploreFeed current = feedByTab.get(tab.id);
        if (current == null || current.bottomCursor == null || current.bottomCursor.isEmpty()) {
            return;
        }
        final String tabId = tab.id;
        final String cursor = current.bottomCursor;
        final int gen = feedGeneration;
        loadingMore = true;
        render();
        HarpyBackend.get().search().fetchExploreTimeline(tab.timelineId, cursor,
                new BackendTypes.Callback<ExploreTypes.ExploreFeed>() {
                    @Override
                    public void onSuccess(final ExploreTypes.ExploreFeed next) {
                        if (destroyed) return;
                        activity.runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                if (destroyed || gen != feedGeneration
                                        || !tabId.equals(activeTabId)) return;
                                loadingMore = false;
                                ExploreTypes.ExploreFeed target = feedByTab.get(tabId);
                                if (target != null && next != null) {
                                    appendFeed(target, next);
                                }
                                render();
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
                                loadingMore = false;
                                HarpyToast.show(activity, theme,
                                        HarpyI18n.t("common.load_failed",
                                                "something went wrong"), false);
                                render();
                            }
                        });
                    }
                });
    }

    private void appendFeed(ExploreTypes.ExploreFeed target, ExploreTypes.ExploreFeed next) {
        Set<Long> seenTweetIds = new HashSet<>();
        for (int i = 0; i < target.tweets.size(); i++) {
            TweetModel item = target.tweets.get(i);
            if (item != null) seenTweetIds.add(item.tweetId);
        }
        for (int i = 0; i < next.tweets.size(); i++) {
            TweetModel item = next.tweets.get(i);
            if (item != null && seenTweetIds.add(item.tweetId)) {
                target.tweets.add(item);
            }
        }
        Set<String> seenTrends = new HashSet<>();
        for (int i = 0; i < target.trends.size(); i++) {
            BackendTypes.TrendItem item = target.trends.get(i);
            if (item != null && item.name != null) {
                seenTrends.add(item.name.toLowerCase(Locale.ROOT));
            }
        }
        for (int i = 0; i < next.trends.size(); i++) {
            BackendTypes.TrendItem item = next.trends.get(i);
            if (item != null && item.name != null
                    && seenTrends.add(item.name.toLowerCase(Locale.ROOT))) {
                target.trends.add(item);
            }
        }
        Set<String> seenUsers = new HashSet<>();
        for (int i = 0; i < target.users.size(); i++) {
            UserModel item = target.users.get(i);
            if (item != null) seenUsers.add(userKey(item));
        }
        for (int i = 0; i < next.users.size(); i++) {
            UserModel item = next.users.get(i);
            if (item != null && seenUsers.add(userKey(item))) {
                target.users.add(item);
            }
        }
        Set<String> seenLists = new HashSet<>();
        for (int i = 0; i < target.lists.size(); i++) {
            ListModel item = target.lists.get(i);
            if (item != null && item.id != null) seenLists.add(item.id);
        }
        for (int i = 0; i < next.lists.size(); i++) {
            ListModel item = next.lists.get(i);
            if (item != null && item.id != null && seenLists.add(item.id)) {
                target.lists.add(item);
            }
        }
        target.bottomCursor = next.bottomCursor != null ? next.bottomCursor : "";
    }

    private void refreshExplore() {
        if (loadingTabs) return;
        loadTabs(true);
    }

    private void render() {
        if (feedBox == null) return;
        feedBox.removeAllViews();
        if (refreshButton != null) {
            refreshButton.setAlpha(loadingTabs ? 0.4f : 1f);
            refreshButton.setEnabled(!loadingTabs);
        }
        if (isLandingActive()) {
            renderLanding();
            return;
        }
        if (loadingTabs && tabs.isEmpty()) {
            addSkeleton();
            return;
        }
        if (!tabsError.isEmpty() && tabs.isEmpty()) {
            feedBox.addView(new ErrorRetryView(activity, theme, tabsError,
                    new Runnable() {
                        @Override
                        public void run() {
                            loadTabs(true);
                        }
                    }), new LinearLayout.LayoutParams(-1, -2));
            return;
        }
        if (tabs.isEmpty()) {
            addEmptyState();
            return;
        }
        ExploreTypes.ExploreTab tab = activeTab();
        if (tab == null) {
            addEmptyState();
            return;
        }
        ExploreTypes.ExploreFeed feed = feedByTab.get(tab.id);
        if (!feedError.isEmpty() && feed == null) {
            feedBox.addView(new ErrorRetryView(activity, theme, feedError,
                    new Runnable() {
                        @Override
                        public void run() {
                            loadActiveFeed(true);
                        }
                    }), new LinearLayout.LayoutParams(-1, -2));
            return;
        }
        if (loadingFeed && feed == null) {
            addSkeleton();
            return;
        }
        if (feed == null) {
            addSkeleton();
            return;
        }
        if (feed.trends.isEmpty() && feed.tweets.isEmpty()
                && feed.users.isEmpty() && feed.lists.isEmpty()) {
            addEmptyState();
            return;
        }
        if (!feed.trends.isEmpty()) {
            addTrendsSection(feed);
        }
        if (!feed.users.isEmpty()) {
            addUsersSection(feed);
        }
        if (!feed.lists.isEmpty()) {
            addListsSection(feed);
        }
        addTweetCards(feed);
        if (loadingMore) {
            TextView loading = new TextView(activity);
            loading.setText(HarpyI18n.t("common.loading", "loading..."));
            loading.setTextSize(13 + theme.fontDelta);
            loading.setTypeface(Fonts.openSans(activity, false));
            loading.setTextColor(theme.subtext);
            loading.setGravity(Gravity.CENTER);
            loading.setPadding(0, dp(16), 0, dp(8));
            feedBox.addView(loading, new LinearLayout.LayoutParams(-1, -2));
        } else if (feed.bottomCursor != null && !feed.bottomCursor.isEmpty()) {
            TextView more = new TextView(activity);
            more.setText(HarpyI18n.t("explore.load_more", "load more"));
            more.setTextSize(14 + theme.fontDelta);
            more.setTypeface(Fonts.comfortaa(activity, false));
            more.setTextColor(theme.primary);
            more.setGravity(Gravity.CENTER);
            more.setPadding(dp(16), dp(12), dp(16), dp(12));
            GradientDrawable bg = new GradientDrawable();
            bg.setColor(theme.card);
            bg.setCornerRadius(dp(14));
            more.setBackground(bg);
            more.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    loadMore();
                }
            });
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
            lp.topMargin = dp(12);
            feedBox.addView(more, lp);
        }
    }

    private void addSkeleton() {
        for (int i = 0; i < 5; i++) {
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
            if (i > 0) lp.topMargin = dp(12);
            feedBox.addView(Shimmer.tweetPlaceholder(activity, theme), lp);
        }
    }

    private void addTrendsSection(ExploreTypes.ExploreFeed feed) {
        TextView heading = new TextView(activity);
        heading.setText(HarpyI18n.t("explore.trends", "trends"));
        heading.setTextSize(16 + theme.fontDelta);
        heading.setTypeface(Fonts.comfortaaLight(activity));
        heading.setTextColor(theme.text);
        heading.setPadding(dp(2), dp(4), dp(2), dp(8));
        feedBox.addView(heading, new LinearLayout.LayoutParams(-1, -2));

        for (int i = 0; i < feed.trends.size(); i++) {
            final BackendTypes.TrendItem trend = feed.trends.get(i);
            if (trend == null) continue;
            final String query = trend.query != null && !trend.query.trim().isEmpty()
                    ? trend.query.trim()
                    : (trend.name != null ? trend.name.trim() : "");
            if (query.isEmpty()) continue;
            LinearLayout card = new LinearLayout(activity);
            card.setOrientation(LinearLayout.HORIZONTAL);
            card.setGravity(Gravity.CENTER_VERTICAL);
            card.setPadding(dp(14), dp(12), dp(14), dp(12));
            GradientDrawable bg = new GradientDrawable();
            bg.setColor(theme.card);
            bg.setCornerRadius(dp(12));
            card.setBackground(bg);
            final String displayName = trend.name != null && !trend.name.trim().isEmpty()
                    ? trend.name.trim() : query;
            final String domain = trend.domainContext != null ? trend.domainContext.trim() : "";
            final String meta = trend.metaDescription != null ? trend.metaDescription.trim() : "";
            card.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    openTrendLandingIfAvailable(trend);
                }
            });
            card.setOnLongClickListener(new View.OnLongClickListener() {
                @Override
                public boolean onLongClick(View v) {
                    showTrendDetailsDialog(displayName, query, domain, meta);
                    return true;
                }
            });
            HarpyA11y.button(card, displayName);

            ImageView icon = HarpyIcons.create(activity, HarpyIcons.Icon.TRENDING_UP,
                    dp(18), theme.primary);
            card.addView(icon, new LinearLayout.LayoutParams(dp(18), dp(18)));

            LinearLayout texts = new LinearLayout(activity);
            texts.setOrientation(LinearLayout.VERTICAL);
            TextView name = new TextView(activity);
            name.setText(displayName);
            name.setTextSize(15 + theme.fontDelta);
            name.setTypeface(Fonts.comfortaa(activity, false));
            name.setTextColor(theme.text);
            name.setSingleLine(true);
            name.setEllipsize(android.text.TextUtils.TruncateAt.END);
            texts.addView(name);
            if (!domain.isEmpty()) {
                TextView domainView = new TextView(activity);
                domainView.setText(domain);
                domainView.setTextSize(12 + theme.fontDelta);
                domainView.setTypeface(Fonts.openSans(activity, false));
                domainView.setTextColor(theme.subtext);
                domainView.setSingleLine(true);
                domainView.setEllipsize(android.text.TextUtils.TruncateAt.END);
                LinearLayout.LayoutParams sp = new LinearLayout.LayoutParams(-1, -2);
                sp.topMargin = dp(2);
                texts.addView(domainView, sp);
            }
            if (!meta.isEmpty() && !meta.equals(domain)) {
                TextView metaView = new TextView(activity);
                metaView.setText(meta);
                metaView.setTextSize(12 + theme.fontDelta);
                metaView.setTypeface(Fonts.openSans(activity, false));
                metaView.setTextColor(theme.subtext);
                metaView.setSingleLine(true);
                metaView.setEllipsize(android.text.TextUtils.TruncateAt.END);
                LinearLayout.LayoutParams sp = new LinearLayout.LayoutParams(-1, -2);
                sp.topMargin = dp(2);
                texts.addView(metaView, sp);
            }
            LinearLayout.LayoutParams tp = new LinearLayout.LayoutParams(0, -2, 1f);
            tp.leftMargin = dp(12);
            card.addView(texts, tp);

            ImageView infoBtn = HarpyIcons.create(activity, HarpyIcons.Icon.INFO,
                    dp(18), theme.subtext);
            infoBtn.setPadding(dp(8), dp(8), dp(8), dp(8));
            HarpyA11y.button(infoBtn,
                    HarpyI18n.t("explore.trend_details", "trend details"));
            infoBtn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    showTrendDetailsDialog(displayName, query, domain, meta);
                }
            });
            LinearLayout.LayoutParams ip = new LinearLayout.LayoutParams(dp(34), dp(34));
            ip.leftMargin = dp(4);
            card.addView(infoBtn, ip);

            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
            if (i > 0) lp.topMargin = dp(8);
            feedBox.addView(card, lp);
        }
    }

    private void showTrendDetailsDialog(String displayName, final String query,
                                        String domain, String meta) {
        if (destroyed || activity == null || activity.isFinishing() || activity.isDestroyed()) {
            return;
        }
        StringBuilder details = new StringBuilder();
        if (!domain.isEmpty()) {
            details.append(domain);
        }
        if (!meta.isEmpty() && !meta.equals(domain)) {
            if (details.length() > 0) details.append("\n\n");
            details.append(meta);
        }
        if (details.length() == 0) {
            details.append(query);
        }
        new HarpyDialog.Builder(activity, theme)
                .title(displayName != null && !displayName.isEmpty()
                        ? displayName : HarpyI18n.t("explore.trend_details", "trend details"))
                .message(details.toString())
                .positiveButton(HarpyI18n.t("explore.trend_search", "search"), false,
                        new View.OnClickListener() {
                            @Override
                            public void onClick(View v) {
                                host.onOpenTweetSearch(query);
                            }
                        })
                .negativeButton(HarpyI18n.t("common.close", "close"), null)
                .tag("f4t_trend_details")
                .show();
    }

    private void addTweetCards(ExploreTypes.ExploreFeed feed) {
        for (int i = 0; i < feed.tweets.size(); i++) {
            TweetModel tweet = feed.tweets.get(i);
            if (tweet == null) continue;
            if (FilterState.isHiddenTweet(activity, tweet.tweetId)) continue;
            TweetCardView card = new TweetCardView(activity, theme, this);
            card.bind(tweet);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
            lp.topMargin = dp(12);
            feedBox.addView(card, lp);
        }
    }

    private static String userKey(UserModel user) {
        if (user.id != null && !user.id.isEmpty()) return "id:" + user.id;
        String handle = user.screenName != null ? user.screenName.trim() : "";
        return "handle:" + handle.toLowerCase(Locale.ROOT);
    }

    private boolean isLandingActive() {
        return landingTrend != null || landingLoading
                || landingFeed != null || !landingError.isEmpty();
    }

    private void clearLanding() {
        landingGeneration++;
        landingTrend = null;
        landingTitle = "";
        landingFeed = null;
        landingError = "";
        landingLoading = false;
    }

    private void closeLanding() {
        clearLanding();
        render();
    }

    private void openTrendLandingIfAvailable(BackendTypes.TrendItem trend) {
        if (trend == null) return;
        boolean ai = trend.aiTrend && trend.trendId != null
                && !trend.trendId.trim().isEmpty();
        boolean topic = trend.landingTimelineId != null
                && !trend.landingTimelineId.trim().isEmpty();
        if (!ai && !topic) {
            String query = trend.query != null && !trend.query.trim().isEmpty()
                    ? trend.query.trim()
                    : (trend.name != null ? trend.name.trim() : "");
            if (!query.isEmpty()) host.onOpenTweetSearch(query);
            return;
        }
        openTrendLanding(trend, ai);
    }

    private void openTrendLanding(final BackendTypes.TrendItem trend, final boolean ai) {
        landingTrend = trend;
        landingTitle = trend.name != null && !trend.name.trim().isEmpty()
                ? trend.name.trim()
                : HarpyI18n.t("explore.trends", "trends");
        landingFeed = null;
        landingError = "";
        landingLoading = true;
        final int gen = ++landingGeneration;
        render();
        if (destroyed || !HarpyBackend.isInstalled()) {
            landingLoading = false;
            landingError = HarpyI18n.t("common.load_failed", "something went wrong");
            render();
            return;
        }
        BackendTypes.Callback<ExploreTypes.ExploreFeed> callback =
                new BackendTypes.Callback<ExploreTypes.ExploreFeed>() {
                    @Override
                    public void onSuccess(final ExploreTypes.ExploreFeed feed) {
                        if (destroyed) return;
                        activity.runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                if (destroyed || gen != landingGeneration) return;
                                landingLoading = false;
                                landingFeed = feed;
                                landingError = "";
                                render();
                            }
                        });
                    }

                    @Override
                    public void onError(BackendTypes.Error err) {
                        if (destroyed) return;
                        final String message = err != null && err.message != null
                                && !err.message.isEmpty()
                                ? err.message : HarpyI18n.t("common.load_failed",
                                "something went wrong");
                        activity.runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                if (destroyed || gen != landingGeneration) return;
                                landingLoading = false;
                                landingError = message;
                                render();
                            }
                        });
                    }
                };
        if (ai) {
            HarpyBackend.get().search().fetchAiTrend(trend.trendId.trim(), callback);
        } else {
            HarpyBackend.get().search().fetchTopicPage(
                    trend.landingTimelineId.trim(), callback);
        }
    }

    private void renderLanding() {
        feedBox.addView(sectionHeading(landingTitle),
                new LinearLayout.LayoutParams(-1, -2));
        if (landingLoading && landingFeed == null) {
            addSkeleton();
            return;
        }
        if (!landingError.isEmpty() && landingFeed == null) {
            feedBox.addView(new ErrorRetryView(activity, theme, landingError,
                    new Runnable() {
                        @Override
                        public void run() {
                            if (landingTrend != null) {
                                boolean ai = landingTrend.aiTrend
                                        && landingTrend.trendId != null
                                        && !landingTrend.trendId.trim().isEmpty();
                                openTrendLanding(landingTrend, ai);
                            }
                        }
                    }), new LinearLayout.LayoutParams(-1, -2));
            return;
        }
        ExploreTypes.ExploreFeed feed = landingFeed;
        if (feed == null) {
            addSkeleton();
            return;
        }
        if (feed.tweets.isEmpty() && feed.users.isEmpty() && feed.lists.isEmpty()) {
            TextView empty = new TextView(activity);
            empty.setText(HarpyI18n.t("explore.empty", "nothing here yet"));
            empty.setTextSize(13 + theme.fontDelta);
            empty.setTypeface(Fonts.openSans(activity, false));
            empty.setTextColor(theme.subtext);
            empty.setGravity(Gravity.CENTER);
            empty.setPadding(0, dp(16), 0, dp(8));
            feedBox.addView(empty, new LinearLayout.LayoutParams(-1, -2));
            return;
        }
        if (!feed.users.isEmpty()) {
            addUsersSection(feed);
        }
        if (!feed.lists.isEmpty()) {
            addListsSection(feed);
        }
        addTweetCards(feed);
    }

    private TextView sectionHeading(String text) {
        TextView heading = new TextView(activity);
        heading.setText(text);
        heading.setTextSize(16 + theme.fontDelta);
        heading.setTypeface(Fonts.comfortaaLight(activity));
        heading.setTextColor(theme.text);
        heading.setPadding(dp(2), dp(4), dp(2), dp(8));
        return heading;
    }

    private LinearLayout rowCard(HarpyIcons.Icon icon, String title, String subtitle) {
        LinearLayout card = new LinearLayout(activity);
        card.setOrientation(LinearLayout.HORIZONTAL);
        card.setGravity(Gravity.CENTER_VERTICAL);
        card.setPadding(dp(14), dp(12), dp(14), dp(12));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(theme.card);
        bg.setCornerRadius(dp(12));
        card.setBackground(bg);

        ImageView iconView = HarpyIcons.create(activity, icon, dp(18), theme.primary);
        card.addView(iconView, new LinearLayout.LayoutParams(dp(18), dp(18)));

        LinearLayout texts = new LinearLayout(activity);
        texts.setOrientation(LinearLayout.VERTICAL);
        TextView titleView = new TextView(activity);
        titleView.setText(title);
        titleView.setTextSize(15 + theme.fontDelta);
        titleView.setTypeface(Fonts.comfortaa(activity, false));
        titleView.setTextColor(theme.text);
        titleView.setSingleLine(true);
        titleView.setEllipsize(android.text.TextUtils.TruncateAt.END);
        texts.addView(titleView);
        if (subtitle != null && !subtitle.isEmpty()) {
            TextView subView = new TextView(activity);
            subView.setText(subtitle);
            subView.setTextSize(12 + theme.fontDelta);
            subView.setTypeface(Fonts.openSans(activity, false));
            subView.setTextColor(theme.subtext);
            subView.setSingleLine(true);
            subView.setEllipsize(android.text.TextUtils.TruncateAt.END);
            LinearLayout.LayoutParams sp = new LinearLayout.LayoutParams(-1, -2);
            sp.topMargin = dp(2);
            texts.addView(subView, sp);
        }
        LinearLayout.LayoutParams tp = new LinearLayout.LayoutParams(0, -2, 1f);
        tp.leftMargin = dp(12);
        card.addView(texts, tp);
        return card;
    }

    private void addUsersSection(ExploreTypes.ExploreFeed feed) {
        feedBox.addView(sectionHeading(HarpyI18n.t("search.users", "users")),
                new LinearLayout.LayoutParams(-1, -2));
        for (int i = 0; i < feed.users.size(); i++) {
            final UserModel user = feed.users.get(i);
            if (user == null) continue;
            String handle = user.screenName != null ? user.screenName.trim() : "";
            String name = user.name != null && !user.name.trim().isEmpty()
                    ? user.name.trim() : handle;
            if (name.isEmpty()) continue;
            String subtitle = !handle.isEmpty() && !handle.equals(name)
                    ? ("@" + handle) : "";
            LinearLayout row = rowCard(HarpyIcons.Icon.PERSON, name, subtitle);
            row.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    onOpenAuthor(user.toSeedTweet());
                }
            });
            HarpyA11y.button(row, name);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
            if (i > 0) lp.topMargin = dp(8);
            feedBox.addView(row, lp);
        }
    }

    private void addListsSection(ExploreTypes.ExploreFeed feed) {
        feedBox.addView(sectionHeading(HarpyI18n.t("lists.title", "lists")),
                new LinearLayout.LayoutParams(-1, -2));
        for (int i = 0; i < feed.lists.size(); i++) {
            final ListModel list = feed.lists.get(i);
            if (list == null) continue;
            String name = list.name != null && !list.name.trim().isEmpty()
                    ? list.name.trim() : (list.id != null ? list.id : "");
            if (name.isEmpty()) continue;
            StringBuilder subtitle = new StringBuilder();
            if (list.ownerHandle != null && !list.ownerHandle.trim().isEmpty()) {
                subtitle.append("@").append(list.ownerHandle.trim());
            }
            if (list.memberCount >= 0) {
                if (subtitle.length() > 0) subtitle.append(" · ");
                subtitle.append(HarpyI18n.tf("lists.members_count", "%d members",
                        list.memberCount));
            }
            LinearLayout row = rowCard(HarpyIcons.Icon.LIST_BULLET, name, subtitle.toString());
            row.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    openListItem(list);
                }
            });
            HarpyA11y.button(row, name);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
            if (i > 0) lp.topMargin = dp(8);
            feedBox.addView(row, lp);
        }
    }

    private void openListItem(ListModel list) {
        if (list == null) return;
        if (host instanceof ListShowPage.Host && list.id != null && !list.id.isEmpty()) {
            ((ListShowPage.Host) host).onListClick(list.id, list.name != null ? list.name : "");
        } else if (list.id != null && !list.id.isEmpty()) {
            NavIntents.openUrl(activity, "https://twitter.com/i/lists/" + list.id);
        }
    }

    private void addEmptyState() {
        LinearLayout empty = new LinearLayout(activity);
        empty.setOrientation(LinearLayout.VERTICAL);
        empty.setGravity(Gravity.CENTER);
        empty.setPadding(dp(24), dp(40), dp(24), dp(24));

        ImageView icon = HarpyIcons.create(activity, HarpyIcons.Icon.SEARCH,
                dp(34), theme.subtext);
        empty.addView(icon, new LinearLayout.LayoutParams(dp(34), dp(34)));

        TextView text = new TextView(activity);
        text.setText(HarpyI18n.t("explore.empty", "nothing here yet"));
        text.setTextSize(16 + theme.fontDelta);
        text.setTypeface(Fonts.comfortaaLight(activity));
        text.setTextColor(theme.subtext);
        text.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams tp = new LinearLayout.LayoutParams(-2, -2);
        tp.topMargin = dp(12);
        empty.addView(text, tp);

        TextView open = new TextView(activity);
        open.setText(HarpyI18n.t("explore.open_in_x", "open explore in X"));
        open.setTextSize(14 + theme.fontDelta);
        open.setTypeface(Fonts.comfortaa(activity, false));
        open.setTextColor(theme.onPrimary);
        open.setGravity(Gravity.CENTER);
        open.setPadding(dp(20), dp(10), dp(20), dp(10));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(theme.accent);
        bg.setCornerRadius(dp(18));
        open.setBackground(bg);
        open.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                NavIntents.openUrl(activity, "https://x.com/explore");
            }
        });
        HarpyA11y.button(open, HarpyI18n.t("explore.open_in_x", "open explore in X"));
        LinearLayout.LayoutParams op = new LinearLayout.LayoutParams(-2, -2);
        op.topMargin = dp(16);
        empty.addView(open, op);
        feedBox.addView(empty, new LinearLayout.LayoutParams(-1, -2));
    }

    private void refreshTweetCards() {
        if (feedBox == null) return;
        for (int i = 0; i < feedBox.getChildCount(); i++) {
            View child = feedBox.getChildAt(i);
            if (child instanceof TweetCardView) {
                ((TweetCardView) child).refreshTheme(theme);
            }
        }
    }

    private LinearLayout.LayoutParams margins(int leftDp, int topDp, int rightDp, int bottomDp) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        lp.leftMargin = dp(leftDp);
        lp.topMargin = dp(topDp);
        lp.rightMargin = dp(rightDp);
        lp.bottomMargin = dp(bottomDp);
        return lp;
    }

    @Override
    public boolean onBackPressed() {
        if (isLandingActive()) {
            closeLanding();
        } else {
            host.onExploreBack();
        }
        return true;
    }

    @Override
    public void onThemeChanged(HarpyTheme newTheme) {
        theme = newTheme;
        if (rootView == null) return;
        buildUi();
        render();
    }

    @Override
    public void onDestroy() {
        destroyed = true;
        tabsGeneration++;
        feedGeneration++;
        landingGeneration++;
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
                refreshTweetCards();
            }
        });
        refreshTweetCards();
    }

    @Override
    public void onReply(TweetModel model) {
        host.openReply(model);
    }

    @Override
    public void onMore(final TweetModel model) {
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
        for (ExploreTypes.ExploreFeed feed : feedByTab.values()) {
            if (feed == null) continue;
            for (int i = feed.tweets.size() - 1; i >= 0; i--) {
                TweetModel item = feed.tweets.get(i);
                if (item != null && item.tweetId == model.tweetId) {
                    feed.tweets.remove(i);
                }
            }
        }
        render();
    }

    @Override
    public void onRetweetMenu(final TweetModel model, View anchor) {
        RetweetPopup.show(anchor, theme, model, new RetweetPopup.Listener() {
            @Override
            public void onRetweetToggled(TweetModel clicked) {
                refreshTweetCards();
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
            refreshTweetCards();
            return;
        }
        Translator.fetch(model.tweetId, model.text,
                new BackendTypes.Callback<BackendTypes.TranslationResult>() {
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
                                    refreshTweetCards();
                                } else {
                                    HarpyToast.show(activity, theme,
                                            HarpyI18n.t("tweet.translate_failed",
                                                    "translation unavailable"), false);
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
                                HarpyToast.show(activity, theme,
                                        HarpyI18n.t("tweet.translate_failed",
                                                "translation unavailable"), false);
                            }
                        });
                    }
                });
    }

    private int dp(float value) {
        return HarpySpacing.dp(activity, value);
    }
}
