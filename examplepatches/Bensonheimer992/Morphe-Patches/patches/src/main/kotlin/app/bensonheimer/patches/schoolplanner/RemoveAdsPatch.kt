package app.bensonheimer.patches.schoolplanner

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.InstructionLocation.MatchBeforeImmediately
import app.morphe.patcher.Match
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.removeInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.methodCall
import app.morphe.patcher.newInstance
import app.morphe.patcher.opcode
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import app.morphe.patcher.util.returnEarly
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction20t
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction21t

private const val APP = "Ldaldev/android/gradehelper/"
private const val ACTIVITY = "Landroid/app/Activity;"

// Reuse the app's own empty UI branch, including the matching Compose group
// boundaries. No purchase state, preference or shared billing method is changed.
private fun Match.skipPromotion() {
    val index = instructionMatches.single { it.instruction.opcode == Opcode.IF_NEZ }.index
    val branch = method.getInstruction<BuilderInstruction21t>(index)
    method.replaceInstruction(index, BuilderInstruction20t(Opcode.GOTO_16, branch.target))
}

@Suppress("unused")
val removeAdsAndPremiumPromptsPatch = patch(
    name = "Remove ads and Premium prompts",
    description = "Stops full-screen ads and hides Premium offers on the home screen, in the drawer, " +
        "in Account and in Cloud Sync. Keeps subscription management and paid feature requirements unchanged."
) {
    compatibleWith(schoolPlanner)

    execute {
        val loadAd = Fingerprint(
            definingClass = "Lfi/c;",
            parameters = listOf("Landroid/content/Context;", "Z"),
            returnType = "V",
            filters = listOf(
                string("loadAd: FAILED because an ad is currently loading"),
                methodCall("Lcom/google/android/gms/ads/interstitial/InterstitialAd;", "load", returnType = "V")
            )
        ).match()
        val showAd = Fingerprint(
            definingClass = "Lfi/c;",
            parameters = listOf(ACTIVITY, "Z", "Z"),
            returnType = "V",
            filters = listOf(
                string("displayAd: FAILED because ad is not required"),
                methodCall("Lg8/c;", "show"),
                methodCall("Landroid/os/Handler;", "postDelayed")
            )
        ).match()
        val consent = Fingerprint(
            definingClass = "${APP}MainActivity;",
            name = "onCreate",
            parameters = listOf("Landroid/os/Bundle;"),
            returnType = "V",
            filters = listOf(
                string("getConsentInformation(...)"),
                methodCall("Lyc/c;", "requestConsentInfoUpdate", returnType = "V")
            )
        ).match()
        val drawer = drawerItem("G") // ADS (Remove ads)
        val home = Fingerprint(
            definingClass = "${APP}home/a;",
            returnType = "Ljava/util/List;",
            filters = listOf(
                string("pref_overview_premium_dismissed"),
                newInstance("${APP}home/a\$g;"),
                opcode(Opcode.IF_NEZ, MatchBeforeImmediately())
            )
        ).match()
        val account = Fingerprint(
            definingClass = "Lsk/a0;",
            name = "w",
            returnType = "V",
            filters = listOf(
                methodCall("Lsk/a0;", "z", returnType = "Z"),
                opcode(Opcode.IF_NEZ),
                methodCall("Lsk/h1;", "f", returnType = "V") // PremiumBannerView
            )
        ).match()
        val cloudSync = Fingerprint(
            definingClass = "Lsk/l0;",
            name = "f",
            returnType = "V",
            filters = listOf(
                methodCall("Lsk/l0;", "k", returnType = "Lcom/google/firebase/auth/FirebaseUser;"),
                methodCall("Lsk/l0;", "l", returnType = "Z"),
                opcode(Opcode.MOVE_RESULT, MatchAfterImmediately()),
                opcode(Opcode.IF_NEZ, MatchAfterImmediately()),
                newInstance("Lsk/l0\$e;")
            )
        ).match()

        loadAd.method.returnEarly()
        showAd.method.returnEarly()
        // Skip the ad consent request without recording a consent choice.
        consent.method.removeInstruction(consent.instructionMatches.last().index)
        drawer.removeDrawerItem()
        home.skipPromotion()
        account.skipPromotion()
        // Signed-out users branch to Sign in before this test. Later checks
        // still decide whether the actual sync controls are available.
        cloudSync.skipPromotion()
    }
}
