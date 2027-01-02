package app.lowmist.extension.telegramx.archive;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import app.lowmist.extension.telegramx.archive.ArchiveChoices.Choice;
import app.lowmist.extension.telegramx.settings.SearchableListActivity;
import app.lowmist.extension.telegramx.tdlib.UserStore;
import app.morphe.extension.shared.ResourceUtils;

/**
 * Lists the chats that always go to the archive, and the exceptions to the rules.
 */
public final class ArchiveChoicesActivity extends SearchableListActivity {

    /**
     * The account of each row. Two accounts can have the same chat, and then there are two rows.
     */
    private final Map<Row, Integer> clientIds = new HashMap<>();

    @Override
    protected void createList() {
        createList("lowmist_archive_choices_title", "lowmist_archive_choices_search", "lowmist_archive_choices_empty");
    }

    @Override
    protected List<Row> getRows(String query) {
        clientIds.clear();
        for (int clientId : UserStore.getClientIds()) {
            for (Map.Entry<Long, Choice> entry : ArchiveChoices.getAll(clientId).entrySet()) {
                long chatId = entry.getKey();
                String name = ArchiveChoices.getName(clientId, chatId);
                if (!contains(name, query)) continue;

                boolean isArchived = entry.getValue().isArchived;
                String summary = ResourceUtils.getString(
                        isArchived ? "lowmist_archive_choices_always" : "lowmist_archive_choices_never");
                // The exceptions are first.
                clientIds.put(new Row(chatId, name, summary, !isArchived), clientId);
            }
        }

        List<Row> rows = new ArrayList<>(clientIds.keySet());
        sort(rows);
        return rows;
    }

    @Override
    protected void onRowClicked(Row row) {
        Integer clientId = clientIds.get(row);
        if (clientId == null) return;

        Choice choice = ArchiveChoices.get(clientId, row.id);
        if (choice != null && choice.isArchived) {
            AutoArchivePatch.moveToChatList(clientId, row.id);
        } else {
            ArchiveChoices.remove(clientId, row.id);
        }
        updateList();
    }
}
