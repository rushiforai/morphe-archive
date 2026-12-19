package app.morphe.patches.yandexmail

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch

private object PassportRuntimeChecksFingerprint : Fingerprint(
    definingClass = "Lcom/yandex/passport/internal/PassportInitialization\$runtimeChecks\$1;",
    name = "invokeSuspend",
    returnType = "Ljava/lang/Object;",
)

private object PassportAccountTypeFingerprint : Fingerprint(
    definingClass = "Lcom/yandex/passport/internal/g;",
    name = "a",
    returnType = "Ljava/lang/String;",
)

private object PassportValidateAccountTypeFingerprint : Fingerprint(
    definingClass = "Lcom/yandex/passport/internal/r;",
    name = "i",
    returnType = "V",
    parameters = listOf("Ljava/util/ArrayList;"),
)

@Suppress("unused")
val bypassSignatureCheckPatch = bytecodePatch(
    name = "Обход проверки подписи",
    description = "Отключает проверку подписи APK в Yandex Passport SDK и переключает тип аккаунта для входа без конфликта с другими приложениями Яндекса.",
    default = true,
) {
    compatibleWith(YANDEX_MAIL_COMPATIBILITY)

    execute {
        PassportRuntimeChecksFingerprint.method.addInstructions(
            0,
            """
                sget-object v0, Lr0s;->a:Lr0s;
                return-object v0
            """.trimIndent(),
        )

        PassportAccountTypeFingerprint.method.addInstructions(
            0,
            """
                const-string v0, "ru.yandex.mail.pass"
                return-object v0
            """.trimIndent(),
        )

        PassportValidateAccountTypeFingerprint.method.addInstructions(
            0,
            """
                return-void
            """.trimIndent(),
        )
    }
}
