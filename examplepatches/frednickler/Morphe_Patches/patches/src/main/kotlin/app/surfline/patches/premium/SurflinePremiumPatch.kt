package app.surfline.patches.premium

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.util.returnEarly
import app.shared.extractNativeLibsPatch
import app.surfline.patches.shared.Constants.COMPATIBILITY_SURFLINE

/**
 * **Surfline — Ad-Free Cams & UI (`com.surfline.android` v13.3.2)**
 *
 * Surfline validates 16-day forecasts and Smart Cam insights server-side via the user's OAuth
 * token, so spoofing the global Premium Plus tier breaks the Forecast tab (`days=16` is rejected
 * by `services.surfline.com`).
 *
 * Instead, this patch targets only client-side ad and paywall gates in `EntitlementsManager`:
 * 1. **`AdFreeCamAccessFingerprint` (`Lw53;#h` in v13.3.2)**:
 *    Always returns `true`, removing pre-roll video ads on live surf cams.
 * 2. **`FeatureAccessFingerprint` (`Lw53;#g` in v13.3.2)**:
 *    - Returns `true` for camera entitlements (`CAMS`, `PREMIUM_CAMS`, `FORECAST_CAMS`),
 *      unlocking Premium-only live surf cams without spoofing global Premium status.
 *    - Returns `false` for client-side ad placements and preview paywalls (`HOME_SUPERHEADER_AD`,
 *      `HOME_BANNER_AD`, `BRAND_PARTNERS_FOOTER`, `CAM_PREVIEW_PAYWALL`,
 *      `FREEMIUM_FORECASTER_CONTENT_PAYWALL`).
 *    - Leaves forecast day counts and server-gated entitlements untouched so the 5-day forecast
 *      and spot data load normally.
 */
@Suppress("unused")
val surflinePremiumPatch = bytecodePatch(
    name = "Ad-Free & Premium Cams",
    description = "Unlocks Premium surf cams, removes pre-roll cam ads and home ad banners, and keeps forecasts working.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_SURFLINE)

    dependsOn(extractNativeLibsPatch)

    execute {
        // 1. Grant ad-free cam access (removes pre-roll video ads on live cams).
        val adFreeMethod = AdFreeCamAccessFingerprint.method
        adFreeMethod.returnEarly(true)
        println("[Surfline] Patched ${adFreeMethod.definingClass}#${adFreeMethod.name} -> return true (AdFreeCamAccess)")

        // 2. Disable client-side ad banners & cam preview paywalls by feature enum name.
        val featureMethod = FeatureAccessFingerprint.method
        featureMethod.addInstructionsWithLabels(
            0,
            """
            if-eqz p1, :surfline_feature_continue
            invoke-virtual {p1}, Ljava/lang/Enum;->name()Ljava/lang/String;
            move-result-object v0

            const-string v1, "CAMS"
            invoke-virtual {v1, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
            move-result v1
            if-nez v1, :surfline_feature_enable

            const-string v1, "PREMIUM_CAMS"
            invoke-virtual {v1, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
            move-result v1
            if-nez v1, :surfline_feature_enable

            const-string v1, "FORECAST_CAMS"
            invoke-virtual {v1, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
            move-result v1
            if-nez v1, :surfline_feature_enable

            const-string v1, "HOME_SUPERHEADER_AD"
            invoke-virtual {v1, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
            move-result v1
            if-nez v1, :surfline_feature_disable

            const-string v1, "HOME_BANNER_AD"
            invoke-virtual {v1, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
            move-result v1
            if-nez v1, :surfline_feature_disable

            const-string v1, "BRAND_PARTNERS_FOOTER"
            invoke-virtual {v1, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
            move-result v1
            if-nez v1, :surfline_feature_disable

            const-string v1, "CAM_PREVIEW_PAYWALL"
            invoke-virtual {v1, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
            move-result v1
            if-nez v1, :surfline_feature_disable

            const-string v1, "FREEMIUM_FORECASTER_CONTENT_PAYWALL"
            invoke-virtual {v1, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
            move-result v1
            if-nez v1, :surfline_feature_disable

            goto :surfline_feature_continue

            :surfline_feature_enable
            const/4 v0, 0x1
            return v0

            :surfline_feature_disable
            const/4 v0, 0x0
            return v0

            :surfline_feature_continue
            nop
            """.trimIndent(),
        )
        println("[Surfline] Patched ${featureMethod.definingClass}#${featureMethod.name} to disable ads & client-side paywalls")
    }
}
