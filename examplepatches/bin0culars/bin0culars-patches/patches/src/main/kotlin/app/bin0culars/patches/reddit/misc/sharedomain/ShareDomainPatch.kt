package app.bin0culars.patches.reddit.misc.sharedomain

import app.bin0culars.patches.reddit.misc.settings.BinocularsModsChoice
import app.bin0culars.patches.reddit.misc.settings.BinocularsModsSection
import app.bin0culars.patches.reddit.misc.settings.BinocularsModsSetting
import app.bin0culars.patches.reddit.misc.settings.BinocularsModsTextChoice
import app.bin0culars.patches.reddit.misc.settings.addBinocularsModsSetting
import app.bin0culars.patches.reddit.misc.settings.binocularsModsSettingsPatch
import app.bin0culars.patches.reddit.shared.Constants.COMPATIBILITY_REDDIT
import app.bin0culars.patches.reddit.shared.PatchCategory
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

private const val EXTENSION_CLASS = "Lapp/bin0culars/extension/reddit/ShareDomainPatch;"

private fun rewriteReturns(fingerprint: Fingerprint, type: String) {
    val method = fingerprint.method
    val returnIndices = method.instructions.withIndex()
        .filter { (_, instruction) -> instruction.opcode == Opcode.RETURN_OBJECT }
        .map { (index, _) -> index }
    if (returnIndices.isEmpty()) {
        throw PatchException("Could not find RETURN_OBJECT in ${method.name}")
    }
    for (index in returnIndices.asReversed()) {
        val register = method.getInstruction<OneRegisterInstruction>(index).registerA
        if (register >= 16) {
            throw PatchException("Return register v$register is >= 16 in ${method.name}")
        }
        // Replace in place so branch labels targeting the return run rewrite first.
        method.replaceInstruction(
            index,
            "invoke-static { v$register }, $EXTENSION_CLASS->rewrite($type)$type",
        )
        method.addInstructions(
            index + 1,
            """
                move-result-object v$register
                return-object v$register
            """.trimIndent(),
        )
    }
}

@Suppress("unused")
val shareDomainPatch =
    patch(
        name = "Change share domain",
        description = "Replaces reddit.com in shared links with vxreddit.com, redditez.com or a custom domain. Configure in Settings → bin0culars mods.",
        default = true,
    ) {
        compatibleWith(COMPATIBILITY_REDDIT)
        category(PatchCategory.LINKS)
        dependsOn(binocularsModsSettingsPatch)
        extendWith("extensions/extension.mpe")

        execute {
            addBinocularsModsSetting(
                BinocularsModsSetting(
                    key = "share_link_domain",
                    section = BinocularsModsSection.LINKS,
                    title = "Share link domain",
                    summary = "Shared links use this domain instead of reddit.com, so chat apps like Discord show a preview. Short share links are replaced by the full link. Custom: type a domain such as vxreddit.com.",
                    aiHint = "Pick the website address used for embedded previews and clean URLs when sharing",
                    choices = listOf(
                        BinocularsModsChoice("off", "Off (reddit.com)"),
                        BinocularsModsChoice("vxreddit", "vxreddit.com"),
                        BinocularsModsChoice("redditez", "redditez.com"),
                        BinocularsModsChoice("custom", "Custom…"),
                    ),
                    defaultChoice = "off",
                    textChoice = BinocularsModsTextChoice("custom", "Domain, e.g. example.com"),
                ),
            )

            rewriteReturns(ShareLinkFactoryPostLinkFingerprint, "Ljava/lang/Object;")
            rewriteReturns(ShareLinkFactoryUrlLinkFingerprint, "Ljava/lang/Object;")
            rewriteReturns(ShareLinkUtmFingerprint, "Ljava/lang/String;")

            val errorConstructor = ShareShortUrlFingerprint.instructionMatches[2].methodReference
            ShareShortUrlFingerprint.method.addInstructionsWithLabels(
                0,
                """
                    invoke-static {}, $EXTENSION_CLASS->useFullLinks()Z
                    move-result v0
                    if-eqz v0, :off
                    new-instance v0, ${errorConstructor.definingClass}
                    sget-object v1, $SHORT_URL_ERROR_CLASS->UNKNOWN_ERROR:$SHORT_URL_ERROR_CLASS
                    invoke-direct { v0, v1 }, $errorConstructor
                    return-object v0
                    :off
                    nop
                """.trimIndent(),
            )
        }
    }
