/*
 * Native Gboard header-strip waveform host for Standard Voice Typing (reusing RamblerWaveformRuntime & 56 styles).
 *
 * Copyright (C) 2026 muhib-karim & Rambler Bangla contributors
 * Licensed under the GNU General Public License v3.0. See LICENSE and ATTRIBUTION.md.
 */
package dev.abotmaker.ramblerenhancements;

import android.app.Dialog;
import android.content.Context;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.LayerDrawable;
import android.inputmethodservice.InputMethodService;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.view.ViewStub;
import android.view.ViewTreeObserver;
import android.view.Window;
import java.lang.ref.WeakReference;
import java.util.IdentityHashMap;
import java.util.Map;

/** Hooks Gboard's Standard voice UI lifecycle so all 56 Rambler waveform styles animate across every mode. */
public final class RamblerStandardWaveformHost {
    static final long RESYNC_DELAY_MS = 60L, RESYNC_SECOND_DELAY_MS = 180L;

    private static final class SavedChildState {
        final int visibility;
        final float alpha;
        SavedChildState(int visibility, float alpha) {
            this.visibility = visibility;
            this.alpha = alpha;
        }
    }

    private static volatile Handler mainHandlerInstance;
    private static WeakReference<InputMethodService> serviceRef = new WeakReference<>(null);
    private static WeakReference<ViewGroup> headerHolderRef = new WeakReference<>(null);
    private static WeakReference<View> hostViewRef = new WeakReference<>(null);
    private static WeakReference<ViewTreeObserver> preDrawObserverRef = new WeakReference<>(null);
    private static final IdentityHashMap<View, SavedChildState> suppressedChildren = new IdentityHashMap<>();
    private static int leftEdgeId, rightEdgeId;
    private static View.OnLayoutChangeListener holderLayoutListener, hostLayoutListener;
    private static ViewTreeObserver.OnPreDrawListener preDrawListener;
    private static Drawable previousHostBg, attachedHostBg;
    private static RamblerLegacyWaveformDrawable waveformDrawable;
    private static boolean sessionActive;
    private static int sessionGen;
    private static Runnable pendingResyncRunnable, pendingSecondResyncRunnable;

    private RamblerStandardWaveformHost() {}

    private static Handler mainHandler() {
        Handler h = mainHandlerInstance;
        if (h != null) return h;
        synchronized (RamblerStandardWaveformHost.class) {
            if (mainHandlerInstance == null) mainHandlerInstance = new Handler(Looper.getMainLooper());
            return mainHandlerInstance;
        }
    }

    public static void onInputViewStarted(InputMethodService service) {
        if (service != null) serviceRef = new WeakReference<>(service);
        RamblerStandardVoiceRuntime.onInputViewStarted(service);
    }

    public static void onInputViewFinished() {
        onStandardVoiceStop();
        RamblerStandardVoiceRuntime.onInputViewFinished();
        serviceRef = new WeakReference<>(null);
    }

    public static boolean isSessionActive() { return sessionActive; }

    public static void onStandardVoiceStart(Context ctx) {
        if (RamblerOfflineVoiceController.isSessionActive()) return;
        if (ctx != null) RamblerWaveformRuntime.seedApplicationContext(ctx);
        final int gen = ++sessionGen;
        sessionActive = true;
        cancelResync();
        RamblerStandardVoiceRuntime.onStandardVoiceStart(ctx);
        RamblerWaveformRuntime.onVoiceStart();
        runOnMain(() -> {
            if (!sessionActive || sessionGen != gen || RamblerOfflineVoiceController.isSessionActive()) return;
            if (!RamblerVoiceOrbRuntime.isFloatingModeActive()) {
                attachToHeaderIfPossible(resolveService());
                scheduleResync(gen);
            }
        });
    }

