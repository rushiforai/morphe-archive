import android.content.Context;
import android.content.ContextWrapper;
import android.content.SharedPreferences;
import android.content.res.AssetManager;
import java.io.File;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.nio.file.Files;
import java.security.MessageDigest;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import org.json.JSONArray;
import org.json.JSONObject;

/** Executes the injected loader on Android. All-off must reconstruct the independent stock SHA-256. */
public final class BundleProbe {
    /** The stock bundle's SHA-256 as Hermes.kt pins it; bin/test-twitch passes it as the third argument. */
    private static String STOCK;
    private static final Map<String, Boolean> switches = new HashMap<>();
    /** The one choice that selects an edit, instead of a switch: Home's tab row, always (2) or with one tab left (1). */
    private static final String TAB_ROW = "hide_home_tabs";
    private static String tabRow = "2";
    /** The choices with edits of their own per value, and the value such a key has while it is on in [switches]. */
    private static final Map<String, String> choices = new HashMap<>();

    private static void check(boolean value, String message) {
        if (!value) throw new AssertionError(message);
    }

    private static String digest(String algorithm, byte[] bytes) throws Exception {
        StringBuilder value = new StringBuilder();
        for (byte b : MessageDigest.getInstance(algorithm).digest(bytes)) value.append(String.format("%02x", b & 255));
        return value.toString();
    }

    private static byte[] read(AssetManager assets, String name) throws Exception {
        try (java.io.InputStream input = assets.open(name)) { return input.readAllBytes(); }
    }

    /** A fresh process's load: the private copy's bytes, or the embedded asset's when it uses that. */
    private static byte[] load(Method prepare, Field prepared, Field defaults, AssetManager assets, byte[] embedded)
            throws Exception {
        prepared.set(null, null);
        defaults.set(null, false);
        String output = (String) prepare.invoke(null, assets, "assets://index.android.bundle");
        return output == null ? embedded : Files.readAllBytes(new File(output).toPath());
    }

