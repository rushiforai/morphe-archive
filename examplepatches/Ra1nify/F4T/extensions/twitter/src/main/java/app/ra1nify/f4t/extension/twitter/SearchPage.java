package app.ra1nify.f4t.extension.twitter;

import android.app.Activity;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import app.ra1nify.f4t.extension.twitter.backend.HarpyBackend;
import app.ra1nify.f4t.extension.twitter.backend.BackendTypes;

/** Search landing page with query entry, trends, and history. */
final class SearchPage implements HarpyPage {

    interface Host {
        void onOpenTweetSearchFilter();

        void onOpenUserSearch(String query);

        void onOpenTweetSearch(String query);

        void onOpenExplore();
    }

    private static final String PREFS = "f4t_harpy";
    private static final String KEY_WOEID = "search_trends_woeid";
    private static final String KEY_LOC_NAME = "search_trends_location";

    private final Activity activity;
    private final Host host;
    private final int topInsetPx;
    private HarpyTheme theme;

    private ScrollView rootView;
    private LinearLayout content;

    private LinearLayout trendsBox;
    private LinearLayout recentUsersHolder;
    private LinearLayout recentTweetsHolder;
    private TextView trendsHeaderLabel;
    private FrameLayout trendsRefreshCard;
    private ImageView trendsRefreshButton;
    private int selectedWoeid = TrendsLocationSheet.WOEID_WORLDWIDE;
    private String selectedLocationName = "worldwide";
    private boolean trendsRefreshing;
    private boolean trendsError;
    private String trendsErrorDetail = "";
    private boolean trendsFetched;
    private int trendsGeneration;
    private final java.util.List<String[]> trendRows = new java.util.ArrayList<>();
    private boolean destroyed;

    private final Runnable resetRefreshTask = new Runnable() {
        @Override
        public void run() {
            if (destroyed) return;
            trendsRefreshing = false;
            updateRefreshState();
            if (trendRows.isEmpty() && !trendsError) renderTrends();
        }
    };

    SearchPage(Activity activity, Host host, HarpyTheme theme, int topInsetPx) {
        this.activity = activity;
        this.host = host;
        this.theme = theme;
        this.topInsetPx = topInsetPx;
        android.content.SharedPreferences prefs = activity.getSharedPreferences(PREFS,
                android.content.Context.MODE_PRIVATE);
        this.selectedWoeid = prefs.getInt(KEY_WOEID, TrendsLocationSheet.WOEID_WORLDWIDE);
        this.selectedLocationName = prefs.getString(KEY_LOC_NAME, "worldwide");
    }

