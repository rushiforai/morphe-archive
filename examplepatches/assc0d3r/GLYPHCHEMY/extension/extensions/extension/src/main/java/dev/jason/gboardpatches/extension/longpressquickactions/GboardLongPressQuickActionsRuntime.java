package dev.jason.gboardpatches.extension.longpressquickactions;

import android.content.Context;
import android.inputmethodservice.InputMethodService;
import android.util.Log;
import android.view.KeyEvent;
import android.view.View;
import android.view.inputmethod.InputConnection;
import dev.jason.gboardpatches.extension.core.input.GboardEditorActions;
import dev.jason.gboardpatches.extension.editing.EditGuardRuntime;
import dev.jason.gboardpatches.extension.typing.GboardTypingRuntime;
import dev.jason.gboardpatches.extension.textshortcuts.GboardTextShortcutsRuntime;
import dev.jason.gboardpatches.extension.toprowswipe.GboardScriptUndoStack;
import dev.jason.gboardpatches.extension.customsettings.CustomSettingsHelper;

import java.lang.ref.WeakReference;
import java.util.Collections;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.concurrent.atomic.AtomicInteger;

public final class GboardLongPressQuickActionsRuntime {
    private static final String TAG = "GboardPatches";
    private static final String LOG_PREFIX = "[gboard-long-press-quick-actions-18.5.4] ";

    private static final ThreadLocal<Boolean> DISPATCHING_NATIVE_ACTION =
            ThreadLocal.withInitial(() -> Boolean.FALSE);

    private static final Map<ClassLoader,
            WeakReference<GboardLongPressQuickActionsReflectionHandles>>
            HANDLES_BY_CLASS_LOADER = Collections.synchronizedMap(new WeakHashMap<>());
    private static final Map<Object, Object> PATCHED_METADATA_BY_ORIGINAL =
            Collections.synchronizedMap(new WeakHashMap<>());
    private static final Map<Object, WeakReference<Object>> ORIGINAL_METADATA_BY_PATCHED =
            Collections.synchronizedMap(new WeakHashMap<>());
    private static final Map<Object, Boolean> UNPATCHED_METADATA_MARKERS =
            Collections.synchronizedMap(new WeakHashMap<>());
    /** Patched metadata mapped to its shortcut placement: true when the shortcut is first. */
    private static final Map<Object, Boolean> PATCHED_METADATA_MARKERS =
            Collections.synchronizedMap(new WeakHashMap<>());

    private static final AtomicInteger PATCH_LOG_COUNT = new AtomicInteger();
    private static final AtomicInteger SCHEDULE_LOG_COUNT = new AtomicInteger();
    private static final AtomicInteger ACTION_LOG_COUNT = new AtomicInteger();
    private static final AtomicInteger ERROR_LOG_COUNT = new AtomicInteger();

    private GboardLongPressQuickActionsRuntime() {
    }

    public static GboardLongPressQuickActionsReflectionHandles reflectionHandles(
            ClassLoader classLoader) throws Throwable {
        if (classLoader == null) {
            throw new IllegalArgumentException("Target ClassLoader is required");
        }
        synchronized (HANDLES_BY_CLASS_LOADER) {
            WeakReference<GboardLongPressQuickActionsReflectionHandles> reference =
                    HANDLES_BY_CLASS_LOADER.get(classLoader);
            GboardLongPressQuickActionsReflectionHandles cached =
                    reference == null ? null : reference.get();
            if (cached != null) {
                return cached;
            }
            GboardLongPressQuickActionsReflectionHandles created =
                    new GboardLongPressQuickActionsReflectionHandles(classLoader);
            HANDLES_BY_CLASS_LOADER.put(classLoader, new WeakReference<>(created));
            return created;
        }
    }

