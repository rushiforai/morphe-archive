package app.ra1nify.f4t.extension.twitter;

import android.app.Activity;
import android.graphics.Color;
import android.graphics.Outline;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.text.Editable;
import android.text.InputType;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewOutlineProvider;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.AbsListView;
import android.widget.BaseAdapter;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.ProgressBar;
import android.widget.TextView;

import app.ra1nify.f4t.extension.twitter.backend.BackendServices;
import app.ra1nify.f4t.extension.twitter.backend.BackendTypes;
import app.ra1nify.f4t.extension.twitter.backend.HarpyBackend;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/** Community search page for global and in-community queries. */
final class CommunitySearchPage implements HarpyPage, TweetCardView.Listener {

    interface Host {
        void onCommunitySearchBack();

        void openCommunity(CommunityModel community);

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
    }

    private static final int STATE_INITIAL = 0;
    private static final int STATE_LOADING = 1;
    private static final int STATE_RESULTS = 2;
    private static final int STATE_EMPTY = 3;
    private static final int STATE_ERROR = 4;

    private static final BackendServices.CommunityRankingMode[] RANKING_MODES = {
            BackendServices.CommunityRankingMode.RELEVANCE,
            BackendServices.CommunityRankingMode.RECENCY,
            BackendServices.CommunityRankingMode.LIKES
    };

    private final Activity activity;
    private final Host host;
    private final int topInsetPx;
    private final CommunityModel scopeCommunity;
    private HarpyTheme theme;

    private String currentQuery = "";
    private BackendServices.CommunityRankingMode rankingMode =
            BackendServices.CommunityRankingMode.RELEVANCE;
    private boolean hasSearched;
    private int viewState = STATE_INITIAL;
    private int searchGeneration;
    private String nextCursor = "";
    private boolean loadingMore;
    private boolean suppressTextWatcher;
    private volatile boolean destroyed;

    private LinearLayout rootView;
    private FrameLayout fieldCard;
    private EditText editText;
    private View clearButton;
    private GradientDrawable unfocusedBg;
    private GradientDrawable focusedBg;
    private LinearLayout scopeHeader;
    private final TextView[] rankingPills = new TextView[3];
    private ListView listView;
    private FrameLayout footerContainer;
    private ProgressBar footerSpinner;
    private LinearLayout initialBox;
    private LinearLayout loadingBox;
    private LinearLayout emptyBox;
    private ErrorRetryView errorView;
    private CommunityAdapter communityAdapter;
    private PostAdapter postAdapter;
    private Runnable pendingFocus;

    CommunitySearchPage(Activity activity, Host host, HarpyTheme theme, int topInsetPx,
                        CommunityModel scopeCommunity) {
        this.activity = activity;
        this.host = host;
        this.theme = theme;
        this.topInsetPx = topInsetPx;
        this.scopeCommunity = scopeCommunity;
    }

    private boolean isScopedPostSearch() {
        return scopeCommunity != null;
    }

    @Override
    public View onCreateView() {
        if (rootView != null) return rootView;
        rootView = new LinearLayout(activity);
        rootView.setOrientation(LinearLayout.VERTICAL);
        buildContent();
        applyViewState(STATE_INITIAL);
        requestSearchFocus();
        return rootView;
    }

    private void buildContent() {
        cancelPendingFocus();
        rootView.removeAllViews();
        rootView.setBackgroundColor(theme.background);

        View topSpacer = new View(activity);
        rootView.addView(topSpacer, new LinearLayout.LayoutParams(-1, topInsetPx));
        rootView.addView(buildSearchBar(), new LinearLayout.LayoutParams(-1, dp(56)));

        if (isScopedPostSearch()) {
            scopeHeader = buildScopeHeader();
            rootView.addView(scopeHeader, new LinearLayout.LayoutParams(-1, -2));
        } else {
            scopeHeader = null;
        }

        FrameLayout body = new FrameLayout(activity);

        listView = new ListView(activity);
        listView.setDivider(null);
        listView.setDividerHeight(0);
        listView.setCacheColorHint(Color.TRANSPARENT);
        listView.setSelector(android.R.color.transparent);
        listView.setClipToPadding(false);
        listView.setPadding(dp(16), dp(12), dp(16), dp(24));

        footerContainer = new FrameLayout(activity);
        footerContainer.setLayoutParams(new AbsListView.LayoutParams(-1, -2));
        footerContainer.setPadding(0, dp(8), 0, dp(16));
        footerSpinner = new ProgressBar(activity);
        FrameLayout.LayoutParams spParams =
                new FrameLayout.LayoutParams(dp(24), dp(24), Gravity.CENTER);
        footerContainer.addView(footerSpinner, spParams);
        footerSpinner.setVisibility(loadingMore ? View.VISIBLE : View.GONE);
        listView.addFooterView(footerContainer, null, false);

        if (isScopedPostSearch()) {
            postAdapter = new PostAdapter();
            communityAdapter = null;
            listView.setAdapter(postAdapter);
        } else {
            communityAdapter = new CommunityAdapter();
            postAdapter = null;
            listView.setAdapter(communityAdapter);
        }

        listView.setOnScrollListener(new AbsListView.OnScrollListener() {
            @Override
            public void onScrollStateChanged(AbsListView view, int scrollState) {
            }

            @Override
            public void onScroll(AbsListView view, int firstVisible,
                                 int visibleCount, int totalCount) {
                if (totalCount > 0 && firstVisible + visibleCount >= totalCount - 3) {
                    loadMore();
                }
            }
        });
        body.addView(listView, new FrameLayout.LayoutParams(-1, -1));

        initialBox = buildInitialBox();
        body.addView(initialBox, new FrameLayout.LayoutParams(-1, -1));

        loadingBox = buildLoadingBox();
        body.addView(loadingBox, new FrameLayout.LayoutParams(-1, -1));

        emptyBox = buildEmptyBox();
        body.addView(emptyBox, new FrameLayout.LayoutParams(-1, -1));

        errorView = new ErrorRetryView(activity, theme, null, new Runnable() {
            @Override
            public void run() {
                if (!currentQuery.isEmpty()) submitQuery(currentQuery);
            }
        });
        errorView.setVisibility(View.GONE);
        body.addView(errorView, new FrameLayout.LayoutParams(-1, -1));

        rootView.addView(body, new LinearLayout.LayoutParams(-1, 0, 1f));
        updateClearState();
        updateFieldBackground();
        updateRankingPills();
    }

