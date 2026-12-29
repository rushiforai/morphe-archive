package community.prism.vaporgram

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.literal
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction35c
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction22c

private val share = "L${PACKAGE.replace('.', '/')}/ui/activities/extra/ShareActivity;"
private val binding = "L${PACKAGE.replace('.', '/')}/databinding/ActivityShareBinding;"

private object RatingSchedule : Fingerprint(
    isStatic = false,
    parameters = listOf("Landroid/animation/Animator;"),
    returnType = "V",
    filters = listOf(
        fieldAccess(opcode = Opcode.IGET_OBJECT, definingClass = share, type = binding),
        string("isRated"),
        methodCall(smali = "Lcom/blankj/utilcode/util/SPUtils;->getBoolean(Ljava/lang/String;Z)Z"),
        fieldAccess(opcode = Opcode.IGET_OBJECT, definingClass = share, type = "Landroid/os/Handler;"),
        literal(500L),
        methodCall(smali = "Landroid/os/Handler;->postDelayed(Ljava/lang/Runnable;J)Z"),
        opcode(Opcode.RETURN_VOID, MatchAfterImmediately())
    )
)

internal val ratingHook = patch {
    dependsOn(prismExtension)
    execute {
        val match = RatingSchedule.matchAll(1..1).single()
        val post = match.instructionMatches[5].index
        val code = checkNotNull(match.method.implementation).instructions
        check(post + 2 == code.size)
        val handler = code[match.instructionMatches[3].index] as Instruction22c
        val call = code[post] as Instruction35c
        check(call.registerCount == 4 && handler.registerA == call.registerC)
        val registers = listOf(handler.registerB, call.registerC, call.registerD, call.registerE,
            call.registerF).joinToString { "v$it" }
        match.method.replaceInstruction(post,
            "invoke-static {$registers}, $PRISM->schedule(Landroid/content/Context;Landroid/os/Handler;Ljava/lang/Runnable;J)Z")
    }
}

@Suppress("unused")
val hideRating = patch(
    name = "Remove automatic rating popup",
    description = "Keep the share screen open without scheduling the rating request.",
    default = true
) {
    compatibleWith(vaporgram)
    dependsOn(ratingHook)
    execute { setFallback("defaultRating", 1) }
}

private object ShareMessage : Fingerprint(
    name = "onResourceReady",
    isStatic = false,
    returnType = "Z",
    filters = listOf(
        fieldAccess(opcode = Opcode.IGET_OBJECT, definingClass = share, type = binding),
        fieldAccess(opcode = Opcode.IGET_OBJECT, definingClass = binding,
            type = "Landroid/widget/RelativeLayout;"),
        methodCall(smali = "Landroid/view/View;->setVisibility(I)V"),
        methodCall(smali = "Landroid/graphics/drawable/Drawable;->getIntrinsicWidth()I"),
        methodCall(smali = "Landroid/graphics/drawable/Drawable;->getIntrinsicHeight()I")
    )
)

internal val reminderHook = patch {
    dependsOn(prismExtension)
    execute {
        val match = ShareMessage.matchAll(1..1).single()
        val indexes = match.instructionMatches.map { it.index }
        check(indexes[2] == indexes[1] + 1 && indexes[3] == indexes[2] + 1)
        val code = checkNotNull(match.method.implementation).instructions
        val call = code[indexes[2]] as Instruction35c
        check(call.registerCount == 2)
        match.method.replaceInstruction(indexes[2],
            "invoke-static {v${call.registerC}, v${call.registerD}}, $PRISM->reminder(Landroid/view/View;I)V")
    }
}

@Suppress("unused")
val cleanShare = patch(
    name = "Hide share reminder",
    description = "Give the saved preview more space by hiding the yellow hashtag reminder.",
    default = false
) {
    compatibleWith(vaporgram)
    dependsOn(reminderHook)
    execute { setFallback("defaultReminder", 1) }
}
