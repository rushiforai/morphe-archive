package app.morphe.patches.mailru

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch

private object FindSuitableUpdateRuleFingerprint : Fingerprint(
    definingClass = "Lru/mail/appupdate/AppUpdateRuleProvider;",
    name = "findSuitableUpdateRule",
    returnType = "Lru/mail/appupdate/AppUpdateRule;",
)

private object IsUpdatedFromRustoreEnabledFingerprint : Fingerprint(
    definingClass = "Lru/mail/appupdate/AppUpdateRuleProvider;",
    name = "isUpdatedFromRustoreEnabled",
    returnType = "Z",
)

private object RustoreRequestUpdateFingerprint : Fingerprint(
    definingClass = "Lru/mail/appupdate/RustoreAppUpdateInteractor;",
    name = "requestUpdate",
    returnType = "V",
)

private object RustoreResumeAvailableUpdateFingerprint : Fingerprint(
    definingClass = "Lru/mail/appupdate/RustoreAppUpdateInteractor;",
    name = "resumeAvailableUpdate",
    returnType = "V",
)

private object RustoreResumeUpdateForImmediateFingerprint : Fingerprint(
    definingClass = "Lru/mail/appupdate/RustoreAppUpdateInteractor;",
    name = "resumeUpdateForImmediate",
    returnType = "V",
)

@Suppress("unused")
val disableAppUpdatePatch = bytecodePatch(
    name = "Отключение уведомлений об обновлении",
    description = "Отключает встроенную проверку и всплывающее окно обновления приложения через RuStore и Google Play.",
    default = true,
) {
    compatibleWith(MAIL_RU_COMPATIBILITY)

    execute {
        FindSuitableUpdateRuleFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x0
                return-object v0
            """.trimIndent(),
        )

        IsUpdatedFromRustoreEnabledFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x0
                return v0
            """.trimIndent(),
        )

        RustoreRequestUpdateFingerprint.method.addInstructions(
            0,
            """
                return-void
            """.trimIndent(),
        )

        RustoreResumeAvailableUpdateFingerprint.method.addInstructions(
            0,
            """
                return-void
            """.trimIndent(),
        )

        RustoreResumeUpdateForImmediateFingerprint.method.addInstructions(
            0,
            """
                return-void
            """.trimIndent(),
        )
    }
}
