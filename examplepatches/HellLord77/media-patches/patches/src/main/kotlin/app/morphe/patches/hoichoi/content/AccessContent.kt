package app.morphe.patches.hoichoi.content

import app.morphe.patches.hoichoi.extension.sharedExtensionPatch
import app.morphe.patches.hoichoi.extension.sharedExtensionPatchTv
import app.morphe.patches.hoichoi.shared.Constants.COMPATIBILITY_HOICHOI
import app.morphe.patches.hoichoi.shared.Constants.COMPATIBILITY_HOICHOI_TV

@Suppress("unused")
val accessContent = accessContentPatch(COMPATIBILITY_HOICHOI, sharedExtensionPatch)

@Suppress("unused")
val accessContentTv = accessContentPatch(COMPATIBILITY_HOICHOI_TV, sharedExtensionPatchTv)
