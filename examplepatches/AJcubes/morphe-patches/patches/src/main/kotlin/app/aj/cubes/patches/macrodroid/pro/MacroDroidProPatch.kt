package app.aj.cubes.patches.macrodroid.pro

import app.aj.cubes.patches.shared.Constants.MACRODROID_COMPATIBILITY
import app.aj.cubes.patches.shared.gms.gmsCorePatch
import app.aj.cubes.patches.shared.installer.spoofInstallSourcePatch
import app.aj.cubes.patches.shared.signature.spoofSignatureVerificationPatch
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch

private fun <T> resolveQuiet(block: () -> T): T? = runCatching(block).getOrNull()

@Suppress("unused")
val macroDroidProPatch = bytecodePatch(
    name = "Unlock Pro",
    description = "Unlocks Pro for MacroDroid - Device Automation",
) {
    compatibleWith(MACRODROID_COMPATIBILITY)

    dependsOn(
        spoofSignatureVerificationPatch,
        spoofInstallSourcePatch,
        gmsCorePatch,
    )

    execute {
        val addDaysGetter = resolveQuiet { AddDaysHelperGetterFingerprint.method }
        if (addDaysGetter == null) println("[MacroDroidProPatch] FAIL AddDaysActivity.t1")

        val dashboardGetter = resolveQuiet { DashboardPremiumGetterFingerprint.method }
        if (dashboardGetter == null) println("[MacroDroidProPatch] FAIL HomeDashboardFragment.p")

        val resolverMethod = resolveQuiet { ProStatusResolverFingerprint.method }
        if (resolverMethod != null) {
            val rawReturn = resolverMethod.returnType
            if (rawReturn.startsWith("L") && rawReturn.endsWith(";")) {
                val baseType = rawReturn.dropLast(1)
                val proStateField = "$baseType\$c;->a:$baseType\$c;"
                resolverMethod.addInstructions(
                    0,
                    """
                        sget-object v0, $proStateField
                        return-object v0
                    """.trimIndent(),
                )
            } else {
                println("[MacroDroidProPatch] FAIL ProStatusResolver returnType=$rawReturn")
            }
        } else {
            println("[MacroDroidProPatch] FAIL ProStatusResolver")
        }

        val tamperMethod = resolveQuiet { TamperCheckFingerprint.method }
        if (tamperMethod != null) {
            tamperMethod.addInstructions(
                0,
                """
                    const/4 v0, 0x0
                    return v0
                """.trimIndent(),
            )
        } else {
            println("[MacroDroidProPatch] FAIL TamperCheck")
        }

        val tamperFlagMethod = resolveQuiet { TamperFlagFingerprint.method }
        if (tamperFlagMethod != null) {
            tamperFlagMethod.addInstructions(
                0,
                """
                    const/4 v0, 0x1
                    return v0
                """.trimIndent(),
            )
        } else {
            println("[MacroDroidProPatch] FAIL TamperFlag")
        }

        val limitFreeUseMethod = resolveQuiet { LimitFreeUseFingerprint.method }
        if (limitFreeUseMethod != null) {
            limitFreeUseMethod.addInstructions(
                0,
                """
                    const/4 v0, 0x1
                    return v0
                """.trimIndent(),
            )
        } else {
            println("[MacroDroidProPatch] FAIL LimitFreeUse")
        }

        val homeResumeMethod = resolveQuiet { HomeScreenOnResumeFingerprint.method }
        if (homeResumeMethod != null) {
            homeResumeMethod.addInstructions(
                0,
                """
                    invoke-static {p0}, Landroid/preference/PreferenceManager;->getDefaultSharedPreferences(Landroid/content/Context;)Landroid/content/SharedPreferences;
                    move-result-object v0
                    invoke-interface {v0}, Landroid/content/SharedPreferences;->edit()Landroid/content/SharedPreferences${'$'}Editor;
                    move-result-object v0
                    const-string v1, "svw"
                    const/4 v2, 0x0
                    invoke-interface {v0, v1, v2}, Landroid/content/SharedPreferences${'$'}Editor;->putBoolean(Ljava/lang/String;Z)Landroid/content/SharedPreferences${'$'}Editor;
                    invoke-interface {v0}, Landroid/content/SharedPreferences${'$'}Editor;->apply()V
                """.trimIndent(),
            )
        } else {
            println("[MacroDroidProPatch] FAIL NewHomeScreenActivity.onResume")
        }
    }
}
