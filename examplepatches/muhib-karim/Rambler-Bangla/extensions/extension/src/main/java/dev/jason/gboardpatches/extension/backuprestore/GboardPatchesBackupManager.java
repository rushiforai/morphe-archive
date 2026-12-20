package dev.jason.gboardpatches.extension.backuprestore;

import android.content.*;
import dev.jason.gboardpatches.extension.BuildConfig;
import dev.jason.gboardpatches.extension.clipboard.GboardClipboardSettings;
import dev.jason.gboardpatches.extension.clipboardcontentlimit.GboardClipboardContentLimitSettings;
import dev.jason.gboardpatches.extension.keyboard.*;
import dev.jason.gboardpatches.extension.lanftp.config.LanFtpPreferences;
import dev.jason.gboardpatches.extension.manualincognito.GboardManualIncognitoSettings;
import dev.jason.gboardpatches.extension.ocr.GboardOcrSettings;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettings;
import dev.jason.gboardpatches.extension.settingshomepage.GboardSettingsHomepageSettings;
import dev.jason.gboardpatches.extension.spacebarlogo.GboardSpacebarLogoSettings;
import dev.jason.gboardpatches.extension.symbolfooter.GboardSymbolFooterOrderSettings;
import dev.jason.gboardpatches.extension.toprowswipe.GboardTopRowSwipeSettings;
import dev.jason.gboardpatches.extension.webclipboard.WebClipboardPreferences;
import dev.jason.gboardpatches.extension.writingtools.GboardAiWritingToolsSettings;
import dev.jason.gboardpatches.extension.zhuyinbottomrow.GboardZhuyinBottomRowWeightSettings;
import java.util.*;
import java.util.function.IntUnaryOperator;
import org.json.*;

/** Lossless typed JSON backup for Gboard Patches-owned settings stores. */
public final class GboardPatchesBackupManager {
    static final String FORMAT = "gboard.patches.backup";
    static final int SCHEMA_VERSION = 2;
    private static final String TYPE_BOOLEAN = "boolean", TYPE_INT = "int", TYPE_LONG = "long", TYPE_FLOAT = "float", TYPE_STRING = "string", TYPE_STRING_SET = "string_set";
    static final String SNIPPETS_SCRIPTS_MODULE_ID = "gboard-patches.snippets-scripts", LEGACY_CUSTOM_TOP_ROW_MODULE_ID = "gboard-patches.custom-top-row";
    static final Set<String> EXCLUDED_SECRET_KEYS = Collections.unmodifiableSet(new HashSet<>(Arrays.asList(
            "pref_lan_ftp_password", "pref_web_clipboard_pairing_code", "pref_web_clipboard_loopback_ingress_token")));

    private static final ModuleValueAdapter IDENTITY_ADAPTER = new ModuleValueAdapter() {
        @Override public PreferenceValue toPortable(String k, PreferenceValue v) { return v; }
        @Override public void putPhysical(SharedPreferences.Editor ed, String k, PreferenceValue v) { v.put(ed, k); }
    };

    private static final Set<String> ZHUYIN_WEIGHT_KEYS = Collections.unmodifiableSet(new HashSet<>(Arrays.asList(
            GboardZhuyinBottomRowWeightSettings.PREF_KEY_WEIGHT_SWITCH_TO_SYMBOL, GboardZhuyinBottomRowWeightSettings.PREF_KEY_WEIGHT_A02,
            GboardZhuyinBottomRowWeightSettings.PREF_KEY_WEIGHT_SWITCH_TO_NEXT_LANGUAGE, GboardZhuyinBottomRowWeightSettings.PREF_KEY_WEIGHT_SPACE,
            GboardZhuyinBottomRowWeightSettings.PREF_KEY_WEIGHT_A06, GboardZhuyinBottomRowWeightSettings.PREF_KEY_WEIGHT_A08,
            GboardZhuyinBottomRowWeightSettings.PREF_KEY_WEIGHT_IME_ACTION)));

