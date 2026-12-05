package dev.jason.gboardpatches.extension.toolbar;

import android.inputmethodservice.InputMethodService;
import android.view.inputmethod.InputConnection;

import dev.jason.gboardpatches.extension.ime.ImeService;

public final class Hotkey implements Runnable {

    private final int slot;

    public Hotkey(int slot) {
        this.slot = slot;
    }

    @Override
    public void run() {
        InputMethodService service = ImeService.get();
        if (service == null) {
            return;
        }
        InputConnection connection = service.getCurrentInputConnection();
        if (connection == null) {
            return;
        }
        String text = Hotkeys.textOf(service, slot);
        if (text.trim().isEmpty()) {
            return;
        }
        connection.commitText(text, 1);
    }
}