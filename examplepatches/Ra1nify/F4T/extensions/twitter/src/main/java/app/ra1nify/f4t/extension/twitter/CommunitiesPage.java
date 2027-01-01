package app.ra1nify.f4t.extension.twitter;

import android.app.Activity;
import android.graphics.Color;
import android.graphics.Outline;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewOutlineProvider;
import android.widget.AbsListView;
import android.widget.BaseAdapter;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import app.ra1nify.f4t.extension.twitter.backend.BackendServices;
import app.ra1nify.f4t.extension.twitter.backend.BackendTypes;
import app.ra1nify.f4t.extension.twitter.backend.HarpyBackend;

/** Communities page with Feed, Explore, and Joined tabs. */
final class CommunitiesPage implements HarpyPage, TweetCardView.Listener {

    interface Host {
        void openTweetDetail(TweetModel model);

        void openAuthor(TweetModel model);

        void openMedia(TweetModel model, int index);

        void openReply(TweetModel model);

        void openQuote(TweetModel model);

        void openUrl(String url);

        void openTweetActions(TweetModel model);

        void openRetweetPopup(TweetModel model, View anchor);

        void openMediaActions(TweetModel model, int index);

        void openUrlActions(String url);

        void openCommunity(CommunityModel seed);

        void openCommunityById(String communityId);

        void openCommunitySearch();

        void setAppBarHidden(boolean hidden);
    }

    private static final int TAB_FEED = 0;
    private static final int TAB_EXPLORE = 1;
    private static final int TAB_JOINED = 2;
    private static final int TAB_COUNT = 3;

    private static final int VIEW_TYPE_TWEET = 0;
    private static final int VIEW_TYPE_COMMUNITY = 1;
    private static final int VIEW_TYPE_STATE = 2;

    private static final int STATE_LOADING = 1;
    private static final int STATE_EMPTY = 2;
    private static final int STATE_ERROR = 3;

    private final Activity activity;
    private final Host host;
    private HarpyTheme theme;
    private final int topInsetPx;

    private FrameLayout rootView;
    private HarpyPullToRefreshLayout pullRefresh;
    private ListView listView;
    private CommunitiesAdapter adapter;
    private LinearLayout headerBox;
    private FrameLayout footerBox;
    private FrameLayout footerInner;
    private HarpySpinner footerSpinner;
    private final TextView[] tabButtons = new TextView[TAB_COUNT];
    private ImageView searchButton;
    private ImageView refreshButton;

    // Explore header with topics and popular communities.
    private LinearLayout exploreHeaderContainer;
    private LinearLayout topicsChipRow;
    private LinearLayout popularSection;
    private TextView popularTitleView;
    private ImageView popularChevron;
    private HorizontalScrollView popularScroll;
    private LinearLayout popularCardsRow;
    private boolean popularExpanded = true;

    // Tab state: Feed.
    private final List<TweetModel> feedRaw = new ArrayList<>();
    private String feedCursor = "";
    private boolean feedLoaded;
    private boolean feedLoading;
    private boolean feedLoadingMore;
    private boolean feedError;
    private String feedErrorMessage = "";
    private String feedErrorDetail = "";

    // Tab state: Explore.
    private final List<TweetModel> exploreRaw = new ArrayList<>();
    private String exploreCursor = "";
    private boolean exploreLoaded;
    private boolean exploreLoading;
    private boolean exploreLoadingMore;
    private boolean exploreError;
    private String exploreErrorMessage = "";
    private String exploreErrorDetail = "";
    private final List<CommunityModel.Topic> topics = new ArrayList<>();
    private boolean topicsLoaded;
    private boolean topicsLoading;
    private String selectedTopicId = "";
    private final List<CommunityModel> popularCommunities = new ArrayList<>();
    private boolean popularLoading;

    // Tab state: Joined.
    private final List<CommunityModel> joinedItems = new ArrayList<>();
    private String joinedCursor = "";
    private boolean joinedLoaded;
    private boolean joinedLoading;
    private boolean joinedLoadingMore;
    private boolean joinedError;
    private String joinedErrorMessage = "";
    private String joinedErrorDetail = "";

    private final List<Object> displayedItems = new ArrayList<>();
    private int activeTab = TAB_FEED;
    private int stateMode;
    private String stateMessage = "";

    private volatile boolean destroyed;
    private int feedGeneration;
    private int exploreGeneration;
    private int joinedGeneration;
    private int topicsGeneration;
    private int popularGeneration;

    private int lastFirstVisible = -1;
    private int lastFirstTop;
    private int scrollAccum;
    private boolean appBarHidden;

    CommunitiesPage(Activity activity, Host host, HarpyTheme theme, int topInsetPx) {
        this.activity = activity;
        this.host = host;
        this.theme = theme;
        this.topInsetPx = Math.max(0, topInsetPx);
    }

    @Override
    public View onCreateView() {
        if (rootView != null) return rootView;

        rootView = new FrameLayout(activity);

        listView = new ListView(activity);
        listView.setDivider(new ColorDrawable(Color.TRANSPARENT));
        listView.setDividerHeight(dp(12));
        listView.setCacheColorHint(Color.TRANSPARENT);
        listView.setSelector(new ColorDrawable(Color.TRANSPARENT));
        listView.setClipToPadding(false);
        listView.setPadding(dp(16), 0, dp(16), dp(24));
        listView.setFooterDividersEnabled(false);

        headerBox = new LinearLayout(activity);
        headerBox.setOrientation(LinearLayout.VERTICAL);
        headerBox.setLayoutParams(new AbsListView.LayoutParams(-1, -2));

        View topSpacer = new View(activity);
        headerBox.addView(topSpacer, new LinearLayout.LayoutParams(-1, topInsetPx));
        headerBox.addView(buildTabAndActionsRow(), new LinearLayout.LayoutParams(-1, -2));
        exploreHeaderContainer = buildExploreHeader();
        exploreHeaderContainer.setVisibility(
                activeTab == TAB_EXPLORE ? View.VISIBLE : View.GONE);
        headerBox.addView(exploreHeaderContainer, new LinearLayout.LayoutParams(-1, -2));
        listView.addHeaderView(headerBox, null, false);

        footerBox = new FrameLayout(activity);
        footerBox.setLayoutParams(new AbsListView.LayoutParams(-1, -2));
        footerInner = new FrameLayout(activity);
        footerInner.setPadding(0, dp(12), 0, dp(16));
        footerSpinner = new HarpySpinner(activity, theme);
        FrameLayout.LayoutParams spLp = new FrameLayout.LayoutParams(dp(24), dp(24));
        spLp.gravity = Gravity.CENTER;
        footerInner.addView(footerSpinner, spLp);
        footerInner.setVisibility(View.GONE);
        footerBox.addView(footerInner, new FrameLayout.LayoutParams(-1, -2));
        listView.addFooterView(footerBox, null, false);

        adapter = new CommunitiesAdapter();
        listView.setAdapter(adapter);
        listView.setOnScrollListener(new AbsListView.OnScrollListener() {
            @Override
            public void onScrollStateChanged(AbsListView view, int scrollState) {
            }

            @Override
            public void onScroll(AbsListView view, int firstVisible,
                                 int visibleCount, int totalCount) {
                handleScroll(view, firstVisible, visibleCount, totalCount);
            }
        });

        pullRefresh = new HarpyPullToRefreshLayout(activity, theme);
        pullRefresh.setTopOffsetPx(topInsetPx);
        pullRefresh.setScrollTarget(listView);
        pullRefresh.setOnRefreshListener(new HarpyPullToRefreshLayout.OnRefreshListener() {
            @Override
            public void onRefresh() {
                refreshActiveTab(false);
            }
        });
        pullRefresh.addView(listView, new FrameLayout.LayoutParams(-1, -1));
        rootView.addView(pullRefresh, new FrameLayout.LayoutParams(-1, -1));

        renderActiveTab();
        loadActiveTabIfNeeded();
        return rootView;
    }

