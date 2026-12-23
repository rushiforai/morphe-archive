package app.darkbyte.patches.divyabhaskar

import app.darkbyte.patches.shared.Constants.DIVYABHASKAR_COMPATIBILITY
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

@Suppress("unused")
val fixNotificationsPatch = patch(
    name = "Restore notifications",
    description = "Spoofs the original signing certificate SHA-1 and package name in Firebase Installations requests and normalizes the default notification channel so push notifications work after re-signing.",
    default = true
) {
    compatibleWith(DIVYABHASKAR_COMPATIBILITY)
    extendWith("extensions/divyabhaskar.mpe")

    execute {
        // 1. Spoof X-Android-Package (v3) and X-Android-Cert (v0) in Lgi4.c
        val fisMethod = FirebaseInstallationCertFingerprint.method
        val fisInsns = fisMethod.implementation!!.instructions

        var pkgHookIndex = -1
        var certHookIndex = -1
        var sawPkgHeader = false
        var sawCertHeader = false

        for ((index, insn) in fisInsns.withIndex()) {
            if (insn.opcode == Opcode.CONST_STRING && insn is ReferenceInstruction) {
                val str = (insn.reference as? StringReference)?.string
                if (str == "X-Android-Package") {
                    sawPkgHeader = true
                    continue
                }
                if (str == "X-Android-Cert") {
                    sawCertHeader = true
                    continue
                }
            }

            if (insn.opcode == Opcode.INVOKE_VIRTUAL && insn is ReferenceInstruction) {
                val ref = insn.reference as? MethodReference
                if (ref?.name == "addRequestProperty") {
                    if (sawPkgHeader && pkgHookIndex == -1) {
                        pkgHookIndex = index
                        sawPkgHeader = false
                    } else if (sawCertHeader && certHookIndex == -1) {
                        certHookIndex = index
                        sawCertHeader = false
                        break
                    }
                }
            }
        }

        // Insert from bottom to top so earlier instruction indices stay valid
        if (certHookIndex != -1) {
            fisMethod.addInstructions(
                certHookIndex,
                """
                    const-string v0, "F282A7564D0050EE6E8AAE9EE13CDCC3D833C534"
                    invoke-static {v0}, Lapp/darkbyte/extension/divyabhaskar/DivyaBhaskarExtension;->overrideFirebaseCertSha1(Ljava/lang/String;)Ljava/lang/String;
                    move-result-object v0
                """
            )
        }

        if (pkgHookIndex != -1) {
            fisMethod.addInstructions(
                pkgHookIndex,
                """
                    invoke-static {v3}, Lapp/darkbyte/extension/divyabhaskar/DivyaBhaskarExtension;->overrideFirebasePackage(Ljava/lang/String;)Ljava/lang/String;
                    move-result-object v3
                """
            )
        }

        // 2. Normalize default "clevertap" fallback channel to "Bhaskar" in DBMessagingService.c
        val notifMethod = DbMessagingServiceBuildNotificationInfoFingerprint.method
        val notifInsns = notifMethod.implementation!!.instructions

        for ((index, insn) in notifInsns.withIndex()) {
            if (insn.opcode == Opcode.CONST_STRING &&
                insn is ReferenceInstruction &&
                insn is OneRegisterInstruction
            ) {
                val str = (insn.reference as? StringReference)?.string
                if (str == "clevertap") {
                    val reg = insn.registerA
                    notifMethod.addInstructions(
                        index + 1,
                        """
                            invoke-static {v$reg}, Lapp/darkbyte/extension/divyabhaskar/DivyaBhaskarExtension;->overrideNotificationChannel(Ljava/lang/String;)Ljava/lang/String;
                            move-result-object v$reg
                        """
                    )
                    break
                }
            }
        }
    }
}