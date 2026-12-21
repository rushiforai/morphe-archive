package io.github.wunderwungiel.patches.eduvulcan.runtime;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Base64;
import com.google.gson.JsonArray;
import com.google.gson.JsonParser;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.KeyStore;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.spec.AlgorithmParameterSpec;
import java.util.Collection;
import java.util.HashSet;
import java.util.Set;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;

/**
 * The portal logins the owner chose to save, one per app account, with that login's web cookies. Both are encrypted
 * with a non-exportable Android Keystore key. The app can decrypt them in the background, so this does not protect
 * against a compromised device or app.
 */
final class CredentialStore {
    private static final String ALIAS = "eduvulcan_web_login";
    private static final int MAX_FAILURES = 3;

    private CredentialStore() { }

    private static SharedPreferences prefs(Context context) {
        return context.getSharedPreferences("eduvulcan_web_login", Context.MODE_PRIVATE);
    }

    /** Account identifiers are not needed in readable form. */
    private static String id(String account) {
        try {
            byte[] hash = MessageDigest.getInstance("SHA-256").digest(account.getBytes(StandardCharsets.UTF_8));
            return Base64.encodeToString(hash, 0, 12, Base64.NO_WRAP | Base64.URL_SAFE);
        } catch (NoSuchAlgorithmException impossible) {
            throw new AssertionError(impossible);
        }
    }

    /** Throws instead of saving when the Keystore is unavailable. */
    static synchronized void save(Context context, String account, String user, String password) throws Exception {
        clear(context, account);
        JsonArray login = new JsonArray();
        login.add(user);
        login.add(password);
        SecretKey key = key();
        put(context, "login." + id(account), SecretBox.seal(key != null ? key : createKey(), login.toString()));
    }

    /** @return user and password, or null when none may be used */
    static synchronized String[] load(Context context, String account) throws Exception {
        if (!usable(context, account)) return null;
        SecretKey key = key();
        if (key == null) {
            clear(context, account);
            return null;
        }
        String text;
        try {
            text = open(context, key, "login." + id(account));
        } catch (GeneralSecurityException | IllegalArgumentException ex) {
            if (ex instanceof GeneralSecurityException && !SecretBox.unreadable(ex)) throw ex;
            // Restored from a backup or damaged. Without it the app asks for the login again.
            clear(context, account);
            return null;
        }
        JsonArray login = JsonParser.parseString(text).getAsJsonArray();
        return new String[]{login.get(0).getAsString(), login.get(1).getAsString()};
    }

    /** Cookies are kept only next to a saved login and are removed with it. */
    static synchronized void saveCookies(Context context, String account, String json) throws Exception {
        SecretKey key = key();
        if (key != null && saved(context, account)) put(context, "cookies." + id(account), SecretBox.seal(key, json));
    }

    static synchronized String cookies(Context context, String account) {
        try {
            SecretKey key = key();
            String name = "cookies." + id(account);
            return key == null || !prefs(context).contains(name) ? "[]" : open(context, key, name);
        } catch (Exception ex) {
            return "[]"; // a lost session is renewed with the login
        }
    }

    static boolean saved(Context context, String account) {
        return prefs(context).contains("login." + id(account));
    }

    static boolean usable(Context context, String account) {
        return saved(context, account) && !prefs(context).getBoolean("blocked." + id(account), false);
    }

    static synchronized void clear(Context context, String account) throws Exception {
        SharedPreferences.Editor edit = prefs(context).edit();
        for (String name : new String[]{"login.", "cookies.", "failures.", "blocked.", "declined."}) edit.remove(name + id(account));
        if (!edit.commit()) throw new IllegalStateException("Login not removed");
        dropUnusedKey(context);
    }

