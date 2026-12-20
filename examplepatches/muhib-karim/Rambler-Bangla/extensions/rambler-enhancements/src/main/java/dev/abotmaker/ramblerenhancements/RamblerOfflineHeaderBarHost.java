/*
 * Native Gboard header-strip host for Offline Voice Mode (reusing RamblerWaveformRuntime & 56 styles).
 *
 * Copyright (C) 2026 muhib-karim & Rambler Bangla contributors
 * Licensed under the GNU General Public License v3.0. See LICENSE and ATTRIBUTION.md.
 */
package dev.abotmaker.ramblerenhancements;

import android.animation.ValueAnimator;
import android.app.Dialog;
import android.content.Context;
import android.content.res.Resources;
import android.graphics.*;
import android.graphics.drawable.*;
import android.inputmethodservice.InputMethodService;
import android.os.*;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.*;
import android.widget.*;
import java.lang.ref.WeakReference;
import java.util.*;

/** Mounts Offline Voice dictation UI inside Gboard's native header strip driving {@link RamblerLegacyWaveformDrawable}. */
public final class RamblerOfflineHeaderBarHost {
    public static final String OVERLAY_TAG = "rambler_offline_header_bar_overlay";
    static final String STATUS_PILL_TAG = "rambler_offline_status_pill";
    static final long COMMIT_SWEEP_DETACH_DELAY_MS = 280L;

    public interface Listener { void onCancelClicked(); void onMenuClicked(); void onTranslateChipClicked(); default void onStopClicked() {} }
    private static final class HiddenChildState { final View view; final int visibility; final float alpha; HiddenChildState(View v, int vis, float a) { view = v; visibility = vis; alpha = a; } }

    private final List<HiddenChildState> hiddenChildren = new ArrayList<>();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private WeakReference<InputMethodService> serviceRef = new WeakReference<>(null);
    private WeakReference<ViewGroup> headerHolderRef = new WeakReference<>(null), overlayParentRef = new WeakReference<>(null), decorRef = new WeakReference<>(null);
    private WeakReference<View> hostViewRef = new WeakReference<>(null), overlayRootRef = new WeakReference<>(null),
            leftSlotRef = new WeakReference<>(null), rightSlotRef = new WeakReference<>(null);
    private View.OnLayoutChangeListener holderLayoutListener, decorLayoutListener;
    private ViewTreeObserver.OnGlobalLayoutListener globalLayoutListener;
    private final int[] tmpOffset = new int[2];
    private Drawable previousHostBg, attachedHostBg;
    private RamblerLegacyWaveformDrawable waveformDrawable;
    private LinearLayout overlayRow;
    private TextView cancelBtn, statusView, translateChip, stopBtn, actionBtn;
    private View spacerView;
    private RamblerKeyboardThemeSampler.KeyboardPalette palette;
    private Runnable pendingCommitDetachRunnable, pendingActionRunnable;
    private Listener listener;
    private int attachGeneration;
    private boolean attached, fallbackMode, bannerMode, processingMode;
    private String partialText = "";

    public boolean isAttached() { View r = overlayRootRef.get(); return attached && r != null && r.getParent() != null; }
    public boolean attach(InputMethodService service, Listener l) { return attachInternal(service, l, true); }

    public boolean showBanner(InputMethodService service, String message, String actionLabel, Runnable actionRunnable, Listener l) {
        if (!isAttached() || serviceRef.get() != service) { if (!attachInternal(service, l, false)) return false; }
        else { this.listener = l; stopWaveformOnly(); }
        applyBannerContent(message, actionLabel, actionRunnable); return true;
    }

    public void setAudioLevel(float level01) {
        float clamped = Math.max(0f, Math.min(1f, level01));
        RamblerLegacyWaveformDrawable d = waveformDrawable; View hv = hostViewRef.get();
        if (d != null && hv != null) { RamblerWaveformRuntime.onSpeechLevel(Math.round(clamped * 100f), d, hv); d.notifySpeechLevel(); }
    }

    public void setProcessing(boolean processing) {
        processingMode = processing;
        if (!bannerMode && statusView != null) {
            if (processing) { statusView.setEllipsize(TextUtils.TruncateAt.END); statusView.setText("Formatting locally..."); } else setPartialText(partialText);
        }
        if (waveformDrawable != null) waveformDrawable.setProcessing(processing);
        View hv = hostViewRef.get(); if (hv != null) hv.invalidate();
    }