    public static void main(String[] args) throws Exception {
        STOCK = args[2];
        File directory = new File(args[1]);
        directory.mkdirs();
        AssetManager assets = AssetManager.class.getDeclaredConstructor().newInstance();
        AssetManager.class.getMethod("addAssetPath", String.class).invoke(assets, args[0]);
        byte[] embedded = read(assets, "index.android.bundle");
        JSONObject manifest = new JSONObject(new String(read(assets, "lurk-hermes.json"), "UTF-8"));
        check(STOCK.equals(manifest.getString("sourceSha256")), "Unexpected source hash");
        JSONArray edits = manifest.getJSONArray("edits");
        JSONObject append = manifest.optJSONObject("append");
        check(edits.length() > 0, "No selected Hermes patches");
        SharedPreferences preferences = (SharedPreferences) Proxy.newProxyInstance(
            SharedPreferences.class.getClassLoader(), new Class<?>[]{SharedPreferences.class},
            (proxy, method, values) -> {
                if (method.getName().equals("getBoolean")) {
                    return switches.getOrDefault((String) values[0], (Boolean) values[1]);
                }
                if (method.getName().equals("getString")) {
                    String value = TAB_ROW.equals(values[0]) ? tabRow : choices.get(values[0]);
                    Boolean on = value == null ? null : switches.get(values[0]);
                    return on == null ? values[1] : on ? value : "0";
                }
                throw new UnsupportedOperationException(method.getName());
            });
        Context context = new ContextWrapper(null) {
            @Override public Context getApplicationContext() { return this; }
            @Override public File getCodeCacheDir() { return directory; }
            @Override public SharedPreferences getSharedPreferences(String name, int mode) { return preferences; }
        };
        Class<?> settings = Class.forName("io.github.jordanwoodson.extension.shared.settings.Settings");
        Field settingsContext = settings.getDeclaredField("context");
        settingsContext.setAccessible(true);
        settingsContext.set(null, context);
        Class<?> loader = Class.forName("io.github.jordanwoodson.extension.shared.twitch.TwitchBundle");
        loader.getMethod("init", Context.class).invoke(null, context);
        Method prepare = loader.getMethod("prepare", AssetManager.class, String.class);
        Field prepared = loader.getDeclaredField("prepared");
        prepared.setAccessible(true);
        Field defaults = loader.getDeclaredField("embedded");
        defaults.setAccessible(true);
        check(prepare.invoke(null, assets, "assets://unrelated.hbc") == null, "Unrelated bundle intercepted");

        // Patch defaults load the embedded asset as is, without a private copy, and a second load in the
        // process keeps that snapshot.
        File stale = new File(directory, "lurk-twitch.hbc");
        Files.write(stale.toPath(), new byte[]{1});
        check(prepare.invoke(null, assets, "assets://index.android.bundle") == null, "Defaults made a private copy");
        check(!stale.exists(), "Defaults left a stale private copy");
        Map<String, JSONObject> values = new HashMap<>();
        for (int i = 0; i < edits.length(); i++) {
            JSONObject edit = edits.getJSONObject(i);
            switches.put(edit.getString("key"), false);
            if (edit.has("values")) {
                values.put(edit.getString("key"), edit.getJSONObject("values"));
                choices.put(edit.getString("key"), edit.getJSONObject("values").keys().next());
            }
        }
        if (append != null) switches.put(append.getString("key"), false);
        check(prepare.invoke(null, assets, "assets://index.android.bundle") == null, "Settings changed without restart");

        // Simulate process restart; every edit off must reconstruct the independently hashed stock bundle.
        byte[] restored = load(prepare, prepared, defaults, assets, embedded);
        check(digest("SHA-256", restored).equals(STOCK), "All-off did not restore the stock bundle");
        for (String key : switches.keySet()) {
            switches.put(key, true);
            byte[] selected = load(prepare, prepared, defaults, assets, embedded);
            check(!Arrays.equals(selected, restored), "Switch had no effect: " + key);
            check(selected.length == (append != null && key.equals(append.getString("key"))
                ? embedded.length : restored.length), "Unexpected predicate/layout selection");
            byte[] content = Arrays.copyOf(selected, selected.length - 20);
            check(Arrays.equals(MessageDigest.getInstance("SHA-1").digest(content),
                Arrays.copyOfRange(selected, content.length, selected.length)), "Invalid Hermes footer: " + key);
            switches.put(key, false);
        }

        // Every value of a choice writes bytes of its own; one no edit knows leaves Twitch's.
        for (Map.Entry<String, JSONObject> choice : values.entrySet()) {
            String key = choice.getKey();
            java.util.Set<String> seen = new java.util.HashSet<>();
            switches.put(key, true);
            for (java.util.Iterator<String> names = choice.getValue().keys(); names.hasNext(); ) {
                choices.put(key, names.next());
                byte[] selected = load(prepare, prepared, defaults, assets, embedded);
                check(!Arrays.equals(selected, restored) && seen.add(digest("SHA-256", selected)), key + ": a value without its own bytes");
            }
            String first = choice.getValue().keys().next();
            choices.put(key, "99");
            check(Arrays.equals(load(prepare, prepared, defaults, assets, embedded), restored), key + ": an unknown value changed the bundle");
            choices.put(key, first);
            switches.put(key, false);
        }

        // "When only one tab is left" leaves the row alone until Clips and Live are hidden too.
        if (switches.containsKey(TAB_ROW) && switches.containsKey("hide_clips") && switches.containsKey("hide_home_live")) {
            for (String key : new String[]{"hide_clips", "hide_home_live"}) switches.put(key, true);
            byte[] row = load(prepare, prepared, defaults, assets, embedded);
            switches.put(TAB_ROW, true);
            byte[] none = load(prepare, prepared, defaults, assets, embedded);
            tabRow = "1";
            check(!Arrays.equals(none, row), "Always kept the tab row");
            check(Arrays.equals(load(prepare, prepared, defaults, assets, embedded), none), "One tab left kept the tab row");
            switches.put("hide_home_live", false);
            byte[] two = load(prepare, prepared, defaults, assets, embedded);
            switches.put(TAB_ROW, false);
            check(Arrays.equals(load(prepare, prepared, defaults, assets, embedded), two), "The tab row went with two tabs left");
            switches.put("hide_clips", false);
        }

        // Cold starts with unchanged settings reuse the prepared copy instead of rewriting 28 MB.
        File copy = new File(directory, "lurk-twitch.hbc");
        File sidecar = new File(directory, "lurk-twitch.json");
        check(Arrays.equals(load(prepare, prepared, defaults, assets, embedded), restored), "All-off copy changed");
        check(sidecar.isFile(), "No sidecar for the prepared copy");
        long written = copy.lastModified();
        Thread.sleep(50);
        check(Arrays.equals(load(prepare, prepared, defaults, assets, embedded), restored) && copy.lastModified() == written,
            "Unchanged settings rewrote the prepared copy");
        // Another selection is rebuilt, and so is the first one again afterwards.
        String first = switches.keySet().iterator().next();
        switches.put(first, true);
        Thread.sleep(50);
        check(!Arrays.equals(load(prepare, prepared, defaults, assets, embedded), restored) && copy.lastModified() != written,
            "A changed setting reused the old copy");
        switches.put(first, false);
        check(Arrays.equals(load(prepare, prepared, defaults, assets, embedded), restored), "Returning to a selection reused the wrong copy");
        // A copy changed after its sidecar was written, or a missing sidecar, means a rebuild.
        byte[] tampered = Files.readAllBytes(copy.toPath());
        tampered[200] ^= 1;
        Thread.sleep(50);
        Files.write(copy.toPath(), tampered);
        check(Arrays.equals(load(prepare, prepared, defaults, assets, embedded), restored), "A modified copy was reused");
        check(sidecar.delete(), "No sidecar to delete");
        written = copy.lastModified();
        Thread.sleep(50);
        check(Arrays.equals(load(prepare, prepared, defaults, assets, embedded), restored) && copy.lastModified() != written &&
            sidecar.isFile(), "A copy without a sidecar was reused");
        // Back at the defaults, both files go.
        switches.clear();
        check(load(prepare, prepared, defaults, assets, embedded) == embedded && !copy.exists() && !sidecar.exists(),
            "Defaults kept the private copy or its sidecar");
        System.out.println("PASS: loader defaults, process snapshot, all-off stock restoration, independent switches, " +
            "prepared copy reused only for unchanged settings");
    }
}
