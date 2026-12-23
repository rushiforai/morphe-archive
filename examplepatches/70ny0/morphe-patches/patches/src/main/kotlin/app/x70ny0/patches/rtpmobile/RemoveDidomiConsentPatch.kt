package app.x70ny0.patches.rtpmobile

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.AccessFlags

// Skips the Didomi privacy consent SDK. The class and method names are not obfuscated
// (io.didomi.sdk.Didomi), so these match on the exact signature. On the mobile build the UI
// methods take androidx.fragment.app.h (the obfuscated-but-named FragmentActivity).
//
// initialize and setupUI do nothing, both showPreferences overloads do nothing, isError and
// isReady report true and isNoticeVisible and shouldUserStatusBeCollected report false, so the
// app opens straight to its content with no consent prompt and no Didomi network traffic.
@Suppress("unused")
val removeDidomiConsentPatch = patch(
    name = "Remove Didomi consent screen",
    description = "Skips the first-run Didomi privacy consent and preferences screens, so the app " +
        "opens straight to its content with no consent prompt and no Didomi network traffic.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_RTP_MOBILE)

    execute {
        fun didomi(name: String, returnType: String, parameters: List<String>) =
            Fingerprint(
                definingClass = "Lio/didomi/sdk/Didomi;",
                name = name,
                accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
                returnType = returnType,
                parameters = parameters,
            )

        val fragmentActivity = "Landroidx/fragment/app/h;"

        didomi("initialize", "V", listOf("Landroid/app/Application;", "Lio/didomi/sdk/DidomiInitializeParameters;"))
            .method.addInstructions(0, "return-void")
        didomi("setupUI", "V", listOf(fragmentActivity)).method.addInstructions(0, "return-void")
        didomi("showPreferences", "V", listOf(fragmentActivity)).method.addInstructions(0, "return-void")
        didomi("showPreferences", "V", listOf(fragmentActivity, "Ljava/lang/String;"))
            .method.addInstructions(0, "return-void")

        didomi("isError", "Z", listOf()).method.addInstructions(0, "const/4 v0, 0x1\nreturn v0")
        didomi("isReady", "Z", listOf()).method.addInstructions(0, "const/4 v0, 0x1\nreturn v0")
        didomi("isNoticeVisible", "Z", listOf()).method.addInstructions(0, "const/4 v0, 0x0\nreturn v0")
        didomi("shouldUserStatusBeCollected", "Z", listOf())
            .method.addInstructions(0, "const/4 v0, 0x0\nreturn v0")
    }
}
