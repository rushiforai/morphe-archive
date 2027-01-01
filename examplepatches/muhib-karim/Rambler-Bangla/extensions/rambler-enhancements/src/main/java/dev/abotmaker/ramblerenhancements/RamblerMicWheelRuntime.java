/*
 * Full-keyboard Mic button long-press radial wheel & non-overlapping Translate icon tint.
 *
 * Copyright (C) 2026 muhib-karim & Rambler Bangla contributors
 * Licensed under the GNU General Public License v3.0. See LICENSE and ATTRIBUTION.md.
 */
package dev.abotmaker.ramblerenhancements;

import android.app.Dialog;
import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffColorFilter;
import android.graphics.RectF;
import android.inputmethodservice.InputMethodService;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;
import android.view.HapticFeedbackConstants;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.Toast;
import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.List;

/** Coordinates long-press voice-mode / Translate radial wheel on Gboard's header microphone key. */
public final class RamblerMicWheelRuntime {
    public static final String OVERLAY_TAG = "rambler_mic_voice_wheel_overlay";
    public static final long HOLD_DELAY_MS = 220L, TINT_RESYNC_DELAY_MS = 80L;
    private static final int TAG_TINT_STATE = 0x7f0b7f44, TAG_ICON_TINT_APPLIED = 0x7f0b7f45,
            TAG_ICON_ORIG_TINT_LIST = 0x7f0b7f46, TAG_ICON_ORIG_TINT_MODE = 0x7f0b7f47;
    private static final String TRANSLATE_DESC_SUFFIX = ", Translate active";

    private static volatile Handler mainHandlerInstance;
    private static volatile String cachedMicIdPkg;
    private static volatile int cachedMicId;
    private static WeakReference<InputMethodService> serviceRef = new WeakReference<>(null);
    private static WeakReference<View> trackedKeyboardRef = new WeakReference<>(null);
    private static WeakReference<View> trackedMicRef = new WeakReference<>(null);
    private static WeakReference<RamblerRadialWheelView> wheelRef = new WeakReference<>(null);
    private static WeakReference<View> overlayRootRef = new WeakReference<>(null);
    private static WeakReference<View> tintedMicRef = new WeakReference<>(null);

    private static boolean tracking, wheelOpen, syntheticallyCancelling;
    private static int activePointerId = MotionEvent.INVALID_POINTER_ID;
    private static float downX, downY, lastEventX, lastEventY;
    private static final int[] TMP_OFFSET = new int[2], TMP_WIN_LOC = new int[2], TMP_DECOR_LOC = new int[2];

    private static final Runnable HOLD_RUNNABLE = RamblerMicWheelRuntime::openWheelOnHold;
    private static final Runnable SYNC_TINT_RUNNABLE = () -> {
        RamblerOfflineVoiceSelectorRuntime.refreshVoiceMicIcon();
        syncMicTranslateTint(resolveService());
    };

    private RamblerMicWheelRuntime() {}

    private static Handler mainHandler() {
        Handler h = mainHandlerInstance;
        if (h != null) return h;
        synchronized (RamblerMicWheelRuntime.class) {
            if (mainHandlerInstance == null) mainHandlerInstance = new Handler(Looper.getMainLooper());
            return mainHandlerInstance;
        }
    }

    public static boolean isShowing() {
        RamblerRadialWheelView w = wheelRef.get();
        return wheelOpen && w != null && w.getParent() != null && w.isWheelOpen();
    }

    public static void onInputViewStarted(InputMethodService service) {
        serviceRef = new WeakReference<>(service);
        syncMicTranslateTint(service);
    }

    public static void onInputViewFinished() {
        mainHandler().removeCallbacks(SYNC_TINT_RUNNABLE);
        dismiss();
        clearMicTint(tintedMicRef.get());
        serviceRef = new WeakReference<>(null);
    }

