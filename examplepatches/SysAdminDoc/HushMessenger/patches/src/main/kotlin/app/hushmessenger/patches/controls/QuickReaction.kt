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
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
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
 *
 * #439: three of those composers (LX/9Uc, LX/Z8c, LX/Z8b on 591) can also put the like or the timed like inside a
 * round button (LX/MnX on 591, profile 500), which draws its own circle behind whatever it holds and is used for other
 * buttons too. Chat bar buttons in the + menu turns that on, so the like went but its dark circle stayed beside the
 * message box. A second hook, quick_reaction_ring, starts that button's render by reading the piece it holds (the field
 * its constructor keeps its first parameter in) and, only when that's one of the quick reaction pieces, asks the same
 * question; a yes renders nothing, circle and all. Any other child draws as before:
 *
 *     move-object/from16 v0, p0
 *     iget-object v0, v0, LX/MnX;->A02:LX/1HM;
 *     instance-of v1, v0, LX/9VR;      (one check per piece, the last one skipping to :stock on a no)
 *     if-nez v1, :piece
 *     ...
 *     :piece
 *     invoke-static {}, QuickReaction;->hidden()Z
 *     move-result v0
 *     if-eqz v0, :stock
 *     const/4 v0, 0x0
 *     return-object v0
 */
internal const val QUICK_REACTION = "quick_reaction"
internal const val QUICK_REACTION_RING = "quick_reaction_ring"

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
internal fun findQuickReaction(classes: Iterable<ClassDef>): List<Method> =
    quickReactionPieces(classes)?.second?.map { it.render()!! } ?: emptyList()

/** The like's builder class and the pieces [findQuickReaction] takes, the like first, or null when it takes none. */
private fun quickReactionPieces(classes: Iterable<ClassDef>): Pair<ClassDef, List<ClassDef>>? {
    val byType = classes.classesByType()
    val like = hotLikeMarks.methods(classes).map { it.definingClass }.distinct().singleOrNull()?.let(byType::get) ?: return null
    val likeRender = like.render() ?: return null
    val builders = codeReferrers(classes, types = listOf(like.type)).filter { (_, method) ->
        AccessFlags.STATIC.isSet(method.accessFlags) && method.returnType == like.type && method.makes(like.type)
    }.map { it.first }.distinct().singleOrNull() ?: return null
    val pieces = builders.methods.filter { AccessFlags.STATIC.isSet(it.accessFlags) }.mapNotNull { builder ->
        byType[builder.returnType]?.takeIf { piece ->
            piece.superclass == like.superclass && builder.makes(piece.type) &&
                piece.render()?.let { it.parameterTypes.map(CharSequence::toString) == likeRender.parameterTypes.map(CharSequence::toString) &&
                    it.returnType == likeRender.returnType } == true
        }
    }.distinctBy { it.type }.sortedBy { if (it.type == like.type) 0 else 1 }
    if (pieces.none { it.type == like.type }) return null
    val madeElsewhere = codeReferrers(classes, types = pieces.map { it.type }).any { (cls, method) ->
        cls.type != builders.type && pieces.any { method.makes(it.type) }
    }
    return if (madeElsewhere) null else builders to pieces
}

private val RING_GOTOS = setOf(Opcode.GOTO, Opcode.GOTO_16, Opcode.GOTO_32)
private val RING_ENDS = setOf(Opcode.RETURN_VOID, Opcode.RETURN, Opcode.RETURN_WIDE, Opcode.RETURN_OBJECT, Opcode.THROW)

/**
 * The constructors this method hands a quick reaction piece to right after a builder of [builders] makes one: from each
 * such call, on through every goto (a conditional branch is read as falling through), the first `<init>` whose first
 * argument is the call's result, unless the result is returned, thrown past or written over first.
 */
private fun Method.ringsAround(builders: String, pieces: Set<String>): List<MethodReference> {
    val code = implementation?.instructions?.toList() ?: return emptyList()
    return code.indices.mapNotNull { call ->
        val built = (code[call] as? ReferenceInstruction)?.reference as? MethodReference
        if (code[call].opcode != Opcode.INVOKE_STATIC && code[call].opcode != Opcode.INVOKE_STATIC_RANGE) return@mapNotNull null
        if (built?.definingClass != builders || built.returnType !in pieces) return@mapNotNull null
        val piece = code.getOrNull(call + 1)?.takeIf { it.opcode == Opcode.MOVE_RESULT_OBJECT }
            ?.let { (it as OneRegisterInstruction).registerA } ?: return@mapNotNull null
        var at = call + 2
        val seen = mutableSetOf<Int>()
        while (at in code.indices && seen.add(at)) {
            val instruction = code[at]
            if (instruction.opcode in RING_GOTOS) {
                at = code.branchTarget(at)
                continue
            }
            if (instruction.opcode == Opcode.INVOKE_DIRECT || instruction.opcode == Opcode.INVOKE_DIRECT_RANGE) {
                val init = (instruction as ReferenceInstruction).reference as MethodReference
                if (init.name == "<init>" && instruction.invokeArgs().getOrNull(1) == piece) return@mapNotNull init
            }
            if (instruction.opcode in RING_ENDS || instruction.writesRegister(piece)) return@mapNotNull null
            at++
        }
        null
    }
}