    private static final List<BackupModuleDescriptor> MODULE_CATALOG = validatedCatalog(Arrays.asList(
            new BackupModuleDescriptor("gboard-patches.core", "Core Patches settings", GboardPatchesSettings.PREF_FILE, GboardSpacebarLogoSettings::refreshRuntime),
            new BackupModuleDescriptor(SNIPPETS_SCRIPTS_MODULE_ID, "Snippets & Scripts", GboardTopRowSwipeSettings.PREF_FILE, null),
            new BackupModuleDescriptor("gboard-patches.manual-incognito", "Manual Incognito", GboardManualIncognitoSettings.PREF_FILE, null),
            new BackupModuleDescriptor("gboard-patches.settings-homepage", "Settings homepage", GboardSettingsHomepageSettings.PREF_FILE, null),
            new BackupModuleDescriptor("gboard-patches.zhuyin-bottom-row", "Zhuyin bottom row", GboardZhuyinBottomRowWeightSettings.PREF_FILE,
                    new IntSanitizingAdapter(GboardZhuyinBottomRowWeightSettings.PREF_KEY_ENABLED, "Invalid Zhuyin bottom row enabled value",
                            ZHUYIN_WEIGHT_KEYS, GboardZhuyinBottomRowWeightSettings::sanitizeWeight, "Invalid Zhuyin bottom row weight", true), null),
            new BackupModuleDescriptor("gboard-patches.latin-globe", "Latin globe key", GboardLatinGlobeKeyIgnoreIntervalSettings.PREF_FILE,
                    new IntSanitizingAdapter(GboardLatinGlobeKeyIgnoreIntervalSettings.PREF_KEY_ENABLED, "Invalid Latin globe enabled value",
                            Collections.singleton(GboardLatinGlobeKeyIgnoreIntervalSettings.PREF_KEY_INTERVAL_MS),
                            GboardLatinGlobeKeyIgnoreIntervalSettings::sanitizeIntervalMs, "Invalid Latin globe interval", false), null),
            new BackupModuleDescriptor("gboard-patches.lan-ftp", "LAN FTP", LanFtpPreferences.PREF_FILE, null),
            new BackupModuleDescriptor("gboard-patches.clipboard", "Clipboard", GboardClipboardSettings.PREF_FILE, null),
            new BackupModuleDescriptor("gboard-patches.web-clipboard", "Web Clipboard", WebClipboardPreferences.PREF_FILE, null),
            new BackupModuleDescriptor("gboard-patches.ocr", "OCR", GboardOcrSettings.PREF_FILE, null),
            new BackupModuleDescriptor("gboard-patches.symbol-footer", "Symbol footer order", GboardSymbolFooterOrderSettings.PREF_FILE, null),
            new BackupModuleDescriptor("gboard-patches.english-uppercase", "English uppercase", GboardEnglishUppercaseToggleSettings.PREF_FILE, null),
            new BackupModuleDescriptor("gboard-patches.ai-writing-tools", "AI Writing Tools", GboardAiWritingToolsSettings.PREF_FILE, null),
            new BackupModuleDescriptor("gboard-patches.clipboard-content-limit", "Clipboard content limit", GboardClipboardContentLimitSettings.PREF_FILE, null),
            new BackupModuleDescriptor("gboard-patches.custom-symbol-recents", "Custom symbol recents", "gboardpatches_gboard_symbol_recents", null)));

    private GboardPatchesBackupManager() { }

    public static String exportBackup(Context context) { return exportBackup(openStores(context)); }
    public static RestorePreview inspectRestore(Context ctx, String json, Set<String> sel) { return inspectRestore(openStores(ctx), json, sel); }
    public static RestoreResult restoreBackup(Context ctx, String json) { return restoreBackup(ctx, json, inspectBackup(json).getModuleIds()); }
    public static RestoreResult restoreBackup(Context ctx, String json, Set<String> sel) { return restoreBackup(openStores(ctx), json, sel).withMirrorsSynchronized(synchronizeRemoteMirrors(ctx, sel)); }
    static RestoreResult restoreBackup(Map<String, SharedPreferences> stores, String json) { return restoreBackup(stores, json, inspectBackup(json).getModuleIds()); }

    public static BackupPlan inspectBackup(String jsonText) {
        Map<String, Map<String, PreferenceValue>> parsed = parseBackup(jsonText);
        List<ModulePlan> modules = new ArrayList<>();
        for (BackupModuleDescriptor d : MODULE_CATALOG) {
            Map<String, PreferenceValue> v = parsed.get(d.logicalId);
            if (v != null) modules.add(new ModulePlan(d.logicalId, d.displayName, new ArrayList<>(v.keySet())));
        }
        return new BackupPlan(modules);
    }

    static String exportBackup(Map<String, SharedPreferences> stores) {
        try {
            JSONArray modules = new JSONArray();
            for (BackupModuleDescriptor d : MODULE_CATALOG) {
                modules.put(new JSONObject().put("moduleId", d.logicalId).put("moduleName", d.displayName)
                        .put("captureMode", "complete_module").put("entries", encodeEntries(captureModuleValues(d, requiredStore(stores, d.physicalName)))));
            }
            return new JSONObject().put("format", FORMAT).put("schemaVersion", SCHEMA_VERSION)
                    .put("producer", new JSONObject().put("name", "Gboard Patches").put("version", BuildConfig.PATCH_VERSION))
                    .put("sections", new JSONObject().put("gboardPatches", new JSONObject().put("schemaVersion", SCHEMA_VERSION).put("modules", modules)))
                    .toString(2);
        } catch (JSONException e) { throw new IllegalStateException("Failed to encode Gboard Patches backup", e); }
    }

    static RestorePreview inspectRestore(Map<String, SharedPreferences> stores, String jsonText, Set<String> selectedModuleIds) {
        Map<String, Map<String, PreferenceValue>> parsed = parseBackup(jsonText);
        List<ModuleChange> modules = new ArrayList<>();
        int added = 0, changed = 0, removed = 0, unchanged = 0;
        for (BackupModuleDescriptor d : validateSelection(parsed, selectedModuleIds)) {
            Map<String, PreferenceValue> cur = captureModuleValues(d, requiredStore(stores, d.physicalName)), bak = parsed.get(d.logicalId);
            Set<String> all = new LinkedHashSet<>(cur.keySet()); all.addAll(bak.keySet());
            List<String> keys = new ArrayList<>(all); keys.sort(Comparator.naturalOrder());
            List<KeyChange> keyChanges = new ArrayList<>();
            for (String key : keys) {
                PreferenceValue cv = cur.get(key), bv = bak.get(key);
                ChangeStatus st = cv == null ? ChangeStatus.ADDED : (bv == null ? ChangeStatus.REMOVED : (bv.sameValue(cv) ? ChangeStatus.UNCHANGED : ChangeStatus.CHANGED));
                switch (st) { case ADDED -> added++; case CHANGED -> changed++; case REMOVED -> removed++; case UNCHANGED -> unchanged++; }
                keyChanges.add(new KeyChange(key, st, cv == null ? null : cv.displayValue(), bv == null ? null : bv.displayValue()));
            }
            modules.add(new ModuleChange(d.logicalId, d.displayName, keyChanges));
        }
        return new RestorePreview(modules, added, changed, removed, unchanged);
    }

