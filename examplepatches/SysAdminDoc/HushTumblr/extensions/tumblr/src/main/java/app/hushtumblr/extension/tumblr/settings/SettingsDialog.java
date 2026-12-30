/*
 * Forked from https://github.com/SysAdminDoc/HushPinterest at debdac4 (GPL-3.0),
 * modified for HushTumblr (Tumblr), 2026.
 *
 * Settings look ported from https://github.com/SysAdminDoc/HushGram at ba0a3f1 (GPL-3.0),
 * modified for HushTumblr (Tumblr), 2026.
 *
 * Forked from https://github.com/SysAdminDoc/HushTelegram at 8c54a1d (GPL-3.0),
 * modified for HushPinterest (Pinterest), 2026.
 *
 * Forked from https://github.com/SysAdminDoc/HushThreads at b141524 (GPL-3.0),
 * modified for HushTelegram (Telegram), 2026.
 *
 * Forked from https://github.com/SysAdminDoc/Hushfacebook at c15d4f79 (GPL-3.0),
 * modified for HushThreads (Threads), 2026.
 *
 * Copyright 2026 Hushfacebook contributors
 * https://github.com/SysAdminDoc/Hushfacebook
 *
 * Built on SysAdminDoc/hushfeed (GPL-3.0).
 */
package app.hushtumblr.extension.tumblr.settings;

import android.app.Dialog;
import android.app.DialogFragment;
import android.app.Fragment;
import android.app.FragmentManager;
import android.content.Context;
import android.graphics.Typeface;
import android.os.Build;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.text.TextUtils;
import android.text.InputType;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowInsets;
import android.view.accessibility.AccessibilityNodeInfo;
import android.view.accessibility.AccessibilityEvent;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.annotation.Nullable;

import app.hushtumblr.extension.shared.L10n;
import app.hushtumblr.extension.shared.Logger;

/**
 * The HushTumblr screen: a full screen, black dialog with a title bar and the preference list.
 * It is a framework dialog fragment, so it needs no activity of its own and Back closes it.
 */
@SuppressWarnings("deprecation") // Framework fragments are what the shared preference code builds on.
public final class SettingsDialog extends DialogFragment {
    /**
     * The preference list's container. Fixed, because the child manager saves the page with this
     * id and puts it back into a view with the same id after rotation or process recreation. A
     * fresh View.generateViewId() on each onCreateView left the restored page no container.
     * Outside both the generated-id range and aapt's 0x7f ids, and nothing else in this dialog
     * carries an id.
     */
    static final int CONTAINER_ID = 0x48464301;
    static final String MOUNT_ERROR = "hushtumblr_mount_error";
    static final String MOUNT_RETRY = "hushtumblr_mount_retry";
    static final String MOUNT_BACK = "hushtumblr_mount_back";
    private static final String MOUNT_FAILED_STATE = "hushtumblr_mount_failed";
    private static final String REPLACE_CHILD_STATE = "hushtumblr_replace_failed_child";
    private static final String PAGE_TITLE_STATE = "hushtumblr_page_title";
    private static final String PAGE_SUBTITLE_STATE = "hushtumblr_page_subtitle";
    private static final String PAGE_HOME_STATE = "hushtumblr_page_home";
    private static final String PAGE_QUERY_STATE = "hushtumblr_page_query";
    private static final String PAGE_RESULTS_STATE = "hushtumblr_page_results";
    private static final String SEARCH_FOCUS_STATE = "hushtumblr_search_focus";
    private static final String SEARCH_START_STATE = "hushtumblr_search_start";
    private static final String SEARCH_END_STATE = "hushtumblr_search_end";
    private static final String SEARCH_OPEN_STATE = "hushtumblr_search_open";
    /** The argument naming the page the screen opens on: a route of {@link SettingsNavigation}. */
    static final String START_PAGE = "hushtumblr_start_page";

    /** Thrown once before mounting, so a test reaches recovery even when no child exists. */
    static volatile RuntimeException failNextMount;

    /** Tags on the shell's own parts, which tests and the device check find them by. */
    static final String HEADER = "hushtumblr_header";
    static final String PAGE_NAME = "hushtumblr_page_name";
    static final String SEARCH_TITLE = "hushtumblr_search_title";
    static final String SEARCH_BUTTON = "hushtumblr_search_button";
    static final String RISK_NOTICE = "hushtumblr_risk_notice";
    static final String RISK_NOTICE_DISMISS = "hushtumblr_risk_notice_dismiss";
    static final String RISK_SEE_THEM = "hushtumblr_risk_see_them";
    static final String CHIPS = "hushtumblr_chips";
    static final String CHIPS_EDGE = "hushtumblr_chips_edge";
    static final String UNDO_BAR = "hushtumblr_undo_bar";
    static final String UNDO_ACTION = "hushtumblr_undo_action";
    static final String RESTART_BAR = "hushtumblr_restart_bar";
    /** How long Undo stays when the phone asks for no longer. */
    static final int UNDO_MS = 8000;
    /** The header and the notice take at most this share of the screen's height. */
    private static final float HEADER_SHARE = 0.45f;

    /** The app's name in the bar, beside the logo, on the main page. */
    private TextView pageTitle;
    private LinearLayout titleBar;
    /** The logo and the name in the bar beside Back, on the main page only. */
    private LinearLayout brand;
    private ImageView brandLogo;
    /** A category's name in the bar beside Back, on its page. */
    private TextView pageName;
    /** "Search settings" in the bar while a search is typed. */
    private TextView searchTitle;
    /** At the bar's end on every page: opens the search field, which folds away until then. */
    private ImageButton searchButton;
    /** Whether the bar's search button opened the field, which stays open while it has words. */
    private boolean searchOpened;
    /** The notice, which scrolls when large text makes it tall. */
    private ScrollView headerScroll;
    private LinearLayout riskNotice;
    /** The notice's See them, while the build has a switch with a red ! for it to find. */
    private TextView seeThem;
    private ImageButton backButton;
    /** The category chips on a category's page, pinned over its rows, and the line under them. */
    private android.widget.HorizontalScrollView chips;
    private View chipsEdge;
    private LinearLayout undoBar;
    private TextView undoMessage;
    private Runnable undoAction;
    private final Runnable undoExpired = this::hideUndo;
    private Button restartBar;
    private boolean restartShown;
    private boolean compactHeader;
    private int forcedCompactWidth = -1;
    private int forcedCompactHeight;
    private float forcedCompactFontScale;
    private LinearLayout searchBox;
    private EditText search;
    private TextView results;
    private int found;
    private final Runnable showFound = () -> {
        String count = L10n.quantity(results.getContext(), found, "%1$d setting found", "%1$d settings found", found);
        results.setVisibility(View.VISIBLE);
        if (!count.contentEquals(results.getText())) results.setText(count);
    };
    private boolean settingSearch;
    /** True while a search the user typed (or cleared) is being shown, so it keeps the keyboard. */
    private boolean typing;
    /**
     * Search had focus when the screen last stopped, with its caret here: a rotation or a trip to
     * another app rebuilds or hides the dialog, and hiding it takes focus from every field in it.
     */
    private boolean searchFocusPending;
    private int searchStart;
    private int searchEnd;
    private FrameLayout container;
    private ScrollView recovery;
    private boolean mountFailed;
    private boolean replaceFailedChild;
    private boolean retryScheduled;
    private CharSequence mountedTitle = "HushTumblr";
    private CharSequence mountedSubtitle;
    private boolean mountedHome = true;
    private String mountedQuery = "";
    private boolean riskNoticeDismissed;
    private int mountedResults = -1;
    private final Runnable retryMount = () -> {
        retryScheduled = false;
        if (!isAdded() || getView() == null || getDialog() == null || !getDialog().isShowing()) return;
        mountPage(true);
    };