    public static void dismiss() {
        cancelHoldTracking();
        wheelOpen = false;
        RamblerRadialWheelView w = wheelRef.get();
        wheelRef = new WeakReference<>(null);
        if (w != null && w.isWheelOpen()) w.cancelAndDismiss();
        View overlay = overlayRootRef.get();
        overlayRootRef = new WeakReference<>(null);
        if (overlay != null && overlay.getParent() instanceof ViewGroup vg) {
            vg.removeView(overlay);
            vg.requestLayout();
        }
        InputMethodService svc = resolveService();
        if (svc != null) {
            Dialog d = svc.getWindow();
            Window win = d == null ? null : d.getWindow();
            if (win != null && win.getDecorView() != null) win.getDecorView().requestLayout();
        }
    }

    static void resetForTesting() {
        mainHandler().removeCallbacks(SYNC_TINT_RUNNABLE);
        dismiss();
        clearMicTint(tintedMicRef.get());
        cachedMicIdPkg = null;
        cachedMicId = 0;
        serviceRef = new WeakReference<>(null);
    }

    private static boolean isAnyVoiceSessionActive() {
        return RamblerOfflineVoiceController.isSessionActive()
                || RamblerStandardWaveformHost.isSessionActive()
                || RamblerSpacebarTrigger.isActiveRamblerSessionFast();
    }

