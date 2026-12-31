/*
 * Copyright 2026 Vetra contributors
 * https://github.com/K1at3s/vetra-instagram-patches
 */
package app.hushgram.extension.instagram;

import android.content.Context;

import app.hushgram.extension.instagram.media.BackgroundPlay;
import app.hushgram.extension.instagram.misc.MediaCache;
import app.hushgram.extension.instagram.settings.SettingsStatus;
import app.hushgram.extension.shared.Utils;

/** Starts the features ported from HushGram, in the application's onCreate. */
public final class VetraStart {
    private VetraStart() {
    }

    public static void onApplicationCreate(Context application) {
        if (!Utils.isMainProcess()) return;
        if (SettingsStatus.backgroundPlay()) BackgroundPlay.watch(application);
        MediaCache.watch(application);
    }
}
