package app.bin0culars.patches.reddit.layout.textsize

import app.bin0culars.patches.reddit.layout.glassnav.fillBridge
import app.bin0culars.patches.reddit.layout.glassnav.toSmali
import app.bin0culars.patches.reddit.misc.settings.BinocularsModsGroup.APPEARANCE_SCREEN
import app.bin0culars.patches.reddit.misc.settings.BinocularsModsSection.APPEARANCE
import app.bin0culars.patches.reddit.misc.settings.BinocularsModsSetting
import app.bin0culars.patches.reddit.misc.settings.addBinocularsModsSetting
import app.bin0culars.patches.reddit.misc.settings.addBinocularsModsString
import app.bin0culars.patches.reddit.misc.settings.binocularsModsSettingsPatch
import app.bin0culars.patches.reddit.shared.Constants.COMPATIBILITY_REDDIT
import app.bin0culars.patches.reddit.shared.PatchCategory
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

@Suppress("unused")
val finerTextSizePatch =
    patch(
        name = "Finer text size",
        description = "Gives Reddit's Increase text size slider finer steps: 85% to 150% in 5% steps, then 180% and 200%. Adds a Text size row to Settings → bin0culars mods → Appearance.",
        default = true,
    ) {
        compatibleWith(COMPATIBILITY_REDDIT)
        category(PatchCategory.APPEARANCE)
        dependsOn(binocularsModsSettingsPatch)
        extendWith("extensions/extension.mpe")

        execute {
            addBinocularsModsSetting(
                BinocularsModsSetting(
                    key = "text_size",
                    section = APPEARANCE,
                    title = "Text size",
                    summary = "Finer text sizes from 85% to 200%. Opens Reddit's text size setting.",
                    aiHint = "Make fonts larger or smaller in finer percentage steps",
                    customRow = "app.bin0culars.extension.reddit.TextSizePatch",
                    group = APPEARANCE_SCREEN,
                ),
            )
            addBinocularsModsString("bin0culars_text_size_current", "Reddit text size: %d%%. Tap to change it.")

            val stepsMethod = TextSizeStepsFingerprint.method
            val asListIndex = TextSizeStepsFingerprint.instructionMatches[4].index
            val moveResultIndex = asListIndex + 1
            val moveResultInst = stepsMethod.instructions.getOrNull(moveResultIndex)
                ?: throw PatchException("Missing instruction after Arrays.asList in TextSizeStepsFingerprint")
            if (moveResultInst.opcode != Opcode.MOVE_RESULT_OBJECT) {
                throw PatchException(
                    "Expected MOVE_RESULT_OBJECT after Arrays.asList, found ${moveResultInst.opcode}",
                )
            }
            val listReg = (moveResultInst as OneRegisterInstruction).registerA
            val invoke = if (listReg > 15) {
                "invoke-static/range { v$listReg .. v$listReg }"
            } else {
                "invoke-static { v$listReg }"
            }
            stepsMethod.addInstructions(
                moveResultIndex + 1,
                """
                    $invoke, $EXTENSION_CLASS->textSizeSteps(Ljava/util/List;)Ljava/util/List;
                    move-result-object v$listReg
                """,
            )

            val navigatorRef = OpenFontSizeScreenFingerprint.instructionMatches.last().methodReference
            fillBridge(
                "openTextSizeScreenBridge",
                """
                    new-instance p1, Lcom/reddit/accessibility/screens/FontSizeSettingsScreen;
                    invoke-direct { p1 }, Lcom/reddit/accessibility/screens/FontSizeSettingsScreen;-><init>()V
                    const/4 p2, 0x0
                    invoke-static { p0, p1, p2 }, ${navigatorRef.toSmali()}
                    return-void
                """,
                extensionClass = EXTENSION_CLASS,
            )
        }
    }
