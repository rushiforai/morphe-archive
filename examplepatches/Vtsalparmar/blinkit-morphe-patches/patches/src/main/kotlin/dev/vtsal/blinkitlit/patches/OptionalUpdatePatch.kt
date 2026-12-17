package dev.vtsal.blinkitlit.patches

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

private const val UPDATE = "Lcom/blinkit/app/update/nonplaystore/e;"
private const val TYPE = "Lcom/blinkit/app/update/core/constants/AppUpdateType;"
private object OptionalSheetAllowed : Fingerprint(
    definingClass = UPDATE, name = "d0",
    parameters = listOf("Lcom/blinkit/app/update/core/configuration/OptionalUpdateConfiguration;",
        "Lcom/blinkit/app/update/core/configuration/MandatoryUpdateConfiguration;", TYPE),
    returnType = "Z"
)

@Suppress("unused")
val disableOptionalUpdateReminders = patch(
    name = "Disable optional update reminders (Lit)",
    description = "Hides optional update reminders. Required updates are unaffected.",
    default = true
) {
    compatibleWith(Compatibility(
        name = "Blinkit Lit", packageName = "com.grofers.customerapp.lit",
        apkFileType = ApkFileType.APK, appIconColor = 0xF8CB46,
        targets = listOf(AppTarget(version = "18.45.1",
            versionCodes = mapOf(SupportedAbi.ARM64_V8A to 280180451), isExperimental = false))
    ))
    execute {
        document("AndroidManifest.xml").use { markInstalled(it, "optional_update") }
        val method = OptionalSheetAllowed.method
        check(method.accessFlags == 9 && method.implementation?.registerCount == 4)
        val code = checkNotNull(method.implementation).instructions.toList()
        val optional = (code[0] as ReferenceInstruction).reference as FieldReference
        check(code[0].opcode == Opcode.SGET_OBJECT && optional.definingClass == TYPE &&
            optional.name == "OPTIONAL" && code[1].opcode == Opcode.IF_NE)
        method.addInstructions(0, """
            sget-object v0, $TYPE->OPTIONAL:$TYPE
            if-ne p2, v0, :stock_update
            const/4 v0, 0x0
            return v0
            :stock_update
            nop
        """.trimIndent())
    }
}
