package app.tweakbox.extension.reddit;

import static app.tweakbox.extension.reddit.ChatSearchUi.accent;
import static app.tweakbox.extension.reddit.ChatSearchUi.attribute;
import static app.tweakbox.extension.reddit.ChatSearchUi.color;
import static app.tweakbox.extension.reddit.ChatSearchUi.dp;
import static app.tweakbox.extension.reddit.ChatSearchUi.icon;
import static app.tweakbox.extension.reddit.ChatSearchUi.resource;
import static app.tweakbox.extension.reddit.ChatSearchUi.string;
import static app.tweakbox.extension.reddit.ChatSearchUi.text;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.res.ColorStateList;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Handler;
import android.os.Looper;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.format.DateFormat;
import android.text.format.Formatter;
import android.text.style.AbsoluteSizeSpan;
import android.text.style.ForegroundColorSpan;
import android.text.style.StyleSpan;
import android.view.Gravity;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;

import java.io.File;
import java.text.NumberFormat;
import java.util.Date;
import java.util.EnumMap;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** How chat search keeps its own copy of messages, what that copy holds, and a way to delete it. */
final class ChatSettings {
    private static final long REFRESH_MS = 3000;

    final LinearLayout view;
    private final Activity activity;
    private final Handler ui = new Handler(Looper.getMainLooper());
    private final ExecutorService reader = Executors.newSingleThreadExecutor();
    private final Map<ChatPreferences.Keep, RadioButton> options = new EnumMap<>(ChatPreferences.Keep.class);
    private final RadioGroup choices;
    private final LinearLayout saved;
    private final TextView messages;
    private final TextView chats;
    private final TextView oldest;
    private final TextView size;
    private final TextView copies;
    private final TextView sizeLimit;
    private final TextView ageLimit;
    private final TextView note;
    private final TextView clear;
    private final Runnable refresh = this::refresh;
    private AlertDialog question;
    private boolean closed;
    private boolean selecting;

    private static final class Totals {
        long messages, rooms, oldest, listed, bytes;
        boolean partial;
    }

    ChatSettings(Activity activity) {
        this.activity = activity;
        view = new LinearLayout(activity);
        view.setOrientation(LinearLayout.VERTICAL);

        choices = new RadioGroup(activity);
        option(ChatPreferences.Keep.SAVED, "keep_saved", "keep_saved_summary");
        option(ChatPreferences.Keep.SESSION, "keep_session", "keep_session_summary");
        option(ChatPreferences.Keep.OFF, "keep_off", "keep_off_summary");
        view.addView(choices, new LinearLayout.LayoutParams(-1, -2));

        saved = new LinearLayout(activity);
        saved.setOrientation(LinearLayout.VERTICAL);
        saved.setPadding(dp(activity, 14), dp(activity, 10), dp(activity, 14), dp(activity, 12));
        GradientDrawable card = new GradientDrawable();
        card.setCornerRadius(dp(activity, 12));
        card.setColor(color(activity, "rdt_field_color"));
        saved.setBackground(card);
        messages = fact("saved_messages");
        chats = fact("saved_chats");
        oldest = fact("saved_oldest");
        size = fact("saved_size");
        View rule = new View(activity);
        rule.setBackgroundColor(color(activity, "rdt_line_color"));
        LinearLayout.LayoutParams ruleParams = new LinearLayout.LayoutParams(-1, Math.max(1, dp(activity, 1) / 2));
        ruleParams.topMargin = dp(activity, 6);
        ruleParams.bottomMargin = dp(activity, 2);
        saved.addView(rule, ruleParams);
        copies = choice("copies", v -> pickCopies());
        sizeLimit = choice("limit_size", v -> pickSizeLimit());
        ageLimit = choice("limit_age", v -> pickAgeLimit());
        updateLimits();
        note = text(activity, "Meta");
        note.setText(string(activity, "saved_note"));
        note.setTextColor(color(activity, "rdt_ds_color_tone2"));
        note.setPadding(0, dp(activity, 8), 0, 0);
        saved.addView(note);
        LinearLayout.LayoutParams savedParams = new LinearLayout.LayoutParams(-1, -2);
        savedParams.topMargin = dp(activity, 8);
        view.addView(saved, savedParams);

        clear = text(activity, "Body");
        clear.setText(string(activity, "saved_clear"));
        clear.setTextColor(accent(activity));
        clear.setTypeface(clear.getTypeface(), Typeface.BOLD);
        clear.setGravity(Gravity.CENTER_VERTICAL);
        clear.setMinHeight(dp(activity, 48));
        clear.setForeground(activity.getDrawable(attribute(activity, android.R.attr.selectableItemBackground)));
        if (Diagnostics.RECORDING) Diagnostics.watch(clear, "history.clear");
        clear.setOnClickListener(v -> ask("saved_clear", "saved_clear_confirm", "saved_delete",
                () -> apply(true), null));
        view.addView(clear, new LinearLayout.LayoutParams(-1, -2));

        select(ChatPreferences.keep(activity));
        choices.setOnCheckedChangeListener((group, id) -> { if (!selecting) choose(id); });
        refresh();
    }

