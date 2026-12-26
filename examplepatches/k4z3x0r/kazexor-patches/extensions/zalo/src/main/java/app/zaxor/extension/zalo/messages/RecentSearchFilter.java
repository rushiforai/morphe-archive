/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.zalo.messages;

import android.content.Context;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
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
            if (!hasLockEntries(snapshot)) {
                return finishForAccount(rows, rows, true, account, ZaloEnv.currentAccount(Patch.CORE));
            }
            String[] path = messageOwnerPath().split(",");
            List<?> result = select(rows, true, false, (row, uid) -> false,
                uid -> BiometricLock.isConvLockedInPrefsMap(snapshot, account, account, uid),
                row -> ownerId(row, path));
            return finishForAccount(rows, result, true, account, ZaloEnv.currentAccount(Patch.CORE));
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
            String account = ZaloEnv.currentAccount(Patch.CORE);
            boolean protectAccountChange = shield;
            String suffix = account == null ? "" : account;
            // One typed snapshot, so a stale or malformed OA preference cannot throw before
            // we know whether the contact list actually needs lock filtering.
            Map<String, ?> snapshot = ZaxorPrefs.of(context).getAll();
            shield = shield && hasLockEntries(snapshot);
            boolean hideAll = oa && OfficialAccounts.isOAMessagesHidden(context);
            Set<String> blocked = oa ? stringEntries(snapshot.get(ZaxorPrefs.OA_BLOCKED_UIDS + suffix)) : Collections.emptySet();
            Set<String> allowed = hideAll ? stringEntries(snapshot.get(ZaxorPrefs.OA_ALLOWLIST_UIDS + suffix)) : Collections.emptySet();
            if (!active(shield, hideAll, blocked)) {
                return finishForAccount(rows, rows, protectAccountChange, account, ZaloEnv.currentAccount(Patch.CORE));
            }
            boolean keywords = hideAll && OfficialAccounts.isAllowlistModeEnabled(context);
            boolean presets = keywords && OfficialAccounts.isAllowlistVnBanksEnabled(context);
            Object terms = keywords ? snapshot.get(ZaxorPrefs.OA_ALLOWLIST_KEYWORDS) : null;
            List<String> custom = terms instanceof String ? OfficialAccounts.parseKeywords((String) terms) : Collections.emptyList();
            ProfileReader reader = new ProfileReader();
            List<?> result = select(rows, shield, hideAll, (row, uid) -> oa && OfficialAccounts.shouldSuppressOaDecision(
                hideAll, keywords, presets, uid, keywords ? reader.title(row) : null, allowed, blocked, custom),
                uid -> BiometricLock.isConvLockedInPrefsMap(snapshot, account, account, uid), reader);
            return finishForAccount(rows, result, protectAccountChange, account, ZaloEnv.currentAccount(Patch.CORE));
        } catch (RuntimeException | LinkageError unavailable) {
            return shield ? Collections.emptyList() : rows;
        }
    }

    static Set<String> stringEntries(Object raw) {
        if (!(raw instanceof Set)) return Collections.emptySet();
        Set<String> entries = new HashSet<>();
        for (Object entry : (Set<?>) raw) {
            if (entry instanceof String) entries.add((String) entry);
        }
        return entries;
    }

    static List<?> finishForAccount(List<?> original, List<?> filtered, boolean shield,
            String sourceAccount, String currentAccount) {
        if (Objects.equals(sourceAccount, currentAccount)) return filtered;
        return shield ? Collections.emptyList() : original;
    }

    static boolean active(boolean shield, boolean hideAll, Set<String> blocked) {
        return shield || hideAll || !blocked.isEmpty();
    }

    /** Unknown rows only need lock filtering when the device may have a locked chat.
     * Check every account bucket; search results can outlive an account transition. */
    static boolean hasLockEntries(Map<String, ?> snapshot) {
        if (snapshot == null) return true;
        for (Map.Entry<String, ?> entry : snapshot.entrySet()) {
            String key = entry.getKey();
            if (key == null || !key.startsWith(ZaxorPrefs.BIOMETRIC_LOCK_CHAT_IDS)) continue;
            Object value = entry.getValue();
            if (!(value instanceof Set) || !((Set<?>) value).isEmpty()) return true;
        }
        return false;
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
        private boolean directProfile;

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
                directProfile = row.getClass().getName().equals(typeName);
                List<Field> matches = new ArrayList<>();
                if (!directProfile) {
                    for (Field candidate : row.getClass().getDeclaredFields()) {
                        if (Modifier.isStatic(candidate.getModifiers()) || !candidate.getType().getName().equals(typeName)) continue;
                        candidate.setAccessible(true);
                        matches.add(candidate);
                    }
                }
                profiles = matches.toArray(new Field[0]);
                Class<?> profileType = directProfile ? row.getClass()
                    : matches.isEmpty() ? null : matches.get(0).getType();
                uid = stringField(profileType, uidName);
                title = stringField(profileType, titleName);
                owner = row.getClass();
            }
            if (directProfile) return row;
            if (profiles.length == 0) return null;
            // Stock SearchedContact keeps the same profile in two fields. Only accept
            // aliases of one object; conflicting or partially initialized rows fail closed.
            Object profile = profiles[0].get(row);
            for (int i = 1; i < profiles.length; i++) {
                if (profiles[i].get(row) != profile) return null;
            }
            return profile;
        }

        private static Field stringField(Class<?> type, String name) {
            Field field = ZaloReflectCache.findField(type, name);
            return field != null && field.getType() == String.class && !Modifier.isStatic(field.getModifiers())
                ? field : null;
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
