/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.hushtelegram.extension.telegram.misc;

import android.view.View;
import android.view.ViewParent;
import android.widget.EditText;

import java.util.Arrays;

import app.hushtelegram.extension.telegram.settings.FamilyNames;
import app.hushtelegram.extension.shared.diagnostics.HookStatus;

/**
 * Telegram's text editor for messages and captions, met once as it's made. The tools that watch
 * what's typed ({@link TextReplacements}, {@link MessageUndo}) hang on it with Android's own
 * listeners, so with their switches off there's a listener that asks its switch and nothing else.
 *
 * <p>Telegram uses the same editor for a group's name, a poll's question and more. Which one this is
 * only shows once it's on screen, by what it sits in.
 */
public final class MessageBox {
    private MessageBox() {}

    /** Neither the message box nor a caption. */
    static final int OTHER = 0;
    /** The box at the bottom of a chat. */
    static final int MESSAGE = 1;
    /** The caption under a photo, video or file about to be sent. */
    static final int CAPTION = 2;
    /** The caption in the photo viewer and stories, one box that goes from photo to photo. */
    static final int VIEWER_CAPTION = 3;

    /** How far up from the editor its message bar can be. */
    private static final int LEVELS = 8;

    /** Tells what a view around the editor is; a test swaps it. */
    interface Holders {
        int kindOf(Object parent);

        /** The message bar's chat, account and message being edited, equal while all three are the same. */
        default Object placeOf(Object bar) {
            return Arrays.asList(barDialog(bar), barAccount(bar), barEdited(bar));
        }

        default long dialogOf(Object bar) {
            return barDialog(bar);
        }

        default int accountOf(Object bar) {
            return barAccount(bar);
        }
    }

    static volatile Holders holders = MessageBox::holderKind;

    /** Telegram just made one of its text editors. */
    public static void made(View editor) {
        HookStatus.invoked(FamilyNames.NORMAL_PASTE);
        try {
            if (editor instanceof EditText) {
                EditText box = (EditText) editor;
                // Undo first, so a word is in its history before a replacement changes it.
                MessageUndo.watch(box);
                box.addTextChangedListener(new TextReplacements.Watcher(box));
            }
        } catch (Throwable failure) {
            HookStatus.threw(FamilyNames.NORMAL_PASTE, "text editor", failure);
        }
    }

    /**
     * What [editor] is for, by the views it sits in: {@link #MESSAGE}, {@link #CAPTION},
     * {@link #VIEWER_CAPTION} or {@link #OTHER}.
     */
    static int kind(View editor) {
        ViewParent holder = holder(editor);
        return holder == null ? OTHER : holders.kindOf(holder);
    }

    private static ViewParent holder(View editor) {
        ViewParent parent = editor.getParent();
        for (int level = 0; parent != null && level < LEVELS; level++) {
            if (holders.kindOf(parent) != OTHER) return parent;
            parent = parent.getParent();
        }
        return null;
    }

    /**
     * Where [editor], one of [kind], is now: equal to an earlier answer while it's still the same
     * chat, account and message being edited. A caption's box has one place, itself.
     */
    static Object place(View editor, int kind) {
        ViewParent holder = kind == MESSAGE ? holder(editor) : null;
        return holder == null ? (Object) kind : holders.placeOf(holder);
    }

    /** The chat the message box [editor] is for, or 0. */
    static long dialog(View editor) {
        ViewParent holder = holder(editor);
        return holder == null ? 0 : holders.dialogOf(holder);
    }

    /** The slot of the account the message box [editor] is for. */
    static int account(View editor) {
        ViewParent holder = holder(editor);
        return holder == null ? 0 : holders.accountOf(holder);
    }

    /**
     * Whether [parent] is Telegram's message bar, one of its caption fields or neither. The patch
     * fills this in, since the caption fields' names are the app's obfuscated ones.
     */
    private static int holderKind(Object parent) {
        return OTHER;
    }

    // The patch fills these in for undo: the message bar's chat, account and message being edited.
    private static long barDialog(Object bar) {
        return 0;
    }

    private static int barAccount(Object bar) {
        return 0;
    }

    private static Object barEdited(Object bar) {
        return null;
    }
}
