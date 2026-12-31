/*
 * Copyright 2026 Vetra contributors
 * https://github.com/K1at3s/vetra-instagram-patches
 *
 * Stands in for the HushGram class of the same name, for the features ported from
 * https://github.com/SysAdminDoc/HushGram (GPLv3). See scripts/port-hushgram.py.
 */
package app.hushgram.extension.instagram.direct;

import android.content.Context;

final class GlassChat {
    /** An open chat's message list. */
    static final String MESSAGE_LIST = "message_list";

    private GlassChat() {
    }

    static boolean on() {
        return false;
    }

    static int id(Context context, String name) {
        return MessagesLock.id(context, name);
    }
}
