package dev.jason.gboardpatches.extension.editingaccesspoints;

import android.inputmethodservice.InputMethodService;
import android.view.inputmethod.InputConnection;
import java.lang.ref.WeakReference;
import java.util.function.BooleanSupplier;
import dev.jason.gboardpatches.extension.core.input.GboardEditorActions;

/** No connection is retained across clicks. All production calls run on the IME main thread. */
public final class EditorActionSession {
    public interface Editor {
        InputConnection connection();
        default InputMethodService inputMethodService() { return null; }
    }

    private WeakReference<Editor> active = new WeakReference<>(null);
    private long generation;

    public void begin(Editor editor) { generation++; active = new WeakReference<>(editor); }
    public void end() { generation++; active.clear(); }
    public boolean execute(EditorAction action) { return execute(action, false); }

    public boolean execute(EditorAction action, boolean selectAllWhenUnselected) {
        Editor editor = active.get();
        long expectedGen = generation;
        if (editor == null || action == null) return false;
        try {
            InputConnection ic = editor.connection();
            BooleanSupplier current = () -> editor.connection() == ic && generation == expectedGen && active.get() == editor;
            InputMethodService svc = editor.inputMethodService();
            if (action.dispatchType == EditorAction.DispatchType.KEY_EVENT) {
                return svc == null ? GboardEditorActions.sendKey(ic, action.keyCode, current) : GboardEditorActions.sendKey(svc, action.keyCode, current);
            }
            return svc == null
                    ? GboardEditorActions.perform(ic, action.contextMenuId, selectAllWhenUnselected, current)
                    : GboardEditorActions.perform(svc, action.contextMenuId, selectAllWhenUnselected, current);
        } catch (Throwable ignored) {
            return false;
        }
    }
}
