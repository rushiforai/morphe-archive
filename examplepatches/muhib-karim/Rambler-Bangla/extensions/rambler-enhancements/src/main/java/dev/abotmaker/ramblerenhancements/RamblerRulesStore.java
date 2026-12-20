package dev.abotmaker.ramblerenhancements;

import android.content.*;

import dev.abotmaker.ramblerenhancements.RamblerTextPipeline.ReplaceRule;
import dev.abotmaker.ramblerenhancements.RamblerTextPipeline.SnippetRule;

import org.json.*;

import java.util.*;
import java.util.function.Function;

/**
 * Thread-safe, Credential-Encrypted (CE-only) persistence and in-memory cache for Rambler
 * Voice Snippets and Post-Dictation Find &amp; Replace rules.
 */
final class RamblerRulesStore {
    private static final Object LOCK = new Object();

    static final class CachedJsonList<T> {
        private final Object lock;
        final String prefKey;
        final Function<String, List<T>> parser;
        final Function<List<T>, String> serializer;
        final Function<T, String> idOf;
        private final Function<Context, SharedPreferences> prefsProvider;
        private final boolean checkEqualAfterWrite;
        String cachedRaw;
        List<T> cached = Collections.emptyList();

        CachedJsonList(Object lock, String key, Function<Context, SharedPreferences> prefsProvider,
                Function<String, List<T>> p, Function<List<T>, String> s, Function<T, String> id,
                boolean checkEqualAfterWrite) {
            this.lock = lock;
            this.prefKey = key;
            this.prefsProvider = prefsProvider;
            this.parser = p;
            this.serializer = s;
            this.idOf = id;
            this.checkEqualAfterWrite = checkEqualAfterWrite;
        }

        void clear() { cachedRaw = null; cached = Collections.emptyList(); }

        List<T> read(Context context) {
            SharedPreferences prefs = prefsProvider.apply(context);
            if (prefs == null) return Collections.emptyList();
            synchronized (lock) {
                String raw = prefs.getString(prefKey, null);
                if (Objects.equals(raw, cachedRaw)) return cached;
                cachedRaw = raw;
                return cached = Collections.unmodifiableList(parser.apply(raw));
            }
        }

        boolean write(Context context, List<T> rules) {
            SharedPreferences prefs = prefsProvider.apply(context);
            if (prefs == null) return false;
            String raw = serializer.apply(rules);
            synchronized (lock) {
                boolean ok = RamblerEnhancementsSettings.commitEdit(prefs, ed -> ed.putString(prefKey, raw), null);
                if (ok) {
                    cachedRaw = checkEqualAfterWrite ? prefs.getString(prefKey, raw) : raw;
                    cached = Collections.unmodifiableList(parser.apply(cachedRaw));
                }
                return ok;
            }
        }

        boolean upsert(Context context, T rule) {
            if (context == null || rule == null) return false;
            synchronized (lock) {
                List<T> list = new ArrayList<>(read(context));
                String targetId = idOf.apply(rule);
                int idx = -1;
                for (int i = 0; i < list.size(); i++) {
                    if (targetId.equals(idOf.apply(list.get(i)))) { idx = i; break; }
                }
                if (idx >= 0) list.set(idx, rule);
                else list.add(rule);
                return write(context, list);
            }
        }

        boolean delete(Context context, String id) {
            if (context == null || id == null) return false;
            synchronized (lock) {
                List<T> list = new ArrayList<>(read(context));
                return list.removeIf(item -> id.equals(idOf.apply(item))) && write(context, list);
            }
        }
    }

    private static final CachedJsonList<SnippetRule> SNIPPETS = new CachedJsonList<>(
            LOCK, RamblerTextPipeline.PREF_KEY_SNIPPETS_JSON,
            RamblerEnhancementsSettings::preferencesCredentialOnlyOrNull,
            RamblerRulesStore::parseSnippetsJson, RamblerRulesStore::serializeSnippetsJson, r -> r.id, false);