    public void setPartialText(String partial) {
        partialText = partial == null ? "" : partial.trim(); if (bannerMode || statusView == null) return;
        statusView.setEllipsize(partialText.isEmpty() ? TextUtils.TruncateAt.END : TextUtils.TruncateAt.START);
        statusView.setText(partialText.isEmpty() ? (processingMode ? "Formatting locally..." : "Listening offline...") : partialText);
    }

    public void refreshFromSettings() {
        View root = overlayRootRef.get(); Context ctx = root != null ? root.getContext() : serviceRef.get();
        if (ctx == null || overlayRow == null) return;
        InputMethodService svc = serviceRef.get(); View decor = resolveDecor(svc);
        palette = decor != null ? RamblerKeyboardThemeSampler.sampleFromInputView(svc, decor, null, false) : null;
        if (palette == null) palette = RamblerKeyboardThemeSampler.fallbackPalette(ctx, null);
        applyThemeAndControls(ctx); refreshTranslateBadge(ctx);
    }

    public void triggerCommitAndDetach() {
        RamblerWaveformRuntime.onDictationCommitted(); RamblerLegacyWaveformDrawable d = waveformDrawable; View hv = hostViewRef.get();
        if (!attached || bannerMode || d == null || hv == null || !hv.isAttachedToWindow() || RamblerWaveformRuntime.isReduceMotionForDrawable(d) || !ValueAnimator.areAnimatorsEnabled()) {
            if (d != null) d.markSessionStopped(); detach(); return;
        }
        cancelPendingCommitDetach(); int gen = ++attachGeneration;
        if (overlayRow != null) overlayRow.setAlpha(0.75f); if (stopBtn != null) stopBtn.setEnabled(false); if (cancelBtn != null) cancelBtn.setEnabled(false);
        hv.invalidate(); mainHandler.postDelayed(pendingCommitDetachRunnable = () -> { pendingCommitDetachRunnable = null; if (attachGeneration == gen) detach(); }, COMMIT_SWEEP_DETACH_DELAY_MS);
    }

    public void detach() {
        attachGeneration++; cancelPendingCommitDetach(); attached = bannerMode = processingMode = fallbackMode = false;
        partialText = ""; pendingActionRunnable = null; listener = null;
        ViewGroup holder = headerHolderRef.get(); View.OnLayoutChangeListener ll = holderLayoutListener; holderLayoutListener = null;
        if (holder != null && ll != null) try { holder.removeOnLayoutChangeListener(ll); } catch (Throwable ignored) {}
        ViewGroup decor = decorRef.get(); View.OnLayoutChangeListener dl = decorLayoutListener; decorLayoutListener = null;
        if (decor != null && dl != null) try { decor.removeOnLayoutChangeListener(dl); } catch (Throwable ignored) {}
        ViewTreeObserver.OnGlobalLayoutListener gl = globalLayoutListener; globalLayoutListener = null;
        if (decor != null && gl != null) try { ViewTreeObserver vto = decor.getViewTreeObserver(); if (vto != null && vto.isAlive()) vto.removeOnGlobalLayoutListener(gl); } catch (Throwable ignored) {}
        stopWaveformOnly();
        for (HiddenChildState s : hiddenChildren) if (s.view != null) try { s.view.setVisibility(s.visibility); s.view.setAlpha(s.alpha); } catch (Throwable ignored) {}
        hiddenChildren.clear();
        View root = overlayRootRef.get(); ViewGroup parent = overlayParentRef.get();
        if (root != null) { ViewGroup from = root.getParent() instanceof ViewGroup ap ? ap : parent; if (from != null) try { from.removeView(root); } catch (Throwable ignored) {} }
        serviceRef = new WeakReference<>(null); headerHolderRef = new WeakReference<>(null); overlayParentRef = new WeakReference<>(null); decorRef = new WeakReference<>(null);
        hostViewRef = new WeakReference<>(null); overlayRootRef = new WeakReference<>(null); leftSlotRef = new WeakReference<>(null); rightSlotRef = new WeakReference<>(null);
        overlayRow = null; cancelBtn = statusView = translateChip = stopBtn = actionBtn = null; spacerView = null;
        RamblerVoiceTranslateStripOverlay.syncIfStarted();
    }

    private void cancelPendingCommitDetach() { Runnable ex = pendingCommitDetachRunnable; pendingCommitDetachRunnable = null; if (ex != null) mainHandler.removeCallbacks(ex); }

