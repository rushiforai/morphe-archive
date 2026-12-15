package dev.abotmaker.ramblerenhancements;

import android.content.Context;
import android.content.SharedPreferences;

import dev.abotmaker.ramblerenhancements.RamblerTextPipeline.ReplaceRule;
import dev.abotmaker.ramblerenhancements.RamblerTextPipeline.SnippetRule;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.function.Function;

/**
 * Thread-safe, Credential-Encrypted (CE-only) persistence and in-memory cache for Rambler
 * Voice Snippets and Post-Dictation Find &amp; Replace rules.
 */
final class RamblerRulesStore {
    private static final Object LOCK = new Object();

    @FunctionalInterface
    private interface ItemParser<T> {
        T parse(JSONObject obj, int index);
    }

    @FunctionalInterface
    private interface ItemEncoder<T> {
        JSONObject encode(T item) throws Exception;
    }

    private static final class CachedJsonList<T> {
        final String prefKey;
        final Function<String, List<T>> parser;
        final Function<List<T>, String> serializer;
        final Function<T, String> idOf;
        String cachedRaw;
        List<T> cached = Collections.emptyList();

        CachedJsonList(String key, Function<String, List<T>> p,
                Function<List<T>, String> s, Function<T, String> id) {
            prefKey = key; parser = p; serializer = s; idOf = id;
        }

        void clear() { cachedRaw = null; cached = Collections.emptyList(); }

        List<T> read(Context context) {
            SharedPreferences prefs = RamblerEnhancementsSettings.preferencesCredentialOnlyOrNull(context);
            if (prefs == null) return Collections.emptyList();
            synchronized (LOCK) {
                String raw = prefs.getString(prefKey, null);
                if (Objects.equals(raw, cachedRaw)) return cached;
                cachedRaw = raw;
                return cached = Collections.unmodifiableList(parser.apply(raw));
            }
        }

        boolean write(Context context, List<T> rules) {
            SharedPreferences prefs = RamblerEnhancementsSettings.preferencesCredentialOnlyOrNull(context);
            if (prefs == null) return false;
            String raw = serializer.apply(rules);
            synchronized (LOCK) {
                boolean ok = prefs.edit().putString(prefKey, raw).commit();
                if (ok) {
                    cachedRaw = raw;
                    cached = Collections.unmodifiableList(parser.apply(raw));
                }
                return ok;
            }
        }

        boolean upsert(Context context, T rule) {
            if (context == null || rule == null) return false;
            synchronized (LOCK) {
                List<T> list = new ArrayList<>(read(context));
                String targetId = idOf.apply(rule);
                int idx = -1;
                for (int i = 0; i < list.size(); i++) {
                    if (targetId.equals(idOf.apply(list.get(i)))) { idx = i; break; }
                }
                if (idx >= 0) list.set(idx, rule); else list.add(rule);
                return write(context, list);
            }
        }

        boolean delete(Context context, String id) {
            if (context == null || id == null) return false;
            synchronized (LOCK) {
                List<T> list = new ArrayList<>(read(context));
                return list.removeIf(item -> id.equals(idOf.apply(item))) && write(context, list);
            }
        }
    }

    private static final CachedJsonList<SnippetRule> SNIPPETS = new CachedJsonList<>(
            RamblerTextPipeline.PREF_KEY_SNIPPETS_JSON,
            RamblerRulesStore::parseSnippetsJson, RamblerRulesStore::serializeSnippetsJson, r -> r.id);

    private static final CachedJsonList<ReplaceRule> REPLACE_RULES = new CachedJsonList<>(
            RamblerTextPipeline.PREF_KEY_REPLACE_RULES_JSON,
            RamblerRulesStore::parseReplaceRulesJson, RamblerRulesStore::serializeReplaceRulesJson, r -> r.id);

    private RamblerRulesStore() {}

    static void clearCaches() {
        synchronized (LOCK) { SNIPPETS.clear(); REPLACE_RULES.clear(); }
    }

    static List<SnippetRule> readSnippets(Context context) { return SNIPPETS.read(context); }
    static boolean writeSnippets(Context context, List<SnippetRule> rules) { return SNIPPETS.write(context, rules); }
    static boolean upsertSnippet(Context context, SnippetRule rule) { return SNIPPETS.upsert(context, rule); }
    static boolean deleteSnippet(Context context, String id) { return SNIPPETS.delete(context, id); }

