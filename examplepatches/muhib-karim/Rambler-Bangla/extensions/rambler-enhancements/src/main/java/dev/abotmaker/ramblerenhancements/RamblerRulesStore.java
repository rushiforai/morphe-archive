package dev.abotmaker.ramblerenhancements;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Thread-safe, Credential-Encrypted (CE-only) persistence and in-memory cache for Rambler
 * Voice Snippets and Post-Dictation Find &amp; Replace rules.
 */
final class RamblerRulesStore {
    private static final Object LOCK = new Object();
    private static String cachedSnippetsRaw;
    private static List<RamblerTextPipeline.SnippetRule> cachedSnippets = Collections.emptyList();
    private static String cachedReplaceRulesRaw;
    private static List<RamblerTextPipeline.ReplaceRule> cachedReplaceRules = Collections.emptyList();

    private RamblerRulesStore() {
    }

    static void clearCaches() {
        synchronized (LOCK) {
            cachedSnippetsRaw = null;
            cachedSnippets = Collections.emptyList();
            cachedReplaceRulesRaw = null;
            cachedReplaceRules = Collections.emptyList();
        }
    }

    static List<RamblerTextPipeline.SnippetRule> readSnippets(Context context) {
        SharedPreferences prefs = RamblerEnhancementsSettings.preferencesCredentialOnlyOrNull(context);
        if (prefs == null) {
            return Collections.emptyList();
        }
        synchronized (LOCK) {
            String raw = prefs.getString(RamblerTextPipeline.PREF_KEY_SNIPPETS_JSON, null);
            if (raw == null ? cachedSnippetsRaw == null : raw.equals(cachedSnippetsRaw)) {
                return cachedSnippets;
            }
            List<RamblerTextPipeline.SnippetRule> parsed =
                    Collections.unmodifiableList(parseSnippetsJson(raw));
            cachedSnippetsRaw = raw;
            cachedSnippets = parsed;
            return parsed;
        }
    }

    static boolean writeSnippets(Context context, List<RamblerTextPipeline.SnippetRule> rules) {
        SharedPreferences prefs = RamblerEnhancementsSettings.preferencesCredentialOnlyOrNull(context);
        if (prefs == null) {
            return false;
        }
        String raw = serializeSnippetsJson(rules);
        synchronized (LOCK) {
            boolean ok = prefs.edit()
                    .putString(RamblerTextPipeline.PREF_KEY_SNIPPETS_JSON, raw)
                    .commit();
            if (ok) {
                cachedSnippetsRaw = raw;
                cachedSnippets = Collections.unmodifiableList(parseSnippetsJson(raw));
            }
            return ok;
        }
    }

    static boolean upsertSnippet(Context context, RamblerTextPipeline.SnippetRule rule) {
        if (context == null || rule == null) {
            return false;
        }
        synchronized (LOCK) {
            List<RamblerTextPipeline.SnippetRule> list =
                    new ArrayList<RamblerTextPipeline.SnippetRule>(readSnippets(context));
            boolean replaced = false;
            for (int i = 0; i < list.size(); i++) {
                if (rule.id.equals(list.get(i).id)) {
                    list.set(i, rule);
                    replaced = true;
                    break;
                }
            }
            if (!replaced) {
                list.add(rule);
            }
            return writeSnippets(context, list);
        }
    }

    static boolean deleteSnippet(Context context, String id) {
        if (context == null || id == null) {
            return false;
        }
        synchronized (LOCK) {
            List<RamblerTextPipeline.SnippetRule> list =
                    new ArrayList<RamblerTextPipeline.SnippetRule>(readSnippets(context));
            boolean removed = false;
            for (int i = list.size() - 1; i >= 0; i--) {
                if (id.equals(list.get(i).id)) {
                    list.remove(i);
                    removed = true;
                }
            }
            return removed && writeSnippets(context, list);
        }
    }

