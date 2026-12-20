package dev.jason.gboardpatches.extension.clipboard;

import android.content.*;
import android.database.Cursor;
import android.net.Uri;
import android.util.Log;
import android.view.*;
import android.widget.TextView;
import dev.jason.gboardpatches.extension.core.GboardReflect;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettings;
import java.lang.ref.WeakReference;
import java.lang.reflect.*;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;

@SuppressWarnings({"unchecked", "unused"})
final class GboardClipboardRuntimeSupport {
    interface ThrowingSupplier<T> { T get() throws Throwable; }
    interface ThrowingRunnable { void run() throws Throwable; }
    private interface PrefReader<T> { T read(SharedPreferences p); }

    static final String TAG = "GboardClipboard", LOG_PREFIX = "[gboard-clipboard]";
    static final String CLIPBOARD_LOADER_CALLABLE_CLASS = "fpn", CLIPBOARD_ADAPTER_CLASS = "fqn", CLIPBOARD_VIEW_HOLDER_CLASS = "fql";
    static final long MINUTE_MS = 60_000L, INFINITE_TTL_MS = -1L, STOCK_CLIPBOARD_TTL_MS = 3_600_000L, COUNTDOWN_UPDATE_INTERVAL_MS = 1_000L;
    static final int INFINITE_TTL_MINUTES = -1, INFINITE_MAX_COUNT = -1, DEFAULT_TTL_MINUTES = 60, DEFAULT_MAX_COUNT = 100, DEFAULT_PREVIEW_LINES = 5;
    static final int STOCK_CLIPBOARD_MAX_COUNT = 100, STOCK_CLIPBOARD_PRUNE_TRIGGER = 120, STOCK_CLIPBOARD_GROUP_LIMIT = 5, STOCK_CLIPBOARD_CONTENT_MAX_LINES = 5;
    static final int LAST_VISIBLE_TIMESTAMP_PREF_RES_ID = 0x7f14091c;
    static final String[] CURSOR_COUNT_PROJECTION = { "_id", "timestamp", "item_type", "uri" };
    static final String STOCK_SELECTION_RECENT_PINNED_SPECIAL =
            "((item_type & 1) = 0 AND (item_type & 2) = 0 AND timestamp >= ?) OR ((item_type & 1) != 0) OR ((item_type & 1) = 0 AND (item_type & 2) != 0)";
    static final String SELECTION_TIMESTAMP_EQUALS = "timestamp = ?", SORT_TIMESTAMP_DESC = "timestamp DESC";

    private static volatile Class<?> cachedEpochMilliOwner;
    private static volatile Method cachedEpochMilliMethod;
    private volatile Context applicationContext;
    private volatile Field clipboardKeyboardContextField;

    private final Map<ClassLoader, ReflectionHandles> handlesByLoader = Collections.synchronizedMap(new WeakHashMap<>());
    final Map<TextView, CountdownBinding> activeCountdownByTextView = Collections.synchronizedMap(new WeakHashMap<>());
    final Map<TextView, WeakReference<CountdownBinding>> detachedCountdownByTextView = Collections.synchronizedMap(new WeakHashMap<>());
    final Map<TextView, Integer> activeMaxLinesOverrideByTextView = Collections.synchronizedMap(new WeakHashMap<>());
    final Map<Object, OrderIndexRefreshState> orderIndexRefreshStateByAdapter = Collections.synchronizedMap(new WeakHashMap<>());
    final AtomicInteger loaderInvocationCount = new AtomicInteger(), pruneInvocationCount = new AtomicInteger(), trimInvocationCount = new AtomicInteger(),
            countdownBindCount = new AtomicInteger(), textMaxLinesPatchCount = new AtomicInteger(), cardPreviewLimitCount = new AtomicInteger(), sensitiveContentRevealCount = new AtomicInteger();

    <T> T runSafely(String action, ThrowingSupplier<T> supplier, T fallback) {
        try { return supplier.get(); } catch (Throwable t) { logWarn("Failed to " + action, t); return fallback; }
    }
    void runSafely(String action, ThrowingRunnable r) {
        try { r.run(); } catch (Throwable t) { logWarn("Failed to " + action, t); }
    }