    static List<ReplaceRule> readReplaceRules(Context context) { return REPLACE_RULES.read(context); }
    static boolean writeReplaceRules(Context context, List<ReplaceRule> rules) { return REPLACE_RULES.write(context, rules); }
    static boolean upsertReplaceRule(Context context, ReplaceRule rule) { return REPLACE_RULES.upsert(context, rule); }
    static boolean deleteReplaceRule(Context context, String id) { return REPLACE_RULES.delete(context, id); }

    static List<SnippetRule> parseSnippetsJson(String raw) {
        return parseJsonArray(raw, "Failed to parse snippets JSON", (obj, i) -> {
            String trigger = obj.optString("trigger", "");
            if (trigger.trim().isEmpty()) return null;
            String expansion = RamblerRegexSafety.truncateSurrogateSafe(
                    obj.optString("expansion", ""), RamblerTextPipeline.MAX_SNIPPET_EXPANSION_LEN);
            return new SnippetRule(obj.optString("id", "snip_" + i), trigger, expansion,
                    obj.optBoolean("enabled", true));
        });
    }

    static String serializeSnippetsJson(List<SnippetRule> rules) {
        return serializeJsonArray(rules, rule -> rule.trigger.isEmpty() ? null
                : new JSONObject().put("id", rule.id).put("trigger", rule.trigger)
                        .put("expansion", rule.expansion).put("enabled", rule.enabled));
    }

    static List<ReplaceRule> parseReplaceRulesJson(String raw) {
        return parseJsonArray(raw, "Failed to parse replace rules JSON", (obj, i) -> {
            String find = obj.optString("find", "");
            if (find.isEmpty()) return null;
            String replace = RamblerRegexSafety.truncateSurrogateSafe(
                    obj.optString("replace", ""), RamblerTextPipeline.MAX_REPLACE_RULE_REPLACE_LEN);
            List<String> pkgs = new ArrayList<>();
            JSONArray pkgArray = obj.optJSONArray("packages");
            if (pkgArray != null) {
                for (int j = 0; j < pkgArray.length(); j++) {
                    String pkg = pkgArray.optString(j, "").trim();
                    if (!pkg.isEmpty()) pkgs.add(pkg);
                }
            }
            return new ReplaceRule(obj.optString("id", "rep_" + i), find, replace,
                    obj.optBoolean("regex", false), obj.optBoolean("caseSensitive", false),
                    obj.optBoolean("wholeWord", false), pkgs, obj.optBoolean("enabled", true));
        });
    }

    static String serializeReplaceRulesJson(List<ReplaceRule> rules) {
        return serializeJsonArray(rules, rule -> {
            if (rule.find.isEmpty()) return null;
            JSONObject obj = new JSONObject().put("id", rule.id).put("find", rule.find)
                    .put("replace", rule.replace).put("regex", rule.regex)
                    .put("caseSensitive", rule.caseSensitive).put("enabled", rule.enabled);
            if (rule.wholeWord) obj.put("wholeWord", true);
            if (!rule.packages.isEmpty()) obj.put("packages", new JSONArray(rule.packages));
            return obj;
        });
    }

    private static <T> List<T> parseJsonArray(String raw, String errMsg, ItemParser<T> itemParser) {
        if (raw == null || raw.trim().isEmpty()) return Collections.emptyList();
        try {
            JSONArray array = new JSONArray(raw);
            List<T> out = new ArrayList<>(array.length());
            for (int i = 0; i < array.length(); i++) {
                JSONObject obj = array.optJSONObject(i);
                T item = obj == null ? null : itemParser.parse(obj, i);
                if (item != null) out.add(item);
            }
            return out;
        } catch (Throwable err) {
            RamblerTextPipeline.logWarningSafely(errMsg, err);
            return Collections.emptyList();
        }
    }

    private static <T> String serializeJsonArray(List<T> items, ItemEncoder<T> encoder) {
        JSONArray array = new JSONArray();
        if (items != null) {
            for (T item : items) {
                if (item == null) continue;
                try {
                    JSONObject obj = encoder.encode(item);
                    if (obj != null) array.put(obj);
                } catch (Throwable ignored) {}
            }
        }
        return array.toString();
    }
}
