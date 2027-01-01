/*
 * Copyright (C) 2026 toidicakhia
 *
 * This file is part of morphe-app-patches.
 *
 * morphe-app-patches is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * morphe-app-patches is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with morphe-app-patches.  If not, see <https://www.gnu.org/licenses/>.
 */
package me.toidicakhia.extension.locket.account;

import android.app.Activity;
import android.text.InputType;
import android.text.InputFilter;
import android.widget.EditText;
import android.content.Context;
import android.content.Intent;
import android.os.Handler;
import android.os.Looper;
import android.os.Process;
import android.util.Log;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;
import kotlin.jvm.functions.Function1;
import me.toidicakhia.extension.locket.LocketSettings;
import me.toidicakhia.extension.locket.LocketStrings;
import me.toidicakhia.extension.locket.debug.LocketLogger;
import me.toidicakhia.extension.locket.extra.LocketExtraEntry;
import me.toidicakhia.extension.locket.friends.LocketUsernameLookup;
import me.toidicakhia.extension.locket.settings.LocketPreferences;
import me.toidicakhia.extension.locket.ui.LocketModal;
import me.toidicakhia.extension.locket.ui.LocketUiKit;
import me.toidicakhia.extension.shared.reflect.Reflect;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/** Accounts screen in Locket Extra and the Danger Zone, and the start-up step that puts the chosen account in place. */
public final class LocketAccounts {
    private static final String TAG = "LocketAccounts";
    private static final long TOKEN_TIMEOUT_SECONDS = 6L;
    private static final String WIDGET_FRIENDS = "widgetFriends";
    /** Held while the index is read, changed and saved; never during a network call. */
    private static final Object INDEX_LOCK = new Object();
    private static boolean busy;

    private LocketAccounts() {}

    /** Hook: application attachBaseContext, before any provider, login or database is opened. */
    public static void onAttach(Context base) {
        try {
            // A direct file check only: the app's preferences must not be loaded before the switch.
            LocketAccountFiles files = new LocketAccountFiles(new File(base.getApplicationInfo().dataDir));
            if (files.hasPending() && files.applyPending(friends -> {
                if (!LocketPreferences.getForWrite(base).edit()
                        .putString(LocketSettings.WIDGET_FRIEND_IDS.key(), friends)
                        .putBoolean(LocketSettings.WIDGET_FRIENDS_CHANGED.key(), true)
                        .commit()) {
                    throw new IllegalStateException("Could not restore widget friends");
                }
            })) {
                Log.i(TAG, "Account switched");
            }
        } catch (Throwable error) {
            Log.e(TAG, "Account switch could not finish; it is retried at the next start", error);
        }
    }

    private static LocketAccountFiles files(Context context) {
        return new LocketAccountFiles(new File(context.getApplicationInfo().dataDir));
    }

    public static void showManager(Activity activity) {
        if (!LocketUiKit.isActivityAlive(activity)) {
            return;
        }
        new Thread(() -> {
            JSONObject index = null;
            try {
                index = refreshActive(files(activity));
            } catch (Throwable error) {
                LocketLogger.w(TAG, "Could not read accounts", error);
            }
            JSONObject loaded = index;
            onMain(() -> {
                if (loaded == null) {
                    LocketUiKit.toast(activity, LocketStrings.t("locket.account_failed"));
                } else {
                    show(activity, loaded);
                }
            });
        }, "locket-accounts").start();
    }

    /** Hook: the row above "Delete account" in the Danger Zone of Locket's own menu. */
    public static boolean showMenuRow() {
        return LocketSettings.ACCOUNT_MENU_ROW.isActive();
    }

    public static String menuTitle() {
        return LocketStrings.t("locket.account_menu_row");
    }

    public static Function1<Object, Object> menuAction() {
        return ignored -> {
            Activity activity = LocketExtraEntry.getResumedActivity();
            if (activity != null) {
                showManager(activity);
            }
            return null;
        };
    }

    /** Saved accounts with a login, other than the open one. The callback runs on the main thread. */
    static void loadSavedLogins(Activity activity, Consumer<List<JSONObject>> callback) {
        new Thread(() -> {
            try {
                List<JSONObject> saved = savedLogins(files(activity).index());
                onMain(() -> callback.accept(saved));
            } catch (Throwable error) {
                LocketLogger.w(TAG, "Could not read accounts", error);
            }
        }, "locket-accounts-saved").start();
    }

    /** Non-secret local account metadata; session files and credentials never enter an export. */
    public static JSONObject exportMetadata(Context context) throws Exception {
        return redactMetadata(new JSONObject(refreshActive(files(context)).toString()));
    }

