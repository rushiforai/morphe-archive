/*
 * Lifecycle bridge for Translate indicator updates: zero-overlap Mic icon tint (no floating strip pill).
 *
 * Copyright (C) 2026 muhib-karim & Rambler Bangla contributors
 * Licensed under the GNU General Public License v3.0. See LICENSE and ATTRIBUTION.md.
 */
package dev.abotmaker.ramblerenhancements;

import android.app.Dialog;
import android.content.Context;
import android.inputmethodservice.InputMethodService;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import java.lang.ref.WeakReference;

/** Keeps Mic Translate tint synced and removes any legacy overlapping {@code ⇄ <LANG>} header pill. */
public final class RamblerVoiceTranslateStripOverlay {
    public static final String PILL_TAG = "rambler_voice_translate_under_strip_pill";
    private static volatile Handler mainHandlerInstance;
    private static volatile boolean inputViewActive;
    private static final Runnable REFRESH_LISTENER = RamblerVoiceTranslateStripOverlay::syncIfStarted;
    private static WeakReference<InputMethodService> serviceRef = new WeakReference<>(null);

    private RamblerVoiceTranslateStripOverlay() {}

    private static Handler mainHandler() {
        Handler h = mainHandlerInstance;
        if (h != null) return h;
        synchronized (RamblerVoiceTranslateStripOverlay.class) {
            if (mainHandlerInstance == null) mainHandlerInstance = new Handler(Looper.getMainLooper());
            return mainHandlerInstance;
        }
    }

    private static InputMethodService resolveActiveService(InputMethodService hint) {
        InputMethodService resolved = hint != null ? hint : serviceRef.get();
        if (resolved == null) resolved = RamblerVoiceOrbRuntime.getActiveInputMethodService();
        if (resolved == null) resolved = RamblerAtMentionStripRuntime.getActiveService();
        if (resolved != null) serviceRef = new WeakReference<>(resolved);
        return resolved;
    }

    static void syncIfStarted() {
        if (!inputViewActive) return;
        InputMethodService s = resolveActiveService(null);
        if (s == null) return;
        if (Looper.myLooper() == Looper.getMainLooper()) sync(s);
        else mainHandler().post(() -> sync(s));
    }

    static void scheduleSyncIfStarted(InputMethodService hint) {
        if (!inputViewActive) return;
        InputMethodService s = resolveActiveService(hint);
        if (s == null) return;
        if (Looper.myLooper() == Looper.getMainLooper()) sync(s);
        else mainHandler().post(() -> sync(s));
        mainHandler().removeCallbacks(REFRESH_LISTENER);
        mainHandler().postDelayed(REFRESH_LISTENER, 150L);
    }

    public static void onInputViewStarted(InputMethodService service) {
        inputViewActive = true;
        serviceRef = new WeakReference<>(service);
        RamblerMicWheelRuntime.onInputViewStarted(service);
        RamblerVoiceTranslateRuntime.setStripBadgeRefreshListener(REFRESH_LISTENER);
        mainHandler().removeCallbacks(REFRESH_LISTENER);
        mainHandler().postDelayed(REFRESH_LISTENER, 60L);
    }

    public static void onInputViewFinished() {
        inputViewActive = false;
        mainHandler().removeCallbacks(REFRESH_LISTENER);
        RamblerVoiceTranslateRuntime.setStripBadgeRefreshListener(null);
        removeExisting(serviceRef.get());
        RamblerMicWheelRuntime.onInputViewFinished();
        serviceRef = new WeakReference<>(null);
    }

    public static void sync(InputMethodService service) {
        if (service == null) return;
        try {
            removeExisting(service);
            RamblerMicWheelRuntime.syncMicTranslateTint(service);
        } catch (Throwable err) {
            android.util.Log.w("RamblerVoiceTranslate", "Strip overlay sync failed", err);
        }
    }

    static boolean shouldShowOverlayPill(Context ctx) {
        return false;
    }

    private static void removeExisting(InputMethodService service) {
        if (service == null) return;
        Dialog d = service.getWindow();
        Window w = d == null ? null : d.getWindow();
        if (w != null && w.getDecorView() instanceof ViewGroup decorGroup) {
            View existing = decorGroup.findViewWithTag(PILL_TAG);
            while (existing != null && existing.getParent() instanceof ViewGroup p) {
                p.removeView(existing);
                existing = decorGroup.findViewWithTag(PILL_TAG);
            }
        }
    }
}
