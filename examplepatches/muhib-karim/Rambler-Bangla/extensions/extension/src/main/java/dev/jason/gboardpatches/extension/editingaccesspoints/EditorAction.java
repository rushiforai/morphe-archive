package dev.jason.gboardpatches.extension.editingaccesspoints;

import android.view.KeyEvent;
import dev.jason.gboardpatches.extension.R;

/** Android editor semantics; independent of keyboard language and Gboard transport codes. */
public enum EditorAction {
    SELECT_ALL("text_edit_select_all", DispatchType.CONTEXT_MENU, android.R.id.selectAll, true, "Select All", R.string.gboard_edit_ap_label_select_all, R.string.gboard_edit_ap_select_all),
    COPY("text_edit_copy", DispatchType.CONTEXT_MENU, android.R.id.copy, true, "Copy", R.string.gboard_edit_ap_label_copy, R.string.gboard_edit_ap_copy),
    CUT("text_edit_cut", DispatchType.CONTEXT_MENU, android.R.id.cut, true, "Cut", R.string.gboard_edit_ap_label_cut, R.string.gboard_edit_ap_cut),
    PASTE("text_edit_paste", DispatchType.CONTEXT_MENU, android.R.id.paste, true, "Paste", R.string.gboard_edit_ap_label_paste, R.string.gboard_edit_ap_paste),
    FORWARD_DELETE("text_edit_forward_delete", DispatchType.KEY_EVENT, KeyEvent.KEYCODE_FORWARD_DEL, false, "Forward Delete", R.string.gboard_edit_ap_label_forward_delete, R.string.gboard_edit_ap_forward_delete),
    PASTE_PLAIN_TEXT("text_edit_paste_plain_text", DispatchType.CONTEXT_MENU, android.R.id.pasteAsPlainText, false, "Paste Plain", R.string.gboard_edit_ap_label_paste_plain_text, R.string.gboard_edit_ap_paste_plain_text),
    HOME("text_edit_home", DispatchType.KEY_EVENT, KeyEvent.KEYCODE_MOVE_HOME, false, "Home", R.string.gboard_edit_ap_label_home, R.string.gboard_edit_ap_home),
    END("text_edit_end", DispatchType.KEY_EVENT, KeyEvent.KEYCODE_MOVE_END, false, "End", R.string.gboard_edit_ap_label_end, R.string.gboard_edit_ap_end),
    TAB("text_edit_tab", DispatchType.KEY_EVENT, KeyEvent.KEYCODE_TAB, false, "Tab", R.string.gboard_edit_ap_label_tab, R.string.gboard_edit_ap_tab),
    ARROW_LEFT("text_edit_arrow_left", DispatchType.KEY_EVENT, KeyEvent.KEYCODE_DPAD_LEFT, false, "Left", R.string.gboard_edit_ap_label_arrow_left, R.string.gboard_edit_ap_arrow_left),
    ARROW_RIGHT("text_edit_arrow_right", DispatchType.KEY_EVENT, KeyEvent.KEYCODE_DPAD_RIGHT, false, "Right", R.string.gboard_edit_ap_label_arrow_right, R.string.gboard_edit_ap_arrow_right),
    ARROW_UP("text_edit_arrow_up", DispatchType.KEY_EVENT, KeyEvent.KEYCODE_DPAD_UP, false, "Up", R.string.gboard_edit_ap_label_arrow_up, R.string.gboard_edit_ap_arrow_up),
    ARROW_DOWN("text_edit_arrow_down", DispatchType.KEY_EVENT, KeyEvent.KEYCODE_DPAD_DOWN, false, "Down", R.string.gboard_edit_ap_label_arrow_down, R.string.gboard_edit_ap_arrow_down);

    public enum DispatchType { CONTEXT_MENU, KEY_EVENT }

    public final String token;
    public final DispatchType dispatchType;
    public final int contextMenuId, keyCode;
    public final boolean defaultEnabled;
    final String defaultLabel;
    final int apLabelRes, settingsLabelRes;

    EditorAction(String token, DispatchType dispatchType, int code, boolean defaultEnabled,
            String defaultLabel, int apLabelRes, int settingsLabelRes) {
        this.token = token;
        this.dispatchType = dispatchType;
        this.contextMenuId = dispatchType == DispatchType.CONTEXT_MENU ? code : 0;
        this.keyCode = dispatchType == DispatchType.KEY_EVENT ? code : 0;
        this.defaultEnabled = defaultEnabled;
        this.defaultLabel = defaultLabel;
        this.apLabelRes = apLabelRes;
        this.settingsLabelRes = settingsLabelRes;
    }
}
