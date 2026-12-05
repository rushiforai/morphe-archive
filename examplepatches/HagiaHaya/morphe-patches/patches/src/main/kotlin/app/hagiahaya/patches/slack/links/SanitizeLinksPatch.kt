package app.hagiahaya.patches.slack.links

import app.hagiahaya.patches.shared.Constants.COMPATIBILITY_SLACK
import app.hagiahaya.patches.shared.requireExtensionMethods
import app.hagiahaya.patches.slack.settings.addPatchedFeature
import app.hagiahaya.patches.slack.settings.settingsPatch
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.matchAllMethodIndicesForEach
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction

private const val EXTENSION_CLASS = "Lapp/hagiahaya/extension/slack/SanitizeLinksPatch;"

@Suppress("unused")
val sanitizeLinksPatch = patch(
    name = "Sanitize links",
    description = "Adds an option to remove tracking parameters, such as utm_source or fbclid, " +
        "from the links in the messages you send.",
    default = true
) {
    compatibleWith(COMPATIBILITY_SLACK)

    dependsOn(settingsPatch)

    execute {
        requireExtensionMethods(EXTENSION_CLASS, "sanitize", "sanitizeText")
        addPatchedFeature("sanitizeLinks")

        EncodeFormattedChunksFingerprint.matchAllMethodIndicesForEach { index ->
            // The first register is the chunk being created.
            val link = getInstruction<RegisterRangeInstruction>(index).startRegister + 3
            val text = link + 1
            addInstructions(
                index,
                """
                    invoke-static/range { v$link .. v$text }, $EXTENSION_CLASS->sanitizeText(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;
                    move-result-object v$text
                    invoke-static/range { v$link .. v$link }, $EXTENSION_CLASS->sanitize(Ljava/lang/String;)Ljava/lang/String;
                    move-result-object v$link
                """
            )
        }
    }
}
