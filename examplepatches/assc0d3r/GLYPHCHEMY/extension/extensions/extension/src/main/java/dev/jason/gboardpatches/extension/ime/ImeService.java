package dev.jason.gboardpatches.extension.ime;

import android.inputmethodservice.InputMethodService;
import android.view.inputmethod.InputConnection;

public final class ImeService {

    private static volatile InputMethodService service;

    private ImeService() {}

    public static void setService(InputMethodService inputMethodService) {
        service = inputMethodService;
    }

    public static void clearService() {
        service = null;
    }

    public static InputMethodService get() {
        return service;
    }

    public static InputConnection connection() {
        InputMethodService inputMethodService = service;
        if (inputMethodService == null) {
            return null;
        }
        return inputMethodService.getCurrentInputConnection();
    }
}