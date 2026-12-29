/*
 * Forked from https://github.com/SysAdminDoc/HushThreads at b141524 (GPL-3.0),
 * modified for HushTelegram (Telegram), 2026. The header, notice, chips and the restart and undo
 * bars from HushThreads at b23e5e6, which carries HushGram's settings look
 * (https://github.com/SysAdminDoc/HushGram).
 *
 * Forked from https://github.com/SysAdminDoc/Hushfacebook at c15d4f79 (GPL-3.0),
 * modified for HushThreads (Threads), 2026.
 *
 * Copyright 2026 Hushfacebook contributors
 * https://github.com/SysAdminDoc/Hushfacebook
 *
 * Built on SysAdminDoc/hushfeed (GPL-3.0).
 */
package app.hushtelegram.extension.telegram.settings;

import android.app.Dialog;
import android.app.DialogFragment;
import android.content.Context;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.InsetDrawable;
import android.graphics.drawable.RippleDrawable;
import android.os.Build;
import android.os.Bundle;
import android.text.Editable;
import android.text.InputType;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowInsets;
import android.view.accessibility.AccessibilityNodeInfo;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;

import androidx.annotation.Nullable;

import app.hushtelegram.extension.shared.L10n;
import app.hushtelegram.extension.shared.Logger;
import app.hushtelegram.extension.telegram.misc.MainTabs;
import app.hushtelegram.extension.telegram.misc.PinnedSearch;
import app.hushtelegram.extension.telegram.misc.TranslateBar;

/**
 * The HushTelegram screen: a full screen, black dialog with a bar holding the back arrow, the
 * header and the notice about your account on the main page, the search, the chips on a section's
 * page and the preference list, with Tap to apply changes and Undo under it. It is a framework
 * dialog fragment, so it needs no activity of its own and Back closes it.
 */
@SuppressWarnings("deprecation") // Framework fragments are what the shared preference code builds on.
public final class SettingsDialog extends DialogFragment {
    private Context settingsContext;

    @Override
    public Context getContext() {
        Context base = super.getContext();
        if (base == null) return null;
        if (!(settingsContext instanceof android.view.ContextThemeWrapper)
                || ((android.view.ContextThemeWrapper) settingsContext).getBaseContext() != base)
            settingsContext = HushTelegramPreferenceFragment.themed(base);
        return settingsContext;
    }

    @Override
    public void onDetach() {
        settingsContext = null;
        super.onDetach();
    }
    /**
     * The preference list's container. Fixed, because the child manager saves the page with this
     * id and puts it back into a view with the same id after rotation or process recreation. A
     * fresh View.generateViewId() on each onCreateView left the restored page no container.
     * Outside both the generated-id range and aapt's 0x7f ids, and nothing else in this dialog
     * carries an id.
     */
    static final int CONTAINER_ID = 0x48464301;
    static final String PAGE_TITLE = "hushtelegram_page_title";
    static final String SEARCH_BUTTON = "hushtelegram_search_button";
    /** The argument naming the page the screen opens on: a route of {@link SettingsNavigation}. */
    static final String START_PAGE = "hushtelegram_start_page";

    /** Marks the toolbar's Pause, Resume or Undo button. */
    static final String PAUSE_ACTION = "hushtelegram_toolbar_pause";
    /** Tags of the screen's own parts, for the tests. */
    static final String RISK_NOTICE = "hushtelegram_risk_notice";
    static final String RISK_GOT_IT = "hushtelegram_risk_got_it";
    static final String RISK_SEE_THEM = "hushtelegram_risk_see_them";
    static final String RESTART_BAR = "hushtelegram_restart_bar";
    static final String RESTART_STATUS = "hushtelegram_restart_status";
    static final String UNDO_BAR = "hushtelegram_undo_bar";
    static final String UNDO_ACTION = "hushtelegram_undo_action";
    static final String VIEW_TOGGLE = "hushtelegram_view_toggle";
    static final String SEARCH_BOX = "hushtelegram_search_box";
    /** Material green 800 in every look; white bold text reads on it at 5.1:1. */
    static final int RESTART_GREEN = 0xFF2E7D32;
    /** The restart glyph's tile and the press ripple on the green. */
    static final int RESTART_TINT = 0x40FFFFFF;
    /** The green button's corners, rounder than the 12 dp cards it floats over. */
    static final int RESTART_RADIUS_DP = 14;
    static final int UNDO_SHOWN_MS = 8000;

    private HeaderColumn column;
    private View riskNotice;
    /** The notice's See them, while the build has a switch with a red ! for it to find. */
    private TextView seeThem;
    /** The bar's name for the page on show: HushTelegram's, a category's, or the search's. */
    private TextView pageTitle;
    /** HushTelegram's logo before its name in the bar, on the main page. */
    private ImageView logo;
    /** At the bar's end on every page: opens the search field, which folds away until then. */
    private android.widget.ImageButton searchButton;
    /** Whether the bar's search button opened the field, which stays open while it has words. */
    private boolean searchOpened;
    /** Pause, Resume or Undo, which {@link SettingsNavigation} labels and shows on the main page. */
    Button pauseAction;
    private LinearLayout searchBox;
    private EditText search;
    private TextView results;
    private TextView restartStatus;
    private CategoryStrip strip;
    private TextView restartBar;
    private LinearLayout undoBar;
    private TextView undoMessage;
    @Nullable private Runnable undoAction;
    private final Runnable undoExpired = this::hideUndo;
    private LinearLayout viewToggle;
    private ImageView viewToggleIcon;
    private TextView viewToggleLabel;
    private CharSequence pageName = "HushTelegram";
    private boolean onHome = true;
    private int found;
    private final Runnable showFound = () -> {
        String count = L10n.quantity(results.getContext(), found, "%1$d setting found", "%1$d settings found", found);
        results.setVisibility(View.VISIBLE);
        if (!count.contentEquals(results.getText())) results.setText(count);
    };
    private boolean settingSearch;

