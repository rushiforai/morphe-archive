/*
 * Ported and adapted for KazeXor Patches (Threads X0R) from
 * https://github.com/SysAdminDoc/HushThreads (GPL-3.0).
 * Original upstream copyright and license notices preserved below.
 */
/*
 * Forked from https://github.com/SysAdminDoc/Hushfacebook at 837bac40e (GPL-3.0),
 * modified for HushThreads (Threads), 2026.
 *
 * Copyright 2026 Hushfacebook contributors
 * https://github.com/SysAdminDoc/Hushfacebook
 *
 * Built on SysAdminDoc/hushfeed (GPL-3.0).
 *
 * The green Tap to apply changes bar and the Undo bar follow HushGram's settings dialog
 * (https://github.com/SysAdminDoc/HushGram, SettingsDialog.java).
 */
package app.zaxor.extension.threads.settings;

import android.app.Dialog;
import android.app.DialogFragment;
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

import app.zaxor.aurora.AuroraAboutDialog;
import app.zaxor.aurora.AuroraComponents;
import app.zaxor.aurora.AuroraConfig;
import app.zaxor.aurora.AuroraGraphics;
import app.zaxor.aurora.AuroraMotion;
import app.zaxor.aurora.AuroraThemeStudioDialog;
import app.zaxor.aurora.AuroraTokens;
import app.zaxor.extension.threads.shared.L10n;
import app.zaxor.extension.threads.shared.Logger;
import app.zaxor.extension.threads.system.ThreadsWindowController;

