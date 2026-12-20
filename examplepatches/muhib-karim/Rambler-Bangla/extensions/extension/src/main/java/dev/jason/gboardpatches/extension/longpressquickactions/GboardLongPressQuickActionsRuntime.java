package dev.jason.gboardpatches.extension.longpressquickactions;

import android.content.Context;
import android.inputmethodservice.InputMethodService;
import android.util.Log;
import android.view.View;
import android.view.inputmethod.InputConnection;
import java.lang.ref.WeakReference;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import dev.jason.gboardpatches.extension.core.input.GboardEditorActions;
import dev.jason.gboardpatches.extension.toprowswipe.GboardScriptUndoStack;

public final class GboardLongPressQuickActionsRuntime {
    private static final String TAG = "GboardPatches", LOG_PREFIX = "[gboard-long-press-quick-actions-18.5.4] ";
    private static final Map<ClassLoader, WeakReference<GboardLongPressQuickActionsReflectionHandles>> HANDLES_BY_CLASS_LOADER =
            Collections.synchronizedMap(new WeakHashMap<>());
    private static final Map<Object, Object> PATCHED_METADATA_BY_ORIGINAL = Collections.synchronizedMap(new WeakHashMap<>());
    private static final Map<Object, WeakReference<Object>> ORIGINAL_METADATA_BY_PATCHED = Collections.synchronizedMap(new WeakHashMap<>());
    private static final Map<Object, Boolean> UNPATCHED_METADATA_MARKERS = Collections.synchronizedMap(new WeakHashMap<>());
    private static final Map<Object, Boolean> PATCHED_METADATA_MARKERS = Collections.synchronizedMap(new WeakHashMap<>());
    private static final AtomicInteger PATCH_LOG_COUNT = new AtomicInteger(), SCHEDULE_LOG_COUNT = new AtomicInteger(),
            ACTION_LOG_COUNT = new AtomicInteger(), ERROR_LOG_COUNT = new AtomicInteger();

    private GboardLongPressQuickActionsRuntime() {}

    public static GboardLongPressQuickActionsReflectionHandles reflectionHandles(ClassLoader cl) throws Throwable {
        if (cl == null) throw new IllegalArgumentException("Target ClassLoader is required");
        synchronized (HANDLES_BY_CLASS_LOADER) {
            WeakReference<GboardLongPressQuickActionsReflectionHandles> ref = HANDLES_BY_CLASS_LOADER.get(cl);
            GboardLongPressQuickActionsReflectionHandles cached = ref == null ? null : ref.get();
            if (cached != null) return cached;
            GboardLongPressQuickActionsReflectionHandles created = new GboardLongPressQuickActionsReflectionHandles(cl);
            HANDLES_BY_CLASS_LOADER.put(cl, new WeakReference<>(created));
            return created;
        }
    }

    public static Object maybePatchMetadata(Object metadata, View softKeyView) {
        Object candidateMd = metadata;
        try { Object gp = GboardGlobeDragRuntime.maybePatchMetadata(metadata, softKeyView); if (gp != null) candidateMd = gp; }
        catch (Throwable t) { logError("globe drag metadata patch failed", t); }
        return maybePatchMetadataWithPatcher(candidateMd, (candidate, first) -> {
            GboardLongPressQuickActionsReflectionHandles h = reflectionHandles(candidate.getClass().getClassLoader());
            GboardLongPressQuickActionsPolicy.QuickAction act = GboardLongPressQuickActionsPolicy.plan(
                    h.extractKeyId(candidate), h.extractPressText(candidate), h.extractLongPressCodes(candidate));
            if (act == null) return null;
            Object patched = h.insertLongPressAction(softKeyView == null ? null : softKeyView.getContext(), candidate, act, first);
            if (patched != null) logInfo(PATCH_LOG_COUNT, 30, "inserted " + (first ? "first" : "last")
                    + " keycode=" + act.actionCode + ", name=" + act.debugName + ", icon=0x" + Integer.toHexString(act.iconResId));
            return patched;
        });
    }

