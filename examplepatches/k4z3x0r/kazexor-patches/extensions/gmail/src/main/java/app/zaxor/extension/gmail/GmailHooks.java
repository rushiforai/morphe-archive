/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
// extensions/gmail/src/main/java/app/zaxor/extension/gmail/GmailHooks.java
// Java / Android API 26+ / Live-toggleable runtime predicates & External Link Guard for Gmail X0R

package app.zaxor.extension.gmail;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.webkit.WebView;
import android.widget.Toast;

import java.util.Locale;

@SuppressWarnings("unused")
public final class GmailHooks {

    private static final int SHOW_IMAGES_ASK = 1;

    private GmailHooks() {
    }

    public static boolean isHideAdsActive() {
        return GmailSettings.isFeatureActive(GmailPatchFeature.HIDE_ADS);
    }

    public static boolean isHideAiActive() {
        return GmailSettings.isFeatureActive(GmailPatchFeature.HIDE_AI);
    }

    public static boolean isHideUpsellsActive() {
        return GmailSettings.isFeatureActive(GmailPatchFeature.HIDE_UPSELLS);
    }

    public static boolean isRemoveTelemetryActive() {
        return GmailSettings.isFeatureActive(GmailPatchFeature.REMOVE_TELEMETRY);
    }

    public static boolean isBlockRemoteImagesActive() {
        return GmailSettings.isFeatureActive(GmailPatchFeature.BLOCK_REMOTE_IMAGES);
    }

    public static int filterShowImagesSetting(int originalValue) {
        return isBlockRemoteImagesActive() ? SHOW_IMAGES_ASK : originalValue;
    }

    public static boolean isTurnOffSmartComposeActive() {
        return GmailSettings.isFeatureActive(GmailPatchFeature.TURN_OFF_SMART_COMPOSE);
    }

    public static boolean filterSmartComposeEnabled(boolean originalValue) {
        return !isTurnOffSmartComposeActive() && originalValue;
    }

    public static boolean filterHideAiBool(boolean originalValue) {
        return !isHideAiActive() && originalValue;
    }

    public static boolean isStripLinkTrackersActive() {
        return GmailSettings.isFeatureActive(GmailPatchFeature.STRIP_LINK_TRACKERS);
    }

    public static boolean isSquareAvatarsActive() {
        return GmailSettings.isFeatureActive(GmailPatchFeature.SQUARE_AVATARS);
    }

    public static boolean isMarkReadActive() {
        return GmailSettings.isFeatureActive(GmailPatchFeature.MARK_AS_READ_NOTIFICATION);
    }

    public static boolean isExternalLinkGuardActive() {
        return GmailSettings.isFeatureActive(GmailPatchFeature.EXTERNAL_LINK_GUARD);
    }

    /**
     * Live-toggleable External Link Safety Guard invoked at the entry of
     * AbstractConversationWebViewClient.shouldOverrideUrlLoading(WebView, String).
     *
     * Returns true ONLY when the user enabled External Link Guard AND the link is an ordinary
     * http(s) web URL without a Google phishing warning (safeRedirectReason= links stay handled
     * by Gmail's own suspicious-link warning dialog).
     */
    public static boolean onExternalLinkIntercepted(WebView webView, String rawUrl) {
        if (!isExternalLinkGuardActive() || webView == null || rawUrl == null || rawUrl.isEmpty()) {
            return false;
        }
        try {
            if (GmailLinks.hasPhishingWarning(rawUrl)) {
                return false;
            }
            final String previewUrl = GmailLinks.extractCleanPreviewUrl(rawUrl);
            if (previewUrl == null) {
                return false;
            }
            final String safeHost = GmailLinks.extractVerifiedDisplayHost(previewUrl);
            if (safeHost == null || safeHost.isEmpty()) {
                return false;
            }

            Activity act = GmailRuntime.resolveActivity(webView.getContext());
            if (act == null || act.isFinishing() || act.isDestroyed()) {
                return false;
            }
            final String displayUrl = previewUrl.length() > 360 ? previewUrl.substring(0, 357) + "..." : previewUrl;
            act.runOnUiThread(() -> {
                if (act.isFinishing() || act.isDestroyed()) return;
                new AlertDialog.Builder(act)
                        .setTitle(GmailI18n.t("Open External Link?", "Mở liên kết ngoài?"))
                        .setMessage(GmailI18n.t("Destination host: ", "Tên miền đích: ") + safeHost + "\n\n" + displayUrl)
                        .setPositiveButton(GmailI18n.t("Open", "Mở"), (d, w) -> openUrlSafely(act, previewUrl))
                        .setNeutralButton(GmailI18n.t("Copy URL", "Sao chép"), (d, w) -> {
                            GmailRuntime.copySensitiveToClipboard(act, "Clean Link", previewUrl);
                            Toast.makeText(act, GmailI18n.t("Clean link copied", "Đã chép liên kết sạch"), Toast.LENGTH_SHORT).show();
                        })
                        .setNegativeButton(GmailI18n.t("Cancel", "Hủy"), null)
                        .show();
            });
            return true;
        } catch (Throwable t) {
            GmailLogger.warn("External link guard error", t);
            return false;
        }
    }

    private static void openUrlSafely(Context ctx, String url) {
        try {
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
            intent.addCategory(Intent.CATEGORY_BROWSABLE);
            if (!(ctx instanceof Activity)) intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            ctx.startActivity(intent);
        } catch (Throwable e) {
            GmailLogger.warn("Failed to open external link", e);
        }
    }
}
