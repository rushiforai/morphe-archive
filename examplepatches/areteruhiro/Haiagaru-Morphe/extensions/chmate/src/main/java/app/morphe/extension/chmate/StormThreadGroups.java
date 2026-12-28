package app.morphe.extension.chmate;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.net.Uri;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.Toast;
import org.json.JSONArray;
import org.json.JSONObject;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;
import java.util.regex.Pattern;

/** Saved thread groups evaluated against ChMate's local thread index. */
final class StormThreadGroups {
    static final String PREFS = "haiagaru.storm-thread-groups";
    private static final String KEY = "groups";
    private static final Executor IO = Executors.newSingleThreadExecutor();

    private StormThreadGroups() {}

    static synchronized void merge(Context context, List<JSONObject> incoming) throws Exception {
        if (incoming.isEmpty()) return;
        Map<String, JSONObject> groups = new LinkedHashMap<>();
        for (JSONObject group : read(context)) groups.put(group.getString("id"), group);
        for (JSONObject group : incoming) groups.put(group.getString("id"), group);
        if (!context.getSharedPreferences(PREFS, 0).edit()
                .putString(KEY, new JSONArray(groups.values()).toString()).commit())
            throw new IOException("スレッドグループを保存できません");
    }

    private static List<JSONObject> read(Context context) throws Exception {
        JSONArray array = new JSONArray(context.getSharedPreferences(PREFS, 0).getString(KEY, "[]"));
        List<JSONObject> groups = new ArrayList<>();
        for (int i = 0; i < array.length(); i++) groups.add(array.getJSONObject(i));
        Collections.sort(groups, (left, right) -> Long.compare(left.optLong("order"), right.optLong("order")));
        return groups;
    }

    private static final class Rule {
        final String role, type, op;
        final double value;
        final Pattern title;

        Rule(JSONObject row) {
            role = row.optString("role", "REQUIRED");
            type = row.optString("type");
            op = row.optString("op", "AT_LEAST");
            value = row.optDouble("value");
            if (!role.equals("REQUIRED") && !role.equals("OPTIONAL") && !role.equals("EXCLUDE"))
                throw new IllegalArgumentException("不明な条件の組み合わせ");
            if (type.equals("title")) {
                String text = row.optString("text");
                if (text.isEmpty() || text.length() > 10000) throw new IllegalArgumentException("スレタイ条件が不正です");
                title = Pattern.compile(row.optBoolean("regex") ? text : Pattern.quote(text),
                        row.optBoolean("ignoreCase") ? Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE : 0);
            } else {
                if ((!type.equals("res_count") && !type.equals("momentum") && !type.equals("rating"))
                        || Double.isNaN(value) || Double.isInfinite(value) || (!op.equals("AT_LEAST") && !op.equals("AT_MOST") && !op.equals("EQUAL")))
                    throw new IllegalArgumentException("不明な数値条件");
                title = null;
            }
        }

        boolean matches(String subject, int count, int star, double momentum) {
            if (title != null) return title.matcher(subject).find();
            double actual = type.equals("res_count") ? count : type.equals("rating") ? star : momentum;
            switch (op) {
                case "AT_LEAST": return actual >= value;
                case "AT_MOST": return actual <= value;
                default: return actual == value;
            }
        }
    }

    private static List<Rule> rules(JSONArray conditions) throws Exception {
        if (conditions.length() == 0 || conditions.length() > 100)
            throw new IllegalArgumentException("条件は1〜100件で指定してください");
        List<Rule> rules = new ArrayList<>();
        for (int i = 0; i < conditions.length(); i++) rules.add(new Rule(conditions.getJSONObject(i)));
        return rules;
    }

    static void validate(JSONArray conditions) throws Exception { rules(conditions); }

    private static boolean matches(List<Rule> rules, String subject, int count, int star, double momentum) {
        boolean hasOptional = false, optionalMatched = false;
        for (Rule rule : rules) {
            boolean match = rule.matches(subject, count, star, momentum);
            switch (rule.role) {
                case "REQUIRED": if (!match) return false; break;
                case "EXCLUDE": if (match) return false; break;
                case "OPTIONAL": hasOptional = true; optionalMatched |= match; break;
            }
        }
        return !hasOptional || optionalMatched;
    }

