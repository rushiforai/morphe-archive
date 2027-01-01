package app.ra1nify.f4t.extension.twitter;

import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.graphics.Color;
import android.graphics.Outline;
import android.graphics.drawable.GradientDrawable;
import android.text.TextUtils;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewOutlineProvider;
import android.view.ViewTreeObserver;
import android.widget.AbsListView;
import android.widget.BaseAdapter;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.ScrollView;
import android.widget.TextView;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import app.ra1nify.f4t.extension.twitter.backend.BackendServices;
import app.ra1nify.f4t.extension.twitter.backend.BackendTypes;
import app.ra1nify.f4t.extension.twitter.backend.HarpyBackend;

/** Community detail page with header, home, media, and about tabs. */
final class CommunityDetailPage implements HarpyPage, TweetCardView.Listener {

    private static final String TAG = "F4THarpy";
    private static final String COMMUNITY_URL_PREFIX = "https://x.com/i/communities/";
    private static final int TAB_HOME = 0;
    private static final int TAB_MEDIA = 1;
    private static final int TAB_ABOUT = 2;
    private static final int SKELETON_COUNT = 5;

    interface Host {
        void onCommunityDetailBack();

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

        void openCommunitySearchIn(CommunityModel community);

        void openCommunityCompose(CommunityModel community);
    }

    private static final class MediaCell {
        final TweetModel tweet;
        final int mediaIndex;
        final String previewUrl;
        final MediaResolver.Kind kind;

        MediaCell(TweetModel tweet, int mediaIndex, String previewUrl, MediaResolver.Kind kind) {
            this.tweet = tweet;
            this.mediaIndex = mediaIndex;
            this.previewUrl = previewUrl;
            this.kind = kind;
        }
    }

    private final Activity activity;
    private final Host host;
    private HarpyTheme theme;
    private final int topInsetPx;
    private final String communityId;
    private CommunityModel community;

    private boolean destroyed;
    private boolean membershipInFlight;
    private int detailGeneration;
    private int homeGeneration;
    private int mediaGeneration;
    private int selectedTab = TAB_HOME;

    // Home timeline state.
    private BackendServices.CommunityRankingMode rankingMode =
            BackendServices.CommunityRankingMode.RELEVANCE;
    private BackendServices.CommunityTimeFilter timeFilter =
            BackendServices.CommunityTimeFilter.ALL;
    private final List<TweetModel> homeTweets = new ArrayList<>();
    private final Set<Long> homeTweetIds = new HashSet<>();
    private String homeNextCursor = "";
    private boolean homeRequested;
    private boolean homeLoading;
    private boolean homeRefreshing;
    private boolean homeLoadingMore;
    private boolean homeLoadError;
    private String homeErrorMessage = "";
    private String homeErrorDetail = "";

    // Media grid state.
    private final List<MediaCell> mediaCells = new ArrayList<>();
    private final Set<String> mediaSeenKeys = new HashSet<>();
    private String mediaNextCursor = "";
    private boolean mediaRequested;
    private boolean mediaLoading;
    private boolean mediaRefreshing;
    private boolean mediaLoadingMore;
    private boolean mediaLoadError;
    private String mediaErrorMessage = "";
    private String mediaErrorDetail = "";

    // Root & collapsible header views.
    private FrameLayout rootView;
    private LinearLayout headerOverlay;
    private FrameLayout bannerContainer;
    private ImageView bannerImage;
    private LinearLayout headerCard;
    private TextView nameView;
    private TextView rolePill;
    private TextView joinButton;
    private ImageView memberIcon;
    private TextView memberCountView;
    private ImageView modIcon;
    private TextView modCountView;
    private TextView descPreviewView;

    // Pinned app bar views.
    private View pinnedBackdrop;
    private FrameLayout appBarLayer;
    private FrameLayout backBtn;
    private ImageView backIcon;
    private TextView pinnedTitleView;
    private FrameLayout searchBtn;
    private ImageView searchIcon;
    private FrameLayout composeBtn;
    private ImageView composeIcon;
    private FrameLayout moreBtn;
    private ImageView moreIcon;

    // Capsule tab strip.
    private LinearLayout tabsBar;
    private final LinearLayout[] tabCells = new LinearLayout[3];
    private final ImageView[] tabIcons = new ImageView[3];
    private final TextView[] tabLabels = new TextView[3];

    // Layout metrics for collapsing header.
    private int pinnedTopHeight;
    private int tabsHeight;
    private int headerContentHeight;
    private int totalHeaderHeight;
    private int collapseRange;
    private int currentCollapseOffset;

    // Tab pages.
    private HarpyPullToRefreshLayout homePull;
    private ListView homeListView;
    private View homeSpacer;
    private LinearLayout filterStrip;
    private LinearLayout sortPill;
    private ImageView sortIcon;
    private TextView sortLabel;
    private ImageView sortChevron;
    private LinearLayout timePill;
    private ImageView timeIcon;
    private TextView timeLabel;
    private ImageView timeChevron;
    private FrameLayout homeFooterContainer;
    private HomeTweetAdapter homeAdapter;

    private HarpyPullToRefreshLayout mediaPull;
    private ListView mediaListView;
    private View mediaSpacer;
    private FrameLayout mediaFooterContainer;
    private MediaGridAdapter mediaAdapter;

    private HarpyPullToRefreshLayout aboutPull;
    private ScrollView aboutScroll;
    private View aboutSpacer;
    private LinearLayout aboutContent;

    private final ViewTreeObserver.OnGlobalLayoutListener headerLayoutListener =
            new ViewTreeObserver.OnGlobalLayoutListener() {
                @Override
                public void onGlobalLayout() {
                    if (destroyed || headerOverlay == null) return;
                    int measured = headerOverlay.getHeight();
                    if (measured > 0 && measured != headerContentHeight) {
                        headerContentHeight = measured;
                        totalHeaderHeight = headerContentHeight + tabsHeight;
                        collapseRange = Math.max(0, headerContentHeight - pinnedTopHeight);
                        applySpacerHeights();
                        if (currentCollapseOffset > collapseRange) {
                            setCollapseOffset(collapseRange);
                        } else {
                            setCollapseOffset(currentCollapseOffset);
                        }
                    }
                }
            };

    CommunityDetailPage(Activity activity, Host host, HarpyTheme theme, int topInsetPx,
                        String communityId, CommunityModel seed) {
        this.activity = activity;
        this.host = host;
        this.theme = theme != null ? theme : HarpyTheme.predefined(0);
        this.topInsetPx = Math.max(0, topInsetPx);
        String trimmedId = communityId != null ? communityId.trim() : "";
        if (trimmedId.isEmpty() && seed != null && seed.id != null) {
            trimmedId = seed.id.trim();
        }
        this.communityId = trimmedId;
        this.community = seed != null ? seed : new CommunityModel();
        if (this.community.id == null || this.community.id.isEmpty()) {
            this.community.id = this.communityId;
        }
    }

    @Override
    public View onCreateView() {
        if (rootView != null) return rootView;

        pinnedTopHeight = topInsetPx + dp(56);
        tabsHeight = dp(50);

        rootView = new FrameLayout(activity);
        paintRootBackground();

        // Tab content views sit underneath the collapsible header and pinned bar.
        buildHomeTab();
        buildMediaTab();
        buildAboutTab();

        rootView.addView(homePull, new FrameLayout.LayoutParams(-1, -1));
        rootView.addView(mediaPull, new FrameLayout.LayoutParams(-1, -1));
        rootView.addView(aboutPull, new FrameLayout.LayoutParams(-1, -1));

        // Collapsible banner + header card.
        buildHeaderOverlay();
        rootView.addView(headerOverlay, new FrameLayout.LayoutParams(-1, -2));

        // Pinned backdrop behind app bar and tabs.
        pinnedBackdrop = new View(activity);
        pinnedBackdrop.setAlpha(0f);
        rootView.addView(pinnedBackdrop,
                new FrameLayout.LayoutParams(-1, pinnedTopHeight + tabsHeight));

        buildAppBar();
        rootView.addView(appBarLayer, new FrameLayout.LayoutParams(-1, pinnedTopHeight));

        // Transparent capsule tab strip floats below the header card and pins under appBarLayer.
        buildTabsBar();
        rootView.addView(tabsBar, new FrameLayout.LayoutParams(-1, tabsHeight));

        headerOverlay.getViewTreeObserver().addOnGlobalLayoutListener(headerLayoutListener);

        // Initial visual height before layout.
        headerContentHeight = topInsetPx + dp(242);
        totalHeaderHeight = headerContentHeight + tabsHeight;
        collapseRange = Math.max(0, headerContentHeight - pinnedTopHeight);
        applySpacerHeights();
        setCollapseOffset(0);

        paintAppBarAndBackdrop();
        bindHeader();
        bindFilterStrip();
        rebuildAboutContent();
        selectTab(TAB_HOME);
        updateHomeFooter();
        updateMediaFooter();

        return rootView;
    }

    @Override
    public void onShow() {
        if (destroyed) return;
        fetchCommunityMetadata(false);
        if (!homeRequested) {
            loadHomeTimeline(false, false);
        }
    }

    @Override
    public void onHide() {
        HarpyMenu.dismissActive();
    }

    @Override
    public boolean onBackPressed() {
        if (HarpyMenu.dismissActive()) return true;
        if (host != null) host.onCommunityDetailBack();
        return true;
    }

    @Override
    public void onThemeChanged(HarpyTheme newTheme) {
        if (newTheme == null || destroyed) return;
        theme = newTheme;
        if (rootView == null) return;
        paintRootBackground();
        paintBanner();
        paintHeaderCard();
        paintAppBarAndBackdrop();
        paintTabs();
        bindHeader();
        bindFilterStrip();
        if (homePull != null) homePull.setTheme(theme);
        if (mediaPull != null) mediaPull.setTheme(theme);
        if (aboutPull != null) aboutPull.setTheme(theme);
        if (homeAdapter != null) homeAdapter.notifyDataSetChanged();
        if (mediaAdapter != null) mediaAdapter.notifyDataSetChanged();
        updateHomeFooter();
        updateMediaFooter();
        rebuildAboutContent();
    }

    @Override
    public void onDestroy() {
        destroyed = true;
        HarpyMenu.dismissActive();
        if (headerOverlay != null) {
            try {
                headerOverlay.getViewTreeObserver()
                        .removeOnGlobalLayoutListener(headerLayoutListener);
            } catch (Throwable ignored) {
            }
        }
    }

    // ---- Header & App Bar ----

