package dev.jason.gboardpatches.extension.secondtoolbar;

import android.content.*;
import java.util.*;
import java.util.function.Consumer;
import dev.jason.gboardpatches.extension.secondtoolbar.GboardSecondToolbarConfig.CatalogEntry;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettings;

/** Settings persistence for Second Toolbar Row inside the shared preferences file. */
public final class GboardSecondToolbarSettings {
    private GboardSecondToolbarSettings() {}

    public static boolean readToolbarToggleEnabled(SharedPreferences prefs) {
        try { return readBool(prefs, GboardSecondToolbarConfig.PREF_KEY_TOOLBAR_TOGGLE_ENABLED, GboardSecondToolbarConfig.DEFAULT_TOOLBAR_TOGGLE_ENABLED); }
        catch (Throwable ignored) { return GboardSecondToolbarConfig.DEFAULT_TOOLBAR_TOGGLE_ENABLED; }
    }

    public static Snapshot readRuntime(SharedPreferences prefs, Boolean enabledOverride) {
        if (prefs == null) {
            boolean en = enabledOverride != null ? enabledOverride : GboardSecondToolbarConfig.DEFAULT_ENABLED;
            return defaultSnapshot(en, en ? GboardSecondToolbarConfig.defaultTokens() : Collections.emptyList());
        }
        try {
            boolean en = enabledOverride != null ? enabledOverride : readBool(prefs, GboardSecondToolbarConfig.PREF_KEY_ENABLED, GboardSecondToolbarConfig.DEFAULT_ENABLED);
            boolean toggle = readBool(prefs, GboardSecondToolbarConfig.PREF_KEY_TOOLBAR_TOGGLE_ENABLED, GboardSecondToolbarConfig.DEFAULT_TOOLBAR_TOGGLE_ENABLED);
            if (!en) return new Snapshot(false, toggle, GboardSecondToolbarConfig.DEFAULT_POSITION, Collections.emptyList(), Collections.emptyList());
            return buildSnapshot(prefs, true, toggle, false);
        } catch (Throwable ignored) { return defaultSnapshot(GboardSecondToolbarConfig.DEFAULT_ENABLED, Collections.emptyList()); }
    }

    public static Snapshot read(SharedPreferences prefs) {
        if (prefs == null) return defaultSnapshot(GboardSecondToolbarConfig.DEFAULT_ENABLED, GboardSecondToolbarConfig.defaultTokens());
        try {
            return buildSnapshot(prefs,
                    readBool(prefs, GboardSecondToolbarConfig.PREF_KEY_ENABLED, GboardSecondToolbarConfig.DEFAULT_ENABLED),
                    readBool(prefs, GboardSecondToolbarConfig.PREF_KEY_TOOLBAR_TOGGLE_ENABLED, GboardSecondToolbarConfig.DEFAULT_TOOLBAR_TOGGLE_ENABLED),
                    true);
        } catch (Throwable ignored) { return defaultSnapshot(GboardSecondToolbarConfig.DEFAULT_ENABLED, GboardSecondToolbarConfig.defaultTokens()); }
    }

    private static Snapshot buildSnapshot(SharedPreferences p, boolean en, boolean tog, boolean includeCatalog) {
        return new Snapshot(en, tog,
                GboardSecondToolbarConfig.sanitizePosition(readStr(p, GboardSecondToolbarConfig.PREF_KEY_POSITION, GboardSecondToolbarConfig.DEFAULT_POSITION)),
                GboardSecondToolbarConfig.sanitizeAlignment(readStr(p, GboardSecondToolbarConfig.PREF_KEY_ALIGNMENT, GboardSecondToolbarConfig.DEFAULT_ALIGNMENT)),
                GboardSecondToolbarConfig.sanitizeVisibleCount(readInt(p, GboardSecondToolbarConfig.PREF_KEY_VISIBLE_COUNT, GboardSecondToolbarConfig.DEFAULT_VISIBLE_COUNT)),
                GboardSecondToolbarConfig.sanitizeIconScalePercent(readInt(p, GboardSecondToolbarConfig.PREF_KEY_ICON_SCALE_PERCENT, GboardSecondToolbarConfig.DEFAULT_ICON_SCALE_PERCENT)),
                GboardSecondToolbarConfig.sanitizeRowHeightPercent(readInt(p, GboardSecondToolbarConfig.PREF_KEY_ROW_HEIGHT_PERCENT, GboardSecondToolbarConfig.DEFAULT_ROW_HEIGHT_PERCENT)),
                GboardSecondToolbarConfig.parseTokensJson(readStr(p, GboardSecondToolbarConfig.PREF_KEY_TOKENS_JSON, "")),
                includeCatalog ? GboardSecondToolbarConfig.parseCatalogJson(readStr(p, GboardSecondToolbarConfig.PREF_KEY_CATALOG_JSON, "")) : Collections.emptyList());
    }

