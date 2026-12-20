package dev.jason.gboardpatches.extension.symbolfooter;

import android.content.*;
import android.net.Uri;
import android.os.*;
import android.util.Log;
import android.view.inputmethod.EditorInfo;
import dev.jason.gboardpatches.extension.core.GboardReflect;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettingsProvider;
import java.lang.reflect.*;
import java.util.*;

public final class GboardSymbolFooterOrderRuntime {
    private static final String TAG = "GboardPatches", LOG_LABEL = "expression footer tab order",
            CORPUS_MANAGER_CLASS = "gyo", CORPUS_ITEM_CLASS = "ohn", KEYBOARD_TYPE_CLASS = "qch", IMMUTABLE_LIST_CLASS = "wns";
    private static final long SETTINGS_CACHE_WINDOW_MS = 1_000L;
    private static final Map<ClassLoader, Handles> HANDLES_BY_LOADER = Collections.synchronizedMap(new WeakHashMap<>());
    private static final Object SETTINGS_LOCK = new Object();
    private static volatile CachedSettings cachedSettings;

    private GboardSymbolFooterOrderRuntime() {}

    public static Object reorderExpressionCorpusList(Object receiver, Object corpusList) {
        if (receiver == null || !(corpusList instanceof List<?>)) return corpusList;
        try {
            ClassLoader cl = receiver.getClass().getClassLoader();
            if (cl == null) return corpusList;
            Handles h = handles(cl);
            return !h.corpusManagerClass.isInstance(receiver) ? corpusList
                    : reorder(h, corpusList, resolveConfiguredOrder(h.context(receiver)));
        } catch (Throwable t) { Log.w(TAG, "Failed to reorder " + LOG_LABEL + " corpus list", t); return corpusList; }
    }

    public static void invalidateCachedSettings() { synchronized (SETTINGS_LOCK) { cachedSettings = null; } }

    private static Object reorder(Handles h, Object corpusList, List<String> order) throws Throwable {
        List<?> source = (List<?>) corpusList;
        if (source.size() < 2) return corpusList;
        List<OrderEntry> entries = new ArrayList<>(source.size());
        for (int i = 0; i < source.size(); i++) entries.add(new OrderEntry(source.get(i), h.typeName(source.get(i)), i));
        List<OrderEntry> reordered = new ArrayList<>(entries);
        reordered.sort((l, r) -> {
            int p = Integer.compare(orderPriority(l.name, order), orderPriority(r.name, order));
            return p != 0 ? p : Integer.compare(l.index, r.index);
        });
        boolean same = true;
        for (int i = 0; i < entries.size(); i++) if (entries.get(i).item != reordered.get(i).item) { same = false; break; }
        if (same) {
            Log.i(TAG, "Expression footer order unchanged: configured=" + describeOrder(order) + ", current=" + describeEntries(entries));
            return corpusList;
        }
        List<Object> items = new ArrayList<>(reordered.size());
        for (OrderEntry e : reordered) items.add(e.item);
        Object rebuilt = h.immutableListCopy.invoke(null, items);
        Log.i(TAG, "Reordered " + LOG_LABEL + " corpus list: configured=" + describeOrder(order)
                + ", before=" + describeEntries(entries) + ", after=" + describeEntries(reordered));
        return rebuilt != null ? rebuilt : corpusList;
    }

    private static String describeOrder(List<String> o) { return o == null || o.isEmpty() ? "<empty>" : o.toString(); }
    private static String describeEntries(List<OrderEntry> entries) {
        List<String> names = new ArrayList<>(entries.size());
        for (OrderEntry e : entries) names.add(e != null ? String.valueOf(e.name) : "null");
        return names.toString();
    }
    private static int orderPriority(String name, List<String> order) { int i = order.indexOf(name); return i >= 0 ? i : order.size(); }

    private static List<String> resolveConfiguredOrder(Context context) {
        long now = SystemClock.elapsedRealtime(); CachedSettings cur = cachedSettings;
        if (cur != null && isSettingsCacheFresh(cur.loadedAtElapsedMs, now)) return cur.order;
        synchronized (SETTINGS_LOCK) {
            cur = cachedSettings;
            if (cur != null && isSettingsCacheFresh(cur.loadedAtElapsedMs, now)) return cur.order;
            CachedSettings loaded = new CachedSettings(now, normalizeProviderOrder(loadFromProvider(context)));
            cachedSettings = loaded; return loaded.order;
        }
    }

