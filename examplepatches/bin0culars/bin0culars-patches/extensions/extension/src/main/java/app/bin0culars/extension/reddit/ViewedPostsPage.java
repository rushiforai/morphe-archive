package app.bin0culars.extension.reddit;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.text.Editable;
import android.text.InputType;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.text.format.DateUtils;
import android.util.Log;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;
import app.bin0culars.extension.reddit.settings.BinocularsMods;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

@SuppressWarnings("unused")
public final class ViewedPostsPage implements BinocularsMods.CustomRow {

    private static final String TAG = "bin0culars";
    private static final int FILTER_ALL = 0;
    private static final int FILTER_OPENED = 1;
    private static final int FILTER_SCROLLED_PAST = 2;

    public ViewedPostsPage() {}

    @Override
    public String getSummary(Context context) {
        if (context == null) {
            return null;
        }
        String summary = NavigationBarEditorDialog.getString(context, "bin0culars_viewed_posts_page_summary");
        return summary.isEmpty() ? null : summary;
    }

    @Override
    public void open(Context context, Runnable onChanged) {
        if (context == null) {
            return;
        }
        Dialog dialog = new Dialog(context, android.R.style.Theme_DeviceDefault_DayNight);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        Context dialogContext = dialog.getContext();

        int textColorPrimary = NavigationBarEditorDialog.resolveColor(
                dialogContext, android.R.attr.textColorPrimary);
        if (textColorPrimary == 0) {
            textColorPrimary = 0xFF000000;
        }
        int textColorSecondary = NavigationBarEditorDialog.resolveColor(
                dialogContext, android.R.attr.textColorSecondary);
        if (textColorSecondary == 0) {
            textColorSecondary = textColorPrimary;
        }
        int colorAccent = NavigationBarEditorDialog.resolveColor(
                dialogContext, android.R.attr.colorAccent);
        if (colorAccent == 0) {
            colorAccent = textColorPrimary;
        }
        int colorBackground = NavigationBarEditorDialog.resolveColor(
                dialogContext, android.R.attr.colorBackground);
        if (colorBackground == 0) {
            colorBackground = NavigationBarEditorDialog.resolveColor(
                    dialogContext, android.R.attr.windowBackground);
        }

        LinearLayout rootLayout = new LinearLayout(dialogContext);
        rootLayout.setLayoutParams(new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT));
        rootLayout.setOrientation(LinearLayout.VERTICAL);
        if (colorBackground != 0) {
            rootLayout.setBackgroundColor(colorBackground);
        }
        rootLayout.setFitsSystemWindows(true);
        // Keep initial focus off the search field so the soft keyboard stays hidden.
        rootLayout.setFocusableInTouchMode(true);
        rootLayout.requestFocus();

        PageState pageState = new PageState(
                dialogContext,
                dialog,
                rootLayout,
                textColorPrimary,
                textColorSecondary,
                colorAccent);

        rootLayout.addView(buildTopBar(pageState));
        rootLayout.addView(buildSearchBar(pageState));
        rootLayout.addView(buildFilterRow(pageState));
        rootLayout.addView(buildContentArea(pageState));

        dialog.setContentView(rootLayout);
        Window window = dialog.getWindow();
        if (window != null) {
            window.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
            window.setSoftInputMode(
                    WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_HIDDEN
                            | WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
        }
        dialog.show();
        if (window != null) {
            window.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
        }

        ViewedPosts.loadPosts(posts -> {
            if (!dialog.isShowing()) {
                return;
            }
            pageState.setLoadedPosts(posts);
        });
    }

