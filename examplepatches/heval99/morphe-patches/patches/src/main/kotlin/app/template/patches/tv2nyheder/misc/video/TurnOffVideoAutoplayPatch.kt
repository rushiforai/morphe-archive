package app.template.patches.tv2nyheder.misc.video

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.template.patches.shared.Constants.COMPATIBILITY_TV2NYHEDER
import app.template.patches.shared.addInstructionChecked
import app.template.patches.shared.requireNoBranchTargetAt
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

/** Opcodes of the plain field-assigning constructor; anything else means the shape changed. */
private val CONSTRUCTOR_OPCODES = setOf(
    Opcode.INVOKE_VIRTUAL, Opcode.INVOKE_DIRECT, Opcode.IPUT_OBJECT, Opcode.IPUT_BOOLEAN, Opcode.RETURN_VOID,
)

/**
 * Every video player is set up from a PlayerConfiguration (three call sites in 2026.12.1, among them
 * the article video block, which passes !autoplayDisabled from the article data). The player view
 * model starts playback on its own only when isAutoPlay is set (or the user had it playing); with
 * isAutoPlay false it waits for the play/pause tap, the stock path for articles with autoplay
 * disabled.
 *
 * The constructor now stores isAutoPlay AND isFullScreen, so inline players wait for a tap while a
 * player opened in full screen still starts at once. A configuration that was not autoplaying stays
 * that way.
 */
@Suppress("unused")
val turnOffVideoAutoplayPatch = bytecodePatch(
    name = "Turn off video autoplay",
    description = "Videos wait for a tap instead of playing on their own.",
) {
    compatibleWith(COMPATIBILITY_TV2NYHEDER)

    execute {
        // 1. Field of each flag, from toString: its labels follow the constructor order, and the
        //    boolean fields are read in the same order.
        val toString = PlayerConfigurationClass.method
        val labels = toString.implementation!!.instructions.mapNotNull {
            ((it as? ReferenceInstruction)?.reference as? StringReference)?.string
        }.filter { it.startsWith(", is") }
        val booleans = toString.implementation!!.instructions
            .filter { it.opcode == Opcode.IGET_BOOLEAN }
            .map { (it as ReferenceInstruction).reference as FieldReference }
        if (labels.take(3) != PLAYER_CONFIGURATION_LABELS || booleans.size < 3) {
            throw PatchException(
                "Turn off video autoplay: PlayerConfiguration.toString changed (labels $labels, ${booleans.size} booleans)"
            )
        }
        val autoPlayField = booleans[1]
        val fullScreenField = booleans[2]

        // 2. The constructor stores each parameter straight into its field.
        val init = PlayerConfigurationConstructor.method
        val insns = init.implementation!!.instructions.toList()
        if (insns.any { it.opcode !in CONSTRUCTOR_OPCODES }) {
            throw PatchException("Turn off video autoplay: ${init.definingClass}-><init> is no longer a plain field copy")
        }
        fun storeOf(field: FieldReference) = insns.indexOfFirst {
            it.opcode == Opcode.IPUT_BOOLEAN && ((it as ReferenceInstruction).reference as FieldReference).let { f ->
                f.name == field.name && f.definingClass == field.definingClass
            }
        }.also { if (it < 0) throw PatchException("Turn off video autoplay: constructor never stores ${field.name}") }
        val autoPlayStore = storeOf(autoPlayField)
        val autoPlay = (insns[autoPlayStore] as TwoRegisterInstruction).registerA
        val fullScreen = (insns[storeOf(fullScreenField)] as TwoRegisterInstruction).registerA

        // 3. isAutoPlay &= isFullScreen, right before it is stored (straight-line code, so the
        //    isFullScreen parameter register still holds the argument).
        init.requireNoBranchTargetAt(autoPlayStore, "Turn off video autoplay")
        init.addInstructionChecked(autoPlayStore, "and-int/2addr v$autoPlay, v$fullScreen")
    }
}
