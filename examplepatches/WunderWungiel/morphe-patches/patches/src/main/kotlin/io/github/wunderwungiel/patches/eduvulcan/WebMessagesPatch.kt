package io.github.wunderwungiel.patches.eduvulcan

import app.morphe.patcher.patch.deleteResource
import app.morphe.patcher.patch.listApkEntries
import app.morphe.patcher.patch.packageMetadata
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import io.github.wunderwungiel.patches.shared.native.NativeLibraries
import io.github.wunderwungiel.patches.shared.native.arm64Only

@Suppress("unused")
val webMessagesPatch = patch(
    name = "Load messages from the web portal",
    description = "Loads messages through the web portal so they work without a subscription. Requires saving the portal login in the app.",
    default = true,
) {
    compatibleWith(EduVulcanBuild.compatibility)
    availability(arm64Only)
    dependsOn(patch {
        execute {
            EduVulcanBuild.validate(packageMetadata)
            EduVulcanBuild.dexSha256.keys.forEach { EduVulcanBuild.validateDex(it, resourceFile(it)) }
            EduVulcanBuild.patchNative(resourceFile(EduVulcanBuild.nativePath), MessageEdits::apply)
            NativeLibraries.otherAbiDirectories(EduVulcanBuild.nativePath, listApkEntries("lib/"), resourceFile("lib")).forEach { deleteResource(it) }
        }
    })
    extendWith("extensions/eduvulcan.mpe")

    execute {
        EduVulcanBuild.validate(packageMetadata)
        BridgeEdits.hookStartup()
        BridgeEdits.hookEngine()
        BridgeEdits.hookWidgetLifetime()
    }
}