    private boolean attachInternal(InputMethodService svc, Listener l, boolean withWave) {
        if (svc == null) return false;
        try {
            if (!(resolveDecor(svc) instanceof ViewGroup decorGroup)) return false; detach();
            serviceRef = new WeakReference<>(svc); listener = l;
            Context uiCtx = decorGroup.getContext() != null ? decorGroup.getContext() : svc;
            palette = RamblerKeyboardThemeSampler.sampleFromInputView(svc, decorGroup, null, false);
            if (palette == null) palette = RamblerKeyboardThemeSampler.fallbackPalette(uiCtx, null);
            ViewGroup holder = findHeaderHolder(uiCtx, decorGroup); View waveHost = null;
            if (holder != null) { View inner = findScaledKeyboardViewInner(holder); waveHost = inner != null ? inner : holder; }
            else { View act = RamblerWaveformRuntime.getActiveHostView(); if (act != null && act.isShown() && isDescendantOf(act, decorGroup)) { waveHost = act; holder = findSuitableHeaderAncestor(act, decorGroup); } }
            buildOverlayViews(uiCtx);
            if (holder != null && decorGroup instanceof FrameLayout) {
                fallbackMode = false; headerHolderRef = new WeakReference<>(holder); decorRef = new WeakReference<>(decorGroup);
                mountAnchoredOnDecor(uiCtx, decorGroup, holder, waveHost, withWave);
            } else { fallbackMode = true; if (holder != null) headerHolderRef = new WeakReference<>(holder); mountFallbackOnDecor(uiCtx, decorGroup, waveHost, withWave); }
            attached = true; bannerMode = processingMode = false; partialText = ""; setPartialText(null); applyThemeAndControls(uiCtx); refreshTranslateBadge(uiCtx);
            RamblerVoiceTranslateStripOverlay.syncIfStarted();
            return true;
        } catch (Throwable ignored) { detach(); return false; }
    }

    private View[] hideEdgeMiddleSlots(Context ctx, ViewGroup decor, ViewGroup holder, View waveHost, boolean reqHolder) {
        Resources res = decor != null ? decor.getResources() : (holder != null ? holder.getResources() : ctx.getResources()); String pkg = ctx.getPackageName();
        int lId = res.getIdentifier("key_pos_header_access_points_menu", "id", pkg), rId = res.getIdentifier("key_pos_header_power_key", "id", pkg);
        View leftSlot = holder != null && lId != 0 ? holder.findViewById(lId) : null, rightSlot = holder != null && rId != 0 ? holder.findViewById(rId) : null;
        if (waveHost instanceof ViewGroup hg && (!reqHolder || hg != holder || ((leftSlot != null || rightSlot != null) && isDirectSlotParent(hg, lId, rId)))) {
            if (reqHolder || isDirectSlotParent(hg, lId, rId)) for (int i = 0; i < hg.getChildCount(); i++) {
                View c = hg.getChildAt(i);
                if (c != null && !OVERLAY_TAG.equals(c.getTag()) && !isEdgeSlotView(c, lId, rId)) {
                    hiddenChildren.add(new HiddenChildState(c, c.getVisibility(), c.getAlpha())); c.setAlpha(0f); c.setVisibility(View.INVISIBLE);
                }
            }
        }
        return new View[] {leftSlot, rightSlot};
    }

    private void mountAnchoredOnDecor(Context ctx, ViewGroup decor, ViewGroup holder, View waveHost, boolean withWave) {
        View[] slots = hideEdgeMiddleSlots(ctx, decor, holder, waveHost, true);
        leftSlotRef = new WeakReference<>(slots[0]); rightSlotRef = new WeakReference<>(slots[1]);
        View tgt = waveHost != null ? waveHost : holder; if (withWave && tgt != null) attachWaveformDrawable(tgt);
        removeExistingOverlayFrom(decor); removeExistingOverlayFrom(holder);
        FrameLayout wrapper = new FrameLayout(ctx);
        wrapper.setTag(OVERLAY_TAG); wrapper.setClickable(false); wrapper.setFocusable(false); wrapper.setClipChildren(false); wrapper.setClipToPadding(false);
        overlayRow.setTag(null);
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, resolveHeaderHeightPx(ctx, holder), Gravity.TOP | Gravity.START);
        applyAnchoredRowBounds(ctx, decor, holder, slots[0], slots[1], lp);
        wrapper.addView(overlayRow, lp);
        decor.addView(wrapper, new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        overlayParentRef = new WeakReference<>(decor); overlayRootRef = new WeakReference<>(wrapper);
        holderLayoutListener = (v, l, t, r, b, ol, ot, or, ob) -> syncHeaderOverlayBounds();
        decorLayoutListener = (v, l, t, r, b, ol, ot, or, ob) -> syncHeaderOverlayBounds();
        globalLayoutListener = this::syncHeaderOverlayBounds;
        holder.addOnLayoutChangeListener(holderLayoutListener);
        decor.addOnLayoutChangeListener(decorLayoutListener);
        ViewTreeObserver vto = decor.getViewTreeObserver();
        if (vto != null && vto.isAlive()) vto.addOnGlobalLayoutListener(globalLayoutListener);
        holder.post(this::syncHeaderOverlayBounds);
    }

