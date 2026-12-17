/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/waze/src/main/java/app/zaxor/extension/waze/WazeSystemTtsBridge.java

package app.zaxor.extension.waze;

import android.content.Context;
import android.media.AudioAttributes;
import android.os.Build;
import android.os.Bundle;
import android.speech.tts.TextToSpeech;

import java.util.Locale;

public final class WazeSystemTtsBridge {

    private static volatile TextToSpeech engine;
    private static volatile boolean ready = false;
    private static volatile boolean initializing = false;
    private static volatile String pendingUtterance = null;

    private WazeSystemTtsBridge() {}

    public static boolean speak(Context context, String text, String utteranceId) {
        if (context == null || text == null || text.trim().isEmpty()) return false;
        final String clean = text.trim();
        try {
            if (engine != null && ready) {
                speakInternal(clean, utteranceId);
                return true;
            }
            pendingUtterance = clean;
            if (!initializing) {
                initializing = true;
                Context appCtx = context.getApplicationContext() != null ? context.getApplicationContext() : context;
                engine = new TextToSpeech(appCtx, status -> {
                    initializing = false;
                    if (status == TextToSpeech.SUCCESS && engine != null) {
                        try {
                            Locale loc = Locale.getDefault();
                            int res = engine.setLanguage(loc);
                            if (res == TextToSpeech.LANG_MISSING_DATA || res == TextToSpeech.LANG_NOT_SUPPORTED) {
                                engine.setLanguage(Locale.US);
                            }
                            if (Build.VERSION.SDK_INT >= 21) {
                                engine.setAudioAttributes(new AudioAttributes.Builder()
                                        .setUsage(AudioAttributes.USAGE_ASSISTANCE_NAVIGATION_GUIDANCE)
                                        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                                        .build());
                            }
                            ready = true;
                            String queued = pendingUtterance;
                            pendingUtterance = null;
                            if (queued != null && !queued.isEmpty()) {
                                speakInternal(queued, "wz_sys_tts_init");
                            }
                        } catch (Throwable ignored) {}
                    }
                });
            }
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static void speakInternal(String text, String utteranceId) {
        TextToSpeech tts = engine;
        if (tts == null || !ready) return;
        String id = (utteranceId != null && !utteranceId.isEmpty()) ? utteranceId : "wz_sys_tts";
        if (Build.VERSION.SDK_INT >= 21) {
            tts.speak(text, TextToSpeech.QUEUE_ADD, new Bundle(), id);
        } else {
            @SuppressWarnings("deprecation")
            int ignored = tts.speak(text, TextToSpeech.QUEUE_ADD, null);
        }
    }
}
