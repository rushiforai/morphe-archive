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
import android.text.InputType;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.TextUtils;
import android.text.format.DateUtils;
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
import app.template.extension.hevalcontrols.NameRules;
import app.template.extension.hevalcontrols.QuietHours;
import app.template.extension.hevalcontrols.Registry;
import app.template.extension.hevalcontrols.Requirements;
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
 *   <li>Recently changed ({@link History}), Profiles and backup (Calm mode, profiles, file and clipboard
 *       transfer, earlier settings, reset), Help and diagnostics, About.</li>
 * </ul>
 * The stack, the search text and each screen's scroll position survive a configuration change.
 */
@SuppressWarnings("unused")
public final class HevalControlsActivity extends Activity {
    static final String TITLE = "Patch settings";
    /** Row descriptions are cut after this many lines; the info button and spoken text have the full text. */
    static final int DESCRIPTION_LINES = 2;
    /**
     * The static factory a page class provides: {@code View create(Activity, Runnable close, Runnable restart)},
     * or the same with a last {@code int[]} that takes this screen's colours ({@link #pageColors}).
     */
    static final String PAGE_FACTORY = "create";

    static final String HOME = "home", RECENT = "recent", MANAGE = "manage", DIAGNOSTICS = "diagnostics", ABOUT = "about";
    /** Row key prefix of the heading above search results, which opens their category. */
    private static final String RESULT = "result:";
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
    private History history;
    /** The choices when the screen last looked, and as settings text, to notice and keep what changes. */
    private Map<String, Object> known;
    private String knownText;

