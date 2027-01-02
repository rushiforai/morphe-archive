package me.toidicakhia.patches.locket.history

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.*
import app.morphe.patcher.util.matchSingle
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import me.toidicakhia.patches.locket.LocketCategories
import me.toidicakhia.patches.locket.LocketMainApplicationOnCreateFingerprint
import me.toidicakhia.patches.locket.extra.locketExtraMenuPatch
import me.toidicakhia.patches.locket.locketSettingsInitPatch
import me.toidicakhia.patches.shared.Constants.LOCKET_COMPATIBILITY

private const val BRIDGE = "Lme/toidicakhia/extension/locket/displaytime/PostCaptureTimeBridge;"
private const val SETTINGS = "Lme/toidicakhia/extension/locket/displaytime/PostCaptureTimeSettings;"
private const val GET_CAPTURE = "Lhm7;->e()Ljava/time/Instant;"
internal const val HISTORY_FORMATTER =
    "Lsfa;->J(Ljava/time/Instant;Ljava/time/Instant;Lso6;)Ljava/lang/String;"
internal const val HISTORY_CONTENT = "Lel7;->invoke(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;"
private const val HISTORY_CARD = "Lgl7;->c(Lhm7;ZZZFFFFLhn7;Ljava/time/Instant;Ljava/lang/String;" +
    "Lwt1;ZZLbn6;Lkotlin/jvm/functions/Function0;Lkotlin/jvm/functions/Function0;" +
    "Lkotlin/jvm/functions/Function0;Lkotlin/jvm/functions/Function1;Lkotlin/jvm/functions/Function0;" +
    "Lkotlin/jvm/functions/Function0;Lkotlin/jvm/functions/Function0;Lkotlin/jvm/functions/Function0;" +
    "Lvpb;Ldc3;Lso6;I)V"

/** Local History presentation only: no server model, persisted timestamp, clock or upload mutation. */
@Suppress("unused")
val locketPostCaptureTimeDisplayPatch = patch(
    name = "Post capture-time display",
    description = "Independent default-OFF past/future epoch editor and local preview for the " +
        "selected History post's capture-time text. Changes only el7's formatter capture argument.",
    default = false,
) {
    compatibleWith(LOCKET_COMPATIBILITY)
    category(LocketCategories.HISTORY)
    dependsOn(locketSettingsInitPatch, locketExtraMenuPatch)
    extendWith("extensions/extension.mpe")

    execute {
        LocketMainApplicationOnCreateFingerprint.matchSingle().method.addInstructions(1, """
            invoke-static {p0}, $SETTINGS->initialize(Landroid/content/Context;)V
            invoke-static {}, $SETTINGS->markPatchApplied()V
        """.trimIndent())
        validateNativeCaptureModel(classDefBy("Lhm7;"))
        val card = classDefBy("Lgl7;").methods.single { it.toString() == HISTORY_CARD }
        val constructor = "Lel7;-><init>(ZLhm7;Ljava/time/Instant;Ldc3;ZLhn7;Ljava/lang/String;Lwt1;)V"
        if (card.instructions.none {
                (it as? ReferenceInstruction)?.reference?.toString() == constructor
            }) throw PatchException("History card must construct el7, with its immutable hm7")
        patchHistoryByline(mutableClassDefBy("Lel7;").methods.single { it.toString() == HISTORY_CONTENT })
        // Settings are hosted only in Locket Extra; no extra native Privacy row is injected.
    }
}

internal fun validateNativeCaptureModel(model: ClassDef) {
    val epoch = model.fields.singleOrNull { it.name == "e" && it.type == "J" }
        ?: throw PatchException("Expected native immutable hm7.e capture epoch seconds")
    if (!AccessFlags.FINAL.isSet(epoch.accessFlags)) {
        throw PatchException("Native hm7.e must be a final persisted epoch")
    }
    val capture = model.methods.singleOrNull { it.toString() == GET_CAPTURE }
        ?: throw PatchException("Expected native hm7.e() fresh Instant accessor")
    val accessor = capture.implementation?.instructions
        ?: throw PatchException("Expected implementation of native hm7.e()")
    val readsEpoch = accessor.any {
        it.opcode == Opcode.IGET_WIDE && (it as? ReferenceInstruction)?.reference?.toString() == "Lhm7;->e:J"
    }
    val constructsInstant = accessor.any {
        if (it.opcode != Opcode.INVOKE_STATIC && it.opcode != Opcode.INVOKE_STATIC_RANGE) return@any false
        when ((it as? ReferenceInstruction)?.reference?.toString()) {
            "Ljava/time/Instant;->ofEpochSecond(J)Ljava/time/Instant;",
            "Ljava/time/Instant;->ofEpochSecond(JJ)Ljava/time/Instant;" -> true
            else -> false
        }
    }
    if (!readsEpoch || !constructsInstant) {
        throw PatchException("Native hm7.e() must construct an Instant from its epoch")
    }
}

/** Exact 2.6.2 formatter inputs: fresh capture v4, live reference v7 and composer v9 stay intact. */
internal fun historyFormatterIndex(method: MutableMethod): Int {
    val instructions = method.instructions.toList()
    val formatter = instructions.indices.singleOrNull {
        (instructions[it] as? ReferenceInstruction)?.reference?.toString() == HISTORY_FORMATTER
    } ?: throw PatchException("Expected one final history-byline capture formatter")
    val getter = instructions.indexOfFirst {
        (it as? ReferenceInstruction)?.reference?.toString() == GET_CAPTURE
    }
    if (getter < 0 || getter >= formatter || instructions[getter + 1].opcode != Opcode.MOVE_RESULT_OBJECT) {
        throw PatchException("Expected native capture Instant and result before the byline formatter")
    }
    val capture = (instructions[getter + 1] as OneRegisterInstruction).registerA
    val call = instructions[formatter] as? FiveRegisterInstruction
        ?: throw PatchException("Expected the three native formatter arguments")
    if (capture != 4 || call.registerC != capture || call.registerD != 7 || call.registerE != 9) {
        throw PatchException("Unexpected native v4 / v7 / v9 formatter arguments")
    }
    val result = if ((instructions[formatter + 1] as? ReferenceInstruction)?.reference?.toString() ==
        DETAILED_HISTORY_FORMATTER) formatter + 2 else formatter + 1
    if ((instructions[result] as? OneRegisterInstruction)?.registerA != capture ||
        instructions[result].opcode != Opcode.MOVE_RESULT_OBJECT) {
        throw PatchException("Expected final byline text in the native result register")
    }
    return formatter
}

internal fun patchHistoryByline(method: MutableMethod) {
    val formatter = historyFormatterIndex(method)
    // All inputs still come from the native accesses. The bridge observes Compose's revision
    // while the call is evaluated, and returns only the local display Instant.
    method.addInstructions(formatter, """
        invoke-static {v9, v4}, $BRIDGE->captureTimeWithRevision(Ljava/lang/Object;Ljava/lang/Object;)Ljava/time/Instant;
        move-result-object v4
    """.trimIndent())
}