    @Override
    public void onShow() {
        if (rootView == null) return;
        loadActiveTabIfNeeded();
        if (activeTab == TAB_EXPLORE && !topicsLoaded && !topicsLoading) {
            fetchTopics();
        }
    }

    @Override
    public void onHide() {
        setAppBarHidden(false);
    }

    @Override
    public boolean onBackPressed() {
        return false;
    }

    void setTheme(HarpyTheme newTheme) {
        onThemeChanged(newTheme);
    }

    @Override
    public void onThemeChanged(HarpyTheme newTheme) {
        if (newTheme == null) return;
        theme = newTheme;
        if (pullRefresh != null) pullRefresh.setTheme(theme);
        if (searchButton != null) {
            HarpyIcons.setColor(searchButton, theme.text);
            searchButton.setBackground(HarpyButtons.transparentRipple(activity, theme, 18));
        }
        if (refreshButton != null) {
            HarpyIcons.setColor(refreshButton, theme.text);
            refreshButton.setBackground(HarpyButtons.transparentRipple(activity, theme, 18));
        }
        if (footerInner != null && footerSpinner != null) {
            footerInner.removeView(footerSpinner);
            footerSpinner = new HarpySpinner(activity, theme);
            FrameLayout.LayoutParams spLp = new FrameLayout.LayoutParams(dp(24), dp(24));
            spLp.gravity = Gravity.CENTER;
            footerInner.addView(footerSpinner, spLp);
        }
        restyleTabs();
        rebuildTopicChips();
        if (popularTitleView != null) {
            popularTitleView.setTextColor(theme.text);
            popularTitleView.setTextSize(14 + theme.fontDelta);
        }
        if (popularChevron != null) HarpyIcons.setColor(popularChevron, theme.subtext);
        rebuildPopularCards();
        if (adapter != null) adapter.notifyDataSetChanged();
    }

    @Override
    public void onFilterStateChanged() {
        if (destroyed) return;
        if (activeTab == TAB_FEED || activeTab == TAB_EXPLORE) {
            renderActiveTab();
        }
    }

    @Override
    public void onDestroy() {
        destroyed = true;
        feedGeneration++;
        exploreGeneration++;
        joinedGeneration++;
        topicsGeneration++;
        popularGeneration++;
    }

    // ---- Header & Tabs ----

