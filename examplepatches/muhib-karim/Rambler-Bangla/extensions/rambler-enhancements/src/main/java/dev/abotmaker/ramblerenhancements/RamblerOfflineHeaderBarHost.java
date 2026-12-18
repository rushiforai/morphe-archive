/*
 * Native Gboard header-strip host for Offline Voice Mode (reusing RamblerWaveformRuntime & 56 styles).
 *
 * Copyright (C) 2026 muhib-karim & Rambler Bangla contributors
 * Licensed under the GNU General Public License v3.0. See LICENSE and ATTRIBUTION.md.
 */
package dev.abotmaker.ramblerenhancements;

import android.app.Dialog;
import android.content.Context;
import android.content.res.Resources;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.LayerDrawable;
import android.inputmethodservice.InputMethodService;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.List;

/**
 * Mounts Offline Voice dictation UI directly inside Gboard's native header strip
 * ({@code keyboard_header_view_holder} / {@code ScaledKeyboardViewInner}) when Floating Voice
 * Toolbar / Circular Orb mode is OFF, driving {@link RamblerLegacyWaveformDrawable} through
 * {@link RamblerWaveformRuntime} for full 56-style parity with zero bottom-bar nav overlap.
 */
public final class RamblerOfflineHeaderBarHost {
    public static final String OVERLAY_TAG = "rambler_offline_header_bar_overlay";

    public interface Listener {
        void onCancelClicked();
        void onMenuClicked();
        void onTranslateChipClicked();
    }

    private static final class HiddenChildState {
        final View view;
        final int visibility;
        final float alpha;

        HiddenChildState(View view, int visibility, float alpha) {
            this.view = view;
            this.visibility = visibility;
            this.alpha = alpha;
        }
    }

    private final List<HiddenChildState> hiddenChildren = new ArrayList<>();

    private WeakReference<InputMethodService> serviceRef = new WeakReference<>(null);
    private WeakReference<ViewGroup> headerHolderRef = new WeakReference<>(null);
    private WeakReference<View> hostViewRef = new WeakReference<>(null);
    private WeakReference<ViewGroup> overlayParentRef = new WeakReference<>(null);
    private WeakReference<View> overlayRootRef = new WeakReference<>(null);
    private WeakReference<View> leftSlotRef = new WeakReference<>(null);
    private WeakReference<View> rightSlotRef = new WeakReference<>(null);

    private View.OnLayoutChangeListener holderLayoutListener;
    private Drawable previousHostBg;
    private Drawable attachedHostBg;
    private RamblerLegacyWaveformDrawable waveformDrawable;

    private LinearLayout overlayRow;
    private TextView cancelBtn;
    private TextView statusView;
    private TextView translateChip;
    private TextView actionBtn;
    private RamblerKeyboardThemeSampler.KeyboardPalette palette;

    private Listener listener;
    private boolean attached;
    private boolean fallbackMode;
    private boolean bannerMode;
    private boolean processingMode;
    private String partialText = "";
    private Runnable pendingActionRunnable;

    public boolean isAttached() {
        View root = overlayRootRef.get();
        return attached && root != null && root.getParent() != null;
    }

    public boolean attach(InputMethodService service, Listener listener) {
        return attachInternal(service, listener, true);
    }

    public boolean showBanner(
            InputMethodService service,
            String message,
            String actionLabel,
            Runnable actionRunnable,
            Listener listener) {
        if (!isAttached() || serviceRef.get() != service) {
            if (!attachInternal(service, listener, false)) {
                return false;
            }
        } else {
            this.listener = listener;
            stopWaveformOnly();
        }
        applyBannerContent(message, actionLabel, actionRunnable);
        return true;
    }

    public void setAudioLevel(float level01) {
        float clamped = Math.max(0f, Math.min(1f, level01));
        RamblerLegacyWaveformDrawable drawable = this.waveformDrawable;
        View hostView = hostViewRef.get();
        if (drawable != null && hostView != null) {
            int level = Math.round(clamped * 100f);
            RamblerWaveformRuntime.onSpeechLevel(level, drawable, hostView);
            drawable.notifySpeechLevel();
        }
    }

