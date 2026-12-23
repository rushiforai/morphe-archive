package app.ra1nify.f4t.extension.twitter;

import android.app.Activity;
import android.graphics.drawable.GradientDrawable;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import app.ra1nify.f4t.extension.twitter.backend.BackendTypes;
import app.ra1nify.f4t.extension.twitter.backend.HarpyBackend;

/**
 * Displays the chronological edit history of a post using Harpy-styled timeline connectors
 * and TweetCardView entries.
 */
final class EditHistoryPage implements HarpyPage {

    interface Host {
        void onEditHistoryBack();

        void openTweetDetail(TweetModel tweet);
    }

    private final Activity activity;
    private final Host host;
    private HarpyTheme theme;
    private final int topInsetPx;
    private final long tweetId;

    private LinearLayout rootView;
    private ImageView backView;
    private ImageView refreshView;
    private TextView titleView;
    private TextView summaryView;
    private HarpyPullToRefreshLayout pullToRefresh;
    private ScrollView scrollView;
    private LinearLayout contentContainer;
    private LinearLayout loadingBox;
    private LinearLayout emptyBox;
    private ImageView emptyIcon;
    private TextView emptyText;
    private TextView emptyHint;
    private ErrorRetryView errorView;

    private final List<TweetModel> versions = new ArrayList<TweetModel>();
    private boolean loading;
    private boolean loadError;
    private String lastErrorMessage = "";
    private int generation;
    private boolean destroyed;

    private final TweetCardView.Listener cardListener = new TweetCardView.Listener() {
        @Override
        public void onOpenTweet(TweetModel model) {
            if (host != null && model != null) {
                host.openTweetDetail(model);
            }
        }

        @Override
        public void onOpenAuthor(TweetModel model) {
        }

        @Override
        public void onMediaClick(TweetModel model, int index) {
        }

        @Override
        public void onMediaLongClick(TweetModel model, int index) {
        }

        @Override
        public void onLike(TweetModel model) {
        }

        @Override
        public void onReply(TweetModel model) {
        }

        @Override
        public void onMore(TweetModel model) {
        }

        @Override
        public void onRetweetMenu(TweetModel model, View anchor) {
        }

        @Override
        public void onTranslate(TweetModel model) {
        }
    };

    EditHistoryPage(Activity activity, Host host, HarpyTheme theme, int topInsetPx, long tweetId) {
        this.activity = activity;
        this.host = host;
        this.theme = theme != null ? theme : HarpyTheme.predefined(0);
        this.topInsetPx = Math.max(0, topInsetPx);
        this.tweetId = tweetId;
    }

    @Override
    public View onCreateView() {
        if (rootView != null) return rootView;
        destroyed = false;

        LinearLayout root = new LinearLayout(activity);
        root.setOrientation(LinearLayout.VERTICAL);

        View topSpacer = new View(activity);
        root.addView(topSpacer, new LinearLayout.LayoutParams(-1, topInsetPx));
        root.addView(buildHeader(), new LinearLayout.LayoutParams(-1, dp(52)));

        summaryView = new TextView(activity);
        summaryView.setTextSize(12 + theme.fontDelta);
        summaryView.setTypeface(Fonts.openSans(activity, false));
        summaryView.setTextColor(theme.subtext);
        summaryView.setPadding(dp(16), dp(2), dp(16), dp(8));
        summaryView.setVisibility(View.GONE);
        root.addView(summaryView, new LinearLayout.LayoutParams(-1, -2));

        root.addView(buildBody(), new LinearLayout.LayoutParams(-1, 0, 1f));

        rootView = root;
        loadHistory(false);
        return rootView;
    }

