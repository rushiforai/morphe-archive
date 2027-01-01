package app.ra1nify.f4t.extension.twitter;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.VelocityTracker;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.view.ViewOutlineProvider;
import android.view.animation.DecelerateInterpolator;
import android.widget.AbsListView;
import android.widget.BaseAdapter;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import app.ra1nify.f4t.extension.twitter.backend.HarpyBackend;
import app.ra1nify.f4t.extension.twitter.backend.BackendTypes;
import app.ra1nify.f4t.extension.twitter.backend.BackendServices;

/** User profile page with header, tabs, and profile actions. */
final class UserProfilePage implements HarpyPage, TweetCardView.Listener {

    interface Host {
        void onProfileBack();

        void openTweetDetail(TweetModel model);

        void openReply(TweetModel model);

        void openQuote(TweetModel model);

        void openRetweeters(TweetModel model);

        void openUserLists(String handle);

        void openUserFollowing(String handle);

        void openUserFollowers(String handle);

        default void openUserFollowersYouFollow(String handle) {
        }

        void onFilterStateChanged();

        void openAboutAccount(String handle);

        void openProfileEdit(String handle);
    }

    static final int TAB_TIMELINE = 0;
    static final int TAB_MEDIA = 1;
    private static final int TAB_MENTIONS = 2;
    private static final int TAB_PHOTOS = 3;
    private static final int TAB_REPLIES = 4;
    private static final int TAB_REPOSTS = 5;
    private static final int TAB_VIDEOS = 6;
    private static final int TAB_LIVE = 7;
    private static final int TAB_HIGHLIGHTS = 8;
    private static final int TAB_ARTICLES = 9;
    private static final int TAB_SLOT_COUNT = 10;
    private static final int[] EXTRA_TABS = {
            TAB_REPLIES, TAB_REPOSTS, TAB_HIGHLIGHTS, TAB_ARTICLES, TAB_PHOTOS, TAB_VIDEOS, TAB_LIVE
    };

    private final Activity activity;
    private final Host host;
    private final TweetModel seed;
    private final List<TweetModel> authorTweets;
    private final List<String> mediaUrls;
    private HarpyTheme theme;
    private final int topInsetPx;
    private int selectedTab;
    private int profileGeneration;
    private int initialTabId = TAB_TIMELINE;

    void setInitialTabId(int tabId) {
        initialTabId = tabId;
    }

    private View rootView;
    private FrameLayout bannerView;
    private ImageView bannerImage;
    private FrameLayout avatarRing;
    private ImageView avatarImage;
    private ImageView backView;
    private View backCard;
    private View listsCard;
    private ImageView listsBtn;
    private ImageView verifiedIcon;
    private TextView nameView;
    private TextView handleView;
    private TextView followButton;
    private LinearLayout[] tabCells;
    private ImageView[] tabIcons;
    private TextView[] tabLabels;
    private TextView descView;
    private String translatedBio = "";
    private boolean translatingBio;
    private LinearLayout metaRow;
    private TextView joinedView;
    private TextView websiteView;
    private ImageView translateBtn;
    private LinearLayout countsRow;
    private TextView followingCountView;
    private TextView followersCountView;
    private TextView followsYouView;
    private LinearLayout profileActionRow;
    private View moreCard;
    private ImageView moreBtn;
    private boolean destroyed;
    private boolean mediaTiled = true;
    private String resolvedUserId = "";
    private boolean isFollowing;
    private boolean isFollowingRequested;
    private boolean isSelfProfile;
    private boolean followingInFlight;
    private boolean followedBy;
    private boolean isMuting;
    private boolean isBlocking;
    private boolean wantRetweets = true;
    private boolean relationshipInFlight;
    private final List<TweetModel> mentionTweets = new ArrayList<>();
    private final List<TweetModel> filteredTimeline = new ArrayList<>();


    // Collapsing header + swipe pager.
    private LinearLayout collapsibleHeader;
    private FrameLayout appBarLayer;
    private View pinnedBackdrop;
    private FrameLayout tabsWrapper;
    private ProfilePager pager;
    private int[] tabIds;
    private int pinnedTopHeight;
    private int tabsHeight;
    private int expandedHeaderHeight;
    private int collapseRange;
    private int lastHeaderHeight;
    private int measuredHeaderHeight;
    private int lastCollapseOffset;
    private final ListView[] tabLists = new ListView[TAB_SLOT_COUNT];
    private final View[] tabSpacers = new View[TAB_SLOT_COUNT];
    private final TweetAdapter[] tabAdapters = new TweetAdapter[TAB_SLOT_COUNT];
    private final HarpyPullToRefreshLayout[] tabPulls =
            new HarpyPullToRefreshLayout[TAB_SLOT_COUNT];
    private final LinearLayout[] tabActionRows = new LinearLayout[TAB_SLOT_COUNT];
    private android.widget.HorizontalScrollView tabsScrollView;
    private final java.util.Map<Integer, List<TweetModel>> extraTabModels =
            new java.util.HashMap<>();
    private final boolean[] extraTabRequested = new boolean[TAB_SLOT_COUNT];
    private final boolean[] extraTabLoading = new boolean[TAB_SLOT_COUNT];
    private final boolean[] extraTabLoadError = new boolean[TAB_SLOT_COUNT];
    private final boolean[] extraTabRefreshing = new boolean[TAB_SLOT_COUNT];
    private final boolean[] extraTabLoadingMore = new boolean[TAB_SLOT_COUNT];
    private final String[] extraTabNextCursor = new String[TAB_SLOT_COUNT];
    private final int[] extraTabGeneration = new int[TAB_SLOT_COUNT];
    private final List<View> actionButtons = new ArrayList<>();
    private ImageView timelineFilterIcon;
    private ScrollView mediaScroll;
    private LinearLayout mediaContent;
    private ImageView mediaToggleIcon;

    // Per-tab request state.
    private boolean profileUserLoading;
    private boolean profileUserError;
    private String profileUserErrorDetail = "";
    private String mediaErrorDetail = "";
    private int pendingRetryTab = -1;
    private boolean timelineRequested;
    private boolean timelineLoading;
    private boolean timelineLoadError;
    private boolean timelineRefreshing;
    private String timelineNextCursor = "";
    private boolean loadingMoreTimeline;
    private boolean mediaRequested;
    private boolean mediaLoading;
    private boolean mediaLoadError;
    private boolean mediaRefreshing;
    private String mediaNextCursor = "";
    private boolean loadingMoreMedia;
    private boolean mentionsRequested;
    private boolean mentionsLoading;
    private boolean mentionsLoadError;
    private boolean mentionsRefreshing;
    private String mentionsNextCursor = "";
    private boolean loadingMoreMentions;

    UserProfilePage(Activity activity, Host host, TweetModel seed,
                    List<TweetModel> authorTweets, HarpyTheme theme, int topInsetPx) {
        this.activity = activity;
        this.host = host;
        this.seed = enrichSeed(seed);
        this.authorTweets = new ArrayList<>();
        if (authorTweets != null) {
            for (TweetModel model : authorTweets) {
                if (model != null) this.authorTweets.add(model);
            }
        }
        this.mediaUrls = dedupeMedia(this.authorTweets);
        this.theme = theme;
        this.topInsetPx = topInsetPx;
        String h = str(this.seed.authorHandle);
        UserModel cached = !h.isEmpty() ? HarpyAccount.getProfileForHandle(h) : null;
        UserModel current = HarpyAccount.getCurrentUser();
        String authorId = str(this.seed.authorId);
        this.isSelfProfile = current != null
                && ((!h.isEmpty() && h.equalsIgnoreCase(str(current.screenName)))
                || (!authorId.isEmpty() && authorId.equals(str(current.id))));
        if (cached != null) {
            if (!str(cached.id).isEmpty()) this.resolvedUserId = cached.id;
            this.isFollowing = cached.following;
            this.isFollowingRequested = cached.followingRequested;
            this.followedBy = cached.followedBy;
            this.isMuting = cached.muting;
            this.isBlocking = cached.blocking;
            this.wantRetweets = cached.wantRetweets;
        }
        if (this.resolvedUserId.isEmpty() && this.isSelfProfile && current != null
                && !str(current.id).isEmpty()) {
            this.resolvedUserId = current.id;
        }
        if (this.resolvedUserId.isEmpty()) {
            if (!authorId.isEmpty()) this.resolvedUserId = authorId;
        }
    }

    private static TweetModel enrichSeed(TweetModel input) {
        TweetModel out = input != null ? input : new TweetModel();
        String handle = str(out.authorHandle);
        UserModel cached = !handle.isEmpty() ? HarpyAccount.getProfileForHandle(handle) : null;
        if (cached == null) {
            UserModel current = HarpyAccount.getCurrentUser();
            if (current != null && !handle.isEmpty()
                    && handle.equalsIgnoreCase(str(current.screenName))) {
                cached = current;
            }
        }
        if (cached != null) {
            if (str(out.authorName).isEmpty()) out.authorName = str(cached.name);
            if (str(out.avatarUrl).isEmpty()) out.avatarUrl = str(cached.avatarUrl);
            if (str(out.authorBannerUrl).isEmpty()) out.authorBannerUrl = str(cached.bannerUrl);
            if (str(out.authorDescription).isEmpty()) out.authorDescription = str(cached.bio);
            if (out.followingCount < 0) out.followingCount = cached.followingCount;
            if (out.followersCount < 0) out.followersCount = cached.followersCount;
            out.authorVerified |= cached.verified;
            out.authorProtected |= cached.isProtected;
        }
        return out;
    }

    private static void mergeById(List<TweetModel> target, List<TweetModel> incoming) {
        java.util.Set<Long> seen = new java.util.HashSet<>();
        for (TweetModel model : target) {
            if (model.tweetId != 0) seen.add(model.tweetId);
        }
        for (TweetModel model : incoming) {
            if (model.tweetId != 0 && !seen.add(model.tweetId)) continue;
            target.add(model);
        }
        java.util.Collections.sort(target, new java.util.Comparator<TweetModel>() {
            @Override
            public int compare(TweetModel a, TweetModel b) {
                long at = a != null ? a.createdAtMs : 0L;
                long bt = b != null ? b.createdAtMs : 0L;
                if (at != bt) return Long.compare(bt, at);
                long aid = a != null ? a.tweetId : 0L;
                long bid = b != null ? b.tweetId : 0L;
                return Long.compare(bid, aid);
            }
        });
    }

    private static String compactCount(long count) {
        if (count < 1000) return Long.toString(count);
        if (count < 1000000) {
            if (count < 10000) {
                return String.format(java.util.Locale.US, "%.1fK", count / 1000.0);
            }
            return Math.round(count / 1000.0) + "K";
        }
        if (count < 1000000000L) {
            if (count < 10000000L) {
                return String.format(java.util.Locale.US, "%.1fM", count / 1000000.0);
            }
            return Math.round(count / 1000000.0) + "M";
        }
        return String.format(java.util.Locale.US, "%.1fB", count / 1000000000.0);
    }

    private static List<String> dedupeMedia(List<TweetModel> models) {
        LinkedHashSet<String> urls = new LinkedHashSet<>();
        for (TweetModel model : models) {
            for (String url : model.mediaUrls) {
                if (url != null && !url.isEmpty()) urls.add(url);
            }
        }
        return new ArrayList<>(urls);
    }

    @Override
    public View onCreateView() {
        if (rootView != null) return rootView;
        List<Integer> tabs = new ArrayList<>();
        tabs.add(TAB_TIMELINE);
        tabs.add(TAB_REPLIES);
        tabs.add(TAB_REPOSTS);
        tabs.add(TAB_MEDIA);
        tabs.add(TAB_PHOTOS);
        tabs.add(TAB_VIDEOS);
        tabs.add(TAB_LIVE);
        tabs.add(TAB_HIGHLIGHTS);
        tabs.add(TAB_ARTICLES);
        if (isSelfProfile) tabs.add(TAB_MENTIONS);
        tabIds = new int[tabs.size()];
        for (int i = 0; i < tabs.size(); i++) tabIds[i] = tabs.get(i);
        int initialIndex = pageIndexForTab(initialTabId);
        if (initialIndex >= 0) selectedTab = initialIndex;
        pinnedTopHeight = topInsetPx + dp(56);
        tabsHeight = dp(52);

        final FrameLayout root = new FrameLayout(activity);

        collapsibleHeader = new LinearLayout(activity);
        collapsibleHeader.setOrientation(LinearLayout.VERTICAL);
        collapsibleHeader.setClipChildren(false);
        collapsibleHeader.setClipToPadding(false);

        View topSpacer = new View(activity);
        topSpacer.setLayoutParams(new LinearLayout.LayoutParams(-1, topInsetPx));
        collapsibleHeader.addView(topSpacer);

        bannerView = new FrameLayout(activity);
        paintBanner(theme);
        bannerImage = new ImageView(activity);
        bannerImage.setScaleType(ImageView.ScaleType.CENTER_CROP);
        bannerView.addView(bannerImage, new FrameLayout.LayoutParams(-1, -1));
        if (str(seed.authorBannerUrl).isEmpty()) {
            bannerImage.setVisibility(View.GONE);
        }
        collapsibleHeader.addView(bannerView,
                new LinearLayout.LayoutParams(-1, computeBannerHeight()));

        LinearLayout column = new LinearLayout(activity);
        column.setOrientation(LinearLayout.VERTICAL);
        column.setPadding(dp(16), 0, dp(16), dp(12));
        column.setClipChildren(false);
        column.setClipToPadding(false);
        collapsibleHeader.addView(column, new LinearLayout.LayoutParams(-1, -2));

        column.addView(buildAvatarRow());

        LinearLayout nameRow = new LinearLayout(activity);
        nameRow.setOrientation(LinearLayout.HORIZONTAL);
        nameRow.setGravity(Gravity.CENTER_VERTICAL);
        nameView = new TextView(activity);
        nameView.setTextSize(20);
        nameView.setTypeface(Fonts.comfortaa(activity, false));
        nameView.setTextColor(theme.text);
        nameView.setSingleLine(true);
        nameView.setEllipsize(TextUtils.TruncateAt.END);
        nameRow.addView(nameView, new LinearLayout.LayoutParams(-2, -2));
        verifiedIcon = HarpyIcons.create(activity, HarpyIcons.Icon.VERIFIED,
                dp(16), theme.accent);
        LinearLayout.LayoutParams verifiedParams = new LinearLayout.LayoutParams(dp(16), dp(16));
        verifiedParams.leftMargin = dp(4);
        verifiedIcon.setLayoutParams(verifiedParams);
        verifiedIcon.setVisibility(seed.authorVerified ? View.VISIBLE : View.GONE);
        nameRow.addView(verifiedIcon);
        LinearLayout.LayoutParams nameParams =
                new LinearLayout.LayoutParams(-1, -2);
        nameParams.topMargin = dp(12);
        column.addView(nameRow, nameParams);

        handleView = new TextView(activity);
        handleView.setTextSize(16);
        handleView.setTypeface(Fonts.comfortaaLight(activity));
        handleView.setTextColor(theme.text);
        handleView.setSingleLine(true);
        handleView.setEllipsize(TextUtils.TruncateAt.END);
        handleView.setOnLongClickListener(new View.OnLongClickListener() {
            @Override
            public boolean onLongClick(View v) {
                String h = str(seed.authorHandle);
                if (h.isEmpty()) return false;
                try {
                    android.content.ClipboardManager clipboard =
                            (android.content.ClipboardManager) activity
                                    .getSystemService(activity.CLIPBOARD_SERVICE);
                    if (clipboard != null) {
                        clipboard.setPrimaryClip(android.content.ClipData.newPlainText("handle", h));
                    }
                } catch (Throwable ignored) {
                }
                v.performHapticFeedback(android.view.HapticFeedbackConstants.KEYBOARD_TAP);
                HarpyToast.show(activity, theme,
                        HarpyI18n.t("profile.handle_copied", "handle copied"),
                        false);
                return true;
            }
        });
        LinearLayout.LayoutParams handleParams =
                new LinearLayout.LayoutParams(-1, -2);
        handleParams.topMargin = dp(2);
        column.addView(handleView, handleParams);

        followsYouView = new TextView(activity);
        followsYouView.setText(HarpyI18n.t("profile.follows_you", "follows you"));
        followsYouView.setTextSize(13);
        followsYouView.setTypeface(Fonts.comfortaaLight(activity));
        followsYouView.setTextColor(theme.subtext);
        followsYouView.setVisibility(followedBy ? View.VISIBLE : View.GONE);
        LinearLayout.LayoutParams followsParams =
                new LinearLayout.LayoutParams(-1, -2);
        followsParams.topMargin = dp(2);
        column.addView(followsYouView, followsParams);

        descView = new TextView(activity);
        descView.setTextSize(14 + theme.fontDelta);
        descView.setTypeface(Fonts.openSans(activity, false));
        descView.setTextColor(theme.text);
        descView.setLineSpacing(0f, 1.2f);
        LinearLayout.LayoutParams descParams =
                new LinearLayout.LayoutParams(-1, -2);
        descParams.topMargin = dp(10);
        column.addView(descView, descParams);

        metaRow = new LinearLayout(activity);
        metaRow.setOrientation(LinearLayout.HORIZONTAL);
        metaRow.setGravity(Gravity.TOP);
        LinearLayout metaTexts = new LinearLayout(activity);
        metaTexts.setOrientation(LinearLayout.VERTICAL);
        joinedView = buildMetaLine(HarpyIcons.Icon.CALENDAR);
        metaTexts.addView((View) joinedView.getParent(),
                new LinearLayout.LayoutParams(-1, -2));
        websiteView = buildMetaLine(HarpyIcons.Icon.LINK);
        LinearLayout.LayoutParams webParams = new LinearLayout.LayoutParams(-1, -2);
        webParams.topMargin = dp(4);
        metaTexts.addView((View) websiteView.getParent(), webParams);
        metaRow.addView(metaTexts, new LinearLayout.LayoutParams(0, -2, 1f));
        translateBtn = HarpyIcons.create(activity, HarpyIcons.Icon.TRANSLATE,
                dp(20), theme.text);
        translateBtn.setPadding(dp(8), dp(8), dp(8), dp(8));
        translateBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (!translatedBio.isEmpty()) {
                    translatedBio = "";
                    if (descView != null) descView.setText(str(seed.authorDescription));
                    if (translateBtn != null) HarpyIcons.setColor(translateBtn, theme.text);
                    return;
                }
                final String bio = str(seed.authorDescription).trim();
                if (bio.isEmpty() || translatingBio) return;
                translatingBio = true;
                Translator.translateText(bio, new BackendTypes.Callback<BackendTypes.TranslationResult>() {
                    @Override
                    public void onSuccess(final BackendTypes.TranslationResult result) {
                                if (destroyed) return;
                                activity.runOnUiThread(new Runnable() {
                                    @Override
                                    public void run() {
                                        translatingBio = false;
                                        if (destroyed) return;
                                        if (result != null && result.handledExternally) return;
                                        if (result != null && !result.text.isEmpty()) {
                                            translatedBio = result.text;
                                            if (descView != null) {
                                                String src = result.sourceLanguage != null
                                                        && !result.sourceLanguage.isEmpty()
                                                        ? result.sourceLanguage
                                                        : HarpyI18n.t("tweet.unknown_language",
                                                                "unknown");
                                                String label = HarpyI18n.tf("tweet.translated_from",
                                                        "translated from %s", src);
                                                descView.setText(bio + "\n\n" + label + "\n"
                                                        + translatedBio);
                                            }
                                            if (translateBtn != null) {
                                                HarpyIcons.setColor(translateBtn, theme.translate);
                                            }
                                        } else {
                                            HarpyToast.show(activity, theme,
                                                    HarpyI18n.t("profile.bio_translate_unavailable",
                                                            "bio translation unavailable"),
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
                                        translatingBio = false;
                                        if (destroyed) return;
                                        if (result != null && result.handledExternally) return;
                                        if (result != null && !result.text.isEmpty()) {
                                            translatedBio = result.text;
                                            if (descView != null) {
                                                String src = result.sourceLanguage != null
                                                        && !result.sourceLanguage.isEmpty()
                                                        ? result.sourceLanguage
                                                        : HarpyI18n.t("tweet.unknown_language",
                                                                "unknown");
                                                String label = HarpyI18n.tf("tweet.translated_from",
                                                        "translated from %s", src);
                                                descView.setText(bio + "\n\n" + label + "\n"
                                                        + translatedBio);
                                            }
                                            if (translateBtn != null) {
                                                HarpyIcons.setColor(translateBtn, theme.translate);
                                            }
                                        } else {
                                            HarpyToast.show(activity, theme,
                                                    HarpyI18n.t("profile.bio_translate_unavailable",
                                                            "bio translation unavailable"),
                                                    false);
                                        }
                                    }
                                });
                            
                    }
                });
            }
        });
        HarpyA11y.button(translateBtn, HarpyI18n.t("profile.translate_bio",
                "translate bio"));
        metaRow.addView(translateBtn, new LinearLayout.LayoutParams(dp(40), dp(40)));
        LinearLayout.LayoutParams metaParams = new LinearLayout.LayoutParams(-1, -2);
        metaParams.topMargin = dp(8);
        column.addView(metaRow, metaParams);

