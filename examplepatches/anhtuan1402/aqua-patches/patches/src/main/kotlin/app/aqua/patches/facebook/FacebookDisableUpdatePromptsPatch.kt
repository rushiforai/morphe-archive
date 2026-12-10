package app.aqua.patches.facebook

import app.aqua.patches.shared.Constants.COMPATIBILITY_FACEBOOK
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction

private object FbAppManagerPresentFingerprint : Fingerprint(
    name = "isAppManagerPresentWithCorrectSignature",
    returnType = "Z",
    parameters = listOf(),
    filters = listOf(
        string("com.facebook.appmanager"),
    ),
)

@Suppress("unused")
val facebookDisableUpdatePromptsPatch = patch(
    name = "Disable update prompts",
    description = "Prevents Facebook from showing in-app update prompts or launching Play Store / AppManager upgrade flows.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_FACEBOOK)
    extendWith("extensions/extension.mpe")

    execute {
        registerFacebookSetting("disableUpdatePromptsRegistered")

        // 1. Suppress Oxygen AppManager update probe when enabled.
        check(FbAppManagerPresentFingerprint.matchAll(1..1).size == 1)
        FbAppManagerPresentFingerprint.method.addInstructions(
            0,
            """
                invoke-static {}, $FB_CLEAN_UI->shouldBlockUpdatePrompts()Z
                move-result v0
                if-eqz v0, :aqua_allow_appmanager
                const/4 v0, 0x0
                return v0
                :aqua_allow_appmanager
                nop
            """.trimIndent(),
        )

        // 2. Intercept Play Store / SelfUpdate intents in FbFragmentActivity.startActivity(Intent).
        val startAct = FbFragmentActivityStartActivityFingerprint.method
        // The injected code uses v0 as scratch; make sure it is a true local (never aliases p0/p1).
        check(startAct.implementation!!.registerCount - 2 >= 1) {
            "FbFragmentActivity.startActivity has no free local register"
        }
        val callSig = "$FB_CLEAN_UI->shouldBlockActivityIntent(Landroid/content/Intent;)Z"
        if (startAct.implementation!!.instructions.none {
                (it as? ReferenceInstruction)?.reference?.toString() == callSig
            }
        ) {
            startAct.addInstructions(
                0,
                """
                    invoke-static {p1}, $callSig
                    move-result v0
                    if-eqz v0, :aqua_allow_intent
                    return-void
                    :aqua_allow_intent
                    nop
                """.trimIndent(),
            )
        }
    }
}
