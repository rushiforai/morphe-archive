package app.morphe.extension.chmate;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.widget.Toast;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

/** A user-selected thread stays in ChMate's store but is omitted from HOME's Unread projection. */
final class UnreadThreadVisibility {
    private static final int UNREAD = 101;
    private static final String PREFS = "haiagaru.unread-thread-visibility";

    private static SharedPreferences preferences(Context context) {
        return context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    static final class Action implements Runnable {
        private final Activity activity;
        private final String key;
        private final String title;

        private Action(Activity activity, String key, String title) {
            this.activity = activity;
            this.key = key;
            this.title = title;
        }

        String label() {
            return preferences(activity).contains(key) ? "未読一覧に再表示" : "未読一覧で非表示";
        }

        @Override
        public void run() {
            SharedPreferences prefs = preferences(activity);
            boolean hidden = prefs.contains(key);
            SharedPreferences.Editor editor = prefs.edit();
            if (hidden) editor.remove(key);
            else editor.putString(key, title == null || title.trim().isEmpty() ? key.replace('\n', ' ') : title);
            editor.apply();
            refresh();
            Toast.makeText(activity, hidden ? "未読一覧に再表示しました" : "未読一覧で非表示にしました",
                    Toast.LENGTH_SHORT).show();
        }
    }

    static Action action(Activity activity, Object info, String title) {
        try {
            String key = RefreshTargets.menuKey(activity, info);
            return key == null ? null : new Action(activity, key, title);
        } catch (Exception unavailable) {
            return null;
        }
    }

    static boolean active(int mode) {
        Context context = Haiagaru.applicationContextForExtension();
        return Math.abs(mode) == UNREAD && context != null && !preferences(context).getAll().isEmpty();
    }

    static List<?> filter(List<?> rows, int mode) {
        if (Math.abs(mode) != UNREAD || rows == null || rows.isEmpty()) return rows;
        Context context = Haiagaru.applicationContextForExtension();
        if (context == null) return rows;
        Map<String, ?> hidden = preferences(context).getAll();
        if (hidden.isEmpty()) return rows;
        List<Object> visible = null;
        for (int i = 0; i < rows.size(); i++) {
            Object row = rows.get(i);
            if (!isThreadRow(row)) continue;
            if (hidden.containsKey(HomeThreadOrder.key(row))) {
                if (visible == null) visible = new ArrayList<>(rows.subList(0, i));
            } else if (visible != null) visible.add(row);
        }
        return visible == null ? rows : visible;
    }

    private static boolean isThreadRow(Object row) {
        if (row == null) return false;
        String type = row.getClass().getName();
        return type.equals("o.onAdDisplayed$setIcon") || type.equals("o.Yy2$open") ||
                type.equals("o.getAvailabilityStatus$r8lambdawJ5MHcSJed_CjC7r4OWD0UxyJsQ");
    }

    static void manage(Activity activity) {
        SharedPreferences prefs = preferences(activity);
        Map<String, ?> hidden = prefs.getAll();
        if (hidden.isEmpty()) {
            Toast.makeText(activity, "未読一覧で非表示にしたスレはありません", Toast.LENGTH_SHORT).show();
            return;
        }
        List<String> keys = new ArrayList<>(hidden.keySet());
        Collections.sort(keys);
        String[] titles = new String[keys.size()];
        for (int i = 0; i < keys.size(); i++) titles[i] = String.valueOf(hidden.get(keys.get(i)));
        boolean[] restore = new boolean[keys.size()];
        new HaiagaruDialog.Builder(activity).setTitle("未読一覧に再表示するスレ")
                .setMultiChoiceItems(titles, restore, (dialog, index, selected) -> restore[index] = selected)
                .setNegativeButton(android.R.string.cancel, null)
                .setPositiveButton("再表示", (dialog, button) -> {
                    SharedPreferences.Editor editor = prefs.edit();
                    for (int i = 0; i < keys.size(); i++) if (restore[i]) editor.remove(keys.get(i));
                    editor.apply();
                    refresh();
                }).show();
    }

    private static void refresh() {
        for (Activity home : GlobalSearchHome.activitiesForLabels()) BrowsingHistory.refreshVisible(home);
    }

    private UnreadThreadVisibility() {}
}
