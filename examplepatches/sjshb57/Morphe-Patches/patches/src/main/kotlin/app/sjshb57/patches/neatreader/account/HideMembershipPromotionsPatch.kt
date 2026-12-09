package app.sjshb57.patches.neatreader.account

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.sjshb57.patches.shared.compat.AppCompatibilities
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction

private const val USER_FRAGMENT = "Lcom/gzhi/neatreader/r2/fragments/UserManageFragment;"
private const val SET_VISIBILITY = "Landroid/view/View;->setVisibility(I)V"

private val membershipVisibilityFingerprint = Fingerprint(
    definingClass = USER_FRAGMENT,
    returnType = "V",
    parameters = listOf("Z"),
    strings = listOf("tvMembershipUpgradeMain", "tvMembershipUpgradeLabel"),
)

@Suppress("unused")
val hideMembershipPromotionsPatch = patch(
    name = "Hide Membership Promotions",
    description = "Hides membership upgrade controls on the account page.",
    default = true
) {
    compatibleWith(AppCompatibilities.NEAT_READER)
    category("Account")

    execute {
        resourceXml("res/layout/fragment_user_manage.xml").use { layout ->
            listOf("tv_membership_upgrade_main", "tv_membership_upgrade_label").forEach { id ->
                layout.elements().single { it.attribute("android:id")?.substringAfterLast('/') == id }
                    .setAttribute("android:visibility", "gone")
            }
        }

        val method = membershipVisibilityFingerprint.matchAll().single().method
        val code = method.implementation!!.instructions
        val calls = code.indices.filter {
            code[it].opcode == Opcode.INVOKE_VIRTUAL &&
                (code[it] as ReferenceInstruction).reference.toString() == SET_VISIBILITY
        }
        check(calls.size == 2)
        calls.asReversed().forEach { index ->
            val call = code[index] as FiveRegisterInstruction
            val view = call.registerC
            val visibility = call.registerD
            method.replaceInstruction(index, "const/16 v$visibility, 0x8")
            method.addInstruction(index + 1, "invoke-virtual {v$view, v$visibility}, $SET_VISIBILITY")
        }
    }
}
