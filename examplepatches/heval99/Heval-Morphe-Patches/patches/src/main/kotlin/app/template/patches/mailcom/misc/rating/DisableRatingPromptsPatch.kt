package app.template.patches.mailcom.misc.rating

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.literal
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.returnEarly
import app.template.patches.shared.Constants.COMPATIBILITY_MAILCOM
import com.android.tools.smali.dexlib2.Opcode

// MailListModuleAdapterImpl.shouldStartInAppFlow: true at most once per 30 s. On a MailSentEvent,
// MailListFragment reads it through the MailListModuleAdapter interface and then calls
// launchInAppReviewFlow, the app's only Play review request. Up to 9.20.2 it delegated to
// InAppRatingManager.canRequestInAppReviewFlow; R8 inlined that into this method since 9.21.2.
// 9.23.4 obfuscates the method, class and field names, so the anchor is the body itself: a no-arg
// boolean that reads the last request time, adds 30000 ms, compares it with currentTimeMillis and
// stores the new time (unique in 9.22.1 and 9.23.4; the interface declaration has no body).
internal object ShouldStartInAppFlowFingerprint : Fingerprint(
    returnType = "Z",
    parameters = listOf(),
    filters = listOf(
        opcode(Opcode.IGET_WIDE),
        literal(30000),
        methodCall(definingClass = "Ljava/lang/System;", name = "currentTimeMillis"),
        opcode(Opcode.IPUT_WIDE),
    ),
    custom = { method, _ -> method.implementation != null },
)

@Suppress("unused")
val disableRatingPromptsPatch = bytecodePatch(
    name = "Disable rating prompts",
    description = "Disables the rating prompt.",
) {
    compatibleWith(COMPATIBILITY_MAILCOM)

    execute {
        ShouldStartInAppFlowFingerprint.method.returnEarly(false)
    }
}