    public static Object maybePatchMetadata(Object metadata, View softKeyView) {
        metadata = GboardGlobeDragRuntime.maybePatchMetadata(metadata, softKeyView);
        return maybePatchMetadataWithPatcher(metadata, (candidate, shortcutFirst) -> {
            ClassLoader classLoader = candidate.getClass().getClassLoader();
            GboardLongPressQuickActionsReflectionHandles handles =
                    reflectionHandles(classLoader);
            Context context = softKeyView == null ? null : softKeyView.getContext();
            GboardLongPressQuickActionsPolicy.QuickAction action =
                    GboardLongPressQuickActionsPolicy.plan(
                            handles.extractKeyId(candidate),
                            handles.extractPressText(candidate),
                            handles.extractLongPressCodes(candidate));
            if (action == null) {
                return null;
            }
            Object patched = handles.insertLongPressAction(
                    context, candidate, action, shortcutFirst);
            if (patched != null) {
                logInfo(PATCH_LOG_COUNT, 30,
                        "inserted " + (shortcutFirst ? "first" : "last")
                                + " keycode=" + action.actionCode
                                + ", name=" + action.debugName
                                + ", icon=" + action.iconResName);
            }
            return patched;
        });
    }

    static Object maybePatchMetadataWithPatcher(Object metadata, MetadataPatcher patcher) {
        Object fallbackMetadata = metadata;
        try {
            boolean enabled = GboardLongPressQuickActionsRuntimeSettings.isEnabled();
            boolean shortcutFirst = GboardLongPressQuickActionsRuntimeSettings.isShortcutFirst();
            metadata = metadataForBind(enabled, shortcutFirst, metadata);
            fallbackMetadata = metadata != null ? metadata : fallbackMetadata;
            if (!enabled || patcher == null || metadata == null || isPatchedMetadata(metadata)
                    || Boolean.TRUE.equals(UNPATCHED_METADATA_MARKERS.get(metadata))) {
                return metadata;
            }
            synchronized (PATCHED_METADATA_BY_ORIGINAL) {
                Object cached = PATCHED_METADATA_BY_ORIGINAL.get(metadata);
                if (cached != null && hasPlacement(cached, shortcutFirst)) {
                    return cached;
                }
                Object patched = patcher.patch(metadata, shortcutFirst);
                if (patched == null) {
                    UNPATCHED_METADATA_MARKERS.put(metadata, Boolean.TRUE);
                    return metadata;
                }
                rememberPatchedMetadata(metadata, patched, shortcutFirst);
                return patched;
            }
        } catch (Throwable throwable) {
            markUnpatchedSafely(fallbackMetadata);
            logError("metadata patch failed", throwable);
            return fallbackMetadata;
        }
    }

    interface MetadataPatcher {
        Object patch(Object metadata, boolean shortcutFirst) throws Throwable;
    }