    static RestoreResult restoreBackup(Map<String, SharedPreferences> stores, String jsonText, Set<String> selectedModuleIds) {
        Map<String, Map<String, PreferenceValue>> parsed = parseBackup(jsonText);
        List<ModuleResult> results = new ArrayList<>(); List<String> failures = new ArrayList<>();
        int restoredMods = 0, restoredEntries = 0, failedMods = 0;
        for (BackupModuleDescriptor d : validateSelection(parsed, selectedModuleIds)) {
            Map<String, PreferenceValue> vals = parsed.get(d.logicalId);
            SharedPreferences prefs = requiredStore(stores, d.physicalName);
            synchronized (prefs) {
                Map<String, PreferenceValue> prevStore = capturePhysicalStore(prefs);
                Set<String> prevKeys = new LinkedHashSet<>(prefs.getAll().keySet());
                try {
                    if (!replaceModule(d, prefs, vals)) throw new RestoreOperationException(d.logicalId, null, "Settings commit returned false");
                    results.add(verifyOrInspect(d, prefs, vals, prevKeys, true, null));
                    restoredMods++; restoredEntries += vals.size();
                } catch (Throwable failure) {
                    failedMods++;
                    String msg = failure.getMessage() == null ? failure.getClass().getSimpleName() : failure.getMessage();
                    try {
                        if (!replaceStore(prefs, prevStore) || !matchesStore(prefs, prevStore)) throw new IllegalStateException("Previous values did not match read-back");
                        results.add(previousValuesRestoredResult(d, vals, prevKeys, failure));
                        failures.add(d.displayName + ": " + msg);
                    } catch (Throwable rf) {
                        ModuleResult uncertain = verifyOrInspect(d, prefs, vals, prevKeys, false, msg + "; previous values could not be restored: " + rf.getMessage());
                        results.add(uncertain);
                        for (KeyResult k : uncertain.keys) if (k.status == KeyStatus.RESTORED) restoredEntries++;
                        failures.add(d.displayName + ": " + uncertain.getMessage());
                    }
                }
            }
        }
        boolean success = failedMods == 0;
        return new RestoreResult(success, !success && (restoredMods > 0 || restoredEntries > 0), restoredMods, failedMods,
                restoredEntries, false, failures.isEmpty() ? null : String.join("; ", failures), results);
    }

    private static List<BackupModuleDescriptor> validateSelection(Map<String, Map<String, PreferenceValue>> parsed, Set<String> selIds) {
        if (selIds == null || selIds.isEmpty()) throw new IllegalArgumentException("Select at least one module to restore");
        Set<String> rem = new LinkedHashSet<>(selIds); List<BackupModuleDescriptor> selected = new ArrayList<>();
        for (BackupModuleDescriptor d : MODULE_CATALOG) {
            if (rem.remove(d.logicalId)) {
                if (!parsed.containsKey(d.logicalId)) throw new IllegalArgumentException("Selected module is missing from backup: " + d.logicalId);
                selected.add(d);
            }
        }
        if (!rem.isEmpty()) throw new IllegalArgumentException("Unknown selected module: " + rem.iterator().next());
        return selected;
    }

    private static Map<String, SharedPreferences> openStores(Context context) {
        if (context == null) throw new IllegalArgumentException("Context is required");
        Context app = context.getApplicationContext(), storage = app != null ? app : context;
        Map<String, SharedPreferences> stores = new LinkedHashMap<>();
        for (BackupModuleDescriptor d : MODULE_CATALOG) stores.put(d.physicalName, storage.getSharedPreferences(d.physicalName, Context.MODE_PRIVATE));
        return stores;
    }

    private static JSONObject encodeEntries(Map<String, PreferenceValue> values) throws JSONException {
        JSONObject entries = new JSONObject();
        List<String> keys = new ArrayList<>(values.keySet()); keys.sort(Comparator.naturalOrder());
        for (String key : keys) { if (key == null) throw new IllegalArgumentException("Preference key cannot be null"); entries.put(key, values.get(key).toJson()); }
        return entries;
    }

