package dev.jason.gboardpatches.extension.keyboard;

import android.content.Context;
import android.content.SharedPreferences;
import java.lang.ref.*;
import java.util.*;
import dev.jason.gboardpatches.extension.core.GboardReflect;
import dev.jason.gboardpatches.extension.toprowswipe.GboardTopRowSwipeRuntime;

public final class GboardEnglishUppercaseToggleRuntime {
    private static final MetadataIdentityState METADATA_IDENTITY_STATE = new MetadataIdentityState();
    private static volatile Context applicationContext;
    private GboardEnglishUppercaseToggleRuntime() { }

    public static boolean isEnabled() {
        try {
            Context c = resolveContext(); if (c == null) return GboardEnglishUppercaseToggleSettings.DEFAULT_ENABLED;
            SharedPreferences prefs = GboardEnglishUppercaseToggleSettings.preferences(c);
            GboardEnglishUppercaseToggleSettings.ensureDefaults(prefs);
            return GboardEnglishUppercaseToggleSettings.readEnabled(prefs);
        } catch (Throwable ignored) { return GboardEnglishUppercaseToggleSettings.DEFAULT_ENABLED; }
    }

    public static boolean isPatchedMetadata(Object metadata) { return METADATA_IDENTITY_STATE.isPatched(metadata); }
    public static void markPatchedMetadata(Object metadata) { METADATA_IDENTITY_STATE.markPatched(metadata); }
    public static Object getCachedPatchedMetadata(Object orig) { return METADATA_IDENTITY_STATE.getCached(orig); }
    public static Object cachePatchedMetadata(Object orig, Object patched) { return METADATA_IDENTITY_STATE.cachePatched(orig, patched); }

    private static Context resolveContext() {
        Context cached = applicationContext; if (cached != null) return cached;
        Context reflected = reflectedApplicationContext("android.app.ActivityThread", "currentApplication");
        if (reflected == null) reflected = reflectedApplicationContext("android.app.AppGlobals", "getInitialApplication");
        if (reflected != null) applicationContext = reflected;
        return reflected;
    }

    private static Context reflectedApplicationContext(String cls, String method) {
        Object app = GboardReflect.invoke(GboardReflect.classOrNull(cls), null, method);
        if (!(app instanceof Context c)) return null;
        Context r = c.getApplicationContext(); return r != null ? r : c;
    }

    private static final class MetadataIdentityState {
        private final WeakIdentityMap<Boolean> patchedMetadataMarkers = new WeakIdentityMap<>();
        private final WeakIdentityMap<Object> patchedMetadataByOriginal = new WeakIdentityMap<>();
        synchronized boolean isPatched(Object m) { return m != null && Boolean.TRUE.equals(patchedMetadataMarkers.get(m)); }
        synchronized void markPatched(Object m) { if (m != null) patchedMetadataMarkers.put(m, Boolean.TRUE); }
        synchronized Object getCached(Object orig) { return orig == null ? null : patchedMetadataByOriginal.get(orig); }
        synchronized Object cachePatched(Object orig, Object patched) {
            if (orig == null || patched == null) return patched;
            Object cached = patchedMetadataByOriginal.get(orig), canonical = cached != null ? cached : patched;
            if (cached == null) patchedMetadataByOriginal.put(orig, patched);
            patchedMetadataMarkers.put(canonical, Boolean.TRUE);
            GboardTopRowSwipeRuntime.inheritPatchedMetadataForPatchInterop(orig, canonical);
            return canonical;
        }
    }

    private static final class WeakIdentityMap<V> {
        private final ReferenceQueue<Object> referenceQueue = new ReferenceQueue<>();
        private final Map<IdentityWeakReference, V> entries = new HashMap<>();
        V get(Object key) { if (key == null) return null; purgeQueuedKeys(); return entries.get(new IdentityWeakReference(key)); }
        void put(Object key, V value) { if (key == null) return; purgeQueuedKeys(); entries.put(new IdentityWeakReference(key, referenceQueue), value); }
        private void purgeQueuedKeys() { Reference<?> q; while ((q = referenceQueue.poll()) != null) entries.remove(q); }
    }

    private static final class IdentityWeakReference extends WeakReference<Object> {
        private final int identityHashCode;
        IdentityWeakReference(Object ref) { super(ref); identityHashCode = System.identityHashCode(ref); }
        IdentityWeakReference(Object ref, ReferenceQueue<Object> q) { super(ref, q); identityHashCode = System.identityHashCode(ref); }
        @Override public int hashCode() { return identityHashCode; }
        @Override public boolean equals(Object other) {
            if (this == other) return true;
            if (!(other instanceof IdentityWeakReference ref)) return false;
            Object r = get(); return r != null && r == ref.get();
        }
    }
}
