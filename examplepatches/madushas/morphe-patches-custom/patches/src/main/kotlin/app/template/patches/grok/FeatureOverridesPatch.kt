package app.template.patches.grok

import app.morphe.patcher.patch.patch
import app.template.patches.shared.Constants.GROK_COMPATIBILITY

internal const val GROK_DEBUG_MENU_FLAG = "ANDROID_SHOW_DEBUG_MENU"
internal const val GROK_WATERMARK_FLAG = "IMAGINE_WATERMARK_ENABLED"
internal const val GROK_PROMOTION_FLAG = "ANDROID_IMAGINE_SUPERGROK_REQUIRED"

@Suppress("unused")
val grokEnableDebugMenuPatch = patch(
    name = "Enable debug menu",
    description = "Adds an AUTO/ON/OFF control for ANDROID_SHOW_DEBUG_MENU in Morphe Settings. " +
        "AUTO preserves Grok's original value. This exposes the built-in debug surface where " +
        "present; it does not change subscription, model or quota flags.",
    default = true,
) {
    compatibleWith(GROK_COMPATIBILITY)
    dependsOn(grokFeatureFlagHookPatch)
    execute { enableGrokStatus("debugMenu") }
}

@Suppress("unused")
val grokDisableImagineWatermarkPatch = patch(
    name = "Disable Imagine watermark",
    description = "Adds an AUTO/ON/OFF control for IMAGINE_WATERMARK_ENABLED in Morphe Settings. " +
        "AUTO preserves Grok's original value. Changes watermarks on newly generated content " +
        "only; existing watermarks and Imagine quotas are unchanged.",
    default = true,
) {
    compatibleWith(GROK_COMPATIBILITY)
    dependsOn(grokFeatureFlagHookPatch)
    execute { enableGrokStatus("watermark") }
}

@Suppress("unused")
val grokSuppressPremiumPromotionsPatch = patch(
    name = "Suppress premium promotions",
    description = "Adds an AUTO/ON/OFF control for ANDROID_IMAGINE_SUPERGROK_REQUIRED in Morphe " +
        "Settings. AUTO preserves Grok's original value. This is a UI experiment only: model " +
        "access, generation and quotas remain server-enforced.",
    default = true,
) {
    compatibleWith(GROK_COMPATIBILITY)
    dependsOn(grokFeatureFlagHookPatch)
    execute { enableGrokStatus("promotions") }
}
