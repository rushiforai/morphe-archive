/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.locket;

import android.content.Context;
import android.content.SharedPreferences;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Private nicknames and the profiles the app has shown since it started. Nicknames stay on this
 * device; profiles are kept in memory only.
 */
public final class LocketFriendBook {
    private static final String PREFS = "kx_friend_book";
    private static final int LIMIT = 1000;
    private static final Map<String, Person> SEEN = new LinkedHashMap<>();
    private static volatile Map<String, String> nicknames;

    private LocketFriendBook() {}

    static final class Person {
        final String uid, name, username, avatar;

        Person(String uid, String name, String username, String avatar) {
            this.uid = uid;
            this.name = name;
            this.username = username;
            this.avatar = avatar;
        }
    }

    private static final Pattern FETCHED = Pattern.compile("^FetchedUser\\(uid=([^,]+), firstName=(.*?), lastName=(.*?),"
            + " temp=(?:true|false), username=(.*?), profilePictureUrl=(.*?), celebrityInviteImageUrls=");
    private static final Pattern SECURE_URL = Pattern.compile("https://[^\\s,()]+");

    /** Hook: records a fetched profile. Its data class text survives renaming; nothing is changed. */
    public static void fetched(Object user) {
        Matcher match = FETCHED.matcher(String.valueOf(user));
        if (!match.find()) return;
        String name = (match.group(2) + " " + match.group(3)).trim();
        String username = match.group(4);
        // An optional prints as Present(value=x) or Absent.
        username = username.startsWith("Present(value=") ? username.substring(14, username.length() - 1) : null;
        Matcher url = SECURE_URL.matcher(match.group(5));
        seen(match.group(1), name.isEmpty() ? null : name, url.find() ? url.group() : null,
                username == null || username.isEmpty() || "null".equals(username) ? null : username);
    }

    static void seen(String uid, String name, String imageUrl, String username) {
        if (uid == null || uid.isEmpty()) return;
        String shown = name;
        String avatar = imageUrl != null && imageUrl.startsWith("https://") ? imageUrl : null;
        synchronized (SEEN) {
            Person old = SEEN.get(uid);
            if (old == null && SEEN.size() >= LIMIT) return;
            SEEN.put(uid, new Person(uid,
                    shown != null || old == null ? shown : old.name,
                    username != null || old == null ? username : old.username,
                    avatar != null || old == null ? avatar : old.avatar));
        }
    }

    /** Hook: the name the app should show for this person. */
    public static String displayName(String uid, String original) {
        if (uid == null || LocketSettings.isMasterPaused()) return original;
        String nickname = nicknames().get(uid);
        return nickname == null ? original : nickname;
    }

    static String nickname(String uid) {
        return nicknames().get(uid);
    }

    static void setNickname(String uid, String value) {
        SharedPreferences prefs = prefs();
        if (uid == null || prefs == null) return;
        String clean = value == null ? "" : value.trim();
        if (clean.length() > 40) clean = clean.substring(0, 40);
        if (clean.isEmpty()) prefs.edit().remove(uid).apply();
        else prefs.edit().putString(uid, clean).apply();
        nicknames = null;
    }

    static List<Person> people() {
        List<Person> people;
        synchronized (SEEN) {
            people = new ArrayList<>(SEEN.values());
        }
        Collections.sort(people, (a, b) -> String.valueOf(a.name).compareToIgnoreCase(String.valueOf(b.name)));
        return people;
    }

    static void resetForTests() {
        synchronized (SEEN) {
            SEEN.clear();
        }
        SharedPreferences prefs = prefs();
        if (prefs != null) prefs.edit().clear().commit();
        nicknames = null;
    }

    private static SharedPreferences prefs() {
        Context context = LocketSettings.appContext();
        return context == null ? null : context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    private static Map<String, String> nicknames() {
        Map<String, String> cached = nicknames;
        if (cached != null) return cached;
        SharedPreferences prefs = prefs();
        if (prefs == null) return Collections.emptyMap();
        Map<String, String> loaded = new java.util.HashMap<>();
        for (Map.Entry<String, ?> entry : prefs.getAll().entrySet()) {
            if (entry.getValue() instanceof String) loaded.put(entry.getKey(), (String) entry.getValue());
        }
        nicknames = loaded;
        return loaded;
    }
}