    public static void onStandardSpeechLevel(int level) {
        if (RamblerOfflineVoiceController.isSessionActive()) return;
        final int norm = level < 0 ? 100 : Math.max(0, Math.min(100, level));
        RamblerVoiceOrbRuntime.onVoiceSpeechLevel(norm);
        runOnMain(() -> {
            if (!sessionActive || RamblerOfflineVoiceController.isSessionActive()
                    || RamblerVoiceOrbRuntime.isFloatingModeActive()) return;
            View hv = hostViewRef.get();
            if (hv == null || waveformDrawable == null || hv.getBackground() != attachedHostBg) {
                attachToHeaderIfPossible(resolveService());
                hv = hostViewRef.get();
            }
            RamblerLegacyWaveformDrawable d = waveformDrawable;
            if (d != null && hv != null) {
                if (!d.isActive() && !d.isSessionStopped()) d.start();
                suppressMiddleChildren(headerHolderRef.get(), hv, leftEdgeId, rightEdgeId);
                RamblerWaveformRuntime.onSpeechLevel(norm, d, hv);
                d.notifySpeechLevel();
            }
        });
    }

    public static void onStandardVoiceStop() {
        final boolean wasActive = sessionActive;
        sessionActive = false;
        sessionGen++;
        cancelResync();
        RamblerStandardVoiceRuntime.onStandardVoiceStop();
        runOnMain(() -> {
            detachWaveformOnly();
            if ((wasActive || !RamblerOfflineVoiceController.isSessionActive())
                    && !RamblerOfflineVoiceController.isSessionActive()) {
                RamblerVoiceOrbRuntime.onVoiceStop();
            }
        });
    }

    private static void scheduleResync(int gen) {
        cancelResync();
        Runnable first = () -> {
            pendingResyncRunnable = null;
            resyncHeaderIfActive(gen);
        };
        Runnable second = () -> {
            pendingSecondResyncRunnable = null;
            resyncHeaderIfActive(gen);
        };
        pendingResyncRunnable = first;
        pendingSecondResyncRunnable = second;
        mainHandler().postDelayed(first, RESYNC_DELAY_MS);
        mainHandler().postDelayed(second, RESYNC_SECOND_DELAY_MS);
    }

    private static void resyncHeaderIfActive(int gen) {
        if (!sessionActive || sessionGen != gen || RamblerOfflineVoiceController.isSessionActive()
                || RamblerVoiceOrbRuntime.isFloatingModeActive()) return;
        View hv = hostViewRef.get();
        if (hv == null || waveformDrawable == null || hv.getBackground() != attachedHostBg) {
            attachToHeaderIfPossible(resolveService());
        } else {
            suppressMiddleChildren(headerHolderRef.get(), hv, leftEdgeId, rightEdgeId);
        }
    }

    private static void cancelResync() {
        Runnable r1 = pendingResyncRunnable;
        pendingResyncRunnable = null;
        if (r1 != null) mainHandler().removeCallbacks(r1);
        Runnable r2 = pendingSecondResyncRunnable;
        pendingSecondResyncRunnable = null;
        if (r2 != null) mainHandler().removeCallbacks(r2);
    }

    private static void attachToHeaderIfPossible(InputMethodService svc) {
        ViewGroup[] resolved = resolveHeaderAndHost(svc);
        if (resolved == null) return;
        ViewGroup decor = resolved[0];
        ViewGroup holder = resolved[1];
        View host = resolved[2];
        Context uiCtx = decor.getContext() != null ? decor.getContext() : svc;
        android.content.res.Resources res = decor.getResources();
        String pkg = uiCtx != null ? uiCtx.getPackageName() : svc.getPackageName();
        int lId = res != null && pkg != null ? res.getIdentifier("key_pos_header_access_points_menu", "id", pkg) : 0;
        int rId = res != null && pkg != null ? res.getIdentifier("key_pos_header_power_key", "id", pkg) : 0;
        detachWaveformOnly();
        RamblerLegacyWaveformDrawable d = new RamblerLegacyWaveformDrawable();
        Drawable prev = host.getBackground();
        Drawable applied = prev != null ? new LayerDrawable(new Drawable[] {prev, d}) : d;
        if (applied instanceof LayerDrawable ld) ld.setPaddingMode(LayerDrawable.PADDING_MODE_STACK);
        headerHolderRef = new WeakReference<>(holder);
        hostViewRef = new WeakReference<>(host);
        leftEdgeId = lId;
        rightEdgeId = rId;
        previousHostBg = prev;
        attachedHostBg = applied;
        waveformDrawable = d;
        host.setBackground(applied);
        RamblerWaveformRuntime.onAttach(host, d);
        d.start();
        host.invalidate();
        suppressMiddleChildren(holder, host, lId, rId);
        installSuppressionListeners(holder, host);
    }