    /** Removes everything that belongs to accounts which are no longer registered. */
    static synchronized void retain(Context context, Collection<String> accounts) throws Exception {
        Set<String> known = new HashSet<>();
        for (String account : accounts) known.add(id(account));
        SharedPreferences.Editor edit = prefs(context).edit();
        boolean removed = false;
        for (String name : prefs(context).getAll().keySet()) {
            int dot = name.indexOf('.');
            if (dot < 0 || known.contains(name.substring(dot + 1))) continue;
            edit.remove(name);
            removed = true;
        }
        if (!removed) return;
        if (!edit.commit()) throw new IllegalStateException("Login not removed");
        dropUnusedKey(context);
    }

    static boolean declined(Context context, String account) {
        return prefs(context).getBoolean("declined." + id(account), false);
    }

    static synchronized void decline(Context context, String account) {
        prefs(context).edit().putBoolean("declined." + id(account), true).commit();
    }

    /** Counted before the password is sent, so a crash cannot cause endless attempts. */
    static synchronized void beforeAttempt(Context context, String account) throws SessionException {
        if (!usable(context, account)) throw new SessionException(SessionException.Reason.LOGIN_NEEDED);
        int failures = prefs(context).getInt("failures." + id(account), 0) + 1;
        if (!prefs(context).edit().putInt("failures." + id(account), failures).putBoolean("blocked." + id(account), failures >= MAX_FAILURES).commit()) {
            throw new IllegalStateException("Login attempt not saved");
        }
    }

    static synchronized void afterAttempt(Context context, String account, PortalLogin.Outcome outcome) throws Exception {
        if (!saved(context, account)) return;
        if (outcome == PortalLogin.Outcome.UNAVAILABLE) {
            // An outage says nothing about the login, so take back what beforeAttempt counted.
            int failures = Math.max(0, prefs(context).getInt("failures." + id(account), 0) - 1);
            prefs(context).edit().putInt("failures." + id(account), failures).putBoolean("blocked." + id(account), false).commit();
        } else if (outcome == PortalLogin.Outcome.SUCCESS) {
            prefs(context).edit().remove("failures." + id(account)).remove("blocked." + id(account)).commit();
        } else if (outcome == PortalLogin.Outcome.REJECTED) {
            clear(context, account);
        } else if (outcome.needsOwner) {
            prefs(context).edit().putBoolean("blocked." + id(account), true).commit();
        }
    }

    private static void put(Context context, String name, byte[] sealed) {
        if (!prefs(context).edit().putString(name, Base64.encodeToString(sealed, Base64.NO_WRAP)).commit()) {
            throw new IllegalStateException("Login not saved");
        }
    }

    private static String open(Context context, SecretKey key, String name) throws Exception {
        return SecretBox.open(key, Base64.decode(prefs(context).getString(name, ""), Base64.NO_WRAP));
    }

    private static void dropUnusedKey(Context context) throws Exception {
        for (String name : prefs(context).getAll().keySet()) if (name.startsWith("login")) return;
        KeyStore store = keyStore();
        if (store.containsAlias(ALIAS)) store.deleteEntry(ALIAS);
    }

    private static SecretKey key() throws Exception {
        return (SecretKey) keyStore().getKey(ALIAS, null);
    }

    private static KeyStore keyStore() throws Exception {
        KeyStore store = KeyStore.getInstance("AndroidKeyStore");
        store.load(null);
        return store;
    }

    /** Reflection because the compile-time Android stubs predate the Keystore API. */
    private static SecretKey createKey() throws Exception {
        Class<?> type = Class.forName("android.security.keystore.KeyGenParameterSpec$Builder");
        Object builder = type.getConstructor(String.class, int.class).newInstance(ALIAS, 3); // encrypt and decrypt
        type.getMethod("setBlockModes", String[].class).invoke(builder, (Object) new String[]{"GCM"});
        type.getMethod("setEncryptionPaddings", String[].class).invoke(builder, (Object) new String[]{"NoPadding"});
        type.getMethod("setKeySize", int.class).invoke(builder, 256);
        Method build = type.getMethod("build");
        KeyGenerator generator = KeyGenerator.getInstance("AES", "AndroidKeyStore");
        generator.init((AlgorithmParameterSpec) build.invoke(builder));
        return generator.generateKey();
    }
}
