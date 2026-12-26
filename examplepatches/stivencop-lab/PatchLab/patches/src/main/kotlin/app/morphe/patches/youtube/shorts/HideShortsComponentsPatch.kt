package app.morphe.patches.youtube.shorts

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.patch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.youtube.ads.installLithoComponentFilter
import app.morphe.patches.youtube.settings.PATCHLAB_PREFS_DESCRIPTOR
import app.morphe.patches.youtube.settings.patchLabSettingsPatch
import app.morphe.util.keepViewHiddenIf
import com.android.tools.smali.dexlib2.AccessFlags

internal const val SUBSCRIBE_BUTTON_SHORTS_DESCRIPTOR =
    "Lcom/google/android/apps/youtube/app/extensions/reel/watch/overlay/SubscribeButton;"

internal object SubscribeButtonShortsCtorFingerprint : Fingerprint(
    definingClass = SUBSCRIBE_BUTTON_SHORTS_DESCRIPTOR,
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR),
    returnType = "V",
    parameters = listOf("Landroid/content/Context;"),
)

@Suppress("unused")
val hideShortsComponentsPatch = patch(
    name = "Hide Shorts components",
    description = "Hides the Subscribe button overlay inside Shorts and removes Shorts shelves and cards from feeds.",
    default = false,
) {
    category("Shorts")
    compatibleWith(*AppCompatibilities.youtube())
    dependsOn(patchLabSettingsPatch)
    extendWith(::shortsBlockHelperDex)

    execute {
        SubscribeButtonShortsCtorFingerprint.classDef.keepViewHiddenIf("isHideShorts", "visHideShorts")
        installLithoComponentFilter(
            helperMethodName = "patchlab_filterShortsComponent",
            predicateDescriptor = SHORTS_BLOCK_HELPER_DESCRIPTOR,
            predicateMethodName = "isShortsLithoComponent",
            enabledCheckDescriptor = PATCHLAB_PREFS_DESCRIPTOR,
            enabledCheckMethodName = "isHideShorts",
        )
    }
}
