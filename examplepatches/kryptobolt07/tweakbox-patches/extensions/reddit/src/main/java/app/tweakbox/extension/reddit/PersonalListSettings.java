package app.tweakbox.extension.reddit;

import static app.tweakbox.extension.reddit.ChatSearchUi.accent;
import static app.tweakbox.extension.reddit.ChatSearchUi.attribute;
import static app.tweakbox.extension.reddit.ChatSearchUi.color;
import static app.tweakbox.extension.reddit.ChatSearchUi.dp;
import static app.tweakbox.extension.reddit.PersonalLists.ADULT;
import static app.tweakbox.extension.reddit.PersonalLists.ARCHIVED;
import static app.tweakbox.extension.reddit.PersonalLists.AUTO_SAVE;
import static app.tweakbox.extension.reddit.PersonalLists.DOWNVOTED;
import static app.tweakbox.extension.reddit.PersonalLists.HIDDEN;
import static app.tweakbox.extension.reddit.PersonalLists.HISTORY;
import static app.tweakbox.extension.reddit.PersonalLists.SAVED;
import static app.tweakbox.extension.reddit.PersonalLists.UPVOTED;

import android.app.Activity;
import android.app.AlertDialog;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Handler;
import android.os.Looper;
import android.text.format.Formatter;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.text.NumberFormat;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Per-account settings for Saved, History, Hidden, Upvoted and Downvoted lists:
 * mode selection (Off / Live or Recent / Saved on this device), limits, prerequisite-guided options,
 * and local saved-data management.
 */
final class PersonalListSettings {
    private static final int INSET_DP = 16;
    private static final int CARD_RADIUS_DP = 12;
    private static final int CARD_PAD_X_DP = 14;
    private static final int CARD_PAD_TOP_DP = 8;
    private static final int CARD_PAD_BOTTOM_DP = 10;
    private static final int DATA_ROW_MIN_DP = 36;
    private static final int ACTION_ROW_MIN_DP = 48;

    private static final PersonalListOptions.Mode[] MODES = {
            PersonalListOptions.Mode.OFF,
            PersonalListOptions.Mode.LIVE,
            PersonalListOptions.Mode.INDEX,
    };

    private final Activity activity;
    private final String owner = PersonalLists.owner();
    private final Handler ui = new Handler(Looper.getMainLooper());
    private final ExecutorService reader = Executors.newSingleThreadExecutor();
    private final Map<String, View> modeRows = new HashMap<>();
    private final Map<String, View> limitContainers = new HashMap<>();
    private final Map<String, View> limitRows = new HashMap<>();
    private final Map<String, View> dataRows = new HashMap<>();
    private final Map<String, TextView> dataCounts = new HashMap<>();
    private final Map<String, TextView> dataClears = new HashMap<>();
    private LinearLayout limitGroup;
    private View refreshToggle, adultToggle, archivedToggle, automaticToggle;
    private TextView spaceUsed;
    private TextView clearAll;
    private ChoiceSheet picker;
    private AlertDialog dialog;
    private boolean closed;

    static void fill(SettingsPage page, LinearLayout column) {
        new PersonalListSettings(page, column);
    }