    private static Map<String, Map<String, PreferenceValue>> parseBackup(String jsonText) {
        if (jsonText == null || jsonText.trim().isEmpty()) throw new IllegalArgumentException("Backup JSON is empty");
        try {
            JSONObject root = new JSONObject(jsonText);
            if (!FORMAT.equals(root.optString("format", null))) throw new IllegalArgumentException("Unsupported backup format");
            if (root.optInt("schemaVersion", -1) != SCHEMA_VERSION) throw new IllegalArgumentException("Unsupported backup schema version");
            JSONObject patches = requiredObject(requiredObject(root, "sections"), "gboardPatches");
            if (patches.optInt("schemaVersion", -1) != SCHEMA_VERSION) throw new IllegalArgumentException("Unsupported Gboard Patches section version");
            JSONArray moduleArray = patches.optJSONArray("modules");
            if (moduleArray == null) throw new IllegalArgumentException("Gboard Patches modules are missing");
            Map<String, Map<String, PreferenceValue>> modules = new LinkedHashMap<>();
            Set<String> seenRaw = new LinkedHashSet<>(), canonicalOwned = new LinkedHashSet<>();
            for (int i = 0; i < moduleArray.length(); i++) {
                JSONObject m = moduleArray.optJSONObject(i);
                if (m == null) throw new IllegalArgumentException("Gboard Patches module must be an object");
                String rawId = m.optString("moduleId", ""), modId = LEGACY_CUSTOM_TOP_ROW_MODULE_ID.equals(rawId) ? SNIPPETS_SCRIPTS_MODULE_ID : rawId;
                BackupModuleDescriptor d = moduleDescriptorOrNull(modId); if (d == null) continue;
                if (!seenRaw.add(rawId)) throw new IllegalArgumentException("Duplicate module: " + modId);
                Map<String, PreferenceValue> norm = normalizeModuleValues(d, parseEntries(requiredObject(m, "entries")));
                if (!modules.containsKey(modId)) { modules.put(modId, norm); if (modId.equals(rawId)) canonicalOwned.add(modId); }
                else {
                    Map<String, PreferenceValue> existing = modules.get(modId);
                    if (modId.equals(rawId) && !canonicalOwned.contains(modId)) {
                        Map<String, PreferenceValue> merged = new LinkedHashMap<>(norm);
                        for (Map.Entry<String, PreferenceValue> e : existing.entrySet()) merged.putIfAbsent(e.getKey(), e.getValue());
                        modules.put(modId, merged); canonicalOwned.add(modId);
                    } else for (Map.Entry<String, PreferenceValue> e : norm.entrySet()) existing.putIfAbsent(e.getKey(), e.getValue());
                }
            }
            if (modules.isEmpty()) throw new IllegalArgumentException("Backup contains no supported modules");
            return modules;
        } catch (JSONException e) { throw new IllegalArgumentException("Invalid backup JSON", e); }
    }

    private static Map<String, PreferenceValue> parseEntries(JSONObject entries) {
        List<String> keys = new ArrayList<>(); entries.keys().forEachRemaining(keys::add); keys.sort(Comparator.naturalOrder());
        Map<String, PreferenceValue> parsed = new LinkedHashMap<>();
        for (String key : keys) {
            JSONObject ev = entries.optJSONObject(key);
            if (ev == null) throw new IllegalArgumentException("Preference value must be an object: " + key);
            parsed.put(key, PreferenceValue.fromJson(ev));
        }
        return parsed;
    }

    private static JSONObject requiredObject(JSONObject p, String k) {
        JSONObject v = p.optJSONObject(k); if (v == null) throw new IllegalArgumentException("Missing object: " + k); return v;
    }

    private static BackupModuleDescriptor moduleDescriptorOrNull(String logicalId) {
        for (BackupModuleDescriptor d : MODULE_CATALOG) if (d.logicalId.equals(logicalId)) return d;
        return null;
    }

    private static Map<String, PreferenceValue> capturePhysicalStore(SharedPreferences prefs) {
        Map<String, PreferenceValue> vals = new LinkedHashMap<>();
        for (Map.Entry<String, ?> e : prefs.getAll().entrySet()) vals.put(e.getKey(), PreferenceValue.fromStoredValue(e.getValue()));
        return vals;
    }

    private static Map<String, PreferenceValue> captureModuleValues(BackupModuleDescriptor d, SharedPreferences prefs) {
        synchronized (prefs) {
            Map<String, PreferenceValue> out = new LinkedHashMap<>();
            for (Map.Entry<String, ?> e : prefs.getAll().entrySet()) {
                if (!EXCLUDED_SECRET_KEYS.contains(e.getKey())) out.put(e.getKey(), d.valueAdapter.toPortable(e.getKey(), PreferenceValue.fromStoredValue(e.getValue())));
            }
            return SNIPPETS_SCRIPTS_MODULE_ID.equals(d.logicalId) ? normalizeSnippetsScriptsEntries(out) : out;
        }
    }

    private static Map<String, PreferenceValue> normalizeModuleValues(BackupModuleDescriptor d, Map<String, PreferenceValue> values) {
        Map<String, PreferenceValue> src = SNIPPETS_SCRIPTS_MODULE_ID.equals(d.logicalId) ? normalizeSnippetsScriptsEntries(values) : values;
        Map<String, PreferenceValue> out = new LinkedHashMap<>();
        for (Map.Entry<String, PreferenceValue> e : src.entrySet()) {
            String key = e.getKey(); if (EXCLUDED_SECRET_KEYS.contains(key)) continue;
            if ("gboard-patches.core".equals(d.logicalId) && key.startsWith("pref_spacebar_g_logo_")) {
                key = "pref_spacebar_logo_" + key.substring("pref_spacebar_g_logo_".length());
                if (src.containsKey(key)) continue;
            }
            out.put(key, d.valueAdapter.toPortable(key, e.getValue()));
        }
        return out;
    }

