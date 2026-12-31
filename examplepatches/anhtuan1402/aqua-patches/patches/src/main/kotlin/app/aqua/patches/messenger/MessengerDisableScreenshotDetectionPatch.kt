package app.aqua.patches.messenger

import app.aqua.patches.shared.Constants.COMPATIBILITY_MESSENGER
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string

private object ThreadScreenshotDetectorTriggerFingerprint : Fingerprint(
    definingClass = "Lcom/facebook/messaging/screenshotdetection/ThreadScreenshotDetector;",
    returnType = "V",
    parameters = emptyList(),
    custom = { method, _ ->
        method.name != "<init>" && method.name != "<clinit>" &&
            (method.implementation?.instructions?.count() ?: 0) > 2
    },
)

private object ScreenshotContentObserverOnChangeFingerprint : Fingerprint(
    definingClass = "Lcom/facebook/screenshot/ScreenshotContentObserver;",
    name = "onChange",
    returnType = "V",
    parameters = listOf("Z", "Landroid/net/Uri;"),
)

private object Android14ScreenCaptureCheckFingerprint : Fingerprint(
    returnType = "Z",
    filters = listOf(
        string("android.permission.DETECT_SCREEN_CAPTURE"),
    ),
)

private object RegisterScreenCaptureCallbacksFingerprint : Fingerprint(
    returnType = "V",
    parameters = emptyList(),
    filters = listOf(
        methodCall(
            definingClass = "Landroid/app/Activity;",
            name = "registerScreenCaptureCallback",
        ),
        // 593 moved the recording permission lookup to a separate method.
    ),
    custom = { method, _ ->
        method.definingClass == Android14ScreenCaptureCheckFingerprint.classDef.type
    },
)

@Suppress("unused")
val messengerDisableScreenshotDetectionPatch = patch(
    name = "Disable screenshot detection",
    description = "Prevent Messenger from detecting screenshots or screen recordings and notifying the other " +
        "person in Vanish Mode or E2EE chats (toggleable live in Aqua Settings).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    extendWith("extensions/extension.mpe")

    execute {
        val guardVoid = """
            invoke-static {}, $MESSENGER_PRIVACY->disableScreenshotDetection()Z
            move-result v0
            if-eqz v0, :aqua_continue
            return-void
            :aqua_continue
            nop
        """.trimIndent()

        // 1. ThreadScreenshotDetector callback trigger
        check(ThreadScreenshotDetectorTriggerFingerprint.matchAll(1..1).size == 1)
        ThreadScreenshotDetectorTriggerFingerprint.method.addInstructions(0, guardVoid)

        // 2. Legacy MediaStore ScreenshotContentObserver.onChange
        check(ScreenshotContentObserverOnChangeFingerprint.matchAll(1..1).size == 1)
        ScreenshotContentObserverOnChangeFingerprint.method.addInstructions(0, guardVoid)

        // 3. Android 14+ DETECT_SCREEN_CAPTURE check -> return false when disabled
        check(Android14ScreenCaptureCheckFingerprint.matchAll(1..1).size == 1)
        Android14ScreenCaptureCheckFingerprint.method.addInstructions(
            0,
            """
                invoke-static {}, $MESSENGER_PRIVACY->disableScreenshotDetection()Z
                move-result v0
                if-eqz v0, :aqua_continue
                const/4 v0, 0x0
                return v0
                :aqua_continue
                nop
            """.trimIndent(),
        )

        // 4. Android 14/15 screen capture & screen recording listener registration -> skip completely
        check(RegisterScreenCaptureCallbacksFingerprint.matchAll(1..1).size == 1)
        RegisterScreenCaptureCallbacksFingerprint.method.addInstructions(0, guardVoid)

        attachMessengerSettings("attachScreenshotDetection")
    }
}
