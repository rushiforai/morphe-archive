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
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;
import app.ra1nify.f4t.extension.twitter.backend.HarpyBackend;
import app.ra1nify.f4t.extension.twitter.backend.BackendTypes;

/**
 * Self-drawn UserSearchPage (Harpy vol 17):
 * SearchAppBar (back + ClearableTextField, autofocus=true, no right action button),
 * SEARCH_PEOPLE stream consumption via LegacyUserCardView, and shimmer placeholders.
 */
final class UserSearchPage implements HarpyPage, LegacyUserCardView.Listener {

    interface Host {
        void onUserSearchBack();

        void openAuthor(TweetModel seed);

        void openUserFollowing(String screenName);

        void openUserFollowers(String screenName);
    }

    private final Activity activity;
    private final Host host;
    private final int topInsetPx;
    private HarpyTheme theme;
    private String currentQuery;

    private LinearLayout rootView;
    private FrameLayout fieldCard;
    private EditText editText;
    private View clearButton;
    private GradientDrawable unfocusedBg;
    private GradientDrawable focusedBg;
    private ListView listView;
    private LinearLayout loadingBox;
    private LinearLayout recentWrap;
    private LinearLayout emptyBox;
    private ErrorRetryView errorView;
    private TextView emptyView;
    private TextView openXButton;
    private UserAdapter adapter;
    private LinearLayout suggestionPanel;
    private ScrollView suggestionScroll;
    private LinearLayout suggestionRows;
    private final List<BackendTypes.SearchSuggestion> suggestions = new ArrayList<>();
    private final Handler suggestionHandler = new Handler(Looper.getMainLooper());
    private int suggestionGeneration;
    private Runnable pendingTypeahead;
    private boolean hasSearched;
    private int searchGeneration;
    private String nextCursor = "";
    private boolean loadingMore;
    private boolean destroyed;

    UserSearchPage(Activity activity, Host host, HarpyTheme theme, int topInsetPx,
                   String initialQuery) {
        this.activity = activity;
        this.host = host;
        this.theme = theme;
        this.topInsetPx = topInsetPx;
        this.currentQuery = initialQuery != null ? initialQuery.trim() : "";
    }

    @Override
    public View onCreateView() {
        if (rootView != null) return rootView;

        rootView = new LinearLayout(activity);
        rootView.setOrientation(LinearLayout.VERTICAL);
        buildContent();

        if (!currentQuery.isEmpty()) {
            submitQuery(currentQuery);
        } else {
            showRecentInitial();
            // Spec: UserSearchPage ClearableTextField has autofocus=true.
            if (editText != null) {
                editText.post(new Runnable() {
                    @Override
                    public void run() {
                        if (destroyed || editText == null) return;
                        editText.requestFocus();
                        InputMethodManager imm = (InputMethodManager) activity.getSystemService(
                                Activity.INPUT_METHOD_SERVICE);
                        if (imm != null) imm.showSoftInput(editText, InputMethodManager.SHOW_IMPLICIT);
                    }
                });
            }
        }
        return rootView;
    }

