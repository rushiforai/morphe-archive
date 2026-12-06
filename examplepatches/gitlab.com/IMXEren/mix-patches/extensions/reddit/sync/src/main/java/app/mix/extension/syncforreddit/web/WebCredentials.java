/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */
package app.mix.extension.syncforreddit.web;

import android.content.Context;
import android.util.AtomicFile;
import android.util.Log;

import org.json.JSONObject;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.util.Locale;

import app.mix.extension.syncforreddit.CurrentAccount;
import app.mix.extension.syncforreddit.security.EncryptedJsonStore;
import app.morphe.extension.shared.Utils;

final class WebCredentials {
    private static final String TAG = "MixWebSession";
    private static final String FILE = "reddit-web-login.enc";
    private static final byte[] AAD = "mix-reddit-web-login:v1".getBytes(StandardCharsets.UTF_8);
    private static final String SESSIONS_FILE = "reddit-web-sessions.enc";
    private static final byte[] SESSIONS_AAD = "mix-reddit-web-sessions:v1".getBytes(StandardCharsets.UTF_8);

    static final class Entry {
        final String username;
        final String password;
        final String totp;
        final boolean armed;
        /** The sign-in revision whose login page wasn't recognised, or 0. */
        final int failedRevision;
        /** Reddit refused these credentials. Cleared only by saving new ones or a successful sign-in. */
        final boolean credentialsRejected;

        Entry(JSONObject data) {
            username = data.optString("username", "");
            password = data.optString("password", "");
            totp = data.optString("totp", "");
            armed = data.optBoolean("armed", false);
            failedRevision = data.optInt("failedRevision", 0);
            credentialsRejected = data.optBoolean("credentialsRejected", false);
        }
    }

    private WebCredentials() {
    }

    static String currentAccount() {
        return CurrentAccount.name();
    }

    static synchronized Entry get(String username) {
        if (username == null) return null;
        try {
            JSONObject data = read().optJSONObject(username.toLowerCase(Locale.ROOT));
            return data == null ? null : new Entry(data);
        } catch (Exception error) {
            Log.w(TAG, "encrypted web-login store unavailable: " + error.getClass().getSimpleName());
            return null;
        }
    }

    static synchronized boolean save(String username, String password, String totp, boolean armed) {
        if (username == null || username.isEmpty() || password == null || password.isEmpty()) return false;
        try {
            JSONObject store = read();
            store.put(username.toLowerCase(Locale.ROOT), new JSONObject()
                    .put("username", username).put("password", password)
                    .put("totp", totp == null ? "" : totp).put("armed", armed));
            write(store);
            return true;
        } catch (Exception error) {
            Log.w(TAG, "could not encrypt web-login credentials: " + error.getClass().getSimpleName());
            return false;
        }
    }

    /** Records what holds back automatic sign-in after an attempt. (0, false) clears both. */
    static synchronized void recordAttempt(String username, int failedRevision, boolean credentialsRejected) {
        if (username == null) return;
        try {
            JSONObject store = read();
            JSONObject data = store.optJSONObject(username.toLowerCase(Locale.ROOT));
            if (data == null || data.optInt("failedRevision", 0) == failedRevision
                    && data.optBoolean("credentialsRejected", false) == credentialsRejected) return;
            if (failedRevision == 0) data.remove("failedRevision");
            else data.put("failedRevision", failedRevision);
            if (credentialsRejected) data.put("credentialsRejected", true);
            else data.remove("credentialsRejected");
            write(store);
        } catch (Exception error) {
            Log.w(TAG, "could not record web-login attempt: " + error.getClass().getSimpleName());
        }
    }

    /** Turns automatic sign-in back on with the saved credentials, keeping what holds it back. */
    static synchronized void arm(String username) {
        update(username, true, false);
    }

    static synchronized void disarm(String username) {
        update(username, false, false);
    }

    static synchronized void forget(String username) {
        update(username, false, true);
    }

    private static void update(String username, boolean armed, boolean remove) {
        if (username == null) return;
        try {
            JSONObject store = read();
            String key = username.toLowerCase(Locale.ROOT);
            JSONObject data = store.optJSONObject(key);
            if (data == null) return;
            if (remove) store.remove(key);
            else data.put("armed", armed);
            if (store.length() == 0) file().delete();
            else write(store);
        } catch (Exception error) {
            Log.w(TAG, "could not update encrypted web-login store: " + error.getClass().getSimpleName());
        }
    }

    private static AtomicFile file() {
        return file(FILE);
    }

    private static AtomicFile file(String name) {
        Context context = Utils.getContext();
        return new AtomicFile(new File(context.getNoBackupFilesDir(), name));
    }

    static synchronized JSONObject readSessions() throws Exception {
        return read(SESSIONS_FILE, SESSIONS_AAD);
    }

    static synchronized void writeSessions(JSONObject data) throws Exception {
        write(SESSIONS_FILE, SESSIONS_AAD, data);
    }

    private static JSONObject read() throws Exception {
        return read(FILE, AAD);
    }

    private static JSONObject read(String name, byte[] aad) throws Exception {
        return EncryptedJsonStore.read(name, aad);
    }

    private static void write(JSONObject data) throws Exception {
        write(FILE, AAD, data);
    }

    private static void write(String name, byte[] aad, JSONObject data) throws Exception {
        EncryptedJsonStore.write(name, aad, data);
    }
}
