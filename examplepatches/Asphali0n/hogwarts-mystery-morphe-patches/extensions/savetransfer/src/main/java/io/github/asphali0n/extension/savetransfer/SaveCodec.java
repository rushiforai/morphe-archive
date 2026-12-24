package io.github.asphali0n.extension.savetransfer;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/** The .hmsave file: the game's default preferences, with their types, as JSON. No Android dependency. */
public final class SaveCodec {
    static final String FORMAT = "hogwarts-mystery-save";
    static final int VERSION = 1;
    static final String GAME = "com.tinyco.potter";
    /** The key the game sends (hashed) to its server to find the guest account. */
    static final String ID_KEY = "identifier";
    /** Tied to one phone: the game recreates them. */
    private static final String[] DEVICE_KEYS = {"push_token", "android_identifiers"};

    private SaveCodec() {}

    static String encode(Map<String, ?> prefs, String gameVersion, long createdMillis) throws IOException {
        requireAccount(prefs);
        try {
            JSONObject out = new JSONObject();
            for (Map.Entry<String, ?> e : new TreeMap<String, Object>(prefs).entrySet()) {
                if (!isDeviceKey(e.getKey()) && e.getValue() != null) out.put(e.getKey(), pack(e.getValue()));
            }
            JSONObject root = new JSONObject();
            root.put("format", FORMAT);
            root.put("version", VERSION);
            root.put("package", GAME);
            root.put("game_version", gameVersion == null ? "" : gameVersion);
            root.put("created", createdMillis);
            root.put("prefs", out);
            return root.toString(1);
        } catch (JSONException e) {
            throw new IOException("Écriture de la sauvegarde impossible", e);
        }
    }

    static Map<String, Object> decode(String text) throws IOException {
        try {
            JSONObject root = new JSONObject(text);
            if (!FORMAT.equals(root.optString("format")) || !GAME.equals(root.optString("package"))) {
                throw new IOException("Ce fichier n'est pas une sauvegarde de cet outil.");
            }
            if (root.getInt("version") != VERSION) {
                throw new IOException("Sauvegarde créée par une version plus récente de l'outil.");
            }
            JSONObject in = root.getJSONObject("prefs");
            Map<String, Object> prefs = new HashMap<String, Object>();
            for (Iterator<?> it = in.keys(); it.hasNext(); ) {
                String key = (String) it.next();
                if (!isDeviceKey(key)) prefs.put(key, unpack(in.getJSONObject(key)));
            }
            requireAccount(prefs);
            return prefs;
        } catch (JSONException e) {
            throw new IOException("Fichier illisible ou incomplet.", e);
        } catch (NumberFormatException e) {
            throw new IOException("Fichier illisible ou incomplet.", e);
        }
    }

    static void requireAccount(Map<String, ?> prefs) throws IOException {
        Object id = prefs.get(ID_KEY);
        if (!(id instanceof String) || ((String) id).isEmpty()) {
            throw new IOException("Aucune partie trouvée. Lance le jeu une fois jusqu'à ta partie, puis réessaie.");
        }
    }

    /** Short code to tell two accounts apart without showing the key itself. */
    static String accountCode(Map<String, ?> prefs) throws IOException {
        requireAccount(prefs);
        try {
            byte[] d = MessageDigest.getInstance("SHA-256")
                    .digest(("hmsave:" + prefs.get(ID_KEY)).getBytes(StandardCharsets.UTF_8));
            return String.format("%02X%02X-%02X%02X", d[0], d[1], d[2], d[3]);
        } catch (java.security.NoSuchAlgorithmException e) {
            throw new IOException(e);
        }
    }

    private static boolean isDeviceKey(String key) {
        for (String k : DEVICE_KEYS) if (k.equals(key)) return true;
        return false;
    }

    private static JSONObject pack(Object v) throws JSONException, IOException {
        JSONObject o = new JSONObject();
        if (v instanceof String) return o.put("t", "string").put("v", v);
        if (v instanceof Integer) return o.put("t", "int").put("v", v.toString());
        if (v instanceof Long) return o.put("t", "long").put("v", v.toString());
        if (v instanceof Float) return o.put("t", "float").put("v", v.toString());
        if (v instanceof Boolean) return o.put("t", "boolean").put("v", v.toString());
        if (v instanceof Set) {
            JSONArray a = new JSONArray();
            for (Object s : (Set<?>) v) a.put(s);
            return o.put("t", "set").put("v", a);
        }
        throw new IOException("Type de donnée inattendu : " + v.getClass().getName());
    }

    private static Object unpack(JSONObject o) throws JSONException, IOException {
        String t = o.getString("t");
        if (t.equals("string")) return o.getString("v");
        if (t.equals("int")) return Integer.valueOf(o.getString("v"));
        if (t.equals("long")) return Long.valueOf(o.getString("v"));
        if (t.equals("float")) return Float.valueOf(o.getString("v"));
        if (t.equals("boolean")) return Boolean.valueOf(o.getString("v"));
        if (t.equals("set")) {
            JSONArray a = o.getJSONArray("v");
            Set<String> s = new HashSet<String>();
            for (int i = 0; i < a.length(); i++) s.add(a.getString(i));
            return s;
        }
        throw new IOException("Type de donnée inconnu : " + t);
    }
}
