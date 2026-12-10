package app.aqua.patches.messenger

import app.aqua.patches.shared.Constants.COMPATIBILITY_MESSENGER
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string

private object FriendsInboxTrayKillSwitchFingerprint : Fingerprint(
    returnType = "Z",
    parameters = emptyList(),
    filters = listOf(
        string("com.facebook.messaging.friendsinboxunit.plugins.inboxunit.FriendsInboxUnitKillSwitch"),
        string("messaging.friendsinboxunit.inboxunit.itemsupplier.FriendsInboxUnitItemSupplierImplementation"),
    ),
)

@Suppress("unused")
val messengerHideTrayAndTabsPatch = patch(
    name = "Hide Stories tray and extra tabs",
    description = "Optionally hide the top Stories / Notes / Active Now tray and extra bottom navigation tabs " +
        "(Stories, Calls, People, Games) from Aqua Settings.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    extendWith("extensions/extension.mpe")

    execute {
        // 1. Allow disabling the Friends / Stories / Notes top tray cleanly at its plugin killswitch.
        check(FriendsInboxTrayKillSwitchFingerprint.matchAll(1..1).size == 1)
        FriendsInboxTrayKillSwitchFingerprint.method.addInstructions(
            0,
            """
                invoke-static {}, $MESSENGER_CLEAN_UI->hideStoriesTray()Z
                move-result v0
                if-eqz v0, :aqua_show_tray
                const/4 v0, 0x0
                return v0
                :aqua_show_tray
                nop
            """.trimIndent(),
        )

        // 2. Hook M4TabNavigationFragment tab-list builder for customizable bottom tab hiding.
        ensureTabFilterHooked()

        attachMessengerSettings("attachHideTrayAndTabs")
    }
}