/** The one instance field of its own class a constructor keeps its first parameter in, a field of that parameter's type. */
private fun Method.storedFirstParameter(): FieldReference? {
    val type = parameterTypes.firstOrNull()?.toString()?.takeIf { it.startsWith("L") } ?: return null
    val code = implementation?.instructions?.toList() ?: return null
    val first = parameterRegister(1)
    if (code.any { it.writesRegister(first) }) return null
    val field = code.filter { it.opcode == Opcode.IPUT_OBJECT && (it as TwoRegisterInstruction).registerA == first }
        .map { (it as ReferenceInstruction).reference as FieldReference }.singleOrNull() ?: return null
    return field.takeIf { it.definingClass == definingClass && it.type == type }
}

/** The one field of its own class, of the type it returns, that a render reads: the piece a round button draws around. */
internal fun Method.ringChild(): FieldReference? = implementation?.instructions?.toList()
    ?.filter { it.opcode == Opcode.IGET_OBJECT }
    ?.map { (it as ReferenceInstruction).reference as FieldReference }
    ?.filter { it.definingClass == definingClass && it.type == returnType }
    ?.distinctBy { it.toString() }?.singleOrNull()

/**
 * #439: the round button a composer draws a quick reaction piece in. Every render that asks the pieces' builders for
 * one is read from the call on, and the class each hands the piece to as its constructor's first argument must be one
 * class across all of them (591: LX/MnX on profile 500, from LX/9Uc, LX/Z8c and LX/Z8b; the sticker and the inline
 * composer's timed like go out bare). It must be a Litho piece like the like (same superclass, one render of the same
 * shape), its constructor must keep that argument in one field of its own of the argument's type, and its render must
 * read exactly that field. Anything else: no hook.
 */
internal fun findQuickReactionRing(classes: Iterable<ClassDef>): List<Method> {
    val (builders, pieces) = quickReactionPieces(classes) ?: return emptyList()
    val like = pieces.first()
    val likeRender = like.render()!!
    val pieceTypes = pieces.map { it.type }.toSet()
    val calls = builders.methods.filter { AccessFlags.STATIC.isSet(it.accessFlags) && it.returnType in pieceTypes }.map { it.hookId() }
    val init = codeReferrers(classes, methods = calls).flatMap { (_, method) -> method.ringsAround(builders.type, pieceTypes) }
        .distinctBy { it.toString() }.singleOrNull() ?: return emptyList()
    val ring = classes.classesByType()[init.definingClass] ?: return emptyList()
    val render = ring.render() ?: return emptyList()
    if (ring.superclass != like.superclass || render.returnType != likeRender.returnType ||
        render.parameterTypes.map(CharSequence::toString) != likeRender.parameterTypes.map(CharSequence::toString)) return emptyList()
    val constructor = ring.methods.singleOrNull {
        it.name == "<init>" && it.parameterTypes.map(CharSequence::toString) == init.parameterTypes.map(CharSequence::toString)
    } ?: return emptyList()
    val child = constructor.storedFirstParameter() ?: return emptyList()
    if (ring.fields.none { it.name == child.name && it.type == child.type && !AccessFlags.STATIC.isSet(it.accessFlags) }) return emptyList()
    return if (render.ringChild()?.toString() == child.toString()) listOf(render) else emptyList()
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

/** A render that reads its one held piece, with two locals for the checks, nothing branching back to its start and no try at it. */
internal fun MutableMethod.validateQuickReactionRing() {
    if (AccessFlags.STATIC.isSet(accessFlags) || name != "render" || parameterTypes.size != 1 || !returnType.startsWith("L")) {
        throw PatchException("Messenger controls: the quick reaction's round button ${hookId()} changed its shape")
    }
    if (parameterRegister(0) < 2) throw PatchException("Messenger controls: no two local registers in ${hookId()}")
    ringChild() ?: throw PatchException("Messenger controls: the quick reaction's round button ${hookId()} no longer reads one piece")
    if (0 in jumpTargets() || implementation!!.tryBlocks.any { it.startCodeAddress == 0 }) {
        throw PatchException("Messenger controls: a branch or a try lands on the start of the quick reaction's round button ${hookId()}")
    }
}

/**
 * Holding one of [pieces] (the quick reaction pieces' classes), the button asks the extension first and a yes renders
 * nothing, circle included. Holding anything else, it goes straight on to its first stock instruction.
 */
internal fun MutableMethod.injectQuickReactionRing(pieces: List<String>) {
    validateQuickReactionRing()
    val types = pieces.distinct()
    if (types.isEmpty() || types.any { !it.startsWith("L") || !it.endsWith(";") }) {
        throw PatchException("Messenger controls: the quick reaction pieces for the round button ${hookId()} weren't found")
    }
    val checks = types.flatMapIndexed { i, type ->
        listOf("instance-of v1, v0, $type", if (i == types.lastIndex) "if-eqz v1, :stock" else "if-nez v1, :piece")
    }
    addInstructionsWithLabels(0, (listOf(
        "move-object/from16 v0, v${parameterRegister(0)}",
        "iget-object v0, v0, ${ringChild()}",
    ) + checks + listOf(
        ":piece",
        "invoke-static {}, $QUICK_REACTION_HELPER",
        "move-result v0",
        "if-eqz v0, :stock",
        "const/4 v0, 0x0",
        "return-object v0",
    )).joinToString("\n"), ExternalLabel("stock", getInstruction(0)))
}
