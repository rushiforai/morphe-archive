package io.github.wunderwungiel.patches.eduvulcan

import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import io.github.wunderwungiel.patches.shared.native.NativeLibraries
import io.github.wunderwungiel.patches.shared.native.arm64Only

@Suppress("unused")
val webMessagesPatch = bytecodePatch(
    name = "Load messages from the web portal",
    description = "Loads messages through the web portal so they work without a subscription. Requires saving the portal login in the app.",
    default = true,
) {
    compatibleWith(EduVulcanBuild.compatibility)
    availability(arm64Only)
    dependsOn(resourcePatch {
        execute {
            EduVulcanBuild.validate(packageMetadata)
            EduVulcanBuild.dexSha256.keys.forEach { EduVulcanBuild.validateDex(it, get(it)) }
            EduVulcanBuild.patchNative(get(EduVulcanBuild.nativePath), MessageEdits::apply)
            NativeLibraries.otherAbiDirectories(EduVulcanBuild.nativePath, listApkEntries("lib/"), get("lib")).forEach { delete(it) }
        }
    })
    extendWith("extensions/eduvulcan/runtime.rve")

    execute {
        EduVulcanBuild.validate(packageMetadata)
        StartupEdits.hook { mutableClassDefBy(it) }
        BridgeEdits.hook { mutableClassDefBy(it) }
        BridgeEdits.hookWidgetLifetime { mutableClassDefBy(it) }
    }
}