    private static Map<String, PreferenceValue> normalizeSnippetsScriptsEntries(Map<String, PreferenceValue> entries) {
        if (entries == null || entries.isEmpty()) return new LinkedHashMap<>();
        Map<String, PreferenceValue> canonical = new LinkedHashMap<>(); Map<String, Object> raw = new LinkedHashMap<>();
        for (Map.Entry<String, PreferenceValue> e : entries.entrySet()) {
            String k = e.getKey(); PreferenceValue v = e.getValue(); if (k == null || v == null) continue;
            raw.put(k, v.value);
            if (k.startsWith(GboardTopRowSwipeSettings.PREF_PREFIX) && !GboardTopRowSwipeSettings.isObsoleteSwipePreferenceKey(k)) canonical.put(k, v);
        }
        for (Map.Entry<String, PreferenceValue> e : entries.entrySet()) {
            String k = e.getKey(), mapped = (k == null || e.getValue() == null) ? null : GboardTopRowSwipeSettings.canonicalPreferenceKey(k);
            if (mapped != null) canonical.putIfAbsent(mapped, e.getValue());
        }
        PreferenceValue actions = canonical.get(GboardTopRowSwipeSettings.PREF_KEY_SNIPPETS_SCRIPTS_ACTIONS_JSON);
        if (actions == null || !(actions.value instanceof String s) || !GboardTopRowSwipeSettings.hasNonEmptyActionsJson(s)) {
            String reconstructed = GboardTopRowSwipeSettings.reconstructActionsJsonFromLegacySlots(raw);
            if (reconstructed != null) canonical.put(GboardTopRowSwipeSettings.PREF_KEY_SNIPPETS_SCRIPTS_ACTIONS_JSON, new PreferenceValue(TYPE_STRING, reconstructed));
        }
        return canonical;
    }

    private static boolean replaceModule(BackupModuleDescriptor d, SharedPreferences prefs, Map<String, PreferenceValue> values) {
        Map<String, ?> existing = prefs.getAll(); SharedPreferences.Editor ed = prefs.edit().clear();
        for (String sec : EXCLUDED_SECRET_KEYS) if (existing.containsKey(sec)) PreferenceValue.fromStoredValue(existing.get(sec)).put(ed, sec);
        for (Map.Entry<String, PreferenceValue> e : values.entrySet()) if (!EXCLUDED_SECRET_KEYS.contains(e.getKey())) d.valueAdapter.putPhysical(ed, e.getKey(), e.getValue());
        return ed.commit();
    }

    private static boolean replaceStore(SharedPreferences prefs, Map<String, PreferenceValue> values) {
        SharedPreferences.Editor ed = prefs.edit().clear();
        for (Map.Entry<String, PreferenceValue> e : values.entrySet()) e.getValue().put(ed, e.getKey());
        return ed.commit();
    }

    private static boolean matchesStore(SharedPreferences prefs, Map<String, PreferenceValue> expected) {
        Map<String, ?> actual = prefs.getAll();
        if (!actual.keySet().equals(expected.keySet())) return false;
        for (Map.Entry<String, PreferenceValue> e : expected.entrySet()) if (!e.getValue().matches(actual.get(e.getKey()))) return false;
        return true;
    }

    private static ModuleResult verifyOrInspect(BackupModuleDescriptor d, SharedPreferences prefs, Map<String, PreferenceValue> expected,
            Set<String> prevKeys, boolean strict, String failureMessage) {
        Map<String, PreferenceValue> actual = captureModuleValues(d, prefs);
        List<KeyResult> keys = new ArrayList<>(); int applied = 0;
        for (Map.Entry<String, PreferenceValue> e : expected.entrySet()) {
            boolean ok = actual.containsKey(e.getKey()) && e.getValue().sameValue(actual.get(e.getKey()));
            if (strict && !ok) throw new RestoreOperationException(d.logicalId, e.getKey(), "Read-back value did not match");
            if (ok) applied++;
            keys.add(new KeyResult(e.getKey(), ok ? KeyStatus.RESTORED : KeyStatus.FAILED));
        }
        for (String pk : prevKeys) {
            if (EXCLUDED_SECRET_KEYS.contains(pk) || expected.containsKey(pk)) continue;
            boolean rem = !actual.containsKey(pk);
            if (strict && !rem) throw new RestoreOperationException(d.logicalId, pk, "Key expected to be removed is still present");
            if (rem) applied++;
            keys.add(new KeyResult(pk, rem ? KeyStatus.REMOVED : KeyStatus.FAILED));
        }
        return strict ? new ModuleResult(d.logicalId, d.displayName, ModuleStatus.SUCCESS, null, keys)
                : new ModuleResult(d.logicalId, d.displayName, applied > 0 ? ModuleStatus.PARTIAL : ModuleStatus.FAILED, failureMessage, keys);
    }