    public void setProcessing(boolean processing) {
        this.processingMode = processing;
        if (!bannerMode && statusView != null) {
            if (processing) {
                statusView.setEllipsize(TextUtils.TruncateAt.END);
                statusView.setText("Formatting locally...");
            } else {
                setPartialText(partialText);
            }
        }
        RamblerLegacyWaveformDrawable drawable = this.waveformDrawable;
        View hostView = hostViewRef.get();
        if (drawable != null) {
            drawable.setProcessing(processing);
        }
        if (hostView != null) {
            hostView.invalidate();
        }
    }

    public void setPartialText(String partial) {
        this.partialText = partial == null ? "" : partial.trim();
        if (bannerMode || statusView == null) return;
        if (this.partialText.isEmpty()) {
            statusView.setEllipsize(TextUtils.TruncateAt.END);
            statusView.setText(processingMode ? "Formatting locally..." : "Listening offline...");
        } else {
            statusView.setEllipsize(TextUtils.TruncateAt.START);
            statusView.setText(this.partialText);
        }
    }

    public void refreshFromSettings() {
        View root = overlayRootRef.get();
        Context ctx = root != null ? root.getContext() : serviceRef.get();
        if (ctx == null || overlayRow == null) return;

        InputMethodService service = serviceRef.get();
        if (service != null) {
            Dialog d = service.getWindow();
            Window w = d == null ? null : d.getWindow();
            View decor = w == null ? null : w.getDecorView();
            if (decor != null) {
                palette = RamblerKeyboardThemeSampler.sampleFromInputView(service, decor, null, false);
            }
        }
        if (palette == null) {
            palette = RamblerKeyboardThemeSampler.fallbackPalette(ctx, null);
        }

        applyThemeAndControls(ctx);
        refreshTranslateBadge(ctx);
    }

    public void triggerCommitAndDetach() {
        RamblerWaveformRuntime.onDictationCommitted();
        RamblerLegacyWaveformDrawable drawable = this.waveformDrawable;
        if (drawable != null) {
            drawable.markSessionStopped();
        }
        detach();
    }

    public void detach() {
        attached = false;
        bannerMode = false;
        processingMode = false;
        partialText = "";
        pendingActionRunnable = null;
        listener = null;

        ViewGroup holder = headerHolderRef.get();
        View.OnLayoutChangeListener layoutListener = this.holderLayoutListener;
        this.holderLayoutListener = null;
        if (holder != null && layoutListener != null) {
            try { holder.removeOnLayoutChangeListener(layoutListener); } catch (Throwable ignored) {}
        }

        stopWaveformOnly();

        for (int i = 0; i < hiddenChildren.size(); i++) {
            HiddenChildState state = hiddenChildren.get(i);
            if (state.view != null) {
                try {
                    state.view.setVisibility(state.visibility);
                    state.view.setAlpha(state.alpha);
                } catch (Throwable ignored) {}
            }
        }
        hiddenChildren.clear();

        View root = overlayRootRef.get();
        ViewGroup parent = overlayParentRef.get();
        if (root != null) {
            if (root.getParent() instanceof ViewGroup actualParent) {
                try { actualParent.removeView(root); } catch (Throwable ignored) {}
            } else if (parent != null) {
                try { parent.removeView(root); } catch (Throwable ignored) {}
            }
        }

        serviceRef = new WeakReference<>(null);
        headerHolderRef = new WeakReference<>(null);
        hostViewRef = new WeakReference<>(null);
        overlayParentRef = new WeakReference<>(null);
        overlayRootRef = new WeakReference<>(null);
        leftSlotRef = new WeakReference<>(null);
        rightSlotRef = new WeakReference<>(null);
        overlayRow = null;
        cancelBtn = null;
        statusView = null;
        translateChip = null;
        actionBtn = null;
        fallbackMode = false;
    }

