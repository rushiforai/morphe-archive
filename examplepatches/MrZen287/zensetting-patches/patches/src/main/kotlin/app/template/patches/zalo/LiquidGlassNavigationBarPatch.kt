package app.template.patches.zalo

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode

private object LiquidGlassMainTabCreateViewFingerprint : Fingerprint(
    definingClass = "Lcom/zing/zalo/ui/maintab/MainTabView;",
    returnType = "Landroid/view/View;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    parameters = listOf("Landroid/view/LayoutInflater;", "Landroid/view/ViewGroup;", "Landroid/os/Bundle;"),
    filters = listOf(
        string("onCreateView"),
        fieldAccess(opcode = Opcode.SGET, name = "maintab_zview", type = "I"),
        methodCall(definingClass = "Landroid/view/LayoutInflater;", name = "inflate"),
        fieldAccess(opcode = Opcode.SGET, name = "sliding_tabs", type = "I"),
    ),
)

@Suppress("unused")
val liquidGlassNavigationBarPatch = bytecodePatch(
    name = "Giao diện kính lỏng (Liquid Glass)",
    description = "Mở rộng hiệu ứng kính lỏng trong suốt cho toàn bộ giao diện (thanh dock, tab thư mục, tiêu đề, khung chat, thanh Aa, hộp thoại & menu) trên cả màn ngoài và màn trong Fold.",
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

    dependsOn(nativeSignaturePatch, zenNavigationBarPatch)
    extendWith("extensions/extension.mpe")

    execute {
        registerApplied(PatchId.LIQUID_GLASS_NAVIGATION_BAR)
        check(LiquidGlassMainTabCreateViewFingerprint.matchAll(1..1).size == 1)
        val method = LiquidGlassMainTabCreateViewFingerprint.method
        method.addInstruction(0, "invoke-static {}, $LIQUID_GLASS_NAV->markPatchApplied()V")
        registerHooks(PatchId.LIQUID_GLASS_NAVIGATION_BAR, method)
        attachZenSettings("attachLiquidGlassNav")
    }
}
