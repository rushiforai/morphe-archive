package app.noam.patches.bump.stickers

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.noam.patches.bump.misc.settings.settingsPatch
import app.noam.patches.bump.shared.Constants
import app.noam.patches.bump.shared.coreCallWrapper
import app.noam.patches.bump.shared.Found
import app.noam.patches.bump.shared.code
import app.noam.patches.bump.shared.findMethods
import app.noam.patches.bump.shared.key
import app.noam.patches.bump.shared.markFeature
import app.noam.patches.bump.shared.methodReference
import app.noam.patches.bump.shared.mutable
import app.noam.patches.bump.shared.stringReference
import app.noam.patches.bump.shared.suspendCallsPatch
import app.noam.patches.bump.shared.typeReference
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

private const val FUNCTION1 = "Lkotlin/jvm/functions/Function1;"
private const val OBJECT = "Ljava/lang/Object;"

private val Instruction.fieldReference get() = (this as? ReferenceInstruction)?.reference as? FieldReference
private val Instruction.writtenRegister get() =
    if (opcode.setsRegister()) (this as? OneRegisterInstruction)?.registerA else null

@Suppress("unused")
val endlessStickersPatch = bytecodePatch(
    name = "Sticker bursts",
    description = "Adds a switch in Noam's Patches. When it's on, holding a sticker on a friend through a 3, 2, 1 " +
        "countdown and letting go asks how many to send, and Bump sends that many at once.",
) {
    compatibleWith(Constants.COMPATIBILITY)

    dependsOn(settingsPatch, suspendCallsPatch)

    execute {
        markFeature("stickerSpam")
        val spam = Constants.STICKER_SPAM

        fun typeWithToString(prefix: String) = findMethods { _, method, code ->
            method.name == "toString" && code.any { it.stringReference?.startsWith(prefix) == true }
        }.singleOrNull()?.type

        // The touch target of a sticker: SuperSendTouchTargetSpec(boundsInRoot, onStartPress, onEndPress, ...).
        val spec = typeWithToString("SuperSendTouchTargetSpec(") ?: throw PatchException("No sticker touch target found")
        val toString = classDefBy(spec).methods.single { it.name == "toString" }.code()
        fun fieldAfter(label: String): FieldReference {
            val at = toString.indexOfFirst { it.stringReference == label }
            if (at < 0) throw PatchException("No $label in $spec")
            return toString.drop(at).firstNotNullOfOrNull { if (it.opcode == Opcode.IGET_OBJECT) it.fieldReference else null }
                ?: throw PatchException("No field after $label")
        }
        val startField = fieldAfter(", onStartPress=")
        val endField = fieldAfter(", onEndPress=")
        if (startField.type != FUNCTION1 || endField.type != FUNCTION1) throw PatchException("Unexpected press fields")

        // Every finger that goes down in the sticker area gets a PointerState(currentTargetId, sessionStreamId, ...).
        val pointer = typeWithToString("PointerState(currentTargetId=") ?: throw PatchException("No sticker pointer state found")

        // Each place a press starts or ends calls one of the two through Function1.invoke. The extension
        // hands back the function to call: Bump's own, or one that does nothing. An end also passes the
        // pointer state whose movedBeyondTouchSlop flag Bump reads for the end's argument.
        var starts = 0
        var ends = 0
        findMethods { classDef, _, code ->
            classDef.type != spec && code.any { it.fieldReference == startField || it.fieldReference == endField }
        }.forEach { found ->
            val method = mutable(found)
            val code = method.code()
            val edits = mutableListOf<Pair<Int, String>>()
            code.forEachIndexed { index, instruction ->
                val ref = instruction.methodReference ?: return@forEachIndexed
                if (instruction.opcode != Opcode.INVOKE_INTERFACE || ref.definingClass != FUNCTION1 || ref.name != "invoke") return@forEachIndexed
                val call = instruction as FiveRegisterInstruction
                // Where the function register was last written, a few instructions back.
                val load = (index - 1 downTo maxOf(0, index - 8)).firstOrNull { code[it].writtenRegister == call.registerC }
                    ?.let { code[it] } ?: return@forEachIndexed
                val hook = when (load.fieldReference) {
                    startField -> "start".also { starts++ }
                    endField -> "end".also { ends++ }
                    else -> return@forEachIndexed
                }
                val function = call.registerC
                val argument = call.registerD
                if (function > 15 || argument > 15) throw PatchException("High registers at a press $hook")
                val registers = if (hook == "start") "v$function, v$argument" else {
                    val flag = (index - 1 downTo maxOf(0, index - 12)).firstOrNull {
                        code[it].opcode == Opcode.IGET_BOOLEAN && code[it].fieldReference?.definingClass == pointer
                    } ?: throw PatchException("No pointer state near a press end in ${found.type}")
                    val state = (code[flag] as TwoRegisterInstruction).registerB
                    if (state > 15 || (flag + 1 until index).any { code[it].writtenRegister == state }) {
                        throw PatchException("The pointer state isn't kept up to a press end in ${found.type}")
                    }
                    "v$function, v$argument, v$state"
                }
                val parameters = if (hook == "start") "$OBJECT$OBJECT" else "$OBJECT$OBJECT$OBJECT"
                edits += index to """
                    invoke-static { $registers }, $spam->$hook($parameters)$OBJECT
                    move-result-object v$function
                    check-cast v$function, $FUNCTION1
                """
            }
            edits.sortedByDescending { it.first }.forEach { (index, smali) -> method.addInstructions(index, smali) }
        }
        if (starts == 0 || ends == 0) throw PatchException("Found $starts press starts and $ends press ends")

        // A new pointer state tells the extension which stream id its press will carry.
        mutableClassDefBy(pointer).methods.single { it.name == "<init>" }.apply {
            val types = parameterTypes.map { it.toString() }
            if (types.size < 2 || types[0].length == 1 || types[1] != "J") throw PatchException("Unexpected $pointer constructor")
            // Right after the super call: later on Bump reuses p1 for a zero.
            val superCall = code().indexOfFirst {
                it.opcode == Opcode.INVOKE_DIRECT && it.methodReference?.name == "<init>"
            }.takeIf { it >= 0 } ?: throw PatchException("No super call in $pointer constructor")
            addInstructions(superCall + 1, "invoke-static/range { p0 .. p3 }, $spam->down($OBJECT${OBJECT}J)V")
        }

        // Each press start makes a send session and adds it to its screen's queue with addLast; the session is the
        // class with a volatile keep-going flag. The extension takes a locked session out of that queue.
        var queued = 0
        var sessionType: String? = null
        findMethods { _, _, code -> code.any { it.methodReference?.name == "addLast" } }.forEach { found ->
            val method = mutable(found)
            val code = method.code()
            val edits = mutableListOf<Pair<Int, String>>()
            code.forEachIndexed { index, instruction ->
                val ref = instruction.methodReference ?: return@forEachIndexed
                if (instruction.opcode != Opcode.INVOKE_VIRTUAL || ref.name != "addLast" ||
                    ref.parameterTypes.map { it.toString() } != listOf(OBJECT)) return@forEachIndexed
                val call = instruction as FiveRegisterInstruction
                val made = (index - 1 downTo maxOf(0, index - 12)).firstOrNull { code[it].writtenRegister == call.registerD }
                    ?.let { code[it] } ?: return@forEachIndexed
                if (made.opcode != Opcode.NEW_INSTANCE) return@forEachIndexed
                val type = made.typeReference ?: return@forEachIndexed
                val session = classDefByOrNull(type) ?: return@forEachIndexed
                val flag = session.fields.any { it.type == "Z" && AccessFlags.VOLATILE.isSet(it.accessFlags) && !AccessFlags.STATIC.isSet(it.accessFlags) }
                val ticks = session.methods.any { it.name == "<init>" && it.parameterTypes.any { p -> p.toString() == FUNCTION1 } }
                if (!flag || !ticks) return@forEachIndexed
                if (call.registerC > 15 || call.registerD > 15) throw PatchException("High registers at a session queue")
                edits += index to "invoke-static { v${call.registerC}, v${call.registerD} }, $spam->session($OBJECT$OBJECT)V"
                queued++
                if (sessionType != null && sessionType != type) throw PatchException("Two sticker session types")
                sessionType = type
            }
            edits.sortedByDescending { it.first }.forEach { (index, smali) -> method.addInstructions(index, smali) }
        }
        if (queued == 0) throw PatchException("No sticker session queues found")
        val session = sessionType!!

        // The core's per-sticker send, and the repository method that calls it.
        val coreSend = coreCallWrapper("mobile_api_power_action", "CorePowerActionInternal_power_action_session_send")
        val repositorySends = findMethods { _, _, code ->
            code.any { instruction ->
                instruction.methodReference?.let { ref ->
                    val sameMethod = ref.name + ref.parameterTypes.joinToString("", "(", ")") + ref.returnType == coreSend.key
                    sameMethod && instruction.opcode == Opcode.INVOKE_VIRTUAL && ref.definingClass == coreSend.type
                } == true
            }
        }.toSet()
        fun Instruction.isRepositorySend() = opcode == Opcode.INVOKE_VIRTUAL && methodReference?.let { ref ->
            Found(ref.definingClass, ref.name + ref.parameterTypes.joinToString("", "(", ")") + ref.returnType) in repositorySends
        } == true

        // Each sticker is one launched step of Bump's ticker: the session's per-sticker callback, then that send.
        // Where the step's state byte says it's just starting, the extension may skip the whole step (returning
        // ends it): while the box asking how many is open, and after that, when it sends the rest by itself. That
        // way the ticker only keeps the session open. Bump's step also plays a fly-off animation and, after each
        // sticker, writes to the core's store that one was sent: both one after the other, and once is enough.
        val steps = findMethods { _, _, code ->
            code.any { it.isRepositorySend() } && code.any { it.opcode == Opcode.CHECK_CAST && it.typeReference == session }
        }
        if (steps.size != 1) throw PatchException("Found ${steps.size} ticker steps")
        mutable(steps.single()).apply {
            val code = code()
            val call = code.indexOfFirst { it.isRepositorySend() }
            val send = code[call] as FiveRegisterInstruction
            // The answer goes into the register the step fills with the session id right before the send. Only that
            // one: its neighbor (the id is a long) still holds something the merged method reads on another way.
            val answer = send.registerD
            if ((call - 1 downTo maxOf(0, call - 6)).none { code[it].opcode == Opcode.IGET_WIDE && code[it].writtenRegister == answer }) {
                throw PatchException("No session id before the sticker send")
            }
            // The step is one case of a merged coroutine, so everything is looked for backwards from the
            // send: the callback, the state byte read before it, the check on it, and the session cast before that.
            val callback = (call - 1 downTo maxOf(0, call - 12)).firstOrNull {
                code[it].opcode == Opcode.INVOKE_INTERFACE && code[it].methodReference?.let { ref ->
                    ref.definingClass == "Lkotlin/jvm/functions/Function1;" && ref.name == "invoke"
                } == true
            } ?: throw PatchException("No per-sticker callback in the ticker step")
            val state = (callback - 1 downTo 0).firstOrNull { code[it].opcode == Opcode.IGET_BYTE } ?: throw PatchException("No ticker step state")
            val cast = (state - 1 downTo 0).firstOrNull { code[it].opcode == Opcode.CHECK_CAST && code[it].typeReference == session }
                ?: throw PatchException("No session in the ticker step")
            val sessionRegister = (code[cast] as OneRegisterInstruction).registerA
            val stateRegister = (code[state] as TwoRegisterInstruction).registerA
            val dispatch = (state + 1 until callback).firstOrNull {
                code[it].opcode == Opcode.IF_EQZ && (code[it] as OneRegisterInstruction).registerA == stateRegister
            } ?: throw PatchException("No start of the ticker step")
            if ((cast + 1 until dispatch).any { code[it].writtenRegister == sessionRegister }) {
                throw PatchException("The session isn't kept up to the ticker step")
            }
            if (maxOf(sessionRegister, answer, stateRegister) > 15) throw PatchException("High registers in the ticker step")
            // The step object holds the session's id; the send reads it from there.
            val id = (dispatch until call).lastOrNull { code[it].opcode == Opcode.IGET_WIDE && code[it].writtenRegister == answer }
                ?: throw PatchException("No session id in the ticker step")
            val step = (code[id] as TwoRegisterInstruction).registerB
            if (classDefBy(definingClass).fields.count { it.type == "J" && !AccessFlags.STATIC.isSet(it.accessFlags) } != 1 ||
                code[id].fieldReference?.definingClass != definingClass || step > 15 ||
                (dispatch until id).any { code[it].writtenRegister == step }) {
                throw PatchException("The ticker step isn't kept up to its session id")
            }
            // The extension learns what to send with: the repository.
            if ((dispatch until call).any { code[it].writtenRegister == sessionRegister } || send.registerC > 15) {
                throw PatchException("The session isn't kept up to the sticker send")
            }
            addInstructions(
                call,
                "invoke-static { v$sessionRegister, v${send.registerC} }, $spam->sending($OBJECT$OBJECT)V",
            )
            addInstructionsWithLabels(
                dispatch,
                """
                    if-nez v$stateRegister, :noam_keep
                    invoke-static { v$sessionRegister, v$step }, $spam->skip($OBJECT$OBJECT)Z
                    move-result v$answer
                    if-eqz v$answer, :noam_keep
                    return-object v$sessionRegister
                """,
                ExternalLabel("noam_keep", getInstruction(dispatch)),
            )
            // And the extension's own send is that same call.
            val ref = code[call].methodReference!!
            mutableClassDefBy(Constants.BRIDGE).methods.single { it.name == "send" }.addInstructions(
                0,
                """
                    check-cast p0, ${ref.definingClass}
                    check-cast p3, ${ref.parameterTypes.last()}
                    invoke-virtual { p0, p1, p2, p3 }, ${ref.definingClass}->${ref.name}(${ref.parameterTypes.joinToString("")})${ref.returnType}
                    move-result-object p0
                    return-object p0
                """,
            )
        }
    }
}
