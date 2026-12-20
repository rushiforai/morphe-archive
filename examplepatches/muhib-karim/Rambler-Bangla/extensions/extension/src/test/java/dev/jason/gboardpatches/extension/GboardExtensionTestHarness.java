package dev.jason.gboardpatches.extension;
import static org.junit.Assert.*;
import android.app.Application;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.SharedPreferences;
import android.content.res.Resources;
import android.os.UserManager;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.shadow.api.Shadow;
import org.robolectric.shadows.ShadowUserManager;
import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettings;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettingsContract;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettingsTestHost;
/** Shared test harness for Robolectric, in-memory prefs, source contracts, and hosts (API 26+ safe). */
public final class GboardExtensionTestHarness {
    private static final ConcurrentHashMap<String, String> FILE_CACHE = new ConcurrentHashMap<>();
    private static final Path MODULE_ROOT = resolveModuleRoot();
    private GboardExtensionTestHarness() {}
    private static Path resolveModuleRoot() {
        Path direct = Paths.get("src/main/java");
        if (Files.isDirectory(direct)) return Paths.get("").toAbsolutePath();
        Path nested = Paths.get("extensions/extension/src/main/java");
        if (Files.isDirectory(nested)) return Paths.get("extensions/extension").toAbsolutePath();
        return Paths.get("").toAbsolutePath();
    }
    public static Path repoRoot() {
        Path parent = MODULE_ROOT.getParent();
        if (parent != null && "extensions".equals(String.valueOf(parent.getFileName()))) { return parent.getParent(); }
        return MODULE_ROOT;
    }
    public static Path modulePath(String relPath) { return MODULE_ROOT.resolve(relPath); }
    public static String readModuleFile(String relPath) {
        String cached = FILE_CACHE.get("M:" + relPath);
        if (cached != null) return cached;
        try {
            String text = new String(Files.readAllBytes(modulePath(relPath)), StandardCharsets.UTF_8).replace("\r\n", "\n");
            FILE_CACHE.putIfAbsent("M:" + relPath, text); return text;
        } catch (Exception e) { throw new AssertionError("Failed to read module file: " + relPath, e); }
    }
    public static String readRepoFile(String relPath) {
        String cached = FILE_CACHE.get("R:" + relPath);
        if (cached != null) return cached;
        try {
            String text = new String(Files.readAllBytes(repoRoot().resolve(relPath)), StandardCharsets.UTF_8).replace("\r\n", "\n");
            FILE_CACHE.putIfAbsent("R:" + relPath, text); return text;
        } catch (Exception e) { throw new AssertionError("Failed to read repo file: " + relPath, e); }
    }
    public static String readMainSource(String pkgRelPath) { return readModuleFile("src/main/java/dev/jason/gboardpatches/extension/" + pkgRelPath); }
    public static String extractMethod(String source, String signature) {
        int sigIdx = source.indexOf(signature); assertTrue("Missing method signature: " + signature, sigIdx >= 0);
        int bodyStart = source.indexOf('{', sigIdx);
        assertTrue("Missing method body start: " + signature, bodyStart >= 0); int depth = 0;
        for (int i = bodyStart; i < source.length(); i++) {
            char ch = source.charAt(i);
            if (ch == '{') depth++;
            else if (ch == '}' && --depth == 0) return source.substring(sigIdx, i + 1);
        }
        throw new AssertionError("Unterminated method body: " + signature);
    }
    public static void assertOccursInOrder(String source, String... snippets) {
        int prev = -1; String prevSnippet = null;
        for (String snippet : snippets) {
            int idx = source.indexOf(snippet); assertTrue("Missing snippet: " + snippet, idx >= 0);
            if (prev >= 0) { assertTrue("Expected order: " + prevSnippet + " before " + snippet, prev < idx); }
            prev = idx; prevSnippet = snippet;
        }
    }
    public static void assertContainsAll(String source, String... tokens) {
        for (String token : tokens) { assertTrue("Missing token: " + token, source.contains(token)); }
    }
    public static void assertContainsNone(String source, String... tokens) {
        for (String token : tokens) { assertFalse("Unexpected token: " + token, source.contains(token)); }
    }
    public static Application unlockedApp() { Application app = RuntimeEnvironment.getApplication(); setUserUnlocked(app, true); return app; }
    public static void setUserUnlocked(Context context, boolean unlocked) {
        if (context == null) return;
        UserManager um = (UserManager) context.getSystemService(Context.USER_SERVICE);
        if (um != null) { ShadowUserManager shadow = Shadow.extract(um); shadow.setUserUnlocked(unlocked); }
    }
    public static void resetSettings(Context context) {
        GboardPatchesSettings.setStorage(null);
        if (context != null) {
            SharedPreferences prefs = GboardPatchesSettings.preferencesOrNull(context);
            if (prefs != null) prefs.edit().clear().commit();
        }
    }
    public static Context loaderContext(Context base, ClassLoader loader) {
        return new ContextWrapper(base) {
            @Override public ClassLoader getClassLoader() { return loader; }
        };
    }
    public static Context prefsContext(SharedPreferences prefs) { return prefsContext(null, prefs, null); }
    public static Context prefsContext(Context base, SharedPreferences prefs) { return prefsContext(base, prefs, null); }
    public static Context prefsContext(Context base, SharedPreferences prefs, ClassLoader loader) {
        return new ContextWrapper(base) {
            @Override public Context getApplicationContext() { return this; }
            @Override public SharedPreferences getSharedPreferences(String name, int mode) { return prefs; }
            @Override public Resources getResources() { return base != null ? base.getResources() : Resources.getSystem(); }
            @Override public String getPackageName() { return base != null ? base.getPackageName() : "dev.jason.gboardpatches.test"; }
            @Override public ClassLoader getClassLoader() {
                return loader != null ? loader : (base != null ? base.getClassLoader() : getClass().getClassLoader());
            }
        };
    }
    public static Object getStaticField(Class<?> cls, String name) {
        try { Field f = cls.getDeclaredField(name); f.setAccessible(true); return f.get(null); } catch (Exception e) { throw new AssertionError(e); }
    }
    public static void setStaticField(Class<?> cls, String name, Object value) {
        try { Field f = cls.getDeclaredField(name); f.setAccessible(true); f.set(null, value); } catch (Exception e) { throw new AssertionError(e); }
    }
    /** In-memory SharedPreferences with change listeners, edit counting, and atomic apply failure injection. */
    public static class InMemoryPrefs implements SharedPreferences {
        public final Map<String, Object> values = new LinkedHashMap<>();
        private final CopyOnWriteArrayList<OnSharedPreferenceChangeListener> listeners = new CopyOnWriteArrayList<>(); private int editCalls;
        private int applyCount; private int commitCount; private int getAllCount; private int failOnApplyNumber = Integer.MAX_VALUE; private boolean failCommit;
        private boolean failNextCommit; private boolean strictTypes;
        public void setFailOnApplyNumber(int n) { this.failOnApplyNumber = n; }
        public void setFailCommit(boolean fail) { this.failCommit = fail; }
        public void setFailNextCommit(boolean fail) { this.failNextCommit = fail; }
        public InMemoryPrefs strict() { this.strictTypes = true; return this; }
        public int getEditCalls() { return editCalls; }
        public int getApplyCount() { return applyCount; }
        public int getCommitCount() { return commitCount; }
        public int getGetAllCount() { return getAllCount; }
        protected void onBeforeApply() {
            applyCount++;
            if (applyCount == failOnApplyNumber) throw new RuntimeException("Injected apply failure");
        }
        @Override public Map<String, ?> getAll() { getAllCount++; return Collections.unmodifiableMap(new HashMap<>(values)); }
        @Override public String getString(String k, String def) {
            Object v = values.get(k);
            if (v == null) return def;
            if (v instanceof String) return (String) v;
            if (strictTypes) throw new ClassCastException(v.getClass().getName());
            return def;
        }
        @Override @SuppressWarnings("unchecked") public Set<String> getStringSet(String k, Set<String> def) {
            Object v = values.get(k);
            if (v == null) return def;
            if (v instanceof Set<?>) return new HashSet<>((Set<String>) v);
            if (strictTypes) throw new ClassCastException(v.getClass().getName());
            return def;
        }
        @Override public int getInt(String k, int def) {
            Object v = values.get(k);
            if (v == null) return def;
            if (v instanceof Number) return ((Number) v).intValue();
            if (strictTypes) throw new ClassCastException(v.getClass().getName());
            return def;
        }
        @Override public long getLong(String k, long def) {
            Object v = values.get(k);
            if (v == null) return def;
            if (v instanceof Number) return ((Number) v).longValue();
            if (strictTypes) throw new ClassCastException(v.getClass().getName());
            return def;
        }
        @Override public float getFloat(String k, float def) {
            Object v = values.get(k);
            if (v == null) return def;
            if (v instanceof Number) return ((Number) v).floatValue();
            if (strictTypes) throw new ClassCastException(v.getClass().getName());
            return def;
        }
        @Override public boolean getBoolean(String k, boolean def) {
            Object v = values.get(k);
            if (v == null) return def;
            if (v instanceof Boolean) return (Boolean) v;
            if (strictTypes) throw new ClassCastException(v.getClass().getName());
            return def;
        }
        @Override public boolean contains(String k) { return values.containsKey(k); }
        @Override public void registerOnSharedPreferenceChangeListener(OnSharedPreferenceChangeListener l) { if (l != null) listeners.addIfAbsent(l); }
        @Override public void unregisterOnSharedPreferenceChangeListener(OnSharedPreferenceChangeListener l) { listeners.remove(l); }
        @Override public Editor edit() {
            editCalls++;
            return new Editor() {
                private final Map<String, Object> pending = new LinkedHashMap<>(); private final Set<String> removals = new HashSet<>();
                private boolean clearRequested;
                @Override public Editor putString(String k, String v) { pending.put(k, v); removals.remove(k); return this; }
                @Override public Editor putStringSet(String k, Set<String> v) {
                    pending.put(k, v != null ? new HashSet<>(v) : null); removals.remove(k); return this;
                }
                @Override public Editor putInt(String k, int v) { pending.put(k, Integer.valueOf(v)); removals.remove(k); return this; }
                @Override public Editor putLong(String k, long v) { pending.put(k, Long.valueOf(v)); removals.remove(k); return this; }
                @Override public Editor putFloat(String k, float v) { pending.put(k, Float.valueOf(v)); removals.remove(k); return this; }
                @Override public Editor putBoolean(String k, boolean v) { pending.put(k, Boolean.valueOf(v)); removals.remove(k); return this; }
                @Override public Editor remove(String k) { removals.add(k); pending.remove(k); return this; }
                @Override public Editor clear() { clearRequested = true; pending.clear(); removals.clear(); return this; }
                @Override public boolean commit() {
                    commitCount++;
                    if (failCommit) return false;
                    if (failNextCommit) { failNextCommit = false; return false; }
                    flushPending(); return true;
                }
                @Override public void apply() { onBeforeApply(); flushPending(); }
                private void flushPending() {
                    List<String> changed = new ArrayList<>();
                    if (clearRequested) { values.clear(); changed.add(null); }
                    for (String k : removals) { if (values.remove(k) != null) changed.add(k); }
                    for (Map.Entry<String, Object> e : pending.entrySet()) {
                        if (e.getValue() == null) values.remove(e.getKey());
                        else values.put(e.getKey(), e.getValue());
                        changed.add(e.getKey());
                    }
                    for (OnSharedPreferenceChangeListener l : listeners) { for (String k : changed) l.onSharedPreferenceChanged(InMemoryPrefs.this, k); }
                }
            };
        }
    }
    /** SharedPreferences implementation that fails every read/edit call for fail-closed tests. */
    public static final class ThrowingPrefs implements SharedPreferences {
        private static RuntimeException boom() { return new IllegalStateException("settings read failure"); }
        @Override public Map<String, ?> getAll() { throw boom(); }
        @Override public String getString(String k, String d) { throw boom(); }
        @Override public Set<String> getStringSet(String k, Set<String> d) { throw boom(); }
        @Override public int getInt(String k, int d) { throw boom(); }
        @Override public long getLong(String k, long d) { throw boom(); }
        @Override public float getFloat(String k, float d) { throw boom(); }
        @Override public boolean getBoolean(String k, boolean d) { throw boom(); }
        @Override public boolean contains(String k) { throw boom(); }
        @Override public Editor edit() { throw boom(); }
        @Override public void registerOnSharedPreferenceChangeListener(OnSharedPreferenceChangeListener l) {}
        @Override public void unregisterOnSharedPreferenceChangeListener(OnSharedPreferenceChangeListener l) {}
    }
    /** ClassLoader defining synthetic ASM classes in-memory before delegating to parent. */
    public static final class ByteClassLoader extends ClassLoader {
        private final Map<String, byte[]> defs;
        public ByteClassLoader(ClassLoader parent, Map<String, byte[]> defs) { super(parent); this.defs = defs; }
        @Override protected Class<?> loadClass(String name, boolean resolve) throws ClassNotFoundException {
            synchronized (this) {
                Class<?> c = findLoadedClass(name);
                if (c == null) {
                    byte[] bytes = defs.get(name); c = bytes != null ? defineClass(name, bytes, 0, bytes.length) : super.loadClass(name, false);
                }
                if (resolve) resolveClass(c);
                return c;
            }
        }
    }
    /** Capturing settings host extending GboardPatchesSettingsTestHost with full dialog/SAF/intent capture. */
    public static class TestHost extends GboardPatchesSettingsTestHost {
        public final InMemoryPrefs prefs; public int refreshes; public String[] choiceLabels; public String[] choiceValues; public String choiceCurrent;
        public String choiceCustomValue; public Runnable choiceCustomAction; public GboardPatchesSettingsContract.StringValueConsumer choiceConsumer;
        public GboardPatchesSettingsContract.StringListConsumer multiChoiceConsumer; public boolean[] multiChoiceSelected;
        public GboardPatchesSettingsContract.PositiveIntegerConsumer intConsumer; public int intInitial;
        public GboardPatchesSettingsContract.TextValueConsumer textConsumer; public String textInitial;
        public GboardPatchesSettingsContract.PreviewSpec previewSpec; public String createdDocName; public String createdDocMime;
        public String createdDocText; public Runnable createdDocCompletion; public byte[] createdBinaryData; public Runnable createdBinaryCompletion;
        public GboardPatchesSettingsContract.StringValueConsumer openTextConsumer;
        public GboardPatchesSettingsContract.BinaryDocumentConsumer openBinaryConsumer; public String initialTreeUri;
        public GboardPatchesSettingsContract.StringValueConsumer treeConsumer; public String lastMessage; public String externalUrl;
        public int openedHeaderId; public boolean openedAllFilesAccess; public boolean openedBatteryOptimizationSettings; public boolean requestedRestart;
        public int restartCount; public GboardPatchesSettingsContract.Feature openedFeature;
        public TestHost() { super(null); this.prefs = null; }
        public TestHost(Context ctx) { super(ctx); this.prefs = null; }
        public TestHost(InMemoryPrefs prefs) { super(prefsContext(null, prefs, GboardExtensionTestHarness.class.getClassLoader())); this.prefs = prefs; }
        public TestHost(SharedPreferences prefs) {
            super(prefsContext(null, prefs, GboardExtensionTestHarness.class.getClassLoader()));
            this.prefs = prefs instanceof InMemoryPrefs ? (InMemoryPrefs) prefs : null;
        }
        @Override public void refresh() { super.refresh(); refreshes++; }
        @Override public void openFeature(GboardPatchesSettingsContract.Feature f) { super.openFeature(f); openedFeature = f; }
        @Override public void openExternalUrl(String url) { externalUrl = url; }
        @Override public void openTargetSettingsHeader(int id) { openedHeaderId = id; }
        @Override public void showChoiceDialog(String t, String[] l, String[] v, String cur, String custV, Runnable custA, GboardPatchesSettingsContract.StringValueConsumer vc) {
            choiceLabels = l; choiceValues = v; choiceCurrent = cur; choiceCustomValue = custV; choiceCustomAction = custA; choiceConsumer = vc;
        }
        @Override public void showMultiChoiceDialog(String t, String[] l, String[] v, boolean[] sel, String pl, GboardPatchesSettingsContract.StringListConsumer vc) {
            choiceLabels = l; choiceValues = v; multiChoiceSelected = sel; multiChoiceConsumer = vc;
        }
        @Override public void showPositiveIntegerDialog(String t, String h, int init, GboardPatchesSettingsContract.PositiveIntegerConsumer c) {
            intInitial = init; intConsumer = c;
        }
        @Override public void showTextInputDialog(String t, String h, String init, GboardPatchesSettingsContract.TextValueConsumer c) {
            textInitial = init; textConsumer = c;
        }
        @Override public void showPreviewDialog(GboardPatchesSettingsContract.PreviewSpec s) { previewSpec = s; }
        @Override public void createTextDocument(String f, String m, String txt, Runnable ca) {
            createdDocName = f; createdDocMime = m; createdDocText = txt; createdDocCompletion = ca;
        }
        @Override public void openTextDocument(String[] m, GboardPatchesSettingsContract.StringValueConsumer vc) { openTextConsumer = vc; }
        @Override public void createBinaryDocument(String f, String m, byte[] d, Runnable ca) {
            createdDocName = f; createdDocMime = m; createdBinaryData = d; createdBinaryCompletion = ca;
        }
        @Override public void openBinaryDocument(String[] m, GboardPatchesSettingsContract.BinaryDocumentConsumer dc) { openBinaryConsumer = dc; }
        @Override public void openBinaryDocument(String[] m, int maxBytes, GboardPatchesSettingsContract.BinaryDocumentConsumer dc) {
            openBinaryConsumer = dc;
        }
        @Override public void openDocumentTree(String uri, GboardPatchesSettingsContract.StringValueConsumer vc) {
            initialTreeUri = uri; treeConsumer = vc;
        }
        @Override public void openAllFilesAccessSettings(String msg) { openedAllFilesAccess = true; lastMessage = msg; }
        @Override public void openBatteryOptimizationSettings(String msg) { openedBatteryOptimizationSettings = true; lastMessage = msg; }
        @Override public void requestTargetRestart() { requestedRestart = true; restartCount++; }
        @Override public void showMessage(String msg) { lastMessage = msg; }
    }
}
