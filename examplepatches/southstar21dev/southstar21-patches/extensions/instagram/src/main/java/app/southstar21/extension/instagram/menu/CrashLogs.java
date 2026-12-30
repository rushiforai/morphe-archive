package app.southstar21.extension.instagram.menu;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.graphics.Typeface;
import android.util.TypedValue;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.util.List;

import app.southstar21.extension.instagram.Crashes;
import app.southstar21.extension.instagram.ui.StoppedNote;
import app.southstar21.extension.shared.settings.Fluid;
import app.southstar21.extension.shared.settings.Tr;

/**
 * Crash logs: every crash kept on the phone, newest first, and a page for each with its whole log
 * (all of the stack, the thread, the versions it happened on), to read, copy, report or delete.
 * There with or without the Community patch.
 */
final class CrashLogs {
    private final SettingsMenu menu;

    CrashLogs(SettingsMenu menu) {
        this.menu = menu;
    }

    /** "None", "1 crash, today, 10:54" or "3 crashes, the latest today, 10:54". */
    static String status(Context context) {
        List<Crashes.Entry> entries = Crashes.entries();
        if (entries.isEmpty()) return "None";
        boolean clock24 = android.text.format.DateFormat.is24HourFormat(context);
        String when = StoppedNote.when(entries.get(0).failure.time, System.currentTimeMillis(), clock24);
        return entries.size() == 1 ? Tr.f("1 crash, %s", when) : Tr.f("%1$s crashes, the latest %2$s", entries.size(), when);
    }

    View buildList() {
        Fluid.Palette p = menu.pal();
        LinearLayout list = menu.pageList();
        List<Crashes.Entry> entries = Crashes.entries();
        list.addView(app.southstar21.extension.shared.settings.HeroHeader.build(menu.activity,
                app.southstar21.extension.instagram.preview.PageHeroes.crashes(menu.activity, entries.size()), "Crash logs",
                "When Instagram closes unexpectedly, where it crashed is kept here. Open one to read its log, copy it, "
                        + "or send it in a bug report.", null, null));
        boolean clock24 = android.text.format.DateFormat.is24HourFormat(menu.activity);
        int orange = StoppedNote.color(menu.dark);
        LinearLayout card = menu.cardView();
        if (entries.isEmpty()) {
            TextView none = Fluid.text(menu.activity, "No crashes since this Instagram was installed.", 15, p.sub,
                    Typeface.DEFAULT);
            none.setPadding(menu.dp(20), menu.dp(16), menu.dp(20), menu.dp(16));
            card.addView(none);
        }
        for (int i = 0; i < entries.size(); i++) {
            Crashes.Entry e = entries.get(i);
            if (i > 0) card.addView(menu.homeDivider(false));
            String when = StoppedNote.when(e.failure.time, System.currentTimeMillis(), clock24);
            String about = (Crashes.UNKNOWN_PATCH_TITLE.equals(e.failure.patch) ? "" : e.failure.patch + ", ")
                    + e.failure.typeLine();
            card.addView(row(capital(when), about, e.kind, orange, () -> menu.push(() -> buildLog(e), true)));
        }
        list.addView(card);
        if (!entries.isEmpty()) {
            list.addView(menu.sectionFooter(Tr.n(entries.size(),
                    "The last 1 crash is kept, up to 20. A bug report sends the crashes of the last day, without anything personal.",
                    "The last %s crashes are kept, up to 20. A bug report sends the crashes of the last day, without anything personal.")));
        }

        list.addView(menu.sectionHeader("After a crash"));
        LinearLayout settings = menu.cardView();
        settings.addView(menu.rowKit.switchRow(Crashes.OFFER, Crashes.OFFER.title, Crashes.OFFER.summary, null));
        list.addView(settings);
        if (!entries.isEmpty()) {
            LinearLayout danger = menu.cardView();
            TextView clear = Fluid.text(menu.activity, "Delete all crash logs", 16, p.danger, Fluid.MEDIUM);
            clear.setPadding(menu.dp(20), menu.dp(16), menu.dp(20), menu.dp(16));
            clear.setBackground(menu.rowHighlight());
            clear.setOnClickListener(v -> menu.sheets.confirm("Delete all crash logs?",
                    "They're only on this phone, so they're gone for good. Reports already sent stay on GitHub.",
                    "Delete", true, () -> {
                        Crashes.clear();
                        menu.refreshTop();
                    }));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.topMargin = menu.dp(16);
            list.addView(danger, lp);
            danger.addView(clear);
        }
        return menu.page("Back", "Crash logs", list, null);
    }

