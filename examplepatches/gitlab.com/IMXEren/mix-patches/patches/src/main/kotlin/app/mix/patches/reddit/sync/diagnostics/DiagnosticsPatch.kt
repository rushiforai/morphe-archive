/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */
package app.mix.patches.reddit.sync.diagnostics

import app.mix.patches.reddit.sync.settings.DIAGNOSTICS_UI
import app.mix.patches.reddit.sync.settings.define
import app.mix.patches.reddit.sync.settings.settingsPatch
import app.mix.patches.reddit.sync.shared.Constants.COMPATIBILITY_SYNC
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions

import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getReference
import app.morphe.util.ResourceGroup
import app.morphe.util.copyResources
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val OAUTH_DIAGNOSTICS = "Lapp/mix/extension/syncforreddit/oauth/OAuthDiagnostics;"
private const val VOLLEY_REQUEST = "Lcom/android/volley/Request;"
private const val NETWORK_RESPONSE = "Lcom/android/volley/NetworkResponse;"
private const val VOLLEY_ERROR = "Lcom/android/volley/VolleyError;"

@Suppress("unused")
val diagnosticsPatch = patch(
    name = "Diagnostics",
    description = "Adds shareable diagnostic reports and optional detailed tracing.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_SYNC)
    dependsOn(settingsPatch)

    execute {
        copyResources("reddit/sync/settings", ResourceGroup("xml", "morphe_diagnostics.xml"))
        document("res/xml/provider_paths.xml").use { document ->
            document.createElement("files-path").apply {
                setAttribute("name", "mix_diagnostics")
                setAttribute("path", "mix_diagnostics/")
            }.let(document.documentElement::appendChild)
        }
        val uriParameters = listOf("Landroid/content/Context;", "Ljava/lang/String;", "Ljava/io/File;")
        val uriType = "Landroid/net/Uri;"
        val fileProvider = classDefBy { it.type == "Landroidx/core/content/FileProvider;" }
        val getUri = fileProvider.methods.single { it.parameterTypes == uriParameters && it.returnType == uriType }
        mutableClassDefBy(DIAGNOSTICS_UI).define("reportUri", uriParameters, uriType, """
            invoke-static {p0, p1, p2}, ${fileProvider.type}->${getUri.name}(Landroid/content/Context;Ljava/lang/String;Ljava/io/File;)$uriType
            move-result-object v0
            return-object v0
        """.trimIndent(), AccessFlags.PUBLIC.value or AccessFlags.STATIC.value)
        document("res/xml/morphe_settings.xml").use { document ->
            val category = document.createElement("PreferenceCategory")
            document.createElement("com.laurencedawson.reddit_sync.ui.preferences.defaults.CategoryHeaderPreference")
                .apply { setAttribute("app:categoryTitle", "Help") }
                .let(category::appendChild)
            document.createElement("com.laurencedawson.reddit_sync.ui.preferences.custom.RootPreference").apply {
                setAttribute("android:title", "Diagnostics")
                setAttribute("android:summary", "Reports and detailed tracing")
                setAttribute("app:custom_icon", "@drawable/outline_robot")
                setAttribute("app:preference_ref", "-106")
            }.let(category::appendChild)
            document.documentElement.appendChild(category)
        }

        mutableClassDefBy("Lcom/android/volley/CacheDispatcher;").methods.single {
            it.name == "processRequest" && it.parameterTypes == listOf(VOLLEY_REQUEST)
        }.apply {
            val parse = implementation!!.instructions.indexOfFirst {
                it.getReference<MethodReference>()?.name == "parseNetworkResponse"
            }
            addInstructions(parse, "invoke-static {p1}, $OAUTH_DIAGNOSTICS->cache($VOLLEY_REQUEST)V")
        }
        val dispatcher = mutableClassDefBy("Lcom/android/volley/NetworkDispatcher;")
        dispatcher.methods.single {
            it.name == "processRequest" && it.parameterTypes == listOf(VOLLEY_REQUEST)
        }.apply {
            val result = implementation!!.instructions.indexOfFirst {
                it.getReference<MethodReference>()?.name == "performRequest"
            } + 1
            val response = getInstruction<OneRegisterInstruction>(result)
            check(response.opcode == Opcode.MOVE_RESULT_OBJECT)
            addInstructions(result + 1, """
                invoke-static {p1, v${response.registerA}}, $OAUTH_DIAGNOSTICS->network($VOLLEY_REQUEST$NETWORK_RESPONSE)V
            """.trimIndent())
        }
        dispatcher.methods.single {
            it.name == "parseAndDeliverNetworkError" && it.parameterTypes == listOf(VOLLEY_REQUEST, VOLLEY_ERROR)
        }.addInstructions(0, "invoke-static {p1, p2}, $OAUTH_DIAGNOSTICS->error($VOLLEY_REQUEST$VOLLEY_ERROR)V")

        // Crash capture starts first, so a crash while Sync starts is reported too. The settings are
        // read once Sync has set itself up.
        mutableClassDefBy("Lcom/laurencedawson/reddit_sync/RedditApplication;").methods.single {
            it.name == "onCreate" && it.parameterTypes.isEmpty()
        }.apply {
            val end = implementation!!.instructions.indexOfLast { it.opcode == Opcode.RETURN_VOID }
            addInstructions(end, "invoke-static {}, $DIAGNOSTICS_UI->ready()V")
            addInstructions(0, "invoke-static/range {p0 .. p0}, $DIAGNOSTICS_UI->install(Landroid/content/Context;)V")
        }
    }
}
