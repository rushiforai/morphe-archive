/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.maps;

import android.app.Activity;
import android.app.Notification;
import android.content.Context;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.speech.tts.TextToSpeech;
import android.util.Log;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;

/**
 * Navigation TTS Reliability & Warmup helper:
 * 1. Pre-binds the active TTS engine (System default when TTS_SYSTEM_ENGINE is enabled, else
 *    Google TTS if installed) once on MapsActivity launch so the first turn-by-turn spoken
 *    directions never drop or stutter on cold start.
 * 2. Runtime gate for preferring synthesized street-name speech over generic canned clips
 *    while preserving canned audio fallback and respecting Master Pause.
 */
public final class MapsTtsEnhancement {
    private static final String TAG = "ZaxorTtsWarmup";
    private static final String GOOGLE_TTS_ENGINE = "com.google.android.tts";
    private static final long INIT_TIMEOUT_SECONDS = 30L;

    private static final AtomicBoolean WARMUP_STARTED = new AtomicBoolean(false);
    private static volatile TextToSpeech warmClient;
    private static volatile String lastTransitAnnouncement = "";
    private static volatile long lastTransitAtMs = 0L;
    private static final Pattern STOPS_COUNT_PATTERN = Pattern.compile("(\\d+)\\s*(?:stops?|trạm|điểm dừng|bến)", Pattern.CASE_INSENSITIVE);

    private MapsTtsEnhancement() {}

    /** Checked by NavigationTtsEnhancementPatch hooks in Maps' audio provider factory/resolver/readiness. */
    public static boolean preferSynthesized() {
        boolean active = !ZaxorMapsPrefs.isMasterPaused() && ZaxorMapsPrefs.TTS_ENHANCEMENT;
        if (active) {
            ZaxorMapsPrefs.recordHit("tts.prefer_synth");
        }
        return active;
    }

    /** Called from MapsActivity.onResume to pre-warm TTS once per process when enabled. */
    public static void warmUp(Activity activity) {
        if (activity == null) return;
        try {
            ZaxorMapsPrefs.refresh(activity);
            if (ZaxorMapsPrefs.isMasterPaused() || !ZaxorMapsPrefs.TTS_ENHANCEMENT) return;
            if (!WARMUP_STARTED.compareAndSet(false, true)) return;
            final Context appCtx = activity.getApplicationContext();
            if (appCtx == null) {
                WARMUP_STARTED.set(false);
                return;
            }
            final Locale locale = activity.getResources().getConfiguration().getLocales().get(0);
            final boolean useSystemEngine = ZaxorMapsPrefs.TTS_SYSTEM_ENGINE;
            Thread t = new Thread(() -> bindEngine(appCtx, locale, useSystemEngine), "ZaxorTtsWarmup");
            t.setDaemon(true);
            t.setPriority(Thread.MIN_PRIORITY);
            t.start();
        } catch (Throwable err) {
            WARMUP_STARTED.set(false);
            Log.w(TAG, "TTS warmup launch skipped", err);
        }
    }

    private static void bindEngine(Context context, Locale locale, boolean useSystemEngine) {
        if (!useSystemEngine) {
            try {
                ApplicationInfo info = context.getPackageManager().getApplicationInfo(GOOGLE_TTS_ENGINE, 0);
                if (!info.enabled) return;
            } catch (PackageManager.NameNotFoundException missing) {
                return;
            } catch (Throwable ignored) {
                return;
            }
        }

        final CountDownLatch latch = new CountDownLatch(1);
        final int[] status = {TextToSpeech.ERROR};
        final AtomicReference<TextToSpeech> createdRef = new AtomicReference<>();
        TextToSpeech client = null;
        try {
            TextToSpeech.OnInitListener listener = result -> {
                status[0] = result;
                latch.countDown();
            };
            client = useSystemEngine
                    ? new TextToSpeech(context, listener)
                    : new TextToSpeech(context, listener, GOOGLE_TTS_ENGINE);
            createdRef.set(client);
            if (!latch.await(INIT_TIMEOUT_SECONDS, TimeUnit.SECONDS)) {
                safeShutdown(client);
                return;
            }
            if (status[0] != TextToSpeech.SUCCESS) {
                safeShutdown(client);
                return;
            }
            if (locale != null) {
                try {
                    client.setLanguage(locale);
                } catch (Throwable ignored) {}
            }
            warmClient = client;
            ZaxorMapsPrefs.recordHit("tts.warmed");
        } catch (Throwable err) {
            safeShutdown(client != null ? client : createdRef.get());
            Log.w(TAG, "TTS warmup bind failed", err);
        }
    }