    private void mountFallbackOnDecor(Context ctx, ViewGroup decor, View waveHost, boolean withWave) {
        hideEdgeMiddleSlots(ctx, decor, null, waveHost, false); removeExistingOverlayFrom(decor);
        RectF safe = RamblerVoiceOrbRuntime.computeSafeBounds(ctx, decor);
        int dw = decor.getWidth() > 0 ? decor.getWidth() : (decor.getMeasuredWidth() > 0 ? decor.getMeasuredWidth() : ctx.getResources().getDisplayMetrics().widthPixels);
        int dh = decor.getHeight() > 0 ? decor.getHeight() : (decor.getMeasuredHeight() > 0 ? decor.getMeasuredHeight() : ctx.getResources().getDisplayMetrics().heightPixels);
        int side = dp(ctx, 8); FrameLayout wrapper = new FrameLayout(ctx);
        wrapper.setTag(OVERLAY_TAG); wrapper.setClickable(false); wrapper.setFocusable(false); wrapper.setClipChildren(false); wrapper.setClipToPadding(false);
        overlayRow.setTag(null); overlayRow.setPadding(dp(ctx, 6), dp(ctx, 4), dp(ctx, 6), dp(ctx, 4));
        if (palette != null) overlayRow.setBackground(RamblerUiFactory.roundedBg(ctx, palette.surface, 16, 1, palette.border));
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.BOTTOM);
        lp.setMargins(Math.max(side, Math.round(safe.left) + side), Math.max(side, Math.round(safe.top)),
                Math.max(side, Math.round(Math.max(0f, dw - safe.right)) + side), Math.max(dp(ctx, 24), Math.round(Math.max(0f, dh - safe.bottom)) + side));
        wrapper.addView(overlayRow, lp); decor.addView(wrapper, new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        overlayParentRef = new WeakReference<>(decor); overlayRootRef = new WeakReference<>(wrapper);
        if (withWave) attachWaveformDrawable(overlayRow);
    }

    private boolean applyAnchoredRowBounds(Context ctx, ViewGroup decor, ViewGroup holder, View leftSlot, View rightSlot, FrameLayout.LayoutParams lp) {
        computeOffsetInAncestor(holder, decor, tmpOffset);
        int[] ins = computeHeaderHorizontalInsets(ctx, holder, leftSlot, rightSlot);
        int holderW = holder.getWidth() > 0 ? holder.getWidth() : holder.getMeasuredWidth();
        int targetLeft = Math.max(0, tmpOffset[0] + ins[0]), targetTop = Math.max(0, tmpOffset[1]);
        int targetW = holderW > 0 ? Math.max(dp(ctx, 96), holderW - ins[0] - ins[1]) : ViewGroup.LayoutParams.MATCH_PARENT;
        int targetRight = holderW > 0 ? 0 : ins[1], targetH = resolveHeaderHeightPx(ctx, holder);
        if (lp.leftMargin == targetLeft && lp.topMargin == targetTop && lp.rightMargin == targetRight && lp.width == targetW && lp.height == targetH) return false;
        lp.leftMargin = targetLeft; lp.topMargin = targetTop; lp.rightMargin = targetRight; lp.width = targetW; lp.height = targetH;
        return true;
    }