    static JSONObject redactMetadata(JSONObject index) throws JSONException {
        if (index == null) return new JSONObject();
        JSONObject copy = new JSONObject(index.toString());
        for (java.util.Iterator<String> keys = copy.keys(); keys.hasNext();) {
            String key = keys.next();
            String normalized = key.toLowerCase(java.util.Locale.ROOT);
            if (normalized.contains("token") || normalized.contains("secret")
                    || normalized.contains("password") || normalized.contains("credential")
                    || normalized.contains("session")) {
                keys.remove();
            } else if (copy.opt(key) instanceof JSONObject) {
                copy.put(key, redactMetadata(copy.getJSONObject(key)));
            } else if (copy.opt(key) instanceof JSONArray) {
                copy.put(key, redactMetadata(copy.getJSONArray(key)));
            }
        }
        return copy;
    }

    private static JSONArray redactMetadata(JSONArray values) throws JSONException {
        JSONArray copy = new JSONArray();
        for (int i = 0; i < values.length(); i++) {
            Object value = values.get(i);
            copy.put(value instanceof JSONObject ? redactMetadata((JSONObject) value)
                    : value instanceof JSONArray ? redactMetadata((JSONArray) value) : value);
        }
        return copy;
    }

    static List<JSONObject> savedLogins(JSONObject index) {
        List<JSONObject> saved = new ArrayList<>();
        JSONArray accounts = index.optJSONArray("accounts");
        for (int i = 0; accounts != null && i < accounts.length(); i++) {
            JSONObject entry = accounts.optJSONObject(i);
            if (entry != null && !entry.optString("uid").isEmpty()
                    && !entry.optString("id").equals(index.optString("active"))) {
                saved.add(entry);
            }
        }
        return saved;
    }

    /** Adds the signed-in account on first use and keeps its name up to date. */
    private static JSONObject refreshActive(LocketAccountFiles files) throws Exception {
        String uid = LocketUsernameLookup.signedInUid();
        String id;
        synchronized (INDEX_LOCK) {
            JSONObject index = files.index();
            JSONObject entry = find(index, index.optString("active"));
            if (entry == null) {
                entry = add(index);
                index.put("active", entry.getString("id"));
            }
            id = entry.getString("id");
            boolean signedOut = uid == null || uid.isEmpty();
            boolean known = !signedOut && uid.equals(entry.optString("uid")) && !entry.optString("name").isEmpty();
            if (!known) {
                entry.put("uid", signedOut ? "" : uid).put("name", "").put("username", "");
            }
            files.saveIndex(index);
            if (signedOut || known) {
                return index;
            }
        }
        JSONObject response = null;
        try {
            response = LocketUsernameLookup.callFunction("fetchUserV2",
                    new JSONObject().put("data", new JSONObject().put("user_uid", uid)).toString());
        } catch (Exception error) {
            // The UID is enough to tell accounts apart; the name is looked up again next time.
            LocketLogger.w(TAG, "Account name unavailable", error);
        }
        JSONObject result = response == null ? null : response.optJSONObject("result");
        JSONObject user = result == null ? null : result.optJSONObject("data");
        synchronized (INDEX_LOCK) {
            // Accounts may have been removed or renamed during the lookup.
            JSONObject index = files.index();
            JSONObject entry = find(index, id);
            if (user != null && entry != null && uid.equals(entry.optString("uid"))) {
                // The server can answer with no name and a made-up number as the username.
                String name = (user.optString("first_name") + " " + user.optString("last_name")).trim();
                entry.put("name", name).put("username", name.isEmpty() ? "" : user.optString("username"));
                files.saveIndex(index);
            }
            return index;
        }
    }

    static JSONObject find(JSONObject index, String id) {
        JSONArray accounts = index.optJSONArray("accounts");
        for (int i = 0; accounts != null && i < accounts.length(); i++) {
            JSONObject entry = accounts.optJSONObject(i);
            if (entry != null && id.equals(entry.optString("id"))) {
                return entry;
            }
        }
        return null;
    }

    static JSONObject add(JSONObject index) throws JSONException {
        long next = System.currentTimeMillis();
        while (find(index, "a" + next) != null) {
            next++;
        }
        JSONObject entry = new JSONObject().put("id", "a" + next).put("uid", "").put("name", "")
                .put("username", "");
        index.getJSONArray("accounts").put(entry);
        return entry;
    }

