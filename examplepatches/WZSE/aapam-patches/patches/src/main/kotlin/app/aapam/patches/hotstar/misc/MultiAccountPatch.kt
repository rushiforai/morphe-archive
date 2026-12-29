package app.aapam.patches.hotstar.misc

import app.aapam.patches.hotstar.shared.Constants
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.p0Register
import app.morphe.patcher.util.returnEarly
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction35c
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference

private const val HOTSTAR_APP_TYPE = "Lcom/hotstar/App;"
private const val LOGIN_CONTAINER_FRAGMENT_TYPE =
    "Lcom/hotstar/feature/login/ui/login/LoginContainerFragment;"
private const val AAPAM_SETTINGS_TYPE = "Lapp/aapam/extension/hotstar/AapamSettings;"
private const val HOTSTAR_ACCOUNTS_TYPE = "Lapp/aapam/extension/hotstar/HotstarAccounts;"
private const val HOTSTAR_SETTINGS_DIALOG_TYPE = "Lapp/aapam/extension/hotstar/HotstarSettingsDialog;"

@Suppress("unused")
val multiAccountPatch = patch(
    name = "Multi account support",
    description = "Lets you save and switch between multiple accounts inside Aapam Settings.",
    default = false,
) {
    compatibleWith(Constants.COMPATIBILITY_HOTSTAR_TV)
    category("Android TV")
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
        val appP0 = appOnCreate.p0Register
        appOnCreate.addInstructions(
            0,
            listOf(
                BuilderInstruction35c(
                    Opcode.INVOKE_STATIC,
                    1,
                    appP0,
                    0,
                    0,
                    0,
                    0,
                    ImmutableMethodReference(AAPAM_SETTINGS_TYPE, "init", listOf("Landroid/content/Context;"), "V"),
                ),
                BuilderInstruction35c(
                    Opcode.INVOKE_STATIC,
                    1,
                    appP0,
                    0,
                    0,
                    0,
                    0,
                    ImmutableMethodReference(
                        HOTSTAR_ACCOUNTS_TYPE,
                        "applyPendingAction",
                        listOf("Landroid/content/Context;"),
                        "V",
                    ),
                ),
            ),
        )

        val loginClass = mutableClassDefBy(LOGIN_CONTAINER_FRAGMENT_TYPE)
        val loginOnViewCreated = loginClass.methods.firstOrNull {
            it.returnType == "V" &&
                it.parameterTypes == listOf("Landroid/view/View;", "Landroid/os/Bundle;")
        } ?: error("onViewCreated(View, Bundle) not found in $LOGIN_CONTAINER_FRAGMENT_TYPE")
        loginOnViewCreated.addInstruction(
            0,
            BuilderInstruction35c(
                Opcode.INVOKE_STATIC,
                1,
                loginOnViewCreated.p0Register + 1,
                0,
                0,
                0,
                0,
                ImmutableMethodReference(
                    HOTSTAR_SETTINGS_DIALOG_TYPE,
                    "attachLoginAccountButton",
                    listOf("Landroid/view/View;"),
                    "V",
                ),
            ),
        )
    }
}
