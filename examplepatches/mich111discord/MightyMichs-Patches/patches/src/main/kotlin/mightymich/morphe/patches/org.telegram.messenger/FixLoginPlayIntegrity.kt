package mightymich.morphe.patches.org.telegram.messenger

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.AccessFlags

/**
 * Fix Telegram phone login stuck spinner after re-sign (issue #80).
 *
 * On 13.4.6 login continues with auth.sendCode / requestFirebaseSms, which
 * depends on SafetyNet / Play Integrity. Re-signed builds fail:
 *  SAFETYNET_REQUESTFIREBASESMS_FALSE
 *  PLAYINTEGRITY_REQUESTFIREBASESMS_FALSE
 *  SAFETYNET_BASICINTEGRITY_FALSE / CTSPROFILEMATCH_FALSE
 *  PLAYINTEGRITY_TOKEN_NULL
 * so the next-arrow spinner stops and SMS never arrives.
 *
 * Soft-forces integrity-related boolean gates toward success and no-ops
 * pure failure handlers when identifiable. Soft-success — Telegram may still
 * fall back to normal SMS / call code types.
 */
@Suppress("unused")
val fixLoginPlayIntegrityPatch = bytecodePatch(
    name = "Fix login (Play Integrity / SafetyNet)",
    description = "Unsticks phone-number login after re-sign by softening " +
        "SafetyNet / Play Integrity gates used for Firebase SMS (issue #80). " +
        "Soft-success on 13.4.6.",
    default = true,
) {
    compatibleWith(TelegramCompatibility.TELEGRAM)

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
            "SAFETYNET_REQUESTFIREBASESMS",
            "PLAYINTEGRITY_REQUESTFIREBASESMS",
            "SAFETYNET_BASICINTEGRITY",
            "PLAYINTEGRITY",
            "requestFirebaseSms",
            "basicIntegrity",
            "ctsProfileMatch",
            "PlayIntegrity",
            "SafetyNet",
            "IntegrityManager",
            "IntegrityTokenRequest",
            "FIREBASE_SMS",
            "auth.sendCode",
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
                    t.startsWith("Lcom/google/android/gms")
                ) {
                    if (!t.contains("safetynet") && !t.contains("integrity") &&
                        !t.contains("telegram")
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
                    if (method.parameterTypes.size > 3) continue

                    val n = method.name
                    val nl = n.lowercase()
                    try {
                        if (method.returnType == "Z") {
                            when {
                                nl.contains("basicintegrity") || nl.contains("ctsprofile") ||
                                    nl.contains("requestfirebasesms") ||
                                    (nl.contains("integrity") && (nl.startsWith("is") || nl.startsWith("has") ||
                                        nl.startsWith("check") || nl.startsWith("get"))) ||
                                    nl.contains("allowfirebasesms") || nl.contains("cansendsms") -> {
                                    method.addInstructions(0, returnTrue)
                                    hits++
                                }
                                nl.contains("integrityfailed") || nl.contains("safetynetfailed") ||
                                    nl.contains("blocklogin") || nl.contains("mustverify") -> {
                                    method.addInstructions(0, returnFalse)
                                    hits++
                                }
                            }
                        }
                        if (method.returnType == "V" && method.parameterTypes.size <= 2) {
                            if (nl.contains("onintegrityfail") || nl.contains("handlesafetynet") ||
                                nl.contains("showintegrityerror") ||
                                (nl.contains("fail") && nl.contains("integrity"))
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
