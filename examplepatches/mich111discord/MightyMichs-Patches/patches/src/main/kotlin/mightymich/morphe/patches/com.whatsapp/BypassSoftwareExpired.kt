package mightymich.morphe.patches.com.whatsapp

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.AccessFlags

/**
 * Bypass WhatsApp client-side software expired / force-update / registration block.
 * Issues #69, #73, #74, #79.
 * Expanded anchors for 2.26.46.x / 2.26.47.x. Soft-success.
 */
@Suppress("unused")
val bypassSoftwareExpiredPatch = bytecodePatch(
    name = "Bypass software expired / force update",
    description = "Skips client-side software-expired, force-upgrade, and registration " +
        "version-block dialogs so OTP is less likely to fail on version. Soft-success. " +
        "Prefer a current base APK (2.26.46.82+ / 2.26.47.82).",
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
            "software_expired",
            "SOFTWARE_EXPIRED",
            "SoftwareExpired",
            "dialog_software_expire_warning",
            "CustomForceUpgradeDialog",
            "CustomForceUpgradeData",
            "SoftwareExpiredDialog",
            "DisplayExceptionDialogFactory",
            "SoftwareExpiredDialogFragment",
            "CustomRegistrationBlockActivity",
            "SoftwareExpirationWaSharedPreferences",
            "handlesoftwareexpired",
            "not-allowed/software-expired",
            "This version of WhatsApp is no longer supported",
            "client_version_upgrade_timestamp",
            "software/expiration/suppress/24h",
        )

        val falseNames = setOf(
            "isSoftwareExpired", "isExpired", "isClientExpired",
            "isForceUpgrade", "isForceUpdate", "shouldForceUpgrade",
            "shouldForceUpdate", "mustUpgrade", "mustUpdate",
            "isUpdateRequired", "isUpgradeRequired", "isSoftExpired",
            "isHardExpired", "softwareExpired", "forceUpgrade", "forceUpdate",
            "isRegistrationBlocked", "shouldBlockRegistration",
            "isVersionBlocked", "isClientBlocked",
        )
        val trueNames = setOf(
            "isSoftwareSupported", "isVersionSupported", "isClientSupported",
            "canRegister", "isRegistrationAllowed", "isAllowed", "isAppVersionAllowed",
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
                    t.startsWith("Lcom/google")
                ) continue
                if (AccessFlags.INTERFACE.isSet(def.accessFlags)) continue

                val clazz = try {
                    mutableClassDefBy(def)
                } catch (_: Exception) {
                    continue
                }

                for (method in clazz.methods) {
                    if (AccessFlags.ABSTRACT.isSet(method.accessFlags)) continue
                    if (AccessFlags.NATIVE.isSet(method.accessFlags)) continue
                    if (method.parameterTypes.size > 1) continue

                    val key = "${clazz.type}->${method.name}${method.parameterTypes}${method.returnType}"
                    if (!seenMethods.add(key)) continue

                    val n = method.name
                    val nl = n.lowercase()
                    try {
                        when {
                            method.returnType == "Z" && (
                                n in falseNames ||
                                    nl.contains("softwareexpired") ||
                                    nl.contains("forceupgrade") ||
                                    nl.contains("forceupdate") ||
                                    (nl.contains("expired") && (nl.startsWith("is") || nl.startsWith("has") || nl.startsWith("get"))) ||
                                    (nl.contains("upgrade") && (nl.startsWith("should") || nl.startsWith("must") || nl.startsWith("is"))) ||
                                    (nl.contains("block") && nl.contains("regist")) ||
                                    nl.contains("versionblocked")
                                ) -> {
                                method.addInstructions(0, returnFalse)
                                hits++
                            }
                            method.returnType == "Z" && (
                                n in trueNames ||
                                    nl.contains("versionsupported") ||
                                    nl.contains("softwaresupported") ||
                                    nl.contains("canregister") ||
                                    nl.contains("registrationallowed") ||
                                    nl.contains("appversionallowed")
                                ) -> {
                                method.addInstructions(0, returnTrue)
                                hits++
                            }
                            method.returnType == "V" && method.parameterTypes.isEmpty() && (
                                (nl.contains("show") && (
                                    nl.contains("expired") || nl.contains("upgrade") ||
                                        nl.contains("update") || nl.contains("force")
                                    )) ||
                                    nl.contains("handlesoftwareexpired") ||
                                    nl.contains("showcustomfields") ||
                                    (nl.contains("block") && nl.contains("regist") && nl.startsWith("show"))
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
    }
}
