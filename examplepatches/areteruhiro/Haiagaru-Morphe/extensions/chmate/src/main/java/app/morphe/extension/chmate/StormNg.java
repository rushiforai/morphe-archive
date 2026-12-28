package app.morphe.extension.chmate;

import android.content.Context;
import android.net.Uri;
import android.widget.Button;
import android.widget.LinearLayout;
import android.app.Activity;
import android.widget.Toast;
import org.json.JSONArray;
import org.json.JSONObject;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Storm NG rules with fields or scopes that ChMate's native NG items cannot represent. */
final class StormNg {
    static final String PREFS = "haiagaru.storm-ng";
    private static final String KEY = "rules";
    private static final Pattern SLIP = Pattern.compile("(?:^|[（(\\s])(?:[^\\s）)]+[ \\u3000]+)?([A-Za-z0-9+/]{4}-[A-Za-z0-9+/]{4})(?=$|[）)\\s])");
    private static final Pattern TRIP = Pattern.compile("◆([^\\s()（）]+)");
    private static final Pattern LEVEL = Pattern.compile("(?:Lv\\.?|レベル)\\s*([0-9]+)", Pattern.CASE_INSENSITIVE);
    private static final Pattern BE = Pattern.compile("BE:\\s*([0-9]+)", Pattern.CASE_INSENSITIVE);
    private static final Pattern THREAD_ID = Pattern.compile("/(?:bbs|test)/read[.]cgi/(?:[A-Za-z0-9_-]+/)+([0-9]{9,10})(?:/|$)");
    private static final Pattern HOST = Pattern.compile("(?:HOST|IP):\\s*([A-Za-z0-9_.:-]+)", Pattern.CASE_INSENSITIVE);
    private static final Pattern URL = Pattern.compile("https?://[^\\s<>]+", Pattern.CASE_INSENSITIVE);
    private static volatile List<Rule> active = Collections.emptyList();

    private StormNg() {}

    private static final class Rule {
        final JSONObject record;
        final String type, scope;
        final Pattern pattern;
        final boolean idAlso, slipAlso, chain, legacy, transparent;

        Rule(JSONObject record) throws Exception {
            this.record = record;
            type = record.getString("target");
            scope = record.optString("scope");
            String word = record.getString("word");
            pattern = Pattern.compile(record.optBoolean("regex") ? word : Pattern.quote(word));
            idAlso = record.optBoolean("idAlso");
            slipAlso = record.optBoolean("slipAlso");
            chain = record.optBoolean("chain");
            legacy = record.optBoolean("nameLegacy");
            transparent = record.optBoolean("transparent");
        }
    }

    static void reload(Context context) {
        List<Rule> loaded = new ArrayList<>();
        try {
            for (JSONObject item : read(context).values()) {
                if (item.optBoolean("enable")) loaded.add(new Rule(item));
            }
        } catch (Exception failure) {
            android.util.Log.w("Haiagaru", "Storm NG rules could not be loaded");
        }
        active = Collections.unmodifiableList(loaded);
    }

    private static Map<String, JSONObject> read(Context context) throws Exception {
        Map<String, JSONObject> records = new LinkedHashMap<>();
        JSONArray values = new JSONArray(context.getSharedPreferences(PREFS, 0).getString(KEY, "[]"));
        for (int i = 0; i < values.length(); i++) {
            JSONObject row = values.getJSONObject(i);
            records.put(row.getString("id"), row);
        }
        return records;
    }

    static synchronized void merge(Context context, List<JSONObject> incoming) throws Exception {
        if (incoming.isEmpty()) return;
        Map<String, JSONObject> records = read(context);
        for (JSONObject row : incoming) records.put(row.getString("id"), row);
        if (!context.getSharedPreferences(PREFS, 0).edit()
                .putString(KEY, new JSONArray(records.values()).toString()).commit())
            throw new IOException("StormのNGルールを保存できません");
        reload(context);
        ProgrammableNgController.reload();
    }

