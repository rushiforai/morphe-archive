package app.bin0culars.patches.reddit.layout.maturepostdialog

import app.bin0culars.patches.reddit.misc.settings.BinocularsModsGroup.APPEARANCE_POPUPS
import app.bin0culars.patches.reddit.misc.settings.BinocularsModsSection.APPEARANCE
import app.bin0culars.patches.reddit.misc.settings.BinocularsModsSetting
import app.bin0culars.patches.reddit.misc.settings.addBinocularsModsSetting
import app.bin0culars.patches.reddit.misc.settings.binocularsModsSettingsPatch
import app.bin0culars.patches.reddit.shared.Constants.COMPATIBILITY_REDDIT
import app.bin0culars.patches.reddit.shared.PatchCategory
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction

private const val EXTENSION_CLASS = "Lapp/bin0culars/extension/reddit/SkipMaturePostDialogPatch;"

@Suppress("unused")
val skipMaturePostDialogPatch =
    patch(
        name = "Skip mature post dialog",
        description = "Adds an option to open 18+ posts without the \"Mature post\" confirmation when Mature content is on in your Reddit settings. Turn it on in Settings → bin0culars mods.",
        default = true,
    ) {
        compatibleWith(COMPATIBILITY_REDDIT)
        category(PatchCategory.APPEARANCE)
        dependsOn(binocularsModsSettingsPatch)
        extendWith("extensions/extension.mpe")

        execute {
            addBinocularsModsSetting(
                BinocularsModsSetting(
                    key = "skip_mature_post_dialog",
                    section = APPEARANCE,
                    title = "Skip mature post dialog",
                    summary = "Opens 18+ posts without the \"Mature post\" confirmation. Only works when Mature content is on in Reddit's own settings; age verification still applies.",
                    aiHint = "Dismiss the annoying NSFW warning popup when opening adult threads",
                    default = false,
                    group = APPEARANCE_POPUPS,
                ),
            )

            val match = ContinueVerifyNsfwFingerprint.instructionMatches.first()
            val registerA = match.getInstruction<TwoRegisterInstruction>().registerA

            ContinueVerifyNsfwFingerprint.method.addInstructions(
                match.index + 1,
                """
                    invoke-static { v$registerA }, $EXTENSION_CLASS->skipDialog(Z)Z
                    move-result v$registerA
                """.trimIndent(),
            )
        }
    }
