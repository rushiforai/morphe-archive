package app.template.patches.adguard

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.smali.ExternalLabel
import app.template.patches.shared.Constants.COMPATIBILITY_ADGUARD
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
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
 * task's entry to its own UpToDate tail, so no request is made and the app reports that it is
 * up to date. The tail (sget UpToDate; wrap it; return) sets every register it uses, so it is
 * a safe jump target. The APK download is only started from the UI after an Available result.
 */
@Suppress("unused")
val adGuardDisableUpdateCheckPatch = bytecodePatch(
    name = "Disable update check",
    description = "Stops the app checking for updates, so it never downloads the stock APK over the patched one.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_ADGUARD)

    execute {
        // Locate the sealed UpdateInfo cases by their toString literals with a
        // read-only scan: the fingerprint matchers (matchAll/.classDef) bind the
        // classes they resolve for mutation, so on a re-apply those classes would
        // be re-emitted into a different dex and byte-identical output breaks.
        // classDefBy/classDefForEach do not bind - they are used as-is below.
        fun toStringCaseClasses(literal: String): List<com.android.tools.smali.dexlib2.iface.ClassDef> =
            buildList {
                classDefForEach { cls ->
                    cls.methods.forEach { m ->
                        if (m.name != "toString" || m.returnType != "Ljava/lang/String;" ||
                            m.parameterTypes.isNotEmpty()
                        ) return@forEach
                        val impl = m.implementation ?: return@forEach
                        if (impl.instructions.any {
                                (it.opcode == Opcode.CONST_STRING || it.opcode == Opcode.CONST_STRING_JUMBO) &&
                                    ((it as ReferenceInstruction).reference as com.android.tools.smali.dexlib2.iface.reference.StringReference).string == literal
                            }
                        ) add(cls)
                    }
                }
            }

        val failedCases = toStringCaseClasses("FailedToCheckForUpdates")
        val failed = failedCases.singleOrNull() ?: throw PatchException(
            "Disable update check: expected one FailedToCheckForUpdates case, found ${failedCases.map { it.type }}",
        )
        val updateInfo = failed.superclass
            ?: throw PatchException("Disable update check: ${failed.type} has no superclass")
        // The TV build has a second, unrelated "UpToDate" toString; the superclass
        // check keeps only the UpdateInfo case of it.
        val upToDateClasses = toStringCaseClasses("UpToDate")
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

        fun reads(field: com.android.tools.smali.dexlib2.iface.Field, insn: Instruction) =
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

        // Read-only pass first: everything up to the idempotency guard must stay
        // read-only, or a re-apply rewrites bound classes and the output dex changes.
        val readOnlyTask = classDefBy(taskClass).methods.single {
            it.name + it.parameterTypes.joinToString("", "(", ")") + it.returnType == taskSignature
        }
        val readOnlyInsns = readOnlyTask.implementation?.instructions?.toList()
            ?: throw PatchException("Disable update check: $taskClass->$taskSignature has no body")

        // The tail: the single read of the UpToDate singleton. It must be straight-line
        // up to its return and only use registers it writes itself, so jumping there is safe.
        val tailIndex = readOnlyInsns.withIndex().filter { reads(upToDateField, it.value) }
            .singleOrNull()?.index
            ?: throw PatchException(
                "Disable update check: expected one UpToDate read in $taskClass->$taskSignature, " +
                    "found ${readOnlyInsns.count { reads(upToDateField, it) }}",
            )
        val after = readOnlyInsns.drop(tailIndex)
        val end = after.indexOfFirst { it.opcode == Opcode.RETURN_OBJECT }
        // Opcode.name is the dex mnemonic ("if-eqz", "goto"), all lowercase.
        if (end < 0 || after.take(end).any {
                it.opcode.name.startsWith("if-") || it.opcode.name.startsWith("goto")
            }
        ) {
            throw PatchException("Disable update check: the UpToDate tail of $taskClass->$taskSignature is not straight-line")
        }

        // Idempotency: on a re-apply our goto already sits at the entry and targets
        // the tail - return without mutating anything (dexlib2 appends, it does not
        // replace, so a second insert would stack a second jump). codeOffset counts
        // code units from the goto itself; the tail ordinal is converted to units
        // the same way the assembler does before comparing.
        val first = readOnlyInsns.first()
        if (first.opcode.name.startsWith("goto") && first is OffsetInstruction) {
            var units = 0
            val targetOrdinal = readOnlyInsns.indexOfFirst { ins ->
                val start = units
                units += ins.codeUnits
                start == first.codeOffset
            }
            if (targetOrdinal == tailIndex) return@execute
        }

        val task = mutableClassDefBy(taskClass).methods.single {
            it.name + it.parameterTypes.joinToString("", "(", ")") + it.returnType == taskSignature
        }
        task.addInstructionsWithLabels(
            0,
            "goto :up_to_date",
            ExternalLabel("up_to_date", task.getInstruction(tailIndex)),
        )
    }
}