    private boolean attachInternal(InputMethodService service, Listener listener, boolean withWaveform) {
        if (service == null) return false;
        try {
            Dialog d = service.getWindow();
            Window w = d == null ? null : d.getWindow();
            View decor = w == null ? null : w.getDecorView();
            if (!(decor instanceof ViewGroup decorGroup)) return false;

            detach();
            this.serviceRef = new WeakReference<>(service);
            this.listener = listener;

            Context uiCtx = decorGroup.getContext() != null ? decorGroup.getContext() : service;
            this.palette = RamblerKeyboardThemeSampler.sampleFromInputView(service, decorGroup, null, false);
            if (this.palette == null) {
                this.palette = RamblerKeyboardThemeSampler.fallbackPalette(uiCtx, null);
            }

            ViewGroup headerHolder = findHeaderHolder(uiCtx, decorGroup);
            View waveformHost = null;
            if (headerHolder != null) {
                View inner = findScaledKeyboardViewInner(headerHolder);
                waveformHost = inner != null ? inner : headerHolder;
            } else {
                View activeHost = RamblerWaveformRuntime.getActiveHostView();
                if (activeHost != null && activeHost.isShown() && isDescendantOf(activeHost, decorGroup)) {
                    waveformHost = activeHost;
                    headerHolder = findSuitableHeaderAncestor(activeHost, decorGroup);
                }
            }

            buildOverlayViews(uiCtx);

            if (headerHolder != null && isOverlayContainerSupported(headerHolder)) {
                this.fallbackMode = false;
                this.headerHolderRef = new WeakReference<>(headerHolder);
                mountInsideHeaderHolder(uiCtx, headerHolder, waveformHost, withWaveform);
            } else {
                this.fallbackMode = true;
                if (headerHolder != null) {
                    this.headerHolderRef = new WeakReference<>(headerHolder);
                }
                mountFallbackOnDecor(uiCtx, decorGroup, waveformHost, withWaveform);
            }

            this.attached = true;
            this.bannerMode = false;
            this.processingMode = false;
            this.partialText = "";
            setPartialText(null);
            applyThemeAndControls(uiCtx);
            refreshTranslateBadge(uiCtx);
            return true;
        } catch (Throwable ignored) {
            detach();
            return false;
        }
    }