    private <T> T readPref(String action, PrefReader<T> reader, T fallback) {
        return runSafely(action, () -> { SharedPreferences p = clipboardPreferences(applicationContext()); return p == null ? fallback : reader.read(p); }, fallback);
    }

    boolean isClipboardEnabled() { return readPref("read clipboard enabled preference", GboardClipboardSettings::readClipboardEnabled, Boolean.FALSE); }
    boolean shouldShowExpiryCountdown() { return readPref("read clipboard countdown preference", GboardClipboardSettings::readClipboardShowCountdown, Boolean.FALSE); }
    boolean shouldShowCreationTime() { return readPref("read clipboard creation time preference", GboardClipboardSettings::readClipboardShowCreationTime, Boolean.FALSE); }

    int configuredRetentionTtlMinutes() {
        return readPref("read clipboard retention ttl preference", p -> {
            long ttlMs = GboardClipboardSettings.readClipboardTtlMs(p);
            return ttlMs == INFINITE_TTL_MS ? INFINITE_TTL_MINUTES : sanitizeRetentionTtlMinutes((int) (ttlMs / MINUTE_MS));
        }, DEFAULT_TTL_MINUTES);
    }

    int configuredMaxCount() { return readPref("read clipboard max count preference", p -> sanitizeMaxCount(GboardClipboardSettings.readClipboardMaxCount(p)), DEFAULT_MAX_COUNT); }
    int configuredPreviewLines() { return readPref("read clipboard preview lines preference", p -> sanitizeContentMaxLines(GboardClipboardSettings.readClipboardContentMaxLines(p)), DEFAULT_PREVIEW_LINES); }
    int configuredColumnCount() { return readPref("read clipboard column count preference", p -> sanitizeClipboardColumnCount(GboardClipboardSettings.readClipboardColumnCount(p)), GboardClipboardSettings.DEFAULT_CLIPBOARD_COLUMN_COUNT); }

    void registerApplicationContext(Context ctx) { if (ctx != null) { Context app = ctx.getApplicationContext(); if (app != null) applicationContext = app; } }

    RuntimeSettings runtimeSettings() {
        SharedPreferences preferences = clipboardPreferences(applicationContext());
        if (preferences == null || !GboardClipboardSettings.readClipboardEnabled(preferences)) return RuntimeSettings.stockDefaults(false);
        return new RuntimeSettings(true, GboardClipboardSettings.readClipboardShowCountdown(preferences), GboardClipboardSettings.readClipboardShowCreationTime(preferences),
                GboardClipboardSettings.readClipboardShowOrderIndex(preferences), GboardClipboardSettings.readClipboardShowSensitiveContent(preferences),
                GboardClipboardSettings.readClipboardCardPreviewLimitEnabled(preferences), sanitizeOrderIndexMode(GboardClipboardSettings.readClipboardOrderIndexMode(preferences)),
                GboardClipboardSettings.readClipboardTtlMs(preferences), sanitizeMaxCount(GboardClipboardSettings.readClipboardMaxCount(preferences)),
                sanitizeContentMaxLines(GboardClipboardSettings.readClipboardContentMaxLines(preferences)));
    }

    void registerContextFromReceiver(Object receiver) throws Throwable {
        if (receiver == null) return;
        ReflectionHandles h = reflectionHandles(receiver.getClass().getClassLoader());
        Context ctx = adapterContext(h, receiver);
        if (ctx == null) ctx = loaderContext(h, receiver);
        if (ctx == null) ctx = pruneContext(h, receiver);
        registerApplicationContext(ctx);
    }

    Context runtimeContext(Object receiver) throws Throwable {
        if (receiver == null) return null;
        Field field = clipboardKeyboardContextField;
        if (field == null || !field.getDeclaringClass().isInstance(receiver)) {
            field = GboardReflect.findField(receiver.getClass(), "z");
            if (field == null || field.getType() != Context.class
                    || !field.getDeclaringClass().getName().equals("com.google.android.libraries.inputmethod.keyboard.impl.AbstractKeyboard")) return null;
            clipboardKeyboardContextField = field;
        }
        return asContext(field.get(receiver));
    }

