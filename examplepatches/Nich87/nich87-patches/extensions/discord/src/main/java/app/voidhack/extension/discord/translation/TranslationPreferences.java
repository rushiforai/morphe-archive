package app.voidhack.extension.discord.translation;

import android.content.Context;
import android.content.SharedPreferences;
import android.security.keystore.KeyGenParameterSpec;
import android.security.keystore.KeyProperties;
import android.util.Base64;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.KeyStore;
import java.util.Locale;

import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;

import static app.voidhack.extension.discord.translation.TranslationClient.AUTO;
import static app.voidhack.extension.discord.translation.TranslationClient.LANGUAGES;

final class TranslationPreferences {
    private static final String KEYSTORE = "AndroidKeyStore";
    private static final String KEY_ALIAS = "app.voidhack.discord.message_translation";
    private final SharedPreferences preferences;
    private final Locale locale;

    TranslationPreferences(Context context) {
        preferences = context.getSharedPreferences("voidhack_discord_translation", Context.MODE_PRIVATE);
        locale = context.getResources().getConfiguration().getLocales().get(0);
    }

    Locale locale() {
        return locale;
    }

    TranslationClient.Provider provider() {
        String saved = preferences.getString("provider", TranslationClient.Provider.DEEPL.name());
        for (TranslationClient.Provider provider : TranslationClient.Provider.values()) {
            if (provider.name().equals(saved)) return provider;
        }
        return TranslationClient.Provider.DEEPL;
    }

    void setProvider(TranslationClient.Provider provider) {
        preferences.edit().putString("provider", provider.name()).apply();
    }

    String source() {
        String source = preferences.getString("source", AUTO);
        return LANGUAGES.contains(source) ? source : AUTO;
    }

    void setSource(String source) {
        preferences.edit().putString("source", source).apply();
    }

    String target() {
        String target = preferences.getString("target", "");
        if (LANGUAGES.contains(target)) return target;
        String localLanguage = locale.getLanguage();
        if ("zh".equals(localLanguage)) {
            return "Hant".equals(locale.getScript()) || "TW".equals(locale.getCountry())
                    || "HK".equals(locale.getCountry()) || "MO".equals(locale.getCountry()) ? "zh-Hant" : "zh-Hans";
        }
        return LANGUAGES.contains(localLanguage) ? localLanguage : "en";
    }

    void setTarget(String target) {
        preferences.edit().putString("target", target).apply();
    }

    boolean deepLPro() {
        return preferences.getBoolean("deepl_pro", false);
    }

    void setDeepLPro(boolean pro) {
        preferences.edit().putBoolean("deepl_pro", pro).apply();
    }

    String server() {
        return preferences.getString("libre_server", "");
    }

    void setServer(String server) {
        if (server.equals(server())) return;
        preferences.edit().putString("libre_server", server)
                .remove(keyPreference(TranslationClient.Provider.LIBRE)).apply();
    }

    boolean hasApiKey(TranslationClient.Provider provider) {
        return preferences.contains(keyPreference(provider));
    }

    void setApiKey(TranslationClient.Provider provider, String key) throws TranslationClient.Failure {
        String preference = keyPreference(provider);
        if (key.isEmpty()) {
            preferences.edit().remove(preference).apply();
            return;
        }
        try {
            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            cipher.init(Cipher.ENCRYPT_MODE, getSecretKey(true));
            byte[] encrypted = cipher.doFinal(key.getBytes(StandardCharsets.UTF_8));
            preferences.edit().putString(preference, encode(cipher.getIV()) + "." + encode(encrypted)).apply();
        } catch (GeneralSecurityException | IOException exception) {
            throw new TranslationClient.Failure(TranslationClient.Problem.STORAGE);
        }
    }

    TranslationClient.Request request(String source, String target) throws TranslationClient.Failure {
        TranslationClient.Provider provider = provider();
        return new TranslationClient.Request(provider, source, target, apiKey(provider), server(), deepLPro());
    }

    private String apiKey(TranslationClient.Provider provider) throws TranslationClient.Failure {
        String stored = preferences.getString(keyPreference(provider), "");
        if (stored.isEmpty()) return "";
        try {
            String[] parts = stored.split("\\.", -1);
            SecretKey secret = getSecretKey(false);
            if (parts.length != 2 || secret == null) throw new GeneralSecurityException();
            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            cipher.init(Cipher.DECRYPT_MODE, secret, new GCMParameterSpec(128, Base64.decode(parts[0], Base64.NO_WRAP)));
            return new String(cipher.doFinal(Base64.decode(parts[1], Base64.NO_WRAP)), StandardCharsets.UTF_8);
        } catch (GeneralSecurityException | IOException | IllegalArgumentException exception) {
            throw new TranslationClient.Failure(TranslationClient.Problem.STORAGE);
        }
    }

    private static synchronized SecretKey getSecretKey(boolean create) throws GeneralSecurityException, IOException {
        KeyStore keyStore = KeyStore.getInstance(KEYSTORE);
        keyStore.load(null);
        SecretKey key = (SecretKey) keyStore.getKey(KEY_ALIAS, null);
        if (key != null || !create) return key;
        KeyGenerator generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, KEYSTORE);
        generator.init(new KeyGenParameterSpec.Builder(KEY_ALIAS,
                KeyProperties.PURPOSE_ENCRYPT | KeyProperties.PURPOSE_DECRYPT)
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .build());
        return generator.generateKey();
    }

    private static String keyPreference(TranslationClient.Provider provider) {
        return "key_" + provider.name();
    }

    private static String encode(byte[] data) {
        return Base64.encodeToString(data, Base64.NO_WRAP);
    }
}
