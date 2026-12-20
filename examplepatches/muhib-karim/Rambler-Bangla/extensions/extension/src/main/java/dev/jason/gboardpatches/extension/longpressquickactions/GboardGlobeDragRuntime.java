package dev.jason.gboardpatches.extension.longpressquickactions;

import android.inputmethodservice.InputMethodService;
import android.os.SystemClock;
import android.util.Log;
import android.view.KeyEvent;
import android.view.View;
import android.view.inputmethod.InputConnection;
import java.lang.ref.WeakReference;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import dev.jason.gboardpatches.extension.core.input.GboardEditorActions;
import dev.jason.gboardpatches.extension.toprowswipe.GboardScriptUndoStack;

/** Stable ownership runtime; version-private details enter only through {@link GboardGlobeDragPort}. */
public final class GboardGlobeDragRuntime {
    enum MarkerDownDisposition { PASS_THROUGH, CONSUME_ONLY, ARM_SESSION }

    private static final String TAG = "GboardPatches", LOG_PREFIX = "[gboard-globe-drag-18.5.4] ", MARKER = "__gboard_patches_globe_drag__";
    private static final long RELEASE_EVENT_GRACE_MS = 2_000L;
    private static final Object LOCK = new Object();
    private static final ThreadLocal<Boolean> DISPATCHING_NATIVE_ACTION = ThreadLocal.withInitial(() -> Boolean.FALSE);
    private static final Map<Object, Object> PATCHED_BY_ORIGINAL = Collections.synchronizedMap(new WeakHashMap<>());
    private static final Map<Object, Boolean> PATCHED_MARKERS = Collections.synchronizedMap(new WeakHashMap<>());
    private static final Map<Object, WeakReference<Object>> ORIGINAL_BY_PATCHED = Collections.synchronizedMap(new WeakHashMap<>());
    private static final Map<ClassLoader, WeakReference<GboardGlobeDragPort>> PORTS = Collections.synchronizedMap(new WeakHashMap<>());
    private static final AtomicInteger INFO_LOG_COUNT = new AtomicInteger(), ERROR_LOG_COUNT = new AtomicInteger();
    private static GboardGlobeDragSession session;
    private static WeakReference<Object> latestGlobeTracker = new WeakReference<>(null);
    private static int nextSessionId;

    private GboardGlobeDragRuntime() {}

    public static Object maybePatchMetadata(Object metadata, View view) {
        if (metadata == null || view == null) return metadata;
        try {
            GboardGlobeDragPort port = portFor(metadata);
            port.observeBoundKey(metadata, view);
            if (!port.isGlobeView(view)) return metadata;
            boolean enabled = isEnabled();
            metadata = metadataForBind(enabled, metadata);
            if (!enabled) { synchronized (LOCK) { session = null; latestGlobeTracker = new WeakReference<>(null); } return metadata; }
            if (isPatched(metadata)) return metadata;
            synchronized (PATCHED_BY_ORIGINAL) {
                Object cached = PATCHED_BY_ORIGINAL.get(metadata);
                if (cached != null) return cached;
                Object patched = port.patchGlobeMetadata(metadata, MARKER);
                if (patched == null) return metadata;
                PATCHED_BY_ORIGINAL.put(metadata, patched); PATCHED_MARKERS.put(patched, Boolean.TRUE);
                ORIGINAL_BY_PATCHED.put(patched, new WeakReference<>(metadata));
                logInfo("patched stock globe metadata"); return patched;
            }
        } catch (Throwable t) { logError("metadata patch failed", t); return metadata; }
    }

    public static boolean isDispatchingNativeAction() { return Boolean.TRUE.equals(DISPATCHING_NATIVE_ACTION.get()); }

