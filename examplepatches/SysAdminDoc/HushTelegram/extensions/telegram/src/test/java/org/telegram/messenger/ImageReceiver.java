/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package org.telegram.messenger;

import android.view.View;

/** Test stand-in for a picture's place on screen, with the fields the extension reads as closed as Telegram has them. */
public class ImageReceiver {
    private View parentView;
    private Object currentParentObject;
    private boolean forceLoding;
    private String uniqKeyPrefix;
    private boolean attachedToWindow = true;

    /** The place shows something of [subject]. */
    public ImageReceiver of(Object subject) {
        currentParentObject = subject;
        return this;
    }

    public ImageReceiver in(View view) {
        parentView = view;
        return this;
    }

    public ImageReceiver prefixed(String prefix) {
        uniqKeyPrefix = prefix;
        return this;
    }

    public ImageReceiver tapped() {
        forceLoding = true;
        return this;
    }

    public void leave() {
        attachedToWindow = false;
    }
}
