package app.x70ny0.patches.observador

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.addInstructionsAtControlFlowLabel
import app.x70ny0.patches.shared.PROMISE
import app.x70ny0.patches.shared.READABLE_MAP
import app.x70ny0.patches.shared.STRING
import app.x70ny0.patches.shared.accessesField
import app.x70ny0.patches.shared.indexOfOnly
import app.x70ny0.patches.shared.method
import app.x70ny0.patches.shared.resolveNull
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction

private const val PROFILE = "Lapp/x70ny0/extension/observador/LocalProfile;"
private const val ACCESS = "Lapp/x70ny0/extension/observador/ProfileAccess;"

private const val APPLICATION = "Lpt/observador/mobile/android/MainApplication;"
private const val NETWORKING_MODULE = "Lcom/facebook/react/modules/network/NetworkingModule;"
private const val OK_HTTP_CLIENT = "Lokhttp3/OkHttpClient;"
private const val REACT_CONTEXT = "Lcom/facebook/react/bridge/ReactApplicationContext;"
private const val IAPHUB_MODULE = "Lcom/iaphub/RNIaphub/RNIaphubModuleImpl;"

@Suppress("unused")
val localProfilePatch = patch(
    name = "Local profile",
    description = "Runs the app with a local profile on the device, with an active " +
        "subscription and saved articles kept locally, so articles open in full, comments are " +
        "available and account actions work without a login.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_OBSERVADOR)

    extendWith(EXTENSION)

    execute {
        // Seed the local profile before the React Native runtime loads the account.
        method(APPLICATION, "onCreate", "V").addInstructions(
            0,
            "invoke-static {p0}, $PROFILE->install(Landroid/content/Context;)V",
        )

        // Answer the cashier SKU feature lookup with the local premium plan.
        method(
            NETWORKING_MODULE,
            "<init>",
            "V",
            REACT_CONTEXT,
            STRING,
            OK_HTTP_CLIENT,
            "Ljava/util/List;",
        ).apply {
            val store = indexOfOnly("write of client") { it.accessesField(NETWORKING_MODULE, "client") }
            val client = getInstruction<TwoRegisterInstruction>(store).registerA
            addInstructionsAtControlFlowLabel(
                store,
                """
                    invoke-static { v$client }, $ACCESS->wrap($OK_HTTP_CLIENT)$OK_HTTP_CLIENT
                    move-result-object v$client
                """.trimIndent(),
            )
        }

        // IAPHub starts locally and reports one active product so the subscription sync marks
        // the account as purchased and loads the plan features.
        resolveNull(IAPHUB_MODULE, "start", READABLE_MAP, PROMISE)
        method(IAPHUB_MODULE, "getActiveProducts", "V", READABLE_MAP, PROMISE).apply {
            addInstructions(
                0,
                """
                    invoke-static { p2 }, $PROFILE->resolveActiveProducts(Ljava/lang/Object;)V
                    return-void
                """.trimIndent(),
            )
        }
        resolveNull(IAPHUB_MODULE, "restore", PROMISE)
        resolveNull(IAPHUB_MODULE, "showManageSubscriptions", READABLE_MAP, PROMISE)
    }
}