    private static void safeShutdown(TextToSpeech tts) {
        if (tts == null) return;
        try {
            tts.shutdown();
        } catch (Throwable ignored) {}
    }

    /** Announces upcoming bus/transit stops via TTS when TRANSIT_VOICE_MODE (1..3) is enabled. */
    public static void observeTransitNotification(Notification notification) {
        if (notification == null || ZaxorMapsPrefs.isMasterPaused()) return;
        int mode = ZaxorMapsPrefs.TRANSIT_VOICE_MODE;
        if (mode <= 0) return;
        Context ctx = ZaxorMapsPrefs.getAppContext();
        if (ctx == null) return;
        Bundle extras = notification.extras;
        if (extras == null) return;
        CharSequence titleCs = extras.getCharSequence(Notification.EXTRA_TITLE);
        CharSequence textCs = extras.getCharSequence(Notification.EXTRA_TEXT);
        CharSequence subCs = extras.getCharSequence(Notification.EXTRA_SUB_TEXT);
        String title = titleCs != null ? titleCs.toString().trim() : "";
        String text = textCs != null ? textCs.toString().trim() : "";
        String sub = subCs != null ? subCs.toString().trim() : "";
        String combined = (title + " " + text + " " + sub).trim();
        if (combined.isEmpty()) return;
        String lower = combined.toLowerCase(Locale.ROOT);
        boolean isTransit = lower.contains("stop") || lower.contains("bus") || lower.contains("transit")
                || lower.contains("get off") || lower.contains("trạm") || lower.contains("bến")
                || lower.contains("xe buýt") || lower.contains("xuống") || lower.contains("điểm dừng");
        if (!isTransit) return;

        if (mode == 1 || mode == 2) {
            Matcher m = STOPS_COUNT_PATTERN.matcher(combined);
            if (m.find()) {
                try {
                    int stopsLeft = Integer.parseInt(m.group(1));
                    if (stopsLeft > mode) return;
                } catch (NumberFormatException ignored) {
                }
            } else if (!lower.contains("get off") && !lower.contains("arriving")
                    && !lower.contains("xuống") && !lower.contains("sắp đến")) {
                return;
            }
        }

        String announcement = !text.isEmpty() ? (title.isEmpty() ? text : (title + ". " + text)) : title;
        if (!sub.isEmpty() && !announcement.contains(sub)) {
            announcement = announcement + ". " + sub;
        }
        long now = System.currentTimeMillis();
        if (announcement.equals(lastTransitAnnouncement) && (now - lastTransitAtMs) < 20_000L) {
            return;
        }
        lastTransitAnnouncement = announcement;
        lastTransitAtMs = now;
        speakTransitAnnouncement(ctx, announcement);
    }

    private static void speakTransitAnnouncement(Context ctx, String phrase) {
        TextToSpeech client = warmClient;
        if (client != null) {
            try {
                client.speak(phrase, TextToSpeech.QUEUE_ADD, null, "zaxor_transit_stop");
                ZaxorMapsPrefs.recordHit("tts.transit_stop");
                return;
            } catch (Throwable ignored) {
            }
        }
        final Context appCtx = ctx.getApplicationContext() != null ? ctx.getApplicationContext() : ctx;
        final Locale locale = appCtx.getResources().getConfiguration().getLocales().get(0);
        new Thread(() -> {
            bindEngine(appCtx, locale, ZaxorMapsPrefs.TTS_SYSTEM_ENGINE);
            TextToSpeech bound = warmClient;
            if (bound != null) {
                try {
                    bound.speak(phrase, TextToSpeech.QUEUE_ADD, null, "zaxor_transit_stop");
                    ZaxorMapsPrefs.recordHit("tts.transit_stop");
                } catch (Throwable ignored) {
                }
            }
        }, "ZaxorTransitTts").start();
    }
}
