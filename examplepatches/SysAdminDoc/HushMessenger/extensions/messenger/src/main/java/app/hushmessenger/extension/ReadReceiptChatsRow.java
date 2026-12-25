package app.hushmessenger.extension;

import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;
import java.util.ArrayList;
import java.util.List;

/**
 * Which chats Hide read receipts keeps unseen, under its row: every chat, every chat but the picked ones, or only the
 * picked ones. The chats to pick sit under it while a scope that picks is the one chosen. Typing and Delivered can't
 * follow, which the help under the choices says.
 */
final class ReadReceiptChatsRow {
    private final SettingsActivity page;
    private final List<RadioButton> scopes = new ArrayList<>();

    ReadReceiptChatsRow(SettingsActivity page) {
        this.page = page;
    }

    void addTo(LinearLayout content) {
        page.ui.add(content, page.ui.text(page.text.get(ReadReceiptChats.SCOPE), 15, page.ui.text, true), 8);
        RadioGroup group = new RadioGroup(page);
        group.setTag("hide_read_receipts_scope_choices");
        group.setOrientation(LinearLayout.VERTICAL);
        for (String scope : ReadReceiptChats.SCOPES) {
            RadioButton choice = page.radio(ReadReceiptChats.SCOPE + "_" + scope, page.text.get(ReadReceiptChats.SCOPE + "_" + scope));
            choice.setOnClickListener(clicked -> pick(scope));
            group.addView(choice, new RadioGroup.LayoutParams(-1, -2));
            scopes.add(choice);
        }
        page.ui.add(content, group, 4);
        TextView help = page.ui.text(page.text.get("hide_read_receipts_scope_help"), 13, page.ui.muted, false);
        help.setTag("hide_read_receipts_scope_help");
        page.ui.add(content, help, 8);
        fill();
    }

    /** Shows what's saved, so coming back to the page or a restored backup reads right. */
    void fill() {
        String checked = ReadReceiptChats.SCOPE + "_" + ReadReceiptChats.scope();
        for (RadioButton choice : scopes) choice.setChecked(choice.getTag().equals(checked));
    }

    private void pick(String scope) {
        if (Settings.preferences != null) Settings.preferences.edit().putString(ReadReceiptChats.SCOPE, scope).apply();
        fill();
        page.fillReadReceiptChats();
        page.feedback(page.text.get("hide_read_receipts_scope_picked", page.text.format(ReadReceiptChats.SCOPE + "_" + scope)),
            Toast.LENGTH_SHORT);
    }
}
