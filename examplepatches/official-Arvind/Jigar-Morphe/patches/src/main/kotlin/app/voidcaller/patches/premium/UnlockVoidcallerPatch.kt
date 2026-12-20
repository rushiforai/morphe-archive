/*
 * Copyright © 2026 Arvind Ji (Jigar Morphe)
 * https://github.com/official-Arvind/Jigar-Morphe
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */

package app.voidcaller.patches.premium

import app.jigar.patches.universal.addMenuFlag
import app.jigar.patches.universal.menuPatch
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.voidcaller.patches.shared.Constants.COMPATIBILITY_VOIDCALLER
import com.android.tools.smali.dexlib2.AccessFlags

private val isPremiumFingerprint = Fingerprint(
    definingClass = "Lcom/voidware/voidcaller/utils/AppPreferences;",
    returnType = "Z",
    parameters = listOf("Landroid/content/Context;"),
    strings = listOf("is_premium", "is_auto_donated_via_sheet"),
    custom = { method, _ -> AccessFlags.STATIC.isSet(method.accessFlags) },
)

private val getPremiumTypeFingerprint = Fingerprint(
    definingClass = "Lcom/voidware/voidcaller/utils/AppPreferences;",
    returnType = "Ljava/lang/String;",
    parameters = listOf("Landroid/content/Context;"),
    strings = listOf("voidcaller_settings", "premium_type"),
    custom = { method, _ -> AccessFlags.STATIC.isSet(method.accessFlags) },
)

private val revokePremiumFingerprint = Fingerprint(
    definingClass = "Lcom/voidware/voidcaller/utils/PremiumManager;",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;"),
    strings = listOf("Revoking premium access"),
    custom = { method, _ -> AccessFlags.STATIC.isSet(method.accessFlags) },
)

private val noActivePurchasesRestoreFingerprint = Fingerprint(
    strings = listOf("No active purchases found during restore"),
)

private val voidcallerPremiumFlag = resourcePatch {
    execute {
        document("AndroidManifest.xml").use { it.addMenuFlag("app.jigar.menu.vcpremium") }
    }
}

@Suppress("unused")
val unlockVoidcallerPremiumPatch = bytecodePatch(
    name = "Unlock Voidcaller Premium",
    description = "Forces AppPreferences premium status true with lifetime tier and blocks premium revocation.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_VOIDCALLER)
    dependsOn(menuPatch, voidcallerPremiumFlag)

    execute {
        isPremiumFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x1
                return v0
            """,
        )

        getPremiumTypeFingerprint.method.addInstructions(
            0,
            """
                const-string v0, "lifetime"
                return-object v0
            """,
        )

        revokePremiumFingerprint.methodOrNull?.addInstructions(0, "return-void")

        noActivePurchasesRestoreFingerprint.methodOrNull?.let { method ->
            if (method.returnType == "V") {
                method.addInstructions(0, "return-void")
            }
        }
    }
}
