package app.bensonheimer.patches.fully

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

private const val ACTIVITY = "Lde/ozerov/fully/FullyActivity;"
private const val BUNDLE = "Landroid/os/Bundle;"
private const val STRING = "Ljava/lang/String;"

private fun plusRead(owner: String, methodName: String, result: String, vararg args: String) =
    Fingerprint(
        definingClass = owner,
        name = methodName,
        parameters = args.toList(),
        returnType = result,
        filters = listOf(fieldAccess("Lz62;", "a0", "Z", Opcode.SGET_BOOLEAN))
    )

private fun deviceInfo(owner: String, methodName: String) = Fingerprint(
    definingClass = owner,
    name = methodName,
    parameters = emptyList(),
    filters = listOf(
        methodCall(definingClass = ACTIVITY, name = "C", parameters = emptyList(), returnType = BUNDLE),
        opcode(Opcode.MOVE_RESULT_OBJECT, MatchAfterImmediately())
    )
)

@Suppress("unused")
val plusPatch = patch(
    name = "Local PLUS",
    description = "Use PLUS mode locally, hide the trial watermark and PIN hint, and report PLUS to local integrations. Does not grant cloud access.",
    default = true
) {
    compatibleWith(fully)

    execute {
        // Resolve every consumer before editing. Leave the actual license state alone:
        // CloudService, volume registration and activation callbacks also read it.
        val reads = listOf(
            plusRead("Lsi;", "w", "V"), // In-app and system overlay
            plusRead("Lh81;", "E", "V"),
            plusRead("Ll24;", "E", "V"),
            plusRead("Lde/ozerov/fully/PinInputActivity;", "onCreate", "V", BUNDLE),
            plusRead(ACTIVITY, "onCreate", "V", BUNDLE), // Default PIN warning
            plusRead("Lmy2;", "isLicensed", "Z"), // FullyLicense JavaScript bridge
            plusRead("Lcl2;", "c", STRING), // Remote Admin status page
            plusRead("Lz3;", "F", STRING, ACTIVITY) // Device report
        ).map { it.match() }

        // FullyActivity.C also supplies CloudService. Only update the copies
        // returned to Remote Admin and the configured MQTT integration.
        val reports = listOf(
            deviceInfo("Lcl2;", "d"),
            deviceInfo("Lcl2;", "r"),
            deviceInfo("Lju2;", "c")
        ).map { it.match() }

        for (read in reads) {
            val load = read.instructionMatches.single()
            val register = load.getInstruction<OneRegisterInstruction>().registerA
            read.method.replaceInstruction(load.index, "const/16 v$register, 0x1")
        }
        for (report in reports) {
            val result = report.instructionMatches.last()
            val bundle = result.getInstruction<OneRegisterInstruction>().registerA
            report.method.addInstructions(
                result.index + 1,
                """
                    const-string t0, "isLicensed"
                    const/4 t1, 0x1
                    invoke-virtual {v$bundle, t0, t1}, Landroid/os/BaseBundle;->putBoolean(Ljava/lang/String;Z)V
                """
            )
        }
    }
}