    public static boolean maybeHandleInputEvent(InputMethodService service, Object event) {
        if (isDispatchingNativeAction() || service == null || event == null) return false;
        try {
            GboardGlobeDragPort port = portFor(service); GboardGlobeDragPort.InputSignal sig = port.inspectInputEvent(event, MARKER);
            long now = SystemClock.uptimeMillis();
            synchronized (LOCK) {
                expireSession(now);
                boolean patched = isPatched(sig.metadata);
                MarkerDownDisposition disp = markerDownDisposition(sig.markerDown, patched);
                if (disp == MarkerDownDisposition.CONSUME_ONLY) return true;
                if (disp == MarkerDownDisposition.ARM_SESSION) {
                    boolean admitted = isEnabled(); WeakReference<InputMethodService> ref = new WeakReference<>(service);
                    session = new GboardGlobeDragSession(++nextSessionId, latestGlobeTracker.get(),
                            s -> admitted && isEnabled() && performShortcut(port, ref, s), RELEASE_EVENT_GRACE_MS);
                    logInfo("session=" + session.id + " armed"); return true;
                }
                if ((session == null && !patched) || (sig.markerUp && patched) || session == null) return false;
                if ("LONG_PRESS".equals(sig.actionType)) {
                    if (session.state.isFailedActive()) return true;
                    if (patched) { session = null; return false; }
                    if (session.state.isAwaitingTerminal(now)) return consumeTargetLocked(port, sig.metadata, sig.selectedCode, now);
                    if (session.state.isActive()) { session.state.onTargetLongPress(); return true; }
                }
                if (!"PRESS".equals(sig.actionType)) return false;
                if (session.state.isFailedActive()) {
                    if (sig.languageSwitch && patched && !sig.chord) { session.abort(); session = null; return false; }
                    return sig.chord;
                }
                if (sig.languageSwitch && patched) {
                    if (sig.chord && (session.state.isAwaitingReplay(now) || session.state.isAwaitingTerminal(now))) { session.state.onReplayConsumed(); session = null; return true; }
                    session = null; return false;
                }
                return sig.chord && (session.state.canConsumeTerminal(now) ? consumeTargetLocked(port, sig.metadata, sig.selectedCode, now) : session.state.isAwaitingReplay(now));
            }
        } catch (Throwable t) { boolean c = failClosed(null, "input exception"); logError("input event failed", t); return c; }
    }

    public static boolean maybeHandleGestureDispatch(Object tracker, Object actionType, Object entry, Object metadata) {
        if (actionType == null || entry == null || metadata == null) return false;
        try {
            GboardGlobeDragPort port = portFor(metadata); GboardGlobeDragPort.GestureSignal sig = port.inspectGesture(actionType, entry, metadata);
            long now = SystemClock.uptimeMillis();
            synchronized (LOCK) {
                expireSession(now);
                if (session == null || !"PRESS".equals(sig.actionType) || (session.tracker != null && tracker != null && session.tracker != tracker)) return false;
                if (session.state.isFailedActive()) return true;
                boolean blockedLang = sig.languageSwitch && isPatched(sig.metadata);
                if (!session.state.canConsumeTerminal(now)) return !blockedLang && session.state.isAwaitingReplay(now) && session.shouldConsumeGestureReplay(tracker, now);
                return !blockedLang && consumeTargetLocked(port, sig.metadata, sig.selectedCode, now);
            }
        } catch (Throwable t) { boolean c = failClosed(tracker, "gesture exception"); logError("gesture dispatch failed", t); return c; }
    }

    private static boolean consumeTargetLocked(GboardGlobeDragPort port, Object md, int code, long now) throws Throwable {
        GboardGlobeDragPort.TargetSignal target = port.inspectTerminalTarget(md, code);
        if (!target.terminalCandidate) return true;
        int sid = session.id; GboardGlobeDragSession.CommitResult res = session.commitTarget(session.resolveTerminalShortcut(target), now);
        if (res.failure != null) logError("editor action failed", res.failure);
        logInfo("session=" + sid + " consumed shortcut=" + (res.shortcut == null ? "none" : res.shortcut.debugName) + " success=" + res.actionSucceeded);
        return true;
    }

