package mightymich.morphe.patches.com.adobe.lrmobile

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.AccessFlags

/**
 * Bypass Google Play install-source / integrity gate that shows a full-screen
 * "download the official app from the Play Store" prompt on sideloaded builds.
 *
 * Reported on Lightroom 12.0.02 + MightyMich 1.19.0 (Samsung / One UI).
 * Soft-forces installer / integrity style checks and no-ops redirect dialogs.
 * Soft-success — server-side Play Integrity may still limit cloud features.
 */
@Suppress("unused")
val bypassInstallerCheckPatch = bytecodePatch(
    name = "Bypass Play installer / integrity check",
    description = "Skips client checks that force a Play Store reinstall after " +
        "sideload (getInstallerPackageName / integrity / redirect-to-playstore). " +
        "Soft-success on 12.0.x.",
    default = true,
) {
    compatibleWith(LightroomCompatibility.LIGHTROOM)

    execute {
        val returnTrue = """
            const/4 v0, 0x1
            return v0
        """
        val returnFalse = """
            const/4 v0, 0x0
            return v0
        """
        val returnVoid = """
            return-void
        """

        var hits = 0
        val seen = mutableSetOf<String>()
        val markers = listOf(
            "getInstallerPackageName",
            "androidInstallerPackage",
            "INSTALLER_PACKAGE",
            "installer_package",
            "Trigger failed, redirect to playstore",
            "redirect to playstore",
            "Play Integrity",
            "PlayIntegrity",
            "requestExpressIntegrityToken",
            "integrityDialogWrapper",
            "com.android.vending",
            "backgroundLicensingServiceEnabled",
            "licensing service",
            "isLicensed",
            "LicenseChecker",
        )

        for (marker in markers) {
            val defs = try {
                classDefByStrings(marker)
            } catch (_: Exception) {
                emptyList()
            }
            for (def in defs) {
                if (!seen.add(def.type)) continue
                val t = def.type
                if (t.startsWith("Landroid") || t.startsWith("Landroidx") ||
                    t.startsWith("Ljava") || t.startsWith("Lkotlin")
                ) {
                    // Still allow patching android PackageManager wrappers if named oddly
                    if (!t.contains("adobe") && !t.contains("lrmobile") &&
                        !t.contains("lightroom") && !t.contains("licensing")
                    ) {
                        continue
                    }
                }
                if (AccessFlags.INTERFACE.isSet(def.accessFlags)) continue

                val clazz = try {
                    mutableClassDefBy(def)
                } catch (_: Exception) {
                    continue
                }

                for (method in clazz.methods) {
                    if (AccessFlags.ABSTRACT.isSet(method.accessFlags)) continue
                    if (AccessFlags.NATIVE.isSet(method.accessFlags)) continue
                    if (method.parameterTypes.size > 2) continue

                    val n = method.name
                    val nl = n.lowercase()
                    try {
                        if (method.returnType == "Z") {
                            when {
                                // Failures / blocks → false
                                nl.contains("shouldredirect") || nl.contains("mustreinstall") ||
                                    nl.contains("forcereinstall") || nl.contains("isunauthorized") ||
                                    nl.contains("issideload") || nl.contains("isinvalidinstall") ||
                                    nl.contains("integrityfailed") || nl.contains("notfromplay") ||
                                    (nl.contains("integrity") && (nl.startsWith("is") || nl.startsWith("has") ||
                                        nl.startsWith("should"))) && nl.contains("fail") -> {
                                    method.addInstructions(0, returnFalse)
                                    hits++
                                }
                                // Official / licensed / ok → true
                                nl.contains("isofficial") || nl.contains("isfromplay") ||
                                    nl.contains("islicensed") || nl.contains("isverified") ||
                                    nl.contains("islegitimate") || nl.contains("installervalid") ||
                                    nl.contains("passesintegrity") ||
                                    (nl.contains("integrity") && nl.contains("ok")) ||
                                    (nl.contains("playstore") && (nl.startsWith("is") || nl.startsWith("has"))) -> {
                                    method.addInstructions(0, returnTrue)
                                    hits++
                                }
                            }
                        }
                        if (method.returnType == "V" && method.parameterTypes.size <= 2) {
                            if (nl.contains("redirect") && (nl.contains("play") || nl.contains("store")) ||
                                nl.contains("showplaystore") || nl.contains("openplaystore") ||
                                (nl.contains("show") && nl.contains("integrity")) ||
                                (nl.contains("show") && nl.contains("install") && nl.contains("dialog"))
                            ) {
                                method.addInstructions(0, returnVoid)
                                hits++
                            }
                        }
                        // Spoof installer package name getters returning String
                        if (method.returnType == "Ljava/lang/String;" &&
                            method.parameterTypes.isEmpty() &&
                            (nl.contains("installer") || nl.contains("installpackage"))
                        ) {
                            method.addInstructions(
                                0,
                                """
                                    const-string v0, "com.android.vending"
                                    return-object v0
                                """,
                            )
                            hits++
                        }
                    } catch (_: Exception) {
                    }
                }
            }
        }
        // Soft-success
    }
}
