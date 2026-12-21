package app.template.patches.truecaller.misc.announce

import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resource.resourceId
import app.template.patches.shared.hevalcontrols.HevalFeature
import app.template.patches.shared.hevalcontrols.addHevalValueHelper
import app.template.patches.shared.hevalcontrols.featurePatch
import app.template.patches.shared.hevalcontrols.filterThroughHevalHelper
import app.template.patches.truecaller.controls.TruecallerControlsCategory
import app.template.patches.truecaller.controls.truecallerControls
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val FEATURE = "truecaller.plain_caller_announcement"

// "Incoming call from %1$s identified by True caller" in 55 languages.
private const val BRANDED_SENTENCE = "incoming_call_announcement_prefix"

// "Call from %s" in the same 55 languages, Truecaller's own push notification title.
private const val PLAIN_SENTENCE = "VisiblePushCallerIdTitle"

// A Heval Controls feature: while it is on, Announce caller ID formats the caller's name into
// Truecaller's plain "Call from <name>" sentence instead of the branded one, in the same speech
// language; while it is off the sentence is stock. A custom announcement text the user typed is
// used as before either way. Read on every announcement, so no restart is needed.
@Suppress("unused")
val plainCallerAnnouncementPatch = truecallerControls.featurePatch(
    HevalFeature(
        id = FEATURE,
        name = "Plain caller announcement",
        description = "Announce caller ID says \"Call from <name>\" without mentioning Truecaller.",
        category = TruecallerControlsCategory.CALL_SCREEN,
        default = false,
    ),
    default = true,
) {
    val branded = resourceId(ResourceType.STRING, BRANDED_SENTENCE).toInt()
    val plain = resourceId(ResourceType.STRING, PLAIN_SENTENCE).toInt()

    val speak = AnnounceCallerIdSpeakFingerprint.method
    val label = "${speak.definingClass}->${speak.name}"
    val instructions = speak.instructions.toList()

    // 1. The one getString(int, Object[]) call; its id register is loaded from an int field of the
    // announcer right before it (no branch in between that could load another id).
    val calls = instructions.indices.filter { index ->
        val call = (instructions[index] as? ReferenceInstruction)?.reference as? MethodReference
        instructions[index].opcode == Opcode.INVOKE_VIRTUAL && call?.definingClass == "Landroid/content/Context;" &&
            call.name == "getString" && call.parameterTypes.map(CharSequence::toString) == listOf("I", "[Ljava/lang/Object;")
    }
    val getString = calls.singleOrNull() ?: throw PatchException("$label calls getString(int, Object[]) ${calls.size} times, expected once")
    val idRegister = (instructions[getString] as FiveRegisterInstruction).registerD
    val idLoad = (getString - 1 downTo 0).firstOrNull { index ->
        (instructions[index] as? OneRegisterInstruction)?.registerA == idRegister && instructions[index].opcode.setsRegister()
    } ?: throw PatchException("$label: nothing loads the getString id v$idRegister")
    val idField = (instructions[idLoad] as? ReferenceInstruction)?.reference as? FieldReference
    if (instructions[idLoad].opcode != Opcode.IGET || idField?.definingClass != speak.definingClass || idField.type != "I") {
        throw PatchException("$label: the getString id comes from ${instructions[idLoad].opcode} $idField, expected an int field of the announcer")
    }
    if ((idLoad + 1..getString).any { instructions[it].location.labels.isNotEmpty() }) {
        throw PatchException("$label: a branch lands between the id load and getString")
    }

    // 2. That field holds the branded sentence: the announcer's constructor stores
    // incoming_call_announcement_prefix into it.
    val announcer = mutableClassDefBy(speak.definingClass)
    val storesBranded = announcer.methods.filter { it.name == "<init>" }.any { constructor ->
        val body = constructor.implementation?.instructions?.toList() ?: return@any false
        body.indices.any { index ->
            val store = body.getOrNull(index + 1)
            (body[index] as? NarrowLiteralInstruction)?.narrowLiteral == branded &&
                store?.opcode == Opcode.IPUT && (store as ReferenceInstruction).reference == idField &&
                (store as TwoRegisterInstruction).registerA == (body[index] as OneRegisterInstruction).registerA
        }
    }
    if (!storesBranded) throw PatchException("${announcer.type} no longer stores string/$BRANDED_SENTENCE into $idField")

    // 3. Right before getString the id passes through a new (I)I helper that answers
    // string/VisiblePushCallerIdTitle while the feature is on and the stock id while it is off.
    val swap = announcer.addHevalValueHelper(FEATURE, "morphePlainCallerAnnouncement", "I") { v ->
        """
            const $v, $plain
            return $v
        """
    }
    speak.filterThroughHevalHelper(getString, idRegister, swap)
}