    private static Snapshot defaultSnapshot(boolean en, List<String> tokens) {
        return new Snapshot(en, GboardSecondToolbarConfig.DEFAULT_TOOLBAR_TOGGLE_ENABLED, GboardSecondToolbarConfig.DEFAULT_POSITION, tokens, Collections.emptyList());
    }

    public static void ensureDefaults(SharedPreferences prefs) {
        if (prefs == null) return;
        try {
            SharedPreferences.Editor ed = null;
            if (!prefs.contains(GboardSecondToolbarConfig.PREF_KEY_ENABLED)) ed = (ed == null ? prefs.edit() : ed).putBoolean(GboardSecondToolbarConfig.PREF_KEY_ENABLED, GboardSecondToolbarConfig.DEFAULT_ENABLED);
            if (!prefs.contains(GboardSecondToolbarConfig.PREF_KEY_TOOLBAR_TOGGLE_ENABLED)) ed = (ed == null ? prefs.edit() : ed).putBoolean(GboardSecondToolbarConfig.PREF_KEY_TOOLBAR_TOGGLE_ENABLED, GboardSecondToolbarConfig.DEFAULT_TOOLBAR_TOGGLE_ENABLED);
            if (!prefs.contains(GboardSecondToolbarConfig.PREF_KEY_POSITION)) ed = (ed == null ? prefs.edit() : ed).putString(GboardSecondToolbarConfig.PREF_KEY_POSITION, GboardSecondToolbarConfig.DEFAULT_POSITION);
            if (!prefs.contains(GboardSecondToolbarConfig.PREF_KEY_ALIGNMENT)) ed = (ed == null ? prefs.edit() : ed).putString(GboardSecondToolbarConfig.PREF_KEY_ALIGNMENT, GboardSecondToolbarConfig.DEFAULT_ALIGNMENT);
            if (!prefs.contains(GboardSecondToolbarConfig.PREF_KEY_VISIBLE_COUNT)) ed = (ed == null ? prefs.edit() : ed).putInt(GboardSecondToolbarConfig.PREF_KEY_VISIBLE_COUNT, GboardSecondToolbarConfig.DEFAULT_VISIBLE_COUNT);
            if (!prefs.contains(GboardSecondToolbarConfig.PREF_KEY_ICON_SCALE_PERCENT)) ed = (ed == null ? prefs.edit() : ed).putInt(GboardSecondToolbarConfig.PREF_KEY_ICON_SCALE_PERCENT, GboardSecondToolbarConfig.DEFAULT_ICON_SCALE_PERCENT);
            if (!prefs.contains(GboardSecondToolbarConfig.PREF_KEY_ROW_HEIGHT_PERCENT)) ed = (ed == null ? prefs.edit() : ed).putInt(GboardSecondToolbarConfig.PREF_KEY_ROW_HEIGHT_PERCENT, GboardSecondToolbarConfig.DEFAULT_ROW_HEIGHT_PERCENT);
            if (!prefs.contains(GboardSecondToolbarConfig.PREF_KEY_TOKENS_JSON)) ed = (ed == null ? prefs.edit() : ed).putString(GboardSecondToolbarConfig.PREF_KEY_TOKENS_JSON, GboardSecondToolbarConfig.serializeTokensJson(GboardSecondToolbarConfig.defaultTokens()));
            if (ed != null) ed.apply();
        } catch (Throwable ignored) {}
    }

    private static boolean writePref(Context ctx, boolean async, Consumer<SharedPreferences.Editor> writer) {
        if (ctx == null) return false;
        try {
            SharedPreferences p = GboardPatchesSettings.preferencesOrNull(ctx); if (p == null) return false;
            SharedPreferences.Editor e = p.edit(); writer.accept(e);
            if (async) { e.apply(); return true; }
            return e.commit();
        } catch (Throwable ignored) { return false; }
    }

    public static boolean writeEnabled(Context c, boolean v) { return writePref(c, false, e -> e.putBoolean(GboardSecondToolbarConfig.PREF_KEY_ENABLED, v)); }
    public static boolean applyEnabledFromKeyboard(Context c, boolean v) { return writePref(c, true, e -> e.putBoolean(GboardSecondToolbarConfig.PREF_KEY_ENABLED, v)); }
    public static boolean writeToolbarToggleEnabled(Context c, boolean v) { return writePref(c, false, e -> e.putBoolean(GboardSecondToolbarConfig.PREF_KEY_TOOLBAR_TOGGLE_ENABLED, v)); }
    public static boolean writePosition(Context c, String v) { return writePref(c, false, e -> e.putString(GboardSecondToolbarConfig.PREF_KEY_POSITION, GboardSecondToolbarConfig.sanitizePosition(v))); }
    public static boolean writeAlignment(Context c, String v) { return writePref(c, false, e -> e.putString(GboardSecondToolbarConfig.PREF_KEY_ALIGNMENT, GboardSecondToolbarConfig.sanitizeAlignment(v))); }
    public static boolean writeVisibleCount(Context c, int v) { return writePref(c, false, e -> e.putInt(GboardSecondToolbarConfig.PREF_KEY_VISIBLE_COUNT, GboardSecondToolbarConfig.sanitizeVisibleCount(v))); }
    public static boolean writeIconScalePercent(Context c, int v) { return writePref(c, false, e -> e.putInt(GboardSecondToolbarConfig.PREF_KEY_ICON_SCALE_PERCENT, GboardSecondToolbarConfig.sanitizeIconScalePercent(v))); }
    public static boolean writeRowHeightPercent(Context c, int v) { return writePref(c, false, e -> e.putInt(GboardSecondToolbarConfig.PREF_KEY_ROW_HEIGHT_PERCENT, GboardSecondToolbarConfig.sanitizeRowHeightPercent(v))); }
    public static boolean writeSelectedTokens(Context c, List<String> t) { return writePref(c, false, e -> e.putString(GboardSecondToolbarConfig.PREF_KEY_TOKENS_JSON, GboardSecondToolbarConfig.serializeTokensJson(t))); }

