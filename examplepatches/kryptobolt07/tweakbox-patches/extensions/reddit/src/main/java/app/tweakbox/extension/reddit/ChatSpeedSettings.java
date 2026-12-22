package app.tweakbox.extension.reddit;

import android.app.AlertDialog;
import android.content.Context;
import android.widget.LinearLayout;

/** Independent of Chat Search and its resources. */
final class ChatSpeedSettings {
    static final String MARKER = "tweakbox_reddit_settings_speed_section";
    private static final int[] SECONDS = {0, 10, 15, 20, 25, 30};
    private static final String FILE = "tweakbox_chat_speed";
    private static final String TIMEOUT = "seconds";
    private static volatile int saved = -1;

    private ChatSpeedSettings() {}

    static int seconds() {
        if (saved >= 0) return saved;
        Context context = AppContext.get();
        if (context == null) return 0;
        return saved = context.getSharedPreferences(FILE, Context.MODE_PRIVATE).getInt(TIMEOUT, 10);
    }

    static void fill(SettingsPage page, LinearLayout list) {
        Context context = page.activity;
        page.section(list, SettingsPage.string(context, "speed_section"));
        for (String key : new String[]{ChatSpeed.JOIN, ChatSpeed.CREATE, ChatSpeed.PAGE, ChatSpeed.PINS})
            list.addView(page.toggle(key, key));
        String title = context.getString(SettingsPage.string(context, "speed_timeout"));
        String[] labels = new String[SECONDS.length];
        labels[0] = context.getString(SettingsPage.string(context, "speed_default"));
        for (int i = 1; i < labels.length; i++)
            labels[i] = context.getString(SettingsPage.string(context, "speed_seconds"), SECONDS[i]);
        LinearLayout row = new LinearLayout(context);
        int pad = ChatSearchUi.dp(context, 16);
        row.setPaddingRelative(pad, pad, pad, pad);
        row.setBackgroundResource(ChatSearchUi.attribute(context, android.R.attr.selectableItemBackground));
        row.setFocusable(true);
        Runnable update = () -> {
            row.removeAllViews();
            row.addView(SettingsToggle.label(context, title, labels[selected()]));
        };
        update.run();
        AlertDialog dialog = new AlertDialog.Builder(context).setTitle(title)
                .setSingleChoiceItems(labels, selected(), (choice, index) -> {
                    saved = SECONDS[index];
                    context.getSharedPreferences(FILE, Context.MODE_PRIVATE).edit().putInt(TIMEOUT, saved).apply();
                    choice.dismiss();
                    update.run();
                }).setNegativeButton(android.R.string.cancel, null).create();
        page.onFinish(dialog::dismiss);
        if (Diagnostics.RECORDING) Diagnostics.watch(row, "speed.timeout");
        row.setOnClickListener(v -> {
            SoftKeyboard.hide(page.activity);
            dialog.show();
            if (Diagnostics.RECORDING) Diagnostics.dialog(dialog);
        });
        list.addView(row, new LinearLayout.LayoutParams(-1, -2));
    }

    private static int selected() {
        for (int i = 0; i < SECONDS.length; i++) if (SECONDS[i] == seconds()) return i;
        return 0;
    }
}
