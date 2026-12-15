package app.aapam.patches.hotstar.misc

import app.aapam.patches.hotstar.shared.Constants
import app.aapam.patches.util.returnEarly
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch

private const val HOTSTAR_APP_TYPE = "Lcom/hotstar/App;"
private const val LOGIN_CONTAINER_FRAGMENT_TYPE =
    "Lcom/hotstar/feature/login/ui/login/LoginContainerFragment;"
private const val HOTSTAR_SETTINGS_TYPE = "Lapp/aapam/extension/hotstar/HotstarSettings;"
private const val HOTSTAR_ACCOUNTS_TYPE = "Lapp/aapam/extension/hotstar/HotstarAccounts;"
private const val HOTSTAR_SETTINGS_DIALOG_TYPE = "Lapp/aapam/extension/hotstar/HotstarSettingsDialog;"

@Suppress("unused")
val multiAccountPatch = patch(
    name = "Multi account support",
    description = "Enables automatic multi-account session saving and switching inside Aapam Settings.",
    default = false,
) {
    compatibleWith(Constants.COMPATIBILITY_HOTSTAR_TV)
    extendWith("extensions/extension.mpe")

    execute {
        val accountsClass = mutableClassDefBy(HOTSTAR_ACCOUNTS_TYPE)
        val isEnabledMethod = accountsClass.methods.firstOrNull {
            it.name == "isFeatureEnabled" && it.parameterTypes.isEmpty()
        } ?: error("isFeatureEnabled() not found in $HOTSTAR_ACCOUNTS_TYPE")
        isEnabledMethod.returnEarly(true)

        val appClass = mutableClassDefBy(HOTSTAR_APP_TYPE)
        val appOnCreate = appClass.methods.firstOrNull {
            it.name == "onCreate" && it.parameterTypes.isEmpty() && it.returnType == "V"
        } ?: error("onCreate() not found in $HOTSTAR_APP_TYPE")
        appOnCreate.addInstructions(
            0,
            """
                invoke-static { p0 }, $HOTSTAR_SETTINGS_TYPE->init(Landroid/content/Context;)V
                invoke-static { p0 }, $HOTSTAR_ACCOUNTS_TYPE->applyPendingAction(Landroid/content/Context;)V
            """,
        )

        val loginClass = mutableClassDefBy(LOGIN_CONTAINER_FRAGMENT_TYPE)
        val loginOnViewCreated = loginClass.methods.firstOrNull {
            it.returnType == "V" &&
                it.parameterTypes == listOf("Landroid/view/View;", "Landroid/os/Bundle;")
        } ?: error("onViewCreated(View, Bundle) not found in $LOGIN_CONTAINER_FRAGMENT_TYPE")
        loginOnViewCreated.addInstructions(
            0,
            "invoke-static { p1 }, $HOTSTAR_SETTINGS_DIALOG_TYPE->attachLoginAccountButton(Landroid/view/View;)V",
        )
    }
}