    private PersonalListSettings(SettingsPage page, LinearLayout column) {
        this.activity = page.activity;
        if (owner == null) {
            page.section(column, SettingsPage.string(activity, "list_unavailable"));
            return;
        }

        page.section(column, SettingsPage.string(activity, "list_section_lists"));
        for (String key : PersonalListOptions.DEFAULT_ORDER) {
            final View row = RedditCompose.create(activity);
            if (Diagnostics.RECORDING) Diagnostics.delegated(row, "lists.mode");
            modeRows.put(key, row);
            column.addView(row);
        }

        page.section(column, SettingsPage.string(activity, "list_options"));
        // It has nothing to refresh without a History tab, Reddit's own or ours.
        refreshToggle = page.toggle("auto_refresh_history", text("auto_refresh_history"),
                ExtraFeatures.AUTO_REFRESH_HISTORY, Collections.singletonList(new SettingsNeed(
                        listTitle(HISTORY) + " · " + modeLabel(HISTORY, PersonalListOptions.Mode.LIVE),
                        () -> PersonalListOptions.historyShown(owner), this::showHistory)), on -> refresh());
        column.addView(refreshToggle);
        limitGroup = new LinearLayout(activity);
        limitGroup.setOrientation(LinearLayout.VERTICAL);
        column.addView(limitGroup);
        buildLimitRow(SAVED, "saved_limit");
        buildLimitRow(HISTORY, "history_limit");
        buildLimitRow(HIDDEN, "hidden_limit");
        buildLimitRow(UPVOTED, "upvoted_limit");
        buildLimitRow(DOWNVOTED, "downvoted_limit");

        adultToggle = buildOptionToggle(column, ADULT, (c, value) -> {
            if (!isCurrent()) return;
            if (value && !PersonalListOptions.indexed(owner, HISTORY)) {
                confirmRequire(
                        activity.getString(SettingsPage.string(activity, "list_require_index_title"), listTitle(HISTORY)),
                        text("list_require_adult_message"),
                        () -> {
                            PersonalListOptions.setMode(owner, HISTORY, PersonalListOptions.Mode.INDEX);
                            PersonalListOptions.set(owner, ADULT, true);
                            refresh();
                        });
                return;
            }
            PersonalListOptions.set(owner, ADULT, value);
            refresh();
        });

        // Both add posts that only the archive brings back.
        if (InstalledPatches.recovery()) {
            final SettingsNeed archive = SettingsNeed.feature(activity, ExtraFeatures.ARCHIVE);
            final SettingsNeed copies = new SettingsNeed(kept(HISTORY),
                    () -> PersonalListOptions.indexed(owner, HISTORY) || PersonalListOptions.indexed(owner, SAVED),
                    () -> PersonalListOptions.setMode(owner, HISTORY, PersonalListOptions.Mode.INDEX));
            final SettingsNeed saved = new SettingsNeed(kept(SAVED),
                    () -> PersonalListOptions.indexed(owner, SAVED),
                    () -> PersonalListOptions.setMode(owner, SAVED, PersonalListOptions.Mode.INDEX));
            final SettingsNeed archived = new SettingsNeed(text(ARCHIVED),
                    () -> PersonalListOptions.enabled(owner, ARCHIVED),
                    () -> PersonalListOptions.set(owner, ARCHIVED, true));
            archivedToggle = buildDependentToggle(page, column, ARCHIVED, Arrays.asList(archive, copies));
            automaticToggle = buildDependentToggle(page, column, AUTO_SAVE, Arrays.asList(archive, saved, archived));
        }

        page.section(column, SettingsPage.string(activity, "list_data_section"));
        buildDataSection(column);

        page.onFinish(this::close);
        refresh();
        loadStats();
    }

    private void close() {
        closed = true;
        ui.removeCallbacksAndMessages(null);
        reader.shutdownNow();
        if (picker != null) picker.dismiss();
        dismissDialog();
    }

    private void dismissDialog() {
        if (dialog != null) {
            dialog.dismiss();
            dialog = null;
        }
    }

    private boolean isCurrent() {
        return !closed && owner.equals(PersonalLists.owner());
    }

    private String text(String name) {
        return activity.getString(SettingsPage.string(activity, name));
    }

    private static String iconName(String key) {
        switch (key) {
            case SAVED: return "icon_save";
            case HISTORY: return "icon_clock";
            case HIDDEN: return "icon_hide";
            case UPVOTED: return "icon_upvote";
            case DOWNVOTED: return "icon_downvote";
            default: return "icon_text_post";
        }
    }

    private String listTitle(String key) {
        switch (key) {
            case SAVED: return text("search_saved");
            case HISTORY: return text("search_visits");
            case HIDDEN: return text("search_hidden");
            case UPVOTED: return text("search_upvoted");
            case DOWNVOTED: return text("search_downvoted");
            default: return key;
        }
    }

    private String limitTitle(String key) {
        switch (key) {
            case SAVED: return text("saved_limit");
            case HISTORY: return text("history_limit");
            case HIDDEN: return text("hidden_limit");
            case UPVOTED: return text("upvoted_limit");
            case DOWNVOTED: return text("downvoted_limit");
            default: return key;
        }
    }

