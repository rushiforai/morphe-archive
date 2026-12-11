package local.wazemaps.music;

import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.util.Log;
import java.lang.reflect.Array;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Waze only offers audio partners from its server list. A repackaged YouTube Music
 * (Morphe/ReVanced) keeps the same Waze SDK client under another package name, so
 * clone the server's YouTube Music entry for each installed repackaged copy.
 * Based on Pilotkosinus/morphe-waze-patches (GPL-3.0), reworked for both the
 * parallel-array and partner-list configurations without relying on obfuscated names.
 */
public final class PatchedYouTubeMusic {
    static final String ORIGINAL = "com.google.android.apps.youtube.music";
    private static final String RECEIVER = "com.google.android.apps.youtube.music.mediabrowser.waze.MusicWazeBroadcastReceiver";
    private static final String AUDIO_INIT = "com.waze.sdk.audio.ACTION_INIT";
    private static final String[] KNOWN = {"app.morphe.android.apps.youtube.music", "app.revanced.android.apps.youtube.music"};
    private static final String TAG = "MorpheYouTubeMusic";
    static final Map<String, String> aliases = new ConcurrentHashMap<>();

    private PatchedYouTubeMusic() {}

    public static void onConfigurationLoaded(Object config) {
        if (config == null) return;
        try {
            Context context = (Context) Class.forName("android.app.ActivityThread").getMethod("currentApplication").invoke(null);
            if (context == null) throw new IllegalStateException("No application context");
            Map<String, String> installed = installed(context);
            if (installed.isEmpty()) return;
            int added = addPartners(config, installed);
            if (added > 0) Log.i(TAG, "Added " + added + " patched YouTube Music partner(s): " + installed.keySet());
        } catch (Exception error) {
            Log.e(TAG, "Could not add patched YouTube Music to Waze audio partners", error);
        }
    }

    public static String iconPackage(String packageName) {
        String original = packageName == null ? null : aliases.get(packageName);
        return original != null ? original : packageName;
    }

    private static Map<String, String> installed(Context context) {
        PackageManager manager = context.getPackageManager();
        Map<String, String> result = new LinkedHashMap<>();
        List<ResolveInfo> receivers = manager.queryBroadcastReceivers(new Intent(AUDIO_INIT), 0);
        if (receivers != null) for (ResolveInfo info : receivers) {
            if (info.activityInfo != null && RECEIVER.equals(info.activityInfo.name) && !ORIGINAL.equals(info.activityInfo.packageName))
                result.put(info.activityInfo.packageName, null);
        }
        for (String name : KNOWN) {
            try {
                manager.getPackageInfo(name, 0);
                result.put(name, null);
            } catch (PackageManager.NameNotFoundException ignored) {
            }
        }
        for (Map.Entry<String, String> entry : result.entrySet()) {
            try {
                CharSequence label = manager.getApplicationLabel(manager.getApplicationInfo(entry.getKey(), 0));
                if (label != null && label.length() > 0) entry.setValue(label.toString());
            } catch (PackageManager.NameNotFoundException ignored) {
            }
        }
        return result;
    }

    /** Adds partners for {@code packages} (package to optional label); returns how many were added. */
    static int addPartners(Object config, Map<String, String> packages) throws ReflectiveOperationException {
        List<Field> fields = instanceFields(config.getClass());
        Field names = null, partners = null;
        for (Field field : fields) {
            Object value = field.get(config);
            if (value instanceof String[] && indexOf((String[]) value, ORIGINAL) >= 0) {
                if (names != null) throw new IllegalStateException("Several package arrays list YouTube Music");
                names = field;
            } else if (value instanceof List && originalEntry((List<?>) value) != null) {
                if (partners != null) throw new IllegalStateException("Several partner lists list YouTube Music");
                partners = field;
            }
        }
        if (names == null && partners == null) {
            Log.i(TAG, "Waze's server partner list does not offer YouTube Music");
            return 0;
        }
        // Some builds cache a partner list derived from the arrays; keep both views in step.
        int added = names == null ? 0 : addToArrays(config, fields, names, packages);
        return partners == null ? added : Math.max(added, addToList(config, partners, packages));
    }

    private static int addToArrays(Object config, List<Field> fields, Field names, Map<String, String> packages) throws ReflectiveOperationException {
        String[] packageNames = (String[]) names.get(config);
        int original = indexOf(packageNames, ORIGINAL);
        List<Field> parallel = new ArrayList<>();
        Field label = null;
        int labels = 0;
        for (Field field : fields) {
            Object value = field.get(config);
            if (field == names || value == null || !value.getClass().isArray() || Array.getLength(value) != packageNames.length) continue;
            parallel.add(field);
            if (value instanceof String[] && isLabel(((String[]) value)[original])) { label = field; labels++; }
        }
        if (labels != 1) label = null;
        int added = 0;
        for (Map.Entry<String, String> entry : packages.entrySet()) {
            String packageName = entry.getKey();
            aliases.put(packageName, ORIGINAL);
            packageNames = (String[]) names.get(config);
            if (indexOf(packageNames, packageName) >= 0) continue;
            names.set(config, append(packageNames, packageName));
            for (Field field : parallel) {
                Object value = field.get(config);
                Object copy = field == label && entry.getValue() != null ? entry.getValue() : Array.get(value, original);
                field.set(config, append(value, copy));
            }
            added++;
        }
        return added;
    }

