package app.hushmessenger.extension;

import android.content.Intent;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;
import java.util.List;
import java.util.Set;

/**
 * Chat folders under their switch (#425): each folder with its chats, Show, Rename and Delete, a field to make a new
 * one, and All chats while a folder shows. Also the two sheets that open over Messenger: a chat menu's Add to folder,
 * which puts that chat in folders or takes it out, and the logo's long press, which picks what the chat list shows.
 */
final class ChatFoldersRow {
    private final SettingsActivity page;
    private LinearLayout list;
    private SettingsDialog open;

    ChatFoldersRow(SettingsActivity page) {
        this.page = page;
    }

    void addTo(LinearLayout content) {
        list = page.ui.column();
        list.setTag("chat_folders_list");
        page.ui.add(content, list, 0);
        fill();
    }

    /** Filled again from what's saved, on every return to settings, so a chat filed from the chat list shows up here. */
    void fill() {
        if (list == null) return;
        list.removeAllViews();
        SettingsUi ui = page.ui;
        SettingsText text = page.text;
        List<ChatFolders.Folder> folders = ChatFolders.folders();
        String shown = ChatFolders.shown();
        if (folders.isEmpty()) {
            TextView none = ui.text(text.get("chat_folders_none"), 13, ui.muted, false);
            none.setTag("chat_folders_none");
            ui.add(list, none, 8);
        }
        if (shown != null) {
            Button all = ui.button(text.get("chat_folders_show_all"));
            all.setTag("chat_folders_show_all");
            all.setOnClickListener(view -> pick(null));
            ui.add(list, all, 8);
        }
        for (ChatFolders.Folder folder : folders) addFolder(folder, folder.id.equals(shown));
        EditText field = ui.field(text.get("chat_folders_new_hint"), ChatFolders.MAX_NAME, true);
        field.setTag("chat_folders_new_name");
        ui.add(list, field, 12);
        Button add = ui.button(text.get("chat_folders_new"));
        add.setTag("chat_folders_new");
        add.setOnClickListener(view -> {
            String made = ChatFolders.create(field.getText().toString());
            if (!ChatFolders.isId(made)) {
                page.feedback(text.get(made), Toast.LENGTH_SHORT);
                return;
            }
            page.feedback(text.get("chat_folders_made"), Toast.LENGTH_SHORT);
            fill();
        });
        ui.add(list, add, 8);
    }

    private void addFolder(ChatFolders.Folder folder, boolean isShown) {
        SettingsUi ui = page.ui;
        SettingsText text = page.text;
        LinearLayout box = ui.column();
        box.setTag("chat_folders_folder_" + folder.id);
        int count = ChatFolders.chatsIn(folder.id).size();
        TextView name = ui.text(folder.name, 15, ui.text, true);
        name.setTag("chat_folders_name_" + folder.id);
        box.addView(name);
        TextView about = ui.text(text.count(isShown ? "chat_folders_count_shown" : "chat_folders_count", count), 13, ui.muted, false);
        about.setTag("chat_folders_count_" + folder.id);
        ui.add(box, about, 2);
        LinearLayout buttons = ui.row();
        if (ui.largeText) buttons.setOrientation(LinearLayout.VERTICAL);
        if (!isShown) buttons.addView(button("chat_folders_show", folder, view -> pick(folder.id)), weight(buttons));
        buttons.addView(button("chat_folders_chats", folder, view -> showChats(folder)), weight(buttons));
        buttons.addView(button("chat_folders_rename", folder, view -> rename(folder)), weight(buttons));
        buttons.addView(button("chat_folders_delete", folder, view -> {
            if (ChatFolders.delete(folder.id)) page.feedback(text.get("chat_folders_deleted", folder.name), Toast.LENGTH_SHORT);
            fill();
        }), weight(buttons));
        ui.add(box, buttons, 8);
        ui.add(list, box, 12);
    }