    static List<RamblerTextPipeline.SnippetRule> parseSnippetsJson(String raw) {
        if (raw == null || raw.trim().isEmpty()) {
            return Collections.emptyList();
        }
        try {
            JSONArray array = new JSONArray(raw);
            List<RamblerTextPipeline.SnippetRule> out =
                    new ArrayList<RamblerTextPipeline.SnippetRule>(array.length());
            for (int i = 0; i < array.length(); i++) {
                JSONObject obj = array.optJSONObject(i);
                if (obj == null) {
                    continue;
                }
                String id = obj.optString("id", "snip_" + i);
                String trigger = obj.optString("trigger", "");
                String expansion = RamblerRegexSafety.truncateSurrogateSafe(
                        obj.optString("expansion", ""),
                        RamblerTextPipeline.MAX_SNIPPET_EXPANSION_LEN);
                boolean enabled = obj.optBoolean("enabled", true);
                if (!trigger.trim().isEmpty()) {
                    out.add(new RamblerTextPipeline.SnippetRule(id, trigger, expansion, enabled));
                }
            }
            return out;
        } catch (Throwable err) {
            RamblerTextPipeline.logWarningSafely("Failed to parse snippets JSON", err);
            return Collections.emptyList();
        }
    }

    static String serializeSnippetsJson(List<RamblerTextPipeline.SnippetRule> rules) {
        JSONArray array = new JSONArray();
        if (rules != null) {
            for (RamblerTextPipeline.SnippetRule rule : rules) {
                if (rule == null || rule.trigger.isEmpty()) {
                    continue;
                }
                try {
                    JSONObject obj = new JSONObject();
                    obj.put("id", rule.id);
                    obj.put("trigger", rule.trigger);
                    obj.put("expansion", rule.expansion);
                    obj.put("enabled", rule.enabled);
                    array.put(obj);
                } catch (Throwable ignored) {
                    // Skip malformed entry.
                }
            }
        }
        return array.toString();
    }

    static List<RamblerTextPipeline.ReplaceRule> readReplaceRules(Context context) {
        SharedPreferences prefs = RamblerEnhancementsSettings.preferencesCredentialOnlyOrNull(context);
        if (prefs == null) {
            return Collections.emptyList();
        }
        synchronized (LOCK) {
            String raw = prefs.getString(RamblerTextPipeline.PREF_KEY_REPLACE_RULES_JSON, null);
            if (raw == null ? cachedReplaceRulesRaw == null : raw.equals(cachedReplaceRulesRaw)) {
                return cachedReplaceRules;
            }
            List<RamblerTextPipeline.ReplaceRule> parsed =
                    Collections.unmodifiableList(parseReplaceRulesJson(raw));
            cachedReplaceRulesRaw = raw;
            cachedReplaceRules = parsed;
            return parsed;
        }
    }

    static boolean writeReplaceRules(Context context, List<RamblerTextPipeline.ReplaceRule> rules) {
        SharedPreferences prefs = RamblerEnhancementsSettings.preferencesCredentialOnlyOrNull(context);
        if (prefs == null) {
            return false;
        }
        String raw = serializeReplaceRulesJson(rules);
        synchronized (LOCK) {
            boolean ok = prefs.edit()
                    .putString(RamblerTextPipeline.PREF_KEY_REPLACE_RULES_JSON, raw)
                    .commit();
            if (ok) {
                cachedReplaceRulesRaw = raw;
                cachedReplaceRules = Collections.unmodifiableList(parseReplaceRulesJson(raw));
            }
            return ok;
        }
    }

    static boolean upsertReplaceRule(Context context, RamblerTextPipeline.ReplaceRule rule) {
        if (context == null || rule == null) {
            return false;
        }
        synchronized (LOCK) {
            List<RamblerTextPipeline.ReplaceRule> list =
                    new ArrayList<RamblerTextPipeline.ReplaceRule>(readReplaceRules(context));
            boolean replaced = false;
            for (int i = 0; i < list.size(); i++) {
                if (rule.id.equals(list.get(i).id)) {
                    list.set(i, rule);
                    replaced = true;
                    break;
                }
            }
            if (!replaced) {
                list.add(rule);
            }
            return writeReplaceRules(context, list);
        }
    }

