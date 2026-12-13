package app.template.patches.telegram.premium

import app.morphe.patcher.patch.document
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.patch
import app.template.patches.shared.Constants.TELEGRAM_COMPATIBILITY
import app.template.patches.shared.Constants.TELEGRAM_WEB_COMPATIBILITY
import app.template.patches.telegram.Telegram1346ConnectionManagerCertificateFingerprint
import app.template.patches.telegram.signature.telegramSpoofDependency
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private val telegram1346SafetyNetCheckAndroidFingerprint = Fingerprint(
    definingClass = "Lnd6;", name = "u1", returnType = "V",
    parameters = listOf(
        "Ljava/lang/String;", "Lorg/telegram/tgnet/TLRPC\$auth_SentCode;",
        "Landroid/os/Bundle;", "Z", "Lhp9;",
    ),
)
private val telegram1346SafetyNetCheckWebFingerprint = Fingerprint(
    definingClass = "Lsd6;", name = "r1", returnType = "V",
    parameters = listOf(
        "Ljava/lang/String;", "Lorg/telegram/tgnet/TLRPC\$auth_SentCode;",
        "Landroid/os/Bundle;", "Z", "Lfq9;",
    ),
)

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

private val readPackageNamePatch = app.morphe.patcher.patch.patch(default = false) {
    execute {
        document("AndroidManifest.xml").use { doc ->
            detectedPackageName = (doc.getElementsByTagName("manifest").item(0)
                as org.w3c.dom.Element).getAttribute("package")
        }
    }
}

@Suppress("unused")
val telegramBypassIntegrityPatch = patch(
    name = "Bypass integrity check",
    description = "Spoofs certificate fingerprint and SafetyNet results so login works on patched APK.",
) {
    compatibleWith(
        TELEGRAM_COMPATIBILITY,
        TELEGRAM_WEB_COMPATIBILITY,
    )
    dependsOn(telegramSpoofDependency(), readPackageNamePatch)

    execute {
        val certHash = CERT_HASHES[detectedPackageName]
            ?: error("No cert hash for package '$detectedPackageName'")

        // 13.4.6 computes the certificate hash inline in ConnectionsManager.<init>(I).
        // Replace only the exact SHA-256 helper result and preserve TLS construction.
        val certificateMethod = requireNotNull(Telegram1346ConnectionManagerCertificateFingerprint.methodOrNull) {
            "Missing Telegram 13.4.6 ConnectionsManager certificate hash call"
        }
        val certificateInstructions = requireNotNull(certificateMethod.implementation) {
            "Telegram 13.4.6 ConnectionsManager constructor has no implementation"
        }.instructions.toList()
        val certificateCallIndexes = certificateInstructions.mapIndexedNotNull { index, instruction ->
            val reference = (instruction as? ReferenceInstruction)?.reference as? MethodReference
            index.takeIf {
                reference?.definingClass == "Lorg/telegram/messenger/Utilities;" &&
                    reference.name == "f" && reference.parameterTypes == listOf("[B") &&
                    reference.returnType == "Ljava/lang/String;"
            }
        }
        require(certificateCallIndexes.size == 1) {
            "Expected one Telegram 13.4.6 Utilities.f([B)String certificate call, found ${certificateCallIndexes.size}"
        }
        val certificateIndex = certificateCallIndexes.single()
        require(certificateInstructions.getOrNull(certificateIndex + 1)?.opcode == Opcode.MOVE_RESULT_OBJECT) {
            "Telegram 13.4.6 certificate hash result is not move-result-object"
        }
        val certificateRegister = (certificateInstructions[certificateIndex + 1] as OneRegisterInstruction).registerA
        require(certificateRegister in 0..255) {
            "Certificate result register v$certificateRegister cannot be encoded by const-string"
        }
        certificateMethod.replaceInstruction(certificateIndex, "const-string v$certificateRegister, \"$certHash\"")
        certificateMethod.replaceInstruction(certificateIndex + 1, "nop")

        val safetyNetCheckMethod = requireNotNull(
            telegram1346SafetyNetCheckAndroidFingerprint.methodOrNull
                ?: telegram1346SafetyNetCheckWebFingerprint.methodOrNull
        ) {
            "Missing Telegram 13.4.6 attestation callback with basicIntegrity/ctsProfileMatch parsing"
        }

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
