package app.morphe.patches.rustore

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch

private object AuthSuggestInvokeFingerprint : Fingerprint(
    definingClass = "Lc61/f;",
    name = "a",
    parameters = listOf("Lqp0/d;"),
    returnType = "Ljava/lang/Object;",
)

@Suppress("unused")
val hideAuthSuggestPatch = bytecodePatch(
    name = "Отключение окна входа при скачивании",
    description = "Убирает навязчивое предложение войти в аккаунт при скачивании и установке приложений.",
    default = true,
) {
    compatibleWith(RUSTORE_COMPATIBILITY)

    execute {
        AuthSuggestInvokeFingerprint.method.addInstructions(
            0,
            """
                sget-object v0, Lkp0/e0;->a:Lkp0/e0;
                return-object v0
            """.trimIndent(),
        )
    }
}