        countsRow = new LinearLayout(activity);
        countsRow.setOrientation(LinearLayout.HORIZONTAL);
        countsRow.setGravity(Gravity.CENTER_VERTICAL);
        followingCountView = new TextView(activity);
        followingCountView.setTextSize(16 + theme.fontDelta);
        followingCountView.setTypeface(Fonts.comfortaaLight(activity));
        followingCountView.setTextColor(theme.text);
        if (!str(seed.authorHandle).isEmpty()) {
            followingCountView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    host.openUserFollowing(str(seed.authorHandle));
                }
            });
        }
        countsRow.addView(followingCountView);
        View countsSpacer = new View(activity);
        countsRow.addView(countsSpacer, new LinearLayout.LayoutParams(0, 1, 1f));
        followersCountView = new TextView(activity);
        followersCountView.setTextSize(16 + theme.fontDelta);
        followersCountView.setTypeface(Fonts.comfortaaLight(activity));
        followersCountView.setTextColor(theme.text);
        if (!str(seed.authorHandle).isEmpty()) {
            followersCountView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    host.openUserFollowers(str(seed.authorHandle));
                }
            });
        }
        countsRow.addView(followersCountView);
        LinearLayout.LayoutParams countsParams =
                new LinearLayout.LayoutParams(-1, -2);
        countsParams.topMargin = dp(12);
        column.addView(countsRow, countsParams);

        if (!str(seed.authorHandle).isEmpty()) {
            LinearLayout mutualRow = new LinearLayout(activity);
            mutualRow.setOrientation(LinearLayout.HORIZONTAL);
            mutualRow.setGravity(Gravity.CENTER_VERTICAL);
            mutualRow.setPadding(dp(12), dp(8), dp(12), dp(8));
            GradientDrawable mutualBg = new GradientDrawable();
            mutualBg.setColor(theme.card);
            mutualBg.setCornerRadius(dp(10));
            mutualRow.setBackground(mutualBg);
            ImageView mutualIcon = HarpyIcons.create(activity, HarpyIcons.Icon.PERSON,
                    dp(16), theme.primary);
            mutualRow.addView(mutualIcon, new LinearLayout.LayoutParams(dp(16), dp(16)));
            TextView mutualLabel = new TextView(activity);
            mutualLabel.setText(HarpyI18n.t("profile.followers_you_follow",
                    "followers you follow"));
            mutualLabel.setTextSize(13 + theme.fontDelta);
            mutualLabel.setTypeface(Fonts.comfortaa(activity, false));
            mutualLabel.setTextColor(theme.text);
            LinearLayout.LayoutParams mlp = new LinearLayout.LayoutParams(0, -2, 1f);
            mlp.leftMargin = dp(8);
            mutualRow.addView(mutualLabel, mlp);
            ImageView mutualChevron = HarpyIcons.create(activity, HarpyIcons.Icon.BACK_CHEVRON,
                    dp(16), theme.subtext);
            mutualChevron.setRotation(180f);
            mutualRow.addView(mutualChevron, new LinearLayout.LayoutParams(dp(16), dp(16)));
            mutualRow.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    host.openUserFollowersYouFollow(str(seed.authorHandle));
                }
            });
            LinearLayout.LayoutParams mutualLp = new LinearLayout.LayoutParams(-1, -2);
            mutualLp.topMargin = dp(10);
            column.addView(mutualRow, mutualLp);
        }

        android.widget.HorizontalScrollView actionScroll =
                new android.widget.HorizontalScrollView(activity);
        actionScroll.setHorizontalScrollBarEnabled(false);
        actionScroll.setOverScrollMode(View.OVER_SCROLL_NEVER);
        profileActionRow = new LinearLayout(activity);
        profileActionRow.setOrientation(LinearLayout.HORIZONTAL);
        profileActionRow.setGravity(Gravity.CENTER_VERTICAL);
        actionScroll.addView(profileActionRow, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.WRAP_CONTENT,
                FrameLayout.LayoutParams.WRAP_CONTENT));
        LinearLayout.LayoutParams actionRowParams =
                new LinearLayout.LayoutParams(-1, -2);
        actionRowParams.topMargin = dp(10);
        column.addView(actionScroll, actionRowParams);
        bindProfileActionRow();

        bindProfileHeaderFields();

        // Pinned app bar buttons.
        appBarLayer = new FrameLayout(activity);
        FrameLayout backCardView = new FrameLayout(activity);
        backCard = backCardView;
        GradientDrawable backBg = new GradientDrawable();
        backBg.setColor(HarpyTheme.withAlpha(theme.card, 0xE6));
        backBg.setCornerRadius(dp(12));
        backCardView.setBackground(backBg);
        backView = HarpyIcons.create(activity, HarpyIcons.Icon.BACK_CHEVRON,
                dp(20), theme.text);
        backCardView.addView(backView, new FrameLayout.LayoutParams(dp(20), dp(20),
                Gravity.CENTER));
        backCardView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                host.onProfileBack();
            }
        });
        HarpyA11y.button(backCardView, HarpyI18n.t("common.back", "back"));
        FrameLayout.LayoutParams backParams = new FrameLayout.LayoutParams(dp(40), dp(40));
        backParams.gravity = Gravity.TOP | Gravity.START;
        backParams.leftMargin = dp(12);
        backParams.topMargin = topInsetPx + dp(12);
        appBarLayer.addView(backCardView, backParams);

        final String handleForLists = str(seed.authorHandle);
        if (!handleForLists.isEmpty()) {
            FrameLayout listCard = new FrameLayout(activity);
            listsCard = listCard;
            GradientDrawable listBg = new GradientDrawable();
            listBg.setColor(HarpyTheme.withAlpha(theme.card, 0xE6));
            listBg.setCornerRadius(dp(12));
            listCard.setBackground(listBg);
            listsBtn = HarpyIcons.create(activity, HarpyIcons.Icon.LIST_BULLET,
                    dp(20), theme.text);
            listCard.addView(listsBtn, new FrameLayout.LayoutParams(dp(20), dp(20),
                    Gravity.CENTER));
            listCard.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    host.openUserLists(handleForLists);
                }
            });
            HarpyA11y.button(listCard, HarpyI18n.t("profile.lists", "lists"));
            FrameLayout.LayoutParams listParams =
                    new FrameLayout.LayoutParams(dp(40), dp(40));
            listParams.gravity = Gravity.TOP | Gravity.END;
            listParams.rightMargin = isSelfProfile ? dp(12) : dp(60);
            listParams.topMargin = topInsetPx + dp(12);
            appBarLayer.addView(listCard, listParams);
        }
        if (!isSelfProfile) {
            FrameLayout moreCardView = new FrameLayout(activity);
            moreCard = moreCardView;
            GradientDrawable moreBg = new GradientDrawable();
            moreBg.setColor(HarpyTheme.withAlpha(theme.card, 0xE6));
            moreBg.setCornerRadius(dp(12));
            moreCardView.setBackground(moreBg);
            moreBtn = HarpyIcons.create(activity, HarpyIcons.Icon.ELLIPSIS_VERTICAL,
                    dp(20), theme.text);
            moreCardView.addView(moreBtn, new FrameLayout.LayoutParams(dp(20), dp(20),
                    Gravity.CENTER));
            moreCardView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    showProfileMenu();
                }
            });
            HarpyA11y.button(moreCardView, HarpyI18n.t("action.more", "more actions"));
            FrameLayout.LayoutParams moreParams =
                    new FrameLayout.LayoutParams(dp(40), dp(40));
            moreParams.gravity = Gravity.TOP | Gravity.END;
            moreParams.rightMargin = dp(12);
            moreParams.topMargin = topInsetPx + dp(12);
            appBarLayer.addView(moreCardView, moreParams);
        }

        pinnedBackdrop = new View(activity);
        tabsWrapper = new FrameLayout(activity);
        tabsScrollView = new android.widget.HorizontalScrollView(activity);
        tabsScrollView.setHorizontalScrollBarEnabled(false);
        tabsScrollView.setOverScrollMode(View.OVER_SCROLL_NEVER);
        tabsScrollView.setFillViewport(false);
        tabsScrollView.setClipToPadding(false);
        tabsScrollView.setPadding(dp(16), 0, dp(16), 0);
        View tabsRow = buildTabsRow();
        tabsScrollView.addView(tabsRow, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.WRAP_CONTENT,
                FrameLayout.LayoutParams.MATCH_PARENT));
        tabsWrapper.addView(tabsScrollView, new FrameLayout.LayoutParams(-1, dp(40),
                Gravity.CENTER_VERTICAL));

        pager = new ProfilePager(activity);
        pager.setListener(new ProfilePager.Listener() {
            @Override
            public void onPageSelected(int index) {
                handlePagerSelected(index);
            }
        });
        for (int i = 0; i < tabIds.length; i++) {
            int tabId = tabIds[i];
            if (tabId == TAB_MEDIA) {
                pager.addPage(createMediaPage());
            } else {
                pager.addPage(createListTabPage(tabId));
            }
        }
        if (selectedTab > 0) selectTab(selectedTab, false);

        root.addView(pager, new FrameLayout.LayoutParams(-1, -1));
        root.addView(collapsibleHeader, new FrameLayout.LayoutParams(-1, -2));
        root.addView(pinnedBackdrop,
                new FrameLayout.LayoutParams(-1, pinnedTopHeight + tabsHeight));
        root.addView(appBarLayer, new FrameLayout.LayoutParams(-1, pinnedTopHeight));
        root.addView(tabsWrapper, new FrameLayout.LayoutParams(-1, tabsHeight));

        paintPinnedBackdrop(theme);
        int screenWidth = HarpyLayout.pageContentWidthPx(activity);
        if (screenWidth <= 0) screenWidth = HarpyLayout.windowWidthPx(activity);
        collapsibleHeader.measure(
                View.MeasureSpec.makeMeasureSpec(screenWidth, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED));
        measuredHeaderHeight = collapsibleHeader.getMeasuredHeight();
        updateHeaderGeometry();
        collapsibleHeader.addOnLayoutChangeListener(new View.OnLayoutChangeListener() {
            @Override
            public void onLayoutChange(View v, int left, int top, int right, int bottom,
                                       int oldLeft, int oldTop, int oldRight, int oldBottom) {
                final int height = bottom - top;
                if (height > 0 && height != measuredHeaderHeight) {
                    measuredHeaderHeight = height;
                    v.post(new Runnable() {
                        @Override
                        public void run() {
                            if (!destroyed) updateHeaderGeometry();
                        }
                    });
                }
            }
        });
        refreshTabs();
        updateAllTabStates();

        final String handle = str(seed.authorHandle);
        if (HarpyBackend.isReady()) {
            if (!handle.isEmpty()) {
                boolean needsUserInfo = resolvedUserId.isEmpty()
                        || seed.followingCount < 0
                        || str(seed.authorDescription).isEmpty();
                if (needsUserInfo) loadProfileUserInfo(handle);
                if (!resolvedUserId.isEmpty()) ensureTabLoaded(activeTabId());
            } else if (!resolvedUserId.isEmpty()) {
                loadProfileUserInfoById(resolvedUserId);
            }
        }
        updateAllTabStates();

        rootView = root;
        root.post(new Runnable() {
            @Override
            public void run() {
                if (!destroyed) updateHeaderGeometry();
            }
        });
        applyCollapse(0);
        return rootView;
    }

    private int computeBannerHeight() {
        int width = HarpyLayout.pageContentWidthPx(activity);
        int height = HarpyLayout.windowHeightPx(activity);
        int expanded = (int) Math.min(width / 3f, height * 0.25f) - topInsetPx;
        return Math.max(dp(96), expanded);
    }

    private TextView buildMetaLine(HarpyIcons.Icon iconKind) {
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        ImageView icon = HarpyIcons.create(activity, iconKind, dp(16), theme.subtext);
        row.addView(icon, new LinearLayout.LayoutParams(dp(16), dp(16)));
        TextView text = new TextView(activity);
        text.setTextSize(13 + theme.fontDelta);
        text.setTypeface(Fonts.openSans(activity, false));
        text.setTextColor(theme.subtext);
        text.setSingleLine(true);
        text.setEllipsize(TextUtils.TruncateAt.END);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, -2, 1f);
        lp.leftMargin = dp(8);
        row.addView(text, lp);
        text.setTag(icon);
        row.setTag(text);
        return text;
    }

    private void loadProfileUserInfo(final String handle) {
        if (handle == null || handle.isEmpty() || !HarpyBackend.isReady()) return;
        final int generation = ++profileGeneration;
        profileUserLoading = true;
        profileUserError = false;
        updateAllTabStates();
        HarpyBackend.get().users().fetchByScreenName(handle,
                profileUserCallback(generation));
    }

    private void loadProfileUserInfoById(final String userId) {
        if (userId == null || userId.isEmpty() || !HarpyBackend.isReady()) return;
        final int generation = ++profileGeneration;
        profileUserLoading = true;
        profileUserError = false;
        updateAllTabStates();
        HarpyBackend.get().users().fetchByUserId(userId,
                profileUserCallback(generation));
    }

    private BackendTypes.Callback<UserModel> profileUserCallback(final int generation) {
        return new BackendTypes.Callback<UserModel>() {
            @Override
            public void onSuccess(final UserModel user) {
                if (destroyed || generation != profileGeneration) return;
                activity.runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        if (destroyed || generation != profileGeneration) return;
                        profileUserLoading = false;
                        if (user == null) {
                            profileUserError = true;
                            pendingRetryTab = -1;
                            updateAllTabStates();
                            return;
                        }
                        HarpyAccount.cacheProfile(user);
                        profileUserError = false;
                        applyFetchedUser(user);
                        int targetTab = pendingRetryTab;
                        pendingRetryTab = -1;
                        if (!resolvedUserId.isEmpty()) {
                            int tab = targetTab != -1 ? targetTab : activeTabId();
                            ensureTabLoaded(tab);
                        }
                        updateAllTabStates();
                    }
                });
            }

            @Override
            public void onError(final BackendTypes.Error err) {
                if (destroyed || generation != profileGeneration) return;
                activity.runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        if (destroyed || generation != profileGeneration) return;
                        profileUserLoading = false;
                        profileUserError = true;
                        profileUserErrorDetail = ErrorRetryView.formatError("UserProfilePage", err);
                        pendingRetryTab = -1;
                        updateAllTabStates();
                    }
                });
            }
        };
    }

    private void ensureTabLoaded(int tabId) {
        if (destroyed) return;
        if (resolvedUserId.isEmpty()) {
            if (!profileUserLoading && !profileUserError) {
                String handle = str(seed.authorHandle);
                if (!handle.isEmpty() && HarpyBackend.isReady()) {
                    loadProfileUserInfo(handle);
                } else if (!str(seed.authorId).isEmpty() && HarpyBackend.isReady()) {
                    loadProfileUserInfoById(str(seed.authorId));
                }
            }
            updateTabState(tabId);
            return;
        }
        if (!HarpyBackend.isReady()) {
            updateTabState(tabId);
            return;
        }
        if (tabId == TAB_TIMELINE) {
            if (!timelineRequested && !timelineLoading && !timelineLoadError) {
                loadTimelinePage(false);
            }
        } else if (tabId == TAB_MEDIA) {
            if (!mediaRequested && !mediaLoading && !mediaLoadError) {
                loadMediaPage(false);
            }
        } else if (tabId == TAB_MENTIONS && isSelfProfile) {
            if (!mentionsRequested && !mentionsLoading && !mentionsLoadError) {
                loadMentionsPage(false);
            }
        } else if (isExtraTab(tabId)) {
            if (!extraTabRequested[tabId] && !extraTabLoading[tabId]
                    && !extraTabLoadError[tabId]) {
                loadExtraTab(tabId, false);
            }
        }
        updateTabState(tabId);
    }

    private void retryTab(final int tabId) {
        if (resolvedUserId.isEmpty()) {
            String handle = str(seed.authorHandle);
            if (!handle.isEmpty() && HarpyBackend.isReady()) {
                pendingRetryTab = tabId;
                profileUserError = false;
                loadProfileUserInfo(handle);
                return;
            }
            String userId = str(seed.authorId);
            if (!userId.isEmpty() && HarpyBackend.isReady()) {
                pendingRetryTab = tabId;
                profileUserError = false;
                loadProfileUserInfoById(userId);
                return;
            }
        }
        refreshTab(tabId);
    }

    private void refreshTab(int tabId) {
        if (destroyed) return;
        if (resolvedUserId.isEmpty()) {
            retryTab(tabId);
            return;
        }
        if (!HarpyBackend.isReady()) return;
        if (tabId == TAB_TIMELINE) {
            loadTimelinePage(true);
        } else if (tabId == TAB_MEDIA) {
            loadMediaPage(true);
        } else if (tabId == TAB_MENTIONS && isSelfProfile) {
            loadMentionsPage(true);
        } else if (isExtraTab(tabId)) {
            loadExtraTab(tabId, true);
        }
    }

    private void loadTimelinePage(final boolean refresh) {
        final int generation = ++profileGeneration;
        if (resolvedUserId.isEmpty() || !HarpyBackend.isReady()) {
            stopTimelinePull();
            updateTimelineTabState();
            return;
        }
        if (refresh) {
            if (timelineRefreshing || timelineLoading) return;
        } else if (timelineRequested || timelineLoading) {
            return;
        }
        timelineRequested = true;
        timelineLoadError = false;
        timelineRefreshing = refresh;
        timelineLoading = authorTweets.isEmpty();
        if (refresh && tabPulls[TAB_TIMELINE] != null
                && !authorTweets.isEmpty()) {
            tabPulls[TAB_TIMELINE].setRefreshing(true);
        }
        updateTimelineTabState();
        HarpyBackend.get().timelines().fetchTimeline(BackendServices.TimelineKind.USER_TWEETS, resolvedUserId, null, new BackendTypes.Callback<BackendTypes.PageResult<TweetModel>>() {
                    @Override
                    public void onSuccess(final BackendTypes.PageResult<TweetModel> page) {
                        if (destroyed || generation != profileGeneration) return;
                        activity.runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                if (destroyed || generation != profileGeneration) return;
                                timelineLoading = false;
                                timelineRefreshing = false;
                                stopTimelinePull();
                                if (false || false) {
                                    timelineLoadError = true;
                                    if (authorTweets.isEmpty()) timelineRequested = false;
                                    if (refresh && !authorTweets.isEmpty()) {
                                        showActionError();
                                    }
                                    updateTimelineTabState();
                                    return;
                                }
                                timelineLoadError = false;
                                timelineNextCursor = page.bottomCursor;
                                if (refresh) authorTweets.clear();
                                mergeById(authorTweets, page.items);
                                for (String url : dedupeMedia(page.items)) {
                                    if (!mediaUrls.contains(url)) mediaUrls.add(url);
                                }
                                updateTimelineTabState();
                                if (activeTabId() == TAB_MEDIA
                                        && mediaContent != null) {
                                    rebuildMediaContent();
                                }
                            }
                        });
                    
                    }

                    @Override
                    public void onError(BackendTypes.Error err) {
                        if (destroyed || generation != profileGeneration) return;
                        activity.runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                if (destroyed || generation != profileGeneration) return;
                                timelineLoading = false;
                                timelineRefreshing = false;
                                stopTimelinePull();
                                if (true || true) {
                                    timelineLoadError = true;
                                    if (authorTweets.isEmpty()) timelineRequested = false;
                                    if (refresh && !authorTweets.isEmpty()) {
                                        showActionError();
                                    }
                                    updateTimelineTabState();
                                    return;
                                }
                                timelineLoadError = false;
                                timelineNextCursor = "";
                                if (refresh) authorTweets.clear();
                                mergeById(authorTweets, java.util.Collections.<TweetModel>emptyList());
                                for (String url : dedupeMedia(java.util.Collections.<TweetModel>emptyList())) {
                                    if (!mediaUrls.contains(url)) mediaUrls.add(url);
                                }
                                updateTimelineTabState();
                                if (activeTabId() == TAB_MEDIA
                                        && mediaContent != null) {
                                    rebuildMediaContent();
                                }
                            }
                        });
                    
                    }
                });
    }

    private void loadMediaPage(final boolean refresh) {
        final int generation = ++profileGeneration;
        if (resolvedUserId.isEmpty() || !HarpyBackend.isReady()) {
            updateMediaTabState();
            return;
        }
        if (refresh) {
            if (mediaRefreshing) return;
        } else if (mediaRequested || mediaLoading) {
            return;
        }
        mediaRequested = true;
        mediaLoadError = false;
        mediaRefreshing = refresh;
        mediaLoading = mediaUrls.isEmpty();
        rebuildMediaContent();
        HarpyBackend.get().timelines().fetchTimeline(BackendServices.TimelineKind.USER_MEDIA, resolvedUserId, null, new BackendTypes.Callback<BackendTypes.PageResult<TweetModel>>() {
                    @Override
                    public void onSuccess(final BackendTypes.PageResult<TweetModel> page) {
                        if (destroyed || generation != profileGeneration) return;
                        activity.runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                if (destroyed || generation != profileGeneration) return;
                                mediaLoading = false;
                                mediaRefreshing = false;
                                if (false || false) {
                                    mediaLoadError = true;
                                    if (mediaUrls.isEmpty()) mediaRequested = false;
                                    if (refresh && !mediaUrls.isEmpty()) {
                                        showActionError();
                                    }
                                    rebuildMediaContent();
                                    return;
                                }
                                mediaLoadError = false;
                                mediaNextCursor = page.bottomCursor;
                                if (refresh) mediaUrls.clear();
                                for (String url : dedupeMedia(page.items)) {
                                    if (!mediaUrls.contains(url)) mediaUrls.add(url);
                                }
                                rebuildMediaContent();
                            }
                        });
                    
                    }

                    @Override
                    public void onError(final BackendTypes.Error err) {
                        if (destroyed || generation != profileGeneration) return;
                        activity.runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                if (destroyed || generation != profileGeneration) return;
                                mediaLoading = false;
                                mediaRefreshing = false;
                                mediaLoadError = true;
                                mediaErrorDetail = ErrorRetryView.formatError("UserProfilePage", err);
                                if (mediaUrls.isEmpty()) mediaRequested = false;
                                if (refresh && !mediaUrls.isEmpty()) {
                                    showActionError();
                                }
                                rebuildMediaContent();
                            }
                        });
                    
                    }
                });
    }

    private void loadMentionsPage(final boolean refresh) {
        final int generation = ++profileGeneration;
        final String handle = str(seed.authorHandle);
        if (!isSelfProfile || handle.isEmpty() || !HarpyBackend.isReady()) {
            stopMentionsPull();
            updateMentionsTabState();
            return;
        }
        if (refresh) {
            if (mentionsRefreshing) return;
        } else if (mentionsRequested || mentionsLoading) {
            return;
        }
        mentionsRequested = true;
        mentionsLoadError = false;
        mentionsRefreshing = refresh;
        mentionsLoading = mentionTweets.isEmpty();
        if (refresh && tabPulls[TAB_MENTIONS] != null && !mentionTweets.isEmpty()) {
            tabPulls[TAB_MENTIONS].setRefreshing(true);
        }
        updateMentionsTabState();
        HarpyBackend.get().search().searchTweets("@" + handle, ("Top".equalsIgnoreCase("Latest") ? BackendServices.SearchProduct.TOP : "Media".equalsIgnoreCase("Latest") ? BackendServices.SearchProduct.MEDIA : "People".equalsIgnoreCase("Latest") ? BackendServices.SearchProduct.PEOPLE : BackendServices.SearchProduct.LATEST), null, new BackendTypes.Callback<BackendTypes.PageResult<TweetModel>>() {
                    @Override
                    public void onSuccess(final BackendTypes.PageResult<TweetModel> page) {
                        if (destroyed || generation != profileGeneration) return;
                        activity.runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                if (destroyed || generation != profileGeneration) return;
                                mentionsLoading = false;
                                mentionsRefreshing = false;
                                stopMentionsPull();
                                if (false || false) {
                                    mentionsLoadError = true;
                                    if (mentionTweets.isEmpty()) mentionsRequested = false;
                                    if (refresh && !mentionTweets.isEmpty()) {
                                        showActionError();
                                    }
                                    updateMentionsTabState();
                                    return;
                                }
                                mentionsLoadError = false;
                                mentionsNextCursor = page.bottomCursor;
                                if (refresh) mentionTweets.clear();
                                mergeById(mentionTweets, page.items);
                                updateMentionsTabState();
                            }
                        });
                    
                    }

                    @Override
                    public void onError(BackendTypes.Error err) {
                        if (destroyed || generation != profileGeneration) return;
                        activity.runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                if (destroyed || generation != profileGeneration) return;
                                mentionsLoading = false;
                                mentionsRefreshing = false;
                                stopMentionsPull();
                                if (true || true) {
                                    mentionsLoadError = true;
                                    if (mentionTweets.isEmpty()) mentionsRequested = false;
                                    if (refresh && !mentionTweets.isEmpty()) {
                                        showActionError();
                                    }
                                    updateMentionsTabState();
                                    return;
                                }
                                mentionsLoadError = false;
                                mentionsNextCursor = "";
                                if (refresh) mentionTweets.clear();
                                mergeById(mentionTweets, java.util.Collections.<TweetModel>emptyList());
                                updateMentionsTabState();
                            }
                        });
                    
                    }
                });
    }

    private void loadMoreForTab(int tabId) {
        if (tabId == TAB_TIMELINE) {
            loadMoreTimeline();
        } else if (tabId == TAB_MEDIA) {
            loadMoreMedia();
        } else if (tabId == TAB_MENTIONS) {
            loadMoreMentions();
        } else if (isExtraTab(tabId)) {
            loadMoreExtra(tabId);
        }
    }

    private void loadMoreTimeline() {
        if (loadingMoreTimeline || timelineNextCursor == null
                || timelineNextCursor.isEmpty() || resolvedUserId.isEmpty()
                || !HarpyBackend.isReady()) {
            return;
        }
        loadingMoreTimeline = true;
        HarpyBackend.get().timelines().fetchTimeline(BackendServices.TimelineKind.USER_TWEETS, resolvedUserId, timelineNextCursor, new BackendTypes.Callback<BackendTypes.PageResult<TweetModel>>() {
                    @Override
                    public void onSuccess(final BackendTypes.PageResult<TweetModel> page) {
                        if (destroyed) return;
                        activity.runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                loadingMoreTimeline = false;
                                if (destroyed || false || false) return;
                                timelineNextCursor = page.bottomCursor;
                                if (!page.items.isEmpty()) {
                                    mergeById(authorTweets, page.items);
                                    for (String url : dedupeMedia(page.items)) {
                                        if (!mediaUrls.contains(url)) mediaUrls.add(url);
                                    }
                                    updateTimelineTabState();
                                    if (activeTabId() == TAB_MEDIA
                                            && mediaContent != null) {
                                        rebuildMediaContent();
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
                                loadingMoreTimeline = false;
                                if (destroyed || true || true) return;
                                timelineNextCursor = "";
                                if (!java.util.Collections.<TweetModel>emptyList().isEmpty()) {
                                    mergeById(authorTweets, java.util.Collections.<TweetModel>emptyList());
                                    for (String url : dedupeMedia(java.util.Collections.<TweetModel>emptyList())) {
                                        if (!mediaUrls.contains(url)) mediaUrls.add(url);
                                    }
                                    updateTimelineTabState();
                                    if (activeTabId() == TAB_MEDIA
                                            && mediaContent != null) {
                                        rebuildMediaContent();
                                    }
                                }
                            }
                        });
                    
                    }
                });
    }

    private void loadMoreMedia() {
        if (loadingMoreMedia || mediaNextCursor == null || mediaNextCursor.isEmpty()
                || resolvedUserId.isEmpty() || !HarpyBackend.isReady()) {
            return;
        }
        loadingMoreMedia = true;
        HarpyBackend.get().timelines().fetchTimeline(BackendServices.TimelineKind.USER_MEDIA, resolvedUserId, mediaNextCursor, new BackendTypes.Callback<BackendTypes.PageResult<TweetModel>>() {
                    @Override
                    public void onSuccess(final BackendTypes.PageResult<TweetModel> page) {
                        if (destroyed) return;
                        activity.runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                loadingMoreMedia = false;
                                if (destroyed || false || false) return;
                                mediaNextCursor = page.bottomCursor;
                                if (!page.items.isEmpty()) {
                                    for (String url : dedupeMedia(page.items)) {
                                        if (!mediaUrls.contains(url)) mediaUrls.add(url);
                                    }
                                    if (activeTabId() == TAB_MEDIA) rebuildMediaContent();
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
                                loadingMoreMedia = false;
                                if (destroyed || true || true) return;
                                mediaNextCursor = "";
                                if (!java.util.Collections.<TweetModel>emptyList().isEmpty()) {
                                    for (String url : dedupeMedia(java.util.Collections.<TweetModel>emptyList())) {
                                        if (!mediaUrls.contains(url)) mediaUrls.add(url);
                                    }
                                    if (activeTabId() == TAB_MEDIA) rebuildMediaContent();
                                }
                            }
                        });
                    
                    }
                });
    }

    private void loadMoreMentions() {
        final String handle = str(seed.authorHandle);
        if (loadingMoreMentions || mentionsNextCursor == null
                || mentionsNextCursor.isEmpty() || handle.isEmpty()
                || !HarpyBackend.isReady()) {
            return;
        }
        loadingMoreMentions = true;
        HarpyBackend.get().search().searchTweets("@" + handle, ("Top".equalsIgnoreCase("Latest") ? BackendServices.SearchProduct.TOP : "Media".equalsIgnoreCase("Latest") ? BackendServices.SearchProduct.MEDIA : "People".equalsIgnoreCase("Latest") ? BackendServices.SearchProduct.PEOPLE : BackendServices.SearchProduct.LATEST), mentionsNextCursor, new BackendTypes.Callback<BackendTypes.PageResult<TweetModel>>() {
                    @Override
                    public void onSuccess(final BackendTypes.PageResult<TweetModel> page) {
                        if (destroyed) return;
                        activity.runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                loadingMoreMentions = false;
                                if (destroyed || false || false) return;
                                mentionsNextCursor = page.bottomCursor;
                                if (!page.items.isEmpty()) {
                                    mergeById(mentionTweets, page.items);
                                    updateMentionsTabState();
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
                                loadingMoreMentions = false;
                                if (destroyed || true || true) return;
                                mentionsNextCursor = "";
                                if (!java.util.Collections.<TweetModel>emptyList().isEmpty()) {
                                    mergeById(mentionTweets, java.util.Collections.<TweetModel>emptyList());
                                    updateMentionsTabState();
                                }
                            }
                        });
                    
                    }
                });
    }

    private void stopTimelinePull() {
        if (tabPulls[TAB_TIMELINE] != null) {
            tabPulls[TAB_TIMELINE].setRefreshing(false);
        }
    }

    private void stopMentionsPull() {
        if (tabPulls[TAB_MENTIONS] != null) {
            tabPulls[TAB_MENTIONS].setRefreshing(false);
        }
    }

    private void showActionError() {
        if (activity.isFinishing() || activity.isDestroyed()) return;
        HarpyToast.show(activity, theme,
                HarpyI18n.t("common.load_failed", "something went wrong"),
                false);
    }

    private void applyFetchedUser(UserModel user) {
        if (user == null) return;
        if (!str(user.id).isEmpty()) resolvedUserId = user.id;
        isFollowing = user.following;
        if (!str(user.name).isEmpty()) seed.authorName = user.name;
        if (!str(user.screenName).isEmpty()) seed.authorHandle = user.screenName;
        if (!str(user.avatarUrl).isEmpty()) seed.avatarUrl = user.avatarUrl;
        if (!str(user.bannerUrl).isEmpty()) seed.authorBannerUrl = user.bannerUrl;
        if (!str(user.bio).isEmpty()) seed.authorDescription = user.bio;
        if (!str(user.joinedText).isEmpty()) seed.authorJoined = user.joinedText;
        if (!str(user.websiteUrl).isEmpty()) seed.authorWebsite = user.websiteUrl;
        isFollowingRequested = user.followingRequested;
        followedBy = user.followedBy;
        isMuting = user.muting;
        isBlocking = user.blocking;
        wantRetweets = user.wantRetweets;
        if (followsYouView != null) {
            followsYouView.setVisibility(followedBy ? View.VISIBLE : View.GONE);
        }
        if (user.followingCount >= 0) seed.followingCount = user.followingCount;
        if (user.followersCount >= 0) seed.followersCount = user.followersCount;
        seed.authorVerified |= user.verified;
        seed.authorProtected |= user.isProtected;
        UserModel current = HarpyAccount.getCurrentUser();
        if (current != null && !isSelfProfile) {
            String uid = str(user.id);
            String cid = str(current.id);
            String userHandle = str(user.screenName);
            String currentHandle = str(current.screenName);
            if ((!uid.isEmpty() && uid.equals(cid))
                    || (!userHandle.isEmpty() && userHandle.equalsIgnoreCase(currentHandle))) {
                isSelfProfile = true;
            }
        }
        bindProfileActionRow();
        bindProfileHeaderFields();
        paintFollow(theme);
    }

    private void bindProfileHeaderFields() {
        String authorName = str(seed.authorName);
        String handle = str(seed.authorHandle);
        if (nameView != null) {
            String displayName = !authorName.isEmpty() ? authorName : handle;
            nameView.setText(displayName);
        }
        if (verifiedIcon != null) {
            verifiedIcon.setVisibility(seed.authorVerified ? View.VISIBLE : View.GONE);
            HarpyIcons.setColor(verifiedIcon, theme.accent);
        }
        if (handleView != null) {
            String handleText = !handle.isEmpty() ? "@" + handle : "";
            if (seed.authorProtected && !handleText.isEmpty()) {
                handleText += " \uD83D\uDD12";
            }
            handleView.setText(handleText);
            handleView.setVisibility(handle.isEmpty() ? View.GONE : View.VISIBLE);
        }
        if (descView != null) {
            String bio = str(seed.authorDescription);
            if (bio.isEmpty()) {
                descView.setVisibility(View.GONE);
            } else {
                descView.setVisibility(View.VISIBLE);
                styleBioEntities(descView, bio);
            }
        }
        String joined = str(seed.authorJoined);
        String website = str(seed.authorWebsite);
        if (followsYouView != null) {
            followsYouView.setVisibility(followedBy ? View.VISIBLE : View.GONE);
            followsYouView.setTextColor(theme.subtext);
        }
        if (joinedView != null) {
            String joinedDisplay = joined;
            if (joined.startsWith("joined ")) {
                String datePart = joined.substring("joined ".length());
                try {
                    java.text.SimpleDateFormat parser = new java.text.SimpleDateFormat(
                            "MMMM yyyy", java.util.Locale.US);
                    java.util.Date parsed = parser.parse(datePart);
                    if (parsed != null) {
                        datePart = new java.text.SimpleDateFormat("MMMM yyyy",
                                java.util.Locale.getDefault()).format(parsed);
                    }
                } catch (Throwable ignored) {
                }
                joinedDisplay = HarpyI18n.tf("profile.joined", "joined %s", datePart);
            }
            joinedView.setText(joinedDisplay);
            if (joinedView.getParent() instanceof View) {
                ((View) joinedView.getParent()).setVisibility(
                        joined.isEmpty() ? View.GONE : View.VISIBLE);
            }
        }
        if (websiteView != null) {
            websiteView.setText(website);
            websiteView.setTextColor(theme.secondary);
            websiteView.setTypeface(Fonts.openSans(activity, true));
            if (websiteView.getParent() instanceof View) {
                ((View) websiteView.getParent()).setVisibility(
                        website.isEmpty() ? View.GONE : View.VISIBLE);
            }
            final String url = website;
            if (!url.isEmpty()) {
                websiteView.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        String full = url.startsWith("http") ? url : "https://" + url;
                        NavIntents.openLink(activity, full);
                    }
                });
            }
        }
        if (metaRow != null) {
            metaRow.setVisibility((joined.isEmpty() && website.isEmpty())
                    ? View.GONE : View.VISIBLE);
        }
        if (countsRow != null) {
            boolean hasFollowing = seed.followingCount >= 0;
            boolean hasFollowers = seed.followersCount >= 0;
            if (followingCountView != null) {
                if (hasFollowing) {
                    followingCountView.setText(compactCount(seed.followingCount) + "  "
                            + HarpyI18n.t("profile.following", "following"));
                    followingCountView.setVisibility(View.VISIBLE);
                } else {
                    followingCountView.setVisibility(View.GONE);
                }
            }
            if (followersCountView != null) {
                if (hasFollowers) {
                    followersCountView.setText(compactCount(seed.followersCount) + "  "
                            + HarpyI18n.t("profile.followers", "followers"));
                    followersCountView.setVisibility(View.VISIBLE);
                } else {
                    followersCountView.setVisibility(View.GONE);
                }
            }
            countsRow.setVisibility((hasFollowing || hasFollowers) ? View.VISIBLE : View.GONE);
        }
        if (avatarImage != null && !str(seed.avatarUrl).isEmpty()) {
            ImageLoader.load(seed.avatarUrl, avatarImage);
        }
        if (bannerView != null && bannerImage != null) {
            final String bannerUrl = str(seed.authorBannerUrl);
            if (bannerUrl.isEmpty()) {
                bannerImage.setVisibility(View.GONE);
                bannerView.setOnClickListener(null);
            } else {
                bannerImage.setVisibility(View.VISIBLE);
                ImageLoader.load(bannerUrl, bannerImage, theme);
                bannerView.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        ArrayList<String> openUrls = new ArrayList<>();
                        openUrls.add(bannerUrl);
                        Intent intent = new Intent(activity, MediaViewerActivity.class);
                        intent.putStringArrayListExtra("urls", openUrls);
                        intent.putExtra("index", 0);
                        intent.putExtra("fromMedia", false);
                        activity.startActivity(intent);
                    }
                });
            }
        }
        if (collapsibleHeader != null) collapsibleHeader.requestLayout();
        paintFollow(theme);
    }

    private void styleBioEntities(TextView view, String bio) {
        android.text.SpannableStringBuilder builder =
                new android.text.SpannableStringBuilder(bio);
        java.util.regex.Matcher matcher = java.util.regex.Pattern
                .compile("[#＃@][\\p{L}\\p{N}_]+").matcher(bio);
        while (matcher.find()) {
            builder.setSpan(new android.text.style.ForegroundColorSpan(theme.secondary),
                    matcher.start(), matcher.end(),
                    android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            builder.setSpan(new android.text.style.StyleSpan(android.graphics.Typeface.BOLD),
                    matcher.start(), matcher.end(),
                    android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        }
        java.util.regex.Matcher links = java.util.regex.Pattern
                .compile("https?://\\S+").matcher(bio);
        while (links.find()) {
            int end = links.end();
            while (end > links.start() && ".,)!?;:\"'".indexOf(bio.charAt(end - 1)) >= 0) end--;
            if (end <= links.start()) continue;
            builder.setSpan(new android.text.style.ForegroundColorSpan(theme.secondary),
                    links.start(), end, android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            builder.setSpan(new android.text.style.StyleSpan(android.graphics.Typeface.BOLD),
                    links.start(), end, android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        }
        view.setText(builder);
    }

    private void bindProfileActionRow() {
        if (profileActionRow == null) return;
        profileActionRow.removeAllViews();
        final String handle = str(seed.authorHandle);
        if (!handle.isEmpty()) {
            String label = HarpyI18n.t("profile.about_account", "About this account");
            LinearLayout aboutBtn = buildProfileActionPill(HarpyIcons.Icon.INFO, label,
                    new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            host.openAboutAccount(handle);
                        }
                    });
            LinearLayout.LayoutParams aboutParams =
                    new LinearLayout.LayoutParams(-2, -2);
            aboutParams.rightMargin = dp(8);
            profileActionRow.addView(aboutBtn, aboutParams);
        }
        if (isSelfProfile) {
            final String editHandle = !handle.isEmpty() ? handle : currentUserHandle();
            String label = HarpyI18n.t("profile.edit_profile", "Edit profile");
            LinearLayout editBtn = buildProfileActionPill(HarpyIcons.Icon.EDIT, label,
                    new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            host.openProfileEdit(editHandle);
                        }
                    });
            LinearLayout.LayoutParams editParams =
                    new LinearLayout.LayoutParams(-2, -2);
            editParams.rightMargin = dp(8);
            profileActionRow.addView(editBtn, editParams);

            String analyticsLabel = HarpyI18n.t("profile.analytics", "Analytics");
            LinearLayout analyticsBtn = buildProfileActionPill(HarpyIcons.Icon.TRENDING_UP,
                    analyticsLabel,
                    new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            showProfileAnalyticsDialog();
                        }
                    });
            profileActionRow.addView(analyticsBtn, new LinearLayout.LayoutParams(-2, -2));
        }
        profileActionRow.setVisibility(profileActionRow.getChildCount() > 0
                ? View.VISIBLE : View.GONE);
    }

    private void showProfileAnalyticsDialog() {
        if (destroyed || activity.isFinishing() || activity.isDestroyed()) return;
        final LinearLayout content = new LinearLayout(activity);
        content.setOrientation(LinearLayout.VERTICAL);

        final LinearLayout chipRow = new LinearLayout(activity);
        chipRow.setOrientation(LinearLayout.HORIZONTAL);
        chipRow.setGravity(Gravity.CENTER);
        final TextView chip7d = buildAnalyticsChip(
                HarpyI18n.t("profile.analytics_7d", "7d"));
        final TextView chip28d = buildAnalyticsChip(
                HarpyI18n.t("profile.analytics_28d", "28d"));
        LinearLayout.LayoutParams chip7Params = new LinearLayout.LayoutParams(-2, -2);
        chip7Params.rightMargin = dp(8);
        chipRow.addView(chip7d, chip7Params);
        chipRow.addView(chip28d, new LinearLayout.LayoutParams(-2, -2));
        LinearLayout.LayoutParams chipRowParams = new LinearLayout.LayoutParams(-1, -2);
        chipRowParams.bottomMargin = dp(12);
        content.addView(chipRow, chipRowParams);

        final LinearLayout body = new LinearLayout(activity);
        body.setOrientation(LinearLayout.VERTICAL);
        content.addView(body, new LinearLayout.LayoutParams(-1, -2));

        final int[] activeWindow = new int[]{7};
        final int[] requestSeq = new int[]{0};
        final boolean[] dialogClosed = new boolean[]{false};

        final Runnable updateChips = new Runnable() {
            @Override
            public void run() {
                styleAnalyticsChip(chip7d, activeWindow[0] == 7);
                styleAnalyticsChip(chip28d, activeWindow[0] == 28);
            }
        };
        final Runnable loadWindow = new Runnable() {
            @Override
            public void run() {
                loadProfileAnalytics(activeWindow[0], body, requestSeq, dialogClosed, this);
            }
        };

        chip7d.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (activeWindow[0] == 7) return;
                activeWindow[0] = 7;
                updateChips.run();
                loadWindow.run();
            }
        });
        chip28d.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (activeWindow[0] == 28) return;
                activeWindow[0] = 28;
                updateChips.run();
                loadWindow.run();
            }
        });

        updateChips.run();
        new HarpyDialog.Builder(activity, theme)
                .tag("f4t_profile_analytics_dialog")
                .title(HarpyI18n.t("profile.analytics_title", "Profile analytics"))
                .view(content)
                .negativeButton(HarpyI18n.t("common.close", "close"),
                        new View.OnClickListener() {
                            @Override
                            public void onClick(View v) {
                                dialogClosed[0] = true;
                            }
                        })
                .show();
        loadWindow.run();
    }

    private TextView buildAnalyticsChip(String label) {
        TextView chip = new TextView(activity);
        chip.setText(label);
        chip.setTextSize(13 + theme.fontDelta);
        chip.setTypeface(Fonts.comfortaa(activity, false));
        chip.setPadding(dp(16), dp(7), dp(16), dp(7));
        chip.setGravity(Gravity.CENTER);
        chip.setClickable(true);
        chip.setFocusable(true);
        HarpyA11y.button(chip, label);
        return chip;
    }

    private void styleAnalyticsChip(TextView chip, boolean selected) {
        GradientDrawable bg = new GradientDrawable();
        bg.setCornerRadius(dp(16));
        bg.setColor(selected ? theme.primary : theme.alternateCard);
        chip.setBackground(bg);
        chip.setTextColor(selected ? theme.onPrimary : theme.text);
    }

    private void loadProfileAnalytics(final int windowDays,
                                      final LinearLayout body,
                                      final int[] requestSeq,
                                      final boolean[] dialogClosed,
                                      final Runnable retryAction) {
        final int seq = ++requestSeq[0];
        renderAnalyticsMessage(body,
                HarpyI18n.t("common.loading", "loading..."), null);
        if (!HarpyBackend.isReady() || HarpyBackend.get().users() == null) {
            renderAnalyticsMessage(body,
                    HarpyI18n.t("profile.analytics_unavailable", "analytics unavailable"),
                    retryAction);
            return;
        }
        HarpyBackend.get().users().fetchProfileAnalytics(windowDays,
                new BackendTypes.Callback<BackendTypes.ProfileAnalyticsResult>() {
                    @Override
                    public void onSuccess(final BackendTypes.ProfileAnalyticsResult result) {
                        activity.runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                if (destroyed || dialogClosed[0] || seq != requestSeq[0]
                                        || activity.isFinishing() || activity.isDestroyed()) {
                                    return;
                                }
                                renderAnalyticsMetrics(body, result);
                            }
                        });
                    }

                    @Override
                    public void onError(BackendTypes.Error err) {
                        activity.runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                if (destroyed || dialogClosed[0] || seq != requestSeq[0]
                                        || activity.isFinishing() || activity.isDestroyed()) {
                                    return;
                                }
                                renderAnalyticsMessage(body,
                                        HarpyI18n.t("profile.analytics_unavailable",
                                                "analytics unavailable"),
                                        retryAction);
                            }
                        });
                    }
                });
    }

    private void renderAnalyticsMessage(LinearLayout body, String message,
                                        final Runnable retryAction) {
        body.removeAllViews();
        TextView msg = new TextView(activity);
        msg.setText(message);
        msg.setTextSize(14 + theme.fontDelta);
        msg.setTypeface(Fonts.openSans(activity, false));
        msg.setTextColor(theme.subtext);
        msg.setGravity(Gravity.CENTER);
        msg.setPadding(dp(8), dp(20), dp(8), retryAction != null ? dp(12) : dp(20));
        body.addView(msg, new LinearLayout.LayoutParams(-1, -2));

        if (retryAction != null) {
            LinearLayout retryWrap = new LinearLayout(activity);
            retryWrap.setOrientation(LinearLayout.HORIZONTAL);
            retryWrap.setGravity(Gravity.CENTER);
            TextView retry = buildAnalyticsChip(HarpyI18n.t("common.retry", "retry"));
            styleAnalyticsChip(retry, false);
            retry.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    retryAction.run();
                }
            });
            retryWrap.addView(retry, new LinearLayout.LayoutParams(-2, -2));
            LinearLayout.LayoutParams wrapParams = new LinearLayout.LayoutParams(-1, -2);
            wrapParams.bottomMargin = dp(8);
            body.addView(retryWrap, wrapParams);
        }
    }

    private void renderAnalyticsMetrics(LinearLayout body,
                                        BackendTypes.ProfileAnalyticsResult result) {
        body.removeAllViews();
        int added = 0;
        if (result != null && result.metrics != null) {
            for (int i = 0; i < result.metrics.size(); i++) {
                BackendTypes.AnalyticsMetric metric = result.metrics.get(i);
                if (metric == null) continue;
                String label = formatAnalyticsMetricLabel(metric.metricType);
                if (label.isEmpty()) continue;

                LinearLayout row = new LinearLayout(activity);
                row.setOrientation(LinearLayout.HORIZONTAL);
                row.setGravity(Gravity.CENTER_VERTICAL);
                row.setPadding(dp(14), dp(11), dp(14), dp(11));
                GradientDrawable rowBg = new GradientDrawable();
                rowBg.setColor(theme.alternateCard);
                rowBg.setCornerRadius(dp(10));
                row.setBackground(rowBg);

                TextView labelView = new TextView(activity);
                labelView.setText(label);
                labelView.setTextSize(14 + theme.fontDelta);
                labelView.setTypeface(Fonts.openSans(activity, false));
                labelView.setTextColor(theme.text);
                labelView.setSingleLine(true);
                labelView.setEllipsize(TextUtils.TruncateAt.END);
                row.addView(labelView, new LinearLayout.LayoutParams(0, -2, 1f));

                TextView valueView = new TextView(activity);
                valueView.setText(String.format(java.util.Locale.US, "%,d", metric.value));
                valueView.setTextSize(15 + theme.fontDelta);
                valueView.setTypeface(Fonts.comfortaa(activity, true));
                valueView.setTextColor(theme.primary);
                LinearLayout.LayoutParams valParams = new LinearLayout.LayoutParams(-2, -2);
                valParams.leftMargin = dp(12);
                row.addView(valueView, valParams);

                LinearLayout.LayoutParams rowParams = new LinearLayout.LayoutParams(-1, -2);
                if (added > 0) rowParams.topMargin = dp(8);
                body.addView(row, rowParams);
                added++;
            }
        }
        if (added == 0) {
            renderAnalyticsMessage(body,
                    HarpyI18n.t("profile.analytics_empty", "no analytics data available"),
                    null);
        }
    }

    private static String formatAnalyticsMetricLabel(String metricType) {
        if (metricType == null) return "";
        String raw = metricType.trim().replace('_', ' ').replace('-', ' ');
        if (raw.isEmpty()) return "";
        StringBuilder out = new StringBuilder();
        for (int i = 0; i < raw.length(); i++) {
            char ch = raw.charAt(i);
            if (i > 0 && Character.isUpperCase(ch)) {
                char prev = raw.charAt(i - 1);
                if (Character.isLowerCase(prev) || Character.isDigit(prev)) {
                    out.append(' ');
                }
            }
            if (ch == ' ' && out.length() > 0 && out.charAt(out.length() - 1) == ' ') {
                continue;
            }
            out.append(ch);
        }
        String result = out.toString().trim();
        if (result.isEmpty()) return "";
        return Character.toUpperCase(result.charAt(0)) + result.substring(1);
    }

    private String currentUserHandle() {
        UserModel current = HarpyAccount.getCurrentUser();
        return current != null ? str(current.screenName) : "";
    }

    private LinearLayout buildProfileActionPill(HarpyIcons.Icon iconKind, String label,
                                                View.OnClickListener onClick) {
        LinearLayout pill = new LinearLayout(activity);
        pill.setOrientation(LinearLayout.HORIZONTAL);
        pill.setGravity(Gravity.CENTER_VERTICAL);
        pill.setPadding(dp(12), dp(8), dp(12), dp(8));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(theme.alternateCard);
        bg.setCornerRadius(dp(16));
        pill.setBackground(bg);
        ImageView icon = HarpyIcons.create(activity, iconKind, dp(16), theme.primary);
        pill.addView(icon, new LinearLayout.LayoutParams(dp(16), dp(16)));
        TextView labelView = new TextView(activity);
        labelView.setText(label);
        labelView.setTextSize(13 + theme.fontDelta);
        labelView.setTypeface(Fonts.comfortaa(activity, false));
        labelView.setTextColor(theme.primary);
        labelView.setSingleLine(true);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-2, -2);
        lp.leftMargin = dp(6);
        pill.addView(labelView, lp);
        pill.setOnClickListener(onClick);
        pill.setClickable(true);
        pill.setFocusable(true);
        HarpyA11y.button(pill, label);
        return pill;
    }

    private View buildAvatarRow() {
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.BOTTOM);

        avatarRing = new FrameLayout(activity);
        avatarRing.setPadding(dp(2), dp(2), dp(2), dp(2));
        paintAvatarRing(theme);
        avatarRing.setLayoutParams(new LinearLayout.LayoutParams(dp(92), dp(92)));
        avatarImage = new ImageView(activity);
        avatarImage.setScaleType(ImageView.ScaleType.CENTER_CROP);
        makeCircular(avatarImage);
        avatarRing.addView(avatarImage, new FrameLayout.LayoutParams(dp(88), dp(88)));
        if (!str(seed.avatarUrl).isEmpty()) ImageLoader.load(seed.avatarUrl, avatarImage);
        row.addView(avatarRing);

        View spacer = new View(activity);
        spacer.setLayoutParams(new LinearLayout.LayoutParams(0, 1, 1f));
        row.addView(spacer);

        followButton = new TextView(activity);
        followButton.setTextSize(14);
        followButton.setTypeface(Fonts.comfortaa(activity, false));
        followButton.setGravity(Gravity.CENTER);
        followButton.setPadding(dp(18), dp(10), dp(18), dp(10));
        HarpyA11y.button(followButton, null);
        paintFollow(theme);
        followButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (isSelfProfile || resolvedUserId.isEmpty() || !HarpyBackend.isReady()) {
                    return;
                }
                if (isBlocking) {
                    confirmBlock();
                    return;
                }
                if (followingInFlight) return;
                followingInFlight = true;
                final boolean wasFollowing = isFollowing;
                final boolean wasRequested = isFollowingRequested;
                final boolean nextFollowing = !(isFollowing || isFollowingRequested);
                final boolean nextRequested = nextFollowing && seed.authorProtected
                        && HarpyBackend.isReady();
                isFollowing = nextFollowing && !nextRequested;
                isFollowingRequested = nextRequested;
                paintFollow(theme);
                BackendTypes.Callback<Boolean> followCallback = new BackendTypes.Callback<Boolean>() {
                    @Override
                    public void onSuccess(final Boolean ok) {
                                if (destroyed) return;
                                activity.runOnUiThread(new Runnable() {
                                    @Override
                                    public void run() {
                                        followingInFlight = false;
                                        if (ok == null || !ok.booleanValue()) {
                                            isFollowing = wasFollowing;
                                            isFollowingRequested = wasRequested;
                                            paintFollow(theme);
                                            HarpyToast.show(activity, theme,
                                                    HarpyI18n.t("profile.follow_failed",
                                                            "failed to update follow state"),
                                                    false);
                                        }
                                    }
                                });
                            
                    }

                    @Override
                    public void onError(BackendTypes.Error err) {
                        final Boolean ok = Boolean.FALSE;

                                if (destroyed) return;
                                activity.runOnUiThread(new Runnable() {
                                    @Override
                                    public void run() {
                                        followingInFlight = false;
                                        if (ok == null || !ok.booleanValue()) {
                                            isFollowing = wasFollowing;
                                            isFollowingRequested = wasRequested;
                                            paintFollow(theme);
                                            HarpyToast.show(activity, theme,
                                                    HarpyI18n.t("profile.follow_failed",
                                                            "failed to update follow state"),
                                                    false);
                                        }
                                    }
                                });
                            
                    }
                };
                if (wasRequested) {
                    HarpyBackend.get().users().cancelFollowRequest(
                            resolvedUserId, followCallback);
                } else {
                    HarpyBackend.get().users().setFollowing(
                            resolvedUserId, nextFollowing, followCallback);
                }
            }
        });
        row.addView(followButton);

        LinearLayout.LayoutParams rowParams =
                new LinearLayout.LayoutParams(-1, -2);
        rowParams.topMargin = dp(-46);
        row.setLayoutParams(rowParams);
        return row;
    }

    private View buildTabsRow() {
        LinearLayout tabsRow = new LinearLayout(activity);
        tabsRow.setOrientation(LinearLayout.HORIZONTAL);
        tabsRow.setGravity(Gravity.CENTER_VERTICAL);
        int count = tabIds != null ? tabIds.length : 0;
        tabCells = new LinearLayout[count];
        tabIcons = new ImageView[count];
        tabLabels = new TextView[count];
        for (int i = 0; i < count; i++) {
            final int tabIndex = i;
            int tabId = tabIds[i];
            String labelText = labelForTab(tabId);
            LinearLayout cell = new LinearLayout(activity);
            cell.setOrientation(LinearLayout.HORIZONTAL);
            cell.setGravity(Gravity.CENTER_VERTICAL);
            cell.setPadding(dp(12), dp(8), dp(12), dp(8));
            ImageView icon = HarpyIcons.create(activity, iconForTab(tabId),
                    dp(20), theme.subtext);
            LinearLayout.LayoutParams iconLp = new LinearLayout.LayoutParams(dp(20), dp(20));
            icon.setLayoutParams(iconLp);
            cell.addView(icon);
            TextView label = new TextView(activity);
            label.setText(labelText);
            label.setTextSize(15 + theme.fontDelta);
            label.setTypeface(Fonts.comfortaa(activity, false));
            label.setGravity(Gravity.CENTER);
            LinearLayout.LayoutParams labelLp = new LinearLayout.LayoutParams(-2, -2);
            labelLp.leftMargin = dp(6);
            cell.addView(label, labelLp);
            cell.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    selectTab(tabIndex, true);
                }
            });
            LinearLayout.LayoutParams cellParams =
                    new LinearLayout.LayoutParams(-2, dp(40));
            if (i > 0) cellParams.leftMargin = dp(6);
            HarpyA11y.decorative(icon);
            HarpyA11y.tab(cell, labelText, i == selectedTab);
            tabsRow.addView(cell, cellParams);
            tabCells[i] = cell;
            tabIcons[i] = icon;
            tabLabels[i] = label;
        }
        return tabsRow;
    }

    private String labelForTab(int tabId) {
        if (tabId == TAB_MEDIA) return HarpyI18n.t("profile.tab_media", "media");
        if (tabId == TAB_PHOTOS) return HarpyI18n.t("profile.tab_photos", "photos");
        if (tabId == TAB_VIDEOS) return HarpyI18n.t("profile.tab_videos", "videos");
        if (tabId == TAB_LIVE) return HarpyI18n.t("profile.tab_live", "live");
        if (tabId == TAB_MENTIONS) return HarpyI18n.t("profile.tab_mentions", "mentions");
        if (tabId == TAB_REPLIES) return HarpyI18n.t("profile.tab_replies", "replies");
        if (tabId == TAB_REPOSTS) return HarpyI18n.t("profile.tab_reposts", "reposts");
        if (tabId == TAB_HIGHLIGHTS) return HarpyI18n.t("profile.tab_highlights", "highlights");
        if (tabId == TAB_ARTICLES) return HarpyI18n.t("profile.tab_articles", "articles");
        return HarpyI18n.t("profile.tab_timeline", "timeline");
    }

    private HarpyIcons.Icon iconForTab(int tabId) {
        if (tabId == TAB_MEDIA) return HarpyIcons.Icon.PHOTO;
        if (tabId == TAB_PHOTOS) return HarpyIcons.Icon.PHOTO;
        if (tabId == TAB_VIDEOS) return HarpyIcons.Icon.VIDEO;
        if (tabId == TAB_LIVE) return HarpyIcons.Icon.PLAY_CIRCLE;
        if (tabId == TAB_MENTIONS) return HarpyIcons.Icon.REPLY_ALL;
        if (tabId == TAB_REPLIES) return HarpyIcons.Icon.REPLY;
        if (tabId == TAB_REPOSTS) return HarpyIcons.Icon.REPEAT;
        if (tabId == TAB_HIGHLIGHTS) return HarpyIcons.Icon.BOOKMARK;
        if (tabId == TAB_ARTICLES) return HarpyIcons.Icon.LIST_BULLET;
        return HarpyIcons.Icon.CLOCK;
    }

    private void refreshTabs() {
        if (tabCells == null || tabIcons == null || tabLabels == null) return;
        for (int i = 0; i < tabCells.length; i++) {
            boolean selected = i == selectedTab;
            LinearLayout cell = tabCells[i];
            GradientDrawable bg = new GradientDrawable();
            bg.setColor(selected ? theme.alternateCard : theme.card);
            bg.setCornerRadius(dp(12));
            cell.setBackground(bg);
            HarpyIcons.setColor(tabIcons[i], selected ? theme.primary : theme.subtext);
            tabLabels[i].setTextColor(selected ? theme.primary : theme.subtext);
            tabLabels[i].setVisibility(selected ? View.VISIBLE : View.GONE);
            LinearLayout.LayoutParams lp =
                    (LinearLayout.LayoutParams) cell.getLayoutParams();
            lp.width = selected ? LinearLayout.LayoutParams.WRAP_CONTENT : dp(44);
            cell.setPadding(dp(12), dp(8), dp(12), dp(8));
            cell.setLayoutParams(lp);
            HarpyA11y.tab(cell, tabLabels[i].getText(), selected);
        }
        if (tabsScrollView != null && selectedTab >= 0 && selectedTab < tabCells.length) {
            final View selectedCell = tabCells[selectedTab];
            tabsScrollView.post(new Runnable() {
                @Override
                public void run() {
                    if (destroyed || tabsScrollView == null || selectedCell == null) return;
                    int left = selectedCell.getLeft() - dp(24);
                    tabsScrollView.smoothScrollTo(Math.max(0, left), 0);
                }
            });
        }
    }

    private void selectTab(int index, boolean animate) {
        if (tabIds == null || index < 0 || index >= tabIds.length) return;
        if (pager != null) {
            pager.selectPage(index, animate);
            if (index == selectedTab) refreshTabs();
        } else {
            handlePagerSelected(index);
        }
    }

    private void handlePagerSelected(int index) {
        if (tabIds == null || index < 0 || index >= tabIds.length) return;
        selectedTab = index;
        refreshTabs();
        int tabId = activeTabId();
        ensureTabLoaded(tabId);
        applyCollapse(getActiveScrollOffset());
    }

    private int activeTabId() {
        if (tabIds == null || selectedTab < 0 || selectedTab >= tabIds.length) {
            return TAB_TIMELINE;
        }
        return tabIds[selectedTab];
    }

    private int pageIndexForTab(int tabId) {
        if (tabIds == null) return 0;
        for (int i = 0; i < tabIds.length; i++) {
            if (tabIds[i] == tabId) return i;
        }
        return -1;
    }

    private View createListTabPage(final int tabId) {
        ListView list = new ListView(activity);
        list.setSelector(new ColorDrawable(Color.TRANSPARENT));
        list.setDivider(new ColorDrawable(Color.TRANSPARENT));
        list.setDividerHeight(dp(16));
        list.setPadding(dp(16), 0, dp(16), dp(24));
        list.setClipToPadding(false);
        View spacer = new View(activity);
        list.addHeaderView(spacer, null, false);
        tabSpacers[tabId] = spacer;
        LinearLayout actions = buildTabActionRow(tabId);
        tabActionRows[tabId] = actions;
        list.addHeaderView(actions, null, false);
        List<TweetModel> models;
        String emptyLabel;
        if (tabId == TAB_TIMELINE) {
            models = filteredTimeline;
            emptyLabel = HarpyI18n.t("profile.no_tweets", "no tweets found");
        } else if (tabId == TAB_MENTIONS) {
            models = mentionTweets;
            emptyLabel = HarpyI18n.t("profile.no_mentions", "no mentions found");
        } else {
            models = extraModelsForTab(tabId);
            emptyLabel = emptyLabelForTab(tabId);
        }
        TweetAdapter adapter = new TweetAdapter(tabId, models);
        adapter.emptyLabel = emptyLabel;
        tabAdapters[tabId] = adapter;
        list.setAdapter(adapter);
        tabLists[tabId] = list;
        attachListScroll(tabId, list, adapter);
        HarpyPullToRefreshLayout pull = new HarpyPullToRefreshLayout(activity, theme);
        pull.setTopOffsetPx(topInsetPx);
        pull.setScrollTarget(list);
        pull.setOnRefreshListener(new HarpyPullToRefreshLayout.OnRefreshListener() {
            @Override
            public void onRefresh() {
                refreshTab(tabId);
            }
        });
        pull.addView(list, new FrameLayout.LayoutParams(-1, -1));
        tabPulls[tabId] = pull;
        return pull;
    }

    private void attachListScroll(final int tabId, final ListView list,
                                  final TweetAdapter adapter) {
        list.setOnScrollListener(new AbsListView.OnScrollListener() {
            @Override
            public void onScrollStateChanged(AbsListView view, int scrollState) {
                InlineMediaPlayer.onScrollStateChanged(scrollState);
            }

            @Override
            public void onScroll(AbsListView view, int firstVisible,
                                 int visibleCount, int totalCount) {
                if (destroyed) return;
                if (activeTabId() != tabId) return;
                updateCollapseForList(list);
                if (adapter.mode == TweetAdapter.MODE_TWEETS && totalCount > 0
                        && firstVisible + visibleCount >= totalCount - 3) {
                    loadMoreForTab(tabId);
                }
            }
        });
    }

    private LinearLayout buildTabActionRow(final int tabId) {
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(0, dp(8), 0, dp(12));
        View refresh = buildActionCard(HarpyIcons.Icon.REFRESH,
                HarpyI18n.t("common.refresh", "refresh"),
                new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        refreshTab(tabId);
                    }
                });
        row.addView(refresh);
        View spacer = new View(activity);
        row.addView(spacer, new LinearLayout.LayoutParams(0, 1, 1f));
        if (tabId == TAB_TIMELINE) {
            View filter = buildActionCard(HarpyIcons.Icon.FILTER,
                    HarpyI18n.t("filter.timeline_filter", "timeline filter"),
                    new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            showTimelineFilterMenu();
                        }
                    });
            timelineFilterIcon = (ImageView) ((ViewGroup) filter).getChildAt(0);
            row.addView(filter);
            restyleTimelineFilterIcon();
        } else if (tabId == TAB_MEDIA) {
            View toggle = buildActionCard(
                    mediaTiled ? HarpyIcons.Icon.GRID_2X2 : HarpyIcons.Icon.SPLIT_1X2,
                    HarpyI18n.t("profile.toggle_media_layout", "toggle media layout"),
                    new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            mediaTiled = !mediaTiled;
                            updateMediaToggleIcon();
                            rebuildMediaContent();
                        }
                    });
            mediaToggleIcon = (ImageView) ((ViewGroup) toggle).getChildAt(0);
            row.addView(toggle);
        }
        return row;
    }

    private View buildActionCard(HarpyIcons.Icon icon, CharSequence description,
                                 View.OnClickListener click) {
        FrameLayout button = new FrameLayout(activity);
        button.setPadding(dp(16), dp(10), dp(16), dp(10));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(theme.card);
        bg.setCornerRadius(dp(12));
        button.setBackground(bg);
        ImageView image = HarpyIcons.create(activity, icon, dp(20), theme.text);
        FrameLayout.LayoutParams imageParams =
                new FrameLayout.LayoutParams(dp(20), dp(20), Gravity.CENTER);
        button.addView(image, imageParams);
        button.setLayoutParams(new LinearLayout.LayoutParams(-2, dp(44)));
        button.setOnClickListener(click);
        HarpyA11y.button(button, description);
        actionButtons.add(button);
        return button;
    }

    private void restyleActionCards() {
        for (int i = 0; i < actionButtons.size(); i++) {
            View card = actionButtons.get(i);
            GradientDrawable bg = new GradientDrawable();
            bg.setColor(theme.card);
            bg.setCornerRadius(dp(12));
            card.setBackground(bg);
            if (card instanceof ViewGroup && ((ViewGroup) card).getChildCount() > 0) {
                View child = ((ViewGroup) card).getChildAt(0);
                if (child instanceof ImageView) {
                    HarpyIcons.setColor((ImageView) child, theme.text);
                }
            }
        }
        restyleTimelineFilterIcon();
        updateMediaToggleIcon();
    }

    private void restyleTimelineFilterIcon() {
        if (timelineFilterIcon == null) return;
        boolean active = FilterState.current.isActive();
        HarpyIcons.setIcon(timelineFilterIcon,
                active ? HarpyIcons.Icon.FILTER_FILLED : HarpyIcons.Icon.FILTER,
                dp(20), active ? theme.accent : theme.text);
    }

    private void updateMediaToggleIcon() {
        if (mediaToggleIcon == null) return;
        HarpyIcons.setIcon(mediaToggleIcon,
                mediaTiled ? HarpyIcons.Icon.GRID_2X2 : HarpyIcons.Icon.SPLIT_1X2,
                dp(20), theme.text);
    }

    private View createMediaPage() {
        FrameLayout container = new FrameLayout(activity);
        mediaScroll = new ScrollView(activity);
        mediaScroll.setClipToPadding(false);
        mediaScroll.setVerticalScrollBarEnabled(false);
        mediaContent = new LinearLayout(activity);
        mediaContent.setOrientation(LinearLayout.VERTICAL);
        mediaContent.setPadding(dp(16), 0, dp(16), dp(24));
        mediaScroll.addView(mediaContent, new ScrollView.LayoutParams(-1, -2));
        LinearLayout actions = buildTabActionRow(TAB_MEDIA);
        tabActionRows[TAB_MEDIA] = actions;
        mediaContent.addView(actions, new LinearLayout.LayoutParams(-1, -2));
        mediaScroll.setOnScrollChangeListener(new View.OnScrollChangeListener() {
            @Override
            public void onScrollChange(View v, int scrollX, int scrollY,
                                       int oldScrollX, int oldScrollY) {
                if (destroyed) return;
                if (activeTabId() != TAB_MEDIA) return;
                applyCollapse(scrollY);
                if (!mediaUrls.isEmpty()) {
                    View child = mediaScroll.getChildAt(0);
                    if (child != null) {
                        int remaining = child.getBottom() - (mediaScroll.getHeight() + scrollY);
                        if (remaining < dp(240)) loadMoreMedia();
                    }
                }
            }
        });
        container.addView(mediaScroll, new FrameLayout.LayoutParams(-1, -1));
        return container;
    }

    private void rebuildFilteredTimeline() {
        filteredTimeline.clear();
        for (int i = 0; i < authorTweets.size(); i++) {
            TweetModel model = authorTweets.get(i);
            if (model != null && !FilterState.current.shouldHide(model, activity)) {
                filteredTimeline.add(model);
            }
        }
    }

    private boolean canLoadTab(int tabId) {
        return !resolvedUserId.isEmpty() && HarpyBackend.isReady()
                && (tabId != TAB_MENTIONS || (isSelfProfile
                && !str(seed.authorHandle).isEmpty()));
    }

    private void updateTimelineTabState() {
        TweetAdapter adapter = tabAdapters[TAB_TIMELINE];
        if (adapter == null) return;
        rebuildFilteredTimeline();
        if (!authorTweets.isEmpty()) {
            adapter.mode = filteredTimeline.isEmpty()
                    ? TweetAdapter.MODE_EMPTY : TweetAdapter.MODE_TWEETS;
            adapter.emptyLabel = HarpyI18n.t("profile.no_tweets", "no tweets found");
        } else if (timelineLoadError
                || (profileUserError && resolvedUserId.isEmpty())) {
            adapter.mode = TweetAdapter.MODE_ERROR;
        } else if (timelineLoading || profileUserLoading
                || (!timelineRequested && canLoadTab(TAB_TIMELINE))) {
            adapter.mode = TweetAdapter.MODE_LOADING;
        } else {
            adapter.mode = TweetAdapter.MODE_EMPTY;
            adapter.emptyLabel = HarpyI18n.t("profile.no_tweets", "no tweets found");
        }
        adapter.notifyDataSetChanged();
    }

    private void updateMentionsTabState() {
        TweetAdapter adapter = tabAdapters[TAB_MENTIONS];
        if (adapter == null || !isSelfProfile) return;
        if (!mentionTweets.isEmpty()) {
            adapter.mode = TweetAdapter.MODE_TWEETS;
        } else if (mentionsLoadError || (profileUserError && resolvedUserId.isEmpty())) {
            adapter.mode = TweetAdapter.MODE_ERROR;
        } else if (mentionsLoading || profileUserLoading
                || (!mentionsRequested && canLoadTab(TAB_MENTIONS))) {
            adapter.mode = TweetAdapter.MODE_LOADING;
        } else {
            adapter.mode = TweetAdapter.MODE_EMPTY;
            adapter.emptyLabel = HarpyI18n.t("profile.no_mentions",
                    "no mentions found");
        }
        adapter.notifyDataSetChanged();
    }

    private void updateMediaTabState() {
        rebuildMediaContent();
    }

    private void updateTabState(int tabId) {
        if (tabId == TAB_TIMELINE) {
            updateTimelineTabState();
        } else if (tabId == TAB_MEDIA) {
            updateMediaTabState();
        } else if (tabId == TAB_MENTIONS) {
            updateMentionsTabState();
        } else if (isExtraTab(tabId)) {
            updateExtraTabState(tabId);
        }
    }

    private void updateAllTabStates() {
        updateTimelineTabState();
        updateMediaTabState();
        updateMentionsTabState();
        for (int band : EXTRA_TABS) {
            if (tabAdapters[band] != null) updateExtraTabState(band);
        }
    }

    private static boolean isExtraTab(int tabId) {
        for (int extra : EXTRA_TABS) {
            if (extra == tabId) return true;
        }
        return false;
    }

    private static BackendServices.TimelineKind timelineKindForTab(int tabId) {
        switch (tabId) {
            case TAB_REPLIES:
                return BackendServices.TimelineKind.USER_REPLIES;
            case TAB_REPOSTS:
                return BackendServices.TimelineKind.USER_REPOSTS;
            case TAB_HIGHLIGHTS:
                return BackendServices.TimelineKind.USER_HIGHLIGHTS;
            case TAB_ARTICLES:
                return BackendServices.TimelineKind.USER_ARTICLES;
            case TAB_PHOTOS:
                return BackendServices.TimelineKind.USER_PHOTOS;
            case TAB_VIDEOS:
                return BackendServices.TimelineKind.USER_VIDEOS;
            case TAB_LIVE:
                return BackendServices.TimelineKind.USER_LIVE;
            default:
                return null;
        }
    }

    private List<TweetModel> extraModelsForTab(int tabId) {
        List<TweetModel> list = extraTabModels.get(tabId);
        if (list == null) {
            list = new ArrayList<>();
            extraTabModels.put(tabId, list);
        }
        return list;
    }

    private String emptyLabelForTab(int tabId) {
        if (tabId == TAB_REPLIES) return HarpyI18n.t("profile.no_replies", "no replies found");
        if (tabId == TAB_REPOSTS) return HarpyI18n.t("profile.no_reposts", "no reposts found");
        if (tabId == TAB_HIGHLIGHTS) return HarpyI18n.t("profile.no_highlights", "no highlights found");
        if (tabId == TAB_ARTICLES) return HarpyI18n.t("profile.no_articles", "no articles found");
        if (tabId == TAB_PHOTOS) return HarpyI18n.t("profile.no_photos", "no photos found");
        if (tabId == TAB_VIDEOS) return HarpyI18n.t("profile.no_videos", "no videos found");
        if (tabId == TAB_LIVE) return HarpyI18n.t("profile.no_live", "no live broadcasts found");
        return HarpyI18n.t("profile.no_tweets", "no tweets found");
    }

    private void loadExtraTab(final int tabId, final boolean refresh) {
        final BackendServices.TimelineKind kind = timelineKindForTab(tabId);
        if (kind == null) return;
        final int generation = ++extraTabGeneration[tabId];
        final List<TweetModel> models = extraModelsForTab(tabId);
        if (resolvedUserId.isEmpty() || !HarpyBackend.isReady()) {
            updateExtraTabState(tabId);
            return;
        }
        if (refresh) {
            if (extraTabRefreshing[tabId] || extraTabLoading[tabId]) return;
        } else if (extraTabRequested[tabId] || extraTabLoading[tabId]) {
            return;
        }
        extraTabRequested[tabId] = true;
        extraTabLoadError[tabId] = false;
        extraTabRefreshing[tabId] = refresh;
        extraTabLoading[tabId] = models.isEmpty();
        if (refresh && tabPulls[tabId] != null && !models.isEmpty()) {
            tabPulls[tabId].setRefreshing(true);
        }
        updateExtraTabState(tabId);
        HarpyBackend.get().timelines().fetchTimeline(kind, resolvedUserId, null,
                new BackendTypes.Callback<BackendTypes.PageResult<TweetModel>>() {
                    @Override
                    public void onSuccess(final BackendTypes.PageResult<TweetModel> page) {
                        if (destroyed) return;
                        activity.runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                if (destroyed || generation != extraTabGeneration[tabId]) return;
                                extraTabLoading[tabId] = false;
                                extraTabRefreshing[tabId] = false;
                                if (tabPulls[tabId] != null) tabPulls[tabId].setRefreshing(false);
                                extraTabLoadError[tabId] = false;
                                extraTabNextCursor[tabId] = page.bottomCursor;
                                if (refresh) models.clear();
                                mergeById(models, page.items);
                                updateExtraTabState(tabId);
                            }
                        });
                    }

                    @Override
                    public void onError(BackendTypes.Error err) {
                        if (destroyed) return;
                        activity.runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                if (destroyed || generation != extraTabGeneration[tabId]) return;
                                extraTabLoading[tabId] = false;
                                extraTabRefreshing[tabId] = false;
                                if (tabPulls[tabId] != null) tabPulls[tabId].setRefreshing(false);
                                if (models.isEmpty()) extraTabRequested[tabId] = false;
                                extraTabLoadError[tabId] = true;
                                updateExtraTabState(tabId);
                            }
                        });
                    }
                });
    }

    private void loadMoreExtra(final int tabId) {
        final BackendServices.TimelineKind kind = timelineKindForTab(tabId);
        final String cursor = extraTabNextCursor[tabId];
        if (kind == null || extraTabLoadingMore[tabId] || cursor == null || cursor.isEmpty()
                || resolvedUserId.isEmpty() || !HarpyBackend.isReady()) {
            return;
        }
        final int generation = extraTabGeneration[tabId];
        final List<TweetModel> models = extraModelsForTab(tabId);
        extraTabLoadingMore[tabId] = true;
        HarpyBackend.get().timelines().fetchTimeline(kind, resolvedUserId, cursor,
                new BackendTypes.Callback<BackendTypes.PageResult<TweetModel>>() {
                    @Override
                    public void onSuccess(final BackendTypes.PageResult<TweetModel> page) {
                        if (destroyed) return;
                        activity.runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                extraTabLoadingMore[tabId] = false;
                                if (destroyed || generation != extraTabGeneration[tabId]) return;
                                extraTabNextCursor[tabId] = page.bottomCursor;
                                if (!page.items.isEmpty()) {
                                    mergeById(models, page.items);
                                    updateExtraTabState(tabId);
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
                                extraTabLoadingMore[tabId] = false;
                            }
                        });
                    }
                });
    }

    private void updateExtraTabState(final int tabId) {
        TweetAdapter adapter = tabAdapters[tabId];
        if (adapter == null) return;
        List<TweetModel> models = extraModelsForTab(tabId);
        if (!models.isEmpty()) {
            adapter.mode = TweetAdapter.MODE_TWEETS;
        } else if (extraTabLoadError[tabId]
                || (profileUserError && resolvedUserId.isEmpty())) {
            adapter.mode = TweetAdapter.MODE_ERROR;
        } else if (extraTabLoading[tabId] || profileUserLoading
                || (!extraTabRequested[tabId] && canLoadTab(tabId))) {
            adapter.mode = TweetAdapter.MODE_LOADING;
        } else {
            adapter.mode = TweetAdapter.MODE_EMPTY;
            adapter.emptyLabel = emptyLabelForTab(tabId);
        }
        adapter.notifyDataSetChanged();
    }

    private void updateHeaderGeometry() {
        if (collapsibleHeader == null) return;
        int headerHeight = collapsibleHeader.getHeight();
        if (headerHeight <= 0) headerHeight = measuredHeaderHeight;
        if (headerHeight <= 0) return;
        int tabsH = tabsWrapper != null && tabsWrapper.getHeight() > 0
                ? tabsWrapper.getHeight() : Math.max(tabsHeight, dp(52));
        int newExpanded = headerHeight + tabsH;
        int newCollapse = Math.max(0, headerHeight - pinnedTopHeight);
        if (newExpanded != expandedHeaderHeight || newCollapse != collapseRange
                || tabsH != tabsHeight) {
            expandedHeaderHeight = newExpanded;
            collapseRange = newCollapse;
            tabsHeight = tabsH;
            for (int i = 0; i < tabSpacers.length; i++) {
                View spacer = tabSpacers[i];
                if (spacer != null) {
                    spacer.setLayoutParams(
                            new AbsListView.LayoutParams(-1, expandedHeaderHeight));
                }
            }
            if (mediaScroll != null) {
                mediaScroll.setPadding(0, expandedHeaderHeight, 0, 0);
            }
            if (pinnedBackdrop != null) {
                ViewGroup.LayoutParams lp = pinnedBackdrop.getLayoutParams();
                if (lp != null) {
                    lp.height = pinnedTopHeight + tabsHeight;
                    pinnedBackdrop.setLayoutParams(lp);
                }
            }
        }
        applyCollapse(getActiveScrollOffset());
    }

    private void updateCollapseForList(ListView list) {
        int offset = collapseRange;
        if (list.getChildCount() > 0) {
            if (list.getFirstVisiblePosition() == 0) {
                offset = Math.max(0, -list.getChildAt(0).getTop());
            }
        } else {
            offset = 0;
        }
        applyCollapse(offset);
    }

    private int getActiveScrollOffset() {
        int tabId = activeTabId();
        if (tabId == TAB_MEDIA) {
            return mediaScroll != null ? mediaScroll.getScrollY() : 0;
        }
        ListView list = tabLists[tabId];
        if (list == null) return 0;
        if (list.getChildCount() > 0) {
            if (list.getFirstVisiblePosition() == 0) {
                return Math.max(0, -list.getChildAt(0).getTop());
            }
            return collapseRange;
        }
        return 0;
    }

    private void applyCollapse(int offset) {
        if (collapsibleHeader == null) return;
        int d = Math.max(0, Math.min(Math.max(0, collapseRange), offset));
        lastCollapseOffset = d;
        collapsibleHeader.setTranslationY(-d);
        if (tabsWrapper != null) {
            int tabsTop = expandedHeaderHeight > 0
                    ? Math.max(pinnedTopHeight, expandedHeaderHeight - tabsHeight - d)
                    : pinnedTopHeight;
            tabsWrapper.setTranslationY(tabsTop);
        }
        if (pinnedBackdrop != null) {
            float progress;
            if (collapseRange <= 0) {
                progress = 1f;
            } else {
                int fade = Math.max(1, dp(24));
                float raw = (d - (collapseRange - fade)) / (float) fade;
                progress = Math.max(0f, Math.min(1f, raw));
            }
            pinnedBackdrop.setAlpha(progress);
            pinnedBackdrop.setClickable(collapseRange <= 0
                    || d >= Math.max(0, collapseRange - dp(4)));
        }
    }

    private void paintPinnedBackdrop(HarpyTheme current) {
        if (pinnedBackdrop == null || current == null) return;
        GradientDrawable bg = new GradientDrawable();
        int color = current.background;
        if (current.backgroundColors != null && current.backgroundColors.length > 0) {
            color = current.backgroundColors[0];
        }
        bg.setColor(color);
        pinnedBackdrop.setBackground(bg);
    }

    private void showTimelineFilterMenu() {
        if (activity.getWindow() == null || activity.isFinishing()
                || activity.isDestroyed()) {
            return;
        }
        View decorView = activity.getWindow().getDecorView();
        if (!(decorView instanceof ViewGroup)) return;
        final ViewGroup decor = (ViewGroup) decorView;
        final String tag = "f4t_profile_filter";
        removeOverlayByTag(tag);
        final FrameLayout overlay = new FrameLayout(activity);
        overlay.setTag(tag);
        overlay.setLayoutParams(new FrameLayout.LayoutParams(-1, -1));
        overlay.setFocusable(true);
        overlay.setFocusableInTouchMode(true);
        View scrim = new View(activity);
        scrim.setBackgroundColor(0x99000000);
        scrim.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dismissProfileMenu(overlay);
            }
        });
        overlay.addView(scrim, new FrameLayout.LayoutParams(-1, -1));
        LinearLayout panel = new LinearLayout(activity);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setPadding(0, dp(8), 0, dp(16));
        panel.setClickable(true);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(theme.solidCard1);
        float r = dp(12);
        bg.setCornerRadii(new float[]{r, r, r, r, 0f, 0f, 0f, 0f});
        panel.setBackground(bg);

        View handle = new View(activity);
        GradientDrawable hbg = new GradientDrawable();
        hbg.setColor(HarpyTheme.withAlpha(theme.text, 0x33));
        hbg.setCornerRadius(dp(2));
        handle.setBackground(hbg);
        LinearLayout.LayoutParams hp = new LinearLayout.LayoutParams(dp(50), dp(4));
        hp.gravity = Gravity.CENTER_HORIZONTAL;
        hp.topMargin = dp(8);
        hp.bottomMargin = dp(8);
        panel.addView(handle, hp);

        TextView title = new TextView(activity);
        title.setText(HarpyI18n.t("filter.timeline_filter", "timeline filter"));
        title.setTextSize(16);
        title.setTypeface(Fonts.comfortaa(activity, false));
        title.setTextColor(theme.text);
        title.setPadding(dp(16), dp(4), dp(16), dp(8));
        panel.addView(title);

        FilterState state = FilterState.current;
        panel.addView(buildFilterRow(overlay, HarpyIcons.Icon.REPLY,
                HarpyI18n.t("filter.replies", "replies"),
                state.showReplies, 0));
        panel.addView(buildFilterRow(overlay, HarpyIcons.Icon.REPEAT,
                HarpyI18n.t("filter.retweets", "retweets"),
                state.showRetweets, 1));
        boolean mediaOn = state.showImages && state.showGif && state.showVideo;
        panel.addView(buildFilterRow(overlay, HarpyIcons.Icon.PHOTO,
                HarpyI18n.t("filter.images", "image(s)"), mediaOn, 2));
        if (state.isActive()) {
            panel.addView(buildFilterRow(overlay, HarpyIcons.Icon.CLOSE,
                    HarpyI18n.t("filter.remove_filter", "remove filter"),
                    false, 3));
        }
        overlay.addView(panel, new FrameLayout.LayoutParams(-1, -2, Gravity.BOTTOM));
        decor.addView(overlay);
    }

    private View buildFilterRow(final FrameLayout overlay, HarpyIcons.Icon iconKind,
                                String label, boolean checked, final int option) {
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(16), 0, dp(16), 0);
        row.setLayoutParams(new LinearLayout.LayoutParams(-1, dp(52)));
        ImageView icon = HarpyIcons.create(activity, iconKind, dp(20),
                checked ? theme.accent : theme.text);
        icon.setPadding(dp(10), dp(10), dp(10), dp(10));
        row.addView(icon, new LinearLayout.LayoutParams(dp(40), dp(40)));
        TextView labelView = new TextView(activity);
        labelView.setText(label);
        labelView.setTextSize(16);
        labelView.setTypeface(Fonts.comfortaa(activity, false));
        labelView.setTextColor(checked ? theme.accent : theme.text);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, -2, 1f);
        lp.leftMargin = dp(12);
        row.addView(labelView, lp);
        if (checked) {
            ImageView check = HarpyIcons.create(activity, HarpyIcons.Icon.CHECK,
                    dp(20), theme.accent);
            row.addView(check, new LinearLayout.LayoutParams(dp(20), dp(20)));
        }
        row.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                FilterState state = FilterState.current;
                if (option == 0) {
                    state.showReplies = !state.showReplies;
                } else if (option == 1) {
                    state.showRetweets = !state.showRetweets;
                } else if (option == 2) {
                    boolean allOn = state.showImages && state.showGif && state.showVideo;
                    state.showImages = !allOn;
                    state.showGif = !allOn;
                    state.showVideo = !allOn;
                } else {
                    state.showImages = true;
                    state.showGif = true;
                    state.showVideo = true;
                    state.showPolls = true;
                    state.showQuotes = true;
                    state.showLinkCards = true;
                    state.showReplies = true;
                    state.showRetweets = true;
                }
                state.invalidateCache();
                host.onFilterStateChanged();
                dismissProfileMenu(overlay);
                if (option != 3) showTimelineFilterMenu();
                restyleTimelineFilterIcon();
                updateTimelineTabState();
            }
        });
        HarpyA11y.button(row, label);
        return row;
    }

    private void rebuildMediaContent() {
        if (mediaContent == null) return;
        while (mediaContent.getChildCount() > 1) {
            mediaContent.removeViewAt(1);
        }
        if (!mediaUrls.isEmpty()) {
            addMediaWaterfall();
            return;
        }
        if (mediaLoadError || (profileUserError && resolvedUserId.isEmpty())) {
            String detail = mediaLoadError ? mediaErrorDetail : profileUserErrorDetail;
            ErrorRetryView retry = new ErrorRetryView(activity, theme, null,
                    detail,
                    new Runnable() {
                        @Override
                        public void run() {
                            retryTab(TAB_MEDIA);
                        }
                    });
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
            lp.topMargin = dp(16);
            mediaContent.addView(retry, lp);
            return;
        }
        if (mediaLoading || profileUserLoading
                || (!mediaRequested && canLoadTab(TAB_MEDIA))) {
            addMediaShimmers();
            return;
        }
        TextView empty = emptyText(HarpyI18n.t("profile.no_media", "no media"), theme.text);
        empty.setPadding(dp(16), dp(32), dp(16), dp(32));
        empty.setLayoutParams(new LinearLayout.LayoutParams(-1, -2));
        mediaContent.addView(empty);
    }

    private void addMediaShimmers() {
        for (int i = 0; i < 4; i++) {
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
            if (i > 0) lp.topMargin = dp(12);
            mediaContent.addView(Shimmer.tweetPlaceholder(activity, theme), lp);
        }
    }

    private void addMediaWaterfall() {
        LinearLayout body = new LinearLayout(activity);
        body.setOrientation(mediaTiled ? LinearLayout.HORIZONTAL : LinearLayout.VERTICAL);
        body.setGravity(Gravity.TOP);
        int columnCount = mediaColumnCount();
        int colWidth = mediaColumnWidth(columnCount);
        List<LinearLayout> columns = new ArrayList<>();
        int[] columnHeights = new int[columnCount];
        if (mediaTiled) {
            for (int c = 0; c < columnCount; c++) {
                LinearLayout column = new LinearLayout(activity);
                column.setOrientation(LinearLayout.VERTICAL);
                LinearLayout.LayoutParams lp =
                        new LinearLayout.LayoutParams(0, -2, 1f);
                if (c > 0) lp.leftMargin = dp(8);
                body.addView(column, lp);
                columns.add(column);
            }
        }
        for (int i = 0; i < mediaUrls.size(); i++) {
            String url = mediaUrls.get(i);
            int width = mediaTiled
                    ? colWidth
                    : Math.max(dp(160), HarpyLayout.pageContentWidthPx(activity) - dp(32));
            int height = mediaRatioHeight(url, width);
            View tile = buildMediaTile(url, i, height);
            if (!mediaTiled) {
                LinearLayout.LayoutParams lp =
                        new LinearLayout.LayoutParams(-1, height);
                if (body.getChildCount() > 0) lp.topMargin = dp(8);
                body.addView(tile, lp);
                continue;
            }
            int target = 0;
            for (int c = 1; c < columnCount; c++) {
                if (columnHeights[c] < columnHeights[target]) target = c;
            }
            columnHeights[target] += height + dp(8);
            LinearLayout column = columns.get(target);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, height);
            if (column.getChildCount() > 0) lp.topMargin = dp(8);
            column.addView(tile, lp);
        }
        LinearLayout.LayoutParams bodyParams = new LinearLayout.LayoutParams(-1, -2);
        bodyParams.topMargin = dp(4);
        mediaContent.addView(body, bodyParams);
    }

    private int mediaColumnCount() {
        HarpyLayout layout = HarpyLayout.active(activity);
        return layout != null && layout.isTablet() ? 3 : 2;
    }

    private int mediaColumnWidth(int count) {
        int screen = HarpyLayout.pageContentWidthPx(activity);
        if (screen <= 0) screen = dp(360);
        int gaps = dp(8) * Math.max(0, count - 1);
        return Math.max(dp(80), (screen - dp(32) - gaps) / Math.max(1, count));
    }

    private int mediaRatioHeight(String url, int width) {
        TweetModel owner = findMediaOwner(url);
        if (owner != null) {
            int mediaIndex = owner.mediaUrls.indexOf(url);
            if (mediaIndex >= 0) {
                float aspect = owner.mediaAspectRatio(mediaIndex);
                if (aspect > 0.05f) {
                    float clamped = Math.max(0.35f, Math.min(3.0f, aspect));
                    int computed = (int) (width / clamped);
                    return Math.max(dp(70), Math.min((int) (width * 2.2f), computed));
                }
            }
        }
        int hash = Math.abs(url != null ? url.hashCode() : 0);
        float ratio = 0.82f + (hash % 53) / 100f; // 0.82 .. 1.34
        return Math.max(dp(70), (int) (width * ratio));
    }

    private TweetModel findMediaOwner(String url) {
        if (url == null) return null;
        for (TweetModel owner : authorTweets) {
            if (owner != null && owner.mediaUrls.contains(url)) return owner;
        }
        return null;
    }

    private ArrayList<String> openMediaUrls() {
        ArrayList<String> out = new ArrayList<>();
        for (String url : mediaUrls) {
            TweetModel owner = findMediaOwner(url);
            String open = url;
            if (owner != null) {
                int mediaIndex = owner.mediaUrls.indexOf(url);
                if (mediaIndex >= 0) open = owner.mediaOpenUrl(mediaIndex);
            }
            out.add(open);
        }
        return out;
    }

    private static String formatMediaDuration(long ms) {
        long totalSec = Math.max(0L, ms / 1000L);
        long minutes = totalSec / 60L;
        long seconds = totalSec % 60L;
        return String.format(java.util.Locale.US, "%d:%02d", minutes, seconds);
    }

    private View buildMediaTile(final String url, final int index, int height) {
        FrameLayout tile = new FrameLayout(activity);
        ImageView image = new ImageView(activity);
        image.setScaleType(ImageView.ScaleType.CENTER_CROP);
        tile.addView(image, new FrameLayout.LayoutParams(-1, -1));
        ImageLoader.load(url, image);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(theme.alternateCard);
        bg.setCornerRadius(dp(12));
        tile.setBackground(bg);
        final int radius = dp(12);
        tile.setOutlineProvider(new ViewOutlineProvider() {
            @Override
            public void getOutline(View target, android.graphics.Outline outline) {
                outline.setRoundRect(0, 0, target.getWidth(), target.getHeight(), radius);
            }
        });
        tile.setClipToOutline(true);
        TweetModel mediaOwner = findMediaOwner(url);
        int mediaOwnerIndex = mediaOwner != null ? mediaOwner.mediaUrls.indexOf(url) : -1;
        String mediaKind = mediaOwnerIndex >= 0
                ? mediaOwner.mediaKind(mediaOwnerIndex)
                : TweetModel.inferMediaKind(url);
        long durationMs = mediaOwnerIndex >= 0
                ? mediaOwner.mediaDurationMs(mediaOwnerIndex) : -1L;
        if ("gif".equals(mediaKind)) {
            TextView badge = new TextView(activity);
            badge.setText("GIF");
            badge.setTextSize(11);
            badge.setTextColor(Color.WHITE);
            badge.setTypeface(Fonts.openSans(activity, true));
            GradientDrawable bbg = new GradientDrawable();
            bbg.setColor(0x99000000);
            bbg.setCornerRadius(dp(4));
            badge.setBackground(bbg);
            badge.setPadding(dp(5), dp(2), dp(5), dp(2));
            FrameLayout.LayoutParams bp = new FrameLayout.LayoutParams(-2, -2);
            bp.gravity = Gravity.BOTTOM | Gravity.START;
            bp.leftMargin = dp(8);
            bp.bottomMargin = dp(8);
            tile.addView(badge, bp);
        } else if ("video".equals(mediaKind)) {
            FrameLayout playBox = new FrameLayout(activity);
            GradientDrawable pbg = new GradientDrawable();
            pbg.setColor(0x73000000);
            pbg.setShape(GradientDrawable.OVAL);
            playBox.setBackground(pbg);
            ImageView play = HarpyIcons.create(activity, HarpyIcons.Icon.PLAY,
                    dp(22), Color.WHITE);
            playBox.addView(play, new FrameLayout.LayoutParams(dp(22), dp(22), Gravity.CENTER));
            FrameLayout.LayoutParams bp = new FrameLayout.LayoutParams(dp(40), dp(40));
            bp.gravity = Gravity.BOTTOM | Gravity.END;
            bp.rightMargin = dp(8);
            bp.bottomMargin = dp(8);
            playBox.setPadding(dp(6), dp(6), dp(6), dp(6));
            tile.addView(playBox, bp);
            if (durationMs > 0) {
                TextView durationBadge = new TextView(activity);
                durationBadge.setText(formatMediaDuration(durationMs));
                durationBadge.setTextSize(13);
                durationBadge.setTextColor(0xCCFFFFFF);
                durationBadge.setTypeface(Fonts.openSans(activity, true));
                GradientDrawable dbg = new GradientDrawable();
                dbg.setColor(0x73000000);
                dbg.setCornerRadius(dp(12));
                durationBadge.setBackground(dbg);
                durationBadge.setPadding(dp(6), dp(2), dp(6), dp(2));
                FrameLayout.LayoutParams durLp = new FrameLayout.LayoutParams(-2, -2);
                durLp.gravity = Gravity.BOTTOM | Gravity.START;
                durLp.leftMargin = dp(8);
                durLp.bottomMargin = dp(8);
                tile.addView(durationBadge, durLp);
            }
        }
        tile.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(activity, MediaViewerActivity.class);
                ArrayList<String> openUrls = openMediaUrls();
                intent.putStringArrayListExtra("urls", openUrls);
                ArrayList<String> kinds = new ArrayList<>();
                for (int k = 0; k < openUrls.size(); k++) {
                    String openUrl = openUrls.get(k);
                    String kind = "";
                    for (TweetModel o : authorTweets) {
                        if (o == null) continue;
                        for (int mi = 0; mi < o.mediaUrls.size(); mi++) {
                            if (openUrl.equals(o.mediaOpenUrl(mi))) {
                                kind = o.mediaKind(mi);
                                break;
                            }
                        }
                        if (!kind.isEmpty()) break;
                    }
                    kinds.add(kind.isEmpty() ? TweetModel.inferMediaKind(openUrl) : kind);
                }
                intent.putStringArrayListExtra("mediaKinds", kinds);
                intent.putExtra("index", index);
                for (TweetModel owner : authorTweets) {
                    if (owner != null && owner.mediaUrls.contains(url)) {
                        intent.putExtra("tweetId", owner.tweetId);
                        intent.putExtra("tweetText",
                                owner.text != null ? owner.text : "");
                        intent.putExtra("retweeted", owner.retweeted);
                        intent.putExtra("liked", owner.liked);
                        break;
                    }
                }
                intent.putExtra("fromMedia", true);
                activity.startActivity(intent);
            }
        });
        return tile;
    }

    private TextView emptyText(String value, int color) {
        TextView view = new TextView(activity);
        view.setText(value);
        view.setTextSize(16);
        view.setTypeface(Fonts.openSans(activity, false));
        view.setTextColor(color);
        view.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(-1, -2);
        params.topMargin = dp(32);
        view.setLayoutParams(params);
        return view;
    }

    private void paintBanner(HarpyTheme current) {
        if (bannerView == null || current == null) return;
        int[] colors = current.backgroundColors;
        if (colors == null || colors.length == 0) {
            colors = new int[]{current.background, current.background};
        } else if (colors.length == 1) {
            colors = new int[]{colors[0], colors[0]};
        }
        GradientDrawable bg = new GradientDrawable(
                GradientDrawable.Orientation.LEFT_RIGHT, colors);
        bannerView.setBackground(bg);
    }

    private void paintAvatarRing(HarpyTheme current) {
        if (avatarRing == null || current == null) return;
        GradientDrawable bg = new GradientDrawable();
        bg.setShape(GradientDrawable.OVAL);
        bg.setColor(current.primary);
        avatarRing.setBackground(bg);
    }

    private void paintOverlayCard(View view, HarpyTheme current) {
        if (view == null || current == null) return;
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(HarpyTheme.withAlpha(current.card, 0xE6));
        bg.setCornerRadius(dp(12));
        view.setBackground(bg);
    }

    private void paintFollow(HarpyTheme current) {
        if (followButton == null || current == null) return;
        if (isSelfProfile || resolvedUserId.isEmpty()) {
            followButton.setVisibility(View.INVISIBLE);
            return;
        }
        followButton.setVisibility(View.VISIBLE);
        GradientDrawable bg = new GradientDrawable();
        if (isBlocking) {
            followButton.setText(HarpyI18n.t("profile.blocked_btn", "Blocked"));
            bg.setColor(current.error);
            followButton.setTextColor(current.onPrimary);
        } else if (isFollowingRequested) {
            followButton.setText(HarpyI18n.t("profile.requested_btn", "Requested"));
            bg.setColor(Color.TRANSPARENT);
            bg.setStroke(Math.max(1, dp(1.5f)), current.accent);
            followButton.setTextColor(current.accent);
        } else {
            followButton.setText(isFollowing
                    ? HarpyI18n.t("profile.following_btn", "Following")
                    : HarpyI18n.t("profile.follow_btn", "Follow"));
            if (isFollowing) {
                bg.setColor(Color.TRANSPARENT);
                bg.setStroke(Math.max(1, dp(1.5f)), current.accent);
                followButton.setTextColor(current.accent);
            } else {
                bg.setColor(current.accent);
                followButton.setTextColor(current.onPrimary);
            }
        }
        bg.setCornerRadius(dp(18));
        followButton.setBackground(bg);
    }

    private void showProfileMenu() {
        if (activity.getWindow() == null || activity.isFinishing() || activity.isDestroyed()) return;
        View decorView = activity.getWindow().getDecorView();
        if (!(decorView instanceof ViewGroup)) return;
        final ViewGroup decor = (ViewGroup) decorView;
        final String tag = "f4t_profile_menu";
        if (decor.findViewWithTag(tag) != null) return;
        final FrameLayout overlay = new FrameLayout(activity);
        overlay.setTag(tag);
        overlay.setLayoutParams(new FrameLayout.LayoutParams(-1, -1));
        overlay.setFocusable(true);
        overlay.setFocusableInTouchMode(true);
        View scrim = new View(activity);
        scrim.setBackgroundColor(0x99000000);
        scrim.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dismissProfileMenu(overlay);
            }
        });
        overlay.addView(scrim, new FrameLayout.LayoutParams(-1, -1));
        LinearLayout panel = new LinearLayout(activity);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setPadding(0, dp(8), 0, dp(16));
        panel.setClickable(true);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(theme.solidCard1);
        float r = dp(12);
        bg.setCornerRadii(new float[]{r, r, r, r, 0f, 0f, 0f, 0f});
        panel.setBackground(bg);

        View handle = new View(activity);
        GradientDrawable hbg = new GradientDrawable();
        hbg.setColor(HarpyTheme.withAlpha(theme.text, 0x33));
        hbg.setCornerRadius(dp(2));
        handle.setBackground(hbg);
        LinearLayout.LayoutParams hp = new LinearLayout.LayoutParams(dp(50), dp(4));
        hp.gravity = Gravity.CENTER_HORIZONTAL;
        hp.topMargin = dp(8);
        hp.bottomMargin = dp(8);
        panel.addView(handle, hp);

        panel.addView(buildProfileMenuRow(overlay,
                isMuting ? HarpyIcons.Icon.VOLUME_ON : HarpyIcons.Icon.VOLUME_OFF,
                HarpyI18n.t(isMuting ? "profile.unmute" : "profile.mute",
                        isMuting ? "unmute" : "mute"),
                isMuting ? theme.accent : theme.text,
                new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        dismissProfileMenu(overlay);
                        toggleMute();
                    }
                }));
        panel.addView(buildProfileMenuRow(overlay, HarpyIcons.Icon.SHIELD,
                HarpyI18n.t(isBlocking ? "profile.unblock" : "profile.block",
                        isBlocking ? "unblock" : "block"),
                isBlocking ? theme.error : theme.text,
                new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        dismissProfileMenu(overlay);
                        confirmBlock();
                    }
                }));
        if (!isSelfProfile) {
            panel.addView(buildProfileMenuRow(overlay, HarpyIcons.Icon.REPEAT,
                    HarpyI18n.t(wantRetweets ? "profile.hide_retweets" : "profile.show_retweets",
                            wantRetweets ? "hide retweets" : "show retweets"),
                    wantRetweets ? theme.accent : theme.text,
                    new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            dismissProfileMenu(overlay);
                            toggleFollowRetweets();
                        }
                    }));
        }
        final String reportHandle = str(seed.authorHandle);
        String reportLabel = !reportHandle.isEmpty()
                ? HarpyI18n.tf("profile.report_user", "Report @%s", reportHandle)
                : HarpyI18n.t("profile.report", "Report");
        panel.addView(buildProfileMenuRow(overlay, HarpyIcons.Icon.INFO,
                reportLabel,
                theme.text,
                new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        dismissProfileMenu(overlay);
                        String url;
                        if (!resolvedUserId.isEmpty()) {
                            url = "https://x.com/i/safety/report_story?reported_user_id="
                                    + android.net.Uri.encode(resolvedUserId);
                        } else if (!reportHandle.isEmpty()) {
                            url = "https://x.com/" + android.net.Uri.encode(reportHandle);
                        } else {
                            return;
                        }
                        NavIntents.openUrl(activity, url);
                    }
                }));
        overlay.addView(panel, new FrameLayout.LayoutParams(-1, -2, Gravity.BOTTOM));
        decor.addView(overlay);
    }

    private void dismissProfileMenu(View overlay) {
        if (overlay != null && overlay.getParent() instanceof ViewGroup) {
            ((ViewGroup) overlay.getParent()).removeView(overlay);
        }
    }

    private boolean removeOverlayByTag(String tag) {
        if (activity == null || activity.getWindow() == null) return false;
        View decorView = activity.getWindow().getDecorView();
        if (!(decorView instanceof ViewGroup)) return false;
        View existing = ((ViewGroup) decorView).findViewWithTag(tag);
        if (existing == null) return false;
        if (existing.getParent() instanceof ViewGroup) {
            ((ViewGroup) existing.getParent()).removeView(existing);
        }
        return true;
    }

    private void notifyTweetAdapters() {
        for (int i = 0; i < tabAdapters.length; i++) {
            TweetAdapter adapter = tabAdapters[i];
            if (adapter != null) adapter.notifyDataSetChanged();
        }
    }

    private View buildProfileMenuRow(final View overlay, HarpyIcons.Icon iconKind,
                                     String label, int color, View.OnClickListener click) {
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(16), 0, dp(16), 0);
        row.setLayoutParams(new LinearLayout.LayoutParams(-1, dp(52)));
        ImageView icon = HarpyIcons.create(activity, iconKind, dp(20), color);
        icon.setPadding(dp(10), dp(10), dp(10), dp(10));
        row.addView(icon, new LinearLayout.LayoutParams(dp(40), dp(40)));
        TextView labelView = new TextView(activity);
        labelView.setText(label);
        labelView.setTextSize(16);
        labelView.setTypeface(Fonts.comfortaa(activity, false));
        labelView.setTextColor(color);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, -2, 1f);
        lp.leftMargin = dp(12);
        row.addView(labelView, lp);
        row.setOnClickListener(click);
        return row;
    }

    private void toggleFollowRetweets() {
        if (relationshipInFlight || resolvedUserId.isEmpty() || !HarpyBackend.isReady()) return;
        relationshipInFlight = true;
        final boolean next = !wantRetweets;
        HarpyBackend.get().users().setFollowRetweets(resolvedUserId, next,
                new BackendTypes.Callback<Boolean>() {
                    @Override
                    public void onSuccess(final Boolean ok) {
                        if (destroyed) return;
                        activity.runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                relationshipInFlight = false;
                                if (ok != null && ok.booleanValue()) {
                                    wantRetweets = next;
                                    HarpyToast.show(activity, theme,
                                            HarpyI18n.t(wantRetweets
                                                    ? "profile.retweets_shown"
                                                    : "profile.retweets_hidden",
                                                    wantRetweets ? "retweets shown" : "retweets hidden"),
                                            false);
                                } else {
                                    HarpyToast.show(activity, theme,
                                            HarpyI18n.t("action.failed", "action failed"),
                                            false);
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
                                relationshipInFlight = false;
                                HarpyToast.show(activity, theme,
                                        HarpyI18n.t("action.failed", "action failed"),
                                        false);
                            }
                        });
                    }
                });
    }

    private void toggleMute() {
        if (relationshipInFlight || resolvedUserId.isEmpty() || !HarpyBackend.isReady()) return;
        relationshipInFlight = true;
        final boolean next = !isMuting;
        HarpyBackend.get().users().setMuting(resolvedUserId, next, new BackendTypes.Callback<Boolean>() {
                    @Override
                    public void onSuccess(final Boolean ok) {
                if (destroyed) return;
                activity.runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        relationshipInFlight = false;
                        if (ok != null && ok.booleanValue()) {
                            isMuting = next;
                            HarpyToast.show(activity, theme,
                                    HarpyI18n.t(isMuting ? "profile.muted" : "profile.unmuted",
                                            isMuting ? "muted" : "unmuted"),
                                    false);
                        } else {
                            HarpyToast.show(activity, theme,
                                    HarpyI18n.t("action.failed", "action failed"),
                                    false);
                        }
                    }
                });
            
                    }

                    @Override
                    public void onError(BackendTypes.Error err) {
                        final Boolean ok = Boolean.FALSE;

                if (destroyed) return;
                activity.runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        relationshipInFlight = false;
                        if (ok != null && ok.booleanValue()) {
                            isMuting = next;
                            HarpyToast.show(activity, theme,
                                    HarpyI18n.t(isMuting ? "profile.muted" : "profile.unmuted",
                                            isMuting ? "muted" : "unmuted"),
                                    false);
                        } else {
                            HarpyToast.show(activity, theme,
                                    HarpyI18n.t("action.failed", "action failed"),
                                    false);
                        }
                    }
                });
            
                    }
                });
    }

    private void confirmBlock() {
        if (activity.isFinishing() || activity.isDestroyed()) return;
        final boolean next = !isBlocking;
        String handle = str(seed.authorHandle);
        new HarpyDialog.Builder(activity, theme)
                .tag("f4t_profile_block_dialog")
                .title(HarpyI18n.t(next ? "profile.block_title" : "profile.unblock_title",
                        next ? "block account?" : "unblock account?"))
                .message(HarpyI18n.tf(next ? "profile.block_message"
                                : "profile.unblock_message",
                        next ? "@%s will be blocked." : "unblock @%s?", handle))
                .negativeButton(HarpyI18n.t("common.cancel", "cancel"), null)
                .positiveButton(HarpyI18n.t(next ? "profile.block" : "profile.unblock",
                        next ? "block" : "unblock"),
                        next,
                        new View.OnClickListener() {
                            @Override
                            public void onClick(View v) {
                                if (relationshipInFlight || resolvedUserId.isEmpty()
                                        || !HarpyBackend.isReady()) return;
                                relationshipInFlight = true;
                                HarpyBackend.get().users().setBlocking(resolvedUserId, next, new BackendTypes.Callback<Boolean>() {
                    @Override
                    public void onSuccess(final Boolean ok) {
                                                if (destroyed) return;
                                                activity.runOnUiThread(new Runnable() {
                                                    @Override
                                                    public void run() {
                                                        relationshipInFlight = false;
                                                        if (ok != null && ok.booleanValue()) {
                                                            isBlocking = next;
                                                            if (isBlocking) isFollowing = false;
                                                            paintFollow(theme);
                                                            HarpyToast.show(activity,
                                                                    HarpyI18n.t(isBlocking
                                                                            ? "profile.blocked"
                                                                            : "profile.unblocked",
                                                                            isBlocking
                                                                                    ? "blocked"
                                                                                    : "unblocked"));
                                                        } else {
                                                            HarpyToast.show(activity, theme,
                                                                    HarpyI18n.t("action.failed",
                                                                            "action failed"),
                                                                    false);
                                                        }
                                                    }
                                                });
                                            
                    }

                    @Override
                    public void onError(BackendTypes.Error err) {
                        final Boolean ok = Boolean.FALSE;

                                                if (destroyed) return;
                                                activity.runOnUiThread(new Runnable() {
                                                    @Override
                                                    public void run() {
                                                        relationshipInFlight = false;
                                                        if (ok != null && ok.booleanValue()) {
                                                            isBlocking = next;
                                                            if (isBlocking) isFollowing = false;
                                                            paintFollow(theme);
                                                            HarpyToast.show(activity,
                                                                    HarpyI18n.t(isBlocking
                                                                            ? "profile.blocked"
                                                                            : "profile.unblocked",
                                                                            isBlocking
                                                                                    ? "blocked"
                                                                                    : "unblocked"));
                                                        } else {
                                                            HarpyToast.show(activity, theme,
                                                                    HarpyI18n.t("action.failed",
                                                                            "action failed"),
                                                                    false);
                                                        }
                                                    }
                                                });
                                            
                    }
                });
                            }
                        })
                .show();
    }

    @Override
    public void onWindowSizeChanged(HarpyLayout layout) {
        if (destroyed || rootView == null) return;
        if (bannerView != null) {
            android.view.ViewGroup.LayoutParams lp = bannerView.getLayoutParams();
            if (lp != null) {
                int nextHeight = computeBannerHeight();
                if (lp.height != nextHeight) {
                    lp.height = nextHeight;
                    bannerView.setLayoutParams(lp);
                }
            }
        }
        if (collapsibleHeader != null) {
            collapsibleHeader.requestLayout();
            collapsibleHeader.post(new Runnable() {
                @Override
                public void run() {
                    if (!destroyed) updateHeaderGeometry();
                }
            });
        }
        rebuildMediaContent();
        notifyTweetAdapters();
    }

    @Override
    public void onThemeChanged(HarpyTheme newTheme) {
        theme = newTheme;
        if (backView != null) HarpyIcons.setColor(backView, theme.text);
        if (listsBtn != null) HarpyIcons.setColor(listsBtn, theme.text);
        paintOverlayCard(backCard, theme);
        paintOverlayCard(listsCard, theme);
        paintOverlayCard(moreCard, theme);
        if (moreBtn != null) HarpyIcons.setColor(moreBtn, theme.text);
        if (verifiedIcon != null) HarpyIcons.setColor(verifiedIcon, theme.accent);
        if (nameView != null) nameView.setTextColor(theme.text);
        if (handleView != null) handleView.setTextColor(theme.text);
        if (descView != null) {
            descView.setTextColor(theme.text);
            String bio = str(seed.authorDescription);
            if (!bio.isEmpty()) styleBioEntities(descView, bio);
        }
        if (followingCountView != null) followingCountView.setTextColor(theme.text);
        if (followersCountView != null) followersCountView.setTextColor(theme.text);
        if (joinedView != null) {
            joinedView.setTextColor(theme.subtext);
            if (joinedView.getTag() instanceof ImageView) {
                HarpyIcons.setColor((ImageView) joinedView.getTag(), theme.subtext);
            }
        }
        if (websiteView != null) {
            websiteView.setTextColor(theme.secondary);
            if (websiteView.getTag() instanceof ImageView) {
                HarpyIcons.setColor((ImageView) websiteView.getTag(), theme.subtext);
            }
        }
        if (translateBtn != null) HarpyIcons.setColor(translateBtn, theme.text);
        paintBanner(theme);
        paintAvatarRing(theme);
        paintPinnedBackdrop(theme);
        paintFollow(theme);
        bindProfileActionRow();
        refreshTabs();
        restyleActionCards();
        for (int i = 0; i < tabPulls.length; i++) {
            if (tabPulls[i] != null) tabPulls[i].setTheme(theme);
        }
        notifyTweetAdapters();
        rebuildMediaContent();
        applyCollapse(lastCollapseOffset);
    }

    @Override
    public String routeKey() {
        String h = seed != null ? str(seed.authorHandle) : "";
        return h.isEmpty() ? "" : "profile:" + h.toLowerCase(java.util.Locale.ROOT);
    }

    @Override
    public boolean onBackPressed() {
        if (removeOverlayByTag("f4t_profile_menu")) return true;
        if (removeOverlayByTag("f4t_profile_filter")) return true;
        host.onProfileBack();
        return true;
    }

    // ---- TweetCardView.Listener ----

    @Override
    public void onOpenTweet(TweetModel clicked) {
        host.openTweetDetail(clicked);
    }

    @Override
    public void onOpenAuthor(TweetModel clicked) {
        // Already on a profile page.
    }

    @Override
    public void onMediaClick(TweetModel clicked, int index) {
        NavIntents.openMedia(activity, clicked, index);
    }

    @Override
    public void onRetweetMenu(final TweetModel clicked, View anchor) {
        RetweetPopup.show(anchor, theme, clicked, new RetweetPopup.Listener() {
            @Override
            public void onRetweetToggled(TweetModel model) {
                notifyTweetAdapters();
            }

            @Override
            public void onQuote(TweetModel model) {
                host.openQuote(model);
            }

            @Override
            public void onViewRetweeters(TweetModel model) {
                host.openRetweeters(model);
            }
        });
    }

    @Override
    public void onMediaLongClick(TweetModel clicked, int index) {
        if (clicked != null && index >= 0 && index < clicked.mediaUrls.size()) {
            MediaActionsSheet.show(activity, theme, clicked.mediaUrls.get(index));
        }
    }

    @Override
    public void onLike(TweetModel clicked) {
        if (clicked == null) return;
        clicked.liked = !clicked.liked;
        if (clicked.likeCount >= 0) {
            clicked.likeCount += clicked.liked ? 1 : -1;
            if (clicked.likeCount < 0) clicked.likeCount = 0;
        }
        PostActions.setLiked(clicked, clicked.liked, new Runnable() {
            @Override
            public void run() {
                notifyTweetAdapters();
            }
        });
        notifyTweetAdapters();
    }

    @Override
    public void onTranslate(final TweetModel model) {
        if (model == null) return;
        if (!model.translatedText.isEmpty()) {
            model.translatedText = "";
            model.translatedFromLang = "";
            notifyTweetAdapters();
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
                                if (result != null && result.handledExternally) return;
                                if (result != null && !result.text.isEmpty()) {
                                    model.translatedText = result.text;
                                    model.translatedFromLang = result.sourceLanguage;
                                    notifyTweetAdapters();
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
                                if (result != null && result.handledExternally) return;
                                if (result != null && !result.text.isEmpty()) {
                                    model.translatedText = result.text;
                                    model.translatedFromLang = result.sourceLanguage;
                                    notifyTweetAdapters();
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
    @Override
    public void onReply(TweetModel clicked) {
        host.openReply(clicked);
    }

    @Override
    public void onMore(TweetModel clicked) {
        TweetActionsSheet.show(activity, theme, clicked,
                new TweetActionsSheet.Listener() {
                    @Override
                    public void onReply(TweetModel model) {
                        host.openReply(model);
                    }

                    @Override
                    public void onQuote(TweetModel model) {
                        host.openQuote(model);
                    }

                    @Override
                    public void onDeleted(TweetModel model) {
                        removeHiddenModel(model);
                    }
                });
    }

    private void removeHiddenModel(TweetModel model) {
        if (model == null || model.tweetId <= 0L) return;
        removeModelById(authorTweets, model.tweetId);
        removeModelById(mentionTweets, model.tweetId);
        for (java.util.List<TweetModel> extra : extraTabModels.values()) {
            removeModelById(extra, model.tweetId);
        }
        rebuildFilteredTimeline();
        updateTimelineTabState();
        if (isSelfProfile) updateMentionsTabState();
        for (int i = 0; i < tabAdapters.length; i++) {
            if (tabAdapters[i] != null) tabAdapters[i].notifyDataSetChanged();
        }
        if (activeTabId() == TAB_MEDIA) rebuildMediaContent();
    }

    private static void removeModelById(List<TweetModel> list, long tweetId) {
        if (list == null || tweetId <= 0L) return;
        for (int i = list.size() - 1; i >= 0; i--) {
            TweetModel item = list.get(i);
            if (item != null && item.tweetId == tweetId) list.remove(i);
        }
    }

    private void makeCircular(ImageView view) {
        view.setOutlineProvider(new ViewOutlineProvider() {
            @Override
            public void getOutline(View target, android.graphics.Outline outline) {
                outline.setOval(0, 0, target.getWidth(), target.getHeight());
            }
        });
        view.setClipToOutline(true);
    }

    private int dp(float value) {
        return HarpySpacing.dp(activity, value);
    }

    private static String str(String value) {
        return value != null ? value : "";
    }

    private final class TweetAdapter extends BaseAdapter {

        static final int MODE_TWEETS = 0;
        static final int MODE_LOADING = 1;
        static final int MODE_ERROR = 2;
        static final int MODE_EMPTY = 3;

        final int tabId;
        final List<TweetModel> models;
        int mode = MODE_TWEETS;
        String emptyLabel = "";

        TweetAdapter(int tabId, List<TweetModel> models) {
            this.tabId = tabId;
            this.models = models;
        }

        @Override
        public int getCount() {
            if (mode == MODE_LOADING) return 4;
            if (mode == MODE_TWEETS) return models.size();
            return 1;
        }

        @Override
        public Object getItem(int position) {
            if (mode == MODE_TWEETS && position >= 0 && position < models.size()) {
                return models.get(position);
            }
            return null;
        }

        @Override
        public long getItemId(int position) {
            return position;
        }

        @Override
        public boolean hasStableIds() {
            return false;
        }

        @Override
        public int getViewTypeCount() {
            return 2;
        }

        @Override
        public int getItemViewType(int position) {
            return mode == MODE_TWEETS ? 0 : 1;
        }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            if (mode == MODE_TWEETS) {
                TweetCardView card;
                if (convertView instanceof TweetCardView) {
                    card = (TweetCardView) convertView;
                } else {
                    card = new TweetCardView(parent.getContext(), theme,
                            UserProfilePage.this);
                    card.setLayoutParams(new AbsListView.LayoutParams(-1, -2));
                }
                card.setTheme(theme);
                card.bind(models.get(position));
                return card;
            }
            if (mode == MODE_LOADING) {
                View placeholder = Shimmer.tweetPlaceholder(activity, theme);
                placeholder.setLayoutParams(new AbsListView.LayoutParams(-1, -2));
                return placeholder;
            }
            if (mode == MODE_ERROR) {
                ErrorRetryView retry = new ErrorRetryView(activity, theme, null,
                        profileUserErrorDetail,
                        new Runnable() {
                            @Override
                            public void run() {
                                retryTab(tabId);
                            }
                        });
                retry.setLayoutParams(new AbsListView.LayoutParams(-1, -2));
                return retry;
            }
            TextView empty = new TextView(activity);
            empty.setText(emptyLabel != null && !emptyLabel.isEmpty()
                    ? emptyLabel : HarpyI18n.t("profile.no_tweets", "no tweets found"));
            empty.setTextSize(16);
            empty.setTypeface(Fonts.openSans(activity, false));
            empty.setTextColor(theme.text);
            empty.setGravity(Gravity.CENTER);
            empty.setPadding(dp(16), dp(48), dp(16), dp(48));
            empty.setLayoutParams(new AbsListView.LayoutParams(-1, -2));
            return empty;
        }
    }

    /** Horizontal pager keeping one page attached. */
    private static final class ProfilePager extends FrameLayout {

        interface Listener {
            void onPageSelected(int index);
        }

        private final ArrayList<View> pages = new ArrayList<>();
        private final int touchSlop;
        private final int minFling;
        private Listener listener;
        private int currentIndex;
        private int activePointerId = MotionEvent.INVALID_POINTER_ID;
        private float downX;
        private float downY;
        private boolean dragging;
        private int targetIndex = -1;
        private boolean animating;
        private VelocityTracker velocityTracker;

        ProfilePager(android.content.Context context) {
            super(context);
            ViewConfiguration config = ViewConfiguration.get(context);
            touchSlop = config.getScaledTouchSlop();
            minFling = config.getScaledMinimumFlingVelocity() * 3;
            setClipChildren(true);
        }

        void setListener(Listener listener) {
            this.listener = listener;
        }

        void addPage(View page) {
            pages.add(page);
            addView(page, new LayoutParams(-1, -1));
            page.setVisibility(pages.size() == 1 ? VISIBLE : INVISIBLE);
        }

        void selectPage(final int index, boolean animate) {
            if (index < 0 || index >= pages.size()) return;
            if (animating) settleImmediately();
            if (index == currentIndex) return;
            final View oldPage = pages.get(currentIndex);
            final View newPage = pages.get(index);
            int width = getWidth();
            int direction = index > currentIndex ? 1 : -1;
            if (!animate || width <= 0) {
                oldPage.setVisibility(INVISIBLE);
                oldPage.setTranslationX(0f);
                newPage.setVisibility(VISIBLE);
                newPage.setTranslationX(0f);
                currentIndex = index;
                if (listener != null) listener.onPageSelected(index);
                return;
            }
            animating = true;
            newPage.setVisibility(VISIBLE);
            newPage.setTranslationX(direction > 0 ? width : -width);
            oldPage.animate().cancel();
            newPage.animate().cancel();
            oldPage.animate().translationX(-direction * width).setDuration(200)
                    .setInterpolator(new DecelerateInterpolator()).start();
            newPage.animate().translationX(0f).setDuration(200)
                    .setInterpolator(new DecelerateInterpolator())
                    .withEndAction(new Runnable() {
                        @Override
                        public void run() {
                            if (!animating) return;
                            animating = false;
                            oldPage.setVisibility(INVISIBLE);
                            oldPage.setTranslationX(0f);
                            newPage.setTranslationX(0f);
                        }
                    }).start();
            currentIndex = index;
            if (listener != null) listener.onPageSelected(index);
        }

        private void settleImmediately() {
            boolean wasAnimating = animating;
            animating = false;
            for (int i = 0; i < pages.size(); i++) {
                View page = pages.get(i);
                if (wasAnimating) page.animate().cancel();
                page.setVisibility(i == currentIndex ? VISIBLE : INVISIBLE);
                page.setTranslationX(0f);
            }
        }

        private void resetTouch() {
            activePointerId = MotionEvent.INVALID_POINTER_ID;
            dragging = false;
            targetIndex = -1;
            if (velocityTracker != null) {
                velocityTracker.recycle();
                velocityTracker = null;
            }
        }

        private boolean beginDrag(float dx) {
            int width = getWidth();
            if (width <= 0) return false;
            int direction = dx < 0 ? 1 : -1;
            int candidate = currentIndex + direction;
            if (candidate < 0 || candidate >= pages.size()) {
                targetIndex = -1;
                return false;
            }
            targetIndex = candidate;
            View current = pages.get(currentIndex);
            View next = pages.get(candidate);
            next.setVisibility(VISIBLE);
            next.setTranslationX(direction > 0 ? width : -width);
            current.setTranslationX(0f);
            return true;
        }

        private void updateDrag(float x) {
            if (!dragging) return;
            View current = pages.get(currentIndex);
            if (targetIndex < 0) {
                current.setTranslationX((x - downX) * 0.18f);
                return;
            }
            int width = Math.max(1, getWidth());
            int direction = targetIndex > currentIndex ? 1 : -1;
            float dx = x - downX;
            if (direction > 0) {
                dx = Math.min(0f, Math.max(-width, dx));
            } else {
                dx = Math.max(0f, Math.min(width, dx));
            }
            current.setTranslationX(dx);
            pages.get(targetIndex).setTranslationX(direction > 0 ? width + dx : -width + dx);
        }

        private void finishDrag(boolean allowCommit) {
            if (!dragging) {
                if (pages.size() > 0) pages.get(currentIndex).setTranslationX(0f);
                return;
            }
            final int from = currentIndex;
            final int to = targetIndex;
            final View current = pages.get(from);
            int width = Math.max(1, getWidth());
            float dx = current.getTranslationX();
            float velocityX = 0f;
            if (velocityTracker != null) {
                velocityTracker.computeCurrentVelocity(1000);
                velocityX = velocityTracker.getXVelocity(activePointerId);
            }
            boolean commit = allowCommit && to >= 0
                    && (Math.abs(dx) > width * 0.25f
                    || (to > from && velocityX < -minFling)
                    || (to < from && velocityX > minFling));
            if (commit) {
                final View oldPage = current;
                final View newPage = pages.get(to);
                final int direction = to > from ? 1 : -1;
                animating = true;
                oldPage.animate().cancel();
                newPage.animate().cancel();
                oldPage.animate().translationX(-direction * width).setDuration(180)
                        .setInterpolator(new DecelerateInterpolator()).start();
                newPage.animate().translationX(0f).setDuration(180)
                        .setInterpolator(new DecelerateInterpolator())
                        .withEndAction(new Runnable() {
                            @Override
                            public void run() {
                                if (!animating || currentIndex != to) return;
                                animating = false;
                                oldPage.setVisibility(INVISIBLE);
                                oldPage.setTranslationX(0f);
                                newPage.setTranslationX(0f);
                            }
                        }).start();
                currentIndex = to;
                if (listener != null) listener.onPageSelected(to);
            } else {
                final int stayIndex = from;
                final View neighbor = to >= 0 && to != from ? pages.get(to) : null;
                final int direction = to > from ? 1 : (to < from ? -1 : 0);
                animating = true;
                current.animate().cancel();
                current.animate().translationX(0f).setDuration(160)
                        .setInterpolator(new DecelerateInterpolator())
                        .withEndAction(new Runnable() {
                            @Override
                            public void run() {
                                if (!animating || currentIndex != stayIndex) return;
                                animating = false;
                                current.setTranslationX(0f);
                                if (neighbor != null) {
                                    neighbor.setVisibility(INVISIBLE);
                                    neighbor.setTranslationX(0f);
                                }
                            }
                        }).start();
                if (neighbor != null) {
                    neighbor.animate().cancel();
                    neighbor.animate().translationX(direction > 0 ? width : -width)
                            .setDuration(160)
                            .setInterpolator(new DecelerateInterpolator()).start();
                }
            }
            dragging = false;
            targetIndex = -1;
        }

        @Override
        public boolean onInterceptTouchEvent(MotionEvent ev) {
            int count = pages.size();
            if (count <= 1 || animating) return false;
            int action = ev.getActionMasked();
            switch (action) {
                case MotionEvent.ACTION_DOWN:
                    downX = ev.getX();
                    downY = ev.getY();
                    activePointerId = ev.getPointerId(0);
                    dragging = false;
                    targetIndex = -1;
                    if (velocityTracker == null) {
                        velocityTracker = VelocityTracker.obtain();
                    } else {
                        velocityTracker.clear();
                    }
                    velocityTracker.addMovement(ev);
                    return false;
                case MotionEvent.ACTION_MOVE: {
                    if (activePointerId == MotionEvent.INVALID_POINTER_ID) return false;
                    int index = ev.findPointerIndex(activePointerId);
                    if (index < 0) return false;
                    if (velocityTracker != null) velocityTracker.addMovement(ev);
                    float x = ev.getX(index);
                    float y = ev.getY(index);
                    float dx = x - downX;
                    float dy = y - downY;
                    if (!dragging && Math.abs(dx) > touchSlop
                            && Math.abs(dx) > Math.abs(dy) * 1.4f) {
                        if (beginDrag(dx)) {
                            dragging = true;
                            ViewGroup parent = (ViewGroup) getParent();
                            if (parent != null) {
                                parent.requestDisallowInterceptTouchEvent(true);
                            }
                            return true;
                        }
                        return false;
                    }
                    return false;
                }
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL:
                    resetTouch();
                    return false;
                default:
                    return false;
            }
        }

        @Override
        public boolean onTouchEvent(MotionEvent ev) {
            int count = pages.size();
            if (count <= 1) return false;
            int action = ev.getActionMasked();
            if (action == MotionEvent.ACTION_DOWN) {
                if (animating) return true;
                downX = ev.getX();
                downY = ev.getY();
                activePointerId = ev.getPointerId(0);
                dragging = false;
                targetIndex = -1;
                if (velocityTracker == null) {
                    velocityTracker = VelocityTracker.obtain();
                } else {
                    velocityTracker.clear();
                }
                velocityTracker.addMovement(ev);
                return true;
            }
            if (animating || activePointerId == MotionEvent.INVALID_POINTER_ID) {
                return true;
            }
            int index = ev.findPointerIndex(activePointerId);
            if (index < 0) return true;
            float x = ev.getX(index);
            float y = ev.getY(index);
            if (velocityTracker != null) velocityTracker.addMovement(ev);
            switch (action) {
                case MotionEvent.ACTION_MOVE:
                    if (!dragging) {
                        float dx = x - downX;
                        float dy = y - downY;
                        if (Math.abs(dx) > touchSlop
                                && Math.abs(dx) > Math.abs(dy) * 1.4f) {
                            if (beginDrag(dx)) dragging = true;
                        }
                    }
                    if (dragging) updateDrag(x);
                    return true;
                case MotionEvent.ACTION_POINTER_UP: {
                    int pointerIndex = ev.getActionIndex();
                    if (ev.getPointerId(pointerIndex) == activePointerId) {
                        int newIndex = pointerIndex == 0 ? 1 : 0;
                        if (newIndex < ev.getPointerCount()) {
                            activePointerId = ev.getPointerId(newIndex);
                            float currentTx = dragging
                                    ? pages.get(currentIndex).getTranslationX() : 0f;
                            downX = ev.getX(newIndex) - currentTx;
                            downY = ev.getY(newIndex);
                        }
                    }
                    return true;
                }
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL:
                    finishDrag(action == MotionEvent.ACTION_UP);
                    resetTouch();
                    return true;
                default:
                    return true;
            }
        }

        @Override
        protected void onDetachedFromWindow() {
            settleImmediately();
            if (velocityTracker != null) {
                velocityTracker.recycle();
                velocityTracker = null;
            }
            super.onDetachedFromWindow();
        }
    }

    @Override
    public void onShow() {
        if (destroyed || !HarpyBackend.isReady()) return;
        // Retry active tab if initial fetch did not run.
        ensureTabLoaded(activeTabId());
    }

    @Override
    public void onFilterStateChanged() {
        if (destroyed) return;
        rebuildFilteredTimeline();
        restyleTimelineFilterIcon();
        updateTimelineTabState();
    }

    @Override
    public void onDestroy() {
        destroyed = true;
        removeOverlayByTag("f4t_profile_menu");
        removeOverlayByTag("f4t_profile_filter");
        if (pager != null) pager.settleImmediately();
    }
}
