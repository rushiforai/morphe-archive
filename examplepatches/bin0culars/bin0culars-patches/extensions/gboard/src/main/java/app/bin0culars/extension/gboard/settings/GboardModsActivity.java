package app.bin0culars.extension.gboard.settings;

import android.R;
import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ValueAnimator;
import android.app.ActionBar;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.Rect;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.InsetDrawable;
import android.os.Bundle;
import android.os.Process;
import android.text.Editable;
import android.text.InputFilter;
import android.text.InputType;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.MenuItem;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowInsetsController;
import android.view.WindowManager;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.Switch;
import android.widget.TextView;
import android.window.OnBackInvokedCallback;
import android.window.OnBackInvokedDispatcher;
import app.bin0culars.extension.gboard.settings.GboardMods.SettingEntry;
import app.bin0culars.extension.gboard.settings.GboardMods.Slider;
import java.util.ArrayList;
import java.util.List;

public class GboardModsActivity extends Activity {

    private static final String STATE_CHANGED = "bin0culars_changed";
    private static final String STATE_SECTION_ID = "bin0culars_section_id";
    private static final String STATE_SEARCH_QUERY = "bin0culars_search_query";
    private static final int MAX_TEXT_LENGTH = 500;
    private static final int FLASH_ALPHA_START = 51;
    private static final int FLASH_DURATION_MS = 600;

    private boolean changed;
    private String currentSectionId;
    private String searchQuery = "";
    private boolean restoringSearchText;
    private int touchSlop;
    private float touchDownY;
    private boolean touchDragged;
    private boolean sectionBackCallbackRegistered;
    private final OnBackInvokedCallback sectionBackCallback = this::showLandingPage;

    private ScrollView scrollView;
    private LinearLayout contentLayout;
    private LinearLayout searchBar;
    private EditText searchInput;
    private ImageButton clearButton;
    private LinearLayout listContainer;
    private View restartBanner;

    private int bgColor;
    private int cardColor;
    private int primaryTextColor;
    private int secondaryTextColor;
    private int accentColor;
    private int bannerBgColor;
    private int bannerTextColor;
    private int bannerButtonColor;
    private int dividerColor;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        GboardMods.cacheContext(this);
        touchSlop = ViewConfiguration.get(this).getScaledTouchSlop();
        if (savedInstanceState != null) {
            changed = savedInstanceState.getBoolean(STATE_CHANGED, false);
            currentSectionId = savedInstanceState.getString(STATE_SECTION_ID);
            searchQuery = savedInstanceState.getString(STATE_SEARCH_QUERY, "");
        }

        resolveColors();

