package app.lowmist.extension.telegramx.hiding;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import app.lowmist.extension.telegramx.settings.SearchableListActivity;
import app.lowmist.extension.telegramx.tdlib.UserStore;
import app.lowmist.extension.telegramx.tdlib.UserStore.UserInfo;
import app.morphe.extension.shared.ResourceUtils;

/**
 * Lists the people the user hides. Searching also finds everybody else that the app knows, to hide them.
 */
public final class HiddenPeopleActivity extends SearchableListActivity {

    private static final int MAXIMUM_RESULTS = 100;

    @Override
    protected void createList() {
        createList("lowmist_hidden_people_title", "lowmist_hidden_people_search", "lowmist_hidden_people_empty");
    }

    @Override
    protected List<Row> getRows(String query) {
        List<Row> rows = new ArrayList<>();
        for (Map.Entry<Long, String> entry : HiddenPeople.list.getAll().entrySet()) {
            long id = entry.getKey();
            String name = HiddenPeople.getName(id);
            UserInfo user = UserStore.get(id);
            if (contains(name, query) || user != null && contains(user.username, query)) {
                rows.add(new Row(id, name, ResourceUtils.getString("lowmist_hidden_people_hidden"), true));
            }
        }

        // Without a search this would be everybody in every group.
        if (!query.isEmpty()) {
            for (UserInfo user : UserStore.getAll()) {
                if (HiddenPeople.list.contains(user.id) || UserStore.isOwnAccount(user.id) || user.name.isEmpty()) {
                    continue;
                }
                if (contains(user.name, query) || contains(user.username, query)) {
                    String summary = user.username.isEmpty() ? String.valueOf(user.id) : "@" + user.username;
                    rows.add(new Row(user.id, user.name, summary, false));
                }
            }
        }
        sort(rows);
        return rows.size() > MAXIMUM_RESULTS ? rows.subList(0, MAXIMUM_RESULTS) : rows;
    }

    @Override
    protected void onRowClicked(Row row) {
        HiddenPeople.setHidden(row.id, !HiddenPeople.list.contains(row.id));
        updateList();
    }
}