    private static int addToList(Object config, Field partners, Map<String, String> packages) throws ReflectiveOperationException {
        List<?> current = (List<?>) partners.get(config);
        Object original = originalEntry(current);
        Class<?> type = original.getClass();
        List<Field> fields = instanceFields(type);
        Constructor<?> constructor = matchingConstructor(type, fields);
        int[] slot = probe(constructor, fields);
        Field packageField = null, label = null;
        int labels = 0;
        for (Field field : fields) {
            Object value = field.get(original);
            if (ORIGINAL.equals(value)) packageField = field;
            else if (value instanceof String && isLabel((String) value)) { label = field; labels++; }
        }
        if (labels != 1) label = null;
        List<Object> updated = new ArrayList<>(current);
        int added = 0;
        for (Map.Entry<String, String> entry : packages.entrySet()) {
            aliases.put(entry.getKey(), ORIGINAL);
            if (find(updated, entry.getKey()) != null) continue;
            Object[] arguments = new Object[fields.size()];
            for (int i = 0; i < fields.size(); i++) {
                Field field = fields.get(i);
                Object value = field.get(original);
                if (field == packageField) value = entry.getKey();
                else if (field == label && entry.getValue() != null) value = entry.getValue();
                arguments[slot[i]] = value;
            }
            updated.add(constructor.newInstance(arguments));
            added++;
        }
        if (added > 0) partners.set(config, updated);
        return added;
    }

    private static Constructor<?> matchingConstructor(Class<?> type, List<Field> fields) {
        Constructor<?> match = null;
        for (Constructor<?> constructor : type.getDeclaredConstructors()) {
            if (constructor.isSynthetic()) continue;
            List<Class<?>> expected = new ArrayList<>();
            for (Field field : fields) expected.add(field.getType());
            List<Class<?>> actual = new ArrayList<>(List.of(constructor.getParameterTypes()));
            if (actual.size() != expected.size()) continue;
            for (Class<?> parameter : constructor.getParameterTypes()) expected.remove(parameter);
            if (!expected.isEmpty()) continue;
            if (match != null) throw new IllegalStateException("Ambiguous partner constructor in " + type.getName());
            match = constructor;
        }
        if (match == null) throw new IllegalStateException("No partner constructor in " + type.getName());
        match.setAccessible(true);
        return match;
    }

    /** Learns which constructor argument fills each field from distinct sentinel values. */
    private static int[] probe(Constructor<?> constructor, List<Field> fields) throws ReflectiveOperationException {
        Class<?>[] parameters = constructor.getParameterTypes();
        Object[] sentinels = new Object[parameters.length];
        for (int i = 0; i < parameters.length; i++) {
            if (parameters[i] == String.class) sentinels[i] = "\u0000probe" + i;
            else if (parameters[i] == int.class) sentinels[i] = 0x51A70000 + i;
            else if (parameters[i] == long.class) sentinels[i] = 0x51A70000L + i;
            else throw new IllegalStateException("Unsupported partner field type " + parameters[i].getName());
        }
        Object instance = constructor.newInstance(sentinels);
        int[] slot = new int[fields.size()];
        boolean[] used = new boolean[parameters.length];
        for (int i = 0; i < fields.size(); i++) {
            Object value = fields.get(i).get(instance);
            slot[i] = -1;
            for (int j = 0; j < sentinels.length; j++) if (sentinels[j].equals(value)) slot[i] = j;
            if (slot[i] < 0 || used[slot[i]]) throw new IllegalStateException("Partner constructor does not map fields one to one");
            used[slot[i]] = true;
        }
        return slot;
    }

    private static Object originalEntry(List<?> entries) throws IllegalAccessException {
        return entries == null ? null : find(entries, ORIGINAL);
    }

    private static Object find(List<?> entries, String packageName) throws IllegalAccessException {
        for (Object entry : entries) {
            if (entry == null || entry instanceof String) continue;
            for (Field field : instanceFields(entry.getClass()))
                if (field.getType() == String.class && packageName.equals(field.get(entry))) return entry;
        }
        return null;
    }

    private static boolean isLabel(String value) {
        return value != null && !value.isEmpty() && !value.contains("://") && !value.startsWith("market:") && !value.equals(ORIGINAL);
    }

    private static List<Field> instanceFields(Class<?> type) {
        List<Field> fields = new ArrayList<>();
        for (Class<?> owner = type; owner != null && owner != Object.class; owner = owner.getSuperclass())
            for (Field field : owner.getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers()) || field.isSynthetic()) continue;
                field.setAccessible(true);
                fields.add(field);
            }
        return fields;
    }

    private static int indexOf(String[] values, String value) {
        for (int i = 0; i < values.length; i++) if (value.equals(values[i])) return i;
        return -1;
    }

    private static Object append(Object array, Object value) {
        int length = Array.getLength(array);
        Object copy = Array.newInstance(array.getClass().getComponentType(), length + 1);
        System.arraycopy(array, 0, copy, 0, length);
        Array.set(copy, length, value);
        return copy;
    }

    private static String[] append(String[] array, String value) {
        return (String[]) append((Object) array, value);
    }
}
