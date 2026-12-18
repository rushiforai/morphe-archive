/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/filemanager/src/main/java/app/zaxor/extension/filemanager/FileManagerHooks.java

package app.zaxor.extension.filemanager;

import android.app.Application;

@SuppressWarnings("unused")
public final class FileManagerHooks {

    private FileManagerHooks() {}

    public static void onApplicationCreate(Application app) {
        try {
            FileManagerRuntime.init(app);
        } catch (Throwable ignored) {}
    }

    public static void markFeatureApplied(String featureId) {
        try {
            FileManagerSettings.markApplied(featureId);
        } catch (Throwable ignored) {}
    }
}