    private static ModuleResult previousValuesRestoredResult(BackupModuleDescriptor d, Map<String, PreferenceValue> expected, Set<String> prevKeys, Throwable failure) {
        String failedMod = failure instanceof RestoreOperationException op ? op.moduleId : null, failedKey = failure instanceof RestoreOperationException op ? op.key : null;
        Set<String> all = new LinkedHashSet<>(expected.keySet()); all.addAll(prevKeys);
        List<KeyResult> keys = new ArrayList<>();
        for (String k : all) keys.add(new KeyResult(k, d.logicalId.equals(failedMod) && k.equals(failedKey) ? KeyStatus.FAILED : KeyStatus.PREVIOUS_VALUE_RESTORED));
        return new ModuleResult(d.logicalId, d.displayName, ModuleStatus.PREVIOUS_VALUES_RESTORED, failure.getMessage(), keys);
    }

    private static SharedPreferences requiredStore(Map<String, SharedPreferences> stores, String name) {
        SharedPreferences p = stores == null ? null : stores.get(name); if (p == null) throw new IllegalArgumentException("Missing preference store: " + name); return p;
    }

    private static boolean synchronizeRemoteMirrors(Context context, Set<String> selectedModuleIds) {
        boolean ok = true;
        for (BackupModuleDescriptor d : MODULE_CATALOG) if (selectedModuleIds.contains(d.logicalId) && d.mirrorSynchronizer != null) ok &= d.mirrorSynchronizer.synchronize(context);
        return ok;
    }

    private static List<BackupModuleDescriptor> validatedCatalog(List<BackupModuleDescriptor> modules) {
        Set<String> ids = new LinkedHashSet<>(), names = new LinkedHashSet<>();
        for (BackupModuleDescriptor d : modules) {
            if (d.logicalId.trim().isEmpty() || d.displayName.trim().isEmpty() || d.physicalName.trim().isEmpty()) throw new IllegalStateException("Backup module catalog contains a blank value");
            if (!ids.add(d.logicalId)) throw new IllegalStateException("Duplicate backup module ID: " + d.logicalId);
            if (!names.add(d.physicalName)) throw new IllegalStateException("Duplicate backup preference store: " + d.physicalName);
        }
        return Collections.unmodifiableList(new ArrayList<>(modules));
    }

    static List<String> physicalStoreNames() {
        List<String> names = new ArrayList<>(MODULE_CATALOG.size());
        for (BackupModuleDescriptor d : MODULE_CATALOG) names.add(d.physicalName);
        return Collections.unmodifiableList(names);
    }

    public static final class BackupPlan {
        private final List<ModulePlan> modules;
        BackupPlan(List<ModulePlan> m) { this.modules = Collections.unmodifiableList(new ArrayList<>(m)); }
        public List<ModulePlan> getModules() { return modules; }
        public Set<String> getModuleIds() { Set<String> ids = new LinkedHashSet<>(); for (ModulePlan m : modules) ids.add(m.moduleId); return Collections.unmodifiableSet(ids); }
    }

    public static final class ModulePlan {
        private final String moduleId, moduleName; private final List<String> keys;
        ModulePlan(String id, String name, List<String> keys) { this.moduleId = id; this.moduleName = name; this.keys = Collections.unmodifiableList(new ArrayList<>(keys)); }
        public String getModuleId() { return moduleId; } public String getModuleName() { return moduleName; } public List<String> getKeys() { return keys; }
    }

    public static final class RestorePreview {
        private final List<ModuleChange> modules; private final int addedCount, changedCount, removedCount, unchangedCount;
        RestorePreview(List<ModuleChange> m, int a, int c, int r, int u) { this.modules = Collections.unmodifiableList(new ArrayList<>(m)); addedCount = a; changedCount = c; removedCount = r; unchangedCount = u; }
        public List<ModuleChange> getModules() { return modules; } public int getAddedCount() { return addedCount; } public int getChangedCount() { return changedCount; }
        public int getRemovedCount() { return removedCount; } public int getUnchangedCount() { return unchangedCount; } public int getDifferenceCount() { return addedCount + changedCount + removedCount; }
    }

    public static final class ModuleChange {
        private final String moduleId, moduleName; private final List<KeyChange> keys;
        ModuleChange(String id, String name, List<KeyChange> keys) { this.moduleId = id; this.moduleName = name; this.keys = Collections.unmodifiableList(new ArrayList<>(keys)); }
        public String getModuleId() { return moduleId; } public String getModuleName() { return moduleName; } public List<KeyChange> getKeys() { return keys; }
    }

    public enum ChangeStatus { ADDED, CHANGED, REMOVED, UNCHANGED }

    public static final class KeyChange {
        private final String key, currentValue, backupValue; private final ChangeStatus status;
        KeyChange(String k, ChangeStatus st, String cv, String bv) { key = k; status = st; currentValue = cv; backupValue = bv; }
        public String getKey() { return key; } public ChangeStatus getStatus() { return status; } public String getCurrentValue() { return currentValue; } public String getBackupValue() { return backupValue; }
    }

