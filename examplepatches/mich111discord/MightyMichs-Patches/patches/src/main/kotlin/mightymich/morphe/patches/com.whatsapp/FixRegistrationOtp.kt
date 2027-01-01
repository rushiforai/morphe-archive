package mightymich.morphe.patches.com.whatsapp

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.AccessFlags

/**
 * Fix OTP / registration "Something is wrong with your version of WhatsApp"
 * (issues #69, #74, #79, #118).
 *
 * Two layers:
 *  1) Client UI / gates — software expired, force upgrade, registration block,
 *     wrong-version dialogs (same family as BypassSoftwareExpired).
 *  2) Registration error mapping — handlers that turn server reasons
 *     (not-allowed, software-expired, wrong version) into the OTP block dialog.
 *
 * Important limits (honest):
 *  - Meta's /v2/code endpoint also validates client version, APK cert hash and
 *    integrity. A heavily modified or very old base APK can still be rejected
 *    server-side; use a current official build (e.g. 2.26.48.x) as the patch base.
 *  - This patch cannot forge a valid Play Integrity JWS for a sideloaded APK.
 *
 * Soft-success: suppress local dialogs and permissive local gates where found.
 */
@Suppress("unused")
val fixRegistrationOtpPatch = bytecodePatch(
    name = "Fix registration / OTP version block",
    description = "Suppresses the \"Something is wrong with your version of WhatsApp\" " +
        "dialog and related registration blocks during OTP. Soft-success; use a " +
        "current base APK. Server-side rejection of modified builds may still apply.",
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
            "Something is wrong with your version of WhatsApp",
            "Please download the latest version from Google Play",
            "This version of WhatsApp is no longer supported",
            "This version of WhatsApp became out of date",
            "SOFTWARE_EXPIRED",
            "software_expired",
            "SoftwareExpirationManager",
            "SoftwareExpiredDialog",
            "CustomForceUpgradeDialog",
            "CustomForceUpgradeData",
            "not-allowed/software-expired",
            "handlerconnected/handlesoftwareexpired",
            "displaysoftwareexpired",
            "CustomRegistrationBlockActivity",
            "RegistrationBlock",
            "registration_block",
            "VerifyPhoneNumber",
            "requestCode",
            "RequestCode",
            "wrong_version",
            "wrong-version",
            "bad_version",
            "outdated_version",
            "version_too_old",
            "client_version",
            "FAIL_NOT_ALLOWED",
            "not-allowed",
            "RegisterPhone",
            "sendCode",
            "RequestSmsCode",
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
                    if (method.parameterTypes.size > 4) continue

                    val key = "${def.type}->${method.name}${method.parameterTypes}${method.returnType}"
                    if (!seen.add(key)) continue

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
                                        nl.contains("deny") || nl.contains("fail"))) ||
                                    nl.contains("shouldshowwrongversion") ||
                                    nl.contains("iswrongversion")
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
                                    nl.contains("isvalidversion")
                                ) -> {
                                method.addInstructions(0, returnTrue)
                                hits++
                            }
                            method.returnType == "V" && method.parameterTypes.size <= 3 && (
                                nl.contains("handlesoftwareexpired") ||
                                    nl.contains("displaysoftwareexpired") ||
                                    nl.contains("showcustomfields") ||
                                    (nl.contains("show") && (
                                        nl.contains("expired") ||
                                            nl.contains("upgrade") ||
                                            nl.contains("force") ||
                                            (nl.contains("update") && nl.contains("dialog")) ||
                                            nl.contains("wrongversion") ||
                                            nl.contains("unsupported") ||
                                            nl.contains("block")
                                        )) ||
                                    (nl.contains("block") && nl.contains("regist")) ||
                                    (nl.contains("software") && nl.contains("expir")) ||
                                    nl.contains("onregistrationblocked") ||
                                    nl.contains("handleregistrationerror")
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
