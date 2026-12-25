package app.mrcool.patches.smartlauncher

import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.BytecodePatchBuilder
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.bytecodePatch
import app.mrcool.patches.smartlauncher.shared.signature.disableSignatureCheckPatch
import app.mrcool.patches.smartlauncher.shared.smartLauncherExtensionPatch

private val uiTarget = Compatibility(
    name = "Smart Launcher",
    packageName = "ginlemon.flowerfree",
    targets = listOf(
        AppTarget(
            "6.6 build 033",
            versionCode = 660330,
            description = "Universal APK, version code 660330."
        )
    )
)

internal fun smartLauncherUiPatch(
    name: String,
    description: String,
    default: Boolean = true,
    block: BytecodePatchBuilder.() -> Unit
) = bytecodePatch(name = name, description = description, default = default) {
    compatibleWith(uiTarget)
    dependsOn(smartLauncherExtensionPatch, disableSignatureCheckPatch)
    block()
}
