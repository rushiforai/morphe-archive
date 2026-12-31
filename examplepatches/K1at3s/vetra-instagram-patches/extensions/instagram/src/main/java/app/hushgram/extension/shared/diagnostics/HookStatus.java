/*
 * Copyright 2026 Vetra contributors
 * https://github.com/K1at3s/vetra-instagram-patches
 *
 * Stands in for the HushGram class of the same name, for the features ported from
 * https://github.com/SysAdminDoc/HushGram (GPLv3). See scripts/port-hushgram.py.
 */
package app.hushgram.extension.shared.diagnostics;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import app.hushgram.extension.shared.Logger;

/**
 * What HushGram keeps for its problem report. Here only a failure matters: it's logged once per hook,
 * since some hooks run on every frame.
 */
public final class HookStatus {
    private static final Set<String> LOGGED = ConcurrentHashMap.newKeySet();

    private HookStatus() {
    }

    public static void invoked(String family) {
    }

    public static void counted(String family, String what) {
    }

    public static void bound(String family, String name) {
    }

    public static void recoveredViewId(String family, String name) {
    }

    public static void missingViewId(String family, String name) {
        if (LOGGED.add(family + '#' + name)) Logger.printDebug(() -> family + ": no view id " + name);
    }

    public static void missingMember(String family, String kind, String owner, String name) {
        if (LOGGED.add(family + '#' + owner + '#' + name)) {
            Logger.printDebug(() -> family + ": no " + kind + " " + owner + "#" + name);
        }
    }

    public static void threw(String family, String name, Throwable failure) {
        if (LOGGED.add(family + '#' + name + " threw")) {
            Logger.printException(() -> family + ": the '" + name + "' hook failed", failure);
        }
    }
}