    static boolean deleteReplaceRule(Context context, String id) {
        if (context == null || id == null) {
            return false;
        }
        synchronized (LOCK) {
            List<RamblerTextPipeline.ReplaceRule> list =
                    new ArrayList<RamblerTextPipeline.ReplaceRule>(readReplaceRules(context));
            boolean removed = false;
            for (int i = list.size() - 1; i >= 0; i--) {
                if (id.equals(list.get(i).id)) {
                    list.remove(i);
                    removed = true;
                }
            }
            return removed && writeReplaceRules(context, list);
        }
    }

    static List<RamblerTextPipeline.ReplaceRule> parseReplaceRulesJson(String raw) {
        if (raw == null || raw.trim().isEmpty()) {
            return Collections.emptyList();
        }
        try {
            JSONArray array = new JSONArray(raw);
            List<RamblerTextPipeline.ReplaceRule> out =
                    new ArrayList<RamblerTextPipeline.ReplaceRule>(array.length());
            for (int i = 0; i < array.length(); i++) {
                JSONObject obj = array.optJSONObject(i);
                if (obj == null) {
                    continue;
                }
                String id = obj.optString("id", "rep_" + i);
                String find = obj.optString("find", "");
                String replace = RamblerRegexSafety.truncateSurrogateSafe(
                        obj.optString("replace", ""),
                        RamblerTextPipeline.MAX_REPLACE_RULE_REPLACE_LEN);
                boolean regex = obj.optBoolean("regex", false);
                boolean caseSensitive = obj.optBoolean("caseSensitive", false);
                boolean wholeWord = obj.optBoolean("wholeWord", false);
                boolean enabled = obj.optBoolean("enabled", true);
                List<String> pkgs = new ArrayList<String>();
                JSONArray pkgArray = obj.optJSONArray("packages");
                if (pkgArray != null) {
                    for (int j = 0; j < pkgArray.length(); j++) {
                        String pkg = pkgArray.optString(j, "");
                        if (!pkg.trim().isEmpty()) {
                            pkgs.add(pkg.trim());
                        }
                    }
                }
                if (!find.isEmpty()) {
                    out.add(new RamblerTextPipeline.ReplaceRule(
                            id, find, replace, regex, caseSensitive, wholeWord, pkgs, enabled));
                }
            }
            return out;
        } catch (Throwable err) {
            RamblerTextPipeline.logWarningSafely("Failed to parse replace rules JSON", err);
            return Collections.emptyList();
        }
    }

    static String serializeReplaceRulesJson(List<RamblerTextPipeline.ReplaceRule> rules) {
        JSONArray array = new JSONArray();
        if (rules != null) {
            for (RamblerTextPipeline.ReplaceRule rule : rules) {
                if (rule == null || rule.find.isEmpty()) {
                    continue;
                }
                try {
                    JSONObject obj = new JSONObject();
                    obj.put("id", rule.id);
                    obj.put("find", rule.find);
                    obj.put("replace", rule.replace);
                    obj.put("regex", rule.regex);
                    obj.put("caseSensitive", rule.caseSensitive);
                    if (rule.wholeWord) {
                        obj.put("wholeWord", true);
                    }
                    obj.put("enabled", rule.enabled);
                    if (!rule.packages.isEmpty()) {
                        JSONArray pkgArray = new JSONArray();
                        for (String pkg : rule.packages) {
                            pkgArray.put(pkg);
                        }
                        obj.put("packages", pkgArray);
                    }
                    array.put(obj);
                } catch (Throwable ignored) {
                    // Skip malformed entry.
                }
            }
        }
        return array.toString();
    }
}
