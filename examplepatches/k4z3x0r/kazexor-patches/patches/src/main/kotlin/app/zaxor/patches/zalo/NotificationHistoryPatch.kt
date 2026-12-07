package app.zaxor.patches.zalo

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags

// Zalo's centralized notification poster, invoked with (int id, Notification, ...) before NotificationManager.notify.
private object NotificationHistoryPostFingerprint : Fingerprint(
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
val notificationHistoryPatch = patch(
    name = "Notification history",
    description = "Opt-in local notification log (up to 500 entries per account) with search, category filters, copy, and JSON export in Zaxor Settings.",
    default = true,
) {
    compatibleWith(Compatibility(
        name = "Zalo",
        packageName = "com.zing.zalo",
        description = "Fast and reliable messaging, HD voice and video calls, file sharing, and social moments.",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x0068FF,
        targets = listOf(AppTarget(version = "26.12.01", minSdk = 32)),
    ))

    dependsOn(nativeSignaturePatch)
    extendWith("extensions/zalo.mpe")

    execute {
        registerApplied(PatchId.NOTIFICATION_HISTORY)
        check(NotificationHistoryPostFingerprint.matchAll(1..1).size == 1)
        val post = NotificationHistoryPostFingerprint.method
        check(post.parameters.map { it.type }.take(2) == listOf("I", "Landroid/app/Notification;"))
        post.addInstruction(
            0,
            "invoke-static/range {p1 .. p2}, $NOTIFICATION_HISTORY->record(ILandroid/app/Notification;)V",
        )
        registerHooks(PatchId.NOTIFICATION_HISTORY, post)
        attachZaxorSettings("attachNotificationHistory")
    }
}
