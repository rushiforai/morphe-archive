package app.morphe.extension.chmate;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.widget.Toast;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.HashSet;
import java.util.Set;
import java.util.LinkedHashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** A user-selected thread stays in ChMate's store but is omitted from HOME's Unread projection. */
final class UnreadThreadVisibility {
    static final String ENABLED="threadScreenVisibilityEnabled";
    static final String SETTING="スレを一覧から非表示にする機能";
    static boolean enabled(){return FeatureSwitches.enabled(ENABLED,true);}
    private static final int UNREAD = 101;
    private static final String PREFS = "haiagaru.unread-thread-visibility";
    // ChMate identifies 5ch/PINK boards by their board name, independently of the
    // current server. Older saved keys can include the host or the literal null.
    private static final String NATIVE_HOST = "(?:(?:[A-Za-z0-9-]+\\.)*(?:5ch\\.(?:io|net)|2ch\\.net|bbspink\\.com)|null)";
    private static final Pattern BOARD_ALIAS = Pattern.compile("(?i)^" + NATIVE_HOST + "(?:/|%2f)([A-Za-z0-9_]+)(\\n[0-9]+)$");
    private static final Pattern POST_ALIAS = Pattern.compile("(?i)^(?:https?://)?" + NATIVE_HOST + "/test/read\\.cgi/([A-Za-z0-9_]+)/([0-9]{9,12})(?:/.*)?$");

    private static String canonicalRow(String key) {
        Matcher alias = BOARD_ALIAS.matcher(key);
        return alias.matches() ? alias.group(1) + alias.group(2) : key;
    }

    private static String canonicalPosted(String key) {
        Matcher alias = POST_ALIAS.matcher(key);
        return alias.matches() ? "5ch-board/" + alias.group(1) + "/" + alias.group(2) : key;
    }

    private static String canonicalKey(String key) {
        if (key.startsWith("posted:")) return "posted:" + canonicalPosted(key.substring(7));
        for (String prefix : new String[]{"history:", "threads:"})
            if (key.startsWith(prefix)) return prefix + canonicalRow(key.substring(prefix.length()));
        return canonicalRow(key);
    }

    private static Map<String, List<String>> groupedKeys(Map<String, ?> stored) {
        Map<String, List<String>> groups = new LinkedHashMap<>();
        for (String key : stored.keySet()) groups.computeIfAbsent(canonicalKey(key), ignored -> new ArrayList<>()).add(key);
        return groups;
    }