    static Object maybePatchMetadataWithPatcher(Object metadata, MetadataPatcher patcher) {
        Object fallback = metadata;
        try {
            boolean enabled = GboardLongPressQuickActionsRuntimeSettings.isEnabled(), first = GboardLongPressQuickActionsRuntimeSettings.isShortcutFirst();
            metadata = metadataForBind(enabled, first, metadata);
            if (metadata != null) fallback = metadata;
            if (!enabled || patcher == null || metadata == null || isPatchedMetadata(metadata)
                    || Boolean.TRUE.equals(UNPATCHED_METADATA_MARKERS.get(metadata))) return metadata;
            synchronized (PATCHED_METADATA_BY_ORIGINAL) {
                Object cached = PATCHED_METADATA_BY_ORIGINAL.get(metadata);
                if (cached != null && hasPlacement(cached, first)) return cached;
                Object patched = patcher.patch(metadata, first);
                if (patched == null) { UNPATCHED_METADATA_MARKERS.put(metadata, Boolean.TRUE); return metadata; }
                rememberPatchedMetadata(metadata, patched, first);
                return patched;
            }
        } catch (Throwable t) {
            try { if (fallback != null) UNPATCHED_METADATA_MARKERS.put(fallback, Boolean.TRUE); } catch (Throwable ignored) {}
            logError("metadata patch failed", t); return fallback;
        }
    }

    interface MetadataPatcher { Object patch(Object metadata, boolean shortcutFirst) throws Throwable; }

    public static boolean maybeHandleInputEvent(InputMethodService svc, Object event) {
        if (svc == null || event == null) return false;
        try {
            if (GboardGlobeDragRuntime.isDispatchingNativeAction()) return false;
            if (GboardGlobeDragRuntime.maybeHandleInputEvent(svc, event)) return true;
            GboardLongPressQuickActionsReflectionHandles h = reflectionHandles(svc.getClass().getClassLoader());
            Object md = h.extractEventMetadata(event);
            String actType = h.extractEventActionTypeName(event), pressText = h.extractPressText(md);
            int keyId = h.extractKeyId(md), selCode = h.extractSelectedEventCode(event);
            boolean enabled = GboardLongPressQuickActionsRuntimeSettings.isEnabled(),
                    quickEvent = GboardLongPressQuickActionsPolicy.isQuickActionEvent(keyId, pressText, actType, selCode);
            if (shouldConsumeDisabledInjectedEvent(enabled, md, quickEvent)) { logInfo(ACTION_LOG_COUNT, 30, "suppressed disabled injected action"); return true; }
            if (!quickEvent && (actType == null || "PRESS".equals(actType))) {
                GboardEditingShortcutPolicy.Shortcut nat = GboardLongPressQuickActionsPolicy.nativeUndoRedoShortcut(selCode);
                if (nat != null) return maybeHandleScriptUndoRedo(svc, nat);
            }
            if (!enabled) return false;
            Integer ctxMenu = GboardLongPressQuickActionsPolicy.contextMenuActionFor(keyId, pressText, actType, selCode);
            if (ctxMenu != null) return consumeRecognizedContextMenuAction(svc::getCurrentInputConnection, ctxMenu,
                    GboardLongPressQuickActionsRuntimeSettings.isSelectAllWhenUnselectedEnabled(), svc);
            GboardEditingShortcutPolicy.Shortcut sc = quickEvent ? GboardLongPressQuickActionsPolicy.shortcutForLongPress(keyId, pressText, selCode) : null;
            return sc != null && maybeHandleScriptUndoRedo(svc, sc);
        } catch (Throwable t) { logError("input event handling failed", t); return false; }
    }

    static boolean maybeHandleScriptUndoRedo(InputMethodService svc, GboardEditingShortcutPolicy.Shortcut sc) {
        try {
            if (sc == GboardEditingShortcutPolicy.Shortcut.UNDO && GboardScriptUndoStack.tryUndo(svc)) { logInfo(ACTION_LOG_COUNT, 30, "applied script undo"); return true; }
            if (sc == GboardEditingShortcutPolicy.Shortcut.REDO && GboardScriptUndoStack.tryRedo(svc)) { logInfo(ACTION_LOG_COUNT, 30, "applied script redo"); return true; }
        } catch (Throwable t) { logError("script undo/redo failed", t); }
        return false;
    }

