package mightymich.morphe.patches.de.knowunity.app

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.AccessFlags

/**
 * Bypass Google Play install-source / force-update gate (issue #96).
 *
 * Symptom: sideloaded / re-signed Knowunity shows a full-screen prompt to
 * "download from Google Play" instead of opening the app.
 *
 * Client strategy (Flutter + native glue on 6.49.x):
 *  - Spoof installer package getters → com.android.vending
 *  - Force isFromPlay / isOfficial / isLicensed style booleans true
 *  - Force isSideloaded / needsUpdate / forceUpdate style booleans false
 *  - No-op redirect-to-Play / showPlayStore dialog methods
 *
 * Soft-success. Server-side license / RevenueCat may still limit Pro features;
 * use Unlock Premium together with this patch.
 */
@Suppress("unused")
val bypassInstallerCheckPatch = bytecodePatch(
    name = "Bypass Play installer check",
    description = "Skips client checks that force a Google Play reinstall after " +
        "sideload (installer package, force-update, redirect-to-Play). Soft-success.",
    default = true,
) {
    compatibleWith(KnowunityCompatibility.KNOWUNITY)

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
            "installingPackageName",
            "com.android.vending",
            "redirect to playstore",
            "redirect to play store",
            "Play Store",
            "Google Play",
            "download from Google Play",
            "Download from Google Play",
            "get it on Google Play",
            "forceUpdate",
            "force_update",
            "ForceUpdate",
            "needsUpdate",
            "mustUpdate",
            "isSideloaded",
            "isFromPlay",
            "isOfficial",
            "isLicensed",
            "LicenseChecker",
            "Play Integrity",
            "PlayIntegrity",
            "requestExpressIntegrityToken",
            "market://details",
            "play.google.com/store",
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
                    t.startsWith("Ljava") || t.startsWith("Lkotlin") ||
                    t.startsWith("Lcom/google") || t.startsWith("Lcom/facebook")
                ) {
                    continue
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
                    val nl = method.name.lowercase()
                    try {
                        if (method.returnType == "Z" && method.parameterTypes.size <= 1) {
                            when {
                                nl.contains("issideload") || nl.contains("isunofficial") ||
                                    nl.contains("ispirated") || nl.contains("ismodified") ||
                                    nl.contains("needsupdate") || nl.contains("mustupdate") ||
                                    nl.contains("forceupdate") || nl.contains("shouldupdate") ||
                                    nl.contains("requireplay") || nl.contains("blocksideload") ||
                                    (nl.contains("update") && nl.contains("required")) -> {
                                    method.addInstructions(0, returnFalse)
                                    hits++
                                }
                                nl.contains("isofficial") || nl.contains("isfromplay") ||
                                    nl.contains("islicensed") || nl.contains("isverified") ||
                                    nl.contains("islegitimate") || nl.contains("installervalid") ||
                                    nl.contains("passesintegrity") ||
                                    (nl.contains("integrity") && nl.contains("ok")) ||
                                    (nl.contains("playstore") && (nl.startsWith("is") || nl.startsWith("has"))) ||
                                    (nl.contains("fromplay") && nl.startsWith("is")) -> {
                                    method.addInstructions(0, returnTrue)
                                    hits++
                                }
                            }
                        }
                        if (method.returnType == "V" && method.parameterTypes.size <= 2) {
                            if ((nl.contains("redirect") && (nl.contains("play") || nl.contains("store"))) ||
                                nl.contains("showplaystore") || nl.contains("openplaystore") ||
                                nl.contains("launchplaystore") || nl.contains("gotoplaystore") ||
                                (nl.contains("show") && nl.contains("integrity")) ||
                                (nl.contains("show") && nl.contains("install") && nl.contains("dialog")) ||
                                (nl.contains("show") && nl.contains("force") && nl.contains("update")) ||
                                (nl.contains("show") && nl.contains("update") && nl.contains("dialog"))
                            ) {
                                method.addInstructions(0, returnVoid)
                                hits++
                            }
                        }
                        if (method.returnType == "Ljava/lang/String;" &&
                            method.parameterTypes.isEmpty() &&
                            (nl.contains("installer") || nl.contains("installpackage") ||
                                nl.contains("installingpackage"))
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
