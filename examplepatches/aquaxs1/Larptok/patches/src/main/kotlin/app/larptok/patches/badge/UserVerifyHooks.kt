package app.larptok.patches.badge

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

internal const val USER = "Lcom/ss/android/ugc/aweme/profile/model/User;"
private const val USER_VERIFY = "Lapp/larptok/extension/badge/UserVerify;"

/** User getter name, its return type, and the UserVerify hook of the same meaning. */
private val VERIFY_GETTERS = listOf(
    // A verified creator is one whose customVerify is set ("Verified account").
    Triple("getCustomVerify", "Ljava/lang/String;", "customVerify"),
)

/**
 * The User model's verification getters pass their value through UserVerify right before they
 * return, so a larp-verified account reads as verified wherever TikTok draws its name.
 */
internal fun BytecodePatchContext.hookUserVerify() {
    val user = mutableClassDefBy(USER)
    VERIFY_GETTERS.forEach { (name, type, hook) ->
        val method = user.methods.firstOrNull { it.name == name && it.parameterTypes.isEmpty() && it.returnType == type }
            ?: throw PatchException("Fake verified badge: User has no $name()$type.")
        val returnOpcode = if (type == "I") Opcode.RETURN else Opcode.RETURN_OBJECT
        val returns = method.implementation!!.instructions.withIndex().filter { it.value.opcode == returnOpcode }.map { it.index }
        if (returns.isEmpty() || method.implementation!!.registerCount > 15) {
            throw PatchException("Fake verified badge: User.$name() is not a plain getter.")
        }
        val move = if (type == "I") "move-result" else "move-result-object"
        for (index in returns.asReversed()) {
            val register = method.getInstruction<OneRegisterInstruction>(index).registerA
            method.addInstructions(
                index,
                """
                    invoke-static { v$register, p0 }, $USER_VERIFY->$hook(${type}Ljava/lang/Object;)$type
                    $move v$register
                """,
            )
        }
    }
}
