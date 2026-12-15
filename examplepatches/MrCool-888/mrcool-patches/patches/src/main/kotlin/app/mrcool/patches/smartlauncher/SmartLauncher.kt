package app.mrcool.patches.smartlauncher

import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.BytecodePatchBuilder
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.bytecodePatch
import app.mrcool.patches.smartlauncher.shared.signature.disableSignatureCheckPatch
import app.mrcool.patches.smartlauncher.shared.smartLauncherExtensionPatch

internal val smartLauncher = Compatibility(
    name = "Smart Launcher",
    packageName = "ginlemon.flowerfree",
    targets = listOf(
        AppTarget(
            "6.6 build 031",
            versionCode = 660310,
            description = "Universal APK, version code 660310. Install over a stock copy only after uninstalling it, or sign with the certificate the installed copy uses."
        )
    )
)

internal fun smartLauncherUiPatch(
    name: String,
    description: String,
    default: Boolean = true,
    vararg extraDependencies: Patch<*>,
    block: BytecodePatchBuilder.() -> Unit
) = bytecodePatch(
    name = name,
    description = description,
    default = default
) {
    compatibleWith(smartLauncher)
    dependsOn(smartLauncherExtensionPatch, disableSignatureCheckPatch, *extraDependencies)
    block()
}