    private void buildContent() {
        rootView.removeAllViews();
        cancelTypeahead();

        View topSpacer = new View(activity);
        rootView.addView(topSpacer, new LinearLayout.LayoutParams(-1, topInsetPx));

        rootView.addView(buildSearchBar(), new LinearLayout.LayoutParams(-1, dp(56)));

        suggestionPanel = buildSuggestionPanel();
        LinearLayout.LayoutParams suggestionParams =
                new LinearLayout.LayoutParams(-1, -2);
        suggestionParams.leftMargin = dp(12);
        suggestionParams.rightMargin = dp(12);
        suggestionParams.bottomMargin = dp(4);
        rootView.addView(suggestionPanel, suggestionParams);

        recentWrap = new LinearLayout(activity);
        recentWrap.setOrientation(LinearLayout.VERTICAL);
        recentWrap.setPadding(dp(16), dp(12), dp(16), 0);
        rootView.addView(recentWrap, new LinearLayout.LayoutParams(-1, -2));

        FrameLayout body = new FrameLayout(activity);
        listView = new ListView(activity);
        listView.setDivider(null);
        listView.setDividerHeight(0);
        listView.setCacheColorHint(Color.TRANSPARENT);
        listView.setSelector(android.R.color.transparent);
        listView.setClipToPadding(false);
        listView.setPadding(dp(16), dp(16), dp(16), dp(24));
        adapter = new UserAdapter();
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

        loadingBox = new LinearLayout(activity);
        loadingBox.setOrientation(LinearLayout.VERTICAL);
        loadingBox.setPadding(dp(16), dp(12), dp(16), dp(24));
        for (int i = 0; i < 8; i++) {
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
            if (i > 0) lp.topMargin = dp(12);
            loadingBox.addView(Shimmer.userPlaceholder(activity, theme), lp);
        }
        loadingBox.setVisibility(View.GONE);
        body.addView(loadingBox, new FrameLayout.LayoutParams(-1, -1));

        emptyBox = new LinearLayout(activity);
        emptyBox.setOrientation(LinearLayout.VERTICAL);
        emptyBox.setGravity(Gravity.CENTER);
        emptyBox.setPadding(dp(24), dp(24), dp(24), dp(24));

        emptyView = new TextView(activity);
        emptyView.setText(HarpyI18n.t("user_search.no_users", "no users found"));
        emptyView.setTextSize(18 + theme.fontDelta);
        emptyView.setTypeface(Fonts.comfortaaLight(activity));
        emptyView.setTextColor(theme.subtext);
        emptyView.setGravity(Gravity.CENTER);
        emptyBox.addView(emptyView);

        openXButton = new TextView(activity);
        openXButton.setText(HarpyI18n.t("common.open_in_x", "open in X"));
        openXButton.setTextSize(14);
        openXButton.setTypeface(Fonts.comfortaa(activity, false));
        openXButton.setTextColor(theme.onPrimary);
        openXButton.setGravity(Gravity.CENTER);
        openXButton.setPadding(dp(18), dp(10), dp(18), dp(10));
        GradientDrawable openBg = new GradientDrawable();
        openBg.setColor(theme.accent);
        openBg.setCornerRadius(dp(16));
        openXButton.setBackground(openBg);
        openXButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                NavIntents.openUrl(activity,
                        "https://twitter.com/search?q=" + Uri.encode(currentQuery) + "&f=user");
            }
        });
        LinearLayout.LayoutParams obp = new LinearLayout.LayoutParams(-2, -2);
        obp.topMargin = dp(16);
        emptyBox.addView(openXButton, obp);

        emptyBox.setVisibility(View.GONE);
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
                host.onUserSearchBack();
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
        // Spec: no hint on SearchAppBar ClearableTextField.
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
                hasSearched = false;
                searchGeneration++;
                cancelTypeahead();
                editText.setText("");
                editText.clearFocus();
                hideKeyboard();
                if (adapter != null) adapter.setUsers(new ArrayList<UserModel>());
                if (loadingBox != null) loadingBox.setVisibility(View.GONE);
                if (emptyBox != null) emptyBox.setVisibility(View.GONE);
                showRecentInitial();
                updateClearState();
                updateFieldBackground();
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

    private void showRecentInitial() {
        if (recentWrap == null) return;
        recentWrap.setVisibility(View.VISIBLE);
        recentWrap.removeAllViews();
        View section = SearchHistory.buildRecentSection(activity, theme,
                SearchHistory.KIND_USERS, new SearchHistory.Listener() {
                    @Override
                    public void onQuerySelected(String query) {
                        if (editText != null) {
                            editText.setText(query);
                            editText.setSelection(query.length());
                        }
                        submitQuery(query);
                    }
                });
        recentWrap.addView(section, new LinearLayout.LayoutParams(-1, -2));
        recentWrap.setVisibility(section.getVisibility());
        if (listView != null) listView.setVisibility(View.GONE);
        if (loadingBox != null) loadingBox.setVisibility(View.GONE);
        if (emptyBox != null) emptyBox.setVisibility(View.GONE);
        if (errorView != null) errorView.setVisibility(View.GONE);
    }

    private void submitQuery(String query) {
        cancelTypeahead();
        SearchHistory.add(activity, SearchHistory.KIND_USERS, query);
        if (recentWrap != null) recentWrap.setVisibility(View.GONE);
        currentQuery = query;
        hasSearched = true;
        nextCursor = "";
        loadingMore = false;
        final int gen = ++searchGeneration;
        if (editText != null) editText.clearFocus();
        hideKeyboard();
        if (listView != null) listView.setVisibility(View.GONE);
        if (emptyBox != null) emptyBox.setVisibility(View.GONE);
        if (errorView != null) errorView.setVisibility(View.GONE);
        if (loadingBox != null) loadingBox.setVisibility(View.VISIBLE);
        if (HarpyBackend.isReady()) {
            HarpyBackend.get().search().searchUsers(query, null, new BackendTypes.Callback<BackendTypes.PageResult<UserModel>>() {
                    @Override
                    public void onSuccess(final BackendTypes.PageResult<UserModel> page) {
                            if (destroyed || !hasSearched || gen != searchGeneration) return;
                            activity.runOnUiThread(new Runnable() {
                                @Override
                                public void run() {
                                    if (destroyed || !hasSearched || gen != searchGeneration) return;
                                    if (false || (false && page.items.isEmpty())) {
                                        if (loadingBox != null) {
                                            loadingBox.setVisibility(View.GONE);
                                        }
                                        if (adapter != null) {
                                            adapter.setUsers(new ArrayList<UserModel>());
                                        }
                                        if (emptyBox != null) emptyBox.setVisibility(View.GONE);
                                        if (errorView != null) {
                                            errorView.setVisibility(View.VISIBLE);
                                        }
                                        return;
                                    }
                                    nextCursor = page.bottomCursor;
                                    showUsers(page.items);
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
                                    if (true || (true && java.util.Collections.<UserModel>emptyList().isEmpty())) {
                                        if (loadingBox != null) {
                                            loadingBox.setVisibility(View.GONE);
                                        }
                                        if (adapter != null) {
                                            adapter.setUsers(new ArrayList<UserModel>());
                                        }
                                        if (emptyBox != null) emptyBox.setVisibility(View.GONE);
                                        if (errorView != null) {
                                            errorView.setVisibility(View.VISIBLE);
                                        }
                                        return;
                                    }
                                    nextCursor = "";
                                    showUsers(java.util.Collections.<UserModel>emptyList());
                                }
                            });
                        
                    }
                });
            return;
        }
        if (loadingBox != null) loadingBox.setVisibility(View.GONE);
        if (errorView != null) errorView.setVisibility(View.VISIBLE);
    }

    private void loadMore() {
        if (destroyed || loadingMore || !hasSearched || currentQuery.isEmpty()
                || nextCursor == null || nextCursor.isEmpty() || !HarpyBackend.isReady()) {
            return;
        }
        loadingMore = true;
        final int gen = searchGeneration;
        HarpyBackend.get().search().searchUsers(currentQuery, nextCursor, new BackendTypes.Callback<BackendTypes.PageResult<UserModel>>() {
                    @Override
                    public void onSuccess(final BackendTypes.PageResult<UserModel> page) {
                        if (destroyed || !hasSearched || gen != searchGeneration) return;
                        activity.runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                loadingMore = false;
                                if (destroyed || !hasSearched || gen != searchGeneration) return;
                                if (false || false) return;
                                nextCursor = page.bottomCursor;
                                if (!page.items.isEmpty() && adapter != null) {
                                    adapter.addUsers(page.items);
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
                                if (!java.util.Collections.<UserModel>emptyList().isEmpty() && adapter != null) {
                                    adapter.addUsers(java.util.Collections.<UserModel>emptyList());
                                }
                            }
                        });
                    
                    }
                });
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
        submitQuery(text);
    }

    private void showUsers(List<UserModel> parsed) {
        if (loadingBox != null) loadingBox.setVisibility(View.GONE);
        if (errorView != null) errorView.setVisibility(View.GONE);
        if (adapter != null) adapter.setUsers(parsed);
        boolean isEmpty = parsed == null || parsed.isEmpty();
        if (listView != null) {
            listView.setVisibility(isEmpty ? View.GONE : View.VISIBLE);
        }
        if (emptyView != null) emptyView.setVisibility(View.VISIBLE);
        if (emptyBox != null) {
            emptyBox.setVisibility(hasSearched && isEmpty ? View.VISIBLE : View.GONE);
        }
    }

    @Override
    public void onUserClick(UserModel user) {
        if (user != null) {
            host.openAuthor(user.toSeedTweet());
        }
    }

    @Override
    public void onFollowingClick(UserModel user) {
        if (user != null && user.screenName != null && !user.screenName.isEmpty()) {
            host.openUserFollowing(user.screenName);
        }
    }

    @Override
    public void onFollowersClick(UserModel user) {
        if (user != null && user.screenName != null && !user.screenName.isEmpty()) {
            host.openUserFollowers(user.screenName);
        }
    }

    private final class UserAdapter extends BaseAdapter {
        private final List<UserModel> users = new ArrayList<>();

        void setUsers(List<UserModel> next) {
            users.clear();
            if (next != null) users.addAll(next);
            notifyDataSetChanged();
        }

        void addUsers(List<UserModel> more) {
            if (more == null || more.isEmpty()) return;
            for (UserModel incoming : more) {
                if (incoming == null) continue;
                boolean exists = false;
                for (UserModel existing : users) {
                    if (existing == null) continue;
                    if (!incoming.id.isEmpty() && incoming.id.equals(existing.id)) {
                        exists = true;
                        break;
                    }
                    if (!incoming.screenName.isEmpty()
                            && incoming.screenName.equalsIgnoreCase(existing.screenName)) {
                        exists = true;
                        break;
                    }
                }
                if (!exists) users.add(incoming);
            }
            notifyDataSetChanged();
        }

        @Override
        public int getCount() {
            return users.size();
        }

        @Override
        public UserModel getItem(int position) {
            return users.get(position);
        }

        @Override
        public long getItemId(int position) {
            return position;
        }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            FrameLayout wrapper;
            LegacyUserCardView card;
            if (convertView instanceof FrameLayout
                    && ((FrameLayout) convertView).getChildCount() == 1
                    && ((FrameLayout) convertView).getChildAt(0) instanceof LegacyUserCardView) {
                wrapper = (FrameLayout) convertView;
                card = (LegacyUserCardView) wrapper.getChildAt(0);
            } else {
                wrapper = new FrameLayout(activity);
                wrapper.setPadding(0, 0, 0, dp(16));
                card = new LegacyUserCardView(activity, theme, UserSearchPage.this);
                wrapper.addView(card, new FrameLayout.LayoutParams(-1, -2));
            }
            card.bind(theme, users.get(position));
            return wrapper;
        }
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
        List<UserModel> snapshot = adapter != null
                ? new ArrayList<UserModel>(adapter.users) : new ArrayList<UserModel>();
        buildContent();
        if (editText != null && typed != null && !typed.equals(editText.getText().toString())) {
            editText.setText(typed);
            editText.setSelection(typed.length());
        }
        updateClearState();
        if (adapter != null) adapter.setUsers(snapshot);
        if (wasLoading && loadingBox != null) {
            loadingBox.setVisibility(View.VISIBLE);
        } else if (emptyBox != null) {
            emptyBox.setVisibility(hasSearched && snapshot.isEmpty() ? View.VISIBLE : View.GONE);
        }
    }

    @Override
    public void onDestroy() {
        destroyed = true;
        suggestionGeneration++;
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
