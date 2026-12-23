package app.ra1nify.f4t.extension.twitter;

import android.app.Activity;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.text.TextUtils;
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

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import app.ra1nify.f4t.extension.twitter.backend.BackendTypes;
import app.ra1nify.f4t.extension.twitter.backend.HarpyBackend;

/**
 * Displays the signed-in user's Draft and Published X Articles with pull-to-refresh,
 * pagination, and per-item actions (edit, open in X, unpublish, delete).
 */
final class ArticlesListPage implements HarpyPage {

    interface Host {
        void onArticlesBack();

        void openArticleComposer(BackendTypes.ArticleEntityItem article);

        void openArticleUrl(String url);
    }

    private static final int TAB_DRAFTS = 0;
    private static final int TAB_PUBLISHED = 1;
    private static final int PAGE_SIZE = 20;

    private final Activity activity;
    private final Host host;
    private HarpyTheme theme;
    private final int topInsetPx;

    private LinearLayout rootView;
    private ImageView backView;
    private TextView titleView;
    private LinearLayout newButton;
    private ImageView newIconView;
    private TextView newLabelView;
    private TextView draftsTab;
    private TextView publishedTab;
    private HarpyPullToRefreshLayout pullToRefresh;
    private ListView listView;
    private ArticleAdapter adapter;
    private LinearLayout footerBox;
    private HarpySpinner footerSpinner;
    private LinearLayout loadingBox;
    private LinearLayout emptyBox;
    private ImageView emptyIcon;
    private TextView emptyText;
    private TextView emptyHint;
    private TextView emptyActionBtn;
    private ErrorRetryView errorView;

    private final List<BackendTypes.ArticleEntityItem> items =
            new ArrayList<BackendTypes.ArticleEntityItem>();
    private final Set<String> busyIds = new HashSet<String>();
    private int activeTab = TAB_DRAFTS;
    private String bottomCursor = "";
    private boolean hasMore;
    private boolean loading;
    private boolean loadingMore;
    private boolean loadError;
    private String lastErrorMessage = "";
    private int generation;
    private boolean destroyed;

    ArticlesListPage(Activity activity, Host host, HarpyTheme theme, int topInsetPx) {
        this.activity = activity;
        this.host = host;
        this.theme = theme != null ? theme : HarpyTheme.predefined(0);
        this.topInsetPx = Math.max(0, topInsetPx);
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
        root.addView(buildTabs(), new LinearLayout.LayoutParams(-1, -2));
        root.addView(buildBody(), new LinearLayout.LayoutParams(-1, 0, 1f));

        rootView = root;
        loadPage(true, false);
        return rootView;
    }