    private void buildHeaderOverlay() {
        headerOverlay = new LinearLayout(activity);
        headerOverlay.setOrientation(LinearLayout.VERTICAL);

        FrameLayout bannerOverlap = new FrameLayout(activity);

        bannerContainer = new FrameLayout(activity);
        bannerImage = new ImageView(activity);
        bannerImage.setScaleType(ImageView.ScaleType.CENTER_CROP);
        bannerContainer.addView(bannerImage, new FrameLayout.LayoutParams(-1, -1));
        View bannerScrim = new View(activity);
        GradientDrawable scrim = new GradientDrawable(
                GradientDrawable.Orientation.TOP_BOTTOM,
                new int[]{0x55000000, 0x00000000, 0x33000000});
        bannerScrim.setBackground(scrim);
        bannerContainer.addView(bannerScrim, new FrameLayout.LayoutParams(-1, -1));
        paintBanner();

        int bannerHeight = topInsetPx + dp(132);
        bannerOverlap.addView(bannerContainer, new FrameLayout.LayoutParams(-1, bannerHeight));

        headerCard = new LinearLayout(activity);
        headerCard.setOrientation(LinearLayout.VERTICAL);
        headerCard.setPadding(dp(16), dp(14), dp(16), dp(14));
        paintHeaderCard();

        // Top row: name + role pill on left, join/joined pill on right.
        LinearLayout topRow = new LinearLayout(activity);
        topRow.setOrientation(LinearLayout.HORIZONTAL);
        topRow.setGravity(Gravity.TOP);

        LinearLayout nameCol = new LinearLayout(activity);
        nameCol.setOrientation(LinearLayout.VERTICAL);

        nameView = new TextView(activity);
        nameView.setTextSize(19 + theme.fontDelta);
        nameView.setTypeface(Fonts.comfortaa(activity, true));
        nameView.setMaxLines(2);
        nameView.setEllipsize(TextUtils.TruncateAt.END);
        nameCol.addView(nameView, new LinearLayout.LayoutParams(-1, -2));

        rolePill = new TextView(activity);
        rolePill.setTextSize(11);
        rolePill.setTypeface(Fonts.comfortaa(activity, true));
        rolePill.setPadding(dp(8), dp(2), dp(8), dp(2));
        LinearLayout.LayoutParams roleLp = new LinearLayout.LayoutParams(-2, -2);
        roleLp.topMargin = dp(4);
        nameCol.addView(rolePill, roleLp);

        topRow.addView(nameCol, new LinearLayout.LayoutParams(0, -2, 1f));

        joinButton = new TextView(activity);
        joinButton.setTextSize(13);
        joinButton.setTypeface(Fonts.comfortaa(activity, true));
        joinButton.setGravity(Gravity.CENTER);
        joinButton.setMinimumHeight(dp(34));
        joinButton.setPadding(dp(16), dp(6), dp(16), dp(6));
        joinButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (community != null && community.isMember()) {
                    confirmLeaveCommunity();
                } else {
                    performJoinCommunity();
                }
            }
        });
        LinearLayout.LayoutParams joinLp = new LinearLayout.LayoutParams(-2, -2);
        joinLp.leftMargin = dp(12);
        topRow.addView(joinButton, joinLp);

        headerCard.addView(topRow, new LinearLayout.LayoutParams(-1, -2));

        // Stats row: members + moderators.
        LinearLayout statsRow = new LinearLayout(activity);
        statsRow.setOrientation(LinearLayout.HORIZONTAL);
        statsRow.setGravity(Gravity.CENTER_VERTICAL);

        memberIcon = HarpyIcons.create(activity, HarpyIcons.Icon.PERSON_2, dp(14), theme.subtext);
        statsRow.addView(memberIcon, new LinearLayout.LayoutParams(dp(14), dp(14)));

        memberCountView = new TextView(activity);
        memberCountView.setTextSize(12.5f);
        memberCountView.setTypeface(Fonts.openSans(activity, false));
        memberCountView.setSingleLine(true);
        LinearLayout.LayoutParams mCountLp = new LinearLayout.LayoutParams(-2, -2);
        mCountLp.leftMargin = dp(5);
        statsRow.addView(memberCountView, mCountLp);

        modIcon = HarpyIcons.create(activity, HarpyIcons.Icon.SHIELD, dp(14), theme.subtext);
        LinearLayout.LayoutParams modIconLp = new LinearLayout.LayoutParams(dp(14), dp(14));
        modIconLp.leftMargin = dp(14);
        statsRow.addView(modIcon, modIconLp);

        modCountView = new TextView(activity);
        modCountView.setTextSize(12.5f);
        modCountView.setTypeface(Fonts.openSans(activity, false));
        modCountView.setSingleLine(true);
        LinearLayout.LayoutParams modCountLp = new LinearLayout.LayoutParams(-2, -2);
        modCountLp.leftMargin = dp(5);
        statsRow.addView(modCountView, modCountLp);

        LinearLayout.LayoutParams statsLp = new LinearLayout.LayoutParams(-1, -2);
        statsLp.topMargin = dp(8);
        headerCard.addView(statsRow, statsLp);

        // Description preview (tap switches to About tab).
        descPreviewView = new TextView(activity);
        descPreviewView.setTextSize(13.5f + theme.fontDelta);
        descPreviewView.setTypeface(Fonts.openSans(activity, false));
        descPreviewView.setLineSpacing(0f, 1.18f);
        descPreviewView.setMaxLines(2);
        descPreviewView.setEllipsize(TextUtils.TruncateAt.END);
        descPreviewView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                selectTab(TAB_ABOUT);
            }
        });
        LinearLayout.LayoutParams descLp = new LinearLayout.LayoutParams(-1, -2);
        descLp.topMargin = dp(8);
        headerCard.addView(descPreviewView, descLp);

        FrameLayout.LayoutParams cardLp = new FrameLayout.LayoutParams(-1, -2);
        cardLp.topMargin = topInsetPx + dp(108);
        cardLp.leftMargin = dp(12);
        cardLp.rightMargin = dp(12);
        bannerOverlap.addView(headerCard, cardLp);

        headerOverlay.addView(bannerOverlap, new LinearLayout.LayoutParams(-1, -2));
    }

    private void buildTabsBar() {
        // Capsule tab strip.
        tabsBar = new LinearLayout(activity);
        tabsBar.setOrientation(LinearLayout.HORIZONTAL);
        tabsBar.setGravity(Gravity.CENTER_VERTICAL);
        tabsBar.setPadding(dp(12), dp(8), dp(12), dp(8));
        tabsBar.setBackgroundColor(Color.TRANSPARENT);

        String[] labels = new String[]{
                HarpyI18n.t("communities.detail_home", "home"),
                HarpyI18n.t("communities.detail_media", "media"),
                HarpyI18n.t("communities.detail_about", "about")
        };
        HarpyIcons.Icon[] icons = new HarpyIcons.Icon[]{
                HarpyIcons.Icon.HOME,
                HarpyIcons.Icon.PHOTO,
                HarpyIcons.Icon.INFO
        };
        for (int i = 0; i < 3; i++) {
            final int tabIndex = i;
            LinearLayout cell = new LinearLayout(activity);
            cell.setOrientation(LinearLayout.HORIZONTAL);
            cell.setGravity(Gravity.CENTER);
            cell.setPadding(dp(10), 0, dp(10), 0);

            ImageView icon = HarpyIcons.create(activity, icons[i], dp(15), theme.text);
            HarpyA11y.decorative(icon);
            cell.addView(icon, new LinearLayout.LayoutParams(dp(15), dp(15)));

            TextView label = new TextView(activity);
            label.setText(labels[i]);
            label.setTextSize(13.5f);
            label.setGravity(Gravity.CENTER);
            label.setSingleLine(true);
            label.setEllipsize(TextUtils.TruncateAt.END);
            LinearLayout.LayoutParams labelLp = new LinearLayout.LayoutParams(-2, -2);
            labelLp.leftMargin = dp(6);
            cell.addView(label, labelLp);

            cell.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    selectTab(tabIndex);
                }
            });
            LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(0, dp(34), 1f);
            if (i > 0) tlp.leftMargin = dp(8);
            tabsBar.addView(cell, tlp);
            tabCells[i] = cell;
            tabIcons[i] = icon;
            tabLabels[i] = label;
        }
        paintTabs();
    }

    private void buildAppBar() {
        appBarLayer = new FrameLayout(activity);
        appBarLayer.setPadding(dp(12), topInsetPx + dp(8), dp(12), dp(8));

        backBtn = createBarIconButton(HarpyIcons.Icon.BACK_CHEVRON,
                HarpyI18n.t("common.back", "back"), new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        if (host != null) host.onCommunityDetailBack();
                    }
                });
        backIcon = (ImageView) backBtn.getChildAt(0);
        FrameLayout.LayoutParams backLp = new FrameLayout.LayoutParams(dp(40), dp(40),
                Gravity.START | Gravity.CENTER_VERTICAL);
        appBarLayer.addView(backBtn, backLp);

        pinnedTitleView = new TextView(activity);
        pinnedTitleView.setTextSize(16);
        pinnedTitleView.setTypeface(Fonts.comfortaa(activity, true));
        pinnedTitleView.setSingleLine(true);
        pinnedTitleView.setEllipsize(TextUtils.TruncateAt.END);
        pinnedTitleView.setAlpha(0f);
        FrameLayout.LayoutParams titleLp = new FrameLayout.LayoutParams(-1, -2,
                Gravity.CENTER_VERTICAL);
        titleLp.leftMargin = dp(52);
        titleLp.rightMargin = dp(144);
        appBarLayer.addView(pinnedTitleView, titleLp);

        LinearLayout rightGroup = new LinearLayout(activity);
        rightGroup.setOrientation(LinearLayout.HORIZONTAL);
        rightGroup.setGravity(Gravity.CENTER_VERTICAL);

        searchBtn = createBarIconButton(HarpyIcons.Icon.SEARCH,
                HarpyI18n.t("communities.search_in", "search community"),
                new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        if (host != null) host.openCommunitySearchIn(community);
                    }
                });
        searchIcon = (ImageView) searchBtn.getChildAt(0);
        rightGroup.addView(searchBtn, new LinearLayout.LayoutParams(dp(40), dp(40)));

        composeBtn = createBarIconButton(HarpyIcons.Icon.FEATHER,
                HarpyI18n.t("communities.new_post", "new post"),
                new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        if (host != null) host.openCommunityCompose(community);
                    }
                });
        composeIcon = (ImageView) composeBtn.getChildAt(0);
        LinearLayout.LayoutParams composeLp = new LinearLayout.LayoutParams(dp(40), dp(40));
        composeLp.leftMargin = dp(6);
        rightGroup.addView(composeBtn, composeLp);

        moreBtn = createBarIconButton(HarpyIcons.Icon.ELLIPSIS_VERTICAL,
                HarpyI18n.t("action.more", "more actions"),
                new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        showMoreMenu(v);
                    }
                });
        moreIcon = (ImageView) moreBtn.getChildAt(0);
        LinearLayout.LayoutParams moreLp = new LinearLayout.LayoutParams(dp(40), dp(40));
        moreLp.leftMargin = dp(6);
        rightGroup.addView(moreBtn, moreLp);

        FrameLayout.LayoutParams rightLp = new FrameLayout.LayoutParams(-2, -2,
                Gravity.END | Gravity.CENTER_VERTICAL);
        appBarLayer.addView(rightGroup, rightLp);
    }

    private FrameLayout createBarIconButton(HarpyIcons.Icon icon, String contentDesc,
                                            View.OnClickListener onClick) {
        FrameLayout btn = new FrameLayout(activity);
        ImageView iv = HarpyIcons.create(activity, icon, dp(20), theme.text);
        btn.addView(iv, new FrameLayout.LayoutParams(dp(20), dp(20), Gravity.CENTER));
        btn.setOnClickListener(onClick);
        HarpyA11y.button(btn, contentDesc);
        return btn;
    }

    private void showMoreMenu(View anchor) {
        final String url = communityUrl();
        List<HarpyMenu.Item> items = new ArrayList<>();
        items.add(new HarpyMenu.Item(HarpyIcons.Icon.COPY,
                HarpyI18n.t("communities.copy_link", "copy link"),
                false, false, new Runnable() {
                    @Override
                    public void run() {
                        copyToClipboard("community_url", url);
                        HarpyToast.show(activity, theme,
                                HarpyI18n.t("common.link_copied", "link copied"), false);
                    }
                }));
        if (community != null && community.isMember()) {
            items.add(new HarpyMenu.Item(HarpyIcons.Icon.LOGOUT,
                    HarpyI18n.t("communities.leave", "leave community"),
                    false, true, new Runnable() {
                        @Override
                        public void run() {
                            confirmLeaveCommunity();
                        }
                    }));
        }
        HarpyMenu.show(anchor, theme, items);
    }

    private void bindHeader() {
        if (nameView == null || community == null) return;
        String displayName = !safe(community.name).isEmpty()
                ? community.name
                : HarpyI18n.t("communities.title", "community");
        nameView.setText(displayName);
        nameView.setTextColor(theme.text);
        nameView.setTextSize(19 + theme.fontDelta);
        if (pinnedTitleView != null) {
            pinnedTitleView.setText(displayName);
            pinnedTitleView.setTextColor(theme.text);
        }

        // Banner image.
        String bannerUrl = safe(community.bannerUrl);
        if (!bannerUrl.isEmpty()) {
            bannerImage.setVisibility(View.VISIBLE);
            ImageLoader.load(bannerUrl, bannerImage, theme);
        } else {
            bannerImage.setVisibility(View.GONE);
        }

        // Role pill.
        boolean isMember = community.isMember();
        if (isMember && !safe(community.role).isEmpty()) {
            rolePill.setVisibility(View.VISIBLE);
            rolePill.setText(localizedRole(community.role));
            boolean isMod = community.isModeratorOrAdmin();
            int pillColor = isMod ? theme.accent : theme.secondary;
            GradientDrawable rbg = new GradientDrawable();
            rbg.setColor(HarpyTheme.withAlpha(pillColor, 0x26));
            rbg.setCornerRadius(dp(999));
            rbg.setStroke(Math.max(1, dp(1)), HarpyTheme.withAlpha(pillColor, 0x66));
            rolePill.setBackground(rbg);
            rolePill.setTextColor(isMod ? theme.accent : theme.text);
        } else {
            rolePill.setVisibility(View.GONE);
        }

        // Join / Joined pill.
        if (isMember) {
            joinButton.setText(membershipInFlight
                    ? HarpyI18n.t("common.loading", "loading...")
                    : HarpyI18n.t("communities.joined", "joined"));
            joinButton.setTextColor(theme.text);
            joinButton.setBackground(HarpyButtons.rippleSurface(
                    activity, theme, Color.TRANSPARENT,
                    HarpyTheme.withAlpha(theme.divider, 0x99), Math.max(1, dp(1)), 999,
                    HarpyTheme.withAlpha(theme.secondary, 0x1A)));
        } else {
            joinButton.setText(membershipInFlight
                    ? HarpyI18n.t("common.loading", "loading...")
                    : HarpyI18n.t("communities.join", "join"));
            joinButton.setTextColor(theme.onPrimary);
            joinButton.setBackground(HarpyButtons.rippleSurface(
                    activity, theme, theme.primary, 0, 0, 999,
                    HarpyTheme.withAlpha(theme.onPrimary, 0x3D)));
        }
        HarpyButtons.setEnabled(joinButton, !membershipInFlight);

        // Compose button for members.
        if (composeBtn != null) {
            composeBtn.setVisibility(isMember ? View.VISIBLE : View.GONE);
        }

        // Member & moderator counts.
        HarpyIcons.setColor(memberIcon, theme.subtext);
        memberCountView.setTextColor(theme.subtext);
        memberCountView.setText(HarpyI18n.tf("communities.members_count", "%s members",
                compactCount(Math.max(0L, community.memberCount))));

        HarpyIcons.setColor(modIcon, theme.subtext);
        modCountView.setTextColor(theme.subtext);
        modCountView.setText(HarpyI18n.tf("communities.mods_count", "%s mods",
                compactCount(Math.max(0L, community.moderatorCount))));

        // Description preview.
        String desc = safe(community.description);
        if (!desc.isEmpty()) {
            descPreviewView.setVisibility(View.VISIBLE);
            descPreviewView.setText(desc);
            descPreviewView.setTextColor(HarpyTheme.withAlpha(theme.text, 0xCC));
            descPreviewView.setTextSize(13.5f + theme.fontDelta);
        } else {
            descPreviewView.setVisibility(View.GONE);
        }
    }

    // ---- Tabs ----

    private void buildHomeTab() {
        homePull = new HarpyPullToRefreshLayout(activity, theme);
        homePull.setTopOffsetPx(pinnedTopHeight);

        homeListView = new ListView(activity);
        homeListView.setDivider(null);
        homeListView.setDividerHeight(0);
        homeListView.setSelector(android.R.color.transparent);
        homeListView.setClipToPadding(false);
        homeListView.setPadding(0, 0, 0, dp(24));

        homeSpacer = new View(activity);
        homeSpacer.setLayoutParams(new AbsListView.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(292)));
        homeListView.addHeaderView(homeSpacer, null, false);

        filterStrip = buildFilterStrip();
        filterStrip.setLayoutParams(new AbsListView.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        homeListView.addHeaderView(filterStrip, null, false);

        homeFooterContainer = new FrameLayout(activity);
        homeFooterContainer.setLayoutParams(new AbsListView.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        homeListView.addFooterView(homeFooterContainer, null, false);

        homeAdapter = new HomeTweetAdapter();
        homeListView.setAdapter(homeAdapter);
        homeListView.setOnScrollListener(new AbsListView.OnScrollListener() {
            @Override
            public void onScrollStateChanged(AbsListView view, int scrollState) {
                InlineMediaPlayer.onScrollStateChanged(scrollState);
            }

            @Override
            public void onScroll(AbsListView view, int firstVisibleItem,
                                 int visibleItemCount, int totalItemCount) {
                if (selectedTab == TAB_HOME) {
                    syncCollapseFromList(view);
                }
                if (totalItemCount > 3
                        && firstVisibleItem + visibleItemCount >= totalItemCount - 3
                        && !homeLoading && !homeLoadingMore && !homeRefreshing
                        && !homeNextCursor.isEmpty()) {
                    loadHomeTimeline(false, true);
                }
            }
        });

        homePull.addView(homeListView, new FrameLayout.LayoutParams(-1, -1));
        homePull.setScrollTarget(homeListView);
        homePull.setOnRefreshListener(new HarpyPullToRefreshLayout.OnRefreshListener() {
            @Override
            public void onRefresh() {
                fetchCommunityMetadata(false);
                loadHomeTimeline(true, false);
            }
        });
    }

    private LinearLayout buildFilterStrip() {
        LinearLayout strip = new LinearLayout(activity);
        strip.setOrientation(LinearLayout.HORIZONTAL);
        strip.setGravity(Gravity.CENTER_VERTICAL);
        strip.setPadding(dp(12), dp(8), dp(12), dp(8));

        sortPill = new LinearLayout(activity);
        sortPill.setOrientation(LinearLayout.HORIZONTAL);
        sortPill.setGravity(Gravity.CENTER_VERTICAL);
        sortPill.setPadding(dp(12), dp(7), dp(10), dp(7));
        sortIcon = HarpyIcons.create(activity, HarpyIcons.Icon.SLIDERS, dp(14), theme.accent);
        sortPill.addView(sortIcon, new LinearLayout.LayoutParams(dp(14), dp(14)));
        sortLabel = new TextView(activity);
        sortLabel.setTextSize(12.5f);
        sortLabel.setTypeface(Fonts.comfortaa(activity, true));
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(-2, -2);
        slp.leftMargin = dp(6);
        slp.rightMargin = dp(4);
        sortPill.addView(sortLabel, slp);
        sortChevron = HarpyIcons.create(activity, HarpyIcons.Icon.CHEVRON_DOWN, dp(14), theme.subtext);
        sortPill.addView(sortChevron, new LinearLayout.LayoutParams(dp(14), dp(14)));
        sortPill.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showRankingMenu(v);
            }
        });
        strip.addView(sortPill, new LinearLayout.LayoutParams(-2, -2));

        timePill = new LinearLayout(activity);
        timePill.setOrientation(LinearLayout.HORIZONTAL);
        timePill.setGravity(Gravity.CENTER_VERTICAL);
        timePill.setPadding(dp(12), dp(7), dp(10), dp(7));
        timeIcon = HarpyIcons.create(activity, HarpyIcons.Icon.CLOCK, dp(14), theme.subtext);
        timePill.addView(timeIcon, new LinearLayout.LayoutParams(dp(14), dp(14)));
        timeLabel = new TextView(activity);
        timeLabel.setTextSize(12.5f);
        timeLabel.setTypeface(Fonts.comfortaa(activity, true));
        LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(-2, -2);
        tlp.leftMargin = dp(6);
        tlp.rightMargin = dp(4);
        timePill.addView(timeLabel, tlp);
        timeChevron = HarpyIcons.create(activity, HarpyIcons.Icon.CHEVRON_DOWN, dp(14), theme.subtext);
        timePill.addView(timeChevron, new LinearLayout.LayoutParams(dp(14), dp(14)));
        timePill.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showTimeFilterMenu(v);
            }
        });
        LinearLayout.LayoutParams timePillLp = new LinearLayout.LayoutParams(-2, -2);
        timePillLp.leftMargin = dp(8);
        strip.addView(timePill, timePillLp);

        return strip;
    }

    private void bindFilterStrip() {
        if (sortPill == null || timePill == null) return;
        sortPill.setBackground(HarpyButtons.rippleSurface(
                activity, theme, theme.card,
                HarpyTheme.withAlpha(theme.divider, 0x33), Math.max(1, dp(1)), 999,
                HarpyTheme.withAlpha(theme.secondary, 0x1A)));
        HarpyIcons.setColor(sortIcon, theme.accent);
        sortLabel.setText(rankingLabel(rankingMode));
        sortLabel.setTextColor(theme.text);
        HarpyIcons.setColor(sortChevron, theme.subtext);

        timePill.setBackground(HarpyButtons.rippleSurface(
                activity, theme, theme.card,
                HarpyTheme.withAlpha(theme.divider, 0x33), Math.max(1, dp(1)), 999,
                HarpyTheme.withAlpha(theme.secondary, 0x1A)));
        boolean timeFiltered = timeFilter != BackendServices.CommunityTimeFilter.ALL;
        HarpyIcons.setColor(timeIcon, timeFiltered ? theme.accent : theme.subtext);
        timeLabel.setText(timeFilterLabel(timeFilter));
        timeLabel.setTextColor(timeFiltered ? theme.accent : theme.text);
        HarpyIcons.setColor(timeChevron, theme.subtext);
    }

    private void showRankingMenu(View anchor) {
        final BackendServices.CommunityRankingMode[] modes =
                BackendServices.CommunityRankingMode.values();
        List<HarpyMenu.Item> items = new ArrayList<>();
        for (int i = 0; i < modes.length; i++) {
            final BackendServices.CommunityRankingMode mode = modes[i];
            items.add(new HarpyMenu.Item(rankingIcon(mode), rankingLabel(mode),
                    mode == rankingMode, false, new Runnable() {
                        @Override
                        public void run() {
                            if (rankingMode == mode) return;
                            rankingMode = mode;
                            bindFilterStrip();
                            homeTweets.clear();
                            homeTweetIds.clear();
                            homeNextCursor = "";
                            homeLoadError = false;
                            homeAdapter.notifyDataSetChanged();
                            loadHomeTimeline(false, false);
                        }
                    }));
        }
        HarpyMenu.show(anchor, theme, items);
    }

    private void showTimeFilterMenu(View anchor) {
        final BackendServices.CommunityTimeFilter[] filters =
                BackendServices.CommunityTimeFilter.values();
        List<HarpyMenu.Item> items = new ArrayList<>();
        for (int i = 0; i < filters.length; i++) {
            final BackendServices.CommunityTimeFilter filter = filters[i];
            items.add(new HarpyMenu.Item(timeFilterIcon(filter), timeFilterLabel(filter),
                    filter == timeFilter, false, new Runnable() {
                        @Override
                        public void run() {
                            if (timeFilter == filter) return;
                            timeFilter = filter;
                            bindFilterStrip();
                            homeTweets.clear();
                            homeTweetIds.clear();
                            homeNextCursor = "";
                            homeLoadError = false;
                            homeAdapter.notifyDataSetChanged();
                            loadHomeTimeline(false, false);
                        }
                    }));
        }
        HarpyMenu.show(anchor, theme, items);
    }

    private void buildMediaTab() {
        mediaPull = new HarpyPullToRefreshLayout(activity, theme);
        mediaPull.setTopOffsetPx(pinnedTopHeight);

        mediaListView = new ListView(activity);
        mediaListView.setDivider(null);
        mediaListView.setDividerHeight(0);
        mediaListView.setSelector(android.R.color.transparent);
        mediaListView.setClipToPadding(false);
        mediaListView.setPadding(0, 0, 0, dp(24));

        mediaSpacer = new View(activity);
        mediaSpacer.setLayoutParams(new AbsListView.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(292)));
        mediaListView.addHeaderView(mediaSpacer, null, false);

        mediaFooterContainer = new FrameLayout(activity);
        mediaFooterContainer.setLayoutParams(new AbsListView.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        mediaListView.addFooterView(mediaFooterContainer, null, false);

        mediaAdapter = new MediaGridAdapter();
        mediaListView.setAdapter(mediaAdapter);
        mediaListView.setOnScrollListener(new AbsListView.OnScrollListener() {
            @Override
            public void onScrollStateChanged(AbsListView view, int scrollState) {
                InlineMediaPlayer.onScrollStateChanged(scrollState);
            }

            @Override
            public void onScroll(AbsListView view, int firstVisibleItem,
                                 int visibleItemCount, int totalItemCount) {
                if (selectedTab == TAB_MEDIA) {
                    syncCollapseFromList(view);
                }
                if (totalItemCount > 2
                        && firstVisibleItem + visibleItemCount >= totalItemCount - 2
                        && !mediaLoading && !mediaLoadingMore && !mediaRefreshing
                        && !mediaNextCursor.isEmpty()) {
                    loadMediaPage(false, true);
                }
            }
        });

        mediaPull.addView(mediaListView, new FrameLayout.LayoutParams(-1, -1));
        mediaPull.setScrollTarget(mediaListView);
        mediaPull.setOnRefreshListener(new HarpyPullToRefreshLayout.OnRefreshListener() {
            @Override
            public void onRefresh() {
                loadMediaPage(true, false);
            }
        });
    }

    private void buildAboutTab() {
        aboutPull = new HarpyPullToRefreshLayout(activity, theme);
        aboutPull.setTopOffsetPx(pinnedTopHeight);

        aboutScroll = new ScrollView(activity);
        aboutScroll.setVerticalScrollBarEnabled(false);
        aboutScroll.setClipToPadding(false);

        LinearLayout container = new LinearLayout(activity);
        container.setOrientation(LinearLayout.VERTICAL);

        aboutSpacer = new View(activity);
        container.addView(aboutSpacer, new LinearLayout.LayoutParams(-1, dp(292)));

        aboutContent = new LinearLayout(activity);
        aboutContent.setOrientation(LinearLayout.VERTICAL);
        aboutContent.setPadding(dp(12), dp(8), dp(12), dp(32));
        container.addView(aboutContent, new LinearLayout.LayoutParams(-1, -2));

        aboutScroll.addView(container, new ScrollView.LayoutParams(-1, -2));
        aboutScroll.getViewTreeObserver().addOnScrollChangedListener(
                new ViewTreeObserver.OnScrollChangedListener() {
                    @Override
                    public void onScrollChanged() {
                        if (destroyed || selectedTab != TAB_ABOUT) return;
                        setCollapseOffset(clamp(aboutScroll.getScrollY(), 0, collapseRange));
                    }
                });

        aboutPull.addView(aboutScroll, new FrameLayout.LayoutParams(-1, -1));
        aboutPull.setScrollTarget(aboutScroll);
        aboutPull.setOnRefreshListener(new HarpyPullToRefreshLayout.OnRefreshListener() {
            @Override
            public void onRefresh() {
                fetchCommunityMetadata(true);
            }
        });
    }

    private void rebuildAboutContent() {
        if (aboutContent == null) return;
        aboutContent.removeAllViews();

        // Full description card.
        LinearLayout descCard = createSectionCard();
        descCard.addView(sectionTitle(
                HarpyI18n.t("communities.about_description", "description")));
        TextView descBody = new TextView(activity);
        String desc = safe(community != null ? community.description : "");
        if (desc.isEmpty()) {
            descBody.setText(HarpyI18n.t("communities.no_description", "no description"));
            descBody.setTextColor(theme.subtext);
        } else {
            descBody.setText(desc);
            descBody.setTextColor(theme.text);
            descBody.setTextIsSelectable(true);
        }
        descBody.setTextSize(14 + theme.fontDelta);
        descBody.setTypeface(Fonts.openSans(activity, false));
        descBody.setLineSpacing(0f, 1.24f);
        LinearLayout.LayoutParams dbLp = new LinearLayout.LayoutParams(-1, -2);
        dbLp.topMargin = dp(8);
        descCard.addView(descBody, dbLp);
        aboutContent.addView(descCard, cardLayoutParams(0));

        // Stats & metadata card.
        LinearLayout statsCard = createSectionCard();
        statsCard.addView(sectionTitle(
                HarpyI18n.t("communities.about_details", "details")));

        LinearLayout countsRow = new LinearLayout(activity);
        countsRow.setOrientation(LinearLayout.HORIZONTAL);
        countsRow.addView(buildStatBox(HarpyIcons.Icon.PERSON_2,
                compactCount(community != null ? Math.max(0L, community.memberCount) : 0L),
                HarpyI18n.t("communities.members_label", "members")),
                new LinearLayout.LayoutParams(0, -2, 1f));
        View gap = new View(activity);
        countsRow.addView(gap, new LinearLayout.LayoutParams(dp(10), 1));
        countsRow.addView(buildStatBox(HarpyIcons.Icon.SHIELD,
                compactCount(community != null ? Math.max(0L, community.moderatorCount) : 0L),
                HarpyI18n.t("communities.mods_label", "moderators")),
                new LinearLayout.LayoutParams(0, -2, 1f));
        LinearLayout.LayoutParams crLp = new LinearLayout.LayoutParams(-1, -2);
        crLp.topMargin = dp(10);
        statsCard.addView(countsRow, crLp);

        if (community != null && community.createdAtMs > 0L) {
            LinearLayout createdRow = new LinearLayout(activity);
            createdRow.setOrientation(LinearLayout.HORIZONTAL);
            createdRow.setGravity(Gravity.CENTER_VERTICAL);
            ImageView calIcon = HarpyIcons.create(activity, HarpyIcons.Icon.CALENDAR,
                    dp(16), theme.subtext);
            createdRow.addView(calIcon, new LinearLayout.LayoutParams(dp(16), dp(16)));
            String dateStr = new SimpleDateFormat("MMM d, yyyy", Locale.US)
                    .format(new Date(community.createdAtMs));
            TextView createdTv = new TextView(activity);
            createdTv.setText(HarpyI18n.tf("communities.created_on", "created %s", dateStr));
            createdTv.setTextSize(13.5f + theme.fontDelta);
            createdTv.setTypeface(Fonts.openSans(activity, false));
            createdTv.setTextColor(theme.subtext);
            LinearLayout.LayoutParams ctvLp = new LinearLayout.LayoutParams(-1, -2);
            ctvLp.leftMargin = dp(10);
            createdRow.addView(createdTv, ctvLp);
            LinearLayout.LayoutParams cRowLp = new LinearLayout.LayoutParams(-1, -2);
            cRowLp.topMargin = dp(12);
            statsCard.addView(createdRow, cRowLp);
        }

        // Creator row.
        if (community != null && (!safe(community.creatorHandle).isEmpty()
                || !safe(community.creatorName).isEmpty())) {
            LinearLayout creatorRow = new LinearLayout(activity);
            creatorRow.setOrientation(LinearLayout.HORIZONTAL);
            creatorRow.setGravity(Gravity.CENTER_VERTICAL);
            creatorRow.setPadding(dp(10), dp(10), dp(10), dp(10));
            creatorRow.setBackground(HarpyButtons.rippleSurface(
                    activity, theme, HarpyTheme.withAlpha(theme.secondary, 0x14),
                    0, 0, 10, HarpyTheme.withAlpha(theme.secondary, 0x22)));

            ImageView personIcon = HarpyIcons.create(activity, HarpyIcons.Icon.PERSON,
                    dp(18), theme.accent);
            creatorRow.addView(personIcon, new LinearLayout.LayoutParams(dp(18), dp(18)));

            LinearLayout textCol = new LinearLayout(activity);
            textCol.setOrientation(LinearLayout.VERTICAL);
            TextView roleLabel = new TextView(activity);
            roleLabel.setText(HarpyI18n.t("communities.creator", "creator"));
            roleLabel.setTextSize(11);
            roleLabel.setTypeface(Fonts.comfortaa(activity, false));
            roleLabel.setTextColor(theme.subtext);
            textCol.addView(roleLabel);

            String creatorDisplay = !safe(community.creatorName).isEmpty()
                    ? community.creatorName : "@" + community.creatorHandle;
            if (!safe(community.creatorName).isEmpty() && !safe(community.creatorHandle).isEmpty()) {
                creatorDisplay = community.creatorName + "  @" + community.creatorHandle;
            }
            TextView creatorTv = new TextView(activity);
            creatorTv.setText(creatorDisplay);
            creatorTv.setTextSize(14 + theme.fontDelta);
            creatorTv.setTypeface(Fonts.openSans(activity, true));
            creatorTv.setTextColor(theme.text);
            creatorTv.setSingleLine(true);
            creatorTv.setEllipsize(TextUtils.TruncateAt.END);
            textCol.addView(creatorTv);

            LinearLayout.LayoutParams tcLp = new LinearLayout.LayoutParams(0, -2, 1f);
            tcLp.leftMargin = dp(10);
            creatorRow.addView(textCol, tcLp);

            creatorRow.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (host == null || community == null) return;
                    TweetModel authorSeed = new TweetModel();
                    authorSeed.authorId = safe(community.creatorId);
                    authorSeed.authorName = safe(community.creatorName);
                    authorSeed.authorHandle = safe(community.creatorHandle);
                    host.openAuthor(authorSeed);
                }
            });

            LinearLayout.LayoutParams creatorLp = new LinearLayout.LayoutParams(-1, -2);
            creatorLp.topMargin = dp(12);
            statsCard.addView(creatorRow, creatorLp);
        }

        aboutContent.addView(statsCard, cardLayoutParams(dp(12)));

        // Rules cards.
        if (community != null && !community.rules.isEmpty()) {
            TextView rulesHeader = sectionTitle(
                    HarpyI18n.t("communities.rules", "rules"));
            LinearLayout.LayoutParams rhLp = new LinearLayout.LayoutParams(-1, -2);
            rhLp.topMargin = dp(16);
            rhLp.leftMargin = dp(4);
            rhLp.bottomMargin = dp(4);
            aboutContent.addView(rulesHeader, rhLp);

            for (int i = 0; i < community.rules.size(); i++) {
                CommunityModel.Rule rule = community.rules.get(i);
                if (rule == null) continue;
                LinearLayout ruleCard = createSectionCard();
                LinearLayout row = new LinearLayout(activity);
                row.setOrientation(LinearLayout.HORIZONTAL);
                row.setGravity(Gravity.TOP);

                TextView badge = new TextView(activity);
                badge.setText(String.valueOf(i + 1));
                badge.setTextSize(12.5f);
                badge.setTypeface(Fonts.comfortaa(activity, true));
                badge.setTextColor(theme.onPrimary);
                badge.setGravity(Gravity.CENTER);
                GradientDrawable bbg = new GradientDrawable();
                bbg.setShape(GradientDrawable.OVAL);
                bbg.setColor(theme.accent);
                badge.setBackground(bbg);
                row.addView(badge, new LinearLayout.LayoutParams(dp(24), dp(24)));

                LinearLayout ruleTexts = new LinearLayout(activity);
                ruleTexts.setOrientation(LinearLayout.VERTICAL);

                TextView ruleName = new TextView(activity);
                ruleName.setText(!safe(rule.name).isEmpty() ? rule.name
                        : HarpyI18n.tf("communities.rule_n", "rule %d", i + 1));
                ruleName.setTextSize(14.5f + theme.fontDelta);
                ruleName.setTypeface(Fonts.comfortaa(activity, true));
                ruleName.setTextColor(theme.text);
                ruleTexts.addView(ruleName, new LinearLayout.LayoutParams(-1, -2));

                String ruleDesc = safe(rule.description);
                if (!ruleDesc.isEmpty()) {
                    TextView ruleDescTv = new TextView(activity);
                    ruleDescTv.setText(ruleDesc);
                    ruleDescTv.setTextSize(13.5f + theme.fontDelta);
                    ruleDescTv.setTypeface(Fonts.openSans(activity, false));
                    ruleDescTv.setTextColor(HarpyTheme.withAlpha(theme.text, 0xCC));
                    ruleDescTv.setLineSpacing(0f, 1.2f);
                    LinearLayout.LayoutParams rdLp = new LinearLayout.LayoutParams(-1, -2);
                    rdLp.topMargin = dp(4);
                    ruleTexts.addView(ruleDescTv, rdLp);
                }

                LinearLayout.LayoutParams rtLp = new LinearLayout.LayoutParams(0, -2, 1f);
                rtLp.leftMargin = dp(12);
                row.addView(ruleTexts, rtLp);
                ruleCard.addView(row, new LinearLayout.LayoutParams(-1, -2));

                aboutContent.addView(ruleCard, cardLayoutParams(dp(8)));
            }
        }

        // Leave community card for members.
        if (community != null && community.isMember()) {
            LinearLayout leaveCard = HarpyButtons.cardRow(
                    activity, theme, HarpyIcons.Icon.LOGOUT,
                    HarpyI18n.t("communities.leave", "leave community"),
                    theme.error,
                    new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            confirmLeaveCommunity();
                        }
                    });
            aboutContent.addView(leaveCard, cardLayoutParams(dp(16)));
        }
    }

    private LinearLayout createSectionCard() {
        LinearLayout card = new LinearLayout(activity);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(16), dp(14), dp(16), dp(14));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(theme.card);
        bg.setCornerRadius(dp(12));
        bg.setStroke(Math.max(1, dp(1)), HarpyTheme.withAlpha(theme.divider, 0x22));
        card.setBackground(bg);
        return card;
    }

    private LinearLayout.LayoutParams cardLayoutParams(int topMarginPx) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        lp.topMargin = topMarginPx;
        return lp;
    }

    private TextView sectionTitle(String text) {
        TextView tv = new TextView(activity);
        tv.setText(text);
        tv.setTextSize(13);
        tv.setTypeface(Fonts.comfortaa(activity, true));
        tv.setTextColor(theme.accent);
        return tv;
    }

    private LinearLayout buildStatBox(HarpyIcons.Icon icon, String value, String label) {
        LinearLayout box = new LinearLayout(activity);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(12), dp(10), dp(12), dp(10));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(HarpyTheme.withAlpha(theme.secondary, 0x12));
        bg.setCornerRadius(dp(10));
        box.setBackground(bg);

        LinearLayout valRow = new LinearLayout(activity);
        valRow.setOrientation(LinearLayout.HORIZONTAL);
        valRow.setGravity(Gravity.CENTER_VERTICAL);
        ImageView iv = HarpyIcons.create(activity, icon, dp(16), theme.accent);
        valRow.addView(iv, new LinearLayout.LayoutParams(dp(16), dp(16)));
        TextView valTv = new TextView(activity);
        valTv.setText(value);
        valTv.setTextSize(17);
        valTv.setTypeface(Fonts.comfortaa(activity, true));
        valTv.setTextColor(theme.text);
        LinearLayout.LayoutParams vlp = new LinearLayout.LayoutParams(-2, -2);
        vlp.leftMargin = dp(6);
        valRow.addView(valTv, vlp);
        box.addView(valRow);

        TextView lblTv = new TextView(activity);
        lblTv.setText(label);
        lblTv.setTextSize(11.5f);
        lblTv.setTypeface(Fonts.openSans(activity, false));
        lblTv.setTextColor(theme.subtext);
        LinearLayout.LayoutParams llp = new LinearLayout.LayoutParams(-2, -2);
        llp.topMargin = dp(2);
        box.addView(lblTv, llp);

        return box;
    }

    private void selectTab(int index) {
        selectedTab = index;
        homePull.setVisibility(index == TAB_HOME ? View.VISIBLE : View.GONE);
        mediaPull.setVisibility(index == TAB_MEDIA ? View.VISIBLE : View.GONE);
        aboutPull.setVisibility(index == TAB_ABOUT ? View.VISIBLE : View.GONE);
        paintTabs();

        if (index == TAB_HOME) {
            if (!homeRequested) loadHomeTimeline(false, false);
            syncCollapseFromList(homeListView);
        } else if (index == TAB_MEDIA) {
            if (!mediaRequested) loadMediaPage(false, false);
            syncCollapseFromList(mediaListView);
        } else {
            setCollapseOffset(clamp(aboutScroll.getScrollY(), 0, collapseRange));
        }
    }

    private void paintTabs() {
        if (tabsBar == null) return;
        tabsBar.setBackgroundColor(Color.TRANSPARENT);
        for (int i = 0; i < 3; i++) {
            LinearLayout cell = tabCells[i];
            ImageView icon = tabIcons[i];
            TextView label = tabLabels[i];
            if (cell == null || label == null) continue;
            boolean active = i == selectedTab;
            int fg = active ? theme.onPrimary : theme.text;
            int iconColor = active ? theme.onPrimary : HarpyTheme.withAlpha(theme.text, 0xCC);
            label.setTypeface(Fonts.comfortaa(activity, active));
            label.setTextColor(fg);
            if (icon != null) HarpyIcons.setColor(icon, iconColor);
            cell.setBackground(HarpyButtons.rippleSurface(
                    activity, theme,
                    active ? theme.primary : theme.card,
                    active ? 0 : HarpyTheme.withAlpha(theme.divider, 0x2A),
                    active ? 0 : Math.max(1, dp(1)),
                    999,
                    HarpyTheme.withAlpha(active ? theme.onPrimary : theme.secondary, 0x22)));
            HarpyA11y.tab(cell, label.getText(), active);
        }
    }

    // ---- Networking & Mutations ----

    private void fetchCommunityMetadata(final boolean fromPull) {
        if (communityId.isEmpty() || !HarpyBackend.isReady()) {
            if (fromPull && aboutPull != null) aboutPull.setRefreshing(false);
            return;
        }
        final int gen = ++detailGeneration;
        HarpyBackend.get().communities().fetchById(communityId,
                new BackendTypes.Callback<CommunityModel>() {
                    @Override
                    public void onSuccess(final CommunityModel result) {
                        if (destroyed || gen != detailGeneration) return;
                        runOnUi(new Runnable() {
                            @Override
                            public void run() {
                                if (destroyed || gen != detailGeneration) return;
                                if (fromPull && aboutPull != null) aboutPull.setRefreshing(false);
                                if (result != null) {
                                    community = result;
                                    if (safe(community.id).isEmpty()) community.id = communityId;
                                    bindHeader();
                                    rebuildAboutContent();
                                }
                            }
                        });
                    }

                    @Override
                    public void onError(final BackendTypes.Error error) {
                        if (destroyed || gen != detailGeneration) return;
                        Log.w(TAG, "community fetchById failed id=" + communityId + " err=" + error);
                        runOnUi(new Runnable() {
                            @Override
                            public void run() {
                                if (destroyed || gen != detailGeneration) return;
                                if (fromPull && aboutPull != null) aboutPull.setRefreshing(false);
                            }
                        });
                    }
                });
    }

    private void performJoinCommunity() {
        if (membershipInFlight || community == null) return;
        String unavailable = safe(community.joinUnavailableMessage);
        if (!community.canJoin && !unavailable.isEmpty()) {
            HarpyToast.show(activity, theme, unavailable, true);
            return;
        }
        if (communityId.isEmpty() || !HarpyBackend.isReady()) {
            HarpyToast.show(activity, theme,
                    HarpyI18n.t("common.load_failed", "something went wrong"), false);
            return;
        }
        membershipInFlight = true;
        bindHeader();
        HarpyBackend.get().communities().join(communityId,
                new BackendTypes.Callback<CommunityModel>() {
                    @Override
                    public void onSuccess(final CommunityModel result) {
                        runOnUi(new Runnable() {
                            @Override
                            public void run() {
                                if (destroyed) return;
                                membershipInFlight = false;
                                if (result != null) {
                                    community = result;
                                    if (safe(community.id).isEmpty()) community.id = communityId;
                                    String msg = safe(result.joinUnavailableMessage);
                                    if (!result.isMember() && !msg.isEmpty()) {
                                        HarpyToast.show(activity, theme, msg, true);
                                    } else {
                                        HarpyToast.show(activity, theme,
                                                HarpyI18n.t("communities.joined_toast", "joined community"),
                                                false);
                                    }
                                } else {
                                    community.role = "Member";
                                }
                                bindHeader();
                                rebuildAboutContent();
                            }
                        });
                    }

                    @Override
                    public void onError(final BackendTypes.Error error) {
                        Log.w(TAG, "community join failed id=" + communityId + " err=" + error);
                        runOnUi(new Runnable() {
                            @Override
                            public void run() {
                                if (destroyed) return;
                                membershipInFlight = false;
                                bindHeader();
                                String msg = error != null && !safe(error.message).isEmpty()
                                        ? error.message
                                        : HarpyI18n.t("communities.join_failed", "failed to join community");
                                HarpyToast.show(activity, theme, msg, true);
                            }
                        });
                    }
                });
    }

    private void confirmLeaveCommunity() {
        if (membershipInFlight || community == null) return;
        String unavailable = safe(community.leaveUnavailableMessage);
        if (!community.canLeave && !unavailable.isEmpty()) {
            HarpyToast.show(activity, theme, unavailable, true);
            return;
        }
        String name = !safe(community.name).isEmpty()
                ? community.name
                : HarpyI18n.t("communities.title", "community");
        new HarpyDialog.Builder(activity, theme)
                .title(HarpyI18n.t("communities.leave_title", "leave community?"))
                .message(HarpyI18n.tf("communities.leave_confirm",
                        "you will stop seeing posts from %s in your communities feed.", name))
                .negativeButton(HarpyI18n.t("common.cancel", "cancel"), null)
                .positiveButton(HarpyI18n.t("communities.leave_action", "leave"),
                        true, new View.OnClickListener() {
                            @Override
                            public void onClick(View v) {
                                performLeaveCommunity();
                            }
                        })
                .tag("f4t_community_leave")
                .show();
    }

    private void performLeaveCommunity() {
        if (membershipInFlight || community == null) return;
        if (communityId.isEmpty() || !HarpyBackend.isReady()) {
            HarpyToast.show(activity, theme,
                    HarpyI18n.t("common.load_failed", "something went wrong"), false);
            return;
        }
        membershipInFlight = true;
        bindHeader();
        HarpyBackend.get().communities().leave(communityId,
                new BackendTypes.Callback<CommunityModel>() {
                    @Override
                    public void onSuccess(final CommunityModel result) {
                        runOnUi(new Runnable() {
                            @Override
                            public void run() {
                                if (destroyed) return;
                                membershipInFlight = false;
                                if (result != null) {
                                    community = result;
                                    if (safe(community.id).isEmpty()) community.id = communityId;
                                    String msg = safe(result.leaveUnavailableMessage);
                                    if (result.isMember() && !msg.isEmpty()) {
                                        HarpyToast.show(activity, theme, msg, true);
                                    } else {
                                        HarpyToast.show(activity, theme,
                                                HarpyI18n.t("communities.left_toast", "left community"),
                                                false);
                                    }
                                } else {
                                    community.role = "NonMember";
                                }
                                bindHeader();
                                rebuildAboutContent();
                            }
                        });
                    }

                    @Override
                    public void onError(final BackendTypes.Error error) {
                        Log.w(TAG, "community leave failed id=" + communityId + " err=" + error);
                        runOnUi(new Runnable() {
                            @Override
                            public void run() {
                                if (destroyed) return;
                                membershipInFlight = false;
                                bindHeader();
                                String msg = error != null && !safe(error.message).isEmpty()
                                        ? error.message
                                        : HarpyI18n.t("communities.leave_failed", "failed to leave community");
                                HarpyToast.show(activity, theme, msg, true);
                            }
                        });
                    }
                });
    }

    private void loadHomeTimeline(final boolean refresh, final boolean append) {
        if (communityId.isEmpty() || !HarpyBackend.isReady()) {
            homeRequested = true;
            homeLoading = false;
            homeRefreshing = false;
            homeLoadingMore = false;
            homeLoadError = homeTweets.isEmpty();
            homeErrorMessage = HarpyI18n.t("common.load_failed", "something went wrong");
            if (homePull != null) homePull.setRefreshing(false);
            updateHomeFooter();
            return;
        }
        if (append && (homeLoadingMore || homeNextCursor.isEmpty())) return;
        final int gen = ++homeGeneration;
        homeRequested = true;
        homeLoadError = false;
        homeErrorMessage = "";
        if (refresh) {
            homeRefreshing = true;
            if (homePull != null && !homeTweets.isEmpty()) homePull.setRefreshing(true);
        } else if (append) {
            homeLoadingMore = true;
        } else {
            homeLoading = homeTweets.isEmpty();
        }
        updateHomeFooter();

        String cursor = append ? homeNextCursor : null;
        HarpyBackend.get().communities().fetchTimeline(communityId, rankingMode, timeFilter,
                cursor, new BackendTypes.Callback<BackendTypes.PageResult<TweetModel>>() {
                    @Override
                    public void onSuccess(final BackendTypes.PageResult<TweetModel> page) {
                        if (destroyed || gen != homeGeneration) return;
                        runOnUi(new Runnable() {
                            @Override
                            public void run() {
                                if (destroyed || gen != homeGeneration) return;
                                homeLoading = false;
                                homeRefreshing = false;
                                homeLoadingMore = false;
                                if (homePull != null) homePull.setRefreshing(false);
                                if (!append) {
                                    homeTweets.clear();
                                    homeTweetIds.clear();
                                }
                                if (page != null && page.items != null) {
                                    for (TweetModel tweet : page.items) {
                                        if (tweet == null) continue;
                                        if (tweet.tweetId != 0L && !homeTweetIds.add(tweet.tweetId)) {
                                            continue;
                                        }
                                        homeTweets.add(tweet);
                                    }
                                    homeNextCursor = safe(page.bottomCursor);
                                } else {
                                    homeNextCursor = "";
                                }
                                homeAdapter.notifyDataSetChanged();
                                updateHomeFooter();
                            }
                        });
                    }

                    @Override
                    public void onError(final BackendTypes.Error error) {
                        if (destroyed || gen != homeGeneration) return;
                        Log.w(TAG, "community timeline failed id=" + communityId + " err=" + error);
                        runOnUi(new Runnable() {
                            @Override
                            public void run() {
                                if (destroyed || gen != homeGeneration) return;
                                homeLoading = false;
                                homeRefreshing = false;
                                homeLoadingMore = false;
                                if (homePull != null) homePull.setRefreshing(false);
                                String msg = error != null && !safe(error.message).isEmpty()
                                        ? error.message
                                        : HarpyI18n.t("common.load_failed", "something went wrong");
                                if (homeTweets.isEmpty()) {
                                    homeLoadError = true;
                                    homeErrorMessage = msg;
                                    homeErrorDetail = ErrorRetryView.formatError(
                                            "CommunityDetail", error);
                                } else {
                                    HarpyToast.show(activity, theme,
                                            ErrorRetryView.formatError("CommunityDetail", error),
                                            true);
                                }
                                updateHomeFooter();
                            }
                        });
                    }
                });
    }

    private void loadMediaPage(final boolean refresh, final boolean append) {
        if (communityId.isEmpty() || !HarpyBackend.isReady()) {
            mediaRequested = true;
            mediaLoading = false;
            mediaRefreshing = false;
            mediaLoadingMore = false;
            mediaLoadError = mediaCells.isEmpty();
            mediaErrorMessage = HarpyI18n.t("common.load_failed", "something went wrong");
            if (mediaPull != null) mediaPull.setRefreshing(false);
            updateMediaFooter();
            return;
        }
        if (append && (mediaLoadingMore || mediaNextCursor.isEmpty())) return;
        final int gen = ++mediaGeneration;
        mediaRequested = true;
        mediaLoadError = false;
        mediaErrorMessage = "";
        if (refresh) {
            mediaRefreshing = true;
            if (mediaPull != null && !mediaCells.isEmpty()) mediaPull.setRefreshing(true);
        } else if (append) {
            mediaLoadingMore = true;
        } else {
            mediaLoading = mediaCells.isEmpty();
        }
        updateMediaFooter();

        String cursor = append ? mediaNextCursor : null;
        HarpyBackend.get().communities().fetchMedia(communityId, cursor,
                new BackendTypes.Callback<BackendTypes.PageResult<TweetModel>>() {
                    @Override
                    public void onSuccess(final BackendTypes.PageResult<TweetModel> page) {
                        if (destroyed || gen != mediaGeneration) return;
                        runOnUi(new Runnable() {
                            @Override
                            public void run() {
                                if (destroyed || gen != mediaGeneration) return;
                                mediaLoading = false;
                                mediaRefreshing = false;
                                mediaLoadingMore = false;
                                if (mediaPull != null) mediaPull.setRefreshing(false);
                                if (!append) {
                                    mediaCells.clear();
                                    mediaSeenKeys.clear();
                                }
                                if (page != null && page.items != null) {
                                    for (TweetModel tweet : page.items) {
                                        if (tweet == null || tweet.mediaUrls.isEmpty()) continue;
                                        for (int i = 0; i < tweet.mediaUrls.size(); i++) {
                                            String preview = safe(tweet.mediaUrls.get(i));
                                            if (preview.isEmpty()) continue;
                                            String key = tweet.tweetId + ":" + i + ":" + preview;
                                            if (!mediaSeenKeys.add(key)) continue;
                                            String explicit = tweet.mediaKind(i);
                                            String playback = tweet.mediaPlaybackUrl(i);
                                            MediaResolver.Kind kind = MediaResolver.resolve(
                                                    explicit, playback, preview);
                                            mediaCells.add(new MediaCell(tweet, i, preview, kind));
                                        }
                                    }
                                    mediaNextCursor = safe(page.bottomCursor);
                                } else {
                                    mediaNextCursor = "";
                                }
                                mediaAdapter.notifyDataSetChanged();
                                updateMediaFooter();
                            }
                        });
                    }

                    @Override
                    public void onError(final BackendTypes.Error error) {
                        if (destroyed || gen != mediaGeneration) return;
                        Log.w(TAG, "community media failed id=" + communityId + " err=" + error);
                        runOnUi(new Runnable() {
                            @Override
                            public void run() {
                                if (destroyed || gen != mediaGeneration) return;
                                mediaLoading = false;
                                mediaRefreshing = false;
                                mediaLoadingMore = false;
                                if (mediaPull != null) mediaPull.setRefreshing(false);
                                String msg = error != null && !safe(error.message).isEmpty()
                                        ? error.message
                                        : HarpyI18n.t("common.load_failed", "something went wrong");
                                if (mediaCells.isEmpty()) {
                                    mediaLoadError = true;
                                    mediaErrorMessage = msg;
                                    mediaErrorDetail = ErrorRetryView.formatError(
                                            "CommunityDetail", error);
                                } else {
                                    HarpyToast.show(activity, theme,
                                            ErrorRetryView.formatError("CommunityDetail", error),
                                            true);
                                }
                                updateMediaFooter();
                            }
                        });
                    }
                });
    }

    // ---- Footer / Empty / Shimmer States ----

    private void updateHomeFooter() {
        if (homeFooterContainer == null) return;
        homeFooterContainer.removeAllViews();
        if (homeTweets.isEmpty()) {
            if (homeLoading) {
                LinearLayout skel = new LinearLayout(activity);
                skel.setOrientation(LinearLayout.VERTICAL);
                skel.setPadding(dp(12), dp(4), dp(12), dp(12));
                for (int i = 0; i < SKELETON_COUNT; i++) {
                    LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
                    if (i > 0) lp.topMargin = dp(10);
                    skel.addView(Shimmer.tweetPlaceholder(activity, theme), lp);
                }
                homeFooterContainer.addView(skel, new FrameLayout.LayoutParams(-1, -2));
            } else if (homeLoadError) {
                ErrorRetryView err = new ErrorRetryView(activity, theme, homeErrorMessage,
                        homeErrorDetail,
                        new Runnable() {
                            @Override
                            public void run() {
                                loadHomeTimeline(false, false);
                            }
                        });
                homeFooterContainer.addView(err, new FrameLayout.LayoutParams(-1, -2));
            } else if (homeRequested) {
                homeFooterContainer.addView(buildEmptyState(
                        HarpyIcons.Icon.HOME,
                        HarpyI18n.t("communities.empty_posts", "no posts yet")),
                        new FrameLayout.LayoutParams(-1, -2));
            }
        } else if (homeLoadingMore) {
            homeFooterContainer.addView(buildLoadingMoreSpinner(),
                    new FrameLayout.LayoutParams(-1, -2));
        }
    }

    private void updateMediaFooter() {
        if (mediaFooterContainer == null) return;
        mediaFooterContainer.removeAllViews();
        if (mediaCells.isEmpty()) {
            if (mediaLoading) {
                LinearLayout skel = new LinearLayout(activity);
                skel.setOrientation(LinearLayout.VERTICAL);
                skel.setPadding(dp(12), dp(8), dp(12), dp(12));
                for (int r = 0; r < 3; r++) {
                    LinearLayout row = new LinearLayout(activity);
                    row.setOrientation(LinearLayout.HORIZONTAL);
                    for (int c = 0; c < 2; c++) {
                        View tile = new View(activity);
                        tile.setBackground(Shimmer.create(theme, dp(12)));
                        LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(0, dp(164), 1f);
                        if (c > 0) tlp.leftMargin = dp(8);
                        row.addView(tile, tlp);
                    }
                    LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(-1, -2);
                    if (r > 0) rlp.topMargin = dp(8);
                    skel.addView(row, rlp);
                }
                mediaFooterContainer.addView(skel, new FrameLayout.LayoutParams(-1, -2));
            } else if (mediaLoadError) {
                ErrorRetryView err = new ErrorRetryView(activity, theme, mediaErrorMessage,
                        mediaErrorDetail,
                        new Runnable() {
                            @Override
                            public void run() {
                                loadMediaPage(false, false);
                            }
                        });
                mediaFooterContainer.addView(err, new FrameLayout.LayoutParams(-1, -2));
            } else if (mediaRequested) {
                mediaFooterContainer.addView(buildEmptyState(
                        HarpyIcons.Icon.PHOTO,
                        HarpyI18n.t("communities.empty_media", "no media posts yet")),
                        new FrameLayout.LayoutParams(-1, -2));
            }
        } else if (mediaLoadingMore) {
            mediaFooterContainer.addView(buildLoadingMoreSpinner(),
                    new FrameLayout.LayoutParams(-1, -2));
        }
    }

    private View buildEmptyState(HarpyIcons.Icon icon, String label) {
        LinearLayout box = new LinearLayout(activity);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setGravity(Gravity.CENTER);
        box.setPadding(dp(24), dp(48), dp(24), dp(48));
        ImageView iv = HarpyIcons.create(activity, icon, dp(32),
                HarpyTheme.withAlpha(theme.subtext, 0x99));
        box.addView(iv, new LinearLayout.LayoutParams(dp(32), dp(32)));
        TextView tv = new TextView(activity);
        tv.setText(label);
        tv.setTextSize(15 + theme.fontDelta);
        tv.setTypeface(Fonts.comfortaaLight(activity));
        tv.setTextColor(theme.subtext);
        tv.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(-2, -2);
        tlp.topMargin = dp(12);
        box.addView(tv, tlp);
        return box;
    }

    private View buildLoadingMoreSpinner() {
        FrameLayout wrap = new FrameLayout(activity);
        wrap.setPadding(0, dp(16), 0, dp(16));
        HarpySpinner spinner = new HarpySpinner(activity, theme);
        wrap.addView(spinner, new FrameLayout.LayoutParams(dp(24), dp(24), Gravity.CENTER));
        return wrap;
    }

    // ---- Adapters ----

    private final class HomeTweetAdapter extends BaseAdapter {
        @Override
        public int getCount() {
            return homeTweets.size();
        }

        @Override
        public TweetModel getItem(int position) {
            return homeTweets.get(position);
        }

        @Override
        public long getItemId(int position) {
            TweetModel m = homeTweets.get(position);
            return m.tweetId != 0L ? m.tweetId : position;
        }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            FrameLayout wrap;
            TweetCardView card;
            if (convertView instanceof FrameLayout
                    && ((FrameLayout) convertView).getChildCount() == 1
                    && ((FrameLayout) convertView).getChildAt(0) instanceof TweetCardView) {
                wrap = (FrameLayout) convertView;
                card = (TweetCardView) wrap.getChildAt(0);
                card.setTheme(theme);
            } else {
                wrap = new FrameLayout(activity);
                wrap.setPadding(dp(12), dp(5), dp(12), dp(5));
                card = new TweetCardView(activity, theme, CommunityDetailPage.this);
                wrap.addView(card, new FrameLayout.LayoutParams(-1, -2));
            }
            card.bind(homeTweets.get(position));
            return wrap;
        }
    }

    private final class MediaGridAdapter extends BaseAdapter {
        @Override
        public int getCount() {
            return (mediaCells.size() + 1) / 2;
        }

        @Override
        public Object getItem(int position) {
            return position;
        }

        @Override
        public long getItemId(int position) {
            return position;
        }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            LinearLayout row;
            if (convertView instanceof LinearLayout) {
                row = (LinearLayout) convertView;
                row.removeAllViews();
            } else {
                row = new LinearLayout(activity);
                row.setOrientation(LinearLayout.HORIZONTAL);
                row.setPadding(dp(12), dp(4), dp(12), dp(4));
            }

            int leftIndex = position * 2;
            int rightIndex = leftIndex + 1;

            row.addView(buildMediaTile(mediaCells.get(leftIndex)),
                    new LinearLayout.LayoutParams(0, dp(168), 1f));

            View gap = new View(activity);
            row.addView(gap, new LinearLayout.LayoutParams(dp(8), 1));

            if (rightIndex < mediaCells.size()) {
                row.addView(buildMediaTile(mediaCells.get(rightIndex)),
                        new LinearLayout.LayoutParams(0, dp(168), 1f));
            } else {
                View filler = new View(activity);
                row.addView(filler, new LinearLayout.LayoutParams(0, dp(168), 1f));
            }
            return row;
        }
    }

    private View buildMediaTile(final MediaCell cell) {
        FrameLayout tile = new FrameLayout(activity);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(theme.card);
        bg.setCornerRadius(dp(12));
        tile.setBackground(bg);
        final int radiusPx = dp(12);
        tile.setOutlineProvider(new ViewOutlineProvider() {
            @Override
            public void getOutline(View view, Outline outline) {
                outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(), radiusPx);
            }
        });
        tile.setClipToOutline(true);

        ImageView iv = new ImageView(activity);
        iv.setScaleType(ImageView.ScaleType.CENTER_CROP);
        ImageLoader.load(cell.previewUrl, iv, theme);
        tile.addView(iv, new FrameLayout.LayoutParams(-1, -1));

        if (cell.kind == MediaResolver.Kind.VIDEO) {
            FrameLayout badge = new FrameLayout(activity);
            GradientDrawable bbg = new GradientDrawable();
            bbg.setShape(GradientDrawable.OVAL);
            bbg.setColor(0xA6000000);
            badge.setBackground(bbg);
            ImageView play = HarpyIcons.create(activity, HarpyIcons.Icon.PLAY, dp(18), Color.WHITE);
            badge.addView(play, new FrameLayout.LayoutParams(dp(18), dp(18), Gravity.CENTER));
            tile.addView(badge, new FrameLayout.LayoutParams(dp(38), dp(38), Gravity.CENTER));
        } else if (cell.kind == MediaResolver.Kind.GIF) {
            LinearLayout badge = new LinearLayout(activity);
            badge.setOrientation(LinearLayout.HORIZONTAL);
            badge.setGravity(Gravity.CENTER_VERTICAL);
            badge.setPadding(dp(7), dp(3), dp(7), dp(3));
            GradientDrawable bbg = new GradientDrawable();
            bbg.setColor(0xB3000000);
            bbg.setCornerRadius(dp(6));
            badge.setBackground(bbg);
            TextView tv = new TextView(activity);
            tv.setText("GIF");
            tv.setTextSize(10.5f);
            tv.setTypeface(Fonts.comfortaa(activity, true));
            tv.setTextColor(Color.WHITE);
            badge.addView(tv);
            FrameLayout.LayoutParams blp = new FrameLayout.LayoutParams(-2, -2,
                    Gravity.BOTTOM | Gravity.START);
            blp.leftMargin = dp(8);
            blp.bottomMargin = dp(8);
            tile.addView(badge, blp);
        }

        tile.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (host != null) host.openMedia(cell.tweet, cell.mediaIndex);
            }
        });
        tile.setOnLongClickListener(new View.OnLongClickListener() {
            @Override
            public boolean onLongClick(View v) {
                if (host != null) host.openMediaActions(cell.tweet, cell.mediaIndex);
                return true;
            }
        });
        return tile;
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
        if (model.likeCount >= 0L) {
            model.likeCount += model.liked ? 1L : -1L;
            if (model.likeCount < 0L) model.likeCount = 0L;
        }
        PostActions.setLiked(model, model.liked, new Runnable() {
            @Override
            public void run() {
                if (homeAdapter != null) homeAdapter.notifyDataSetChanged();
            }
        });
        if (homeAdapter != null) homeAdapter.notifyDataSetChanged();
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
        if (!safe(model.translatedText).isEmpty()) {
            model.translatedText = "";
            model.translatedFromLang = "";
            if (homeAdapter != null) homeAdapter.notifyDataSetChanged();
            return;
        }
        Translator.fetch(model.tweetId, model.text,
                new BackendTypes.Callback<BackendTypes.TranslationResult>() {
                    @Override
                    public void onSuccess(final BackendTypes.TranslationResult result) {
                        if (destroyed) return;
                        runOnUi(new Runnable() {
                            @Override
                            public void run() {
                                if (destroyed) return;
                                if (result != null && result.handledExternally) return;
                                if (result != null && !safe(result.text).isEmpty()) {
                                    model.translatedText = result.text;
                                    model.translatedFromLang = result.sourceLanguage;
                                    if (homeAdapter != null) homeAdapter.notifyDataSetChanged();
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
                        if (destroyed) return;
                        runOnUi(new Runnable() {
                            @Override
                            public void run() {
                                if (destroyed) return;
                                HarpyToast.show(activity, theme,
                                        HarpyI18n.t("tweet.translate_failed",
                                                "translation unavailable"),
                                        false);
                            }
                        });
                    }
                });
    }

    // ---- Styling & Collapsing Header Helpers ----

    private void paintRootBackground() {
        if (rootView == null) return;
        if (theme.backgroundColors != null && theme.backgroundColors.length >= 2) {
            rootView.setBackground(new GradientDrawable(
                    GradientDrawable.Orientation.TOP_BOTTOM, theme.backgroundColors));
        } else {
            rootView.setBackgroundColor(theme.background);
        }
    }

    private void paintBanner() {
        if (bannerContainer == null) return;
        GradientDrawable grad = new GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                new int[]{
                        HarpyTheme.compositeOver(HarpyTheme.withAlpha(theme.primary, 0x88), theme.background),
                        HarpyTheme.compositeOver(HarpyTheme.withAlpha(theme.secondary, 0x66), theme.solidCard1)
                });
        bannerContainer.setBackground(grad);
    }

    private void paintHeaderCard() {
        if (headerCard == null) return;
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(theme.solidCard1);
        bg.setCornerRadius(dp(16));
        bg.setStroke(Math.max(1, dp(1)), HarpyTheme.withAlpha(theme.divider, 0x2E));
        headerCard.setBackground(bg);
    }

    private void paintAppBarAndBackdrop() {
        if (pinnedBackdrop != null) {
            int topColor = theme.background;
            if (theme.backgroundColors != null && theme.backgroundColors.length > 0) {
                topColor = theme.backgroundColors[0];
            }
            pinnedBackdrop.setBackgroundColor(topColor);
        }
        int btnBg = HarpyTheme.withAlpha(theme.solidCard1, 0xCC);
        int ripple = HarpyTheme.withAlpha(theme.secondary, 0x24);
        int stroke = HarpyTheme.withAlpha(theme.divider, 0x28);
        if (backBtn != null) {
            backBtn.setBackground(HarpyButtons.rippleSurface(
                    activity, theme, btnBg, stroke, Math.max(1, dp(1)), 12, ripple));
            HarpyIcons.setColor(backIcon, theme.text);
        }
        if (searchBtn != null) {
            searchBtn.setBackground(HarpyButtons.rippleSurface(
                    activity, theme, btnBg, stroke, Math.max(1, dp(1)), 12, ripple));
            HarpyIcons.setColor(searchIcon, theme.text);
        }
        if (composeBtn != null) {
            composeBtn.setBackground(HarpyButtons.rippleSurface(
                    activity, theme, btnBg, stroke, Math.max(1, dp(1)), 12, ripple));
            HarpyIcons.setColor(composeIcon, theme.accent);
        }
        if (moreBtn != null) {
            moreBtn.setBackground(HarpyButtons.rippleSurface(
                    activity, theme, btnBg, stroke, Math.max(1, dp(1)), 12, ripple));
            HarpyIcons.setColor(moreIcon, theme.text);
        }
        if (pinnedTitleView != null) {
            pinnedTitleView.setTextColor(theme.text);
        }
    }

    private void applySpacerHeights() {
        int h = Math.max(pinnedTopHeight + tabsHeight, totalHeaderHeight);
        updateListSpacerHeight(homeSpacer, h);
        updateListSpacerHeight(mediaSpacer, h);
        if (aboutSpacer != null) {
            ViewGroup.LayoutParams lp = aboutSpacer.getLayoutParams();
            if (lp != null && lp.height != h) {
                lp.height = h;
                aboutSpacer.setLayoutParams(lp);
            }
        }
    }

    private void updateListSpacerHeight(View spacer, int heightPx) {
        if (spacer == null) return;
        ViewGroup.LayoutParams existing = spacer.getLayoutParams();
        if (existing instanceof AbsListView.LayoutParams) {
            if (existing.height != heightPx) {
                existing.height = heightPx;
                spacer.setLayoutParams(existing);
            }
        } else {
            spacer.setLayoutParams(new AbsListView.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, heightPx));
        }
    }

    private void syncCollapseFromList(AbsListView listView) {
        if (listView == null || headerOverlay == null) return;
        int first = listView.getFirstVisiblePosition();
        if (first > 0) {
            setCollapseOffset(collapseRange);
            return;
        }
        View child = listView.getChildAt(0);
        if (child == null) {
            setCollapseOffset(0);
            return;
        }
        setCollapseOffset(clamp(-child.getTop(), 0, collapseRange));
    }

    private void setCollapseOffset(int offset) {
        currentCollapseOffset = clamp(offset, 0, collapseRange);
        if (headerOverlay != null) {
            headerOverlay.setTranslationY(-currentCollapseOffset);
        }
        if (tabsBar != null) {
            int tabsTop = Math.max(pinnedTopHeight, headerContentHeight - currentCollapseOffset);
            tabsBar.setTranslationY(tabsTop);
        }
        float frac = collapseRange > 0 ? (currentCollapseOffset / (float) collapseRange) : 1f;
        float titleAlpha = collapseRange > 0 ? clamp01((frac - 0.55f) / 0.35f) : 1f;
        if (pinnedBackdrop != null) {
            float barAlpha;
            if (collapseRange <= 0) {
                barAlpha = 1f;
            } else {
                int fade = Math.max(1, dp(24));
                barAlpha = clamp01((currentCollapseOffset - (collapseRange - fade)) / (float) fade);
            }
            pinnedBackdrop.setAlpha(barAlpha);
            pinnedBackdrop.setClickable(collapseRange <= 0
                    || currentCollapseOffset >= Math.max(0, collapseRange - dp(4)));
        }
        if (pinnedTitleView != null) pinnedTitleView.setAlpha(titleAlpha);
    }

    // ---- Formatting & Utilities ----

    private HarpyIcons.Icon rankingIcon(BackendServices.CommunityRankingMode mode) {
        if (mode == BackendServices.CommunityRankingMode.RECENCY) {
            return HarpyIcons.Icon.CLOCK;
        }
        if (mode == BackendServices.CommunityRankingMode.LIKES) {
            return HarpyIcons.Icon.HEART;
        }
        return HarpyIcons.Icon.TRENDING_UP;
    }

    private HarpyIcons.Icon timeFilterIcon(BackendServices.CommunityTimeFilter filter) {
        if (filter == BackendServices.CommunityTimeFilter.ALL) {
            return HarpyIcons.Icon.CLOCK;
        }
        return HarpyIcons.Icon.CALENDAR;
    }

    private String rankingLabel(BackendServices.CommunityRankingMode mode) {
        if (mode == BackendServices.CommunityRankingMode.RECENCY) {
            return HarpyI18n.t("communities.sort_recency", "recency");
        }
        if (mode == BackendServices.CommunityRankingMode.LIKES) {
            return HarpyI18n.t("communities.sort_likes", "likes");
        }
        return HarpyI18n.t("communities.sort_relevance", "relevance");
    }

    private String timeFilterLabel(BackendServices.CommunityTimeFilter filter) {
        if (filter == BackendServices.CommunityTimeFilter.DAY) {
            return HarpyI18n.t("communities.time_day", "day");
        }
        if (filter == BackendServices.CommunityTimeFilter.WEEK) {
            return HarpyI18n.t("communities.time_week", "week");
        }
        if (filter == BackendServices.CommunityTimeFilter.MONTH) {
            return HarpyI18n.t("communities.time_month", "month");
        }
        if (filter == BackendServices.CommunityTimeFilter.YEAR) {
            return HarpyI18n.t("communities.time_year", "year");
        }
        return HarpyI18n.t("communities.time_all", "all");
    }

    private String localizedRole(String role) {
        if ("Admin".equalsIgnoreCase(role)) {
            return HarpyI18n.t("communities.role_admin", "admin");
        }
        if ("Moderator".equalsIgnoreCase(role)) {
            return HarpyI18n.t("communities.role_moderator", "moderator");
        }
        if ("Member".equalsIgnoreCase(role)) {
            return HarpyI18n.t("communities.role_member", "member");
        }
        return role.toLowerCase(Locale.US);
    }

    private String communityUrl() {
        return communityId.isEmpty() ? "" : COMMUNITY_URL_PREFIX + communityId;
    }

    private void copyToClipboard(String label, String text) {
        if (text == null || text.isEmpty()) return;
        try {
            ClipboardManager cb = (ClipboardManager) activity
                    .getSystemService(Context.CLIPBOARD_SERVICE);
            if (cb != null) {
                cb.setPrimaryClip(ClipData.newPlainText(label, text));
            }
        } catch (Throwable ignored) {
        }
    }

    private void runOnUi(final Runnable runnable) {
        if (destroyed || activity == null || activity.isFinishing() || activity.isDestroyed()) {
            return;
        }
        activity.runOnUiThread(new Runnable() {
            @Override
            public void run() {
                if (destroyed || activity.isFinishing() || activity.isDestroyed()) return;
                runnable.run();
            }
        });
    }

    private static String compactCount(long count) {
        if (count < 1000L) return Long.toString(count);
        if (count < 1000000L) {
            if (count < 10000L) {
                return String.format(Locale.US, "%.1fK", count / 1000.0);
            }
            return Math.round(count / 1000.0) + "K";
        }
        if (count < 1000000000L) {
            if (count < 10000000L) {
                return String.format(Locale.US, "%.1fM", count / 1000000.0);
            }
            return Math.round(count / 1000000.0) + "M";
        }
        return String.format(Locale.US, "%.1fB", count / 1000000000.0);
    }

    private static String safe(String s) {
        return s != null ? s : "";
    }

    private static int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }

    private static float clamp01(float value) {
        return Math.max(0f, Math.min(1f, value));
    }

    private int dp(float value) {
        return HarpySpacing.dp(activity, value);
    }
}
