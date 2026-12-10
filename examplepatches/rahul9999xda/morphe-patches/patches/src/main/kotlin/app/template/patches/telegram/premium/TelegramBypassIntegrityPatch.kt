package app.template.patches.telegram.premium

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.methodCall
import app.template.patches.shared.Constants.TELEGRAM_COMPATIBILITY
import app.template.patches.shared.Constants.TELEGRAM_WEB_COMPATIBILITY
import app.template.patches.telegram.AndroidUtilitiesGetCertFingerprintFingerprint
import app.template.patches.telegram.SafetyNetCheckFingerprint
import app.template.patches.telegram.TelegramR8ConnectionManagerCertificateFingerprint
import app.template.patches.telegram.Telegram1344SafetyNetCheckAndroidFingerprint
import app.template.patches.telegram.Telegram1344SafetyNetCheckWebFingerprint
import app.template.patches.telegram.Telegram1344ConnectionManagerCertificateFingerprint
import app.template.patches.telegram.Telegram1342SafetyNetCheckAndroidFingerprint
import app.template.patches.telegram.Telegram1342SafetyNetCheckWebFingerprint
import app.template.patches.telegram.Telegram1341SafetyNetCheckAndroidFingerprint
import app.template.patches.telegram.Telegram1341SafetyNetCheckWebFingerprint
import app.template.patches.telegram.signature.telegramSpoofDependency
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

// SHA-256 of the original signing certificate (X.509 DER) for each package variant.
// Computed as: SHA-256(CertificateFactory("X509").generateCertificate(pkcs7Stream).encoded)
// i.e. the hash of the DER-encoded X.509 cert extracted from the APK's META-INF/[name].RSA PKCS7 blob.
// This is exactly what getCertificateSHA256Fingerprint() computes at runtime.
//
// Do NOT use the raw PKCS7 SHA-256 — that's a different (larger) byte sequence.
//
// These are the upstream/original application certificate fingerprints that the
// Telegram protocol expects, matching the DER certs seeded by TelegramCertSeedPatch.kt.
// The supplied APKs are bundletool/repackaged builds whose wrapper signing certificates
// differ; do NOT substitute the current APK wrapper-certificate hashes here.
// Telegram/Web original VK cert SHA-256: 49C1522548EBACD46CE322B6FD47F6092BB745D0F88082145CAF35E14DCC38E1
private val CERT_HASHES = mapOf(
    "org.telegram.messenger"     to "49C1522548EBACD46CE322B6FD47F6092BB745D0F88082145CAF35E14DCC38E1",
    "org.telegram.messenger.web" to "49C1522548EBACD46CE322B6FD47F6092BB745D0F88082145CAF35E14DCC38E1",
)

private var detectedPackageName = ""

private val readPackageNamePatch = app.morphe.patcher.patch.resourcePatch(default = false) {
    execute {
        document("AndroidManifest.xml").use { doc ->
            detectedPackageName = (doc.getElementsByTagName("manifest").item(0)
                as org.w3c.dom.Element).getAttribute("package")
        }
    }
}