    public static void onPointerOwner(Object tracker, View softKeyView) {
        if (tracker == null || softKeyView == null) return;
        try {
            GboardGlobeDragPort port = portFor(tracker); Object md = port.extractSoftKeyMetadata(softKeyView);
            int sid; String pressText;
            synchronized (LOCK) {
                long now = SystemClock.uptimeMillis(); expireSession(now);
                if (isPatched(md)) {
                    latestGlobeTracker = new WeakReference<>(tracker);
                    if (session != null && session.tracker == null) session.tracker = tracker;
                    if (session != null && (session.tracker == null || session.tracker == tracker)) session.onGlobeOwner();
                    return;
                }
                if (session == null || !session.state.canAcceptTargetOwner(now) || (session.tracker != null && session.tracker != tracker)) return;
                if (session.tracker == null) session.tracker = tracker;
                GboardGlobeDragPort.TargetSignal target = port.inspectPointerTarget(softKeyView, md);
                session.claimTarget(target); sid = session.id; pressText = target.pressText;
            }
            WeakReference<Object> ref = new WeakReference<>(tracker);
            if (!softKeyView.post(() -> {
                Object cur = ref.get(); if (cur == null) return;
                try {
                    synchronized (LOCK) {
                        long now = SystemClock.uptimeMillis(); expireSession(now);
                        if (session != null && session.id == sid && session.state.canAcceptTargetOwner(now)
                                && (session.tracker == null || session.tracker == cur) && port.cancelScheduledLongPress(cur)) {
                            logInfo("session=" + session.id + " cancelled target long press=" + pressText);
                        }
                    }
                } catch (Throwable t) { failClosed(cur, "deferred long-press cancellation exception"); logError("deferred long-press cancellation failed", t); }
            })) failClosed(tracker, "long-press cancellation post rejected");
        } catch (Throwable t) { failClosed(tracker, "pointer owner exception"); logError("pointer owner failed", t); }
    }

    public static void onPointerFinish(Object tracker) { handlePointerEnd(tracker, true); }
    public static void onPointerCancel(Object tracker) { handlePointerEnd(tracker, false); }

    private static void handlePointerEnd(Object tracker, boolean finish) {
        if (tracker == null) return;
        try {
            synchronized (LOCK) {
                if (latestGlobeTracker.get() == tracker) latestGlobeTracker = new WeakReference<>(null);
                if (session == null || (session.tracker != null && session.tracker != tracker)) return;
                long now = SystemClock.uptimeMillis();
                if (finish) {
                    if (session.hasActionableClaim()) {
                        GboardGlobeDragSession.CommitResult res = session.commitClaimedTarget(now);
                        if (res.failure != null) logError("pointer-finish editor action failed", res.failure);
                    } else session.onPointerFinish(tracker, now);
                } else if (!session.retainAcrossPointerCleanup(tracker, now)) { session.abort(); session = null; }
            }
        } catch (Throwable t) { failClosed(tracker, finish ? "pointer finish exception" : "pointer cancel exception"); logError(finish ? "pointer finish failed" : "pointer cancel failed", t); }
    }

    private static boolean performShortcut(WeakReference<InputMethodService> ref, GboardEditingShortcutPolicy.Shortcut sc) { return performShortcut(null, ref, sc); }

    static boolean performShortcut(GboardGlobeDragPort port, WeakReference<InputMethodService> ref, GboardEditingShortcutPolicy.Shortcut sc) {
        InputMethodService svc = ref == null ? null : ref.get(); InputConnection ic = svc == null ? null : svc.getCurrentInputConnection();
        if (ic == null || sc == null) return false;
        if (sc == GboardEditingShortcutPolicy.Shortcut.UNDO || sc == GboardEditingShortcutPolicy.Shortcut.REDO) {
            boolean undo = sc == GboardEditingShortcutPolicy.Shortcut.UNDO;
            return tryScriptHistorySafely(svc, undo) || dispatchNativeUndoRedoSafely(port, svc, sc)
                    || sendControlChord(ic, undo ? KeyEvent.KEYCODE_Z : KeyEvent.KEYCODE_Y, SystemClock.uptimeMillis());
        }
        boolean selAll = (sc == GboardEditingShortcutPolicy.Shortcut.COPY || sc == GboardEditingShortcutPolicy.Shortcut.CUT)
                && GboardLongPressQuickActionsRuntimeSettings.isSelectAllWhenUnselectedEnabled();
        return GboardEditorActions.perform(svc, sc.contextMenuActionId, selAll, () -> ref.get() == svc);
    }

    private static boolean tryScriptHistorySafely(InputMethodService svc, boolean undo) {
        try { return undo ? GboardScriptUndoStack.tryUndo(svc) : GboardScriptUndoStack.tryRedo(svc); }
        catch (Throwable t) { logError(undo ? "script undo failed" : "script redo failed", t); return false; }
    }

