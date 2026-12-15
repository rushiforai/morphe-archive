package oto.lastfm;

import android.content.ContentValues;
import android.content.Context;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.security.keystore.KeyGenParameterSpec;
import android.security.keystore.KeyProperties;
import android.util.Base64;
import java.nio.charset.StandardCharsets;
import java.security.KeyStore;
import java.util.UUID;
import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;
import org.json.JSONObject;

final class AndroidStore extends SQLiteOpenHelper implements DeliveryQueue.Store {
    private static final String ALIAS = "oto.morphe.lastfm.v1";
    private final SharedPreferences preferences;

    AndroidStore(Context context) {
        super(context, context.getNoBackupFilesDir().getAbsolutePath() + "/oto-lastfm.db", null, 1);
        preferences = context.getSharedPreferences("oto_morphe_lastfm", Context.MODE_PRIVATE);
    }

    @Override public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE outbox (sequence INTEGER PRIMARY KEY AUTOINCREMENT, id TEXT UNIQUE NOT NULL, "
                + "account TEXT NOT NULL, artist TEXT NOT NULL, title TEXT NOT NULL, album TEXT, "
                + "albumArtist TEXT, duration INTEGER NOT NULL, timestamp INTEGER NOT NULL)");
        db.execSQL("CREATE INDEX outbox_account ON outbox(account, sequence)");
    }

    @Override public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        throw new IllegalStateException("Unexpected Last.fm database version");
    }

    void add(String account, Listening.Play play) {
        ContentValues values = new ContentValues();
        values.put("id", UUID.randomUUID().toString());
        values.put("account", account);
        values.put("artist", play.track.artist);
        values.put("title", play.track.title);
        values.put("album", play.track.album);
        values.put("albumArtist", play.track.albumArtist);
        values.put("duration", play.track.duration);
        values.put("timestamp", play.timestamp);
        getWritableDatabase().insertOrThrow("outbox", null, values);
    }

    @Override public DeliveryQueue.Entry first(String account) {
        String[] columns = {"id", "artist", "title", "album", "albumArtist", "duration", "timestamp"};
        try (Cursor row = getReadableDatabase().query("outbox", columns, "account = ?", new String[]{account},
                null, null, "sequence ASC", "1")) {
            if (!row.moveToFirst()) return null;
            Listening.Track track = new Listening.Track(row.getString(1), row.getString(2),
                    row.getString(3), row.getString(4), row.getLong(5));
            return new DeliveryQueue.Entry(row.getString(0), account, new Listening.Play(track, row.getLong(6)));
        }
    }

    @Override public void remove(String id) {
        getWritableDatabase().delete("outbox", "id = ?", new String[]{id});
    }

    ScrobbleOptions options() {
        ScrobbleOptions defaults = ScrobbleOptions.DEFAULT;
        return new ScrobbleOptions(preferences.getInt("minimumSeconds", defaults.minimumSeconds),
                preferences.getInt("delayPercent", defaults.delayPercent),
                preferences.getInt("delaySeconds", defaults.delaySeconds),
                preferences.getBoolean("nowPlaying", defaults.nowPlaying), preferences.getBoolean("syncFavorites", false),
                preferences.getBoolean("cleanup", false), preferences.getString("regex", ""),
                preferences.getBoolean("parseTitle", false), preferences.getBoolean("fillAlbum", false));
    }

    void setOption(String name, Object value) {
        SharedPreferences.Editor edit = preferences.edit();
        if (value instanceof Boolean) edit.putBoolean(name, (Boolean) value);
        else if (value instanceof Integer) edit.putInt(name, (Integer) value);
        else edit.putString(name, (String) value);
        edit.apply();
    }

    JSONObject load() throws Exception {
        String encrypted = preferences.getString("credentials", "");
        if (encrypted.isEmpty()) return new JSONObject();
        byte[] data = Base64.decode(encrypted, Base64.NO_WRAP);
        Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
        cipher.init(Cipher.DECRYPT_MODE, key(), new GCMParameterSpec(128, data, 0, 12));
        return new JSONObject(new String(cipher.doFinal(data, 12, data.length - 12), StandardCharsets.UTF_8));
    }

    void save(JSONObject values) throws Exception {
        Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
        cipher.init(Cipher.ENCRYPT_MODE, key());
        byte[] iv = cipher.getIV();
        if (iv.length != 12) throw new IllegalStateException("Unexpected Last.fm encryption IV");
        byte[] content = cipher.doFinal(values.toString().getBytes(StandardCharsets.UTF_8));
        byte[] data = new byte[iv.length + content.length];
        System.arraycopy(iv, 0, data, 0, iv.length);
        System.arraycopy(content, 0, data, iv.length, content.length);
        if (!preferences.edit().putString("credentials", Base64.encodeToString(data, Base64.NO_WRAP)).commit()) {
            throw new IllegalStateException("Unable to save Last.fm account");
        }
    }

    private static SecretKey key() throws Exception {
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
