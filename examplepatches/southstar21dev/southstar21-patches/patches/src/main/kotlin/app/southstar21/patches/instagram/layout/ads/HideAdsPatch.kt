package app.southstar21.patches.instagram.layout.ads

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.bytecodePatch
import app.southstar21.patches.instagram.misc.extension.callThrough
import app.southstar21.patches.instagram.misc.extension.extensionStub
import app.southstar21.patches.instagram.misc.extension.hookReturnedObjects
import app.southstar21.patches.instagram.misc.extension.sharedExtensionPatch
import app.southstar21.patches.instagram.shared.Constants.COMPATIBILITY_INSTAGRAM
import app.southstar21.patches.instagram.shared.FeedItemTypeFingerprint
import app.southstar21.patches.instagram.shared.ParseFeedItemFingerprint
import app.southstar21.util.markExtensionIncluded
import app.southstar21.util.optionalHook
import com.android.tools.smali.dexlib2.Opcode

@Suppress("unused")
val hideAdsPatch = bytecodePatch(
    name = "Hide ads",
    description = "Removes sponsored posts, stories and reels, and ad units in the home feed. " +
        "Each part can be switched off in the settings. It can also hide the share sheet's group chat button.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)

    dependsOn(sharedExtensionPatch)

    execute {
        // Sponsored content: drop every batch of ads as it's delivered.
        SponsoredContentDeliveredFingerprint.method.addInstructions(
            0,
            """
                invoke-static/range { p5 .. p5 }, $EXTENSION_CLASS->filterSponsoredContent(Ljava/util/List;)Ljava/util/List;
                move-result-object p5
            """,
        )

        // Home feed: drop ad units as they're parsed.
        extensionStub(EXTENSION_CLASS, "feedItemType").method.callThrough(FeedItemTypeFingerprint.originalMethod)
        ParseFeedItemFingerprint.method.apply {
            hookReturnedObjects(
                "$EXTENSION_CLASS->filterFeedItem(Ljava/lang/Object;)Ljava/lang/Object;",
                returnType,
            )
        }

        // Share sheet: let the group chat button be hidden. Optional, so the ads are still
        // hidden on a build where the share sheet changed.
        // The button is handed over once it's made; the extension keeps it hidden from then on.
        optionalHook("Hide ads", "group chat button") { GroupSendButtonFingerprint.method }?.apply {
            instructions.withIndex().filter { it.value.opcode == Opcode.RETURN_VOID }.map { it.index }
                .asReversed().forEach { index ->
                    addInstructions(
                        index,
                        "invoke-static/range { p0 .. p0 }, $EXTENSION_CLASS->onGroupSendButton(Landroid/view/View;)V",
                    )
                }
        }

        markExtensionIncluded(EXTENSION_CLASS)
    }
}
