package app.morphe.patches.mailru

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.bytecodePatch

private object BottomSuperAppBarUpdateListFingerprint : Fingerprint(
    definingClass = "Lru/mail/portal/kit/bottombar/BottomSuperAppBar;",
    name = "updateList",
    returnType = "V",
)

@Suppress("unused")
val hideTabsPatch = bytecodePatch(
    name = "Скрытие лишних вкладок",
    description = "Скрывает вкладки «Облако», «Календарь» и «Сервисы» на нижней панели, оставляя только «Почта» и «Аккаунт».",
    default = true,
) {
    compatibleWith(MAIL_RU_COMPATIBILITY)

    execute {
        BottomSuperAppBarUpdateListFingerprint.method.addInstructionsWithLabels(
            0,
            """
                new-instance v0, Ljava/util/ArrayList;
                invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V
                invoke-interface {p1}, Ljava/util/List;->iterator()Ljava/util/Iterator;
                move-result-object v1
                :loop_tabs
                invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z
                move-result v2
                if-eqz v2, :done_tabs
                invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;
                move-result-object v2
                move-object v3, v2
                check-cast v3, Lru/mail/portal/apps/bar/model/SuperAppItem;
                invoke-virtual {v3}, Lru/mail/portal/apps/bar/model/SuperAppItem;->getItemId()Ljava/lang/String;
                move-result-object v3
                const-string v4, "MailApp"
                invoke-virtual {v4, v3}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
                move-result v3
                if-eqz v3, :loop_tabs
                invoke-virtual {v0, v2}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z
                goto :loop_tabs
                :done_tabs
                invoke-virtual {v0}, Ljava/util/ArrayList;->isEmpty()Z
                move-result v1
                if-nez v1, :keep_orig
                move-object p1, v0
                :keep_orig
            """.trimIndent(),
        )
    }
}
