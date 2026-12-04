package app.d0nj.patches.niagara

import app.d0nj.patches.niagara.Constants.COMPATIBILITY_NIAGARA
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.iface.ClassDef

@Suppress("unused")
val unlockProPatch = bytecodePatch(
    name = "Unlock Pro",
    description = "Unlocks Pro features and skips the trial prompt. Account sync " +
        "and Stripe checkout still need a real purchase.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_NIAGARA)

    execute {
        val flagsClassDef = AccountRecordFingerprint.method.parameterTypes
            .mapNotNull { classDefByOrNull(it.toString()) }
            .firstOrNull(::isAccountFlags)
            ?: throw PatchException("Account flags class is not present in the APK")

        val flagsClass = mutableClassDefBy(flagsClassDef)
        val constructor = flagsClass.methods
            .single { it.name == "<init>" && it.parameterTypes == listOf("Z", "Z", "Z") }

        constructor.addInstructions(
            0,
            """
                const/4 p1, 0x1
                const/4 p2, 0x1
            """.trimIndent(),
        )
    }
}

private fun isAccountFlags(classDef: ClassDef): Boolean {
    val fields = classDef.fields
    return fields.count() == 3 &&
        fields.all { it.type == "Z" } &&
        classDef.methods.any { it.name == "equals" } &&
        classDef.methods.any {
            it.name == "<init>" && it.parameterTypes == listOf("Z", "Z", "Z")
        }
}