    public static boolean writeDiscoveredCatalogJson(Context ctx, String catalogJson) {
        if (ctx == null) return false;
        try {
            SharedPreferences p = GboardPatchesSettings.preferencesOrNull(ctx); if (p == null) return false;
            List<CatalogEntry> sanitized = GboardSecondToolbarConfig.parseCatalogJson(catalogJson); if (sanitized.isEmpty()) return false;
            String canonical = GboardSecondToolbarConfig.serializeCatalogJson(sanitized);
            if (!canonical.equals(readStr(p, GboardSecondToolbarConfig.PREF_KEY_CATALOG_JSON, ""))) p.edit().putString(GboardSecondToolbarConfig.PREF_KEY_CATALOG_JSON, canonical).apply();
            return true;
        } catch (Throwable ignored) { return false; }
    }

    private static boolean readBool(SharedPreferences p, String k, boolean def) {
        if (p == null || !p.contains(k)) return def;
        try { return p.getBoolean(k, def); } catch (ClassCastException ignored) {
            try { String v = p.getString(k, null); return "true".equalsIgnoreCase(v) ? true : ("false".equalsIgnoreCase(v) ? false : def); } catch (Throwable ignored2) { return def; }
        }
    }

    private static String readStr(SharedPreferences p, String k, String def) {
        if (p == null || !p.contains(k)) return def;
        try { String v = p.getString(k, def); return v != null ? v : def; } catch (ClassCastException ignored) { return def; }
    }

    private static int readInt(SharedPreferences p, String k, int def) {
        if (p == null || !p.contains(k)) return def;
        try { return p.getInt(k, def); } catch (ClassCastException ignored) {
            try { String v = p.getString(k, null); return v != null ? Integer.parseInt(v.trim()) : def; } catch (Throwable ignored2) { return def; }
        }
    }

    public static final class Snapshot {
        public final boolean enabled, toolbarToggleEnabled, positionAbove;
        public final String position, alignment;
        public final int visibleCount, iconScalePercent, rowHeightPercent;
        public final List<String> selectedTokens; public final List<CatalogEntry> catalog;

        public Snapshot(boolean en, boolean tog, String pos, List<String> sel, List<CatalogEntry> cat) {
            this(en, tog, pos, GboardSecondToolbarConfig.DEFAULT_ALIGNMENT, GboardSecondToolbarConfig.DEFAULT_VISIBLE_COUNT,
                    GboardSecondToolbarConfig.DEFAULT_ICON_SCALE_PERCENT, GboardSecondToolbarConfig.DEFAULT_ROW_HEIGHT_PERCENT, sel, cat);
        }
        public Snapshot(boolean en, boolean tog, String pos, String align, int iPct, int rPct, List<String> sel, List<CatalogEntry> cat) {
            this(en, tog, pos, align, GboardSecondToolbarConfig.DEFAULT_VISIBLE_COUNT, iPct, rPct, sel, cat);
        }
        public Snapshot(boolean en, boolean tog, String pos, String align, int vis, int iPct, int rPct, List<String> sel, List<CatalogEntry> cat) {
            enabled = en; toolbarToggleEnabled = tog; position = GboardSecondToolbarConfig.sanitizePosition(pos);
            positionAbove = GboardSecondToolbarConfig.isPositionAbove(position);
            alignment = GboardSecondToolbarConfig.sanitizeAlignment(align);
            visibleCount = GboardSecondToolbarConfig.sanitizeVisibleCount(vis);
            iconScalePercent = GboardSecondToolbarConfig.sanitizeIconScalePercent(iPct);
            rowHeightPercent = GboardSecondToolbarConfig.sanitizeRowHeightPercent(rPct);
            selectedTokens = sel != null ? Collections.unmodifiableList(sel) : Collections.emptyList();
            catalog = cat != null ? Collections.unmodifiableList(cat) : Collections.emptyList();
        }
    }
}