    /** A saved slot nobody is signed in to, or a new one, so cancelled sign-ups do not pile up. */
    static JSONObject unused(JSONObject index) throws JSONException {
        JSONArray accounts = index.getJSONArray("accounts");
        for (int i = 0; i < accounts.length(); i++) {
            JSONObject entry = accounts.getJSONObject(i);
            if (entry.optString("uid").isEmpty() && entry.optString("nickname").isEmpty()
                    && !entry.optString("id").equals(index.optString("active"))) {
                return entry;
            }
        }
        return add(index);
    }

    static void remove(JSONObject index, String id) throws JSONException {
        JSONArray kept = new JSONArray();
        JSONArray accounts = index.getJSONArray("accounts");
        for (int i = 0; i < accounts.length(); i++) {
            if (!id.equals(accounts.getJSONObject(i).optString("id"))) {
                kept.put(accounts.getJSONObject(i));
            }
        }
        index.put("accounts", kept);
    }

    static String label(JSONObject entry) {
        String nickname = entry.optString("nickname");
        if (!nickname.isEmpty()) {
            return nickname;
        }
        String name = entry.optString("name");
        String username = entry.optString("username");
        if (name.isEmpty()) {
            return entry.optString("uid").isEmpty()
                    ? LocketStrings.t("locket.account_signed_out") : "UID:" + entry.optString("uid");
        }
        return username.isEmpty() ? name : name + "  @" + username;
    }

    private static void show(Activity activity, JSONObject index) {
        String active = index.optString("active");
        LocketModal modal = new LocketModal(activity, "locket.accounts", null);
        JSONArray accounts = index.optJSONArray("accounts");
        for (int i = 0; accounts != null && i < accounts.length(); i++) {
            JSONObject entry = accounts.optJSONObject(i);
            if (entry == null) continue;
            boolean selected = active.equals(entry.optString("id"));
            modal.addChoice(label(entry), selected, () -> {
                if (selected) rename(activity, entry);
                else showAccount(activity, entry);
            });
        }
        modal.addChoice("locket.account_log_in", () -> confirmAdd(activity, LocketAccountWelcome.START_LOG_IN));
        modal.addChoice("locket.account_register", () -> confirmAdd(activity, LocketAccountWelcome.START_REGISTER));
        modal.addAction("locket.cancel", LocketUiKit.BUTTON_TEXT_SECONDARY, null);
        modal.show();
    }

    private static void showAccount(Activity activity, JSONObject entry) {
        String id = entry.optString("id");
        LocketModal modal = new LocketModal(activity, label(entry), null);
        modal.addAction("locket.account_switch", LocketUiKit.BUTTON_PRIMARY, () -> confirmSwitch(activity, id));
        modal.addAction("locket.account_rename", LocketUiKit.BUTTON_OUTLINED, () -> rename(activity, entry));
        modal.addAction("locket.account_remove", LocketUiKit.BUTTON_DANGER,
                () -> confirmRemove(activity, id, label(entry)));
        modal.addAction("locket.cancel", LocketUiKit.BUTTON_TEXT_SECONDARY, null);
        modal.show();
    }

    /** A label for this list only; an empty one brings back the Locket name. */
    private static void rename(Activity activity, JSONObject entry) {
        LocketModal modal = new LocketModal(activity, "locket.account_rename", label(entry));
        EditText input = LocketUiKit.createTextField(activity, "locket.account_rename_hint",
                entry.optString("nickname"), InputType.TYPE_CLASS_TEXT);
        input.setSingleLine(true);
        input.setFilters(new InputFilter[] {new InputFilter.LengthFilter(40)});
        modal.body().addView(input);
        modal.addAction("locket.done", LocketUiKit.BUTTON_PRIMARY, () -> {
            String nickname = input.getText().toString().trim();
            new Thread(() -> {
                try {
                    LocketAccountFiles files = files(activity);
                    synchronized (INDEX_LOCK) {
                        JSONObject index = files.index();
                        JSONObject saved = find(index, entry.optString("id"));
                        if (saved != null) {
                            saved.put("nickname", nickname);
                            files.saveIndex(index);
                        }
                    }
                    onMain(() -> showManager(activity));
                } catch (Throwable error) {
                    LocketLogger.w(TAG, "Could not rename the account", error);
                }
            }, "locket-account-rename").start();
        });
        modal.addAction("locket.cancel", LocketUiKit.BUTTON_TEXT_SECONDARY, null);
        modal.show();
    }

