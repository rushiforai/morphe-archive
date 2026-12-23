/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import android.content.Context;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputConnection;
import android.widget.EditText;
import android.widget.FrameLayout;

import org.robolectric.RuntimeEnvironment;
import org.robolectric.shadows.ShadowLooper;

import app.hushtelegram.extension.telegram.settings.Settings;

/** Types a word from the list into a message box of its own. */
public final class TextReplacementsForTests {
    private TextReplacementsForTests() {}

    /** Whether the word turned into the longer text. */
    public static boolean replaces() {
        MessageBox.Holders before = MessageBox.holders;
        String list = Settings.TEXT_REPLACEMENT_LIST.savedValue();
        try {
            Settings.TEXT_REPLACEMENT_LIST.save("omw -> On my way");
            MessageBox.holders = parent -> MessageBox.MESSAGE;
            Context context = RuntimeEnvironment.getApplication();
            EditText box = new EditText(context);
            MessageBox.made(box);
            new FrameLayout(context).addView(box);
            InputConnection keyboard = box.onCreateInputConnection(new EditorInfo());
            keyboard.commitText("omw", 1);
            keyboard.commitText(" ", 1);
            ShadowLooper.idleMainLooper();
            return box.getText().toString().equals("On my way ");
        } finally {
            MessageBox.holders = before;
            Settings.TEXT_REPLACEMENT_LIST.save(list);
        }
    }
}
