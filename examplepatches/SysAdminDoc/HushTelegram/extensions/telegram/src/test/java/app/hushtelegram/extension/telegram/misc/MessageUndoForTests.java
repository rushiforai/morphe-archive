/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import android.content.Context;
import android.view.Menu;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.PopupMenu;

import org.robolectric.RuntimeEnvironment;
import org.robolectric.shadows.ShadowLooper;

/** Types into a message box of its own and opens its text menu. */
public final class MessageUndoForTests {
    private MessageUndoForTests() {}

    /** Whether the text menu has Undo. */
    public static boolean offers() {
        MessageBox.Holders before = MessageBox.holders;
        try {
            MessageBox.holders = parent -> MessageBox.MESSAGE;
            Context context = RuntimeEnvironment.getApplication();
            EditText box = new EditText(context);
            MessageBox.made(box);
            new FrameLayout(context).addView(box);
            box.onCreateInputConnection(new EditorInfo()).commitText("a", 1);
            ShadowLooper.idleMainLooper();
            Menu menu = new PopupMenu(context, box).getMenu();
            box.getCustomInsertionActionModeCallback().onCreateActionMode(null, menu);
            return menu.findItem(MessageUndo.UNDO) != null;
        } finally {
            MessageBox.holders = before;
        }
    }
}