    public static boolean maybeHandleInputEvent(
            InputMethodService service,
            Object event) {
        if (service == null || event == null
                || GboardGlobeDragRuntime.isDispatchingNativeAction()
                || Boolean.TRUE.equals(DISPATCHING_NATIVE_ACTION.get())) {
            return false;
        }
        if (GboardGlobeDragRuntime.maybeHandleInputEvent(service, event)) {
            return true;
        }
        try {
            GboardLongPressQuickActionsReflectionHandles handles =
                    reflectionHandles(service.getClass().getClassLoader());
            Object metadata = handles.extractEventMetadata(event);
            String actionTypeName = handles.extractEventActionTypeName(event);
            int keyId = handles.extractKeyId(metadata);
            String pressText = handles.extractPressText(metadata);
            int selectedCode = handles.extractSelectedEventCode(event);
            if (GboardTypingRuntime.beforeInputEvent(service, actionTypeName, selectedCode)) {
                return true;
            }
            if (GboardTextShortcutsRuntime.maybeHandleInputEvent(
                    service, actionTypeName, pressText, selectedCode)) {
                return true;
            }
            boolean enabled = GboardLongPressQuickActionsRuntimeSettings.isEnabled();
            boolean quickActionEvent = GboardLongPressQuickActionsPolicy
                    .isQuickActionEvent(keyId, pressText, actionTypeName, selectedCode);
            if (shouldConsumeDisabledInjectedEvent(enabled, metadata, quickActionEvent)) {
                logInfo(ACTION_LOG_COUNT, 30, "suppressed disabled injected action");
                return true;
            }
            if (!enabled) {
                return false;
            }
            GboardEditingShortcutPolicy.Shortcut nativeShortcut =
                    GboardLongPressQuickActionsPolicy.nativeUndoRedoShortcut(selectedCode);
            if (nativeShortcut != null && quickActionEvent) {
                if (nativeShortcut == GboardEditingShortcutPolicy.Shortcut.UNDO
                        && EditGuardRuntime.tryRestoreWholeCut(
                                service.getCurrentInputConnection(),
                                service.getCurrentInputEditorInfo())) {
                    logInfo(ACTION_LOG_COUNT, 30, "restored whole-field cut");
                    return true;
                }
                if (maybeHandleScriptUndoRedo(service, nativeShortcut)) {
                    return true;
                }
                if (dispatchNativeUndoRedo(service, selectedCode, handles)) {
                    logInfo(ACTION_LOG_COUNT, 30,
                            "dispatched native " + nativeShortcut.debugName);
                    return true;
                }
                return dispatchShortcutHelperAction(
                        service,
                        nativeShortcut.ordinal,
                        GboardLongPressQuickActionsRuntimeSettings
                                .isSelectAllWhenUnselectedEnabled());
            }
            Integer routeCode =
                    GboardLongPressQuickActionsPolicy.routeCodeFor(
                            keyId, pressText, actionTypeName, selectedCode);
            if (routeCode == null) {
                return false;
            }
            return dispatchRouteCode(
                    service, routeCode.intValue(),
                    GboardLongPressQuickActionsRuntimeSettings.isSelectAllWhenUnselectedEnabled());
        } catch (Throwable throwable) {
            logError("input event handling failed", throwable);
            return false;
        }
    }

    static boolean maybeHandleScriptUndoRedo(
            InputMethodService service,
            GboardEditingShortcutPolicy.Shortcut shortcut) {
        try {
            if (shortcut == GboardEditingShortcutPolicy.Shortcut.UNDO
                    && GboardScriptUndoStack.tryUndo(service)) {
                logInfo(ACTION_LOG_COUNT, 30, "applied script undo");
                return true;
            }
            if (shortcut == GboardEditingShortcutPolicy.Shortcut.REDO
                    && GboardScriptUndoStack.tryRedo(service)) {
                logInfo(ACTION_LOG_COUNT, 30, "applied script redo");
                return true;
            }
        } catch (Throwable throwable) {
            logError("script undo/redo failed", throwable);
        }
        return false;
    }

    private static boolean dispatchNativeUndoRedo(
            InputMethodService service,
            int actionCode,
            GboardLongPressQuickActionsReflectionHandles handles) {
        if (service == null || handles == null || actionCode == 0) {
            return false;
        }
        boolean previous = Boolean.TRUE.equals(DISPATCHING_NATIVE_ACTION.get());
        if (!previous) {
            DISPATCHING_NATIVE_ACTION.set(Boolean.TRUE);
        }
        try {
            return handles.dispatchNativeKeyEvent(service, actionCode);
        } catch (Throwable throwable) {
            logError("native undo/redo dispatch failed", throwable);
            return false;
        } finally {
            if (!previous) {
                DISPATCHING_NATIVE_ACTION.remove();
            }
        }
    }

    public static void maybeEnsureLongPressScheduled(
            Object pointerTracker,
            View softKeyView) {
        try {
            GboardGlobeDragRuntime.onPointerOwner(pointerTracker, softKeyView);
            if (pointerTracker == null || softKeyView == null
                    || !GboardLongPressQuickActionsRuntimeSettings.isEnabled()) {
                return;
            }
            GboardLongPressQuickActionsReflectionHandles handles =
                    reflectionHandles(pointerTracker.getClass().getClassLoader());
            Object metadata = handles.extractSoftKeyMetadata(softKeyView);
            if (metadata == null) {
                return;
            }
            int keyId = handles.extractKeyId(metadata);
            String pressText = handles.extractPressText(metadata);
            int[] longPressCodes = handles.extractLongPressCodes(metadata);
            if (!GboardLongPressQuickActionsPolicy.containsAssignedAction(
                    keyId, pressText, longPressCodes)) {
                return;
            }
            handles.scheduleLongPress(pointerTracker);
            logInfo(SCHEDULE_LOG_COUNT, 30,
                    "ensured long-press schedule keyId=0x" + Integer.toHexString(keyId));
        } catch (Throwable throwable) {
            logError("long-press schedule failed", throwable);
        }
    }

