package dev.jason.gboardpatches.extension.settings;

import android.content.Context;
import android.os.Build;
import java.io.*;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.concurrent.ConcurrentHashMap;
import java.util.zip.GZIPInputStream;

final class GboardSettingsTextCatalogRuntime {
    private static final int MAGIC = 0x47535431, PLURAL_CATEGORY_COUNT = 6, QTY_ONE = 1, QTY_FEW = 3, QTY_MANY = 4, QTY_OTHER = 5;
    private static final String ASSET_DIR = "gboard-settings-text/", ASSET_EXT = ".bin.gz";
    private static final Object NO_METHOD = new Object();
    private static volatile Object activityThreadMethod, appGlobalsMethod;
    private static volatile Context cachedApplicationContext;

    private final String[] supportedLanguageTags;
    private final int[] stringResIds, pluralResIds;
    private final int indexTableSize, indexTableMask;
    private final ConcurrentHashMap<String, LocaleData> localeCache = new ConcurrentHashMap<>();
    private volatile int[] stringIndexKeys, stringIndexValues;

    private static final class LocaleData {
        final String[] strings; final String[][] plurals;
        LocaleData(String[] strings, String[][] plurals) { this.strings = strings; this.plurals = plurals; }
    }

    GboardSettingsTextCatalogRuntime(String[] tags, int[] strIds, int[] plurIds, int tableSize) {
        this.supportedLanguageTags = tags; this.stringResIds = strIds; this.pluralResIds = plurIds;
        this.indexTableSize = tableSize; this.indexTableMask = tableSize - 1;
    }

    String[] supportedLanguageTags() { return supportedLanguageTags.clone(); }
    boolean isSupportedLanguageTag(String tag) {
        if (tag == null) return false;
        for (String t : supportedLanguageTags) if (t.equals(tag)) return true;
        return false;
    }

    String template(int resId, String tag) {
        int index = indexOfString(resId); if (index < 0) return null;
        if (tag != null && !"en".equals(tag)) { LocaleData loc = localeFor(tag); if (loc != null && loc.strings[index] != null) return loc.strings[index]; }
        LocaleData en = localeFor("en"); return en != null ? en.strings[index] : null;
    }

    String quantityTemplate(int resId, String tag, int quantity) {
        int index = indexOfPlural(resId); if (index < 0) return null;
        if (tag != null && !"en".equals(tag)) {
            LocaleData loc = localeFor(tag); String[] forms = loc == null ? null : loc.plurals[index];
            if (forms != null) {
                int cat = pluralCategoryIndex(tag, quantity);
                if (cat != QTY_OTHER && forms[cat] != null) return forms[cat];
                if (forms[QTY_OTHER] != null) return forms[QTY_OTHER];
                for (String form : forms) if (form != null) return form;
            }
        }
        LocaleData en = localeFor("en"); String[] forms = en == null ? null : en.plurals[index]; if (forms == null) return null;
        String enOther = forms[QTY_OTHER]; return quantity == 1 && forms[QTY_ONE] != null ? forms[QTY_ONE] : enOther;
    }

    private LocaleData localeFor(String tag) {
        if (!isSupportedLanguageTag(tag)) return null;
        LocaleData c = localeCache.get(tag); if (c != null) return c;
        LocaleData l = loadLocale(tag); if (l == null) return null;
        LocaleData ex = localeCache.putIfAbsent(tag, l); return ex != null ? ex : l;
    }

    private LocaleData loadLocale(String tag) {
        try (InputStream s = openLocaleStream(ASSET_DIR + tag + ASSET_EXT)) { return s == null ? null : readLocaleBinary(s); }
        catch (Throwable ignored) { return null; }
    }

    private static InputStream openLocaleStream(String path) {
        InputStream r = GboardSettingsTextCatalogRuntime.class.getResourceAsStream("/" + path); if (r != null) return r;
        Context c = applicationContext(); if (c == null) return null;
        try { return c.getAssets().open(path); } catch (Throwable ignored) { return null; }
    }

