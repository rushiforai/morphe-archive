package app.lowmist.patches.telegramx.links

import app.lowmist.patches.shared.Constants.COMPATIBILITY_TELEGRAM_X
import app.lowmist.patches.shared.Constants.EXTENSION_PACKAGE
import app.lowmist.patches.telegramx.misc.settings.addSetting
import app.lowmist.patches.telegramx.misc.settings.settingsPatch
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch

private const val EXTENSION_CLASS = "$EXTENSION_PACKAGE/links/RemoveLinkTrackingPatch;"

@Suppress("unused")
val removeLinkTrackingPatch = patch(
    name = "Remove link tracking",
    description = "Removes tracking from links that are opened, copied or shared."
) {
    compatibleWith(COMPATIBILITY_TELEGRAM_X)

    dependsOn(settingsPatch)

    execute {
        addSetting(
            key = "lowmist_remove_link_tracking",
            title = "Remove tracking from links",
            summary = "Removes utm_source and similar from links you open, copy or share"
        )

        OpenExternalLinkFingerprint.method.apply {
            val linkParameter = parameterTypes.indexOf("Ljava/lang/String;") + 1
            addInstructions(
                0,
                """
                    invoke-static/range { p$linkParameter .. p$linkParameter }, $EXTENSION_CLASS->cleanLink(Ljava/lang/String;)Ljava/lang/String;
                    move-result-object p$linkParameter
                """
            )
        }

        listOf(CopyTextFingerprint, ShareTextFingerprint).forEach {
            it.method.addInstructions(
                0,
                """
                    invoke-static/range { p0 .. p0 }, $EXTENSION_CLASS->cleanText(Ljava/lang/CharSequence;)Ljava/lang/CharSequence;
                    move-result-object p0
                """
            )
        }
    }
}
