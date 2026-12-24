package io.github.jordanwoodson.extension.shared.settings;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ActivityNotFoundException;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.LayerDrawable;
import android.graphics.drawable.RippleDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.InputType;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewGroup.LayoutParams;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.view.WindowManager;
import android.view.accessibility.AccessibilityNodeInfo;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.CheckedTextView;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.Toolbar;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.Executor;

import io.github.jordanwoodson.extension.shared.FontFile;
import io.github.jordanwoodson.extension.shared.Logger;
import io.github.jordanwoodson.extension.shared.Strings;

/**
 * The Lurk settings screen, built from the registry the included patches wrote: a switch, choice or text for
 * each setting, grouped by section, with search, Pause Lurk, export and import, a bug report and a restart
 * bar. Plain framework views and drawables only, since the patched app brings its own AppCompat and Kotlin.
 * Every text goes through {@link Strings}: the registry's titles, summaries, sections and choice labels are
 * English and are translated where they are shown, so keys, exports and reports stay the same in any language.
 * Shown by a {@link Host}: {@link SettingsActivity}, or {@link SettingsDialog} over the app's own activity
 * when the installed app's manifest doesn't declare that activity.
 */
@SuppressWarnings("deprecation")
final class SettingsScreen {
    static final int REQUEST_EXPORT = 0x4c01;
    static final int REQUEST_IMPORT = 0x4c02;
    /** For the first setting that takes a font file; the next one has the next number, and so on. */
    static final int REQUEST_FONT = 0x4c10;
    static final String STATE_QUERY = "query";
    /** The key of the choice or text whose dialog is open, the text typed into it and where its cursor is. */
    private static final String STATE_EDITING = "editing";
    private static final String STATE_DRAFT = "draft";
    private static final String STATE_CURSOR = "cursor";
    /** The first visible line of the list and how far it is scrolled past the top. */
    private static final String STATE_POSITION = "position";
    private static final String STATE_OFFSET = "offset";

    /** The window the screen is shown in. */
    interface Host {
        Window window();

        /** Closes the screen. */
        void close();

        /**
         * Starts a file picker whose result comes back through {@link #onPicked}; false when this host can't
         * receive one, and the screen uses the clipboard instead.
         */
        boolean pick(Intent intent, int request);

        /** Android 13+: where back callbacks are registered. */
        android.window.OnBackInvokedDispatcher backDispatcher();
    }

    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    private final Context context;
    private final Host host;
    private static final int MAX_IMPORT_BYTES = 256 * 1024;

    private static final int HEADER = 0;
    private static final int NOTICE = 1;
    private static final int SECTION = 2;
    private static final int ROW = 3;
    private static final int EMPTY = 4;

    private Palette palette;
    private Registry registry;
    private final List<Row> rows = new ArrayList<>();
    private final RowAdapter adapter = new RowAdapter();
    private ListView list;
    private View restartBar;
    private EditText search;
    private View clearSearch;
    private Toolbar toolbar;
    private TextView restartTitle;
    private TextView restartNote;
    private View restartCard;
    private String query = "";
    /** The choice or text dialog that is open, to bring it back when the screen is made again (a turn). */
    private Registry.Entry editing;
    private EditText editingField;
    private AlertDialog editingDialog;
    private Bundle restored;
    /** The place in the list as last saved or restored. */
    private int position;
    private int offset;
    /** The host is gone: what a file read or write still brings has nowhere to be shown. */
    private boolean gone;
    /** Runs what reads or writes the picked file: a cloud provider can take its time. The tests run it in place. */
    static Executor background = task -> new Thread(task, "lurk-settings-file").start();

    /** One line of the list. */
    private static final class Row {
        final int kind;
        String title = "";
        String value;
        String summary;
        String icon;
        /** The row's English text, which the search matches as well as what is shown. */
        String english = "";
        Boolean checked;
        boolean indent;
        boolean enabled = true;
        /** The switch this row only matters under, by title. */
        String needs;
        boolean warning;
        Runnable click;
        boolean first;
        boolean last;

        Row(int kind) {
            this.kind = kind;
        }
    }

    /** Whether the device is in dark mode, which picks the host's theme and the screen's palette. */
    static boolean dark(Context context) {
        return (context.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK)
                != Configuration.UI_MODE_NIGHT_NO;
    }

    static int theme(boolean dark) {
        return dark ? android.R.style.Theme_DeviceDefault_NoActionBar
                : android.R.style.Theme_DeviceDefault_Light_NoActionBar;
    }

    /** {@code context} carries {@link #theme}; {@code savedQuery} is the search to restore, or null. */
    SettingsScreen(Context context, Host host, String savedQuery) {
        this.context = context;
        this.host = host;
        // The screen speaks the language of the window it is shown in (unless the Language choice names one).
        Strings.follow(context);
        palette = Palette.of(dark(context));
        registry = Settings.registry();
        if (savedQuery != null) query = savedQuery;
    }

