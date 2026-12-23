package app.ra1nify.f4t.extension.twitter;

import android.app.Activity;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.InputType;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.BaseAdapter;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import app.ra1nify.f4t.extension.twitter.backend.HarpyBackend;
import app.ra1nify.f4t.extension.twitter.backend.BackendTypes;
import app.ra1nify.f4t.extension.twitter.backend.BackendServices;

/**
 * Self-drawn TweetSearchPage (Harpy vol 17):
 * SearchAppBar (back + ClearableTextField autofocus=false + filter button),
 * initial "advanced query" CTA, SEARCH_TOP/SEARCH_LATEST/SEARCH_MEDIA consumption,
 * and TweetCardView results list.
 */
final class TweetSearchPage implements HarpyPage, TweetCardView.Listener {

    interface Host {
        void onTweetSearchBack();

        void onOpenTweetSearchFilter(TweetSearchFilterPage.FilterState current);

        void openTweetDetail(TweetModel model);

        void openAuthor(TweetModel model);

        void openReply(TweetModel model);

        void openQuote(TweetModel model);

        void openRetweeters(TweetModel model);
    }

    private static final int TAB_TOP = 0;
    private static final int TAB_LATEST = 1;
    private static final int TAB_PEOPLE = 2;
    private static final int TAB_MEDIA = 3;
    private static final int TAB_LISTS = 4;
    private static final int TAB_COUNT = 5;

    private final Activity activity;
    private final Host host;
    private final int topInsetPx;
    private HarpyTheme theme;
    private String currentQuery;
    private String currentSuffix = "";
    private boolean filterActive;
    private TweetSearchFilterPage.FilterState activeFilterState;
    private boolean hasSearched;
    private int searchGeneration;
    private String nextCursor = "";
    private String activeProduct = "Top";
    private int activeTab = TAB_TOP;
    private boolean loadingMore;
    private int listsGeneration;
    private boolean listsLoaded;
    private final List<ListModel> cachedLists = new ArrayList<>();

    private LinearLayout rootView;
    private FrameLayout fieldCard;
    private EditText editText;
    private View clearButton;
    private ImageView filterIconView;
    private GradientDrawable unfocusedBg;
    private GradientDrawable focusedBg;
    private HorizontalScrollView pillsScroll;
    private LinearLayout pillsRow;
    private HorizontalScrollView tabsScroll;
    private LinearLayout tabsRow;
    private final TextView[] tabLabels = new TextView[TAB_COUNT];
    private final View[] tabIndicators = new View[TAB_COUNT];
    private ListView listView;
    private ListView listsView;
    private ListResultAdapter listsAdapter;
    private LinearLayout initialBox;
    private LinearLayout recentWrap;
    private LinearLayout loadingBox;
    private LinearLayout emptyBox;
    private ErrorRetryView errorView;
    private TweetAdapter adapter;
    private LinearLayout suggestionPanel;
    private ScrollView suggestionScroll;
    private LinearLayout suggestionRows;
    private final List<BackendTypes.SearchSuggestion> suggestions = new ArrayList<>();
    private final Handler suggestionHandler = new Handler(Looper.getMainLooper());
    private int suggestionGeneration;
    private Runnable pendingTypeahead;

    private volatile boolean destroyed;

    TweetSearchPage(Activity activity, Host host, HarpyTheme theme, int topInsetPx,
                    String initialQuery, String initialSuffix, boolean filterActive) {
        this(activity, host, theme, topInsetPx, initialQuery, initialSuffix, filterActive, null);
    }

    TweetSearchPage(Activity activity, Host host, HarpyTheme theme, int topInsetPx,
                    String initialQuery, String initialSuffix, boolean filterActive,
                    TweetSearchFilterPage.FilterState initialState) {
        this.activity = activity;
        this.host = host;
        this.theme = theme;
        this.topInsetPx = topInsetPx;
        this.currentQuery = initialQuery != null ? initialQuery.trim() : "";
        this.currentSuffix = initialSuffix != null ? initialSuffix : "";
        this.activeFilterState = initialState != null ? stateOrNull(initialState.copy()) : null;
        this.filterActive = filterActive
                || (this.activeFilterState != null && !this.activeFilterState.isEmpty());
        syncTabFromSuffix(this.currentSuffix);
    }

    private static TweetSearchFilterPage.FilterState stateOrNull(
            TweetSearchFilterPage.FilterState state) {
        return (state != null && !state.isEmpty()) ? state : null;
    }

    private void syncTabFromSuffix(String suffix) {
        if ("&f=live".equals(suffix)) {
            activeTab = TAB_LATEST;
            activeProduct = "Latest";
        } else if ("&f=image".equals(suffix) || "&f=video".equals(suffix)) {
            activeTab = TAB_MEDIA;
            activeProduct = "Media";
        } else {
            activeTab = TAB_TOP;
            activeProduct = "Top";
        }
    }

    void applyFilterQuery(String query, String suffix, TweetSearchFilterPage.FilterState state) {
        this.currentQuery = query != null ? query.trim() : "";
        this.currentSuffix = suffix != null ? suffix : "";
        this.activeFilterState = state != null ? stateOrNull(state.copy()) : null;
        this.filterActive = !this.currentQuery.isEmpty()
                || (this.activeFilterState != null && !this.activeFilterState.isEmpty());
        if (activeTab != TAB_LISTS) {
            syncTabFromSuffix(this.currentSuffix);
        }
        if (editText != null) {
            editText.setText(this.currentQuery);
            editText.setSelection(this.currentQuery.length());
        }
        updateFilterIcon();
        updateClearState();
        refreshFilterPills();
        updateTabStyles();
        if (activeTab == TAB_LISTS) {
            loadListsTab(this.currentQuery);
        } else if (!this.currentQuery.isEmpty()) {
            submitQuery(this.currentQuery, this.currentSuffix);
        } else {
            showStateInitial();
        }
    }

    @Override
    public View onCreateView() {
        if (rootView != null) return rootView;
        rootView = new LinearLayout(activity);
        rootView.setOrientation(LinearLayout.VERTICAL);
        buildContent();

        if (!currentQuery.isEmpty()) {
            submitQuery(currentQuery, currentSuffix);
        } else {
            showStateInitial();
        }
        return rootView;
    }

