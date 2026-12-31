/*
 * Copyright 2026 Hushfeed contributors
 * https://github.com/SysAdminDoc/hushfeed
 *
 * Modified for HushPine (PineDrama), 2026.
 */
package app.morphe.extension.pinedrama.privacy;

import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.res.ColorStateList;
import android.graphics.Typeface;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.TextView;

import java.lang.ref.WeakReference;
import java.util.ArrayDeque;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.shared.Utils;
import app.morphe.extension.pinedrama.privacy.AccountCleanupSources.Kind;
import app.morphe.extension.pinedrama.settings.L10n;
import app.morphe.extension.pinedrama.settings.preference.SettingsUi;

/**
 * The box a running removal shows in the settings window (Hushfeed #650): how many are gone,
 * Cancel, and a log of what became of each item, newest first.
 *
 * <p>A tap outside never closes it. Close (or Back) puts it away while the run goes on, and a tap
 * on any of the removal rows brings it back. Once the run ends the box stays with the result
 * until it's closed; a run whose box was put away ends with a notice instead. While the run goes
 * on the box keeps the screen on, since a run waits whenever PineDrama isn't on screen.</p>
 *
 * <p>Everything here runs on the main thread.</p>
 */
final class CleanupBox {
    static final String KEY = "hushpine_cleanup_box";
    static final String COUNT_TAG = "hushpine_cleanup_count";
    static final String DETAIL_TAG = "hushpine_cleanup_detail";
    static final String BAR_TAG = "hushpine_cleanup_bar";
    static final String LOG_TAG = "hushpine_cleanup_log";
    /** "It keeps going if you close this box", true only while the run goes on. */
    static final String HINT_TAG = "hushpine_cleanup_hint";
    /** Log lines kept; the oldest go first. */
    static final int LOG_LINES = 300;
    /** Characters of a caption the log shows. */
    static final int LABEL_CHARACTERS = 60;

    private final Kind kind;
    private final Runnable cancel;
    private final ArrayDeque<String> log = new ArrayDeque<>();
    private int removed;
    private int checked;
    /** The run's last word, or null while it goes on. */
    private String ended;
    private boolean cancelled;
    private WeakReference<AlertDialog> shown = new WeakReference<>(null);

    CleanupBox(Kind kind, Runnable cancel) {
        this.kind = kind;
        this.cancel = cancel;
    }

    /** The box on screen now, or null. */
    AlertDialog dialog() {
        AlertDialog dialog = shown.get();
        return dialog != null && dialog.isShowing() ? dialog : null;
    }

    boolean showing() {
        return dialog() != null;
    }

    boolean ended() {
        return ended != null;
    }

    /** Opens the box on the settings window {@code context} belongs to, or brings it forward. */
    boolean show(Context context) {
        if (showing()) return true;
        try {
            AlertDialog dialog = build(context);
            dialog.show();
            SettingsUi.dialogOpened(KEY, context, dialog);
            SettingsUi.styleStandardAlertDialog(dialog);
            TextView heading = dialog.findViewById(android.R.id.title);
            if (heading != null) {
                heading.setGravity(Gravity.START);
                SettingsUi.markDialogHeading(heading);
            }
            Button stop = dialog.getButton(DialogInterface.BUTTON_NEGATIVE);
            // Set after show, so a tap on Cancel leaves the box up to say how the run ended.
            stop.setOnClickListener(view -> cancelRun());
            shown = new WeakReference<>(dialog);
            refresh();
            return true;
        } catch (Throwable throwable) {
            Logger.printException(() -> "Could not show the account cleanup box", throwable);
            return false;
        }
    }

    private AlertDialog build(Context context) {
        int gap = SettingsUi.dp(context, 20);
        LinearLayout page = new LinearLayout(context);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(gap, SettingsUi.dp(context, 4), gap, 0);

        TextView count = SettingsUi.text(context, "", SettingsUi.TEXT_TITLE, SettingsUi.textPrimary(), Typeface.BOLD);
        count.setTag(COUNT_TAG);
        count.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
        page.addView(count, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));

