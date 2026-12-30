package at.libmatti.morphe.patches.timetree

import app.morphe.patcher.patch.patch
import at.libmatti.morphe.patches.shared.Constants.COMPATABILITY_TIMETREE
import at.libmatti.morphe.patches.shared.applyPairipRemoval
import at.libmatti.morphe.patches.shared.isPairipPresent
import at.libmatti.morphe.patches.shared.neutralizePairipChecks
import at.libmatti.morphe.patches.shared.pairipFixManifest
import at.libmatti.morphe.patches.shared.pairipMergeDexPatch

val removePairipPatch = patch(
    name = "Remove PairIP",
    description = "Remove PairIP license and paywall checks",
    default = true,
) {
    compatibleWith(COMPATABILITY_TIMETREE)
    dependsOn(pairipMergeDexPatch)
    extendWith("extensions/extension.mpe")
    execute {
        if (!isPairipPresent()) return@execute

        // Keep PairIP license/signature classes in place so RemoveSignatureCheck and
        // EnablePremium can still resolve their fingerprints, and neutralize them here.
        neutralizePairipChecks()
        applyPairipRemoval(
            fieldTableName = "/libmatti/pairip/works.jubilee.timetree-154001.tsv",
            keepLicenseCheck = true,
            keepSignatureCheck = true,
            fixManifest = false,
        )
    }
    finalize {
        pairipFixManifest()
    }
}
