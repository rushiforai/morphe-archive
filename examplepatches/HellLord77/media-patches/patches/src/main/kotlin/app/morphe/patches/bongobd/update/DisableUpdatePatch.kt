package app.morphe.patches.bongobd.update

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.matchSingle
import app.morphe.patcher.util.returnEarly
import app.morphe.patches.bongobd.shared.Constants.COMPATIBILITY_BONGO
import app.morphe.patches.bongobd.shared.moprhe.com.bongo.bongobd.view.model2.version_chek.VersionCheckRsp

@Suppress("unused")
val disableUpdatePatch =
    patch(
        name = "Disable update",
        description = "Disables forced update.",
        default = true,
    ) {
        compatibleWith(COMPATIBILITY_BONGO)

        execute {
            VersionCheckRsp.GetForceUpdateFingerprint
                .matchSingle()
                .method
                .returnEarly(false)
        }
    }