    @Override
    public View onCreateView() {
        if (rootView != null) return rootView;
        ScrollView scroll = new ScrollView(activity);
        content = new LinearLayout(activity);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(16), 0, dp(16), dp(24));
        scroll.addView(content, new ScrollView.LayoutParams(-1, -2));
        buildContent();
        rootView = scroll;
        if (HarpyBackend.isReady()) {
            trendsRefreshing = true;
            updateRefreshState();
            renderTrendsLoading();
            fetchTrendsViaGraphql();
        } else {
            trendsError = true;
            renderTrends();
        }
        return rootView;
    }

    private boolean isWorldwideSelected() {
        return selectedWoeid == TrendsLocationSheet.WOEID_WORLDWIDE;
    }

    private void updateRefreshState() {
        if (trendsRefreshCard != null) {
            boolean enabled = !trendsRefreshing;
            trendsRefreshCard.setEnabled(enabled);
            trendsRefreshCard.setAlpha(enabled ? 1f : 0.4f);
        }
    }

    private void renderTrendsLoading() {
        if (trendsBox == null) return;
        trendsBox.removeAllViews();
        for (int i = 0; i < 8; i++) {
            LinearLayout row = new LinearLayout(activity);
            row.setOrientation(LinearLayout.VERTICAL);
            row.setPadding(dp(16), dp(14), dp(16), dp(14));
            GradientDrawable bg = new GradientDrawable();
            bg.setColor(theme.card);
            bg.setCornerRadius(dp(12));
            row.setBackground(bg);

            View line1 = new View(activity);
            line1.setBackground(Shimmer.create(theme, dp(8)));
            row.addView(line1, new LinearLayout.LayoutParams(dp(160), dp(15)));

            View line2 = new View(activity);
            line2.setBackground(Shimmer.create(theme, dp(8)));
            LinearLayout.LayoutParams lp2 = new LinearLayout.LayoutParams(dp(96), dp(12));
            lp2.topMargin = dp(8);
            row.addView(line2, lp2);

            LinearLayout.LayoutParams cardLp = new LinearLayout.LayoutParams(-1, -2);
            if (i > 0) cardLp.topMargin = dp(12);
            trendsBox.addView(row, cardLp);
        }
    }

    void resetForAccountSwitch() {
        trendsGeneration++;
        trendRows.clear();
        trendsFetched = false;
        trendsError = false;
        trendsRefreshing = false;
        updateRefreshState();
        if (trendsBox != null) renderTrends();
    }

    private void fetchTrendsViaGraphql() {
        final int requestedWoeid = selectedWoeid;
        final int generation = ++trendsGeneration;
        if (!HarpyBackend.isInstalled()) {
            trendsRefreshing = false;
            trendsFetched = true;
            updateRefreshState();
            renderTrends();
            return;
        }
        HarpyBackend.get().search().fetchTrendsByWoeid(requestedWoeid,
                new BackendTypes.Callback<java.util.List<BackendTypes.TrendItem>>() {
                    @Override
                    public void onSuccess(final java.util.List<BackendTypes.TrendItem> items) {
                        final java.util.List<String[]> trends = new java.util.ArrayList<>();
                        if (items != null) {
                            for (BackendTypes.TrendItem t : items) {
                                trends.add(new String[]{t.name, t.metaDescription, t.query});
                            }
                        }

                if (destroyed) return;
                activity.runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        if (destroyed) return;
                        if (generation != trendsGeneration || requestedWoeid != selectedWoeid) {
                            trendsRefreshing = false;
                            updateRefreshState();
                            renderTrends();
                            return;
                        }
                        trendsRefreshing = false;
                        trendsFetched = true;
                        updateRefreshState();
                        if (trends != null && !trends.isEmpty()) {
                            trendsError = false;
                            trendRows.clear();
                            trendRows.addAll(trends);
                            sortTrendRows();
                            renderTrends();
                        } else {
                            trendsError = trends == null;
                            renderTrends();
                        }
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
                                if (generation != trendsGeneration || requestedWoeid != selectedWoeid) {
                                    trendsRefreshing = false;
                                    updateRefreshState();
                                    renderTrends();
                                    return;
                                }
                                trendsRefreshing = false;
                                trendsFetched = true;
                                updateRefreshState();
                                trendsError = true;
                                trendsErrorDetail = ErrorRetryView.formatError("SearchPage", err);
                                renderTrends();
                            }
                        });
                    }
                });
    }

    private void refreshRecentSearches() {
        if (recentUsersHolder != null) {
            recentUsersHolder.removeAllViews();
            View users = SearchHistory.buildRecentSection(activity, theme,
                    SearchHistory.KIND_USERS, new SearchHistory.Listener() {
                        @Override
                        public void onQuerySelected(String query) {
                            host.onOpenUserSearch(query);
                        }
                    });
            recentUsersHolder.addView(users, new LinearLayout.LayoutParams(-1, -2));
            recentUsersHolder.setVisibility(users.getVisibility());
        }
        if (recentTweetsHolder != null) {
            recentTweetsHolder.removeAllViews();
            View tweets = SearchHistory.buildRecentSection(activity, theme,
                    SearchHistory.KIND_TWEETS, new SearchHistory.Listener() {
                        @Override
                        public void onQuerySelected(String query) {
                            host.onOpenTweetSearch(query);
                        }
                    });
            recentTweetsHolder.addView(tweets, new LinearLayout.LayoutParams(-1, -2));
            recentTweetsHolder.setVisibility(tweets.getVisibility());
        }
    }

    @Override
    public void onShow() {
        refreshRecentSearches();
        if (destroyed || rootView == null || trendsFetched || trendsRefreshing) return;
        if (!HarpyBackend.isReady()) return;
        if (trendRows.isEmpty() && !trendsError) {
            trendsRefreshing = true;
            updateRefreshState();
            renderTrendsLoading();
            fetchTrendsViaGraphql();
        }
    }

    private void buildContent() {
        View topSpacer = new View(activity);
        topSpacer.setLayoutParams(new LinearLayout.LayoutParams(-1, topInsetPx));
        content.addView(topSpacer, new LinearLayout.LayoutParams(-1, topInsetPx));

        LinearLayout.LayoutParams searchBarParams = new LinearLayout.LayoutParams(-1, -2);
        searchBarParams.topMargin = dp(8);
        content.addView(buildInlineSearchCard(), searchBarParams);

        LinearLayout.LayoutParams exploreParams = new LinearLayout.LayoutParams(-1, -2);
        exploreParams.topMargin = dp(12);
        content.addView(buildExploreCard(), exploreParams);

        LinearLayout quickRow = new LinearLayout(activity);
        quickRow.setOrientation(LinearLayout.HORIZONTAL);
        quickRow.addView(buildQuickPill("users", HarpyI18n.t("search.users", "users")),
                new LinearLayout.LayoutParams(0, -2, 1f));
        LinearLayout.LayoutParams rightPill = new LinearLayout.LayoutParams(0, -2, 1f);
        rightPill.leftMargin = dp(12);
        quickRow.addView(buildQuickPill("tweets", HarpyI18n.t("search.tweets", "tweets")),
                rightPill);
        LinearLayout.LayoutParams quickParams = new LinearLayout.LayoutParams(-1, -2);
        quickParams.topMargin = dp(12);
        content.addView(quickRow, quickParams);

        recentUsersHolder = new LinearLayout(activity);
        recentUsersHolder.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams usersParams = new LinearLayout.LayoutParams(-1, -2);
        usersParams.topMargin = dp(12);
        content.addView(recentUsersHolder, usersParams);
        recentTweetsHolder = new LinearLayout(activity);
        recentTweetsHolder.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams tweetsParams = new LinearLayout.LayoutParams(-1, -2);
        tweetsParams.topMargin = dp(12);
        content.addView(recentTweetsHolder, tweetsParams);
        refreshRecentSearches();

        content.addView(spacer(16));
        View divider = new View(activity);
        divider.setBackgroundColor(theme.divider);
        content.addView(divider, new LinearLayout.LayoutParams(-1, Math.max(1, dp(1))));
        content.addView(spacer(16));

        content.addView(buildTrendsHeader());

        content.addView(spacer(16));
        trendsBox = new LinearLayout(activity);
        trendsBox.setOrientation(LinearLayout.VERTICAL);
        content.addView(trendsBox, new LinearLayout.LayoutParams(-1, -2));
        renderTrends();
    }

    private View buildInlineSearchCard() {
        LinearLayout card = new LinearLayout(activity);
        card.setOrientation(LinearLayout.HORIZONTAL);
        card.setGravity(Gravity.CENTER_VERTICAL);
        card.setPadding(dp(14), dp(8), dp(8), dp(8));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(theme.card);
        bg.setCornerRadius(dp(14));
        bg.setStroke(Math.max(1, dp(1)), HarpyTheme.withAlpha(theme.divider, 0x55));
        card.setBackground(bg);

        ImageView icon = HarpyIcons.create(activity, HarpyIcons.Icon.SEARCH,
                dp(19), theme.subtext);
        card.addView(icon, new LinearLayout.LayoutParams(dp(19), dp(19)));

        final EditText input = new EditText(activity);
        input.setSingleLine(true);
        input.setBackground(null);
        input.setInputType(InputType.TYPE_CLASS_TEXT);
        input.setImeOptions(EditorInfo.IME_ACTION_SEARCH);
        input.setHint(HarpyI18n.t("search.input_hint", "search posts or @users"));
        input.setHintTextColor(theme.subtext);
        input.setTextColor(theme.text);
        input.setTextSize(15 + theme.fontDelta);
        input.setTypeface(Fonts.openSans(activity, false));
        input.setPadding(dp(10), dp(6), dp(8), dp(6));
        input.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView v, int actionId, KeyEvent event) {
                if (actionId == EditorInfo.IME_ACTION_SEARCH
                        || (event != null && event.getKeyCode() == KeyEvent.KEYCODE_ENTER
                                && event.getAction() == KeyEvent.ACTION_DOWN)) {
                    String q = input.getText() != null ? input.getText().toString().trim() : "";
                    if (!q.isEmpty()) {
                        InputMethodManager imm = (InputMethodManager) activity
                                .getSystemService(android.content.Context.INPUT_METHOD_SERVICE);
                        if (imm != null) {
                            imm.hideSoftInputFromWindow(input.getWindowToken(), 0);
                        }
                        if (q.startsWith("@") && !q.contains(" ")) {
                            host.onOpenUserSearch(q.substring(1));
                        } else {
                            host.onOpenTweetSearch(q);
                        }
                    }
                    return true;
                }
                return false;
            }
        });
        card.addView(input, new LinearLayout.LayoutParams(0, -2, 1f));

        ImageView filterBtn = HarpyIcons.create(activity, HarpyIcons.Icon.FILTER,
                dp(19), theme.accent);
        filterBtn.setPadding(dp(9), dp(9), dp(9), dp(9));
        filterBtn.setBackground(HarpyButtons.transparentRipple(activity, theme, 18));
        HarpyA11y.button(filterBtn, HarpyI18n.t("timeline.change_filter", "search filters"));
        filterBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                host.onOpenTweetSearchFilter();
            }
        });
        card.addView(filterBtn, new LinearLayout.LayoutParams(dp(37), dp(37)));
        return card;
    }

    private View buildQuickPill(final String mode, String label) {
        LinearLayout pill = new LinearLayout(activity);
        pill.setOrientation(LinearLayout.HORIZONTAL);
        pill.setGravity(Gravity.CENTER);
        pill.setPadding(dp(12), dp(11), dp(12), dp(11));
        pill.setBackground(HarpyButtons.cardRipple(activity, theme));
        pill.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                submit(mode);
            }
        });
        HarpyIcons.Icon ic = "users".equals(mode) ? HarpyIcons.Icon.PERSON : HarpyIcons.Icon.SEARCH;
        ImageView icon = HarpyIcons.create(activity, ic, dp(16), theme.text);
        pill.addView(icon, new LinearLayout.LayoutParams(dp(16), dp(16)));
        TextView text = new TextView(activity);
        text.setText(label);
        text.setTextSize(14 + theme.fontDelta);
        text.setTypeface(Fonts.comfortaa(activity, false));
        text.setTextColor(theme.text);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-2, -2);
        lp.leftMargin = dp(8);
        pill.addView(text, lp);
        HarpyA11y.button(pill, label);
        return pill;
    }

    private View buildExploreCard() {
        LinearLayout card = new LinearLayout(activity);
        card.setOrientation(LinearLayout.HORIZONTAL);
        card.setGravity(Gravity.CENTER_VERTICAL);
        card.setPadding(dp(16), dp(14), dp(16), dp(14));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(theme.card);
        bg.setCornerRadius(dp(12));
        card.setBackground(bg);
        card.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                host.onOpenExplore();
            }
        });
        HarpyA11y.button(card, HarpyI18n.t("search.explore_title", "explore"));

        ImageView icon = HarpyIcons.create(activity, HarpyIcons.Icon.TRENDING_UP,
                dp(20), theme.primary);
        card.addView(icon, new LinearLayout.LayoutParams(dp(20), dp(20)));

        LinearLayout texts = new LinearLayout(activity);
        texts.setOrientation(LinearLayout.VERTICAL);
        TextView title = new TextView(activity);
        title.setText(HarpyI18n.t("search.explore_title", "explore"));
        title.setTextSize(16 + theme.fontDelta);
        title.setTypeface(Fonts.comfortaa(activity, false));
        title.setTextColor(theme.text);
        texts.addView(title);
        TextView sub = new TextView(activity);
        sub.setText(HarpyI18n.t("search.explore_desc",
                "trending, news, sports & more"));
        sub.setTextSize(13 + theme.fontDelta);
        sub.setTypeface(Fonts.openSans(activity, false));
        sub.setTextColor(theme.subtext);
        LinearLayout.LayoutParams sp = new LinearLayout.LayoutParams(-1, -2);
        sp.topMargin = dp(2);
        texts.addView(sub, sp);
        LinearLayout.LayoutParams tp = new LinearLayout.LayoutParams(0, -2, 1f);
        tp.leftMargin = dp(12);
        card.addView(texts, tp);

        ImageView chevron = HarpyIcons.create(activity,
                HarpyIcons.Icon.BACK_CHEVRON, dp(18), theme.subtext);
        chevron.setScaleX(-1f);
        card.addView(chevron, new LinearLayout.LayoutParams(dp(18), dp(18)));
        return card;
    }

    private View buildEntryCard(final String mode, String label) {
        LinearLayout card = new LinearLayout(activity);
        card.setOrientation(LinearLayout.HORIZONTAL);
        card.setGravity(Gravity.CENTER_VERTICAL);
        card.setPadding(dp(16), dp(16), dp(16), dp(16));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(theme.card);
        bg.setCornerRadius(dp(12));
        card.setBackground(bg);
        card.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                submit(mode);
            }
        });

        ImageView icon = HarpyIcons.create(
                activity, HarpyIcons.Icon.SEARCH, dp(20), theme.text);
        card.addView(icon, new LinearLayout.LayoutParams(dp(20), dp(20)));

        TextView text = new TextView(activity);
        text.setText(label);
        text.setTextSize(16 + theme.fontDelta);
        text.setTypeface(Fonts.comfortaaLight(activity));
        text.setTextColor(theme.text);
        LinearLayout.LayoutParams textParams = new LinearLayout.LayoutParams(-2, -2);
        textParams.leftMargin = dp(24);
        card.addView(text, textParams);
        return card;
    }

    private View buildTrendsHeader() {
        LinearLayout headerRow = new LinearLayout(activity);
        headerRow.setOrientation(LinearLayout.HORIZONTAL);
        headerRow.setGravity(Gravity.CENTER_VERTICAL);

        LinearLayout locCard = new LinearLayout(activity);
        locCard.setOrientation(LinearLayout.HORIZONTAL);
        locCard.setGravity(Gravity.CENTER_VERTICAL);
        locCard.setPadding(dp(16), dp(16), dp(16), dp(16));
        GradientDrawable locBg = new GradientDrawable();
        locBg.setColor(theme.card);
        locBg.setCornerRadius(dp(12));
        locCard.setBackground(locBg);
        locCard.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openLocationPicker();
            }
        });
        HarpyA11y.button(locCard, formatLocationLabel());

        ImageView pin = HarpyIcons.create(
                activity, HarpyIcons.Icon.MAP_PIN, dp(20), theme.primary);
        locCard.addView(pin, new LinearLayout.LayoutParams(dp(20), dp(20)));

        trendsHeaderLabel = new TextView(activity);
        trendsHeaderLabel.setText(formatLocationLabel());
        trendsHeaderLabel.setTextSize(16 + theme.fontDelta);
        trendsHeaderLabel.setTypeface(Fonts.comfortaaLight(activity));
        trendsHeaderLabel.setTextColor(theme.primary);
        LinearLayout.LayoutParams labelParams = new LinearLayout.LayoutParams(0, -2, 1f);
        labelParams.leftMargin = dp(24);
        locCard.addView(trendsHeaderLabel, labelParams);
        headerRow.addView(locCard, new LinearLayout.LayoutParams(0, -2, 1f));

        trendsRefreshCard = new FrameLayout(activity);
        trendsRefreshCard.setPadding(dp(16), dp(16), dp(16), dp(16));
        GradientDrawable refreshBg = new GradientDrawable();
        refreshBg.setColor(theme.card);
        refreshBg.setCornerRadius(dp(12));
        trendsRefreshCard.setBackground(refreshBg);
        trendsRefreshButton = HarpyIcons.create(
                activity, HarpyIcons.Icon.REFRESH, dp(20), theme.text);
        FrameLayout.LayoutParams rIconParams = new FrameLayout.LayoutParams(dp(20), dp(20));
        rIconParams.gravity = Gravity.CENTER;
        trendsRefreshCard.addView(trendsRefreshButton, rIconParams);
        boolean refreshEnabled = !trendsRefreshing && isWorldwideSelected();
        trendsRefreshCard.setEnabled(refreshEnabled);
        trendsRefreshCard.setAlpha(refreshEnabled ? 1f : 0.4f);
        HarpyA11y.button(trendsRefreshCard, HarpyI18n.t("common.refresh", "refresh"));
        trendsRefreshCard.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                try {
                    trendsRefreshCard.performHapticFeedback(
                            android.view.HapticFeedbackConstants.KEYBOARD_TAP);
                } catch (Throwable ignored) {
                }
                refreshTrends();
            }
        });
        LinearLayout.LayoutParams refreshParams = new LinearLayout.LayoutParams(-2, -2);
        refreshParams.leftMargin = dp(16);
        headerRow.addView(trendsRefreshCard, refreshParams);
        return headerRow;
    }

    private String formatLocationLabel() {
        if (selectedWoeid == TrendsLocationSheet.WOEID_WORLDWIDE
                || selectedLocationName == null
                || selectedLocationName.trim().isEmpty()
                || "worldwide".equalsIgnoreCase(selectedLocationName.trim())) {
            return HarpyI18n.t("search.worldwide_trends", "worldwide trends");
        }
        return HarpyI18n.tf("search.trends_in", "trends in %s", selectedLocationName.trim());
    }

    private void openLocationPicker() {
        TrendsLocationSheet.show(activity, theme, selectedWoeid,
                new TrendsLocationSheet.Listener() {
                    @Override
                    public void onLocationSelected(int woeid, String name) {
                        selectedWoeid = woeid;
                        selectedLocationName = (name != null && !name.trim().isEmpty())
                                ? name.trim() : "worldwide";
                        try {
                            activity.getSharedPreferences(PREFS,
                                            android.content.Context.MODE_PRIVATE)
                                    .edit()
                                    .putInt(KEY_WOEID, selectedWoeid)
                                    .putString(KEY_LOC_NAME, selectedLocationName)
                                    .apply();
                        } catch (Throwable ignored) {
                        }
                        if (trendsHeaderLabel != null) {
                            trendsHeaderLabel.setText(formatLocationLabel());
                        }
                        if (trendsBox != null) trendsBox.removeCallbacks(resetRefreshTask);
                        trendsRefreshing = false;
                        trendsError = false;
                        trendsFetched = false;
                        trendRows.clear();
                        refreshTrends();
                    }

                    @Override
                    public void onOpenExplore() {
                        if (host != null) host.onOpenExplore();
                    }
                });
    }

    private void refreshTrends() {
        if (trendsRefreshing) return;
        trendsRefreshing = true;
        updateRefreshState();
        if (HarpyBackend.isReady()) {
            renderTrendsLoading();
            fetchTrendsViaGraphql();
        } else {
            trendsError = true;
            trendsRefreshing = false;
            updateRefreshState();
            renderTrends();
        }
    }

    private void submit(String mode) {
        if ("users".equals(mode)) {
            host.onOpenUserSearch("");
        } else {
            host.onOpenTweetSearch("");
        }
    }

    private void openExplore() {
        host.onOpenExplore();
    }

    private void sortTrendRows() {
        java.util.Collections.sort(trendRows, new java.util.Comparator<String[]>() {
            @Override
            public int compare(String[] a, String[] b) {
                long av = parseVolume(a);
                long bv = parseVolume(b);
                return Long.compare(bv, av);
            }
        });
    }

    private static long parseVolume(String[] row) {
        if (row == null || row.length < 4 || row[3] == null || row[3].isEmpty()) return 0L;
        try {
            return Long.parseLong(row[3].trim());
        } catch (Throwable ignored) {
            return 0L;
        }
    }

    private void renderTrends() {
        if (trendsBox == null) return;
        trendsBox.removeAllViews();
        if (trendRows.isEmpty()) {
            if (trendsError) {
                trendsBox.addView(new ErrorRetryView(activity, theme,
                        HarpyI18n.t("search.error_trends", "error requesting trends"),
                        trendsErrorDetail,
                        new Runnable() {
                            @Override
                            public void run() {
                                refreshTrends();
                            }
                        }));
                return;
            }
            TextView empty = new TextView(activity);
            empty.setText(HarpyI18n.t("search.no_trends", "no trends"));
            empty.setTextSize(16);
            empty.setTypeface(Fonts.openSans(activity, false));
            empty.setTextColor(theme.subtext);
            empty.setGravity(Gravity.CENTER);
            trendsBox.addView(empty, new LinearLayout.LayoutParams(-1, -2));
            return;
        }
        for (int i = 0; i < trendRows.size(); i++) {
            final String[] row = trendRows.get(i);
            LinearLayout card = new LinearLayout(activity);
            card.setOrientation(LinearLayout.HORIZONTAL);
            card.setGravity(Gravity.CENTER_VERTICAL);
            card.setPadding(dp(16), dp(12), dp(16), dp(12));
            GradientDrawable bg = new GradientDrawable();
            bg.setColor(theme.card);
            bg.setCornerRadius(dp(12));
            card.setBackground(bg);
            card.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    openTrend(row);
                }
            });
            ImageView icon = HarpyIcons.create(
                    activity, HarpyIcons.Icon.TRENDING_UP, dp(20), theme.text);
            card.addView(icon, new LinearLayout.LayoutParams(dp(20), dp(20)));
            LinearLayout texts = new LinearLayout(activity);
            texts.setOrientation(LinearLayout.VERTICAL);
            TextView name = new TextView(activity);
            name.setText(row[0]);
            name.setTextSize(16 + theme.fontDelta);
            name.setTypeface(Fonts.comfortaaLight(activity));
            name.setTextColor(theme.text);
            name.setSingleLine(true);
            name.setEllipsize(android.text.TextUtils.TruncateAt.END);
            name.setTextDirection(View.TEXT_DIRECTION_LTR);
            texts.addView(name);
            if (!row[1].isEmpty()) {
                TextView meta = new TextView(activity);
                meta.setText(row[1]);
                meta.setTextSize(14 + theme.fontDelta);
                meta.setTypeface(Fonts.comfortaaLight(activity));
                meta.setTextColor(theme.subtext);
                LinearLayout.LayoutParams metaParams =
                        new LinearLayout.LayoutParams(-1, -2);
                metaParams.topMargin = dp(4);
                texts.addView(meta, metaParams);
            }
            LinearLayout.LayoutParams textParams =
                    new LinearLayout.LayoutParams(0, -2, 1f);
            textParams.leftMargin = dp(24);
            texts.setLayoutParams(textParams);
            card.addView(texts);
            LinearLayout.LayoutParams cardParams =
                    new LinearLayout.LayoutParams(-1, -2);
            if (i > 0) cardParams.topMargin = dp(16);
            trendsBox.addView(card, cardParams);
        }
    }

    private void openTrend(String[] row) {
        String query = row[0];
        String clickUrl = row.length > 2 ? row[2] : "";
        int qIdx = clickUrl.indexOf("query=");
        if (qIdx >= 0) {
            String rest = clickUrl.substring(qIdx + "query=".length());
            int amp = rest.indexOf('&');
            if (amp >= 0) rest = rest.substring(0, amp);
            try {
                query = Uri.decode(rest.replace('+', ' '));
            } catch (Throwable ignored) {
            }
        }
        host.onOpenTweetSearch(query);
    }

    @Override
    public void onDestroy() {
        destroyed = true;
        if (trendsBox != null) trendsBox.removeCallbacks(resetRefreshTask);
    }

    @Override
    public void onThemeChanged(HarpyTheme newTheme) {
        theme = newTheme;
        if (content == null) return;
        content.removeAllViews();
        buildContent();
    }

    private View spacer(int dpValue) {
        View view = new View(activity);
        view.setLayoutParams(new LinearLayout.LayoutParams(-1, dp(dpValue)));
        return view;
    }

    private int dp(float value) {
        return HarpySpacing.dp(activity, value);
    }
}