    private static void installSuppressionListeners(ViewGroup holder, View host) {
        if (holder != null) {
            holderLayoutListener = (v, l, t, r, b, ol, ot, or, ob) -> resuppressIfActive();
            try { holder.addOnLayoutChangeListener(holderLayoutListener); } catch (Throwable ignored) {}
        }
        if (host != null && host != holder) {
            hostLayoutListener = (v, l, t, r, b, ol, ot, or, ob) -> resuppressIfActive();
            try { host.addOnLayoutChangeListener(hostLayoutListener); } catch (Throwable ignored) {}
        }
        if (host != null) {
            preDrawListener = () -> { resuppressIfActive(); return true; };
            try {
                ViewTreeObserver vto = host.getViewTreeObserver();
                if (vto != null && vto.isAlive()) {
                    vto.addOnPreDrawListener(preDrawListener);
                    preDrawObserverRef = new WeakReference<>(vto);
                }
            } catch (Throwable ignored) {}
        }
    }

    private static void resuppressIfActive() {
        if (!sessionActive || RamblerOfflineVoiceController.isSessionActive()
                || RamblerVoiceOrbRuntime.isFloatingModeActive()) return;
        suppressMiddleChildren(headerHolderRef.get(), hostViewRef.get(), leftEdgeId, rightEdgeId);
    }

    private static void suppressMiddleChildren(ViewGroup holder, View waveHost, int lId, int rId) {
        if (holder == null && !(waveHost instanceof ViewGroup)) return;
        View cur = waveHost instanceof ViewGroup ? waveHost : (waveHost != null && waveHost.getParent() instanceof ViewGroup pg ? pg : holder);
        boolean reachedHolder = false;
        while (cur instanceof ViewGroup vg) {
            for (int i = 0; i < vg.getChildCount(); i++) {
                suppressChildIfVisible(vg.getChildAt(i), waveHost, lId, rId);
            }
            if (vg == holder) { reachedHolder = true; break; }
            ViewParent p = vg.getParent();
            cur = p instanceof ViewGroup pg ? pg : null;
        }
        if (!reachedHolder && holder != null) {
            for (int i = 0; i < holder.getChildCount(); i++) {
                suppressChildIfVisible(holder.getChildAt(i), waveHost, lId, rId);
            }
        }
    }

    private static void suppressChildIfVisible(View c, View waveHost, int lId, int rId) {
        if (c == null || c == waveHost || c instanceof ViewStub || isAncestorOf(c, waveHost)
                || RamblerOfflineHeaderBarHost.OVERLAY_TAG.equals(c.getTag())
                || RamblerOfflineHeaderBarHost.isEdgeSlotView(c, lId, rId)) return;
        int vis = c.getVisibility();
        if (vis == View.GONE) return;
        if (vis == View.VISIBLE || (suppressedChildren.containsKey(c) && c.getAlpha() > 0f)) {
            if (!suppressedChildren.containsKey(c)) {
                suppressedChildren.put(c, new SavedChildState(vis, c.getAlpha()));
            }
            c.setAlpha(0f);
            c.setVisibility(View.INVISIBLE);
        }
    }

    private static boolean isAncestorOf(View candidate, View target) {
        if (candidate == null || target == null) return false;
        for (ViewParent p = target.getParent(); p != null; p = p.getParent()) {
            if (p == candidate) return true;
        }
        return false;
    }