    /**
     * The screen, opening on [page] when nothing saved says otherwise: the page a restart from the
     * green button left. Null or empty opens the first page.
     */
    static SettingsDialog onPage(@Nullable String page) {
        SettingsDialog dialog = new SettingsDialog();
        if (page != null && !page.isEmpty()) {
            Bundle arguments = new Bundle();
            arguments.putString(START_PAGE, page);
            dialog.setArguments(arguments);
        }
        return dialog;
    }

    /** The page this screen was asked to open on, or "" for the first page. */
    String startPage() {
        Bundle arguments = getArguments();
        return arguments == null ? "" : arguments.getString(START_PAGE, "");
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setStyle(STYLE_NO_TITLE, ScreenColors.THEME);
        if (savedInstanceState != null) {
            mountFailed = savedInstanceState.getBoolean(MOUNT_FAILED_STATE);
            replaceFailedChild = savedInstanceState.getBoolean(REPLACE_CHILD_STATE);
            mountedTitle = savedInstanceState.getCharSequence(PAGE_TITLE_STATE, "HushTumblr");
            mountedSubtitle = savedInstanceState.getCharSequence(PAGE_SUBTITLE_STATE);
            mountedHome = savedInstanceState.getBoolean(PAGE_HOME_STATE);
            mountedQuery = savedInstanceState.getString(PAGE_QUERY_STATE, "");
            mountedResults = savedInstanceState.getInt(PAGE_RESULTS_STATE, -1);
            searchFocusPending = savedInstanceState.getBoolean(SEARCH_FOCUS_STATE);
            searchStart = savedInstanceState.getInt(SEARCH_START_STATE);
            searchEnd = savedInstanceState.getInt(SEARCH_END_STATE);
            searchOpened = savedInstanceState.getBoolean(SEARCH_OPEN_STATE);
        }
    }

    @Override
    public Dialog onCreateDialog(Bundle savedInstanceState) {
        // What the framework's own onCreateDialog builds, with Back first taking the list back to
        // where it was before a section jump. Dialog's back callback on Android 13 and newer ends
        // in onBackPressed as well, so this covers the gesture and the key alike.
        Dialog dialog = new Dialog(HushTumblrPreferenceFragment.themed(getActivity()), getTheme()) {
            @Override
            public void dismiss() {
                try {
                    if (SettingsDialog.this.isAdded() && SettingsDialog.this.getActivity() != null) {
                        HushTumblrPreferenceFragment page = page();
                        if (page != null) page.closeOwnedDialogs();
                    }
                } finally {
                    super.dismiss();
                }
            }

            @Override
            public void onBackPressed() {
                if (back()) return;
                super.onBackPressed();
            }
        };
        Window window = dialog.getWindow();
        if (window != null) {
            window.setBackgroundDrawable(new android.graphics.drawable.ColorDrawable(ScreenColors.DEFAULT.background));
            window.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
            // With three-button navigation Android lays a grey scrim under the buttons; the
            // screen is black edge to edge, so the scrim only shows as a grey band. The scrim and
            // the call to turn it off both came with Android 10.
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) window.setNavigationBarContrastEnforced(false);
            window.setSoftInputMode(android.view.WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
        }
        return dialog;
    }

    /** The settings page this dialog holds, or null before it's attached. */
    @Nullable
    private HushTumblrPreferenceFragment page() {
        Object page = getChildFragmentManager().findFragmentById(CONTAINER_ID);
        return page instanceof HushTumblrPreferenceFragment ? (HushTumblrPreferenceFragment) page : null;
    }

    /**
     * One step of Back inside the screen, false when there's none left and Back closes it: a typed
     * search ends and its field folds, then an open empty field folds, then the page goes back.
     */
    private boolean back() {
        HushTumblrPreferenceFragment page = page();
        if (mountFailed || page == null) return false;
        if (search != null && search.length() > 0) searchOpened = false;
        else if (foldSearch()) return true;
        return page.backFromJump();
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup parent, Bundle savedInstanceState) {
        ScreenColors palette = ScreenColors.DEFAULT;
        Context context = inflater.getContext();
        LinearLayout root = new LinearLayout(context) {
            @Override protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
                int width = MeasureSpec.getSize(widthMeasureSpec) - getPaddingLeft() - getPaddingRight();
                int height = MeasureSpec.getSize(heightMeasureSpec) - getPaddingTop() - getPaddingBottom();
                float fontScale = getResources().getConfiguration().fontScale;
                if (MeasureSpec.getMode(heightMeasureSpec) != MeasureSpec.UNSPECIFIED) {
                    updateHeaderForViewport(width, height, fontScale);
                }
                super.onMeasure(widthMeasureSpec, heightMeasureSpec);
                if (!compactHeader && titleBar != null && container != null
                        && container.getMeasuredHeight() - container.getPaddingTop()
                        - container.getPaddingBottom() < dp(48)) {
                    forcedCompactWidth = width;
                    forcedCompactHeight = height;
                    forcedCompactFontScale = fontScale;
                    compactHeader = true;
                    applyHeaderLayout();
                    super.onMeasure(widthMeasureSpec, heightMeasureSpec);
                }
            }
        };
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(ScreenColors.DEFAULT.background);

        LinearLayout bar = new LinearLayout(context);
        titleBar = bar;
        // Back, then what's on show (the logo and name on the main page, a category's name on its
        // page, "Search settings" while searching), then the search button. Start and end, so a
        // right-to-left language mirrors it.
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setGravity(Gravity.CENTER_VERTICAL);

        ImageButton back = new ImageButton(context);
        backButton = back;
        android.graphics.drawable.Drawable arrow = SettingsIcons.icon(context, SettingsIcons.BACK, palette.title);
        arrow.setBounds(0, 0, dp(24), dp(24));
        arrow.setLayoutDirection(rightToLeft() ? View.LAYOUT_DIRECTION_RTL : View.LAYOUT_DIRECTION_LTR);
        back.setImageDrawable(arrow);
        back.setImageTintList(ScreenColors.dimmedWhenDisabled(palette.title));
        back.setPadding(dp(12), dp(12), dp(12), dp(12));
        // A bare arrow like the search button at the bar's other end: the outlined box it sat in was
        // the one box left in the bar. A key's focus and a pointer still ring it, a touch ripples.
        back.setBackground(palette.bare(back, 10));
        back.setMinimumWidth(dp(48));
        back.setMinimumHeight(dp(48));
        back.setContentDescription(L10n.t(getContext(), "Back"));
        back.setTooltipText(L10n.t(getContext(), "Back"));
        // A screen reader calls it a button, as it would the back arrow of any other screen.
        back.setAccessibilityDelegate(new View.AccessibilityDelegate() {
            @Override
            public void onInitializeAccessibilityNodeInfo(View host, AccessibilityNodeInfo info) {
                super.onInitializeAccessibilityNodeInfo(host, info);
                info.setClassName(Button.class.getName());
            }
        });
        back.setOnClickListener(v -> {
            if (back()) return;
            SettingsEntry.onClosedByUser();
            dismissAllowingStateLoss();
        });
        bar.addView(back, new LinearLayout.LayoutParams(dp(48), dp(48)));

