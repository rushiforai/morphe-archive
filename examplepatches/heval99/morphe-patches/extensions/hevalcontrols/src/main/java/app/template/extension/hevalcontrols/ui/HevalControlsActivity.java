// Based on SysAdminDoc/HushMessenger (GPL-3.0), extensions/messenger/src/main/java/app/hushmessenger/extension/SettingsActivity.java:
// a framework Activity with views built in code, edge-to-edge insets including the display cutout, a safe-mode
// banner with Resume, sensitive clipboard copy and a restart through Intent.makeRestartActivityTask;
// modified 2026-10-14: new, much smaller screen for the patch-time registry (categories, states, restart badge),
// minSdk 23 guards, light/dark/AMOLED palettes, OnBackInvokedCallback on API 33+, row-level accessibility.
// 2026-11-03: list settings (a row per list feature and the ListPicker panel).
// 2026-11-09: row and category icons (Icons), collapsible category sections and a search field.
// 2026-11-11: readability: larger, higher-contrast descriptions cut at two lines, sentence-case headings.
// 2026-12-17: page rows (Feature.KIND_PAGE) that show a page built by the app's own extension.
// 2026-12-18: an info button on rows whose description is cut, opening the full text (issue #274).
// 2026-12-19: Heval Controls 2.0: a screen stack (home with search and categories, one page per category,
// settings management with file export and import, diagnostics, about), compact rows without state labels,
// one restart notice, patch-time features in their own read-only section, Material You accents.

package app.template.extension.hevalcontrols.ui;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ObjectAnimator;
import android.annotation.TargetApi;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.ActivityNotFoundException;
import android.content.ClipData;
import android.content.ClipDescription;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.PersistableBundle;
import android.text.Editable;
import android.text.InputType;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.text.style.ForegroundColorSpan;
import android.text.style.RelativeSizeSpan;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.view.WindowManager;
import android.view.accessibility.AccessibilityManager;
import android.view.accessibility.AccessibilityNodeInfo;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;
import android.window.OnBackInvokedCallback;
import android.window.OnBackInvokedDispatcher;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import app.template.extension.hevalcontrols.CrashGuard;
import app.template.extension.hevalcontrols.Feature;
import app.template.extension.hevalcontrols.Groups;
import app.template.extension.hevalcontrols.HevalSettings;
import app.template.extension.hevalcontrols.Registry;
import app.template.extension.hevalcontrols.SettingsLayout;
import app.template.extension.hevalcontrols.SettingsLayout.Item;
import app.template.extension.hevalcontrols.SettingsSearch;
import app.template.extension.hevalcontrols.SettingsTransfer;

/**
 * The Patch settings screen. Declared {@code exported="false"} by the patch: only the patched app
 * itself can open it, through {@link #open(Context)} from an in-app entry point. It reads nothing
 * from its intent, so starting it can never change a setting.
 *
 * <p>One activity with a stack of screens ({@link #stack}), each rebuilt from the registry when shown:
 * <ul>
 *   <li>Home: notices (safe mode, restart, pause), a search field, one row per category
 *       ({@link Groups}) and the general rows. An app with few features ({@link SettingsLayout#isFlat})
 *       lists its settings on Home instead of in categories.</li>
 *   <li>A category: its sections ({@link Feature#category}) with switches, choices, lists and pages, and
 *       its patch-time features last, read-only.</li>
 *   <li>A list picker ({@link ListPicker}) or an app page ({@link Feature#page}).</li>
 *   <li>Settings management (file and clipboard transfer, profiles, Calm mode, reset), Help and
 *       diagnostics, About.</li>
 * </ul>
 * The stack, the search text and each screen's scroll position survive a configuration change.
 */
@SuppressWarnings("unused")
public final class HevalControlsActivity extends Activity {
    static final String TITLE = "Patch settings";
    /** Row descriptions are cut after this many lines; the info button and spoken text have the full text. */
    static final int DESCRIPTION_LINES = 2;
    /** The static factory a page class provides: {@code View create(Activity, Runnable close, Runnable restart)}. */
    static final String PAGE_FACTORY = "create";

    static final String HOME = "home", MANAGE = "manage", DIAGNOSTICS = "diagnostics", ABOUT = "about";
    static final String GROUP = "group:", LIST = "list:", PAGE = "page:";

    private static final String STATE_STACK = "heval_stack";
    private static final String STATE_QUERY = "heval_query";
    private static final String STATE_SCROLL = "heval_scroll";
    private static final String STATE_PICKER_QUERY = "heval_picker_query";
    private static final int REQUEST_EXPORT = 0x4851, REQUEST_IMPORT = 0x4852;
    /** Search results shown at most; a longer list means the query is too short to help. */
    private static final int MAX_RESULTS = 60;

    /**
     * Whether {@link #open(Context)} can show the screen: registered in the manifest, or hosted under a
     * stock activity's name on a Root Mount install (see {@link MountHost}). Never throws.
     */
    public static boolean canOpen(Context context) {
        return MountHost.canOpen(context);
    }

    /** Opens the screen; for in-app menu hooks. Registered or hosted, see {@link MountHost}. Never throws. */
    public static void open(Context context) {
        MountHost.open(context);
    }

    private Palette palette;
    private Views views;
    private SettingsLayout layout;
    private Profiles profiles;

    private LinearLayout root;
    private LinearLayout appBar;
    private TextView appBarTitle;
    private FrameLayout body;
    private ScrollView scroll;

    /** Screen ids, Home first. */
    private final ArrayList<String> stack = new ArrayList<>();
    /** Scroll position per screen id, kept while the screen is in the stack. */
    private final Bundle scrollPositions = new Bundle();
    /** The row a screen should focus when it is shown again (the row that opened the next screen). */
    private final Map<String, String> returnFocus = new HashMap<>();
    /** Item key to highlight after the next render (a search result was opened). */
    private String pendingJump;
    private String query = "";
    private String pickerQuery;

    /** Views of the shown screen that {@link #refresh()} updates. */
    private final List<Runnable> bindings = new ArrayList<>();
    /** Row views of the shown screen by item key, for jumps and focus. */
    private final Map<String, View> rowViews = new HashMap<>();
    private EditText searchField;
    private LinearLayout results, categories;

    /** The open list picker or app page, or null. */
    private ListPicker picker;
    private View pageView;
    private Object backCallback;
    /** The open dialog, dismissed with the screen (rotation recreates it without the dialog). */
    private android.app.Dialog dialog;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        // Normally done by the init provider; repeated here in case the provider never ran.
        HevalSettings.initFromScreen(this);
        palette = Palette.resolve(this, HevalSettings.theme()).withDynamicAccent(this);
        setTheme(palette.light ? android.R.style.Theme_Material_Light_NoActionBar : android.R.style.Theme_Material_NoActionBar);
        super.onCreate(savedInstanceState);
        setTitle(TITLE);
        // Hosted under a stock activity's name (Root Mount): recents would show that activity's label.
        if (Build.VERSION.SDK_INT >= 28 && MountHost.isHosted(getIntent())) nameTask();
        views = new Views(this, palette);
        layout = SettingsLayout.of(Registry.get().features());
        profiles = new Profiles(this);

