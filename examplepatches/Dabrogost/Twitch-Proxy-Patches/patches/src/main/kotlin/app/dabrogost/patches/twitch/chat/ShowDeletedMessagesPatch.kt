package app.dabrogost.patches.twitch.chat

import app.dabrogost.patches.shared.Constants.TWITCH_COMPATIBILITY
import app.dabrogost.patches.twitch.common.replaceMethodBody
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.stringOption

private val ALLOWED_DELETED_STYLES = setOf("mod", "strikethrough", "grey")

@Suppress("unused")
val showDeletedMessagesPatch = bytecodePatch(
    name = "Show deleted messages",
    description = "Keeps chat messages deleted by moderators or timeouts visible with selectable styling (Mod, Strikethrough, or Grey), configurable at runtime in Settings -> Chat Features.",
    default = true,
) {
    compatibleWith(TWITCH_COMPATIBILITY)
    dependsOn(chatFeaturesBasePatch)

    val deletedStyleOption = stringOption(
        key = "deleted-message-style",
        default = "mod",
        values = mapOf(
            "Mod" to "mod",
            "Strikethrough" to "strikethrough",
            "Grey" to "grey",
        ),
        title = "Default deleted-message style",
        description = "How deleted chat messages are styled by default (also switchable live in Settings -> Chat Features).",
    )

    execute {
        val rawStyle = (deletedStyleOption.value ?: "mod").trim().lowercase()
        val styleKey = when (rawStyle) {
            "gray" -> "grey"
            else -> rawStyle
        }
        if (styleKey !in ALLOWED_DELETED_STYLES) {
            throw PatchException(
                "Invalid deleted-message-style '$rawStyle'. Expected one of: mod, strikethrough, grey.",
            )
        }

        val configClass = mutableClassDefBy("${CHAT_EXT_PKG}ChatFeaturesConfig;")
        replaceMethodBody(
            targetClass = configClass,
            methodName = "isShowDeletedPatchEnabled",
            localsCount = 1,
            smaliBody = """
                const/4 v0, 0x1
                return v0
            """.trimIndent(),
        )
        replaceMethodBody(
            targetClass = configClass,
            methodName = "getDefaultDeletedStyleKey",
            localsCount = 1,
            smaliBody = """
                const-string v0, "$styleKey"
                return-object v0
            """.trimIndent(),
        )
    }
}
