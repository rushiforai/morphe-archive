package app.voidhack.extension.applemusic.smartplaylist;

import app.voidhack.extension.applemusic.shared.LibraryStrings;

import android.app.Activity;
import android.app.Dialog;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Build;
import android.view.Gravity;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.function.Consumer;

import app.voidhack.extension.applemusic.smartplaylist.SmartPlaylistIcon.Symbol;
import app.voidhack.extension.applemusic.shared.DialogBack;

final class SmartPlaylistSheet {
    static final class Action {
        final Symbol icon;
        final String key;
        final String subtitle;
        final boolean checked;
        final Runnable run;

        Action(Symbol icon, String key, Runnable run) {
            this(icon, key, null, false, run);
        }

        Action(Symbol icon, String key, String subtitle, boolean checked, Runnable run) {
            this.icon = icon;
            this.key = key;
            this.subtitle = subtitle;
            this.checked = checked;
            this.run = run;
        }

        String hint(Activity activity) {
            if (icon == Symbol.ADD) return LibraryStrings.text(activity, "smart_regular_hint");
            if (icon == Symbol.SMART) return LibraryStrings.text(activity, "smart_create_hint");
            return null;
        }
    }

    private final SmartPlaylistStyle ui;
    private final Dialog dialog;
    private final LinearLayout card;

