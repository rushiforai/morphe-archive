package dev.jason.gboardpatches.extension.customtheme;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.AtomicFile;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

/** File-backed custom theme library store (wmkeyboard CustomThemeStore, e8d1390f6). */
public final class CustomThemeStore {
    public static final String FILE_NAME = "custom_themes.json";
    public static final String CORRUPT_FILE_NAME = "custom_themes.json.corrupt";
    public static final String TOKEN_PREFIX = "custom_theme_store_token:";
    public static final String PREF_KEY_THEMES = "custom_themes";

    private static volatile Cache cached;
    private static final AtomicLong COUNTER = new AtomicLong();
    private static final Object LOCK = new Object();

    private CustomThemeStore() {}

    public static final class Cache {
        public final String token;
        public final List<String> themes;

        Cache(String token, List<String> themes) {
            this.token = token;
            this.themes = themes;
        }
    }

    public static boolean isToken(String value) {
        return value != null && value.startsWith(TOKEN_PREFIX);
    }

    public static String newToken() {
        return TOKEN_PREFIX + System.currentTimeMillis() + "-" + COUNTER.incrementAndGet();
    }

    public static File storeFile(Context context) {
        Context storage = context;
        try {
            if (context != null
                    && android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.N) {
                Context deviceProtected = context.createDeviceProtectedStorageContext();
                if (deviceProtected != null) {
                    storage = deviceProtected;
                }
            }
        } catch (Throwable ignored) {
            storage = context;
        }
        File dir = storage == null ? null : storage.getFilesDir();
        return dir == null ? null : new File(dir, FILE_NAME);
    }

    public static String write(Context context, String serializedJson) {
        if (context == null || serializedJson == null) {
            return null;
        }
        File file = storeFile(context);
        if (file == null) {
            return null;
        }
        List<String> parsed = parseJson(serializedJson);
        if (parsed == null) {
            parsed = Collections.singletonList(serializedJson);
        }
        String token = newToken();
        synchronized (LOCK) {
            try {
                writeAtomically(file, serializeList(parsed));
            } catch (IOException ignored) {
                return null;
            }
            cached = new Cache(token, new ArrayList<>(parsed));
        }
        return token;
    }

    public static List<String> read(Context context) {
        File file = storeFile(context);
        return readFile(file);
    }

    public static String writeThemes(Context context, SharedPreferences preferences,
            List<String> themes) {
        return writeThemes(context, preferences, PREF_KEY_THEMES, themes);
    }

    public static String writeThemes(Context context, SharedPreferences preferences,
            String prefKey, List<String> themes) {
        if (context == null) {
            return null;
        }
        List<String> safeThemes = themes == null ? new ArrayList<>() : new ArrayList<>(themes);
        File file = storeFile(context);
        if (file == null) {
            return null;
        }
        String token = newToken();
        synchronized (LOCK) {
            try {
                writeAtomically(file, serializeList(safeThemes));
            } catch (IOException ignored) {
                return null;
            }
            cached = new Cache(token, safeThemes);
            if (preferences != null && prefKey != null) {
                try {
                    preferences.edit().putString(prefKey, token).commit();
                } catch (Throwable ignored) {
                }
            }
        }
        return token;
    }

    public static List<String> readThemes(Context context, SharedPreferences preferences,
            String prefKey) {
        if (context == null) {
            return Collections.emptyList();
        }
        if (preferences != null && prefKey != null) {
            String token = null;
            try {
                token = preferences.getString(prefKey, null);
            } catch (Throwable ignored) {
            }
            if (token != null && !isToken(token)) {
                List<String> legacy = parseJson(token);
                if (legacy != null) {
                    String migratedToken = writeThemes(context, preferences, prefKey, legacy);
                    if (migratedToken != null) {
                        return legacy;
                    }
                }
            }
            Cache local = cached;
            if (local != null && token != null && token.equals(local.token)) {
                return new ArrayList<>(local.themes);
            }
            List<String> fromFile = read(context);
            if (token != null && isToken(token)) {
                cached = new Cache(token, new ArrayList<>(fromFile));
            }
            return fromFile;
        }
        return read(context);
    }

    public static List<String> readThemes(Context context, SharedPreferences preferences) {
        return readThemes(context, preferences, PREF_KEY_THEMES);
    }

    public static void migrateLegacyPreferenceIfNeeded(Context context, SharedPreferences preferences,
            String prefKey) {
        readThemes(context, preferences, prefKey);
    }

    public static void clearCache() {
        synchronized (LOCK) {
            cached = null;
        }
    }

    private static List<String> readFile(File file) {
        if (file == null || !file.isFile()) {
            return new ArrayList<>();
        }
        AtomicFile atomic = new AtomicFile(file);
        String json;
        try (BufferedInputStream input = new BufferedInputStream(atomic.openRead())) {
            byte[] buffer = new byte[8192];
            java.io.ByteArrayOutputStream output = new java.io.ByteArrayOutputStream();
            int read;
            while ((read = input.read(buffer)) >= 0) {
                if (read > 0) {
                    output.write(buffer, 0, read);
                }
            }
            json = output.toString(StandardCharsets.UTF_8.name());
        } catch (FileNotFoundException missing) {
            return new ArrayList<>();
        } catch (IOException | RuntimeException failure) {
            quarantine(file);
            return new ArrayList<>();
        }
        List<String> parsed = parseJson(json);
        if (parsed == null) {
            quarantine(file);
            return new ArrayList<>();
        }
        return new ArrayList<>(parsed);
    }

    private static void quarantine(File file) {
        try {
            File corrupt = new File(file.getParentFile(), CORRUPT_FILE_NAME);
            if (corrupt.exists()) {
                corrupt.delete();
            }
            file.renameTo(corrupt);
        } catch (Throwable ignored) {
        }
    }

    private static void writeAtomically(File file, String json) throws IOException {
        File parent = file.getParentFile();
        if (parent != null && !parent.exists()) {
            parent.mkdirs();
        }
        AtomicFile atomic = new AtomicFile(file);
        FileOutputStream stream = atomic.startWrite();
        boolean committed = false;
        try (BufferedOutputStream output = new BufferedOutputStream(stream)) {
            output.write(json.getBytes(StandardCharsets.UTF_8));
            output.flush();
            atomic.finishWrite(stream);
            committed = true;
        } catch (IOException failure) {
            atomic.failWrite(stream);
            throw failure;
        } catch (RuntimeException failure) {
            atomic.failWrite(stream);
            throw failure;
        } finally {
            if (!committed) {
                try {
                    stream.close();
                } catch (IOException ignored) {
                }
            }
        }
    }

    private static String serializeList(List<String> themes) {
        JSONArray array = new JSONArray();
        for (String theme : themes) {
            array.put(theme == null ? "" : theme);
        }
        return array.toString();
    }

    private static List<String> parseJson(String json) {
        if (json == null || json.trim().isEmpty()) {
            return new ArrayList<>();
        }
        try {
            JSONArray array = new JSONArray(json);
            List<String> result = new ArrayList<>(array.length());
            for (int i = 0; i < array.length(); i++) {
                Object value = array.opt(i);
                if (value instanceof JSONObject object) {
                    result.add(object.optString("payload", object.toString()));
                } else if (value != null && value != JSONObject.NULL) {
                    result.add(String.valueOf(value));
                }
            }
            return result;
        } catch (JSONException | RuntimeException failure) {
            return null;
        }
    }
}
