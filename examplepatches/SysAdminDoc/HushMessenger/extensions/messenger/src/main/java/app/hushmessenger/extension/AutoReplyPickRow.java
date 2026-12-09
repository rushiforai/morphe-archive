package app.hushmessenger.extension;

import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Toast;
import java.util.ArrayList;
import java.util.List;

/**
 * Which reply goes out when several match (#295), under Edit replies. Until one is picked the first match is checked,
 * since that's what Auto reply has always done. A pick saves the moment it's tapped and counts from the next message.
 */
final class AutoReplyPickRow {
    private final SettingsActivity page;
    private final List<RadioButton> choices = new ArrayList<>();

    AutoReplyPickRow(SettingsActivity page) {
        this.page = page;
    }

    void addTo(LinearLayout content) {
        page.ui.add(content, page.ui.text(page.text.get("auto_reply_pick_title"), 14, page.ui.text, true), 4);
        RadioGroup group = new RadioGroup(page);
        group.setTag("auto_reply_pick_choices");
        group.setOrientation(LinearLayout.VERTICAL);
        for (String pick : AutoReply.PICKS) {
            RadioButton choice = page.radio(AutoReply.PICK + "_" + pick, page.text.get(AutoReply.PICK + "_" + pick));
            choice.setOnClickListener(clicked -> pick(pick));
            group.addView(choice, new RadioGroup.LayoutParams(-1, -2));
            choices.add(choice);
        }
        page.ui.add(content, group, 4);
        page.ui.add(content, page.ui.text(page.text.get("auto_reply_pick_help"), 13, page.ui.muted, false), 8);
        fill();
    }

    void fill() {
        String checked = AutoReply.PICK + "_" + AutoReply.pickPicked(Settings.preferences);
        for (RadioButton choice : choices) choice.setChecked(choice.getTag().equals(checked));
    }

    private void pick(String pick) {
        if (Settings.preferences != null) Settings.preferences.edit().putString(AutoReply.PICK, pick).apply();
        fill();
        page.feedback(page.text.get("auto_reply_wait_picked", page.text.get(AutoReply.PICK + "_" + pick)), Toast.LENGTH_SHORT);
    }
}
