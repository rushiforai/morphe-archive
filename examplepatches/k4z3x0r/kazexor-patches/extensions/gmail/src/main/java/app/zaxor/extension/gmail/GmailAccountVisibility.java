/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
// extensions/gmail/src/main/java/app/zaxor/extension/gmail/GmailAccountVisibility.java
// Inspired by https://github.com/Mlkem/Morphe (GPL-3.0): ca.mlkem.gmail.AccountVisibility
// Modified by https://github.com/k4z3x0r/kazexor-patches
// Rebuilt cleanly with zero hardcoded R8 names (reflection/interface-based) & bilingual Gmail X0R UI.

package app.zaxor.extension.gmail;

import android.accounts.Account;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.widget.Toast;

import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Local UI display filter for Gmail's OneGoogle account switcher.
 * Never intercepts AccountManager, mail sync, notifications, or Android accounts.
 * Always keeps the active account visible and stores only SHA-256 hashes locally.
 */
@SuppressWarnings("unused")
public final class GmailAccountVisibility {

    private static final String PREFS = "gmail_x0r_account_visibility";
    private static final String KEY_HIDDEN = "hidden_account_hashes";
    private static final String KEY_REVISION = "revision";

    private static volatile List<Account> observedAccounts = new ArrayList<>();
    private static volatile Account observedActive;
    private static volatile Method idMethodCache;
    private static volatile Method emailMethodCache;
    private static final ConcurrentHashMap<Class<?>, Method[]> CONVERTER_METHODS = new ConcurrentHashMap<>();

    public interface Adapter {
        String id(Object value);
        String email(Object value);
    }

    private GmailAccountVisibility() {
    }

    public static long getRevision(Context context) {
        if (context == null) return 0L;
        try {
            return context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getLong(KEY_REVISION, 0L);
        } catch (Throwable ignored) {
            return 0L;
        }
    }

    public static int getHiddenCount(Context context) {
        return getHiddenSet(context).size();
    }

    private static Set<String> getHiddenSet(Context context) {
        if (context == null) return new HashSet<>();
        try {
            return new HashSet<>(context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                    .getStringSet(KEY_HIDDEN, new HashSet<>()));
        } catch (Throwable ignored) {
            return new HashSet<>();
        }
    }

    /**
     * Filters Gmail's OneGoogle account-switcher list while preserving item order, unknown items,
     * and always keeping the active/selected account visible.
     */
    public static List<?> filterSwitcherAccounts(List<?> source, Object current, Object converter) {
        if (source == null) return null;
        Account active = extractAccount(current, converter);
        List<Account> known = new ArrayList<>();
        for (Object item : source) {
            Account a = extractAccount(item, converter);
            if (a != null && !known.contains(a)) {
                known.add(a);
            }
        }
        if (!known.isEmpty()) {
            observedAccounts = known;
        }
        if (active != null) {
            observedActive = active;
        }
        if (!GmailSettings.isActive(GmailPatchFeature.ACCOUNT_SWITCHER_VISIBILITY)) {
            return source;
        }
        Context ctx = GmailSettings.getAppContext();
        if (ctx == null) return source;
        Set<String> hidden = getHiddenSet(ctx);
        if (hidden.isEmpty()) return source;
        List<Object> visible = new ArrayList<>(source.size());
        for (Object item : source) {
            Account a = extractAccount(item, converter);
            if (a == null || a.equals(active) || !hidden.contains(hashAccount(a))) {
                visible.add(item);
            }
        }
        if (visible.isEmpty() && !source.isEmpty()) {
            visible.add(source.get(0));
        }
        return visible;
    }

    static Account extractAccount(Object value, Object converter) {
        if (value instanceof Account) return (Account) value;
        if (value == null) return null;
        if (converter instanceof Adapter) {
            Adapter ad = (Adapter) converter;
            return makeSyntheticAccount(ad.id(value), ad.email(value));
        }
        if (converter != null) {
            try {
                Method[] methods = resolveConverterStringMethods(converter.getClass());
                String foundEmail = null;
                String foundId = null;
                for (Method m : methods) {
                    Object res = m.invoke(converter, value);
                    if (res instanceof String) {
                        String s = ((String) res).trim();
                        if (s.isEmpty()) continue;
                        if (s.indexOf('@') > 0 && s.indexOf(' ') < 0) {
                            if (foundEmail == null) foundEmail = s;
                        } else if (foundId == null) {
                            foundId = s;
                        }
                    }
                }
                if (foundEmail != null) {
                    return makeSyntheticAccount(foundId != null ? foundId : foundEmail, foundEmail);
                }
            } catch (Throwable ignored) {
            }
        }
        return null;
    }

