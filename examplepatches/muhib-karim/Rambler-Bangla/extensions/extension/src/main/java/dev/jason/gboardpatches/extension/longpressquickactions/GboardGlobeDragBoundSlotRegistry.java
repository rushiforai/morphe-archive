package dev.jason.gboardpatches.extension.longpressquickactions;

import java.lang.ref.ReferenceQueue;
import java.lang.ref.WeakReference;
import java.util.*;

/** Bounded weak-identity index used when a terminal arrives without an endpoint owner. */
final class GboardGlobeDragBoundSlotRegistry {
    private static final int MAX_BINDINGS = 64;
    private static final GboardGlobeDragBoundSlotRegistry SHARED = new GboardGlobeDragBoundSlotRegistry();
    private final ReferenceQueue<Object> collectedMetadata = new ReferenceQueue<>();
    private final Map<IdentityWeakReference, Binding> bindings = new LinkedHashMap<IdentityWeakReference, Binding>(MAX_BINDINGS, 0.75f, true) {
        @Override protected boolean removeEldestEntry(Map.Entry<IdentityWeakReference, Binding> eldest) { return size() > MAX_BINDINGS; }
    };

    static GboardGlobeDragBoundSlotRegistry shared() { return SHARED; }

    synchronized void observe(Object metadata, GboardGlobeDragPhysicalSlotPolicy.ShortcutSlot slot,
            int keyId, String pressText, int pressCarrierCode, int alphabetCarrierCode) {
        purgeCollected();
        if (metadata == null) return;
        bindings.remove(new IdentityWeakReference(metadata, null));
        if (GboardGlobeDragPhysicalSlotPolicy.isAlphabetKey(pressText, pressCarrierCode, alphabetCarrierCode)) {
            bindings.put(new IdentityWeakReference(metadata, collectedMetadata), new Binding(slot, keyId, pressText));
        }
    }

    synchronized GboardEditingShortcutPolicy.Shortcut resolve(Object metadata, int keyId, String pressText, int pressCarrierCode, int alphabetCarrierCode) {
        return GboardGlobeDragPhysicalSlotPolicy.resolve(
                resolveSlot(metadata, keyId, pressText, pressCarrierCode, alphabetCarrierCode), pressText, pressCarrierCode, alphabetCarrierCode);
    }

    synchronized GboardGlobeDragPhysicalSlotPolicy.ShortcutSlot resolveSlot(Object metadata, int keyId, String pressText, int pressCarrierCode, int alphabetCarrierCode) {
        purgeCollected();
        if (metadata == null || !GboardGlobeDragPhysicalSlotPolicy.isAlphabetKey(pressText, pressCarrierCode, alphabetCarrierCode)) return null;
        Binding direct = bindings.get(new IdentityWeakReference(metadata, null));
        if (direct != null) return direct.matches(keyId, pressText) ? direct.slot : null;
        GboardGlobeDragPhysicalSlotPolicy.ShortcutSlot resolved = null;
        for (Map.Entry<IdentityWeakReference, Binding> entry : bindings.entrySet()) {
            if (entry.getKey().get() == null) continue;
            Binding b = entry.getValue();
            if (!b.matches(keyId, pressText)) continue;
            if (b.slot == null || (resolved != null && resolved != b.slot)) return null;
            resolved = b.slot;
        }
        return resolved;
    }

    private void purgeCollected() {
        IdentityWeakReference ref;
        while ((ref = (IdentityWeakReference) collectedMetadata.poll()) != null) bindings.remove(ref);
    }

    private static final class Binding {
        final GboardGlobeDragPhysicalSlotPolicy.ShortcutSlot slot;
        final int keyId;
        final String pressText;
        Binding(GboardGlobeDragPhysicalSlotPolicy.ShortcutSlot slot, int keyId, String pressText) { this.slot = slot; this.keyId = keyId; this.pressText = pressText; }
        boolean matches(int k, String pt) { return keyId == k && Objects.equals(pressText, pt); }
    }

    private static final class IdentityWeakReference extends WeakReference<Object> {
        private final int identityHashCode;
        IdentityWeakReference(Object referent, ReferenceQueue<Object> queue) { super(referent, queue); identityHashCode = System.identityHashCode(referent); }
        @Override public boolean equals(Object other) {
            if (this == other) return true;
            if (!(other instanceof IdentityWeakReference ref)) return false;
            Object r = get();
            return r != null && r == ref.get();
        }
        @Override public int hashCode() { return identityHashCode; }
    }
}