    private View buildHeader() {
        LinearLayout header = new LinearLayout(activity);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPadding(dp(8), 0, dp(8), 0);

        backView = HarpyIcons.create(activity, HarpyIcons.Icon.BACK_CHEVRON, dp(20), theme.text);
        backView.setPadding(dp(10), dp(10), dp(10), dp(10));
        backView.setBackground(HarpyButtons.transparentRipple(activity, theme, 20));
        HarpyA11y.button(backView, HarpyI18n.t("common.back", "back"));
        backView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (host != null) host.onEditHistoryBack();
            }
        });
        header.addView(backView, new LinearLayout.LayoutParams(dp(40), dp(40)));

        titleView = new TextView(activity);
        titleView.setText(HarpyI18n.t("edit_history.title", "edit history"));
        titleView.setTextSize(20 + theme.fontDelta);
        titleView.setTypeface(Fonts.comfortaaLight(activity));
        titleView.setTextColor(theme.text);
        titleView.setGravity(Gravity.CENTER_VERTICAL);
        titleView.setSingleLine(true);
        titleView.setEllipsize(TextUtils.TruncateAt.END);
        LinearLayout.LayoutParams tp = new LinearLayout.LayoutParams(0, -2, 1f);
        tp.leftMargin = dp(4);
        header.addView(titleView, tp);

        refreshView = HarpyIcons.create(activity, HarpyIcons.Icon.REFRESH, dp(18), theme.subtext);
        refreshView.setPadding(dp(11), dp(11), dp(11), dp(11));
        refreshView.setBackground(HarpyButtons.transparentRipple(activity, theme, 20));
        HarpyA11y.button(refreshView, HarpyI18n.t("common.refresh", "refresh"));
        refreshView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                loadHistory(true);
            }
        });
        header.addView(refreshView, new LinearLayout.LayoutParams(dp(40), dp(40)));
        return header;
    }

    private View buildBody() {
        FrameLayout body = new FrameLayout(activity);

        pullToRefresh = new HarpyPullToRefreshLayout(activity, theme);
        scrollView = new ScrollView(activity);
        scrollView.setVerticalScrollBarEnabled(false);
        scrollView.setFillViewport(false);
        scrollView.setClipToPadding(false);

        contentContainer = new LinearLayout(activity);
        contentContainer.setOrientation(LinearLayout.VERTICAL);
        contentContainer.setPadding(dp(12), dp(8), dp(16), dp(28));
        scrollView.addView(contentContainer, new ScrollView.LayoutParams(-1, -2));

        pullToRefresh.addView(scrollView, new FrameLayout.LayoutParams(-1, -1));
        pullToRefresh.setScrollTarget(scrollView);
        pullToRefresh.setOnRefreshListener(new HarpyPullToRefreshLayout.OnRefreshListener() {
            @Override
            public void onRefresh() {
                loadHistory(true);
            }
        });
        body.addView(pullToRefresh, new FrameLayout.LayoutParams(-1, -1));

        loadingBox = new LinearLayout(activity);
        loadingBox.setOrientation(LinearLayout.VERTICAL);
        loadingBox.setPadding(dp(16), dp(8), dp(16), dp(24));
        populateLoadingBox();
        body.addView(loadingBox, new FrameLayout.LayoutParams(-1, -1));

        emptyBox = new LinearLayout(activity);
        emptyBox.setOrientation(LinearLayout.VERTICAL);
        emptyBox.setGravity(Gravity.CENTER);
        emptyBox.setPadding(dp(28), dp(28), dp(28), dp(28));

        emptyIcon = HarpyIcons.create(activity, HarpyIcons.Icon.HISTORY, dp(42),
                HarpyTheme.withAlpha(theme.subtext, 0x99));
        LinearLayout.LayoutParams iconLp = new LinearLayout.LayoutParams(dp(42), dp(42));
        iconLp.bottomMargin = dp(12);
        emptyBox.addView(emptyIcon, iconLp);

        emptyText = new TextView(activity);
        emptyText.setText(HarpyI18n.t("edit_history.empty", "no edit history found"));
        emptyText.setTextSize(17 + theme.fontDelta);
        emptyText.setTypeface(Fonts.comfortaaLight(activity));
        emptyText.setTextColor(theme.subtext);
        emptyText.setGravity(Gravity.CENTER);
        emptyBox.addView(emptyText, new LinearLayout.LayoutParams(-1, -2));

        emptyHint = new TextView(activity);
        emptyHint.setText(HarpyI18n.t("edit_history.empty_hint",
                "this post has not been edited or its history is unavailable"));
        emptyHint.setTextSize(13 + theme.fontDelta);
        emptyHint.setTypeface(Fonts.openSans(activity, false));
        emptyHint.setTextColor(HarpyTheme.withAlpha(theme.subtext, 0xCC));
        emptyHint.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams hintLp = new LinearLayout.LayoutParams(-1, -2);
        hintLp.topMargin = dp(6);
        emptyBox.addView(emptyHint, hintLp);

        body.addView(emptyBox, new FrameLayout.LayoutParams(-1, -1));

        errorView = new ErrorRetryView(activity, theme, "", new Runnable() {
            @Override
            public void run() {
                loadHistory(false);
            }
        });
        body.addView(errorView, new FrameLayout.LayoutParams(-1, -1));

        updateStateVisibility();
        return body;
    }

    private void populateLoadingBox() {
        if (loadingBox == null) return;
        loadingBox.removeAllViews();
        for (int i = 0; i < 3; i++) {
            View placeholder = Shimmer.tweetPlaceholder(activity, theme);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
            if (i > 0) lp.topMargin = dp(12);
            loadingBox.addView(placeholder, lp);
        }
    }

    private void loadHistory(final boolean fromRefresh) {
        if (destroyed) return;
        final int token = ++generation;
        loading = true;
        loadError = false;
        if (!fromRefresh && pullToRefresh != null) {
            pullToRefresh.setRefreshing(false);
        }
        updateStateVisibility();

        if (!HarpyBackend.isReady() || HarpyBackend.get() == null
                || HarpyBackend.get().compose() == null) {
            loading = false;
            loadError = true;
            lastErrorMessage = HarpyI18n.t("common.load_failed", "something went wrong");
            if (pullToRefresh != null) pullToRefresh.setRefreshing(false);
            updateStateVisibility();
            return;
        }

        HarpyBackend.get().compose().fetchEditHistory(tweetId,
                new BackendTypes.Callback<List<TweetModel>>() {
                    @Override
                    public void onSuccess(final List<TweetModel> result) {
                        runOnUi(new Runnable() {
                            @Override
                            public void run() {
                                if (destroyed || token != generation) return;
                                loading = false;
                                loadError = false;
                                if (pullToRefresh != null) pullToRefresh.setRefreshing(false);
                                versions.clear();
                                if (result != null) {
                                    for (int i = 0; i < result.size(); i++) {
                                        TweetModel item = result.get(i);
                                        if (item != null) versions.add(item);
                                    }
                                }
                                sortNewestFirst(versions);
                                renderVersions();
                                updateStateVisibility();
                            }
                        });
                    }

                    @Override
                    public void onError(final BackendTypes.Error error) {
                        runOnUi(new Runnable() {
                            @Override
                            public void run() {
                                if (destroyed || token != generation) return;
                                loading = false;
                                if (pullToRefresh != null) pullToRefresh.setRefreshing(false);
                                String msg = (error != null && error.message != null
                                        && !error.message.trim().isEmpty())
                                        ? error.message.trim()
                                        : HarpyI18n.t("common.load_failed", "something went wrong");
                                if (versions.isEmpty()) {
                                    loadError = true;
                                    lastErrorMessage = msg;
                                } else {
                                    HarpyToast.show(activity, theme, msg, false);
                                }
                                updateStateVisibility();
                            }
                        });
                    }
                });
    }

    private void sortNewestFirst(List<TweetModel> list) {
        if (list.size() <= 1) return;
        boolean hasTimestamp = false;
        for (int i = 0; i < list.size(); i++) {
            if (list.get(i).createdAtMs > 0L) {
                hasTimestamp = true;
                break;
            }
        }
        if (!hasTimestamp) return;
        Collections.sort(list, new Comparator<TweetModel>() {
            @Override
            public int compare(TweetModel a, TweetModel b) {
                return Long.compare(b.createdAtMs, a.createdAtMs);
            }
        });
    }

    private void renderVersions() {
        if (contentContainer == null) return;
        contentContainer.removeAllViews();

        int count = versions.size();
        if (summaryView != null) {
            if (count > 0) {
                String label = count == 1
                        ? HarpyI18n.t("edit_history.single_version", "1 version")
                        : HarpyI18n.tf("edit_history.version_count", "%d versions", count);
                summaryView.setText(label);
                summaryView.setVisibility(View.VISIBLE);
            } else {
                summaryView.setVisibility(View.GONE);
            }
        }

        for (int i = 0; i < count; i++) {
            TweetModel item = versions.get(i);
            boolean isLatest = i == 0;
            boolean isOldest = i == count - 1;
            contentContainer.addView(buildTimelineRow(item, i, count, isLatest, isOldest),
                    new LinearLayout.LayoutParams(-1, -2));
        }
    }

    private View buildTimelineRow(TweetModel item, int index, int total,
                                  boolean isLatest, boolean isOldest) {
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.TOP);

        // Left timeline connector rail.
        LinearLayout rail = new LinearLayout(activity);
        rail.setOrientation(LinearLayout.VERTICAL);
        rail.setGravity(Gravity.CENTER_HORIZONTAL);
        LinearLayout.LayoutParams railLp = new LinearLayout.LayoutParams(dp(24), -1);
        railLp.rightMargin = dp(4);

        View topLine = new View(activity);
        topLine.setBackgroundColor(index == 0 ? 0x00000000 : theme.divider);
        rail.addView(topLine, new LinearLayout.LayoutParams(dp(2), dp(12)));

        View node = new View(activity);
        GradientDrawable nodeBg = new GradientDrawable();
        nodeBg.setShape(GradientDrawable.OVAL);
        if (isLatest) {
            nodeBg.setColor(theme.primary);
        } else {
            nodeBg.setColor(theme.background);
            nodeBg.setStroke(dp(2), isOldest ? theme.subtext : theme.divider);
        }
        node.setBackground(nodeBg);
        rail.addView(node, new LinearLayout.LayoutParams(dp(10), dp(10)));

        View bottomLine = new View(activity);
        bottomLine.setBackgroundColor(index == total - 1 ? 0x00000000 : theme.divider);
        LinearLayout.LayoutParams botLp = new LinearLayout.LayoutParams(dp(2), 0, 1f);
        rail.addView(bottomLine, botLp);

        row.addView(rail, railLp);

        // Right column: version badge + timestamp + tweet card.
        LinearLayout right = new LinearLayout(activity);
        right.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams rightLp = new LinearLayout.LayoutParams(0, -2, 1f);
        if (index < total - 1) {
            rightLp.bottomMargin = dp(14);
        }

        LinearLayout metaRow = new LinearLayout(activity);
        metaRow.setOrientation(LinearLayout.HORIZONTAL);
        metaRow.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams metaLp = new LinearLayout.LayoutParams(-1, -2);
        metaLp.bottomMargin = dp(6);

        TextView badge = new TextView(activity);
        String badgeText;
        if (isLatest) {
            badgeText = HarpyI18n.t("edit_history.latest", "latest version");
        } else if (isOldest) {
            badgeText = HarpyI18n.t("edit_history.original", "original post");
        } else {
            badgeText = HarpyI18n.tf("edit_history.version", "version %d", total - index);
        }
        badge.setText(badgeText);
        badge.setTextSize(11 + theme.fontDelta);
        badge.setTypeface(Fonts.comfortaa(activity, isLatest));
        badge.setTextColor(isLatest ? theme.primary : theme.subtext);
        badge.setPadding(dp(8), dp(3), dp(8), dp(3));
        GradientDrawable badgeBg = new GradientDrawable();
        badgeBg.setCornerRadius(dp(10));
        if (isLatest) {
            badgeBg.setColor(HarpyTheme.withAlpha(theme.primary, 0x24));
            badgeBg.setStroke(Math.max(1, dp(1)), HarpyTheme.withAlpha(theme.primary, 0x55));
        } else {
            badgeBg.setColor(theme.card);
            badgeBg.setStroke(Math.max(1, dp(1)), HarpyTheme.withAlpha(theme.divider, 0x44));
        }
        badge.setBackground(badgeBg);
        metaRow.addView(badge, new LinearLayout.LayoutParams(-2, -2));

        if (item.createdAtMs > 0L) {
            ImageView clock = HarpyIcons.create(activity, HarpyIcons.Icon.CLOCK, dp(12), theme.subtext);
            LinearLayout.LayoutParams clockLp = new LinearLayout.LayoutParams(dp(12), dp(12));
            clockLp.leftMargin = dp(8);
            clockLp.rightMargin = dp(4);
            HarpyA11y.decorative(clock);
            metaRow.addView(clock, clockLp);

            TextView timeView = new TextView(activity);
            timeView.setText(formatTimestamp(item.createdAtMs));
            timeView.setTextSize(11 + theme.fontDelta);
            timeView.setTypeface(Fonts.openSans(activity, false));
            timeView.setTextColor(theme.subtext);
            timeView.setSingleLine(true);
            timeView.setEllipsize(TextUtils.TruncateAt.END);
            metaRow.addView(timeView, new LinearLayout.LayoutParams(0, -2, 1f));
        }

        right.addView(metaRow, metaLp);

        TweetCardView card = new TweetCardView(activity, theme, cardListener);
        card.bind(item);
        right.addView(card, new LinearLayout.LayoutParams(-1, -2));

        row.addView(right, rightLp);
        return row;
    }

    private void updateStateVisibility() {
        boolean hasItems = !versions.isEmpty();
        boolean showLoading = loading && !hasItems;
        boolean showError = !loading && loadError && !hasItems;
        boolean showEmpty = !loading && !loadError && !hasItems;

        if (loadingBox != null) loadingBox.setVisibility(showLoading ? View.VISIBLE : View.GONE);
        if (errorView != null) {
            if (showError) errorView.setMessage(lastErrorMessage);
            errorView.setVisibility(showError ? View.VISIBLE : View.GONE);
        }
        if (emptyBox != null) emptyBox.setVisibility(showEmpty ? View.VISIBLE : View.GONE);
        if (pullToRefresh != null) {
            pullToRefresh.setVisibility(hasItems ? View.VISIBLE : View.GONE);
        }
        if (summaryView != null) {
            summaryView.setVisibility(hasItems ? View.VISIBLE : View.GONE);
        }
    }

    private String formatTimestamp(long ms) {
        try {
            String pattern = theme.use24Hour ? "MMM d, yyyy \u00B7 HH:mm" : "MMM d, yyyy \u00B7 h:mm a";
            return new SimpleDateFormat(pattern, Locale.US).format(new Date(ms));
        } catch (Throwable ignored) {
            return "";
        }
    }

    private void runOnUi(Runnable task) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        activity.runOnUiThread(task);
    }

    @Override
    public boolean onBackPressed() {
        if (host != null) {
            host.onEditHistoryBack();
            return true;
        }
        return false;
    }

    @Override
    public void onThemeChanged(HarpyTheme newTheme) {
        if (newTheme == null) return;
        this.theme = newTheme;
        if (backView != null) {
            HarpyIcons.setColor(backView, theme.text);
            backView.setBackground(HarpyButtons.transparentRipple(activity, theme, 20));
        }
        if (refreshView != null) {
            HarpyIcons.setColor(refreshView, theme.subtext);
            refreshView.setBackground(HarpyButtons.transparentRipple(activity, theme, 20));
        }
        if (titleView != null) {
            titleView.setTextColor(theme.text);
            titleView.setTextSize(20 + theme.fontDelta);
        }
        if (summaryView != null) {
            summaryView.setTextColor(theme.subtext);
            summaryView.setTextSize(12 + theme.fontDelta);
        }
        if (emptyIcon != null) {
            HarpyIcons.setColor(emptyIcon, HarpyTheme.withAlpha(theme.subtext, 0x99));
        }
        if (emptyText != null) {
            emptyText.setTextColor(theme.subtext);
            emptyText.setTextSize(17 + theme.fontDelta);
        }
        if (emptyHint != null) {
            emptyHint.setTextColor(HarpyTheme.withAlpha(theme.subtext, 0xCC));
            emptyHint.setTextSize(13 + theme.fontDelta);
        }
        if (errorView != null) errorView.applyTheme(theme);
        if (pullToRefresh != null) pullToRefresh.setTheme(theme);
        populateLoadingBox();
        if (!versions.isEmpty()) renderVersions();
    }

    @Override
    public void onDestroy() {
        destroyed = true;
        generation++;
    }

    private int dp(float value) {
        return HarpySpacing.dp(activity, value);
    }
}
