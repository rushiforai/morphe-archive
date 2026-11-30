package app.hushmessenger.extension;

import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Toast;
import java.util.ArrayList;
import java.util.List;

/**
 * The widths under Thin story rings (#215), the widest first. Until one is picked 50% is checked, since that's what
 * the switch drew before there was a choice. A pick saves the moment it's tapped, and the next ring drawn takes it.
 */
final class ThinStoryRingsRow {
    private final SettingsActivity page;
    private final List<RadioButton> choices = new ArrayList<>();

    ThinStoryRingsRow(SettingsActivity page) {
        this.page = page;
    }

    void addTo(LinearLayout content) {
        RadioGroup group = new RadioGroup(page);
        group.setTag("thin_story_rings_choices");
        group.setOrientation(LinearLayout.VERTICAL);
        for (String level : Settings.THIN_RING_LEVELS) {
            RadioButton choice = page.radio(Settings.THIN_RING_LEVEL + "_" + level, label(level));
            choice.setOnClickListener(clicked -> pick(level));
            group.addView(choice, new RadioGroup.LayoutParams(-1, -2));
            choices.add(choice);
        }
        page.ui.add(content, group, 4);
        String widest = label(Settings.THIN_RING_LEVELS[0]);
        String thinnest = label(Settings.THIN_RING_LEVELS[Settings.THIN_RING_LEVELS.length - 1]);
        page.ui.add(content, page.ui.text(page.text.get("thin_story_rings_help", widest, thinnest), 13, page.ui.muted, false), 8);
        fill();
    }

    /** A width the way the settings language writes a percentage. */
    String label(String level) {
        return page.text.percent(Integer.parseInt(level));
    }

    void fill() {
        String checked = Settings.THIN_RING_LEVEL + "_" + Settings.thinRingPicked();
        for (RadioButton choice : choices) choice.setChecked(choice.getTag().equals(checked));
    }

    private void pick(String level) {
        if (Settings.preferences != null) Settings.preferences.edit().putString(Settings.THIN_RING_LEVEL, level).apply();
        fill();
        page.feedback(page.text.get("thin_story_rings_picked", label(level)), Toast.LENGTH_SHORT);
    }
}