        root = views.column();
        root.setBackgroundColor(palette.background);
        // Follows the locale; the host's android:supportsRtl still decides whether RTL applies.
        root.setLayoutDirection(View.LAYOUT_DIRECTION_LOCALE);
        // Tapjacking: ignore touches while another window covers this one.
        root.setFilterTouchesWhenObscured(true);
        applyInsets(root);
        appBar = buildAppBar();
        root.addView(appBar, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        body = new FrameLayout(this);
        root.addView(body, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1));
        setContentView(root);
        configureSystemBars();
        // The search fields: below API 30 the window resizes for the keyboard; on API 30+ the root is
        // padded by the IME inset instead (edge-to-edge windows are not resized).
        getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE
                | WindowManager.LayoutParams.SOFT_INPUT_STATE_HIDDEN);

        if (savedInstanceState != null) {
            ArrayList<String> saved = savedInstanceState.getStringArrayList(STATE_STACK);
            if (saved != null) for (String screen : saved) if (isKnownScreen(screen)) stack.add(screen);
            String savedQuery = savedInstanceState.getString(STATE_QUERY);
            if (savedQuery != null) query = savedQuery;
            Bundle positions = savedInstanceState.getBundle(STATE_SCROLL);
            if (positions != null) scrollPositions.putAll(positions);
            pickerQuery = savedInstanceState.getString(STATE_PICKER_QUERY);
        }
        if (stack.isEmpty() || !HOME.equals(stack.get(0))) {
            stack.clear();
            stack.add(HOME);
        }
        render();
    }

    @Override
    protected void onResume() {
        super.onResume();
        // A page or another screen may have changed settings meanwhile.
        refresh();
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        rememberScroll();
        outState.putStringArrayList(STATE_STACK, new ArrayList<>(stack));
        outState.putString(STATE_QUERY, query);
        outState.putBundle(STATE_SCROLL, scrollPositions);
        if (picker != null) outState.putString(STATE_PICKER_QUERY, picker.query());
    }

    private boolean isKnownScreen(String screen) {
        if (screen == null) return false;
        if (screen.equals(HOME) || screen.equals(MANAGE) || screen.equals(DIAGNOSTICS) || screen.equals(ABOUT)) return true;
        if (screen.startsWith(GROUP)) return layout.page(screen.substring(GROUP.length())) != null;
        Feature feature = Registry.get().feature(screen.substring(screen.indexOf(':') + 1));
        if (screen.startsWith(LIST)) return feature != null && feature.isList();
        if (screen.startsWith(PAGE)) return feature != null && feature.isPage();
        return false;
    }

    /** Gives the task our name in recents; the host's manifest label would show otherwise. */
    @SuppressWarnings("deprecation")
    private void nameTask() {
        try {
            setTaskDescription(new android.app.ActivityManager.TaskDescription(TITLE));
        } catch (Throwable failure) {
            // Cosmetic only.
        }
    }

    // -------------------------------------------------------------------------------------------
    // Window: edge-to-edge (enforced from targetSdk 35 on Android 15) and system bar icons
    // -------------------------------------------------------------------------------------------

    @SuppressWarnings("deprecation")
    private void configureSystemBars() {
        Window window = getWindow();
        if (Build.VERSION.SDK_INT >= 30) {
            window.setDecorFitsSystemWindows(false);
            if (Build.VERSION.SDK_INT < 35) {
                window.setStatusBarColor(Color.TRANSPARENT);
                window.setNavigationBarColor(Color.TRANSPARENT);
            }
            Api30.lightBars(window, palette.light);
        } else {
            window.setStatusBarColor(palette.background);
            int flags = palette.light ? View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR : 0;
            if (Build.VERSION.SDK_INT >= 26) {
                window.setNavigationBarColor(palette.background);
                if (palette.light) flags |= View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;
            } else {
                // Light navigation icons need API 26; keep the bar dark so its icons stay visible.
                window.setNavigationBarColor(Color.BLACK);
            }
            window.getDecorView().setSystemUiVisibility(flags);
        }
    }

    /** Pads the root by the system bars and the display cutout, whichever is larger per edge. */
    @SuppressWarnings("deprecation")
    private void applyInsets(View root) {
        root.setOnApplyWindowInsetsListener(new View.OnApplyWindowInsetsListener() {
            @Override
            public WindowInsets onApplyWindowInsets(View view, WindowInsets insets) {
                if (Build.VERSION.SDK_INT >= 30) {
                    Api30.padForSystemBars(view, insets);
                    return Api30.consumed();
                }
                int left = insets.getSystemWindowInsetLeft(), top = insets.getSystemWindowInsetTop();
                int right = insets.getSystemWindowInsetRight(), bottom = insets.getSystemWindowInsetBottom();
                if (Build.VERSION.SDK_INT >= 28) {
                    int[] cutout = Api28.cutout(insets);
                    left = Math.max(left, cutout[0]);
                    top = Math.max(top, cutout[1]);
                    right = Math.max(right, cutout[2]);
                    bottom = Math.max(bottom, cutout[3]);
                }
                view.setPadding(left, top, right, bottom);
                return insets.consumeSystemWindowInsets();
            }
        });
    }

    // -------------------------------------------------------------------------------------------
    // Navigation
    // -------------------------------------------------------------------------------------------

    private LinearLayout buildAppBar() {
        LinearLayout bar = views.row();
        bar.setMinimumHeight(views.dp(64));
        bar.setPaddingRelative(views.dp(4), views.dp(4), views.dp(16), views.dp(4));
        ImageView back = iconButton(Icons.BACK, "Navigate up", palette.text);
        back.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (!handleBack()) finish();
            }
        });
        bar.addView(back, new LinearLayout.LayoutParams(views.dp(48), views.dp(48)));
        appBarTitle = views.text(TITLE, 22, palette.text, false);
        appBarTitle.setSingleLine(true);
        appBarTitle.setEllipsize(TextUtils.TruncateAt.END);
        Views.markHeading(appBarTitle);
        LinearLayout.LayoutParams titleParams = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1);
        titleParams.setMarginStart(views.dp(8));
        bar.addView(appBarTitle, titleParams);
        return bar;
    }

    private ImageView iconButton(String icon, String label, int color) {
        ImageView button = new ImageView(this);
        button.setImageDrawable(Icons.of(icon, color, views.dp(24)));
        button.setScaleType(ImageView.ScaleType.CENTER);
        button.setBackground(views.interactive(0, 0, 24, palette.accent));
        button.setContentDescription(label);
        button.setFocusable(true);
        button.setClickable(true);
        asButton(button);
        return button;
    }

    private String top() {
        return stack.get(stack.size() - 1);
    }

    /** Shows {@code screen} on top of the current one; {@code fromKey} is the row that opened it. */
    void push(String screen, String fromKey) {
        if (!isKnownScreen(screen)) return;
        rememberScroll();
        if (fromKey != null) returnFocus.put(top(), fromKey);
        hideKeyboard();
        stack.add(screen);
        render();
    }

    /** Back to the previous screen. False on Home. */
    private boolean pop() {
        if (stack.size() <= 1) return false;
        String closed = stack.remove(stack.size() - 1);
        scrollPositions.remove(closed);
        pickerQuery = null;
        hideKeyboard();
        render();
        String key = returnFocus.remove(top());
        View row = key == null ? null : rowViews.get(key);
        if (row != null) focus(row);
        return true;
    }

    /** Back closes the picker, page or screen, then clears the search; otherwise the system back applies. */
    boolean handleBack() {
        if (pop()) return true;
        if (!query.isEmpty() && searchField != null) {
            searchField.setText("");
            return true;
        }
        return false;
    }

    /** The picker's Done button. */
    void closePicker(boolean restoreFocus) {
        if (top().startsWith(LIST)) pop();
    }

    private void rememberScroll() {
        if (scroll != null && !stack.isEmpty()) scrollPositions.putInt(top(), scroll.getScrollY());
    }

    /** Builds the top screen from scratch. */
    private void render() {
        if (picker != null) {
            picker.dismissKeyboard();
            picker = null;
        }
        pageView = null;
        body.removeAllViews();
        bindings.clear();
        rowViews.clear();
        searchField = null;
        results = null;
        categories = null;
        scroll = null;
        if (dialog != null) {
            dismiss(dialog);
            dialog = null;
        }

        String screen = top();
        if (screen.startsWith(LIST)) {
            Feature feature = Registry.get().feature(screen.substring(LIST.length()));
            appBar.setVisibility(View.GONE);
            picker = new ListPicker(this, views, palette, feature);
            body.addView(picker.panel, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
            picker.start(pickerQuery);
            pickerQuery = null;
            paneTitle(feature.name);
        } else if (screen.startsWith(PAGE)) {
            Feature feature = Registry.get().feature(screen.substring(PAGE.length()));
            View page = buildPage(feature);
            if (page == null) {
                toast("Could not open " + feature.name);
                stack.remove(stack.size() - 1);
                render();
                return;
            }
            appBar.setVisibility(View.GONE);
            pageView = page;
            body.addView(page, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
            paneTitle(feature.name);
        } else {
            appBar.setVisibility(View.VISIBLE);
            scroll = new ScrollView(this);
            scroll.setFillViewport(true);
            scroll.setClipToPadding(false);
            LinearLayout content = views.column();
            int side = sideMarginDp();
            content.setPaddingRelative(views.dp(side), views.dp(4), views.dp(side), views.dp(32));
            scroll.addView(content, new ScrollView.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            body.addView(scroll, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
            String title;
            if (screen.equals(HOME)) {
                title = TITLE;
                buildHome(content);
            } else if (screen.equals(MANAGE)) {
                title = "Settings management";
                buildManage(content);
            } else if (screen.equals(DIAGNOSTICS)) {
                title = "Help and diagnostics";
                buildDiagnostics(content);
            } else if (screen.equals(ABOUT)) {
                title = "About";
                buildAbout(content);
            } else {
                SettingsLayout.Page page = layout.page(screen.substring(GROUP.length()));
                title = page.group.title;
                buildGroup(content, page);
            }
            appBarTitle.setText(title);
            paneTitle(title);
            refresh();
            final int y = scrollPositions.getInt(screen, 0);
            final String jump = pendingJump;
            pendingJump = null;
            final ScrollView shown = scroll;
            shown.post(new Runnable() {
                @Override
                public void run() {
                    View target = jump == null ? null : rowViews.get(jump);
                    if (target != null) {
                        shown.scrollTo(0, Math.max(0, offsetIn(target, shown) - views.dp(96)));
                        highlight(target);
                        focus(target);
                    } else {
                        shown.scrollTo(0, y);
                    }
                }
            });
        }
        updateBackCallback();
    }

    /** Readable line length: on wide screens (landscape, tablets) the column stays at most this wide. */
    private static final int MAX_CONTENT_DP = 680;

    /** 16 dp, or wider on a wide screen so the content column stays {@link #MAX_CONTENT_DP} wide and centred. */
    private int sideMarginDp() {
        int width = getResources().getConfiguration().screenWidthDp;
        return width > MAX_CONTENT_DP + 32 ? (width - MAX_CONTENT_DP) / 2 : 16;
    }

    private void paneTitle(String title) {
        if (Build.VERSION.SDK_INT >= 28) root.setAccessibilityPaneTitle(title);
    }

    /** Top of {@code view} in the scroll view's content. */
    private static int offsetIn(View view, View ancestor) {
        int y = 0;
        View current = view;
        while (current != null && current != ancestor) {
            y += current.getTop();
            ViewParent parent = current.getParent();
            current = parent instanceof View ? (View) parent : null;
        }
        return y;
    }

    /** A short accent wash over a row that a search result opened. */
    private void highlight(final View row) {
        final GradientDrawable wash = views.shape(palette.accent, 0, 0);
        wash.setAlpha(72);
        row.setForeground(wash);
        if (!android.animation.ValueAnimator.areAnimatorsEnabled()) {
            // Animations are off (accessibility or developer setting): an animator would end at once, so keep
            // the wash still for a moment instead.
            row.postDelayed(new Runnable() {
                @Override
                public void run() {
                    row.setForeground(null);
                }
            }, 1500);
            return;
        }
        ObjectAnimator fade = ObjectAnimator.ofInt(wash, "alpha", 72, 0);
        fade.setStartDelay(1200);
        fade.setDuration(1000);
        fade.addListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(Animator animation) {
                row.setForeground(null);
            }
        });
        fade.start();
    }

    /** Moves input focus (and accessibility focus when a screen reader runs) to {@code row}. */
    private void focus(View row) {
        row.requestFocus();
        try {
            AccessibilityManager manager = (AccessibilityManager) getSystemService(Context.ACCESSIBILITY_SERVICE);
            if (manager != null && manager.isEnabled()) {
                row.performAccessibilityAction(AccessibilityNodeInfo.ACTION_ACCESSIBILITY_FOCUS, null);
            }
        } catch (Throwable ignored) {
            // Focus is a convenience.
        }
    }

    private void hideKeyboard() {
        try {
            InputMethodManager input = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
            View focused = getCurrentFocus();
            if (input != null && focused != null) input.hideSoftInputFromWindow(focused.getWindowToken(), 0);
        } catch (Throwable ignored) {
            // Cosmetic only.
        }
    }

    /** Re-reads every visible state (rows, notices). Cheap: a few map reads per row. */
    void refresh() {
        for (Runnable binding : bindings) binding.run();
    }

    // -------------------------------------------------------------------------------------------
    // Home
    // -------------------------------------------------------------------------------------------

    private void buildHome(LinearLayout content) {
        Registry registry = Registry.get();
        buildNotices(content);
        if (!registry.decoded.supported) {
            views.add(content, notice("Feature list unreadable",
                    "This app was patched with a feature list this version cannot read. Every feature uses stock behaviour. Patch the app again.",
                    palette.error, palette.errorSurface, null, null), 12);
        } else if (registry.features().isEmpty()) {
            views.add(content, notice("No settings", "No switchable feature was patched into this app.",
                    palette.text, palette.surface, null, null), 12);
        }

        boolean flat = layout.isFlat();
        if (!flat) {
            views.add(content, searchBox(), 8);
            results = views.column();
            views.add(content, results, 0);
        }
        categories = views.column();
        views.add(content, categories, 0);
        if (flat) {
            List<SettingsLayout.Section> runtime = new ArrayList<>();
            List<Item> fixed = new ArrayList<>();
            for (SettingsLayout.Page page : layout.pages) {
                for (SettingsLayout.Section section : page.sections) {
                    if (section.title.equals(SettingsLayout.FIXED_SECTION)) fixed.addAll(section.items);
                    else runtime.add(section);
                }
            }
            for (SettingsLayout.Section section : runtime) buildSectionBody(categories, section.title, section.items, 12);
            if (!fixed.isEmpty()) buildFixedSection(categories, fixed);
        } else {
            LinearLayout card = card();
            for (SettingsLayout.Page page : layout.pages) {
                final String key = page.group.key;
                navRow(card, page.group.title, summaryOf(page), page.group.icon, new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        push(GROUP + key, GROUP + key);
                    }
                }, GROUP + key);
            }
            if (card.getChildCount() > 0) views.add(categories, card, 12);
        }

        LinearLayout general = card();
        pauseRow(general);
        themeRow(general);
        navRow(general, "Settings management", "Back up, restore, profiles and reset", Icons.SLIDERS, pushing(MANAGE), MANAGE);
        navRow(general, "Help and diagnostics", "If something stops working", Icons.HELP, pushing(DIAGNOSTICS), DIAGNOSTICS);
        navRow(general, "About", null, Icons.INFO, pushing(ABOUT), ABOUT);
        views.add(categories, general, flat ? 24 : 16);

        if (!flat && !query.isEmpty()) {
            searchField.setText(query);
            searchField.setSelection(query.length());
        }
        updateResults();
    }

    private View.OnClickListener pushing(final String screen) {
        return new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                push(screen, screen);
            }
        };
    }

    /** "Match page, Leagues" or the first row titles when the page has one section named like its group. */
    private static String summaryOf(SettingsLayout.Page page) {
        List<String> parts = new ArrayList<>();
        for (SettingsLayout.Section section : page.sections) {
            if (section.title.equals(SettingsLayout.FIXED_SECTION) || section.title.equalsIgnoreCase(page.group.title)) continue;
            parts.add(section.title);
        }
        if (parts.size() < 2) {
            parts.clear();
            for (Item item : page.sections.get(0).items) {
                if (parts.size() == 3) break;
                parts.add(item.title);
            }
        }
        return TextUtils.join(", ", parts);
    }

    /** Safe mode, unavailable settings, a pending restart and the pause, as one stack of notices. */
    private void buildNotices(LinearLayout content) {
        final LinearLayout safe = notice("Safe mode is on",
                "The app crashed three times in a row soon after starting, so every patched feature is off for now. "
                        + "Resume to turn your choices back on, or resume paused and turn features on one at a time.",
                palette.error, palette.errorSurface, "Resume", new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        if (!CrashGuard.resume(false)) toast("Could not save the change");
                        refresh();
                        view.announceForAccessibility("Safe mode off");
                    }
                });
        Button resumePaused = views.button("Resume paused");
        resumePaused.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (!CrashGuard.resume(true)) toast("Could not save the change");
                refresh();
                view.announceForAccessibility("Safe mode off, all features paused");
            }
        });
        ((LinearLayout) safe.getChildAt(safe.getChildCount() - 1)).addView(resumePaused, wrap(8));
        views.add(content, safe, 8);
        final LinearLayout engine = notice("Settings unavailable",
                "Patch settings could not be read, so every feature uses the app's stock behaviour until the app restarts.",
                palette.error, palette.errorSurface, null, null);
        views.add(content, engine, 8);
        final LinearLayout restart = notice("Restart to apply", "", palette.warning, palette.warningSurface,
                "Restart now", new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        restartApp();
                    }
                });
        final TextView restartBody = (TextView) restart.getChildAt(1);
        views.add(content, restart, 8);
        final LinearLayout paused = notice("All patches are paused", "The app behaves like the stock app. Your choices are kept.",
                palette.text, palette.accentContainer, "Resume", new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        if (!HevalSettings.setPaused(false)) toast("Could not save the change");
                        refresh();
                        view.announceForAccessibility("Patches resumed");
                    }
                });
        views.add(content, paused, 8);
        bindings.add(new Runnable() {
            @Override
            public void run() {
                boolean safeMode = HevalSettings.isSafeMode();
                boolean failed = HevalSettings.isEngineFailed();
                int pending = HevalSettings.pendingRestartCount();
                safe.setVisibility(safeMode ? View.VISIBLE : View.GONE);
                engine.setVisibility(failed ? View.VISIBLE : View.GONE);
                restart.setVisibility(pending > 0 && !failed ? View.VISIBLE : View.GONE);
                restartBody.setText(pending == 1 ? "One change applies after the app restarts."
                        : pending + " changes apply after the app restarts.");
                paused.setVisibility(HevalSettings.isPaused() && !safeMode && !failed ? View.VISIBLE : View.GONE);
            }
        });
    }

    /** A notice card: title, text and an optional action button row. */
    private LinearLayout notice(String title, String text, int color, int fill, String action, View.OnClickListener onAction) {
        LinearLayout card = views.column();
        card.setPaddingRelative(views.dp(16), views.dp(14), views.dp(16), views.dp(14));
        card.setBackground(views.shape(fill, 0, 20));
        TextView heading = views.text(title, 16, color, true);
        Views.markHeading(heading);
        card.addView(heading);
        views.add(card, views.text(text, 14, palette.text, false), 4);
        if (action != null) {
            LinearLayout buttons = views.row();
            Button button = views.primaryButton(action);
            button.setOnClickListener(onAction);
            buttons.addView(button, wrap(0));
            views.add(card, buttons, 12);
        }
        return card;
    }

    private View searchBox() {
        LinearLayout box = views.row();
        box.setMinimumHeight(views.dp(56));
        box.setPaddingRelative(views.dp(16), 0, views.dp(4), 0);
        box.setBackground(views.shape(palette.surfaceVariant, 0, 28));
        ImageView icon = new ImageView(this);
        icon.setImageDrawable(Icons.of(Icons.SEARCH, palette.secondary, views.dp(22)));
        icon.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        box.addView(icon, new LinearLayout.LayoutParams(views.dp(22), views.dp(22)));
        final EditText field = new EditText(this);
        field.setSingleLine(true);
        field.setHint("Search settings");
        field.setTextSize(16);
        field.setTextColor(palette.text);
        field.setHintTextColor(palette.secondary);
        field.setBackground(null);
        field.setMinHeight(views.dp(48));
        field.setPaddingRelative(views.dp(12), views.dp(8), views.dp(8), views.dp(8));
        field.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        field.setImeOptions(EditorInfo.IME_ACTION_SEARCH | EditorInfo.IME_FLAG_NO_EXTRACT_UI);
        field.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_START);
        field.setTextDirection(View.TEXT_DIRECTION_FIRST_STRONG);
        box.addView(field, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        final ImageView clear = iconButton(Icons.CLOSE, "Clear search", palette.secondary);
        clear.setVisibility(View.GONE);
        clear.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                field.setText("");
                field.requestFocus();
            }
        });
        box.addView(clear, new LinearLayout.LayoutParams(views.dp(48), views.dp(48)));
        field.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence text, int start, int count, int after) { }

            @Override
            public void onTextChanged(CharSequence text, int start, int before, int count) { }

            @Override
            public void afterTextChanged(Editable text) {
                query = text.toString();
                clear.setVisibility(query.isEmpty() ? View.GONE : View.VISIBLE);
                updateResults();
                updateBackCallback();
            }
        });
        field.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView view, int action, android.view.KeyEvent event) {
                hideKeyboard();
                return true;
            }
        });
        searchField = field;
        return box;
    }

    /** Search results in place of the categories while the field has text. */
    private void updateResults() {
        if (results == null || categories == null) return;
        results.removeAllViews();
        if (query.trim().isEmpty()) {
            results.setVisibility(View.GONE);
            categories.setVisibility(View.VISIBLE);
            return;
        }
        categories.setVisibility(View.GONE);
        results.setVisibility(View.VISIBLE);
        List<SettingsSearch.Hit> hits = SettingsSearch.search(layout, query);
        TextView count = views.text(hits.isEmpty() ? "No setting matches \u201c" + query.trim() + "\u201d."
                : hits.size() == 1 ? "1 setting" : Math.min(hits.size(), MAX_RESULTS) + " settings", 14, palette.secondary, false);
        count.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
        count.setPaddingRelative(views.dp(16), 0, views.dp(16), 0);
        views.add(results, count, 16);
        if (hits.isEmpty()) return;
        LinearLayout card = card();
        int shown = 0;
        for (SettingsSearch.Hit hit : hits) {
            if (shown++ == MAX_RESULTS) break;
            final Item item = hit.item;
            String where = item.group.title.equalsIgnoreCase(item.section) ? item.section
                    : item.group.title + " \u203a " + item.section;
            navRow(card, item.title, where, null, new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    jumpTo(item);
                }
            }, null);
        }
        views.add(results, card, 8);
    }

    /** Opens the row's category and highlights the row. The search text stays for Back. */
    private void jumpTo(Item item) {
        hideKeyboard();
        pendingJump = item.key();
        push(GROUP + item.group.key, null);
    }

    // -------------------------------------------------------------------------------------------
    // Categories and rows
    // -------------------------------------------------------------------------------------------

    private void buildGroup(LinearLayout content, SettingsLayout.Page page) {
        boolean first = true;
        for (SettingsLayout.Section section : page.sections) {
            if (section.title.equals(SettingsLayout.FIXED_SECTION)) {
                buildFixedSection(content, section.items);
            } else {
                // One section, or a first section named like its category, needs no heading.
                boolean heading = !(page.sections.size() == 1 || (first && section.title.equalsIgnoreCase(page.group.title)));
                buildSectionBody(content, heading ? section.title : null, section.items, first ? 8 : 20);
            }
            first = false;
        }
    }

    private void buildSectionBody(LinearLayout parent, String title, List<Item> items, int topDp) {
        if (title != null) {
            views.add(parent, sectionHeading(title), topDp);
            topDp = 8;
        }
        LinearLayout card = card();
        for (Item item : items) addRow(card, item);
        views.add(parent, card, topDp);
    }

    /** Patch-time features: read-only, after the runtime settings, with one line saying why. */
    private void buildFixedSection(LinearLayout parent, List<Item> items) {
        views.add(parent, sectionHeading(SettingsLayout.FIXED_SECTION), 24);
        TextView note = views.text("Fixed when the app was patched. Patch again to change them.", 13, palette.secondary, false);
        note.setPaddingRelative(views.dp(16), 0, views.dp(16), 0);
        views.add(parent, note, 4);
        LinearLayout card = card();
        for (Item item : items) addRow(card, item);
        views.add(parent, card, 8);
    }

    private TextView sectionHeading(String title) {
        TextView heading = views.text(title, 14, palette.accent, true);
        Views.markHeading(heading);
        heading.setPaddingRelative(views.dp(16), 0, views.dp(16), 0);
        return heading;
    }

    /** A rounded group of rows; rows inside are separated by inset dividers. */
    private LinearLayout card() {
        LinearLayout card = views.column();
        card.setBackground(views.shape(palette.surface, 0, 20));
        // Row ripples stay inside the rounded corners.
        card.setClipToOutline(true);
        return card;
    }

    private void addDivider(LinearLayout card) {
        if (card.getChildCount() == 0) return;
        View line = new View(this);
        line.setBackgroundColor(palette.line);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, Math.max(1, views.dp(1) / 2));
        params.setMarginStart(views.dp(16));
        params.setMarginEnd(views.dp(16));
        card.addView(line, params);
    }

    /** A row's parts: title, optional description (cut, with an info button) and a status line shown only when needed. */
    private static final class RowParts {
        final LinearLayout row;
        final TextView title, description, status;

        RowParts(LinearLayout row, TextView title, TextView description, TextView status) {
            this.row = row;
            this.title = title;
            this.description = description;
            this.status = status;
        }

        void status(String text, int color) {
            status.setText(text == null ? "" : text);
            status.setTextColor(color);
            status.setVisibility(text == null || text.isEmpty() ? View.GONE : View.VISIBLE);
        }
    }

    private RowParts baseRow(LinearLayout card, String title, String description, String iconKey, Feature about) {
        addDivider(card);
        LinearLayout row = views.row();
        row.setMinimumHeight(views.dp(56));
        row.setPaddingRelative(views.dp(16), views.dp(12), views.dp(12), views.dp(12));
        row.setBackground(views.interactive(0, 0, 0, palette.accent));
        row.setFocusable(true);
        if (iconKey != null) {
            ImageView icon = new ImageView(this);
            icon.setImageDrawable(Icons.of(iconKey, palette.accent, views.dp(24)));
            icon.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            LinearLayout.LayoutParams iconParams = new LinearLayout.LayoutParams(views.dp(24), views.dp(24));
            iconParams.setMarginEnd(views.dp(16));
            row.addView(icon, iconParams);
        }
        LinearLayout texts = views.column();
        TextView titleView = views.text(title, 16, palette.text, false);
        texts.addView(titleView);
        TextView descriptionView = null;
        if (description != null && !description.isEmpty()) {
            descriptionView = views.description(description, about == null ? 0 : DESCRIPTION_LINES);
            views.add(texts, descriptionView, 2);
        }
        TextView status = views.text("", 13, palette.secondary, true);
        status.setVisibility(View.GONE);
        views.add(texts, status, 4);
        row.addView(texts, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        if (about != null && descriptionView != null) infoButton(row, descriptionView, about);
        card.addView(row);
        return new RowParts(row, titleView, descriptionView, status);
    }

    private void trailing(LinearLayout row, View view, int sizeDp) {
        LinearLayout.LayoutParams params = sizeDp > 0 ? new LinearLayout.LayoutParams(views.dp(sizeDp), views.dp(sizeDp))
                : new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        params.setMarginStart(views.dp(8));
        row.addView(view, params);
    }

    private ImageView glyph(String key) {
        ImageView glyph = new ImageView(this);
        glyph.setImageDrawable(Icons.of(key, palette.secondary, views.dp(20)));
        glyph.setScaleType(ImageView.ScaleType.CENTER);
        glyph.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        return glyph;
    }

    /** A row that opens something: optional icon, title, optional one-line summary, chevron. Spoken as a button. */
    private LinearLayout navRow(LinearLayout card, String title, String summary, String icon, View.OnClickListener action, String key) {
        RowParts parts = baseRow(card, title, summary, icon, null);
        if (parts.description != null) {
            parts.description.setMaxLines(1);
            parts.description.setEllipsize(TextUtils.TruncateAt.END);
        }
        trailing(parts.row, glyph(Icons.CHEVRON), 24);
        parts.row.setClickable(true);
        parts.row.setOnClickListener(action);
        parts.row.setContentDescription(summary == null || summary.isEmpty() ? title : title + ". " + summary);
        asButton(parts.row);
        if (key != null) rowViews.put(key, parts.row);
        return parts.row;
    }

    private static void asButton(View row) {
        row.setAccessibilityDelegate(new View.AccessibilityDelegate() {
            @Override
            public void onInitializeAccessibilityNodeInfo(View host, AccessibilityNodeInfo info) {
                super.onInitializeAccessibilityNodeInfo(host, info);
                info.setClassName(Button.class.getName());
            }
        });
    }

    private void addRow(LinearLayout card, Item item) {
        switch (item.type) {
            case Item.CHOICE:
                choiceRow(card, item);
                break;
            case Item.LIST:
                listRow(card, item);
                break;
            case Item.PAGE:
                pageRow(card, item);
                break;
            case Item.FIXED:
                fixedRow(card, item);
                break;
            default:
                switchRow(card, item);
                break;
        }
    }

    /** Pause, safe mode or unavailable settings keep every runtime row from applying (the notice says why). */
    private static boolean inactive() {
        return HevalSettings.isPaused() || HevalSettings.isSafeMode() || HevalSettings.isEngineFailed();
    }

    private void switchRow(LinearLayout card, Item item) {
        final Feature feature = item.feature;
        final RowParts parts = baseRow(card, feature.name, feature.description, null, feature);
        final Switch toggle = views.toggle(false);
        trailing(parts.row, toggle, 0);
        rowViews.put(item.key(), parts.row);
        parts.row.setClickable(true);
        parts.row.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (HevalSettings.missingDependency(feature) != null) return;
                boolean enabled = !HevalSettings.isChosen(feature.id);
                if (!HevalSettings.setEnabled(feature.id, enabled)) toast("Could not save the change");
                refresh();
                view.announceForAccessibility(feature.name + (enabled ? " on" : " off")
                        + (feature.restartRequired ? ". Applies after a restart." : ""));
            }
        });
        parts.row.setAccessibilityDelegate(new View.AccessibilityDelegate() {
            @Override
            public void onInitializeAccessibilityNodeInfo(View host, AccessibilityNodeInfo info) {
                super.onInitializeAccessibilityNodeInfo(host, info);
                // Spoken as a switch, with the row as the single focus stop.
                info.setClassName(Switch.class.getName());
                info.setCheckable(true);
                info.setChecked(HevalSettings.isChosen(feature.id));
            }
        });
        bindings.add(new Runnable() {
            @Override
            public void run() {
                HevalSettings.State state = HevalSettings.stateOf(feature);
                boolean chosen = HevalSettings.isChosen(feature.id);
                toggle.setChecked(chosen);
                toggle.setEnabled(state != HevalSettings.State.UNSUPPORTED);
                String text = statusText(feature, state, chosen);
                parts.status(text, statusColor(state));
                parts.row.setAlpha(inactive() || state == HevalSettings.State.UNSUPPORTED ? 0.6f : 1f);
                describe(parts.row, what(feature), text);
            }
        });
    }

    /** A row's status line, only when it says something the control does not: null when normal. */
    private static String statusText(Feature feature, HevalSettings.State state, boolean chosen) {
        switch (state) {
            case RESTART_REQUIRED:
                return "Applies after a restart";
            case UNSUPPORTED:
                return "Not available in this app version";
            case FAILED:
                return "Stopped after an error; the app uses its stock behaviour";
            default:
                if (chosen && !inactive() && !feature.dependencies.isEmpty() && state != HevalSettings.State.ENABLED) {
                    return "Needs " + dependencyNames(feature);
                }
                return null;
        }
    }

    private int statusColor(HevalSettings.State state) {
        switch (state) {
            case RESTART_REQUIRED:
                return palette.warning;
            case UNSUPPORTED:
            case FAILED:
                return palette.error;
            default:
                return palette.secondary;
        }
    }

    private static String what(Feature feature) {
        return feature.name + (feature.description.isEmpty() ? "" : ". " + feature.description);
    }

    private void choiceRow(LinearLayout card, final Item item) {
        final RowParts parts = baseRow(card, item.title, "", null, null);
        final TextView value = views.text("", 14, palette.accent, false);
        ((LinearLayout) parts.title.getParent()).addView(value, 1);
        trailing(parts.row, glyph(Icons.CHEVRON), 24);
        rowViews.put(item.key(), parts.row);
        parts.row.setClickable(true);
        parts.row.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                pickChoice(item, parts.row);
            }
        });
        asButton(parts.row);
        bindings.add(new Runnable() {
            @Override
            public void run() {
                int current = currentChoice(item);
                boolean unsupported = allUnsupported(item);
                value.setText(unsupported ? "Not available in this app version" : current < 0 ? "Normal" : item.options.get(current).name);
                value.setTextColor(unsupported ? palette.error : current < 0 ? palette.secondary : palette.accent);
                HevalSettings.State state = current < 0 ? HevalSettings.State.ENABLED : HevalSettings.stateOf(item.options.get(current));
                String text = current < 0 || unsupported ? null : statusText(item.options.get(current), state, true);
                parts.status(text, statusColor(state));
                parts.row.setAlpha(inactive() || unsupported ? 0.6f : 1f);
                describe(parts.row, item.title, value.getText() + (text == null ? "" : ". " + text));
            }
        });
    }

    /** The option whose switch is on, or -1 for "Normal". */
    private static int currentChoice(Item item) {
        for (int i = 0; i < item.options.size(); i++) if (HevalSettings.isChosen(item.options.get(i).id)) return i;
        return -1;
    }

    private static boolean allUnsupported(Item item) {
        for (Feature option : item.options) if (HevalSettings.stateOf(option) != HevalSettings.State.UNSUPPORTED) return false;
        return true;
    }

    /** A single-choice dialog: "Normal", then each option with its description in smaller text. */
    private void pickChoice(final Item item, final View row) {
        if (allUnsupported(item)) return;
        CharSequence[] labels = new CharSequence[item.options.size() + 1];
        labels[0] = "Normal";
        for (int i = 0; i < item.options.size(); i++) {
            Feature option = item.options.get(i);
            SpannableStringBuilder label = new SpannableStringBuilder(option.name);
            if (!option.description.isEmpty()) {
                int start = label.length();
                label.append('\n').append(option.description);
                label.setSpan(new RelativeSizeSpan(0.85f), start, label.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                label.setSpan(new ForegroundColorSpan(palette.secondary), start, label.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            }
            labels[i + 1] = label;
        }
        show(new AlertDialog.Builder(this)
                .setTitle(item.title)
                .setSingleChoiceItems(labels, currentChoice(item) + 1, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        applyChoice(item, which - 1, row);
                        dialog.dismiss();
                    }
                })
                .setNegativeButton("Cancel", null));
    }

    /** Turns option {@code picked} on and every other off in one write; -1 turns all off. */
    private void applyChoice(Item item, int picked, View row) {
        Map<String, Boolean> switches = new LinkedHashMap<>();
        for (int i = 0; i < item.options.size(); i++) {
            Feature option = item.options.get(i);
            boolean wanted = i == picked;
            if (HevalSettings.isChosen(option.id) != wanted) switches.put(option.id, wanted);
        }
        if (!switches.isEmpty() && !HevalSettings.applyChoices(switches, null)) toast("Could not save the change");
        refresh();
        row.announceForAccessibility(item.title + ": " + (picked < 0 ? "Normal" : item.options.get(picked).name)
                + (item.restartRequired() ? ". Applies after a restart." : ""));
    }

    private void listRow(LinearLayout card, final Item item) {
        final Feature feature = item.feature;
        final RowParts parts = baseRow(card, feature.name, feature.description, null, feature);
        trailing(parts.row, glyph(Icons.CHEVRON), 24);
        rowViews.put(item.key(), parts.row);
        parts.row.setClickable(true);
        parts.row.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (HevalSettings.missingDependency(feature) != null) return;
                push(LIST + feature.id, item.key());
            }
        });
        asButton(parts.row);
        bindings.add(new Runnable() {
            @Override
            public void run() {
                HevalSettings.State state = HevalSettings.stateOf(feature);
                int count = HevalSettings.pickedHidden(feature.id).size();
                String text = statusText(feature, state, count > 0);
                String summary = hiddenSummary(count);
                parts.status(text == null ? summary : summary + ". " + text,
                        text != null ? statusColor(state) : count > 0 ? palette.accent : palette.secondary);
                parts.row.setAlpha(inactive() || state == HevalSettings.State.UNSUPPORTED ? 0.6f : 1f);
                describe(parts.row, what(feature), summary + (text == null ? "" : ". " + text));
            }
        });
    }

    private void pageRow(LinearLayout card, final Item item) {
        final Feature feature = item.feature;
        final RowParts parts = baseRow(card, feature.name, feature.description, null, feature);
        trailing(parts.row, glyph(Icons.CHEVRON), 24);
        rowViews.put(item.key(), parts.row);
        if (HevalSettings.missingDependency(feature) != null) {
            parts.status("Not available in this app version", palette.error);
            parts.row.setAlpha(0.6f);
        }
        parts.row.setClickable(true);
        parts.row.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (HevalSettings.missingDependency(feature) != null) return;
                push(PAGE + feature.id, item.key());
            }
        });
        asButton(parts.row);
    }

    /** A patch-time feature: no switch, a check mark, not clickable; spoken with "Applied at patch time". */
    private void fixedRow(LinearLayout card, Item item) {
        Feature feature = item.feature;
        RowParts parts = baseRow(card, feature.name, feature.description, null, feature);
        trailing(parts.row, glyph(Icons.CHECK), 24);
        rowViews.put(item.key(), parts.row);
        describe(parts.row, what(feature), "Applied at patch time");
    }

    /**
     * Adds a row's info button after its text column (issue #274): a 48 dp circled "i" that is shown
     * only while the description is cut ({@link RowInfo#isCut}) and opens {@link #showInfo}. It is its
     * own focus stop and click target, so a tap on the rest of the row does what it always did.
     */
    private void infoButton(LinearLayout row, final TextView description, final Feature feature) {
        final ImageView info = iconButton(Icons.INFO, RowInfo.label(feature.name), palette.secondary);
        info.setImageDrawable(Icons.of(Icons.INFO, palette.secondary, views.dp(20)));
        info.setVisibility(View.GONE);
        info.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                showInfo(feature);
            }
        });
        row.addView(info, new LinearLayout.LayoutParams(views.dp(48), views.dp(48)));
        description.addOnLayoutChangeListener(new View.OnLayoutChangeListener() {
            @Override
            public void onLayoutChange(View view, int left, int top, int right, int bottom,
                    int oldLeft, int oldTop, int oldRight, int oldBottom) {
                android.text.Layout textLayout = description.getLayout();
                if (textLayout == null) return;
                int last = textLayout.getLineCount() - 1;
                boolean cut = last >= 0 && RowInfo.isCut(description.getText(), textLayout.getLineCount(),
                        textLayout.getLineEnd(last), textLayout.getEllipsisCount(last));
                final int wanted = cut ? View.VISIBLE : View.GONE;
                // Not during this layout pass: the change asks for another one.
                if (info.getVisibility() != wanted) info.post(new Runnable() {
                    @Override
                    public void run() {
                        info.setVisibility(wanted);
                    }
                });
            }
        });
    }

    /** A dialog with the feature's name, full description, dependencies and restart note. */
    private void showInfo(Feature feature) {
        String needs = feature.dependencies.isEmpty() ? "" : dependencyNames(feature);
        show(new AlertDialog.Builder(this)
                .setTitle(feature.name)
                .setMessage(RowInfo.text(feature.description, needs, feature.restartRequired, feature.buildTimeOnly))
                .setPositiveButton("Close", null));
    }

    private void pauseRow(LinearLayout card) {
        final RowParts parts = baseRow(card, "Pause all patches", "The app behaves like stock. Your choices are kept.", Icons.PAUSE, null);
        final Switch toggle = views.toggle(false);
        trailing(parts.row, toggle, 0);
        parts.row.setClickable(true);
        parts.row.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                boolean paused = !HevalSettings.isPaused();
                if (!HevalSettings.setPaused(paused)) toast("Could not save the change");
                refresh();
                view.announceForAccessibility(paused ? "All patches paused" : "Patches resumed");
            }
        });
        parts.row.setAccessibilityDelegate(new View.AccessibilityDelegate() {
            @Override
            public void onInitializeAccessibilityNodeInfo(View host, AccessibilityNodeInfo info) {
                super.onInitializeAccessibilityNodeInfo(host, info);
                info.setClassName(Switch.class.getName());
                info.setCheckable(true);
                info.setChecked(HevalSettings.isPaused());
            }
        });
        bindings.add(new Runnable() {
            @Override
            public void run() {
                toggle.setChecked(HevalSettings.isPaused());
            }
        });
    }

    private static final String[] THEMES = {HevalSettings.THEME_SYSTEM, HevalSettings.THEME_LIGHT,
            HevalSettings.THEME_DARK, HevalSettings.THEME_AMOLED};
    private static final String[] THEME_NAMES = {"System default", "Light", "Dark", "AMOLED black"};

    private void themeRow(LinearLayout card) {
        int current = 0;
        for (int i = 0; i < THEMES.length; i++) if (THEMES[i].equals(HevalSettings.theme())) current = i;
        final int selected = current;
        navRow(card, "Theme of this screen", THEME_NAMES[current], Icons.PALETTE, new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                show(new AlertDialog.Builder(HevalControlsActivity.this)
                        .setTitle("Theme of this screen")
                        .setSingleChoiceItems(THEME_NAMES, selected, new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialog, int which) {
                                dialog.dismiss();
                                if (which == selected) return;
                                if (HevalSettings.setTheme(THEMES[which])) recreate();
                                else toast("Could not save the change");
                            }
                        })
                        .setNegativeButton("Cancel", null));
            }
        }, "theme");
    }

    // -------------------------------------------------------------------------------------------
    // App pages
    // -------------------------------------------------------------------------------------------

    /**
     * Builds the page of a page feature. The page class comes from the patch-time registry (never from
     * the intent) and is loaded from the app's own class loader; any failure returns null.
     */
    private View buildPage(Feature feature) {
        if (feature == null || !feature.isPage() || HevalSettings.missingDependency(feature) != null) return null;
        try {
            Class<?> type = Class.forName(feature.page, true, getClassLoader());
            Object made = type.getMethod(PAGE_FACTORY, Activity.class, Runnable.class, Runnable.class)
                    .invoke(null, this, new Runnable() {
                        @Override
                        public void run() {
                            if (top().startsWith(PAGE)) pop();
                        }
                    }, new Runnable() {
                        @Override
                        public void run() {
                            restartApp();
                        }
                    });
            return made instanceof View ? (View) made : null;
        } catch (Throwable failure) {
            return null;
        }
    }

    // -------------------------------------------------------------------------------------------
    // Settings management
    // -------------------------------------------------------------------------------------------

    private void buildManage(LinearLayout content) {
        views.add(content, sectionHeading("Back up and restore"), 8);
        LinearLayout transfer = card();
        actionRow(transfer, "Export to a file", "Saves your choices as a small text file.", Icons.DOWNLOAD, new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                startExport();
            }
        });
        actionRow(transfer, "Import from a file", "Applies a file saved with Export.", Icons.UPLOAD, new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                startImport();
            }
        });
        actionRow(transfer, "Copy to clipboard", "Copies your choices as text.", Icons.COPY, new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                copySettings();
            }
        });
        actionRow(transfer, "Paste from clipboard", "Applies settings you copied.", Icons.PASTE, new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                importFromClipboard();
            }
        });
        actionRow(transfer, "Share", "Sends your choices as text.", Icons.SHARE, new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                shareSettings();
            }
        });
        views.add(content, transfer, 8);

        views.add(content, sectionHeading("Profiles"), 24);
        LinearLayout profileCard = card();
        buildProfiles(profileCard);
        views.add(content, profileCard, 8);

        views.add(content, sectionHeading("Reset"), 24);
        LinearLayout reset = card();
        actionRow(reset, "Reset to defaults", "Every setting back to its default, and the pause off.", Icons.RESTORE, new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                confirmReset();
            }
        });
        views.add(content, reset, 8);
        TextView note = views.text("Exports and profiles hold only your choices on this screen: no account, content or app data.",
                13, palette.secondary, false);
        note.setPaddingRelative(views.dp(16), 0, views.dp(16), 0);
        views.add(content, note, 16);
    }

    /** A tappable row with an icon, title and a short description; spoken as a button. */
    private LinearLayout actionRow(LinearLayout card, String title, String description, String icon, View.OnClickListener action) {
        RowParts parts = baseRow(card, title, description, icon, null);
        parts.row.setClickable(true);
        parts.row.setOnClickListener(action);
        asButton(parts.row);
        return parts.row;
    }

    /** Calm mode, save, then one row per saved profile. */
    private void buildProfiles(LinearLayout card) {
        final Map<String, Boolean> calm = new LinkedHashMap<>();
        for (Feature feature : Registry.get().features()) {
            if (feature.calm && !feature.buildTimeOnly && !feature.isList()) calm.put(feature.id, Boolean.TRUE);
        }
        if (!calm.isEmpty()) {
            actionRow(card, "Calm mode", "Turns on spoiler protection and hides betting and promotions. Your current "
                    + "choices are saved first as " + CalmMode.BACKUP_NAME + ".", Icons.EYE_OFF, new View.OnClickListener() {
                        @Override
                        public void onClick(View view) {
                            applyCalm(calm);
                        }
                    });
        }
        actionRow(card, "Save as a profile", "Keep the current choices under a name, for example Match day.", Icons.PERSON,
                new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        askProfileName();
                    }
                });
        for (final String name : profiles.names()) {
            navRow(card, name, "Apply or delete", Icons.LIST, new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    profileActions(name);
                }
            }, null);
        }
    }

    /** Rebuilds the shown screen in place (after a profile change), keeping its scroll position. */
    private void rebuildScreen() {
        rememberScroll();
        render();
    }

    /** Calm mode is applied only after the current choices are saved as the "Before Calm mode" profile (CalmMode). */
    private void applyCalm(Map<String, Boolean> calm) {
        CalmMode.ProfileStore store = new CalmMode.ProfileStore() {
            @Override
            public String get(String name) {
                return profiles.get(name);
            }

            @Override
            public int count() {
                return profiles.names().size();
            }

            @Override
            public boolean save(String name, String text) {
                return profiles.save(name, text);
            }
        };
        CalmMode.Settings settings = new CalmMode.Settings() {
            @Override
            public boolean isChosen(String featureId) {
                return HevalSettings.isChosen(featureId);
            }

            @Override
            public String export() {
                try {
                    return SettingsTransfer.export(Registry.get());
                } catch (Throwable failure) {
                    return null;
                }
            }

            @Override
            public boolean applyChoices(Map<String, Boolean> switches) {
                return HevalSettings.applyChoices(switches, null);
            }
        };
        switch (CalmMode.activate(calm, store, settings, Profiles.MAX_PROFILES)) {
            case APPLIED:
                rebuildScreen();
                toast("Calm mode is on (" + calm.size() + " settings). Your earlier choices are saved as "
                        + CalmMode.BACKUP_NAME + ".");
                break;
            case ALREADY_CALM:
                toast("Calm mode is already on" + (profiles.get(CalmMode.BACKUP_NAME) != null
                        ? ". Apply the profile " + CalmMode.BACKUP_NAME + " to go back." : "."));
                break;
            case STORE_FULL:
                message("Calm mode is not on", "There are already " + Profiles.MAX_PROFILES + " profiles, so your current"
                        + " choices can't be saved as " + CalmMode.BACKUP_NAME + ". Delete a profile, then try again.");
                break;
            case BACKUP_FAILED:
                message("Calm mode is not on", "Your current choices could not be saved as " + CalmMode.BACKUP_NAME
                        + ", so nothing was changed. Try again.");
                break;
            default:
                rebuildScreen();
                toast("Could not turn Calm mode on. Your choices are saved as " + CalmMode.BACKUP_NAME + ".");
                break;
        }
    }

    private void askProfileName() {
        final EditText input = new EditText(this);
        input.setSingleLine(true);
        input.setHint("Profile name");
        input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
        FrameLayout holder = new FrameLayout(this);
        holder.setPaddingRelative(views.dp(20), views.dp(8), views.dp(20), 0);
        holder.addView(input);
        show(new AlertDialog.Builder(this)
                .setTitle("Save profile")
                .setView(holder)
                .setPositiveButton("Save", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        String name = Profiles.cleanName(input.getText().toString());
                        if (name == null) {
                            toast("Use a name of 1 to " + Profiles.MAX_NAME + " characters");
                        } else if (profiles.save(name, SettingsTransfer.export(Registry.get()))) {
                            rebuildScreen();
                            toast("Saved " + name);
                        } else {
                            toast("Could not save the profile (at most " + Profiles.MAX_PROFILES + ")");
                        }
                    }
                })
                .setNegativeButton("Cancel", null));
    }

    private void profileActions(final String name) {
        show(new AlertDialog.Builder(this)
                .setTitle(name)
                .setItems(new String[] {"Apply", "Delete"}, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        if (which == 0) {
                            SettingsTransfer.Parsed parsed = SettingsTransfer.parse(profiles.get(name), Registry.get());
                            if (!parsed.valid) {
                                toast("That profile can't be read");
                            } else if (!SettingsTransfer.apply(parsed)) {
                                toast("Could not apply " + name);
                            } else {
                                refresh();
                                toast("Applied " + name + (parsed.skipped > 0 ? " (" + parsed.skipped + " not in this app)" : ""));
                            }
                        } else if (profiles.delete(name)) {
                            rebuildScreen();
                            toast("Deleted " + name);
                        } else {
                            toast("Could not delete the profile");
                        }
                    }
                })
                .setNegativeButton("Cancel", null));
    }

    private void confirmReset() {
        show(new AlertDialog.Builder(this)
                .setTitle("Reset to defaults?")
                .setMessage("Every setting goes back to its default and the pause turns off. Saved profiles are kept.")
                .setPositiveButton("Reset", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        boolean saved = HevalSettings.resetAll();
                        refresh();
                        toast(saved ? "Every setting is back to its default" : "Could not save the change");
                    }
                })
                .setNegativeButton("Cancel", null));
    }

    // ---- File export and import (Storage Access Framework; no storage permission) ----

    private void startExport() {
        Intent create = new Intent(Intent.ACTION_CREATE_DOCUMENT);
        create.addCategory(Intent.CATEGORY_OPENABLE);
        create.setType("text/plain");
        create.putExtra(Intent.EXTRA_TITLE, fileName());
        try {
            startActivityForResult(create, REQUEST_EXPORT);
        } catch (ActivityNotFoundException | SecurityException missing) {
            toast("No app on this device can save files. Use Copy to clipboard instead.");
        }
    }

    private void startImport() {
        Intent open = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        open.addCategory(Intent.CATEGORY_OPENABLE);
        open.setType("*/*");
        open.putExtra(Intent.EXTRA_MIME_TYPES, new String[] {"text/*", "application/octet-stream"});
        try {
            startActivityForResult(open, REQUEST_IMPORT);
        } catch (ActivityNotFoundException | SecurityException missing) {
            toast("No app on this device can open files. Use Paste from clipboard instead.");
        }
    }

    /** "<app label> patch settings <yyyy-mm-dd>.txt", without characters file pickers reject. */
    private String fileName() {
        String label;
        try {
            label = String.valueOf(getPackageManager().getApplicationLabel(getApplicationInfo()));
        } catch (Throwable unavailable) {
            label = "App";
        }
        label = label.replaceAll("[\\\\/:*?\"<>|\\p{Cntrl}]", "").trim();
        if (label.isEmpty() || label.length() > 40) label = "App";
        java.text.SimpleDateFormat day = new java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.ROOT);
        return label + " patch settings " + day.format(new java.util.Date()) + ".txt";
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode != RESULT_OK || data == null || data.getData() == null) return;
        if (requestCode == REQUEST_EXPORT) writeFile(data.getData());
        else if (requestCode == REQUEST_IMPORT) readFile(data.getData());
    }

    /** Writes off the main thread: a cloud provider may block on the network. */
    private void writeFile(final Uri uri) {
        final String text = SettingsTransfer.exportFile(Registry.get(), getPackageName(), Diagnostics.runningVersion(this),
                Registry.bundleVersion(), System.currentTimeMillis());
        final Context app = getApplicationContext();
        new Thread(new Runnable() {
            @Override
            public void run() {
                boolean saved = false;
                try (OutputStream out = app.getContentResolver().openOutputStream(uri, "wt")) {
                    if (out != null) {
                        out.write(text.getBytes(StandardCharsets.UTF_8));
                        saved = true;
                    }
                } catch (Throwable failure) {
                    saved = false;
                }
                final boolean done = saved;
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        if (isFinishing() || isDestroyed()) return;
                        toast(done ? "Settings exported" : "Could not save the file");
                    }
                });
            }
        }, "heval-export").start();
    }

    private void readFile(final Uri uri) {
        final Context app = getApplicationContext();
        new Thread(new Runnable() {
            @Override
            public void run() {
                String text = null;
                boolean tooLarge = false;
                try (InputStream in = app.getContentResolver().openInputStream(uri)) {
                    if (in != null) {
                        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
                        byte[] buffer = new byte[8192];
                        int read;
                        // UTF-8 is at most 4 bytes a char: anything longer is over the limit for sure.
                        int limit = SettingsTransfer.MAX_CHARS * 4;
                        while ((read = in.read(buffer)) != -1) {
                            bytes.write(buffer, 0, read);
                            if (bytes.size() > limit) {
                                tooLarge = true;
                                break;
                            }
                        }
                        if (!tooLarge) text = new String(bytes.toByteArray(), StandardCharsets.UTF_8);
                    }
                } catch (Throwable failure) {
                    text = null;
                }
                final String loaded = text;
                final boolean large = tooLarge;
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        if (isFinishing() || isDestroyed()) return;
                        if (large) message("Can't import", "The file is too large to be Patch settings.");
                        else if (loaded == null) message("Can't import", "The file could not be read.");
                        else confirmImport(loaded, "file");
                    }
                });
            }
        }, "heval-import").start();
    }

    private void importFromClipboard() {
        String text = null;
        try {
            ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
            ClipData clip = clipboard.getPrimaryClip();
            if (clip != null && clip.getItemCount() > 0) {
                CharSequence copied = clip.getItemAt(0).coerceToText(this);
                if (copied != null) text = copied.toString();
            }
        } catch (Throwable failure) {
            // Treated as an empty clipboard.
        }
        confirmImport(text, "clipboard");
    }

    /**
     * Validates first; only a valid text is offered, with what will change and what is ignored. Applying
     * is one write, so a failure leaves every current setting as it was.
     */
    private void confirmImport(String text, String source) {
        final SettingsTransfer.Parsed parsed = SettingsTransfer.parse(text, Registry.get());
        if (!parsed.valid) {
            message("Can't import", invalidReason(parsed.reason, source));
            return;
        }
        final int named = parsed.named();
        if (named == 0) {
            message("Nothing to import", "None of these settings belong to this app.");
            return;
        }
        StringBuilder summary = new StringBuilder("Apply ").append(named)
                .append(named == 1 ? " setting?" : " settings?").append(" Settings in the file replace your current ones; settings it doesn't name stay as they are.");
        int emptied = 0;
        for (Map.Entry<String, Set<String>> list : parsed.lists.entrySet()) {
            if (list.getValue().isEmpty() && !HevalSettings.effectiveHidden(list.getKey()).isEmpty()) emptied++;
        }
        if (emptied > 0) {
            summary.append(emptied == 1 ? " One list you filled is emptied, as in the file." : " " + emptied
                    + " lists you filled are emptied, as in the file.");
        }
        if (parsed.fromOtherApp(getPackageName())) {
            summary.append("\n\nThese settings come from another app. Only the ones this app has are used.");
        }
        int unknown = parsed.skipped - parsed.unreadable;
        if (unknown > 0) {
            summary.append("\n\n").append(unknown).append(unknown == 1 ? " setting is" : " settings are")
                    .append(" skipped because this app doesn't have ").append(unknown == 1 ? "it" : "them");
            if (!parsed.ignored.isEmpty()) summary.append(": ").append(ignoredNames(parsed.ignored));
            summary.append('.');
        }
        if (parsed.unreadable > 0) {
            summary.append("\n\n").append(parsed.unreadable).append(parsed.unreadable == 1 ? " line" : " lines")
                    .append(" could not be read and ").append(parsed.unreadable == 1 ? "is" : "are").append(" skipped.");
        }
        show(new AlertDialog.Builder(this)
                .setTitle("Import settings")
                .setMessage(summary)
                .setPositiveButton("Apply", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        if (SettingsTransfer.apply(parsed)) {
                            refresh();
                            toast("Settings imported");
                        } else {
                            message("Can't import", "The settings could not be saved. Nothing was changed.");
                        }
                    }
                })
                .setNegativeButton("Cancel", null));
    }

    private static String invalidReason(String reason, String source) {
        switch (reason) {
            case "empty":
                return "The " + source + " is empty.";
            case "too large":
                return "This is too large to be Patch settings.";
            case "newer format":
                return "These settings come from a newer patch bundle. Update the patches, then try again.";
            default:
                return "The " + source + " has no Patch settings. Use a file or text made with Export or Copy.";
        }
    }

    /** Names of ignored entries: the feature's name when this app knows it (patch-time), else its id. */
    private static String ignoredNames(List<String> ids) {
        List<String> names = new ArrayList<>();
        for (String id : ids) {
            Feature known = Registry.get().feature(id);
            names.add(known == null ? id : known.name);
        }
        return TextUtils.join(", ", names);
    }

    private void copySettings() {
        try {
            ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
            clipboard.setPrimaryClip(ClipData.newPlainText("Patch settings", SettingsTransfer.export(Registry.get())));
            // Android 13+ confirms the copy itself.
            if (Build.VERSION.SDK_INT < 33) toast("Settings copied");
        } catch (Throwable failure) {
            toast("Could not copy the settings");
        }
    }

    private void shareSettings() {
        try {
            Intent send = new Intent(Intent.ACTION_SEND);
            send.setType("text/plain");
            send.putExtra(Intent.EXTRA_TEXT, SettingsTransfer.export(Registry.get()));
            startActivity(Intent.createChooser(send, "Share settings"));
        } catch (Throwable failure) {
            toast("Could not share the settings");
        }
    }

    // -------------------------------------------------------------------------------------------
    // Help and diagnostics, About
    // -------------------------------------------------------------------------------------------

    private void buildDiagnostics(LinearLayout content) {
        views.add(content, sectionHeading("If something stops working"), 8);
        LinearLayout help = card();
        paragraph(help, "Turn the setting off, or pause all patches on the main screen, to see whether a patch causes it.");
        paragraph(help, "After three crashes in a row soon after starting, safe mode turns every patched feature off by itself.");
        paragraph(help, "When you report a problem, add the diagnostics below. They hold versions, the device model and "
                + "setting states, never account data or app content.");
        views.add(content, help, 8);

        views.add(content, sectionHeading("Status"), 24);
        LinearLayout status = card();
        Registry registry = Registry.get();
        infoLine(status, "App version", Diagnostics.runningVersion(this));
        infoLine(status, "Patched for", Diagnostics.orUnknown(Registry.patchedAppVersion()));
        infoLine(status, "Patch bundle", Diagnostics.orUnknown(Registry.bundleVersion()));
        infoLine(status, "Android", Build.VERSION.RELEASE + " (API " + Build.VERSION.SDK_INT + ")");
        infoLine(status, "Settings", HevalSettings.isEngineFailed() ? "Unavailable" : HevalSettings.isSafeMode() ? "Safe mode"
                : HevalSettings.isPaused() ? "Paused" : "Working");
        String crash = CrashGuard.lastCrash();
        infoLine(status, "Last crash", crash == null ? "None in the last 3 days" : crash);
        views.add(content, status, 8);

        // Hook tracking: a gate the patched code consulted this process (HevalSettings.useOf). "Ran" is
        // the gate answering on, not proof that every line after it ran.
        int ran = 0, off = 0, waiting = 0;
        List<String> notReached = new ArrayList<>();
        for (Feature feature : registry.features()) {
            if (feature.buildTimeOnly || feature.isPage()) continue;
            String use = HevalSettings.useOf(feature.id);
            if ("used".equals(use)) {
                ran++;
            } else if ("reached_off".equals(use)) {
                off++;
            } else {
                waiting++;
                if (HevalSettings.stateOf(feature) == HevalSettings.State.ENABLED) notReached.add(feature.name);
            }
        }
        views.add(content, sectionHeading("Patched code since the app started"), 24);
        LinearLayout use = card();
        infoLine(use, "Reached, setting on", String.valueOf(ran));
        infoLine(use, "Reached, setting off", String.valueOf(off));
        infoLine(use, "Not reached yet", String.valueOf(waiting));
        if (!notReached.isEmpty()) {
            List<String> names = new ArrayList<>(notReached.subList(0, Math.min(8, notReached.size())));
            if (notReached.size() > 8) names.add("and " + (notReached.size() - 8) + " more");
            paragraph(use, "On, not reached yet: " + TextUtils.join(", ", names)
                    + ". This is normal until you open the screen they change.");
        }
        views.add(content, use, 8);

        LinearLayout actions = card();
        actionRow(actions, "Copy diagnostics", "For a bug report.", Icons.COPY, new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                copyDiagnostics();
            }
        });
        actionRow(actions, "Restart app", "Applies changes that need a restart.", Icons.REFRESH, new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                restartApp();
            }
        });
        views.add(content, actions, 16);
    }

    private void buildAbout(LinearLayout content) {
        LinearLayout about = card();
        paragraph(about, "Patch settings turns patched features on or off without patching the app again.");
        paragraph(about, "Changes made when the app was patched, such as removed code or resources, stay until you patch "
                + "again. They are listed read-only in their category.");
        views.add(content, about, 8);
        LinearLayout info = card();
        infoLine(info, "Patch bundle", Diagnostics.orUnknown(Registry.bundleVersion()));
        infoLine(info, "Patched for", Diagnostics.orUnknown(Registry.patchedAppVersion()));
        infoLine(info, "Settings", featureCounts(Registry.get()));
        views.add(content, info, 16);
        TextView credit = views.text("Settings framework based on SysAdminDoc/HushMessenger (GPL-3.0).", 13, palette.secondary, false);
        credit.setPaddingRelative(views.dp(16), 0, views.dp(16), 0);
        views.add(content, credit, 16);
    }

    private void paragraph(LinearLayout card, String text) {
        addDivider(card);
        TextView view = views.text(text, 14, palette.text, false);
        view.setPaddingRelative(views.dp(16), views.dp(12), views.dp(16), views.dp(12));
        card.addView(view);
    }

    /** A label and a value on one line, or stacked when the value is long. */
    private void infoLine(LinearLayout card, String label, String value) {
        addDivider(card);
        boolean stacked = value.length() > 28;
        LinearLayout line = stacked ? views.column() : views.row();
        line.setMinimumHeight(views.dp(48));
        line.setPaddingRelative(views.dp(16), views.dp(12), views.dp(16), views.dp(12));
        line.setFocusable(true);
        line.setContentDescription(label + ": " + value);
        TextView name = views.text(label, 14, palette.secondary, false);
        TextView text = views.text(value, 14, palette.text, false);
        if (stacked) {
            line.addView(name);
            views.add(line, text, 4);
        } else {
            line.addView(name, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
            text.setGravity(Gravity.END);
            text.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_END);
            line.addView(text, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        }
        card.addView(line);
    }

    private static String featureCounts(Registry registry) {
        int runtime = 0, buildTime = 0;
        for (Feature feature : registry.features()) {
            if (feature.buildTimeOnly) buildTime++;
            else if (!feature.isPage()) runtime++;
        }
        return runtime + " switchable, " + buildTime + " patch-time";
    }

    private void copyDiagnostics() {
        try {
            ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
            ClipData clip = ClipData.newPlainText("Patch settings diagnostics", Diagnostics.report(this));
            if (Build.VERSION.SDK_INT >= 24) {
                // Keeps the text out of clipboard previews (honoured from Android 13).
                PersistableBundle extras = new PersistableBundle();
                extras.putBoolean(Build.VERSION.SDK_INT >= 33 ? ClipDescription.EXTRA_IS_SENSITIVE
                        : "android.content.extra.IS_SENSITIVE", true);
                clip.getDescription().setExtras(extras);
            }
            clipboard.setPrimaryClip(clip);
            if (Build.VERSION.SDK_INT < 33) toast("Diagnostics copied");
        } catch (Throwable failure) {
            toast("Could not copy diagnostics");
        }
    }

    // -------------------------------------------------------------------------------------------
    // Helpers
    // -------------------------------------------------------------------------------------------

    /** Relaunches the app's launcher activity in a fresh process. Settings are already committed. */
    private void restartApp() {
        try {
            Intent launch = getPackageManager().getLaunchIntentForPackage(getPackageName());
            if (launch == null || launch.getComponent() == null) {
                toast("Close the app and open it again to restart it");
                return;
            }
            startActivity(Intent.makeRestartActivityTask(launch.getComponent()));
            finishAffinity();
            Runtime.getRuntime().exit(0);
        } catch (Throwable failure) {
            toast("Close the app and open it again to restart it");
        }
    }

    private static String dependencyNames(Feature feature) {
        StringBuilder names = new StringBuilder();
        Registry registry = Registry.get();
        for (String id : feature.dependencies) {
            Feature dependency = registry.feature(id);
            if (names.length() > 0) names.append(", ");
            names.append(dependency == null ? id : dependency.name);
        }
        return names.length() == 0 ? "another feature" : names.toString();
    }

    /** One spoken description per row: what it is, then its state when there is one beyond the control's own. */
    private static void describe(View row, String what, String state) {
        if (Build.VERSION.SDK_INT >= 30) {
            row.setContentDescription(what);
            Api30.stateDescription(row, state);
        } else {
            row.setContentDescription(state == null ? what : what + ". " + state);
        }
    }

    /** "None hidden", "1 hidden", "12 hidden". */
    static String hiddenSummary(int count) {
        return count == 0 ? "None hidden" : count + " hidden";
    }

    private LinearLayout.LayoutParams wrap(int startMarginDp) {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        params.setMarginStart(views.dp(startMarginDp));
        return params;
    }

    private void show(AlertDialog.Builder builder) {
        if (isFinishing()) return;
        if (dialog != null) dismiss(dialog);
        AlertDialog shown;
        try {
            shown = builder.show();
        } catch (Throwable failure) {
            dialog = null;
            return;
        }
        dialog = shown;
        styleDialog(shown);
    }

    /**
     * Gives a platform dialog this screen's colours: a rounded surface (the platform's 16 dp window inset
     * kept), accent buttons and the palette's text colours. Cosmetic: any failure keeps the stock look.
     */
    private void styleDialog(AlertDialog shown) {
        try {
            if (shown.getWindow() != null) {
                int inset = views.dp(16);
                shown.getWindow().setBackgroundDrawable(new android.graphics.drawable.InsetDrawable(
                        views.shape(palette.surface, 0, 28), inset, inset, inset, inset));
            }
            int[] buttons = { AlertDialog.BUTTON_POSITIVE, AlertDialog.BUTTON_NEGATIVE, AlertDialog.BUTTON_NEUTRAL };
            for (int which : buttons) {
                android.widget.Button button = shown.getButton(which);
                if (button != null) button.setTextColor(palette.accent);
            }
            TextView text = shown.findViewById(android.R.id.message);
            if (text != null) text.setTextColor(palette.muted);
            int titleId = getResources().getIdentifier("alertTitle", "id", "android");
            TextView title = titleId == 0 ? null : (TextView) shown.findViewById(titleId);
            if (title != null) title.setTextColor(palette.text);
        } catch (Throwable ignored) {
            // The stock dialog look stays.
        }
    }

    private void message(String title, String text) {
        show(new AlertDialog.Builder(this).setTitle(title).setMessage(text).setPositiveButton("OK", null));
    }

    private static void dismiss(android.app.Dialog open) {
        try {
            open.dismiss();
        } catch (Throwable ignored) {
            // The window is already gone.
        }
    }

    private void updateBackCallback() {
        if (Build.VERSION.SDK_INT < 33) return;
        boolean wanted = stack.size() > 1 || !query.isEmpty();
        if (wanted && backCallback == null) backCallback = Api33.register(this);
        else if (!wanted && backCallback != null) {
            Api33.unregister(this, backCallback);
            backCallback = null;
        }
    }

    /**
     * Below API 33, or when the host has not opted in to OnBackInvokedCallback. With predictive
     * back (targetSdk 36+ on Android 16) this is not called; the callback registered in
     * {@link #updateBackCallback()} handles back instead, so lint's migration advice
     * (androidx OnBackPressedDispatcher, unavailable here) does not apply.
     */
    @Override
    @SuppressWarnings("deprecation")
    @android.annotation.SuppressLint("GestureBackNavigation")
    public void onBackPressed() {
        if (handleBack()) return;
        super.onBackPressed();
    }

    @Override
    protected void onDestroy() {
        if (Build.VERSION.SDK_INT >= 33 && backCallback != null) {
            Api33.unregister(this, backCallback);
            backCallback = null;
        }
        // A dialog still showing would leak its window when rotation recreates the screen.
        if (dialog != null) {
            dismiss(dialog);
            dialog = null;
        }
        super.onDestroy();
    }

    void toast(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }

    // -------------------------------------------------------------------------------------------
    // API-level helpers, kept in their own classes so older devices never verify newer types.
    // -------------------------------------------------------------------------------------------

    @TargetApi(28)
    private static final class Api28 {
        static int[] cutout(WindowInsets insets) {
            android.view.DisplayCutout cutout = insets.getDisplayCutout();
            if (cutout == null) return new int[4];
            return new int[] {cutout.getSafeInsetLeft(), cutout.getSafeInsetTop(),
                    cutout.getSafeInsetRight(), cutout.getSafeInsetBottom()};
        }
    }

    @TargetApi(30)
    private static final class Api30 {
        static void padForSystemBars(View view, WindowInsets insets) {
            // The keyboard (search fields) counts as a bottom bar.
            android.graphics.Insets bars = insets.getInsets(WindowInsets.Type.systemBars()
                    | WindowInsets.Type.displayCutout() | WindowInsets.Type.ime());
            view.setPadding(bars.left, bars.top, bars.right, bars.bottom);
        }

        static WindowInsets consumed() {
            return WindowInsets.CONSUMED;
        }

        static void lightBars(Window window, boolean light) {
            WindowInsetsController controller = window.getInsetsController();
            if (controller == null) return;
            int mask = WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS | WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS;
            controller.setSystemBarsAppearance(light ? mask : 0, mask);
        }

        static void stateDescription(View view, String state) {
            view.setStateDescription(state);
        }
    }

    @TargetApi(33)
    private static final class Api33 {
        static Object register(final HevalControlsActivity activity) {
            OnBackInvokedCallback callback = new OnBackInvokedCallback() {
                @Override
                public void onBackInvoked() {
                    activity.handleBack();
                }
            };
            activity.getOnBackInvokedDispatcher().registerOnBackInvokedCallback(OnBackInvokedDispatcher.PRIORITY_DEFAULT, callback);
            return callback;
        }

        static void unregister(HevalControlsActivity activity, Object callback) {
            activity.getOnBackInvokedDispatcher().unregisterOnBackInvokedCallback((OnBackInvokedCallback) callback);
        }
    }
}
