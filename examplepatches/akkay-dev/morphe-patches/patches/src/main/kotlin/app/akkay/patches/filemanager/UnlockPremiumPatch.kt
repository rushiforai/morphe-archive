package app.akkay.patches.filemanager

import app.akkay.patches.shared.Constants.COMPATIBILITY_FILEMANAGER
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import org.w3c.dom.Element

private const val PRIVACY_POLICY_URL =
    "https://www.alphainventor.com/file-manager-plus-privacy-policy"

// Safe to strip once ads are disabled by Unlock Premium.
private val adServicesPermissions = setOf(
    "android.permission.ACCESS_ADSERVICES_AD_ID",
    "android.permission.ACCESS_ADSERVICES_TOPICS"
)

private val adMobComponentsByTag = mapOf(
    "provider" to setOf("com.google.android.gms.ads.MobileAdsInitProvider"),
    "activity" to setOf("com.google.android.gms.ads.AdActivity"),
    "service" to setOf("com.google.android.gms.ads.AdService"),
    "meta-data" to setOf("com.google.android.gms.ads.APPLICATION_ID")
)

internal val removeAdsManifestComponentsPatch = patch {
    execute {
        document("AndroidManifest.xml").use { document ->
            fun elements(tagName: String): List<Element> {
                val nodes = document.getElementsByTagName(tagName)
                return (0 until nodes.length).map { nodes.item(it) as Element }
            }

            listOf("uses-permission", "uses-permission-sdk-23")
                .flatMap(::elements)
                .filter { it.getAttribute("android:name") in adServicesPermissions }
                .forEach { it.parentNode.removeChild(it) }

            adMobComponentsByTag.forEach { (tagName, names) ->
                elements(tagName)
                    .filter { it.getAttribute("android:name") in names }
                    .forEach { it.parentNode.removeChild(it) }
            }
        }
    }
}

@Suppress("unused")
val unlockPremiumPatch = patch(
    name = "Unlock Premium",
    description = "Unlocks lifetime Premium features (dark theme, ad removal), skips Google Play Billing in PaymentActivity and at startup, disables Google UMP consent, and strips AdMob and AdServices manifest components.",
    default = true
) {
    compatibleWith(COMPATIBILITY_FILEMANAGER)

    dependsOn(removeAdsManifestComponentsPatch)

    execute {
        val isOnetimeMethod = IsOnetimeLicenseFingerprint.method
        val licenseManagerClass = IsOnetimeLicenseFingerprint.classDef

        // Resolve isLicenseValid(String)Z dynamically from the call inside isOnetime(String)Z
        // so we do not depend on obfuscated method names.
        val isLicenseValidRef = isOnetimeMethod.instructions
            .filter { it.opcode == Opcode.INVOKE_VIRTUAL }
            .mapNotNull { (it as? ReferenceInstruction)?.reference as? MethodReference }
            .firstOrNull { ref ->
                ref.definingClass == licenseManagerClass.type &&
                    ref.returnType == "Z" &&
                    ref.parameterTypes.size == 1 &&
                    ref.parameterTypes[0].toString() == "Ljava/lang/String;" &&
                    ref.name != isOnetimeMethod.name
            }
            ?: throw PatchException("Could not resolve isLicenseValid(String)Z from ${isOnetimeMethod.name}")

        val isLicenseValidMethod = licenseManagerClass.methods.firstOrNull {
            it.name == isLicenseValidRef.name &&
                it.returnType == isLicenseValidRef.returnType &&
                it.parameterTypes == isLicenseValidRef.parameterTypes
        } ?: throw PatchException("Resolved method ${isLicenseValidRef.name} not found in ${licenseManagerClass.type}")

        // Return true for both isLicenseValid(String)Z and isOnetime(String)Z (lifetime Premium).
        listOf(isLicenseValidMethod, isOnetimeMethod).forEach { method ->
            method.addInstructions(
                0,
                """
                    const/4 v0, 0x1
                    return v0
                """
            )
        }

        // Disable startup BillingClient connection & license server sync.
        BillingSyncFingerprint.method.addInstructions(0, "return-void")

        // In PaymentActivity.r0(), skip BillingClient setup after linking the privacy policy
        // so the Premium status screen renders cleanly offline and on devices without Play Services.
        val paymentInitMethod = PaymentActivityInitFingerprint.method
        val paymentInstructions = paymentInitMethod.instructions.toList()
        val privacyPolicyIndex = paymentInstructions.indexOfFirst { instr ->
            ((instr as? ReferenceInstruction)?.reference as? StringReference)?.string == PRIVACY_POLICY_URL
        }
        if (privacyPolicyIndex < 0) {
            throw PatchException("Could not locate privacy policy string in PaymentActivity init")
        }

        val trialCheckIndex = ((privacyPolicyIndex + 1) until paymentInstructions.size).firstOrNull { i ->
            val instr = paymentInstructions[i]
            val ref = (instr as? ReferenceInstruction)?.reference as? MethodReference
            instr.opcode == Opcode.INVOKE_STATIC &&
                ref != null &&
                ref.returnType == "Z" &&
                ref.parameterTypes.isEmpty()
        } ?: throw PatchException("Could not locate BillingClient gate in PaymentActivity init")

        val moveResultIndex = trialCheckIndex + 1
        val moveResultInstr = paymentInstructions.getOrNull(moveResultIndex) as? OneRegisterInstruction
            ?: throw PatchException("Expected move-result after BillingClient gate in PaymentActivity init")
        if (moveResultInstr.opcode != Opcode.MOVE_RESULT) {
            throw PatchException("Unexpected opcode ${moveResultInstr.opcode} after BillingClient gate")
        }

        paymentInitMethod.addInstructions(
            moveResultIndex + 1,
            "const/4 v${moveResultInstr.registerA}, 0x1"
        )

        // Disable Google UMP consent prompt and network request (safe now that ads are disabled).
        ShowUmpConsentFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x0
                return v0
            """
        )

        UmpRequestConsentInfoFingerprint.methodOrNull?.addInstructions(0, "return-void")
    }
}
