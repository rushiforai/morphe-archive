package app.ra1nify.f4t.extension.twitter;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Media timeline: every media item from the captured timeline items, URL-deduplicated.
 *
 * Framework approximation of Harpy's adaptive waterfall: a ScrollView holding two
 * (mobile) or three (tablet) balanced columns; single-column list mode is supported
 * through the header toggle. Column count and tile sizes reflow on window changes.
 * The top inset and action row live inside the scroll content so they yield to the
 * feed when the floating app bar hides.
 */
final class MediaTimelinePage implements HarpyPage {

    private final Activity activity;
    private HarpyTheme theme;
    private final int topInsetPx;
    private boolean tiled = true;
    private final PageTopActions topActions;

    private View rootView;
    private HarpyPullToRefreshLayout pullRefresh;
    private Runnable onRefreshAction;
    private LinearLayout headerRow;
    private ScrollView scrollView;
    private LinearLayout columnsBox;
    private LinearLayout singleColumn;
    private TextView emptyView;
    private HarpySpinner loadingIndicator;
    private boolean modelsReceived;
    private List<String> urls = new ArrayList<>();
    private List<TweetModel> owners = new ArrayList<>();

    MediaTimelinePage(Activity activity, HarpyTheme theme, int topInsetPx) {
        this.activity = activity;
        this.theme = theme;
        this.topInsetPx = topInsetPx;
        this.topActions = new PageTopActions(activity, theme, "media",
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
                triggerRefresh();
            }
        }));
        actions.add(new PageAction(
                tiled ? HarpyIcons.Icon.GRID_2X2 : HarpyIcons.Icon.SPLIT_1X2,
                HarpyI18n.t("media.toggle_layout", "toggle layout"), false, true,
                new Runnable() {
            @Override
            public void run() {
                tiled = !tiled;
                rebuildTiles();
                topActions.notifyChanged();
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

    void setOnRefreshListener(Runnable onRefresh) {
        this.onRefreshAction = onRefresh;
    }

    void clear() {
        urls = new ArrayList<>();
        owners = new ArrayList<>();
        modelsReceived = false;
        if (pullRefresh != null) pullRefresh.setRefreshing(false);
        if (rootView != null) rebuildTiles();
    }

    private void triggerRefresh() {
        if (pullRefresh != null && !urls.isEmpty()) {
            pullRefresh.setRefreshing(true);
        }
        if (onRefreshAction != null) {
            onRefreshAction.run();
        } else if (pullRefresh != null) {
            pullRefresh.setRefreshing(false);
        }
    }

    void setModels(List<TweetModel> models) {
        if (pullRefresh != null) pullRefresh.setRefreshing(false);
        Map<String, TweetModel> byUrl = new LinkedHashMap<>();
        if (models != null) {
            for (TweetModel model : models) {
                if (model == null) continue;
                for (String url : model.mediaUrls) {
                    if (url != null && !url.isEmpty() && !byUrl.containsKey(url)) {
                        byUrl.put(url, model);
                    }
                }
            }
        }
        if (byUrl.isEmpty() && !urls.isEmpty()) {
            // Preserve existing media tiles across empty intermediate refresh callbacks.
            return;
        }
        urls = new ArrayList<>(byUrl.keySet());
        owners = new ArrayList<>(byUrl.values());
        modelsReceived = true;
        if (rootView != null) rebuildTiles();
    }

    @Override
    public View onCreateView() {
        if (rootView != null) return rootView;
        FrameLayout root = new FrameLayout(activity);

        ScrollView scroll = new ScrollView(activity);
        scrollView = scroll;
        pullRefresh = new HarpyPullToRefreshLayout(activity, theme);
        pullRefresh.setTopOffsetPx(topInsetPx);
        pullRefresh.setScrollTarget(scroll);
        pullRefresh.setOnRefreshListener(new HarpyPullToRefreshLayout.OnRefreshListener() {
            @Override
            public void onRefresh() {
                triggerRefresh();
            }
        });
        pullRefresh.addView(scroll, new FrameLayout.LayoutParams(-1, -1));
        root.addView(pullRefresh, new FrameLayout.LayoutParams(-1, -1));

        LinearLayout content = new LinearLayout(activity);
        content.setOrientation(LinearLayout.VERTICAL);
        scroll.addView(content, new ScrollView.LayoutParams(-1, -2));

        View topSpacer = new View(activity);
        topSpacer.setLayoutParams(new LinearLayout.LayoutParams(-1, topInsetPx));
        content.addView(topSpacer);

        headerRow = topActions.createRow();
        headerRow.setPadding(dp(16), dp(8), dp(16), 0);
        content.addView(headerRow);
        topActions.setInlineEnabled(!urls.isEmpty());

        columnsBox = new LinearLayout(activity);
        columnsBox.setOrientation(LinearLayout.HORIZONTAL);
        columnsBox.setPadding(dp(16), dp(16), dp(16), dp(16));
        content.addView(columnsBox);
        singleColumn = new LinearLayout(activity);
        singleColumn.setOrientation(LinearLayout.VERTICAL);
        singleColumn.setPadding(dp(16), dp(16), dp(16), dp(16));
        singleColumn.setVisibility(View.GONE);
        content.addView(singleColumn);

        emptyView = new TextView(activity);
        emptyView.setText(HarpyI18n.t("media.no_media", "no media"));
        emptyView.setTextSize(16);
        emptyView.setTypeface(Fonts.openSans(activity, false));
        emptyView.setTextColor(theme.subtext);
        emptyView.setGravity(Gravity.CENTER);
        emptyView.setVisibility(View.GONE);
        root.addView(emptyView, new FrameLayout.LayoutParams(-1, -1));

        loadingIndicator = new HarpySpinner(activity, theme);
        FrameLayout.LayoutParams loadingParams =
                new FrameLayout.LayoutParams(dp(34), dp(34));
        loadingParams.gravity = Gravity.CENTER;
        root.addView(loadingIndicator, loadingParams);

        rootView = root;
        rebuildTiles();
        return rootView;
    }

    private void rebuildTiles() {
        if (columnsBox == null) return;
        columnsBox.removeAllViews();
        singleColumn.removeAllViews();
        columnsBox.setVisibility(tiled ? View.VISIBLE : View.GONE);
        singleColumn.setVisibility(tiled ? View.GONE : View.VISIBLE);
        if (loadingIndicator != null) {
            loadingIndicator.setVisibility(
                    modelsReceived ? View.GONE : View.VISIBLE);
        }
        topActions.setInlineEnabled(!urls.isEmpty());
        emptyView.setVisibility(
                modelsReceived && urls.isEmpty() ? View.VISIBLE : View.GONE);
        int columnCount = tiledColumnCount();
        int columnWidth = tiledColumnWidth(columnCount);
        List<LinearLayout> columns = new ArrayList<>();
        int[] columnHeights = new int[columnCount];
        if (tiled) {
            for (int c = 0; c < columnCount; c++) {
                LinearLayout column = new LinearLayout(activity);
                column.setOrientation(LinearLayout.VERTICAL);
                LinearLayout.LayoutParams params =
                        new LinearLayout.LayoutParams(0, -2, 1f);
                if (c > 0) params.leftMargin = dp(8);
                columnsBox.addView(column, params);
                columns.add(column);
            }
        }
        for (int i = 0; i < urls.size(); i++) {
            int width = tiled ? columnWidth : singleColumnWidth();
            int tileH = tileHeight(i, width);
            View tile = buildTile(i, tileH);
            if (!tiled) {
                LinearLayout.LayoutParams params =
                        new LinearLayout.LayoutParams(-1, tileH);
                if (i > 0) params.topMargin = dp(8);
                singleColumn.addView(tile, params);
            } else {
                int targetIndex = 0;
                for (int c = 1; c < columnCount; c++) {
                    if (columnHeights[c] < columnHeights[targetIndex]) {
                        targetIndex = c;
                    }
                }
                LinearLayout column = columns.get(targetIndex);
                columnHeights[targetIndex] += tileH + dp(8);
                LinearLayout.LayoutParams params =
                        new LinearLayout.LayoutParams(-1, tileH);
                if (column.getChildCount() > 0) params.topMargin = dp(8);
                column.addView(tile, params);
            }
        }
    }

    private int tiledColumnCount() {
        HarpyLayout layout = HarpyLayout.active(activity);
        return layout != null && layout.isTablet() ? 3 : 2;
    }

    private int tiledColumnWidth(int count) {
        int screen = HarpyLayout.pageContentWidthPx(activity);
        if (screen <= 0) screen = dp(360);
        int gaps = dp(8) * Math.max(0, count - 1);
        return Math.max(dp(80), (screen - dp(32) - gaps) / Math.max(1, count));
    }

    private int singleColumnWidth() {
        int screen = HarpyLayout.pageContentWidthPx(activity);
        if (screen <= 0) screen = dp(360);
        return Math.max(dp(160), screen - dp(32));
    }

    @Override
    public void onWindowSizeChanged(HarpyLayout layout) {
        if (rootView == null) return;
        final int scrollY = scrollView != null ? scrollView.getScrollY() : 0;
        rebuildTiles();
        if (scrollView != null) {
            scrollView.post(new Runnable() {
                @Override
                public void run() {
                    if (scrollView != null) scrollView.scrollTo(0, scrollY);
                }
            });
        }
    }

    private int tileHeight(int index, int width) {
        String url = index >= 0 && index < urls.size() ? urls.get(index) : "";
        TweetModel owner = index >= 0 && index < owners.size() ? owners.get(index) : null;
        float aspect = 0f;
        if (owner != null) {
            int mediaIndex = owner.mediaUrls.indexOf(url);
            if (mediaIndex >= 0) aspect = owner.mediaAspectRatio(mediaIndex);
        }
        if (aspect > 0.05f) {
            float clamped = Math.max(0.35f, Math.min(3.0f, aspect));
            int computed = (int) (width / clamped);
            return Math.max(dp(70), Math.min((int) (width * 2.2f), computed));
        }
        int hash = Math.abs(url != null ? url.hashCode() : 0);
        float ratio = 0.82f + (hash % 53) / 100f;
        return Math.max(dp(70), (int) (width * ratio));
    }

    private ArrayList<String> viewerUrls() {
        ArrayList<String> out = new ArrayList<>();
        for (int i = 0; i < urls.size(); i++) {
            String url = urls.get(i);
            TweetModel owner = i < owners.size() ? owners.get(i) : null;
            String open = url;
            if (owner != null) {
                int mediaIndex = owner.mediaUrls.indexOf(url);
                if (mediaIndex >= 0) open = owner.mediaOpenUrl(mediaIndex);
            }
            out.add(open);
        }
        return out;
    }

    private View buildTile(final int index, int height) {
        FrameLayout tile = new FrameLayout(activity);
        tile.setLayoutParams(new LinearLayout.LayoutParams(-1, height));
        ImageView image = new ImageView(activity);
        image.setScaleType(ImageView.ScaleType.CENTER_CROP);
        tile.addView(image, new FrameLayout.LayoutParams(-1, -1));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(theme.alternateCard);
        bg.setCornerRadius(dp(12));
        tile.setBackground(bg);
        final int radius = dp(12);
        tile.setOutlineProvider(new android.view.ViewOutlineProvider() {
            @Override
            public void getOutline(View target, android.graphics.Outline outline) {
                outline.setRoundRect(0, 0, target.getWidth(), target.getHeight(), radius);
            }
        });
        tile.setClipToOutline(true);
        String url = urls.get(index);
        TweetModel tileOwner = index >= 0 && index < owners.size() ? owners.get(index) : null;
        int tileMediaIndex = tileOwner != null ? tileOwner.mediaUrls.indexOf(url) : -1;
        String kind = tileMediaIndex >= 0
                ? tileOwner.mediaKind(tileMediaIndex) : TweetModel.inferMediaKind(url);
        long durationMs = tileMediaIndex >= 0 ? tileOwner.mediaDurationMs(tileMediaIndex) : -1L;
        boolean isGif = "gif".equals(kind);
        boolean isVideo = "video".equals(kind);
        if (isGif && MediaResolver.isAnimatedImageUrl(url)) {
            MediaResolver.loadAnimatedGif(url, image);
        } else {
            ImageLoader.load(url, image, theme);
        }
        if (isGif) {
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
        } else if (isVideo) {
            FrameLayout playBox = new FrameLayout(activity);
            GradientDrawable pbg = new GradientDrawable();
            pbg.setColor(0x73000000);
            pbg.setShape(GradientDrawable.OVAL);
            playBox.setBackground(pbg);
            ImageView play = HarpyIcons.create(activity, HarpyIcons.Icon.PLAY,
                    dp(20), Color.WHITE);
            playBox.addView(play, new FrameLayout.LayoutParams(dp(20), dp(20), Gravity.CENTER));
            playBox.setPadding(dp(6), dp(6), dp(6), dp(6));
            FrameLayout.LayoutParams bp = new FrameLayout.LayoutParams(dp(38), dp(38));
            bp.gravity = Gravity.BOTTOM | Gravity.END;
            bp.rightMargin = dp(8);
            bp.bottomMargin = dp(8);
            tile.addView(playBox, bp);
        }
        if (isVideo && durationMs > 0) {
            TextView durationBadge = new TextView(activity);
            durationBadge.setText(formatDuration(durationMs));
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
        TweetModel owner = index >= 0 && index < owners.size()
                ? owners.get(index) : null;
        if (owner != null && owner.sensitive && theme.hidePossiblySensitive) {
            final FrameLayout cover = new FrameLayout(activity);
            cover.setBackgroundColor(theme.primary);
            ImageView eye = HarpyIcons.create(activity,
                    HarpyIcons.Icon.EYE_SLASH, dp(42), theme.onPrimary);
            cover.addView(eye, new FrameLayout.LayoutParams(dp(42), dp(42), Gravity.CENTER));
            cover.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    cover.setVisibility(View.GONE);
                }
            });
            tile.addView(cover, new FrameLayout.LayoutParams(-1, -1));
        }
        tile.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(activity, MediaViewerActivity.class);
                intent.putStringArrayListExtra("urls", viewerUrls());
                ArrayList<String> kinds = new ArrayList<>();
                for (int k = 0; k < urls.size(); k++) {
                    String u = urls.get(k);
                    TweetModel o = k < owners.size() ? owners.get(k) : null;
                    int mi = o != null ? o.mediaUrls.indexOf(u) : -1;
                    kinds.add(mi >= 0 ? o.mediaKind(mi) : TweetModel.inferMediaKind(u));
                }
                intent.putStringArrayListExtra("mediaKinds", kinds);
                intent.putExtra("index", index);
                TweetModel owner = index >= 0 && index < owners.size()
                        ? owners.get(index) : null;
                if (owner != null) {
                    intent.putExtra("tweetId", owner.tweetId);
                    intent.putExtra("tweetText",
                            owner.text != null ? owner.text : "");
                    intent.putExtra("retweeted", owner.retweeted);
                    intent.putExtra("liked", owner.liked);
                }
                intent.putExtra("fromMedia", true);
                activity.startActivity(intent);
            }
        });
        tile.setOnLongClickListener(new View.OnLongClickListener() {
            @Override
            public boolean onLongClick(View v) {
                if (index >= 0 && index < urls.size()) {
                    MediaActionsSheet.show(activity, theme, urls.get(index));
                    return true;
                }
                return false;
            }
        });
        return tile;
    }

    @Override
    public void onThemeChanged(HarpyTheme newTheme) {
        theme = newTheme;
        if (pullRefresh != null) pullRefresh.setTheme(theme);
        topActions.setTheme(theme);
        if (emptyView != null) emptyView.setTextColor(theme.subtext);
        if (loadingIndicator != null) {
            loadingIndicator.setTheme(theme);
        }
        if (rootView != null) rebuildTiles();
    }

    private static String formatDuration(long ms) {
        long totalSec = Math.max(0L, ms / 1000L);
        long minutes = totalSec / 60L;
        long seconds = totalSec % 60L;
        return String.format(java.util.Locale.US, "%d:%02d", minutes, seconds);
    }

    private int dp(float value) {
        return HarpySpacing.dp(activity, value);
    }
}