    /**
     * The screen, opening on [page] when nothing saved says otherwise: the page a restart from
     * Tap to apply changes left. Null or empty opens the main page.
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

    /** The page this screen was asked to open on, or "" for the main page. */
    String startPage() {
        Bundle arguments = getArguments();
        return arguments == null ? "" : arguments.getString(START_PAGE, "");
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setStyle(STYLE_NO_TITLE, ScreenColors.THEME);
    }

    @Override
    public Dialog onCreateDialog(Bundle savedInstanceState) {
        // What the framework's own onCreateDialog builds, with Back first ending a search or taking
        // a page back to the main page. Dialog's back callback on Android 13 and newer ends in
        // onBackPressed as well, so this covers the gesture and the key alike.
        Dialog dialog = new Dialog(getContext(), getTheme()) {
            @Override
            public void onBackPressed() {
                HushTelegramPreferenceFragment page = page();
                if (page != null && page.backFromJump()) return;
                super.onBackPressed();
            }
        };
        Window window = dialog.getWindow();
        if (window != null) {
            window.setBackgroundDrawable(new android.graphics.drawable.ColorDrawable(ScreenColors.DEFAULT.background));
            window.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
            // With three-button navigation Android lays a grey scrim under the buttons; the
            // screen is black edge to edge, so the scrim only shows as a grey band. Android 9 has
            // no scrim to turn off.
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) window.setNavigationBarContrastEnforced(false);
            window.setSoftInputMode(android.view.WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
        }
        return dialog;
    }

    /** The settings page this dialog holds, or null before it's attached. */
    @Nullable
    private HushTelegramPreferenceFragment page() {
        Object page = getChildFragmentManager().findFragmentById(CONTAINER_ID);
        return page instanceof HushTelegramPreferenceFragment ? (HushTelegramPreferenceFragment) page : null;
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup parent, Bundle savedInstanceState) {
        ScreenColors palette = ScreenColors.DEFAULT;
        // The column scrolls; the restart and undo bars stay under it at the foot of the screen.
        LinearLayout frame = new LinearLayout(getContext());
        frame.setOrientation(LinearLayout.VERTICAL);
        frame.setLayoutDirection(getResources().getConfiguration().getLayoutDirection());
        frame.setBackgroundColor(palette.background);
        HeaderColumn root = new HeaderColumn(getContext());
        column = root;
        frame.addView(root, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1));

        LinearLayout bar = new LinearLayout(getContext());
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        // Start and end, not left and right: in a right-to-left language the bar is mirrored.
        bar.setPaddingRelative(dp(4), dp(4), dp(4), dp(4));

        android.widget.ImageButton back = new android.widget.ImageButton(getContext());
        android.graphics.drawable.Drawable arrow = SettingsIcons.icon(getContext(), SettingsIcons.BACK, palette.title);
        arrow.setBounds(0, 0, dp(24), dp(24));
        arrow.setLayoutDirection(rightToLeft() ? View.LAYOUT_DIRECTION_RTL : View.LAYOUT_DIRECTION_LTR);
        back.setImageDrawable(arrow);
        back.setPadding(dp(12), dp(12), dp(12), dp(12));
        back.setBackground(palette.control(back, palette.background, ScreenColors.BUTTON_RADIUS, false));
        back.setMinimumWidth(dp(48));
        back.setMinimumHeight(dp(48));
        back.setContentDescription(L10n.t(getContext(), "Back"));
        // A screen reader calls it a button, as it would the back arrow of any other screen.
        back.setAccessibilityDelegate(new View.AccessibilityDelegate() {
            @Override
            public void onInitializeAccessibilityNodeInfo(View host, AccessibilityNodeInfo info) {
                super.onInitializeAccessibilityNodeInfo(host, info);
                info.setClassName(Button.class.getName());
            }
        });
        back.setOnClickListener(v -> {
            HushTelegramPreferenceFragment page = page();
            if (page != null && page.backFromJump()) return;
            SettingsEntry.onClosedByUser();
            dismissAllowingStateLoss();
        });
        bar.addView(back, new LinearLayout.LayoutParams(dp(48), dp(48)));
        // HushTelegram's logo before its name on the main page (the 2026-12-28 redesign).
        logo = SettingsHeader.logo(getContext(), palette);
        LinearLayout.LayoutParams logoSpace = new LinearLayout.LayoutParams(
                dp(SettingsHeader.LOGO_DP + 4), dp(SettingsHeader.LOGO_DP));
        logoSpace.setMarginEnd(dp(SettingsHeader.LOGO_GAP_DP - 8));
        bar.addView(logo, logoSpace);