    private String modeLabel(String key, PersonalListOptions.Mode mode) {
        final String off = PersonalLists.isFeedList(key) ? "list_mode_hidden" : "list_mode_reddit";
        if (mode == null) return text(off);
        switch (mode) {
            case LIVE: return text(HISTORY.equals(key) ? "list_mode_recent" : "list_mode_live");
            case INDEX: return text("list_mode_index");
            default: return text(off);
        }
    }

    private String modeSummary(String key, PersonalListOptions.Mode mode) {
        switch (mode) {
            case LIVE:
                return text(HISTORY.equals(key) ? "list_mode_recent_summary" : "list_mode_live_summary");
            case INDEX:
                return text("list_mode_index_summary");
            default:
                return text(PersonalLists.isFeedList(key) ? "list_mode_off_tab_summary" : "list_mode_off_summary");
        }
    }

    private String limitLabel(int value) {
        return value == 0
                ? text("unlimited")
                : activity.getString(SettingsPage.string(activity, "list_limit_count"), value);
    }

    private View buildOptionToggle(LinearLayout parent, String key,
                                   java.util.function.BiConsumer<android.content.Context, Boolean> write) {
        final View row = SettingsToggle.create(activity,
                c -> SettingsToggle.label(c, text(key), text(key + "_summary")),
                c -> isCurrent() && PersonalListOptions.enabled(owner, key),
                write);
        parent.addView(row);
        return row;
    }

    /** A list option that needs other settings: off without them, and turning it on asks for them. */
    private View buildDependentToggle(SettingsPage page, LinearLayout parent, String key, List<SettingsNeed> needs) {
        final View row = SettingsToggle.create(activity,
                c -> SettingsToggle.label(c, text(key), text(key + "_summary")),
                c -> isCurrent() && PersonalListOptions.enabled(owner, key) && SettingsNeed.met(needs),
                (c, value) -> {
                    if (!isCurrent()) return;
                    final Runnable store = () -> {
                        PersonalListOptions.set(owner, key, value);
                        refresh();
                    };
                    if (value) page.ask(text(key), needs, () -> { if (isCurrent()) store.run(); });
                    else store.run();
                });
        parent.addView(row);
        return row;
    }

    private String kept(String key) {
        return listTitle(key) + " · " + modeLabel(key, PersonalListOptions.Mode.INDEX);
    }

    /** Gives History its tab without keeping anything on the device. */
    private void showHistory() {
        PersonalListOptions.setMode(owner, HISTORY, PersonalListOptions.Mode.LIVE);
    }

    private void buildLimitRow(String key, String limitString) {
        final LinearLayout container = new LinearLayout(activity);
        container.setOrientation(LinearLayout.VERTICAL);
        final View row = RedditCompose.create(activity);
        if (Diagnostics.RECORDING) Diagnostics.delegated(row, "lists.limit");
        container.addView(row);
        limitContainers.put(key, container);
        limitRows.put(key, row);
        bindLimit(row, key, text(limitString));
    }

    private void syncLimitOrder(List<String> order) {
        boolean same = limitGroup.getChildCount() == order.size();
        for (int i = 0; same && i < order.size(); i++) {
            if (limitGroup.getChildAt(i) != limitContainers.get(order.get(i))) same = false;
        }
        if (same) return;
        limitGroup.removeAllViews();
        for (String key : order) {
            final View container = limitContainers.get(key);
            if (container != null) limitGroup.addView(container);
        }
    }

    private void refresh() {
        final boolean current = isCurrent();
        for (String key : PersonalListOptions.DEFAULT_ORDER) {
            final View modeRow = modeRows.get(key);
            if (modeRow != null) bindMode(modeRow, key);
        }
        final List<String> order = PersonalListOptions.order(owner);
        syncLimitOrder(order);
        for (String key : PersonalListOptions.DEFAULT_ORDER) {
            final boolean active = current && PersonalListOptions.active(owner, key);
            final View container = limitContainers.get(key);
            final View row = limitRows.get(key);
            if (container != null) container.setVisibility(active ? View.VISIBLE : View.GONE);
            if (row != null && active) bindLimit(row, key, limitTitle(key));
        }
        SettingsToggle.refresh(refreshToggle);
        SettingsToggle.refresh(adultToggle);
        SettingsToggle.refresh(archivedToggle);
        SettingsToggle.refresh(automaticToggle);
    }

