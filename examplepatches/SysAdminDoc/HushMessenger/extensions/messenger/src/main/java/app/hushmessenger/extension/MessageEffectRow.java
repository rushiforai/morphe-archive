package app.hushmessenger.extension;

import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Toast;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * The effects under Send every message with an effect (#438), None first. Until one is picked Love is checked, since
 * that's what the switch uses. A pick saves the moment it's tapped and goes with the next message sent.
 */
final class MessageEffectRow {
    private final SettingsActivity page;
    private final List<RadioButton> choices = new ArrayList<>();

    MessageEffectRow(SettingsActivity page) {
        this.page = page;
    }

    void addTo(LinearLayout content) {
        RadioGroup group = new RadioGroup(page);
        group.setTag("message_effect_choices");
        group.setOrientation(LinearLayout.VERTICAL);
        for (String effect : MessageEffect.EFFECTS) {
            RadioButton choice = page.radio(MessageEffect.PICK + "_" + effect, label(effect));
            choice.setOnClickListener(clicked -> pick(effect));
            group.addView(choice, new RadioGroup.LayoutParams(-1, -2));
            choices.add(choice);
        }
        page.ui.add(content, group, 4);
        page.ui.add(content, page.ui.text(page.text.get("message_effect_help"), 13, page.ui.muted, false), 8);
        fill();
    }

    /** An effect's name in the settings language. */
    String label(String effect) {
        return page.text.get(MessageEffect.NAMES[Arrays.asList(MessageEffect.EFFECTS).indexOf(effect)]);
    }

    void fill() {
        String checked = MessageEffect.PICK + "_" + MessageEffect.picked();
        for (RadioButton choice : choices) choice.setChecked(choice.getTag().equals(checked));
    }

    private void pick(String effect) {
        if (Settings.preferences != null) Settings.preferences.edit().putString(MessageEffect.PICK, effect).apply();
        fill();
        page.feedback(MessageEffect.NONE.equals(effect) ? page.text.get("message_effect_picked_none")
            : page.text.get("message_effect_picked", label(effect)), Toast.LENGTH_SHORT);
    }
}
