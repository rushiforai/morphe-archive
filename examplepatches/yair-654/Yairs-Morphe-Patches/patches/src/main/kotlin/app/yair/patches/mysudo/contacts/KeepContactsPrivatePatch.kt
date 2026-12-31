package app.yair.patches.mysudo.contacts

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.removeInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import app.yair.patches.mysudo.shared.Constants.COMPATIBILITY_MYSUDO
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

@Suppress("unused")
val keepContactsPrivatePatch = patch(
    name = "Keep contacts private",
    description = "To see who else has MySudo, the app sends your contacts' phone numbers and email addresses to its " +
        "server when it opens and when you look at a contact. Now it only checks a person when you call or message " +
        "them. Until then, they have no video call button and aren't suggested for group video calls. Names still show.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MYSUDO)

    execute {
        LookUpAtStartFingerprint.method.addInstructions(0, "return-void")

        // The contact list and a contact's page only use what earlier calls and messages found out.
        LookUpForListFingerprint.method.addInstructions(
            0,
            """
                iget-object p0, p0, $LOOKUPS->a:$SAVED_LOOKUPS
                invoke-virtual { p0, p1 }, $SAVED_LOOKUPS->a(Lq54;)Ljava/lang/Object;
                move-result-object p0
                return-object p0
            """,
        )
        LookUpForPageFingerprint.method.apply {
            val index = indexOf("The lookup on a contact's page") { it.calls(CONTACTS) }
            val lookup = getInstruction<FiveRegisterInstruction>(index)
            val contacts = lookup.registerC
            replaceInstruction(
                index,
                "invoke-virtual { v$contacts, v${lookup.registerD}, v${lookup.registerE} }, $SAVED_LOOKUPS->" +
                    "b(Ljava/util/List;Lkotlin/coroutines/jvm/internal/ContinuationImpl;)Ljava/lang/Object;",
            )
            addInstructions(
                index,
                """
                    iget-object v$contacts, v$contacts, $CONTACTS->d:$LOOKUPS
                    iget-object v$contacts, v$contacts, $LOOKUPS->a:$SAVED_LOOKUPS
                """,
            )
        }

        // The app hides MySudo handles (@name) that weren't looked up. Only MySudo has them, so there's nothing to ask.
        ContactMethodFingerprint.method.apply {
            addInstructions(
                0,
                """
                    sget-object t0, $STATUS->UNKNOWN:$STATUS
                    if-ne p11, t0, :start
                    sget-object t0, $METHOD_KIND->HANDLE:$METHOD_KIND
                    if-ne p4, t0, :start
                    const-string t0, "Sudo"
                    invoke-virtual { t0, p7 }, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
                    move-result t0
                    if-eqz t0, :start
                    sget-object p11, $STATUS->ENCRYPTED:$STATUS
                """,
                ExternalLabel("start", getInstruction(0)),
            )
        }
        LookUpForPageFingerprint.method.apply {
            // The last pair that's made: a contact method and whether it's in MySudo's network.
            val index = instructions.indexOfLast {
                it.opcode == Opcode.NEW_INSTANCE && it.getReference<TypeReference>()?.type == "Lkotlin/Pair;"
            } + 1
            val pair = getInstruction<FiveRegisterInstruction>(index)
            addInstructions(
                index,
                """
                    invoke-static { v${pair.registerD} }, $IS_MYSUDO_HANDLE
                    move-result t0
                    if-eqz t0, :pair
                    sget-object v${pair.registerE}, $NETWORK_STATUS->IN_NETWORK:$NETWORK_STATUS
                """,
                ExternalLabel("pair", getInstruction(index)),
            )
        }
        ContactButtonsFingerprint.method.apply {
            // "Is it a MySudo handle?" is followed by "was it found?". The second question goes.
            val index = indexOf("The buttons for MySudo handles") {
                it.getReference<MethodReference>()?.toString() == IS_MYSUDO_HANDLE
            } + 3
            if (getInstruction(index).opcode != Opcode.IF_EQZ) {
                throw PatchException("The buttons for MySudo handles have changed")
            }
            removeInstruction(index)
        }
    }
}

private fun Instruction.calls(type: String) = getReference<MethodReference>()?.definingClass == type

private fun MutableMethod.indexOf(what: String, predicate: (Instruction) -> Boolean): Int {
    val index = instructions.indexOfFirst(predicate)
    if (index < 0) throw PatchException("$what was not found")
    return index
}
