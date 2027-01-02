package app.lowmist.patches.telegramx.reactions

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode

/**
 * Adds an animation to the view that is above everything else. The parameter is the animation.
 */
internal object AddReactionAnimationFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf("L"),
    filters = listOf(
        // Sets what to do when it ends.
        methodCall(opcode = Opcode.INVOKE_STATIC, returnType = "V"),
        fieldAccess(opcode = Opcode.IGET_OBJECT, type = "Ljava/util/ArrayList;", location = MatchAfterImmediately()),
        methodCall(smali = "Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z", location = MatchAfterImmediately()),
        methodCall(opcode = Opcode.INVOKE_VIRTUAL, returnType = "V", parameters = listOf()),
        methodCall(smali = "Landroid/view/View;->invalidate()V", location = MatchAfterImmediately())
    )
)
