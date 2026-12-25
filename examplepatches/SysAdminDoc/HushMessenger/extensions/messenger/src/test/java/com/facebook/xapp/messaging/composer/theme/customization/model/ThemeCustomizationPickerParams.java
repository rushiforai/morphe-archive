package com.facebook.xapp.messaging.composer.theme.customization.model;

import com.facebook.messaging.model.threadkey.ThreadKey;

/** Test stand-in for Messenger's theme picker parameters, cut down to the chat they're for (A01 on 591). */
public final class ThemeCustomizationPickerParams {
    public final ThreadKey A01;

    public ThemeCustomizationPickerParams(ThreadKey thread) {
        A01 = thread;
    }
}