    private View buildHeader() {
        LinearLayout header = new LinearLayout(activity);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPadding(dp(8), 0, dp(12), 0);

        backView = HarpyIcons.create(activity, HarpyIcons.Icon.BACK_CHEVRON, dp(20), theme.text);
        backView.setPadding(dp(10), dp(10), dp(10), dp(10));
        backView.setBackground(HarpyButtons.transparentRipple(activity, theme, 20));
        HarpyA11y.button(backView, HarpyI18n.t("common.back", "back"));
        backView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (host != null) host.onArticlesBack();
            }
        });
        header.addView(backView, new LinearLayout.LayoutParams(dp(40), dp(40)));

        titleView = new TextView(activity);
        titleView.setText(HarpyI18n.t("articles.title", "articles"));
        titleView.setTextSize(20 + theme.fontDelta);
        titleView.setTypeface(Fonts.comfortaaLight(activity));
        titleView.setTextColor(theme.text);
        titleView.setGravity(Gravity.CENTER_VERTICAL);
        titleView.setSingleLine(true);
        titleView.setEllipsize(TextUtils.TruncateAt.END);
        LinearLayout.LayoutParams tp = new LinearLayout.LayoutParams(0, -2, 1f);
        tp.leftMargin = dp(4);
        header.addView(titleView, tp);

        newButton = new LinearLayout(activity);
        newButton.setOrientation(LinearLayout.HORIZONTAL);
        newButton.setGravity(Gravity.CENTER_VERTICAL);
        newButton.setPadding(dp(12), dp(7), dp(14), dp(7));
        newIconView = HarpyIcons.create(activity, HarpyIcons.Icon.FEATHER, dp(15), theme.onPrimary);
        LinearLayout.LayoutParams niLp = new LinearLayout.LayoutParams(dp(15), dp(15));
        niLp.rightMargin = dp(6);
        HarpyA11y.decorative(newIconView);
        newButton.addView(newIconView, niLp);

        newLabelView = new TextView(activity);
        newLabelView.setText(HarpyI18n.t("articles.new", "new"));
        newLabelView.setTextSize(13 + theme.fontDelta);
        newLabelView.setTypeface(Fonts.comfortaa(activity, true));
        newLabelView.setTextColor(theme.onPrimary);
        newLabelView.setSingleLine(true);
        newButton.addView(newLabelView, new LinearLayout.LayoutParams(-2, -2));

        styleNewButton();
        HarpyA11y.button(newButton, HarpyI18n.t("articles.new_article", "new article"));
        newButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (host != null) host.openArticleComposer(null);
            }
        });
        header.addView(newButton, new LinearLayout.LayoutParams(-2, -2));
        return header;
    }

    private void styleNewButton() {
        if (newButton == null) return;
        newButton.setBackground(HarpyButtons.rippleSurface(activity, theme, theme.primary,
                0, 0, 18, HarpyTheme.withAlpha(theme.onPrimary, 0x3D)));
        if (newIconView != null) HarpyIcons.setColor(newIconView, theme.onPrimary);
        if (newLabelView != null) {
            newLabelView.setTextColor(theme.onPrimary);
            newLabelView.setTextSize(13 + theme.fontDelta);
        }
    }

    private View buildTabs() {
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(16), dp(4), dp(16), dp(10));

        draftsTab = createTab(HarpyI18n.t("articles.tab_drafts", "drafts"), TAB_DRAFTS);
        publishedTab = createTab(HarpyI18n.t("articles.tab_published", "published"), TAB_PUBLISHED);

        row.addView(draftsTab, new LinearLayout.LayoutParams(0, dp(36), 1f));
        LinearLayout.LayoutParams pubLp = new LinearLayout.LayoutParams(0, dp(36), 1f);
        pubLp.leftMargin = dp(10);
        row.addView(publishedTab, pubLp);

        restyleTabs();
        return row;
    }

    private TextView createTab(String label, final int tab) {
        TextView view = new TextView(activity);
        view.setText(label);
        view.setTextSize(14 + theme.fontDelta);
        view.setTypeface(Fonts.comfortaa(activity, false));
        view.setGravity(Gravity.CENTER);
        view.setSingleLine(true);
        view.setEllipsize(TextUtils.TruncateAt.END);
        view.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                selectTab(tab);
            }
        });
        return view;
    }

    private void restyleTabs() {
        styleTab(draftsTab, TAB_DRAFTS);
        styleTab(publishedTab, TAB_PUBLISHED);
    }

    private void styleTab(TextView tab, int tabIndex) {
        if (tab == null) return;
        boolean selected = activeTab == tabIndex;
        String label = tab.getText() != null ? tab.getText().toString() : "";
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(selected ? theme.alternateCard : theme.card);
        bg.setCornerRadius(dp(18));
        if (selected) {
            bg.setStroke(Math.max(1, dp(1)), HarpyTheme.withAlpha(theme.primary, 0x4D));
        }
        tab.setBackground(bg);
        tab.setTextColor(selected ? theme.primary : theme.text);
        tab.setTypeface(Fonts.comfortaa(activity, selected));
        tab.setTextSize(14 + theme.fontDelta);
        HarpyA11y.tab(tab, label, selected);
    }

    private void selectTab(int tab) {
        if (tab == activeTab || destroyed) return;
        HarpyMenu.dismissActive();
        activeTab = tab;
        restyleTabs();
        items.clear();
        bottomCursor = "";
        hasMore = false;
        loading = false;
        loadingMore = false;
        loadError = false;
        if (adapter != null) adapter.notifyDataSetChanged();
        loadPage(true, false);
    }

    private View buildBody() {
        FrameLayout body = new FrameLayout(activity);

        pullToRefresh = new HarpyPullToRefreshLayout(activity, theme);
        listView = new ListView(activity);
        listView.setDivider(new ColorDrawable(Color.TRANSPARENT));
        listView.setDividerHeight(dp(12));
        listView.setSelector(new ColorDrawable(Color.TRANSPARENT));
        listView.setPadding(dp(16), dp(4), dp(16), dp(28));
        listView.setClipToPadding(false);

        footerBox = new LinearLayout(activity);
        footerBox.setOrientation(LinearLayout.HORIZONTAL);
        footerBox.setGravity(Gravity.CENTER);
        footerBox.setPadding(0, dp(14), 0, dp(14));
        footerSpinner = new HarpySpinner(activity, theme);
        footerBox.addView(footerSpinner, new LinearLayout.LayoutParams(dp(22), dp(22)));
        footerBox.setVisibility(View.GONE);
        listView.addFooterView(footerBox, null, false);

        adapter = new ArticleAdapter();
        listView.setAdapter(adapter);
        listView.setOnScrollListener(new AbsListView.OnScrollListener() {
            @Override
            public void onScrollStateChanged(AbsListView view, int scrollState) {
            }

            @Override
            public void onScroll(AbsListView view, int firstVisibleItem,
                                 int visibleItemCount, int totalItemCount) {
                if (loading || loadingMore || !hasMore || items.isEmpty()) return;
                if (firstVisibleItem + visibleItemCount >= totalItemCount - 2) {
                    loadPage(false, false);
                }
            }
        });

        pullToRefresh.addView(listView, new FrameLayout.LayoutParams(-1, -1));
        pullToRefresh.setScrollTarget(listView);
        pullToRefresh.setOnRefreshListener(new HarpyPullToRefreshLayout.OnRefreshListener() {
            @Override
            public void onRefresh() {
                loadPage(true, true);
            }
        });
        body.addView(pullToRefresh, new FrameLayout.LayoutParams(-1, -1));

        loadingBox = new LinearLayout(activity);
        loadingBox.setOrientation(LinearLayout.VERTICAL);
        loadingBox.setPadding(dp(16), dp(4), dp(16), dp(24));
        populateLoadingBox();
        body.addView(loadingBox, new FrameLayout.LayoutParams(-1, -1));

        emptyBox = new LinearLayout(activity);
        emptyBox.setOrientation(LinearLayout.VERTICAL);
        emptyBox.setGravity(Gravity.CENTER);
        emptyBox.setPadding(dp(28), dp(28), dp(28), dp(28));

        emptyIcon = HarpyIcons.create(activity, HarpyIcons.Icon.FEATHER, dp(42),
                HarpyTheme.withAlpha(theme.subtext, 0x99));
        LinearLayout.LayoutParams iconLp = new LinearLayout.LayoutParams(dp(42), dp(42));
        iconLp.bottomMargin = dp(12);
        emptyBox.addView(emptyIcon, iconLp);

        emptyText = new TextView(activity);
        emptyText.setTextSize(17 + theme.fontDelta);
        emptyText.setTypeface(Fonts.comfortaaLight(activity));
        emptyText.setTextColor(theme.subtext);
        emptyText.setGravity(Gravity.CENTER);
        emptyBox.addView(emptyText, new LinearLayout.LayoutParams(-1, -2));

        emptyHint = new TextView(activity);
        emptyHint.setTextSize(13 + theme.fontDelta);
        emptyHint.setTypeface(Fonts.openSans(activity, false));
        emptyHint.setTextColor(HarpyTheme.withAlpha(theme.subtext, 0xCC));
        emptyHint.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams hintLp = new LinearLayout.LayoutParams(-1, -2);
        hintLp.topMargin = dp(6);
        emptyBox.addView(emptyHint, hintLp);

        emptyActionBtn = HarpyButtons.outlined(activity, theme,
                HarpyI18n.t("articles.new_article", "new article"),
                theme.primary, new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        if (host != null) host.openArticleComposer(null);
                    }
                });
        LinearLayout.LayoutParams btnLp = new LinearLayout.LayoutParams(-2, -2);
        btnLp.topMargin = dp(18);
        emptyBox.addView(emptyActionBtn, btnLp);
        body.addView(emptyBox, new FrameLayout.LayoutParams(-1, -1));

        errorView = new ErrorRetryView(activity, theme, "", new Runnable() {
            @Override
            public void run() {
                loadPage(true, false);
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
            LinearLayout card = new LinearLayout(activity);
            card.setOrientation(LinearLayout.VERTICAL);
            GradientDrawable bg = new GradientDrawable();
            bg.setColor(theme.card);
            bg.setCornerRadius(dp(12));
            card.setBackground(bg);
            card.setPadding(dp(14), dp(14), dp(14), dp(14));

            View coverBar = new View(activity);
            coverBar.setBackground(Shimmer.create(theme, dp(8)));
            card.addView(coverBar, new LinearLayout.LayoutParams(-1, dp(72)));

            View titleBar = new View(activity);
            titleBar.setBackground(Shimmer.create(theme, dp(6)));
            LinearLayout.LayoutParams tLp = new LinearLayout.LayoutParams(-1, dp(16));
            tLp.topMargin = dp(12);
            tLp.rightMargin = dp(56);
            card.addView(titleBar, tLp);

            View bodyBar = new View(activity);
            bodyBar.setBackground(Shimmer.create(theme, dp(6)));
            LinearLayout.LayoutParams bLp = new LinearLayout.LayoutParams(-1, dp(12));
            bLp.topMargin = dp(8);
            card.addView(bodyBar, bLp);

            LinearLayout.LayoutParams cardLp = new LinearLayout.LayoutParams(-1, -2);
            if (i > 0) cardLp.topMargin = dp(12);
            loadingBox.addView(card, cardLp);
        }
    }

    private String currentLifecycle() {
        return activeTab == TAB_PUBLISHED ? "Published" : "Draft";
    }

    void reload() {
        loadPage(true, false);
    }

    private void loadPage(final boolean reset, final boolean fromRefresh) {
        if (destroyed) return;
        if (reset) {
            generation++;
            loading = true;
            loadingMore = false;
            loadError = false;
            if (!fromRefresh && pullToRefresh != null) {
                pullToRefresh.setRefreshing(false);
            }
        } else {
            if (loading || loadingMore || !hasMore) return;
            loadingMore = true;
        }
        final int token = generation;
        final String lifecycle = currentLifecycle();
        final String cursor = reset ? "" : bottomCursor;
        updateStateVisibility();

        if (!HarpyBackend.isReady() || HarpyBackend.get() == null
                || HarpyBackend.get().articles() == null) {
            loading = false;
            loadingMore = false;
            loadError = reset && items.isEmpty();
            lastErrorMessage = HarpyI18n.t("common.load_failed", "something went wrong");
            if (pullToRefresh != null) pullToRefresh.setRefreshing(false);
            updateStateVisibility();
            return;
        }

        HarpyBackend.get().articles().fetchArticles(lifecycle, cursor, PAGE_SIZE,
                new BackendTypes.Callback<BackendTypes.PageResult<BackendTypes.ArticleEntityItem>>() {
                    @Override
                    public void onSuccess(
                            final BackendTypes.PageResult<BackendTypes.ArticleEntityItem> page) {
                        runOnUi(new Runnable() {
                            @Override
                            public void run() {
                                if (destroyed || token != generation) return;
                                loading = false;
                                loadingMore = false;
                                loadError = false;
                                if (pullToRefresh != null) pullToRefresh.setRefreshing(false);

                                if (reset) {
                                    items.clear();
                                }
                                if (page != null && page.items != null) {
                                    for (int i = 0; i < page.items.size(); i++) {
                                        BackendTypes.ArticleEntityItem item = page.items.get(i);
                                        if (item != null && !containsArticleId(item.restId)) {
                                            items.add(item);
                                        }
                                    }
                                    bottomCursor = page.bottomCursor != null ? page.bottomCursor : "";
                                    hasMore = page.hasMore() && !page.items.isEmpty();
                                } else {
                                    bottomCursor = "";
                                    hasMore = false;
                                }
                                if (adapter != null) adapter.notifyDataSetChanged();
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
                                loadingMore = false;
                                if (pullToRefresh != null) pullToRefresh.setRefreshing(false);
                                String msg = (error != null && error.message != null
                                        && !error.message.trim().isEmpty())
                                        ? error.message.trim()
                                        : HarpyI18n.t("common.load_failed", "something went wrong");
                                if (reset && items.isEmpty()) {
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

    private boolean containsArticleId(String restId) {
        if (restId == null || restId.isEmpty()) return false;
        for (int i = 0; i < items.size(); i++) {
            if (restId.equals(items.get(i).restId)) return true;
        }
        return false;
    }

    private void updateStateVisibility() {
        boolean hasItems = !items.isEmpty();
        boolean showLoading = loading && !hasItems;
        boolean showError = !loading && loadError && !hasItems;
        boolean showEmpty = !loading && !loadError && !hasItems;

        if (loadingBox != null) loadingBox.setVisibility(showLoading ? View.VISIBLE : View.GONE);
        if (errorView != null) {
            if (showError) errorView.setMessage(lastErrorMessage);
            errorView.setVisibility(showError ? View.VISIBLE : View.GONE);
        }
        if (emptyBox != null) {
            if (showEmpty) {
                if (activeTab == TAB_PUBLISHED) {
                    emptyText.setText(HarpyI18n.t("articles.empty_published",
                            "no published articles"));
                    emptyHint.setText(HarpyI18n.t("articles.empty_published_hint",
                            "publish a draft to see it here"));
                } else {
                    emptyText.setText(HarpyI18n.t("articles.empty_drafts", "no draft articles"));
                    emptyHint.setText(HarpyI18n.t("articles.empty_drafts_hint",
                            "start writing your first long-form article"));
                }
            }
            emptyBox.setVisibility(showEmpty ? View.VISIBLE : View.GONE);
        }
        if (pullToRefresh != null) {
            pullToRefresh.setVisibility(hasItems ? View.VISIBLE : View.GONE);
        }
        if (footerBox != null) {
            footerBox.setVisibility(loadingMore ? View.VISIBLE : View.GONE);
        }
    }

    private void showArticleMenu(View anchor, final BackendTypes.ArticleEntityItem item) {
        if (item == null || destroyed) return;
        final boolean isPublished = isPublishedItem(item);
        List<HarpyMenu.Item> menuItems = new ArrayList<HarpyMenu.Item>();
        menuItems.add(new HarpyMenu.Item(
                HarpyIcons.Icon.EDIT,
                HarpyI18n.t("articles.action_edit", "edit"),
                false, false,
                new Runnable() {
                    @Override
                    public void run() {
                        if (host != null) host.openArticleComposer(item);
                    }
                }));
        if (isPublished && item.restId != null && !item.restId.isEmpty()) {
            menuItems.add(new HarpyMenu.Item(
                    HarpyIcons.Icon.OPEN_EXTERNAL,
                    HarpyI18n.t("articles.action_open_x", "open in X"),
                    false, false,
                    new Runnable() {
                        @Override
                        public void run() {
                            if (host != null) {
                                host.openArticleUrl("https://x.com/i/article/" + item.restId);
                            }
                        }
                    }));
            menuItems.add(new HarpyMenu.Item(
                    HarpyIcons.Icon.EYE_SLASH,
                    HarpyI18n.t("articles.action_unpublish", "unpublish"),
                    false, false,
                    new Runnable() {
                        @Override
                        public void run() {
                            confirmUnpublish(item);
                        }
                    }));
        }
        menuItems.add(new HarpyMenu.Item(
                HarpyIcons.Icon.DELETE,
                HarpyI18n.t("articles.action_delete", "delete"),
                false, true,
                new Runnable() {
                    @Override
                    public void run() {
                        confirmDelete(item);
                    }
                }));
        HarpyMenu.show(anchor, theme, menuItems);
    }

    private void confirmUnpublish(final BackendTypes.ArticleEntityItem item) {
        if (item == null || item.restId == null || item.restId.isEmpty()) return;
        if (busyIds.contains(item.restId)) return;
        new HarpyDialog.Builder(activity, theme)
                .title(HarpyI18n.t("articles.unpublish_title", "unpublish article?"))
                .message(HarpyI18n.t("articles.unpublish_message",
                        "this article will be moved back to drafts and removed from public view."))
                .negativeButton(HarpyI18n.t("common.cancel", "cancel"), null)
                .positiveButton(HarpyI18n.t("articles.action_unpublish", "unpublish"),
                        false, new View.OnClickListener() {
                            @Override
                            public void onClick(View v) {
                                performUnpublish(item);
                            }
                        })
                .show();
    }

    private void performUnpublish(final BackendTypes.ArticleEntityItem item) {
        final String id = item.restId;
        if (id == null || id.isEmpty() || !busyIds.add(id)) return;
        if (!HarpyBackend.isReady() || HarpyBackend.get().articles() == null) {
            busyIds.remove(id);
            return;
        }
        if (adapter != null) adapter.notifyDataSetChanged();
        HarpyBackend.get().articles().unpublish(id, new BackendTypes.Callback<Boolean>() {
            @Override
            public void onSuccess(Boolean result) {
                runOnUi(new Runnable() {
                    @Override
                    public void run() {
                        busyIds.remove(id);
                        if (destroyed) return;
                        removeArticleById(id);
                        HarpyToast.show(activity, theme,
                                HarpyI18n.t("articles.unpublished", "moved back to drafts"),
                                false);
                    }
                });
            }

            @Override
            public void onError(final BackendTypes.Error error) {
                runOnUi(new Runnable() {
                    @Override
                    public void run() {
                        busyIds.remove(id);
                        if (destroyed) return;
                        if (adapter != null) adapter.notifyDataSetChanged();
                        String msg = error != null && error.message != null
                                && !error.message.isEmpty()
                                ? error.message
                                : HarpyI18n.t("articles.unpublish_failed",
                                        "failed to unpublish article");
                        HarpyToast.show(activity, theme, msg, true);
                    }
                });
            }
        });
    }

    private void confirmDelete(final BackendTypes.ArticleEntityItem item) {
        if (item == null || item.restId == null || item.restId.isEmpty()) return;
        if (busyIds.contains(item.restId)) return;
        String displayTitle = !safe(item.title).isEmpty()
                ? item.title
                : HarpyI18n.t("articles.untitled", "(untitled article)");
        new HarpyDialog.Builder(activity, theme)
                .title(HarpyI18n.t("articles.delete_title", "delete article?"))
                .message(HarpyI18n.tf("articles.delete_message",
                        "permanently delete \"%s\"? this cannot be undone.", displayTitle))
                .negativeButton(HarpyI18n.t("common.cancel", "cancel"), null)
                .positiveButton(HarpyI18n.t("articles.action_delete", "delete"),
                        true, new View.OnClickListener() {
                            @Override
                            public void onClick(View v) {
                                performDelete(item);
                            }
                        })
                .show();
    }

    private void performDelete(final BackendTypes.ArticleEntityItem item) {
        final String id = item.restId;
        if (id == null || id.isEmpty() || !busyIds.add(id)) return;
        if (!HarpyBackend.isReady() || HarpyBackend.get().articles() == null) {
            busyIds.remove(id);
            return;
        }
        if (adapter != null) adapter.notifyDataSetChanged();
        HarpyBackend.get().articles().deleteArticle(id, new BackendTypes.Callback<Boolean>() {
            @Override
            public void onSuccess(Boolean result) {
                runOnUi(new Runnable() {
                    @Override
                    public void run() {
                        busyIds.remove(id);
                        if (destroyed) return;
                        removeArticleById(id);
                        HarpyToast.show(activity, theme,
                                HarpyI18n.t("articles.deleted", "article deleted"), false);
                    }
                });
            }

            @Override
            public void onError(final BackendTypes.Error error) {
                runOnUi(new Runnable() {
                    @Override
                    public void run() {
                        busyIds.remove(id);
                        if (destroyed) return;
                        if (adapter != null) adapter.notifyDataSetChanged();
                        String msg = error != null && error.message != null
                                && !error.message.isEmpty()
                                ? error.message
                                : HarpyI18n.t("articles.delete_failed", "failed to delete article");
                        HarpyToast.show(activity, theme, msg, true);
                    }
                });
            }
        });
    }

    private void removeArticleById(String id) {
        for (int i = items.size() - 1; i >= 0; i--) {
            if (id.equals(items.get(i).restId)) {
                items.remove(i);
            }
        }
        if (adapter != null) adapter.notifyDataSetChanged();
        updateStateVisibility();
    }

    private boolean isPublishedItem(BackendTypes.ArticleEntityItem item) {
        if (item == null) return activeTab == TAB_PUBLISHED;
        if ("Published".equalsIgnoreCase(safe(item.lifecycleState))) return true;
        return activeTab == TAB_PUBLISHED && safe(item.lifecycleState).isEmpty();
    }

    private String previewFor(BackendTypes.ArticleEntityItem item) {
        if (item == null) return "";
        String preview = safe(item.previewText);
        if (!preview.isEmpty()) return preview;
        String body = safe(item.bodyText);
        if (!body.isEmpty()) return body;
        if (item.blockTexts != null) {
            for (int i = 0; i < item.blockTexts.size(); i++) {
                String line = safe(item.blockTexts.get(i));
                if (!line.isEmpty()) return line;
            }
        }
        return "";
    }

    private String formatTimestamp(long ms) {
        try {
            String pattern = theme.use24Hour ? "MMM d, yyyy \u00B7 HH:mm" : "MMM d, yyyy \u00B7 h:mm a";
            return new SimpleDateFormat(pattern, Locale.US).format(new Date(ms));
        } catch (Throwable ignored) {
            return "";
        }
    }

    private static String safe(String s) {
        return s != null ? s.trim() : "";
    }

    private void runOnUi(Runnable task) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        activity.runOnUiThread(task);
    }

    private final class ArticleAdapter extends BaseAdapter {
        @Override
        public int getCount() {
            return items.size();
        }

        @Override
        public Object getItem(int position) {
            return items.get(position);
        }

        @Override
        public long getItemId(int position) {
            return position;
        }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            final BackendTypes.ArticleEntityItem item = items.get(position);
            boolean isBusy = item.restId != null && busyIds.contains(item.restId);
            boolean isPublished = isPublishedItem(item);

            LinearLayout card = new LinearLayout(activity);
            card.setOrientation(LinearLayout.VERTICAL);
            card.setBackground(HarpyButtons.rippleSurface(activity, theme, theme.card,
                    HarpyTheme.withAlpha(theme.divider, 0x33), Math.max(1, dp(1)), 12,
                    HarpyTheme.withAlpha(theme.secondary, 0x1A)));
            card.setClipToOutline(true);
            card.setAlpha(isBusy ? 0.55f : 1f);
            card.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (host != null && !busyIds.contains(item.restId)) {
                        host.openArticleComposer(item);
                    }
                }
            });

            String coverUrl = safe(item.coverMediaUrl);
            if (!coverUrl.isEmpty()) {
                ImageView cover = new ImageView(activity);
                cover.setScaleType(ImageView.ScaleType.CENTER_CROP);
                GradientDrawable topClip = new GradientDrawable();
                topClip.setColor(theme.alternateCard);
                topClip.setCornerRadii(new float[]{
                        dp(12), dp(12), dp(12), dp(12), 0f, 0f, 0f, 0f
                });
                cover.setBackground(topClip);
                cover.setClipToOutline(true);
                ImageLoader.load(coverUrl, cover, theme);
                card.addView(cover, new LinearLayout.LayoutParams(-1, dp(148)));
            }

            LinearLayout body = new LinearLayout(activity);
            body.setOrientation(LinearLayout.VERTICAL);
            body.setPadding(dp(14), dp(12), dp(10), dp(14));

            LinearLayout metaRow = new LinearLayout(activity);
            metaRow.setOrientation(LinearLayout.HORIZONTAL);
            metaRow.setGravity(Gravity.CENTER_VERTICAL);

            TextView badge = new TextView(activity);
            badge.setText(isPublished
                    ? HarpyI18n.t("articles.state_published", "published")
                    : HarpyI18n.t("articles.state_draft", "draft"));
            badge.setTextSize(11 + theme.fontDelta);
            badge.setTypeface(Fonts.comfortaa(activity, isPublished));
            badge.setTextColor(isPublished ? theme.primary : theme.subtext);
            badge.setPadding(dp(8), dp(2), dp(8), dp(2));
            GradientDrawable badgeBg = new GradientDrawable();
            badgeBg.setCornerRadius(dp(10));
            if (isPublished) {
                badgeBg.setColor(HarpyTheme.withAlpha(theme.primary, 0x24));
                badgeBg.setStroke(Math.max(1, dp(1)), HarpyTheme.withAlpha(theme.primary, 0x55));
            } else {
                badgeBg.setColor(theme.alternateCard);
                badgeBg.setStroke(Math.max(1, dp(1)), HarpyTheme.withAlpha(theme.divider, 0x44));
            }
            badge.setBackground(badgeBg);
            metaRow.addView(badge, new LinearLayout.LayoutParams(-2, -2));

            TextView timeView = new TextView(activity);
            if (item.updatedAtMs > 0L) {
                timeView.setText(formatTimestamp(item.updatedAtMs));
            }
            timeView.setTextSize(11 + theme.fontDelta);
            timeView.setTypeface(Fonts.openSans(activity, false));
            timeView.setTextColor(theme.subtext);
            timeView.setSingleLine(true);
            timeView.setEllipsize(TextUtils.TruncateAt.END);
            LinearLayout.LayoutParams timeLp = new LinearLayout.LayoutParams(0, -2, 1f);
            timeLp.leftMargin = dp(8);
            metaRow.addView(timeView, timeLp);

            final ImageView moreBtn = HarpyIcons.create(activity,
                    HarpyIcons.Icon.ELLIPSIS_VERTICAL, dp(18), theme.subtext);
            moreBtn.setPadding(dp(9), dp(9), dp(9), dp(9));
            moreBtn.setBackground(HarpyButtons.transparentRipple(activity, theme, 18));
            HarpyA11y.button(moreBtn, HarpyI18n.t("articles.more_actions", "article actions"));
            moreBtn.setEnabled(!isBusy);
            moreBtn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    showArticleMenu(moreBtn, item);
                }
            });
            metaRow.addView(moreBtn, new LinearLayout.LayoutParams(dp(36), dp(36)));
            body.addView(metaRow, new LinearLayout.LayoutParams(-1, -2));

            String titleStr = safe(item.title);
            TextView title = new TextView(activity);
            title.setText(titleStr.isEmpty()
                    ? HarpyI18n.t("articles.untitled", "(untitled article)")
                    : titleStr);
            title.setTextSize(16 + theme.fontDelta);
            title.setTypeface(Fonts.comfortaa(activity, true));
            title.setTextColor(titleStr.isEmpty() ? theme.subtext : theme.text);
            title.setMaxLines(2);
            title.setEllipsize(TextUtils.TruncateAt.END);
            LinearLayout.LayoutParams tLp = new LinearLayout.LayoutParams(-1, -2);
            tLp.topMargin = dp(6);
            tLp.rightMargin = dp(4);
            body.addView(title, tLp);

            String previewStr = previewFor(item);
            if (!previewStr.isEmpty()) {
                TextView preview = new TextView(activity);
                preview.setText(previewStr);
                preview.setTextSize(13 + theme.fontDelta);
                preview.setTypeface(Fonts.openSans(activity, false));
                preview.setTextColor(theme.subtext);
                preview.setLineSpacing(0f, 1.2f);
                preview.setMaxLines(3);
                preview.setEllipsize(TextUtils.TruncateAt.END);
                LinearLayout.LayoutParams pLp = new LinearLayout.LayoutParams(-1, -2);
                pLp.topMargin = dp(6);
                pLp.rightMargin = dp(4);
                body.addView(preview, pLp);
            }

            card.addView(body, new LinearLayout.LayoutParams(-1, -2));
            return card;
        }
    }

    @Override
    public boolean onBackPressed() {
        if (HarpyMenu.dismissActive()) return true;
        if (host != null) {
            host.onArticlesBack();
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
        if (titleView != null) {
            titleView.setTextColor(theme.text);
            titleView.setTextSize(20 + theme.fontDelta);
        }
        styleNewButton();
        restyleTabs();
        if (footerSpinner != null) footerSpinner.setTheme(theme);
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
        if (emptyActionBtn != null) {
            emptyActionBtn.setTextColor(theme.primary);
            emptyActionBtn.setBackground(HarpyButtons.rippleSurface(activity, theme,
                    Color.TRANSPARENT, HarpyTheme.withAlpha(theme.primary, 0xCC),
                    Math.max(1, dp(1)), 12, HarpyTheme.withAlpha(theme.secondary, 0x1A)));
        }
        if (errorView != null) errorView.applyTheme(theme);
        if (pullToRefresh != null) pullToRefresh.setTheme(theme);
        populateLoadingBox();
        if (adapter != null) adapter.notifyDataSetChanged();
    }

    @Override
    public void onDestroy() {
        destroyed = true;
        generation++;
        HarpyMenu.dismissActive();
    }

    private int dp(float value) {
        return HarpySpacing.dp(activity, value);
    }
}