    static boolean attemptContextMenuAction(InputConnection connection, int actionId) {
        return attemptContextMenuAction(connection, actionId, false);
    }

    static boolean attemptContextMenuAction(InputConnection connection, int actionId,
            boolean selectAllWhenUnselected) {
        return GboardEditorActions.perform(connection, actionId, selectAllWhenUnselected, () -> true);
    }

    static boolean consumeRecognizedContextMenuAction(InputConnection connection, int actionId) {
        return consumeRecognizedContextMenuAction(() -> connection, actionId);
    }

    static boolean consumeRecognizedContextMenuAction(InputConnectionSupplier supplier, int actionId) {
        return consumeRecognizedContextMenuAction(supplier, actionId, false);
    }

    static boolean consumeRecognizedContextMenuAction(InputConnectionSupplier supplier, int actionId,
            boolean selectAllWhenUnselected) {
        return consumeRecognizedContextMenuAction(supplier, actionId, selectAllWhenUnselected, null);
    }

    private static boolean consumeRecognizedContextMenuAction(InputConnectionSupplier supplier,
            int actionId, boolean selectAllWhenUnselected, InputMethodService service) {
        try {
            InputConnection connection = supplier == null ? null : supplier.get();
            boolean dispatched = service == null
                    ? attemptContextMenuAction(connection, actionId, selectAllWhenUnselected)
                    : GboardEditorActions.perform(service, actionId, selectAllWhenUnselected,
                            () -> service.getCurrentInputConnection() == connection);
            logInfo(ACTION_LOG_COUNT, 30,
                    (dispatched ? "dispatched" : "suppressed unavailable")
                            + " editorAction=0x" + Integer.toHexString(actionId));
        } catch (Throwable throwable) {
            logError("editor connection or action failed", throwable);
        }
        return true;
    }

    /**
     * Dispatches a resolved routeCode: raw KeyEvent (0x40000000\|keyCode), KeyShortcutHelper
     * special action (0x20000000\|ordinal), snippet slot (0x20000000\|0x100\|digit), or
     * context-menu action (any other value).
     */
    static boolean dispatchRouteCode(InputMethodService service, int routeCode,
            boolean selectAllWhenUnselected) {
        try {
            if (GboardLongPressQuickActionsPolicy.isRawKeyEventDispatch(routeCode)) {
                int keyCode = GboardLongPressQuickActionsPolicy.keyCodeFromRawRoute(routeCode);
                if (keyCode <= 0) {
                    return false;
                }
                return GboardEditorActions.sendKey(service, keyCode, () -> true);
            }
            if (GboardLongPressQuickActionsPolicy.isShortcutHelperAction(routeCode)) {
                int ordinal = GboardLongPressQuickActionsPolicy.ordinalFromHelperRoute(routeCode);
                return dispatchShortcutHelperAction(service, ordinal, selectAllWhenUnselected);
            }
            if (GboardLongPressQuickActionsPolicy.isSnippetSlot(routeCode)) {
                int digit = GboardLongPressQuickActionsPolicy.digitFromSnippetRoute(routeCode);
                return dispatchSnippetSlot(service, digit);
            }
            return consumeRecognizedContextMenuAction(
                    service::getCurrentInputConnection, routeCode, selectAllWhenUnselected, service);
        } catch (Throwable throwable) {
            logError("route dispatch failed", throwable);
            return false;
        }
    }

