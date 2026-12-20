package app.dutchpharaoh.patches.gearslip.notifications

import app.dutchpharaoh.patches.shared.Constants.COMPATIBILITY_GEARSLIP
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.stringOption

private const val EXTENSION_CLASS = "Lapp/dutchpharaoh/extension/gearslip/QuietChatsPatch;"

/** `CarNotifications.post(notification, quiet)`: quiet adds it to the list without a popup. */
internal object PostNotificationFingerprint : Fingerprint(
    definingClass = "Lapp/seb3thehacker/gearslip/notify/CarNotifications;",
    name = "post",
    returnType = "V",
    parameters = listOf("Lapp/seb3thehacker/gearslip/notify/CarNotification;", "Z"),
)

@Suppress("unused")
val quietChatsPatch = patch(
    name = "Quiet chats",
    description = "Chats whose messages don't pop up on the car screen. They still go to the notifications " +
        "list (and the bell). Fill in the chat names, such as a WhatsApp group's name, separated by commas.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_GEARSLIP)

    extendWith("extensions/extension.mpe")

    val chats by stringOption(
        key = "quietChats",
        default = "",
        title = "Chats",
        description = "Chat names, separated by commas, for example: Football team, Family. Case doesn't matter.",
        required = false,
    )

    execute {
        val names = (chats ?: "").replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", " ")
        // p0 is the notification, p1 quiet; v0 is not yet in use at the start of the method.
        PostNotificationFingerprint.method.addInstructions(
            0,
            """
                const-string v0, "$names"
                invoke-static { p0, p1, v0 }, $EXTENSION_CLASS->quiet(Ljava/lang/Object;ZLjava/lang/String;)Z
                move-result p1
            """,
        )
    }
}
