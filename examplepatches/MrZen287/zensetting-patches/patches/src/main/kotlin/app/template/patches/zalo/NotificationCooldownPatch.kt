package app.template.patches.zalo

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags

// [Antigravity 2026-12-06] Ported from kazexor-patches NotificationCooldownPatch + Zen Settings options
private object NotificationCooldownPostFingerprint : Fingerprint(
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    parameters = listOf("I", "Landroid/app/Notification;", "L"),
    filters = listOf(
        string("notify_skipped"),
        string("uid_changed"),
        string("com.zing.zalo.intent.action.DELETE_NOTIFICATION"),
        string("com.zing.zalo.intent.action.OPEN_NOTIFICATION"),
        string("EXTRA_DATA_WRAP_NOTIFICATION_AUTO_CANCEL"),
    ),
)

@Suppress("unused")
val notificationCooldownPatch = bytecodePatch(
    name = "Chống dội thông báo (Cooldown)",
    description = "Tắt chuông và rung lặp lại khi một hội thoại hoặc nhóm dội nhiều tin liên tiếp trong khoảng thời gian tùy chỉnh ở Cài đặt Zen. Cuộc gọi đến không bao giờ bị tắt tiếng.",
    default = true,
) {
    dependsOn(zenSupportPatch)
    compatibleWith(Compatibility(
        name = "Zalo",
        packageName = "com.zing.zalo",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x0068FF,
        targets = listOf(AppTarget(version = "26.12.01")),
    ))

    dependsOn(nativeSignaturePatch)
    extendWith("extensions/extension.mpe")

    execute {
        registerApplied(PatchId.NOTIFICATION_COOLDOWN)
        check(NotificationCooldownPostFingerprint.matchAll(1..1).size == 1)
        val post = NotificationCooldownPostFingerprint.method
        check(post.parameters.map { it.type }.take(2) == listOf("I", "Landroid/app/Notification;"))
        post.addInstruction(
            0,
            "invoke-static/range {p1 .. p2}, $NOTIFICATION_COOLDOWN->apply(ILandroid/app/Notification;)V",
        )
        registerHooks(PatchId.NOTIFICATION_COOLDOWN, post)
        attachZenSettings("attachNotificationCooldown")
    }
}
