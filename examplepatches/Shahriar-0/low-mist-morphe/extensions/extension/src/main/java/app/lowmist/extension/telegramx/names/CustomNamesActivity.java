package app.lowmist.extension.telegramx.names;

import java.util.ArrayList;
import java.util.List;

import app.lowmist.extension.telegramx.settings.SearchableListActivity;
import app.lowmist.extension.telegramx.tdlib.ChatStore;
import app.lowmist.extension.telegramx.tdlib.ChatStore.ChatInfo;
import app.morphe.extension.shared.ResourceUtils;

/**
 * Lists the channels and groups of the user. The ones with a custom name are first.
 */
public final class CustomNamesActivity extends SearchableListActivity {

    @Override
    protected void createList() {
        createList("lowmist_custom_names_title", "lowmist_custom_names_search", "lowmist_custom_names_empty");
    }

    @Override
    protected List<Row> getRows(String query) {
        List<Row> rows = new ArrayList<>();
        for (ChatInfo chat : ChatStore.getAll()) {
            String customName = CustomNames.get(chat.id);
            if (!contains(chat.title, query) && !contains(customName, query)) continue;

            rows.add(customName != null
                    ? new Row(chat.id, customName, chat.title, true)
                    : new Row(chat.id, chat.title,
                    ResourceUtils.getString(chat.isChannel ? "lowmist_channel" : "lowmist_group"), false));
        }
        sort(rows);
        return rows;
    }

    @Override
    protected void onRowClicked(Row row) {
        CustomNameDialog.show(this, row.id, this::updateList);
    }
}