    static void addSettings(LinearLayout parent, Activity activity) {
        Button button = new Button(activity);
        button.setText("Stormから復元した追加NG");
        button.setOnClickListener(view -> show(activity));
        parent.addView(button);
    }

    private static void show(Activity activity) {
        try {
            List<JSONObject> rules = new ArrayList<>(read(activity).values());
            String[] labels = new String[rules.size()];
            for (int i = 0; i < labels.length; i++) {
                JSONObject rule = rules.get(i);
                String label = rule.optString("label");
                labels[i] = (rule.optBoolean("enable") ? "オン  " : "オフ  ")
                        + rule.optString("target") + "  " + (label.isEmpty() ? rule.optString("word") : label);
            }
            HaiagaruDialog.Builder dialog = new HaiagaruDialog.Builder(activity).setTitle("Stormから復元した追加NG")
                    .setNegativeButton("閉じる", null);
            if (labels.length == 0) dialog.setMessage("復元した追加NGはありません。");
            else dialog.setItems(labels, (d, i) -> {
                JSONObject rule = rules.get(i);
                new HaiagaruDialog.Builder(activity).setTitle(labels[i])
                        .setMessage(rule.optString("word") + "\n" + rule.optString("scope", "すべての板")
                                + (rule.optBoolean("idAlso") ? "\nIDも" : "")
                                + (rule.optBoolean("slipAlso") ? "\nﾜｯﾁｮｲも" : "")
                                + (rule.optBoolean("nameLegacy") ? "\n名前旧方式" : "")
                                + (rule.optBoolean("chain") ? "\n連鎖" : "")
                                + (rule.optBoolean("transparent") ? "\n透明" : ""))
                        .setNegativeButton("戻る", (back, w) -> show(activity))
                        .setPositiveButton(rule.optBoolean("enable") ? "無効にする" : "有効にする", (confirm, w) -> {
                            try {
                                rule.put("enable", !rule.optBoolean("enable"));
                                merge(activity, Collections.singletonList(rule));
                                show(activity);
                            } catch (Exception failure) {
                                Toast.makeText(activity, "NG設定を保存できませんでした", Toast.LENGTH_LONG).show();
                            }
                        }).show();
            });
            dialog.show();
        } catch (Exception failure) {
            Toast.makeText(activity, "NG設定を読み込めませんでした", Toast.LENGTH_LONG).show();
        }
    }

    static boolean enabled(boolean titles) {
        for (Rule rule : active) if (titles == rule.type.equals("THREAD")) return true;
        return false;
    }

    static int[] flags(List<ProgrammableNgScript.Input> inputs) {
        return flags(inputs, active);
    }

    private static int[] flags(List<ProgrammableNgScript.Input> inputs, List<Rule> rules) {
        int size = inputs.size();
        int[] result = new int[size];
        if (size == 0 || rules.isEmpty()) return result;
        boolean titles = "title".equals(inputs.get(0).values.get("target"));
        long deadline = System.nanoTime() + 150_000_000L;
        String[] slips = new String[size];
        try {
            for (Rule rule : rules) {
                if (titles != rule.type.equals("THREAD")) continue;
                Set<String> matchedSlips = new HashSet<>();
                int[] decisions = new int[size];
                boolean any = false;
                for (int i = 0; i < size; i++) {
                    if (System.nanoTime() > deadline) return result;
                    ProgrammableNgScript.Input input = inputs.get(i);
                    if (!inScope(rule.scope, input) || !direct(rule, input)) continue;
                    decisions[i] = decision(rule);
                    any = true;
                    if (rule.slipAlso) {
                        if (slips[i] == null) slips[i] = extract(SLIP, value(input, "name"));
                        if (!slips[i].isEmpty()) matchedSlips.add(slips[i]);
                    }
                }
                if (!any) continue;
                if (!matchedSlips.isEmpty()) for (int i = 0; i < size; i++) {
                    if (slips[i] == null) slips[i] = extract(SLIP, value(inputs.get(i), "name"));
                    if (inScope(rule.scope, inputs.get(i)) && matchedSlips.contains(slips[i]))
                        decisions[i] |= ProgrammableNgScript.MATCH | (rule.chain ? ProgrammableNgScript.CHAIN_REPLIES : 0);
                }
                boolean[] matched = ProgrammableNgChain.expand(inputs, decisions, deadline);
                for (int i = 0; i < size; i++) if (matched[i]) result[i] |= rule.transparent ? 0x1010 : 0x10;
            }
        } catch (IllegalArgumentException limit) {
            // Keep completed decisions and retry only on the next native list rebuild.
        }
        return result;
    }

