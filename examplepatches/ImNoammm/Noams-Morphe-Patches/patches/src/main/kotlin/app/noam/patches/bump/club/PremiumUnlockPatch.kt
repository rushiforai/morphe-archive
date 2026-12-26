package app.noam.patches.bump.club

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.removeInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import app.noam.patches.bump.misc.settings.settingsPatch
import app.noam.patches.bump.shared.Constants
import app.noam.patches.bump.shared.Found
import app.noam.patches.bump.shared.code
import app.noam.patches.bump.shared.markFeature
import app.noam.patches.bump.shared.methodReference
import app.noam.patches.bump.shared.methodsWithString
import app.noam.patches.bump.shared.typeReference
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

/**
 * Some of the repository's methods take an entitlement id and, when the id isn't registered,
 * take a shortcut: a constant flowOf(false), built as a 5-instruction
 * sget-FALSE/new-instance/const/invoke-direct/return sequence. If [method] has that shape,
 * put the same 5 instructions but with sget-TRUE in front, for while the switch is on: every id
 * then reads as granted. With the switch off the method runs as Bump made it.
 */
private fun reportEntitledWhenOn(method: MutableMethod): Boolean {
    val code = method.code()
    val newInstanceIndex = code.indexOfFirst { it.opcode == Opcode.NEW_INSTANCE }
    if (newInstanceIndex < 1 || code[newInstanceIndex - 1].opcode != Opcode.SGET_OBJECT) return false
    val sgetIndex = newInstanceIndex - 1
    val literalIndex = newInstanceIndex + 1
    val invokeIndex = literalIndex + 1
    val returnIndex = invokeIndex + 1
    if (code.getOrNull(literalIndex)?.opcode != Opcode.CONST_16 ||
        code.getOrNull(invokeIndex)?.opcode != Opcode.INVOKE_DIRECT ||
        code.getOrNull(returnIndex)?.opcode != Opcode.RETURN_OBJECT
    ) {
        return false
    }
    val falseField = (code[sgetIndex] as ReferenceInstruction).reference as? FieldReference
    if (falseField?.name != "FALSE") return false

    val sgetReg = (code[sgetIndex] as OneRegisterInstruction).registerA
    val newInstanceReg = (code[newInstanceIndex] as OneRegisterInstruction).registerA
    val flowType = code[newInstanceIndex].typeReference ?: return false
    val literalReg = (code[literalIndex] as OneRegisterInstruction).registerA
    val literal = (code[literalIndex] as NarrowLiteralInstruction).narrowLiteral
    val flowCtor = code[invokeIndex].methodReference ?: return false
    val flowCtorSmali = "${flowCtor.definingClass}->${flowCtor.name}(${flowCtor.parameterTypes.joinToString("")})${flowCtor.returnType}"
    val returnReg = (code[returnIndex] as OneRegisterInstruction).registerA

    // The flag goes into the first local, which holds nothing yet. Only the way that returns touches the others.
    if (method.implementation!!.registerCount - method.parameterTypes.size - 1 < 1) return false
    method.addInstructionsWithLabels(
        0,
        """
        invoke-static { }, ${Constants.PREMIUM}->isEnabled()Z
        move-result v0
        if-eqz v0, :noam_as_it_was
        sget-object v$sgetReg, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;
        new-instance v$newInstanceReg, $flowType
        const/16 v$literalReg, $literal
        invoke-direct { v$newInstanceReg, v$sgetReg, v$literalReg }, $flowCtorSmali
        return-object v$returnReg
        """.trimIndent(),
        ExternalLabel("noam_as_it_was", method.getInstruction(0)),
    )
    return true
}

@Suppress("unused")
val premiumUnlockPatch = bytecodePatch(
    name = "Client side premium unlock",
    description = "Adds a switch in Noam's Patches. When it's on, Bump treats your account as Bump Club on the " +
        "client: premium UI unlocks and upsells disappear. The server still knows you are not subscribed.",
) {
    compatibleWith(Constants.COMPATIBILITY)

    dependsOn(settingsPatch)

    execute {
        markFeature("premium")

        // The obfuscated name of ClubState changes between builds, so find it by its toString instead.
        val clubState = methodsWithString("ClubState(isEntitled=").map(Found::type).distinct().singleOrNull()
            ?: throw PatchException("ClubState class not found")
        // isEntitled() is a 2-instruction getter (iget-boolean, return).
        // Replace its body with a call to Premium.isEntitled(this) so the switch overrides it.
        val clubStateClass = mutableClassDefBy(clubState)
        val getter = clubStateClass.methods.singleOrNull { it.name == "a" && it.returnType == "Z" && it.parameters.isEmpty() }
            ?: throw PatchException("ClubState.isEntitled() getter not found in $clubState")

        getter.removeInstructions(0, 2)
        getter.addInstructions(
            0,
            """
            invoke-static { p0 }, ${Constants.PREMIUM}->isEntitled(Ljava/lang/Object;)Z
            move-result p0
            return p0
            """.trimIndent(),
        )

        // Specific Club-gated switches (read receipts and the like) don't read ClubState at all.
        // They check a per-feature entitlement id against a small repository, which has more
        // than one method of this shape (one per kind of check). Find the repository by its
        // unique log message and patch every method in it that has the shape.
        val entitlementRepo = methodsWithString("Entitlement IDs must be unique").map(Found::type).distinct().singleOrNull()
            ?: throw PatchException("Entitlement repository class not found")
        val repoClass = mutableClassDefBy(entitlementRepo)
        val checkers = repoClass.methods.filter { it.code().any { insn -> insn.methodReference?.name == "containsKey" } }
        if (checkers.isEmpty()) throw PatchException("No entitlement checker methods found in $entitlementRepo")
        val patched = checkers.count { reportEntitledWhenOn(it) }
        if (patched == 0) throw PatchException("None of $entitlementRepo's entitlement checkers had the expected shape")
    }
}
