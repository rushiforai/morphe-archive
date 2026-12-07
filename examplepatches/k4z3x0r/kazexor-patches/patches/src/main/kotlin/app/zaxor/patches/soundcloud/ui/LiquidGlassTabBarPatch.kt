// patches/src/main/kotlin/app/zaxor/patches/soundcloud/ui/LiquidGlassTabBarPatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Live-tunable AGSL Liquid Glass tab bar & mini-player
// Portions derived from 2kshoka/morphe-patches (GPL-3.0).

package app.zaxor.patches.soundcloud.ui

import app.morphe.patcher.patch.patch
import app.zaxor.patches.soundcloud.settings.soundCloudSettingsMenuPatch
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.CATEGORY_INTERFACE
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.COMPATIBILITY_SOUNDCLOUD
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.LIQUID_GLASS_CLASS
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants.SC_ROOT
import app.zaxor.patches.soundcloud.shared.SoundCloudFeatureId
import app.zaxor.patches.soundcloud.shared.exactMethod
import app.zaxor.patches.soundcloud.shared.insertBeforeLastReturnVoid
import app.zaxor.patches.soundcloud.shared.markSoundCloudFeatureApplied

@Suppress("unused")
val liquidGlassTabBarPatch = patch(
    name = "Liquid Glass tab bar & mini-player",
    description = "Replaces SoundCloud's bottom navigation bar and mini-player with a floating Liquid Glass capsule featuring Android 13+ real-time AGSL backdrop blur, refraction, RGB dispersion, sliding spring lens, and live Zaxor Settings tuner.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_SOUNDCLOUD)
    category(CATEGORY_INTERFACE)
    dependsOn(soundCloudSettingsMenuPatch)

    execute {
        markSoundCloudFeatureApplied(SoundCloudFeatureId.LIQUID_GLASS_TAB_BAR)

        listOf(
            "${SC_ROOT}ui/components/navigations/BottomTabBarRestyle;",
            "${SC_ROOT}ui/components/navigations/BottomTabBar;",
        ).forEach { target ->
            exactMethod(
                target,
                name = "<init>",
                parameters = listOf("Landroid/content/Context;", "Landroid/util/AttributeSet;", "I"),
            ).insertBeforeLastReturnVoid(
                "invoke-static {p0}, $LIQUID_GLASS_CLASS->attach(Landroid/view/View;)V",
            )
        }
    }
}
