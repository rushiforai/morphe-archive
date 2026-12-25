package app.hushmessenger.extension;

import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Toast;
import java.util.ArrayList;
import java.util.List;

/**
 * The corner sizes under Square chat bubbles (discussion 299), the squarest first. Until one is picked 4 dp is checked,
 * since that's what the switch drew before there was a choice. A pick saves the moment it's tapped. Messenger reads its
 * bubble corners once a run, so the toast and the restart row say a restart shows it.
 */
final class BubbleCornersRow {
    private final SettingsActivity page;
    private final List<RadioButton> sizes = new ArrayList<>();

    BubbleCornersRow(SettingsActivity page) {
        this.page = page;
    }

    void addTo(LinearLayout content) {
        page.ui.add(content, page.ui.text(page.text.get(BubbleCorners.SIZE), 15, page.ui.text, true), 8);
        RadioGroup group = new RadioGroup(page);
        group.setTag("square_bubbles_size_choices");
        group.setOrientation(LinearLayout.VERTICAL);
        for (String size : BubbleCorners.SIZES) {
            RadioButton choice = page.radio(BubbleCorners.SIZE + "_" + size, label(page.text, size));
            choice.setOnClickListener(clicked -> pick(size));
            group.addView(choice, new RadioGroup.LayoutParams(-1, -2));
            sizes.add(choice);
        }
        page.ui.add(content, group, 4);
        page.ui.add(content, page.ui.text(help(page.text), 13, page.ui.muted, false), 8);
        fill();
    }

    /** A size the way the settings language writes it, for placing inside other text too. */
    static String label(SettingsText text, String size) {
        return text.format("square_bubbles_size_dp", Integer.parseInt(size));
    }

    /** The help under the sizes, which search reads as well. */
    static String help(SettingsText text) {
        return text.get("square_bubbles_size_help", label(text, BubbleCorners.SIZES[0]), label(text, BubbleCorners.STANDARD));
    }

    private void fill() {
        String checked = BubbleCorners.SIZE + "_" + BubbleCorners.picked();
        for (RadioButton choice : sizes) choice.setChecked(choice.getTag().equals(checked));
    }

    private void pick(String size) {
        if (Settings.preferences != null) Settings.preferences.edit().putString(BubbleCorners.SIZE, size).apply();
        fill();
        page.updateRestartRow();
        page.feedback(page.text.get("square_bubbles_size_picked", label(page.text, size)), Toast.LENGTH_SHORT);
    }
}
