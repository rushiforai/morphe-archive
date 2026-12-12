package app.ilko.patches.reddit.notifications

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterWithin
import app.morphe.patcher.methodCall
import app.morphe.patcher.string

internal object NotificationSetGroupSummaryFingerprint : Fingerprint(
    returnType = "Landroid/app/Notification;",
    parameters = emptyList(),
    filters = listOf(
        methodCall(
            smali = "Landroid/app/Notification\$Builder;->setGroupSummary(Z)Landroid/app/Notification\$Builder;"
        )
    )
)

internal object CreateNotificationChannelsFingerprint : Fingerprint(
    filters = listOf(
        string("notifications"),
        methodCall(
            smali = "Landroid/app/NotificationChannel;-><init>(Ljava/lang/String;Ljava/lang/CharSequence;I)V",
            location = MatchAfterWithin(5)
        )
    )
)
