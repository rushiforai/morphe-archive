package app.southstar21.extension.instagram.menu;

import static app.southstar21.extension.instagram.menu.MenuRows.choiceLabel;
import static app.southstar21.extension.instagram.menu.SettingsMenu.format;
import static app.southstar21.extension.instagram.menu.SettingsMenu.currentValue;
import android.graphics.Typeface;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import app.southstar21.extension.shared.settings.BottomSheet;
import app.southstar21.extension.shared.settings.Fluid;
import app.southstar21.extension.shared.settings.Tr;
import app.southstar21.extension.instagram.InstagramHooks;
import app.southstar21.extension.instagram.menu.MenuSheets;
import app.southstar21.extension.instagram.menu.SettingsMenu;
import app.southstar21.extension.instagram.settings.BooleanSetting;
import app.southstar21.extension.instagram.settings.ChoiceSetting;
import app.southstar21.extension.instagram.settings.IntSetting;
import app.southstar21.extension.instagram.settings.PatchSettings;
import app.southstar21.extension.instagram.settings.Setting;
import app.southstar21.extension.instagram.settings.MenuLanguage;
import app.southstar21.extension.instagram.settings.StringSetting;
import app.southstar21.extension.instagram.settings.TimeSetting;
import app.southstar21.extension.instagram.preview.Demo;

/** The menu's sheets: help, confirm, a setting's long-press menu, and the parts they are built from. */
final class MenuSheets {
    private final SettingsMenu settingsMenu;

    MenuSheets(SettingsMenu settingsMenu) {
        this.settingsMenu = settingsMenu;
    }

    /** A setting's name in its sheets: a patch's own switch goes by the patch's name. */
    private static String nameOf(PatchSettings patch, Setting setting) {
        return patch != null && setting == patch.enabled ? patch.title : setting.title;
    }

    /**
     * Slides up a sheet explaining {@code setting}: its name, a short looping demo of what it
     * changes (the patch's real one, when it has demos) and the explanation.
     */
    void showHelp(PatchSettings patch, Setting setting) {
        Fluid.Palette p = settingsMenu.pal();
        LinearLayout sheet = sheetCard();
        sheet.addView(sheetTitle(nameOf(patch, setting)));

        View demo = null;
        // A patch with a scene shows it for its own switch too: the whole patch, off and on.
        boolean scenes = patch != null && patch.scene != null;
        if (patch != null && patch.demo != null && (setting != patch.enabled || scenes)) {
            try {
                demo = patch.demo.create(settingsMenu.activity, setting);
            } catch (Throwable t) {
                android.util.Log.e(app.southstar21.extension.instagram.InstagramHooks.TAG, "Demo failed", t);
            }
        }
        if (demo != null) {
            boolean drawn = demo instanceof Demo;
            LinearLayout.LayoutParams demoLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, dp(drawn ? 220 : 210));
            demoLp.setMargins(dp(16), dp(16), dp(16), 0);
            sheet.addView(drawn ? rounded(demo) : demo, demoLp);
            String hintText = "Plays on its own. Touch it to try it yourself.";
            if (drawn && setting instanceof BooleanSetting) {
                // Off and On, as the switch would be: the picture follows, and a tap on it flips them.
                Demo scene = (Demo) demo;
                BooleanSetting toggle = (BooleanSetting) setting;
                Fluid.Segmented pick = new Fluid.Segmented(settingsMenu.activity, p, new String[]{"Off", "On"}, 1, 36, 14);
                pick.setListener(i -> scene.force(toggle, i == 1));
                scene.setOnToggled(on -> pick.setChosen(on ? 1 : 0, true));
                LinearLayout.LayoutParams pickLp = new LinearLayout.LayoutParams(dp(190), dp(36));
                pickLp.gravity = Gravity.CENTER_HORIZONTAL;
                pickLp.topMargin = dp(14);
                sheet.addView(pick, pickLp);
                hintText = "Pick Off or On, or tap the picture, to compare.";
            } else if (drawn) {
                hintText = setting instanceof IntSetting ? "Plays from the lowest value to the highest."
                        : "Plays on its own.";
            }
            TextView hint = Fluid.text(settingsMenu.activity, hintText, 12, p.sub,
                    Typeface.DEFAULT);
            hint.setGravity(Gravity.CENTER);
            hint.setPadding(dp(24), dp(8), dp(24), 0);
            sheet.addView(hint);
        }

