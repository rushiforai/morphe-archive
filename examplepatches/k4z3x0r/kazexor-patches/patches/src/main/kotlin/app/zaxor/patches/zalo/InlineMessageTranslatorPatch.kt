package app.zaxor.patches.zalo

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.patch

@Suppress("unused")
val inlineMessageTranslatorPatch = patch(
    name = "Inline message translator",
    description = "Adds a Translate action to the chat message long-press menu to translate messages into Vietnamese, English, Chinese, Japanese, Korean, French, German, or Thai in a clean popup.",
    default = true,
) {
    compatibleWith(Compatibility(
        name = "Zalo",
        packageName = "com.zing.zalo",
        description = "Fast and reliable messaging, HD voice and video calls, file sharing, and social moments.",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x0068FF,
        targets = listOf(AppTarget(version = "26.12.01", minSdk = 26), AppTarget(version = null, minSdk = 26, isExperimental = true)),
    ))

    dependsOn(nativeSignaturePatch)
    extendWith("extensions/zalo.mpe")

    execute {
        registerApplied(PatchId.INLINE_MESSAGE_TRANSLATOR, selfReportedHook = true)
        installSharedMessageMenuHook(PatchId.INLINE_MESSAGE_TRANSLATOR)
        enableMessageMenuContributor("isTranslatorPatchApplied")
        attachZaxorSettings("attachInlineTranslator")
    }
}