    static boolean matches(JSONArray conditions, String title, int count, int star, double momentum) throws Exception {
        return matches(rules(conditions), title, count, star, momentum);
    }

    static void addSettings(LinearLayout parent, Activity activity) {
        Button groups = new Button(activity);
        groups.setText("スレッドグループ");
        groups.setOnClickListener(view -> show(activity));
        parent.addView(groups);
    }

    private static final class Group {
        final JSONObject record;
        final List<Rule> rules;
        final String board;
        final List<ThreadRow> threads = new ArrayList<>();

        Group(JSONObject record) throws Exception {
            this.record = record;
            rules = rules(record.getJSONArray("conditions"));
            board = record.optString("nativeBoard");
        }
    }

    private static final class ThreadRow {
        final String board, server, title;
        final long created;

        ThreadRow(Cursor row) {
            board = row.getString(0);
            server = row.getString(1);
            created = row.getLong(2);
            title = row.getString(3);
        }
    }

    private static List<Group> load(Context context) throws Exception {
        List<Group> above = new ArrayList<>(), below = new ArrayList<>();
        JSONObject ungroupedRecord = new JSONObject().put("name", "未分類")
                .put("conditions", new JSONArray().put(new JSONObject().put("type", "res_count").put("value", 0)));
        Group ungrouped = new Group(ungroupedRecord);
        for (JSONObject record : read(context)) {
            if (!record.optBoolean("enabled", true)) continue;
            Group group = new Group(record);
            (record.optBoolean("belowUngrouped") ? below : above).add(group);
        }
        List<Group> groups = new ArrayList<>(above);
        groups.addAll(below);
        if (!groups.isEmpty()) {
            String path = context.getDatabasePath("roidon.sqlite").getAbsolutePath();
            long now = System.currentTimeMillis() / 1000;
            try (SQLiteDatabase db = SQLiteDatabase.openDatabase(path, null, SQLiteDatabase.OPEN_READONLY);
                 Cursor cursor = db.rawQuery("SELECT b.name,d.server,b.created,b.title,"
                         + "MAX(COALESCE(b.res_count,0),COALESCE(b.server_res_count,0)),COALESCE(b.flag,0) "
                         + "FROM bookmarks b LEFT JOIN boards d ON b.name=d.name "
                         + "WHERE b.title IS NOT NULL AND b.title<>'' ORDER BY b.created DESC", null)) {
                while (cursor.moveToNext()) {
                    ThreadRow row = new ThreadRow(cursor);
                    int count = cursor.getInt(4), star = cursor.getInt(5);
                    double momentum = count * 86400d / Math.max(1, now - row.created);
                    boolean assigned = false;
                    for (Group group : groups) {
                        int limit = group.record.optInt("maxThreads", 0);
                        if (limit > 0 && group.threads.size() >= limit) continue;
                        if ((!group.board.isEmpty() && !group.board.equals(row.board))
                                || !matches(group.rules, row.title, count, star, momentum)) continue;
                        group.threads.add(row);
                        assigned = true;
                        break;
                    }
                    if (!assigned) ungrouped.threads.add(row);
                }
            }
            groups.add(above.size(), ungrouped);
        }
        return groups;
    }

    private static void show(Activity activity) {
        IO.execute(() -> {
            try {
                List<Group> groups = load(activity);
                activity.runOnUiThread(() -> {
                    if (activity.isFinishing() || activity.isDestroyed()) return;
                    String[] labels = new String[groups.size()];
                    for (int i = 0; i < labels.length; i++) {
                        Group group = groups.get(i);
                        labels[i] = (group.record.optBoolean("highlight") ? "★ " : "")
                                + group.record.optString("name") + "（" + group.threads.size() + "件）";
                    }
                    HaiagaruDialog.Builder dialog = new HaiagaruDialog.Builder(activity)
                            .setTitle("スレッドグループ").setNegativeButton("閉じる", null)
                            .setNeutralButton("グループ設定", (d, w) -> configure(activity));
                    if (labels.length == 0) dialog.setMessage("有効なグループがありません。");
                    else dialog.setItems(labels, (d, i) -> showThreads(activity, groups.get(i)));
                    dialog.show();
                });
            } catch (Exception failure) {
                android.util.Log.w("Haiagaru", "Thread groups unavailable", failure);
                activity.runOnUiThread(() -> Toast.makeText(activity, "スレッドグループを読み込めませんでした", Toast.LENGTH_LONG).show());
            }
        });
    }

