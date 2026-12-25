/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.zalo.messages;

import android.content.Context;
import android.content.SharedPreferences;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.function.BiPredicate;
import java.util.function.Predicate;

import app.zaxor.extension.zalo.buglog.Patch;
import app.zaxor.extension.zalo.buglog.ZaxorLog;
import app.zaxor.extension.zalo.passcode.BiometricLock;
import app.zaxor.extension.zalo.passcode.ZaloHiddenChatShield;
import app.zaxor.extension.zalo.settings.Wave901;
import app.zaxor.extension.zalo.settings.ZaxorPrefs;
import app.zaxor.extension.zalo.shared.ZaloEnv;
import app.zaxor.extension.zalo.shared.ZaloReflectCache;

/** Filters transient profile lists in recent and typed search. Never writes to the history store. */
public final class RecentSearchFilter {
    private RecentSearchFilter() { }

    private static volatile boolean loggedContacts, loggedAccounts;
    public static String messageOwnerPath() { return ""; }

    public static List<?> typedMessages(List<?> rows) {
        if (rows == null || rows.isEmpty() || !Wave901.installed("hidden-chat-shield")) return rows;
        Context context = ZaloEnv.appContext(Patch.CORE);
        if (context == null || !ZaloHiddenChatShield.isEnabled(context)) return rows;
        try {
            String account = ZaloEnv.currentAccount(Patch.CORE);
            Map<String, ?> snapshot = ZaxorPrefs.of(context).getAll();
            String[] path = messageOwnerPath().split(",");
            return select(rows, true, false, (row, uid) -> false,
                uid -> BiometricLock.isConvLockedInPrefsMap(snapshot, account, account, uid),
                row -> ownerId(row, path));
        } catch (RuntimeException | LinkageError unavailable) {
            return Collections.emptyList();
        }
    }

    static String ownerId(Object row, String[] path) {
        if (path.length != 3) return null;
        try {
            Object value = row;
            for (String part : path) {
                if (value == null || part.isEmpty()) return null;
                Field field = ZaloReflectCache.findField(value.getClass(), part);
                if (field == null || Modifier.isStatic(field.getModifiers())) return null;
                value = field.get(value);
            }
            return value instanceof String ? (String) value : null;
        } catch (IllegalAccessException | RuntimeException failure) {
            return null;
        }
    }

    public static String profileNameField() { return ""; }
    public static List<?> typedContacts(List<?> rows) { return typed(rows, false); }
    public static List<?> typedAccounts(List<?> rows) { return typed(rows, true); }

    private static List<?> typed(List<?> rows, boolean accounts) {
        List<?> result = filter(rows, accounts);
        if (result != rows && accounts && !loggedAccounts) {
            loggedAccounts = true;
            ZaxorLog.i(Patch.CORE, "SearchFilter", "typed OA filter applied");
        } else if (result != rows && !accounts && !loggedContacts) {
            loggedContacts = true;
            ZaxorLog.i(Patch.CORE, "SearchFilter", "typed profile filter applied");
        }
        return result;
    }

    public static String profileUidField() { return ""; }
    public static List<?> contacts(List<?> rows) { return filter(rows, false); }
    public static List<?> accounts(List<?> rows) { return filter(rows, true); }