    /** One crash: what it was, then its whole log, with Copy log, Report and Delete. */
    View buildLog(Crashes.Entry e) {
        Fluid.Palette p = menu.pal();
        boolean clock24 = android.text.format.DateFormat.is24HourFormat(menu.activity);
        LinearLayout list = menu.pageList();
        String when = StoppedNote.when(e.failure.time, System.currentTimeMillis(), clock24);
        list.addView(menu.bigTitle(e.kind, capital(when) + ". " + (Crashes.UNKNOWN_PATCH_TITLE.equals(e.failure.patch)
                ? Tr.t("Nothing in it points at a patch.") : Tr.f("It looks like %s was involved.", Tr.t(e.failure.patch)))));

        LinearLayout actions = new LinearLayout(menu.activity);
        TextView copy = Fluid.button(menu.activity, p, "Copy log", false, () -> {
            copy(e.text(clock24));
            Toast.makeText(menu.activity, Tr.t("Copied"), Toast.LENGTH_SHORT).show();
        });
        TextView report = Fluid.button(menu.activity, p, "Report", true, () -> menu.pageBuilders.reportCrash(
                Crashes.UNKNOWN_PATCH_TITLE.equals(e.failure.patch) ? null : e.failure.patch));
        LinearLayout.LayoutParams copyLp = new LinearLayout.LayoutParams(0, menu.dp(46), 1f);
        LinearLayout.LayoutParams reportLp = new LinearLayout.LayoutParams(0, menu.dp(46), 1f);
        reportLp.setMarginStart(menu.dp(10));
        actions.addView(copy, copyLp);
        actions.addView(report, reportLp);
        LinearLayout.LayoutParams actionsLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        actionsLp.setMargins(menu.dp(16), menu.dp(4), menu.dp(16), menu.dp(4));
        list.addView(actions, actionsLp);

        list.addView(menu.sectionHeader("Log"));
        LinearLayout card = menu.cardView();
        TextView log = Fluid.text(menu.activity, e.text(clock24), 12, p.text, Typeface.MONOSPACE);
        log.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        log.setTextDirection(View.TEXT_DIRECTION_LTR);
        log.setLineSpacing(0, 1.25f);
        log.setTextIsSelectable(true);
        log.setPadding(menu.dp(16), menu.dp(14), menu.dp(16), menu.dp(14));
        card.addView(log);
        list.addView(card);
        list.addView(menu.sectionFooter("Copy log copies all of it. A bug report sends a shorter version, with "
                + "messages that could hold something personal left out. Look the log over before posting it "
                + "somewhere public."));

        LinearLayout danger = menu.cardView();
        TextView delete = Fluid.text(menu.activity, "Delete this log", 16, p.danger, Fluid.MEDIUM);
        delete.setPadding(menu.dp(20), menu.dp(16), menu.dp(20), menu.dp(16));
        delete.setBackground(menu.rowHighlight());
        delete.setOnClickListener(v -> {
            Crashes.delete(e.failure.time);
            menu.pop();
            menu.refreshTop();
        });
        danger.addView(delete);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = menu.dp(16);
        list.addView(danger, lp);
        return menu.page("Crash logs", e.kind, list, null);
    }

    /** A row: a name, a line under it, a quiet word at the end, a chevron and a tap. */
    private View row(String title, String sub, String status, int statusColor, Runnable onClick) {
        LinearLayout row = menu.rowContainer(menu.dp(62));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        row.addView(menu.labels(title, sub, true), lp);
        TextView value = Fluid.text(menu.activity, status, 14, statusColor, Fluid.MEDIUM);
        value.setSingleLine(true);
        LinearLayout.LayoutParams valueLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        valueLp.setMarginStart(menu.dp(10));
        row.addView(value, valueLp);
        row.addView(menu.chevron());
        row.setBackground(menu.rowHighlight());
        row.setOnClickListener(v -> onClick.run());
        return row;
    }

    private static String capital(String s) {
        return s == null || s.isEmpty() ? s : Character.toUpperCase(s.charAt(0)) + s.substring(1);
    }

    private void copy(String text) {
        try {
            ClipboardManager cm = (ClipboardManager) menu.activity.getSystemService(Context.CLIPBOARD_SERVICE);
            if (cm != null) cm.setPrimaryClip(ClipData.newPlainText("Crash log", text));
        } catch (Throwable t) {
            android.util.Log.e(app.southstar21.extension.instagram.InstagramHooks.TAG, "Copy failed", t);
        }
    }
}
