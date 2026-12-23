/*
 * Copyright 2026 HushTumblr contributors
 * https://github.com/SysAdminDoc/HushTumblr
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.hushtumblr.extension.tumblr.timeline;

import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.regex.Pattern;

/**
 * Which posts each account has seen, by the post's id and the day it was last on screen. It keeps
 * at most {@link #MAX_POSTS} for an account and drops any not seen for {@link #MAX_DAYS} days, so
 * the file stays small. The file is private to the phone: it's never a setting, never in a backup
 * and never in a report. {@link SeenPosts} owns it and holds its lock around every call here.
 */
final class SeenPostStore {
    static final int MAX_POSTS = 5000;
    static final int MAX_ACCOUNTS = 4;
    static final int MAX_DAYS = 30;
    /** Room for every account's posts at the longest id. */
    static final int MAX_BYTES = 1024 * 1024;
    private static final String HEADER = "hushtumblr-seen-posts 1";
    private static final Pattern POST = Pattern.compile("[1-9][0-9]{0,29}"), ACCOUNT = Pattern.compile("[0-9a-f]{64}"),
            DAY = Pattern.compile("[0-9]{1,6}");

    /** Each account's posts, the one seen longest ago first. */
    private final LinkedHashMap<String, LinkedHashMap<String, Integer>> accounts = new LinkedHashMap<>();

    boolean has(String account, String post) {
        Map<String, Integer> posts = accounts.get(account);
        return posts != null && posts.containsKey(post);
    }

    /** Notes that [account] saw [post] on [today]. Answers whether that's news worth writing down. */
    boolean add(String account, String post, int today) {
        if (account == null || post == null || !ACCOUNT.matcher(account).matches() || !POST.matcher(post).matches()) return false;
        LinkedHashMap<String, Integer> posts = accounts.remove(account);
        if (posts == null) posts = new LinkedHashMap<>();
        accounts.put(account, posts);
        Integer before = posts.get(post);
        if (before != null && before == today) return false;
        posts.remove(post);
        posts.put(post, today);
        trim(posts, MAX_POSTS);
        trim(accounts, MAX_ACCOUNTS);
        return true;
    }

    int count() {
        int count = 0;
        for (Map<String, Integer> posts : accounts.values()) count += posts.size();
        return count;
    }

    String encode() {
        StringBuilder text = new StringBuilder(HEADER).append('\n');
        for (Map.Entry<String, LinkedHashMap<String, Integer>> account : accounts.entrySet()) {
            text.append('@').append(account.getKey()).append('\n');
            for (Map.Entry<String, Integer> post : account.getValue().entrySet()) {
                text.append(post.getKey()).append(' ').append(post.getValue()).append('\n');
            }
        }
        return text.toString();
    }

    /** What [text] holds that's still worth keeping on [today]. A line that isn't a post is skipped. */
    static SeenPostStore decode(String text, int today) {
        SeenPostStore store = new SeenPostStore();
        String[] lines = text.split("\n");
        if (!lines[0].equals(HEADER)) return store;
        LinkedHashMap<String, Integer> posts = null;
        for (int i = 1; i < lines.length; i++) {
            String line = lines[i];
            if (line.startsWith("@")) {
                String account = line.substring(1);
                posts = null;
                if (ACCOUNT.matcher(account).matches()) store.accounts.put(account, posts = new LinkedHashMap<>());
                continue;
            }
            int space = line.indexOf(' ');
            if (posts == null || space < 0) continue;
            String post = line.substring(0, space), day = line.substring(space + 1);
            if (!POST.matcher(post).matches() || !DAY.matcher(day).matches()) continue;
            int seen = Integer.parseInt(day);
            // A clock that was set ahead and back again leaves days still to come.
            if (seen > today - MAX_DAYS && seen <= today + 1) posts.put(post, seen);
        }
        for (Map<String, Integer> kept : store.accounts.values()) trim(kept, MAX_POSTS);
        trim(store.accounts, MAX_ACCOUNTS);
        return store;
    }

    private static void trim(Map<?, ?> map, int most) {
        for (Iterator<?> oldest = map.entrySet().iterator(); map.size() > most;) {
            oldest.next();
            oldest.remove();
        }
    }
}
