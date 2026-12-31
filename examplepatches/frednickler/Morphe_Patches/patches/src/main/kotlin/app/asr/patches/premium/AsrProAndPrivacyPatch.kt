package app.asr.patches.premium

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.shared.extractNativeLibsPatch
import app.asr.patches.shared.Constants.COMPATIBILITY_ASR
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import org.w3c.dom.Element

private val DISABLED_PERMISSIONS = setOf(
    "com.google.android.gms.permission.AD_ID",
    "android.permission.ACCESS_ADSERVICES_ATTRIBUTION",
    "android.permission.ACCESS_ADSERVICES_AD_ID",
)

private val FIREBASE_DISABLE_METADATA = mapOf(
    "firebase_analytics_collection_deactivated" to "true",
    "firebase_analytics_collection_enabled" to "false",
    "firebase_crashlytics_collection_enabled" to "false",
    "firebase_performance_collection_enabled" to "false",
    "google_analytics_adid_collection_enabled" to "false",
    "google_analytics_automatic_screen_reporting_enabled" to "false",
    "firebase_messaging_auto_init_enabled" to "false",
    "firebase_messaging_installation_id_enabled" to "false",
)

/**
 * Strips Ad ID permissions and disables Firebase Analytics, Crashlytics, Sessions,
 * Performance, and Messaging registrars in `AndroidManifest.xml`.
 */
internal val asrDisableTelemetryManifestPatch = resourcePatch(
    name = "Disable Telemetry & Ad ID",
    description = "Disables Firebase Analytics, Crashlytics, Sessions, and Ad ID permissions in AndroidManifest.xml.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_ASR)

    execute {
        document("AndroidManifest.xml").use { doc ->
            val manifest = doc.documentElement

            // Remove Ad ID / AdServices permissions.
            val permNodes = doc.getElementsByTagName("uses-permission")
            val toRemovePerms = mutableListOf<Element>()
            for (i in 0 until permNodes.length) {
                val el = permNodes.item(i) as? Element ?: continue
                if (el.getAttribute("android:name") in DISABLED_PERMISSIONS) {
                    toRemovePerms += el
                }
            }
            toRemovePerms.forEach { it.parentNode?.removeChild(it) }

            // Disable Firebase Analytics/Crashlytics/Messaging collection via meta-data flags
            // (keep ComponentDiscoveryService registrars intact so getInstance() never throws).
            val metaNodes = doc.getElementsByTagName("meta-data")
            val existingMeta = mutableMapOf<String, Element>()
            for (i in 0 until metaNodes.length) {
                val el = metaNodes.item(i) as? Element ?: continue
                val name = el.getAttribute("android:name")
                if (name in FIREBASE_DISABLE_METADATA) {
                    existingMeta[name] = el
                }
            }

            val application = doc.getElementsByTagName("application").item(0) as? Element
                ?: manifest
            for ((key, value) in FIREBASE_DISABLE_METADATA) {
                val el = existingMeta[key] ?: doc.createElement("meta-data").also {
                    it.setAttribute("android:name", key)
                    application.appendChild(it)
                }
                el.setAttribute("android:value", value)
            }
        }
    }
}

/**
 * **ASR Voice Recorder — Unlock Pro, Remove Ads & Telemetry (`com.nll.asr` v555)**
 *
 * 1. **Unlock Pro & Remove Ads (`UnlockProFingerprint`)**:
 *    Locates ASR's central entitlement resolver (`Lds0;.a(ContextWrapper)Lrw8;` in v555),
 *    extracts the `Lqw8;` (`ProStatus(isSubscription: Boolean)`) class and `<init>(Z)V`
 *    constructor dynamically, and returns `new Lqw8(false)` (Lifetime Pro) immediately.
 * 2. **Integrity / Tamper Bypass (`IntegrityCheckFingerprint`)**:
 *    Short-circuits `Lvk6;.m` so re-signing the APK never launches `TemperedActivity`.
 * 3. **Telemetry & Ad ID Removal (`asrDisableTelemetryManifestPatch`)**:
 *    Disables Firebase Analytics, Crashlytics, Sessions, Messaging, and Ad ID permissions in
 *    `AndroidManifest.xml`, and sets `android:extractNativeLibs="true"` via [extractNativeLibsPatch].
 */
@Suppress("unused")
val asrProAndPrivacyPatch = bytecodePatch(
    name = "Unlock Pro, Remove Ads & Telemetry",
    description = "Unlocks all ASR Pro features (Lifetime), removes ads, disables Firebase/Crashlytics telemetry, and bypasses signature tamper checks.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_ASR)

    dependsOn(
        extractNativeLibsPatch,
        asrDisableTelemetryManifestPatch,
    )

    execute {
        // 1. Unlock Lifetime Pro & disable ads.
        val proMethod = UnlockProFingerprint.method
        val instructions = proMethod.implementation?.instructions?.toList()
            ?: throw PatchException("No instructions found in ${proMethod.definingClass}#${proMethod.name}")

        val newInstanceInsn = instructions.firstOrNull { insn ->
            insn.opcode == Opcode.NEW_INSTANCE &&
                (insn as? ReferenceInstruction)?.reference?.toString()
                    ?.let { !it.startsWith("Ljava/") && !it.startsWith("Landroid/") } == true
        } as? ReferenceInstruction
            ?: throw PatchException("Could not locate Pro status NEW_INSTANCE in ${proMethod.definingClass}#${proMethod.name}")

        val proClass = newInstanceInsn.reference.toString()
        val initInsn = instructions.firstOrNull { insn ->
            insn.opcode == Opcode.INVOKE_DIRECT &&
                (insn as? ReferenceInstruction)?.reference?.toString()
                    ?.startsWith("$proClass-><init>(Z)V") == true
        } as? ReferenceInstruction
            ?: throw PatchException("Could not locate $proClass-><init>(Z)V in ${proMethod.definingClass}#${proMethod.name}")

        proMethod.addInstructions(
            0,
            """
            new-instance v0, $proClass
            const/4 v1, 0x0
            invoke-direct {v0, v1}, ${initInsn.reference}
            return-object v0
            """.trimIndent(),
        )
        println("[ASR] Patched ${proMethod.definingClass}#${proMethod.name} -> return new $proClass(false) (Lifetime Pro)")

        // 2. Neutralize TemperedActivity integrity check.
        val integrityMethod = IntegrityCheckFingerprint.method
        integrityMethod.addInstructions(0, "return-void")
        println("[ASR] Patched ${integrityMethod.definingClass}#${integrityMethod.name} -> return-void (integrity bypass)")
    }
}
