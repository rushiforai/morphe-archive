package app.template.patches.zalo

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.string
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags

// [Antigravity 2026-12-06] Ported from kazexor-patches EnableGroupNicknamesPatch
private object EnableNicknameInGroupFingerprint : Fingerprint(
    returnType = "I",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    parameters = emptyList(),
    filters = listOf(string("ENABLE_NICKNAME_IN_GROUP")),
)

@Suppress("unused")
val enableGroupNicknamesPatch = bytecodePatch(
    name = "Bật biệt danh trong nhóm",
    description = "Mở khóa tính năng đặt và hiển thị biệt danh thành viên trong nhóm chat.",
    default = true,
) {
    dependsOn(zenSupportPatch)
    compatibleWith(Compatibility(
        name = "Zalo",
        packageName = "com.zing.zalo",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x0068FF,
        targets = listOf(AppTarget(version = "26.12.01")),
    ))

    dependsOn(nativeSignaturePatch)
    extendWith("extensions/extension.mpe")

    execute {
        registerApplied(PatchId.ENABLE_GROUP_NICKNAMES)
        check(EnableNicknameInGroupFingerprint.matchAll(1..1).size == 1)

        val method = EnableNicknameInGroupFingerprint.method
        val impl = method.implementation!!
        check(impl.registerCount >= 1) { "EnableNicknameInGroup method has no free local register" }

        method.addInstructionsWithLabels(
            0,
            """
                invoke-static {}, $ZEN_EXTRAS->isGroupNicknamesEnabled()Z
                move-result v0
                if-eqz v0, :zen_stock_group_nicknames
                const/4 v0, 0x1
                return v0
            """.trimIndent(),
            ExternalLabel("zen_stock_group_nicknames", impl.instructions.first()),
        )

        registerHooks(PatchId.ENABLE_GROUP_NICKNAMES, method)
        attachZenSettings("attachGroupNicknames")
    }
}