    private LinearLayout root;
    private LinearLayout appBar, restartBar, undoBar;
    private TextView restartText, undoText;
    /** The choices before the last reset, profile, import or Calm mode, while "Undo" is offered. */
    private Map<String, Object> undo;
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
    private List<Runnable> bindings = new ArrayList<>();
    /** The same for the rows of the search results, which come and go while the screen stays. */
    private final List<Runnable> resultBindings = new ArrayList<>();
    /** Row views of the shown screen by item key, for jumps and focus. */
    private final Map<String, View> rowViews = new HashMap<>();
    private PreviewPictures pictures;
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
        pictures = new PreviewPictures(getAssets());
        layout = SettingsLayout.of(Registry.get().features());
        profiles = new Profiles(this);
        history = new History(this);
        noteChanges();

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
        undoBar = buildUndoBar();
        root.addView(undoBar, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        restartBar = buildRestartBar();
        root.addView(restartBar, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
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

    /** Says why nothing reacts while another window covers this one (its touches are filtered, see the root view). */
    @Override
    public boolean dispatchTouchEvent(android.view.MotionEvent event) {
        if (event.getActionMasked() == android.view.MotionEvent.ACTION_DOWN
                && (event.getFlags() & android.view.MotionEvent.FLAG_WINDOW_IS_OBSCURED) != 0) {
            toast("Another app is drawing over this screen, so taps are ignored. Turn its overlay off first.");
        }
        return super.dispatchTouchEvent(event);
    }

    private boolean isKnownScreen(String screen) {
        if (screen == null) return false;
        if (screen.equals(HOME) || screen.equals(RECENT) || screen.equals(MANAGE) || screen.equals(DIAGNOSTICS) || screen.equals(ABOUT)) return true;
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

    /** Below every screen but Home (which has a notice) while changes wait for a restart. */
    private LinearLayout buildRestartBar() {
        LinearLayout bar = views.row();
        bar.setBackgroundColor(palette.warningSurface);
        bar.setPaddingRelative(views.dp(16), views.dp(8), views.dp(16), views.dp(8));
        restartText = views.text("", 14, palette.text, false);
        bar.addView(restartText, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        Button restart = views.primaryButton("Restart now");
        restart.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                restartApp();
            }
        });
        bar.addView(restart, wrap(12));
        bar.setVisibility(View.GONE);
        return bar;
    }

    /** Says what a reset, profile, import or Calm mode did and takes it back; stays until the next change. */
    private LinearLayout buildUndoBar() {
        LinearLayout bar = views.row();
        bar.setBackgroundColor(palette.accentContainer);
        bar.setPaddingRelative(views.dp(16), views.dp(8), views.dp(16), views.dp(8));
        undoText = views.text("", 14, palette.text, false);
        undoText.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
        bar.addView(undoText, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        Button button = views.button("Undo");
        button.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                boolean restored = HevalSettings.restoreChoices(undo);
                if (restored) dropUndo();
                refresh();
                toast(restored ? "Your earlier settings are back" : "Could not save the change");
            }
        });
        bar.addView(button, wrap(12));
        bar.setVisibility(View.GONE);
        return bar;
    }

    /** Shows {@code message} with an Undo back to {@code before}, or as a toast when that could not be read. */
    private void offerUndo(String message, Map<String, Object> before) {
        undo = before;
        if (before == null) {
            dropUndo();
            toast(message);
            return;
        }
        undoBar.setVisibility(View.VISIBLE);
        undoText.setText(message);
    }

    /** After any other change an undo would also take that one back, so it goes away. */
    private void dropUndo() {
        undo = null;
        undoBar.setVisibility(View.GONE);
    }

    /** The open list's name, which says how it is used. */
    void pickerTitle(String title) {
        appBarTitle.setText(title);
        paneTitle(title);
    }

    /** The list picker saved a change. */
    void pickerChanged() {
        dropUndo();
        noteChanges();
        updateRestartBar();
    }

    private void updateRestartBar() {
        int pending = HevalSettings.isEngineFailed() ? 0 : HevalSettings.pendingRestartCount();
        String screen = top();
        // Home shows a notice, and app pages have their own note and layout.
        boolean shown = pending > 0 && !screen.equals(HOME) && !screen.startsWith(PAGE);
        restartText.setText(restartMessage(pending));
        restartBar.setVisibility(shown ? View.VISIBLE : View.GONE);
    }

    private static String restartMessage(int pending) {
        return pending == 1 ? "One change applies after the app restarts." : pending + " changes apply after the app restarts.";
    }

    ImageView iconButton(String icon, String label, int color) {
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
        resultBindings.clear();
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
            appBar.setVisibility(View.VISIBLE);
            String title = layout.item(feature.id).shownTitle();
            appBarTitle.setText(title);
            showBarTitle(true);
            picker = new ListPicker(this, views, palette, feature);
            body.addView(picker.panel, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
            picker.start(pickerQuery);
            pickerQuery = null;
            paneTitle(title);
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
            final TextView largeTitle = views.text("", 32, palette.text, false);
            Views.markHeading(largeTitle);
            largeTitle.setPaddingRelative(views.dp(8), views.dp(12), views.dp(8), views.dp(screen.equals(HOME) ? 4 : 12));
            content.addView(largeTitle);
            if (screen.equals(HOME)) {
                TextView app = views.text(appLine(), 14, palette.secondary, false);
                app.setPaddingRelative(views.dp(8), 0, views.dp(8), views.dp(12));
                content.addView(app);
            }
            String title;
            if (screen.equals(HOME)) {
                title = TITLE;
                buildHome(content);
            } else if (screen.equals(RECENT)) {
                title = "Recently changed";
                buildRecent(content);
            } else if (screen.equals(MANAGE)) {
                title = "Profiles and backup";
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
            largeTitle.setText(title);
            showBarTitle(false);
            scroll.setOnScrollChangeListener(new View.OnScrollChangeListener() {
                @Override
                public void onScrollChange(View view, int x, int y, int oldX, int oldY) {
                    showBarTitle(y > largeTitle.getBottom() - views.dp(12));
                }
            });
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
        updateRestartBar();
    }

    /** The bar's title takes over once the large one has scrolled away; only one of them is read out. */
    private void showBarTitle(boolean shown) {
        float alpha = shown ? 1f : 0f;
        if (appBarTitle.getAlpha() == alpha) return;
        appBarTitle.setAlpha(alpha);
        appBarTitle.setImportantForAccessibility(shown ? View.IMPORTANT_FOR_ACCESSIBILITY_AUTO : View.IMPORTANT_FOR_ACCESSIBILITY_NO);
    }

    /** "Sofascore 26.12.21", below the title on Home. */
    private String appLine() {
        String label;
        try {
            label = String.valueOf(getPackageManager().getApplicationLabel(getApplicationInfo()));
        } catch (Throwable unavailable) {
            label = "";
        }
        return (label + " " + Diagnostics.runningVersion(this)).trim();
    }

    /** Readable line length: on wide screens (landscape, tablets) the column stays at most this wide. */
    private static final int MAX_CONTENT_DP = 680;

    /** 16 dp, or wider on a wide screen so the content column stays {@link #MAX_CONTENT_DP} wide and centred. */
    int sideMarginDp() {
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
        final GradientDrawable wash = Segments.wash(views, row, palette.accent);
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

    void hideKeyboard() {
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
        noteChanges();
        for (Runnable binding : bindings) binding.run();
        for (Runnable binding : resultBindings) binding.run();
        updateRestartBar();
    }

    /** Tells the {@link History} which choices changed since the last look, whatever changed them. */
    private void noteChanges() {
        Map<String, Object> now = HevalSettings.savedChoices();
        if (now == null) return;
        if (known != null) {
            if (known.equals(now)) return;
            history.record(History.changed(known, now), knownText, System.currentTimeMillis());
        }
        known = now;
        knownText = SettingsTransfer.export(Registry.get());
    }

    /** The choices before a reset, profile, import or the like, for "Undo"; {@link History} keeps them as well. */
    private Map<String, Object> choicesToKeep() {
        noteChanges();
        history.keep(knownText, System.currentTimeMillis());
        return HevalSettings.savedChoices();
    }

    // -------------------------------------------------------------------------------------------
    // Home
    // -------------------------------------------------------------------------------------------

    private void buildHome(LinearLayout content) {
        Registry registry = Registry.get();
        buildNotices(content, true);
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
                LinearLayout row = navRow(card, page.group.title, summaryOf(page), page.group.icon, new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        push(GROUP + key, GROUP + key);
                    }
                }, GROUP + key);
                // The category's own colour in place of the neutral circle.
                ViewGroup.LayoutParams badge = row.getChildAt(0).getLayoutParams();
                row.removeViewAt(0);
                row.addView(views.badge(page.group.icon, hueOf(key)), 0, badge);
                countOn(row, page);
            }
            if (card.getChildCount() > 0) views.add(categories, card, 12);
        }

        LinearLayout general = card();
        pauseRow(general);
        themeRow(general);
        // An app with few settings already shows them all right here.
        if (!flat && !recentItems().isEmpty()) {
            navRow(general, "Recently changed", "The settings you changed last", Icons.CLOCK, pushing(RECENT), RECENT);
        }
        navRow(general, "Profiles and backup", "Save, restore or reset your choices", Icons.SLIDERS, pushing(MANAGE), MANAGE);
        navRow(general, "Help and diagnostics", "If something stops working", Icons.HELP, pushing(DIAGNOSTICS), DIAGNOSTICS);
        navRow(general, "About", null, Icons.INFO, pushing(ABOUT), ABOUT);
        views.add(categories, general, flat ? 24 : 16);

        if (!flat && !query.isEmpty()) {
            searchField.setText(query);
            searchField.setSelection(query.length());
        }
        updateResults();
    }

    /** "4 on" before the row's chevron; nothing while none is on, or while no patch applies anyway. */
    private void countOn(final LinearLayout row, final SettingsLayout.Page page) {
        final TextView count = views.text("", 14, palette.accent, false);
        count.setSingleLine(true);
        LinearLayout.LayoutParams params = wrap(12);
        row.addView(count, row.getChildCount() - 1, params);
        final CharSequence what = row.getContentDescription();
        bindings.add(new Runnable() {
            @Override
            public void run() {
                int on = inactive() ? 0 : page.onCount();
                count.setText(on + " on");
                count.setVisibility(on == 0 ? View.GONE : View.VISIBLE);
                row.setContentDescription(on == 0 ? what : what + ". " + on + " on");
            }
        });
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

    /** Safe mode, unavailable settings, a pending restart ({@code home} only) and the pause, as one stack of notices. */
    private void buildNotices(LinearLayout content, final boolean home) {
        final LinearLayout safe = notice("Safe mode is on",
                "The app crashed three times in a row soon after starting, so every patched feature is off for now. "
                        + "Resume to turn your choices back on, or resume paused and turn features on one at a time.",
                palette.error, palette.errorSurface, "Resume", new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        afterSave(CrashGuard.resume(false), view, "Safe mode off");
                    }
                });
        Button resumePaused = views.button("Resume paused");
        resumePaused.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                afterSave(CrashGuard.resume(true), view, "Safe mode off, all features paused");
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
                        afterSave(HevalSettings.setPaused(false), view, "Patches resumed");
                    }
                });
        views.add(content, paused, 8);
        final LinearLayout showing = notice("Hidden matches are shown", "Your match filters are off for now. They come back when the app closes.",
                palette.text, palette.accentContainer, "Hide them again", new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        showHidden(false, view);
                    }
                });
        views.add(content, showing, 8);
        bindings.add(new Runnable() {
            @Override
            public void run() {
                boolean safeMode = HevalSettings.isSafeMode();
                boolean failed = HevalSettings.isEngineFailed();
                int pending = HevalSettings.pendingRestartCount();
                safe.setVisibility(safeMode ? View.VISIBLE : View.GONE);
                engine.setVisibility(failed ? View.VISIBLE : View.GONE);
                restart.setVisibility(home && pending > 0 && !failed ? View.VISIBLE : View.GONE);
                restartBody.setText(restartMessage(pending));
                paused.setVisibility(HevalSettings.isPaused() && !safeMode && !failed ? View.VISIBLE : View.GONE);
                showing.setVisibility(HevalSettings.isShowingHidden() && !inactive() ? View.VISIBLE : View.GONE);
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
        SearchBox box = new SearchBox(this, views, palette, "Search settings", new SearchBox.Listener() {
            @Override
            public void changed(String text) {
                query = text;
                updateResults();
                updateBackCallback();
            }
        });
        searchField = box.field;
        return box.view;
    }

    /** Search results in place of the categories while the field has text. */
    private void updateResults() {
        if (results == null || categories == null) return;
        results.removeAllViews();
        resultBindings.clear();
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
        // The settings themselves, so they can be changed right here; best match first, kept by section.
        List<Item> found = new ArrayList<>();
        for (SettingsSearch.Hit hit : hits.subList(0, Math.min(hits.size(), MAX_RESULTS))) found.add(hit.item);
        List<Runnable> screenBindings = bindings;
        bindings = resultBindings;
        try {
            addByPlace(results, found);
        } finally {
            bindings = screenBindings;
        }
        for (Runnable binding : resultBindings) binding.run();
    }

    /** Rows of {@code items} under a heading per section, in the order each section first comes up. */
    private void addByPlace(LinearLayout parent, List<Item> found) {
        Map<String, List<Item>> places = new LinkedHashMap<>();
        for (Item item : found) {
            String place = item.group.title.equalsIgnoreCase(item.section) ? item.section
                    : item.group.title + " \u203a " + item.section;
            List<Item> items = places.get(place);
            if (items == null) places.put(place, items = new ArrayList<>());
            items.add(item);
        }
        boolean first = true;
        for (Map.Entry<String, List<Item>> place : places.entrySet()) {
            views.add(parent, placeHeading(place.getKey(), place.getValue().get(0)), first ? 0 : 8);
            LinearLayout card = card();
            for (Item item : place.getValue()) addRow(card, item);
            views.add(parent, card, 0);
            first = false;
        }
    }

    /** The rows of the settings changed last, newest first; ones this build no longer has are left out. */
    private List<Item> recentItems() {
        List<Item> items = new ArrayList<>();
        for (String id : history.recent()) {
            Item item = layout.item(id);
            if (item != null && item.type != Item.FIXED && !items.contains(item)) items.add(item);
        }
        return items;
    }

    private void buildRecent(LinearLayout content) {
        buildNotices(content, false);
        addByPlace(content, recentItems());
    }

    /** Where the results below it are; opens that category at {@code item}. The search text stays for Back. */
    private View placeHeading(String place, final Item item) {
        LinearLayout heading = views.row();
        heading.setMinimumHeight(views.dp(48));
        heading.setPaddingRelative(views.dp(16), views.dp(4), views.dp(12), views.dp(4));
        heading.setBackground(views.interactive(0, 0, 20, palette.accent));
        heading.addView(views.text(place, 14, palette.accent, true),
                new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        trailing(heading, glyph(Icons.CHEVRON), 24);
        heading.setFocusable(true);
        heading.setClickable(true);
        heading.setContentDescription("Open " + place);
        asButton(heading);
        final String key = RESULT + item.key();
        heading.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                hideKeyboard();
                pendingJump = item.key();
                push(GROUP + item.group.key, key);
            }
        });
        rowViews.put(key, heading);
        return heading;
    }

    // -------------------------------------------------------------------------------------------
    // Categories and rows
    // -------------------------------------------------------------------------------------------

    private void buildGroup(LinearLayout content, SettingsLayout.Page page) {
        // The same reasons as on Home: they are why the rows below are dimmed.
        buildNotices(content, false);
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
        resetPageRow(content, page);
    }

    /** "Reset this page" below the settings, only while one of them is not on its default. */
    private void resetPageRow(LinearLayout content, final SettingsLayout.Page page) {
        final List<String> ids = new ArrayList<>();
        final List<Feature> features = new ArrayList<>();
        for (SettingsLayout.Section section : page.sections) {
            for (Item item : section.items) {
                if (item.type == Item.FIXED || item.type == Item.PAGE) continue;
                for (Feature option : item.options) {
                    ids.add(option.id);
                    features.add(option);
                }
            }
        }
        if (ids.isEmpty()) return;
        final LinearLayout card = card();
        actionRow(card, "Reset this page", "Puts the settings above back to their defaults.", Icons.RESTORE, new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                confirm("Reset this page?", "The settings in " + page.group.title + " go back to their defaults. The others stay as they are.",
                        "Reset", new Runnable() {
                            @Override
                            public void run() {
                                Map<String, Object> before = choicesToKeep();
                                boolean saved = HevalSettings.reset(ids);
                                refresh();
                                if (saved) offerUndo(page.group.title + " is back to its defaults", before);
                                else toast("Could not save the change");
                            }
                        });
            }
        });
        views.add(content, card, 24);
        bindings.add(new Runnable() {
            @Override
            public void run() {
                boolean changed = false;
                for (Feature feature : features) if (!HevalSettings.isOnDefault(feature)) changed = true;
                card.setVisibility(changed ? View.VISIBLE : View.GONE);
            }
        });
    }

    private void buildSectionBody(LinearLayout parent, String title, List<Item> items, int topDp) {
        if (title != null) {
            views.add(parent, sectionHeading(title), topDp);
            topDp = 8;
        }
        LinearLayout card = card();
        for (Item item : items) addRow(card, item);
        views.add(parent, card, topDp);
        for (Item item : items) {
            if (!HevalSettings.isMatchFilter(item.feature)) continue;
            LinearLayout forNow = card();
            showHiddenRow(forNow);
            views.add(parent, forNow, 8);
            break;
        }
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

    /** A group of rows, each its own tile. */
    private LinearLayout card() {
        return new Segments(views);
    }

    /** The icon colour of a category: the same one everywhere, so a category is recognised at a glance. */
    private static int hueOf(String groupKey) {
        switch (groupKey) {
            case Groups.SPOILERS: return 265;
            case Groups.CONTENT: return 215;
            case Groups.CALLS: return 140;
            case Groups.MESSAGES: return 195;
            case Groups.TYPING: return 230;
            case Groups.NAVIGATION: return 170;
            case Groups.APPEARANCE: return 325;
            case Groups.NOTIFICATIONS: return 35;
            case Groups.PROMOTIONS: return 5;
            case Groups.PRIVACY: return 120;
            case Groups.PERFORMANCE: return 50;
            default: return -1;
        }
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
        LinearLayout row = views.row();
        row.setMinimumHeight(views.dp(iconKey == null ? 64 : 72));
        row.setPaddingRelative(views.dp(iconKey == null ? 20 : 16), views.dp(12), views.dp(16), views.dp(12));
        row.setFocusable(true);
        if (iconKey != null) {
            LinearLayout.LayoutParams iconParams = new LinearLayout.LayoutParams(views.dp(40), views.dp(40));
            iconParams.setMarginEnd(views.dp(16));
            row.addView(views.badge(iconKey, -1), iconParams);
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
            case Item.CHECKLIST:
                checklistRow(card, item);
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

    private void switchRow(LinearLayout card, final Item item) {
        final Feature feature = item.feature;
        final RowParts parts = baseRow(card, feature.name, feature.description, null, feature);
        // Set in below the switch it needs, which says why it is off without a line of text on every row.
        final boolean below = needsRowAbove(card, item);
        if (below) parts.row.setPaddingRelative(views.dp(36), views.dp(12), views.dp(16), views.dp(12));
        final Switch toggle = views.toggle(false);
        trailing(parts.row, toggle, 0);
        rowViews.put(item.key(), parts.row);
        parts.row.setClickable(true);
        parts.row.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (unavailable(feature)) return;
                String after = feature.restartRequired ? ". Applies after a restart." : "";
                if (item.isOn()) {
                    afterSave(HevalSettings.setEnabled(feature.id, false), view, feature.name + " off" + after);
                    return;
                }
                Map<String, Boolean> plan = Requirements.toTurnOn(feature);
                if (plan == null) {
                    toast("Needs " + dependencyNames(feature) + " first");
                    return;
                }
                boolean saved = HevalSettings.applyChoices(plan, null);
                afterSave(saved, view, feature.name + " on" + after);
                if (saved) tellAlsoOn(plan, feature);
            }
        });
        parts.row.setAccessibilityDelegate(new View.AccessibilityDelegate() {
            @Override
            public void onInitializeAccessibilityNodeInfo(View host, AccessibilityNodeInfo info) {
                super.onInitializeAccessibilityNodeInfo(host, info);
                // Spoken as a switch, with the row as the single focus stop.
                info.setClassName(Switch.class.getName());
                info.setCheckable(true);
                info.setChecked(item.isOn());
            }
        });
        bindings.add(new Runnable() {
            @Override
            public void run() {
                HevalSettings.State state = HevalSettings.stateOf(feature);
                // Shown as it works: off while something it needs is off, whatever was chosen for it.
                boolean met = Requirements.met(feature);
                toggle.setChecked(item.isOn());
                toggle.setEnabled(state != HevalSettings.State.UNSUPPORTED);
                String text = statusText(feature, state, false);
                String needs = text == null && !met ? "Needs " + dependencyNames(feature) : null;
                parts.status(needs != null && !below ? needs : text, statusColor(state));
                parts.row.setAlpha(inactive() || !met ? 0.6f : 1f);
                describe(parts.row, what(feature), needs != null ? needs : text);
            }
        });
    }

    /** A feature whose dependency is not in this APK: its patch was not selected when the app was patched. */
    private static final String LEFT_OUT = "Needs a patch that isn't in this app";

    /** Whether a switch this one needs stands above it in {@code card}; search results may show it alone. */
    private boolean needsRowAbove(LinearLayout card, Item item) {
        for (String id : item.feature.dependencies) {
            Item needed = layout.item(id);
            View above = needed == null || needed.type != Item.SWITCH ? null : rowViews.get(needed.key());
            if (above != null && above.getParent() == card) return true;
        }
        return false;
    }

    /** Says which other switches went on with {@code feature}, because it needs them. */
    private void tellAlsoOn(Map<String, Boolean> plan, Feature feature) {
        List<String> others = Requirements.others(plan, feature);
        if (!others.isEmpty()) toast("Also turned on: " + TextUtils.join(", ", others));
    }

    /** Tells why a tap does nothing. */
    private boolean unavailable(Feature feature) {
        if (HevalSettings.missingDependency(feature) == null) return false;
        toast(LEFT_OUT);
        return true;
    }

    /** A row's status line, only when it says something the control does not: null when normal. */
    private static String statusText(Feature feature, HevalSettings.State state, boolean chosen) {
        switch (state) {
            case RESTART_REQUIRED:
                return "Applies after a restart";
            case UNSUPPORTED:
                return LEFT_OUT;
            case FAILED:
                return "Stopped after an error; the app uses its stock behaviour";
            default:
                if (chosen && !inactive() && !(HevalSettings.isShowingHidden() && HevalSettings.isMatchFilter(feature))
                        && !feature.dependencies.isEmpty() && state != HevalSettings.State.ENABLED) {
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
                value.setText(unsupported ? LEFT_OUT : current < 0 ? "Normal" : item.options.get(current).name);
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

    /** One row for the hide switches of one kind: what is hidden in words, and a checklist on tap. */
    private void checklistRow(LinearLayout card, final Item item) {
        final RowParts parts = baseRow(card, item.title, "", null, null);
        final TextView value = views.text("", 14, palette.accent, false);
        value.setMaxLines(2);
        value.setEllipsize(TextUtils.TruncateAt.END);
        ((LinearLayout) parts.title.getParent()).addView(value, 1);
        final Feature pictured = pictured(item);
        if (pictured != null) {
            ImageView info = iconButton(Icons.INFO, "Example of " + item.title, palette.secondary);
            info.setImageDrawable(Icons.of(Icons.INFO, palette.secondary, views.dp(20)));
            info.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    showInfo(pictured, item.title, "For example. Tap the row to pick what to hide.", item.isOn());
                }
            });
            parts.row.addView(info, new LinearLayout.LayoutParams(views.dp(48), views.dp(48)));
        }
        trailing(parts.row, glyph(Icons.CHEVRON), 24);
        rowViews.put(item.key(), parts.row);
        parts.row.setClickable(true);
        parts.row.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                pickChecklist(item, parts.row);
            }
        });
        asButton(parts.row);
        bindings.add(new Runnable() {
            @Override
            public void run() {
                boolean unsupported = allUnsupported(item);
                boolean any = item.isOn();
                value.setText(unsupported ? LEFT_OUT : item.hidden());
                value.setTextColor(unsupported ? palette.error : any ? palette.accent : palette.secondary);
                String text = null;
                HevalSettings.State shown = HevalSettings.State.ENABLED;
                if (!unsupported) for (Feature option : item.options) {
                    HevalSettings.State state = HevalSettings.stateOf(option);
                    boolean chosen = HevalSettings.isChosen(option.id);
                    // An option just unticked can wait for a restart too; an error comes before everything.
                    if (!chosen && state != HevalSettings.State.RESTART_REQUIRED) continue;
                    boolean failed = state == HevalSettings.State.FAILED;
                    String line = failed || text == null ? statusText(option, state, chosen) : null;
                    if (line == null) continue;
                    shown = state;
                    text = failed ? option.label + ": " + line : line;
                    if (failed) break;
                }
                parts.status(text, statusColor(shown));
                parts.row.setAlpha(inactive() || unsupported ? 0.6f : 1f);
                describe(parts.row, item.title, value.getText() + (text == null ? "" : ". " + text));
            }
        });
    }

    /** The option whose Off / On picture or drawing stands for the whole list, or null when none has one. */
    private Feature pictured(Item item) {
        for (Feature option : item.options) if (pictures.nameOf(option.id) != null) return option;
        for (Feature option : item.options) if (PreviewScene.of(option.id) != null) return option;
        return null;
    }

    /** The options by short name with a tick for each hidden one; saved together with "Done". */
    private void pickChecklist(final Item item, final View row) {
        if (allUnsupported(item)) {
            toast(LEFT_OUT);
            return;
        }
        final boolean[] ticked = new boolean[item.options.size()];
        CharSequence[] labels = new CharSequence[ticked.length];
        boolean any = false;
        for (int i = 0; i < ticked.length; i++) {
            Feature option = item.options.get(i);
            labels[i] = option.label;
            ticked[i] = HevalSettings.isChosen(option.id);
            any |= ticked[i];
        }
        AlertDialog.Builder dialog = new AlertDialog.Builder(this)
                .setTitle(item.title)
                .setMultiChoiceItems(labels, ticked, new DialogInterface.OnMultiChoiceClickListener() {
                    @Override
                    public void onClick(DialogInterface shown, int which, boolean checked) {
                        ticked[which] = checked;
                    }
                })
                .setPositiveButton("Done", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface shown, int which) {
                        applyChecklist(item, ticked, row);
                    }
                })
                .setNegativeButton("Cancel", null);
        if (any) {
            dialog.setNeutralButton("Hide nothing", new DialogInterface.OnClickListener() {
                @Override
                public void onClick(DialogInterface shown, int which) {
                    applyChecklist(item, new boolean[ticked.length], row);
                }
            });
        }
        show(dialog);
        addIcons(item, 0, -1);
    }

    /** Saves the changed ticks in one write, with the switches the new ones need. */
    private void applyChecklist(Item item, boolean[] ticked, View row) {
        Map<String, Boolean> switches = Requirements.toSave(item.options, ticked);
        if (switches.isEmpty()) return;
        boolean restart = false;
        List<String> others = new ArrayList<>();
        for (String id : switches.keySet()) {
            Feature changed = Registry.get().feature(id);
            restart |= changed.restartRequired;
            if (!item.options.contains(changed)) others.add(changed.name);
        }
        boolean saved = HevalSettings.applyChoices(switches, null);
        afterSave(saved, row, item.title + ": " + item.hidden() + (restart ? ". Applies after a restart." : ""));
        if (saved && !others.isEmpty()) toast("Also turned on: " + TextUtils.join(", ", others));
    }

    /** A single-choice dialog: "Normal", then each option with its description in smaller text. */
    private void pickChoice(final Item item, final View row) {
        if (allUnsupported(item)) {
            toast(LEFT_OUT);
            return;
        }
        CharSequence[] labels = new CharSequence[item.options.size() + 1];
        labels[0] = "Normal";
        boolean described = !item.onlyRepeatsNames();
        for (int i = 0; i < item.options.size(); i++) {
            Feature option = item.options.get(i);
            SpannableStringBuilder label = new SpannableStringBuilder(option.name);
            if (described && !option.description.isEmpty()) {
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
        addIcons(item, 1, currentChoice(item) + 1);
    }

    /** The app's own icons in the open dialog, when the options name some. */
    private void addIcons(Item item, int blankRows, int checked) {
        if (dialog == null || !OptionIcons.wanted(item.options)) return;
        android.widget.ListView list = ((AlertDialog) dialog).getListView();
        if (list != null) OptionIcons.addTo(list, views, palette.text, item.options, blankRows, checked);
    }

    /** Turns option {@code picked} on and every other off in one write; -1 turns all off. */
    private void applyChoice(Item item, int picked, View row) {
        Map<String, Boolean> switches = new LinkedHashMap<>();
        for (int i = 0; i < item.options.size(); i++) {
            Feature option = item.options.get(i);
            boolean wanted = i == picked;
            if (HevalSettings.isChosen(option.id) != wanted) switches.put(option.id, wanted);
        }
        // An option may need another switch, like a switch row does.
        Map<String, Boolean> plan = picked < 0 ? null : Requirements.toTurnOn(item.options.get(picked));
        if (plan != null) for (String id : plan.keySet()) if (!HevalSettings.isChosen(id)) switches.put(id, Boolean.TRUE);
        boolean saved = switches.isEmpty() || HevalSettings.applyChoices(switches, null);
        afterSave(saved, row, item.title + ": " + (picked < 0 ? "Normal" : item.options.get(picked).name)
                + (item.restartRequired() ? ". Applies after a restart." : ""));
        if (saved && plan != null) tellAlsoOn(plan, item.options.get(picked));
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
                if (unavailable(feature)) return;
                if (feature.isHours()) askHours(feature, view);
                else if (feature.isWords()) askWords(feature, view);
                else push(LIST + feature.id, item.key());
            }
        });
        asButton(parts.row);
        bindings.add(new Runnable() {
            @Override
            public void run() {
                HevalSettings.State state = HevalSettings.stateOf(feature);
                Feature only = item.only();
                if (state != HevalSettings.State.UNSUPPORTED && only != null
                        && HevalSettings.stateOf(only) == HevalSettings.State.RESTART_REQUIRED) state = HevalSettings.State.RESTART_REQUIRED;
                String title = item.shownTitle();
                parts.title.setText(title);
                Feature way = shownWay(feature);
                if (parts.description != null) parts.description.setText(way.description);
                int count = HevalSettings.pickedHidden(feature.id).size();
                String text = statusText(feature, state, count > 0);
                String summary = feature.isHours() ? hours(feature) : feature.isWords() ? words(feature) : hiddenSummary(feature, count);
                parts.status(text == null ? summary : summary + ". " + text,
                        text != null ? statusColor(state) : count > 0 ? palette.accent : palette.secondary);
                parts.row.setAlpha(inactive() || state == HevalSettings.State.UNSUPPORTED ? 0.6f : 1f);
                describe(parts.row, what(way), summary + (text == null ? "" : ". " + text));
            }
        });
    }

    /** "22:00 to 07:00" the way the phone writes times, or "Off". */
    private String hours(Feature feature) {
        int[] range = QuietHours.of(HevalSettings.pickedHidden(feature.id));
        return range == null ? "Off" : clock(range[0]) + " to " + clock(range[1]);
    }

    private String clock(int minutes) {
        java.util.Calendar time = java.util.Calendar.getInstance();
        time.set(java.util.Calendar.HOUR_OF_DAY, minutes / 60);
        time.set(java.util.Calendar.MINUTE, minutes % 60);
        return android.text.format.DateFormat.getTimeFormat(this).format(time.getTime());
    }

    private static String words(Feature feature) {
        Set<String> words = HevalSettings.pickedHidden(feature.id);
        return words.isEmpty() ? "None yet" : TextUtils.join(", ", new java.util.TreeSet<>(words));
    }

    private void askHours(final Feature feature, final View row) {
        final int[] range = QuietHours.of(HevalSettings.pickedHidden(feature.id));
        if (range == null) {
            askStart(feature, row, 22 * 60, 7 * 60);
            return;
        }
        choose(feature.name, new String[] {"Change the times", "Turn off"}, new Runnable[] {
                new Runnable() {
                    @Override
                    public void run() {
                        askStart(feature, row, range[0], range[1]);
                    }
                }, new Runnable() {
                    @Override
                    public void run() {
                        afterSave(HevalSettings.clearHidden(feature.id), row, feature.name + " off");
                    }
                }});
    }

    private void askStart(final Feature feature, final View row, int from, final int to) {
        askTime("From", from, "Next", new TimePicked() {
            @Override
            public void onTime(final int start) {
                askTime("Until", to, "Save", new TimePicked() {
                    @Override
                    public void onTime(int end) {
                        String key = QuietHours.key(start, end);
                        if (key == null) {
                            toast("Pick two different times");
                            return;
                        }
                        afterSave(HevalSettings.setHidden(feature.id, java.util.Collections.singleton(key)), row,
                                feature.name + " from " + clock(start) + " to " + clock(end));
                    }
                });
            }
        });
    }

    private interface TimePicked {
        void onTime(int minutes);
    }

    @SuppressWarnings("deprecation")
    private void askTime(String title, int minutes, String button, final TimePicked picked) {
        // The phone's own dialog theme: its clock has the phone's colours, Material's is always teal.
        final android.widget.TimePicker clock = new android.widget.TimePicker(new android.view.ContextThemeWrapper(this,
                palette.light ? android.R.style.Theme_DeviceDefault_Light_Dialog_Alert : android.R.style.Theme_DeviceDefault_Dialog_Alert));
        clock.setIs24HourView(android.text.format.DateFormat.is24HourFormat(this));
        clock.setCurrentHour(minutes / 60);
        clock.setCurrentMinute(minutes % 60);
        FrameLayout holder = new FrameLayout(this);
        holder.setPaddingRelative(0, views.dp(16), 0, 0);
        holder.addView(clock);
        show(new AlertDialog.Builder(this)
                .setTitle(title)
                .setView(holder)
                .setPositiveButton(button, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        // A time being typed counts too.
                        clock.clearFocus();
                        picked.onTime(clock.getCurrentHour() * 60 + clock.getCurrentMinute());
                    }
                })
                .setNegativeButton("Cancel", null));
    }

    private void askWords(final Feature feature, final View row) {
        final EditText input = dialogInput();
        input.setText(TextUtils.join(", ", new java.util.TreeSet<>(HevalSettings.pickedHidden(feature.id))));
        input.setSelection(input.length());
        input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        input.setMaxLines(5);
        FrameLayout holder = new FrameLayout(this);
        holder.setPaddingRelative(views.dp(20), views.dp(8), views.dp(20), 0);
        holder.addView(input);
        show(new AlertDialog.Builder(this)
                .setTitle(feature.name)
                .setMessage(feature.description + "\n\nSeparate them with commas.")
                .setView(holder)
                .setPositiveButton("Save", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        java.util.LinkedHashSet<String> words = new java.util.LinkedHashSet<>(NameRules.words(input.getText().toString()));
                        afterSave(HevalSettings.setHidden(feature.id, words), row, words.isEmpty() ? "None" : TextUtils.join(", ", words));
                    }
                })
                .setNegativeButton("Cancel", null));
    }

    private void pageRow(LinearLayout card, final Item item) {
        final Feature feature = item.feature;
        final RowParts parts = baseRow(card, feature.name, feature.description, null, feature);
        trailing(parts.row, glyph(Icons.CHEVRON), 24);
        rowViews.put(item.key(), parts.row);
        parts.row.setClickable(true);
        parts.row.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (unavailable(feature)) return;
                push(PAGE + feature.id, item.key());
            }
        });
        asButton(parts.row);
        bindings.add(new Runnable() {
            @Override
            public void run() {
                HevalSettings.State state = HevalSettings.stateOf(feature);
                boolean missing = state == HevalSettings.State.UNSUPPORTED;
                // The page's values only show while the feature it belongs to is on.
                boolean off = false;
                for (String id : feature.dependencies) off |= !HevalSettings.isChosen(id);
                String text = missing ? LEFT_OUT : off && !inactive() ? "Needs " + dependencyNames(feature) : null;
                parts.status(text, missing ? palette.error : palette.secondary);
                parts.row.setAlpha(inactive() || missing ? 0.6f : 1f);
                describe(parts.row, what(feature), text);
            }
        });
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
     * only while the description is cut ({@link RowInfo#isCut}), or always for a setting with pictures
     * or a drawing ({@link PreviewPictures}, {@link PreviewScene}), and opens {@link #showInfo}. It is its
     * own focus stop and click target, so a tap on the rest of the row does what it always did.
     */
    private void infoButton(LinearLayout row, final TextView description, final Feature feature) {
        final ImageView info = iconButton(Icons.INFO, RowInfo.label(shownWay(feature).name), palette.secondary);
        info.setImageDrawable(Icons.of(Icons.INFO, palette.secondary, views.dp(20)));
        boolean drawn = pictures.nameOf(feature.id) != null || PreviewScene.of(feature.id) != null;
        info.setVisibility(drawn ? View.VISIBLE : View.GONE);
        info.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                showInfo(feature);
            }
        });
        row.addView(info, new LinearLayout.LayoutParams(views.dp(48), views.dp(48)));
        if (drawn) return;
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

    /**
     * A dialog with the feature's name, Off / On pictures or a drawing for a setting that changes the look (issue #275),
     * the full description and its notes (dependencies, restart).
     */
    private void showInfo(Feature feature) {
        Feature way = shownWay(feature);
        showInfo(feature, way.name, way.description, feature.buildTimeOnly || HevalSettings.isChosen(feature.id));
    }

    /** The switch that turns list {@code feature} around while it is on (it names and describes the row then), else the feature. */
    private static Feature shownWay(Feature feature) {
        Feature only = feature.isList() ? Registry.get().feature(feature.id + HevalSettings.ONLY_SUFFIX) : null;
        return only != null && HevalSettings.isChosen(only.id) ? only : feature;
    }

    private void showInfo(Feature feature, String title, String description, boolean on) {
        LinearLayout content = views.column();
        content.setPadding(views.dp(24), views.dp(12), views.dp(24), views.dp(4));
        PreviewScene scene = PreviewScene.of(feature.id);
        boolean pictured = addPictures(content, pictures.nameOf(feature.id), on);
        if (!pictured && scene != null) {
            LinearLayout pair = views.row();
            pair.addView(previewColumn(scene, false, !on), new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
            LinearLayout.LayoutParams second = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1);
            second.setMarginStart(views.dp(12));
            pair.addView(previewColumn(scene, true, on), second);
            // Two phones side by side stay small on a wide screen.
            LinearLayout.LayoutParams size = new LinearLayout.LayoutParams(
                    Math.min(views.dp(300), getResources().getDisplayMetrics().widthPixels - views.dp(96)), ViewGroup.LayoutParams.WRAP_CONTENT);
            size.gravity = android.view.Gravity.CENTER_HORIZONTAL;
            size.bottomMargin = views.dp(16);
            content.addView(pair, size);
        }
        views.add(content, views.text(description, 15, palette.secondary, false), pictured ? 16 : 0);
        String needs = feature.dependencies.isEmpty() ? "" : dependencyNames(feature);
        for (String note : RowInfo.notes(needs, feature.restartRequired, feature.buildTimeOnly)) {
            TextView line = views.text(note, 13, palette.secondary, false);
            line.setBackground(views.shape(palette.surfaceVariant, 0, 12));
            line.setPadding(views.dp(12), views.dp(10), views.dp(12), views.dp(10));
            views.add(content, line, 12);
        }
        ScrollView scroll = new ScrollView(this);
        scroll.addView(content);
        show(new AlertDialog.Builder(this).setTitle(title).setView(scroll).setPositiveButton("Close", null));
    }

    /** The Off picture above the On one, each at full width; the current choice is marked. False without pictures. */
    private boolean addPictures(LinearLayout content, String name, boolean current) {
        if (name == null) return false;
        android.graphics.Bitmap off = pictures.load(name, palette.light, false);
        android.graphics.Bitmap on = pictures.load(name, palette.light, true);
        if (off == null || on == null) return false;
        for (boolean state : new boolean[] {false, true}) {
            boolean chosen = state == current;
            TextView label = views.text(state ? "On" : "Off", 13, chosen ? palette.accent : palette.muted, chosen);
            if (chosen) label.setContentDescription((state ? "On" : "Off") + ", your choice");
            views.add(content, label, state ? 14 : 0);
            ImageView picture = new ImageView(this);
            picture.setImageBitmap(state ? on : off);
            picture.setAdjustViewBounds(true);
            picture.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            picture.setBackground(views.shape(palette.background, 0, 12));
            picture.setClipToOutline(true);
            android.graphics.drawable.GradientDrawable border = views.shape(0, 0, 12);
            border.setStroke(views.dp(chosen ? 2 : 1), chosen ? palette.accent : palette.line);
            picture.setForeground(border);
            views.add(content, picture, 6);
        }
        return true;
    }

    /** One drawing with its "Off" or "On" label; the one that matches the current choice is marked. */
    private LinearLayout previewColumn(PreviewScene scene, boolean on, boolean current) {
        LinearLayout column = views.column();
        android.widget.FrameLayout frame = new android.widget.FrameLayout(this);
        int edge = views.dp(4);
        frame.setPadding(edge, edge, edge, edge);
        android.graphics.drawable.GradientDrawable border = views.shape(palette.background, 0, 16);
        border.setStroke(views.dp(current ? 2 : 1), current ? palette.accent : palette.line);
        frame.setBackground(border);
        frame.addView(new Preview(this, palette, scene, on));
        views.add(column, frame, 0);
        TextView label = views.text(on ? "On" : "Off", 13, current ? palette.accent : palette.muted, current);
        label.setTextAlignment(View.TEXT_ALIGNMENT_CENTER);
        if (current) label.setContentDescription((on ? "On" : "Off") + ", your choice");
        views.add(column, label, 8);
        return column;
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
                afterSave(HevalSettings.setPaused(paused), view, paused ? "All patches paused" : "Patches resumed");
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

    /** Below the match filters: everything in the app's lists for a moment, without touching what the user set up. */
    private void showHiddenRow(final LinearLayout card) {
        final RowParts parts = baseRow(card, "Show hidden matches for now",
                "Until you turn this off or the app closes. Your filters are kept.", null, null);
        final Switch toggle = views.toggle(false);
        trailing(parts.row, toggle, 0);
        parts.row.setClickable(true);
        parts.row.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                showHidden(!HevalSettings.isShowingHidden(), view);
            }
        });
        parts.row.setAccessibilityDelegate(new View.AccessibilityDelegate() {
            @Override
            public void onInitializeAccessibilityNodeInfo(View host, AccessibilityNodeInfo info) {
                super.onInitializeAccessibilityNodeInfo(host, info);
                info.setClassName(Switch.class.getName());
                info.setCheckable(true);
                info.setChecked(HevalSettings.isShowingHidden());
            }
        });
        bindings.add(new Runnable() {
            @Override
            public void run() {
                boolean showing = HevalSettings.isShowingHidden();
                toggle.setChecked(showing);
                // Without a filter there is nothing to show.
                card.setVisibility(showing || HevalSettings.hasMatchFilters() && !inactive() ? View.VISIBLE : View.GONE);
            }
        });
    }

    private void showHidden(boolean show, View view) {
        HevalSettings.setShowingHidden(show);
        // Nothing is saved, so the Undo of an earlier change stays.
        refresh();
        view.announceForAccessibility(show ? "Hidden matches are shown" : "Your match filters are on again");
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
            Runnable close = new Runnable() {
                @Override
                public void run() {
                    if (top().startsWith(PAGE)) pop();
                }
            };
            Runnable restart = new Runnable() {
                @Override
                public void run() {
                    restartApp();
                }
            };
            Object made;
            try {
                made = type.getMethod(PAGE_FACTORY, Activity.class, Runnable.class, Runnable.class, int[].class)
                        .invoke(null, this, close, restart, pageColors());
            } catch (NoSuchMethodException plainPage) {
                made = type.getMethod(PAGE_FACTORY, Activity.class, Runnable.class, Runnable.class)
                        .invoke(null, this, close, restart);
            }
            return made instanceof View ? (View) made : null;
        } catch (Throwable failure) {
            return null;
        }
    }

    /** The colours an app page can take over. The order is part of the page contract: only append. */
    private int[] pageColors() {
        return new int[] {palette.background, palette.surface, palette.surfaceVariant, palette.text, palette.secondary,
                palette.accent, palette.onAccent, palette.outline};
    }

    // -------------------------------------------------------------------------------------------
    // Profiles and backup
    // -------------------------------------------------------------------------------------------

    private void buildManage(LinearLayout content) {
        views.add(content, sectionHeading("Profiles"), 8);
        LinearLayout profileCard = card();
        buildProfiles(profileCard);
        views.add(content, profileCard, 8);

        views.add(content, sectionHeading("Backup"), 24);
        LinearLayout transfer = card();
        actionRow(transfer, "Back up", "Save your choices to a file, or copy or share them as text.", Icons.DOWNLOAD, new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                choose("Back up", new String[] {"Save to a file", "Copy as text", "Share"}, new Runnable[] {
                        new Runnable() {
                            @Override
                            public void run() {
                                startExport();
                            }
                        }, new Runnable() {
                            @Override
                            public void run() {
                                copySettings();
                            }
                        }, new Runnable() {
                            @Override
                            public void run() {
                                shareSettings();
                            }
                        }});
            }
        });
        actionRow(transfer, "Restore", "Bring choices back from a file or copied text.", Icons.UPLOAD, new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                choose("Restore", new String[] {"From a file", "From the clipboard"}, new Runnable[] {
                        new Runnable() {
                            @Override
                            public void run() {
                                startImport();
                            }
                        }, new Runnable() {
                            @Override
                            public void run() {
                                importFromClipboard();
                            }
                        }});
            }
        });
        if (!history.backups().isEmpty()) {
            actionRow(transfer, "Earlier settings", "Your choices from before you changed them, saved on this phone automatically.",
                    Icons.CLOCK, new View.OnClickListener() {
                        @Override
                        public void onClick(View view) {
                            pickEarlier();
                        }
                    });
        }
        views.add(content, transfer, 8);

        views.add(content, sectionHeading("Reset"), 24);
        LinearLayout reset = card();
        final String pages = pageNames();
        actionRow(reset, "Reset to defaults", pages.isEmpty() ? "Every setting back to its default, and the pause off."
                : "Every switch, choice and list back to its default, and the pause off.", Icons.RESTORE, new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                confirmReset();
            }
        });
        views.add(content, reset, 8);
        TextView note = views.text("Backups and profiles hold only your choices on this screen: no account, content or app data."
                + " Profiles and earlier settings are kept inside the app, so uninstalling it removes them. A file you save with Back up stays."
                + (pages.isEmpty() ? "" : " " + pages + " keeps its own settings: they are not saved or reset here."),
                13, palette.secondary, false);
        note.setPaddingRelative(views.dp(16), 0, views.dp(16), 0);
        views.add(content, note, 16);
    }

    /** Names of the app pages, which keep their own values; empty for most apps. */
    private static String pageNames() {
        List<String> names = new ArrayList<>();
        for (Feature feature : Registry.get().features()) if (feature.isPage()) names.add(feature.name);
        return TextUtils.join(", ", names);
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
            actionRow(card, "Calm mode", calmSummary(calm) + " Your current choices are saved first as " + CalmMode.BACKUP_NAME + ".", Icons.EYE_OFF, new View.OnClickListener() {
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
            final RowParts parts = baseRow(card, name, " ", Icons.LIST, null);
            trailing(parts.row, glyph(Icons.CHEVRON), 24);
            parts.row.setClickable(true);
            parts.row.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    profileActions(name);
                }
            });
            asButton(parts.row);
            bindings.add(new Runnable() {
                @Override
                public void run() {
                    int changes = SettingsTransfer.changes(SettingsTransfer.parse(profiles.get(name), Registry.get()));
                    String summary = changes < 0 ? "Can't be read" : changes == 0 ? "Same as your current settings"
                            : changes == 1 ? "1 setting differs from now" : changes + " settings differ from now";
                    parts.description.setText(summary);
                    parts.row.setContentDescription(name + ". " + summary);
                }
            });
        }
    }

    /** What Calm mode does in this app: "Hides scores, hides pop-ups and promotions." */
    private static String calmSummary(Map<String, Boolean> calm) {
        boolean spoilers = false, promotions = false, notifications = false, other = false;
        for (String id : calm.keySet()) {
            String group = Groups.of(Registry.get().feature(id)).key;
            if (group.equals(Groups.SPOILERS)) spoilers = true;
            else if (group.equals(Groups.PROMOTIONS)) promotions = true;
            else if (group.equals(Groups.NOTIFICATIONS)) notifications = true;
            else other = true;
        }
        List<String> parts = new ArrayList<>();
        if (spoilers) parts.add("hides scores");
        if (promotions) parts.add("hides pop-ups and promotions");
        if (notifications) parts.add("stops promotional notifications");
        if (other || parts.isEmpty()) parts.add("turns on the quieter settings");
        String text = TextUtils.join(", ", parts);
        return Character.toUpperCase(text.charAt(0)) + text.substring(1) + ".";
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
        Map<String, Object> before = choicesToKeep();
        switch (CalmMode.activate(calm, store, settings, Profiles.MAX_PROFILES)) {
            case APPLIED:
                rebuildScreen();
                offerUndo("Calm mode is on. Your earlier choices are saved as " + CalmMode.BACKUP_NAME + ".", before);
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
        final EditText input = dialogInput();
        input.setSingleLine(true);
        input.setHint("Profile name");
        input.setFilters(new android.text.InputFilter[] {new android.text.InputFilter.LengthFilter(Profiles.MAX_NAME)});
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
                        final String name = Profiles.cleanName(input.getText().toString());
                        if (name == null) {
                            toast("Use a name of 1 to " + Profiles.MAX_NAME + " characters");
                        } else if (profiles.get(name) != null) {
                            confirmReplace(name);
                        } else {
                            saveProfile(name);
                        }
                    }
                })
                .setNegativeButton("Cancel", null));
    }

    private void confirmReplace(final String name) {
        confirm("Replace " + name + "?", "The profile gets your current choices. Its old ones are lost.", "Replace", new Runnable() {
            @Override
            public void run() {
                saveProfile(name);
            }
        });
    }

    private void saveProfile(String name) {
        if (profiles.save(name, SettingsTransfer.export(Registry.get()))) {
            rebuildScreen();
            toast("Saved " + name);
        } else if (profiles.names().size() >= Profiles.MAX_PROFILES) {
            toast("There are already " + Profiles.MAX_PROFILES + " profiles. Delete one first.");
        } else {
            toast("Could not save the profile");
        }
    }

    /** A dialog that does {@code action} on its named button and nothing on Cancel. */
    private void confirm(String title, String text, String button, final Runnable action) {
        show(new AlertDialog.Builder(this)
                .setTitle(title)
                .setMessage(text)
                .setPositiveButton(button, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        action.run();
                    }
                })
                .setNegativeButton("Cancel", null));
    }

    /** A dialog that runs the action of the entry that is tapped. */
    private void choose(String title, String[] entries, final Runnable[] actions) {
        show(new AlertDialog.Builder(this)
                .setTitle(title)
                .setItems(entries, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        actions[which].run();
                    }
                })
                .setNegativeButton("Cancel", null));
    }

    /** The automatic backups by date; the one that is tapped is put back after a question. */
    private void pickEarlier() {
        List<String> entries = new ArrayList<>();
        List<Runnable> actions = new ArrayList<>();
        for (final Long time : history.backups()) {
            final SettingsTransfer.Parsed parsed = SettingsTransfer.parse(history.backup(time), Registry.get());
            final int changes = SettingsTransfer.changes(parsed);
            if (!parsed.valid || changes < 0) continue;
            final String when = DateUtils.formatDateTime(this, time, DateUtils.FORMAT_SHOW_DATE | DateUtils.FORMAT_SHOW_TIME
                    | DateUtils.FORMAT_ABBREV_MONTH);
            entries.add(when + "\n" + (changes == 0 ? "Same as now" : changes == 1 ? "1 setting differs" : changes + " settings differ"));
            actions.add(new Runnable() {
                @Override
                public void run() {
                    if (changes == 0) {
                        toast("These are your current settings");
                        return;
                    }
                    confirm("Go back to " + when + "?", listed(SettingsTransfer.differences(parsed)),
                            "Go back", new Runnable() {
                                @Override
                                public void run() {
                                    Map<String, Object> before = choicesToKeep();
                                    boolean saved = SettingsTransfer.apply(parsed);
                                    refresh();
                                    if (saved) offerUndo("Back to your settings from " + when, before);
                                    else toast("Could not save the change");
                                }
                            });
                }
            });
        }
        if (entries.isEmpty()) toast("No earlier settings can be read");
        else choose("Earlier settings", entries.toArray(new String[0]), actions.toArray(new Runnable[0]));
    }

    private void profileActions(final String name) {
        show(new AlertDialog.Builder(this)
                .setTitle(name)
                .setItems(new String[] {"Apply", "Replace with current settings", "Delete"}, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        if (which == 1) {
                            confirmReplace(name);
                        } else if (which == 0) {
                            confirmProfile(name);
                        } else {
                            confirm("Delete " + name + "?", "Your current settings stay as they are.", "Delete", new Runnable() {
                                @Override
                                public void run() {
                                    if (profiles.delete(name)) {
                                        rebuildScreen();
                                        toast("Deleted " + name);
                                    } else {
                                        toast("Could not delete the profile");
                                    }
                                }
                            });
                        }
                    }
                })
                .setNegativeButton("Cancel", null));
    }

    /** Shows what the profile changes, then applies it. */
    private void confirmProfile(final String name) {
        final SettingsTransfer.Parsed parsed = SettingsTransfer.parse(profiles.get(name), Registry.get());
        if (!parsed.valid) {
            toast("That profile can't be read");
            return;
        }
        if (SettingsTransfer.changes(parsed) == 0) {
            toast("These are your current settings");
            return;
        }
        confirm("Apply " + name + "?", listed(SettingsTransfer.differences(parsed)), "Apply", new Runnable() {
            @Override
            public void run() {
                Map<String, Object> before = choicesToKeep();
                if (!SettingsTransfer.apply(parsed)) {
                    toast("Could not apply " + name);
                    return;
                }
                refresh();
                offerUndo("Applied " + name + (parsed.skipped > 0 ? " (" + parsed.skipped + " not in this app)" : ""), before);
            }
        });
    }

    /** At most this many changes are named in a question; more would only be scrolled past. */
    private static final int LISTED_CHANGES = 30;

    /** "3 settings change:" and a line for each. */
    static String listed(List<String> changes) {
        StringBuilder text = new StringBuilder(changes.size() == 1 ? "1 setting changes:" : changes.size() + " settings change:").append('\n');
        int shown = changes.size() <= LISTED_CHANGES + 1 ? changes.size() : LISTED_CHANGES;
        for (String change : changes.subList(0, shown)) text.append("\n\u2022 ").append(change);
        if (shown < changes.size()) text.append("\n\nand ").append(changes.size() - shown).append(" more");
        return text.toString();
    }

    private void confirmReset() {
        show(new AlertDialog.Builder(this)
                .setTitle("Reset to defaults?")
                .setMessage((pageNames().isEmpty() ? "Every setting goes back to its default"
                        : "Every switch, choice and list goes back to its default") + " and the pause turns off. Saved profiles"
                        + (pageNames().isEmpty() ? "" : " and the " + pageNames() + " page") + " are kept.")
                .setPositiveButton("Reset", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        Map<String, Object> before = choicesToKeep();
                        boolean saved = HevalSettings.resetAll();
                        refresh();
                        if (saved) offerUndo("Settings are back to their defaults", before);
                        else toast("Could not save the change");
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
            toast("No app on this device can save files. Use Copy as text instead.");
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
            toast("No app on this device can open files. Use From the clipboard instead.");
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
                        // The app's context: the result also shows after the screen was closed or rotated.
                        Toast.makeText(app, done ? "Settings exported" : "Could not save the file", Toast.LENGTH_SHORT).show();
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
        List<String> changes = SettingsTransfer.differences(parsed);
        if (changes.isEmpty()) {
            message("Nothing to import", "These are already your settings.");
            return;
        }
        StringBuilder summary = new StringBuilder(listed(changes)).append("\n\nEverything else stays as it is.");
        int emptied = SettingsTransfer.emptied(parsed);
        if (emptied > 0) {
            summary.append(emptied == 1 ? " One list you filled is emptied, because it is empty in the " + source + "."
                    : " " + emptied + " lists you filled are emptied, because they are empty in the " + source + ".");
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
                        Map<String, Object> before = choicesToKeep();
                        if (SettingsTransfer.apply(parsed)) {
                            refresh();
                            offerUndo("Settings imported", before);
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
                return "The " + source + " has no Patch settings. Use a file or text made with Back up.";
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
        TextView view = views.text(text, 14, palette.text, false);
        view.setPaddingRelative(views.dp(20), views.dp(14), views.dp(20), views.dp(14));
        card.addView(view);
    }

    /** A label and a value on one line, or stacked when the value is long. */
    private void infoLine(LinearLayout card, String label, String value) {
        boolean stacked = value.length() > 28;
        LinearLayout line = stacked ? views.column() : views.row();
        line.setMinimumHeight(views.dp(48));
        line.setPaddingRelative(views.dp(20), views.dp(12), views.dp(20), views.dp(12));
        line.setFocusable(true);
        line.setContentDescription(label + ": " + value);
        TextView name = views.text(label, 14, palette.secondary, false);
        TextView text = views.text(value, 14, palette.text, false);
        // "4.1 (2169)" has no letters: in a right-to-left layout it would read "(2169) 4.1".
        text.setTextDirection(View.TEXT_DIRECTION_FIRST_STRONG_LTR);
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

    /**
     * Starts the app again in a fresh process; settings are already committed. An app without a launcher
     * icon (a keyboard) comes back on this screen, and Android binds its service again by itself.
     */
    private void restartApp() {
        try {
            Intent launch = getPackageManager().getLaunchIntentForPackage(getPackageName());
            Intent again;
            if (launch != null && launch.getComponent() != null) {
                again = Intent.makeRestartActivityTask(launch.getComponent());
            } else {
                again = MountHost.intent(this);
                if (again == null) {
                    toast("Close the app and open it again to restart it");
                    return;
                }
                again.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            }
            HevalSettings.keepShowingHidden();
            startActivity(again);
            finishAffinity();
            stopOtherProcesses();
            Runtime.getRuntime().exit(0);
        } catch (Throwable failure) {
            toast("Close the app and open it again to restart it");
        }
    }

    /** The app's other processes read the settings once, when they start. */
    private void stopOtherProcesses() {
        try {
            android.app.ActivityManager manager = (android.app.ActivityManager) getSystemService(Context.ACTIVITY_SERVICE);
            List<android.app.ActivityManager.RunningAppProcessInfo> running = manager.getRunningAppProcesses();
            if (running == null) return;
            for (android.app.ActivityManager.RunningAppProcessInfo process : running) {
                if (process.uid == android.os.Process.myUid() && process.pid != android.os.Process.myPid()
                        && process.processName.startsWith(getPackageName() + ":")) {
                    android.os.Process.killProcess(process.pid);
                }
            }
        } catch (Throwable ignored) {
            // They pick the change up at their next start.
        }
    }

    private static String dependencyNames(Feature feature) {
        StringBuilder names = new StringBuilder();
        Registry registry = Registry.get();
        for (String id : feature.dependencies) {
            Feature dependency = registry.feature(id);
            if (names.length() > 0) names.append(", ");
            names.append(dependency == null ? "a patch that isn't in this app" : dependency.name);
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

    /** "None hidden", "12 hidden"; a list of matches or competitions the user marked counts them as marked. */
    static String hiddenSummary(Feature list, int count) {
        String word = pickedWord(list);
        // Turned around, nothing picked shows everything.
        return (count == 0 ? word.equals("shown") ? "All" : "None" : String.valueOf(count)) + " " + word;
    }

    static String pickedWord(Feature list) {
        // Also while paused: the list means the same then.
        if (HevalSettings.isChosen(list.id + HevalSettings.ONLY_SUFFIX)) return "shown";
        return list.name.startsWith("Marked ") ? "marked" : "hidden";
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
            android.widget.ListView rows = shown.getListView();
            if (rows != null) {
                for (int i = 0; i < rows.getChildCount(); i++) colorRow(rows.getChildAt(i));
                rows.setOnHierarchyChangeListener(new ViewGroup.OnHierarchyChangeListener() {
                    @Override
                    public void onChildViewAdded(View parent, View row) {
                        colorRow(row);
                    }

                    @Override
                    public void onChildViewRemoved(View parent, View row) {
                    }
                });
            }
        } catch (Throwable ignored) {
            // The stock dialog look stays.
        }
    }

    /** The app's own theme can leave its text colour in the rows: 365Scores had them white on white (2026-12-27). */
    private void colorRow(View row) {
        if (row instanceof TextView) ((TextView) row).setTextColor(palette.text);
    }

    /** A text field for a dialog, in this screen's colours for the same reason. */
    private EditText dialogInput() {
        EditText input = new EditText(this);
        input.setTextColor(palette.text);
        input.setHintTextColor(palette.secondary);
        return input;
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

    /** Shows the result of a change; TalkBack hears the new state only when it was really saved. */
    private void afterSave(boolean saved, View view, String announcement) {
        if (saved) dropUndo();
        else toast("Could not save the change");
        refresh();
        if (saved) view.announceForAccessibility(announcement);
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