        FrameLayout rootLayout = new FrameLayout(this);
        rootLayout.setLayoutParams(new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT));
        rootLayout.setBackgroundColor(bgColor);
        rootLayout.setFitsSystemWindows(true);
        // Prevent the search EditText from auto-focusing and opening the keyboard on launch.
        rootLayout.setFocusable(true);
        rootLayout.setFocusableInTouchMode(true);
        rootLayout.requestFocus();

        scrollView = new ScrollView(this);
        scrollView.setLayoutParams(new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT));
        scrollView.setOnScrollChangeListener((v, scrollX, scrollY, oldScrollX, oldScrollY) -> {
            if (touchDragged
                    && currentSectionId == null
                    && !searchQuery.trim().isEmpty()
                    && scrollY != oldScrollY
                    && searchInput.hasFocus()) {
                hideKeyboard(searchInput);
            }
        });

        contentLayout = new LinearLayout(this);
        contentLayout.setLayoutParams(new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        contentLayout.setOrientation(LinearLayout.VERTICAL);

        searchBar = buildSearchBar();
        contentLayout.addView(searchBar);

        listContainer = new LinearLayout(this);
        listContainer.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        listContainer.setOrientation(LinearLayout.VERTICAL);
        contentLayout.addView(listContainer);

        scrollView.addView(contentLayout);
        rootLayout.addView(scrollView);

        restartBanner = buildRestartBanner();
        restartBanner.setVisibility(View.GONE);
        restartBanner.addOnLayoutChangeListener((v, left, top, right, bottom, oldLeft, oldTop, oldRight, oldBottom) ->
                updateContentBottomPadding());
        rootLayout.addView(restartBanner);

        if (changed) {
            showRestartBanner();
        }

        setContentView(rootLayout);
        configureWindowAndActionBar();

        restoringSearchText = true;
        searchInput.setText(searchQuery);
        searchInput.setSelection(searchQuery.length());
        restoringSearchText = false;
        updateClearButtonVisibility();

        if (currentSectionId != null) {
            showSection(currentSectionId, null);
        } else {
            showLandingPage();
        }
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putBoolean(STATE_CHANGED, changed);
        outState.putString(STATE_SECTION_ID, currentSectionId);
        outState.putString(STATE_SEARCH_QUERY, searchQuery);
    }

    @Override
    public boolean dispatchTouchEvent(MotionEvent ev) {
        int action = ev.getActionMasked();
        if (action == MotionEvent.ACTION_DOWN) {
            touchDownY = ev.getY();
            touchDragged = false;
        } else if (action == MotionEvent.ACTION_MOVE && !touchDragged) {
            if (Math.abs(ev.getY() - touchDownY) > touchSlop) {
                touchDragged = true;
            }
        }
        return super.dispatchTouchEvent(ev);
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.home) {
            if (!handleBack()) {
                finish();
            }
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private boolean handleBack() {
        if (currentSectionId != null) {
            showLandingPage();
            return true;
        }
        return false;
    }

    private boolean isDarkTheme() {
        return (getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK)
                == Configuration.UI_MODE_NIGHT_YES;
    }

    private void resolveColors() {
        boolean dark = isDarkTheme();
        bgColor = getColor(dark ? R.color.system_neutral1_900 : R.color.system_neutral1_50);
        cardColor = getColor(dark ? R.color.system_neutral1_800 : R.color.system_neutral1_0);
        primaryTextColor = getColor(dark ? R.color.system_neutral1_50 : R.color.system_neutral1_900);
        secondaryTextColor = getColor(dark ? R.color.system_neutral1_300 : R.color.system_neutral1_700);
        accentColor = getColor(dark ? R.color.system_accent1_200 : R.color.system_accent1_600);
        bannerBgColor = getColor(dark ? R.color.system_accent1_800 : R.color.system_accent1_100);
        bannerTextColor = getColor(dark ? R.color.system_accent1_100 : R.color.system_accent1_900);
        bannerButtonColor = getColor(dark ? R.color.system_accent1_200 : R.color.system_accent1_700);
        dividerColor = Color.argb(
                28,
                Color.red(primaryTextColor),
                Color.green(primaryTextColor),
                Color.blue(primaryTextColor));
    }

    private void configureWindowAndActionBar() {
        ActionBar actionBar = getActionBar();
        if (actionBar != null) {
            actionBar.setDisplayHomeAsUpEnabled(true);
            actionBar.setBackgroundDrawable(new ColorDrawable(bgColor));
            actionBar.setElevation(0f);
        }

        Window window = getWindow();
        if (window != null) {
            window.setBackgroundDrawable(new ColorDrawable(bgColor));
            window.setStatusBarColor(bgColor);
            window.setNavigationBarColor(bgColor);
            window.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_HIDDEN);
            WindowInsetsController controller = window.getInsetsController();
            if (controller != null) {
                int lightBars = WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS
                        | WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS;
                controller.setSystemBarsAppearance(isDarkTheme() ? 0 : lightBars, lightBars);
            }
        }
    }

    private void setActionBarTitle(String title) {
        ActionBar actionBar = getActionBar();
        if (actionBar != null && title != null && !title.isEmpty()) {
            actionBar.setTitle(title);
        }
    }

    private LinearLayout buildSearchBar() {
        LinearLayout bar = new LinearLayout(this);
        LinearLayout.LayoutParams barParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                dp(48));
        barParams.setMargins(dp(16), dp(12), dp(16), dp(12));
        bar.setLayoutParams(barParams);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        bar.setPaddingRelative(dp(16), 0, dp(4), 0);

        GradientDrawable pillBg = new GradientDrawable();
        pillBg.setShape(GradientDrawable.RECTANGLE);
        pillBg.setCornerRadius(dp(24));
        pillBg.setColor(cardColor);
        bar.setBackground(pillBg);

        ImageView searchIcon = new ImageView(this);
        LinearLayout.LayoutParams iconParams = new LinearLayout.LayoutParams(dp(20), dp(20));
        iconParams.setMarginEnd(dp(12));
        searchIcon.setLayoutParams(iconParams);
        searchIcon.setScaleType(ImageView.ScaleType.FIT_CENTER);
        searchIcon.setImageResource(R.drawable.ic_menu_search);
        searchIcon.setColorFilter(secondaryTextColor);
        bar.addView(searchIcon);

        searchInput = new EditText(this);
        searchInput.setLayoutParams(new LinearLayout.LayoutParams(
                0,
                ViewGroup.LayoutParams.MATCH_PARENT,
                1f));
        searchInput.setBackground(null);
        searchInput.setPadding(0, 0, 0, 0);
        searchInput.setGravity(Gravity.CENTER_VERTICAL);
        searchInput.setHint(GboardMods.getString(this, "bin0culars_gboard_search_hint"));
        searchInput.setSingleLine(true);
        searchInput.setInputType(InputType.TYPE_CLASS_TEXT);
        searchInput.setImeOptions(EditorInfo.IME_ACTION_SEARCH);
        searchInput.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        searchInput.setTextColor(primaryTextColor);
        searchInput.setHintTextColor(secondaryTextColor);
        searchInput.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                if (restoringSearchText) {
                    return;
                }
                searchQuery = s != null ? s.toString() : "";
                updateClearButtonVisibility();
                if (currentSectionId == null) {
                    renderLandingContent();
                }
            }
        });
        searchInput.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEARCH
                    || (event != null
                            && event.getKeyCode() == KeyEvent.KEYCODE_ENTER
                            && event.getAction() == KeyEvent.ACTION_DOWN)) {
                hideKeyboard(searchInput);
                return true;
            }
            return false;
        });
        bar.addView(searchInput);

        clearButton = new ImageButton(this);
        clearButton.setLayoutParams(new LinearLayout.LayoutParams(dp(48), dp(48)));
        clearButton.setContentDescription(GboardMods.getString(this, "bin0culars_gboard_search_clear"));
        clearButton.setScaleType(ImageView.ScaleType.FIT_CENTER);
        clearButton.setPadding(dp(14), dp(14), dp(14), dp(14));
        clearButton.setImageResource(R.drawable.ic_menu_close_clear_cancel);
        clearButton.setColorFilter(secondaryTextColor);
        applySelectableBackground(clearButton, R.attr.selectableItemBackgroundBorderless);
        clearButton.setVisibility(View.GONE);
        clearButton.setOnClickListener(v -> searchInput.setText(""));
        bar.addView(clearButton);

        return bar;
    }

    private void updateClearButtonVisibility() {
        if (clearButton != null) {
            clearButton.setVisibility(searchQuery.isEmpty() ? View.GONE : View.VISIBLE);
        }
    }

    private void showLandingPage() {
        currentSectionId = null;
        if (sectionBackCallbackRegistered) {
            getOnBackInvokedDispatcher().unregisterOnBackInvokedCallback(sectionBackCallback);
            sectionBackCallbackRegistered = false;
        }
        setActionBarTitle(GboardMods.getString(this, "bin0culars_gboard_mods_title"));
        searchBar.setVisibility(View.VISIBLE);
        updateContentBottomPadding();
        renderLandingContent();
    }

    private void renderLandingContent() {
        listContainer.removeAllViews();
        if (searchQuery.trim().isEmpty()) {
            List<String> sections = GboardMods.getOrderedSections();
            if (!sections.isEmpty()) {
                listContainer.addView(buildSectionsCard(sections));
            }
        } else {
            List<SettingEntry> matches = GboardModsSearch.filterEntries(this, searchQuery);
            if (matches.isEmpty()) {
                addCenteredMessage("bin0culars_gboard_search_no_results");
            } else {
                listContainer.addView(buildSectionCard(matches, true, null, null));
            }
        }
        scrollView.scrollTo(0, 0);
    }

    private void showSection(String sectionId, String scrollToKey) {
        List<SettingEntry> sectionEntries = filterBySection(GboardMods.getEntries(), sectionId);
        if (sectionEntries.isEmpty()) {
            showLandingPage();
            return;
        }
        currentSectionId = sectionId;
        if (!sectionBackCallbackRegistered) {
            getOnBackInvokedDispatcher().registerOnBackInvokedCallback(
                    OnBackInvokedDispatcher.PRIORITY_DEFAULT, sectionBackCallback);
            sectionBackCallbackRegistered = true;
        }
        hideKeyboard(searchInput);
        searchBar.setVisibility(View.GONE);
        String sectionTitle = GboardMods.getString(this, "bin0culars_gboard_section_" + sectionId);
        setActionBarTitle(!sectionTitle.isEmpty() ? sectionTitle : sectionId);
        updateContentBottomPadding();

        listContainer.removeAllViews();
        View[] targetRowHolder = new View[1];
        listContainer.addView(buildSectionCard(sectionEntries, false, scrollToKey, targetRowHolder));

        View targetRow = targetRowHolder[0];
        if (targetRow != null) {
            scrollView.post(() -> {
                if (!targetRow.isAttachedToWindow()) {
                    return;
                }
                Rect rect = new Rect(0, 0, targetRow.getWidth(), targetRow.getHeight());
                contentLayout.offsetDescendantRectToMyCoords(targetRow, rect);
                scrollView.smoothScrollTo(0, Math.max(0, rect.top - dp(12)));
                highlightRow(targetRow);
            });
        } else {
            scrollView.scrollTo(0, 0);
        }
    }

    private View buildSectionsCard(List<String> sectionIds) {
        LinearLayout card = createCardContainer();
        for (int i = 0; i < sectionIds.size(); i++) {
            if (i > 0) {
                card.addView(createCardDivider());
            }
            card.addView(buildSectionRow(sectionIds.get(i)));
        }
        return card;
    }

    private View buildSectionRow(String sectionId) {
        LinearLayout row = new LinearLayout(this);
        row.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setMinimumHeight(dp(64));
        row.setPaddingRelative(dp(16), dp(14), dp(16), dp(14));
        row.setClickable(true);
        row.setFocusable(true);
        applySelectableBackground(row);

        LinearLayout textColumn = new LinearLayout(this);
        LinearLayout.LayoutParams textParams = new LinearLayout.LayoutParams(
                0,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                1f);
        textParams.setMarginEnd(dp(16));
        textColumn.setLayoutParams(textParams);
        textColumn.setOrientation(LinearLayout.VERTICAL);

        TextView titleView = new TextView(this);
        titleView.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        String title = GboardMods.getString(this, "bin0culars_gboard_section_" + sectionId);
        titleView.setText(!title.isEmpty() ? title : sectionId);
        titleView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        titleView.setTextColor(primaryTextColor);
        textColumn.addView(titleView);

        String summary = GboardMods.getString(this, "bin0culars_gboard_section_" + sectionId + "_summary");
        if (!summary.isEmpty()) {
            TextView summaryView = new TextView(this);
            LinearLayout.LayoutParams summaryParams = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);
            summaryParams.topMargin = dp(2);
            summaryView.setLayoutParams(summaryParams);
            summaryView.setText(summary);
            summaryView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
            summaryView.setTextColor(secondaryTextColor);
            textColumn.addView(summaryView);
        }

        row.addView(textColumn);
        row.addView(buildChevronView());
        row.setOnClickListener(v -> showSection(sectionId, null));
        return row;
    }

    private View buildChevronView() {
        int chevronId = getResources().getIdentifier("ic_chevron_right", "drawable", "android");
        if (chevronId != 0) {
            ImageView chevron = new ImageView(this);
            chevron.setLayoutParams(new LinearLayout.LayoutParams(dp(20), dp(20)));
            chevron.setScaleType(ImageView.ScaleType.FIT_CENTER);
            chevron.setImageResource(chevronId);
            chevron.setColorFilter(secondaryTextColor);
            return chevron;
        }
        TextView chevronText = new TextView(this);
        chevronText.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        chevronText.setText("\u203A");
        chevronText.setTextSize(TypedValue.COMPLEX_UNIT_SP, 22);
        chevronText.setTextColor(secondaryTextColor);
        return chevronText;
    }

    private void addCenteredMessage(String stringName) {
        TextView msg = new TextView(this);
        msg.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        msg.setGravity(Gravity.CENTER);
        msg.setPadding(dp(24), dp(48), dp(24), dp(24));
        msg.setText(GboardMods.getString(this, stringName));
        msg.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        msg.setTextColor(secondaryTextColor);
        listContainer.addView(msg);
    }

    private View buildRestartBanner() {
        LinearLayout banner = new LinearLayout(this);
        FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                Gravity.BOTTOM);
        params.setMargins(dp(16), 0, dp(16), dp(16));
        banner.setLayoutParams(params);
        banner.setElevation(dp(6));
        banner.setOrientation(LinearLayout.HORIZONTAL);
        banner.setGravity(Gravity.CENTER_VERTICAL);
        banner.setPaddingRelative(dp(16), dp(10), dp(8), dp(10));

        GradientDrawable background = new GradientDrawable();
        background.setShape(GradientDrawable.RECTANGLE);
        background.setCornerRadius(dp(16));
        background.setColor(bannerBgColor);
        banner.setBackground(background);

        TextView hint = new TextView(this);
        LinearLayout.LayoutParams hintParams = new LinearLayout.LayoutParams(
                0,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                1f);
        hintParams.setMarginEnd(dp(8));
        hint.setLayoutParams(hintParams);
        hint.setText(GboardMods.getString(this, "bin0culars_gboard_restart_hint"));
        hint.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        hint.setTextColor(bannerTextColor);
        banner.addView(hint);

        Button restartButton = new Button(this, null, R.attr.borderlessButtonStyle);
        restartButton.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        restartButton.setText(GboardMods.getString(this, "bin0culars_gboard_restart"));
        restartButton.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        restartButton.setTypeface(Typeface.DEFAULT_BOLD);
        restartButton.setAllCaps(false);
        restartButton.setMinimumHeight(0);
        restartButton.setMinimumWidth(0);
        restartButton.setPaddingRelative(dp(12), dp(6), dp(12), dp(6));
        restartButton.setTextColor(bannerButtonColor);
        restartButton.setOnClickListener(v -> Process.killProcess(Process.myPid()));
        banner.addView(restartButton);

        return banner;
    }

    private LinearLayout createCardContainer() {
        LinearLayout card = new LinearLayout(this);
        LinearLayout.LayoutParams cardParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        cardParams.setMargins(dp(16), 0, dp(16), dp(8));
        card.setLayoutParams(cardParams);
        card.setOrientation(LinearLayout.VERTICAL);

        GradientDrawable cardBg = new GradientDrawable();
        cardBg.setShape(GradientDrawable.RECTANGLE);
        cardBg.setCornerRadius(dp(20));
        cardBg.setColor(cardColor);
        card.setBackground(cardBg);
        card.setClipToOutline(true);
        return card;
    }

    private View createCardDivider() {
        View divider = new View(this);
        LinearLayout.LayoutParams divParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                Math.max(1, dp(0.5f)));
        divParams.setMargins(dp(16), 0, dp(16), 0);
        divider.setLayoutParams(divParams);
        divider.setBackgroundColor(dividerColor);
        return divider;
    }

    private View buildSectionCard(
            List<SettingEntry> entries,
            boolean showBreadcrumb,
            String scrollToKey,
            View[] targetRowOut) {
        LinearLayout card = createCardContainer();
        for (int i = 0; i < entries.size(); i++) {
            if (i > 0) {
                card.addView(createCardDivider());
            }
            SettingEntry entry = entries.get(i);
            View row = buildSettingRow(entry, showBreadcrumb);
            card.addView(row);
            if (targetRowOut != null && scrollToKey != null && scrollToKey.equals(entry.key)) {
                targetRowOut[0] = row;
            }
        }
        return card;
    }

    private View buildSettingRow(SettingEntry entry, boolean showBreadcrumb) {
        LinearLayout row = new LinearLayout(this);
        row.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setMinimumHeight(dp(64));
        row.setPaddingRelative(dp(16), dp(14), dp(16), dp(14));
        row.setClickable(true);
        row.setFocusable(true);
        applySelectableBackground(row);

        LinearLayout textColumn = new LinearLayout(this);
        LinearLayout.LayoutParams textParams = new LinearLayout.LayoutParams(
                0,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                1f);
        textParams.setMarginEnd(dp(16));
        textColumn.setLayoutParams(textParams);
        textColumn.setOrientation(LinearLayout.VERTICAL);

        if (showBreadcrumb) {
            TextView breadcrumbView = new TextView(this);
            LinearLayout.LayoutParams bcParams = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);
            bcParams.bottomMargin = dp(2);
            breadcrumbView.setLayoutParams(bcParams);
            String sectionTitle = GboardMods.getString(this, "bin0culars_gboard_section_" + entry.sectionId);
            breadcrumbView.setText(!sectionTitle.isEmpty() ? sectionTitle : entry.sectionId);
            breadcrumbView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
            breadcrumbView.setTextColor(accentColor);
            textColumn.addView(breadcrumbView);
        }

        TextView titleView = new TextView(this);
        titleView.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        String title = GboardMods.getString(this, "bin0culars_gboard_" + entry.key + "_title");
        titleView.setText(!title.isEmpty() ? title : entry.key);
        titleView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        titleView.setTextColor(primaryTextColor);
        textColumn.addView(titleView);

        String summary = GboardMods.getString(this, "bin0culars_gboard_" + entry.key + "_summary");
        if (!summary.isEmpty()) {
            TextView summaryView = new TextView(this);
            LinearLayout.LayoutParams summaryParams = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);
            summaryParams.topMargin = dp(2);
            summaryView.setLayoutParams(summaryParams);
            summaryView.setText(summary);
            summaryView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
            summaryView.setTextColor(secondaryTextColor);
            textColumn.addView(summaryView);
        }

        boolean enabled = GboardMods.isEnabled(entry.key);
        TextView textLine = entry.textPref != null ? buildTextPreview(entry, enabled) : null;
        if (textLine != null) {
            textColumn.addView(textLine);
        }
        View sliderRow = entry.slider != null ? buildSliderRow(entry, enabled) : null;
        if (sliderRow != null) {
            textColumn.addView(sliderRow);
        }

        row.addView(textColumn);

        Switch switchView = new Switch(this);
        switchView.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        switchView.setChecked(enabled);
        if (showBreadcrumb) {
            // In search results the switch toggles in place while tapping the row opens its section.
            switchView.setClickable(true);
            switchView.setFocusable(true);
            switchView.setMinimumHeight(dp(48));
            switchView.setMinimumWidth(dp(48));
            switchView.setOnCheckedChangeListener((buttonView, isChecked) ->
                    applySwitchToggle(entry, isChecked, textLine, sliderRow));
            row.addView(switchView);
            row.setOnClickListener(v -> showSection(entry.sectionId, entry.key));
        } else {
            switchView.setClickable(false);
            switchView.setFocusable(false);
            row.addView(switchView);
            row.setOnClickListener(v -> {
                boolean next = !switchView.isChecked();
                switchView.setChecked(next);
                applySwitchToggle(entry, next, textLine, sliderRow);
            });
        }

        return row;
    }

    private void applySwitchToggle(SettingEntry entry, boolean next, TextView textLine, View sliderRow) {
        GboardMods.setEnabled(entry.key, next);
        if (textLine != null) {
            textLine.setVisibility(next ? View.VISIBLE : View.GONE);
            if (next) {
                updateTextPreview(textLine, entry.textPref);
            }
        }
        if (sliderRow != null) {
            sliderRow.setVisibility(next ? View.VISIBLE : View.GONE);
        }
        changed = true;
        showRestartBanner();
    }

    private View buildSliderRow(SettingEntry entry, boolean visible) {
        Slider slider = entry.slider;
        int steps = (slider.max - slider.min) / slider.step;
        int currentValue = GboardMods.getSliderValue(entry.key);
        int initialProgress = Math.max(0, Math.min(steps, (currentValue - slider.min + slider.step / 2) / slider.step));
        int displayValue = slider.min + initialProgress * slider.step;
        String format = GboardMods.getString(this, "bin0culars_gboard_" + entry.key + "_slider_format");

        LinearLayout sliderRow = new LinearLayout(this);
        LinearLayout.LayoutParams rowParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        rowParams.topMargin = dp(8);
        sliderRow.setLayoutParams(rowParams);
        sliderRow.setOrientation(LinearLayout.HORIZONTAL);
        sliderRow.setGravity(Gravity.CENTER_VERTICAL);
        sliderRow.setVisibility(visible ? View.VISIBLE : View.GONE);

        SeekBar seekBar = new SeekBar(this);
        seekBar.setLayoutParams(new LinearLayout.LayoutParams(
                0,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                1f));
        seekBar.setPaddingRelative(seekBar.getPaddingStart(), dp(6), seekBar.getPaddingEnd(), dp(6));
        ColorStateList accentTint = ColorStateList.valueOf(accentColor);
        seekBar.setThumbTintList(accentTint);
        seekBar.setProgressTintList(accentTint);
        seekBar.setMax(steps);
        seekBar.setProgress(initialProgress);
        sliderRow.addView(seekBar);

        TextView valueLabel = new TextView(this);
        LinearLayout.LayoutParams labelParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        labelParams.setMarginStart(dp(8));
        valueLabel.setLayoutParams(labelParams);
        valueLabel.setMinWidth(dp(64));
        valueLabel.setGravity(Gravity.END | Gravity.CENTER_VERTICAL);
        valueLabel.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        valueLabel.setTextColor(secondaryTextColor);
        valueLabel.setText(formatSliderValue(format, displayValue));
        sliderRow.addView(valueLabel);

        seekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar bar, int progress, boolean fromUser) {
                int value = slider.min + progress * slider.step;
                valueLabel.setText(formatSliderValue(format, value));
            }

            @Override
            public void onStartTrackingTouch(SeekBar bar) {
            }

            @Override
            public void onStopTrackingTouch(SeekBar bar) {
                int value = slider.min + bar.getProgress() * slider.step;
                GboardMods.setSliderValue(entry.key, value);
                changed = true;
                showRestartBanner();
            }
        });

        return sliderRow;
    }

    private String formatSliderValue(String format, int value) {
        if (format == null || format.isEmpty()) {
            return String.valueOf(value);
        }
        try {
            return String.format(format, value);
        } catch (RuntimeException ignored) {
            return String.valueOf(value);
        }
    }

    private TextView buildTextPreview(SettingEntry entry, boolean visible) {
        TextView textLine = new TextView(this);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        params.topMargin = dp(2);
        textLine.setLayoutParams(params);
        textLine.setSingleLine(true);
        textLine.setEllipsize(TextUtils.TruncateAt.END);
        textLine.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        textLine.setMinimumHeight(dp(48));
        textLine.setGravity(Gravity.CENTER_VERTICAL);
        textLine.setPaddingRelative(0, dp(8), dp(8), dp(8));
        textLine.setClickable(true);
        textLine.setFocusable(true);
        applySelectableBackground(textLine);
        updateTextPreview(textLine, entry.textPref);
        textLine.setVisibility(visible ? View.VISIBLE : View.GONE);
        textLine.setOnClickListener(v -> showTextEditDialog(entry, textLine));
        return textLine;
    }

    private void updateTextPreview(TextView textLine, String prefKey) {
        String current = GboardMods.getGboardText(this, prefKey);
        if (current.isEmpty()) {
            textLine.setText(GboardMods.getString(this, "bin0culars_gboard_text_empty"));
            textLine.setTextColor(secondaryTextColor);
        } else {
            textLine.setText(current);
            textLine.setTextColor(accentColor);
        }
    }

    private void showTextEditDialog(SettingEntry entry, TextView textLine) {
        hideKeyboard(searchInput);
        String title = GboardMods.getString(this, "bin0culars_gboard_" + entry.key + "_text_title");
        if (title.isEmpty()) {
            title = GboardMods.getString(this, "bin0culars_gboard_" + entry.key + "_title");
        }
        if (title.isEmpty()) {
            title = entry.key;
        }

        TextView titleView = new TextView(this);
        titleView.setText(title);
        titleView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 20);
        titleView.setTypeface(Typeface.DEFAULT_BOLD);
        titleView.setTextColor(primaryTextColor);
        titleView.setPaddingRelative(dp(24), dp(20), dp(24), dp(8));

        FrameLayout container = new FrameLayout(this);
        container.setPaddingRelative(dp(24), dp(8), dp(24), dp(4));

        EditText editText = new EditText(this);
        editText.setLayoutParams(new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        editText.setInputType(
                InputType.TYPE_CLASS_TEXT
                        | InputType.TYPE_TEXT_FLAG_MULTI_LINE
                        | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
        editText.setMinLines(2);
        editText.setMaxLines(6);
        editText.setGravity(Gravity.TOP | Gravity.START);
        editText.setFilters(new InputFilter[] { new InputFilter.LengthFilter(MAX_TEXT_LENGTH) });
        editText.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        editText.setTextColor(primaryTextColor);
        editText.setHintTextColor(secondaryTextColor);
        editText.setPaddingRelative(dp(14), dp(12), dp(14), dp(12));

        GradientDrawable inputBg = new GradientDrawable();
        inputBg.setShape(GradientDrawable.RECTANGLE);
        inputBg.setCornerRadius(dp(12));
        inputBg.setColor(bgColor);
        inputBg.setStroke(Math.max(1, dp(1)), dividerColor);
        editText.setBackground(inputBg);

        String hint = GboardMods.getString(this, "bin0culars_gboard_" + entry.key + "_text_hint");
        if (!hint.isEmpty()) {
            editText.setHint(hint);
        }
        editText.setText(GboardMods.getGboardText(this, entry.textPref));
        editText.setSelection(editText.getText().length());
        container.addView(editText);

        AlertDialog dialog = new AlertDialog.Builder(this, R.style.Theme_DeviceDefault_Dialog_Alert)
                .setCustomTitle(titleView)
                .setView(container)
                .setPositiveButton(GboardMods.getString(this, "bin0culars_gboard_text_save"), (d, which) -> {
                    String value = editText.getText().toString().trim();
                    GboardMods.setGboardText(this, entry.textPref, value);
                    updateTextPreview(textLine, entry.textPref);
                })
                .setNegativeButton(GboardMods.getString(this, "bin0culars_gboard_text_cancel"), null)
                .setNeutralButton(GboardMods.getString(this, "bin0culars_gboard_text_clear"), (d, which) -> {
                    GboardMods.setGboardText(this, entry.textPref, "");
                    updateTextPreview(textLine, entry.textPref);
                })
                .create();

        Window dialogWindow = dialog.getWindow();
        if (dialogWindow != null) {
            GradientDrawable dialogBg = new GradientDrawable();
            dialogBg.setShape(GradientDrawable.RECTANGLE);
            dialogBg.setCornerRadius(dp(24));
            dialogBg.setColor(cardColor);
            dialogWindow.setBackgroundDrawable(new InsetDrawable(dialogBg, dp(16)));
            dialogWindow.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_VISIBLE);
        }

        dialog.show();
        editText.requestFocus();

        for (int which : new int[] {
                DialogInterface.BUTTON_POSITIVE,
                DialogInterface.BUTTON_NEGATIVE,
                DialogInterface.BUTTON_NEUTRAL
        }) {
            Button button = dialog.getButton(which);
            if (button != null) {
                button.setTextColor(accentColor);
            }
        }
    }

    private void highlightRow(View row) {
        Drawable originalBg = row.getBackground();
        int r = Color.red(accentColor);
        int g = Color.green(accentColor);
        int b = Color.blue(accentColor);
        ValueAnimator animator = ValueAnimator.ofInt(FLASH_ALPHA_START, 0);
        animator.setDuration(FLASH_DURATION_MS);
        animator.addUpdateListener(anim ->
                row.setBackgroundColor(Color.argb((int) anim.getAnimatedValue(), r, g, b)));
        animator.addListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(Animator animation) {
                row.setBackground(originalBg);
            }

            @Override
            public void onAnimationCancel(Animator animation) {
                row.setBackground(originalBg);
            }
        });
        animator.start();
    }

    private void hideKeyboard(View view) {
        if (view == null) {
            return;
        }
        InputMethodManager imm = getSystemService(InputMethodManager.class);
        if (imm != null) {
            imm.hideSoftInputFromWindow(view.getWindowToken(), 0);
        }
        view.clearFocus();
    }

    private void showRestartBanner() {
        if (restartBanner.getVisibility() == View.VISIBLE) {
            return;
        }
        restartBanner.setVisibility(View.VISIBLE);
        restartBanner.setAlpha(0f);
        restartBanner.setTranslationY(dp(24));
        restartBanner.animate().alpha(1f).translationY(0f).setDuration(200).start();
        updateContentBottomPadding();
    }

    private void updateContentBottomPadding() {
        int topPadding = currentSectionId != null ? dp(12) : dp(4);
        int bottomPadding = dp(24);
        if (restartBanner.getVisibility() == View.VISIBLE && restartBanner.getHeight() > 0) {
            bottomPadding += restartBanner.getHeight() + dp(16);
        }
        if (contentLayout.getPaddingTop() != topPadding
                || contentLayout.getPaddingBottom() != bottomPadding) {
            contentLayout.setPadding(0, topPadding, 0, bottomPadding);
        }
    }

    private void applySelectableBackground(View view) {
        applySelectableBackground(view, R.attr.selectableItemBackground);
    }

    private void applySelectableBackground(View view, int attr) {
        TypedValue typedValue = new TypedValue();
        if (getTheme().resolveAttribute(attr, typedValue, true)
                && typedValue.resourceId != 0) {
            view.setBackgroundResource(typedValue.resourceId);
        }
    }

    private List<SettingEntry> filterBySection(List<SettingEntry> entries, String sectionId) {
        List<SettingEntry> result = new ArrayList<>();
        for (SettingEntry entry : entries) {
            if (sectionId.equals(entry.sectionId)) {
                result.add(entry);
            }
        }
        return result;
    }

    private int dp(float value) {
        return (int) TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP,
                value,
                getResources().getDisplayMetrics());
    }
}
