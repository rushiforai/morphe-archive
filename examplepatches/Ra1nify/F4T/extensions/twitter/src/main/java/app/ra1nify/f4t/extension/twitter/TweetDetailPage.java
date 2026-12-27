package app.ra1nify.f4t.extension.twitter;

import android.app.Activity;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AbsListView;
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

/**
 * Focus tweet page: the detail-mode card plus the host CONVERSATION reply stream
 * when it has been captured; otherwise an honest empty state with a host jump.
 * Replies are rendered through a recycling ListView; the focal card and parent
 * chain live in the list header.
 */
final class TweetDetailPage implements HarpyPage, TweetCardView.Listener {

    interface Host {
        void onDetailBack();

        void openTweetDetail(TweetModel model);

        void openReply(TweetModel model);

        void openQuote(TweetModel model);

        void openRetweeters(TweetModel model);

        void openArticle(String articleRestId);

        void openAuthor(TweetModel model);
    }

    private static final int MAX_PARENT_DEPTH = 50;

    private final Activity activity;
    private TweetDetailPage.Host host;
    private TweetModel model;
    private HarpyTheme theme;
    private final int topInsetPx;
    private Runnable inlineBackHandler;
    private final ExecutorService convertPool = Executors.newSingleThreadExecutor();

    private View rootView;
    private ListView repliesList;
    private LinearLayout headerView;
    private LinearLayout footerView;
    private ReplyAdapter replyAdapter;
    private TweetCardView card;
    private TextView titleView;
    private ImageView backView;
    private ImageView infoIcon;
    private TextView infoView;
    private TextView emptyView;
    private TextView noteView;
    private TextView openButton;
    private LinearLayout parentBox;
    private View focalShimmer;
    private ErrorRetryView focalErrorView;
    private ErrorRetryView repliesErrorView;
    private TextView repliesLoadMoreErrorView;
    private boolean repliesLoadMoreFailed;
    private boolean parentChainFailed;
    private boolean repliesLoadError;
    private boolean repliesLoading;
    private LinearLayout repliesLoadingBox;
    private String repliesNextCursor = "";
    private boolean loadingMoreReplies;
    private final List<TweetModel> allReplies = new ArrayList<>();
    private volatile boolean destroyed;

    TweetDetailPage(Activity activity, Host host, TweetModel model, HarpyTheme theme,
                    int topInsetPx) {
        this.activity = activity;
        this.host = host;
        this.model = model;
        this.theme = theme;
        this.topInsetPx = topInsetPx;
    }

    void setHost(TweetDetailPage.Host host) {
        this.host = host;
    }

    void setInlineBackHandler(Runnable handler) {
        inlineBackHandler = handler;
    }

    TweetModel getModel() {
        return model;
    }

    private void handleBackAction() {
        if (inlineBackHandler != null) {
            inlineBackHandler.run();
            return;
        }
        if (host != null) host.onDetailBack();
    }