    public static final class RestoreResult {
        private final boolean success, partialSuccess, mirrorsSynchronized;
        private final int restoredStoreCount, failedModuleCount, restoredEntryCount;
        private final String errorMessage; private final List<ModuleResult> modules;
        RestoreResult(boolean s, boolean ps, int rsc, int fmc, int rec, boolean ms, String em, List<ModuleResult> mods) {
            success = s; partialSuccess = ps; restoredStoreCount = rsc; failedModuleCount = fmc; restoredEntryCount = rec;
            mirrorsSynchronized = ms; errorMessage = em; modules = Collections.unmodifiableList(new ArrayList<>(mods));
        }
        RestoreResult withMirrorsSynchronized(boolean v) { return new RestoreResult(success, partialSuccess, restoredStoreCount, failedModuleCount, restoredEntryCount, v, errorMessage, modules); }
        public boolean isSuccess() { return success; } public boolean isPartialSuccess() { return partialSuccess; }
        public int getRestoredStoreCount() { return restoredStoreCount; } public int getFailedModuleCount() { return failedModuleCount; }
        public int getRestoredEntryCount() { return restoredEntryCount; } public boolean areMirrorsSynchronized() { return mirrorsSynchronized; }
        public String getErrorMessage() { return errorMessage; } public List<ModuleResult> getModules() { return modules; }
    }

    public enum ModuleStatus { SUCCESS, PARTIAL, FAILED, PREVIOUS_VALUES_RESTORED }
    public enum KeyStatus { RESTORED, REMOVED, FAILED, PREVIOUS_VALUE_RESTORED }

    public static final class ModuleResult {
        private final String moduleId, moduleName, message; private final ModuleStatus status; private final List<KeyResult> keys;
        ModuleResult(String id, String name, ModuleStatus st, String msg, List<KeyResult> k) { moduleId = id; moduleName = name; status = st; message = msg; keys = Collections.unmodifiableList(new ArrayList<>(k)); }
        public String getModuleId() { return moduleId; } public String getModuleName() { return moduleName; } public ModuleStatus getStatus() { return status; }
        public String getMessage() { return message; } public List<KeyResult> getKeys() { return keys; }
    }

    public static final class KeyResult {
        private final String key; private final KeyStatus status;
        KeyResult(String key, KeyStatus status) { this.key = key; this.status = status; }
        public String getKey() { return key; } public KeyStatus getStatus() { return status; }
    }

    private static final class BackupModuleDescriptor {
        final String logicalId, displayName, physicalName; final ModuleValueAdapter valueAdapter; final MirrorSynchronizer mirrorSynchronizer;
        BackupModuleDescriptor(String id, String name, String pref, MirrorSynchronizer sync) { this(id, name, pref, IDENTITY_ADAPTER, sync); }
        BackupModuleDescriptor(String id, String name, String pref, ModuleValueAdapter va, MirrorSynchronizer sync) { logicalId = id; displayName = name; physicalName = pref; valueAdapter = va; mirrorSynchronizer = sync; }
    }

    private interface ModuleValueAdapter {
        PreferenceValue toPortable(String key, PreferenceValue value);
        void putPhysical(SharedPreferences.Editor editor, String key, PreferenceValue value);
    }

    private static final class IntSanitizingAdapter implements ModuleValueAdapter {
        private final String enabledKey, enabledErr, intErr; private final Set<String> intKeys; private final IntUnaryOperator sanitizer; private final boolean includeKeyInErr;
        IntSanitizingAdapter(String ek, String ee, Set<String> ik, IntUnaryOperator s, String ie, boolean inc) { enabledKey = ek; enabledErr = ee; intKeys = ik; sanitizer = s; intErr = ie; includeKeyInErr = inc; }

        @Override public PreferenceValue toPortable(String key, PreferenceValue value) {
            if (enabledKey.equals(key)) {
                if (TYPE_BOOLEAN.equals(value.type)) return value;
                if (TYPE_STRING.equals(value.type)) { if ("true".equals(value.value)) return new PreferenceValue(TYPE_BOOLEAN, Boolean.TRUE); if ("false".equals(value.value)) return new PreferenceValue(TYPE_BOOLEAN, Boolean.FALSE); }
                throw new IllegalArgumentException(enabledErr);
            }
            if (!intKeys.contains(key)) return value;
            String suffix = includeKeyInErr ? ": " + key : ""; int n;
            if (TYPE_INT.equals(value.type)) n = (Integer) value.value;
            else if (TYPE_STRING.equals(value.type)) { try { n = Integer.parseInt((String) value.value); } catch (NumberFormatException e) { throw new IllegalArgumentException(intErr + suffix, e); } }
            else throw new IllegalArgumentException(intErr + " type" + suffix);
            return new PreferenceValue(TYPE_INT, sanitizer.applyAsInt(n));
        }

        @Override public void putPhysical(SharedPreferences.Editor ed, String key, PreferenceValue value) { toPortable(key, value).put(ed, key); }
    }

    @FunctionalInterface private interface MirrorSynchronizer { boolean synchronize(Context context); }

    private static final class RestoreOperationException extends IllegalStateException {
        final String moduleId, key;
        RestoreOperationException(String moduleId, String key, String msg) { super(msg); this.moduleId = moduleId; this.key = key; }
    }

    private static final class PreferenceValue {
        final String type; final Object value;
        PreferenceValue(String type, Object value) { this.type = type; this.value = value; }