    private static void confirmAdd(Activity activity, String start) {
        boolean logIn = LocketAccountWelcome.START_LOG_IN.equals(start);
        LocketUiKit.showConfirmDialog(activity,
                LocketStrings.t(logIn ? "locket.account_log_in" : "locket.account_register"),
                LocketStrings.t(logIn ? "locket.account_log_in_note" : "locket.account_register_note"),
                LocketStrings.t("locket.account_continue"), false, () -> switchTo(activity, null, start));
    }

    static void confirmSwitch(Activity activity, String id) {
        LocketUiKit.showConfirmDialog(activity, LocketStrings.t("locket.account_switch"),
                LocketStrings.t("locket.account_switch_note"), LocketStrings.t("locket.account_switch"), false,
                () -> switchTo(activity, id, null));
    }

    private static void confirmRemove(Activity activity, String id, String label) {
        LocketUiKit.showConfirmDialog(activity, LocketStrings.t("locket.account_remove"),
                LocketStrings.t("locket.account_remove_note", label), LocketStrings.t("locket.account_remove"), true,
                () -> new Thread(() -> {
                    boolean removed = false;
                    try {
                        LocketAccountFiles files = files(activity);
                        synchronized (INDEX_LOCK) {
                            files.delete(id);
                            JSONObject index = files.index();
                            remove(index, id);
                            files.saveIndex(index);
                        }
                        removed = true;
                    } catch (Throwable error) {
                        LocketLogger.w(TAG, "Could not remove the account", error);
                    }
                    String text = LocketStrings.t(removed ? "locket.account_removed" : "locket.account_failed");
                    onMain(() -> LocketUiKit.toast(activity, text));
                }, "locket-account-remove").start());
    }

    /** {@code id} null adds an empty account; {@code start} is the Locket flow it then opens. */
    private static void switchTo(Activity activity, String id, String start) {
        if (busy) {
            return;
        }
        busy = true;
        LocketUiKit.toast(activity, LocketStrings.t("locket.account_switching"));
        LocketPreferences.flush(activity);
        new Thread(() -> {
            try {
                // The push token belongs to this login: without it only the active account notifies.
                dropPushToken();
                LocketAccountFiles files = files(activity);
                synchronized (INDEX_LOCK) {
                    JSONObject index = files.index();
                    JSONObject target = id == null ? unused(index) : find(index, id);
                    if (target == null) {
                        throw new IllegalStateException("Account no longer exists");
                    }
                    String friends = swapWidgetFriends(find(index, index.getString("active")), target,
                            LocketSettings.WIDGET_FRIEND_IDS.get());
                    files.saveIndex(index);
                    files.requestSwitch(index.getString("active"), target.getString("id"), friends);
                }
                onMain(() -> restart(activity, start));
            } catch (Throwable error) {
                LocketLogger.w(TAG, "Could not switch accounts", error);
                onMain(() -> {
                    busy = false;
                    LocketUiKit.toast(activity, LocketStrings.t("locket.account_failed"));
                });
            }
        }, "locket-account-switch").start();
    }

    /** The settings are shared by every account, but the chosen widget friends belong to one of them. */
    static String swapWidgetFriends(JSONObject from, JSONObject target, String current) throws JSONException {
        if (from != null) {
            from.put(WIDGET_FRIENDS, current);
        }
        return target.optString(WIDGET_FRIENDS);
    }

    /** FirebaseMessaging: d() = getInstance, b() = deleteToken. Offline, the token expires later. */
    private static void dropPushToken() {
        try {
            Class<?> type = Reflect.loadClass("com.google.firebase.messaging.FirebaseMessaging");
            Object task = Reflect.method(type, "b").invoke(Reflect.method(type, "d").invoke(null));
            Class<?> taskType = Reflect.loadClass("com.google.android.gms.tasks.Task");
            Reflect.method(Reflect.loadClass("com.google.android.gms.tasks.Tasks"), "await", taskType, long.class, TimeUnit.class)
                    .invoke(null, task, TOKEN_TIMEOUT_SECONDS, TimeUnit.SECONDS);
        } catch (Throwable error) {
            LocketLogger.w(TAG, "Push token of the previous account was not removed", error);
        }
    }

    private static void restart(Activity activity, String start) {
        Intent launch = activity.getPackageManager().getLaunchIntentForPackage(activity.getPackageName());
        if (launch != null) {
            if (start != null) {
                launch.putExtra(LocketAccountWelcome.EXTRA_START, start);
            }
            activity.startActivity(launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK));
        }
        LocketLogger.flushQuietly(500L);
        activity.finishAffinity();
        Process.killProcess(Process.myPid());
    }

    private static void onMain(Runnable action) {
        new Handler(Looper.getMainLooper()).post(action);
    }
}
