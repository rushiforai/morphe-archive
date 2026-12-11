package dev.vtsal.blinkit.patches

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.SupportedAbi
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.document
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

private const val UPDATE = "Lcom/blinkit/app/update/playstore/b;"
private const val TYPE = "Lcom/blinkit/app/update/core/constants/AppUpdateType;"
private object StartUpdate : Fingerprint(
    definingClass = UPDATE, name = "H0",
    parameters = listOf("Ljava/lang/Integer;", "Lcom/google/android/play/core/appupdate/a;"),
    returnType = "V"
)

@Suppress("unused")
val disableOptionalUpdateReminders = patch(
    name = "Disable optional update reminders",
    description = "Hides optional update reminders. Required updates are unaffected.",
    default = true
) {
    compatibleWith(Compatibility(
        name = "Blinkit", packageName = "com.grofers.customerapp",
        apkFileType = ApkFileType.APKM, appIconColor = 0xF8CB46,
        targets = listOf(AppTarget(version = "18.44.0",
            versionCodes = mapOf(SupportedAbi.ARM64_V8A to 280180440), isExperimental = false))
    ))
    execute {
        document("AndroidManifest.xml").use { markInstalled(it, "optional_update") }
        val m = StartUpdate.method
        check(m.accessFlags == 17 && m.implementation?.registerCount == 13)
        check(checkNotNull(m.implementation).instructions.any {
            val ref = (it as? ReferenceInstruction)?.reference as? FieldReference
            it.opcode == Opcode.IGET_OBJECT && ref?.definingClass == UPDATE && ref.name == "e" && ref.type == TYPE
        })
        m.addInstructions(0, """
            iget-object v0, p0, $UPDATE->e:$TYPE
            sget-object v1, $TYPE->OPTIONAL:$TYPE
            if-ne v0, v1, :original_update
            return-void
            :original_update
            nop
        """.trimIndent())
    }
}