        static PreferenceValue fromStoredValue(Object v) {
            if (v instanceof Boolean) return new PreferenceValue(TYPE_BOOLEAN, v);
            if (v instanceof Integer) return new PreferenceValue(TYPE_INT, v);
            if (v instanceof Long) return new PreferenceValue(TYPE_LONG, v);
            if (v instanceof Float f) return new PreferenceValue(TYPE_FLOAT, Float.floatToRawIntBits(f));
            if (v instanceof String) return new PreferenceValue(TYPE_STRING, v);
            if (v instanceof Set<?> set) {
                Set<String> strings = new LinkedHashSet<>();
                for (Object item : set) { if (!(item instanceof String s)) throw new IllegalArgumentException("String Set contains a non-string value"); strings.add(s); }
                return new PreferenceValue(TYPE_STRING_SET, strings);
            }
            throw new IllegalArgumentException("Unsupported preference value type: " + (v == null ? "null" : v.getClass().getName()));
        }

        static PreferenceValue fromJson(JSONObject encoded) {
            String t = encoded.optString("type", "");
            return switch (t) {
                case TYPE_BOOLEAN -> { Object v = encoded.opt("value"); if (!(v instanceof Boolean)) throw new IllegalArgumentException("value must be a Boolean"); yield new PreferenceValue(TYPE_BOOLEAN, v); }
                case TYPE_INT -> { String s = reqStr(encoded, "value"); try { yield new PreferenceValue(TYPE_INT, Integer.parseInt(s)); } catch (NumberFormatException e) { throw new IllegalArgumentException("Invalid int: " + s, e); } }
                case TYPE_LONG -> { String s = reqStr(encoded, "value"); try { yield new PreferenceValue(TYPE_LONG, Long.parseLong(s)); } catch (NumberFormatException e) { throw new IllegalArgumentException("Invalid long: " + s, e); } }
                case TYPE_FLOAT -> { String hex = reqStr(encoded, "rawBitsHex"); if (!hex.matches("[0-9a-fA-F]{8}")) throw new IllegalArgumentException("Float rawBitsHex must contain 8 hex digits"); yield new PreferenceValue(TYPE_FLOAT, (int) Long.parseLong(hex, 16)); }
                case TYPE_STRING -> new PreferenceValue(TYPE_STRING, reqStr(encoded, "value"));
                case TYPE_STRING_SET -> {
                    JSONArray arr = encoded.optJSONArray("value"); if (arr == null) throw new IllegalArgumentException("String Set value must be an array");
                    Set<String> vals = new LinkedHashSet<>();
                    for (int i = 0; i < arr.length(); i++) { if (!(arr.opt(i) instanceof String s)) throw new IllegalArgumentException("String Set array contains a non-string value"); vals.add(s); }
                    yield new PreferenceValue(TYPE_STRING_SET, vals);
                }
                default -> throw new IllegalArgumentException("Unsupported preference value type: " + t);
            };
        }

        JSONObject toJson() throws JSONException {
            JSONObject enc = new JSONObject().put("type", type);
            switch (type) {
                case TYPE_BOOLEAN, TYPE_STRING -> enc.put("value", value);
                case TYPE_INT, TYPE_LONG -> enc.put("value", value.toString());
                case TYPE_FLOAT -> { int b = (Integer) value; enc.put("rawBitsHex", String.format(Locale.ROOT, "%08x", b)).put("display", Float.toString(Float.intBitsToFloat(b))); }
                case TYPE_STRING_SET -> enc.put("value", new JSONArray(sortedStrings(value)));
                default -> throw new IllegalStateException("Unknown type " + type);
            }
            return enc;
        }

        void put(SharedPreferences.Editor ed, String key) {
            switch (type) {
                case TYPE_BOOLEAN -> ed.putBoolean(key, (Boolean) value);
                case TYPE_INT -> ed.putInt(key, (Integer) value);
                case TYPE_LONG -> ed.putLong(key, (Long) value);
                case TYPE_FLOAT -> ed.putFloat(key, Float.intBitsToFloat((Integer) value));
                case TYPE_STRING -> ed.putString(key, (String) value);
                case TYPE_STRING_SET -> ed.putStringSet(key, new LinkedHashSet<>(castSet(value)));
                default -> throw new IllegalStateException("Unknown type " + type);
            }
        }

        boolean matches(Object stored) {
            if (TYPE_FLOAT.equals(type)) return stored instanceof Float f && Float.floatToRawIntBits(f) == (Integer) value;
            if (TYPE_STRING_SET.equals(type)) return stored instanceof Set<?> s && castSet(value).equals(s);
            return value.equals(stored);
        }

        boolean sameValue(PreferenceValue o) {
            if (o == null || !type.equals(o.type)) return false;
            return TYPE_STRING_SET.equals(type) ? castSet(value).equals(castSet(o.value)) : value.equals(o.value);
        }

        String displayValue() {
            String disp = switch (type) {
                case TYPE_FLOAT -> { int b = (Integer) value; yield Float.toString(Float.intBitsToFloat(b)) + " (0x" + String.format(Locale.ROOT, "%08x", b) + ")"; }
                case TYPE_STRING_SET -> "[" + String.join(", ", sortedStrings(value)) + "]";
                default -> String.valueOf(value);
            };
            return type + " · " + disp;
        }

        private static String reqStr(JSONObject o, String k) { Object v = o.opt(k); if (!(v instanceof String s)) throw new IllegalArgumentException(k + " must be a String"); return s; }
        @SuppressWarnings("unchecked") private static Set<String> castSet(Object v) { return (Set<String>) v; }
        private static List<String> sortedStrings(Object v) { List<String> l = new ArrayList<>(castSet(v)); l.sort(Comparator.naturalOrder()); return l; }
    }
}
