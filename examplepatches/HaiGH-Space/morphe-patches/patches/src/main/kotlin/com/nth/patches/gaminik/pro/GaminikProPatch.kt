package com.nth.patches.gaminik.pro

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import com.nth.patches.gaminik.bypasssecurity.gaminikBypassSecurityPatch
import com.nth.patches.gaminik.shared.GaminikConstants.COMPATIBILITY_GAMINIK

@Suppress("unused")
val gaminikProPatch = patch(
    name = "Unlock Pro & Bypass Login",
    description = "Unlocks active points/trial windows, bypasses login checks, and enables offline translation unlimited.",
    default = true
) {
    compatibleWith(COMPATIBILITY_GAMINIK)
    dependsOn(gaminikBypassSecurityPatch)

    execute {
        val returnTrueSmali = """
            const/4 v0, 0x1
            return v0
        """.trimIndent()

        listOf(
            GaminikEntitlementCheckFingerprint,
            GaminikProCheckFingerprint,
            GaminikProCheck2Fingerprint,
            GaminikPremiumCheckFingerprint,
            GaminikPointsTrialCheckFingerprint,
            GaminikTransGuardFingerprint,
            GaminikAiTransGuardFingerprint
        ).forEach { fingerprint ->
            try {
                fingerprint.method.addInstructions(0, returnTrueSmali)
            } catch (_: Throwable) {
                // Ignore if method signature varies across versions
            }
        }

        // Force login check to return true without mutating lv4.OooO0OO (avoids background-thread/observer crashes)
        try {
            GaminikLoginCheckFingerprint.method.addInstructions(0, returnTrueSmali)
        } catch (_: Throwable) {
            // Ignore if method signature varies
        }

        // Force entitlement setter parameter to PRO (oO0Ooooo.Ooooo0o)
        try {
            GaminikEntitlementSetterFingerprint.method.addInstructions(
                0,
                """
                    sget-object p0, LoO0Ooooo;->Ooooo0o:LoO0Ooooo;
                """.trimIndent()
            )
        } catch (_: Throwable) {
            // Ignore if method signature varies
        }

        // Force subscription period to LIFE_LONG (xb4.Oooooo0)
        try {
            GaminikSubPeriodFingerprint.method.addInstructions(
                0,
                """
                    sget-object v0, Lxb4;->Oooooo0:Lxb4;
                    return-object v0
                """.trimIndent()
            )
        } catch (_: Throwable) {
            // Ignore if method signature varies
        }

        // Force account level to PRO (oO0Ooooo.Ooooo0o)
        try {
            GaminikAccountLevelFingerprint.method.addInstructions(
                0,
                """
                    sget-object v0, LoO0Ooooo;->Ooooo0o:LoO0Ooooo;
                    return-object v0
                """.trimIndent()
            )
        } catch (_: Throwable) {
            // Ignore if method signature varies
        }

        // Force tm.OooOOoo() to return PRO (oO0Ooooo.Ooooo0o) only when called on lv4.OooO0OO
        try {
            GaminikTmLevelFingerprint.method.addInstructions(
                0,
                """
                    sget-object v0, Llv4;->OooO0OO:Ltm;
                    if-ne p0, v0, :not_entitlement
                    sget-object v0, LoO0Ooooo;->Ooooo0o:LoO0Ooooo;
                    return-object v0
                    :not_entitlement
                    nop
                """.trimIndent()
            )
        } catch (_: Throwable) {
            // Ignore if method signature varies
        }

        // Force subscription end time to distant future
        try {
            GaminikSubEndTimeFingerprint.method.addInstructions(
                0,
                """
                    const-wide v0, 0x7fffffffffffffffL
                    return-wide v0
                """.trimIndent()
            )
        } catch (_: Throwable) {
            // Ignore if method signature varies
        }
    }
}
