package app.dabrogost.patches.twitch.chat

import app.dabrogost.patches.shared.Constants.TWITCH_COMPATIBILITY
import app.dabrogost.patches.twitch.common.replaceMethodBody
import app.morphe.patcher.patch.bytecodePatch

@Suppress("unused")
val autoClaimChannelPointsPatch = bytecodePatch(
    name = "Auto-claim Channel Points",
    description = "Automatically claims Channel Points bonus chests in live chat, fullscreen, and background playback (toggleable at runtime in Settings -> Chat Features).",
    default = true,
) {
    compatibleWith(TWITCH_COMPATIBILITY)
    dependsOn(chatFeaturesBasePatch)

    execute {
        val configClass = mutableClassDefBy("${CHAT_EXT_PKG}ChatFeaturesConfig;")
        replaceMethodBody(
            targetClass = configClass,
            methodName = "isAutoClaimPointsPatchEnabled",
            localsCount = 1,
            smaliBody = """
                const/4 v0, 0x1
                return v0
            """.trimIndent(),
        )
    }
}