    private View buildTabAndActionsRow() {
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(0, dp(8), 0, dp(2));

        HorizontalScrollView tabScroll = new HorizontalScrollView(activity);
        tabScroll.setHorizontalScrollBarEnabled(false);
        tabScroll.setOverScrollMode(View.OVER_SCROLL_NEVER);
        tabScroll.setFillViewport(false);

        LinearLayout tabStrip = new LinearLayout(activity);
        tabStrip.setOrientation(LinearLayout.HORIZONTAL);
        tabStrip.setGravity(Gravity.CENTER_VERTICAL);

        String[] labels = {
                HarpyI18n.t("communities.tab_feed", "feed"),
                HarpyI18n.t("communities.tab_explore", "explore"),
                HarpyI18n.t("communities.tab_joined", "joined")
        };
        for (int i = 0; i < labels.length; i++) {
            final int tabIndex = i;
            TextView tab = new TextView(activity);
            tab.setText(labels[i]);
            tab.setTextSize(14 + theme.fontDelta);
            tab.setSingleLine(true);
            tab.setGravity(Gravity.CENTER);
            tab.setPadding(dp(14), dp(8), dp(14), dp(8));
            tab.setClickable(true);
            tab.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    selectTab(tabIndex);
                }
            });
            LinearLayout.LayoutParams tp = new LinearLayout.LayoutParams(-2, dp(36));
            if (i > 0) tp.leftMargin = dp(6);
            tabStrip.addView(tab, tp);
            tabButtons[i] = tab;
        }
        restyleTabs();
        tabScroll.addView(tabStrip, new HorizontalScrollView.LayoutParams(-2, -2));

        LinearLayout.LayoutParams scrollLp = new LinearLayout.LayoutParams(0, -2, 1f);
        scrollLp.rightMargin = dp(6);
        row.addView(tabScroll, scrollLp);

        searchButton = HarpyIcons.create(activity, HarpyIcons.Icon.SEARCH, dp(19), theme.text);
        searchButton.setPadding(dp(8), dp(8), dp(8), dp(8));
        searchButton.setBackground(HarpyButtons.transparentRipple(activity, theme, 18));
        searchButton.setClickable(true);
        HarpyA11y.button(searchButton, HarpyI18n.t("communities.search", "search communities"));
        searchButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (host != null) host.openCommunitySearch();
            }
        });
        row.addView(searchButton, new LinearLayout.LayoutParams(dp(36), dp(36)));

        refreshButton = HarpyIcons.create(activity, HarpyIcons.Icon.REFRESH, dp(19), theme.text);
        refreshButton.setPadding(dp(8), dp(8), dp(8), dp(8));
        refreshButton.setBackground(HarpyButtons.transparentRipple(activity, theme, 18));
        refreshButton.setClickable(true);
        HarpyA11y.button(refreshButton, HarpyI18n.t("common.refresh", "refresh"));
        refreshButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                refreshActiveTab(true);
            }
        });
        LinearLayout.LayoutParams refreshLp = new LinearLayout.LayoutParams(dp(36), dp(36));
        refreshLp.leftMargin = dp(2);
        row.addView(refreshButton, refreshLp);

        return row;
    }

    private void restyleTabs() {
        for (int i = 0; i < tabButtons.length; i++) {
            TextView tab = tabButtons[i];
            if (tab == null) continue;
            boolean selected = i == activeTab;
            tab.setTextSize(14 + theme.fontDelta);
            tab.setTypeface(Fonts.comfortaa(activity, selected));
            tab.setTextColor(selected ? theme.primary : theme.subtext);
            int bg = selected ? theme.alternateCard : theme.card;
            int stroke = selected ? HarpyTheme.withAlpha(theme.primary, 0xCC) : 0;
            int strokePx = selected ? Math.max(1, dp(1)) : 0;
            tab.setBackground(HarpyButtons.rippleSurface(activity, theme, bg, stroke,
                    strokePx, 18, HarpyTheme.withAlpha(theme.secondary, 0x1A)));
            HarpyA11y.tab(tab, tab.getText(), selected);
        }
    }

    private LinearLayout buildExploreHeader() {
        LinearLayout container = new LinearLayout(activity);
        container.setOrientation(LinearLayout.VERTICAL);
        container.setPadding(0, dp(8), 0, dp(2));

        HorizontalScrollView chipScroll = new HorizontalScrollView(activity);
        chipScroll.setHorizontalScrollBarEnabled(false);
        chipScroll.setOverScrollMode(View.OVER_SCROLL_NEVER);
        topicsChipRow = new LinearLayout(activity);
        topicsChipRow.setOrientation(LinearLayout.HORIZONTAL);
        topicsChipRow.setGravity(Gravity.CENTER_VERTICAL);
        chipScroll.addView(topicsChipRow, new HorizontalScrollView.LayoutParams(-2, -2));
        container.addView(chipScroll, new LinearLayout.LayoutParams(-1, -2));
        rebuildTopicChips();

        popularSection = new LinearLayout(activity);
        popularSection.setOrientation(LinearLayout.VERTICAL);
        popularSection.setVisibility(View.GONE);
        LinearLayout.LayoutParams psLp = new LinearLayout.LayoutParams(-1, -2);
        psLp.topMargin = dp(10);
        container.addView(popularSection, psLp);

        LinearLayout popularHeader = new LinearLayout(activity);
        popularHeader.setOrientation(LinearLayout.HORIZONTAL);
        popularHeader.setGravity(Gravity.CENTER_VERTICAL);
        popularHeader.setPadding(dp(4), dp(6), dp(4), dp(6));
        popularHeader.setBackground(HarpyButtons.transparentRipple(activity, theme, 8));
        popularHeader.setClickable(true);
        popularHeader.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                popularExpanded = !popularExpanded;
                updatePopularExpandedState();
            }
        });

        popularTitleView = new TextView(activity);
        popularTitleView.setText(HarpyI18n.t("communities.popular", "popular communities"));
        popularTitleView.setTextSize(14 + theme.fontDelta);
        popularTitleView.setTypeface(Fonts.comfortaa(activity, true));
        popularTitleView.setTextColor(theme.text);
        popularHeader.addView(popularTitleView, new LinearLayout.LayoutParams(0, -2, 1f));

        popularChevron = HarpyIcons.create(activity, HarpyIcons.Icon.CHEVRON_DOWN, dp(16),
                theme.subtext);
        popularHeader.addView(popularChevron, new LinearLayout.LayoutParams(dp(20), dp(20)));
        HarpyA11y.button(popularHeader, HarpyI18n.t("communities.toggle_popular",
                "toggle popular communities"));
        popularSection.addView(popularHeader, new LinearLayout.LayoutParams(-1, -2));

        popularScroll = new HorizontalScrollView(activity);
        popularScroll.setHorizontalScrollBarEnabled(false);
        popularScroll.setOverScrollMode(View.OVER_SCROLL_NEVER);
        popularCardsRow = new LinearLayout(activity);
        popularCardsRow.setOrientation(LinearLayout.HORIZONTAL);
        popularCardsRow.setPadding(0, dp(2), 0, dp(4));
        popularScroll.addView(popularCardsRow, new HorizontalScrollView.LayoutParams(-2, -2));
        popularSection.addView(popularScroll, new LinearLayout.LayoutParams(-1, -2));
        updatePopularExpandedState();

        return container;
    }

    private void updatePopularExpandedState() {
        if (popularScroll != null) {
            popularScroll.setVisibility(popularExpanded ? View.VISIBLE : View.GONE);
        }
        if (popularChevron != null) {
            popularChevron.setRotation(popularExpanded ? 0f : -90f);
        }
    }

    private void rebuildTopicChips() {
        if (topicsChipRow == null) return;
        topicsChipRow.removeAllViews();
        topicsChipRow.addView(buildTopicChip("",
                HarpyI18n.t("communities.topic_all", "all"), false));
        for (int i = 0; i < topics.size(); i++) {
            CommunityModel.Topic topic = topics.get(i);
            if (topic == null || topic.id.isEmpty() || topic.name.isEmpty()) continue;
            topicsChipRow.addView(buildTopicChip(topic.id, topic.name, true));
        }
    }

    private View buildTopicChip(final String topicId, String label, boolean hasLeftMargin) {
        final boolean selected = selectedTopicId.equals(topicId);
        TextView chip = new TextView(activity);
        chip.setText(label);
        chip.setTextSize(13 + theme.fontDelta);
        chip.setTypeface(Fonts.comfortaa(activity, selected));
        chip.setSingleLine(true);
        chip.setGravity(Gravity.CENTER);
        chip.setPadding(dp(12), dp(6), dp(12), dp(6));
        chip.setTextColor(selected ? theme.onPrimary : theme.subtext);
        int bg = selected ? theme.primary : theme.card;
        int ripple = HarpyTheme.withAlpha(selected ? theme.onPrimary : theme.secondary, 0x24);
        chip.setBackground(HarpyButtons.rippleSurface(activity, theme, bg, 0, 0, 16, ripple));
        chip.setClickable(true);
        HarpyA11y.tab(chip, label, selected);
        chip.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                selectTopic(topicId);
            }
        });
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-2, dp(32));
        if (hasLeftMargin) lp.leftMargin = dp(6);
        chip.setLayoutParams(lp);
        return chip;
    }

    private void rebuildPopularCards() {
        if (popularSection == null || popularCardsRow == null) return;
        if (activeTab != TAB_EXPLORE || selectedTopicId.isEmpty()
                || (popularCommunities.isEmpty() && !popularLoading)) {
            popularSection.setVisibility(View.GONE);
            return;
        }
        popularSection.setVisibility(View.VISIBLE);
        popularCardsRow.removeAllViews();
        if (popularLoading && popularCommunities.isEmpty()) {
            for (int i = 0; i < 3; i++) {
                View placeholder = new View(activity);
                placeholder.setBackground(Shimmer.create(theme, dp(12)));
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(dp(196), dp(96));
                if (i > 0) lp.leftMargin = dp(10);
                popularCardsRow.addView(placeholder, lp);
            }
            return;
        }
        for (int i = 0; i < popularCommunities.size(); i++) {
            final CommunityModel community = popularCommunities.get(i);
            if (community == null) continue;
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(dp(216), -2);
            if (i > 0) lp.leftMargin = dp(10);
            popularCardsRow.addView(buildCompactCommunityCard(community), lp);
        }
        updatePopularExpandedState();
    }

    private View buildCompactCommunityCard(final CommunityModel model) {
        LinearLayout card = new LinearLayout(activity);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackground(HarpyButtons.cardRipple(activity, theme));
        card.setClickable(true);
        card.setFocusable(true);
        if (Build.VERSION.SDK_INT >= 21) {
            card.setOutlineProvider(new ViewOutlineProvider() {
                @Override
                public void getOutline(View view, Outline outline) {
                    outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(), dp(12));
                }
            });
            card.setClipToOutline(true);
        }

        FrameLayout bannerWrap = new FrameLayout(activity);
        bannerWrap.setBackground(bannerFallbackDrawable());
        if (model.bannerUrl != null && !model.bannerUrl.isEmpty()) {
            ImageView banner = new ImageView(activity);
            banner.setScaleType(ImageView.ScaleType.CENTER_CROP);
            bannerWrap.addView(banner, new FrameLayout.LayoutParams(-1, -1));
            ImageLoader.load(model.bannerUrl, banner, theme);
        } else {
            ImageView icon = HarpyIcons.create(activity, HarpyIcons.Icon.PERSON_2, dp(20),
                    theme.accent);
            bannerWrap.addView(icon, new FrameLayout.LayoutParams(dp(20), dp(20), Gravity.CENTER));
        }
        card.addView(bannerWrap, new LinearLayout.LayoutParams(-1, dp(52)));

        LinearLayout info = new LinearLayout(activity);
        info.setOrientation(LinearLayout.VERTICAL);
        info.setPadding(dp(10), dp(8), dp(10), dp(10));

        TextView name = new TextView(activity);
        name.setText(model.name != null ? model.name : "");
        name.setTextSize(14 + theme.fontDelta);
        name.setTypeface(Fonts.comfortaa(activity, true));
        name.setTextColor(theme.text);
        name.setSingleLine(true);
        name.setEllipsize(TextUtils.TruncateAt.END);
        info.addView(name, new LinearLayout.LayoutParams(-1, -2));

        LinearLayout metaRow = new LinearLayout(activity);
        metaRow.setOrientation(LinearLayout.HORIZONTAL);
        metaRow.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams mrLp = new LinearLayout.LayoutParams(-1, -2);
        mrLp.topMargin = dp(4);

        TextView members = new TextView(activity);
        members.setText(HarpyI18n.tf("communities.members_count", "%s members",
                formatCount(model.memberCount)));
        members.setTextSize(12);
        members.setTypeface(Fonts.openSans(activity, false));
        members.setTextColor(theme.subtext);
        members.setSingleLine(true);
        members.setEllipsize(TextUtils.TruncateAt.END);
        metaRow.addView(members, new LinearLayout.LayoutParams(0, -2, 1f));

        String roleLabel = resolveRoleLabel(model.role);
        if (!roleLabel.isEmpty()) {
            TextView badge = buildRoleBadge(roleLabel, model.isModeratorOrAdmin());
            LinearLayout.LayoutParams bp = new LinearLayout.LayoutParams(-2, -2);
            bp.leftMargin = dp(6);
            metaRow.addView(badge, bp);
        }
        info.addView(metaRow, mrLp);
        card.addView(info, new LinearLayout.LayoutParams(-1, -2));

        card.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (host != null) host.openCommunity(model);
            }
        });
        return card;
    }

    // ---- Tab Switching & Data Loading ----

    private void selectTab(int tab) {
        if (tab < 0 || tab >= TAB_COUNT || tab == activeTab) return;
        activeTab = tab;
        if (pullRefresh != null) pullRefresh.setRefreshing(false);
        restyleTabs();
        if (exploreHeaderContainer != null) {
            exploreHeaderContainer.setVisibility(
                    activeTab == TAB_EXPLORE ? View.VISIBLE : View.GONE);
            if (headerBox != null) headerBox.requestLayout();
        }
        rebuildPopularCards();
        setAppBarHidden(false);
        lastFirstVisible = -1;
        scrollAccum = 0;
        renderActiveTab();
        loadActiveTabIfNeeded();
        if (activeTab == TAB_EXPLORE && !topicsLoaded && !topicsLoading) {
            fetchTopics();
        }
    }

    private void selectTopic(String topicId) {
        String next = topicId != null ? topicId : "";
        if (selectedTopicId.equals(next)) return;
        selectedTopicId = next;
        exploreGeneration++;
        popularGeneration++;
        exploreRaw.clear();
        exploreCursor = "";
        exploreLoaded = false;
        exploreLoading = false;
        exploreLoadingMore = false;
        exploreError = false;
        exploreErrorMessage = "";
        popularCommunities.clear();
        popularLoading = false;
        popularExpanded = true;
        rebuildTopicChips();
        rebuildPopularCards();
        if (pullRefresh != null) pullRefresh.setRefreshing(false);
        renderActiveTab();
        fetchExplore(null);
        if (!selectedTopicId.isEmpty()) {
            fetchPopularByTopic(selectedTopicId);
        }
    }

    private void loadActiveTabIfNeeded() {
        if (activeTab == TAB_FEED) {
            if (!feedLoaded && !feedLoading) fetchFeed(null);
        } else if (activeTab == TAB_EXPLORE) {
            if (!topicsLoaded && !topicsLoading) fetchTopics();
            if (!exploreLoaded && !exploreLoading) fetchExplore(null);
            if (!selectedTopicId.isEmpty() && popularCommunities.isEmpty() && !popularLoading) {
                fetchPopularByTopic(selectedTopicId);
            }
        } else if (activeTab == TAB_JOINED) {
            if (!joinedLoaded && !joinedLoading) fetchJoined(null);
        }
    }

    private void refreshActiveTab(boolean showSpinner) {
        if (destroyed) return;
        if (!isBackendReady()) {
            if (pullRefresh != null) pullRefresh.setRefreshing(false);
            markActiveTabError(HarpyI18n.t("common.load_failed", "something went wrong"));
            renderActiveTab();
            return;
        }
        if (showSpinner && pullRefresh != null) {
            pullRefresh.setRefreshing(true);
        }
        if (activeTab == TAB_FEED) {
            fetchFeed(null);
        } else if (activeTab == TAB_EXPLORE) {
            if (!topicsLoaded && !topicsLoading) fetchTopics();
            fetchExplore(null);
            if (!selectedTopicId.isEmpty()) fetchPopularByTopic(selectedTopicId);
        } else if (activeTab == TAB_JOINED) {
            fetchJoined(null);
        }
        if (showSpinner) {
            HarpyToast.show(activity, theme,
                    HarpyI18n.t("communities.refreshing", "refreshing communities"), false);
        }
    }

    private void markActiveTabError(String msg) {
        if (activeTab == TAB_FEED) {
            feedError = true;
            feedErrorMessage = msg;
            feedLoaded = true;
        } else if (activeTab == TAB_EXPLORE) {
            exploreError = true;
            exploreErrorMessage = msg;
            exploreLoaded = true;
        } else if (activeTab == TAB_JOINED) {
            joinedError = true;
            joinedErrorMessage = msg;
            joinedLoaded = true;
        }
    }

    private boolean isBackendReady() {
        return HarpyBackend.isReady() && HarpyBackend.get() != null;
    }

    private void fetchFeed(final String cursor) {
        if (destroyed) return;
        final boolean isInitial = cursor == null || cursor.isEmpty();
        if (!isBackendReady() || HarpyBackend.get().timelines() == null) {
            feedLoading = false;
            feedLoadingMore = false;
            if (isInitial && feedRaw.isEmpty()) {
                feedError = true;
                feedErrorMessage = HarpyI18n.t("common.load_failed", "something went wrong");
                feedLoaded = true;
            }
            if (pullRefresh != null) pullRefresh.setRefreshing(false);
            if (activeTab == TAB_FEED) renderActiveTab();
            return;
        }
        final int gen = ++feedGeneration;
        if (isInitial) {
            feedLoading = true;
            feedLoadingMore = false;
            feedError = false;
            feedErrorMessage = "";
        } else {
            feedLoadingMore = true;
        }
        if (activeTab == TAB_FEED) renderActiveTab();

        HarpyBackend.get().timelines().fetchTimeline(
                BackendServices.TimelineKind.COMMUNITIES_HOME, null,
                isInitial ? null : cursor,
                new BackendTypes.Callback<BackendTypes.PageResult<TweetModel>>() {
                    @Override
                    public void onSuccess(final BackendTypes.PageResult<TweetModel> page) {
                        if (destroyed) return;
                        activity.runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                if (destroyed || gen != feedGeneration) return;
                                feedLoading = false;
                                feedLoadingMore = false;
                                feedError = false;
                                feedErrorMessage = "";
                                feedLoaded = true;
                                if (isInitial) feedRaw.clear();
                                if (page != null && page.items != null) {
                                    appendUniqueTweets(feedRaw, page.items);
                                    feedCursor = page.bottomCursor != null
                                            ? page.bottomCursor : "";
                                } else {
                                    feedCursor = "";
                                }
                                if (pullRefresh != null) pullRefresh.setRefreshing(false);
                                if (activeTab == TAB_FEED) renderActiveTab();
                            }
                        });
                    }

                    @Override
                    public void onError(final BackendTypes.Error err) {
                        if (destroyed) return;
                        activity.runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                if (destroyed || gen != feedGeneration) return;
                                feedLoading = false;
                                feedLoadingMore = false;
                                feedLoaded = true;
                                String msg = errorText(err);
                                if (isInitial && feedRaw.isEmpty()) {
                                    feedError = true;
                                    feedErrorMessage = msg;
                                    feedErrorDetail = ErrorRetryView.formatError("CommunitiesPage", err);
                                } else {
                                    if (!isInitial) feedCursor = "";
                                    HarpyToast.show(activity, theme,
                                            ErrorRetryView.formatError("CommunitiesPage", err),
                                            true);
                                }
                                if (pullRefresh != null) pullRefresh.setRefreshing(false);
                                if (activeTab == TAB_FEED) renderActiveTab();
                            }
                        });
                    }
                });
    }

    private void fetchTopics() {
        if (destroyed || topicsLoading) return;
        if (!isBackendReady() || HarpyBackend.get().communities() == null) return;
        final int gen = ++topicsGeneration;
        topicsLoading = true;
        HarpyBackend.get().communities().fetchTopics(
                new BackendTypes.Callback<List<CommunityModel.Topic>>() {
                    @Override
                    public void onSuccess(final List<CommunityModel.Topic> result) {
                        if (destroyed) return;
                        activity.runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                if (destroyed || gen != topicsGeneration) return;
                                topicsLoading = false;
                                topicsLoaded = true;
                                topics.clear();
                                if (result != null) {
                                    for (CommunityModel.Topic topic : result) {
                                        if (topic != null && !topic.id.isEmpty()
                                                && !topic.name.isEmpty()) {
                                            topics.add(topic);
                                        }
                                    }
                                }
                                rebuildTopicChips();
                            }
                        });
                    }

                    @Override
                    public void onError(BackendTypes.Error error) {
                        if (destroyed) return;
                        activity.runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                if (destroyed || gen != topicsGeneration) return;
                                topicsLoading = false;
                            }
                        });
                    }
                });
    }

    private void fetchPopularByTopic(final String topicId) {
        if (destroyed || topicId == null || topicId.isEmpty()) return;
        if (!isBackendReady() || HarpyBackend.get().communities() == null) return;
        final int gen = ++popularGeneration;
        popularLoading = true;
        rebuildPopularCards();
        HarpyBackend.get().communities().fetchPopularByTopic(topicId, null,
                new BackendTypes.Callback<BackendTypes.PageResult<CommunityModel>>() {
                    @Override
                    public void onSuccess(final BackendTypes.PageResult<CommunityModel> page) {
                        if (destroyed) return;
                        activity.runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                if (destroyed || gen != popularGeneration
                                        || !topicId.equals(selectedTopicId)) {
                                    return;
                                }
                                popularLoading = false;
                                popularCommunities.clear();
                                if (page != null && page.items != null) {
                                    for (CommunityModel m : page.items) {
                                        if (m != null && m.id != null && !m.id.isEmpty()) {
                                            popularCommunities.add(m);
                                        }
                                    }
                                }
                                rebuildPopularCards();
                            }
                        });
                    }

                    @Override
                    public void onError(BackendTypes.Error error) {
                        if (destroyed) return;
                        activity.runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                if (destroyed || gen != popularGeneration
                                        || !topicId.equals(selectedTopicId)) {
                                    return;
                                }
                                popularLoading = false;
                                popularCommunities.clear();
                                rebuildPopularCards();
                            }
                        });
                    }
                });
    }

    private void fetchExplore(final String cursor) {
        if (destroyed) return;
        final boolean isInitial = cursor == null || cursor.isEmpty();
        final String topicIdSnapshot = selectedTopicId;
        if (!isBackendReady() || HarpyBackend.get().timelines() == null) {
            exploreLoading = false;
            exploreLoadingMore = false;
            if (isInitial && exploreRaw.isEmpty()) {
                exploreError = true;
                exploreErrorMessage = HarpyI18n.t("common.load_failed", "something went wrong");
                exploreLoaded = true;
            }
            if (pullRefresh != null) pullRefresh.setRefreshing(false);
            if (activeTab == TAB_EXPLORE) renderActiveTab();
            return;
        }
        final int gen = ++exploreGeneration;
        if (isInitial) {
            exploreLoading = true;
            exploreLoadingMore = false;
            exploreError = false;
            exploreErrorMessage = "";
        } else {
            exploreLoadingMore = true;
        }
        if (activeTab == TAB_EXPLORE) renderActiveTab();

        final BackendServices.TimelineKind kind = topicIdSnapshot.isEmpty()
                ? BackendServices.TimelineKind.COMMUNITIES_RANKED
                : BackendServices.TimelineKind.COMMUNITIES_EXPLORE;
        final String targetId = topicIdSnapshot.isEmpty() ? null : topicIdSnapshot;

        HarpyBackend.get().timelines().fetchTimeline(kind, targetId,
                isInitial ? null : cursor,
                new BackendTypes.Callback<BackendTypes.PageResult<TweetModel>>() {
                    @Override
                    public void onSuccess(final BackendTypes.PageResult<TweetModel> page) {
                        if (destroyed) return;
                        activity.runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                if (destroyed || gen != exploreGeneration
                                        || !topicIdSnapshot.equals(selectedTopicId)) {
                                    return;
                                }
                                exploreLoading = false;
                                exploreLoadingMore = false;
                                exploreError = false;
                                exploreErrorMessage = "";
                                exploreLoaded = true;
                                if (isInitial) exploreRaw.clear();
                                if (page != null && page.items != null) {
                                    appendUniqueTweets(exploreRaw, page.items);
                                    exploreCursor = page.bottomCursor != null
                                            ? page.bottomCursor : "";
                                } else {
                                    exploreCursor = "";
                                }
                                if (pullRefresh != null) pullRefresh.setRefreshing(false);
                                if (activeTab == TAB_EXPLORE) renderActiveTab();
                            }
                        });
                    }

                    @Override
                    public void onError(final BackendTypes.Error err) {
                        if (destroyed) return;
                        activity.runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                if (destroyed || gen != exploreGeneration
                                        || !topicIdSnapshot.equals(selectedTopicId)) {
                                    return;
                                }
                                exploreLoading = false;
                                exploreLoadingMore = false;
                                exploreLoaded = true;
                                String msg = errorText(err);
                                if (isInitial && exploreRaw.isEmpty()) {
                                    exploreError = true;
                                    exploreErrorMessage = msg;
                                    exploreErrorDetail = ErrorRetryView.formatError("CommunitiesPage", err);
                                } else {
                                    if (!isInitial) exploreCursor = "";
                                    HarpyToast.show(activity, theme,
                                            ErrorRetryView.formatError("CommunitiesPage", err),
                                            true);
                                }
                                if (pullRefresh != null) pullRefresh.setRefreshing(false);
                                if (activeTab == TAB_EXPLORE) renderActiveTab();
                            }
                        });
                    }
                });
    }

    private void fetchJoined(final String cursor) {
        if (destroyed) return;
        final boolean isInitial = cursor == null || cursor.isEmpty();
        if (!isBackendReady() || HarpyBackend.get().communities() == null) {
            joinedLoading = false;
            joinedLoadingMore = false;
            if (isInitial && joinedItems.isEmpty()) {
                joinedError = true;
                joinedErrorMessage = HarpyI18n.t("common.load_failed", "something went wrong");
                joinedLoaded = true;
            }
            if (pullRefresh != null) pullRefresh.setRefreshing(false);
            if (activeTab == TAB_JOINED) renderActiveTab();
            return;
        }
        final int gen = ++joinedGeneration;
        if (isInitial) {
            joinedLoading = true;
            joinedLoadingMore = false;
            joinedError = false;
            joinedErrorMessage = "";
        } else {
            joinedLoadingMore = true;
        }
        if (activeTab == TAB_JOINED) renderActiveTab();

        HarpyBackend.get().communities().fetchJoined(isInitial ? null : cursor,
                new BackendTypes.Callback<BackendTypes.PageResult<CommunityModel>>() {
                    @Override
                    public void onSuccess(final BackendTypes.PageResult<CommunityModel> page) {
                        if (destroyed) return;
                        activity.runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                if (destroyed || gen != joinedGeneration) return;
                                joinedLoading = false;
                                joinedLoadingMore = false;
                                joinedError = false;
                                joinedErrorMessage = "";
                                joinedLoaded = true;
                                if (isInitial) joinedItems.clear();
                                if (page != null && page.items != null) {
                                    appendUniqueCommunities(joinedItems, page.items);
                                    joinedCursor = page.bottomCursor != null
                                            ? page.bottomCursor : "";
                                } else {
                                    joinedCursor = "";
                                }
                                if (pullRefresh != null) pullRefresh.setRefreshing(false);
                                if (activeTab == TAB_JOINED) renderActiveTab();
                            }
                        });
                    }

                    @Override
                    public void onError(final BackendTypes.Error err) {
                        if (destroyed) return;
                        activity.runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                if (destroyed || gen != joinedGeneration) return;
                                joinedLoading = false;
                                joinedLoadingMore = false;
                                joinedLoaded = true;
                                String msg = errorText(err);
                                if (isInitial && joinedItems.isEmpty()) {
                                    joinedError = true;
                                    joinedErrorMessage = msg;
                                    joinedErrorDetail = ErrorRetryView.formatError(
                                            "CommunitiesPage", err);
                                } else {
                                    if (!isInitial) joinedCursor = "";
                                    HarpyToast.show(activity, theme,
                                            ErrorRetryView.formatError("CommunitiesPage", err),
                                            true);
                                }
                                if (pullRefresh != null) pullRefresh.setRefreshing(false);
                                if (activeTab == TAB_JOINED) renderActiveTab();
                            }
                        });
                    }
                });
    }

    // ---- Rendering & Scrolling ----

    private void renderActiveTab() {
        displayedItems.clear();
        stateMode = 0;
        stateMessage = "";
        boolean loadingMore = false;

        if (activeTab == TAB_FEED) {
            List<TweetModel> filtered = applyFilter(feedRaw);
            if (feedLoading && feedRaw.isEmpty()) {
                stateMode = STATE_LOADING;
            } else if (feedError && feedRaw.isEmpty()) {
                stateMode = STATE_ERROR;
                stateMessage = feedErrorMessage;
            } else if (filtered.isEmpty()) {
                stateMode = STATE_EMPTY;
                stateMessage = HarpyI18n.t("communities.empty_feed", "no community posts yet");
            } else {
                displayedItems.addAll(filtered);
            }
            loadingMore = feedLoadingMore;
        } else if (activeTab == TAB_EXPLORE) {
            List<TweetModel> filtered = applyFilter(exploreRaw);
            if (exploreLoading && exploreRaw.isEmpty()) {
                stateMode = STATE_LOADING;
            } else if (exploreError && exploreRaw.isEmpty()) {
                stateMode = STATE_ERROR;
                stateMessage = exploreErrorMessage;
            } else if (filtered.isEmpty()) {
                stateMode = STATE_EMPTY;
                stateMessage = HarpyI18n.t("communities.empty_explore", "no posts found");
            } else {
                displayedItems.addAll(filtered);
            }
            loadingMore = exploreLoadingMore;
        } else if (activeTab == TAB_JOINED) {
            if (joinedLoading && joinedItems.isEmpty()) {
                stateMode = STATE_LOADING;
            } else if (joinedError && joinedItems.isEmpty()) {
                stateMode = STATE_ERROR;
                stateMessage = joinedErrorMessage;
            } else if (joinedItems.isEmpty()) {
                stateMode = STATE_EMPTY;
                stateMessage = HarpyI18n.t("communities.empty_joined", "no joined communities");
            } else {
                displayedItems.addAll(joinedItems);
            }
            loadingMore = joinedLoadingMore;
        }

        if (footerInner != null) {
            footerInner.setVisibility(loadingMore ? View.VISIBLE : View.GONE);
        }
        if (adapter != null) adapter.notifyDataSetChanged();
    }

    private List<TweetModel> applyFilter(List<TweetModel> raw) {
        FilterState filter = FilterState.current;
        if (filter == null) return new ArrayList<>(raw);
        List<TweetModel> out = new ArrayList<>(raw.size());
        for (int i = 0; i < raw.size(); i++) {
            TweetModel model = raw.get(i);
            if (model == null) continue;
            if (filter.shouldHide(model, activity)) continue;
            out.add(model);
        }
        return out;
    }

    private void handleScroll(AbsListView view, int firstVisible, int visibleCount,
                              int totalCount) {
        View firstChild = view.getChildAt(0);
        int top = firstChild != null ? firstChild.getTop() : 0;
        int dy;
        if (lastFirstVisible < 0) {
            dy = 0;
        } else if (firstVisible == lastFirstVisible) {
            dy = lastFirstTop - top;
        } else {
            dy = firstVisible > lastFirstVisible ? dp(12) : -dp(12);
        }
        lastFirstVisible = firstVisible;
        lastFirstTop = top;

        if (firstVisible <= 0) {
            scrollAccum = 0;
            setAppBarHidden(false);
        } else {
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

        if (!destroyed && totalCount > 0 && firstVisible + visibleCount >= totalCount - 3) {
            loadMoreIfPossible();
        }
    }

    private void loadMoreIfPossible() {
        if (!isBackendReady()) return;
        if (activeTab == TAB_FEED) {
            if (!feedLoading && !feedLoadingMore && !feedCursor.isEmpty()) {
                fetchFeed(feedCursor);
            }
        } else if (activeTab == TAB_EXPLORE) {
            if (!exploreLoading && !exploreLoadingMore && !exploreCursor.isEmpty()) {
                fetchExplore(exploreCursor);
            }
        } else if (activeTab == TAB_JOINED) {
            if (!joinedLoading && !joinedLoadingMore && !joinedCursor.isEmpty()) {
                fetchJoined(joinedCursor);
            }
        }
    }

    private void setAppBarHidden(boolean hidden) {
        if (appBarHidden == hidden) return;
        appBarHidden = hidden;
        if (host != null) host.setAppBarHidden(hidden);
    }

    // ---- Adapter ----

    private final class CommunitiesAdapter extends BaseAdapter {

        @Override
        public int getCount() {
            return stateMode != 0 ? 1 : displayedItems.size();
        }

        @Override
        public Object getItem(int position) {
            return stateMode != 0 ? null : displayedItems.get(position);
        }

        @Override
        public long getItemId(int position) {
            if (stateMode != 0) return -1L;
            Object item = displayedItems.get(position);
            if (item instanceof TweetModel) {
                long id = ((TweetModel) item).tweetId;
                return id != 0L ? id : position;
            }
            if (item instanceof CommunityModel) {
                String id = ((CommunityModel) item).id;
                if (id != null && !id.isEmpty()) return id.hashCode();
            }
            return position;
        }

        @Override
        public int getViewTypeCount() {
            return 3;
        }

        @Override
        public int getItemViewType(int position) {
            if (stateMode != 0) return VIEW_TYPE_STATE;
            Object item = displayedItems.get(position);
            return item instanceof CommunityModel ? VIEW_TYPE_COMMUNITY : VIEW_TYPE_TWEET;
        }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            int viewType = getItemViewType(position);
            if (viewType == VIEW_TYPE_STATE) {
                return buildStateView();
            }
            if (viewType == VIEW_TYPE_COMMUNITY) {
                CommunityModel community = (CommunityModel) displayedItems.get(position);
                return buildCommunityCard(community);
            }
            TweetCardView card;
            if (convertView instanceof TweetCardView) {
                card = (TweetCardView) convertView;
            } else {
                card = new TweetCardView(activity, theme, CommunitiesPage.this);
                card.setLayoutParams(new AbsListView.LayoutParams(-1, -2));
            }
            card.setTheme(theme);
            card.bind((TweetModel) displayedItems.get(position));
            return card;
        }
    }

    private View buildStateView() {
        LinearLayout box = new LinearLayout(activity);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setLayoutParams(new AbsListView.LayoutParams(-1, -2));

        if (stateMode == STATE_LOADING) {
            box.setPadding(0, dp(4), 0, dp(16));
            int count = activeTab == TAB_JOINED ? 4 : 5;
            for (int i = 0; i < count; i++) {
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
                if (i > 0) lp.topMargin = dp(12);
                box.addView(Shimmer.tweetPlaceholder(activity, theme), lp);
            }
            return box;
        }

        if (stateMode == STATE_ERROR) {
            String stateDetail = activeTab == TAB_FEED ? feedErrorDetail
                    : activeTab == TAB_EXPLORE ? exploreErrorDetail : joinedErrorDetail;
            ErrorRetryView retry = new ErrorRetryView(activity, theme, stateMessage,
                    stateDetail,
                    new Runnable() {
                        @Override
                        public void run() {
                            refreshActiveTab(false);
                        }
                    });
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
            lp.topMargin = dp(24);
            box.addView(retry, lp);
            return box;
        }

        box.setGravity(Gravity.CENTER);
        box.setPadding(dp(24), dp(48), dp(24), dp(48));
        ImageView icon = HarpyIcons.create(activity, HarpyIcons.Icon.PERSON_2, dp(36),
                HarpyTheme.withAlpha(theme.subtext, 0x99));
        box.addView(icon, new LinearLayout.LayoutParams(dp(36), dp(36)));
        TextView text = new TextView(activity);
        text.setText(stateMessage);
        text.setTextSize(17 + theme.fontDelta);
        text.setTypeface(Fonts.comfortaaLight(activity));
        text.setTextColor(theme.subtext);
        text.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams tp = new LinearLayout.LayoutParams(-2, -2);
        tp.topMargin = dp(12);
        box.addView(text, tp);
        return box;
    }

    private View buildCommunityCard(final CommunityModel model) {
        LinearLayout card = new LinearLayout(activity);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setLayoutParams(new AbsListView.LayoutParams(-1, -2));
        card.setBackground(HarpyButtons.cardRipple(activity, theme));
        card.setClickable(true);
        card.setFocusable(true);
        if (Build.VERSION.SDK_INT >= 21) {
            card.setOutlineProvider(new ViewOutlineProvider() {
                @Override
                public void getOutline(View view, Outline outline) {
                    outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(), dp(12));
                }
            });
            card.setClipToOutline(true);
        }

        FrameLayout bannerWrap = new FrameLayout(activity);
        bannerWrap.setBackground(bannerFallbackDrawable());
        if (model.bannerUrl != null && !model.bannerUrl.isEmpty()) {
            ImageView banner = new ImageView(activity);
            banner.setScaleType(ImageView.ScaleType.CENTER_CROP);
            bannerWrap.addView(banner, new FrameLayout.LayoutParams(-1, -1));
            ImageLoader.load(model.bannerUrl, banner, theme);
        } else {
            ImageView icon = HarpyIcons.create(activity, HarpyIcons.Icon.PERSON_2, dp(26),
                    theme.accent);
            bannerWrap.addView(icon, new FrameLayout.LayoutParams(dp(26), dp(26), Gravity.CENTER));
        }
        card.addView(bannerWrap, new LinearLayout.LayoutParams(-1, dp(76)));

        LinearLayout info = new LinearLayout(activity);
        info.setOrientation(LinearLayout.VERTICAL);
        info.setPadding(dp(14), dp(12), dp(14), dp(14));

        LinearLayout titleRow = new LinearLayout(activity);
        titleRow.setOrientation(LinearLayout.HORIZONTAL);
        titleRow.setGravity(Gravity.CENTER_VERTICAL);

        TextView name = new TextView(activity);
        name.setText(model.name != null ? model.name : "");
        name.setTextSize(16 + theme.fontDelta);
        name.setTypeface(Fonts.comfortaa(activity, true));
        name.setTextColor(theme.text);
        name.setSingleLine(true);
        name.setEllipsize(TextUtils.TruncateAt.END);
        titleRow.addView(name, new LinearLayout.LayoutParams(0, -2, 1f));

        String roleLabel = resolveRoleLabel(model.role);
        if (!roleLabel.isEmpty()) {
            TextView badge = buildRoleBadge(roleLabel, model.isModeratorOrAdmin());
            LinearLayout.LayoutParams bp = new LinearLayout.LayoutParams(-2, -2);
            bp.leftMargin = dp(8);
            titleRow.addView(badge, bp);
        }
        info.addView(titleRow, new LinearLayout.LayoutParams(-1, -2));

        TextView members = new TextView(activity);
        members.setText(HarpyI18n.tf("communities.members_count", "%s members",
                formatCount(model.memberCount)));
        members.setTextSize(13);
        members.setTypeface(Fonts.openSans(activity, false));
        members.setTextColor(theme.accent);
        members.setSingleLine(true);
        LinearLayout.LayoutParams mp = new LinearLayout.LayoutParams(-1, -2);
        mp.topMargin = dp(4);
        info.addView(members, mp);

        if (model.description != null && !model.description.trim().isEmpty()) {
            TextView desc = new TextView(activity);
            desc.setText(model.description.trim());
            desc.setTextSize(13 + theme.fontDelta);
            desc.setTypeface(Fonts.openSans(activity, false));
            desc.setTextColor(theme.subtext);
            desc.setMaxLines(2);
            desc.setEllipsize(TextUtils.TruncateAt.END);
            LinearLayout.LayoutParams dpLp = new LinearLayout.LayoutParams(-1, -2);
            dpLp.topMargin = dp(6);
            info.addView(desc, dpLp);
        }

        card.addView(info, new LinearLayout.LayoutParams(-1, -2));
        card.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (host != null) host.openCommunity(model);
            }
        });
        return card;
    }

    private TextView buildRoleBadge(String label, boolean elevated) {
        TextView badge = new TextView(activity);
        badge.setText(label);
        badge.setTextSize(11);
        badge.setTypeface(Fonts.comfortaa(activity, true));
        badge.setSingleLine(true);
        badge.setPadding(dp(8), dp(2), dp(8), dp(2));
        GradientDrawable bg = new GradientDrawable();
        bg.setCornerRadius(dp(10));
        if (elevated) {
            bg.setColor(HarpyTheme.withAlpha(theme.primary, 0x2B));
            badge.setTextColor(theme.primary);
        } else {
            bg.setColor(HarpyTheme.withAlpha(theme.accent, 0x22));
            badge.setTextColor(theme.accent);
        }
        badge.setBackground(bg);
        return badge;
    }

    private GradientDrawable bannerFallbackDrawable() {
        return new GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                new int[]{
                        HarpyTheme.withAlpha(theme.primary, 0x33),
                        HarpyTheme.withAlpha(theme.secondary, 0x22)
                });
    }

    // ---- TweetCardView.Listener ----

    @Override
    public void onOpenTweet(TweetModel model) {
        if (host != null) host.openTweetDetail(model);
    }

    @Override
    public void onOpenAuthor(TweetModel model) {
        if (model != null && model.authorHandle != null && !model.authorHandle.isEmpty()
                && activity instanceof HarpyActivity) {
            ((HarpyActivity) activity).openMiniProfile(
                    model.authorHandle, model.authorName, model.avatarUrl, model.authorId);
            return;
        }
        if (host != null) host.openAuthor(model);
    }

    @Override
    public void onMediaClick(TweetModel model, int index) {
        if (host != null) host.openMedia(model, index);
    }

    @Override
    public void onMediaLongClick(TweetModel model, int index) {
        if (host != null) host.openMediaActions(model, index);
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
                if (destroyed) return;
                activity.runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        if (!destroyed && adapter != null) adapter.notifyDataSetChanged();
                    }
                });
            }
        });
        if (adapter != null) adapter.notifyDataSetChanged();
    }

    @Override
    public void onReply(TweetModel model) {
        if (host != null) host.openReply(model);
    }

    @Override
    public void onMore(TweetModel model) {
        if (host != null) host.openTweetActions(model);
    }

    @Override
    public void onRetweetMenu(TweetModel model, View anchor) {
        if (host != null) host.openRetweetPopup(model, anchor);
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
        Translator.fetch(model.tweetId, model.text,
                new BackendTypes.Callback<BackendTypes.TranslationResult>() {
                    @Override
                    public void onSuccess(final BackendTypes.TranslationResult result) {
                        if (destroyed) return;
                        activity.runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                if (destroyed) return;
                                if (result != null && result.handledExternally) return;
                                if (result != null && !result.text.isEmpty()) {
                                    model.translatedText = result.text;
                                    model.translatedFromLang = result.sourceLanguage;
                                    if (adapter != null) adapter.notifyDataSetChanged();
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

    // ---- Helpers ----

    private static void appendUniqueTweets(List<TweetModel> target, List<TweetModel> incoming) {
        if (incoming == null) return;
        for (int i = 0; i < incoming.size(); i++) {
            TweetModel item = incoming.get(i);
            if (item == null) continue;
            boolean exists = false;
            for (int j = 0; j < target.size(); j++) {
                TweetModel existing = target.get(j);
                if (existing != null && item.tweetId > 0 && existing.tweetId == item.tweetId) {
                    exists = true;
                    break;
                }
            }
            if (!exists) target.add(item);
        }
    }

    private static void appendUniqueCommunities(List<CommunityModel> target,
                                                List<CommunityModel> incoming) {
        if (incoming == null) return;
        for (int i = 0; i < incoming.size(); i++) {
            CommunityModel item = incoming.get(i);
            if (item == null || item.id == null || item.id.isEmpty()) continue;
            boolean exists = false;
            for (int j = 0; j < target.size(); j++) {
                CommunityModel existing = target.get(j);
                if (existing != null && item.id.equals(existing.id)) {
                    exists = true;
                    break;
                }
            }
            if (!exists) target.add(item);
        }
    }

    private static String resolveRoleLabel(String role) {
        if (role == null || role.isEmpty() || "NonMember".equalsIgnoreCase(role)) return "";
        if ("Admin".equalsIgnoreCase(role)) {
            return HarpyI18n.t("communities.role_admin", "admin");
        }
        if ("Moderator".equalsIgnoreCase(role)) {
            return HarpyI18n.t("communities.role_moderator", "mod");
        }
        if ("Member".equalsIgnoreCase(role)) {
            return HarpyI18n.t("communities.role_member", "member");
        }
        return role.toLowerCase(Locale.US);
    }

    private static String formatCount(long count) {
        long safe = Math.max(0L, count);
        if (safe < 1000L) return String.valueOf(safe);
        if (safe < 1_000_000L) {
            double k = safe / 1000.0;
            String s = String.format(Locale.US, k >= 100.0 ? "%.0f" : "%.1f", Double.valueOf(k));
            if (s.endsWith(".0")) s = s.substring(0, s.length() - 2);
            return s + "K";
        }
        double m = safe / 1_000_000.0;
        String s = String.format(Locale.US, m >= 100.0 ? "%.0f" : "%.1f", Double.valueOf(m));
        if (s.endsWith(".0")) s = s.substring(0, s.length() - 2);
        return s + "M";
    }

    private static String errorText(BackendTypes.Error err) {
        if (err != null && err.message != null && !err.message.trim().isEmpty()) {
            return err.message.trim();
        }
        return HarpyI18n.t("common.load_failed", "something went wrong");
    }

    private int dp(float value) {
        return HarpySpacing.dp(activity, value);
    }
}
