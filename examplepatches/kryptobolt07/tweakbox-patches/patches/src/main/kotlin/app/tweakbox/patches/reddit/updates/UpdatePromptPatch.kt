package app.tweakbox.patches.reddit.updates

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.readXml
import app.morphe.patcher.patch.resourceXml
import app.tweakbox.patches.reddit.settings.tweakboxSettingsPatch
import app.tweakbox.patches.shared.Constants.COMPATIBILITY_REDDIT
import app.tweakbox.patches.shared.executeNamed

private const val UPDATES = "Lapp/tweakbox/extension/reddit/AppUpdates;"

private object UpdateResources

@Suppress("unused")
val updatePromptPatch = patch(
    name = "Hide app update prompts",
    description = "Stops Reddit from opening Google Play's full-screen update prompt on startup.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_REDDIT)
    extendWith("extensions/reddit.mpe")
    dependsOn(tweakboxSettingsPatch)

    executeNamed("Hide app update prompts") {
        checkNotNull(UpdateResources::class.java.getResourceAsStream("/reddit/updates/values/strings.xml")).use { source ->
            readXml(source).use { strings ->
                resourceXml("res/values/strings.xml").use { destination ->
                    strings.elements("string").forEach { destination.root.appendCopy(it) }
                }
            }
        }
        // Answer "no update available" while the switch is on, so neither the forced nor the nudged prompt opens.
        ImmediateUpdateStatusFingerprint.match().method.addInstructionsWithLabels(
            0,
            """
                invoke-static {}, $UPDATES->hidesPrompt()Z
                move-result v0
                if-eqz v0, :reddit
                sget-object v0, $UPDATE_STATUS->NOT_AVAILABLE:$UPDATE_STATUS
                return-object v0
                :reddit
                nop
            """,
        )
    }
}
