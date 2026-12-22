package app.morphe.patches.rustore

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch

private val kasperskyScannerDtoClassFingerprint = Fingerprint(
    strings = listOf("KasperskyScannerDto(isScanResultViewed="),
)

private val kasperskyPeriodicEnabledFingerprint = Fingerprint(
    classFingerprint = kasperskyScannerDtoClassFingerprint,
    name = "isPeriodicScanEnabled",
    returnType = "Z",
    parameters = emptyList(),
)

private val kasperskyWorkerFingerprint = methodFingerprint(
    definingClass = "Lru/vk/store/feature/kaspersky/impl/presentation/KasperskyScannerWorker;",
    name = "b",
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Lop0/e;"),
)

@Suppress("unused")
val disableKasperskyPatch = bytecodePatch(
    name = "Отключение фонового сканирования Kaspersky",
    description = "Отключает периодическую фоновую проверку приложений антивирусом Kaspersky.",
    default = true,
) {
    compatibleWith(RUSTORE_COMPATIBILITY)

    execute {
        kasperskyPeriodicEnabledFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x0
                return v0
            """.trimIndent(),
        )
        kasperskyWorkerFingerprint.method.addInstructions(
            0,
            """
                new-instance v0, Landroidx/work/c${'$'}a${'$'}c;
                invoke-direct {v0}, Landroidx/work/c${'$'}a${'$'}c;-><init>()V
                return-object v0
            """.trimIndent(),
        )
    }
}
