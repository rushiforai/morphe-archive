package app.dan.patches.chotot.settings

import app.dan.patches.chotot.shared.Constants.COMPATIBILITY_CHOTOT
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.smali.ExternalLabel

private const val HOOK_CLASS = "$EXTENSION_PACKAGE/AccountMenuHook;"

// MenuSection(String title, List items): 3 registers, all parameters.
object MenuSectionConstructorFingerprint : Fingerprint(
    definingClass = "Lcom/chotot/vn/sd/features/accounttab/compose/MenuSection;",
    name = "<init>",
    returnType = "V",
    parameters = listOf("Ljava/lang/String;", "Ljava/util/List;"),
)

// static access$onMenuItemClick(fragment, item): 9 registers, 2 ins, 7 free locals.
object OnMenuItemClickFingerprint : Fingerprint(
    definingClass = "Lcom/chotot/vn/sd/features/accounttab/AccountTabComposeFragment;",
    name = "access\$onMenuItemClick",
    returnType = "V",
    parameters = listOf(
        "Lcom/chotot/vn/sd/features/accounttab/AccountTabComposeFragment;",
        "Lcom/chotot/vn/sd/features/accounttab/compose/MenuItemModel;",
    ),
)

@Suppress("unused")
val accountMenuEntryPatch = bytecodePatch(
    name = "Patch settings in Account menu",
    description = "Adds 'Cài đặt patch' to Tài khoản → Khác (before Đăng xuất).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CHOTOT)
    dependsOn(settingsPatch)

    execute {
        // Replace the items list (p2) with one that includes the new entry; no free local needed.
        MenuSectionConstructorFingerprint.method.addInstructions(
            0,
            """
                invoke-static {p1, p2}, $HOOK_CLASS->addPatchSettingsItem(Ljava/lang/String;Ljava/lang/Object;)Ljava/lang/Object;
                move-result-object p2
                check-cast p2, Ljava/util/List;
            """
        )

        OnMenuItemClickFingerprint.method.addInstructionsWithLabels(
            0,
            """
                invoke-static {p0, p1}, $HOOK_CLASS->onMenuItemClick(Ljava/lang/Object;Ljava/lang/Object;)Z
                move-result v0
                if-eqz v0, :original
                return-void
            """,
            ExternalLabel("original", OnMenuItemClickFingerprint.method.getInstruction(0)),
        )
    }
}
