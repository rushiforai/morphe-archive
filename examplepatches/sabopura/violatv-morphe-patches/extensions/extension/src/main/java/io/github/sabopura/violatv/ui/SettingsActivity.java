package io.github.sabopura.violatv.ui;

import android.annotation.TargetApi;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Rect;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.SystemClock;
import android.os.Looper;
import android.text.Editable;
import android.text.GetChars;
import android.text.InputType;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.TextWatcher;
import android.text.method.PasswordTransformationMethod;
import android.text.style.ForegroundColorSpan;
import android.text.style.RelativeSizeSpan;
import android.text.style.StyleSpan;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.view.accessibility.AccessibilityNodeInfo;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListPopupWindow;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import java.lang.ref.WeakReference;
import java.nio.charset.StandardCharsets;
import java.text.Normalizer;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.function.BiConsumer;
import java.util.function.BooleanSupplier;
import java.util.function.Function;

import io.github.sabopura.violatv.chat.ChatSample;
import io.github.sabopura.violatv.ads.PlaylistProxy;
import io.github.sabopura.violatv.appearance.CustomFonts;
import io.github.sabopura.violatv.appearance.DialogStyle;
import io.github.sabopura.violatv.appearance.FontFiles;
import io.github.sabopura.violatv.chat.Translate;
import io.github.sabopura.violatv.core.Backup;
import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Health;
import io.github.sabopura.violatv.core.Journal;
import io.github.sabopura.violatv.core.Patched;
import io.github.sabopura.violatv.core.Presets;
import io.github.sabopura.violatv.core.Report;
import io.github.sabopura.violatv.core.Restart;
import io.github.sabopura.violatv.core.Settings;
import io.github.sabopura.violatv.core.Totals;
import io.github.sabopura.violatv.core.Trace;
import io.github.sabopura.violatv.core.Update;
import io.github.sabopura.violatv.fix.NotificationCheck;
import io.github.sabopura.violatv.layout.AppShortcuts;
import io.github.sabopura.violatv.playback.AsrModels;
import io.github.sabopura.violatv.playback.LiveCaptions;
import io.github.sabopura.violatv.watch.Watch;

/**
 * ViolaTV's settings: a masthead, the ways to start (Starts), the features' health and a line on a newer ViolaTV, and the groups, then each
 * group's switches (design "G+F", agreed 2026-11-24). A group and the search each open as their own screen, so Back is Android's own,
 * predictive animation included. Only features this app was patched with appear; one left out on
 * this Twitch version shows greyed with the reason. A feature's choices show under its switch while
 * it is on, each in a box that drops down its options, as Twitch's own preferences do. A change saves
 * at once and offers to undo it. The pages of the chat, the danmaku, the player and Home pin a preview under
 * the bar that redraws after each change (goal S2). The page about the patch also keeps the settings
 * themselves: pause, export, import and reset, the list of hosts, ViolaTV's log, the detailed log, a problem report, a restart.
 */
