package app.template.patches.cinemana

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.patch
import app.template.patches.shared.Constants.COMPATIBILITY_CINEMANA

private const val EXTENSION_CLASS = "Lapp/template/extension/EpisodesRow;"

/** Binding of fragment_internal_season (the episodes of one season on the details page); i() = executeBindings. */
private object EpisodesRowBindFingerprint : Fingerprint(
    definingClass = "Lcom/shabakaty/downloader/uj1;",
    name = "i",
)

/** Actual episode item binding, including RecyclerView rebinds without a new child attachment. */
private object EpisodeCardBindFingerprint : Fingerprint(
    definingClass = "Lcom/shabakaty/downloader/x52;",
    name = "i",
)

@Suppress("unused")
val episodesRowPatch = patch(
    name = "Episodes row for tablets",
    description = "On tablets in landscape, shows the episodes of a season as a horizontal row of cards " +
        "on the video details page.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CINEMANA)

    extendWith("extensions/extension.mpe")

    execute {
        EpisodeCardBindFingerprint.method.addInstruction(
            0,
            "invoke-static/range { p0 .. p0 }, Lapp/template/extension/EpisodeStills;->onBind(Ljava/lang/Object;)V"
        )
        EpisodesRowBindFingerprint.method.addInstruction(
            0,
            "invoke-static {p0}, $EXTENSION_CLASS->onBind(Ljava/lang/Object;)V"
        )
    }
}
