package mightymich.morphe.patches.com.whatsapp

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.AccessFlags

/**
 * Bypass WhatsApp client-side "software expired" / force-update / registration block.
 *
 * Confirmed on 2.26.48.72 (versionCode 264807200):
 *  - "Something is wrong with your version of WhatsApp. %s"
 *  - "Please download the latest version from Google Play."
 *  - SOFTWARE_EXPIRED / software_expired
 *  - SoftwareExpirationManager / SoftwareExpiration
 *  - CustomForceUpgradeData / CustomForceUpgradeDialog
 *  - DisplayExceptionDialogFactory$SoftwareExpiredDialogFragment
 *  - CustomRegistrationBlockActivity / showCustomFields
 *  - ConnectionThread/connect/not-allowed/software-expired
 *  - MessageHandlerCallback/.../handlesoftwareexpired
 *  - home/dialog software-expired, conversation/software-expired
 *
 * Soft-success. Server-side rejection of very old builds can still occur.
 */
@Suppress("unused")
val bypassSoftwareExpiredPatch = bytecodePatch(
    name = "Bypass software expired / force update",
    description = "Skips client-side software-expired, force-upgrade, and OTP " +
        "version-block dialogs on 2.26.48.x (\"Something is wrong with your version…\"). " +
        "Soft-success. Keep a current base APK.",
    default = true,
) {
    compatibleWith(WhatsAppCompatibility.WHATSAPP)

    execute {
        val returnFalse = """
            const/4 v0, 0x0
            return v0
        """
        val returnTrue = """
            const/4 v0, 0x1
            return v0
        """
        val returnVoid = """
            return-void
        """

        var hits = 0
        val seen = mutableSetOf<String>()
        val markers = listOf(
            "SOFTWARE_EXPIRED",
            "software_expired",
            "SoftwareExpiration",
            "SoftwareExpirationManager",
            "CustomForceUpgradeData",
            "CustomForceUpgradeDialog",
            "SoftwareExpiredDialogFragment",
            "CustomRegistrationBlockActivity",
            "showCustomFields",
            "handlesoftwareexpired",
            "not-allowed/software-expired",
            "Something is wrong with your version",
            "download the latest version from Google Play",
            "force_upgrade",
            "ForceUpgrade",
            "isSoftwareExpired",
            "softwareExpired",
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
                    t.startsWith("Lcom/google")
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

                    val n = method.name
                    val nl = n.lowercase()
                    try {
                        if (method.returnType == "Z" && method.parameterTypes.size <= 2) {
                            when {
                                nl.contains("expired") || nl.contains("forceupgrade") ||
                                    nl.contains("mustupgrade") || nl.contains("shouldblock") ||
                                    nl.contains("isblocked") || nl.contains("registrationblock") ||
                                    (nl.contains("software") && (nl.startsWith("is") || nl.startsWith("has") ||
                                        nl.startsWith("check"))) -> {
                                    method.addInstructions(0, returnFalse)
                                    hits++
                                }
                                nl.contains("isallowed") || nl.contains("cancontinue") ||
                                    nl.contains("isvalidversion") || nl.contains("isupported") -> {
                                    method.addInstructions(0, returnTrue)
                                    hits++
                                }
                            }
                        }
                        if (method.returnType == "V" && method.parameterTypes.size <= 3) {
                            if (nl.contains("show") && (nl.contains("expired") || nl.contains("upgrade") ||
                                    nl.contains("force") || nl.contains("block")) ||
                                nl.contains("handlesoftwareexpired") ||
                                nl.contains("showcustomfields") ||
                                nl.contains("displayexception") && nl.contains("expired")
                            ) {
                                method.addInstructions(0, returnVoid)
                                hits++
                            }
                        }
                    } catch (_: Exception) {
                    }
                }
            }
        }
        // Soft-success
    }
}