    private View buildSearchBar() {
        LinearLayout bar = new LinearLayout(activity);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        bar.setPadding(dp(8), dp(4), dp(16), dp(4));

        ImageView back = HarpyIcons.create(activity,
                HarpyIcons.Icon.BACK_CHEVRON, dp(20), theme.text);
        back.setPadding(dp(10), dp(10), dp(10), dp(10));
        back.setLayoutParams(new LinearLayout.LayoutParams(dp(40), dp(40)));
        back.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                hideKeyboard();
                host.onCommunitySearchBack();
            }
        });
        HarpyA11y.button(back, HarpyI18n.t("common.back", "back"));
        bar.addView(back);

        fieldCard = new FrameLayout(activity);
        unfocusedBg = fieldDrawable(1, theme.divider);
        focusedBg = fieldDrawable(2, theme.accent);
        fieldCard.setBackground(unfocusedBg);

        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        fieldCard.addView(row, new FrameLayout.LayoutParams(-1, -1));

        editText = new EditText(activity);
        editText.setBackground(null);
        editText.setSingleLine(true);
        editText.setInputType(InputType.TYPE_CLASS_TEXT);
        editText.setImeOptions(EditorInfo.IME_ACTION_SEARCH);
        editText.setTextSize(16);
        editText.setTypeface(Fonts.openSans(activity, false));
        editText.setTextColor(theme.text);
        editText.setHintTextColor(theme.subtext);
        editText.setHint(isScopedPostSearch()
                ? HarpyI18n.t("communities.search_posts_hint", "search posts or #hashtags")
                : HarpyI18n.t("communities.search_hint", "search communities"));
        editText.setGravity(Gravity.CENTER_VERTICAL);
        editText.setPadding(dp(12), 0, dp(8), 0);
        if (!currentQuery.isEmpty()) {
            suppressTextWatcher = true;
            editText.setText(currentQuery);
            editText.setSelection(currentQuery.length());
            suppressTextWatcher = false;
        }
        row.addView(editText, new LinearLayout.LayoutParams(0, -1, 1f));

        FrameLayout clearWrap = new FrameLayout(activity);
        ImageView clearIcon = HarpyIcons.create(
                activity, HarpyIcons.Icon.CLOSE, dp(16), theme.text);
        clearWrap.addView(clearIcon,
                new FrameLayout.LayoutParams(dp(16), dp(16), Gravity.CENTER));
        clearButton = clearWrap;
        HarpyA11y.button(clearWrap, HarpyI18n.t("common.clear", "clear"));
        clearWrap.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                clearSearch();
            }
        });
        row.addView(clearWrap, new LinearLayout.LayoutParams(dp(40), -1));

        editText.setOnFocusChangeListener(new View.OnFocusChangeListener() {
            @Override
            public void onFocusChange(View v, boolean hasFocus) {
                updateFieldBackground();
            }
        });
        editText.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                if (suppressTextWatcher) return;
                updateClearState();
            }
        });
        editText.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView v, int actionId, KeyEvent event) {
                if (actionId == EditorInfo.IME_ACTION_SEARCH
                        || actionId == EditorInfo.IME_ACTION_DONE
                        || (event != null && event.getKeyCode() == KeyEvent.KEYCODE_ENTER
                        && event.getAction() == KeyEvent.ACTION_DOWN)) {
                    String q = editText.getText() != null
                            ? editText.getText().toString().trim() : "";
                    if (!q.isEmpty()) submitQuery(q);
                    return true;
                }
                return false;
            }
        });

        LinearLayout.LayoutParams fieldParams = new LinearLayout.LayoutParams(0, dp(44), 1f);
        fieldParams.leftMargin = dp(4);
        bar.addView(fieldCard, fieldParams);
        return bar;
    }

    private LinearLayout buildScopeHeader() {
        LinearLayout header = new LinearLayout(activity);
        header.setOrientation(LinearLayout.VERTICAL);
        header.setPadding(dp(16), dp(2), dp(16), dp(8));

        String scopeName = "";
        if (scopeCommunity != null) {
            scopeName = scopeCommunity.name != null && !scopeCommunity.name.isEmpty()
                    ? scopeCommunity.name : scopeCommunity.id;
        }
        TextView subtitle = new TextView(activity);
        subtitle.setText(HarpyI18n.tf("communities.searching_in",
                "in %s", scopeName));
        subtitle.setTextSize(13 + theme.fontDelta);
        subtitle.setTypeface(Fonts.openSans(activity, false));
        subtitle.setTextColor(theme.subtext);
        subtitle.setSingleLine(true);
        subtitle.setEllipsize(TextUtils.TruncateAt.END);
        header.addView(subtitle, new LinearLayout.LayoutParams(-1, -2));

        LinearLayout pillsRow = new LinearLayout(activity);
        pillsRow.setOrientation(LinearLayout.HORIZONTAL);
        pillsRow.setGravity(Gravity.CENTER_VERTICAL);
        String[] labels = {
                HarpyI18n.t("communities.rank_relevance", "relevance"),
                HarpyI18n.t("communities.rank_recency", "recency"),
                HarpyI18n.t("communities.rank_likes", "likes")
        };
        for (int i = 0; i < RANKING_MODES.length; i++) {
            final BackendServices.CommunityRankingMode mode = RANKING_MODES[i];
            TextView pill = new TextView(activity);
            pill.setText(labels[i]);
            pill.setTextSize(13 + theme.fontDelta);
            pill.setTypeface(Fonts.comfortaa(activity, false));
            pill.setGravity(Gravity.CENTER);
            pill.setPadding(dp(14), dp(7), dp(14), dp(7));
            pill.setClickable(true);
            pill.setFocusable(true);
            pill.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    selectRankingMode(mode);
                }
            });
            rankingPills[i] = pill;
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-2, -2);
            if (i > 0) lp.leftMargin = dp(8);
            pillsRow.addView(pill, lp);
        }
        LinearLayout.LayoutParams rowParams = new LinearLayout.LayoutParams(-1, -2);
        rowParams.topMargin = dp(8);
        header.addView(pillsRow, rowParams);

        return header;
    }

    private LinearLayout buildInitialBox() {
        LinearLayout box = new LinearLayout(activity);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setGravity(Gravity.CENTER);
        box.setPadding(dp(32), dp(24), dp(32), dp(24));

        ImageView icon = HarpyIcons.create(activity,
                HarpyIcons.Icon.SEARCH, dp(32), HarpyTheme.withAlpha(theme.subtext, 0x99));
        HarpyA11y.decorative(icon);
        box.addView(icon, new LinearLayout.LayoutParams(dp(32), dp(32)));

        TextView msg = new TextView(activity);
        msg.setText(isScopedPostSearch()
                ? HarpyI18n.t("communities.search_posts_initial",
                "search posts or #hashtags in this community")
                : HarpyI18n.t("communities.search_initial",
                "search communities by name or topic"));
        msg.setTextSize(15 + theme.fontDelta);
        msg.setTypeface(Fonts.comfortaaLight(activity));
        msg.setTextColor(theme.subtext);
        msg.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams mp = new LinearLayout.LayoutParams(-2, -2);
        mp.topMargin = dp(12);
        box.addView(msg, mp);
        return box;
    }

    private LinearLayout buildLoadingBox() {
        LinearLayout box = new LinearLayout(activity);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(16), dp(12), dp(16), dp(24));
        int count = isScopedPostSearch() ? 5 : 4;
        for (int i = 0; i < count; i++) {
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
            if (i > 0) lp.topMargin = dp(12);
            box.addView(isScopedPostSearch()
                    ? Shimmer.tweetPlaceholder(activity, theme)
                    : buildCommunityPlaceholder(), lp);
        }
        box.setVisibility(View.GONE);
        return box;
    }

    private View buildCommunityPlaceholder() {
        LinearLayout card = new LinearLayout(activity);
        card.setOrientation(LinearLayout.VERTICAL);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(theme.card);
        bg.setCornerRadius(dp(12));
        card.setBackground(bg);

        View banner = new View(activity);
        banner.setBackground(Shimmer.create(theme, dp(12)));
        card.addView(banner, new LinearLayout.LayoutParams(-1, dp(72)));

        LinearLayout content = new LinearLayout(activity);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(14), dp(12), dp(14), dp(14));

        View titleBar = new View(activity);
        titleBar.setBackground(Shimmer.create(theme, dp(6)));
        content.addView(titleBar, new LinearLayout.LayoutParams(dp(180), dp(14)));

        View metaBar = new View(activity);
        metaBar.setBackground(Shimmer.create(theme, dp(5)));
        LinearLayout.LayoutParams mp = new LinearLayout.LayoutParams(dp(110), dp(10));
        mp.topMargin = dp(8);
        content.addView(metaBar, mp);

        View descBar = new View(activity);
        descBar.setBackground(Shimmer.create(theme, dp(5)));
        LinearLayout.LayoutParams dpParams = new LinearLayout.LayoutParams(-1, dp(10));
        dpParams.topMargin = dp(10);
        content.addView(descBar, dpParams);

        card.addView(content, new LinearLayout.LayoutParams(-1, -2));
        return card;
    }

    private LinearLayout buildEmptyBox() {
        LinearLayout box = new LinearLayout(activity);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setGravity(Gravity.CENTER);
        box.setPadding(dp(24), dp(24), dp(24), dp(24));

        TextView title = new TextView(activity);
        title.setText(isScopedPostSearch()
                ? HarpyI18n.t("communities.no_posts_found", "no matching posts found")
                : HarpyI18n.t("communities.no_results", "no communities found"));
        title.setTextSize(19 + theme.fontDelta);
        title.setTypeface(Fonts.comfortaaLight(activity));
        title.setTextColor(theme.text);
        title.setGravity(Gravity.CENTER);
        box.addView(title, new LinearLayout.LayoutParams(-2, -2));

        TextView sub = new TextView(activity);
        sub.setText(HarpyI18n.t("communities.try_different_query",
                "try a different keyword"));
        sub.setTextSize(14 + theme.fontDelta);
        sub.setTypeface(Fonts.comfortaaLight(activity));
        sub.setTextColor(theme.subtext);
        sub.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams sp = new LinearLayout.LayoutParams(-2, -2);
        sp.topMargin = dp(10);
        box.addView(sub, sp);

        box.setVisibility(View.GONE);
        return box;
    }

    private void selectRankingMode(BackendServices.CommunityRankingMode mode) {
        if (mode == null || mode == rankingMode) return;
        rankingMode = mode;
        updateRankingPills();
        if (hasSearched && !currentQuery.isEmpty()) {
            submitQuery(currentQuery);
        }
    }

    private void updateRankingPills() {
        if (!isScopedPostSearch()) return;
        for (int i = 0; i < RANKING_MODES.length; i++) {
            TextView pill = rankingPills[i];
            if (pill == null) continue;
            boolean selected = RANKING_MODES[i] == rankingMode;
            GradientDrawable bg = new GradientDrawable();
            bg.setCornerRadius(dp(999));
            if (selected) {
                bg.setColor(theme.accent);
                pill.setTextColor(theme.onPrimary);
            } else {
                bg.setColor(Color.TRANSPARENT);
                bg.setStroke(Math.max(1, dp(1)), theme.divider);
                pill.setTextColor(theme.text);
            }
            pill.setBackground(bg);
            HarpyA11y.tab(pill, pill.getText(), selected);
        }
    }

    private void clearSearch() {
        if (editText == null) return;
        currentQuery = "";
        hasSearched = false;
        nextCursor = "";
        loadingMore = false;
        searchGeneration++;
        setFooterLoading(false);
        suppressTextWatcher = true;
        editText.setText("");
        suppressTextWatcher = false;
        if (communityAdapter != null) {
            communityAdapter.setItems(new ArrayList<CommunityModel>());
        }
        if (postAdapter != null) {
            postAdapter.setItems(new ArrayList<TweetModel>());
        }
        applyViewState(STATE_INITIAL);
        updateClearState();
        updateFieldBackground();
    }

    private void submitQuery(String query) {
        String trimmed = query != null ? query.trim() : "";
        if (trimmed.isEmpty() || destroyed) return;
        currentQuery = trimmed;
        hasSearched = true;
        nextCursor = "";
        loadingMore = false;
        setFooterLoading(false);
        final int gen = ++searchGeneration;
        if (editText != null) editText.clearFocus();
        hideKeyboard();
        applyViewState(STATE_LOADING);

        if (!HarpyBackend.isReady()) {
            applyViewState(STATE_ERROR);
            return;
        }

        if (isScopedPostSearch()) {
            String communityId = scopeCommunity != null ? scopeCommunity.id : "";
            if (communityId == null || communityId.isEmpty()) {
                applyViewState(STATE_ERROR);
                return;
            }
            List<String> hashtags = extractHashtags(currentQuery);
            HarpyBackend.get().communities().searchPosts(
                    communityId, currentQuery, hashtags, rankingMode, null,
                    new BackendTypes.Callback<BackendTypes.PageResult<TweetModel>>() {
                        @Override
                        public void onSuccess(final BackendTypes.PageResult<TweetModel> page) {
                            if (destroyed || !hasSearched || gen != searchGeneration) return;
                            activity.runOnUiThread(new Runnable() {
                                @Override
                                public void run() {
                                    if (destroyed || !hasSearched || gen != searchGeneration) {
                                        return;
                                    }
                                    List<TweetModel> items = page != null ? page.items : null;
                                    nextCursor = page != null && page.bottomCursor != null
                                            ? page.bottomCursor : "";
                                    if (items != null && !items.isEmpty()) {
                                        if (postAdapter != null) postAdapter.setItems(items);
                                        if (listView != null) listView.setSelection(0);
                                        applyViewState(STATE_RESULTS);
                                    } else {
                                        if (postAdapter != null) {
                                            postAdapter.setItems(new ArrayList<TweetModel>());
                                        }
                                        applyViewState(STATE_EMPTY);
                                    }
                                }
                            });
                        }

                        @Override
                        public void onError(final BackendTypes.Error error) {
                            if (destroyed || !hasSearched || gen != searchGeneration) return;
                            activity.runOnUiThread(new Runnable() {
                                @Override
                                public void run() {
                                    if (destroyed || !hasSearched || gen != searchGeneration) {
                                        return;
                                    }
                                    nextCursor = "";
                                    if (postAdapter != null) {
                                        postAdapter.setItems(new ArrayList<TweetModel>());
                                    }
                                    if (errorView != null) {
                                        errorView.setDetail(
                                                ErrorRetryView.formatError("CommunitySearch", error));
                                    }
                                    applyViewState(STATE_ERROR);
                                }
                            });
                        }
                    });
        } else {
            HarpyBackend.get().communities().searchCommunities(
                    currentQuery, null,
                    new BackendTypes.Callback<BackendTypes.PageResult<CommunityModel>>() {
                        @Override
                        public void onSuccess(final BackendTypes.PageResult<CommunityModel> page) {
                            if (destroyed || !hasSearched || gen != searchGeneration) return;
                            activity.runOnUiThread(new Runnable() {
                                @Override
                                public void run() {
                                    if (destroyed || !hasSearched || gen != searchGeneration) {
                                        return;
                                    }
                                    List<CommunityModel> items = page != null ? page.items : null;
                                    nextCursor = page != null && page.bottomCursor != null
                                            ? page.bottomCursor : "";
                                    if (items != null && !items.isEmpty()) {
                                        if (communityAdapter != null) {
                                            communityAdapter.setItems(items);
                                        }
                                        if (listView != null) listView.setSelection(0);
                                        applyViewState(STATE_RESULTS);
                                    } else {
                                        if (communityAdapter != null) {
                                            communityAdapter.setItems(
                                                    new ArrayList<CommunityModel>());
                                        }
                                        applyViewState(STATE_EMPTY);
                                    }
                                }
                            });
                        }

                        @Override
                        public void onError(final BackendTypes.Error error) {
                            if (destroyed || !hasSearched || gen != searchGeneration) return;
                            activity.runOnUiThread(new Runnable() {
                                @Override
                                public void run() {
                                    if (destroyed || !hasSearched || gen != searchGeneration) {
                                        return;
                                    }
                                    nextCursor = "";
                                    if (communityAdapter != null) {
                                        communityAdapter.setItems(
                                                new ArrayList<CommunityModel>());
                                    }
                                    if (errorView != null) {
                                        errorView.setDetail(
                                                ErrorRetryView.formatError("CommunitySearch", error));
                                    }
                                    applyViewState(STATE_ERROR);
                                }
                            });
                        }
                    });
        }
    }

    private void loadMore() {
        if (destroyed || loadingMore || !hasSearched || viewState != STATE_RESULTS
                || currentQuery.isEmpty() || nextCursor == null || nextCursor.isEmpty()
                || !HarpyBackend.isReady()) {
            return;
        }
        loadingMore = true;
        setFooterLoading(true);
        final int gen = searchGeneration;
        final String requestedCursor = nextCursor;

        if (isScopedPostSearch()) {
            String communityId = scopeCommunity != null ? scopeCommunity.id : "";
            if (communityId == null || communityId.isEmpty()) {
                loadingMore = false;
                setFooterLoading(false);
                return;
            }
            List<String> hashtags = extractHashtags(currentQuery);
            HarpyBackend.get().communities().searchPosts(
                    communityId, currentQuery, hashtags, rankingMode, requestedCursor,
                    new BackendTypes.Callback<BackendTypes.PageResult<TweetModel>>() {
                        @Override
                        public void onSuccess(final BackendTypes.PageResult<TweetModel> page) {
                            if (destroyed || !hasSearched || gen != searchGeneration) return;
                            activity.runOnUiThread(new Runnable() {
                                @Override
                                public void run() {
                                    if (destroyed || !hasSearched || gen != searchGeneration) {
                                        return;
                                    }
                                    loadingMore = false;
                                    setFooterLoading(false);
                                    String cursor = page != null && page.bottomCursor != null
                                            ? page.bottomCursor : "";
                                    nextCursor = cursor.equals(requestedCursor) ? "" : cursor;
                                    if (page != null && page.items != null
                                            && !page.items.isEmpty() && postAdapter != null) {
                                        postAdapter.addItems(page.items);
                                    }
                                }
                            });
                        }

                        @Override
                        public void onError(BackendTypes.Error error) {
                            if (destroyed || !hasSearched || gen != searchGeneration) return;
                            activity.runOnUiThread(new Runnable() {
                                @Override
                                public void run() {
                                    if (destroyed || !hasSearched || gen != searchGeneration) {
                                        return;
                                    }
                                    loadingMore = false;
                                    setFooterLoading(false);
                                }
                            });
                        }
                    });
        } else {
            HarpyBackend.get().communities().searchCommunities(
                    currentQuery, requestedCursor,
                    new BackendTypes.Callback<BackendTypes.PageResult<CommunityModel>>() {
                        @Override
                        public void onSuccess(final BackendTypes.PageResult<CommunityModel> page) {
                            if (destroyed || !hasSearched || gen != searchGeneration) return;
                            activity.runOnUiThread(new Runnable() {
                                @Override
                                public void run() {
                                    if (destroyed || !hasSearched || gen != searchGeneration) {
                                        return;
                                    }
                                    loadingMore = false;
                                    setFooterLoading(false);
                                    String cursor = page != null && page.bottomCursor != null
                                            ? page.bottomCursor : "";
                                    nextCursor = cursor.equals(requestedCursor) ? "" : cursor;
                                    if (page != null && page.items != null
                                            && !page.items.isEmpty() && communityAdapter != null) {
                                        communityAdapter.addItems(page.items);
                                    }
                                }
                            });
                        }

                        @Override
                        public void onError(BackendTypes.Error error) {
                            if (destroyed || !hasSearched || gen != searchGeneration) return;
                            activity.runOnUiThread(new Runnable() {
                                @Override
                                public void run() {
                                    if (destroyed || !hasSearched || gen != searchGeneration) {
                                        return;
                                    }
                                    loadingMore = false;
                                    setFooterLoading(false);
                                }
                            });
                        }
                    });
        }
    }

    static List<String> extractHashtags(String query) {
        List<String> result = new ArrayList<>();
        if (query == null || query.isEmpty()) return result;
        Set<String> seen = new HashSet<>();
        String[] tokens = query.split("\\s+");
        for (int i = 0; i < tokens.length; i++) {
            String token = tokens[i];
            if (token.length() < 2 || token.charAt(0) != '#') continue;
            int end = token.length();
            while (end > 1 && !isHashtagChar(token.charAt(end - 1))) {
                end--;
            }
            if (end <= 1) continue;
            String tag = token.substring(1, end);
            String key = tag.toLowerCase(Locale.ROOT);
            if (seen.add(key)) {
                result.add(tag);
            }
        }
        return result;
    }

    private static boolean isHashtagChar(char c) {
        return Character.isLetterOrDigit(c) || c == '_';
    }

    private void applyViewState(int state) {
        viewState = state;
        if (listView != null) {
            listView.setVisibility(state == STATE_RESULTS ? View.VISIBLE : View.GONE);
        }
        if (initialBox != null) {
            initialBox.setVisibility(state == STATE_INITIAL ? View.VISIBLE : View.GONE);
        }
        if (loadingBox != null) {
            loadingBox.setVisibility(state == STATE_LOADING ? View.VISIBLE : View.GONE);
        }
        if (emptyBox != null) {
            emptyBox.setVisibility(state == STATE_EMPTY ? View.VISIBLE : View.GONE);
        }
        if (errorView != null) {
            errorView.setVisibility(state == STATE_ERROR ? View.VISIBLE : View.GONE);
        }
    }

    private void setFooterLoading(boolean loading) {
        if (footerSpinner != null) {
            footerSpinner.setVisibility(loading ? View.VISIBLE : View.GONE);
        }
    }

    private void requestSearchFocus() {
        if (editText == null || destroyed) return;
        cancelPendingFocus();
        pendingFocus = new Runnable() {
            @Override
            public void run() {
                pendingFocus = null;
                if (destroyed || editText == null) return;
                editText.requestFocus();
                InputMethodManager imm = (InputMethodManager) activity.getSystemService(
                        Activity.INPUT_METHOD_SERVICE);
                if (imm != null) {
                    imm.showSoftInput(editText, InputMethodManager.SHOW_IMPLICIT);
                }
            }
        };
        editText.post(pendingFocus);
    }

    private void cancelPendingFocus() {
        if (editText != null && pendingFocus != null) {
            editText.removeCallbacks(pendingFocus);
        }
        pendingFocus = null;
    }

    private void updateClearState() {
        if (clearButton == null || editText == null) return;
        boolean hasText = editText.getText() != null && editText.getText().length() > 0;
        clearButton.setEnabled(hasText);
        clearButton.setAlpha(hasText ? 1f : 0.38f);
    }

    private void updateFieldBackground() {
        if (fieldCard == null || editText == null) return;
        fieldCard.setBackground(editText.hasFocus() ? focusedBg : unfocusedBg);
    }

    private GradientDrawable fieldDrawable(int strokeDp, int color) {
        GradientDrawable bg = new GradientDrawable();
        bg.setShape(GradientDrawable.RECTANGLE);
        bg.setColor(0x00000000);
        bg.setCornerRadius(dp(12));
        bg.setStroke(Math.max(1, dp(strokeDp)), color);
        return bg;
    }

    private void hideKeyboard() {
        if (editText == null) return;
        InputMethodManager imm = (InputMethodManager) activity.getSystemService(
                Activity.INPUT_METHOD_SERVICE);
        if (imm != null && editText.getWindowToken() != null) {
            imm.hideSoftInputFromWindow(editText.getWindowToken(), 0);
        }
    }

    private static String compactCount(long count) {
        if (count < 0) return "0";
        if (count < 1_000L) return String.valueOf(count);
        if (count < 1_000_000L) {
            return String.format(Locale.US, count < 10_000L ? "%.1fK" : "%.0fK",
                    count / 1_000.0);
        }
        return String.format(Locale.US, count < 10_000_000L ? "%.1fM" : "%.0fM",
                count / 1_000_000.0);
    }

    private GradientDrawable communityBannerFallback(CommunityModel model) {
        int seed = model != null && model.id != null ? Math.abs(model.id.hashCode()) : 0;
        int c1;
        int c2;
        int bucket = seed % 3;
        if (bucket == 0) {
            c1 = HarpyTheme.withAlpha(theme.primary, 0xCC);
            c2 = HarpyTheme.withAlpha(theme.secondary, 0x99);
        } else if (bucket == 1) {
            c1 = HarpyTheme.withAlpha(theme.secondary, 0xCC);
            c2 = theme.solidCard2;
        } else {
            c1 = theme.solidCard2;
            c2 = HarpyTheme.withAlpha(theme.primary, 0xAA);
        }
        GradientDrawable gd = new GradientDrawable(
                GradientDrawable.Orientation.TL_BR, new int[]{c1, c2});
        return gd;
    }

    private String formatRoleLabel(String role) {
        if (role == null) return "";
        String trimmed = role.trim();
        if (trimmed.isEmpty() || "NonMember".equalsIgnoreCase(trimmed)) return "";
        if ("Admin".equalsIgnoreCase(trimmed)) {
            return HarpyI18n.t("communities.role_admin", "admin");
        }
        if ("Moderator".equalsIgnoreCase(trimmed)) {
            return HarpyI18n.t("communities.role_moderator", "moderator");
        }
        if ("Member".equalsIgnoreCase(trimmed)) {
            return HarpyI18n.t("communities.role_member", "member");
        }
        return trimmed.toLowerCase(Locale.ROOT);
    }

    // ---- Adapters ----

    private static final class CommunityCardHolder {
        LinearLayout card;
        FrameLayout bannerWrap;
        ImageView bannerImage;
        TextView nameView;
        TextView rolePill;
        TextView membersView;
        TextView descriptionView;
    }

    private final class CommunityAdapter extends BaseAdapter {
        private final List<CommunityModel> items = new ArrayList<>();

        void setItems(List<CommunityModel> next) {
            items.clear();
            if (next != null) items.addAll(next);
            notifyDataSetChanged();
        }

        void addItems(List<CommunityModel> more) {
            if (more == null || more.isEmpty()) return;
            items.addAll(more);
            notifyDataSetChanged();
        }

        @Override
        public int getCount() {
            return items.size();
        }

        @Override
        public CommunityModel getItem(int position) {
            return items.get(position);
        }

        @Override
        public long getItemId(int position) {
            return position;
        }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            FrameLayout wrapper;
            CommunityCardHolder holder;
            if (convertView instanceof FrameLayout
                    && convertView.getTag() instanceof CommunityCardHolder) {
                wrapper = (FrameLayout) convertView;
                holder = (CommunityCardHolder) wrapper.getTag();
            } else {
                wrapper = new FrameLayout(activity);
                wrapper.setPadding(0, 0, 0, dp(12));
                holder = createCommunityCard();
                wrapper.addView(holder.card, new FrameLayout.LayoutParams(-1, -2));
                wrapper.setTag(holder);
            }
            bindCommunityCard(holder, items.get(position));
            return wrapper;
        }
    }

    private CommunityCardHolder createCommunityCard() {
        CommunityCardHolder h = new CommunityCardHolder();
        h.card = new LinearLayout(activity);
        h.card.setOrientation(LinearLayout.VERTICAL);
        h.card.setClickable(true);
        h.card.setFocusable(true);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            final int radius = dp(12);
            h.card.setOutlineProvider(new ViewOutlineProvider() {
                @Override
                public void getOutline(View view, Outline outline) {
                    outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(), radius);
                }
            });
            h.card.setClipToOutline(true);
        }

        h.bannerWrap = new FrameLayout(activity);
        h.bannerImage = new ImageView(activity);
        h.bannerImage.setScaleType(ImageView.ScaleType.CENTER_CROP);
        h.bannerWrap.addView(h.bannerImage, new FrameLayout.LayoutParams(-1, -1));
        h.card.addView(h.bannerWrap, new LinearLayout.LayoutParams(-1, dp(76)));

        LinearLayout content = new LinearLayout(activity);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(14), dp(12), dp(14), dp(12));

        LinearLayout titleRow = new LinearLayout(activity);
        titleRow.setOrientation(LinearLayout.HORIZONTAL);
        titleRow.setGravity(Gravity.CENTER_VERTICAL);

        h.nameView = new TextView(activity);
        h.nameView.setTypeface(Fonts.comfortaa(activity, true));
        h.nameView.setSingleLine(true);
        h.nameView.setEllipsize(TextUtils.TruncateAt.END);
        titleRow.addView(h.nameView, new LinearLayout.LayoutParams(0, -2, 1f));

        h.rolePill = new TextView(activity);
        h.rolePill.setTextSize(11);
        h.rolePill.setTypeface(Fonts.comfortaa(activity, false));
        h.rolePill.setPadding(dp(8), dp(2), dp(8), dp(2));
        LinearLayout.LayoutParams rp = new LinearLayout.LayoutParams(-2, -2);
        rp.leftMargin = dp(8);
        titleRow.addView(h.rolePill, rp);

        content.addView(titleRow, new LinearLayout.LayoutParams(-1, -2));

        h.membersView = new TextView(activity);
        h.membersView.setTypeface(Fonts.openSans(activity, false));
        h.membersView.setSingleLine(true);
        h.membersView.setEllipsize(TextUtils.TruncateAt.END);
        LinearLayout.LayoutParams mp = new LinearLayout.LayoutParams(-1, -2);
        mp.topMargin = dp(4);
        content.addView(h.membersView, mp);

        h.descriptionView = new TextView(activity);
        h.descriptionView.setTypeface(Fonts.openSans(activity, false));
        h.descriptionView.setMaxLines(2);
        h.descriptionView.setEllipsize(TextUtils.TruncateAt.END);
        h.descriptionView.setLineSpacing(0f, 1.18f);
        LinearLayout.LayoutParams dpParams = new LinearLayout.LayoutParams(-1, -2);
        dpParams.topMargin = dp(6);
        content.addView(h.descriptionView, dpParams);

        h.card.addView(content, new LinearLayout.LayoutParams(-1, -2));
        return h;
    }

    private void bindCommunityCard(CommunityCardHolder h, final CommunityModel model) {
        h.card.setBackground(HarpyButtons.cardRipple(activity, theme));
        h.bannerWrap.setBackground(communityBannerFallback(model));
        if (model != null && model.bannerUrl != null && !model.bannerUrl.isEmpty()) {
            ImageLoader.load(model.bannerUrl, h.bannerImage, theme);
        } else {
            h.bannerImage.setTag(null);
            h.bannerImage.setImageDrawable(null);
        }

        String name = model != null && model.name != null ? model.name : "";
        h.nameView.setText(name);
        h.nameView.setTextSize(16 + theme.fontDelta);
        h.nameView.setTextColor(theme.text);

        String roleLabel = model != null ? formatRoleLabel(model.role) : "";
        if (!roleLabel.isEmpty()) {
            boolean privileged = model.isModeratorOrAdmin();
            GradientDrawable pillBg = new GradientDrawable();
            pillBg.setCornerRadius(dp(999));
            pillBg.setColor(privileged
                    ? HarpyTheme.withAlpha(theme.accent, 0x33)
                    : HarpyTheme.withAlpha(theme.divider, 0x66));
            h.rolePill.setBackground(pillBg);
            h.rolePill.setTextColor(privileged ? theme.accent : theme.subtext);
            h.rolePill.setText(roleLabel);
            h.rolePill.setVisibility(View.VISIBLE);
        } else {
            h.rolePill.setVisibility(View.GONE);
        }

        long count = model != null ? model.memberCount : 0L;
        h.membersView.setText(HarpyI18n.tf("communities.members_count",
                "%s members", compactCount(count)));
        h.membersView.setTextSize(12 + theme.fontDelta);
        h.membersView.setTextColor(theme.subtext);

        String desc = model != null && model.description != null
                ? model.description.trim() : "";
        if (!desc.isEmpty()) {
            h.descriptionView.setText(desc);
            h.descriptionView.setTextSize(13 + theme.fontDelta);
            h.descriptionView.setTextColor(HarpyTheme.withAlpha(theme.text, 0xCC));
            h.descriptionView.setVisibility(View.VISIBLE);
        } else {
            h.descriptionView.setVisibility(View.GONE);
        }

        h.card.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (model != null) {
                    hideKeyboard();
                    host.openCommunity(model);
                }
            }
        });
    }

    private final class PostAdapter extends BaseAdapter {
        private final List<TweetModel> items = new ArrayList<>();

        void setItems(List<TweetModel> next) {
            items.clear();
            if (next != null) items.addAll(next);
            notifyDataSetChanged();
        }

        void addItems(List<TweetModel> more) {
            if (more == null || more.isEmpty()) return;
            items.addAll(more);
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
            TweetCardView card;
            if (convertView instanceof FrameLayout
                    && ((FrameLayout) convertView).getChildCount() == 1
                    && ((FrameLayout) convertView).getChildAt(0) instanceof TweetCardView) {
                wrapper = (FrameLayout) convertView;
                card = (TweetCardView) wrapper.getChildAt(0);
            } else {
                wrapper = new FrameLayout(activity);
                wrapper.setPadding(0, 0, 0, dp(16));
                card = new TweetCardView(activity, theme, CommunitySearchPage.this);
                wrapper.addView(card, new FrameLayout.LayoutParams(-1, -2));
            }
            card.setTheme(theme);
            card.bind(items.get(position));
            return wrapper;
        }
    }

    // ---- TweetCardView.Listener ----

    @Override
    public void onOpenTweet(TweetModel model) {
        if (model != null) host.openTweetDetail(model);
    }

    @Override
    public void onOpenAuthor(TweetModel model) {
        if (model != null && model.authorHandle != null && !model.authorHandle.isEmpty()
                && activity instanceof HarpyActivity) {
            ((HarpyActivity) activity).openMiniProfile(
                    model.authorHandle, model.authorName, model.avatarUrl, model.authorId);
            return;
        }
        if (model != null) host.openAuthor(model);
    }

    @Override
    public void onMediaClick(TweetModel model, int index) {
        if (model != null) host.openMedia(model, index);
    }

    @Override
    public void onMediaLongClick(TweetModel model, int index) {
        if (model != null) host.openMediaActions(model, index);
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
                if (!destroyed && postAdapter != null) {
                    postAdapter.notifyDataSetChanged();
                }
            }
        });
        if (postAdapter != null) postAdapter.notifyDataSetChanged();
    }

    @Override
    public void onReply(TweetModel model) {
        if (model != null) host.openReply(model);
    }

    @Override
    public void onMore(TweetModel model) {
        if (model != null) host.openTweetActions(model);
    }

    @Override
    public void onRetweetMenu(TweetModel model, View anchor) {
        if (model != null) host.openRetweetPopup(model, anchor);
    }

    @Override
    public void onTranslate(final TweetModel model) {
        if (model == null) return;
        if (!model.translatedText.isEmpty()) {
            model.translatedText = "";
            model.translatedFromLang = "";
            if (postAdapter != null) postAdapter.notifyDataSetChanged();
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
                                    if (postAdapter != null) postAdapter.notifyDataSetChanged();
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
                    public void onError(BackendTypes.Error error) {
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

    // ---- HarpyPage ----

    void setTheme(HarpyTheme newTheme) {
        if (newTheme == null) return;
        theme = newTheme;
        if (rootView == null) return;

        String typed = editText != null && editText.getText() != null
                ? editText.getText().toString() : currentQuery;
        int selection = editText != null ? Math.max(0, editText.getSelectionEnd()) : typed.length();
        int savedState = viewState;
        List<CommunityModel> communitySnapshot = communityAdapter != null
                ? new ArrayList<CommunityModel>(communityAdapter.items) : null;
        List<TweetModel> postSnapshot = postAdapter != null
                ? new ArrayList<TweetModel>(postAdapter.items) : null;

        buildContent();

        if (editText != null) {
            suppressTextWatcher = true;
            editText.setText(typed);
            editText.setSelection(Math.min(selection, typed.length()));
            suppressTextWatcher = false;
        }
        updateClearState();
        updateFieldBackground();
        updateRankingPills();

        if (communityAdapter != null && communitySnapshot != null) {
            communityAdapter.setItems(communitySnapshot);
        }
        if (postAdapter != null && postSnapshot != null) {
            postAdapter.setItems(postSnapshot);
        }
        applyViewState(savedState);
    }

    @Override
    public void onThemeChanged(HarpyTheme newTheme) {
        setTheme(newTheme);
    }

    @Override
    public boolean onBackPressed() {
        hideKeyboard();
        host.onCommunitySearchBack();
        return true;
    }

    @Override
    public void onDestroy() {
        destroyed = true;
        searchGeneration++;
        cancelPendingFocus();
    }

    private int dp(float value) {
        return HarpySpacing.dp(activity, value);
    }
}