        // The bar names what's on show: HushTelegram beside its logo on the main page, a category's
        // name on its page, and "Search settings" while a search is typed. Plain, in the title
        // colour on one line: the gradient it wore drew the eye from the settings under it.
        pageTitle = new TextView(getContext());
        pageTitle.setTag(PAGE_TITLE);
        pageTitle.setText("HushTelegram");
        pageTitle.setTextColor(palette.title);
        pageTitle.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        pageTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, SettingsHeader.NAME_SP);
        pageTitle.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_START);
        pageTitle.setIncludeFontPadding(false);
        pageTitle.setMaxLines(1);
        pageTitle.setAccessibilityHeading(true);
        pageTitle.setPaddingRelative(dp(8), dp(8), dp(8), dp(8));
        // Autosize shrinks a long title only after its height is measured, so the bar kept a shrunk
        // title's height once "HushTelegram" came back at full size, and the list under it moved.
        // The title keeps the height of one full-size line, with a shrunk one centred in it.
        pageTitle.measure(View.MeasureSpec.UNSPECIFIED, View.MeasureSpec.UNSPECIFIED);
        pageTitle.setMinHeight(pageTitle.getMeasuredHeight());
        pageTitle.setGravity(Gravity.CENTER_VERTICAL | Gravity.START);
        // A long name shrinks to fit rather than lose its end.
        SettingsHeader.fitName(pageTitle);

        pauseAction = new Button(getContext());
        pauseAction.setTag(PAUSE_ACTION);
        pauseAction.setAllCaps(false);
        pauseAction.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        pauseAction.setTextColor(palette.heading);
        pauseAction.setBackground(new InsetDrawable(palette.control(pauseAction,
                palette.background, ScreenColors.BUTTON_RADIUS, true), 0, dp(6), 0, dp(6)));
        pauseAction.setMinWidth(dp(48));
        pauseAction.setMinHeight(dp(48));
        pauseAction.setMinimumWidth(dp(48));
        pauseAction.setMinimumHeight(dp(48));
        pauseAction.setPadding(dp(14), 0, dp(14), 0);
        pauseAction.setVisibility(View.GONE);
        // From one and a half times the text size the title and Pause share one line badly, so
        // Pause goes under the title there.
        if (getResources().getConfiguration().fontScale >= 1.5f) {
            LinearLayout stack = new LinearLayout(getContext());
            stack.setOrientation(LinearLayout.VERTICAL);
            stack.addView(pageTitle, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT));
            stack.addView(pauseAction, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT));
            bar.addView(stack, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        } else {
            bar.addView(pageTitle, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
            bar.addView(pauseAction, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT));
        }
        searchButton = searchButton(palette);
        bar.addView(searchButton, new LinearLayout.LayoutParams(dp(48), dp(48)));
        root.addView(bar);
        View divider = new View(getContext());
        divider.setBackgroundColor(palette.outline);
        divider.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        root.addView(divider, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(1)));
        // The bar and its line stay put while the notice, the search and the list scroll under them.
        root.pin(2);

        riskNotice = buildRiskNotice(root, palette);
        buildSearch(root);
        restartStatus = liveStatus(root, RESTART_STATUS);
        strip = new CategoryStrip(getContext(), palette);
        strip.setVisibility(View.GONE);
        root.addView(strip, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));

        FrameLayout container = new FrameLayout(getContext());
        container.setId(CONTAINER_ID);
        // The column gives it the height below the bar.
        root.addView(container, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0));

        restartBar = restartBar();
        LinearLayout.LayoutParams restartSpace = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        restartSpace.setMargins(dp(ScreenColors.CARD_INSET), dp(8), dp(ScreenColors.CARD_INSET), dp(8));
        frame.addView(restartBar, restartSpace);
        undoBar = undoBar(palette);
        LinearLayout.LayoutParams undoSpace = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        undoSpace.setMargins(dp(ScreenColors.CARD_INSET), dp(4), dp(ScreenColors.CARD_INSET), dp(8));
        frame.addView(undoBar, undoSpace);

        root.setOnScrollChangeListener((view, x, y, oldX, oldY) -> {
            showBarTitle();
            strip.pin(root.stuck());
        });
        root.addOnLayoutChangeListener((view, left, top, right, bottom, oldLeft, oldTop, oldRight, oldBottom)
                -> showBarTitle());
        // Telegram targets a recent API, so its windows are edge to edge: keep the bars and the
        // keyboard off the content.
        frame.setOnApplyWindowInsetsListener((view, insets) -> {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                android.graphics.Insets bars = insets.getInsets(WindowInsets.Type.systemBars() | WindowInsets.Type.ime());
                view.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            } else {
                // Android 9 and 10 have no inset types; their system window insets hold the
                // keyboard too, with the window set to resize for it.
                view.setPadding(insets.getSystemWindowInsetLeft(), insets.getSystemWindowInsetTop(),
                        insets.getSystemWindowInsetRight(), insets.getSystemWindowInsetBottom());
            }
            return insets;
        });
        return frame;
    }

    /**
     * About your account, under the bar on the main page until Got it: one line on what the red !
     * means (the 2026-12-28 redesign, so the settings start higher on the page), See them, which
     * lists those switches, and Got it, which takes the card off for good. The whole warning is
     * under About.
     */
    private View buildRiskNotice(LinearLayout root, ScreenColors palette) {
        Context context = getContext();
        LinearLayout card = new LinearLayout(context);
        card.setTag(RISK_NOTICE);
        card.setOrientation(LinearLayout.HORIZONTAL);
        card.setPaddingRelative(dp(16), dp(14), dp(16), dp(6));
        GradientDrawable surface = new GradientDrawable();
        surface.setColor(palette.card);
        surface.setCornerRadius(dp(ScreenColors.CARD_RADIUS));
        // Borderless, like the groups under it.
        card.setBackground(surface);
        ImageView bang = new ImageView(context);
        bang.setImageDrawable(new TelegramSees.Bang(palette.danger, getResources().getDisplayMetrics().density));
        bang.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        LinearLayout.LayoutParams bangSpace = new LinearLayout.LayoutParams(dp(24), dp(24));
        bangSpace.setMarginEnd(dp(14));
        bangSpace.topMargin = dp(2);
        card.addView(bang, bangSpace);
        LinearLayout texts = new LinearLayout(context);
        texts.setOrientation(LinearLayout.VERTICAL);
        card.addView(texts, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        TextView title = new TextView(context);
        title.setText(L10n.t(context, "About your account"));
        title.setTextColor(palette.title);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        title.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        title.setAccessibilityHeading(true);
        texts.addView(title);
        TextView text = new TextView(context);
        text.setText(shortRiskText());
        text.setTextColor(palette.summary);
        text.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        text.setLineSpacing(dp(2), 1);
        LinearLayout.LayoutParams textSpace = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        textSpace.topMargin = dp(4);
        texts.addView(text, textSpace);
        // Side by side at the card's end; stacked when large text leaves no room for both.
        LinearLayout actions = new LinearLayout(context);
        boolean largeText = getResources().getConfiguration().fontScale >= 1.5f;
        actions.setOrientation(largeText ? LinearLayout.VERTICAL : LinearLayout.HORIZONTAL);
        actions.setGravity(Gravity.END);
        seeThem = noticeAction(palette, RISK_SEE_THEM, L10n.t(context, "See them"));
        seeThem.setOnClickListener(tapped -> seeMarkedSwitches());
        actions.addView(seeThem);
        TextView gotIt = noticeAction(palette, RISK_GOT_IT, L10n.t(context, "Got it"));
        gotIt.setOnClickListener(tapped -> dismissRiskNotice());
        actions.addView(gotIt);
        texts.addView(actions, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        LinearLayout.LayoutParams place = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        place.setMargins(dp(ScreenColors.CARD_INSET), dp(4), dp(ScreenColors.CARD_INSET), dp(10));
        root.addView(card, place);
        card.setVisibility(riskNoticeDue() ? View.VISIBLE : View.GONE);
        return card;
    }

    /** One of the notice's text buttons, read as a button by TalkBack. */
    private TextView noticeAction(ScreenColors palette, String tag, String label) {
        TextView action = new TextView(getContext());
        action.setTag(tag);
        action.setText(label);
        // The heading blue reads at 7:1 on the card.
        action.setTextColor(palette.heading);
        action.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        action.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        action.setGravity(Gravity.CENTER);
        action.setMinWidth(dp(64));
        action.setMinimumWidth(dp(64));
        action.setMinHeight(dp(48));
        action.setMinimumHeight(dp(48));
        action.setPaddingRelative(dp(12), 0, dp(12), 0);
        action.setFocusable(true);
        action.setClickable(true);
        GradientDrawable focus = new GradientDrawable();
        focus.setColor(android.graphics.Color.TRANSPARENT);
        focus.setCornerRadius(dp(12));
        focus.setStroke(dp(2), palette.interactionOutline(android.graphics.Color.TRANSPARENT));
        action.setBackground(new RippleDrawable(ScreenColors.interactionRipple(palette.heading), focus, null));
        action.setAccessibilityDelegate(new View.AccessibilityDelegate() {
            @Override
            public void onInitializeAccessibilityNodeInfo(View host, AccessibilityNodeInfo info) {
                super.onInitializeAccessibilityNodeInfo(host, info);
                info.setClassName(Button.class.getName());
            }
        });
        return action;
    }

    /** The notice's one line under its title: what the red ! means, with no claim about bans. */
    static String shortRiskText() {
        return L10n.t("Telegram can see the switches with a red !, so leave those off if you'd rather keep that private.");
    }

    /**
     * See them: Search opens with the red line in it, which every switch Telegram can see carries,
     * so the list shows those switches. There's no page of them to open instead.
     */
    private void seeMarkedSwitches() {
        searchOpened = true;
        search.setText(TelegramSees.line());
        search.setSelection(search.length());
        showSearchBox();
        showBarTitle();
    }

    /** Whether the build has a switch with a red ! for See them to find. */
    private boolean marksInBuild() {
        HushTelegramPreferenceFragment page = page();
        if (page == null) return false;
        for (String key : TelegramSees.KEYS) if (page.findPreference(key) != null) return true;
        return false;
    }

    /**
     * The whole warning, in the dialog About your account under About opens. Nobody has reported a
     * Telegram ban for these patches, so it says so, and it claims no rule of Telegram's it can't
     * point to.
     */
    static String riskText() {
        return L10n.t("HushTelegram is a changed version of Telegram's app. So far we haven't seen any reports of "
                + "Telegram accounts being banned for using these patches. Switches with a red ! change what the app "
                + "tells Telegram, so Telegram can see when they're on. Leave those off if you'd rather keep that "
                + "private.");
    }

    private static boolean riskNoticeDue() {
        return !SettingsNavigation.RISK_NOTICE_DISMISSED.get();
    }

    /** Got it: the notice goes now and stays off on every later open. */
    private void dismissRiskNotice() {
        SettingsNavigation.RISK_NOTICE_DISMISSED.save(true);
        riskNotice.setVisibility(View.GONE);
        // Focus was on Got it, which is gone: the first row under it is next in line, the search
        // field being folded away.
        ListView list = getView() == null ? null : getView().findViewById(android.R.id.list);
        View next = list == null ? null : list.getChildAt(0);
        if (next != null) next.performAccessibilityAction(AccessibilityNodeInfo.ACTION_ACCESSIBILITY_FOCUS, null);
    }

    /**
     * Tap to apply changes, under the page and off until a change waits on a restart: green in
     * every look, with white bold text in its middle, the restart glyph on a lighter tile at its
     * start and a white chevron as wide as the tile at its end.
     */
    private TextView restartBar() {
        TextView bar = new TextView(getContext());
        bar.setTag(RESTART_BAR);
        bar.setText(L10n.t(getContext(), "Tap to apply changes"));
        bar.setTextColor(android.graphics.Color.WHITE);
        bar.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        bar.setTypeface(Typeface.create("sans-serif", Typeface.BOLD));
        bar.setGravity(Gravity.CENTER);
        bar.setMinHeight(dp(56));
        bar.setMinimumHeight(dp(56));
        bar.setPaddingRelative(dp(16), dp(12), dp(16), dp(12));
        bar.setCompoundDrawablePadding(dp(14));
        android.graphics.drawable.Drawable glyph = SettingsIcons.icon(getContext(), SettingsIcons.UPDATES,
                android.graphics.Color.WHITE);
        int inset = dp(CategoryTiles.GLYPH_INSET_DP);
        android.graphics.drawable.LayerDrawable tile = new android.graphics.drawable.LayerDrawable(
                new android.graphics.drawable.Drawable[]{
                        CategoryTiles.tile(getContext(), RESTART_TINT, CategoryTiles.RADIUS_DP),
                        new InsetDrawable(glyph, inset)});
        tile.setBounds(0, 0, dp(CategoryTiles.TILE_DP), dp(CategoryTiles.TILE_DP));
        ScreenColors.Chevron chevron = new ScreenColors.Chevron(android.graphics.Color.WHITE, dp(2));
        // As wide as the tile, so the centred text sits in the middle of the bar.
        chevron.setBounds(0, 0, dp(CategoryTiles.TILE_DP), dp(24));
        chevron.setLayoutDirection(rightToLeft() ? View.LAYOUT_DIRECTION_RTL : View.LAYOUT_DIRECTION_LTR);
        bar.setCompoundDrawablesRelative(tile, null, chevron, null);
        GradientDrawable surface = new GradientDrawable();
        surface.setColor(RESTART_GREEN);
        surface.setCornerRadius(dp(RESTART_RADIUS_DP));
        bar.setBackground(new RippleDrawable(android.content.res.ColorStateList.valueOf(RESTART_TINT), surface, surface));
        bar.setElevation(dp(6));
        bar.setFocusable(true);
        bar.setClickable(true);
        bar.setAccessibilityDelegate(new View.AccessibilityDelegate() {
            @Override
            public void onInitializeAccessibilityNodeInfo(View host, AccessibilityNodeInfo info) {
                super.onInitializeAccessibilityNodeInfo(host, info);
                info.setClassName(Button.class.getName());
            }
        });
        bar.setOnClickListener(tapped -> {
            HushTelegramPreferenceFragment page = page();
            if (page != null && page.navigation != null) page.navigation.restartNow();
        });
        bar.setVisibility(View.GONE);
        return bar;
    }

    /** Shows Tap to apply changes while [owed], and takes it away once nothing waits for a restart. */
    void showRestart(boolean owed) {
        int shown = owed ? View.VISIBLE : View.GONE;
        if (restartBar != null && restartBar.getVisibility() != shown) restartBar.setVisibility(shown);
    }

    /**
     * Undo after Reset to defaults, under the page like Tap to apply changes, so the rows stay
     * where they are when it comes and goes. It goes by itself after a while, longer when the
     * phone's accessibility settings ask for more time to act.
     */
    private LinearLayout undoBar(ScreenColors palette) {
        LinearLayout bar = new LinearLayout(getContext());
        bar.setTag(UNDO_BAR);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        bar.setPaddingRelative(dp(16), dp(4), dp(4), dp(4));
        bar.setMinimumHeight(dp(56));
        GradientDrawable surface = new GradientDrawable();
        surface.setColor(palette.card);
        surface.setCornerRadius(dp(ScreenColors.CARD_RADIUS));
        surface.setStroke(Math.max(1, dp(1)), palette.outline);
        bar.setBackground(surface);
        bar.setElevation(dp(4));
        undoMessage = new TextView(getContext());
        undoMessage.setTextColor(palette.title);
        undoMessage.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        undoMessage.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_START);
        // Said when it comes in, as a snackbar is.
        undoMessage.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
        bar.addView(undoMessage, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        TextView undo = new TextView(getContext());
        undo.setTag(UNDO_ACTION);
        undo.setText(L10n.t(getContext(), "Undo"));
        undo.setTextColor(palette.heading);
        undo.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        undo.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        undo.setGravity(Gravity.CENTER);
        undo.setMinWidth(dp(64));
        undo.setMinimumWidth(dp(64));
        undo.setMinHeight(dp(48));
        undo.setMinimumHeight(dp(48));
        undo.setPaddingRelative(dp(16), 0, dp(16), 0);
        undo.setFocusable(true);
        undo.setClickable(true);
        GradientDrawable focus = new GradientDrawable();
        focus.setColor(android.graphics.Color.TRANSPARENT);
        focus.setCornerRadius(dp(12));
        focus.setStroke(dp(2), palette.interactionOutline(android.graphics.Color.TRANSPARENT));
        undo.setBackground(new RippleDrawable(ScreenColors.interactionRipple(palette.heading), focus, null));
        undo.setAccessibilityDelegate(new View.AccessibilityDelegate() {
            @Override
            public void onInitializeAccessibilityNodeInfo(View host, AccessibilityNodeInfo info) {
                super.onInitializeAccessibilityNodeInfo(host, info);
                info.setClassName(Button.class.getName());
            }
        });
        undo.setOnClickListener(tapped -> {
            Runnable action = undoAction;
            hideUndo();
            if (action != null) action.run();
        });
        bar.addView(undo, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        bar.setVisibility(View.GONE);
        return bar;
    }

    /** Shows [message] with Undo under the page; a tap on Undo runs [undo] and takes the bar away. */
    void showUndo(CharSequence message, Runnable undo) {
        if (undoBar == null) return;
        undoMessage.setText(message);
        undoAction = undo;
        undoBar.setVisibility(View.VISIBLE);
        undoBar.removeCallbacks(undoExpired);
        int shown = UNDO_SHOWN_MS;
        android.view.accessibility.AccessibilityManager accessibility = getContext() == null ? null
                : getContext().getSystemService(android.view.accessibility.AccessibilityManager.class);
        if (accessibility != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            shown = accessibility.getRecommendedTimeoutMillis(UNDO_SHOWN_MS,
                    android.view.accessibility.AccessibilityManager.FLAG_CONTENT_TEXT
                            | android.view.accessibility.AccessibilityManager.FLAG_CONTENT_CONTROLS);
        }
        undoBar.postDelayed(undoExpired, shown);
    }

    /** Takes Undo away, if it's there. */
    void hideUndo() {
        if (undoBar == null) return;
        undoBar.removeCallbacks(undoExpired);
        undoAction = null;
        if (undoBar.getVisibility() != View.GONE) undoBar.setVisibility(View.GONE);
    }

    /** Whether Undo is under the page, for the tests. */
    boolean undoShown() {
        return undoBar != null && undoBar.getVisibility() == View.VISIBLE;
    }

    /**
     * A section's page's chips under its search, [current] outlined, held under the bar while the
     * page scrolls; null [chips] takes them away.
     */
    void showChips(@Nullable java.util.List<CategoryStrip.Chip> chips, String current,
                   java.util.function.Consumer<String> pick) {
        if (strip == null || column == null) return;
        if (chips == null) {
            column.stick(null);
            strip.setVisibility(View.GONE);
            strip.pin(false);
            return;
        }
        if (strip.getVisibility() != View.VISIBLE || !current.equals(strip.shown()) || !strip.draws(chips)) {
            strip.show(chips, current, pick);
        }
        strip.setVisibility(View.VISIBLE);
        column.stick(strip);
        strip.pin(column.stuck());
    }

    /** Lets the header follow [list]: it slides up under the bar as the rows scroll. */
    void followList(ListView list) {
        if (column != null) column.follow(list);
    }

    /**
     * The bar names what's on show: "Search settings" while a search is typed, else a category's
     * name beside Back on its page, or HushTelegram's logo and name on the main page. The search
     * button stays at the bar's end on every page.
     */
    private void showBarTitle() {
        if (pageTitle == null || logo == null) return;
        boolean searching = search.length() > 0;
        CharSequence text = searching ? L10n.t("Search settings") : pageName;
        if (!TextUtils.equals(text, pageTitle.getText())) pageTitle.setText(text);
        if (pageTitle.getVisibility() != View.VISIBLE) pageTitle.setVisibility(View.VISIBLE);
        showIfChanged(logo, onHome && !searching && !SettingsHeader.bigText(getContext()));
    }

    /** The name the bar shows now: HushTelegram's, a category's, or the search's title. */
    @Nullable
    View barName() {
        return pageTitle;
    }

    private static void showIfChanged(View view, boolean shown) {
        int visibility = shown ? View.VISIBLE : View.GONE;
        if (view.getVisibility() != visibility) view.setVisibility(visibility);
    }

    /** The bar's search button, read as a button by TalkBack. */
    private android.widget.ImageButton searchButton(ScreenColors palette) {
        android.widget.ImageButton find = new android.widget.ImageButton(getContext());
        find.setTag(SEARCH_BUTTON);
        android.graphics.drawable.Drawable glass = SettingsIcons.icon(getContext(), SettingsIcons.SEARCH, palette.title);
        glass.setBounds(0, 0, dp(24), dp(24));
        find.setImageDrawable(glass);
        find.setPadding(dp(12), dp(12), dp(12), dp(12));
        find.setBackground(palette.control(find, palette.background, ScreenColors.BUTTON_RADIUS, false));
        find.setMinimumWidth(dp(48));
        find.setMinimumHeight(dp(48));
        find.setContentDescription(L10n.t(getContext(), "Search settings"));
        find.setAccessibilityDelegate(new View.AccessibilityDelegate() {
            @Override
            public void onInitializeAccessibilityNodeInfo(View host, AccessibilityNodeInfo info) {
                super.onInitializeAccessibilityNodeInfo(host, info);
                info.setClassName(Button.class.getName());
            }
        });
        find.setOnClickListener(tapped -> openSearch());
        return find;
    }

    /**
     * The bar's search button: the field opens at the top of the page, with the focus and the
     * keyboard in it.
     */
    void openSearch() {
        searchOpened = true;
        showSearchBox();
        if (column != null) column.expand();
        search.requestFocus();
        android.view.inputmethod.InputMethodManager keyboard =
                getContext().getSystemService(android.view.inputmethod.InputMethodManager.class);
        if (keyboard != null) keyboard.showSoftInput(search, android.view.inputmethod.InputMethodManager.SHOW_IMPLICIT);
    }

    /**
     * Folds an opened search field with nothing typed in it away again. Answers whether one was
     * open, so Back folds it before it leaves the page.
     */
    boolean foldSearch() {
        if (!searchOpened || search.length() > 0) return false;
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
        showIfChanged(searchBox, searchOpened || search.length() > 0);
    }

    private void buildSearch(LinearLayout root) {
        ScreenColors palette = ScreenColors.DEFAULT;
        searchBox = new LinearLayout(getContext());
        searchBox.setTag(SEARCH_BOX);
        searchBox.setGravity(Gravity.CENTER_VERTICAL);
        GradientDrawable surface = new GradientDrawable();
        surface.setColor(palette.card);
        surface.setCornerRadius(dp(ScreenColors.CARD_RADIUS));
        surface.setStroke(dp(1), palette.fieldBorder);
        searchBox.setBackground(surface);
        searchBox.setPaddingRelative(dp(16), 0, 0, 0);
        // Folded away until the bar's search button opens it (the 2026-12-28 redesign).
        searchBox.setVisibility(View.GONE);
        ImageView icon = new ImageView(getContext());
        icon.setImageDrawable(SettingsIcons.icon(getContext(), SettingsIcons.SEARCH, palette.summary));
        icon.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        searchBox.addView(icon, new LinearLayout.LayoutParams(dp(24), dp(24)));
        search = new EditText(getContext());
        search.setHint(L10n.t("Search settings"));
        search.setContentDescription(L10n.t("Search settings"));
        search.setSingleLine(true);
        search.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        search.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        search.setImeOptions(android.view.inputmethod.EditorInfo.IME_ACTION_SEARCH
                | android.view.inputmethod.EditorInfo.IME_FLAG_NO_FULLSCREEN
                | android.view.inputmethod.EditorInfo.IME_FLAG_NO_EXTRACT_UI);
        search.setBackground(null);
        search.setTextColor(palette.title);
        search.setHintTextColor(palette.hint);
        palette.paintSelection(search);
        search.setOnFocusChangeListener((view, focused) ->
                surface.setStroke(dp(focused ? 2 : 1), focused ? palette.accent : palette.fieldBorder));
        search.setPaddingRelative(dp(10), dp(8), 0, dp(8));
        search.setMinimumHeight(dp(48));
        // A single-line field can't ellipsize its hint, so at a narrow width or large text the full
        // hint was cut mid-word. It falls back to the short one there; the description stays whole.
        search.addOnLayoutChangeListener((view, left, top, right, bottom, oldLeft, oldTop, oldRight, oldBottom) -> {
            String hint = hintThatFits(search.getPaint(), search.getWidth() - search.getTotalPaddingLeft() - search.getTotalPaddingRight());
            if (!hint.contentEquals(search.getHint())) search.post(() -> search.setHint(hint));
        });
        searchBox.addView(search, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        android.widget.ImageButton clear = new android.widget.ImageButton(getContext());
        clear.setImageDrawable(SettingsIcons.icon(getContext(), SettingsIcons.CLOSE, palette.summary));
        // Inset by the focused outline's width: the button sits on the box's edge, and its fill
        // painted over the outline there.
        clear.setBackground(new InsetDrawable(
                palette.control(clear, palette.card, ScreenColors.BUTTON_RADIUS, false), dp(2)));
        clear.setPadding(dp(12), dp(12), dp(12), dp(12));
        clear.setContentDescription(L10n.t("Clear search"));
        clear.setVisibility(View.INVISIBLE);
        clear.setOnClickListener(ignored -> search.setText(""));
        searchBox.addView(clear, new LinearLayout.LayoutParams(dp(48), dp(48)));
        search.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence text, int start, int count, int after) { }
            @Override public void onTextChanged(CharSequence text, int start, int before, int count) {
                clear.setVisibility(text.length() == 0 ? View.INVISIBLE : View.VISIBLE);
                showBarTitle();
                HushTelegramPreferenceFragment page = page();
                if (!settingSearch && page != null && page.navigation != null) page.navigation.search(text.toString());
            }
            @Override public void afterTextChanged(Editable text) { }
        });
        search.setOnEditorActionListener((view, action, event) -> {
            if (action != android.view.inputmethod.EditorInfo.IME_ACTION_SEARCH) return false;
            hideKeyboard();
            return true;
        });
        LinearLayout.LayoutParams layout = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        // On the line the section cards and the restart bar stand on.
        layout.setMargins(dp(ScreenColors.CARD_INSET), dp(4), dp(ScreenColors.CARD_INSET), dp(8));
        root.addView(searchBox, layout);
        buildViewToggle(root, palette);
        // Typed letters alone tell a screen reader nothing about the list below, so the count is
        // spoken from a polite live region, once the typing has settled.
        results = new TextView(getContext());
        results.setTextColor(palette.summary);
        results.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        results.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
        results.setVisibility(View.GONE);
        LinearLayout.LayoutParams place = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        place.setMarginStart(dp(ScreenColors.CARD_INSET + 2));
        place.setMarginEnd(dp(ScreenColors.CARD_INSET + 2));
        place.bottomMargin = dp(8);
        root.addView(results, place);
        // A newly opened screen must not steal focus and raise the keyboard, so the screen itself
        // holds focus. It keeps it when a keyboard takes over, and a key that moves focus hands it
        // to the page's list.
        root.setFocusableInTouchMode(true);
        root.setOnKeyListener((view, key, event) -> view.isFocused() && event.getAction() == KeyEvent.ACTION_DOWN
                && movesFocus(key) && focusList());
        root.requestFocus();
    }

    /** The full search hint when it fits [room] pixels drawn with [paint], else the short one. */
    static String hintThatFits(android.graphics.Paint paint, int room) {
        String full = L10n.t("Search settings");
        return room <= 0 || paint.measureText(full) <= room ? full : L10n.t("Search");
    }

    /** Up, down and Tab, the keys that move a keyboard's focus between rows. */
    static boolean movesFocus(int key) {
        return key == KeyEvent.KEYCODE_DPAD_DOWN || key == KeyEvent.KEYCODE_DPAD_UP || key == KeyEvent.KEYCODE_TAB;
    }

    /** Gives the page's list a keyboard's focus, where it selects the first row it can stop on. */
    private boolean focusList() {
        HushTelegramPreferenceFragment page = page();
        View content = page == null ? null : page.getView();
        View list = content == null ? null : content.findViewById(android.R.id.list);
        return list != null && list.requestFocus();
    }

    /**
     * Under the search on the main page's long list: Show settings by category, back to the
     * sections. With the sections showing, their own bottom card offers the long list.
     */
    private void buildViewToggle(LinearLayout root, ScreenColors palette) {
        viewToggle = new LinearLayout(getContext());
        viewToggle.setTag(VIEW_TOGGLE);
        viewToggle.setOrientation(LinearLayout.HORIZONTAL);
        viewToggle.setGravity(Gravity.CENTER_VERTICAL);
        viewToggle.setMinimumHeight(dp(52));
        viewToggle.setPaddingRelative(dp(16), dp(4), dp(16), dp(4));
        GradientDrawable surface = new GradientDrawable();
        surface.setColor(palette.card);
        surface.setCornerRadius(dp(ScreenColors.CARD_RADIUS));
        surface.setStroke(dp(1), palette.interactionOutline(palette.card));
        viewToggle.setBackground(new RippleDrawable(ScreenColors.interactionRipple(palette.heading), surface, null));
        viewToggle.setFocusable(true);
        viewToggle.setClickable(true);
        viewToggleIcon = new ImageView(getContext());
        viewToggleIcon.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        // Its glyph alone in grey, as the main page's rows lead with theirs.
        viewToggleIcon.setScaleType(ImageView.ScaleType.FIT_CENTER);
        LinearLayout.LayoutParams iconSpace = new LinearLayout.LayoutParams(dp(ScreenColors.GLYPH_DP), dp(ScreenColors.GLYPH_DP));
        iconSpace.setMarginEnd(dp(16));
        viewToggle.addView(viewToggleIcon, iconSpace);
        viewToggleLabel = new TextView(getContext());
        viewToggleLabel.setTextColor(palette.title);
        viewToggleLabel.setTextSize(TypedValue.COMPLEX_UNIT_SP, ScreenColors.TITLE_SP);
        viewToggleLabel.setTypeface(Typeface.create("sans-serif", Typeface.NORMAL));
        viewToggleLabel.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_START);
        viewToggle.addView(viewToggleLabel, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        viewToggle.setAccessibilityDelegate(new View.AccessibilityDelegate() {
            @Override
            public void onInitializeAccessibilityNodeInfo(View host, AccessibilityNodeInfo info) {
                super.onInitializeAccessibilityNodeInfo(host, info);
                info.setClassName(Button.class.getName());
            }
        });
        viewToggle.setOnClickListener(ignored -> {
            HushTelegramPreferenceFragment page = page();
            if (page != null && page.navigation != null) page.navigation.showAsList(!page.navigation.listMode());
        });
        viewToggleLabel.setText(L10n.t("Show settings by category"));
        viewToggleIcon.setImageDrawable(SettingsIcons.icon(getContext(), SettingsIcons.LAYOUT, palette.summary));
        viewToggle.setVisibility(View.GONE);
        LinearLayout.LayoutParams place = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        place.setMargins(dp(ScreenColors.CARD_INSET), 0, dp(ScreenColors.CARD_INSET), dp(8));
        root.addView(viewToggle, place);
    }

    /** Shows the way back to the sections under the search while the main page is the long [list]. */
    void showViewToggle(boolean list) {
        int shown = list && onHome ? View.VISIBLE : View.GONE;
        if (viewToggle.getVisibility() != shown) viewToggle.setVisibility(shown);
    }

    /**
     * A line a screen reader reads whenever its words change, and nobody sees. It's a polite live
     * region, so the words wait for whatever is being read and focus stays where it is. The line
     * is one clear pixel over the top of the list, and takes no room.
     */
    private TextView liveStatus(LinearLayout root, String tag) {
        TextView status = new TextView(getContext());
        status.setTag(tag);
        status.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
        status.setTextColor(android.graphics.Color.TRANSPARENT);
        LinearLayout.LayoutParams place = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 1);
        place.bottomMargin = -1;
        root.addView(status, place);
        return status;
    }

    /**
     * What a restart would apply, while a change waits for one, and null once none does. Words the
     * line already holds are left alone: a screen reader reads a change, and reads it once.
     */
    void showRestartStatus(@Nullable CharSequence title) {
        String text = title == null ? "" : title.toString();
        if (!text.contentEquals(restartStatus.getText())) restartStatus.setText(text);
    }

    /**
     * Shows the main page ([home]) with its notice, or a page, named in the bar beside Back. Both
     * fold their search field away until the bar's search button opens it, and a new page folds it
     * again.
     */
    void showPage(CharSequence title, boolean home, String query) {
        boolean samePage = onHome == home && TextUtils.equals(pageName, title);
        pageName = title;
        onHome = home;
        int notice = home && riskNoticeDue() ? View.VISIBLE : View.GONE;
        if (riskNotice.getVisibility() != notice) riskNotice.setVisibility(notice);
        int see = notice == View.VISIBLE && marksInBuild() ? View.VISIBLE : View.GONE;
        if (seeThem.getVisibility() != see) seeThem.setVisibility(see);
        if (!home) viewToggle.setVisibility(View.GONE);
        settingSearch = true;
        if (!search.getText().toString().equals(query)) search.setText(query);
        settingSearch = false;
        if (query.isEmpty() && !samePage) searchOpened = false;
        showSearchBox();
        showBarTitle();
        if (query.isEmpty() && !searchOpened) {
            search.clearFocus();
            hideKeyboard();
        }
    }

    /** How many settings the search shows, or -1 when there is no search. */
    void showResults(int count) {
        results.removeCallbacks(showFound);
        if (count < 0) {
            results.setVisibility(View.GONE);
            results.setText("");
            return;
        }
        if (results.getVisibility() == View.GONE) {
            results.setMinimumHeight(results.getLineHeight());
            results.setVisibility(View.INVISIBLE);
        }
        found = count;
        results.postDelayed(showFound, 600);
    }

    private void hideKeyboard() {
        android.view.inputmethod.InputMethodManager keyboard = getContext().getSystemService(android.view.inputmethod.InputMethodManager.class);
        if (keyboard != null) keyboard.hideSoftInputFromWindow(search.getWindowToken(), 0);
    }

    @Override
    public void onDestroyView() {
        if (results != null) results.removeCallbacks(showFound);
        if (undoBar != null) undoBar.removeCallbacks(undoExpired);
        super.onDestroyView();
    }

    @Override
    public void onStart() {
        super.onStart();
        SettingsEntry.onDialogShown(getActivity());
    }

    @Override
    public void onDismiss(android.content.DialogInterface dialog) {
        super.onDismiss(dialog);
        TranslateBar.settingsClosed();
        MainTabs.settingsClosed();
        PinnedSearch.settingsClosed();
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
        try {
            if (getChildFragmentManager().findFragmentById(CONTAINER_ID) == null) {
                getChildFragmentManager().beginTransaction()
                        .replace(CONTAINER_ID, new HushTelegramPreferenceFragment())
                        .commitNow();
            }
        } catch (Exception ex) {
            Logger.printException(() -> "Could not show the preference list", ex);
        }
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
