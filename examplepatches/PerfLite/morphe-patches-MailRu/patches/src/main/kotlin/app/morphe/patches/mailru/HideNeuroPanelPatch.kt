package app.morphe.patches.mailru

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch

private object SplitScreenConfigGetEnabledFingerprint : Fingerprint(
    definingClass = "Lru/mail/portal/kit/configuration/SplitScreenConfig;",
    name = "getEnabled",
    returnType = "Z",
)

@Suppress("unused")
val hideNeuroPanelPatch = bytecodePatch(
    name = "Скрытие панели Нейропочты",
    description = "Скрывает верхнюю выдвижную панель «Ваша нейропочта» с виджетами над списком писем.",
    default = true,
) {
    compatibleWith(MAIL_RU_COMPATIBILITY)

    execute {
        SplitScreenConfigGetEnabledFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x0
                return v0
            """.trimIndent(),
        )
    }
}
