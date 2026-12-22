/*
 * Copyright 2026 HushTumblr contributors
 * https://github.com/SysAdminDoc/HushTumblr
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.hushtumblr.extension.tumblr.rootmute;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;

import app.hushtumblr.extension.shared.settings.SettingsJson;

/** A bounded private document. It is never registered as a setting or included in a report. */
final class RootPostMuteStore {
    static final int MAX_ROOTS = 500;
    static final int MAX_ACCOUNTS = 8;
    static final int MAX_BYTES = 256 * 1024;
    static final String BACKUP_FORMAT = "hushtumblr-muted-posts";
    static final int BACKUP_SCHEMA = 1;
    static final int MAX_BACKUP_BYTES = 64 * 1024;
    private static final SettingsJson.Limits BACKUP_LIMITS = new SettingsJson.Limits(
            4, MAX_ROOTS + 16, 128, MAX_ROOTS, MAX_BACKUP_BYTES);
    private final LinkedHashMap<String, Set<String>> accounts;

    RootPostMuteStore() { accounts = new LinkedHashMap<>(); }
    private RootPostMuteStore(LinkedHashMap<String, Set<String>> accounts) { this.accounts = accounts; }

    static final String REBLOGS = "reblogs:", ORIGINALS = "originals:";

    static boolean validRoot(String id) { return id != null && ROOT.matcher(id).matches(); }
    private static final Pattern ROOT = Pattern.compile("[1-9][0-9]{0,29}"), ACCOUNT = Pattern.compile("[0-9a-f]{64}");
    /** One blog's reblogs or its originals. Blog names are stored lowercased, as Tumblr sends them. */
    static boolean validBlogRule(String entry) { return entry != null && BLOG_RULE.matcher(entry).matches(); }
    private static final Pattern BLOG_RULE = Pattern.compile("(reblogs|originals):[a-z0-9-]{1,64}");
    /** Whether [entries] hold a blog rule, read without a pattern since every dashboard page asks. */
    static boolean anyBlogRule(Set<String> entries) {
        for (String entry : entries) if (entry.startsWith(REBLOGS) || entry.startsWith(ORIGINALS)) return true;
        return false;
    }
    /** A list entry is a post's root ID or a blog rule. The colon keeps the two apart. */
    static boolean validEntry(String entry) { return validRoot(entry) || validBlogRule(entry); }
    static boolean reblogRule(String rule) { return rule.startsWith(REBLOGS); }
    static String ruleBlog(String rule) { return rule.substring(rule.indexOf(':') + 1); }
    private static boolean validAccount(String key) { return key != null && ACCOUNT.matcher(key).matches(); }

    Set<String> roots(String account) {
        Set<String> roots = accounts.get(account);
        return roots == null ? Collections.emptySet() : roots;
    }

    RootPostMuteStore withRoots(String account, Set<String> roots) {
        if (!validAccount(account) || roots.size() > MAX_ROOTS || !roots.stream().allMatch(RootPostMuteStore::validEntry)) {
            throw new IllegalArgumentException("Invalid private mute document");
        }
        LinkedHashMap<String, Set<String>> next = new LinkedHashMap<>(accounts);
        next.remove(account);
        if (!roots.isEmpty()) next.put(account, Collections.unmodifiableSet(new LinkedHashSet<>(roots)));
        while (next.size() > MAX_ACCOUNTS) next.remove(next.keySet().iterator().next());
        return new RootPostMuteStore(next);
    }

    String encode() throws JSONException {
        JSONArray entries = new JSONArray();
        for (Map.Entry<String, Set<String>> account : accounts.entrySet()) {
            JSONArray roots = new JSONArray();
            for (String root : account.getValue()) roots.put(root);
            entries.put(new JSONObject().put("account", account.getKey()).put("roots", roots));
        }
        return new JSONObject().put("version", 1).put("accounts", entries).toString();
    }

    static RootPostMuteStore decode(String text) throws JSONException {
        JSONObject document = new JSONObject(text);
        if (document.length() != 2 || document.getInt("version") != 1) throw invalid();
        JSONArray entries = document.getJSONArray("accounts");
        if (entries.length() > MAX_ACCOUNTS) throw invalid();
        LinkedHashMap<String, Set<String>> accounts = new LinkedHashMap<>();
        for (int i = 0; i < entries.length(); i++) {
            JSONObject entry = entries.getJSONObject(i);
            Object key = entry.get("account");
            if (entry.length() != 2 || !(key instanceof String) || !validAccount((String) key) || accounts.containsKey(key)) throw invalid();
            JSONArray ids = entry.getJSONArray("roots");
            if (ids.length() > MAX_ROOTS) throw invalid();
            LinkedHashSet<String> roots = new LinkedHashSet<>();
            for (int j = 0; j < ids.length(); j++) {
                Object id = ids.get(j);
                if (!(id instanceof String) || !validEntry((String) id) || !roots.add((String) id)) throw invalid();
            }
            accounts.put((String) key, Collections.unmodifiableSet(roots));
        }
        return new RootPostMuteStore(accounts);
    }

    /**
     * Encodes one verified account's entries into an account-scoped JSON backup. No account key or
     * other account's list ever enters this document.
     */
    static String encodeAccountBackup(Set<String> entries) throws JSONException {
        if (entries == null || entries.size() > MAX_ROOTS || !entries.stream().allMatch(RootPostMuteStore::validEntry)) {
            throw invalid();
        }
        JSONArray array = new JSONArray();
        for (String entry : entries) array.put(entry);
        String json = new JSONObject()
                .put("format", BACKUP_FORMAT)
                .put("schema", BACKUP_SCHEMA)
                .put("entries", array)
                .toString();
        if (json.getBytes(StandardCharsets.UTF_8).length > MAX_BACKUP_BYTES) throw invalid();
        return json;
    }

    /**
     * Validates an account-scoped JSON backup before anything touches storage: size envelope, strict
     * bounded JSON syntax (no duplicate keys, trailing data, or deep nesting), exact format and
     * schema version, bounded entry count, valid root IDs / blog rules, and no duplicates.
     */
    static Set<String> decodeAccountBackup(String text) throws JSONException {
        if (text == null || text.trim().isEmpty()) throw invalid();
        byte[] utf8 = text.getBytes(StandardCharsets.UTF_8);
        if (utf8.length > MAX_BACKUP_BYTES) throw invalid();
        JSONObject document;
        try {
            document = SettingsJson.parseObject(utf8, BACKUP_LIMITS);
        } catch (IOException malformed) {
            throw invalid();
        }
        if (document.length() != 3) throw invalid();
        Object format = document.opt("format");
        Object schema = document.opt("schema");
        Object rawEntries = document.opt("entries");
        if (!BACKUP_FORMAT.equals(format) || !(schema instanceof Integer) || ((Integer) schema) != BACKUP_SCHEMA
                || !(rawEntries instanceof JSONArray)) {
            throw invalid();
        }
        JSONArray array = (JSONArray) rawEntries;
        if (array.length() > MAX_ROOTS) throw invalid();
        LinkedHashSet<String> entries = new LinkedHashSet<>();
        for (int i = 0; i < array.length(); i++) {
            Object item = array.get(i);
            if (!(item instanceof String) || !validEntry((String) item) || !entries.add((String) item)) {
                throw invalid();
            }
        }
        return Collections.unmodifiableSet(entries);
    }

    private static JSONException invalid() { return new JSONException("Invalid private mute document"); }
}
