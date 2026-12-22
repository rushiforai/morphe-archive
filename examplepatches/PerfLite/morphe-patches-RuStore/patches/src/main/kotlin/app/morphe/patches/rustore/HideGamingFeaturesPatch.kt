package app.morphe.patches.rustore

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch

private val mineViewModelOpenGameCenterFingerprint = methodFingerprint(
    definingClass = "Lpm1/f5;",
    name = "a1",
    returnType = "V",
    strings = listOf("gameProfile.click"),
)

private val gameCenterV2ButtonFingerprint = methodFingerprint(
    definingClass = "Lme1/k;",
    name = "d",
    returnType = "V",
    parameters = listOf(
        "Lkotlin/jvm/functions/Function0;",
        "Lk2/j;",
        "Lme1/n;",
        "Landroidx/compose/runtime/a;",
        "I",
    ),
    strings = listOf("GAME_CENTER_BUTTON_V2_KEY"),
)

private val webGameEnabledFingerprint = methodFingerprint(
    definingClass = "Lru/vk/store/feature/games/webgame/api/domain/WebGameRemoteConfig;",
    name = "isEnabled",
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Lop0/e;"),
    strings = listOf("featureWebGameEnabled"),
)

private val webGameBannerEnabledFingerprint = methodFingerprint(
    definingClass = "Lru/vk/store/feature/games/webgame/api/domain/WebGameRemoteConfig;",
    name = "isWebGameBannerEnabled",
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Lop0/e;"),
    strings = listOf("featureMineWebGameBannerEnabled"),
)

private val webGameAppEnabledFingerprint = methodFingerprint(
    definingClass = "Lru/vk/store/feature/games/webgame/api/domain/WebGameRemoteConfig;",
    name = "isWebGameAppEnabled",
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Lop0/e;"),
    strings = listOf("featureWebGameAppEnabled"),
)

private val webGameInstalledAppsSenderFingerprint = methodFingerprint(
    definingClass = "Laf1/i;",
    name = "a",
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Lqp0/d;"),
)

private val webGameTrackingUrlSenderFingerprint = methodFingerprint(
    definingClass = "Lwe1/a;",
    name = "b",
    returnType = "Ljava/lang/Object;",
    parameters = listOf(
        "Ljava/lang/String;",
        "Lru/vk/store/feature/games/webgame/app/impl/domain/WebGameTrackingUrlType;",
        "Lqp0/d;",
    ),
)

@Suppress("unused")
val hideGamingFeaturesPatch = bytecodePatch(
    name = "Скрытие игрового центра и веб-игр",
    description = "Скрывает кнопки игрового профиля и веб-игры, а также блокирует отправку списка игр и трекинг-ссылок.",
    default = false,
) {
    compatibleWith(RUSTORE_COMPATIBILITY)

    execute {
        mineViewModelOpenGameCenterFingerprint.method.addInstruction(0, "return-void")
        gameCenterV2ButtonFingerprint.method.addInstruction(0, "return-void")

        listOf(
            webGameEnabledFingerprint,
            webGameBannerEnabledFingerprint,
            webGameAppEnabledFingerprint,
        ).forEach { it.method.addInstructions(0, FALSE_RESULT.trimIndent()) }

        webGameInstalledAppsSenderFingerprint.method.addInstructions(0, UNIT_RESULT.trimIndent())
        webGameTrackingUrlSenderFingerprint.method.addInstructions(0, UNIT_RESULT.trimIndent())
    }
}
