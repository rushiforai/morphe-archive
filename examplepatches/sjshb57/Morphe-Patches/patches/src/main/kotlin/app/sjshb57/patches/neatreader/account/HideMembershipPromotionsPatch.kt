package app.sjshb57.patches.neatreader.account

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.sjshb57.patches.shared.compat.AppCompatibilities
import com.android.tools.smali.dexlib2.Opcode
import app.morphe.patcher.util.addInstructionsAtControlFlowLabel
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.registersUsed
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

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
            code[it].opcode in setOf(Opcode.INVOKE_VIRTUAL, Opcode.INVOKE_VIRTUAL_RANGE) &&
                code[it].getReference<MethodReference>()?.toString() == SET_VISIBILITY
        }
        check(calls.size == 2)
        calls.asReversed().forEach { index ->
            val registers = code[index].registersUsed
            check(registers.size == 2)
            method.addInstructionsAtControlFlowLabel(index, "const/16 v${registers[1]}, 0x8")
        }
    }
}
