package org.classicbudget.patch;

import android.content.Context;
import android.content.SharedPreferences;
import android.security.keystore.KeyGenParameterSpec;
import android.security.keystore.KeyProperties;
import java.math.BigInteger;
import java.security.KeyPairGenerator;
import java.security.KeyStore;
import java.security.PrivateKey;
import java.security.Signature;
import java.security.cert.Certificate;
import java.util.ArrayList;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.security.auth.x500.X500Principal;

/**
 * Key in the Android Keystore (not exportable) and local settings. Each owner registers their own
 * Enable Banking application with the certificate generated here; nothing is shared or embedded.
 */
final class EnableBankingStore {
    static final String ALIAS = "cb-enable-banking";
    private static final String KEYSTORE = "AndroidKeyStore";

    private EnableBankingStore() {
    }

    static SharedPreferences prefs(Context context) {
        return context.getSharedPreferences("cb-enable-banking", Context.MODE_PRIVATE);
    }

    /** Local review choices, scoped to one budget and connected account. */
    private static SharedPreferences reviewChoices(Context context) {
        return context.getSharedPreferences("cb-bank-review", Context.MODE_PRIVATE);
    }

    static java.util.Set<String> deferred(Context context, String accountKey) {
        return reviewChoices(context).getStringSet(accountKey, java.util.Collections.emptySet());
    }

    static synchronized boolean setDeferred(Context context, String accountKey, String marker, boolean defer) {
        java.util.Set<String> previous = deferred(context, accountKey);
        java.util.Set<String> next = new java.util.HashSet<>(previous);
        boolean changed = defer ? next.add(marker) : next.remove(marker);
        if (!changed) return true;
        SharedPreferences.Editor edit = reviewChoices(context).edit();
        if (next.isEmpty()) edit.remove(accountKey);
        else edit.putStringSet(accountKey, next);
        return edit.commit();
    }

    private static KeyStore keyStore() throws Exception {
        KeyStore store = KeyStore.getInstance(KEYSTORE);
        store.load(null);
        return store;
    }

    static boolean hasKey() {
        try {
            return keyStore().containsAlias(ALIAS);
        } catch (Exception unavailable) {
            return false;
        }
    }

    static void generateKey() throws Exception {
        long now = System.currentTimeMillis();
        KeyPairGenerator generator = KeyPairGenerator.getInstance(KeyProperties.KEY_ALGORITHM_RSA, KEYSTORE);
        generator.initialize(new KeyGenParameterSpec.Builder(ALIAS, KeyProperties.PURPOSE_SIGN)
            .setKeySize(4096)
            .setDigests(KeyProperties.DIGEST_SHA256)
            .setSignaturePaddings(KeyProperties.SIGNATURE_PADDING_RSA_PKCS1)
            .setCertificateSubject(new X500Principal("CN=Classic Budget Plus"))
            .setCertificateSerialNumber(BigInteger.valueOf(now))
            .setCertificateNotBefore(new Date(now - 86400000L))
            .setCertificateNotAfter(new Date(now + 5L * 366 * 86400000L))
            .build());
        generator.generateKeyPair();
    }

    static String certificatePem() throws Exception {
        Certificate certificate = keyStore().getCertificate(ALIAS);
        if (certificate == null) throw noKey();
        return EnableBankingCore.pem("CERTIFICATE", certificate.getEncoded());
    }

    private static EnableBankingCore.BankException noKey() {
        return new EnableBankingCore.BankException(PlusLang.tr("There is no key on this phone.", "Brak klucza na tym telefonie."));
    }

    static void deleteKey() throws Exception {
        keyStore().deleteEntry(ALIAS);
    }

    static EnableBankingCore.Signer signer() throws Exception {
        final PrivateKey key = (PrivateKey) keyStore().getKey(ALIAS, null);
        if (key == null) throw noKey();
        return message -> {
            Signature signature = Signature.getInstance("SHA256withRSA");
            signature.initSign(key);
            signature.update(message);
            return signature.sign();
        };
    }

    /** 0 = relay page with automatic return (default), 1 = paste https 127.0.0.1, 2 = paste http (Sandbox only). */
    static String redirect(Context context) {
        int mode = prefs(context).getInt("redirect_mode", 0);
        return EnableBankingCore.REDIRECTS.get(mode >= 0 && mode < 3 ? mode : 0);
    }

    static String appId(Context context) {
        return prefs(context).getString("app_id", "");
    }

    static EnableBankingClient client(Context context) throws Exception {
        String id = appId(context);
        if (id.isEmpty()) throw new EnableBankingCore.BankException(PlusLang.tr("First enter the application ID from the Enable Banking panel.",
            "Najpierw wpisz identyfikator aplikacji z panelu."));
        return new EnableBankingClient(id, signer());
    }

    // ---------------------------------------------------------------- connections (one session per bank)

    @SuppressWarnings("unchecked")
    static Map<String, Object> connections(Context context) {
        try {
            Object parsed = EnableBankingCore.Json.parse(prefs(context).getString("connections", "{}"));
            if (parsed instanceof Map) return (Map<String, Object>) parsed;
        } catch (EnableBankingCore.BankException ignored) {
            // corrupted local state: show none rather than crash
        }
        return new LinkedHashMap<>();
    }

    static void saveConnection(Context context, String bank, Map<String, Object> session) {
        Map<String, Object> all = connections(context);
        all.put(bank, session);
        prefs(context).edit().putString("connections", EnableBankingCore.Json.write(all)).commit();
    }

    static void removeConnection(Context context, String bank) {
        Map<String, Object> all = connections(context);
        all.remove(bank);
        prefs(context).edit().putString("connections", EnableBankingCore.Json.write(all)).commit();
    }

    @SuppressWarnings("unchecked")
    static List<Map<String, Object>> accounts(Object session) {
        List<Map<String, Object>> result = new ArrayList<>();
        if (session instanceof Map && ((Map<String, Object>) session).get("accounts") instanceof List) {
            for (Object account : (List<Object>) ((Map<String, Object>) session).get("accounts")) {
                if (account instanceof Map) result.add((Map<String, Object>) account);
            }
        }
        return result;
    }
}