public final class SettingsActivity extends Activity {
    private static final String EXTRA_GROUP = "io.github.sabopura.violatv.group";
    private static final String EXTRA_FEATURE = "io.github.sabopura.violatv.feature";
    private static final String EXTRA_SEARCH = "io.github.sabopura.violatv.search";
    private static final String EXTRA_SCREEN = "io.github.sabopura.violatv.screen";
    private static final String DESTINATIONS = "destinations";
    private static final String LOG = "log";
    private static final String HEALTH = "health";
    private static final String NOTIFICATIONS = "notifications";
    private static final String ADD_FAVORITE = "add_favorite";
    private static final String STARTS = "starts";
    /** The way to start the ways to start's page opens at (a tile of the top's card). */
    private static final String EXTRA_START = "io.github.sabopura.violatv.start";
    private static final String QUERY = "query";
    private static final String SEARCH_LIMIT = "search_limit";
    private static final int BATCH = 8;
    private static final String SCROLLED = "scrolled";
    private static final String STATE_ON_ONLY = "on_only";
    private static final String STATE_PREVIEW_COLLAPSED = "preview_collapsed";
    static final int PREVIEW_INLINE = 0;
    static final int PREVIEW_PINNED_TOP = 1;
    static final int PREVIEW_TWO_PANE = 2;
    /** How many red and yellow features the top of the settings lists before "more". */
    private static final int INLINE = 3;
    private static final int EXPORT = 1;
    private static final int IMPORT = 2;
    private static final int TRACE = 3;
    private static final int PICK_TEXT = 4;
    private static final int PICK_EMOJI = 5;
    private static final int RESET = 6;
    private static final int UNDO = 7;
    private static final int CATEGORY = 8;
    private static final long SNACK_MILLIS = 4000;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private static final ExecutorService FILES = Executors.newSingleThreadExecutor();
    private Future<?> diagnostic;
    // The picker, reset and undo share one in-flight operation even across a screen recreation.
    private static Transfer busy;
    private Transfer transfer;
    private Palette palette;
    private TwitchStyle style;
    private Patched patched;
    private boolean japanese;
    private boolean allSettings;
    private boolean editingFavorites;
    private FrameLayout root;
    private View snack;
    private Runnable dismissSnack;
    /** The preview pinned on this page, or null. */
    private View preview;
    /** Sets each preset row on this page to what its switches and checks say now (changed() runs them). */
    private final java.util.List<Runnable> presetRows = new java.util.ArrayList<>();
    /** The newer ViolaTV the top of the settings shows, or null: a check that finds another builds the page again. */
    private String shownNewer;
    /** The page's scroll and rows, and where the page built next scrolls to (where this one was: QA 1.1.0, S23-5). */
    private ScrollView scroll;
    private LinearLayout page;
    private int scrollTo;
    // The first feature identifies a section, even when a filter hides that particular row.
    private int expandedSection = -1;
    private int focusFeature = -1;
    int scrollAnchorFeature = -1;
    int activeGroup = -1;
    private static final float DIRECTORY_SHARE = .43f;
    private ScrollView directory;
    private LinearLayout directoryRows;
    boolean onOnly;
    boolean previewCollapsed;
    String activeSearchNeedle = "";
    private String query = "";
    private int searchLimit = BATCH;
    private String[] searchIndex;
    /** The band that offers a restart while a change waits for one, or null. */
    private View band;
    /**
     * The switches of what applies after a restart, and the pause, as this process started with them: a change waits
     * for a restart while one differs (DESIGN-7). Read when the settings first open; only they change them.
     */
    private static boolean[] startSwitches;
    private static boolean startPaused;
    /** What each way to start turned on, kept while the app runs so its row offers Undo after the note is gone (S23-13). */
    private static final java.util.Map<Integer, Presets.Change> TURNED_ON = new java.util.HashMap<>();
    private static final java.util.Map<Integer, String> TURNED_ON_NAMES = new java.util.HashMap<>();
    /** Restarts the app (Restart): one line, as it ends this process before anything after it could run. */
    private final View.OnClickListener restart = v -> Restart.now(this, () -> Runtime.getRuntime().exit(0));

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        Object retained = getLastNonConfigurationInstance();
        if (retained instanceof Transfer) transfer = (Transfer) retained;
        palette = Palette.of(this);
        style = TwitchStyle.of(this);
        patched = Patched.read();
        japanese = "ja".equals(Locale.getDefault().getLanguage());
        if (startSwitches == null) {
            startSwitches = new boolean[Features.COUNT];
            for (int feature = 0; feature < Features.COUNT; feature++) startSwitches[feature] = Settings.switched(feature);
            startPaused = Settings.paused();
        }
        // Made again on a turn of the screen: the page opens where it was.
        scrollTo = state == null ? 0 : state.getInt(SCROLLED, 0);
        if (state != null) {
            activeGroup = state.getInt(EXTRA_GROUP, -1);
            // Android can recreate an open category with its original, already consumed shortcut.
            if (activeGroup >= 0) getIntent().removeExtra(EXTRA_FEATURE);
            allSettings = state.getBoolean("all_settings", false);
            editingFavorites = state.getBoolean("editing_favorites", false);
            expandedSection = state.getInt("expanded_section", -1);
            query = state.getString(QUERY, "");
            searchLimit = state.getInt(SEARCH_LIMIT, BATCH);
        }
        onOnly = state != null && state.getBoolean(STATE_ON_ONLY, false);
        previewCollapsed = state != null && state.getBoolean(STATE_PREVIEW_COLLAPSED, false);
        root = new FrameLayout(this);
        leftToRight(root);
        root.setBackgroundColor(palette.background);
        root.setOnApplyWindowInsetsListener((view, insets) -> {
            padForBars(view, insets, Build.VERSION.SDK_INT);
            return insets;
        });
        setContentView(root);
        if (patched.applied(Features.INTERFACE_CUSTOM_FONTS)) CustomFonts.watch(root);
        getWindow().setStatusBarColor(palette.background);
        getWindow().setNavigationBarColor(palette.background);
        // Dark clock and icons on the light palette, light ones on the dark palette.
        barIcons(getWindow(), palette.dark, Build.VERSION.SDK_INT);
    }

    /**
     * Lays [root] out left to right whatever the phone's language: ViolaTV's words are English or Japanese, and in a
     * right-to-left language (Arabic, Hebrew) the pages turned them around, the full stop and the numbers at the wrong
     * end (".features are working 112", "?How do you watch", QA 1.1.0, R1b-4). Twitch's theme gives each view the
     * direction of the phone's language (textDirection "locale"), so each view the page adds, now and later, takes the
     * root's instead, at the layout after it came. A line someone wrote in such a language (a channel's title, a word
     * of a list) still reads right to left, by its first letter.
     */
    static void leftToRight(View root) {
        root.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);
        root.setTextDirection(View.TEXT_DIRECTION_FIRST_STRONG_LTR);
        root.getViewTreeObserver().addOnGlobalLayoutListener(() -> inherit(root));
    }

    /** Each view under [view] that keeps the phone language's direction takes its parent's. */
    static void inherit(View view) {
        if (!(view instanceof ViewGroup)) return;
        ViewGroup group = (ViewGroup) view;
        for (int i = 0; i < group.getChildCount(); i++) {
            View child = group.getChildAt(i);
            if (child.getTextDirection() == View.TEXT_DIRECTION_LOCALE) child.setTextDirection(View.TEXT_DIRECTION_INHERIT);
            inherit(child);
        }
    }

    /** Pads [view] clear of the system bars and the keyboard, by the calls Android [sdk] has. */
    static void padForBars(View view, WindowInsets insets, int sdk) {
        if (sdk >= Build.VERSION_CODES.R) {
            padForBars(view, insets);
        } else {
            // Before Android 11 the system window insets hold the bars and the keyboard.
            view.setPadding(insets.getSystemWindowInsetLeft(), insets.getSystemWindowInsetTop(),
                    insets.getSystemWindowInsetRight(), insets.getSystemWindowInsetBottom());
        }
    }

    @TargetApi(Build.VERSION_CODES.R)
    private static void padForBars(View view, WindowInsets insets) {
        android.graphics.Insets bars = insets.getInsets(WindowInsets.Type.systemBars() | WindowInsets.Type.ime());
        view.setPadding(bars.left, bars.top, bars.right, bars.bottom);
    }

    /** Light or dark clock and icons in the system bars of [window], by the calls Android [sdk] has. */
    static void barIcons(Window window, boolean dark, int sdk) {
        if (sdk >= Build.VERSION_CODES.R) {
            barIcons(window, dark);
        } else {
            int light = View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR | View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;
            View decor = window.getDecorView();
            decor.setSystemUiVisibility((decor.getSystemUiVisibility() & ~light) | (dark ? 0 : light));
        }
    }

    @TargetApi(Build.VERSION_CODES.R)
    private static void barIcons(Window window, boolean dark) {
        int light = WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS | WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS;
        window.getInsetsController().setSystemBarsAppearance(dark ? 0 : light, light);
    }

    /** Built on every return, so a group's changes show on the list at once. */
    @Override
    protected void onResume() {
        super.onResume();
        // On unfolding, hand a detail opened from our list back to that list. Only one split screen should remain.
        // Android's application preferences use the SettingsEntry alias, so the component names can differ.
        if (getPackageName().equals(getCallingPackage()) && getIntent().hasExtra(EXTRA_GROUP) && wide()) {
            // Before the first frame there is only a request, not a preview state to restore.
            if (activeGroup >= 0) {
                getIntent().putExtra("expanded_section", expandedSection);
                getIntent().putExtra(STATE_PREVIEW_COLLAPSED, previewCollapsed);
            }
            setResult(RESULT_OK, getIntent());
            finish();
            return;
        }
        showScreen();
        restartBand();
        if (transfer != null) {
            transfer.screen = new WeakReference<>(this);
            transfer.deliver(true);
        }
    }

    private void showScreen() {
        // The current pane selection must never turn the directory's launch intent into a deep link.
        int group = getIntent().getIntExtra(EXTRA_GROUP, -1);
        if (wide() && activeGroup >= 0) group = activeGroup;
        String screen = getIntent().getStringExtra(EXTRA_SCREEN);
        if (ADD_FAVORITE.equals(screen)) showSearch();
        else if (DESTINATIONS.equals(screen)) showDestinations();
        else if (LOG.equals(screen)) showLog();
        else if (HEALTH.equals(screen)) showHealth();
        else if (NOTIFICATIONS.equals(screen)) showNotifications();
        else if (STARTS.equals(screen)) showStarts();
        else if (getIntent().getBooleanExtra(EXTRA_SEARCH, false)) showSearch();
        // A group with no switch here (one that only names a patch, as Without signing in) has no page: the top opens (Q8-4).
        else if (group == Features.GROUP_CORE || group > 0 && hasSwitches(group)) showGroup(group);
        else showTop();
    }

    @Override
    protected void onSaveInstanceState(Bundle state) {
        super.onSaveInstanceState(state);
        state.putInt(SCROLLED, pagePosition());
        state.putInt(EXTRA_GROUP, activeGroup);
        state.putBoolean("all_settings", allSettings);
        state.putBoolean("editing_favorites", editingFavorites);
        state.putInt("expanded_section", expandedSection);
        state.putString(QUERY, query);
        state.putInt(SEARCH_LIMIT, searchLimit);
        state.putBoolean(STATE_ON_ONLY, onOnly);
        state.putBoolean(STATE_PREVIEW_COLLAPSED, previewCollapsed);
    }

    /** A fold or rotation can replace this Activity while the picker is returning. Never parcel an Undo. */
    @Override
    public Object onRetainNonConfigurationInstance() {
        return transfer;
    }

    @Override
    protected void onDestroy() {
        if (diagnostic != null) diagnostic.cancel(true);
        if (transfer != null) {
            transfer.screen.clear();
            if (!isChangingConfigurations()) transfer.close();
        }
        super.onDestroy();
    }

    /** A check that ends after this screen is gone keeps what it found and calls no screen. The app icon's channels and the favorite channels' job take what was set here. */
    @Override
    protected void onPause() {
        super.onPause();
        if (patched.applied(Features.INTERFACE_CUSTOM_FONTS)) CustomFonts.refresh();
        Update.listen(null);
        if (patched.applied(Features.INTERFACE_APP_SHORTCUTS)) AppShortcuts.refresh(this);
        if (patched.applied(Features.INTERFACE_WATCH)) Watch.refresh(this);
    }

    // region Screens

    void showTop() {
        if (wide()) {
            showGroup(initialGroup());
            return;
        }
        if (activeGroup >= 0) {
            expandedSection = -1;
            previewCollapsed = false;
            onOnly = false;
            scrollTo = 0;
            scroll = null;
        }
        activeGroup = -1;
        directoryContent(newPage(), onOnly);
    }

    /** Prefer Appearance, then the first usable category in directory order. Core is always last. */
    private int initialGroup() {
        int first = Features.GROUP_CORE;
        for (int feature = 0; feature < Features.COUNT; feature++) {
            int group = Features.GROUP[feature];
            if (group == Features.GROUP_CORE || !Features.SWITCH[feature] || !patched.applied(feature)) continue;
            if (group == Features.GROUP[Features.INTERFACE_NOCTURNE]) return group;
            if (first == Features.GROUP_CORE || group < first) first = group;
        }
        return first;
    }

    private boolean wide() {
        return previewLayoutMode(getResources().getConfiguration()) == PREVIEW_TWO_PANE;
    }

    private void directoryContent(LinearLayout page, boolean onOnly) {
        View search = searchBar(null);
        page.addView(masthead());
        page.addView(search);
        if (!onOnly) {
            favoritePanel(page);
            if (editingFavorites) return;
        }
        LinearLayout all = vertical();
        if (!onOnly) {
            LinearLayout button = panel(true);
            LinearLayout line = horizontal(dp(16), 0);
            line.setMinimumHeight(dp(52));
            ImageView image = new ImageView(this);
            image.setImageDrawable(new io.github.sabopura.violatv.appearance.StageIcon("chapters", palette.accent));
            line.addView(image, new LinearLayout.LayoutParams(dp(20), dp(20)));
            TextView name = strong(text("すべての設定", "All settings"), 15, palette.text);
            name.setPadding(dp(12), 0, 0, 0);
            line.addView(name, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
            ImageView arrow = sectionArrow(line);
            ripple(line);
            Runnable update = () -> {
                all.setVisibility(allSettings ? View.VISIBLE : View.GONE);
                arrow.setRotation(allSettings ? 180 : 0);
                line.setContentDescription(text("すべての設定", "All settings") +
                        (allSettings ? text("、閉じる", ", collapse") : text("、開く", ", expand")));
            };
            line.setOnClickListener(v -> {
                allSettings = !allSettings;
                update.run();
                if (allSettings) {
                    ScrollView owner = directory != null ? directory : scroll;
                    scrollAfterLayout(owner, button::getTop);
                }
            });
            update.run();
            button.addView(line);
            page.addView(button);
        }
        page.addView(all);
        directoryGroups(all, onOnly);
        Starts starts = new Starts(this, palette, style, japanese, patched);
        if (!onOnly) {
            boolean ways = starts.any();
            boolean offer = ways && Presets.offerStarts(this);
            boolean health = patched.applied(Features.CORE_HEALTH);
            if (offer) page.addView(starts.card(this::openStart, v -> putOffStarts()), 2);
            if (!offer && (ways || health)) {
                LinearLayout shortcuts = panel(true);
                if (ways) shortcuts.addView(starts.row(v -> openScreen(STARTS)));
                if (ways && health) shortcuts.addView(divider());
                if (health) shortcuts.addView(healthCard());
                page.addView(shortcuts);
            } else if (health) page.addView(healthCard());
        }
        if (!onOnly && patched.applied(Features.CORE_NOTIFICATION_CHECK)) page.addView(notifications(false));
        boolean notice = patched.applied(Features.CORE_UPDATE_NOTICE);
        shownNewer = notice ? Update.newer(this) : null;
        if (!onOnly && shownNewer != null) page.addView(newVersionRow(shownNewer), 2);
        String totals = Totals.line(this, japanese);
        if (!onOnly && totals != null) page.addView(infoRow(page, text("これまでに止めたもの", "Stopped so far"), totals));
        if (notice) Update.listen(this::heard);
        if (notice) Update.check(this);
    }

    String favoriteName(int feature) {
        switch (feature) {
            case Features.PLAYBACK_DEFAULT_QUALITY: return text("画質", "Quality");
            case Features.INTERFACE_CLEAR_STAGE: return text("プレイヤーの操作", "Player controls");
            case Features.PLAYBACK_GESTURES: return text("長押しランチャー", "Hold menu");
            case Features.CHAT_LOOK: return text("チャットの表示", "Chat appearance");
            case Features.INTERFACE_NOCTURNE: return text("テーマとフォント", "Theme and fonts");
            default: return shortTitle(feature, japanese);
        }
    }

    private TextView editAction(String label, String description, View.OnClickListener action) {
        TextView item = strong(label, 15, palette.accent);
        item.setMinHeight(dp(48));
        item.setMinWidth(dp(48));
        item.setGravity(Gravity.CENTER);
        item.setContentDescription(description);
        ripple(item);
        item.setOnClickListener(action);
        return item;
    }

    private void favoritePanel(LinearLayout page) {
        LinearLayout head = horizontal(dp(18), 0);
        head.addView(strong(text("よく使う設定", "Favorites"), 16, palette.text),
                new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        String edit = editingFavorites ? text("完了", "Done") : text("編集", "Edit");
        head.addView(editAction(edit, editingFavorites ? edit : text("よく使う設定を編集", "Edit favorites"), v -> {
            editingFavorites = !editingFavorites;
            refreshDirectory();
        }));
        page.addView(head);
        LinearLayout card = panel(true);
        List<Integer> order = Settings.favorites(this);
        List<Integer> visible = new ArrayList<>();
        for (int feature : order) if (patched.applied(feature)) visible.add(feature);
        for (int n = 0; n < visible.size(); n++) {
            if (n > 0) card.addView(divider());
            int feature = visible.get(n);
            String name = favoriteName(feature);
            LinearLayout row = horizontal(dp(editingFavorites ? 2 : 14), 0);
            row.setMinimumHeight(dp(52));
            if (editingFavorites) {
                row.addView(editAction("−", text(name + "を外す", "Remove " + name), v -> {
                    order.remove(Integer.valueOf(feature));
                    saveOrder(order);
                }));
                row.addView(strong(name, 14, palette.text), new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
                for (int step : new int[]{-1, 1}) {
                    int to = n + step;
                    if (to < 0 || to >= visible.size()) {
                        row.addView(new View(this), new LinearLayout.LayoutParams(dp(48), dp(48)));
                        continue;
                    }
                    row.addView(editAction(step < 0 ? "↑" : "↓",
                            step < 0 ? text(name + "を上へ", "Move " + name + " up") : text(name + "を下へ", "Move " + name + " down"), v -> {
                                java.util.Collections.swap(order, order.indexOf(feature), order.indexOf(visible.get(to)));
                                saveOrder(order);
                            }));
                }
            } else favoriteRow(row, feature, name);
            card.addView(row);
        }
        if (editingFavorites || visible.isEmpty()) {
            String add = text("設定を追加", "Add a setting");
            card.addView(editAction("＋  " + add, add, v -> openScreen(ADD_FAVORITE)));
        }
        page.addView(card);
        if (editingFavorites) {
            String reset = text("最初の並びに戻す", "Restore default favorites");
            page.addView(editAction(reset, reset, v -> {
                Settings.resetFavorites(this);
                refreshDirectory();
            }));
        }
    }

    private void saveOrder(List<Integer> order) {
        Settings.saveFavorites(this, order);
        refreshDirectory();
    }

    private void favoriteRow(LinearLayout row, int feature, String name) {
        int group = Features.GROUP[feature];
        ImageView icon = new ImageView(this);
        boolean quality = feature == Features.PLAYBACK_DEFAULT_QUALITY;
        boolean audio = feature == Features.PLAYBACK_BACKGROUND_AUDIO;
        if (quality || audio || feature == Features.INTERFACE_CLEAR_STAGE) {
            icon.setImageDrawable(new io.github.sabopura.violatv.appearance.StageIcon(
                    quality ? "quality" : audio ? "audio_only" : "more", palette.secondary));
        } else icon.setImageDrawable(new Glyph(Features.GROUP_ICON[group], palette.secondary));
        row.addView(icon, new LinearLayout.LayoutParams(dp(20), dp(20)));
        TextView label = strong(name, 14, palette.text);
        label.setPadding(dp(10), dp(4), dp(4), dp(4));
        row.addView(label, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        ripple(row);
        if (quality) {
            int id = Features.CHOICE_PLAYBACK_DEFAULT_QUALITY_WIFI;
            row.addView(strong(Settings.switched(feature) ? optionLabel(id, Settings.choice(id)) : text("オフ", "Off"), 12, palette.accent));
        }
        if (quality || feature == Features.INTERFACE_CLEAR_STAGE || feature == Features.PLAYBACK_GESTURES
                || feature == Features.CHAT_LOOK || feature == Features.INTERFACE_NOCTURNE) {
            row.addView(chevron());
            row.setOnClickListener(v -> selectGroup(group, feature));
        } else {
            Toggle toggle = new Toggle(this, palette);
            toggle.set(Settings.switched(feature), true);
            row.addView(toggle);
            describeSwitch(row, feature);
            row.setOnClickListener(v -> changeSwitch(feature, name, this::showScreen));
        }
    }

    private void directoryGroups(LinearLayout page, boolean onOnly) {
        LinearLayout section = horizontal(dp(18), dp(4));
        section.addView(strong(onOnly ? text("使用中", "Enabled") : text("カテゴリ", "Categories"),
                TwitchStyle.BAR, palette.text), new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        if (activeGroup < 0) section.addView(filterChip(this::showTop));
        page.addView(section);
        if (onOnly) addOnOnlyTopRows(page);
        else categories(page);
    }

    private void categories(LinearLayout page) {
        // Build both the directory and its change counts in one pass, including on search clear.
        boolean[] shown = new boolean[Features.GROUP_COUNT];
        int[] changed = new int[Features.GROUP_COUNT];
        for (int feature = 0; feature < Features.COUNT; feature++) {
            if (!patched.shown(feature) || !Features.SWITCH[feature]) continue;
            int group = Features.GROUP[feature];
            shown[group] = true;
            if (Settings.switched(feature) != Features.DEFAULT_ON[feature]) changed[group]++;
        }
        for (int group = 0; group < shown.length; group++) {
            if (group != Features.GROUP_CORE && shown[group]) page.addView(groupRow(group, changed[group]));
        }
        page.addView(divider());
        page.addView(groupRow(Features.GROUP_CORE, changed[Features.GROUP_CORE]));
    }

    void addOnOnlyTopRows(LinearLayout page) {
        int shown = 0;
        for (int group = 0; group < Features.GROUP_COUNT; group++) {
            boolean headed = false;
            for (int feature = 0; feature < Features.COUNT; feature++) {
                if (Features.GROUP[feature] != group || !patched.shown(feature) || !Features.SWITCH[feature] || !matchesFilter(feature, true)) continue;
                if (!headed) {
                    if (shown > 0) page.addView(divider());
                    page.addView(sectionHeader(groupTitle(group)));
                    headed = true;
                }
                page.addView(featureRow(feature));
                shown++;
            }
        }
        if (shown == 0) page.addView(emptyFilterNote());
    }

    /** A way to start tapped on the top's card: its page opens at it, to see what it turns on before it does (S23-13). */
    private void openStart(int preset) {
        startActivity(new Intent(this, SettingsActivity.class).putExtra(EXTRA_SCREEN, STARTS).putExtra(EXTRA_START, preset));
    }

    /** The top's card of the ways to start put off: it folds into a row. */
    private void putOffStarts() {
        Presets.startsOffered(this);
        refreshDirectory();
    }

    /**
     * The ways to start, each as its preset row with all it turns on, to pick another later. Opened from a tile of the
     * top's card, the page starts at that tile's way. Turning one on here folds the top's card into a row.
     */
    private void showStarts() {
        boolean first = scroll == null;
        LinearLayout page = newPage();
        page.addView(bar(text("始め方を選ぶ", "Ways to start")));
        TextView about = label(text("それぞれ、オンになる機能を書いています。「まとめてオンにする」を押すまで何も変わらず、オフにするものはありません。いくつ選んでもかまいません。",
                "Each says what it turns on. Nothing changes until you tap “Turn them all on”, and nothing is turned off. You can pick more than one."),
                TwitchStyle.BODY, palette.secondary);
        if (patched.skippedCount() == 0) about.append("\n" + Health.allIn(patched, japanese));
        about.setPadding(dp(18), dp(4), dp(18), dp(8));
        page.addView(about);
        int start = getIntent().getIntExtra(EXTRA_START, -1);
        for (int preset : Features.START_PRESETS) {
            if (Presets.features(patched, preset) == 0) continue;
            View row = presetRow(preset, () -> {
                Presets.startsOffered(this);
                showStarts();
            });
            page.addView(row);
            if (first && preset == start) scrollAfterLayout(row::getTop);
        }
    }

    /**
     * A check of the newest version ended: the top of the settings shows what it found, when that changed. Not while
     * a note with Undo shows (a way to start just picked): drawing the top anew would take the note with it, so what
     * the check found shows the next time the top is drawn.
     */
    private void heard() {
        if (!isFinishing() && (snack == null || snack.getParent() == null) && !Objects.equals(shownNewer, Update.newer(this))) refreshDirectory();
    }

    private void refreshDirectory() {
        if (directoryRows == null) showTop();
        else {
            directoryRows.removeAllViews();
            directoryContent(directoryRows, false);
        }
    }

    /** Every feature's health, the worst first: errors, left out on this Twitch, working, off. */
    private void showHealth() {
        LinearLayout page = newPage();
        page.addView(bar(text("機能の健康診断", "Feature health")));
        TextView about = label(text("各機能が、この端末でいま効いているかです。パッチを当てたときの記録、起動してから自己修復が止めたもの、スイッチの状態から出しています。",
                "Whether each feature works on this phone now, from what patching recorded, what self-repair stopped since the app started, and your switches."),
                TwitchStyle.BODY, palette.secondary);
        about.setPadding(dp(18), dp(4), dp(18), dp(8));
        page.addView(about);
        String[] headers = {text("エラーが出た機能", "Hit an error"), text("この版の Twitch（" + patched.twitchVersion() + "）で使えない機能", "Not available on Twitch " + patched.twitchVersion()),
                text("効いている機能", "Working"), text("オフの機能", "Off")};
        for (int state = 0; state < Health.STATES; state++) {
            LinearLayout section = vertical();
            for (int feature = 0; feature < Features.COUNT; feature++) if (Health.of(patched, feature) == state) section.addView(healthRow(feature, state, dp(18)));
            if (section.getChildCount() == 0) continue;
            page.addView(sectionHeader(headers[state]));
            page.addView(section);
        }
    }

    /** The notification check: each step a notification takes to this phone, and a tap to the Android setting that stops it. */
    private void showNotifications() {
        LinearLayout page = newPage();
        page.addView(bar(text("通知の診断", "Notification check")));
        TextView about = label(text("Twitch の通知がこの端末に届くまでの各段階です。止めているものを押すと、元に戻す Android の設定を開きます。設定から戻ると読み直します。",
                "Each step Twitch's notifications take to this phone. Tap what stops them to open the Android setting that turns it back on; coming back reads them again."),
                TwitchStyle.BODY, palette.secondary);
        about.setPadding(dp(18), dp(4), dp(18), dp(8));
        page.addView(about);
        page.addView(notifications(true));
    }

    private void notificationDetails(LinearLayout page, NotificationCheck.Result state) {
        for (NotificationCheck.Line line : state.lines) page.addView(checkLine(line));
        // Twitch's own kinds, each with its Android switch: the unwanted ones go while the rest stay.
        page.addView(divider());
        page.addView(sectionHeader(text("Twitch の通知の種類", "Twitch's kinds of notifications")));
        TextView sorted = label(text("Twitch は通知をこの種類に分けて出します。要らない種類だけを Android でオフにできます。フォローしていないチャンネルの通知は「おすすめのコンテンツ」です。",
                "Twitch sorts its notifications into these kinds, and Android turns each off on its own. Channels you don't follow come as “Recommended Content”."),
                TwitchStyle.BODY, palette.secondary);
        sorted.setPadding(dp(18), dp(2), dp(18), dp(4));
        page.addView(sorted);
        for (NotificationCheck.Line kind : state.kinds) {
            String action = NotificationCheck.unwanted(kind) ? text("オフにする", "Turn off") : kind.fix == NotificationCheck.NONE ? null : text("開く", "Open");
            View row = dotRow(kind.state, kind.title, kind.detail, action);
            if (kind.fix != NotificationCheck.NONE) row.setOnClickListener(v -> NotificationCheck.open(this, kind));
            page.addView(row);
        }
    }

    /** Some custom fonts leave triangle characters blank. Use the same drawing as a choice. */
    private ImageView sectionArrow(LinearLayout parent) {
        ImageView arrow = new ImageView(this);
        arrow.setImageDrawable(new Glyph(Glyph.DROP, palette.secondary));
        arrow.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        LinearLayout.LayoutParams size = new LinearLayout.LayoutParams(dp(22), dp(22));
        size.setMarginStart(dp(4));
        parent.addView(arrow, size);
        return arrow;
    }

    private View sectionCard(Sections section, List<Integer> visible) {
        int key = section.features[0];
        boolean open = key == expandedSection;
        LinearLayout card = panel(true);
        card.setTag(section);
        LinearLayout head = horizontal(dp(16), dp(10));
        head.setMinimumHeight(dp(open ? 52 : 72));
        LinearLayout words = vertical();
        String title = text(section.ja, section.en);
        words.addView(strong(title, 15, open ? palette.accent : palette.text));
        if (!open && !onOnly && visible.size() == section.features.length) {
            words.addView(label(text(section.hintJa, section.hintEn), 12, palette.secondary));
        }
        head.addView(words, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        int n = visible.size();
        String count = n + text("項目", n == 1 ? " item" : " items");
        head.addView(strong(count, 12, palette.secondary));
        sectionArrow(head).setRotation(open ? 180 : 0);
        head.setContentDescription(title + ", " + count + (open ? text("、閉じる", ", collapse") : text("、開く", ", expand")));
        ripple(head);
        head.setOnClickListener(v -> {
            expandedSection = open ? -1 : key;
            showGroup(activeGroup);
            if (!open) {
                LinearLayout owner = page;
                scrollAfterLayout(() -> anchorScrollY(owner.findViewWithTag(section).getTop(), owner.getPaddingTop()));
            }
        });
        card.addView(head);
        if (open) {
            card.addView(divider());
            for (int feature : visible) card.addView(featureRow(feature));
        }
        return card;
    }

    void showGroup(int group) {
        int directoryY = directory == null ? 0 : directory.getScrollY();
        boolean hadBand = band != null;
        Sections[] sections = Sections.of(group);
        if (activeGroup != group) {
            expandedSection = -1;
            previewCollapsed = sections != null;
        }
        activeGroup = group;
        int focused = getIntent().getIntExtra(EXTRA_FEATURE, -1);
        getIntent().removeExtra(EXTRA_FEATURE);
        PreviewFrame pinned = preview(group);
        boolean hasSwitches = hasSwitches(group);
        LinearLayout page = pinned == null ? newPage() : newPage(bar(groupTitle(group)), pinned, () -> showGroup(group));
        focusFeature = focused;
        if (pinned == null) {
            page.addView(bar(groupTitle(group)));
            if (hasSwitches) page.addView(controlStrip(() -> showGroup(group), null));
        }
        if (wide()) splitDirectory(directoryY);
        if (hadBand) restartBand();
        int shownSwitches = 0;
        if (sections == null) {
            for (int feature = 0; feature < Features.COUNT; feature++) {
                if (Features.GROUP[feature] == group && patched.shown(feature) && Features.SWITCH[feature] && matchesFilter(feature, onOnly)) {
                    page.addView(featureRow(feature));
                    shownSwitches++;
                }
            }
        } else {
            for (Sections section : sections) {
                for (int feature : section.features) {
                    if (feature == focused || feature == scrollAnchorFeature) expandedSection = section.features[0];
                }
            }
            for (Sections section : sections) {
                List<Integer> visible = new ArrayList<>();
                for (int feature : section.features) {
                    if (!patched.shown(feature) || !matchesFilter(feature, onOnly)) continue;
                    visible.add(feature);
                }
                if (!visible.isEmpty()) page.addView(sectionCard(section, visible));
                shownSwitches += visible.size();
            }
        }
        if (!onOnly) {
            for (int preset = 0; preset < Features.PRESET_COUNT; preset++) {
                if (Features.PRESET_GROUP[preset] == group && Presets.features(patched, preset) > 0) page.addView(presetRow(preset, () -> showGroup(group)));
            }
        }
        scrollAnchorFeature = -1;
        if (onOnly && hasSwitches && shownSwitches == 0) page.addView(emptyFilterNote());
        if (group != Features.GROUP_CORE) return;
        page.addView(divider());
        page.addView(sectionHeader(text("パッチを当てたときに入れたもの", "Set when patching")));
        TextView set = label(text("Morphe でパッチを当てるときに選ぶもので、ここでは変えられません。", "Chosen in Morphe when patching; they can't be changed here."),
                TwitchStyle.BODY, palette.secondary);
        set.setPadding(dp(18), dp(2), dp(18), dp(4));
        page.addView(set);
        for (int feature = 0; feature < Features.COUNT; feature++) {
            if (patched.shown(feature) && !Features.SWITCH[feature] && !Features.INTERNAL[feature]) page.addView(patchRow(feature));
        }
        page.addView(divider());
        page.addView(sectionHeader(text("設定の管理", "Your settings")));
        page.addView(pauseRow());
        page.addView(actionRow(text("設定を書き出す", "Export settings"), text("設定と一覧には個人メモも含まれます。API キー、プロキシのアドレス、チャンネル別の設定、お気に入りのエモートは含みません。",
                "Includes settings and lists, including personal notes. Excludes API keys, proxy addresses, per-channel settings and favorite emotes."),
                v -> pickDocument(EXPORT, "application/json", "violatv-settings.json")));
        page.addView(actionRow(text("設定を読み込む", "Import settings"), text("書き出したファイルから設定を戻します。", "Restores the settings from an exported file."),
                v -> pickDocument(IMPORT, "*/*", "violatv-settings.json")));
        // In the colour of what changes everything at once, unlike the rows around it (DESIGN-10).
        page.addView(actionRow(text("すべて既定に戻す", "Reset everything"), text("すべてのスイッチ・選択・チェック・一覧を、最初の状態に戻します。", "Every switch, choice, check and list back to how it started."),
                v -> askReset(), palette.alertAction));
        page.addView(divider());
        page.addView(sectionHeader(text("通信と記録", "Connections and log")));
        page.addView(actionRow(text("通信先の一覧", "Where ViolaTV connects"), text("機能ごとに、Twitch のほかにつなぐ先とその理由を見られます。", "Each feature's hosts besides Twitch, and why."),
                v -> openScreen(DESTINATIONS)));
        page.addView(actionRow(text("ViolaTV の記録", "ViolaTV's log"), text("起動したときと、止まった機能の記録です。", "Each start, and each feature that stopped."), v -> openScreen(LOG)));
        View save = actionRow(text("詳しい記録を保存", "Save the detailed log"), text("ファイルにして、不具合の報告に添付できます。", "Saves it as a file, to attach to a problem report."),
                v -> pickDocument(TRACE, "text/plain",
                        "violatv-log-" + new SimpleDateFormat("yyyyMMdd-HHmm", Locale.ROOT).format(new Date()) + ".txt"));
        save.setVisibility(Trace.lines().isEmpty() ? View.GONE : View.VISIBLE);
        page.addView(traceRow(save));
        page.addView(save);
        page.addView(actionRow(text("不具合を報告", "Report a problem"), text("版・設定・記録をまとめた文を、選んだアプリで送ります。アカウント・チャンネル・入力した言葉は含みません。",
                "Sends the versions, settings and log as text with the app you pick. No account, channel or typed words."), v -> report(Report.stopped())));
        page.addView(actionRow(text("アプリを再起動", "Restart the app"), text("再起動で反映する設定を、今すぐ反映します。", "Applies the settings that need a restart now."),
                restart));
        page.addView(divider());
        page.addView(sectionHeader(text("この起動の様子", "This session")));
        StringBuilder stopped = new StringBuilder();
        for (int feature = 0; feature < Features.COUNT; feature++) {
            if (Guard.failed(feature)) stopped.append(stopped.length() == 0 ? "" : "、").append(title(feature));
        }
        page.addView(infoRow(page, text("止まった機能", "Stopped features"), stopped.length() == 0 ? text("ありません", "None") : stopped.toString()));
        // The count the health card adds up to, and apart from it the plumbing, which has no row anywhere (DESIGN-8).
        int plumbing = 0;
        for (int feature = 0; feature < Features.COUNT; feature++) plumbing += patched.applied(feature) && Features.INTERNAL[feature] ? 1 : 0;
        int listed = patched.appliedCount() - plumbing;
        page.addView(infoRow(page, text("当てた機能", "Patched features"), text(listed + " 個（ほかに、裏で働く部品が " + plumbing + " 個）",
                listed + " (and " + plumbing + " working behind the others)")));
        page.addView(infoRow(page, text("ViolaTV の版", "ViolaTV version"), Features.VERSION));
    }

    private boolean addingFavorite() {
        return ADD_FAVORITE.equals(getIntent().getStringExtra(EXTRA_SCREEN));
    }

    void showSearch() {
        activeGroup = -1;
        LinearLayout results = newPage();
        root.removeView(scroll);
        LinearLayout frame = vertical();
        EditText field = new EditText(this);
        frame.addView(searchBar(field));
        Runnable search = () -> {
            if (page != results) return;
            scroll.scrollTo(0, 0);
            found(results, normalize(query));
        };
        if (addingFavorite()) frame.addView(sectionHeader(text("追加する設定", "Add a setting")));
        else frame.addView(controlStrip(() -> {
            searchLimit = BATCH;
            field.removeCallbacks(search);
            search.run();
        }, null));
        frame.addView(scroll, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1));
        root.addView(frame);
        field.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) { }
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) { }
            @Override public void afterTextChanged(Editable s) {
                query = s.toString();
                searchLimit = BATCH;
                field.removeCallbacks(search);
                field.postDelayed(search, 100);
            }
        });
        found(results, normalize(query));
        field.requestFocus();
    }

    /**
     * The preview pinned on [group]'s page, or null for a group without one. On the Playback page, CaptionPreview pins
     * once Live Captions is turned on so scrolling its 14 styling options updates the preview live (and on wide 2-pane
     * screens PlayerPreview also pins when Hide player buttons is on, while staying inline on phone portrait: DESIGN-11).
     */
    PreviewFrame preview(int group) {
        if (group == Features.GROUP[Features.CHAT_LOOK]) return new ChatPreview(this, palette, style, japanese);
        if (group == Features.GROUP[Features.DANMAKU_CHAT]) return new DanmakuPreview(this, palette, style, japanese);
        if (group == Features.GROUP[Features.INTERFACE_AMOLED]) return new HomePreview(this, palette, style, japanese,
                patched.applied(Features.INTERFACE_NOCTURNE));
        if (group == Features.GROUP[Features.INTERFACE_NOCTURNE]) return new NocturnePreview(this, palette, style, japanese);
        if (group == Features.GROUP[Features.PLAYBACK_LIVE_CAPTIONS]) {
            if (patched != null && patched.applied(Features.PLAYBACK_LIVE_CAPTIONS) && Settings.switched(Features.PLAYBACK_LIVE_CAPTIONS)) {
                return new CaptionPreview(this, palette, style, japanese);
            }
            int mode = previewLayoutMode(getResources().getConfiguration());
            if (mode == PREVIEW_TWO_PANE && patched != null && patched.applied(Features.PLAYBACK_HIDE_BUTTONS)
                    && Settings.switched(Features.PLAYBACK_HIDE_BUTTONS)) {
                return new PlayerPreview(this, palette, style, japanese);
            }
        }
        return null;
    }

    /** Redraws the preview, the preset rows and the band of a restart after a change. */
    private void changed() {
        if (preview != null) preview.invalidate();
        for (Runnable row : presetRows) row.run();
        restartBand();
    }

    private void showDestinations() {
        LinearLayout page = newPage();
        page.addView(bar(text("通信先の一覧", "Where ViolaTV connects")));
        TextView about = label(text("Twitch のほかに、ViolaTV がつなぐ先です。機能がオフのあいだは、つなぎません。", "The hosts ViolaTV connects to besides Twitch. A feature that is off doesn't."),
                TwitchStyle.BODY, palette.secondary);
        about.setPadding(dp(18), dp(4), dp(18), dp(8));
        page.addView(about);
        for (int i = 0; i < Features.DESTINATION_HOST.length; i++) {
            int feature = Features.DESTINATION_FEATURE[i];
            if (patched.shown(feature)) page.addView(destinationRow(i, feature));
        }
    }

    private View destinationRow(int destination, int feature) {
        LinearLayout row = vertical();
        row.setPadding(dp(18), dp(10), dp(18), dp(10));
        row.addView(strong(Features.DESTINATION_HOST[destination], TwitchStyle.TITLE, palette.text));
        row.addView(label(japanese ? Features.DESTINATION_PURPOSE_JA[destination] : Features.DESTINATION_PURPOSE_EN[destination], TwitchStyle.BODY, palette.secondary));
        boolean on = Settings.working(feature) && patched.applied(feature);
        row.addView(label(quoted(title(feature)) + (on ? text("：オン", ": on") : text("：オフ", ": off")), TwitchStyle.BODY, on ? palette.accent : palette.faint));
        return row;
    }

    private void showLog() {
        LinearLayout page = newPage();
        page.addView(bar(text("ViolaTV の記録", "ViolaTV's log")));
        List<String> lines = Journal.lines();
        page.addView(actionRow(text("コピー", "Copy"), text("記録を文字としてコピーします。", "Copies the log as text."), v -> copy(String.join("\n", lines), false)));
        page.addView(actionRow(text("記録を消す", "Clear the log"), text("ここに出ている記録と、詳しい記録を消します。", "Clears the lines shown here and the detailed log."),
                v -> clearLog()));
        TextView shown = label(lines.isEmpty() ? text("記録はまだありません。", "Nothing yet.") : String.join("\n", lines), 12, palette.secondary);
        shown.setTypeface(Typeface.MONOSPACE);
        shown.setTextIsSelectable(true);
        shown.setPadding(dp(18), dp(8), dp(18), dp(8));
        page.addView(shown);
    }

    private void clearLog() {
        Journal.clear();
        Trace.clear();
        showLog();
    }

    /** Copies [value]; [github] says the bug form opened, where the copy is there to paste if the log was cut. */
    private void copy(String value, boolean github) {
        ((ClipboardManager) getSystemService(CLIPBOARD_SERVICE)).setPrimaryClip(ClipData.newPlainText("ViolaTV", value));
        confirm(github ? text("報告の全文もコピーしました。記録が途中で切れていたら貼り付けてください。", "The whole report is copied too, to paste if the log was cut.")
                : text("コピーしました", "Copied"), null, false);
    }

    /**
     * A report of a problem, about feature [about] (-1 for none): on GitHub, the bug form opens filled in (and the whole text is copied, in case the
     * log was cut to fit); or the text goes to another app, or to the clipboard.
     */
    private void report(int about) {
        String device = Report.device(this);
        String traced = Trace.lines().isEmpty() ? "" : text("詳しい記録は「詳しい記録を保存」でファイルにして、報告に添付できます。",
                " The detailed log can be saved with “Save the detailed log” and attached to the report.");
        String whole = Report.text(getPackageName(), device, patched, Journal.lines());
        String issue = Report.issue(getPackageName(), device, patched, Journal.lines(), about);
        DialogStyle.apply(new AlertDialog.Builder(this, dialogTheme())
                .setTitle(text("不具合を報告", "Report a problem"))
                .setMessage(text("版・設定・ViolaTV の記録をまとめて送ります。アカウント・チャンネル・入力した言葉は含みません。GitHub では、送る前に中身を確かめて書き足せます。",
                        "Sends the versions, your settings and ViolaTV's log, with no account, channel or typed words. On GitHub you can read it and add to it before sending.") + traced)
                .setPositiveButton("GitHub", (dialog, which) -> copy(whole, Report.open(this, issue)))
                .setNeutralButton(text("ほかのアプリで送る", "Send another way"), (dialog, which) -> share(whole))
                .setNegativeButton(text("コピー", "Copy"), (dialog, which) -> copy(whole, false))
                .show());
    }

    private void share(String report) {
        Intent send = new Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_SUBJECT, "ViolaTV report").putExtra(Intent.EXTRA_TEXT, report);
        startActivity(Intent.createChooser(send, text("不具合の報告を送る", "Send the report")));
    }

    private int dialogTheme() {
        return palette.dark ? android.R.style.Theme_DeviceDefault_Dialog_Alert : android.R.style.Theme_DeviceDefault_Light_Dialog_Alert;
    }

    private int stoppedCount() {
        int stopped = 0;
        for (int feature = 0; feature < Features.COUNT; feature++) stopped += Guard.failed(feature) ? 1 : 0;
        return stopped;
    }

    private boolean transferInProgress() {
        if (busy == null) return false;
        Toast.makeText(getApplicationContext(), text("設定の処理中です。終わってからもう一度お試しください。",
                "Wait for the current operation to finish, then try again."), Toast.LENGTH_SHORT).show();
        return true;
    }

    /** A provider can create the destination before we receive the result. Check before opening the picker. */
    void pickDocument(int request, String type, String name) {
        if (transferInProgress()) return;
        String action = request == IMPORT ? Intent.ACTION_OPEN_DOCUMENT : Intent.ACTION_CREATE_DOCUMENT;
        Intent document = new Intent(action).addCategory(Intent.CATEGORY_OPENABLE).setType(type).putExtra(Intent.EXTRA_TITLE, name);
        startActivityForResult(document, request);
    }

    @Override
    protected void onActivityResult(int request, int result, Intent data) {
        super.onActivityResult(request, result, data);
        if (request == CATEGORY && result == RESULT_OK && data != null) {
            activeGroup = data.getIntExtra(EXTRA_GROUP, -1);
            expandedSection = data.getIntExtra("expanded_section", -1);
            previewCollapsed = data.getBooleanExtra(STATE_PREVIEW_COLLAPSED, Sections.of(activeGroup) != null);
            // A child first resumed after unfolding has not consumed its deep link in showGroup yet.
            int target = data.getIntExtra(EXTRA_FEATURE, -1);
            if (target >= 0) getIntent().putExtra(EXTRA_FEATURE, target);
            scrollTo = 0;
            scroll = null;
            onOnly = false;
            return;
        }
        Uri file = result == RESULT_OK && data != null ? data.getData() : null;
        if (request == PICK_TEXT || request == PICK_EMOJI) {
            if (file != null) changeFont(request == PICK_EMOJI, file);
            return;
        }
        // After the picker this screen resumes and builds its page again; the result shows on that page.
        if (file != null && (request == TRACE || request == IMPORT || request == EXPORT)) transfer(request, file, null);
    }

    /** Only a weak reference crosses a slow provider call. A write that has opened the file must finish. */
    private static final class Transfer {
        WeakReference<SettingsActivity> screen;
        volatile boolean closed;
        int request;
        boolean saved, failed, done, delivered;
        Backup.Change change;

        // The last successful mutation owns Undo, even if another document fails or is only exported.
        Backup.Change undo;
        int undoRequest;
        long expires;

        void begin(SettingsActivity activity, int request) {
            this.request = request;
            screen = new WeakReference<>(activity);
            saved = failed = done = delivered = false;
            change = null;
        }

        void run(Context app, Uri file, Patched patched, Backup.Change undo) {
            try {
                if (request == TRACE) {
                    saved = Backup.write(app, file,
                            Report.saved(app.getPackageName(), Report.device(app), patched, Journal.lines()).getBytes(StandardCharsets.UTF_8));
                } else if (request == EXPORT) {
                    saved = Backup.save(app, file);
                } else if (request == IMPORT) {
                    String text = Backup.read(app, file);
                    if (!closed) change = Backup.restore(app, text);
                } else if (request == RESET) {
                    change = Backup.reset(app);
                } else {
                    saved = undo.undo(app);
                }
            } catch (RuntimeException error) {
                failed = true;
            }
        }

        void forgetUndo() {
            if (undo != null) undo.forget();
            undo = null;
            expires = 0;
        }

        void close() {
            closed = true;
            // Let an accepted Undo finish writing even if its screen is gone.
            if (done || request != UNDO) forgetUndo();
        }

        void complete() {
            busy = null;
            done = true;
            if (change != null && change.count >= 0) {
                undo = change;
                undoRequest = request;
                expires = SystemClock.elapsedRealtime() + 2 * SNACK_MILLIS;
            } else if (request == UNDO && saved) {
                forgetUndo();
            }
            if (closed) close();
            else deliver(false);
        }

        void deliver(boolean rebuilt) {
            SettingsActivity target = screen.get();
            if (!done || target == null || target.isFinishing() || target.isDestroyed()) return;
            long now = SystemClock.elapsedRealtime();
            if (undo != null && (now >= expires || !undo.available())) forgetUndo();
            if (delivered && undo == null) return;
            target.finished(this, rebuilt, expires - now);
            delivered = true;
        }
    }

    private void transfer(int request, Uri file, Backup.Change undo) {
        if (transferInProgress()) return;
        Transfer job = transfer == null ? new Transfer() : transfer;
        if (job.closed || request == UNDO && (job.screen.get() != this || undo != job.undo
                || !undo.available() || SystemClock.elapsedRealtime() >= job.expires)) return;
        job.begin(this, request);
        busy = transfer = job;
        Context app = getApplicationContext();
        Handler main = handler;
        Patched current = patched;
        FILES.execute(() -> {
            job.run(app, file, current, undo);
            main.post(job::complete);
        });
    }

    private void finished(Transfer job, boolean rebuilt, long remaining) {
        String message;
        if (job.delivered) {
            // Only the remaining Undo belongs on the replacement screen, not a second result notice.
            message = "";
        } else if (job.failed) {
            message = text("設定の処理に失敗しました", "Couldn't finish the settings operation");
        } else if (job.request == TRACE) {
            message = job.saved ? text("保存しました。GitHub の報告に添付してください。", "Saved. Attach it to your report on GitHub.")
                    : text("保存できませんでした", "Couldn't save");
        } else if (job.request == EXPORT) {
            message = job.saved ? text("設定を書き出しました", "Settings exported")
                    : text("書き出せませんでした", "Couldn't export");
        } else if (job.request == UNDO) {
            if (job.saved) {
                if (!rebuilt) {
                    showGroup(Features.GROUP_CORE);
                    restartBand();
                }
                return;
            }
            message = text("変更を元に戻せませんでした", "Couldn't undo this change");
        } else if (job.change.count < 0) {
            message = job.request == RESET ? text("設定を初期化できませんでした", "Couldn't reset settings")
                    : text("このファイルは読み込めませんでした", "Couldn't import this file");
        } else {
            if (!rebuilt) showGroup(Features.GROUP_CORE);
            int count = job.change.count;
            message = job.request == RESET ? text("すべて既定に戻しました", "Everything is back to its default")
                    : text(count + " 項目を読み込みました", count == 1 ? "1 setting imported" : count + " settings imported");
        }
        Backup.Change held = job.undo;
        if (held == null) {
            confirm(message, null, false);
            return;
        }
        if (job.delivered || held != job.change) {
            if (!message.isEmpty()) message += "\n";
            message += job.undoRequest == RESET
                    ? text("直前の初期化を取り消せます", "You can undo the last reset.")
                    : text("直前の読み込みを取り消せます", "You can undo the last import.");
        }
        confirm(message, () -> transfer(UNDO, null, held), true, remaining);
    }

    private void askReset() {
        if (transferInProgress()) return;
        DialogStyle.apply(new AlertDialog.Builder(this, dialogTheme())
                .setTitle(text("すべて既定に戻しますか？", "Reset everything?"))
                .setMessage(text("すべてのスイッチ・選択・チェック・一覧が、最初の状態に戻ります。止めた広告などの累計は残ります。",
                        "Every switch, choice, check and list goes back to how it started. The totals stay."))
                .setNegativeButton(text("やめる", "Cancel"), null)
                .setPositiveButton(text("戻す", "Reset"), (dialog, which) -> reset())
                .show());
    }

    void reset() {
        transfer(RESET, null, null);
    }

    /** Wide windows keep the category list available while the detail and its preview scroll together. */
    private void splitDirectory(int y) {
        View detail = root.getChildAt(0);
        root.removeView(detail);
        LinearLayout panes = horizontal(0, 0);
        directory = new ScrollView(this);
        directory.setDefaultFocusHighlightEnabled(false);
        directoryRows = vertical();
        directoryRows.setPadding(0, 0, 0, dp(24));
        directory.addView(directoryRows);
        directoryContent(directoryRows, false);
        scrollAfterLayout(directory, () -> y);
        panes.addView(directory, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, DIRECTORY_SHARE));
        View line = new View(this);
        line.setBackgroundColor(palette.line);
        panes.addView(line, new LinearLayout.LayoutParams(Math.max(1, dp(1)), ViewGroup.LayoutParams.MATCH_PARENT));
        panes.addView(detail, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1 - DIRECTORY_SHARE));
        root.addView(panes);
    }

    private void selectGroup(int group) {
        selectGroup(group, -1);
    }

    private void selectGroup(int group, int feature) {
        if (directory == null) {
            Intent detail = new Intent(this, SettingsActivity.class);
            detail.putExtra(EXTRA_GROUP, group);
            if (feature >= 0) detail.putExtra(EXTRA_FEATURE, feature);
            startActivityForResult(detail, CATEGORY);
            return;
        }
        onOnly = false;
        scroll = null;
        scrollTo = 0;
        if (feature >= 0) getIntent().putExtra(EXTRA_FEATURE, feature);
        showGroup(group);
    }

    /** A second rebuild can arrive before the first layout has applied the restored position. */
    private int pagePosition() {
        return scroll != null && scroll.isLaidOut() ? scroll.getScrollY() : scrollTo;
    }

    /** A new page, scrolled where the page it replaces was once laid out (built again on a return: S23-5). */
    private LinearLayout newPage() {
        refreshFonts = null;
        scrollTo = scrollAnchorFeature >= 0 ? 0 : pagePosition();
        root.removeAllViews();
        directory = null;
        directoryRows = null;
        scroll = new ScrollView(this);
        // Opened from a keyboard, the page itself takes focus first: Android's default highlight would tint all of it.
        scroll.setDefaultFocusHighlightEnabled(false);
        page = vertical();
        page.setPadding(0, 0, 0, dp(24));
        scroll.addView(page);
        root.addView(scroll);
        int y = scrollTo;
        scrollAfterLayout(() -> y);
        snack = null;
        band = null;
        preview = null;
        presetRows.clear();
        return page;
    }

    /** Scrolls the page to [y] once it is laid out, before it is drawn: a scroll before that stops at a page still empty. */
    private void scrollAfterLayout(java.util.function.IntSupplier y) {
        scrollAfterLayout(scroll, y);
    }

    private static void scrollAfterLayout(ScrollView laidOut, java.util.function.IntSupplier y) {
        laidOut.getViewTreeObserver().addOnGlobalLayoutListener(new android.view.ViewTreeObserver.OnGlobalLayoutListener() {
            @Override
            public void onGlobalLayout() {
                laidOut.getViewTreeObserver().removeOnGlobalLayoutListener(this);
                laidOut.scrollTo(0, y.getAsInt());
            }
        });
    }

    /**
     * Chooses how a group page's live preview is laid out:
     *  - [PREVIEW_INLINE] on short landscape screens (height < 560dp, git-13aad1f-D1),
     *  - [PREVIEW_TWO_PANE] on wide screens (width >= 600dp and height >= 560dp: unfolded Fold7 / tablet),
     *  - [PREVIEW_PINNED_TOP] on phone portrait (width < 600dp and height >= 560dp).
     */
    static int previewLayoutMode(android.content.res.Configuration config) {
        if (config == null || config.screenHeightDp < 560) return PREVIEW_INLINE;
        return config.screenWidthDp >= 600 ? PREVIEW_TWO_PANE : PREVIEW_PINNED_TOP;
    }

    /**
     * A page with a live [pinned] preview:
     *  - pinned above the detail rows to the right of the category list on wide screens,
     *  - pinned above the scroll view with non-relayout scroll folding and a collapse toggle on phone portrait,
     *  - inline inside the scroll view on short phone landscape screens.
     */
    LinearLayout newPage(View bar, PreviewFrame pinned, Runnable onFilterToggle) {
        LinearLayout page = newPage();
        root.removeView(scroll);
        LinearLayout frame = vertical();
        frame.addView(bar);
        preview = pinned;
        int mode = previewLayoutMode(getResources().getConfiguration());
        ScrollView rows = scroll;
        FrameLayout under = new FrameLayout(this);
        under.addView(rows, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        LinearLayout edge = vertical();
        View line = new View(this);
        line.setBackgroundColor(palette.line);
        edge.addView(line, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, Math.max(1, dp(1))));
        View fade = new View(this);
        fade.setBackground(new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM, new int[] {palette.background, palette.background & 0x00FFFFFF}));
        edge.addView(fade, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(20)));
        edge.setAlpha(0);
        if (mode != PREVIEW_INLINE) {
            under.addView(pinned, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.TOP));
            under.addView(edge, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.TOP));
            Runnable sync = () -> syncPinnedPreview(page, rows, pinned, edge);
            frame.addView(controlStrip(onFilterToggle, previewToggleChip(sync)));
            sync.run();
            pinned.addOnLayoutChangeListener((view, left, top, right, bottom, oldLeft, oldTop, oldRight, oldBottom) -> sync.run());
            rows.setOnScrollChangeListener((view, x, y, oldX, oldY) -> sync.run());
        } else {
            frame.addView(controlStrip(onFilterToggle, null));
            page.addView(pinned, 0, matchWidth());
        }
        frame.addView(under, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1));
        root.addView(frame);
        return page;
    }

    void syncPinnedPreview(LinearLayout page, ScrollView rows, PreviewFrame pinned, View edge) {
        if (previewCollapsed) {
            pinned.setVisibility(View.GONE);
            edge.setVisibility(View.GONE);
            if (page.getPaddingTop() != 0) page.setPadding(0, 0, 0, page.getPaddingBottom());
            return;
        }
        pinned.setVisibility(View.VISIBLE);
        edge.setVisibility(View.VISIBLE);
        int open = pinned.open() > 0 ? pinned.open() : pinned.openHeight(getResources().getDisplayMetrics().widthPixels);
        if (page.getPaddingTop() != open) page.setPadding(0, open, 0, page.getPaddingBottom());
        int y = rows.getScrollY();
        pinned.foldFor(y);
        edge.setTranslationY(pinned.shownHeight());
        edge.setAlpha(Math.min(1f, pinned.passedUnder(y) / (float) Math.max(1, dp(12))));
    }

    /** Opens the page of [group] (from the player's danmaku button). */
    public static void openGroup(Context context, int group) {
        context.startActivity(new Intent(context, SettingsActivity.class).putExtra(EXTRA_GROUP, group));
    }

    /** Opens the page holding [feature], scrolled to and highlighting its row. */
    public static void openFeature(Context context, int feature) {
        int group = Features.SWITCH[feature] ? Features.GROUP[feature] : Features.GROUP_CORE;
        Intent intent = new Intent(context, SettingsActivity.class).putExtra(EXTRA_GROUP, group).putExtra(EXTRA_FEATURE, feature);
        if (!(context instanceof Activity)) intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        context.startActivity(intent);
    }

    private void openScreen(String screen) {
        startActivity(new Intent(this, SettingsActivity.class).putExtra(EXTRA_SCREEN, screen));
    }

    // endregion

    // region Rows

    private View bar(String title) {
        LinearLayout bar = horizontal(dp(14), dp(6));
        bar.setMinimumHeight(dp(56));
        if (activeGroup < 0 || !wide()) {
            bar.addView(iconButton("navigation_icon_back", Glyph.BACK, text("戻る", "Back"), v -> finish()));
        }
        TextView name = strong(title, TwitchStyle.BAR, palette.text);
        name.setPadding(dp(12), 0, 0, 0);
        bar.addView(name, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        return bar;
    }

    private View masthead() {
        int skipped = patched.skippedCount();
        boolean paused = Settings.paused();
        int stopped = stoppedCount();
        boolean alert = skipped > 0 || paused || stopped > 0;
        LinearLayout mast = horizontal(dp(16), dp(12));
        if (alert) mast.setBackground(surface(palette.alertTop, 20, palette.alertEdge));
        ImageView mark = new ImageView(this);
        mark.setImageDrawable(new Mark());
        mark.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        mast.addView(mark, new LinearLayout.LayoutParams(dp(32), dp(32)));
        LinearLayout words = vertical();
        words.setPadding(dp(10), 0, dp(4), 0);
        words.addView(strong("ViolaTV", 22, palette.text));
        if (alert) words.addView(label(stopped > 0 ? text(stopped + " つの機能がエラーで止まりました。アプリを起動し直すと戻ります。", stopped + " feature(s) stopped after an error. Restarting the app brings them back.")
                : paused ? text("一時停止中です。スイッチはそのままで、どの機能も止まっています。", "Paused. Every feature is stopped; the switches keep their values.")
                : text("この版の Twitch では " + skipped + " つの機能が使えません。ほかはすべて動いています。",
                       skipped + " feature(s) do not work on this Twitch version. Everything else works."),
                TwitchStyle.BODY, palette.alertText));
        TextView why = strong(stopped > 0 ? text("報告する", "Report it") : text("理由を見る", "See why"), TwitchStyle.BODY, palette.alertAction);
        why.setPadding(0, dp(6), 0, 0);
        why.setVisibility(stopped > 0 || alert && !paused ? View.VISIBLE : View.GONE);
        words.addView(why);
        if (alert) mast.setOnClickListener(v -> {
            // Stopped features go straight to a report; left out ones to the health list, which says why for each.
            if (stopped > 0) report(Report.stopped());
            else if (patched.firstSkipped() >= 0) openScreen(HEALTH);
        });
        mast.addView(words, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        LinearLayout.LayoutParams margins = matchWidth();
        if (!alert) {
            mast.setPadding(dp(6), dp(4), 0, 0);
            mast.addView(iconButton("ic_info", Features.ICON_INFO, groupTitle(Features.GROUP_CORE),
                    v -> selectGroup(Features.GROUP_CORE)));
        }
        margins.setMargins(dp(16), dp(8), dp(16), dp(2));
        mast.setLayoutParams(margins);
        return mast;
    }

    /**
     * The features' health at a glance: how many work, are off, were left out and hit an error, each with its colour; a
     * line naming the working ones that go without a part on this Twitch; under it the red and yellow ones, up to
     * [INLINE], each with why and a report. A tap opens the whole list.
     */
    private View healthCard() {
        LinearLayout card = vertical();
        card.setPadding(dp(16), dp(4), dp(16), dp(12));
        ripple(card);
        LinearLayout head = horizontal(0, dp(4));
        head.addView(strong(text("機能の健康診断", "Feature health"), 15, palette.text), new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        head.addView(strong(text("すべて見る", "See all"), TwitchStyle.BODY, palette.accent));
        card.addView(head);
        card.addView(label(tally(Health.counts(patched)), TwitchStyle.BODY, palette.secondary));
        // The working ones that go without a part this Twitch lacks (Q11c-3): green in the list, so one line names them here.
        StringBuilder partly = new StringBuilder();
        for (int feature = 0; feature < Features.COUNT; feature++) {
            if (Health.partly(patched, feature)) partly.append(partly.length() == 0 ? "" : text("、", ", ")).append(title(feature));
        }
        if (partly.length() > 0) card.addView(label(text("一部が使えない：", "Partly working: ") + partly, TwitchStyle.BODY, palette.secondary));
        int listed = 0;
        for (int state = Health.STOPPED; state <= Health.LEFT_OUT; state++) {
            for (int feature = 0; feature < Features.COUNT; feature++) if (Health.of(patched, feature) == state && listed++ < INLINE) card.addView(healthRow(feature, state, 0));
        }
        if (listed > INLINE) card.addView(label(text("ほかに " + (listed - INLINE) + " 件", (listed - INLINE) + " more"), TwitchStyle.BODY, palette.faint));
        card.setOnClickListener(v -> openScreen(HEALTH));
        return card;
    }

    /** "● 52 working   ● 14 off   ● 1 left out": the count of each state that has one (working always), each dot in its colour. */
    private CharSequence tally(int[] counts) {
        String[] names = japanese ? new String[] {"エラー ", "使えない ", "効いている ", "オフ "} : new String[] {" error", " not available", " working", " off"};
        SpannableStringBuilder line = new SpannableStringBuilder();
        for (int state : new int[] {Health.WORKING, Health.OFF, Health.LEFT_OUT, Health.STOPPED}) {
            if (counts[state] == 0 && state != Health.WORKING) continue;
            if (line.length() > 0) line.append("   ");
            line.append("●", new ForegroundColorSpan(palette.health[state]), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            line.append(japanese ? " " + names[state] + counts[state] : " " + counts[state] + names[state]);
        }
        return line;
    }

    /**
     * One feature of the health list: its colour, name and group, and for red and yellow why and a report a tap away;
     * a tap on the row opens the feature's page. [side] pads the row where no card does.
     */
    private View healthRow(int feature, int state, int side) {
        LinearLayout row = horizontal(side, dp(8));
        row.setGravity(Gravity.TOP);
        TextView dot = label("●", TwitchStyle.TITLE, palette.health[state]);
        dot.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        row.addView(dot);
        LinearLayout words = vertical();
        words.setPadding(dp(10), 0, dp(8), 0);
        words.addView(strong(title(feature), TwitchStyle.TITLE, palette.text));
        String why = Health.why(patched, feature, japanese);
        String[] states = {text("エラー", "Error"), text("使えない", "Not available"), text("効いている", "Working"), text("オフ", "Off")};
        String where = states[state] + " · " + groupTitle(Features.GROUP[feature]);
        words.addView(label(why == null ? where : where + "\n" + why, TwitchStyle.BODY, palette.secondary));
        row.addView(words, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        TextView report = strong(text("報告する", "Report"), TwitchStyle.BODY, palette.alertAction);
        report.setPadding(dp(8), 0, 0, 0);
        report.setMinHeight(dp(48));
        report.setGravity(Gravity.CENTER_VERTICAL);
        report.setOnClickListener(v -> report(feature));
        report.setVisibility(why == null ? View.GONE : View.VISIBLE);
        row.addView(report);
        // Plumbing has no page of its own to open.
        if (!Features.INTERNAL[feature]) row.setOnClickListener(v -> openFeature(this, feature));
        return row;
    }

    /** "Notifications" on the first page: the worst step's colour and what stops them, if anything; a tap opens the check. */
    View notifications(boolean details) {
        if (diagnostic != null) diagnostic.cancel(true);
        LinearLayout rows = vertical();
        rows.addView(dotRow(NotificationCheck.NOTE, text("通知", "Notifications"), text("確認中…", "Checking…"), null));
        if (!details) rows.setOnClickListener(v -> openScreen(NOTIFICATIONS));
        WeakReference<LinearLayout> target = new WeakReference<>(rows);
        boolean fix = patched.applied(Features.FIX_PUSH_NOTIFICATIONS);
        boolean ja = japanese;
        diagnostic = background(app -> NotificationCheck.check(app, fix, ja), (screen, state) -> {
            LinearLayout here = target.get();
            // A fast read can finish before the first window attachment. Only a replaced page is stale.
            if (here == null || here.getParent() == null
                    || (here.getParent() != screen.page && here.getParent() != screen.directoryRows)) return;
            here.removeAllViews();
            if (details) screen.notificationDetails(here, state);
            else here.addView(screen.dotRow(NotificationCheck.worst(state.lines), screen.text("通知", "Notifications"),
                    NotificationCheck.summary(state.lines, ja), null));
        });
        return rows;
    }

    /** Storage providers may block. A pending operation owns only the application and a weak reference to its screen. */
    private <T> Future<?> background(Function<Context, T> work, BiConsumer<SettingsActivity, T> display) {
        Context app = getApplicationContext();
        Handler main = handler;
        WeakReference<SettingsActivity> owner = new WeakReference<>(this);
        return FILES.submit(() -> {
            T result = work.apply(app);
            if (Thread.currentThread().isInterrupted()) return;
            main.post(() -> {
                SettingsActivity screen = owner.get();
                if (screen != null && !screen.isFinishing() && !screen.isDestroyed()) display.accept(screen, result);
            });
        });
    }

    /** One step of the notification check; a tap opens its fix: an Android setting, or a report about the push fix. */
    private View checkLine(NotificationCheck.Line line) {
        String action = line.fix == NotificationCheck.REPORT ? text("報告する", "Report")
                : line.fix == NotificationCheck.NONE ? null : line.state <= NotificationCheck.WARN ? text("直す", "Fix") : text("開く", "Open");
        View row = dotRow(line.state, line.title, line.detail, action);
        if (line.fix == NotificationCheck.REPORT) row.setOnClickListener(v -> report(Features.FIX_PUSH_NOTIFICATIONS));
        else if (line.fix != NotificationCheck.NONE) row.setOnClickListener(v -> NotificationCheck.open(this, line));
        return row;
    }

    /** A row of a coloured dot (Health's colours), [title], [detail] under it and, when not null, [action] at its end. */
    private View dotRow(int state, String title, String detail, String action) {
        LinearLayout row = horizontal(dp(18), dp(8));
        row.setGravity(Gravity.TOP);
        TextView dot = label("●", TwitchStyle.TITLE, palette.health[state]);
        dot.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        row.addView(dot);
        LinearLayout words = vertical();
        words.setPadding(dp(10), 0, dp(8), 0);
        words.addView(strong(title, TwitchStyle.TITLE, palette.text));
        words.addView(label(detail, TwitchStyle.BODY, palette.secondary));
        row.addView(words, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        if (action != null) row.addView(strong(action, TwitchStyle.BODY, state <= NotificationCheck.WARN ? palette.alertAction : palette.accent));
        return row;
    }

    /** The quiet line of a newer ViolaTV: which, and how to get it; a tap opens what's new on GitHub. */
    private View newVersionRow(String newer) {
        LinearLayout row = horizontal(dp(18), dp(8));
        row.setGravity(Gravity.TOP);
        TextView dot = label("●", TwitchStyle.TITLE, palette.accent);
        dot.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        row.addView(dot);
        LinearLayout words = vertical();
        words.setPadding(dp(10), 0, 0, 0);
        words.addView(strong(text("ViolaTV " + newer + " が出ています", "ViolaTV " + newer + " is out"), TwitchStyle.TITLE, palette.text));
        words.addView(label(text("今は " + Features.VERSION + " です。Morphe Manager でパッチを当て直すと新しくなります。押すと変更点を開きます。",
                "You have " + Features.VERSION + ". Patch Twitch again in Morphe Manager to get it. Tap for what's new."), TwitchStyle.BODY, palette.secondary));
        row.addView(words, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        row.setOnClickListener(v -> Report.open(this, Update.RELEASES));
        return row;
    }

    private View groupRow(int group, int changed) {
        LinearLayout row = horizontal(dp(10), dp(8));
        row.setMinimumHeight(dp(60));
        LinearLayout.LayoutParams inset = matchWidth();
        inset.setMargins(dp(10), 0, dp(10), 0);
        row.setLayoutParams(inset);
        ImageView tile = new ImageView(this);
        int hue = Features.GROUP_HUE[group];
        GradientDrawable back = new GradientDrawable();
        back.setColor(palette.hueTile(hue));
        back.setCornerRadius(dp(9));
        tile.setBackground(back);
        tile.setImageDrawable(new Glyph(Features.GROUP_ICON[group], palette.hueInk(hue)));
        tile.setPadding(dp(8), dp(8), dp(8), dp(8));
        row.addView(tile, new LinearLayout.LayoutParams(dp(34), dp(34)));
        LinearLayout words = vertical();
        words.setPadding(dp(14), 0, dp(8), 0);
        words.addView(strong(groupTitle(group), 15, group == activeGroup ? palette.accent : palette.text));
        words.addView(label(japanese ? Features.GROUP_SUMMARY_JA[group] : Features.GROUP_SUMMARY_EN[group], 12, palette.secondary));
        row.addView(words, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        int unavailable = patched.skippedIn(group);
        String state = unavailable > 0 ? text(unavailable + " つ使えません", unavailable + " not available")
                : changed > 0 ? text(changed + " 項目変更", changed + " changed") : "";
        if (!state.isEmpty()) words.addView(label(state, TwitchStyle.BODY, unavailable > 0 ? palette.alertAction : palette.accent));
        row.addView(chevron());
        ripple(row);
        if (group == activeGroup) {
            row.setSelected(true);
            row.setBackground(surface(palette.selected, 18, palette.selected));
        }
        row.setOnClickListener(v -> selectGroup(group));
        return row;
    }

    private void ripple(View view) {
        GradientDrawable mask = new GradientDrawable();
        mask.setColor(0xffffffff);
        mask.setCornerRadius(dp(14));
        view.setForeground(new RippleDrawable(ColorStateList.valueOf(0x228f67eb), null, mask));
    }

    private GradientDrawable surface(int color, int radius, int rim) {
        GradientDrawable back = new GradientDrawable();
        back.setCornerRadius(dp(radius));
        back.setColor(color);
        back.setStroke(Math.max(1, dp(1)), rim);
        return back;
    }

    private LinearLayout panel(boolean raised) {
        LinearLayout panel = vertical();
        if (raised) panel.setBackground(surface(palette.stage, 18, palette.stageEdge));
        LinearLayout.LayoutParams place = matchWidth();
        place.setMargins(dp(12), dp(4), dp(12), dp(4));
        panel.setLayoutParams(place);
        return panel;
    }

    View featureRow(int feature) {
        boolean available = !patched.skipped(feature);
        LinearLayout block = panel(false);
        if (feature == focusFeature || feature == scrollAnchorFeature) {
            if (feature == focusFeature) block.setBackground(surface(palette.selected, 18, palette.selected));
            // A feature inside a section is relative to the card, not the scrolling page.
            LinearLayout owner = page;
            scrollAfterLayout(() -> {
                android.graphics.Rect position = new android.graphics.Rect();
                owner.offsetDescendantRectToMyCoords(block, position);
                return anchorScrollY(position.top, owner.getPaddingTop());
            });
        }
        LinearLayout row = vertical();
        row.setPadding(dp(8), dp(2), dp(8), dp(6));
        ripple(row);
        block.addView(row);
        LinearLayout heading = horizontal(0, 0);
        heading.setMinimumHeight(dp(48));
        row.addView(heading);
        String featureTitle = shortTitle(feature, japanese);
        String summary = available ? subtitle(feature) : Health.why(patched, feature, japanese);
        heading.addView(strong(featureTitle, TwitchStyle.TITLE, available ? palette.text : palette.secondary),
                new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        if (!summary.isEmpty()) row.addView(label(summary, available ? 12 : 13, palette.secondary));
        if (Features.NEEDS_RESTART[feature] && available) row.addView(restartTag());
        if (Health.of(patched, feature) == Health.STOPPED) row.addView(label(Health.why(patched, feature, japanese), TwitchStyle.BODY, palette.alertAction));
        String extraDetails = available ? detailsText(feature, japanese, true) : "";
        TextView detailsBody = null;
        if (!extraDetails.isEmpty()) {
            boolean startOpen = searchMatchesCollapsedDetails(featureTitle + " " + summary, extraDetails, activeSearchNeedle);
            detailsBody = label(extraDetails, TwitchStyle.BODY, palette.secondary);
            detailsBody.setPadding(dp(18), 0, dp(18), dp(10));
            detailsBody.setVisibility(startOpen ? View.VISIBLE : View.GONE);
            heading.addView(detailsInfoButton(featureTitle, detailsBody, startOpen));
            block.addView(detailsBody);
        }
        if (!Features.SWITCH[feature]) return block;
        if (activeSearchNeedle != null && !activeSearchNeedle.isEmpty()) {
            TextView link = strong(groupTitle(Features.GROUP[feature]) + "  ›", 13, palette.accent);
            link.setPadding(dp(16), 0, dp(16), 0);
            link.setMinHeight(dp(48));
            link.setGravity(Gravity.CENTER_VERTICAL);
            link.setContentDescription(text(featureTitle + "の設定を開く", "Open settings for " + featureTitle));
            ripple(link);
            link.setOnClickListener(v -> openFeature(this, feature));
            block.addView(link);
        }
        // The feature's choices, checks and lists, shown while its switch is on; a list that belongs to one
        // value of a choice shows only while the choice has it. Features with >3 unconditional controls show
        // their primary 2-3 controls first and fold styling/advanced controls under an expandable section.
        LinearLayout choices = vertical();
        LinearLayout primaryControls = vertical();
        LinearLayout advancedControls = vertical();
        boolean foldAdvanced = available && foldsSubControls(feature);

        if (feature == Features.PLAYBACK_HIDE_BUTTONS && available && !(preview instanceof PlayerPreview)) {
            PlayerPreview buttons = new PlayerPreview(this, palette, style, japanese);
            primaryControls.addView(buttons, matchWidth());
            presetRows.add(buttons::invalidate);
        }
        CaptionPreview captionPreview = null;
        if (feature == Features.PLAYBACK_LIVE_CAPTIONS && available && !(preview instanceof CaptionPreview)) {
            captionPreview = new CaptionPreview(this, palette, style, japanese);
            primaryControls.addView(captionPreview, matchWidth());
        }
        java.util.List<Runnable> shows = new java.util.ArrayList<>();
        if (captionPreview != null) {
            final CaptionPreview cp = captionPreview;
            shows.add(cp::invalidate);
        }
        Runnable showLists = () -> {
            for (Runnable show : shows) show.run();
            changed();
        };

        if (available && feature == Features.INTERFACE_CUSTOM_FONTS) {
            fontControls(primaryControls);
        }
        // For interface.watch, place its 3 primary target lists (channels, games, words) first above advanced options.
        boolean listsAddedFirst = foldAdvanced && feature == Features.INTERFACE_WATCH;
        if (listsAddedFirst) {
            addFeatureLists(feature, available, foldAdvanced, primaryControls, advancedControls, shows, showLists);
        }

        int unconditionalSeen = 0;
        for (int choice = 0; choice < Features.CHOICE_COUNT; choice++) {
            if (Features.CHOICE_FEATURE[choice] != feature || !available) continue;
            int by = Features.CHOICE_SHOWN_BY[choice];
            boolean primary = !foldAdvanced || isPrimaryChoice(feature, choice, by, unconditionalSeen);
            if (by < 0) unconditionalSeen++;
            LinearLayout targetBox = primary ? primaryControls : advancedControls;
            View picker = choiceRow(choice, showLists);
            targetBox.addView(picker);
            String when = Features.CHOICE_SHOWN_WHEN[choice];
            if (by >= 0) shows.add(() -> picker.setVisibility(when.equals(Settings.choice(by)) ? View.VISIBLE : View.GONE));
            if (choice == Features.CHOICE_CHAT_TRANSLATE_STYLE) targetBox.addView(translateSample(shows));
            if (choice == Features.CHOICE_PLAYBACK_LIVE_CAPTIONS_MODEL) {
                // On-device model download/delete & cloud API key readiness right under model choice.
                TextView status = label("", TwitchStyle.BODY, palette.secondary);
                status.setPadding(dp(18), dp(2), dp(18), dp(8));
                targetBox.addView(status);

                TextView action = framedButton("", palette.text, palette.field, palette.accent, dp(18), 0, dp(12));
                targetBox.addView(action);

                Runnable refreshStatus = () -> LiveCaptions.status(this, japanese, status, action);
                shows.add(refreshStatus);
                status.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
                    @Override
                    public void onViewAttachedToWindow(View v) {
                        AsrModels.addListener(refreshStatus);
                        refreshStatus.run();
                    }

                    @Override
                    public void onViewDetachedFromWindow(View v) {
                        AsrModels.removeListener(refreshStatus);
                    }
                });
            }
        }
        for (int check = 0; check < Features.CHECK_COUNT; check++) {
            if (Features.CHECK_FEATURE[check] != feature || !available) continue;
            boolean primary = !foldAdvanced || isPrimaryCheck(feature, unconditionalSeen);
            unconditionalSeen++;
            (primary ? primaryControls : advancedControls).addView(checkRow(check));
        }
        if (!listsAddedFirst) {
            addFeatureLists(feature, available, foldAdvanced, primaryControls, advancedControls, shows, showLists);
        }
        if (feature == Features.ADS_PLAYLIST_PROXY && available) {
            primaryControls.addView(proxyHealthCard(shows));
        }
        if (feature == Features.CHAT_TRANSLATE && available) {
            // Whether this phone translates by itself, and why not, read again after each change of its settings.
            TextView status = label("", TwitchStyle.BODY, palette.secondary);
            status.setPadding(dp(18), 0, dp(18), dp(12));
            primaryControls.addView(status);
            shows.add(() -> Translate.status(this, japanese, status));
        }
        showLists.run();
        if (primaryControls.getChildCount() > 0) choices.addView(primaryControls);
        if (advancedControls.getChildCount() > 0) {
            boolean autoOpen = activeSearchNeedle != null && !activeSearchNeedle.isEmpty();
            advancedControls.setVisibility(autoOpen ? View.VISIBLE : View.GONE);
            choices.addView(advancedControlsToggle(advancedControls, autoOpen));
            choices.addView(advancedControls);
        }
        if (choices.getChildCount() > 0) {
            choices.setPadding(dp(4), 0, 0, dp(4));
            choices.setBackground(new SideLine(palette.switchTrack, dp(12), dp(2)));
        }
        choices.setVisibility(Settings.switched(feature) ? View.VISIBLE : View.GONE);
        block.addView(choices);
        View rule = new View(this);
        rule.setBackgroundColor(palette.line);
        block.addView(rule, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, Math.max(1, dp(.5f))));
        Toggle toggle = new Toggle(this, palette);
        toggle.set(Settings.switched(feature), available);
        LinearLayout.LayoutParams gap = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        gap.setMargins(dp(extraDetails.isEmpty() ? 12 : 4), 0, 0, 0);
        heading.addView(toggle, gap);
        row.setEnabled(available);
        describeSwitch(row, feature);
        row.setOnClickListener(v -> changeSwitch(feature, featureTitle, () -> {
            boolean on = Settings.switched(feature);
            toggle.set(on, true);
            choices.setVisibility(on ? View.VISIBLE : View.GONE);
            changed();
            if (directory != null && !onOnly) refreshDirectory();
            if (onOnly) {
                showScreen();
            } else if (shouldRefreshPinnedPreview(activeGroup, feature, previewLayoutMode(getResources().getConfiguration()))) {
                scrollAnchorFeature = feature;
                showGroup(activeGroup);
            }
        }));
        return block;
    }

    private void describeSwitch(View row, int feature) {
        row.setAccessibilityDelegate(new View.AccessibilityDelegate() {
            @Override
            public void onInitializeAccessibilityNodeInfo(View host, AccessibilityNodeInfo info) {
                super.onInitializeAccessibilityNodeInfo(host, info);
                Toggle.describe(info, Settings.switched(feature));
            }
        });
    }

    private void changeSwitch(int feature, String featureTitle, Runnable refresh) {
        boolean on = !Settings.switched(feature);
        Settings.set(this, feature, on);
        if (feature == Features.INTERFACE_CUSTOM_FONTS) CustomFonts.refresh();
        refresh.run();
        if (on && feature == Features.INTERFACE_WATCH) Watch.askToNotify(this);
        if (on && feature == Features.PLAYBACK_LIVE_CAPTIONS) LiveCaptions.resumeFromSettings(this);
        String what = quoted(featureTitle) + (on ? text("をオンにしました", " is on") : text("をオフにしました", " is off"));
        confirm(what, () -> {
            Settings.set(this, feature, !on);
            if (feature == Features.INTERFACE_CUSTOM_FONTS) CustomFonts.refresh();
            showScreen();
        }, Features.NEEDS_RESTART[feature]);
    }

    private boolean loadingFonts;
    private Runnable refreshFonts;

    private void fontControls(LinearLayout parent) {
        TextView sample = label("", 19, palette.text);
        sample.setPadding(dp(18), dp(4), dp(18), dp(12));
        parent.addView(sample);
        Runnable textFont = fontPicker(parent, false);
        Runnable emojiFont = fontPicker(parent, true);
        refreshFonts = () -> {
            sample.setText(CustomFonts.preview("ViolaTV  あいう  123  😀🎉❤️"));
            textFont.run();
            emojiFont.run();
        };
        refreshFonts.run();
        if (loadingFonts) return;
        loadingFonts = true;
        new Thread(() -> {
            FontFiles.load(getApplicationContext());
            handler.post(() -> {
                if (isDestroyed() || isFinishing()) return;
                if (refreshFonts != null) refreshFonts.run();
                CustomFonts.refresh();
            });
        }, "ViolaTV font preview").start();
    }

    private Runnable fontPicker(LinearLayout parent, boolean emoji) {
        String title = emoji ? text("絵文字", "Emoji") : text("文字", "Text");
        LinearLayout row = horizontal(dp(18), dp(4));
        TextView choose = framedButton("", palette.text, palette.field, palette.line, 0, 0, 0);
        choose.setMaxLines(2);
        choose.setEllipsize(android.text.TextUtils.TruncateAt.END);
        choose.setOnClickListener(v -> startActivityForResult(
                new Intent(Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("*/*"),
                emoji ? PICK_EMOJI : PICK_TEXT));
        row.addView(choose, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        TextView reset = framedButton(text("標準に戻す", "Reset"), palette.accent, 0, 0, 0, 0, 0);
        reset.setContentDescription(title + text("を標準に戻す", " · Reset"));
        reset.setOnClickListener(v -> changeFont(emoji, null));
        row.addView(reset, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        parent.addView(row);
        return () -> {
            String name = FontFiles.name(emoji);
            choose.setText(name == null ? title + text("の TTF を選ぶ", " · Choose TTF") : title + " · " + name);
            reset.setVisibility(name == null ? View.GONE : View.VISIBLE);
        };
    }

    private void changeFont(boolean emoji, Uri file) {
        new Thread(() -> {
            String result;
            try {
                if (file == null) FontFiles.remove(getApplicationContext(), emoji);
                else FontFiles.install(getApplicationContext(), emoji, file);
                result = file == null ? text("標準に戻しました", "Restored the default") : text("フォントを読み込みました", "Font loaded");
            } catch (java.io.IOException | SecurityException error) {
                String reason = error.getMessage();
                if ("no_emoji".equals(reason)) result = text("絵文字を含む TTF を選んでください", "Choose a TTF with emoji");
                else if ("too_large".equals(reason)) result = text("64 MB 以下の TTF を選んでください", "Choose a TTF up to 64 MB");
                else if ("invalid_font".equals(reason)) result = text("有効な TTF ファイルを選んでください", "Choose a valid TTF file");
                else result = text("フォントを変更できませんでした", "Couldn't change the font");
            }
            String message = result;
            handler.post(() -> {
                CustomFonts.refresh();
                if (isDestroyed() || isFinishing()) return;
                if (refreshFonts != null) refreshFonts.run();
                confirm(message, null, false);
            });
        }, "ViolaTV font change").start();
    }

    private void addFeatureLists(int feature, boolean available, boolean foldAdvanced,
                                 LinearLayout primaryControls, LinearLayout advancedControls,
                                 java.util.List<Runnable> shows, Runnable showLists) {
        int seen = 0;
        for (int list = 0; list < Features.LIST_COUNT; list++) {
            if (Features.LIST_FEATURE[list] != feature || !available) continue;
            int by = Features.LIST_SHOWN_BY[list];
            boolean primary = !foldAdvanced || isPrimaryList(feature, list, by, seen);
            if (by < 0) seen++;
            View field = listRow(list, showLists);
            (primary ? primaryControls : advancedControls).addView(field);
            String when = Features.LIST_SHOWN_WHEN[list];
            if (by >= 0) shows.add(() -> field.setVisibility(when.equals(Settings.choice(by)) ? View.VISIBLE : View.GONE));
        }
    }

    /**
     * A choice as Twitch's preferences show one: its name, then a box with the picked option and a
     * drop-down triangle; a tap drops the options down under the box.
     */
    private View choiceRow(int choice, Runnable changed) {
        if (Features.CHOICE_SLIDER[choice]) return sliderRow(choice, changed);
        LinearLayout block = vertical();
        block.setPadding(dp(18), dp(2), dp(8), dp(6));
        String title = japanese ? Features.CHOICE_TITLE_JA[choice] : Features.CHOICE_TITLE_EN[choice];
        TextView heading = strong(title, TwitchStyle.BODY, palette.text);
        heading.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        LinearLayout box = horizontal(dp(14), dp(10));
        box.setMinimumHeight(dp(54));
        ripple(box);
        box.setBackground(surface(palette.choiceBox, 18, palette.stageEdge));
        box.addView(heading, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        TextView picked = strong(optionLabel(choice, Settings.choice(choice)), 13, palette.accent);
        picked.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        picked.setGravity(Gravity.END);
        picked.setPadding(dp(6), 0, dp(4), 0);
        box.addView(picked, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        ImageView drop = new ImageView(this);
        drop.setImageDrawable(style.icon("ic_arrow_drop_down", Glyph.DROP, palette.text));
        drop.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        box.addView(drop, new LinearLayout.LayoutParams(dp(24), dp(24)));
        box.setOnClickListener(v -> dropDown(choice, box, picked, changed));
        // TalkBack reads the box with its name ("Quality, Source (best), drop-down list"), not the picked option alone.
        box.setAccessibilityDelegate(new View.AccessibilityDelegate() {
            @Override
            public void onInitializeAccessibilityNodeInfo(View host, AccessibilityNodeInfo info) {
                super.onInitializeAccessibilityNodeInfo(host, info);
                info.setClassName(android.widget.Spinner.class.getName());
                info.setContentDescription(title + ", " + picked.getText());
            }
        });
        block.addView(box);
        return block;
    }

    /** A compact chat-styled live sample of the chosen chat.translate display format, updated as the picker changes. */
    private View translateSample(List<Runnable> shows) {
        LinearLayout block = vertical();
        block.setPadding(dp(18), 0, dp(18), dp(12));
        block.addView(label(text("見本", "Preview"), TwitchStyle.BODY, palette.secondary));
        int chatBg = Settings.working(Features.INTERFACE_AMOLED) && palette.dark ? 0xFF000000 : palette.dark ? 0xFF18181B : 0xFFFFFFFF;
        int chatText = palette.dark ? 0xFFEFEFF1 : 0xFF0E0E10;
        GradientDrawable back = new GradientDrawable();
        back.setColor(chatBg);
        back.setCornerRadius(dp(6));
        back.setStroke(dp(1), palette.line);
        TextView sample = label("", 14, chatText);
        sample.setLineSpacing(dp(2), 1f);
        sample.setPadding(dp(12), dp(10), dp(12), dp(10));
        sample.setBackground(back);
        LinearLayout.LayoutParams boxPlace = matchWidth();
        boxPlace.setMargins(0, dp(6), 0, 0);
        block.addView(sample, boxPlace);
        TextView note = label(text("長押しメニューから原文に切り替えられます。", "Long-press a translated message to show the original."),
                TwitchStyle.BODY, palette.secondary);
        LinearLayout.LayoutParams notePlace = matchWidth();
        notePlace.setMargins(0, dp(6), 0, 0);
        block.addView(note, notePlace);
        shows.add(() -> {
            sample.setText(sampleSpan(ChatSample.translated(japanese, chatText)));
            note.setVisibility(Translate.replaces(Translate.style()) ? View.VISIBLE : View.GONE);
        });
        return block;
    }

    /** Formats a text-only [ChatSample.Line] into a SpannableStringBuilder matching ChatPreview's styling. */
    private static CharSequence sampleSpan(ChatSample.Line line) {
        SpannableStringBuilder out = new SpannableStringBuilder();
        for (ChatSample.Part part : line.parts) {
            int start = out.length();
            out.append(part.text);
            out.setSpan(new ForegroundColorSpan(part.color), start, out.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            if (part.kind == ChatSample.NAME) out.setSpan(new StyleSpan(Typeface.BOLD), start, out.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            if (part.kind == ChatSample.TRANSLATION) out.setSpan(new RelativeSizeSpan(ChatSample.TRANSLATION_SIZE), start, out.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        }
        return out;
    }

    /**
     * A choice of steps (a strength) as a slider: its name with the value picked, and a track whose thumb stops at each
     * step, with a tick of the phone at each tenth. The preview follows the thumb; letting go of it offers to undo.
     */
    private View sliderRow(int choice, Runnable changed) {
        String[] values = Features.CHOICE_VALUES[choice];
        String name = japanese ? Features.CHOICE_TITLE_JA[choice] : Features.CHOICE_TITLE_EN[choice];
        LinearLayout block = vertical();
        block.setPadding(dp(18), 0, dp(18), dp(12));
        LinearLayout head = horizontal(0, 0);
        head.addView(strong(name, TwitchStyle.BODY, palette.text), new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        TextView picked = label(optionLabel(choice, Settings.choice(choice)), TwitchStyle.BODY, palette.secondary);
        head.addView(picked);
        block.addView(head);
        SeekBar slider = new SeekBar(this);
        slider.setMax(values.length - 1);
        slider.setProgress(Math.max(0, Arrays.asList(values).indexOf(Settings.choice(choice))));
        slider.setContentDescription(name);
        slider.setProgressTintList(ColorStateList.valueOf(palette.switchOn));
        slider.setProgressBackgroundTintList(ColorStateList.valueOf(palette.switchOff));
        slider.setThumbTintList(ColorStateList.valueOf(palette.switchOn));
        String[] before = {Settings.choice(choice)};
        slider.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar bar, int step, boolean byUser) {
                if (!byUser) return;
                String was = Settings.choice(choice);
                Settings.choose(SettingsActivity.this, choice, values[step]);
                picked.setText(optionLabel(choice, values[step]));
                if (Integer.parseInt(values[step]) / 10 != Integer.parseInt(was) / 10) bar.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
                changed.run();
            }

            @Override
            public void onStartTrackingTouch(SeekBar bar) {
                before[0] = Settings.choice(choice);
            }

            @Override
            public void onStopTrackingTouch(SeekBar bar) {
                String was = before[0];
                String now = Settings.choice(choice);
                if (now.equals(was)) return;
                confirm(text("「" + name + "」を「" + optionLabel(choice, now) + "」にしました", name + " is " + optionLabel(choice, now)), () -> {
                    Settings.choose(SettingsActivity.this, choice, was);
                    refreshAfterUndo(slider, () -> {
                        slider.setProgress(Arrays.asList(values).indexOf(was));
                        picked.setText(optionLabel(choice, was));
                        changed.run();
                    });
                }, false);
            }
        });
        LinearLayout.LayoutParams place = matchWidth();
        place.setMargins(0, dp(6), 0, 0);
        block.addView(slider, place);
        return block;
    }

    /**
     * A check as Twitch's player options show one: its name, and a check box at the end of the row; a tap
     * ticks it or not.
     */
    private View checkRow(int check) {
        LinearLayout row = horizontal(dp(18), dp(10));
        // 48 dp to tap, as the boxes of the choices: checks in a row were 43 dp apart (DESIGN-3).
        row.setMinimumHeight(dp(48));
        String name = japanese ? Features.CHECK_TITLE_JA[check] : Features.CHECK_TITLE_EN[check];
        // Named as the choices and lists under a switch are, so they read as one feature's parts (DESIGN-4).
        row.addView(strong(name, TwitchStyle.BODY, palette.text), new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        Tick tick = new Tick(this, palette);
        tick.set(Settings.checked(check));
        LinearLayout.LayoutParams gap = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        gap.setMargins(dp(12), 0, 0, 0);
        row.addView(tick, gap);
        ripple(row);
        row.setAccessibilityDelegate(new View.AccessibilityDelegate() {
            @Override
            public void onInitializeAccessibilityNodeInfo(View host, AccessibilityNodeInfo info) {
                super.onInitializeAccessibilityNodeInfo(host, info);
                Tick.describe(info, Settings.checked(check));
            }
        });
        row.setOnClickListener(v -> {
            boolean on = !Settings.checked(check);
            Settings.tick(this, check, on);
            tick.set(on);
            v.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
            changed();
            confirm(text("「" + name + "」" + (on ? "にチェックを入れました" : "のチェックを外しました"), name + (on ? " is ticked" : " is unticked")), () -> {
                Settings.tick(this, check, !on);
                refreshAfterUndo(tick, () -> tick.set(!on));
            }, false);
        });
        return row;
    }

    /**
     * A list as a text field under its name: one entry per line, saved as it is typed; the hint says
     * what goes in it. Secret lists (API keys and proxy addresses) start masked with bullets while keeping
     * line breaks, with a Show / Hide toggle beside the title.
     */
    View listRow(int list, Runnable onChanged) {
        if (list == Features.LIST_INTERFACE_CLEAR_STAGE_HIDDEN) {
            LinearLayout block = vertical();
            block.setPadding(dp(18), 0, dp(18), dp(12));
            TextView header = strong(japanese ? Features.LIST_TITLE_JA[list] : Features.LIST_TITLE_EN[list], TwitchStyle.BODY, palette.text);
            header.setMinHeight(dp(48));
            header.setGravity(Gravity.CENTER_VERTICAL);
            block.addView(header);
            block.addView(new io.github.sabopura.violatv.appearance.MenuVisibility(this, onChanged));
            return block;
        }
        if (list == Features.LIST_PLAYBACK_GESTURES_LAUNCHER) return new io.github.sabopura.violatv.appearance.LauncherEditor(this);
        LinearLayout block = vertical();
        block.setPadding(dp(18), 0, dp(18), dp(12));
        String title = japanese ? Features.LIST_TITLE_JA[list] : Features.LIST_TITLE_EN[list];
        boolean secret = Features.LIST_SECRET[list];
        boolean[] toggling = {false};
        EditText field = new EditText(this);
        if (secret) {
            int baseType = InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS;
            int maskedType = baseType | InputType.TYPE_TEXT_VARIATION_PASSWORD;
            int visibleType = baseType | InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD;
            LinearLayout head = horizontal(0, 0);
            head.addView(strong(title, TwitchStyle.BODY, palette.text),
                    new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
            TextView toggle = strong(text("表示", "Show"), TwitchStyle.BODY, palette.accent);
            toggle.setMinHeight(dp(48));
            toggle.setMinWidth(dp(48));
            toggle.setGravity(Gravity.CENTER_VERTICAL | Gravity.END);
            toggle.setPadding(dp(8), 0, 0, 0);
            toggle.setContentDescription(text(title + "を表示", "Show " + title));
            boolean[] shown = {false};
            toggle.setOnClickListener(v -> {
                int selStart = field.getSelectionStart(), selEnd = field.getSelectionEnd();
                shown[0] = !shown[0];
                toggling[0] = true;
                try {
                    field.setInputType(shown[0] ? visibleType : maskedType);
                    field.setTypeface(style.regular);
                    field.setTransformationMethod(shown[0] ? null : SecretMask.INSTANCE);
                    if (selStart >= 0 && selEnd >= 0) {
                        int len = field.length();
                        field.setSelection(Math.min(selStart, len), Math.min(selEnd, len));
                    }
                } finally {
                    toggling[0] = false;
                }
                toggle.setText(shown[0] ? text("隠す", "Hide") : text("表示", "Show"));
                toggle.setContentDescription(shown[0] ? text(title + "を隠す", "Hide " + title) : text(title + "を表示", "Show " + title));
            });
            head.addView(toggle);
            block.addView(head);
            field.setImportantForAutofill(View.IMPORTANT_FOR_AUTOFILL_NO);
            field.setInputType(maskedType);
            field.setAccessibilityDelegate(new View.AccessibilityDelegate() {
                @Override
                public void onInitializeAccessibilityNodeInfo(View host, AccessibilityNodeInfo info) {
                    super.onInitializeAccessibilityNodeInfo(host, info);
                    if (!shown[0]) {
                        info.setPassword(true);
                        CharSequence current = field.getText();
                        if (current != null && current.length() > 0) {
                            info.setText(SecretMask.INSTANCE.getTransformation(current, field).toString());
                        }
                    }
                }
            });
        } else {
            block.addView(strong(title, TwitchStyle.BODY, palette.text));
        }
        field.setHint(japanese ? Features.LIST_HINT_JA[list] : Features.LIST_HINT_EN[list]);
        field.setHintTextColor(palette.secondary);
        field.setTextColor(palette.text);
        field.setTextSize(TypedValue.COMPLEX_UNIT_SP, TwitchStyle.TITLE);
        field.setTypeface(style.regular);
        field.setMinLines(2);
        field.setGravity(Gravity.TOP | Gravity.START);
        field.setText(String.join("\n", Settings.words(list)));
        if (secret) field.setTransformationMethod(SecretMask.INSTANCE);
        field.setBackground(surface(palette.choiceBox, 18, palette.stageEdge));
        field.setPadding(dp(8), dp(8), dp(8), dp(8));
        LinearLayout.LayoutParams place = matchWidth();
        place.setMargins(0, secret ? 0 : dp(6), 0, 0);
        field.setLayoutParams(place);
        field.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) { }
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) { }
            @Override public void afterTextChanged(Editable s) {
                if (toggling[0]) return;
                Settings.keep(SettingsActivity.this, list, s.toString());
                onChanged.run();
            }
        });
        block.addView(field);
        return block;
    }

    /** Masks secret list entries with bullets while keeping line breaks visible for multi-line lists. */
    static final class SecretMask extends PasswordTransformationMethod {
        static final SecretMask INSTANCE = new SecretMask();

        @Override
        public CharSequence getTransformation(CharSequence source, View view) {
            return source == null ? null : new Masked(source);
        }

        @Override
        public void onFocusChanged(View view, CharSequence sourceText, boolean focused, int direction, Rect previouslyFocusedRect) {
        }

        static final class Masked implements CharSequence, GetChars {
            private final CharSequence source;

            Masked(CharSequence source) {
                this.source = source;
            }

            @Override
            public int length() {
                return source.length();
            }

            @Override
            public char charAt(int index) {
                char c = source.charAt(index);
                return c == '\n' || c == '\r' ? c : '•';
            }

            @Override
            public CharSequence subSequence(int start, int end) {
                return new Masked(source.subSequence(start, end));
            }

            @Override
            public void getChars(int start, int end, char[] dest, int destoff) {
                for (int i = start; i < end; i++) dest[destoff + i - start] = charAt(i);
            }

            @Override
            public String toString() {
                char[] chars = new char[length()];
                getChars(0, chars.length, chars, 0);
                return new String(chars);
            }
        }
    }

    /**
     * Live & historical status card for Feature A6 (ads.playlist_proxy): shows custom URL validation, an automatic
     * failover notice when the saved preset is down, all 5 presets' live/cached status and usual track record without
     * firing background requests on screen open, a 1-tap parallel live check, and PerfProd's public uptime history link.
     */
    View proxyHealthCard(List<Runnable> shows) {
        LinearLayout wrap = vertical();
        TextView customStatus = label("", TwitchStyle.BODY, palette.secondary);
        customStatus.setPadding(dp(18), 0, dp(18), dp(10));
        wrap.addView(customStatus);

        TextView fallbackBanner = label("", TwitchStyle.BODY, palette.alertText);
        fallbackBanner.setBackground(surface(palette.alertTop, 8, palette.alertEdge));
        fallbackBanner.setPadding(dp(12), dp(10), dp(12), dp(10));
        LinearLayout.LayoutParams bannerPlace = matchWidth();
        bannerPlace.setMargins(dp(18), 0, dp(18), dp(10));
        wrap.addView(fallbackBanner, bannerPlace);

        LinearLayout card = vertical();
        card.setBackground(surface(palette.stage, 10, palette.stageEdge));
        card.setPadding(dp(14), dp(12), dp(14), dp(12));
        LinearLayout.LayoutParams cardPlace = matchWidth();
        cardPlace.setMargins(dp(18), dp(2), dp(18), dp(12));
        wrap.addView(card, cardPlace);

        LinearLayout head = horizontal(0, 0);
        head.addView(strong(text("サーバー稼働状況", "Server status"), TwitchStyle.TITLE, palette.text),
                new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        TextView checkedAt = label("", TwitchStyle.BODY, palette.secondary);
        head.addView(checkedAt);
        card.addView(head);

        TextView intro = label(text(
                "普段の実績と今の応答状況です。応答がないサーバーは選択欄で誤選択を防ぎ、視聴中は稼働中のサーバーへ自動で切り替えます。",
                "Usual reliability and current response. Unreachable servers are locked against accidental selection and fail over automatically."),
                TwitchStyle.BODY, palette.secondary);
        intro.setPadding(0, dp(4), 0, dp(6));
        card.addView(intro);

        int count = PlaylistProxy.PRESET_COUNT;
        TextView[] dots = new TextView[count];
        TextView[] titles = new TextView[count];
        TextView[] summaries = new TextView[count];
        for (int i = 0; i < count; i++) {
            String value = PlaylistProxy.presetValue(i);
            LinearLayout row = horizontal(0, dp(5));
            row.setGravity(Gravity.TOP);
            TextView dot = label("●", TwitchStyle.BODY, palette.health[PlaylistProxy.STATE_UNCHECKED]);
            dot.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            dot.setPadding(0, dp(1), dp(8), 0);
            row.addView(dot);
            LinearLayout rowWords = vertical();
            TextView rowTitle = strong(optionLabel(Features.CHOICE_ADS_PLAYLIST_PROXY_SERVER, value), TwitchStyle.BODY, palette.text);
            TextView rowSummary = label("", TwitchStyle.BODY, palette.secondary);
            rowWords.addView(rowTitle);
            rowWords.addView(rowSummary);
            row.addView(rowWords, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
            card.addView(row);
            dots[i] = dot;
            titles[i] = rowTitle;
            summaries[i] = rowSummary;
        }

        TextView checkBtn = framedButton("", palette.text, palette.field, palette.accent, 0, dp(10), 0);
        card.addView(checkBtn);

        TextView historyBtn = framedButton(text("公開稼働履歴（PerfProd）↗", "Public uptime history (PerfProd) ↗"),
                palette.accent, palette.background, palette.stageEdge, 0, dp(8), 0);
        card.addView(historyBtn);

        Runnable refreshCard = () -> {
            PlaylistProxy.status(japanese, customStatus);
            String notice = PlaylistProxy.activeFallbackNotice(this, japanese);
            fallbackBanner.setText(notice == null ? "" : notice);
            fallbackBanner.setVisibility(notice == null ? View.GONE : View.VISIBLE);
            checkedAt.setText(PlaylistProxy.lastCheckedLabel(this, japanese));
            for (int i = 0; i < count; i++) {
                PlaylistProxy.OptionInfo info = PlaylistProxy.optionInfo(this, PlaylistProxy.presetValue(i), japanese);
                dots[i].setTextColor(palette.health[info.state]);
                titles[i].setTextColor(info.selectable ? palette.text : palette.faint);
                summaries[i].setText(info.summary);
                summaries[i].setTextColor(info.state == PlaylistProxy.STATE_DOWN_TEMP ? palette.alertAction
                        : info.selectable ? palette.secondary : palette.faint);
            }
            boolean running = PlaylistProxy.isChecking();
            checkBtn.setEnabled(!running);
            checkBtn.setText(running ? text("稼働を確認中…", "Checking live status…") : text("今の稼働を確認", "Check live status"));
            checkBtn.setTextColor(running ? palette.secondary : palette.text);
        };
        shows.add(refreshCard);
        wrap.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
            @Override
            public void onViewAttachedToWindow(View v) {
                PlaylistProxy.addListener(refreshCard);
                refreshCard.run();
            }

            @Override
            public void onViewDetachedFromWindow(View v) {
                PlaylistProxy.removeListener(refreshCard);
            }
        });

        checkBtn.setOnClickListener(v -> {
            v.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
            if (PlaylistProxy.checkAllAsync(this, handler::post)) {
                refreshCard.run();
            }
        });
        historyBtn.setOnClickListener(v -> {
            v.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
            Report.open(this, PlaylistProxy.PUBLIC_STATUS_URL);
        });
        return wrap;
    }

    private TextView framedButton(String textValue, int textColor, int fillColor, int strokeColor,
                                  int sideMargin, int topMargin, int bottomMargin) {
        TextView btn = strong(textValue, TwitchStyle.BODY, textColor);
        btn.setGravity(Gravity.CENTER);
        btn.setMinHeight(dp(48));
        btn.setMinWidth(dp(48));
        btn.setPadding(dp(14), dp(10), dp(14), dp(10));
        btn.setBackground(surface(fillColor, 10, strokeColor));
        LinearLayout.LayoutParams lp = matchWidth();
        lp.setMargins(sideMargin, topMargin, sideMargin, bottomMargin);
        btn.setLayoutParams(lp);
        return btn;
    }

    CharSequence proxyOptionSpan(String labelText, PlaylistProxy.OptionInfo info) {
        SpannableStringBuilder out = new SpannableStringBuilder();
        out.append("● ", new ForegroundColorSpan(palette.health[info.state]), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        int titleStart = out.length();
        out.append(labelText);
        out.setSpan(new StyleSpan(Typeface.BOLD), titleStart, out.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        out.append('\n');
        int subStart = out.length();
        out.append(info.summary);
        int subColor = !info.selectable && info.state == PlaylistProxy.STATE_DOWN_TEMP ? palette.alertAction
                : info.selectable ? palette.secondary : palette.faint;
        out.setSpan(new RelativeSizeSpan(0.84f), subStart, out.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        out.setSpan(new ForegroundColorSpan(subColor), subStart, out.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        return out;
    }

    /** The options of [choice] under [box]; picking one saves it, shows it in [picked] and tells [changed]. */
    void dropDown(int choice, View box, TextView picked, Runnable changed) {
        String[] values = Features.CHOICE_VALUES[choice];
        boolean proxyChoice = choice == Features.CHOICE_ADS_PLAYLIST_PROXY_SERVER;
        ListPopupWindow options = new ListPopupWindow(this);
        options.setAnchorView(box);
        options.setWidth(box.getWidth());
        options.setModal(true);
        options.setBackgroundDrawable(surface(palette.stage, 8, palette.stageEdge));
        options.setAdapter(new ArrayAdapter<String>(this, 0, values) {
            @Override public boolean areAllItemsEnabled() {
                return !proxyChoice;
            }

            @Override public boolean isEnabled(int position) {
                return !proxyChoice || PlaylistProxy.optionInfo(SettingsActivity.this, values[position], japanese).selectable;
            }

            @Override public View getView(int position, View reused, ViewGroup parent) {
                String labelText = optionLabel(choice, values[position]);
                PlaylistProxy.OptionInfo info = proxyChoice
                        ? PlaylistProxy.optionInfo(SettingsActivity.this, values[position], japanese) : null;
                boolean enabled = info == null || info.selectable;
                TextView option = label(info == null ? labelText : proxyOptionSpan(labelText, info), TwitchStyle.TITLE,
                        enabled ? palette.text : palette.faint);
                option.setMinHeight(dp(proxyChoice ? 56 : 48));
                option.setGravity(Gravity.CENTER_VERTICAL);
                int x = dp(proxyChoice ? 10 : 8), y = dp(proxyChoice ? 8 : 6);
                option.setPadding(x, y, x, y);
                option.setEnabled(enabled);
                boolean current = values[position].equals(Settings.choice(choice));
                option.setSelected(current);
                if (current) {
                    option.setTextColor(palette.accent);
                    option.setBackgroundColor(palette.switchTrack);
                }
                return option;
            }
        });
        options.setOnItemClickListener((list, view, position, id) -> {
            if (proxyChoice && !PlaylistProxy.optionInfo(this, values[position], japanese).selectable) return;
            options.dismiss();
            box.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
            String before = Settings.choice(choice);
            Settings.choose(this, choice, values[position]);
            picked.setText(optionLabel(choice, values[position]));
            changed.run();
            if (directory != null && choice == Features.CHOICE_PLAYBACK_DEFAULT_QUALITY_WIFI) refreshDirectory();
            String name = japanese ? Features.CHOICE_TITLE_JA[choice] : Features.CHOICE_TITLE_EN[choice];
            confirm(text("「" + name + "」を「" + optionLabel(choice, values[position]) + "」にしました",
                    name + " is " + optionLabel(choice, values[position])), () -> {
                Settings.choose(this, choice, before);
                refreshAfterUndo(picked, () -> {
                    picked.setText(optionLabel(choice, before));
                    changed.run();
                    if (directory != null && choice == Features.CHOICE_PLAYBACK_DEFAULT_QUALITY_WIFI) refreshDirectory();
                });
            }, false);
        });
        options.show();
        if (Settings.enabled(Features.INTERFACE_CUSTOM_FONTS)) CustomFonts.watch(options.getListView());
    }

    /** Changing the query or filter replaces the editors while their Undo is still on screen. */
    private void refreshAfterUndo(View control, Runnable refresh) {
        if (control.isAttachedToWindow()) refresh.run();
        else if (activeGroup >= 0) showGroup(activeGroup);
        else found(page, normalize(query));
    }

    private String optionLabel(int choice, String value) {
        int at = Arrays.asList(Features.CHOICE_VALUES[choice]).indexOf(value);
        return (japanese ? Features.CHOICE_LABELS_JA : Features.CHOICE_LABELS_EN)[choice][at];
    }

    /** The entry and the focused search keep the same shape and position. */
    private View searchBar(EditText field) {
        LinearLayout bar = horizontal(dp(16), dp(8));
        if (field != null) bar.addView(iconButton("navigation_icon_back", Glyph.BACK, text("戻る", "Back"), v -> finish()));
        LinearLayout box = horizontal(0, 0);
        box.setMinimumHeight(dp(48));
        box.setBackground(surface(palette.field, 24, palette.stageEdge));
        LinearLayout.LayoutParams place = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1);
        if (field != null) place.leftMargin = dp(8);
        bar.addView(box, place);
        ImageView icon = new ImageView(this);
        icon.setImageDrawable(style.icon("search", Glyph.SEARCH, palette.secondary));
        icon.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        icon.setPadding(dp(13), dp(13), dp(13), dp(13));
        box.addView(icon, new LinearLayout.LayoutParams(dp(48), dp(48)));
        LinearLayout.LayoutParams words = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1);
        if (field == null) {
            box.setClipToOutline(true);
            box.addView(label(text("設定を検索", "Search settings"), TwitchStyle.TITLE, palette.secondary), words);
            ripple(box);
            box.setOnClickListener(v -> startActivity(new Intent(this, SettingsActivity.class).putExtra(EXTRA_SEARCH, true)));
        } else {
            field.setHint(text("設定を検索", "Search settings"));
            field.setHintTextColor(palette.secondary);
            field.setTextColor(palette.text);
            field.setTextSize(TypedValue.COMPLEX_UNIT_SP, TwitchStyle.TITLE);
            field.setTypeface(style.regular);
            field.setSingleLine(true);
            field.setImeOptions(android.view.inputmethod.EditorInfo.IME_ACTION_DONE);
            field.setMinHeight(dp(48));
            field.setBackground(null);
            field.setPadding(0, dp(6), 0, dp(6));
            field.setText(query);
            field.setSelection(query.length());
            box.addView(field, words);
            box.addView(iconButton("ic_close", Glyph.CLEAR, text("検索語を消す", "Clear search"), v -> {
                field.setText("");
                field.requestFocus();
            }));
        }
        return bar;
    }

    private static String normalize(String value) {
        return Normalizer.normalize(value, Normalizer.Form.NFKC).trim().toLowerCase(Locale.ROOT);
    }

    /** Rank titles first without building each feature's keywords twice per keystroke. */
    void found(LinearLayout results, String needle) {
        results.removeAllViews();
        presetRows.clear();
        List<Integer> pinned = addingFavorite() ? Settings.favorites(this) : null;
        if (pinned == null && needle.isEmpty() && !onOnly) {
            categories(results);
            return;
        }
        int presets = 0;
        if (pinned == null && !onOnly) {
            for (int preset = 0; preset < Features.PRESET_COUNT; preset++) {
                String words = text(Features.PRESET_TITLE_JA[preset], Features.PRESET_TITLE_EN[preset]) + " "
                        + text(Features.PRESET_DOES_JA[preset], Features.PRESET_DOES_EN[preset]);
                if (Presets.features(patched, preset) > 0 && normalize(words).contains(needle)) {
                    results.addView(presetRow(preset, () -> found(results, normalize(query))));
                    presets++;
                }
            }
        }
        List<Integer> hits = new ArrayList<>();
        List<Integer> related = new ArrayList<>();
        for (int feature = 0; feature < Features.COUNT; feature++) {
            if (pinned != null) {
                if (!Features.SWITCH[feature] || !patched.applied(feature) || pinned.contains(feature)) continue;
            } else {
                if (!patched.shown(feature) || Features.INTERNAL[feature]) continue;
                if (onOnly && (!Features.SWITCH[feature] || !Settings.switched(feature))) continue;
            }
            if (needle.isEmpty() || normalize(searchTitles(feature)).contains(needle)) hits.add(feature);
            else if (searchable(feature).contains(needle)) related.add(feature);
        }
        hits.addAll(related);
        if (pinned != null) {
            for (int feature : hits) {
                results.addView(actionRow("＋  " + favoriteName(feature), groupTitle(Features.GROUP[feature]), v -> {
                    pinned.add(feature);
                    Settings.saveFavorites(this, pinned);
                    finish();
                }));
            }
            if (hits.isEmpty()) results.addView(sectionHeader(text("追加できる設定がありません", "No matching settings to add")));
            return;
        }
        int count = hits.size() + presets;
        if (count == 0) {
            results.addView(needle.isEmpty() ? emptyFilterNote() : sectionHeader(onOnly
                    ? text("一致する機能がありません。「オンのみ」を解除してみてください。", "No matches. Try turning off “On only”.")
                    : text("見つかりません。短い言葉で検索してみてください。", "No matches. Try a shorter search.")));
            return;
        }
        results.addView(sectionHeader(text("検索結果  " + count + " 件", "Results  ·  " + count)), 0);
        appendMatches(results, needle, hits, 0);
    }

    /** A broad match can include the entire catalog, each with its own editors and previews. */
    private void appendMatches(LinearLayout results, String needle, List<Integer> hits, int start) {
        int end = Math.min(searchLimit, hits.size());
        activeSearchNeedle = needle;
        try {
            for (int i = start; i < end; i++) {
                int feature = hits.get(i);
                results.addView(Features.SWITCH[feature] ? featureRow(feature) : patchRow(feature));
            }
        } finally {
            activeSearchNeedle = "";
        }
        if (end < hits.size()) {
            TextView more = strong(text("さらに表示", "Show more"), TwitchStyle.TITLE, palette.accent);
            more.setMinHeight(dp(56));
            more.setGravity(Gravity.CENTER);
            ripple(more);
            more.setOnClickListener(v -> {
                results.removeView(v);
                searchLimit += BATCH;
                appendMatches(results, needle, hits, end);
            });
            results.addView(more, matchWidth());
        }
    }

    /** A row that does [click]: its name, a line on what it does, and the arrow of a row that does something (DESIGN-10). */
    private View actionRow(String name, String detail, View.OnClickListener click) {
        return actionRow(name, detail, click, palette.text);
    }

    private View actionRow(String name, String detail, View.OnClickListener click, int nameColor) {
        LinearLayout row = horizontal(dp(18), dp(12));
        row.setMinimumHeight(dp(48));
        LinearLayout words = vertical();
        words.addView(strong(name, TwitchStyle.TITLE, nameColor));
        words.addView(label(detail, TwitchStyle.BODY, palette.secondary));
        row.addView(words, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        row.addView(chevron());
        row.setOnClickListener(click);
        return row;
    }

    /** The arrow a row that opens or does something ends with, as the top's rows have (Starts): drawn only, not read aloud. */
    private TextView chevron() {
        TextView arrow = label("›", TwitchStyle.BAR, palette.faint);
        arrow.setPadding(dp(12), 0, 0, 0);
        arrow.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        return arrow;
    }

    /**
     * A preset's row: its name, what it turns on, and a button. The row itself does nothing, so reading it changes
     * nothing (S23-13); the button turns its patched features on (Presets), [redraw]s the page to show their switches
     * and offers Undo. Afterwards the row names what it turned on and keeps Undo, which puts back only what the tap
     * changed, for as long as the app runs. Once all it turns on is on by other means, it says so instead; changed()
     * keeps it so as the switches below it change.
     */
    private View presetRow(int preset, Runnable redraw) {
        String title = text(Features.PRESET_TITLE_JA[preset], Features.PRESET_TITLE_EN[preset]);
        LinearLayout row = panel(true);
        row.setPadding(dp(16), dp(16), dp(16), dp(14));
        TextView name = strong(title, TwitchStyle.BAR, palette.text);
        name.setPadding(0, 0, 0, dp(6));
        TextView summary = label(text(Features.PRESET_DOES_JA[preset], Features.PRESET_DOES_EN[preset]), TwitchStyle.BODY, palette.secondary);
        if (activeGroup >= 0) {
            LinearLayout heading = horizontal(0, 0);
            heading.addView(name, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
            heading.addView(detailsInfoButton(title, summary, false));
            summary.setVisibility(View.GONE);
            row.addView(heading);
        } else row.addView(name);
        row.addView(summary);
        TextView state = label("", TwitchStyle.BODY, palette.secondary);
        state.setPadding(0, dp(6), 0, 0);
        row.addView(state);
        TextView button = strong("", TwitchStyle.BODY, palette.accent);
        button.setMinHeight(dp(48));
        button.setGravity(Gravity.CENTER);
        button.setPadding(dp(16), 0, dp(16), 0);
        GradientDrawable frame = new GradientDrawable();
        frame.setColor(palette.switchTrack);
        frame.setCornerRadius(dp(14));
        button.setBackground(frame);
        ripple(button);
        LinearLayout.LayoutParams place = matchWidth();
        place.setMargins(0, dp(12), 0, 0);
        row.addView(button, place);
        Runnable show = () -> {
            boolean held = TURNED_ON.containsKey(preset);
            boolean applied = Presets.applied(patched, preset);
            state.setText(held ? text("オンにしたもの：", "Turned on: ") + TURNED_ON_NAMES.get(preset)
                    : text("すべてオンです。それぞれの機能のスイッチで 1 つずつオフにできます。", "All on. Each feature's own switch turns its part back off."));
            state.setVisibility(held || applied ? View.VISIBLE : View.GONE);
            button.setText(held ? text("元に戻す", "Undo") : text("まとめてオンにする", "Turn them all on"));
            button.setVisibility(held || !applied ? View.VISIBLE : View.GONE);
        };
        show.run();
        presetRows.add(show);
        button.setOnClickListener(v -> {
            v.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
            if (TURNED_ON.containsKey(preset)) undoPreset(preset, redraw);
            else turnOn(preset, title, redraw);
        });
        return row;
    }

    /** Turns [preset] on, keeps what it changed for Undo and names what it turned on, then [redraw]s the page and offers Undo. */
    private void turnOn(int preset, String title, Runnable redraw) {
        boolean[] was = new boolean[Features.COUNT];
        for (int feature : Features.PRESET_FEATURES[preset]) was[feature] = Settings.switched(feature);
        Presets.Change change = Presets.apply(this, patched, preset);
        if (change == null) return;
        StringBuilder names = new StringBuilder();
        for (int feature : Features.PRESET_FEATURES[preset]) {
            if (!was[feature] && Settings.switched(feature)) names.append(names.length() == 0 ? "" : text("、", ", ")).append(title(feature));
        }
        TURNED_ON.put(preset, change);
        TURNED_ON_NAMES.put(preset, names.length() > 0 ? names.toString() : text("チェックと選択", "checks and choices"));
        redraw.run();
        confirm(quoted(title) + text("をまとめてオンにしました", ": all on"), () -> undoPreset(preset, redraw), change.needsRestart());
    }

    /** Puts back what [preset] turned on, and only that, and [redraw]s the page. */
    private void undoPreset(int preset, Runnable redraw) {
        Presets.Change change = TURNED_ON.remove(preset);
        TURNED_ON_NAMES.remove(preset);
        if (change != null) change.undo(this);
        redraw.run();
    }

    /** A row of [name] with [detail] under it and [toggle] at its end, shown and read out as [state] says. */
    private View toggleRow(String name, TextView detail, Toggle toggle, BooleanSupplier state) {
        LinearLayout row = horizontal(dp(18), dp(12));
        LinearLayout words = vertical();
        words.addView(strong(name, TwitchStyle.TITLE, palette.text));
        words.addView(detail);
        row.addView(words, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        toggle.set(state.getAsBoolean(), true);
        LinearLayout.LayoutParams gap = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        gap.setMargins(dp(12), 0, 0, 0);
        row.addView(toggle, gap);
        ripple(row);
        row.setAccessibilityDelegate(new View.AccessibilityDelegate() {
            @Override
            public void onInitializeAccessibilityNodeInfo(View host, AccessibilityNodeInfo info) {
                super.onInitializeAccessibilityNodeInfo(host, info);
                Toggle.describe(info, state.getAsBoolean());
            }
        });
        return row;
    }

    /** Pausing ViolaTV: every feature stops, each switch keeps its value; what works from the start needs a restart. */
    private View pauseRow() {
        Toggle toggle = new Toggle(this, palette);
        View row = toggleRow(text("ViolaTV を一時停止", "Pause ViolaTV"), label(text("スイッチはそのままで、すべての機能を止めます。元の Twitch と比べたいときに使います。起動から効く機能は、再起動で止まります。",
                "Stops every feature and keeps the switches as they are, to compare with Twitch as it is. Features that work from the start stop after a restart."),
                TwitchStyle.BODY, palette.secondary), toggle, Settings::paused);
        row.setOnClickListener(v -> {
            boolean on = !Settings.paused();
            setPaused(toggle, on);
            confirm(on ? text("ViolaTV を一時停止しました", "ViolaTV is paused") : text("ViolaTV を再開しました", "ViolaTV carries on"),
                    () -> setPaused(toggle, !on), true);
        });
        return row;
    }

    private void setPaused(Toggle toggle, boolean on) {
        Settings.pause(this, on);
        toggle.set(on, true);
        if (directory != null) refreshDirectory();
    }

    /** The detailed log: on for 30 minutes, the minutes left under it; [save] shows once it has lines. */
    private View traceRow(View save) {
        Toggle toggle = new Toggle(this, palette);
        TextView detail = label(traceDetail(), TwitchStyle.BODY, palette.secondary);
        View row = toggleRow(text("詳しい記録をとる", "Record a detailed log"), detail, toggle, Trace::on);
        row.setOnClickListener(v -> {
            boolean on = !Trace.on();
            if (on) Trace.start(this);
            else Trace.stop(this);
            toggle.set(on, true);
            detail.setText(traceDetail());
            save.setVisibility(View.VISIBLE);
            confirm(on ? text("詳しい記録を始めました。30 分で止まります。", "Recording a detailed log; it stops after 30 minutes.")
                    : text("詳しい記録を止めました", "The detailed log is off"), null, false);
        });
        return row;
    }

    private String traceDetail() {
        int left = Trace.minutesLeft();
        return left > 0 ? text("記録中：あと " + left + " 分", "Recording: " + left + " min left")
                : text("30 分のあいだ、各機能が動いた様子をこの端末だけに記録します。アカウント・チャンネル・チャットの文は記録しません。不具合を報告するときに使います。",
                "For 30 minutes, records on this phone how each feature runs. No account, channel or chat text. For reporting a problem.");
    }

    /**
     * A feature set when patching: its name and 1-line summary (with expandable ⓘ details), or why this Twitch can't
     * have it, and at its end its state as a word, not an arrow or a switch (DESIGN-10).
     */
    View patchRow(int feature) {
        LinearLayout block = vertical();
        LinearLayout row = horizontal(dp(18), dp(8));
        row.setGravity(Gravity.CENTER_VERTICAL);
        boolean available = !patched.skipped(feature);
        LinearLayout words = vertical();
        String featureTitle = title(feature);
        words.addView(label(featureTitle, TwitchStyle.TITLE, available ? palette.text : palette.faint));
        String summary = available ? firstSentence(does(feature), japanese) : Health.why(patched, feature, japanese);
        words.addView(label(summary, TwitchStyle.BODY, available ? palette.secondary : palette.faint));
        row.addView(words, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        String extra = available ? detailsText(feature, japanese, false) : "";
        TextView detailsBody = null;
        if (!extra.isEmpty()) {
            boolean startOpen = searchMatchesCollapsedDetails(featureTitle + " " + summary, extra, activeSearchNeedle);
            detailsBody = label(extra, TwitchStyle.BODY, palette.secondary);
            detailsBody.setPadding(dp(18), 0, dp(18), dp(10));
            detailsBody.setVisibility(startOpen ? View.VISIBLE : View.GONE);
            row.addView(detailsInfoButton(featureTitle, detailsBody, startOpen));
        }
        TextView state = label(available ? text("オン", "On") : text("使えない", "Not available"), TwitchStyle.BODY, available ? palette.secondary : palette.faint);
        state.setPadding(dp(8), dp(2), 0, 0);
        row.addView(state);
        block.addView(row);
        if (detailsBody != null) block.addView(detailsBody);
        return block;
    }

    /**
     * A name and its value side by side while both fit on one line, the value under the name when they don't (a long
     * value, or a large font), so neither is squeezed to a few letters a line. The activity is made again when the
     * screen turns, which measures again.
     */
    private View infoRow(View parent, String name, String value) {
        LinearLayout row = horizontal(dp(18), dp(12));
        TextView title = strong(name, TwitchStyle.TITLE, palette.text);
        TextView shown = label(value, TwitchStyle.BODY, palette.secondary);
        int width = getResources().getDisplayMetrics().widthPixels;
        if (directory != null) width = Math.round(width * (parent == directoryRows ? DIRECTORY_SHARE : 1 - DIRECTORY_SHARE));
        int room = width - dp(18 + 18 + 16);
        boolean beside = title.getPaint().measureText(name) + shown.getPaint().measureText(value) <= room;
        row.setOrientation(beside ? LinearLayout.HORIZONTAL : LinearLayout.VERTICAL);
        row.addView(title, beside ? new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1) : matchWidth());
        row.addView(shown);
        return row;
    }

    private View sectionHeader(String name) {
        TextView header = strong(name, TwitchStyle.BODY, palette.header);
        header.setPadding(dp(18), dp(14), dp(18), dp(2));
        return header;
    }

    private View divider() {
        View line = new View(this);
        line.setBackgroundColor(palette.line);
        LinearLayout.LayoutParams size = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 1);
        size.setMargins(dp(18), dp(6), dp(18), dp(6));
        line.setLayoutParams(size);
        return line;
    }

    // endregion

    /** Shows [what] changed, with [undo] (none for null) and, for a change that needs one, a restart. */
    void confirm(String what, Runnable undo, boolean restart) {
        confirm(what, undo, restart, restart ? 2 * SNACK_MILLIS : SNACK_MILLIS);
    }

    void confirm(String what, Runnable undo, boolean restart, long duration) {
        if (dismissSnack != null) handler.removeCallbacks(dismissSnack);
        if (snack != null) root.removeView(snack);
        snack = null;
        dismissSnack = null;
        restartBand();
        // While the confirmation shows, hide the restart band so two bars with "Restart" never stack (QA 1.1.0, Q21-1).
        if (band != null) band.setVisibility(View.GONE);
        LinearLayout shown = horizontal(dp(14), dp(4));
        GradientDrawable back = new GradientDrawable();
        back.setColor(palette.snackBackground);
        back.setCornerRadius(dp(16));
        shown.setBackground(back);
        LinearLayout actions = horizontal(0, 0);
        actions.setGravity(Gravity.END | Gravity.CENTER_VERTICAL);
        boolean stacked = restart && undo != null || getResources().getConfiguration().fontScale > 1.25f;
        if (stacked) {
            shown.setOrientation(LinearLayout.VERTICAL);
            shown.setPadding(dp(16), dp(12), dp(12), dp(4));
        }
        shown.addView(label(what, TwitchStyle.BODY, palette.snackText), stacked ? matchWidth()
                : new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        Runnable hide = () -> {
            root.removeView(shown);
            if (snack == shown) {
                snack = null;
                dismissSnack = null;
                if (band != null) band.setVisibility(View.VISIBLE);
            }
        };
        if (undo != null) actions.addView(snackAction(text("元に戻す", "Undo"), v -> {
            handler.removeCallbacks(hide);
            undo.run();
            changed();
            hide.run();
        }));
        if (restart) actions.addView(snackAction(text("再起動", "Restart"), this.restart));
        if (restart || undo != null) shown.addView(actions, stacked ? matchWidth()
                : new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        FrameLayout.LayoutParams place = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                Gravity.BOTTOM);
        place.setMargins(dp(12), 0, dp(12), dp(18));
        root.addView(shown, place);
        snack = shown;
        dismissSnack = hide;
        handler.postDelayed(hide, duration);
    }

    /** The band's height, and the room the page leaves under its last row while it shows. */
    private static final int BAND_DP = 64;

    /**
     * While a change that applies after a restart waits for one, a band at the foot of every page of the settings says
     * so and restarts the app; Undo that brings the setting back takes the band away (DESIGN-7: the tag on the row said
     * a restart was needed, but the only way to it was far down the page about the patch, and the note's button left
     * after a few seconds).
     */
    void restartBand() {
        if (band != null) root.removeView(band);
        band = null;
        boolean waits = Settings.paused() != startPaused;
        for (int feature = 0; feature < Features.COUNT; feature++) waits |= Features.NEEDS_RESTART[feature] && Settings.switched(feature) != startSwitches[feature];
        int bottom = dp(24) + (waits ? dp(BAND_DP) : 0);
        page.setPadding(0, page.getPaddingTop(), 0, bottom);
        if (directoryRows != null) directoryRows.setPadding(0, 0, 0, bottom);
        if (!waits) return;
        LinearLayout shown = horizontal(dp(18), 0);
        shown.setMinimumHeight(dp(BAND_DP));
        shown.setBackgroundColor(palette.snackBackground);
        shown.addView(label(text("再起動すると反映される変更があります", "Some changes apply after a restart"), TwitchStyle.BODY, palette.snackText),
                new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        shown.addView(snackAction(text("再起動", "Restart"), restart));
        shown.setVisibility(snack != null ? View.GONE : View.VISIBLE);
        root.addView(shown, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.BOTTOM));
        band = shown;
    }

    /** The restart note is a label, not a second button. */
    private TextView restartTag() {
        TextView tag = label("↻ " + text("再起動で反映", "Applies after a restart"), 12, palette.secondary);
        LinearLayout.LayoutParams place = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        place.setMargins(0, dp(6), 0, 0);
        tag.setLayoutParams(place);
        return tag;
    }

    private TextView snackAction(String name, View.OnClickListener click) {
        TextView action = strong(name, TwitchStyle.BODY, palette.snackAction);
        action.setPadding(dp(12), 0, dp(4), 0);
        action.setMinHeight(dp(48));
        action.setGravity(Gravity.CENTER_VERTICAL);
        ripple(action);
        action.setOnClickListener(click);
        return action;
    }

    // region Usability helpers (1-line summary, details toggle, On-only chip, 2-pane/pinned preview, folded controls)

    /** Extracts the first sentence of [text], ignoring periods inside quotes or parentheses. */
    static String firstSentence(String text, boolean japanese) {
        if (text == null || text.isEmpty()) return "";
        int parens = 0;
        int jaQuotes = 0;
        boolean enQuote = false;
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (c == '(' || c == '（') parens++;
            else if ((c == ')' || c == '）') && parens > 0) parens--;
            else if (c == '「') jaQuotes++;
            else if (c == '」' && jaQuotes > 0) jaQuotes--;
            else if (c == '"') enQuote = !enQuote;
            else if (japanese && c == '。' && parens == 0 && jaQuotes == 0) {
                return i + 1 < text.length() ? text.substring(0, i + 1) : text;
            } else if (!japanese && c == '.' && parens == 0 && !enQuote && i + 1 < text.length() && text.charAt(i + 1) == ' ') {
                return text.substring(0, i + 1);
            }
        }
        return text;
    }

    static String remainderAfterFirstSentence(String full, String first) {
        if (full == null || first == null || first.length() >= full.length()) return "";
        return full.substring(first.length()).trim();
    }

    /** Patch rows already show the first sentence. Compact switches keep the whole paragraph in ⓘ. */
    static String detailsText(int feature, boolean japanese, boolean includeFirst) {
        String fullDoes = japanese ? Features.DOES_JA[feature] : Features.DOES_EN[feature];
        String rest = includeFirst ? fullDoes : remainderAfterFirstSentence(fullDoes, firstSentence(fullDoes, japanese));
        String not = japanese ? Features.DOES_NOT_JA[feature] : Features.DOES_NOT_EN[feature];
        StringBuilder hosts = new StringBuilder();
        for (int i = 0; i < Features.DESTINATION_FEATURE.length; i++) {
            if (Features.DESTINATION_FEATURE[i] != feature) continue;
            if (hosts.length() == 0) hosts.append(japanese ? "通信先：" : "Connects to:");
            hosts.append("\n• ").append(Features.DESTINATION_HOST[i]).append(" — ")
                    .append(japanese ? Features.DESTINATION_PURPOSE_JA[i] : Features.DESTINATION_PURPOSE_EN[i]);
        }
        StringBuilder out = new StringBuilder();
        if (!rest.isEmpty()) out.append(rest);
        if (not != null && !not.isEmpty()) {
            if (out.length() > 0) out.append("\n\n");
            out.append(japanese ? "補足・しないこと：" : "Notes & limits: ").append(not);
        }
        if (hosts.length() > 0) {
            if (out.length() > 0) out.append("\n\n");
            out.append(hosts);
        }
        return out.toString();
    }

    static boolean searchMatchesCollapsedDetails(String visible, String details, String needle) {
        return needle != null && !needle.isEmpty() && !normalize(visible).contains(needle) && normalize(details).contains(needle);
    }

    private String subtitle(int feature) {
        if (feature == Features.PLAYBACK_AUDIO_ONLY) return text("モバイル通信時や端末を伏せたとき", "On mobile data or when face down");
        if (feature == Features.PLAYBACK_WEAK_NETWORK) return text("映像が止まると一時的に音声のみで再生", "Use audio temporarily if video stalls");
        return "";
    }

    static boolean matchesFilter(int feature, boolean onOnly) {
        return !onOnly || Settings.switched(feature);
    }

    /** Features with >3 unconditional controls (and at least one choice or list) fold styling/advanced sub-options. */
    static boolean foldsSubControls(int feature) {
        int choices = 0;
        int lists = 0;
        int checks = 0;
        for (int c = 0; c < Features.CHOICE_COUNT; c++) {
            if (Features.CHOICE_FEATURE[c] == feature && Features.CHOICE_SHOWN_BY[c] < 0) choices++;
        }
        for (int k = 0; k < Features.CHECK_COUNT; k++) {
            if (Features.CHECK_FEATURE[k] == feature) checks++;
        }
        for (int l = 0; l < Features.LIST_COUNT; l++) {
            if (Features.LIST_FEATURE[l] == feature && Features.LIST_SHOWN_BY[l] < 0) lists++;
        }
        if (choices == 0 && lists == 0) return false;
        return choices + checks + lists > 3;
    }

    static boolean shouldRefreshPinnedPreview(int activeGroup, int feature, int layoutMode) {
        if (activeGroup != Features.GROUP[Features.PLAYBACK_LIVE_CAPTIONS]) return false;
        return feature == Features.PLAYBACK_LIVE_CAPTIONS
                || (feature == Features.PLAYBACK_HIDE_BUTTONS && layoutMode == PREVIEW_TWO_PANE);
    }

    static int anchorScrollY(int rowTop, int pagePaddingTop) {
        if (rowTop <= pagePaddingTop) return 0;
        return rowTop - Math.round(pagePaddingTop * PreviewFrame.FOLDED);
    }

    static int unconditionalChoiceOrder(int feature, int targetChoice) {
        int order = 0;
        for (int c = 0; c < targetChoice && c < Features.CHOICE_COUNT; c++) {
            if (Features.CHOICE_FEATURE[c] == feature && Features.CHOICE_SHOWN_BY[c] < 0) order++;
        }
        return order;
    }

    static boolean isPrimaryChoice(int feature, int choice, int shownBy, int unconditionalSeen) {
        if (feature == Features.PLAYBACK_LIVE_CAPTIONS) {
            return choice == Features.CHOICE_PLAYBACK_LIVE_CAPTIONS_ASR_SERVICE
                    || choice == Features.CHOICE_PLAYBACK_LIVE_CAPTIONS_MODEL
                    || choice == Features.CHOICE_PLAYBACK_LIVE_CAPTIONS_LANGUAGE
                    || choice == Features.CHOICE_PLAYBACK_LIVE_CAPTIONS_TRANSLATE_LANGUAGE;
        }
        if (feature == Features.DANMAKU_CHAT) {
            return choice == Features.CHOICE_DANMAKU_CHAT_SPEED
                    || choice == Features.CHOICE_DANMAKU_CHAT_SIZE
                    || choice == Features.CHOICE_DANMAKU_CHAT_OPACITY;
        }
        if (feature == Features.INTERFACE_WATCH) return false;
        if (shownBy >= 0) {
            return isPrimaryChoice(feature, shownBy, Features.CHOICE_SHOWN_BY[shownBy], unconditionalChoiceOrder(feature, shownBy));
        }
        return unconditionalSeen < 3;
    }

    static boolean isPrimaryCheck(int feature, int unconditionalSeen) {
        if (feature == Features.INTERFACE_WATCH) return false;
        return unconditionalSeen < 3;
    }

    static boolean isPrimaryList(int feature, int list, int shownBy, int unconditionalListSeen) {
        if (feature == Features.PLAYBACK_LIVE_CAPTIONS) {
            return list == Features.LIST_PLAYBACK_LIVE_CAPTIONS_DEEPGRAM_KEY
                    || list == Features.LIST_PLAYBACK_LIVE_CAPTIONS_OPENAI_KEY;
        }
        if (feature == Features.DANMAKU_CHAT) return false;
        if (feature == Features.INTERFACE_WATCH) return unconditionalListSeen < 3;
        if (shownBy >= 0) {
            return isPrimaryChoice(feature, shownBy, Features.CHOICE_SHOWN_BY[shownBy], unconditionalChoiceOrder(feature, shownBy));
        }
        return feature != Features.DANMAKU_TRANSLATE && unconditionalListSeen < 3;
    }

    /** 48x48dp accessible ⓘ button that toggles [detailsBody] inline. */
    TextView detailsInfoButton(String featureTitle, TextView detailsBody, boolean startOpen) {
        boolean[] open = {startOpen};
        TextView btn = strong("ⓘ", 19, open[0] ? palette.accent : palette.secondary);
        ripple(btn);
        btn.setGravity(Gravity.CENTER);
        btn.setMinWidth(dp(48));
        btn.setMinHeight(dp(48));
        btn.setLayoutParams(new LinearLayout.LayoutParams(dp(48), dp(48)));
        Runnable updateA11y = () -> {
            btn.setTextColor(open[0] ? palette.accent : palette.secondary);
            btn.setContentDescription(open[0]
                    ? text(featureTitle + "の詳細を閉じる", "Hide details for " + featureTitle)
                    : text(featureTitle + "の詳細を開く", "Show details for " + featureTitle));
        };
        updateA11y.run();
        btn.setOnClickListener(v -> {
            open[0] = !open[0];
            detailsBody.setVisibility(open[0] ? View.VISIBLE : View.GONE);
            updateA11y.run();
            v.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
        });
        return btn;
    }

    /** Expandable 48dp toggle header for folded styling & advanced sub-options. */
    TextView advancedControlsToggle(LinearLayout advancedControls, boolean startOpen) {
        boolean[] open = {startOpen};
        TextView toggle = strong("", TwitchStyle.BODY, palette.accent);
        toggle.setMinHeight(dp(48));
        toggle.setMinWidth(dp(48));
        toggle.setGravity(Gravity.CENTER_VERTICAL);
        toggle.setPadding(dp(18), dp(6), dp(18), dp(6));
        Runnable refresh = () -> {
            String label = open[0]
                    ? text("▴ 見た目と詳細設定を閉じる", "▴ Hide appearance & advanced")
                    : text("▾ 見た目と詳細設定", "▾ Appearance & advanced");
            toggle.setText(label);
            toggle.setContentDescription(label);
        };
        refresh.run();
        toggle.setOnClickListener(v -> {
            open[0] = !open[0];
            advancedControls.setVisibility(open[0] ? View.VISIBLE : View.GONE);
            refresh.run();
            v.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
        });
        return toggle;
    }

    /** Horizontal header strip holding the "On only" filter chip and optional pinned-preview collapse toggle. */
    View controlStrip(Runnable onFilterToggle, View trailingControl) {
        LinearLayout strip = horizontal(dp(18), dp(4));
        strip.addView(filterChip(onFilterToggle));
        if (trailingControl != null) {
            strip.addView(trailingControl, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        }
        return strip;
    }

    /** Nocturne-styled 48dp filter chip toggling [onOnly]. */
    TextView filterChip(Runnable onToggled) {
        TextView chip = strong("", TwitchStyle.BODY, palette.secondary);
        chip.setMinHeight(dp(48));
        chip.setMinWidth(dp(48));
        chip.setGravity(Gravity.CENTER);
        chip.setPadding(dp(14), dp(10), dp(14), dp(10));
        GradientDrawable bg = new GradientDrawable();
        bg.setCornerRadius(dp(24));
        chip.setBackground(bg);
        chip.setClipToOutline(true);
        ripple(chip);
        Runnable refresh = () -> {
            String label = onOnly ? text("✓ オンのみ", "✓ On only") : text("オンのみ", "On only");
            chip.setText(label);
            chip.setTextColor(onOnly ? palette.accent : palette.secondary);
            bg.setColor(onOnly ? palette.switchTrack : palette.field);
            bg.setStroke(Math.max(1, dp(1)), onOnly ? palette.accent : palette.stageEdge);
            chip.setContentDescription(label);
        };
        refresh.run();
        chip.setAccessibilityDelegate(new View.AccessibilityDelegate() {
            @Override
            public void onInitializeAccessibilityNodeInfo(View host, AccessibilityNodeInfo info) {
                super.onInitializeAccessibilityNodeInfo(host, info);
                info.setCheckable(true);
                info.setChecked(onOnly);
            }
        });
        chip.setOnClickListener(v -> {
            onOnly = !onOnly;
            refresh.run();
            v.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
            onToggled.run();
        });
        return chip;
    }

    /** 48dp chip collapsing or expanding the pinned top preview on phone portrait screens. */
    TextView previewToggleChip(Runnable syncPreview) {
        TextView btn = strong("", TwitchStyle.BODY, palette.accent);
        btn.setMinHeight(dp(48));
        btn.setMinWidth(dp(48));
        btn.setGravity(Gravity.END | Gravity.CENTER_VERTICAL);
        btn.setPadding(dp(8), dp(10), dp(8), dp(10));
        Runnable updateText = () -> {
            String label = previewCollapsed ? text("▾ 見本を表示", "▾ Show preview") : text("▴ 見本を隠す", "▴ Hide preview");
            btn.setText(label);
            btn.setContentDescription(label);
        };
        updateText.run();
        btn.setOnClickListener(v -> {
            previewCollapsed = !previewCollapsed;
            updateText.run();
            syncPreview.run();
            v.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
        });
        return btn;
    }

    private View emptyFilterNote() {
        TextView empty = label(text("オンになっている機能はありません。", "No features are turned on."), TwitchStyle.BODY, palette.secondary);
        empty.setPadding(dp(18), dp(12), dp(18), dp(12));
        return empty;
    }

    // endregion

    // region Small helpers

    private String text(String ja, String en) {
        return japanese ? ja : en;
    }

    /** [name] in the quotation marks of the language shown. */
    private String quoted(String name) {
        return japanese ? "「" + name + "」" : "“" + name + "”";
    }

    private String does(int feature) {
        return japanese ? Features.DOES_JA[feature] : Features.DOES_EN[feature];
    }

    private String doesNot(int feature) {
        return japanese ? Features.DOES_NOT_JA[feature] : Features.DOES_NOT_EN[feature];
    }

    /** The full registry labels remain searchable and are used in reports. */
    static String shortTitle(int feature, boolean japanese) {
        switch (feature) {
            case Features.PLAYBACK_DEFAULT_QUALITY: return japanese ? "再生開始時の画質" : "Starting quality";
            case Features.PLAYBACK_AUDIO_ONLY: return japanese ? "音声のみへの自動切替" : "Switch to audio only";
            case Features.PLAYBACK_BACKGROUND_AUDIO: return japanese ? "バックグラウンド再生" : "Background audio";
            case Features.PLAYBACK_MEDIA_NOTIFICATION: return japanese ? "再生通知の色" : "Playback notification color";
            case Features.PLAYBACK_RELOAD: return japanese ? "停止時に自動で再読み込み" : "Reload stalled streams";
            case Features.PLAYBACK_SPEED: return japanese ? "再生速度" : "Playback speed";
            case Features.PLAYBACK_SLEEP_TIMER: return japanese ? "スリープタイマー" : "Sleep timer";
            case Features.PLAYBACK_EVEN_SOUND: return japanese ? "音量を均一にする" : "Even out volume";
            case Features.PLAYBACK_LIVE_CAPTIONS: return japanese ? "リアルタイム字幕と翻訳" : "Live captions and translation";
            case Features.PLAYBACK_CHANNEL_MEMORY: return japanese ? "チャンネル別の設定を記憶" : "Remember channel settings";
            case Features.PLAYBACK_RAIDS: return japanese ? "レイドでの移動を止める" : "Stay after raids";
            case Features.PLAYBACK_FEED_AUTOPLAY: return japanese ? "プレビュー・クリップの自動再生を止める" : "Stop preview and clip autoplay";
            case Features.PLAYBACK_MUTE_LOCK: return japanese ? "消音と画面ロック" : "Mute and screen lock";
            case Features.PLAYBACK_GESTURES: return japanese ? "長押しランチャーと画面操作" : "Hold menu and gestures";
            case Features.PLAYBACK_HIDE_BUTTONS: return japanese ? "操作ボタンを隠す" : "Hide controls";
            case Features.PLAYBACK_VIDEO_STATS: return japanese ? "再生の統計" : "Playback statistics";
            case Features.PLAYBACK_LANDSCAPE: return japanese ? "横向きで再生" : "Start in landscape";
            case Features.PLAYBACK_KEEP_PLACE: return japanese ? "動画の続きから再生" : "Resume videos";
            case Features.PLAYBACK_VOD_CHAPTERS: return japanese ? "チャプター" : "Video chapters";
            case Features.PLAYBACK_CLIP_DOWNLOAD: return japanese ? "クリップの保存" : "Save clips";
            case Features.CHAT_LOOK: return japanese ? "チャットの文字と間隔" : "Chat text and spacing";
            case Features.INTERFACE_CLEAR_STAGE: return japanese ? "入力欄の横にプレイヤー操作を置く" : "Player controls beside chat";
            case Features.INTERFACE_CUSTOM_FONTS: return japanese ? "フォントと絵文字" : "Fonts and emoji";
            default: return japanese ? Features.TITLE_JA[feature] : Features.TITLE_EN[feature];
        }
    }

    private String searchTitles(int feature) {
        return title(feature) + "\n" + shortTitle(feature, japanese) + "\n" + favoriteName(feature);
    }

    private String title(int feature) {
        return japanese ? Features.TITLE_JA[feature] : Features.TITLE_EN[feature];
    }

    private String groupTitle(int group) {
        return japanese ? Features.GROUP_TITLE_JA[group] : Features.GROUP_TITLE_EN[group];
    }

    /**
     * What the search looks in for [feature]: its name, full description, doesNot, destinations, checks' names, and
     * search terms in both languages.
     */
    String searchable(int feature) {
        if (searchIndex == null) searchIndex = new String[Features.COUNT];
        if (searchIndex[feature] != null) return searchIndex[feature];
        StringBuilder words = new StringBuilder(searchTitles(feature)).append(' ').append(subtitle(feature)).append(' ').append(does(feature))
                .append(' ').append(doesNot(feature))
                .append(' ').append(Features.SEARCH_EN[feature]).append(' ').append(Features.SEARCH_JA[feature]);
        for (int check = 0; check < Features.CHECK_COUNT; check++) {
            if (Features.CHECK_FEATURE[check] == feature) words.append(' ').append(japanese ? Features.CHECK_TITLE_JA[check] : Features.CHECK_TITLE_EN[check]);
        }
        for (int i = 0; i < Features.DESTINATION_FEATURE.length; i++) {
            if (Features.DESTINATION_FEATURE[i] == feature) {
                words.append(' ').append(Features.DESTINATION_HOST[i]).append(' ')
                        .append(japanese ? Features.DESTINATION_PURPOSE_JA[i] : Features.DESTINATION_PURPOSE_EN[i]);
            }
        }
        searchIndex[feature] = normalize(words.toString());
        return searchIndex[feature];
    }

    private boolean hasSwitches(int group) {
        for (int feature = 0; feature < Features.COUNT; feature++) {
            if (Features.GROUP[feature] == group && patched.shown(feature) && Features.SWITCH[feature]) return true;
        }
        return false;
    }

    private View iconButton(String twitchIcon, int glyph, String description, View.OnClickListener click) {
        ImageView button = new ImageView(this);
        button.setImageDrawable(style.icon(twitchIcon, glyph, palette.text));
        button.setContentDescription(description);
        button.setPadding(dp(12), dp(12), dp(12), dp(12));
        if (glyph != Glyph.CLEAR) {
            button.setBackground(surface(palette.field, 24, palette.stageEdge));
            button.setClipToOutline(true);
            ripple(button);
        }
        button.setOnClickListener(click);
        button.setLayoutParams(new LinearLayout.LayoutParams(dp(48), dp(48)));
        return button;
    }

    private TextView label(CharSequence value, float sp, int color) {
        TextView view = new TextView(this);
        view.setText(value);
        view.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp);
        view.setTextColor(color);
        view.setTypeface(style.regular);
        view.setLineSpacing(0, 1.15f);
        CustomFonts.wrap(view);
        return view;
    }

    /** A title: Twitch's semibold. */
    private TextView strong(String value, float sp, int color) {
        TextView view = label(value, sp, color);
        view.setTypeface(style.semibold);
        return view;
    }

    private LinearLayout horizontal(int side, int vertical) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(side, vertical, side, vertical);
        row.setLayoutParams(matchWidth());
        return row;
    }

    private LinearLayout vertical() {
        LinearLayout column = new LinearLayout(this);
        column.setOrientation(LinearLayout.VERTICAL);
        return column;
    }

    private LinearLayout.LayoutParams matchWidth() {
        return new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
    }

    private int dp(float value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    // endregion
}
