/*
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
 * Built on SysAdminDoc/hushfeed (GPL-3.0). The header, the notice about your account, the search
 * card and the list switch under it, the category chips, and the green Tap to apply changes bar and
 * the Undo bar under the page follow HushGram's settings screen, as HushThreads carries it at
 * b23e5e6 (SettingsDialog.java); NOTICE names both.
 */
package app.hushpinterest.extension.pinterest.settings;

import android.app.Activity;
import android.app.Dialog;
import android.app.DialogFragment;
import android.app.Fragment;
import android.app.FragmentManager;
import android.content.Context;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.InsetDrawable;
import android.graphics.drawable.RippleDrawable;
import android.os.Build;
import android.os.Bundle;
import android.text.Editable;
import android.text.InputType;
import android.text.Layout;
import android.text.SpannableString;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.text.style.RelativeSizeSpan;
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
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.annotation.Nullable;

import app.hushpinterest.extension.shared.L10n;
import app.hushpinterest.extension.shared.Logger;
import app.hushpinterest.extension.shared.settings.BaseSettings;

/**
 * The HushPinterest screen: a full screen, black dialog with a bar holding the back arrow, and under
 * it the header, the notice about your account, the search and the preference list. The header,
 * notice and search slide up under the bar as the list scrolls ({@link HeaderColumn}). It is a
 * framework dialog fragment, so it needs no activity of its own and Back closes it.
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
    static final String MOUNT_ERROR = "hushpinterest_mount_error";
    static final String MOUNT_RETRY = "hushpinterest_mount_retry";
    static final String MOUNT_BACK = "hushpinterest_mount_back";
    static final String RESTART_STATUS = "hushpinterest_restart_status";
    static final String CHECK_STATUS = "hushpinterest_check_status";
    static final String UNDO_STATUS = "hushpinterest_undo_status";
    static final String PAGE_TITLE = "hushpinterest_page_title";
    static final String VIEW_TOGGLE = "hushpinterest_view_toggle";
    static final String RISK_NOTICE = "hushpinterest_risk_notice";
    static final String RISK_GOT_IT = "hushpinterest_risk_got_it";
    static final String UNDO_BAR = "hushpinterest_undo_bar";
    static final String UNDO_ACTION = "hushpinterest_undo_action";
    static final int UNDO_SHOWN_MS = 8000;
    /** With a screen reader Undo stays longer: it's read out before anyone can get to it. */
    static final int UNDO_READ_MS = 20_000;
    static final String RESTART_BAR = "hushpinterest_restart_bar";
    /** Material green 800, the same in every look. */
    static final int RESTART_GREEN = 0xFF2E7D32;
    /** The lighter tile under the restart glyph, and the bar's ripple. */
    static final int RESTART_TINT = 0x40FFFFFF;
    private static final String MOUNT_FAILED_STATE = "hushpinterest_mount_failed";
    private static final String REPLACE_CHILD_STATE = "hushpinterest_replace_failed_child";
    /** The argument naming the page the screen opens on: a route of {@link SettingsNavigation}. */
    static final String START_PAGE = "hushpinterest_start_page";

    /** Thrown once before mounting, so a test reaches recovery even when no child exists. */
    static volatile RuntimeException failNextMount;

    private TextView pageTitle;
    /** What the bar calls the page once the header's name has scrolled away. */
    private CharSequence pageName = "HushPinterest";
    private HeaderColumn column;
    /** The header over the search: the logo, with the name and the version line beside it. */
    private View header;
    /** The card under the header that says what Pinterest can see, until Got it. */
    private View riskNotice;
    /** Whether the main page is showing, which alone has the header and the notice. */
    private boolean onHome = true;
    /** A category page's chips, under its search. */
    private CategoryStrip strip;
    /** Green, under the page, while a change waits for a restart. */
    private TextView restartBar;
    /** Under the page for a few seconds after Reset to defaults. */
    private LinearLayout undoBar;
    private TextView undoMessage;
    @Nullable
    private Runnable undoAction;
    private final Runnable undoExpired = this::expireUndo;
    private android.widget.ImageButton backButton;
    private android.widget.ImageButton clearButton;
    private LinearLayout searchBox;
    private EditText search;
    /** Under the search on the main page's long list: back to the categories. */
    private LinearLayout viewToggle;
    private ImageView viewToggleIcon;
    private TextView viewToggleLabel;
    private TextView results;
    private int found;
    private final Runnable showFound = () -> {
        String count = L10n.quantity(results.getContext(), found, "%1$d setting found", "%1$d settings found", found);
        results.setVisibility(View.VISIBLE);
        if (!count.contentEquals(results.getText())) results.setText(count);
    };
    private boolean settingSearch;
    /** How many changes wait for a restart, in the restart row's words. See {@link #liveStatus}. */
    private LiveLine restartStatus;
    /** What the last tapped Check now found. See {@link #liveStatus}. */
    private LiveLine checkStatus;
    /** What Undo is for, while it shows. */
    private LiveLine undoStatus;
    private FrameLayout container;
    private ScrollView recovery;
    private boolean mountFailed;
    private boolean replaceFailedChild;
    private boolean retryScheduled;
    private CharSequence mountedTitle = "HushPinterest";
    private boolean mountedHome = true;
    private String mountedQuery = "";
    private int mountedResults = -1;
    private final Runnable retryMount = () -> {
        retryScheduled = false;
        if (!isAdded() || getView() == null || getDialog() == null || !getDialog().isShowing()) return;
        mountPage(true);
    };

    /**
     * The screen, opening on [page] when nothing saved says otherwise: the page a restart from the
     * restart row left. Null or empty opens the first page.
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

    /** The screen as [spot] says it was, from {@link #spotOver}. */
    static SettingsDialog at(Bundle spot) {
        SettingsDialog dialog = new SettingsDialog();
        dialog.setArguments(spot);
        return dialog;
    }

    /** Where the screen was asked to open, in the shape a page saves itself across a rotation, or null. */
    @Nullable
    Bundle spot() {
        return getArguments();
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
        }
    }

    @Override
    public Dialog onCreateDialog(Bundle savedInstanceState) {
        // What the framework's own onCreateDialog builds, with Back first taking the list back to
        // where it was before a section jump. Dialog's back callback on Android 13 and newer ends
        // in onBackPressed as well, so this covers the gesture and the key alike.
        Dialog dialog = new Dialog(getActivity(), getTheme()) {
            @Override
            public void onBackPressed() {
                HushPinterestPreferenceFragment page = page();
                if (!mountFailed && page != null && page.backFromJump()) return;
                super.onBackPressed();
            }
        };
        Window window = dialog.getWindow();
        if (window != null) {
            window.setBackgroundDrawable(new android.graphics.drawable.ColorDrawable(ScreenColors.DEFAULT.background));
            window.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
            // With three-button navigation Android lays a grey scrim under the buttons; the
            // screen is black edge to edge, so the scrim only shows as a grey band.
            window.setNavigationBarContrastEnforced(false);
            window.setSoftInputMode(android.view.WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
            lightBarIcons(window);
        }
        return dialog;
    }

    /**
     * The screen is black in every mode, but its window takes Pinterest's theme under ours, and ours
     * doesn't name the bars' icon look. In light mode that left Pinterest's dark clock, icons and
     * buttons over the black page, so they're made light here. Android 11 and up keep the look on
     * the insets controller, and Android 10 in the decor's flags, which the theme set first. The
     * controller's calls sit right under their own SDK check for the device build's verifier.
     */
    @SuppressWarnings("deprecation")
    static void lightBarIcons(Window window) {
        View decor = window.getDecorView();
        int legacy = View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR | View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;
        if ((decor.getSystemUiVisibility() & legacy) != 0) decor.setSystemUiVisibility(decor.getSystemUiVisibility() & ~legacy);
        if (Build.VERSION.SDK_INT >= 30) {
            android.view.WindowInsetsController bars = window.getInsetsController();
            if (bars != null) bars.setSystemBarsAppearance(0, android.view.WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS
                    | android.view.WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS);
        }
    }

    /** What {@link #lightButtonsOver} took off Pinterest's window: its light buttons flag, or the same look on its controller. */
    private static final int LEGACY_BUTTONS = 1, CONTROLLED_BUTTONS = 2;

    /** What onStart took off Pinterest's window, for onStop to give back. */
    private int hostButtons;

    /**
     * With three-button navigation the buttons take their look from Pinterest's window under this
     * one, not from this dialog's, so in light mode they stayed dark over the black page. While the
     * screen shows, the light-buttons look comes off Pinterest's window [host]: its flag when the
     * look comes from that, or else the look on its controller. Answers what came off, for
     * {@link #giveBackButtons}. The controller's calls sit right under their own SDK check.
     */
    @SuppressWarnings("deprecation")
    static int lightButtonsOver(Window host) {
        View decor = host.getDecorView();
        int flags = decor.getSystemUiVisibility();
        if ((flags & View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR) != 0) {
            decor.setSystemUiVisibility(flags & ~View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR);
            return LEGACY_BUTTONS;
        }
        if (Build.VERSION.SDK_INT >= 30) {
            android.view.WindowInsetsController bars = host.getInsetsController();
            int light = android.view.WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS;
            if (bars != null && (bars.getSystemBarsAppearance() & light) != 0) {
                bars.setSystemBarsAppearance(0, light);
                return CONTROLLED_BUTTONS;
            }
        }
        return 0;
    }

    /** Gives Pinterest's window [host] back the look {@link #lightButtonsOver} [took] off it. */
    @SuppressWarnings("deprecation")
    static void giveBackButtons(Window host, int took) {
        if (took == LEGACY_BUTTONS) {
            View decor = host.getDecorView();
            decor.setSystemUiVisibility(decor.getSystemUiVisibility() | View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR);
        } else if (took == CONTROLLED_BUTTONS && Build.VERSION.SDK_INT >= 30) {
            android.view.WindowInsetsController bars = host.getInsetsController();
            int light = android.view.WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS;
            if (bars != null) bars.setSystemBarsAppearance(light, light);
        }
    }

    /** Pinterest's window under this one, or null. */
    @Nullable
    private Window hostWindow() {
        Activity host = getActivity();
        return host == null ? null : host.getWindow();
    }

    /** The settings page this dialog holds, or null before it's attached. */
    @Nullable
    private HushPinterestPreferenceFragment page() {
        Object page = getChildFragmentManager().findFragmentById(CONTAINER_ID);
        return page instanceof HushPinterestPreferenceFragment ? (HushPinterestPreferenceFragment) page : null;
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup parent, Bundle savedInstanceState) {
        ScreenColors palette = ScreenColors.DEFAULT;
        // The column scrolls; the undo bar stays under it at the foot of the screen.
        LinearLayout frame = new LinearLayout(getContext());
        frame.setOrientation(LinearLayout.VERTICAL);
        frame.setBackgroundColor(palette.background);
        // Pinterest's direction, unless a language was picked for HushPinterest alone.
        frame.setLayoutDirection(L10n.layoutDirection());
        HeaderColumn root = new HeaderColumn(getContext());
        column = root;
        root.setBackgroundColor(palette.background);
        frame.addView(root, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1));

        LinearLayout bar = new LinearLayout(getContext());
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        // Start and end, not left and right: in a right-to-left language the bar is mirrored.
        bar.setPaddingRelative(dp(4), dp(4), dp(12), dp(4));
        bar.setBackgroundColor(palette.background);

        android.widget.ImageButton back = new android.widget.ImageButton(getContext());
        backButton = back;
        android.graphics.drawable.Drawable arrow = SettingsIcons.icon(getContext(), SettingsIcons.BACK, palette.title);
        arrow.setBounds(0, 0, dp(24), dp(24));
        back.setImageDrawable(arrow);
        back.setPadding(dp(12), dp(12), dp(12), dp(12));
        back.setBackground(ScreenColors.iconButtonBackground(back));
        back.setMinimumWidth(dp(48));
        back.setMinimumHeight(dp(48));
        // A screen reader calls it a button, as it would the back arrow of any other screen.
        back.setAccessibilityDelegate(new View.AccessibilityDelegate() {
            @Override
            public void onInitializeAccessibilityNodeInfo(View host, AccessibilityNodeInfo info) {
                super.onInitializeAccessibilityNodeInfo(host, info);
                info.setClassName(Button.class.getName());
            }
        });
        back.setOnClickListener(v -> {
            HushPinterestPreferenceFragment page = page();
            if (!mountFailed && page != null && page.backFromJump()) return;
            SettingsEntry.onClosedByUser();
            dismissAllowingStateLoss();
        });
        bar.addView(back, new LinearLayout.LayoutParams(dp(48), dp(48)));

        TextView title = new TextView(getContext());
        pageTitle = title;
        title.setTag(PAGE_TITLE);
        title.setText("HushPinterest");
        title.setTextColor(palette.title);
        title.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_START);
        title.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        title.setIncludeFontPadding(false);
        title.setPaddingRelative(dp(8), dp(8), dp(8), dp(8));
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 22);
        title.setAutoSizeTextTypeUniformWithConfiguration(SettingsHeader.NAME_LEAST_SP, 22, 1, TypedValue.COMPLEX_UNIT_SP);
        title.setMaxLines(1);
        title.setAccessibilityHeading(true);
        bar.addView(title, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        root.addView(bar);
        // The bar stays put while the header, the search and the list scroll under it.
        root.pin(1);

        header = SettingsHeader.addTo(root, palette);
        riskNotice = buildRiskNotice(root, palette);

        buildSearch(root);
        labelBar();
        restartStatus = liveStatus(root, RESTART_STATUS);
        checkStatus = liveStatus(root, CHECK_STATUS);
        undoStatus = liveStatus(root, UNDO_STATUS);
        strip = new CategoryStrip(getContext(), palette);
        strip.setVisibility(View.GONE);
        root.addView(strip, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));

        container = new FrameLayout(getContext());
        container.setId(CONTAINER_ID);
        // The column gives it the height below the bar.
        root.addView(container, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0));

        restartBar = restartBar();
        LinearLayout.LayoutParams restartSpace = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        restartSpace.setMargins(dp(ScreenColors.CARD_SIDE_DP), dp(8), dp(ScreenColors.CARD_SIDE_DP), dp(8));
        frame.addView(restartBar, restartSpace);
        undoBar = undoBar(palette);
        LinearLayout.LayoutParams undoSpace = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        undoSpace.setMargins(dp(ScreenColors.CARD_SIDE_DP), dp(4), dp(ScreenColors.CARD_SIDE_DP), dp(8));
        frame.addView(undoBar, undoSpace);

        root.setOnScrollChangeListener((view, x, y, oldX, oldY) -> {
            showBarTitle();
            strip.pin(root.stuck());
        });
        root.addOnLayoutChangeListener((view, left, top, right, bottom, oldLeft, oldTop, oldRight, oldBottom)
                -> showBarTitle());
        // Pinterest targets a recent API, so its windows are edge to edge: keep the bars off the
        // content.
        frame.setOnApplyWindowInsetsListener((view, insets) -> {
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
        return frame;
    }

    /**
     * About your account, under the header on the main page until Got it: Pinterest doesn't allow a
     * changed app, nobody has reported a ban for these patches so far, and the switches with a red !
     * are the ones Pinterest can see. Got it takes it off for good.
     */
    private View buildRiskNotice(LinearLayout root, ScreenColors palette) {
        Context context = getContext();
        LinearLayout card = new LinearLayout(context);
        card.setTag(RISK_NOTICE);
        card.setOrientation(LinearLayout.HORIZONTAL);
        card.setGravity(Gravity.CENTER_VERTICAL);
        card.setPaddingRelative(dp(14), dp(10), dp(14), dp(6));
        GradientDrawable surface = new GradientDrawable();
        surface.setColor(palette.card);
        surface.setCornerRadius(dp(ScreenColors.CARD_RADIUS_DP));
        card.setBackground(surface);
        ImageView bang = new ImageView(context);
        bang.setImageDrawable(new PinterestSees.Bang(palette.danger, getResources().getDisplayMetrics().density));
        bang.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        LinearLayout.LayoutParams bangSpace = new LinearLayout.LayoutParams(dp(24), dp(24));
        bangSpace.setMarginEnd(dp(14));
        card.addView(bang, bangSpace);
        LinearLayout texts = new LinearLayout(context);
        texts.setOrientation(LinearLayout.VERTICAL);
        card.addView(texts, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        TextView title = new TextView(context);
        title.setText(L10n.t(context, "About your account"));
        title.setTextColor(palette.title);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        title.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        title.setAccessibilityHeading(true);
        texts.addView(title);
        TextView text = new TextView(context);
        text.setText(riskText());
        text.setTextColor(palette.summary);
        text.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        texts.addView(text, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        TextView gotIt = new TextView(context);
        gotIt.setTag(RISK_GOT_IT);
        gotIt.setText(L10n.t(context, "Got it"));
        // The heading blue reads well past 4.5:1 on the card.
        gotIt.setTextColor(palette.heading);
        gotIt.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        gotIt.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        gotIt.setGravity(Gravity.CENTER);
        gotIt.setMinWidth(dp(64));
        gotIt.setMinimumWidth(dp(64));
        gotIt.setMinHeight(dp(48));
        gotIt.setMinimumHeight(dp(48));
        gotIt.setPaddingRelative(dp(12), 0, dp(12), 0);
        gotIt.setFocusable(true);
        gotIt.setClickable(true);
        GradientDrawable focus = new GradientDrawable();
        focus.setColor(android.graphics.Color.TRANSPARENT);
        focus.setCornerRadius(dp(12));
        focus.setStroke(dp(2), palette.interactionOutline(android.graphics.Color.TRANSPARENT));
        gotIt.setBackground(new RippleDrawable(ScreenColors.interactionRipple(palette.heading), focus, null));
        gotIt.setAccessibilityDelegate(new View.AccessibilityDelegate() {
            @Override
            public void onInitializeAccessibilityNodeInfo(View host, AccessibilityNodeInfo info) {
                super.onInitializeAccessibilityNodeInfo(host, info);
                info.setClassName(Button.class.getName());
            }
        });
        gotIt.setOnClickListener(tapped -> dismissRiskNotice());
        LinearLayout.LayoutParams gotItSpace = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        gotItSpace.gravity = Gravity.END;
        texts.addView(gotIt, gotItSpace);
        LinearLayout.LayoutParams place = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        place.setMargins(dp(ScreenColors.CARD_SIDE_DP), dp(4), dp(ScreenColors.CARD_SIDE_DP), dp(6));
        root.addView(card, place);
        card.setVisibility(riskNoticeDue() ? View.VISIBLE : View.GONE);
        return card;
    }

    /** The notice's words. Nobody has reported a Pinterest ban for these patches, so it says so. */
    static String riskText() {
        return L10n.t("Pinterest doesn't allow changed versions of its app. So far we haven't seen any reports of "
                + "Pinterest accounts being banned for using these patches. Switches with a red ! change what the app "
                + "tells Pinterest, so Pinterest can see when they're on. Leave those off if you'd rather keep that private.");
    }

    private static boolean riskNoticeDue() {
        return !BaseSettings.RISK_NOTICE_DISMISSED.savedValue();
    }

    /** Got it: the notice goes now and stays off on every later open. */
    private void dismissRiskNotice() {
        BaseSettings.RISK_NOTICE_DISMISSED.save(true);
        riskNotice.setVisibility(View.GONE);
        // Focus was on Got it, which is gone: the search under it is next in line.
        searchBox.sendAccessibilityEvent(AccessibilityEvent.TYPE_VIEW_FOCUSED);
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
        // As wide as the tile, so the centered text sits in the middle of the bar.
        chevron.setBounds(0, 0, dp(CategoryTiles.TILE_DP), dp(24));
        chevron.setLayoutDirection(rightToLeft() ? View.LAYOUT_DIRECTION_RTL : View.LAYOUT_DIRECTION_LTR);
        bar.setCompoundDrawablesRelative(tile, null, chevron, null);
        GradientDrawable surface = new GradientDrawable();
        surface.setColor(RESTART_GREEN);
        surface.setCornerRadius(dp(ScreenColors.CARD_RADIUS_DP));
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
            HushPinterestPreferenceFragment page = page();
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

    /** Whether Tap to apply changes shows. */
    boolean restartShown() {
        return restartBar != null && restartBar.getVisibility() == View.VISIBLE;
    }

    /**
     * Undo after Reset to defaults, under the page like Tap to apply changes, so the rows stay where
     * they are when it comes and goes. It goes by itself after a while, longer when the phone's
     * accessibility settings ask for more time to act.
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
        surface.setCornerRadius(dp(ScreenColors.CARD_RADIUS_DP));
        surface.setStroke(Math.max(1, dp(1)), palette.outline);
        bar.setBackground(surface);
        bar.setElevation(dp(4));
        undoMessage = new TextView(getContext());
        undoMessage.setTextColor(palette.title);
        undoMessage.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        undoMessage.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_START);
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
        // Said when it comes in with what can be done about it, as a snackbar is.
        undoStatus.speak(message + " " + L10n.t("Undo"));
        undoAction = undo;
        undoBar.setVisibility(View.VISIBLE);
        undoBar.removeCallbacks(undoExpired);
        int shown = UNDO_SHOWN_MS;
        android.view.accessibility.AccessibilityManager accessibility = getContext() == null ? null
                : getContext().getSystemService(android.view.accessibility.AccessibilityManager.class);
        if (accessibility != null) {
            shown = accessibility.getRecommendedTimeoutMillis(UNDO_SHOWN_MS,
                    android.view.accessibility.AccessibilityManager.FLAG_CONTENT_TEXT
                            | android.view.accessibility.AccessibilityManager.FLAG_CONTENT_CONTROLS);
            if (accessibility.isTouchExplorationEnabled()) shown = Math.max(shown, UNDO_READ_MS);
        }
        undoBar.postDelayed(undoExpired, shown);
    }

    /** Undo's time is up. It stays while a screen reader is on it, or the reader would lose its place. */
    private void expireUndo() {
        View undo = undoBar.findViewWithTag(UNDO_ACTION);
        if (undo != null && undo.isAccessibilityFocused()) undoBar.postDelayed(undoExpired, UNDO_SHOWN_MS);
        else hideUndo();
    }

    /** Takes Undo away, if it's there. */
    void hideUndo() {
        if (undoBar == null) return;
        undoBar.removeCallbacks(undoExpired);
        undoStatus.speak(null);
        undoAction = null;
        if (undoBar.getVisibility() != View.GONE) undoBar.setVisibility(View.GONE);
    }

    /** Whether Undo is under the page, for the tests. */
    boolean undoShown() {
        return undoBar != null && undoBar.getVisibility() == View.VISIBLE;
    }

    /**
     * A category page's chips under its search, [current] outlined, held under the bar while the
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
        if (strip.getVisibility() != View.VISIBLE || !current.equals(strip.shown())) strip.show(chips, current, pick);
        strip.setVisibility(View.VISIBLE);
        column.stick(strip);
        strip.pin(column.stuck());
    }

    /** Lets the header follow [list]: it slides up under the bar as the rows scroll. */
    void followList(ListView list) {
        if (column != null) column.follow(list);
    }

    /** The page is about to put [list] at a row itself, which a screen reader isn't told about. */
    void placeList(ListView list) {
        if (column != null) column.placing(list);
    }

    /** The list position a screen reader is on, or -1 while it's somewhere else. */
    int readPosition() {
        return column == null ? -1 : column.readPosition();
    }

    /** Takes the reader's focus off its row before the rows under it change places. */
    void leaveRow() {
        if (column != null) column.leaveRow();
    }

    /** Brings the header, the notice and the search back into view, as a new page opens. */
    void expandHeader() {
        if (column != null) column.expand();
    }

    /**
     * The bar leaves the name off while the main page's header under it shows it, and names the
     * page again once the header has scrolled away. A category page names itself in its own row at
     * the top, so the bar keeps only Back there. While a search is typed it says so. Invisible
     * rather than gone, so the bar keeps its height.
     */
    private void showBarTitle() {
        if (pageTitle == null || column == null || header == null) return;
        boolean searching = !mountFailed && searchBox.getVisibility() == View.VISIBLE && search.length() > 0;
        CharSequence text = mountFailed ? "HushPinterest" : searching ? L10n.t("Search settings") : pageName;
        if (!TextUtils.equals(text, pageTitle.getText())) pageTitle.setText(text);
        // "Search settings" names what the screen is doing, not the page; the header's name, which
        // stays during a search, is the page's heading then.
        if (pageTitle.isAccessibilityHeading() == searching) pageTitle.setAccessibilityHeading(!searching);
        boolean nameShows = !mountFailed && !searching && (!onHome || header.getVisibility() == View.VISIBLE
                && (!column.isLaidOut() || header.getBottom() > column.getScrollY() + column.pinnedBottom()));
        int shown = nameShows ? View.INVISIBLE : View.VISIBLE;
        if (pageTitle.getVisibility() != shown) pageTitle.setVisibility(shown);
    }

    private void buildSearch(LinearLayout root) {
        ScreenColors palette = ScreenColors.DEFAULT;
        searchBox = new LinearLayout(getContext());
        searchBox.setGravity(Gravity.CENTER_VERTICAL);
        ScreenColors.searchContainer(searchBox);
        searchBox.setPaddingRelative(dp(14), 0, dp(4), 0);
        ImageView icon = new ImageView(getContext());
        icon.setImageDrawable(SettingsIcons.icon(getContext(), SettingsIcons.SEARCH, palette.summary));
        icon.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        searchBox.addView(icon, new LinearLayout.LayoutParams(dp(20), dp(20)));
        search = new EditText(getContext());
        search.setSingleLine(true);
        search.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        search.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        search.setImeOptions(android.view.inputmethod.EditorInfo.IME_ACTION_SEARCH);
        search.setImportantForAutofill(View.IMPORTANT_FOR_AUTOFILL_NO);
        search.setBackground(null);
        search.setTextColor(palette.title);
        search.setHintTextColor(palette.summary);
        ScreenColors.searchField(search);
        search.setPaddingRelative(dp(12), dp(10), 0, dp(10));
        search.setMinimumHeight(dp(48));
        search.addOnLayoutChangeListener((field, left, top, right, bottom, wasLeft, wasTop, wasRight, wasBottom) -> {
            // After the layout: a new hint asks for another one.
            if (right - left != wasRight - wasLeft) field.post(this::labelSearch);
        });
        searchBox.addView(search, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        android.widget.ImageButton clear = new android.widget.ImageButton(getContext());
        clearButton = clear;
        clear.setImageDrawable(SettingsIcons.icon(getContext(), SettingsIcons.CLOSE, palette.summary));
        clear.setBackground(ScreenColors.iconButtonBackground(clear));
        clear.setPadding(dp(12), dp(12), dp(12), dp(12));
        clear.setVisibility(View.INVISIBLE);
        // The button disappears once the field is empty, so focus goes back to the field rather
        // than being dropped with it.
        clear.setOnClickListener(ignored -> {
            search.setText("");
            search.requestFocus();
        });
        searchBox.addView(clear, new LinearLayout.LayoutParams(dp(48), dp(48)));
        search.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence text, int start, int count, int after) { }
            @Override public void onTextChanged(CharSequence text, int start, int before, int count) {
                clear.setVisibility(text.length() == 0 ? View.INVISIBLE : View.VISIBLE);
                if (!settingSearch) mountedQuery = text.toString();
                showBarTitle();
                HushPinterestPreferenceFragment page = page();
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
        // On the 18 dp line the cards stand on.
        layout.setMargins(dp(ScreenColors.CARD_SIDE_DP), dp(4), dp(ScreenColors.CARD_SIDE_DP), dp(4));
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
        place.setMarginStart(dp(20));
        place.setMarginEnd(dp(20));
        place.bottomMargin = dp(8);
        root.addView(results, place);
        // A newly opened screen must not steal focus and raise the keyboard.
        root.setFocusableInTouchMode(true);
        root.requestFocus();
        searchBox.setVisibility(View.GONE);
    }

    /**
     * Under the search on the main page's long list: Show settings by category, back to the
     * categories. With the categories showing, their own small card at the bottom offers the list.
     */
    private void buildViewToggle(LinearLayout root, ScreenColors palette) {
        viewToggle = new LinearLayout(getContext());
        viewToggle.setTag(VIEW_TOGGLE);
        viewToggle.setOrientation(LinearLayout.HORIZONTAL);
        viewToggle.setGravity(Gravity.CENTER_VERTICAL);
        viewToggle.setMinimumHeight(dp(48));
        viewToggle.setPaddingRelative(dp(12), dp(4), dp(12), dp(4));
        // A card of its own, like the ones under it.
        viewToggle.setBackground(new RippleDrawable(ScreenColors.interactionRipple(palette.heading),
                palette.loneCard(viewToggle), null));
        viewToggle.setFocusable(true);
        viewToggle.setClickable(true);
        viewToggleIcon = new ImageView(getContext());
        viewToggleIcon.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        viewToggleIcon.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
        viewToggleIcon.setPaddingRelative(0, 0, dp(14), 0);
        viewToggle.addView(viewToggleIcon, new LinearLayout.LayoutParams(dp(38), dp(24)));
        viewToggleLabel = new TextView(getContext());
        viewToggleLabel.setTextColor(palette.title);
        viewToggleLabel.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        viewToggleLabel.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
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
            HushPinterestPreferenceFragment page = page();
            if (page != null && page.navigation != null) page.navigation.showAsList(!page.navigation.listMode());
        });
        viewToggle.setVisibility(View.GONE);
        LinearLayout.LayoutParams place = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        place.setMargins(dp(ScreenColors.CARD_SIDE_DP), dp(6), dp(ScreenColors.CARD_SIDE_DP), dp(6));
        root.addView(viewToggle, place);
    }

    /** Shows Show settings by category under the search while the main page is the long list ([list]). */
    void showViewToggle(boolean list) {
        CharSequence label = L10n.t("Show settings by category");
        if (!TextUtils.equals(label, viewToggleLabel.getText())) viewToggleLabel.setText(label);
        viewToggleIcon.setImageDrawable(SettingsIcons.icon(getContext(), SettingsIcons.FEED, ScreenColors.DEFAULT.heading));
        int shown = list && onHome && !mountFailed ? View.VISIBLE : View.GONE;
        if (viewToggle.getVisibility() != shown) viewToggle.setVisibility(shown);
    }

    /**
     * A line a screen reader reads whenever its words change, and nobody sees. It's a polite live
     * region, so the words wait for whatever is being read and focus stays where it is. The rows
     * that show the same words are built again on every change, and a new view's text is no change
     * to read, so the words are kept here, in a view that stays for as long as the screen does. The
     * line is one clear pixel laid over the top edge of the page, and takes no room.
     */
    private LiveLine liveStatus(LinearLayout root, String tag) {
        LiveLine status = new LiveLine(getContext());
        status.setTag(tag);
        status.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
        status.setTextColor(android.graphics.Color.TRANSPARENT);
        LinearLayout.LayoutParams place = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 1);
        place.bottomMargin = -1;
        root.addView(status, place);
        return status;
    }

    /** How long a live line waits before it's read. */
    static final int SAID_AFTER_MS = 500;

    /**
     * One line of {@link #liveStatus}. Its words wait half a second. The tap they answer draws the
     * list again, the row the reader is on takes its focus back in the new list, and that cut off
     * anything a line had said by then: neither the restart count nor Check now's answer was heard.
     */
    private static final class LiveLine extends TextView {
        private String words = "";
        private final Runnable say = () -> setText(words);

        LiveLine(Context context) { super(context); }

        /** Words the line already holds are left alone: a screen reader reads a change, and reads it once. */
        void speak(@Nullable CharSequence next) {
            String text = next == null ? "" : next.toString();
            if (text.equals(words)) return;
            words = text;
            removeCallbacks(say);
            if (text.isEmpty()) setText("");
            else postDelayed(say, SAID_AFTER_MS);
        }
    }

    /** The restart row's title while a change waits for a restart, and null once none does. */
    void showRestartStatus(@Nullable CharSequence title) {
        restartStatus.speak(title);
    }

    /** Closes the screen for a Pinterest page a row just opened, as the back arrow would, so it isn't reopened. */
    void closeForPinterest() {
        SettingsEntry.onClosedByUser();
        dismissAllowingStateLoss();
    }

    /**
     * The same from a list a row opened, such as Your likes and comments (#48): the screen showing
     * over the activity behind [context] closes, so the pin that list just opened isn't left under it.
     */
    static void closeOver(@Nullable Context context) {
        SettingsDialog shown = over(context);
        if (shown != null) shown.closeForPinterest();
    }

    /**
     * Where the page in the screen over [context] is, as that page saves it across a rotation, or
     * null when no screen with a page is up. {@link #at} opens the screen there again.
     */
    @Nullable
    static Bundle spotOver(@Nullable Context context) {
        SettingsDialog shown = over(context);
        HushPinterestPreferenceFragment page = shown == null ? null : shown.page();
        if (page == null || page.navigation == null) return null;
        Bundle spot = new Bundle();
        page.navigation.save(spot);
        return spot;
    }

    /** The screen showing over the activity behind [context], or null. */
    @Nullable
    @SuppressWarnings("deprecation") // The screen is a framework fragment, as SettingsEntry shows it.
    private static SettingsDialog over(@Nullable Context context) {
        Activity activity = SettingsEntry.activityOf(context);
        if (activity == null) return null;
        Fragment shown = activity.getFragmentManager().findFragmentByTag(SettingsEntry.DIALOG_TAG);
        return shown instanceof SettingsDialog ? (SettingsDialog) shown : null;
    }

    /** What a tapped Check now found, and null as the next one starts. */
    void showCheckResult(@Nullable CharSequence result) {
        checkStatus.speak(result);
    }

    /** The least of its own size the search hint goes down to. */
    private static final float HINT_LEAST = 0.5f;

    /**
     * The search field's hint, smaller when it's wider than the field: a field draws its hint on one
     * line and cuts what doesn't fit, which large text or a long language reaches on a narrow screen.
     * The words stay whole, since the hint is the field's label. A content description on top of it
     * replaces what's typed in a screen reader's reading of the field.
     */
    private void labelSearch() {
        if (search == null) return;
        String words = L10n.t("Search settings");
        int room = search.getWidth() - search.getCompoundPaddingLeft() - search.getCompoundPaddingRight();
        float wide = Layout.getDesiredWidth(words, search.getPaint());
        if (room <= 0 || wide <= room) {
            search.setHint(words);
            return;
        }
        SpannableString hint = new SpannableString(words);
        hint.setSpan(new RelativeSizeSpan(Math.max(HINT_LEAST, (room - 1) / wide)), 0, words.length(), 0);
        search.setHint(hint);
    }

    /** The bar's own words and the way its arrow points, in HushPinterest's language as it is now. */
    private void labelBar() {
        backButton.getDrawable().setLayoutDirection(rightToLeft() ? View.LAYOUT_DIRECTION_RTL : View.LAYOUT_DIRECTION_LTR);
        backButton.setContentDescription(L10n.t(getContext(), "Back"));
        backButton.setTooltipText(backButton.getContentDescription());
        labelSearch();
        clearButton.setContentDescription(L10n.t("Clear search"));
        clearButton.setTooltipText(clearButton.getContentDescription());
        if (undoBar != null) ((TextView) undoBar.findViewWithTag(UNDO_ACTION)).setText(L10n.t("Undo"));
        if (restartBar != null) {
            restartBar.setText(L10n.t(getContext(), "Tap to apply changes"));
            android.graphics.drawable.Drawable chevron = restartBar.getCompoundDrawablesRelative()[2];
            if (chevron != null) chevron.setLayoutDirection(rightToLeft() ? View.LAYOUT_DIRECTION_RTL : View.LAYOUT_DIRECTION_LTR);
        }
    }

    /**
     * HushPinterest's language was changed from the page on show. Every row of that page was built
     * in the other language, so a new page takes its place on the same route and at the same place
     * in its list, and the bar, the header and the notice are labelled again. Nothing is restarted
     * and no configuration changes: Pinterest's own language is the same as before.
     */
    void languageChanged() {
        View root = getView();
        if (root == null) return;
        root.setLayoutDirection(L10n.layoutDirection());
        labelBar();
        relabelTop();
        // The last check's result was worded in the other language. The new page counts restarts itself.
        showCheckResult(null);
        // Undo is for the rows of the page that goes.
        hideUndo();
        if (strip != null) strip.outdate();
        replaceFailedChild = true;
        mountPage(true);
    }

    /** The header and the notice again, in the language just picked, where they were. */
    private void relabelTop() {
        int at = column.indexOfChild(header);
        boolean headerShown = header.getVisibility() == View.VISIBLE;
        boolean noticeShown = riskNotice.getVisibility() == View.VISIBLE;
        column.removeView(header);
        column.removeView(riskNotice);
        View newHeader = SettingsHeader.addTo(column, ScreenColors.DEFAULT);
        column.removeView(newHeader);
        column.addView(newHeader, at);
        View newNotice = buildRiskNotice(column, ScreenColors.DEFAULT);
        LinearLayout.LayoutParams place = (LinearLayout.LayoutParams) newNotice.getLayoutParams();
        column.removeView(newNotice);
        column.addView(newNotice, at + 1, place);
        header = newHeader;
        riskNotice = newNotice;
        header.setVisibility(headerShown ? View.VISIBLE : View.GONE);
        riskNotice.setVisibility(noticeShown ? View.VISIBLE : View.GONE);
    }

    /**
     * Shows the main page ([home]) with its header and notice, or a category page, whose name the
     * bar shows. Both have the search, which reaches any setting from wherever it starts.
     */
    void showPage(CharSequence title, boolean home, String query) {
        mountedQuery = query;
        showTitle(title, home);
        if (mountFailed) return;
        searchBox.setVisibility(View.VISIBLE);
        // showViewToggle brings it back on the main page's long list.
        if (!home) viewToggle.setVisibility(View.GONE);
        settingSearch = true;
        if (!search.getText().toString().equals(query)) search.setText(query);
        settingSearch = false;
        showBarTitle();
        if (query.isEmpty()) {
            search.clearFocus();
            hideKeyboard();
        }
    }

    /** The page under a search changed while the field keeps its focus and keyboard. */
    void showTitle(CharSequence title, boolean home) {
        mountedTitle = title;
        mountedHome = home;
        if (mountFailed) return;
        pageName = title;
        onHome = home;
        // The header belongs to the main page, and stays there while a search is typed.
        int shown = home ? View.VISIBLE : View.GONE;
        if (header.getVisibility() != shown) header.setVisibility(shown);
        int notice = home && riskNoticeDue() ? View.VISIBLE : View.GONE;
        if (riskNotice.getVisibility() != notice) riskNotice.setVisibility(notice);
        showBarTitle();
    }

    /** How many settings the search shows, or -1 when there is no search. */
    void showResults(int count) {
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
            if (!(current instanceof HushPinterestPreferenceFragment) || replaceFailedChild
                    || (retry && (current.getView() == null || current.getView().getParent() != container))) {
                HushPinterestPreferenceFragment replacement = new HushPinterestPreferenceFragment();
                if (current instanceof HushPinterestPreferenceFragment && current.isAdded()) {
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
            showPage(mountedTitle, mountedHome, mountedQuery);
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
        if (recovery != null) container.removeView(recovery);
        // The recovery page says what went wrong in its own words, under the bar's name.
        header.setVisibility(View.GONE);
        riskNotice.setVisibility(View.GONE);
        column.expand();
        showBarTitle();
        searchBox.setVisibility(View.GONE);
        viewToggle.setVisibility(View.GONE);
        showChips(null, "", null);
        hideUndo();
        search.clearFocus();
        hideKeyboard();
        results.removeCallbacks(showFound);
        results.setVisibility(View.GONE);
        recovery = new ScrollView(getContext());
        recovery.setTag(MOUNT_ERROR);
        recovery.setBackgroundColor(ScreenColors.DEFAULT.background);
        recovery.setFillViewport(true);
        LinearLayout content = new LinearLayout(getContext());
        content.setOrientation(LinearLayout.VERTICAL);
        recovery.addView(content, new ScrollView.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        LinearLayout message = new LinearLayout(getContext());
        message.setOrientation(LinearLayout.VERTICAL);
        TextView title = new TextView(getContext());
        title.setId(android.R.id.title);
        title.setText(L10n.t(getContext(), "HushPinterest settings couldn't open"));
        title.setAccessibilityHeading(true);
        message.addView(title);
        TextView summary = new TextView(getContext());
        summary.setId(android.R.id.summary);
        summary.setText(L10n.t(getContext(), "Try again, or go back to Pinterest."));
        message.addView(summary);
        content.addView(message);
        ScreenColors.recoveryMessage(message);
        message.setPadding(dp(32), dp(32), dp(32), dp(24));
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
        Button button = new Button(getContext());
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
        Window host = hostWindow();
        if (host != null && hostButtons == 0) hostButtons = lightButtonsOver(host);
        // The framework restores an existing child's view after this dialog's onViewCreated.
        if (mountFailed && recovery != null) coverChild();
    }

    @Override public void onStop() {
        Window host = hostWindow();
        if (host != null && hostButtons != 0) giveBackButtons(host, hostButtons);
        hostButtons = 0;
        super.onStop();
    }

    @Override public void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putBoolean(MOUNT_FAILED_STATE, mountFailed);
        outState.putBoolean(REPLACE_CHILD_STATE, replaceFailedChild);
    }

    @Override public void onDestroyView() {
        if (getView() != null) getView().removeCallbacks(retryMount);
        if (results != null) results.removeCallbacks(showFound);
        if (undoBar != null) undoBar.removeCallbacks(undoExpired);
        retryScheduled = false;
        recovery = null;
        container = null;
        super.onDestroyView();
    }

    private int dp(int value) {
        return Math.round(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, value,
                getResources().getDisplayMetrics()));
    }

    /**
     * Whether the screen reads right to left, so the way back points right: by the language picked
     * for HushPinterest, and otherwise by the phone's.
     */
    private boolean rightToLeft() {
        int picked = L10n.layoutDirection();
        if (picked != View.LAYOUT_DIRECTION_INHERIT) return picked == View.LAYOUT_DIRECTION_RTL;
        return getResources().getConfiguration().getLayoutDirection() == View.LAYOUT_DIRECTION_RTL;
    }
}
