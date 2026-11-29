package app.hushmessenger.extension;

import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Toast;
import java.util.ArrayList;
import java.util.List;

/**
 * How often Auto reply answers one chat (#182), under Edit replies. Until one is picked Once every 5 minutes is checked,
 * since that's what Auto reply has always done. A pick saves the moment it's tapped and counts from the next message.
 */
final class AutoReplyWaitRow {
    private final SettingsActivity page;
    private final List<RadioButton> choices = new ArrayList<>();

    AutoReplyWaitRow(SettingsActivity page) {
        this.page = page;
    }

    void addTo(LinearLayout content) {
        page.ui.add(content, page.ui.text(page.text.get("auto_reply_wait_title"), 14, page.ui.text, true), 4);
        RadioGroup group = new RadioGroup(page);
        group.setTag("auto_reply_wait_choices");
        group.setOrientation(LinearLayout.VERTICAL);
        for (String wait : AutoReply.WAITS) {
            RadioButton choice = page.radio(AutoReply.WAIT + "_" + wait, page.text.get(AutoReply.WAIT + "_" + wait));
            choice.setOnClickListener(clicked -> pick(wait));
            group.addView(choice, new RadioGroup.LayoutParams(-1, -2));
            choices.add(choice);
        }
        page.ui.add(content, group, 4);
        page.ui.add(content, page.ui.text(page.text.get("auto_reply_wait_help"), 13, page.ui.muted, false), 8);
        fill();
    }

    void fill() {
        String checked = AutoReply.WAIT + "_" + AutoReply.waitPicked(Settings.preferences);
        for (RadioButton choice : choices) choice.setChecked(choice.getTag().equals(checked));
    }

    private void pick(String wait) {
        if (Settings.preferences != null) Settings.preferences.edit().putString(AutoReply.WAIT, wait).apply();
        fill();
        page.feedback(page.text.get("auto_reply_wait_picked", page.text.get(AutoReply.WAIT + "_" + wait)), Toast.LENGTH_SHORT);
    }
}
