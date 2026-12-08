package app.hushmessenger.extension;

import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Settings language under Appearance (#281): Same as Messenger, then each language the settings come in, named in its
 * own language. A pick saves the moment it's tapped and the settings open again in it. Messenger's own screens keep
 * Messenger's language, and backups never carry the pick, since it isn't a control.
 */
final class SettingsLanguageRow {
    static final String FOLLOW = "settings_language_follow";

    private final SettingsActivity page;
    private final List<RadioButton> choices = new ArrayList<>();

    SettingsLanguageRow(SettingsActivity page) {
        this.page = page;
    }

    void addTo(LinearLayout content) {
        choices.clear();
        page.ui.add(content, page.ui.title(page.text.get("settings_language"), 16), 0);
        page.ui.add(content, page.ui.text(page.text.get("settings_language_help"), 13, page.ui.muted, false), 4);
        RadioGroup group = new RadioGroup(page);
        group.setTag("settings_language_choices");
        group.setOrientation(LinearLayout.VERTICAL);
        RadioButton follow = page.radio(FOLLOW, page.text.get(FOLLOW));
        follow.setOnClickListener(clicked -> pick(""));
        group.addView(follow, new RadioGroup.LayoutParams(-1, -2));
        choices.add(follow);
        for (String[] language : SettingsText.LANGUAGES) {
            RadioButton choice = page.radio(SettingsText.PICKED_LANGUAGE + "_" + language[0], language[1]);
            // TalkBack reads each name in its own language.
            choice.setTextLocale(Locale.forLanguageTag(language[0]));
            choice.setOnClickListener(clicked -> pick(language[0]));
            group.addView(choice, new RadioGroup.LayoutParams(-1, -2));
            choices.add(choice);
        }
        page.ui.add(content, group, 4);
        fill();
    }

    /** Checks the saved pick, or Same as Messenger when there's none. */
    void fill() {
        Locale picked = SettingsText.pickedLanguage();
        String checked = picked == null ? FOLLOW : SettingsText.PICKED_LANGUAGE + "_" + picked.toLanguageTag();
        for (RadioButton choice : choices) choice.setChecked(checked.equals(choice.getTag()));
    }

    private void pick(String tag) {
        Locale before = SettingsText.pickedLanguage();
        if (Settings.preferences == null) return;
        if (tag.isEmpty()) Settings.preferences.edit().remove(SettingsText.PICKED_LANGUAGE).apply();
        else Settings.preferences.edit().putString(SettingsText.PICKED_LANGUAGE, tag).apply();
        fill();
        Locale after = SettingsText.pickedLanguage();
        if (before == null ? after != null : !before.equals(after)) page.reloadAfterRestore();
    }
}
