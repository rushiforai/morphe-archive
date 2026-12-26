package dev.jason.gboardpatches.extension.typing;

import android.inputmethodservice.InputMethodService;
import android.view.KeyEvent;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputConnection;

import java.lang.ref.WeakReference;

import dev.jason.gboardpatches.extension.editing.EditGuardRuntime;

/** Coordinates the deduped typing-input features from the single Lpki;->ay(ojj) owner. */
public final class GboardTypingRuntime {
    private static WeakReference<EditorInfo> lastEditor = new WeakReference<>(null);

    private GboardTypingRuntime() {}

    public static void onEditorChanged(EditorInfo editorInfo) {
        if (lastEditor.get() != editorInfo) {
            lastEditor = new WeakReference<>(editorInfo);
            EditGuardRuntime.clearWholeCutSnapshot();
            SmartSpaceRuntime.onFinishInput();
            HeldDeleteRuntime.onDeleteReleased();
            ShiftRecaseGuard.clear();
        }
    }

    /** Returns true when the event was consumed and must not reach stock Gboard handling. */
    public static boolean beforeInputEvent(InputMethodService service, String actionTypeName,
            int selectedCode) {
        if (service == null) {
            return false;
        }
        try {
            EditorInfo info = service.getCurrentInputEditorInfo();
            onEditorChanged(info);
            HeldDeleteRuntime.configure(service);
            LayerDragGuard.configure(service);
            if ("UP".equals(actionTypeName) || "CANCEL".equals(actionTypeName)) {
                HeldDeleteRuntime.onDeleteReleased();
                return false;
            }
            if (!"PRESS".equals(actionTypeName) || selectedCode <= 0) {
                return false;
            }
            InputConnection connection = service.getCurrentInputConnection();
            if (connection == null) {
                return false;
            }
            switch (selectedCode) {
                case KeyEvent.KEYCODE_SPACE:
                    return SmartSpaceRuntime.onSpacePressed(connection, info);
                case KeyEvent.KEYCODE_DEL:
                    HeldDeleteRuntime.onDeletePressed();
                    BackspaceComposingGuard.beforeBackspace(connection);
                    return false;
                case KeyEvent.KEYCODE_FORWARD_DEL:
                    HeldDeleteRuntime.onDeletePressed();
                    return false;
                case KeyEvent.KEYCODE_ENTER:
                    SmartSpaceRuntime.onNonSpaceKey(connection);
                    EditGuardRuntime.onNonUndoKey();
                    HeldDeleteRuntime.onDeleteReleased();
                    ListContinuationRuntime.scheduleAfterEnter(service, connection, info);
                    return false;
                default:
                    SmartSpaceRuntime.onNonSpaceKey(connection);
                    EditGuardRuntime.onNonUndoKey();
                    HeldDeleteRuntime.onDeleteReleased();
                    return false;
            }
        } catch (Throwable ignored) {
            return false;
        }
    }
}
