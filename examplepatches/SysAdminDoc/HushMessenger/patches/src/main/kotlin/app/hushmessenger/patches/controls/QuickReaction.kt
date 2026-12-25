package app.hushmessenger.patches.controls

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

/**
 * #329: Hide the quick reaction button. With the message box empty, the button at its end is the chat's quick reaction,
 * and a tap sends it. Messenger builds that button from one class of static builders (LX/9VQ on 591), each making one
 * Litho piece and nothing else making them:
 *
 *     LX/9VR    the like, or the chat's own emoji (its class holds "AnimateHotLikeShortcut", the hold-to-grow animation)
 *     LX/9y9    the same with a timed send
 *     LX/Awu    a sticker the chat uses as its quick reaction
 *
 * Every composer Messenger has asks those builders for the button: the classic one (LX/9Uc) and the plugin ones the
 * composer picks per chat (LX/Z8c, LX/Z8Z, LX/Z8b). So the hook asks the extension at the start of each piece's render,
 * and a yes renders nothing, which Litho draws as nothing, with nothing to tap:
 *
 *     invoke-static {}, QuickReaction;->hidden()Z
 *     move-result v0
 *     if-eqz v0, :stock
 *     const/4 v0, 0x0
 *     return-object v0
 *
 * Send, the mic and the Meta AI Talk button come from other pieces and stay.
 */
internal const val QUICK_REACTION = "quick_reaction"

internal const val QUICK_REACTION_HELPER = "Lapp/hushmessenger/extension/QuickReaction;->hidden()Z"
internal const val HOT_LIKE_MARK = "AnimateHotLikeShortcut"

/** The like's own class, before its name is known: the one whose code starts the hold-to-grow animation. */
internal val hotLikeMarks = MethodCheck(loadsString(HOT_LIKE_MARK))

/** A Litho piece's one render: an instance method named render taking the context and returning the component type. */
private fun ClassDef.render(): Method? = methods.filter {
    it.name == "render" && !AccessFlags.STATIC.isSet(it.accessFlags) && it.parameterTypes.size == 1 && it.returnType.startsWith("L")
}.singleOrNull()

private fun Method.makes(type: String) = implementation?.instructions?.any {
    it.opcode == Opcode.NEW_INSTANCE && ((it as ReferenceInstruction).reference as TypeReference).type == type
} == true

/**
 * The render of each quick reaction piece: the like's class, then every other class the like's builder class makes from
 * a static method, a Litho piece like it (same superclass, one render of the same shape). Nothing outside the builder
 * class may make any of them, and the like's class must be one of them, or nothing is taken.
 */
internal fun findQuickReaction(classes: Iterable<ClassDef>): List<Method> {
    val byType = classes.classesByType()
    val like = hotLikeMarks.methods(classes).map { it.definingClass }.distinct().singleOrNull()?.let(byType::get) ?: return emptyList()
    val likeRender = like.render() ?: return emptyList()
    val builders = codeReferrers(classes, types = listOf(like.type)).filter { (_, method) ->
        AccessFlags.STATIC.isSet(method.accessFlags) && method.returnType == like.type && method.makes(like.type)
    }.map { it.first }.distinct().singleOrNull() ?: return emptyList()
    val pieces = builders.methods.filter { AccessFlags.STATIC.isSet(it.accessFlags) }.mapNotNull { builder ->
        byType[builder.returnType]?.takeIf { piece ->
            piece.superclass == like.superclass && builder.makes(piece.type) &&
                piece.render()?.let { it.parameterTypes.map(CharSequence::toString) == likeRender.parameterTypes.map(CharSequence::toString) &&
                    it.returnType == likeRender.returnType } == true
        }
    }.distinctBy { it.type }.sortedBy { if (it.type == like.type) 0 else 1 }
    if (pieces.none { it.type == like.type }) return emptyList()
    val madeElsewhere = codeReferrers(classes, types = pieces.map { it.type }).any { (cls, method) ->
        cls.type != builders.type && pieces.any { method.makes(it.type) }
    }
    return if (madeElsewhere) emptyList() else pieces.map { it.render()!! }
}

/** A render with a local for the answer and nothing branching back to its start. */
internal fun MutableMethod.validateQuickReaction() {
    if (AccessFlags.STATIC.isSet(accessFlags) || name != "render" || parameterTypes.size != 1 || !returnType.startsWith("L")) {
        throw PatchException("Messenger controls: the quick reaction piece ${hookId()} changed its shape")
    }
    validateScratch()
    if (0 in jumpTargets()) throw PatchException("Messenger controls: a branch lands on the start of the quick reaction piece ${hookId()}")
}

/** Asks the extension first; a yes renders nothing in the button's place. */
internal fun MutableMethod.injectQuickReaction() {
    validateQuickReaction()
    addInstructionsWithLabels(0, """
        invoke-static {}, $QUICK_REACTION_HELPER
        move-result v0
        if-eqz v0, :stock
        const/4 v0, 0x0
        return-object v0
    """.trimIndent(), ExternalLabel("stock", getInstruction(0)))
}