    private void bindMode(View row, String key) {
        final String title = listTitle(key);
        final String subtitle = modeLabel(key, PersonalListOptions.mode(owner, key));
        SettingsPage.words(row, title + " " + subtitle);
        RedditCompose.content(row, (composer, flags) -> {
            RedditCompose.renderEntry(title, subtitle, SettingsIcon.of(iconName(key)), () -> {
                if (row.isShown() && isCurrent()) chooseMode(row, key);
                return RedditCompose.unit();
            }, composer);
            return RedditCompose.unit();
        });
    }

    private void chooseMode(View row, String key) {
        if (picker != null && picker.isOpen()) return;
        final PersonalListOptions.Mode current = PersonalListOptions.mode(owner, key);
        final CharSequence[] labels = new CharSequence[MODES.length];
        final CharSequence[] descriptions = new CharSequence[MODES.length];
        int selected = 0;
        for (int i = 0; i < MODES.length; i++) {
            labels[i] = modeLabel(key, MODES[i]);
            descriptions[i] = modeSummary(key, MODES[i]);
            if (current == MODES[i]) selected = i;
        }
        picker = ChoiceSheet.show(activity, listTitle(key), labels, descriptions, selected, index -> {
            if (!row.isShown() || !isCurrent()) return;
            PersonalListOptions.setMode(owner, key, MODES[index]);
            refresh();
        });
    }

    private void bindLimit(View row, String key, String title) {
        final boolean indexed = PersonalListOptions.indexed(owner, key);
        final String value = indexed ? limitLabel(PersonalListOptions.limit(owner, key)) : text("list_limit_index_only");
        SettingsPage.words(row, title + " " + value);
        RedditCompose.content(row, (composer, flags) -> {
            RedditCompose.renderEntry(title, value, null, () -> {
                if (!row.isShown() || !isCurrent() || !PersonalListOptions.active(owner, key)) {
                    return RedditCompose.unit();
                }
                if (!PersonalListOptions.indexed(owner, key)) {
                    final String name = listTitle(key);
                    confirmRequire(
                            activity.getString(SettingsPage.string(activity, "list_require_index_title"), name),
                            activity.getString(SettingsPage.string(activity, "list_require_limit_message"), name, name),
                            () -> {
                                PersonalListOptions.setMode(owner, key, PersonalListOptions.Mode.INDEX);
                                refresh();
                                chooseLimit(row, key, title);
                            });
                } else {
                    chooseLimit(row, key, title);
                }
                return RedditCompose.unit();
            }, composer);
            return RedditCompose.unit();
        });
    }

    private void chooseLimit(View row, String key, String title) {
        if (picker != null && picker.isOpen()) return;
        final int[] limits = PersonalListOptions.LIMITS;
        final String[] labels = new String[limits.length];
        final int current = PersonalListOptions.limit(owner, key);
        int selected = -1;
        for (int i = 0; i < limits.length; i++) {
            labels[i] = limitLabel(limits[i]);
            if (current == limits[i]) selected = i;
        }
        picker = ChoiceSheet.show(activity, title, labels, selected, index -> {
            if (!row.isShown() || !isCurrent() || !PersonalListOptions.indexed(owner, key)) return;
            PersonalListOptions.setLimit(owner, key, limits[index]);
            bindLimit(row, key, title);
            loadStats();
        });
    }

    private void confirmRequire(String title, String message, Runnable onAccept) {
        dismissDialog();
        SoftKeyboard.hide(activity);
        dialog = new AlertDialog.Builder(activity)
                .setTitle(title)
                .setMessage(message)
                .setNegativeButton(ChatSearchUi.string(activity, "cancel"), null)
                .setPositiveButton(SettingsPage.string(activity, "list_enable_action"), (d, which) -> {
                    if (!isCurrent()) return;
                    onAccept.run();
                })
                .show();
        if (Diagnostics.RECORDING) Diagnostics.dialog(dialog);
    }

