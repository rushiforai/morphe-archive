/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/fblite/src/main/java/app/zaxor/extension/fblite/FbLiteHooks.java
// Java / Android API 26+ / Public Morphe bytecode bridge entrypoints for Facebook Lite

package app.zaxor.extension.fblite;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;

import app.zaxor.aurora.AuroraHookHealth;

public final class FbLiteHooks {

    private static volatile boolean booted;

    private FbLiteHooks() {}

    public static void markApplied(String featureId) {
        FbLiteSettings.markApplied(featureId);
    }

    public static void onAttachBaseContext(Context ctx) {
        if (ctx == null) return;
        FbLiteSettings.init(ctx);
        FbLiteSecondaryDexPatcher.syncSecondaryDexes(ctx);
    }

    public static void onAppCreate(Context ctx) {
        if (ctx == null) return;
        if (!booted) {
            booted = true;
            FbLiteSettings.init(ctx);
            FbLiteSecondaryDexPatcher.syncSecondaryDexes(ctx);
            AuroraHookHealth.recordHookHit("fblite.bootstrap");
            FbLiteRuntime.install(ctx);
        }
    }

    public static Intent onInstantiateActivity(String className, Intent intent) {
        if (className == null || intent == null) return intent;
        AuroraHookHealth.recordHookHit("fblite.component_factory");
        if (FbLiteSettings.isFeatureActive(FbLitePatchFeature.LINK_TRACKING_STRIPPER)) {
            Uri data = intent.getData();
            if (data != null) {
                String raw = data.toString();
                String cleaned = FbLiteLinkSanitizer.sanitizeUrl(raw);
                if (cleaned != null && !cleaned.equals(raw)) {
                    intent.setData(Uri.parse(cleaned));
                }
            }
        }
        return intent;
    }

    public static boolean shouldBlockTelemetry() {
        return FbLiteSettings.isFeatureActive(FbLitePatchFeature.TELEMETRY_OXYGEN_SHIELD);
    }

    public static String sanitizeClipboardText(String raw) {
        if (raw == null) return null;
        if (!FbLiteSettings.isFeatureActive(FbLitePatchFeature.LINK_TRACKING_STRIPPER)) {
            return raw;
        }
        return FbLiteLinkSanitizer.sanitizeUrl(raw);
    }
}