        // One of these three shows at a time: the search's title, a category's name or the brand.
        searchTitle = barText(context, palette);
        searchTitle.setTag(SEARCH_TITLE);
        searchTitle.setText(L10n.t("Search settings"));
        searchTitle.setVisibility(View.GONE);
        bar.addView(searchTitle, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        pageName = barText(context, palette);
        pageName.setTag(PAGE_NAME);
        HushTumblrPreferenceFragment.markHeading(pageName);
        pageName.setVisibility(View.GONE);
        bar.addView(pageName, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        brand = buildBrand(context, palette);
        bar.addView(brand, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        searchButton = buildSearchButton(context, palette);
        bar.addView(searchButton, new LinearLayout.LayoutParams(dp(48), dp(48)));
        root.addView(bar);

        // The notice scrolls inside at most a share of the screen, so large text or a landscape
        // phone still leaves the rows most of it.
        headerScroll = new ScrollView(context) {
            @Override protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
                int room = MeasureSpec.getSize(heightMeasureSpec);
                if (MeasureSpec.getMode(heightMeasureSpec) != MeasureSpec.UNSPECIFIED && room > 0) {
                    heightMeasureSpec = MeasureSpec.makeMeasureSpec(Math.round(room * HEADER_SHARE), MeasureSpec.AT_MOST);
                }
                super.onMeasure(widthMeasureSpec, heightMeasureSpec);
            }
        };
        headerScroll.setVerticalScrollBarEnabled(false);
        LinearLayout top = new LinearLayout(context);
        top.setOrientation(LinearLayout.VERTICAL);
        headerScroll.addView(top, new ScrollView.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));

        riskNotice = buildRiskNotice(context);
        top.addView(riskNotice);
        applyHeaderLayout();
        root.addView(headerScroll, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        buildSearch(root);
        buildChips(root);
        // The bar, the notice, the search field and its count, before the page's own rows are added.
        ScreenColors.startSide(root);

        container = new FrameLayout(context);
        container.setId(CONTAINER_ID);
        root.addView(container, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        undoBar = buildUndoBar(context);
        root.addView(undoBar);
        restartBar = buildRestartBar(context);
        root.addView(restartBar);

        // Tumblr targets a recent API, so its windows are edge to edge: keep the bars off the
        // content.
        root.setOnApplyWindowInsetsListener((view, insets) -> {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                android.graphics.Insets bars = insets.getInsets(WindowInsets.Type.systemBars());
                view.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            } else {
                // Android 10 has no inset types, and these are the same bars there.
                view.setPadding(insets.getSystemWindowInsetLeft(), insets.getSystemWindowInsetTop(),
                        insets.getSystemWindowInsetRight(), insets.getSystemWindowInsetBottom());
            }
            return insets;
        });
        return root;
    }

    private static void keysReachRows(ViewGroup root, boolean keys) {
        root.setDescendantFocusability(keys ? ViewGroup.FOCUS_AFTER_DESCENDANTS : ViewGroup.FOCUS_BEFORE_DESCENDANTS);
    }

    private void buildSearch(LinearLayout root) {
        ScreenColors palette = ScreenColors.DEFAULT;
        Context context = root.getContext();
        searchBox = new LinearLayout(context);
        searchBox.setGravity(Gravity.CENTER_VERTICAL);
        android.graphics.drawable.GradientDrawable surface = new android.graphics.drawable.GradientDrawable();
        surface.setColor(palette.card);
        surface.setCornerRadius(dp(12));
        surface.setStroke(dp(1), palette.switchOff);
        searchBox.setBackground(surface);
        searchBox.setPaddingRelative(dp(16), 0, 0, 0);
        ImageView icon = new ImageView(context);
        icon.setImageDrawable(SettingsIcons.icon(context, SettingsIcons.SEARCH, palette.summary));
        icon.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        searchBox.addView(icon, new LinearLayout.LayoutParams(dp(24), dp(24)));
        search = new EditText(context);
        search.setHint(L10n.t("Search settings"));
        search.setContentDescription(L10n.t("Search settings"));
        search.setSingleLine(true);
        search.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        search.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        search.setImeOptions(android.view.inputmethod.EditorInfo.IME_ACTION_SEARCH);
        // Not a form: an autofill service has nothing to offer here, and the field shows with
        // words already in it when See them fills it.
        search.setImportantForAutofill(View.IMPORTANT_FOR_AUTOFILL_NO);
        search.setBackground(null);
        search.setTextColor(palette.title);
        search.setHintTextColor(palette.hint);
        palette.paintSelection(search);
        search.setOnFocusChangeListener((view, focused) ->
                surface.setStroke(dp(focused ? 2 : 1), focused ? palette.accent : palette.switchOff));
        search.setPaddingRelative(dp(12), dp(12), 0, dp(12));
        search.setMinimumHeight(dp(56));
        searchBox.addView(search, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        android.widget.ImageButton clear = new android.widget.ImageButton(context);
        clear.setImageDrawable(SettingsIcons.icon(context, SettingsIcons.CLOSE, palette.summary));
        clear.setImageTintList(ScreenColors.dimmedWhenDisabled(palette.summary));
        android.graphics.drawable.RippleDrawable clearSurface = palette.interactive(clear, palette.card, 8);
        clearSurface.setLayerInsetRelative(0, dp(4), dp(4), dp(4), dp(4));
        clear.setBackground(clearSurface);
        clear.setPadding(dp(12), dp(12), dp(12), dp(12));
        clear.setContentDescription(L10n.t("Clear search"));
        clear.setTooltipText(L10n.t("Clear search"));
        clear.setVisibility(View.INVISIBLE);
        clear.setOnClickListener(ignored -> search.setText(""));
        searchBox.addView(clear, new LinearLayout.LayoutParams(dp(48), dp(48)));
        search.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence text, int start, int count, int after) { }
            @Override public void onTextChanged(CharSequence text, int start, int before, int count) {
                clear.setVisibility(text.length() == 0 ? View.INVISIBLE : View.VISIBLE);
                if (!settingSearch) mountedQuery = text.toString();
                HushTumblrPreferenceFragment page = page();
                if (settingSearch || page == null || page.navigation == null) return;
                typing = true;
                try {
                    page.navigation.search(text.toString());
                } finally {
                    typing = false;
                }
            }
            @Override public void afterTextChanged(Editable text) { }
        });
        search.setOnEditorActionListener((view, action, event) -> {
            if (action != android.view.inputmethod.EditorInfo.IME_ACTION_SEARCH) return false;
            // Search ends the typing: without the focus, a rotation doesn't hand the field back
            // as if the user were still in it.
            search.clearFocus();
            hideKeyboard();
            return true;
        });
        LinearLayout.LayoutParams layout = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        layout.setMargins(dp(20), 0, dp(20), dp(14));
        root.addView(searchBox, layout);
        // Typed letters alone tell a screen reader nothing about the list below, so the count is
        // spoken from a polite live region, once the typing has settled.
        results = new TextView(context);
        results.setTextColor(palette.summary);
        results.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        results.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
        results.setVisibility(View.GONE);
        LinearLayout.LayoutParams place = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        place.setMarginStart(dp(20));
        place.setMarginEnd(dp(20));
        place.bottomMargin = dp(8);
        root.addView(results, place);
        // A newly opened screen must not steal focus and raise the keyboard.
        root.setFocusableInTouchMode(true);
        root.requestFocus();
        // Holding focus itself, the root kept it from arrow keys too: none moves from a view that
        // covers every row. Without touch it hands focus to its rows first, so leaving touch
        // gives it to the first one, as on any screen. Set before the window hears of the change.
        root.getViewTreeObserver().addOnTouchModeChangeListener(inTouch -> {
            keysReachRows(root, !inTouch);
            // Back under touch, focus on a row is dropped, and the root holds it again.
            if (inTouch) root.post(() -> {
                if (root.isInTouchMode() && !root.hasFocus()) root.requestFocus();
            });
        });
        root.post(() -> {
            if (root.isInTouchMode()) return;
            keysReachRows(root, true);
            if (root.isFocused()) root.requestFocus(View.FOCUS_DOWN);
        });
        searchBox.setVisibility(View.GONE);
    }

    void showPage(CharSequence title, boolean home, String query) {
        showPage(title, home, query, null);
    }

    /**
     * The shell for a page: on the main page the logo and the name in the bar over the notice; on
     * a category's page its name in the bar over the tabs; in a search "Search settings". Every
     * page folds its search field away until the bar's search button opens it, and a new page
     * folds it again. [subtitle] is kept for the window title's callers and isn't shown.
     */
    void showPage(CharSequence title, boolean home, String query, @Nullable CharSequence subtitle) {
        boolean samePage = mountedHome == home && TextUtils.equals(mountedTitle, title);
        if (!samePage || !TextUtils.equals(mountedQuery, query)) {
            forcedCompactWidth = -1;
        }
        mountedTitle = title;
        mountedSubtitle = subtitle;
        mountedHome = home;
        mountedQuery = query;
        if (mountFailed) return;
        boolean main = home && query.isEmpty();
        headerScroll.setVisibility(main ? View.VISIBLE : View.GONE);
        riskNotice.setVisibility(main && !isRiskNoticeDismissed() ? View.VISIBLE : View.GONE);
        int see = main && marksInBuild() ? View.VISIBLE : View.GONE;
        if (seeThem.getVisibility() != see) seeThem.setVisibility(see);
        applyHeaderLayout();
        if (getDialog() != null && getDialog().getWindow() != null) getDialog().getWindow().setTitle(title);
        showChips(home ? null : route());
        settingSearch = true;
        if (!search.getText().toString().equals(query)) search.setText(query);
        settingSearch = false;
        // Another page starts folded; clearing the words with the field's own X keeps it open.
        if (query.isEmpty() && !samePage && !typing) searchOpened = false;
        showSearchBox();
        showBarTitle();
        if (query.isEmpty() && !typing) {
            search.clearFocus();
            hideKeyboard();
        }
        restartBar.setVisibility(restartShown ? View.VISIBLE : View.GONE);
    }

    /**
     * The bar names what's on show: "Search settings" while a search is typed, else a category's
     * name beside Back on its page, or HushTumblr's logo and name on the main page and the page
     * that couldn't open. The search button stays at the bar's end on every page that has rows.
     */
    private void showBarTitle() {
        if (brand == null) return;
        boolean searching = !mountFailed && !mountedQuery.isEmpty();
        boolean category = !mountFailed && !searching && !mountedHome;
        if (category && !TextUtils.equals(mountedTitle, pageName.getText())) pageName.setText(mountedTitle);
        showIfChanged(searchTitle, searching);
        showIfChanged(pageName, category);
        showIfChanged(brand, !searching && !category);
        showIfChanged(searchButton, !mountFailed);
    }

    private static void showIfChanged(View view, boolean shown) {
        int visibility = shown ? View.VISIBLE : View.GONE;
        if (view.getVisibility() != visibility) view.setVisibility(visibility);
    }

    /**
     * A name in the bar: 20 sp medium in the title colour. A long translated name at a large font
     * size wraps onto another line rather than lose its end.
     */
    private TextView barText(Context context, ScreenColors palette) {
        TextView text = new TextView(context);
        text.setTextColor(palette.title);
        text.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        text.setTextSize(TypedValue.COMPLEX_UNIT_SP, NAME_SP);
        text.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_START);
        text.setGravity(Gravity.CENTER_VERTICAL | Gravity.START);
        text.setPaddingRelative(dp(8), 0, dp(4), 0);
        return text;
    }

    /**
     * HushTumblr's logo and name, in the bar beside Back on the main page (the 2026-12-28 redesign):
     * Back sat alone on the bar over a header row of its own with a version line, and the two took
     * about 100 dp before the first setting. The version stays under About.
     */
    private LinearLayout buildBrand(Context context, ScreenColors palette) {
        LinearLayout row = new LinearLayout(context);
        row.setTag(HEADER);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPaddingRelative(dp(8), 0, 0, 0);
        brandLogo = new ImageView(context);
        brandLogo.setImageDrawable(SettingsIcons.logo(context));
        brandLogo.setScaleType(ImageView.ScaleType.FIT_CENTER);
        // The name beside it says the same.
        brandLogo.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        LinearLayout.LayoutParams logoPlace = new LinearLayout.LayoutParams(dp(LOGO_DP), dp(LOGO_DP));
        logoPlace.setMarginEnd(dp(LOGO_GAP_DP));
        row.addView(brandLogo, logoPlace);
        // With text past 130% the name needs the logo's room to stay whole between Back and search.
        if (getResources().getConfiguration().fontScale > 1.3f) brandLogo.setVisibility(View.GONE);
        TextView name = barText(context, palette);
        pageTitle = name;
        name.setText("HushTumblr");
        name.setPaddingRelative(0, 0, dp(4), 0);
        HushTumblrPreferenceFragment.markHeading(name);
        row.addView(name, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        return row;
    }

    /** The bar's magnifier in the title colour, read as a button by a screen reader. */
    private ImageButton buildSearchButton(Context context, ScreenColors palette) {
        ImageButton find = new ImageButton(context);
        find.setTag(SEARCH_BUTTON);
        android.graphics.drawable.Drawable glass = SettingsIcons.icon(context, SettingsIcons.SEARCH, palette.title);
        glass.setBounds(0, 0, dp(24), dp(24));
        find.setImageDrawable(glass);
        find.setPadding(dp(12), dp(12), dp(12), dp(12));
        find.setBackground(new android.graphics.drawable.RippleDrawable(
                android.content.res.ColorStateList.valueOf(ScreenColors.half(palette.accent)), null,
                new android.graphics.drawable.ColorDrawable(android.graphics.Color.WHITE)));
        find.setMinimumWidth(dp(48));
        find.setMinimumHeight(dp(48));
        find.setContentDescription(L10n.t(context, "Search settings"));
        find.setTooltipText(L10n.t(context, "Search settings"));
        asButton(find);
        find.setOnClickListener(tapped -> openSearch());
        return find;
    }

    /** The bar's search button: the field opens at the top of the page, with the focus and the keyboard in it. */
    void openSearch() {
        if (mountFailed || search == null) return;
        searchOpened = true;
        showSearchBox();
        search.requestFocus();
        android.view.inputmethod.InputMethodManager keyboard =
                getContext().getSystemService(android.view.inputmethod.InputMethodManager.class);
        if (keyboard != null) keyboard.showSoftInput(search, android.view.inputmethod.InputMethodManager.SHOW_IMPLICIT);
    }

    /** Folds an opened search field with nothing typed in it. Answers whether one was open. */
    boolean foldSearch() {
        if (!searchOpened || search == null || search.length() > 0) return false;
        searchOpened = false;
        search.clearFocus();
        hideKeyboard();
        showSearchBox();
        return true;
    }

    /** Whether the search field is folded away, as it is until the bar's search button opens it. */
    boolean searchFolded() {
        return searchBox.getVisibility() != View.VISIBLE;
    }

    /** The field shows while it's open or holds words. */
    private void showSearchBox() {
        showIfChanged(searchBox, !mountFailed && (searchOpened || search.length() > 0));
    }

    /** The route of the page in view, or "" when the navigation isn't there yet. */
    private String route() {
        HushTumblrPreferenceFragment page = page();
        return page != null && page.navigation != null ? page.navigation.route() : "";
    }

    private void updateHeaderForViewport(int width, int height, float fontScale) {
        if (titleBar == null || pageTitle == null || height <= 0) return;
        // A keyboard, landscape or large text can leave little room below the header.
        // Keep Back and the name while the native list keeps its space.
        boolean forced = forcedCompactWidth == width && forcedCompactHeight == height
                && Float.compare(forcedCompactFontScale, fontScale) == 0;
        boolean compact = forced || height <= dp(480) || (fontScale >= 1.5f && height <= dp(640));
        if (compactHeader == compact) return;
        compactHeader = compact;
        applyHeaderLayout();
    }

    /**
     * The bar and the notice at full size, or tight when room is short: then the notice waits for
     * more room, and Back, the name and the search button stay.
     */
    private void applyHeaderLayout() {
        titleBar.setPaddingRelative(dp(4), dp(compactHeader ? 0 : 4), dp(4), dp(compactHeader ? 0 : 4));
        if (compactHeader) riskNotice.setVisibility(View.GONE);
        else if (!mountFailed && mountedHome && mountedQuery.isEmpty()) {
            riskNotice.setVisibility(isRiskNoticeDismissed() ? View.GONE : View.VISIBLE);
        }
    }

    /** The logo's size in the bar, the gap between it and the name, and the name's size. */
    static final int LOGO_DP = 26;
    static final int LOGO_GAP_DP = 10;
    static final int NAME_SP = 20;

    /**
     * The card under the bar on the main page until Got it: one line on what the red ! means, See
     * them, which lists those switches, and Got it, which hides the card at once and for good.
     * Ported from HushGram's RiskNotice (GPL-3.0), modified for HushTumblr, 2026.
     *
     * <p>Its words claim only what reports show: no HushTumblr user has reported a suspended or
     * banned account, so neither the line nor the whole note under About ({@link #riskText}) carries
     * HushGram's ban warning. Recheck the issues and the community feedback at each release and
     * change it when that changes.
     */
    private LinearLayout buildRiskNotice(Context context) {
        ScreenColors palette = ScreenColors.DEFAULT;
        LinearLayout card = new LinearLayout(context);
        card.setTag(RISK_NOTICE);
        card.setOrientation(LinearLayout.VERTICAL);
        android.graphics.drawable.GradientDrawable fill = new android.graphics.drawable.GradientDrawable();
        fill.setColor(palette.card);
        fill.setCornerRadius(dp(ScreenColors.CARD_RADIUS_DP));
        card.setBackground(fill);
        card.setPaddingRelative(dp(14), dp(14), dp(8), dp(4));
        LinearLayout line = new LinearLayout(context);
        line.setOrientation(LinearLayout.HORIZONTAL);
        ImageView mark = new ImageView(context);
        mark.setImageDrawable(new CategoryTiles.Glyph(context, CategoryTiles.Glyph.BANG_RING, palette.danger));
        mark.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        LinearLayout.LayoutParams markPlace = new LinearLayout.LayoutParams(dp(24), dp(24));
        markPlace.setMarginEnd(dp(14));
        line.addView(mark, markPlace);
        LinearLayout words = new LinearLayout(context);
        words.setOrientation(LinearLayout.VERTICAL);
        TextView heading = new TextView(context);
        heading.setText(L10n.t("About your Tumblr account"));
        heading.setTextColor(palette.title);
        heading.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        heading.setTypeface(Typeface.create("sans-serif", Typeface.BOLD));
        words.addView(heading);
        TextView body = new TextView(context);
        body.setText(shortRiskText());
        body.setTextColor(palette.summary);
        body.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        body.setLineSpacing(dp(2), 1);
        LinearLayout.LayoutParams bodyPlace = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        bodyPlace.topMargin = dp(4);
        words.addView(body, bodyPlace);
        line.addView(words, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        card.addView(line);
        // Side by side at the card's end; stacked when large text leaves no room for both.
        LinearLayout actions = new LinearLayout(context);
        boolean largeText = context.getResources().getConfiguration().fontScale >= 1.5f;
        actions.setOrientation(largeText ? LinearLayout.VERTICAL : LinearLayout.HORIZONTAL);
        actions.setGravity(Gravity.END);
        seeThem = noticeAction(context, palette, RISK_SEE_THEM, L10n.t("See them"));
        seeThem.setOnClickListener(ignored -> seeMarkedSwitches());
        actions.addView(seeThem);
        TextView gotIt = noticeAction(context, palette, RISK_NOTICE_DISMISS, L10n.t("Got it"));
        gotIt.setOnClickListener(ignored -> dismissRiskNotice());
        actions.addView(gotIt);
        card.addView(actions, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        LinearLayout.LayoutParams place = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        place.setMargins(dp(ScreenColors.CARD_SIDE_DP), 0, dp(ScreenColors.CARD_SIDE_DP), dp(14));
        card.setLayoutParams(place);
        return card;
    }

    /** One of the notice's text buttons, in the accent, read as a button by a screen reader. */
    private TextView noticeAction(Context context, ScreenColors palette, String tag, String label) {
        TextView action = new TextView(context);
        action.setTag(tag);
        action.setText(label);
        action.setTextColor(palette.accent);
        action.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        action.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        action.setGravity(Gravity.CENTER);
        action.setMinHeight(dp(48));
        action.setMinimumHeight(dp(48));
        action.setMinWidth(dp(48));
        action.setPaddingRelative(dp(12), 0, dp(12), 0);
        action.setBackground(palette.interactive(action, palette.card, 8));
        action.setFocusable(true);
        action.setClickable(true);
        asButton(action);
        return action;
    }

    /**
     * The notice's one line under its heading: what the red ! means (the 2026-12-28 redesign, so
     * the settings start higher on the page). It makes no claim about bans, since none have been
     * reported. The whole note is About your Tumblr account under About.
     */
    static String shortRiskText() {
        return L10n.t("Tumblr can see the switches with a red !, so leave those off if you'd rather keep that private.");
    }

    /**
     * The whole note, in the dialog About your Tumblr account under About opens. Its words claim
     * only what reports show: no HushTumblr user has reported a suspended or banned account, so it
     * says that, not HushGram's ban warning.
     */
    static String riskText() {
        return L10n.t("Tumblr's terms don't allow changed versions of its app like this one, but so far we "
                + "haven't seen any reports of Tumblr accounts being suspended or banned for using HushTumblr. "
                + "Switches with a red ! change what the app tells Automattic, the company behind Tumblr, so it "
                + "can see when they're on.");
    }

    /**
     * See them: Search opens with the red line in it, which every switch Tumblr can see carries, so
     * the list shows those switches. There's no page of them to open instead.
     */
    private void seeMarkedSwitches() {
        if (mountFailed || search == null) return;
        searchOpened = true;
        search.setText(TumblrSees.line());
        search.setSelection(search.length());
        showSearchBox();
        showBarTitle();
    }

    /** Whether the build has a switch with a red ! for See them to find. */
    private boolean marksInBuild() {
        HushTumblrPreferenceFragment page = page();
        if (page == null) return false;
        for (String key : TumblrSees.KEYS) if (page.findPreference(key) != null) return true;
        return false;
    }

    private boolean isRiskNoticeDismissed() {
        return riskNoticeDismissed || SettingsNavigation.RISK_NOTICE_DISMISSED.get();
    }

    /** Got it: the notice goes now and stays gone; the rows move up under the bar. */
    void dismissRiskNotice() {
        riskNoticeDismissed = true;
        boolean focused = riskNotice.hasFocus();
        riskNotice.setVisibility(View.GONE);
        // The keys and a screen reader go on to the rows, which now sit where the notice was: the
        // search field is folded away.
        View list = getView() == null ? null : getView().findViewById(android.R.id.list);
        if (list != null && (focused || !list.isInTouchMode())) list.requestFocus();
        HushTumblrPreferenceFragment.submitEdit(() -> SettingsNavigation.RISK_NOTICE_DISMISSED.save(true));
    }

    /** Tells a screen reader [view] is a button. */
    private static void asButton(View view) {
        view.setAccessibilityDelegate(new View.AccessibilityDelegate() {
            @Override
            public void onInitializeAccessibilityNodeInfo(View host, AccessibilityNodeInfo info) {
                super.onInitializeAccessibilityNodeInfo(host, info);
                info.setClassName(Button.class.getName());
            }
        });
    }

    /** A tab's height, the room either side of its name, its text size and its underline's thickness. */
    static final int TAB_HEIGHT_DP = 48;
    static final int TAB_SIDE_DP = 16;
    static final int TAB_SP = 15;
    static final int UNDERLINE_DP = 2;
    /** How far a tab cut off at a screen edge fades out. */
    static final int TAB_FADE_DP = 24;

    /**
     * The tabs for every category, pinned over a category's rows, and the half-dp line under them
     * that shows once rows scroll under it. Ported from HushGram's CategoryStrip (GPL-3.0),
     * modified for HushTumblr, 2026.
     */
    private void buildChips(LinearLayout root) {
        Context context = root.getContext();
        chips = new android.widget.HorizontalScrollView(context);
        chips.setTag(CHIPS);
        chips.setHorizontalScrollBarEnabled(false);
        chips.setBackgroundColor(ScreenColors.DEFAULT.background);
        chips.setClipToPadding(false);
        // A tab cut off at a screen edge fades out there, so it reads as "more this way" rather
        // than a stray piece of a word. Only an edge with more tabs past it fades.
        chips.setHorizontalFadingEdgeEnabled(true);
        chips.setFadingEdgeLength(dp(TAB_FADE_DP));
        LinearLayout row = new LinearLayout(context);
        row.setOrientation(LinearLayout.HORIZONTAL);
        // The tabs' own side room lines their names up with the section labels under them.
        int side = dp(ScreenColors.LABEL_SIDE_DP - TAB_SIDE_DP);
        row.setPaddingRelative(side, 0, side, 0);
        chips.addView(row);
        chips.setVisibility(View.GONE);
        root.addView(chips, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        chipsEdge = new View(context);
        chipsEdge.setTag(CHIPS_EDGE);
        chipsEdge.setBackgroundColor(ScreenColors.DEFAULT.divider);
        chipsEdge.setVisibility(View.GONE);
        root.addView(chipsEdge, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                Math.max(1, Math.round(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, 0.5f,
                        getResources().getDisplayMetrics())))));
    }

    /**
     * The tabs with [open] in the title colour over a 2 dp bar in the accent, the rest grey with no
     * outline, glyph or fill (the 2026-12-28 redesign: a row of outlined chips with an icon each was
     * the busiest thing on the page), or none when [open] is null (the main page and a search).
     */
    private void showChips(@Nullable String open) {
        HushTumblrPreferenceFragment page = page();
        if (open == null || page == null || page.navigation == null) {
            chips.setVisibility(View.GONE);
            chipsEdge.setVisibility(View.GONE);
            return;
        }
        ScreenColors palette = ScreenColors.DEFAULT;
        Context context = chips.getContext();
        LinearLayout row = (LinearLayout) chips.getChildAt(0);
        row.removeAllViews();
        View opened = null;
        int side = dp(TAB_SIDE_DP);
        for (String[] chip : page.navigation.chips()) {
            boolean isOpen = chip[0].equals(open);
            TextView label = new TextView(context);
            label.setText(chip[1]);
            label.setSingleLine(true);
            label.setTextSize(TypedValue.COMPLEX_UNIT_SP, TAB_SP);
            label.setTextColor(isOpen ? palette.title : palette.summary);
            label.setTypeface(Typeface.create(isOpen ? "sans-serif-medium" : "sans-serif", Typeface.NORMAL));
            label.setGravity(Gravity.CENTER_VERTICAL);
            label.setPaddingRelative(side, 0, side, 0);
            label.setMinHeight(dp(TAB_HEIGHT_DP));
            label.setMinimumHeight(dp(TAB_HEIGHT_DP));
            label.setBackground(new android.graphics.drawable.RippleDrawable(
                    android.content.res.ColorStateList.valueOf(ScreenColors.half(palette.accent)),
                    isOpen ? underline(palette.accent, side) : null,
                    new android.graphics.drawable.ColorDrawable(android.graphics.Color.WHITE)));
            label.setSelected(isOpen);
            label.setFocusable(true);
            label.setClickable(true);
            asButton(label);
            label.setOnClickListener(ignored -> {
                HushTumblrPreferenceFragment current = page();
                if (current != null && current.navigation != null && !chip[0].equals(current.navigation.route())) {
                    current.navigation.navigate(chip[0]);
                }
            });
            row.addView(label, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, dp(TAB_HEIGHT_DP)));
            if (isOpen) opened = label;
        }
        chips.setVisibility(View.VISIBLE);
        chipsEdge.setVisibility(View.GONE);
        View scrollTo = opened;
        if (scrollTo != null) chips.post(() -> chips.requestChildRectangleOnScreen(scrollTo,
                new android.graphics.Rect(0, 0, scrollTo.getWidth(), scrollTo.getHeight()), true));
    }

    /** The line under the tabs, while rows have scrolled under them. */
    void showPinnedEdge(boolean scrolled) {
        if (chipsEdge == null) return;
        chipsEdge.setVisibility(scrolled && chips.getVisibility() == View.VISIBLE ? View.VISIBLE : View.GONE);
    }

    /** The open tab's bar: [color], along the bottom under the name, as wide as the name. */
    private android.graphics.drawable.Drawable underline(int color, int side) {
        android.graphics.drawable.LayerDrawable bar = new android.graphics.drawable.LayerDrawable(
                new android.graphics.drawable.Drawable[]{new android.graphics.drawable.ColorDrawable(color)});
        bar.setLayerGravity(0, Gravity.BOTTOM | Gravity.FILL_HORIZONTAL);
        bar.setLayerHeight(0, Math.max(1, dp(UNDERLINE_DP)));
        bar.setLayerInsetRelative(0, side, 0, side, 0);
        return bar;
    }

    /** The bar under a page that says what changed and offers Undo. */
    private LinearLayout buildUndoBar(Context context) {
        ScreenColors palette = ScreenColors.DEFAULT;
        LinearLayout bar = new LinearLayout(context);
        bar.setTag(UNDO_BAR);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        android.graphics.drawable.GradientDrawable fill = new android.graphics.drawable.GradientDrawable();
        fill.setColor(palette.card);
        fill.setCornerRadius(dp(ScreenColors.CARD_RADIUS_DP));
        fill.setStroke(dp(1), palette.switchOff);
        bar.setBackground(fill);
        bar.setElevation(dp(4));
        bar.setPaddingRelative(dp(16), dp(4), dp(4), dp(4));
        undoMessage = new TextView(context);
        undoMessage.setTextColor(palette.title);
        undoMessage.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        undoMessage.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
        bar.addView(undoMessage, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        TextView undo = new TextView(context);
        undo.setTag(UNDO_ACTION);
        undo.setText(L10n.t("Undo"));
        undo.setTextColor(palette.accent);
        undo.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        undo.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        undo.setGravity(Gravity.CENTER);
        undo.setMinHeight(dp(48));
        undo.setMinimumHeight(dp(48));
        undo.setMinWidth(dp(64));
        undo.setPaddingRelative(dp(16), 0, dp(16), 0);
        undo.setBackground(palette.interactive(undo, palette.card, 8));
        undo.setFocusable(true);
        undo.setClickable(true);
        asButton(undo);
        undo.setOnClickListener(ignored -> {
            Runnable action = undoAction;
            hideUndo();
            if (action != null) action.run();
        });
        bar.addView(undo, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        LinearLayout.LayoutParams place = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        place.setMargins(dp(ScreenColors.CARD_SIDE_DP), dp(8), dp(ScreenColors.CARD_SIDE_DP), dp(8));
        bar.setLayoutParams(place);
        bar.setVisibility(View.GONE);
        return bar;
    }

    /**
     * [message] on the bar under the page with Undo, which runs [undo]. It goes by itself after
     * the time the phone's accessibility settings ask for, and with the next page or search.
     */
    void showUndo(CharSequence message, Runnable undo) {
        if (undoBar == null) return;
        undoBar.removeCallbacks(undoExpired);
        undoAction = undo;
        undoMessage.setText(message);
        undoBar.setVisibility(View.VISIBLE);
        int wait = UNDO_MS;
        android.view.accessibility.AccessibilityManager a11y =
                undoBar.getContext().getSystemService(android.view.accessibility.AccessibilityManager.class);
        if (a11y != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            wait = a11y.getRecommendedTimeoutMillis(UNDO_MS,
                    android.view.accessibility.AccessibilityManager.FLAG_CONTENT_TEXT
                            | android.view.accessibility.AccessibilityManager.FLAG_CONTENT_CONTROLS);
        }
        undoBar.postDelayed(undoExpired, wait);
    }

    void hideUndo() {
        if (undoBar == null) return;
        undoBar.removeCallbacks(undoExpired);
        undoAction = null;
        undoBar.setVisibility(View.GONE);
    }

    /**
     * The green button pinned under the page while a change waits on a restart. Ported from
     * HushGram's restartBar() and paintRestart() (GPL-3.0), modified for HushTumblr, 2026.
     */
    private Button buildRestartBar(Context context) {
        Button button = new Button(context);
        button.setTag(RESTART_BAR);
        button.setText(L10n.t("Tap to apply changes"));
        button.setAllCaps(false);
        button.setTextColor(android.graphics.Color.WHITE);
        button.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        button.setTypeface(Typeface.create("sans-serif", Typeface.BOLD));
        button.setGravity(Gravity.CENTER);
        button.setMinHeight(dp(56));
        button.setMinimumHeight(dp(56));
        button.setPaddingRelative(dp(16), dp(12), dp(16), dp(12));
        android.graphics.drawable.Drawable start = CategoryTiles.tile(context, SettingsIcons.UPDATES, ScreenColors.RESTART_TINT);
        start.setBounds(0, 0, dp(CategoryTiles.TILE_DP), dp(CategoryTiles.TILE_DP));
        // As wide as the tile, so the words sit in the true middle.
        android.graphics.drawable.Drawable end = new ScreenColors.Chevron(android.graphics.Color.WHITE, dp(2));
        end.setBounds(0, 0, dp(CategoryTiles.TILE_DP), dp(CategoryTiles.TILE_DP));
        button.setCompoundDrawablesRelative(start, null, end, null);
        button.setCompoundDrawablePadding(dp(14));
        android.graphics.drawable.GradientDrawable fill = new android.graphics.drawable.GradientDrawable();
        fill.setColor(ScreenColors.RESTART_GREEN);
        fill.setCornerRadius(dp(ScreenColors.RESTART_RADIUS_DP));
        button.setBackground(new android.graphics.drawable.RippleDrawable(
                android.content.res.ColorStateList.valueOf(0x33FFFFFF), fill, null));
        button.setStateListAnimator(null);
        button.setElevation(dp(6));
        button.setOnClickListener(ignored -> SettingsNavigation.restartWhenSaved(button.getContext(), route()));
        LinearLayout.LayoutParams place = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        place.setMargins(dp(ScreenColors.CARD_SIDE_DP), dp(8), dp(ScreenColors.CARD_SIDE_DP), dp(8));
        button.setLayoutParams(place);
        button.setVisibility(View.GONE);
        return button;
    }

    /** Shows the green button while a change waits on a restart, and hides it once none does. */
    void showRestart(boolean waiting) {
        restartShown = waiting;
        if (restartBar == null || mountFailed) return;
        restartBar.setVisibility(waiting ? View.VISIBLE : View.GONE);
    }

    /** The column height the green button takes while it shows (margins included), else 0. */
    int restartSpace() {
        if (restartBar == null || restartBar.getVisibility() != View.VISIBLE) return 0;
        ViewGroup.MarginLayoutParams place = (ViewGroup.MarginLayoutParams) restartBar.getLayoutParams();
        return restartBar.getHeight() + place.topMargin + place.bottomMargin;
    }

    /** How many settings the search shows, or -1 when there is no search. */
    void showResults(int count) {
        if ((mountedResults < 0) != (count < 0)) forcedCompactWidth = -1;
        mountedResults = count;
        results.removeCallbacks(showFound);
        if (mountFailed || count < 0) {
            results.setVisibility(View.GONE);
            results.setText("");
            return;
        }
        found = count;
        results.postDelayed(showFound, 600);
    }

    private void hideKeyboard() {
        android.view.inputmethod.InputMethodManager keyboard = getContext().getSystemService(android.view.inputmethod.InputMethodManager.class);
        if (keyboard != null) keyboard.hideSoftInputFromWindow(search.getWindowToken(), 0);
    }

    @Override
    public void onCancel(android.content.DialogInterface dialog) {
        // Back key or a tap outside: the person closed it.
        SettingsEntry.onClosedByUser();
        super.onCancel(dialog);
    }

    @Override
    public void onViewCreated(View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        if (mountFailed) showMountRecovery();
        else mountPage(false);
    }

    private void mountPage(boolean retry) {
        try {
            RuntimeException injected = failNextMount;
            if (injected != null) {
                failNextMount = null;
                throw injected;
            }
            FragmentManager manager = getChildFragmentManager();
            Fragment current = manager.findFragmentById(CONTAINER_ID);
            if (!(current instanceof HushTumblrPreferenceFragment) || replaceFailedChild
                    || (retry && (current.getView() == null || current.getView().getParent() != container))) {
                HushTumblrPreferenceFragment replacement = new HushTumblrPreferenceFragment();
                if (current instanceof HushTumblrPreferenceFragment && current.isAdded()) {
                    if (current.getArguments() != null) replacement.setArguments(new Bundle(current.getArguments()));
                    replacement.setInitialSavedState(manager.saveFragmentInstanceState(current));
                }
                // If commitNow fails after adding a child, Retry must replace that partial page.
                replaceFailedChild = true;
                manager.beginTransaction().replace(CONTAINER_ID, replacement).commitNow();
                replaceFailedChild = false;
            }
            mountFailed = false;
            clearMountRecovery();
            showPage(mountedTitle, mountedHome, mountedQuery, mountedSubtitle);
            showResults(mountedResults);
            if (retry) {
                View list = getView().findViewById(android.R.id.list);
                if (list != null) {
                    list.setFocusableInTouchMode(true);
                    list.requestFocus();
                    list.sendAccessibilityEvent(AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED);
                }
            }
        } catch (Exception ex) {
            mountFailed = true;
            // Recovery is the visible outcome. Keep the diagnostic logger's toast quiet.
            Logger.printInfo(() -> "Could not show the preference list", ex);
            showMountRecovery();
        }
    }

    /** Built without the child manager, which is the part that just failed. */
    private void showMountRecovery() {
        if (container == null) return;
        Context context = container.getContext();
        if (recovery != null) container.removeView(recovery);
        forcedCompactWidth = -1;
        // Only the name and what to do: no notice, tabs, search, Undo or green button over a
        // page that isn't there.
        showBarTitle();
        headerScroll.setVisibility(View.GONE);
        riskNotice.setVisibility(View.GONE);
        chips.setVisibility(View.GONE);
        chipsEdge.setVisibility(View.GONE);
        hideUndo();
        restartBar.setVisibility(View.GONE);
        applyHeaderLayout();
        searchBox.setVisibility(View.GONE);
        search.clearFocus();
        hideKeyboard();
        results.removeCallbacks(showFound);
        results.setVisibility(View.GONE);
        recovery = new ScrollView(context);
        recovery.setTag(MOUNT_ERROR);
        recovery.setBackgroundColor(ScreenColors.DEFAULT.background);
        recovery.setFillViewport(true);
        LinearLayout content = new LinearLayout(context);
        content.setOrientation(LinearLayout.VERTICAL);
        recovery.addView(content, new ScrollView.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        LinearLayout message = new LinearLayout(context);
        message.setOrientation(LinearLayout.VERTICAL);
        TextView title = new TextView(context);
        title.setId(android.R.id.title);
        title.setText(L10n.t(getContext(), "HushTumblr settings couldn't open"));
        HushTumblrPreferenceFragment.markHeading(title);
        message.addView(title);
        TextView summary = new TextView(context);
        summary.setId(android.R.id.summary);
        summary.setText(L10n.t(getContext(), "Try again, or go back to Tumblr."));
        message.addView(summary);
        content.addView(message);
        ScreenColors.recoveryMessage(message);
        message.setPadding(dp(20), dp(24), dp(20), dp(24));
        Button retry = recoveryButton(MOUNT_RETRY, L10n.t(getContext(), "Retry"), true);
        retry.setOnClickListener(ignored -> {
            if (!mountFailed || retryScheduled || getView() == null) return;
            retryScheduled = true;
            retry.setEnabled(false);
            getView().post(retryMount);
        });
        content.addView(retry);
        Button back = recoveryButton(MOUNT_BACK, L10n.t(getContext(), "Back"), false);
        back.setOnClickListener(ignored -> {
            if (getDialog() != null) getDialog().cancel();
            else {
                SettingsEntry.onClosedByUser();
                dismissAllowingStateLoss();
            }
        });
        content.addView(back);
        container.addView(recovery, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT));
        coverChild();
        retry.setFocusableInTouchMode(true);
        retry.requestFocus();
        recovery.sendAccessibilityEvent(AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED);
    }

    private Button recoveryButton(String tag, String label, boolean primary) {
        Button button = new Button(container.getContext());
        button.setTag(tag);
        button.setText(label);
        button.setAllCaps(false);
        button.setSingleLine(false);
        button.setMaxLines(Integer.MAX_VALUE);
        button.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        button.setTextColor(primary ? ScreenColors.DEFAULT.onAccent : ScreenColors.DEFAULT.secondaryActionText());
        button.setTypeface(Typeface.DEFAULT_BOLD);
        button.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        ScreenColors.recoveryAction(button, primary);
        button.setBackgroundTintList(null);
        return button;
    }

    private void coverChild() {
        for (int i = 0; i < container.getChildCount(); i++) {
            View child = container.getChildAt(i);
            if (child == recovery) continue;
            child.setVisibility(View.INVISIBLE);
            child.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
        }
        recovery.bringToFront();
    }

    private void clearMountRecovery() {
        if (recovery == null) return;
        container.removeView(recovery);
        recovery = null;
        for (int i = 0; i < container.getChildCount(); i++) {
            View child = container.getChildAt(i);
            child.setVisibility(View.VISIBLE);
            child.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_AUTO);
        }
    }

    @Override public void onStart() {
        super.onStart();
        // The framework restores an existing child's view after this dialog's onViewCreated.
        if (mountFailed && recovery != null) coverChild();
        boolean refocus = searchFocusPending;
        searchFocusPending = false;
        // The field gets focus and its caret back, not the keyboard: Android 17 no longer brings
        // the keyboard back after a rotation, and one tap on the focused field does.
        if (refocus && !mountFailed && search != null && searchBox.getVisibility() == View.VISIBLE) {
            search.requestFocus();
            int length = search.length();
            search.setSelection(Math.min(Math.max(searchStart, 0), length), Math.min(Math.max(searchEnd, 0), length));
        }
    }

    @Override public void onStop() {
        // Stopping hides the dialog, which clears focus from its views before the state is saved.
        searchFocusPending = false;
        noteSearchFocus();
        super.onStop();
    }

    /** Remembers that Search has focus now, and where its caret is. */
    private void noteSearchFocus() {
        if (search == null || !search.isFocused()) return;
        searchFocusPending = true;
        searchStart = search.getSelectionStart();
        searchEnd = search.getSelectionEnd();
    }

    @Override public void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        // Before Android 9 the state is saved while the dialog still shows, before onStop.
        noteSearchFocus();
        outState.putBoolean(SEARCH_FOCUS_STATE, searchFocusPending);
        outState.putInt(SEARCH_START_STATE, searchStart);
        outState.putInt(SEARCH_END_STATE, searchEnd);
        outState.putBoolean(SEARCH_OPEN_STATE, searchOpened);
        outState.putBoolean(MOUNT_FAILED_STATE, mountFailed);
        outState.putBoolean(REPLACE_CHILD_STATE, replaceFailedChild);
        outState.putCharSequence(PAGE_TITLE_STATE, mountedTitle);
        outState.putCharSequence(PAGE_SUBTITLE_STATE, mountedSubtitle);
        outState.putBoolean(PAGE_HOME_STATE, mountedHome);
        outState.putString(PAGE_QUERY_STATE, mountedQuery);
        outState.putInt(PAGE_RESULTS_STATE, mountedResults);
    }

    @Override public void onDestroyView() {
        if (getView() != null) getView().removeCallbacks(retryMount);
        if (results != null) results.removeCallbacks(showFound);
        if (undoBar != null) undoBar.removeCallbacks(undoExpired);
        undoAction = null;
        retryScheduled = false;
        recovery = null;
        container = null;
        forcedCompactWidth = -1;
        super.onDestroyView();
    }

    private int dp(int value) {
        return Math.round(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, value,
                getResources().getDisplayMetrics()));
    }

    /** Whether the phone's language reads right to left, so the way back points right. */
    private boolean rightToLeft() {
        return getResources().getConfiguration().getLayoutDirection() == View.LAYOUT_DIRECTION_RTL;
    }
}
