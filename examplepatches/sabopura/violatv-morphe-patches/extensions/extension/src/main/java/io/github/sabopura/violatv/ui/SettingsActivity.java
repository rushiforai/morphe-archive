package io.github.sabopura.violatv.ui;

import android.annotation.TargetApi;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.TypedValue;
import android.view.Gravity;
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
import android.widget.TextView;

import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.function.BooleanSupplier;

import io.github.sabopura.violatv.core.Backup;
import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Journal;
import io.github.sabopura.violatv.core.Patched;
import io.github.sabopura.violatv.core.Report;
import io.github.sabopura.violatv.core.Restart;
import io.github.sabopura.violatv.core.Settings;
import io.github.sabopura.violatv.core.Totals;
import io.github.sabopura.violatv.core.Trace;

/**
 * ViolaTV's settings: a masthead and the groups, then each group's switches (design "G+F", agreed
 * 2026-11-24). A group and the search each open as their own screen, so Back is Android's own,
 * predictive animation included. Only features this app was patched with appear; one left out on
 * this Twitch version shows greyed with the reason. A feature's choices show under its switch while
 * it is on, each in a box that drops down its options, as Twitch's own preferences do. A change saves
 * at once and offers to undo it. The pages of the chat, the danmaku, the player and Home pin a preview under
 * the bar that redraws after each change (goal S2). The page about the patch also keeps the settings
 * themselves: pause, export, import and reset, the list of hosts, ViolaTV's log, the detailed log, a problem report, a restart.
 */
