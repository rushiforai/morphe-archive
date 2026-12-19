package app.template.patches.adguard.update

import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.smali.ExternalLabel
import app.template.patches.shared.Constants.COMPATIBILITY_ADGUARD
import app.template.patches.shared.Constants.COMPATIBILITY_ADGUARD_TV
import app.template.patches.shared.addInstructionsWithLabelsChecked
import app.template.patches.shared.isGoto
import app.template.patches.shared.isIf
import app.template.patches.shared.isSwitch
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

/**
 * AdGuard is not on Google Play and updates itself: ApplicationUpdateManager asks
 * mobile-api.adguard.org/api/2.0/checkupdate.html for the newest build, shows an update
 * notification and the in-app "Update" button, and downloads and installs the stock APK, which
 * replaces the patched app.
 *
 * Its update-check task (4.16.2 phone: i/d$k.invoke) is the only reader of the cached backend
 * answer and the only place that builds UpdateInfo.Available; it fetches the answer on demand
 * and then returns FailedToCheckForUpdates, UpToDate or Available. The patch jumps from the
 * task's entry to its own UpToDate tail, so no request is made and the app reports that it is up
 * to date. The tail (sget UpToDate; wrap it; return) sets every register it uses, so it is a safe
 * jump target. The APK download is only started from the UI after an Available result.
 */
@Suppress("unused")
val adGuardDisableUpdateCheckPatch = bytecodePatch(
    name = "Disable update check",
    description = "Stops the app from updating itself to the unpatched version.",
) {
    compatibleWith(COMPATIBILITY_ADGUARD, COMPATIBILITY_ADGUARD_TV)

    execute {
        val failed = FailedToCheckForUpdatesToString.classDef
        val updateInfo = failed.superclass
            ?: throw PatchException("Disable update check: ${failed.type} has no superclass")
        val upToDateClasses = UpToDateToString.matchAllOrNull().orEmpty()
            .map { it.classDef }
            .filter { it.superclass == updateInfo }
            .distinctBy { it.type }
        val upToDate = upToDateClasses.singleOrNull() ?: throw PatchException(
            "Disable update check: expected one UpToDate case of $updateInfo, found ${upToDateClasses.map { it.type }}",
        )

        fun instanceField(type: String) = classDefBy(type).fields
            .filter { it.type == type && AccessFlags.STATIC.isSet(it.accessFlags) }
            .singleOrNull()
            ?: throw PatchException("Disable update check: expected one INSTANCE field on $type")
        val failedField = instanceField(failed.type)
        val upToDateField = instanceField(upToDate.type)

        // The other UpdateInfo cases (Available).
        val cases = mutableSetOf<String>()
        classDefForEach { if (it.superclass == updateInfo) cases += it.type }
        val available = cases - failed.type - upToDate.type
        if (available.size != 1) {
            throw PatchException("Disable update check: expected three cases of $updateInfo, found $cases")
        }

        fun reads(field: com.android.tools.smali.dexlib2.iface.Field, insn: com.android.tools.smali.dexlib2.iface.instruction.Instruction) =
            insn.opcode == Opcode.SGET_OBJECT &&
                ((insn as ReferenceInstruction).reference as FieldReference).let {
                    it.definingClass == field.definingClass && it.name == field.name
                }

        // The task: reads both singletons and constructs Available.
        val tasks = mutableListOf<Pair<String, String>>()
        classDefForEach { classDef ->
            classDef.methods.forEach { method ->
                val insns = method.implementation?.instructions?.toList() ?: return@forEach
                if (method.name == "<clinit>") return@forEach
                val newsAvailable = insns.any {
                    it.opcode == Opcode.NEW_INSTANCE &&
                        ((it as ReferenceInstruction).reference as TypeReference).type in available
                }
                if (newsAvailable && insns.any { reads(failedField, it) } && insns.any { reads(upToDateField, it) }) {
                    tasks += classDef.type to method.name + method.parameterTypes.joinToString("", "(", ")") + method.returnType
                }
            }
        }
        val (taskClass, taskSignature) = tasks.singleOrNull() ?: throw PatchException(
            "Disable update check: expected one update-check task, found $tasks",
        )
        val task = mutableClassDefBy(taskClass).methods.single {
            it.name + it.parameterTypes.joinToString("", "(", ")") + it.returnType == taskSignature
        }

        val tail = task.instructions.withIndex().filter { reads(upToDateField, it.value) }
        val tailIndex = tail.singleOrNull()?.index ?: throw PatchException(
            "Disable update check: expected one UpToDate read in $taskClass->$taskSignature, found ${tail.size}",
        )
        // The tail must be straight-line up to its return (the smoke test also checks that it reads only
        // registers it writes itself, which makes it a valid jump target).
        val after = task.instructions.drop(tailIndex)
        val end = after.indexOfFirst { it.opcode == Opcode.RETURN_OBJECT }
        if (end < 0 || after.take(end).any { it.opcode.isIf || it.opcode.isGoto || it.opcode.isSwitch }) {
            throw PatchException("Disable update check: the UpToDate tail of $taskClass->$taskSignature is not straight-line")
        }

        task.addInstructionsWithLabelsChecked(
            0,
            "goto :up_to_date",
            ExternalLabel("up_to_date", task.getInstruction(tailIndex)),
        )
    }
}
