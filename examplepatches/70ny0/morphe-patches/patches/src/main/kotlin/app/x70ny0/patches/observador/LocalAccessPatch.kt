package app.x70ny0.patches.observador

import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.addInstructionsAtControlFlowLabel
import app.x70ny0.patches.shared.accessesField
import app.x70ny0.patches.shared.indexOfOnly
import app.x70ny0.patches.shared.STRING
import app.x70ny0.patches.shared.method
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction

private const val ACCESS = "Lapp/x70ny0/extension/observador/ArticleAccess;"

private const val NETWORKING_MODULE = "Lcom/facebook/react/modules/network/NetworkingModule;"
private const val OK_HTTP_CLIENT = "Lokhttp3/OkHttpClient;"
private const val REACT_CONTEXT = "Lcom/facebook/react/bridge/ReactApplicationContext;"

@Suppress("unused")
val localAccessPatch = patch(
    name = "Local access",
    description = "Makes every article open in full, with no reading overlay.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_OBSERVADOR)

    extendWith(EXTENSION)

    execute {
        // Every request React Native makes goes through the wrapped OkHttp client. The
        // interceptor edits article detail responses and lets every other request proceed.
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
    }
}
