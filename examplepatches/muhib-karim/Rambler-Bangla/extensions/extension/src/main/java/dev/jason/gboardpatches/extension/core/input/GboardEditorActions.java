package dev.jason.gboardpatches.extension.core.input;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.inputmethodservice.InputMethodService;
import android.os.SystemClock;
import android.text.InputType;
import android.view.KeyCharacterMap;
import android.view.KeyEvent;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputConnection;
import java.util.function.BooleanSupplier;

/** Public Android editor actions. A true result means dispatched, not confirmed by the app. */
public final class GboardEditorActions {
    private GboardEditorActions() {}

    public static boolean perform(InputMethodService service, int actionId, boolean selectAllWhenUnselected, BooleanSupplier isCurrent) {
        InputConnection ic = service == null || actionId == 0 || !isCurrent.getAsBoolean() ? null : service.getCurrentInputConnection();
        if (ic == null) return false;
        EditorInfo info = service.getCurrentInputEditorInfo();
        BooleanSupplier guard = guard(service, ic, info, isCurrent);
        if ((actionId == android.R.id.paste || actionId == android.R.id.pasteAsPlainText)
                && info != null && (info.inputType & InputType.TYPE_MASK_CLASS) == InputType.TYPE_NULL) {
            return pasteRawText(service, ic, guard);
        }
        return perform(ic, actionId, selectAllWhenUnselected, guard);
    }

    public static boolean sendKey(InputMethodService service, int keyCode, BooleanSupplier isCurrent) {
        InputConnection ic = service == null || keyCode <= 0 || !isCurrent.getAsBoolean() ? null : service.getCurrentInputConnection();
        return ic != null && sendKey(ic, keyCode, guard(service, ic, service.getCurrentInputEditorInfo(), isCurrent));
    }

    public static boolean sendKey(InputConnection ic, int keyCode, BooleanSupplier isCurrent) {
        if (ic == null || keyCode <= 0 || !isCurrent.getAsBoolean()) return false;
        long t = SystemClock.uptimeMillis();
        int flags = KeyEvent.FLAG_SOFT_KEYBOARD | KeyEvent.FLAG_KEEP_TOUCH_MODE;
        return ic.sendKeyEvent(new KeyEvent(t, t, KeyEvent.ACTION_DOWN, keyCode, 0, 0, KeyCharacterMap.VIRTUAL_KEYBOARD, 0, flags))
                && ic.sendKeyEvent(new KeyEvent(t, SystemClock.uptimeMillis(), KeyEvent.ACTION_UP, keyCode, 0, 0, KeyCharacterMap.VIRTUAL_KEYBOARD, 0, flags));
    }

    private static BooleanSupplier guard(InputMethodService s, InputConnection ic, EditorInfo info, BooleanSupplier isCurrent) {
        return () -> isCurrent.getAsBoolean() && s.getCurrentInputConnection() == ic && s.getCurrentInputEditorInfo() == info;
    }

    private static boolean pasteRawText(InputMethodService service, InputConnection ic, BooleanSupplier isCurrent) {
        ClipboardManager cm = service.getSystemService(ClipboardManager.class);
        ClipData clip = cm == null ? null : cm.getPrimaryClip();
        CharSequence val = clip != null && clip.getItemCount() > 0 ? clip.getItemAt(0).getText() : null;
        if (val == null || val.length() == 0 || !isCurrent.getAsBoolean()) return false;
        ic.beginBatchEdit();
        try {
            if (!isCurrent.getAsBoolean()) return false;
            ic.finishComposingText();
            return isCurrent.getAsBoolean() && ic.commitText(val.toString(), 1);
        } finally {
            ic.endBatchEdit();
        }
    }

    public static boolean perform(InputConnection ic, int actionId, boolean selectAllWhenUnselected, BooleanSupplier isCurrent) {
        if (ic == null || actionId == 0 || !isCurrent.getAsBoolean()) return false;
        if (actionId == android.R.id.copy || actionId == android.R.id.cut) {
            CharSequence sel = ic.getSelectedText(0);
            if (!isCurrent.getAsBoolean()) return false;
            if (sel == null || sel.length() == 0) {
                if (!selectAllWhenUnselected || !ic.performContextMenuAction(android.R.id.selectAll) || !isCurrent.getAsBoolean()) return false;
                sel = ic.getSelectedText(0);
                if (sel == null || sel.length() == 0 || !isCurrent.getAsBoolean()) return false;
            }
        }
        return ic.performContextMenuAction(actionId);
    }
}