    void close() {
        closed = true;
        ui.removeCallbacksAndMessages(null);
        reader.shutdownNow();
        if (question != null) question.dismiss();
    }

    private void option(ChatPreferences.Keep keep, String title, String summary) {
        RadioButton button = new RadioButton(activity);
        if (Diagnostics.RECORDING) Diagnostics.watch(button, "history.mode");
        button.setId(View.generateViewId());
        String name = activity.getString(string(activity, title));
        SpannableStringBuilder label = new SpannableStringBuilder(name);
        label.setSpan(new StyleSpan(Typeface.BOLD), 0, name.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        label.append('\n').append(activity.getString(string(activity, summary)));
        label.setSpan(new AbsoluteSizeSpan(13, true), name.length(), label.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        label.setSpan(new ForegroundColorSpan(color(activity, "rdt_ds_color_tone2")), name.length(), label.length(),
                Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        button.setText(label);
        button.setTextColor(color(activity, "rdt_ds_color_tone1"));
        button.setTextSize(15);
        button.setButtonTintList(new ColorStateList(new int[][]{{android.R.attr.state_checked}, {}},
                new int[]{accent(activity), color(activity, "rdt_ds_color_tone2")}));
        button.setPaddingRelative(dp(activity, 8), dp(activity, 8), 0, dp(activity, 8));
        options.put(keep, button);
        choices.addView(button, new RadioGroup.LayoutParams(-1, -2));
    }

    private TextView fact(String label) {
        LinearLayout row = new LinearLayout(activity);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setMinimumHeight(dp(activity, 28));
        TextView name = text(activity, "Body.Small");
        name.setText(string(activity, label));
        name.setTextColor(color(activity, "rdt_ds_color_tone2"));
        row.addView(name, new LinearLayout.LayoutParams(0, -2, 1));
        TextView value = text(activity, "Body.Small");
        value.setTextColor(color(activity, "rdt_ds_color_tone1"));
        value.setTypeface(value.getTypeface(), Typeface.BOLD);
        value.setText("…");
        row.addView(value);
        saved.addView(row, new LinearLayout.LayoutParams(-1, -2));
        return value;
    }

    private TextView choice(String label, View.OnClickListener onClick) {
        LinearLayout row = new LinearLayout(activity);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setMinimumHeight(dp(activity, 40));
        row.setForeground(activity.getDrawable(attribute(activity, android.R.attr.selectableItemBackground)));
        if (Diagnostics.RECORDING) Diagnostics.watch(row, "history.choice");
        row.setOnClickListener(onClick);
        TextView name = text(activity, "Body.Small");
        name.setText(string(activity, label));
        name.setTextColor(color(activity, "rdt_ds_color_tone1"));
        row.addView(name, new LinearLayout.LayoutParams(0, -2, 1));
        TextView value = text(activity, "Body.Small");
        value.setTextColor(accent(activity));
        value.setTypeface(value.getTypeface(), Typeface.BOLD);
        row.addView(value);
        ImageView chevron = new ImageView(activity);
        chevron.setImageResource(icon(activity, "icon_chevron_right"));
        chevron.setImageTintList(ColorStateList.valueOf(color(activity, "rdt_ds_color_tone2")));
        chevron.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        LinearLayout.LayoutParams cp = new LinearLayout.LayoutParams(dp(activity, 16), dp(activity, 16));
        cp.setMarginStart(dp(activity, 4));
        row.addView(chevron, cp);
        saved.addView(row, new LinearLayout.LayoutParams(-1, -2));
        return value;
    }

    private void updateLimits() {
        copies.setText(string(activity, ChatPreferences.copies(activity) ? "copies_all" : "copies_downloads"));
        sizeLimit.setText(sizeLabel(ChatPreferences.megabytes(activity)));
        ageLimit.setText(ageLabel(ChatPreferences.days(activity)));
    }

    private String sizeLabel(int megabytes) {
        if (megabytes <= 0) return activity.getString(string(activity, "limit_none"));
        if (megabytes >= 1000 && megabytes % 1000 == 0) {
            return activity.getString(string(activity, "limit_gb"), megabytes / 1000);
        }
        return activity.getString(string(activity, "limit_mb"), megabytes);
    }

    private String ageLabel(int days) {
        if (days <= 0) return activity.getString(string(activity, "limit_none"));
        if (days % 365 == 0) {
            int years = days / 365;
            return activity.getResources().getQuantityString(
                    resource(activity, "plurals", ChatSearchUi.PREFIX + "limit_years"), years, years);
        }
        return activity.getString(string(activity, "limit_days"), days);
    }

    private void pickCopies() {
        boolean current = ChatPreferences.copies(activity);
        CharSequence[] labels = {activity.getString(string(activity, "copies_all_detail")),
                activity.getString(string(activity, "copies_downloads_detail"))};
        pick("copies", labels, current ? 0 : 1, which -> {
            if ((which == 0) == current) return;
            ChatPreferences.copies(activity, which == 0);
            applyLimit();
        });
    }

    private void pickSizeLimit() {
        int current = ChatPreferences.megabytes(activity);
        CharSequence[] labels = new CharSequence[ChatPreferences.SIZES.length];
        int checked = 0;
        for (int i = 0; i < ChatPreferences.SIZES.length; i++) {
            labels[i] = sizeLabel(ChatPreferences.SIZES[i]);
            if (ChatPreferences.SIZES[i] == current) checked = i;
        }
        pick("limit_size", labels, checked, which -> {
            int chosen = ChatPreferences.SIZES[which];
            if (chosen == current) return;
            ChatPreferences.megabytes(activity, chosen);
            applyLimit();
        });
    }

    private void pickAgeLimit() {
        int current = ChatPreferences.days(activity);
        CharSequence[] labels = new CharSequence[ChatPreferences.AGES.length];
        int checked = 0;
        for (int i = 0; i < ChatPreferences.AGES.length; i++) {
            labels[i] = ageLabel(ChatPreferences.AGES[i]);
            if (ChatPreferences.AGES[i] == current) checked = i;
        }
        pick("limit_age", labels, checked, which -> {
            int chosen = ChatPreferences.AGES[which];
            if (chosen == current) return;
            ChatPreferences.days(activity, chosen);
            applyLimit();
        });
    }

    private void pick(String title, CharSequence[] labels, int checked, java.util.function.IntConsumer selected) {
        if (question != null) question.dismiss();
        SoftKeyboard.hide(activity);
        question = new AlertDialog.Builder(activity)
                .setTitle(string(activity, title))
                .setSingleChoiceItems(labels, checked, (dialog, which) -> {
                    dialog.dismiss();
                    if (!closed) selected.accept(which);
                })
                .setNegativeButton(string(activity, "cancel"), null)
                .show();
        if (Diagnostics.RECORDING) Diagnostics.dialog(question);
    }

    private void applyLimit() {
        updateLimits();
        ChatSearch.HOME_STATE.directory.limit(activity, () -> ui.post(() -> {
            if (!closed) refresh();
        }));
    }

    private void select(ChatPreferences.Keep keep) {
        selecting = true;
        choices.check(options.get(keep).getId());
        selecting = false;
        saved.setVisibility(keep == ChatPreferences.Keep.SAVED ? View.VISIBLE : View.GONE);
    }

    private void choose(int id) {
        ChatPreferences.Keep before = ChatPreferences.keep(activity);
        ChatPreferences.Keep next = before;
        for (Map.Entry<ChatPreferences.Keep, RadioButton> entry : options.entrySet()) {
            if (entry.getValue().getId() == id) next = entry.getKey();
        }
        if (next == before) return;
        ChatPreferences.Keep chosen = next;
        Runnable change = () -> {
            ChatPreferences.keep(activity, chosen);
            select(chosen);
            apply(false);
        };
        // Both other choices delete what is saved, so leaving the default needs a yes.
        if (before == ChatPreferences.Keep.SAVED && ChatStorage.files(activity).length > 0) {
            ask(next == ChatPreferences.Keep.OFF ? "keep_off" : "keep_session", "keep_delete_confirm", "saved_delete",
                    change, () -> select(before));
        } else {
            change.run();
        }
    }

    private void ask(String title, String message, String action, Runnable yes, Runnable no) {
        boolean[] accepted = {false};
        SoftKeyboard.hide(activity);
        question = new AlertDialog.Builder(activity)
                .setTitle(string(activity, title))
                .setMessage(string(activity, message))
                .setNegativeButton(string(activity, "cancel"), null)
                .setPositiveButton(string(activity, action), (dialog, which) -> {
                    accepted[0] = true;
                    yes.run();
                })
                .setOnDismissListener(dialog -> { if (!accepted[0] && no != null && !closed) no.run(); })
                .show();
        if (Diagnostics.RECORDING) Diagnostics.dialog(question);
    }

    private void apply(boolean erase) {
        clear.setEnabled(false);
        ChatSearch.HOME_STATE.directory.apply(activity, erase, () -> ui.post(() -> {
            if (!closed) refresh();
        }));
    }

    /** Files are counted off the main thread and again while open, because search may still be saving. */
    private void refresh() {
        ui.removeCallbacks(refresh);
        if (closed) return;
        reader.execute(() -> {
            Totals totals = read();
            ui.post(() -> {
                if (closed) return;
                bind(totals);
                ui.removeCallbacks(refresh);
                ui.postDelayed(refresh, REFRESH_MS);
            });
        });
    }

    private Totals read() {
        Totals result = new Totals();
        for (File file : ChatStorage.files(activity)) {
            for (String suffix : new String[]{"", "-journal", "-wal"}) {
                result.bytes += new File(file.getPath() + suffix).length();
            }
            try (ChatHistoryDatabase database = new ChatHistoryDatabase(file, true)) {
                long[] part = ChatHistoryStore.totals(database);
                result.messages += part[0];
                result.rooms += part[1];
                if (part[2] > 0 && (result.oldest == 0 || part[2] < result.oldest)) result.oldest = part[2];
                result.listed += part[3];
            } catch (RuntimeException busy) {
                // Being written or deleted right now. The next refresh reads it.
                result.partial = true;
            }
        }
        return result;
    }

    private void bind(Totals totals) {
        boolean stopped = ChatSearch.HOME_STATE.directory.storage.error;
        note.setText(string(activity, stopped ? "saved_failed" : "saved_note"));
        note.setTextColor(color(activity, stopped ? "rdt_ds_color_caution" : "rdt_ds_color_tone2"));
        String used = Formatter.formatShortFileSize(activity, totals.bytes);
        int limitMb = ChatPreferences.megabytes(activity);
        size.setText(limitMb > 0
                ? activity.getString(string(activity, "saved_size_of"), used, sizeLabel(limitMb))
                : used);
        clear.setEnabled(totals.bytes > 0);
        clear.setAlpha(totals.bytes > 0 ? 1f : 0.4f);
        if (totals.partial) return;
        NumberFormat number = NumberFormat.getIntegerInstance();
        messages.setText(number.format(totals.messages));
        chats.setText(activity.getString(string(activity, "saved_chats_value"),
                number.format(totals.rooms), number.format(totals.listed)));
        oldest.setText(totals.oldest == 0 ? "–"
                : DateFormat.getMediumDateFormat(activity).format(new Date(totals.oldest)));
    }
}
