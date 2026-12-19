package app.morphe.patches.yandexmail

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.bytecodePatch

private object TabTypeClinitFingerprint : Fingerprint(
    definingClass = "Lcom/yandex/mail/tabbar/domain/entity/TabType;",
    name = "<clinit>",
    returnType = "V",
)

@Suppress("unused")
val hideExtraTabsPatch = bytecodePatch(
    name = "Скрытие лишних вкладок",
    description = "Убирает вкладки «Календарь», «Алиса Про» и «Ещё» из нижней панели, оставляя только «Почта» и «Профиль».",
    default = true,
) {
    compatibleWith(YANDEX_MAIL_COMPATIBILITY)

    execute {
        TabTypeClinitFingerprint.method.apply {
            val returnIndex = instructions.lastIndex
            addInstructions(
                returnIndex,
                """
                    sget-object v0, Lcom/yandex/mail/tabbar/domain/entity/TabType;->mailishTabs:Ljava/util/List;
                    sput-object v0, Lcom/yandex/mail/tabbar/domain/entity/TabType;->regularTabsWithAlice:Ljava/util/List;
                    sput-object v0, Lcom/yandex/mail/tabbar/domain/entity/TabType;->regularTabs:Ljava/util/List;
                    sput-object v0, Lcom/yandex/mail/tabbar/domain/entity/TabType;->teamTabs:Ljava/util/List;
                    sput-object v0, Lcom/yandex/mail/tabbar/domain/entity/TabType;->teamTabsWithAlice:Ljava/util/List;
                    sput-object v0, Lcom/yandex/mail/tabbar/domain/entity/TabType;->onPremTabs:Ljava/util/List;
                """.trimIndent(),
            )
        }
    }
}
