package app.larptok.patches.badge

import app.larptok.patches.shared.addInstructionsAtControlFlowLabel
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.getReference
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val BADGE = "Lapp/larptok/extension/badge/FakeVerifiedBadge;"
/** Another account's profile draws its badge next to the @username, from this protocol. */
private const val USERNAME_PROTOCOL = "Lcom/ss/android/ugc/profile/business/ur/platform/AccountUserNameProtocol;"
private const val TUX_TEXT_VIEW = "Lcom/bytedance/tux/input/TuxTextView;"

/** The @username render: hands its TuxTextView and the UserNameData to a static helper. */
private fun Method.drawsUsername() = implementation?.instructions?.any { instruction ->
    val call = instruction.getReference<MethodReference>()
    instruction.opcode in setOf(Opcode.INVOKE_STATIC, Opcode.INVOKE_STATIC_RANGE) && call != null &&
        call.parameterTypes.firstOrNull()?.toString() == TUX_TEXT_VIEW && call.parameterTypes.size >= 2
} == true

/**
 * The @username render tells FakeVerifiedBadge which profile it draws, and when it is done, so a
 * larp-verified account's @username line gets the badge right after TikTok has drawn it.
 * (A real badge there is a separate profile component, user_account_verify, that only the
 * server adds; the render layer is the place to add ours.)
 */
internal fun BytecodePatchContext.hookUsernameBadge() {
    val protocol = mutableClassDefBy(USERNAME_PROTOCOL)
    val renders = protocol.methods.filter { it.returnType == "Z" && it.parameterTypes.isEmpty() && it.drawsUsername() }
    if (renders.isEmpty()) throw PatchException("Fake verified badge: no @username render in $USERNAME_PROTOCOL.")
    renders.forEach { method ->
        val returns = method.implementation!!.instructions.withIndex()
            .filter { it.value.opcode == Opcode.RETURN }.map { it.index }
        for (index in returns.asReversed()) {
            method.addInstructionsAtControlFlowLabel(index, "invoke-static {}, $BADGE->endUsername()V")
        }
        method.addInstructions(0, "invoke-static/range { p0 .. p0 }, $BADGE->beginUsername(Ljava/lang/Object;)V")
    }

}