        TextView body = Fluid.text(settingsMenu.activity, setting.help, 15, p.text, Typeface.DEFAULT);
        body.setLineSpacing(0, 1.3f);
        body.setGravity(Gravity.CENTER_HORIZONTAL);
        body.setPadding(dp(28), dp(demo != null ? 14 : 10), dp(28), 0);
        sheet.addView(body);

        if (setting.places != null && setting.places.length > 0) {
            LinearLayout.LayoutParams placesLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);
            placesLp.setMargins(dp(20), dp(16), dp(20), 0);
            sheet.addView(new PlaceChips(settingsMenu.activity, p, setting.places), placesLp);
        }

        Runnable[] close = new Runnable[1];
        TextView done = sheetButton("Got it", true, () -> close[0].run());
        LinearLayout.LayoutParams doneLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(52));
        doneLp.setMargins(dp(16), dp(20), dp(16), 0);
        sheet.addView(done, doneLp);
        close[0] = presentSheet(sheet, settingsMenu.dark ? 0.45f : 0.3f);
    }

    /** A drawn demo in a frame with the menu's round corners. */
    private View rounded(View demo) {
        android.widget.FrameLayout frame = new android.widget.FrameLayout(settingsMenu.activity);
        float radius = dp(20);
        frame.setOutlineProvider(new android.view.ViewOutlineProvider() {
            @Override
            public void getOutline(View view, android.graphics.Outline outline) {
                outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(), radius);
            }
        });
        frame.setClipToOutline(true);
        frame.addView(demo, new android.widget.FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT));
        return frame;
    }

    /** Shows {@code content} as the menu's bottom sheet; returns what closes it with its slide down. */
    Runnable presentSheet(View content, float dimAmount) {
        return BottomSheet.present(settingsMenu.activity, content, dimAmount, settingsMenu.dark, false, null);
    }

    // endregion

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
        if (danger) confirmButton.setBackground(Fluid.pill(settingsMenu.pal().danger));
        sheet.addView(sheetButtons(sheetButton("Cancel", false, () -> close[0].run()), confirmButton));
        close[0] = presentSheet(sheet, settingsMenu.dark ? 0.45f : 0.3f);
    }

    /** What a setting goes back to, in words, e.g. "83%" or "On". */
    private static String defaultText(Setting setting) {
        if (setting instanceof BooleanSetting) return Tr.t(((BooleanSetting) setting).getDefault() ? "On" : "Off");
        if (setting instanceof IntSetting) {
            IntSetting s = (IntSetting) setting;
            return format(s, s.getDefault());
        }
        if (setting instanceof ChoiceSetting) {
            ChoiceSetting s = (ChoiceSetting) setting;
            return Tr.t(s.labels[s.getDefault()]);
        }
        return null;
    }

    /** A setting's value now, in words, e.g. "60 min", "23:00" or "Off". */
    private static String nowText(Setting setting) {
        if (setting instanceof BooleanSetting) return Tr.t(((BooleanSetting) setting).get() ? "On" : "Off");
        if (setting instanceof IntSetting) return format((IntSetting) setting, ((IntSetting) setting).get());
        if (setting instanceof ChoiceSetting) return Tr.t(choiceLabel((ChoiceSetting) setting, ((ChoiceSetting) setting).get()));
        if (setting instanceof TimeSetting) return TimeSetting.format(((TimeSetting) setting).get());
        if (setting instanceof StringSetting) {
            String value = ((StringSetting) setting).get();
            return TextUtils.isEmpty(value) ? null : "\u201C" + value + "\u201D";
        }
        return null;
    }

    /** A row's menu, in the sheet: put this one setting back to its default, or see what it does. */
    void showSettingMenu(View row, Setting setting) {
        boolean changed = setting.isChanged();
        String target = defaultText(setting);
        String now = nowText(setting);
        LinearLayout sheet = sheetCard();
        PatchSettings patch = settingsMenu.helpPatch;
        sheet.addView(sheetTitle(nameOf(patch, setting)));
        // "On" and "Off" read as words in the middle of a sentence.
        String nowWord = now != null && setting instanceof BooleanSetting ? now.toLowerCase(Tr.locale()) : now;
        String targetWord = target != null && setting instanceof BooleanSetting ? target.toLowerCase(Tr.locale()) : target;
        sheet.addView(sheetText(changed
                ? (nowWord != null ? Tr.f("Set to %s.", nowWord) : Tr.t("Changed."))
                + (targetWord != null ? " " + Tr.f("Its default is %s.", targetWord) : "")
                : (nowWord != null ? Tr.f("At its default, %s.", nowWord) : Tr.t("At its default."))));
        Runnable[] close = new Runnable[1];
        TextView reset = sheetButton(changed ? (target != null ? Tr.f("Reset to %s", target) : "Reset") : "Reset", true, () -> {
            settingsMenu.undoStack.commitFocusedEdit();
            Object before = currentValue(setting);
            setting.reset();
            settingsMenu.trackChange(setting, before, currentValue(setting));
            close[0].run();
            settingsMenu.replaceTop();
        });
        if (!changed) {
            reset.setEnabled(false);
            reset.setAlpha(0.4f);
        }
        TextView other = !TextUtils.isEmpty(setting.help)
                ? sheetButton("What it does", false, () -> {
                    close[0].run();
                    // Once this sheet is down, not over it while it slides away.
                    settingsMenu.root.postDelayed(() -> {
                        if (!settingsMenu.closing && settingsMenu.dialog != null && settingsMenu.dialog.isShowing()) showHelp(patch, setting);
                    }, 280);
                })
                : sheetButton("Cancel", false, () -> close[0].run());
        sheet.addView(sheetButtons(other, reset));
        close[0] = presentSheet(sheet, settingsMenu.dark ? 0.45f : 0.3f);
    }

    /** A language choice in words: "System language (Türkçe)", "Same as Instagram (English)" or "Deutsch". */
    String languageLabel(String choice) {
        if (Tr.SYSTEM.equals(choice) || Tr.APP.equals(choice)) {
            return Tr.f(Tr.SYSTEM.equals(choice) ? "System language (%s)" : "Same as Instagram (%s)",
                    Tr.fullName(languageCode(choice)));
        }
        return Tr.fullName(choice);
    }

    /** The language {@code choice} shows the menu in: a translation's code, or "en". */
    private String languageCode(String choice) {
        if (!Tr.SYSTEM.equals(choice) && !Tr.APP.equals(choice)) return choice;
        String code = Tr.codeFor(Tr.wanted(settingsMenu.activity, choice));
        return code != null ? code : "en";
    }

    /** {@link #languageLabel} with the flag of the language it shows, for the Language row. */
    String languageLabelWithFlag(String choice) {
        String flag = Tr.flag(languageCode(choice));
        return flag.isEmpty() ? languageLabel(choice) : flag + "  " + languageLabel(choice);
    }

    /**
     * The menu's language: the phone's, Instagram's, English or a translation. Only the menu changes;
     * {@code changed} runs after a new pick, to show the page again in it.
     */
    /** The translator's guide: how to fix a language or add one with a pull request. */
    private static final String TRANSLATE_URL = "https://github.com/southstar21dev/southstar21-patches/blob/dev/i18n/README.md";

    void showLanguages(Runnable changed) {
        LinearLayout sheet = sheetCard();
        sheet.addView(sheetTitle("Language"));
        sheet.addView(sheetText("Only for this menu. Instagram keeps its own language."));
        sheet.addView(BottomSheet.linkCard(settingsMenu.activity, settingsMenu.pal(),
                "Some languages are AI-generated and may read oddly. To improve yours or add a new one, open a pull request on GitHub.",
                "Help translate on GitHub", TRANSLATE_URL));
        java.util.List<String> choices = new java.util.ArrayList<>();
        choices.add(Tr.SYSTEM);
        choices.add(Tr.APP);
        // In alphabetical order of their English names.
        choices.addAll(Tr.pickerOrder());
        String now = MenuLanguage.choice();
        Fluid.Palette p = settingsMenu.pal();
        LinearLayout list = new LinearLayout(settingsMenu.activity);
        list.setOrientation(LinearLayout.VERTICAL);
        list.setBackground(Fluid.card(settingsMenu.activity, p, Fluid.CARD_RADIUS));
        list.setClipToOutline(true);
        Runnable[] close = new Runnable[1];
        for (int i = 0; i < choices.size(); i++) {
            String choice = choices.get(i);
            boolean on = choice.equals(now);
            LinearLayout row = new LinearLayout(settingsMenu.activity);
            row.setGravity(android.view.Gravity.CENTER_VERTICAL);
            row.setMinimumHeight(dp(52));
            row.setPaddingRelative(dp(18), dp(8), dp(16), dp(8));
            // The flag of the language the choice shows: for System and Instagram, the one they come to.
            TextView flag = Fluid.text(settingsMenu.activity, Tr.flag(languageCode(choice)), 22, p.text, Fluid.REGULAR);
            flag.setIncludeFontPadding(false);
            LinearLayout.LayoutParams flagLp = new LinearLayout.LayoutParams(dp(30), ViewGroup.LayoutParams.WRAP_CONTENT);
            flagLp.setMarginEnd(dp(12));
            row.addView(flag, flagLp);
            LinearLayout words = new LinearLayout(settingsMenu.activity);
            words.setOrientation(LinearLayout.VERTICAL);
            boolean language = !Tr.SYSTEM.equals(choice) && !Tr.APP.equals(choice);
            // A language: its English name, its own name under it. System and the app's: one line.
            String title = language ? Tr.englishName(choice) : languageLabel(choice);
            String under = language && !Tr.name(choice).equals(Tr.englishName(choice)) ? Tr.name(choice) : null;
            words.addView(Fluid.text(settingsMenu.activity, title, 17, p.text, Fluid.REGULAR));
            if (under != null) {
                TextView sub = Fluid.text(settingsMenu.activity, under, 14, p.sub, android.graphics.Typeface.DEFAULT);
                sub.setPadding(0, dp(2), 0, 0);
                words.addView(sub);
            }
            row.addView(words, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            android.widget.ImageView tick = new android.widget.ImageView(settingsMenu.activity);
            tick.setImageDrawable(app.southstar21.extension.instagram.ui.PatchIcons.line("tick", p.accent,
                    settingsMenu.density, 22, 2.2f));
            tick.setVisibility(on ? View.VISIBLE : View.INVISIBLE);
            row.addView(tick, new LinearLayout.LayoutParams(dp(22), dp(22)));
            row.setContentDescription(languageLabel(choice) + (on ? Tr.t(", chosen") : ""));
            row.setBackground(Fluid.pressWash(settingsMenu.activity, p, false));
            row.setOnClickListener(v -> {
                close[0].run();
                if (choice.equals(MenuLanguage.choice())) return;
                MenuLanguage.set(choice);
                MenuLanguage.apply(settingsMenu.activity);
                changed.run();
            });
            if (i > 0) {
                View div = new View(settingsMenu.activity);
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
        close[0] = presentSheet(sheet, settingsMenu.dark ? 0.45f : 0.3f);
    }

    // Sheets, from the kit's parts (BottomSheet): a grabber, a centered title and a line under it,
    // what the sheet is for, then two pills.

    /** A sheet's card, with its grabber, to fill and hand to {@link #presentSheet}. */
    LinearLayout sheetCard() {
        return BottomSheet.card(settingsMenu.activity, settingsMenu.pal());
    }

    TextView sheetTitle(String s) {
        return BottomSheet.title(settingsMenu.activity, settingsMenu.pal(), s);
    }

    TextView sheetText(String s) {
        return BottomSheet.note(settingsMenu.activity, settingsMenu.pal(), s);
    }

    TextView sheetButton(String label, boolean primary, Runnable action) {
        return primary ? Fluid.button(settingsMenu.activity, settingsMenu.pal(), label, true, action) : BottomSheet.plain(settingsMenu.activity, settingsMenu.pal(), label, action);
    }

    /** Two buttons side by side at the bottom of a sheet. */
    View sheetButtons(View left, View right) {
        return BottomSheet.buttons(settingsMenu.activity, left, right);
    }

    private int dp(float value) {
        return settingsMenu.dp(value);
    }
}
