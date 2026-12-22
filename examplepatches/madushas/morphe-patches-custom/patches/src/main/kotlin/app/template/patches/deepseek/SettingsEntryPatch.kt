package app.template.patches.deepseek

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.template.patches.shared.Constants.DEEPSEEK_COMPATIBILITY

/**
 * Adds an in-app path to Morphe settings on DeepSeek's settings page.
 *
 * DeepSeek's settings screen is Compose-only, so there is no Fragment/Activity
 * seam to install a settings row into; instead the patch remembers the activity
 * (MainActivity onCreate) and shows a DeepSeek-styled entry row on the settings
 * page itself, pinned below DeepSeek's app bar. Tapping it opens the Morphe
 * settings screen.
 *
 * Page-scoped by construction: the entry is added only while DeepSeek's
 * SettingsPage composable dispatcher runs, and removed on every navigation —
 * both forward navigate() and popBackStack() — and on activity start. It
 * therefore never appears on the home, chat or login screens, only on
 * DeepSeek's own settings page.
 */
@Suppress("unused")
val deepSeekSettingsEntryPatch = patch(
    name = "Morphe settings entry",
    description = "Adds a Morphe settings entry on top of DeepSeek's own settings page " +
        "(DeepSeek is Compose-only, so no native settings seam exists to inject into). " +
        "The entry appears only on the settings page and opens the Morphe settings screen; " +
        "the launcher long-press shortcut stays available.",
    default = true,
) {
    compatibleWith(DEEPSEEK_COMPATIBILITY)
    extendWith("extensions/extension.mpe")

    execute {
        deepSeekMainActivityOnCreate.method.addInstructions(
            0,
            """
            invoke-static/range {p0 .. p0}, Lapp/template/extension/phaseai/deepseek/DeepSeekHooks;->captureActivity(Landroid/app/Activity;)V
            """.trimIndent(),
        )
        // Add: only while the settings page is composed.
        deepSeekSettingsPageDispatch.method.addInstructions(
            0,
            """
            invoke-static {}, Lapp/template/extension/phaseai/deepseek/DeepSeekHooks;->showSettingsEntry()V
            """.trimIndent(),
        )
        // Remove: forward navigation...
        deepSeekNavigate.method.addInstructions(
            0,
            """
            invoke-static {}, Lapp/template/extension/phaseai/deepseek/DeepSeekHooks;->hideEntry()V
            """.trimIndent(),
        )
        // ...and back navigation, or the entry would leak onto the previous screen.
        deepSeekNavPop.method.addInstructions(
            0,
            """
            invoke-static {}, Lapp/template/extension/phaseai/deepseek/DeepSeekHooks;->hideEntry()V
            """.trimIndent(),
        )
        // Foregrounding clears the entry too; the settings page's own
        // recompositions re-add it (idempotent), so it never lingers over
        // unrelated screens after a background/foreground cycle.
        deepSeekMainActivityOnResume.method.addInstructions(
            0,
            """
            invoke-static {}, Lapp/template/extension/phaseai/deepseek/DeepSeekHooks;->hideEntry()V
            """.trimIndent(),
        )
    }
}