    private static List<String> loadFromProvider(Context context) {
        if (context == null) return null;
        try {
            ContentResolver cr = context.getContentResolver(); if (cr == null) return null;
            Bundle b = cr.call(Uri.parse("content://" + context.getPackageName() + GboardPatchesSettingsProvider.AUTHORITY_SUFFIX),
                    GboardPatchesSettingsProvider.METHOD_GET_SYMBOL_FOOTER_ORDER_SETTINGS, null, null);
            return b == null ? null : b.getStringArrayList(GboardPatchesSettingsProvider.BUNDLE_KEY_SYMBOL_FOOTER_ORDER);
        } catch (Throwable t) { Log.w(TAG, "Failed to load " + LOG_LABEL + " from provider; using defaults", t); return null; }
    }

    private static List<String> normalizeProviderOrder(List<String> order) {
        if (order == null || order.isEmpty()) return defaultOrderCopy();
        LinkedHashSet<String> normalized = new LinkedHashSet<>();
        for (String v : order) {
            if (v == null || !GboardSymbolFooterOrderSettings.DEFAULT_SYMBOL_FOOTER_ORDER.contains(v.trim())) return defaultOrderCopy();
            normalized.add(v.trim());
        }
        normalized.addAll(GboardSymbolFooterOrderSettings.DEFAULT_SYMBOL_FOOTER_ORDER);
        return Collections.unmodifiableList(new ArrayList<>(normalized));
    }

    private static boolean isSettingsCacheFresh(long loadedAtElapsedMs, long nowElapsedMs) {
        return nowElapsedMs - loadedAtElapsedMs <= SETTINGS_CACHE_WINDOW_MS;
    }

    private static Handles handles(ClassLoader cl) throws Throwable {
        synchronized (HANDLES_BY_LOADER) { Handles h = HANDLES_BY_LOADER.get(cl); if (h == null) HANDLES_BY_LOADER.put(cl, h = new Handles(cl)); return h; }
    }

    private static final class Handles {
        final Class<?> corpusManagerClass, corpusItemClass, keyboardTypeClass;
        final Field contextField, itemKeyboardField, typeNameField;
        final Method immutableListCopy;

        Handles(ClassLoader cl) throws Throwable {
            corpusManagerClass = resolve(cl, CORPUS_MANAGER_CLASS); corpusItemClass = resolve(cl, CORPUS_ITEM_CLASS);
            keyboardTypeClass = resolve(cl, KEYBOARD_TYPE_CLASS); Class<?> listClass = resolve(cl, IMMUTABLE_LIST_CLASS);
            Method m = GboardReflect.findMethod(corpusManagerClass, "a", EditorInfo.class, boolean.class);
            if (m == null) throw new NoSuchMethodException("gri#a");
            if (m.getReturnType() != listClass) throw new NoSuchMethodException("gri#a return type is " + m.getReturnType().getName());
            contextField = field(corpusManagerClass, "c"); itemKeyboardField = field(corpusItemClass, "c"); typeNameField = field(keyboardTypeClass, "m");
            immutableListCopy = GboardReflect.findMethod(listClass, "o", Collection.class);
            if (immutableListCopy == null) throw new NoSuchMethodException("wns#o");
        }
        Context context(Object r) throws IllegalAccessException { return contextField.get(r) instanceof Context c ? c : null; }
        String typeName(Object item) throws IllegalAccessException {
            if (item == null || !corpusItemClass.isInstance(item)) return null;
            Object kt = itemKeyboardField.get(item);
            return kt != null && keyboardTypeClass.isInstance(kt) && typeNameField.get(kt) instanceof String s ? s : null;
        }
    }

    private static final class OrderEntry {
        final Object item; final String name; final int index;
        OrderEntry(Object item, String name, int index) { this.item = item; this.name = name; this.index = index; }
    }
    private static final class CachedSettings {
        final long loadedAtElapsedMs; final List<String> order;
        CachedSettings(long t, List<String> order) { this.loadedAtElapsedMs = t; this.order = order; }
    }
    private static List<String> defaultOrderCopy() { return Collections.unmodifiableList(new ArrayList<>(GboardSymbolFooterOrderSettings.DEFAULT_SYMBOL_FOOTER_ORDER)); }
    private static Class<?> resolve(ClassLoader cl, String n) throws ClassNotFoundException { Class<?> c = GboardReflect.classOrNull(n, cl); if (c == null) throw new ClassNotFoundException(n); return c; }
    private static Field field(Class<?> o, String n) throws NoSuchFieldException { Field f = GboardReflect.findField(o, n); if (f == null) throw new NoSuchFieldException(o.getName() + "#" + n); return f; }
}