    private static final CachedJsonList<ReplaceRule> REPLACE_RULES = new CachedJsonList<>(
            LOCK, RamblerTextPipeline.PREF_KEY_REPLACE_RULES_JSON,
            RamblerEnhancementsSettings::preferencesCredentialOnlyOrNull,
            RamblerRulesStore::parseReplaceRulesJson, RamblerRulesStore::serializeReplaceRulesJson, r -> r.id, false);

    private RamblerRulesStore() {}

    static void clearCaches() { synchronized (LOCK) { SNIPPETS.clear(); REPLACE_RULES.clear(); } }

    static List<SnippetRule> readSnippets(Context context) { return SNIPPETS.read(context); }
    static boolean writeSnippets(Context context, List<SnippetRule> rules) { return SNIPPETS.write(context, rules); }
    static boolean upsertSnippet(Context context, SnippetRule rule) { return SNIPPETS.upsert(context, rule); }
    static boolean deleteSnippet(Context context, String id) { return SNIPPETS.delete(context, id); }

    static List<ReplaceRule> readReplaceRules(Context context) { return REPLACE_RULES.read(context); }
    static boolean writeReplaceRules(Context context, List<ReplaceRule> rules) { return REPLACE_RULES.write(context, rules); }
    static boolean upsertReplaceRule(Context context, ReplaceRule rule) { return REPLACE_RULES.upsert(context, rule); }
    static boolean deleteReplaceRule(Context context, String id) { return REPLACE_RULES.delete(context, id); }

    static List<SnippetRule> parseSnippetsJson(String raw) {
        return RamblerBackupManager.parseJsonArray(raw, "Failed to parse snippets JSON", (obj, i) -> {
            String trigger = obj.optString("trigger", "");
            return trigger.trim().isEmpty() ? null : new SnippetRule(obj.optString("id", "snip_" + i), trigger,
                    RamblerRegexSafety.truncateSurrogateSafe(obj.optString("expansion", ""), RamblerTextPipeline.MAX_SNIPPET_EXPANSION_LEN),
                    obj.optBoolean("enabled", true));
        });
    }

    static String serializeSnippetsJson(List<SnippetRule> rules) {
        return RamblerBackupManager.serializeJsonArray(rules, r -> r.trigger.isEmpty() ? null
                : new JSONObject().put("id", r.id).put("trigger", r.trigger).put("expansion", r.expansion).put("enabled", r.enabled));
    }

    static List<ReplaceRule> parseReplaceRulesJson(String raw) {
        return RamblerBackupManager.parseJsonArray(raw, "Failed to parse replace rules JSON", (obj, i) -> {
            String find = obj.optString("find", "");
            if (find.isEmpty()) return null;
            List<String> pkgs = new ArrayList<>();
            JSONArray pkgArray = obj.optJSONArray("packages");
            if (pkgArray != null) RamblerBackupManager.readBoundedStrings(pkgArray, Integer.MAX_VALUE, 0, pkgs);
            return new ReplaceRule(obj.optString("id", "rep_" + i), find,
                    RamblerRegexSafety.truncateSurrogateSafe(obj.optString("replace", ""), RamblerTextPipeline.MAX_REPLACE_RULE_REPLACE_LEN),
                    obj.optBoolean("regex", false), obj.optBoolean("caseSensitive", false),
                    obj.optBoolean("wholeWord", false), pkgs, obj.optBoolean("enabled", true));
        });
    }

    static String serializeReplaceRulesJson(List<ReplaceRule> rules) {
        return RamblerBackupManager.serializeJsonArray(rules, r -> {
            if (r.find.isEmpty()) return null;
            JSONObject obj = new JSONObject().put("id", r.id).put("find", r.find).put("replace", r.replace)
                    .put("regex", r.regex).put("caseSensitive", r.caseSensitive).put("enabled", r.enabled);
            if (r.wholeWord) obj.put("wholeWord", true);
            if (!r.packages.isEmpty()) obj.put("packages", new JSONArray(r.packages));
            return obj;
        });
    }
}
