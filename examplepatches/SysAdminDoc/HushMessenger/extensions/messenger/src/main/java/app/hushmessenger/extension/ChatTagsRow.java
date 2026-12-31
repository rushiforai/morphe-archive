package app.hushmessenger.extension;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Typeface;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import java.util.List;
import java.util.Set;

/**
 * Chat tags under their switch (#448): each tag as its colored label with how many chats have it, and Color, Rename and
 * Delete, then a field to make a new one. Also the sheet a chat menu's Tags... opens over Messenger, with a check box for
 * each tag and a field to make one the chat gets at once.
 */
final class ChatTagsRow {
    private final SettingsActivity page;
    private LinearLayout list;
    private SettingsDialog open;

    ChatTagsRow(SettingsActivity page) {
        this.page = page;
    }

    void addTo(LinearLayout content) {
        list = page.ui.column();
        list.setTag("chat_tags_list");
        page.ui.add(content, list, 8);
        fill();
    }

    /** Filled again from what's saved, on every return to settings, so a chat tagged from the chat list counts here. */
    void fill() {
        if (list == null) return;
        list.removeAllViews();
        SettingsUi ui = page.ui;
        SettingsText text = page.text;
        List<ChatTags.Tag> tags = ChatTags.tags();
        if (tags.isEmpty()) {
            TextView none = ui.text(text.get("chat_tags_none"), 13, ui.muted, false);
            none.setTag("chat_tags_none");
            ui.add(list, none, 8);
        }
        for (ChatTags.Tag tag : tags) addTag(tag);
        EditText field = ui.field(text.get("chat_tags_new_hint"), ChatTags.MAX_NAME, true);
        field.setTag("chat_tags_new_name");
        ui.add(list, field, 12);
        Button add = ui.button(text.get("chat_tags_new"));
        add.setTag("chat_tags_new");
        add.setOnClickListener(view -> {
            String made = ChatTags.create(field.getText().toString());
            if (!ChatTags.isId(made)) {
                page.feedback(text.get(made), Toast.LENGTH_SHORT);
                return;
            }
            page.feedback(text.get("chat_tags_made"), Toast.LENGTH_SHORT);
            fill();
        });
        ui.add(list, add, 8);
    }

    private void addTag(ChatTags.Tag tag) {
        SettingsUi ui = page.ui;
        SettingsText text = page.text;
        LinearLayout box = ui.column();
        box.setTag("chat_tags_tag_" + tag.id);
        TextView name = label(tag);
        name.setTag("chat_tags_name_" + tag.id);
        box.addView(name, new LinearLayout.LayoutParams(-2, -2));
        TextView about = ui.text(text.count("chat_tags_count", ChatTags.chatsWith(tag.id).size()), 13, ui.muted, false);
        about.setTag("chat_tags_count_" + tag.id);
        ui.add(box, about, 4);
        LinearLayout buttons = ui.row();
        if (ui.largeText) buttons.setOrientation(LinearLayout.VERTICAL);
        buttons.addView(button("chat_tags_color", tag, view -> {
            if (ChatTags.recolor(tag.id) < 0) page.feedback(text.get("chat_tags_failed"), Toast.LENGTH_SHORT);
            else page.feedback(text.get("chat_tags_recolored", tag.name), Toast.LENGTH_SHORT);
            fill();
        }), weight(buttons));
        buttons.addView(button("chat_tags_rename", tag, view -> rename(tag)), weight(buttons));
        buttons.addView(button("chat_tags_delete", tag, view -> {
            if (ChatTags.delete(tag.id)) page.feedback(text.get("chat_tags_deleted", tag.name), Toast.LENGTH_SHORT);
            fill();
        }), weight(buttons));
        ui.add(box, buttons, 8);
        ui.add(list, box, 12);
    }

    /** The tag's name on a rounded label of its color, the way the chat list shows it. */
    private TextView label(ChatTags.Tag tag) {
        SettingsUi ui = page.ui;
        TextView label = ui.text(tag.name, 14, 0xffffffff, false);
        label.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        label.setBackground(ui.shape(tag.argb(), 0, 12, 0));
        label.setPadding(ui.dp(10), ui.dp(3), ui.dp(10), ui.dp(3));
        return label;
    }

    private Button button(String key, ChatTags.Tag tag, View.OnClickListener tapped) {
        Button button = page.ui.button(page.text.get(key));
        button.setTag(key + "_" + tag.id);
        button.setContentDescription(page.text.get(key) + ", " + tag.name);
        button.setOnClickListener(tapped);
        return button;
    }

    private LinearLayout.LayoutParams weight(LinearLayout row) {
        boolean stacked = page.ui.largeText;
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(stacked ? -1 : 0, -2, stacked ? 0 : 1);
        if (row.getChildCount() > 0) {
            if (stacked) params.topMargin = page.ui.dp(8);
            else params.setMarginStart(page.ui.dp(8));
        }
        return params;
    }

