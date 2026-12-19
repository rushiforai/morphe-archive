package app.dabrogost.patches.twitch.chat

import app.dabrogost.patches.shared.Constants.TWITCH_COMPATIBILITY
import app.dabrogost.patches.twitch.common.replaceMethodBody
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.stringOption

private val HEX_COLOR_REGEX = Regex("^#?([0-9a-fA-F]{6}|[0-9a-fA-F]{8})$")

@Suppress("unused")
val mentionHighlightingPatch = bytecodePatch(
    name = "Mention highlighting",
    description = "Highlights chat messages that mention your username or reply to you using a customizable highlight color (configurable live in Settings -> Chat Features).",
    default = true,
) {
    compatibleWith(TWITCH_COMPATIBILITY)
    dependsOn(chatFeaturesBasePatch)

    val mentionColorOption = stringOption(
        key = "mention-highlight-color",
        default = "#9146FF",
        title = "Default mention highlight color",
        description = "Default hex color (#RRGGBB or #AARRGGBB) used to highlight chat mentions (also customizable live in Settings -> Chat Features).",
    )

    execute {
        val rawColor = (mentionColorOption.value ?: "#9146FF").trim()
        val match = HEX_COLOR_REGEX.matchEntire(rawColor)
            ?: throw PatchException(
                "Invalid mention-highlight-color '$rawColor'. Expected #RRGGBB or #AARRGGBB hex format.",
            )
        val normalizedHex = "#${match.groupValues[1].uppercase()}"

        val configClass = mutableClassDefBy("${CHAT_EXT_PKG}ChatFeaturesConfig;")
        replaceMethodBody(
            targetClass = configClass,
            methodName = "isMentionHighlightPatchEnabled",
            localsCount = 1,
            smaliBody = """
                const/4 v0, 0x1
                return v0
            """.trimIndent(),
        )
        replaceMethodBody(
            targetClass = configClass,
            methodName = "getDefaultMentionColorHex",
            localsCount = 1,
            smaliBody = """
                const-string v0, "$normalizedHex"
                return-object v0
            """.trimIndent(),
        )
    }
}
