package app.template.patches.minimax

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.template.patches.shared.Constants.MINIMAX_COMPATIBILITY
import app.template.patches.shared.installPhaseAiRuntimeProvider

/** Adds the "Morphe settings" entry inside MiniMax's own settings screen. */
@Suppress("unused")
val minimaxMorpheSettingsPatch = patch(
    name = "Morphe settings",
    description = "Adds a bottom-right Morphe 'M' FAB on MiniMax's own settings screen and a " +
        "long-press launcher shortcut. Runtime feature flags, telemetry controls, quick setups, " +
        "pause/safe mode, backup/restore and diagnostics live there. Static compatibility changes " +
        "remain built in; no subscriptions or quotas are changed.",
    default = true,
) {
    compatibleWith(MINIMAX_COMPATIBILITY)
    extendWith("extensions/extension.mpe")

    execute {
        miniMaxSettingActivityOnCreate.method.injectMiniMaxSettingsScreenHook()
        // Publish the long-press shortcut at app start too, so it exists before the
        // settings screen is ever opened.
        miniMaxHomeActivityOnCreate.method.addInstruction(
            0,
            """
            invoke-static/range {p0 .. p0}, Lapp/template/extension/phaseai/minimax/MiniMaxHooks;->publishLauncherShortcut(Landroid/content/Context;)V
            """.trimIndent(),
        )
        document("AndroidManifest.xml").use { doc ->
            installPhaseAiRuntimeProvider(doc)
            val application = doc.getElementsByTagName("application").item(0)
            val className = "app.template.extension.phaseai.minimax.MiniMaxSettingsActivity"
            val exists = (0 until doc.getElementsByTagName("activity").length)
                .map { doc.getElementsByTagName("activity").item(it) }
                .any { it is org.w3c.dom.Element && it.getAttribute("android:name") == className }
            if (!exists) {
                val activity = doc.createElement("activity")
                activity.setAttribute("android:name", className)
                activity.setAttribute("android:label", "Morphe Settings")
                activity.setAttribute("android:exported", "false")
                application.appendChild(activity)
            }
        }
    }
}

/**
 * Injects at entry: SettingActivity.onCreate returns early when savedInstanceState
 * is non-null, so a hook placed only at the final return was skipped on recreation.
 * decorateSettingsScreen shows the shared Morphe FAB on the UI thread, so it runs
 * after the host has built/restored its content and keeps recreations idempotent.
 */
internal fun MutableMethod.injectMiniMaxSettingsScreenHook() {
    addInstruction(
        0,
        """
        invoke-static/range {p0 .. p0}, Lapp/template/extension/phaseai/minimax/MiniMaxHooks;->decorateSettingsScreen(Landroid/app/Activity;)V
        """.trimIndent(),
    )
}

internal val miniMaxSettingActivityOnCreate = Fingerprint(
    definingClass = "Lcom/xproducer/yingshi/business/setting/impl/ui/SettingActivity;",
    name = "onCreate",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
)

internal val miniMaxHomeActivityOnCreate = Fingerprint(
    definingClass = "Lcom/xproducer/yingshi/business/home/impl/ui/HomeActivity;",
    name = "onCreate",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
)