    public static void maybeEnsureLongPressScheduled(Object pt, View skv) {
        try {
            GboardGlobeDragRuntime.onPointerOwner(pt, skv);
            if (pt == null || skv == null || !GboardLongPressQuickActionsRuntimeSettings.isEnabled()) return;
            GboardLongPressQuickActionsReflectionHandles h = reflectionHandles(pt.getClass().getClassLoader());
            Object md = h.extractSoftKeyMetadata(skv);
            if (md == null) return;
            int keyId = h.extractKeyId(md);
            if (!GboardLongPressQuickActionsPolicy.containsAssignedAction(keyId, h.extractPressText(md), h.extractLongPressCodes(md))) return;
            h.scheduleLongPress(pt);
            logInfo(SCHEDULE_LOG_COUNT, 30, "ensured long-press schedule keyId=0x" + Integer.toHexString(keyId));
        } catch (Throwable t) { logError("long-press schedule failed", t); }
    }

    static boolean attemptContextMenuAction(InputConnection ic, int id) { return attemptContextMenuAction(ic, id, false); }
    static boolean attemptContextMenuAction(InputConnection ic, int id, boolean selAll) { return GboardEditorActions.perform(ic, id, selAll, () -> true); }
    static boolean consumeRecognizedContextMenuAction(InputConnection ic, int id) { return consumeRecognizedContextMenuAction(() -> ic, id); }
    static boolean consumeRecognizedContextMenuAction(InputConnectionSupplier sup, int id) { return consumeRecognizedContextMenuAction(sup, id, false); }
    static boolean consumeRecognizedContextMenuAction(InputConnectionSupplier sup, int id, boolean selAll) { return consumeRecognizedContextMenuAction(sup, id, selAll, null); }

    private static boolean consumeRecognizedContextMenuAction(InputConnectionSupplier sup, int id, boolean selAll, InputMethodService svc) {
        try {
            InputConnection ic = sup == null ? null : sup.get();
            boolean ok = svc == null ? attemptContextMenuAction(ic, id, selAll)
                    : GboardEditorActions.perform(svc, id, selAll, () -> svc.getCurrentInputConnection() == ic);
            logInfo(ACTION_LOG_COUNT, 30, (ok ? "dispatched" : "suppressed unavailable") + " editorAction=0x" + Integer.toHexString(id));
        } catch (Throwable t) { logError("editor connection or action failed", t); }
        return true;
    }

    interface InputConnectionSupplier { InputConnection get() throws Throwable; }

    static void rememberPatchedMetadata(Object orig, Object patched, boolean first) {
        if (orig == null || patched == null) return;
        PATCHED_METADATA_BY_ORIGINAL.put(orig, patched);
        ORIGINAL_METADATA_BY_PATCHED.put(patched, new WeakReference<>(orig));
        PATCHED_METADATA_MARKERS.put(patched, first);
    }

    static Object metadataForBind(boolean enabled, boolean first, Object md) {
        if (md == null || (enabled && (!isPatchedMetadata(md) || hasPlacement(md, first)))) return md;
        WeakReference<Object> ref = ORIGINAL_METADATA_BY_PATCHED.get(md);
        Object orig = ref == null ? null : ref.get();
        return orig == null ? md : orig;
    }

    static boolean shouldConsumeDisabledInjectedEvent(boolean enabled, Object md, boolean quickEvent) { return !enabled && quickEvent && isPatchedMetadata(md); }
    private static boolean isPatchedMetadata(Object md) { return md != null && PATCHED_METADATA_MARKERS.get(md) != null; }
    private static boolean hasPlacement(Object patched, boolean first) { return Boolean.valueOf(first).equals(PATCHED_METADATA_MARKERS.get(patched)); }
    private static void logInfo(AtomicInteger c, int limit, String msg) { try { if (c.getAndIncrement() < limit) Log.i(TAG, LOG_PREFIX + msg); } catch (Throwable ignored) {} }
    private static void logError(String msg, Throwable t) { try { if (ERROR_LOG_COUNT.getAndIncrement() < 8) Log.w(TAG, LOG_PREFIX + msg, t); } catch (Throwable ignored) {} }
}
