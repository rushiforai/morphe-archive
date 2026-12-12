package semicoloncolonel.mobilestream.patches.paramount.misc

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.Opcode
import semicoloncolonel.mobilestream.patches.paramount.shared.Constants

// The Paramount+ phone player shows Skip Intro and Skip Preview in one skip
// skin, CbsSkipSkinView, which keeps its name. When playback enters a
// skippable window, the player builds the button's state from the window's
// type, an enum with the values Intro and Preview, and a label, then shows
// the skin. A tap on the button reads that state and skips.
//
// The enum and the state class are R8-renamed (ihk and ghk in 17.5.0). The
// enum is found by its value names, and the state class by its only
// constructor, which takes the enum and the label. The patch calls the
// extension from the skin's setup method, so the extension can find the
// button, and from the end of the state constructor with the type. For an
// intro, the extension clicks the button once it is on screen.

private const val AUTO_SKIP = "Lsemicoloncolonel/mobilestream/extension/paramount/misc/ParamountAutoSkip;"

internal object SkipTypeEnumFingerprint : Fingerprint(
    name = "<clinit>",
    strings = listOf("Intro", "Preview"),
    custom = { _, classDef -> classDef.superclass == "Ljava/lang/Enum;" },
)

internal object SkipSkinSetupFingerprint : Fingerprint(
    definingClass = "Lcom/paramount/android/pplus/widgets/player/mobile/view/CbsSkipSkinView;",
    returnType = "V",
    custom = { method, _ -> method.name != "<init>" && method.parameterTypes.size == 3 },
)

@Suppress("unused")
val autoSkipIntroPatch = bytecodePatch(
    name = "Auto-skip intro (experimental)",
    description = "Automatically presses Skip Intro. Experimental and not yet confirmed on a device.",
    default = false,
) {
    category("Playback")
    compatibleWith(Constants.COMPATIBILITY, Constants.INTERNATIONAL_COMPATIBILITY)

    extendWith("extensions/extension.mpe")

    execute {
        SkipSkinSetupFingerprint.method.addInstruction(
            0,
            "invoke-static { p0 }, $AUTO_SKIP->onSkinBound(Landroid/view/View;)V",
        )

        val skipType = SkipTypeEnumFingerprint.classDef.type
        val stateTypes = mutableListOf<String>()
        classDefForEach { classDef ->
            val fields = classDef.fields.filter { field -> !field.accessFlags.let { it and 0x8 != 0 } }
            if (fields.map { it.type }.sorted() != listOf("Ljava/lang/String;", skipType).sorted()) return@classDefForEach
            if (classDef.methods.any { method ->
                    method.name == "<init>" &&
                        method.parameterTypes.map { it.toString() } == listOf(skipType, "Ljava/lang/String;")
                }
            ) {
                stateTypes += classDef.type
            }
        }
        val stateType = stateTypes.singleOrNull()
            ?: throw PatchException("Expected one skip state class, found ${stateTypes.size}")

        mutableClassDefBy(stateType).methods.first { method ->
            method.name == "<init>" &&
                method.parameterTypes.map { it.toString() } == listOf(skipType, "Ljava/lang/String;")
        }.apply {
            val returnIndex = implementation!!.instructions.indexOfLast { it.opcode == Opcode.RETURN_VOID }
            addInstruction(returnIndex, "invoke-static { p1 }, $AUTO_SKIP->onSkipState(Ljava/lang/Object;)V")
        }
    }
}