    private SmartPlaylistSheet(Activity activity) {
        ui = new SmartPlaylistStyle(activity);
        dialog = new Dialog(activity);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setCanceledOnTouchOutside(true);
        ScrollView scroll = new ScrollView(activity);
        if (Build.VERSION.SDK_INT >= 29) scroll.setForceDarkAllowed(false);
        scroll.setVerticalScrollBarEnabled(false);
        card = ui.group(true);
        card.setClickable(true);
        int inset = ui.dp(12);
        scroll.setPadding(inset, 0, inset, inset);
        scroll.setOnClickListener(v -> {
            DialogBack.cancel(dialog);
            dialog.cancel();
        });
        card.setBackground(ui.shape(ui.card, 24, ui.rim));
        card.setClipToOutline(true);
        card.setPadding(ui.dp(1), ui.dp(9), ui.dp(1), ui.dp(10));
        View handle = new View(activity);
        handle.setBackground(ui.shape(ui.dark ? 0xFF48484A : 0xFFC7C7CC, 2, 0));
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(ui.dp(36), ui.dp(4));
        p.gravity = Gravity.CENTER_HORIZONTAL;
        p.bottomMargin = ui.dp(9);
        card.addView(handle, p);
        scroll.addView(card, new FrameLayout.LayoutParams(-1, -2));
        dialog.setContentView(scroll);
        Window w = dialog.getWindow();
        w.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        w.setGravity(Gravity.BOTTOM);
        w.addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);
        w.setDimAmount(.6f);
        w.setWindowAnimations(android.R.style.Animation_Dialog);
    }

    private static boolean ready(Activity a) {
        return a != null && !a.isFinishing() && !a.isDestroyed();
    }

    private Dialog show(Consumer<Dialog> dismissed) {
        new SmartPlaylistDialog(ui.activity, dialog, null, () -> {
            if (dismissed != null) dismissed.accept(dialog);
        });
        dialog.show();
        DialogBack.attachSheet(dialog, card);
        dialog.getWindow().setLayout(-1, -2);
        card.setTranslationY(ui.dp(32));
        card.setAlpha(0);
        card.animate().alpha(1).translationY(0).setDuration(220).start();
        return dialog;
    }

    static void showActions(Activity activity, SmartPlaylist rule, Action... actions) {
        if (!ready(activity)) return;
        SmartPlaylistSheet sheet = new SmartPlaylistSheet(activity);
        if (rule != null) {
            sheet.row(Symbol.LIST, rule.name,
                    rule.ruleDetails((key, args) -> LibraryStrings.text(activity, "smart_" + key, args)), false, null);
        }
        sheet.actions(actions);
    }

    static void showSort(Activity activity, Action[] actions) {
        if (!ready(activity)) return;
        SmartPlaylistSheet sheet = new SmartPlaylistSheet(activity);
        sheet.row(Symbol.SORT, LibraryStrings.text(activity, "smart_sort_title"), null, false, null);
        sheet.actions(actions);
    }

    private void actions(Action[] actions) {
        Activity activity = ui.activity;
        for (Action action : actions) {
            row(action.icon, LibraryStrings.text(activity, action.key),
                    action.subtitle != null ? action.subtitle : action.hint(activity),
                    action.checked, action.run);
        }
        show(null);
    }

    private void row(Symbol symbol, String title, String detail, boolean checked, Runnable action) {
        boolean header = action == null;
        boolean delete = symbol == Symbol.DELETE;
        if (card.getChildCount() > 1) ui.divide(card, delete || card.getChildCount() == 2 ? 20 : 56);
        LinearLayout row = ui.group(false);
        row.setMinimumHeight(ui.dp(54));
        row.setPadding(ui.dp(20), ui.dp(10), ui.dp(20), ui.dp(10));
        int color = delete ? ui.coral : ui.primary;
        ImageView icon = ui.icon(symbol, header ? ui.link : color, 20, header ? 36 : 20);
        if (header) icon.setBackground(ui.shape(SmartPlaylistStyle.tint(ui.accent, 36), 10, 0));
        if (header && symbol == Symbol.LIST) {
            ui.placeholder(icon, ui.dp(36));
            icon.setClipToOutline(true);
        }
        row.addView(icon);
        LinearLayout copy = ui.group(true);
        copy.setPaddingRelative(ui.dp(15), 0, 0, 0);
        copy.addView(ui.label(title, header ? 17 : 16, color, header));
        if (detail != null) {
            TextView subtitle = ui.label(detail, header ? 13 : 12, ui.secondary, false);
            subtitle.setPadding(0, ui.dp(3), 0, 0);
            copy.addView(subtitle);
        }
        row.addView(copy, new LinearLayout.LayoutParams(0, -2, 1));
        if (checked) {
            row.setSelected(true);
            row.addView(ui.icon(Symbol.CHECK, ui.link, 18, 24));
        }
        if (!header) activate(row, action);
        card.addView(row);
    }

    private void activate(View view, Runnable action) {
        view.setForeground(ui.button(Color.TRANSPARENT, 12, 0));
        view.setFocusable(true);
        view.setOnClickListener(v -> {
            if (!dialog.isShowing()) return;
            DialogBack.cancel(dialog);
            dialog.dismiss();
            if (ready(ui.activity)) action.run();
        });
    }

    static void showNotice(Activity activity, String title, String message) {
        if (!ready(activity)) return;
        SmartPlaylistSheet sheet = new SmartPlaylistSheet(activity);
        sheet.row(Symbol.PIN, LibraryStrings.text(activity, title), LibraryStrings.text(activity, message), false, null);
        SmartPlaylistStyle ui = sheet.ui;
        LinearLayout body = ui.group(true);
        body.setPadding(ui.dp(18), ui.dp(8), ui.dp(18), ui.dp(8));
        sheet.button(body, activity.getString(android.R.string.ok), ui.divider, ui.link, () -> {});
        sheet.card.addView(body);
        sheet.show(null);
    }

    static Dialog showConfirm(Activity activity, String title, String message, boolean delete,
                              Runnable confirm, Runnable cancel, Consumer<Dialog> dismissed) {
        if (!ready(activity)) return null;
        SmartPlaylistSheet sheet = new SmartPlaylistSheet(activity);
        SmartPlaylistStyle ui = sheet.ui;
        LinearLayout body = ui.group(true);
        body.setPadding(ui.dp(18), ui.dp(6), ui.dp(18), ui.dp(9));
        body.addView(ui.label(title, 18, ui.primary, true));
        TextView detail = ui.label(message, 14, ui.secondary, false);
        detail.setLineSpacing(0, 1.35f);
        detail.setPadding(0, ui.dp(8), 0, ui.dp(20));
        body.addView(detail);
        int fill = delete ? (ui.dark ? 0xFFC62828 : 0xFFD70015) : ui.accent;
        sheet.button(body, LibraryStrings.text(activity, delete ? "smart_delete" : "smart_edit"),
                fill, Color.luminance(fill) > .179 ? Color.BLACK : Color.WHITE, confirm);
        body.addView(new View(activity), new LinearLayout.LayoutParams(-1, ui.dp(10)));
        sheet.button(body, delete ? activity.getString(android.R.string.cancel)
                : LibraryStrings.text(activity, "smart_close"), ui.divider, ui.primary, cancel);
        sheet.card.addView(body);
        sheet.dialog.setOnCancelListener(d -> {
            if (ready(activity)) cancel.run();
        });
        return sheet.show(dismissed);
    }

    private void button(LinearLayout body, String title, int fill, int ink, Runnable action) {
        TextView button = ui.label(title, 16, ink, true);
        button.setGravity(Gravity.CENTER);
        button.setMinimumHeight(ui.dp(48));
        button.setBackground(ui.shape(fill, 24, 0));
        activate(button, action);
        body.addView(button, new LinearLayout.LayoutParams(-1, -2));
    }
}
