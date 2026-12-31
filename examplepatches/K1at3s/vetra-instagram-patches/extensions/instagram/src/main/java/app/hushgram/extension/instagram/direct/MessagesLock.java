/*
 * Copyright 2026 Vetra contributors
 * https://github.com/K1at3s/vetra-instagram-patches
 *
 * Stands in for the HushGram class of the same name, for the features ported from
 * https://github.com/SysAdminDoc/HushGram (GPLv3). See scripts/port-hushgram.py.
 */
package app.hushgram.extension.instagram.direct;

import android.content.Context;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import app.hushgram.extension.shared.Utils;

/** Looks up Instagram's view ids by name. */
final class MessagesLock {
    private static final Map<String, Integer> IDS = new ConcurrentHashMap<>();

    private MessagesLock() {
    }

    static int id(Context context, String name) {
        return IDS.computeIfAbsent(name,
                wanted -> context.getResources().getIdentifier(wanted, "id", Utils.resourcePackage(context)));
    }
}