    private static View buildTopBar(PageState state) {
        Context context = state.context;
        LinearLayout topBar = new LinearLayout(context);
        topBar.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                NavigationBarEditorDialog.dp(context, 56)));
        topBar.setOrientation(LinearLayout.HORIZONTAL);
        topBar.setGravity(Gravity.CENTER_VERTICAL);
        topBar.setPaddingRelative(
                NavigationBarEditorDialog.dp(context, 4),
                0,
                NavigationBarEditorDialog.dp(context, 4),
                0);

        int iconPad = NavigationBarEditorDialog.dp(context, 12);
        ImageButton backButton = new ImageButton(context);
        backButton.setLayoutParams(new LinearLayout.LayoutParams(
                NavigationBarEditorDialog.dp(context, 48),
                NavigationBarEditorDialog.dp(context, 48)));
        backButton.setContentDescription(NavigationBarEditorDialog.getString(context, "bin0culars_back"));
        backButton.setScaleType(ImageView.ScaleType.FIT_CENTER);
        backButton.setPadding(iconPad, iconPad, iconPad, iconPad);

        int backResId = resolveBackIcon(context);
        if (backResId != 0) {
            backButton.setImageResource(backResId);
        }
        backButton.setColorFilter(state.textColorPrimary);
        applySelectableBackground(context, backButton, android.R.attr.selectableItemBackgroundBorderless);
        backButton.setOnClickListener(v -> state.dialog.dismiss());
        topBar.addView(backButton);

        TextView titleView = new TextView(context);
        LinearLayout.LayoutParams titleParams = new LinearLayout.LayoutParams(
                0,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                1f);
        titleParams.setMarginStart(NavigationBarEditorDialog.dp(context, 8));
        titleView.setLayoutParams(titleParams);
        titleView.setText(NavigationBarEditorDialog.getString(context, "bin0culars_viewed_posts_page_title"));
        titleView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 20);
        titleView.setTypeface(Typeface.DEFAULT_BOLD);
        titleView.setSingleLine(true);
        titleView.setEllipsize(TextUtils.TruncateAt.END);
        titleView.setTextColor(state.textColorPrimary);
        topBar.addView(titleView);

        Button clearAllButton = new Button(context, null, android.R.attr.borderlessButtonStyle);
        clearAllButton.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        String clearAllText = NavigationBarEditorDialog.getString(context, "bin0culars_viewed_posts_clear_all");
        clearAllButton.setText(clearAllText);
        clearAllButton.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        clearAllButton.setAllCaps(false);
        clearAllButton.setMinimumHeight(NavigationBarEditorDialog.dp(context, 48));
        clearAllButton.setMinimumWidth(0);
        clearAllButton.setPaddingRelative(
                NavigationBarEditorDialog.dp(context, 12),
                0,
                NavigationBarEditorDialog.dp(context, 12),
                0);
        clearAllButton.setTextColor(state.colorAccent);
        clearAllButton.setVisibility(View.GONE);
        clearAllButton.setOnClickListener(v -> confirmClearAll(state, clearAllText));
        state.clearAllButton = clearAllButton;
        topBar.addView(clearAllButton);

        return topBar;
    }

    private static void confirmClearAll(PageState state, String clearAllText) {
        Context context = state.context;
        new AlertDialog.Builder(context)
                .setTitle(NavigationBarEditorDialog.getString(context, "bin0culars_viewed_posts_clear_title"))
                .setMessage(NavigationBarEditorDialog.getString(context, "bin0culars_viewed_posts_clear_message"))
                .setPositiveButton(clearAllText, (d, which) -> {
                    ViewedPosts.clear();
                    state.clearAllPosts();
                })
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }

    private static View buildSearchBar(PageState state) {
        Context context = state.context;
        LinearLayout searchContainer = new LinearLayout(context);
        LinearLayout.LayoutParams containerParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        int sideMargin = NavigationBarEditorDialog.dp(context, 16);
        containerParams.setMargins(
                sideMargin,
                NavigationBarEditorDialog.dp(context, 4),
                sideMargin,
                NavigationBarEditorDialog.dp(context, 8));
        containerParams.setMarginStart(sideMargin);
        containerParams.setMarginEnd(sideMargin);
        searchContainer.setLayoutParams(containerParams);
        searchContainer.setOrientation(LinearLayout.HORIZONTAL);
        searchContainer.setGravity(Gravity.CENTER_VERTICAL);
        searchContainer.setPaddingRelative(
                NavigationBarEditorDialog.dp(context, 12),
                0,
                NavigationBarEditorDialog.dp(context, 4),
                0);

        GradientDrawable bg = new GradientDrawable();
        bg.setShape(GradientDrawable.RECTANGLE);
        bg.setCornerRadius(NavigationBarEditorDialog.dp(context, 12));
        bg.setColor(withAlpha(state.textColorPrimary, 20));
        searchContainer.setBackground(bg);

        EditText searchInput = new EditText(context);
        searchInput.setLayoutParams(new LinearLayout.LayoutParams(
                0,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                1f));
        searchInput.setBackground(null);
        searchInput.setPaddingRelative(
                NavigationBarEditorDialog.dp(context, 4),
                NavigationBarEditorDialog.dp(context, 10),
                NavigationBarEditorDialog.dp(context, 4),
                NavigationBarEditorDialog.dp(context, 10));
        searchInput.setHint(NavigationBarEditorDialog.getString(context, "bin0culars_viewed_posts_search_hint"));
        searchInput.setSingleLine(true);
        searchInput.setImeOptions(EditorInfo.IME_ACTION_SEARCH);
        searchInput.setInputType(InputType.TYPE_CLASS_TEXT);
        searchInput.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        searchInput.setTextColor(state.textColorPrimary);
        searchInput.setHintTextColor(state.textColorSecondary);

        ImageButton clearButton = new ImageButton(context);
        clearButton.setLayoutParams(new LinearLayout.LayoutParams(
                NavigationBarEditorDialog.dp(context, 40),
                NavigationBarEditorDialog.dp(context, 40)));
        int clearPad = NavigationBarEditorDialog.dp(context, 10);
        clearButton.setPadding(clearPad, clearPad, clearPad, clearPad);
        clearButton.setScaleType(ImageView.ScaleType.FIT_CENTER);
        clearButton.setContentDescription(
                NavigationBarEditorDialog.getString(context, "bin0culars_viewed_posts_clear_search"));
        int closeResId = context.getResources().getIdentifier("icon_close", "drawable", context.getPackageName());
        clearButton.setImageResource(closeResId != 0 ? closeResId : android.R.drawable.ic_menu_close_clear_cancel);
        clearButton.setColorFilter(state.textColorSecondary);
        applySelectableBackground(context, clearButton, android.R.attr.selectableItemBackgroundBorderless);
        clearButton.setVisibility(View.GONE);
        clearButton.setOnClickListener(v -> searchInput.setText(""));

        searchInput.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {}

            @Override
            public void afterTextChanged(Editable s) {
                clearButton.setVisibility(s.length() > 0 ? View.VISIBLE : View.GONE);
                state.setQuery(s.toString());
            }
        });
        searchInput.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEARCH
                    || (event != null
                            && event.getKeyCode() == KeyEvent.KEYCODE_ENTER
                            && event.getAction() == KeyEvent.ACTION_DOWN)) {
                hideKeyboard(state.context, searchInput, state.rootLayout);
                return true;
            }
            return false;
        });

        searchContainer.addView(searchInput);
        searchContainer.addView(clearButton);
        return searchContainer;
    }

    private static View buildFilterRow(PageState state) {
        Context context = state.context;
        HorizontalScrollView scroll = new HorizontalScrollView(context);
        scroll.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        scroll.setHorizontalScrollBarEnabled(false);
        scroll.setOverScrollMode(View.OVER_SCROLL_NEVER);

        LinearLayout row = new LinearLayout(context);
        row.setLayoutParams(new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPaddingRelative(
                NavigationBarEditorDialog.dp(context, 16),
                0,
                NavigationBarEditorDialog.dp(context, 16),
                NavigationBarEditorDialog.dp(context, 8));

        state.filterAll = buildFilterPill(
                state,
                FILTER_ALL,
                NavigationBarEditorDialog.getString(context, "bin0culars_viewed_posts_filter_all"),
                true);
        state.filterOpened = buildFilterPill(
                state,
                FILTER_OPENED,
                NavigationBarEditorDialog.getString(context, "bin0culars_viewed_posts_opened"),
                true);
        state.filterScrolled = buildFilterPill(
                state,
                FILTER_SCROLLED_PAST,
                NavigationBarEditorDialog.getString(context, "bin0culars_viewed_posts_scrolled_past"),
                false);

        row.addView(state.filterAll);
        row.addView(state.filterOpened);
        row.addView(state.filterScrolled);
        state.updateFilterPills();

        scroll.addView(row);
        return scroll;
    }

    private static TextView buildFilterPill(
            PageState state,
            int filterMode,
            String label,
            boolean addEndMargin) {
        Context context = state.context;
        TextView pill = new TextView(context);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        if (addEndMargin) {
            params.setMarginEnd(NavigationBarEditorDialog.dp(context, 8));
        }
        pill.setLayoutParams(params);
        pill.setText(label);
        pill.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        pill.setSingleLine(true);
        pill.setGravity(Gravity.CENTER);
        pill.setMinHeight(NavigationBarEditorDialog.dp(context, 32));
        pill.setPaddingRelative(
                NavigationBarEditorDialog.dp(context, 14),
                NavigationBarEditorDialog.dp(context, 6),
                NavigationBarEditorDialog.dp(context, 14),
                NavigationBarEditorDialog.dp(context, 6));
        pill.setOnClickListener(v -> state.setFilterMode(filterMode));
        return pill;
    }

    private static View buildContentArea(PageState state) {
        Context context = state.context;
        FrameLayout content = new FrameLayout(context);
        content.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                0,
                1f));

        ListView listView = new ListView(context);
        listView.setLayoutParams(new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT));
        listView.setDivider(null);
        listView.setDividerHeight(0);
        listView.setSelector(android.R.color.transparent);
        listView.setVisibility(View.GONE);
        listView.setAdapter(state.adapter);
        listView.setOnItemClickListener((parent, view, position, id) -> {
            ViewedPosts.Post post = state.adapter.getItem(position);
            if (post != null) {
                openPost(context, state.dialog, post);
            }
        });
        state.listView = listView;

        TextView emptyView = new TextView(context);
        FrameLayout.LayoutParams emptyParams = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                Gravity.CENTER);
        emptyView.setLayoutParams(emptyParams);
        emptyView.setGravity(Gravity.CENTER);
        int pad = NavigationBarEditorDialog.dp(context, 24);
        emptyView.setPadding(pad, pad, pad, pad);
        emptyView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        emptyView.setTextColor(state.textColorSecondary);
        emptyView.setVisibility(View.GONE);
        state.emptyView = emptyView;

        content.addView(listView);
        content.addView(emptyView);
        return content;
    }

    private static void openPost(Context context, Dialog dialog, ViewedPosts.Post post) {
        if (dialog.isShowing()) {
            dialog.dismiss();
        }
        BinocularsMods.dismissSettings();
        String normId = ViewedPosts.normaliseId(post.id);
        if (normId == null || normId.isEmpty()) {
            return;
        }
        try {
            Activity activity = findActivity(context);
            Context launchContext = activity != null ? activity : context;
            Intent intent = new Intent(
                    Intent.ACTION_VIEW,
                    Uri.parse("https://www.reddit.com/comments/" + Uri.encode(normId)));
            intent.setPackage(launchContext.getPackageName());
            if (activity == null) {
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            }
            launchContext.startActivity(intent);
        } catch (Throwable t) {
            Log.e(TAG, "Failed to open post: " + normId, t);
        }
    }

    private static Activity findActivity(Context context) {
        Context current = context;
        while (current instanceof ContextWrapper) {
            if (current instanceof Activity) {
                return (Activity) current;
            }
            Context base = ((ContextWrapper) current).getBaseContext();
            if (base == current) {
                break;
            }
            current = base;
        }
        return null;
    }

    private static int resolveBackIcon(Context context) {
        int resId = context.getResources().getIdentifier("icon_arrow_back", "drawable", context.getPackageName());
        if (resId == 0) {
            TypedValue tv = new TypedValue();
            if (context.getTheme().resolveAttribute(android.R.attr.homeAsUpIndicator, tv, true)) {
                resId = tv.resourceId;
            }
        }
        if (resId == 0) {
            resId = context.getResources().getIdentifier("ic_arrow_back", "drawable", "android");
        }
        if (resId == 0) {
            resId = context.getResources().getIdentifier("action_bar_up_indicator", "drawable", "android");
        }
        return resId;
    }

    private static int resolveAttributeRes(Context context, int attr) {
        TypedValue tv = new TypedValue();
        if (context.getTheme().resolveAttribute(attr, tv, true)) {
            return tv.resourceId;
        }
        return 0;
    }

    private static void applySelectableBackground(Context context, View view, int attr) {
        int resId = resolveAttributeRes(context, attr);
        if (resId != 0) {
            view.setBackgroundResource(resId);
        } else {
            view.setBackground(null);
        }
    }

    private static void hideKeyboard(Context context, EditText input, View fallbackFocus) {
        InputMethodManager imm = (InputMethodManager) context.getSystemService(Context.INPUT_METHOD_SERVICE);
        if (imm != null) {
            imm.hideSoftInputFromWindow(input.getWindowToken(), 0);
        }
        input.clearFocus();
        fallbackFocus.requestFocus();
    }

    private static int withAlpha(int color, int alpha) {
        return Color.argb(alpha, Color.red(color), Color.green(color), Color.blue(color));
    }

    private static final class PageState {
        final Context context;
        final Dialog dialog;
        final View rootLayout;
        final int textColorPrimary;
        final int textColorSecondary;
        final int colorAccent;
        final List<ViewedPosts.Post> allPosts = new ArrayList<>();
        final List<ViewedPosts.Post> filteredPosts = new ArrayList<>();
        final PostAdapter adapter;

        Button clearAllButton;
        TextView filterAll;
        TextView filterOpened;
        TextView filterScrolled;
        ListView listView;
        TextView emptyView;

        int filterMode = FILTER_ALL;
        String query = "";
        boolean loaded;

        PageState(
                Context context,
                Dialog dialog,
                View rootLayout,
                int textColorPrimary,
                int textColorSecondary,
                int colorAccent) {
            this.context = context;
            this.dialog = dialog;
            this.rootLayout = rootLayout;
            this.textColorPrimary = textColorPrimary;
            this.textColorSecondary = textColorSecondary;
            this.colorAccent = colorAccent;
            this.adapter = new PostAdapter(this);
        }

        void setLoadedPosts(List<ViewedPosts.Post> posts) {
            loaded = true;
            allPosts.clear();
            if (posts != null) {
                allPosts.addAll(posts);
            }
            applyFilters();
        }

        void clearAllPosts() {
            loaded = true;
            allPosts.clear();
            applyFilters();
        }

        void removePost(ViewedPosts.Post post) {
            ViewedPosts.remove(post.id);
            allPosts.remove(post);
            applyFilters();
        }

        void setFilterMode(int mode) {
            if (filterMode == mode) {
                return;
            }
            filterMode = mode;
            updateFilterPills();
            applyFilters();
        }

        void setQuery(String text) {
            query = text != null ? text : "";
            applyFilters();
        }

        void updateFilterPills() {
            stylePill(filterAll, filterMode == FILTER_ALL);
            stylePill(filterOpened, filterMode == FILTER_OPENED);
            stylePill(filterScrolled, filterMode == FILTER_SCROLLED_PAST);
        }

        private void stylePill(TextView pill, boolean selected) {
            pill.setSelected(selected);
            GradientDrawable bg = new GradientDrawable();
            bg.setShape(GradientDrawable.RECTANGLE);
            bg.setCornerRadius(NavigationBarEditorDialog.dp(context, 100));
            if (selected) {
                bg.setColor(withAlpha(colorAccent, 40));
                pill.setTextColor(colorAccent);
                pill.setTypeface(Typeface.DEFAULT_BOLD);
            } else {
                bg.setColor(Color.TRANSPARENT);
                bg.setStroke(NavigationBarEditorDialog.dp(context, 1), withAlpha(textColorSecondary, 64));
                pill.setTextColor(textColorSecondary);
                pill.setTypeface(Typeface.DEFAULT);
            }
            pill.setBackground(bg);
        }

        void applyFilters() {
            filteredPosts.clear();
            String trimmed = query.trim().toLowerCase(Locale.ROOT);
            String[] words = trimmed.isEmpty() ? null : trimmed.split("\\s+");

            for (ViewedPosts.Post post : allPosts) {
                if (filterMode == FILTER_OPENED && !post.opened) {
                    continue;
                }
                if (filterMode == FILTER_SCROLLED_PAST && post.opened) {
                    continue;
                }
                if (words != null && !matchesAllWords(post, words)) {
                    continue;
                }
                filteredPosts.add(post);
            }

            adapter.notifyDataSetChanged();
            updateVisibility();
        }

        private static boolean matchesAllWords(ViewedPosts.Post post, String[] words) {
            String title = post.title != null ? post.title.toLowerCase(Locale.ROOT) : "";
            String community = post.community != null ? post.community.toLowerCase(Locale.ROOT) : "";
            for (String word : words) {
                if (word.isEmpty()) {
                    continue;
                }
                if (!title.contains(word) && !community.contains(word)) {
                    return false;
                }
            }
            return true;
        }

        private void updateVisibility() {
            if (!loaded) {
                return;
            }
            clearAllButton.setVisibility(allPosts.isEmpty() ? View.GONE : View.VISIBLE);
            if (allPosts.isEmpty()) {
                listView.setVisibility(View.GONE);
                emptyView.setVisibility(View.VISIBLE);
                String key = ViewedPosts.isActive()
                        ? "bin0culars_viewed_posts_empty_active"
                        : "bin0culars_viewed_posts_empty_inactive";
                emptyView.setText(NavigationBarEditorDialog.getString(context, key));
            } else if (filteredPosts.isEmpty()) {
                listView.setVisibility(View.GONE);
                emptyView.setVisibility(View.VISIBLE);
                emptyView.setText(NavigationBarEditorDialog.getString(
                        context, "bin0culars_viewed_posts_nothing_found"));
            } else {
                emptyView.setVisibility(View.GONE);
                listView.setVisibility(View.VISIBLE);
            }
        }
    }

    private static final class RowHolder {
        final TextView titleView;
        final TextView metaView;
        final TextView removeButton;

        RowHolder(TextView titleView, TextView metaView, TextView removeButton) {
            this.titleView = titleView;
            this.metaView = metaView;
            this.removeButton = removeButton;
        }
    }

    private static final class PostAdapter extends BaseAdapter {
        private final PageState state;
        private final int selectableBgRes;
        private final int borderlessBgRes;
        private final String openedLabel;
        private final String scrolledLabel;
        private final String removeDesc;
        private final String justNowLabel;

        PostAdapter(PageState state) {
            this.state = state;
            this.selectableBgRes = resolveAttributeRes(state.context, android.R.attr.selectableItemBackground);
            this.borderlessBgRes = resolveAttributeRes(
                    state.context, android.R.attr.selectableItemBackgroundBorderless);
            this.openedLabel = NavigationBarEditorDialog.getString(
                    state.context, "bin0culars_viewed_posts_opened");
            this.scrolledLabel = NavigationBarEditorDialog.getString(
                    state.context, "bin0culars_viewed_posts_scrolled_past");
            this.removeDesc = NavigationBarEditorDialog.getString(
                    state.context, "bin0culars_viewed_posts_remove");
            this.justNowLabel = NavigationBarEditorDialog.getString(
                    state.context, "bin0culars_viewed_posts_just_now");
        }

        @Override
        public int getCount() {
            return state.filteredPosts.size();
        }

        @Override
        public ViewedPosts.Post getItem(int position) {
            if (position < 0 || position >= state.filteredPosts.size()) {
                return null;
            }
            return state.filteredPosts.get(position);
        }

        @Override
        public long getItemId(int position) {
            return position;
        }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            RowHolder holder;
            if (convertView == null) {
                Context context = state.context;
                LinearLayout row = new LinearLayout(context);
                row.setOrientation(LinearLayout.HORIZONTAL);
                row.setGravity(Gravity.CENTER_VERTICAL);
                row.setMinimumHeight(NavigationBarEditorDialog.dp(context, 56));
                row.setPaddingRelative(
                        NavigationBarEditorDialog.dp(context, 16),
                        NavigationBarEditorDialog.dp(context, 10),
                        NavigationBarEditorDialog.dp(context, 8),
                        NavigationBarEditorDialog.dp(context, 10));
                if (selectableBgRes != 0) {
                    row.setBackgroundResource(selectableBgRes);
                }

                LinearLayout textColumn = new LinearLayout(context);
                textColumn.setOrientation(LinearLayout.VERTICAL);
                LinearLayout.LayoutParams textParams = new LinearLayout.LayoutParams(
                        0,
                        ViewGroup.LayoutParams.WRAP_CONTENT,
                        1f);
                textParams.setMarginEnd(NavigationBarEditorDialog.dp(context, 8));

                TextView titleView = new TextView(context);
                titleView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
                titleView.setTextColor(state.textColorPrimary);
                titleView.setMaxLines(2);
                titleView.setEllipsize(TextUtils.TruncateAt.END);
                textColumn.addView(titleView);

                TextView metaView = new TextView(context);
                LinearLayout.LayoutParams metaParams = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT);
                metaParams.topMargin = NavigationBarEditorDialog.dp(context, 2);
                metaView.setLayoutParams(metaParams);
                metaView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
                metaView.setTextColor(state.textColorSecondary);
                metaView.setSingleLine(true);
                metaView.setEllipsize(TextUtils.TruncateAt.END);
                textColumn.addView(metaView);

                row.addView(textColumn, textParams);

                TextView removeButton = new TextView(context);
                removeButton.setText("\u00D7");
                removeButton.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18);
                removeButton.setTextColor(state.textColorSecondary);
                removeButton.setGravity(Gravity.CENTER);
                removeButton.setContentDescription(removeDesc);
                removeButton.setFocusable(false);
                removeButton.setFocusableInTouchMode(false);
                int btnSize = NavigationBarEditorDialog.dp(context, 40);
                removeButton.setLayoutParams(new LinearLayout.LayoutParams(btnSize, btnSize));
                if (borderlessBgRes != 0) {
                    removeButton.setBackgroundResource(borderlessBgRes);
                }
                removeButton.setOnClickListener(v -> {
                    Object tag = v.getTag();
                    if (tag instanceof ViewedPosts.Post) {
                        state.removePost((ViewedPosts.Post) tag);
                    }
                });
                row.addView(removeButton);

                holder = new RowHolder(titleView, metaView, removeButton);
                row.setTag(holder);
                convertView = row;
            } else {
                holder = (RowHolder) convertView.getTag();
            }

            ViewedPosts.Post post = getItem(position);
            if (post != null) {
                holder.titleView.setText(post.title);
                String stateLabel = post.opened ? openedLabel : scrolledLabel;
                long now = System.currentTimeMillis();
                CharSequence relTime = now - post.time < DateUtils.MINUTE_IN_MILLIS
                        ? justNowLabel
                        : DateUtils.getRelativeTimeSpanString(
                                post.time,
                                now,
                                DateUtils.MINUTE_IN_MILLIS,
                                DateUtils.FORMAT_ABBREV_RELATIVE);
                String meta = !post.community.isEmpty()
                        ? post.community + " \u00B7 " + stateLabel + " \u00B7 " + relTime
                        : stateLabel + " \u00B7 " + relTime;
                holder.metaView.setText(meta);
                holder.removeButton.setTag(post);
            }
            return convertView;
        }
    }
}
