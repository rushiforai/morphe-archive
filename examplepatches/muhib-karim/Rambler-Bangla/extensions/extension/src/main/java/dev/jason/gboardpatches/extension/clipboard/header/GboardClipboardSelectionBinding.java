package dev.jason.gboardpatches.extension.clipboard.header;

import android.util.SparseArray;
import android.view.View;
import java.lang.reflect.*;
import java.util.List;

/** Builds the same index-to-model selection used by native checkbox clicks. Never deletes. */
public final class GboardClipboardSelectionBinding implements GboardClipboardHeaderActions.Selection {
    private final Field adapter, recycler, items, selected, editing, selectedPins, recyclerAdapter;
    private final Method type, pinned, special, resetSelection, notifyData, updateToolbar;
    private volatile boolean usable = true;
    private interface Cleanup { void run() throws ReflectiveOperationException; }

    static GboardClipboardSelectionBinding resolve(ClassLoader loader) throws ReflectiveOperationException {
        return new GboardClipboardSelectionBinding(
                GboardClipboardHeaderBinding.resolveClass(GboardClipboardHeaderBinding.CLS_CLIPBOARD_KEYBOARD, loader),
                GboardClipboardHeaderBinding.resolveClass(GboardClipboardHeaderBinding.CLS_ADAPTER, loader),
                GboardClipboardHeaderBinding.resolveClass("fpk", loader),
                GboardClipboardHeaderBinding.resolveClass(GboardClipboardHeaderBinding.CLS_ADAPTER_BASE, loader),
                GboardClipboardHeaderBinding.resolveClass(GboardClipboardHeaderBinding.CLS_RECYCLER, loader));
    }

    public GboardClipboardSelectionBinding(Class<?> keyboard, Class<?> adapterClass, Class<?> clip, Class<?> base, Class<?> list) throws ReflectiveOperationException {
        if (!base.isAssignableFrom(adapterClass) || !View.class.isAssignableFrom(list)) throw new NoSuchFieldException("Clipboard selection hierarchy mismatch");
        adapter = GboardClipboardHeaderBinding.field(keyboard, "c", adapterClass, false);
        recycler = GboardClipboardHeaderBinding.field(adapterClass, "j", list, false);
        items = GboardClipboardHeaderBinding.field(adapterClass, "n", List.class, false);
        selected = GboardClipboardHeaderBinding.field(adapterClass, "g", SparseArray.class, false);
        editing = GboardClipboardHeaderBinding.field(adapterClass, "f", boolean.class, false);
        selectedPins = GboardClipboardHeaderBinding.field(adapterClass, "h", int.class, false);
        recyclerAdapter = GboardClipboardHeaderBinding.field(list, "k", base, false);
        type = GboardClipboardHeaderBinding.method(clip, "g", int.class);
        pinned = GboardClipboardHeaderBinding.method(clip, "n", boolean.class);
        special = GboardClipboardHeaderBinding.method(clip, "o", boolean.class);
        resetSelection = GboardClipboardHeaderBinding.method(adapterClass, "D", void.class);
        notifyData = GboardClipboardHeaderBinding.method(base, "gC", void.class);
        updateToolbar = GboardClipboardHeaderBinding.method(keyboard, "K", void.class);
    }

    private Object currentAdapter(Object keyboard) throws ReflectiveOperationException {
        Object v = adapter.get(keyboard), list = v == null ? null : recycler.get(v);
        return list instanceof View view && view.isAttachedToWindow() && recyclerAdapter.get(list) == v ? v : null;
    }

    private boolean isClip(Object clip) throws ReflectiveOperationException { return clip != null && ((Integer) type.invoke(clip)) == 0 && !((Boolean) special.invoke(clip)); }
    private boolean isPinned(Object clip) throws ReflectiveOperationException { return (Boolean) pinned.invoke(clip); }
    @Override public boolean usable() { return usable; }

    @Override public boolean hasSelectableItems(Object keyboard, boolean excludePinned) throws ReflectiveOperationException {
        Object v = currentAdapter(keyboard); if (v == null) return false;
        for (Object clip : (List<?>) items.get(v)) if (isClip(clip) && (!excludePinned || !isPinned(clip))) return true;
        return false;
    }

    @Override public void selectAll(Object keyboard, boolean excludePinned) throws ReflectiveOperationException {
        Object v = currentAdapter(keyboard);
        if (!usable || v == null || !editing.getBoolean(v)) return;
        List<?> models = (List<?>) items.get(v); SparseArray<Object> replacement = new SparseArray<>(); int pinnedCount = 0;
        for (int i = 0; i < models.size(); i++) {
            Object clip = models.get(i); if (!isClip(clip)) continue;
            boolean pinnedClip = isPinned(clip); if (excludePinned && pinnedClip) continue;
            replacement.put(i, clip); if (pinnedClip) pinnedCount++;
        }
        if (replacement.size() == 0) return;
        try {
            resetSelection.invoke(v);
            if (selectedPins.getInt(v) != 0) throw new IllegalStateException("clipboard reset left a nonzero pinned count");
            editing.setBoolean(v, true);
            SparseArray<Object> sel = currentSelection(v); if (sel == null) throw new IllegalStateException("clipboard selection unavailable after reset");
            for (int i = 0; i < replacement.size(); i++) sel.put(replacement.keyAt(i), replacement.valueAt(i));
            selectedPins.setInt(v, pinnedCount);
            String mismatch = verify(v, replacement, pinnedCount);
            if (mismatch != null) throw new IllegalStateException("clipboard selection contract mismatch: " + mismatch);
            notifyData.invoke(v); updateToolbar.invoke(keyboard);
        } catch (Throwable failure) { usable = false; clearFailedSelection(v, keyboard, failure); throw failure; }
    }

    @SuppressWarnings("unchecked")
    private SparseArray<Object> currentSelection(Object v) throws IllegalAccessException { return (SparseArray<Object>) selected.get(v); }

    private void clearFailedSelection(Object v, Object keyboard, Throwable failure) {
        attemptCleanup(failure, () -> resetSelection.invoke(v));
        attemptCleanup(failure, () -> { SparseArray<Object> s = currentSelection(v); if (s != null) s.clear(); });
        attemptCleanup(failure, () -> selectedPins.setInt(v, 0));
        attemptCleanup(failure, () -> editing.setBoolean(v, true));
        attemptCleanup(failure, () -> notifyData.invoke(v));
        attemptCleanup(failure, () -> updateToolbar.invoke(keyboard));
    }

    private static void attemptCleanup(Throwable failure, Cleanup step) {
        try { step.run(); } catch (Throwable cleanup) { if (cleanup != failure) failure.addSuppressed(cleanup); }
    }

    private String verify(Object v, SparseArray<Object> expected, int expectedPins) throws ReflectiveOperationException {
        SparseArray<Object> sel = currentSelection(v);
        if (sel == null) return "selection unavailable";
        if (!editing.getBoolean(v)) return "edit flag cleared";
        int storedPins = selectedPins.getInt(v); if (storedPins != expectedPins) return "pinned count " + storedPins;
        if (sel.size() != expected.size()) return "selected " + sel.size() + " != expected " + expected.size();
        List<?> models = (List<?>) items.get(v); int actualPins = 0;
        for (int i = 0; i < sel.size(); i++) {
            int idx = sel.keyAt(i); Object clip = sel.valueAt(i);
            if (clip != expected.get(idx) || idx < 0 || idx >= models.size() || models.get(idx) != clip || !isClip(clip)) return "entry " + idx;
            if (isPinned(clip)) actualPins++;
        }
        return actualPins == expectedPins ? null : "pinned models " + actualPins;
    }
}