    private static Account makeSyntheticAccount(String id, String email) {
        if (email == null || email.isEmpty()) return null;
        String safeId = (id == null || id.isEmpty()) ? email : id;
        return new Account(email, "onegoogle:" + safeId);
    }

    private static Method[] resolveConverterStringMethods(Class<?> cls) {
        Method[] cached = CONVERTER_METHODS.get(cls);
        if (cached != null) return cached;
        List<Method> list = new ArrayList<>();
        for (Method m : cls.getMethods()) {
            if (m.getParameterTypes().length == 1
                    && m.getParameterTypes()[0] == Object.class
                    && m.getReturnType() == String.class) {
                list.add(m);
            }
        }
        Method[] arr = list.toArray(new Method[0]);
        CONVERTER_METHODS.put(cls, arr);
        return arr;
    }

    static String hashAccount(Account account) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] digest = md.digest((account.type + "\u0000" + account.name).getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder(digest.length * 2);
            for (byte b : digest) {
                sb.append(String.format(Locale.ROOT, "%02x", b & 0xff));
            }
            return sb.toString();
        } catch (Exception e) {
            return account.type + ":" + account.name;
        }
    }

    public static void showDialog(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        GmailSettings.init(activity);
        boolean vi = GmailI18n.isVietnamese();
        List<Account> snapshot = new ArrayList<>(observedAccounts);
        if (snapshot.isEmpty()) {
            new AlertDialog.Builder(activity)
                    .setTitle(vi ? "Ẩn/hiện tài khoản chuyển đổi" : "Account switcher visibility")
                    .setMessage(vi
                            ? "Hãy mở Hộp thư và chạm vào ảnh đại diện tài khoản một lần trước, sau đó quay lại đây. Không tài khoản nào bị xóa."
                            : "Open the inbox and tap the account switcher once first, then return here. No accounts are removed.")
                    .setPositiveButton(android.R.string.ok, null)
                    .show();
            return;
        }
        Account active = observedActive;
        Set<String> draft = getHiddenSet(activity);
        String[] labels = new String[snapshot.size()];
        boolean[] checked = new boolean[snapshot.size()];
        for (int i = 0; i < snapshot.size(); i++) {
            Account a = snapshot.get(i);
            boolean isCur = a.equals(active);
            labels[i] = a.name + (isCur ? (vi ? " (đang dùng)" : " (current)") : "");
            checked[i] = isCur || !draft.contains(hashAccount(a));
        }
        AlertDialog dialog = new AlertDialog.Builder(activity)
                .setTitle(vi ? "Tài khoản hiển thị trong menu" : "Accounts shown in switcher")
                .setMultiChoiceItems(labels, checked, (d, idx, enabled) -> {
                    Account a = snapshot.get(idx);
                    if (!enabled && a.equals(active)) {
                        ((AlertDialog) d).getListView().setItemChecked(idx, true);
                        Toast.makeText(activity,
                                vi ? "Hãy chuyển sang tài khoản khác trước khi ẩn tài khoản này."
                                        : "Switch to another account before hiding this one.",
                                Toast.LENGTH_SHORT).show();
                        return;
                    }
                    if (enabled) draft.remove(hashAccount(a));
                    else draft.add(hashAccount(a));
                })
                .setNegativeButton(android.R.string.cancel, null)
                .setNeutralButton(vi ? "Hiện tất cả" : "Show all", (d, w) -> saveAndRefresh(activity, new HashSet<>()))
                .setPositiveButton(vi ? "Áp dụng" : "Apply", (d, w) -> {
                    if (active != null) draft.remove(hashAccount(active));
                    saveAndRefresh(activity, draft);
                })
                .create();
        dialog.show();
    }

    private static void saveAndRefresh(Activity activity, Set<String> hidden) {
        SharedPreferences prefs = activity.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        prefs.edit()
                .putStringSet(KEY_HIDDEN, new HashSet<>(hidden))
                .putLong(KEY_REVISION, prefs.getLong(KEY_REVISION, 0L) + 1L)
                .apply();
        boolean vi = GmailI18n.isVietnamese();
        Toast.makeText(activity,
                vi ? "Đã lưu. Đồng bộ thư và thông báo vẫn hoạt động bình thường."
                        : "Saved. Mail sync and notifications stay active.",
                Toast.LENGTH_SHORT).show();
        if (!activity.isFinishing() && !activity.isDestroyed()) {
            activity.getWindow().getDecorView().post(() -> {
                if (!activity.isFinishing() && !activity.isDestroyed()) {
                    activity.recreate();
                }
            });
        }
    }
}
