package io.github.sabopura.violatv.ui;

import android.annotation.TargetApi;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.TextWatcher;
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

import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.function.BooleanSupplier;

import io.github.sabopura.violatv.chat.ChatSample;
import io.github.sabopura.violatv.ads.PlaylistProxy;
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
    private static final String STARTS = "starts";
    /** The way to start the ways to start's page opens at (a tile of the top's card). */
    private static final String EXTRA_START = "io.github.sabopura.violatv.start";
    private static final String SCROLLED = "scrolled";
    /** How many red and yellow features the top of the settings lists before "more". */
    private static final int INLINE = 3;
    private static final int EXPORT = 1;
    private static final int IMPORT = 2;
    private static final int TRACE = 3;
    private static final long SNACK_MILLIS = 4000;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private Palette palette;
    private TwitchStyle style;
    private Patched patched;
    private boolean japanese;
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
    private int focusFeature = -1;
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
        root = new FrameLayout(this);
        leftToRight(root);
        root.setBackgroundColor(palette.background);
        root.setOnApplyWindowInsetsListener((view, insets) -> {
            padForBars(view, insets, Build.VERSION.SDK_INT);
            return insets;
        });
        setContentView(root);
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
        int group = getIntent().getIntExtra(EXTRA_GROUP, -1);
        String screen = getIntent().getStringExtra(EXTRA_SCREEN);
        if (DESTINATIONS.equals(screen)) showDestinations();
        else if (LOG.equals(screen)) showLog();
        else if (HEALTH.equals(screen)) showHealth();
        else if (NOTIFICATIONS.equals(screen)) showNotifications();
        else if (STARTS.equals(screen)) showStarts();
        else if (getIntent().getBooleanExtra(EXTRA_SEARCH, false)) showSearch();
        // A group with no switch here (one that only names a patch, as Without signing in) has no page: the top opens (Q8-4).
        else if (group == Features.GROUP_CORE || group > 0 && switchesIn(group) > 0) showGroup(group);
        else showTop();
        restartBand();
    }

    @Override
    protected void onSaveInstanceState(Bundle state) {
        super.onSaveInstanceState(state);
        state.putInt(SCROLLED, scroll == null ? 0 : scroll.getScrollY());
    }

    /** Closed: the left-out lists kept for Undo go (QA 1.1.0, Q13b). */
    @Override
    protected void onDestroy() {
        Backup.forgetUndos();
        super.onDestroy();
    }

    /** A check that ends after this screen is gone keeps what it found and calls no screen. The app icon's channels and the favorite channels' job take what was set here. */
    @Override
    protected void onPause() {
        super.onPause();
        Update.listen(null);
        if (patched.applied(Features.INTERFACE_APP_SHORTCUTS)) AppShortcuts.refresh(this);
        if (patched.applied(Features.INTERFACE_WATCH)) Watch.refresh(this);
    }

    // region Screens

    private void showTop() {
        LinearLayout page = newPage();
        page.addView(bar("ViolaTV", v -> open(EXTRA_SEARCH, 1)));
        page.addView(masthead());
        Starts starts = new Starts(this, palette, style, japanese, patched);
        if (starts.any()) page.addView(Presets.offerStarts(this) ? starts.card(this::openStart, v -> putOffStarts()) : starts.row(v -> openScreen(STARTS)));
        if (patched.applied(Features.CORE_HEALTH)) page.addView(healthCard());
        if (patched.applied(Features.CORE_NOTIFICATION_CHECK)) page.addView(notificationsRow());
        boolean notice = patched.applied(Features.CORE_UPDATE_NOTICE);
        shownNewer = notice ? Update.newer(this) : null;
        if (shownNewer != null) page.addView(newVersionRow(shownNewer));
        String totals = Totals.line(this, japanese);
        if (totals != null) page.addView(infoRow(text("これまでに止めたもの", "Stopped so far"), totals));
        for (int group = 0; group < Features.GROUP_COUNT; group++) {
            if (group != Features.GROUP_CORE && switchesIn(group) > 0) page.addView(groupRow(group));
        }
        page.addView(divider());
        page.addView(groupRow(Features.GROUP_CORE));
        if (notice) Update.listen(this::heard);
        if (notice) Update.check(this);
    }

    /** A way to start tapped on the top's card: its page opens at it, to see what it turns on before it does (S23-13). */
    private void openStart(int preset) {
        startActivity(new Intent(this, SettingsActivity.class).putExtra(EXTRA_SCREEN, STARTS).putExtra(EXTRA_START, preset));
    }

    /** The top's card of the ways to start put off: it folds into a row. */
    private void putOffStarts() {
        Presets.startsOffered(this);
        showTop();
    }

    /**
     * The ways to start, each as its preset row with all it turns on, to pick another later. Opened from a tile of the
     * top's card, the page starts at that tile's way. Turning one on here folds the top's card into a row.
     */
    private void showStarts() {
        boolean first = scroll == null;
        LinearLayout page = newPage();
        page.addView(bar(text("始め方を選ぶ", "Ways to start"), null));
        TextView about = label(text("それぞれ、オンになる機能を書いています。「まとめてオンにする」を押すまで何も変わらず、オフにするものはありません。いくつ選んでもかまいません。",
                "Each says what it turns on. Nothing changes until you tap “Turn them all on”, and nothing is turned off. You can pick more than one."),
                TwitchStyle.BODY, palette.secondary);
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
        if (!isFinishing() && (snack == null || snack.getParent() == null) && !Objects.equals(shownNewer, Update.newer(this))) showTop();
    }

    /** Every feature's health, the worst first: errors, left out on this Twitch, working, off. */
    private void showHealth() {
        LinearLayout page = newPage();
        page.addView(bar(text("機能の健康診断", "Feature health"), null));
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
        page.addView(bar(text("通知の診断", "Notification check"), null));
        TextView about = label(text("Twitch の通知がこの端末に届くまでの各段階です。止めているものを押すと、元に戻す Android の設定を開きます。設定から戻ると読み直します。",
                "Each step Twitch's notifications take to this phone. Tap what stops them to open the Android setting that turns it back on; coming back reads them again."),
                TwitchStyle.BODY, palette.secondary);
        about.setPadding(dp(18), dp(4), dp(18), dp(8));
        page.addView(about);
        for (NotificationCheck.Line line : NotificationCheck.lines(this, patched.applied(Features.FIX_PUSH_NOTIFICATIONS), japanese)) page.addView(checkLine(line));
        // Twitch's own kinds, each with its Android switch: the unwanted ones go while the rest stay.
        page.addView(divider());
        page.addView(sectionHeader(text("Twitch の通知の種類", "Twitch's kinds of notifications")));
        TextView sorted = label(text("Twitch は通知をこの種類に分けて出します。要らない種類だけを Android でオフにできます。フォローしていないチャンネルの通知は「おすすめのコンテンツ」です。",
                "Twitch sorts its notifications into these kinds, and Android turns each off on its own. Channels you don't follow come as “Recommended Content”."),
                TwitchStyle.BODY, palette.secondary);
        sorted.setPadding(dp(18), dp(2), dp(18), dp(4));
        page.addView(sorted);
        for (NotificationCheck.Line kind : NotificationCheck.kinds(this, japanese)) {
            String action = NotificationCheck.unwanted(kind) ? text("オフにする", "Turn off") : kind.fix == NotificationCheck.NONE ? null : text("開く", "Open");
            View row = dotRow(kind.state, kind.title, kind.detail, action);
            if (kind.fix != NotificationCheck.NONE) row.setOnClickListener(v -> NotificationCheck.open(this, kind));
            page.addView(row);
        }
    }

    private void showGroup(int group) {
        int focused = getIntent().getIntExtra(EXTRA_FEATURE, -1);
        getIntent().removeExtra(EXTRA_FEATURE);
        PreviewFrame pinned = preview(group);
        LinearLayout page = pinned == null ? newPage() : newPage(bar(groupTitle(group), null), pinned);
        focusFeature = focused;
        if (pinned == null) page.addView(bar(groupTitle(group), null));
        for (int preset = 0; preset < Features.PRESET_COUNT; preset++) {
            if (Features.PRESET_GROUP[preset] == group && Presets.features(patched, preset) > 0) page.addView(presetRow(preset, () -> showGroup(group)));
        }
        Sections[] sections = Sections.of(group);
        if (sections == null) {
            for (int feature = 0; feature < Features.COUNT; feature++) {
                if (Features.GROUP[feature] == group && patched.shown(feature) && Features.SWITCH[feature]) page.addView(featureRow(feature));
            }
        } else {
            // A long page under its headings (DESIGN-5); a heading with nothing patched under it doesn't show.
            boolean first = true;
            for (Sections section : sections) {
                boolean headed = false;
                for (int feature : section.features) {
                    if (!patched.shown(feature)) continue;
                    if (!headed && !first) page.addView(divider());
                    if (!headed) page.addView(sectionHeader(text(section.ja, section.en)));
                    headed = true;
                    first = false;
                    page.addView(featureRow(feature));
                }
            }
        }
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
        page.addView(actionRow(text("設定を書き出す", "Export settings"), text("ファイルに保存して、入れ直したときや別の端末に持っていけます。プロキシに入れたアドレスと DeepL の鍵は含みません。",
                "Saves them to a file, for a reinstall or another phone. An address typed for the proxy and the DeepL key are left out."),
                v -> startActivityForResult(document(Intent.ACTION_CREATE_DOCUMENT, "application/json", "violatv-settings.json"), EXPORT)));
        page.addView(actionRow(text("設定を読み込む", "Import settings"), text("書き出したファイルから設定を戻します。", "Restores the settings from an exported file."),
                v -> startActivityForResult(document(Intent.ACTION_OPEN_DOCUMENT, "*/*", "violatv-settings.json"), IMPORT)));
        // In the colour of what changes everything at once, unlike the rows around it (DESIGN-10).
        page.addView(actionRow(text("すべて既定に戻す", "Reset everything"), text("すべてのスイッチ・選択・チェック・一覧を、最初の状態に戻します。", "Every switch, choice, check and list back to how it started."),
                v -> askReset(), palette.alertAction));
        page.addView(divider());
        page.addView(sectionHeader(text("通信と記録", "Connections and log")));
        page.addView(actionRow(text("通信先の一覧", "Where ViolaTV connects"), text("機能ごとに、Twitch のほかにつなぐ先とその理由を見られます。", "Each feature's hosts besides Twitch, and why."),
                v -> openScreen(DESTINATIONS)));
        page.addView(actionRow(text("ViolaTV の記録", "ViolaTV's log"), text("起動したときと、止まった機能の記録です。", "Each start, and each feature that stopped."), v -> openScreen(LOG)));
        View save = actionRow(text("詳しい記録を保存", "Save the detailed log"), text("ファイルにして、不具合の報告に添付できます。", "Saves it as a file, to attach to a problem report."),
                v -> startActivityForResult(document(Intent.ACTION_CREATE_DOCUMENT, "text/plain",
                        "violatv-log-" + new SimpleDateFormat("yyyyMMdd-HHmm", Locale.ROOT).format(new Date()) + ".txt"), TRACE));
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
        page.addView(infoRow(text("止まった機能", "Stopped features"), stopped.length() == 0 ? text("ありません", "None") : stopped.toString()));
        // The count the health card adds up to, and apart from it the plumbing, which has no row anywhere (DESIGN-8).
        int plumbing = 0;
        for (int feature = 0; feature < Features.COUNT; feature++) plumbing += patched.applied(feature) && Features.INTERNAL[feature] ? 1 : 0;
        int listed = patched.appliedCount() - plumbing;
        page.addView(infoRow(text("当てた機能", "Patched features"), text(listed + " 個（ほかに、裏で働く部品が " + plumbing + " 個）",
                listed + " (and " + plumbing + " working behind the others)")));
        page.addView(infoRow(text("ViolaTV の版", "ViolaTV version"), Features.VERSION));
    }

    private void showSearch() {
        LinearLayout page = newPage();
        page.addView(bar(text("設定を検索", "Search settings"), null));
        LinearLayout results = vertical();
        page.addView(searchField(results));
        page.addView(results);
    }

    /**
     * The preview pinned on [group]'s page, or null for a group without one. The player's shows only its buttons, which
     * one feature of some thirty hides: it sits under that feature's switch instead (DESIGN-11).
     */
    private PreviewFrame preview(int group) {
        if (group == Features.GROUP[Features.CHAT_LOOK]) return new ChatPreview(this, palette, style, japanese);
        if (group == Features.GROUP[Features.DANMAKU_CHAT]) return new DanmakuPreview(this, palette, style, japanese);
        if (group == Features.GROUP[Features.INTERFACE_AMOLED]) return new HomePreview(this, palette, style, japanese);
        return group == Features.GROUP[Features.INTERFACE_NOCTURNE] ? new NocturnePreview(this, palette, style, japanese) : null;
    }

    /** Redraws the preview, the preset rows and the band of a restart after a change. */
    private void changed() {
        if (preview != null) preview.invalidate();
        for (Runnable row : presetRows) row.run();
        restartBand();
    }

    private void showDestinations() {
        LinearLayout page = newPage();
        page.addView(bar(text("通信先の一覧", "Where ViolaTV connects"), null));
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
        page.addView(bar(text("ViolaTV の記録", "ViolaTV's log"), null));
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
        new AlertDialog.Builder(this, dialogTheme())
                .setTitle(text("不具合を報告", "Report a problem"))
                .setMessage(text("版・設定・ViolaTV の記録をまとめて送ります。アカウント・チャンネル・入力した言葉は含みません。GitHub では、送る前に中身を確かめて書き足せます。",
                        "Sends the versions, your settings and ViolaTV's log, with no account, channel or typed words. On GitHub you can read it and add to it before sending.") + traced)
                .setPositiveButton("GitHub", (dialog, which) -> copy(whole, Report.open(this, issue)))
                .setNeutralButton(text("ほかのアプリで送る", "Send another way"), (dialog, which) -> share(whole))
                .setNegativeButton(text("コピー", "Copy"), (dialog, which) -> copy(whole, false))
                .show();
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

    /** The system's file picker, to save a file of [type] named [name] or open one. */
    private Intent document(String action, String type, String name) {
        return new Intent(action).addCategory(Intent.CATEGORY_OPENABLE).setType(type).putExtra(Intent.EXTRA_TITLE, name);
    }

    @Override
    protected void onActivityResult(int request, int result, Intent data) {
        super.onActivityResult(request, result, data);
        Uri file = result == RESULT_OK && data != null ? data.getData() : null;
        // After the picker this screen resumes and builds its page again; the result shows on that page.
        if (file != null) handler.post(() -> moved(request, file));
    }

    /** Saves the settings or the detailed log to [file], or restores the settings from it, and says how it went. */
    private void moved(int request, Uri file) {
        if (request == TRACE) {
            boolean saved = Backup.write(this, file, Report.saved(getPackageName(), Report.device(this), patched, Journal.lines()));
            confirm(saved ? text("保存しました。GitHub の報告に添付してください。", "Saved. Attach it to your report on GitHub.") : text("保存できませんでした", "Couldn't save"), null, false);
            return;
        }
        // Only an import offers Undo: an export takes no snapshot (nor the left-out lists with it).
        String before = request == IMPORT ? Backup.current(this) : null;
        boolean saved = request == EXPORT && Backup.save(this, file);
        int set = request == IMPORT ? Backup.load(this, file) : -1;
        // Imported settings show on a page built again; an export leaves the page where it was.
        if (set >= 0) showGroup(Features.GROUP_CORE);
        String what = request == EXPORT ? (saved ? text("設定を書き出しました", "Settings exported") : text("書き出せませんでした", "Couldn't export"))
                : set >= 0 ? text(set + " 項目を読み込みました", set + " settings imported") : text("このファイルは読み込めませんでした", "Couldn't import this file");
        confirm(what, set >= 0 ? () -> undoAll(before) : null, set >= 0);
    }

    private void askReset() {
        new AlertDialog.Builder(this, dialogTheme())
                .setTitle(text("すべて既定に戻しますか？", "Reset everything?"))
                .setMessage(text("すべてのスイッチ・選択・チェック・一覧が、最初の状態に戻ります。止めた広告などの累計は残ります。",
                        "Every switch, choice, check and list goes back to how it started. The totals stay."))
                .setNegativeButton(text("やめる", "Cancel"), null)
                .setPositiveButton(text("戻す", "Reset"), (dialog, which) -> reset())
                .show();
    }

    private void reset() {
        String before = Backup.current(this);
        // A reset offers the ways to start again, its Undo only if they were offered before it.
        boolean offered = !Presets.offerStarts(this);
        Settings.reset(this);
        showGroup(Features.GROUP_CORE);
        confirm(text("すべて既定に戻しました", "Everything is back to its default"), () -> {
            if (offered) Presets.startsOffered(this);
            undoAll(before);
        }, true);
    }

    /** Puts back the settings saved in [before] and shows them. */
    private void undoAll(String before) {
        Backup.restore(this, before);
        showGroup(Features.GROUP_CORE);
    }

    /** A new page, scrolled where the page it replaces was once laid out (built again on a return: S23-5). */
    private LinearLayout newPage() {
        if (scroll != null) scrollTo = scroll.getScrollY();
        root.removeAllViews();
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
        ScrollView laidOut = scroll;
        laidOut.getViewTreeObserver().addOnGlobalLayoutListener(new android.view.ViewTreeObserver.OnGlobalLayoutListener() {
            @Override
            public void onGlobalLayout() {
                laidOut.getViewTreeObserver().removeOnGlobalLayoutListener(this);
                laidOut.scrollTo(0, y.getAsInt());
            }
        });
    }

    /**
     * A page whose [bar] and [pinned] preview stay at the top while the rest scrolls under them (the preview scrolls too
     * on a short screen). The preview sits over the scroll view (which keeps its height and pads its top for the open
     * preview) and folds in step with the scroll without relayouting, so scrolling never shifts the rows under the
     * finger (Q22-1). Once rows pass under the folded preview, a line and fade into the page's colour show them passing
     * under it (DESIGN-1).
     */
    private LinearLayout newPage(View bar, PreviewFrame pinned) {
        LinearLayout page = newPage();
        root.removeView(scroll);
        LinearLayout frame = vertical();
        frame.addView(bar);
        preview = pinned;
        // On a short screen (a phone on its side) the preview scrolls with the rows instead, so they keep room.
        boolean tall = getResources().getConfiguration().screenHeightDp >= 560;
        FrameLayout under = new FrameLayout(this);
        under.addView(scroll, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        if (tall) under.addView(pinned, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.TOP)); else page.addView(pinned, 0, matchWidth());
        LinearLayout edge = vertical();
        View line = new View(this);
        line.setBackgroundColor(palette.line);
        edge.addView(line, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, Math.max(1, dp(1))));
        View fade = new View(this);
        fade.setBackground(new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM, new int[] {palette.background, palette.background & 0x00FFFFFF}));
        edge.addView(fade, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(20)));
        edge.setAlpha(0);
        under.addView(edge, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.TOP));
        frame.addView(under, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1));
        root.addView(frame);
        ScrollView rows = scroll;
        if (tall) {
            page.setPadding(0, pinned.openHeight(getResources().getDisplayMetrics().widthPixels), 0, page.getPaddingBottom());
            Runnable sync = () -> {
                int y = rows.getScrollY();
                pinned.foldFor(y);
                edge.setTranslationY(pinned.shownHeight());
                edge.setAlpha(Math.min(1f, pinned.passedUnder(y) / (float) dp(12)));
            };
            pinned.addOnLayoutChangeListener((view, left, top, right, bottom, oldLeft, oldTop, oldRight, oldBottom) -> {
                int open = pinned.open();
                if (page.getPaddingTop() != open) page.setPadding(0, open, 0, page.getPaddingBottom());
                sync.run();
            });
            rows.setOnScrollChangeListener((view, x, y, oldX, oldY) -> sync.run());
        }
        return page;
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

    private void open(String extra, int value) {
        Intent intent = new Intent(this, SettingsActivity.class);
        if (extra.equals(EXTRA_SEARCH)) intent.putExtra(EXTRA_SEARCH, true);
        else intent.putExtra(EXTRA_GROUP, value);
        startActivity(intent);
    }

    // endregion

    // region Rows

    private View bar(String title, View.OnClickListener search) {
        // As Twitch's bar: the back icon 16dp from the edge, the title at 72dp.
        LinearLayout bar = horizontal(dp(4), dp(2));
        bar.setMinimumHeight(dp(56));
        bar.addView(iconButton("navigation_icon_back", Glyph.BACK, text("戻る", "Back"), v -> finish()));
        TextView name = strong(title, TwitchStyle.BAR, palette.text);
        name.setPadding(dp(20), 0, 0, 0);
        bar.addView(name, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        if (search != null) bar.addView(iconButton("search", Glyph.SEARCH, text("設定を検索", "Search settings"), search));
        return bar;
    }

    private View masthead() {
        int skipped = patched.skippedCount();
        boolean paused = Settings.paused();
        int stopped = stoppedCount();
        boolean alert = skipped > 0 || paused || stopped > 0;
        LinearLayout mast = horizontal(dp(16), dp(15));
        GradientDrawable fill = new GradientDrawable(GradientDrawable.Orientation.TL_BR,
                new int[] {alert ? palette.alertTop : palette.mastTop, alert ? palette.alertBottom : palette.mastBottom});
        fill.setCornerRadius(dp(12));
        fill.setStroke(dp(1), alert ? palette.alertEdge : palette.mastEdge);
        mast.setBackground(fill);
        ImageView mark = new ImageView(this);
        mark.setImageDrawable(new Mark());
        mark.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        mast.addView(mark, new LinearLayout.LayoutParams(dp(44), dp(44)));
        LinearLayout words = vertical();
        words.setPadding(dp(14), 0, 0, 0);
        words.addView(strong("ViolaTV", TwitchStyle.BAR, palette.text));
        String version = patched.twitchVersion();
        // The same count as the health card under it: features that work now, not every feature patched in.
        int working = Health.counts(patched)[Health.WORKING];
        words.addView(label(stopped > 0 ? text(stopped + " つの機能がエラーで止まりました。アプリを起動し直すと戻ります。", stopped + " feature(s) stopped after an error. Restarting the app brings them back.")
                : paused ? text("一時停止中です。スイッチはそのままで、どの機能も止まっています。", "Paused. Every feature is stopped; the switches keep their values.")
                : alert
                ? text("この版の Twitch では " + skipped + " つの機能が使えません。ほかはすべて動いています。",
                       skipped + " feature(s) do not work on this Twitch version. Everything else works.")
                : text(working + " 個の機能が動いています。\n" + Health.allIn(patched, true), working + " features are working.\n" + Health.allIn(patched, false)),
                TwitchStyle.BODY, alert ? palette.alertText : palette.mastText));
        TextView why = strong(stopped > 0 ? text("報告する", "Report it") : text("理由を見る", "See why"), TwitchStyle.BODY, palette.alertAction);
        why.setPadding(0, dp(6), 0, 0);
        why.setVisibility(stopped > 0 || alert && !paused ? View.VISIBLE : View.GONE);
        words.addView(why);
        mast.setOnClickListener(v -> {
            // Stopped features go straight to a report; left out ones to the health list, which says why for each.
            if (stopped > 0) report(Report.stopped());
            else if (patched.firstSkipped() >= 0) openScreen(HEALTH);
        });
        mast.addView(words, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        LinearLayout.LayoutParams margins = matchWidth();
        margins.setMargins(dp(18), dp(2), dp(18), dp(12));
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
        card.setPadding(dp(18), dp(2), dp(18), dp(8));
        LinearLayout head = horizontal(0, dp(4));
        head.addView(strong(text("機能の健康診断", "Feature health"), TwitchStyle.TITLE, palette.text), new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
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
    private View notificationsRow() {
        List<NotificationCheck.Line> lines = NotificationCheck.lines(this, patched.applied(Features.FIX_PUSH_NOTIFICATIONS), japanese);
        View row = dotRow(NotificationCheck.worst(lines), text("通知", "Notifications"), NotificationCheck.summary(lines, japanese), null);
        row.setOnClickListener(v -> openScreen(NOTIFICATIONS));
        return row;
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

    private View groupRow(int group) {
        LinearLayout row = horizontal(dp(18), dp(10));
        row.setMinimumHeight(dp(64));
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
        words.addView(strong(groupTitle(group), TwitchStyle.TITLE, palette.text));
        words.addView(label(japanese ? Features.GROUP_SUMMARY_JA[group] : Features.GROUP_SUMMARY_EN[group], TwitchStyle.BODY, palette.secondary));
        row.addView(words, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        int unavailable = patched.skippedIn(group);
        int changed = changedIn(group);
        String state = unavailable > 0 ? text(unavailable + " つ使えません", unavailable + " not available")
                : changed > 0 ? text(changed + " 項目変更", changed + " changed") : "";
        if (!state.isEmpty()) row.addView(label("● " + state, TwitchStyle.BODY, unavailable > 0 ? palette.alertAction : palette.accent));
        row.setOnClickListener(v -> open(EXTRA_GROUP, group));
        return row;
    }

    private View featureRow(int feature) {
        boolean available = !patched.skipped(feature);
        LinearLayout block = vertical();
        if (feature == focusFeature) {
            block.setBackgroundColor(palette.mastTop);
            scrollAfterLayout(block::getTop);
        }
        LinearLayout row = horizontal(dp(18), dp(12));
        block.addView(row);
        LinearLayout words = vertical();
        words.addView(strong(title(feature), TwitchStyle.TITLE, available ? palette.text : palette.faint));
        words.addView(label(available ? does(feature) : Health.why(patched, feature, japanese), TwitchStyle.BODY, available ? palette.secondary : palette.faint));
        if (Features.NEEDS_RESTART[feature] && available) words.addView(restartTag());
        if (Health.of(patched, feature) == Health.STOPPED) words.addView(label(Health.why(patched, feature, japanese), TwitchStyle.BODY, palette.alertAction));
        row.addView(words, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        if (!Features.SWITCH[feature]) return block;
        // The feature's choices, checks and lists, shown while its switch is on; a list that belongs to one
        // value of a choice shows only while the choice has it. They stand in from the switch's edge, a line at their
        // side, so they read as the feature's own (DESIGN-4).
        LinearLayout choices = vertical();
        if (feature == Features.PLAYBACK_HIDE_BUTTONS && available) {
            PlayerPreview buttons = new PlayerPreview(this, palette, style, japanese);
            choices.addView(buttons, matchWidth());
            preview = buttons;
        }
        CaptionPreview captionPreview = null;
        if (feature == Features.PLAYBACK_LIVE_CAPTIONS && available) {
            captionPreview = new CaptionPreview(this, palette, style, japanese);
            choices.addView(captionPreview, matchWidth());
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
        for (int choice = 0; choice < Features.CHOICE_COUNT; choice++) {
            if (Features.CHOICE_FEATURE[choice] != feature || !available) continue;
            View picker = choiceRow(choice, showLists);
            choices.addView(picker);
            int by = Features.CHOICE_SHOWN_BY[choice];
            String when = Features.CHOICE_SHOWN_WHEN[choice];
            if (by >= 0) shows.add(() -> picker.setVisibility(when.equals(Settings.choice(by)) ? View.VISIBLE : View.GONE));
            if (choice == Features.CHOICE_CHAT_TRANSLATE_STYLE) choices.addView(translateSample(shows));
            if (choice == Features.CHOICE_PLAYBACK_LIVE_CAPTIONS_MODEL) {
                // On-device model download/delete & cloud API key readiness right under model choice.
                TextView status = label("", TwitchStyle.BODY, palette.secondary);
                status.setPadding(dp(18), dp(2), dp(18), dp(8));
                choices.addView(status);

                TextView action = label("", TwitchStyle.BODY, palette.text);
                action.setTypeface(style.semibold);
                action.setGravity(Gravity.CENTER);
                action.setMinHeight(dp(48));
                action.setPadding(dp(16), dp(10), dp(16), dp(10));
                GradientDrawable btnBg = new GradientDrawable();
                btnBg.setColor(palette.field);
                btnBg.setStroke(dp(1), palette.accent);
                btnBg.setCornerRadius(dp(10));
                action.setBackground(btnBg);
                LinearLayout.LayoutParams actionLp = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                actionLp.setMargins(dp(18), 0, dp(18), dp(12));
                choices.addView(action, actionLp);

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
            if (Features.CHECK_FEATURE[check] == feature && available) choices.addView(checkRow(check));
        }
        for (int list = 0; list < Features.LIST_COUNT; list++) {
            if (Features.LIST_FEATURE[list] != feature || !available) continue;
            View field = listRow(list, showLists);
            choices.addView(field);
            int by = Features.LIST_SHOWN_BY[list];
            String when = Features.LIST_SHOWN_WHEN[list];
            if (by >= 0) shows.add(() -> field.setVisibility(when.equals(Settings.choice(by)) ? View.VISIBLE : View.GONE));
        }
        if (feature == Features.ADS_PLAYLIST_PROXY && available) {
            TextView status = label("", TwitchStyle.BODY, palette.secondary);
            status.setPadding(dp(18), 0, dp(18), dp(12));
            choices.addView(status);
            shows.add(() -> PlaylistProxy.status(japanese, status));
        }
        if (feature == Features.CHAT_TRANSLATE && available) {
            // Whether this phone translates by itself, and why not, read again after each change of its settings.
            TextView status = label("", TwitchStyle.BODY, palette.secondary);
            status.setPadding(dp(18), 0, dp(18), dp(12));
            choices.addView(status);
            shows.add(() -> Translate.status(this, japanese, status));
        }
        showLists.run();
        if (choices.getChildCount() > 0) {
            choices.setPadding(dp(14), 0, 0, dp(4));
            choices.setBackground(new SideLine(palette.line, dp(18), dp(2)));
        }
        choices.setVisibility(Settings.switched(feature) ? View.VISIBLE : View.GONE);
        block.addView(choices);
        Toggle toggle = new Toggle(this, palette);
        toggle.set(Settings.switched(feature), available);
        LinearLayout.LayoutParams gap = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        gap.setMargins(dp(12), 0, 0, 0);
        row.addView(toggle, gap);
        row.setEnabled(available);
        row.setAccessibilityDelegate(new View.AccessibilityDelegate() {
            @Override
            public void onInitializeAccessibilityNodeInfo(View host, AccessibilityNodeInfo info) {
                super.onInitializeAccessibilityNodeInfo(host, info);
                Toggle.describe(info, Settings.switched(feature));
            }
        });
        row.setOnClickListener(v -> {
            boolean on = !Settings.switched(feature);
            Settings.set(this, feature, on);
            toggle.set(on, true);
            choices.setVisibility(on ? View.VISIBLE : View.GONE);
            changed();
            if (on && feature == Features.INTERFACE_WATCH) Watch.askToNotify(this);
            if (on && feature == Features.PLAYBACK_LIVE_CAPTIONS) LiveCaptions.resumeFromSettings(this);
            String what = quoted(title(feature)) + (on ? text("をオンにしました", " is on") : text("をオフにしました", " is off"));
            confirm(what, () -> {
                Settings.set(this, feature, !on);
                onResume();
            }, Features.NEEDS_RESTART[feature]);
        });
        return block;
    }

    /**
     * A choice as Twitch's preferences show one: its name, then a box with the picked option and a
     * drop-down triangle; a tap drops the options down under the box.
     */
    private View choiceRow(int choice, Runnable changed) {
        if (Features.CHOICE_SLIDER[choice]) return sliderRow(choice, changed);
        LinearLayout block = vertical();
        block.setPadding(dp(18), 0, dp(18), dp(12));
        String title = japanese ? Features.CHOICE_TITLE_JA[choice] : Features.CHOICE_TITLE_EN[choice];
        TextView heading = strong(title, TwitchStyle.BODY, palette.text);
        // The box below reads the title with its value, so TalkBack stops once per choice, not on the title too.
        heading.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        block.addView(heading);
        LinearLayout box = horizontal(dp(8), dp(6));
        box.setMinimumHeight(dp(48));
        GradientDrawable back = new GradientDrawable();
        back.setColor(palette.choiceBox);
        back.setCornerRadius(dp(4));
        box.setBackground(back);
        LinearLayout.LayoutParams place = matchWidth();
        place.setMargins(0, dp(6), 0, 0);
        box.setLayoutParams(place);
        TextView picked = label(optionLabel(choice, Settings.choice(choice)), TwitchStyle.TITLE, palette.text);
        picked.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        box.addView(picked, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        ImageView drop = new ImageView(this);
        drop.setImageDrawable(style.icon("ic_arrow_drop_down", Glyph.DROP, palette.text));
        drop.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        box.addView(drop, new LinearLayout.LayoutParams(dp(24), dp(24)));
        box.setOnClickListener(v -> dropDown(choice, box, picked, changed));
        // TalkBack reads the box with its name above it ("Quality, Source (best), drop-down list"), not the picked option alone.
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
                    slider.setProgress(Arrays.asList(values).indexOf(was));
                    picked.setText(optionLabel(choice, was));
                    changed.run();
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
            changed();
            confirm(text("「" + name + "」" + (on ? "にチェックを入れました" : "のチェックを外しました"), name + (on ? " is ticked" : " is unticked")), () -> {
                Settings.tick(this, check, !on);
                tick.set(!on);
                changed();
            }, false);
        });
        return row;
    }

    /**
     * A list as a text field under its name: one entry per line, saved as it is typed; the hint says
     * what goes in it.
     */
    private View listRow(int list, Runnable onChanged) {
        LinearLayout block = vertical();
        block.setPadding(dp(18), 0, dp(18), dp(12));
        block.addView(strong(japanese ? Features.LIST_TITLE_JA[list] : Features.LIST_TITLE_EN[list], TwitchStyle.BODY, palette.text));
        EditText field = new EditText(this);
        field.setHint(japanese ? Features.LIST_HINT_JA[list] : Features.LIST_HINT_EN[list]);
        field.setHintTextColor(palette.secondary);
        field.setTextColor(palette.text);
        field.setTextSize(TypedValue.COMPLEX_UNIT_SP, TwitchStyle.TITLE);
        field.setTypeface(style.regular);
        field.setMinLines(2);
        field.setGravity(Gravity.TOP | Gravity.START);
        field.setText(String.join("\n", Settings.words(list)));
        GradientDrawable back = new GradientDrawable();
        back.setColor(palette.choiceBox);
        back.setCornerRadius(dp(4));
        field.setBackground(back);
        field.setPadding(dp(8), dp(8), dp(8), dp(8));
        LinearLayout.LayoutParams place = matchWidth();
        place.setMargins(0, dp(6), 0, 0);
        field.setLayoutParams(place);
        field.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) { }
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) { }
            @Override public void afterTextChanged(Editable s) {
                Settings.keep(SettingsActivity.this, list, s.toString());
                onChanged.run();
            }
        });
        block.addView(field);
        return block;
    }

    /** The options of [choice] under [box]; picking one saves it, shows it in [picked] and tells [changed]. */
    private void dropDown(int choice, View box, TextView picked, Runnable changed) {
        String[] values = Features.CHOICE_VALUES[choice];
        ListPopupWindow options = new ListPopupWindow(this);
        options.setAnchorView(box);
        options.setWidth(box.getWidth());
        options.setModal(true);
        GradientDrawable back = new GradientDrawable();
        back.setColor(palette.background);
        back.setCornerRadius(dp(4));
        options.setBackgroundDrawable(back);
        options.setAdapter(new ArrayAdapter<String>(this, 0, values) {
            @Override public View getView(int position, View reused, ViewGroup parent) {
                TextView option = label(optionLabel(choice, values[position]), TwitchStyle.TITLE, palette.text);
                option.setMinHeight(dp(48));
                option.setGravity(Gravity.CENTER_VERTICAL);
                option.setPadding(dp(8), dp(6), dp(8), dp(6));
                return option;
            }
        });
        options.setOnItemClickListener((list, view, position, id) -> {
            options.dismiss();
            String before = Settings.choice(choice);
            Settings.choose(this, choice, values[position]);
            picked.setText(optionLabel(choice, values[position]));
            changed.run();
            String name = japanese ? Features.CHOICE_TITLE_JA[choice] : Features.CHOICE_TITLE_EN[choice];
            confirm(text("「" + name + "」を「" + optionLabel(choice, values[position]) + "」にしました",
                    name + " is " + optionLabel(choice, values[position])), () -> {
                Settings.choose(this, choice, before);
                picked.setText(optionLabel(choice, before));
                changed.run();
            }, false);
        });
        options.show();
    }

    private String optionLabel(int choice, String value) {
        int at = Arrays.asList(Features.CHOICE_VALUES[choice]).indexOf(value);
        return (japanese ? Features.CHOICE_LABELS_JA : Features.CHOICE_LABELS_EN)[choice][at];
    }

    private View searchField(LinearLayout results) {
        EditText field = new EditText(this);
        field.setHint(text("機能の名前や説明", "Feature name or description"));
        field.setHintTextColor(palette.secondary);
        field.setTextColor(palette.text);
        field.setTextSize(TypedValue.COMPLEX_UNIT_SP, TwitchStyle.TITLE);
        field.setTypeface(style.regular);
        field.setSingleLine(true);
        field.setMinHeight(dp(48));
        GradientDrawable back = new GradientDrawable();
        back.setColor(palette.field);
        back.setCornerRadius(dp(6));
        field.setBackground(back);
        field.setPadding(dp(12), dp(8), dp(12), dp(8));
        LinearLayout.LayoutParams margins = matchWidth();
        margins.setMargins(dp(18), dp(2), dp(18), dp(10));
        field.setLayoutParams(margins);
        field.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) { }
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) { }
            @Override public void afterTextChanged(Editable s) {
                found(results, s.toString().trim().toLowerCase(Locale.ROOT));
            }
        });
        field.requestFocus();
        return field;
    }

    /** Fills [results] with the presets and features whose name or description holds [needle]. */
    private void found(LinearLayout results, String needle) {
        results.removeAllViews();
        presetRows.clear();
        if (needle.isEmpty()) return;
        for (int preset = 0; preset < Features.PRESET_COUNT; preset++) {
            String words = (text(Features.PRESET_TITLE_JA[preset], Features.PRESET_TITLE_EN[preset]) + " "
                    + text(Features.PRESET_DOES_JA[preset], Features.PRESET_DOES_EN[preset])).toLowerCase(Locale.ROOT);
            if (Presets.features(patched, preset) > 0 && words.contains(needle)) results.addView(presetRow(preset, () -> found(results, needle)));
        }
        for (int feature = 0; feature < Features.COUNT; feature++) {
            if (patched.shown(feature) && !Features.INTERNAL[feature] && searchable(feature).contains(needle)) {
                results.addView(Features.SWITCH[feature] ? featureRow(feature) : patchRow(feature));
            }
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
        LinearLayout row = vertical();
        row.setPadding(dp(18), dp(12), dp(18), dp(12));
        row.addView(strong(title, TwitchStyle.TITLE, palette.text));
        row.addView(label(text(Features.PRESET_DOES_JA[preset], Features.PRESET_DOES_EN[preset]), TwitchStyle.BODY, palette.secondary));
        TextView state = label("", TwitchStyle.BODY, palette.secondary);
        state.setPadding(0, dp(6), 0, 0);
        row.addView(state);
        TextView button = strong("", TwitchStyle.BODY, palette.accent);
        button.setMinHeight(dp(48));
        button.setGravity(Gravity.CENTER);
        button.setPadding(dp(16), 0, dp(16), 0);
        GradientDrawable frame = new GradientDrawable();
        frame.setStroke(Math.max(1, dp(1)), palette.accent);
        frame.setCornerRadius(dp(24));
        button.setBackground(frame);
        LinearLayout.LayoutParams place = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        place.setMargins(0, dp(8), 0, 0);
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
            Settings.pause(this, on);
            toggle.set(on, true);
            confirm(on ? text("ViolaTV を一時停止しました", "ViolaTV is paused") : text("ViolaTV を再開しました", "ViolaTV carries on"), () -> {
                Settings.pause(this, !on);
                toggle.set(!on, true);
            }, true);
        });
        return row;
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
     * A feature set when patching: its name and what it does, or why this Twitch can't have it, and at its end its state
     * as a word, not an arrow or a switch: nothing here is tapped (DESIGN-10).
     */
    private View patchRow(int feature) {
        LinearLayout row = horizontal(dp(18), dp(8));
        row.setGravity(Gravity.TOP);
        boolean available = !patched.skipped(feature);
        LinearLayout words = vertical();
        words.addView(label(title(feature), TwitchStyle.TITLE, available ? palette.text : palette.faint));
        words.addView(label(available ? does(feature) : Health.why(patched, feature, japanese), TwitchStyle.BODY, available ? palette.secondary : palette.faint));
        row.addView(words, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        TextView state = label(available ? text("オン", "On") : text("使えない", "Not available"), TwitchStyle.BODY, available ? palette.secondary : palette.faint);
        state.setPadding(dp(12), dp(2), 0, 0);
        row.addView(state);
        return row;
    }

    /**
     * A name and its value side by side while both fit on one line, the value under the name when they don't (a long
     * value, or a large font), so neither is squeezed to a few letters a line. The activity is made again when the
     * screen turns, which measures again.
     */
    private View infoRow(String name, String value) {
        LinearLayout row = horizontal(dp(18), dp(12));
        TextView title = strong(name, TwitchStyle.TITLE, palette.text);
        TextView shown = label(value, TwitchStyle.BODY, palette.secondary);
        int room = getResources().getDisplayMetrics().widthPixels - dp(18 + 18 + 16);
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
    private void confirm(String what, Runnable undo, boolean restart) {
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
        back.setCornerRadius(dp(6));
        shown.setBackground(back);
        shown.addView(label(what, TwitchStyle.BODY, palette.snackText), new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        Runnable hide = () -> {
            root.removeView(shown);
            if (snack == shown) {
                snack = null;
                dismissSnack = null;
                if (band != null) band.setVisibility(View.VISIBLE);
            }
        };
        if (undo != null) shown.addView(snackAction(text("元に戻す", "Undo"), v -> {
            handler.removeCallbacks(hide);
            undo.run();
            changed();
            hide.run();
        }));
        if (restart) shown.addView(snackAction(text("再起動", "Restart"), this.restart));
        FrameLayout.LayoutParams place = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                Gravity.BOTTOM);
        place.setMargins(dp(12), 0, dp(12), dp(18));
        root.addView(shown, place);
        snack = shown;
        dismissSnack = hide;
        handler.postDelayed(hide, restart ? 2 * SNACK_MILLIS : SNACK_MILLIS);
    }

    /** The band's height, and the room the page leaves under its last row while it shows. */
    private static final int BAND_DP = 64;

    /**
     * While a change that applies after a restart waits for one, a band at the foot of every page of the settings says
     * so and restarts the app; Undo that brings the setting back takes the band away (DESIGN-7: the tag on the row said
     * a restart was needed, but the only way to it was far down the page about the patch, and the note's button left
     * after a few seconds).
     */
    private void restartBand() {
        if (band != null) root.removeView(band);
        band = null;
        boolean waits = Settings.paused() != startPaused;
        for (int feature = 0; feature < Features.COUNT; feature++) waits |= Features.NEEDS_RESTART[feature] && Settings.switched(feature) != startSwitches[feature];
        page.setPadding(0, page.getPaddingTop(), 0, dp(24) + (waits ? dp(BAND_DP) : 0));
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

    /** The tag of a feature that applies after a restart: framed, so it doesn't read as one more line of its description. */
    private TextView restartTag() {
        TextView tag = label("↻ " + text("再起動で反映", "Applies after a restart"), 12, palette.secondary);
        GradientDrawable frame = new GradientDrawable();
        frame.setStroke(Math.max(1, dp(1)), palette.faint);
        frame.setCornerRadius(dp(4));
        tag.setBackground(frame);
        tag.setPadding(dp(6), dp(1), dp(6), dp(2));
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
        action.setOnClickListener(click);
        return action;
    }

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

    private String title(int feature) {
        return japanese ? Features.TITLE_JA[feature] : Features.TITLE_EN[feature];
    }

    private String groupTitle(int group) {
        return japanese ? Features.GROUP_TITLE_JA[group] : Features.GROUP_TITLE_EN[group];
    }

    /**
     * What the search looks in for [feature]: its name and description, its checks' names, and the words Twitch's own
     * screens use for what it changes (in both languages, as Twitch may show them in either) and its earlier names.
     */
    private String searchable(int feature) {
        StringBuilder words = new StringBuilder(title(feature)).append(' ').append(does(feature))
                .append(' ').append(Features.SEARCH_EN[feature]).append(' ').append(Features.SEARCH_JA[feature]);
        for (int check = 0; check < Features.CHECK_COUNT; check++) {
            if (Features.CHECK_FEATURE[check] == feature) words.append(' ').append(japanese ? Features.CHECK_TITLE_JA[check] : Features.CHECK_TITLE_EN[check]);
        }
        return words.toString().toLowerCase(Locale.ROOT);
    }

    /** How many of [group]'s features this app has a switch for. */
    private int switchesIn(int group) {
        int switches = 0;
        for (int feature = 0; feature < Features.COUNT; feature++) {
            if (Features.GROUP[feature] == group && patched.shown(feature) && Features.SWITCH[feature]) switches++;
        }
        return switches;
    }

    private int changedIn(int group) {
        int changed = 0;
        for (int feature = 0; feature < Features.COUNT; feature++) {
            if (Features.GROUP[feature] == group && patched.shown(feature) && Features.SWITCH[feature]
                    && Settings.switched(feature) != Features.DEFAULT_ON[feature]) changed++;
        }
        return changed;
    }

    private View iconButton(String twitchIcon, int glyph, String description, View.OnClickListener click) {
        ImageView button = new ImageView(this);
        button.setImageDrawable(style.icon(twitchIcon, glyph, palette.text));
        button.setContentDescription(description);
        button.setPadding(dp(12), dp(12), dp(12), dp(12));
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