    private void rename(ChatTags.Tag tag) {
        SettingsUi ui = page.ui;
        SettingsText text = page.text;
        SettingsDialog sheet = new SettingsDialog(page, ui, text, text.get("chat_tags_rename_title"), tag.name);
        EditText field = ui.field(text.get("chat_tags_new_hint"), ChatTags.MAX_NAME, true);
        field.setTag("chat_tags_rename_field");
        field.setText(tag.name);
        ui.add(sheet.body, field, 0);
        Button cancel = ui.button(text.get("chat_folders_cancel"));
        cancel.setTag("chat_tags_rename_cancel");
        cancel.setOnClickListener(view -> sheet.dialog.dismiss());
        sheet.action(cancel);
        Button save = ui.primaryButton(text.get("chat_folders_save"));
        save.setTag("chat_tags_rename_save");
        save.setOnClickListener(view -> {
            String why = ChatTags.rename(tag.id, field.getText().toString());
            if (why != null) {
                page.feedback(text.get(why), Toast.LENGTH_SHORT);
                return;
            }
            sheet.dialog.dismiss();
            fill();
        });
        sheet.action(save);
        sheet.show();
        field.requestFocus();
    }

    // ---- The sheet over Messenger ----

    /** What a chat menu's Tags... opened this screen for. */
    void showSheet(Intent intent) {
        showChat(intent.getStringExtra(ChatTags.CHAT_EXTRA), intent.getStringExtra(ChatTags.NAME_EXTRA));
    }

    /** The chat's tags as check boxes, with a field to make a new tag that the chat gets straight away. */
    void showChat(String chat, String chatName) {
        if (chat == null || chat.isEmpty()) {
            page.finishIfOnlyForASheet();
            return;
        }
        if (open != null) open.dialog.dismiss();
        SettingsUi ui = page.ui;
        SettingsText text = page.text;
        String name = chatName == null ? "" : chatName;
        SettingsDialog sheet = new SettingsDialog(page, ui, text, text.get("chat_tags_title"),
            text.get("chat_tags_for", name.isEmpty() ? text.get("hidden_chats_unnamed") : name));
        open = sheet;
        LinearLayout boxes = ui.column();
        boxes.setTag("chat_tags_boxes");
        ui.add(sheet.body, boxes, 0);
        Runnable fillBoxes = () -> {
            boxes.removeAllViews();
            Set<String> on = ChatTags.tagsOf(chat);
            List<ChatTags.Tag> tags = ChatTags.tags();
            if (tags.isEmpty()) {
                TextView none = ui.text(text.get("chat_tags_none_yet"), 13, ui.muted, false);
                none.setTag("chat_tags_none_yet");
                ui.add(boxes, none, 0);
            }
            for (ChatTags.Tag tag : tags) ui.add(boxes, checkBox(chat, name, tag, on.contains(tag.id)), 4);
        };
        fillBoxes.run();
        EditText field = ui.field(text.get("chat_tags_new_hint"), ChatTags.MAX_NAME, true);
        field.setTag("chat_tags_sheet_name");
        ui.add(sheet.body, field, 12);
        Button add = ui.button(text.get("chat_tags_new"));
        add.setTag("chat_tags_sheet_new");
        add.setOnClickListener(view -> {
            String made = ChatTags.create(field.getText().toString());
            if (!ChatTags.isId(made)) {
                page.feedback(text.get(made), Toast.LENGTH_SHORT);
                return;
            }
            ChatTags.tag(chat, name, made, true);
            field.setText("");
            fillBoxes.run();
        });
        ui.add(sheet.body, add, 8);
        Button done = ui.primaryButton(text.get("chat_folders_done"));
        done.setTag("chat_tags_sheet_done");
        done.setOnClickListener(view -> sheet.dialog.dismiss());
        sheet.action(done);
        sheet.dialog.setOnDismissListener(dismissed -> {
            if (open != null && open.dialog == dismissed) open = null;
            page.finishIfOnlyForASheet();
        });
        sheet.show();
    }

    /** One tag's check box, in the tag's color. A change that can't be kept goes back and says so. */
    private CheckBox checkBox(String chat, String name, ChatTags.Tag tag, boolean checked) {
        SettingsUi ui = page.ui;
        CheckBox box = new CheckBox(page);
        box.setTag("chat_tags_on_" + tag.id);
        box.setText(tag.name);
        box.setTextSize(15);
        box.setTextColor(ui.text);
        box.setButtonTintList(new ColorStateList(new int[][] {{android.R.attr.state_checked}, {}}, new int[] {tag.argb(), ui.outline}));
        box.setMinHeight(ui.dp(48));
        box.setPadding(ui.dp(4), ui.dp(8), ui.dp(4), ui.dp(8));
        box.setBackground(ui.interactive(0, 0, 8));
        box.setChecked(checked);
        box.setOnCheckedChangeListener((view, now) -> {
            if (ChatTags.tag(chat, name, tag.id, now) || ChatTags.tagsOf(chat).contains(tag.id) == now) return;
            page.feedback(page.text.get("chat_tags_failed"), Toast.LENGTH_SHORT);
            view.setChecked(!now);
        });
        return box;
    }
}
