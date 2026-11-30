package app.hushmessenger.patches.controls

import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

/**
 * D#265: Hide games in calls. Messenger calls its in-call games "coplay", and one check decides whether the call you're
 * in offers them. The call menu's Games button asks it before it shows, the shared experiences page asks it before it
 * puts the games in, and the list of activities a call can start asks it before it adds COPLAY. The switch answers no
 * there, so a call has no games to pick from, and everything else in the call stays as it was.
 */
internal const val HIDE_CALL_GAMES = "hide_call_games"

private const val GAMES_CALL_MODEL = "Lcom/facebook/rsys/call/gen/CallModel;"

/** The capability the gate asks the call model about: the call can carry games. */
private const val GAMES_CAPABILITY = 0x71L

/** The two MobileConfig flags the gate reads before a call may show games, by their fixed parameter ids. */
private val GAMES_FLAGS = setOf(0x8101ee000114c7L, 0x8101ee000c14c8L)

/**
 * The games gate, as every 588 build writes it:
 *
 *     sget-object v0, CallModel->CONVERTER
 *     invoke-virtual {v1, v0}, Holder->get(Converter)Object       (the current call's model)
 *     check-cast v1, CallModel
 *     const/16 v0, 0x71
 *     invoke-static {v1, v0}, Caps->has(CallModel, I)Z
 *     ...
 *     const-wide v0, 0x8101ee000114c7    (and 0x8101ee000c14c8 on the other branch)
 *
 * An instance method with no parameters that answers yes or no, reading the call model's converter, asking the model
 * for capability 0x71 and reading both flags. Its sibling on the same class (the games disclaimer) reads neither flag.
 */
internal fun Method.callGamesGate(): Boolean {
    if (AccessFlags.STATIC.isSet(accessFlags) || returnType != "Z" || parameterTypes.isNotEmpty()) return false
    val code = implementation?.instructions?.toList() ?: return false
    var converter = false
    var capability = false
    val flags = mutableSetOf<Long>()
    for ((at, instruction) in code.withIndex()) {
        when (instruction.opcode) {
            Opcode.SGET_OBJECT -> {
                val field = (instruction as ReferenceInstruction).reference as? FieldReference
                if (field?.definingClass == GAMES_CALL_MODEL && field.name == "CONVERTER") converter = true
            }
            Opcode.INVOKE_STATIC -> {
                val call = (instruction as ReferenceInstruction).reference as? MethodReference ?: continue
                if (call.returnType != "Z" || call.parameterTypes.map { it.toString() } != listOf(GAMES_CALL_MODEL, "I")) continue
                val asked = (instruction as? FiveRegisterInstruction)?.takeIf { it.registerCount == 2 }?.registerD ?: continue
                // The capability is loaded into the call's second register just before it.
                val loaded = code.subList(maxOf(0, at - 3), at).lastOrNull { (it as? OneRegisterInstruction)?.registerA == asked }
                if (loaded != null && loaded.opcode in GAMES_LITERALS && (loaded as NarrowLiteralInstruction).wideLiteral == GAMES_CAPABILITY) capability = true
            }
            Opcode.CONST_WIDE, Opcode.CONST_WIDE_16, Opcode.CONST_WIDE_32, Opcode.CONST_WIDE_HIGH16 ->
                flags.add((instruction as WideLiteralInstruction).wideLiteral)
            else -> Unit
        }
    }
    return converter && capability && flags.containsAll(GAMES_FLAGS)
}

private val GAMES_LITERALS = setOf(Opcode.CONST_4, Opcode.CONST_16, Opcode.CONST)

/** Every method shaped like the games gate. Exactly one on each supported build (ControlProfiles.kt). */
internal fun findCallGames(classes: Iterable<ClassDef>): List<Method> =
    classes.flatMap { cls -> cls.methods.filter { it.callGamesGate() } }