    private void buildDataSection(LinearLayout column) {
        final int inset = dp(activity, INSET_DP);
        final LinearLayout card = new LinearLayout(activity);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(activity, CARD_PAD_X_DP), dp(activity, CARD_PAD_TOP_DP),
                dp(activity, CARD_PAD_X_DP), dp(activity, CARD_PAD_BOTTOM_DP));
        final GradientDrawable background = new GradientDrawable();
        background.setCornerRadius(dp(activity, CARD_RADIUS_DP));
        background.setColor(color(activity, "rdt_field_color"));
        card.setBackground(background);

        for (String key : PersonalListOptions.DEFAULT_ORDER) {
            final LinearLayout row = new LinearLayout(activity);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setMinimumHeight(dp(activity, DATA_ROW_MIN_DP));
            row.setForeground(activity.getDrawable(attribute(activity, android.R.attr.selectableItemBackground)));
            row.setClickable(false);

            final TextView name = ChatSearchUi.text(activity, "Body.Small");
            name.setText(listTitle(key));
            name.setTextColor(color(activity, "rdt_ds_color_tone2"));
            row.addView(name, new LinearLayout.LayoutParams(0, -2, 1f));

            final TextView count = ChatSearchUi.text(activity, "Body.Small");
            count.setTextColor(color(activity, "rdt_ds_color_tone1"));
            count.setTypeface(count.getTypeface(), Typeface.BOLD);
            count.setText("…");
            row.addView(count);

            final TextView clear = ChatSearchUi.text(activity, "Body.Small");
            clear.setText(SettingsPage.string(activity, "list_data_clear_one"));
            clear.setTextColor(accent(activity));
            clear.setTypeface(clear.getTypeface(), Typeface.BOLD);
            clear.setVisibility(View.GONE);
            final LinearLayout.LayoutParams clearParams = new LinearLayout.LayoutParams(-2, -2);
            clearParams.setMarginStart(dp(activity, 12));
            row.addView(clear, clearParams);

            dataRows.put(key, row);
            dataCounts.put(key, count);
            dataClears.put(key, clear);
            card.addView(row, new LinearLayout.LayoutParams(-1, -2));
        }

        final View rule = new View(activity);
        rule.setBackgroundColor(color(activity, "rdt_line_color"));
        final LinearLayout.LayoutParams ruleParams = new LinearLayout.LayoutParams(-1, Math.max(1, dp(activity, 1) / 2));
        ruleParams.topMargin = dp(activity, 6);
        ruleParams.bottomMargin = dp(activity, 4);
        card.addView(rule, ruleParams);

        final LinearLayout sizeRow = new LinearLayout(activity);
        sizeRow.setGravity(Gravity.CENTER_VERTICAL);
        sizeRow.setMinimumHeight(dp(activity, 28));
        final TextView sizeLabel = ChatSearchUi.text(activity, "Body.Small");
        sizeLabel.setText(SettingsPage.string(activity, "list_data_size"));
        sizeLabel.setTextColor(color(activity, "rdt_ds_color_tone2"));
        sizeRow.addView(sizeLabel, new LinearLayout.LayoutParams(0, -2, 1f));
        spaceUsed = ChatSearchUi.text(activity, "Body.Small");
        spaceUsed.setTextColor(color(activity, "rdt_ds_color_tone1"));
        spaceUsed.setTypeface(spaceUsed.getTypeface(), Typeface.BOLD);
        spaceUsed.setText("…");
        sizeRow.addView(spaceUsed);
        card.addView(sizeRow, new LinearLayout.LayoutParams(-1, -2));

        final LinearLayout.LayoutParams cardParams = new LinearLayout.LayoutParams(-1, -2);
        cardParams.setMarginStart(inset);
        cardParams.setMarginEnd(inset);
        column.addView(card, cardParams);

