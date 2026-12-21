package dev.filmcraft.patches.neofilm.settings

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.util.getFreeRegisterProvider
import app.morphe.patcher.util.registersUsed
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import dev.filmcraft.patches.neofilm.shared.setFilmCraftConfigString

/**
 * Hooks NeoFilm's automatic update-check coroutine so the user-selectable
 * "Remind once per version" setting suppresses repeat optional update prompts
 * after "Later" is tapped, while preserving immediate/required Play Core flows
 * and in-progress/downloaded update notifications.
 */
internal fun installUpdateReminder() {
    val prefix = "Lcom/zerodev/neofilm/data/update/"
    val available = mutableClassDefBy("${prefix}AvailableAppUpdate;")
    val play = mutableClassDefBy(available.methods.single { it.name == "getPlayUpdateInfo" }.returnType)
    val intent = "Landroid/app/PendingIntent;"
    val ctor = play.methods.single {
        it.name == "<init>" && it.parameterTypes == listOf("I", "I", "I", "J", "J", intent, intent, intent, intent)
    }
    val init = ctor.implementation!!
    val receiver = init.registerCount - 12 // this, 3 ints, 2 longs, 4 references
    fun field(param: Int, type: String): String = init.instructions.mapNotNull {
        val ref = (it as? ReferenceInstruction)?.reference as? FieldReference
        if (it is TwoRegisterInstruction &&
            it.opcode in setOf(Opcode.IPUT, Opcode.IPUT_OBJECT) &&
            it.registerA == receiver + param &&
            it.registerB == receiver &&
            ref?.definingClass == play.type &&
            ref.type == type
        ) {
            ref.name
        } else {
            null
        }
    }.single()
    setFilmCraftConfigString("updateAvailabilityField", field(2, "I"))
    setFilmCraftConfigString("updateStatusField", field(3, "I"))
    setFilmCraftConfigString("flexibleIntentField", field(9, intent))
    setFilmCraftConfigString("updateStartedField", play.instanceFields.single { it.type == "Z" }.name)

    val coroutine = mutableClassDefBy("${prefix}AppUpdateService\$checkForUpdatesIfNeeded\$1;")
    val method = coroutine.methods.single { it.name == "invokeSuspend" && it.parameterTypes == listOf("Ljava/lang/Object;") }
    val code = method.implementation!!.instructions.toList()
    val key = code.indices.single {
        val ref = (code[it] as? ReferenceInstruction)?.reference as? MethodReference
        ref?.definingClass == available.type && ref.name == "getDismissKey"
    }
    val snooze = code.indices.single { (code[it] as? WideLiteralInstruction)?.wideLiteral == 86_400_000L }
    val equal = code[key + 2].registersUsed
    require(
        code[key - 1].opcode == Opcode.IF_NEZ &&
            code[key + 1].opcode == Opcode.MOVE_RESULT_OBJECT &&
            equal.size == 2 &&
            equal[1] == (code[key + 1] as OneRegisterInstruction).registerA &&
            code[key + 4].opcode == Opcode.IF_EQZ &&
            key < snooze &&
            code[snooze + 1].opcode == Opcode.CMP_LONG &&
            code[snooze + 2].opcode == Opcode.IF_GEZ &&
            ((code[snooze + 3] as ReferenceInstruction).reference as MethodReference).name == "access\$get_isChecking\$p"
    )
    val update = code[key].registersUsed.single()
    val saved = equal[0]
    val tmp = method.getFreeRegisterProvider(key, 1, saved, update).getFreeRegister4Bit()
    require(update < 16 && saved < 16)
    method.addInstructionsWithLabels(
        key,
        """
            invoke-static {v$update, v$saved}, Ldev/filmcraft/extension/neofilm/UpdateReminder;->skip(Ljava/lang/Object;Ljava/lang/String;)Z
            move-result v$tmp
            if-nez v$tmp, :dismissed
        """,
        ExternalLabel("dismissed", method.getInstruction(snooze + 3))
    )
}