    public static boolean onKeyboardTouchEvent(View keyboardView, MotionEvent event) {
        if (keyboardView == null || event == null || syntheticallyCancelling) return false;
        if (RamblerVoiceOrbRuntime.isFloatingModeActive() || RamblerOfflineVoiceController.isSessionActive()
                || RamblerStandardWaveformHost.isSessionActive()
                || HexInlineMenuView.isShowing() || RamblerVoiceTranslateSheet.isShowing()
                || RamblerBanglaAiSheet.isShowing()) {
            if (tracking || wheelOpen) dismiss();
            return false;
        }
        int action = event.getActionMasked();
        if (wheelOpen) return handleOpenWheelTouch(keyboardView, event, action);
        if (action == MotionEvent.ACTION_DOWN) {
            cancelHoldTracking();
            if (event.getPointerCount() != 1 || keyboardView.getVisibility() != View.VISIBLE) return false;
            View micKey = findMicKey(keyboardView);
            if (micKey == null || !isPointInView(keyboardView, micKey, event.getX(), event.getY())) return false;
            if (RamblerSpacebarTrigger.isActiveRamblerSessionFast()) return false;
            tracking = true;
            activePointerId = event.getPointerId(0);
            downX = lastEventX = event.getX();
            downY = lastEventY = event.getY();
            trackedKeyboardRef = new WeakReference<>(keyboardView);
            trackedMicRef = new WeakReference<>(micKey);
            mainHandler().removeCallbacks(HOLD_RUNNABLE);
            mainHandler().postDelayed(HOLD_RUNNABLE, HOLD_DELAY_MS);
            return false;
        }
        if (!tracking) return false;
        if (action == MotionEvent.ACTION_MOVE) {
            int idx = event.findPointerIndex(activePointerId);
            if (idx < 0 || event.getPointerCount() != 1) { cancelHoldTracking(); return false; }
            float x = event.getX(idx), y = event.getY(idx);
            lastEventX = x; lastEventY = y;
            float slop = scaledSlop(keyboardView.getContext());
            float dx = x - downX, dy = y - downY;
            if (dx * dx + dy * dy > slop * slop) cancelHoldTracking();
            return false;
        }
        if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL
                || action == MotionEvent.ACTION_POINTER_DOWN) {
            cancelHoldTracking();
        }
        return false;
    }

    private static boolean handleOpenWheelTouch(View keyboardView, MotionEvent event, int action) {
        RamblerRadialWheelView w = wheelRef.get();
        if (w == null || w.getParent() == null) { dismiss(); return false; }
        InputMethodService svc = resolveService();
        FrameLayout decor = HexInlineMenuView.resolveDecorFrame(svc);
        if (action == MotionEvent.ACTION_MOVE) {
            int idx = event.findPointerIndex(activePointerId);
            float x = idx >= 0 ? event.getX(idx) : event.getX();
            float y = idx >= 0 ? event.getY(idx) : event.getY();
            float[] mapped = mapToDecor(keyboardView, decor, x, y);
            w.updatePointer(mapped[0], mapped[1]);
            return true;
        }
        if (action == MotionEvent.ACTION_UP) {
            w.commitAndDismiss();
            detachOverlayOnly();
            return true;
        }
        if (action == MotionEvent.ACTION_CANCEL) {
            dismiss();
            return true;
        }
        return action == MotionEvent.ACTION_POINTER_DOWN;
    }

    private static void openWheelOnHold() {
        if (!tracking || wheelOpen) return;
        View kb = trackedKeyboardRef.get(), mic = trackedMicRef.get();
        if (kb == null || mic == null || kb.getVisibility() != View.VISIBLE || mic.getVisibility() != View.VISIBLE) {
            cancelHoldTracking(); return;
        }
        InputMethodService svc = resolveService();
        FrameLayout decor = HexInlineMenuView.resolveDecorFrame(svc);
        if (svc == null || decor == null) { cancelHoldTracking(); return; }
        if (RamblerVoiceOrbRuntime.isFloatingModeActive() || isAnyVoiceSessionActive()
                || HexInlineMenuView.isShowing() || RamblerVoiceTranslateSheet.isShowing()
                || RamblerBanglaAiSheet.isShowing()) {
            cancelHoldTracking(); return;
        }
        tracking = false;
        dispatchSyntheticCancel(kb);
        try { mic.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS); } catch (Throwable ignored) {}

        Context uiCtx = decor.getContext() != null ? decor.getContext() : svc;
        View stale = decor.findViewWithTag(OVERLAY_TAG);
        if (stale != null && stale.getParent() instanceof ViewGroup vg) vg.removeView(stale);

        RamblerRadialWheelView wheel = new RamblerRadialWheelView(uiCtx);
        wheel.setTag(OVERLAY_TAG);
        RamblerKeyboardThemeSampler.KeyboardPalette pal =
                RamblerKeyboardThemeSampler.sampleFromInputView(svc, decor, null, false);
        wheel.applyKeyboardPalette(pal);
        wheel.setListener(new RamblerRadialWheelView.Listener() {
            @Override public void onSectorCommitted(RamblerRadialWheelView.Sector s) {
                wheelOpen = false;
                if (s != null) handleMicWheelSectorCommitted(uiCtx, svc, s);
                detachOverlayOnly();
            }
            @Override public void onWheelCancelled() {
                wheelOpen = false;
                detachOverlayOnly();
            }
        });
        decor.addView(wheel, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        float[] anchor = mapMicCenterToDecor(mic, decor);
        float[] ptr = mapToDecor(kb, decor, lastEventX, lastEventY);
        RectF safe = RamblerVoiceOrbRuntime.computeSafeBounds(uiCtx, decor);
        String activeMode = RamblerEnhancementsSettings.readEffectiveVoiceTypingMode(uiCtx);
        RamblerVoiceTranslateSettings.Snapshot tCfg = RamblerVoiceTranslateSettings.snapshot(uiCtx);
        boolean opened = wheel.openMicVoiceWheel(activeMode, tCfg.enabled,
                formatWheelTranslateBadge(tCfg),
                anchor[0], anchor[1], ptr[0], ptr[1], safe);
        if (!opened) {
            decor.removeView(wheel);
            cancelHoldTracking();
            return;
        }
        wheelRef = new WeakReference<>(wheel);
        overlayRootRef = new WeakReference<>(wheel);
        wheelOpen = true;
        decor.requestLayout();
    }

    private static void detachOverlayOnly() {
        wheelOpen = false;
        activePointerId = MotionEvent.INVALID_POINTER_ID;
        trackedKeyboardRef = new WeakReference<>(null);
        trackedMicRef = new WeakReference<>(null);
        wheelRef = new WeakReference<>(null);
        View overlay = overlayRootRef.get();
        overlayRootRef = new WeakReference<>(null);
        if (overlay != null && overlay.getParent() instanceof ViewGroup vg) {
            vg.removeView(overlay);
            vg.requestLayout();
        }
        InputMethodService svc = resolveService();
        if (svc != null) {
            Dialog d = svc.getWindow();
            Window win = d == null ? null : d.getWindow();
            if (win != null && win.getDecorView() != null) win.getDecorView().requestLayout();
        }
    }

    private static void cancelHoldTracking() {
        tracking = false;
        mainHandler().removeCallbacks(HOLD_RUNNABLE);
        if (!wheelOpen) {
            activePointerId = MotionEvent.INVALID_POINTER_ID;
            trackedKeyboardRef = new WeakReference<>(null);
            trackedMicRef = new WeakReference<>(null);
        }
    }

    private static void dispatchSyntheticCancel(View keyboardView) {
        long now = android.os.SystemClock.uptimeMillis();
        MotionEvent cancel = MotionEvent.obtain(now, now, MotionEvent.ACTION_CANCEL, lastEventX, lastEventY, 0);
        syntheticallyCancelling = true;
        try { keyboardView.dispatchTouchEvent(cancel); }
        catch (Throwable ignored) {}
        finally { syntheticallyCancelling = false; cancel.recycle(); }
    }

    static void handleMicWheelSectorCommitted(Context ctx, InputMethodService svc, RamblerRadialWheelView.Sector sector) {
        if (ctx == null || sector == null) return;
        switch (sector.type) {
            case RamblerRadialWheelView.TYPE_VOICE_MODE_RAMBLER_PLUS ->
                    switchVoiceMode(ctx, RamblerEnhancementsSettings.VOICE_MODE_RAMBLER_PLUS, "Rambler+");
            case RamblerRadialWheelView.TYPE_VOICE_MODE_STANDARD ->
                    switchVoiceMode(ctx, RamblerEnhancementsSettings.VOICE_MODE_STANDARD, "Standard");
            case RamblerRadialWheelView.TYPE_VOICE_MODE_OFFLINE ->
                    switchVoiceMode(ctx, RamblerEnhancementsSettings.VOICE_MODE_OFFLINE, "Offline (Beta)");
            case RamblerRadialWheelView.TYPE_TOGGLE_TRANSLATE -> {
                String msg = toggleTranslateDirect(ctx, svc);
                showFeedback(ctx, msg);
            }
            case RamblerRadialWheelView.TYPE_VOICE_SETTINGS -> {
                if (RamblerEnhancementsSettings.isOfflineVoiceMode(ctx)) HexInlineMenuView.openOfflineStudio(ctx);
                else HexInlineMenuView.openVoiceTranslateSettings(ctx);
            }
            default -> {}
        }
    }

    static String formatWheelTranslateBadge(RamblerVoiceTranslateSettings.Snapshot tCfg) {
        if (tCfg == null) return "EN";
        if (tCfg.enabled && tCfg.bidirectional) {
            return RamblerVoiceTranslateSettings.badgeForCode(
                    RamblerVoiceTranslateSettings.resolveBidirectionalPartner(tCfg.sourceLang, tCfg.targetLang))
                    + "\u21C4" + RamblerVoiceTranslateSettings.badgeForCode(tCfg.targetLang);
        }
        return RamblerVoiceTranslateSettings.badgeForCode(tCfg.targetLang);
    }

    static String toggleTranslateDirect(Context ctx, InputMethodService svc) {
        boolean next = !RamblerVoiceTranslateSettings.snapshot(ctx).enabled;
        RamblerVoiceTranslateSettings.writeEnabled(ctx, next);
        RamblerVoiceTranslateRuntime.notifySettingsChanged();
        syncMicTranslateTint(svc != null ? svc : resolveService());
        return next
                ? ("\u21C4 Translate ON (" + RamblerVoiceTranslateSettings.formatCompactBadge(ctx) + ")")
                : "Translate OFF";
    }

    static String cycleVoiceMode(Context ctx) {
        String cur = RamblerEnhancementsSettings.readEffectiveVoiceTypingMode(ctx);
        String next, label;
        if (RamblerEnhancementsSettings.VOICE_MODE_RAMBLER_PLUS.equals(cur)) {
            if (RamblerEnhancementsSettings.isOfflineVoiceAvailable(ctx)) {
                next = RamblerEnhancementsSettings.VOICE_MODE_OFFLINE;
                label = "Offline (Beta)";
            } else {
                next = RamblerEnhancementsSettings.VOICE_MODE_STANDARD;
                label = "Standard";
            }
        } else if (RamblerEnhancementsSettings.VOICE_MODE_OFFLINE.equals(cur)) {
            next = RamblerEnhancementsSettings.VOICE_MODE_STANDARD;
            label = "Standard";
        } else {
            next = RamblerEnhancementsSettings.VOICE_MODE_RAMBLER_PLUS;
            label = "Rambler+";
        }
        switchVoiceMode(ctx, next, label);
        return label;
    }

    static void switchVoiceMode(Context ctx, String mode, String label) {
        if (ctx == null) return;
        if (!RamblerEnhancementsSettings.VOICE_MODE_OFFLINE.equals(mode)
                && RamblerOfflineVoiceController.isSessionActive()) {
            RamblerOfflineVoiceController.cancelActive();
        }
        if (!RamblerEnhancementsSettings.VOICE_MODE_STANDARD.equals(mode)) {
            RamblerStandardWaveformHost.onStandardVoiceStop();
        }
        if (!RamblerEnhancementsSettings.writeActiveVoiceTypingMode(ctx, mode)) {
            showFeedback(ctx, "Voice mode could not be saved");
            return;
        }
        RamblerVoiceTranslateRuntime.notifySettingsChanged();
        if (RamblerEnhancementsSettings.VOICE_MODE_OFFLINE.equals(mode)) {
            if (!RamblerOfflineVoiceSelectorRuntime.hasAnyInstalledOfflineAsrPack(ctx)) {
                RamblerDirectAsrModelManager.ModelPackDescriptor rec = RamblerOfflineModelCatalog.findPack(RamblerOfflineModelCatalog.PACK_TINYASR_BN);
                InputMethodService svc = resolveService();
                if (rec != null && svc != null) {
                    showFeedback(ctx, "TinyASR Bangla (34.2 MB) needed");
                    RamblerOfflineVoiceController.startModelDownloadFromIme(
                            ctx.getApplicationContext() != null ? ctx.getApplicationContext() : ctx, svc, rec);
                } else {
                    showFeedback(ctx, "Download TinyASR Bangla in Settings");
                }
                mainHandler().removeCallbacks(SYNC_TINT_RUNNABLE);
                mainHandler().postDelayed(SYNC_TINT_RUNNABLE, TINT_RESYNC_DELAY_MS);
                return;
            }
            RamblerOfflineVoiceBackendClient.prewarmAsync(ctx);
        }
        mainHandler().removeCallbacks(SYNC_TINT_RUNNABLE);
        mainHandler().postDelayed(SYNC_TINT_RUNNABLE, TINT_RESYNC_DELAY_MS);
        showFeedback(ctx, "Voice: " + label);
    }

    public static void syncMicTranslateTint(InputMethodService svc) {
        if (svc == null) { clearMicTint(tintedMicRef.get()); return; }
        try {
            Dialog d = svc.getWindow();
            Window w = d == null ? null : d.getWindow();
            if (!(w != null && w.getDecorView() instanceof ViewGroup decorGroup)) return;
            ViewGroup headerHolder = RamblerOfflineHeaderBarHost.findHeaderHolder(svc, decorGroup);
            View micKey = headerHolder != null ? findMicKey(headerHolder) : findMicKey(decorGroup);
            View prev = tintedMicRef.get();
            if (prev != null && prev != micKey) clearMicTint(prev);
            if (micKey == null) return;
            boolean active = RamblerVoiceTranslateSettings.snapshot(svc).enabled;
            if (active) {
                RamblerKeyboardThemeSampler.KeyboardPalette pal =
                        RamblerKeyboardThemeSampler.sampleFromInputView(svc, decorGroup, null, false);
                for (ImageView iv : findTargetIconViews(micKey)) {
                    if (!Boolean.TRUE.equals(iv.getTag(TAG_ICON_TINT_APPLIED))) {
                        iv.setTag(TAG_ICON_TINT_APPLIED, Boolean.TRUE);
                        iv.setTag(TAG_ICON_ORIG_TINT_LIST, iv.getImageTintList());
                        iv.setTag(TAG_ICON_ORIG_TINT_MODE, iv.getImageTintMode());
                    }
                    iv.setColorFilter(new PorterDuffColorFilter(pal.accent, PorterDuff.Mode.SRC_IN));
                    iv.setImageTintList(ColorStateList.valueOf(pal.accent));
                    iv.setImageTintMode(PorterDuff.Mode.SRC_IN);
                    iv.invalidate();
                }
                CharSequence desc = micKey.getContentDescription();
                String cur = desc == null ? "" : desc.toString();
                if (!cur.contains(TRANSLATE_DESC_SUFFIX)) {
                    micKey.setTag(TAG_TINT_STATE, Boolean.TRUE);
                    micKey.setContentDescription(cur + TRANSLATE_DESC_SUFFIX);
                }
                tintedMicRef = new WeakReference<>(micKey);
            } else {
                clearMicTint(micKey);
            }
        } catch (Throwable ignored) {}
    }

    private static void clearMicTint(View micKey) {
        if (micKey == null) { tintedMicRef = new WeakReference<>(null); return; }
        try {
            List<ImageView> allIvs = new ArrayList<>();
            collectAllImageViews(micKey, allIvs);
            for (ImageView iv : allIvs) {
                if (Boolean.TRUE.equals(iv.getTag(TAG_ICON_TINT_APPLIED))) {
                    iv.clearColorFilter();
                    iv.setImageTintList((ColorStateList) iv.getTag(TAG_ICON_ORIG_TINT_LIST));
                    iv.setImageTintMode((PorterDuff.Mode) iv.getTag(TAG_ICON_ORIG_TINT_MODE));
                    iv.setTag(TAG_ICON_TINT_APPLIED, null);
                    iv.setTag(TAG_ICON_ORIG_TINT_LIST, null);
                    iv.setTag(TAG_ICON_ORIG_TINT_MODE, null);
                    iv.invalidate();
                } else if (iv.getColorFilter() != null) {
                    iv.clearColorFilter();
                }
            }
            if (Boolean.TRUE.equals(micKey.getTag(TAG_TINT_STATE))) {
                micKey.setTag(TAG_TINT_STATE, null);
                CharSequence desc = micKey.getContentDescription();
                if (!TextUtils.isEmpty(desc)) {
                    String s = desc.toString();
                    if (s.endsWith(TRANSLATE_DESC_SUFFIX)) {
                        micKey.setContentDescription(s.substring(0, s.length() - TRANSLATE_DESC_SUFFIX.length()));
                    }
                }
            }
        } catch (Throwable ignored) {}
        if (tintedMicRef.get() == micKey) tintedMicRef = new WeakReference<>(null);
    }

    private static List<ImageView> findTargetIconViews(View micKey) {
        List<ImageView> all = new ArrayList<>(), visibleWithDrawable = new ArrayList<>();
        collectAllImageViews(micKey, all);
        for (ImageView iv : all) {
            if (iv.getVisibility() == View.VISIBLE && iv.getDrawable() != null) visibleWithDrawable.add(iv);
        }
        if (!visibleWithDrawable.isEmpty()) return visibleWithDrawable;
        List<ImageView> fallback = new ArrayList<>();
        if (!all.isEmpty()) fallback.add(all.get(0));
        return fallback;
    }

    private static void collectAllImageViews(View v, List<ImageView> out) {
        if (v == null) return;
        if (v instanceof ImageView iv) out.add(iv);
        else if (v instanceof ViewGroup vg) {
            for (int i = 0; i < vg.getChildCount(); i++) collectAllImageViews(vg.getChildAt(i), out);
        }
    }

    private static View findMicKey(View root) {
        if (root == null || root.getContext() == null) return null;
        String pkg = root.getContext().getPackageName();
        int id;
        if (pkg != null && pkg.equals(cachedMicIdPkg) && cachedMicId != 0) {
            id = cachedMicId;
        } else {
            id = root.getResources().getIdentifier("key_pos_header_power_key", "id", pkg);
            if (id != 0 && pkg != null) { cachedMicIdPkg = pkg; cachedMicId = id; }
        }
        return id != 0 ? root.findViewById(id) : null;
    }

    private static boolean isPointInView(View parent, View child, float x, float y) {
        if (child.getVisibility() != View.VISIBLE || child.getWidth() <= 0 || child.getHeight() <= 0) return false;
        if (!(parent instanceof ViewGroup pg)) return false;
        if (!RamblerOfflineHeaderBarHost.computeOffsetInAncestor(child, pg, TMP_OFFSET)) return false;
        return x >= TMP_OFFSET[0] && x <= TMP_OFFSET[0] + child.getWidth()
                && y >= TMP_OFFSET[1] && y <= TMP_OFFSET[1] + child.getHeight();
    }

    private static float[] mapMicCenterToDecor(View mic, ViewGroup decor) {
        if (decor != null && decor.isAttachedToWindow() && mic.isAttachedToWindow()) {
            mic.getLocationInWindow(TMP_WIN_LOC);
            decor.getLocationInWindow(TMP_DECOR_LOC);
            float sx = mic.getScaleX() != 0f ? mic.getScaleX() : 1f;
            float sy = mic.getScaleY() != 0f ? mic.getScaleY() : 1f;
            return new float[] {(TMP_WIN_LOC[0] - TMP_DECOR_LOC[0]) + mic.getWidth() * 0.5f * sx,
                    (TMP_WIN_LOC[1] - TMP_DECOR_LOC[1]) + mic.getHeight() * 0.5f * sy};
        }
        if (decor != null && RamblerOfflineHeaderBarHost.computeOffsetInAncestor(mic, decor, TMP_OFFSET)) {
            return new float[] {TMP_OFFSET[0] + mic.getWidth() * 0.5f, TMP_OFFSET[1] + mic.getHeight() * 0.5f};
        }
        mic.getLocationInWindow(TMP_WIN_LOC); decor.getLocationInWindow(TMP_DECOR_LOC);
        return new float[] {(TMP_WIN_LOC[0] - TMP_DECOR_LOC[0]) + mic.getWidth() * 0.5f,
                (TMP_WIN_LOC[1] - TMP_DECOR_LOC[1]) + mic.getHeight() * 0.5f};
    }

    private static float[] mapToDecor(View kb, ViewGroup decor, float x, float y) {
        if (decor != null && decor.isAttachedToWindow() && kb.isAttachedToWindow()) {
            kb.getLocationInWindow(TMP_WIN_LOC);
            decor.getLocationInWindow(TMP_DECOR_LOC);
            float sx = kb.getScaleX() != 0f ? kb.getScaleX() : 1f;
            float sy = kb.getScaleY() != 0f ? kb.getScaleY() : 1f;
            return new float[] {(TMP_WIN_LOC[0] - TMP_DECOR_LOC[0]) + x * sx,
                    (TMP_WIN_LOC[1] - TMP_DECOR_LOC[1]) + y * sy};
        }
        if (decor != null && RamblerOfflineHeaderBarHost.computeOffsetInAncestor(kb, decor, TMP_OFFSET)) {
            return new float[] {TMP_OFFSET[0] + x, TMP_OFFSET[1] + y};
        }
        return new float[] {x, y};
    }

    private static float scaledSlop(Context ctx) {
        try { return ctx != null ? ViewConfiguration.get(ctx).getScaledTouchSlop() : 16f; }
        catch (Throwable ignored) { return 16f; }
    }

    private static InputMethodService resolveService() {
        InputMethodService s = serviceRef.get();
        if (s == null) s = RamblerVoiceOrbRuntime.getActiveInputMethodService();
        if (s == null) s = RamblerAtMentionStripRuntime.getActiveService();
        return s;
    }

    private static void showFeedback(Context ctx, String msg) {
        if (ctx == null || msg == null || msg.isEmpty()) return;
        if (RamblerVoiceOrbRuntime.isFloatingModeActive()) RamblerVoiceOrbRuntime.showCommandFeedbackPill(msg, null);
        else try { Toast.makeText(ctx, msg, Toast.LENGTH_SHORT).show(); } catch (Throwable ignored) {}
    }
}