public final class SettingsActivity extends Activity {
    private static final String EXTRA_GROUP = "io.github.sabopura.violatv.group";
    private static final String EXTRA_SEARCH = "io.github.sabopura.violatv.search";
    private static final String EXTRA_SCREEN = "io.github.sabopura.violatv.screen";
    private static final String DESTINATIONS = "destinations";
    private static final String LOG = "log";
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
    /** The preview pinned on this page, or null. */
    private View preview;
    /** Restarts the app (Restart): one line, as it ends this process before anything after it could run. */
    private final View.OnClickListener restart = v -> Restart.now(this, () -> Runtime.getRuntime().exit(0));

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        palette = Palette.of(this);
        style = TwitchStyle.of(this);
        patched = Patched.read();
        japanese = "ja".equals(Locale.getDefault().getLanguage());
        root = new FrameLayout(this);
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
        else if (getIntent().getBooleanExtra(EXTRA_SEARCH, false)) showSearch();
        else if (group >= 0) showGroup(group);
        else showTop();
    }

    // region Screens

    private void showTop() {
        LinearLayout page = newPage();
        page.addView(bar("ViolaTV", v -> open(EXTRA_SEARCH, 1)));
        page.addView(masthead());
        String totals = Totals.line(this, japanese);
        if (totals != null) page.addView(infoRow(text("これまでに止めたもの", "Stopped so far"), totals));
        for (int group = 0; group < Features.GROUP_COUNT; group++) {
            if (group != Features.GROUP_CORE && switchesIn(group) > 0) page.addView(groupRow(group));
        }
        page.addView(divider());
        page.addView(groupRow(Features.GROUP_CORE));
    }

    private void showGroup(int group) {
        View pinned = preview(group);
        LinearLayout page = pinned == null ? newPage() : newPage(bar(groupTitle(group), null), pinned);
        if (pinned == null) page.addView(bar(groupTitle(group), null));
        for (int feature = 0; feature < Features.COUNT; feature++) {
            if (Features.GROUP[feature] == group && patched.shown(feature) && Features.SWITCH[feature]) page.addView(featureRow(feature));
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
        page.addView(actionRow(text("設定を書き出す", "Export settings"), text("ファイルに保存して、入れ直したときや別の端末に持っていけます。プロキシに入れたアドレスは含みません。",
                "Saves them to a file, for a reinstall or another phone. An address typed for the proxy is left out."),
                v -> startActivityForResult(document(Intent.ACTION_CREATE_DOCUMENT, "application/json", "violatv-settings.json"), EXPORT)));
        page.addView(actionRow(text("設定を読み込む", "Import settings"), text("書き出したファイルから設定を戻します。", "Restores the settings from an exported file."),
                v -> startActivityForResult(document(Intent.ACTION_OPEN_DOCUMENT, "*/*", "violatv-settings.json"), IMPORT)));
        page.addView(actionRow(text("すべて既定に戻す", "Reset everything"), text("すべてのスイッチ・選択・チェック・一覧を、最初の状態に戻します。", "Every switch, choice, check and list back to how it started."),
                v -> askReset()));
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
                "Sends the versions, settings and log as text with the app you pick. No account, channel or typed words."), v -> report()));
        page.addView(actionRow(text("アプリを再起動", "Restart the app"), text("再起動で反映する設定を、今すぐ反映します。", "Applies the settings that need a restart now."),
                restart));
        page.addView(divider());
        page.addView(sectionHeader(text("この起動の様子", "This session")));
        StringBuilder stopped = new StringBuilder();
        for (int feature = 0; feature < Features.COUNT; feature++) {
            if (Guard.failed(feature)) stopped.append(stopped.length() == 0 ? "" : "、").append(title(feature));
        }
        page.addView(infoRow(text("止まった機能", "Stopped features"), stopped.length() == 0 ? text("ありません", "None") : stopped.toString()));
        page.addView(infoRow(text("当てた機能", "Patched features"), String.valueOf(patched.appliedCount())));
    }

    private void showSearch() {
        LinearLayout page = newPage();
        page.addView(bar(text("設定を検索", "Search settings"), null));
        LinearLayout results = vertical();
        page.addView(searchField(results));
        page.addView(results);
    }

    /** The preview pinned on [group]'s page, or null for a group without one. */
    private View preview(int group) {
        if (group == Features.GROUP[Features.CHAT_LOOK]) return new ChatPreview(this, palette, style, japanese);
        if (group == Features.GROUP[Features.DANMAKU_CHAT]) return new DanmakuPreview(this, palette, style, japanese);
        if (group == Features.GROUP[Features.INTERFACE_AMOLED]) return new HomePreview(this, palette, style, japanese);
        return group == Features.GROUP[Features.PLAYBACK_HIDE_BUTTONS] ? new PlayerPreview(this, palette, style, japanese) : null;
    }

    /** Redraws the pinned preview after a change. */
    private void changed() {
        if (preview != null) preview.invalidate();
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
     * A report of a problem: on GitHub, the bug form opens filled in (and the whole text is copied, in case the
     * log was cut to fit); or the text goes to another app, or to the clipboard.
     */
    private void report() {
        String device = Report.device(this);
        String traced = Trace.lines().isEmpty() ? "" : text("詳しい記録は「詳しい記録を保存」でファイルにして、報告に添付できます。",
                " The detailed log can be saved with “Save the detailed log” and attached to the report.");
        String whole = Report.text(getPackageName(), device, patched, Journal.lines());
        String issue = Report.issue(getPackageName(), device, patched, Journal.lines());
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
        String before = Backup.current(this);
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
        Settings.reset(this);
        showGroup(Features.GROUP_CORE);
        confirm(text("すべて既定に戻しました", "Everything is back to its default"), () -> undoAll(before), true);
    }

    /** Puts back the settings saved in [before] and shows them. */
    private void undoAll(String before) {
        Backup.restore(this, before);
        showGroup(Features.GROUP_CORE);
    }

    private LinearLayout newPage() {
        root.removeAllViews();
        ScrollView scroll = new ScrollView(this);
        LinearLayout page = vertical();
        page.setPadding(0, 0, 0, dp(24));
        scroll.addView(page);
        root.addView(scroll);
        snack = null;
        preview = null;
        return page;
    }

    /** A page whose [bar] and [pinned] preview stay at the top while the rest scrolls under them (the preview scrolls too on a short screen). */
    private LinearLayout newPage(View bar, View pinned) {
        LinearLayout page = newPage();
        ScrollView scroll = (ScrollView) root.getChildAt(0);
        root.removeView(scroll);
        LinearLayout frame = vertical();
        frame.addView(bar);
        // On a short screen (a phone on its side) the preview scrolls with the rows instead, so they keep room.
        (getResources().getConfiguration().screenHeightDp >= 560 ? frame : page).addView(pinned, matchWidth());
        frame.addView(scroll, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1));
        root.addView(frame);
        preview = pinned;
        return page;
    }

    /** Opens the page of [group] (from the player's danmaku button). */
    public static void openGroup(Context context, int group) {
        context.startActivity(new Intent(context, SettingsActivity.class).putExtra(EXTRA_GROUP, group));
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
        int working = patched.appliedCount();
        words.addView(label(stopped > 0 ? text(stopped + " つの機能がエラーで止まりました。アプリを起動し直すと戻ります。", stopped + " feature(s) stopped after an error. Restarting the app brings them back.")
                : paused ? text("一時停止中です。スイッチはそのままで、どの機能も止まっています。", "Paused. Every feature is stopped; the switches keep their values.")
                : alert
                ? text("この版の Twitch では " + skipped + " つの機能が使えません。ほかはすべて動いています。",
                       skipped + " feature(s) do not work on this Twitch version. Everything else works.")
                : text(working + " 個の機能が動いています。\nTwitch " + version + " で、当てた機能はすべて使えます。",
                       working + " features are working.\nEverything you patched works on Twitch " + version + "."),
                TwitchStyle.BODY, alert ? palette.alertText : palette.mastText));
        TextView why = strong(stopped > 0 ? text("報告する", "Report it") : text("理由を見る", "See why"), TwitchStyle.BODY, palette.alertAction);
        why.setPadding(0, dp(6), 0, 0);
        why.setVisibility(stopped > 0 || alert && !paused ? View.VISIBLE : View.GONE);
        words.addView(why);
        mast.setOnClickListener(v -> {
            int first = patched.firstSkipped();
            if (stopped > 0) report();
            else if (first >= 0) open(EXTRA_GROUP, Features.SWITCH[first] ? Features.GROUP[first] : Features.GROUP_CORE);
        });
        mast.addView(words, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        LinearLayout.LayoutParams margins = matchWidth();
        margins.setMargins(dp(18), dp(2), dp(18), dp(12));
        mast.setLayoutParams(margins);
        return mast;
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
        LinearLayout row = horizontal(dp(18), dp(12));
        block.addView(row);
        LinearLayout words = vertical();
        words.addView(strong(title(feature), TwitchStyle.TITLE, available ? palette.text : palette.faint));
        words.addView(label(available ? does(feature) : unavailable(feature), TwitchStyle.BODY, available ? palette.secondary : palette.faint));
        if (Features.NEEDS_RESTART[feature] && available) words.addView(label(text("再起動で反映", "Applies after a restart"), TwitchStyle.BODY, palette.faint));
        String stopped = text("エラーで止まりました。アプリを起動し直すと戻ります。", "Stopped after an error. Restarting the app brings it back.");
        if (Guard.failed(feature)) words.addView(label(stopped, TwitchStyle.BODY, palette.alertAction));
        row.addView(words, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        if (!Features.SWITCH[feature]) return block;
        // The feature's choices, checks and lists, shown while its switch is on; a list that belongs to one
        // value of a choice shows only while the choice has it.
        LinearLayout choices = vertical();
        java.util.List<Runnable> shows = new java.util.ArrayList<>();
        Runnable showLists = () -> {
            for (Runnable show : shows) show.run();
            changed();
        };
        for (int choice = 0; choice < Features.CHOICE_COUNT; choice++) {
            if (Features.CHOICE_FEATURE[choice] == feature && available) choices.addView(choiceRow(choice, showLists));
        }
        for (int check = 0; check < Features.CHECK_COUNT; check++) {
            if (Features.CHECK_FEATURE[check] == feature && available) choices.addView(checkRow(check));
        }
        for (int list = 0; list < Features.LIST_COUNT; list++) {
            if (Features.LIST_FEATURE[list] != feature || !available) continue;
            View field = listRow(list);
            choices.addView(field);
            int by = Features.LIST_SHOWN_BY[list];
            String when = Features.LIST_SHOWN_WHEN[list];
            if (by >= 0) shows.add(() -> field.setVisibility(when.equals(Settings.choice(by)) ? View.VISIBLE : View.GONE));
        }
        showLists.run();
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
        LinearLayout block = vertical();
        block.setPadding(dp(18), 0, dp(18), dp(12));
        block.addView(strong(japanese ? Features.CHOICE_TITLE_JA[choice] : Features.CHOICE_TITLE_EN[choice], TwitchStyle.BODY, palette.text));
        LinearLayout box = horizontal(dp(8), 0);
        box.setMinimumHeight(dp(40));
        GradientDrawable back = new GradientDrawable();
        back.setColor(palette.choiceBox);
        back.setCornerRadius(dp(4));
        box.setBackground(back);
        LinearLayout.LayoutParams place = matchWidth();
        place.setMargins(0, dp(6), 0, 0);
        box.setLayoutParams(place);
        TextView picked = label(optionLabel(choice, Settings.choice(choice)), TwitchStyle.TITLE, palette.text);
        box.addView(picked, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        ImageView drop = new ImageView(this);
        drop.setImageDrawable(style.icon("ic_arrow_drop_down", Glyph.DROP, palette.text));
        drop.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        box.addView(drop, new LinearLayout.LayoutParams(dp(24), dp(24)));
        box.setOnClickListener(v -> dropDown(choice, box, picked, changed));
        block.addView(box);
        return block;
    }

    /**
     * A check as Twitch's player options show one: its name, and a check box at the end of the row; a tap
     * ticks it or not.
     */
    private View checkRow(int check) {
        LinearLayout row = horizontal(dp(18), dp(10));
        String name = japanese ? Features.CHECK_TITLE_JA[check] : Features.CHECK_TITLE_EN[check];
        row.addView(label(name, TwitchStyle.TITLE, palette.text), new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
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
    private View listRow(int list) {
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
                changed();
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
                option.setMinHeight(dp(38));
                option.setGravity(Gravity.CENTER_VERTICAL);
                option.setPadding(dp(8), 0, dp(8), 0);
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
                results.removeAllViews();
                String needle = s.toString().trim().toLowerCase(Locale.ROOT);
                for (int feature = 0; feature < Features.COUNT; feature++) {
                    if (!needle.isEmpty() && patched.shown(feature) && !Features.INTERNAL[feature] && searchable(feature).contains(needle)) {
                        results.addView(Features.SWITCH[feature] ? featureRow(feature) : patchRow(feature));
                    }
                }
            }
        });
        field.requestFocus();
        return field;
    }

    /** A row that does [click]: its name, and a line on what it does. */
    private View actionRow(String name, String detail, View.OnClickListener click) {
        LinearLayout row = vertical();
        row.setPadding(dp(18), dp(12), dp(18), dp(12));
        row.addView(strong(name, TwitchStyle.TITLE, palette.text));
        row.addView(label(detail, TwitchStyle.BODY, palette.secondary));
        row.setOnClickListener(click);
        return row;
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

    /** A feature set when patching: its name and what it does, or why this Twitch can't have it. */
    private View patchRow(int feature) {
        LinearLayout row = vertical();
        row.setPadding(dp(18), dp(8), dp(18), dp(8));
        boolean available = !patched.skipped(feature);
        row.addView(strong(title(feature), TwitchStyle.TITLE, available ? palette.text : palette.faint));
        row.addView(label(available ? does(feature) : unavailable(feature), TwitchStyle.BODY, available ? palette.secondary : palette.faint));
        return row;
    }

    private View infoRow(String name, String value) {
        LinearLayout row = horizontal(dp(18), dp(12));
        row.addView(strong(name, TwitchStyle.TITLE, palette.text), new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        row.addView(label(value, TwitchStyle.BODY, palette.secondary));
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
        if (snack != null) root.removeView(snack);
        LinearLayout shown = horizontal(dp(14), dp(10));
        GradientDrawable back = new GradientDrawable();
        back.setColor(palette.snackBackground);
        back.setCornerRadius(dp(6));
        shown.setBackground(back);
        shown.addView(label(what, TwitchStyle.BODY, palette.snackText), new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        if (undo != null) shown.addView(snackAction(text("元に戻す", "Undo"), v -> {
            undo.run();
            changed();
            root.removeView(shown);
        }));
        if (restart) shown.addView(snackAction(text("再起動", "Restart"), this.restart));
        FrameLayout.LayoutParams place = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                Gravity.BOTTOM);
        place.setMargins(dp(12), 0, dp(12), dp(18));
        root.addView(shown, place);
        snack = shown;
        handler.postDelayed(() -> root.removeView(shown), restart ? 2 * SNACK_MILLIS : SNACK_MILLIS);
    }

    private TextView snackAction(String name, View.OnClickListener click) {
        TextView action = strong(name, TwitchStyle.BODY, palette.snackAction);
        action.setPadding(dp(12), dp(4), dp(4), dp(4));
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

    /** Why this Twitch can't have [feature]. */
    private String unavailable(int feature) {
        return text("この版の Twitch（" + patched.twitchVersion() + "）では使えません：", "Not available on Twitch " + patched.twitchVersion() + ": ") + patched.reason(feature);
    }

    private String title(int feature) {
        return japanese ? Features.TITLE_JA[feature] : Features.TITLE_EN[feature];
    }

    private String groupTitle(int group) {
        return japanese ? Features.GROUP_TITLE_JA[group] : Features.GROUP_TITLE_EN[group];
    }

    private String searchable(int feature) {
        return (title(feature) + " " + does(feature)).toLowerCase(Locale.ROOT);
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

    private TextView label(String value, float sp, int color) {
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
