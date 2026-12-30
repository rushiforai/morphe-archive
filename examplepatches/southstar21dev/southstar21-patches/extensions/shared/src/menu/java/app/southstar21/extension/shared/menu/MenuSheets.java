package app.southstar21.extension.shared.menu;

import android.app.Activity;
import android.graphics.Typeface;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import app.southstar21.extension.shared.bar.ChoiceSetting;
import app.southstar21.extension.shared.bar.ColorWheelView;
import app.southstar21.extension.shared.bar.IntSetting;
import app.southstar21.extension.shared.bar.Setting;
import app.southstar21.extension.shared.settings.BottomSheet;
import app.southstar21.extension.shared.settings.Fluid;
import app.southstar21.extension.shared.settings.Tr;

/** The menu's sheets: help, a row's own menu, and confirming a reset. */
@SuppressWarnings("deprecation")
final class MenuSheets {
    private final PatchesMenu menu;
    private final Activity activity;
    private final boolean dark;

    MenuSheets(PatchesMenu menu) {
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

    /** Slides up a sheet explaining {@code setting}: its name and what it does. */
    void showHelp(Setting setting) {
        Fluid.Palette p = pal();
        LinearLayout sheet = sheetCard();
        sheet.addView(sheetTitle(setting.title));
        TextView body = Fluid.text(activity, setting.help, 15, p.text, Typeface.DEFAULT);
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

    /** A language choice in words: "System language (Türkçe)", "Same as the app (English)" or "Deutsch". */
    String languageLabel(String choice) {
        if (Tr.SYSTEM.equals(choice) || Tr.APP.equals(choice)) {
            String shown = Tr.fullName(languageCode(choice));
            return Tr.SYSTEM.equals(choice) ? Tr.f("System language (%s)", shown)
                    : Tr.f("Same as %1$s (%2$s)", menu.app.name(), shown);
        }
        return Tr.fullName(choice);
    }

    /** The language {@code choice} shows the menu in: a translation's code, or "en". */
    private String languageCode(String choice) {
        if (!Tr.SYSTEM.equals(choice) && !Tr.APP.equals(choice)) return choice;
        String code = Tr.codeFor(Tr.wanted(activity, choice));
        return code != null ? code : "en";
    }

    /** {@link #languageLabel} with the flag of the language it shows, for the Language row. */
    String languageLabelWithFlag(String choice) {
        String flag = Tr.flag(languageCode(choice));
        return flag.isEmpty() ? languageLabel(choice) : flag + "  " + languageLabel(choice);
    }

    /** The translator's guide: how to fix a language or add one with a pull request. */
    private static final String TRANSLATE_URL = "https://github.com/southstar21dev/southstar21-patches/blob/dev/i18n/README.md";

    /**
     * The menu's language: the phone's, the app's, English or a translation. Only the menu changes;
     * {@code changed} runs after a new pick, to show the page again in it.
     */
    void showLanguages(Runnable changed) {
        LinearLayout sheet = sheetCard();
        sheet.addView(sheetTitle("Language"));
        sheet.addView(sheetText(Tr.f("Only for this menu. %s keeps its own language.", menu.app.name())));
        sheet.addView(BottomSheet.linkCard(activity, pal(),
                "Some languages are AI-generated and may read oddly. To improve yours or add a new one, open a pull request on GitHub.",
                "Help translate on GitHub", TRANSLATE_URL));
        java.util.List<String> choices = new java.util.ArrayList<>();
        choices.add(Tr.SYSTEM);
        choices.add(Tr.APP);
        // In alphabetical order of their English names.
        choices.addAll(Tr.pickerOrder());
        String now = MenuLanguage.choice(menu.app, activity);
        Fluid.Palette p = pal();
        LinearLayout list = new LinearLayout(activity);
        list.setOrientation(LinearLayout.VERTICAL);
        list.setBackground(Fluid.card(activity, p, Fluid.CARD_RADIUS));
        list.setClipToOutline(true);
        Runnable[] close = new Runnable[1];
        for (int i = 0; i < choices.size(); i++) {
            String choice = choices.get(i);
            boolean on = choice.equals(now);
            LinearLayout row = new LinearLayout(activity);
            row.setGravity(android.view.Gravity.CENTER_VERTICAL);
            row.setMinimumHeight(dp(52));
            row.setPaddingRelative(dp(18), dp(8), dp(16), dp(8));
            // The flag of the language the choice shows: for the phone's and the app's, the one they come to.
            TextView flag = Fluid.text(activity, Tr.flag(languageCode(choice)), 22, p.text, Fluid.REGULAR);
            flag.setIncludeFontPadding(false);
            LinearLayout.LayoutParams flagLp = new LinearLayout.LayoutParams(dp(30), ViewGroup.LayoutParams.WRAP_CONTENT);
            flagLp.setMarginEnd(dp(12));
            row.addView(flag, flagLp);
            LinearLayout words = new LinearLayout(activity);
            words.setOrientation(LinearLayout.VERTICAL);
            boolean language = !Tr.SYSTEM.equals(choice) && !Tr.APP.equals(choice);
            // A language: its English name, its own name under it. System and the app's: one line.
            String title = language ? Tr.englishName(choice) : languageLabel(choice);
            String under = language && !Tr.name(choice).equals(Tr.englishName(choice)) ? Tr.name(choice) : null;
            words.addView(Fluid.text(activity, title, 17, p.text, Fluid.REGULAR));
            if (under != null) {
                TextView sub = Fluid.text(activity, under, 14, p.sub, android.graphics.Typeface.DEFAULT);
                sub.setPadding(0, dp(2), 0, 0);
                // Under the English name whichever way its own letters run.
                sub.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_START);
                words.addView(sub);
            }
            row.addView(words, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            android.widget.ImageView tick = new android.widget.ImageView(activity);
            tick.setImageDrawable(MenuIcons.line("tick", p.accent, menu.density, 22, 2.2f));
            tick.setVisibility(on ? View.VISIBLE : View.INVISIBLE);
            row.addView(tick, new LinearLayout.LayoutParams(dp(22), dp(22)));
            row.setContentDescription(languageLabel(choice) + (on ? Tr.t(", chosen") : ""));
            row.setBackground(Fluid.pressWash(activity, p, false));
            row.setOnClickListener(v -> {
                close[0].run();
                if (choice.equals(MenuLanguage.choice(menu.app, activity))) return;
                MenuLanguage.pick(menu.app, activity, choice);
                changed.run();
            });
            if (i > 0) {
                View div = new View(activity);
                div.setBackgroundColor(p.div);
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 1);
                lp.setMarginStart(dp(18));
                list.addView(div, lp);
            }
            list.addView(row);
        }
        LinearLayout.LayoutParams listLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        listLp.setMargins(dp(16), dp(16), dp(16), 0);
        sheet.addView(list, listLp);
        TextView cancel = sheetButton("Cancel", false, () -> close[0].run());
        LinearLayout.LayoutParams cancelLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(52));
        cancelLp.setMargins(dp(16), dp(16), dp(16), 0);
        sheet.addView(cancel, cancelLp);
        close[0] = presentSheet(sheet);
    }

