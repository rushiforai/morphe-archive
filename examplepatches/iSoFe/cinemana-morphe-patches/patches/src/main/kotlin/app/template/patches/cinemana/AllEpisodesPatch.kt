package app.template.patches.cinemana

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.patch
import app.template.patches.shared.Constants.COMPATIBILITY_CINEMANA

private object AllEpisodesOpenFingerprint : Fingerprint(
    definingClass = "Lcom/shabakaty/downloader/c32;",
    name = "k",
)
private object AllEpisodesSheetFingerprint : Fingerprint(
    definingClass = "Lcom/shabakaty/downloader/f91;",
    name = "onViewCreated",
)
private object AllEpisodesInfoFingerprint : Fingerprint(
    definingClass = "Lcom/shabakaty/downloader/f91;",
    name = "a",
    parameters = listOf("Lcom/shabakaty/cinemana/domain/models/local/VideoModel;", "Landroid/view/View;"),
)

@Suppress("unused")
val allEpisodesPatch = patch(
    name = "All episodes for tablets",
    description = "Two compact columns and season selection in the native View All episodes dialog on landscape tablets.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CINEMANA)
    extendWith("extensions/extension.mpe")
    execute {
        AllEpisodesOpenFingerprint.method.addInstruction(
            0, "invoke-static/range { p0 .. p0 }, Lapp/template/extension/AllEpisodes;->capture(Ljava/lang/Object;)V"
        )
        AllEpisodesSheetFingerprint.method.addInstruction(
            0, "invoke-static/range { p0 .. p1 }, Lapp/template/extension/AllEpisodes;->onCreated(Ljava/lang/Object;Landroid/view/View;)V"
        )
        AllEpisodesInfoFingerprint.method.addInstruction(
            0, "invoke-static/range { p0 .. p1 }, Lapp/template/extension/AllEpisodes;->onInformation(Ljava/lang/Object;Ljava/lang/Object;)V"
        )
    }
}
