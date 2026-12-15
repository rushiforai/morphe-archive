package oto.sources;

import android.content.Context;
import android.security.keystore.KeyGenParameterSpec;
import android.security.keystore.KeyProperties;
import android.util.Base64;
import java.nio.charset.StandardCharsets;
import java.security.KeyStore;
import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;
import org.json.JSONObject;

final class SpotifyCredentials {
    private static final String ALIAS = "oto.canvas.spotify.v1";
    private static final String PREF = "canvas_spotify_credentials";
    final String accessToken;
    final String clientToken;

    SpotifyCredentials(String accessToken, String clientToken) {
        this.accessToken = accessToken;
        this.clientToken = clientToken;
    }

    static boolean configured(Context context) {
        return TrackSources.preferences(context).contains(PREF);
    }

    static void clear(Context context) {
        TrackSources.preferences(context).edit().remove(PREF).apply();
    }

    static SpotifyCredentials load(Context context) throws Exception {
        String encoded = TrackSources.preferences(context).getString(PREF, "");
        if (encoded.isEmpty()) return null;
        byte[] data = Base64.decode(encoded, Base64.NO_WRAP);
        Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
        cipher.init(Cipher.DECRYPT_MODE, key(), new GCMParameterSpec(128, data, 0, 12));
        JSONObject json = new JSONObject(new String(cipher.doFinal(data, 12, data.length - 12), StandardCharsets.UTF_8));
        return new SpotifyCredentials(json.getString("accessToken"), json.getString("clientToken"));
    }

    void save(Context context) throws Exception {
        Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
        cipher.init(Cipher.ENCRYPT_MODE, key());
        byte[] iv = cipher.getIV();
        if (iv.length != 12) throw new IllegalStateException("Unexpected Spotify encryption IV");
        byte[] clear = new JSONObject().put("accessToken", accessToken).put("clientToken", clientToken)
                .toString().getBytes(StandardCharsets.UTF_8);
        byte[] encrypted = cipher.doFinal(clear);
        byte[] data = new byte[iv.length + encrypted.length];
        System.arraycopy(iv, 0, data, 0, iv.length);
        System.arraycopy(encrypted, 0, data, iv.length, encrypted.length);
        if (!TrackSources.preferences(context).edit().putString(PREF, Base64.encodeToString(data, Base64.NO_WRAP)).commit()) {
            throw new IllegalStateException("Unable to save Spotify tokens");
        }
    }

    private static synchronized SecretKey key() throws Exception {
        KeyStore android = KeyStore.getInstance("AndroidKeyStore");
        android.load(null);
        SecretKey existing = (SecretKey) android.getKey(ALIAS, null);
        if (existing != null) return existing;
        KeyGenerator generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore");
        generator.init(new KeyGenParameterSpec.Builder(ALIAS, KeyProperties.PURPOSE_ENCRYPT | KeyProperties.PURPOSE_DECRYPT)
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM).setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE).build());
        return generator.generateKey();
    }
}