    private void syncHeaderOverlayBounds() {
        ViewGroup holder = headerHolderRef.get(), decor = decorRef.get();
        if (!attached || fallbackMode || overlayRow == null || holder == null || decor == null) return;
        View wrapper = overlayRootRef.get();
        if (isCleanWaveformOnlyMode(holder.getContext())) {
            if (wrapper != null && wrapper.getVisibility() != View.GONE) wrapper.setVisibility(View.GONE);
            if (overlayRow.getVisibility() != View.GONE) overlayRow.setVisibility(View.GONE);
            return;
        }
        int desiredVis = (holder.getVisibility() == View.VISIBLE && (!holder.isAttachedToWindow() || holder.isShown())) ? View.VISIBLE : View.INVISIBLE;
        if (wrapper != null && wrapper.getVisibility() != desiredVis) wrapper.setVisibility(desiredVis);
        if (overlayRow.getLayoutParams() instanceof FrameLayout.LayoutParams lp
                && applyAnchoredRowBounds(holder.getContext(), decor, holder, leftSlotRef.get(), rightSlotRef.get(), lp)) {
            overlayRow.setLayoutParams(lp);
        }
    }

    private boolean isCleanWaveformOnlyMode(Context ctx) {
        return !bannerMode && !fallbackMode && ctx != null && HexOfflineSettings.snapshot(ctx).voiceOnlyBar;
    }

    private void attachWaveformDrawable(View host) {
        stopWaveformOnly(); RamblerLegacyWaveformDrawable d = new RamblerLegacyWaveformDrawable();
        Drawable prev = host.getBackground(), app = prev != null ? new LayerDrawable(new Drawable[] {prev, d}) : d;
        if (app instanceof LayerDrawable ld) ld.setPaddingMode(LayerDrawable.PADDING_MODE_STACK);
        hostViewRef = new WeakReference<>(host); previousHostBg = prev; attachedHostBg = app; waveformDrawable = d;
        host.setBackground(app); RamblerWaveformRuntime.onAttach(host, d); d.start();
    }

    private void stopWaveformOnly() {
        RamblerLegacyWaveformDrawable d = waveformDrawable; View hv = hostViewRef.get(); Drawable exp = attachedHostBg, rest = previousHostBg;
        waveformDrawable = null; attachedHostBg = null; previousHostBg = null; if (d != null) d.markSessionStopped();
        if (hv != null && exp != null && hv.getBackground() == exp) try { hv.setBackground(rest); } catch (Throwable ignored) {}
        if (fallbackMode && overlayRow != null && palette != null) overlayRow.setBackground(RamblerUiFactory.roundedBg(overlayRow.getContext(), palette.surface, 16, 1, palette.border));
    }

    private static boolean isDirectSlotParent(ViewGroup g, int l, int r) {
        if (l == 0 && r == 0) return false;
        for (int i = 0; i < g.getChildCount(); i++) { View c = g.getChildAt(i); if (c != null && ((l != 0 && c.getId() == l) || (r != 0 && c.getId() == r))) return true; }
        return false;
    }
    private static boolean isEdgeSlotView(View c, int l, int r) { return (l != 0 && (c.getId() == l || c.findViewById(l) != null)) || (r != 0 && (c.getId() == r || c.findViewById(r) != null)); }

    private void buildOverlayViews(Context ctx) {
        overlayRow = new LinearLayout(ctx); overlayRow.setTag(OVERLAY_TAG); overlayRow.setOrientation(LinearLayout.HORIZONTAL);
        overlayRow.setGravity(Gravity.CENTER_VERTICAL); overlayRow.setClickable(false); overlayRow.setFocusable(false); overlayRow.setClipChildren(false); overlayRow.setClipToPadding(false);
        int minTouch = dp(ctx, 48);
        overlayRow.addView(cancelBtn = makeIconBtn(ctx, "\u2715", "Cancel offline dictation", minTouch, v -> { Listener l = listener; if (l != null) l.onCancelClicked(); else detach(); }), wrapCenterLp(0, 0));
        statusView = makePillText(ctx, 12.5f, false, 6, 4, 36, "Open Hex voice menu", v -> { if (!bannerMode && listener != null) listener.onMenuClicked(); });
        statusView.setTag(STATUS_PILL_TAG); statusView.setEllipsize(TextUtils.TruncateAt.END); statusView.setGravity(Gravity.CENTER_VERTICAL | Gravity.START);
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        slp.gravity = Gravity.CENTER_VERTICAL; slp.setMarginStart(dp(ctx, 2)); slp.setMarginEnd(dp(ctx, 4)); overlayRow.addView(statusView, slp);
        spacerView = new View(ctx); spacerView.setClickable(false); spacerView.setFocusable(false); spacerView.setVisibility(View.GONE);
        overlayRow.addView(spacerView, new LinearLayout.LayoutParams(0, 1, 1f));
        translateChip = makePillText(ctx, 11f, true, 8, 4, 30, "Configure offline translation", v -> { if (listener != null) listener.onTranslateChipClicked(); });
        translateChip.setEllipsize(TextUtils.TruncateAt.END); translateChip.setMaxWidth(dp(ctx, 96));
        translateChip.setOnLongClickListener(v -> { if (listener != null) { listener.onMenuClicked(); return true; } return false; });
        overlayRow.addView(translateChip, wrapCenterLp(0, dp(ctx, 4)));
        overlayRow.addView(stopBtn = makeIconBtn(ctx, "\u2713", "Finish offline dictation", minTouch, v -> { Listener l = listener; if (l != null) l.onStopClicked(); }), wrapCenterLp(0, 0));
        actionBtn = makePillText(ctx, 11.5f, true, 10, 5, 32, null, v -> { if (pendingActionRunnable != null) pendingActionRunnable.run(); });
        actionBtn.setVisibility(View.GONE); overlayRow.addView(actionBtn, wrapCenterLp(0, dp(ctx, 4)));
    }