    @Override
    public View onCreateView() {
        if (rootView != null) return rootView;
        ListView list = new ListView(activity);
        repliesList = list;
        list.setBackgroundColor(android.graphics.Color.TRANSPARENT);
        list.setCacheColorHint(android.graphics.Color.TRANSPARENT);
        list.setDivider(null);
        list.setDividerHeight(0);
        list.setSelector(android.R.color.transparent);
        list.setClipToPadding(false);
        list.setPadding(0, 0, 0, dp(24));
        list.setVerticalScrollBarEnabled(true);

        headerView = new LinearLayout(activity);
        headerView.setOrientation(LinearLayout.VERTICAL);
        headerView.setPadding(dp(16), 0, dp(16), 0);
        headerView.setLayoutParams(new AbsListView.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        View topSpacer = new View(activity);
        topSpacer.setLayoutParams(new LinearLayout.LayoutParams(-1, topInsetPx));
        headerView.addView(topSpacer);

        LinearLayout header = new LinearLayout(activity);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        backView = HarpyIcons.create(activity, HarpyIcons.Icon.BACK_CHEVRON,
                dp(20), theme.text);
        backView.setPadding(dp(14), dp(14), dp(14), dp(14));
        backView.setLayoutParams(new LinearLayout.LayoutParams(dp(48), dp(48)));
        backView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                handleBackAction();
            }
        });
        HarpyA11y.button(backView, HarpyI18n.t("common.back", "back"));
        header.addView(backView);
        titleView = new TextView(activity);
        titleView.setText(HarpyI18n.t("detail.title", "tweet"));
        titleView.setTextSize(20);
        titleView.setTypeface(Fonts.comfortaaLight(activity));
        titleView.setTextColor(theme.text);
        titleView.setGravity(Gravity.CENTER);
        header.addView(titleView, new LinearLayout.LayoutParams(0, -2, 1f));
        View headerSpacer = new View(activity);
        header.addView(headerSpacer, new LinearLayout.LayoutParams(dp(40), 1));
        headerView.addView(header);

        parentBox = new LinearLayout(activity);
        parentBox.setOrientation(LinearLayout.VERTICAL);
        parentBox.setVisibility(View.GONE);
        headerView.addView(parentBox, new LinearLayout.LayoutParams(-1, -2));

        card = new TweetCardView(activity, theme, this);
        card.setDetailMode(true);
        card.bind(model);
        LinearLayout.LayoutParams cardParams = new LinearLayout.LayoutParams(-1, -2);
        cardParams.topMargin = dp(8);
        headerView.addView(card, cardParams);

        if (model != null && model.articleRestId != null && !model.articleRestId.isEmpty()) {
            final String articleId = model.articleRestId;
            LinearLayout articleRow = new LinearLayout(activity);
            articleRow.setOrientation(LinearLayout.VERTICAL);
            articleRow.setPadding(dp(16), dp(12), dp(16), dp(12));
            articleRow.setBackground(HarpyButtons.cardRipple(activity, theme));
            TextView articleTitle = new TextView(activity);
            articleTitle.setText(model.articleTitle != null && !model.articleTitle.isEmpty()
                    ? model.articleTitle
                    : HarpyI18n.t("tweet.article", "article"));
            articleTitle.setTextColor(theme.text);
            articleTitle.setTextSize(16);
            articleTitle.setTypeface(articleTitle.getTypeface(), android.graphics.Typeface.BOLD);
            articleRow.addView(articleTitle);
            if (model.articlePreviewText != null && !model.articlePreviewText.isEmpty()) {
                TextView articlePreview = new TextView(activity);
                articlePreview.setText(model.articlePreviewText);
                articlePreview.setTextColor(theme.subtext);
                articlePreview.setTextSize(14);
                LinearLayout.LayoutParams previewParams =
                        new LinearLayout.LayoutParams(-1, -2);
                previewParams.topMargin = dp(4);
                articleRow.addView(articlePreview, previewParams);
            }
            articleRow.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    host.openArticle(articleId);
                }
            });
            LinearLayout.LayoutParams articleParams = new LinearLayout.LayoutParams(-1, -2);
            articleParams.topMargin = dp(8);
            headerView.addView(articleRow, articleParams);
        }

        focalShimmer = Shimmer.tweetPlaceholder(activity, theme);
        focalShimmer.setVisibility(View.GONE);
        LinearLayout.LayoutParams shimmerParams = new LinearLayout.LayoutParams(-1, -2);
        shimmerParams.topMargin = dp(8);
        headerView.addView(focalShimmer, shimmerParams);

        focalErrorView = new ErrorRetryView(activity, theme, null, new Runnable() {
            @Override
            public void run() {
                loadRepliesViaGraphql();
            }
        });
        focalErrorView.setVisibility(View.GONE);
        LinearLayout.LayoutParams focalErrParams = new LinearLayout.LayoutParams(-1, -2);
        focalErrParams.topMargin = dp(8);
        headerView.addView(focalErrorView, focalErrParams);

        if (isSeedOnlyModel(model) && HarpyBackend.isReady()) {
            card.setVisibility(View.GONE);
            focalShimmer.setVisibility(View.VISIBLE);
        }

        LinearLayout infoRow = new LinearLayout(activity);
        infoRow.setOrientation(LinearLayout.HORIZONTAL);
        infoRow.setGravity(Gravity.CENTER_VERTICAL);
        infoRow.setPadding(dp(16), dp(8), dp(16), dp(8));
        FrameLayout iconSlot = new FrameLayout(activity);
        iconSlot.setLayoutParams(new LinearLayout.LayoutParams(dp(40), dp(24)));
        infoIcon = HarpyIcons.create(activity, HarpyIcons.Icon.REPLY_ALL,
                dp(18 + theme.fontDelta), theme.text);
        iconSlot.addView(infoIcon, new FrameLayout.LayoutParams(dp(18 + theme.fontDelta),
                dp(18 + theme.fontDelta), Gravity.CENTER));
        infoRow.addView(iconSlot);
        infoView = new TextView(activity);
        infoView.setText(HarpyI18n.t("detail.replies", "replies"));
        infoView.setTextSize(16);
        infoView.setTypeface(Fonts.comfortaaLight(activity));
        infoView.setTextColor(theme.text);
        LinearLayout.LayoutParams infoParams = new LinearLayout.LayoutParams(-2, -2);
        infoParams.leftMargin = dp(16);
        infoView.setLayoutParams(infoParams);
        infoRow.addView(infoView);
        LinearLayout.LayoutParams infoRowParams =
                new LinearLayout.LayoutParams(-1, -2);
        infoRowParams.topMargin = dp(8);
        headerView.addView(infoRow, infoRowParams);

        footerView = new LinearLayout(activity);
        footerView.setOrientation(LinearLayout.VERTICAL);
        footerView.setPadding(dp(16), 0, dp(16), dp(24));
        footerView.setLayoutParams(new AbsListView.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        repliesLoadingBox = new LinearLayout(activity);
        repliesLoadingBox.setOrientation(LinearLayout.VERTICAL);
        repliesLoadingBox.setVisibility(View.GONE);
        for (int i = 0; i < 3; i++) {
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
            if (i > 0) lp.topMargin = dp(12);
            repliesLoadingBox.addView(Shimmer.tweetPlaceholder(activity, theme), lp);
        }
        footerView.addView(repliesLoadingBox, new LinearLayout.LayoutParams(-1, -2));

        emptyView = new TextView(activity);
        emptyView.setText(HarpyI18n.t("detail.no_replies", "no replies exist"));
        emptyView.setTextSize(16);
        emptyView.setTypeface(Fonts.openSans(activity, false));
        emptyView.setTextColor(theme.text);
        emptyView.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams emptyParams =
                new LinearLayout.LayoutParams(-1, -2);
        emptyParams.topMargin = dp(32);
        footerView.addView(emptyView, emptyParams);

        noteView = new TextView(activity);
        noteView.setText(HarpyI18n.t("detail.replies_not_captured",
                "Replies are not captured from the host yet."));
        noteView.setTextSize(13);
        noteView.setTypeface(Fonts.openSans(activity, false));
        noteView.setTextColor(theme.subtext);
        noteView.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams noteParams =
                new LinearLayout.LayoutParams(-1, -2);
        noteParams.topMargin = dp(8);
        footerView.addView(noteView, noteParams);

        repliesErrorView = new ErrorRetryView(activity, theme, null, new Runnable() {
            @Override
            public void run() {
                repliesLoadError = false;
                if (repliesErrorView != null) repliesErrorView.setVisibility(View.GONE);
                loadRepliesViaGraphql();
            }
        });
        repliesErrorView.setVisibility(View.GONE);
        LinearLayout.LayoutParams errParams = new LinearLayout.LayoutParams(-1, -2);
        errParams.topMargin = dp(12);
        footerView.addView(repliesErrorView, errParams);

        repliesLoadMoreErrorView = new TextView(activity);
        repliesLoadMoreErrorView.setText(HarpyI18n.t("detail.load_more_failed",
                "couldn't load more replies — tap to retry"));
        repliesLoadMoreErrorView.setTextSize(14);
        repliesLoadMoreErrorView.setTypeface(Fonts.openSans(activity, false));
        repliesLoadMoreErrorView.setTextColor(theme.accent);
        repliesLoadMoreErrorView.setGravity(Gravity.CENTER);
        repliesLoadMoreErrorView.setPadding(dp(16), dp(12), dp(16), dp(12));
        repliesLoadMoreErrorView.setClickable(true);
        repliesLoadMoreErrorView.setVisibility(View.GONE);
        HarpyA11y.button(repliesLoadMoreErrorView, HarpyI18n.t("detail.load_more_failed",
                "couldn't load more replies — tap to retry"));
        repliesLoadMoreErrorView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                repliesLoadMoreFailed = false;
                if (repliesLoadMoreErrorView != null) {
                    repliesLoadMoreErrorView.setVisibility(View.GONE);
                }
                loadMoreReplies();
            }
        });
        LinearLayout.LayoutParams loadMoreErrParams =
                new LinearLayout.LayoutParams(-1, -2);
        loadMoreErrParams.topMargin = dp(8);
        footerView.addView(repliesLoadMoreErrorView, loadMoreErrParams);

        openButton = new TextView(activity);
        openButton.setText(HarpyI18n.t("common.open_in_x", "open in X"));
        openButton.setTextSize(14);
        openButton.setTypeface(Fonts.comfortaa(activity, false));
        openButton.setGravity(Gravity.CENTER);
        openButton.setPadding(dp(18), dp(10), dp(18), dp(10));
        paintOpenButton(theme);
        openButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                NavIntents.openTweet(activity, model);
            }
        });
        LinearLayout.LayoutParams openParams =
                new LinearLayout.LayoutParams(-2, -2);
        openParams.topMargin = dp(16);
        openParams.gravity = Gravity.CENTER_HORIZONTAL;
        footerView.addView(openButton, openParams);

        replyAdapter = new ReplyAdapter();
        list.addHeaderView(headerView, null, false);
        list.addFooterView(footerView, null, false);
        list.setAdapter(replyAdapter);
        list.setOnScrollListener(new AbsListView.OnScrollListener() {
            @Override
            public void onScrollStateChanged(AbsListView view, int scrollState) {
            }

            @Override
            public void onScroll(AbsListView view, int firstVisibleItem,
                                 int visibleItemCount, int totalItemCount) {
                if (destroyed || loadingMoreReplies || repliesLoading) return;
                if (repliesLoadMoreFailed) return;
                if (repliesNextCursor == null || repliesNextCursor.isEmpty()) return;
                if (firstVisibleItem + visibleItemCount >= totalItemCount - 3) {
                    loadMoreReplies();
                }
            }
        });
        rootView = list;
        loadRepliesViaGraphql();
        return rootView;
    }

    private void loadRepliesViaGraphql() {
        if (model == null || model.tweetId <= 0 || !HarpyBackend.isReady()) return;
        repliesLoadError = false;
        repliesLoadMoreFailed = false;
        if (repliesLoadMoreErrorView != null) {
            repliesLoadMoreErrorView.setVisibility(View.GONE);
        }
        if (repliesErrorView != null) repliesErrorView.setVisibility(View.GONE);
        if (isSeedOnlyModel(model)) {
            if (card != null) card.setVisibility(View.GONE);
            if (focalErrorView != null) focalErrorView.setVisibility(View.GONE);
            if (focalShimmer != null) focalShimmer.setVisibility(View.VISIBLE);
        }
        repliesLoading = true;
        final long focalId = model.tweetId;
        repliesNextCursor = "";
        allReplies.clear();
        if (replyAdapter != null) replyAdapter.setReplies(allReplies);
        renderReplies(allReplies);
        HarpyBackend.get().timelines().fetchConversation(focalId, null, new BackendTypes.Callback<BackendTypes.PageResult<TweetModel>>() {
                    @Override
                    public void onSuccess(final BackendTypes.PageResult<TweetModel> page) {
                        if (destroyed) return;
                        activity.runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                if (destroyed || replyAdapter == null) return;
                                if (focalShimmer != null) focalShimmer.setVisibility(View.GONE);
                                TweetModel focal = null;
                                List<TweetModel> replies = new ArrayList<>();
                                repliesNextCursor = page.bottomCursor != null ? page.bottomCursor : "";
                                if (page.items != null) {
                                    for (TweetModel item : page.items) {
                                        if (item == null) continue;
                                        if (item.tweetId == focalId) focal = item;
                                        else replies.add(item);
                                    }
                                }
                                if (focal != null && (isSeedOnlyModel(model)
                                        || model == null || model.authorHandle == null
                                        || model.authorHandle.isEmpty())) {
                                    model = focal;
                                    card.bind(model);
                                }
                                if (focalErrorView != null) focalErrorView.setVisibility(View.GONE);
                                if (card != null) card.setVisibility(View.VISIBLE);
                                repliesLoading = false;
                                repliesLoadError = false;
                                allReplies.clear();
                                allReplies.addAll(replies);
                                renderReplies(allReplies);
                                if (noteView != null) noteView.setVisibility(View.GONE);
                                if (model != null && model.parentTweetId > 0) {
                                    loadParentChain(model.parentTweetId, 0,
                                            new ArrayList<TweetModel>());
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
                                if (destroyed || replyAdapter == null) return;
                                if (focalShimmer != null) focalShimmer.setVisibility(View.GONE);
                                boolean focalMissing = isSeedOnlyModel(model);
                                if (focalMissing) {
                                    if (card != null) card.setVisibility(View.GONE);
                                    if (focalErrorView != null) {
                                        focalErrorView.setVisibility(View.VISIBLE);
                                    }
                                } else {
                                    if (focalErrorView != null) {
                                        focalErrorView.setVisibility(View.GONE);
                                    }
                                    if (card != null) card.setVisibility(View.VISIBLE);
                                }
                                repliesLoading = false;
                                repliesLoadError = !focalMissing;
                                allReplies.clear();
                                renderReplies(allReplies);
                                if (noteView != null) noteView.setVisibility(View.GONE);
                                if (model != null && model.parentTweetId > 0) {
                                    loadParentChain(model.parentTweetId, 0,
                                            new ArrayList<TweetModel>());
                                }
                            }
                        });
                    }
                });
    }

    private static boolean isSeedOnlyModel(TweetModel candidate) {
        return candidate != null
                && (candidate.text == null || candidate.text.isEmpty())
                && (candidate.mediaUrls == null || candidate.mediaUrls.isEmpty())
                && candidate.quoted == null;
    }

    private void loadMoreReplies() {
        if (destroyed || loadingMoreReplies || model == null || model.tweetId <= 0
                || repliesNextCursor == null || repliesNextCursor.isEmpty()
                || !HarpyBackend.isReady()) {
            return;
        }
        loadingMoreReplies = true;
        final long focalId = model.tweetId;
        final String cursor = repliesNextCursor;
        HarpyBackend.get().timelines().fetchConversation(focalId, cursor, new BackendTypes.Callback<BackendTypes.PageResult<TweetModel>>() {
                    @Override
                    public void onSuccess(final BackendTypes.PageResult<TweetModel> page) {
                        if (destroyed) return;
                        activity.runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                loadingMoreReplies = false;
                                if (destroyed || replyAdapter == null) return;
                                repliesLoadMoreFailed = false;
                                if (repliesLoadMoreErrorView != null) {
                                    repliesLoadMoreErrorView.setVisibility(View.GONE);
                                }
                                repliesNextCursor = page.bottomCursor != null ? page.bottomCursor : "";
                                boolean added = false;
                                if (page.items != null) {
                                    for (TweetModel item : page.items) {
                                        if (item == null || item.tweetId == focalId) continue;
                                        if (!containsReply(item)) {
                                            allReplies.add(item);
                                            added = true;
                                        }
                                    }
                                }
                                if (added) {
                                    renderReplies(allReplies);
                                    if (noteView != null) noteView.setVisibility(View.GONE);
                                } else {
                                    maybeAutoLoadMore();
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
                                loadingMoreReplies = false;
                                if (destroyed) return;
                                // Keep the cursor so the footer retry can refetch
                                // the same page; it clears only on an empty page.
                                repliesLoadMoreFailed = true;
                                if (repliesLoadMoreErrorView != null) {
                                    repliesLoadMoreErrorView.setVisibility(View.VISIBLE);
                                }
                            }
                        });
                    }
                });
    }

    private boolean containsReply(TweetModel candidate) {
        if (candidate == null) return false;
        for (TweetModel existing : allReplies) {
            if (existing == null) continue;
            if (candidate.tweetId > 0 && existing.tweetId == candidate.tweetId) return true;
            if (candidate.tweetId <= 0 && !candidate.entryId.isEmpty()
                    && candidate.entryId.equals(existing.entryId)) return true;
        }
        return false;
    }

    private void maybeAutoLoadMore() {
        if (destroyed || loadingMoreReplies || repliesLoading || repliesList == null) return;
        if (repliesLoadMoreFailed) return;
        if (repliesNextCursor == null || repliesNextCursor.isEmpty()) return;
        repliesList.post(new Runnable() {
            @Override
            public void run() {
                if (destroyed || loadingMoreReplies || repliesList == null) return;
                if (repliesLoadMoreFailed) return;
                if (repliesNextCursor == null || repliesNextCursor.isEmpty()) return;
                int count = repliesList.getChildCount();
                if (count == 0) return;
                View last = repliesList.getChildAt(count - 1);
                if (last != null && last.getBottom() <= repliesList.getHeight()) {
                    loadMoreReplies();
                }
            }
        });
    }

    private void loadParentChain(final long parentId, final int depth,
                                 final List<TweetModel> collected) {
        if (depth == 0) parentChainFailed = false;
        if (destroyed || parentId <= 0 || depth >= MAX_PARENT_DEPTH
                || containsParent(collected, parentId)) {
            renderParentChain(collected);
            return;
        }
        HarpyBackend.get().timelines().fetchConversation(parentId, null, new BackendTypes.Callback<BackendTypes.PageResult<TweetModel>>() {
                    @Override
                    public void onSuccess(final BackendTypes.PageResult<TweetModel> result) {
                        if (destroyed) return;
                        TweetModel parent = findParent(result != null ? result.items : null, parentId);
                        if (parent != null) collected.add(parent);
                        final long next = parent != null ? parent.parentTweetId : 0L;
                        activity.runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                if (destroyed) return;
                                if (next > 0 && depth + 1 < MAX_PARENT_DEPTH
                                        && !containsParent(collected, next)) {
                                    loadParentChain(next, depth + 1, collected);
                                } else {
                                    renderParentChain(collected);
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
                                parentChainFailed = true;
                                renderParentChain(collected);
                            }
                        });
                    }
                });
    }

    private static TweetModel findParent(List<TweetModel> items, long parentId) {
        if (items == null) return null;
        for (TweetModel item : items) {
            if (item != null && item.tweetId == parentId) return item;
        }
        return null;
    }

    private static boolean containsParent(List<TweetModel> parents, long tweetId) {
        if (parents == null) return false;
        for (TweetModel parent : parents) {
            if (parent != null && parent.tweetId == tweetId) return true;
        }
        return false;
    }

    private void renderParentChain(List<TweetModel> parents) {
        if (destroyed || parentBox == null) return;
        parentBox.removeAllViews();
        if ((parents == null || parents.isEmpty()) && !parentChainFailed) {
            parentBox.setVisibility(View.GONE);
            return;
        }
        parentBox.setVisibility(View.VISIBLE);
        if (parentChainFailed) {
            TextView notice = new TextView(activity);
            notice.setText(HarpyI18n.t("detail.parent_load_failed",
                    "earlier replies couldn't be loaded"));
            notice.setTextSize(13);
            notice.setTypeface(Fonts.openSans(activity, false));
            notice.setTextColor(theme.subtext);
            notice.setGravity(Gravity.CENTER);
            notice.setPadding(dp(16), dp(8), dp(16), dp(8));
            LinearLayout.LayoutParams noticeParams =
                    new LinearLayout.LayoutParams(-1, -2);
            noticeParams.topMargin = dp(8);
            parentBox.addView(notice, noticeParams);
        }
        for (int i = parents != null ? parents.size() - 1 : -1; i >= 0; i--) {
            TweetCardView parentCard = new TweetCardView(activity, theme, this);
            parentCard.setNestedDepth(1);
            parentCard.setDetailMode(false);
            parentCard.bind(parents.get(i));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
            lp.topMargin = dp(8);
            parentBox.addView(parentCard, lp);
        }
    }

    private void renderReplies(List<TweetModel> replies) {
        if (destroyed || replyAdapter == null) return;
        if (replies != null) replyAdapter.setReplies(replies);
        boolean hasReplies = replies != null && !replies.isEmpty();
        boolean loading = repliesLoading && !hasReplies;
        boolean showError = !loading && !hasReplies && repliesLoadError;
        if (repliesLoadingBox != null) {
            repliesLoadingBox.setVisibility(loading ? View.VISIBLE : View.GONE);
        }
        if (repliesErrorView != null) {
            repliesErrorView.setVisibility(showError ? View.VISIBLE : View.GONE);
        }
        if (repliesLoadMoreErrorView != null) {
            repliesLoadMoreErrorView.setVisibility(repliesLoadMoreFailed
                    ? View.VISIBLE : View.GONE);
        }
        if (emptyView != null) {
            emptyView.setVisibility(!hasReplies && !loading && !showError
                    ? View.VISIBLE : View.GONE);
        }
        if (noteView != null) {
            noteView.setVisibility(!hasReplies && !loading && !showError
                    ? View.VISIBLE : View.GONE);
        }
        if (!hasReplies && !loading && repliesNextCursor != null
                && !repliesNextCursor.isEmpty()) {
            maybeAutoLoadMore();
        }
    }

    @Override
    public void onFilterStateChanged() {
        if (destroyed) return;
        if (card != null && model != null) card.bind(model);
    }

    @Override
    public void onShow() {
        if (destroyed || repliesLoading || !HarpyBackend.isReady()) return;
        // Focal tweet was never fetched (backend was not ready at create time).
        if (model != null && isSeedOnlyModel(model)) {
            loadRepliesViaGraphql();
        }
    }

    @Override
    public void onDestroy() {
        destroyed = true;
        convertPool.shutdownNow();
    }

    private void paintOpenButton(HarpyTheme current) {
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(current.accent);
        bg.setCornerRadius(dp(16));
        openButton.setBackground(bg);
        openButton.setTextColor(current.onPrimary);
    }

    @Override
    public void onThemeChanged(HarpyTheme newTheme) {
        theme = newTheme;
        if (card != null) card.refreshTheme(theme);
        if (titleView != null) titleView.setTextColor(theme.text);
        if (backView != null) HarpyIcons.setColor(backView, theme.text);
        if (infoIcon != null) HarpyIcons.setColor(infoIcon, theme.text);
        if (infoView != null) infoView.setTextColor(theme.text);
        if (emptyView != null) emptyView.setTextColor(theme.text);
        if (noteView != null) noteView.setTextColor(theme.subtext);
        if (repliesLoadMoreErrorView != null) {
            repliesLoadMoreErrorView.setTextColor(theme.accent);
        }
        if (focalErrorView != null) focalErrorView.applyTheme(theme);
        if (repliesErrorView != null) repliesErrorView.applyTheme(theme);
        if (openButton != null) paintOpenButton(theme);
        if (parentBox != null) {
            for (int i = 0; i < parentBox.getChildCount(); i++) {
                View child = parentBox.getChildAt(i);
                if (child instanceof TweetCardView) {
                    ((TweetCardView) child).refreshTheme(theme);
                }
            }
        }
        if (replyAdapter != null) replyAdapter.notifyDataSetChanged();
    }

    @Override
    public boolean onBackPressed() {
        handleBackAction();
        return true;
    }

    // ---- TweetCardView.Listener ----

    @Override
    public void onOpenTweet(TweetModel clicked) {
        if (clicked != null && clicked != model) {
            host.openTweetDetail(clicked);
        }
    }

    @Override
    public void onOpenAuthor(TweetModel clicked) {
        if (clicked != null && clicked.authorHandle != null && !clicked.authorHandle.isEmpty()
                && activity instanceof HarpyActivity) {
            ((HarpyActivity) activity).openMiniProfile(
                    clicked.authorHandle, clicked.authorName, clicked.avatarUrl, clicked.authorId);
            return;
        }
        if (clicked != null) host.openAuthor(clicked);
    }

    @Override
    public void onMediaClick(TweetModel clicked, int index) {
        NavIntents.openMedia(activity, clicked, index);
    }

    @Override
    public void onMediaLongClick(TweetModel clicked, int index) {
        if (index >= 0 && index < clicked.mediaUrls.size()) {
            MediaActionsSheet.show(activity, theme, clicked.mediaUrls.get(index));
        }
    }

    private void refreshVisibleCards() {
        if (card != null) card.refreshTheme(theme);
        if (parentBox != null) {
            for (int i = 0; i < parentBox.getChildCount(); i++) {
                View child = parentBox.getChildAt(i);
                if (child instanceof TweetCardView) {
                    ((TweetCardView) child).refreshTheme(theme);
                }
            }
        }
        if (replyAdapter != null) replyAdapter.notifyDataSetChanged();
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
                refreshVisibleCards();
            }
        });
        refreshVisibleCards();
    }

    @Override
    public void onReply(TweetModel clicked) {
        host.openReply(clicked);
    }

    @Override
    public void onRetweetMenu(final TweetModel clicked, View anchor) {
        RetweetPopup.show(anchor, theme, clicked, new RetweetPopup.Listener() {
            @Override
            public void onRetweetToggled(TweetModel toggled) {
                refreshVisibleCards();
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
                        host.onDetailBack();
                    }
                });
    }

    @Override
    public void onTranslate(final TweetModel model) {
        if (model == null) return;
        if (!model.translatedText.isEmpty()) {
            model.translatedText = "";
            model.translatedFromLang = "";
            refreshVisibleCards();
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
                                    refreshVisibleCards();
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
                        activity.runOnUiThread(new Runnable() {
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

    private final class ReplyAdapter extends BaseAdapter {
        private final List<TweetModel> items = new ArrayList<>();

        void setReplies(List<TweetModel> next) {
            items.clear();
            if (next != null) items.addAll(next);
            notifyDataSetChanged();
        }

        @Override
        public int getCount() {
            return items.size();
        }

        @Override
        public TweetModel getItem(int position) {
            return items.get(position);
        }

        @Override
        public long getItemId(int position) {
            return position;
        }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            FrameLayout wrapper;
            TweetCardView replyCard;
            if (convertView instanceof FrameLayout
                    && ((FrameLayout) convertView).getChildCount() == 1
                    && ((FrameLayout) convertView).getChildAt(0) instanceof TweetCardView) {
                wrapper = (FrameLayout) convertView;
                replyCard = (TweetCardView) wrapper.getChildAt(0);
            } else {
                wrapper = new FrameLayout(activity);
                wrapper.setPadding(dp(16), dp(16), dp(16), 0);
                replyCard = new TweetCardView(activity, theme, TweetDetailPage.this);
                replyCard.setNestedDepth(1);
                replyCard.setDetailMode(false);
                wrapper.addView(replyCard, new FrameLayout.LayoutParams(-1, -2));
            }
            replyCard.setTheme(theme);
            replyCard.bind(items.get(position));
            return wrapper;
        }
    }

    private int dp(float value) {
        return HarpySpacing.dp(activity, value);
    }
}
