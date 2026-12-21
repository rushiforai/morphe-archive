package app.southstar21.extension.youtubemusic.settings;

import android.app.Activity;
import android.graphics.Typeface;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import app.southstar21.extension.shared.settings.BottomSheet;
import app.southstar21.extension.shared.settings.Fluid;

/** The menu's sheets: help, a row's own menu, and confirming a reset. */
@SuppressWarnings("deprecation")
final class MenuSheets {
    private final SettingsMenu menu;
    private final Activity activity;
    private final boolean dark;

    MenuSheets(SettingsMenu menu) {
        this.menu = menu;
        this.activity = menu.activity;
        this.dark = menu.dark;
    }

    private int dp(float value) {
        return menu.dp(value);
    }

    private Fluid.Palette pal() {
        return menu.pal();
    }

    /**
     * Slides up a sheet explaining {@code setting}: its name and what it does. Every sheet is a
     * {@link BottomSheet}, in a window of its own.
     */
    void showHelp(Setting setting) {
        showHelp(setting.title, setting.help, setting);
    }

    void showHelp(String title, String help) {
        showHelp(title, help, null);
    }

    /** With {@code setting}: a moving demo of it first, going back and forth between its values. */
    private void showHelp(String title, String help, Setting setting) {
        Fluid.Palette p = pal();
        LinearLayout sheet = sheetCard();
        sheet.addView(sheetTitle(title));
        PatchSettings patch = setting == null ? null : Arts.patchOf(setting);
        View demo = patch == null ? null : Arts.of(activity, patch, setting);
        if (demo != null) {
            LinearLayout.LayoutParams demoLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(Art.DEMO_DP));
            demoLp.setMargins(dp(12), dp(4), dp(12), dp(6));
            sheet.addView(demo, demoLp);
        }
        TextView body = Fluid.text(activity, help, 15, p.text, Typeface.DEFAULT);
        body.setLineSpacing(0, 1.3f);
        body.setGravity(Gravity.CENTER_HORIZONTAL);
        body.setPadding(dp(28), dp(10), dp(28), 0);
        sheet.addView(body);
        Runnable[] close = new Runnable[1];
        TextView done = sheetButton("Got it", true, () -> close[0].run());
        LinearLayout.LayoutParams doneLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(52));
        doneLp.setMargins(dp(16), dp(20), dp(16), 0);
        sheet.addView(done, doneLp);
        close[0] = presentSheet(sheet);
    }

    /** Shows {@code content} as the menu's bottom sheet; returns what closes it with its slide down. */
    Runnable presentSheet(View content) {
        return BottomSheet.present(activity, content, 0.45f, dark, false, null);
    }

    /** Asks before something that can't be undone, in the menu's sheet. */
    void confirm(String title, String message, String action, Runnable onConfirm) {
        confirm(title, message, action, false, onConfirm);
    }

    /** {@code danger}: the button is red, like the row that asked. */
    void confirm(String title, String message, String action, boolean danger, Runnable onConfirm) {
        LinearLayout sheet = sheetCard();
        sheet.addView(sheetTitle(title));
        sheet.addView(sheetText(message));
        Runnable[] close = new Runnable[1];
        TextView confirmButton = sheetButton(action, true, () -> {
            close[0].run();
            onConfirm.run();
        });
        if (danger) confirmButton.setBackground(Fluid.pill(pal().danger));
        sheet.addView(sheetButtons(sheetButton("Cancel", false, () -> close[0].run()), confirmButton));
        close[0] = presentSheet(sheet);
    }

    /** A row's menu, in the sheet: put this one setting back to its default, or see what it does. */
    void showSettingMenu(Setting setting) {
        boolean changed = setting.isChanged();
        String now = setting.valueText();
        Object def = setting.defaultValue();
        Object was = setting.value();
        // The default in words: shown by putting it in place for a moment would change it, so
        // the kinds that can say it say it.
        String target = setting instanceof BooleanSetting ? (((BooleanSetting) setting).getDefault() ? "On" : "Off")
                : setting instanceof ChoiceSetting ? ((ChoiceSetting) setting).labels[((ChoiceSetting) setting).getDefault()]
                : setting instanceof IntSetting ? ((IntSetting) setting).format(((IntSetting) setting).getDefault()) : null;
        LinearLayout sheet = sheetCard();
        sheet.addView(sheetTitle(setting.title));
        sheet.addView(sheetText(changed
                ? (now != null ? "Set to " + now + ". " : "Changed. ") + (target != null ? "Its default is " + target + "." : "")
                : (now != null ? "At its default, " + now + "." : "At its default.")));
        Runnable[] close = new Runnable[1];
        TextView reset = sheetButton(changed && target != null ? "Reset to " + target : "Reset", true, () -> {
            setting.put(def, activity);
            menu.restart.trackChange(setting, was, setting.value());
            close[0].run();
            menu.replaceTop();
        });
        if (!changed) {
            reset.setEnabled(false);
            reset.setAlpha(0.4f);
        }
        TextView other = !TextUtils.isEmpty(setting.help)
                ? sheetButton("What it does", false, () -> {
                    close[0].run();
                    // Once this sheet is down, not over it while it slides away.
                    menu.root.postDelayed(() -> {
                        if (!menu.closing && menu.dialog != null && menu.dialog.isShowing()) showHelp(setting);
                    }, 280);
                })
                : sheetButton("Cancel", false, () -> close[0].run());
        sheet.addView(sheetButtons(other, reset));
        close[0] = presentSheet(sheet);
    }

    // Sheets, from the kit's parts (BottomSheet): a grabber, a centered title and a line under it,
    // what the sheet is for, then two pills.

    /** A sheet's card, with its grabber, to fill and hand to {@link #presentSheet}. */
    LinearLayout sheetCard() {
        return BottomSheet.card(activity, pal());
    }

    TextView sheetTitle(String s) {
        return BottomSheet.title(activity, pal(), s);
    }

    TextView sheetText(String s) {
        return BottomSheet.note(activity, pal(), s);
    }

    TextView sheetButton(String label, boolean primary, Runnable action) {
        return primary ? Fluid.button(activity, pal(), label, true, action) : BottomSheet.plain(activity, pal(), label, action);
    }

    /** Two buttons side by side at the bottom of a sheet. */
    View sheetButtons(View left, View right) {
        return BottomSheet.buttons(activity, left, right);
    }
}
