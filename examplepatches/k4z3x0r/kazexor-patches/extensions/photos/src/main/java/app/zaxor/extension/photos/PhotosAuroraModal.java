/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/photos/src/main/java/app/zaxor/extension/photos/PhotosAuroraModal.java
// Java / Android API 26+ / Unified Aurora X0R v4.1 Glass Bottom-Sheet adapter for all Photos Studios

package app.zaxor.extension.photos;

import android.app.Activity;
import android.app.Dialog;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;

import app.zaxor.aurora.AuroraComponents;
import app.zaxor.aurora.AuroraConfig;
import app.zaxor.aurora.AuroraGlobalStrings;
import app.zaxor.aurora.AuroraI18n;
import app.zaxor.aurora.AuroraMotion;
import app.zaxor.aurora.AuroraTokens;

/**
 * Replaces every legacy stock Android {@code AlertDialog.Builder} across all Photos X0R studios
 * with modern, translucent Aurora X0R v4.1 Glass Bottom-Sheets and Modals while enforcing
 * {@link PhotosAppLock#secureDialog(Dialog)} and {@link PhotosAppLock#trackOwnedDialog(Dialog)}.
 */
@SuppressWarnings("unused")
public final class PhotosAuroraModal {

    public interface OnItemSelected {
        void onSelected(int index);
    }

    private PhotosAuroraModal() {
    }

    public static Dialog showActions(Activity activity, String title, String subtitle,
            String[] labels, OnItemSelected onSelected) {
        return showChoices(activity, title, subtitle, labels, -1, onSelected, null, null);
    }

    public static Dialog showChoices(Activity activity, String title, String subtitle,
            String[] labels, int selectedIndex, OnItemSelected onSelected,
            String secondaryLabel, Runnable onSecondary) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return null;
        List<AuroraComponents.SheetAction> items = new ArrayList<>();
        if (labels != null) {
            for (int i = 0; i < labels.length; i++) {
                final int idx = i;
                String raw = labels[i] != null ? labels[i] : "";
                boolean sel = (i == selectedIndex);
                if (raw.startsWith("\u25cf ")) {
                    sel = true;
                    raw = raw.substring(2).trim();
                } else if (raw.startsWith("\u25cb ")) {
                    raw = raw.substring(2).trim();
                }
                String itemTitle = raw;
                String itemSub = null;
                int nl = raw.indexOf('\n');
                if (nl > 0) {
                    itemTitle = raw.substring(0, nl).trim();
                    itemSub = raw.substring(nl + 1).trim();
                }
                items.add(AuroraComponents.SheetAction.choice(itemTitle, itemSub, sel, () -> {
                    if (onSelected != null) onSelected.onSelected(idx);
                }));
            }
        }
        Dialog dlg = AuroraComponents.showGlassActionSheet(
                activity, PhotosSettingsDialog.brandSpecFor(activity),
                title, subtitle, items, secondaryLabel, onSecondary);
        secureAndTrack(dlg);
        return dlg;
    }

    public static Dialog showMultiChoice(Activity activity, String title, String subtitle,
            String[] labels, boolean[] checked, String applyLabel,
            AuroraComponents.OnMultiChoiceApply onApply) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return null;
        Dialog dlg = AuroraComponents.showGlassMultiChoiceSheet(
                activity, PhotosSettingsDialog.brandSpecFor(activity),
                title, subtitle, labels, null, checked, applyLabel, onApply);
        secureAndTrack(dlg);
        return dlg;
    }

    public static Dialog showMessage(Activity activity, String title, String subtitle,
            String message, boolean monospace,
            String primaryLabel, Runnable onPrimary,
            String secondaryLabel, Runnable onSecondary,
            String neutralLabel, Runnable onNeutral) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return null;
        Dialog dlg = AuroraComponents.showGlassMessageModal(
                activity, PhotosSettingsDialog.brandSpecFor(activity),
                title, subtitle, message, monospace,
                primaryLabel, onPrimary, secondaryLabel, onSecondary, neutralLabel, onNeutral);
        secureAndTrack(dlg);
        return dlg;
    }

    public static Dialog showInput(Activity activity, String title, String subtitle,
            String hint, String initialValue, int inputType, int maxLength,
            String confirmLabel, AuroraComponents.OnTextSubmit onSubmit) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return null;
        Dialog dlg = AuroraComponents.showGlassInputModal(
                activity, PhotosSettingsDialog.brandSpecFor(activity),
                title, subtitle, hint, initialValue, inputType, maxLength, confirmLabel, onSubmit);
        secureAndTrack(dlg);
        return dlg;
    }

    /** Shows a custom interactive view inside a full Aurora Glass Bottom-Sheet with unified footer buttons. */
    public static Dialog showCustomView(Activity activity, String title, String subtitle,
            View customBody,
            String primaryLabel, Runnable onPrimary,
            String secondaryLabel, Runnable onSecondary,
            String neutralLabel, Runnable onNeutral) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return null;
        AuroraTokens.BrandSpec brand = PhotosSettingsDialog.brandSpecFor(activity);
        AuroraConfig cfg = AuroraConfig.load(activity);
        AuroraTokens.AuroraPalette p = AuroraTokens.resolve(activity, cfg, brand);
        String uiLang = AuroraI18n.resolveForAurora(activity, PhotosI18n.isVietnamese());

        final Dialog[] dlgRef = new Dialog[1];
        LinearLayout footer = new LinearLayout(activity);
        footer.setOrientation(LinearLayout.HORIZONTAL);
        int gap = AuroraMotion.dp(activity, 8);
        boolean hasNeutral = neutralLabel != null && !neutralLabel.isEmpty() && onNeutral != null;
        boolean hasSecondary = secondaryLabel != null && !secondaryLabel.isEmpty();
        boolean hasPrimary = primaryLabel != null && !primaryLabel.isEmpty();

        if (hasNeutral) {
            TextView nBtn = AuroraComponents.makeButton(activity, p, neutralLabel, 1, v -> {
                if (dlgRef[0] != null) dlgRef[0].dismiss();
                onNeutral.run();
            });
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 0.9f);
            lp.setMarginEnd(gap);
            footer.addView(nBtn, lp);
        }
        if (hasSecondary) {
            TextView sBtn = AuroraComponents.makeButton(activity, p, secondaryLabel, 1, v -> {
                if (dlgRef[0] != null) dlgRef[0].dismiss();
                if (onSecondary != null) onSecondary.run();
            });
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            if (hasPrimary) lp.setMarginEnd(gap);
            footer.addView(sBtn, lp);
        }
        String pText = hasPrimary ? primaryLabel : AuroraI18n.s(uiLang, AuroraGlobalStrings.K_CLOSE);
        TextView pBtn = AuroraComponents.makeButton(activity, p, pText, 0, v -> {
            if (dlgRef[0] != null) dlgRef[0].dismiss();
            if (onPrimary != null) onPrimary.run();
        });
        footer.addView(pBtn, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        if (customBody != null && customBody.getParent() instanceof ViewGroup) {
            ((ViewGroup) customBody.getParent()).removeView(customBody);
        }
        Dialog dlg = AuroraComponents.createGlassBottomSheet(activity, p, cfg, title, subtitle, customBody, footer);
        dlgRef[0] = dlg;
        secureAndTrack(dlg);
        dlg.show();
        return dlg;
    }

    private static void secureAndTrack(Dialog dlg) {
        if (dlg == null) return;
        PhotosAppLock.secureDialog(dlg);
        PhotosAppLock.trackOwnedDialog(dlg);
    }
}
