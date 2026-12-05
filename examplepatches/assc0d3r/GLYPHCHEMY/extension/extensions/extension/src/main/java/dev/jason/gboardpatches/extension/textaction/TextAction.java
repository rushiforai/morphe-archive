package dev.jason.gboardpatches.extension.textaction;

import android.view.inputmethod.InputConnection;

import dev.jason.gboardpatches.extension.ime.ImeService;

public final class TextAction implements Runnable {

    private static final int SELECT_ALL = 0;
    private static final int COPY = 1;
    private static final int PASTE = 2;

    private final int action;

    public TextAction(int action) {
        this.action = action;
    }

    @Override
    public void run() {
        InputConnection inputConnection = ImeService.connection();
        if (inputConnection == null) {
            return;
        }

        inputConnection.performContextMenuAction(menuAction());
    }

    private int menuAction() {
        switch (action) {
            case COPY:
                return android.R.id.copy;
            case PASTE:
                return android.R.id.paste;
            case SELECT_ALL:
            default:
                return android.R.id.selectAll;
        }
    }
}