    private static boolean dispatchNativeUndoRedoSafely(GboardGlobeDragPort port, InputMethodService svc, GboardEditingShortcutPolicy.Shortcut sc) {
        if (port == null || svc == null) return false;
        boolean prev = isDispatchingNativeAction(); if (!prev) DISPATCHING_NATIVE_ACTION.set(Boolean.TRUE);
        try { return port.dispatchNativeUndoRedo(svc, sc); } catch (Throwable t) { logError("native undo/redo dispatch failed", t); return false; }
        finally { if (!prev) DISPATCHING_NATIVE_ACTION.remove(); }
    }

    static boolean sendControlChord(InputConnection ic, int keyCode, long now) {
        int meta = KeyEvent.META_CTRL_ON | KeyEvent.META_CTRL_LEFT_ON;
        boolean ctrlDown = false, keyDown = false, keyUp = false, ctrlUp = false;
        try {
            ctrlDown = true; boolean ok = ic.sendKeyEvent(new KeyEvent(now, now, KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_CTRL_LEFT, 0));
            keyDown = true; ok &= ic.sendKeyEvent(new KeyEvent(now, now, KeyEvent.ACTION_DOWN, keyCode, 0, meta));
            ok &= ic.sendKeyEvent(new KeyEvent(now, now, KeyEvent.ACTION_UP, keyCode, 0, meta)); keyUp = true;
            ok &= ic.sendKeyEvent(new KeyEvent(now, now, KeyEvent.ACTION_UP, KeyEvent.KEYCODE_CTRL_LEFT, 0)); ctrlUp = true;
            return ok;
        } finally {
            if (keyDown && !keyUp) trySendKey(ic, new KeyEvent(now, now, KeyEvent.ACTION_UP, keyCode, 0, meta));
            if (ctrlDown && !ctrlUp) trySendKey(ic, new KeyEvent(now, now, KeyEvent.ACTION_UP, KeyEvent.KEYCODE_CTRL_LEFT, 0));
        }
    }

    static MarkerDownDisposition markerDownDisposition(boolean down, boolean patched) {
        return !down ? MarkerDownDisposition.PASS_THROUGH : (patched ? MarkerDownDisposition.ARM_SESSION : MarkerDownDisposition.CONSUME_ONLY);
    }

    private static void trySendKey(InputConnection ic, KeyEvent e) { try { ic.sendKeyEvent(e); } catch (Throwable ignored) {} }

    private static GboardGlobeDragPort portFor(Object target) throws Throwable {
        if (target == null) throw new IllegalArgumentException("Target object is required");
        ClassLoader cl = target.getClass().getClassLoader();
        synchronized (PORTS) {
            WeakReference<GboardGlobeDragPort> ref = PORTS.get(cl); GboardGlobeDragPort c = ref == null ? null : ref.get();
            if (c != null) return c;
            GboardGlobeDragPort created = GboardGlobeDragPortFactory.create(cl);
            PORTS.put(cl, new WeakReference<>(created)); return created;
        }
    }

    private static boolean failClosed(Object tracker, String reason) {
        synchronized (LOCK) {
            if (session == null || (tracker != null && session.tracker != null && session.tracker != tracker)) return false;
            session.failClosed(SystemClock.uptimeMillis()); logInfo("session=" + session.id + " consumed as no-op: " + reason); return true;
        }
    }

    private static void expireSession(long now) { if (session != null && session.state.expire(now)) session = null; }
    private static boolean isPatched(Object md) { return md != null && Boolean.TRUE.equals(PATCHED_MARKERS.get(md)); }
    private static Object metadataForBind(boolean enabled, Object md) {
        if (enabled || md == null) return md;
        WeakReference<Object> ref = ORIGINAL_BY_PATCHED.get(md); Object orig = ref == null ? null : ref.get(); return orig == null ? md : orig;
    }
    private static boolean isEnabled() {
        try { return GboardLongPressQuickActionsRuntimeSettings.isGlobeDragEnabled(); } catch (Throwable t) { logError("enablement check failed", t); return false; }
    }
    private static void logInfo(String msg) { try { if (INFO_LOG_COUNT.getAndIncrement() < 40) Log.i(TAG, LOG_PREFIX + msg); } catch (Throwable ignored) {} }
    private static void logError(String msg, Throwable t) { try { if (ERROR_LOG_COUNT.getAndIncrement() < 8) Log.w(TAG, LOG_PREFIX + msg, t); } catch (Throwable ignored) {} }
}
