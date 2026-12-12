package semicoloncolonel.mobilestream.patches.viki.misc

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import semicoloncolonel.mobilestream.patches.shared.misc.AUTO_SKIP_DESCRIPTION
import semicoloncolonel.mobilestream.patches.shared.misc.AUTO_SKIP_TITLE
import semicoloncolonel.mobilestream.patches.shared.misc.invokeArgumentRegister
import semicoloncolonel.mobilestream.patches.shared.misc.setAutoSkipOptions
import semicoloncolonel.mobilestream.patches.viki.shared.Constants

// Viki 26.24.0. The player's SkipMarkerViewModel keeps its screen state in a
// UiState ("UiState(activeSkipMarker="), whose first field is the active skip
// marker (a Stream.Properties.SkipMarker labeled skip_intro or skip_recap).
// The player screen builds the Skip button's onClick as a function reference
// to the view model's onSkip() ("onSkip", "onSkip()V"), which seeks past the
// marker and logs the tap.
//
// The patch hands that function reference to VikiAutoSkip when it is built,
// and every new UiState's marker to VikiAutoSkip, which runs onSkip() for an
// intro or recap the user chose.

private const val EXTENSION = "Lsemicoloncolonel/mobilestream/extension/viki/misc/VikiAutoSkip;"
private const val SKIP_MARKER = "Lcom/viki/library/beans/Stream\$Properties\$SkipMarker;"

internal object SkipUiStateToStringFingerprint : Fingerprint(
    name = "toString",
    returnType = "Ljava/lang/String;",
    strings = listOf("UiState(activeSkipMarker="),
)

internal object OnSkipReferenceFingerprint : Fingerprint(
    strings = listOf("onSkip", "onSkip()V"),
)

@Suppress("unused")
val autoSkipPatch = bytecodePatch(
    name = AUTO_SKIP_TITLE,
    description = AUTO_SKIP_DESCRIPTION,
    default = false,
) {
    category("Playback")
    compatibleWith(Constants.PLAYER_FEATURES_COMPATIBILITY)

    extendWith("extensions/extension.mpe")

    val intros by booleanOption(
        key = "skipIntros",
        default = true,
        title = "Skip intros",
        description = "Presses Skip Intro.",
        required = true,
    )
    val recaps by booleanOption(
        key = "skipRecaps",
        default = true,
        title = "Skip recaps",
        description = "Presses Skip Recap.",
        required = true,
    )

    execute {
        setAutoSkipOptions(intros, recaps)

        // 1. Every new UiState reports its marker.
        val uiState = SkipUiStateToStringFingerprint.classDef.type
        val constructors = mutableClassDefBy(uiState).methods.filter { method ->
            method.name == "<init>" && method.parameterTypes.firstOrNull()?.toString() == SKIP_MARKER
        }
        if (constructors.size != 1) throw PatchException("Viki skip UiState constructor not found")
        constructors.single().addInstruction(
            0,
            "invoke-static/range { p1 .. p1 }, $EXTENSION->onState(Ljava/lang/Object;)V",
        )

        // 2. The onSkip function reference, right after it is built.
        val method = OnSkipReferenceFingerprint.method
        val instructions = method.instructions.toList()
        val signature = instructions.indexOfFirst {
            it.opcode == Opcode.CONST_STRING &&
                ((it as ReferenceInstruction).reference as StringReference).string == "onSkip()V"
        }
        val init = (signature + 1 until instructions.size).firstOrNull { index ->
            instructions[index].opcode in setOf(Opcode.INVOKE_DIRECT, Opcode.INVOKE_DIRECT_RANGE) &&
                ((instructions[index] as ReferenceInstruction).reference as MethodReference).name == "<init>"
        } ?: throw PatchException("Viki onSkip function reference not found")
        val function = invokeArgumentRegister(instructions[init], 0)
        method.addInstruction(
            init + 1,
            "invoke-static/range { v$function .. v$function }, $EXTENSION->setOnSkip(Ljava/lang/Object;)V",
        )
    }
}
