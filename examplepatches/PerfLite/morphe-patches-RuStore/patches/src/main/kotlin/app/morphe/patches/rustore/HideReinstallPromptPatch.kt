package app.morphe.patches.rustore

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch

private val storeAppReinstallEnabledFingerprint = methodFingerprint(
    definingClass = "Lru/vk/store/feature/storeapp/reinstall/impl/domain/StoreAppReinstallRemoteConfig;",
    name = "isStoreAppReinstallEnabled",
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Lop0/e;"),
)

private val storeAppReinstallDialogEnabledFingerprint = methodFingerprint(
    definingClass = "Lru/vk/store/feature/storeapp/reinstall/impl/domain/StoreAppReinstallRemoteConfig;",
    name = "isStoreAppReinstallDialogEnabled",
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Lop0/e;"),
)

private val samePackageReinstallEnabledFingerprint = methodFingerprint(
    definingClass = "Lru/vk/store/feature/storeapp/reinstall/impl/domain/StoreAppReinstallRemoteConfig;",
    name = "isSamePackageReinstallEnabled",
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Lop0/e;"),
)

private val mineAppsTransferOnboardingEnabledFingerprint = methodFingerprint(
    definingClass = "Lru/vk/store/feature/mine/apps/transfer/impl/domain/MineAppsTransferOnboardingRemoteConfig;",
    name = "isEnabled",
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Lop0/e;"),
)

@Suppress("unused")
val hideReinstallPromptPatch = bytecodePatch(
    name = "Отключение предложения переустановить приложения",
    description = "Убирает всплывающее окно «Переустановите приложение» для приложений, скачанных не из RuStore, и онбординг переноса приложений.",
    default = true,
) {
    compatibleWith(RUSTORE_COMPATIBILITY)

    execute {
        listOf(
            storeAppReinstallEnabledFingerprint,
            storeAppReinstallDialogEnabledFingerprint,
            samePackageReinstallEnabledFingerprint,
            mineAppsTransferOnboardingEnabledFingerprint,
        ).forEach { it.method.addInstructions(0, FALSE_RESULT.trimIndent()) }
    }
}
