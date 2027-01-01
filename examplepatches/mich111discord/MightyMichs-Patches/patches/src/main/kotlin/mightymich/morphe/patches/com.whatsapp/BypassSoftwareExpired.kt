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
 * Soft-success. Server-side rejection of modified / very old builds can still
 * occur (see also Fix registration / OTP version block — issues #69, #74, #79, #118).
 */
@Suppress("unused")
val bypassSoftwareExpiredPatch = bytecodePatch(
    name = "Bypass software expired / force update",
    description = "Skips client-side software-expired, force-upgrade, and OTP " +
        "version-block dialogs (\"Something is wrong with your version…\"). " +
        "Soft-success. Use a current official base APK; pair with Fix registration / OTP.",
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
        val seenMethods = mutableSetOf<String>()

        val markers = listOf(
            "Something is wrong with your version of WhatsApp",
            "Please download the latest version from Google Play",
            "This version of WhatsApp is no longer supported",
            "SOFTWARE_EXPIRED",
            "software_expired",
            "SoftwareExpired",
            "SoftwareExpiration",
            "SoftwareExpirationManager",
            "SoftwareExpirationWaSharedPreferences",
            "dialog_software_expire_warning",
            "conversation/software-expired",
            "home/dialog software-expired",
            "not-allowed/software-expired",
            "handlesoftwareexpired",
            "handlerconnected/handlesoftwareexpired",
            "displaysoftwareexpired",
            "CustomForceUpgradeData",
            "CustomForceUpgradeDialog",
            "SoftwareExpiredDialogFragment",
            "CustomRegistrationBlockActivity",
            "showCustomFields",
            "force_upgrade",
            "ForceUpgrade",
            "isSoftwareExpired",
            "softwareExpired",
            "wrong_version",
            "wrong-version",
            "bad_version",
            "outdated_version",
            "version_too_old",
            "FAIL_NOT_ALLOWED",
        )

        for (marker in markers) {
            val defs = try {
                classDefByStrings(marker)
            } catch (_: Exception) {
                emptyList()
            }
            for (def in defs) {
                val t = def.type
                if (t.startsWith("Landroid") || t.startsWith("Landroidx") ||
                    t.startsWith("Ljava") || t.startsWith("Lkotlin") ||
                    t.startsWith("Lcom/google") || t.startsWith("Lcom/facebook/litho")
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
                    if (method.parameterTypes.size > 3) continue

                    val key = "${def.type}->${method.name}${method.parameterTypes}${method.returnType}"
                    if (!seenMethods.add(key)) continue

                    val n = method.name
                    val nl = n.lowercase()

                    try {
                        when {
                            method.returnType == "Z" && (
                                nl.contains("expired") ||
                                    nl.contains("forceupgrade") ||
                                    nl.contains("mustupgrade") ||
                                    nl.contains("shouldblock") ||
                                    nl.contains("isblocked") ||
                                    nl.contains("registrationblock") ||
                                    nl.contains("wrongversion") ||
                                    nl.contains("outdated") ||
                                    (nl.contains("software") && (nl.startsWith("is") || nl.startsWith("has") ||
                                        nl.startsWith("check"))) ||
                                    (nl.contains("version") && (nl.contains("block") || nl.contains("reject") ||
                                        nl.contains("deny") || nl.contains("fail")))
                                ) -> {
                                method.addInstructions(0, returnFalse)
                                hits++
                            }
                            method.returnType == "Z" && (
                                nl.contains("versionsupported") ||
                                    nl.contains("softwaresupported") ||
                                    nl.contains("canregister") ||
                                    nl.contains("registrationallowed") ||
                                    nl.contains("appversionallowed") ||
                                    nl.contains("clientallowed") ||
                                    nl.contains("versionvalid") ||
                                    nl.contains("isallowed") ||
                                    nl.contains("cancontinue") ||
                                    nl.contains("isvalidversion") ||
                                    nl.contains("isupported")
                                ) -> {
                                method.addInstructions(0, returnTrue)
                                hits++
                            }
                            method.returnType == "V" && method.parameterTypes.size <= 2 && (
                                nl.contains("handlesoftwareexpired") ||
                                    nl.contains("displaysoftwareexpired") ||
                                    nl.contains("showcustomfields") ||
                                    (nl.contains("show") && (
                                        nl.contains("expired") ||
                                            nl.contains("upgrade") ||
                                            nl.contains("force") ||
                                            (nl.contains("update") && nl.contains("dialog")) ||
                                            nl.contains("wrongversion") ||
                                            nl.contains("unsupported")
                                        )) ||
                                    (nl.contains("block") && nl.contains("regist") &&
                                        (nl.startsWith("show") || nl.startsWith("open") ||
                                            nl.startsWith("start") || nl.startsWith("launch"))) ||
                                    (nl.contains("software") && nl.contains("expir") &&
                                        (nl.startsWith("show") || nl.startsWith("handle") ||
                                            nl.startsWith("display")))
                                ) -> {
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
