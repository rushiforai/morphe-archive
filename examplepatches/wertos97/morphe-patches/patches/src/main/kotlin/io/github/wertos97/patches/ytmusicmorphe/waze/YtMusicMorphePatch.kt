package io.github.wertos97.patches.ytmusicmorphe.waze

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import io.github.wertos97.patches.shared.Constants.COMPATIBILITY_WAZE

private const val ALIAS = "Lio/github/wertos97/extension/ytmusic/MorpheYtMusic;"

private val audioAppList = Fingerprint(
    definingClass = "Lcom/waze/sdk/aw;",
    name = "h",
    parameters = listOf("Landroid/content/Context;", "Z"),
    returnType = "Ljava/util/List;",
)

private val audioAppLookup = Fingerprint(
    definingClass = "Lcom/waze/sdk/aw;",
    name = "c",
    parameters = listOf("Ljava/lang/String;"),
    returnType = "Lcom/waze/sdk/av;",
)

private val rootSubscriptionCallback = Fingerprint(
    definingClass = "Lcom/waze/sdk/a/d;",
    name = "b",
    parameters = listOf("Ljava/util/List;"),
    returnType = "V",
)

@Suppress("unused")
val ytMusicMorphePatch = patch(
    name = "YtMusicMorphe",
    description = "Makes Morphe-repackaged YouTube Music (app.morphe.android.apps.youtube.music) " +
        "recognized by Waze as an audio source, enabling track display and playback controls inside Waze. " +
        "Built for Waze 5.29.5.0.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_WAZE)
    extendWith("extensions/extension.mpe")

    execute {
        audioAppList.method.addInstructions(
            0,
            "invoke-static {}, $ALIAS->ensureAlias()V\n",
        )
        audioAppLookup.method.addInstructions(
            0,
            "invoke-static {}, $ALIAS->ensureAlias()V\n",
        )
        rootSubscriptionCallback.method.addInstructions(
            0,
            "invoke-static {p0, p1}, $ALIAS->rewriteRootItems(Ljava/lang/Object;Ljava/util/List;)Ljava/util/List;\n" +
                "move-result-object p1\n",
        )
    }
}