    /** Shows {@code content} as the menu's bottom sheet; returns what closes it with its slide down. */
    Runnable presentSheet(View content) {
        return BottomSheet.present(activity, content, dark ? 0.45f : 0.3f, dark, false, null);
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
        String now = Values.text(setting), target = Values.defaultText(setting);
        LinearLayout sheet = sheetCard();
        sheet.addView(sheetTitle(setting.title));
        sheet.addView(sheetText(changed ? Tr.f("Set to %s.", now) + " " + Tr.f("Its default is %s.", target)
                : Tr.f("At its default, %s.", now)));
        Runnable[] close = new Runnable[1];
        TextView reset = sheetButton(changed ? Tr.f("Reset to %s", target) : "Reset", true, () -> {
            menu.undo.tracked(java.util.Collections.singletonList(setting), setting::reset);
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

    /** The color a choice's Custom option has, on the wheel. {@code picked} runs with each color tried. */
    void showColorWheel(ChoiceSetting setting, Runnable picked) {
        LinearLayout sheet = sheetCard();
        sheet.addView(sheetTitle("Custom color"));
        int before = setting.getCustomColor();
        ColorWheelView wheel = new ColorWheelView(activity);
        ColorWheelView.BrightnessBar brightness = new ColorWheelView.BrightnessBar(activity);
        wheel.attach(brightness);
        wheel.setColor(before);
        wheel.setListener((color, fromUser) -> {
            if (!fromUser) return;
            setting.setCustomColor(color);
            picked.run();
        });
        LinearLayout.LayoutParams wheelLp = new LinearLayout.LayoutParams(dp(220), dp(220));
        wheelLp.gravity = Gravity.CENTER_HORIZONTAL;
        wheelLp.topMargin = dp(16);
        sheet.addView(wheel, wheelLp);
        LinearLayout.LayoutParams barLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(44));
        barLp.setMargins(dp(24), dp(14), dp(24), 0);
        sheet.addView(brightness, barLp);
        Runnable[] close = new Runnable[1];
        sheet.addView(sheetButtons(sheetButton("Cancel", false, () -> {
            setting.setCustomColor(before);
            picked.run();
            close[0].run();
        }), sheetButton("Done", true, () -> close[0].run())));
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