        clearAll = ChatSearchUi.text(activity, "Body");
        clearAll.setText(SettingsPage.string(activity, "list_data_clear_all"));
        clearAll.setTextColor(accent(activity));
        clearAll.setTypeface(clearAll.getTypeface(), Typeface.BOLD);
        clearAll.setGravity(Gravity.CENTER_VERTICAL);
        clearAll.setMinHeight(dp(activity, ACTION_ROW_MIN_DP));
        clearAll.setPaddingRelative(inset, 0, inset, 0);
        clearAll.setForeground(activity.getDrawable(attribute(activity, android.R.attr.selectableItemBackground)));
        clearAll.setEnabled(false);
        clearAll.setAlpha(0.4f);
        if (Diagnostics.RECORDING) Diagnostics.watch(clearAll, "lists.clear_all");
        clearAll.setOnClickListener(v -> confirmClearAll());
        column.addView(clearAll, new LinearLayout.LayoutParams(-1, -2));

        final TextView guide = ChatSearchUi.text(activity, "Body.Small");
        guide.setText(SettingsPage.string(activity, "list_data_guide"));
        guide.setTextColor(color(activity, "rdt_ds_color_tone2"));
        guide.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        guide.setPaddingRelative(inset, dp(activity, 4), inset, inset);
        column.addView(guide, new LinearLayout.LayoutParams(-1, -2));
    }

    private void loadStats() {
        if (!isCurrent()) return;
        reader.execute(() -> {
            PersonalLists.Stats stats;
            try {
                stats = PersonalLists.read(() -> PersonalLists.stats(owner));
            } catch (Exception error) {
                stats = null;
            }
            final PersonalLists.Stats loaded = stats;
            ui.post(() -> {
                if (!closed && loaded != null) bindStats(loaded);
            });
        });
    }

    private void bindStats(PersonalLists.Stats stats) {
        final NumberFormat number = NumberFormat.getIntegerInstance();
        for (String key : PersonalListOptions.DEFAULT_ORDER) {
            final int count = stats.count(key);
            final TextView countView = dataCounts.get(key);
            final TextView clearView = dataClears.get(key);
            final View row = dataRows.get(key);
            if (countView != null) countView.setText(number.format(count));
            if (clearView != null) clearView.setVisibility(count > 0 ? View.VISIBLE : View.GONE);
            if (row != null) {
                row.setClickable(count > 0);
                row.setFocusable(count > 0);
                row.setOnClickListener(count > 0 ? v -> confirmClearOne(key, count) : null);
            }
        }
        spaceUsed.setText(Formatter.formatShortFileSize(activity, stats.bytes));
        final boolean hasData = stats.total > 0;
        clearAll.setEnabled(hasData);
        clearAll.setAlpha(hasData ? 1f : 0.4f);
    }

    private void confirmClearOne(String key, int count) {
        if (!isCurrent()) return;
        dismissDialog();
        final String name = listTitle(key);
        final String formattedCount = NumberFormat.getIntegerInstance().format(count);
        SoftKeyboard.hide(activity);
        dialog = new AlertDialog.Builder(activity)
                .setTitle(activity.getString(SettingsPage.string(activity, "list_data_clear_one_title"), name))
                .setMessage(activity.getString(
                        SettingsPage.string(activity, "list_data_clear_one_message"), formattedCount, name))
                .setNegativeButton(ChatSearchUi.string(activity, "cancel"), null)
                .setPositiveButton(SettingsPage.string(activity, "list_data_clear_confirm"), (d, which) -> {
                    if (!isCurrent()) return;
                    PersonalLists.clear(owner, key);
                    loadStats();
                })
                .show();
        if (Diagnostics.RECORDING) Diagnostics.dialog(dialog);
    }

    private void confirmClearAll() {
        if (!isCurrent()) return;
        dismissDialog();
        SoftKeyboard.hide(activity);
        dialog = new AlertDialog.Builder(activity)
                .setTitle(SettingsPage.string(activity, "list_data_clear_all_title"))
                .setMessage(SettingsPage.string(activity, "list_data_clear_all_message"))
                .setNegativeButton(ChatSearchUi.string(activity, "cancel"), null)
                .setPositiveButton(SettingsPage.string(activity, "list_data_clear_confirm"), (d, which) -> {
                    if (!isCurrent()) return;
                    PersonalLists.clearAll(owner);
                    loadStats();
                })
                .show();
        if (Diagnostics.RECORDING) Diagnostics.dialog(dialog);
    }
}