    /** Builds the screen. The host sets the returned view as its content, then calls {@link #attached}. */
    View create() {

        LinearLayout root = new LinearLayout(context);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(palette.background);
        // Keeps the search field from taking focus (and the keyboard) when the screen opens.
        root.setFocusableInTouchMode(true);
        root.addView(toolbar(), new LinearLayout.LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT));
        restartBar = restartBar();
        root.addView(restartBar, new LinearLayout.LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT));
        root.addView(searchField(), new LinearLayout.LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT));

        list = new ListView(context);
        list.setDivider(null);
        list.setSelector(new ColorDrawable(Color.TRANSPARENT));
        list.setClipToPadding(false);
        list.setItemsCanFocus(true);
        list.setOverScrollMode(View.OVER_SCROLL_IF_CONTENT_SCROLLS);
        list.setPadding(0, dp(4), 0, dp(24));
        list.setAdapter(adapter);
        root.addView(list, new LinearLayout.LayoutParams(LayoutParams.MATCH_PARENT, 0, 1));

        // Drawn edge to edge on every version (Android 15+ insists): keep clear of the status bar and
        // cutouts at the top, and of the navigation bar and keyboard at the end of the list.
        int listBottom = list.getPaddingBottom();
        root.setOnApplyWindowInsetsListener((view, insets) -> {
            int bottom = insets.getSystemWindowInsetBottom();
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                bottom = insets.getInsets(WindowInsets.Type.systemBars() | WindowInsets.Type.ime()).bottom;
            }
            view.setPadding(insets.getSystemWindowInsetLeft(), insets.getSystemWindowInsetTop(),
                    insets.getSystemWindowInsetRight(), 0);
            list.setPadding(0, list.getPaddingTop(), 0, listBottom + bottom);
            return insets;
        });
        this.root = root;
        return root;
    }

    private View root;

    /** After the host has set {@link #create}'s view as its content. */
    void attached() {
        host.window().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE
                | WindowManager.LayoutParams.SOFT_INPUT_STATE_HIDDEN);
        drawEdgeToEdge(!palette.dark);
        if (!query.isEmpty()) search.setText(query);
        root.requestFocus();
        rebuild();
        if (restored != null) {
            position = restored.getInt(STATE_POSITION);
            offset = restored.getInt(STATE_OFFSET);
            // A list adds its padding to the offset only once it has been measured, which this one hasn't.
            list.setSelectionFromTop(position, list.getPaddingTop() + offset);
        }
        reopen();
    }

    /** The values may have changed while the screen was in the background. */
    void resumed() {
        rebuild();
    }

    String query() {
        return query;
    }

    /**
     * What the next screen needs to carry on where this one is: the search, the place in the list, and an open
     * dialog with its draft.
     */
    void save(Bundle state) {
        state.putString(STATE_QUERY, query);
        // Not laid out yet when two changes follow each other: then it is still where it was put.
        View first = list.getChildAt(0);
        if (first != null) {
            position = list.getFirstVisiblePosition();
            offset = first.getTop() - list.getPaddingTop();
        }
        state.putInt(STATE_POSITION, position);
        state.putInt(STATE_OFFSET, offset);
        if (editing == null) return;
        state.putString(STATE_EDITING, editing.key);
        if (editingField != null) {
            state.putString(STATE_DRAFT, editingField.getText().toString());
            state.putInt(STATE_CURSOR, editingField.getSelectionStart());
        }
    }

    /** The state {@link #save} kept, before {@link #attached}. */
    void restore(Bundle state) {
        restored = state;
    }

    /** The host is going away: an open dialog goes with it, without counting as closed by the person. */
    void detached() {
        gone = true;
        AlertDialog open = editingDialog;
        if (open == null) return;
        editingDialog = null;
        open.setOnDismissListener(null);
        if (open.isShowing()) open.dismiss();
    }

    /** Opens the dialog that was open when the state was saved, with what was typed into it. */
    private void reopen() {
        Bundle state = restored;
        restored = null;
        String key = state == null ? null : state.getString(STATE_EDITING);
        Registry.Entry entry = key == null ? null : registry.get(key);
        if (entry == null) return;
        if (Registry.CHOICE.equals(entry.type)) {
            showChoice(entry);
        } else if (!entry.isSwitch()) {
            showText(entry, state.getString(STATE_DRAFT), state.getInt(STATE_CURSOR, -1));
        }
    }

    /** Remembers the open choice or text dialog until it closes. */
    private void editing(Registry.Entry entry, EditText field, AlertDialog dialog) {
        editing = entry;
        editingField = field;
        editingDialog = dialog;
        dialog.setOnDismissListener(closed -> {
            if (editingDialog != dialog) return;
            editing = null;
            editingField = null;
            editingDialog = null;
        });
    }

    /** Back clears the search first; false when there is none and the host should close. */
    boolean onBack() {
        if (query.isEmpty()) return false;
        search.setText("");
        return true;
    }

    /** Back clears the search first, also in apps that opt in to predictive back (Android 13+), which skip onBackPressed. */
    private Object backCallback;

    private void updateBackCallback() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return;
        boolean wanted = !query.isEmpty();
        if (wanted == (backCallback != null)) return;
        android.window.OnBackInvokedDispatcher dispatcher = host.backDispatcher();
        if (dispatcher == null) return;
        if (wanted) {
            android.window.OnBackInvokedCallback callback = () -> search.setText("");
            dispatcher.registerOnBackInvokedCallback(android.window.OnBackInvokedDispatcher.PRIORITY_DEFAULT, callback);
            backCallback = callback;
        } else {
            dispatcher.unregisterOnBackInvokedCallback((android.window.OnBackInvokedCallback) backCallback);
            backCallback = null;
        }
    }

    private void drawEdgeToEdge(boolean light) {
        Window window = host.window();
        window.setStatusBarColor(Color.TRANSPARENT);
        window.setNavigationBarColor(Color.TRANSPARENT);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            window.setDecorFitsSystemWindows(false);
            int lightBars = WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS
                    | WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS;
            WindowInsetsController controller = window.getInsetsController();
            if (controller != null) controller.setSystemBarsAppearance(light ? lightBars : 0, lightBars);
        } else {
            int flags = View.SYSTEM_UI_FLAG_LAYOUT_STABLE | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                    | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION;
            if (light) flags |= View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR | View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;
            window.getDecorView().setSystemUiVisibility(flags);
        }
    }

    // ---------------------------------------------------------------------------------------------
    // Fixed views: toolbar, restart bar, search

    private View toolbar() {
        toolbar = new Toolbar(context);
        toolbar.setTitleTextColor(palette.text);
        Drawable back = Icons.icon(Icons.BACK, palette.text, dp(24));
        back.setAutoMirrored(true);  // it points to where Back goes: the other way in a right-to-left language
        toolbar.setNavigationIcon(back);
        toolbar.setNavigationOnClickListener(view -> host.close());
        return toolbar;
    }

    /** The texts of the fixed views, set again with every rebuild: the Language choice applies at once. */
    private void relabel() {
        toolbar.setTitle(Strings.format("%s settings", registry.name));
        toolbar.setNavigationContentDescription(Strings.t("Back"));
        String restart = Strings.format("Restart %s", registry.app);
        String note = Strings.t("Some of your changes apply after a restart.");
        restartTitle.setText(restart);
        restartNote.setText(note);
        restartCard.setContentDescription(restart + ". " + note);
        search.setHint(Strings.format("Search %s settings", registry.name));
        clearSearch.setContentDescription(Strings.t("Clear search"));
    }

    /** "Restart <app>", shown while a setting that is read at startup differs from what the app started with. */
    private View restartBar() {
        LinearLayout bar = new LinearLayout(context);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        bar.setPadding(dp(16), dp(12), dp(16), dp(12));
        GradientDrawable shape = new GradientDrawable();
        shape.setColor(palette.fill);
        shape.setCornerRadius(dp(16));
        GradientDrawable mask = new GradientDrawable();
        mask.setColor(Color.WHITE);
        mask.setCornerRadius(dp(16));
        bar.setBackground(new RippleDrawable(ColorStateList.valueOf(0x33000000), shape, mask));
        ImageView icon = new ImageView(context);
        icon.setImageDrawable(Icons.icon(Icons.RESTART, palette.onFill, dp(24)));
        bar.addView(icon, new LinearLayout.LayoutParams(dp(24), dp(24)));
        LinearLayout texts = new LinearLayout(context);
        texts.setOrientation(LinearLayout.VERTICAL);
        texts.setPaddingRelative(dp(14), 0, 0, 0);
        restartTitle = text("", 16, palette.onFill, true);
        restartNote = text("", 13.5f, palette.onFill, false);
        texts.addView(restartTitle);
        texts.addView(restartNote);
        bar.addView(texts, new LinearLayout.LayoutParams(0, LayoutParams.WRAP_CONTENT, 1));
        bar.setOnClickListener(view -> Settings.restart(context));
        restartCard = bar;
        FrameLayout outer = new FrameLayout(context);
        outer.setPadding(dp(16), dp(4), dp(16), dp(8));
        outer.addView(bar);
        return outer;
    }

    private View searchField() {
        LinearLayout box = new LinearLayout(context);
        box.setOrientation(LinearLayout.HORIZONTAL);
        box.setGravity(Gravity.CENTER_VERTICAL);
        box.setPaddingRelative(dp(14), 0, dp(6), 0);
        GradientDrawable shape = new GradientDrawable();
        shape.setColor(palette.raised);
        shape.setCornerRadius(dp(24));
        box.setBackground(shape);
        ImageView icon = new ImageView(context);
        icon.setImageDrawable(Icons.icon(Icons.SEARCH, palette.secondary, dp(22)));
        box.addView(icon, new LinearLayout.LayoutParams(dp(22), dp(22)));

        search = new EditText(context);
        search.setBackground(null);
        search.setHintTextColor(palette.secondary);
        search.setTextColor(palette.text);
        search.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        search.setSingleLine(true);
        search.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        search.setImeOptions(EditorInfo.IME_ACTION_SEARCH);
        search.setPaddingRelative(dp(12), dp(12), dp(4), dp(12));
        search.setOnEditorActionListener((view, action, event) -> {
            if (action == EditorInfo.IME_ACTION_SEARCH
                    || (event != null && event.getKeyCode() == KeyEvent.KEYCODE_ENTER)) {
                hideKeyboard();
                return true;
            }
            return false;
        });
        search.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                String typed = s.toString().trim();
                if (typed.equals(query)) return;
                query = typed;
                rebuild();
                list.setSelection(0);
            }
        });
        box.addView(search, new LinearLayout.LayoutParams(0, LayoutParams.WRAP_CONTENT, 1));

        ImageView clear = new ImageView(context);
        clear.setImageDrawable(Icons.icon(Icons.CLOSE, palette.secondary, dp(20)));
        clear.setScaleType(ImageView.ScaleType.CENTER);
        clear.setBackground(new RippleDrawable(ColorStateList.valueOf(palette.ripple), null, null));
        clear.setOnClickListener(view -> search.setText(""));
        // 48 dp to tap; the cross inside keeps its size.
        box.addView(clear, new LinearLayout.LayoutParams(dp(48), dp(48)));
        clearSearch = clear;

        FrameLayout outer = new FrameLayout(context);
        outer.setPadding(dp(16), dp(4), dp(16), dp(8));
        outer.addView(box);
        return outer;
    }

    private void hideKeyboard() {
        InputMethodManager keyboard = context.getSystemService(InputMethodManager.class);
        if (keyboard != null) keyboard.hideSoftInputFromWindow(search.getWindowToken(), 0);
        search.clearFocus();
    }

    // ---------------------------------------------------------------------------------------------
    // The list

    /** Builds the rows again from the registry, the stored values and the search. */
    private void rebuild() {
        // In use with a remote or a keyboard: the row that has the focus and how far down the list it is.
        View focused = list.getFocusedChild();
        int focusedRow = focused == null ? ListView.INVALID_POSITION : list.getPositionForView(focused);
        String focusedTitle = focusedRow < 0 || focusedRow >= rows.size() ? null : rows.get(focusedRow).title;
        int focusedTop = focused == null ? 0 : focused.getTop() - list.getPaddingTop();

        rows.clear();
        relabel();
        boolean searching = !query.isEmpty();
        List<String> words = Strings.words(query);
        Map<String, String> values = Settings.values();

        if (!searching) {
            rows.add(new Row(HEADER));
            notices();
        }
        Row pause = pauseRow();
        if (!searching || matches(words, pause.title, pause.summary, pause.english, "pause off all")) {
            rows.add(pause);
        }

        Map<String, List<Row>> sections = new LinkedHashMap<>();
        String shownParent = null;
        for (Registry.Entry entry : registry.shown()) {
            Row row = settingRow(entry, values);
            // What is shown, and the English it stands for: someone following an English guide finds it too.
            if (searching && !matches(words, row.title, row.summary, Strings.t(entry.section), entry.key,
                    row.value == null ? "" : row.value, choiceLabels(entry), entry.title, entry.summary,
                    entry.section, String.join(" ", entry.choiceLabels))) {
                continue;
            }
            List<Row> section = sections.get(entry.section);
            if (section == null) sections.put(entry.section, section = new ArrayList<>());
            // A result under a switch comes with that switch, so it can be turned on right there.
            Registry.Entry parent = entry.parent == null ? null : registry.get(entry.parent);
            if (parent != null && !parent.key.equals(shownParent)) section.add(settingRow(parent, values));
            shownParent = parent != null ? parent.key : entry.key;
            section.add(row);
        }
        List<Row> tools = new ArrayList<>();
        for (Row tool : tools()) {
            if (!searching || matches(words, tool.title, tool.summary, tool.english)) tools.add(tool);
        }
        if (!tools.isEmpty()) {
            List<Row> advanced = sections.get(ADVANCED);
            if (advanced == null) sections.put(ADVANCED, advanced = new ArrayList<>());
            advanced.addAll(tools);
        }
        for (Map.Entry<String, List<Row>> section : sections.entrySet()) {
            // The registry names sections in English, which also picks the icon.
            Row title = new Row(SECTION);
            title.title = Strings.t(section.getKey());
            title.icon = sectionIcon(section.getKey());
            rows.add(title);
            rows.addAll(section.getValue());
        }
        if (searching && sections.isEmpty() && rows.isEmpty()) {
            Row empty = new Row(EMPTY);
            empty.title = Strings.format("No settings match “%s”.", query);
            rows.add(empty);
        }

        // Rows next to each other share one card.
        for (int i = 0; i < rows.size(); i++) {
            Row row = rows.get(i);
            if (row.kind != ROW) continue;
            row.first = i == 0 || rows.get(i - 1).kind != ROW;
            row.last = i == rows.size() - 1 || rows.get(i + 1).kind != ROW;
        }
        adapter.notifyDataSetChanged();
        restartBar.setVisibility(Settings.restartNeeded() ? View.VISIBLE : View.GONE);
        clearSearch.setVisibility(searching ? View.VISIBLE : View.GONE);
        updateBackCallback();
        if (focusedTitle == null) return;
        // The list lays its rows out again, and more so when the restart bar comes up: without a selection the
        // focus would go back to the first row.
        for (int i = 0; i < rows.size(); i++) {
            if (rows.get(i).kind != ROW || !focusedTitle.equals(rows.get(i).title)) continue;
            list.setSelectionFromTop(i, Math.min(focusedTop, list.getHeight() / 2));
            break;
        }
    }

    /** The entry's choice labels as shown, in one line for the search. */
    private static String choiceLabels(Registry.Entry entry) {
        StringBuilder labels = new StringBuilder();
        for (String label : entry.choiceLabels) labels.append(Strings.t(label)).append(' ');
        return labels.toString();
    }

    private void notices() {
        if (!registry.readable) {
            Row notice = new Row(NOTICE);
            notice.warning = true;
            notice.title = Strings.format("%s's settings could not be read; every patch is off.", registry.name);
            notice.summary = Strings.format("Patch %s again. If this stays, report a problem below.", registry.app);
            rows.add(notice);
        }
        if (Settings.autoPaused()) {
            Row notice = new Row(NOTICE);
            notice.warning = true;
            notice.title = Strings.format("%s paused itself.", registry.name);
            notice.summary = Strings.format("%1$s stopped %2$d times in a row within a minute of starting, so "
                    + "%3$s's switches are off and its choices don't apply.", registry.app,
                    Settings.CRASHES_TO_PAUSE, registry.name)
                    + keptNote() + " " + Strings.format("Turn off Pause %s to try again, and report a problem "
                    + "if it keeps happening.", registry.name);
            rows.add(notice);
        } else if (Settings.pausedNow() && Settings.pauseRequested()) {
            Row notice = new Row(NOTICE);
            notice.title = Strings.format("%s is paused.", registry.name);
            notice.summary = Strings.format("%1$s's switches are off and its choices don't apply until you turn "
                    + "Pause %1$s off. Your settings are kept and come back then.", registry.name) + keptNote();
            rows.add(notice);
        }
        Registry.Entry off = Settings.turnedOff();
        if (off != null) {
            Row notice = new Row(NOTICE);
            notice.warning = true;
            notice.title = Strings.format("%1$s turned off “%2$s”.", registry.name, Strings.t(off.title));
            notice.summary = Strings.format("%s stopped twice in a row within a minute of using it. You can turn it "
                    + "on again, and report a problem if it keeps happening.", registry.app);
            rows.add(notice);
        }
        if (Settings.hasNews(registry)) {
            Row notice = new Row(NOTICE);
            notice.icon = Icons.STAR;
            notice.title = Strings.format("%1$s was updated to %2$s.", registry.name, registry.version);
            notice.summary = Strings.t("Tap to see what's new.");
            notice.click = this::showNews;
            rows.add(notice);
        }
        for (String[] problem : Settings.problems()) {
            // Reported in English (Strings.later) by code that may run before the language is known.
            Row notice = new Row(NOTICE);
            notice.warning = true;
            notice.title = Strings.t(problem[0]);
            notice.summary = Strings.t(problem[1]);
            rows.add(notice);
        }
    }

    private Row pauseRow() {
        Row row = new Row(ROW);
        boolean requested = Settings.pauseRequested();
        row.title = Strings.format("Pause %s", registry.name);
        row.english = "Pause " + registry.name;
        row.icon = Icons.PAUSE;
        row.checked = requested;
        row.summary = Strings.format("Turns every switch off and every choice back to %1$s's own from the next "
                + "start of %1$s, without forgetting your settings.", registry.app)
                + keptNote()
                + (requested != Settings.pausedNow() ? " " + Strings.t("Applies after a restart.") : "");
        row.click = () -> {
            Settings.setPaused(!Settings.pauseRequested());
            rebuild();
        };
        return row;
    }

    /**
     * What a pause leaves as it is, as sentences to end a text about the pause with (led by a space), or nothing:
     * the switches kept on, and the launcher icon, which belongs to the launcher and not to the running app.
     */
    private String keptNote() {
        String kept = keptWhenPaused();
        return (kept.isEmpty() ? "" : " " + Strings.format("Stays on: %s.", kept))
                + (registry.get(AppIcon.KEY) == null ? "" : " " + Strings.t("The app icon stays as chosen."));
    }

    /** The titles of the switches Pause Lurk leaves alone. */
    private String keptWhenPaused() {
        List<String> titles = new ArrayList<>();
        for (Registry.Entry entry : registry.entries) {
            if (entry.isSwitch() && entry.keepWhenPaused) titles.add(Strings.t(entry.title));
        }
        return TextUtils.join(", ", titles);
    }

    private Row settingRow(Registry.Entry entry, Map<String, String> values) {
        Row row = new Row(ROW);
        String value = values.get(entry.key);
        row.title = Strings.t(entry.title);
        row.indent = entry.parent != null;
        if (entry.parent != null) {
            // Under a switch a setting only applies while the switch is on; under a choice it is just grouped.
            Registry.Entry parent = registry.get(entry.parent);
            if (parent != null && parent.isSwitch()) {
                row.enabled = Settings.storedBoolean(parent);
                row.needs = Strings.t(parent.title);
            }
        }
        StringBuilder summary = new StringBuilder(Strings.t(entry.summary));
        if (entry.restart) summary.append(summary.length() > 0 ? " " : "").append(Strings.t("Needs a restart."));
        row.summary = summary.toString();
        if (entry.isSwitch()) {
            row.checked = Boolean.parseBoolean(value);
            row.click = () -> {
                Settings.putBoolean(entry.key, !Settings.storedBoolean(entry));
                rebuild();
            };
        } else if (Registry.CHOICE.equals(entry.type)) {
            row.value = Strings.t(entry.choiceLabel(value));
            row.click = () -> showChoice(entry);
        } else {
            row.value = textLabel(value);
            row.click = () -> showText(entry);
        }
        return row;
    }

    private List<Row> tools() {
        List<Row> tools = new ArrayList<>();
        if (registry.readable) {
            tools.add(tool("Export settings", Strings.t("Export settings"),
                    Strings.format("Save your %s settings to a file.", registry.name), Icons.EXPORT,
                    this::exportSettings));
            tools.add(tool("Import settings", Strings.t("Import settings"), Strings.t("Load settings from a "
                    + "file. You see what changes before anything is applied."), Icons.IMPORT,
                    this::importSettings));
        }
        if (!registry.notes.isEmpty()) {
            tools.add(tool("What's new", Strings.t("What's new"), Strings.format("What changed in %1$s %2$s.",
                    registry.name, registry.version), Icons.INFO, this::showNews));
        }
        tools.add(tool("Report a problem", Strings.t("Report a problem"), Strings.t("Open a bug report on "
                + "GitHub with your versions and switches filled in."), Icons.BUG, this::reportProblem));
        // Most people get Lurk through Manager and never see its page. A link only: nothing is asked or sent,
        // and the browser opens when the row is tapped.
        tools.add(tool("Star Lurk on GitHub", Strings.t("Star Lurk on GitHub"), Strings.format("Like %s? A "
                + "star on its project page helps other people find it.", registry.name), Icons.STAR,
                this::openProject));
        if (registry.readable) {
            tools.add(tool("Reset to defaults", Strings.t("Reset to defaults"), Strings.format("Go back to the "
                    + "settings chosen when %s was patched.", registry.app), Icons.RESET, this::confirmReset));
        }
        return tools;
    }

    /** A tool's row: {@code english} is its title in English, for the search. */
    private Row tool(String english, String title, String summary, String icon, Runnable click) {
        Row row = new Row(ROW);
        row.english = english;
        row.title = title;
        row.summary = summary;
        row.icon = icon;
        row.click = click;
        return row;
    }

    /** Whether every word (folded, see {@link Strings#fold}) is somewhere in the fields. */
    private static boolean matches(List<String> words, String... fields) {
        String haystack = Strings.fold(TextUtils.join(" ", fields));
        for (String word : words) {
            if (!haystack.contains(word)) return false;
        }
        return true;
    }

    /** The registry's name for the section the screen's own tools go under. */
    private static final String ADVANCED = "Advanced";

    /** The icon of a section, by the English name the registry gives it. */
    private static String sectionIcon(String section) {
        switch (section) {
            case "Privacy": return Icons.SHIELD;
            case "Interface": return Icons.DASHBOARD;
            case "Playback": return Icons.VIDEO;
            case "Chat": return Icons.CHAT;
            case "Premium": return Icons.STAR;
            case ADVANCED: return Icons.TUNE;
            default: return null;
        }
    }

    private static String textLabel(String value) {
        if (value == null || value.isEmpty()) return Strings.t("Not set");
        String line = value.replace('\n', ' ');
        return line.length() > 80 ? line.substring(0, 79) + "…" : line;
    }

    private final class RowAdapter extends BaseAdapter {
        @Override
        public int getCount() {
            return rows.size();
        }

        @Override
        public Object getItem(int position) {
            return rows.get(position);
        }

        @Override
        public long getItemId(int position) {
            return position;
        }

        @Override
        public int getViewTypeCount() {
            return 5;
        }

        @Override
        public int getItemViewType(int position) {
            return rows.get(position).kind;
        }

        @Override
        public boolean areAllItemsEnabled() {
            return false;
        }

        @Override
        public boolean isEnabled(int position) {
            // Rows handle their own clicks. What can be clicked counts as enabled all the same: the list only gives
            // the focus back to such a row when it lays them out again. Its selector is transparent.
            return rows.get(position).click != null;
        }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            Row row = rows.get(position);
            switch (row.kind) {
                // The header is kept while scrolling, and made again when the language changed.
                case HEADER: return convertView != null && Strings.locale().equals(convertView.getTag())
                        ? convertView : header();
                case NOTICE: return notice(row);
                case SECTION: return section(row);
                case EMPTY: return empty(row);
                default: return bindRow(convertView instanceof RowView ? (RowView) convertView : new RowView(), row);
            }
        }
    }

    // ---------------------------------------------------------------------------------------------
    // Row views

    private View header() {
        LinearLayout card = new LinearLayout(context);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(20), dp(20), dp(20), dp(18));
        card.setBackground(rounded(palette.surface, dp(22)));

        LinearLayout top = new LinearLayout(context);
        top.setOrientation(LinearLayout.HORIZONTAL);
        top.setGravity(Gravity.CENTER_VERTICAL);
        ImageView logo = new ImageView(context);
        logo.setImageDrawable(Icons.logo(dp(56)));
        logo.setContentDescription(registry.name);
        top.addView(logo, new LinearLayout.LayoutParams(dp(56), dp(56)));
        LinearLayout names = new LinearLayout(context);
        names.setOrientation(LinearLayout.VERTICAL);
        names.setPaddingRelative(dp(16), 0, 0, 0);
        TextView name = text(registry.name, 24, palette.text, true);
        name.setTypeface(Typeface.create("sans-serif", Typeface.BOLD));
        names.addView(name);
        StringBuilder versions = new StringBuilder();
        if (!registry.version.isEmpty()) versions.append('v').append(registry.version).append("  ·  ");
        versions.append(registry.app);
        String appVersion = Settings.appVersion(context);
        if (!appVersion.isEmpty()) versions.append(' ').append(appVersion);
        names.addView(text(versions.toString(), 14, palette.accent, true));
        top.addView(names, new LinearLayout.LayoutParams(0, LayoutParams.WRAP_CONTENT, 1));
        card.addView(top);

        TextView about = text(Strings.format("Turn patches off or on without patching again. Changes apply "
                + "the next time %s loads the screen they affect.", registry.app), 14, palette.secondary, false);
        about.setPadding(0, dp(14), 0, 0);
        card.addView(about);
        View header = outer(card, dp(4), dp(12));
        header.setTag(Strings.locale());
        return header;
    }

    private View notice(Row row) {
        LinearLayout card = new LinearLayout(context);
        card.setOrientation(LinearLayout.HORIZONTAL);
        card.setPadding(dp(16), dp(14), dp(16), dp(14));
        int tint = row.warning ? palette.warning : palette.accent;
        Drawable surface = rounded(row.warning ? palette.warningSurface : palette.surface, dp(18));
        card.setBackground(row.click == null ? surface
                : new RippleDrawable(ColorStateList.valueOf(palette.ripple), surface, null));
        if (row.click != null) card.setOnClickListener(view -> row.click.run());
        ImageView icon = new ImageView(context);
        icon.setImageDrawable(Icons.icon(row.warning ? Icons.WARNING : row.icon != null ? row.icon : Icons.PAUSE,
                tint, dp(22)));
        LinearLayout.LayoutParams iconParams = new LinearLayout.LayoutParams(dp(22), dp(22));
        iconParams.topMargin = dp(1);
        card.addView(icon, iconParams);
        LinearLayout texts = new LinearLayout(context);
        texts.setOrientation(LinearLayout.VERTICAL);
        texts.setPaddingRelative(dp(14), 0, 0, 0);
        texts.addView(text(row.title, 15, row.warning ? palette.warning : palette.text, true));
        if (row.summary != null) {
            TextView summary = text(row.summary, 13.5f, palette.secondary, false);
            summary.setPadding(0, dp(4), 0, 0);
            texts.addView(summary);
        }
        card.addView(texts, new LinearLayout.LayoutParams(0, LayoutParams.WRAP_CONTENT, 1));
        return outer(card, 0, dp(12));
    }

    private View section(Row row) {
        LinearLayout line = new LinearLayout(context);
        line.setOrientation(LinearLayout.HORIZONTAL);
        line.setGravity(Gravity.CENTER_VERTICAL);
        line.setPaddingRelative(dp(32), dp(18), dp(16), dp(8));
        if (row.icon != null) {
            ImageView icon = new ImageView(context);
            icon.setImageDrawable(Icons.icon(row.icon, palette.accent, dp(18)));
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(dp(18), dp(18));
            params.setMarginEnd(dp(10));
            line.addView(icon, params);
        }
        TextView title = text(row.title, 14, palette.accent, true);
        title.setLetterSpacing(0.04f);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) title.setAccessibilityHeading(true);
        line.addView(title);
        return line;
    }

    private View empty(Row row) {
        TextView text = text(row.title, 15, palette.secondary, false);
        text.setGravity(Gravity.CENTER);
        text.setPadding(dp(32), dp(48), dp(32), dp(48));
        return text;
    }

    /** A setting or tool: icon, title, value, summary and a switch, in a card shared with its neighbours. */
    private final class RowView extends FrameLayout {
        final LinearLayout card = new LinearLayout(getContext());
        final ImageView icon = new ImageView(getContext());
        final TextView title = text("", 16, palette.text, true);
        final TextView value = text("", 14, palette.accent, true);
        final TextView summary = text("", 13.5f, palette.secondary, false);
        final LinearLayout texts = new LinearLayout(getContext());
        final Switch toggle = new Switch(getContext());
        Row row;

        RowView() {
            super(context);
            setPadding(dp(16), 0, dp(16), 0);
            card.setOrientation(LinearLayout.HORIZONTAL);
            card.setGravity(Gravity.CENTER_VERTICAL);
            card.setMinimumHeight(dp(64));
            LinearLayout.LayoutParams iconParams = new LinearLayout.LayoutParams(dp(24), dp(24));
            iconParams.setMarginEnd(dp(16));
            card.addView(icon, iconParams);
            texts.setOrientation(LinearLayout.VERTICAL);
            value.setPadding(0, dp(2), 0, 0);
            summary.setPadding(0, dp(2), 0, 0);
            texts.addView(title);
            texts.addView(value);
            texts.addView(summary);
            card.addView(texts, new LinearLayout.LayoutParams(0, LayoutParams.WRAP_CONTENT, 1));
            toggle.setClickable(false);
            toggle.setFocusable(false);
            toggle.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            toggle.setThumbTintList(palette.thumb());
            toggle.setTrackTintList(palette.track());
            LinearLayout.LayoutParams toggleParams = new LinearLayout.LayoutParams(
                    LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT);
            toggleParams.setMarginStart(dp(12));
            card.addView(toggle, toggleParams);
            card.setOnClickListener(view -> {
                if (row == null || !row.enabled || row.click == null) return;
                hideKeyboard();
                row.click.run();
            });
            card.setAccessibilityDelegate(new AccessibilityDelegate() {
                @Override
                public void onInitializeAccessibilityNodeInfo(View host, AccessibilityNodeInfo info) {
                    super.onInitializeAccessibilityNodeInfo(host, info);
                    if (row == null) return;
                    if (row.checked == null) {
                        info.setClassName(Button.class.getName());
                        return;
                    }
                    info.setClassName(Switch.class.getName());
                    info.setCheckable(true);
                    info.setChecked(row.checked);
                }
            });
            addView(card, new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT));
        }
    }

    private View bindRow(RowView view, Row row) {
        view.row = row;
        view.card.setPaddingRelative(dp(row.indent ? 36 : 16), dp(14), dp(16), dp(14));
        view.card.setBackground(cardBackground(row.first, row.last));
        view.icon.setVisibility(row.icon == null ? View.GONE : View.VISIBLE);
        if (row.icon != null) view.icon.setImageDrawable(Icons.icon(row.icon, palette.accent, dp(24)));
        view.title.setText(row.title);
        view.value.setText(row.value);
        view.value.setVisibility(row.value == null ? View.GONE : View.VISIBLE);
        view.summary.setText(row.summary);
        view.summary.setVisibility(TextUtils.isEmpty(row.summary) ? View.GONE : View.VISIBLE);
        view.toggle.setVisibility(row.checked == null ? View.GONE : View.VISIBLE);
        // A reused row can get wider or narrower with the switch. A text whose new wording is as high as the old one
        // at the old width doesn't ask to be measured again, and takes the height it had for another text at the new
        // width: the last line was cut off.
        view.title.requestLayout();
        view.value.requestLayout();
        view.summary.requestLayout();
        if (row.checked != null) view.toggle.setChecked(row.checked);
        view.toggle.setEnabled(row.enabled);
        view.card.setEnabled(row.enabled);
        // Dim what's on the card, not the card.
        float alpha = row.enabled ? 1f : 0.45f;
        view.texts.setAlpha(alpha);
        view.icon.setAlpha(alpha);
        view.toggle.setAlpha(alpha);
        // One description for the whole row, which reads (and reports to UI tests) as a switch with its state.
        StringBuilder description = new StringBuilder(row.title);
        if (row.value != null) description.append(", ").append(row.value);
        if (!TextUtils.isEmpty(row.summary)) description.append(". ").append(row.summary);
        if (!row.enabled && row.needs != null) {
            description.append(' ').append(Strings.format("Turn on %s first.", row.needs));
        }
        view.card.setContentDescription(description);
        return view;
    }

    private View outer(View card, int top, int bottom) {
        FrameLayout outer = new FrameLayout(context);
        outer.setPadding(dp(16), top, dp(16), bottom);
        outer.addView(card);
        return outer;
    }

    /** A card's background: rounded at the top for a group's first row, at the bottom for its last. */
    private Drawable cardBackground(boolean first, boolean last) {
        float radius = dp(20);
        float top = first ? radius : 0, bottom = last ? radius : 0;
        float[] radii = {top, top, top, top, bottom, bottom, bottom, bottom};
        GradientDrawable shape = new GradientDrawable();
        shape.setColor(palette.surface);
        shape.setCornerRadii(radii);
        Drawable content = shape;
        if (!last) {
            LayerDrawable layers = new LayerDrawable(new Drawable[]{shape, new ColorDrawable(palette.divider)});
            layers.setLayerGravity(1, Gravity.BOTTOM | Gravity.FILL_HORIZONTAL);
            layers.setLayerHeight(1, Math.max(1, dp(1) / 2));
            layers.setLayerInsetLeft(1, dp(16));
            layers.setLayerInsetRight(1, dp(16));
            content = layers;
        }
        GradientDrawable mask = new GradientDrawable();
        mask.setColor(Color.WHITE);
        mask.setCornerRadii(radii);
        return new RippleDrawable(ColorStateList.valueOf(palette.ripple), content, mask);
    }

    private GradientDrawable rounded(int color, int radius) {
        GradientDrawable shape = new GradientDrawable();
        shape.setColor(color);
        shape.setCornerRadius(radius);
        return shape;
    }

    private TextView text(String value, float sp, int color, boolean medium) {
        TextView text = new TextView(context);
        text.setText(value);
        text.setTextColor(color);
        text.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp);
        if (medium) text.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        text.setLineSpacing(0, 1.08f);
        return text;
    }

    private int dp(float value) {
        return Math.round(value * context.getResources().getDisplayMetrics().density);
    }

    // ---------------------------------------------------------------------------------------------
    // Dialogs

    private AlertDialog.Builder dialog() {
        return new AlertDialog.Builder(context, palette.dark ? android.R.style.Theme_DeviceDefault_Dialog_Alert
                : android.R.style.Theme_DeviceDefault_Light_Dialog_Alert);
    }

    /** Shows a dialog on Lurk's surface color, with accent buttons. */
    private AlertDialog show(AlertDialog.Builder builder) {
        AlertDialog dialog = builder.create();
        ListView choices = dialog.getListView();
        if (choices != null) {
            // The radio buttons of a choice dialog, in the accent color.
            choices.setOnHierarchyChangeListener(new ViewGroup.OnHierarchyChangeListener() {
                @Override
                public void onChildViewAdded(View parent, View child) {
                    tintChecks(child);
                }

                @Override
                public void onChildViewRemoved(View parent, View child) {
                }
            });
        }
        dialog.setOnShowListener(shown -> {
            for (int which : new int[]{AlertDialog.BUTTON_POSITIVE, AlertDialog.BUTTON_NEGATIVE,
                    AlertDialog.BUTTON_NEUTRAL}) {
                Button button = dialog.getButton(which);
                if (button != null) button.setTextColor(palette.accent);
            }
            if (choices != null) choices.post(() -> tintChecks(choices));
        });
        dialog.show();
        Window window = dialog.getWindow();
        if (window != null) {
            GradientDrawable background = rounded(palette.surface, dp(24));
            window.setBackgroundDrawable(new android.graphics.drawable.InsetDrawable(background, dp(16), dp(24),
                    dp(16), dp(24)));
        }
        return dialog;
    }

    /**
     * A choice row's radio button in the accent color: a CheckedTextView's check mark, or its start drawable
     * (Material dialogs), or a RadioButton in some device themes.
     */
    private void tintChecks(View view) {
        ColorStateList accent = new ColorStateList(new int[][]{{android.R.attr.state_checked}, {}},
                new int[]{palette.accent, palette.secondary});
        if (view instanceof CheckedTextView) {
            ((CheckedTextView) view).setCheckMarkTintList(accent);
            ((CheckedTextView) view).setCompoundDrawableTintList(accent);
        }
        if (view instanceof android.widget.CompoundButton) ((android.widget.CompoundButton) view).setButtonTintList(accent);
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) tintChecks(group.getChildAt(i));
        }
    }

    private void showChoice(Registry.Entry entry) {
        // The stored value: a paused Lurk still shows and changes what comes back when it is unpaused.
        String current = Settings.storedString(entry);
        int checked = -1;
        for (int i = 0; i < entry.choiceValues.length; i++) {
            if (entry.choiceValues[i].equals(current)) checked = i;
        }
        String[] labels = new String[entry.choiceLabels.length];
        for (int i = 0; i < labels.length; i++) labels[i] = Strings.t(entry.choiceLabels[i]);
        editing(entry, null, show(dialog()
                .setTitle(Strings.t(entry.title))
                .setSingleChoiceItems(labels, checked, (dialog, which) -> {
                    dialog.dismiss();
                    String value = entry.choiceValues[which];
                    // Also when it is chosen already: that is how another file is picked.
                    if (value.equals(entry.font)) {
                        pickFont(entry);
                        return;
                    }
                    Settings.putString(entry.key, value);
                    if (entry.font != null) FontFile.delete(context, entry.key);
                    rebuild();
                })
                .setNegativeButton(Strings.t("Cancel"), null)));
    }

    private void showText(Registry.Entry entry) {
        showText(entry, null, -1);
    }

    /**
     * Free text, edited in a dialog. Saved trimmed; an empty text is a valid value. {@code draft} and
     * {@code cursor} are what was typed before the screen was made again, or null and -1. A text the entry's
     * check can't use stays in the dialog, with the reason under it.
     */
    private void showText(Registry.Entry entry, String draft, int cursor) {
        EditText field = new EditText(context);
        field.setText(draft != null ? draft : Settings.storedString(entry));
        int length = field.getText().length();
        field.setSelection(cursor >= 0 && cursor <= length ? cursor : length);
        field.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS
                | InputType.TYPE_TEXT_FLAG_MULTI_LINE);
        field.setTextColor(palette.text);
        field.setBackgroundTintList(ColorStateList.valueOf(palette.accent));
        field.setMinLines(2);
        TextView problem = text("", 13.5f, palette.warning, false);
        problem.setPadding(dp(4), dp(4), dp(4), 0);
        problem.setVisibility(View.GONE);
        LinearLayout box = new LinearLayout(context);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(20), dp(4), dp(20), 0);
        box.addView(field);
        box.addView(problem);
        AlertDialog dialog = show(dialog()
                .setTitle(Strings.t(entry.title))
                .setMessage(entry.summary.isEmpty() ? null : Strings.t(entry.summary))
                .setView(box)
                .setPositiveButton(Strings.t("Save"), null)
                .setNegativeButton(Strings.t("Cancel"), null));
        editing(entry, field, dialog);
        // The reason is about the text as it was at Save: it goes when the text is changed.
        field.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                problem.setVisibility(View.GONE);
            }
        });
        // Set on the button itself: a builder's listener closes the dialog whatever it finds.
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(button -> {
            String typed = field.getText().toString().trim();
            String reason = Settings.problem(entry, typed);
            if (reason != null) {
                problem.setText(Strings.t(reason));
                problem.setVisibility(View.VISIBLE);
                problem.announceForAccessibility(problem.getText());
                return;
            }
            Settings.putString(entry.key, typed);
            dialog.dismiss();
            rebuild();
        });
    }

    /** What this version changed for the app, in English: the notes come from the changelog. */
    private void showNews() {
        Settings.newsSeen(registry);
        StringBuilder changes = new StringBuilder();
        for (String note : registry.notes) changes.append(changes.length() == 0 ? "" : "\n\n").append("• ").append(note);
        show(dialog()
                .setTitle(Strings.format("What's new in %1$s %2$s", registry.name, registry.version))
                .setMessage(changes)
                .setPositiveButton(Strings.t("Close"), null));
        rebuild();
    }

    private void confirmReset() {
        show(dialog()
                .setTitle(Strings.t("Reset to defaults?"))
                .setMessage(Strings.format("Every %1$s setting goes back to how it was when %2$s was patched, "
                        + "and %1$s is no longer paused.", registry.name, registry.app))
                .setNegativeButton(Strings.t("Cancel"), null)
                .setPositiveButton(Strings.t("Reset"), (dialog, which) -> {
                    Settings.reset();
                    for (Registry.Entry font : fontEntries()) FontFile.delete(context, font.key);
                    rebuild();
                }));
    }

    // ---------------------------------------------------------------------------------------------
    // Export, import, report

    private void exportSettings() {
        Intent intent = new Intent(Intent.ACTION_CREATE_DOCUMENT)
                .addCategory(Intent.CATEGORY_OPENABLE)
                .setType("application/json")
                .putExtra(Intent.EXTRA_TITLE, "lurk-" + registry.app.toLowerCase(Locale.ROOT) + "-settings.json");
        launch(intent, REQUEST_EXPORT);
    }

    private void importSettings() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT)
                .addCategory(Intent.CATEGORY_OPENABLE)
                .setType("*/*")
                .putExtra(Intent.EXTRA_MIME_TYPES,
                        new String[]{"application/json", "text/plain", "application/octet-stream"});
        launch(intent, REQUEST_IMPORT);
    }

    /** The settings that take a font file. */
    private List<Registry.Entry> fontEntries() {
        List<Registry.Entry> fonts = new ArrayList<>();
        for (Registry.Entry entry : registry.entries) {
            if (entry.font != null) fonts.add(entry);
        }
        return fonts;
    }

    private void pickFont(Registry.Entry entry) {
        // Any type: file apps know fonts under many type names, or none.
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("*/*");
        try {
            // The request says which setting it is for, so it still does after the screen was made again.
            if (!host.pick(intent, REQUEST_FONT + fontEntries().indexOf(entry))) toast(Strings.t("A file can't be picked in a root mount install."));
        } catch (ActivityNotFoundException e) {
            toast(Strings.t("No file picker on this device."));
        }
    }

    private void readFont(Uri uri, Registry.Entry entry) {
        background.execute(() -> {
            boolean saved = false;
            try (InputStream input = context.getContentResolver().openInputStream(uri)) {
                saved = input != null && FontFile.save(context, entry.key, input);
            } catch (Exception e) {
                Logger.w("settings: font not saved: " + e.getClass().getSimpleName());
            }
            boolean done = saved;
            MAIN.post(() -> {
                if (done) Settings.putString(entry.key, entry.font);
                if (!done) toast(Strings.t(FontFile.wanted(entry.key)));
                else toast(entry.restart ? Strings.t("Font saved. Restart the app to use it.") : Strings.t("Font saved."));
                if (!gone) rebuild();
            });
        });
    }

    private void launch(Intent intent, int request) {
        try {
            if (host.pick(intent, request)) return;
        } catch (ActivityNotFoundException e) {
            toast(Strings.t("No file picker on this device."));
            return;
        }
        // A host that can't get a file picker's result back: the clipboard carries the settings instead.
        ClipboardManager clipboard = context.getSystemService(ClipboardManager.class);
        if (clipboard == null) {
            toast(Strings.t("No clipboard on this device."));
        } else if (request == REQUEST_EXPORT) {
            try {
                clipboard.setPrimaryClip(ClipData.newPlainText(Strings.format("%s settings", registry.name),
                        Backup.export(registry, Settings.values(), context.getPackageName())));
                toast(Strings.t("Settings copied. Paste them into a note or file to keep them."));
            } catch (Exception e) {
                Logger.w("settings: export failed: " + e.getClass().getSimpleName());
                toast(Strings.t("Couldn't copy the settings."));
            }
        } else {
            ClipData clip = clipboard.getPrimaryClip();
            CharSequence text = clip == null || clip.getItemCount() == 0 ? null : clip.getItemAt(0).coerceToText(context);
            if (text == null || text.length() == 0) {
                toast(Strings.t("Copy the exported settings first, then tap Import again."));
            } else if (text.length() > MAX_IMPORT_BYTES) {
                toast(Strings.t("Couldn't read that: too large."));
            } else {
                applyImport(text.toString());
            }
        }
    }

    /** A file picker's result, from the host's onActivityResult. */
    void onPicked(int request, int resultCode, Intent data) {
        Uri uri = data == null ? null : data.getData();
        if (resultCode != Activity.RESULT_OK || uri == null) return;
        if (request == REQUEST_EXPORT) writeExport(uri);
        else if (request == REQUEST_IMPORT) readImport(uri);
        else if (request >= REQUEST_FONT && request - REQUEST_FONT < fontEntries().size()) {
            readFont(uri, fontEntries().get(request - REQUEST_FONT));
        }
    }

    private void writeExport(Uri uri) {
        background.execute(() -> {
            boolean saved = false;
            try (OutputStream output = context.getContentResolver().openOutputStream(uri, "wt")) {
                if (output == null) throw new IllegalStateException("no output stream");
                output.write(Backup.export(registry, Settings.values(), context.getPackageName()).getBytes(StandardCharsets.UTF_8));
                saved = true;
            } catch (Exception e) {
                Logger.w("settings: export failed: " + e.getClass().getSimpleName());
            }
            String result = saved ? Strings.t("Settings saved.") : Strings.t("Couldn't save the settings.");
            // Also when the screen is gone by now: the person still wants to know.
            MAIN.post(() -> toast(result));
        });
    }

    private void readImport(Uri uri) {
        background.execute(() -> {
            String text = readFile(uri);
            MAIN.post(() -> {
                if (text == null) toast(Strings.t("Couldn't read that file."));
                else if (!gone) applyImport(text);
            });
        });
    }

    /** The picked file's text, or null when it can't be read or is too large for a settings file. */
    private String readFile(Uri uri) {
        try (InputStream input = context.getContentResolver().openInputStream(uri)) {
            if (input == null) throw new IllegalStateException("no input stream");
            ByteArrayOutputStream bytes = new ByteArrayOutputStream();
            byte[] buffer = new byte[8192];
            for (int n; (n = input.read(buffer)) != -1; ) {
                if (bytes.size() + n > MAX_IMPORT_BYTES) throw new IllegalStateException("file too large");
                bytes.write(buffer, 0, n);
            }
            return new String(bytes.toByteArray(), StandardCharsets.UTF_8);
        } catch (Exception e) {
            Logger.w("settings: import failed: " + e.getClass().getSimpleName());
            return null;
        }
    }

    private void applyImport(String text) {
        Backup.Plan plan;
        try {
            plan = Backup.plan(text, registry, Settings.values());
        } catch (Exception | StackOverflowError e) {
            // The error is a file of thousands of nested brackets, which org.json reads recursively.
            show(dialog().setTitle(Strings.format("Not a %s settings file", registry.name))
                    .setMessage(Strings.t("Pick a file made with Export settings."))
                    .setPositiveButton(Strings.t("OK"), null));
            return;
        }
        StringBuilder message = new StringBuilder();
        if (!plan.app.isEmpty() && !plan.app.equals(registry.app)) {
            message.append(Strings.format("This file is from %1$s: only the settings %2$s also has are used.",
                    plan.app, registry.app)).append("\n\n");
        }
        for (String line : plan.lines) message.append("• ").append(line).append('\n');
        if (plan.unchanged > 0) {
            message.append(plan.lines.isEmpty() ? "" : "\n").append(plan.unchanged == 1
                    ? Strings.t("1 setting already matches.")
                    : Strings.format("%d settings already match.", plan.unchanged)).append('\n');
        }
        if (!plan.skipped.isEmpty()) {
            message.append('\n').append(Strings.format("Left out (not in this build, or a value it can't "
                    + "take): %s", TextUtils.join(", ", plan.skipped))).append('\n');
        }
        if (plan.changes.isEmpty()) {
            show(dialog().setTitle(Strings.t("Nothing to change")).setMessage(message.toString().trim())
                    .setPositiveButton(Strings.t("OK"), null));
            return;
        }
        int count = plan.changes.size();
        show(dialog()
                .setTitle(count == 1 ? Strings.t("Import 1 change?") : Strings.format("Import %d changes?", count))
                .setMessage(message.toString().trim())
                .setNegativeButton(Strings.t("Cancel"), null)
                .setPositiveButton(Strings.t("Import"), (dialog, which) -> {
                    Settings.putAll(plan.changes);
                    rebuild();
                    toast(count == 1 ? Strings.t("1 setting changed.")
                            : Strings.format("%d settings changed.", count));
                }));
    }

    private void reportProblem() {
        String appVersion = Settings.appVersion(context);
        // A report from the dialog says so: that install's manifest isn't the patched one (a mount install),
        // which explains manifest patches that seem to do nothing. The device line is part of the report, which
        // is written in English for whoever reads the issue, so the dialog shows it as it will be sent.
        String device = "Android " + Build.VERSION.RELEASE + " (API " + Build.VERSION.SDK_INT + "), "
                + Build.MANUFACTURER + " " + Build.MODEL
                + (host instanceof SettingsDialog ? ", mount install (the app's manifest isn't the patched one)" : "");
        String crash = CrashReport.last();
        String url = Report.url(registry, Settings.values(), Settings.pauseRequested(), appVersion, device, crash);
        show(dialog()
                .setTitle(Strings.t("Report a problem"))
                .setMessage(Strings.format("Opens GitHub's bug report form with these filled in: %s, which "
                        + "switches are on, what each choice is set to and which lists are filled in (not what "
                        + "is in them). GitHub receives these when the page opens. An issue is only created when "
                        + "you submit the form, which needs a GitHub account. Say what happened and add the "
                        + "steps.", registry.app + " " + appVersion + ", "
                        + registry.name + " " + registry.version + ", " + device)
                        + (crash == null ? "" : "\n\n" + Strings.t("The last crash is filled in too:") + "\n" + crash))
                .setNegativeButton(Strings.t("Cancel"), null)
                .setPositiveButton(Strings.t("Open GitHub"), (dialog, which) -> {
                    try {
                        context.startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
                    } catch (ActivityNotFoundException e) {
                        toast(Strings.t("No browser on this device."));
                    }
                }));
    }

    private void openProject() {
        try {
            context.startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(Report.PROJECT)));
        } catch (ActivityNotFoundException e) {
            toast(Strings.t("No browser on this device."));
        }
    }

    private void toast(String text) {
        Toast.makeText(context, text, Toast.LENGTH_SHORT).show();
    }
}
