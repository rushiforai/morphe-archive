package app.voidcaller.patches.misc

import app.jigar.patches.universal.addMenuFlag
import app.jigar.patches.universal.menuPatch
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.voidcaller.patches.shared.Constants.COMPATIBILITY_VOIDCALLER
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

private val initializeLicenseCheckFingerprint = Fingerprint(
    definingClass = "Lcom/pairip/licensecheck/LicenseClient;",
    custom = { method, _ -> method.name == "initializeLicenseCheck" },
)

private val checkLicenseFingerprint = Fingerprint(
    definingClass = "Lcom/pairip/licensecheck/LicenseClient;",
    custom = { method, _ -> method.name == "checkLicense" },
)

private val performLocalInstallerCheckFingerprint = Fingerprint(
    definingClass = "Lcom/pairip/licensecheck/LicenseClient;",
    custom = { method, _ -> method.name == "performLocalInstallerCheck" },
)

private val showErrorDialogFingerprint = Fingerprint(
    definingClass = "Lcom/pairip/licensecheck/LicenseActivity;",
    custom = { method, _ -> method.name == "showErrorDialogAndCloseApp" || method.name == "showPaywallAndCloseApp" },
)

private val voidcallerPlayBypassFlag = resourcePatch {
    execute {
        document("AndroidManifest.xml").use { it.addMenuFlag("app.jigar.menu.vcplaybypass") }
    }
}

@Suppress("unused")
val bypassVoidcallerPlayCheckPatch = bytecodePatch(
    name = "Bypass Voidcaller Play check",
    description = "Neutralizes PairIP licensecheck (LicenseClient / LicenseActivity) and spoofs getInstallerPackageName to com.android.vending in Voidcaller classes.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_VOIDCALLER)
    dependsOn(menuPatch, voidcallerPlayBypassFlag)

    execute {
        // 1. Neutralize PairIP licensecheck methods.
        listOf(
            initializeLicenseCheckFingerprint,
            checkLicenseFingerprint,
            performLocalInstallerCheckFingerprint,
            showErrorDialogFingerprint,
        ).forEach { fp ->
            fp.methodOrNull?.let { method ->
                when (method.returnType) {
                    "V" -> method.addInstructions(0, "return-void")
                    "Z" -> method.addInstructions(
                        0,
                        """
                            const/4 v0, 0x1
                            return v0
                        """,
                    )
                }
            }
        }

        // 2. Spoof getInstallerPackageName return values inside Voidcaller classes.
        val targetClasses = mutableListOf<String>()
        classDefForEach { classDef ->
            if (!classDef.type.startsWith("Lcom/voidware/voidcaller/")) return@classDefForEach
            val hasHit = classDef.methods.any { method ->
                val insns = method.implementation?.instructions ?: return@any false
                insns.any { insn ->
                    (insn.opcode == Opcode.INVOKE_VIRTUAL || insn.opcode == Opcode.INVOKE_INTERFACE) &&
                        insn.toString().contains("getInstallerPackageName")
                }
            }
            if (hasHit) targetClasses.add(classDef.type)
        }

        targetClasses.forEach { type ->
            val mutableClass = mutableClassDefBy(type)
            mutableClass.methods.forEach { method ->
                val impl = method.implementation ?: return@forEach
                val insns = impl.instructions.toList()
                for (i in insns.size - 2 downTo 0) {
                    val insn = insns[i]
                    if ((insn.opcode == Opcode.INVOKE_VIRTUAL || insn.opcode == Opcode.INVOKE_INTERFACE) &&
                        insn.toString().contains("getInstallerPackageName")
                    ) {
                        val next = method.getInstruction(i + 1)
                        if (next.opcode == Opcode.MOVE_RESULT_OBJECT && next is OneRegisterInstruction) {
                            val reg = next.registerA
                            method.replaceInstruction(i + 1, "const-string v$reg, \"com.android.vending\"")
                        }
                    }
                }
            }
        }
    }
}