    private static TextView makePillText(Context ctx, float sp, boolean bold, int ph, int pv, int minH, String desc, View.OnClickListener click) {
        TextView tv = new TextView(ctx); tv.setSingleLine(true); tv.setMaxLines(1); tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp);
        if (bold) tv.setTypeface(Typeface.DEFAULT_BOLD); tv.setGravity(Gravity.CENTER);
        tv.setPadding(dp(ctx, ph), dp(ctx, pv), dp(ctx, ph), dp(ctx, pv)); tv.setMinHeight(dp(ctx, minH));
        tv.setClickable(true); tv.setFocusable(true); if (desc != null) tv.setContentDescription(desc); tv.setOnClickListener(click); return tv;
    }

    private TextView makeIconBtn(Context ctx, String sym, String desc, int minTouch, View.OnClickListener click) {
        TextView b = makePillText(ctx, 15f, true, 0, 0, 0, desc, click); b.setText(sym); b.setPadding(0, 0, 0, 0);
        b.setMinWidth(minTouch); b.setMinimumWidth(minTouch); b.setMinHeight(minTouch); b.setMinimumHeight(minTouch); return b;
    }

    private static LinearLayout.LayoutParams wrapCenterLp(int sPx, int ePx) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.gravity = Gravity.CENTER_VERTICAL; lp.setMarginStart(sPx); lp.setMarginEnd(ePx); return lp;
    }

    private void applyBannerContent(String msg, String actionLabel, Runnable action) {
        bannerMode = true; pendingActionRunnable = action; if (overlayRow == null) return;
        View wrapper = overlayRootRef.get();
        if (wrapper != null) wrapper.setVisibility(View.VISIBLE);
        overlayRow.setVisibility(View.VISIBLE);
        if (statusView != null) {
            statusView.setVisibility(View.VISIBLE); statusView.setEllipsize(TextUtils.TruncateAt.END);
            statusView.setText(msg != null && !msg.trim().isEmpty() ? msg.trim() : "Offline dictation unavailable"); statusView.setClickable(false);
        }
        if (spacerView != null) spacerView.setVisibility(View.GONE); if (translateChip != null) translateChip.setVisibility(View.GONE);
        if (stopBtn != null) stopBtn.setVisibility(View.GONE);
        if (actionBtn != null) {
            boolean show = actionLabel != null && !actionLabel.trim().isEmpty() && action != null;
            if (show) actionBtn.setText(actionLabel.trim()); actionBtn.setVisibility(show ? View.VISIBLE : View.GONE);
        }
        applyThemeAndControls(overlayRow.getContext());
    }

    private void applyThemeAndControls(Context ctx) {
        if (overlayRow == null || palette == null) return;
        View wrapper = overlayRootRef.get();
        if (isCleanWaveformOnlyMode(ctx)) {
            if (wrapper != null) wrapper.setVisibility(View.GONE);
            overlayRow.setVisibility(View.GONE);
            overlayRow.setBackground(null); overlayRow.setClipToOutline(false);
            if (translateChip != null) { translateChip.setVisibility(View.GONE); translateChip.setClipToOutline(false); }
            return;
        }
        if (wrapper != null) {
            ViewGroup holder = headerHolderRef.get();
            int vis = fallbackMode || holder == null || (holder.getVisibility() == View.VISIBLE && (!holder.isAttachedToWindow() || holder.isShown()))
                    ? View.VISIBLE : View.INVISIBLE;
            wrapper.setVisibility(vis);
        }
        overlayRow.setVisibility(View.VISIBLE);
        if (fallbackMode || bannerMode) {
            int rad = fallbackMode ? 16 : 14;
            if (!fallbackMode || waveformDrawable == null) overlayRow.setBackground(RamblerUiFactory.roundedBg(ctx, palette.surface, rad, 1, palette.border));
            applyRoundedClip(overlayRow, dp(ctx, rad));
        } else { overlayRow.setBackground(null); overlayRow.setClipToOutline(false); }
        boolean hideStatus = !bannerMode && HexOfflineSettings.snapshot(ctx).voiceOnlyBar; int inset = dp(ctx, 8);
        if (cancelBtn != null) styleCircleBtn(cancelBtn, ctx, palette.foreground, RamblerWaveformPrimitives.withAlpha(palette.surfaceElevated, 0xD8), 1, palette.border, inset);
        if (stopBtn != null) { stopBtn.setVisibility(bannerMode ? View.GONE : View.VISIBLE); styleCircleBtn(stopBtn, ctx, palette.onAccent, palette.accent, 0, palette.accent, inset); }
        if (statusView != null) {
            statusView.setVisibility(hideStatus ? View.GONE : View.VISIBLE);
            if (hideStatus || bannerMode) { statusView.setBackground(null); statusView.setClipToOutline(false); }
            else { statusView.setBackground(RamblerUiFactory.roundedBg(ctx, RamblerWaveformPrimitives.withAlpha(palette.surface, 0xB8), 999)); applyRoundedClip(statusView, dp(ctx, 999)); }
            if (!hideStatus) statusView.setTextColor(palette.foreground);
        }
        if (spacerView != null) spacerView.setVisibility(hideStatus ? View.VISIBLE : View.GONE);
        if (actionBtn != null) { actionBtn.setTextColor(palette.onAccent); actionBtn.setBackground(RamblerUiFactory.roundedBg(ctx, palette.accent, 999, 0, palette.accent)); applyRoundedClip(actionBtn, dp(ctx, 999)); }
        refreshTranslateBadge(ctx);
    }

    private static void styleCircleBtn(TextView btn, Context ctx, int fg, int bg, int bw, int bc, int inset) {
        btn.setTextColor(fg); btn.setBackground(new InsetDrawable(RamblerUiFactory.roundedBg(ctx, bg, 999, bw, bc), inset, inset, inset, inset));
    }

    private void refreshTranslateBadge(Context ctx) {
        if (translateChip == null) return;
        translateChip.setVisibility(View.GONE);
        translateChip.setClipToOutline(false);
    }

    private static void applyRoundedClip(View v, int radiusPx) {
        if (v == null) return;
        v.setOutlineProvider(new ViewOutlineProvider() { @Override public void getOutline(View view, Outline o) { o.setRoundRect(0, 0, view.getWidth(), view.getHeight(), Math.max(0, radiusPx)); } });
        v.setClipToOutline(true);
    }

    private static View resolveDecor(InputMethodService svc) { Dialog d = svc == null ? null : svc.getWindow(); Window w = d == null ? null : d.getWindow(); return w == null ? null : w.getDecorView(); }

    static ViewGroup findHeaderHolder(Context ctx, ViewGroup root) {
        if (ctx == null || root == null) return null; Resources res = root.getResources(); String pkg = ctx.getPackageName();
        for (String name : new String[] {"keyboard_header_view_holder", "keyboard_header"}) {
            int id = res.getIdentifier(name, "id", pkg); if (id != 0 && root.findViewById(id) instanceof ViewGroup vg && vg.getVisibility() == View.VISIBLE) return vg;
        }
        return null;
    }

    private static View findScaledKeyboardViewInner(View root) {
        if (root == null) return null; if (root.getVisibility() == View.VISIBLE && root.getClass().getSimpleName().endsWith("ScaledKeyboardViewInner")) return root;
        if (root instanceof ViewGroup vg) for (int i = 0; i < vg.getChildCount(); i++) { View hit = findScaledKeyboardViewInner(vg.getChildAt(i)); if (hit != null) return hit; }
        return null;
    }

    private static ViewGroup findSuitableHeaderAncestor(View host, ViewGroup stopAt) {
        for (ViewParent p = host.getParent(); p instanceof ViewGroup vg; p = p.getParent()) {
            if (isOverlayContainerSupported(vg) && vg.getVisibility() == View.VISIBLE) return vg; if (vg == stopAt) break;
        }
        return null;
    }

    private static boolean isOverlayContainerSupported(ViewGroup g) { return g instanceof FrameLayout || g instanceof RelativeLayout; }
    private static boolean isDescendantOf(View v, ViewGroup anc) { for (ViewParent p = v.getParent(); p != null; p = p.getParent()) if (p == anc) return true; return false; }
    private static void removeExistingOverlayFrom(ViewGroup c) { View ex = c.findViewWithTag(OVERLAY_TAG); if (ex != null && ex.getParent() instanceof ViewGroup p) try { p.removeView(ex); } catch (Throwable ignored) {} }
    private static int resolveHeaderHeightPx(Context ctx, ViewGroup h) { int px = h.getHeight() > 0 ? h.getHeight() : h.getMeasuredHeight(); return px > dp(ctx, 24) ? px : dp(ctx, 48); }

    static boolean computeOffsetInAncestor(View view, ViewGroup ancestor, int[] outXY) {
        if (view == null || ancestor == null || outXY == null || outXY.length < 2) return false;
        outXY[0] = 0; outXY[1] = 0;
        if (view == ancestor) return true;
        if (view.isAttachedToWindow() && ancestor.isAttachedToWindow()) {
            int[] vLoc = new int[2], aLoc = new int[2];
            view.getLocationInWindow(vLoc); ancestor.getLocationInWindow(aLoc);
            int dx = vLoc[0] - aLoc[0], dy = vLoc[1] - aLoc[1];
            if (dx != 0 || dy != 0) { outXY[0] = dx; outXY[1] = dy; return true; }
        }
        int x = 0, y = 0; View cur = view;
        while (cur != null && cur != ancestor) {
            x += cur.getLeft() + Math.round(cur.getTranslationX());
            y += cur.getTop() + Math.round(cur.getTranslationY());
            ViewParent p = cur.getParent();
            if (p instanceof View pv) { x -= pv.getScrollX(); y -= pv.getScrollY(); cur = pv; } else cur = null;
        }
        if (cur != ancestor) return false;
        outXY[0] = x; outXY[1] = y;
        return true;
    }

    static int[] computeHeaderHorizontalInsets(Context ctx, ViewGroup headerHolder, View leftSlot, View rightSlot) {
        int holderW = headerHolder.getWidth() > 0 ? headerHolder.getWidth() : headerHolder.getMeasuredWidth();
        int maxEdge = holderW > 0 ? Math.max(dp(ctx, 40), holderW / 3) : dp(ctx, 64), defaultEdge = dp(ctx, 48), pad = dp(ctx, 4);
        boolean isRtl = headerHolder.getLayoutDirection() == View.LAYOUT_DIRECTION_RTL || (!headerHolder.isLayoutDirectionResolved() && ctx != null
                && ctx.getResources().getConfiguration().getLayoutDirection() == View.LAYOUT_DIRECTION_RTL);
        int leftInset = pad, rightInset = pad; View[] slots = {leftSlot, rightSlot};
        for (int i = 0; i < slots.length; i++) {
            View slot = slots[i]; if (slot == null || slot.getVisibility() != View.VISIBLE) continue;
            if (holderW > 0 && slot.getWidth() > 0) {
                int slotLeft = computeLeftInAncestor(slot, headerHolder), slotRight = slotLeft + slot.getWidth();
                if ((slotLeft + slotRight) / 2 <= holderW / 2) leftInset = Math.max(leftInset, Math.min(slotRight + pad, maxEdge));
                else rightInset = Math.max(rightInset, Math.min((holderW - slotLeft) + pad, maxEdge));
            } else { if (isRtl ? (i != 0) : (i == 0)) leftInset = Math.max(leftInset, defaultEdge); else rightInset = Math.max(rightInset, defaultEdge); }
        }
        return new int[] {leftInset, rightInset};
    }

    TextView getStopButtonForTesting() { return stopBtn; }
    TextView getCancelButtonForTesting() { return cancelBtn; }
    TextView getStatusViewForTesting() { return statusView; }
    View getSpacerViewForTesting() { return spacerView; }
    LinearLayout getOverlayRowForTesting() { return overlayRow; }

    private static int computeLeftInAncestor(View view, ViewGroup ancestor) {
        int left = 0; for (View cur = view; cur != null && cur != ancestor; ) { left += cur.getLeft(); ViewParent p = cur.getParent(); cur = p instanceof View ? (View) p : null; } return left;
    }
    private static int dp(Context ctx, int dp) { return Math.round(dp * ctx.getResources().getDisplayMetrics().density); }
}