    private static void detachWaveformOnly() {
        ViewGroup holder = headerHolderRef.get();
        View hv = hostViewRef.get();
        ViewTreeObserver.OnPreDrawListener pdl = preDrawListener;
        preDrawListener = null;
        ViewTreeObserver savedVto = preDrawObserverRef.get();
        preDrawObserverRef = new WeakReference<>(null);
        if (pdl != null) {
            if (savedVto != null && savedVto.isAlive()) try { savedVto.removeOnPreDrawListener(pdl); } catch (Throwable ignored) {}
            if (hv != null) try {
                ViewTreeObserver vto = hv.getViewTreeObserver();
                if (vto != null && vto.isAlive() && vto != savedVto) vto.removeOnPreDrawListener(pdl);
            } catch (Throwable ignored) {}
        }
        View.OnLayoutChangeListener hll = holderLayoutListener;
        holderLayoutListener = null;
        if (holder != null && hll != null) try { holder.removeOnLayoutChangeListener(hll); } catch (Throwable ignored) {}
        View.OnLayoutChangeListener vll = hostLayoutListener;
        hostLayoutListener = null;
        if (hv != null && vll != null) try { hv.removeOnLayoutChangeListener(vll); } catch (Throwable ignored) {}
        for (Map.Entry<View, SavedChildState> e : suppressedChildren.entrySet()) {
            View v = e.getKey();
            SavedChildState s = e.getValue();
            if (v == null || s == null) continue;
            try {
                v.setAlpha(s.alpha);
                if (v.getVisibility() == View.INVISIBLE) v.setVisibility(s.visibility);
            } catch (Throwable ignored) {}
        }
        suppressedChildren.clear();
        RamblerLegacyWaveformDrawable d = waveformDrawable;
        Drawable exp = attachedHostBg, rest = previousHostBg;
        waveformDrawable = null;
        attachedHostBg = null;
        previousHostBg = null;
        leftEdgeId = 0;
        rightEdgeId = 0;
        headerHolderRef = new WeakReference<>(null);
        hostViewRef = new WeakReference<>(null);
        if (d != null) d.markSessionStopped();
        if (hv != null && exp != null && hv.getBackground() == exp) {
            try { hv.setBackground(rest); } catch (Throwable ignored) {}
        }
    }

    private static ViewGroup[] resolveHeaderAndHost(InputMethodService svc) {
        if (svc == null) return null;
        try {
            Dialog d = svc.getWindow();
            Window w = d == null ? null : d.getWindow();
            if (!(w != null && w.getDecorView() instanceof ViewGroup decorGroup)) return null;
            Context uiCtx = decorGroup.getContext() != null ? decorGroup.getContext() : svc;
            ViewGroup holder = RamblerOfflineHeaderBarHost.findHeaderHolder(uiCtx, decorGroup);
            if (holder == null) return null;
            View inner = RamblerOfflineHeaderBarHost.findScaledKeyboardViewInner(holder);
            View host = inner != null ? inner : holder;
            return new ViewGroup[] {decorGroup, holder, host instanceof ViewGroup hg ? hg : holder};
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static InputMethodService resolveService() {
        InputMethodService s = serviceRef.get();
        if (s == null) s = RamblerVoiceOrbRuntime.getActiveInputMethodService();
        if (s == null) s = RamblerAtMentionStripRuntime.getActiveService();
        return s;
    }

    private static void runOnMain(Runnable action) {
        if (action == null) return;
        Looper ml = Looper.getMainLooper();
        if (ml != null && Looper.myLooper() == ml) action.run();
        else mainHandler().post(action);
    }

    static boolean isAttachedForTesting() {
        View hv = hostViewRef.get();
        return sessionActive && hv != null && waveformDrawable != null && hv.getBackground() == attachedHostBg;
    }

    static Drawable installedDrawableForTesting() { return waveformDrawable; }

    static void resetForTesting() {
        sessionActive = false;
        sessionGen++;
        cancelResync();
        detachWaveformOnly();
        serviceRef = new WeakReference<>(null);
    }
}
