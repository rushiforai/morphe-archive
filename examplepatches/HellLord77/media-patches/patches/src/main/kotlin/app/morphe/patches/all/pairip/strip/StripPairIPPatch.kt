package app.morphe.patches.all.pairip.strip

import app.morphe.patcher.patch.patch

val stripPairIPPatch =
    patch {
        dependsOn(restoreDexPatch, restoreFieldPatch, stripLibrariesPatch)
    }
