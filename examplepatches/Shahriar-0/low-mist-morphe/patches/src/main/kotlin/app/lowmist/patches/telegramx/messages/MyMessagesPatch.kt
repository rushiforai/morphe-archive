package app.lowmist.patches.telegramx.messages

import app.lowmist.patches.shared.Constants.COMPATIBILITY_TELEGRAM_X
import app.lowmist.patches.telegramx.misc.menu.addMenuItem
import app.lowmist.patches.telegramx.misc.menu.menuHookPatch
import app.lowmist.patches.telegramx.misc.settings.addId
import app.lowmist.patches.telegramx.misc.settings.addStrings
import app.lowmist.patches.telegramx.misc.settings.settingsPatch
import app.lowmist.patches.telegramx.misc.tdlib.tdlibHookPatch
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch

private operator fun <T> List<T>.component6() = this[5]
private operator fun <T> List<T>.component7() = this[6]

@Suppress("unused")
val myMessagesPatch = patch(
    name = "My messages",
    description = "Adds \"My messages\" to the menu of a group, which shows only the messages you sent."
) {
    compatibleWith(COMPATIBILITY_TELEGRAM_X)

    dependsOn(
        settingsPatch,
        tdlibHookPatch,
        menuHookPatch
    )

    execute {
        addId("lowmist_my_messages")
        addStrings("lowmist_my_messages" to "My messages")
        addMenuItem(MY_MESSAGES_EXTENSION_CLASS)

        val (_, header, openSearch, setSender, setOnlyFound, getText, search) =
            ShowMessagesOfSenderFingerprint.instructionMatches
        val chatClass = setSender.methodReference.definingClass
        val headerField = header.fieldReference
        if (headerField.type != openSearch.methodReference.definingClass) {
            throw PatchException("Could not find the header of the chat")
        }

        ShowMessagesOfExtensionFingerprint.method.addInstructions(
            0,
            """
                check-cast p0, $chatClass
                iget-object t0, p0, $headerField
                if-eqz t0, :no_header
                const/4 t1, 0x1
                const/4 t2, 0x0
                invoke-virtual { t0, t1, t2 }, ${openSearch.methodReference}
                invoke-virtual { p0, p1 }, ${setSender.methodReference}
                invoke-virtual { p0, t1 }, ${setOnlyFound.methodReference}
                invoke-virtual { p0 }, ${getText.methodReference}
                move-result-object t0
                invoke-virtual { p0, t0 }, ${search.methodReference}
                :no_header
                nop
            """
        )
    }
}
