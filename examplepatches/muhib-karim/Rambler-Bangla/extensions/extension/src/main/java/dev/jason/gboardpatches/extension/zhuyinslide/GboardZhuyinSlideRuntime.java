package dev.jason.gboardpatches.extension.zhuyinslide;

import dev.jason.gboardpatches.extension.toprowswipe.GboardTopRowSwipeRuntime;
import java.lang.ref.*;
import java.util.*;

public final class GboardZhuyinSlideRuntime {
    private static final Object metadataLock = new Object();
    private static final WeakIdentityMap<Object> patchedMetadataByOriginal = new WeakIdentityMap<>();
    private static final WeakIdentityMap<Boolean> patchedMetadataMarkers = new WeakIdentityMap<>();
    private static final WeakIdentityMap<Boolean> unpatchedMetadataMarkers = new WeakIdentityMap<>();
    private static final WeakIdentityMap<PointerAnchor> pointerAnchors = new WeakIdentityMap<>();
    private static final WeakIdentityMap<WeakReference<GboardZhuyinSlideRuntimeSupport>> handlesByClassLoader = new WeakIdentityMap<>();

    private GboardZhuyinSlideRuntime() {}

    public static Object patchIncomingSoftKeyMetadata(Object softKeyView, Object metadata) {
        if (metadata == null || isPatchedMetadata(metadata)) return metadata;
        synchronized (metadataLock) {
            if (Boolean.TRUE.equals(unpatchedMetadataMarkers.get(metadata))) return metadata;
            Object cached = patchedMetadataByOriginal.get(metadata);
            if (cached != null) return cached;
            try {
                GboardZhuyinSlideRuntimeSupport h = handlesFor(softKeyView, metadata);
                GboardZhuyinSlidePolicy.PatchPlan plan = GboardZhuyinSlidePolicy.plan(
                        h.primaryLabel(metadata), h.singlePayload(h.pressAction(metadata)),
                        h.payloadTokens(h.longPressAction(metadata)),
                        h.slideUpAction(metadata) != null, h.slideDownAction(metadata) != null);
                Object patched = plan.isEmpty() ? null : h.buildPatchedMetadata(metadata, plan);
                if (patched == null || patched == metadata) { unpatchedMetadataMarkers.put(metadata, Boolean.TRUE); return metadata; }
                patchedMetadataByOriginal.put(metadata, patched);
                patchedMetadataMarkers.put(patched, Boolean.TRUE);
                GboardTopRowSwipeRuntime.inheritPatchedMetadataForPatchInterop(metadata, patched);
                return patched;
            } catch (Throwable ignored) { unpatchedMetadataMarkers.put(metadata, Boolean.TRUE); return metadata; }
        }
    }

    public static boolean isPatchedMetadata(Object metadata) { return metadata != null && Boolean.TRUE.equals(patchedMetadataMarkers.get(metadata)); }

    public static void inheritPatchedMetadata(Object source, Object target) {
        if (source == null || target == null || source == target || !isPatchedMetadata(source)) return;
        patchedMetadataMarkers.put(target, Boolean.TRUE);
    }

    public static boolean maybeCaptureAndShouldSuppressRetarget(Object tracker, Object incomingSoftKeyView, float x, float y) {
        if (tracker == null) return false;
        PointerAnchor anchor = pointerAnchors.get(tracker);
        try {
            GboardZhuyinSlideRuntimeSupport handles = handlesFor(tracker, incomingSoftKeyView);
            if (anchor == null) {
                if (handles.hasCurrentOwner(tracker) || incomingSoftKeyView == null) return false;
                Object metadata = handles.currentMetadata(incomingSoftKeyView);
                if (!isPatchedMetadata(metadata)) return false;
                pointerAnchors.put(tracker, anchor = new PointerAnchor(incomingSoftKeyView));
            }
            Object anchorMetadata = handles.currentMetadata(anchor.softKeyView);
            if (!isPatchedMetadata(anchorMetadata)) return false;
            Object resolvedAction = handles.resolveGestureAction(tracker, x, y);
            return handles.isVerticalAction(resolvedAction) && handles.findExactAction(anchorMetadata, resolvedAction) != null;
        } catch (Throwable ignored) { return false; }
    }

    public static void clearPointerState(Object tracker) { if (tracker != null) pointerAnchors.remove(tracker); }

    private static GboardZhuyinSlideRuntimeSupport handlesFor(Object primary, Object fallback) throws ReflectiveOperationException {
        Object owner = primary != null ? primary : fallback;
        if (owner == null) throw new ClassNotFoundException("Missing target class loader owner");
        ClassLoader cl = owner.getClass().getClassLoader();
        WeakReference<GboardZhuyinSlideRuntimeSupport> ref = handlesByClassLoader.get(cl);
        GboardZhuyinSlideRuntimeSupport cached = ref == null ? null : ref.get();
        if (cached != null) return cached;
        synchronized (handlesByClassLoader) {
            ref = handlesByClassLoader.get(cl); cached = ref == null ? null : ref.get();
            if (cached == null) handlesByClassLoader.put(cl, new WeakReference<>(cached = new GboardZhuyinSlideRuntimeSupport(cl)));
            return cached;
        }
    }

    private static final class PointerAnchor {
        final Object softKeyView;
        PointerAnchor(Object v) { this.softKeyView = v; }
    }

    private static final class WeakIdentityMap<V> {
        private final ReferenceQueue<Object> referenceQueue = new ReferenceQueue<>();
        private final Map<IdentityWeakReference, V> values = new HashMap<>();
        synchronized V get(Object key) { purge(); return key == null ? null : values.get(new IdentityWeakReference(key)); }
        synchronized void put(Object key, V value) { purge(); if (key != null) values.put(new IdentityWeakReference(key, referenceQueue), value); }
        synchronized V remove(Object key) { purge(); return key == null ? null : values.remove(new IdentityWeakReference(key)); }
        private void purge() { Reference<?> q; while ((q = referenceQueue.poll()) != null) values.remove(q); }
    }

    private static final class IdentityWeakReference extends WeakReference<Object> {
        private final int identityHashCode;
        IdentityWeakReference(Object referent) { super(referent); identityHashCode = System.identityHashCode(referent); }
        IdentityWeakReference(Object referent, ReferenceQueue<Object> q) { super(referent, q); identityHashCode = System.identityHashCode(referent); }
        @Override public int hashCode() { return identityHashCode; }
        @Override public boolean equals(Object other) {
            return this == other || (other instanceof IdentityWeakReference r && get() != null && get() == r.get());
        }
    }
}