    ReflectionHandles reflectionHandles(ClassLoader loader) throws Throwable {
        synchronized (handlesByLoader) {
            ReflectionHandles c = handlesByLoader.get(loader);
            if (c != null) return c;
            ReflectionHandles created = new ReflectionHandles(loader);
            handlesByLoader.put(loader, created);
            return created;
        }
    }

    Context loaderContext(ReflectionHandles h, Object r) throws Throwable {
        if (r == null || !h.loaderCallableOwnerField.getDeclaringClass().isInstance(r)) return null;
        Object loader = h.loaderCallableOwnerField.get(r);
        return loader != null && h.loaderContextField.getDeclaringClass().isInstance(loader) ? asContext(h.loaderContextField.get(loader)) : null;
    }

    Context pruneContext(ReflectionHandles h, Object r) throws Throwable {
        return r != null && h.dataHandlerContextField.getDeclaringClass().isInstance(r) ? asContext(h.dataHandlerContextField.get(r)) : null;
    }

    Context adapterContext(ReflectionHandles h, Object r) throws Throwable {
        return r != null && h.adapterContextField.getDeclaringClass().isInstance(r) ? asContext(h.adapterContextField.get(r)) : null;
    }

    private static Context asContext(Object v) { return v instanceof Context c ? c : null; }

    Context applicationContext() {
        Context ctx = applicationContext;
        if (ctx != null) return ctx;
        ctx = reflectedApplicationContext("android.app.ActivityThread", "currentApplication");
        if (ctx == null) ctx = reflectedApplicationContext("android.app.AppGlobals", "getInitialApplication");
        if (ctx != null) applicationContext = ctx;
        return ctx;
    }

    private SharedPreferences clipboardPreferences(Context ctx) { return GboardPatchesSettings.credentialOnlyPreferencesOrNull(ctx, GboardClipboardSettings.PREF_FILE); }

    long readLastVisibleTimestamp(ReflectionHandles h, Context ctx) throws Throwable {
        Object v = h.preferenceReadLongMethod.invoke(h.preferencesAccessorMethod.invoke(null, ctx), LAST_VISIBLE_TIMESTAMP_PREF_RES_ID, 0L);
        return v instanceof Long l ? l : 0L;
    }
    void writeLastVisibleTimestamp(ReflectionHandles h, Context ctx, long v) throws Throwable {
        h.preferenceWriteLongMethod.invoke(h.preferencesAccessorMethod.invoke(null, ctx), LAST_VISIBLE_TIMESTAMP_PREF_RES_ID, v);
    }
    long readPrimaryTimestamp(ReflectionHandles h, Context ctx) throws Throwable {
        Object v = h.primaryTimestampReadMethod.invoke(null, ctx); return v instanceof Long l ? l : 0L;
    }
    Uri createClipboardUri(ReflectionHandles h, Context ctx) throws Throwable {
        Object v = h.createClipboardUriMethod.invoke(null, ctx, 2, -1L); return v instanceof Uri u ? u : null;
    }
    Cursor queryItemTypeCursor(ReflectionHandles h, Object dh, Uri uri, int type) throws Throwable {
        Object v = h.dataHandlerQueryByItemTypeMethod.invoke(dh, uri, type); return v instanceof Cursor c ? c : null;
    }
    int queryItemTypeCount(ReflectionHandles h, Object dh, Uri uri, int type) throws Throwable {
        Cursor c = null; try { c = queryItemTypeCursor(h, dh, uri, type); return safeCursorCount(c); } finally { closeQuietly(c); }
    }
    int queryCursorCount(Context ctx, Uri uri, String sel, String[] args) {
        Cursor c = null; try { c = queryCursor(ctx, uri, CURSOR_COUNT_PROJECTION, sel, args, SORT_TIMESTAMP_DESC); return safeCursorCount(c); } finally { closeQuietly(c); }
    }
    Cursor queryCursor(Context ctx, Uri uri, String[] proj, String sel, String[] args, String sort) {
        return ctx == null || uri == null ? null : ctx.getContentResolver().query(uri, proj, sel, args, sort);
    }
    int safeCursorCount(Cursor c) { return c == null || c.isClosed() ? 0 : c.getCount(); }
    void closeQuietly(Cursor c) { if (c != null) try { c.close(); } catch (RuntimeException ignored) { } }
    long clipId(ReflectionHandles h, Object clip) throws Throwable { return h.clipIdField.getLong(clip); }
    long clipTimestamp(ReflectionHandles handles, Object clip) throws Throwable { return timestampToEpochMillis(handles.clipTimestampField.get(clip)); }
    static boolean isHeaderOrNull(ReflectionHandles h, Object item) { return item == null || item == h.recentHeader || item == h.pinnedHeader || item == h.specialHeader; }

