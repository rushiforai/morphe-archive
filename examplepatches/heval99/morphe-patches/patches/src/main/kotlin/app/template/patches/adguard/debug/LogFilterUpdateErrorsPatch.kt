package app.template.patches.adguard.debug

import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.template.patches.shared.Constants.COMPATIBILITY_ADGUARD
import app.template.patches.shared.Constants.COMPATIBILITY_ADGUARD_TV
import app.template.patches.shared.addInstructionsAtControlFlowLabelChecked
import app.template.patches.shared.addInstructionsChecked
import app.template.patches.shared.requireNoBranchTargetAt
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

private const val EXTENSION = "Lapp/template/extension/adguard/FilterUpdateLog;"

/**
 * Issue #221: a filter update on AdGuard TV only shows "Error". The filter library's own error
 * messages go to FlmLogger, whose callback the app never sets, and the per-filter errors in the
 * update result (filter id, message, URL, HTTP error) are dropped by the app, so nothing is logged.
 * This opt-in diagnostic writes both to logcat under the tag "AdGuardFLM":
 *  1. FlmLogger.error(message, throwable) and FlmLogger.warn(message) pass their arguments to the
 *     extension first.
 *  2. The three FlmAdapterImpl update calls log a start line (with the requested filter ids for the
 *     by-ids calls) and pass the UpdateResult they return (null when the library call failed) to
 *     the extension right before each return. The start line proves the patch is in the app.
 * The calls read registers only (range form, so any register number fits) and change no behaviour.
 */
@Suppress("unused")
val adGuardLogFilterUpdateErrorsPatch = bytecodePatch(
    name = "Log filter update errors",
    description = "Writes AdGuard's filter update errors to the system log.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_ADGUARD, COMPATIBILITY_ADGUARD_TV)

    extendWith("extensions/adguard.mpe")

    execute {
        // 1. Library errors. The message and throwable are the first two parameters after `this`.
        FlmLoggerErrorFingerprint.method.apply {
            val message = if (AccessFlags.STATIC.isSet(accessFlags)) 0 else 1
            requireNoBranchTargetAt(0, "Log filter update errors")
            addInstructionsChecked(
                0,
                "invoke-static/range { p$message .. p${message + 1} }, " +
                    "$EXTENSION->error(Ljava/lang/String;Ljava/lang/Throwable;)V",
            )
        }

        // 1b. Library warnings (the message is the first parameter after `this`).
        FlmLoggerWarnFingerprint.method.apply {
            val message = if (AccessFlags.STATIC.isSet(accessFlags)) 0 else 1
            requireNoBranchTargetAt(0, "Log filter update errors")
            addInstructionsChecked(
                0,
                "invoke-static/range { p$message .. p$message }, $EXTENSION->warn(Ljava/lang/String;)V",
            )
        }

        // 2. Update results, at every return-object (last first, so earlier indexes stay valid),
        // then a start line at the top of each update call, so a log without it shows that the
        // patch is not in the installed app. The by-ids calls log the filter ids they were given.
        listOf(UpdateFiltersFingerprint, UpdateFiltersByIdsFingerprint, ForceUpdateFiltersByIdsFingerprint).forEach { fingerprint ->
            val method = fingerprint.method
            val byIds = method.parameterTypes.firstOrNull()?.toString() == "Ljava/util/List;"
            if (fingerprint !== UpdateFiltersFingerprint && !byIds) {
                throw PatchException("Log filter update errors: ${method.name} no longer takes the filter id list first")
            }
            val returns = method.instructions.withIndex().filter { it.value.opcode == Opcode.RETURN_OBJECT }
            if (returns.isEmpty()) {
                throw PatchException("Log filter update errors: ${method.definingClass}->${method.name} has no return-object")
            }
            returns.reversed().forEach { (index, instruction) ->
                val result = (instruction as OneRegisterInstruction).registerA
                method.addInstructionsAtControlFlowLabelChecked(
                    index,
                    "invoke-static/range { v$result .. v$result }, $EXTENSION->updateResult(Ljava/lang/Object;)V",
                )
            }
            // FlmAdapterImpl's update methods are virtual: p0 is `this`, p1 the id list.
            method.requireNoBranchTargetAt(0, "Log filter update errors")
            method.addInstructionsChecked(
                0,
                if (byIds) "invoke-static/range { p1 .. p1 }, $EXTENSION->updateStart(Ljava/util/List;)V"
                else "invoke-static { }, $EXTENSION->updateStart()V",
            )
        }
    }
}
