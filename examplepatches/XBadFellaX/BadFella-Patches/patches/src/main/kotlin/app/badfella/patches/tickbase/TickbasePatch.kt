package app.badfella.patches.tickbase

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.util.returnEarly
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import org.w3c.dom.Element

internal const val TICKBASE_PACKAGE = "app.tickbase.mobile"
internal const val TICKBASE_CERT_SHA1 = "5D0A5D59EEDE9C40AB2C36037A3FFEEDCCC55321"

internal val COMPATIBILITY_TICKBASE = Compatibility(
    name = "Tickbase",
    packageName = TICKBASE_PACKAGE,
    apkFileType = ApkFileType.APKS,
    appIconColor = 0x2563EB,
    targets = listOf(
        AppTarget(version = "1.6.3", versionCode = 69, description = "Version 1.6.3, build 69."),
    ),
)

private fun licenseClientFingerprint(name: String, parameters: List<String>) = Fingerprint(
    definingClass = "Lcom/pairip/licensecheck/LicenseClient;",
    name = name,
    returnType = "V",
    parameters = parameters,
)

private val PairipInitializeLicenseCheckFingerprint = licenseClientFingerprint("initializeLicenseCheck", emptyList())
private val PairipCheckLicenseFingerprint = licenseClientFingerprint("checkLicense", listOf("Landroid/content/Context;"))
private val PairipStartErrorDialogFingerprint = licenseClientFingerprint("startErrorDialogActivity", emptyList())
private val PairipScheduleAppShutdownFingerprint = licenseClientFingerprint("scheduleAppShutdown", emptyList())

private val ApplicationAttachBaseContextFingerprint = Fingerprint(
    definingClass = "Lcom/pairip/application/Application;",
    name = "attachBaseContext",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;"),
)

private val FirebaseOpenConnectionFingerprint = Fingerprint(
    returnType = "Ljava/net/HttpURLConnection;",
    parameters = listOf("Ljava/net/URL;", "Ljava/lang/String;"),
    strings = listOf("X-Android-Cert", "X-Android-Package"),
)

private val tickbaseLicenseBypassPatch = bytecodePatch(
    description = "Bypasses PairIP Play Store license checks on re-signed Tickbase builds.",
) {
    execute {
        PairipInitializeLicenseCheckFingerprint.method.returnEarly()
        PairipCheckLicenseFingerprint.method.returnEarly()
        PairipStartErrorDialogFingerprint.method.returnEarly()
        PairipScheduleAppShutdownFingerprint.method.returnEarly()
    }
}

@Suppress("unused")
val tickbasePremiumPatch = resourcePatch(
    name = "Tickbase Premium",
    description = "Enables client-side Premium features and limits, bypasses PairIP license checks, and disables Expo OTA updates. Server-side attachments, shared list creation, and email-to-task remain unchanged.",
) {
    compatibleWith(COMPATIBILITY_TICKBASE)
    dependsOn(tickbaseLicenseBypassPatch)

    execute {
        val bundle = get("assets/index.android.bundle")
        bundle.writeBytes(patchTickbaseBundle(bundle.readBytes()))

        document("AndroidManifest.xml").use { doc ->
            val nodes = doc.getElementsByTagName("meta-data")
            val metadata = (0 until nodes.length).mapNotNull { nodes.item(it) as? Element }
            val enabled = metadata.single { it.getAttribute("android:name") == "expo.modules.updates.ENABLED" }
            check(enabled.getAttribute("android:value") == "true") { "Tickbase Expo updates configuration changed" }
            enabled.setAttribute("android:value", "false")
            metadata.single { it.getAttribute("android:name") == "expo.modules.updates.EXPO_UPDATE_URL" }
                .setAttribute("android:value", "")
        }
    }
}

@Suppress("unused")
val tickbaseAchievementsPatch = resourcePatch(
    name = "Unlock all achievements",
    description = "Shows every badge as earned and adds one billion XP, which reaches the top level (99). On this device only. Includes Tickbase Premium.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_TICKBASE)
    dependsOn(tickbasePremiumPatch)

    execute {
        val bundle = get("assets/index.android.bundle")
        bundle.writeBytes(patchTickbaseAchievements(bundle.readBytes()))
    }
}

@Suppress("unused")
val tickbaseRestoreNotificationsPatch = bytecodePatch(
    name = "Restore notifications",
    description = "Restores Firebase installation certificate metadata and PackageManager signature spoofing on re-signed Tickbase builds so push notifications keep working.",
) {
    compatibleWith(COMPATIBILITY_TICKBASE)
    extendWith("extensions/extension.mpe")

    execute {
        ApplicationAttachBaseContextFingerprint.method.addInstructions(
            0,
            """
                invoke-static {}, Lapp/badfella/extension/tickbase/PushSignatureSpoof;->spoof()V
            """,
        )

        val method = FirebaseOpenConnectionFingerprint.method
        val impl = checkNotNull(method.implementation) { "Missing Firebase openHttpURLConnection implementation" }
        val instructions = impl.instructions.toList()
        val certStringIndex = instructions.indexOfFirst { ins ->
            ins.opcode == Opcode.CONST_STRING &&
                ((ins as? ReferenceInstruction)?.reference as? StringReference)?.string == "X-Android-Cert"
        }
        check(certStringIndex >= 0 && certStringIndex + 1 < instructions.size) {
            "X-Android-Cert header write not found in FirebaseInstallationServiceClient"
        }
        val keyReg = (instructions[certStringIndex] as OneRegisterInstruction).registerA
        val addProp = instructions[certStringIndex + 1] as? FiveRegisterInstruction
            ?: error("Unexpected instruction after X-Android-Cert")
        val ref = (addProp as? ReferenceInstruction)?.reference as? MethodReference
        check(
            ref?.definingClass == "Ljava/net/URLConnection;" &&
                ref.name == "addRequestProperty" &&
                addProp.registerD == keyReg,
        ) {
            "Unexpected X-Android-Cert addRequestProperty target"
        }
        val certReg = addProp.registerE
        method.addInstruction(certStringIndex + 1, "const-string v$certReg, \"$TICKBASE_CERT_SHA1\"")
    }
}