    static long timestampToEpochMillis(Object value) throws Throwable {
        if (value instanceof Number n) return n.longValue();
        if (value == null) throw new ReflectiveOperationException("clipboard timestamp is null");
        Object result = resolveToEpochMilliMethod(value.getClass()).invoke(value);
        if (result instanceof Number n) return n.longValue();
        throw new ReflectiveOperationException("clipboard timestamp is not epoch-millis compatible");
    }

    private static Method resolveToEpochMilliMethod(Class<?> type) throws NoSuchMethodException {
        if (cachedEpochMilliOwner == type && cachedEpochMilliMethod != null) return cachedEpochMilliMethod;
        Method m = GboardReflect.findMethod(type, "toEpochMilli");
        if (m == null || m.getDeclaringClass() != type) throw new NoSuchMethodException(type.getName() + ".toEpochMilli");
        cachedEpochMilliOwner = type; cachedEpochMilliMethod = m; return m;
    }

    int clipItemType(ReflectionHandles h, Object clip) throws Throwable { return h.clipModelItemTypeField.getInt(h.clipModelField.get(clip)); }
    boolean isPinned(ReflectionHandles h, Object clip) throws Throwable { return Boolean.TRUE.equals(h.clipIsPinnedMethod.invoke(clip)); }
    boolean isSpecial(ReflectionHandles h, Object clip) throws Throwable { return Boolean.TRUE.equals(h.clipIsSpecialMethod.invoke(clip)); }

    String describeClips(ReflectionHandles h, List<Object> clips, int start, int endExclusive, int limit) throws Throwable {
        if (clips == null || start >= Math.min(endExclusive, clips.size())) return "[]";
        int stop = Math.min(endExclusive, clips.size());
        List<String> rows = new ArrayList<>();
        for (int i = start; i < stop && rows.size() < limit; i++) {
            Object clip = clips.get(i);
            rows.add("{id=" + clipId(h, clip) + ", ts=" + clipTimestamp(h, clip) + ", pinned=" + isPinned(h, clip) + ", itemType=" + clipItemType(h, clip) + "}");
        }
        return rows.toString();
    }

    int sanitizeRetentionTtlMinutes(int m) { return m == INFINITE_TTL_MINUTES ? m : (m > 0 ? m : DEFAULT_TTL_MINUTES); }
    int sanitizeMaxCount(int m) { return m == INFINITE_MAX_COUNT ? m : (m > 0 ? m : DEFAULT_MAX_COUNT); }
    int sanitizeContentMaxLines(int v) { return v > 0 ? v : DEFAULT_PREVIEW_LINES; }
    int sanitizeClipboardColumnCount(int v) { return v >= GboardClipboardSettings.CLIPBOARD_COLUMN_COUNT_MIN && v <= GboardClipboardSettings.CLIPBOARD_COLUMN_COUNT_MAX ? v : GboardClipboardSettings.DEFAULT_CLIPBOARD_COLUMN_COUNT; }
    String sanitizeOrderIndexMode(String v) { return GboardClipboardSettings.CLIPBOARD_ORDER_INDEX_MODE_OLDEST_FIRST.equals(v) ? GboardClipboardSettings.CLIPBOARD_ORDER_INDEX_MODE_OLDEST_FIRST : GboardClipboardSettings.CLIPBOARD_ORDER_INDEX_MODE_NEWEST_FIRST; }

