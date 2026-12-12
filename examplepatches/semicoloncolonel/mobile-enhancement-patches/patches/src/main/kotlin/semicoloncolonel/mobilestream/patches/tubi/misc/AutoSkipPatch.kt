package semicoloncolonel.mobilestream.patches.tubi.misc

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.SwitchPayload
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import semicoloncolonel.mobilestream.patches.shared.misc.AUTO_SKIP_DESCRIPTION
import semicoloncolonel.mobilestream.patches.shared.misc.AUTO_SKIP_TITLE
import semicoloncolonel.mobilestream.patches.shared.misc.forEachMatchingMethod
import semicoloncolonel.mobilestream.patches.shared.misc.returnEarly
import semicoloncolonel.mobilestream.patches.shared.misc.setAutoSkipOptions
import semicoloncolonel.mobilestream.patches.tubi.shared.Constants

// Tubi 10.48.0 has two players, and each draws its own skip button from the
// server's credit cue points: kind 0 is the intro, 1 the recap, and 2 the
// early credits, which are left alone.
//
// The newer player (AndroidMobileVODPlayerFragment) binds the button through
// SkipIntroViewHolderInterface.a(scope, segment, onSkip). Every holder's bind
// method now hands its arguments to TubiAutoSkip, which runs onSkip, the
// callback the button runs.
//
// The older player (MobileControllerViewV2) shows the button from
// MobileSkipIntroHandler, whose show method posts the hide timer with
// Handler.postDelayed and takes the SkipIntroData ("SkipIntroData(cuePoint=").
// The button's tap goes through the layout binding's OnClickListener.Listener
// method, a switch on the clicked button's id; the skip case is the one that
// seeks with SeekType.SKIP_INTRO. The patch reads that id from the switch,
// gives TubiAutoSkip each new binding, and calls it from the show method.

private const val EXTENSION = "Lsemicoloncolonel/mobilestream/extension/tubi/misc/TubiAutoSkip;"
private const val VIEW_HOLDER = "Lcom/tubi/android/player/skipintro/SkipIntroViewHolderInterface;"
private const val CLICK_LISTENER = "Lcom/tubitv/generated/callback/OnClickListener\$Listener;"
private const val SKIP_INTRO_SEEK = "Lcom/tubitv/rpc/analytics/SeekEvent\$SeekType;"

internal object SkipIntroDataToStringFingerprint : Fingerprint(
    name = "toString",
    returnType = "Ljava/lang/String;",
    strings = listOf("SkipIntroData(cuePoint="),
)

internal object SkipButtonIdStubFingerprint : Fingerprint(
    definingClass = EXTENSION,
    name = "skipButtonId",
    returnType = "I",
)

private fun Method.readsSkipIntroSeek() = implementation?.instructions?.any { instruction ->
    instruction.opcode == Opcode.SGET_OBJECT &&
        ((instruction as ReferenceInstruction).reference as FieldReference).let {
            it.definingClass == SKIP_INTRO_SEEK && it.name == "SKIP_INTRO"
        }
} == true

// The case of a switch on the clicked id that holds the SKIP_INTRO seek: the
// last case target at or before it.
private fun skipCaseKey(method: Method): Int {
    val instructions = method.implementation!!.instructions.toList()
    val addresses = instructions.runningFold(0) { address, instruction -> address + instruction.codeUnits }
    val seek = instructions.indexOfFirst { instruction ->
        instruction.opcode == Opcode.SGET_OBJECT &&
            ((instruction as ReferenceInstruction).reference as FieldReference).name == "SKIP_INTRO"
    }
    val switch = instructions.indexOfFirst { it.opcode == Opcode.PACKED_SWITCH || it.opcode == Opcode.SPARSE_SWITCH }
    if (seek < 0 || switch < 0 || switch > seek) throw PatchException("Tubi skip button click case not found")
    val payloadAddress = addresses[switch] + (instructions[switch] as OffsetInstruction).codeOffset
    val payload = instructions[addresses.indexOf(payloadAddress)] as SwitchPayload
    return payload.switchElements
        .map { it.key to addresses[switch] + it.offset }
        .filter { (_, target) -> target <= addresses[seek] }
        .maxByOrNull { (_, target) -> target }
        ?.first
        ?: throw PatchException("Tubi skip button click case not found")
}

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

        // Newer player: every SkipIntroViewHolderInterface bind method.
        val holders = forEachMatchingMethod(
            classFilter = { VIEW_HOLDER in it.interfaces },
            methodFilter = { method ->
                method.parameterTypes.size == 3 &&
                    method.parameterTypes[0].toString() == "Lcom/tubi/android/player/core/player/PlayerHandlerScope;" &&
                    method.returnType == "V" && method.implementation != null
            },
        ) { method ->
            method.addInstruction(
                0,
                "invoke-static/range { p0 .. p3 }, $EXTENSION->onSkipOffered(" +
                    "Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)V",
            )
        }
        if (holders == 0) throw PatchException("Tubi skip view holders not found")

        // Older player: the binding, its skip case, and the show method.
        var key: Int? = null
        val bindings = forEachMatchingMethod(
            classFilter = { classDef ->
                CLICK_LISTENER in classDef.interfaces && classDef.methods.any { it.readsSkipIntroSeek() }
            },
            methodFilter = { it.name == "<init>" },
        ) { constructor ->
            if (key == null) {
                key = skipCaseKey(classDefBy(constructor.definingClass).methods.first { it.readsSkipIntroSeek() })
            }
            constructor.instructions.withIndex()
                .filter { it.value.opcode == Opcode.RETURN_VOID }
                .map { it.index }
                .asReversed()
                .forEach {
                    constructor.addInstruction(it, "invoke-static/range { p0 .. p0 }, $EXTENSION->setController(Ljava/lang/Object;)V")
                }
        }
        if (bindings == 0 || key == null) throw PatchException("Tubi controller binding not found")
        SkipButtonIdStubFingerprint.method.returnEarly("const v0, $key\nreturn v0")

        val skipData = SkipIntroDataToStringFingerprint.classDef.type
        val shows = forEachMatchingMethod(
            classFilter = { true },
            methodFilter = { method ->
                method.returnType == "V" && method.parameterTypes.map { it.toString() } == listOf(skipData) &&
                    method.implementation?.instructions?.any { instruction ->
                        ((instruction as? ReferenceInstruction)?.reference as? MethodReference)?.let {
                            it.definingClass == "Landroid/os/Handler;" && it.name == "postDelayed"
                        } == true
                    } == true
            },
        ) { method ->
            method.addInstruction(0, "invoke-static/range { p1 .. p1 }, $EXTENSION->onLegacySkipShown(Ljava/lang/Object;)V")
        }
        if (shows != 1) throw PatchException("Expected one Tubi skip button show method, found $shows")
    }
}