    private void mountInsideHeaderHolder(
            Context ctx, ViewGroup headerHolder, View waveformHost, boolean withWaveform) {
        Resources res = ctx.getResources();
        String pkg = ctx.getPackageName();
        int leftSlotId = res.getIdentifier("key_pos_header_access_points_menu", "id", pkg);
        int rightSlotId = res.getIdentifier("key_pos_header_power_key", "id", pkg);

        View leftSlot = leftSlotId != 0 ? headerHolder.findViewById(leftSlotId) : null;
        View rightSlot = rightSlotId != 0 ? headerHolder.findViewById(rightSlotId) : null;
        leftSlotRef = new WeakReference<>(leftSlot);
        rightSlotRef = new WeakReference<>(rightSlot);

        if (waveformHost instanceof ViewGroup hostGroup && waveformHost != headerHolder) {
            hideMiddleChildren(hostGroup, leftSlotId, rightSlotId);
        } else if (waveformHost instanceof ViewGroup hostGroup
                && (leftSlot != null || rightSlot != null)
                && isDirectSlotParent(hostGroup, leftSlotId, rightSlotId)) {
            hideMiddleChildren(hostGroup, leftSlotId, rightSlotId);
        }

        View targetWaveHost = waveformHost != null ? waveformHost : headerHolder;
        if (withWaveform && targetWaveHost != null) {
            attachWaveformDrawable(targetWaveHost);
        }

        removeExistingOverlayFrom(headerHolder);
        int[] insets = computeHeaderHorizontalInsets(ctx, headerHolder, leftSlot, rightSlot);
        int targetHeight = resolveHeaderHeightPx(ctx, headerHolder);

        if (headerHolder instanceof FrameLayout) {
            FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, targetHeight, Gravity.CENTER_VERTICAL);
            lp.leftMargin = insets[0];
            lp.rightMargin = insets[1];
            headerHolder.addView(overlayRow, lp);
        } else if (headerHolder instanceof RelativeLayout) {
            RelativeLayout.LayoutParams lp = new RelativeLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, targetHeight);
            lp.addRule(RelativeLayout.CENTER_VERTICAL);
            lp.leftMargin = insets[0];
            lp.rightMargin = insets[1];
            headerHolder.addView(overlayRow, lp);
        }

        overlayParentRef = new WeakReference<>(headerHolder);
        overlayRootRef = new WeakReference<>(overlayRow);

        holderLayoutListener = (v, left, top, right, bottom, oldLeft, oldTop, oldRight, oldBottom) ->
                syncHeaderOverlayBounds();
        headerHolder.addOnLayoutChangeListener(holderLayoutListener);
        headerHolder.post(this::syncHeaderOverlayBounds);
    }

    private void mountFallbackOnDecor(
            Context ctx, ViewGroup decorGroup, View waveformHost, boolean withWaveform) {
        if (waveformHost instanceof ViewGroup hostGroup) {
            Resources res = ctx.getResources();
            String pkg = ctx.getPackageName();
            int leftSlotId = res.getIdentifier("key_pos_header_access_points_menu", "id", pkg);
            int rightSlotId = res.getIdentifier("key_pos_header_power_key", "id", pkg);
            if (isDirectSlotParent(hostGroup, leftSlotId, rightSlotId)) {
                hideMiddleChildren(hostGroup, leftSlotId, rightSlotId);
            }
        }

        removeExistingOverlayFrom(decorGroup);
        RectF safe = RamblerVoiceOrbRuntime.computeSafeBounds(ctx, decorGroup);
        int decorW = decorGroup.getWidth() > 0 ? decorGroup.getWidth() : decorGroup.getMeasuredWidth();
        int decorH = decorGroup.getHeight() > 0 ? decorGroup.getHeight() : decorGroup.getMeasuredHeight();
        if (decorW <= 0) decorW = ctx.getResources().getDisplayMetrics().widthPixels;
        if (decorH <= 0) decorH = ctx.getResources().getDisplayMetrics().heightPixels;

        int sideInset = dp(ctx, 8);
        int leftMargin = Math.max(sideInset, Math.round(safe.left) + sideInset);
        int rightMargin = Math.max(sideInset, Math.round(Math.max(0f, decorW - safe.right)) + sideInset);
        int safeBottomClearance = Math.round(Math.max(0f, decorH - safe.bottom));
        int bottomMargin = Math.max(dp(ctx, 24), safeBottomClearance + dp(ctx, 8));
        int topMargin = Math.max(dp(ctx, 8), Math.round(safe.top));

        FrameLayout wrapper = new FrameLayout(ctx);
        wrapper.setTag(OVERLAY_TAG);
        wrapper.setClickable(false);
        wrapper.setFocusable(false);
        wrapper.setClipChildren(false);
        wrapper.setClipToPadding(false);

        int hPad = dp(ctx, 6);
        int vPad = dp(ctx, 4);
        overlayRow.setTag(null);
        overlayRow.setPadding(hPad, vPad, hPad, vPad);
        if (palette != null) {
            overlayRow.setBackground(RamblerUiFactory.roundedBg(
                    ctx, palette.surface, 16, 1, palette.border));
        }

        FrameLayout.LayoutParams rowLp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.BOTTOM);
        rowLp.setMargins(leftMargin, topMargin, rightMargin, bottomMargin);
        wrapper.addView(overlayRow, rowLp);

        decorGroup.addView(wrapper, new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        overlayParentRef = new WeakReference<>(decorGroup);
        overlayRootRef = new WeakReference<>(wrapper);

        if (withWaveform) {
            attachWaveformDrawable(overlayRow);
        }
    }

    private void syncHeaderOverlayBounds() {
        if (!attached || fallbackMode || overlayRow == null) return;
        ViewGroup headerHolder = headerHolderRef.get();
        if (headerHolder == null) return;
        Context ctx = headerHolder.getContext();
        int[] insets = computeHeaderHorizontalInsets(ctx, headerHolder, leftSlotRef.get(), rightSlotRef.get());
        int targetHeight = resolveHeaderHeightPx(ctx, headerHolder);
        ViewGroup.LayoutParams rawLp = overlayRow.getLayoutParams();
        if (rawLp instanceof ViewGroup.MarginLayoutParams mlp) {
            boolean changed = mlp.leftMargin != insets[0]
                    || mlp.rightMargin != insets[1]
                    || mlp.height != targetHeight;
            if (changed) {
                mlp.leftMargin = insets[0];
                mlp.rightMargin = insets[1];
                mlp.height = targetHeight;
                overlayRow.setLayoutParams(mlp);
            }
        }
    }

    private void attachWaveformDrawable(View hostView) {
        if (hostView == null) return;
        stopWaveformOnly();
        RamblerLegacyWaveformDrawable drawable = new RamblerLegacyWaveformDrawable();
        Drawable prevBg = hostView.getBackground();
        Drawable appliedBg;
        if (prevBg != null) {
            LayerDrawable layers = new LayerDrawable(new Drawable[] {prevBg, drawable});
            layers.setPaddingMode(LayerDrawable.PADDING_MODE_STACK);
            appliedBg = layers;
        } else {
            appliedBg = drawable;
        }
        hostViewRef = new WeakReference<>(hostView);
        previousHostBg = prevBg;
        attachedHostBg = appliedBg;
        waveformDrawable = drawable;
        hostView.setBackground(appliedBg);
        RamblerWaveformRuntime.onAttach(hostView, drawable);
        drawable.start();
    }

    private void stopWaveformOnly() {
        RamblerLegacyWaveformDrawable drawable = this.waveformDrawable;
        View hostView = hostViewRef.get();
        Drawable expectedBg = this.attachedHostBg;
        Drawable restoreBg = this.previousHostBg;

        this.waveformDrawable = null;
        this.attachedHostBg = null;
        this.previousHostBg = null;

        if (drawable != null) {
            drawable.markSessionStopped();
        }
        if (hostView != null && expectedBg != null && hostView.getBackground() == expectedBg) {
            try { hostView.setBackground(restoreBg); } catch (Throwable ignored) {}
        }
        if (fallbackMode && overlayRow != null && palette != null) {
            Context ctx = overlayRow.getContext();
            overlayRow.setBackground(RamblerUiFactory.roundedBg(
                    ctx, palette.surface, 16, 1, palette.border));
        }
    }

    private void hideMiddleChildren(ViewGroup hostGroup, int leftSlotId, int rightSlotId) {
        for (int i = 0; i < hostGroup.getChildCount(); i++) {
            View child = hostGroup.getChildAt(i);
            if (child == null || OVERLAY_TAG.equals(child.getTag())) continue;
            if (isEdgeSlotView(child, leftSlotId, rightSlotId)) continue;
            hiddenChildren.add(new HiddenChildState(child, child.getVisibility(), child.getAlpha()));
            child.setAlpha(0f);
            child.setVisibility(View.INVISIBLE);
        }
    }

    private static boolean isDirectSlotParent(ViewGroup group, int leftSlotId, int rightSlotId) {
        if (leftSlotId == 0 && rightSlotId == 0) return false;
        for (int i = 0; i < group.getChildCount(); i++) {
            View child = group.getChildAt(i);
            if (child != null && ((leftSlotId != 0 && child.getId() == leftSlotId)
                    || (rightSlotId != 0 && child.getId() == rightSlotId))) {
                return true;
            }
        }
        return false;
    }

    private static boolean isEdgeSlotView(View child, int leftSlotId, int rightSlotId) {
        if (leftSlotId != 0 && (child.getId() == leftSlotId || child.findViewById(leftSlotId) != null)) {
            return true;
        }
        return rightSlotId != 0 && (child.getId() == rightSlotId || child.findViewById(rightSlotId) != null);
    }

    private void buildOverlayViews(Context ctx) {
        overlayRow = new LinearLayout(ctx);
        overlayRow.setTag(OVERLAY_TAG);
        overlayRow.setOrientation(LinearLayout.HORIZONTAL);
        overlayRow.setGravity(Gravity.CENTER_VERTICAL);
        overlayRow.setClickable(false);
        overlayRow.setFocusable(false);
        overlayRow.setClipChildren(false);
        overlayRow.setClipToPadding(false);

        int minTouch = dp(ctx, 48);
        cancelBtn = new TextView(ctx);
        cancelBtn.setText("\u2715");
        cancelBtn.setContentDescription("Cancel offline dictation");
        cancelBtn.setGravity(Gravity.CENTER);
        cancelBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f);
        cancelBtn.setTypeface(Typeface.DEFAULT_BOLD);
        cancelBtn.setMinWidth(minTouch);
        cancelBtn.setMinimumWidth(minTouch);
        cancelBtn.setMinHeight(minTouch);
        cancelBtn.setMinimumHeight(minTouch);
        cancelBtn.setClickable(true);
        cancelBtn.setFocusable(true);
        cancelBtn.setOnClickListener(v -> {
            Listener current = this.listener;
            if (current != null) current.onCancelClicked();
            else detach();
        });
        LinearLayout.LayoutParams cancelLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        cancelLp.gravity = Gravity.CENTER_VERTICAL;
        overlayRow.addView(cancelBtn, cancelLp);

        statusView = new TextView(ctx);
        statusView.setSingleLine(true);
        statusView.setMaxLines(1);
        statusView.setEllipsize(TextUtils.TruncateAt.END);
        statusView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        statusView.setGravity(Gravity.CENTER_VERTICAL | Gravity.START);
        statusView.setPadding(dp(ctx, 6), dp(ctx, 4), dp(ctx, 6), dp(ctx, 4));
        statusView.setMinHeight(dp(ctx, 36));
        statusView.setClickable(true);
        statusView.setFocusable(true);
        statusView.setContentDescription("Open Hex voice menu");
        statusView.setOnClickListener(v -> {
            if (!bannerMode && this.listener != null) {
                this.listener.onMenuClicked();
            }
        });
        LinearLayout.LayoutParams statusLp = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        statusLp.gravity = Gravity.CENTER_VERTICAL;
        statusLp.setMarginStart(dp(ctx, 2));
        statusLp.setMarginEnd(dp(ctx, 4));
        overlayRow.addView(statusView, statusLp);

        translateChip = new TextView(ctx);
        translateChip.setSingleLine(true);
        translateChip.setMaxLines(1);
        translateChip.setEllipsize(TextUtils.TruncateAt.END);
        translateChip.setMaxWidth(dp(ctx, 96));
        translateChip.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f);
        translateChip.setTypeface(Typeface.DEFAULT_BOLD);
        translateChip.setGravity(Gravity.CENTER);
        translateChip.setPadding(dp(ctx, 8), dp(ctx, 4), dp(ctx, 8), dp(ctx, 4));
        translateChip.setMinHeight(dp(ctx, 30));
        translateChip.setClickable(true);
        translateChip.setFocusable(true);
        translateChip.setContentDescription("Configure offline translation");
        translateChip.setOnClickListener(v -> {
            if (this.listener != null) this.listener.onTranslateChipClicked();
        });
        translateChip.setOnLongClickListener(v -> {
            if (this.listener != null) {
                this.listener.onMenuClicked();
                return true;
            }
            return false;
        });
        LinearLayout.LayoutParams chipLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        chipLp.gravity = Gravity.CENTER_VERTICAL;
        chipLp.setMarginEnd(dp(ctx, 4));
        overlayRow.addView(translateChip, chipLp);

        actionBtn = new TextView(ctx);
        actionBtn.setSingleLine(true);
        actionBtn.setMaxLines(1);
        actionBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
        actionBtn.setTypeface(Typeface.DEFAULT_BOLD);
        actionBtn.setGravity(Gravity.CENTER);
        actionBtn.setPadding(dp(ctx, 10), dp(ctx, 5), dp(ctx, 10), dp(ctx, 5));
        actionBtn.setMinHeight(dp(ctx, 32));
        actionBtn.setClickable(true);
        actionBtn.setFocusable(true);
        actionBtn.setVisibility(View.GONE);
        actionBtn.setOnClickListener(v -> {
            Runnable action = this.pendingActionRunnable;
            if (action != null) {
                action.run();
            }
        });
        LinearLayout.LayoutParams actionLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        actionLp.gravity = Gravity.CENTER_VERTICAL;
        actionLp.setMarginEnd(dp(ctx, 4));
        overlayRow.addView(actionBtn, actionLp);
    }

    private void applyBannerContent(String message, String actionLabel, Runnable actionRunnable) {
        this.bannerMode = true;
        this.pendingActionRunnable = actionRunnable;
        if (overlayRow == null) return;
        Context ctx = overlayRow.getContext();

        if (statusView != null) {
            statusView.setEllipsize(TextUtils.TruncateAt.END);
            statusView.setText(message != null && !message.trim().isEmpty()
                    ? message.trim() : "Offline dictation unavailable");
            statusView.setClickable(false);
        }
        if (translateChip != null) {
            translateChip.setVisibility(View.GONE);
        }
        if (actionBtn != null) {
            if (actionLabel != null && !actionLabel.trim().isEmpty() && actionRunnable != null) {
                actionBtn.setText(actionLabel.trim());
                actionBtn.setVisibility(View.VISIBLE);
            } else {
                actionBtn.setVisibility(View.GONE);
            }
        }
        applyThemeAndControls(ctx);
    }

    private void applyThemeAndControls(Context ctx) {
        if (overlayRow == null || palette == null) return;
        if (fallbackMode && waveformDrawable == null) {
            overlayRow.setBackground(RamblerUiFactory.roundedBg(
                    ctx, palette.surface, 16, 1, palette.border));
        } else if (!fallbackMode && bannerMode) {
            overlayRow.setBackground(RamblerUiFactory.roundedBg(
                    ctx, palette.surface, 14, 1, palette.border));
        } else if (!fallbackMode) {
            overlayRow.setBackground(null);
        }

        if (cancelBtn != null) {
            cancelBtn.setTextColor(palette.foreground);
            int pillBg = RamblerWaveformPrimitives.withAlpha(palette.surfaceElevated, 0xD8);
            int inset = dp(ctx, 8);
            cancelBtn.setBackground(new android.graphics.drawable.InsetDrawable(
                    RamblerUiFactory.roundedBg(ctx, pillBg, 999, 1, palette.border),
                    inset, inset, inset, inset));
        }
        if (statusView != null) {
            statusView.setTextColor(palette.foreground);
            if (!bannerMode) {
                int scrimBg = RamblerWaveformPrimitives.withAlpha(palette.surface, 0xB8);
                statusView.setBackground(RamblerUiFactory.roundedBg(ctx, scrimBg, 999));
            } else {
                statusView.setBackground(null);
            }
        }
        if (actionBtn != null) {
            actionBtn.setTextColor(palette.onAccent);
            actionBtn.setBackground(RamblerUiFactory.roundedBg(
                    ctx, palette.accent, 999, 0, palette.accent));
        }
        refreshTranslateBadge(ctx);
    }

    private void refreshTranslateBadge(Context ctx) {
        if (translateChip == null || palette == null) return;
        if (bannerMode) {
            translateChip.setVisibility(View.GONE);
            return;
        }
        HexOfflineSettings.Snapshot hexCfg = HexOfflineSettings.snapshot(ctx);
        RamblerVoiceTranslateSettings.Snapshot tCfg = RamblerVoiceTranslateSettings.snapshot(ctx);
        if (hexCfg.voiceOnlyBar && !tCfg.enabled) {
            translateChip.setVisibility(View.GONE);
            return;
        }
        translateChip.setVisibility(View.VISIBLE);
        String badge = RamblerVoiceTranslateSettings.formatCompactBadge(ctx);
        translateChip.setText(tCfg.enabled ? ("\u21C4 " + badge) : badge);
        translateChip.setTextColor(tCfg.enabled ? palette.onAccent : palette.foreground);
        int bg = tCfg.enabled ? palette.accent
                : RamblerWaveformPrimitives.withAlpha(palette.surfaceElevated, 0xE6);
        int border = tCfg.enabled ? palette.accent : palette.border;
        translateChip.setBackground(RamblerUiFactory.roundedBg(ctx, bg, 999, 1, border));
    }

    private static ViewGroup findHeaderHolder(Context ctx, ViewGroup root) {
        if (ctx == null || root == null) return null;
        Resources res = root.getResources();
        String pkg = ctx.getPackageName();
        String[] candidateNames = {"keyboard_header_view_holder", "keyboard_header"};
        for (String name : candidateNames) {
            int id = res.getIdentifier(name, "id", pkg);
            if (id != 0) {
                View found = root.findViewById(id);
                if (found instanceof ViewGroup vg && vg.getVisibility() == View.VISIBLE) {
                    return vg;
                }
            }
        }
        return null;
    }

    private static View findScaledKeyboardViewInner(View root) {
        if (root == null) return null;
        if (root.getVisibility() == View.VISIBLE
                && root.getClass().getSimpleName().endsWith("ScaledKeyboardViewInner")) {
            return root;
        }
        if (root instanceof ViewGroup vg) {
            for (int i = 0; i < vg.getChildCount(); i++) {
                View hit = findScaledKeyboardViewInner(vg.getChildAt(i));
                if (hit != null) return hit;
            }
        }
        return null;
    }

    private static ViewGroup findSuitableHeaderAncestor(View hostView, ViewGroup stopAt) {
        for (android.view.ViewParent p = hostView.getParent(); p instanceof ViewGroup vg; p = p.getParent()) {
            if (isOverlayContainerSupported(vg) && vg.getVisibility() == View.VISIBLE) {
                return vg;
            }
            if (vg == stopAt) break;
        }
        return null;
    }

    private static boolean isOverlayContainerSupported(ViewGroup group) {
        return group instanceof FrameLayout || group instanceof RelativeLayout;
    }

    private static boolean isDescendantOf(View view, ViewGroup ancestor) {
        for (android.view.ViewParent p = view.getParent(); p != null; p = p.getParent()) {
            if (p == ancestor) return true;
        }
        return false;
    }

    private static void removeExistingOverlayFrom(ViewGroup container) {
        View existing = container.findViewWithTag(OVERLAY_TAG);
        if (existing != null && existing.getParent() instanceof ViewGroup parent) {
            try { parent.removeView(existing); } catch (Throwable ignored) {}
        }
    }

    private static int resolveHeaderHeightPx(Context ctx, ViewGroup headerHolder) {
        int h = headerHolder.getHeight();
        if (h <= 0) h = headerHolder.getMeasuredHeight();
        return h > dp(ctx, 24) ? h : dp(ctx, 48);
    }

    private static int[] computeHeaderHorizontalInsets(
            Context ctx, ViewGroup headerHolder, View leftSlot, View rightSlot) {
        int holderW = headerHolder.getWidth();
        if (holderW <= 0) holderW = headerHolder.getMeasuredWidth();
        int maxEdge = holderW > 0 ? Math.max(dp(ctx, 40), holderW / 3) : dp(ctx, 64);
        int defaultEdge = dp(ctx, 48);
        int pad = dp(ctx, 4);

        int leftInset = pad;
        if (leftSlot != null && leftSlot.getVisibility() == View.VISIBLE) {
            if (holderW > 0 && leftSlot.getWidth() > 0) {
                int relRight = computeLeftInAncestor(leftSlot, headerHolder) + leftSlot.getWidth();
                leftInset = Math.max(pad, Math.min(relRight + pad, maxEdge));
            } else {
                leftInset = defaultEdge;
            }
        }

        int rightInset = pad;
        if (rightSlot != null && rightSlot.getVisibility() == View.VISIBLE) {
            if (holderW > 0 && rightSlot.getWidth() > 0) {
                int relLeft = computeLeftInAncestor(rightSlot, headerHolder);
                int trail = holderW - relLeft;
                rightInset = Math.max(pad, Math.min(trail + pad, maxEdge));
            } else {
                rightInset = defaultEdge;
            }
        }
        return new int[] {leftInset, rightInset};
    }

    private static int computeLeftInAncestor(View view, ViewGroup ancestor) {
        int left = 0;
        View cur = view;
        while (cur != null && cur != ancestor) {
            left += cur.getLeft();
            android.view.ViewParent p = cur.getParent();
            cur = p instanceof View ? (View) p : null;
        }
        return left;
    }

    private static int dp(Context ctx, int dp) {
        return Math.round(dp * ctx.getResources().getDisplayMetrics().density);
    }
}