    private Button button(String key, ChatFolders.Folder folder, View.OnClickListener tapped) {
        Button button = page.ui.button(page.text.get(key));
        button.setTag(key + "_" + folder.id);
        button.setContentDescription(page.text.get(key) + ", " + folder.name);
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

    /** Shows [folder], or every chat for null, and says so. */
    private void pick(String folder) {
        if (!ChatFolders.show(folder) && !(folder == null ? ChatFolders.shown() == null : folder.equals(ChatFolders.shown()))) {
            page.feedback(page.text.get("chat_folders_failed"), Toast.LENGTH_SHORT);
            return;
        }
        page.feedback(showing(folder), Toast.LENGTH_SHORT);
        fill();
    }

    private String showing(String folder) {
        if (folder != null) {
            for (ChatFolders.Folder known : ChatFolders.folders()) {
                if (known.id.equals(folder)) return page.text.get("chat_folders_showing", known.name);
            }
            ChatTags.Tag tag = ChatTags.folder(folder);
            if (tag != null) return page.text.get("chat_folders_showing", tag.name);
        }
        return page.text.get("chat_folders_showing_all");
    }

    private void rename(ChatFolders.Folder folder) {
        SettingsUi ui = page.ui;
        SettingsText text = page.text;
        SettingsDialog sheet = new SettingsDialog(page, ui, text, text.get("chat_folders_rename_title"), folder.name);
        EditText field = ui.field(text.get("chat_folders_new_hint"), ChatFolders.MAX_NAME, true);
        field.setTag("chat_folders_rename_field");
        field.setText(folder.name);
        ui.add(sheet.body, field, 0);
        Button cancel = ui.button(text.get("chat_folders_cancel"));
        cancel.setTag("chat_folders_rename_cancel");
        cancel.setOnClickListener(view -> sheet.dialog.dismiss());
        sheet.action(cancel);
        Button save = ui.primaryButton(text.get("chat_folders_save"));
        save.setTag("chat_folders_rename_save");
        save.setOnClickListener(view -> {
            String why = ChatFolders.rename(folder.id, field.getText().toString());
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

    /** A folder's chats, each with Remove. */
    private void showChats(ChatFolders.Folder folder) {
        SettingsUi ui = page.ui;
        SettingsText text = page.text;
        SettingsDialog sheet = new SettingsDialog(page, ui, text, folder.name, text.get("chat_folders_chats_hint"));
        List<String[]> chats = ChatFolders.chatsIn(folder.id);
        TextView none = ui.text(text.get("chat_folders_folder_empty"), 13, ui.muted, false);
        none.setTag("chat_folders_folder_empty");
        none.setVisibility(chats.isEmpty() ? View.VISIBLE : View.GONE);
        ui.add(sheet.body, none, 0);
        for (String[] chat : chats) {
            LinearLayout row = ui.row();
            if (ui.largeText) row.setOrientation(LinearLayout.VERTICAL);
            String name = chat[1].isEmpty() ? text.get("hidden_chats_unnamed") : chat[1];
            row.addView(ui.text(name, 15, ui.text, false), new LinearLayout.LayoutParams(ui.largeText ? -1 : 0, -2, ui.largeText ? 0 : 1));
            Button remove = ui.button(text.get("chat_folders_remove"));
            remove.setTag("chat_folders_remove_" + chat[0]);
            remove.setContentDescription(text.get("chat_folders_remove") + ", " + name);
            remove.setOnClickListener(view -> {
                ChatFolders.file(chat[0], chat[1], folder.id, false);
                sheet.body.removeView(row);
                if (ChatFolders.chatsIn(folder.id).isEmpty()) none.setVisibility(View.VISIBLE);
            });
            row.addView(remove, new LinearLayout.LayoutParams(ui.largeText ? -1 : -2, -2));
            ui.add(sheet.body, row, 8);
        }
        Button done = ui.primaryButton(text.get("chat_folders_done"));
        done.setTag("chat_folders_chats_done");
        done.setOnClickListener(view -> sheet.dialog.dismiss());
        sheet.action(done);
        sheet.dialog.setOnDismissListener(dismissed -> fill());
        sheet.show();
    }

    // ---- The sheets over Messenger ----

    /** What a chat menu's row or the logo's long press opened this screen for. */
    void showSheet(Intent intent) {
        String chat = intent.getStringExtra(ChatFolders.CHAT_EXTRA);
        if (chat != null) showChat(chat, intent.getStringExtra(ChatFolders.NAME_EXTRA));
        else showPick();
    }

    /** The chat's folders as switches, with a field to make a new one that the chat goes straight into. */
    void showChat(String chat, String chatName) {
        if (chat.isEmpty()) {
            page.finishIfOnlyForASheet();
            return;
        }
        if (open != null) open.dialog.dismiss();
        SettingsUi ui = page.ui;
        SettingsText text = page.text;
        String name = chatName == null ? "" : chatName;
        SettingsDialog sheet = new SettingsDialog(page, ui, text, text.get("chat_folders_add"),
            text.get("chat_folders_for", name.isEmpty() ? text.get("hidden_chats_unnamed") : name));
        open = sheet;
        LinearLayout switches = ui.column();
        switches.setTag("chat_folders_switches");
        ui.add(sheet.body, switches, 0);
        Runnable fillSwitches = () -> {
            switches.removeAllViews();
            Set<String> in = ChatFolders.foldersOf(chat);
            List<ChatFolders.Folder> folders = ChatFolders.folders();
            if (folders.isEmpty()) {
                TextView none = ui.text(text.get("chat_folders_none_yet"), 13, ui.muted, false);
                none.setTag("chat_folders_none_yet");
                ui.add(switches, none, 0);
            }
            for (ChatFolders.Folder folder : folders) {
                LinearLayout row = ui.row();
                row.setGravity(android.view.Gravity.CENTER_VERTICAL);
                row.addView(ui.text(folder.name, 15, ui.text, false), new LinearLayout.LayoutParams(0, -2, 1));
                Switch toggle = ui.toggle("chat_folders_in_" + folder.id, folder.name, "", in.contains(folder.id));
                toggle.setOnCheckedChangeListener((view, checked) -> ChatFolders.file(chat, name, folder.id, checked));
                row.addView(toggle, new LinearLayout.LayoutParams(-2, -2));
                ui.add(switches, row, 4);
            }
        };
        fillSwitches.run();
        EditText field = ui.field(text.get("chat_folders_new_hint"), ChatFolders.MAX_NAME, true);
        field.setTag("chat_folders_sheet_name");
        ui.add(sheet.body, field, 12);
        Button add = ui.button(text.get("chat_folders_new"));
        add.setTag("chat_folders_sheet_new");
        add.setOnClickListener(view -> {
            String made = ChatFolders.create(field.getText().toString());
            if (!ChatFolders.isId(made)) {
                page.feedback(text.get(made), Toast.LENGTH_SHORT);
                return;
            }
            ChatFolders.file(chat, name, made, true);
            field.setText("");
            fillSwitches.run();
        });
        ui.add(sheet.body, add, 8);
        Button done = ui.primaryButton(text.get("chat_folders_done"));
        done.setTag("chat_folders_sheet_done");
        done.setOnClickListener(view -> sheet.dialog.dismiss());
        sheet.action(done);
        sheet.dialog.setOnDismissListener(dismissed -> {
            if (open != null && open.dialog == dismissed) open = null;
            page.finishIfOnlyForASheet();
        });
        sheet.show();
    }

    /** All chats and each folder, the one showing marked, and HushMessenger settings, which the logo opened before. */
    void showPick() {
        if (open != null) open.dialog.dismiss();
        SettingsUi ui = page.ui;
        SettingsText text = page.text;
        SettingsDialog sheet = new SettingsDialog(page, ui, text, text.get("chat_folders_pick_title"), text.get("chat_folders_pick_hint"));
        open = sheet;
        String shown = ChatFolders.shown();
        sheet.body.addView(choice(sheet, null, text.get("chat_folders_all"), shown == null));
        for (ChatFolders.Folder folder : ChatFolders.folders()) {
            Button button = choice(sheet, folder.id, folder.name, folder.id.equals(shown));
            ui.add(sheet.body, button, 8);
        }
        // Chat tags' Tags work as folders (#448): each tag after the folders, as a folder of the chats with it.
        for (ChatTags.Tag tag : ChatTags.folders()) {
            String id = ChatTags.FOLDER_PREFIX + tag.id;
            ui.add(sheet.body, choice(sheet, id, tag.name, id.equals(shown)), 8);
        }
        Button settings = ui.button(text.get("chat_folders_settings"));
        settings.setTag("chat_folders_settings");
        settings.setOnClickListener(view -> {
            sheet.dialog.setOnDismissListener(null);
            sheet.dialog.dismiss();
            open = null;
            // A fresh settings screen, which asks Lock these settings first when that's on.
            page.startActivity(HostScreens.sheetIntentFor(page));
            page.finish();
        });
        sheet.action(settings);
        Button close = ui.primaryButton(text.get("chat_folders_done"));
        close.setTag("chat_folders_pick_done");
        close.setOnClickListener(view -> sheet.dialog.dismiss());
        sheet.action(close);
        sheet.dialog.setOnDismissListener(dismissed -> {
            if (open != null && open.dialog == dismissed) open = null;
            page.finishIfOnlyForASheet();
        });
        sheet.show();
    }

    private Button choice(SettingsDialog sheet, String folder, String label, boolean current) {
        SettingsUi ui = page.ui;
        String shownLabel = current ? page.text.get("chat_folders_current", label) : label;
        Button button = current ? ui.primaryButton(shownLabel) : ui.button(shownLabel);
        button.setTag(folder == null ? "chat_folders_pick_all" : "chat_folders_pick_" + folder);
        button.setOnClickListener(view -> {
            ChatFolders.show(folder);
            page.feedback(showing(folder), Toast.LENGTH_SHORT);
            sheet.dialog.dismiss();
        });
        return button;
    }
}