    void logInfo(String msg) { Log.i(TAG, msg); }
    void logWarn(String msg, Throwable t) { Log.w(TAG, msg, t); }
    void logLimited(AtomicInteger counter, int limit, String msg) { int n = counter.incrementAndGet(); if (n <= limit) logInfo(msg + " [count=" + n + "]"); }

    private Context reflectedApplicationContext(String className, String methodName) {
        Class<?> owner = GboardReflect.classOrNull(className, null);
        Method m = owner == null ? null : GboardReflect.findMethod(owner, methodName);
        return m == null ? null : asContext(GboardReflect.invoke(m, null));
    }

    static final class ClipSections { final List<Object> recent, pinned, special; ClipSections(List<Object> r, List<Object> p, List<Object> s) { recent = r; pinned = p; special = s; } }

    static final class LoaderAssembly {
        final List<Object> result, visibleRecent; final int visibleRecentCount, visiblePinnedCount, visibleSpecialCount; final boolean primaryInserted;
        LoaderAssembly(List<Object> result, List<Object> visibleRecent, int visiblePinnedCount, int visibleSpecialCount, boolean primaryInserted) {
            this.result = result; this.visibleRecent = visibleRecent; this.visibleRecentCount = visibleRecent.size();
            this.visiblePinnedCount = visiblePinnedCount; this.visibleSpecialCount = visibleSpecialCount; this.primaryInserted = primaryInserted;
        }
    }

    static final class RuntimeSettings {
        final boolean enabled, showExpiryCountdown, showCreationTime, showOrderIndex, showSensitiveClipboardContent, cardPreviewLimitEnabled;
        final String clipboardOrderIndexMode; final long clipboardTtlMs; final int clipboardMaxCount, clipboardContentMaxLines, clipboardGroupLimit;

        RuntimeSettings(boolean enabled, boolean showExpiryCountdown, boolean showCreationTime, boolean showOrderIndex, boolean showSensitiveClipboardContent,
                boolean cardPreviewLimitEnabled, String clipboardOrderIndexMode, long clipboardTtlMs, int clipboardMaxCount, int clipboardContentMaxLines) {
            this.enabled = enabled; this.showExpiryCountdown = showExpiryCountdown; this.showCreationTime = showCreationTime;
            this.showOrderIndex = showOrderIndex; this.showSensitiveClipboardContent = showSensitiveClipboardContent;
            this.cardPreviewLimitEnabled = cardPreviewLimitEnabled; this.clipboardOrderIndexMode = clipboardOrderIndexMode;
            this.clipboardTtlMs = clipboardTtlMs; this.clipboardMaxCount = clipboardMaxCount; this.clipboardContentMaxLines = clipboardContentMaxLines;
            this.clipboardGroupLimit = clipboardMaxCount < 0 ? Integer.MAX_VALUE : Math.max(1, clipboardMaxCount);
        }

        static RuntimeSettings stockDefaults(boolean enabled) {
            return new RuntimeSettings(enabled, false, false, false, false, false,
                    GboardClipboardSettings.DEFAULT_CLIPBOARD_ORDER_INDEX_MODE, STOCK_CLIPBOARD_TTL_MS, STOCK_CLIPBOARD_MAX_COUNT, STOCK_CLIPBOARD_CONTENT_MAX_LINES);
        }
    }

    static final class CountdownBinding implements Runnable, View.OnAttachStateChangeListener, ViewTreeObserver.OnGlobalLayoutListener, ViewTreeObserver.OnPreDrawListener {
        final GboardClipboardUiHookAdapter module; final GboardClipboardRuntimeSupport support; final ReflectionHandles handles;
        final WeakReference<TextView> textViewReference; final String originalText; final long clipId, clipTimestamp, clipboardTtlMs; final boolean pinned, special;
        int clipOrder; String renderedText; private WeakReference<ViewTreeObserver> observedTree = new WeakReference<>(null); boolean wasVisible, disposed;