    private static SharedPreferences preferences(Context context) {
        return context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    static Runnable screenAction(Activity activity, Object info, String url, String title) {
        if(!enabled())return null;
        try {
            String row = threadKey(activity, info);
            if (row == null) return null;
            String post = postedIdentity(url);
            String[] keys = {canonicalRow(row), "history:" + canonicalRow(row), "threads:" + canonicalRow(row), "posted:" + post};
            String[] labels = {"未読", "閲覧履歴", "スレ・スレ板順", "書き込み履歴"};
            int size = post == null ? 3 : keys.length;
            return () -> {
                SharedPreferences prefs = preferences(activity);
                Map<String, List<String>> aliases = groupedKeys(prefs.getAll());
                boolean[] selected = new boolean[size];
                boolean alreadyHidden = false;
                for (int i = 0; i < size; i++) {
                    selected[i] = aliases.containsKey(keys[i]);
                    alreadyHidden |= selected[i];
                }
                // On the first use this action should hide the thread everywhere
                // Haiagaru projects it. Starting with no checked lists made the
                // positive button a silent no-op, especially from posted history.
                if (!alreadyHidden) java.util.Arrays.fill(selected, true);
                new HaiagaruDialog.Builder(activity).setTitle("このスレを非表示にする")
                        .setMultiChoiceItems(java.util.Arrays.copyOf(labels, size), selected,
                                (dialog, index, checked) -> selected[index] = checked)
                        .setNegativeButton(android.R.string.cancel, null)
                        .setPositiveButton(android.R.string.ok, (dialog, button) -> {
                            SharedPreferences.Editor edit = prefs.edit();
                            Map<String, List<String>> current = groupedKeys(prefs.getAll());
                            for (int i = 0; i < size; i++) {
                                for (String alias : current.getOrDefault(keys[i], Collections.emptyList())) edit.remove(alias);
                                if (selected[i]) edit.putString(keys[i], labels[i] + " › " + (title == null || title.trim().isEmpty() ? row.replace('\n', ' ') : title));
                            }
                            edit.apply();
                            refresh();
                        }).show();
            };
        } catch (Exception unavailable) { return null; }
    }

    private static String threadKey(Activity activity, Object info) throws Exception {
        if (info == null) return null;
        String version = activity.getPackageManager().getPackageInfo(activity.getPackageName(), 0).versionName;
        boolean middle = version.contains("226");
        boolean old = version.contains("191");
        String board = (String) NativeFields.find(info.getClass(), old ? "b" : middle ? "f" : "g").get(info);
        Long id = (Long) NativeFields.find(info.getClass(), middle ? "c" : "e").get(info);
        if (board == null || board.isEmpty() || id == null || id <= 0) return null;
        // Local boards can have no server. Use ChMate's BoardID representation,
        // which is also used by the HOME thread rows.
        Object nativeBoard = RefreshTargets.nativeBoard(info, version);
        return nativeBoard == null ? null : nativeBoard.toString() + "\n" + id;
    }

    private static String postedIdentity(String url) {
        ThreadWatchRules.Target target = ThreadWatchRules.target(url);
        if (target != null && target.shitaraba) return target.url;
        String key = HiddenDroppedThreads.threadKey(url);
        return key == null ? null : canonicalPosted(key);
    }

    private static String scope(int mode) {
        if (HiddenDroppedThreads.historyMode(mode)) return "history:";
        switch (Math.abs(mode)) {
            case UNREAD: return "";
            case 102: case 105: case 106: case 108: case 109: return "threads:";
            case 104: return "posted:";
            default: return null;
        }
    }

    private static String postedKey(Object row, Context context, Map<String, String> keys) {
        try {
            Object post = HiddenDroppedThreads.postData(row);
            String url = post == null ? DroppedThreadStatus.rowUrl(row, context) : HiddenDroppedThreads.postUrl(post);
            if (url == null) return null;
            String key = keys.get(url);
            if (key != null) return key;
            String id = postedIdentity(url);
            if (id == null) return null;
            key = "posted:" + id;
            if (keys.size() < 256) keys.put(url, key);
            return key;
        } catch (Exception unavailable) { return null; }
    }

    static List<?> filter(List<?> rows, int mode) {
        if(!enabled())return rows;
        String scope = scope(mode);
        if (scope == null || rows == null || rows.isEmpty()) return rows;
        boolean posted = "posted:".equals(scope);
        Context context = Haiagaru.applicationContextForExtension();
        if (context == null) return rows;
        Map<String, ?> stored = preferences(context).getAll();
        if (stored.isEmpty()) return rows;
        Set<String> hidden = new HashSet<>();
        for (String key : stored.keySet()) hidden.add(canonicalKey(key));
        // Unread uses unprefixed legacy keys. Only skip a scan for explicit namespaces.
        if (!scope.isEmpty()) {
            boolean applicable = false;
            for (String saved : hidden) {
                if (saved.startsWith(scope)) {
                    applicable = true;
                    break;
                }
            }
            if (!applicable) return rows;
        }
        // Discard URL identities with this projection. Never retain ChMate rows or hidden states.
        Map<String, String> keys = posted ? new java.util.HashMap<>() : null;
        List<Object> visible = null;
        for (int i = 0; i < rows.size(); i++) {
            Object row = rows.get(i);
            String rowKey = !posted && isThreadRow(row) ? HomeThreadOrder.key(row) : null;
            String key = posted ? postedKey(row, context, keys) : rowKey == null ? null : scope + canonicalRow(rowKey);
            if (key != null && hidden.contains(key)) {
                if (visible == null) visible = new ArrayList<>(rows.subList(0, i));
            } else if (visible != null) visible.add(row);
        }
        if (visible != null && posted) HiddenDroppedThreads.removeEmptyPostHeadings(visible);
        if (visible != null && "history:".equals(scope)) HiddenDroppedThreads.removeEmptyTimeHeadings(visible);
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
        Map<String, ?> hidden = new java.util.HashMap<>(prefs.getAll());
        if (hidden.isEmpty()) {
            Toast.makeText(activity, "非表示にしたスレはありません", Toast.LENGTH_SHORT).show();
            return;
        }
        Map<String, List<String>> aliases = groupedKeys(hidden);
        List<String> keys = new ArrayList<>(aliases.keySet());
        Collections.sort(keys);
        String[] titles = new String[keys.size()];
        for (int i = 0; i < keys.size(); i++) titles[i] = String.valueOf(hidden.get(aliases.get(keys.get(i)).get(0)));
        boolean[] restore = new boolean[keys.size()];
        new HaiagaruDialog.Builder(activity).setTitle("一覧に再表示するスレ")
                .setMultiChoiceItems(titles, restore, (dialog, index, selected) -> restore[index] = selected)
                .setNegativeButton(android.R.string.cancel, null)
                .setPositiveButton("再表示", (dialog, button) -> {
                    SharedPreferences.Editor editor = prefs.edit();
                    Map<String, List<String>> current = groupedKeys(prefs.getAll());
                    for (int i = 0; i < keys.size(); i++) if (restore[i])
                        for (String alias : current.getOrDefault(keys.get(i), Collections.emptyList())) editor.remove(alias);
                    editor.apply();
                    refresh();
                }).show();
    }

    private static void refresh() {
        BrowsingHistory.refreshThreadVisibility();
    }

    private UnreadThreadVisibility() {}
}