    private void buildContent() {
        rootView.removeAllViews();
        cancelTypeahead();

        View topSpacer = new View(activity);
        rootView.addView(topSpacer, new LinearLayout.LayoutParams(-1, topInsetPx));
        rootView.addView(buildSearchBar(), new LinearLayout.LayoutParams(-1, dp(56)));

        pillsScroll = buildFilterPillsBar();
        rootView.addView(pillsScroll, new LinearLayout.LayoutParams(-1, -2));

        tabsScroll = buildTabsBar();
        rootView.addView(tabsScroll, new LinearLayout.LayoutParams(-1, dp(42)));

        suggestionPanel = buildSuggestionPanel();
        LinearLayout.LayoutParams suggestionParams =
                new LinearLayout.LayoutParams(-1, -2);
        suggestionParams.leftMargin = dp(12);
        suggestionParams.rightMargin = dp(12);
        suggestionParams.bottomMargin = dp(4);
        rootView.addView(suggestionPanel, suggestionParams);

        FrameLayout body = new FrameLayout(activity);

        listView = new ListView(activity);
        listView.setDivider(null);
        listView.setDividerHeight(0);
        listView.setCacheColorHint(Color.TRANSPARENT);
        listView.setSelector(android.R.color.transparent);
        listView.setClipToPadding(false);
        listView.setPadding(dp(16), dp(16), dp(16), dp(24));
        adapter = new TweetAdapter();
        listView.setAdapter(adapter);
        listView.setOnScrollListener(new android.widget.AbsListView.OnScrollListener() {
            @Override
            public void onScrollStateChanged(android.widget.AbsListView view, int scrollState) {
            }

            @Override
            public void onScroll(android.widget.AbsListView view, int firstVisible,
                                 int visibleCount, int totalCount) {
                if (totalCount > 0 && firstVisible + visibleCount >= totalCount - 3) {
                    loadMore();
                }
            }
        });
        body.addView(listView, new FrameLayout.LayoutParams(-1, -1));

        listsView = new ListView(activity);
        listsView.setDivider(null);
        listsView.setDividerHeight(0);
        listsView.setCacheColorHint(Color.TRANSPARENT);
        listsView.setSelector(android.R.color.transparent);
        listsView.setClipToPadding(false);
        listsView.setPadding(dp(16), dp(12), dp(16), dp(24));
        listsAdapter = new ListResultAdapter();
        listsView.setAdapter(listsAdapter);
        listsView.setVisibility(View.GONE);
        body.addView(listsView, new FrameLayout.LayoutParams(-1, -1));

        initialBox = new LinearLayout(activity);
        initialBox.setOrientation(LinearLayout.VERTICAL);
        initialBox.setGravity(Gravity.CENTER);
        recentWrap = new LinearLayout(activity);
        recentWrap.setOrientation(LinearLayout.VERTICAL);
        recentWrap.setPadding(dp(16), 0, dp(16), 0);
        LinearLayout.LayoutParams recentParams = new LinearLayout.LayoutParams(-1, -2);
        recentParams.bottomMargin = dp(16);
        initialBox.addView(recentWrap, recentParams);
        LinearLayout advBtn = new LinearLayout(activity);
        advBtn.setOrientation(LinearLayout.HORIZONTAL);
        advBtn.setGravity(Gravity.CENTER);
        advBtn.setPadding(dp(20), dp(12), dp(20), dp(12));
        GradientDrawable advBg = new GradientDrawable();
        advBg.setColor(Color.TRANSPARENT);
        advBtn.setBackground(advBg);
        advBtn.addView(HarpyIcons.create(activity, HarpyIcons.Icon.FILTER, dp(18), theme.primary),
                new LinearLayout.LayoutParams(dp(18), dp(18)));
        TextView advText = new TextView(activity);
        advText.setText(HarpyI18n.t("tweet_search.advanced_query", "advanced query"));
        advText.setTextSize(16 + theme.fontDelta);
        advText.setTypeface(Fonts.comfortaaLight(activity));
        advText.setTextColor(theme.primary);
        LinearLayout.LayoutParams atp = new LinearLayout.LayoutParams(-2, -2);
        atp.leftMargin = dp(8);
        advBtn.addView(advText, atp);
        advBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                hideKeyboard();
                host.onOpenTweetSearchFilter(activeFilterState);
            }
        });
        initialBox.addView(advBtn, new LinearLayout.LayoutParams(-2, -2));
        initialBox.setVisibility(View.GONE);
        body.addView(initialBox, new FrameLayout.LayoutParams(-1, -1));

        loadingBox = new LinearLayout(activity);
        loadingBox.setOrientation(LinearLayout.VERTICAL);
        loadingBox.setPadding(dp(16), dp(12), dp(16), dp(24));
        for (int i = 0; i < 6; i++) {
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
            if (i > 0) lp.topMargin = dp(12);
            loadingBox.addView(Shimmer.tweetPlaceholder(activity, theme), lp);
        }
        loadingBox.setVisibility(View.GONE);
        body.addView(loadingBox, new FrameLayout.LayoutParams(-1, -1));

        emptyBox = new LinearLayout(activity);
        emptyBox.setOrientation(LinearLayout.VERTICAL);
        emptyBox.setGravity(Gravity.CENTER);
        emptyBox.setPadding(dp(24), dp(24), dp(24), dp(24));
        TextView emptyPrimary = new TextView(activity);
        emptyPrimary.setText(HarpyI18n.t("tweet_search.no_tweets", "no tweets found"));
        emptyPrimary.setTextSize(20 + theme.fontDelta);
        emptyPrimary.setTypeface(Fonts.comfortaaLight(activity));
        emptyPrimary.setTextColor(theme.text);
        emptyPrimary.setGravity(Gravity.CENTER);
        emptyBox.addView(emptyPrimary);
        TextView emptySub = new TextView(activity);
        emptySub.setText(HarpyI18n.t("tweet_search.last_7_days",
                "only tweets of the last 7 days can be retrieved"));
        emptySub.setTextSize(14 + theme.fontDelta);
        emptySub.setTypeface(Fonts.comfortaaLight(activity));
        emptySub.setTextColor(theme.subtext);
        emptySub.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams esp = new LinearLayout.LayoutParams(-2, -2);
        esp.topMargin = dp(12);
        emptyBox.addView(emptySub, esp);

        TextView openBtn = new TextView(activity);
        openBtn.setText(HarpyI18n.t("common.open_in_x", "open in X"));
        openBtn.setTextSize(14);
        openBtn.setTypeface(Fonts.comfortaa(activity, false));
        openBtn.setTextColor(theme.onPrimary);
        openBtn.setGravity(Gravity.CENTER);
        openBtn.setPadding(dp(18), dp(10), dp(18), dp(10));
        GradientDrawable openBg = new GradientDrawable();
        openBg.setColor(theme.accent);
        openBg.setCornerRadius(dp(16));
        openBtn.setBackground(openBg);
        openBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                NavIntents.openUrl(activity,
                        "https://twitter.com/search?q=" + Uri.encode(currentQuery)
                                + currentSuffix);
            }
        });
        LinearLayout.LayoutParams obp = new LinearLayout.LayoutParams(-2, -2);
        obp.topMargin = dp(16);
        emptyBox.addView(openBtn, obp);

        emptyBox.setVisibility(View.GONE);
        body.addView(emptyBox, new FrameLayout.LayoutParams(-1, -1));

        errorView = new ErrorRetryView(activity, theme, null, new Runnable() {
            @Override
            public void run() {
                if (activeTab == TAB_LISTS) {
                    loadListsTab(currentQuery);
                } else if (!currentQuery.isEmpty()) {
                    submitQuery(currentQuery, currentSuffix);
                }
            }
        });
        errorView.setVisibility(View.GONE);
        body.addView(errorView, new FrameLayout.LayoutParams(-1, -1));

        rootView.addView(body, new LinearLayout.LayoutParams(-1, 0, 1f));
        updateClearState();
        updateFieldBackground();
        updateFilterIcon();
        refreshFilterPills();
        updateTabStyles();
    }

    private View buildSearchBar() {
        LinearLayout bar = new LinearLayout(activity);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        bar.setPadding(dp(8), dp(4), dp(8), dp(4));

        ImageView back = HarpyIcons.create(activity,
                HarpyIcons.Icon.BACK_CHEVRON, dp(20), theme.text);
        back.setPadding(dp(10), dp(10), dp(10), dp(10));
        back.setLayoutParams(new LinearLayout.LayoutParams(dp(40), dp(40)));
        back.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                hideKeyboard();
                host.onTweetSearchBack();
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
        // Spec: no hint, autofocus=false on TweetSearchPage.
        editText.setSingleLine(true);
        editText.setInputType(InputType.TYPE_CLASS_TEXT);
        editText.setImeOptions(EditorInfo.IME_ACTION_SEARCH);
        editText.setTextSize(16);
        editText.setTypeface(Fonts.openSans(activity, false));
        editText.setTextColor(theme.text);
        editText.setGravity(Gravity.CENTER_VERTICAL);
        editText.setPadding(dp(12), 0, dp(8), 0);
        if (!currentQuery.isEmpty()) {
            editText.setText(currentQuery);
            editText.setSelection(currentQuery.length());
        }
        row.addView(editText, new LinearLayout.LayoutParams(0, -1, 1f));

        FrameLayout clearWrap = new FrameLayout(activity);
        ImageView clearIcon = HarpyIcons.create(
                activity, HarpyIcons.Icon.CLOSE, dp(16), theme.text);
        clearWrap.addView(clearIcon,
                new FrameLayout.LayoutParams(dp(16), dp(16), Gravity.CENTER));
        clearButton = clearWrap;
        clearWrap.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (editText == null) return;
                currentQuery = "";
                currentSuffix = "";
                filterActive = false;
                activeFilterState = null;
                hasSearched = false;
                searchGeneration++;
                cancelTypeahead();
                editText.setText("");
                editText.clearFocus();
                hideKeyboard();
                if (adapter != null) adapter.setModels(new ArrayList<TweetModel>());
                if (activeTab == TAB_LISTS) {
                    loadListsTab("");
                } else {
                    showStateInitial();
                }
                refreshFilterPills();
                updateClearState();
                updateFieldBackground();
                updateFilterIcon();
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
                updateClearState();
                String query = s != null ? s.toString().trim() : "";
                scheduleTypeahead(query);
            }
        });
        editText.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView v, int actionId, KeyEvent event) {
                if (actionId == EditorInfo.IME_ACTION_SEARCH
                        || actionId == EditorInfo.IME_ACTION_DONE
                        || (event != null && event.getKeyCode() == KeyEvent.KEYCODE_ENTER
                        && event.getAction() == KeyEvent.ACTION_DOWN)) {
                    String q = editText.getText().toString().trim();
                    if (activeTab == TAB_LISTS) {
                        loadListsTab(q);
                    } else if (!q.isEmpty()) {
                        submitQuery(q, currentSuffix);
                    }
                    return true;
                }
                return false;
            }
        });

        LinearLayout.LayoutParams fieldParams = new LinearLayout.LayoutParams(0, dp(44), 1f);
        fieldParams.leftMargin = dp(4);
        fieldParams.rightMargin = dp(4);
        bar.addView(fieldCard, fieldParams);

        filterIconView = HarpyIcons.create(activity,
                filterActive ? HarpyIcons.Icon.FILTER_FILLED : HarpyIcons.Icon.FILTER,
                dp(20), filterActive ? theme.accent : theme.text);
        filterIconView.setPadding(dp(10), dp(10), dp(10), dp(10));
        filterIconView.setLayoutParams(new LinearLayout.LayoutParams(dp(40), dp(40)));
        filterIconView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                hideKeyboard();
                host.onOpenTweetSearchFilter(activeFilterState);
            }
        });
        bar.addView(filterIconView);
        return bar;
    }

    private void refreshRecent() {
        if (recentWrap == null) return;
        recentWrap.removeAllViews();
        View section = SearchHistory.buildRecentSection(activity, theme,
                SearchHistory.KIND_TWEETS, new SearchHistory.Listener() {
                    @Override
                    public void onQuerySelected(String query) {
                        if (editText != null) {
                            editText.setText(query);
                            editText.setSelection(query.length());
                        }
                        submitQuery(query, currentSuffix);
                    }
                });
        recentWrap.addView(section, new LinearLayout.LayoutParams(-1, -2));
        recentWrap.setVisibility(section.getVisibility());
    }

    private void submitQuery(String query, String suffix) {
        cancelTypeahead();
        SearchHistory.add(activity, SearchHistory.KIND_TWEETS, query);
        currentQuery = query;
        currentSuffix = suffix != null ? suffix : "";
        hasSearched = true;
        nextCursor = "";
        loadingMore = false;
        final int gen = ++searchGeneration;
        if (editText != null) editText.clearFocus();
        hideKeyboard();
        showStateLoading();
        if (HarpyBackend.isReady()) {
            String product = productForActiveTab();
            activeProduct = product;
            HarpyBackend.get().search().searchTweets(query, ("Top".equalsIgnoreCase(product) ? BackendServices.SearchProduct.TOP : "Media".equalsIgnoreCase(product) ? BackendServices.SearchProduct.MEDIA : "People".equalsIgnoreCase(product) ? BackendServices.SearchProduct.PEOPLE : BackendServices.SearchProduct.LATEST), null, new BackendTypes.Callback<BackendTypes.PageResult<TweetModel>>() {
                    @Override
                    public void onSuccess(final BackendTypes.PageResult<TweetModel> page) {
                            if (destroyed || !hasSearched || gen != searchGeneration) return;
                            activity.runOnUiThread(new Runnable() {
                                @Override
                                public void run() {
                                    if (destroyed || !hasSearched || gen != searchGeneration) return;
                                    List<TweetModel> models = true ? page.items : null;
                                    nextCursor = true && !false ? page.bottomCursor : "";
                                    if (models != null && !models.isEmpty()) {
                                        if (adapter != null) adapter.setModels(models);
                                        showStateResults();
                                    } else {
                                        if (adapter != null) {
                                            adapter.setModels(new ArrayList<TweetModel>());
                                        }
                                        if (false || false) {
                                            showStateError();
                                        } else {
                                            showStateEmpty();
                                        }
                                    }
                                }
                            });
                        
                    }

                    @Override
                    public void onError(BackendTypes.Error err) {
                            if (destroyed || !hasSearched || gen != searchGeneration) return;
                            activity.runOnUiThread(new Runnable() {
                                @Override
                                public void run() {
                                    if (destroyed || !hasSearched || gen != searchGeneration) return;
                                    List<TweetModel> models = false ? java.util.Collections.<TweetModel>emptyList() : null;
                                    nextCursor = false && !true ? "" : "";
                                    if (models != null && !models.isEmpty()) {
                                        if (adapter != null) adapter.setModels(models);
                                        showStateResults();
                                    } else {
                                        if (adapter != null) {
                                            adapter.setModels(new ArrayList<TweetModel>());
                                        }
                                        if (true || true) {
                                            showStateError();
                                        } else {
                                            showStateEmpty();
                                        }
                                    }
                                }
                            });
                        
                    }
                });
            return;
        }
        showStateError();
    }

    private void loadMore() {
        if (loadingMore || nextCursor == null || nextCursor.isEmpty()
                || !hasSearched || currentQuery.isEmpty() || !HarpyBackend.isReady()) {
            return;
        }
        loadingMore = true;
        final int gen = searchGeneration;
        HarpyBackend.get().search().searchTweets(currentQuery, ("Top".equalsIgnoreCase(activeProduct) ? BackendServices.SearchProduct.TOP : "Media".equalsIgnoreCase(activeProduct) ? BackendServices.SearchProduct.MEDIA : "People".equalsIgnoreCase(activeProduct) ? BackendServices.SearchProduct.PEOPLE : BackendServices.SearchProduct.LATEST), nextCursor, new BackendTypes.Callback<BackendTypes.PageResult<TweetModel>>() {
                    @Override
                    public void onSuccess(final BackendTypes.PageResult<TweetModel> page) {
                        if (destroyed || !hasSearched || gen != searchGeneration) return;
                        activity.runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                loadingMore = false;
                                if (destroyed || !hasSearched || gen != searchGeneration) return;
                                if (false || false) return;
                                nextCursor = page.bottomCursor;
                                if (page.items != null && !page.items.isEmpty()
                                        && adapter != null) {
                                    adapter.addModels(page.items);
                                }
                            }
                        });
                    
                    }

                    @Override
                    public void onError(BackendTypes.Error err) {
                        if (destroyed || !hasSearched || gen != searchGeneration) return;
                        activity.runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                loadingMore = false;
                                if (destroyed || !hasSearched || gen != searchGeneration) return;
                                if (true || true) return;
                                nextCursor = "";
                                if (java.util.Collections.<TweetModel>emptyList() != null && !java.util.Collections.<TweetModel>emptyList().isEmpty()
                                        && adapter != null) {
                                    adapter.addModels(java.util.Collections.<TweetModel>emptyList());
                                }
                            }
                        });
                    
                    }
                });
    }

    private String productForActiveTab() {
        if (activeTab == TAB_LATEST) return "Latest";
        if (activeTab == TAB_PEOPLE) return "People";
        if (activeTab == TAB_MEDIA) return "Media";
        return "Top";
    }

    // ---- Smart search filter pills ----

    private HorizontalScrollView buildFilterPillsBar() {
        HorizontalScrollView scroll = new HorizontalScrollView(activity);
        scroll.setHorizontalScrollBarEnabled(false);
        scroll.setFillViewport(false);
        pillsRow = new LinearLayout(activity);
        pillsRow.setOrientation(LinearLayout.HORIZONTAL);
        pillsRow.setGravity(Gravity.CENTER_VERTICAL);
        pillsRow.setPadding(dp(12), dp(2), dp(12), dp(6));
        scroll.addView(pillsRow, new HorizontalScrollView.LayoutParams(-2, -2));
        scroll.setVisibility(View.GONE);
        return scroll;
    }

    private void refreshFilterPills() {
        if (pillsScroll == null || pillsRow == null) return;
        pillsRow.removeAllViews();
        final TweetSearchFilterPage.FilterState state = activeFilterState;
        if (state == null || state.isEmpty()) {
            pillsScroll.setVisibility(View.GONE);
            return;
        }
        int added = 0;

        if (!isBlank(state.tweetAuthor)) {
            added += addFilterPill("from:" + state.tweetAuthor.trim(), new Runnable() {
                @Override
                public void run() {
                    state.tweetAuthor = "";
                    applyPillChange(state);
                }
            });
        }
        if (!isBlank(state.replyingTo)) {
            added += addFilterPill("to:" + state.replyingTo.trim(), new Runnable() {
                @Override
                public void run() {
                    state.replyingTo = "";
                    applyPillChange(state);
                }
            });
        }
        if (state.resultType == 1) {
            added += addFilterPill(HarpyI18n.t("filter.pill_popular", "popular"), new Runnable() {
                @Override
                public void run() {
                    state.resultType = 0;
                    applyPillChange(state);
                }
            });
        } else if (state.resultType == 2) {
            added += addFilterPill(HarpyI18n.t("filter.pill_recent", "recent"), new Runnable() {
                @Override
                public void run() {
                    state.resultType = 0;
                    applyPillChange(state);
                }
            });
        }
        if (!isBlank(state.datePreset)) {
            String dateLabel = "date:" + formatDatePresetLabel(state.datePreset.trim());
            added += addFilterPill(dateLabel, new Runnable() {
                @Override
                public void run() {
                    state.datePreset = "";
                    applyPillChange(state);
                }
            });
        }
        if (!isBlank(state.language)) {
            added += addFilterPill("lang:" + state.language.trim(), new Runnable() {
                @Override
                public void run() {
                    state.language = "";
                    applyPillChange(state);
                }
            });
        }
        if (state.minLikes > 0) {
            added += addFilterPill("min_faves:" + state.minLikes, new Runnable() {
                @Override
                public void run() {
                    state.minLikes = 0;
                    applyPillChange(state);
                }
            });
        }
        if (state.minRetweets > 0) {
            added += addFilterPill("min_retweets:" + state.minRetweets, new Runnable() {
                @Override
                public void run() {
                    state.minRetweets = 0;
                    applyPillChange(state);
                }
            });
        }
        if (state.minReplies > 0) {
            added += addFilterPill("min_replies:" + state.minReplies, new Runnable() {
                @Override
                public void run() {
                    state.minReplies = 0;
                    applyPillChange(state);
                }
            });
        }
        if (state.verifiedOnly) {
            added += addFilterPill(HarpyI18n.t("filter.pill_verified", "verified"), new Runnable() {
                @Override
                public void run() {
                    state.verifiedOnly = false;
                    applyPillChange(state);
                }
            });
        }
        if (state.followingOnly) {
            added += addFilterPill(HarpyI18n.t("filter.pill_following", "following"), new Runnable() {
                @Override
                public void run() {
                    state.followingOnly = false;
                    applyPillChange(state);
                }
            });
        }
        if (state.hideBlockedMuted) {
            added += addFilterPill(HarpyI18n.t("filter.pill_hide_blocked_muted", "hide blocked/muted"),
                    new Runnable() {
                        @Override
                        public void run() {
                            state.hideBlockedMuted = false;
                            applyPillChange(state);
                        }
                    });
        }
        added += addListPills(state.includesPhrases, "", "", state);
        added += addListPills(state.includesHashtags, "#", "", state);
        added += addListPills(state.includesMentions, "@", "", state);
        added += addListPills(state.includesUrls, "url:", "", state);
        added += addListPills(state.excludesPhrases, "-", "", state);
        added += addListPills(state.excludesHashtags, "-#", "", state);
        added += addListPills(state.excludesMentions, "-@", "", state);
        if (state.includesRetweets) {
            added += addFilterPill(HarpyI18n.t("filter.retweets", "retweets"), new Runnable() {
                @Override
                public void run() {
                    state.includesRetweets = false;
                    applyPillChange(state);
                }
            });
        }
        if (state.includesImages) {
            added += addFilterPill(HarpyI18n.t("filter.images_short", "images"), new Runnable() {
                @Override
                public void run() {
                    state.includesImages = false;
                    applyPillChange(state);
                }
            });
        }
        if (state.includesVideo) {
            added += addFilterPill(HarpyI18n.t("filter.video", "video"), new Runnable() {
                @Override
                public void run() {
                    state.includesVideo = false;
                    applyPillChange(state);
                }
            });
        }
        if (state.excludesRetweets) {
            added += addFilterPill("-" + HarpyI18n.t("filter.retweets", "retweets"), new Runnable() {
                @Override
                public void run() {
                    state.excludesRetweets = false;
                    applyPillChange(state);
                }
            });
        }
        if (state.excludesImages) {
            added += addFilterPill("-" + HarpyI18n.t("filter.images_short", "images"), new Runnable() {
                @Override
                public void run() {
                    state.excludesImages = false;
                    applyPillChange(state);
                }
            });
        }
        if (state.excludesVideo) {
            added += addFilterPill("-" + HarpyI18n.t("filter.video", "video"), new Runnable() {
                @Override
                public void run() {
                    state.excludesVideo = false;
                    applyPillChange(state);
                }
            });
        }

        pillsScroll.setVisibility(added > 0 ? View.VISIBLE : View.GONE);
    }

    private int addListPills(final List<String> entries, String prefix, String suffix,
                             final TweetSearchFilterPage.FilterState state) {
        if (entries == null || entries.isEmpty()) return 0;
        int added = 0;
        for (int i = 0; i < entries.size(); i++) {
            final int index = i;
            String value = entries.get(i);
            if (isBlank(value)) continue;
            added += addFilterPill(prefix + value.trim() + suffix, new Runnable() {
                @Override
                public void run() {
                    if (index >= 0 && index < entries.size()) {
                        entries.remove(index);
                    }
                    applyPillChange(state);
                }
            });
        }
        return added;
    }

    private int addFilterPill(String label, final Runnable onRemove) {
        LinearLayout pill = new LinearLayout(activity);
        pill.setOrientation(LinearLayout.HORIZONTAL);
        pill.setGravity(Gravity.CENTER_VERTICAL);
        pill.setPadding(dp(10), dp(5), dp(6), dp(5));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(theme.card);
        bg.setCornerRadius(dp(16));
        bg.setStroke(Math.max(1, dp(1)), HarpyTheme.withAlpha(theme.accent, 0x66));
        pill.setBackground(bg);

        TextView text = new TextView(activity);
        text.setText(label);
        text.setTextSize(12 + theme.fontDelta);
        text.setTypeface(Fonts.openSans(activity, false));
        text.setTextColor(theme.text);
        text.setSingleLine(true);
        pill.addView(text, new LinearLayout.LayoutParams(-2, -2));

        ImageView close = HarpyIcons.create(activity, HarpyIcons.Icon.CLOSE, dp(12), theme.subtext);
        close.setPadding(dp(4), dp(4), dp(4), dp(4));
        LinearLayout.LayoutParams cp = new LinearLayout.LayoutParams(dp(20), dp(20));
        cp.leftMargin = dp(4);
        pill.addView(close, cp);
        pill.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (onRemove != null) onRemove.run();
            }
        });

        LinearLayout.LayoutParams pp = new LinearLayout.LayoutParams(-2, -2);
        pp.rightMargin = dp(6);
        pillsRow.addView(pill, pp);
        return 1;
    }

    private void applyPillChange(TweetSearchFilterPage.FilterState state) {
        activeFilterState = stateOrNull(state);
        String rebuiltQuery = TweetSearchFilterPage.buildQueryFromState(activeFilterState);
        String rebuiltSuffix = TweetSearchFilterPage.buildSuffixFromState(activeFilterState);
        currentQuery = rebuiltQuery;
        currentSuffix = rebuiltSuffix;
        filterActive = !currentQuery.isEmpty()
                || (activeFilterState != null && !activeFilterState.isEmpty());
        if (editText != null) {
            editText.setText(currentQuery);
            editText.setSelection(currentQuery.length());
        }
        updateFilterIcon();
        updateClearState();
        refreshFilterPills();
        if (activeTab == TAB_LISTS) {
            loadListsTab(currentQuery);
        } else if (!currentQuery.isEmpty()) {
            submitQuery(currentQuery, currentSuffix);
        } else {
            hasSearched = false;
            searchGeneration++;
            if (adapter != null) adapter.setModels(new ArrayList<TweetModel>());
            showStateInitial();
        }
    }

    private static String formatDatePresetLabel(String preset) {
        if ("hour".equals(preset)) return "1h";
        if ("day".equals(preset)) return "24h";
        if ("week".equals(preset)) return "7d";
        if ("month".equals(preset)) return "30d";
        if ("year".equals(preset)) return "1y";
        return preset;
    }

    private static boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    // ---- Search tabs (Top / Latest / People / Media / Lists) ----

    private HorizontalScrollView buildTabsBar() {
        HorizontalScrollView scroll = new HorizontalScrollView(activity);
        scroll.setHorizontalScrollBarEnabled(false);
        scroll.setFillViewport(true);

        tabsRow = new LinearLayout(activity);
        tabsRow.setOrientation(LinearLayout.HORIZONTAL);
        tabsRow.setGravity(Gravity.CENTER_VERTICAL);

        String[] labels = {
                HarpyI18n.t("tweet_search.tab_top", "Top"),
                HarpyI18n.t("tweet_search.tab_latest", "Latest"),
                HarpyI18n.t("tweet_search.tab_people", "People"),
                HarpyI18n.t("tweet_search.tab_media", "Media"),
                HarpyI18n.t("tweet_search.tab_lists", "Lists")
        };

        for (int i = 0; i < TAB_COUNT; i++) {
            final int tabIndex = i;
            LinearLayout tab = new LinearLayout(activity);
            tab.setOrientation(LinearLayout.VERTICAL);
            tab.setGravity(Gravity.CENTER);
            tab.setPadding(dp(14), dp(4), dp(14), 0);
            tab.setBackground(HarpyButtons.transparentRipple(activity, theme, 8));

            TextView label = new TextView(activity);
            label.setText(labels[i]);
            label.setTextSize(14 + theme.fontDelta);
            label.setTypeface(Fonts.comfortaa(activity, false));
            label.setSingleLine(true);
            label.setGravity(Gravity.CENTER);
            tabLabels[i] = label;
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-2, 0, 1f);
            tab.addView(label, lp);

            View indicator = new View(activity);
            GradientDrawable indBg = new GradientDrawable();
            indBg.setColor(theme.accent);
            indBg.setCornerRadius(dp(2));
            indicator.setBackground(indBg);
            tabIndicators[i] = indicator;
            LinearLayout.LayoutParams ip = new LinearLayout.LayoutParams(dp(28), dp(3));
            tab.addView(indicator, ip);

            tab.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    onTabSelected(tabIndex);
                }
            });

            tabsRow.addView(tab, new LinearLayout.LayoutParams(0, -1, 1f));
        }

        scroll.addView(tabsRow, new HorizontalScrollView.LayoutParams(-1, -1));
        updateTabStyles();
        return scroll;
    }

    private void onTabSelected(int tabIndex) {
        if (tabIndex == activeTab) return;
        activeTab = tabIndex;
        updateTabStyles();
        String typed = editText != null ? editText.getText().toString().trim() : currentQuery;
        if (!typed.isEmpty()) currentQuery = typed;

        if (activeTab == TAB_LISTS) {
            loadListsTab(currentQuery);
            return;
        }
        activeProduct = productForActiveTab();
        if (!currentQuery.isEmpty()) {
            submitQuery(currentQuery, currentSuffix);
        } else {
            showStateInitial();
        }
    }

    private void updateTabStyles() {
        for (int i = 0; i < TAB_COUNT; i++) {
            boolean selected = i == activeTab;
            TextView label = tabLabels[i];
            if (label != null) {
                label.setTextColor(selected ? theme.accent : theme.subtext);
                label.setTypeface(Fonts.comfortaa(activity, selected));
            }
            View indicator = tabIndicators[i];
            if (indicator != null) {
                indicator.setVisibility(selected ? View.VISIBLE : View.INVISIBLE);
            }
        }
    }

    // No standalone SearchLists GraphQL operation is anchored in 12.53.
    // Merge subscribed + suggested lists and filter locally by query.
    private void loadListsTab(final String query) {
        cancelTypeahead();
        hideKeyboard();
        if (editText != null) editText.clearFocus();
        if (listsLoaded) {
            applyListsFilter(query);
            return;
        }
        if (!HarpyBackend.isReady()) {
            showStateError();
            return;
        }
        final int gen = ++listsGeneration;
        showStateLoading();
        final Map<String, ListModel> merged = new LinkedHashMap<>();
        final boolean[] done = new boolean[2];
        final boolean[] anySuccess = new boolean[1];

        final Runnable finish = new Runnable() {
            @Override
            public void run() {
                if (destroyed || gen != listsGeneration || activeTab != TAB_LISTS) return;
                if (!done[0] || !done[1]) return;
                if (!anySuccess[0] && merged.isEmpty()) {
                    showStateError();
                    return;
                }
                cachedLists.clear();
                cachedLists.addAll(merged.values());
                listsLoaded = true;
                String current = editText != null ? editText.getText().toString().trim() : query;
                applyListsFilter(current);
            }
        };

        HarpyBackend.get().lists().fetchSubscribedLists(null,
                new BackendTypes.Callback<BackendTypes.PageResult<ListModel>>() {
                    @Override
                    public void onSuccess(final BackendTypes.PageResult<ListModel> page) {
                        if (destroyed || gen != listsGeneration) return;
                        activity.runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                if (destroyed || gen != listsGeneration) return;
                                anySuccess[0] = true;
                                mergeListModels(merged, page != null ? page.items : null);
                                done[0] = true;
                                finish.run();
                            }
                        });
                    }

                    @Override
                    public void onError(BackendTypes.Error err) {
                        if (destroyed || gen != listsGeneration) return;
                        activity.runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                if (destroyed || gen != listsGeneration) return;
                                done[0] = true;
                                finish.run();
                            }
                        });
                    }
                });

        HarpyBackend.get().lists().fetchSuggestedLists(null,
                new BackendTypes.Callback<BackendTypes.PageResult<ListModel>>() {
                    @Override
                    public void onSuccess(final BackendTypes.PageResult<ListModel> page) {
                        if (destroyed || gen != listsGeneration) return;
                        activity.runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                if (destroyed || gen != listsGeneration) return;
                                anySuccess[0] = true;
                                mergeListModels(merged, page != null ? page.items : null);
                                done[1] = true;
                                finish.run();
                            }
                        });
                    }

                    @Override
                    public void onError(BackendTypes.Error err) {
                        if (destroyed || gen != listsGeneration) return;
                        activity.runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                if (destroyed || gen != listsGeneration) return;
                                done[1] = true;
                                finish.run();
                            }
                        });
                    }
                });
    }

    private static void mergeListModels(Map<String, ListModel> target, List<ListModel> items) {
        if (items == null) return;
        for (ListModel item : items) {
            if (item == null) continue;
            String key = (item.id != null && !item.id.isEmpty()) ? item.id : item.name;
            if (key == null || key.isEmpty()) continue;
            if (!target.containsKey(key)) {
                target.put(key, item);
            }
        }
    }

    private void applyListsFilter(String query) {
        String needle = query != null ? query.trim().toLowerCase(Locale.ROOT) : "";
        List<ListModel> matched = new ArrayList<>();
        for (ListModel item : cachedLists) {
            if (item == null) continue;
            if (needle.isEmpty()
                    || containsIgnoreCase(item.name, needle)
                    || containsIgnoreCase(item.description, needle)
                    || containsIgnoreCase(item.ownerHandle, needle)) {
                matched.add(item);
            }
        }
        if (listsAdapter != null) listsAdapter.setItems(matched);
        if (matched.isEmpty()) {
            showStateEmpty();
        } else {
            showStateListsResults();
        }
    }

    private static boolean containsIgnoreCase(String value, String lowerNeedle) {
        return value != null && value.toLowerCase(Locale.ROOT).contains(lowerNeedle);
    }

    private void openListItem(ListModel list) {
        if (list == null) return;
        if (host instanceof ListShowPage.Host && list.id != null && !list.id.isEmpty()) {
            ((ListShowPage.Host) host).onListClick(list.id, list.name != null ? list.name : "");
        } else if (list.id != null && !list.id.isEmpty()) {
            NavIntents.openUrl(activity, "https://twitter.com/i/lists/" + Uri.encode(list.id));
        } else {
            HarpyToast.show(activity, theme,
                    HarpyI18n.t("tweet_search.list_open_unavailable", "list unavailable"),
                    false);
        }
    }

    // ---- Search typeahead suggestions ----

    private LinearLayout buildSuggestionPanel() {
        LinearLayout panel = new LinearLayout(activity);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setPadding(dp(4), dp(4), dp(4), dp(4));
        panel.setClickable(true);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(theme.card);
        bg.setCornerRadius(dp(12));
        bg.setStroke(Math.max(1, dp(1)), HarpyTheme.withAlpha(theme.divider, 0x66));
        panel.setBackground(bg);

        suggestionScroll = new ScrollView(activity);
        suggestionScroll.setVerticalScrollBarEnabled(false);
        suggestionRows = new LinearLayout(activity);
        suggestionRows.setOrientation(LinearLayout.VERTICAL);
        suggestionScroll.addView(suggestionRows,
                new ScrollView.LayoutParams(-1, -2));
        panel.addView(suggestionScroll,
                new LinearLayout.LayoutParams(-1, -2));
        panel.setVisibility(View.GONE);
        return panel;
    }

    private void cancelTypeahead() {
        suggestionGeneration++;
        if (suggestionHandler != null && pendingTypeahead != null) {
            suggestionHandler.removeCallbacks(pendingTypeahead);
            pendingTypeahead = null;
        }
        clearSuggestions();
    }

    private void scheduleTypeahead(final String query) {
        if (destroyed) return;
        if (suggestionHandler != null && pendingTypeahead != null) {
            suggestionHandler.removeCallbacks(pendingTypeahead);
            pendingTypeahead = null;
        }
        suggestionGeneration++;
        if (query == null || query.length() < 2) {
            clearSuggestions();
            return;
        }
        final int gen = suggestionGeneration;
        pendingTypeahead = new Runnable() {
            @Override
            public void run() {
                pendingTypeahead = null;
                if (destroyed || gen != suggestionGeneration) return;
                fetchSuggestions(query, gen);
            }
        };
        suggestionHandler.postDelayed(pendingTypeahead, 280L);
    }

    private void fetchSuggestions(final String query, final int gen) {
        if (destroyed || !HarpyBackend.isReady()) return;
        HarpyBackend.get().search().suggestTypeahead(query, 8,
                new BackendTypes.Callback<List<BackendTypes.SearchSuggestion>>() {
                    @Override
                    public void onSuccess(final List<BackendTypes.SearchSuggestion> result) {
                        if (destroyed) return;
                        activity.runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                if (destroyed || gen != suggestionGeneration) return;
                                renderSuggestions(result);
                            }
                        });
                    }

                    @Override
                    public void onError(BackendTypes.Error err) {
                        if (destroyed) return;
                        activity.runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                if (destroyed || gen != suggestionGeneration) return;
                                clearSuggestions();
                            }
                        });
                    }
                });
    }

    private void clearSuggestions() {
        suggestions.clear();
        if (suggestionRows != null) suggestionRows.removeAllViews();
        if (suggestionPanel != null) suggestionPanel.setVisibility(View.GONE);
    }

    private void renderSuggestions(List<BackendTypes.SearchSuggestion> result) {
        if (suggestionRows == null || suggestionPanel == null) return;
        suggestionRows.removeAllViews();
        suggestions.clear();
        if (result != null) {
            for (BackendTypes.SearchSuggestion item : result) {
                if (item == null) continue;
                if (suggestions.size() >= 8) break;
                suggestions.add(item);
            }
        }
        if (suggestions.isEmpty()) {
            suggestionPanel.setVisibility(View.GONE);
            return;
        }
        for (BackendTypes.SearchSuggestion item : suggestions) {
            View row;
            if (item.type == BackendTypes.SearchSuggestion.TYPE_USER) {
                row = buildUserSuggestionRow(item);
            } else {
                row = buildQuerySuggestionRow(item);
            }
            suggestionRows.addView(row, new LinearLayout.LayoutParams(-1, -2));
        }
        if (suggestionScroll != null) {
            LinearLayout.LayoutParams lp = (LinearLayout.LayoutParams)
                    suggestionScroll.getLayoutParams();
            if (lp != null) {
                lp.height = suggestions.size() > 6 ? dp(330) : -2;
                suggestionScroll.setLayoutParams(lp);
            }
        }
        suggestionPanel.setVisibility(View.VISIBLE);
    }

    private View buildUserSuggestionRow(final BackendTypes.SearchSuggestion item) {
        final UserModel user = item.user;
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(10), dp(8), dp(10), dp(8));
        row.setBackground(HarpyButtons.transparentRipple(activity, theme, 10));
        row.setClickable(true);

        ImageView avatar = new ImageView(activity);
        avatar.setScaleType(ImageView.ScaleType.CENTER_CROP);
        GradientDrawable avatarBg = new GradientDrawable();
        avatarBg.setShape(GradientDrawable.OVAL);
        avatarBg.setColor(HarpyTheme.withAlpha(theme.accent, 0x33));
        avatar.setBackground(avatarBg);
        row.addView(avatar, new LinearLayout.LayoutParams(dp(32), dp(32)));
        if (user != null && user.avatarUrl != null && !user.avatarUrl.isEmpty()) {
            ImageLoader.load(user.avatarUrl, avatar);
        }

        LinearLayout texts = new LinearLayout(activity);
        texts.setOrientation(LinearLayout.VERTICAL);
        String displayName = "";
        String handleText = "";
        if (user != null) {
            displayName = user.name != null && !user.name.isEmpty()
                    ? user.name : (user.screenName != null ? user.screenName : "");
            handleText = user.screenName != null && !user.screenName.isEmpty()
                    ? "@" + user.screenName : "";
        }
        if (displayName.isEmpty()) displayName = item.text != null ? item.text : "";
        if (handleText.isEmpty()) handleText = item.subtitle != null ? item.subtitle : "";

        TextView name = new TextView(activity);
        name.setText(displayName);
        name.setTextSize(15 + theme.fontDelta);
        name.setTypeface(Fonts.comfortaaLight(activity));
        name.setTextColor(theme.text);
        name.setSingleLine(true);
        name.setEllipsize(TextUtils.TruncateAt.END);
        texts.addView(name);
        if (!handleText.isEmpty()) {
            TextView handle = new TextView(activity);
            handle.setText(handleText);
            handle.setTextSize(12 + theme.fontDelta);
            handle.setTypeface(Fonts.openSans(activity, false));
            handle.setTextColor(theme.subtext);
            handle.setSingleLine(true);
            handle.setEllipsize(TextUtils.TruncateAt.END);
            texts.addView(handle);
        }
        LinearLayout.LayoutParams tp = new LinearLayout.LayoutParams(0, -2, 1f);
        tp.leftMargin = dp(10);
        row.addView(texts, tp);

        TextView marker = new TextView(activity);
        marker.setText(HarpyI18n.t("search.type_user", "user"));
        marker.setTextSize(11);
        marker.setTypeface(Fonts.comfortaa(activity, false));
        marker.setTextColor(theme.subtext);
        marker.setPadding(dp(8), dp(3), dp(8), dp(3));
        GradientDrawable markerBg = new GradientDrawable();
        markerBg.setColor(theme.alternateCard);
        markerBg.setCornerRadius(dp(10));
        marker.setBackground(markerBg);
        LinearLayout.LayoutParams mp = new LinearLayout.LayoutParams(-2, -2);
        mp.leftMargin = dp(8);
        row.addView(marker, mp);

        row.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                onSuggestionClicked(item);
            }
        });
        return row;
    }

    private View buildQuerySuggestionRow(final BackendTypes.SearchSuggestion item) {
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(10), dp(8), dp(10), dp(8));
        row.setBackground(HarpyButtons.transparentRipple(activity, theme, 10));
        row.setClickable(true);

        ImageView icon = HarpyIcons.create(activity, HarpyIcons.Icon.SEARCH,
                dp(18), theme.subtext);
        row.addView(icon, new LinearLayout.LayoutParams(dp(18), dp(18)));

        LinearLayout texts = new LinearLayout(activity);
        texts.setOrientation(LinearLayout.VERTICAL);
        TextView query = new TextView(activity);
        String text = item.text != null ? item.text : "";
        query.setText(text);
        query.setTextSize(15 + theme.fontDelta);
        query.setTypeface(Fonts.comfortaaLight(activity));
        query.setTextColor(theme.text);
        query.setSingleLine(true);
        query.setEllipsize(TextUtils.TruncateAt.END);
        texts.addView(query);
        if (item.subtitle != null && !item.subtitle.isEmpty()) {
            TextView sub = new TextView(activity);
            sub.setText(item.subtitle);
            sub.setTextSize(12 + theme.fontDelta);
            sub.setTypeface(Fonts.openSans(activity, false));
            sub.setTextColor(theme.subtext);
            sub.setSingleLine(true);
            sub.setEllipsize(TextUtils.TruncateAt.END);
            texts.addView(sub);
        }
        LinearLayout.LayoutParams tp = new LinearLayout.LayoutParams(0, -2, 1f);
        tp.leftMargin = dp(10);
        row.addView(texts, tp);
        row.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                onSuggestionClicked(item);
            }
        });
        return row;
    }

    private void onSuggestionClicked(BackendTypes.SearchSuggestion item) {
        if (item == null || destroyed) return;
        cancelTypeahead();
        if (item.type == BackendTypes.SearchSuggestion.TYPE_USER && item.user != null) {
            hideKeyboard();
            if (editText != null) editText.clearFocus();
            host.openAuthor(item.user.toSeedTweet());
            return;
        }
        String text = item.text != null ? item.text.trim() : "";
        if (text.isEmpty()) return;
        if (editText != null) {
            editText.setText(text);
            editText.setSelection(text.length());
        }
        submitQuery(text, currentSuffix);
    }

    private void showStateInitial() {
        refreshRecent();
        if (initialBox != null) initialBox.setVisibility(View.VISIBLE);
        if (loadingBox != null) loadingBox.setVisibility(View.GONE);
        if (emptyBox != null) emptyBox.setVisibility(View.GONE);
        if (errorView != null) errorView.setVisibility(View.GONE);
        if (listView != null) listView.setVisibility(View.VISIBLE);
        if (listsView != null) listsView.setVisibility(View.GONE);
    }

    private void showStateLoading() {
        if (initialBox != null) initialBox.setVisibility(View.GONE);
        if (loadingBox != null) loadingBox.setVisibility(View.VISIBLE);
        if (emptyBox != null) emptyBox.setVisibility(View.GONE);
        if (errorView != null) errorView.setVisibility(View.GONE);
        if (listView != null) listView.setVisibility(View.GONE);
        if (listsView != null) listsView.setVisibility(View.GONE);
    }

    private void showStateEmpty() {
        if (initialBox != null) initialBox.setVisibility(View.GONE);
        if (loadingBox != null) loadingBox.setVisibility(View.GONE);
        if (emptyBox != null) emptyBox.setVisibility(View.VISIBLE);
        if (errorView != null) errorView.setVisibility(View.GONE);
        if (listView != null) listView.setVisibility(View.GONE);
        if (listsView != null) listsView.setVisibility(View.GONE);
    }

    private void showStateError() {
        if (initialBox != null) initialBox.setVisibility(View.GONE);
        if (loadingBox != null) loadingBox.setVisibility(View.GONE);
        if (emptyBox != null) emptyBox.setVisibility(View.GONE);
        if (errorView != null) errorView.setVisibility(View.VISIBLE);
        if (listView != null) listView.setVisibility(View.GONE);
        if (listsView != null) listsView.setVisibility(View.GONE);
    }

    private void showStateResults() {
        if (initialBox != null) initialBox.setVisibility(View.GONE);
        if (loadingBox != null) loadingBox.setVisibility(View.GONE);
        if (emptyBox != null) emptyBox.setVisibility(View.GONE);
        if (errorView != null) errorView.setVisibility(View.GONE);
        if (listView != null) listView.setVisibility(View.VISIBLE);
        if (listsView != null) listsView.setVisibility(View.GONE);
    }

    private void showStateListsResults() {
        if (initialBox != null) initialBox.setVisibility(View.GONE);
        if (loadingBox != null) loadingBox.setVisibility(View.GONE);
        if (emptyBox != null) emptyBox.setVisibility(View.GONE);
        if (errorView != null) errorView.setVisibility(View.GONE);
        if (listView != null) listView.setVisibility(View.GONE);
        if (listsView != null) listsView.setVisibility(View.VISIBLE);
    }

    private final class ListResultAdapter extends BaseAdapter {
        private final List<ListModel> items = new ArrayList<>();

        void setItems(List<ListModel> next) {
            items.clear();
            if (next != null) items.addAll(next);
            notifyDataSetChanged();
        }

        @Override
        public int getCount() {
            return items.size();
        }

        @Override
        public ListModel getItem(int position) {
            return items.get(position);
        }

        @Override
        public long getItemId(int position) {
            return position;
        }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            final ListModel list = items.get(position);
            LinearLayout card = new LinearLayout(activity);
            card.setOrientation(LinearLayout.VERTICAL);
            card.setPadding(dp(14), dp(12), dp(14), dp(12));
            GradientDrawable bg = new GradientDrawable();
            bg.setColor(theme.card);
            bg.setCornerRadius(dp(12));
            card.setBackground(bg);

            TextView title = new TextView(activity);
            title.setText(list.name != null && !list.name.isEmpty() ? list.name : "list");
            title.setTextSize(15 + theme.fontDelta);
            title.setTypeface(Fonts.comfortaa(activity, true));
            title.setTextColor(theme.text);
            title.setSingleLine(true);
            title.setEllipsize(TextUtils.TruncateAt.END);
            card.addView(title);

            if (list.ownerHandle != null && !list.ownerHandle.isEmpty()) {
                TextView owner = new TextView(activity);
                owner.setText("@" + list.ownerHandle);
                owner.setTextSize(12 + theme.fontDelta);
                owner.setTypeface(Fonts.openSans(activity, false));
                owner.setTextColor(theme.subtext);
                owner.setSingleLine(true);
                card.addView(owner);
            }

            if (list.description != null && !list.description.isEmpty()) {
                TextView desc = new TextView(activity);
                desc.setText(list.description);
                desc.setTextSize(13 + theme.fontDelta);
                desc.setTypeface(Fonts.openSans(activity, false));
                desc.setTextColor(theme.subtext);
                desc.setMaxLines(2);
                desc.setEllipsize(TextUtils.TruncateAt.END);
                LinearLayout.LayoutParams dpLp = new LinearLayout.LayoutParams(-1, -2);
                dpLp.topMargin = dp(4);
                card.addView(desc, dpLp);
            }

            card.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    openListItem(list);
                }
            });

            FrameLayout wrapper = new FrameLayout(activity);
            wrapper.setPadding(0, 0, 0, dp(10));
            wrapper.addView(card, new FrameLayout.LayoutParams(-1, -2));
            return wrapper;
        }
    }

    private final class TweetAdapter extends BaseAdapter {
        private final List<TweetModel> models = new ArrayList<>();

        void setModels(List<TweetModel> next) {
            models.clear();
            if (next != null) {
                for (TweetModel model : next) {
                    if (model != null && !FilterState.isHiddenTweet(activity, model.tweetId)) {
                        models.add(model);
                    }
                }
            }
            notifyDataSetChanged();
        }

        void addModels(List<TweetModel> more) {
            if (more == null || more.isEmpty()) return;
            for (TweetModel model : more) {
                if (model != null && !FilterState.isHiddenTweet(activity, model.tweetId)) {
                    models.add(model);
                }
            }
            notifyDataSetChanged();
        }

        void removeModel(long tweetId) {
            if (tweetId <= 0L) return;
            boolean changed = false;
            for (int i = models.size() - 1; i >= 0; i--) {
                TweetModel model = models.get(i);
                if (model != null && model.tweetId == tweetId) {
                    models.remove(i);
                    changed = true;
                }
            }
            if (changed) notifyDataSetChanged();
        }

        @Override
        public int getCount() {
            return models.size();
        }

        @Override
        public TweetModel getItem(int position) {
            return models.get(position);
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
                card = new TweetCardView(activity, theme, TweetSearchPage.this);
                wrapper.addView(card, new FrameLayout.LayoutParams(-1, -2));
            }
            card.setTheme(theme);
            card.bind(models.get(position));
            return wrapper;
        }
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
                if (adapter != null) adapter.notifyDataSetChanged();
            }
        });
        if (adapter != null) adapter.notifyDataSetChanged();
    }

    @Override
    public void onReply(TweetModel model) {
        host.openReply(model);
    }

    @Override
    public void onMore(TweetModel model) {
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
                if (clicked != null && adapter != null) {
                    adapter.removeModel(clicked.tweetId);
                }
            }
        });
    }

    @Override
    public void onRetweetMenu(TweetModel model, View anchor) {
        RetweetPopup.show(anchor, theme, model, new RetweetPopup.Listener() {
            @Override
            public void onRetweetToggled(TweetModel target) {
                if (adapter != null) adapter.notifyDataSetChanged();
            }

            @Override
            public void onQuote(TweetModel target) {
                host.openQuote(target);
            }

            @Override
            public void onViewRetweeters(TweetModel target) {
                host.openRetweeters(target);
            }
        });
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
                                    if (adapter != null) adapter.notifyDataSetChanged();;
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
                                if (result != null && !result.text.isEmpty()) {
                                    model.translatedText = result.text;
                                    model.translatedFromLang = result.sourceLanguage;
                                    if (adapter != null) adapter.notifyDataSetChanged();;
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
    private void updateFilterIcon() {
        if (filterIconView == null) return;
        HarpyIcons.setIcon(filterIconView,
                filterActive ? HarpyIcons.Icon.FILTER_FILLED : HarpyIcons.Icon.FILTER,
                dp(20), filterActive ? theme.accent : theme.text);
    }

    private void updateClearState() {
        if (clearButton == null || editText == null) return;
        boolean hasText = editText.getText().length() > 0;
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

    @Override
    public void onThemeChanged(HarpyTheme newTheme) {
        theme = newTheme;
        if (rootView == null) return;
        String typed = editText != null ? editText.getText().toString() : currentQuery;
        boolean wasLoading = loadingBox != null && loadingBox.getVisibility() == View.VISIBLE;
        List<TweetModel> snapshot = adapter != null
                ? new ArrayList<TweetModel>(adapter.models) : new ArrayList<TweetModel>();
        buildContent();
        if (editText != null && typed != null && !typed.equals(editText.getText().toString())) {
            editText.setText(typed);
            editText.setSelection(typed.length());
        }
        updateClearState();
        if (adapter != null) adapter.setModels(snapshot);
        if (wasLoading) showStateLoading();
        else if (activeTab == TAB_LISTS) applyListsFilter(typed);
        else if (!hasSearched && snapshot.isEmpty()) showStateInitial();
        else if (snapshot.isEmpty()) showStateEmpty();
        else showStateResults();
    }

    @Override
    public void onDestroy() {
        destroyed = true;
        suggestionGeneration++;
        listsGeneration++;
        if (suggestionHandler != null) {
            if (pendingTypeahead != null) {
                suggestionHandler.removeCallbacks(pendingTypeahead);
                pendingTypeahead = null;
            }
            suggestionHandler.removeCallbacksAndMessages(null);
        }
    }

    private int dp(float value) {
        return HarpySpacing.dp(activity, value);
    }
}