    private static List<?> filter(List<?> rows, boolean accounts) {
        if (rows == null || rows.isEmpty()) return rows;
        boolean shield = false;
        try {
            Context context = ZaloEnv.appContext(Patch.CORE);
            if (context == null || ZaxorPrefs.isMasterPaused(context)) return rows;
            shield = Wave901.installed("hidden-chat-shield") && ZaloHiddenChatShield.isEnabled(context);
            boolean oa = accounts && Wave901.installed("hide-oa-accounts-in-messages");
            if (!shield && !oa) return rows;
            SharedPreferences prefs = ZaxorPrefs.of(context);
            String account = ZaloEnv.currentAccount(Patch.CORE);
            String suffix = account == null ? "" : account;
            boolean hideAll = oa && OfficialAccounts.isOAMessagesHidden(context);
            Set<String> blocked = oa ? prefs.getStringSet(ZaxorPrefs.OA_BLOCKED_UIDS + suffix, Collections.emptySet()) : Collections.emptySet();
            Set<String> allowed = hideAll ? prefs.getStringSet(ZaxorPrefs.OA_ALLOWLIST_UIDS + suffix, Collections.emptySet()) : Collections.emptySet();
            if (!active(shield, hideAll, blocked)) return rows;
            Map<String, ?> snapshot = shield ? prefs.getAll() : Collections.emptyMap();
            boolean keywords = hideAll && OfficialAccounts.isAllowlistModeEnabled(context);
            boolean presets = keywords && OfficialAccounts.isAllowlistVnBanksEnabled(context);
            List<String> custom = keywords ? OfficialAccounts.parseKeywords(prefs.getString(ZaxorPrefs.OA_ALLOWLIST_KEYWORDS, "")) : Collections.emptyList();
            ProfileReader reader = new ProfileReader();
            return select(rows, shield, hideAll, (row, uid) -> oa && OfficialAccounts.shouldSuppressOaDecision(
                hideAll, keywords, presets, uid, keywords ? reader.title(row) : null, allowed, blocked, custom),
                uid -> BiometricLock.isConvLockedInPrefsMap(snapshot, account, account, uid), reader);
        } catch (RuntimeException | LinkageError unavailable) {
            return shield ? Collections.emptyList() : rows;
        }
    }

    static boolean active(boolean shield, boolean hideAll, Set<String> blocked) {
        return shield || hideAll || !blocked.isEmpty();
    }

    static <T> List<T> select(List<T> rows, boolean shield, boolean hideAll, BiPredicate<Object, String> suppress,
            Predicate<String> locked, Function<Object, String> reader) {
        List<T> visible = new ArrayList<>(rows.size());
        for (T row : rows) {
            String uid = reader.apply(row);
            if (uid == null || uid.isEmpty()) {
                if (!shield && !hideAll) visible.add(row);
            } else if (!(shield && locked.test(uid)) && !suppress.test(row, uid)) {
                visible.add(row);
            }
        }
        return visible.size() == rows.size() ? rows : visible;
    }

    // A sorted list may alternate group, friend and stranger wrappers. Resolve fields
    // for the current wrapper only. Never retain a profile, query or UID across calls.
    static final class ProfileReader implements Function<Object, String> {
        private final String typeName, uidName, titleName;
        private Class<?> owner;
        private Field[] profiles;
        private Field uid, title;

        ProfileReader() {
            this("com.zing.zalo.control.ContactProfile", profileUidField(), profileNameField());
        }

        ProfileReader(String typeName, String uidName, String titleName) {
            this.typeName = typeName;
            this.uidName = uidName;
            this.titleName = titleName;
        }

        private Object value(Object row) throws IllegalAccessException {
            if (row == null) return null;
            if (row.getClass() != owner) {
                owner = null;
                List<Field> matches = new ArrayList<>();
                for (Field candidate : row.getClass().getDeclaredFields()) {
                    if (Modifier.isStatic(candidate.getModifiers()) || !candidate.getType().getName().equals(typeName)) continue;
                    candidate.setAccessible(true);
                    matches.add(candidate);
                }
                profiles = matches.toArray(new Field[0]);
                Class<?> profileType = matches.isEmpty() ? null : matches.get(0).getType();
                uid = ZaloReflectCache.findField(profileType, uidName);
                title = ZaloReflectCache.findField(profileType, titleName);
                owner = row.getClass();
            }
            if (profiles.length == 0) return null;
            // Stock SearchedContact keeps the same profile in two fields. Only accept
            // aliases of one object; conflicting or partially initialized rows fail closed.
            Object profile = profiles[0].get(row);
            for (int i = 1; i < profiles.length; i++) {
                if (profiles[i].get(row) != profile) return null;
            }
            return profile;
        }

        String title(Object row) {
            try {
                Object contact = value(row);
                return contact == null || title == null ? null : (String) title.get(contact);
            } catch (IllegalAccessException | RuntimeException unavailable) {
                return null;
            }
        }

        @Override public String apply(Object row) {
            try {
                Object contact = value(row);
                return contact == null || uid == null ? null : (String) uid.get(contact);
            } catch (IllegalAccessException | RuntimeException unavailable) {
                return null;
            }
        }
    }
}
