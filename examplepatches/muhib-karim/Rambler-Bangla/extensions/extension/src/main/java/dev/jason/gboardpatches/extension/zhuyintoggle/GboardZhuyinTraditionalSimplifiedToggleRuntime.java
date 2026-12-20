package dev.jason.gboardpatches.extension.zhuyintoggle;

import android.content.*;
import android.inputmethodservice.InputMethodService;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import dev.jason.gboardpatches.extension.zhuyinslide.GboardZhuyinSlideRuntime;
import java.lang.ref.*;
import java.lang.reflect.Method;
import java.util.*;

@SuppressWarnings("unused")
public final class GboardZhuyinTraditionalSimplifiedToggleRuntime {
    private static final Map<ClassLoader, GboardZhuyinTraditionalSimplifiedToggleRuntimeSupport>
            HANDLES_BY_CLASS_LOADER = Collections.synchronizedMap(new WeakHashMap<>());
    private static final WeakIdentityMap<Object, Boolean> PATCHED_METADATA_MARKERS = new WeakIdentityMap<>();
    private static final WeakIdentityMap<Object, Object> BASE_METADATA_BY_PATCHED = new WeakIdentityMap<>();
    static final Map<View, Object> VISIBLE_TOGGLE_KEYS = Collections.synchronizedMap(new WeakHashMap<>());

    private GboardZhuyinTraditionalSimplifiedToggleRuntime() {}

    public static Object patchIncomingSoftKeyMetadata(Object receiver, Object metadata) {
        if (!(receiver instanceof View view) || metadata == null
                || Boolean.TRUE.equals(PATCHED_METADATA_MARKERS.get(metadata))) return metadata;
        try {
            GboardZhuyinTraditionalSimplifiedToggleRuntimeSupport h = handles(receiver);
            if (!GboardZhuyinTraditionalSimplifiedTogglePolicy.shouldHandleKey(h.keyId(metadata))) return metadata;
            Boolean enabled = h.readSimplifiedEnabled(view.getContext());
            if (enabled == null) return metadata;
            Object patched = h.buildToggleMetadata(metadata, GboardZhuyinTraditionalSimplifiedTogglePolicy.nextLabel(enabled));
            if (patched == null || patched == metadata) return metadata;
            markPatchedMetadata(patched, resolveBaseMetadata(metadata));
            return patched;
        } catch (Throwable ignored) { return metadata; }
    }

    public static void afterSoftKeyBound(Object receiver) {
        if (!(receiver instanceof View view)) return;
        try {
            GboardZhuyinTraditionalSimplifiedToggleRuntimeSupport h = handles(receiver);
            Object metadata = h.currentMetadata(receiver);
            if (metadata == null || !GboardZhuyinTraditionalSimplifiedTogglePolicy.shouldHandleKey(h.keyId(metadata))) {
                VISIBLE_TOGGLE_KEYS.remove(view); return;
            }
            VISIBLE_TOGGLE_KEYS.put(view, resolveBaseMetadata(metadata));
        } catch (Throwable ignored) { VISIBLE_TOGGLE_KEYS.remove(view); }
    }

    public static Object patchPopupAction(Object sourceView, Object actionDef) {
        if (!(sourceView instanceof View) || actionDef == null) return actionDef;
        Object metadata = VISIBLE_TOGGLE_KEYS.get(sourceView);
        if (metadata == null) return actionDef;
        try {
            GboardZhuyinTraditionalSimplifiedToggleRuntimeSupport handles = handles(sourceView);
            if (!GboardZhuyinTraditionalSimplifiedTogglePolicy.shouldConsume(
                    handles.keyId(metadata), handles.actionDefinitionName(actionDef))
                    || !handles.isExactPlaceholderAction(actionDef)) return actionDef;
            Boolean enabled = handles.readSimplifiedEnabled(((View) sourceView).getContext());
            return enabled == null ? actionDef : handles.copyPopupActionWithLabel(
                    actionDef, GboardZhuyinTraditionalSimplifiedTogglePolicy.nextLabel(enabled));
        } catch (Throwable ignored) { return actionDef; }
    }

    public static boolean maybeToggle(Object dispatcher, Object action, Object metadata) {
        if (dispatcher == null || action == null || metadata == null) return false;
        try {
            GboardZhuyinTraditionalSimplifiedToggleRuntimeSupport handles = handles(dispatcher);
            if (!GboardZhuyinTraditionalSimplifiedTogglePolicy.shouldConsume(
                    handles.keyId(metadata), handles.actionName(action))
                    || !handles.isExactPlaceholderMetadata(metadata)) return false;
            Context context = handles.dispatcherContext(dispatcher);
            Object preferences = handles.dispatcherPreferences(dispatcher);
            Boolean enabled = context == null || preferences == null ? null : handles.readSimplifiedEnabled(preferences);
            if (enabled == null) return false;
            boolean nextEnabled = !enabled;
            if (!handles.writeSimplifiedEnabled(preferences, nextEnabled)) return false;
            try { refreshVisibleKeys(handles, nextEnabled); } catch (Throwable ignored) {}
            try { refreshCurrentInputView(context); } catch (Throwable ignored) {}
            return true;
        } catch (Throwable ignored) { return false; }
    }