        CountdownBinding(GboardClipboardUiHookAdapter module, GboardClipboardRuntimeSupport support, ReflectionHandles handles, TextView tv,
                String orig, long id, long ts, boolean pinned, boolean special, long ttlMs, int order) {
            this.module = module; this.support = support; this.handles = handles; this.textViewReference = new WeakReference<>(tv);
            this.originalText = orig == null ? "" : orig; this.clipId = id; this.clipTimestamp = ts; this.pinned = pinned; this.special = special;
            this.clipboardTtlMs = ttlMs; this.clipOrder = order;
        }

        TextView textView() { return textViewReference.get(); }
        boolean isVisible(TextView v) { return v != null && v.isAttachedToWindow() && v.isShown() && v.getWindowVisibility() == View.VISIBLE; }

        void watch(TextView v) {
            v.addOnAttachStateChangeListener(this); if (v.isAttachedToWindow()) observeTree(v); wasVisible = isVisible(v);
        }

        private void observeTree(TextView v) {
            stopObservingTree(); ViewTreeObserver t = v.getViewTreeObserver();
            t.addOnGlobalLayoutListener(this); t.addOnPreDrawListener(this); observedTree = new WeakReference<>(t);
        }

        private void stopObservingTree() {
            ViewTreeObserver t = observedTree.get();
            if (t != null && t.isAlive()) { t.removeOnGlobalLayoutListener(this); t.removeOnPreDrawListener(this); }
            observedTree.clear();
        }

        void dispose(TextView v) { disposed = true; v.removeCallbacks(this); v.removeOnAttachStateChangeListener(this); stopObservingTree(); }

        @Override public void onViewAttachedToWindow(View v) {
            if (disposed || !(v instanceof TextView label)) return;
            CountdownBinding cur = support.activeCountdownByTextView.get(label);
            if (cur != null && cur != this) { dispose(label); return; }
            support.detachedCountdownByTextView.remove(label); support.activeCountdownByTextView.put(label, this); observeTree(label); refreshVisibility();
        }

        @Override public void onViewDetachedFromWindow(View v) {
            v.removeCallbacks(this); stopObservingTree(); wasVisible = false;
            if (support.activeCountdownByTextView.get(v) == this) { support.detachedCountdownByTextView.put((TextView) v, new WeakReference<>(this)); support.activeCountdownByTextView.remove(v); }
        }

        @Override public void onGlobalLayout() { refreshVisibility(); }
        @Override public boolean onPreDraw() { refreshVisibility(); return true; }

        private void refreshVisibility() {
            TextView v = textView(); if (disposed || v == null || support.activeCountdownByTextView.get(v) != this) return;
            boolean vis = isVisible(v); if (vis == wasVisible) return; wasVisible = vis;
            if (!vis) v.removeCallbacks(this); else module.onCountdownTick(this);
        }

        @Override public void run() { module.onCountdownTick(this); }
    }

    static final class OrderIndexRefreshState { boolean scheduled, rerunRequested; }

    static final class ReflectionHandles {
        final Field loaderCallableOwnerField, loaderContextField, dataHandlerContextField, dataHandlerDisabledField, dataHandlerCountField,
                adapterContextField, adapterItemsField, adapterRecentCountField, adapterPinnedVisibleCountField,
                clipItemViewHolderTextField, clipIdField, clipTimestampField, clipModelField, clipModelTextField, clipModelItemTypeField;
        final Method clipIsSensitiveMethod, clipIsPinnedMethod, clipIsSpecialMethod, queryClipsMethod, createClipboardUriMethod, deleteClipsMethod,
                primaryTimestampReadMethod, dataHandlerQueryByItemTypeMethod, dataHandlerCleanupCursorMethod,
                preferencesAccessorMethod, preferenceReadLongMethod, preferenceWriteLongMethod, adapterNotifyItemRemovedMethod, adapterRefreshMethod;
        final Class<?> clipItemViewHolderClass;
        final Object recentHeader, pinnedHeader, specialHeader;

