package app.template.patches.pdb.soul

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.template.patches.pdb.PdbAnchors
import app.template.patches.pdb.PdbSoulLikeFingerprint
import app.template.patches.shared.Constants.PDB_COMPATIBILITY
import app.template.patches.shared.enablePhaseAiStatus

/**
 * Hooks Pdb's Soul-feed like path (`irlTotalLiked` + `vote` uniquely identify
 * the coroutine method that queues a card vote in 2.145.0). The extension
 * records the liked profile in a local on-device history (the server keeps
 * only a short feed window). This is local bookkeeping only: the server vote
 * request still runs unchanged and may accept or reject it.
 *
 * "Seen" rows are recorded by the profile-name decoration hook and are limited
 * to the Soul card model once a like identifies it. The feature is switchable
 * from Morphe settings (default on).
 */
@Suppress("unused")
val pdbSoulHistoryPatch = bytecodePatch(
    name = "Soul history",
    description = "Records Soul profiles you see or like in a local on-device history, " +
        "viewable from Morphe settings, so they survive the server's short feed window. " +
        "Local only; the app's real vote request still runs and server-side limits are unchanged.",
    default = true,
) {
    category("Quality of life")
    compatibleWith(PDB_COMPATIBILITY)
    extendWith("extensions/extension.mpe")

    execute {
        enablePhaseAiStatus("${PdbAnchors.EXTENSION_PREFIX}PdbSettingsStatus;", "soulHistory")
        val like = PdbSoulLikeFingerprint.method
            ?: throw PatchException("Pdb Soul like path (irlTotalLiked + vote) not found — re-audit")
        like.addInstructions(
            0,
            "invoke-static/range {p1 .. p1}, ${PdbAnchors.EXTENSION_PREFIX}PdbUi;->recordSoulLike(Ljava/lang/Object;)V",
        )
    }
}
