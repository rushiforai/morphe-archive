package app.morphe.extension.tiktok.plus.social;

import android.app.Activity;
import app.morphe.extension.tiktok.plus.ToolDialog;
import app.morphe.extension.tiktok.settings.preference.SettingsUi;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.text.InputFilter;
import android.view.View;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import app.morphe.extension.tiktok.plus.BlueTools;

/** Preferences are bound to the active account at the time the editor opens. */
final class SocialOptions {
    private static final String[] NAMES = {"Blue", "Teal", "Purple", "Rose", "Orange", "Slate"};
    private static final int[] COLORS = {
        0xff1156a5, 0xff006457, 0xff6627a7, 0xffa11b49, 0xff943d00, 0xff37465d
    };
    final int color;
    final String alias;
    final boolean warn, share, comment, post;
    private final int index;
    private final String prefix;
    private final SharedPreferences prefs;

    SocialOptions(Context context, String account) {
        prefix = ShareLedger.key(account) + ".";
        prefs = context.getSharedPreferences("blueit_account_guard_v1", Context.MODE_PRIVATE);
        int fallback = (prefix.hashCode() & Integer.MAX_VALUE) % COLORS.length;
        int choice = prefs.getInt(prefix + "color", fallback);
        index = choice >= 0 && choice < COLORS.length ? choice : fallback;
        color = COLORS[index];
        String handle = BlueTools.handle();
        String fallbackAlias = (handle == null || handle.isEmpty())
                ? "Account · " + account.substring(Math.max(0, account.length() - 4))
                : "@" + handle;
        alias = prefs.getString(prefix + "alias", fallbackAlias);
        warn = prefs.getBoolean(prefix + "warn", true);
        share = prefs.getBoolean(prefix + "share", true);
        comment = prefs.getBoolean(prefix + "comment", true);
        post = prefs.getBoolean(prefix + "post", true);
    }

    private static CheckBox check(LinearLayout layout, String label, boolean current) {
        CheckBox control = new CheckBox(layout.getContext());
        control.setText(label);
        control.setChecked(current);
        layout.addView(control);
        return control;
    }

    static void show(Activity activity) {
        String account = BlueTools.account();
        if (!ShareLedger.valid(account)) {
            Toast.makeText(activity, "Open a signed-in TikTok profile first.", Toast.LENGTH_LONG).show();
            return;
        }
        SocialOptions saved = new SocialOptions(activity, account);
        ScrollView scroll = new ScrollView(activity);
        LinearLayout form = new LinearLayout(activity);
        int pad = Math.round(20 * activity.getResources().getDisplayMetrics().density);
        form.setOrientation(LinearLayout.VERTICAL);
        form.setPadding(pad, pad / 2, pad, pad / 2);
        scroll.addView(form);
        TextView info = new TextView(activity);
        info.setText("These options apply to this account on this device. Enable the corresponding patch first.");
        form.addView(info);
        EditText alias = new EditText(activity);
        alias.setHint("Account label");
        alias.setFilters(new InputFilter[] { new InputFilter.LengthFilter(20) });
        alias.setSingleLine(true);
        alias.setText(saved.alias);
        alias.setSelectAllOnFocus(true);
        form.addView(alias);
        RadioGroup colors = new RadioGroup(activity);
        for (int i = 0; i < COLORS.length; i++) {
            RadioButton radio = new RadioButton(activity);
            radio.setId(View.generateViewId());
            radio.setText(NAMES[i]);
            radio.setTextColor(Color.WHITE);
            radio.setBackgroundColor(COLORS[i]);
            colors.addView(radio);
            if (i == saved.index) radio.setChecked(true);
        }
        form.addView(colors);
        CheckBox share = check(form, "Confirm TikTok shares", saved.share);
        CheckBox comment = check(form, "Confirm comments", saved.comment);
        CheckBox post = check(form, "Confirm posts", saved.post);
        CheckBox warn = check(form, "Confirm repeated shares", saved.warn);
        TextView detail = new TextView(activity);
        detail.setText("Tap a confirmation badge to unlock the original action for five seconds. "
                + "Only a tap on TikTok’s own button can send or publish. "
                + "Share history stores a local digest and time for up to 30 days.");
        form.addView(detail);
        new ToolDialog(activity).setTitle(saved.alias)
                .setView(scroll).setNegativeButton(android.R.string.cancel, null)
                .setPositiveButton(android.R.string.ok, (dialog, which) -> {
                    if (!account.equals(BlueTools.account())) {
                        Toast.makeText(activity, "Account changed. Reopen these options.", Toast.LENGTH_LONG).show();
                        return;
                    }
                    String label = alias.getText().toString().trim();
                    saved.prefs.edit()
                            .putString(saved.prefix + "alias", label.isEmpty() ? null : label)
                            .putInt(saved.prefix + "color", colors.indexOfChild(colors.findViewById(colors.getCheckedRadioButtonId())))
                            .putBoolean(saved.prefix + "share", share.isChecked())
                            .putBoolean(saved.prefix + "comment", comment.isChecked())
                            .putBoolean(saved.prefix + "post", post.isChecked())
                            .putBoolean(saved.prefix + "warn", warn.isChecked()).apply();
                    SocialTools.optionsChanged();
                }).show();
        SettingsUi.styleEditText(alias);
        for (int i = 0; i < colors.getChildCount(); i++) {
            RadioButton radio = (RadioButton) colors.getChildAt(i);
            radio.setTextColor(Color.WHITE);
            radio.setButtonTintList(android.content.res.ColorStateList.valueOf(Color.WHITE));
        }
    }
}