/**
 * The HushThreads screen: a full screen, black dialog with a title bar and the preference list.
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
    /** The argument naming the page the screen opens on: a route of {@link SettingsNavigation}. */
    static final String START_PAGE = "hushthreads_start_page";
    static final String RESTART_STATUS = "hushthreads_restart_status";
    static final String VIEW_TOGGLE = "hushthreads_view_toggle";
    static final String PAUSE_ACTION = "hushthreads_toolbar_pause";
    static final String PAGE_TITLE = "hushthreads_page_title";
    /** The build line in small type at the bottom of the settings. */
    static final String BUILD_DETAILS = "hushthreads_build_details";
    /** Tags of what shows in the container when the page couldn't be attached. */
    static final String ATTACH_FAILURE = "hushthreads_attach_failure";
    static final String ATTACH_RETRY = "hushthreads_attach_retry";
    static final String ATTACH_BACK = "hushthreads_attach_back";

    private TextView pageTitle;
    private LinearLayout rootFrame;
    /** What the bar calls the page once the header's name has scrolled away. */
    private CharSequence pageName = "Threads X0R";
    private HeaderColumn column;
    /** The header over the search: the logo, with the name and the version line beside it. */
    private View header;
    /** The card under the header that says what Meta can see, until Got it. */
    private View riskNotice;
    /** A category page's chips, under its search. */
    private CategoryStrip strip;
    /** Green, under the page, while a change waits for a restart. */
    private TextView restartBar;
    /** Under the page for a few seconds after Reset to defaults. */
    private LinearLayout undoBar;
    private TextView undoMessage;
    @Nullable
    private Runnable undoAction;
    private final Runnable undoExpired = this::hideUndo;
    /** Whether the main page is showing, which alone has the header and the notice. */
    private boolean onHome = true;
    static final String RISK_NOTICE = "hushthreads_risk_notice";
    static final String RISK_GOT_IT = "hushthreads_risk_got_it";
    static final String RESTART_BAR = "hushthreads_restart_bar";
    static final String UNDO_BAR = "hushthreads_undo_bar";
    static final String UNDO_ACTION = "hushthreads_undo_action";
    /** Material green 800, in every look: white reads on it at 5.1:1, and it stands 4:1 off the black page. */
    static final int RESTART_GREEN = 0xFF2E7D32;
    static final int RESTART_TINT = 0x40FFFFFF;
    static final int UNDO_SHOWN_MS = 8000;
    /** Pause, Resume or Undo, at the end of the bar on the main page. */
    Button pauseAction;
    private LinearLayout searchBox;
    /** Under the search: shows the settings as one list or a button per section. */
    private LinearLayout viewToggle;
    private ImageView viewToggleIcon;
    private TextView viewToggleLabel;
    private EditText search;
    private TextView results;
    private int found;
    private final Runnable showFound = () -> {
        String count = L10n.quantity(results.getContext(), found, "%1$d setting found", "%1$d settings found", found);
        results.setVisibility(View.VISIBLE);
        if (!count.contentEquals(results.getText())) results.setText(count);
    };
    private boolean settingSearch;
    /** How many changes wait for a restart, in the restart row's words. See {@link #liveStatus}. */
    private TextView restartStatus;

    /** The screen, set to open on [page], or on the first page for null or "". */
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
        try {
            super.onCreate(savedInstanceState);
        } catch (Exception ex) {
            // A saved page is put back in here, out of attachPage's reach, so one that fails to
            // attach would crash Threads. Taken away, it gives way to a fresh page when the view
            // is made, or to Retry and Back if that fails too. The second call lets the dialog
            // finish its own setup, now with no page to put back.
            Logger.printInfo(() -> "Could not put the saved preference list back", ex);
            dropBrokenPage();
            super.onCreate(null);
        }
        setStyle(STYLE_NO_TITLE, ScreenColors.THEME);
    }

    @Override
    public Dialog onCreateDialog(Bundle savedInstanceState) {
        // What the framework's own onCreateDialog builds, with Back first taking the list back to
        // where it was before a section jump. Dialog's back callback on Android 13 and newer ends
        // in onBackPressed as well, so this covers the gesture and the key alike.
        Dialog dialog = new Dialog(getActivity(), getTheme()) {
            @Override
            public void onBackPressed() {
                HushThreadsPreferenceFragment page = page();
                if (page != null && page.backFromJump()) return;
                super.onBackPressed();
            }
        };
        Window window = dialog.getWindow();
        if (window != null) {
            AuroraConfig cfg = AuroraConfig.load(getActivity());
            AuroraTokens.AuroraPalette ap = ScreenColors.aurora(getActivity());
            window.setBackgroundDrawable(AuroraGraphics.makeCanvasBackground(ap));
            window.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) window.setNavigationBarContrastEnforced(false);
            window.setSoftInputMode(android.view.WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
            AuroraMotion.applyWindowChrome(window, ap, cfg);
            ThreadsWindowController.applyToDialogWindow(window, getActivity());
        }
        return dialog;
    }

    @Override
    public void onStart() {
        super.onStart();
        refreshWindowEffects();
    }

    /** Re-applies Aurora Chrome, High Refresh Rate, FLAG_SECURE and OLED Night Dimmer immediately. */
    void refreshWindowEffects() {
        Dialog d = getDialog();
        if (d != null && d.getWindow() != null) {
            AuroraConfig cfg = AuroraConfig.load(getContext());
            AuroraTokens.AuroraPalette ap = ScreenColors.aurora(getContext());
            AuroraMotion.applyWindowChrome(d.getWindow(), ap, cfg);
            if (rootFrame != null) {
                rootFrame.setBackground(AuroraGraphics.makeCanvasBackground(ap));
            }
            ThreadsWindowController.applyToDialogWindow(d.getWindow(), getContext());
            if (getActivity() != null) {
                boolean sec = (d.getWindow().getAttributes().flags & android.view.WindowManager.LayoutParams.FLAG_SECURE) != 0;
                AuroraComponents.registerSecureHost(getActivity(), sec);
            }
        }
    }

    @Override
    public void onStop() {
        if (getActivity() != null && AuroraComponents.isHostSecure(getActivity())) {
            AuroraComponents.dismissAllForActivity(getActivity());
        }
        super.onStop();
    }

    /**
     * The settings page this dialog holds, or null before it's attached. Only a page that was
     * added counts: Android keeps one that failed partway in among its fragments after it's taken
     * away, and finding pages by container id found that one, after recreation too.
     */
    @Nullable
    private HushThreadsPreferenceFragment page() {
        for (android.app.Fragment page : getChildFragmentManager().getFragments()) {
            if (page instanceof HushThreadsPreferenceFragment && page.getId() == CONTAINER_ID) {
                return (HushThreadsPreferenceFragment) page;
            }
        }
        return null;
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup parent, Bundle savedInstanceState) {
        ScreenColors palette = ScreenColors.DEFAULT;
        AuroraTokens.AuroraPalette ap = ScreenColors.aurora(getContext());
        LinearLayout frame = new LinearLayout(getContext());
        rootFrame = frame;
        frame.setOrientation(LinearLayout.VERTICAL);
        frame.setBackground(AuroraGraphics.makeCanvasBackground(ap));
        HeaderColumn root = new HeaderColumn(getContext());
        column = root;
        frame.addView(root, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1));

        LinearLayout bar = new LinearLayout(getContext());
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        bar.setBackgroundColor(AuroraTokens.withAlpha(ap.dockBg, ap.dark ? 210 : 235));
        bar.setPaddingRelative(dp(4), dp(4), dp(10), dp(4));

        android.widget.ImageButton back = new android.widget.ImageButton(getContext());
        android.graphics.drawable.Drawable arrow = SettingsIcons.icon(getContext(), SettingsIcons.BACK, ap.textPrimary);
        arrow.setBounds(0, 0, dp(24), dp(24));
        arrow.setLayoutDirection(rightToLeft() ? View.LAYOUT_DIRECTION_RTL : View.LAYOUT_DIRECTION_LTR);
        back.setImageDrawable(arrow);
        back.setPadding(dp(12), dp(12), dp(12), dp(12));
        ScreenColors.pressFeedback(back, palette.title, true);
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
            HushThreadsPreferenceFragment page = page();
            if (page != null && page.backFromJump()) return;
            SettingsEntry.onClosedByUser();
            dismissAllowingStateLoss();
        });
        bar.addView(back, new LinearLayout.LayoutParams(dp(48), dp(48)));
        boolean largeText = getResources().getConfiguration().fontScale >= 1.5f;
        LinearLayout labels = bar;
        if (largeText) {
            labels = new LinearLayout(getContext());
            labels.setOrientation(LinearLayout.VERTICAL);
            bar.addView(labels, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        }

        TextView title = new TextView(getContext());
        pageTitle = title;
        title.setTag(PAGE_TITLE);
        title.setText("Threads X0R");
        title.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_START);
        // The bar, every page opened from it and search all show their name here, in the logo's blues.
        ShimmerTitle.wear(title, ap.bgTop);
        title.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        title.setIncludeFontPadding(false);
        title.setPaddingRelative(dp(8), dp(8), dp(8), dp(8));
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 22);
        title.setAutoSizeTextTypeUniformWithConfiguration(12, 22, 1, TypedValue.COMPLEX_UNIT_SP);
        title.setMaxLines(1);
        title.setAccessibilityHeading(true);
        labels.addView(title, new LinearLayout.LayoutParams(largeText ? ViewGroup.LayoutParams.MATCH_PARENT : 0,
                ViewGroup.LayoutParams.WRAP_CONTENT, largeText ? 0 : 1));
        pauseAction = new Button(getContext());
        pauseAction.setTag(PAUSE_ACTION);
        pauseAction.setVisibility(View.GONE);
        LinearLayout.LayoutParams actionPlace = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        actionPlace.gravity = Gravity.END;
        labels.addView(pauseAction, actionPlace);

        String effLang = ScreenColors.resolveEffectiveAuroraLang(getContext());
        app.zaxor.aurora.AuroraI18n.applyLayoutDirection(frame, effLang);
        boolean vi = app.zaxor.aurora.AuroraI18n.LANG_VI.equals(effLang);
        Runnable onAuroraChanged = () -> {
            android.app.Activity act = getActivity();
            if (act != null && !act.isFinishing() && !act.isDestroyed()) {
                String currentPage = startPage();
                dismissAllowingStateLoss();
                View decor = act.getWindow() != null ? act.getWindow().getDecorView() : null;
                Runnable reopen = () -> {
                    try {
                        SettingsDialog next = SettingsDialog.onPage(currentPage);
                        next.show(act.getFragmentManager(), "hushthreads_settings");
                    } catch (Throwable ignored) { }
                };
                if (decor != null) decor.post(reopen);
                else reopen.run();
                return;
            }
            refreshWindowEffects();
        };
        FrameLayout studioBtn = AuroraComponents.makeIconButton(getContext(), ap, AuroraGraphics.Icon.PALETTE,
                ap.accentInk,
                app.zaxor.aurora.AuroraI18n.s(effLang, app.zaxor.aurora.AuroraGlobalStrings.K_OPEN_THEME_STUDIO),
                v -> {
                    if (getActivity() != null) {
                        AuroraThemeStudioDialog.show(getActivity(), ScreenColors.brandSpec(getContext()), vi, onAuroraChanged);
                    }
                });
        LinearLayout.LayoutParams stLp = new LinearLayout.LayoutParams(dp(44), dp(44));
        stLp.setMarginStart(dp(4));
        bar.addView(studioBtn, stLp);

        FrameLayout modeBtn = AuroraComponents.makeIconButton(getContext(), ap,
                ap.dark ? AuroraGraphics.Icon.SUN : AuroraGraphics.Icon.MOON,
                AuroraTokens.ensureReadableInk(ap.accentSecondary, ap.chipBg, 4.5),
                app.zaxor.aurora.AuroraI18n.s(effLang, app.zaxor.aurora.AuroraGlobalStrings.K_CYCLE_SURFACE_MODE),
                v -> {
                    AuroraConfig.cycleSurfaceMode(getContext());
                    onAuroraChanged.run();
                });
        LinearLayout.LayoutParams mdLp = new LinearLayout.LayoutParams(dp(44), dp(44));
        mdLp.setMarginStart(dp(4));
        bar.addView(modeBtn, mdLp);

        FrameLayout infoBtn = AuroraComponents.makeIconButton(getContext(), ap, AuroraGraphics.Icon.INFO,
                ap.textPrimary,
                app.zaxor.aurora.AuroraI18n.s(effLang, app.zaxor.aurora.AuroraGlobalStrings.K_ABOUT_CHANGELOG),
                v -> {
                    if (getActivity() != null) {
                        int active = 0;
                        int total = 0;
                        try {
                            for (app.zaxor.extension.threads.shared.settings.Setting<?> s
                                    : app.zaxor.extension.threads.shared.settings.Setting.allLoadedSettings()) {
                                if (s instanceof app.zaxor.extension.threads.shared.settings.BooleanSetting) {
                                    total++;
                                    if (Boolean.TRUE.equals(s.get())) active++;
                                }
                            }
                        } catch (Throwable ignored) { }
                        AuroraAboutDialog.show(getActivity(), ScreenColors.brandSpec(getContext()), active, total, vi);
                    }
                });
        LinearLayout.LayoutParams inLp = new LinearLayout.LayoutParams(dp(44), dp(44));
        inLp.setMarginStart(dp(4));
        bar.addView(infoBtn, inLp);

        root.addView(bar);
        View divider = new View(getContext());
        divider.setBackgroundColor(ap.divider);
        root.addView(divider, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(1)));
        // The bar and its line stay put while the header, the search and the list scroll under them.
        root.pin(2);

        header = SettingsHeader.addTo(root, palette);
        // Aurora X0R v3.0 Global 38-Language Picker & In-App Support Center bar
        LinearLayout auroraUtilityRow = new LinearLayout(getContext());
        auroraUtilityRow.setOrientation(LinearLayout.HORIZONTAL);
        auroraUtilityRow.setGravity(Gravity.CENTER_VERTICAL);
        auroraUtilityRow.setPaddingRelative(dp(ScreenColors.CARD_SIDE_DP), dp(6), dp(ScreenColors.CARD_SIDE_DP), dp(6));
        String thLangMode = AuroraConfig.getLanguageMode(getContext());
        String thLangLabel = app.zaxor.aurora.AuroraI18n.LANG_AUTO.equals(thLangMode)
                ? app.zaxor.aurora.AuroraGlobalStrings.findLocale(effLang).nativeName
                : app.zaxor.aurora.AuroraI18n.displayLabel(thLangMode);
        View thLangBtn = app.zaxor.aurora.AuroraHubChrome.makeVectorPillButton(
                getContext(), ap, AuroraGraphics.Icon.GLOBE, ap.accentInk, thLangLabel,
                app.zaxor.aurora.AuroraI18n.s(effLang, app.zaxor.aurora.AuroraGlobalStrings.K_LANGUAGE_PICKER), v -> {
                    if (getActivity() != null) {
                        app.zaxor.aurora.AuroraLanguagePickerDialog.show(
                                getActivity(), ScreenColors.brandSpec(getContext()), thLangMode, chosen -> {
                                    String threadsTag = toThreadsL10nTag(chosen);
                                    app.zaxor.extension.threads.system.ThreadsX0rSettings.LANGUAGE_OVERRIDE.save(threadsTag);
                                    L10n.clearCache();
                                    onAuroraChanged.run();
                                });
                    }
                });
        LinearLayout.LayoutParams thL1 = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        thL1.setMarginEnd(dp(8));
        auroraUtilityRow.addView(thLangBtn, thL1);
        View thSupBtn = app.zaxor.aurora.AuroraHubChrome.makeVectorPillButton(
                getContext(), ap, AuroraGraphics.Icon.SUPPORT,
                AuroraTokens.ensureReadableInk(ap.accentSecondary, ap.chipBg, 4.5),
                app.zaxor.aurora.AuroraI18n.s(effLang, app.zaxor.aurora.AuroraGlobalStrings.K_SUPPORT_CENTER),
                app.zaxor.aurora.AuroraI18n.s(effLang, app.zaxor.aurora.AuroraGlobalStrings.K_SUPPORT_TITLE), v -> {
                    if (getActivity() != null) {
                        int active = 0;
                        int total = 0;
                        try {
                            for (app.zaxor.extension.threads.shared.settings.Setting<?> s
                                    : app.zaxor.extension.threads.shared.settings.Setting.allLoadedSettings()) {
                                if (s instanceof app.zaxor.extension.threads.shared.settings.BooleanSetting) {
                                    total++;
                                    if (Boolean.TRUE.equals(s.get())) active++;
                                }
                            }
                        } catch (Throwable ignored) { }
                        app.zaxor.aurora.AuroraSupportCenterDialog.show(
                                getActivity(), ScreenColors.brandSpec(getContext()), active, total, effLang);
                    }
                });
        auroraUtilityRow.addView(thSupBtn, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        root.addView(auroraUtilityRow, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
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

        restartBar = restartBar(palette);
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
        // Threads targets a recent API, so its windows are edge to edge: keep the bars and the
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

    @Override
    public void onDestroyView() {
        if (undoBar != null) undoBar.removeCallbacks(undoExpired);
        super.onDestroyView();
    }

    /**
     * About your account, under the header on the main page until Got it: Threads doesn't allow a
     * changed app, nobody has reported a ban for these patches so far, and the switches with a red !
     * are the ones Meta can see. Got it takes it off for good.
     */
    private View buildRiskNotice(LinearLayout root, ScreenColors palette) {
        android.content.Context context = getContext();
        LinearLayout card = new LinearLayout(context);
        card.setTag(RISK_NOTICE);
        card.setOrientation(LinearLayout.HORIZONTAL);
        card.setPaddingRelative(dp(16), dp(14), dp(16), dp(6));
        GradientDrawable surface = new GradientDrawable();
        surface.setColor(palette.card);
        surface.setCornerRadius(dp(ScreenColors.CARD_RADIUS_DP));
        card.setBackground(surface);
        ImageView bang = new ImageView(context);
        bang.setImageDrawable(new MetaSees.Bang(palette.danger, getResources().getDisplayMetrics().density));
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
        text.setText(riskText());
        text.setTextColor(palette.summary);
        text.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        text.setLineSpacing(dp(2), 1);
        LinearLayout.LayoutParams textSpace = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        textSpace.topMargin = dp(4);
        texts.addView(text, textSpace);
        TextView gotIt = new TextView(context);
        gotIt.setTag(RISK_GOT_IT);
        gotIt.setText(L10n.t(context, "Got it"));
        // The heading blue reads at 7:1 on the card, where the accent is under 4.5:1.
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
        place.setMargins(dp(ScreenColors.CARD_SIDE_DP), dp(4), dp(ScreenColors.CARD_SIDE_DP), dp(10));
        root.addView(card, place);
        card.setVisibility(riskNoticeDue() ? View.VISIBLE : View.GONE);
        return card;
    }

    /** The notice's words. Nobody has reported a Threads ban for these patches, so it says so. */
    static String riskText() {
        return L10n.t("Threads doesn't allow changed versions of its app. So far we haven't seen any reports of "
                + "Threads accounts being banned for using these patches. Switches with a red ! change what the app "
                + "tells Meta, so Meta can see when they're on. Leave those off if you'd rather keep that private.");
    }

    private static boolean riskNoticeDue() {
        return !app.zaxor.extension.threads.shared.settings.BaseSettings.RISK_NOTICE_DISMISSED.savedValue();
    }

    /** Got it: the notice goes now and stays off on every later open. */
    private void dismissRiskNotice() {
        app.zaxor.extension.threads.shared.settings.BaseSettings.RISK_NOTICE_DISMISSED.save(true);
        riskNotice.setVisibility(View.GONE);
        // Focus was on Got it, which is gone: the search under it is next in line.
        searchBox.sendAccessibilityEvent(android.view.accessibility.AccessibilityEvent.TYPE_VIEW_FOCUSED);
    }

    /**
     * Tap to apply changes, under the page and off until a change waits on a restart: green in
     * every look, with white bold text in its middle, the restart glyph on a lighter tile at its
     * start and a white chevron as wide as the tile at its end.
     */
    private TextView restartBar(ScreenColors palette) {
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
            HushThreadsPreferenceFragment page = page();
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
        surface.setCornerRadius(dp(ScreenColors.CARD_RADIUS_DP));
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

    /**
     * The bar leaves the name off while the header under it shows it, and names the page again
     * once the header has scrolled away. While a search is typed it says so. Invisible rather than
     * gone, so the bar keeps its height and its buttons stay where they were.
     */
    private void showBarTitle() {
        if (pageTitle == null || column == null || header == null) return;
        boolean searching = searchBox.getVisibility() == View.VISIBLE && search.length() > 0;
        CharSequence text = searching ? L10n.t("Search settings") : pageName;
        if (!TextUtils.equals(text, pageTitle.getText())) pageTitle.setText(text);
        // "Search settings" names what the screen is doing, not the page; the header's name, which
        // stays during a search, is the page's heading then.
        if (pageTitle.isAccessibilityHeading() == searching) pageTitle.setAccessibilityHeading(!searching);
        // A category page names itself in its own row at the top, so the bar keeps only Back.
        boolean nameShows = !searching && (!onHome || header.getVisibility() == View.VISIBLE
                && (!column.isLaidOut() || header.getBottom() > column.getScrollY() + column.pinnedBottom()));
        int shown = nameShows ? View.INVISIBLE : View.VISIBLE;
        if (pageTitle.getVisibility() != shown) pageTitle.setVisibility(shown);
    }

    private void buildSearch(LinearLayout root) {
        ScreenColors palette = ScreenColors.DEFAULT;
        AuroraTokens.AuroraPalette ap = ScreenColors.aurora(getContext());
        searchBox = new LinearLayout(getContext());
        searchBox.setGravity(Gravity.CENTER_VERTICAL);
        searchBox.setBackground(AuroraGraphics.makeGlassCard(getContext(), ap, true, false, 0));
        searchBox.setAddStatesFromChildren(true);
        searchBox.setPaddingRelative(dp(14), 0, dp(4), 0);
        ImageView icon = new ImageView(getContext());
        icon.setImageDrawable(SettingsIcons.icon(getContext(), SettingsIcons.SEARCH, ap.textSecondary));
        icon.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        searchBox.addView(icon, new LinearLayout.LayoutParams(dp(20), dp(20)));
        search = new EditText(getContext());
        search.setHint(L10n.t("Search settings"));
        search.setContentDescription(L10n.t("Search settings"));
        search.setSingleLine(true);
        search.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        search.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        search.setImeOptions(android.view.inputmethod.EditorInfo.IME_ACTION_SEARCH
                | android.view.inputmethod.EditorInfo.IME_FLAG_NO_FULLSCREEN
                | android.view.inputmethod.EditorInfo.IME_FLAG_NO_EXTRACT_UI);
        search.setBackground(null);
        search.setTextColor(ap.textPrimary);
        search.setHintTextColor(ap.textMuted);
        palette.paintTextEditing(search);
        search.setPaddingRelative(dp(12), dp(10), 0, dp(10));
        search.setMinimumHeight(dp(48));
        searchBox.addView(search, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        android.widget.ImageButton clear = new android.widget.ImageButton(getContext());
        clear.setImageDrawable(SettingsIcons.icon(getContext(), SettingsIcons.CLOSE, palette.summary));
        ScreenColors.pressFeedback(clear, palette.summary, true);
        clear.setPadding(dp(12), dp(12), dp(12), dp(12));
        clear.setContentDescription(L10n.t("Clear search"));
        // At large text sizes an empty button's reserved width cuts off the search hint.
        int emptyClearVisibility = getResources().getConfiguration().fontScale >= 1.5f
                ? View.GONE : View.INVISIBLE;
        clear.setVisibility(emptyClearVisibility);
        clear.setOnClickListener(ignored -> {
            search.setText("");
            search.requestFocus();
        });
        searchBox.addView(clear, new LinearLayout.LayoutParams(dp(48), dp(48)));
        search.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence text, int start, int count, int after) { }
            @Override public void onTextChanged(CharSequence text, int start, int before, int count) {
                clear.setVisibility(text.length() == 0 ? emptyClearVisibility : View.VISIBLE);
                showBarTitle();
                HushThreadsPreferenceFragment page = page();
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
        // On the 18 dp line the section cards and the restart bar stand on.
        layout.setMargins(dp(18), dp(4), dp(18), dp(12));
        root.addView(searchBox, layout);
        buildViewToggle(root, palette);
        // Typed letters alone tell a screen reader nothing about the list below, so the count is
        // spoken from a polite live region, once the typing has settled.
        results = new TextView(getContext());
        results.setTextColor(palette.summary);
        results.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        results.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
        results.setVisibility(View.GONE);
        LinearLayout.LayoutParams place = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        place.setMarginStart(dp(20));
        place.setMarginEnd(dp(20));
        place.topMargin = dp(8);
        place.bottomMargin = dp(8);
        root.addView(results, place);
        // A newly opened screen must not steal focus and raise the keyboard.
        root.setFocusableInTouchMode(true);
        root.requestFocus();
        searchBox.setVisibility(View.GONE);
    }

    /**
     * Under the search, a row of the page like a section's button: it shows every section's rows
     * on one list, or a button per section, and offers whichever the list isn't showing. It stays
     * while a search is typed.
     */
    private void buildViewToggle(LinearLayout root, ScreenColors palette) {
        viewToggle = new LinearLayout(getContext());
        viewToggle.setTag(VIEW_TOGGLE);
        viewToggle.setOrientation(LinearLayout.HORIZONTAL);
        viewToggle.setGravity(Gravity.CENTER_VERTICAL);
        viewToggle.setMinimumHeight(dp(48));
        viewToggle.setPaddingRelative(dp(20), dp(4), dp(20), dp(4));
        GradientDrawable surface = new GradientDrawable();
        surface.setColor(palette.card);
        surface.setStroke(dp(1), palette.interactionOutline(palette.outline));
        // Edge to edge like the rows under it: only the line along its bottom shows.
        android.graphics.drawable.Drawable inset = new InsetDrawable(surface, -dp(1), -dp(1), -dp(1), 0);
        viewToggle.setBackground(new RippleDrawable(ScreenColors.interactionRipple(palette.heading), inset, null));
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
            HushThreadsPreferenceFragment page = page();
            if (page != null && page.navigation != null) page.navigation.showAsList(!page.navigation.listMode());
        });
        showViewToggle(false);
        viewToggle.setVisibility(View.GONE);
        root.addView(viewToggle, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
    }

    /**
     * Under the search on the main page's long list ([list]): Show settings by category, back to
     * the categories. With the categories showing, their own bottom card offers the long list.
     */
    void showViewToggle(boolean list) {
        CharSequence label = L10n.t("Show settings by category");
        if (!TextUtils.equals(label, viewToggleLabel.getText())) viewToggleLabel.setText(label);
        viewToggleIcon.setImageDrawable(SettingsIcons.icon(getContext(), SettingsIcons.FEED, ScreenColors.DEFAULT.heading));
        int shown = list && onHome ? View.VISIBLE : View.GONE;
        if (viewToggle.getVisibility() != shown) viewToggle.setVisibility(shown);
    }

    /**
     * A line a screen reader reads whenever its words change, and nobody sees. It's a polite live
     * region, so the words wait for whatever is being read and focus stays where it is. The row
     * that shows the same words is built again on every change, and a new view's text is no change
     * to read, so the words are kept here, in a view that stays for as long as the screen does. The
     * line is one clear pixel over the top of the list, and takes no room.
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
     * The restart row's title while a change waits for a restart, and null once none does. Words
     * the line already holds are left alone: a screen reader reads a change, and reads it once.
     */
    void showRestartStatus(@Nullable CharSequence title) {
        String text = title == null ? "" : title.toString();
        if (!text.contentEquals(restartStatus.getText())) restartStatus.setText(text);
    }

    /**
     * Shows the main page ([home]) with its header and notice, or a category page, whose own row
     * at the top names it, so the bar keeps only the back arrow. Both have the search.
     */
    void showPage(CharSequence title, boolean home, String query) {
        pageName = title;
        onHome = home;
        // The header belongs to the main page, and stays there while a search is typed.
        int shown = home ? View.VISIBLE : View.GONE;
        if (header.getVisibility() != shown) header.setVisibility(shown);
        int notice = home && riskNoticeDue() ? View.VISIBLE : View.GONE;
        if (riskNotice.getVisibility() != notice) riskNotice.setVisibility(notice);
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

    /** How many settings the search shows, or -1 when there is no search. */
    void showResults(int count) {
        results.removeCallbacks(showFound);
        if (count < 0) {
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
        // A page the framework saved comes back by itself, into the container with the same id.
        if (page() == null) attachPage();
    }

    /**
     * Puts a new preference page in the container. A page that fails before it's attached can't
     * show its own Retry and Back, so the dialog shows them in its place. Nothing here writes a
     * setting, so a retry opens on the choices that were saved.
     */
    private void attachPage() {
        View failure = getView() == null ? null : getView().findViewWithTag(ATTACH_FAILURE);
        if (failure != null) ((ViewGroup) failure.getParent()).removeView(failure);
        android.app.FragmentManager children = getChildFragmentManager();
        try {
            children.beginTransaction()
                    .replace(CONTAINER_ID, new HushThreadsPreferenceFragment())
                    .commitNow();
            return;
        } catch (Exception ex) {
            // The recovery below is what the person sees, so the log stays quiet about it.
            Logger.printInfo(() -> "Could not show the preference list", ex);
        }
        dropBrokenPage();
        showAttachFailure();
    }

    /**
     * A page that failed partway in is still added to the container. Left there, Back would ask
     * it about a list it never built, and the next lifecycle step would attach it again behind
     * Retry and Back.
     */
    private void dropBrokenPage() {
        android.app.Fragment broken = page();
        if (broken == null) return;
        try {
            getChildFragmentManager().beginTransaction().remove(broken).commitNowAllowingStateLoss();
        } catch (Exception ex) {
            Logger.printInfo(() -> "Could not take away the page that failed", ex);
        }
    }

    /**
     * Retry and Back where the page should be, with the words and colours of the page's own
     * recovery, in a scroll view so both stay reachable at the largest text sizes.
     */
    private void showAttachFailure() {
        View root = getView();
        ViewGroup container = root == null ? null : root.findViewById(CONTAINER_ID);
        if (container == null) return;
        container.removeAllViews();
        android.content.Context context = getContext();

        LinearLayout column = new LinearLayout(context);
        column.setOrientation(LinearLayout.VERTICAL);
        LinearLayout message = new LinearLayout(context);
        message.setOrientation(LinearLayout.VERTICAL);
        TextView title = new TextView(context);
        title.setId(android.R.id.title);
        title.setText(L10n.t(context, "HushThreads settings couldn't open"));
        title.setAccessibilityHeading(true);
        message.addView(title, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        TextView summary = new TextView(context);
        summary.setId(android.R.id.summary);
        summary.setText(L10n.t(context, "Try again, or go back to Threads."));
        message.addView(summary, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        column.addView(message, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        ScreenColors.recoveryMessage(message);

        // Retry leads, as it does on the page's own recovery: it's the one that can fix this.
        recoveryAction(column, ATTACH_RETRY, L10n.t(context, "Retry"), true, ignored -> attachPage());
        recoveryAction(column, ATTACH_BACK, L10n.t(context, "Back"), false, ignored -> {
            Dialog dialog = getDialog();
            if (dialog != null) {
                dialog.cancel();
            } else {
                SettingsEntry.onClosedByUser();
                dismissAllowingStateLoss();
            }
        });

        android.widget.ScrollView scroll = new android.widget.ScrollView(context);
        scroll.setTag(ATTACH_FAILURE);
        scroll.setFillViewport(true);
        // Its views share the page's ids, and the page saves its own state under them.
        scroll.setSaveFromParentEnabled(false);
        scroll.addView(column);
        container.addView(scroll, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT));
    }

    private static void recoveryAction(LinearLayout column, String tag, String label, boolean primary,
                                       View.OnClickListener action) {
        TextView row = new TextView(column.getContext());
        row.setId(android.R.id.title);
        row.setTag(tag);
        row.setText(label);
        row.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        row.setFocusable(true);
        row.setOnClickListener(action);
        row.setAccessibilityDelegate(new View.AccessibilityDelegate() {
            @Override
            public void onInitializeAccessibilityNodeInfo(View host, AccessibilityNodeInfo info) {
                super.onInitializeAccessibilityNodeInfo(host, info);
                info.setClassName(Button.class.getName());
            }
        });
        column.addView(row, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        ScreenColors.recoveryAction(row, primary);
    }

    private int dp(int value) {
        return Math.round(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, value,
                getResources().getDisplayMetrics()));
    }

    private static String toThreadsL10nTag(String auroraCode) {
        if (auroraCode == null || auroraCode.isEmpty()
                || app.zaxor.aurora.AuroraI18n.LANG_AUTO.equals(auroraCode)) {
            return "auto";
        }
        if ("pt-BR".equalsIgnoreCase(auroraCode)) return "pt-rbr";
        if ("zh-TW".equalsIgnoreCase(auroraCode)) return "zh-rtw";
        if ("id".equalsIgnoreCase(auroraCode)) return "in";
        return auroraCode.toLowerCase(java.util.Locale.ROOT);
    }

    /** Whether the active Threads/Aurora language reads right to left, so the way back points right. */
    private boolean rightToLeft() {
        return app.zaxor.aurora.AuroraI18n.isRtl(ScreenColors.resolveEffectiveAuroraLang(getContext()));
    }
}