        ProgressBar bar = new ProgressBar(context, null, android.R.attr.progressBarStyleHorizontal);
        bar.setTag(BAR_TAG);
        bar.setProgressTintList(ColorStateList.valueOf(SettingsUi.accent()));
        bar.setIndeterminateTintList(ColorStateList.valueOf(SettingsUi.accent()));
        // The lists don't say how long they are, so the bar only shows the run is going.
        bar.setIndeterminate(true);
        // The count above says the same to TalkBack, once.
        bar.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        LinearLayout.LayoutParams barParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, SettingsUi.dp(context, 4));
        barParams.topMargin = SettingsUi.dp(context, 10);
        page.addView(bar, barParams);

        TextView detail = SettingsUi.text(context, "", SettingsUi.TEXT_BODY_SMALL,
                SettingsUi.textSecondary(), Typeface.NORMAL);
        detail.setTag(DETAIL_TAG);
        LinearLayout.LayoutParams detailParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        detailParams.topMargin = SettingsUi.dp(context, 8);
        page.addView(detail, detailParams);

        TextView hint = SettingsUi.text(context,
                L10n.t(context, "It keeps going if you close this box, and pauses while PineDrama isn't on screen."),
                SettingsUi.TEXT_CAPTION, SettingsUi.textSecondary(), Typeface.NORMAL);
        hint.setTag(HINT_TAG);
        LinearLayout.LayoutParams hintParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        hintParams.topMargin = SettingsUi.dp(context, 4);
        page.addView(hint, hintParams);

        TextView lines = SettingsUi.text(context, "", SettingsUi.TEXT_BODY_SMALL,
                SettingsUi.textPrimary(), Typeface.NORMAL);
        lines.setTag(LOG_TAG);
        lines.setLineSpacing(SettingsUi.dp(context, 4), 1f);
        lines.setTextIsSelectable(true);
        ScrollView scroll = new ScrollView(context);
        scroll.addView(lines, new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        LinearLayout.LayoutParams scrollParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, SettingsUi.dialogListHeight(context, 240));
        scrollParams.topMargin = SettingsUi.dp(context, 12);
        page.addView(scroll, scrollParams);

        AlertDialog dialog = new AlertDialog.Builder(context)
                .setTitle(title(context))
                .setView(page)
                .setPositiveButton(L10n.t(context, "Close"), (box, which) -> box.dismiss())
                .setNegativeButton(L10n.t(context, "Cancel"), null)
                .create();
        // Only Close or Back puts it away, never a tap that lands beside it.
        dialog.setCanceledOnTouchOutside(false);
        return dialog;
    }

    private String title(Context context) {
        switch (kind) {
            case REPOSTS:
                return L10n.t(context, "Remove all reposts");
            case NOTIFICATIONS:
                return L10n.t(context, "Remove all notifications");
            default:
                return L10n.t(context, "Clear Favorites");
        }
    }

    private void cancelRun() {
        if (ended != null || cancelled) return;
        cancelled = true;
        refresh();
        AlertDialog dialog = dialog();
        Context context = dialog != null ? dialog.getContext() : Utils.getContext();
        Utils.showToastShort(L10n.t(context, "Cancelled"));
        cancel.run();
    }

    void removed(int count) {
        removed = count;
        refresh();
    }

    /** One more item looked at, with what became of it for the log, or null for no line. */
    void checked(String line) {
        checked++;
        if (line != null) add(line);
        refresh();
    }

    /** A line for the log that isn't about one item. */
    void note(String line) {
        add(line);
        refresh();
    }

    private void add(String line) {
        log.addFirst(line);
        while (log.size() > LOG_LINES) log.removeLast();
    }

    /** The run's last word. Answers whether the box is on screen to show it. */
    boolean end(String text) {
        ended = text;
        refresh();
        return showing();
    }

    void close() {
        AlertDialog dialog = dialog();
        if (dialog != null) dialog.dismiss();
    }

    private void refresh() {
        AlertDialog dialog = dialog();
        if (dialog == null) return;
        Window window = dialog.getWindow();
        if (window == null) return;
        if (ended == null) {
            window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        } else {
            window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        }
        Context context = dialog.getContext();
        View root = window.getDecorView();
        TextView count = root.findViewWithTag(COUNT_TAG);
        ProgressBar bar = root.findViewWithTag(BAR_TAG);
        TextView detail = root.findViewWithTag(DETAIL_TAG);
        TextView lines = root.findViewWithTag(LOG_TAG);
        TextView hint = root.findViewWithTag(HINT_TAG);
        Button stop = dialog.getButton(DialogInterface.BUTTON_NEGATIVE);
        // Once the run has ended there's nothing left to keep going.
        hint.setVisibility(ended != null ? View.GONE : View.VISIBLE);

        count.setText(ended != null ? ended : AccountCleanup.progressText(context, kind, removed));
        bar.setVisibility(ended != null ? View.GONE : View.VISIBLE);
        detail.setText(L10n.f(context, "Checked: %1$d", checked));
        stop.setVisibility(ended != null ? View.GONE : View.VISIBLE);
        stop.setEnabled(!cancelled);

        StringBuilder text = new StringBuilder();
        for (String line : log) {
            if (text.length() > 0) text.append('\n');
            text.append(line);
        }
        lines.setText(text);
        lines.setVisibility(log.isEmpty() ? View.GONE : View.VISIBLE);
        // The log's scroll keeps a fixed height, so with nothing in it the box would hold an empty block.
        ((View) lines.getParent()).setVisibility(log.isEmpty() ? View.GONE : View.VISIBLE);
    }

    /** A caption as the log shows it: on one line, quoted, cut short. */
    static String quoted(String text) {
        String line = text == null ? "" : text.replace('\n', ' ').trim();
        if (line.length() > LABEL_CHARACTERS) {
            // Never between the two halves of an emoji.
            int cut = Character.isHighSurrogate(line.charAt(LABEL_CHARACTERS - 1)) ? LABEL_CHARACTERS - 1 : LABEL_CHARACTERS;
            line = line.substring(0, cut).trim() + "...";
        }
        return "\"" + line + "\"";
    }
}
