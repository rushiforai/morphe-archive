package app.zaxor.patches.zalo

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.patch

private object ChatListInterceptTouchFingerprint : Fingerprint(
    definingClass = "Lcom/zing/zalo/ui/widget/recyclerview/SwipeItemListView;",
    name = "onInterceptTouchEvent",
    returnType = "Z",
    parameters = listOf("Landroid/view/MotionEvent;"),
)

private object ChatListTouchFingerprint : Fingerprint(
    definingClass = "Lcom/zing/zalo/ui/widget/recyclerview/SwipeItemListView;",
    name = "onTouchEvent",
    returnType = "Z",
    parameters = listOf("Landroid/view/MotionEvent;"),
)

@Suppress("unused")
val autoHideKeyboardPatch = patch(
    name = "Auto-hide keyboard on scroll",
    description = "Opt-in toggle in Zaxor Settings to automatically dismiss the soft keyboard when scrolling through chat messages.",
    default = true,
) {
    compatibleWith(Compatibility(
        name = "Zalo",
        packageName = "com.zing.zalo",
        description = "Fast and reliable messaging, HD voice and video calls, file sharing, and social moments.",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x0068FF,
        targets = listOf(AppTarget(version = "26.12.01", minSdk = 32), AppTarget(version = null, minSdk = 26, isExperimental = true)),
    ))

    dependsOn(nativeSignaturePatch)
    extendWith("extensions/zalo.mpe")

    execute {
        registerApplied(PatchId.AUTO_HIDE_KEYBOARD_ON_SCROLL)
        check(ChatListInterceptTouchFingerprint.matchAll(1..1).size == 1)
        check(ChatListTouchFingerprint.matchAll(1..1).size == 1)
        val intercept = ChatListInterceptTouchFingerprint.method
        val touch = ChatListTouchFingerprint.method
        for (method in listOf(intercept, touch)) {
            method.addInstruction(
                0,
                "invoke-static/range {p0 .. p1}, $CHAT_OPTIONS->onChatListTouch(Landroid/view/View;Landroid/view/MotionEvent;)V",
            )
        }
        registerHooks(PatchId.AUTO_HIDE_KEYBOARD_ON_SCROLL, intercept, touch)
        attachZaxorSettings("attachAutoHideKeyboard")
    }
}