    private static boolean dispatchShortcutHelperAction(InputMethodService service, int ordinal,
            boolean selectAllWhenUnselected) {
        try {
            InputConnection connection = service.getCurrentInputConnection();
            if (connection == null) {
                return false;
            }
            // The route carries a GboardEditingShortcutPolicy ordinal; the helper needs its own
            // action id. Passing the ordinal to performContextMenuAction() reached no menu id.
            int special = KeyShortcutHelper.specialForOrdinal(ordinal);
            if (special == 0) {
                logInfo(ACTION_LOG_COUNT, 30, "shortcut helper has no action for ordinal " + ordinal);
                return false;
            }
            boolean performed = KeyShortcutHelper.perform(
                    service, connection, special, selectAllWhenUnselected);
            logInfo(ACTION_LOG_COUNT, 30,
                    (performed ? "performed" : "skipped") + " helperAction=0x"
                            + Integer.toHexString(special));
            return performed;
        } catch (Throwable throwable) {
            logError("shortcut helper action failed", throwable);
            return false;
        }
    }

    private static boolean dispatchSnippetSlot(InputMethodService service, int digit) {
        try {
            InputConnection connection = service.getCurrentInputConnection();
            if (connection == null) {
                return false;
            }
            if (!CustomSettingsHelper.hasDigitSnippet(digit)) {
                return false;
            }
            return KeyShortcutHelper.perform(
                    service, connection, KeyShortcutHelper.SPECIAL_DIGIT_SNIPPET_BASE + digit, false);
        } catch (Throwable throwable) {
            logError("snippet slot dispatch failed", throwable);
            return false;
        }
    }

    interface InputConnectionSupplier {
        InputConnection get() throws Throwable;
    }

    static void rememberPatchedMetadata(Object original, Object patched,
            boolean shortcutFirst) {
        if (original == null || patched == null) {
            return;
        }
        PATCHED_METADATA_BY_ORIGINAL.put(original, patched);
        ORIGINAL_METADATA_BY_PATCHED.put(patched, new WeakReference<>(original));
        PATCHED_METADATA_MARKERS.put(patched, Boolean.valueOf(shortcutFirst));
    }

    /**
     * Returns the stock metadata for a patched key that is disabled or was built for the other
     * shortcut placement, so the next bind restores it or rebuilds it in the current order.
     */
    static Object metadataForBind(boolean enabled, boolean shortcutFirst, Object metadata) {
        if (metadata == null || (enabled
                && (!isPatchedMetadata(metadata) || hasPlacement(metadata, shortcutFirst)))) {
            return metadata;
        }
        WeakReference<Object> originalReference = ORIGINAL_METADATA_BY_PATCHED.get(metadata);
        Object original = originalReference == null ? null : originalReference.get();
        return original == null ? metadata : original;
    }

    static boolean shouldConsumeDisabledInjectedEvent(boolean enabled, Object metadata,
            boolean quickActionEvent) {
        return !enabled && quickActionEvent && isPatchedMetadata(metadata);
    }

    private static boolean isPatchedMetadata(Object metadata) {
        return metadata != null && PATCHED_METADATA_MARKERS.get(metadata) != null;
    }

    private static boolean hasPlacement(Object patched, boolean shortcutFirst) {
        return Boolean.valueOf(shortcutFirst).equals(PATCHED_METADATA_MARKERS.get(patched));
    }

    private static void markUnpatchedSafely(Object metadata) {
        try {
            if (metadata != null) {
                UNPATCHED_METADATA_MARKERS.put(metadata, Boolean.TRUE);
            }
        } catch (Throwable ignored) {
            // Cache cleanup must not affect the keyboard path.
        }
    }

    private static void logInfo(AtomicInteger counter, int limit, String message) {
        try {
            if (counter.getAndIncrement() >= limit) {
                return;
            }
            Log.i(TAG, LOG_PREFIX + message);
        } catch (Throwable ignored) {
            // Logging must not affect the keyboard path.
        }
    }

    private static void logError(String message, Throwable throwable) {
        try {
            if (ERROR_LOG_COUNT.getAndIncrement() >= 8) {
                return;
            }
            Log.w(TAG, LOG_PREFIX + message, throwable);
        } catch (Throwable ignored) {
            // Logging must not affect the keyboard path.
        }
    }
}
