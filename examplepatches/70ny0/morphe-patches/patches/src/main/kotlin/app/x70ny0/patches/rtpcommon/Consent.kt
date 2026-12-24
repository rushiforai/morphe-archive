package app.x70ny0.patches.rtpcommon

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import com.android.tools.smali.dexlib2.AccessFlags

private const val DIDOMI = "Lio/didomi/sdk/Didomi;"

/**
 * No-ops the Didomi consent SDK, shared by the RTP Play TV and mobile builds. The class and method
 * names are not obfuscated (io.didomi.sdk.Didomi), so these match on the exact signature.
 *
 * [fragmentActivity] is the type of the UI methods' Activity parameter, which differs between the
 * two builds: The TV build declares it as the bare object type "L", the mobile build as the
 * obfuscated-but-named androidx.fragment.app FragmentActivity.
 *
 * initialize, setupUI and both showPreferences overloads do nothing, isError and isReady report
 * true and isNoticeVisible and shouldUserStatusBeCollected report false, so the app opens straight
 * to its content with no consent prompt and no Didomi network traffic.
 */
internal fun removeDidomiConsent(fragmentActivity: String) {
    fun didomi(name: String, returnType: String, parameters: List<String>) =
        Fingerprint(
            definingClass = DIDOMI,
            name = name,
            accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
            returnType = returnType,
            parameters = parameters,
        )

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