    private LocaleData readLocaleBinary(InputStream raw) throws IOException {
        try (DataInputStream in = new DataInputStream(new BufferedInputStream(new GZIPInputStream(raw, 8192)))) {
            if (in.readInt() != MAGIC) throw new IOException("Invalid settings text magic");
            int sc = in.readInt(); if (sc < 0 || sc > stringResIds.length) throw new IOException("Invalid settings text string count");
            String[] strings = new String[stringResIds.length];
            for (int i = 0; i < sc; i++) { int idx = in.readInt(); String val = in.readUTF(); if (idx >= 0 && idx < strings.length) strings[idx] = val; }
            int pc = in.readInt(); if (pc < 0 || pc > pluralResIds.length) throw new IOException("Invalid settings text plural count");
            String[][] plurals = new String[pluralResIds.length][];
            for (int i = 0; i < pc; i++) {
                int idx = in.readInt(), mask = in.readInt(); String[] forms = new String[PLURAL_CATEGORY_COUNT];
                for (int c = 0; c < PLURAL_CATEGORY_COUNT; c++) if ((mask & (1 << c)) != 0) forms[c] = in.readUTF();
                if (idx >= 0 && idx < plurals.length) plurals[idx] = forms;
            }
            return new LocaleData(strings, plurals);
        }
    }

    private static Context applicationContext() {
        Context cached = cachedApplicationContext; if (cached != null) return cached;
        if (activityThreadMethod == null) activityThreadMethod = resolveStaticMethod("android.app.ActivityThread", "currentApplication");
        Context resolved = invokeApplicationGetter(activityThreadMethod instanceof Method m ? m : null);
        if (resolved == null) {
            if (appGlobalsMethod == null) appGlobalsMethod = resolveStaticMethod("android.app.AppGlobals", "getInitialApplication");
            resolved = invokeApplicationGetter(appGlobalsMethod instanceof Method m ? m : null);
        }
        if (resolved == null) return null;
        Context app = resolved.getApplicationContext(), norm = app != null ? app : resolved;
        if (Build.FINGERPRINT != null && !"robolectric".equals(Build.FINGERPRINT)) cachedApplicationContext = norm;
        return norm;
    }

    private static Object resolveStaticMethod(String cls, String m) {
        try { return Class.forName(cls).getDeclaredMethod(m); } catch (Throwable ignored) { return NO_METHOD; }
    }
    private static Context invokeApplicationGetter(Method m) {
        if (m == null) return null;
        try { return m.invoke(null) instanceof Context c ? c : null; } catch (Throwable ignored) { return null; }
    }

    private int indexOfString(int resId) {
        int[] values = stringIndexValues; if (values == null) { ensureStringIndexTable(); values = stringIndexValues; }
        int[] keys = stringIndexKeys; int slot = mix32(resId) & indexTableMask;
        while (true) { int idx = values[slot]; if (idx < 0) return -1; if (keys[slot] == resId) return idx; slot = (slot + 1) & indexTableMask; }
    }

    private synchronized void ensureStringIndexTable() {
        if (stringIndexValues != null) return;
        int[] keys = new int[indexTableSize], values = new int[indexTableSize]; Arrays.fill(values, -1);
        for (int i = 0; i < stringResIds.length; i++) {
            int resId = stringResIds[i], slot = mix32(resId) & indexTableMask;
            while (values[slot] >= 0) slot = (slot + 1) & indexTableMask;
            keys[slot] = resId; values[slot] = i;
        }
        stringIndexKeys = keys; stringIndexValues = values;
    }

    private static int mix32(int v) { int h = v * 0x9E3779B9; return h ^ (h >>> 16); }
    private int indexOfPlural(int resId) { for (int i = 0; i < pluralResIds.length; i++) if (pluralResIds[i] == resId) return i; return -1; }

    private static int pluralCategoryIndex(String tag, int qty) {
        int abs = qty == Integer.MIN_VALUE ? 0 : Math.abs(qty); if (tag == null) return abs == 1 ? QTY_ONE : QTY_OTHER;
        int dash = tag.indexOf('-'); String p = dash >= 0 ? tag.substring(0, dash) : tag;
        if ("zh".equals(p) || "ja".equals(p) || "ko".equals(p) || "vi".equals(p) || "id".equals(p) || "th".equals(p)) return QTY_OTHER;
        if ("fr".equals(p) || "pt".equals(p)) return (abs == 0 || abs == 1) ? QTY_ONE : QTY_OTHER;
        if ("ru".equals(p) || "uk".equals(p) || "pl".equals(p)) {
            if ("pl".equals(p) ? abs == 1 : (abs % 10 == 1 && abs % 100 != 11)) return QTY_ONE;
            int m10 = abs % 10, m100 = abs % 100; return (m10 >= 2 && m10 <= 4 && (m100 < 12 || m100 > 14)) ? QTY_FEW : QTY_MANY;
        }
        return abs == 1 ? QTY_ONE : QTY_OTHER;
    }
}