@Suppress("unused")
val telegramBypassIntegrityPatch = bytecodePatch(
    name = "Bypass integrity check",
    description = "Spoofs certificate fingerprint and SafetyNet results so login works on patched APK.",
) {
    compatibleWith(TELEGRAM_COMPATIBILITY, TELEGRAM_WEB_COMPATIBILITY)
    dependsOn(telegramSpoofDependency(), readPackageNamePatch)

    execute {
        val certHash = CERT_HASHES[detectedPackageName]
            ?: error("No cert hash for package '$detectedPackageName'")

        // Return the original certificate SHA-256 where the APK exposes a local helper.
        // Telegram/Web 13.2.2 no longer contains that named helper or a call-site to it;
        // their SafetyNet JSONObject checks below remain independently patchable.
        val certMethod = AndroidUtilitiesGetCertFingerprintFingerprint.methodOrNull
        val currentR8CertificateMethod = Telegram1344ConnectionManagerCertificateFingerprint.methodOrNull
            ?: TelegramR8ConnectionManagerCertificateFingerprint.methodOrNull
        if (certMethod != null) {
            certMethod.addInstructions(0, """
                const-string v0, "$certHash"
                return-object v0
            """)
        } else if (currentR8CertificateMethod != null) {
            // Telegram/Web 13.4.1 computes the certificate hash inline through Utilities.f([B).
            // Replace only the exact SHA-256 call and preserve the constructor's TLS setup.
            val method = currentR8CertificateMethod
            val instructions = method.implementation!!.instructions
            val certificateCallIndexes = instructions.mapIndexedNotNull { index, instruction ->
                val reference = (instruction as? ReferenceInstruction)?.reference as? MethodReference
                index.takeIf {
                    reference?.definingClass == "Lorg/telegram/messenger/Utilities;" &&
                        reference.name == "f" && reference.parameterTypes == listOf("[B") &&
                        reference.returnType == "Ljava/lang/String;"
                }
            }
            require(certificateCallIndexes.size == 1) {
                "Expected one Telegram/Web Utilities.f([B)String certificate call, found ${certificateCallIndexes.size}"
            }
            val index = certificateCallIndexes.single()
            require(instructions.elementAt(index + 1).opcode == Opcode.MOVE_RESULT_OBJECT) {
                "Telegram/Web certificate helper result is not move-result-object"
            }
            val resultRegister = (instructions.elementAt(index + 1) as OneRegisterInstruction).registerA
            require(resultRegister in 0..255) { "Certificate result register v$resultRegister cannot be encoded by const-string" }
            method.replaceInstruction(index, "const-string v$resultRegister, \"$certHash\"")
            method.replaceInstruction(index + 1, "nop")
        } else {
            error("Certificate fingerprint method not found for supported Telegram package '$detectedPackageName'")
        }

        // Current Android/Web callbacks are explicitly identified; retain the generic
        // Telegram fingerprint as a legacy fallback.
        val safetyNetCheckMethod = requireNotNull(
            Telegram1344SafetyNetCheckAndroidFingerprint.methodOrNull
                ?: Telegram1344SafetyNetCheckWebFingerprint.methodOrNull
                ?: Telegram1342SafetyNetCheckAndroidFingerprint.methodOrNull
                ?: Telegram1342SafetyNetCheckWebFingerprint.methodOrNull
                ?: Telegram1341SafetyNetCheckAndroidFingerprint.methodOrNull
                ?: SafetyNetCheckFingerprint.methodOrNull
        ) { "Missing attestation callback with basicIntegrity/ctsProfileMatch parsing" }

        // Force only the boolean results of JSONObject.optBoolean("basicIntegrity")
        // and optBoolean("ctsProfileMatch") to true. Do not match diagnostic strings:
        // replacing an arbitrary instruction two slots after those strings can corrupt
        // a later String argument and fail verification.
        safetyNetCheckMethod.apply {
            val instructions = implementation!!.instructions
            val resultIndices = instructions.mapIndexedNotNull { index, instruction ->
                if (instruction.opcode != Opcode.CONST_STRING) return@mapIndexedNotNull null
                val string = (instruction as? ReferenceInstruction)?.reference as? StringReference
                if (string?.string != "basicIntegrity" && string?.string != "ctsProfileMatch") {
                    return@mapIndexedNotNull null
                }
                val invoke = instructions.getOrNull(index + 1)
                val methodRef = (invoke as? ReferenceInstruction)?.reference as? MethodReference
                val result = instructions.getOrNull(index + 2)
                if (invoke?.opcode == Opcode.INVOKE_VIRTUAL &&
                    methodRef != null &&
                    methodRef.definingClass == "Lorg/json/JSONObject;" &&
                    methodRef.name == "optBoolean" &&
                    methodRef.parameterTypes == listOf("Ljava/lang/String;") &&
                    methodRef.returnType == "Z" &&
                    result?.opcode == Opcode.MOVE_RESULT
                ) index + 2 else null
            }.distinct().sortedDescending()

            if (resultIndices.size != 2) {
                error("Expected two JSONObject.optBoolean integrity results, found ${resultIndices.size}")
            }
            resultIndices.forEach { patchIndex ->
                val register = getInstruction<OneRegisterInstruction>(patchIndex).registerA
                require(register in 0..15) {
                    "SafetyNet optBoolean result register v$register cannot be encoded by const/4"
                }
                replaceInstruction(patchIndex, "const/4 v$register, 0x1")
            }
        }
    }
}