        ReflectionHandles(ClassLoader classLoader) throws Throwable {
            Class<?> loaderCallableClass = resolveClass(classLoader, CLIPBOARD_LOADER_CALLABLE_CLASS);
            Class<?> loaderClass = resolveClass(classLoader, "fpo");
            Class<?> dataHandlerClass = resolveClass(classLoader, "fqx");
            Class<?> adapterClass = resolveClass(classLoader, CLIPBOARD_ADAPTER_CLASS);
            clipItemViewHolderClass = resolveClass(classLoader, CLIPBOARD_VIEW_HOLDER_CLASS);
            Class<?> clipClass = resolveClass(classLoader, "fpk");
            Class<?> clipModelClass = resolveClass(classLoader, "fpm");
            Class<?> queryUtilsClass = resolveClass(classLoader, "fqr");
            Class<?> preferencesClass = resolveClass(classLoader, "qvt");
            Class<?> preferenceBaseClass = resolveClass(classLoader, "cht");

            loaderCallableOwnerField = declaredField(loaderCallableClass, "a");
            loaderContextField = declaredField(loaderClass, "b");
            dataHandlerContextField = declaredField(dataHandlerClass, "c");
            dataHandlerDisabledField = declaredField(dataHandlerClass, "f");
            dataHandlerCountField = declaredField(dataHandlerClass, "g");
            adapterContextField = declaredField(adapterClass, "e");
            adapterItemsField = declaredField(adapterClass, "n");
            adapterRecentCountField = declaredField(adapterClass, "o");
            adapterPinnedVisibleCountField = declaredField(adapterClass, "z");
            clipItemViewHolderTextField = declaredField(clipItemViewHolderClass, "t");
            clipIdField = declaredField(clipClass, "d");
            clipTimestampField = declaredField(clipClass, "e");
            clipModelField = declaredField(clipClass, "g");
            clipModelTextField = declaredField(clipModelClass, "a");
            clipModelItemTypeField = declaredField(clipModelClass, "c");
            clipIsSensitiveMethod = declaredMethod(clipClass, "m");
            clipIsPinnedMethod = declaredMethod(clipClass, "n");
            clipIsSpecialMethod = declaredMethod(clipClass, "o");
            queryClipsMethod = declaredMethod(queryUtilsClass, "j", Context.class, String.class, String[].class, String.class);
            createClipboardUriMethod = declaredMethod(queryUtilsClass, "d", Context.class, int.class, long.class);
            deleteClipsMethod = declaredMethod(queryUtilsClass, "h", Context.class, List.class);
            primaryTimestampReadMethod = declaredMethod(dataHandlerClass, "a", Context.class);
            dataHandlerQueryByItemTypeMethod = declaredMethod(dataHandlerClass, "s", Uri.class, int.class);
            dataHandlerCleanupCursorMethod = declaredMethod(dataHandlerClass, "t", Cursor.class);
            preferencesAccessorMethod = declaredMethod(preferencesClass, "I", Context.class);
            preferenceReadLongMethod = declaredMethod(preferenceBaseClass, "m", int.class, long.class);
            preferenceWriteLongMethod = declaredMethod(preferenceBaseClass, "s", int.class, long.class);
            adapterNotifyItemRemovedMethod = declaredMethod(adapterClass.getSuperclass(), "n", int.class);
            adapterRefreshMethod = declaredMethod(adapterClass, "R");
            recentHeader = declaredField(clipClass, "a").get(null);
            pinnedHeader = declaredField(clipClass, "b").get(null);
            specialHeader = declaredField(clipClass, "c").get(null);
        }

        private static Field declaredField(Class<?> owner, String name) throws NoSuchFieldException {
            Field f = GboardReflect.findField(owner, name);
            if (f == null || f.getDeclaringClass() != owner) throw new NoSuchFieldException(owner.getName() + "." + name);
            return f;
        }

        private static Method declaredMethod(Class<?> owner, String name, Class<?>... parameterTypes) throws NoSuchMethodException {
            Method m = GboardReflect.findMethod(owner, name, parameterTypes);
            if (m == null || m.getDeclaringClass() != owner) throw new NoSuchMethodException(owner.getName() + "." + name);
            return m;
        }
    }

    private static Class<?> resolveClass(ClassLoader classLoader, String className) throws ClassNotFoundException {
        Class<?> c = GboardReflect.classOrNull(className, classLoader);
        if (c == null) throw new ClassNotFoundException(className);
        return c;
    }
}
