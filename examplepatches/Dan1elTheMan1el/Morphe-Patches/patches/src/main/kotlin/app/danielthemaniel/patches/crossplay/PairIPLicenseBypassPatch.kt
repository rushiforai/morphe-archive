package app.danielthemaniel.patches.crossplay

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch

// =====================================================================================
// PairIP bypass — license-check variant (com.nytimes.wordgame 2.39.0)
//
// Crossplay ships the *license-check-only* flavor of PairIP: com.pairip.licensecheck.*
// plus the com.pairip.application.Application shim. There is NO libpairipcore.so, NO
// VMRunner and NO code virtualization, so this is far simpler than the Poke Genie case —
// no VM to kill, no string tables to restore, no native libs to rebuild.
//
// The entire check is initiated from exactly one place:
//
//   com.pairip.application.Application.attachBaseContext(Context)
//       -> LicenseClient.checkLicense(context)        <-- the only initiator
//       -> super.attachBaseContext(context)
//
// LicenseContentProvider is NOT registered in the manifest, so there is no second entry
// point and no repeated/background check that starts on its own. Neutralizing
// checkLicense() therefore stops the whole machine before it binds to the licensing
// service, so the paywall/error LicenseActivity and the app-shutdown path never run.
//
// This matters on a microG / de-Googled device (Daniel's setup): the Play licensing
// service the check binds to isn't present, so the stock check fails and the app would
// hard-exit even for a legitimately installed free app. Making the check a no-op is what
// lets a modded Crossplay build launch at all.
//
// Primary fix: checkLicense(Context) -> return-void.
// Defensive: in-place return stubs over the rest of the license family (resilient to
// minor PairIP revisions), mirroring the trusted pokegenie "nuke" pattern. Every method
// here is dead once checkLicense returns early, so stub return values are never consumed.
// =====================================================================================

private const val LICENSE_CLIENT   = "Lcom/pairip/licensecheck/LicenseClient;"
private const val LICENSE_ACTIVITY = "Lcom/pairip/licensecheck/LicenseActivity;"
private const val LICENSE_HELPER   = "Lcom/pairip/licensecheck/LicenseResponseHelper;"
private const val TRIAL_CLIENT     = "Lcom/pairip/licensecheck/TrialClient;"

@Suppress("unused")
val pairIpLicenseBypassPatch = patch(
    name = "PairIP bypass",
    description = "Neutralizes PairIP's Play-licensing check (the com.pairip.licensecheck " +
        "family). checkLicense() becomes a no-op, so the app never binds to the licensing " +
        "service and never shows the paywall/error screen or force-closes — required to run " +
        "a modded build, and on microG/de-Googled devices where the stock check always fails. " +
        "This build of Crossplay has no native PairIP VM, so nothing else needs touching.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CROSSPLAY)

    execute {
        // 1. The single chokepoint: make the license check do nothing. attachBaseContext
        //    still runs super normally; the check simply never fires.
        mutableClassDefBy(LICENSE_CLIENT).methods
            .first { it.name == "checkLicense" && it.returnType == "V" }
            .addInstructions(0, "return-void")

        // 2. Defensive in-place stubs over the rest of the family. Skips ctors; picks a
        //    return stub by return type. runCatching so an absent class in a future
        //    revision never fails the build.
        val classesToNeutralize = listOf(
            LICENSE_CLIENT, LICENSE_ACTIVITY, LICENSE_HELPER, TRIAL_CLIENT,
        )
        for (className in classesToNeutralize) {
            runCatching {
                val classDef = mutableClassDefBy(className)
                for (method in classDef.methods) {
                    if (method.name == "<init>" || method.name == "<clinit>") continue
                    // checkLicense already handled above; don't double-insert.
                    if (className == LICENSE_CLIENT && method.name == "checkLicense") continue
                    when (method.returnType) {
                        "V" -> method.addInstructions(0, "return-void")
                        "Z", "B", "S", "C", "I" -> method.addInstructions(
                            0,
                            """
                            const/4 v0, 0x0
                            return v0
                            """.trimIndent(),
                        )
                        "J" -> method.addInstructions(
                            0,
                            """
                            const-wide/16 v0, 0x0
                            return-wide v0
                            """.trimIndent(),
                        )
                        "F" -> method.addInstructions(
                            0,
                            """
                            const/4 v0, 0x0
                            return v0
                            """.trimIndent(),
                        )
                        "D" -> method.addInstructions(
                            0,
                            """
                            const-wide/16 v0, 0x0
                            return-wide v0
                            """.trimIndent(),
                        )
                        else -> if (method.returnType.startsWith("L") ||
                            method.returnType.startsWith("[")
                        ) {
                            method.addInstructions(
                                0,
                                """
                                const/4 v0, 0x0
                                return-object v0
                                """.trimIndent(),
                            )
                        }
                    }
                }
            }
        }
    }
}
