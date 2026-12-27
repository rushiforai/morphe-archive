package app.hushmessenger.extension;

import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

/**
 * Mark new settings on the main page (#373, HushFacebook's): how long the dot after a switch an update added stays
 * (NewRowDots). Its row says what the choice does, and a tap opens the four choices. A pick saves the moment it's tapped
 * and holds from the next time settings open, so the dots on show now stay for this visit.
 */
final class NewRowMarkRow {
    static final String ROW = "new_setting_mark";

    private final SettingsActivity page;
    private LinearLayout row;
    private TextView line;
    private SettingsDialog open;

    NewRowMarkRow(SettingsActivity page) {
        this.page = page;
    }

    LinearLayout row() {
        row = CategoryRows.row(page.ui, ROW, SettingsIcons.UPDATES, CategoryTiles.color("view_list"),
            page.text.get(ROW), true, this::pick);
        line = CategoryRows.line(page.ui, row, summary(NewRowDots.mark(page)));
        line.setTag(ROW + "_summary");
        describe();
        return row;
    }

    /** What the list calls [mark]. */
    String label(String mark) {
        return page.text.get(ROW + "_" + mark);
    }

    /** What [mark] does, under the row's name. */
    String summary(String mark) {
        if (NewRowDots.OFF.equals(mark)) return page.text.get(ROW + "_help_off");
        if (NewRowDots.VISIT.equals(mark)) return page.text.get(ROW + "_help_visit");
        return page.text.get(ROW + "_help_days", label(mark));
    }

    private void describe() {
        row.setContentDescription(page.text.get(ROW) + ". " + line.getText());
    }

    private void pick() {
        if (open != null || page.isFinishing() || page.isDestroyed()) return;
        SettingsDialog sheet = new SettingsDialog(page, page.ui, page.text, page.text.get(ROW), page.text.get(ROW + "_hint"));
        sheet.setTag(ROW + "_sheet");
        RadioGroup group = new RadioGroup(page);
        group.setTag(ROW + "_choices");
        group.setOrientation(LinearLayout.VERTICAL);
        String now = NewRowDots.mark(page);
        for (String mark : NewRowDots.MARKS) {
            RadioButton choice = page.radio(ROW + "_" + mark, label(mark));
            choice.setChecked(mark.equals(now));
            choice.setOnClickListener(clicked -> picked(mark));
            group.addView(choice, new RadioGroup.LayoutParams(-1, -2));
        }
        page.ui.add(sheet.body, group, 0);
        Button cancel = page.ui.button(page.text.get("call_captions_cancel"));
        cancel.setTag(ROW + "_cancel");
        cancel.setOnClickListener(clicked -> sheet.dialog.dismiss());
        sheet.action(cancel);
        sheet.dialog.setOnDismissListener(dismissed -> {
            if (open == sheet) open = null;
        });
        open = sheet;
        sheet.show();
    }

    private void picked(String mark) {
        NewRowDots.pick(page, mark);
        if (open != null) open.dialog.dismiss();
        line.setText(summary(mark));
        describe();
        page.feedback(page.text.get(ROW + "_picked", label(mark)), Toast.LENGTH_SHORT);
    }

    /** For tests: the sheet that's open, or null. */
    SettingsDialog openSheet() {
        return open;
    }
}