    private static int decision(Rule rule) {
        return ProgrammableNgScript.MATCH | (rule.idAlso ? ProgrammableNgScript.SAME_POSTER : 0)
                | (rule.chain ? ProgrammableNgScript.CHAIN_REPLIES : 0);
    }

    private static boolean direct(Rule rule, ProgrammableNgScript.Input input) {
        String name = value(input, "name"), date = value(input, "dateText");
        String candidate;
        switch (rule.type) {
            case "THREAD":
            case "WORD": candidate = input.text; break;
            case "ID": candidate = value(input, "responseId"); break;
            case "NAME":
                candidate = rule.legacy ? name : name.replaceFirst("[（(][^）)]*[）)]\\s*$", "").split("[◆◇]", 2)[0].trim();
                break;
            case "SLIP": candidate = extract(SLIP, name); break;
            case "TRIP": candidate = extract(TRIP, name); break;
            case "BE": candidate = extract(BE, date); break;
            case "LEVEL": candidate = extract(LEVEL, name); break;
            case "MAIL": candidate = value(input, "mail"); break;
            case "HOST":
                candidate = value(input, "responseHost");
                if (candidate.isEmpty()) candidate = extract(HOST, date);
                if (candidate.isEmpty()) candidate = extract(HOST, name);
                break;
            case "URL":
                Matcher urls = URL.matcher(input.text);
                while (urls.find()) if (rule.pattern.matcher(urls.group()).find()) return true;
                return false;
            default: return false;
        }
        return !candidate.isEmpty() && rule.pattern.matcher(candidate).find();
    }

    private static String value(ProgrammableNgScript.Input input, String key) {
        Object value = input.values.get(key);
        return value == null ? "" : value.toString();
    }

    private static String extract(Pattern pattern, String value) {
        Matcher match = pattern.matcher(value);
        return match.find() ? match.group(1) : "";
    }

    static Long threadId(String url) {
        Matcher match = THREAD_ID.matcher(url);
        if (match.find()) return Long.valueOf(match.group(1));
        return null;
    }

    private static boolean inScope(String scope, ProgrammableNgScript.Input input) {
        if (scope.isEmpty()) return true;
        Uri board = Uri.parse(value(input, "boardUrl"));
        String host = board.getHost();
        if (host == null || board.getPath() == null) return false;
        host = host.toLowerCase(Locale.ROOT);
        String bbs;
        if (host.equals("jbbs.shitaraba.net")) bbs = "shitaraba";
        else if (host.equals("machi.to") || host.endsWith(".machi.to")) bbs = "machi";
        else if (host.endsWith(".5ch.net") || host.endsWith(".5ch.io")) bbs = "5ch.net";
        else if (host.endsWith(".2ch.sc")) bbs = "sc";
        else if (host.endsWith(".open2ch.net")) bbs = "open2ch";
        else return false;
        if (scope.equals("bbs://" + bbs) || scope.equals("bbs://" + bbs + "/")) return true;
        String path = bbs + board.getPath().replaceFirst("/+$", "") + "/";
        if (scope.equals("board://" + path) || scope.equals("board://" + path.substring(0, path.length() - 1))) return true;
        String thread = value(input, "threadId");
        return !thread.isEmpty() && (scope.equals("thread://" + path + thread)
                || scope.equals("thread://" + path + thread + "/"));
    }
}
