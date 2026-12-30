package app.template.patches.aquamail.links

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.bytecodePatch
import app.template.patches.shared.Constants.COMPATIBILITY_AQUAMAIL
import app.template.patches.shared.addInstructionsChecked
import app.template.patches.shared.requireNoBranchTargetAt
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction

internal const val LINK_CLEANER = "Lapp/template/extension/aquamail/LinkCleaner;"

/** Cleans the text that the menu item matched by [item] just loaded; [load] is the index of that field read in its filters. */
private fun BytecodePatchContext.cleanMenuText(item: Fingerprint, load: Int) {
    val index = item.instructionMatches[load].index
    item.method.apply {
        val text = getInstruction<TwoRegisterInstruction>(index).registerA
        requireNoBranchTargetAt(index + 1, "Clean tracking links")
        addInstructionsChecked(
            index + 1,
            """
                invoke-static/range { v$text .. v$text }, $LINK_CLEANER->cleanText(Ljava/lang/String;)Ljava/lang/String;
                move-result-object v$text
            """,
        )
    }
}

@Suppress("unused")
val cleanTrackingLinksPatch = bytecodePatch(
    name = "Clean tracking links",
    description = "Removes tracking parameters from links you open, copy or share in emails."
) {
    compatibleWith(COMPATIBILITY_AQUAMAIL)
    extendWith("extensions/aquamail.mpe")

    execute {
        // Mandatory anchor: the patch fails when the dispatcher is not found.
        val dispatcher = LinkDispatcherFingerprint.method

        // The link (p3) is replaced by the cleaned one before the dispatcher reads it: Safe Links
        // and Google redirects unwrapped, marketing parameters removed, non-web links unchanged.
        // The range form and move-result-object (8-bit) fit any register number.
        dispatcher.addInstructionsChecked(
            0,
            """
                invoke-static/range { p3 .. p3 }, $LINK_CLEANER->clean(Landroid/net/Uri;)Landroid/net/Uri;
                move-result-object p3
            """,
        )

        // The message's long-press menu: the copied and the shared text is cleaned right after it is loaded. The
        // same items also carry addresses and plain text, which cleanText leaves alone.
        cleanMenuText(CopyLinkFingerprint, load = 0)
        cleanMenuText(ShareLinkFingerprint, load = 1)
    }
}