    private static void configure(Activity activity) {
        try {
            List<JSONObject> groups = read(activity);
            String[] labels = new String[groups.size()];
            for (int i = 0; i < labels.length; i++) {
                JSONObject group = groups.get(i);
                labels[i] = (group.optBoolean("enabled") ? "オン  " : "オフ  ") + group.optString("name");
            }
            new HaiagaruDialog.Builder(activity).setTitle("グループ設定")
                    .setItems(labels, (d, i) -> groupDetails(activity, groups.get(i)))
                    .setNegativeButton("戻る", (d, w) -> show(activity)).show();
        } catch (Exception failure) {
            Toast.makeText(activity, "グループ設定を読み込めませんでした", Toast.LENGTH_LONG).show();
        }
    }

    private static void groupDetails(Activity activity, JSONObject group) {
        boolean enabled = group.optBoolean("enabled");
        String scope = group.optString("scopeLabel");
        if (scope.isEmpty()) scope = group.optString("scope");
        StringBuilder message = new StringBuilder(scope.isEmpty() ? "すべての板" : scope);
        message.append("\n上限 ").append(group.optInt("maxThreads", 0) > 0 ? group.optInt("maxThreads") + "件" : "なし")
                .append(group.optBoolean("belowUngrouped") ? "／未分類の下" : "／未分類の上")
                .append(group.optBoolean("highlight") ? "／強調あり" : "");
        JSONArray conditions = group.optJSONArray("conditions");
        if (conditions != null) for (int i = 0; i < conditions.length(); i++) {
            JSONObject condition = conditions.optJSONObject(i);
            if (condition == null) continue;
            String role = condition.optString("role", "REQUIRED");
            message.append('\n').append(role.equals("EXCLUDE") ? "除外" : role.equals("OPTIONAL") ? "いずれか" : "必須").append("　");
            switch (condition.optString("type")) {
                case "title":
                    message.append("スレタイ ").append(condition.optString("text"));
                    if (condition.optBoolean("regex")) message.append("（正規表現）");
                    if (condition.optBoolean("ignoreCase")) message.append("（大文字小文字を無視）");
                    continue;
                case "rating": message.append("★評価"); break;
                case "momentum": message.append("勢い"); break;
                default: message.append("レス数");
            }
            String op = condition.optString("op", "AT_LEAST");
            message.append(" ").append(condition.optString("value"))
                    .append(op.equals("AT_MOST") ? "以下" : op.equals("EQUAL") ? "と等しい" : "以上");
        }
        new HaiagaruDialog.Builder(activity).setTitle(group.optString("name")).setMessage(message)
                .setNegativeButton("戻る", (d, w) -> configure(activity))
                .setPositiveButton(enabled ? "無効にする" : "有効にする", (d, w) -> IO.execute(() -> {
                    try {
                        group.put("enabled", !enabled);
                        merge(activity, java.util.Collections.singletonList(group));
                        activity.runOnUiThread(() -> { if (!activity.isFinishing()) configure(activity); });
                    } catch (Exception error) {
                        activity.runOnUiThread(() -> Toast.makeText(activity, "グループ設定を保存できませんでした", Toast.LENGTH_LONG).show());
                    }
                })).show();
    }

    private static void showThreads(Activity activity, Group group) {
        String[] labels = new String[group.threads.size()];
        for (int i = 0; i < labels.length; i++) labels[i] = group.threads.get(i).title;
        HaiagaruDialog.Builder dialog = new HaiagaruDialog.Builder(activity)
                .setTitle(group.record.optString("name")).setNegativeButton("戻る", (d, w) -> show(activity));
        if (labels.length == 0) dialog.setMessage("一致するスレがありません。");
        else dialog.setItems(labels, (d, i) -> {
            ThreadRow row = group.threads.get(i);
            try {
                String url = RefreshTargetHistory.url(activity, RuntimeVersion.get(activity), row.board, row.created, row.server);
                if (url == null) throw new IOException("No thread URL");
                activity.startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url))
                        .setClassName(activity, "jp.syoboi.a2chMate.activity.ResListActivity"));
            } catch (Exception failure) {
                Toast.makeText(activity, "スレを開けませんでした", Toast.LENGTH_LONG).show();
            }
        });
        dialog.show();
    }
}
