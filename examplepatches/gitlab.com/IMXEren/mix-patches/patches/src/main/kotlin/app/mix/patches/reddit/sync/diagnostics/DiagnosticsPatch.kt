/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */
package app.mix.patches.reddit.sync.diagnostics

import app.mix.patches.reddit.sync.settings.DIAGNOSTICS_UI
import app.mix.patches.reddit.sync.settings.settingsPatch
import app.mix.patches.reddit.sync.shared.Constants.COMPATIBILITY_SYNC
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.util.ResourceGroup
import app.morphe.util.copyResources
import com.android.tools.smali.dexlib2.Opcode

@Suppress("unused")
val diagnosticsPatch = patch(
    name = "Diagnostics",
    description = "Saves crash reports and reports on request, with optional detailed tracing.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_SYNC)
    dependsOn(settingsPatch)

    execute {
        copyResources("reddit/sync/settings", ResourceGroup("xml", "morphe_diagnostics.xml"))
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
