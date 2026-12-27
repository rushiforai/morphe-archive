package patches.mtisland

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefByOrNull
import app.morphe.patcher.patch.patch
import org.w3c.dom.Element
import patches.common.AnchorState
import patches.common.PatchPass
import patches.common.planPatchPass
import patches.common.startsWithReturnVoid

/*
 * Material Capsule ships the license-check-only PairIP variant: there is no VMRunner /
 * SignatureCheck / StartupLauncher and no libpairipcore.so. The whole check is
 *
 *   manifest android:name="com.pairip.application.Application"
 *     whose attachBaseContext() calls LicenseClient.checkLicense(Context) before the
 *     app's own Application class runs;
 *   LicenseActivity (Play Store paywall) and the CHECK_LICENSE permission.
 *
 * So the bypass is:
 *   1. point the manifest <application android:name> back at the real app class
 *      (com.pryshedko.mtisland.App) - nothing else references com.pairip in the dex,
 *   2. drop the LicenseActivity element and the CHECK_LICENSE permission,
 *   3. stub LicenseClient.checkLicense(Context)V to return-void (belt and braces in case
 *      any other entry point calls it).
 *
 * Every anchor is classified before editing (execute: the dex stub; finalize: the three
 * manifest facts), so a re-patch logs the skip and leaves the manifest untouched.
 */
private const val PATCH_NAME = "Bypass PairIP license check (Material Capsule)"
private const val PAIRIP_APPLICATION = "com.pairip.application.Application"
private const val REAL_APPLICATION = "com.pryshedko.mtisland.App"
private const val PAIRIP_LICENSE_CLIENT = "Lcom/pairip/licensecheck/LicenseClient;"

@Suppress("unused")
val mtCapsuleBypassPairIpPatch = patch(
    name = PATCH_NAME,
    description = "Disables Material Capsule's Play PairIP licence check so a re-signed build runs.",
) {
    compatibleWith(COMPATIBILITY_MT_CAPSULE)

    execute {
        // No PairIP classes in the build: nothing to bypass.
        val client = mutableClassDefByOrNull(PAIRIP_LICENSE_CLIENT) ?: return@execute

        val checkLicense = client.methods.firstOrNull { m ->
            m.name == "checkLicense" && m.returnType == "V" &&
                m.parameterTypes.map { it.toString() } == listOf("Landroid/content/Context;")
        } ?: error("Material Capsule: PairIP LicenseClient.checkLicense(Context) not found")

        val stubbed = checkLicense.startsWithReturnVoid()
        val anchors = mapOf(
            "LicenseClient.checkLicense" to
                if (stubbed) AnchorState.ALREADY_PATCHED else AnchorState.STOCK,
        )
        if (planPatchPass(PATCH_NAME, anchors) == PatchPass.ALREADY_APPLIED) return@execute

        if (!stubbed) {
            checkLicense.addInstructions(0, "return-void")
        }
    }

    finalize {
        document("AndroidManifest.xml").use { doc ->
            val app = doc.getElementsByTagName("application").item(0) as? Element
                ?: error("Material Capsule: <application> not found in AndroidManifest.xml")

            val appClass = app.getAttribute("android:name")
            val appAnchor = when (appClass) {
                PAIRIP_APPLICATION -> AnchorState.STOCK
                REAL_APPLICATION -> AnchorState.ALREADY_PATCHED
                else -> error("Material Capsule: unexpected application class '$appClass'")
            }

            val activities = doc.getElementsByTagName("activity")
            val licenseActivities = (0 until activities.length)
                .mapNotNull { activities.item(it) as? Element }
                .filter { it.getAttribute("android:name").contains("LicenseActivity") }
            val permissions = doc.getElementsByTagName("uses-permission")
            val checkLicensePermissions = (0 until permissions.length)
                .mapNotNull { permissions.item(it) as? Element }
                .filter { it.getAttribute("android:name").contains("CHECK_LICENSE") }

            val anchors = linkedMapOf(
                "manifest application class" to appAnchor,
                "manifest LicenseActivity" to
                    if (licenseActivities.isEmpty()) AnchorState.ALREADY_PATCHED else AnchorState.STOCK,
                "manifest CHECK_LICENSE permission" to
                    if (checkLicensePermissions.isEmpty()) AnchorState.ALREADY_PATCHED else AnchorState.STOCK,
            )
            if (planPatchPass(PATCH_NAME, anchors) == PatchPass.ALREADY_APPLIED) return@use

            if (appAnchor == AnchorState.STOCK) app.setAttribute("android:name", REAL_APPLICATION)
            licenseActivities.forEach { it.parentNode.removeChild(it) }
            checkLicensePermissions.forEach { it.parentNode.removeChild(it) }
        }
    }
}