    private static void refreshVisibleKeys(GboardZhuyinTraditionalSimplifiedToggleRuntimeSupport handles, boolean simplified) {
        Map<View, Object> snapshot = new HashMap<View, Object>();
        synchronized (VISIBLE_TOGGLE_KEYS) { snapshot.putAll(VISIBLE_TOGGLE_KEYS); }
        String label = GboardZhuyinTraditionalSimplifiedTogglePolicy.nextLabel(simplified);
        for (Map.Entry<View, Object> entry : snapshot.entrySet()) {
            if (entry.getKey() == null || entry.getValue() == null) continue;
            try {
                Object patched = handles.buildToggleMetadata(entry.getValue(), label);
                if (patched == null) continue;
                markPatchedMetadata(patched, entry.getValue());
                handles.rebind(entry.getKey(), patched);
            } catch (Throwable ignored) {}
        }
    }

    private static void refreshCurrentInputView(Context context) {
        InputMethodService ims = unwrapInputMethodService(context);
        EditorInfo info = ims == null ? null : ims.getCurrentInputEditorInfo();
        if (info == null) return;
        try {
            Method m = ims.getClass().getMethod("at", boolean.class);
            m.setAccessible(true); m.invoke(ims, Boolean.TRUE);
            ims.onStartInput(info, true); ims.onStartInputView(info, true);
        } catch (Throwable ignored) {}
    }

    private static InputMethodService unwrapInputMethodService(Context ctx) {
        for (int i = 0; ctx != null && i < 12; i++) {
            if (ctx instanceof InputMethodService ims) return ims;
            if (!(ctx instanceof ContextWrapper w) || w.getBaseContext() == ctx) return null;
            ctx = w.getBaseContext();
        }
        return null;
    }

    private static GboardZhuyinTraditionalSimplifiedToggleRuntimeSupport handles(Object receiver) throws ReflectiveOperationException {
        ClassLoader cl = receiver.getClass().getClassLoader();
        if (cl == null) throw new ClassNotFoundException("Zhuyin toggle receiver has no class loader");
        synchronized (HANDLES_BY_CLASS_LOADER) {
            GboardZhuyinTraditionalSimplifiedToggleRuntimeSupport cached = HANDLES_BY_CLASS_LOADER.get(cl);
            if (cached == null) HANDLES_BY_CLASS_LOADER.put(cl, cached = new GboardZhuyinTraditionalSimplifiedToggleRuntimeSupport(cl));
            return cached;
        }
    }

    private static Object resolveBaseMetadata(Object metadata) {
        Object base = BASE_METADATA_BY_PATCHED.get(metadata);
        return base != null ? base : metadata;
    }

    private static void markPatchedMetadata(Object patched, Object base) {
        PATCHED_METADATA_MARKERS.put(patched, Boolean.TRUE);
        BASE_METADATA_BY_PATCHED.put(patched, base != null ? base : patched);
        GboardZhuyinSlideRuntime.inheritPatchedMetadata(base, patched);
    }

    private static final class WeakIdentityMap<K, V> {
        private final ReferenceQueue<K> referenceQueue = new ReferenceQueue<>();
        private final Map<IdentityWeakReference<K>, V> values = new HashMap<>();
        synchronized V get(K key) { purge(); return key == null ? null : values.get(new IdentityWeakReference<>(key)); }
        synchronized void put(K key, V value) { purge(); if (key != null) values.put(new IdentityWeakReference<>(key, referenceQueue), value); }
        @SuppressWarnings("unchecked")
        private void purge() { IdentityWeakReference<K> r; while ((r = (IdentityWeakReference<K>) referenceQueue.poll()) != null) values.remove(r); }
    }

    private static final class IdentityWeakReference<T> extends WeakReference<T> {
        private final int hash;
        IdentityWeakReference(T r) { super(r); hash = System.identityHashCode(r); }
        IdentityWeakReference(T r, ReferenceQueue<T> q) { super(r, q); hash = System.identityHashCode(r); }
        @Override public int hashCode() { return hash; }
        @Override public boolean equals(Object o) {
            return this == o || (o instanceof IdentityWeakReference<?> r && get() != null && get() == r.get());
        }
    }
}
