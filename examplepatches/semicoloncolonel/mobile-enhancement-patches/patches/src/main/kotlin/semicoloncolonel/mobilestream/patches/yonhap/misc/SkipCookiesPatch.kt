package semicoloncolonel.mobilestream.patches.yonhap.misc

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import semicoloncolonel.mobilestream.patches.yonhap.shared.Constants

// Yonhap News English 1.1.01 shows a full-screen consent dialog on the first
// launch: "Access authorization guide for Yonhap News app". It asks to collect
// the device ID (Android_ID) for the breaking-news push service, and offers
// Agree and Disagree. The app says plainly that disagreeing only restricts
// breaking-news push notifications and leaves every other service working.
//
// IntroActivity.showCoach() shows the dialog when the WELCOME flag is still
// unset, which is only on the first launch, and otherwise goes straight on with
// getToken(). The Agree button goes on with push left on; the Disagree button
// saves USE_PUSH = false and then goes on. This patch takes the Disagree branch
// itself, so no analytics-style device-ID consent is given and the dialog never
// appears. It acts only while WELCOME is unset, so a later push choice made
// under Settings is left alone.

private const val INTRO_ACTIVITY = "Lkr/co/yna/multilingual/activity/IntroActivity;"
private const val POPUP_DIALOG = "Lkr/co/yna/multilingual/dialog/PopupDialog;"
private const val SHARED_DATA = "Lkr/co/yna/multilingual/common/SharedData;"
private const val SHARED_DATA_TYPE = "Lkr/co/yna/multilingual/common/SharedData\$Type;"

private fun MethodReference?.isCall(definingClass: String, name: String) =
    this != null && this.definingClass == definingClass && this.name == name

// The method that puts up the consent dialog: the IntroActivity method that both
// builds the PopupDialog and, on the other branch, calls getToken. No other
// IntroActivity method does both, so this holds even if the method is renamed.
internal object ShowConsentFingerprint : Fingerprint(
    returnType = "V",
    parameters = emptyList(),
    custom = { method, classDef ->
        classDef.type == INTRO_ACTIVITY &&
            method.implementation?.instructions?.let { instructions ->
                var buildsDialog = false
                var callsGetToken = false
                instructions.forEach {
                    val reference = (it as? ReferenceInstruction)?.reference as? MethodReference
                    if (reference.isCall(POPUP_DIALOG, "<init>")) buildsDialog = true
                    if (reference.isCall(INTRO_ACTIVITY, "getToken")) callsGetToken = true
                }
                buildsDialog && callsGetToken
            } == true
    },
)

@Suppress("unused")
val skipCookiesPatch = bytecodePatch(
    name = "Skip cookies",
    description = "Declines the first-launch screen that asks to collect your device ID for push " +
        "notifications, without showing it, so no device-ID consent is given and the screen never appears. " +
        "Breaking-news push notifications stay off, as they would after tapping Disagree; every other part " +
        "of the app is unaffected.",
) {
    category("Privacy")
    compatibleWith(Constants.COMPATIBILITY)

    execute {
        ShowConsentFingerprint.method.apply {
            // showCoach() reads the WELCOME flag into a register and branches on
            // it. We re-read it ourselves: when it is already set this is not the
            // first launch, so we jump to the original code and change nothing.
            // When it is unset we take the app's own Disagree outcome, save
            // USE_PUSH = false and go on with getToken(), so the dialog is skipped.
            addInstructionsWithLabels(
                0,
                """
                    sget-object v0, $SHARED_DATA_TYPE->WELCOME:$SHARED_DATA_TYPE
                    invoke-virtual { v0 }, $SHARED_DATA_TYPE->name()Ljava/lang/String;
                    move-result-object v0
                    iget-object v1, p0, $INTRO_ACTIVITY->mContext:Landroid/content/Context;
                    sget-object v2, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;
                    invoke-static { v1, v0, v2 }, $SHARED_DATA->getSharedData(Landroid/content/Context;Ljava/lang/String;Ljava/lang/Object;)Ljava/lang/Object;
                    move-result-object v0
                    check-cast v0, Ljava/lang/Boolean;
                    invoke-virtual { v0 }, Ljava/lang/Boolean;->booleanValue()Z
                    move-result v0
                    if-nez v0, :msp_orig
                    iget-object v0, p0, $INTRO_ACTIVITY->mContext:Landroid/content/Context;
                    sget-object v1, $SHARED_DATA_TYPE->USE_PUSH:$SHARED_DATA_TYPE
                    invoke-virtual { v1 }, $SHARED_DATA_TYPE->name()Ljava/lang/String;
                    move-result-object v1
                    sget-object v2, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;
                    invoke-static { v0, v1, v2 }, $SHARED_DATA->saveSharedData(Landroid/content/Context;Ljava/lang/String;Ljava/lang/Object;)Z
                    invoke-direct { p0 }, $INTRO_ACTIVITY->getToken()V
                    return-void
                """,
                ExternalLabel("msp_orig", getInstruction(0)),
            )
        }
    }
}
