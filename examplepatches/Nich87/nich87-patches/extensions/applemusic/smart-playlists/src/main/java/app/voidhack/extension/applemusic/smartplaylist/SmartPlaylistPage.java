package app.voidhack.extension.applemusic.smartplaylist;

import app.voidhack.extension.applemusic.shared.LibraryStrings;

import android.app.Activity;
import android.graphics.Color;
import android.os.Build;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import app.voidhack.extension.applemusic.appearance.SettingsPage;
import app.voidhack.extension.applemusic.smartplaylist.SmartPlaylistIcon.Symbol;

abstract class SmartPlaylistPage extends SettingsPage {
    final SmartPlaylistStyle ui;
    private final FrameLayout toolbar;

    SmartPlaylistPage(Activity activity, String title) {
        super(activity);
        ui = new SmartPlaylistStyle(activity);
        root.setBackgroundColor(ui.canvas);
        if (dialog.getWindow() != null) dialog.getWindow().setNavigationBarColor(ui.canvas);
        toolbar = new FrameLayout(activity);
        TextView heading = text(label(title), 17, true, ui.primary);
        heading.setGravity(Gravity.CENTER);
        heading.setSingleLine();
        heading.setEllipsize(TextUtils.TruncateAt.END);
        fit(heading, 13, 17);
        FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(-1, -1);
        params.setMargins(dp(54), 0, dp(54), 0);
        toolbar.addView(heading, params);
        headerButton(Symbol.BACK, LibraryStrings.text(activity, "playback_back"), dialog::dismiss);
        root.addView(toolbar, new LinearLayout.LayoutParams(-1, dp(58)));
    }

    final String label(String key, Object... args) {
        return LibraryStrings.text(activity, "smart_" + key, args);
    }

    final void headerButton(Symbol symbol, String description, Runnable action) {
        FrameLayout target = new FrameLayout(activity);
        ImageView icon = ui.icon(symbol, ui.primary, 20, 36);
        icon.setBackground(ui.button(ui.card, 18, ui.rim));
        target.addView(icon, new FrameLayout.LayoutParams(dp(36), dp(36), Gravity.CENTER));
        target.setContentDescription(description);
        target.setFocusable(true);
        target.setOnClickListener(v -> action.run());
        target.setForeground(ui.button(Color.TRANSPARENT, 26, 0));
        toolbar.addView(target, new FrameLayout.LayoutParams(dp(52), dp(52),
                Gravity.CENTER_VERTICAL | (symbol == Symbol.BACK ? Gravity.START : Gravity.END)));
    }

    final View coverToolbar(String titleKey, Runnable apply) {
        // Replace the page's back navigation with paired modal controls.
        root.removeViewAt(0);
        LinearLayout bar = ui.group(false);
        root.addView(bar, 0, new LinearLayout.LayoutParams(-1, dp(58)));
        bar.addView(control(Symbol.CLEAR, activity.getString(android.R.string.cancel), dialog::dismiss));
        TextView title = text(label(titleKey), 17, true, ui.primary);
        title.setGravity(Gravity.CENTER);
        title.setSingleLine();
        fit(title, 12, 17);
        bar.addView(title, new LinearLayout.LayoutParams(0, -1, 1));
        View done = control(Symbol.CHECK, label("cover_apply"), apply);
        bar.addView(done);
        return done;
    }

    private View control(Symbol symbol, String description, Runnable run) {
        boolean done = symbol == Symbol.CHECK;
        FrameLayout target = new FrameLayout(activity);
        target.setLayoutParams(new LinearLayout.LayoutParams(dp(52), dp(52)));
        ImageView icon = ui.icon(symbol, done ? Color.WHITE : ui.primary, 22, 36);
        icon.setBackground(ui.shape(done ? ui.accent : ui.card, 18, done ? 0 : ui.rim));
        target.addView(icon, new FrameLayout.LayoutParams(dp(36), dp(36), Gravity.CENTER));
        target.setForeground(ui.button(Color.TRANSPARENT, 26, 0));
        target.setContentDescription(description);
        target.setFocusable(true);
        target.setOnClickListener(v -> run.run());
        return target;
    }

    private void fit(TextView view, int min, int max) {
        if (Build.VERSION.SDK_INT >= 26) {
            view.setAutoSizeTextTypeUniformWithConfiguration(dp(min),
                    Math.max(dp(min) + 1, Math.round(dp(max) * activity.getResources().getConfiguration().fontScale)),
                    1, android.util.TypedValue.COMPLEX_UNIT_PX);
        }
    }

    final LinearLayout segments(LinearLayout parent, boolean help) {
        LinearLayout track = ui.group(false);
        track.setBackground(round(ui.dark ? (help ? 0xFF121214 : ui.card) : 0xFFE5E5EA, 12));
        track.setPadding(dp(3), dp(3), dp(3), dp(3));
        parent.addView(track, new LinearLayout.LayoutParams(-1, dp(help ? 40 : 42)));
        return track;
    }

    final TextView segment(LinearLayout track, String title, Symbol symbol, Runnable action) {
        int size = symbol == null ? 13 : 14;
        TextView option = text(label(title), size, true, ui.primary);
        option.setSingleLine();
        option.setGravity(Gravity.CENTER);
        fit(option, 10, size);
        if (symbol != null) {
            option.setCompoundDrawablesRelative(new SmartPlaylistIcon(symbol, ui.primary, dp(16)), null, null, null);
            option.setPadding(dp(10), 0, dp(6), 0);
            option.setCompoundDrawablePadding(dp(3));
        }
        option.setFocusable(true);
        option.setOnClickListener(v -> action.run());
        track.addView(option, new LinearLayout.LayoutParams(0, -1, 1));
        return option;
    }

    final void select(TextView option, boolean active, boolean enabled) {
        option.setSelected(active);
        option.setEnabled(enabled);
        option.setAlpha(enabled ? 1 : .45f);
        option.setElevation(active ? dp(1) : 0);
        option.setBackground(ui.button(active ? (ui.dark ? 0xFF323236 : Color.WHITE) : Color.TRANSPARENT, 9, 0));
    }
}
