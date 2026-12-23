package app.kyra.patches.shein

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.document
import app.kyra.patches.shared.Constants.COMPATIBILITY_SHEIN
import org.w3c.dom.Element

internal const val EXTENSION_CLASS = "Lapp/kyra/extension/shein/SheinExtension;"

// Feature bits, must match SheinExtension.FEATURE_* in the extension.
internal const val FEATURE_PROMO_POPUPS = 1
internal const val FEATURE_COUPONS = 2
internal const val FEATURE_DAILY_REWARDS = 4
internal const val FEATURE_REWARD_WIDGET_POPUPS = 8
internal const val FEATURE_CLEANER_HOME = 16
internal const val FEATURE_SETTINGS = 32

// Internal patch, not shown in the patch list: merges the extension and
// starts it from the app's Application.onCreate.
internal val sheinExtensionPatch = patch {
    compatibleWith(COMPATIBILITY_SHEIN)

    extendWith("extensions/shein.mpe")

    execute {
        ApplicationOnCreateFingerprint.method.addInstructions(
            0,
            "invoke-static { p0 }, $EXTENSION_CLASS->init(Landroid/content/Context;)V"
        )
    }
}

/** A user-visible feature patch that only switches its feature on. */
internal fun featurePatch(
    name: String,
    description: String,
    feature: Int
) = patch(
    name = name,
    description = description,
    default = true
) {
    compatibleWith(COMPATIBILITY_SHEIN)

    dependsOn(sheinExtensionPatch)

    execute {
        ApplicationOnCreateFingerprint.method.addInstructions(
            0,
            """
                const/16 v0, $feature
                invoke-static { v0 }, $EXTENSION_CLASS->enableFeature(I)V
            """.trimIndent()
        )
    }
}

@Suppress("unused")
val automaticCouponsPatch = featurePatch(
    name = "Automatic coupons",
    description = "Tries coupon codes from public pages at checkout and keeps the one that saves the most.",
    feature = FEATURE_COUPONS
)

@Suppress("unused")
val dailyRewardsPatch = featurePatch(
    name = "Daily rewards",
    description = "Claims the daily check-in, points and game rewards while you are on the rewards screen.",
    feature = FEATURE_DAILY_REWARDS
)

@Suppress("unused")
val hideRewardWidgetPopupsPatch = featurePatch(
    name = "Hide reward and widget popups",
    description = "Skips the \"you earned points\" and \"add our widget\" popups and the floating offers.",
    feature = FEATURE_REWARD_WIDGET_POPUPS
)

@Suppress("unused")
val cleanerHomePatch = featurePatch(
    name = "Cleaner home screen",
    description = "Hides promotional banners and floating offers on the home screen.",
    feature = FEATURE_CLEANER_HOME
)

// Internal patch, not shown in the patch list: declares the mod settings
// screen in the app manifest so it opens as its own window.
internal val settingsActivityPatch = patch {
    compatibleWith(COMPATIBILITY_SHEIN)

    execute {
        document("AndroidManifest.xml").use { document ->
            val application = document
                .getElementsByTagName("application").item(0) as Element
            val activity = document.createElement("activity")
            activity.setAttribute(
                "android:name",
                "app.kyra.extension.shein.SettingsActivity"
            )
            activity.setAttribute("android:exported", "false")
            activity.setAttribute(
                "android:theme",
                "@android:style/Theme.Material.Light.NoActionBar"
            )
            activity.setAttribute("android:configChanges", "orientation|screenSize")
            application.appendChild(activity)
        }
    }
}

@Suppress("unused")
val inAppSettingsPatch = patch(
    name = "In-app settings",
    description = "Adds a Morphe SHEIN entry on the settings screen that opens the mod settings to turn each feature on or off without re-patching.",
    default = true
) {
    compatibleWith(COMPATIBILITY_SHEIN)

    dependsOn(sheinExtensionPatch, settingsActivityPatch)

    execute {
        ApplicationOnCreateFingerprint.method.addInstructions(
            0,
            """
                const/16 v0, $FEATURE_SETTINGS
                invoke-static { v0 }, $EXTENSION_CLASS->enableFeature(I)V
            """.trimIndent()
        )
    }
}
