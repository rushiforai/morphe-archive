/*
 * Optional lightweight "Translate" button under Gboard's top toolbar strip.
 *
 * Copyright (C) 2026 muhib-karim & Rambler Bangla contributors
 * Licensed under the GNU General Public License v3.0. See LICENSE and ATTRIBUTION.md.
 */
package dev.abotmaker.ramblerenhancements;

import android.app.Dialog;
import android.content.Context;
import android.graphics.Color;
import android.inputmethodservice.InputMethodService;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.lang.ref.WeakReference;

/**
 * Renders a compact, theme-matched Translation Mode pill button tucked directly beneath Gboard's
 * toolbar strip (when enabled in Offline mode, active translation mode, or explicit strip pin
 * setting, and Second Toolbar is not already displaying {@code rambler_voice_translate}).
 */
public final class RamblerVoiceTranslateStripOverlay {
    public static final String PILL_TAG = "rambler_voice_translate_under_strip_pill";
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static WeakReference<InputMethodService> serviceRef = new WeakReference<>(null);
    private static WeakReference<View> pillRef = new WeakReference<>(null);

    private RamblerVoiceTranslateStripOverlay() {}

    public static void onInputViewStarted(InputMethodService service) {
        serviceRef = service == null ? new WeakReference<>(null) : new WeakReference<>(service);
        RamblerVoiceTranslateRuntime.setStripBadgeRefreshListener(() -> sync(serviceRef.get()));
        MAIN.postDelayed(() -> sync(serviceRef.get()), 60L);
    }

    public static void onInputViewFinished() {
        removeExisting();
        serviceRef = new WeakReference<>(null);
    }

    public static void sync(InputMethodService service) {
        if (service == null) return;
        try {
            Dialog d = service.getWindow();
            Window w = d == null ? null : d.getWindow();
            View decor = w == null ? null : w.getDecorView();
            if (!(decor instanceof ViewGroup decorGroup)) return;

            if (!shouldShowOverlayPill(service) || isSecondToolbarShowingTranslate(decorGroup)) {
                removeExisting();
                return;
            }

            ViewGroup targetParent = findHeaderContainer(decorGroup);
            if (targetParent == null) {
                removeExisting();
                return;
            }

            RamblerKeyboardThemeSampler.KeyboardPalette pal =
                    RamblerKeyboardThemeSampler.sampleFromInputView(service, decorGroup, null, false);
            RamblerVoiceTranslateSettings.Snapshot s = RamblerVoiceTranslateSettings.snapshot(service);
            String badge = RamblerVoiceTranslateSettings.formatCompactBadge(service);

            View existing = targetParent.findViewWithTag(PILL_TAG);
            TextView pill = existing instanceof TextView tv ? tv : createPillView(service);
            pill.setText((s.enabled ? "\u21C4 " : "") + badge);
            pill.setTextColor(s.enabled ? pal.onAccent : pal.foreground);
            pill.setBackground(RamblerUiFactory.roundedBg(
                    service, s.enabled ? pal.accent : pal.surfaceElevated, 999, 1,
                    s.enabled ? pal.accent : pal.border));
            pill.setOnClickListener(v -> RamblerVoiceTranslateSheet.show(service));

            if (pill.getParent() == null) {
                if (targetParent instanceof LinearLayout) {
                    LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                    lp.gravity = Gravity.CENTER_HORIZONTAL;
                    lp.topMargin = dp(service, 2);
                    lp.bottomMargin = dp(service, 3);
                    targetParent.addView(pill, lp);
                } else {
                    FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                            Gravity.TOP | Gravity.END);
                    lp.topMargin = dp(service, 44);
                    lp.setMarginEnd(dp(service, 8));
                    targetParent.addView(pill, lp);
                }
            }
            pillRef = new WeakReference<>(pill);
        } catch (Throwable ignored) {}
    }

    static boolean shouldShowOverlayPill(Context ctx) {
        if (ctx == null) return false;
        RamblerVoiceTranslateSettings.Snapshot s = RamblerVoiceTranslateSettings.snapshot(ctx);
        if (!s.showButtonUnderStrip) return false;
        return s.alwaysShowUnderStrip
                || s.enabled
                || RamblerEnhancementsSettings.isOfflineVoiceMode(ctx);
    }

    private static void removeExisting() {
        View existing = pillRef.get();
        pillRef = new WeakReference<>(null);
        if (existing != null && existing.getParent() instanceof ViewGroup parent) {
            parent.removeView(existing);
        }
    }

    private static boolean isSecondToolbarShowingTranslate(View root) {
        return root.findViewWithTag(RamblerToolbarAccessPoint.VOICE_TRANSLATE_TOKEN) != null;
    }

    private static ViewGroup findHeaderContainer(View root) {
        if (root == null) return null;
        try {
            String pkg = root.getContext().getPackageName();
            int holderId = root.getResources().getIdentifier("keyboard_header_view_holder", "id", pkg);
            if (holderId != 0) {
                View holder = root.findViewById(holderId);
                if (holder instanceof ViewGroup vg && vg.getVisibility() == View.VISIBLE) {
                    return vg;
                }
            }
            int headerId = root.getResources().getIdentifier("keyboard_header", "id", pkg);
            if (headerId != 0) {
                View header = root.findViewById(headerId);
                if (header instanceof ViewGroup vg && vg.getVisibility() == View.VISIBLE) {
                    return vg;
                }
            }
        } catch (Throwable ignored) {}
        return null;
    }

    private static TextView createPillView(Context ctx) {
        TextView tv = RamblerUiFactory.text(ctx, "Translate", 11.5f, Color.WHITE, true);
        tv.setTag(PILL_TAG);
        tv.setSingleLine(true);
        tv.setPadding(dp(ctx, 11), dp(ctx, 4), dp(ctx, 11), dp(ctx, 4));
        tv.setClickable(true);
        tv.setFocusable(false);
        return tv;
    }

    private static int dp(Context ctx, int dp) {
        return Math.round(dp * ctx.getResources().getDisplayMetrics().density);
    }
}
